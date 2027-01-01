package consumer

import io.github.serpro69.kfaker.Faker
import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/** Runs on artifacts resolved by coordinates. Expected values match core's `CommonFakerTest`. */
class PublishedCoreTest {
    @Test
    fun publishedProvidersShareTheReviewedSeededStream() {
        val faker = createFaker()
        // kotlinx-datetime is not declared here. Core must expose it.
        val reference = LocalDate(2024, 2, 29)
        val values = with(faker) {
            listOf(
                address.city(), color.name(), crypto.md5(), currency.code(), currencySymbol.symbol(),
                file.extension(), gender.types(), idNumber.invalid(), internet.email(),
                measurement.height(), money.amount(1..99), name.name(),
                person.birthDate(30, reference).toString(), phoneNumber.phoneNumber(),
                random.nextInt(1, 1000).toString(), separator.separator(), string.bothify("??-##"),
            )
        }
        assertEquals(
            listOf(
                "Reicherttown", "purple", "54b6d0305935f0e6174635aa0c9fa31d", "PYG", "$", "mp3",
                "Polygender", "020-00-5491", "ernie.turcotte@sanford.test", "foot", "$37.53",
                "Shandra Stamm", "1993-06-23", "(954) 503 4005", "33", " & ", "AN-81",
            ),
            values,
        )
        assertEquals(7649363419283438802L, faker.random.nextLong())
    }

    @Test
    fun everyBundledLocaleIsPublished() {
        // An unknown tag fails, so a locale missing from the artifact cannot fall back to English.
        assertEquals(59, locales.size)
        for (locale in locales) {
            assertTrue(createFaker(locale).address.country().isNotBlank(), locale)
        }
        assertFailsWith<IllegalArgumentException> { createFaker("zz").address.country() }
        assertEquals("Canada", createFaker("fr_CA").address.defaultCountry())
    }

    @Test
    fun uniqueViewsAndClearingWorkThroughThePublishedApi() {
        val faker = createFaker()
        val country = "United States of America"
        assertEquals(country, faker.address.unique.defaultCountry())
        assertFailsWith<RetryLimitException> { faker.address.unique.defaultCountry() }
        faker.unique.configuration { enable(faker::address) }
        assertEquals(country, faker.address.defaultCountry())
        assertFailsWith<RetryLimitException> { faker.address.defaultCountry() }
        faker.unique.clear(faker::address)
        assertEquals(country, faker.address.defaultCountry())
    }

    @Test
    fun patternsAndTimestampsUseThePublishedRuntime() {
        val faker = Faker()
        assertTrue(Regex("[A-C]{2}-[0-9]{3}").matches(faker.string.regexify("[A-C]{2}-\\d{3}")))
        assertFailsWith<IllegalArgumentException> { faker.string.regexify("(?=a)a") }
        val at = Instant.parse("2024-02-29T23:30:00Z")
        assertEquals(at, faker.random.randomDate(at, at).instant)
    }

    private val locales = (
        "ar bg ca ca-CAT da-DK de de-AT de-CH ee en en-AU en-BORK en-CA en-GB en-IND en-KE en-MS " +
            "en-NEP en-NG en-NZ en-PAK en-SG en-TH en-UG en-US en-ZA en-au-ocker es es-AR es-MX fa " +
            "fi-FI fr fr-CA fr-CH he hy id it ja ko lt lv mi-NZ nb-NO nl no pl pt pt-BR ru sk sv th " +
            "tr uk vi zh-CN zh-TW"
        ).split(" ")
}
