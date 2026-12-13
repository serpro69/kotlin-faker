package io.github.serpro69.kfaker.provider

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import kotlin.random.Random
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toJavaLocalDate

class PersonTest :
    DescribeSpec({
        describe("Person provider") {
            val person = Person(Random(42))

            context("birthDate(age) fun") {
                repeat(366) {
                    it("should generate a random birthDate based on the age run#$it") {
                        val before = java.time.LocalDate.now(ZoneOffset.UTC)
                        val date = person.birthDate(36).toJavaLocalDate()
                        val after = java.time.LocalDate.now(ZoneOffset.UTC)
                        listOf(before, after).any { ChronoUnit.YEARS.between(date, it) == 36L } shouldBe true
                    }
                }

                it("should generate same birth-dates with the same random seed") {
                    val p1 = Person(Random(42))
                    val p2 = Person(Random(42))
                    val at = LocalDate(2024, 2, 29)
                    p1.birthDate(30, at) shouldBe p2.birthDate(30, at)
                }
            }

            context("birthDate(age, at) fun") {
                val start = LocalDate(2024, 2, 29)

                repeat(366) {
                    it("should generate a random birthDate with age at certain date run#$it") {
                        val date = person.birthDate(36, start).toJavaLocalDate()
                        ChronoUnit.YEARS.between(date, start.toJavaLocalDate()) shouldBe 36
                    }
                }

                repeat(366) {
                    it("should generate a random birthDate with age 0 run#$it") {
                        val at = LocalDate(2021, 1, 1)
                        val bd = person.birthDate(0, at).toJavaLocalDate()
                        ChronoUnit.YEARS.between(bd, at.toJavaLocalDate()) shouldBe 0
                    }
                }
            }
        }
    })
