package io.github.serpro69.kfaker.dictionary.payload

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

internal data class PayloadSource(
    val path: String,
    val locale: String,
    val parsedRootKey: String,
    val resource: String?,
)

internal data class PayloadProjection(
    val sourceId: Int,
    val category: String?, // null retains non-faker locale metadata, such as en.time
    val sourceKindRank: Int, // locale-wide (0), primary file (1), secondary file (2)
    val chunks: Int,
    val json: () -> String,
)

internal val payloadSources: List<PayloadSource> by lazy { generatedSources() }
internal val payloadProjections: List<PayloadProjection> by lazy { generatedProjections() }

/** A null category selects metadata. Missing projections return null to allow locale fallback. */
internal fun interface DictionaryResources {
    fun projection(sourcePath: String, category: String?): String?
}

internal object EmbeddedDictionaries : DictionaryResources {
    private val index = payloadProjections.associateBy { payloadSources[it.sourceId].path to it.category }

    override fun projection(sourcePath: String, category: String?): String? =
        index[sourcePath to category]?.let { it.json() }
}

/** Cache decoded projections independently, even within one locale-wide source. */
internal class PayloadStore(private val resources: DictionaryResources = EmbeddedDictionaries) {
    private val decoded = mutableMapOf<Pair<String, String?>, JsonElement>()

    val decodedCount: Int
        get() = decoded.size

    fun projectionOrNull(sourcePath: String, category: String?): JsonElement? {
        val key = sourcePath to category
        return decoded.getOrPut(key) {
            val text = resources.projection(sourcePath, category) ?: return null
            Json.parseToJsonElement(text)
        }
    }

    fun projection(sourcePath: String, category: String?): JsonElement =
        projectionOrNull(sourcePath, category)
            ?: error("Missing payload projection: $sourcePath / $category")
}
