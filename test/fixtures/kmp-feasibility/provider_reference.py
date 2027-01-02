# /// script
# requires-python = ">=3.11"
# dependencies = ["pyyaml~=6.0"]
# ///
"""Predict each domain module's seeded provider values without running Kotlin.

Reads the authoring YAML, draws from random_reference.py and expands patterns with Python's own
regex parser. English only. The common suites pin one value for each generator with seed 0.

    uv run test/fixtures/kmp-feasibility/provider_reference.py --check         # compare every suite
    uv run test/fixtures/kmp-feasibility/provider_reference.py --print games   # Kotlin list to pin

CALLS lists the calls in the order that the suite's sample() makes them. `category: keys` looks up
each key, and `/` separates nested keys. A trailing `/` draws one of the nested keys. Marks after a key run on the resolved text in this order:
`#` numerify, `?` letterify, `*` regexify. `{a,b}` draws one key, `+` joins lookups with a space,
`=` starts literal text and `~` stands for a space inside a key.
"""

import argparse
import functools
import json
from pathlib import Path
import re
import re._parser as regex_parser

import yaml

from random_reference import below, words


ROOT = Path(__file__).resolve().parents[3]
LOCALE = ROOT / "core/src/jvmMain/resources/locales/en"
SUITES = {
    "books": "books/CommonBooksFakerTest.kt",
    "commerce": "commerce/CommonCommerceFakerTest.kt",
    "creatures": "creatures/CommonCreaturesFakerTest.kt",
    "databases": "databases/CommonDatabasesFakerTest.kt",
    "edu": "edu/CommonEduFakerTest.kt",
    "games": "games/CommonGamesFakerTest.kt",
    "humor": "humor/CommonHumorFakerTest.kt",
    "japmedia": "japmedia/CommonJapaneseMediaFakerTest.kt",
    "lorem": "lorem/CommonLoremFakerTest.kt",
    "misc": "misc/CommonMiscFakerTest.kt",
    "movies": "movies/CommonMoviesFakerTest.kt",
    "music": "music/CommonMusicFakerTest.kt",
    "tech": "tech/CommonTechFakerTest.kt",
    "tvshows": "tv/CommonTvShowsFakerTest.kt",
}
CALLS = {
    "books": """
        bible: character location quote
        book: title author publisher genre
        cosmere: aons shard_worlds shards surges knights_radiant metals allomancers feruchemists
        culture_series: books culture_ships culture_ship_classes culture_ship_class_abvs civs planets
        dc_comics: hero heroine villain name title
        dune: characters titles planets cities
        dune: quotes/{guild_navigator,emperor,paul,thufir,jessica,irulan,mohiam,gurney,leto,stilgar,liet_kynes,pardot_kynes,baron_harkonnen,piter,alia,mapes,duncan,yueh}
        dune: sayings/{bene_gesserit,fremen,mentat,muaddib,orange_catholic_bible}
        lovecraft: fhtagn deity location tome words
        shakespeare: hamlet as_you_like_it king_richard_iii romeo_and_juliet
        books/the_kingkiller_chronicle: books characters creatures locations
        tolkien: poems locations races characters
        tolkien/lord_of_the_rings: characters locations quotes
        tolkien/hobbit: character thorins_company quote location
    """,
    "edu": """
        job: field seniority position key_skills employment_type education_level title
        educator: school_name secondary primary university secondary_school primary_school campus
        educator: subject degree course_name# tertiary/university_type tertiary/degree/type
        educator: tertiary/degree/course_number#
        science: element element_symbol element_state element_subcategory modifier scientist tool
        science/branch: empirical_natural_basic empirical_natural_applied empirical_social_basic
        science/branch: empirical_social_applied formal_basic formal_applied
        university: prefix suffix name
    """,
    "commerce": """
        bank: name swift_bic iban_details/gb/bban_pattern*
        barcode: ean_8# ean_13# upc_a# upc_e# composite_symbol#? isbn# ismn# issn#
        beer: brand name hop yeast malt style
        business: credit_card_numbers credit_card_types
        cannabis: strains cannabinoid_abbreviations cannabinoids terpenes medical_uses
        cannabis: health_benefits categories types brands
        code: asin
        coffee: country regions/brazil variety notes blend_name
        commerce: department product_name/adjective+product_name/material+product_name/product
        commerce: promotion_code/adjective+promotion_code/noun brand vendor
        company: buzzwords bs name industry profession type sic_code department
        construction: materials
        dessert: variety topping flavor flavor+variety+=with+topping
        finance: credit_card/visa#* condominium_fiscal_code/IT# vat_number/GB# ticker/{nasdaq,nyse}
        finance: stock_market
        food: allergens dish descriptions ingredients fruits vegetables spices measurements
        food: measurement_sizes metric_measurements sushi ethnic_category
        house: furniture rooms
        industry_segments: industry super_sector sector sub_sector
        marketing: buzzwords
        restaurant: name#? type description review
        stripe: valid_cards/visa valid_tokens/mc invalid_cards/cvcFail
        subscription: plans statuses payment_methods subscription_terms payment_terms
        tea: variety/black variety/oolong variety/green variety/white variety/herbal type
    """,
    "tech": """
        app: name version# author
        appliance: brand equipment
        camera: brand model brand_with_model
        computer: type platform os/linux os/openbsd os/templeos os/plan~9 os/macos os/windows
        crypto_coin: coin
        device: model_name platform manufacturer serial
        drone: name weight# max_ascent_speed# max_descent_speed# flight_time# max_altitude#
        drone: max_flight_distance# max_speed# max_wind_resistance# max_angular_velocity#
        drone: max_tilt_angle# operating_temperature# battery_capacity# battery_voltage# battery_type
        drone: battery_weight# charging_temperature# max_charging_power# iso max_resolution#
        drone: photo_format video_format max_shutter_speed min_shutter_speed shutter_speed_units
        electrical_components: active passive electromechanical
        hacker: abbreviation adjective noun verb ingverb
        programming_language: name creator
        space: planet moon galaxy nebula star_cluster constellation star agency agency_abv
        space: nasa_space_craft company distance_measurement meteorite launch_vehicle
        vehicle: manufacturer manufacturer makes models_by_make/BMW colors transmissions drive_types
        vehicle: fuel_types styles car_types car_options standard_specs doors engine_sizes
        vehicle: license_plate#? license_plate_by_state/MT#?* cylinder_engine
    """,
    "creatures": """
        ancient: god primordial titan hero
        creature/animal: name
        creature/bird: anatomy anatomy_past_tense geo colors emotional_adjectives silly_adjectives
        creature/bird: adjectives plausible_common_names implausible_common_names common_family_name
        creature/bird/order_common_map: Accipitriformes Anseriformes Apterygiformes Bucerotiformes
        creature/bird/order_common_map: Caprimulgiformes Cariamiformes Casuariiformes Cathartiformes
        creature/bird/order_common_map: Charadriiformes Ciconiiformes Coliiformes Columbiformes
        creature/bird/order_common_map: Coraciiformes Cuculiformes Eurypygiformes Falconiformes
        creature/bird/order_common_map: Galbuliformes Galliformes Gaviiformes Gruiformes
        creature/bird/order_common_map: Mesitornithiformes Musophagiformes Opisthocomiformes
        creature/bird/order_common_map: Otidiformes Passeriformes Pelecaniformes Phaethontiformes
        creature/bird/order_common_map: Phoenicopteriformes Piciformes Podicipediformes
        creature/bird/order_common_map: Procellariiformes Psittaciformes Pterocliformes Rheiformes
        creature/bird/order_common_map: Sphenisciformes Strigiformes Struthioniformes Suliformes
        creature/bird/order_common_map: Tinamiformes Trogoniformes
        creature/cat: name breed registry
        creature/dog: name breed sound meme_phrase age coat_length size
        creature/horse: name breed
    """,
    "games": """
        games/clash_of_clans: troops ranks defensive_buildings
        coin: flip
        games/control: character location object_of_power altered_item altered_world_event hiss
        games/control: the_board quote
        dnd: alignments backgrounds cities klasses languages melee_weapons monsters races ranged_weapons
        dnd/name: first_name last_name title
        games/dota: building hero abaddon/quote alchemist/quote axe/quote beastmaster/quote
        games/dota: brewmaster/quote bristleback/quote centaur/quote chaos_knight/quote clockwerk/quote
        games/dota: doom/quote dragon_knight/quote earth_spirit/quote earthshaker/quote
        games/dota: elder_titan/quote huskar/quote io/quote kunkka/quote legion_commander/quote
        games/dota: lifestealer/quote lycan/quote magnus/quote meepo/quote night_stalker/quote
        games/dota: omniknight/quote phoenix/quote pudge/quote sand_king/quote slardar/quote
        games/dota: spirit_breaker/quote sven/quote tidehunter/quote timbersaw/quote tiny/quote
        games/dota: treant_protector/quote tusk/quote underlord/quote undying/quote wraith_king/quote
        games/dota: item team player
        games/elder_scrolls: race creature region dragon city first_name last_name weapon jewelry
        games/fallout: characters factions locations quotes
        games/final_fantasy_xiv: characters jobs races data_centers zones
        game: title
        games/half_life: character enemy location
        heroes: names specialties klasses artifacts
        heroes_of_the_storm: battlegrounds class_names heroes quotes
        games/league_of_legends: champion location quote summoner_spell masteries rank
        games/minecraft: achievement biome blocks enchantment game_mode items mobs status_effect
        games/myst: games creatures characters ages quotes
        games/overwatch: heroes locations quotes
        games/pokemon: names locations moves
        games/sonic_the_hedgehog: zone character game
        games/street_fighter: characters stages quotes moves
        superhero: prefix suffix descriptor power name
        games/super_mario: characters games locations
        games/super_smash_bros: fighter stage
        tarkov: locations traders weapons items factions bosses
        tarkov/quests: prapor therapist skier peacekeeper mechanic ragman jaeger fence
        games/touhou: games characters spell_cards locations songs
        games/warhammer_fantasy: heros quotes locations factions creatures
        games/witcher: characters witchers schools locations quotes monsters signs potions books
        games/world_of_warcraft: heros quotes class_names races
        games/zelda: games characters locations items
    """,
    "japmedia": """
        conan: characters gadgets vehicles
        cowboy_bebop: character episode song quote
        doraemon: characters gadgets locations
        dragon_ball: characters races planets
        fma_brotherhood: characters cities countries
        kamen_rider/showa: series kamen_riders users transformation_devices
        kamen_rider/heisei: series kamen_riders users collectible_devices transformation_devices
        kamen_rider/reiwa: series kamen_riders users collectible_devices transformation_devices
        naruto: characters villages eyes demons
        one_piece: characters seas islands locations quotes akuma_no_mi
        studio_ghibli: characters quotes movies
        sword_art_online: real_name game_name location item
    """,
    "databases": """
        database: column_name
        database/mariadb: data_type engine
        database/ms_sql_server: data_type
        database/mysql: data_type engine
        database/oracledb: data_type
        database/postgresql: data_type =en.UTF-8
    """,
    "humor": """
        chiquito: expressions terms sentences jokes
        chuck_norris: fact
        funny_name: name
        quote: jack_handey mitch_hedberg
    """,
    "lorem": """
        adjective: positive negative
        emotion: adjective noun
        hipster: words
        lorem: words supplemental multibyte punctuation/
        markdown: headers emphasis
        nato_phonetic_alphabet: code_word
        slack_emoji: people nature food_and_drink celebration activity travel_and_places
        slack_emoji: objects_and_symbols custom emoji
        quote: famous_last_words matz most_interesting_man_in_the_world robin singular_siegler yoda
        quote: fortune_cookie
        verbs: base past past_participle simple_present ing_form
    """,
    "misc": """
        artist: names
        blood: type rh_factor group
        demographic: race sex demonym educational_attainment marital_status
        driving_license: usa/#? usa/florida#?
        greek_philosophers: names quotes
        hobby: activity
        military: army_rank marines_rank navy_rank coast_guard_rank air_force_rank space_force_rank
        military: dod_paygrade
        relationship: familial/direct familial/extended familial/ in_law spouse parent sibling
    """,
    "movies": """
        avatar: characters dates quotes
        back_to_the_future: characters dates quotes
        departed: actors characters quotes
        dumb_and_dumber: actors characters quotes
        ghostbusters: actors characters quotes
        hackers: characters handles quotes
        harry_potter: characters locations quotes books houses spells
        hitchhikers_guide_to_the_galaxy: characters locations marvin_quote planets quotes species
        hitchhikers_guide_to_the_galaxy: starships
        hobbit: character thorins_company quote location
        how_to_train_your_dragon: characters dragons locations
        lebowski: actors characters quotes
        lord_of_the_rings: characters locations quotes
        movie: title quote
        princess_bride: characters quotes
        rajnikanth: joke
        star_wars: characters call_squadrons call_numbers# call_sign# droids planets species vehicles
        star_wars: wookiee_words quotes/admiral_ackbar quotes/ alternate_character_spellings/yoda
        the_room: actors characters locations quotes
        tron: characters/{other,programs,users} games locations
        tron: quotes/{alan_bradley,bit,clu,crom,dr_lora_baines,dr_walter_gibbs,dumont,ed_dillinger,kevin_flynn,mcp,program,ram,sark,tron,yori}
        tron: taglines vehicles
        tron: alternate_character_spellings/{alan_bradley,clu,dr_lora_baines,dr_walter_gibbs,ed_dillinger,kevin_flynn,mcp,roy_kleinberg}
        v_for_vendetta: characters speeches quotes
        yoda: quotes
    """,
    "music": """
        bossa_nova: artists songs
        grateful_dead: players songs
        music/hiphop: subgenres groups artist
        kpop: i_groups ii_groups iii_groups girl_groups boy_bands solo
        music: instruments bands albums genres mambo_no_5
        opera/italian: by_giuseppe_verdi by_gioacchino_rossini by_gaetano_donizetti by_vincenzo_bellini
        opera/italian: by_christoph_willibald_gluck by_wolfgang_amadeus_mozart
        opera/german: by_wolfgang_amadeus_mozart by_ludwig_van_beethoven by_carl_maria_von_weber
        opera/german: by_richard_strauss by_richard_wagner by_robert_schumann by_franz_schubert
        opera/german: by_alban_berg
        opera/french: by_christoph_willibald_gluck by_maurice_ravel by_hector_berlioz by_georges_bizet
        opera/french: by_charles_gounod by_camille_saint_saens
        pearl_jam: musicians albums songs
        phish: albums musicians songs
        prince: lyric song album band
        rock_band: name song
        rush: players albums
        theater: adult_musical play kids_musical
        smashing_pumpkins: musicians albums lyric songs
        umphreys_mcgee: song
        theater: play
    """,
    "tvshows": """
        aqua_teen_hunger_force: character quote
        archer: characters locations quotes
        big_bang_theory: characters quotes
        bojack_horseman: characters quotes tongue_twisters
        breaking_bad: character episode
        brooklyn_nine_nine: characters quotes
        buffy: characters quotes actors big_bads episodes
        community: characters quotes
        dr_who: character the_doctors actors catch_phrases quotes villains species
        family_guy: character location quote
        final_space: characters vehicles quotes
        fresh_prince_of_bel_air: characters actors quotes
        friends: characters locations quotes
        futurama: characters locations quotes hermes_catchphrases
        game_of_thrones: characters houses cities quotes dragons
        hey_arnold: characters locations quotes
        how_i_met_your_mother: character catch_phrase high_five quote
        michael_scott: quotes
        new_girl: characters quotes
        parks_and_rec: characters cities
        rick_and_morty: characters locations quotes
        rupaul: queens quotes
        seinfeld: character quote business
        silicon_valley: characters companies quotes apps inventions mottos urls email
        simpsons: characters locations quotes episode_titles
        south_park: characters quotes episodes
        spongebob: characters quotes episodes
        stargate: characters planets quotes
        star_trek: character location specie villain
        stranger_things: character quote
        suits: characters quotes
        supernatural: character creature weapon
        the_expanse: characters locations ships quotes
        the_it_crowd: actors characters emails quotes
        the_office: characters quotes
        the_thick_of_it: characters positions departments
        twin_peaks: characters locations quotes
        venture_bros: character organization vehicle quote
    """,
}


@functools.cache
def dictionary() -> dict:
    """Merge the files of each category. `games` has one file for each game, for example."""
    loader = getattr(yaml, "CSafeLoader", yaml.SafeLoader)
    categories = {}
    for path in sorted(LOCALE.glob("*.yml")):
        for name, data in yaml.load(path.read_text(encoding="utf-8"), loader)["en"]["faker"].items():
            if isinstance(data, dict):
                merged = categories.setdefault(name, {})
                # A lookup would otherwise depend on the file order.
                if repeated := merged.keys() & data.keys():
                    raise ValueError(f"{path.name}: {name} keys {repeated} are defined in another file")
                merged.update(data)
    return categories


class Model:
    def __init__(self, seed: int):
        self.stream = words(seed)

    def pick(self, values):
        return values[below(self.stream, len(values))]

    def resolve(self, category: str, *keys: str) -> str:
        value = dictionary()[category]
        for key in keys:
            value = value[key or self.pick(sorted(value))]
        while isinstance(value, list):
            value = self.pick(value)
        if not isinstance(value, (str, int, float)) or isinstance(value, bool):
            raise ValueError(f"{category}/{'/'.join(keys)} is not text: {value!r}")
        return re.sub(r"#\{([a-zA-Z_][a-zA-Z_0-9.]*)\}", lambda match: self.expand(category, match[1]), str(value))

    def expand(self, category: str, reference: str) -> str:
        prefix, *keys = reference.split(".")
        if not keys:
            return self.resolve(category, prefix)
        if prefix.lower() == category:
            return self.resolve(category, *keys)
        if category == "creature" and prefix.lower() in dictionary()[category]:
            return self.resolve(category, prefix.lower(), *keys)
        if not prefix[0].isupper():
            return self.resolve(category, prefix, *keys)
        return self.resolve(re.sub(r"(?<!^)(?=[A-Z])", "_", prefix).lower(), *keys)

    def generate(self, pattern) -> str:
        """Follow the draw order in feasibility.md: a count first, then the repeated body."""
        output = ""
        for operation, argument in pattern:
            name = str(operation)
            if name == "LITERAL":
                output += chr(argument)
            elif name == "MAX_REPEAT":
                low, high, body = argument
                if high == regex_parser.MAXREPEAT:
                    raise ValueError("Unbounded repetition is not modeled. Kotlin caps * and + at 16")
                count = low if low == high else low + below(self.stream, high - low + 1)
                output += "".join(self.generate(body) for _ in range(count))
            elif name == "IN":
                output += self.pick(list(dict.fromkeys("".join(map(characters, argument)))))
            else:
                raise ValueError(f"Unsupported pattern node {name}")
        return output

    def call(self, category: str, token: str) -> str:
        if "+" in token:
            return " ".join(self.call(category, part) for part in token.split("+"))
        if token[0] == "=":
            return token[1:]
        path = token.rstrip("#?*")
        marks = token[len(path):]
        keys = []
        for key in path.split("/"):
            key = self.pick(key[1:-1].split(",")) if key.startswith("{") else key
            keys.append(key.replace("~", " "))
        text = self.resolve(*category.split("/"), *keys)
        if "#" in marks:
            text = "".join(str(below(self.stream, 10)) if char == "#" else char for char in text)
        if "?" in marks:
            text = "".join(chr(ord("A") + below(self.stream, 26)) if char == "?" else char for char in text)
        return self.generate(regex_parser.parse(text)) if "*" in marks else text


def characters(item) -> str:
    name, argument = str(item[0]), item[1]
    if name == "LITERAL":
        return chr(argument)
    if name == "RANGE":
        return "".join(map(chr, range(argument[0], argument[1] + 1)))
    if name == "CATEGORY" and str(argument) == "CATEGORY_DIGIT":
        return "0123456789"
    raise ValueError(f"Unsupported character class item {item}")


def predict(module: str, seed: int = 0) -> list[str]:
    model = Model(seed)
    lines = (line.split(": ", 1) for line in CALLS[module].strip().splitlines())
    return [model.call(category.strip(), token) for category, tokens in lines for token in tokens.split()]


def kotlin_literal(text: str) -> str:
    return json.dumps(text, ensure_ascii=False).replace("$", "\\$")


def kotlin_list(values: list[str]) -> str:
    """Wrap literals the way the suites do."""
    lines = [""]
    for value in values:
        literal = kotlin_literal(value) + ","
        if lines[-1] and len(lines[-1]) + len(literal) > 82:
            lines.append("")
        lines[-1] += (" " if lines[-1] else "") + literal
    return "\n".join(" " * 16 + line for line in lines)


def pinned(module: str) -> list[str]:
    """Read the expected list from the module's common suite."""
    source = (ROOT / f"faker/{module}/src/commonTest/kotlin/io/github/serpro69/kfaker" / SUITES[module]).read_text(encoding="utf-8")
    test = source.split("fun everyGeneratorDrawsFromTheOwnerStream()", 1)[1].split("seeded().sample()", 1)[0]
    literals = re.findall(r'"(?:[^"\\]|\\.)*"', test.split("listOf(", 1)[1])
    return [json.loads(literal.replace("\\$", "$")) for literal in literals]


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    action = parser.add_mutually_exclusive_group(required=True)
    action.add_argument("--check", action="store_true", help="compare predictions with every pinned list")
    action.add_argument("--print", choices=CALLS, metavar="MODULE", help="print a module's list for Kotlin")
    arguments = parser.parse_args()
    if arguments.print:
        print(kotlin_list(predict(arguments.print)))
        return
    failed = False
    for module in CALLS:
        expected, actual = predict(module), pinned(module)
        wrong = [(index, *pair) for index, pair in enumerate(zip(expected, actual)) if pair[0] != pair[1]]
        if wrong or len(expected) != len(actual):
            failed = True
            print(f"{module}: predicted {len(expected)} values, pinned {len(actual)}; first difference {wrong[:1]}")
        else:
            print(f"{module}: {len(expected)} values match")
    if failed:
        raise SystemExit(1)


if __name__ == "__main__":
    main()
