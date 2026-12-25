package io.github.serpro69.kfaker.runtime

import io.github.serpro69.kfaker.dictionary.payload.localeLayers
import io.github.serpro69.kfaker.random.RandomSampling
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LocaleStringTest {
    @Test
    fun allBundledLocalesResolveAndAcceptUnderscores() {
        assertEquals(59, localeLayers.size)
        val parents = mapOf(
            "ca-CAT" to "ca",
            "en-BORK" to "en",
            "en-IND" to "en",
            "en-NEP" to "en",
            "en-PAK" to "en",
            "en-TH" to "en",
            "en-au-ocker" to "en-au",
        )
        for (locale in localeLayers.keys) {
            val table = assertNotNull(exemplars(parents[locale] ?: locale.lowercase()), locale)
            // The bundled sets contain only BMP code points. Visit every position in order.
            val expected = table.standard + table.auxiliary + table.index + table.punctuation
            assertTrue(table.standard.isNotEmpty(), locale)
            for (tag in listOf(locale, locale.replace('-', '_'))) {
                val random = positions(expected.length, expected.indices.iterator())
                assertEquals(expected, random.localeString(expected.length, tag, true, true, true, false), tag)
            }
        }
    }

    @Test
    fun exactTagsAliasesAndScriptParentsPrecedeLanguageFallback() {
        fun sample(tag: String) = RandomSampling(42).localeString(24, tag, true, false, false, false)
        assertEquals(sample("zh-Hant"), sample("ZH_tw"))
        assertNotEquals(sample("zh"), sample("zh-TW"))
        assertEquals(sample("sr-Latn"), sample("SR_Latn_ZZ_extra"))
        assertNotEquals(sample("sr"), sample("sr-Latn"))
        assertEquals(sample("fil-PH"), sample("tl"))
        assertEquals(sample("eo"), sample("eo-XX"))
        assertEquals(sample("en"), sample("en-BORK"))
        assertEquals(sample("en"), sample("en-NEP"))
        assertNotEquals(sample("ne"), sample("en-NEP"))
        val suffix = "-extra".repeat(10_000)
        assertEquals(sample("sr-Latn"), sample("sr-Latn$suffix"))
        assertEquals(sample("no"), sample("no-NO-x-lvariant-ny$suffix"))
        assertFailsWith<IllegalArgumentException> { sample("zz$suffix") }
    }

    @Test
    fun everyOptionCombinationPreservesCodePointOrderAndOmitsStringElements() {
        val standard = "abcdefghijklmnopqrstuvwxyzñ"
        val auxiliary = "àáâèéêìíîòóôùúû"
        val index = "ABCDEFGHIJKLMNOPQRSTUVWXYZÑ"
        val punctuation = "!\"#&'()*,-./:;?[]§‐‑–—‘’“”…′″"
        for (mask in 0..15) {
            val idx = mask and 1 != 0
            val aux = mask and 2 != 0
            val punct = mask and 4 != 0
            val digits = mask and 8 != 0
            val expected = buildString {
                append(standard)
                if (aux) append(auxiliary)
                if (idx) append(index)
                if (punct) append(punctuation)
                if (digits) append("0123456789")
            }
            // Filipino also has "ng" and "Ng" string elements. Neither is a single draw.
            val random = positions(expected.length, expected.indices.iterator())
            assertEquals(expected, random.localeString(expected.length, "fil-PH", idx, aux, punct, digits))
        }
    }

    @Test
    fun supplementaryRangesKeepWholePairsAndRepeatedIndexEntries() {
        // Chakma standard U+11100..11134, index U+11103..11126, then 32 BMP and 4 supplementary marks.
        val random = positions(125, listOf(0, 3, 52, 53, 88, 89, 124).iterator())
        assertEquals("𑄀𑄃𑄴𑄃𑄦!𑅃", random.localeString(7, "ccp", true, false, true, false))
    }

    @Test
    fun rootOptionsAndInvalidSelectionsHaveExplicitDrawCounts() {
        val random = RandomSampling(0)
        assertEquals("", random.localeString(0, "zz-ZZ", true, true, true, true))
        assertEquals("", random.localeString(-1, "und", true, false, false, false))
        assertFailsWith<IllegalArgumentException> { random.localeString(1, "zz-ZZ", true, true, true, true) }
        assertFailsWith<NoSuchElementException> { random.localeString(1, "und", true, true, false, false) }
        assertFailsWith<IllegalArgumentException> { random.localeString(2..1, "en", true, false, false, false) }
        assertEquals(-2152535657050944081L, random.nextLong())
        assertFailsWith<NoSuchElementException> { random.localeString(1..1, "und", false, false, false, false) }
        assertEquals(487617019471545679L, random.nextLong())
        assertTrue(random.localeString(12, "und", false, false, false, true).all { it in '0'..'9' })
        assertEquals("!", positions(14, listOf(0).iterator()).localeString(1, "und", true, false, true, false))
    }

    @Test
    fun fixedAndRangedStringsAdvanceOneSeededStream() {
        val random = RandomSampling(0)
        assertEquals("DDueAT(‘:N6y", random.localeString(12, "eo", true, true, true, true))
        assertEquals("YlzvFVH", random.localeString(4..8, "fil_PH", true, false, false, false))
        assertEquals("𞤛𞤛𞤢‑𞤿𞥅𞤳‑𞤲𞤲", random.localeString(10, "ff-Adlm", true, true, true, true))
        assertEquals(-1051217853930060465L, random.nextLong())
    }

    private fun positions(size: Int, draws: Iterator<Int>) = object : Random() {
        override fun nextBits(bitCount: Int): Int = error("unexpected bit draw")
        override fun nextInt(until: Int): Int {
            assertEquals(size, until)
            return draws.next()
        }
    }
}
