package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.runtime.inclusive
import kotlin.random.Random
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.datetime.UtcOffset

/** A generated instant and its fixed offset. Generation uses whole seconds. */
data class FakerTimestamp(val instant: Instant, val offset: UtcOffset) {
    /** Preserve OffsetDateTime text for exact and regex exclusions, including omitted zero seconds. */
    override fun toString(): String {
        // Render the local fields without depending on a target's narrower LocalDateTime range.
        val seconds = instant.epochSeconds + offset.totalSeconds
        val local = Instant.fromEpochSeconds(seconds, instant.nanosecondsOfSecond)
        // At the extremes, shifting can saturate. Keep the original instant and offset distinct.
        if (local.epochSeconds != seconds) return "$instant[$offset]"
        return local.toString().removeSuffix("Z").removeSuffix(":00") + offset
    }
}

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
