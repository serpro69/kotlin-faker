package io.github.serpro69.kfaker.provider.unique

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.provider.AbstractFakeDataProvider
import io.github.serpro69.kfaker.provider.FakeDataProvider
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KClass
import kotlin.reflect.KProperty
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.isAccessible
import kotlin.reflect.jvm.javaField

/**
 * Local provider for unique values.
 *
 * This provider is used in [T] implementation of [FakeDataProvider] class, and controls unique
 * generation configuration of [T]'s functions.
 *
 * Example usage:
 * ```
 * Faker().address.unique().country()
 * ```
 */
class LocalUniqueDataProvider<T : FakeDataProvider> : UniqueDataProvider() {
    //    override val config: UniqueProviderConfiguration
    //        get() = TODO("Not yet implemented")
    //    override val markedUnique: MutableSet<FakeDataProvider> = mutableSetOf()
    //    override val usedValues = hashMapOf<String, MutableSet<String>>()

    internal val markedUnique: MutableSet<FakeDataProvider> = mutableSetOf()
    internal val usedValues = hashMapOf<String, MutableSet<String>>()

    /** In `this` class the function works the same as [clearAll] implementation. */
    override fun disableAll() {
        clearAll()
    }

    override fun clearAll() {
        usedValues.keys.forEach { k -> usedValues[k] = mutableSetOf() }
    }

    /**
     * Clears the already returned (used) unique values for the function with provided [name].
     *
     * Example usage:
     * ```
     * address.unique.clear("country") // clear (reset) unique values for 'country' function
     * ```
     */
    fun clear(name: String) {
        usedValues[name] = mutableSetOf()
    }
}

/**
 * Delegate class for [LocalUniqueDataProvider] used to return local providers that generate unique
 * values.
 *
 * @param T an implementation of [AbstractFakeDataProvider]
 * @property uniqueDataProvider [LocalUniqueDataProvider] of [T] type.
 */
@Suppress("UNCHECKED_CAST")
class UniqueProviderDelegate<T : AbstractFakeDataProvider<*>>(
    private val uniqueDataProvider: LocalUniqueDataProvider<T>,
    private val fakerService: FakerService,
) : ReadOnlyProperty<T, T> {

    override fun getValue(thisRef: T, property: KProperty<*>): T {
        return if (uniqueDataProvider.markedUnique.any { it::class == thisRef::class }) {
            uniqueDataProvider.markedUnique.first { it::class == thisRef::class } as T
        } else {
            val cls = property.returnType.classifier as KClass<T>
            val prop = cls.memberProperties.first { it.name == "localUniqueDataProvider" }
            val constructor = requireNotNull(cls.primaryConstructor) {
                "No primary constructor found for ${cls.simpleName}"
            }
            // Resolve every primary-constructor argument so that providers depending on
            // other providers (e.g. Internet(fakerService, Name)) or carrying extra state
            // (e.g. IataCode(fakerService, country)) can be reconstructed. The FakerService
            // is injected; any other argument is copied from the originating instance.
            val args = constructor.parameters.map { param ->
                if (param.type.classifier == FakerService::class) {
                    fakerService
                } else {
                    val member = cls.memberProperties.firstOrNull { it.name == param.name }
                        ?: throw NoSuchElementException(
                            "Unable to resolve constructor argument '${param.name}' for ${cls.simpleName}"
                        )
                    member.isAccessible = true
                    (member as KProperty1<T, *>).get(thisRef)
                }
            }
            val newRef = requireNotNull(constructor.call(*args.toTypedArray()))
            prop.javaField?.let {
                it.isAccessible = true
                it.set(newRef, uniqueDataProvider)
                uniqueDataProvider.markedUnique.add(newRef)
                newRef
            } ?: throw NoSuchElementException("Unable to get java field for property $prop")
        }
    }
}
