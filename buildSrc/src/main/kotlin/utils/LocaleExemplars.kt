package utils

import com.ibm.icu.util.LocaleData
import com.ibm.icu.util.ULocale
import com.ibm.icu.util.VersionInfo
import java.io.File

/** Keep ICU and its locale fallback machinery entirely on the build classpath. */
fun generateExemplars(version: String, output: File) {
    check(VersionInfo.ICU_VERSION == VersionInfo.getInstance(version)) {
        "Expected ICU4J $version, loaded ${VersionInfo.ICU_VERSION}"
    }
    val tables = sortedMapOf<String, List<String>>()
    val locales = ULocale.getAvailableLocalesByType(ULocale.AvailableType.WITH_LEGACY_ALIASES)
    for (locale in locales + ULocale.ROOT) {
        val data = LocaleData.getInstance(locale)
        // Range iteration excludes multi-code-point strings such as Filipino "ng".
        fun characters(type: Int) = buildString {
            for (range in data.getExemplarSet(0, type).ranges()) {
                for (code in range.codepoint..range.codepointEnd) appendCodePoint(code)
            }
        }

        val table = listOf(
            characters(LocaleData.ES_STANDARD),
            characters(LocaleData.ES_AUXILIARY),
            characters(LocaleData.ES_INDEX),
            characters(LocaleData.ES_PUNCTUATION),
        )
        for (tag in listOf(locale.toLanguageTag(), locale.baseName.replace('_', '-'))) {
            if (tag.isEmpty()) continue
            val previous = tables.put(tag.lowercase(), table)
            check(previous == null || previous == table) { "Conflicting ICU tables for $tag" }
        }
    }

    // Emit ASCII source even for supplementary pairs and Kotlin string metacharacters.
    fun literal(value: String) = buildString {
        append('"')
        for (unit in value) append("\\u").append(unit.code.toString(16).padStart(4, '0'))
        append('"')
    }

    output.writeText(buildString {
        appendLine("package io.github.serpro69.kfaker.runtime")
        appendLine("// Generated from ICU4J $version, including legacy locale aliases.")
        appendLine("internal const val MAX_EXEMPLAR_TAG_LENGTH = ${tables.keys.maxOf { it.length }}")
        appendLine("internal fun exemplars(tag: String): Exemplars? = when (tag) {")
        for ((table, entries) in tables.entries.groupBy { it.value }) {
            val tags = entries.joinToString { "\"${it.key}\"" }
            appendLine("    $tags -> Exemplars(${table.joinToString(transform = ::literal)})")
        }
        appendLine("    else -> null")
        appendLine("}")
    })
}
