package io.github.serpro69.kfaker.provider

import io.github.serpro69.kfaker.*
import io.github.serpro69.kfaker.dictionary.*
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.SEPARATOR] category. */
@Suppress("unused")
class Separator internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Separator>(fakerService) {
    override val yamlCategory = YamlCategory.SEPARATOR
    override val localUniqueDataProvider = LocalUniqueDataProvider<Separator>()
    override val unique by uniqueView { Separator(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun separator() = resolve("separator")
}
