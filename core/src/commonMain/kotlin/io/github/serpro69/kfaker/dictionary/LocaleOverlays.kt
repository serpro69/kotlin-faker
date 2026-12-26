package io.github.serpro69.kfaker.dictionary

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private val reference = Regex("""#\{([a-zA-Z_][a-zA-Z_0-9.]*)\}""")

/**
 * Validated locale overlays in the order they were added, keyed by normalized locale.
 *
 * Each entry maps a category name (as in the bundled `<locale>.faker.<category>` layout) to the
 * data that is merged on top of the bundled data for that locale.
 */
internal class LocaleOverlays private constructor(private val byLocale: Map<String, List<JsonObject>>) {

    val locales: Set<String>
        get() = byLocale.keys

    operator fun get(locale: String): List<JsonObject> = byLocale[locale].orEmpty()

    fun isEmpty(): Boolean = byLocale.isEmpty()

    companion object {
        val NONE = LocaleOverlays(emptyMap())

        private val categories: Map<String, YamlCategory> =
            YamlCategory.entries.filter { it != YamlCategory.CUSTOM }.associateBy { it.lowercase() }

        private val scalars = setOf(YamlCategory.SEPARATOR, YamlCategory.CURRENCY_SYMBOL)

        /** Parses and validates every overlay text, failing on the first problem found. */
        fun parse(texts: List<String>): LocaleOverlays {
            if (texts.isEmpty()) return NONE
            val result = linkedMapOf<String, MutableList<JsonObject>>()
            texts.forEachIndexed { index, text ->
                val label = "Locale overlay #${index + 1}"
                val root = try {
                    Json.parseToJsonElement(text)
                } catch (e: SerializationException) {
                    throw IllegalArgumentException("$label is not valid JSON: ${e.message}", e)
                }
                require(root is JsonObject && root.isNotEmpty()) {
                    "$label must be a JSON object of the form {\"<locale>\": {\"faker\": {\"<category>\": ...}}}"
                }
                for ((rawLocale, localeData) in root) {
                    val locale = rawLocale.trim().replace('_', '-')
                    require(locale.isNotEmpty() && locale.none { it.isWhitespace() }) {
                        "$label: '$rawLocale' is not a valid locale name"
                    }
                    require(localeData is JsonObject && localeData.keys == setOf("faker")) {
                        "$label: '$rawLocale' must contain exactly one key, 'faker'"
                    }
                    val data = localeData.getValue("faker")
                    require(data is JsonObject) { "$label: '$rawLocale.faker' must be an object of categories" }
                    for ((name, value) in data) {
                        val category = requireNotNull(categories[name]) {
                            "$label: unknown category '$rawLocale.faker.$name'"
                        }
                        val path = "$rawLocale.faker.$name"
                        if (category in scalars) {
                            require(value is JsonPrimitive && value.isString) { "$label: '$path' must be a string" }
                        } else {
                            require(value is JsonObject) { "$label: '$path' must be an object of keys" }
                        }
                        validate(label, category, path, value)
                    }
                    result.getOrPut(locale) { mutableListOf() }.add(data)
                }
            }
            return LocaleOverlays(result)
        }

        private fun validate(label: String, category: YamlCategory, path: String, value: JsonElement) {
            when (value) {
                JsonNull -> throw IllegalArgumentException("$label: '$path' is null")
                is JsonObject -> value.forEach { (key, child) -> validate(label, category, "$path.$key", child) }
                is JsonArray -> value.forEachIndexed { i, child -> validate(label, category, "$path[$i]", child) }
                is JsonPrimitive -> if (value.isString) {
                    for (match in reference.findAll(value.content)) {
                        val prefix = match.groupValues[1].substringBefore('.')
                        val nested = prefix.lowercase() in category.children || prefix in category.aliases
                        if (!nested && prefix.first().isUpperCase() && '.' in match.groupValues[1]) {
                            try {
                                YamlCategory.findByName(prefix)
                            } catch (_: NoSuchElementException) {
                                throw IllegalArgumentException(
                                    "$label: '$path' refers to unknown category '$prefix' in '${match.value}'"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
