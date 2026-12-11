"""Anniversary dates (added 11 Dec 2026 at Justys's request).

The romance system records each couple's dates automatically: first_meeting, started_courting,
became_soulmates and wedding. Each couple picks how anniversaries are counted (in 'Mark the Calendar'):
  - "real":  the same real-world calendar date every year (from the server clock), or a date the couple types in
  - "game":  every romance.anniversaries.game_year_days in-game days (default 96, about 32 hours of play)
Anniversary quests use "repeatable": {"anniversary": <date>, "window_days": N}: the quest opens on the
date, stays open for N days, and a reminder toast fires the day before. Missing one never costs affection.
"""
from dsl import *  # noqa: F401,F403

P = "partner"

quest("anniversary/mark_the_calendar", "romance", "Mark the Calendar",
      "When courting starts, the partner asks how you'd like to count your anniversaries. Changeable later from the Hearts tab.",
      PARTNER, {"relationship": rel("courting"), "not_flags": ["anniversary_mode_set"]},
      [S("ask", "They've been counting the days since we started courting. Apparently that's a thing we're doing now. They asked how I'd like to celebrate.",
         [choice("mode", "How should your anniversaries be counted?", [
             opt("real", "On the real-world date, every year", "end_real"),
             opt("custom", "On a date you choose (say, your real-life anniversary)", "end_custom"),
             opt("game", "Every in-game year", "end_game")])])],
      [E("end_real", "Your anniversaries follow the real calendar.", [flag("anniversary_mode_set"), {"type": "anniversary_mode", "with": "giver", "mode": "real"}]),
       E("end_custom", "Pick the date in your journal's Hearts tab.", [flag("anniversary_mode_set"), {"type": "anniversary_mode", "with": "giver", "mode": "custom", "prompt": "date_picker"}]),
       E("end_game", "Your anniversaries follow the in-game year.", [flag("anniversary_mode_set"), {"type": "anniversary_mode", "with": "giver", "mode": "game"}])],
      tags=["anniversary"])

quest("anniversary/mark_the_calendar_players", "couple", "Mark the Calendar (Two Players)",
      "Player couples choose how anniversaries are counted. 'A date you choose' lets a real-life couple use their real anniversary.",
      GAME, {"partner": {"kind": "player"}, "relationship": rel("courting", None, P), "not_flags": ["anniversary_mode_set"]},
      [S("ask", "Our journals both have a new page: a calendar with a little heart on it.",
         [choice("mode", "Vote: how should your anniversaries be counted?", [
             opt("real", "Real-world date of when you started courting", "end_real"),
             opt("custom", "A date you type in together", "end_custom"),
             opt("game", "Every in-game year", "end_game")], vote="unanimous")])],
      [E("end_real", "Real calendar it is.", [flag("anniversary_mode_set"), {"type": "anniversary_mode", "with": P, "mode": "real"}]),
       E("end_custom", "Type your date into the Hearts tab.", [flag("anniversary_mode_set"), {"type": "anniversary_mode", "with": P, "mode": "custom", "prompt": "date_picker"}]),
       E("end_game", "In-game years it is.", [flag("anniversary_mode_set"), {"type": "anniversary_mode", "with": P, "mode": "game"}])],
      scope="couple", tags=["anniversary", "player_romance"])

A_REWARD = [aff(5)]


def anniv(id_, title_text, summary, date_key, min_stage, journal, objs, memory, extra_req=None, players=False):
    req = {"relationship": rel(min_stage, None, P if players else "giver")}
    if players:
        req["partner"] = {"kind": "player"}
    req.update(extra_req or {})
    quest(f"anniversary/{id_}", "couple" if players else "romance", title_text, summary,
          GAME if players else PARTNER, req,
          [S("day", journal, objs, None, mode="all")],
          rewards=([] if players else A_REWARD) + [mem(memory, "here")],
          scope="couple" if players else "solo",
          repeatable={"anniversary": date_key, "window_days": 3, "reminder_days_before": 1},
          tags=["anniversary"] + (["player_romance"] if players else []))


anniv("the_day_we_met", "The Day We Met", "Yearly: go back to where you first met.", "first_meeting", "courting",
      "A year since we met. I know exactly where we're going.",
      [goto("place", "Return to where you first met", {"memory": "first_meeting"}),
       interact("gift", "Exchange gifts", "give_gift", target="giver")], "anniversary_of_meeting")
anniv("courting", "Our Anniversary", "Yearly from the day you started courting. The partner plans something that fits their archetype.", "started_courting", "courting",
      "Our anniversary. They've been acting mysterious all week.",
      [custom("surprise", "Follow their surprise (planned to suit their archetype)", "anniversary_surprise", target="giver"),
       deliver("gift", "Give them an anniversary gift", f"#{MOD}:loved_gifts")], "anniversary_courting")
anniv("soulmates", "The Night We Promised", "Yearly from the day you became Soulmates: retell your vows where you made them.", "became_soulmates", "soulmate",
      "A year since our vows.",
      [goto("place", "Return to where you became Soulmates", {"memory": "soulmate_vow"}),
       interact("vows", "Say your vows again", "say_vows", target="giver")], "anniversary_soulmates")
anniv("wedding", "Our Wedding Anniversary", "Yearly from the wedding: return to the venue, exchange gifts, and the partner gives a keepsake for that year.", "wedding", "soulmate",
      "Another year married.",
      [goto("place", "Return to where you married", {"memory": "wedding"}),
       interact("gift", "Exchange anniversary gifts", "give_gift", target="giver"),
       has("keepsake", "Receive this year's keepsake", f"#{MOD}:anniversary_keepsakes", optional=True)], "anniversary_wedding",
      extra_req={"flags": ["married"]})
anniv("courting_players", "Our Anniversary (Two Players)", "Yearly from the day two players started courting.", "started_courting", "courting",
      "Our anniversary.",
      [together("together", "Spend time together", radius=8),
       interact("gift", "Exchange gifts", "give_gift", split=True)], "anniversary_courting", players=True)
anniv("wedding_players", "Our Wedding Anniversary (Two Players)", "Yearly from the wedding of two players.", "wedding", "soulmate",
      "Another year married.",
      [goto("place", "Return to where you married", {"memory": "wedding"}),
       together("together", "Be there together", radius=8),
       interact("gift", "Exchange gifts", "give_gift", split=True)], "anniversary_wedding", extra_req={"flags": ["married"]}, players=True)

quest("anniversary/belated", "romance", "Better Late Than Never",
      "If the player misses an anniversary, the partner kept their gift. No penalty: just a chance to celebrate late.",
      PARTNER, {"trigger": "anniversary_missed", "relationship": rel("courting")},
      [S("missed", "I missed our anniversary. They didn't say a word, but there's a wrapped gift on the table with my name on it.",
         [talk("sorry", "Say sorry"),
          bake("treat", "Bake them something to celebrate late", f"#{MOD}:desserts"),
          interact("celebrate", "Celebrate anyway", "share_meal", target="giver")], None, mode="all")],
      rewards=[aff(5), mem("belated_anniversary")], tags=["anniversary"])

quest("anniversary/milestone", "romance", "Five Years",
      "Every fifth anniversary (courting or wedding): a bigger celebration with friends, and a special keepsake.",
      PARTNER, {"relationship": rel("beloved"), "anniversary_number_multiple_of": 5},
      [S("party", "Five years. Our friends insisted on a party.",
         [bake("cake", "Bake a celebration cake", f"{MOD}:wedding_cake"),
          talk("guests", "Invite friends", npc={"relation": "player_friends"}, count=3),
          interact("dance", "Dance together in front of everyone", "slow_dance", target="giver")], None, mode="all")],
      rewards=[aff(10), item(f"{MOD}:milestone_keepsake"), mem("milestone_anniversary", "here")],
      repeatable={"anniversary": "started_courting_or_wedding", "every_years": 5, "window_days": 7},
      tags=["anniversary"])
