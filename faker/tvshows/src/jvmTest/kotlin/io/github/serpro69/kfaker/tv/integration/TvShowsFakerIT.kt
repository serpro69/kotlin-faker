package io.github.serpro69.kfaker.tv.integration

import io.github.serpro69.kfaker.test.helper.`every public function in each provider is invoked without exceptions`
import io.github.serpro69.kfaker.test.helper.`faker instance is initialized with custom locale`
import io.github.serpro69.kfaker.test.helper.hasUnresolvedExpression
import io.github.serpro69.kfaker.tv.TvShowsFaker
import io.github.serpro69.kfaker.tv.faker
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe

class TvShowsFakerIT :
    DescribeSpec({
        `every public function in each provider is invoked without exceptions`(TvShowsFaker())

        `faker instance is initialized with custom locale` { faker {} }

        it("accepts only the literal South Park titles that start with a hash") {
            for (title in listOf("#REHASH", "#HappyHolograms")) {
                hasUnresolvedExpression(title) shouldBe false
            }
            for (value in listOf("#REHASH #", "#{SouthPark.episodes}", "Episode ##")) {
                hasUnresolvedExpression(value) shouldBe true
            }
        }
    })
