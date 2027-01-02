package io.github.serpro69.kfaker.tv.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.FRIENDS] category. */
@Suppress("unused")
class Friends internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Friends>(fakerService) {
    override val yamlCategory = YamlCategory.FRIENDS
    override val localUniqueDataProvider = LocalUniqueDataProvider<Friends>()
    override val unique by uniqueView { Friends(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun characters() = resolve("characters")

    fun locations() = resolve("locations")

    fun quotes() = resolve("quotes")
}
