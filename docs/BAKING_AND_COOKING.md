# My Girlfriend's Mods: Baking & Cooking Design

Status: **design only**, written 10 Dec 2026. Builds on `MGM_DESIGN_SUMMARY.md` and `milestones.tsv`.
Every feature is tagged with the milestone it lands in. Anything not tagged **0.1.0** is later.

---

## 1. Ground rules

1. **Time runs on game time.** A Minecraft day is 24,000 ticks = 20 real minutes, so
   **1 in-game hour ≈ 50 real seconds** and **1 in-game minute ≈ 0.83 real seconds**.
   Bake times, proofing and spoilage all use real-world recipe times on this clock.
   A real cupcake bakes for 20 minutes, so in game it takes about 17 seconds. That keeps things
   realistic without being slow.
2. **Cozy first.** Every "realistic" rule can be switched off in the server config. Spoilage is **on by default** (confirmed by Justys).
   Failing a bake gives you a slightly worse item, never nothing.
3. **Nobody you could romance is ever an ingredient.** Vampires, werewolves, humans, Hunters,
   cultists and any other talking NPC are never food or drops. Creature dishes come only from
   animals and non-talking mythological beasts. Some dishes come from things beasts leave behind
   (eggs, molted feathers) without hurting them.
4. **Vanilla meat, milk and eggs spoil too** (decided by Justys, 10 Dec 2026). Spoilage covers MGM foods
   *and* vanilla foods that need refrigeration. Other vanilla foods (bread, apples, carrots...) don't spoil.
   Servers can turn vanilla spoilage off (`freshness.affectVanillaFood = true` by default).
5. **Server-authoritative.** All timers live on the server and are worked out from world time,
   so they behave the same on a dedicated server and in single player (see §7).

---

## 2. Ingredients and tools

| Item | How you get it | Milestone |
|---|---|---|
| Flour | Wheat in crafting grid (0.1.0). Later a millstone gives 2 flour per wheat | 0.1.0 |
| Butter | Milk bucket + crafting (0.1.0). Later a butter churn gives more | 0.1.0 |
| Dough | Flour + water bottle + egg in the mixing bowl | 0.1.0 |
| Cupcake batter | Flour + sugar + egg + milk + butter in the mixing bowl | 0.1.0 |
| Mixing bowl, rolling pin | Crafted tools that take a little damage when used | 0.1.0 |
| Salt | Smelt a water bucket, or mine salt deposits near the sea | 0.3.0 |
| Yeast, sourdough starter | Yeast from fermented sweet berries. The starter is a living item (see §4.2) | 0.3.0 |
| Cream, cheese, chocolate, frosting, jam | Separated, churned or mixed from vanilla items | 0.3.0 |
| Cutting board, whisk, baking tray, pie tin, cooling rack | Tools and blocks | 0.2.0 to 0.3.0 |
| Lard, duck eggs, venison, etc. | From new animals (see §5) | 0.5.0 |

---

## 3. The 25 baked goods

Oven dial settings: **Low** 160 °C / 325 °F, **Medium** 180 °C / 350 °F, **High** 220 °C / 425 °F.
"Bake" is the real recipe time, with the in-game seconds in brackets. Shelf life is in Minecraft days
(1 day = 20 real minutes): *room temperature / in the icebox*.

| # | Baked good | Key ingredients | Oven | Bake | Extra steps | Shelf life (room / icebox) | Milestone |
|---|---|---|---|---|---|---|---|
| 1 | **Vanilla cupcake** | Cupcake batter | Med | 20 min (17 s) | Can be frosted | 3 / 6 | **0.1.0** (smoker, see §8) |
| 2 | Chocolate cupcake | Batter + cocoa | Med | 20 min (17 s) | Can be frosted | 3 / 6 | 0.3.0 |
| 3 | Sweet berry muffin | Batter + sweet berries | Med | 22 min (18 s) | none | 3 / 5 | 0.3.0 |
| 4 | Glow berry tart | Pastry + glow berries + cream | Med | 25 min (21 s) | Chill to set | 1 / 4 | 0.3.0 |
| 5 | Apple pie (lattice) | Pastry + apples + sugar | High then Med | 50 min (42 s) | Roll pastry, weave lattice | 2 / 5 | 0.3.0 |
| 6 | Honey sticky buns | Enriched dough + honey | Med | 25 min (21 s) | Proof 1 h (50 s) | 3 / 5 | 0.3.0 |
| 7 | Butter croissant | Dough + lots of butter | High | 18 min (15 s) | Laminate (3 folds), proof 1.5 h | 2 / 4 | 0.3.0 |
| 8 | Baguette | Dough + salt | High | 25 min (21 s) | Proof 1 h, score | 2 / 1 * | 0.3.0 |
| 9 | Sourdough loaf | Starter + flour + salt | High | 45 min (38 s) | Proof 4 h (3.3 min) | 5 / 3 * | 0.3.0 |
| 10 | Brioche | Dough + eggs + butter | Med | 30 min (25 s) | Proof 1.5 h | 3 / 5 | 0.3.0 |
| 11 | Sugar cookies | Cookie dough | Med | 10 min (8 s) | Cut shapes, ice them | 7 / 10 | 0.3.0 |
| 12 | Chocolate chip cookies | Cookie dough + chocolate | Med | 11 min (9 s) | none | 5 / 8 | 0.3.0 |
| 13 | Shortbread | Flour + butter + sugar | Low | 20 min (17 s) | Chill dough first | 14 / 20 | 0.3.0 |
| 14 | Fudge brownies | Chocolate + butter + eggs | Med | 25 min (21 s) | Cool before cutting | 4 / 7 | 0.3.0 |
| 15 | Carrot cake | Batter + carrots + cream cheese frosting | Med | 35 min (29 s) | Cool, then frost | 2 / 6 | 0.3.0 |
| 16 | Cheesecake | Cheese + eggs + biscuit base | Low | 60 min (50 s) | **Must chill 4 h (3.3 min) in icebox** | 1 / 5 | 0.3.0 |
| 17 | Pumpkin bread | Batter + pumpkin | Med | 60 min (50 s) | none | 4 / 7 | 0.3.0 |
| 18 | Scones with jam & cream | Flour + butter + milk, jam, cream | High | 15 min (12.5 s) | Serve with jam + cream | 2 / 3 | 0.3.0 |
| 19 | Soft pretzels | Dough + salt | High | 12 min (10 s) | Baking soda bath before oven | 2 / 3 | 0.3.0 |
| 20 | Macarons | Almond flour + egg whites + sugar | Low | 15 min (12.5 s) | Rest 30 min. **Very narrow "perfect" window** | 3 / 7 | 0.3.0 |
| 21 | Cream puffs | Choux pastry + cream | High | 30 min (25 s) | Fill once cool | 1 / 3 | 0.3.0 |
| 22 | Hardtack | Flour + water + salt | Low | 60 min (50 s) | none | **Never spoils** | 0.3.0 |
| 23 | **Crimson velvet cake** (vampire court favourite) | Batter + beetroot + cocoa + cream cheese | Med | 30 min (25 s) | Cool, frost. Placeable like vanilla cake | 2 / 6 | 0.8.0 |
| 24 | **Full moon pies** (werewolf kingdoms) | Cookie dough + marshmallow + chocolate | Med | 12 min (10 s) | Stronger effect on full-moon nights | 4 / 8 | 0.8.0 |
| 25 | **Soulmate wedding cake** | 3 sponge tiers + frosting + flowers | Med | 45 min (38 s) per tier | Bake 3 tiers, stack, decorate. Big placeable block with many slices for guests | 3 / 7 | 0.8.0 to 0.11.0 |

\* Bread goes stale *faster* in a real fridge, so baguette and sourdough do the same in the icebox. A bread box
or cupboard is where they keep best. This is a small realistic touch that rewards using the right
storage.

**Decorating (0.3.0):** frosting, sprinkles and icing colours are applied in the crafting grid and only
change the look. Cosmetic variants make good gifts on a server.

---

## 4. Realistic baking mechanics

### 4.1 Preparation stations
| Station | What it does | Milestone |
|---|---|---|
| Mixing bowl (item; block later) | Combine ingredients into batter or dough. Shapeless, but the bowl takes damage | 0.1.0 |
| Rolling pin | Use on dough to roll pastry. Croissants need 3 "folds" (use it 3 times with butter) | 0.1.0 item, folds 0.3.0 |
| Cutting board (block) | Chop, slice, cut cookie shapes, and safely prepare dangerous creature meat | 0.2.0 |
| Proofing | Dough placed in a bowl on the counter rises over time. Faster near a lit oven | 0.3.0 |
| Cooling rack (block) | Hot baked goods cool here (or on any counter) before frosting or cutting | 0.3.0 |
| Stove, pot and pan | Stews, frying and sauces for the dishes in §5 | 0.3.0 |

### 4.2 Dough proofing and the sourdough starter (0.3.0)
- Raw dough has a **proof meter**: *Unproofed → Proofed → Overproofed*. Bake it when it is proofed.
  Overproofed dough still bakes, but it comes out "Flat" with lower saturation.
- Warm spots (next to a lit oven, furnace or campfire) proof 1.5× faster. Cold biomes proof at 0.5×.
- **Sourdough starter** is a living item. Feed it flour and water once every 3 Minecraft days or it
  goes dormant (feeding wakes it). One starter gives a lump to bake with and stays alive, a bit like a
  pet. Starters can be traded between players.

### 4.3 The oven (block in 0.2.0, full logic in 0.3.0)
- **Fuel:** any furnace fuel (coal, charcoal, wood). A later upgrade adds a "magic oven" that runs on
  a glowstone core.
- **Temperature dial:** Low, Medium or High. The oven **preheats**: it takes about 5 in-game minutes
  (4 s) per step from cold. Baking progress only counts once the oven is at the set temperature.
  The block shows the temperature with a small glowing dial.
- **Opening the door** while something is baking lets out heat: the temperature drops one step for a
  few seconds and baking slows down. (Optional realism, config `oven.doorHeatLoss`.)
- **Wrong temperature:** baking too low takes 1.5× as long. Too high takes 0.7× as long, but the
  perfect window is half as wide and burning comes sooner.
- **Several slots:** 4 tray slots, so you can bake a batch. Each slot has its own timer.
- **Hoppers** can feed fuel and pull finished food out, the same as a furnace.

### 4.4 Doneness and quality
Each item in the oven passes through stages:

`Raw → Underbaked → Perfect → Overbaked → Burnt`

| Result | When | Food value | Notes |
|---|---|---|---|
| Underbaked | Taken out before 90 % of bake time | 60 % | Small chance of mild Nausea for items with egg |
| **Perfect** | 90 % to 110 % of bake time (macarons 97 % to 103 %) | 100 % + small bonus (see below) | The oven **dings** and shows a puff of steam |
| Overbaked | 110 % to 140 % | 75 % | Tooltip says "a little crispy" |
| Burnt | Over 140 % | Becomes **Burnt Lump** (compost, or fuel) | Smoke comes out of the oven |

**Perfect bonus:** +2 saturation and a tiny themed effect (for example, Glow berry tart gives 30 s of
Night Vision; Honey sticky buns give Regeneration I for 5 s). These are kept small on purpose.

**Baker's signature (0.3.0):** finished items carry "Baked by *player name*" in the tooltip. Small but
sweet for gifts and shared kitchens on the server.

**Baking skill (later, 0.7.0+):** baking perfect items gives baker XP. Higher levels widen the perfect
window a little and unlock recipe cards from town bakers. Until settlements exist, the **Baker villager** (`BAKER_VILLAGER.md`) is where you buy
ingredients and sell your baking.

---

## 5. Dishes from the new mobs and mythological creatures

The creature list below was **confirmed by Justys on 10 Dec 2026**. She may add more creatures later,
so new ones can slot into §5.2 using the same pattern (a non-talking beast, a dish, and a small effect).

### 5.1 Wildlife (0.5.0)
| Dish | Source | How it's made | Effect / note |
|---|---|---|---|
| Venison stew | Deer | Venison + carrots + potatoes, pot on stove, 2 h simmer (100 s) | High saturation, warms you in cold biomes |
| Venison & mushroom pie | Deer | Pastry + venison + mushrooms, oven Med, 45 min | A hearty pie that can be placed and shared in slices |
| Honey-roast bear | Bear | Bear meat + honey, oven Med, 90 min | Big meal. Bears also drop **lard**, which makes flakier pastry (+1 saturation on pies) |
| Roast duck with berry glaze | Duck | Duck + sweet berries + honey, oven High, 60 min | Ducks also lay **duck eggs**, which make richer cakes |
| *Not food* | Hedgehogs, raccoons, butterflies | none | Kept as cute friends and pets. Raccoons may steal unattended baked goods from counters for fun |

### 5.2 Mythological beasts (0.6.0, confirmed; more may be added)
| Dish | Creature (folklore) | How it's made | Effect / note |
|---|---|---|---|
| Cockatrice omelette | Cockatrice (European) | Eggs taken from its nest; pan on stove | Briefly immune to Slowness |
| Basilisk fillet | Basilisk (European) | **Must be prepared on the cutting board** to remove the venom gland, like Japanese fugu. Skip that step and you get Poison | Gives Strength I. The venom gland goes to Hunter alchemy |
| Kraken calamari | Kraken (Norse) | Tentacle → rings → fried in pan | One kraken drops enough for a whole server feast |
| Erymanthian boar feast | Erymanthian boar (Greek) | Whole roast in oven, 3 h (2.5 min) | A placeable feast block with 12 servings for multiplayer gatherings |
| Jackalope stew | Jackalope (North American folk tale) | Pot with carrots and herbs | Gives Jump Boost. Antlers are a crafting decoration |
| Wyvern tail steak | Wyvern (European heraldry) | Pan, High heat | Short Fire Resistance |
| Griffin egg custard | Griffin (Greek / Persian) | One egg from a nest (angers the parents), oven Low | Makes 6 custards, so it's a big reward |
| Phoenix ember spice | Phoenix (Greek / Persian) | Gathered from the ashes when a phoenix is reborn. **The phoenix is never killed** | Add to any dish to give it 30 s of Fire Resistance |

### 5.3 Faction cuisine (0.8.0 to 0.10.0)
These come from the factions' kitchens, not from the factions' people.
- **Vampire court:** Crimson velvet cake, blood-orange sorbet, and *Sanguine pudding* made from animal
  blood collected with a glass vial. Vampire players get only 25 % food value from normal food, so these
  "sanguine" dishes are their full meals.
- **Werewolf kingdoms:** Full moon pies and a *Moonlit mixed grill*. Werewolf players get +50 % food
  value from rare meat, and cooking it past "Perfect" loses that bonus.
- **Hunters:** *Hunter's jerky*, a trail food that never spoils.
- Town bakers and court cooks sell recipe cards for these dishes once settlements exist (0.9.0).

---

## 6. Freshness, spoilage and the icebox

### 6.1 How it looks to the player
- Perishable foods show a **freshness bar under the item**, in the same spot as a tool's durability bar.
  Green means fresh, yellow means stale and red means about to spoil.
- The tooltip names the stage: **Fresh → Good → Stale → Spoiled**.

| Stage | Freshness left | Effect of eating it |
|---|---|---|
| Fresh | 100 % to 60 % | Full value |
| Good | 60 % to 30 % | Full value |
| Stale | 30 % to 0 % | 70 % food value. Bread still works for bread pudding or croutons |
| Spoiled | 0 % | Item turns into its **spoiled version** (see 6.1a) |

### 6.1a What food spoils into (decided by Justys)
Meat turns into vanilla **Rotten Flesh**. Anything else that needs refrigeration turns into its own
rotten version, and we add a new item when vanilla doesn't have one. Baked goods that don't need the
icebox go **Moldy** instead.

| Food | Spoils into | New item? | Notes |
|---|---|---|---|
| All raw and cooked meat (beef, pork, chicken, mutton, rabbit) and MGM meats (venison, duck...) | Rotten Flesh | no | Same as zombies drop |
| Raw and cooked fish (cod, salmon) | Rotten Flesh | no | |
| Milk Bucket | **Spoiled Milk Bucket** | yes | Drinking it gives Nausea. Pour it out to get the bucket back |
| Eggs (white, brown, blue) | **Rotten Egg** | yes | Can be thrown: makes a small stink cloud (Nausea) |
| Butter | **Rancid Butter** | yes | Compost only |
| Cream, cheese, custard (0.3.0 items) | **Spoiled Cream / Moldy Cheese / Spoiled Custard** | yes | |
| Dough, cupcake batter, other raw batters | **Spoiled Batter** | yes | Contains egg and milk, so it needs the icebox |
| Cheesecake, cream puffs, glow berry tart (dairy desserts) | **Spoiled Dessert** | yes | |
| Other baked goods (cupcakes, bread, cookies, pies...) | **Moldy** version of the food | yes, one generic "Moldy Food" | 30 % chance of Hunger, composts, fishing bait |

All spoiled items compost. Eating one gives Hunger (like Rotten Flesh).

### 6.2 How fast things spoil: storage multipliers
Shelf life (in §3 and §5) times the storage multiplier gives how long food really lasts.

| Where it's kept | Dairy, cream, meat, custard | Bread and pastry | Cookies and dry bakes | Milestone |
|---|---|---|---|---|
| Player inventory, chest, counter | 1.0× | 1.0× | 1.0× | 0.3.0 |
| Cupboard or bread box | 1.0× | **0.5×** (lasts twice as long) | 0.7× | 0.3.0 |
| **Icebox (with ice)** | **0.25×** (lasts 4×) | 1.5× (goes stale faster) | 0.7× | 0.3.0 |
| Cold biome, no storage | 0.75× | 0.9× | 1.0× | later |
| Freezer compartment | 0× (paused) | 0× | 0× | later |

Never spoils: flour, sugar, salt, honey, hardtack, Hunter's jerky, phoenix ember spice.

### 6.3 The icebox (confirmed by Justys: it needs ice)
- A 0.2.0 kitchen block with **27 food slots** plus **1 ice slot**, and an opening and closing door
  animation. It fits the medieval setting better than an electric fridge.
- **It only keeps food cold while it has ice.** Ice slowly melts and gets used up:

  | Ice in the slot | Lasts (Minecraft days) | Real time |
  |---|---|---|
  | Ice | 1 day | 20 min |
  | Packed ice | 9 days | 3 h |
  | Blue ice | 81 days | 27 h |
  | Snow block (cheap emergency option) | 0.25 days | 5 min |

  Hot biomes (desert, badlands, savanna, jungle) melt ice **2×** faster, and the Nether melts it **4×**
  faster. Cold and snowy biomes melt it at **0.5×**.
- **With no ice**, the icebox is just a box: food spoils at normal speed (1.0×), and items in it
  stop chilling. A small frost-and-drip effect and an ice gauge on the screen show how much cold is left.
- Hoppers can feed ice into the ice slot from above or the side, so players can automate it.
- Some recipes **need** the icebox: cheesecake must chill for 4 h (3.3 min), and the glow berry tart must
  set. The item shows a "Chilling…" bar while it's inside.
- **Coding note:** the icebox saves when its ice will run out. When it takes in or gives out food, it
  works out how long the food spent cold versus warm and rebases it (see §7), so it stays lazy.
- A bigger icebox with a freezer section (food stops spoiling) comes later.

---

## 7. Implementation notes (for coding in 0.3.0)

- **Freshness data component** `my_girlfriends_mod:freshness` stores `created_at` (world game time) and
  `shelf_life` (ticks). Freshness is worked out when needed (tooltip, eating, merging stacks) from the
  current game time. Nothing ticks per item, so a full chest of cookies costs no performance.
- **Storage changes:** when an icebox or cupboard takes an item in or gives one out, it moves the
  `created_at` value forward to match the time already spent at the slower rate. This "rebasing"
  is the trick other food mods use, and it keeps everything lazy.
- **Stacking:** `created_at` is rounded to the nearest in-game hour so food made close together stacks.
  When two stacks merge, the older timestamp wins (so you can't refresh food by merging it).
- **Ovens and proofing** also save a start time instead of counting every tick, so they finish correctly
  even if the chunk was unloaded while you were away.
- **Item bar:** override `isItemBarVisible`, `getItemBarStep` and `getItemBarColor` on MGM food items to
  draw the freshness bar.
- **Config** (server side, synced to clients): `freshness.enabled`, `freshness.speedMultiplier`,
  `freshness.affectVanillaFood`, `oven.requirePreheat`, `oven.doorHeatLoss`, `icebox.iceMeltSpeed`,
  `baking.qualityEnabled`.

---

## 8. What goes in each release

**0.1.0, first baking release (keep it small):**
Flour, butter, dough, cupcake batter, mixing bowl, rolling pin, and the **vanilla cupcake**.
There is no oven yet, so the cupcake is made by **cooking cupcake batter in a vanilla smoker or furnace**
as a placeholder. Also: the creative tab, textures, recipes and English translations.
No freshness, no quality, no proofing.

**0.2.0, kitchen blocks:** oven (works like a furnace for MGM recipes), icebox (needs ice), cupboard,
counters, cutting board. The cupcake recipe moves to the oven.

**0.3.0, the real cooking system:** oven temperature, preheating, doneness and quality, proofing,
sourdough starter, cooling and chilling, freshness and spoilage with the icebox and cupboard multipliers,
stove/pot/pan, and baked goods 2 to 22.

**Baker villager (0.3.0, issue #41):** the oven is a villager job site. Bakers trade emeralds for
MGM ingredients, cupcakes, tools and kitchen blocks, and buy ingredients back. See `BAKER_VILLAGER.md`.
New baked goods get added to their trades as they're made. Village bakeries come with settlements (0.9.0).

**0.5.0:** wildlife dishes. **0.6.0:** mythological beast dishes. **0.8.0 and later:** crimson velvet
cake, full moon pies, wedding cake, faction cuisine, vampire and werewolf diet rules, baking skill.

---

## 9. Open questions for Justys
1. ~~Is the proposed mythological creature list right?~~ **Answered:** yes, and she may add more later.
2. ~~Should spoilage default to on or off?~~ **Answered:** on, for MGM food only (vanilla food stays opt-in).
3. ~~Fridge with no power, or an icebox that needs ice?~~ **Answered:** an icebox that needs ice (see §6.3).
