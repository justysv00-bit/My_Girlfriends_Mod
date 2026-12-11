"""Player <-> player romance (couple scope). Stages are reached by mutual requests; choices are votes (journal 5.2)."""
from dsl import *  # noqa: F401,F403

P = "partner"  # in couple scope, 'partner' is the other player


def pq(id_, title_text, summary, requires, stages, endings=(), rewards=None, repeatable=None, tags=()):
    req = {"partner": {"kind": "player"}, "config": ["romance.player_romance"]}
    req.update(requires)
    quest(f"players/{id_}", "couple", title_text, summary, GAME, req, stages, endings, rewards=rewards,
          scope="couple", repeatable=repeatable, tags=["player_romance"] + list(tags))


pq("ask_to_court", "Courting, Officially",
   "Two players who are Confidants agree to court. Mutual request; either can decline with no penalty. Both must be single.",
   {"relationship": rel("confidant", "confidant", P), "both_players": {"can_take_partner": True, "same_faction_as_partners": True}},
   [S("ask", "One of us asked. Now the other has to answer.",
      [choice("vote", "Both players: do you want to court?", [
          opt("yes", "Yes", "end_yes"),
          opt("not_yet", "Not yet", "end_not_yet")], vote="unanimous_yes_else_first_no")])],
   [E("end_yes", "You're courting.", [to_stage("courting", P), item(f"{MOD}:memory_book", 1)]),
    E("end_not_yet", "Not yet. Nothing lost, no hard feelings.", [])])

pq("first_date", "Our First Date (Two Players)",
   "First date for player couples: each player secretly picks an activity; if they match, a bonus memory.",
   {"relationship": rel("courting", None, P), "not_memory": ["first_date"]},
   [S("pick", "We each wrote down what we wanted to do. Let's see if we match.",
      [choice("pick", "Each player picks secretly", [
          opt("picnic", "Picnic", "date"),
          opt("stars", "Stargazing", "date"),
          opt("baking", "Baking", "date")], vote="secret_each")]),
    S("date", "Whatever we picked, we're doing it together.",
      [together("together", "Stay together for the whole date", radius=8),
       interact("activity", "Do the chosen activity", "chosen_date_activity", split=True)], None, mode="all")],
   rewards=[aff(6, P), mem("first_date", "here")], tags=["date", "first"])

pq("memory_book", "One Book, Two Hearts",
   "Player couples craft their shared Memory Book together (each writes the first page).",
   {"relationship": rel("courting", None, P), "not_flags": ["has_memory_book"]},
   [S("make", "We're making a book of us.",
      [craft("book", "Craft the Memory Book", f"{MOD}:memory_book", shared=True),
       interact("page", "Each write the first page", "write_page", split=True)], None, mode="all")],
   rewards=[flag("has_memory_book"), mem("memory_book_started")], tags=["memory_book"])

pq("star_crossed", "Star-Crossed",
   "Vampire player + werewolf player (or players sworn to rival kingdoms): win both factions' approval together.",
   {"relationship": rel("courting", None, P), "faction_relation": "cross"},
   [S("disapproval", "Both our peoples hate this. We'll change their minds together.",
      [repute("rep_v", "Be at least Neutral with the vampire kingdom", "vampire", tier="neutral", split=True),
       repute("rep_w", "Be at least Neutral with the werewolf kingdom", "werewolf", tier="neutral", split=True)], "deeds", mode="all"),
    S("deeds", "One deed for each court.",
      [custom("v_deed", "Complete a service for the Crimson Court together", "faction_service", faction="vampire", shared=True),
       custom("w_deed", "Complete a service for the Moonhold together", "faction_service", faction="werewolf", shared=True)], "haven", mode="all"),
    S("haven", "We'll ask for their blessing on neutral ground.",
      [goto("haven", "Go to the Neutral Haven together", {"settlement": "neutral_haven"}),
       together("together", "Stand together before both envoys", radius=4)], None, mode="all")],
   rewards=[title("Star-Crossed"), rep("vampire", 10), rep("werewolf", 10), mem("star_crossed")],
   tags=["cross_faction"])

pq("mixed_blood", "Mortal and Immortal",
   "A human player courting a vampire or werewolf player: protect the human from the dangers of the supernatural side.",
   {"relationship": rel("courting", None, P), "player_species_mix": "human_and_supernatural"},
   [S("danger", "My partner is human, and my world is dangerous for them.",
      [custom("escort", "The supernatural player escorts the human through their capital", "player_escort", shared=True),
       custom("teach", "The human teaches the other something from their old life (baking, fishing, farming)", "skill_share", shared=True)], None, mode="all")],
   rewards=[mem("mortal_and_immortal"), aff(6, P)], tags=["human_player"])

pq("same_side", "Side by Side",
   "Two players of the same species or kingdom (or two humans): a joint faction quest as a couple.",
   {"relationship": rel("courting", None, P), "faction_relation": "same"},
   [S("serve", "Our people asked us for help, together.",
      [custom("service", "Complete a faction service together", "faction_service", faction="shared", shared=True),
       together("together", "Fight side by side", radius=16)], None, mode="all")],
   rewards=[mem("side_by_side"), rep("shared_faction", 10)], tags=["same_faction"])

pq("quarrel", "We Need to Talk (Two Players)",
   "Player couples disagree about a quest choice. A 'talk it over' step: either player can change their vote; no one forces the outcome.",
   {"relationship": rel("courting", None, P), "trigger": "couple_vote_split"},
   [S("talk", "We voted differently and now we're both sulking.",
      [interact("talk", "Talk it over (either of you can change your vote)", "deep_talk", target="partner"),
       choice("vote", "Re-vote", [
           opt("agree", "We agree now", "end_agreed"),
           opt("agree_to_differ", "We agree to disagree; the quest picks the gentler option", "end_differ")], vote="unanimous")], mode="all")],
   [E("end_agreed", "Sorted.", [mem("made_up")]),
    E("end_differ", "Agreed to disagree, still holding hands.", [mem("made_up")])],
   repeatable={"cooldown_days": 1}, tags=["quarrel"])

pq("soulmate_trial", "Soulmate Trial (Two Players)",
   "Player couple version of 7.9: each hides a keepsake for the other, then both find each other's and speak vows. Mutual consent.",
   {"relationship": rel("devoted", "devoted", P)},
   [S("keepsakes", "We each hid a keepsake somewhere that matters, and left a riddle.",
      [craft("keepsake", "Craft a bonded keepsake", f"#{MOD}:bonded_keepsakes", split=True),
       custom("hide", "Hide it and write a riddle", "hide_keepsake", split=True)], "seek", mode="all"),
    S("seek", "Now find mine.",
      [custom("find", "Solve your partner's riddle and find their keepsake", "find_keepsake", split=True)], "vows"),
    S("vows", "Together at last, with each other's keepsakes.",
      [together("together", "Be together", radius=4),
       choice("vote", "Become Soulmates? (both must say yes)", [
           opt("yes", "Yes", "end_yes"),
           opt("not_yet", "Not yet", "end_not_yet")], vote="unanimous_yes_else_first_no")], mode="all")],
   [E("end_yes", "Soulmates.", [to_stage("soulmate", P), unlock("soulmate_coop_abilities"), mem("soulmate_vow", "here")]),
    E("end_not_yet", "Not yet. No hard feelings.", [])],
   tags=["soulmate", "consent"])

pq("the_turning", "Make Me Like You",
   "A level 30+ vampire or werewolf player turns their human soulmate. Two-step consent for the human player; the supernatural player can also back out.",
   {"relationship": rel("soulmate", None, P), "player_species_mix": "human_and_supernatural",
    "supernatural_player_min_level": 30, "config": ["romance.transformation"]},
   [S("ask", "We've talked about this for a long time.",
      [choice("first", "Human player: do you want to be turned? (step 1 of 2)", [
          opt("yes", "Yes", "confirm"),
          opt("no", "No", "end_no")], voter="human_player"),
       ], mode="all"),
    S("confirm", "There's no going back.",
      [choice("second", "Human player: are you certain? (step 2 of 2)", [
          opt("yes", "I'm certain", "sire"),
          opt("no", "Not today", "end_no")], voter="human_player")]),
    S("sire", "It has to be done the old way.",
      [choice("sire_ok", "Supernatural player: are you ready to do this?", [
          opt("yes", "Yes", "rite"),
          opt("no", "I can't", "end_no")], voter="supernatural_player")]),
    S("rite", "The crypt or the grove, depending on what you are.",
      [goto("place", "Go to the rite location", {"settlement": "sire_faction_capital", "district": "rite_site"}),
       together("together", "Stay together", radius=4),
       custom("rite", "Perform the turning", "transform_complete", species="sire_species")], None, mode="all")],
   [E("end_no", "Nothing changes. You're still soulmates.", [])],
   rewards=[transform("sire_species", sire="partner"), mem("turned_by_you")],
   tags=["turning", "consent"])

pq("proposal", "Will You? (Two Players)",
   "Player proposals: crafted ring, then the proposed-to player answers privately.",
   {"relationship": rel("soulmate", None, P), "not_flags": ["engaged", "married"], "both_players": {"can_marry": True}, "config": ["romance.marriage"]},
   [S("ring", "A ring, and a speech I've rewritten ten times.",
      [craft("ring", "Proposing player: craft an engagement ring", f"#{MOD}:engagement_rings", voter="proposer"),
       together("together", "Be together somewhere special", radius=4),
       choice("answer", "Proposed-to player: your answer", [
           opt("yes", "Yes!", "end_yes"),
           opt("not_yet", "Not yet", "end_not_yet")], voter="proposed")], mode="all")],
   [E("end_yes", "Engaged.", [flag("engaged"), mem("proposal", "here")]),
    E("end_not_yet", "Not yet. Nothing lost.", [])],
   tags=["marriage", "consent"])

pq("wedding", "Our Wedding (Two Players)",
   "Player wedding: vote on a venue, invite guests (players and NPCs), craft the arch, bake the cake, say vows. Guests get confetti.",
   {"flags": ["engaged"]},
   [S("venue", "Where shall we marry?",
      [choice("venue", "Vote on a venue", [
          opt("court", "Crimson Court garden", "prep"),
          opt("moon", "Moon Circle", "prep"),
          opt("haven", "Neutral Haven", "prep"),
          opt("village", "Village chapel", "prep"),
          opt("home", "Our own home", "prep")], vote="unanimous")]),
    S("prep", "Arch, cake, guests.",
      [craft("arch", "Build the wedding arch", f"{MOD}:wedding_arch", shared=True),
       bake("cake", "Bake the wedding cake", f"{MOD}:wedding_cake", shared=True),
       custom("invite", "Invite guests (online players get an invite toast)", "wedding_invites")], "ceremony", mode="all"),
    S("ceremony", "Everyone we love, in one place.",
      [together("arch", "Stand together at the arch", radius=3),
       interact("vows", "Each say your vows", "say_vows", split=True)], None, mode="all")],
   rewards=[marry(P), clear_flag("engaged"), flag("married"), title("Wed"), item(f"{MOD}:wedding_ring"), mem("wedding", "here")],
   tags=["marriage", "wedding"])

pq("parting_ways", "Parting Ways",
   "Either player can end a player relationship (married or not). Mutual or one-sided, with no penalties beyond the relationship ending. Both keep a copy of the Memory Book.",
   {"relationship": rel("courting", None, P)},
   [S("talk", "One of us wants to end it.",
      [choice("how", "How does it end?", [
          opt("mutual", "We both agree, as friends", "end_friends"),
          opt("one_sided", "One of us ends it", "end_ended")], vote="any_player_may_choose_one_sided")])],
   [E("end_friends", "You parted as friends.", [end_rel("ended_kindly", P), item(f"{MOD}:memory_book_copy")]),
    E("end_ended", "It's over. Take care of yourself.", [end_rel("ended", P), flag("heartbroken_player"), item(f"{MOD}:memory_book_copy"),
                                                       start_quest("romance/recovery/bake_yourself_better")])],
   tags=["breakup"])

pq("second_chance", "Second Chance (Two Players)",
   "Two former player partners, both single, agree to try again. Both must opt in; the old Memory Book pages come back.",
   {"former_partners": True, "both_players": {"can_take_partner": True, "same_faction_as_partners": True}},
   [S("ask", "We've been talking again.",
      [together("together", "Meet somewhere from your old Memory Book", radius=4),
       choice("vote", "Try again?", [
           opt("yes", "Yes", "end_yes"),
           opt("no", "Better as friends", "end_no")], vote="unanimous_yes_else_first_no")], mode="all")],
   [E("end_yes", "Courting again.", [to_stage("courting", P), mem("second_chance", "here")]),
    E("end_no", "Friends.", [to_stage("friend", P)])],
   tags=["second_chance"])
