package io.github.serpro69.kfaker.provider.unique

import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.provider.FakeDataProvider

/** Local history is shared only between a provider and its cached unique view. */
class LocalUniqueDataProvider<T : FakeDataProvider> : UniqueDataProvider() {
    private var history = mutableMapOf<String, MutableSet<String>>()
    private var unique: T? = null

    /** Only the new instance is marked unique. Asking that instance for its view returns itself. */
    internal fun view(factory: () -> T, state: (T) -> LocalUniqueDataProvider<T>): Lazy<T> = lazy {
        unique ?: factory().also { provider ->
            val local = state(provider)
            local.history = history
            local.unique = provider
        }
    }

    override fun disableAll() = clearAll()

    override fun clearAll() = history.clear()

    fun clear(name: String) {
        history.remove(name)
    }

    internal fun <R> resolve(
        provider: FakeDataProvider,
        global: GlobalUniqueDataProvider,
        key: String,
        retryLimit: Int,
        generate: () -> R,
    ): R {
        var retries = 0
        while (true) {
            val candidate = generate()
            val accepted =
                if (unique === provider) {
                    history.getOrPut(key) { mutableSetOf() }.add(candidate.toString())
                } else {
                    global.config.accept(provider::class, key, candidate)
                }
            if (accepted) return candidate
            if (retries >= retryLimit) throw RetryLimitException("Retry limit of $retries exceeded")
            retries++
        }
    }
}
