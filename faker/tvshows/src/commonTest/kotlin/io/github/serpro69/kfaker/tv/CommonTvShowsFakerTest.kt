package io.github.serpro69.kfaker.tv

import kotlin.test.*

class CommonTvShowsFakerTest {
    private fun seeded(tag: String = "en", retries: Int = 100) = faker {
        fakerConfig {
            locale = tag
            randomSeed = 0L
            uniqueGeneratorRetryLimit = retries
        }
    }

    /** One call to every generator function, in declaration order. */
    private fun TvShowsFaker.sample() = listOf(
        aquaTeenHungerForce.character(), aquaTeenHungerForce.quote(),
        archer.characters(), archer.locations(), archer.quotes(),
        bigBangTheory.characters(), bigBangTheory.quotes(),
        bojackHorseman.characters(), bojackHorseman.quotes(), bojackHorseman.tongueTwisters(),
        breakingBad.character(), breakingBad.episode(),
        brooklynNineNine.characters(), brooklynNineNine.quotes(),
        buffy.characters(), buffy.quotes(), buffy.actors(), buffy.bigBads(), buffy.episodes(),
        community.characters(), community.quotes(),
        drWho.character(), drWho.theDoctors(), drWho.actors(), drWho.catchPhrases(), drWho.quotes(),
        drWho.villains(), drWho.species(),
        familyGuy.character(), familyGuy.location(), familyGuy.quote(),
        finalSpace.characters(), finalSpace.vehicles(), finalSpace.quotes(),
        freshPriceOfBelAir.characters(), freshPriceOfBelAir.actors(), freshPriceOfBelAir.quotes(),
        friends.characters(), friends.locations(), friends.quotes(),
        futurama.characters(), futurama.locations(), futurama.quotes(),
        futurama.hermesCatchphrases(),
        gameOfThrones.characters(), gameOfThrones.houses(), gameOfThrones.cities(),
        gameOfThrones.quotes(), gameOfThrones.dragons(),
        heyArnold.characters(), heyArnold.locations(), heyArnold.quotes(),
        howIMetYourMother.character(), howIMetYourMother.catchPhrase(),
        howIMetYourMother.highFive(), howIMetYourMother.quote(),
        michaelScott.quotes(),
        newGirl.characters(), newGirl.quotes(),
        parksAndRec.characters(), parksAndRec.cities(),
        rickAndMorty.characters(), rickAndMorty.locations(), rickAndMorty.quotes(),
        rupaul.queens(), rupaul.quotes(),
        seinfeld.character(), seinfeld.quote(), seinfeld.business(),
        siliconValley.characters(), siliconValley.companies(), siliconValley.quotes(),
        siliconValley.apps(), siliconValley.inventions(), siliconValley.mottos(),
        siliconValley.urls(), siliconValley.email(),
        simpsons.characters(), simpsons.locations(), simpsons.quotes(), simpsons.episodeTitles(),
        southPark.characters(), southPark.quotes(), southPark.episodes(),
        spongebob.characters(), spongebob.quotes(), spongebob.episodes(),
        stargate.characters(), stargate.planets(), stargate.quotes(),
        starTrek.character(), starTrek.location(), starTrek.specie(), starTrek.villain(),
        strangerThings.character(), strangerThings.quote(),
        suits.characters(), suits.quotes(),
        supernatural.character(), supernatural.creature(), supernatural.weapon(),
        theExpanse.characters(), theExpanse.locations(), theExpanse.ships(), theExpanse.quotes(),
        theITCrowd.actors(), theITCrowd.characters(), theITCrowd.emails(), theITCrowd.quotes(),
        theOffice.characters(), theOffice.quotes(),
        theThickOfIt.characters(), theThickOfIt.positions(), theThickOfIt.departments(),
        twinPeaks.characters(), twinPeaks.locations(), twinPeaks.quotes(),
        ventureBros.character(), ventureBros.organization(), ventureBros.vehicle(),
        ventureBros.quote(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Checked by the independent model in test/fixtures/kmp-feasibility/provider_reference.py.
        assertEquals(
            listOf(
                "Meatwad", "TONIGHT...you", "Len Trexler", "The Archer Apartment",
                "You want to take away my freedom? You're gonna have to pry it from my cold, dead hands.",
                "Mary Cooper", "Bazinga!", "Hank Hippopopalous",
                "I do love you, by the way. I mean as much as I'm capable of loving anyone",
                "That's sorta been thwarted unfortunately cos Courtney's purportedly falling short of shoring up fourth quadrant support",
                "Tomás Cantillo", "Más", "Adrian Pimento", "If I die, turn my tweets into a book.",
                "Willow Rosenberg",
                "Cordelia, your mouth is open, sound is coming from it. This is never good.",
                "Rachel Bilson", "Angelus", "Fool for Love", "Michelle Slater",
                "Look at me. It’s clear to you that I am awesome, but I can never admit that, because that would make me an ass.",
                "Adelaide Brooke", "Second Doctor", "David Tennant", "Bow ties are cool.",
                "Your wish is my command. But be careful what you wish for.", "Animus",
                "Trakenite", "Diane Simmons", "Quahog 5 News",
                "I am so not competitive. In fact, I am the least non-competitive. So I win.",
                "Gary Goodspeed", "Crimson Light", "Get. Your. Finger. Out. Of. My. TUMMY!",
                "Henry Furth", "Heavy D",
                "Don't tell me, 'cause if I know I can't say that I don't know when you get busted and Uncle Phil starts rounding up the usual suspects. And I am the usual suspects.",
                "Gary", "Ross' Second Apartment",
                "Sure I peed on her. And if I had to, I’d pee on any one of you!", "Pazuzu",
                "Robot Hell", "We're making beer. I'm the brewery!",
                "Sweet guinea pig of Winnipeg!", "Leo Blackbar", "Harlton", "Bayasabhad",
                "Give me honorable enemies rather than ambitious ones, and I'll sleep more easily by night.",
                "Meraxes", "Tucker Wittenburg", "Watch Repair",
                "Kitty, kitty, kitty, do you like to pet the kitty? I like to pet the kitty! Hey look! I'm petting the kitty!",
                "Stuart Bowers", "Classic Shmosby", "Multiple High Fives",
                "I realized that I’m searching, searching for what I really want in life. And you know what? I have absolutely no idea what that is.",
                "You don't know me, you've just seen my penis.", "Nick Miller",
                "I did laundry. I smell like a baby in a damn meadow.", "Mark Brendanawicz",
                "Pawnee", "Shrimply Pibbles", "Glapflap",
                "Oh yeah, If you think my Rick is Dead, then he is alive. If you think you're safe, then he's coming for you.",
                "Violet Chachki", "When the going gets tough, the tough reinvent themselves.",
                "Estelle Costanza", "She has man hands.", "Joe's Fruit Shop", "Richard Hendricks",
                "Raviga Capital Management",
                "I was gonna sleep last night, but, uh... I thought I had this solve for this computational trust issue I've been working on, but it turns out, I didn't have a solve. But it was too late. I had already drank the whole pot of coffee.",
                "Spinder", "BamBot", "Forced adoption through aggressive guerrilla marketing",
                "http://endframesystems.com", "denpok@hooli.test", "Johnny Tightlips",
                "Sprawl-Mart", "Marriage is like a coffin and each kid is another nail.",
                "The Man in the Blue Flannel Pants", "Mr. Slave",
                "All animals kill, and the animals that don't kill are stupid ones like cows and turtles and stuff",
                "The New Terrance and Phillip Movie Trailer", "Mrs. Puff",
                "I wumbo, you wumbo, he she we wumbo.", "Legends of Bikini Bottom: The Main Drain",
                "Sha're", "Asuras",
                "It's always suicide mission this, save the planet that. No one ever just stops by to say hi anymore.",
                "Tuvok", "Betazed", "Betazoid", "Admiral Dougherty", "Becky",
                "Am I dreaming, or is that you, Harrington?", "Sean Cahill",
                "I don't play the odds, I play the man.", "Raphael", "Monster", "Silver Bullets",
                "Camina Drummer", "Europa", "Lightbreaker",
                "When I first saw that thing outside, for a split second I thought I was hallucinating. But after hearing what went down in that lab, now I wish I kinda had been.",
                "Adam Buxton", "Douglas Reynholm", "roy.trenneman@reynholm.test",
                "I'm sorry for your loss. Move on.", "Toby Flenderson",
                "The people here are amazing debaters. I guess you can say they are master-baters.",
                "Glenn Cullen", "Director of Communications", "Department of Fisheries",
                "Chet Desmond", "Big Ed's Gas Farm", "It has been a pleasure speaking to you.",
                "The Alchemist", "Conjectural Technologies", "Adrian", "I'm all out of gun food!",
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
                ventureBros, twinPeaks, theThickOfIt, theOffice, theITCrowd, theExpanse,
                supernatural, suits, strangerThings, starTrek, stargate, spongebob, southPark,
                simpsons, siliconValley, seinfeld, rupaul, rickAndMorty, parksAndRec, newGirl,
                michaelScott, howIMetYourMother, heyArnold, gameOfThrones, futurama, friends,
                freshPriceOfBelAir, finalSpace, familyGuy, drWho, community, buffy,
                brooklynNineNine, breakingBad, bojackHorseman, bigBangTheory, archer,
                aquaTeenHungerForce,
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
                aquaTeenHungerForce.character(), archer.characters(), bigBangTheory.characters(),
                bojackHorseman.characters(), breakingBad.character(), brooklynNineNine.characters(),
                buffy.characters(), community.characters(), drWho.character(),
                familyGuy.character(), finalSpace.characters(), freshPriceOfBelAir.characters(),
                friends.characters(), futurama.characters(), gameOfThrones.characters(),
                heyArnold.characters(), howIMetYourMother.character(), michaelScott.quotes(),
                newGirl.characters(), parksAndRec.characters(), rickAndMorty.characters(),
                rupaul.queens(), seinfeld.character(), siliconValley.characters(),
                simpsons.characters(), southPark.characters(), spongebob.characters(),
                stargate.characters(), starTrek.character(), strangerThings.character(),
                suits.characters(), supernatural.character(), theExpanse.characters(),
                theITCrowd.actors(), theOffice.characters(), theThickOfIt.characters(),
                twinPeaks.characters(), ventureBros.character(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                aquaTeenHungerForce.unique.character(), archer.unique.characters(),
                bigBangTheory.unique.characters(), bojackHorseman.unique.characters(),
                breakingBad.unique.character(), brooklynNineNine.unique.characters(),
                buffy.unique.characters(), community.unique.characters(), drWho.unique.character(),
                familyGuy.unique.character(), finalSpace.unique.characters(),
                freshPriceOfBelAir.unique.characters(), friends.unique.characters(),
                futurama.unique.characters(), gameOfThrones.unique.characters(),
                heyArnold.unique.characters(), howIMetYourMother.unique.character(),
                michaelScott.unique.quotes(), newGirl.unique.characters(),
                parksAndRec.unique.characters(), rickAndMorty.unique.characters(),
                rupaul.unique.queens(), seinfeld.unique.character(),
                siliconValley.unique.characters(), simpsons.unique.characters(),
                southPark.unique.characters(), spongebob.unique.characters(),
                stargate.unique.characters(), starTrek.unique.character(),
                strangerThings.unique.character(), suits.unique.characters(),
                supernatural.unique.character(), theExpanse.unique.characters(),
                theITCrowd.unique.actors(), theOffice.unique.characters(),
                theThickOfIt.unique.characters(), twinPeaks.unique.characters(),
                ventureBros.unique.character(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun literalHashesAndSymbolsAreUnchanged() {
        // Drawing every entry takes many retries.
        val faker = seeded(retries = 10_000)
        val episodes = List(272) { faker.southPark.unique.episodes() }
        assertEquals(setOf("#REHASH", "#HappyHolograms"), episodes.filter { '#' in it }.toSet())
        assertContains(
            List(40) { faker.michaelScott.unique.quotes() },
            "I am downloading some NP# music.",
        )
        val titles = List(666) { faker.simpsons.unique.episodeTitles() }
        val dollars = setOf(
            "\$pringfield (or, How I Learned to Stop Worrying and Love Legalized Gambling)",
            "Luca\$",
        )
        assertEquals(dollars, titles.filter { '$' in it }.toSet())
        assertContains(
            List(13) { faker.brooklynNineNine.unique.quotes() },
            "Great, I'd like your \$8-est bottle of wine, please.",
        )
        // One tongue twister starts with a space.
        assertEquals(
            1,
            List(6) { faker.bojackHorseman.unique.tongueTwisters() }.count { it.startsWith(' ') },
        )
    }

    @Test
    fun partialLocalesFallBackToEnglish() {
        val doctors = seeded("de", retries = 1_000).drWho.unique
        assertContains(List(12) { doctors.theDoctors() }, "Fünfter Doktor")
        assertEquals(seeded("de").drWho.theDoctors(), seeded("de_AT").drWho.theDoctors())
        // German translates the Doctors, but not their villains.
        assertEquals(seeded().drWho.villains(), seeded("de").drWho.villains())
        assertEquals(seeded().simpsons.locations(), seeded("de").simpsons.locations())
        assertFailsWith<IllegalArgumentException> { seeded("zz").friends.characters() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(TvShowsFaker(), faker {})) {
            assertTrue(faker.friends.characters().isNotBlank())
        }
    }
}
