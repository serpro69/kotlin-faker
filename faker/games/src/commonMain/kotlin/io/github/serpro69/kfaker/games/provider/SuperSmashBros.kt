package io.github.serpro69.kfaker.games.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.GAMES] category. */
@Suppress("unused")
class SuperSmashBros internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<SuperSmashBros>(fakerService) {
    override val yamlCategory = YamlCategory.GAMES
    override val secondaryCategory: Category = Category.ofName("SUPER_SMASH_BROS")
    override val localUniqueDataProvider = LocalUniqueDataProvider<SuperSmashBros>()
    override val unique by uniqueView { SuperSmashBros(fakerService) }

    init {
        fakerService.load(yamlCategory, secondaryCategory)
    }

    fun fighter() = resolve(secondaryCategory, "fighter")

    fun stage() = resolve(secondaryCategory, "stage")
}
