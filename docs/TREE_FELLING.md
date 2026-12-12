# Tree felling

Hold **Shift** and break the **bottom log** of a tree with an **axe**, and the whole tree comes down at once.
Tracked in issue #36 (milestone 0.3.0). Code: `src/main/java/com/justys/mygirlfriendsmod/tree/TreeFeller.java`.
See also [vein mining](VEIN_MINING.md), which works the same way with a pickaxe.

## Rules
| Rule | Why |
|---|---|
| Needs an axe in your main hand | Feels earned, and you can still punch single logs |
| Only from the bottom log (no log directly underneath) | Breaking a log in the middle of a trunk stays normal |
| Only while holding Shift (sneaking) | Normal chopping stays one log at a time; Shift is the only key the server can see without extra client code |
| Survival and adventure only | Creative builders never lose a build by accident |
| Each log costs 1 durability (Unbreaking works) | Same as mining by hand |
| Stops before your axe would break | Never lose a favourite axe to a big tree |
| Logs must touch natural leaves (or nether wart blocks / shroomlight) | Player-placed leaves are marked "persistent", so log cabins and log walls aren't felled |
| Same log type only, connected sideways, up and diagonally, never below the stump | Picks up acacia and dark oak branches, skips the next tree of a different wood |
| At most 256 logs, within 10 blocks sideways of the stump | Keeps one break cheap on a server |
| All drops land at the stump | No logs stuck on leaves 20 blocks up |

Leaves are left to decay the vanilla way, so you still get saplings and apples. Nether wart blocks
and shroomlights stay floating, the same as when you chop a crimson or warped tree by hand.

## Multiplayer
Runs only on the server. Every log is broken through the player's normal block-break path
(`ServerPlayerGameMode.destroyBlock`), so durability, enchantments, hunger, stats, spawn protection
and land-claim mods apply to every log, not just the first.

## Known limits
- If a player builds right against a natural tree using the **same** log type and the logs touch,
  the build's logs can come down with the tree. Don't hold Shift when chopping next to a build.
- Two trees of the same wood whose logs touch (big dark oak forests) can fall together.

## Possible later
- Server config: turn on/off, max logs.
- A rebindable "Fell tree" key (e.g. Ctrl) instead of Shift. Needs a client keybind plus a network packet, and Ctrl clashes with sprint by default.
- Fast leaf decay after felling.
