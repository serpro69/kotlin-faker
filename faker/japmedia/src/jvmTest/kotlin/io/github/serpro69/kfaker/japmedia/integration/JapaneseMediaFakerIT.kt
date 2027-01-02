package io.github.serpro69.kfaker.japmedia.integration

import io.github.serpro69.kfaker.japmedia.JapaneseMediaFaker
import io.github.serpro69.kfaker.japmedia.faker
import io.github.serpro69.kfaker.test.helper.`every public function in each provider is invoked without exceptions`
import io.github.serpro69.kfaker.test.helper.`faker instance is initialized with custom locale`
import io.github.serpro69.kfaker.test.helper.hasUnresolvedExpression
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class JapaneseMediaFakerIT :
    DescribeSpec({
        `every public function in each provider is invoked without exceptions`(JapaneseMediaFaker())

        it("accepts only the literal planets that contain a hash") {
            for (planet in listOf("Cooler #6", "Cooler #98", "Cooler #256", "Frieza #17", "Frieza #79", "Frieza #448")) {
                hasUnresolvedExpression(planet) shouldBe false
            }
            for (value in listOf("Cooler #", "Cooler ###", "#{DragonBall.planets}", "Frieza #17 #")) {
                hasUnresolvedExpression(value) shouldBe true
            }
        }

        `faker instance is initialized with custom locale` { faker {} }
    })
