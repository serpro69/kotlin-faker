package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.*
import kotlinx.datetime.LocalDate

/** Uses [Faker] the way a shared consumer does, through its constructors, DSL and properties. */
class CommonFakerTest {
    private fun seeded() = faker { fakerConfig { randomSeed = 0L } }

    private val birthdayReference = LocalDate(2024, 2, 29)

    /** One call through each of the seventeen provider properties, in a fixed order. */
    private fun Faker.sample() = listOf(
        address.city(),
        color.name(),
        crypto.md5(),
        currency.code(),
        currencySymbol.symbol(),
        file.extension(),
        gender.types(),
        idNumber.invalid(),
        internet.email(),
        measurement.height(),
        money.amount(1..99),
        name.name(),
        person.birthDate(30, birthdayReference).toString(),
        phoneNumber.phoneNumber(),
        random.nextInt(1, 1000).toString(),
        separator.separator(),
        string.bothify("??-##"),
    )

    @Test
    fun everyProviderPropertyDrawsFromTheOwnerStream() {
        val faker = seeded()
        // Recorded from the JVM facade before it moved to common sources.
        assertEquals(
            listOf(
                "Reicherttown", "purple", "54b6d0305935f0e6174635aa0c9fa31d", "PYG", "$", "mp3",
                "Polygender", "020-00-5491", "ernie.turcotte@sanford.test", "foot", "$37.53",
                "Shandra Stamm", "1993-06-23", "(954) 503 4005", "33", " & ", "AN-81",
            ),
            faker.sample(),
        )
        assertEquals(7649363419283438802L, faker.random.nextLong())
    }

    @Test
    fun providersAreCreatedOnceWithoutDrawing() {
        val warmed = seeded()
        // Initialize in a different order from the first use in sample().
        fun providers() = with(warmed) {
            listOf(
                string, separator, random, phoneNumber, person, name, money, measurement, internet,
                idNumber, gender, file, currencySymbol, currency, crypto, color, address,
            )
        }
        val created = providers()
        created.zip(providers()).forEach { (first, second) -> assertSame(first, second) }
        assertEquals(seeded().sample(), warmed.sample())
    }

    @Test
    fun constructorsAndDslApplyTheSameConfiguration() {
        for (defaults in listOf(Faker(), faker {})) {
            assertEquals("en", defaults.random.config.locale)
            assertEquals("United States of America", defaults.address.defaultCountry())
            assertTrue(defaults.name.name().isNotBlank())
        }
        val config = fakerConfig {
            locale = "fr_CA"
            randomSeed = 0L
        }
        val built = faker {
            fakerConfig {
                locale = "fr_CA"
                randomSeed = 0L
            }
        }
        for (faker in listOf(Faker(config), built)) {
            assertEquals("Y0B7T3", faker.address.postcode())
            assertEquals("Canada", faker.address.defaultCountry())
            assertEquals(300, faker.random.nextInt(1, 1000))
        }
    }

    @Test
    fun uniqueValuesBelongToOneFaker() {
        fun owner() = faker {
            fakerConfig {
                randomSeed = 0L
                uniqueGeneratorRetryLimit = 1
            }
        }
        val first = owner()
        val second = owner()
        first.unique.configuration { enable(first::address) }
        val country = "United States of America"
        assertEquals(country, first.address.defaultCountry())
        assertFailsWith<RetryLimitException> { first.address.defaultCountry() }
        repeat(2) { assertEquals(country, second.address.defaultCountry()) }
        first.unique.clear(first::address)
        assertEquals(country, first.address.defaultCountry())

        assertEquals(country, second.address.unique.defaultCountry())
        assertFailsWith<RetryLimitException> { second.address.unique.defaultCountry() }
        assertEquals(country, second.address.defaultCountry())
    }
}
