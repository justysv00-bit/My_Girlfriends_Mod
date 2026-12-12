# My Girlfriend's Mod: Romance quests

The full set of romance quests for milestones **0.8.0 (vampires, werewolves & romance)** and **0.11 (player romance & marriage)**, written in the quest journal's JSON format (`docs/QUEST_JOURNAL.md`, section 6).

Written 11 Dec 2026. Status: **quest data in the repo**; the Java systems that run it come in 0.7 (quest journal), 0.8 (romance) and 0.11 (multiplayer).

- **224 quests**: 205 solo NPC romance quests, 19 couple-scope player romance quests. 10 of them are **Mature (R-rated)** and only show when Mature is on (section 3e).
- **12 love-interest archetypes**: 4 vampire, 4 werewolf, and 4 human (added 11 Dec 2026: the Hunter, the Village Healer, the Wandering Bard, the Guard Captain).
- **2,317 English strings** in a lang file, so every line can be translated later.
- Every file passes the generator's checks: stages connect, every ending can be reached, objective and reward types are known, no franchise names, standard quests stay PG-13 and Mature quests never describe intimate scenes explicitly.

Files in the repo:

| Path | What it is |
|---|---|
| `src/main/resources/data/my_girlfriends_mod/quest/romance/**.json` | The quests |
| `src/main/resources/assets/my_girlfriends_mod/lang/en_us.json` | All the quest text (keys `quest.my_girlfriends_mod.<quest>...`), merged in |
| `tools/romance_quests/` | The Python source the JSON is built from. Edit the text there, then run `python3 tools/romance_quests/build.py build/romance` to rebuild and re-check everything, and copy `data/` and the lang entries back in |

Rules followed throughout: romance with any gender, and multiple relationships only when the player opts in and every partner agrees (no secret cheating, ever), one player per romanceable NPC on a server, romance quests can be paused but never abandoned, kings, queens, lords and ladies are never romanceable (their heirs and courtiers are), every step up from Courting asks first, "Not yet" never costs affection, and nothing is copied from Twilight, The Vampire Diaries or Vampire Knight.

---

## 1. How the quests fit together

Quests are **templates**. A giver like `{"npc": "partner"}` or `{"npc": "romance_candidate"}` plus `requires` filters (species, archetype, rank, faction relation) means one file plays out with every matching NPC in every world. Add 50 romanceable NPCs to a server and the same 224 files cover all of them. The 0.11 AI story engine can write more variations in the same format.

A typical NPC romance runs:

```
Rival (opposite faction only) ── Bad Blood → Duel / Rescue / Secret → Stranger (+respect)
Stranger ── meeting quest: Something Different (human player) · Old Blood / A Familiar Scent (same species) · The New One (fledgling)
            · Across a Crowded Tavern (human + human) · The Hunter and the Hunted (monster + Hunter) · A Secret of My Own (monster + human)
Curious  ── First Favour (one per archetype) → Friend
Friend   ── Neutral Haven (optional) · reveal or Admit It (rivals) → Confidant · arc beat 1
Confidant── May I Court You? (You Are Enough for shy NPCs) → Courting
Courting ── firsts, dates, Sun Charm, events · archetype courtship → Beloved (kiss, embrace, or "not yet")
Beloved  ── Meet the Family (13 variants) → Devoted · arc beat 2 · love letter · jealousy · Two Suitors
Devoted  ── Two Keys (move in) · Pack Song · Peacemaker · arc beat 3 · Soulmate Trial → Soulmate
Soulmate ── Heart-Mark / Shared Cup / Same Blood · The Offer (turn, stay human, or not yet) · Forever, If You Want It (turn a human partner) · proposal → wedding
Yearly   ── Mark the Calendar picks real or in-game dates → the day we met, courting, Soulmate and wedding anniversaries, every 5th year a party
Anywhere ── quarrels, restraint/rage moments, Hunters, the Fallen, Cold Heart / Lost to the Moon, breakup → mending fences → second chance
```

---

## 2. Scenario coverage

| Scenario | Covered by |
|---|---|
| **Each of the 12 archetypes** | Own First Favour, own courtship, 3 personal arc beats each (5 quests per archetype), plus archetype-specific family quests for the Reluctant Alpha, Lone Wolf, Court Heir, Hunter and Wandering Bard |
| **Human love interests** (new) | Hunter, Village Healer, Wandering Bard, Guard Captain. Own events (`the_guild_or_you`, `too_many_potions`, `the_song_about_you`, `fever_night`, `raid_on_the_village`), dates (`harvest_festival`, `sparring`), families (`village_family`, `the_bards_troupe`, `the_hunters_lodge`) and `soulmate/trial_human` |
| **Human player + human** | `meet/across_the_tavern`, then the normal ladder; no transformation involved |
| **Vampire or werewolf player + human** | `meet/a_secret_of_my_own` (your own reveal), `meet/the_hunter_and_the_hunted`, `family/the_hunters_lodge` lodge vote, `turning/offer_to_partner` (the NPC decides; no is a happy ending) |
| **Human player + vampire** | `meet/something_different_vampire`, every vampire date and event, `turning/the_offer` → `turning/vampire` or `turning/mortal_heart` |
| **Human player + werewolf** | `meet/something_different_werewolf`, every werewolf date and event, `turning/the_offer` → `turning/werewolf` or `turning/mortal_heart` |
| **Vampire player + vampire** | `meet/kindred_vampire`, `soulmate/kindred_bond` (no turning needed) |
| **Werewolf player + werewolf** | `meet/kindred_werewolf`, `soulmate/kindred_bond` |
| **Newly turned player** | `meet/the_new_one` (mentor start), `turning/fledgling_nights`, `turning/first_moon`, `turning/old_friends_new_fangs` |
| **Cross faction** (other species, or a human sworn to the other kingdom) | The rival path, `family/across_the_border`, `turning/two_natures`, `kingdom/peacemaker`, `marriage/wedding_haven` |
| **Same faction** | Kindred meetings, `players/same_side`, the standard Meet the Family quests |
| **Rival / enemies to lovers** | `rival/bad_blood` → `the_duel` / `the_rescue` / `the_secret` → `admit_it`; `rival/old_wounds` makes peace with a bitter rival |
| **Partner's rank** | Commoner/courtier/knight (house elder or pack), lord's son or daughter (2 lord-and-lady quests), royal heir (2 royal quests + royal wedding) |
| **Player in the Hunters guild** | `events/divided_loyalties`; any couple can face `events/hunters_knock`; Hunter partners face `events/the_guild_or_you` |
| **Jealousy** | `events/jealousy_quiet` (vampire), `events/jealousy_loud` (werewolf), behind `romance.jealousy` |
| **Love triangle** | `events/two_suitors`: stay kindly, stay coldly, or end the current relationship honestly *before* anything starts. The suitor is always from another faction, so they can't become an extra partner. Nothing happens behind anyone's back |
| **Any gender** (new) | Every NPC line uses the NPC's own pronouns through grammar tokens (section 3b); players set their own pronouns and who they're interested in |
| **Multiple relationships** (new) | Opt-in per player. `open/lets_talk_about_us`, `open/they_ask_you`, `open/someone_new` (tell every partner first), `open/meeting_each_other`, `open/time_for_me`, `open/a_change_of_heart`, `open/closing_it`, `open/one_big_household`, `players/open_up`, `players/close_it` |
| **Another player already has the NPC** | `recovery/spoken_for` → `recovery/an_introduction` (matchmaker) |
| **Quarrels** | `events/quarrel` (NPC), `players/quarrel` (vote-based) |
| **Breakup** | `recovery/breakup_talk` (gentle, honest, blunt, or change your mind), `players/parting_ways` (mutual or one-sided; both keep a copy of the Memory Book) |
| **Heartbreak** | `recovery/mending_fences` (the heartbroken ex), `recovery/reconciliation` (after betrayal), `recovery/bake_yourself_better` (the player who got dumped) |
| **Getting back together** | `recovery/second_chance`, `players/second_chance` |
| **Grief and losing yourself** | `recovery/cold_heart` (vampire), `recovery/lost_to_the_moon` (werewolf version, new) |
| **Danger** | `events/restraint_moment`, `events/bring_them_back`, `events/rage_moment`, `events/at_their_bedside`, `events/hunt_for_the_fallen_*` |
| **Transformation** | Two-step consent, royal approval, crypt or grove rite, tutorials. Last-minute "stop" is always honoured. Staying human is a complete path with its own title |
| **Player turns player** | `players/the_turning`: level 30+, two-step consent from the human, and the supernatural player can also back out |
| **Marriage** | Player proposes or NPC proposes; 6 venues (Crimson Court, Moon Circle, Neutral Haven, village chapel, Hunters' lodge, royal); vow renewal; player weddings with a venue vote |
| **Anniversaries** (new) | `anniversary/mark_the_calendar` (and a two-player version) lets each couple count anniversaries by the **real-world calendar**, a **date they type in** (such as their real-life anniversary), or the **in-game year**. Yearly quests for the day you met, courting, becoming Soulmates and the wedding (NPC and player couples), a reminder the day before, `belated` if you miss one (never a penalty), and a bigger `milestone` party every 5th year |

---

## 3. Format additions the quest system needs

The quests stay within the journal format but use some keys the journal doc doesn't define yet. The romance code would register these (the journal already plans registries for objective and reward types):

**`requires`**: `player` (species, `has_partner`, guild, `min_species_level` / `max_species_level`, `heartbroken`, `recently_transformed`), `giver` (species, archetype, `not_archetype`, rank, trait, `available`, `faction_relation` = same / cross / outsider), `partner.kind` (npc / player), `both_players`, `flags` / `not_flags`, `not_memory`, `any_of`, `trigger` (the event that offers the quest, e.g. `partner_jealous`), `config` and `player_setting` (server and per-player toggles), `not_betrayed_days`, `cooldown_days_since_breakup`.

**Givers**: `romance_candidate`, `partner`, `ex_partner`, `partner_or_ex`, `rival_suitor`, `matchmade_candidate`, `friend_from_other_faction`, and `{"game": "romance"}` for player-couple quests.

**Locations**: `district` inside a settlement (ballroom, moon_circle, den, crypts and so on), `memory` (first_date, wedding, favourite_place, any) with a `fallback`, `biome` / `biome_tag`, `near_block_tag`.

**Choices**: `resolved_by: "game"` with `if` conditions on options (used for the NPC's own answer, such as the shy trait or whether they forgive you); couple voting modes (`unanimous`, `unanimous_yes_else_first_no`, `secret_each`, `voter`); `cost` on an option.

**Rewards** beyond the journal's list: `title`, `badge`, `flag` / `clear_flag`, `unlock`, `meter` (restraint, humanity, rage), `start_quest`, `relationship_end` (ended_kindly, ended_badly, switched, paused), `transform`, `marriage`, `xp`, `anniversary_mode` (real / custom / game).

**Anniversaries**: the romance system records `first_meeting`, `started_courting`, `became_soulmates` and `wedding` for every couple. Anniversary quests use `"repeatable": {"anniversary": "wedding", "window_days": 3, "reminder_days_before": 1}` instead of a cooldown. Server config `romance.anniversaries.game_year_days` (default 96) sets the in-game year; the real-calendar modes use the server clock. The Hearts tab shows each couple's dates and has the date picker for the custom mode.

**Objective types**: unchanged; every quest uses only the journal's 18 types. One-off beats use `custom` with a named hook (45 hooks, e.g. `romance_duel`, `court_etiquette`, `pack_hunt`, `memory_retelling`, `transform_complete`).

---

## 3b. Any gender: pronouns and dialogue (added 11 Dec 2026)

**Players** set, on the first page of the Hearts tab: their pronouns (he, she, they, or custom), the word partners use for them (boyfriend, girlfriend, partner, husband, wife, spouse, or custom), and who they're interested in (anyone by default, or any set of genders). That filter only hides romance options; friendships are unchanged.

**NPCs** generate with a mix of genders and their own pronouns (server config `romance.npc_gender_mix`, default mixed). By default every romanceable NPC is open to a player of any gender (`romance.npc_attraction = any`); `varied` gives each NPC their own preferences instead.

**Dialogue** uses grammar tokens that the game fills in from the NPC's pronouns, so one line works for everyone:

| Token | he | she | they |
|---|---|---|---|
| `{they}` `{them}` `{their}` `{theirs}` `{themself}` | he, him, his, his, himself | she, her, her, hers, herself | they, them, their, theirs, themself |
| `{theyre}` `{theyve}` | he's, he's | she's, she's | they're, they've |
| verb endings `want{s}`, `miss{es}`, `carr{ies}` | wants, misses, carries | wants, misses, carries | want, miss, carry |
| `{is}` `{was}` `{has}` `{hasnt}` `{doesnt}` | is, was, has, hasn't, doesn't | same as he | are, were, have, haven't, don't |

Capitalised versions (`{They}`, `{Their}`, `{Theyre}`...) start a sentence. 143 lines use tokens; the build fails on any unknown token. Lines written with "they" in plain text were already written to read naturally for any gender. NPC dialogue outside quests (greetings, gossip, family members talking about you) uses the same tokens plus the player's chosen words, e.g. `{player_they}` and `{partner_word}`.

## 3c. Multiple relationships (added 11 Dec 2026)

Replaces "one partner at a time". It's a choice, never a loophole:

1. The player turns on **romance.allow_multiple** in their own settings (off by default). The server can turn the whole feature off (`romance.multiple_relationships`) and caps partners with `romance.max_partners` (default 3).
2. **Every current partner must agree** (`open/lets_talk_about_us`, or the NPC raises it in `open/they_ask_you`). Each NPC has a **relationship style** (exclusive, open, or curious) from their archetype and traits. Exclusive NPCs say no kindly, and the player chooses to stay exclusive or part ways. Saying no never costs affection.
3. **Every partner is told before someone new is courted** (`open/someone_new`). Until then "Ask to court" and romantic actions stay locked, so secret cheating is still impossible.
4. Anyone can change their mind (`open/a_change_of_heart`, `players/close_it`), and going back to one partner is handled kindly (`open/closing_it`).
5. Partners meet each other (`open/meeting_each_other`), can feel left out (`open/time_for_me`), and can all move in together (`open/one_big_household`).
6. **Marriage**: `requires.player.can_marry` is true when the player isn't married, or when every spouse agreed to an open relationship. Each marriage is its own relationship with its own wedding and anniversary.
7. **NPC dialogue reflects it**: partners mention each other by name, metamours who get on tease you together, exclusive NPCs who aren't your partner say "you already have someone", and jealousy and quarrel events check the relationship style before firing.
8. **Still one player per NPC** on a server (`romance.exclusive_npcs`): multiple relationships means one player with several partners, not several players sharing one NPC.
9. **All partners must be from the same faction** (decided by Justys, 11 Dec 2026). The factions are the vampire kingdom, the werewolf kingdom, and humans (free villagers and Hunters together). A player can have several vampire partners, or several werewolf partners, or several human ones, but never a mix. One partner on their own can still be from any faction, so forbidden cross-faction romance stays. The check is `same_faction_as_partners` on the new love interest, used by asking to court, `open/someone_new`, second chances, the matchmaker and player courting. A player partner's faction is their species. Turning a human partner into a vampire or werewolf is blocked if it would leave the player's partners in two factions (`partners_same_faction_after`).

**Change needed in `docs/QUEST_JOURNAL.md` section 5.3**: replace "One romance at a time (no cheating), for players too" with the rules above. Keep "NPC partners are faithful": an NPC never starts romance with anyone else unless their player partner agreed to an open relationship. Replace the "has_partner" lock with `can_take_partner` (single, or open with every partner informed and under `romance.max_partners`), and require every partner to be from the same faction. The Hearts tab pins *all* current partners at the top.

---

## 3d. Ideas from harem and reverse harem anime (researched 11 Dec 2026)

Justys asked for the top 5 most popular **harem** and **reverse harem** anime to be used for dialogue and quest ideas. Rankings come from [Sportskeeda's most popular harem list](https://sportskeeda.com/anime/10-popular-harem-anime-ranked) and [Sportskeeda's iconic reverse harem list](https://www.sportskeeda.com/anime/10-iconic-reverse-harem-anime-need-watch-ranked), checked against [Ranker's reverse harem list](https://www.ranker.com/list/best-reverse-harem-anime/anna-lindwasser) and [Otaku USA's reader ranking](https://otakuusamagazine.com/top-20-best-harem-anime-ranked-by-readers/). Same rule as the vampire research: **tropes only**. No names, characters, scenes or lines, and the build fails if any of their character names show up.

| Rank | Harem | What fans love | Reverse harem | What fans love |
|---|---|---|---|---|
| 1 | High School DxD | Being taken into a powerful noble's household; loyal found family | Ouran High School Host Club | Working off a debt at an elegant club; a cast of very different charmers |
| 2 | The 100 Girlfriends Who Really Love You | Every partner is happy and friends with the others; instant "fated" sparks | Fruits Basket | Moving in with a family hiding a sorrow; healing each member |
| 3 | Nisekoi | Fake relationship turning real; a childhood promise and a keepsake | My Next Life as a Villainess | A misjudged "villain" whose kindness wins everyone over without noticing |
| 4 | The Quintessential Quintuplets | Tutoring siblings with clashing personalities; slow trust | Kiss Him, Not Me | Suitors competing in a friendly way with their own dates |
| 5 | Mushoku Tensei | Growing up alongside people; reunions after years apart | Uta no Prince-sama | Writing songs for performers; romance through music |

**Left out on purpose:** "accidental" groping gags and anything else without consent, and the *yandere* type (obsessive or violent love), which goes against MGM's "safe and sweet" rule. Diabolik Lovers (vampire brothers) was in the reverse harem lists but was skipped for the same reasons.

**10 new quests from these tropes** (all original, all following the consent and same-faction rules): `events/pretend_partner` (fake dating), `events/the_other_half` (half a carved heart; who has the other half?), `friend/the_study_group` (tutoring three grown noble siblings), `kingdom/the_velvet_salon` (work off a broken vase at a vampire salon), `family/a_house_of_secrets` (lodging with a grieving werewolf family), `rival/the_villain_of_the_story` (kill a court rumour with kindness), `events/friendly_rivals` (suitors compete with dates; pick one, several if open, or none), `events/a_song_for_you`, `kingdom/sworn_to_a_house` (join an heir's household), `events/long_time_no_see` (a friend comes home changed).

**New dialogue personalities** (added to the trait list, 2 per NPC alongside the existing traits). Sample lines are original MGM writing:

| Trait | Anime type it's based on | Meeting | Getting a compliment | Confessing | When you have other partners |
|---|---|---|---|---|---|
| **Prickly Sweet** | tsundere | "You're in my way. ...Fine, you can walk with me. Only because it's dark." | "Don't say things like that out loud!" | "If you tell anyone I said this, I'll deny it. I like you. A lot. There." | "They'd better treat you right, or they'll answer to me." |
| **Cool Surface** | kuudere | "Hm. You're new." | "...Thank you." (a tiny smile you almost miss) | "I've thought about this carefully. I would like to be yours." | "I'm not jealous. I simply noticed how long you spent with them." |
| **Quiet Bloom** | dandere | (hides behind a book) "H-hello." | (turns bright red, says nothing, saves the moment in the Memory Book) | A folded letter left in your pocket | "Could we have one evening, just us? I'd like that." |
| **Sunshine** | genki | "HI! You're new! Do you like pie? I have pie!" | "Really?! Say it again!" | "I like you! Like, LIKE you! Okay, bye!" (runs away, comes back) | "The more people to love you, the better!" |
| **Oblivious Heart** | the dense lead | "Everyone's so friendly here!" | "You're nice too!" (genuinely misses the hint) | Needs it spelled out. Twice. | "Wait, you three know each other? That's wonderful!" |
| **Smooth Talker** | the host / charmer | "Has anyone told you the moonlight suits you?" | "Oh, you've learned my tricks." | Drops the act entirely: "No lines. I just love you." | Charming to your other partners; flirts with you in front of them. |

These plug into the confession and jealousy dialogue the romance quests already have, so the same quest reads differently with each personality.

---

## 3e. Mature (R-rated) romance (added 11 Dec 2026)

Justys decided nothing in MGM has to be PG-13. The romance quests now have two layers:

- **Standard** (every quest except `mature/*`): the warm, PG-13 version.
- **Mature**: R-rated. Steamier flirting and kissing, nights together that are clearly implied and then cut away, a vampire partner drinking from the player as intimacy, stronger language, and darker, bloodier violence and backstory.

**How it's switched on**
- Server config `romance.mature` (default **on** for MGM's own worlds, so a public server can turn it off).
- Each player opts in with their own setting `romance.mature` and a one-time 18+ confirmation. Off by default, so nobody sees it by accident.
- A two-player quest only shows when **both** players have opted in. A group scene needs everyone present to opt in and say yes.

**Lines that stay the same at R:**
- Consent is still asked every time. Anyone can stop at any moment, and "not tonight" never costs affection. `mature/the_bite` gives a word to stop on ("dawn").
- **Intimate scenes cut away** ("fade to black") and pick up the next morning. They're implied, never described. The build fails if mature text uses explicit words.
- Every romanceable character is an adult.
- No cheating, same-faction partners, and no obsessive or violent "love".

**Mature quests (10):**

| Quest | What happens |
|---|---|
| `mature/stay_the_night` | The first night together (Beloved+), asked either way, cuts away, morning after |
| `mature/the_bite` | Vampire partner drinks from you, with consent, a stop word and a Restraint check (repeatable) |
| `mature/full_moon_fever` | Werewolf partner's full-moon night in the forest |
| `mature/hot_springs` | Steamy hot-spring date |
| `mature/wedding_night` | Carried over the threshold |
| `mature/after_the_fight` | Adrenaline after a bloody battle |
| `mature/the_old_hunger` | The partner shows you a massacre from their past; forgive, atone, or take time |
| `mature/drowning_sorrows` | Breakup night at the tavern: mead, table-top singing, a goat, a hangover |
| `mature/tangled_sheets` | Open relationships: a night with more than two people, only if every person says yes |
| `mature/players_stay_the_night` | Player couple version of Stay, both vote |

**Mature dialogue for the personalities** (used when Mature is on, alongside section 3d):

| Trait | Mature flirting line |
|---|---|
| Prickly Sweet | "Stop looking at me like that. ...I didn't say stop *doing* it." |
| Cool Surface | "I have been very patient. I'm done being patient." |
| Quiet Bloom | (whispering) "Could you... kiss me again? Longer?" |
| Sunshine | "Best. Night. EVER. Can we do it again? Tomorrow? Tonight?" |
| Oblivious Heart | "Oh! *Oh.* Oh, I see. Yes. Yes please." |
| Smooth Talker | "Careful. Keep smiling at me like that and we're not leaving this room." |
| Vampire, any | "Your heartbeat is very loud right now. I love it." |
| Werewolf, any | (a low growl) "Mine. If you'll have me." |

---

## 4. Content the quests refer to

**New items (37)**: antidote, bandage, blade_oil, blood_bottle, blood_wine_bottle, bonded_blood_gem, bonded_moonstone, braided_locket, carved_wooden_wolf, contract_with_your_name, cult_evidence, faded_journal_page, fever_tonic, formal_letter, friendship_bracelet, full_moon_pie, grandmothers_ring, herbal_poultice, honey_cake, house_key, house_relic, love_letter, love_letter_from_partner, memory_book, memory_book_copy, mended_music_box, milestone_keepsake, partner_note, recipe_note_honey_cake, red_rose, remedy_of_return, stolen_relic, sun_charm, wedding_arch, wedding_cake, wedding_ring, wolf_fur_tuft. Plus item tags such as `#desserts`, `#savoury_pies`, `#soups`, `#loved_gifts`, `#engagement_rings`, `#formal_wear`.

**Romance interactions (34)**: serenade, tend_wounds, walk_together, hold_hands, embrace, slow_dance, formal_dance, stargaze, picnic_sit, place_picnic_blanket, share_meal, read_aloud, deep_talk, compliment, give_gift, receive_gift, sit_together, light_fire, plant_together, howl, ride_partner, run_together, carriage_ride, swim_together, throw_snowball, tell_story, free_from_trap, offer_food, receive_mark, bond_rite, say_vows, write_page, place_shared_chest, chosen_date_activity.

**Memories (129)**: most quests write a Memory Book entry (`first_kiss`, `the_reveal`, `steady`, `wedding` and so on), which is what Cold Heart and Lost to the Moon draw on.

**Titles**: Peacemaker, Star-Crossed, Mortal Heart, Wed, Royal Consort, Royal Consort-to-be, Friend of the House, Pack of Two, Hunter of Monsters, Not People.

**Roles and places** the settlements system needs to provide: herbalist, tavern keeper, tinker, moneylender, healer, baker, elder, house elder, lord, lady, king, queen, steward, beta, alpha, seer, smith, archivist, master of revels, warden, hunter captain; and quest spawns like `clue/moonlit_cemetery`, `encounter/captors_camp`, `ruin/family_graves`.

---

## 5. Decisions (Justys, 11 Dec 2026)

1. **Human love interests: yes.** Added the Hunter, the Village Healer, the Wandering Bard and the Guard Captain. A Hunter and a vampire or werewolf player count as cross faction.
2. **Romance partners recover from injuries and never die** (`events/at_their_bedside`), the same as the royals.
3. **Kids and adoption: maybe later.** Not written yet. The quest format can take them when the mechanics are designed.
4. **Anniversary dates for players and their love interests: yes.** Each couple picks real-world dates, a date they type in, or in-game years (section 2 and section 3).

5. **Any gender and multiple relationships: yes.** Players can romance anyone, and can have more than one relationship if they choose, with every partner agreeing and all partners from the same faction (sections 3b and 3c). This replaces the earlier "one partner at a time" decision.

Still open: **Lost to the Moon** (the werewolf version of Cold Heart) and **Spoken For / An Introduction** (the matchmaker) are new ideas that aren't in the romance doc yet. Profession quests (cooking, fishing, skills and levels) are being done in a separate thread.

---

## 6. Quest catalogue

### First meetings and the secret reveal (8)

| Quest | Title | What it covers |
|---|---|---|
| `meet/a_secret_of_my_own` | A Secret of My Own | The reveal in reverse: a vampire or werewolf player has a human love interest who doesn't know what the player is. |
| `meet/across_the_tavern` | Across a Crowded Tavern | Human player meets a human love interest. No secrets, no fangs: just a full tavern and one free seat. |
| `meet/kindred_vampire` | Old Blood, New Blood | A vampire player meets a vampire candidate. No secret to uncover, so the first beat is recognition and a night out. |
| `meet/kindred_werewolf` | A Familiar Scent | A werewolf player meets a werewolf candidate: a scent on the wind, a race, and a howl at the end of it. |
| `meet/something_different_vampire` | Something Different About Them | A newcomer who is only ever seen after sunset. Human player, vampire candidate (romance doc 7.1). |
| `meet/something_different_werewolf` | Something Different About Them | A warm, restless stranger who vanishes every full moon. Human player, werewolf candidate (romance doc 7.1). |
| `meet/the_hunter_and_the_hunted` | The Hunter and the Hunted | A vampire or werewolf player meets a Hunter, who has a crossbow aimed at them. Prove you aren't the monster on their contract. |
| `meet/the_new_one` | The New One | A supernatural player meets a candidate of the same species who doesn't know the player was turned recently: a gentler mentoring start. |

### Rival path (enemies to lovers) (7)

| Quest | Title | What it covers |
|---|---|---|
| `rival/admit_it` | Admit It | The rival confession: the enemies-to-lovers payoff, with unique banter, at Confidant. |
| `rival/bad_blood` | Bad Blood | Opening of the enemies-to-lovers path: an opposite-faction NPC starts at Rival and makes it very clear. |
| `rival/old_wounds` | Old Wounds | Make peace with a bitter rival (after gloating, exposing them, or turning them down unkindly in Two Suitors). |
| `rival/the_duel` | First Blood (Figuratively) | Win the rival's respect in a fair duel. Duels stop at three clean hits; nobody is hurt badly. |
| `rival/the_rescue` | Wrong Place, Right Time | Rescue your rival from rogues or Hunters. Respect earned the hard way. |
| `rival/the_secret` | What They Do When No One Is Looking | Discover your rival's soft secret and decide whether to keep it. |
| `rival/the_villain_of_the_story` | The Villain of the Story | Misjudged-'villain' trope: a rumour paints you as a scheming troublemaker at court. Avoid the 'bad endings' by being kind to everyone, and win several hearts without trying. |

### Friendship: First Favour (13)

| Quest | Title | What it covers |
|---|---|---|
| `friend/first_favour_charming_rogue` | A Small Matter of Debt | Help the rogue settle a card debt without anyone getting stabbed. |
| `friend/first_favour_court_heir` | One Night Off | Help the court heir slip away from a formal dinner for one ordinary evening. |
| `friend/first_favour_guard_captain` | Night Watch | Stand a night watch on the village wall with the captain after a run of thefts. |
| `friend/first_favour_hunter` | Mind the Toxicity | Help the Hunter gather alchemy ingredients for the potions that keep them sharp. |
| `friend/first_favour_lone_wolf` | Smoke From the Chimney | Check on the lone wolf, who's sick in {their} isolated cabin. Help without pitying {them}. |
| `friend/first_favour_loyal_protector` | Raise the Roof | Help the protector rebuild a burnt-out shelter for a family that lost their home. |
| `friend/first_favour_melancholy_scholar` | The Missing Page | Find a lost page from the scholar's centuries-old journal. |
| `friend/first_favour_reluctant_alpha` | Supper for the Pack | Help the reluctant alpha feed the pack's young ones (a baking tie-in). |
| `friend/first_favour_restrained_aristocrat` | The Silent Music Box | Repair the aristocrat's antique music box, the only thing {they} kept from {their} human life. |
| `friend/first_favour_village_healer` | The Long Night Shift | Help the healer through a busy night of patients. |
| `friend/first_favour_wandering_bard` | The Missing Lute String | The bard snapped a string the night before a big performance. Find a replacement, then cheer loudest. |
| `friend/first_favour_wild_heart` | The Hawk With a Broken Wing | Nurse a wounded hawk back to health with the wild heart. |
| `friend/the_study_group` | The Study Group | Tutor-and-siblings trope: a noble house hires you to tutor three siblings with very different personalities. Lessons, chaos, and maybe a romance candidate (adults only; they're students at the academy, not children). |

### Personal growth arcs (36)

| Quest | Title | What it covers |
|---|---|---|
| `arc/charming_rogue_1` | The Joke That Wasn't | Personal growth beat 1 of 3 for the charming rogue archetype. |
| `arc/charming_rogue_2` | No Joke | Personal growth beat 2 of 3 for the charming rogue archetype. |
| `arc/charming_rogue_3` | The Honest Hand | Personal growth beat 3 of 3 for the charming rogue archetype. |
| `arc/court_heir_1` | Not Only a Title | Personal growth beat 1 of 3 for the court heir archetype. |
| `arc/court_heir_2` | The Arranged Match | Personal growth beat 2 of 3 for the court heir archetype. |
| `arc/court_heir_3` | Their Own Voice | Personal growth beat 3 of 3 for the court heir archetype. |
| `arc/guard_captain_1` | The Weight of the Badge | Personal growth beat 1 of 3 for the guard captain archetype. |
| `arc/guard_captain_2` | Training the Recruits | Personal growth beat 2 of 3 for the guard captain archetype. |
| `arc/guard_captain_3` | Off Duty | Personal growth beat 3 of 3 for the guard captain archetype. |
| `arc/hunter_1` | What the Potions Cost | Personal growth beat 1 of 3 for the hunter archetype. |
| `arc/hunter_2` | Not Every Monster | Personal growth beat 2 of 3 for the hunter archetype. |
| `arc/hunter_3` | Hanging Up the Crossbow | Personal growth beat 3 of 3 for the hunter archetype. |
| `arc/lone_wolf_1` | Why Alone | Personal growth beat 1 of 3 for the lone wolf archetype. |
| `arc/lone_wolf_2` | A Second Bowl | Personal growth beat 2 of 3 for the lone wolf archetype. |
| `arc/lone_wolf_3` | Pack of Two | Personal growth beat 3 of 3 for the lone wolf archetype. |
| `arc/loyal_protector_1` | Scars | Personal growth beat 1 of 3 for the loyal protector archetype. |
| `arc/loyal_protector_2` | Let Me Protect You Too | Personal growth beat 2 of 3 for the loyal protector archetype. |
| `arc/loyal_protector_3` | Calm Water | Personal growth beat 3 of 3 for the loyal protector archetype. |
| `arc/melancholy_scholar_1` | Pressed Flowers | Personal growth beat 1 of 3 for the melancholy scholar archetype. |
| `arc/melancholy_scholar_2` | A New Page | Personal growth beat 2 of 3 for the melancholy scholar archetype. |
| `arc/melancholy_scholar_3` | Letting the Past Rest | Personal growth beat 3 of 3 for the melancholy scholar archetype. |
| `arc/reluctant_alpha_1` | The Weight | Personal growth beat 1 of 3 for the reluctant alpha archetype. |
| `arc/reluctant_alpha_2` | Sharing the Load | Personal growth beat 2 of 3 for the reluctant alpha archetype. |
| `arc/reluctant_alpha_3` | A Night Off | Personal growth beat 3 of 3 for the reluctant alpha archetype. |
| `arc/restrained_aristocrat_1` | The Portrait | Personal growth beat 1 of 3 for the restrained aristocrat archetype. |
| `arc/restrained_aristocrat_2` | Steady Hands | Personal growth beat 2 of 3 for the restrained aristocrat archetype. |
| `arc/restrained_aristocrat_3` | Roses for the Living | Personal growth beat 3 of 3 for the restrained aristocrat archetype. |
| `arc/village_healer_1` | The One I Couldn't Save | Personal growth beat 1 of 3 for the village healer archetype. |
| `arc/village_healer_2` | Healer, Heal Yourself | Personal growth beat 2 of 3 for the village healer archetype. |
| `arc/village_healer_3` | The Apprentice | Personal growth beat 3 of 3 for the village healer archetype. |
| `arc/wandering_bard_1` | The Song They Never Finish | Personal growth beat 1 of 3 for the wandering bard archetype. |
| `arc/wandering_bard_2` | A Reason to Stay | Personal growth beat 2 of 3 for the wandering bard archetype. |
| `arc/wandering_bard_3` | The Last Verse | Personal growth beat 3 of 3 for the wandering bard archetype. |
| `arc/wild_heart_1` | The Map of Everywhere | Personal growth beat 1 of 3 for the wild heart archetype. |
| `arc/wild_heart_2` | Staying Put | Personal growth beat 2 of 3 for the wild heart archetype. |
| `arc/wild_heart_3` | Home Is a Person | Personal growth beat 3 of 3 for the wild heart archetype. |

### Asking to court (2)

| Quest | Title | What it covers |
|---|---|---|
| `courting/ask_to_court` | May I Court You? | The player asks a Confidant NPC to court. Handles the Not Good Enough trait (refuses the first time) and 'never mind' with no penalty. |
| `courting/you_are_enough` | You Are Enough | Follow-up for the Not Good Enough trait: show them, gently, that they're worth it. |

### Courtships (Courting to Beloved) (12)

| Quest | Title | What it covers |
|---|---|---|
| `courtship/charming_rogue` | The Heirloom Game | Win back the family ring the rogue lost at cards years ago. |
| `courtship/court_heir` | The Winter Ball | Accompany the court heir to the Winter Ball as their official guest, in front of the whole court. |
| `courtship/guard_captain` | The Festival Dance | The captain is off duty for once, at the village festival, and has been practising the dance in secret. |
| `courtship/hunter` | The Contract for Two | Take a dangerous contract together, then patch each other up by the fire afterwards. |
| `courtship/lone_wolf` | The Long Winter | Wait out a blizzard with the lone wolf in {their} cabin. Patience, quiet company, and the moon. |
| `courtship/loyal_protector` | A Place at the Forest's Edge | Build a cabin with the protector at the forest edge. |
| `courtship/melancholy_scholar` | A Taste {They} Remembers | Recreate a cake the scholar remembers from {their} human years. {They} can't eat it, but {they} can smell it. |
| `courtship/reluctant_alpha` | The Moot | Speak for the reluctant alpha at the pack council when the elders question {their} choice of you. |
| `courtship/restrained_aristocrat` | The Masquerade | Attend a masquerade in the Crimson Court with the aristocrat and survive the court's judgement. |
| `courtship/village_healer` | The Garden of Everything | Help the healer plant a herb garden that grows every remedy they know, then share supper in it. |
| `courtship/wandering_bard` | The Song You Wrote | The bard asks you to help write a song, then plays it in a packed tavern and won't say who it's about. |
| `courtship/wild_heart` | The Full-Moon Race | Win the full-moon race against the wild heart's packmates. |

### Firsts (5)

| Quest | Title | What it covers |
|---|---|---|
| `firsts/first_dance` | May I Have This Dance? | The first slow dance, near any music source. |
| `firsts/first_date` | Our First Date | Plan the first proper date. The player picks the kind of date; each records its own memory. |
| `firsts/first_hand_hold` | Fingers Laced | The first time holding hands. Plays once per couple and is saved in the Memory Book. |
| `firsts/first_kiss` | The First Kiss | For couples who said 'not yet' at the end of their courtship: the kiss, whenever the player is ready. |
| `firsts/love_letter` | A Letter for You | The partner's first love letter arrives (by bat for vampires, on the doorstep for werewolves). Writing back is optional. |

### Dates (repeatable) (18)

| Quest | Title | What it covers |
|---|---|---|
| `dates/bake_together` | Flour on Your Nose | Bake something together (ties into the baking system). |
| `dates/campfire_stories` | Campfire Stories | Stories with the pack around the fire. |
| `dates/carriage_ride` | A Carriage Between Estates | A carriage ride through the night between vampire estates. |
| `dates/carved_keepsake` | Carved for You | The partner carves you a little wooden keepsake while you keep them company. |
| `dates/fishing_trip` | The One That Got Away | A quiet fishing trip on a lake or river. |
| `dates/flower_field` | A Field of Flowers | Pick flowers together; they make you a flower crown. |
| `dates/full_moon_run` | Run With Me | Ride the wolf-form partner through the forest on the full moon. |
| `dates/glow_garden` | The Garden That Glows | The partner shows you their glowing underground garden. |
| `dates/harvest_festival` | Harvest Festival | The village harvest festival: games, pies, lanterns and a dance. |
| `dates/howling_contest` | Howling Contest | A ridiculous howling contest with the partner and the pack. |
| `dates/market_day` | Market Day | Wander a town market together and buy each other something small. |
| `dates/moonlit_balcony` | Moonlit Balcony | Late-night talks on a balcony. Vampire flavour. |
| `dates/night_opera` | A Night at the Opera | A performance in the capital's theatre, then a late supper they won't eat. |
| `dates/rainy_day` | Rainy Day In | Stay in on a rainy day: books, tea, and a crackling fire. |
| `dates/snow_day` | Snowball Ambush | A snowball fight in a snowy biome. Werewolf partners keep you warm. |
| `dates/sparring` | Sparring Partners | Friendly sparring in the training yard. Hunter and captain partners love it. |
| `dates/stargazing` | Under the Stars | Stargazing on a grassy hill, special lines on new and full moons. |
| `dates/swim_at_the_falls` | The Waterfall Pool | A swim at a hidden waterfall pool the partner found while running. |

### Relationship events (25)

| Quest | Title | What it covers |
|---|---|---|
| `events/a_song_for_you` | A Song for You | Songwriter trope: write a song for a performer partner (or friend) to sing at the festival. |
| `events/alphas_word` | The Alpha's Word | The pack alpha orders the werewolf partner to end things. Win the alpha over, or the partner challenges for rank (Reluctant Alpha partners face the High Alpha King instead). |
| `events/at_their_bedside` | At Their Bedside | The partner is gravely wounded (romanceable NPCs, like royals, recover rather than die). Bring a healer and stay with them. |
| `events/bring_them_back` | Bring Them Back | A vampire partner whose Restraint hit zero fled rather than risk hurting the player. Find them and bring them home. |
| `events/divided_loyalties` | Divided Loyalties | A player who joined the Hunters is courting a vampire or werewolf. The guild finds out. |
| `events/fever_night` | Fever Night | A fever sweeps the village and the healer partner needs the player all night. |
| `events/friendly_rivals` | May the Best Date Win | Friendly competing-suitors trope: two or three NPCs from the same faction each plan a date to win you over. You can choose one, or (if multiple relationships are on and your partners agree) more than one, or simply stay friends. |
| `events/hunt_for_the_fallen_vampire` | The Hunt for the Fallen | Hunters crossover (7.7): a feral vampire terrorising villages turns out to be someone the partner once knew. |
| `events/hunt_for_the_fallen_werewolf` | The Hunt for the Fallen | Hunters crossover (7.7): a rogue werewolf terrorising villages turns out to be someone the partner once knew. |
| `events/hunters_knock` | The Hunters Knock | Hunters come looking for the player's supernatural partner. Hide them, talk the Hunters down, or stand and fight. |
| `events/jealousy_loud` | Hackles Up | Werewolf-style jealousy: the partner confronts the player's harmless friend. Smooth it over. |
| `events/jealousy_quiet` | Polite Silence | Vampire-style jealousy: the partner goes quiet and writes stiff, formal letters. Reassure them. |
| `events/long_time_no_see` | Long Time No See | Reunion trope: a friend who left on a long journey comes back changed, and both of you wonder if it's more than friendship now. |
| `events/pack_song` | The Pack Song | Devoted to a werewolf: the player begins to hear the pack's shared voice (unlocks pack chat/messages). |
| `events/pretend_partner` | Just Pretend | Fake relationship (a favourite harem and rom-com trope): a friend asks you to pretend to court them, to escape an arranged match or calm a worried grandparent. It can turn real. Only offered if you're single, or open with every partner told. |
| `events/quarrel` | We Need to Talk | Partner disagrees with a player choice (sided with Hunters, broke a promise, took a reckless risk). Making up properly leaves affection higher than before. |
| `events/rage_moment` | Breathe | Werewolf partner's Rage spikes when the player is threatened; the player helps them come back down. |
| `events/raid_on_the_village` | Hold the Gate | Raiders attack the village and the guard captain partner holds the gate with the player beside them. |
| `events/restraint_moment` | Steady | Vampire 'dangerous devotion' beat: their Restraint drops near the injured player and recovers instead of breaking. |
| `events/sun_charm` | A Little Piece of Sun | Craft a sun charm so a vampire partner can walk with you by day. Big affection. |
| `events/the_guild_or_you` | The Guild or You | A Hunter partner's guild orders them to hunt the player (a vampire or werewolf). Help them fight it, or they leave the guild for you. |
| `events/the_other_half` | The Other Half | Childhood-promise trope, MGM style: you find half of an old carved token. Somewhere in your faction, someone carries the other half. Who is it? |
| `events/the_song_about_you` | The Song About You | The bard partner wrote a song about the player and plays it in public. |
| `events/too_many_potions` | Too Many Potions | The Hunter partner pushed their potion toxicity too far. Brew the antidote and keep watch. |
| `events/two_suitors` | Two Suitors | Optional rival-suitor chain (7.5): an opposite-species NPC falls for the player. Nothing happens behind the partner's back. Resolve kindly, coldly, or switch partners (ends the current relationship first). The suitor is always from another faction, so an open relationship can't take them on as an extra partner. |

### Meet the Family (14)

| Quest | Title | What it covers |
|---|---|---|
| `family/a_house_of_secrets` | A House of Secrets | Living-with-a-secretive-family trope: you take a room with a werewolf family who hide a sorrow. Help each of them, one by one, and find a home. |
| `family/across_the_border` | Meet the Family: The Enemy at the Table | Cross-faction couples (player is the other species, or sworn to the other kingdom): the partner's family distrusts the player. Extra trial; the Peacemaker title skips it. (Hunter partners use family/the_hunters_lodge instead.) |
| `family/lone_wolf_old_pack` | Meet the Family: The Pack {They} Left | The Lone Wolf has no pack to meet. Face the pack {they} left, and choose whether {they} rejoin{s} or starts a new one with you. |
| `family/meet_your_village` | Meet My People | Reverse Meet the Family: a human player brings their supernatural partner home to their village. Optional (doesn't gate Devoted). |
| `family/reluctant_alpha_elders` | Meet the Family: The Old Luna | Reluctant Alpha partner (not a royal heir): {they} lead{s} the pack, so the test comes from the elders and {their} mother, the old Luna. |
| `family/the_bards_troupe` | Meet the Family: The Troupe | The Wandering Bard's family is the travelling troupe that raised them. Win over a cart full of performers. |
| `family/the_hunters_lodge` | Meet the Family: The Lodge | A Hunter's family is their lodge. Their old mentor runs three trials. A vampire or werewolf player also faces a lodge vote. |
| `family/vampire_house` | Meet the Family: The House Elder | Vampire partner without noble rank: their house elder demands three trials (discretion, grace, courage). |
| `family/vampire_lords_house` | Meet the Family: The Lord and Lady | Partner is the son or daughter of a vampire lord and lady: the house must approve, with a political trial on top. |
| `family/vampire_royals` | Meet the Family: The Crimson Throne | Court Heir partner: meet the King and Queen (not romanceable). Royal approval is a three-night ordeal of court politics. |
| `family/village_family` | Meet the Family: Sunday Supper | Human partner (healer or guard captain) brings the player home to their village family: parents, siblings and a very nosy grandmother. |
| `family/werewolf_lords_house` | Meet the Family: The Lord and Lady | Partner is the son or daughter of a werewolf lord and lady: the house must approve, with a political trial on top. |
| `family/werewolf_pack` | Meet the Family: The Pack | Werewolf partner in a pack: the alpha tests loyalty (share a hunt, defend the den, share the pack fire). |
| `family/werewolf_royals` | Meet the Family: The Moonhold | Royal heir of the werewolf kingdom: earn the High Alpha King and the Luna's blessing at the Moon Circle. |

### Home (1)

| Quest | Title | What it covers |
|---|---|---|
| `home/moving_in` | Two Keys | Devoted: move in together. Choose your home, theirs, or build a new one. Unlocks shared chest and bed claim. |

### Multiple relationships (8)

| Quest | Title | What it covers |
|---|---|---|
| `open/a_change_of_heart` | A Change of Heart | A partner no longer wants an open relationship. Close it with them, or part ways kindly. Either is fine. |
| `open/closing_it` | Just Us | Going back to one partner. Each other partner gets an honest, kind conversation; they become heartbroken exes who can be friends again later. |
| `open/lets_talk_about_us` | Let's Talk About Us | The player asks a partner whether they'd be open to the player having more than one relationship. The NPC answers from their own relationship style. 'No' costs nothing. |
| `open/meeting_each_other` | Meeting Each Other | The player's partners meet each other for the first time over dinner. How they get on depends on their personalities. |
| `open/one_big_household` | One Big Household | Devoted partners who are friends with each other move in together: one home, one big table, one very full shared chest. |
| `open/someone_new` | Someone New | Before courting someone new, the player tells every current partner. Each reacts in character; anyone who has changed their mind can say so. The new person must be from the same faction as the current partners. |
| `open/they_ask_you` | A Question From {Them} | An NPC partner with an open relationship style asks the player whether they'd like an open relationship. The player decides; 'no' costs nothing. |
| `open/time_for_me` | Time for Me | A partner feels left out. Spend real time with just them. Repeatable; gives more affection than if it had never come up, like quarrels. |

### Kingdom-level (4)

| Quest | Title | What it covers |
|---|---|---|
| `kingdom/neutral_haven` | The Neutral Haven | Friend+ with any supernatural NPC: keep the peace at the truce abbey where humans, vampires and werewolves study (7.2). |
| `kingdom/peacemaker` | The Peacemaker | Devoted+: the two kingdoms edge toward war over a stolen relic. Expose the cult framing both sides and broker a summit (7.8). Reward: the Peacemaker title. |
| `kingdom/sworn_to_a_house` | Sworn to a House | Joining-a-noble's-household trope: a vampire or werewolf heir invites you into their personal retinue. You gain a found family of retainers (friends first, maybe more) and the heir's protection. |
| `kingdom/the_velvet_salon` | The Velvet Salon | Debt-at-a-fancy-club trope: you break a priceless vase at an elegant vampire salon and work off the debt as a host. Several charming courtiers take an interest. Fully PG: hosting means conversation, tea and music. |

### Breakups, heartbreak and recovery (9)

| Quest | Title | What it covers |
|---|---|---|
| `recovery/an_introduction` | An Introduction | The matchmaker's introduction: meet an available romanceable NPC who suits the player's tastes. |
| `recovery/bake_yourself_better` | Bake Yourself Better | For a player whose partner (NPC or player) ended things: friends rally round with a cosy recovery quest. No romance, just comfort. |
| `recovery/breakup_talk` | The Hardest Talk | The player ends a relationship with an NPC partner (needed before a new romance unless the player's relationships are open; there's no secret cheating). Married couples separate the same way. How it's said decides whether friendship survives. |
| `recovery/cold_heart` | Cold Heart | Vampire partner's Humanity fell too low after a loss; they've shut their feelings away. Bring them back with Memory Book keepsakes and a confession at the first date location (7.6). |
| `recovery/lost_to_the_moon` | Lost to the Moon | Werewolf counterpart to Cold Heart: after a loss, Rage swallows the partner and they won't shift back. Call them home before they turn rogue. |
| `recovery/mending_fences` | Mending Fences | After a breakup (or a Two Suitors switch), the heartbroken ex-partner slowly becomes a friend again. |
| `recovery/reconciliation` | Mend What I Broke | The player betrayed their partner's faction or broke a serious promise, triggering Heartbreak. Earn back trust. |
| `recovery/second_chance` | Second Chance | Rekindle a romance with an ex-partner, once you're both single, friends again, and enough time has passed. |
| `recovery/spoken_for` | Spoken For | Exclusive NPCs: the NPC the player likes is already courting another player. Friendship stays open, and a matchmaker points the player elsewhere. |

### Soulmate (7)

| Quest | Title | What it covers |
|---|---|---|
| `soulmate/heart_mark` | The Heart-Mark | Werewolf Soulmates: the partner's mark appears on the player (pack protects them, rogues hesitate, partner can sense their direction). Strictly mutual. |
| `soulmate/kindred_bond` | Same Blood, Same Moon | Soulmates who are already the same species (vampire+vampire, werewolf+werewolf): no turning needed. A bonding rite in their own tradition instead. |
| `soulmate/ready_now` | Whenever You're Ready | For players who said 'not yet' at the end of a Soulmate Trial: say yes whenever they're ready. |
| `soulmate/the_shared_cup` | The Shared Cup | Vampire Soulmates: the partner asks once, gently, to share the old bond ritual: one drop each in a cup of wine. Yes and no are both happy endings. |
| `soulmate/trial_human` | Soulmate Trial | Devoted -> Soulmate with a human partner: a braided keepsake, an abduction by bandits or cultists, a rescue, a vow, and consent. |
| `soulmate/trial_vampire` | Soulmate Trial | Devoted -> Soulmate with a vampire partner (7.9): a bonded keepsake, a separation, a rescue, a vow, and a clear consent prompt. |
| `soulmate/trial_werewolf` | Soulmate Trial | Devoted -> Soulmate with a werewolf partner (7.9): a bonded keepsake, a separation, a rescue, a vow, and a clear consent prompt. |

### Transformation (10)

| Quest | Title | What it covers |
|---|---|---|
| `turning/first_moon` | First Moon | Werewolf tutorial chain with the partner and pack: rage, moon phases, silver, and running together. |
| `turning/fledgling_nights` | Fledgling Nights | Vampire tutorial chain with the partner: thirst, sunlight, restraint, and first flight with the bats. |
| `turning/mortal_heart` | A Mortal Heart | Staying human with a supernatural Soulmate is a complete path, not a lesser one. A sunlit promise and the Mortal Heart title. |
| `turning/offer_to_partner` | Forever, If You Want It | A vampire or werewolf player (level 30+) offers to turn their human Soulmate NPC. The NPC decides for themselves: many say yes, Hunters rarely do unless they've left the guild, and no is a happy ending too. |
| `turning/old_friends_new_fangs` | Old Friends, New Fangs | After turning, the other faction sees the player as an enemy (Peacemaker softens it). Keep one friendship from the other side alive. |
| `turning/royal_approval` | By Royal Leave | Turning needs the crown's approval (kingdoms doc): petition the King and Queen of the partner's kingdom. |
| `turning/the_offer` | The Offer | After Soulmate, a human player is offered transformation into the partner's species. Never automatic; staying human is a full, happy path. |
| `turning/two_natures` | Two Natures | Cross-species Soulmates (vampire player + werewolf partner, or the reverse). Neither can turn the other; learn to live with both natures. |
| `turning/vampire` | The Long Night | Vampire transformation: a ritual in the partner's ancestral crypt, three nights without ordinary food, and waking as a fledgling. |
| `turning/werewolf` | Under the Full Moon | Werewolf transformation: a bite given under the full moon at a sacred grove, the first wild shift, and the pack helping you learn control. |

### Marriage (10)

| Quest | Title | What it covers |
|---|---|---|
| `marriage/plan_the_wedding` | Planning the Wedding | Choose the venue. Options depend on species, rank and titles. |
| `marriage/proposal_npc` | They Asked First | A Soulmate NPC proposes to the player. 'Not yet' costs nothing. |
| `marriage/proposal_player` | Will You? | The player proposes to a Soulmate NPC with a crafted ring. Then plan the wedding. |
| `marriage/vow_renewal` | Say It Again | Renew your vows after at least one anniversary, somewhere new. |
| `marriage/wedding_court` | A Night Wedding | Night wedding in the Crimson Court's glowing garden. |
| `marriage/wedding_haven` | A Wedding for Everyone | Wedding at the Neutral Haven: guests from both kingdoms under the truce. Great for cross-faction couples. |
| `marriage/wedding_lodge` | Crossed Blades | Wedding at a Hunters' lodge for a Hunter partner (or a Hunter player): the guild forms an arch of silver blades. |
| `marriage/wedding_moon_circle` | Wed Under the Moon | Werewolf wedding at the Moon Circle, the pack howling at the end. |
| `marriage/wedding_royal` | A Royal Wedding | Royal heir partner: a wedding in the capital, the King and Queen present. A server-wide event if enabled. |
| `marriage/wedding_village` | A Village Wedding | A small, sweet wedding in the player's home village chapel. |

### Anniversaries (10)

| Quest | Title | What it covers |
|---|---|---|
| `anniversary/belated` | Better Late Than Never | If the player misses an anniversary, the partner kept their gift. No penalty: just a chance to celebrate late. |
| `anniversary/courting` | Our Anniversary | Yearly from the day you started courting. The partner plans something that fits their archetype. |
| `anniversary/courting_players` | Our Anniversary (Two Players) | Yearly from the day two players started courting. |
| `anniversary/mark_the_calendar` | Mark the Calendar | When courting starts, the partner asks how you'd like to count your anniversaries. Changeable later from the Hearts tab. |
| `anniversary/mark_the_calendar_players` | Mark the Calendar (Two Players) | Player couples choose how anniversaries are counted. 'A date you choose' lets a real-life couple use their real anniversary. |
| `anniversary/milestone` | Five Years | Every fifth anniversary (courting or wedding): a bigger celebration with friends, and a special keepsake. |
| `anniversary/soulmates` | The Night We Promised | Yearly from the day you became Soulmates: retell your vows where you made them. |
| `anniversary/the_day_we_met` | The Day We Met | Yearly: go back to where you first met. |
| `anniversary/wedding` | Our Wedding Anniversary | Yearly from the wedding: return to the venue, exchange gifts, and the partner gives a keepsake for that year. |
| `anniversary/wedding_players` | Our Wedding Anniversary (Two Players) | Yearly from the wedding of two players. |

### Player and player (couple scope) (15)

| Quest | Title | What it covers |
|---|---|---|
| `players/ask_to_court` | Courting, Officially | Two players who are Confidants agree to court. Mutual request; either can decline with no penalty. Both must be single. |
| `players/close_it` | Just Us Again (Two Players) | Either player can close an open player relationship at any time. The other chooses to stay exclusive or part ways. |
| `players/first_date` | Our First Date (Two Players) | First date for player couples: each player secretly picks an activity; if they match, a bonus memory. |
| `players/memory_book` | One Book, Two Hearts | Player couples craft their shared Memory Book together (each writes the first page). |
| `players/mixed_blood` | Mortal and Immortal | A human player courting a vampire or werewolf player: protect the human from the dangers of the supernatural side. |
| `players/open_up` | Opening Up (Two Players) | Two player partners vote on an open relationship. Both must say yes; either can say no with no penalty, and either can close it again later. |
| `players/parting_ways` | Parting Ways | Either player can end a player relationship (married or not). Mutual or one-sided, with no penalties beyond the relationship ending. Both keep a copy of the Memory Book. |
| `players/proposal` | Will You? (Two Players) | Player proposals: crafted ring, then the proposed-to player answers privately. |
| `players/quarrel` | We Need to Talk (Two Players) | Player couples disagree about a quest choice. A 'talk it over' step: either player can change their vote; no one forces the outcome. |
| `players/same_side` | Side by Side | Two players of the same species or kingdom (or two humans): a joint faction quest as a couple. |
| `players/second_chance` | Second Chance (Two Players) | Two former player partners, both single, agree to try again. Both must opt in; the old Memory Book pages come back. |
| `players/soulmate_trial` | Soulmate Trial (Two Players) | Player couple version of 7.9: each hides a keepsake for the other, then both find each other's and speak vows. Mutual consent. |
| `players/star_crossed` | Star-Crossed | Vampire player + werewolf player (or players sworn to rival kingdoms): win both factions' approval together. |
| `players/the_turning` | Make Me Like You | A level 30+ vampire or werewolf player turns their human soulmate. Two-step consent for the human player; the supernatural player can also back out. |
| `players/wedding` | Our Wedding (Two Players) | Player wedding: vote on a venue, invite guests (players and NPCs), craft the arch, bake the cake, say vows. Guests get confetti. |

### Mature (R-rated, opt-in) (10)

| Quest | Title | What it covers |
|---|---|---|
| `mature/after_the_fight` | Still Breathing | After a brutal, bloody battle side by side, the adrenaline turns into a desperate, messy kiss (and maybe more). |
| `mature/drowning_sorrows` | Drowning Sorrows | After a breakup: a very bad night at the tavern with friends, too much mead, a terrible singing incident, and a hangover. Mature alternative to Bake Yourself Better. |
| `mature/full_moon_fever` | Moon Fever | Werewolf partner, Beloved+: the full moon runs hot. A wild night in the forest, implied and cut away, with consent first. |
| `mature/hot_springs` | Steam | A hidden mountain hot spring for two (or for everyone, in an open relationship). Flirty, steamy, and teasing; anything further fades to black with consent. |
| `mature/players_stay_the_night` | Stay (Two Players) | Player couples: the same as Stay, with both players voting. Both must be opted in to Mature, and either can stop at any point. |
| `mature/stay_the_night` | Stay | Beloved+: the first night together. Asked and answered on both sides; the scene cuts away at the bedroom door and picks up the next morning. |
| `mature/tangled_sheets` | Tangled Sheets | Open relationships, Devoted partners who are close with each other: a night with more than two people, only if every single person says yes. Implied and cut away. |
| `mature/the_bite` | The Bite | Vampire partner, Devoted+: drinking from the player as an act of trust and intimacy. Explicit consent, a word to stop, and a Restraint check. Replaces the chaste Shared Cup for mature players. |
| `mature/the_old_hunger` | The Old Hunger | Dark: the partner shows you who they were at their worst: a vampire's old feeding grounds, or a werewolf's first kill site. Blood, guilt and a hard choice about the past. |
| `mature/wedding_night` | The Wedding Night | After any wedding: the wedding night. Implied, cut away, and as sweet or as wild as the couple's personalities. |
