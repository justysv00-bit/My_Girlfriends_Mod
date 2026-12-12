"""Meet the Family (every kind of family), moving in, the Neutral Haven and the Peacemaker."""
from dsl import *  # noqa: F401,F403

FAMILY_END = [to_stage("devoted"), mem("met_the_family")]


def family(id_, title_text, summary, giver_req, stages, rewards=None, endings=(), extra_req=None, tags=()):
    req = {"giver": giver_req, "relationship": rel("beloved", "beloved")}
    req.update(extra_req or {})
    quest(f"family/{id_}", "romance", title_text, summary, PARTNER, req, stages, endings,
          rewards=FAMILY_END + (rewards or []) if not endings else rewards,
          tags=["family"] + list(tags))


family("vampire_house", "Meet the Family: The House Elder",
       "Vampire partner without noble rank: their house elder demands three trials (discretion, grace, courage).",
       {"species": "vampire", "rank": ["commoner", "courtier", "knight"]},
       [S("summons", "Their house elder wants to meet me. My partner says not to be nervous, then straightened my collar four times.",
          [goto("house", "Go to the house", {"settlement": "giver_home", "district": "noble_houses"}, time={"window": "night"}),
           talk("elder", "Meet the elder", npc={"role": "house_elder", "of": "giver"})], "trials", mode="all"),
        S("trials", "\"Three trials,\" the elder said. \"Discretion, grace, courage.\"",
          [custom("discretion", "Keep the house's secret under questioning", "court_interrogation"),
           interact("grace", "Dance the formal dance without a misstep", "formal_dance", target="giver"),
           collect("courage", "Retrieve the house relic from a feral nest", f"{MOD}:house_relic")], "verdict", mode="all"),
        S("verdict", "The elder looked at me for a long time. Then, very slightly, they smiled.",
          [deliver("relic", "Return the relic to the elder", f"{MOD}:house_relic", npc={"role": "house_elder", "of": "giver"})])],
       rewards=[rep("vampire", 10)], tags=["vampire_partner"])

family("werewolf_pack", "Meet the Family: The Pack",
       "Werewolf partner in a pack: the alpha tests loyalty (share a hunt, defend the den, share the pack fire).",
       {"species": "werewolf", "archetype": ["loyal_protector", "wild_heart"], "rank": ["commoner", "pack_member", "knight"]},
       [S("summons", "The pack wants to meet me. All of them. At once.",
          [goto("den", "Go to the den", {"settlement": "giver_home", "district": "den"}),
           talk("alpha", "Meet the alpha", npc={"role": "alpha", "of": "giver"})], "trials", mode="all"),
        S("trials", "The alpha doesn't care about speeches. They care about what I do.",
          [custom("hunt", "Share a hunt", "pack_hunt"),
           survive("defend", "Defend the den during a rogue attack", 180, location={"settlement": "giver_home", "district": "den"}),
           interact("fire", "Share a meal at the pack fire", "share_meal", target="giver", time={"window": "night"})], None, mode="all")],
       rewards=[rep("werewolf", 10)], tags=["werewolf_partner"])

for sp, cap, hall in (("vampire", "vampire", "throne_hall"), ("werewolf", "werewolf", "great_hall")):
    family(f"{sp}_lords_house", "Meet the Family: The Lord and Lady",
           f"Partner is the son or daughter of a {sp} lord and lady: the house must approve, with a political trial on top.",
           {"species": sp, "rank": "lords_child"},
           [S("summons", "Their parents rule this town. I'm having dinner with a lord and lady, and I'm told the soup is a test.",
              [goto("keep", "Attend dinner at the keep", {"settlement": "giver_home", "district": "keep"}),
               talk("lord", "Meet the lord", npc={"role": "lord", "of": "giver"}),
               talk("lady", "Meet the lady", npc={"role": "lady", "of": "giver"})], "politics", mode="all"),
            S("politics", "\"Love is lovely,\" said the lady. \"What will you bring this house?\"",
              [choice("offer", "What do you offer?", [
                  opt("deed", "Do the town a real service", "deed"),
                  opt("alliance", "Your good name with another settlement", "alliance"),
                  opt("honest", "\"Only myself. And I'll never stop trying to deserve them.\"", "deed")])]),
            S("deed", "The lord had a task in mind.",
              [custom("task", "Complete the lord's task (an intrigue quest in the town)", "lord_task", settlement="giver_home")], "end_approved"),
            S("alliance", "They want proof of friends in high places.",
              [repute("rep", "Be Honoured in any other settlement", "any_settlement", tier="honoured")], "end_approved")],
           endings=[E("end_approved", "The lord and lady gave their blessing.", FAMILY_END + [rep(sp, 15), title("Friend of the House")])],
           rewards=None, tags=[sp + "_partner", "nobility"])

family("vampire_royals", "Meet the Family: The Crimson Throne",
       "Court Heir partner: meet the King and Queen (not romanceable). Royal approval is a three-night ordeal of court politics.",
       {"species": "vampire", "rank": "royal_heir"},
       [S("summons", "An audience with the King and Queen. My partner's parents. The rulers of the night.",
          [goto("throne", "Enter the Throne Hall", {"settlement": "vampire_capital", "district": "throne_hall"}, time={"window": "night"}),
           talk("queen", "Be presented to the Queen", npc={"role": "queen", "settlement": "vampire_capital"}),
           talk("king", "Be presented to the King", npc={"role": "king", "settlement": "vampire_capital"})], "nights", mode="all"),
        S("nights", "Three nights. A banquet, a ball, and a question I won't see coming.",
          [custom("banquet", "Night one: survive the banquet's gossip", "court_etiquette"),
           interact("ball", "Night two: dance with the Queen (yes, really)", "formal_dance", target={"role": "queen"}),
           custom("question", "Night three: answer the King's question", "royal_question")], None, mode="all")],
       rewards=[rep("vampire", 25), title("Royal Consort-to-be")], tags=["vampire_partner", "royal"])

family("werewolf_royals", "Meet the Family: The Moonhold",
       "Royal heir of the werewolf kingdom: earn the High Alpha King and the Luna's blessing at the Moon Circle.",
       {"species": "werewolf", "rank": "royal_heir"},
       [S("summons", "The High Alpha King and the Luna will see me at the Moon Circle. My partner is pacing.",
          [goto("circle", "Go to the Moon Circle", {"settlement": "werewolf_capital", "district": "moon_circle"}),
           talk("king", "Greet the High Alpha King", npc={"role": "king", "settlement": "werewolf_capital"}),
           talk("luna", "Greet the Luna", npc={"role": "queen", "settlement": "werewolf_capital"})], "rites", mode="all"),
        S("rites", "The Luna said the moon decides who joins the royal den. The King said {they} decide{s}. They smiled at each other.",
          [custom("hunt", "Lead the royal hunt", "pack_hunt", scale="royal"),
           custom("rite", "Keep vigil in the Moon Circle until moonset", "moon_vigil", time={"moon": "full"}),
           deliver("feast", "Bring the full-moon pie to the feast", f"{MOD}:full_moon_pie", npc={"role": "queen"})], None, mode="all")],
       rewards=[rep("werewolf", 25), title("Royal Consort-to-be")], tags=["werewolf_partner", "royal"])

family("reluctant_alpha_elders", "Meet the Family: The Old Luna",
       "Reluctant Alpha partner (not a royal heir): {they} lead{s} the pack, so the test comes from the elders and {their} mother, the old Luna.",
       {"archetype": "reluctant_alpha", "rank": ["commoner", "pack_member", "knight"]},
       [S("summons", "{Their} mother led this pack beside {their} father for forty years. She asked to meet me alone.",
          [goto("lodge", "Go to her lodge", {"settlement": "giver_home", "district": "den"}),
           talk("luna", "Meet the old Luna", npc={"role": "elder", "of": "giver"})], "tests", mode="all"),
        S("tests", "\"{They} carr{ies} the whole pack,\" she said. \"Who carries {them}?\"",
          [custom("council", "Sit with the elders and answer their questions", "council_speech", audience="pack_elders"),
           bake("meal", "Cook a meal for the elders", f"#{MOD}:savoury_pies", 3),
           custom("care", "Take one of {their} duties for a day so {they} can rest", "pack_duty")], None, mode="all")],
       rewards=[rep("werewolf", 10)], tags=["werewolf_partner"])

family("lone_wolf_old_pack", "Meet the Family: The Pack {They} Left",
       "The Lone Wolf has no pack to meet. Face the pack {they} left, and choose whether {they} rejoin{s} or starts a new one with you.",
       {"archetype": "lone_wolf"},
       [S("go_back", "{They} want{s} to see {their} old pack. {They} {hasnt} in years. {They} say{s} {they} can only do it with me there.",
          [discover("den", "Find the old pack's den", {"structure": f"#{MOD}:pack_dens", "of": "giver_old_pack"}),
           talk("alpha", "Meet the old alpha", npc={"role": "alpha", "of": "giver_old_pack"})], "choose", mode="all"),
        S("choose", "The old alpha offered {them} a place again.",
          [choice("decide", "What does {they} do ({they} ask{s} what you think)?", [
              opt("rejoin", "Encourage {them} to rejoin", "end_rejoin"),
              opt("new", "\"We'll make our own pack.\"", "end_new")])])],
       endings=[E("end_rejoin", "{They} went home, and took you with {them}.", FAMILY_END + [rep("werewolf", 10)]),
                E("end_new", "A pack of two, for now.", FAMILY_END + [title("Pack of Two"), unlock("player_pack")])],
       tags=["werewolf_partner"])

family("across_the_border", "Meet the Family: The Enemy at the Table",
       "Cross-faction couples (player is the other species, or sworn to the other kingdom): the partner's family distrusts the player. Extra trial; the Peacemaker title skips it. (Hunter partners use family/the_hunters_lodge instead.)",
       {"faction_relation": "cross", "not_archetype": ["hunter"]},
       [S("cold", "Their family set a place for me at the far end of the table. Nobody passed me the salt.",
          [goto("home", "Attend the family dinner", {"settlement": "giver_home"}),
           talk("eldest", "Speak to the head of the family", npc={"role": "family_head", "of": "giver"})], "proof", mode="all"),
        S("proof", "\"Your people killed my brother,\" one of them said. Proving I'm not my people will take more than dinner.",
          [choice("how", "How do you prove yourself?", [
              opt("oath", "Swear an oath of peace in front of witnesses", "oath"),
              opt("deed", "Protect their family from a raid by your own side", "deed"),
              opt("title", "Show them the Peacemaker seal", "end_accepted", **{"if": {"title": "Peacemaker"}})])]),
        S("oath", "An oath at the border stone.",
          [goto("stone", "Go to the border stone", {"structure": f"#{MOD}:border_watchtowers", "nearest": True}),
           custom("oath", "Swear the oath", "peace_oath")], "end_accepted", mode="all"),
        S("deed", "A raid is coming from my own side. I'll stand with them.",
          [survive("raid", "Defend their home", 240, location={"settlement": "giver_home"}),
           kill("raiders", "Turn back the raiders without killing (subdue)", f"#{MOD}:raiders", 4)], "end_accepted", mode="all")],
       endings=[E("end_accepted", "Someone passed you the salt.", FAMILY_END + [flag("star_crossed")])],
       extra_req={}, tags=["cross_faction"])

family("meet_your_village", "Meet My People",
       "Reverse Meet the Family: a human player brings their supernatural partner home to their village. Optional (doesn't gate Devoted).",
       {"species": ["vampire", "werewolf"]},
       [S("visit", "My turn. I'm bringing them home to meet my village. The baker has already hidden the garlic. (Vampires don't actually mind garlic. Nobody believes me.)",
          [escort("bring", "Bring your partner to your home village", "giver", {"settlement": "player_home"}),
           talk("elder", "Introduce them to the village elder", npc={"role": "elder", "settlement": "player_home"}),
           custom("win", "Help them win over three nervous villagers", "village_charm", target="giver", count=3)], None, mode="all")],
       rewards=[aff(10), rep("settlement", 10), mem("met_my_people")],
       extra_req={"player": {"species": ["human"]}, "relationship": rel("beloved")}, tags=["human_player"])

quest("home/moving_in", "romance", "Two Keys",
      "Devoted: move in together. Choose your home, theirs, or build a new one. Unlocks shared chest and bed claim.",
      PARTNER, {"relationship": rel("devoted"), "not_flags": ["living_together"]},
      [S("ask", "They asked if I'd like to live together. I didn't even let them finish the question.",
         [choice("where", "Where will you live?", [
             opt("mine", "Your home", "move"),
             opt("theirs", "Their home", "move"),
             opt("new", "Build a new one together", "build")])]),
       S("build", "A new home, somewhere that's ours.",
         [custom("build", "Build your home together (any house with a bed, chest and door)", "build_together", blueprint="any_home")], "move"),
       S("move", "Boxes, chests, and arguments about where the bookshelf goes.",
         [interact("chest", "Set up the shared chest", "place_shared_chest"),
          interact("key", "Give them a key", "give_gift", target="giver", item=f"{MOD}:house_key")], None, mode="all")],
      rewards=[aff(8), flag("living_together"), unlock("shared_home"), mem("moved_in", "here")],
      tags=["home"])

# ------------------------------------------------------------------ kingdom-level
quest("kingdom/neutral_haven", "romance", "The Neutral Haven",
      "Friend+ with any supernatural NPC: keep the peace at the truce abbey where humans, vampires and werewolves study (7.2).",
      CANDIDATE, {"relationship": rel("friend"), "giver": {"species": ["vampire", "werewolf"]}},
      [S("arrive", "An abbey on a river border where all three peoples study under a truce. My friend brought me here.",
         [discover("haven", "Find the Neutral Haven", {"structure": f"#{MOD}:neutral_havens", "nearest": True}),
          talk("warden", "Meet the warden", npc={"role": "warden", "settlement": "neutral_haven"})], "keep_peace", mode="all"),
       S("keep_peace", "The truce is fragile. The warden has three jobs for me.",
         [escort("student", "Escort a student safely to the Haven", {"spawned": "haven_student"}, {"settlement": "neutral_haven"}),
          custom("dorm", "Settle the dormitory dispute", "dispute_resolution"),
          kill("smuggler", "Stop the silver smuggler", f"{MOD}:silver_smuggler")], None, mode="all")],
      rewards=[aff(8), rep("vampire", 5), rep("werewolf", 5), unlock("haven_safe_passage"), mem("neutral_haven")],
      tags=["kingdom"])

quest("kingdom/peacemaker", "story", "The Peacemaker",
      "Devoted+: the two kingdoms edge toward war over a stolen relic. Expose the cult framing both sides and broker a summit (7.8). Reward: the Peacemaker title.",
      PARTNER, {"relationship": rel("devoted"), "completed": [f"{MOD}:romance/kingdom/neutral_haven"]},
      [S("war_drums", "A sacred relic was stolen and each kingdom blames the other. My partner says war is days away.",
         [talk("partner", "Hear the news from your partner"),
          talk("steward", "Talk to the Royal Steward", npc={"role": "steward", "settlement": "vampire_capital"}),
          talk("beta", "Talk to the Pack Beta", npc={"role": "beta", "settlement": "werewolf_capital"})], "evidence", mode="all"),
       S("evidence", "Neither side did it. Someone wants them to fight.",
         [collect("clues", "Gather evidence from both raid sites", f"{MOD}:cult_evidence", 3),
          discover("shrine", "Find the cult shrine", {"structure": f"#{MOD}:cult_shrines", "nearest": True})], "expose", mode="all"),
       S("expose", "The cult has the relic.",
         [kill("cultists", "Defeat the cult leaders", f"#{MOD}:cult_leaders", 2),
          collect("relic", "Recover the relic", f"{MOD}:stolen_relic")], "summit", mode="all"),
       S("summit", "Both crowns at one table, at the Neutral Haven, because of us.",
         [goto("haven", "Bring both sides to the Haven", {"settlement": "neutral_haven"}),
          custom("summit", "Broker the summit", "peace_summit")], None, mode="all")],
      rewards=[title("Peacemaker"), flag("peacemaker"), rep("vampire", 30), rep("werewolf", 30), aff(15), mem("peacemaker")],
      tags=["kingdom", "cross_faction"])
