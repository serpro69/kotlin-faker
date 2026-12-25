package io.github.serpro69.kfaker.provider

import io.github.serpro69.kfaker.AbstractFaker
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import io.github.serpro69.kfaker.helper.isPrivateNet
import io.github.serpro69.kfaker.helper.isReservedNet
import io.github.serpro69.kfaker.provider.misc.RandomProvider
import kotlin.random.Random
import kotlin.test.*
import kotlinx.datetime.LocalDate

class ComposedProvidersTest {
    private class Owner(locale: String, seed: Long) : AbstractFaker(fakerConfig {
        this.locale = locale
        randomSeed = seed
        uniqueGeneratorRetryLimit = 1
    }) {
        val service get() = fakerService
    }

    private fun service(locale: String = "en", seed: Long = 0L) = Owner(locale, seed).service

    @Test
    fun emiratesCodeWorksForNamedAndSampledLookups() {
        val address = Address(service(seed = 436L))
        assertEquals("United Arab Emirates", address.countryByCode("AE"))
        // With the English keys sorted, seed 436 first selects united_arab_emirates.
        assertEquals(
            listOf("AE", "AE"),
            listOf(address.countryByName("united_arab_emirates"), address.countryByName("")),
        )
    }

    @Test
    fun addressTemplatesExpandNamesBeforeDigits() {
        val address = Address(service())
        assertEquals("Reicherttown", address.city())
        assertEquals("Naderborough, South Dakota", address.cityWithState())
        assertEquals("Hammes Avenue", address.streetName())
        assertEquals("52249 Becker Burgs", address.streetAddress())
        assertEquals(
            "Apt. 753 71102 Hirthe Greens, Isauraport, IA 05491-5545",
            address.unique.fullAddress(),
        )
    }

    @Test
    fun addressFieldsAndNumericPostcodesFollowSeedOrder() {
        val address = Address(service())
        assertEquals("West", address.cityPrefix())
        assertEquals("haven", address.citySuffix())
        assertEquals("China", address.country())
        assertEquals("SB", address.countryCode())
        assertEquals("HTI", address.countryCodeLong())
        assertEquals("30901", address.buildingNumber())
        assertEquals("Summer", address.communityPrefix())
        assertEquals("Pointe", address.communitySuffix())
        assertEquals("Autumn Crossing", address.community())
        assertEquals("Hill", address.streetSuffix())
        assertEquals("Apt. 249", address.secondaryAddress())
        assertEquals("80190-2881", address.postcode())
        assertEquals("90054", address.postcodeByState("CA"))
        assertEquals("South Carolina", address.state())
        assertEquals("LA", address.stateAbbr())
        assertEquals("Europe/Copenhagen", address.timeZone())
        assertEquals("PO Box 7110", address.mailbox())
        assertEquals("United States of America", address.defaultCountry())
    }

    @Test
    fun regionalPostcodeUsesPortablePatternAndLocalCountry() {
        val address = Address(service("fr_CA"))
        assertEquals("Y0B7T3", address.postcode())
        assertEquals("CA", address.countryCode())
        assertEquals("Canada", address.defaultCountry())
    }

    @Test
    fun swissPhonesCombineRegionalFormatsWithFrenchAndEnglishFields() {
        val phone = PhoneNumber(service("fr-CH"))
        assertEquals("416", phone.areaCode())
        assertEquals("33", phone.countryCode())
        assertEquals("415", phone.exchangeCode())
        assertEquals("03 70 30 90 16", phone.phoneNumber())
        assertEquals("1775", phone.extension())
        assertEquals("2491", phone.unique.subscriberNumber())
        assertSame(phone.cellPhone, phone.cellPhone)
        assertEquals("01902.881549", phone.cellPhone.unique.number())
    }

    @Test
    fun moneyUsesFallbackCurrencyAndDrawsOnlyRequestedDecimals() {
        val service = service("uk")
        assertEquals(" та ", Separator(service).unique.separator())
        val currency = CurrencySymbol(service)
        assertEquals("$", currency.unique.symbol())
        assertFailsWith<RetryLimitException> { currency.unique.symbol() }
        currency.clearAll()
        assertEquals("$", currency.unique.symbol())
        val money = Money(service)
        assertEquals("$1,234.00", money.amount(1234..1234))
        assertEquals("$-42", money.amount(-42..-42, generateDecimals = false))
        assertEquals("$1 234 567,47", money.amount(1234567..1234567, true, " ", ","))
        assertEquals("$1,954,456,298.13", money.unique.amount())
        assertEquals(-4214222208109204676L, service.randomService.nextLong())
    }

    @Test
    fun generatedAndSuppliedEmailNamesShareTheOwnerStream() {
        val service = service()
        val internet = Internet(service, Name(service))
        assertEquals("pilar.hilll.dc@nader.test", internet.email())
        assertEquals("Foo.BÄR@botsford.test", internet.email("Foo. BÄR"))
        assertEquals("mose.mills@pagac.test", internet.safeEmail())
        assertEquals("Case@ortiz.test", internet.safeEmail("Case"))
        assertEquals(-4337222557917806714L, service.randomService.nextLong())
    }

    @Test
    fun uniqueInternetRetainsTheSuppliedNameProvider() {
        // Separate streams distinguish the injected Name from a replacement on Internet's owner.
        val names = Name(service())
        val service = service(seed = 22)
        val internet = Internet(service, names)
        assertSame(internet.unique, internet.unique)
        assertEquals("pilar.hilll.dc@nader.example", internet.unique.email())
        assertEquals("Morar", names.lastName())
    }

    @Test
    fun domainLabelsAndUserAgentKeysUsePortableTextRules() {
        val service = service()
        val internet = Internet(service, Name(service))
        assertEquals("baer.example", internet.domain(domain = "Bär.Example"))
        assertEquals("jaskolski.white.example", internet.domain(subdomain = true))
        assertEquals("schneider.baer.example", internet.domain(true, "Bär"))
        assertEquals("one.two.three", internet.domain(true, "One.Two.Three"))
        assertEquals("turkey", internet.slug())
        assertEquals("biz", internet.domainSuffix())
        assertEquals("example", internet.safeDomainSuffix())
        assertTrue(internet.userAgent("CHROME").contains("Chrome/"))
        assertTrue(internet.botUserAgent("DuckDucKBot").contains("DuckDuckBot"))
    }

    @Test
    fun networkAddressesUseTheSameSeededStream() {
        val service = service()
        val internet = Internet(service, Name(service))
        assertEquals("175.244.79.236", internet.iPv4Address())
        val privateAddress = internet.privateIPv4Address()
        assertEquals("169.254.60.135", privateAddress)
        assertTrue(isPrivateNet(privateAddress))
        assertTrue(isReservedNet("192.0.2.1"))
        assertFalse(isReservedNet("192.0.3.1"))
        assertEquals("b0a6:3d09:def6:db7b:a92f:4d19:80ab:1255", internet.iPv6Address())
        assertEquals("86:64:ac:d7:0d:6a", internet.macAddress())
        assertEquals("aa:0b:4c:69:7b:00", internet.macAddress("aa:b"))
    }

    @Test
    fun publicAddressesSkipPrivateCandidates() {
        val service = service(seed = 22)
        val internet = Internet(service, Name(service))
        // The first four draws produce 10.78.51.66.
        assertEquals("86.236.60.140", internet.publicIPv4Address())
    }

    @Test
    fun publicAddressesRetryTheZeroPrefixOnTheOwnerStream() {
        val service = service(seed = 6)
        val internet = Internet(service, Name(service))
        // The first four draws produce 0.153.70.144.
        assertEquals("39.112.148.80", internet.publicIPv4Address())
        assertEquals(2174459033575661147L, service.randomService.nextLong())
        assertTrue(isReservedNet("0.153.70.144"))
        assertFalse(isReservedNet("1.153.70.144"))
    }

    private class ReservedThenPublic(private val rejected: Int) : Random() {
        var draws = 0
            private set

        override fun nextBits(bitCount: Int): Int = error("Expected bounded octet draws")
        override fun nextInt(until: Int) = if (draws++ < rejected * 4) 0 else 1
    }

    private fun internetWith(source: Random) =
        object : AbstractFaker(fakerConfig { random = source }) {
            val internet = Internet(fakerService, Name(fakerService))
        }.internet

    @Test
    fun publicAddressesAcceptTheLastCandidate() {
        val source = ReservedThenPublic(99_999)
        assertEquals("1.1.1.1", internetWith(source).publicIPv4Address())
        assertEquals(400_000, source.draws)
    }

    @Test
    fun publicAddressExhaustionLeavesTheNextCandidateForReuse() {
        val source = ReservedThenPublic(100_000)
        val internet = internetWith(source)
        assertFailsWith<RetryLimitException> { internet.publicIPv4Address() }
        assertEquals(400_000, source.draws)
        assertEquals("1.1.1.1", internet.publicIPv4Address())
        assertEquals(400_004, source.draws)
    }

    @Test
    fun personAndRandomProviderShareTheOwnerStream() {
        val service = service(seed = 42)
        val person = Person(service.randomService.random)
        val random = RandomProvider(service)
        assertEquals(LocalDate(1993, 4, 13), person.birthDate(30, LocalDate(2024, 2, 29)))
        assertEquals(2949826092126892291L, random.nextLong())
    }
}
