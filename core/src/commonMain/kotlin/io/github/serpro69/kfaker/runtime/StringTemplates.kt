package io.github.serpro69.kfaker.runtime

import kotlin.random.Random

internal fun Random.numerify(template: String): String = buildString(template.length) {
    for (char in template) append(if (char == '#') '0' + nextInt(10) else char)
}

internal fun Random.letterify(template: String, upper: Boolean?): String = buildString(template.length) {
    for (char in template) append(if (char == '?') nextLetter(upper ?: nextBoolean()) else char)
}
