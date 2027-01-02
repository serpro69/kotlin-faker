package io.github.serpro69.kfaker.commerce

import io.github.serpro69.kfaker.Faker as CoreFaker
import io.github.serpro69.kfaker.commerce.provider.StockExchange
import io.github.serpro69.kfaker.exception.DictionaryKeyNotFoundException
import io.github.serpro69.kfaker.exception.RetryLimitException
import io.github.serpro69.kfaker.fakerConfig
import kotlin.random.Random
import kotlin.test.*

class CommonCommerceFakerTest {
    private fun seeded(tag: String = "en", seed: Long = 0L) = faker {
        fakerConfig {
            locale = tag
            randomSeed = seed
        }
    }

    private fun injected() = CommerceFaker(fakerConfig { random = Random(42) })

    /** Both families advance one source, so core can replay a draw that commerce makes internally. */
    private fun sharedSource(): Pair<CoreFaker, CommerceFaker> {
        val config = fakerConfig { random = Random(42) }
        return CoreFaker(config) to CommerceFaker(config)
    }

    // Anchored because Kotlin/JS checks only the first alternative that matches a prefix.
    private fun assertMatches(pattern: String, value: String, context: String) =
        assertTrue(Regex("^(?:$pattern)$").matches(value), "$context: $value does not match $pattern")

    /** One call to every generator function, in declaration order. */
    private fun CommerceFaker.sample() = listOf(
        bank.name(), bank.swiftBic(), bank.ibanDetails("gb"),
        barcode.ean8(), barcode.ean13(), barcode.upcA(), barcode.upcE(), barcode.compositeSymbol(),
        barcode.isbn(), barcode.ismn(), barcode.issn(),
        beer.brand(), beer.name(), beer.hop(), beer.yeast(), beer.malt(), beer.style(),
        business.creditCardNumbers(), business.creditCardTypes(),
        cannabis.strains(), cannabis.cannabinoidAbbreviations(), cannabis.cannabinoids(),
        cannabis.terpenes(), cannabis.medicalUses(), cannabis.healthBenefits(),
        cannabis.categories(), cannabis.types(), cannabis.brands(),
        code.asin(),
        coffee.country(), coffee.regions("brazil"), coffee.variety(), coffee.notes(), coffee.blendName(),
        commerce.department(), commerce.productName(), commerce.promotionCode(), commerce.brand(),
        commerce.vendor(),
        company.buzzwords(), company.bs(), company.name(), company.industry(), company.profession(),
        company.type(), company.sicCode(), company.department(),
        construction.materials(),
        // dessert() returns a function, as it did before the move.
        dessert.variety(), dessert.topping(), dessert.flavor(), dessert.dessert()(),
        finance.creditCard("visa"), finance.condominiumFiscalCode(), finance.vatNumber("GB"),
        finance.ticker(), finance.stockMarket(),
        food.allergens(), food.dish(), food.descriptions(), food.ingredients(), food.fruits(),
        food.vegetables(), food.spices(), food.measurements(), food.measurementSizes(),
        food.metricMeasurements(), food.sushi(), food.ethnicCategory(),
        house.furniture(), house.rooms(),
        industrySegments.industry(), industrySegments.superSector(), industrySegments.sector(),
        industrySegments.subSector(),
        marketing.buzzwords(),
        restaurant.name(), restaurant.type(), restaurant.description(), restaurant.review(),
        stripe.validCards("visa"), stripe.validTokens("mc"), stripe.invalidCards("cvcFail"),
        subscription.plans(), subscription.statuses(), subscription.paymentMethods(),
        subscription.subscriptionTerms(), subscription.paymentTerms(),
        tea.variety.black(), tea.variety.oolong(), tea.variety.green(), tea.variety.white(),
        tea.variety.herbal(), tea.type(),
    )

    @Test
    fun everyGeneratorDrawsFromTheOwnerStream() {
        // Predicted by an independent Python model of the YAML files and SplitMix64.
        // The JVM module returned the same values before it moved to common sources.
        assertEquals(
            listOf(
                "ABN AMRO CORPORATE FINANCE LIMITED", "BARBGB2LSOU", "BMRQ30901631775224",
                "9180190", "288154975371", "10205491554", "1691439", "61DF96KF", "978340052815",
                "979061322605", "977796676313", "Miller Draft", "HopSlam Ale", "Perle",
                "1469 - West Yorkshire Ale", "Chocolate", "Belgian And French Ale",
                "1211-1221-1234-2201", "diners_club", "Pineapple Sage", "CBDv",
                "Tetrahydrocannabivarin", "(-)-Isopulegol", "anti-emetic", "suppresses appetite",
                "seeds & clones", "sativa", "Caviar Gold", "B000IT4T9Q", "Colombia", "Cerrado",
                "Catimors", "tart, big, tamarind, dill, marzipan", "Strong Coffee", "Home",
                "Sleek Concrete Chair", "Good Discount", "Adidas", "Dollar General", "static",
                "niches", "Dibbert, Wilkinson and D'Amore", "Consumer Goods", "lawyer",
                "Sole Proprietorship", "2297", "Finance / Accounting", "Vinyl", "Frozen Yogurt",
                "Gummy Bears", "Espresso", "Neapolitan Ice Cream Cake with Marshmallows",
                "/455767593295L/", "90345152347", "GB355 6952 20 282", "CMCSA", "TWSE", "Tree Nuts",
                "Pasta and Beans",
                "Three egg whites with spinach, mushrooms, caramelized onions, tomatoes and low-fat feta cheese. With herbed quinoa, and your choice of rye or whole-grain toast.",
                "Vinegar", "Berries", "Chilli Pepper", "Dill Herb", "quart", "2", "milliliter",
                "Octopus", "Jewish - Israeli", "cupboard", "pantry", "Financials", "Technology",
                "Food & Drug Retailers", "Integrated Oil & Gas", "bleeding edge", "59 Kitchen",
                "German",
                "Yoshinoya is in business to create the structure and systems needed to allow our customers access to the majority of their away-from-home daily meal requirements on a one-stop-shop basis. All our products shall be of the highest quality and value, be healthy, nutritious and provided with outstanding personal services at the lowest possible prices consistent with a fair return on investment for our shareholders, job enhancementsecurity for our employees and a level of community involvement by everyone connected with our business. All of our products and services shall be delivered consistently and measured one satisfied customer at a time, whether by company-owned or franchised operations, in superior, clean, convenient, fun and friendly neighborhood environments. We pledge to make Yoshinoya the best place to eat and the best place to work.",
                "For dessert, we ordered the chocolate drizzled churros and they were delicious too! They even came with some fresh fruit (blueberries and strawberries).",
                "4242424242424242", "tok_mastercard", "4000000000000101", "Essential", "Active",
                "Debit card", "Quinquennal", "Annual", "Earl Grey", "Huangjin Gui", "Daejak",
                "Fujian New Craft", "Red Clover", "Black",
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
                tea.variety, tea, subscription, stripe, restaurant, marketing, industrySegments, house,
                food, finance, dessert, construction, company, commerce, coffee, code, cannabis,
                business, beer, barcode, bank,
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
                bank.name(), barcode.isbn(), beer.name(), business.creditCardNumbers(),
                cannabis.strains(), code.asin(), coffee.variety(), commerce.productName(),
                company.name(), construction.materials(), dessert.flavor(), finance.ticker(),
                food.dish(), house.rooms(), industrySegments.sector(), marketing.buzzwords(),
                restaurant.name(), stripe.validCards("visa"), subscription.plans(), tea.type(),
                tea.variety.green(),
            )
        }
        val unique = with(seeded()) {
            listOf(
                bank.unique.name(), barcode.unique.isbn(), beer.unique.name(),
                business.unique.creditCardNumbers(), cannabis.unique.strains(), code.unique.asin(),
                coffee.unique.variety(), commerce.unique.productName(), company.unique.name(),
                construction.unique.materials(), dessert.unique.flavor(), finance.unique.ticker(),
                food.unique.dish(), house.unique.rooms(), industrySegments.unique.sector(),
                marketing.unique.buzzwords(), restaurant.unique.name(),
                stripe.unique.validCards("visa"), subscription.unique.plans(), tea.unique.type(),
                tea.variety.unique.green(),
            )
        }
        assertEquals(ordinary, unique)
    }

    @Test
    fun everyCountryGeneratesItsNamedBbanPattern() {
        // BBAN lengths. Rendering the whole entry or picking another of its fields changes them.
        val lengths = "ad20 ae19 al24 at16 az24 ba16 be12 bg18 bh18 br25 ch17 cr18 cy24 cz20 de18 dk14 " +
            "do24 ee16 es20 fi14 fo14 fr23 gb18 ge18 gi19 gl14 gr23 gt24 hr17 hu24 ie18 il19 is22 it23 " +
            "kw26 kz16 lb24 li17 lt16 lu16 lv17 mc23 md20 me18 mk15 mr23 mt27 mu26 nl14 no11 pk20 pl24 " +
            "ps25 pt21 qa25 ro20 rs18 sa20 se20 si15 sk20 sm23 tl19 tn20 tr22 ua25 vg20 xk16"
        val bank = seeded().bank
        for (entry in lengths.split(' ')) {
            assertMatches("[A-Z0-9]{${entry.drop(2)}}", bank.ibanDetails(entry.take(2)), entry)
        }
        assertMatches("[A-Z]{4}[0-9]{5}[A-Z0-9]{18}", bank.ibanDetails("MT"), "upper-case code")
        assertMatches("0[0-9]{17}", bank.ibanDetails("cr"), "leading literal")
        assertMatches("[0-9]{10}[A-Z0-9]{11}[0-9]{2}", bank.ibanDetails("Fr"), "mixed-case code")
        assertFailsWith<DictionaryKeyNotFoundException> { bank.ibanDetails("zz") }
    }

    @Test
    fun anEmptyCountryDrawsOneCountryBeforeItsPattern() {
        val codes = ("ad ae al at az ba be bg bh br ch cr cy cz de dk do ee es fi fo fr gb ge gi gl gr gt " +
            "hr hu ie il is it kw kz lb li lt lu lv mc md me mk mr mt mu nl no pk pl ps pt qa ro rs sa " +
            "se si sk sm tl tn tr ua vg xk").split(' ')
        val bank = injected().bank
        val (core, replay) = sharedSource()
        repeat(20) {
            val country = codes[core.random.nextInt(codes.size)]
            assertEquals(replay.bank.ibanDetails(country), bank.ibanDetails(""), country)
        }
    }

    @Test
    fun cardDigitsAreDrawnBeforeTheirRepetitionsExpand() {
        // The template digit before a range is replaced first, so the range repeats that digit.
        val cards = mapOf(
            "visa" to "4[0-9]{11}|4[0-9]{3}-[0-9]{4}-[0-9]{4}-[0-9]{3}",
            "mastercard" to "5[1-5][0-9]{2}-[0-9]{4}-[0-9]{4}-[0-9]{3}|6771-89[0-9]{2}-[0-9]{4}-[0-9]{3}",
            "discover" to "(6011|65[0-9]{2}|64[4-9][0-9])(-62[0-9]{2}(-[0-9]{4}){2}-[0-9]{2}|(-[0-9]{4}){2}-[0-9]{3})",
            "american_express" to "3[47][0-9]{2}-[0-9]{6}-[0-9]{4}",
            "diners_club" to "(30[0-5][0-9]|368[0-9])-[0-9]{6}-[0-9]{3}",
            "jcb" to "(352[89]|35[3-8][0-9])-[0-9]{4}-[0-9]{4}-[0-9]{3}",
            "switch" to "6759(-[0-9]{4}){2}-([0-9]{3}|[0-9]{4}-[0-9]{1,2})",
            "solo" to "6767(-[0-9]{4}){2}-([0-9]{3}|[0-9]{4}-[0-9]{1,2})",
            "dankort" to "5019(-[0-9]{4}){2}-[0-9]{3}",
            "maestro" to "(50|5[6-8]|56[0-9])([0-9])\\2{8,15}",
            "forbrugsforeningen" to "6007-22[0-9]{2}-[0-9]{4}-[0-9]{3}",
            "laser" to "(6304|6706|6771|6709)([0-9]{11}|[0-9]{8}([0-9])\\3{4,5})",
        )
        val finance = seeded().finance
        for ((type, digits) in cards) repeat(25) {
            assertMatches("/(?:$digits)L/", finance.creditCard(type), type)
        }
        assertFailsWith<DictionaryKeyNotFoundException> { finance.creditCard("unknown") }
    }

    @Test
    fun numericTemplatesKeepTheirLiteralText() {
        val faker = seeded()
        repeat(20) {
            with(faker.barcode) {
                assertMatches("[0-9]{7}", ean8(), "ean8")
                assertMatches("[0-9]{12}", ean13(), "ean13")
                assertMatches("[0-9]{11}", upcA(), "upcA")
                assertMatches("[01][0-9]{6}", upcE(), "upcE")
                assertMatches("[A-Z0-9]{8}", compositeSymbol(), "compositeSymbol")
                assertMatches("978[0-9]{9}|9798[0-9]{8}|9791[0-2][0-9]{7}", isbn(), "isbn")
                assertMatches("9790[0-9]{8}", ismn(), "ismn")
                assertMatches("977[0-9]{9}", issn(), "issn")
            }
            assertMatches("[0-9]{11}", faker.finance.condominiumFiscalCode(), "fiscal code")
        }
        assertMatches("УНП [0-9]{9}", faker.finance.vatNumber("BY"), "Belarus")
        assertMatches("BR[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}/[0-9]{4}-[0-9]{2}", faker.finance.vatNumber("BR"), "Brazil")
        assertFailsWith<DictionaryKeyNotFoundException> { faker.finance.vatNumber("zz") }
    }

    @Test
    fun argumentsSelectTheirOwnDictionaryKeys() {
        val faker = seeded()
        assertContains(listOf("Sul Minas", "Mogiana", "Cerrado"), faker.coffee.regions("BRAZIL"))
        assertEquals("378282246310005", faker.stripe.validCards("amex"))
        assertEquals("tok_amex", faker.stripe.validTokens("amex"))
        assertEquals("4000000000000002", faker.stripe.invalidCards("declineCard"))

        assertEquals("NVDA", seeded().finance.ticker(StockExchange.NASDAQ))
        assertEquals("CVX", seeded().finance.ticker(StockExchange.NYSE))

        // The default exchange is the first draw.
        val finance = injected().finance
        val (core, replay) = sharedSource()
        repeat(10) {
            val exchange = StockExchange.entries[core.random.nextInt(2)]
            assertEquals(replay.finance.ticker(exchange), finance.ticker())
        }
    }

    @Test
    fun literalHashesAreNotReplacedWithDigits() {
        // "Lime #5" is a strain name. Only providers that call numerify() replace hashes.
        assertEquals("Lime #5", seeded(seed = 20L).cannabis.strains())
        assertEquals("Lime #5", seeded(seed = 20L).cannabis.unique.strains())
    }

    @Test
    fun uniqueViewsTrackTheTemplateBeforeItsDigitsAreDrawn() {
        // Recorded from before the move. A country or card with one template allows one unique call.
        val faker = seeded()
        faker.bank.unique.ibanDetails("gb")
        assertFailsWith<RetryLimitException> { faker.bank.unique.ibanDetails("GB") }
        assertEquals(20, faker.bank.unique.ibanDetails("ad").length)
        faker.finance.unique.creditCard("dankort")
        assertFailsWith<RetryLimitException> { faker.finance.unique.creditCard("dankort") }
        assertTrue(faker.finance.creditCard("dankort").startsWith("/5019-"))

        // Austria and Bosnia share one template, so this works only with a history for each country.
        faker.bank.unique.ibanDetails("at")
        assertMatches("[0-9]{16}", faker.bank.unique.ibanDetails("ba"), "ba")
        assertFailsWith<RetryLimitException> { faker.bank.unique.ibanDetails("at") }
    }

    @Test
    fun companyNamesUseCoreNamesInTheSameLocale() {
        val lastName = "[\\p{L}'’ -]+"
        val names = seeded().company.let { company -> List(50) { company.name() } }
        names.forEach { assertMatches("$lastName (Inc|and Sons|LLC|Group)|$lastName-$lastName|$lastName, $lastName and $lastName", it, "en") }

        val ukrainian = seeded("uk").company
        repeat(20) { assertMatches("(ТОВ|ПАТ|ПрАТ|ТДВ|КТ|ПТ|ДП|ФОП) .+", ukrainian.name(), "uk") }
        // Japanese joins the name with category and suffix fields from its own company file.
        val japanese = seeded("ja").company
        repeat(20) { japanese.name().let { assertFalse('#' in it || '{' in it, it) } }
    }

    @Test
    fun partialLocalesFallBackToBaseLanguageThenEnglish() {
        // de-AT has no commerce data and German has no vendors.
        assertEquals(seeded("de").commerce.productName(), seeded("de-AT").commerce.productName())
        assertNotEquals(seeded().commerce.productName(), seeded("de-AT").commerce.productName())
        assertEquals(seeded().commerce.vendor(), seeded("de_AT").commerce.vendor())
        // Mexican finance data replaces one VAT entry and keeps the other countries.
        assertEquals(seeded().finance.vatNumber("GB"), seeded("es-MX").finance.vatNumber("GB"))
        assertEquals(seeded().bank.ibanDetails("gb"), seeded("ja").bank.ibanDetails("gb"))
        assertFailsWith<IllegalArgumentException> { seeded("zz").bank.name() }
    }

    @Test
    fun constructorsUseDefaultConfiguration() {
        for (faker in listOf(CommerceFaker(), faker {})) {
            assertTrue(faker.commerce.department().isNotBlank())
        }
    }
}
