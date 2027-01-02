package io.github.serpro69.kfaker.tv.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.TWIN_PEAKS] category. */
@Suppress("unused")
class TwinPeaks internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<TwinPeaks>(fakerService) {
    override val yamlCategory = YamlCategory.TWIN_PEAKS
    override val localUniqueDataProvider = LocalUniqueDataProvider<TwinPeaks>()
    override val unique by uniqueView { TwinPeaks(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun characters() = resolve("characters")

    fun locations() = resolve("locations")

    fun quotes() = resolve("quotes")
}
