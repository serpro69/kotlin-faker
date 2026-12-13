package io.github.serpro69.kfaker.dictionary

import io.github.serpro69.kfaker.dictionary.YamlCategory.*
import io.github.serpro69.kfaker.dictionary.payload.DictionaryResources
import io.github.serpro69.kfaker.dictionary.payload.EmbeddedDictionaries
import io.github.serpro69.kfaker.dictionary.payload.PayloadStore
import io.github.serpro69.kfaker.dictionary.payload.localeLayers
import io.github.serpro69.kfaker.dictionary.payload.payloadProjections
import io.github.serpro69.kfaker.dictionary.payload.payloadSources
import io.github.serpro69.kfaker.exception.DictionaryKeyNotFoundException
import io.github.serpro69.kfaker.runtime.RandomOperations
import kotlin.test.*

class DictionaryResolverTest {
    private val first = RandomOperations { 0 }

    @Test
    fun embeddedPayloadIsCompleteAndDecodesByProjection() {
        assertEquals(59, localeLayers.size)
        assertEquals(326, payloadSources.size)
        assertEquals(666, payloadProjections.size)
        val store = PayloadStore()
        val resolver = DictionaryResolver("de", first, store)
        assertEquals(0, store.decodedCount)
        val names = resolver.view(NAME)
        assertEquals(2, store.decodedCount)
        assertSame(names, resolver.view(NAME))
        assertEquals(2, store.decodedCount)
        assertSame(store.projection("de.yml", "name"), store.projection("de.yml", "name"))
        assertFailsWith<IllegalStateException> { store.projection("missing.yml", "name") }
        assertEquals(2, store.decodedCount)
        for (projection in payloadProjections) {
            val path = payloadSources[projection.sourceId].path
            assertEquals(projection.json(), store.projection(path, projection.category).toString(), path)
        }
        assertEquals(payloadProjections.size, store.decodedCount)
    }

    @Test
    fun exactBaseAndEnglishOverlayInOrder() {
        val canada = DictionaryResolver("fr_CA", first)
        assertEquals("Canada", canada.resolve(ADDRESS, "default_country"))
        assertEquals("Aphrodite", canada.resolve(ANCIENT, "god"))
        assertEquals("Park", canada.resolve(ADDRESS, "community_prefix"))
        assertEquals("France", DictionaryResolver("fr-FR", first).resolve(ADDRESS, "default_country"))
        assertEquals("kidmod10", DictionaryResolver("no", first).raw(INVOICE, "reference", "check_digit_method"))
        assertEquals("Августин", DictionaryResolver("uk", first).resolve(NAME, "first_name"))
        assertFailsWith<UnsupportedOperationException> {
            DictionaryResolver("es-AR", first).raw(ADDRESS, "country_by_name", "noruega")
        }
    }

    @Test
    fun thirdLevelFallbackPreservesUnchangedLeavesAndReplacesArrays() {
        val resources = DictionaryResources { path, category ->
            when (path) {
                "fr.yml" -> """{"tertiary":{"degree":{"type":["base"],"extra":"new"},"label":{"key":"old"}}}"""
                "fr/educator.yml" -> """{"tertiary":{"degree":{"type":["file"]}}}"""
                "fr-CA.yml" -> """{"tertiary":{"degree":{"type":["exact"]},"label":"single"}}"""
                else -> EmbeddedDictionaries.projection(path, category)
            }
        }
        val store = PayloadStore(resources)
        val base = DictionaryResolver("fr", first, store)
        val exact = DictionaryResolver("fr-CA", first, store)
        assertEquals("file", base.raw(EDUCATOR, "tertiary", "degree", "type"))
        assertEquals("exact", exact.raw(EDUCATOR, "tertiary", "degree", "type"))
        assertEquals("1##", exact.raw(EDUCATOR, "tertiary", "degree", "course_number"))
        assertEquals("new", exact.raw(EDUCATOR, "tertiary", "degree", "extra"))
        assertEquals("single", exact.raw(EDUCATOR, "tertiary", "label"))
        assertEquals("file", base.raw(EDUCATOR, "tertiary", "degree", "type"))
        assertEquals("Associate Degree in", DictionaryResolver("en", first, store)
            .raw(EDUCATOR, "tertiary", "degree", "type"))
    }

    @Test
    fun siblingLoadOrderAndWarmCachesDoNotChangeDraws() {
        fun generate(vararg preload: String): List<String> {
            val draws = listOf(1, 0, 2, 1).iterator()
            val resolver = DictionaryResolver("ja", RandomOperations { draws.next() })
            for (source in preload) {
                val category = Category.ofName(source)
                assertEquals(source.uppercase(), category.name)
                resolver.view(CREATURE, category.lowercase())
            }
            val results = listOf(
                resolver.resolve(CREATURE, "cat", "breed"),
                resolver.resolve(CREATURE, "dog", "name"),
                resolver.resolve(CREATURE, "cat", "name"),
                resolver.resolve(CREATURE, "dog", "name")
            )
            assertFalse(draws.hasNext())
            return results
        }
        val expected = listOf("アビシニアン", "ポチ", "Angel", "コマチ")
        assertEquals(expected, generate())
        assertEquals(expected, generate("cat", "dog", "cat"))
        assertEquals(expected, generate("dog", "cat", "dog"))
        val en = DictionaryResolver("en", first)
        assertEquals("Barbarian", en.raw(GAMES, "clash_of_clans", "troops"))
        assertFalse("famous_last_words" in en.view(QUOTE, "jack_handey"))
        assertTrue("famous_last_words" in en.view(QUOTE))
    }

    @Test
    fun nestedReferencesUseTheirOwnCategoryAndPreserveLiteralText() {
        val resolver = DictionaryResolver("en", first)
        assertEquals("Mr. Abbey Abbott", resolver.resolve(BOOK, "author"))
        assertEquals("Abbott's Accentors", resolver.resolve(CREATURE, "bird", "plausible_common_names"))
        assertEquals("Associate Degree in Applied Science (Psychology)", resolver.resolve(EDUCATOR, "degree"))
        val mixed = DictionaryResources { path, category ->
            when (category) {
                "book" -> """{"title":{"key":"Book"},"nested":{"key":"local"},"text":"#{Name.name} #{Title.key} #{nested.key} #{Book.title.key} #{Name.last_name} ### ??? #{5,6}"}"""
                "name" -> """{"name":"#{last_name}","last_name":"$1\\Name"}"""
                else -> EmbeddedDictionaries.projection(path, category)
            }
        }
        assertEquals("$1\\Name Book local Book $1\\Name ### ??? #{5,6}",
            DictionaryResolver("en", first, PayloadStore(mixed)).resolve(BOOK, "text"))
    }

    @Test
    fun phoneAliasesCellAndSymbolsKeepTheirFallbackRules() {
        assertEquals("201-201-####", DictionaryResolver("en-US", first).resolve(PHONE_NUMBER, "formats"))
        val fr = DictionaryResolver("fr", first)
        assertEquals("33", fr.resolve(PHONE_NUMBER, "country_code"))
        assertEquals("201", fr.resolve(PHONE_NUMBER, "area_code"))
        assertEquals("06########", fr.resolve(CELL_PHONE, "formats"))
        val swiss = DictionaryResolver("fr-CH", first)
        assertEquals("02########", swiss.resolve(PHONE_NUMBER, "formats"))
        assertEquals("33", swiss.resolve(PHONE_NUMBER, "country_code"))
        assertEquals("201", swiss.resolve(PHONE_NUMBER, "area_code"))
        assertEquals("#####.######", swiss.resolve(CELL_PHONE, "formats"))
        assertEquals("090-####-####", DictionaryResolver("ja-JP", first).resolve(CELL_PHONE, "formats"))
        assertEquals("###-###-####", DictionaryResolver("no", first).resolve(CELL_PHONE, "formats"))
        assertEquals(" та ", DictionaryResolver("uk", first).resolve(SEPARATOR, "separator"))
        assertEquals(" & ", fr.resolve(SEPARATOR, "separator"))
        assertEquals("$", fr.resolve(CURRENCY_SYMBOL, "currency_symbol"))
        assertEquals(PHONE_NUMBER, YamlCategory.findByName("PhoneNumber"))
        assertEquals(ID_NUMBER, YamlCategory.findByName("IdNumber"))
    }

    @Test
    fun mapSamplingAndRenderingUseSortedKeys() {
        val resources = DictionaryResources { _, _ ->
            """{"top":{"z":"last","a":"first"},"nested":{"y":{"z":"later","a":["early"]}},"number":[42],"empty":[]}"""
        }
        val resolver = DictionaryResolver("en", first, PayloadStore(resources))
        assertEquals("first", resolver.raw(ADDRESS, "top", ""))
        assertEquals("early", resolver.raw(ADDRESS, "nested", "y", ""))
        assertEquals("{a=[early], z=later}", resolver.raw(ADDRESS, "nested", "y"))
        assertEquals("42", resolver.raw(ADDRESS, "number"))
        assertEquals("", resolver.raw(ADDRESS, "empty"))
        val en = DictionaryResolver("en", first)
        assertEquals("""{bban_pattern=\d{8}[A-Z0-9]{12}, length=24}""", en.raw(BANK, "iban_details", "ad"))
        assertEquals("""\d{8}[A-Z0-9]{12}""", en.raw(BANK, "iban_details", "ad", "bban_pattern"))
    }

    @Test
    fun missingAndMalformedLookupsFailExplicitly() {
        val resolver = DictionaryResolver("en", first)
        val unknown = DictionaryResolver("eo", first)
        for (category in listOf(ADDRESS, PHONE_NUMBER, CELL_PHONE, CURRENCY_SYMBOL, SEPARATOR)) {
            val error = assertFailsWith<IllegalArgumentException> { unknown.resolve(category, "key") }
            assertTrue("'eo'" in error.message.orEmpty())
            assertTrue("$category/key" in error.message.orEmpty())
        }
        assertFailsWith<IllegalArgumentException> { resolver.view(CUSTOM) }
        assertFailsWith<UnsupportedOperationException> { resolver.raw(NAME) }
        assertFailsWith<UnsupportedOperationException> { resolver.raw(NAME, "a", "b", "c", "d") }
        assertFailsWith<UnsupportedOperationException> { resolver.raw(ADDRESS, "country", "x") }
        assertFailsWith<UnsupportedOperationException> { resolver.raw(BANK, "iban_details") }
        assertFailsWith<IllegalArgumentException> { resolver.raw(EDUCATOR, "tertiary", "", "type") }
        val missing = assertFailsWith<DictionaryKeyNotFoundException> { resolver.raw(NAME, "missing") }
        assertSame(missing, DictionaryKeyNotFoundException(missing).cause)
        val wrapped = DictionaryKeyNotFoundException("name lookup", missing)
        assertSame(missing, wrapped.cause)
        assertEquals("name lookup", wrapped.message)
        assertFailsWith<DictionaryKeyNotFoundException> { resolver.raw(EDUCATOR, "tertiary", "missing") }
        assertFailsWith<DictionaryKeyNotFoundException> { resolver.raw(EDUCATOR, "tertiary", "degree", "missing") }
        assertFailsWith<NoSuchElementException> { YamlCategory.findByName("missing") }
    }
}
