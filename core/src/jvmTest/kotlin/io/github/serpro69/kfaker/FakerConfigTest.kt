package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.provider.misc.RandomProvider
import io.kotest.assertions.assertSoftly
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.OffsetDateTime
import kotlin.random.Random
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate
import kotlinx.datetime.toKotlinUtcOffset

class FakerConfigTest : DescribeSpec() {

    override fun isolationMode() = IsolationMode.InstancePerLeaf

    init {
        describe("random is set through FakerConfig") {
            val fakerConfig = fakerConfig { random = Random(42) }

            val faker = Faker(fakerConfig)

            val city1 = faker.address.city()
            val name1 = faker.name.name()

            context("random is seeded with the same value") {
                val otherFakerConfig = fakerConfig { random = Random(42) }
                val otherFaker = Faker(otherFakerConfig)

                it("the output of repeated function calls should be the same") {
                    val city2 = otherFaker.address.city()
                    val name2 = otherFaker.name.name()

                    assertSoftly {
                        city2 shouldBe city1
                        name2 shouldBe name1
                    }
                }
            }

            /*            context("Faker is re-initialized without setting Faker.Config.random") {
                Faker.init()

                val rand2 = Faker.Config.random

                it("the output of repeated function calls should be different") {
                    val city2 = Faker.address.city()
                    val name2 = Faker.name.name()

                    assertSoftly {
                        city2 shouldNotBe city1
                        name2 shouldNotBe name1

                        rand2 shouldNotBe rand1
                    }
                }
            }*/
        }

        describe("randomSeed is set through FakerConfig") {
            val fakerConfig = fakerConfig { randomSeed = 42 }

            val faker = Faker(fakerConfig)

            val city1 = faker.address.city()
            val name1 = faker.name.name()

            context("another randomSeed is set with the same value") {
                val otherFakerConfig = fakerConfig { randomSeed = 42 }
                val otherFaker = Faker(otherFakerConfig)

                it("the output of repeated function calls should be the same") {
                    val city2 = otherFaker.address.city()
                    val name2 = otherFaker.name.name()

                    assertSoftly {
                        city2 shouldBe city1
                        name2 shouldBe name1
                    }
                }
            }

            it("reusing the same configuration restarts the sequence for a new owner") {
                val other = Faker(fakerConfig)
                other.address.city() shouldBe city1
                other.name.name() shouldBe name1
                faker.random.nextLong() shouldBe other.random.nextLong()
            }
        }

        it("a scalar seed takes precedence without advancing the supplied source") {
            val supplied = Random(123)
            val config = FakerConfig.builder().withRandomSeed(0).withRandom(supplied).build()
            val faker = Faker(config)
            faker.random.nextInt() shouldBe -501176263
            config.random.nextInt() shouldBe -501176263
            faker.random.nextLong() shouldBe 7960286522194355700L
            supplied.nextLong() shouldBe Random(123).nextLong()
        }

        it("advances standalone class calls and direct reads separately from seeded Fakers") {
            val config = fakerConfig { randomSeed = 0 }
            val owner = Faker(config)
            randomClassInstance<Long>(config) shouldBe -2152535657050944081L
            config.random.nextLong() shouldBe 7960286522194355700L
            owner.random.nextLong() shouldBe -2152535657050944081L
            randomClassInstance(Long::class, config) shouldBe 487617019471545679L
            config.random.nextLong() shouldBe -537132696929009172L
            Faker(config).random.nextLong() shouldBe -2152535657050944081L
            owner.random.nextLong() shouldBe 7960286522194355700L
        }

        it("keeps class settings independent while each factory uses the correct stream") {
            class Item(val id: Long)
            val config = fakerConfig { randomSeed = 0 }
            val owner = Faker(config)
            val fixed = owner.randomClassProvider { namedParameterGenerator("id") { 77L } }
            val generated = owner.randomClassProvider()
            val standalone = randomClassProvider(config)
            fixed.randomClassInstance<Item>().id shouldBe 77L
            generated.randomClassInstance<Item>().id shouldBe -2152535657050944081L
            owner.random.nextLong() shouldBe 7960286522194355700L
            standalone.randomClassInstance<Item>().id shouldBe -2152535657050944081L
            randomClassInstance<Long>(config) shouldBe 7960286522194355700L
            config.random.nextLong() shouldBe 487617019471545679L
        }

        it("interleaved owners advance a shared injected source in call order") {
            val supplied = Random(42)
            val expected = Random(42)
            val config = fakerConfig { random = supplied }
            val first = Faker(config)
            val second = Faker(config)
            first.random.nextInt(17) shouldBe expected.nextInt(17)
            second.random.nextLong() shouldBe expected.nextLong()
            first.randomClassProvider().randomClassInstance<Long>() shouldBe expected.nextLong()
            randomClassProvider(config).randomClassInstance<Long>() shouldBe expected.nextLong()
            randomClassInstance<Long>(config) shouldBe expected.nextLong()
            config.random.nextInt() shouldBe expected.nextInt()
            first.random.nextDouble() shouldBe expected.nextDouble()
            supplied.nextInt() shouldBe expected.nextInt()
        }

        it("retains custom source overrides for bounded integers and range selections") {
            val custom = object : Random() {
                override fun nextBits(bitCount: Int): Int = error("unexpected bit draw")
                override fun nextInt(until: Int) = until - 1
                override fun nextInt(from: Int, until: Int) = from
            }
            val random = Faker(fakerConfig { random = custom }).random
            random.nextInt(10, 12) shouldBe 12
            random.nextInt(10..12) shouldBe 12
            random.nextLetter(false) shouldBe 'a'
            random.randomSublist(listOf(1, 2, 3), 2) shouldBe listOf(1, 2)
            random.randomSubset(linkedSetOf(1, 2, 3)) shouldBe emptySet<Int>()
        }

        it("uses configured tags and one owner stream for ordinary and unique locale strings") {
            val config = fakerConfig {
                locale = "fil_PH"
                randomSeed = 0
            }
            val random = Faker(config).random
            random.randomString(12, "eo", true, true, true, true) shouldBe "DDueAT(‘:N6y"
            random.unique.randomString(min = 4, max = 8) shouldBe "YlzvFVH"
            random.randomString(10, "ff-Adlm", true, true, true, true) shouldBe "𞤛𞤛𞤢‑𞤿𞥅𞤳‑𞤲𞤲"
            random.nextLong() shouldBe -1051217853930060465L
        }

        it("rejects unavailable collection and locale choices before calling a custom source") {
            val noDraws = object : Random() {
                override fun nextBits(bitCount: Int): Int = error("unexpected bit draw")
                override fun nextInt(from: Int, until: Int): Int = error("unexpected range draw")
                override fun nextInt(until: Int): Int = error("unexpected bounded draw")
            }
            val random = Faker(fakerConfig { random = noDraws }).random
            shouldThrow<NoSuchElementException> { random.randomSublist(emptyList<Int>()) }
            shouldThrow<NoSuchElementException> { random.randomSubset(setOf(1), 2) }
            shouldThrow<NoSuchElementException> {
                random.randomString(length = 1, locale = "und", indexChars = false)
            }
        }

        it("can select the last element of a maximum-size list without overflowing the end") {
            val input = object : AbstractList<Int>() {
                override val size = Int.MAX_VALUE
                override fun get(index: Int) = index
            }
            val last = object : Random() {
                override fun nextBits(bitCount: Int): Int = error("unexpected bit draw")
                override fun nextInt(from: Int, until: Int) = until - 1
                override fun nextInt(until: Int): Int = error("expected a two-argument draw")
            }
            val random = Faker(fakerConfig { random = last }).random
            random.randomSublist(input) shouldBe listOf(Int.MAX_VALUE - 1)
        }

        it("uses inclusive intervals and exclusive bounds without drawing on invalid ranges") {
            val random = Faker(fakerConfig { randomSeed = 0 }).random
            shouldThrow<IllegalArgumentException> { random.nextInt(1..0) }
            shouldThrow<IllegalArgumentException> { random.nextLong(1L..0L) }
            shouldThrow<IllegalArgumentException> { random.nextLong(0) }
            random.nextInt(Int.MIN_VALUE..Int.MAX_VALUE) shouldBe -81932881
            random.nextLong(Long.MIN_VALUE, Long.MAX_VALUE) shouldBe -1263085514660420108L
            random.nextLong(7L..7L) shouldBe 7L
            random.nextLong(Long.MAX_VALUE, Long.MAX_VALUE) shouldBe Long.MAX_VALUE
            val config = fakerConfig { randomSeed = 1 }
            Faker(config).random.nextLong(6L..8L) shouldBe 8L
            Faker(config).random.nextLong(6L, 8L) shouldBe 8L
            val start = Instant.fromEpochSeconds(0)
            val end = Instant.fromEpochSeconds(1)
            Faker(config).random.randomDate(start, end).instant shouldBe end
        }

        it("keeps provider construction, class copies and birth dates on one stream") {
            val faker = Faker(fakerConfig { randomSeed = 0 })
            faker.name
            faker.address
            faker.random.nextLong() shouldBe -2152535657050944081L
            val classes = faker.randomClassProvider()
            classes.copy().randomClassInstance<Long>() shouldBe 7960286522194355700L
            classes.new().randomClassInstance<Long>() shouldBe 487617019471545679L
            faker.person.birthDate(30, LocalDate(2025, 5, 1))
            faker.random.nextLong() shouldBe 1961750202426094747L
        }

        it("converts shared dates for JVM constructor parameters on the same stream") {
            // --8<-- [start:java_date_parameters]
            class Event(val birthday: java.time.LocalDate, val start: OffsetDateTime)
            val faker = Faker(fakerConfig { randomSeed = 42 })
            val at = LocalDate(2024, 2, 29)
            val offset = java.time.ZoneOffset.ofHoursMinutes(5, 45).toKotlinUtcOffset()
            val classes = faker.randomClassProvider {
                typeGenerator<java.time.LocalDate> { faker.person.birthDate(30, at).toJavaLocalDate() }
                typeGenerator<OffsetDateTime> {
                    faker.random.randomDate(Instant.fromEpochSeconds(-10), Instant.fromEpochSeconds(10), offset)
                        .toJavaOffsetDateTime()
                }
            }
            val event = classes.randomClassInstance<Event>()
            // --8<-- [end:java_date_parameters]
            event.birthday shouldBe java.time.LocalDate.of(1993, 4, 13)
            event.start shouldBe OffsetDateTime.parse("1970-01-01T05:45:09+05:45")
            val epoch = Instant.fromEpochSeconds(0)
            faker.random.randomPastDate(Instant.fromEpochSeconds(-4), epoch).instant.epochSeconds shouldBe -2L
            faker.random.randomFutureDate(Instant.fromEpochSeconds(4), epoch).instant.epochSeconds shouldBe 1L
            faker.random.nextLong() shouldBe 701532786141963250L
        }

        it("matches global timestamp exclusions against the former JVM offset text") {
            val faker = Faker(fakerConfig { uniqueGeneratorRetryLimit = 0 })
            val offset = java.time.ZoneOffset.ofHours(2).toKotlinUtcOffset()
            val leap = Instant.parse("2024-02-29T23:30:00Z")
            faker.unique.configuration {
                enable(faker::random)
                excludeFromProvider<RandomProvider>("2024-03-01T01:30+02:00")
                excludeFromProvider<RandomProvider> { listOf(Regex("^1970-")) }
            }
            shouldThrow<RetryLimitException> { faker.random.randomDate(leap, leap, offset) }
            shouldThrow<RetryLimitException> { faker.random.randomPastDate(at = Instant.fromEpochSeconds(1)) }
            faker.random.randomDate(leap, leap).instant shouldBe leap
        }

        it("keeps date uniqueness separate from subsets across all timestamp calls") {
            val random = Faker(fakerConfig { uniqueGeneratorRetryLimit = 0 }).random.unique
            val epoch = Instant.fromEpochSeconds(0)
            val value = random.randomDate(epoch, epoch)
            random.clear(RandomProvider.Key.RANDOM_SUBSET)
            shouldThrow<RetryLimitException> { random.randomPastDate(at = Instant.fromEpochSeconds(1)) }
            random.clear(RandomProvider.Key.RANDOM_DATE)
            random.randomFutureDate(epoch, Instant.fromEpochSeconds(-1)) shouldBe value
            shouldThrow<RetryLimitException> { random.randomDate(epoch, epoch) }
        }

        it("retains the JVM domain and user agent aliases") {
            val config = fakerConfig { randomSeed = 0 }
            val internet = Faker(config).internet
            internet.domain(domain = "Åẞ.example") shouldBe "aa.example"
            internet.botUserAgent("DuckDucKBot") shouldBe Faker(config).internet.botUserAgent("duckduckbot")
        }

        it("shares one stream across UUID, MAC, money and ordinary draws") {
            val owner = Faker(fakerConfig { randomSeed = 0 })
            owner.random.nextUUID() shouldBe "afcd1d7b-39a8-40e2-b465-b9a16a9e786e"
            owner.random.unique.nextUUID() shouldBe "4f450980-185d-4406-ac81-4c72a8b88bf8"
            owner.internet.macAddress("a:FF") shouldBe "0a:ff:9b:ea:e1:3c"
            owner.internet.domain(domain = "Å-B.Ö") shouldBe "aa-b.oe"
            owner.random.nextLong() shouldBe 4532161160992623299L
            owner.money.amount(1234..1234) shouldBe "$1,234.01"
            owner.random.nextLong() shouldBe 0xc2d326e0055bdef6uL.toLong()
        }

        it("uses the owner stream for shuffle, character and UUID bytes") {
            val config = fakerConfig { randomSeed = 0 }
            val random = Faker(config).random
            val input = (0..5).toList()
            val expected = listOf(2, 3, 1, 5, 4, 0)
            random.randomSublist(input, 6, shuffled = true) shouldBe expected
            random.nextChar().code shouldBe 0x9abe
            random.nextUUID()
            random.nextLong() shouldBe -884877559730491226L
            val set = linkedSetOf(null, 1, 2, 3, 4, 5)
            Faker(config).random.randomSubset(set, 6, shuffled = true).toList() shouldBe
                listOf(2, 3, 1, 5, 4, null)
        }

        it("uses the same sampler through the public primitive facade") {
            val random = Faker(fakerConfig { randomSeed = 0 }).random
            random.nextInt() shouldBe -501176263
            random.nextLong() shouldBe 7960286522194355700L
            random.nextInt(10) shouldBe 9
            random.nextLong(4611686018427387905L) shouldBe 4074553321498378729L
            random.nextInt(Int.MIN_VALUE, Int.MAX_VALUE) shouldBe -777489253
            random.nextLong(Long.MIN_VALUE..Long.MAX_VALUE) shouldBe -3185277435591613718L
            random.nextInt(-17..19) shouldBe -5
            random.nextLong(-4000000000L, 5000000000L) shouldBe -1981044378L
            random.nextBoolean() shouldBe false
            random.nextFloat().toBits() shouldBe 0x3f73b848
            random.nextDouble().toBits() shouldBe 0x3fd95fbb374f2c4eL
        }
    }
}
