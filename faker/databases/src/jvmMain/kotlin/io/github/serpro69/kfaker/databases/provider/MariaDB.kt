package io.github.serpro69.kfaker.databases.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.DATABASE] category. */
@Suppress("unused")
class MariaDB internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<MariaDB>(fakerService) {
    override val yamlCategory = YamlCategory.DATABASE
    override val secondaryCategory: Category = Category.ofName("MARIADB")
    override val localUniqueDataProvider = LocalUniqueDataProvider<MariaDB>()
    override val unique by uniqueView { MariaDB(fakerService) }

    init {
        fakerService.load(yamlCategory, secondaryCategory)
    }

    fun dataType() = resolve(secondaryCategory, "data_type")

    fun engine() = resolve(secondaryCategory, "engine")
}
