package io.github.serpro69.kfaker.music.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.ROCK_BAND] category. */
@Suppress("unused")
class RockBand internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<RockBand>(fakerService) {
    override val yamlCategory = YamlCategory.ROCK_BAND
    override val localUniqueDataProvider = LocalUniqueDataProvider<RockBand>()
    override val unique by uniqueView { RockBand(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun name() = resolve("name")

    fun song() = resolve("song")
}
