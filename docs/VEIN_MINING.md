# Vein mining

Hold **Shift** and mine with a **pickaxe, shovel or hoe**, and every touching block of the same kind comes out too.

| Tool | What chains |
|---|---|
| Pickaxe | Ores only (stone and deepslate versions count as one vein). Never stone |
| Shovel | The same block, if it's a shovel block: a gravel, sand, clay, snow or dirt patch. Up to 10 blocks |
| Hoe | The same block, if it's a hoe block: leaves, hay, moss, sculk, nether wart blocks |
| Axe | Tree felling instead (see [tree felling](TREE_FELLING.md)) |

Shovel vein mining also works on dirt and grass, so it's capped at 10 blocks (counting the one you mine).
Tracked in issue #38 (milestone 0.3.0). Code: `src/main/java/com/justys/mygirlfriendsmod/harvest/VeinMiner.java`,
sharing `BulkBreak.java` with [tree felling](TREE_FELLING.md).

## Rules
| Rule | Why |
|---|---|
| Only while holding Shift, with the tool in your main hand | Normal mining stays one block at a time |
| Survival and adventure only | Creative is left alone |
| Pickaxe: only blocks in the `c:ores` tag | Never stone, so it can't dig tunnels. Works with other mods' ores too |
| Pickaxe: same ore family, stone and deepslate versions join (e.g. iron + deepslate iron) | One vein is one vein |
| Tool must be able to harvest the block | A stone pickaxe on diamond ore won't destroy the whole vein for nothing |
| Each block costs 1 durability (Unbreaking works); Fortune and Silk Touch apply to every block | Same as mining by hand |
| Stops before your tool would break | Never lose a favourite tool |
| At most 64 blocks (10 for shovels), within 8 blocks of the first one, nearest first | Keeps one break cheap on a server |
| All drops and XP land where you mined | No items left in hidden pockets |

## Multiplayer
Server only, same as tree felling: every block goes through the player's normal block-break path, so
spawn protection and land-claim mods apply to each block.

## Possible later
- Server config: turn on/off, max blocks, extra pickaxe blocks (e.g. glowstone, amethyst).
