@file:JvmName("FakerConfigBuilder")

package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.dictionary.LocaleOverlays
import io.github.serpro69.kfaker.runtime.GenerationConfiguration
import kotlin.jvm.JvmName
import kotlin.jvm.JvmStatic
import kotlin.random.Random

/** Shared locale, random source and uniqueness settings for Faker instances. */
class FakerConfig
private constructor(
    val locale: String,
    random: Random,
    randomSeed: Long?,
    val uniqueGeneratorRetryLimit: Int,
    internal val localeOverlays: LocaleOverlays,
) {
    private val generation = GenerationConfiguration(locale, randomSeed, random)

    /** Direct reads and standalone generators share this advancing stream. */
    val random: Random by lazy { generation.newRandom() }

    /** Each seeded Faker owns its stream independently of standalone calls. */
    internal fun newRandom(): Random = generation.newRandom()

    companion object {
        @JvmStatic fun builder() = Builder()
    }

    /**
     * @property locale Sets the [FakerConfig.locale] when creating an instance of [FakerConfig]
     *   with this [Builder]. Default: `"en"`.
     * @property random Shared caller-owned source. Calls from different Fakers advance the same
     *   stream in call order. Defaults to [Random.Default].
     * @property randomSeed Takes precedence over [random]. Each Faker starts independently at the
     *   same position, so choices can correlate across families. Use distinct seeds to avoid this.
     * @property uniqueGeneratorRetryLimit Sets the [FakerConfig.uniqueGeneratorRetryLimit] when
     *   creating an instance of [FakerConfig] with this [Builder]. Default: `100`.
     *
     * Use [localeOverlay] to extend a bundled locale or define a new one with your own data.
     */
    @FakerDsl
    class Builder internal constructor() {
        var locale = "en"
        var random: Random = Random.Default
        var randomSeed: Long? = null
        var uniqueGeneratorRetryLimit = 100

        fun withLocale(locale: String): Builder {
            this.locale = locale
            return this
        }

        fun withRandom(random: Random): Builder {
            this.random = random
            return this
        }

        fun withRandomSeed(seed: Long): Builder {
            this.randomSeed = seed
            return this
        }

        fun withUniqueGeneratorRetryLimit(retryLimit: Int): Builder {
            this.uniqueGeneratorRetryLimit = retryLimit
            return this
        }

        private val overlays = mutableListOf<String>()

        /**
         * Adds dictionary data on top of the bundled data, for this configuration only.
         *
         * [json] uses the layout of the bundled locale files, as JSON:
         * `{"en-PAK": {"faker": {"address": {"city": ["Karachi", "Lahore"]}}}}`.
         * It may hold several locales. Objects merge key by key and lists replace the bundled list.
         * Each overlay applies right after the bundled data of its own locale, so an `en` overlay is
         * seen by every locale and an `en-PAK` overlay only by `en-PAK`. When several overlays set
         * the same key, the one added last wins. A locale with no bundled data can be defined this
         * way; it falls back to its base language and then to `en`.
         *
         * The text is validated when [build] runs: invalid JSON, an unknown category, a `null`
         * value or a reference to an unknown category throws [IllegalArgumentException].
         */
        fun localeOverlay(json: String): Builder {
            overlays.add(json)
            return this
        }

        fun build() =
            FakerConfig(
                locale,
                random,
                randomSeed,
                uniqueGeneratorRetryLimit,
                LocaleOverlays.parse(overlays.toList()),
            )
    }
}

/** Builds a configuration by applying [block] to a fresh builder. */
fun fakerConfig(block: ConfigBuilder): FakerConfig = FakerConfig.Builder().apply(block).build()

/**
 * Lambda with [FakerConfig.Builder] receiver type that returns a [Unit].
 *
 * Used with DSL functions to construct an instance of [FakerConfig] by applying the results of the
 * function to the [FakerConfig.Builder].
 */
typealias ConfigBuilder = FakerConfig.Builder.() -> Unit
