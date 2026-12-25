package io.github.serpro69.kfaker.provider.misc

internal actual fun Regex.checkPlatformFlags() {
    // Pattern.UNICODE_CHARACTER_CLASS can be absent from Kotlin's options.
    if (options.isEmpty()) {
        val flags = toPattern().flags()
        require(flags == 0) { "Unsupported Java regex flags: $flags" }
    }
}
