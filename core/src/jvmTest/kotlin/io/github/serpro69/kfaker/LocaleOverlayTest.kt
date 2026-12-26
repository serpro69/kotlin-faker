package io.github.serpro69.kfaker

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.collections.shouldBeIn
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldStartWith

class LocaleOverlayTest : DescribeSpec() {
    private val cities = listOf("Karachi", "Lahore", "Islamabad")
    private val overlay =
        """
        {
          "en-PAK": {
            "faker": {
              "address": {
                "city": ["Karachi", "Lahore", "Islamabad"],
                "street_suffix": ["Road", "Chowk"],
                "street_name": ["#{Name.last_name} #{street_suffix}"]
              }
            }
          }
        }
        """
            .trimIndent()

    init {
        describe("a Faker configured with a locale overlay") {
            val faker = faker {
                fakerConfig {
                    locale = "en-PAK"
                    randomSeed = 7
                    localeOverlay(overlay)
                }
            }

            it("uses the overlay data") {
                repeat(20) {
                    faker.address.city() shouldBeIn cities
                    faker.address.streetName().substringAfterLast(' ') shouldBeIn listOf("Road", "Chowk")
                }
            }

            it("keeps the bundled data the overlay does not set") {
                faker.address.state() shouldBeIn
                    listOf(
                        "Balochistan",
                        "Khyber Pakhtunkhwa",
                        "Punjab",
                        "Sindh",
                        "Islamabad Capital Territory",
                        "Azad Jammu and Kashmir",
                        "Gilgit-Baltistan",
                    )
                faker.address.postcode() shouldEndWith "0"
            }

            it("does not change other Faker instances") {
                val plain = faker { fakerConfig { locale = "en-PAK" } }
                val seen = List(50) { plain.address.city() }.toSet()
                (seen - cities.toSet()).isNotEmpty() shouldBe true
            }
        }

        describe("a custom locale defined only by an overlay") {
            it("falls back to English for everything it does not set") {
                val faker = faker {
                    fakerConfig {
                        locale = "en-XYZ"
                        localeOverlay("""{"en-XYZ": {"faker": {"address": {"city": ["Nowhere"]}}}}""")
                    }
                }
                faker.address.city() shouldBe "Nowhere"
                faker.name.firstName().isNotBlank() shouldBe true
            }
        }

        describe("the Java-style builder") {
            it("accepts overlays and rejects invalid ones at build time") {
                val config =
                    FakerConfig.builder()
                        .withLocale("en-PAK")
                        .localeOverlay("""{"en-PAK": {"faker": {"address": {"city": ["Quetta"]}}}}""")
                        .build()
                Faker(config).address.city() shouldBe "Quetta"

                val error =
                    shouldThrow<IllegalArgumentException> {
                        FakerConfig.builder().localeOverlay("""{"en-PAK": {"faker": {"adress": {}}}}""").build()
                    }
                error.message shouldStartWith "Locale overlay #1: unknown category"
            }
        }
    }
}
