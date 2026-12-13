package io.github.serpro69.kfaker

import com.github.curiousoddman.rgxgen.RgxGen
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.dictionary.Dictionary
import io.github.serpro69.kfaker.dictionary.DictionaryResolver
import io.github.serpro69.kfaker.dictionary.RawExpression
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.dictionary.lowercase
import io.github.serpro69.kfaker.dictionary.payload.PayloadStore
import io.github.serpro69.kfaker.runtime.RandomOperations
import java.util.EnumMap
import java.util.Locale
import kotlin.random.asJavaRandom

/** JVM facade for embedded dictionary lookup, expression resolution and string generation. */
class FakerService internal constructor(
    internal val faker: AbstractFaker,
    locale: String,
    store: PayloadStore,
) {
    internal constructor(faker: AbstractFaker) : this(faker, faker.config.locale, PayloadStore())

    internal constructor(faker: AbstractFaker, locale: Locale) :
        this(faker, locale.toLanguageTag(), PayloadStore())

    internal val randomService = RandomService(faker.config)
    private val resolver =
        DictionaryResolver(locale, RandomOperations { randomService.nextInt(it) }, store)

    // Retain the JVM load API. Resolution never reads this mutable compatibility snapshot.
    internal var dictionary: Dictionary = EnumMap(YamlCategory::class.java)
        private set

    /** Load the requested resource and include previously loaded siblings in the JVM snapshot. */
    fun load(category: YamlCategory, secondaryCategory: Category? = null): Dictionary {
        val data = resolver.view(category, secondaryCategory?.lowercase()).snapshot()
        val siblings = LinkedHashMap(dictionary[category].orEmpty())
        siblings.putAll(data)
        dictionary = EnumMap(dictionary).apply { put(category, siblings) }
        return dictionary
    }

    @Suppress("MemberVisibilityCanBePrivate")
    internal fun unload(category: YamlCategory, vararg secondaryCategory: Category): Dictionary {
        if (secondaryCategory.isNotEmpty()) {
            secondaryCategory.forEach { dictionary[category]?.remove(it.lowercase()) }
        } else dictionary.remove(category)
        return dictionary
    }

    @Suppress("unused")
    internal fun unloadAll(): Dictionary {
        YamlCategory.values().forEach { unload(it) }
        return dictionary
    }

    fun getRawValue(category: YamlCategory, vararg keys: String): RawExpression =
        RawExpression(resolver.raw(category, *keys))

    fun getRawValue(category: YamlCategory, key: String): RawExpression =
        RawExpression(resolver.raw(category, key))

    fun getRawValue(category: YamlCategory, key: String, secondaryKey: String): RawExpression =
        RawExpression(resolver.raw(category, key, secondaryKey))

    fun getRawValue(
        category: YamlCategory,
        key: String,
        secondaryKey: String,
        thirdKey: String,
    ): RawExpression = RawExpression(resolver.raw(category, key, secondaryKey, thirdKey))

    /**
     * Expands dictionary references recursively. Each reference uses the category of its own
     * source, so `#{Name.name}` expands its nested first and last names in the name dictionary.
     * Literal digit and letter placeholders remain for numerify and letterify.
     */
    fun resolve(category: YamlCategory, key: String): String = resolver.resolve(category, key)

    fun resolve(category: YamlCategory, key: String, secondaryKey: String): String =
        resolver.resolve(category, key, secondaryKey)

    fun resolve(
        category: YamlCategory,
        key: String,
        secondaryKey: String,
        thirdKey: String,
    ): String = resolver.resolve(category, key, secondaryKey, thirdKey)

    /**
     * Replaces every `#` char for this [String] receiver with a random int from 0 to 9 inclusive
     * and returns the modified [String].
     */
    val String.numerify: () -> String
        get() = {
            map { if (it == '#') randomService.nextInt(10).toString() else "$it" }.joinToString("")
        }

    /**
     * Replaces every `?` char for this [String] receiver with a random letter from the English
     * alphabet and returns the modified [String].
     *
     * @param upper set to `true` or `false` to control the case of generated letters
     */
    @Suppress("KDocUnresolvedReference")
    val String.letterify: (upper: Boolean?) -> String
        get() = { upper ->
            map {
                    if (it == '?') {
                        randomService
                            .nextLetter(upper = upper ?: randomService.nextBoolean())
                            .toString()
                    } else "$it"
                }
                .joinToString("")
        }

    /**
     * Replaces every `?` char for this [String] receiver with a random upper-case letter from the
     * English alphabet and returns the modified [String].
     */
    fun String.letterify() = letterify(true)

    /** Returns a random string generated from this [String] receiver pattern. */
    val String.regexify: () -> String
        get() = { RgxGen.parse(this).generate(faker.config.random.asJavaRandom()) }
}
