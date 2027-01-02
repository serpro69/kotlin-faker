package io.github.serpro69.kfaker.movies.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.BACK_TO_THE_FUTURE] category. */
@Suppress("unused")
class BackToTheFuture internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<BackToTheFuture>(fakerService) {
    override val yamlCategory = YamlCategory.BACK_TO_THE_FUTURE
    override val localUniqueDataProvider = LocalUniqueDataProvider<BackToTheFuture>()
    override val unique by uniqueView { BackToTheFuture(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun characters() = resolve("characters")

    fun dates() = resolve("dates")

    fun quotes() = resolve("quotes")
}
