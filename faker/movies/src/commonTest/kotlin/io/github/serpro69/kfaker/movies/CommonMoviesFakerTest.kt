package io.github.serpro69.kfaker.movies

import io.github.serpro69.kfaker.Faker as CoreFaker
import io.github.serpro69.kfaker.exception.DictionaryKeyNotFoundException
import io.github.serpro69.kfaker.fakerConfig
import io.github.serpro69.kfaker.movies.provider.TronAlternateCharacter
import io.github.serpro69.kfaker.movies.provider.TronCharacter
import io.github.serpro69.kfaker.movies.provider.TronCharacterType
import kotlin.random.Random
import kotlin.test.*

class CommonMoviesFakerTest {
    private fun seeded(tag: String = "en") = faker {
        fakerConfig {
            locale = tag
            randomSeed = 0L
        }
    }

    /** One call to every generator function, in declaration order. */
    private fun MoviesFaker.sample() = listOf(
        avatar.characters(), avatar.dates(), avatar.quotes(),
        backToTheFuture.characters(), backToTheFuture.dates(), backToTheFuture.quotes(),
        departed.actors(), departed.characters(), departed.quotes(),
        dumbAndDumber.actors(), dumbAndDumber.characters(), dumbAndDumber.quotes(),
        ghostBusters.actors(), ghostBusters.characters(), ghostBusters.quotes(),
        hackers.characters(), hackers.handles(), hackers.quotes(),
        harryPotter.characters(), harryPotter.locations(), harryPotter.quotes(),
        harryPotter.books(), harryPotter.houses(), harryPotter.spells(),
        hitchhikersGuideToTheGalaxy.characters(), hitchhikersGuideToTheGalaxy.locations(),
        hitchhikersGuideToTheGalaxy.marvinQuote(), hitchhikersGuideToTheGalaxy.planets(),
        hitchhikersGuideToTheGalaxy.quotes(), hitchhikersGuideToTheGalaxy.species(),
        hitchhikersGuideToTheGalaxy.starships(),
        hobbit.character(), hobbit.thorinsCompany(), hobbit.quote(), hobbit.location(),
        howToTrainYourDragon.characters(), howToTrainYourDragon.dragons(),
        howToTrainYourDragon.locations(),
        lebowski.actors(), lebowski.characters(), lebowski.quotes(),
        lordOfTheRings.characters(), lordOfTheRings.locations(), lordOfTheRings.quotes(),
        movie.title(), movie.quote(),
        princessBride.characters(), princessBride.quotes(),
        rajnikanth.joke(),
        starWars.characters(), starWars.callSquadrons(), starWars.callNumbers(),
        starWars.callSign(), starWars.droids(), starWars.planets(), starWars.species(),
        starWars.vehicles(), starWars.wookieeWords(), starWars.quotes("admiral_ackbar"),
        starWars.quote(), starWars.alternateCharacterSpellings("yoda"),
        theRoom.actors(), theRoom.characters(), theRoom.locations(), theRoom.quotes(),
        tron.characters(), tron.games(), tron.locations(), tron.quotes(), tron.taglines(),
        tron.vehicles(), tron.alternateCharacterSpellings(),
        vForVendetta.characters(), vForVendetta.speeches(), vForVendetta.quotes(),
        yoda.quotes(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "Parker Selfridge", "December 18, 2009",
                "The Na'vi say, that every person is born twice. The second time, is when you earn your place among the people...forever.",
                "Biff Tannen", "October 25, 1985",
                "I noticed your band is on the roster for the dance auditions after school today. Why even bother, McFly? You don't have a chance. You're too much like your old man. No McFly ever amounted to anything in the history of Hill Valley!",
                "James Badge Dale", "George Ellerby",
                "You have an immaculate record. Some guys don't trust an immaculate record. I do. I have an immaculate record.",
                "Jim Carrey", "Nicholas Andre", "What if he shot me in the face?", "Dan Aykroyd",
                "Dr. Raymond Stantz", "That's a big Twinkie.", "Special Agent Bob",
                "Cereal Killer", "Mess with the best, die like the rest", "Fred Weasley",
                "The Three Broomsticks",
                "It is the unknown we fear when we look upon death and darkness, nothing more.",
                "Harry Potter and the Goblet of Fire", "Ravenclaw", "Revelio", "Pasta Fasta",
                "Café Lou",
                "You think you've got problems? What are you supposed to do if you are a manically depressed robot? No, don't try to answer that. I'm fifty thousand times more intelligent than you and even I don't know the answer. It gives me a headache just trying to think down to your level.",
                "Rupert", "Don’t Panic", "Arcturan MegaDonkey", "Krikkit One", "Smaug", "Ori",
                "May the hair on your toes never fall out!", "Gondolin", "Krogan", "Wavewight",
                "Sullen Sea", "Jeff Bridges", "Walter Sobchak", "He's a good man...and thorough.",
                "Tom Bombadil", "Tol Brandir",
                "Dwarves’ tongues run on when speaking of their handiwork, they say.",
                "Star Wars: Episode II – Attack of the Clones",
                "Fasten your seatbelts. It's going to be a bumpy night.", "Miracle Max",
                "Mawage. Mawage is what bwings us togever today. Mawage that bwessed awangement, that dweam within a dweam.",
                "The box office collection of the movie RA-One Was less than parking collection of ROBOT.......!",
                "Finn", "Gray", "Leader", "Rogue Leader", "GNK", "Mygeeto", "Dathomirian",
                "Imperial Star Destroyer", "yrroonn", "It's a trap!",
                "Well, you said you wanted to be around when I made a mistake.", "yoda",
                "Carolyn Minnott", "Michelle", "Flower Shop", "A-ha-ha-ha! What a story, Mark!",
                "Kevin Flynn", "Arc Wars", "Ring Game", "Let me at 'em!",
                "The Electronic Gladiator", "Battle Tank", "alan bradley", "Peter Creedy",
                "Listen to me, Evey. This may be the most important moment of your life. Commit to it. They took your parents from you. They took your brother from you. They put you in a cell and took everything they could take except your life. And you believed that was all there was, didn't you? The only thing you had left was your life, but it wasn't, was it? You found something else. In that cell you found something that mattered more to you than life. It was when they threatened to kill you unless you gave them what they wanted... you told them you'd rather die. You faced your death, Evey. You were calm. You were still. Try to feel now what you felt then.",
                "After what happened. After what they did. I thought about killing myself. I knew that one day you'd come for me. I didn't know what they were going to do. I swear to you. Read my journal.",
                "You will find only what you bring in.",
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
                yoda, vForVendetta, tron, theRoom, starWars, rajnikanth, princessBride, movie,
                lordOfTheRings, lebowski, howToTrainYourDragon, hobbit,
                hitchhikersGuideToTheGalaxy, harryPotter, hackers, ghostBusters, dumbAndDumber,
                departed, backToTheFuture, avatar,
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
                avatar.characters(), backToTheFuture.characters(), departed.characters(),
                dumbAndDumber.characters(), ghostBusters.characters(), hackers.characters(),
                harryPotter.characters(), hitchhikersGuideToTheGalaxy.characters(),
                hobbit.character(), howToTrainYourDragon.characters(), lebowski.characters(),
                lordOfTheRings.characters(), movie.title(), princessBride.characters(),
                rajnikanth.joke(), starWars.characters(), theRoom.characters(), tron.characters(),
                vForVendetta.characters(), yoda.quotes(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                avatar.unique.characters(), backToTheFuture.unique.characters(),
                departed.unique.characters(), dumbAndDumber.unique.characters(),
                ghostBusters.unique.characters(), hackers.unique.characters(),
                harryPotter.unique.characters(),
                hitchhikersGuideToTheGalaxy.unique.characters(), hobbit.unique.character(),
                howToTrainYourDragon.unique.characters(), lebowski.unique.characters(),
                lordOfTheRings.unique.characters(), movie.unique.title(),
                princessBride.unique.characters(), rajnikanth.unique.joke(),
                starWars.unique.characters(), theRoom.unique.characters(),
                tron.unique.characters(), vForVendetta.unique.characters(), yoda.unique.quotes(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun starWarsCharactersSelectTheirOwnQuotes() {
        val starWars = seeded().starWars
        val ackbar = List(3) { starWars.unique.quotes("admiral_ackbar") }.toSet()
        assertEquals(3, ackbar.size)
        assertContains(ackbar, "It's a trap!")
        // Quotes accept a display name, but spellings need the dictionary key.
        repeat(10) { assertContains(ackbar, starWars.quotes("Admiral Ackbar")) }
        assertEquals("greedo", starWars.alternateCharacterSpellings("greedo"))
        assertFailsWith<DictionaryKeyNotFoundException> {
            starWars.alternateCharacterSpellings("Admiral Ackbar")
        }
        assertFailsWith<DictionaryKeyNotFoundException> { starWars.quotes("Jean-Luc Picard") }
    }

    @Test
    fun callSignsCombineASquadronWithALeaderOrDigit() {
        val starWars = seeded().starWars
        val squadrons = List(9) { starWars.unique.callSquadrons() }
        val signs = List(200) { starWars.callSign() }
        for (sign in signs) {
            assertContains(squadrons, sign.substringBeforeLast(' '))
            assertTrue(Regex("^(Leader|[0-9])$").matches(sign.substringAfterLast(' ')), sign)
        }
        assertTrue(signs.any { it.endsWith("Leader") } && signs.any { it.last().isDigit() })
        assertTrue(List(50) { starWars.callNumbers() }.none { '#' in it })
    }

    @Test
    fun everyTronArgumentHasEntries() {
        val tron = seeded().tron
        for (type in TronCharacterType.entries) assertTrue(tron.characters(type).isNotBlank())
        for (character in TronCharacter.entries) assertTrue(tron.quotes(character).isNotBlank())
        assertEquals("bit", tron.characters(TronCharacterType.OTHER))
        // Every list of spellings includes the name itself.
        for (character in TronAlternateCharacter.entries) {
            val name = character.name.lowercase().replace('_', ' ')
            assertContains(List(100) { tron.alternateCharacterSpellings(character) }, name)
        }
    }

    @Test
    fun unspecifiedTronArgumentsAreDrawnBeforeTheirEntry() {
        val tron = MoviesFaker(fakerConfig { random = Random(42) }).tron
        // Both families advance one source, so core can replay the argument that Tron draws.
        val shared = fakerConfig { random = Random(42) }
        val core = CoreFaker(shared)
        val replay = MoviesFaker(shared).tron
        fun <E> List<E>.draw(): E = this[core.random.nextInt(size)]
        repeat(50) {
            assertEquals(replay.characters(TronCharacterType.entries.draw()), tron.characters())
            assertEquals(replay.quotes(TronCharacter.entries.draw()), tron.quotes())
            assertEquals(
                replay.alternateCharacterSpellings(TronAlternateCharacter.entries.draw()),
                tron.alternateCharacterSpellings(),
            )
        }
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        for (tag in listOf("ru", "uk")) {
            val quote = seeded(tag).yoda.quotes()
            assertTrue(Regex("[\\u0400-\\u04ff]").containsMatchIn(quote), quote)
        }
        val korean = seeded("ko").movie.title()
        assertTrue(Regex("[\\uac00-\\ud7a3]").containsMatchIn(korean), korean)
        // Korean translates titles, but not quotes.
        assertEquals(seeded().movie.quote(), seeded("ko").movie.quote())
        assertFailsWith<IllegalArgumentException> { seeded("zz").movie.title() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(MoviesFaker(), faker {})) {
            assertTrue(faker.movie.title().isNotBlank())
        }
    }
}
