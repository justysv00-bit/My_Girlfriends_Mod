# Recipes

`P` = any wooden planks, `S` = stick. Kitchen tools are **not used up**: they stay in the grid and
lose 1 durability per craft (64 uses each). Buckets come back empty.

## Tools
**Mixing Bowl** (shaped, crafting table)
```
P . P
P P P
```

**Rolling Pin** (shaped, crafting table: it is 3 wide)
```
S P S
```

## Kitchen blocks (0.2.0)
**Oven** (shaped, crafting table). `I` = iron ingot, `S` = smoker, `B` = brick (the item)
```
I I I
I S I
B B B
```
Has its own screen with 4 baking trays, a fuel slot and a temperature dial (see Baking below). Hoppers: from the top into the trays, from the sides into the fuel slot, and a hopper underneath pulls food out once it's Perfect.

**Icebox** (shaped, crafting table). `P` = any planks, `I` = iron ingot, `C` = chest
```
P I P
P C P
P P P
```
27-slot food storage. **Right-click it with ice** to keep it cold (it turns frosty):

| Ice | Cold time (normal biome) |
|---|---|
| Snow Block | 5 min |
| Ice | 20 min (1 Minecraft day) |
| Packed Ice | 3 h (9 days) |
| Blue Ice | 27 h (81 days) |

Ice lasts half as long in hot biomes (desert, badlands, savanna), a quarter as long in the Nether,
and twice as long in snowy biomes. Opening the icebox shows how much ice time is left.
In 0.3.0, food kept in a cold icebox spoils 4× slower.

**Cupboard** (shaped). `P` = any planks, `C` = chest
```
P P P
P C P
P P P
```
27-slot kitchen storage. In 0.3.0, bread and pastry last twice as long in here.

**Kitchen Counter** ×3 (shaped). `S` = smooth stone, `P` = any planks
```
S S S
P P P
P P P
```

**Cutting Board** (shaped). `S` = any wooden slab
```
S S
```
Decoration for now. Chopping and cutting recipes come in 0.3.0.

## Ingredients (shapeless: any arrangement)
| Result | How |
|---|---|
| 1 Flour | Roll Wheat on a **Counter** with the Rolling Pin (3 rolls) |
| 2 Butter, 2 Cream | Churn milk in the **Butter Churn** (see below) |
| 3 Dough | Mixing Bowl + 2 Flour + Egg + Water Bucket |
| 4 Cupcake Batter | Mixing Bowl + Flour + Sugar + Egg + Milk Bucket + Butter |
| 2 Salt | Mixing Bowl + Water Bucket |
| 3 Chocolate Bar | Mixing Bowl + 2 Cocoa Beans + Sugar + Milk Bucket |
| 2 Cream Cheese | Mixing Bowl + 2 Cream + Salt |
| 4 Frosting | Mixing Bowl + 2 Sugar + Butter + Cream |
| 1 Sweet Berry Jam | 3 Sweet Berries + Sugar + Glass Bottle |
| 3 Pastry Dough | Mixing Bowl + 2 Flour + Butter + Water Bucket |
| 4 Cookie Dough | Mixing Bowl + 2 Flour + Butter + Sugar + Egg |
| 2 Sweet Dough | Mixing Bowl + Dough + Egg + Butter + Sugar |
| 1 Rolled Pastry | Roll Pastry Dough on a **Counter** (3 rolls) |

Any egg works (white, brown or blue). Jam gives the glass bottle back when you use it.

## Butter Churn
Shaped: `S` stick, `P` any planks, `I` iron ingot.
```
 S
P I P
P P P
```
1. Right-click with a **Milk Bucket** to pour it in (you keep the bucket).
2. Right-click with an empty hand to churn. Each churn makes you a tiny bit hungry.
3. After **8** churns it's **Cream**: sneak + right-click to scoop out 2 Cream.
4. Or keep going: after **20** churns it's **Butter**. Right-click to take 2 Butter.

## Rolling on the counter
1. Right-click a **Counter** with the base (Wheat, Dough, Pastry Dough or Cookie Dough) to put it down.
2. Right-click with any extras to add them on top.
3. Right-click with the **Rolling Pin** until it's done (the action bar counts the rolls). Each finished roll costs the pin 1 durability.
4. Right-click with an empty hand to pick it up. This also gives back unfinished work.

| Result | Base | Extras | Rolls |
|---|---|---|---|
| 1 Flour | Wheat | none | 3 |
| 1 Rolled Pastry | Pastry Dough | none | 3 |
| 1 Baguette Dough | Dough | Salt | 4 |
| 2 Pretzel Dough | Dough | 2 Salt | 4 |
| 2 Unbaked Croissant | Dough | 2 Butter (the "folds") | 3 |
| 4 Cut Sugar Cookies | Cookie Dough | Sugar | 2 |

## Baking (0.3.0 oven)
Put raw food in the trays, fuel in the fuel slot, and click the dial button to pick a temperature.
The oven preheats about 1 °C per tick, then bakes. Take food out when you hear the **ding**.
All baked goods (and their raw versions) are in the **My Girlfriend's Bakery** creative tab.

### Classics
| Baked good | Raw item | Dial | Time to Perfect |
|---|---|---|---|
| Vanilla Cupcake | Cupcake Batter | Medium 180° | ~17 s |
| Bread | Dough | High 220° | ~21 s |

### Breads
| Baked good | Raw item (how to make it) | Dial | Time to Perfect | Hunger | Keeps (room / icebox / cupboard days) |
|---|---|---|---|---|---|
| Baguette | Baguette Dough: rolled on the counter | High 220° | ~21 s | 6 | 2 / 1 / 3 |
| Brioche | Brioche Dough: 1 from Sweet Dough + Egg | Medium 180° | ~25 s | 6 | 3 / 5 / 4 |
| Butter Croissant | Unbaked Croissant: rolled on the counter | High 220° | ~15 s | 4 | 2 / 4 / 3 |
| Honey Sticky Bun | Unbaked Sticky Buns: 2 from Sweet Dough + Honey Bottle | Medium 180° | ~21 s | 5 | 3 / 5 / 4 |
| Soft Pretzel | Pretzel Dough: rolled on the counter | High 220° | ~10 s | 4 | 2 / 3 / 3 |
| Dinner Roll | Dinner Roll Dough: 3 from Dough + Butter | Medium 180° | ~12 s | 3 | 3 / 5 / 4 |
| Pumpkin Bread | Pumpkin Bread Batter: 1 from Mixing Bowl + Cupcake Batter + Pumpkin | Medium 180° | ~50 s | 7 | 4 / 7 / 5 |
| Hardtack | Hardtack Dough: 4 from Mixing Bowl + 2 Flour + Salt + Water Bucket | Low 160° | ~50 s | 3 | never spoils |

### Cookies
| Baked good | Raw item (how to make it) | Dial | Time to Perfect | Hunger | Keeps (room / icebox / cupboard days) |
|---|---|---|---|---|---|
| Sugar Cookie | Cut Sugar Cookies: rolled on the counter | Medium 180° | ~8 s | 2 | 7 / 10 / 10 |
| Chocolate Chip Cookie | Chocolate Chip Cookie Dough: 4 from Cookie Dough + Chocolate Bar | Medium 180° | ~9 s | 2 | 5 / 8 / 8 |
| Shortbread | Shortbread Dough: 4 from Mixing Bowl + 2 Flour + 2 Butter + Sugar | Low 160° | ~17 s | 2 | 14 / 20 / 20 |
| Jam Thumbprint Cookie | Jam Thumbprint Dough: 4 from Cookie Dough + Sweet Berry Jam | Medium 180° | ~10 s | 2 | 5 / 8 / 8 |
| Honey Cookie | Honey Cookie Dough: 4 from Cookie Dough + Honey Bottle | Medium 180° | ~8 s | 2 | 7 / 10 / 10 |
| Pink Macaron | Macaron Batter: 4 from Mixing Bowl + 2 Sugar + Egg + Flour + Pink Dye | Low 160° | ~12 s (narrow Perfect window!) | 2 | 3 / 7 / 5 |

### Desserts
| Baked good | Raw item (how to make it) | Dial | Time to Perfect | Hunger | Keeps (room / icebox / cupboard days) |
|---|---|---|---|---|---|
| Chocolate Cupcake | Chocolate Cupcake Batter: 1 from Cupcake Batter + Chocolate Bar | Medium 180° | ~17 s | 5 | 3 / 6 / 6 |
| Sweet Berry Muffin | Sweet Berry Muffin Batter: 1 from Cupcake Batter + 2 Sweet Berries | Medium 180° | ~18 s | 5 | 3 / 5 / 5 |
| Fudge Brownie | Brownie Batter: 4 from Mixing Bowl + 2 Chocolate Bar + Butter + Egg + Flour + Sugar | Medium 180° | ~21 s | 4 | 4 / 7 / 6 |
| Carrot Cake | Carrot Cake Batter: 1 from Mixing Bowl + Cupcake Batter + 2 Carrot + Cream Cheese | Medium 180° | ~29 s | 8 | 2 / 6 / 4 |
| Cheesecake | Unbaked Cheesecake: 1 from 2 Cream Cheese + Egg + Sugar + Shortbread | Low 160° | ~50 s | 8 | 1 / 5 / 2 |
| Cream Puff | Choux Pastry: 4 from Mixing Bowl + Butter + Flour + Egg + Water Bucket | High 220° | ~25 s | 3 | 1 / 3 / 2 |
| Scone | Scone Dough: 4 from Mixing Bowl + 2 Flour + Butter + Milk Bucket | High 220° | ~12 s | 3 | 2 / 3 / 3 |
| Glow Berry Tart | Unbaked Glow Berry Tart: 1 from Rolled Pastry + 2 Glow Berries + Cream | Medium 180° | ~21 s | 5 | 1 / 4 / 2 |

### Pies
| Baked good | Raw item (how to make it) | Dial | Time to Perfect | Hunger | Keeps (room / icebox / cupboard days) |
|---|---|---|---|---|---|
| Apple Pie | Unbaked Apple Pie: 1 from 2 Rolled Pastry + 2 Apple + Sugar | High 220° | ~42 s | 8 | 2 / 5 / 3 |
| Sweet Berry Pie | Unbaked Sweet Berry Pie: 1 from 2 Rolled Pastry + 3 Sweet Berries + Sugar | Medium 180° | ~38 s | 8 | 2 / 5 / 3 |
| Honey Custard Pie | Unbaked Honey Custard Pie: 1 from Rolled Pastry + Honey Bottle + Egg + Milk Bucket | Medium 180° | ~33 s | 8 | 2 / 5 / 3 |
| Chocolate Cream Pie | Unbaked Chocolate Cream Pie: 1 from Rolled Pastry + 2 Chocolate Bar + Cream | Medium 180° | ~29 s | 8 | 1 / 5 / 2 |

### Treats made from baked goods (crafting)
| Result | Ingredients |
|---|---|
| Scone with Jam & Cream | Scone + Sweet Berry Jam + Cream |
| Frosted Cupcake | Vanilla Cupcake + Frosting |

## Drinks (crafting, you get the glass bottle back when you drink)
| Drink | Ingredients | Hunger | Effect |
|---|---|---|---|
| Hot Cocoa | Glass Bottle + Milk Bucket + Chocolate Bar + Sugar | 3 | Regeneration 5 s |
| Apple Juice | Glass Bottle + 2 Apple + Sugar | 3 | none |
| Sweet Berry Juice | Glass Bottle + 3 Sweet Berries | 2 | none |
| Glow Berry Fizz | Glass Bottle + 2 Glow Berries + Sugar | 2 | Night Vision 90 s |
| Melon Juice | Glass Bottle + 3 Melon Slice | 2 | none |
| Carrot Juice | Glass Bottle + 2 Carrot | 3 | none |
| Honey Milk | Glass Bottle + Milk Bucket + Honey Bottle | 4 | Regeneration 3 s |
| Pumpkin Spice Latte | Glass Bottle + Pumpkin + Milk Bucket + Sugar + Cocoa Beans | 4 | Speed 60 s |

Drinks spoil into **Spoiled Juice** (can make you queasy). Cream, cream cheese and frosting spoil into **Curdled Cream**.

Doneness: Raw → **Underbaked** (70%) → **Perfect** (100%, ding!) → **Overbaked** → **Burnt Lump**.
Perfect lasts 30% of the bake time (at least 15 s), Overbaked another 50% (at least 20 s).

- Underbaked food gives 60% of the hunger, Overbaked 75%, Perfect gives +2 saturation.
- Wrong temperature: too cool takes 1.5x as long; too hot is faster (0.7x) but the Perfect window is half as long.
- Food doesn't bake below 100 °C. Turning the dial Off puts the flame out.
- Fuel: coal, charcoal, coal blocks, lava buckets (you get the bucket back), blaze rods, wood, sticks.

Cupcakes no longer bake in a furnace or smoker. Use the oven.

Vanilla Cupcake restores 5 hunger (same as bread) with a little more saturation.

## Kitchen extras (0.3.0)

### Proofing (yeast doughs rise)
Dough, Baguette Dough, Pretzel Dough, Dinner Roll Dough, Sticky Buns, Brioche Dough, Croissants and Sourdough Dough
start rising as soon as they're in your inventory (the tooltip shows "Rising: 40%").

| Dough | Proof time |
|---|---|
| Pretzel Dough | 30 s |
| Dough, Baguette, Dinner Rolls, Sticky Buns | 50 s |
| Brioche, Croissants | 75 s |
| Sourdough Dough | 3 min 20 s |

- Bake it **Proofed** for a "Well risen" loaf (+1 hunger).
- Bake it too early and it's "Dense" (75% hunger). Leave it 4x the proof time and it's "Flat" (half the saturation).
- A cold icebox slows rising 4x, like a real fridge.

### Sourdough starter
- **Sourdough Starter**: Mixing Bowl + 2 Flour + Water Bucket + Apple (wild yeast from the fruit).
- It's alive: **right-click with Flour in your inventory to feed it.** Unfed for 3 days (12 in the icebox) it goes **dormant**. Feeding wakes it up.
- **Sourdough Dough**: Starter + 2 Flour + Salt + Water Bucket. You get the starter back.
- Bake at **High 220°** for about 38 s. **Sourdough Loaf** = 7 hunger, keeps 5 days (7 in a cupboard, only 3 in the icebox).

### Hot food and the Cooling Rack
Food straight out of the oven or pan is **Hot** for a minute and can't be eaten yet.
**Cooling Rack** (`B` iron bars, `S` stick): `BBB` / `S S`. It has 9 slots, and food cools 4x faster on it.

### Stove, Cooking Pot and Frying Pan
- **Stove**: `III` / `IFI` / `CCC` (`I` iron ingot, `F` furnace, `C` cobblestone). Right-click it with fuel to light it. It heats whatever is on top. A lit campfire, fire or magma also works.
- **Cooking Pot**: `S S` / `I I` / `III` (`S` stick, `I` iron ingot). Fill it with a **Water Bucket**, add the ingredients, and it cooks for 20 s (ding!). Serve with **bowls** (3 servings). Sneak + empty hand takes raw ingredients back out.
- **Frying Pan**: 2 Iron Ingots + Stick. Right-click with one food, wait for the ding, and take it off with an empty hand. If you leave it for 2.5x the cook time, it burns.

| Pot recipe (+ water) | Result (3 bowls) | Hunger |
|---|---|---|
| Carrot + Potato + Beetroot + Salt | Vegetable Stew | 8 |
| Raw Beef + Carrot + Potato + Salt | Beef Stew | 10 |
| Raw Chicken + Carrot + Salt | Chicken Soup | 8 |
| Raw Cod or Salmon + Potato + Cream | Fish Chowder | 9 |
| Pumpkin + Cream + Salt | Pumpkin Soup | 7 |
| Brown Mushroom + Red Mushroom + Cream | Creamy Mushroom Soup | 8 |

| Pan | Result | Time |
|---|---|---|
| Egg (any colour) | Fried Egg | 8 s |
| Potato | Hash Browns | 10 s |
| Raw Porkchop | 3 Bacon | 10 s |
| Cupcake Batter | 3 Pancakes | 10 s |
| Raw beef, chicken, mutton, rabbit, cod, salmon | Cooked version | 10-12 s |

## Baker villager
Place an **Oven** near a villager with no job and they become a **Baker**. Bakers sell flour, dough,
butter, cupcakes, kitchen tools and kitchen blocks for emeralds, and buy flour, eggs, sugar, butter,
cocoa, honey and cupcakes back. Full trade list in `BAKER_VILLAGER.md`.

## From wheat to cupcakes (shopping list for 4 cupcakes)
2 wheat → 2 flour on the counter (1 for batter, keep 1), 1 sugar cane, 1 egg, 2 milk buckets (1 churned into butter, 1 for batter).

## Hammers and excavators (3x3 mining)
Mine a **3x3 area, 1 block deep**, facing the side you hit. **Sneak** to mine one block. See `AREA_MINING.md`.
You **upgrade the tool you already have**, so enchantments and wear carry over.

| Tool | How to make it |
|---|---|
| Iron Hammer | `B` = iron block, `I` = iron ingot, `S` = stick (shaped, below) |
| Iron Excavator | `B` = iron block, `S` = stick (shaped, below) |
| Gold Hammer | Iron Hammer + 6 gold ingots in a crafting table |
| Gold Excavator | Iron Excavator + 3 gold ingots in a crafting table |
| Diamond Hammer | Gold Hammer + 6 diamonds in a crafting table |
| Diamond Excavator | Gold Excavator + 3 diamonds in a crafting table |
| Netherite Hammer / Excavator | Smithing table: netherite upgrade template + the diamond one + netherite ingot. Doesn't burn in lava. |

**Iron Hammer**
```
B I B
  S
  S
```

**Iron Excavator**
```
B
S
S
```

## Spoilage (0.3.0)
Food now goes off. Hover over food to see how fresh it is.

| Food | Lasts (normal) | In a cold Icebox | In a Cupboard | Spoils into |
|---|---|---|---|---|
| Raw meat and fish | 2 days (40 min) | 8 days | 2 days | Rotten Flesh |
| Cooked meat and fish | 4 days (80 min) | 16 days | 4 days | Rotten Flesh |
| Milk Bucket | 2 days | 8 days | 2 days | Spoiled Milk Bucket (right-click to pour out) |
| Eggs | 7 days | 28 days | 7 days | Rotten Egg |
| Butter | 5 days | 20 days | 5 days | Rancid Butter |
| Dough, Cupcake Batter | 2 days | 8 days | 2 days | Spoiled Batter |
| Vanilla Cupcake | 3 days | 6 days | 6 days | Moldy Food |

1 Minecraft day = 20 real minutes. Food is checked once a second in your inventory and every
5 seconds in an icebox or cupboard. Food in ordinary chests isn't checked until you pick it up.

## Backpacks
Extra inventory you carry with you. **Right-click** a backpack in your hand to open it.
Each tier has one more row, and you **upgrade the backpack you already have**: everything inside comes with it.

| Tier | Slots | How to make it |
|---|---|---|
| Leather Backpack | 18 (2 rows) | `L` = leather, `S` = string, `C` = chest (shaped, below) |
| Iron Backpack | 27 (3 rows) | Leather Backpack + 8 iron ingots in a crafting table |
| Gold Backpack | 36 (4 rows) | Iron Backpack + 8 gold ingots in a crafting table |
| Diamond Backpack | 45 (5 rows) | Gold Backpack + 8 diamonds in a crafting table |
| Netherite Backpack | 54 (6 rows) | Smithing table: netherite upgrade template + Diamond Backpack + netherite ingot. Doesn't burn in lava. |

**Leather Backpack** (shaped)
```
L S L
L C L
L L L
```

**Wearing a backpack:** your inventory screen has a backpack slot just above the shield slot.
Put a backpack there (drag it in, or shift-click it) and it no longer takes up an inventory space.
Open the backpack you're wearing with **B** (change it in Options > Controls > Inventory), or by
right-clicking it in the backpack slot. In creative mode the slot is hidden (the creative screen has
no room for it), but B still works. You drop your worn backpack when you die, unless keepInventory is on.

Rules (these keep it fair and dupe-free on a server):
- Backpacks don't stack, and you can't put a backpack or shulker box inside a backpack.
- While a backpack is open, its own slot is locked (no moving, dropping or swapping it).
- Items stay inside the backpack when you drop it, store it, or die with it.
- Food inside a backpack spoils at the normal rate.
