# Hammers and excavators (3x3 mining)

Mine one block and the 8 around it come out too: a **3x3 square, 1 block deep**, facing the side
you hit. Hit a wall and you dig a 3x3 tunnel face; hit the floor and you dig a 3x3 pit layer.

| Tool | Mines | Like a |
|---|---|---|
| Hammer | stone, ores, deepslate, netherrack, end stone... | pickaxe |
| Excavator | dirt, grass, sand, gravel, clay, snow, soul sand... | shovel (right-click still makes paths) |

Tiers: **Iron → Gold → Diamond → Netherite** (same order as the backpacks). You upgrade the tool you
already have, so its enchantments and wear come with it (recipes in `RECIPES.md`).

Gold here isn't vanilla gold (which is weaker than stone). It mines what iron can, is a bit faster and
tougher than iron (905 base durability, speed 7), and keeps gold's high enchantability, so it gets
better enchantments at the table. Repaired with gold ingots.

## Rules
- **Sneak to mine just one block.** With a hammer, sneaking on an ore vein-mines instead (if vein mining is in).
- Only the block you hit decides: a hammer on dirt mines one block, like a slow pickaxe.
- The extra 8 must be blocks that tool can mine at its tier. Torches, wood and so on are left alone.
- Blocks much harder than the one you hit are skipped (more than 2x as hard + 1). Stone still takes ores
  and deepslate, but never obsidian or bedrock.
- Blocks that hold things (chests, furnaces, hoppers, signs...) are never broken by the extra 8.
- Each extra block costs 1 durability (Unbreaking works), and Fortune and Silk Touch work on every block.
  It stops before the tool would break.
- Hammers and excavators have **4x the durability** of the normal tool, and dig at **60% speed**.
- Works in creative too (no durability).
- Line mining (Left Ctrl) doesn't apply to hammers and excavators, so you always get a clean 3x3, 1 deep.

## How it works (for coders)
`mining/AreaMiner.java`, server-side only.
- `AttackBlockCallback` records which face the player started hitting (the client sends it).
- `PlayerBlockBreakEvents.AFTER` then breaks the 8 neighbours on that face's plane with
  `player.gameMode.destroyBlock`, the normal break path: durability, enchantments, hunger, stats,
  XP and claim mods (which hook the BEFORE event) apply per block. Spawn protection is checked with
  `level.mayInteract`.
- Which tools do this is the item tag `my_girlfriends_mod:mines_3x3`. Hammers are also in
  `#minecraft:pickaxes` and excavators in `#minecraft:shovels`, so they take the normal enchantments.
- No chaining: our own extra breaks never start another 3x3, blocks broken by `BulkBreak` (tree felling,
  vein and line mining) never start one either, and `LineMiner` skips the `mines_3x3` tag. Tree felling and
  vein mining only run while sneaking and this only runs while not sneaking.
