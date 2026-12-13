package io.github.serpro69.kfaker.regex

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import io.github.serpro69.kfaker.random.RandomSampling
import io.github.serpro69.kfaker.random.RandomWords

class PortableRegexTest {
    @Test
    fun seededRegexResultsMatchIndependentReference() {
        // Independently expanded grammar choices using random_reference.py's integer oracle.
        val seeds = listOf(0L, 1L, -1L, Long.MIN_VALUE, Long.MAX_VALUE, 0x0123456789abcdefL)
        val expected = listOf(
            "1-\naaau\nAKIA0a6/\nx?}lr@y\n東京😀\n7d29825c75521255",
            "02-z\naaA\nAKIAi),9\nxY{yuy\n東京😀\nd0bad0da572baaf1",
            "AB-\naaR\nAKIA<C)i\nxmWIzb2y\n東京😀\n312b54a59456e8d2",
            "111-x\naaa@\nAKIAc)'~\nxzN_9fy\n東京😀\nbc88d755ade88590",
            "2-x\naaat\nAKIA)R84\nx+5eBBhq\${*IUUQAy\n東京😀\n9335ea7b1acdd29a",
            "222-\naaaa~\nAKIA~dPm\nx,8%7Q9BbG,y\n東京😀\nf7e9ff7484731d95",
        )
        val patterns = listOf("([A-C]{2}|[0-2]{1,3})-[x-z]?", "a{2,4}[^0-9]", """^AKIA\S{4}$""", "x.*y", "東京😀")
        seeds.forEachIndexed { index, seed ->
            val random = RandomSampling(seed)
            val generator = PortableRegex(random)
            val actual = patterns.map { generator.generate(it) } + random.nextLong().toULong().toString(16).padStart(16, '0')
            assertEquals(expected[index], actual.joinToString("\n"), "seed=$seed")
        }
    }

    @Test
    fun supportedGrammarProducesIndependentRegexMatches() {
        val patterns = listOf(
            "", "東京😀", "^abc$", "(?:ab|cd)(x|y)", "(|a)()",
            "[a-cba]", "[-a]", "[a-]", "[a&b]", "[^a-z]", "[\u0100-\u01ff]",
            """[\dA-C_\-]""", """[\\\]\[\^]""",
            """\d\D\w\W\s\S""", """\t\n\r\f\v""", ".",
            """\\\.\[\]\{\}\(\)\*\+\?\|\^\$\/""",
            "a?", "b*", "c+", "(ab){0}", "(xy){2}", "[a-z]{1,4}",
            """^AKIA\S{16}$""", """^\S{40}$""",
            """^i-0[\da-f]{16}$""", """^arn:.+:.+:.*:([0-9]{12}):(.+)$""",
        )
        for (seed in listOf(0L, 1L, -1L, Long.MIN_VALUE, Long.MAX_VALUE)) {
            val generator = PortableRegex(RandomSampling(seed))
            for (pattern in patterns) {
                repeat(8) {
                    val generated = generator.generate(pattern)
                    // Explicit full anchoring makes JS backtrack past a shorter/empty alternative.
                    assertTrue(Regex("^(?:$pattern)$").matches(generated), "pattern=$pattern result=$generated")
                }
            }
        }
    }

    @Test
    fun parsingAndLiteralNodesDoNotConsumeRandomness() {
        val generator = PortableRegex(RandomSampling(RandomWords { error("unexpected draw") }))
        assertEquals("ab.\n😀", generator.generate("^ab\\.\\n😀$"))
        assertEquals("", generator.generate("()a{0}(?:)"))
        assertEquals("aaaa", generator.generate("(a{2}){2}"))
    }

    @Test
    fun choicesRepetitionAndClassOrderHaveSpecifiedConsumption() {
        val words = ScriptedWords(listOf(0uL, 0uL, 0uL, 1uL, 1uL, 3uL, 4uL, 5uL))
        val generator = PortableRegex(RandomSampling(words))
        assertEquals("aa", generator.generate("[a]{2}"))
        assertEquals(2, words.consumed)
        assertEquals("", generator.generate("(a|b){0,1}"))
        assertEquals(3, words.consumed)
        assertEquals("b", generator.generate("(a|b)?"))
        assertEquals(5, words.consumed)
        assertEquals("abc", generator.generate("[a-cba]{3}"))
        assertEquals(8, words.consumed)
    }

    @Test
    fun everyShorthandIndexUsesTheDocumentedAlphabet() {
        val printable = (' '..'~').joinToString("")
        val word = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz_"
        val alphabets = listOf(
            "\\d" to "0123456789",
            "\\D" to printable.filterNot { it in '0'..'9' },
            "\\w" to word,
            "\\W" to printable.filterNot { it in word },
            "\\s" to "\t\n\u000b\u000c\r ",
            "\\S" to printable.drop(1),
        )
        for ((pattern, alphabet) in alphabets) {
            // A full width above zero skips the sampler's rejected prefix.
            val source = ScriptedWords(alphabet.indices.map { (alphabet.length + it).toULong() })
            val generator = PortableRegex(RandomSampling(source))
            assertEquals(alphabet, generator.generate("$pattern{${alphabet.length}}"), pattern)
            assertEquals(alphabet.length, source.consumed)
        }
    }

    @Test
    fun regexOverloadRejectsOptionsBeforeDrawing() {
        val generator = PortableRegex(RandomSampling(RandomWords { error("unexpected draw") }))
        val failure = assertFailsWith<IllegalArgumentException> {
            generator.generate(Regex("[ab]", RegexOption.IGNORE_CASE))
        }
        assertTrue(failure.message.orEmpty().contains("IGNORE_CASE"))
        assertEquals("a.b", generator.generate(Regex("a\\.b")))
    }

    @Test
    fun repetitionAndAlphabetBoundsAreInclusive() {
        val generator = PortableRegex(RandomSampling(ScriptedWords(listOf(17uL, 16uL, 0uL, 15uL, 3uL, 5uL, 0uL, 255uL))))
        assertEquals("", generator.generate("a*"))
        assertEquals("a".repeat(16), generator.generate("a*"))
        assertEquals("a", generator.generate("a+"))
        assertEquals("a".repeat(16), generator.generate("a+"))
        assertEquals("aa", generator.generate("a{2,4}"))
        assertEquals("aaaa", generator.generate("a{2,4}"))
        assertEquals("\u0100", generator.generate("[\u0100-\u01ff]"))
        assertEquals("\u01ff", generator.generate("[\u0100-\u01ff]"))
    }

    @Test
    fun unsupportedOrMalformedPatternsFailBeforeAnyDraw() {
        // Incremental Kotlin/JS compilation can replace an unpaired surrogate literal with '?'.
        val high = buildString { append(0xd800.toChar()) }
        val low = buildString { append(0xdc00.toChar()) }
        assertEquals(0xd800, high.single().code)
        assertEquals(0xdc00, low.single().code)
        val patterns = listOf(
            "(", ")", "[", "[]", "[^]", "[a", "[a-", "[[a]]", "[a&&b]",
            "[z-a]", """[\d-a]""", """[a-\d]""", "[a-\\", "[a-[]",
            "[$high]", "[\ud7ff-\ue000]", "[\u0100-\u0200]", "[^ -~]",
            "\\", "\\q", "\\p{L}", "\\u0041", "\\1", "\\-",
            "^a^", "a\$b", "(a$)", "^*", "*a", "+a", "?a", "{1}a", "a}", "a]",
            "a{}", "a{,2}", "a{2,}", "a{3,2}", "a{2", "a{2,3", "a{2x}",
            "a{4097}", "a{999999999999999999999}", "a??", "a*?", "a++",
            "(?=a)", "(?!a)", "(?<=a)", "(?<x>a)", "(?i:a)", "(?>a)", "(?",
            high, high + "a", low, "good|(?=bad)",
        )
        val generator = PortableRegex(RandomSampling(RandomWords { error("random consumed before rejection") }))
        for (pattern in patterns) {
            val failure = assertFailsWith<RegexGenerationException>(pattern) { generator.generate(pattern) }
            assertTrue(failure.position in 0..pattern.length, pattern)
            assertTrue(failure.message!!.startsWith("Regex position "), pattern)
        }
        val failure = assertFailsWith<RegexGenerationException> { generator.generate("ab\\q") }
        assertEquals(2, failure.position)
        assertTrue(failure.message!!.contains("unsupported escape"))
        for ((pattern, position, reason) in listOf(
            Triple("[z-a]", 1, "descending character range"),
            Triple("(abc", 0, "unclosed group"),
            Triple("a{2", 1, "expected closing repetition brace"),
            Triple("a{4096}a", 0, "maximum generated output"),
            Triple("((){4096}){4096}", 10, "maximum generation work"),
        )) {
            val diagnostic = assertFailsWith<RegexGenerationException> { generator.generate(pattern) }
            assertEquals(position, diagnostic.position, pattern)
            assertTrue(diagnostic.message.orEmpty().contains(reason), pattern)
        }
    }

    @Test
    fun parserAndOutputLimitsFailBeforeAnyDraw() {
        val generator = PortableRegex(RandomSampling(RandomWords { error("unexpected draw") }))
        assertEquals("a".repeat(4096), generator.generate("a{4096}"))
        assertEquals("", generator.generate("a{0}".repeat(4096)))
        assertEquals("a", generator.generate("(".repeat(64) + "a" + ")".repeat(64)))
        assertEquals("", generator.generate("(){4096}".repeat(15) + "(){4079}"))
        for ((pattern, reason) in listOf(
            "a".repeat(16385) to "pattern exceeds",
            "a{0}".repeat(4097) to "pattern exceeds",
            "a".repeat(4097) to "maximum generated output",
            "(a{4096}){2}" to "maximum generated output",
            ("(".repeat(65) + "a" + ")".repeat(65)) to "group nesting exceeds",
            "😀{2049}" to "maximum generated output",
            "((){4096}){4096}" to "maximum generation work",
            ("(){4096}".repeat(15) + "(){4080}") to "maximum generation work",
        )) {
            val failure = assertFailsWith<RegexGenerationException> { generator.generate(pattern) }
            assertTrue(failure.message.orEmpty().contains(reason), pattern)
        }
    }

    private class ScriptedWords(private val values: List<ULong>) : RandomWords {
        var consumed = 0
            private set

        override fun nextWord(): ULong {
            check(consumed < values.size) { "unexpected draw" }
            return values[consumed++]
        }
    }
}
