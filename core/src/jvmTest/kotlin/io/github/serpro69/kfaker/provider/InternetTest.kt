package io.github.serpro69.kfaker.provider

import com.google.common.net.InetAddresses
import io.github.serpro69.kfaker.Faker
import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import io.github.serpro69.kfaker.helper.isPrivateNet
import io.github.serpro69.kfaker.helper.isReservedNet
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch

class InternetTest :
    DescribeSpec({
        describe("Internet provider") {
            val s = FakerService(Faker())
            val internet = Internet(s, Name(s))

            context("IPv4 address generation") {
                repeat(100) {
                    it("should generate private IPv4 address run#$it") {
                        isPrivateNet(internet.privateIPv4Address()) shouldBe true
                        isReservedNet(internet.privateIPv4Address()) shouldBe true
                        InetAddresses.isInetAddress(internet.privateIPv4Address()) shouldBe true
                    }
                    it("should generate a public IPv4 address run#$it") {
                        isPrivateNet(internet.publicIPv4Address()) shouldBe false
                        isReservedNet(internet.publicIPv4Address()) shouldBe false
                        InetAddresses.isInetAddress(internet.publicIPv4Address()) shouldBe true
                    }
                    it("should generate a random IPv4 address run#$it") {
                        InetAddresses.isInetAddress(internet.iPv4Address()) shouldBe true
                        internet.iPv4Address().split(".").all { s -> s.toInt() in 0..255 } shouldBe
                            true
                    }
                }
            }

            context("IPv6 address generation") {
                repeat(100) {
                    it("should generate a valid IPv6 address run#$it") {
                        InetAddresses.isInetAddress(internet.iPv6Address()) shouldBe true
                    }
                }
            }

            @OptIn(ExperimentalStdlibApi::class)
            context("MacAddress generation") {
                repeat(100) {
                    it("should generate a valid mac-address run#$it") {
                        internet.macAddress() shouldMatch Regex("^([0-9a-f]{2}:){5}[0-9a-f]{2}$")
                        internet.macAddress().split(":").all { s -> s.hexToInt() in 0..255 }
                    }
                    it("should generate a valid mac-address with prefix run#$it") {
                        internet.macAddress("a").split(":").all { s -> s.hexToInt() in 0..255 }
                        internet.macAddress("aa").split(":").all { s -> s.hexToInt() in 0..255 }
                        internet.macAddress("aa:ce").split(":").all { s -> s.hexToInt() in 0..255 }
                        internet.macAddress("aa:ce:").split(":").all { s -> s.hexToInt() in 0..255 }
                    }
                }
            }

            // https://github.com/serpro69/kotlin-faker/issues/285
            context("Local unique provider for a provider with dependencies") {
                it("should build the unique provider without throwing") {
                    val email = internet.unique.email()
                    email shouldMatch Regex(".+@.+")
                }
                it("should return a cached unique provider on repeated access") {
                    val first = internet.unique
                    val second = internet.unique
                    (first === second) shouldBe true
                }
            }

            // https://github.com/serpro69/kotlin-faker/issues/284
            context("Unique email generation") {
                fun uniqueInternet(retryLimit: Int? = null): Faker =
                    Faker(
                            fakerConfig {
                                randomSeed = 284
                                retryLimit?.let { uniqueGeneratorRetryLimit = it }
                            }
                        )
                        .also { faker -> faker.unique.configuration { enable(faker::internet) } }

                it("should generate more emails than there are safe domain suffixes") {
                    val faker = uniqueInternet(retryLimit = 10_000)
                    val emails = List(100) { faker.internet.email() }
                    emails.toSet().size shouldBe emails.size
                }
                it("should generate unique safe emails after replacing the suffix") {
                    val faker = uniqueInternet(retryLimit = 10_000)
                    val emails = List(100) { faker.internet.safeEmail() }
                    emails.toSet().size shouldBe emails.size
                    emails.all { it.endsWith(".test") } shouldBe true
                }
                it("should generate emails after the safe domain suffixes are exhausted") {
                    val faker = uniqueInternet()
                    faker.internet.safeDomainSuffix()
                    faker.internet.safeDomainSuffix()
                    List(100) { faker.internet.email("someone") }.toSet().size shouldBe 100
                    shouldThrow<RetryLimitException> { faker.internet.safeDomainSuffix() }
                }
                it("should not use up safe domain suffixes when generating emails") {
                    val faker = uniqueInternet()
                    repeat(100) { faker.internet.email() }
                    List(2) { faker.internet.safeDomainSuffix() }.toSet() shouldBe
                        setOf("example", "test")
                }
                it("should generate unique emails with the local unique provider") {
                    val uniqueInternet = Faker(fakerConfig { randomSeed = 284 }).internet.unique
                    val emails = List(100) { uniqueInternet.email() }
                    emails.toSet().size shouldBe emails.size
                }
            }
        }
    })
