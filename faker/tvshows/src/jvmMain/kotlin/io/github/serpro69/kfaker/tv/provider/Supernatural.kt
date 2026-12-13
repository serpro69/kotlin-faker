@file:Suppress("unused")

package io.github.serpro69.kfaker.tv.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.SUPERNATURAL] category. */
class Supernatural internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Supernatural>(fakerService) {
    override val yamlCategory = YamlCategory.SUPERNATURAL
    override val localUniqueDataProvider = LocalUniqueDataProvider<Supernatural>()
    override val unique by uniqueView { Supernatural(fakerService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun character(): String = resolve("character")

    fun creature(): String = resolve("creature")

    fun weapon(): String = resolve("weapon")
}
