@file:JvmName("FakerConfigBuilder")

package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.provider.misc.RandomProviderConfig
import io.github.serpro69.kfaker.runtime.GenerationConfiguration
import kotlin.random.Random

/** Configuration for implementations of [AbstractFaker]. */
class FakerConfig
private constructor(
    val locale: String,
    random: Random,
    randomSeed: Long?,
    val uniqueGeneratorRetryLimit: Int,
    internal val randomProviderConfig: RandomProviderConfig?,
) {
    private val generation = GenerationConfiguration(locale, randomSeed, random)

    /** Direct reads and standalone [randomClassInstance] calls share this advancing stream. */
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
     */
    @FakerDsl
    class Builder internal constructor() {
        var locale = "en"
        var random: Random = Random.Default
        var randomSeed: Long? = null
        var uniqueGeneratorRetryLimit = 100
        private var randomProviderConfig: RandomProviderConfig? = null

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

        fun build() =
            FakerConfig(
                locale,
                random,
                randomSeed,
                uniqueGeneratorRetryLimit,
                randomProviderConfig,
            )

        fun randomClassInstance(configurator: RandomProviderConfig.() -> Unit) {
            randomProviderConfig?.apply(configurator)
                ?: run { randomProviderConfig = RandomProviderConfig().also(configurator) }
        }
    }
}

/**
 * Applies the the [block] function to [ConfigBuilder] and returns as an instance of [FakerConfig]
 * from that builder.
 */
fun fakerConfig(block: ConfigBuilder): FakerConfig = FakerConfig.Builder().apply(block).build()

/**
 * Lambda with [FakerConfig.Builder] receiver type that returns a [Unit].
 *
 * Used with DSL functions to construct an instance of [FakerConfig] by applying the results of the
 * function to the [FakerConfig.Builder].
 */
typealias ConfigBuilder = FakerConfig.Builder.() -> Unit
