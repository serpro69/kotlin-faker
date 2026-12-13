package io.github.serpro69.kfaker.helper

import kotlin.random.Random

internal fun Random.macAddress(prefix: String): String {
    val bytes = prefix.split(':').filterNot { it.isBlankField() }.map { it.hexToInt() }
    require(bytes.size <= 6) { "A MAC prefix cannot exceed six bytes" }
    require(bytes.all { it in 0..255 }) { "A MAC prefix must contain only byte values" }
    val suffix = List(6 - bytes.size) { nextInt(256) }
    return (bytes + suffix).joinToString(":") { it.toString(16).padStart(2, '0') }
}
