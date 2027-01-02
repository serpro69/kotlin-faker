package io.github.serpro69.kfaker.tv.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.BIG_BANG_THEORY] category. */
@Suppress("unused")
class BigBangTheory internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<BigBangTheory>(fakerService) {
    override val yamlCategory = YamlCategory.BIG_BANG_THEORY
    override val localUniqueDataProvider = LocalUniqueDataProvider<BigBangTheory>()
    override val unique by uniqueView { BigBangTheory(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun characters() = resolve("characters")

    fun quotes() = resolve("quotes")
}
