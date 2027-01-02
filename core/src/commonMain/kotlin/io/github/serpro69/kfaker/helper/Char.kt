package io.github.serpro69.kfaker.helper

// Freeze the JVM blank-field character set across all targets.
private const val WHITESPACE =
    "\t\n\u000B\u000C\r\u001C\u001D\u001E\u001F \u00A0\u1680\u2000\u2001\u2002\u2003" +
        "\u2004\u2005\u2006\u2007\u2008\u2009\u200A\u2028\u2029\u202F\u205F\u3000"

internal fun String.isBlankField(): Boolean = all { it in WHITESPACE }

private fun String.lowercaseAscii(): String = buildString(length) {
    for (c in this@lowercaseAscii) append(if (c in 'A'..'Z') c.lowercaseChar() else c)
}

// Kelvin sign is the non-ASCII capital that previously lowercased to an ASCII key character.
internal fun String.userAgentKey(): String = replace('\u212A', 'k').lowercaseAscii()

internal fun emailLocalPart(name: String, generateName: () -> String): String =
    if (name.isBlankField()) generateName().replace(".", "").replace(" ", ".").lowercaseAscii()
    else name.replace(" ", "")

/** Domain labels keep only ASCII word characters and hyphens after explicit transliteration. */
internal fun prepare(string: String, locale: String): String {
    val replacements =
        when (locale) {
            "uk" -> ukrainian
            "ru" -> russian
            else -> latin
        }
    return buildString {
        for (c in string.lowercaseAscii()) {
            if (c in 'a'..'z' || c in '0'..'9' || c == '_' || c == '-') append(c)
            else append(replacements[c].orEmpty())
        }
    }
}

private val latin =
    mapOf(
        'æ' to "ae",
        'ø' to "oe",
        'å' to "aa",
        'ä' to "ae",
        'ö' to "oe",
        'ü' to "ue",
        'ß' to "ss",
        'Æ' to "ae",
        'Ø' to "oe",
        'Å' to "aa",
        'Ä' to "ae",
        'Ö' to "oe",
        'Ü' to "ue",
        '\u212B' to "aa", // Angstrom sign matched å in the JVM regex. Capital ẞ did not match ß.
    )

// Shared entries from the BGN/PCGN-based tables. Unlisted characters are omitted.
private val cyrillic =
    latin + mapOf(
        'а' to "a",
        'б' to "b",
        'в' to "v",
        'г' to "h",
        'д' to "d",
        'е' to "e",
        'ж' to "zh",
        'з' to "z",
        'й' to "y",
        'к' to "k",
        'л' to "l",
        'м' to "m",
        'н' to "n",
        'о' to "o",
        'п' to "p",
        'р' to "r",
        'с' to "s",
        'т' to "t",
        'у' to "u",
        'ф' to "f",
        'х' to "kh",
        'ц' to "ts",
        'ч' to "ch",
        'ш' to "sh",
        'щ' to "shch",
        'ю' to "yu",
        'я' to "ya",
        'А' to "a",
        'Б' to "b",
        'В' to "v",
        'Г' to "h",
        'Д' to "d",
        'Е' to "e",
        'Ж' to "zh",
        'З' to "z",
        'Й' to "y",
        'К' to "k",
        'Л' to "l",
        'М' to "m",
        'Н' to "n",
        'О' to "o",
        'П' to "p",
        'Р' to "r",
        'С' to "s",
        'Т' to "t",
        'У' to "u",
        'Ф' to "f",
        'Х' to "kh",
        'Ц' to "ts",
        'Ч' to "ch",
        'Ш' to "sh",
        'Щ' to "shch",
        'Ю' to "yu",
        'Я' to "ya",
    )

private val ukrainian =
    cyrillic + mapOf(
        'ґ' to "g",
        'є' to "ye",
        'и' to "y",
        'і' to "i",
        'ї' to "yi",
        'Ґ' to "g",
        'Є' to "ye",
        'И' to "y",
        'І' to "i",
        'Ї' to "yi",
    )

// The old ы/Ы replacement was Cyrillic у, removed by the final ASCII filter.
private val russian =
    cyrillic + mapOf(
        'ё' to "ye",
        'и' to "i",
        'э' to "e",
        'Ё' to "ye",
        'И' to "i",
        'Э' to "e",
    )
