package io.github.serpro69.kfaker.games

import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.*

class CommonGamesFakerTest {
    private fun seeded(tag: String = "en", seed: Long = 0L) = faker {
        fakerConfig {
            locale = tag
            randomSeed = seed
        }
    }

    /** One call to every generator function, in declaration order. Includes internal and deprecated ones. */
    @Suppress("DEPRECATION_ERROR")
    private fun GamesFaker.sample() = listOf(
        clashOfClans.troops(), clashOfClans.ranks(), clashOfClans.defensiveBuildings(),
        coin.flip(),
        control.character(), control.location(), control.objectOfPower(), control.alteredItem(),
        control.alteredWorldEvent(), control.hiss(), control.theBoard(), control.quote(),
        dnd.alignments(), dnd.backgrounds(), dnd.cities(), dnd.klasses(), dnd.languages(),
        dnd.meleeWeapons(), dnd.monsters(), dnd.races(), dnd.rangedWeapons(),
        dnd.name.firstName(), dnd.name.lastName(), dnd.name.title(),
        dota.building(), dota.hero(), dota.abaddon(), dota.alchemist(), dota.axe(),
        dota.beastmaster(), dota.brewmaster(), dota.bristleback(), dota.centaur(),
        dota.chaosKnight(), dota.clockwerk(), dota.doom(), dota.dragonKnight(),
        dota.earthSpirit(), dota.earthshaker(), dota.elderTitan(), dota.huskar(), dota.io(),
        dota.kunkka(), dota.legionCommander(), dota.lifestealer(), dota.lycan(), dota.magnus(),
        dota.meepo(), dota.nightStalker(), dota.omniknight(), dota.phoenix(), dota.pudge(),
        dota.sandKing(), dota.slardar(), dota.spiritBreaker(), dota.sven(), dota.tidehunter(),
        dota.timbersaw(), dota.tiny(), dota.treantProtector(), dota.tusk(), dota.underlord(),
        dota.undying(), dota.wraithKing(), dota.item(), dota.team(), dota.player(),
        elderScrolls.race(), elderScrolls.creature(), elderScrolls.region(),
        elderScrolls.dragon(), elderScrolls.city(), elderScrolls.firstName(),
        elderScrolls.lastName(), elderScrolls.weapon(), elderScrolls.jewelry(),
        fallout.characters(), fallout.factions(), fallout.locations(), fallout.quotes(),
        finalFantasyXIV.characters(), finalFantasyXIV.jobs(), finalFantasyXIV.races(),
        finalFantasyXIV.dataCenters(), finalFantasyXIV.zones(),
        game.title(),
        halfLife.character(), halfLife.enemy(), halfLife.location(),
        heroes.names(), heroes.specialties(), heroes.klasses(), heroes.artifacts(),
        heroesOfTheStorm.battlegrounds(), heroesOfTheStorm.classNames(),
        heroesOfTheStorm.heroes(), heroesOfTheStorm.quotes(),
        leagueOfLegends.champion(), leagueOfLegends.location(), leagueOfLegends.quote(),
        leagueOfLegends.summonerSpell(), leagueOfLegends.masteries(), leagueOfLegends.rank(),
        minecraft.achievement(), minecraft.biome(), minecraft.blocks(), minecraft.enchantment(),
        minecraft.gameMode(), minecraft.items(), minecraft.mobs(), minecraft.statusEffect(),
        myst.games(), myst.creatures(), myst.characters(), myst.ages(), myst.quotes(),
        overwatch.heroes(), overwatch.locations(), overwatch.quotes(),
        pokemon.names(), pokemon.locations(), pokemon.moves(),
        sonicTheHedgehog.zone(), sonicTheHedgehog.character(), sonicTheHedgehog.game(),
        streetFighter.characters(), streetFighter.stages(), streetFighter.quotes(),
        streetFighter.moves(),
        superhero.prefix(), superhero.suffix(), superhero.descriptor(), superhero.power(),
        superhero.name(),
        superMario.characters(), superMario.games(), superMario.locations(),
        superSmashBros.fighter(), superSmashBros.stage(),
        tarkov.locations(), tarkov.traders(), tarkov.weapons(), tarkov.items(),
        tarkov.factions(), tarkov.bosses(),
        tarkov.quests.prapor(), tarkov.quests.therapist(), tarkov.quests.skier(),
        tarkov.quests.peacekeeper(), tarkov.quests.mechanic(), tarkov.quests.ragman(),
        tarkov.quests.jaeger(), tarkov.quests.fence(),
        touhou.games(), touhou.characters(), touhou.spellCards(), touhou.locations(),
        touhou.songs(),
        warhammerFantasy.heroes(), warhammerFantasy.quotes(), warhammerFantasy.locations(),
        warhammerFantasy.factions(), warhammerFantasy.creatures(),
        witcher.characters(), witcher.witchers(), witcher.schools(), witcher.locations(),
        witcher.quotes(), witcher.monsters(), witcher.signs(), witcher.potions(),
        witcher.books(),
        worldOfWarcraft.hero(), worldOfWarcraft.quotes(), worldOfWarcraft.classNames(),
        worldOfWarcraft.races(),
        zelda.games(), zelda.characters(), zelda.locations(), zelda.items(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "Cannon Cart", "Titan III", "Eagle Artillery", "Heads", "Yoshimi Tokui",
                "Slidescape-36", "Benicoff TV", "Human Hand Chair", "Willow, Alaska",
                "The word that describes this is redacted.",
                "< You are prepared/unprepared for what comes next >", "No interruptions!!",
                "Chaotic Evil", "Anthropologist", "Telos", "Wizard", "Dwarvish", "Greatclub",
                "Young Silver Dragon", "Hobgoblin", "Sling", "Eldric", "Starweaver", "the Radiant",
                "Fountain", "Legion Commander", "You have called death upon yourself.",
                "Better living through alchemy!", "What happened? Axe happened!",
                "I'm a natural disaster.", "Here's beer in your eye.",
                "I'm more than a pretty face.", "Long shall my name be remembered.",
                "Chaos is Fun…damental.", "What time is it? It's killing time.",
                "I am the midnight of your soul.",
                "Never make a deal with a dragon, unless you're prepared to keep your end of it.",
                "Body is flesh, but spirit immortal.",
                "There may be many earths, but there's only one Earthshaker.",
                "Strong as a world new-formed.",
                "You gave all you could give but it was not enough.",
                "Really?! If you play DotA, you know IO can't talk. ¬¬'",
                "There is no bad weather, only thin armor.", "I've come to put an end to hope.",
                "It pains me to purchase what ought to be stolen. [Buying an item]",
                "Who fears the wolf should fear the forest.",
                "My horn is sharp, my pike is sharper still.", "Got dirt between my toes.",
                "Devil by day, demon by night.", "Knowledge is peace.",
                "Really?! If you play DotA, you know Phoenix can't talk. ¬¬'",
                "Sweetbreads ain't sweet and they ain't bread…and they need a butcher, not a baker.",
                "Where some see an oasis, I see only mud.", "Guardian of the deeps.",
                "The peace is broken!", "One man…in a world of foes…", "Time to make waves.",
                "I cut things. It's what I do. What else would I do?",
                "Sticks and stones will break their bones!",
                "I would like nothing more than to plant myself in the sunshine, next to a cool stream.",
                "They call me the Terror from the Barrier. They call me the Snowball from Cobalt. But you may call me Tusk!",
                "I rule the Abyssal Horde.", "I need… gummy vitamins.",
                "King am I of all the wraiths.", "Circlet", "VGJ Thunder", "Trixi", "Orc",
                "Spriggan Earth Mother", "Summerset Isles", "Paarthunax", "Windhelm", "J'darr",
                "The Man", "Lunar Steel Sword", "Neloth's Ring of Tracking", "Christine Royce",
                "New California Republic", "Diamond City",
                "Strange rumors from across the river indicate that a secret underground robot army has been destroyed before anyone had a chance to use it.",
                "Hewerald", "Carpenter", "Lalafell", "Aether", "Ul'dah - Steps of Nald",
                "The Witcher 3: Wild Hunt", "Judith Mossman", "Hopper Mine",
                "Sector D Administration", "Sir Mullich", "Liches", "Warlock",
                "Buckler of the Gnoll King", "Alterac Pass", "Ranged Assassin", "Kel'Thuzad",
                "Ugh, I've known much better healers.", "Darius", "Bandle City",
                "Come on, live a little... while you can!", "Smite", "Double Edged Sword",
                "Bronze I", "Total Beelocation", "Crimson Forest", "Brown Wool", "Fire Protection",
                "Creative", "Bowl", "Slime", "Haste", "Myst IV: Revelation", "Zeftyr", "Achenar",
                "Jalak Dador", "Remember the tower rotation.", "Doomfist", "Ecopoint: Antarctica",
                "Saving record of exceptional combat", "Wigglytuff", "Cyllage City", "Sonic Boom",
                "Gigalopolis Zone", "Zeena", "Sega 3D Classics Collection", "Falke",
                "Crumbling Laboratory", "These two fists are everything to me!", "Hailstorm",
                "Illustrious", "Claw", "Amazo", "Melting", "Captain Crystal Strange", "Koopalings",
                "Super Smash Bros.", "Fossil Falls", "Shulk", "Delfino Plaza", "Shoreline",
                "Jaeger", "USP .45", "Metal spare parts", "Scav", "Tagilla", "Easy Job - Part 1",
                "Colleagues - Part 2", "Flint", "Samples", "Psycho Sniper", "Scavenger",
                "The Tarkov Shooter - Part 1", "Compensation for Damage - Wager",
                "Phantasmagoria of Flower View", "Renko Usami", "Flood \"Ooze Fooding\"",
                "TORIFUNE", "Entrust this World to Idols ~ Idolatrize World",
                "Bohemond Beastslayer",
                "A great tooth comet came... It grew closer by the day... Fire roared in the sky... Killed the night and drove the beast mad...",
                "Karak Azul", "Lizardmen", "Sunworm", "King Henselt", "Geralt of Rivia",
                "Manticore", "Malhoun", "Someone Worse", "Wham-a-Wham", "Yrden",
                "White Raffard's Decoction", "Sword of Destiny", "Durotan", "Victory lies ahead!",
                "Priest", "Human", "Ocarina of Time", "King Zora", "Ze Kasho Shrine",
                "Roc's Feather",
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
                zelda, worldOfWarcraft, witcher, warhammerFantasy, touhou, tarkov.quests,
                tarkov, superSmashBros, superMario, superhero, streetFighter, sonicTheHedgehog,
                pokemon, overwatch, myst, minecraft, leagueOfLegends, heroesOfTheStorm, heroes,
                halfLife, game, finalFantasyXIV, fallout, elderScrolls, dota, dnd.name, dnd,
                control, coin, clashOfClans,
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
                clashOfClans.troops(), coin.flip(), control.character(), dnd.alignments(),
                dnd.name.firstName(), dota.building(), elderScrolls.race(),
                fallout.characters(), finalFantasyXIV.characters(), game.title(),
                halfLife.character(), heroes.names(), heroesOfTheStorm.battlegrounds(),
                leagueOfLegends.champion(), minecraft.achievement(), myst.games(),
                overwatch.heroes(), pokemon.names(), sonicTheHedgehog.zone(),
                streetFighter.characters(), superhero.prefix(), superMario.characters(),
                superSmashBros.fighter(), tarkov.locations(), tarkov.quests.prapor(),
                touhou.games(), warhammerFantasy.heroes(), witcher.characters(),
                worldOfWarcraft.hero(), zelda.games(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                clashOfClans.unique.troops(), coin.unique.flip(), control.unique.character(),
                dnd.unique.alignments(), dnd.name.unique.firstName(), dota.unique.building(),
                elderScrolls.unique.race(), fallout.unique.characters(),
                finalFantasyXIV.unique.characters(), game.unique.title(),
                halfLife.unique.character(), heroes.unique.names(),
                heroesOfTheStorm.unique.battlegrounds(), leagueOfLegends.unique.champion(),
                minecraft.unique.achievement(), myst.unique.games(), overwatch.unique.heroes(),
                pokemon.unique.names(), sonicTheHedgehog.unique.zone(),
                streetFighter.unique.characters(), superhero.unique.prefix(),
                superMario.unique.characters(), superSmashBros.unique.fighter(),
                tarkov.unique.locations(), tarkov.quests.unique.prapor(), touhou.unique.games(),
                warhammerFantasy.unique.heroes(), witcher.unique.characters(),
                worldOfWarcraft.unique.hero(), zelda.unique.games(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun lookupsUseFilesAndKeysWithMismatchedNames() {
        // clash_of_clan.yml defines clash_of_clans. Two other files spell their key "heros".
        val faker = seeded()
        assertEquals(23, List(23) { faker.clashOfClans.unique.ranks() }.toSet().size)
        assertFailsWith<RetryLimitException> { faker.clashOfClans.unique.ranks() }
        assertTrue(faker.clashOfClans.ranks().isNotBlank())
        assertTrue(faker.warhammerFantasy.heroes().isNotBlank())
        assertTrue(faker.worldOfWarcraft.hero().isNotBlank())
    }

    @Test
    fun superheroNamesExpandEveryPart() {
        val superhero = seeded().superhero
        repeat(50) { superhero.name().let { assertFalse('#' in it || '{' in it, it) } }
    }

    @Test
    fun uniqueValuesRunOutForEachProvider() {
        val faker = seeded()
        assertEquals(setOf("Heads", "Tails"), List(2) { faker.coin.unique.flip() }.toSet())
        assertFailsWith<RetryLimitException> { faker.coin.unique.flip() }
        assertEquals(6, List(6) { faker.tarkov.unique.factions() }.toSet().size)
        assertFailsWith<RetryLimitException> { faker.tarkov.unique.factions() }
        assertTrue(faker.tarkov.quests.unique.fence().isNotBlank())
        assertEquals(9, List(9) { faker.dnd.unique.alignments() }.toSet().size)
        assertTrue(faker.dnd.name.unique.title().isNotBlank())
    }

    @Test
    fun unicodeValuesAreUnchanged() {
        assertEquals("Pokémon Red", seeded(seed = 424L).game.title())
        assertEquals("Evil Sign \"Yǎng Xiǎoguǐ\"", seeded(seed = 257L).touhou.spellCards())
    }

    @Test
    fun siblingFilesFallBackSeparately() {
        // Japanese replaces these games. Minecraft and Witcher have no Japanese file.
        val japanese = Regex("[\\u3040-\\u30ff\\u4e00-\\u9fff]")
        for (name in with(seeded("ja")) { listOf(zelda.games(), superMario.characters(), pokemon.names()) }) {
            assertTrue(japanese.containsMatchIn(name), name)
        }
        assertEquals(seeded().minecraft.biome(), seeded("ja").minecraft.biome())
        assertEquals(seeded().witcher.signs(), seeded("ja").witcher.signs())
        assertEquals(seeded("de").pokemon.names(), seeded("de_AT").pokemon.names())
        // Some names are the same in both languages.
        fun names(tag: String) = seeded(tag).pokemon.let { pokemon -> List(20) { pokemon.names() } }
        assertNotEquals(names("en"), names("de-AT"))
        val polish = seeded("pl").coin.unique
        assertEquals(setOf("Orzeł", "Reszka"), List(2) { polish.flip() }.toSet())
        assertFailsWith<IllegalArgumentException> { seeded("zz").game.title() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(GamesFaker(), faker {})) {
            assertTrue(faker.game.title().isNotBlank())
        }
    }
}
