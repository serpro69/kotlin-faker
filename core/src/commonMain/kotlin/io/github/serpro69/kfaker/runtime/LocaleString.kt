package io.github.serpro69.kfaker.runtime

import kotlin.random.Random

internal class Exemplars(
    val standard: String,
    val auxiliary: String,
    val index: String,
    val punctuation: String,
)

private fun localeExemplars(locale: String): Exemplars {
    // One extra character keeps a separator after the longest key, and prevents
    // truncating a longer subtag into a false exact match.
    var tag = locale.take(MAX_EXEMPLAR_TAG_LENGTH + 1).replace('_', '-').lowercase()
    while (true) {
        exemplars(tag)?.let { return it }
        val separator = tag.lastIndexOf('-')
        require(separator >= 0) { "Unknown character locale: $locale" }
        tag = tag.substring(0, separator)
    }
}

internal fun Random.localeString(
    lengths: IntRange,
    locale: String,
    indexChars: Boolean,
    auxiliaryChars: Boolean,
    punctuationChars: Boolean,
    numericalChars: Boolean,
): String =
    localeString(
        inclusive(lengths.first, lengths.last),
        locale,
        indexChars,
        auxiliaryChars,
        punctuationChars,
        numericalChars,
    )

internal fun Random.localeString(
    length: Int,
    locale: String,
    indexChars: Boolean,
    auxiliaryChars: Boolean,
    punctuationChars: Boolean,
    numericalChars: Boolean,
): String {
    if (length < 1) return ""
    val table = localeExemplars(locale)
    val chars = buildString {
        append(table.standard)
        if (auxiliaryChars) append(table.auxiliary)
        if (indexChars) append(table.index)
        if (punctuationChars) append(table.punctuation)
        if (numericalChars) append("0123456789")
    }
    if (chars.isEmpty()) throw NoSuchElementException("No characters for locale $locale")
    if (chars.none { it.isHighSurrogate() }) {
        return buildString(length) { repeat(length) { append(chars[nextInt(chars.length)]) } }
    }

    // Chakma and Adlam can mix supplementary letters with single-unit punctuation.
    val starts = chars.indices.filterNot { chars[it].isLowSurrogate() }
    return buildString(length) {
        repeat(length) {
            val start = choose(starts)
            append(chars[start])
            if (chars[start].isHighSurrogate()) append(chars[start + 1])
        }
    }
}
