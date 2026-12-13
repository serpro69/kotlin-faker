package probe

import io.github.serpro69.kfaker.dictionary.payload.PayloadStore
import io.github.serpro69.kfaker.dictionary.payload.localeLayers
import io.github.serpro69.kfaker.dictionary.payload.payloadProjections
import io.github.serpro69.kfaker.dictionary.payload.payloadSources
import io.github.serpro69.kfaker.random.RandomSampling
import io.github.serpro69.kfaker.regex.PortableRegex

/** Local publication boundary only. Never promote this facade into production artifacts. */
class MechanismProbe(seed: Long) {
    private val store = PayloadStore()
    private val random = RandomSampling(seed)
    private val regex = PortableRegex(random)

    val sourceCount: Int get() = payloadSources.size
    val localeCount: Int get() = localeLayers.size
    val projectionCount: Int get() = payloadProjections.size
    val decodedCount: Int get() = store.decodedCount

    fun sourcePath(index: Int): String = payloadSources[payloadProjections[index].sourceId].path
    fun category(index: Int): String? = payloadProjections[index].category
    fun encodedProjection(index: Int): String = payloadProjections[index].json()
    fun decodedProjection(sourcePath: String, category: String?): String =
        store.projection(sourcePath, category).toString()

    fun nextLong(): Long = random.nextLong()
    fun nextInt(bound: Int): Int = random.nextInt(bound)
    fun nextDouble(): Double = random.nextDouble()
    fun regexify(pattern: String): String = regex.generate(pattern)
}
