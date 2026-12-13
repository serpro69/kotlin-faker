package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.runtime.inclusive
import kotlin.random.Random
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.datetime.UtcOffset

/** A generated instant and its fixed offset. Generation uses whole seconds. */
data class FakerTimestamp(val instant: Instant, val offset: UtcOffset)

internal fun Random.randomDate(min: Instant, max: Instant, zoneOffset: UtcOffset): FakerTimestamp =
    timestamp(min.ceilSecond(), max.epochSeconds, zoneOffset)

internal fun Random.randomPastDate(min: Instant, at: Instant): FakerTimestamp =
    timestamp(min.ceilSecond(), at.ceilSecond() - 1, UtcOffset.ZERO)

internal fun Random.randomFutureDate(max: Instant?, at: Instant): FakerTimestamp =
    timestamp(at.epochSeconds + 1, (max ?: at + 18_250.days).epochSeconds, UtcOffset.ZERO)

private fun Instant.ceilSecond(): Long =
    if (nanosecondsOfSecond == 0) epochSeconds else epochSeconds + 1

private fun Random.timestamp(first: Long, last: Long, offset: UtcOffset): FakerTimestamp {
    require(first <= last) { "No whole second in epoch range $first..$last" }
    return FakerTimestamp(Instant.fromEpochSeconds(inclusive(first, last)), offset)
}
