package io.github.serpro69.kfaker.tv.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.BOJACK_HORSEMAN] category. */
@Suppress("unused")
class BojackHorseman internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<BojackHorseman>(fakerService) {
    override val yamlCategory = YamlCategory.BOJACK_HORSEMAN
    override val localUniqueDataProvider = LocalUniqueDataProvider<BojackHorseman>()
    override val unique by uniqueView { BojackHorseman(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun characters() = resolve("characters")

    fun quotes() = resolve("quotes")

    fun tongueTwisters() = resolve("tongue_twisters")
}
