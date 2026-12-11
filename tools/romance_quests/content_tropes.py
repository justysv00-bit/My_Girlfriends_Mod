"""Quests inspired by the most popular harem and reverse harem anime (researched 11 Dec 2026).
Only genre tropes are used (fake dating, a childhood promise, a tutor and siblings, a debt worked off at a
fancy club, a family with a secret, the misjudged 'villain', friendly rival suitors, a song for someone,
joining a noble's household, a reunion after years). No characters, names, scenes or lines are copied.
Everything respects MGM's rules: consent, no secret cheating, same-faction partners, PG-13."""
from dsl import *  # noqa: F401,F403

SAME = {"same_faction_as_partners": True, "available": True}

quest("events/pretend_partner", "romance", "Just Pretend",
      "Fake relationship (a favourite harem and rom-com trope): a friend asks you to pretend to court them, to escape an arranged match or calm a worried grandparent. It can turn real. Only offered if you're single, or open with every partner told.",
      CANDIDATE, {"giver": SAME, "relationship": rel("friend", "confidant"), "player": {"can_take_partner": True}},
      [S("ask", "\"Pretend to court me. Just for a week. My family has picked someone for me and I need them to back off.\"",
         [choice("agree", "Do you agree?", [
             opt("yes", "\"Fine. One week.\"", "act"),
             opt("no", "\"I can't lie to your family.\"", "end_no")])]),
       S("act", "Holding hands in front of {their} relatives. Laughing at each other's jokes on cue. It's getting harder to tell what's pretend.",
         [interact("hands", "Hold hands where the family can see", "hold_hands", target="giver"),
          talk("family", "Convince {their} family over dinner", npc={"role": "family_head", "of": "giver"}),
          interact("date", "Go on a 'fake' date", "walk_together", target="giver", time={"window": "sunset"})], "end_of_week", mode="all"),
       S("end_of_week", "The week is over. {They} looked at me for a long moment and said, \"So. That was pretend. Right?\"",
         [choice("truth", "Was it?", [
             opt("real", "\"It stopped being pretend days ago.\"", "end_real"),
             opt("friends", "\"It was. You're a good friend.\"", "end_friends"),
             opt("tease", "\"Ask me again next week.\"", "end_tease")])])],
      [E("end_real", "Fake no longer.", [to_stage("courting"), mem("just_pretend", "here")]),
       E("end_friends", "The best of friends, and an excellent liar.", [aff(8), mem("just_pretend")]),
       E("end_tease", "{They} laughed and absolutely asked again next week.", [aff(10), flag("may_court"), mem("just_pretend")]),
       E("end_no", "{They} understood. Mostly.", [aff(-2)])],
      tags=["trope", "fake_dating"])

quest("events/the_other_half", "romance", "The Other Half",
      "Childhood-promise trope, MGM style: you find half of an old carved token. Somewhere in your faction, someone carries the other half. Who is it?",
      {"game": "romance"}, {"player": {"can_take_partner": True}, "trigger": "found_half_token"},
      [S("found", "Half a carved wooden heart, very old, with a broken edge. There's a name scratched on it, too worn to read.",
         [has("token", "Keep the half token", f"{MOD}:half_carved_heart"),
          talk("carver", "Ask the old carver who made it", npc={"role": "tinker", "settlement": "nearest_any"})], "search", mode="all"),
       S("search", "The carver made a dozen of these, years ago, for a festival. Three people in this region still have their halves.",
         [custom("compare", "Find three people with matching halves and compare edges", "match_token", candidates=3, filter="same_faction_as_partners")], "match"),
       S("match", "The edges fit perfectly. {They} went very quiet, then smiled. \"I always wondered who had the other half.\"",
         [choice("now", "What now?", [
             opt("keep", "\"Want to find out what it means?\"", "end_spark"),
             opt("give", "Give {them} your half, so the heart is whole", "end_whole")])])],
      [E("end_spark", "A new story with an old beginning.", [aff(15), flag("fated"), mem("the_other_half", "here")]),
       E("end_whole", "The heart is whole again. So is something else.", [aff(12), item(f"{MOD}:whole_carved_heart"), mem("the_other_half", "here")])],
      tags=["trope", "fated_meeting"])

quest("friend/the_study_group", "romance", "The Study Group",
      "Tutor-and-siblings trope: a noble house hires you to tutor three siblings with very different personalities. Lessons, chaos, and maybe a romance candidate (adults only; they're students at the academy, not children).",
      {"role": "house_elder", "settlement": "nearest_faction_town"}, {"player": {"min_level": 5}},
      [S("hired", "A noble house needs a tutor for three grown siblings who have driven off every teacher so far. The pay is very good. I can see why.",
         [talk("meet", "Meet the three siblings", npc={"spawned": "sibling_trio"})], "win_over"),
       S("win_over", "The proud one won't listen, the sleepy one won't wake up, and the sweet one keeps bringing snacks instead of homework.",
         [custom("proud", "Win the proud one over by beating them at their best subject", "sibling_challenge", sibling=1),
          interact("sleepy", "Make a lesson the sleepy one actually enjoys (stargazing counts as astronomy)", "stargaze", target={"spawned": "sibling_2"}, time={"window": "night"}),
          bake("snacks", "Bake study snacks with the sweet one", f"#{MOD}:desserts", target={"spawned": "sibling_3"})], "exam", mode="all"),
       S("exam", "Exam day. They all passed. They're throwing me a party I didn't ask for.",
         [interact("party", "Enjoy the party", "share_meal", target={"spawned": "sibling_trio"}),
          choice("closest", "Who did you grow closest to?", [
              opt("proud", "The proud one", "end_close"),
              opt("sleepy", "The sleepy one", "end_close"),
              opt("sweet", "The sweet one", "end_close"),
              opt("all", "All three, as friends", "end_friends")])], mode="all")],
      [E("end_close", "One of them is now a romance candidate, and all three are your friends.", [rep("giver_faction", 10), {"type": "make_romanceable", "npc": "chosen_sibling", "stage": "friend"}, mem("the_study_group")]),
       E("end_friends", "Three new friends and a reputation as the best tutor in town.", [rep("giver_faction", 15), mem("the_study_group")])],
      tags=["trope", "tutor"])

quest("kingdom/the_velvet_salon", "romance", "The Velvet Salon",
      "Debt-at-a-fancy-club trope: you break a priceless vase at an elegant vampire salon and work off the debt as a host. Several charming courtiers take an interest. Fully PG: hosting means conversation, tea and music.",
      {"role": "salon_owner", "settlement": "vampire_capital"}, {"player": {"visited_settlement": "vampire_capital"}},
      [S("crash", "I backed into a pedestal and a vase older than most kingdoms hit the floor. The salon's owner smiled terrifyingly. \"You'll work it off.\"",
         [talk("owner", "Hear the terms", npc={"role": "salon_owner"})], "work"),
       S("work", "Pour tea, make conversation, play cards, don't break anything else. The other hosts are very charming and very amused.",
         [custom("guests", "Host 10 guests (conversation mini-game)", "host_guests", count=10),
          interact("tea", "Serve tea without spilling", "serve_tea", count=5),
          talk("hosts", "Get to know the other hosts", npc={"role": "salon_host"}, count=3)], "gala", mode="all"),
       S("gala", "The salon's gala night. My debt is nearly paid, and three of the hosts asked to be my partner for the closing dance.",
         [choice("dance", "Who do you dance with?", [
             opt("one", "Pick one of them", "end_one"),
             opt("all", "Dance with each of them in turn", "end_all"),
             opt("owner", "Ask the terrifying owner instead", "end_owner")])])],
      [E("end_one", "Debt paid. And someone special asked to see you again.", [{"type": "make_romanceable", "npc": "chosen_host", "stage": "curious"}, rep("vampire", 10), mem("the_velvet_salon")]),
       E("end_all", "Debt paid, three new friends, and a lot of gossip.", [rep("vampire", 15), mem("the_velvet_salon")]),
       E("end_owner", "The owner laughed for the first time in a century and forgave the rest of the debt.", [rep("vampire", 20), title("Darling of the Salon"), mem("the_velvet_salon")])],
      tags=["trope", "vampire_partner"])

quest("family/a_house_of_secrets", "romance", "A House of Secrets",
      "Living-with-a-secretive-family trope: you take a room with a werewolf family who hide a sorrow. Help each of them, one by one, and find a home.",
      {"role": "family_head", "settlement": "nearest_werewolf_town"}, {"player": {"needs_lodging": True}},
      [S("room", "A spare room in exchange for chores. The family is warm, but every one of them is carrying something heavy, and nobody talks about the empty chair at the table.",
         [interact("chores", "Do your chores for a week", "household_chore", count=7)], "listen"),
       S("listen", "Little by little, they started to talk to me.",
         [custom("each", "Help three family members with their private worries", "family_member_story", count=3)], "chair"),
       S("chair", "The empty chair belonged to someone they lost to the Hunters. Tonight they asked me to sit in it.",
         [choice("sit", "Do you sit?", [
             opt("sit", "Sit down, and share the meal", "end_home"),
             opt("honour", "Leave it empty, and light a candle for them together", "end_home")])])],
      [E("end_home", "You found a family. One of them may become more than family-by-choice.", [rep("werewolf", 15), {"type": "make_romanceable", "npc": "family_member_closest", "stage": "friend"}, mem("a_house_of_secrets")])],
      tags=["trope", "werewolf_partner", "found_family"])

quest("rival/the_villain_of_the_story", "romance", "The Villain of the Story",
      "Misjudged-'villain' trope: a rumour paints you as a scheming troublemaker at court. Avoid the 'bad endings' by being kind to everyone, and win several hearts without trying.",
      {"game": "romance"}, {"trigger": "court_rumour_about_player"},
      [S("rumour", "Everyone at court thinks I'm plotting something. Apparently I'm the villain now. I don't even know how to plot.",
         [talk("who", "Find out who started the rumour", npc={"role": "courtier", "settlement": "giver_faction_capital"})], "kindness"),
       S("kindness", "Plan: be so relentlessly kind that the rumour falls apart.",
         [deliver("gifts", "Give small gifts to five courtiers", f"#{MOD}:small_gifts", 5, npc={"role": "courtier", "distinct": 5}),
          custom("help", "Help the rumour-starter when they get into trouble", "help_rival"),
          bake("party", "Throw a garden party with home-baked treats", f"#{MOD}:desserts", 5)], "turn", mode="all"),
       S("turn", "The rumour is dead. Somehow, several courtiers have started blushing when I walk past.",
         [choice("now", "What do you make of it?", [
             opt("oblivious", "Have absolutely no idea why", "end_oblivious"),
             opt("notice", "Notice, and smile back at one of them", "end_notice")])])],
      [E("end_oblivious", "Everyone at court likes you. You remain charmingly confused.", [rep("giver_faction", 20), {"type": "affection_group", "group": "courtiers_helped", "amount": 8}]),
       E("end_notice", "One smile, returned.", [rep("giver_faction", 15), {"type": "make_romanceable", "npc": "chosen_courtier", "stage": "curious"}])],
      tags=["trope", "rival"])

quest("events/friendly_rivals", "romance", "May the Best Date Win",
      "Friendly competing-suitors trope: two or three NPCs from the same faction each plan a date to win you over. You can choose one, or (if multiple relationships are on and your partners agree) more than one, or simply stay friends.",
      {"game": "romance"}, {"suitors_min": 2, "suitors_same_faction": True, "player": {"can_take_partner": True}},
      [S("contest", "Two (maybe three) people have noticed each other noticing me, and decided to settle it like adults: whoever plans the best date wins. I was not consulted.",
         [custom("dates", "Go on each suitor's date", "suitor_dates", count="all_suitors")], "verdict"),
       S("verdict", "Everyone is waiting for my verdict. Nobody's even pretending not to be.",
         [choice("pick", "Your verdict", [
             opt("one", "Choose one of them", "end_one"),
             opt("several", "Choose more than one (they must all agree)", "end_several", **{"if": {"player_setting": "romance.allow_multiple"}}),
             opt("friends", "Choose none: you'd like to stay friends with all of them", "end_friends")])])],
      [E("end_one", "You chose. The others shook hands with the winner, mostly graciously.", [to_stage("courting", "chosen"), {"type": "affection_group", "group": "other_suitors", "amount": 3}]),
       E("end_several", "Everyone talked it through, and they all said yes.", [to_stage("courting", "chosen_all"), flag("open_relationship", "chosen_all")]),
       E("end_friends", "Friends with all of them. They're still competing to be your best friend.", [{"type": "affection_group", "group": "all_suitors", "amount": 5}])],
      tags=["trope", "rival_suitors"])

quest("events/a_song_for_you", "romance", "A Song for You",
      "Songwriter trope: write a song for a performer partner (or friend) to sing at the festival.",
      PARTNER, {"relationship": rel("friend"), "giver": {"archetype": ["wandering_bard", "charming_rogue", "court_heir", "wild_heart"]}},
      [S("ask", "{They}'ll sing at the festival, but {they} want{s} a song nobody's heard. {They} asked me to write it.",
         [interact("write", "Write the song together", "write_page", target="giver"),
          interact("rehearse", "Rehearse at night", "serenade", target="giver", time={"window": "night"})], "festival", mode="all"),
       S("festival", "The festival. The crowd is huge. {They} found my face in it and didn't look away.",
         [goto("stage", "Watch from the front", {"settlement": "giver_home", "district": "square"}),
          choice("duet", "{They} held out a hand to bring you on stage", [
              opt("duet", "Sing the last chorus together", "end_duet"),
              opt("watch", "Shake your head, smiling, and cheer", "end_watch")])], mode="all")],
      [E("end_duet", "The whole festival sang along.", [aff(10), mem("a_song_for_you", "here")]),
       E("end_watch", "{They} sang the last line straight to you.", [aff(10), mem("a_song_for_you", "here")])],
      tags=["trope"])

quest("kingdom/sworn_to_a_house", "romance", "Sworn to a House",
      "Joining-a-noble's-household trope: a vampire or werewolf heir invites you into their personal retinue. You gain a found family of retainers (friends first, maybe more) and the heir's protection.",
      {"npc": "faction_heir"}, {"relationship": rel("friend"), "player": {"rep_min": {"faction": "giver_faction", "tier": "friendly"}}},
      [S("offer", "The heir offered me a place in {their} household: a room, a crest, and a seat at {their} table.",
         [choice("accept", "Accept?", [
             opt("yes", "Accept and swear to the house", "retinue"),
             opt("no", "Politely decline", "end_no")])]),
       S("retinue", "The rest of the household eyed me like a new puppy. One of them challenged me to a duel on day one.",
         [custom("duel", "Win (or survive) the welcome duel", "romance_duel", rules="fair_three_hits"),
          talk("each", "Get to know each member of the household", npc={"role": "retainer", "of": "giver"}, count=4),
          interact("feast", "Join the household feast", "share_meal", target={"role": "retainer", "of": "giver"})], None, mode="all")],
      [E("end_no", "The offer stands, the heir says, whenever you change your mind.", [aff(3)])],
      rewards=[title("Sworn to a House"), rep("giver_faction", 15), unlock("household_retainers"), mem("sworn_to_a_house")],
      tags=["trope", "nobility"])

quest("events/long_time_no_see", "romance", "Long Time No See",
      "Reunion trope: a friend who left on a long journey comes back changed, and both of you wonder if it's more than friendship now.",
      CANDIDATE, {"relationship": rel("friend"), "giver": SAME, "trigger": "friend_returns_after_journey"},
      [S("back", "{They} came back after a whole season away. Taller somehow, or just surer of {themself}. {They} brought me something from every place {they} went.",
         [talk("hello", "Welcome {them} home"),
          interact("gifts", "Open the gifts together", "receive_gift", target="giver")], "talk", mode="all"),
       S("talk", "We talked until the fire went out. \"I thought about you the whole time,\" {they} said.",
         [choice("reply", "Reply", [
             opt("me_too", "\"I missed you more than I expected to.\"", "end_more"),
             opt("friend", "\"You're my best friend. I'm so glad you're back.\"", "end_friend")])])],
      [E("end_more", "Friendship, and maybe the start of something.", [aff(12), flag("may_court"), mem("long_time_no_see", "here")]),
       E("end_friend", "Best friends, and that's wonderful too.", [aff(8), mem("long_time_no_see")])],
      tags=["trope", "reunion"])
