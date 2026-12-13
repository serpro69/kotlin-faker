package io.github.serpro69.kfaker.commerce.provider

import io.github.serpro69.kfaker.*
import io.github.serpro69.kfaker.dictionary.*
import io.github.serpro69.kfaker.provider.*
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.SUBSCRIPTION] category. */
@Suppress("unused")
class Subscription internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Subscription>(fakerService) {
    override val yamlCategory = YamlCategory.SUBSCRIPTION
    override val localUniqueDataProvider = LocalUniqueDataProvider<Subscription>()
    override val unique by uniqueView { Subscription(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun plans() = resolve("plans")

    fun statuses() = resolve("statuses")

    fun paymentMethods() = resolve("payment_methods")

    fun subscriptionTerms() = resolve("subscription_terms")

    fun paymentTerms() = resolve("payment_terms")
}
