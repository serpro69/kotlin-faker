package io.github.serpro69.kfaker.tv.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.SEINFELD] category. */
@Suppress("unused")
class Seinfeld internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Seinfeld>(fakerService) {
    override val yamlCategory = YamlCategory.SEINFELD
    override val localUniqueDataProvider = LocalUniqueDataProvider<Seinfeld>()
    override val unique by uniqueView { Seinfeld(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun character() = resolve("character")

    fun quote() = resolve("quote")

    fun business() = resolve("business")
}
