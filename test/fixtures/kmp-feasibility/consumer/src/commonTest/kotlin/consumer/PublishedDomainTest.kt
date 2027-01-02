package consumer

import io.github.serpro69.kfaker.FakerConfig
import io.github.serpro69.kfaker.books.BooksFaker
import io.github.serpro69.kfaker.books.provider.Dune
import io.github.serpro69.kfaker.commerce.CommerceFaker
import io.github.serpro69.kfaker.commerce.provider.StockExchange
import io.github.serpro69.kfaker.creatures.CreaturesFaker
import io.github.serpro69.kfaker.databases.DatabasesFaker
import io.github.serpro69.kfaker.edu.EduFaker
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import io.github.serpro69.kfaker.games.GamesFaker
import io.github.serpro69.kfaker.humor.HumorFaker
import io.github.serpro69.kfaker.japmedia.JapaneseMediaFaker
import io.github.serpro69.kfaker.lorem.LoremFaker
import io.github.serpro69.kfaker.misc.MiscFaker
import io.github.serpro69.kfaker.movies.MoviesFaker
import io.github.serpro69.kfaker.movies.provider.TronCharacter
import io.github.serpro69.kfaker.music.MusicFaker
import io.github.serpro69.kfaker.tech.TechFaker
import io.github.serpro69.kfaker.tv.TvShowsFaker
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** This build declares only the domain modules. Core types and dictionaries arrive through them. */
class PublishedDomainTest {
    private fun config(tag: String = "en"): FakerConfig = fakerConfig {
        locale = tag
        randomSeed = 0L
        uniqueGeneratorRetryLimit = 100
    }

    @Test
    fun domainFakersUseCoreWithoutDeclaringIt() {
        val books = BooksFaker(config())
        assertEquals("Dance Dance Dance", books.book.title())
        assertEquals("Dr. Parthenia Nader", books.book.author())
        assertEquals("Poritrin", books.dune.planets())
        assertEquals("Dance Dance Dance", bookTitle(config()))
        val quote = duneQuote(config(), Dune.QuoteCharacter.MAPES)
        assertTrue(quote.startsWith("Before I do your bidding"))

        val edu = EduFaker(config())
        assertEquals("Criminology 547", edu.educator.courseName())
        assertEquals("Southern Botsford", edu.university.name())
        // The deepest nested provider uses a three-part dictionary key.
        assertTrue(Regex("[1-5][0-9]{2}").matches(edu.educator.tertiary.degree.courseNumber()))

        // Both families start at the same point of the stream and use the same name dictionary.
        assertEquals(createFaker().name.name(), BooksFaker(config()).book.author())
    }

    @Test
    fun patternProvidersUsePublishedGrammarAndArguments() {
        val commerce = CommerceFaker(config())
        assertEquals("JABM70309016317752", commerce.bank.ibanDetails("gb"))
        assertEquals("/449180190288L/", commerce.finance.creditCard("visa"))
        assertEquals("Barrows-Carter", commerce.company.name())
        assertEquals("Huangshan Maofeng", commerce.tea.variety.green())
        assertEquals("JABM70309016317752", accountNumber(config(), "GB"))
        assertEquals("CVX", ticker(config(), StockExchange.NYSE))

        val tech = TechFaker(config())
        assertEquals("0RQX94", tech.vehicle.licencePlateByState("MT"))
        assertEquals("0.9.0", tech.app.version())
        assertEquals("Ledner Group", tech.app.author())
        assertEquals("Plan 9 Fourth Edition", tech.computer.os.plan9())
        assertEquals("0RQX94", statePlate(config(), "MT"))
        val regional = statePlate(config("es"), "AB")
        assertTrue(Regex("AB[0-9]{4}[A-PS-Z]{1,2}").matches(regional), regional)
    }

    @Test
    fun secondaryDictionariesAndNestedProvidersArePublished() {
        val creatures = CreaturesFaker(config())
        assertEquals("Spanish Mustang", creatures.horse.breed())
        assertEquals("lined breast Larks", creatures.bird.plausibleCommonNames())
        assertEquals("Flicker", creatures.bird.orderCommonMap.piciformes())
        assertEquals("Toucanet", woodpecker(config()))

        val games = GamesFaker(config())
        // This dictionary's file name differs from its key.
        assertEquals("Cannon Cart", games.clashOfClans.troops())
        assertEquals("Illustrious Maverick Brain", games.superhero.name())
        assertEquals("Link's Awakening", games.zelda.games())
        assertEquals("BP Depot", games.tarkov.quests.prapor())
        assertEquals("The Bunker - Part 2", quest(config()))

        val media = JapaneseMediaFaker(config())
        assertEquals("Gelbo", media.dragonBall.planets())
        assertEquals("Kamen Rider Marika", media.kamenRider.heisei.kamenRiders())
        assertEquals("Jōgan", media.naruto.eyes())
        assertEquals("Kamen Rider Wizard", kamenRider(config()))
        // Unicode dictionary text survives publication on every target.
        val translated = JapaneseMediaFaker(config("ja")).naruto.characters()
        assertTrue(Regex("[\\u3040-\\u30ff\\u4e00-\\u9fff]").containsMatchIn(translated), translated)
    }

    @Test
    fun literalTextAndArgumentsArePublished() {
        val databases = DatabasesFaker(config("uk"))
        assertEquals("FEDERATED", databases.mySQL.engine())
        assertEquals("BOX", databases.postgreSQL.dataType())
        assertEquals("uk.UTF-8", databases.postgreSQL.collation())
        // Uses core's common timestamps, which reach this build only through the domain module.
        val objectId = databases.database.mongodbObjectId()
        assertTrue(Regex("^[0-9a-f]{1,8}0{16}$").matches(objectId), objectId)
        assertEquals("MyISAM", tableEngine(config()))

        val humor = HumorFaker(config())
        assertEquals(
            "Chuck Norris doesn't need to know about class factory pattern. He can instantiate interfaces.",
            humor.chuckNorris.fact(),
        )
        assertEquals(
            "When someone hands you a flyer, it's like they're saying here you throw this away.",
            humor.mitchHedberg.quote(),
        )
        assertEquals("Sesuar", spanishTerm(config()))

        // Hashes and question marks are values here, not placeholders.
        val lorem = LoremFaker(config())
        assertEquals("?", lorem.lorem.punctuation())
        assertEquals(":checkered_flag:", lorem.slackEmoji.emoji())
        assertEquals("#####", lorem.markdown.headers())
        assertEquals(":beryl:", emoji(config()))

        val misc = MiscFaker(config())
        assertEquals("T94703090", misc.drivingLicense.license())
        assertEquals("AB-", misc.blood.group())
        assertEquals("Grandson", misc.relationship.familial())
        assertEquals("D094703090163", drivingLicense(config(), "florida"))
    }

    @Test
    fun screenAndMusicProvidersArePublished() {
        val movies = MoviesFaker(config())
        assertEquals("Rogue 4", movies.starWars.callSign())
        assertEquals("Kill him!", movies.tron.quotes(TronCharacter.SARK))
        assertEquals(
            "Your feeble skills are no match for the power of the Dark Side.",
            movies.starWars.quote(),
        )
        assertEquals("Vertigo", movies.movie.title())
        assertEquals("Rogue 4", callSign(config()))
        val sark = "Busy dying, you worn out excuse for an old program?"
        assertEquals(sark, tronQuote(config(), TronCharacter.SARK))

        val music = MusicFaker(config())
        assertEquals("Der Graf von Gleichen", music.opera.german.byFranzSchubert())
        assertEquals("Travis Scott", music.hipHop.artist())
        assertEquals("Kim Sung-kyu", music.kPop.solo())
        assertEquals("A Memory of Two Mondays", music.theater.play())
        assertEquals("La jolie fille de Perth", bizetOpera(config()))

        val shows = TvShowsFaker(config())
        assertEquals("Jared Has Aides", shows.southPark.episodes())
        assertEquals("http://raviga.com", shows.siliconValley.urls())
        assertEquals("Heavy D", shows.freshPriceOfBelAir.actors())
        assertEquals(
            "Two Cars in Every Garage and Three Eyes on Every Fish",
            shows.simpsons.episodeTitles(),
        )
        assertEquals("Rachel Green", friend(config()))
        // Translated quotes survive publication on every target.
        val translated = MoviesFaker(config("uk")).yoda.quotes()
        assertTrue(Regex("[\\u0400-\\u04ff]").containsMatchIn(translated), translated)
    }

    @Test
    fun domainLocalesAndUniqueViewsUsePublishedDictionaries() {
        assertEquals("Le Couloir de tous les mépris", BooksFaker(config("fr-CA")).book.title())
        assertEquals("Technische", EduFaker(config("de_AT")).university.prefix())
        val expected = setOf("College", "TAFE", "Technical College", "University")
        assertContains(expected, universityType(config()))
        val types = EduFaker(config()).educator.tertiary.unique
        assertEquals(expected, List(4) { types.universityType() }.toSet())
        assertFailsWith<RetryLimitException> { types.universityType() }
    }
}
