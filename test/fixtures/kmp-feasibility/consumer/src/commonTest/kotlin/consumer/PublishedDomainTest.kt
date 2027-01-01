package consumer

import io.github.serpro69.kfaker.FakerConfig
import io.github.serpro69.kfaker.books.BooksFaker
import io.github.serpro69.kfaker.books.provider.Dune
import io.github.serpro69.kfaker.edu.EduFaker
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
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
