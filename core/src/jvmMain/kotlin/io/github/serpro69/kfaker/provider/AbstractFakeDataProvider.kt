package io.github.serpro69.kfaker.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.provider.misc.StringProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/**
 * Abstract class for all concrete [FakeDataProvider]'s that do not use yml files as data source.
 *
 * @param T type of data provider (i.e. [StringProvider])
 */
abstract class AbstractFakeDataProvider<T : FakeDataProvider>
internal constructor(protected val fakerService: FakerService) : FakeDataProvider {

    /** Category of `this` fake data provider class. */
    protected abstract val category: Category

    /** A [LocalUniqueDataProvider] instance that is used with this [unique] provider. */
    protected abstract val localUniqueDataProvider: LocalUniqueDataProvider<T>

    /** An instance of [T] for generating unique values */
    abstract val unique: T

    /** Create a cached view with the same services and local history as this provider. */
    protected fun <P : AbstractFakeDataProvider<P>> P.uniqueView(factory: () -> P): Lazy<P> =
        this.localUniqueDataProvider.view(factory) { it.localUniqueDataProvider }

    /** Clears used unique values for the function [name] of this provider. */
    fun clear(name: String) = localUniqueDataProvider.clear(name)

    /** Clears all used unique values of this provider. */
    fun clearAll() = localUniqueDataProvider.clearAll()

    protected fun resolveUniqueValue(primaryKey: String, result: () -> String): String =
        resolveValue(primaryKey, null, null, result)

    protected fun resolveUniqueValue(
        primaryKey: String,
        secondaryKey: String?,
        result: () -> String,
    ): String = resolveValue(primaryKey, secondaryKey, null, result)

    protected fun resolveUniqueValue(
        primaryKey: String,
        secondaryKey: String?,
        thirdKey: String?,
        result: () -> String,
    ): String = resolveValue(primaryKey, secondaryKey, thirdKey, result)

    protected fun <T> resolveUniqueValue(primaryKey: String, result: () -> T): T {
        return resolveValue(primaryKey, null, null, result)
    }

    private fun <R> resolveValue(
        primaryKey: String,
        secondaryKey: String?,
        thirdKey: String?,
        generate: () -> R,
    ): R {
        val faker = fakerService.faker
        val key = listOfNotNull(primaryKey, secondaryKey, thirdKey).joinToString("$")
        return localUniqueDataProvider.resolve(
            this, faker.unique, key, faker.config.uniqueGeneratorRetryLimit, generate
        )
    }
}
