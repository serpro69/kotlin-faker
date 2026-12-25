package io.github.serpro69.kfaker

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.UtcOffset

/** Provides functionality similar to [kotlin.random.Random]. */
interface IRandom {
    val config: FakerConfig

    /**
     * Returns the next pseudorandom, uniformly distributed [Int] value from this [random] number
     * generator's sequence.
     */
    fun nextInt(): Int

    /**
     * Returns a pseudorandom, uniformly distributed [Int] value between `0` (inclusive) and the
     * specified [bound] (exclusive), drawn from this [random] number generator's sequence.
     */
    fun nextInt(bound: Int): Int

    /**
     * Returns a pseudorandom, uniformly distributed [Int] value within the specified int [range]
     * (inclusive), drawn from this [random] number generator's sequence.
     */
    fun nextInt(intRange: IntRange): Int

    /**
     * Returns a pseudorandom, uniformly distributed [Int] value between [min] (inclusive) and [max]
     * (inclusive), drawn from this [random] number generator's sequence.
     */
    fun nextInt(min: Int, max: Int): Int

    /** Returns a pseudo-randomly selected value from the [list] of values. */
    fun <T> randomValue(list: List<T>): T

    /** Returns a pseudo-randomly selected value from the [array] of values. */
    fun <T> randomValue(array: Array<T>): T

    /**
     * Returns the next pseudorandom, uniformly distributed [Char] value that corresponds to a
     * letter in the English alphabet.
     *
     * @param upper returns the [Char] in upper-case if set to `true`, and in lower-case otherwise
     */
    fun nextLetter(upper: Boolean): Char

    /**
     * Returns [String] with the specified [length] consisting of a pseudo-randomly generated
     * English alphabet letters and optional [numericalChars], or an empty string for a `length <
     * 1`.
     *
     * @param length the length of the resulting string. Default: `24`
     * @param numericalChars add additional numerical chars from 0 to 9 to the resulting string.
     *   Default: `true`
     */
    fun randomString(length: Int = 24, numericalChars: Boolean = true): String

    /**
     * Returns the next pseudorandom, uniformly distributed [Boolean] value from this random number
     * generator's sequence.
     *
     * The values `true` and `false` are produced with (approximately) equal probability.
     */
    fun nextBoolean(): Boolean

    /**
     * Returns the next pseudorandom, uniformly distributed [Long] value from this [random] number
     * generator's sequence.
     */
    fun nextLong(): Long

    /**
     * Returns a pseudorandom, uniformly distributed [Long] value between `0` (inclusive), and the
     * specified [bound] value (exclusive), drawn from this [random] number generator's sequence.
     *
     * @throws IllegalArgumentException if `bound <= 0`
     */
    fun nextLong(bound: Long): Long

    /**
     * Returns a pseudorandom, uniformly distributed [Long] value within the specified [longRange]
     * (inclusive), drawn from this [random] number generator's sequence.
     */
    fun nextLong(longRange: LongRange): Long

    /**
     * Returns a pseudorandom, uniformly distributed [Long] value between [min] (inclusive) and
     * [max] (inclusive), drawn from this [random] number generator's sequence.
     */
    fun nextLong(min: Long, max: Long): Long

    /**
     * Returns the next pseudorandom, uniformly distributed [Float] value between `0.0` and `1.0`
     * from this [random] number generator's sequence.
     */
    fun nextFloat(): Float

    /**
     * Returns the next pseudorandom, uniformly distributed [Double] value between `0.0` and `1.0`
     * from this [random] number generator's sequence.
     */
    fun nextDouble(): Double

    /**
     * Returns the next pseudorandom, uniformly distributed [Char] value, from this [random] number
     * generator's sequence.
     */
    fun nextChar(): Char

    /**
     * Draws [length] Unicode code points from the standard exemplars of [locale]. Include
     * auxiliary, index, punctuation and ASCII digits in that order when enabled. A supplementary
     * character occupies two UTF-16 units. Nonpositive lengths return an empty string.
     *
     * Tags accept hyphens or underscores and fall back to parent tags. Use "und" for the root.
     * @throws IllegalArgumentException if the language is unknown for a positive length.
     * @throws NoSuchElementException if the selected sets are empty for a positive length.
     */
    fun randomString(
        length: Int = 24,
        locale: String = config.locale,
        indexChars: Boolean = true,
        auxiliaryChars: Boolean = false,
        punctuationChars: Boolean = false,
        numericalChars: Boolean = false,
    ): String

    /**
     * Draws a length from [min] through [max] inclusive, then applies the same locale,
     * character options and failure rules as the fixed-length overload.
     */
    fun randomString(
        min: Int,
        max: Int,
        locale: String = config.locale,
        indexChars: Boolean = true,
        auxiliaryChars: Boolean = false,
        punctuationChars: Boolean = false,
        numericalChars: Boolean = false,
    ): String

    /** Returns a pseudo-randomly selected enum entry of type [E]. */
    fun <E : Enum<E>> nextEnum(enum: Class<E>): E

    /** Returns a pseudo-randomly selected enum entry from an [Array] of [E] type [values]. */
    fun <E : Enum<E>> nextEnum(values: Array<E>): E

    /** Returns a pseudo-randomly selected [enum] class of type [E] based on [predicate] for [E]. */
    fun <E : Enum<E>> nextEnum(enum: Class<E>, predicate: (E) -> Boolean): E

    /** Returns a lowercase version 4 UUID (8-4-4-4-12) from 16 bytes of this generator. */
    fun nextUUID(): String

    /**
     * Selects a contiguous view of a nonempty [list]. A positive [size] fixes its length.
     * Otherwise the start and exclusive end are both drawn, allowing an empty result.
     * An empty input or oversized selection throws [NoSuchElementException].
     * With [shuffled], draw the boundaries first and take the view from a shuffled copy.
     */
    fun <T> randomSublist(list: List<T>, size: Int = 0, shuffled: Boolean = false): List<T>

    /**
     * Draws a size from the inclusive [sizeRange], then selects a sublist as above, including
     * the random end for nonpositive sizes. An empty range throws [IllegalArgumentException].
     */
    fun <T> randomSublist(list: List<T>, sizeRange: IntRange, shuffled: Boolean = false): List<T>

    /**
     * Selects a slice of a nonempty [set] with the same size and shuffle rules as [randomSublist].
     * The result iterates in slice order. Replay requires identical input iteration order.
     */
    fun <T> randomSubset(set: Set<T>, size: Int = 0, shuffled: Boolean = false): Set<T>

    /** Draws an inclusive size from [sizeRange], then applies the same set selection rules. */
    fun <T> randomSubset(set: Set<T>, sizeRange: IntRange, shuffled: Boolean = false): Set<T>

    /**
     * Samples a whole second in `[min, at)` at UTC, starting at the Unix epoch by default.
     * Supply [at] for reproducibility. An interval without a whole second is rejected.
     */
    fun randomPastDate(
        min: Instant = Instant.fromEpochSeconds(0),
        at: Instant = Clock.System.now(),
    ): FakerTimestamp

    /**
     * Samples a whole second in `(at, max]` at UTC. A null [max] uses [at] plus 18,250 days.
     * Supply [at] for reproducibility. An interval without a whole second is rejected.
     */
    fun randomFutureDate(max: Instant? = null, at: Instant = Clock.System.now()): FakerTimestamp

    /**
     * Samples a whole second between [min] and [max], both inclusive, with the given [zoneOffset].
     * Throws [IllegalArgumentException] if no whole second lies in the interval.
     */
    fun randomDate(min: Instant, max: Instant, zoneOffset: UtcOffset = UtcOffset.ZERO): FakerTimestamp
}
