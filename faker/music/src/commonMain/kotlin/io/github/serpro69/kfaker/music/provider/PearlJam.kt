package io.github.serpro69.kfaker.music.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.PEARL_JAM] category. */
@Suppress("unused")
class PearlJam internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<PearlJam>(fakerService) {
    override val yamlCategory = YamlCategory.PEARL_JAM
    override val localUniqueDataProvider = LocalUniqueDataProvider<PearlJam>()
    override val unique by uniqueView { PearlJam(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun musicians() = resolve("musicians")

    fun albums() = resolve("albums")

    fun songs() = resolve("songs")
}
