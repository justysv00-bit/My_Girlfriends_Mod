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
| Result | Ingredients |
|---|---|
| 1 Flour | Rolling Pin + Wheat |
| 2 Butter | Mixing Bowl + Milk Bucket |
| 3 Dough | Mixing Bowl + 2 Flour + Egg + Water Bucket |
| 4 Cupcake Batter | Mixing Bowl + Flour + Sugar + Egg + Milk Bucket + Butter |

Any egg works (white, brown or blue).

## Baking (0.3.0 oven)
Put raw food in the trays, fuel in the fuel slot, and click the dial button to pick a temperature.
The oven preheats about 1 °C per tick, then bakes. Take food out when you hear the **ding**.

| Result | From | Dial | Time to Perfect |
|---|---|---|---|
| Vanilla Cupcake | Cupcake Batter | Medium 180° | ~17 s |
| Bread | Dough | High 220° | ~21 s |

Doneness: Raw → **Underbaked** (70%) → **Perfect** (100%, ding!) → **Overbaked** → **Burnt Lump**.
Perfect lasts 30% of the bake time (at least 15 s), Overbaked another 50% (at least 20 s).

- Underbaked food gives 60% of the hunger, Overbaked 75%, Perfect gives +2 saturation.
- Wrong temperature: too cool takes 1.5x as long; too hot is faster (0.7x) but the Perfect window is half as long.
- Food doesn't bake below 100 °C. Turning the dial Off puts the flame out.
- Fuel: coal, charcoal, coal blocks, lava buckets (you get the bucket back), blaze rods, wood, sticks.

Cupcakes no longer bake in a furnace or smoker. Use the oven.
Vanilla Cupcake restores 5 hunger (same as bread) with a little more saturation.

## From wheat to cupcakes (shopping list for 4 cupcakes)
2 wheat → 2 flour (1 for batter, keep 1), 1 sugar cane, 1 egg, 2 milk buckets (1 for butter, 1 for batter).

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
