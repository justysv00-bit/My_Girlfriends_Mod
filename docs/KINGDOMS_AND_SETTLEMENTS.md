# My Girlfriend's Mods: Kingdoms, towns and villages

Design for how the vampire and werewolf civilisations appear in the world: one royal capital per faction,
towns ruled by lords and ladies loyal to their kingdom, and small fishing and farming villages scattered
everywhere. Covers milestones **0.9.0 (settlements)** and **0.10.0 (kingdoms & factions)**, with hooks into
0.7 (NPCs & quests), 0.8 (romance), 0.11 (multiplayer) and the baking system.

Status: **design only**, written 11 Dec 2026 from Justys's request:
> "1 major kingdom with a king and queen for the vamps and werewolves that acts as a major hub for each faction,
> scattered randomly around the world, towns with lords and ladies that follow the main kingdom, and smaller
> villages like fishing or farming villages randomly scattered about the world as well."

**Villages (decided 11 Dec 2026):** mostly neutral humans, with some faction-run or faction-protected villages.

Same originality rule as the romance doc: no names of kingdoms, families, towns or characters from any
franchise. All names come from MGM's own name generator (section 9).

---

## 1. The big picture

```
            VAMPIRE KINGDOM                              WEREWOLF KINGDOM
   ┌────────────────────────────┐              ┌────────────────────────────┐
   │ Capital: underground city  │              │ Capital: forest/mountain   │
   │ King + Queen (the Crown)   │              │ High Alpha King + Queen    │
   └──────────────┬─────────────┘              └──────────────┬─────────────┘
          sworn lords & ladies                         sworn lords & ladies
     ┌────────────┼────────────┐                 ┌────────────┼────────────┐
   Town         Town         Town              Town         Town         Town
   (Lord+Lady)  ...          ...               (Lord+Lady)  ...          ...
     │ tribute / protection                      │ tribute / protection
   some villages                                some villages

          Neutral human villages everywhere (fishing, farming, ...)
          Neutral Haven (truce school/abbey from the romance doc)
          Hunter lodges, cult shrines, feral nests, rogue camps
```

| Tier | How many | Ruled by | Faction |
|---|---|---|---|
| **Capital** | Exactly **1 per faction per world** | King & Queen | Vampire or werewolf |
| **Town** | Many, rare-ish (towns of the same faction roughly 800–2,000 blocks apart) | A Lord & Lady sworn to their Crown | Vampire or werewolf |
| **Village** | Common (roughly vanilla-village density) | Village Elder / Reeve | Mostly neutral human; some tied to a nearby town |

The capitals are the faction hubs: royal quests, faction rank-ups, the best shops, transformation rites,
royal feasts. Towns are the regional hubs where most daily faction play happens. Villages are where a
new (human) player starts out, trades, and first hears rumours about "the people in the forest" and
"the nobles who only come out at night".

---

## 2. Capitals (one per faction)

### 2.1 Vampire capital: Vespera, the Crimson Court
- **Where:** built *into the ground* under dark forest, pale garden, or mountain/stony-peaks biomes.
  The city sits in a huge carved cavern at around deepslate level; on the surface there is only a
  **Gate Crypt** (a gothic mausoleum with a long stairway or lift down) and a walled orchard of
  blood-red roses. From the surface it looks like an old noble graveyard.
- **Look:** gothic, crimson and gold, glowing gardens under the cave ceiling, chandeliers, canals of
  dark water, stained glass lit from behind by glowstone/shroomlight "false moons".
- **Districts:** Throne Hall, Royal Residence, Noble Houses (romanceable courtiers live here),
  Market Gallery, Library & Archive, Ballroom (formal dance trial from *Meet the Family*), Blood Cellar
  (blood-bag shop, ties to restraint meter), Familiar Quarter, Barracks, Royal Kitchens (court cook),
  and a hidden **Captive Hall** used by the liberation quests from the cults & servitude design.
- **Why underground:** fits the existing "wealthy underground cities" decision, and solves sunlight:
  vampire NPCs can walk the streets at any time of day.

### 2.2 Werewolf capital: Fenhallow, the Moonhold
- **Where:** on the surface in old-growth taiga, old-growth pine/spruce, grove, snowy slopes or the
  edge of a mountain range. Prefers a hill or plateau with a view of the sky (moon rites).
- **Look:** huge timber longhalls, stone walls, carved wolf heads, banners, a central **Moon Circle**
  of standing stones where full-moon ceremonies and races happen.
- **Districts:** Great Hall (throne), Royal Lodge, Pack Lodges (romanceable pack members live here),
  Market Square, Hunting Grounds (fenced wild area with the 0.5 wildlife), Training Yard, Smokehouse &
  Feast Hall (full moon pies and the moonlit mixed grill from the baking doc), Shrine to the Moon,
  Den Caves under the hill, Barracks.

### 2.3 The royals
Every capital has a fixed royal couple. They are **unique, persistent, non-romanceable** NPCs
(they are married to each other; this also keeps the story stable on a server where many players visit).

| Role | Vampire Court | Werewolf Kingdom |
|---|---|---|
| Ruler | **King** — ancient, cold politician | **High Alpha King** — warrior who earned the crown |
| Consort | **Queen** — the court's real power behind the throne, hosts balls | **Queen / Luna** — keeper of the moon rites, the pack's heart |
| Heirs | 1–2 **princes/princesses** (the *Court Heir* archetype: romanceable) | 1–2 heirs (often the *Reluctant Alpha* archetype: romanceable) |
| Right hand | Royal Steward / Chancellor (gives most royal quests) | Pack Beta / Warmaster (gives most royal quests) |
| Guard captain | Captain of the Night Guard | Captain of the Fang Guard |
| Others | Court Alchemist, Archivist, Master of Revels, Court Cook | Elder Seer, Huntmaster, Smith, Feast Cook |

- The King and Queen give **faction rank-ups**, **titles**, and the end of the big quest lines
  (*Meet the Family* can be upgraded to "meet the royals" if your partner is a royal heir,
  *The Peacemaker* summit, transformation approval).
- Royals never permanently die. If killed (PvP servers or chaos), they are "gravely wounded" and return
  after a few in-game days; the faction's reputation with the killer crashes.

### 2.4 Placement rules
Vanilla structure placement (`random_spread`) repeats on a grid forever, so it can't make "exactly one".
MGM registers a small **custom structure placement type** (`my_girlfriends_mods:single_per_world`):
- Uses the world seed to pick **one position per capital**, in a ring **2,000–5,000 blocks** from world
  spawn (configurable), and puts the two capitals on **roughly opposite sides** of spawn so the rivals
  are far apart and the Neutral Haven can sit between them.
- If the chosen spot's biome doesn't match, it searches outward (like stronghold placement) until it
  finds a valid biome, within a capped radius.
- Works with `/locate structure my_girlfriends_mods:vampire_capital` and with an in-game **Royal
  Summons** letter (quest reward / sold by town stewards) that acts like an explorer map to the capital.
- Size: capitals are big jigsaw structures. Vanilla jigsaw limits (max distance from centre and depth)
  cap them at roughly a 250-block-wide area in recent versions; check the exact 26.4 limits when
  building. If that's too small, the capital becomes one central jigsaw plus "district" sub-structures
  placed around it by the same custom placement.
- Server config: `capitals.enabled`, `capitals.minDistance`, `capitals.maxDistance`,
  `capitals.oppositeSides`, `capitals.fixedPositions` (an admin can type exact coordinates).

---

## 3. Towns (lords and ladies)

### 3.1 What a town is
A walled medieval town that belongs to one faction and is **sworn to that faction's capital**. Each town has:
- A **Lord and Lady** (a married couple of the town's species) living in the manor/keep.
  Could also be a lone Lord or Lady with a server-config option for any gender combination.
- A **name**, a **banner** (generated from the faction's colours plus a family symbol), and a
  **house name** for the ruling family.
- A **town hall / manor**, market with shops, tavern/inn, bakery (sells recipe cards), smithy,
  barracks, chapel/shrine, houses with a population of NPCs, walls and a gate with guards.

### 3.2 Vampire towns vs werewolf towns
| | Vampire town | Werewolf town |
|---|---|---|
| Biomes | dark forest, pale garden, swamp/mangrove, stony mountains, old birch forest | taiga, old-growth taiga, snowy taiga, grove, forest, windswept hills |
| Layout | High stone walls, narrow lanes, manor on a hill, crypt district below ground | Palisade + stone, longhouses round a central fire, lodge on a rise |
| Day/night | Quiet by day (shutters closed, human servants and familiars run shops), alive at night | Busy by day, hunts at dusk, full moon = festival night |
| Special | Small blood cellar, familiar houses, sometimes a captive pen (liberation quests) | Hunting lodge, moon shrine, kennel/den |
| Humans living there | Familiars and servants (pro-vampire cult members) | Human "kin-friends" who married into packs |

### 3.3 Lords & ladies
- Persistent named NPCs with archetype and traits (romance-doc system). **Lords and ladies themselves are
  married and not romanceable**, but their **sons and daughters**, knights and courtiers can be.
- They give **regional quests**: deal with a feral nest, escort a tribute cart to the capital, settle
  a dispute with a nearby human village, defend against a rival raid, find a missing child.
- **Loyalty to the Crown** stat (0–100), hidden at first. Low-loyalty lords are the seed for
  **intrigue quests** in 0.10: a lord secretly dealing with the other faction, the cult, or the Hunters.
  The player can expose them, help them, or (late game) help a loyal heir take over.
- **Succession:** if a lord dies, their heir takes over after a few days; if there is no heir, the
  capital sends a new lord. A town is never left ruler-less.

### 3.4 Placement rules
- Standard `random_spread` structure set, separate set per faction so each can have its own biome list.
- Starting values: **spacing 80 chunks, separation 50 chunks** per faction. With random spread this puts
  neighbouring towns of the same faction roughly **800–2,000 blocks apart** (about 1,300 on average).
  Both values live in a datapack so a server can change them.
- **Exclusion zones:** no town within ~600 blocks of the *other* faction's capital; no two rival towns
  within ~300 blocks of each other (they'd be at constant war). Done with `exclusion_zone` against the
  other set, plus a check in the custom placement.
- **Allegiance is automatic:** a town is sworn to its own faction's (single) capital. Its distance from
  the capital decides flavour: towns close to the capital are rich and loyal, frontier towns are rougher,
  more raided, and more likely to have a disloyal lord.

---

## 4. Villages (fishing, farming and more)

*Decided: mostly neutral humans, some tied to a faction.*

### 4.1 Village types
| Type | Biomes | Feature buildings | Gives the player |
|---|---|---|---|
| **Fishing village** | beaches, river banks, lake shores, mangrove edges | docks, boathouse, smokehouse, net racks | fish, crab, smoked fish; boat trips; sea-creature rumours (0.6) |
| **Farming village** | plains, meadow, sunflower plains, savanna edges | fields, windmill, mill, barns, orchards | flour, butter, eggs, milk (baking ingredients), farm animals |
| **Herding / hill village** | meadow, windswept hills, grove edges | sheep pens, cheese hut, shepherd huts | wool, cheese, cream |
| **Woodcutter village** | forest, birch forest, taiga edge | sawmill, charcoal pits | timber, cupboard/furniture materials (0.2) |
| **Mining hamlet** | stony shore, mountain feet, badlands edge | mine entrance, smelter | ores, silver (the werewolf weakness) |

Each village has an **Elder** or **Reeve** (leader NPC, quest giver), a small market, a tavern or
well-square, and a few named residents. Population and quest hooks are smaller than towns.

### 4.2 Allegiance
- **Neutral (about 70–80 %):** free humans. They trade with everyone, fear both factions a little,
  hire Hunters, and are where rumours, rogue attacks, cult recruiting and "Something Different
  About Them" (quest 7.1) start.
- **Protected (about 10–15 %):** a neutral village within ~400 blocks of a faction town may be under that
  town's protection. It pays tribute (grain, fish, and for vampires, voluntary blood donors) and has a
  banner of the town at the gate plus 1–2 faction guards. Being kind or cruel here changes reputation
  with the protecting faction.
- **Faction-run (about 10 %):** a small vampire or werewolf hamlet (vampire vineyard estate, werewolf
  hunting camp). Uses the same village types with faction styling.
- The split is decided when the village generates: check for a faction town nearby, then roll.
  All percentages are server-config values.

### 4.3 Placement rules
- Use `random_spread` with spacing around **28–34 chunks, separation 8–10** (close to vanilla villages).
- **MGM villages replace vanilla villages by default** (decided 11 Dec 2026). Server config
  `villages.replaceVanilla` (default **true**); set false to have both.
  - How: when true, the mod stops the vanilla `minecraft:villages` structure set from generating
    (built-in datapack that empties it), so only MGM villages, towns and capitals appear.
  - Knock-on effects to cover: MGM villagers must offer the trading players expect from vanilla
    (enchanted books, emeralds, food), village guards replace iron golems, and anything that needs a
    vanilla village (zombie sieges, raids, village hero) either works in MGM villages or is noted as
    off. Pillager outposts stay; raids target MGM villages instead.
  - Changing the setting only affects chunks generated afterwards; existing vanilla villages stay.
- Villages may generate near towns; they're the town's farmland, which feels natural.

---

## 5. Other structures in the same world
These already appear in other design docs; placement listed here so the whole map fits together.
| Structure | Rule |
|---|---|
| **Neutral Haven** (truce academy/abbey) | One per world, on a river roughly between the two capitals, using the same single-per-world placement |
| **Hunter lodges** | Rare, near neutral villages and frontier zones |
| **Cult shrines** | Hidden in forests/caves within ~1,000 blocks of each capital |
| **Feral nests / rogue camps** | Common in the wilds between settlements; spawn more near frontier towns |
| **Border watchtowers** | Faction outposts on the frontier between kingdoms (good for 0.10 war events) |

---

## 6. NPC roles by settlement

| Role | Capital | Town | Village |
|---|---|---|---|
| Ruler | King & Queen | Lord & Lady | Elder / Reeve |
| Heirs (romanceable) | Princes/princesses | Sons/daughters of the house | — |
| Quest giver | Steward / Beta | Lord, Lady, Steward | Elder |
| Guards | Royal guard (elite) | Town guard + captain | Militia (neutral) or 1–2 faction guards (protected) |
| Shops | Every shop type, rare stock | Baker, smith, tailor, general store, alchemist, gunsmith (0.4) | General goods, local produce |
| Romanceable NPCs | Courtiers / pack members (many) | A few per town | Rare (newcomers and mysterious strangers from quest 7.1) |
| Special | Court cook, archivist, seer | Tavern keeper (rumours), knight | Fisher, farmer, shepherd, miller |

Each NPC gets name, personality traits, profession, home and workplace (0.7 persistent NPC system).
Schedules follow the faction: vampire NPCs work at night, werewolves by day with moon-phase changes.

---

## 7. Guards and law
- **Guard tiers:** Royal guard (strong, armoured, captain has a unique name) → Town guard → Militia.
- **How guards treat a player** depends on faction reputation:
  (tiers defined in section 8b)
  | Reputation | Guard behaviour |
  |---|---|
  | Hated | Attack on sight, gates close |
  | Hostile | Refuse entry, draw weapons if you come close |
  | Unfriendly | Warn, then follow you around; shop prices up |
  | Neutral | Ignore you; stop you if you break things |
  | Friendly | Greet you, help in fights near the town |
  | Honoured | Salute; small shop discounts |
  | Exalted | Let you into the throne hall / great hall freely; call you by your title |
- **Crime:** breaking blocks, stealing from chests, or attacking residents raises a **bounty** in that
  town (shared across the whole kingdom for serious crimes). Guards try to **arrest** first (pay a fine,
  short jail scene) and only fight if you resist. Royal guards don't arrest; they fight.
- **Rival faction players:** low-rep players of the rival species get refused at the gate rather than
  attacked, unless the kingdoms are at war (0.10 war events) or the server enables faction PvP.

---

## 8. How this ties into the rest of MGM

### Reputation & ranks
- Reputation with each **kingdom** and each **town/village**, earned mainly in towns, ranked up by the
  Crown in the capital. Full rules and the menu are in section 8b.
- Higher rank unlocks capital districts, better shops, royal quests, and the **"Meet the Family"**
  trials (now held at the capital when your partner is a noble or royal).

### Romance (0.8)
- Romanceable NPCs live in capitals and towns (nobles, pack members, knights) and appear as
  mysterious newcomers in villages (quest 7.1).
- Courting a lord's son/daughter or a royal heir adds **political** flavour: the house/court must approve
  (extra trial), and your faction reputation rises faster when you're Devoted.
- Courting across factions costs reputation with the other kingdom unless you hold the **Peacemaker**
  title; the Peacemaker summit happens at the Neutral Haven with both royal couples present.

### Quests (0.7, 0.10)
- **Village:** rogue attack, missing livestock, cult recruiter in the tavern, help with harvest/fishing.
- **Town:** feral nest, escort tribute to the capital, rival raid, a disloyal lord, liberate captives.
- **Capital:** royal errands, ball/feast events, faction rank-ups, the big quest lines (Peacemaker,
  Turning approval), war council during war events.
- AI quest generation (0.11) gets the settlement context (name, ruler, faction, type, nearby threats)
  so generated quests reference real places in the player's world.

### Baking & cooking
- Village farms sell **baking ingredients** (flour, butter, eggs, milk, fish).
- Town bakers sell **recipe cards**; court cooks in capitals sell the faction dishes
  (full moon pies, etc.). Baked goods are great gifts for lords, ladies and royals too.
- **Royal feast** events in capitals ask players to contribute dishes; good dishes give reputation.

### Transformation
- A capital (Moon Circle / Blood Altar in the Throne Hall) is where the **Turning** rite happens
  after the player has royal approval.

---

## 8b. Reputation and the Reputation screen

### Two layers of reputation
Every player has a separate reputation number with:
- each **kingdom** (vampire, werewolf), plus the **Hunters** (and each cult once discovered), and
- each **settlement** they have discovered (every capital, town and village).

| Rule | Detail |
|---|---|
| Scale | −1000 to +1000, starts at 0 (Neutral). |
| Tiers | **Hated** (≤ −600) · **Hostile** (−599 to −200) · **Unfriendly** (−199 to −50) · **Neutral** (−49 to 49) · **Friendly** (50 to 199) · **Honoured** (200 to 599) · **Exalted** (≥ 600). Same words and colours as the journal's Places tab. |
| Local → kingdom | Any gain or loss in a town also moves its kingdom by 25 % of that amount. Protected villages pass 25 % on to their protecting town (and so on up). Neutral villages don't affect any kingdom. |
| Kingdom → local | Kingdom standing sets the **floor and ceiling** for its towns: if the kingdom hates you, every one of its towns treats you as at least Hostile, whatever your local number says. If the kingdom is Exalted, no town of it can go below Unfriendly. |
| Rivalry | Gaining kingdom reputation with one side loses 50 % of that amount with the other, unless you hold the **Peacemaker** title (then 0 %). Server config `reputation.rivalryPenalty`. |
| Slow drift | Hated and Hostile slowly drift back toward Unfriendly over in-game weeks, so a bad start isn't permanent. Positive reputation does not decay. |
| Discovery | A settlement's reputation starts counting when you discover it (enter it, or are told about it). Actions before that still count toward the kingdom. |

### Titles (kingdom ranks)
Reaching a reputation tier makes you **eligible**; a short ceremony quest at the capital gives the title.
| Title (vampire / werewolf) | Needs | Unlocks |
|---|---|---|
| Stranger | — | Town markets, villages |
| Guest of the Court / Guest of the Pack | Friendly | Capital gates open, basic royal errands |
| Friend of the Court / Friend of the Pack | Honoured | Capital districts, better shop stock, *Meet the Family* at court |
| Sworn | Honoured + oath quest | Faction gear, swear to one kingdom (the other drops to Unfriendly max) |
| Noble / Packblood | Exalted + royal quest | Throne hall access, Turning approval possible, noble housing |
| Royal Favourite | Exalted + a major quest line (e.g. Peacemaker) | Unique cosmetic, feast seat, possible player lordship (if server allows) |

### Where the menu lives: its own **Reputation** screen (decided 11 Dec 2026)
Reputation has its own screen, separate from the Quest Journal.
- **Open it with R** (keybind "Open Reputation", rebindable; R is unbound in vanilla, but other mods may
  use it). It also opens from a **"View reputation"** button on the journal's Places tab and from a
  small banner button in the inventory screen, so it's easy to find.
- **Look:** a wide heraldic ledger rather than a book: dark wood frame, a column of kingdom **banners**
  on the left, parchment panels on the right. Vampire rows use crimson and gold, werewolf rows silver
  and forest green, free villages plain parchment. About 320×200 GUI pixels, scaled down on small windows.
- The Quest Journal stays focused on quests and people; its Places tab still shows the tier word next to
  each place, so the two screens always agree.

```
 ┌───────────┬────────────────────────────────┬────────────────────────────────┐
 │ BANNERS   │  REPUTATION                    │  ✦ Ashford                     │
 │           │                                │    Vampire town                │
 │ [☾] Vamp. │  ☾ Vampire Kingdom   Honoured  │    Lord & Lady of House Velmire│
 │  Honoured │    Title: Friend of the Court  │                                │
 │           │   ✦ Vespera          Friendly  │  Friendly         120 / 200    │
 │ [☽] Wolf  │ ► ✦ Ashford          Friendly  │  ███████████░░░░░░░            │
 │  Unfriend.│      ⌂ Millbrook     Friendly  │  Kingdom floor: Unfriendly     │
 │           │   ✦ Greymoor         Neutral   │                                │
 │ [⌂] Free  │   ? 4 towns not yet found      │  Next: Honoured                │
 │  villages │                                │   + shop discount, salute      │
 │           │                                │  Bounty: none                  │
 │ [⚔] Hunt. │                                │  Recent:                       │
 │  Neutral  │  sort: Kingdom ▾  filter: All ▾│   +5  Delivered bread (today)  │
 │           │                                │   −20 Broke a window (day 41)  │
 │           │                                │  [Show in journal ⌖]           │
 └───────────┴────────────────────────────────┴────────────────────────────────┘
```

**Banner column:** one banner per kingdom, Free villages, Hunters, and Cults (hidden until discovered). Clicking a banner fills the middle panel with that group.

**Middle panel (list):**
- Collapsible groups: **Vampire Kingdom**, **Werewolf Kingdom**, **Free villages** (neutral humans),
  **Hunters**, and **Cults** (hidden until the player discovers one).
- Each kingdom row shows its tier and the player's title. Under it: the capital first, then its towns,
  each with the villages it protects indented beneath it.
- Undiscovered settlements show as a count (**"? 4 towns not yet found"**) so there's a reason to explore,
  without spoiling where they are.
- Sort/filter: by kingdom (default), by tier, by distance, or "has a bounty".
- Tier word is coloured: Hated dark red, Hostile red, Unfriendly orange, Neutral grey, Friendly green,
  Honoured blue, Exalted gold.

**Right panel (detail of the selected row):**
- Name, type, faction, ruler (King & Queen / Lord & Lady / Elder), banner icon.
- Tier, progress bar to the next tier, and the exact number (number can be hidden by config
  `reputation.showNumbers`).
- For a town: the kingdom floor/ceiling currently applying to it.
- **What the next tier unlocks** (discounts, access, quests, titles).
- **Bounty** and how to clear it (pay the fine at the town hall, or a pardon quest).
- **Recent changes**: the last 5 reputation changes with reason and in-game day.
- Buttons: **Show in journal** (opens the journal's Places tab on that place, with its direction hint) and,
  for kingdoms, **Title ceremony** hint when eligible.

### Feedback outside the menu
- **Toast** on every change: "+5 Ashford (Friendly)", with a special chime when a tier changes.
- **Arrival banner** when entering a settlement: name, ruler, and your standing there in its colour.
- Talking to a guard or ruler gives a line that matches your tier, so the menu is never the only way
  to tell how a place feels about you.

### Multiplayer and storage
- Per-player, server-authoritative. Stored with the journal's player data (Fabric Data Attachment API):
  a map of kingdom ID → value, settlement ID → value, plus bounties and the recent-change log.
- The server sends a full sync when the player joins and small updates on every change, so the menu
  opens instantly with no request.
- Settlement IDs come from the world saved data in section 10, so if a settlement's lord changes, the
  menu shows the new ruler for everyone.
- Players can't see each other's standing by default. Config `reputation.shareWithPartner` (default on)
  lets married/soulmate players see each other's Reputation screen read-only.
- Admin command: `/mgm reputation <player> <kingdom|settlement> set|add <amount>` for server fixes.

### Build order
- **0.7.0:** reputation data model, toasts, Reputation screen with Free villages and Hunters (rep from quest rewards).
- **0.9.0:** towns and kingdoms appear in the list; local → kingdom flow, floors, guard tiers, bounties,
  arrival banner.
- **0.10.0:** titles and ceremonies, rivalry penalty, cults group, protected-village nesting.
- **0.11.0:** partner sharing, admin command, AI quests that use the player's standing.

---

## 9. Names
- Generated from MGM-owned syllable lists per faction, never franchise names:
  - Vampire places/houses: Latin/old-European-sounding (e.g. *Vel-*, *-mire*, *-court*, *Saint-*).
  - Werewolf places/packs: Nordic/Celtic-sounding (e.g. *-hold*, *-fell*, *Grey-*, *-howe*).
  - Human villages: English-countryside style (*-by*, *-ford*, *-ham*, *-wick*).
- Capitals have fixed, hand-picked names, so everyone on a server talks about the same place.

### Capital names
Inspired by the *feel* of well-known vampire and werewolf films (not copied, per the originality rule):
| Inspiration (films) | What it gives | MGM name |
|---|---|---|
| Volterra (*Twilight* royal coven city), Castle Dracula / Transylvania, the *Underworld* mansion | Old-world Italian/Latin ring, a hidden ancient seat of power | **Vespera** (from *vesper*, "evening": the city wakes at dusk) |
| Blackmoor & Talbot Hall (*The Wolfman*), La Push (*Twilight*), Daggerhorn (*Red Riding Hood*), Norse Fenrir | Moors, forest villages, old wolf myth | **Fenhallow** (Fenrir + *hallow*, a sacred hollow in the woods) |

Full titles: **Vespera, the Crimson Court** and **Fenhallow, the Moonhold**.
Backups if those don't land: vampire *Noctavel*, *Sanguine Reach*; werewolf *Blackhowe*, *Lunmere*.

---

## 10. Multiplayer & server notes
- **Shared world, shared rulers.** Every player meets the same kings, queens, lords and ladies. Their
  state (alive/wounded, loyalty, succession) is stored server-side in world saved data.
- **Per-player progress.** Reputation, bounties, quest progress and romance are per-player.
  Royal quests that change the world (exposing a disloyal lord) are **world events**: the first player or
  party to finish it changes it for everyone, and everyone gets a notice.
- **Griefing protection:** config `settlements.protect` (default **on**): blocks in a settlement can't
  be broken/placed by players except in marked "player plots" or with admin permission; breaking a
  protected block counts as a crime. Turn off for single-player chaos.
- **Player titles (later, optional):** a player at the top rank can be granted lordship of a town that
  lost its ruler, one player per town. Off by default.
- **Performance:** settlement NPC simulation only runs in loaded chunks; unloaded settlements fast-forward
  (stock refresh, schedule) when a player arrives.
- **Server config keys** (all with sane defaults): capital distances and fixed positions, town and village
  spacing, village allegiance percentages, `villages.replaceVanilla`, `settlements.protect`,
  `guards.arrestFirst`, `factionPvP` (off), `warEvents` (on), `playerLordships` (off).

---

## 11. Milestone placement

**0.9.0 Medieval settlements** (structures and people, no politics yet)
1. Neutral human villages: fishing and farming first (smallest, test the jigsaw pipeline), then herding,
   woodcutter, mining.
2. Faction towns (vampire and werewolf variants) with Lord & Lady, guards, shops, NPC schedules.
3. Basic reputation (per faction), basic guard behaviour, crime and bounty.
4. Settlement saved data: name, faction, ruler, population; `/locate` support.

**0.10.0 Kingdoms & factions**
1. Custom `single_per_world` placement; both capitals with their districts.
2. King, Queen, heirs, court roles; rank-ups and titles.
3. Town allegiance, lord loyalty, succession, intrigue quests.
4. Protected/faction-run villages and tribute.
5. War events, border watchtowers, Neutral Haven summit, Hunters and cults placement.

**0.11.0 Multiplayer & AI**: world events, player lordships, AI quests using settlement context.

Suggested split if 0.9.0 is too big: 0.9.0 villages, 0.9.5 towns.

---

## 12. Decisions still open
1. ~~Village population~~ decided: mostly neutral humans, some faction villages.
2. ~~Capital names~~ proposed: Vespera (vampire) and Fenhallow (werewolf), see section 9.
3. ~~Romancing royals~~ decided: kings, queens, lords and ladies can't be romanced; their heirs and other courtiers can.
4. ~~Replace vanilla villages~~ decided: yes, by default (config to keep both), see 4.3.
5. ~~Journal tab or separate screen~~ decided: its own Reputation screen (R key), see 8b.
6. ~~Journal link~~ done: the journal's Places tab and quest pages open the Reputation screen ([QUEST_JOURNAL.md](QUEST_JOURNAL.md) section 3.6).
