# Baker Villager (0.3.0)

A new villager job, like the fletcher or toolsmith. Bakers sell the mod's baking ingredients and
treats for emeralds, and buy ingredients and cupcakes back from you. Issue #41.

## How to get one
Place an **Oven** near an unemployed villager (no job, not a nitwit). They walk to it, claim it and
put on a white baker's cap and a flour-dusted apron with a pink tie. One oven = one baker.
Break the oven before you've traded with them and they lose the job again, the same as vanilla.

Bakers don't spawn in villages on their own yet, because village buildings don't contain ovens.
A bakery building is planned for 0.9.0 (medieval settlements).

Zombie villagers keep the job: a zombie baker wears the same outfit, a bit grubby. Cure them as usual.
As **Hero of the Village**, bakers throw you a vanilla cupcake, bread or a cookie.

## Trades
Each level offers **2 of the trades** listed for it, picked at random, so two bakers can differ.
Prices change with reputation and demand like any villager.

| Level | Baker buys (you get emeralds) | Baker sells (you pay emeralds) |
|---|---|---|
| 1 Novice | 12 Flour → 1 emerald · 16 Eggs → 1 emerald | 1 emerald → 8 Flour · 1 emerald → 4 Dough |
| 2 Apprentice | 16 Sugar → 1 emerald · 6 Butter → 1 emerald | 1 emerald → 3 Butter · 1 emerald → 3 Vanilla Cupcakes |
| 3 Journeyman | 12 Cocoa Beans → 1 emerald | 2 emeralds → 4 Cupcake Batter · 3 emeralds → Mixing Bowl · 3 emeralds → Rolling Pin |
| 4 Expert | 6 Vanilla Cupcakes → 1 emerald · 4 Honey Bottles → 1 emerald | 4 emeralds → Cutting Board · 3 emeralds → 3 Kitchen Counters |
| 5 Master | | 3 emeralds → 12 Vanilla Cupcakes · 6 emeralds → Cupboard · 10 emeralds → Icebox |

Food from a baker is **fresh** when you get it and starts spoiling from then (see `RECIPES.md`, Spoilage).
Bakers take food in any freshness, as long as it hasn't spoiled.

Cocoa beans and honey bottles are bought now because chocolate and honey sticky buns arrive later in 0.3.0;
bakers can sell those once they exist.

## For server owners: changing the trades
Trades are data files (Minecraft 26.x `villager_trade` and `trade_set`), so a data pack can change
them without any code:

| File | What it controls |
|---|---|
| `data/my_girlfriends_mod/villager_trade/baker/<level>/<trade>.json` | One trade: `wants`, `gives`, `max_uses`, `xp`, `reputation_discount` |
| `data/my_girlfriends_mod/tags/villager_trade/baker/level_<n>.json` | Which trades a level can pick from (add your own here) |
| `data/my_girlfriends_mod/trade_set/baker/level_<n>.json` | How many trades a level offers (`amount`) |

The oven is the job site through the point-of-interest type `my_girlfriends_mod:baker`, listed in
`#minecraft:acquirable_job_site`. The oven is also in the `#c:villager_job_sites` block and item tags.

## Code
`villager/ModVillagers.java` registers the job site and the profession; everything else is data.
Textures: `textures/entity/villager/profession/baker.png` and `textures/entity/zombie_villager/profession/baker.png`.

## Later
- A bakery building in villages so bakers appear naturally (0.9.0).
- Bakers sell new 0.3.0 baked goods as they're added (chocolate cupcakes, pies, cookies, bread).
- Town bakers sell recipe cards and give baking quests (0.7.0 to 0.9.0, see `PROFESSIONS_AND_FACTION_QUESTS.md`).
