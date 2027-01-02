package io.github.serpro69.kfaker.misc

import io.github.serpro69.kfaker.Faker as CoreFaker
import io.github.serpro69.kfaker.exception.DictionaryKeyNotFoundException
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import kotlin.random.Random
import kotlin.test.*

class CommonMiscFakerTest {
    private fun seeded(tag: String = "en", retries: Int = 100) = faker {
        fakerConfig {
            locale = tag
            randomSeed = 0L
            uniqueGeneratorRetryLimit = retries
        }
    }

    /** One call to every generator function, in declaration order. */
    private fun MiscFaker.sample() = listOf(
        artist.names(),
        blood.type(), blood.rhFactor(), blood.group(),
        demographic.race(), demographic.sex(), demographic.demonym(),
        demographic.educationalAttainment(), demographic.maritalStatus(),
        drivingLicense.license(), drivingLicense.licenseByState("florida"),
        greekPhilosophers.names(), greekPhilosophers.quotes(),
        hobby.activity(),
        military.armyRank(), military.marinesRank(), military.navyRank(), military.coastGuardRank(),
        military.airForceRank(), military.spaceForceRank(), military.dodPaygrade(),
        relationship.familialDirect(), relationship.familialExtended(), relationship.familial(),
        relationship.inLaw(), relationship.spouse(), relationship.parent(), relationship.sibling(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "Edward Hopper", "O", "-", "AB+", "Native Hawaiian or Other Pacific Islander",
                "Male", "Maltese", "No schooling completed", "Widowed", "1775224", "H180190288154",
                "Galen", "A few vices are sufficient to darken many virtues.", "Candle making",
                "Sergeant Major", "Sergeant Major of the Marine Corps", "Captain",
                "Chief Petty Officer", "Captain", "General", "E-4", "Father", "Grandmother",
                "Grandfather", "Mother-in-law", "Husband", "Mother", "Sister",
            ),
            seeded().sample(),
        )
    }

    @Test
    fun providersAreCreatedOnceWithoutDrawing() {
        val warmed = seeded()
        // Initialize in a different order from the first use in sample().
        fun providers() = with(warmed) {
            listOf(
                relationship, military, hobby, greekPhilosophers, drivingLicense, demographic,
                blood, artist,
            )
        }
        val created = providers()
        created.zip(providers()).forEach { (first, second) -> assertSame(first, second) }
        assertEquals(seeded().sample(), warmed.sample())
    }

    @Test
    fun everyUniqueViewUsesItsProviderDictionaryAndStream() {
        val ordinary = with(seeded()) {
            listOf(
                artist.names(), blood.group(), demographic.demonym(), drivingLicense.license(),
                greekPhilosophers.names(), hobby.activity(), military.navyRank(),
                relationship.inLaw(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                artist.unique.names(), blood.unique.group(), demographic.unique.demonym(),
                drivingLicense.unique.license(), greekPhilosophers.unique.names(),
                hobby.unique.activity(), military.unique.navyRank(), relationship.unique.inLaw(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun bloodGroupsCombineEveryTypeAndFactor() {
        val blood = seeded(retries = 1_000).blood.unique
        assertEquals(
            setOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-"),
            List(8) { blood.group() }.toSet(),
        )
    }

    @Test
    fun statesSelectTheirOwnLicenseTemplates() {
        val license = seeded().drivingLicense
        // These states have one template each, so the whole shape is fixed.
        val shapes = mapOf(
            "california" to "[A-Z][0-9]{7}",
            "connecticut" to "[0-9]{9}",
            "florida" to "[A-Z][0-9]{12}",
            "new_hampshire" to "[0-9]{2}[A-Z]{3}[0-9]{5}",
            "wisconsin" to "[A-Z][0-9]{13}",
        )
        for ((state, shape) in shapes) repeat(10) {
            val value = license.licenseByState(state)
            assertTrue(Regex("^$shape$").matches(value), "$state: $value")
        }
        // Nevada's X and Washington's asterisk are literal.
        val nevada = List(100) { license.licenseByState("nevada") }
        assertTrue(nevada.any { Regex("^X[0-9]{8}$").matches(it) })
        val washington = List(200) { license.licenseByState("washington") }
        assertTrue(washington.any { Regex("^[A-Z]{7}[0-9]{4}\\*$").matches(it) })
        assertTrue((nevada + washington).none { '#' in it || '?' in it })
        // State names must match their dictionary keys.
        assertFailsWith<DictionaryKeyNotFoundException> { license.licenseByState("Florida") }
    }

    @Test
    fun anUnspecifiedStateIsDrawnBeforeItsTemplate() {
        val states = ("alabama alaska arizona arkansas california colorado connecticut delaware " +
            "district_of_columbia florida georgia hawaii idaho illinois indiana iowa kansas kentucky " +
            "louisiana maine maryland massachusetts michigan minnesota mississippi missouri montana " +
            "nebraska nevada new_hampshire new_jersey new_mexico new_york north_carolina north_dakota " +
            "ohio oklahoma oregon pennsylvania rhode_island south_carolina south_dakota tennessee texas " +
            "utah vermont virginia washington west_virginia wisconsin wyoming").split(' ')
        val license = MiscFaker(fakerConfig { random = Random(42) }).drivingLicense
        // Both families advance one source, so core can replay the state that license() draws.
        val shared = fakerConfig { random = Random(42) }
        val core = CoreFaker(shared)
        val replay = MiscFaker(shared).drivingLicense
        repeat(100) { index ->
            val state = states[core.random.nextInt(states.size)]
            val value = if (index % 2 == 0) license.license() else license.licenseByState("")
            assertEquals(replay.licenseByState(state), value, state)
        }
    }

    @Test
    fun relationshipsKeepSeparateUniqueHistories() {
        val relationship = seeded(retries = 1_000).relationship.unique
        val direct = List(4) { relationship.familialDirect() }.toSet()
        assertEquals(setOf("Father", "Mother", "Sister", "Brother"), direct)
        assertFailsWith<RetryLimitException> { relationship.familialDirect() }
        val extended = List(9) { relationship.familialExtended() }.toSet()
        assertEquals(9, extended.size)
        // familial() draws from both groups and has its own history.
        assertEquals(direct + extended, List(13) { relationship.familial() }.toSet())
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        assertContains(listOf("Homme", "Femme"), seeded("fr").demographic.sex())
        assertEquals(seeded().demographic.race(), seeded("fr").demographic.race())
        assertTrue(Regex("[\\u0530-\\u058f]").containsMatchIn(seeded("hy").military.armyRank()))
        assertTrue(Regex("[\\u0400-\\u04ff]").containsMatchIn(seeded("uk").artist.names()))
        // Nested keys use the same overlay.
        assertContains(listOf("父", "母", "姉", "兄"), seeded("ja").relationship.familialDirect())
        assertEquals(seeded().military.dodPaygrade(), seeded("es_AR").military.dodPaygrade())
        assertFailsWith<IllegalArgumentException> { seeded("zz").hobby.activity() }
    }

    @Test
    fun accentedNamesAreUnchanged() {
        // Drawing all 188 takes many retries.
        val demographic = seeded(retries = 10_000).demographic.unique
        assertContains(List(188) { demographic.demonym() }, "Burkinabè")
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(MiscFaker(), faker {})) {
            assertTrue(faker.hobby.activity().isNotBlank())
        }
    }
}
