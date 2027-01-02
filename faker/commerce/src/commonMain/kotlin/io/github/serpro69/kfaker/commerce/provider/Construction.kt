package io.github.serpro69.kfaker.commerce.provider

import io.github.serpro69.kfaker.*
import io.github.serpro69.kfaker.dictionary.*
import io.github.serpro69.kfaker.provider.*
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.CONSTRUCTION] category. */
@Suppress("unused")
class Construction internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Construction>(fakerService) {
    override val yamlCategory = YamlCategory.CONSTRUCTION
    override val localUniqueDataProvider = LocalUniqueDataProvider<Construction>()
    override val unique by uniqueView { Construction(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun materials() = resolve("materials")
}
