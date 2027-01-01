package io.github.serpro69.kfaker.books.provider

import io.github.serpro69.kfaker.*
import io.github.serpro69.kfaker.dictionary.*
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.LOVECRAFT] category. */
@Suppress("unused")
class Lovecraft internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Lovecraft>(fakerService) {
    override val yamlCategory = YamlCategory.LOVECRAFT
    override val localUniqueDataProvider = LocalUniqueDataProvider<Lovecraft>()
    override val unique by uniqueView { Lovecraft(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun fhtagn() = resolve("fhtagn")

    fun deity() = resolve("deity")

    fun location() = resolve("location")

    fun tome() = resolve("tome")

    fun words() = resolve("words")
}
