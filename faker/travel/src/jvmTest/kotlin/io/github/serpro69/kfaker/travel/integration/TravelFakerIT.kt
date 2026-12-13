package io.github.serpro69.kfaker.travel.integration

import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.test.helper.`every public function in each provider is invoked without exceptions`
import io.github.serpro69.kfaker.test.helper.`faker instance is initialized with custom locale`
import io.github.serpro69.kfaker.travel.TravelFaker
import io.github.serpro69.kfaker.travel.faker
import io.github.serpro69.kfaker.travel.provider.IataCode
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class TravelFakerIT :
    DescribeSpec({
        it("uses one IataCode identity and distinct country keys for global exclusions") {
            val owner = faker {
                fakerConfig {
                    randomSeed = 42
                    uniqueGeneratorRetryLimit = 1
                }
            }
            val eu = owner.airport.europeanUnion
            val us = owner.airport.unitedStates
            owner.unique.configuration {
                enable(eu::iataCode)
                excludeFromFunction<IataCode>("european_union\$iata_code\$large", Regex(".*"))
            }
            shouldThrow<RetryLimitException> { eu.iataCode.large() }
            us.iataCode.large()
            owner.unique.configuration { excludeFromProvider<IataCode> { listOf(Regex(".*")) } }
            shouldThrow<RetryLimitException> { eu.iataCode.medium() }
            shouldThrow<RetryLimitException> { us.iataCode.medium() }
            owner.unique.clear(eu::iataCode)
            eu.iataCode.large()
            us.iataCode.small()
            shouldThrow<NoSuchElementException> { eu.iataCode.small() }
            shouldThrow<NoSuchElementException> { eu.iataCode.unique.small() }
        }

        it("retains the country key in both unique airport views") {
            val owner = faker { fakerConfig { randomSeed = 42 } }.airport
            val replay = faker { fakerConfig { randomSeed = 42 } }.airport
            owner.unitedStates.iataCode.unique.large() shouldBe replay.unitedStates.iataCode.large()
            owner.europeanUnion.iataCode.unique.medium() shouldBe replay.europeanUnion.iataCode.medium()
        }

        `every public function in each provider is invoked without exceptions`(TravelFaker())

        `faker instance is initialized with custom locale` { faker {} }
    })
