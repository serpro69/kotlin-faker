package io.github.serpro69.kfaker.tech

import io.github.serpro69.kfaker.exception.DictionaryKeyNotFoundException
import io.github.serpro69.kfaker.exception.RetryLimitException
import kotlin.test.*

class CommonTechFakerTest {
    private fun seeded(tag: String = "en", seed: Long = 0L) = faker {
        fakerConfig {
            locale = tag
            randomSeed = seed
        }
    }

    // Anchored because Kotlin/JS checks only the first alternative that matches a prefix.
    private fun assertMatches(pattern: String, value: String, context: String) =
        assertTrue(Regex("^(?:$pattern)$").matches(value), "$context: $value does not match $pattern")

    /** One call to every generator function, in declaration order. */
    @Suppress("DEPRECATION")
    private fun TechFaker.sample() = listOf(
        app.name(), app.version(), app.author(),
        appliance.brand(), appliance.equipment(),
        camera.brand(), camera.model(), camera.brandWithModel(),
        computer.type(), computer.platform(),
        computer.os.linux(), computer.os.openBsd(), computer.os.templeOS(), computer.os.plan9(),
        computer.os.macOS(), computer.os.windows(),
        cryptoCoin.coin(),
        device.modelName(), device.platform(), device.manufacturer(), device.serial(),
        drone.name(), drone.weight(), drone.maxAscentSpeed(), drone.maxDescentSpeed(),
        drone.flightTime(), drone.maxAltitude(), drone.maxFlightDistance(), drone.maxSpeed(),
        drone.maxWindResistance(), drone.maxAngularVelocity(), drone.maxTiltAngle(),
        drone.operatingTemperature(), drone.batteryCapacity(), drone.batteryVoltage(),
        drone.batteryType(), drone.batteryWeight(), drone.chargingTemperature(),
        drone.maxChargingPower(), drone.iso(), drone.maxResolution(), drone.photoFormat(),
        drone.videoFormat(), drone.maxShutterSpeed(), drone.minShutterSpeed(),
        drone.shutterSpeedUnits(),
        electricalComponents.active(), electricalComponents.passive(),
        electricalComponents.electromechanical(),
        hacker.abbreviation(), hacker.adjective(), hacker.noun(), hacker.verb(), hacker.ingverb(),
        programmingLanguage.name(), programmingLanguage.creator(),
        space.planet(), space.moon(), space.galaxy(), space.nebula(), space.starCluster(),
        space.constellation(), space.star(), space.agency(), space.agencyAbv(),
        space.nasaSpaceCraft(), space.company(), space.distanceMeasurement(), space.meteorite(),
        space.launchVehicle(),
        vehicle.manufacture(), vehicle.manufacturer(), vehicle.makes(), vehicle.modelsByMake("BMW"),
        vehicle.colors(), vehicle.transmissions(), vehicle.driveTypes(), vehicle.fuelTypes(),
        vehicle.styles(), vehicle.carTypes(), vehicle.carOptions(), vehicle.standardSpecs(),
        vehicle.doors(), vehicle.engineSizes(), vehicle.licensePlate(),
        vehicle.licencePlateByState("MT"), vehicle.cylinderEngine(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Predicted by an independent Python model of the YAML files and SplitMix64.
        // The JVM module returned the same values before it moved to common sources.
        assertEquals(
            listOf(
                "Tin", "0.9.4", "Nader, Morar and Botsford", "Amana", "Air ioniser", "Kodak",
                "NX300", "Canon IXUS 140", "workstation", "Plan 9", "ArchLinux 2022.08.05",
                "OpenBSD 6", "TempleOS 5.03", "Plan 9 Fourth Edition", "Mojave (10.14)",
                "Windows Server 2016", "Bitcoin SV,       BSV,  https://i.imgur.com/DkixrAc.png",
                "Galaxy S1", "Android OS", "Apple", "SJMZOmtU0csrv4R", "SenseFly eBee SQ", "288 g",
                "1 m/s", "5 m/s", "49 min", "7537 m", "1102 m", "05 m/s", "49.1 m/s", "55°/s",
                "45°", "69°-143°F", "2061 mAh", "96.9V", "Li-Polymer", "450 g", "34°-005°F", "28W",
                "100-6400", "56MP", "PNG", "MP4", "30", "1/500", "s", "Integrated Circuit",
                "Potentiometer", "Slide Switch", "HDD", "wireless", "port", "calculate",
                "connecting", "Pike", "Friedrich L. Bauer", "Saturn", "Puck", "Andromeda",
                "Bodes Nebula", "Messier 70", "Aquarius", "Wolf 359",
                "China National Space Administration", "ROSCOSMOS", "Challenger", "JPL",
                "kiloparsecs", "Grant", "Dnepr", "Lotus", "DS", "Honda", "X1", "Blue", "Automatic",
                "RWD", "E-85/Gasoline", "XL", "Crew Cab Pickup", "Bucket Seats",
                "Dual illuminated visor vanity mirrors", "1", "4", "UZW-8278", "54-7777G",
                "Cylinder Engine",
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
                vehicle, space, programmingLanguage, hacker, electricalComponents, drone, device,
                cryptoCoin, computer.os, computer, camera, appliance, app,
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
                app.author(), appliance.equipment(), camera.model(), computer.type(),
                computer.os.linux(), cryptoCoin.coin(), device.serial(), drone.weight(),
                electricalComponents.active(), hacker.noun(), programmingLanguage.name(),
                space.star(), vehicle.licencePlateByState("MT"),
            )
        }
        val unique = with(seeded()) {
            listOf(
                app.unique.author(), appliance.unique.equipment(), camera.unique.model(),
                computer.unique.type(), computer.os.unique.linux(), cryptoCoin.unique.coin(),
                device.unique.serial(), drone.unique.weight(), electricalComponents.unique.active(),
                hacker.unique.noun(), programmingLanguage.unique.name(), space.unique.star(),
                vehicle.unique.licencePlateByState("MT"),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun everyStatePlateExpandsItsPlaceholders() {
        val states = ("AL AK AZ AR CA CO CT DE FL GA HI ID IL IN IA KS KY LA ME MD MA MI MN MS MO MT NE NV " +
            "NH NJ NM NY NC ND OH OK OR PA RI SC SD TN TX UT VT VA WA WV WI WY").split(' ')
        assertEquals(50, states.size)
        val vehicle = seeded().vehicle
        for (state in states) repeat(10) {
            assertMatches("[A-Z0-9 ·-]+", vehicle.licencePlateByState(state), state)
        }
        assertFailsWith<DictionaryKeyNotFoundException> { vehicle.licencePlateByState("ZZ") }
    }

    @Test
    fun statePatternsGenerateAfterDigitsAndLetters() {
        val plates = mapOf(
            "CT" to "[A-Z]{2}·[0-9]{5}",
            "DE" to "[0-9]{6}",
            // Montana's "#{4}?" becomes a repeated digit and a letter.
            "MT" to "([1-4][0-9]|5[0-6])(-([0-9])\\3{3}[A-Z]|[A-Z]{2}[0-9]{2})|[0-9]-[0-9]{5}[A-Z]|[0-9][A-Z]{3}[0-9]{2}",
            "NC" to "[A-Z][A-M][A-Z]-[0-9]{4}",
            "NE" to "[A-Z]{3} [0-9]{3}|([0-9]|[1-8][0-9]|9[0-3])-([A-Z][0-9]{3,4}|[A-Z]{2}[0-9]{2,3})",
            "SD" to "([0-9][A-Z][0-9]|[1-5][0-9][A-Z]|6[0-7][A-Z]) [0-9]{3}",
        )
        val vehicle = seeded().vehicle
        for ((state, plate) in plates) repeat(40) {
            assertMatches(plate, vehicle.licencePlateByState(state), state)
        }
        repeat(10) { assertMatches("[A-Z]{3}-[0-9]{4}", vehicle.licensePlate(), "any state") }
    }

    @Test
    fun regionalPlatesReplaceTheEnglishPatterns() {
        repeat(10) {
            assertMatches("S[A-Z]{2}[0-9]{4}", seeded("en-SG", it.toLong()).vehicle.licensePlate(), "en-SG")
            assertMatches("S[0-9]{3}[A-Z]{3}", seeded("en_AU", it.toLong()).vehicle.licencePlateByState("SA"), "en-AU")
            assertMatches("AB[0-9]{4}[A-PS-Z]{1,2}", seeded("es", it.toLong()).vehicle.licencePlateByState("AB"), "es")
            val brazilian = seeded("pt-BR", it.toLong()).vehicle.licencePlateByState("AC")
            assertMatches("(MZ[N-Z]|NA[A-G]|NX[R-T]|OVG|OXP|QL[U-Z])-[0-9]{4}", brazilian, "pt-BR")
        }
        // Overlays merge by state, so English entries remain available.
        assertMatches("[A-Z]{2}·[0-9]{5}", seeded("en-AU").vehicle.licencePlateByState("CT"), "en-AU")
    }

    @Test
    fun numericTemplatesKeepTheirUnits() {
        val faker = seeded()
        repeat(20) {
            assertMatches("0\\.[0-9]\\.[0-9]|0\\.[0-9]{2}|[0-9]\\.[0-9]{1,2}|[0-9]\\.[0-9]\\.[0-9]", faker.app.version(), "version")
            assertMatches("[0-9]{2}°-[0-9]{3}°F", faker.drone.operatingTemperature(), "temperature")
            assertMatches("[23][0-9]{3} mAh", faker.drone.batteryCapacity(), "capacity")
            assertMatches("[0-9]{2}\\.[0-9] m/s", faker.drone.maxWindResistance(), "wind")
        }
    }

    @Test
    fun literalHashesAreNotReplacedWithDigits() {
        // Only providers that call numerify() replace hashes.
        assertEquals("F#", seeded(seed = 492L).programmingLanguage.name())
        assertEquals("tL&^J@24CVF=zP46Lxixk`_a#=o6c5", seeded(seed = 81L).device.serial())
    }

    @Test
    fun argumentsSelectModelsOfOneMake() {
        val vehicle = seeded().vehicle
        val audi = List(5) { vehicle.unique.modelsByMake("Audi") }.toSet()
        assertEquals(5, audi.size)
        assertFailsWith<RetryLimitException> { vehicle.unique.modelsByMake("Audi") }
        assertContains(audi, vehicle.modelsByMake("Audi"))
        // Makes are matched exactly.
        assertFailsWith<DictionaryKeyNotFoundException> { vehicle.modelsByMake("audi") }
        // An empty make draws one from the sorted list.
        assertTrue(vehicle.modelsByMake("").isNotBlank())
    }

    @Test
    fun uniquePlatesKeepAHistoryForEachState() {
        // Alaska and Hawaii share their only template.
        val plates = seeded().vehicle.unique
        plates.licencePlateByState("AK")
        assertMatches("[A-Z]{3} [0-9]{3}", plates.licencePlateByState("HI"), "HI")
        assertFailsWith<RetryLimitException> { plates.licencePlateByState("AK") }
    }

    @Test
    fun partialLocalesFallBackToBaseLanguageThenEnglish() {
        assertEquals(seeded("de").space.planet(), seeded("de-AT").space.planet())
        assertNotEquals(seeded().space.planet(), seeded("de_AT").space.planet())
        assertEquals(seeded().space.company(), seeded("de-AT").space.company())
        assertEquals(seeded().hacker.verb(), seeded("ja").hacker.verb())
        assertFailsWith<IllegalArgumentException> { seeded("zz").app.name() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(TechFaker(), faker {})) {
            assertTrue(faker.app.name().isNotBlank())
        }
    }
}
