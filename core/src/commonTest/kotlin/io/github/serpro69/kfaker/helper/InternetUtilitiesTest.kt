package io.github.serpro69.kfaker.helper

import io.github.serpro69.kfaker.random.RandomSampling
import io.github.serpro69.kfaker.runtime.nextUuid
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InternetUtilitiesTest {
    @Test
    fun macPrefixesUseOneBoundedDrawPerMissingByte() {
        val random = RandomSampling(0)
        assertEquals("00:01:09:0a:fe:ff", random.macAddress("0:1:9:A:FE:ff:"))
        assertEquals("af:f4:4f:ec:9b:ea", random.macAddress(""))
        assertEquals("0a:ff:e1:3c:c3:a6", random.macAddress("A::FF:\u00a0"))
        assertEquals(0x657eecdd3cb13d09L, random.nextLong())
        assertEquals("00:00:00:00:00:00", RandomSampling { 0uL }.macAddress(""))
        assertEquals("ff:ff:ff:ff:ff:ff", RandomSampling { ULong.MAX_VALUE }.macAddress(""))
    }

    @Test
    fun invalidMacPrefixesFailBeforeAnyDraw() {
        val random = RandomSampling(0)
        for (prefix in listOf("ff:z", "100", "ffffffff", "1:2:3:4:5:6:7", "１")) {
            assertFailsWith<IllegalArgumentException>(prefix) { random.macAddress(prefix) }
        }
        assertEquals("afcd1d7b-39a8-40e2-b465-b9a16a9e786e", random.nextUuid())
    }

    @Test
    fun domainLabelsUseExplicitMappingsAndAsciiWordCharacters() {
        assertEquals("az09_-", prepare("AZ09_- .éİK١東京🙂", "en"))
        assertEquals("aeoeuessaeoeaa", prepare("ÄÖÜßÆØÅ", "de"))
        assertEquals("aeoeueaeoeaa", prepare("äöüẞæøå", "no"))
        assertEquals("aa", prepare("\u212B", "en"))
        assertEquals("kyyiv-shchuka", prepare("Київ-Щука", "uk"))
        assertEquals("ggyyiiyiyiyeye", prepare("ҐґИиІіЇїЄє", "uk"))
        assertEquals("yeyeiieeshch", prepare("ЁёИиЭэЩыЫьЪ", "ru"))
        assertEquals("", prepare("ЇґЄ", "ru"))
        assertEquals("", prepare("ЁыЭ", "uk"))
        assertEquals("", prepare("Київ", "en"))
    }

    @Test
    fun generatedEmailNamesFoldOnlyAsciiAndSuppliedNamesSkipGeneration() {
        assertEquals("Éva.МИР.İz", emailLocalPart(" \t\u3000") { "ÉVA. МИР İZ" })
        assertEquals("a.b", emailLocalPart("") { "A B" })
        assertEquals("Foo.BÄR", emailLocalPart("Foo. BÄR") { error("unexpected name draw") })
    }

    @Test
    fun userAgentKeysPreserveExistingCaseAliases() {
        assertEquals("chrome", "CHROME".userAgentKey())
        assertEquals("duckduckbot", "DuckDuc\u212ABot".userAgentKey())
    }
}
