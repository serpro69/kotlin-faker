package io.github.serpro69.kfaker.japmedia

import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.*

class CommonJapaneseMediaFakerTest {
    private fun seeded(tag: String = "en", seed: Long = 0L) = faker {
        fakerConfig {
            locale = tag
            randomSeed = seed
        }
    }

    /** One call to every generator function, in declaration order. */
    private fun JapaneseMediaFaker.sample() = listOf(
        conan.characters(), conan.gadgets(), conan.vehicles(),
        cowboyBebop.character(), cowboyBebop.episode(), cowboyBebop.song(), cowboyBebop.quote(),
        doraemon.characters(), doraemon.gadgets(), doraemon.locations(),
        dragonBall.characters(), dragonBall.races(), dragonBall.planets(),
        fmaBrotherhood.characters(), fmaBrotherhood.cities(), fmaBrotherhood.countries(),
        kamenRider.showa.series(), kamenRider.showa.kamenRiders(), kamenRider.showa.users(),
        kamenRider.showa.transformationDevices(),
        kamenRider.heisei.series(), kamenRider.heisei.kamenRiders(), kamenRider.heisei.users(),
        kamenRider.heisei.collectibleDevices(), kamenRider.heisei.transformationDevices(),
        kamenRider.reiwa.series(), kamenRider.reiwa.kamenRiders(), kamenRider.reiwa.users(),
        kamenRider.reiwa.collectibleDevices(), kamenRider.reiwa.transformationDevices(),
        naruto.characters(), naruto.villages(), naruto.eyes(), naruto.demons(),
        onePiece.characters(), onePiece.seas(), onePiece.islands(), onePiece.locations(),
        onePiece.quotes(), onePiece.akumaNoMi(),
        studioGhibli.characters(), studioGhibli.quotes(), studioGhibli.movies(),
        swordArtOnline.realName(), swordArtOnline.gameName(), swordArtOnline.location(),
        swordArtOnline.item(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "Ginshiro Toyama", "Voice-Changing Bowtie", "Yukiko's Jaguar E-Type", "Julia",
                "Speak Like a Child", "Digging My Potato",
                "Everything has a beginning and an end. Life is just a cycle of starts and stops. There are ends we don't desire, but they're inevitable. We have to face them. It's what being human is all about.",
                "Suneo's great-grandmother", "Champion Gloves", "Dekisugis Residence", "Majin Buu",
                "Saibaman", "DBS Potaufeu Screenshot 8", "Alphonse Elric", "Riviere", "Aerugo",
                "Kamen Rider Stronger", "Kamen Rider V3", "Shin Kazamatsuri", "Vital Charger",
                "Kamen Rider Fourze", "Kamen Rider Rogue", "Tomizo Todayama", "Astroswitch",
                "Amazons Driver", "Kamen Rider Revice", "Kamen Rider Saikou", "Yuri",
                "Wonder Ride Book", "Hiden Zero-Two Driver", "Amagi",
                "Konohagakure (Leaf Village)", "Rinnegan", "Ten-Tails (Shinju)", "Leo",
                "West Blue", "Germa Kingdom", "Shandia Village",
                "Stop counting only those things you have lost! What is gone, is gone! So ask yourself this. What is there... that still remains to you?!",
                "Neko Neko no Mi", "Louis", "Something you wouldn't recognize. It’s called love.",
                "Ponyo", "Uolo Levanteinn", "Romolo", "Ocean Turtle", "Holy Sword Excalibur",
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
                swordArtOnline, studioGhibli, onePiece, naruto, kamenRider.reiwa,
                kamenRider.heisei, kamenRider.showa, kamenRider, fmaBrotherhood, dragonBall,
                doraemon, cowboyBebop, conan,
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
                conan.characters(), cowboyBebop.character(), doraemon.characters(),
                dragonBall.characters(), fmaBrotherhood.characters(), kamenRider.showa.series(),
                kamenRider.heisei.series(), kamenRider.reiwa.series(), naruto.characters(),
                onePiece.characters(), studioGhibli.characters(), swordArtOnline.realName(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                conan.unique.characters(), cowboyBebop.unique.character(),
                doraemon.unique.characters(), dragonBall.unique.characters(),
                fmaBrotherhood.unique.characters(), kamenRider.showa.unique.series(),
                kamenRider.heisei.unique.series(), kamenRider.reiwa.unique.series(),
                naruto.unique.characters(), onePiece.unique.characters(),
                studioGhibli.unique.characters(), swordArtOnline.unique.realName(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun literalHashesAreNotReplacedWithDigits() {
        // These planet names contain a number sign. Nothing calls numerify() on them.
        // Drawing all 90 takes many retries.
        val dragonBall = faker {
            fakerConfig {
                randomSeed = 0L
                uniqueGeneratorRetryLimit = 10_000
            }
        }.dragonBall.unique
        val planets = List(90) { dragonBall.planets() }
        val numbered = setOf("Cooler #6", "Cooler #98", "Cooler #256", "Frieza #17", "Frieza #79", "Frieza #448")
        assertEquals(numbered, planets.filter { '#' in it }.toSet())
    }

    @Test
    fun erasKeepTheirOwnEntriesAndUniqueHistory() {
        val rider = seeded().kamenRider
        assertEquals(3, List(3) { rider.reiwa.unique.series() }.toSet().size)
        assertFailsWith<RetryLimitException> { rider.reiwa.unique.series() }
        assertTrue(rider.reiwa.series().isNotBlank())
        assertEquals(21, List(21) { rider.heisei.unique.series() }.toSet().size)
        assertEquals(13, List(13) { rider.showa.unique.series() }.toSet().size)
    }

    @Test
    fun unicodeValuesAreUnchanged() {
        assertEquals("Agira Ryūdōin", seeded(seed = 366L).naruto.characters())
        val eyes = seeded().naruto.unique.let { naruto -> List(7) { naruto.eyes() } }
        assertTrue(eyes.containsAll(listOf("Jōgan", "Mangekyō Sharingan")))
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        val japanese = Regex("[\\u3040-\\u30ff\\u4e00-\\u9fff]")
        for (name in with(seeded("ja")) { listOf(naruto.characters(), studioGhibli.movies()) }) {
            assertTrue(japanese.containsMatchIn(name), name)
        }
        assertEquals(seeded().onePiece.seas(), seeded("ja").onePiece.seas())
        // Korean translates films and characters, but not quotes.
        assertTrue(Regex("[\\uac00-\\ud7a3]").containsMatchIn(seeded("ko").studioGhibli.movies()))
        assertEquals(seeded().studioGhibli.quotes(), seeded("ko").studioGhibli.quotes())
        assertFailsWith<IllegalArgumentException> { seeded("zz").naruto.eyes() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(JapaneseMediaFaker(), faker {})) {
            assertTrue(faker.naruto.eyes().isNotBlank())
        }
    }
}
