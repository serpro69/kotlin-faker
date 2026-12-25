package io.github.serpro69.kfaker.provider

import io.github.serpro69.kfaker.AbstractFaker
import io.github.serpro69.kfaker.dictionary.YamlCategory.SOURCE
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import io.github.serpro69.kfaker.provider.misc.CryptographyProvider
import io.github.serpro69.kfaker.provider.misc.StringProvider
import kotlin.test.*

class CommonProvidersTest {
    private val owner = object : AbstractFaker(fakerConfig {
        randomSeed = 0L
        uniqueGeneratorRetryLimit = 1
    }) {
        val service get() = fakerService
    }
    private val service = owner.service

    @Test
    fun nameTemplatesResolveNestedNamesInOrder() {
        val names = Name(service)
        assertEquals("Pilar Hilll DC", names.name())
        assertEquals("Diego", names.maleFirstName())
        assertEquals("Refugio", names.femaleFirstName())
        assertEquals("Oakley", names.neutralFirstName())
        assertEquals("Angel", names.firstName())
        assertEquals("Crist", names.lastName())
        assertEquals("Chuck Becker Ortiz", names.unique.nameWithMiddle())
    }

    @Test
    fun dictionaryProvidersShareOneOwnerStream() {
        assertEquals("black", Color(service).unique.name())
        val currency = Currency(service)
        assertEquals("EGP", currency.code())
        assertEquals("UIC-Franc", currency.name())
        assertEquals("₪", currency.unique.symbol())
        val gender = Gender(service)
        assertEquals("Agender", gender.types())
        assertEquals("Female", gender.binaryTypes())
        assertEquals("m", gender.unique.shortBinaryTypes())
        assertEquals("000-90-1631", IdNumber(service).unique.invalid())
        assertEquals(-5382347917484077799L, service.randomService.nextLong())
    }

    @Test
    fun filesKeepNestedMimeTypeKeys() {
        val file = File(service)
        assertEquals("mp4", file.unique.extension())
        val mime = file.mimeType
        assertSame(mime, file.mimeType)
        assertEquals("application/atom+xml", mime.application())
        assertEquals("audio/L24", mime.audio())
        assertEquals("image/svg+xml", mime.image())
        assertEquals("message/rfc822", mime.message())
        assertEquals("model/mesh", mime.model())
        assertEquals("multipart/encrypted", mime.multipart())
        assertEquals("text/javascript", mime.text())
        assertEquals("video/quicktime", mime.unique.video())
    }

    @Test
    fun measurementKeepsMetricAndCustomaryKeysDistinct() {
        val units = Measurement(service)
        assertEquals("foot", units.height())
        assertEquals("yard", units.length())
        assertEquals("teaspoon", units.volume())
        assertEquals("ounce", units.weight())
        assertEquals("meter", units.metricHeight())
        assertEquals("decimeter", units.metricLength())
        assertEquals("liter", units.metricVolume())
        assertEquals("dekagram", units.unique.metricWeight())
    }

    @Test
    fun sourceLoadsItsDictionaryWithoutDrawing() {
        val source = Source(service)
        assertTrue("hello_world" in service.dictionary.getValue(SOURCE))
        assertSame(source.unique, source.unique.unique)
        assertEquals("print('Hello World!')", service.resolve(SOURCE, "hello_world", "python"))
        assertEquals(-2152535657050944081L, service.randomService.nextLong())
    }

    @Test
    fun templatesAndRegexShareDrawsAndUniquenessKeys() {
        val strings = StringProvider(service)
        assertEquals("5?0", strings.numerify("#?#"))
        assertEquals("B#M", strings.letterify("?#?", upper = true))
        assertEquals("q7", strings.bothify("?#", upper = false))
        assertEquals("309", strings.regexify("""\d{3}"""))
        assertEquals("aba", strings.regexify(Regex("[ab]{3}")))
        assertEquals(-8781561602181964933L, service.randomService.nextLong())

        assertEquals("fixed", strings.unique.regexify("fixed"))
        assertFailsWith<RetryLimitException> { strings.unique.regexify(Regex("fixed")) }
        assertEquals("fixed", strings.regexify("fixed"))
        strings.clear("regexify")
        assertEquals("fixed", strings.unique.regexify(Regex("fixed")))
    }

    @Test
    fun invalidPatternsAndOptionsLeaveTheStreamIntact() {
        val strings = StringProvider(service)
        assertFailsWith<IllegalArgumentException> { strings.regexify("[ab]|(?=x)x") }
        val flagged = Regex("[ab]", RegexOption.IGNORE_CASE)
        assertFailsWith<IllegalArgumentException> { strings.unique.regexify(flagged) }
        assertEquals("m5東京q0", strings.bothify("?#東京?#"))
        assertEquals("iasDZ", strings.letterify("?????"))
    }

    @Test
    fun hashStringsHaveLowercaseHexDigitsAndExpectedWidths() {
        val crypto = CryptographyProvider(service)
        fun checkHex(length: Int, value: String) {
            assertEquals(length, value.length)
            assertTrue(value.all { it in "0123456789abcdef" })
        }
        val md5 = crypto.md5()
        assertEquals("9e9654b6d0305935f0e6174635aa0c9f", md5)
        checkHex(32, md5)
        checkHex(40, crypto.sha1())
        checkHex(56, crypto.sha224())
        checkHex(64, crypto.sha256())
        checkHex(96, crypto.sha384())
        checkHex(128, crypto.unique.sha512())
        assertEquals(-4349587662828557779L, service.randomService.nextLong())
    }
}
