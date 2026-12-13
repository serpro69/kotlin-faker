package io.github.serpro69.kfaker

import com.ibm.icu.text.UnicodeSet
import com.ibm.icu.util.LocaleData
import com.ibm.icu.util.ULocale
import io.github.serpro69.kfaker.runtime.asciiString
import io.github.serpro69.kfaker.runtime.choose
import io.github.serpro69.kfaker.runtime.inclusive
import io.github.serpro69.kfaker.runtime.nextLetter
import io.github.serpro69.kfaker.runtime.nextUuid
import io.github.serpro69.kfaker.runtime.randomSublist
import io.github.serpro69.kfaker.runtime.randomSubset
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.Locale
import kotlin.random.Random

/**
 * Wrapper around [Random] that also contains some additional functions not covered by [Random].
 *
 * If two instances of this [RandomService] are created with the same seed, and the same sequence of
 * method calls is made for each, then they will generate and return identical sequences of values.
 *
 * Seeded sequences are for sequential use within one library version. They are unsuitable
 * for cryptographic use. Caller collections must have the same iteration order for replay.
 */
class RandomService internal constructor(
    override val config: FakerConfig,
    internal val random: Random,
) : IRandom {
    internal constructor(config: FakerConfig) : this(config, config.newRandom())

    private val numericCharset = ('0'..'9')

    override fun nextInt() = random.nextInt()

    override fun nextInt(bound: Int) = random.nextInt(bound)

    override fun nextInt(intRange: IntRange) = nextInt(intRange.first, intRange.last)

    override fun nextInt(min: Int, max: Int) = random.inclusive(min, max)

    override fun <T> randomValue(list: List<T>) = random.choose(list)

    override fun <T> randomValue(array: Array<T>) = random.choose(array)

    override fun nextLetter(upper: Boolean) = random.nextLetter(upper)

    override fun randomString(length: Int, numericalChars: Boolean) =
        random.asciiString(length, numericalChars)

    override fun nextBoolean() = random.nextBoolean()

    override fun nextLong() = random.nextLong()

    override fun nextLong(bound: Long) = random.nextLong(bound)

    override fun nextLong(longRange: LongRange) = nextLong(longRange.first, longRange.last)

    override fun nextLong(min: Long, max: Long) = random.inclusive(min, max)

    override fun nextFloat() = random.nextFloat()

    override fun nextDouble() = random.nextDouble()

    override fun nextChar() = nextInt().toChar()

    override fun randomString(
        length: Int,
        locale: Locale,
        indexChars: Boolean,
        auxiliaryChars: Boolean,
        punctuationChars: Boolean,
        numericalChars: Boolean,
    ): String {
        if (length < 1) return "" // base case

        val localeData = LocaleData.getInstance(ULocale.forLocale(locale))
        val mainChars =
            localeData
                .getExemplarSet(UnicodeSet.MIN_VALUE, LocaleData.ES_STANDARD)
                .ranges()
                .flatMap { (it.codepoint..it.codepointEnd).map { code -> Char(code) } }
        val auxChars =
            if (auxiliaryChars) {
                localeData
                    .getExemplarSet(UnicodeSet.MIN_VALUE, LocaleData.ES_AUXILIARY)
                    .ranges()
                    .flatMap { (it.codepoint..it.codepointEnd).map { code -> Char(code) } }
            } else emptyList()
        val idxChars =
            if (indexChars) {
                localeData
                    .getExemplarSet(UnicodeSet.MIN_VALUE, LocaleData.ES_INDEX)
                    .ranges()
                    .flatMap { (it.codepoint..it.codepointEnd).map { code -> Char(code) } }
            } else emptyList()
        val punctChars =
            if (punctuationChars) {
                localeData
                    .getExemplarSet(UnicodeSet.MIN_VALUE, LocaleData.ES_PUNCTUATION)
                    .ranges()
                    .flatMap { (it.codepoint..it.codepointEnd).map { code -> Char(code) } }
            } else emptyList()
        val numChars = if (numericalChars) numericCharset else emptyList()
        val chars = (mainChars + auxChars + idxChars + punctChars + numChars)
        if (chars.isEmpty()) throw NoSuchElementException("No characters for locale $locale")
        return List(length) { randomValue(chars) }.joinToString("")
    }

    override fun randomString(
        min: Int,
        max: Int,
        locale: Locale,
        indexChars: Boolean,
        auxiliaryChars: Boolean,
        punctuationChars: Boolean,
        numericalChars: Boolean,
    ): String {
        val len = nextInt(min, max)
        return randomString(
            len,
            locale,
            indexChars = indexChars,
            auxiliaryChars = auxiliaryChars,
            punctuationChars = punctuationChars,
            numericalChars = numericalChars,
        )
    }

    /** Returns a randomly selected enum entry of type [E]. */
    inline fun <reified E : Enum<E>> nextEnum(): E {
        val x: Int = nextInt(enumValues<E>().size)
        return enumValues<E>()[x]
    }

    override fun <E : Enum<E>> nextEnum(enum: Class<E>): E {
        return randomValue(enum.enumConstants)
    }

    override fun <E : Enum<E>> nextEnum(values: Array<E>): E {
        return randomValue(values)
    }

    override tailrec fun <E : Enum<E>> nextEnum(enum: Class<E>, predicate: (E) -> Boolean): E {
        val enumClass = nextEnum(enum)
        return if (predicate(enumClass)) enumClass else nextEnum(enum, predicate)
    }

    /**
     * Returns a randomly selected enum entry of type [E] excluding a particular enum class by its
     * name.
     */
    inline fun <reified E : Enum<E>> nextEnum(excludeName: String): E {
        do {
            val e: E = nextEnum()
            if (e.name.lowercase() != excludeName.lowercase()) {
                return e
            }
        } while (true)
    }

    override fun nextUUID(): String = random.nextUuid()

    override fun <T> randomSublist(list: List<T>, size: Int, shuffled: Boolean): List<T> =
        random.randomSublist(list, size, shuffled)

    override fun <T> randomSublist(list: List<T>, sizeRange: IntRange, shuffled: Boolean): List<T> =
        random.randomSublist(list, sizeRange, shuffled)

    override fun <T> randomSubset(set: Set<T>, size: Int, shuffled: Boolean): Set<T> =
        random.randomSubset(set, size, shuffled)

    override fun <T> randomSubset(set: Set<T>, sizeRange: IntRange, shuffled: Boolean): Set<T> =
        random.randomSubset(set, sizeRange, shuffled)

    override fun randomPastDate(): OffsetDateTime {
        return randomPastDate(Instant.ofEpochSecond(0))
    }

    override fun randomPastDate(min: Instant): OffsetDateTime {
        val now = Instant.now()
        require(min.isBefore(now))

        return randomDate(min, now.minusMillis(1), ZoneOffset.UTC)
    }

    override fun randomFutureDate(): OffsetDateTime {
        val maxInstant = Instant.now().plus(Duration.ofDays(50 * 365))
        return randomFutureDate(maxInstant)
    }

    override fun randomFutureDate(max: Instant): OffsetDateTime {
        val now = Instant.now()
        require(max.isAfter(now))

        return randomDate(now.plusMillis(1), max, ZoneOffset.UTC)
    }

    override fun randomDate(min: Instant, max: Instant, zoneOffset: ZoneOffset): OffsetDateTime {
        // Keep the existing exclusive timestamp ceiling independent of inclusive Faker ranges.
        val randomSeconds = random.nextLong(min.epochSecond, max.epochSecond)
        val randomInstant = Instant.ofEpochSecond(randomSeconds)

        return OffsetDateTime.ofInstant(randomInstant, zoneOffset)
    }
}
