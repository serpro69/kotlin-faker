package io.github.serpro69.kfaker.runtime

import io.github.serpro69.kfaker.random.RandomSampling
import kotlin.random.Random

/** A scalar seed starts a fresh stream per owner. An injected source keeps its identity. */
internal class GenerationConfiguration(
    val locale: String,
    val randomSeed: Long?,
    private val random: Random = Random.Default,
) {
    fun newRandom(): Random = randomSeed?.let { RandomSampling(it) } ?: random
}

/**
 * Common selection boundary; implementations require a positive bound and return 0 <= value < bound.
 */
internal fun interface RandomOperations {
    fun nextInt(bound: Int): Int
}
