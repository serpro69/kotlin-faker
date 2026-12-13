package io.github.serpro69.kfaker

import io.github.serpro69.kfaker.dictionary.YamlCategoryData
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.long

/** Detach the legacy mutable JVM load result from the resolver's cached projections. */
internal fun JsonObject.snapshot(): YamlCategoryData =
    keys.sorted().associateWithTo(linkedMapOf()) { getValue(it).snapshotValue() }

private fun JsonElement.snapshotValue(): Any = when (this) {
    is JsonObject -> snapshot()
    is JsonArray -> map { it.snapshotValue() }
    is JsonPrimitive -> if (isString) content else booleanOrNull ?: intOrNull ?: long
}
