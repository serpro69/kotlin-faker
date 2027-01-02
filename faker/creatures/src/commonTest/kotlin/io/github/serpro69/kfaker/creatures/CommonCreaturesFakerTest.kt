package io.github.serpro69.kfaker.creatures

import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.*

class CommonCreaturesFakerTest {
    private fun seeded(tag: String = "en", seed: Long = 0L) = faker {
        fakerConfig {
            locale = tag
            randomSeed = seed
        }
    }

    /** One call to every generator function, in declaration order. */
    private fun CreaturesFaker.sample() = listOf(
        ancient.god(), ancient.primordial(), ancient.titan(), ancient.hero(),
        animal.name(),
        bird.anatomy(), bird.anatomyPastTense(), bird.geo(), bird.colors(),
        bird.emotionalAdjectives(), bird.sillyAdjectives(), bird.adjectives(),
        bird.plausibleCommonNames(), bird.implausibleCommonNames(), bird.commonFamilyName(),
        bird.orderCommonMap.accipitriformes(), bird.orderCommonMap.anseriformes(),
        bird.orderCommonMap.apterygiformes(), bird.orderCommonMap.bucerotiformes(),
        bird.orderCommonMap.caprimulgiformes(), bird.orderCommonMap.cariamiformes(),
        bird.orderCommonMap.casuariiformes(), bird.orderCommonMap.cathartiformes(),
        bird.orderCommonMap.charadriiformes(), bird.orderCommonMap.ciconiiformes(),
        bird.orderCommonMap.coliiformes(), bird.orderCommonMap.columbiformes(),
        bird.orderCommonMap.coraciiformes(), bird.orderCommonMap.cuculiformes(),
        bird.orderCommonMap.eurypygiformes(), bird.orderCommonMap.falconiformes(),
        bird.orderCommonMap.galbuliformes(), bird.orderCommonMap.galliformes(),
        bird.orderCommonMap.gaviiformes(), bird.orderCommonMap.gruiformes(),
        bird.orderCommonMap.mesitornithiformes(), bird.orderCommonMap.musophagiformes(),
        bird.orderCommonMap.opisthocomiformes(), bird.orderCommonMap.otidiformes(),
        bird.orderCommonMap.passeriformes(), bird.orderCommonMap.pelecaniformes(),
        bird.orderCommonMap.phaethontiformes(), bird.orderCommonMap.phoenicopteriformes(),
        bird.orderCommonMap.piciformes(), bird.orderCommonMap.podicipediformes(),
        bird.orderCommonMap.procellariiformes(), bird.orderCommonMap.psittaciformes(),
        bird.orderCommonMap.pterocliformes(), bird.orderCommonMap.rheiformes(),
        bird.orderCommonMap.sphenisciformes(), bird.orderCommonMap.strigiformes(),
        bird.orderCommonMap.struthioniformes(), bird.orderCommonMap.suliformes(),
        bird.orderCommonMap.tinamiformes(), bird.orderCommonMap.trogoniformes(),
        cat.name(), cat.breed(), cat.registry(),
        dog.name(), dog.breed(), dog.sound(), dog.memePhrase(), dog.age(), dog.coatLength(),
        dog.size(),
        horse.name(), horse.breed(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "Hera", "Aion", "Crius", "Amphitryon", "raccoon", "head", "bellied", "Iranian",
                "chestnut", "morbid", "noxious", "smooth", "giant chin Ground-Hornbills",
                "Kentucky needy Albatrosses", "Kagu", "Griffon", "Shelduck", "Kiwi", "Hornbill",
                "Sunbeam", "Seriema", "Cassowary", "Condor", "Snipe", "Stork", "Mousebird",
                "Solitaire", "Motmot", "Roadrunner", "Sunbittern", "Falconet", "Nunbird",
                "Guineafowl", "Loon", "Weka", "Mesite", "Turaco", "Hoatzin", "Bustard",
                "Bernieria", "Pelican", "Tropicbird", "Flamingo", "Sapsucker", "Grebe", "Fulmar",
                "Parakeet", "Sandgrouse", "Rhea", "Penguin", "Morepork", "Ostrich", "Shag",
                "Tinamou", "Trogon", "Charlie", "Ojos Azules", "Cat Aficionado Association",
                "Lucky", "Kerry Blue Terrier", "owooooo", "blep", "puppy", "wire", "small",
                "Champ", "Žemaitukas",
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
                horse, dog, cat, bird.orderCommonMap, bird, animal, ancient,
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
                ancient.god(), animal.name(), bird.plausibleCommonNames(),
                bird.orderCommonMap.piciformes(), cat.registry(), dog.breed(), horse.breed(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                ancient.unique.god(), animal.unique.name(), bird.unique.plausibleCommonNames(),
                bird.orderCommonMap.unique.piciformes(), cat.unique.registry(),
                dog.unique.breed(), horse.unique.breed(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun birdNamesExpandTheirOwnFileAndCoreNames() {
        // #{Bird.geo} names a file of the creature category. #{Name.last_name} comes from core.
        val bird = seeded().bird
        val names = List(100) { bird.plausibleCommonNames() } + List(100) { bird.implausibleCommonNames() }
        names.forEach { assertFalse('#' in it || '{' in it, it) }
        assertTrue(names.any { Regex("^[A-Z][\\w' -]+'s .+$").matches(it) })
        assertEquals(seeded().bird.implausibleCommonNames(), seeded().bird.unique.implausibleCommonNames())
    }

    @Test
    fun uniqueValuesRunOutForEachKey() {
        val faker = seeded()
        val sounds = setOf("woof", "woof woof", "bow wow")
        assertEquals(6, List(6) { faker.dog.unique.sound() }.also { assertTrue(it.containsAll(sounds)) }.toSet().size)
        assertFailsWith<RetryLimitException> { faker.dog.unique.sound() }
        assertTrue(faker.dog.sound().isNotBlank())
        assertEquals(4, List(4) { faker.dog.unique.age() }.toSet().size)
    }

    @Test
    fun unicodeValuesAreUnchanged() {
        assertEquals("Altèr Real", seeded(seed = 885L).horse.breed())
        val registries = seeded().cat.unique.let { cat -> List(11) { cat.registry() } }
        assertContains(registries, "Fédération Internationale Féline")
    }

    @Test
    fun siblingFilesFallBackSeparately() {
        // Japanese translates cat breeds and dog names, but has no horse or bird file.
        val japanese = Regex("[\\u3040-\\u30ff\\u4e00-\\u9fff]")
        assertTrue(japanese.containsMatchIn(seeded("ja").cat.breed()))
        assertTrue(japanese.containsMatchIn(seeded("ja-JP").dog.name()))
        assertEquals(seeded().cat.name(), seeded("ja").cat.name())
        assertEquals(seeded().horse.name(), seeded("ja").horse.name())
        assertEquals(seeded().bird.colors(), seeded("ja").bird.colors())
        assertEquals(seeded("fr").animal.name(), seeded("fr_CA").animal.name())
        assertNotEquals(seeded().animal.name(), seeded("fr-CA").animal.name())
        assertFailsWith<IllegalArgumentException> { seeded("zz").cat.name() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(CreaturesFaker(), faker {})) {
            assertTrue(faker.dog.breed().isNotBlank())
        }
    }
}
