"""Human love interests (added 11 Dec 2026 at Justys's request): the Hunter, the Village Healer,
the Wandering Bard and the Guard Captain. Hunters belong to the Hunters faction; the others are free
villagers. A vampire or werewolf player courting a Hunter counts as cross faction."""
from dsl import *  # noqa: F401,F403
from content_build_up import first_favour
from content_courting import courtship, date

H = {"species": "human"}
NON_HUNTER = {"species": "human", "archetype": ["village_healer", "wandering_bard", "guard_captain"]}
SUPER = {"species": ["vampire", "werewolf"]}

# ------------------------------------------------------------------ meetings
quest("meet/across_the_tavern", "romance", "Across a Crowded Tavern",
      "Human player meets a human love interest. No secrets, no fangs: just a full tavern and one free seat.",
      CANDIDATE, {"player": {"species": ["human"]}, "giver": H, "relationship": rel("stranger", "curious")},
      [S("seat", "The tavern is packed. The only free seat is across from someone who looks up and smiles.",
         [goto("tavern", "Go to the tavern in the evening", {"settlement": "giver_home", "district": "tavern"}, time={"window": "dusk"}),
          talk("ask", "Ask if the seat's taken")], "talk", mode="all"),
       S("talk", "We talked until the keeper started stacking chairs.",
         [choice("end", "How do you say goodnight?", [
             opt("again", "\"Same table tomorrow?\"", "end_again"),
             opt("walk", "Offer to walk them home", "end_walk"),
             opt("joke", "Steal the last bread roll and run", "end_joke")])])],
      [E("end_again", "Same table tomorrow.", [aff(8), mem("first_meeting", "here")]),
       E("end_walk", "You walked them home the long way.", [aff(10), mem("first_meeting", "here")]),
       E("end_joke", "They chased you halfway down the street, laughing.", [aff(8), flag("banter"), mem("first_meeting", "here")])],
      rewards=[to_stage("curious")], tags=["meet", "human_partner", "human_player"])

quest("meet/the_hunter_and_the_hunted", "romance", "The Hunter and the Hunted",
      "A vampire or werewolf player meets a Hunter, who has a crossbow aimed at them. Prove you aren't the monster on their contract.",
      CANDIDATE, {"player": SUPER, "giver": {"archetype": "hunter"}, "relationship": rel("rival", "stranger")},
      [S("aimed", "A crossbow bolt in the tree an inch from my head, and a calm voice: \"Don't move. Let's see what you are.\"",
         [choice("react", "What do you do?", [
             opt("hands", "Raise your hands and stay very still", "prove"),
             opt("talk", "\"If I were what you're hunting, you'd already be in trouble.\"", "prove"),
             opt("run", "Run", "end_ran")])]),
       S("prove", "\"There's a feral loose in these woods,\" they said. \"If it isn't you, help me find it.\"",
         [goto("lair", "Track the feral together", {"near": "giver", "radius": 500, "spawn": f"{MOD}:encounter/fallen_lair"}),
          kill("feral", "Bring it down together", f"#{MOD}:ferals")], "after", mode="all"),
       S("after", "They lowered the crossbow for good. \"You're not what I expected.\"",
         [choice("reply", "Reply", [
             opt("same", "\"Neither are you.\"", "end_respect"),
             opt("tease", "\"You still owe me an apology for the bolt.\"", "end_banter")])])],
      [E("end_respect", "A Hunter who doesn't hate you. Rare.", [to_stage("stranger"), flag("respect"), mem("first_meeting", "here")]),
       E("end_banter", "They apologised, badly. You laughed.", [to_stage("stranger"), flag("respect"), flag("banter"), mem("first_meeting", "here")]),
       E("end_ran", "You got away. They wrote your description in their bestiary.", [flag("rivalry_known")])],
      tags=["meet", "human_partner", "hunters", "cross_faction"])

quest("meet/a_secret_of_my_own", "romance", "A Secret of My Own",
      "The reveal in reverse: a vampire or werewolf player has a human love interest who doesn't know what the player is.",
      CANDIDATE, {"player": SUPER, "giver": NON_HUNTER, "relationship": rel("friend", "friend")},
      [S("close", "They're becoming important to me, and they still don't know what I am.",
         [choice("how", "How do they find out?", [
             opt("tell", "Tell them yourself, somewhere safe", "tell"),
             opt("caught", "Keep hiding it (they'll notice something eventually)", "caught")])]),
       S("tell", "I asked them to sit down. My hands were shaking.",
         [goto("safe", "Take them somewhere quiet", {"near": "giver", "radius": 100}),
          interact("tell", "Tell them the truth", "deep_talk", target="giver")], "end_told", mode="all"),
       S("caught", "They saw me shift (or saw my eyes in the dark). Now they're the one asking questions.",
         [custom("caught", "Be seen using a species ability near them", "seen_by_giver"),
          talk("explain", "Explain")], "end_caught", mode="all")],
      [E("end_told", "\"Thank you for trusting me,\" they said, and took your hand.", [to_stage("confidant"), mem("the_reveal", "here")]),
       E("end_caught", "It took them a few days. Then they came back with a hundred questions.", [to_stage("confidant"), aff(-5), mem("the_reveal")])],
      tags=["reveal", "human_partner", "vampire_player", "werewolf_player"])

# ------------------------------------------------------------------ first favours
first_favour("hunter", "Mind the Toxicity",
             "Help the Hunter gather alchemy ingredients for the potions that keep them sharp.",
             [S("ask", "They need rare ingredients for their potions and their usual supplier vanished.",
                [talk("ask", "Offer to help")], "gather"),
              S("gather", "Nightshade, ghoul-bloom and a lot of patience.",
                [collect("herbs", "Gather rare herbs", f"#{MOD}:rare_herbs", 4),
                 kill("drowner", "Clear the creatures guarding the marsh", f"#{MOD}:marsh_monsters", 3)], "brew", mode="all"),
              S("brew", "They let me watch them brew. Nobody watches a Hunter brew.",
                [deliver("herbs", "Hand them the herbs", f"#{MOD}:rare_herbs", 4),
                 interact("watch", "Keep them company at the alchemy table", "sit_together", target="giver")], None, mode="all")])

first_favour("village_healer", "The Long Night Shift",
             "Help the healer through a busy night of patients.",
             [S("ask", "Half the village has a cough and the healer hasn't slept. I rolled up my sleeves.",
                [talk("ask", "Offer to help")], "work"),
              S("work", "Boil water, fetch honey, hold hands, don't faint.",
                [collect("honey", "Bring honey bottles", "minecraft:honey_bottle", 4),
                 bake("broth", "Make a big pot of broth", f"#{MOD}:soups", 3),
                 deliver("patients", "Bring broth to the patients", f"#{MOD}:soups", 3, npc={"relation": "sick_villagers", "distinct": 3})], "dawn", mode="all"),
              S("dawn", "At dawn they fell asleep on my shoulder mid-sentence.",
                [interact("sit", "Let them sleep", "sit_together", target="giver", time={"window": "dawn"})])])

first_favour("wandering_bard", "The Missing Lute String",
             "The bard snapped a string the night before a big performance. Find a replacement, then cheer loudest.",
             [S("ask", "A broken string, a full tavern tomorrow, and a bard on the edge of panic.",
                [talk("ask", "Offer to help")], "string"),
              S("string", "Spider silk, says the luthier, spun just so.",
                [collect("silk", "Gather string", "minecraft:string", 6),
                 talk("luthier", "Have the luthier make a lute string", npc={"role": "tinker", "settlement": "nearest_human"})], "show", mode="all"),
              S("show", "The show. They're nervous. I'm in the front row.",
                [goto("tavern", "Attend the performance", {"settlement": "giver_home", "district": "tavern"}, time={"window": "night"}),
                 interact("cheer", "Cheer the loudest", "compliment", target="giver")], None, mode="all")])

first_favour("guard_captain", "Night Watch",
             "Stand a night watch on the village wall with the captain after a run of thefts.",
             [S("ask", "Thefts in the village, and the captain is short of guards. I volunteered.",
                [talk("ask", "Volunteer for the watch")], "watch"),
              S("watch", "A cold wall, a long night, and a lot of talking to stay awake.",
                [survive("watch", "Stand watch until dawn", 900, time={"window": "night"}),
                 kill("thief", "Catch the thief (without hurting them)", f"{MOD}:village_thief")], "dawn", mode="all"),
              S("dawn", "The thief was a hungry kid. The captain bought them breakfast instead of locking them up.",
                [interact("breakfast", "Share breakfast with them both", "share_meal", target="giver")])])

# ------------------------------------------------------------------ courtships
courtship("hunter", "The Contract for Two",
          "Take a dangerous contract together, then patch each other up by the fire afterwards.",
          [S("contract", "They took a contract on a beast nobody's survived, and asked me to come. That's how Hunters say \"I trust you\".",
             [talk("board", "Read the contract", npc={"board": "hunters"}),
              craft("oil", "Prepare blade oil and potions", f"{MOD}:blade_oil")], "hunt", mode="all"),
           S("hunt", "Back to back in the dark.",
             [kill("beast", "Bring down the beast together", f"#{MOD}:contract_beasts"),
              together("close", "Stay within reach of each other", radius=10)], "fire", mode="all"),
           S("fire", "Afterwards, by the fire, they cleaned the cut on my arm very carefully.",
             [interact("patch", "Patch each other up", "tend_wounds", target="giver", time={"window": "night"})], "moment")])

courtship("village_healer", "The Garden of Everything",
          "Help the healer plant a herb garden that grows every remedy they know, then share supper in it.",
          [S("dream", "They've always wanted a garden with every healing plant in the world in it.",
             [collect("seeds", "Gather seeds and herbs from three biomes", f"#{MOD}:healing_herbs", 9),
              custom("plant", "Plant the garden together", "build_together", target="giver", blueprint=f"{MOD}:herb_garden")], "supper", mode="all"),
           S("supper", "Supper in the new garden as the sun goes down. Bees, lavender, them.",
             [interact("picnic", "Eat together among the herbs", "picnic_sit", target="giver", time={"window": "sunset"})], "moment")])

courtship("wandering_bard", "The Song You Wrote",
          "The bard asks you to help write a song, then plays it in a packed tavern and won't say who it's about.",
          [S("write", "They're stuck on a song. They want my help. They won't say who it's about.",
             [interact("write", "Write verses together", "write_page", target="giver"),
              collect("disc", "Find a music disc for inspiration", "#minecraft:creeper_drop_music_discs", optional=True)], "play", mode="all"),
           S("play", "Packed tavern. They looked right at me for the whole last verse.",
             [goto("tavern", "Go to the performance", {"settlement": "giver_home", "district": "tavern"}, time={"window": "night"}),
              interact("listen", "Listen to the song", "serenade", target="giver")], "moment", mode="all")])

courtship("guard_captain", "The Festival Dance",
          "The captain is off duty for once, at the village festival, and has been practising the dance in secret.",
          [S("festival", "Village festival. The captain is off duty and terribly nervous about it.",
             [goto("square", "Go to the festival", {"settlement": "giver_home", "district": "square"}),
              bake("pie", "Enter a pie in the baking contest", f"#{MOD}:desserts")], "dance", mode="all"),
           S("dance", "They asked me to dance. Turns out they've been practising.",
             [interact("dance", "Dance in the square", "slow_dance", target="giver", time={"window": "night"})], "moment")])

# ------------------------------------------------------------------ arcs
ARCS = {
    "hunter": [
        ("What the Potions Cost", "They showed me the scars the mutations left. \"We pay for our strength,\" they said.",
         [interact("listen", "Listen", "deep_talk", target="giver", time={"window": "night"})], "They told you what becoming a Hunter cost.", "what_the_potions_cost"),
        ("Not Every Monster", "A contract on a vampire who's done nothing wrong. They're hesitating, for the first time.",
         [talk("target", "Meet the 'monster' together", npc={"spawned": "innocent_target"}),
          custom("evidence", "Find proof they're innocent", "bestiary_evidence", target={"spawned": "innocent_target"})], "They tore up an unjust contract.", "not_every_monster"),
        ("Hanging Up the Crossbow", "One day they'll stop hunting. They want to know what that life could look like.",
         [goto("home", "Look at a quiet place to live", {"near": "player_home", "radius": 300}),
          interact("talk", "Talk about the future", "deep_talk", target="giver")], "They imagined a life after the hunt, with you in it.", "hanging_up_the_crossbow"),
    ],
    "village_healer": [
        ("The One I Couldn't Save", "They lost a patient years ago and still visit the grave.",
         [goto("grave", "Go with them to the grave", {"settlement": "giver_home", "district": "graveyard"}),
          collect("flowers", "Bring flowers", "#minecraft:flowers", 3)], "They told you about the patient they lost.", "the_one_i_couldnt_save"),
        ("Healer, Heal Yourself", "They never rest. I'm making them.",
         [survive("rest", "Keep them from working for a whole day", 1200),
          interact("read", "Read to them while they rest", "read_aloud", target="giver")], "They rested, for once.", "healer_heal_yourself"),
        ("The Apprentice", "They've taken an apprentice, so the village will never be without a healer.",
         [talk("apprentice", "Meet the apprentice", npc={"spawned": "healer_apprentice"}),
          collect("herbs", "Gather herbs for the first lesson", f"#{MOD}:healing_herbs", 5)], "They're passing on what they know.", "the_apprentice"),
    ],
    "wandering_bard": [
        ("The Song They Never Finish", "There's one song they always stop halfway through.",
         [interact("listen", "Ask them to play it", "serenade", target="giver", time={"window": "night"})], "They told you why that song has no ending.", "the_unfinished_song"),
        ("A Reason to Stay", "Spring is coming, and spring is when they always leave.",
         [interact("talk", "Ask them what they want", "deep_talk", target="giver"),
          goto("walk", "Walk the road out of town with them", {"near": "giver", "radius": 300})], "They decided to stay a little longer.", "a_reason_to_stay"),
        ("The Last Verse", "They finished the song. The ending is about coming home.",
         [goto("tavern", "Hear it played", {"settlement": "giver_home", "district": "tavern"}, time={"window": "night"})], "The song has an ending now.", "the_last_verse"),
    ],
    "guard_captain": [
        ("The Weight of the Badge", "They became captain after the old captain died in a raid. They think they're not good enough.",
         [interact("listen", "Listen", "deep_talk", target="giver")], "They told you about the old captain.", "the_weight_of_the_badge"),
        ("Training the Recruits", "Three new recruits, all hopeless. They asked for my help.",
         [custom("train", "Help drill the recruits", "pack_training", target="giver")], "The recruits passed. So did the captain's nerves.", "training_the_recruits"),
        ("Off Duty", "For the first time in years they took a whole week off. They don't know what to do with their hands.",
         [goto("trip", "Take them somewhere far from the village", {"near": "player", "radius": 1500}),
          interact("relax", "Make them relax", "sit_together", target="giver")], "They learned how to be off duty.", "off_duty"),
    ],
}
ARC_STAGES = ["confidant", "beloved", "devoted"]
for arch, beats in ARCS.items():
    for i, (t, journal, objs, outcome, memory) in enumerate(beats, 1):
        quest(f"arc/{arch}_{i}", "romance", t,
              f"Personal growth beat {i} of 3 for the {arch.replace('_', ' ')} archetype.",
              PARTNER if i > 1 else CANDIDATE,
              {"giver": {"archetype": arch}, "relationship": rel(ARC_STAGES[i - 1]),
               **({"completed": [f"{MOD}:romance/arc/{arch}_{i-1}"]} if i > 1 else {})},
              [S("beat", journal, objs, "end", mode="all"),
               S("end", outcome, [talk("close", "Spend a quiet moment together")])],
              rewards=[aff(8), mem(memory), badge(f"arc_{i}")],
              tags=["arc", "human_partner", arch])

# ------------------------------------------------------------------ families
quest("family/village_family", "romance", "Meet the Family: Sunday Supper",
      "Human partner (healer or guard captain) brings the player home to their village family: parents, siblings and a very nosy grandmother.",
      PARTNER, {"giver": {"species": "human", "archetype": ["village_healer", "guard_captain"]}, "relationship": rel("beloved", "beloved")},
      [S("supper", "Sunday supper with their whole family. Their grandmother has questions. Lots of them.",
         [goto("home", "Go to their family's house", {"settlement": "giver_home", "district": "family_home"}),
          bake("dish", "Bring a dish to share", f"#{MOD}:savoury_pies"),
          custom("grandma", "Survive the grandmother's questions", "family_questions", target={"role": "family_head", "of": "giver"})], "chores", mode="all"),
       S("chores", "After supper, everyone helps with something. It's a test, obviously.",
         [custom("chores", "Help with the harvest or the animals", "family_chores")])],
      rewards=[to_stage("devoted"), mem("met_the_family"), rep("settlement", 10)], tags=["family", "human_partner"])

quest("family/the_bards_troupe", "romance", "Meet the Family: The Troupe",
      "The Wandering Bard's family is the travelling troupe that raised them. Win over a cart full of performers.",
      PARTNER, {"giver": {"archetype": "wandering_bard"}, "relationship": rel("beloved", "beloved")},
      [S("arrive", "The troupe's caravan rolled into town and the bard went pink. \"My family,\" they said.",
         [discover("camp", "Find the troupe's camp", {"near": "giver_home", "radius": 400, "spawn": f"{MOD}:feature/troupe_camp"}),
          talk("leader", "Meet the troupe leader", npc={"role": "family_head", "of": "giver"})], "show", mode="all"),
       S("show", "\"Everyone in this family performs,\" the leader said. \"Even you.\"",
         [custom("perform", "Perform something (a song, a story or a juggling act)", "troupe_performance"),
          interact("fire", "Share the troupe's campfire", "share_meal", target="giver", time={"window": "night"})], None, mode="all")],
      rewards=[to_stage("devoted"), mem("met_the_family")], tags=["family", "human_partner"])

quest("family/the_hunters_lodge", "romance", "Meet the Family: The Lodge",
      "A Hunter's family is their lodge. Their old mentor runs three trials. A vampire or werewolf player also faces a lodge vote.",
      PARTNER, {"giver": {"archetype": "hunter"}, "relationship": rel("beloved", "beloved")},
      [S("arrive", "The lodge. Their old mentor looked me over like a blade they were thinking of buying.",
         [goto("lodge", "Go to the Hunters' lodge", {"settlement": "nearest_hunter_lodge"}),
          talk("mentor", "Meet their mentor", npc={"role": "hunter_mentor", "of": "giver"})], "trials", mode="all"),
       S("trials", "Three trials: a steady hand, a sharp eye, an honest tongue.",
         [custom("alchemy", "Brew a potion without poisoning anyone", "alchemy_test"),
          custom("tracking", "Track a beast across the marsh", "tracking_test"),
          custom("honesty", "Answer the mentor's questions truthfully", "court_interrogation")], "vote", mode="all"),
       S("vote", "\"One last thing,\" said the mentor.",
         [choice("vote", "The lodge's verdict", [
             opt("welcome", "(They welcome a human partner)", "end_welcome", **{"if": {"player_species": "human"}}),
             opt("vote", "(The lodge votes on a vampire or werewolf partner)", "lodge_vote", **{"if": {"player_species": ["vampire", "werewolf"]}})],
             resolved_by="game")]),
       S("lodge_vote", "A Hunter courting a vampire or a werewolf. The lodge argued until midnight. Then they voted.",
         [custom("vote", "Speak to the lodge before the vote", "council_speech", audience="hunters"),
          repute("rep", "Be at least Neutral with the Hunters", "hunters", tier="neutral")], "end_vote", mode="all")],
      [E("end_welcome", "The mentor gave you a Hunter's handshake. Painful, and an honour.", [to_stage("devoted"), mem("met_the_family"), rep("hunters", 10)]),
       E("end_vote", "The vote was close. It went your way.", [to_stage("devoted"), mem("met_the_family"), rep("hunters", 5), title("Friend of the Lodge")])],
      tags=["family", "human_partner", "hunters"])

# ------------------------------------------------------------------ soulmate and turning
quest("soulmate/trial_human", "romance", "Soulmate Trial",
      "Devoted -> Soulmate with a human partner: a braided keepsake, an abduction by bandits or cultists, a rescue, a vow, and consent.",
      PARTNER, {"giver": H, "relationship": rel("devoted", "devoted")},
      [S("keepsake", "They gave me a locket on a braided cord, their hair and mine woven together.",
         [has("locket", "Wear the locket", f"{MOD}:braided_locket")], "taken"),
       S("taken", "Bandits took them on the road. The village is in uproar and I'm already gone.",
         [goto("follow", "Follow the trail", {"near": "giver", "radius": 1200, "spawn": f"{MOD}:encounter/captors_camp"}),
          kill("captors", "Defeat the captors", f"#{MOD}:bandits", 6),
          interact("free", "Free them", "free_from_trap", target="giver")], "vow", mode="all"),
       S("vow", "Afterwards, sitting in the cart home, they said their vow.",
         [interact("listen", "Listen to their vow", "deep_talk", target="giver"),
          choice("consent", "Become Soulmates?", [
              opt("yes", "\"Yes. Always.\"", "end_soulmates"),
              opt("not_yet", "\"Not yet. But I'm not going anywhere.\"", "end_not_yet")])], mode="all")],
      [E("end_soulmates", "You're Soulmates.", [to_stage("soulmate"), unlock("soulmate_abilities"), mem("soulmate_vow", "here")]),
       E("end_not_yet", "\"Whenever you're ready.\" No affection lost.", [aff(5), flag("soulmate_offered")])],
      tags=["soulmate", "human_partner", "consent"])

quest("turning/offer_to_partner", "romance", "Forever, If You Want It",
      "A vampire or werewolf player (level 30+) offers to turn their human Soulmate NPC. The NPC decides for themselves: many say yes, Hunters rarely do unless they've left the guild, and no is a happy ending too.",
      PARTNER, {"giver": H, "relationship": rel("soulmate"), "player": {"species": ["vampire", "werewolf"], "min_species_level": 30},
                "partners_same_faction_after": "player_species",
                "config": ["romance.transformation"]},
      [S("ask", "I'll live for centuries. They won't. I have to at least ask.",
         [interact("talk", "Talk about the future", "deep_talk", target="giver"),
          choice("offer", "Make the offer?", [
              opt("offer", "Offer to turn them", "answer"),
              opt("no", "Don't ask. Treasure the time you have.", "end_never_asked")])], mode="all"),
       S("answer", "They took a long time to answer.",
         [choice("theirs", "Their answer", [
             opt("yes", "(They say yes, and ask twice to be sure)", "approval", **{"if": {"giver_willing": True}}),
             opt("no", "(They want to stay human)", "end_stay_human", **{"if": {"giver_willing": False}})],
             resolved_by="game")]),
       S("approval", "Your crown has to approve. Then the rite.",
         [talk("ruler", "Petition your crown", npc={"role": "king", "settlement": "player_faction_capital"}),
          goto("rite", "Go to the rite site", {"settlement": "player_faction_capital", "district": "rite_site"}),
          choice("final", "They get the last word", [
              opt("go", "(They say \"I'm ready\")", "end_turned"),
              opt("stop", "(They say \"Stop\")", "end_stay_human")], voter="giver")], mode="all")],
      [E("end_turned", "They're like you now. You'll teach them everything.", [transform("player_species", sire="player"), mem("turned_them", "here")]),
       E("end_stay_human", "They chose a human life with you. You chose to treasure it.", [title("Mortal Heart"), aff(10), mem("a_mortal_heart")]),
       E("end_never_asked", "You never asked. You'll make every year count.", [aff(5)])],
      tags=["turning", "human_partner", "consent"])

# ------------------------------------------------------------------ human-partner events
quest("events/the_guild_or_you", "romance", "The Guild or You",
      "A Hunter partner's guild orders them to hunt the player (a vampire or werewolf). Help them fight it, or they leave the guild for you.",
      PARTNER, {"giver": {"archetype": "hunter"}, "player": SUPER, "relationship": rel("courting")},
      [S("order", "They came to me with a contract in their hand. My name is on it.",
         [has("contract", "Read the contract", f"{MOD}:contract_with_your_name"),
          choice("plan", "What now?", [
              opt("fight_it", "Prove to the guild you're no threat", "prove"),
              opt("leave", "They want to tear it up and leave the guild", "end_left")])], mode="all"),
       S("prove", "The guild will hear evidence.",
         [custom("evidence", "Show your record: no attacks, no feral signs", "bestiary_evidence", target="player"),
          talk("captain", "Face the Hunter captain together", npc={"role": "hunter_captain", "settlement": "nearest_hunter_lodge"})], "end_cleared", mode="all")],
      [E("end_cleared", "The contract was cancelled. Your partner kept their badge.", [aff(10), rep("hunters", 10), mem("the_guild_or_you")]),
       E("end_left", "They threw their badge on the captain's table. For you.", [aff(15), rep("hunters", -20), flag("partner_left_guild"), mem("the_guild_or_you")])],
      tags=["event", "human_partner", "hunters", "cross_faction"])

quest("events/too_many_potions", "romance", "Too Many Potions",
      "The Hunter partner pushed their potion toxicity too far. Brew the antidote and keep watch.",
      PARTNER, {"giver": {"archetype": "hunter"}, "relationship": rel("courting"), "trigger": "partner_toxicity_high"},
      [S("sick", "They're feverish and their veins have gone dark. Too many potions, too fast.",
         [collect("herbs", "Gather antidote herbs", f"#{MOD}:rare_herbs", 3),
          craft("antidote", "Brew the antidote", f"{MOD}:antidote"),
          deliver("give", "Give them the antidote", f"{MOD}:antidote")], "vigil", mode="all"),
       S("vigil", "Now we wait.",
         [survive("vigil", "Keep watch through the night", 900, time={"window": "night"})])],
      rewards=[aff(10), mem("too_many_potions")], repeatable={"cooldown_days": 30}, tags=["event", "human_partner", "hunters"])

quest("events/the_song_about_you", "romance", "The Song About You",
      "The bard partner wrote a song about the player and plays it in public.",
      PARTNER, {"giver": {"archetype": "wandering_bard"}, "relationship": rel("beloved")},
      [S("song", "They're playing a new song tonight. The keeper winked at me. Oh no.",
         [goto("tavern", "Go to the tavern", {"settlement": "giver_home", "district": "tavern"}, time={"window": "night"}),
          choice("react", "The song is about you. Everyone's looking.", [
              opt("delighted", "Beam at them", "end_good"),
              opt("embarrassed", "Hide behind your mug", "end_good"),
              opt("join", "Get up and sing the chorus with them", "end_join")])], mode="all")],
      [E("end_good", "They played it twice.", [aff(6), mem("the_song_about_you")]),
       E("end_join", "The whole tavern sang along.", [aff(8), rep("settlement", 3), mem("the_song_about_you")])],
      tags=["event", "human_partner"])

quest("events/fever_night", "romance", "Fever Night",
      "A fever sweeps the village and the healer partner needs the player all night.",
      PARTNER, {"giver": {"archetype": "village_healer"}, "relationship": rel("courting"), "trigger": "village_outbreak"},
      [S("outbreak", "Fever in the village. They're running house to house and asked me to run with them.",
         [collect("herbs", "Gather healing herbs", f"#{MOD}:healing_herbs", 6),
          craft("tonic", "Brew fever tonic", f"{MOD}:fever_tonic", 5),
          deliver("give", "Deliver tonic to the sick", f"{MOD}:fever_tonic", 5, npc={"relation": "sick_villagers", "distinct": 5})], "dawn", mode="all"),
       S("dawn", "Everyone made it. They cried a little, from relief, on my shoulder.",
         [interact("hold", "Hold them", "embrace", target="giver", time={"window": "dawn"})])],
      rewards=[aff(10), rep("settlement", 10), mem("fever_night")], tags=["event", "human_partner"])

quest("events/raid_on_the_village", "romance", "Hold the Gate",
      "Raiders attack the village and the guard captain partner holds the gate with the player beside them.",
      PARTNER, {"giver": {"archetype": "guard_captain"}, "relationship": rel("courting"), "trigger": "village_raid"},
      [S("raid", "Raiders on the road. The captain is buckling on their armour and handing me a shield.",
         [survive("gate", "Hold the gate", 240, location={"settlement": "giver_home", "district": "gate"}),
          kill("raiders", "Drive off the raiders", f"#{MOD}:raiders", 8),
          together("side", "Stay at the captain's side", radius=10)], "after", mode="all"),
       S("after", "Afterwards they couldn't stop checking I wasn't hurt.",
         [interact("tend", "Tend each other's scrapes", "tend_wounds", target="giver")])],
      rewards=[aff(10), rep("settlement", 15), mem("hold_the_gate")], tags=["event", "human_partner", "combat"])

# ------------------------------------------------------------------ human-flavoured dates
date("harvest_festival", "Harvest Festival", "The village harvest festival: games, pies, lanterns and a dance.",
     "Harvest festival tonight. Lanterns, pies, and a dance in the square.",
     [goto("square", "Go to the festival", {"settlement": "nearest_human", "district": "square"}),
      bake("pie", "Bring a pie", f"#{MOD}:desserts"),
      interact("dance", "Dance under the lanterns", "slow_dance", target="giver", time={"window": "night"})], "harvest_festival", species="human")
date("sparring", "Sparring Partners", "Friendly sparring in the training yard. Hunter and captain partners love it.",
     "They want to spar. They're going to win. I'm going to make them work for it.",
     [custom("spar", "Spar to three touches", "romance_duel", target="giver", rules="fair_three_hits"),
      interact("rest", "Collapse on the grass together afterwards", "sit_together", target="giver")], "sparring", species="human")
