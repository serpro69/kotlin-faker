package io.github.serpro69.kfaker.dictionary

import io.github.serpro69.kfaker.dictionary.YamlCategory.*
import io.github.serpro69.kfaker.dictionary.payload.PayloadStore
import io.github.serpro69.kfaker.runtime.RandomOperations
import kotlin.test.*

class LocaleOverlaysTest {
    private val first = RandomOperations { 0 }

    private fun resolver(locale: String, vararg overlays: String) =
        DictionaryResolver(locale, first, PayloadStore(), LocaleOverlays.parse(overlays.toList()))

    @Test
    fun overlayExtendsBundledLocaleAndKeepsUnsetKeys() {
        val pak = resolver(
            "en-PAK",
            """{"en-PAK": {"faker": {"address": {"city": ["Karachi"], "street_suffix": ["Chowk"]}}}}""",
        )
        assertEquals("Karachi", pak.resolve(ADDRESS, "city"))
        assertEquals("Hamza Chowk", pak.resolve(ADDRESS, "street_name"))
        assertEquals("####0", pak.raw(ADDRESS, "postcode"))
        assertEquals("Balochistan", pak.raw(ADDRESS, "state"))
        assertEquals("Hamza", pak.raw(NAME, "first_name"))
    }

    @Test
    fun objectsMergeAndListsReplace() {
        val pak = resolver(
            "en_PAK",
            """{"en_PAK": {"faker": {"address": {"state": ["Sindh"], "city_by_code": {"021": "Karachi"}}}}}""",
        )
        assertEquals("Sindh", pak.raw(ADDRESS, "state"))
        assertEquals("Karachi", pak.raw(ADDRESS, "city_by_code", "021"))
        val merged = resolver(
            "en",
            """{"en": {"faker": {"address": {"city_by_code": {"021": "Karachi"}}}}}""",
            """{"en": {"faker": {"address": {"city_by_code": {"042": "Lahore"}}}}}""",
        )
        assertEquals("Karachi", merged.raw(ADDRESS, "city_by_code", "021"))
        assertEquals("Lahore", merged.raw(ADDRESS, "city_by_code", "042"))
    }

    @Test
    fun laterOverlayWinsAndEachOverlayFollowsItsOwnLocale() {
        val texts = arrayOf(
            """{"en-PAK": {"faker": {"address": {"city": ["Karachi"]}}}}""",
            """{"en-PAK": {"faker": {"address": {"city": ["Lahore"]}}}}""",
            """{"en": {"faker": {"address": {"state": ["Everywhere"], "planet": ["Earth"]}}}}""",
        )
        val pak = resolver("en-PAK", *texts)
        assertEquals("Lahore", pak.resolve(ADDRESS, "city"))
        // en-PAK's bundled states sit above an en overlay.
        assertEquals("Balochistan", pak.raw(ADDRESS, "state"))
        // An en overlay reaches every locale that falls back to en, below that locale's own data.
        assertEquals("Earth", resolver("de", *texts).raw(ADDRESS, "planet"))
        assertEquals("Everywhere", resolver("en", *texts).raw(ADDRESS, "state"))
        assertNotEquals("Everywhere", resolver("en-AU", *texts).raw(ADDRESS, "state"))
    }

    @Test
    fun customLocaleFallsBackToBaseThenEnglish() {
        assertFailsWith<IllegalArgumentException> { resolver("xx-YY").raw(NAME, "first_name") }
        val custom = resolver(
            "xx-YY",
            """{"xx": {"faker": {"name": {"first_name": ["Base"], "last_name": ["Family"]}}}}""",
            """{"xx-YY": {"faker": {"name": {"first_name": ["Exact"]}}}}""",
        )
        assertEquals("Exact", custom.raw(NAME, "first_name"))
        assertEquals("Family", custom.raw(NAME, "last_name"))
        assertEquals("Alley", custom.raw(ADDRESS, "street_suffix"))
        val regional = resolver("fr-XX", """{"fr-XX": {"faker": {"address": {"city": ["Lyon"]}}}}""")
        assertEquals("Lyon", regional.raw(ADDRESS, "city"))
        assertEquals("France", regional.resolve(ADDRESS, "default_country"))
    }

    @Test
    fun scalarCategoriesAreReplaced() {
        val custom = resolver("en", """{"en": {"faker": {"separator": " and ", "currency_symbol": "Rs"}}}""")
        assertEquals(" and ", custom.raw(SEPARATOR, "separator"))
        assertEquals("Rs", custom.raw(CURRENCY_SYMBOL, "currency_symbol"))
    }

    @Test
    fun overlaysWithoutTheLocaleLeaveResolutionUnchanged() {
        val plain = resolver("en-PAK")
        val other = resolver("en-PAK", """{"de": {"faker": {"address": {"city": ["Berlin"]}}}}""")
        assertEquals(plain.raw(ADDRESS, "city"), other.raw(ADDRESS, "city"))
    }

    @Test
    fun circularReferencesFailWithTheChain() {
        val loop = resolver(
            "en",
            """{"en": {"faker": {"address": {"loop_a": ["#{loop_b}"], "loop_b": ["x #{Address.loop_a}"]}}}}""",
        )
        val error = assertFailsWith<IllegalStateException> { loop.resolve(ADDRESS, "loop_a") }
        assertEquals(
            "Circular expression reference in 'en': address.loop_a -> address.loop_b -> address.loop_a",
            error.message,
        )
        val self = resolver("en", """{"en": {"faker": {"name": {"first_name": ["#{first_name}"]}}}}""")
        assertFailsWith<IllegalStateException> { self.resolve(NAME, "first_name") }
    }

    @Test
    fun invalidOverlaysAreRejectedWithTheirPosition() {
        fun error(text: String) =
            assertFailsWith<IllegalArgumentException> {
                LocaleOverlays.parse(listOf("""{"en": {"faker": {}}}""", text))
            }.message.orEmpty()

        assertTrue(error("""{"en": """).startsWith("Locale overlay #2 is not valid JSON"))
        assertTrue(error("""["en"]""").startsWith("Locale overlay #2 must be a JSON object"))
        assertTrue(error("{}").startsWith("Locale overlay #2 must be a JSON object"))
        assertEquals("Locale overlay #2: 'en' must contain exactly one key, 'faker'", error("""{"en": {"name": {}}}"""))
        assertEquals("Locale overlay #2: ' ' is not a valid locale name", error("""{" ": {"faker": {}}}"""))
        assertEquals(
            "Locale overlay #2: unknown category 'en.faker.adress'",
            error("""{"en": {"faker": {"adress": {}}}}"""),
        )
        assertEquals(
            "Locale overlay #2: unknown category 'en.faker.custom'",
            error("""{"en": {"faker": {"custom": {}}}}"""),
        )
        assertEquals(
            "Locale overlay #2: 'en.faker.address' must be an object of keys",
            error("""{"en": {"faker": {"address": ["Karachi"]}}}"""),
        )
        assertEquals(
            "Locale overlay #2: 'en.faker.separator' must be a string",
            error("""{"en": {"faker": {"separator": 1}}}"""),
        )
        assertEquals(
            "Locale overlay #2: 'en.faker.address.city[1]' is null",
            error("""{"en": {"faker": {"address": {"city": ["Karachi", null]}}}}"""),
        )
        assertEquals(
            "Locale overlay #2: 'en.faker.address.city[0]' refers to unknown category 'Adress' in '#{Adress.city}'",
            error("""{"en": {"faker": {"address": {"city": ["#{Adress.city}"]}}}}"""),
        )
        // Aliases, children and same-category references are accepted.
        LocaleOverlays.parse(
            listOf(
                """{"en": {"faker": {"phone_number": {"formats": ["#{PhoneNumber.area_code}"]},
                   "creature": {"x": ["#{Animal.name}"]}, "address": {"city": ["#{city_prefix}"]}}}}"""
            )
        )
    }
}
