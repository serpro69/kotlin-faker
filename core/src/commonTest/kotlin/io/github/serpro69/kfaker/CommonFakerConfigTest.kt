package io.github.serpro69.kfaker

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class CommonFakerConfigTest {
    @Test
    fun builderDefaultsAndChangesAreSnapshottedAtBuildTime() {
        val builder = FakerConfig.builder()
        val defaults = builder.build()
        val source = Random(42)
        val configured = builder.withLocale("nb-NO")
            .withUniqueGeneratorRetryLimit(7)
            .withRandom(source)
            .build()

        assertEquals("en", defaults.locale)
        assertEquals(100, defaults.uniqueGeneratorRetryLimit)
        assertSame(Random.Default, defaults.random)
        assertEquals("nb-NO", configured.locale)
        assertEquals(7, configured.uniqueGeneratorRetryLimit)
        assertSame(source, configured.random)
        assertSame(source, configured.newRandom())
    }

    @Test
    fun dslAndFluentBuilderKeepSeededOwnersIndependent() {
        val unused = object : Random() {
            override fun nextBits(bitCount: Int): Int = error("Injected source used despite seed")
        }
        val block: ConfigBuilder = {
            locale = "fr_CA"
            uniqueGeneratorRetryLimit = 9
            random = unused
            randomSeed = 0
        }
        val config = fakerConfig(block)
        assertEquals("fr_CA", config.locale)
        assertEquals(9, config.uniqueGeneratorRetryLimit)
        val fluent = FakerConfig.builder().withRandomSeed(0).withRandom(unused).build()
        for (settings in listOf(config, fluent)) {
            val owner = settings.newRandom()
            assertEquals(-2152535657050944081L, settings.random.nextLong())
            assertEquals(-2152535657050944081L, owner.nextLong())
            assertEquals(7960286522194355700L, settings.random.nextLong())
            assertEquals(-2152535657050944081L, settings.newRandom().nextLong())
            assertEquals(7960286522194355700L, owner.nextLong())
        }
    }
}
