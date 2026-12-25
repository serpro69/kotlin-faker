package io.github.serpro69.kfaker.provider

import io.github.serpro69.kfaker.FakerService
import io.github.serpro69.kfaker.dictionary.YamlCategory
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.helper.emailLocalPart
import io.github.serpro69.kfaker.helper.isReservedNet
import io.github.serpro69.kfaker.helper.macAddress
import io.github.serpro69.kfaker.helper.prepare
import io.github.serpro69.kfaker.helper.userAgentKey
import io.github.serpro69.kfaker.provider.unique.LocalUniqueDataProvider
import kotlin.jvm.JvmOverloads

/** [FakeDataProvider] implementation for [YamlCategory.INTERNET] category. */
@Suppress("unused")
class Internet internal constructor(fakerService: FakerService, private val nameProvider: Name) :
    YamlFakeDataProvider<Internet>(fakerService) {
    override val yamlCategory = YamlCategory.INTERNET
    override val localUniqueDataProvider = LocalUniqueDataProvider<Internet>()
    override val unique by uniqueView { Internet(fakerService, nameProvider) }

    init {
        fakerService.load(yamlCategory)
    }

    fun domain(subdomain: Boolean = false, domain: String? = null): String {
        val locale = fakerService.faker.config.locale
        fun name() = prepare(nameProvider.lastName().substringBefore(' '), locale)

        val parts = if (domain == null) {
            mutableListOf(name())
        } else {
            domain.split(".").map { prepare(it, locale) }.toMutableList()
        }
        if (parts.size < 2) parts.add(safeDomainSuffix())
        if (subdomain && parts.size < 3) parts.add(0, name())
        return parts.joinToString(".")
    }

    /** Returns a random IPv4 address */
    fun iPv4Address() = List(4) { fakerService.randomService.nextInt(0, 255) }.joinToString(".")

    /** Returns a random private IPv4 address */
    fun privateIPv4Address(): String {
        val ranges = fakerService.randomService.randomValue(privateIpv4Ranges)
        return ranges.map { fakerService.randomService.nextInt(it) }.joinToString(".")
    }

    /**
     * Draws complete IPv4 addresses until one passes the private and reserved network checks.
     *
     * @throws RetryLimitException after 100,000 rejected addresses in this call.
     */
    fun publicIPv4Address(): String {
        repeat(PUBLIC_IPV4_ATTEMPTS) {
            val address = iPv4Address()
            if (!isReservedNet(address)) return address
        }
        throw RetryLimitException("Rejected $PUBLIC_IPV4_ATTEMPTS private or reserved IPv4 addresses")
    }

    /**
     * Returns a random IPv6 address
     *
     * Example:
     * ```
     * Faker().internet.iPv6Address() // => 176f:cfec:c73b:e0cb:534d:4b3e:db4e:3b53
     * ```
     */
    fun iPv6Address(): String =
        List(8) { fakerService.randomService.nextInt(65_536).toString(16) }.joinToString(":")

    /**
     * Returns a lowercase MAC address. The optional [prefix] accepts up to six colon-separated
     * hexadecimal bytes. Blank fields are ignored. Invalid bytes fail before any draw.
     *
     * Examples:
     * ```
     * Faker().internet.macAddress() // => 17:12:d9:fc:fe:f6
     * Faker().internet.macAddress("a") // => 0a:11:ed:7c:b5:af
     * Faker().internet.macAddress("aa") // => aa:ec:eb:54:b9:f5
     * Faker().internet.macAddress("aa:ce") // => aa:ce:e3:e1:83:c4
     *
     * ```
     */
    fun macAddress(prefix: String = ""): String = fakerService.randomService.random.macAddress(prefix)

    /** Generated names fold ASCII capitals only. Supplied names retain their case. */
    @JvmOverloads
    fun email(name: String = ""): String {
        val localName = emailLocalPart(name) { nameProvider.name() }
        return "$localName@${domain()}"
    }

    @JvmOverloads fun safeEmail(name: String = "") = "${email(name).substringBeforeLast(".")}.test"

    fun slug(): String = resolve("slug")

    fun domainSuffix(): String = resolve("domain_suffix")

    fun safeDomainSuffix(): String = resolve("safe_domain_suffix")

    fun userAgent(browserType: String): String = resolve("user_agent", browserType.userAgentKey())

    fun botUserAgent(type: String): String = resolve("bot_user_agent", type.userAgentKey())
}

private const val PUBLIC_IPV4_ATTEMPTS = 100_000

// Private, Host, and Link-Local network address blocks as defined in
// https://en.wikipedia.org/wiki/IPv4#Special-use_addresses
private val privateIpv4Ranges =
    listOf(
        // 10.0.0.0/8     - Used for local communications within a private network
        listOf(10..10, 0..255, 0..255, 1..255),
        // 100.64.0.0/10  - Shared address space for communications between an ISP and its
        // subscribers
        listOf(100..100, 64..127, 0..255, 1..255),
        // 127.0.0.0/8    - Used for loopback addresses to the local host
        listOf(127..127, 0..255, 0..255, 1..255),
        // 169.254.0.0/16 - Used for link-local addresses between two hosts on a single link when
        listOf(169..169, 254..254, 0..255, 1..255),
        // 172.16.0.0/12  - Used for local communications within a private network
        listOf(172..172, 16..31, 0..255, 1..255),
        // 192.0.0.0/24   - IETF Protocol Assignments
        listOf(192..192, 0..0, 0..0, 1..255),
        // 192.168.0.0/16 - Used for local communications within a private network
        listOf(192..192, 168..168, 0..255, 1..255),
        // 198.18.0.0/15  - Used for benchmark testing of inter-network communications between
        // subnets
        listOf(198..198, 18..19, 0..255, 1..255),
    )
