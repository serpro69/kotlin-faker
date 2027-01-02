package io.github.serpro69.kfaker.music

import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.*

class CommonMusicFakerTest {
    private fun seeded(tag: String = "en", retries: Int = 100) = faker {
        fakerConfig {
            locale = tag
            randomSeed = 0L
            uniqueGeneratorRetryLimit = retries
        }
    }

    /** One call to every generator function, in declaration order. */
    @Suppress("DEPRECATION")
    private fun MusicFaker.sample() = listOf(
        bossaNova.artists(), bossaNova.songs(),
        gratefulDead.players(), gratefulDead.songs(),
        hipHop.subgenres(), hipHop.groups(), hipHop.artist(),
        kPop.firstGroups(), kPop.secondGroups(), kPop.thirdGroups(), kPop.girlGroups(),
        kPop.boyBands(), kPop.solo(),
        music.instruments(), music.bands(), music.albums(), music.genres(), music.mamboNo5(),
        opera.italian.byGiuseppeVerdi(), opera.italian.byGioacchinoRossini(),
        opera.italian.byGaetanoDonizetti(), opera.italian.byVincenzoBellini(),
        opera.italian.byChristophWillibaldGluck(), opera.italian.byWolfgangAmadeusMozart(),
        opera.german.byWolfgangAmadeusMozart(), opera.german.byLudwigVanBeethoven(),
        opera.german.byCarlMariaVonWeber(), opera.german.byRichardStrauss(),
        opera.german.byRichardWagner(), opera.german.byRobertSchumann(),
        opera.german.byFranzSchubert(), opera.german.byAlbanBerg(),
        opera.french.byChristophWillibaldGluck(), opera.french.byMauriceRavel(),
        opera.french.byHectorBerlioz(), opera.french.byGeorgesBizet(),
        opera.french.byCharlesGounod(), opera.french.byCamilleSaintSaens(),
        pearlJam.musicians(), pearlJam.albums(), pearlJam.songs(),
        phish.albums(), phish.musicians(), phish.songs(),
        prince.lyric(), prince.song(), prince.album(), prince.band(),
        rockBand.name(), rockBand.song(),
        rush.players(), rush.albums(),
        theater.adultMusical(), theater.play(), theater.kidsMusical(),
        smashingPumpkins.musicians(), smashingPumpkins.albums(), smashingPumpkins.lyric(),
        smashingPumpkins.songs(),
        umphreysMcgee.song(),
        show.play(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "Minas", "Ladainha", "Bob Weir", "Ripple", "Trap", "Fugees", "Bobby Smurda",
                "Baby V.O.X.", "f(x)", "VAV", "Nine Muses", "Winner", "Uee", "Violin",
                "Primal Scream", "Metallica", "Classical", "Erica", "Un Ballo in Maschera",
                "Ciro in Babilonia ossia La caduta di Baldassare", "Caterina Cornaro",
                "Beatrice di Tenda", "L'innocenza giustificata", "Idomeneo, re di Creta",
                "Thamos, König in \u00adÄgypten", "Fidelio", "Silvana", "Die ägyptische Helena",
                "Die Walküre", "Genoveva", "Der Graf von Gleichen", "Lulu",
                "L'arbre enchanté, ou Le tuteur dupé", "L'enfant et les sortilèges", "Les Troyens",
                "Djamileh", "La reine de Saba", "Frédégonde", "Dave Abbruzzese", "Vitology",
                "Love Boat Captain", "Fuego", "Jon Fishman", "Demand",
                "You are my savior, you are my light, forever I want you in my life.", "Le Grind",
                "The Rainbow Children", "The Revolution", "The Talking Heads", "Black Water",
                "Alex Lifeson", "Grace Under Pressure", "I Do! I Do!", "Botticelli",
                "Roald Dahl's James and the Giant Peach TYA", "D'arcy Wretzky",
                "Shiny and Oh So Bright, Vol. 1 / LP: No Past. No Future. No Sun.",
                "Speak to me in a language I can hear, humor me before I have to go, deep in thought, I forgive everyone, as the cluttered streets greet me once again",
                "Apathy's Last Kiss", "Resolution", "Corpus Christi",
            ),
            seeded().sample(),
        )
    }

    @Test
    fun providersAreCreatedOnceWithoutDrawing() {
        val warmed = seeded()
        // Initialize in a different order from the first use in sample().
        @Suppress("DEPRECATION")
        fun providers() = with(warmed) {
            listOf(
                show, umphreysMcgee, smashingPumpkins, theater, rush, rockBand, prince, phish,
                pearlJam, opera.french, opera.german, opera.italian, opera, music, kPop, hipHop,
                gratefulDead, bossaNova,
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
                bossaNova.artists(), gratefulDead.players(), hipHop.artist(), kPop.solo(),
                music.bands(), opera.italian.byGiuseppeVerdi(), opera.german.byRichardWagner(),
                opera.french.byGeorgesBizet(), pearlJam.songs(), phish.songs(), prince.song(),
                rockBand.name(), rush.albums(), smashingPumpkins.songs(), theater.play(),
                umphreysMcgee.song(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                bossaNova.unique.artists(), gratefulDead.unique.players(),
                hipHop.unique.artist(), kPop.unique.solo(), music.unique.bands(),
                opera.italian.unique.byGiuseppeVerdi(), opera.german.unique.byRichardWagner(),
                opera.french.unique.byGeorgesBizet(), pearlJam.unique.songs(),
                phish.unique.songs(), prince.unique.song(), rockBand.unique.name(),
                rush.unique.albums(), smashingPumpkins.unique.songs(), theater.unique.play(),
                umphreysMcgee.unique.song(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun operasUseTheirOwnLanguageAndExhaustTheirWorks() {
        val opera = seeded().opera
        val ravel = List(2) { opera.french.unique.byMauriceRavel() }.toSet()
        assertEquals(setOf("L'heure espagnole", "L'enfant et les sortilèges"), ravel)
        assertFailsWith<RetryLimitException> { opera.french.unique.byMauriceRavel() }
        assertContains(ravel, opera.french.byMauriceRavel())
        // Mozart appears in two languages, with different works in each.
        val italian = List(12) { opera.italian.unique.byWolfgangAmadeusMozart() }.toSet()
        val german = List(5) { opera.german.unique.byWolfgangAmadeusMozart() }.toSet()
        assertContains(german, "Die Zauberflöte")
        assertEquals(17, (italian + german).size)
        // Opera has no generators. Its unique view returns ordinary languages, so call unique on
        // each language instead.
        assertEquals("Fidelio", opera.unique.german.byLudwigVanBeethoven())
    }

    @Test
    fun literalHashesAndSymbolsAreUnchanged() {
        // Drawing every entry takes many retries.
        val faker = seeded(retries = 10_000)
        assertContains(List(27) { faker.kPop.unique.firstGroups() }, "S#arp")
        assertContains(List(66) { faker.kPop.unique.secondGroups() }, "Miss \$")
        assertContains(List(214) { faker.kPop.unique.thirdGroups() }, "Wa\$\$up")
        val artists = List(87) { faker.hipHop.unique.artist() }
        assertTrue(artists.containsAll(listOf("Joey BadA\$\$", "A\$AP Rocky")))
        val songs = List(183) { faker.pearlJam.unique.songs() }
        assertTrue(songs.containsAll(listOf("Acoustic #1", "Bu\$hleaguer")))
        // Some titles end with a space.
        assertContains(List(329) { faker.theater.unique.adultMusical() }, "Paint Your Wagon ")
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        for (tag in listOf("de", "de_AT")) {
            val instruments = seeded(tag, retries = 1_000).music.unique
            assertContains(List(55) { instruments.instruments() }, "Blockflöte", tag)
        }
        assertEquals(seeded().music.genres(), seeded("de").music.genres())
        // Korean translates current groups, but not the first generation.
        val korean = seeded("ko", retries = 1_000).kPop.unique
        assertContains(List(26) { korean.girlGroups() }, "블랙핑크")
        assertEquals(seeded().kPop.firstGroups(), seeded("ko").kPop.firstGroups())
        assertFailsWith<IllegalArgumentException> { seeded("zz").rush.players() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(MusicFaker(), faker {})) {
            assertTrue(faker.music.instruments().isNotBlank())
        }
    }
}
