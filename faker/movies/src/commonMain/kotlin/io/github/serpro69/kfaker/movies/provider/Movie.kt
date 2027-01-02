package io.github.serpro69.kfaker.movies.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.MOVIE] category. */
@Suppress("unused")
class Movie internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Movie>(fakerService) {
    override val yamlCategory = YamlCategory.MOVIE
    override val localUniqueDataProvider = LocalUniqueDataProvider<Movie>()
    override val unique by uniqueView { Movie(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun title() = resolve("title")

    fun quote() = resolve("quote")
}
