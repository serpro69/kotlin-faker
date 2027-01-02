package io.github.serpro69.kfaker.movies.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.DEPARTED] category. */
@Suppress("unused")
class Departed internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Departed>(fakerService) {
    override val yamlCategory = YamlCategory.DEPARTED
    override val localUniqueDataProvider = LocalUniqueDataProvider<Departed>()
    override val unique by uniqueView { Departed(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun actors() = resolve("actors")

    fun characters() = resolve("characters")

    fun quotes() = resolve("quotes")
}
