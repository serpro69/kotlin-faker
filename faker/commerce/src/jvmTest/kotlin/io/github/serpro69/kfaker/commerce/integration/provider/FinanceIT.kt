package io.github.serpro69.kfaker.commerce.integration.provider

import io.github.serpro69.kfaker.commerce.faker
import io.kotest.assertions.assertSoftly
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

class FinanceIT :
    DescribeSpec({
        describe("Finance Provider") {
            it("keeps slash and L literals and draws placeholder digits before the card range") {
                val owner = faker { fakerConfig { randomSeed = 2 } }
                owner.finance.creditCard("diners_club") shouldBe "/3016-169925-929L/"
            }

            it("uses the same random service for unique ticker defaults and subsequent calls") {
                val owner = faker { fakerConfig { randomSeed = 42 } }
                val replay = faker { fakerConfig { randomSeed = 42 } }
                owner.finance.unique.ticker() shouldBe replay.finance.ticker()
                owner.finance.stockMarket() shouldBe replay.finance.stockMarket()
            }

            val finance = faker {}.finance

            context("regexifying strings") {
                repeat(10) {
                    it("creditCard() does NOT contain regex expressions run#$it") {
                        assertSoftly {
                            finance.creditCard("maestro") shouldNotContain "["
                            finance.creditCard("maestro") shouldNotContain "]"
                            finance.creditCard("maestro") shouldNotContain "{"
                            finance.creditCard("maestro") shouldNotContain "}"
                        }
                    }
                }
            }
        }
    })
