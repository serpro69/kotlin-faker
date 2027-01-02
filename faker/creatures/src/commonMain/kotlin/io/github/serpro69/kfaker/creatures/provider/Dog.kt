package io.github.serpro69.kfaker.creatures.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.Category
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.CREATURE] category. */
@Suppress("unused")
class Dog internal constructor(fakerService: FakerService) :
    YamlFakeDataProvider<Dog>(fakerService) {
    override val yamlCategory = YamlCategory.CREATURE
    override val secondaryCategory: Category = Category.ofName("DOG")
    override val localUniqueDataProvider = LocalUniqueDataProvider<Dog>()
    override val unique by uniqueView { Dog(fakerService) }

    init {
        fakerService.load(yamlCategory, secondaryCategory)
    }

    fun name() = resolve(secondaryCategory, "name")

    fun breed() = resolve(secondaryCategory, "breed")

    fun sound() = resolve(secondaryCategory, "sound")

    fun memePhrase() = resolve(secondaryCategory, "meme_phrase")

    fun age() = resolve(secondaryCategory, "age")

    fun coatLength() = resolve(secondaryCategory, "coat_length")

    fun size() = resolve(secondaryCategory, "size")
}
