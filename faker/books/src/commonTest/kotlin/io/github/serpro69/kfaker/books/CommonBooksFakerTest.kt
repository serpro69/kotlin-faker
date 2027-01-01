package io.github.serpro69.kfaker.books

import io.github.serpro69.kfaker.Faker as CoreFaker
import io.github.serpro69.kfaker.books.provider.Dune
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import kotlin.random.Random
import kotlin.test.*

class CommonBooksFakerTest {
    private fun seeded() = faker { fakerConfig { randomSeed = 0L } }

    /** One call to every generator function, in declaration order. */
    private fun BooksFaker.sample() = listOf(
        bible.character(), bible.location(), bible.quote(),
        book.title(), book.author(), book.publisher(), book.genre(),
        cosmere.aons(), cosmere.shardWorlds(), cosmere.shards(), cosmere.surges(),
        cosmere.knightsRadiant(), cosmere.metals(), cosmere.allomancers(), cosmere.feruchemists(),
        cultureSeries.books(), cultureSeries.cultureShips(), cultureSeries.cultureShipClasses(),
        cultureSeries.cultureShipClassAbvs(), cultureSeries.civs(), cultureSeries.planets(),
        dcComics.hero(), dcComics.heroine(), dcComics.villain(), dcComics.name(), dcComics.title(),
        dune.characters(), dune.titles(), dune.planets(), dune.cities(), dune.quotes(), dune.sayings(),
        lovecraft.fhtagn(), lovecraft.deity(), lovecraft.location(), lovecraft.tome(), lovecraft.words(),
        shakespeare.hamlet(), shakespeare.asYouLikeIt(), shakespeare.kingRichardTheThird(),
        shakespeare.romeoAndJuliet(),
        theKingkillerChronicle.books(), theKingkillerChronicle.characters(),
        theKingkillerChronicle.creatures(), theKingkillerChronicle.locations(),
        tolkien.poems(), tolkien.locations(), tolkien.races(), tolkien.characters(),
        tolkien.lordOfTheRings.characters(), tolkien.lordOfTheRings.locations(),
        tolkien.lordOfTheRings.quotes(),
        tolkien.hobbit.character(), tolkien.hobbit.thorinsCompany(), tolkien.hobbit.quote(),
        tolkien.hobbit.location(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Recorded from the JVM module before it moved to common sources.
        // An independent Python model of the YAML files and SplitMix64 returns the same values.
        assertEquals(
            listOf(
                "Lois", "Galilee",
                "But seek first his kingdom and his righteousness, and all these things will be given to you as well.",
                "All the King's Men", "Refugio Botsford CPA", "Central European University Press",
                "Comic/Graphic Novel", "Ate", "Nalthis", "Dominion", "Transformation",
                "Truthwatcher", "Brass", "Oracle", "Pinnacle", "Excession", "Yawning Angel",
                "Rapid Offensive Unit", "GCV", "Dra'azon", "Telaturier", "Captain Marvel", "Raven",
                "Harley Quinn", "Oswald Cobblepot", "Teen Titans: The Judas Contract",
                "Ilban Richese", "Count", "Junction", "Dar-es-Balat",
                "Bring in that floating fat man, the Baron!",
                "Deep in the human unconscious is a pervasive need for a logical universe that makes sense. But the real universe is always one step beyond logic.",
                "Ph'nglui mglw'nafh Cthulhu R'lyeh wgah'nagl fhtagn", "Cthulhu", "Arkham",
                "De Vermis Mysteriis", "ululate", "The lady doth protest too much, methinks.",
                "All the world's a stage, and all the men and women merely players; they have their exits and their entrances, and one man in his time plays many parts, his acts being seven ages.",
                "The world is grown so bad that wrens make prey where eagles dare not perch.",
                "But soft! What light through yonder window breaks? It is the east, and Juliet is the sun.",
                "The Name of the Wind", "Cinder", "Sipquick", "Evesdown",
                "When Spring unfolds the beechen leaf, and sap is in the bough",
                "Inland Sea of Helcar", "Ents", "Celebrindor", "Treebeard", "Parth Galen",
                "It's the job that's never started as takes longest to finish.", "Bofur", "Fili",
                "It does not do to leave a live dragon out of your calculations, if you live near him.",
                "Withered Heath",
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
                tolkien.hobbit, tolkien.lordOfTheRings, tolkien, theKingkillerChronicle,
                shakespeare, lovecraft, dune, dcComics, cultureSeries, cosmere, book, bible,
            )
        }
        val created = providers()
        created.zip(providers()).forEach { (first, second) -> assertSame(first, second) }
        assertEquals(seeded().sample(), warmed.sample())
    }

    @Test
    fun everyDuneCharacterAndOriginSelectsItsOwnEntries() {
        val dune = seeded().dune
        // Each key must exist in the dictionary. A missing one fails instead of using another.
        val quotes = Dune.QuoteCharacter.entries.map { dune.quotes(it) }
        val sayings = Dune.SayingOrigin.entries.map { dune.sayings(it) }
        assertEquals(18, quotes.toSet().size)
        assertEquals(5, sayings.toSet().size)
        // Mapes has a single quote, so the result is independent of the seed.
        assertTrue(dune.quotes(Dune.QuoteCharacter.MAPES).startsWith("Before I do your bidding, manling"))
    }

    @Test
    fun everyUniqueViewUsesItsProviderDictionaryAndStream() {
        val ordinary = with(seeded()) {
            listOf(
                bible.quote(), book.author(), cosmere.aons(), cultureSeries.books(), dcComics.title(),
                dune.sayings(), lovecraft.tome(), shakespeare.hamlet(),
                theKingkillerChronicle.characters(), tolkien.poems(),
                tolkien.lordOfTheRings.quotes(), tolkien.hobbit.quote(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                bible.unique.quote(), book.unique.author(), cosmere.unique.aons(),
                cultureSeries.unique.books(), dcComics.unique.title(), dune.unique.sayings(),
                lovecraft.unique.tome(), shakespeare.unique.hamlet(),
                theKingkillerChronicle.unique.characters(), tolkien.unique.poems(),
                tolkien.lordOfTheRings.unique.quotes(), tolkien.hobbit.unique.quote(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun uniqueViewsShareTheOwnerStreamAndKeepNestedKeysApart() {
        val faker = seeded()
        val replay = seeded()
        // The unique view draws the default character from the same random service.
        assertEquals(replay.dune.quotes(), faker.dune.unique.quotes())
        assertEquals(replay.dune.sayings(), faker.dune.sayings())

        val titles = setOf("The Name of the Wind", "The Wise Man's Fear", "The Doors of Stone")
        val books = faker.theKingkillerChronicle.unique
        assertEquals(titles, List(3) { books.books() }.toSet())
        assertFailsWith<RetryLimitException> { books.books() }
        assertContains(titles, faker.theKingkillerChronicle.books())

        val company = faker.tolkien.hobbit.unique
        assertEquals(15, List(15) { company.thorinsCompany() }.toSet().size)
        assertFailsWith<RetryLimitException> { company.thorinsCompany() }
        assertTrue(company.character().isNotBlank())
        assertTrue(faker.tolkien.lordOfTheRings.unique.characters().isNotBlank())
    }

    // Book.author expands exactly the Name.name expression from the core dictionary.
    @Test
    fun authorsUseCoreNamesForTheSameSeedAndLocale() {
        for (tag in listOf("en", "fr-CA", "ar")) {
            val config = fakerConfig {
                locale = tag
                randomSeed = -1L
            }
            val core = CoreFaker(config)
            val books = BooksFaker(config)
            assertEquals(List(5) { core.name.name() }, List(5) { books.book.author() }, tag)
        }
    }

    @Test
    fun anInjectedSourceAdvancesAcrossFamiliesInCallOrder() {
        val config = fakerConfig { random = Random(42) }
        val core = CoreFaker(config)
        val books = BooksFaker(config)
        val replay = CoreFaker(fakerConfig { random = Random(42) })
        assertEquals(replay.name.name(), core.name.name())
        assertEquals(replay.name.name(), books.book.author())
        assertEquals(replay.random.nextLong(), core.random.nextLong())
    }

    @Test
    fun regionalBooksFallBackToBaseLanguageThenEnglish() {
        fun books(tag: String) = faker {
            fakerConfig {
                locale = tag
                randomSeed = 0L
            }
        }
        // de-AT has no books. Base German translates titles, but not genres.
        assertEquals(books("de").book.title(), books("de_AT").book.title())
        assertEquals("Ende einer Dienstfahrt", books("de-AT").book.title())
        assertEquals("Le Couloir de tous les mépris", books("fr-CA").book.title())
        assertEquals(seeded().book.genre(), books("de-AT").book.genre())
        assertEquals(seeded().bible.quote(), books("fr-CA").bible.quote())
        assertFailsWith<IllegalArgumentException> { books("zz").book.title() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(BooksFaker(), faker {})) {
            assertTrue(faker.book.title().isNotBlank())
            assertNotEquals("", faker.dune.quotes())
        }
    }
}
