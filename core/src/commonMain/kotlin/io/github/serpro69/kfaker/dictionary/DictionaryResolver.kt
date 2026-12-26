package io.github.serpro69.kfaker.dictionary

import io.github.serpro69.kfaker.dictionary.YamlCategory.*
import io.github.serpro69.kfaker.dictionary.payload.PayloadStore
import io.github.serpro69.kfaker.dictionary.payload.localeLayers
import io.github.serpro69.kfaker.dictionary.payload.payloadSources
import io.github.serpro69.kfaker.dictionary.payload.secondaryResources
import io.github.serpro69.kfaker.exception.DictionaryKeyNotFoundException
import io.github.serpro69.kfaker.runtime.RandomOperations
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject

private val expression = Regex("""#\{([a-zA-Z_][a-zA-Z_0-9.]*)\}""")

/** Each resolver owns one normalized locale and an immutable overlay order for its lifetime. */
internal class DictionaryResolver(
    locale: String,
    private val random: RandomOperations,
    private val store: PayloadStore = PayloadStore(),
    private val overlays: LocaleOverlays = LocaleOverlays.NONE,
) {
    private val locale = locale.replace('_', '-')
    private val base = this.locale.substringBefore('-')
    private val views = mutableMapOf<Pair<YamlCategory, String?>, JsonObject>()

    /** Bundled layers first, then base language and exact locale when only overlays define them. */
    private val layers: List<String>? = run {
        val exact = this.locale
        val bundled = localeLayers[exact] ?: localeLayers[base]
        if (overlays.isEmpty()) return@run bundled
        val custom = listOf(base, exact).filter { it in overlays.locales }
        if (bundled == null && custom.isEmpty()) return@run null
        val chain = (bundled ?: localeLayers.getValue("en")).toMutableList()
        for (layer in custom) if (layer !in chain) chain.add(layer)
        chain
    }

    /** Category and keys of each reference being resolved, innermost last. */
    private val resolving = ArrayDeque<String>()

    fun view(category: YamlCategory, secondary: String? = null, key: String = category.lowercase()): JsonObject =
        views.getOrPut(category to secondary) {
            val layers = this.layers
            requireNotNull(layers) { "Dictionary file not found for locale values: '$locale' or '$base' ($category/$key)" }
            val name = category.lowercase()
            val scalar = category == SEPARATOR || category == CURRENCY_SYMBOL
            val primary = when {
                scalar -> null
                category == CELL_PHONE -> PHONE_NUMBER.lowercase()
                else -> name
            }
            // English secondary files are alternatives to the primary, not additional overlays.
            val source = path("en", secondary ?: primary)
            var value = requireNotNull(store.projectionOrNull(source, name)) {
                "Missing default dictionary $source for $locale/$name/$key"
            }
            for ((index, layer) in layers.withIndex()) {
                if (index > 0 && layer in localeLayers) {
                    val files = linkedSetOf(path(layer, null), path(layer, primary))
                    if (secondary != null) files.add(path(layer, secondary))
                    for (file in files) {
                        val overlay = store.projectionOrNull(file, name) ?: continue
                        value = if (category == CELL_PHONE) overlay else merge(value, overlay)
                    }
                }
                // Caller overlays extend their own locale, in the order they were added.
                for (overlay in overlays[layer]) {
                    val data = overlay[name] ?: continue
                    value = if (category == CELL_PHONE) data else merge(value, data)
                }
            }
            if (scalar) JsonObject(mapOf(name to value)) else value.jsonObject
        }

    /** Only objects merge. Lists, including YAML aliases, are replaced as a unit. */
    private fun merge(default: JsonElement, overlay: JsonElement): JsonElement {
        if (default !is JsonObject || overlay !is JsonObject) return overlay
        return JsonObject(buildMap {
            putAll(default)
            for ((key, value) in overlay) {
                val previous = default[key]
                put(key, if (previous == null) value else merge(previous, value))
            }
        })
    }

    fun raw(category: YamlCategory, vararg keys: String): String {
        if (keys.size !in 1..3) throw UnsupportedOperationException("Unsupported keys length of ${keys.size}")
        val key = keys.first()
        val secondary = secondaryResources[category.lowercase() to key]
        val data = view(category, secondary, key)
        var value = data[key] ?: throw DictionaryKeyNotFoundException(
            "Parameter '$key' not found in '$category' category ($locale)"
        )
        for (i in 1 until keys.size) {
            if (value !is JsonObject) unsupported(value)
            val part = keys[i]
            if (part.isEmpty()) {
                require(i == keys.lastIndex) { "Secondary key can not be empty string." }
                val ordered = value.keys.sorted()
                value = value.getValue(ordered[random.nextInt(ordered.size)])
            } else {
                val level = if (i == 1) "Secondary" else "Third"
                value = value[part] ?: throw DictionaryKeyNotFoundException(
                    "$level key '$part' not found. ($locale/$category/$key)"
                )
            }
        }
        if (value is JsonObject && keys.size == 2) return render(value)
        while (value is JsonArray) {
            if (value.isEmpty()) return ""
            value = value[random.nextInt(value.size)]
        }
        if (value !is JsonPrimitive || (!value.isString && value.booleanOrNull != null)) unsupported(value)
        return value.content
    }

    private fun unsupported(value: JsonElement): Nothing =
        throw UnsupportedOperationException("Unsupported type of raw value: ${value::class.simpleName}")

    private fun render(value: JsonElement): String = when (value) {
        is JsonPrimitive -> value.content
        is JsonArray -> value.joinToString(prefix = "[", postfix = "]", transform = ::render)
        is JsonObject -> value.keys.sorted().joinToString(prefix = "{", postfix = "}") {
            "$it=${render(value.getValue(it))}"
        }
    }

    /** Resolve each reference inside its own category before returning to the enclosing text. */
    fun resolve(category: YamlCategory, vararg keys: String): String {
        val frame = (listOf(category.lowercase()) + keys).joinToString(".")
        if (resolving.size >= MAX_DEPTH) {
            // The shortest cycle ends at the latest earlier visit of this frame.
            val start = resolving.lastIndexOf(frame)
            val chain = (resolving.drop(start.coerceAtLeast(0)) + frame).joinToString(" -> ")
            val problem = if (start >= 0) "Circular expression reference" else "Expressions nest deeper than $MAX_DEPTH levels"
            throw IllegalStateException("$problem in '$locale': $chain")
        }
        resolving.addLast(frame)
        try {
            return expand(category, raw(category, *keys))
        } finally {
            resolving.removeLast()
        }
    }

    private fun expand(category: YamlCategory, text: String): String =
        expression.replace(text) { match ->
            val parts = match.groupValues[1].split('.')
            val prefix = parts.first()
            val lower = prefix.lowercase()
            when {
                parts.size == 1 -> resolve(category, prefix)
                lower in category.children -> resolve(category, lower, *parts.drop(1).toTypedArray())
                lower == category.lowercase() || prefix in category.aliases ->
                    resolve(category, *parts.drop(1).toTypedArray())
                prefix.first().isUpperCase() ->
                    resolve(YamlCategory.findByName(prefix), *parts.drop(1).toTypedArray())
                else -> resolve(category, *parts.toTypedArray())
            }
        }

    private companion object {
        /** Bundled dictionaries nest only a few levels; deeper chains are treated as cycles. */
        const val MAX_DEPTH = 32

        private val paths = payloadSources.associate { (it.locale to it.resource) to it.path }

        fun path(locale: String, resource: String?): String =
            paths[locale to resource] ?: if (resource == null) "$locale.yml" else "$locale/$resource.yml"
    }
}
