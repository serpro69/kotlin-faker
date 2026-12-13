package io.github.serpro69.kfaker.runtime

import io.github.serpro69.kfaker.dictionary.DictionaryResolver
import io.github.serpro69.kfaker.dictionary.YamlCategory.CREATURE
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class PrimitiveOperationsTest {
    @Test
    fun seedsRestartWhileInjectedSourcesAdvanceInCallOrder() {
        val supplied = Random(42)
        val config = GenerationConfiguration("en", 0L, supplied)
        val first = config.newRandom()
        val second = config.newRandom()
        assertEquals(-501176263, first.nextInt())
        assertEquals(7960286522194355700L, first.nextLong())
        assertEquals(-501176263, second.nextInt())
        assertEquals(7960286522194355700L, second.nextLong())

        val shared = GenerationConfiguration("en", null, supplied)
        val left = shared.newRandom()
        val right = shared.newRandom()
        assertSame(supplied, left)
        assertSame(left, right)
        val expected = Random(42)
        assertEquals(expected.nextLong(), left.nextLong())
        assertEquals(8, right.inclusive(8, 8))
        assertEquals(Long.MAX_VALUE, left.inclusive(Long.MAX_VALUE, Long.MAX_VALUE))
        assertFailsWith<IllegalArgumentException> { right.inclusive(2, 1) }
        assertFailsWith<IllegalArgumentException> { left.inclusive(2L, 1L) }

        val custom = object : Random() {
            override fun nextBits(bitCount: Int) = 0
            override fun nextInt(until: Int) = until - 1
        }
        assertEquals(9, custom.inclusive(-2, 9))
        assertEquals(Int.MAX_VALUE - 1, custom.inclusive(0, Int.MAX_VALUE - 1))
        assertEquals(0, custom.inclusive(Int.MIN_VALUE, Int.MAX_VALUE))
    }

    @Test
    fun inclusiveRangesAndChoicesFollowTheReferenceStream() {
        val config = GenerationConfiguration("en", 0L)
        val ranges = config.newRandom()
        assertFailsWith<IllegalArgumentException> { ranges.inclusive(Int.MAX_VALUE, Int.MIN_VALUE) }
        assertFailsWith<IllegalArgumentException> { ranges.inclusive(Long.MAX_VALUE, Long.MIN_VALUE) }
        assertFailsWith<IllegalArgumentException> { ranges.choose(emptyList<Int>()) }
        assertFailsWith<IllegalArgumentException> { ranges.choose(emptyArray<Int>()) }
        assertEquals(-81932881, ranges.inclusive(Int.MIN_VALUE, Int.MAX_VALUE))
        assertEquals(-1263085514660420108L, ranges.inclusive(Long.MIN_VALUE, Long.MAX_VALUE))

        // Offsets and the following word come from Task 25's random_reference.py.
        val choices = config.newRandom()
        assertEquals("", choices.asciiString(0, true))
        assertEquals("", choices.asciiString(-1, false))
        assertEquals("b", choices.choose(listOf("a", "b", "c")))
        assertEquals(null, choices.choose(arrayOf(null, 1, 2, 3)))
        assertEquals('b', choices.nextLetter(false))
        assertEquals('M', choices.nextLetter(true))
        assertEquals("RQXilATs", choices.asciiString(8, false))
        assertEquals("th9Z3OSo1l", choices.asciiString(10, true))
        assertEquals(-1299867002884968598L, choices.nextLong())
    }

    @Test
    fun warmingSiblingViewsDoesNotAdvanceTheSeededStream() {
        val config = GenerationConfiguration("ja", 0L)
        fun generate(vararg preload: String): List<String> {
            val random = config.newRandom()
            val resolver = DictionaryResolver(config.locale, RandomOperations { random.nextInt(it) })
            for (sibling in preload) resolver.view(CREATURE, sibling)
            val cat = resolver.resolve(CREATURE, "cat", "breed")
            val dog = resolver.resolve(CREATURE, "dog", "name")
            assertEquals(487617019471545679L, random.nextLong())
            return listOf(cat, dog)
        }
        val cold = generate()
        assertEquals(cold, generate("cat", "dog", "cat"))
        assertEquals(cold, generate("dog", "cat", "dog"))
    }
}
