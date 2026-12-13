package io.github.serpro69.kfaker.runtime

import io.github.serpro69.kfaker.random.RandomSampling
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RandomUtilitiesTest {
    @Test
    fun uuidUsesSixteenBytesInOrderWithOnlyVersionAndVariantReplaced() {
        val zeros = RandomSampling { 0uL }
        val ones = RandomSampling { ULong.MAX_VALUE }
        assertEquals("00000000-0000-4000-8000-000000000000", zeros.nextUuid())
        assertEquals("ffffffff-ffff-4fff-bfff-ffffffffffff", ones.nextUuid())

        // Task 25 reference words, little-endian, formatted with Python UUID(bytes=..., version=4).
        val random = RandomSampling(0)
        assertEquals("afcd1d7b-39a8-40e2-b465-b9a16a9e786e", random.nextUuid())
        assertEquals("4f450980-185d-4406-ac81-4c72a8b88bf8", random.nextUuid())
        assertEquals(0x1b39896a51a8749bL, random.nextLong())
    }

    @Test
    fun rangedSlicesDrawSizeThenStartThenShuffleTheWholeInput() {
        val list = listOf(null, 1, 2, 3, 4, 5)
        val set = list.toSet()
        val left = RandomSampling(42)
        val right = RandomSampling(42)
        val expected = listOf(2, 4, null)
        assertEquals(expected, left.randomSublist(list, 2..4, true))
        assertEquals(expected, right.randomSubset(set, 2..4, true).toList())
        assertEquals(-3677692746721775708L, left.nextLong())
        assertEquals(-3677692746721775708L, right.nextLong())
        assertEquals(listOf(null, 1, 2, 3, 4, 5), list)
        assertEquals(list, set.toList())
    }

    @Test
    fun slicesRespectInputOrderViewsAndInclusiveEndpoints() {
        val last = object : Random() {
            override fun nextBits(bitCount: Int): Int = error("unexpected bit draw")
            override fun nextInt(until: Int) = until - 1
            override fun nextInt(from: Int, until: Int) = until - 1
        }
        val list = mutableListOf(9, 2, 2, 7)
        val view = last.randomSublist(list, 1..3, false)
        assertEquals(listOf(2, 2, 7), view)
        list[3] = 4
        assertEquals(listOf(2, 2, 4), view)
        val set = linkedSetOf(9, 2, null, 7)
        assertEquals(listOf(2, null, 7), last.randomSubset(set, 1..3, false).toList())
        assertEquals(listOf(7), last.randomSubset(set, -1, false).toList())
        assertTrue(RandomSampling(0).randomSublist(listOf(1), 0, false).isEmpty())
        val huge = object : AbstractList<Int>() {
            override val size = Int.MAX_VALUE
            override fun get(index: Int) = index
        }
        assertEquals(listOf(Int.MAX_VALUE - 1), last.randomSublist(huge, 0, false))
    }

    @Test
    fun unavailableSlicesFailBeforeBoundaryOrShuffleDraws() {
        val random = RandomSampling(0)
        assertFailsWith<NoSuchElementException> { random.randomSublist(emptyList<Int>(), 0, true) }
        assertFailsWith<NoSuchElementException> { random.randomSubset(setOf(1), 2, true) }
        assertFailsWith<IllegalArgumentException> { random.randomSublist(listOf(1), 2..1, false) }
        assertEquals(-2152535657050944081L, random.nextLong())
    }
}
