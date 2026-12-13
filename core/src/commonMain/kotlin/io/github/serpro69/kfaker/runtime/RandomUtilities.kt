package io.github.serpro69.kfaker.runtime

import io.github.serpro69.kfaker.random.shuffled
import kotlin.random.Random
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal fun Random.nextUuid(): String {
    val bytes = ByteArray(16)
    nextBytes(bytes)
    bytes[6] = ((bytes[6].toInt() and 0x0f) or 0x40).toByte()
    bytes[8] = ((bytes[8].toInt() and 0x3f) or 0x80).toByte()
    return Uuid.fromByteArray(bytes).toString()
}

internal fun <T> Random.randomSublist(list: List<T>, sizeRange: IntRange, shuffled: Boolean): List<T> =
    randomSublist(list, inclusive(sizeRange.first, sizeRange.last), shuffled)

internal fun <T> Random.randomSublist(list: List<T>, size: Int, shuffled: Boolean): List<T> {
    val (from, to) = sliceBounds(list.size, size)
    return (if (shuffled) shuffled(list) else list).subList(from, to)
}

internal fun <T> Random.randomSubset(set: Set<T>, sizeRange: IntRange, shuffled: Boolean): Set<T> =
    randomSubset(set, inclusive(sizeRange.first, sizeRange.last), shuffled)

internal fun <T> Random.randomSubset(set: Set<T>, size: Int, shuffled: Boolean): Set<T> {
    val (from, to) = sliceBounds(set.size, size)
    return (if (shuffled) shuffled(set) else set.toList()).subList(from, to).toSet()
}

private fun Random.sliceBounds(count: Int, size: Int): Pair<Int, Int> {
    if (count == 0 || size > count) {
        throw NoSuchElementException("Cannot select size $size from a collection of size $count")
    }
    if (size > 0) {
        val start = nextInt(0, count - size + 1)
        return start to (start + size)
    }
    val start = nextInt(0, count)
    // Shift both endpoints down when the exclusive upper bound would overflow.
    val end =
        if (count == Int.MAX_VALUE) nextInt(start - 1, count) + 1
        else nextInt(start, count + 1)
    return start to end
}
