package consumer

import io.github.serpro69.kfaker.FakerConfig
import io.github.serpro69.kfaker.books.BooksFaker
import io.github.serpro69.kfaker.books.provider.Dune
import io.github.serpro69.kfaker.edu.EduFaker

// Like createFaker, these must compile against published common metadata. The publication verifier
// requires every portable domain module to be used in this source set.
fun bookTitle(config: FakerConfig): String = BooksFaker(config).book.title()

fun duneQuote(config: FakerConfig, character: Dune.QuoteCharacter): String =
    BooksFaker(config).dune.quotes(character)

fun universityType(config: FakerConfig): String = EduFaker(config).educator.tertiary.universityType()
