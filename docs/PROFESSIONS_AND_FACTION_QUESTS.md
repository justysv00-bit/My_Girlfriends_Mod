# My Girlfriend's Mod: Professions, skills and faction quests

Design for **profession skills with levels** (cooking, baking, fishing, farming and more) and the
**thousands of repeatable faction quests** that come from them. Hooks into 0.3 (cooking & baking),
0.5–0.6 (wildlife and creatures), 0.7 (quest journal), 0.9–0.10 (settlements, kingdoms, Hunters) and
0.11 (multiplayer).

Written 11 Dec 2026 from Justys's request:
> "generate thousands of quests for each faction, that come from different professions like cooking and
> fishing and set up skills and levels for skills like how World of Warcraft has done as well."

Status: **design + generator**, nothing in the mod's Java yet. Mod ID `my_girlfriends_mod`.
Related docs: [QUEST_JOURNAL.md](QUEST_JOURNAL.md) (quest JSON format), [KINGDOMS_AND_SETTLEMENTS.md](KINGDOMS_AND_SETTLEMENTS.md) (factions, settlements,
roles, reputation), [BAKING_AND_COOKING.md](BAKING_AND_COOKING.md) (recipes, quality, freshness). Romance quests are designed
separately and are not part of this doc.

**Originality rule:** the *idea* of trainable profession skills with ranks is common to many RPGs. MGM uses
its own professions, rank names, numbers, perks and quests, and nothing is copied from any other game.

---

## 1. What's in this delivery

| Piece | What it is |
|---|---|
| This doc | The skill system and how the quests are built |
| [`tools/questgen/generate_quests.py`](../tools/questgen/generate_quests.py) | Generator script (Python 3, no extra libraries) |
| [`tools/questgen/questgen_data.py`](../tools/questgen/questgen_data.py) | All the words it builds from: factions, roles, items per skill band, events |
| [`tools/questgen/questgen_core.py`](../tools/questgen/questgen_core.py) | Hand-written quests: learning each profession, rank-up trials, faction techniques |
| Generator output (not committed) | **11,292 quest files** as a data pack, 12 profession definition files, and `quest_catalog.tsv` (one row per quest, opens in Excel/Sheets). Run the script to make them; see [its README](../tools/questgen/README.md) |

### Quest counts

| Faction | Generated profession quests |
|---|---|
| Vampire Kingdom | **3,325** |
| Werewolf Kingdom | **3,135** |
| Free villages (neutral humans) | **2,584** |
| Hunters | **2,176** |
| Hand-written core (all factions) | 72 (12 learn quests, 48 rank-up trials, 12 Master of the Craft) + 16 faction techniques |

### Why generated, not hand-written

Writing 10,000+ quests by hand isn't realistic, and most profession work is naturally repeatable
("the baker needs 12 rolls"). So there are two layers:

1. **Hand-written core:** the quests that matter for progress (learning a profession, every rank-up
   trial, the Master capstone, the faction techniques). Each one is written individually.
2. **Generated pool:** templates × professions × items × skill band × faction × settlement tier ×
   giver role. The generator writes each combination as a normal quest file in the journal's format,
   so the quest loader needs nothing special, and any file can be opened and edited by hand.

Because the output is plain data-pack JSON, Justys, Emilie or a server owner can change wording, delete
quests or add new items, run the script again, and get a fresh set. The same seed always gives the
same files.

---

## 2. The professions

Twelve professions: seven **gathering** and five **crafting**. A player can learn **all** of them
(there is no "pick two" limit, because this is a cosy mod). A server can set a limit (section 10).

| Profession | Kind | Objective type | Home village | What you do |
|---|---|---|---|---|
| Fishing | Gathering | `catch` | Fishing village | Catch fish, crabs, rare and faction fish (lantern eels in Vespera's canals, moonscale trout on full moons) |
| Farming | Gathering | `harvest` | Farming village | Grain, vegetables, orchards, vines, prize vegetables |
| Husbandry | Gathering | `tend` | Herding village | Wool, eggs, milk, cream, cheese, fleece |
| Forestry | Gathering | `fell` | Woodcutter village | Logs, seasoned planks, heartwood; replanting |
| Mining | Gathering | `mine` | Mining hamlet | Ores, salt, gems, silver (werewolves need gloves) |
| Herbalism | Gathering | `forage` | any | Herbs, flowers, mushrooms, moonflowers, wolfsbane |
| Hunting | Gathering | `hunt` | any | Game from 0.5 wildlife and 0.6 creatures: venison, hides, pelts, wyvern tails |
| Cooking | Crafting | `cook` | any | Stove, pot and pan dishes, stews, roasts, creature dishes |
| Baking | Crafting | `bake` | Farming village | Everything from the oven (the 25 baked goods and more) |
| Alchemy | Crafting | `brew` | any | Teas, salves, tonics, Hunter oils, sun-ward and moon-calm |
| Smithing | Crafting | `forge` | Mining hamlet | Tools, kitchen iron, silverwork, weapons, later gun parts (0.4) |
| Needlework | Crafting | `stitch` | Herding village | Aprons to ball gowns, masks, cloaks, Hunter coats |

Cooking and baking are separate on purpose: baking is the heart of the mod and gets its own full
progression from cupcakes to a tiered celebration cake.

Every item list is split into **five bands**, one per rank (full lists in `questgen_data.py`). Items
marked for a faction only appear in that faction's quests (crimson velvet cake in vampire quests, full
moon pies in werewolf quests, silver oil for the Hunters).

---

## 3. Levels, ranks and XP

### 3.1 Levels and ranks

Each profession goes from **level 1 to 100**, in five ranks. At the top of each rank the level stops
(XP keeps banking, up to one level's worth) until the player passes that rank's **trial** with a trainer.

| Rank | Levels | Trained where | Trial to reach it |
|---|---|---|---|
| Novice | 1–20 | Any village with that trade | "Learning X" (talk to the trainer) |
| Apprentice | 21–40 | Village | Trial 1 (e.g. Baking: *A Dozen Rolls*) |
| Journeyman | 41–60 | Town (or the Hunters' lodge) | Trial 2 (*Muffin Morning*) |
| Artisan | 61–80 | Town (or lodge) | Trial 3 (*The Lattice Pie*), choose a specialisation |
| Master | 81–100 | Capital, lodge, or a Free village Elder's recommendation | Trial 4 (*The Narrow Window*: 12 perfect macarons) |
| Master of the Craft | 100 | Capital | Teach three apprentices. Title + badge |

Free-village players can reach Master without ever visiting a capital (the Elder writes a letter of
recommendation), so a human player who stays neutral isn't locked out.

### 3.2 XP curve

XP to go from level L to L+1 = **50 + 10·L + ⌊0.35·L²⌋**

| Level | XP for next level | Total XP to reach |
|---|---|---|
| 1 | 60 | 0 |
| 10 | 185 | 996 |
| 20 | 390 | 3,707 |
| 40 | 1,010 | 16,924 |
| 60 | 1,910 | 45,201 |
| 80 | 3,090 | 94,138 |
| 99 | 4,470 | 164,864 |

Rough feel (to be tuned in playtesting): Novice in an evening, Journeyman in a week of casual play,
Master in a few months. Server config `professions.xp_multiplier` scales everything.

### 3.3 Where XP comes from

| Source | XP |
|---|---|
| Doing the action (catch a fish, bake a pie, forge a tool) | The item's **base XP** × the difficulty factor below |
| First time you ever make/gather an item ("discovery") | 5× base XP, once |
| Quality bonus (crafting): Good ×1.25, Perfect ×1.5 | ties into the oven's doneness system |
| Quests | 30 % of a level for a normal quest at that band (55 / 200 / 430 / 740 / 1,135 XP by rank), more for harder templates |

**Difficulty factor.** Every recipe or gatherable has a skill level (its band's minimum, or set per item).
Compared to your level it shows in the recipe book and on the item tooltip as:

| Word | When | XP factor |
|---|---|---|
| **Challenging** (gold) | your level is below the item's level + 10 | ×1.0 |
| **Comfortable** (green) | item level + 10 to + 24 | ×0.5 |
| **Routine** (grey) | item level + 25 or more | ×0.1 |

You can always make Routine things (and they still sell), they just teach you very little, so moving on
to new recipes is how you level.

### 3.4 What levels give you

Every profession gets the same kind of steady bonuses, plus one signature perk per rank.

| Rank | Shared bonus |
|---|---|
| Apprentice | +10 % speed (bite time, crop growth near you, bake time), recipes of band 2 |
| Journeyman | 10 % chance of a double yield, quality window +1 second (crafting) |
| Artisan | Specialisation, faction techniques can be learned |
| Master | 20 % double yield, tools used for the profession lose durability half as fast |

Signature perks (examples, one per profession, more in implementation):

| Profession | Signature perk |
|---|---|
| Fishing | Journeyman: see fish shadows in clear water. Master: a small chance of treasure or a message in a bottle |
| Farming | Artisan: crops you plant grow a little faster in rain. Master: chance of a prize vegetable |
| Husbandry | Journeyman: animals follow you without food. Master: twins when breeding |
| Forestry | Apprentice: replanting is automatic when you fell a tree with an axe. Master: heartwood drops |
| Mining | Journeyman: hear ore through walls (quiet chime). Master: silver veins glow faintly |
| Herbalism | Apprentice: herbs show their names from 8 blocks. Master: night-blooming herbs bloom longer for you |
| Hunting | Journeyman: tracks glow for a few seconds. Master: rare creatures leave extra drops |
| Cooking | Journeyman: feast blocks get +2 servings. Master: food you cook spoils 25 % slower |
| Baking | Journeyman: the "perfect" window is wider. Master: baked goods you make have a small sparkle and give +1 saturation |
| Alchemy | Journeyman: potions last 15 % longer. Master: 20 % chance of a second bottle |
| Smithing | Journeyman: repairs cost less. Master: tools you forge have a chance of a bonus enchantment |
| Needlework | Journeyman: dyes apply in more shades. Master: clothes you make give a small charm bonus with NPCs who see you wearing them |

### 3.5 Specialisations (Artisan)

At Artisan you choose one of two paths per profession. It adds a recipe set and a +10 % yield or
quality bonus in that area. You can swap at a trainer for a fee (emeralds, and a week's cooldown).

| Profession | Path A | Path B |
|---|---|---|
| Fishing | Line Angler (rare and trophy fish) | Net Fisher (bulk catches, shellfish) |
| Farming | Orchardist (fruit, vines, berries) | Field Farmer (grain, roots, prize vegetables) |
| Husbandry | Dairy Keeper (milk, cream, cheese) | Flock Master (wool, fleece, breeding) |
| Forestry | Timberwright (more logs and planks) | Grove Warden (rare trees, heartwood) |
| Mining | Prospector (rare ores and gems) | Delver (speed, safer tunnels) |
| Herbalism | Wildcrafter (rare, night-blooming herbs) | Gardener (herb beds and pots) |
| Hunting | Tracker (rare game, mythical beasts) | Trapper (snares, hides, pelts) |
| Cooking | Hearth Cook (stews, roasts, feast blocks) | Beast Chef (safe creature dishes) |
| Baking | Bread & Pastry | Cakes & Confections |
| Alchemy | Healer (salves, cures) | Hunter's Alchemist (oils, wards) |
| Smithing | Bladesmith (weapons, silverwork) | Gunsmith (flintlocks and muskets, 0.4) |
| Needlework | Couturier (gowns, masks, court fashion) | Leatherworker (coats, satchels, armour) |

### 3.6 Faction techniques

Some recipes are only taught by one faction, once your reputation and skill are high enough. Each is a
hand-written quest that ends with an `unlock_recipe` reward.

| Faction | Technique | Profession, min level | Reputation |
|---|---|---|---|
| Vampire | Crimson velvet cake | Baking 61 | Friendly |
| Vampire | Sanguine pudding | Cooking 41 | Friendly |
| Vampire | Sun-ward salve | Alchemy 41 | Honoured |
| Vampire | Masquerade masks | Needlework 61 | Friendly |
| Vampire | Blood orange grove | Farming 61 | Honoured |
| Werewolf | Full moon pies | Baking 61 | Friendly |
| Werewolf | Moonlit mixed grill | Cooking 61 | Friendly |
| Werewolf | Moon-calm draught | Alchemy 41 | Honoured |
| Werewolf | Wolfsteel axe | Smithing 61 | Honoured |
| Werewolf | Pack cloak | Needlework 61 | Friendly |
| Hunters | Hunter's jerky | Cooking 21 | none |
| Hunters | Wolfsbane tincture | Alchemy 41 | Friendly |
| Hunters | Silver oil | Alchemy 61 | Honoured |
| Hunters | Silver sword | Smithing 61 | Honoured |
| Free villages | Grandmother's pumpkin bread | Baking 41 | Friendly (with that village) |
| Free villages | Prize pumpkins | Farming 61 | Honoured (with that village) |

### 3.7 Tie-ins with the rest of MGM

- **Villages:** each village type has the matching trainer and the most quests for its trade. Fishing
  villages hand out fishing and cooking work; farming villages farming and baking.
- **Baking quality:** the oven's doneness (Underbaked / Good / Perfect / Burnt) feeds XP bonuses and
  `min_quality` quest objectives.
- **Freshness:** some quests need `"min_freshness": "fresh"`, so the icebox matters.
- **Transformation:** vampires still cook and bake (and need sanguine dishes for full meals); werewolf
  players take damage handling silver ore or silver ingots without Silverthread Gloves (a Needlework
  item), so a werewolf smith has to plan ahead.
- **Romance:** the romance thread decides affection rules; this system only supplies a hook: a gift's
  quality and the giver's rank can be read by the gift code (a Master baker's perfect cake is a better
  gift than a burnt one).
- **Reputation:** every generated quest pays reputation with its settlement (or kingdom for capital
  quests, Hunters for the lodge), using the existing reputation rules (25 % flows up to the kingdom).

---

## 4. The Skills screen

A **Skills** screen in the same style as the Reputation screen: a workbench ledger with one row per
profession (icon, rank, level, a bar to the next level, and "Trial ready!" when capped). Clicking a row
shows perks, specialisation, recipes known and their difficulty colours, and the trainer to visit next.

- Opened with **K** (rebindable), and from a button on the journal's Quests tab.
- A small toast on level-up ("Baking 42"), a bigger one with a chime on rank-up.
- Level-up shows a brief "+XP" number over the hotbar while you work (config `professions.show_xp_popups`).

(Open question 1: own screen, or a journal tab?)

---

## 5. Faction quests from professions

### 5.1 Templates

Every generated quest comes from one of 13 templates. Not every template fits every profession (you
can't fight off monsters at the oven) or every band.

| Template | What happens | Applies to | Reward size |
|---|---|---|---|
| `order` | Deliver N items to the giver | all | ×1.0 |
| `fresh` | Make/gather them yourself, then deliver (crafted ones must be fresh) | all | ×1.2 |
| `rush` | Deliver within 1 day | bands 1–4 | ×1.5, extra emeralds |
| `event` | Supplies for a faction event (the Crimson Ball, the Hunt Moot, market day) | all; capital Master quests are **party** quests | ×1.3, ×1.6 at capitals |
| `hours` | Work at the faction's hours: vampires by night, werewolves under the full moon, villagers at dawn, Hunters by dusk | all | ×1.3 |
| `site` | Travel to a spawned site (an old mine shaft, a hidden herb glade), gather there, bring it back | gathering | ×1.5 |
| `trouble` | Clear threats from the workplace (rogue werewolves, feral vampires, drowned at the docks), then catch up on the work | gathering | ×1.7 |
| `surplus` | Order, then a **choice** for the spare: give to families in need, sell, or send to the Crown / pack / lodge / Neutral Haven | bands 2–4 | ×1.0 + choice reward |
| `teach` | Help a struggling apprentice: show them while they watch, give them your work | bands 3–5 | ×1.0, extra XP and reputation |
| `tribute` | Gather the town's tribute and escort the cart to the capital | vampire/werewolf towns, bands 2–4 | ×2.0 + kingdom rep |
| `quality` | Deliver Good (or Perfect at Artisan+) items | crafting, bands 3–5 | ×1.6 |
| `gift` | Make a gift for the lord, lady, Elder, steward or Hunter captain and present it | crafting, bands 2–5 | ×1.4, extra reputation |
| `pair` | Two different items from the same band | all | ×1.4 |

### 5.2 What makes each faction feel different

| | Vampire Kingdom | Werewolf Kingdom | Free villages | Hunters |
|---|---|---|---|---|
| Where | Vineyard estates, towns, Vespera | Hunting camps, towns, Fenhallow | Fishing, farming, herding, woodcutter and mining villages | Hunter lodges |
| Givers | Canal fisher, vintner, court cook, Master of Revels, court alchemist, royal steward... | Fisher, huntsman, tanner, feast cook, Huntmaster, Elder Seer, Pack Beta... | Fisher, farmer, miller, shepherd, herbalist, tavern keeper, Elder, reeve... | Quartermaster, lodge cook, lodge alchemist, armourer, trapper, Hunter captain |
| Hours | Night | Full moon | Dawn | Dusk |
| Events | Night market, Masque of Lanterns, Crimson Ball, Queen's midnight banquet | Longhall supper, Hunt Moot, Howl Festival, Full Moon Feast | Market day, harvest fair, midsummer dance, lantern-boat festival | Long patrol, winter vigil, recruits' trial |
| Faction items | Lantern eels, ghost koi, blood oranges, nightbloom grapes, bloodstone, crimson velvet cake, ball gowns | Moonscale trout, rye, moonstone, wolfsteel, full moon pies, moonlit grill, pack cloaks | Silver bream, prize pumpkins, festival dresses, pumpkin bread | Silver, wolfsbane, silver oil, Hunter's jerky, silver swords |
| Threats | Rogue werewolves, feral vampires | Feral vampires, packless rogues | Rogue werewolves, feral vampires, bandits | Feral vampires, rogue werewolves |
| Reputation | Town, or the Vampire Kingdom at Vespera | Town, or the Werewolf Kingdom at Fenhallow | That village | Hunters |
| Board | Village/town notice board, the **Court Ledger** in Vespera | Village/town notice board, the **Moot Stone** in Fenhallow | Village notice board | Hunters' board |

### 5.3 How the game picks quests

Thousands of quests exist, but a player only ever sees a handful:

- **Notice boards** show 4–6 offers per day, picked from the pool filtered by the board's faction and
  settlement tier. The pick is seeded by **settlement + in-game day**, so everyone on a server sees the
  same board that day.
- Offers lean toward the player's levels: mostly quests in the band of the reader's best matching
  profession, a few one band below and one above (shown with "Needs Baking 41").
- **NPC givers** offer the same pool filtered by their role ("Any work?" in dialogue). The baker never
  asks for iron ore.
- Repeatable cooldowns (1–5 days by band) stop the same quest coming back every day.
- Quests with items that don't exist yet are skipped by the loader, so a quest for venison quietly
  switches on when deer arrive in 0.5. Nothing needs re-generating.

### 5.4 Example

`generated/vampire/baking/surplus/apple_pie_town.json`, shown in the journal as **Too Many Apple Pies**:
the baker in a vampire town orders 9 apple pies, takes 6, and the player decides what happens to the
other 3 (give them to families in need for town reputation, sell them, or send them to the Crown's
stores for Vampire Kingdom reputation). Needs Baking 41. Pays 8 emeralds, 430 Baking XP and 7 town
reputation, plus the choice reward.

---

## 6. Additions to the quest format

Everything stays inside QUEST_JOURNAL.md's format; these are new fields and registry entries.

### 6.1 New quest fields
| Field | Meaning |
|---|---|
| `"category": "profession"` | New journal category ⚒ *Profession work* (baking quests keep `baking`, Hunter quests use `contract`) |
| `"faction"`, `"profession"`, `"band"`, `"settlement_type"` | Used by boards and filters; also lets the journal filter "Baking only" |
| `"generated": {"by": "questgen", "version": 1}` | Marks generated quests (no ✎ icon; that's for AI quests) |
| `%settlement%`, `%giver_name%`, `%giver_house%` in journal text | Filled in from the resolved giver when the quest starts ("The baker at Ashford...") |

### 6.2 New requirements (`requires`)
```json
"skill":      { "profession": "baking", "min_level": 41 },
"reputation": { "faction": "vampire", "min_tier": "friendly" }
```
`reputation.faction` can be `vampire`, `werewolf`, `hunters` or `settlement` (the giver's settlement).

### 6.3 New giver selector fields
```json
{ "role": "baker", "faction": "vampire", "settlement": "nearest", "settlement_type": "town" }
{ "role": "trainer", "profession": "baking", "rank": "artisan", "settlement": "nearest", "settlement_type": "town" }
```

### 6.4 New objective types (registered by the profession system)
| Type | Counts | Extra fields |
|---|---|---|
| `catch`, `harvest`, `tend`, `fell`, `mine`, `forage` | Items **you** gathered while the quest was active | `time`, `weather`, `location: "quest_site"`, `min_size` |
| `hunt` | Animals you killed | `entity`, `drops` |
| `cook`, `bake`, `brew`, `forge`, `stitch` | Items **you** made while the quest was active | `min_quality`, `time` |
| `deliver` (existing) | gains `min_quality` and `min_freshness` | |
| `choice` (existing) | gains `consume` (items taken when the choice is made) | |

### 6.5 New reward types
| Type | Example |
|---|---|
| `skill_xp` | `{ "type": "skill_xp", "profession": "fishing", "amount": 200 }` |
| `learn_profession` | `{ "type": "learn_profession", "profession": "fishing" }` |
| `profession_rank` | `{ "type": "profession_rank", "profession": "baking", "rank": "artisan" }` |
| `unlock_recipe` | `{ "type": "unlock_recipe", "item": "my_girlfriends_mod:full_moon_pie" }` |
| `title` | `{ "type": "title", "title": "Master baking" }` |

### 6.6 Profession definitions are data too
`data/my_girlfriends_mod/profession/<id>.json` (generated) holds each profession's ranks, caps, XP
formula, specialisations and home village, so levels can be rebalanced without Java changes.

---

## 7. Technical notes

- **Size:** 11,292 files, about 19 MB as readable JSON, 13 MB minified (`--compact`), about 10 MB zipped
  inside the jar. Loading thousands of small JSON files at startup is normal for Minecraft (vanilla
  loads thousands of recipes and advancements).
- **Change to the journal's sync plan:** QUEST_JOURNAL.md section 5.5 says all quest definitions are
  sent on join (`QuestDefinitionsS2C`). With this pool that's ~20 MB per join, so instead: send only
  the definitions of the player's **active quests and today's board offers**, and send a definition on
  demand when a new one is offered. Hand-written quests can still be sent up front.
- **Validation:** the generator checks every quest (start stage exists, every `next` and choice leads
  somewhere, no empty stages, no duplicate objective IDs, counts ≥ 1) and stops on any problem. The
  in-game validator (`/mgm quest validate`) does the same plus unknown items/entities.
- **Translations:** generated quests use plain `"text"`, which the journal format allows. If the mod is
  translated later, the generator can switch to translation keys and write a lang file.

## 8. Multiplayer

- Skills are per player, stored with the Fabric Data Attachment API next to quest progress,
  server-authoritative, synced on join and on change (same pattern as reputation).
- `event` quests at capitals for Masters are **party** quests with shared counters: a group feast where
  everyone's dishes count.
- Partners can see each other's Skills screen read-only (follows `reputation.shareWithPartner`).

## 9. Server config (`config/my_girlfriends_mod/professions.json`)
```json
{
  "professions.enabled": true,
  "professions.max_learned": 0,
  "professions.xp_multiplier": 1.0,
  "professions.require_trials": true,
  "professions.show_xp_popups": true,
  "quests.board_offers_per_day": 5,
  "quests.generated_enabled": true
}
```
`max_learned` 0 = no limit.

## 10. Build order

| Milestone | Professions work |
|---|---|
| 0.3.0 | Skill data model, XP, Baking and Cooking levels (with the oven's quality), Skills screen, level-up toasts |
| 0.5.0 | Fishing, Hunting and Husbandry levels (needs the new fish and animals) |
| 0.7.0 | Quest loader learns the new fields; trainers; rank-up trials; notice boards with the generated pool (Free villages first) |
| 0.9.0 | Farming, Forestry, Mining, Herbalism, Alchemy, Smithing, Needlework; vampire and werewolf town quests |
| 0.10.0 | Capital quests, Court Ledger and Moot Stone boards, tribute escorts, faction techniques, Hunters' lodge quests |
| 0.11.0 | Party feast quests, partner Skills view, server config |

## 11. Open questions for Justys

1. **Skills screen:** its own screen on **K** (recommended, matches the Reputation screen), or a tab in the journal?
2. **Profession limit:** learn all twelve (recommended for single-player and a small server), or a "pick N" limit on big servers?
3. **Rank-up trials:** required (recommended, they're the fun hand-written part), or skippable with a config option?
4. **Twelve professions:** keep all, or merge some (e.g. Herbalism into Alchemy, Husbandry into Farming) for a smaller first version?
