@file:Suppress("unused")

package io.github.serpro69.kfaker.travel.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.LOCATIONS] category. */
class Australia internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Australia>(fakerService) {
    override val yamlCategory = YamlCategory.LOCATIONS
    override val secondaryCategory: Category = Category.ofName("AUSTRALIA")
    override val localUniqueDataProvider = LocalUniqueDataProvider<Australia>()
    override val unique by uniqueView { Australia(fakerService) }

    init {
        fakerService.load(yamlCategory, secondaryCategory)
    }

    fun locations() = resolve(secondaryCategory, "locations")

    fun animals() = resolve(secondaryCategory, "animals")

    fun states() = resolve(secondaryCategory, "states")
}
