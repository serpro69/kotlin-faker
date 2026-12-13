package io.github.serpro69.kfaker.travel.integration

import io.github.serpro69.kfaker.test.helper.`every public function in each provider is invoked without exceptions`
import io.github.serpro69.kfaker.test.helper.`faker instance is initialized with custom locale`
import io.github.serpro69.kfaker.travel.TravelFaker
import io.github.serpro69.kfaker.travel.faker
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class TravelFakerIT :
    DescribeSpec({
        it("retains the country key in both unique airport views") {
            val owner = faker { fakerConfig { randomSeed = 42 } }.airport
            val replay = faker { fakerConfig { randomSeed = 42 } }.airport
            owner.unitedStates.iataCode.unique.large() shouldBe replay.unitedStates.iataCode.large()
            owner.europeanUnion.iataCode.unique.medium() shouldBe replay.europeanUnion.iataCode.medium()
        }

        `every public function in each provider is invoked without exceptions`(TravelFaker())

        `faker instance is initialized with custom locale` { faker {} }
    })
