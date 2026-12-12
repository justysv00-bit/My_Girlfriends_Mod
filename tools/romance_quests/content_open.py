"""Multiple relationships (added 11 Dec 2026 at Justys's request).

Opt-in and open: a player can have more than one partner only if they turned on the per-player setting
romance.allow_multiple, every current partner agreed (open/lets_talk_about_us or open/they_ask_you), and every
partner was told before someone new is courted (open/someone_new). There is still no secret cheating:
romantic actions with anyone else stay locked until those steps are done. Each NPC has a relationship
style (exclusive, open, or curious) from their archetype and traits, which decides how they answer and
how their dialogue talks about your other partners. Server caps: romance.max_partners (default 3).
All of a player's partners must belong to the same faction (vampire kingdom, werewolf kingdom, or humans,
which includes the Hunters); decided by Justys, 11 Dec 2026. A single partner can still be from any faction.
"""
from dsl import *  # noqa: F401,F403

OPT_IN = {"player_setting": "romance.allow_multiple", "config": ["romance.multiple_relationships"]}

quest("open/lets_talk_about_us", "romance", "Let's Talk About Us",
      "The player asks a partner whether they'd be open to the player having more than one relationship. The NPC answers from their own relationship style. 'No' costs nothing.",
      PARTNER, dict(OPT_IN, relationship=rel("courting"), not_flags=["open_relationship"]),
      [S("ask", "I've been thinking about how I want to love people, and I need to be honest with {them} about it.",
         [goto("quiet", "Find a quiet moment together", {"near": "giver", "radius": 50}),
          interact("talk", "Talk honestly about an open relationship", "deep_talk", target="giver"),
          choice("answer", "{Their} answer", [
              opt("yes", "({They} {is} happy to be open)", "end_open", **{"if": {"giver_style": "open"}}),
              opt("think", "({They} need{s} time to think)", "think", **{"if": {"giver_style": "curious"}}),
              opt("no", "({They} only want{s} it to be the two of you)", "decide", **{"if": {"giver_style": "exclusive"}})],
              resolved_by="game")], mode="all"),
       S("think", "{They} asked for a few days. {They} came back with questions, good ones.",
         [survive("time", "Give {them} a few days", 2400),
          interact("talk", "Answer {their} questions honestly", "deep_talk", target="giver"),
          choice("answer", "{Their} decision", [
              opt("yes", "({They} want{s} to try)", "end_open", **{"if": {"affection_min": 70}}),
              opt("no", "({They}'d rather stay just the two of you)", "decide", **{"if": {"affection_max": 69}})],
              resolved_by="game")], mode="all"),
       S("decide", "{They} said no, gently. Now I have to decide what I want.",
         [choice("you", "What do you do?", [
             opt("stay", "Stay exclusive with {them}", "end_exclusive"),
             opt("part", "Part ways honestly and kindly", "end_part")])])],
      [E("end_open", "Your relationship is open, and you both agreed to it.", [flag("open_relationship", "giver"), aff(5), mem("honest_talk")]),
       E("end_exclusive", "Just the two of you. No hard feelings, and nothing lost.", [aff(5)]),
       E("end_part", "You'll have the hardest talk.", [start_quest("romance/recovery/breakup_talk")])],
      tags=["open", "consent"])

quest("open/they_ask_you", "romance", "A Question From {Them}",
      "An NPC partner with an open relationship style asks the player whether they'd like an open relationship. The player decides; 'no' costs nothing.",
      PARTNER, {"relationship": rel("beloved"), "giver": {"style": ["open", "curious"]}, "not_flags": ["open_relationship"],
                "trigger": "partner_raises_openness"},
      [S("ask", "{They} {was} nervous all evening, then asked if I'd ever thought about loving more than one person.",
         [choice("answer", "Your answer", [
             opt("yes", "\"Yes. Let's talk about how.\"", "end_open"),
             opt("no", "\"I'd like it to be just us.\"", "end_no"),
             opt("later", "\"Can we talk about it another time?\"", "end_later")])])],
      [E("end_open", "Open, with both of you saying yes.", [flag("open_relationship", "giver"), mem("honest_talk")]),
       E("end_no", "{They} smiled. \"Then it's just us.\" Nothing lost.", [aff(5)]),
       E("end_later", "Another time.", [])],
      tags=["open", "consent"])

quest("open/someone_new", "romance", "Someone New",
      "Before courting someone new, the player tells every current partner. Each reacts in character; anyone who has changed their mind can say so. The new person must be from the same faction as the current partners.",
      PARTNER, dict(OPT_IN, flags=["open_relationship"], trigger="player_interested_in_someone", new_interest={"same_faction_as_partners": True}),
      [S("tell", "There's someone I'd like to court. Everyone I'm with deserves to hear it from me first.",
         [custom("tell_each", "Tell each of your partners in person", "tell_each_partner"),
          choice("reactions", "How do they take it?", [
              opt("happy", "(Everyone is happy for you)", "end_blessed", **{"if": {"all_partners_style": ["open"]}}),
              opt("nervous", "(Someone is nervous and needs reassurance)", "reassure", **{"if": {"any_partner_style": ["curious"]}}),
              opt("changed", "(Someone has changed their mind about being open)", "end_changed", **{"if": {"any_partner_flag": "open_doubts"}})],
              resolved_by="game")], mode="all"),
       S("reassure", "One of them went quiet. I want them to know they're not being replaced.",
         [interact("time", "Spend a whole day with just them", "walk_together", target="nervous_partner"),
          deliver("gift", "Give them something that's only theirs", f"#{MOD}:loved_gifts", npc="nervous_partner")], "end_blessed", mode="all")],
      [E("end_blessed", "Everyone knows. You're free to court someone new.", [flag("partners_informed")]),
       E("end_changed", "Someone needs things to change. You'll talk it through.", [start_quest("romance/open/a_change_of_heart")])],
      repeatable={"cooldown_days": 7}, tags=["open", "consent"])

quest("open/meeting_each_other", "romance", "Meeting Each Other",
      "The player's partners meet each other for the first time over dinner. How they get on depends on their personalities.",
      PARTNER, {"flags": ["open_relationship"], "partners_min": 2},
      [S("dinner", "Dinner with everyone I love, at the same table. I've baked enough for an army.",
         [bake("food", "Cook a big shared dinner", f"#{MOD}:savoury_pies", 3),
          custom("gather", "Get all your partners to the table", "gather_partners", location={"settlement": "player_home"}),
          choice("evening", "How did it go?", [
              opt("friends", "(They got on like old friends)", "end_friends", **{"if": {"partners_compatible": True}}),
              opt("polite", "(Polite, a bit stiff)", "end_polite", **{"if": {"partners_compatible": "neutral"}}),
              opt("prickly", "(Two of them clashed)", "end_prickly", **{"if": {"partners_compatible": False}})],
              resolved_by="game")], mode="all")],
      [E("end_friends", "They ended up teasing you together. Wonderful and terrible.", [flag("partners_friends"), mem("everyone_at_one_table", "here")]),
       E("end_polite", "A good start.", [mem("everyone_at_one_table", "here")]),
       E("end_prickly", "It'll take time. Maybe some check-ins.", [start_quest("romance/open/time_for_me")])],
      tags=["open"])

quest("open/time_for_me", "romance", "Time for Me",
      "A partner feels left out. Spend real time with just them. Repeatable; gives more affection than if it had never come up, like quarrels.",
      PARTNER, {"flags": ["open_relationship"], "trigger": "partner_feels_left_out"},
      [S("quiet", "{Theyve} been quieter lately. {They} finally said {they} miss{es} me, even when I'm right there.",
         [talk("listen", "Listen to how {they} feel"),
          goto("place", "Take {them} somewhere that's only yours", {"memory": "favourite_place", "fallback": {"near": "giver", "radius": 100}}),
          interact("day", "A whole day, just the two of you", "walk_together", target="giver")], None, mode="all")],
      rewards=[aff(10), mem("time_for_me", "here")], repeatable={"cooldown_days": 14}, tags=["open"])

quest("open/a_change_of_heart", "romance", "A Change of Heart",
      "A partner no longer wants an open relationship. Close it with them, or part ways kindly. Either is fine.",
      PARTNER, {"flags": ["open_relationship"], "trigger": "partner_open_doubts"},
      [S("talk", "{They} said being open isn't working for {them} anymore, and {they}'d rather be honest than unhappy.",
         [interact("listen", "Listen", "deep_talk", target="giver"),
          choice("you", "What do you choose?", [
              opt("close", "Become exclusive with {them} (other relationships end kindly)", "end_close"),
              opt("part", "Part ways with {them}, kindly", "end_part"),
              opt("time", "Ask for time to think, together", "end_time")])], mode="all")],
      [E("end_close", "Just the two of you now. You'll talk to your other partners honestly.", [clear_flag("open_relationship", "giver"), start_quest("romance/open/closing_it")]),
       E("end_part", "You parted kindly.", [end_rel("ended_kindly"), flag("ex_partner"), start_quest("romance/recovery/mending_fences")]),
       E("end_time", "You'll both think about it.", [])],
      tags=["open", "consent"])

quest("open/closing_it", "romance", "Just Us",
      "Going back to one partner. Each other partner gets an honest, kind conversation; they become heartbroken exes who can be friends again later.",
      {"npc": "each_other_partner"}, {"trigger": "closing_open_relationship"},
      [S("talk", "I owe {them} the truth, and I owe it in person.",
         [goto("private", "Ask to talk somewhere private", {"near": "giver", "radius": 50}),
          interact("talk", "Tell {them} honestly and kindly", "deep_talk", target="giver")], None, mode="all")],
      rewards=[end_rel("ended_kindly"), flag("ex_partner"), flag("heartbreak"), start_quest("romance/recovery/mending_fences")],
      tags=["open", "breakup"])

quest("open/one_big_household", "romance", "One Big Household",
      "Devoted partners who are friends with each other move in together: one home, one big table, one very full shared chest.",
      PARTNER, {"flags": ["open_relationship", "partners_friends"], "relationship": rel("devoted"), "partners_min": 2},
      [S("home", "We're all at each other's houses all the time anyway. One of them said what we were all thinking.",
         [custom("build", "Build or expand a home big enough for everyone", "build_together", blueprint="any_home_beds_for_all"),
          interact("chest", "Set up the shared chest", "place_shared_chest"),
          bake("dinner", "First family dinner in the new home", f"#{MOD}:savoury_pies", 3)], None, mode="all")],
      rewards=[unlock("shared_home_group"), flag("living_together"), mem("one_big_household", "here")],
      tags=["open", "home"])

# ------------------------------------------------------------------ player couples
quest("players/open_up", "couple", "Opening Up (Two Players)",
      "Two player partners vote on an open relationship. Both must say yes; either can say no with no penalty, and either can close it again later.",
      GAME, dict(OPT_IN, partner={"kind": "player"}, relationship=rel("courting", None, "partner"), not_flags=["open_relationship"]),
      [S("talk", "We need to talk about what we want.",
         [together("together", "Talk somewhere private", radius=4),
          choice("vote", "Both players: open relationship?", [
              opt("yes", "Yes", "end_open"),
              opt("no", "No", "end_no")], vote="unanimous_yes_else_first_no")], mode="all")],
      [E("end_open", "Open, both of you agreed.", [flag("open_relationship", "partner")]),
       E("end_no", "Just the two of you. No hard feelings.", [])],
      scope="couple", tags=["open", "player_romance", "consent"])

quest("players/close_it", "couple", "Just Us Again (Two Players)",
      "Either player can close an open player relationship at any time. The other chooses to stay exclusive or part ways.",
      GAME, {"partner": {"kind": "player"}, "flags": ["open_relationship"]},
      [S("talk", "One of us wants it to be just us again.",
         [choice("vote", "The other player chooses", [
             opt("stay", "Stay together, just us", "end_closed"),
             opt("part", "Part ways kindly", "end_part")], voter="other_player")])],
      [E("end_closed", "Just the two of you.", [clear_flag("open_relationship", "partner")]),
       E("end_part", "You parted kindly.", [end_rel("ended_kindly", "partner"), item(f"{MOD}:memory_book_copy")])],
      scope="couple", tags=["open", "player_romance"])
