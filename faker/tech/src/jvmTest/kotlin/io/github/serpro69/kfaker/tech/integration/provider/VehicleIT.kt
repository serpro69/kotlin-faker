package io.github.serpro69.kfaker.tech.integration.provider

import io.github.serpro69.kfaker.tech.faker
import io.kotest.assertions.assertSoftly
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

class VehicleIT :
    DescribeSpec({
        describe("Vehicle Provider") {
            it("substitutes MT digits and uppercase letters before expanding the range") {
                val owner = faker { fakerConfig { randomSeed = 5 } }
                // [1-4]#-#{4}? becomes [1-4]4-3{4}F before generation.
                owner.vehicle.licencePlateByState("MT") shouldBe "24-3333F"
            }

            val vehicle = faker {}.vehicle

            context("regexifying strings") {
                repeat(10) {
                    it("licensePlateByState() does NOT contain regex expressions run#$it") {
                        assertSoftly {
                            vehicle.licencePlateByState("MT") shouldNotContain "["
                            vehicle.licencePlateByState("MT") shouldNotContain "]"
                        }
                    }
                }
            }
        }
    })
