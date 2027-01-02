package io.github.serpro69.kfaker.provider.unique

import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.runtime.GenerationConfiguration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class UniquenessTest {
    private class Owner {
        val global = GlobalUniqueDataProvider()
        val first = Provider(global)
        val second = Other()
    }

    private class Other : FakeDataProvider

    private class Provider(private val global: GlobalUniqueDataProvider) : FakeDataProvider {
        val local = LocalUniqueDataProvider<Provider>()
        val unique: Provider by local.view({ Provider(global) }) { it.local }

        fun fixed() = value("fixed")

        fun value(value: String, key: String = "fixed") = local.resolve(this, global, key, 0) { value }
    }

    @Test
    fun localViewSharesClearsButLeavesOrdinaryCallsAlone() {
        val first = Owner().first
        val view = first.unique
        assertSame(view, first.unique)
        assertSame(view, view.unique)
        assertEquals("fixed", view.fixed())
        repeat(2) { assertEquals("fixed", first.fixed()) }
        assertFailsWith<RetryLimitException> { view.fixed() }
        assertEquals("fixed", view.value("fixed", "other"))
        first.local.clear("fixed")
        assertEquals("fixed", view.fixed())
        assertFailsWith<RetryLimitException> { view.value("fixed", "other") }
        view.local.clearAll()
        assertEquals("fixed", view.value("fixed", "other"))
        first.local.disableAll()
        assertEquals("fixed", view.value("fixed", "other"))
        assertFailsWith<RetryLimitException> { view.value("fixed", "other") }
    }

    @Test
    fun globalHistoryIsPartitionedByOwnerProviderAndKey() {
        val left = Owner()
        val right = Owner()
        for (owner in listOf(left, right)) {
            owner.global.configuration {
                enable(owner::first)
                enable(owner::second)
            }
            val first = owner.first
            assertEquals("fixed", first.fixed())
            owner.global.configuration { enable(owner::first) }
            assertFailsWith<RetryLimitException> { first.fixed() }
            assertEquals("fixed", first.unique.fixed())
            assertEquals("fixed", first.value("fixed", "other"))
            val second = LocalUniqueDataProvider<Other>()
            assertEquals("fixed", second.resolve(owner.second, owner.global, "fixed", 0) { "fixed" })
            assertFailsWith<RetryLimitException> {
                second.resolve(owner.second, owner.global, "fixed", 0) { "fixed" }
            }
            owner.global.configuration { disable(owner::first) }
            repeat(2) { assertEquals("fixed", first.fixed()) }
            owner.global.configuration { enable(owner::first) }
            assertEquals("fixed", first.fixed())
            assertFailsWith<RetryLimitException> { first.unique.fixed() }
        }
    }

    @Test
    fun disabledProvidersIgnoreExclusionsUntilEnabled() {
        val owner = Owner()
        owner.global.configuration {
            excludeFromProvider<Provider>(listOf("list"))
            excludeFromProvider<Provider>("vararg")
            excludeFromProvider<Provider> { error("disabled provider") }
            excludeFromFunction<Provider>("fixed", listOf("function"))
            excludeFromFunction<Provider>("fixed", "ignored")
            excludeFromFunction<Provider>("fixed", Regex("pattern"))
            enable(owner::first)
        }
        for (value in listOf("list", "vararg", "function", "ignored", "pattern")) {
            assertEquals(value, owner.first.value(value))
            assertFailsWith<RetryLimitException> { owner.first.value(value) }
        }
    }

    @Test
    fun exclusionsAndResetScopesRemainDistinct() {
        val owner = Owner()
        val first = owner.first
        owner.global.clear(owner::first)
        owner.global.configuration {
            enable(owner::first) {
                exclude(listOf("global"))
                exclude { listOf(Regex("abc", RegexOption.IGNORE_CASE)) }
                excludeFromProvider<Provider>(listOf("provider"))
                excludeFromProvider<Provider>("more")
                excludeFromProvider<Provider> { listOf(Regex("p[0-9]")) }
                excludeFromFunction(Provider::fixed, listOf("function"))
                excludeFromFunction<Provider>("fixed", "another")
                excludeFromFunction(Provider::fixed) { listOf(Regex("end$")) }
                excludeFromFunction<Provider>("fixed", Regex("^begin"))
            }
        }
        val global = listOf("global", "xABCy")
        val provider = listOf("provider", "more", "xp9y")
        val function = listOf("function", "another", "the-end", "beginning")
        assertEquals("ignored", first.value("ignored"))
        for (item in global + provider + function) {
            assertFailsWith<RetryLimitException> { first.value(item) }
            assertEquals(item, first.unique.value(item))
        }
        for (item in function) assertEquals(item, first.value(item, "other"))
        owner.global.clearAll()
        for (item in function + "ignored") assertEquals(item, first.value(item))
        assertFailsWith<RetryLimitException> { first.value("ignored") }
        for (item in global + provider) assertFailsWith<RetryLimitException> { first.value(item) }
        owner.global.clear(owner::first)
        for (item in provider) assertEquals(item, first.value(item))
        for (item in global) assertFailsWith<RetryLimitException> { first.value(item) }
        owner.global.disableAll()
        repeat(2) { assertEquals("global", first.value("global")) }
        owner.global.configuration { enable(owner::first) }
        for (item in global) assertEquals(item, first.value(item))
        assertFailsWith<RetryLimitException> { first.unique.value("global") }
    }

    @Test
    fun everyRejectionConsumesTheSameBoundedBudget() {
        val owner = Owner()
        val first = owner.first
        owner.global.configuration {
            enable(owner::first)
            exclude(listOf("global"))
            excludeFromProvider<Provider>("provider")
            excludeFromFunction<Provider>("fixed", Regex("deny"))
        }
        first.fixed()
        var draws = 0
        val candidates = listOf("fixed", "global", "provider", "denied-deny", "fresh")
        val fresh = first.local.resolve(first, owner.global, "fixed", 4) { candidates[draws++] }
        assertEquals("fresh", fresh)
        assertEquals(5, draws)
        draws = 0
        val failure = assertFailsWith<RetryLimitException> {
            first.local.resolve(first, owner.global, "unused", 10000) {
                draws++
                "global"
            }
        }
        assertEquals(10001, draws)
        assertEquals("Retry limit of 10000 exceeded", failure.message)
        val view = first.unique
        view.fixed()
        draws = 0
        val retried = view.local.resolve(view, owner.global, "fixed", 1) {
            if (draws++ == 0) "fixed" else "new"
        }
        assertEquals("new", retried)
        assertEquals(2, draws)
        assertFailsWith<RetryLimitException> { view.value("new") }
    }

    @Test
    fun seededExclusionConsumesExactlyTheRejectedAndAcceptedDraws() {
        val owner = Owner()
        val random = GenerationConfiguration("en", 0L).newRandom()
        owner.global.configuration {
            enable(owner::first)
            exclude { listOf(Regex("^-[0-9]")) }
        }
        // The first raw word for seed zero is negative. The second is the reference below.
        val number = owner.first.local.resolve(owner.first, owner.global, "number", 1) {
            random.nextLong()
        }
        assertEquals(7960286522194355700L, number)
    }

    @Test
    fun retryFailuresRetainTheirCauses() {
        val cause = IllegalArgumentException("bad argument")
        assertSame(cause, RetryLimitException(cause).cause)
        assertSame(cause, RetryLimitException("failed", cause).cause)
    }
}
