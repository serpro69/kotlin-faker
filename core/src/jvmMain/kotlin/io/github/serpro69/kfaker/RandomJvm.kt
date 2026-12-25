package io.github.serpro69.kfaker

/** JVM convenience for callers holding a Java enum class. */
fun <E : Enum<E>> IRandom.nextEnum(enum: Class<E>): E = nextEnum(enum.enumConstants)

/** Apply the predicate before the provider records an accepted entry for uniqueness. */
fun <E : Enum<E>> IRandom.nextEnum(enum: Class<E>, predicate: (E) -> Boolean): E =
    nextEnum(enum.enumConstants, predicate)
