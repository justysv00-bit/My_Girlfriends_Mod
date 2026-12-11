"""Soulmate trials, bonds, transformation (every species combination) and marriage (every venue)."""
from dsl import *  # noqa: F401,F403

TRANSFORM_CFG = ["romance.transformation"]

for sp, gem, gem_text, danger in (
        ("vampire", f"{MOD}:bonded_blood_gem", "a blood-red gem on a fine chain", "cultists"),
        ("werewolf", f"{MOD}:bonded_moonstone", "a moonstone carved with their mark", "rogues")):
    quest(f"soulmate/trial_{sp}", "romance", "Soulmate Trial",
          f"Devoted -> Soulmate with a {sp} partner (7.9): a bonded keepsake, a separation, a rescue, a vow, and a clear consent prompt.",
          PARTNER, {"giver": {"species": sp}, "relationship": rel("devoted", "devoted")},
          [S("keepsake", f"They gave me {gem_text}. \"So you can always find me,\" they said.",
             [has("gem", "Wear the keepsake", gem)], "taken"),
           S("taken", f"They're gone. Taken by {danger} in the night. The keepsake is warm. It's pulling me somewhere.",
             [goto("follow", "Follow the keepsake (it grows warmer when you're close)", {"near": "giver", "radius": 1200, "spawn": f"{MOD}:encounter/captors_camp"}),
              kill("captors", "Defeat the captors", f"#{MOD}:{danger}", 6),
              interact("free", "Free your partner", "free_from_trap", target="giver")], "vow", mode="all"),
           S("vow", "Afterwards, in the quiet, they spoke their vow.",
             [interact("listen", "Listen to their vow", "deep_talk", target="giver"),
              choice("consent", "Become Soulmates?", [
                  opt("yes", "\"Yes. Always.\"", "end_soulmates"),
                  opt("not_yet", "\"Not yet. But I'm not going anywhere.\"", "end_not_yet")])], mode="all")],
          [E("end_soulmates", "You're Soulmates.", [to_stage("soulmate"), unlock("soulmate_abilities"), mem("soulmate_vow", "here")]),
           E("end_not_yet", "They smiled. \"Whenever you're ready.\" No affection lost.", [aff(5), flag("soulmate_offered")])],
          tags=["soulmate", sp + "_partner", "consent"])

quest("soulmate/ready_now", "romance", "Whenever You're Ready",
      "For players who said 'not yet' at the end of a Soulmate Trial: say yes whenever they're ready.",
      PARTNER, {"relationship": rel("devoted", "devoted"), "flags": ["soulmate_offered"]},
      [S("ready", "I said \"not yet\". I think I'm ready now.",
         [has("gem", "Wear their keepsake", f"#{MOD}:bonded_keepsakes"),
          choice("consent", "Become Soulmates?", [
              opt("yes", "\"Yes. Always.\"", "end_yes"),
              opt("not_yet", "Still not yet", "end_wait")])], mode="all")],
      [E("end_yes", "You're Soulmates.", [to_stage("soulmate"), unlock("soulmate_abilities"), mem("soulmate_vow", "here")]),
       E("end_wait", "Still no hurry.", [])],
      tags=["soulmate", "consent"])

quest("soulmate/heart_mark", "romance", "The Heart-Mark",
      "Werewolf Soulmates: the partner's mark appears on the player (pack protects them, rogues hesitate, partner can sense their direction). Strictly mutual.",
      PARTNER, {"giver": {"species": "werewolf"}, "relationship": rel("soulmate"), "not_flags": ["heart_mark"]},
      [S("ask", "They asked, shyly, if I'd wear their mark. The whole pack would know I'm family.",
         [choice("mark", "Wear the Heart-Mark?", [
             opt("yes", "\"I'd be honoured.\"", "ceremony"),
             opt("no", "\"I love you, but not yet.\"", "end_no")])]),
       S("ceremony", "A ceremony under the moon, with the whole pack howling.",
         [goto("circle", "Go to the pack's sacred place", {"settlement": "giver_home", "district": "moon_circle"}, time={"moon": "full", "window": "night"}),
          interact("mark", "Accept the mark", "receive_mark", target="giver")], "end_marked", mode="all")],
      [E("end_marked", "A glowing paw on your hand. Family.", [badge("heart_mark"), flag("heart_mark"), unlock("heart_mark"), mem("heart_mark", "here")]),
       E("end_no", "They nuzzled your hair. \"Whenever you like.\"", [])],
      tags=["soulmate", "werewolf_partner", "consent"])

quest("soulmate/the_shared_cup", "romance", "The Shared Cup",
      "Vampire Soulmates: the partner asks once, gently, to share the old bond ritual: one drop each in a cup of wine. Yes and no are both happy endings.",
      PARTNER, {"giver": {"species": "vampire"}, "relationship": rel("soulmate"), "not_completed": [f"{MOD}:romance/soulmate/the_shared_cup"]},
      [S("ask", "They told me about an old custom. A single drop from each of us, in one cup of wine, shared. They'll ask only once and will be happy either way.",
         [choice("cup", "Share the cup?", [
             opt("yes", "\"Yes.\"", "end_yes"),
             opt("no", "\"I'd rather not, but I love that you asked.\"", "end_no")])])],
      [E("end_yes", "You drank from the same cup. They've never looked happier.", [badge("shared_cup"), unlock("sense_partner"), mem("shared_cup", "here")]),
       E("end_no", "\"Then we won't,\" they said, and kissed your hand. Nothing lost.", [aff(5)])],
      tags=["soulmate", "vampire_partner", "consent"])

quest("soulmate/kindred_bond", "romance", "Same Blood, Same Moon",
      "Soulmates who are already the same species (vampire+vampire, werewolf+werewolf): no turning needed. A bonding rite in their own tradition instead.",
      PARTNER, {"relationship": rel("soulmate"), "giver": {"faction_relation": "same"}, "player": {"species": ["vampire", "werewolf"]}},
      [S("rite", "We're already the same. There's an old rite for couples like us.",
         [goto("place", "Go to your people's sacred place", {"settlement": "giver_faction_capital", "district": "rite_site"}),
          interact("rite", "Perform the rite together", "bond_rite", target="giver", time={"window": "night"})], None, mode="all")],
      rewards=[unlock("kindred_bond_ability"), mem("kindred_bond", "here")],
      tags=["soulmate", "same_faction"])

# ------------------------------------------------------------------ transformation
quest("turning/the_offer", "romance", "The Offer",
      "After Soulmate, a human player is offered transformation into the partner's species. Never automatic; staying human is a full, happy path.",
      PARTNER, {"relationship": rel("soulmate"), "player": {"species": ["human"]}, "config": TRANSFORM_CFG,
                "giver": {"species": ["vampire", "werewolf"]}},
      [S("talk", "They said there's something we have to talk about. Forever is a long time, and I'm only human.",
         [interact("talk", "Talk about the future", "deep_talk", target="giver"),
          choice("choose", "What do you want?", [
              opt("turn", "\"I want to become what you are.\"", "confirm"),
              opt("human", "\"I want to stay human, with you.\"", "end_human"),
              opt("not_yet", "\"Not yet. Ask me again someday.\"", "end_not_yet")])], mode="all"),
       S("confirm", "They held my face in their hands. \"There's no going back. Are you certain?\"",
         [choice("sure", "Second confirmation", [
             opt("yes", "\"I'm certain.\"", "end_turn"),
             opt("wait", "\"Let me think a little longer.\"", "end_not_yet")])])],
      [E("end_turn", "You chose to change.", [start_quest("romance/turning/royal_approval")]),
       E("end_human", "You chose a human life together.", [start_quest("romance/turning/mortal_heart")]),
       E("end_not_yet", "Nothing changes. They're happy just to have you.", [flag("turning_offered")])],
      tags=["turning", "consent", "human_player"])

quest("turning/royal_approval", "romance", "By Royal Leave",
      "Turning needs the crown's approval (kingdoms doc): petition the King and Queen of the partner's kingdom.",
      PARTNER, {"relationship": rel("soulmate"), "player": {"species": ["human"]}},
      [S("petition", "No one is turned without the crown's leave. We travel to the capital.",
         [goto("capital", "Travel to your partner's capital", {"settlement": "giver_faction_capital", "district": "throne_hall"}),
          talk("ruler", "Petition the crown", npc={"role": "king", "settlement": "giver_faction_capital"}),
          repute("rep", "Be at least Friendly with their kingdom", "giver_faction", tier="friendly")], None, mode="all")],
      rewards=[flag("turning_approved")],
      extra={"on_complete_branch": {"giver.species=vampire": f"{MOD}:romance/turning/vampire",
                                    "giver.species=werewolf": f"{MOD}:romance/turning/werewolf"}},
      tags=["turning", "royal"])

quest("turning/vampire", "romance", "The Long Night",
      "Vampire transformation: a ritual in the partner's ancestral crypt, three nights without ordinary food, and waking as a fledgling.",
      PARTNER, {"giver": {"species": "vampire"}, "flags": ["turning_approved"], "player": {"species": ["human"]}},
      [S("crypt", "Their family crypt, deep under the city. Candles, quiet, and their hand in mine.",
         [goto("crypt", "Descend to the ancestral crypt", {"settlement": "vampire_capital", "district": "crypts"}, time={"window": "night"}),
          choice("final", "Last chance to change your mind", [
              opt("go", "\"I'm ready.\"", "fast"),
              opt("stop", "\"Stop. I can't.\"", "end_stopped")])], mode="all"),
       S("fast", "Three nights without ordinary food. Everything smells wrong. They never leave my side.",
         [survive("fast", "Fast for three nights (no ordinary food)", 3600, rule="no_food"),
          interact("company", "Keep each other company", "sit_together", target="giver")], "wake", mode="all"),
       S("wake", "I woke up and the world was silver and sharp and full of heartbeats.",
         [custom("wake", "Wake as a fledgling", "transform_complete", species="vampire")], "end_turned")],
      [E("end_turned", "You're a vampire now.", [transform("vampire"), start_quest("romance/turning/fledgling_nights"), mem("the_long_night")]),
       E("end_stopped", "They stopped at once, and held you. \"Then we won't. Nothing has changed.\"", [aff(5)])],
      tags=["turning", "vampire_partner", "consent"])

quest("turning/werewolf", "romance", "Under the Full Moon",
      "Werewolf transformation: a bite given under the full moon at a sacred grove, the first wild shift, and the pack helping you learn control.",
      PARTNER, {"giver": {"species": "werewolf"}, "flags": ["turning_approved"], "player": {"species": ["human"]}},
      [S("grove", "The sacred grove under a full moon, the pack waiting quietly at the edge.",
         [goto("grove", "Go to the sacred grove", {"settlement": "werewolf_capital", "district": "sacred_grove"}, time={"moon": "full", "window": "night"}),
          choice("final", "Last chance to change your mind", [
              opt("go", "\"I'm ready.\"", "shift"),
              opt("stop", "\"Stop. I can't.\"", "end_stopped")])], mode="all"),
       S("shift", "A quick, gentle bite on the wrist. Then fire in my bones, and the moon was singing.",
         [custom("shift", "Survive the first wild shift (the pack keeps you safe)", "first_shift", species="werewolf")], "end_turned")],
      [E("end_turned", "You're a werewolf now.", [transform("werewolf"), start_quest("romance/turning/first_moon"), mem("under_the_full_moon")]),
       E("end_stopped", "They let go at once. \"Then we won't. Nothing has changed.\"", [aff(5)])],
      tags=["turning", "werewolf_partner", "consent"])

quest("turning/fledgling_nights", "romance", "Fledgling Nights",
      "Vampire tutorial chain with the partner: thirst, sunlight, restraint, and first flight with the bats.",
      PARTNER, {"player": {"species": ["vampire"], "max_species_level": 5}, "giver": {"species": "vampire"}},
      [S("thirst", "Lesson one: the thirst. They say it gets easier.",
         [deliver("bottle", "Drink from a blood bottle instead of a living thing", f"{MOD}:blood_bottle", npc="self"),
          custom("restraint", "Keep your own Restraint above 50 in a crowded market", "self_restraint", min_restraint=50)], "sun", mode="all"),
       S("sun", "Lesson two: the sun. Respect it.",
         [craft("charm", "Make (or receive) a sun charm", f"{MOD}:sun_charm"),
          survive("dawn", "Watch the dawn from the shade together", 120, time={"window": "dawn"})], "flight", mode="all"),
       S("flight", "Lesson three is the fun one.",
         [custom("bats", "Take your first flight in bat form", "species_ability_first_use", ability="bat_swarm")])],
      rewards=[xp(300), mem("fledgling_nights")], tags=["turning", "tutorial"])

quest("turning/first_moon", "romance", "First Moon",
      "Werewolf tutorial chain with the partner and pack: rage, moon phases, silver, and running together.",
      PARTNER, {"player": {"species": ["werewolf"], "max_species_level": 5}, "giver": {"species": "werewolf"}},
      [S("rage", "Lesson one: the rage. Breathe through it.",
         [custom("calm", "Shift back from quasi-beast form on purpose", "self_rage_control")], "silver"),
       S("silver", "Lesson two: silver. Know it, avoid it.",
         [talk("smith", "Learn the signs of silver from the pack smith", npc={"role": "smith", "settlement": "werewolf_capital"})], "run"),
       S("run", "Lesson three: run with me.",
         [interact("run", "Run through the forest together in wolf form", "run_together", target="giver", time={"moon": "full", "window": "night"})])],
      rewards=[xp(300), mem("first_moon")], tags=["turning", "tutorial"])

quest("turning/mortal_heart", "romance", "A Mortal Heart",
      "Staying human with a supernatural Soulmate is a complete path, not a lesser one. A sunlit promise and the Mortal Heart title.",
      PARTNER, {"relationship": rel("soulmate"), "player": {"species": ["human"]}},
      [S("promise", "\"Then I'll treasure every one of your days,\" they said. They wanted to make me a promise somewhere bright.",
         [goto("meadow", "Go somewhere sunlit together", {"near": "player", "radius": 400}, time={"window": "day"}),
          interact("promise", "Hear their promise", "deep_talk", target="giver")], None, mode="all")],
      rewards=[title("Mortal Heart"), aff(10), mem("a_mortal_heart", "here")],
      tags=["turning", "human_player"])

quest("turning/two_natures", "romance", "Two Natures",
      "Cross-species Soulmates (vampire player + werewolf partner, or the reverse). Neither can turn the other; learn to live with both natures.",
      PARTNER, {"relationship": rel("soulmate"), "giver": {"faction_relation": "cross"}, "player": {"species": ["vampire", "werewolf"]}},
      [S("problem", "Their kind and mine have hated each other for centuries. My blood makes their pack uneasy; their scent makes my court sneer.",
         [talk("talk", "Talk about how to make it work"),
          custom("compromise", "Agree on a home on neutral ground", "choose_home", options=["neutral_haven", "border", "new_build"])], "both", mode="all"),
       S("both", "We'll show both sides.",
         [goto("court", "Visit the vampire capital together", {"settlement": "vampire_capital"}),
          goto("moonhold", "Visit the werewolf capital together", {"settlement": "werewolf_capital"})], None, mode="all")],
      rewards=[title("Star-Crossed"), unlock("two_natures_ability"), mem("two_natures")],
      tags=["turning", "cross_faction"])

quest("turning/old_friends_new_fangs", "romance", "Old Friends, New Fangs",
      "After turning, the other faction sees the player as an enemy (Peacemaker softens it). Keep one friendship from the other side alive.",
      {"npc": "friend_from_other_faction"}, {"player": {"recently_transformed": True}},
      [S("cold", "My old friend from the other side wouldn't open the door. \"You're one of them now.\"",
         [talk("door", "Talk through the door"),
          deliver("gift", "Leave a gift they'll recognise from before", f"#{MOD}:small_gifts")], "meet", mode="all"),
       S("meet", "They agreed to meet on neutral ground.",
         [goto("haven", "Meet at the Neutral Haven", {"settlement": "neutral_haven"}),
          choice("words", "What do you say?", [
              opt("same", "\"I'm still me.\"", "end_friends"),
              opt("proof", "Show them, by keeping their secret one more time", "end_friends")])], mode="all")],
      [E("end_friends", "Still friends, across the line.", [to_stage("friend"), mem("old_friends")])],
      tags=["turning", "cross_faction"])

# ------------------------------------------------------------------ marriage
quest("marriage/proposal_player", "romance", "Will You?",
      "The player proposes to a Soulmate NPC with a crafted ring. Then plan the wedding.",
      PARTNER, {"relationship": rel("soulmate"), "not_flags": ["engaged", "married"], "player": {"can_marry": True}, "config": ["romance.marriage"]},
      [S("ring", "I need a ring. A good one.",
         [craft("ring", "Craft an engagement ring", f"#{MOD}:engagement_rings")], "where"),
       S("where", "Somewhere that matters.",
         [goto("place", "Bring them to a place from your Memory Book", {"memory": "any"}),
          choice("ask", "Ask", [
              opt("kneel", "Kneel and ask", "end_yes"),
              opt("lose_nerve", "Lose your nerve", "end_later")])], mode="all")],
      [E("end_yes", "They said yes before you finished asking.", [flag("engaged"), mem("proposal", "here"), start_quest("romance/marriage/plan_the_wedding")]),
       E("end_later", "Another day.", [])],
      tags=["marriage"])

quest("marriage/proposal_npc", "romance", "They Asked First",
      "A Soulmate NPC proposes to the player. 'Not yet' costs nothing.",
      PARTNER, {"relationship": rel("soulmate"), "not_flags": ["engaged", "married"], "config": ["romance.marriage"],
                "player": {"can_marry": True}, "trigger": "partner_proposes"},
      [S("ask", "They've been nervous all evening. Now they're kneeling.",
         [choice("answer", "Your answer", [
             opt("yes", "\"Yes!\"", "end_yes"),
             opt("not_yet", "\"I love you. Ask me again soon?\"", "end_not_yet")])])],
      [E("end_yes", "You're engaged.", [flag("engaged"), mem("proposal", "here"), start_quest("romance/marriage/plan_the_wedding")]),
       E("end_not_yet", "\"Soon, then,\" they said, and kissed you anyway.", [])],
      tags=["marriage", "consent"])

quest("marriage/plan_the_wedding", "romance", "Planning the Wedding",
      "Choose the venue. Options depend on species, rank and titles.",
      PARTNER, {"flags": ["engaged"]},
      [S("venue", "Where will we marry?",
         [choice("venue", "Choose a venue", [
             opt("court", "The Crimson Court's glowing garden", "end_court", **{"if": {"any": [{"giver_species": "vampire"}, {"player_species": "vampire"}]}}),
             opt("moon", "The Moon Circle under a full moon", "end_moon", **{"if": {"any": [{"giver_species": "werewolf"}, {"player_species": "werewolf"}]}}),
             opt("haven", "The Neutral Haven, so everyone can come", "end_haven"),
             opt("village", "My home village's little chapel", "end_village"),
             opt("royal", "A royal wedding in the capital", "end_royal", **{"if": {"giver_rank": "royal_heir"}}),
             opt("lodge", "The Hunters' lodge, under crossed silver blades", "end_lodge", **{"if": {"any": [{"giver_archetype": "hunter"}, {"player_guild": "hunters"}]}})])])],
      [E("end_court", "A night wedding in the Crimson Court.", [start_quest("romance/marriage/wedding_court")]),
       E("end_moon", "A wedding at the Moon Circle.", [start_quest("romance/marriage/wedding_moon_circle")]),
       E("end_haven", "A wedding at the Neutral Haven.", [start_quest("romance/marriage/wedding_haven")]),
       E("end_village", "A village wedding.", [start_quest("romance/marriage/wedding_village")]),
       E("end_royal", "A royal wedding.", [start_quest("romance/marriage/wedding_royal")]),
       E("end_lodge", "A wedding at the Hunters' lodge.", [start_quest("romance/marriage/wedding_lodge")])],
      tags=["marriage"])


def wedding(id_, title_text, summary, venue, prep, ceremony_text, ceremony_objs, extra_rewards=(), req_extra=None):
    req = {"flags": ["engaged"]}
    req.update(req_extra or {})
    quest(f"marriage/{id_}", "romance", title_text, summary, PARTNER, req,
          [S("prepare", "So much to do before the big day.", prep, "ceremony", mode="all"),
           S("ceremony", ceremony_text, ceremony_objs + [
               choice("vows", "Speak your vows", [
                   opt("i_do", "\"I do.\"", "end_married"),
                   opt("wait", "\"I can't, not today.\" (postpones, nothing lost)", "end_postponed")])], mode="all")],
          [E("end_married", "Married.", [marry(venue=venue), clear_flag("engaged"), flag("married"), title("Wed"), mem("wedding", "here"),
                                         item(f"{MOD}:wedding_ring")] + list(extra_rewards)),
           E("end_postponed", "Postponed, with love. You can try again whenever you're ready.", [])],
          tags=["marriage", "wedding"])


COMMON_PREP = [craft("arch", "Build a wedding arch", f"{MOD}:wedding_arch"),
               bake("cake", "Bake the wedding cake", f"{MOD}:wedding_cake"),
               talk("invite", "Invite guests (any friends, NPC or player)", npc={"relation": "player_friends"}, count=3)]

wedding("wedding_court", "A Night Wedding", "Night wedding in the Crimson Court's glowing garden.", "crimson_court",
        COMMON_PREP + [talk("officiant", "Ask the Master of Revels to officiate", npc={"role": "master_of_revels", "settlement": "vampire_capital"})],
        "Midnight. The garden glows. A string quartet plays the waltz from the music box.",
        [goto("garden", "Take your place in the glowing garden", {"settlement": "vampire_capital", "district": "glow_garden"}, time={"window": "midnight"})])
wedding("wedding_moon_circle", "Wed Under the Moon", "Werewolf wedding at the Moon Circle, the pack howling at the end.", "moon_circle",
        COMMON_PREP + [talk("seer", "Ask the Elder Seer to officiate", npc={"role": "seer", "settlement": "werewolf_capital"})],
        "The full moon is rising over the standing stones, and the whole pack is here.",
        [goto("circle", "Stand in the Moon Circle", {"settlement": "werewolf_capital", "district": "moon_circle"}, time={"moon": "full", "window": "night"})])
wedding("wedding_haven", "A Wedding for Everyone", "Wedding at the Neutral Haven: guests from both kingdoms under the truce. Great for cross-faction couples.", "neutral_haven",
        COMMON_PREP + [talk("warden", "Ask the warden to officiate", npc={"role": "warden", "settlement": "neutral_haven"})],
        "Vampires on one side, werewolves on the other, villagers in the middle, all on their best behaviour.",
        [goto("haven", "Take your place in the abbey garden", {"settlement": "neutral_haven"})],
        extra_rewards=[rep("vampire", 5), rep("werewolf", 5)])
wedding("wedding_village", "A Village Wedding", "A small, sweet wedding in the player's home village chapel.", "village_chapel",
        COMMON_PREP + [talk("elder", "Ask the village elder to officiate", npc={"role": "elder", "settlement": "player_home"})],
        "Wildflowers on every pew, the baker crying already, children throwing petals.",
        [goto("chapel", "Go to the village chapel", {"settlement": "player_home", "district": "chapel"})],
        extra_rewards=[rep("settlement", 10)])
wedding("wedding_royal", "A Royal Wedding", "Royal heir partner: a wedding in the capital, the King and Queen present. A server-wide event if enabled.", "royal",
        COMMON_PREP + [talk("rulers", "Receive the King and Queen's blessing", npc={"role": "queen", "settlement": "giver_faction_capital"}),
                       craft("attire", "Have royal wedding attire made", f"#{MOD}:formal_wear")],
        "Banners, bells, and a kingdom watching.",
        [goto("throne", "Walk the aisle in the throne hall", {"settlement": "giver_faction_capital", "district": "throne_hall"})],
        extra_rewards=[title("Royal Consort"), rep("giver_faction", 30)],
        req_extra={"giver": {"rank": "royal_heir"}})

wedding("wedding_lodge", "Crossed Blades", "Wedding at a Hunters' lodge for a Hunter partner (or a Hunter player): the guild forms an arch of silver blades.", "hunter_lodge",
        COMMON_PREP + [talk("captain", "Ask the Hunter captain to officiate", npc={"role": "hunter_captain", "settlement": "nearest_hunter_lodge"})],
        "The whole lodge in their best coats, blades raised into an arch, grinning like fools.",
        [goto("lodge", "Walk under the arch of blades", {"settlement": "nearest_hunter_lodge"})],
        extra_rewards=[rep("hunters", 10)])

quest("marriage/vow_renewal", "romance", "Say It Again",
      "Renew your vows after at least one anniversary, somewhere new.",
      PARTNER, {"flags": ["married"], "completed": [f"{MOD}:romance/anniversary/wedding"]},
      [S("plan", "I want to marry them all over again.",
         [goto("new_place", "Choose somewhere new and beautiful", {"near": "player", "radius": 1000}),
          bake("cake", "Bake a small cake for two", f"#{MOD}:desserts"),
          interact("vows", "Renew your vows", "deep_talk", target="giver")], None, mode="all")],
      rewards=[aff(8), mem("vow_renewal", "here")], repeatable={"cooldown_days": 192}, tags=["marriage"])
