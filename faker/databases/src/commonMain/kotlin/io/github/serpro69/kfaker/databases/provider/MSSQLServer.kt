package io.github.serpro69.kfaker.databases.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.DATABASE] category. */
@Suppress("unused")
class MSSQLServer internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<MSSQLServer>(fakerService) {
    override val yamlCategory = YamlCategory.DATABASE
    override val secondaryCategory: Category = Category.ofName("MS_SQL_SERVER")
    override val localUniqueDataProvider = LocalUniqueDataProvider<MSSQLServer>()
    override val unique by uniqueView { MSSQLServer(fakerService) }

    init {
        fakerService.load(yamlCategory, secondaryCategory)
    }

    fun dataType() = resolve(secondaryCategory, "data_type")
}
