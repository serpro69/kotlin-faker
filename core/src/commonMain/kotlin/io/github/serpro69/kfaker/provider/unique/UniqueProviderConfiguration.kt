package io.github.serpro69.kfaker.provider.unique

import io.github.serpro69.kfaker.provider.FakeDataProvider
import kotlin.reflect.KClass
import kotlin.reflect.KFunction1
import kotlin.reflect.KProperty0

/**
 * Configure uniqueness per provider type and resolution key. Bound properties are read to identify
 * the provider. Local unique views have independent records and ignore global exclusions.
 *
 * Patterns use [Regex.containsMatchIn]. Equal seeded output requires the patterns and options to
 * compile and make the same matching decisions on each target.
 */
class UniqueProviderConfiguration internal constructor() {
    private val excluded = Exclusions()
    private val enabled = mutableMapOf<KClass<out FakeDataProvider>, ProviderRecords>()

    private class Exclusions {
        val values = mutableSetOf<String>()
        val patterns = mutableListOf<Regex>()

        fun rejects(value: String) = value in values || patterns.any { it.containsMatchIn(value) }
    }

    private class ProviderRecords {
        val excluded = Exclusions()
        val functions = mutableMapOf<String, Exclusions>()

        fun function(key: String) = functions.getOrPut(key) { Exclusions() }
    }

    internal fun accept(provider: KClass<out FakeDataProvider>, key: String, candidate: Any?): Boolean {
        val records = enabled[provider] ?: return true
        val value = candidate.toString()
        if (excluded.rejects(value) || records.excluded.rejects(value)) return false
        val function = records.function(key)
        if (function.rejects(value)) return false
        function.values.add(value)
        return true
    }

    fun <T : FakeDataProvider> enable(providerFunction: KProperty0<T>) {
        enabled.getOrPut(providerFunction.get()::class) { ProviderRecords() }
    }

    fun <T : FakeDataProvider> enable(
        providerFunction: KProperty0<T>,
        config: UniqueProviderConfiguration.() -> Unit,
    ) {
        enable(providerFunction)
        apply(config)
    }

    fun <T : FakeDataProvider> disable(providerFunction: KProperty0<T>) {
        enabled.remove(providerFunction.get()::class)
    }

    fun disableAll() {
        enabled.clear()
        excluded.values.clear()
        excluded.patterns.clear()
    }

    internal fun clearFunctions() {
        enabled.values.forEach { it.functions.clear() }
    }

    internal fun clear(provider: KClass<out FakeDataProvider>) {
        if (provider in enabled) enabled[provider] = ProviderRecords()
    }

    fun exclude(values: List<String>) {
        excluded.values.addAll(values)
    }

    fun exclude(func: () -> List<Regex>) {
        excluded.patterns.addAll(func())
    }

    @PublishedApi
    internal fun exclusionValues(provider: KClass<out FakeDataProvider>, key: String?): MutableSet<String>? {
        val records = enabled[provider] ?: return null
        return if (key == null) records.excluded.values else records.function(key).values
    }

    @PublishedApi
    internal fun exclusionPatterns(provider: KClass<out FakeDataProvider>, key: String?): MutableList<Regex>? {
        val records = enabled[provider] ?: return null
        return if (key == null) records.excluded.patterns else records.function(key).patterns
    }

    inline fun <reified T : FakeDataProvider> excludeFromProvider(values: List<String>) {
        exclusionValues(T::class, null)?.addAll(values)
    }

    inline fun <reified T : FakeDataProvider> excludeFromProvider(vararg values: String) {
        exclusionValues(T::class, null)?.addAll(values)
    }

    inline fun <reified T : FakeDataProvider> excludeFromProvider(patterns: () -> List<Regex>) {
        exclusionPatterns(T::class, null)?.addAll(patterns())
    }

    inline fun <reified T : FakeDataProvider> excludeFromFunction(
        providerFunction: KFunction1<T, String>,
        values: List<String>,
    ) {
        excludeFromFunction<T>(providerFunction.name, values)
    }

    inline fun <reified T : FakeDataProvider> excludeFromFunction(funcName: String, values: List<String>) {
        exclusionValues(T::class, funcName)?.addAll(values)
    }

    inline fun <reified T : FakeDataProvider> excludeFromFunction(funcName: String, vararg values: String) {
        exclusionValues(T::class, funcName)?.addAll(values)
    }

    inline fun <reified T : FakeDataProvider> excludeFromFunction(
        providerFunction: KFunction1<T, String>,
        patterns: () -> List<Regex>,
    ) {
        excludeFromFunction<T>(providerFunction.name, patterns)
    }

    inline fun <reified T : FakeDataProvider> excludeFromFunction(funcName: String, patterns: () -> List<Regex>) {
        excludeFromFunction<T>(funcName, *patterns().toTypedArray())
    }

    inline fun <reified T : FakeDataProvider> excludeFromFunction(funcName: String, vararg patterns: Regex) {
        exclusionPatterns(T::class, funcName)?.addAll(patterns)
    }
}
