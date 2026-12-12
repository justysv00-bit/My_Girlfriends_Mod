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
Works like a smoker for now: put Cupcake Batter on top and fuel underneath. Hoppers work too.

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
| Result | Ingredients |
|---|---|
| 1 Flour | Rolling Pin + Wheat |
| 2 Butter | Mixing Bowl + Milk Bucket |
| 3 Dough | Mixing Bowl + 2 Flour + Egg + Water Bucket |
| 4 Cupcake Batter | Mixing Bowl + Flour + Sugar + Egg + Milk Bucket + Butter |

Any egg works (white, brown or blue).

## Baking
| Result | How | Time |
|---|---|---|
| Vanilla Cupcake | Bake Cupcake Batter in the **Oven** | 5 s |
| Vanilla Cupcake | Cook Cupcake Batter in a **Smoker** | 5 s |
| Vanilla Cupcake | Cook Cupcake Batter in a **Furnace** | 10 s |

The oven bakes as fast as a smoker. In 0.3.0 it gets its own baking recipes, temperature and doneness.
Vanilla Cupcake restores 5 hunger (same as bread) with a little more saturation.

## Baker villager
Place an **Oven** near a villager with no job and they become a **Baker**. Bakers sell flour, dough,
butter, cupcakes, kitchen tools and kitchen blocks for emeralds, and buy flour, eggs, sugar, butter,
cocoa, honey and cupcakes back. Full trade list in `BAKER_VILLAGER.md`.

## From wheat to cupcakes (shopping list for 4 cupcakes)
2 wheat → 2 flour (1 for batter, keep 1), 1 sugar cane, 1 egg, 2 milk buckets (1 for butter, 1 for batter).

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
