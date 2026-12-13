package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.provider.Person
import io.github.serpro69.kfaker.random.RandomSampling
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.UtcOffset
import kotlinx.datetime.todayIn

class DateGenerationTest {
    private val epoch = Instant.fromEpochSeconds(0)
    private val east = UtcOffset(hours = 5, minutes = 45)

    @Test
    fun birthDateAndTimestampsFollowOneSeededStream() {
        // Task 25 reference words, with day offsets from 1993-03-01 and second offsets from epoch.
        val random = RandomSampling(42)
        val person = Person(random)
        assertEquals(LocalDate(1993, 4, 13), person.birthDate(30, LocalDate(2024, 2, 29)))
        val bounded = random.randomDate(second(-10), second(10), east)
        assertEquals(FakerTimestamp(second(9), east), bounded)
        assertEquals(FakerTimestamp(second(-2), UtcOffset.ZERO), random.randomPastDate(second(-4), epoch))
        assertEquals(FakerTimestamp(second(1), UtcOffset.ZERO), random.randomFutureDate(second(4), epoch))
        assertEquals(701532786141963250L, random.nextLong())
    }

    @Test
    fun birthdayWindowsIncludeEveryEligibleDayExactlyOnce() {
        fun window(at: LocalDate, age: Long, first: LocalDate, last: LocalDate) {
            val count = (last.toEpochDays() - first.toEpochDays() + 1).toInt()
            var index = 0
            val person = Person(object : Random() {
                override fun nextBits(bitCount: Int): Int = error("unexpected draw")

                override fun nextInt(from: Int, until: Int): Int {
                    assertEquals(0, from)
                    assertEquals(count, until)
                    return index++
                }
            })
            repeat(count) {
                assertEquals(LocalDate.fromEpochDays(first.toEpochDays() + it), person.birthDate(age, at))
            }
            assertEquals(count, index)
        }
        window(LocalDate(2024, 2, 29), 0, LocalDate(2023, 3, 1), LocalDate(2024, 2, 29))
        window(LocalDate(2025, 2, 28), 0, LocalDate(2024, 2, 29), LocalDate(2025, 2, 28))
        window(LocalDate(2025, 3, 1), 1, LocalDate(2023, 3, 2), LocalDate(2024, 3, 1))
        window(LocalDate(2024, 2, 29), 4, LocalDate(2019, 3, 1), LocalDate(2020, 2, 29))
        window(LocalDate(2000, 1, 1), 30, LocalDate(1969, 1, 2), LocalDate(1970, 1, 1))
        window(LocalDate(2100, 12, 31), 0, LocalDate(2100, 1, 1), LocalDate(2100, 12, 31))
    }

    @Test
    fun ageBoundsFailBeforeDrawingAndDefaultToUtcToday() {
        val random = RandomSampling(0)
        val person = Person(random)
        val at = LocalDate(2024, 1, 1)
        assertFailsWith<IllegalArgumentException> { person.birthDate(-1, at) }
        assertFailsWith<IllegalArgumentException> { person.birthDate(Long.MAX_VALUE, at) }
        assertFailsWith<IllegalArgumentException> { person.birthDate(0, LocalDate(-999_999, 1, 1)) }
        assertFailsWith<IllegalArgumentException> { person.birthDate(1_999_998, LocalDate(999_999, 1, 1)) }
        assertEquals(-2152535657050944081L, random.nextLong())
        assertEquals(-999_998, person.birthDate(1_999_997, LocalDate(999_999, 12, 31)).year)

        val before = Clock.System.todayIn(TimeZone.UTC)
        val date = person.birthDate(0)
        val after = Clock.System.todayIn(TimeZone.UTC)
        assertTrue(date <= after && date.toEpochDays() >= before.toEpochDays() - 365)
    }

    @Test
    fun fractionalBoundsAndStrictReferencesWorkAcrossTheEpoch() {
        val random = RandomSampling(0)
        val justBefore = Instant.fromEpochSeconds(-1, 999_999_999)
        val justAfter = Instant.fromEpochSeconds(0, 1)
        val west = UtcOffset(hours = -18)
        assertEquals(FakerTimestamp(epoch, west), random.randomDate(justBefore, justAfter, west))
        assertEquals(epoch, random.randomPastDate(epoch, justAfter).instant)
        assertEquals(epoch, random.randomFutureDate(epoch, justBefore).instant)
        assertEquals(second(-1), random.randomPastDate(second(-1), epoch).instant)
        assertEquals(second(1), random.randomFutureDate(second(1), epoch).instant)
        assertEquals(epoch, random.randomDate(epoch, epoch, UtcOffset.ZERO).instant)
        assertEquals(3207296026000306913L, random.nextLong())
    }

    @Test
    fun closedBoundsAndDefaultFutureHorizonIncludeTheLastSecond() {
        val last = object : Random() {
            override fun nextBits(bitCount: Int): Int = error("unexpected bit draw")
            override fun nextLong(from: Long, until: Long): Long = until - 1
        }
        assertEquals(second(2), last.randomDate(epoch, second(2), east).instant)
        assertEquals(second(1), last.randomPastDate(epoch, second(2)).instant)
        assertEquals(second(1_576_800_000), last.randomFutureDate(null, epoch).instant)
    }

    @Test
    fun emptyTimestampIntervalsNeverAdvanceTheStream() {
        val random = RandomSampling(0)
        val fraction = Instant.fromEpochSeconds(0, 1)
        assertFailsWith<IllegalArgumentException> { random.randomPastDate(epoch, epoch) }
        assertFailsWith<IllegalArgumentException> { random.randomFutureDate(fraction, epoch) }
        assertFailsWith<IllegalArgumentException> { random.randomDate(fraction, fraction, east) }
        assertFailsWith<IllegalArgumentException> { random.randomDate(second(2), epoch, east) }
        assertFailsWith<IllegalArgumentException> { random.randomPastDate(fraction, second(1)) }
        assertEquals(-2152535657050944081L, random.nextLong())
    }

    @Test
    fun extremeReferencesCannotWrapOrSaturateIntoTheExcludedEndpoint() {
        val random = RandomSampling(0)
        val earliest = second(Long.MIN_VALUE)
        val latest = second(Long.MAX_VALUE)
        assertFailsWith<IllegalArgumentException> { random.randomPastDate(earliest, earliest) }
        assertFailsWith<IllegalArgumentException> { random.randomFutureDate(null, latest) }
        val lastWhole = second(latest.epochSeconds)
        assertEquals(lastWhole, random.randomFutureDate(null, second(lastWhole.epochSeconds - 1)).instant)
        assertEquals(earliest, random.randomDate(earliest, earliest, east).instant)
        assertEquals(487617019471545679L, random.nextLong())
    }

    @Test
    fun timestampTextKeepsIsoExclusionKeysAndDistinctExtremes() {
        assertEquals("1970-01-01T00:00Z", FakerTimestamp(epoch, UtcOffset.ZERO).toString())
        assertEquals("1970-01-01T05:45:09+05:45", FakerTimestamp(second(9), east).toString())
        val west = UtcOffset(hours = -2)
        assertEquals("1969-12-31T22:00-02:00", FakerTimestamp(epoch, west).toString())
        val leap = Instant.parse("2024-02-29T23:30:00Z")
        assertEquals("2024-03-01T05:15+05:45", FakerTimestamp(leap, east).toString())
        val first = second(Long.MIN_VALUE)
        assertEquals("$first[-02:00]", FakerTimestamp(first, west).toString())
    }

    private fun second(value: Long) = Instant.fromEpochSeconds(value)
}
