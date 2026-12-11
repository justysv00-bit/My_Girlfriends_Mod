"""Vocabulary for the MGM profession quest generator.

Everything a quest is built from lives here: factions, settlement tiers, giver roles,
professions with their items by skill band, threats, events and the text patterns.
Edit this file (not generate_quests.py) to add items, roles or new wording.

Item IDs: "mgm:x" is shorthand for "my_girlfriends_mod:x"; "minecraft:x" is vanilla.
Items that don't exist yet are fine: the quest loader skips quests with unknown items,
so those quests switch on by themselves once the item is added in a later milestone.
"""

NS = "my_girlfriends_mod"

# ---------------------------------------------------------------- skill bands / ranks
# Levels 1-100. Each band matches one rank; quests in a band need the band's minimum level.
RANKS = [
    # (id, name, min level, max level before the trainer trial)
    ("novice",     "Novice",      1,  20),
    ("apprentice", "Apprentice", 21,  40),
    ("journeyman", "Journeyman", 41,  60),
    ("artisan",    "Artisan",    61,  80),
    ("master",     "Master",     81, 100),
]
BAND_MIN_LEVEL = [1, 21, 41, 61, 81]

# ---------------------------------------------------------------- factions
FACTIONS = {
    "vampire": {
        "name": "Vampire Kingdom",
        "tiers": {"village": [0, 1], "town": [0, 1, 2, 3], "capital": [3, 4]},
        "board": {"village": "village_notice_board", "town": "town_notice_board", "capital": "court_ledger"},
        "place": {"village": "the vineyard estate", "town": "%settlement%", "capital": "Vespera"},
        "rep_local": "settlement", "rep_capital": "vampire",
        "capital_rep_tier": ["friendly", "honoured"],  # needed for band 3 / band 4 capital quests
        "time": {"window": "night"}, "time_phrase": "after nightfall",
        "events": {
            "village": ["the grape-pressing night", "the estate's harvest supper", "the lantern walk"],
            "town": ["the night market", "Lady %giver_house%'s salon", "the Masque of Lanterns", "the moonless supper"],
            "capital": ["the Crimson Ball", "the Queen's midnight banquet", "the Gala of the Long Night", "the Court's winter feast"],
        },
        "flavour": [
            "Everything at court is judged, even the bread.",
            "The nobles notice quality. They also notice who supplied it.",
            "Deliver it before dawn; the shutters close at first light.",
            "A favour done for the Court is never forgotten. Neither is a failure.",
        ],
    },
    "werewolf": {
        "name": "Werewolf Kingdom",
        "tiers": {"village": [0, 1], "town": [0, 1, 2, 3], "capital": [3, 4]},
        "board": {"village": "village_notice_board", "town": "town_notice_board", "capital": "moot_stone"},
        "place": {"village": "the hunting camp", "town": "%settlement%", "capital": "Fenhallow"},
        "rep_local": "settlement", "rep_capital": "werewolf",
        "capital_rep_tier": ["friendly", "honoured"],
        "time": {"window": "night", "moon": "full"}, "time_phrase": "under the full moon",
        "events": {
            "village": ["the camp's first-snow supper", "the hunters' return", "the cub naming"],
            "town": ["the longhall supper", "the Hunt Moot", "the Howl Festival", "the pack's harvest gathering"],
            "capital": ["the Full Moon Feast", "the High Alpha's hunt supper", "the Moon Circle rites", "the Queen's midwinter gathering"],
        },
        "flavour": [
            "The pack shares everything, so make plenty.",
            "Nobody in the longhall eats until the work is done.",
            "Do it well and the pack will remember your scent kindly.",
            "Bring it before moonrise; after that, nobody is listening.",
        ],
    },
    "free_villages": {
        "name": "Free villages",
        "tiers": {"village": [0, 1, 2, 3, 4]},
        "board": {"village": "village_notice_board"},
        "place": {"village": "%settlement%"},
        "rep_local": "settlement", "rep_capital": "settlement",
        "capital_rep_tier": [None, None],
        "time": {"window": "dawn"}, "time_phrase": "at first light",
        "events": {
            "village": ["market day", "the harvest fair", "the midsummer dance", "the miller's wedding",
                        "the lantern-boat festival", "the winter fair", "the Elder's birthday"],
        },
        "flavour": [
            "Folk here don't have much, but they pay fairly.",
            "The whole village will hear about it, for better or worse.",
            "It's honest work, and the tavern will want to hear how it went.",
            "Times are uneasy; a bit of kindness goes a long way.",
        ],
    },
    "hunters": {
        "name": "Hunters",
        "tiers": {"lodge": [0, 1, 2, 3, 4]},
        "board": {"lodge": "hunters"},
        "place": {"lodge": "the Hunters' lodge"},
        "rep_local": "hunters", "rep_capital": "hunters",
        "capital_rep_tier": [None, None],
        "time": {"window": "dusk"}, "time_phrase": "by dusk",
        "events": {
            "lodge": ["the long patrol", "the winter vigil", "the new recruits' trial", "the contract season",
                      "the captain's muster"],
        },
        "flavour": [
            "Hunters live or die by their kit. No shortcuts.",
            "The contract board waits for no one.",
            "Out there, a good meal and a sharp blade are the same kind of luck.",
            "The captain keeps a tally of who pulls their weight.",
        ],
    },
}

SETTLEMENT_TYPE = {"village": "village", "town": "town", "capital": "capital", "lodge": "hunter_lodge"}

# ---------------------------------------------------------------- roles (display names)
ROLE_NAMES = {
    "fisher": "fisher", "canal_fisher": "canal fisher", "farmer": "farmer", "vintner": "vintner",
    "gardener": "gardener", "royal_gardener": "royal gardener", "shepherd": "shepherd",
    "stablemaster": "stablemaster", "woodcutter": "woodcutter", "carpenter": "carpenter",
    "miner": "miner", "quarrymaster": "quarrymaster", "herbalist": "herbalist",
    "huntsman": "huntsman", "gamekeeper": "gamekeeper", "trapper": "trapper", "huntmaster": "Huntmaster",
    "cook": "cook", "court_cook": "Court Cook", "feast_cook": "Feast Cook", "lodge_cook": "lodge cook",
    "baker": "baker", "alchemist": "alchemist", "court_alchemist": "Court Alchemist",
    "elder_seer": "Elder Seer", "lodge_alchemist": "lodge alchemist", "smith": "smith",
    "silversmith": "silversmith", "armourer": "armourer", "tailor": "tailor", "tanner": "tanner",
    "master_of_revels": "Master of Revels", "steward": "steward", "royal_steward": "Royal Steward",
    "beta": "Pack Beta", "lord": "lord", "lady": "lady", "elder": "Elder", "reeve": "reeve",
    "tavern_keeper": "tavern keeper", "quartermaster": "quartermaster", "hunter_captain": "Hunter captain",
    "miller": "miller", "apprentice": "apprentice",
}

# Who gives profession work, per faction and tier. First role in a list is the main one.
def _roles(village, town, capital):
    return {"village": village, "town": town, "capital": capital}

# ---------------------------------------------------------------- professions
# objective: the objective type the profession registers (see design doc section 5).
# bands: five lists (one per rank) of items: (id, singular, plural, factions or None for all)
def I(id_, name, plural=None, f=None):
    return {"id": id_, "name": name, "plural": plural or name + "s", "factions": f}

V, W, F, H = "vampire", "werewolf", "free_villages", "hunters"

PROFESSIONS = {
    # ------------------------------------------------ gathering
    "fishing": {
        "name": "Fishing", "kind": "gathering", "objective": "catch", "verb": "catch", "verb_past": "caught",
        "workplace": "the water", "site": "mgm:quest_site/fishing_spot", "site_name": "a quiet fishing spot",
        "home_village": "fishing",
        "roles": {
            V: _roles(["canal_fisher"], ["canal_fisher", "cook"], ["court_cook"]),
            W: _roles(["fisher"], ["fisher", "cook"], ["feast_cook"]),
            F: {"village": ["fisher", "tavern_keeper", "elder"]},
            H: {"lodge": ["lodge_cook", "quartermaster"]},
        },
        "threat": ("minecraft:drowned", "drowned", "drowned"),
        "bands": [
            [I("minecraft:cod", "Cod", "Cod"), I("minecraft:salmon", "Salmon", "Salmon"), I("mgm:perch", "Perch", "Perch")],
            [I("mgm:carp", "Carp", "Carp"), I("mgm:trout", "Trout", "Trout"), I("mgm:river_crab", "River Crab"),
             I("minecraft:tropical_fish", "Tropical Fish", "Tropical Fish")],
            [I("mgm:eel", "Eel"), I("mgm:pike", "Pike", "Pike"), I("mgm:catfish", "Catfish", "Catfish"),
             I("mgm:lantern_eel", "Lantern Eel", f=[V, H]), I("mgm:frost_char", "Frost Char", "Frost Char", f=[W, F])],
            [I("minecraft:pufferfish", "Pufferfish", "Pufferfish"), I("mgm:sturgeon", "Sturgeon", "Sturgeon"),
             I("mgm:ghost_koi", "Ghost Koi", "Ghost Koi", f=[V]), I("mgm:moonscale_trout", "Moonscale Trout", "Moonscale Trout", f=[W]),
             I("mgm:silver_bream", "Silver Bream", "Silver Bream", f=[F, H])],
            [I("mgm:great_sturgeon", "Great Sturgeon", "Great Sturgeon"), I("mgm:golden_carp", "Golden Carp", "Golden Carp"),
             I("mgm:crimson_koi", "Crimson Koi", "Crimson Koi", f=[V]), I("mgm:fenwater_pike", "Fenwater Pike", "Fenwater Pike", f=[W]),
             I("mgm:abyssal_eel", "Abyssal Eel", f=[F, H])],
        ],
    },
    "farming": {
        "name": "Farming", "kind": "gathering", "objective": "harvest", "verb": "harvest", "verb_past": "harvested",
        "workplace": "the fields", "site": "mgm:quest_site/overgrown_field", "site_name": "an overgrown field",
        "home_village": "farming",
        "roles": {
            V: _roles(["vintner", "gardener"], ["gardener", "baker"], ["royal_gardener", "court_cook"]),
            W: _roles(["farmer"], ["farmer", "cook"], ["feast_cook"]),
            F: {"village": ["farmer", "miller", "reeve"]},
            H: {"lodge": ["quartermaster", "lodge_cook"]},
        },
        "threat": ("minecraft:zombie", "zombie", "zombies"),
        "bands": [
            [I("minecraft:wheat", "Wheat", "sheaves of Wheat"), I("minecraft:carrot", "Carrot"), I("minecraft:potato", "Potato", "Potatoes")],
            [I("minecraft:beetroot", "Beetroot"), I("minecraft:sugar_cane", "Sugar Cane", "Sugar Cane"),
             I("minecraft:pumpkin", "Pumpkin"), I("minecraft:apple", "Apple")],
            [I("minecraft:melon_slice", "Melon Slice"), I("minecraft:cocoa_beans", "Cocoa Beans", "Cocoa Beans"),
             I("minecraft:sweet_berries", "Sweet Berries", "Sweet Berries"), I("mgm:strawberry", "Strawberry", "Strawberries"),
             I("mgm:onion", "Onion")],
            [I("mgm:grapes", "Grapes", "bunches of Grapes", f=[V, F]), I("mgm:blood_orange", "Blood Orange", f=[V]),
             I("mgm:rye", "Rye", "sheaves of Rye", f=[W, F, H]), I("minecraft:honey_bottle", "Honey Bottle")],
            [I("mgm:nightbloom_grapes", "Nightbloom Grapes", "bunches of Nightbloom Grapes", f=[V]),
             I("mgm:prize_pumpkin", "Prize Pumpkin"), I("mgm:frostberry", "Frostberry", "Frostberries", f=[W, F, H]),
             I("minecraft:golden_apple", "Golden Apple")],
        ],
    },
    "husbandry": {
        "name": "Husbandry", "kind": "gathering", "objective": "tend", "verb": "gather", "verb_past": "gathered",
        "workplace": "the pens", "site": "mgm:quest_site/lost_flock", "site_name": "a lost flock in the hills",
        "home_village": "herding",
        "roles": {
            V: _roles(["stablemaster"], ["stablemaster", "cook"], ["court_cook"]),
            W: _roles(["shepherd"], ["shepherd", "tanner"], ["feast_cook"]),
            F: {"village": ["shepherd", "farmer", "elder"]},
            H: {"lodge": ["quartermaster", "trapper"]},
        },
        "threat": ("minecraft:wolf", "wild wolf", "wild wolves"),
        "bands": [
            [I("minecraft:white_wool", "White Wool", "bales of White Wool"), I("minecraft:egg", "Egg"), I("minecraft:milk_bucket", "Bucket of Milk", "Buckets of Milk")],
            [I("minecraft:leather", "Leather", "pieces of Leather"), I("minecraft:feather", "Feather"), I("minecraft:honeycomb", "Honeycomb", "Honeycombs")],
            [I("mgm:cream", "Jar of Cream", "Jars of Cream"), I("mgm:cheese_wheel", "Cheese Wheel"), I("mgm:duck_egg", "Duck Egg")],
            [I("mgm:aged_cheese", "Aged Cheese", "wheels of Aged Cheese"), I("mgm:goat_milk", "Bucket of Goat Milk", "Buckets of Goat Milk"),
             I("mgm:fine_fleece", "Fine Fleece", "Fine Fleeces")],
            [I("mgm:prize_fleece", "Prize Fleece", "Prize Fleeces"), I("mgm:royal_cheese", "Royal Cheese", "wheels of Royal Cheese"),
             I("mgm:jackalope_antler", "Jackalope Antler")],
        ],
    },
    "forestry": {
        "name": "Forestry", "kind": "gathering", "objective": "fell", "verb": "fell", "verb_past": "felled",
        "workplace": "the woods", "site": "mgm:quest_site/old_grove", "site_name": "an old grove",
        "home_village": "woodcutter",
        "roles": {
            V: _roles(["carpenter"], ["carpenter", "steward"], ["royal_steward"]),
            W: _roles(["woodcutter"], ["woodcutter", "carpenter"], ["beta"]),
            F: {"village": ["woodcutter", "carpenter", "reeve"]},
            H: {"lodge": ["quartermaster", "armourer"]},
        },
        "threat": ("minecraft:spider", "giant spider", "giant spiders"),
        "bands": [
            [I("minecraft:oak_log", "Oak Log"), I("minecraft:birch_log", "Birch Log"), I("minecraft:spruce_log", "Spruce Log")],
            [I("minecraft:dark_oak_log", "Dark Oak Log"), I("minecraft:acacia_log", "Acacia Log"), I("minecraft:jungle_log", "Jungle Log"),
             I("minecraft:charcoal", "Charcoal", "lumps of Charcoal")],
            [I("minecraft:cherry_log", "Cherry Log"), I("minecraft:mangrove_log", "Mangrove Log"),
             I("minecraft:pale_oak_log", "Pale Oak Log", f=[V, F]), I("mgm:seasoned_plank", "Seasoned Plank")],
            [I("mgm:heartwood", "Heartwood Log"), I("mgm:elder_spruce_log", "Elder Spruce Log", f=[W, F, H]),
             I("mgm:bloodbark_log", "Bloodbark Log", f=[V])],
            [I("mgm:ancient_heartwood", "Ancient Heartwood Log"), I("mgm:moonpine_log", "Moonpine Log", f=[W]),
             I("mgm:silverbirch_log", "Silverbirch Log", f=[F, H]), I("mgm:nightwood_log", "Nightwood Log", f=[V])],
        ],
    },
    "mining": {
        "name": "Mining", "kind": "gathering", "objective": "mine", "verb": "mine", "verb_past": "mined",
        "workplace": "the mine", "site": "mgm:quest_site/old_mine_shaft", "site_name": "an old mine shaft",
        "home_village": "mining",
        "roles": {
            V: _roles(["quarrymaster"], ["quarrymaster", "smith"], ["royal_steward"]),
            W: _roles(["miner"], ["miner", "smith"], ["smith"]),
            F: {"village": ["miner", "smith", "reeve"]},
            H: {"lodge": ["armourer", "quartermaster"]},
        },
        "threat": ("minecraft:cave_spider", "cave spider", "cave spiders"),
        "bands": [
            [I("minecraft:coal", "Coal", "lumps of Coal"), I("minecraft:raw_copper", "Raw Copper", "chunks of Raw Copper"),
             I("minecraft:cobblestone", "Cobblestone", "blocks of Cobblestone")],
            [I("minecraft:raw_iron", "Raw Iron", "chunks of Raw Iron"), I("minecraft:lapis_lazuli", "Lapis Lazuli", "pieces of Lapis Lazuli"),
             I("minecraft:redstone", "Redstone Dust", "piles of Redstone Dust")],
            [I("minecraft:raw_gold", "Raw Gold", "chunks of Raw Gold"), I("mgm:raw_silver", "Raw Silver", "chunks of Raw Silver", f=[V, F, H]),
             I("minecraft:amethyst_shard", "Amethyst Shard"), I("mgm:salt", "Rock Salt", "lumps of Rock Salt")],
            [I("minecraft:diamond", "Diamond"), I("minecraft:emerald", "Emerald"),
             I("mgm:moonstone", "Moonstone", f=[W]), I("mgm:bloodstone", "Bloodstone", f=[V])],
            [I("minecraft:ancient_debris", "Ancient Debris", "chunks of Ancient Debris"), I("mgm:starsilver_ore", "Starsilver", "chunks of Starsilver", f=[F, H]),
             I("mgm:heart_ruby", "Heart Ruby", "Heart Rubies", f=[V]), I("mgm:wolfsteel_ore", "Wolfsteel Ore", "chunks of Wolfsteel Ore", f=[W])],
        ],
    },
    "herbalism": {
        "name": "Herbalism", "kind": "gathering", "objective": "forage", "verb": "gather", "verb_past": "gathered",
        "workplace": "the meadows", "site": "mgm:quest_site/herb_glade", "site_name": "a hidden herb glade",
        "home_village": None,
        "roles": {
            V: _roles(["gardener"], ["alchemist", "gardener"], ["court_alchemist"]),
            W: _roles(["herbalist"], ["herbalist"], ["elder_seer"]),
            F: {"village": ["herbalist", "elder"]},
            H: {"lodge": ["lodge_alchemist", "trapper"]},
        },
        "threat": ("minecraft:witch", "witch", "witches"),
        "bands": [
            [I("mgm:thyme", "Thyme", "sprigs of Thyme"), I("mgm:mint", "Mint", "sprigs of Mint"), I("minecraft:poppy", "Poppy", "Poppies")],
            [I("mgm:lavender", "Lavender", "bundles of Lavender"), I("mgm:sage", "Sage", "bundles of Sage"),
             I("minecraft:brown_mushroom", "Brown Mushroom"), I("mgm:chamomile", "Chamomile", "bundles of Chamomile")],
            [I("mgm:moonflower", "Moonflower"), I("minecraft:glow_berries", "Glow Berries", "Glow Berries"),
             I("mgm:wolfsbane", "Wolfsbane", "sprigs of Wolfsbane", f=[F, H]), I("mgm:nightshade", "Nightshade", "sprigs of Nightshade", f=[V])],
            [I("mgm:mandrake_root", "Mandrake Root"), I("mgm:silverleaf", "Silverleaf", "Silverleaves", f=[F, H]),
             I("mgm:bloodroot", "Bloodroot", f=[V]), I("mgm:moon_lily", "Moon Lily", "Moon Lilies", f=[W])],
            [I("mgm:starbloom", "Starbloom"), I("mgm:dragons_tongue", "Dragon's Tongue", "sprigs of Dragon's Tongue"),
             I("mgm:veilblossom", "Veilblossom", f=[V]), I("mgm:howling_fern", "Howling Fern", f=[W])],
        ],
    },
    "hunting": {
        "name": "Hunting", "kind": "gathering", "objective": "hunt", "verb": "hunt", "verb_past": "hunted",
        "workplace": "the hunting grounds", "site": "mgm:quest_site/game_trail", "site_name": "a fresh game trail",
        "home_village": None,
        # hunting items carry the animal they come from
        "roles": {
            V: _roles(["gamekeeper"], ["gamekeeper", "cook"], ["court_cook"]),
            W: _roles(["trapper"], ["huntsman", "tanner"], ["huntmaster"]),
            F: {"village": ["huntsman", "tavern_keeper"]},
            H: {"lodge": ["trapper", "lodge_cook"]},
        },
        "threat": None,
        "bands": [
            [dict(I("minecraft:rabbit_hide", "Rabbit Hide"), animal="minecraft:rabbit"),
             dict(I("minecraft:feather", "Pheasant Feather"), animal="minecraft:chicken"),
             dict(I("minecraft:rabbit", "Raw Rabbit", "Raw Rabbits"), animal="minecraft:rabbit")],
            [dict(I("mgm:venison", "Venison", "cuts of Venison"), animal="mgm:deer"),
             dict(I("minecraft:leather", "Hide", "Hides"), animal="mgm:deer"),
             dict(I("mgm:duck", "Raw Duck", "Raw Ducks"), animal="mgm:duck")],
            [dict(I("mgm:bear_meat", "Bear Meat", "cuts of Bear Meat"), animal="mgm:bear"),
             dict(I("mgm:lard", "Lard", "jars of Lard"), animal="mgm:bear"),
             dict(I("mgm:antler", "Antler"), animal="mgm:deer")],
            [dict(I("mgm:boar_tusk", "Boar Tusk"), animal="mgm:boar"),
             dict(I("mgm:jackalope_antler", "Jackalope Antler"), animal="mgm:jackalope"),
             dict(I("mgm:bear_pelt", "Bear Pelt"), animal="mgm:bear")],
            [dict(I("mgm:wyvern_tail", "Wyvern Tail"), animal="mgm:wyvern"),
             dict(I("mgm:cockatrice_egg", "Cockatrice Egg"), animal="mgm:cockatrice"),
             dict(I("mgm:basilisk_scale", "Basilisk Scale"), animal="mgm:basilisk")],
        ],
    },
    # ------------------------------------------------ crafting
    "cooking": {
        "name": "Cooking", "kind": "crafting", "objective": "cook", "verb": "cook", "verb_past": "cooked",
        "workplace": "the kitchen", "home_village": None,
        "roles": {
            V: _roles(["cook"], ["cook", "tavern_keeper"], ["court_cook"]),
            W: _roles(["cook"], ["cook", "tavern_keeper"], ["feast_cook"]),
            F: {"village": ["tavern_keeper", "elder", "cook"]},
            H: {"lodge": ["lodge_cook", "quartermaster"]},
        },
        "bands": [
            [I("minecraft:baked_potato", "Baked Potato", "Baked Potatoes"), I("minecraft:cooked_cod", "Cooked Cod", "Cooked Cod"),
             I("minecraft:mushroom_stew", "Mushroom Stew", "bowls of Mushroom Stew")],
            [I("minecraft:rabbit_stew", "Rabbit Stew", "bowls of Rabbit Stew"), I("minecraft:beetroot_soup", "Beetroot Soup", "bowls of Beetroot Soup"),
             I("mgm:smoked_fish", "Smoked Fish", "Smoked Fish"), I("mgm:hunters_jerky", "Hunter's Jerky", "strips of Hunter's Jerky", f=[H, F])],
            [I("mgm:venison_stew", "Venison Stew", "bowls of Venison Stew"), I("mgm:roast_duck", "Roast Duck with Berry Glaze", "Roast Ducks with Berry Glaze"),
             I("mgm:fish_chowder", "Fish Chowder", "bowls of Fish Chowder"), I("mgm:sanguine_pudding", "Sanguine Pudding", "Sanguine Puddings", f=[V])],
            [I("mgm:honey_roast_bear", "Honey-Roast Bear", "platters of Honey-Roast Bear"), I("mgm:jackalope_stew", "Jackalope Stew", "bowls of Jackalope Stew"),
             I("mgm:kraken_calamari", "Kraken Calamari", "plates of Kraken Calamari"), I("mgm:cockatrice_omelette", "Cockatrice Omelette"),
             I("mgm:moonlit_mixed_grill", "Moonlit Mixed Grill", "platters of Moonlit Mixed Grill", f=[W])],
            [I("mgm:wyvern_tail_steak", "Wyvern Tail Steak"), I("mgm:basilisk_fillet", "Basilisk Fillet"),
             I("mgm:erymanthian_boar_feast", "Erymanthian Boar Feast"), I("mgm:midnight_tasting_menu", "Midnight Tasting Menu", f=[V])],
        ],
    },
    "baking": {
        "name": "Baking", "kind": "crafting", "objective": "bake", "verb": "bake", "verb_past": "baked",
        "workplace": "the bakery", "home_village": "farming",
        "roles": {
            V: _roles(["baker"], ["baker", "lady"], ["court_cook", "master_of_revels"]),
            W: _roles(["baker"], ["baker", "lady"], ["feast_cook"]),
            F: {"village": ["baker", "miller", "tavern_keeper"]},
            H: {"lodge": ["lodge_cook", "quartermaster"]},
        },
        "bands": [
            [I("mgm:vanilla_cupcake", "Vanilla Cupcake"), I("mgm:sugar_cookie", "Sugar Cookie"), I("mgm:bread_roll", "Bread Roll"),
             I("mgm:hardtack", "Hardtack", "pieces of Hardtack", f=[H, F]), I("minecraft:bread", "Loaf of Bread", "Loaves of Bread")],
            [I("mgm:chocolate_cupcake", "Chocolate Cupcake"), I("mgm:sweet_berry_muffin", "Sweet Berry Muffin"),
             I("mgm:chocolate_chip_cookie", "Chocolate Chip Cookie"), I("mgm:shortbread", "Shortbread", "pieces of Shortbread"),
             I("mgm:pumpkin_bread", "Pumpkin Bread", "loaves of Pumpkin Bread"), I("mgm:soft_pretzel", "Soft Pretzel"),
             I("mgm:scone", "Scone with Jam & Cream", "Scones with Jam & Cream")],
            [I("mgm:apple_pie", "Apple Pie"), I("mgm:honey_sticky_bun", "Honey Sticky Bun"), I("mgm:baguette", "Baguette"),
             I("mgm:brioche", "Brioche", "loaves of Brioche"), I("mgm:fudge_brownie", "Fudge Brownie"), I("mgm:carrot_cake", "Carrot Cake"),
             I("mgm:venison_mushroom_pie", "Venison & Mushroom Pie", "Venison & Mushroom Pies")],
            [I("mgm:butter_croissant", "Butter Croissant"), I("mgm:sourdough_loaf", "Sourdough Loaf", "Sourdough Loaves"),
             I("mgm:cheesecake", "Cheesecake"), I("mgm:glow_berry_tart", "Glow Berry Tart"), I("mgm:cream_puff", "Cream Puff"),
             I("mgm:crimson_velvet_cake", "Crimson Velvet Cake", f=[V]), I("mgm:full_moon_pie", "Full Moon Pie", f=[W])],
            [I("mgm:macaron", "Macaron"), I("mgm:griffin_egg_custard", "Griffin Egg Custard"),
             I("mgm:tiered_celebration_cake", "Tiered Celebration Cake"), I("mgm:royal_crimson_gateau", "Royal Crimson Gâteau", f=[V]),
             I("mgm:moonhold_honey_loaf", "Moonhold Honey Loaf", "Moonhold Honey Loaves", f=[W])],
        ],
    },
    "alchemy": {
        "name": "Alchemy", "kind": "crafting", "objective": "brew", "verb": "brew", "verb_past": "brewed",
        "workplace": "the still-room", "home_village": None,
        "roles": {
            V: _roles(["gardener"], ["alchemist"], ["court_alchemist"]),
            W: _roles(["herbalist"], ["herbalist"], ["elder_seer"]),
            F: {"village": ["herbalist", "elder"]},
            H: {"lodge": ["lodge_alchemist", "hunter_captain"]},
        },
        "bands": [
            [I("mgm:herbal_tea", "Herbal Tea", "cups of Herbal Tea"), I("mgm:healing_salve", "Healing Salve", "jars of Healing Salve"),
             I("mgm:mint_cordial", "Mint Cordial", "bottles of Mint Cordial")],
            [I("mgm:sleep_draught", "Sleep Draught"), I("mgm:calming_tonic", "Calming Tonic"), I("mgm:antidote", "Antidote")],
            [I("mgm:wolfsbane_tincture", "Wolfsbane Tincture", f=[H, F]), I("mgm:sun_ward_salve", "Sun-Ward Salve", "jars of Sun-Ward Salve", f=[V]),
             I("mgm:moon_calm_draught", "Moon-Calm Draught", f=[W]), I("mgm:night_eye_drops", "Vial of Night-Eye Drops", "Vials of Night-Eye Drops"),
             I("mgm:silver_oil", "Silver Oil", "flasks of Silver Oil", f=[H])],
            [I("mgm:restraint_elixir", "Restraint Elixir", f=[V]), I("mgm:rage_balm", "Rage Balm", "jars of Rage Balm", f=[W]),
             I("mgm:hunters_decoction", "Hunter's Decoction", "Hunter's Decoctions", f=[H]), I("mgm:mandrake_tonic", "Mandrake Tonic")],
            [I("mgm:elixir_of_remembering", "Elixir of Remembering", "Elixirs of Remembering"),
             I("mgm:phoenix_draught", "Phoenix Draught"), I("mgm:crimson_cordial", "Crimson Cordial", f=[V]),
             I("mgm:moonsilver_tonic", "Moonsilver Tonic", f=[W])],
        ],
    },
    "smithing": {
        "name": "Smithing", "kind": "crafting", "objective": "forge", "verb": "forge", "verb_past": "forged",
        "workplace": "the forge", "home_village": "mining",
        "roles": {
            V: _roles(["smith"], ["smith", "silversmith"], ["royal_steward"]),
            W: _roles(["smith"], ["smith"], ["smith", "beta"]),
            F: {"village": ["smith", "reeve"]},
            H: {"lodge": ["armourer", "quartermaster"]},
        },
        "bands": [
            [I("minecraft:shears", "Pair of Shears", "Pairs of Shears"), I("mgm:horseshoe", "Horseshoe"), I("minecraft:bucket", "Bucket"),
             I("minecraft:lantern", "Lantern")],
            [I("mgm:fishing_hook", "Fishing Hook"), I("mgm:cooking_pot", "Cooking Pot"), I("minecraft:iron_sword", "Iron Sword"),
             I("mgm:baking_tray", "Baking Tray")],
            [I("mgm:silver_ingot", "Silver Ingot", f=[V, F, H]), I("mgm:silver_dagger", "Silver Dagger", f=[F, H]),
             I("mgm:wrought_candelabra", "Wrought Candelabra", f=[V]), I("mgm:wolfhead_brooch", "Wolf-Head Brooch", f=[W]),
             I("mgm:iron_lantern_post", "Iron Lantern Post")],
            [I("mgm:silver_sword", "Silver Sword", f=[H]), I("mgm:wolfsteel_axe", "Wolfsteel Axe", f=[W]),
             I("mgm:crimson_rapier", "Crimson Rapier", f=[V]), I("mgm:musket_barrel", "Musket Barrel"), I("mgm:gate_hinge", "Gate Hinge")],
            [I("mgm:masterwork_flintlock", "Masterwork Flintlock"), I("mgm:ceremonial_blade", "Ceremonial Blade"),
             I("mgm:starsilver_crossbow", "Starsilver Crossbow", f=[H]), I("mgm:moon_circle_torc", "Moon Circle Torc", f=[W]),
             I("mgm:court_chandelier", "Court Chandelier", f=[V])],
        ],
    },
    "needlework": {
        "name": "Needlework", "kind": "crafting", "objective": "stitch", "verb": "sew", "verb_past": "sewn",
        "workplace": "the sewing room", "home_village": "herding",
        "roles": {
            V: _roles(["tailor"], ["tailor"], ["master_of_revels"]),
            W: _roles(["tanner"], ["tailor", "tanner"], ["huntmaster"]),
            F: {"village": ["tailor", "shepherd"]},
            H: {"lodge": ["armourer", "quartermaster"]},
        },
        "bands": [
            [I("mgm:apron", "Apron"), I("mgm:linen_sack", "Linen Sack"), I("mgm:oven_mitt", "Pair of Oven Mitts", "Pairs of Oven Mitts")],
            [I("mgm:wool_cloak", "Wool Cloak"), I("mgm:leather_satchel", "Leather Satchel"), I("mgm:patchwork_quilt", "Patchwork Quilt"),
             I("mgm:picnic_blanket", "Picnic Blanket")],
            [I("mgm:velvet_cloth", "Bolt of Velvet", "Bolts of Velvet", f=[V]), I("mgm:fur_mantle", "Fur Mantle", f=[W]),
             I("mgm:hunter_coat", "Hunter's Coat", f=[H, F]), I("mgm:embroidered_shawl", "Embroidered Shawl")],
            [I("mgm:ball_gown", "Ball Gown", f=[V]), I("mgm:masquerade_mask", "Masquerade Mask", f=[V]),
             I("mgm:pack_cloak", "Pack Cloak", f=[W]), I("mgm:silverthread_gloves", "Pair of Silverthread Gloves", "Pairs of Silverthread Gloves", f=[H]),
             I("mgm:festival_dress", "Festival Dress", "Festival Dresses", f=[F])],
            [I("mgm:royal_gala_gown", "Royal Gala Gown", f=[V]), I("mgm:moonweave_cloak", "Moonweave Cloak", f=[W]),
             I("mgm:wedding_dress", "Wedding Dress", "Wedding Dresses"), I("mgm:master_hunter_longcoat", "Master Hunter's Longcoat", f=[H])],
        ],
    },
}

# Quantity per band for deliver/gather quests: (low, high) for cheap items; crafted items use smaller counts.
COUNTS_GATHER = [(8, 24), (8, 20), (6, 16), (4, 10), (2, 5)]
COUNTS_CRAFT = [(4, 12), (3, 8), (2, 6), (1, 4), (1, 2)]
# Big or one-off items are always asked for in small numbers.
SINGLE_ITEMS = {"minecraft:milk_bucket", "mgm:goat_milk", "minecraft:golden_apple", "mgm:prize_pumpkin", "mgm:ancient_heartwood",
                "mgm:tiered_celebration_cake", "mgm:erymanthian_boar_feast", "mgm:wedding_dress", "mgm:royal_gala_gown",
                "mgm:court_chandelier", "mgm:masterwork_flintlock", "mgm:ceremonial_blade", "mgm:moonweave_cloak",
                "mgm:master_hunter_longcoat", "mgm:ball_gown", "mgm:festival_dress", "mgm:royal_crimson_gateau",
                "mgm:starsilver_crossbow", "mgm:moon_circle_torc", "mgm:midnight_tasting_menu", "mgm:great_sturgeon",
                "mgm:golden_carp", "mgm:crimson_koi", "mgm:fenwater_pike", "mgm:abyssal_eel", "mgm:prize_fleece"}

# Faction-specific threats for "trouble" quests (in addition to the profession's own threat).
FACTION_THREATS = {
    V: [("mgm:rogue_werewolf", "rogue werewolf", "rogue werewolves"), ("mgm:feral_vampire", "feral vampire", "feral vampires")],
    W: [("mgm:feral_vampire", "feral vampire", "feral vampires"), ("mgm:rogue_werewolf", "packless rogue", "packless rogues")],
    F: [("mgm:rogue_werewolf", "rogue werewolf", "rogue werewolves"), ("mgm:feral_vampire", "feral vampire", "feral vampires"),
        ("minecraft:pillager", "bandit", "bandits")],
    H: [("mgm:feral_vampire", "feral vampire", "feral vampires"), ("mgm:rogue_werewolf", "rogue werewolf", "rogue werewolves")],
}

NUMBER_WORDS = {1: "One", 2: "Two", 3: "Three", 4: "Four", 5: "Five", 6: "Six", 7: "Seven", 8: "Eight", 9: "Nine",
                10: "Ten", 11: "Eleven", 12: "Twelve", 14: "Fourteen", 15: "Fifteen", 16: "Sixteen", 18: "Eighteen",
                20: "Twenty", 24: "Two Dozen"}
