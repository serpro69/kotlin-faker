package io.github.serpro69.kfaker.provider

import io.github.serpro69.kfaker.*
import io.github.serpro69.kfaker.dictionary.*
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.ID_NUMBER] category. */
@Suppress("unused")
class IdNumber internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<IdNumber>(fakerService) {
    override val yamlCategory = YamlCategory.ID_NUMBER
    override val localUniqueDataProvider = LocalUniqueDataProvider<IdNumber>()
    override val unique by uniqueView { IdNumber(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun invalid() = with(fakerService) { resolve("invalid").numerify() }
}
