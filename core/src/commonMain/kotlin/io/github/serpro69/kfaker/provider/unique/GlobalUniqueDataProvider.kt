package io.github.serpro69.kfaker.provider.unique

import io.github.serpro69.kfaker.provider.FakeDataProvider
import kotlin.reflect.KProperty0

/** Each Faker owns independent global configuration and history. */
class GlobalUniqueDataProvider internal constructor() : UniqueDataProvider() {
    internal val config = UniqueProviderConfiguration()

    /** Disable every provider and forget all global, provider and function exclusions. */
    override fun disableAll() = config.disableAll()

    /** Drop function history and function exclusions. Keep provider and global exclusions. */
    override fun clearAll() = config.clearFunctions()

    /** Reset one enabled provider, including its exclusions. Keep global exclusions. */
    fun <T : FakeDataProvider> clear(providerProperty: KProperty0<T>) {
        config.clear(providerProperty.get()::class)
    }

    fun configuration(function: UniqueProviderConfiguration.() -> Unit) {
        config.apply(function)
    }
}
