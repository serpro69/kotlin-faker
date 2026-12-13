package io.github.serpro69.kfaker.provider

import io.github.serpro69.kfaker.*
import io.github.serpro69.kfaker.dictionary.*
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.CURRENCY_SYMBOL] category. */
@Suppress("unused")
class CurrencySymbol internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<CurrencySymbol>(fakerService) {
    override val yamlCategory = YamlCategory.CURRENCY_SYMBOL
    override val localUniqueDataProvider = LocalUniqueDataProvider<CurrencySymbol>()
    override val unique by uniqueView { CurrencySymbol(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun symbol() = resolve("currency_symbol")
}
