package io.github.serpro69.kfaker.lorem

import kotlin.test.*

class CommonLoremFakerTest {
    private fun seeded(tag: String = "en", retries: Int = 100) = faker {
        fakerConfig {
            locale = tag
            randomSeed = 0L
            uniqueGeneratorRetryLimit = retries
        }
    }

    /**
     * One call to every generator function, in declaration order. multibyte() is deprecated as an
     * error because it returns one byte of an emoji as a number.
     */
    @Suppress("DEPRECATION_ERROR")
    private fun LoremFaker.sample() = listOf(
        adjective.positive(), adjective.negative(),
        emotion.adjective(), emotion.noun(),
        hipster.words(),
        lorem.words(), lorem.supplemental(), lorem.multibyte(), lorem.punctuation(),
        markdown.headers(), markdown.emphasis(),
        natoPhoneticAlphabet.codeWord(),
        slackEmoji.people(), slackEmoji.nature(), slackEmoji.foodAndDrink(),
        slackEmoji.celebration(), slackEmoji.activity(), slackEmoji.travelAndPlaces(),
        slackEmoji.objectsAndSymbols(), slackEmoji.custom(), slackEmoji.emoji(),
        quote.famousLastWords(), quote.matz(), quote.mostInterestingManInTheWorld(), quote.robin(),
        quote.singularSiegler(), quote.yoda(), quote.fortuneCookie(),
        verbs.base(), verbs.past(), verbs.pastParticiple(), verbs.simplePresent(), verbs.ingForm(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "energetic", "itchy", "overjoyed", "shame", "meggings", "tenetur", "animus", "164",
                " ", "##", "*", "Romeo", ":scream:", ":dragon_face:", ":chocolate_bar:",
                ":heartpulse:", ":snowman:", ":post_office:", ":clock5:", ":suspect:",
                ":fuelpump:", "Do you want me to come with you?",
                "It is not the responsibility of the language to force good looking code, but the language should make good looking code possible.",
                "He is left-handed. And right-handed", "Holy Cinemascope", "No one tells me shit",
                "To answer power with power, the Jedi way this is",
                "Two wrongs do not make a right.", "originate", "behaved", "congratulated",
                "fishes", "thrusting",
            ),
            seeded().sample(),
        )
    }

    @Test
    fun providersAreCreatedOnceWithoutDrawing() {
        val warmed = seeded()
        // Initialize in a different order from the first use in sample().
        fun providers() = with(warmed) {
            listOf(
                verbs, quote, slackEmoji, natoPhoneticAlphabet, markdown, lorem, hipster, emotion,
                adjective,
            )
        }
        val created = providers()
        created.zip(providers()).forEach { (first, second) -> assertSame(first, second) }
        assertEquals(seeded().sample(), warmed.sample())
    }

    @Test
    fun everyUniqueViewUsesItsProviderDictionaryAndStream() {
        val ordinary = with(seeded()) {
            listOf(
                adjective.positive(), emotion.noun(), hipster.words(), lorem.words(),
                markdown.emphasis(), natoPhoneticAlphabet.codeWord(), slackEmoji.emoji(),
                quote.robin(), verbs.base(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                adjective.unique.positive(), emotion.unique.noun(), hipster.unique.words(),
                lorem.unique.words(), markdown.unique.emphasis(),
                natoPhoneticAlphabet.unique.codeWord(), slackEmoji.unique.emoji(),
                quote.unique.robin(), verbs.unique.base(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun markupAndPunctuationAreUnchanged() {
        val faker = seeded(retries = 1_000)
        assertEquals(
            setOf("#", "##", "###", "####", "#####", "######"),
            List(6) { faker.markdown.unique.headers() }.toSet(),
        )
        assertEquals(setOf("_", "~", "*", "**"), List(4) { faker.markdown.unique.emphasis() }.toSet())
        // The space is a value of its own and is not trimmed.
        assertEquals(setOf(" ", ".", "?"), List(3) { faker.lorem.unique.punctuation() }.toSet())
        assertContains(List(32) { faker.quote.unique.singularSiegler() }, "I want my 5$ back")
    }

    @Test
    fun emojiExpandsOneOfItsSiblingLists() {
        val emoji = seeded().slackEmoji
        repeat(100) {
            val value = emoji.emoji()
            assertTrue(Regex("^:[^:#\\s]+:$").matches(value), value)
        }
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        val punctuation = seeded("ja", retries = 1_000).lorem.unique.let { lorem -> List(3) { lorem.punctuation() } }
        assertEquals(setOf("", "。", "？"), punctuation.toSet())
        assertEquals(seeded().verbs.ingForm(), seeded("ja").verbs.ingForm())
        // Korean translates the words, but not the supplemental list.
        assertTrue(Regex("[\\uac00-\\ud7a3]").containsMatchIn(seeded("ko").lorem.words()))
        assertEquals(seeded().lorem.supplemental(), seeded("ko").lorem.supplemental())
        assertFailsWith<IllegalArgumentException> { seeded("zz").lorem.words() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(LoremFaker(), faker {})) {
            assertTrue(faker.lorem.words().isNotBlank())
        }
    }
}
