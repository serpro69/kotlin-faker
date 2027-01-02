package io.github.serpro69.kfaker.random

import kotlin.random.Random

/**
 * Faker's seeded stream. Extending Random keeps the JVM bridges on the same stream.
 * Each scalar consumes a whole word, plus any rejected words. No unused bits are buffered.
 * Bounds are exclusive; the explicitly named *InRange operations include both endpoints.
 * See the Task 25 sampling specification in docs/feat/wip/kotlin-multiplatform/feasibility.md.
 */
internal class RandomSampling(private val words: RandomWords) : Random() {
    constructor(seed: Long) : this(SplitMix64(seed))

    override fun nextBits(bitCount: Int): Int {
        require(bitCount in 0..32)
        return if (bitCount == 0) 0 else nextInt() ushr (32 - bitCount)
    }

    override fun nextInt(): Int = (words.nextWord() shr 32).toInt()

    override fun nextLong(): Long = words.nextWord().toLong()

    override fun nextBoolean(): Boolean = (words.nextWord() shr 63) != 0uL

    override fun nextInt(until: Int): Int {
        require(until > 0) { "bound must be positive: $until" }
        return below(until.toULong()).toInt()
    }

    override fun nextLong(until: Long): Long {
        require(until > 0) { "bound must be positive: $until" }
        return below(until.toULong()).toLong()
    }

    override fun nextInt(from: Int, until: Int): Int {
        require(from < until)
        return intInRange(from, until - 1)
    }

    override fun nextLong(from: Long, until: Long): Long {
        require(from < until)
        return longInRange(from, until - 1)
    }

    fun intInRange(first: Int, last: Int): Int {
        require(first <= last) { "empty Int range: $first..$last" }
        val width = (last.toLong() - first.toLong() + 1).toULong()
        return (first.toLong() + below(width).toLong()).toInt()
    }

    fun longInRange(first: Long, last: Long): Long {
        require(first <= last) { "empty Long range: $first..$last" }
        val width = last.toULong() - first.toULong() + 1uL
        // Only the complete signed Long interval has width 2^64, represented here by zero.
        val offset = if (width == 0uL) words.nextWord() else below(width)
        return (first.toULong() + offset).toLong()
    }

    override fun nextFloat(): Float = (words.nextWord() shr 40).toInt() / 16777216.0f

    override fun nextDouble(): Double = (words.nextWord() shr 11).toLong() / 9007199254740992.0

    override fun nextBytes(size: Int): ByteArray {
        require(size >= 0) { "size must be nonnegative: $size" }
        return nextBytes(ByteArray(size))
    }

    override fun nextBytes(array: ByteArray, fromIndex: Int, toIndex: Int): ByteArray {
        require(fromIndex >= 0 && fromIndex <= toIndex && toIndex <= array.size)
        var index = fromIndex
        while (index < toIndex) {
            var word = words.nextWord()
            repeat(minOf(8, toIndex - index)) {
                array[index++] = word.toByte()
                word = word shr 8
            }
        }
        return array
    }

    private fun below(bound: ULong): ULong {
        // Discard the short prefix so each residue has exactly floor(2^64 / bound) preimages.
        val threshold = (0uL - bound) % bound
        while (true) {
            val word = words.nextWord()
            if (word >= threshold) return word % bound
        }
    }
}

internal fun <T> Random.shuffled(values: Collection<T>): List<T> {
    val result = values.toMutableList()
    for (index in result.lastIndex downTo 1) {
        val other = nextInt(index + 1)
        val value = result[index]
        result[index] = result[other]
        result[other] = value
    }
    return result
}
