package io.github.serpro69.kfaker.regex

import io.github.serpro69.kfaker.dictionary.payload.PayloadStore
import io.github.serpro69.kfaker.dictionary.payload.payloadProjections
import io.github.serpro69.kfaker.dictionary.payload.payloadSources
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import io.github.serpro69.kfaker.random.RandomSampling
import io.github.serpro69.kfaker.random.RandomWords

internal data class RegexInput(val source: String, val key: String, val input: String, val pattern: String)

// A single representative (0 or A) only proves the grammar for every possible draw if
// substitutions are literal atoms. A range such as [#-5] could otherwise become [9-5].
private fun RegexInput.checkSubstitutions() {
    if (input == pattern) return
    val changed = input.indices.filterTo(mutableSetOf()) { input[it] != pattern[it] }
    fun visit(node: RegexNode) {
        when (node) {
            is RegexNode.Text -> changed.remove(node.position)
            is RegexNode.Characters -> Unit
            is RegexNode.Sequence -> node.children.forEach(::visit)
            is RegexNode.Alternative -> node.branches.forEach(::visit)
            is RegexNode.Repetition -> visit(node.body)
        }
    }
    visit(RegexParser(pattern).parse())
    check(changed.isEmpty()) { "Nonliteral placeholders at $source:$key offsets $changed in $input" }
}

// DictionaryResolver expands these before provider preprocessing. In particular, an address
// reference contains '#' but may expand to a regex rather than a digit template.
private val reference = Regex("""#\{[a-zA-Z_][a-zA-Z_0-9.]*\}""")

private fun checkStaticInput(input: String, source: String, key: String) {
    check(!reference.containsMatchIn(input)) {
        "Inventory expanded dictionary references before using $source:$key as a pattern: $input"
    }
}

// Walk the production projections on every target. The fixture also compares each tuple
// against an independent source inventory, including duplicate patterns.
internal val regexCorpus: List<RegexInput> by lazy {
    buildList {
        val store = PayloadStore()
        fun visit(value: JsonElement?, source: String, key: String, transform: (String) -> String?) {
            when (value) {
                null -> Unit
                is JsonObject -> value.forEach { (name, child) -> visit(child, source, "$key.$name", transform) }
                is JsonArray -> value.forEachIndexed { index, child -> visit(child, source, "$key[$index]", transform) }
                is JsonPrimitive -> {
                    check(value.isString) { "Non-string pattern at $source:$key" }
                    checkStaticInput(value.content, source, key)
                    transform(value.content)?.let { add(RegexInput(source, key, value.content, it)) }
                }
            }
        }
        for (entry in payloadProjections) {
            if (entry.category !in setOf("address", "bank", "finance", "vehicle")) continue
            val source = payloadSources[entry.sourceId].path
            val locale = source.substringBefore('/').removeSuffix(".yml").removeSuffix(".yaml")
            val data = store.projection(source, entry.category).jsonObject
            when (entry.category) {
                "address" -> visit(data["postcode"], source, "$locale.address.postcode") {
                    if ('#' in it) null else it
                }
                "bank" -> data["iban_details"]?.jsonObject?.forEach { (country, details) ->
                    visit(details.jsonObject.getValue("bban_pattern"), source, "$locale.bank.iban_details.$country") { it }
                }
                "finance" -> visit(data["credit_card"], source, "$locale.finance.credit_card") { it.replace('#', '0') }
                "vehicle" -> visit(data["license_plate_by_state"], source, "$locale.vehicle.license_plate_by_state") {
                    it.replace('#', '0').replace('?', 'A')
                }
            }
        }
    }
}

class RegexCorpusTest {
    @Test
    fun everyBundledRegexPatternIsClassifiedAndGeneratesMatchingValues() {
        regexCorpus.forEach { it.checkSubstitutions() }
        val distinct = regexCorpus.map { it.pattern }.distinct().sorted()
        val syntax = distinct.filter { pattern -> pattern.any { it in "\\[]{}()*+?|.^$" } }.toSet()
        val literalGenerator = PortableRegex(RandomSampling(RandomWords { error("literal consumed randomness") }))
        var fingerprint = 0xcbf29ce484222325uL
        for (pattern in distinct) {
            if (pattern !in syntax) {
                assertEquals(pattern, literalGenerator.generate(pattern), "literal pattern")
                continue
            }
            val matcher = Regex("^(?:$pattern)$")
            for (seed in listOf(0L, 1L, -1L)) {
                val generated = PortableRegex(RandomSampling(seed)).generate(pattern)
                assertTrue(matcher.matches(generated), "pattern=$pattern seed=$seed result=$generated")
                // Length prefix keeps concatenated outcomes unambiguous.
                for (char in generated.length.toString() + ":" + generated) {
                    fingerprint = (fingerprint xor char.code.toULong()) * 0x100000001b3uL
                }
            }
        }
        // Reviewed cross-target baseline for syntax choices, independent of literal-only edits.
        assertEquals(0x61af7582c14d505duL, fingerprint)
        assertEquals(122923, regexCorpus.size)
        assertEquals(122872, distinct.size)
        assertEquals(312, syntax.size)
        assertEquals(122560, distinct.size - syntax.size)
    }

    @Test
    fun placeholdersCannotChangeTheGrammarAfterSampling() {
        checkStaticInput("#####", "test.yml", "postcode")
        checkStaticInput("#{4}?", "test.yml", "plate")
        assertFailsWith<IllegalStateException> {
            checkStaticInput("#{city_prefix}(?=bad)bad", "test.yml", "postcode")
        }
        for (input in listOf("[#-5]", "a{#}", "[?-F]")) {
            val pattern = input.replace('#', '0').replace('?', 'A')
            val failure = assertFailsWith<IllegalStateException> {
                RegexInput("test.yml", "key", input, pattern).checkSubstitutions()
            }
            assertTrue(failure.message.orEmpty().contains("test.yml:key"))
        }
    }

    @Test
    fun cryptographyLengthsAndPreprocessingLiteralsArePreserved() {
        val generator = PortableRegex(RandomSampling(123))
        for (length in listOf(32, 40, 56, 64, 96, 128)) {
            val generated = generator.generate("[a-f0-9]{$length}")
            assertEquals(length, generated.length)
            assertTrue(generated.all { it in "abcdef0123456789" })
        }
        val finance = generator.generate("/30[0-5]0-000000-000L/")
        assertTrue(finance.startsWith("/30"))
        assertTrue(finance.endsWith("L/"))
        assertTrue(Regex("/30[0-5]0-000000-000L/").matches(finance))
        assertEquals("A000", generator.generate("A000"))
    }
}
