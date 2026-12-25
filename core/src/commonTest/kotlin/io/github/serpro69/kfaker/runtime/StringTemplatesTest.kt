package io.github.serpro69.kfaker.runtime

import io.github.serpro69.kfaker.regex.PortableRegex
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class StringTemplatesTest {
    @Test
    fun templatesAndRegexAdvanceOneSeededStream() {
        // Seed zero, using the independent Task 25 word and bounded-index reference.
        val random = GenerationConfiguration("en", 0L).newRandom()
        assertEquals("m5東京q0", random.letterify(random.numerify("?#東京?#"), null))
        assertEquals("309", PortableRegex(random).generate(Regex("""\d{3}""")))
        assertEquals(-884877559730491226L, random.nextLong())
    }

    @Test
    fun templatePreprocessingUsesOnlyRequestedDraws() {
        val random = object : Random() {
            override fun nextBits(bitCount: Int): Int = error("Unexpected random draw")

            override fun nextInt(until: Int): Int {
                assertEquals(10, until)
                return 9
            }

            override fun nextInt(from: Int, until: Int): Int {
                assertEquals(26, until - from)
                return until - 1
            }
        }
        assertEquals("9?9", random.numerify("#?#"))
        assertEquals("z#z", random.letterify("?#?", false))
        assertEquals("/49L/", random.numerify("/4#L/"))
        assertEquals("Z9Z", random.letterify(random.numerify("?#?"), true))
        assertEquals("😀", random.letterify("😀", null))
    }
}
