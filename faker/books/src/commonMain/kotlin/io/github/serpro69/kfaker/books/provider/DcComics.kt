package io.github.serpro69.kfaker.books.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.DC_COMICS] category. */
@Suppress("unused")
class DcComics internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<DcComics>(fakerService) {
    override val yamlCategory = YamlCategory.DC_COMICS
    override val localUniqueDataProvider = LocalUniqueDataProvider<DcComics>()
    override val unique by uniqueView { DcComics(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun hero() = resolve("hero")

    fun heroine() = resolve("heroine")

    fun villain() = resolve("villain")

    fun name() = resolve("name")

    fun title() = resolve("title")
}
