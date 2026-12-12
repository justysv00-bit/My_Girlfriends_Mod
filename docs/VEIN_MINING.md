# Vein mining

Hold **Shift** and mine an **ore** with a **pickaxe**, and every touching ore of the same kind comes out too.
Tracked in issue #38 (milestone 0.3.0). Code: `src/main/java/com/justys/mygirlfriendsmod/harvest/VeinMiner.java`,
sharing `BulkBreak.java` with [tree felling](TREE_FELLING.md).

## Rules
| Rule | Why |
|---|---|
| Only while holding Shift, with a pickaxe in your main hand | Normal mining stays one block at a time |
| Survival and adventure only | Creative is left alone |
| Only blocks in the `c:ores` tag | Ores only, never stone, so it can't dig tunnels. Works with other mods' ores too |
| Same ore family: stone and deepslate versions join (e.g. iron + deepslate iron) | One vein is one vein |
| Pickaxe must be able to harvest the ore | A stone pickaxe on diamond ore won't destroy the whole vein for nothing |
| Each ore costs 1 durability (Unbreaking works); Fortune and Silk Touch apply to every ore | Same as mining by hand |
| Stops before your pickaxe would break | Never lose a favourite pickaxe |
| At most 64 ores, within 8 blocks of the first one, nearest first | Keeps one break cheap on a server |
| All drops and XP land where you mined | No items left in hidden pockets |

## Multiplayer
Server only, same as tree felling: every ore goes through the player's normal block-break path, so
spawn protection and land-claim mods apply to each block.

## Possible later
- Server config: turn on/off, max ores, extra blocks (e.g. glowstone, amethyst, clay).
