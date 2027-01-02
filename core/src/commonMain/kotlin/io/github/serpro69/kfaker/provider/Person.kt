package io.github.serpro69.kfaker.provider

import kotlin.jvm.JvmOverloads
import kotlin.random.Random
import kotlin.time.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.todayIn

// Keep the same year limits on all targets even when a host calendar supports a larger range.
private const val MIN_YEAR = -999_999
private const val MAX_YEAR = 999_999

/** Generates dates for people on the owning Faker's random stream. */
class Person internal constructor(private val random: Random) {
    /**
     * Returns a uniformly selected birth date with [age] completed years at [at] (today in UTC by
     * default). February 29 birthdays advance on March 1 in non-leap years. The reference and both
     * anniversary boundaries must fall in years -999999 through 999999.
     */
    @JvmOverloads
    fun birthDate(age: Long, at: LocalDate = Clock.System.todayIn(TimeZone.UTC)): LocalDate {
        require(at.year in (MIN_YEAR + 1)..MAX_YEAR) { "Reference date out of range: $at" }
        require(age in 0L until (at.year - MIN_YEAR).toLong()) { "Age out of range at $at: $age" }

        // Subtract independently so a clamped February 28 cannot hide a valid leap birthday.
        val first = at.minus(age.toInt() + 1, DateTimeUnit.YEAR).toEpochDays() + 1
        val last = at.minus(age.toInt(), DateTimeUnit.YEAR).toEpochDays()
        return LocalDate.fromEpochDays(first + random.nextInt(0, (last - first + 1).toInt()))
    }
}
