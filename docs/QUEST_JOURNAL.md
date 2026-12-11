# My Girlfriend's Mod: Quest journal design

Design for the **quest journal** and the **quest data format** behind it. Belongs to milestone **0.7.0 (NPCs, dialogue & quests)**, with hooks into 0.8 (romance, Memory Book), 0.9/0.10 (settlements and kingdoms that give quests) and 0.11 (multiplayer, AI-written quests).

Written 11 Dec 2026. Status: **design only**, no code yet. All open questions answered by Justys (section 9). Mod ID `my_girlfriends_mod`, package `com.justys.mygirlfriendsmod`.

Related docs: [SUPERNATURAL_ROMANCE.md](SUPERNATURAL_ROMANCE.md) (ten quest lines, relationship stages, Memory Book), [BAKING_AND_COOKING.md](BAKING_AND_COOKING.md), and the kingdoms & settlements design (roles, settlements, and the reputation rules behind the Standing tab in its section 8b; not in the repo yet).

---

## 1. Goals

1. **Never lose track.** One place that answers "what was I doing, who asked, and where do I go?"
2. **Feels like part of the world.** A real leather journal that the player holds and flips through, not a debug menu.
3. **Romance is visible but not a spreadsheet.** Show the stage, the heart meter and what's next, never raw affection numbers (matches the romance doc).
4. **Built for two players from day one.** Couple and party quests, server-authoritative, synced to each client.
5. **Quests are data, not code.** Every quest is a JSON file so new quests (hand-written now, AI-written in 0.11) need no Java changes.

---

## 2. The item: Quest Journal

| | |
|---|---|
| Item ID | `my_girlfriends_mod:quest_journal` |
| Look | Small brown leather journal with gold corner caps and a ribbon bookmark **in a colour the player chooses**. 16×16 texture; holding animation like a book. |
| How you get it | Given automatically the first time a player joins a world (server config `journal.give_on_join`, default on). Craftable if lost: Book + Leather + Feather + Ink Sac (shapeless). |
| Use | Right-click opens the journal screen. A keybind (default **J**, rebindable) opens it too, even if the item isn't in the inventory, so losing it never locks anyone out. |
| Stack | 1 |
| Ownership | The journal is a **window onto the player's own progress**, which is stored on the player, not on the item. A dropped or copied journal shows the progress of whoever opens it, so there's nothing to steal or duplicate. |
| Personal touch | Right-click a Feather & Ink (or anvil) to rename it; the name shows on the cover ("Emilie's Journal"). **Ribbon colour:** pick any of the 16 dye colours from a swatch row on the journal's first page, or craft the journal with a dye to set it. Stored as an item component; the ribbon is a separate tinted texture layer, so the leather and gold stay the same. Default is pink. The chosen colour also tints the journal screen's ribbon tabs. |

**Why one item and a keybind?** The item gives the cosy, in-world feeling; the keybind avoids the classic annoyance of losing quest progress UI when you die and drop it.

### Relationship to the Memory Book

The romance doc already defines a **Memory Book**: a keepsake both partners carry, filled with "first time" moments, date locations and gifts, and used to cure the Cold Heart state.

**Decision (confirmed by Justys, 11 Dec 2026): keep them as two separate items.**

| Quest Journal | Memory Book |
|---|---|
| Personal, practical, every player has one | Shared keepsake, one per couple (NPC or player couple) |
| Quests, objectives, people, places, relationship progress, reputation | Story moments: first hand-hold, first kiss, dates, gifts, vows |
| Always available | Earned at **Courting** stage, a gift from the partner |
| Can't be lost (keybind fallback) | Is a real item that matters in quests (Cold Heart, Soulmate Trial) |

They are linked, not merged:
- The journal's **Hearts** tab (section 3.4) shows the *latest 3 memories* with each partner and a "Open Memory Book" button that only works if the player is carrying that book.
- Quest objectives can require a memory (`"type": "memory_recorded"`) or the book itself (`"type": "has_item"` with the book's couple ID).
- Completing a romance quest can write a memory (`"reward": {"type": "memory", ...}`).

This keeps the Memory Book special and romantic, and keeps the journal a dependable tool.

---

## 3. The journal screen

A two-page open-book screen (similar size to the vanilla book, about 292×180 GUI pixels), with **ribbon tabs** down the right edge: **Quests · Done · Hearts · People · Places · Standing**. Left page is a list, right page is the detail of what's selected.

```
 ┌──────────────────────────────┬──────────────────────────────┐ ▐ Quests
 │  ACTIVE QUESTS          (5)  │  ❧ Something Different       │ ▐ Done
 │                              │    About Them                │ ▐ Hearts
 │  ★ Something Different…   ◆  │                              │ ▐ People
 │    Find the herbalist        │  Given by: Marla, herbalist  │ ▐ Places
 │  ♥ Courtship: The Masque…    │  Ashford (town)              │ ▐ Standing
 │  ⚔ Contract: Rogue at Mill   │                              │
 │  ⌂ Baking order: 12 Rolls    │  ☑ Meet the newcomer at dusk │
 │  ⚭ Picnic for Two  (couple)  │  ☑ Investigate the mauled    │
 │                              │    deer                      │
 │  ─ filter: All ▾ ─           │  ☐ Ask the herbalist about   │
 │                              │    old legends               │
 │                              │       ⌖ 240 m north-east     │
 │                              │                              │
 │                              │  [Track ◆]  [Abandon]        │
 └──────────────────────────────┴──────────────────────────────┘
```

### 3.1 Quests tab (active)
- **List** grouped by category, each with an icon:
  ★ Story · ♥ Romance · ♛ Kingdom & faction · ⚔ Hunter contract · ⌂ Town board / errands · 🍰 Baking orders · ⚭ Couple / party
- Filter dropdown by category; sort by "recently updated" (default) or "nearest".
- **Detail page:** title, quest giver (name, role, home settlement), a short journal-style description that updates per stage ("I followed the tracks to the old mill..."), objectives with checkboxes and counters (`3 / 12 Bread Rolls`), a distance/direction hint for the current objective, rewards (shown, or "???" for surprise rewards), and buttons **Track**, **Abandon** (with confirm) for every other category, or **Pause** for story and romance quests, which can't be abandoned (decided by Justys, 11 Dec 2026). A paused quest stops its timers and leaves the HUD tracker, and can be resumed any time.
- Hidden objectives show as "???" until revealed, which is good for mystery chains like the Secret Reveal.

### 3.2 Done tab (completed and failed)
- Completed quests in a scrollable "chapter" list, newest first, with the date (in-game day) and the **outcome** chosen for branching quests ("You kept the secret.").
- Failed quests appear greyed with a short line on why. Repeatable quests (bounties, baking orders) collapse into one line with a count ("Baking orders for Ashford Bakery ×14").

### 3.3 Tracking on the HUD
- Up to **3 tracked quests** (server config, default 3) show in a small, semi-transparent panel at the top-right: quest name + current objective + counter.
- The current objective gets a **direction hint**: a small arrow + rough distance at the edge of the hotbar. Deliberately *rough* ("north-east, ~200 m") rather than an exact waypoint, so exploring still matters. Server config `journal.waypoints = off | rough | exact` (default `rough`, confirmed by Justys 11 Dec 2026).
- Optional integration later with map mods (Xaero's / JourneyMap) for waypoints, behind a soft dependency.
- Toasts (the vanilla corner pop-ups) for: quest started, objective done, quest completed, relationship stage reached, partner joined a couple quest.

### 3.4 Hearts tab (relationships)
One card per person the player has a relationship with (NPC or player), sorted by stage.

```
  ❦ Aldric  (vampire · The Restrained Aristocrat)
    Stage: Courting      ♥♥♥♥♥♡♡  (heart meter, no numbers)
    Traits: Old Soul, Bookish
    Mood today: Thoughtful (new moon)
    Next step: "Courtship: The Masquerade" ▸ (links to quest)
    Loves: roses, old books, music     Dislikes: recklessness
    Recent memories: First walk at dusk · Gave a rose · Stargazing at Kestrel Hill
    [Open Memory Book]
```

- **Stage** names and the heart meter from the romance doc (Rival → Stranger → Curious → Friend → Confidant → Courting → Beloved → Devoted → Soulmate). The meter fills within the current stage; no affection numbers.
- **Next step** shows the gate for the next stage (meet 3 times, finish a quest, "Ask to court") and links straight to the quest.
- **Loves / Dislikes** fill in gradually as the player discovers them (fully revealed at Courting, per the romance doc).
- Species meters the player is allowed to see: a vampire partner's **Restraint** as a mood word ("calm", "strained", "hungry"), a werewolf's moon mood. Humanity and rage stay hidden numbers.
- **Personal arc** beats (3 per partner) as a tiny three-dot tracker.
- **Status badges:** Heart-Mark, Restraint badge, Peacemaker, Star-Crossed, Heartbreak (with a link to the reconciliation quest).
- **Player partners** (multiplayer) get the same card with the shared stage, and buttons for couple actions that need a menu (propose, invite to a couple quest).
- Server config `romance.enabled = false` hides the whole tab.

### 3.5 People tab
Everyone who has given, or is part of, a quest: name, role (baker, lord, alpha, Hunter captain), faction, home settlement, last place seen, and their open quests. Makes it easy to answer "who was the lady who wanted the pies?". Fed by the persistent NPC system in 0.7 and the settlement system in 0.9.

### 3.6 Places tab
Settlements and quest locations the player has discovered, grouped by kingdom/faction: name, type (village, town, capital, vampire city, pack den, Neutral Haven), faction, the player's **reputation** there (tier word + colour, with a link to its Standing entry), rough direction and distance, and quests available or active there. Discovery happens by entering a settlement or being told about it in dialogue. Places answers "where is it?"; Standing answers "how do they feel about me?".

### 3.6b Standing tab (reputation)
Specified in full in section 8b of the kingdoms & settlements design; summary here so the two docs match.

- **Left page:** collapsible groups for Vampire Kingdom, Werewolf Kingdom, Free villages, Hunters, and Cults (hidden until discovered). Each kingdom shows its tier and the player's **title**; beneath it the capital, then its towns, with protected villages indented. Undiscovered settlements show only as a count ("? 4 towns not yet found"). Sort by kingdom, tier, distance or "has a bounty".
- **Right page:** ruler and banner, tier with a progress bar to the next one (exact number hidden if `reputation.showNumbers` is off), the kingdom floor/ceiling applying to a town, what the next tier unlocks, any **bounty** and how to clear it, the last 5 reputation changes with reasons, and buttons **Show on Places** and (when eligible) a **Title ceremony** hint.
- **Tiers and colours:** Hated (dark red) · Hostile (red) · Unfriendly (orange) · Neutral (grey) · Friendly (green) · Honoured (blue) · Exalted (gold). The Places tab, toasts and arrival banners use the same words and colours.
- **Keybind:** "Open Standing" (unbound by default) opens the journal straight on this tab.
- **Quest links:** quest detail pages show reputation rewards in the same colours, and a quest whose `requires` names a reputation tier or title shows "Needs: Friendly with Ashford" with a link to that Standing entry.
- **Partners:** with `reputation.shareWithPartner` (default on), married/soulmate players can view each other's Standing tab read-only.

### 3.7 Small touches
- Page-turn sound and animation when switching tabs.
- Handwriting-style font option (resource-pack font, falls back to the vanilla font).
- The player can write their own **notes** on a blank last page (stored per player, max ~2,000 characters).
- Accessibility: all icons have text labels on hover; colour is never the only signal.

---

## 4. Quest model

A quest is a small state machine: **quest → stages → objectives**, with branches.

```
Quest
 ├─ id, category, title, giver, scope (solo / couple / party / server)
 ├─ requirements to start (stage with an NPC, reputation, species, other quests)
 ├─ stages (ordered, or jumped between by branches)
 │    ├─ journal text for this stage
 │    ├─ objectives (all / any / N-of)
 │    └─ on_complete → next stage, or a choice
 ├─ choices (branching outcomes)
 └─ rewards (items, XP, affection, reputation, memories, titles, unlocks)
```

### 4.1 Objective types (first set)

| Type | Example | Notes |
|---|---|---|
| `talk_to` | Ask the herbalist about legends | NPC selector (4.3) |
| `deliver` | Bring 12 Bread Rolls to the baker | Removes items; respects NBT/components (e.g. a *specific* cake flavour) |
| `collect` | Have 3 Moonflowers | Counts inventory, doesn't remove |
| `craft` / `bake` | Bake a Berry Pie in an Oven | `bake` hooks the oven from 0.2/0.3 |
| `kill` | Defeat 5 rogue werewolves | Entity type or tag; party kills count for everyone nearby |
| `go_to` | Reach the old mill | Location selector (4.4) + radius |
| `discover` | Find a vampire city | Structure tag or settlement type |
| `interact` | Place a picnic blanket and sit together | Block/romance-interaction ID |
| `relationship_stage` | Reach Confidant with the partner | Hooks romance system |
| `reputation` | Be Friendly with Ashford / hold the "Guest of the Court" title | Hooks Standing (kingdom, settlement or Hunters); also usable in `requires` |
| `memory_recorded` | Have your "first kiss" memory | Hooks Memory Book |
| `has_item` | Carry the bonded keepsake | |
| `time` | Be there at dusk / on a full moon | Day-time window, moon phase |
| `choice` | Keep the secret / tell the town / ask more | Shown as dialogue buttons; leads to branches |
| `escort` | Walk the student to the Haven | NPC must survive and arrive |
| `survive` | Defend the den for 3 minutes | Wave events |
| `together` | Both partners within 16 blocks | Only for couple/party quests (section 5) |
| `custom` | anything else | Java hook by ID, for one-off scripted beats |

Every objective can have `"hidden": true` (shows ??? until reached), `"optional": true` (bonus reward), and `"count"`.

### 4.2 Quest categories

| Category | Who gives it | Repeatable | Examples |
|---|---|---|---|
| `story` | Hand-written story NPCs | No | The Peacemaker |
| `romance` | Romanceable NPCs, by stage | No (per partner) | Something Different About Them, Courtship, Meet the Family, Soulmate Trial |
| `kingdom` | Lords, kings, alphas, court elders | Some | Clear bandits from the king's road |
| `contract` | Hunters guild board | Yes | Hunt for the Fallen, monster bounties |
| `errand` | Town notice board, villagers | Yes | Fetch, escort, fix the well |
| `baking` | Bakers, taverns, nobles' kitchens | Yes | "12 Bread Rolls by tomorrow", "A wedding cake for the lord's daughter" |
| `couple` | Partner NPC or the game for player couples | Some | Picnic for Two, Star-Crossed |

Baking orders tie the cooking system into the quest system, which suits the mod's cosy side.

### 4.3 Quest givers (NPC selectors)

Settlements are generated, so most quests can't name a fixed NPC. A giver is a **selector**:

```json
"giver": { "role": "herbalist", "settlement": "nearest_human" }
"giver": { "role": "lord", "faction": "vampire", "settlement": "player_home" }
"giver": { "npc": "partner" }                       // the player's current romance partner
"giver": { "npc": "my_girlfriends_mod:story/marla" } // a fixed, hand-made story NPC
"giver": { "board": "hunters" }                     // a notice board block, no NPC
```

When a quest starts, the selector is **resolved once** to a concrete NPC UUID and saved in the quest progress, so "the herbalist" stays the same person. If that NPC dies or their settlement is destroyed, the quest falls back to `on_giver_lost` (re-resolve, fail, or skip that step).

The kingdoms/towns design should provide: a list of **roles** (baker, guard captain, lord, king, alpha, elder, Hunter captain...) and a way to look up "the nearest settlement of type X / faction Y". That is the whole contract the journal needs from it.

### 4.4 Locations

```json
"location": { "settlement": "giver_home" }
"location": { "structure": "#my_girlfriends_mod:vampire_cities", "nearest": true }
"location": { "near": "giver", "radius": 300, "spawn": "my_girlfriends_mod:mauled_deer_site" }
"location": { "memory": "first_date" }   // where the couple's first date happened
"location": { "pos": [120, 64, -340], "dimension": "minecraft:overworld" } // only for hand-placed maps
```

Like givers, locations resolve once at quest start and are saved. `spawn` places a small quest feature (a clue, a camp) the first time the area loads. The `memory` location is what makes Cold Heart's "confession at the first date location" work.

---

## 5. Multiplayer

### 5.1 Server-authoritative
- All quest state lives on the **server**. The client only displays it and sends requests (track, abandon, pick a choice, accept an invite). The server checks every request.
- Works the same in single-player (the integrated server) and on a dedicated Fabric server.

### 5.2 Quest scopes

| Scope | Who shares progress | Typical use |
|---|---|---|
| `solo` | One player | Most quests |
| `couple` | Exactly two players who are partners (Courting+ in player romance) | Picnic for Two, Star-Crossed, player Soulmate Trial |
| `party` | 2–6 players who accept an invite | Contracts, kingdom quests, defend the den |
| `server` | Everyone on the server | World events: the vampire–werewolf war, a festival in the capital |

- **Shared objectives** (`"shared": true`, default for couple/party): one counter for the group. 12 bread rolls from either player.
- **Split objectives** (`"split": true`): each member does their own part (both must bring a gift; each writes a vow).
- **Together objectives** (`together`): both must be near each other, e.g. the dance or the stargazing beat.
- **Choices** in couple quests: both partners vote; if they disagree, the quest shows a small "talk it over" step where either can change their vote. No one player can force the outcome. (Fits the romance doc's consent rule.)

### 5.3 Romance quests with an NPC, on a server
An NPC's romance quests belong to **one player**. If two players romance the same NPC (server config `romance.exclusive_npcs`, default **on** = one partner per NPC, confirmed by Justys 11 Dec 2026), the second player sees the NPC as "taken" and can only reach Friend. With it off, each player has a private story with that NPC.

**One romance at a time (no cheating), for players too.** A player can only have **one** partner at Courting or above, whether that partner is an NPC or another player:
- While a player has a partner, "Ask to court", romantic interactions (hold hands, dates, kiss) and romance quests past Friend are locked with every other NPC and player. Friendships keep working as normal.
- To start a new romance the player must first end the current one (a breakup talk, or the Two Suitors "switch" choice, which ends the old relationship before the new one starts). This triggers the old partner's Heartbreak, as in the romance doc.
- The Hearts tab shows the current partner pinned at the top; everyone else's card shows "You're with Aldric" where the next step would be.

**NPC partners are faithful too.** Once an NPC is Courting or above with a player, they are taken:
- They politely turn down flirting, compliments, date requests and romantic gifts from anyone else ("I'm spoken for."). Ordinary gifts still count, but only toward Friend.
- They never start romance events (jealousy bait, Two Suitors rival role, love letters) with another player.
- A **Rake** NPC stops flirting with others as soon as they start Courting someone (earlier than the romance doc's "after Beloved").
- They only become available again if the relationship ends (breakup or the Two Suitors switch), after a short cooldown.
- The Hearts tab shows a taken NPC with a small ring/lock icon and "Taken" instead of a heart meter.

### 5.4 Invites
- From the journal's quest detail page: **Invite** → pick an online player → they get a chat prompt and a toast, and accept in their own journal.
- Couple quests auto-invite the partner. If the partner is offline, the quest waits at the first `together` objective and the journal shows "Waiting for Emilie".
- Leaving a party quest keeps the progress you contributed; rewards go to everyone present at completion, plus anyone who contributed at least one objective (config).

### 5.5 Storage and sync (technical)
- **Per-player progress** on the player via the Fabric Data Attachment API (persistent, copied on respawn). Contains: active quests (resolved givers/locations, stage, objective counters, choices made), completed quest IDs with outcome and day, tracked quest IDs, notes, discovered places and people. **Reputation** (kingdom and settlement values, bounties, recent-change log, titles) is stored alongside it in the same attachment, as defined in the kingdoms doc section 8b.
- **Shared progress** (couple/party/server scopes) in a world-level saved data file keyed by a group ID; each member's player data holds only the group ID.
- **Network:** custom payloads via Fabric Networking.
  - `JournalSyncS2C`: full snapshot on join and on dimension change.
  - `ReputationUpdateS2C`: small delta for one kingdom/settlement, so the Standing tab and toasts update instantly.
  - `QuestUpdateS2C`: small delta (one quest's stage/counters) whenever something changes, so the HUD tracker updates instantly.
  - `JournalActionC2S`: track/untrack, abandon, choose, invite, accept, notes. Validated server-side.
  - Quest *definitions* are sent once on join (`QuestDefinitionsS2C`), so clients on a server with custom quest packs see the right text without installing anything extra.
- Each saved record carries a `"format": 1` version so later releases can migrate old saves.

### 5.6 Server config (`config/my_girlfriends_mod/quests.json`)
```json
{
  "journal.give_on_join": true,
  "journal.waypoints": "rough",
  "journal.max_tracked": 3,
  "quests.max_active": 25,
  "quests.allow_abandon_story": false,
  "party.max_size": 6,
  "party.reward_contributors": true,
  "romance.enabled": true,
  "romance.exclusive_npcs": true,
  "reputation.showNumbers": true,
  "reputation.shareWithPartner": true,
  "ai_quests.enabled": false
}
```

---

## 6. Data format: quests as data files

### 6.1 Where they live
Quests load from **data packs**, like recipes:

```
src/main/resources/data/my_girlfriends_mod/quest/
    romance/something_different.json
    baking/bread_rolls_order.json
    couple/picnic_for_two.json
```

The ID is the path: `my_girlfriends_mod:romance/something_different`. Because they're data packs, Justys, Emilie or a server owner can **add or override quests without touching Java**, and `/reload` picks up changes while testing.

Text uses **translation keys** (`"quest.my_girlfriends_mod.something_different.title"`) for shipped quests, so the mod can be translated later; a plain `"text"` is also accepted for quick server-made quests and AI quests.

### 6.2 Example: romance quest 7.1 (stages, hidden objectives, a branch)

```json
{
  "format": 1,
  "category": "romance",
  "scope": "solo",
  "title": { "translate": "quest.my_girlfriends_mod.something_different.title" },
  "giver": { "npc": "romance_candidate" },
  "requires": {
    "relationship": { "with": "giver", "min_stage": "stranger", "max_stage": "friend" },
    "not_completed": ["my_girlfriends_mod:romance/something_different"]
  },
  "start": "noticed",
  "stages": {
    "noticed": {
      "journal": { "translate": "quest.my_girlfriends_mod.something_different.noticed" },
      "objectives": [
        { "id": "meet_dusk", "type": "talk_to", "npc": "giver",
          "time": { "window": "dusk" } }
      ],
      "next": "clues"
    },
    "clues": {
      "journal": { "translate": "quest.my_girlfriends_mod.something_different.clues" },
      "mode": "all",
      "objectives": [
        { "id": "deer", "type": "go_to",
          "location": { "near": "giver", "radius": 300,
                        "spawn": "my_girlfriends_mod:clue/mauled_deer" } },
        { "id": "herbalist", "type": "talk_to",
          "npc": { "role": "herbalist", "settlement": "giver_home" } },
        { "id": "never_eats", "type": "interact", "interaction": "offer_food",
          "target": "giver", "hidden": true, "optional": true }
      ],
      "next": "reveal"
    },
    "reveal": {
      "journal": { "translate": "quest.my_girlfriends_mod.something_different.reveal" },
      "objectives": [
        { "id": "confront", "type": "choice", "npc": "giver",
          "options": [
            { "id": "keep_secret", "next": "end_secret" },
            { "id": "tell_town",   "next": "end_told" },
            { "id": "ask_more",    "next": "end_confidant" }
          ] }
      ]
    }
  },
  "endings": {
    "end_secret":    { "rewards": [ { "type": "affection", "with": "giver", "amount": 10 },
                                    { "type": "memory", "key": "kept_your_secret" } ] },
    "end_told":      { "rewards": [ { "type": "affection", "with": "giver", "amount": -15 },
                                    { "type": "reputation", "faction": "hunters", "amount": 10 } ] },
    "end_confidant": { "rewards": [ { "type": "relationship_stage", "with": "giver", "stage": "confidant" },
                                    { "type": "memory", "key": "the_reveal" } ] }
  }
}
```

### 6.3 Example: repeatable baking order

```json
{
  "format": 1,
  "category": "baking",
  "scope": "solo",
  "repeatable": { "cooldown_days": 1, "board": "town_notice_board" },
  "title": { "text": "Bread for the Morning" },
  "giver": { "role": "baker", "settlement": "nearest_human" },
  "time_limit_days": 2,
  "start": "bake",
  "stages": {
    "bake": {
      "journal": { "text": "The baker is short-handed and needs fresh rolls before the market opens." },
      "objectives": [
        { "id": "rolls", "type": "deliver", "item": "my_girlfriends_mod:bread_roll",
          "count": 12, "npc": "giver" },
        { "id": "bonus", "type": "deliver", "item": "my_girlfriends_mod:vanilla_cupcake",
          "count": 3, "npc": "giver", "optional": true }
      ]
    }
  },
  "rewards": [
    { "type": "item", "item": "minecraft:emerald", "count": 4 },
    { "type": "reputation", "faction": "settlement", "amount": 3 }
  ],
  "optional_rewards": [ { "type": "item", "item": "my_girlfriends_mod:recipe_note", "count": 1 } ]
}
```

### 6.4 Example: couple quest

```json
{
  "format": 1,
  "category": "couple",
  "scope": "couple",
  "title": { "text": "Picnic for Two" },
  "giver": { "npc": "partner" },
  "requires": { "relationship": { "with": "partner", "min_stage": "courting" } },
  "start": "prepare",
  "stages": {
    "prepare": {
      "journal": { "text": "A sunny afternoon, a hill with a view, and something sweet to share." },
      "objectives": [
        { "id": "food", "type": "bake", "item": "#my_girlfriends_mod:desserts", "count": 1, "split": true },
        { "id": "blanket", "type": "interact", "interaction": "place_picnic_blanket", "shared": true }
      ],
      "next": "together"
    },
    "together": {
      "journal": { "text": "Sit together on the blanket and watch the sun go down." },
      "objectives": [
        { "id": "sit", "type": "together", "radius": 4,
          "interaction": "picnic_sit", "time": { "window": "sunset" } }
      ]
    }
  },
  "rewards": [
    { "type": "affection", "with": "partner", "amount": 5 },
    { "type": "memory", "key": "picnic", "location": "here" }
  ]
}
```

### 6.5 Validation
- Quest files are parsed with Minecraft **Codecs** at load. Bad files are skipped with a clear log line (`[MGM] quest romance/foo.json: stage "clues" has no objectives`), never a crash.
- A load-time check catches: unknown objective types, missing `next` targets, unreachable stages, choices with no endings, unknown items/entities.
- A dev command `/mgm quest validate` prints a report, and `/mgm quest start|stage|complete|reset <player> <quest>` helps testing.

### 6.6 AI-written quests (0.11)
The design summary says "AI writes story as JSON; Java validates and runs it; offline fallback required". This format **is** that JSON:
- The AI may only use the same objective/reward types, selectors and limits as hand-written quests (a stricter whitelist: no `custom`, no `relationship_stage` jumps, reward caps).
- Generated quests are validated by the same code, saved into the world (`<world>/data/my_girlfriends_mod/generated_quests/`), and marked with a small ✎ icon in the journal.
- If the AI is off or offline, quest boards draw from the hand-written repeatable pool instead. Nothing in the journal depends on AI being available.

---

## 7. Code outline (for when it's built)

```
com.justys.mygirlfriendsmod.quest
    QuestDefinition, Stage, Objective (+ ObjectiveType registry), Reward (+ RewardType registry)
    QuestLoader            // data-pack reload listener + codecs + validation
    QuestProgress          // per-player attachment
    QuestGroupData         // world saved data for couple/party/server scopes
    QuestManager           // start/advance/complete, listens to game events
    selector/NpcSelector, LocationSelector
    network/JournalPayloads
com.justys.mygirlfriendsmod.item.QuestJournalItem
client: JournalScreen (+ tab classes), QuestTrackerHud, JournalKeybind
```

Objective and reward types are **registries**, so the romance, baking, Hunters and kingdom systems each register their own types (`bake`, `memory_recorded`, `reputation`...) without the quest code knowing about them.

---

## 8. Build order

**0.7.0 MVP (makes quests playable):**
1. Quest data format + loader + validation, objective types `talk_to`, `deliver`, `collect`, `kill`, `go_to`, `choice`.
2. Per-player progress, save/load, sync payloads.
3. Quest Journal item + keybind + Quests and Done tabs, and a first Standing tab (Free villages and Hunters, fed by quest reputation rewards).
4. HUD tracker + toasts.
5. Two or three hand-written test quests (a baking order, a fetch errand, a short story chain).

**0.8.0 (romance):** Hearts tab, `relationship_stage` / `memory_recorded` / `time` / `interact` objectives, affection/memory rewards, quests 7.1, 7.3, 7.9.

**0.9–0.10 (settlements, kingdoms):** People and Places tabs, role/settlement selectors, kingdoms and towns in the Standing tab (floors, bounties, titles), notice boards, Hunter contracts.

**0.11 (multiplayer & AI):** couple/party/server scopes, invites, votes, partner-shared Standing, AI-generated quests.

Single-player still goes through the server code path from the first version, so multiplayer later is an extension, not a rewrite.

---

## 9. Decisions (all answered by Justys, 11 Dec 2026)

1. ~~Journal vs Memory Book~~ **Decided (11 Dec 2026): two separate items**, a practical journal and a romantic keepsake.
2. ~~Waypoints~~ **Decided (11 Dec 2026): rough direction hints** (`journal.waypoints = rough` stays the default; servers can still switch it).
3. ~~Exclusive NPC partners~~ **Decided (11 Dec 2026): one player per romanceable NPC** (`romance.exclusive_npcs = true`). No cheating: a player can only have one partner (NPC or player) at a time, and NPC partners stay faithful (section 5.3).
4. ~~Abandoning quests~~ **Decided (11 Dec 2026):** every quest can be abandoned except story and romance quests, which can only be paused.
5. ~~Look~~ **Decided (11 Dec 2026): brown leather with gold corner caps, and the player chooses the ribbon colour** (section 2).
