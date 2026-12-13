package io.github.serpro69.kfaker.commerce.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.RandomService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.provider.FakeDataProvider
import io.github.serpro69.kfaker.provider.YamlFakeDataProvider
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider
import io.github.serpro69.kfaker.provider.unique.UniqueProviderDelegate

/** [FakeDataProvider] implementation for [YamlCategory.BANK] category. */
@Suppress("unused")
class Bank internal constructor(fakerService: FakerService, private val randomService: RandomService) :
    YamlFakeDataProvider<Bank>(fakerService) {
    override val yamlCategory = YamlCategory.BANK
    override val localUniqueDataProvider = LocalUniqueDataProvider<Bank>()
    override val unique by UniqueProviderDelegate(localUniqueDataProvider, fakerService)

    private val countries =
        (fakerService.load(yamlCategory).getValue(yamlCategory).getValue("iban_details") as Map<*, *>)
            .keys.map { it as String }.sorted()

    fun name() = resolve("name")

    fun swiftBic() = resolve("swift_bic")

    fun ibanDetails(countryCode: String): String =
        with(fakerService) {
            val key = countryCode.lowercase()
            resolveUniqueValue("iban_details", key) {
                val country = key.ifEmpty { randomService.randomValue(countries) }
                fakerService.resolve(yamlCategory, "iban_details", country, "bban_pattern")
            }.regexify()
        }
}
