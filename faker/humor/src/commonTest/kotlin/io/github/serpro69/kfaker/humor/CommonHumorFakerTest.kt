package io.github.serpro69.kfaker.humor

import kotlin.test.*

class CommonHumorFakerTest {
    private fun seeded(tag: String = "en", retries: Int = 100) = faker {
        fakerConfig {
            locale = tag
            randomSeed = 0L
            uniqueGeneratorRetryLimit = retries
        }
    }

    /** One call to every generator function, in declaration order. */
    private fun HumorFaker.sample() = listOf(
        chiquito.expressions(), chiquito.terms(), chiquito.sentences(), chiquito.jokes(),
        chuckNorris.fact(),
        funnyName.name(),
        jackHandey.quote(),
        mitchHedberg.quote(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "¿Te dah cuen?", "Condemor", "Uno que nació después de los dolores",
                "- Papár papár llévame al circo!\n - Noorl! El que quiera verte que venga a la casa",
                "Chuck Norris programs do not accept input.", "Ophelia Payne",
                "The difference between a man and a boy is, a boy wants to grow up to be a fireman, but a man wants to grow up to be a giant monster fireman.",
                "Is a hippopotamus a hippopotamus, or just a really cool Opotamus?",
            ),
            seeded().sample(),
        )
    }

    @Test
    fun providersAreCreatedOnceWithoutDrawing() {
        val warmed = seeded()
        // Initialize in a different order from the first use in sample().
        fun providers() = with(warmed) {
            listOf(mitchHedberg, jackHandey, funnyName, chuckNorris, chiquito)
        }
        val created = providers()
        created.zip(providers()).forEach { (first, second) -> assertSame(first, second) }
        assertEquals(seeded().sample(), warmed.sample())
    }

    @Test
    fun everyUniqueViewUsesItsProviderDictionaryAndStream() {
        val ordinary = with(seeded()) {
            listOf(
                chiquito.terms(), chuckNorris.fact(), funnyName.name(), jackHandey.quote(),
                mitchHedberg.quote(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                chiquito.unique.terms(), chuckNorris.unique.fact(), funnyName.unique.name(),
                jackHandey.unique.quote(), mitchHedberg.unique.quote(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun literalHashesAndSymbolsAreUnchanged() {
        // Drawing every entry takes many retries.
        val faker = seeded(retries = 10_000)
        val facts = List(77) { faker.chuckNorris.unique.fact() }
        assertEquals(
            listOf("All browsers support the hex definitions #chuck and #norris for the colors black and blue."),
            facts.filter { '#' in it },
        )
        assertEquals(1, facts.count { 'π' in it })

        // Question marks and dollar signs are text here, not placeholders or templates.
        val thrifty = List(50) { faker.jackHandey.unique.quote() }.single { '$' in it }
        assertTrue(
            thrifty.endsWith(
                "\"Hey, when are you going to pay me that \$100 you owe me?\" or " +
                    "\"Do you have that \$50 you borrowed?\" Man, quit being so cheap!"
            ),
            thrifty,
        )
    }

    @Test
    fun spanishPunctuationAndLineBreaksAreUnchanged() {
        val chiquito = seeded(retries = 1_000).chiquito.unique
        val terms = List(16) { chiquito.terms() }
        assertTrue(terms.containsAll(listOf("¡Cobarde!", "¿Cómor?", "Guarrerida española")))
        assertContains(
            List(4) { chiquito.jokes() },
            "- Cómo viene de borracho, ¡va usté muy cargado!\n - ¿Qué quiere que dé dos viajes?",
        )
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        val german = seeded("de").chuckNorris.fact()
        assertNotEquals(seeded().chuckNorris.fact(), german)
        assertEquals(german, seeded("de_AT").chuckNorris.fact())
        // German translates only the facts.
        assertEquals(seeded().funnyName.name(), seeded("de").funnyName.name())
        assertFailsWith<IllegalArgumentException> { seeded("zz").funnyName.name() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(HumorFaker(), faker {})) {
            assertTrue(faker.funnyName.name().isNotBlank())
        }
    }
}
