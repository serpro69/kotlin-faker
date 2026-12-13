package io.github.serpro69.kfaker.runtime

/** Raw values for common components; locale normalization and stream creation belong to callers. */
internal class GenerationConfiguration(val locale: String, val randomSeed: Long?)

/**
 * Common selection boundary; implementations require a positive bound and return 0 <= value < bound.
 */
internal fun interface RandomOperations {
    fun nextInt(bound: Int): Int
}
