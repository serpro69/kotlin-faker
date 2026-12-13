package io.github.serpro69.kfaker.provider.misc

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.provider.AbstractFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** Provides functions for generating values from string expressions. */
class StringProvider internal constructor(fakerService: FakerService) :
    AbstractFakeDataProvider<StringProvider>(fakerService) {
    override val category: Category = Category.ofName("STRING")
    override val localUniqueDataProvider = LocalUniqueDataProvider<StringProvider>()
    override val unique: StringProvider by uniqueView { StringProvider(fakerService) }

    /**
     * Replaces every `#` char for this [template] string with a random int from 0 to 9 inclusive,
     * and returns the modified [String].
     */
    fun numerify(template: String) =
        with(fakerService) { resolveUniqueValue("numerify", template.numerify) }

    /**
     * Replaces every `?` char for this [template] string with a random letter from the English
     * alphabet, and returns the modified [String].
     *
     * @param upper set to `true` or `false` to control the case of generated letters.
     */
    fun letterify(template: String, upper: Boolean? = null) =
        with(fakerService) { resolveUniqueValue("letterify") { template.letterify(upper) } }

    /**
     * Applies [numerify] before [letterify], regardless of placeholder order in [template].
     *
     * @param upper set to `true` or `false` to control the case of generated letters.
     */
    fun bothify(template: String, upper: Boolean? = null) =
        with(fakerService) {
            resolveUniqueValue("bothify") { template.numerify().letterify(upper) }
        }

    /**
     * Generates a string from a portable pattern. For example, `regexify("""\d{3}""")` yields
     * three ASCII digits. Supports literals, escaped metacharacters, dot, character classes,
     * ascending ranges, groups (including `(?:...)`), alternatives and outer anchors.
     * The shorthands `\d`, `\w`, `\s` and their uppercase complements use ASCII.
     * Repetition supports `?`, `{n}`, `{n,m}`, `*` and `+`. The last two stop at 16 repetitions.
     *
     * @throws IllegalArgumentException with a UTF-16 position and reason before any random draw
     *   for unsupported syntax (including lookarounds, flags and backreferences) or exceeded
     *   limits of 16,384 pattern units, 4,096 output units or repetitions, 64 nested groups,
     *   256 distinct class characters and 65,536 generation steps.
     */
    fun regexify(template: String) =
        with(fakerService) { resolveUniqueValue("regexify", template.regexify) }

    /**
     * Generates from [Regex.pattern] using the same portable grammar as the string overload.
     * @throws IllegalArgumentException before any random draw for nonempty [Regex.options],
     *   Java-only pattern flags or unsupported syntax.
     */
    fun regexify(regex: Regex): String {
        // Java Pattern can carry flags (e.g. UNICODE_CHARACTER_CLASS) absent from RegexOption.
        if (regex.options.isEmpty()) {
            val flags = regex.toPattern().flags()
            require(flags == 0) { "Unsupported Java regex flags: $flags" }
        }
        return resolveUniqueValue("regexify") { fakerService.regexGenerator.generate(regex) }
    }
}
