# Line mining

Press **Left Ctrl** while holding a **pickaxe, shovel, axe or hoe** to turn line mining on or off
("Line mining: ON/OFF" shows above the hotbar). While it's on, every block you mine also mines the blocks
**straight behind it** in the direction you're looking, as long as they're blocks that tool is meant for
(pickaxe: stone and ores, shovel: dirt, sand, gravel, axe: wood, hoe: leaves, hay, moss...).
Better tools dig a longer line. Tracked in issue #44 (milestone 0.3.0).
Code: `harvest/LineMiner.java` (server), `harvest/MiningTool.java` (tool types and tiers) and
`client/LineMiningKey.java` (the key), sharing `BulkBreak.java` with [tree felling](TREE_FELLING.md)
and [vein mining](VEIN_MINING.md).

## Line length (blocks, including the one you mine)
Same for every tool type.

| Tool material | Blocks |
|---|---|
| Wooden | 2 |
| Stone | 3 |
| Copper, Golden | 4 |
| Iron | 5 |
| Diamond | 7 |
| Netherite | 9 |
| Tools from other mods | 3 |

## Rules
| Rule | Why |
|---|---|
| Mining tools only; a hand, sword or anything else mines one block | Tools do the digging |
| Hammers and excavators don't line mine | They already dig 3x3 ([area mining](AREA_MINING.md)) |
| Left Ctrl only toggles while you hold a mining tool | Left Ctrl is also vanilla's sprint key. Rebind it in Options > Controls > Gameplay > "Toggle Line Mining" |
| Direction is where you look, including straight up or down | "Straight ahead of you" |
| Stops at the first air gap, liquid, or block the tool isn't meant for or can't harvest | Never digs through caves into the unknown, never breaks bedrock |
| Not while holding Shift | Shift is vein mining and tree felling |
| Each block costs durability; Fortune and Silk Touch apply; stops before the tool breaks | Same as mining by hand |
| Drops land where you mined | No items left down the tunnel |
| Turns off when you log out; survival/adventure only | Simple and safe |

## Multiplayer
The key only sends a "toggle" packet. The server keeps the on/off state per player and breaks each block
through the normal block-break path, so spawn protection and land-claim mods apply.
