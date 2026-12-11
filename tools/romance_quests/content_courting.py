"""Asking to court, the eight archetype courtships (Courting -> Beloved), 'firsts', and repeatable dates."""
from dsl import *  # noqa: F401,F403

NO_PARTNER = {"can_take_partner": True}  # single, or every current partner agreed to an open relationship and was told (see open/*)
AVAILABLE = {"available": True, "same_faction_as_partners": True}  # not taken by another player; with multiple partners, all must share one faction
RIVAL_GATE = {"any_of": [{"not_flags": ["rivalry_known"]}, {"flags": ["may_court"]}]}

quest("courting/ask_to_court", "romance", "May I Court You?",
      "The player asks a Confidant NPC to court. Handles the Not Good Enough trait (refuses the first time) and 'never mind' with no penalty.",
      CANDIDATE,
      {"player": NO_PARTNER, "giver": AVAILABLE, "relationship": rel("confidant", "confidant"),
       "not_flags": ["bitter_rival", "heartbreak"], **RIVAL_GATE},
      [S("prepare", "I've decided. I'm going to ask. I want it to be somewhere that matters, with something they love.",
         [deliver("gift", "Bring a gift they love", f"#{MOD}:loved_gifts", optional=True),
          goto("place", "Invite them somewhere special", {"memory": "favourite_place", "fallback": {"near": "giver", "radius": 200}})], "ask", mode="all"),
       S("ask", "My heart is pounding. Here goes.",
         [choice("ask", "Ask them", [
             opt("ask", "\"Would you let me court you?\"", "answer"),
             opt("never_mind", "Lose your nerve and talk about the weather", "end_later")])]),
       S("answer", "They went very still.",
         [choice("answer", "Their answer", [
             opt("yes", "(They say yes)", "end_yes", **{"if": {"not_giver_trait": "not_good_enough"}}),
             opt("unsure", "(They say you deserve someone better)", "end_not_good_enough", **{"if": {"giver_trait": "not_good_enough", "not_flags": ["asked_once"]}}),
             opt("yes_again", "(This time, they say yes)", "end_yes", **{"if": {"giver_trait": "not_good_enough", "flags": ["asked_once"]}})],
             resolved_by="game")])],
      [E("end_yes", "They said yes. You're courting.", [to_stage("courting"), mem("asked_to_court"), item(f"{MOD}:memory_book")]),
       E("end_not_good_enough", "They said you deserve better. They're wrong, and you can tell them so.", [flag("asked_once"), start_quest("romance/courting/you_are_enough")]),
       E("end_later", "Not today. Nothing lost.", [])],
      tags=["courting", "consent"])

quest("courting/you_are_enough", "romance", "You Are Enough",
      "Follow-up for the Not Good Enough trait: show them, gently, that they're worth it.",
      CANDIDATE,
      {"flags": ["asked_once"], "giver": {"trait": "not_good_enough"}, "relationship": rel("confidant", "confidant")},
      [S("show", "They think they're not good enough for me. Three small ways to prove otherwise.",
         [interact("compliment", "Pay them a sincere compliment, three days running", "compliment", target="giver", count=3),
          craft("letter", "Write them a letter about what you admire", f"{MOD}:love_letter"),
          deliver("give_letter", "Give them the letter", f"{MOD}:love_letter")], None, mode="all")],
      rewards=[aff(10), start_quest("romance/courting/ask_to_court")],
      tags=["courting", "trait"])


def courtship(arch, title_text, summary, stages):
    stages = stages + [S("moment", "The evening is ending, and they're standing very close.",
                         [choice("moment", "What happens next is up to you", [
                             opt("kiss", "Kiss them", "end_kiss"),
                             opt("embrace", "Hold them close", "end_embrace"),
                             opt("not_yet", "\"Not yet. But soon.\"", "end_not_yet")])])]
    quest(f"courtship/{arch}", "romance", title_text, summary, PARTNER,
          {"giver": {"archetype": arch}, "relationship": rel("courting", "courting"),
           "not_betrayed_days": 7},
          stages,
          [E("end_kiss", "Your first kiss.", [to_stage("beloved"), mem("first_kiss", "here"), flag("first_kiss_done")]),
           E("end_embrace", "They held you like they'd been waiting a long time.", [to_stage("beloved"), mem("first_embrace", "here")]),
           E("end_not_yet", "\"Soon,\" they agreed, smiling. No affection lost.", [flag("courtship_done")])],
          tags=["courtship", species_of(arch) + "_partner", arch])


courtship("restrained_aristocrat", "The Masquerade",
          "Attend a masquerade in the Crimson Court with the aristocrat and survive the court's judgement.",
          [S("invite", "An invitation sealed in crimson wax: a masquerade, and {they} want{s} me on {their} arm.",
             [craft("mask", "Make (or buy) a masquerade mask", f"#{MOD}:masks"),
              goto("court", "Arrive at the ballroom", {"settlement": "vampire_capital", "district": "ballroom"}, time={"window": "night"})], "judgement", mode="all"),
           S("judgement", "Every eye in the room is on the human (or the outsider) on {their} arm. Three courtiers have questions.",
             [custom("etiquette", "Answer the courtiers with grace", "court_etiquette", target="giver"),
              interact("dance", "Share the slow dance", "slow_dance", target="giver")], "balcony", mode="all"),
           S("balcony", "{They} led me away to the balcony over the glowing gardens.",
             [goto("balcony", "Step out onto the balcony", {"settlement": "vampire_capital", "district": "ballroom_balcony"})], "moment")])

courtship("charming_rogue", "The Heirloom Game",
          "Win back the family ring the rogue lost at cards years ago.",
          [S("story", "{They} lost {their} grandmother's ring in a card game decades ago. {They} laugh{s} about it. {They} shouldn't.",
             [talk("story", "Ask about the ring")], "game"),
           S("game", "The ring's current owner plays cards every night in the town tavern. I'm going to win it back.",
             [goto("tavern", "Find the card table", {"settlement": "giver_home", "district": "tavern"}, time={"window": "night"}),
              custom("cards", "Win the hand (fairly!)", "card_game", stakes=f"{MOD}:grandmothers_ring")], "return", mode="all"),
           S("return", "I have the ring. {They} {doesnt} know yet.",
             [deliver("ring", "Give {them} the ring", f"{MOD}:grandmothers_ring", time={"window": "night"})], "moment")])

courtship("melancholy_scholar", "A Taste {They} Remembers",
          "Recreate a cake the scholar remembers from {their} human years. {They} can't eat it, but {they} can smell it.",
          [S("memory", "{They} described a honey cake {their} mother made, three hundred years ago. {They} can't eat it now. {They} still dream{s} of the smell.",
             [talk("details", "Ask {them} every detail {they} remember{s}")], "bake"),
           S("bake", "Honey, spice, a little lemon. The old recipe is in the archive, if I can find it.",
             [collect("recipe", "Find the old recipe in the archive", f"{MOD}:recipe_note_honey_cake"),
              bake("cake", "Bake the honey cake", f"{MOD}:honey_cake")], "kitchen", mode="all"),
           S("kitchen", "The kitchen smells like a memory.",
             [deliver("cake", "Bring {them} into the kitchen and set the cake down", f"{MOD}:honey_cake")], "moment")])

courtship("court_heir", "The Winter Ball",
          "Accompany the court heir to the Winter Ball as their official guest, in front of the whole court.",
          [S("invite", "They asked me to the Winter Ball, openly, in front of everyone. The court is talking.",
             [deliver("jewel", "Give them a piece of jewellery", f"#{MOD}:jewellery"),
              craft("outfit", "Have formal clothes made", f"#{MOD}:formal_wear")], "ball", mode="all"),
           S("ball", "The ball. Music, candles, and a hundred people watching.",
             [goto("ball", "Arrive at the ballroom", {"settlement": "giver_home", "district": "ballroom"}, time={"window": "night"}),
              interact("dance", "Open the ball with them", "slow_dance", target="giver"),
              custom("gossip", "Rise above the gossip (dialogue)", "court_etiquette", target="giver")], "moment", mode="all")])

courtship("loyal_protector", "A Place at the Forest's Edge",
          "Build a cabin with the protector at the forest edge.",
          [S("idea", "\"Somewhere halfway between your world and mine,\" {they} said. A cabin at the edge of the forest.",
             [goto("site", "Choose the site together", {"near": "giver", "radius": 500, "biome_tag": "#minecraft:is_forest"})], "build"),
           S("build", "Logs, stone, glass, and a lot of work.",
             [collect("logs", "Gather logs", "#minecraft:logs", 64),
              collect("glass", "Gather glass", "minecraft:glass", 8),
              custom("build", "Build the cabin together", "build_together", target="giver", blueprint=f"{MOD}:forest_cabin")], "fire", mode="all"),
           S("fire", "The first fire in the new hearth.",
             [interact("fire", "Light the hearth together", "light_fire", target="giver")], "moment")])

courtship("wild_heart", "The Full-Moon Race",
          "Win the full-moon race against the wild heart's packmates.",
          [S("dare", "{Their} packmates dared me to run the full-moon race. {They} bet {their} favourite knife I'd win.",
             [talk("dare", "Accept the dare")], "train"),
           S("train", "I need to be faster, and I need to know the course.",
             [goto("course", "Walk the course", {"settlement": "giver_home", "district": "moon_circle"}),
              collect("boots", "Get some light boots", "#minecraft:foot_armor")], "race", mode="all"),
           S("race", "The moon is up. Everyone's watching.",
             [custom("race", "Win the race", "romance_race", time={"moon": "full", "window": "night"}, opponents="pack_members")], "moment")])

courtship("reluctant_alpha", "The Moot",
          "Speak for the reluctant alpha at the pack council when the elders question {their} choice of you.",
          [S("moot", "The pack elders have called a moot. They want to know why their alpha is courting me.",
             [goto("moot", "Go to the moot", {"settlement": "giver_home", "district": "great_hall"})], "speak"),
           S("speak", "{They} started to answer for me. I put my hand on {their} arm and stood up.",
             [custom("speech", "Speak to the elders yourself", "council_speech", audience="pack_elders"),
              craft("gift", "Give the pack a handmade gift", f"#{MOD}:handmade_gifts")], "after", mode="all"),
           S("after", "Afterwards {they} walked me home the long way.",
             [interact("walk", "Walk home together", "walk_together", target="giver", time={"window": "night"})], "moment")])

courtship("lone_wolf", "The Long Winter",
          "Wait out a blizzard with the lone wolf in {their} cabin. Patience, quiet company, and the moon.",
          [S("storm", "A blizzard rolled in while I was visiting. We're snowed in for days.",
             [goto("cabin", "Get to the cabin before the storm", {"settlement": "giver_home"}),
              collect("wood", "Bring in enough firewood", "#minecraft:logs", 24)], "snowed_in", mode="all"),
           S("snowed_in", "Days of snow. Stories, cards, soup, long comfortable silences.",
             [survive("wait", "Wait out the storm together", 900),
              interact("read", "Read aloud to {them}", "read_aloud", target="giver"),
              interact("talk", "Talk late into the night", "deep_talk", target="giver")], "clear", mode="all"),
           S("clear", "The storm broke at midnight. The moon came out over the snow.",
             [goto("porch", "Step out onto the porch", {"settlement": "giver_home"}, time={"window": "night"})], "moment")])

# ------------------------------------------------------------------ firsts
quest("firsts/first_hand_hold", "romance", "Fingers Laced",
      "The first time holding hands. Plays once per couple and is saved in the Memory Book.",
      PARTNER, {"relationship": rel("courting"), "not_memory": ["first_hand_hold"]},
      [S("walk", "We were walking home and our hands kept brushing.",
         [interact("walk", "Walk together", "walk_together", target="giver"),
          interact("hold", "Take their hand", "hold_hands", target="giver")], None, mode="all")],
      rewards=[aff(5), mem("first_hand_hold", "here")], tags=["first"])

quest("firsts/first_date", "romance", "Our First Date",
      "Plan the first proper date. The player picks the kind of date; each records its own memory.",
      PARTNER, {"relationship": rel("courting"), "not_memory": ["first_date"]},
      [S("plan", "Our first real date. I want it to be perfect, or at least not a disaster.",
         [choice("kind", "What kind of date?", [
             opt("picnic", "A picnic on a hill", "picnic"),
             opt("stars", "Stargazing", "stars"),
             opt("baking", "Baking together", "baking")])]),
       S("picnic", "Blanket, basket, view.",
         [interact("blanket", "Lay out the picnic blanket", "place_picnic_blanket"),
          interact("sit", "Sit together", "picnic_sit", target="giver")], None, mode="all"),
       S("stars", "A hill, a clear sky, and them.",
         [interact("stargaze", "Lie back and stargaze together", "stargaze", target="giver", time={"window": "night"})]),
       S("baking", "Flour everywhere. Mostly on them.",
         [bake("bake", "Bake something together", f"#{MOD}:desserts"),
          interact("share", "Share it", "share_meal", target="giver")], None, mode="all")],
      rewards=[aff(6), mem("first_date", "here")], tags=["first", "date"])

quest("firsts/first_kiss", "romance", "The First Kiss",
      "For couples who said 'not yet' at the end of their courtship: the kiss, whenever the player is ready.",
      PARTNER, {"relationship": rel("courting", "courting"), "flags": ["courtship_done"]},
      [S("ready", "I said \"not yet\". Now I think I'm ready.",
         [goto("place", "Take them somewhere that matters to you both", {"memory": "favourite_place", "fallback": {"near": "giver", "radius": 100}}),
          choice("kiss", "Are you ready?", [
              opt("yes", "Kiss them", "end_kiss"),
              opt("not_yet", "Not yet after all", "end_wait")])])],
      [E("end_kiss", "Your first kiss.", [to_stage("beloved"), mem("first_kiss", "here")]),
       E("end_wait", "They squeezed your hand. Still no hurry.", [])],
      tags=["first", "consent"])

quest("firsts/first_dance", "romance", "May I Have This Dance?",
      "The first slow dance, near any music source.",
      PARTNER, {"relationship": rel("courting"), "not_memory": ["first_dance"]},
      [S("music", "Someone's playing music. They held out their hand.",
         [goto("music", "Find music (a jukebox, a bard, a festival)", {"near_block_tag": f"#{MOD}:music_sources", "radius": 16}),
          interact("dance", "Dance together", "slow_dance", target="giver")], None, mode="all")],
      rewards=[aff(5), mem("first_dance", "here")], tags=["first"])

quest("firsts/love_letter", "romance", "A Letter for You",
      "The partner's first love letter arrives (by bat for vampires, on the doorstep for werewolves). Writing back is optional.",
      PARTNER, {"relationship": rel("beloved"), "not_memory": ["first_love_letter"]},
      [S("letter", "A letter, sealed with wax. It's from them.",
         [has("read", "Read the letter", f"{MOD}:love_letter_from_partner"),
          craft("reply", "Write a reply", f"{MOD}:love_letter", optional=True),
          deliver("send", "Send your reply", f"{MOD}:love_letter", optional=True)], None, mode="all")],
      rewards=[aff(4), mem("first_love_letter")], tags=["first"])


# ------------------------------------------------------------------ repeatable dates
def date(id_, title_text, summary, journal, objs, memory, species=None, min_stage="courting", tags=()):
    req = {"relationship": rel(min_stage)}
    if species:
        req["giver"] = {"species": species}
    quest(f"dates/{id_}", "romance", title_text, summary, PARTNER, req,
          [S("date", journal, objs, None, mode="all")],
          rewards=[aff(4), mem(memory, "here")],
          repeatable={"cooldown_days": 7},
          tags=["date"] + ([species + "_partner"] if species else []) + list(tags))


date("stargazing", "Under the Stars", "Stargazing on a grassy hill, special lines on new and full moons.",
     "Clear skies tonight. I know a hill.",
     [goto("hill", "Find a grassy hilltop", {"near": "player", "radius": 300, "biome_tag": "#minecraft:is_hill"}),
      interact("stargaze", "Lie back and watch the stars together", "stargaze", target="giver", time={"window": "night"})], "stargazing")
date("bake_together", "Flour on Your Nose", "Bake something together (ties into the baking system).",
     "Their idea: we bake something. My idea: we make a mess.",
     [bake("bake", "Bake a dessert together", f"#{MOD}:desserts"),
      interact("share", "Share it", "share_meal", target="giver")], "baked_together")
date("fishing_trip", "The One That Got Away", "A quiet fishing trip on a lake or river.",
     "A rod each, a quiet lake, and no hurry at all.",
     [goto("water", "Find a quiet spot by the water", {"near": "player", "radius": 300, "biome_tag": "#minecraft:is_river"}),
      collect("fish", "Catch some fish between you", "#minecraft:fishes", 4),
      interact("sit", "Sit on the bank together", "sit_together", target="giver")], "fishing_trip")
date("flower_field", "A Field of Flowers", "Pick flowers together; they make you a flower crown.",
     "They found a meadow full of flowers and wouldn't tell me why they were smiling.",
     [goto("meadow", "Go to the meadow", {"near": "player", "radius": 500, "biome": "minecraft:flower_forest"}),
      collect("flowers", "Pick flowers", "#minecraft:flowers", 8),
      interact("crown", "Let them make you a flower crown", "receive_gift", target="giver")], "flower_crown")
date("rainy_day", "Rainy Day In", "Stay in on a rainy day: books, tea, and a crackling fire.",
     "Rain all day. Good.",
     [interact("fire", "Light the fire", "light_fire", target="giver", weather="rain"),
      interact("read", "Read aloud to each other", "read_aloud", target="giver")], "rainy_day")
date("snow_day", "Snowball Ambush", "A snowball fight in a snowy biome. Werewolf partners keep you warm.",
     "Snow everywhere. I have a plan, and it involves a lot of snowballs.",
     [goto("snow", "Go somewhere snowy", {"near": "player", "radius": 600, "biome_tag": "#minecraft:spawns_snow_foxes"}),
      interact("snowball", "Hit them with snowballs", "throw_snowball", target="giver", count=5),
      interact("warm", "Warm up together afterwards", "embrace", target="giver")], "snowball_fight")
date("market_day", "Market Day", "Wander a town market together and buy each other something small.",
     "Market day in town. We each have five emeralds and one rule: buy something for the other.",
     [goto("market", "Go to a market", {"settlement": "nearest_any", "district": "market"}),
      deliver("gift", "Buy them a little gift", f"#{MOD}:small_gifts")], "market_day")
date("moonlit_balcony", "Moonlit Balcony", "Late-night talks on a balcony. Vampire flavour.",
     "They asked me to their balcony after midnight. They had two chairs and a blanket waiting.",
     [goto("balcony", "Meet them on their balcony", {"settlement": "giver_home", "district": "residence"}, time={"window": "midnight"}),
      interact("talk", "Talk until the stars fade", "deep_talk", target="giver")], "moonlit_balcony", species="vampire")
date("carriage_ride", "A Carriage Between Estates", "A carriage ride through the night between vampire estates.",
     "A black carriage pulled by black horses, and they're waiting inside with a blanket.",
     [interact("ride", "Ride the carriage together", "carriage_ride", target="giver", time={"window": "night"}),
      goto("estate", "Arrive at the estate", {"structure": f"#{MOD}:vampire_estates", "nearest": True})], "carriage_ride", species="vampire")
date("glow_garden", "The Garden That Glows", "The partner shows you their glowing underground garden.",
     "They want to show me something they've never shown anyone.",
     [goto("garden", "Follow them below ground", {"settlement": "giver_home", "district": "glow_garden"}),
      interact("walk", "Walk among the glowing flowers", "walk_together", target="giver")], "glow_garden", species="vampire")
date("night_opera", "A Night at the Opera", "A performance in the capital's theatre, then a late supper they won't eat.",
     "Two tickets to the opera, the good seats, and a supper afterwards that only I will eat.",
     [goto("theatre", "Attend the performance", {"settlement": "vampire_capital", "district": "theatre"}, time={"window": "night"}),
      interact("supper", "Late supper (you eat, they watch fondly)", "share_meal", target="giver")], "night_opera", species="vampire")
date("full_moon_run", "Run With Me", "Ride the wolf-form partner through the forest on the full moon.",
     "Full moon. They shifted, nudged me with their nose, and lowered their shoulders for me to climb on.",
     [interact("ride", "Ride through the forest", "ride_partner", target="giver", time={"moon": "full", "window": "night"}),
      goto("cliff", "Reach the cliff above the valley", {"near": "giver", "radius": 600})], "full_moon_run", species="werewolf")
date("howling_contest", "Howling Contest", "A ridiculous howling contest with the partner and the pack.",
     "The pack is holding a howling contest. I am going to be terrible at this.",
     [interact("howl", "Howl your heart out", "howl", target="giver", time={"window": "night"}),
      talk("judge", "Hear the judges' verdict", npc={"role": "pack_member", "settlement": "giver_home"})], "howling_contest", species="werewolf")
date("campfire_stories", "Campfire Stories", "Stories with the pack around the fire.",
     "The pack fire is burning, and it's story night.",
     [goto("fire", "Join the pack fire", {"settlement": "giver_home", "district": "pack_fire"}, time={"window": "night"}),
      interact("story", "Tell a story of your own", "tell_story", target="giver")], "campfire_stories", species="werewolf")
date("carved_keepsake", "Carved for You", "The partner carves you a little wooden keepsake while you keep them company.",
     "They've been whittling something and hiding it whenever I come near.",
     [interact("sit", "Keep them company while they carve", "sit_together", target="giver"),
      has("gift", "Receive the carving", f"{MOD}:carved_wooden_wolf")], "carved_keepsake", species="werewolf")
date("swim_at_the_falls", "The Waterfall Pool", "A swim at a hidden waterfall pool the partner found while running.",
     "They found a waterfall pool on one of their runs. Bring a towel, they said.",
     [goto("falls", "Find the waterfall pool", {"near": "giver", "radius": 800, "spawn": f"{MOD}:feature/waterfall_pool"}),
      interact("swim", "Swim together", "swim_together", target="giver")], "waterfall_pool", species="werewolf")
