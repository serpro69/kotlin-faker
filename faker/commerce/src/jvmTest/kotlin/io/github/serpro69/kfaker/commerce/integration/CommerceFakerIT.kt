package io.github.serpro69.kfaker.commerce.integration

import io.github.serpro69.kfaker.commerce.CommerceFaker
import io.github.serpro69.kfaker.commerce.faker
import io.github.serpro69.kfaker.test.helper.`every public function in each provider is invoked without exceptions`
import io.github.serpro69.kfaker.test.helper.`faker instance is initialized with custom locale`
import io.github.serpro69.kfaker.test.helper.hasUnresolvedExpression
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldMatch

class CommerceFakerIT :
    DescribeSpec({
        it("generates the named BBAN pattern regardless of dictionary key order") {
            val bank = CommerceFaker().bank
            bank.ibanDetails("AD") shouldMatch Regex("""\d{8}[A-Z0-9]{12}""")
            bank.ibanDetails("ae") shouldMatch Regex("""\d{19}""")
            bank.ibanDetails("") shouldMatch Regex("[A-Z0-9]{8,30}")
        }

        it("accepts only the literal strain that contains a hash") {
            hasUnresolvedExpression("Lime #5") shouldBe false
            for (value in listOf("Lime #", "Lime ##", "#{Cannabis.strains}", "Lime #5 #")) {
                hasUnresolvedExpression(value) shouldBe true
            }
        }

        `every public function in each provider is invoked without exceptions`(CommerceFaker())

        `faker instance is initialized with custom locale` { faker {} }
    })
