package io.github.serpro69.kfaker.runtime

import io.github.serpro69.kfaker.random.RandomSampling
import kotlin.random.Random
import kotlin.random.nextInt
import kotlin.random.nextLong

// Kotlin's range extensions special-case full-width intervals. Seeded draws must use the
// same unsigned offset rule even there. Caller-owned sources keep their own sampling behavior.
internal fun Random.inclusive(first: Int, last: Int): Int {
    if (this is RandomSampling) return intInRange(first, last)
    // Existing injected sources may override nextInt(until) independently of nextInt(from, until).
    val width = last.toLong() - first + 1
    if (width in 1L..Int.MAX_VALUE.toLong()) return first + nextInt(width.toInt())
    return nextInt(first..last)
}

internal fun Random.inclusive(first: Long, last: Long): Long =
    if (this is RandomSampling) longInRange(first, last) else nextLong(first..last)

internal fun <T> Random.choose(values: List<T>): T = values[nextInt(values.size)]

internal fun <T> Random.choose(values: Array<T>): T = values[nextInt(values.size)]

internal fun Random.nextLetter(upper: Boolean): Char {
    val first = if (upper) 'A'.code else 'a'.code
    return nextInt(first, first + 26).toChar()
}

private const val LETTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
private const val ALPHANUMERIC = LETTERS + "0123456789"

internal fun Random.asciiString(length: Int, numericalChars: Boolean): String {
    if (length < 1) return ""
    val chars = if (numericalChars) ALPHANUMERIC else LETTERS
    return buildString(length) { repeat(length) { append(chars[nextInt(chars.length)]) } }
}
