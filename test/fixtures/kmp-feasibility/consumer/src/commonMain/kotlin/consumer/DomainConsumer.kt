package consumer

import io.github.serpro69.kfaker.FakerConfig
import io.github.serpro69.kfaker.books.BooksFaker
import io.github.serpro69.kfaker.books.provider.Dune
import io.github.serpro69.kfaker.commerce.CommerceFaker
import io.github.serpro69.kfaker.commerce.provider.StockExchange
import io.github.serpro69.kfaker.creatures.CreaturesFaker
import io.github.serpro69.kfaker.databases.DatabasesFaker
import io.github.serpro69.kfaker.edu.EduFaker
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

// Like createFaker, these must compile against published common metadata. The publication verifier
// requires every portable domain module to be used in this source set.
fun bookTitle(config: FakerConfig): String = BooksFaker(config).book.title()

fun duneQuote(config: FakerConfig, character: Dune.QuoteCharacter): String =
    BooksFaker(config).dune.quotes(character)

fun universityType(config: FakerConfig): String = EduFaker(config).educator.tertiary.universityType()

fun accountNumber(config: FakerConfig, country: String): String =
    CommerceFaker(config).bank.ibanDetails(country)

fun ticker(config: FakerConfig, exchange: StockExchange): String =
    CommerceFaker(config).finance.ticker(exchange)

fun statePlate(config: FakerConfig, state: String): String =
    TechFaker(config).vehicle.licencePlateByState(state)

fun woodpecker(config: FakerConfig): String = CreaturesFaker(config).bird.orderCommonMap.piciformes()

fun quest(config: FakerConfig): String = GamesFaker(config).tarkov.quests.prapor()

fun kamenRider(config: FakerConfig): String = JapaneseMediaFaker(config).kamenRider.heisei.kamenRiders()

fun tableEngine(config: FakerConfig): String = DatabasesFaker(config).mariaDB.engine()

fun spanishTerm(config: FakerConfig): String = HumorFaker(config).chiquito.terms()

fun emoji(config: FakerConfig): String = LoremFaker(config).slackEmoji.emoji()

fun drivingLicense(config: FakerConfig, state: String): String =
    MiscFaker(config).drivingLicense.licenseByState(state)

fun callSign(config: FakerConfig): String = MoviesFaker(config).starWars.callSign()

fun tronQuote(config: FakerConfig, character: TronCharacter): String =
    MoviesFaker(config).tron.quotes(character)

fun bizetOpera(config: FakerConfig): String = MusicFaker(config).opera.french.byGeorgesBizet()

fun friend(config: FakerConfig): String = TvShowsFaker(config).friends.characters()
