package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.dictionary.YamlCategory.*
import io.github.serpro69.kfaker.dictionary.payload.DictionaryResources
import io.github.serpro69.kfaker.dictionary.payload.PayloadStore
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.extension.or
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.misc.RandomProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider
import kotlin.test.*
import kotlin.time.Clock
import kotlin.time.Instant

class CommonRuntimeTest {
    private class Owner(config: FakerConfig) : AbstractFaker(config) {
        val service get() = fakerService
        val draws get() = randomService
        val random = RandomProvider(fakerService)
        val address = Sample(fakerService, ADDRESS)

        class Builder : AbstractFaker.Builder<Owner>() {
            override fun build() = Owner(config)
        }
    }

    private class Sample(service: FakerService, override val yamlCategory: YamlCategory) :
        YamlFakeDataProvider<Sample>(service) {
        override val localUniqueDataProvider = LocalUniqueDataProvider<Sample>()
        override val unique by uniqueView { Sample(fakerService, yamlCategory) }

        fun load() = fakerService.load(category, secondaryCategory)
        fun country() = resolve("default_country")
        fun fallback(key: String) = resolve(key or "default_country")
        fun lookup(key: String, part: String) = resolve(Category.ofName(key), part)
        fun iban() = resolve(Category.ofName("iban_details"), "ad", "length")
        fun label(key: String) = resolveUniqueValue("label", key) { "fixed" }
    }

    private val config = fakerConfig {
        randomSeed = 0L
        uniqueGeneratorRetryLimit = 1
    }

    @Test
    fun eachOwnerSharesOneStreamAcrossServicesAndProviders() {
        val builder = Owner.Builder().apply { fakerConfig { randomSeed = 0L } }
        val first = builder.build()
        val second = builder.build()
        assertSame(first.service, first.service)
        assertSame(first, first.service.faker)
        assertSame(first.draws, first.service.randomService)
        assertSame(first.config, first.random.config)
        assertNotSame(first.service, second.service)
        first.address.load()
        assertTrue(second.service.dictionary.isEmpty())
        with(first.service) {
            assertEquals("m5東京q0", "?#東京?#".numerify().letterify(null))
            assertEquals("309", """\d{3}""".regexify())
        }
        assertEquals(-884877559730491226L, first.random.nextLong())
        assertEquals(-2152535657050944081L, second.draws.nextLong())
        assertEquals(7960286522194355700L, second.random.nextLong())
        assertEquals("B", with(second.service) { "?".letterify() })
    }

    @Test
    fun snapshotOrderAndMutationAreIndependentOfResolution() {
        val owner = Owner(config)
        val cat = Category.ofName("cat")
        val dog = Category.ofName("dog")
        with(owner.service) {
            val before = load(CREATURE, cat)
            load(CREATURE, dog)
            val loaded = load(ADDRESS)
            assertEquals(listOf(ADDRESS, CREATURE), loaded.keys.toList())
            assertEquals(setOf("cat"), before.getValue(CREATURE).keys)
            assertEquals(setOf("cat", "dog"), loaded.getValue(CREATURE).keys)
            loaded.getValue(ADDRESS).clear()
            assertEquals("Peru", owner.address.lookup("country_by_code", "PE"))
            assertEquals(setOf("dog"), unload(CREATURE, cat).getValue(CREATURE).keys)
            unload(BANK, cat)
            assertTrue(unloadAll().isEmpty())
            assertEquals("Peru", owner.address.lookup("country_by_code", "PE"))
        }
        assertEquals(-2152535657050944081L, owner.random.nextLong())
    }

    @Test
    fun cachedSiblingLoadsLeaveTheNextDictionaryAndPrimitiveDrawsIntact() {
        fun generate(vararg siblings: String): List<String> {
            val owner = Owner(fakerConfig {
                locale = "ja"
                randomSeed = 0L
            })
            for (sibling in siblings) owner.service.load(CREATURE, Category.ofName(sibling))
            val animals = Sample(owner.service, CREATURE)
            val result = listOf(animals.lookup("cat", "breed"), animals.lookup("dog", "name"))
            assertEquals(487617019471545679L, owner.random.nextLong())
            return result
        }
        val cold = generate()
        assertEquals(cold, generate("dog", "cat"))
        assertEquals(cold, generate("cat", "dog", "cat"))
    }

    @Test
    fun rawValuesAndProviderKeysUseTheSameResolver() {
        val owner = Owner(config)
        with(owner.service) {
            assertEquals("United States of America", getRawValue(ADDRESS, "default_country").value)
            assertEquals("Peru", getRawValue(ADDRESS, "country_by_code", "PE").value)
            assertEquals("24", getRawValue(BANK, "iban_details", "ad", "length").value)
            assertEquals("24", Sample(this, BANK).iban())
            assertFailsWith<UnsupportedOperationException> { getRawValue(NAME) }
        }
        val resources = DictionaryResources { _, _ -> """{"mixed":[true,42,4294967296,"text"]}""" }
        val snapshot = FakerService(owner, "en", PayloadStore(resources)).load(ADDRESS)
        assertEquals(listOf(true, 42, 4294967296L, "text"), snapshot.getValue(ADDRESS)["mixed"])
    }

    @Test
    fun localAndGlobalHistoriesRespectOwnerKeyAndView() {
        val first = Owner(config)
        val other = Owner(config)
        val country = "United States of America"
        first.unique.configuration { enable(first::address) }
        assertEquals(country, first.address.fallback("missing"))
        assertFailsWith<RetryLimitException> { first.address.country() }
        assertEquals(country, other.address.country())
        assertSame(first.address.unique, first.address.unique.unique)
        assertEquals(country, first.address.unique.fallback("default_country"))
        assertFailsWith<RetryLimitException> { first.address.unique.country() }
        first.address.clear("default_country")
        assertEquals(country, first.address.unique.country())
        assertFailsWith<RetryLimitException> { first.address.fallback("default_country") }
        first.unique.clear(first::address)
        assertEquals(country, first.address.country())
        assertEquals("fixed", first.address.unique.label("a"))
        assertEquals("fixed", first.address.unique.label("b"))
        assertFailsWith<RetryLimitException> { first.address.unique.label("a") }
        first.address.clearAll()
        assertEquals("fixed", first.address.unique.label("a"))
    }

    private enum class Entry { FIRST, SECOND }

    @Test
    fun predicateRejectionsDoNotReserveEnumEntries() {
        val owner = Owner(config)
        val random = owner.random.unique
        val seen = mutableListOf<Entry>()
        assertEquals(Entry.FIRST, random.nextEnum(Entry.values()) {
            seen.add(it)
            it == Entry.FIRST
        })
        assertEquals(listOf(Entry.SECOND, Entry.FIRST), seen)
        assertEquals(487617019471545679L, owner.draws.nextLong())
        assertEquals(Entry.SECOND, random.nextEnum(arrayOf(Entry.SECOND)))
        assertFailsWith<RetryLimitException> { random.nextEnum(Entry.values()) }
        random.clear(RandomProvider.Key.NEXT_ENUM)
        assertEquals(Entry.FIRST, random.nextEnum(arrayOf(Entry.FIRST)))
        assertEquals(Entry.FIRST, Owner(config).draws.nextEnum<Entry>("second"))
        assertEquals(Entry.FIRST, Owner(config).random.nextEnum<Entry>("second"))
    }

    @Test
    fun interfaceDefaultsUseTheOwnerLocaleAndCurrentTime() {
        val settings = fakerConfig {
            locale = "eo"
            randomSeed = 0L
        }
        val random: IRandom = Owner(settings).random
        val replay = Owner(settings).draws
        assertEquals(replay.randomString(24, true), random.randomString())
        assertEquals(replay.randomString(24, "eo", false), random.randomString(indexChars = false))
        assertEquals(replay.randomString(2, 4, "eo"), random.randomString(2, 4))
        assertEquals(listOf(1, 2), random.randomSublist(listOf(1, 2), 2..2))
        assertEquals(listOf(2, 1), random.randomSubset(setOf(2, 1), 2..2).toList())
        val past = random.randomPastDate().instant
        assertTrue(past >= Instant.fromEpochSeconds(0) && past < Clock.System.now())
    }

    @Test
    fun randomProviderDelegatesEveryOverloadInStreamOrder() {
        val owner = Owner(config)
        val random: IRandom = owner.random
        val reference: IRandom = Owner(config).draws
        val values = listOf(1, 2, 3, 4)
        val set = values.toSet()
        val at = Instant.fromEpochSeconds(100)
        fun draws(source: IRandom) = with(source) {
            listOf(
                nextInt(), nextInt(10), nextInt(3..5), nextInt(-5, 0),
                randomValue(values), randomValue(values.toTypedArray()), nextLetter(false),
                randomString(3, false), nextBoolean(), nextLong(), nextLong(9L),
                nextLong(1L..4L), nextLong(0L, 99L), nextFloat(), nextDouble(), nextChar(),
                randomString(3, locale = "eo"), randomString(3, 5, locale = "fr"), nextUUID(),
                randomSublist(values), randomSublist(values, 2..4, true),
                randomSubset(set), randomSubset(set, 1..3, true),
                randomPastDate(at = at), randomFutureDate(at = at), randomDate(at, at),
            )
        }
        assertEquals(draws(reference), draws(random))
        assertEquals(reference.nextLong(), owner.draws.nextLong())
    }
}
