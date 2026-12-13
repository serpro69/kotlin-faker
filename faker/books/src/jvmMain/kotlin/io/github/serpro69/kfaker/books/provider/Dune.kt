package io.github.serpro69.kfaker.books.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.RandomService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider

/** [FakeDataProvider] implementation for [YamlCategory.DUNE] category. */
@Suppress("unused")
class Dune
internal constructor(fakerService: FakerService, private val randomService: RandomService) :
    YamlFakeDataProvider<Dune>(fakerService) {
    override val yamlCategory = YamlCategory.DUNE
    override val localUniqueDataProvider = LocalUniqueDataProvider<Dune>()
    override val unique by uniqueView { Dune(fakerService, randomService) }

    init {
        fakerService.load(yamlCategory)
    }

    fun characters() = resolve("characters")

    fun titles() = resolve("titles")

    fun planets() = resolve("planets")

    fun cities() = resolve("cities")

    fun quotes(character: QuoteCharacter = randomService.nextEnum()) =
        resolve("quotes", character.name.lowercase())

    fun sayings(origin: SayingOrigin = randomService.nextEnum()) =
        resolve("sayings", origin.name.lowercase())

    enum class QuoteCharacter {
        GUILD_NAVIGATOR,
        EMPEROR,
        PAUL,
        THUFIR,
        JESSICA,
        IRULAN,
        MOHIAM,
        GURNEY,
        LETO,
        STILGAR,
        LIET_KYNES,
        PARDOT_KYNES,
        BARON_HARKONNEN,
        PITER,
        ALIA,
        MAPES,
        DUNCAN,
        YUEH,
    }

    enum class SayingOrigin {
        BENE_GESSERIT,
        FREMEN,
        MENTAT,
        MUADDIB,
        ORANGE_CATHOLIC_BIBLE,
    }
}
