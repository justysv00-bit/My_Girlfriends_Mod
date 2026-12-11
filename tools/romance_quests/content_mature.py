"""Mature (R-rated) romance layer, added 11 Dec 2026 at Justys's request.

Off by default. Shows only when the server turns on romance.mature AND every player involved has opted in
(per-player setting romance.mature, with a one-time 18+ confirmation). Mature content means: steamier
flirting and kisses, nights together that are clearly implied and cut away (no explicit scenes), consensual
blood-drinking as intimacy, stronger language, and darker, bloodier violence and themes. Consent is still
asked every time, and either person can stop at any moment with no penalty.
"""
from dsl import *  # noqa: F401,F403

M = {"config": ["romance.mature"], "player_setting": "romance.mature"}


def mq(id_, title_text, summary, giver, req, stages, endings=(), rewards=None, scope="solo", repeatable=None, tags=()):
    r = dict(M)
    r.update(req)
    quest(f"mature/{id_}", "couple" if scope == "couple" else "romance", title_text, summary, giver, r, stages, endings,
          rewards=rewards, scope=scope, repeatable=repeatable, tags=["mature"] + list(tags))


mq("stay_the_night", "Stay",
   "Beloved+: the first night together. Asked and answered on both sides; the scene cuts away at the bedroom door and picks up the next morning.",
   PARTNER, {"relationship": rel("beloved"), "not_memory": ["first_night"]},
   [S("evening", "The evening ran late. Neither of us wanted it to end. {They} kissed me at the door and didn't let go.",
      [interact("kiss", "Kiss {them} back", "kiss", target="giver", time={"window": "night"}),
       choice("ask", "\"Stay with me tonight?\"", [
           opt("yes", "\"Yes.\"", "door"),
           opt("not_yet", "\"Not tonight. But don't stop kissing me.\"", "end_not_yet"),
           opt("they_ask", "Let {them} ask instead", "their_answer")])], mode="all"),
    S("their_answer", "{They} pulled back just enough to look at me. \"Only if you want this as much as I do.\"",
      [choice("answer", "Your answer", [
          opt("yes", "\"I do.\"", "door"),
          opt("no", "\"Not yet.\"", "end_not_yet")])]),
    S("door", "The door closed behind us. (The scene fades to black.)",
      [custom("fade", "Fade to black", "fade_to_black", target="giver")], "morning"),
    S("morning", "Sunlight (or, for some of us, a very carefully closed curtain). {Their} hair is a disaster. So is mine. {They} {is} smiling into the pillow.",
      [interact("breakfast", "Breakfast in bed", "share_meal", target="giver")])],
   [E("end_not_yet", "\"Whenever you're ready,\" {they} said, and meant it. Nothing lost.", [aff(3)])],
   rewards=[aff(10), mem("first_night"), unlock("shared_bed_morning_scenes")],
   tags=["intimacy", "consent"])

mq("the_bite", "The Bite",
   "Vampire partner, Devoted+: drinking from the player as an act of trust and intimacy. Explicit consent, a word to stop, and a Restraint check. Replaces the chaste Shared Cup for mature players.",
   PARTNER, {"giver": {"species": "vampire"}, "relationship": rel("devoted")},
   [S("ask", "{They} {has} never asked. Tonight, with {their} lips at my throat, {they} whispered: \"I want to taste you. Only if you want it. Say 'dawn' and I stop, no matter what.\"",
      [choice("consent", "Do you let {them}?", [
          opt("yes", "Tilt your head back. \"Yes.\"", "bite"),
          opt("wrist", "\"Not my neck. My wrist.\"", "bite"),
          opt("no", "\"No. Just hold me.\"", "end_no")])]),
    S("bite", "A sharp sting, then warmth, then a rush that went all the way to my toes. {Their} hands shook.",
      [custom("restraint", "{Their} Restraint holds (or you say 'dawn')", "restraint_hold", target="giver", min_restraint=30, safeword=True)], "after"),
    S("after", "{They} pulled away, eyes blazing red and then slowly fading, and held me like something precious.",
      [interact("hold", "Lie together afterwards", "embrace", target="giver")])],
   [E("end_no", "\"Then I'll hold you,\" {they} said, and did, all night. Nothing lost.", [aff(5)])],
   rewards=[aff(12), badge("trusted_blood"), meter("restraint", 20), mem("the_bite")],
   repeatable={"cooldown_days": 7}, tags=["vampire_partner", "intimacy", "consent"])

mq("full_moon_fever", "Moon Fever",
   "Werewolf partner, Beloved+: the full moon runs hot. A wild night in the forest, implied and cut away, with consent first.",
   PARTNER, {"giver": {"species": "werewolf"}, "relationship": rel("beloved")},
   [S("moon", "Full moon. {They} {was} restless all day, eyes going gold, and finally said, low and rough: \"Come run with me. Just us.\"",
      [goto("forest", "Run into the deep forest together", {"near": "giver", "radius": 400}, time={"moon": "full", "window": "night"}),
       choice("consent", "{They} caught you against a tree, breathing hard. \"Tell me if this is too much.\"", [
           opt("yes", "\"It's not enough.\"", "fade"),
           opt("slow", "\"Slow down. Kiss me first.\"", "fade"),
           opt("no", "\"Let's just run.\"", "end_run")])], mode="all"),
    S("fade", "(The scene fades to black, somewhere under the pines.)",
      [custom("fade", "Fade to black", "fade_to_black", target="giver")], "dawn"),
    S("dawn", "Dawn. Pine needles everywhere. {They} {is} laughing at the leaves in my hair, and {they} {has} scratches on {their} back that {they}'ll insist are from the brambles.",
      [interact("home", "Walk home together", "walk_together", target="giver", time={"window": "dawn"})])],
   [E("end_run", "You ran until dawn instead. {They} howled for joy. Nothing lost.", [aff(5), mem("full_moon_run")])],
   rewards=[aff(10), meter("rage", -100), mem("moon_fever")],
   repeatable={"cooldown_days": 28}, tags=["werewolf_partner", "intimacy", "consent"])

mq("hot_springs", "Steam",
   "A hidden mountain hot spring for two (or for everyone, in an open relationship). Flirty, steamy, and teasing; anything further fades to black with consent.",
   PARTNER, {"relationship": rel("courting")},
   [S("find", "{They} found a hot spring up in the mountains. \"Bring a towel,\" {they} said. \"Or don't.\"",
      [goto("spring", "Climb to the hot spring", {"near": "giver", "radius": 1000, "spawn": f"{MOD}:feature/hot_spring"}),
       interact("soak", "Soak together", "swim_together", target="giver", time={"window": "night"}),
       choice("then", "The steam, the stars, {them}", [
           opt("tease", "Splash {them} and swim away", "end_tease"),
           opt("closer", "Move closer", "end_closer")])], mode="all")],
   [E("end_tease", "{They} chased you. You let {them} catch you.", [aff(6), mem("hot_springs", "here")]),
    E("end_closer", "(The steam hides the rest.)", [aff(8), mem("hot_springs", "here")])],
   repeatable={"cooldown_days": 7}, tags=["date", "flirting"])

mq("wedding_night", "The Wedding Night",
   "After any wedding: the wedding night. Implied, cut away, and as sweet or as wild as the couple's personalities.",
   PARTNER, {"flags": ["married"], "not_memory": ["wedding_night"]},
   [S("night", "The last guests finally left. {They} picked me up and carried me over the threshold, laughing, and kicked the door shut.",
      [custom("fade", "Fade to black", "fade_to_black", target="giver", time={"window": "night"})], "morning"),
    S("morning", "First morning married. Nobody is getting up any time soon.",
      [interact("stay", "Stay in bed till noon", "embrace", target="giver")])],
   rewards=[aff(10), mem("wedding_night")], tags=["marriage", "intimacy"])

mq("after_the_fight", "Still Breathing",
   "After a brutal, bloody battle side by side, the adrenaline turns into a desperate, messy kiss (and maybe more).",
   PARTNER, {"relationship": rel("courting"), "trigger": "survived_hard_battle_together"},
   [S("after", "Blood on my sleeves, some of it mine. {They} grabbed my face with shaking hands. \"I thought I'd lost you. Don't you ever do that to me again.\"",
      [choice("then", "What happens", [
          opt("kiss", "Kiss {them} like it's the last time", "end_kiss"),
          opt("more", "\"Take me home.\"", "end_home"),
          opt("tend", "Patch each other up first", "end_tend")])])],
   [E("end_kiss", "A kiss that tasted of iron and relief.", [aff(8), mem("still_breathing")]),
    E("end_home", "(You didn't make it to the bed. Fade to black.)", [aff(10), mem("still_breathing")]),
    E("end_tend", "You bandaged each other by the fire, and neither of you could stop touching.", [aff(8), mem("still_breathing")])],
   tags=["intimacy", "combat"])

mq("the_old_hunger", "The Old Hunger",
   "Dark: the partner shows you who they were at their worst: a vampire's old feeding grounds, or a werewolf's first kill site. Blood, guilt and a hard choice about the past.",
   PARTNER, {"giver": {"species": ["vampire", "werewolf"]}, "relationship": rel("devoted")},
   [S("confess", "\"You love me,\" {they} said. \"You should know what I've done.\" {They} took me to a ruined village. The bloodstains are a century old.",
      [goto("ruin", "Go to the ruined village", {"near": "giver", "radius": 1200, "spawn": f"{MOD}:ruin/massacre_village"}),
       interact("listen", "Hear all of it, even the worst parts", "deep_talk", target="giver")], "choice", mode="all"),
    S("choice", "{They} won't look at me. \"Do you still want me?\"",
      [choice("answer", "Your answer", [
          opt("forgive", "\"I love who you are now. That's who I'm choosing.\"", "end_forgive"),
          opt("atone", "\"Then let's make it right. Together.\"", "atone"),
          opt("leave", "\"I need time. Maybe a lot of it.\"", "end_time")])]),
    S("atone", "Descendants of that village still live nearby. We can help them, quietly.",
      [deliver("help", "Bring supplies to the descendants", f"#{MOD}:small_gifts", 5, npc={"spawned": "village_descendants", "distinct": 5}),
       custom("rebuild", "Rebuild the village shrine together", "build_together")], "end_atoned", mode="all")],
   [E("end_forgive", "{They} broke down in your arms.", [aff(15), meter("humanity", 20), mem("the_old_hunger")]),
    E("end_atoned", "Not forgiveness exactly. Something better.", [aff(15), meter("humanity", 30), rep("settlement", 10), mem("the_old_hunger")]),
    E("end_time", "{They} nodded. \"Take all the time you need.\"", [flag("needs_time")])],
   tags=["dark", "vampire_partner", "werewolf_partner"])

mq("drowning_sorrows", "Drowning Sorrows",
   "After a breakup: a very bad night at the tavern with friends, too much mead, a terrible singing incident, and a hangover. Mature alternative to Bake Yourself Better.",
   {"role": "tavern_keeper", "settlement": "player_home"}, {"player": {"heartbroken": True}},
   [S("drink", "My friends dragged me to the tavern. \"Tonight we drink to the idiot who let you go.\"",
      [deliver("mead", "Drink far too much mead", f"{MOD}:mead", 5, npc="self"),
       custom("sing", "Sing an extremely loud breakup song on a table", "tavern_performance")], "morning", mode="all"),
    S("morning", "I woke up in the tavern's hay loft with a goat. My head is splitting. My friends are cackling. I feel better, somehow.",
      [interact("breakfast", "Greasy breakfast with your friends", "share_meal", target={"relation": "player_friends"})])],
   rewards=[unlock("heartbreak_recovered"), mem("drowning_sorrows"), item(f"{MOD}:hangover_cure")],
   tags=["heartbreak", "humour"])

mq("tangled_sheets", "Tangled Sheets",
   "Open relationships, Devoted partners who are close with each other: a night with more than two people, only if every single person says yes. Implied and cut away.",
   PARTNER, {"flags": ["open_relationship", "partners_friends"], "relationship": rel("devoted"), "partners_min": 2},
   [S("ask", "A long dinner, a lot of wine, and a very loaded silence. Then one of them asked the question out loud.",
      [choice("vote", "Everyone has to say yes (any single no ends it, with no hard feelings)", [
          opt("yes", "(Everyone says yes)", "fade"),
          opt("no", "(Someone says no, or you do)", "end_no")], vote="unanimous_yes_else_first_no", voters="player_and_all_partners_present")]),
    S("fade", "(Fade to black.)",
      [custom("fade", "Fade to black", "fade_to_black", target="all_partners_present")], "morning"),
    S("morning", "A pile of limbs and stolen blankets. Someone is snoring. Someone else is making pancakes.",
      [interact("pancakes", "Pancakes for everyone", "share_meal", target="all_partners_present")])],
   [E("end_no", "Somebody said no, and everybody was fine with it. More wine, more talking.", [aff(3)])],
   rewards=[mem("tangled_sheets"), {"type": "affection_group", "group": "all_partners_present", "amount": 8}],
   tags=["open", "intimacy", "consent"])

mq("players_stay_the_night", "Stay (Two Players)",
   "Player couples: the same as Stay, with both players voting. Both must be opted in to Mature, and either can stop at any point.",
   GAME, {"partner": {"kind": "player"}, "relationship": rel("beloved", None, "partner"), "both_players": {"setting": "romance.mature"}},
   [S("ask", "It's late. Neither of us wants to go home.",
      [together("together", "Be at one of your homes together", radius=4),
       choice("vote", "Both players: stay the night?", [
           opt("yes", "Yes", "fade"),
           opt("no", "Not yet", "end_no")], vote="unanimous_yes_else_first_no")], mode="all"),
    S("fade", "(Fade to black.)",
      [custom("fade", "Fade to black", "fade_to_black", target="partner")])],
   [E("end_no", "Not yet. No hard feelings.", [])],
   rewards=[mem("first_night")], scope="couple", tags=["player_romance", "intimacy", "consent"])
