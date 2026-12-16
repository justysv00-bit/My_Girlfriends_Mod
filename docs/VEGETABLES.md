# Vegetable garden

Eight vegetables that aren't in vanilla Minecraft, grown on farmland like wheat and carrots,
plus 12 dishes that use them. Code: `src/main/java/com/justys/mygirlfriendsmod/farming/`.
Art and data: `scripts/garden_assets.py`.

## Getting started

Break grass (short or tall). 8% of the time it drops one of the eight things you can plant,
picked at random, on top of the usual wheat seeds. Plant them on farmland with water nearby.
A ripe crop drops one vegetable and 0 to 3 seeds back (more with Fortune), just like wheat.
You can also craft 1 vegetable into 2 of its seeds.

Farmer villagers can plant them too (they're in the `minecraft:villager_plantable_seeds` tag).

## The vegetables

| Plant | You plant | Harvest | Hunger |
|---|---|---|---|
| Tomatoes | Tomato Seeds | Tomato | 2 |
| Lettuce | Lettuce Seeds | Lettuce | 2 |
| Cabbages | Cabbage Seeds | Cabbage | 3 |
| Bell Peppers | Bell Pepper Seeds | Bell Pepper | 3 |
| Corn | Corn Seeds | Corn | 3 |
| Cucumbers | Cucumber Seeds | Cucumber | 2 |
| Onions | Onion (like a carrot) | 1 to 4 Onions | 2 |
| Garlic | Garlic (like a carrot) | 1 to 4 Garlic | 1 |

Raw vegetables don't spoil, the same as vanilla carrots and potatoes.

## Dishes

| Dish | How | Hunger | Keeps (room / icebox / cupboard days) |
|---|---|---|---|
| Tomato Soup | Pot: Tomato, Tomato, Salt | 7 | 2 / 8 / 2 |
| French Onion Soup | Pot: Onion, Onion, Bread, Butter | 9 | 2 / 8 / 2 |
| Corn Chowder | Pot: Corn, Potato, Cream | 9 | 2 / 8 / 2 |
| Garden Vegetable Soup | Pot: Tomato, Onion, Cabbage, Salt | 8 | 2 / 8 / 2 |
| Popcorn (x3) | Frying pan: Corn | 2 each | 5 / 3 / 10 |
| Fried Onions | Frying pan: Onion | 3 | 2 / 8 / 2 |
| Roasted Bell Pepper | Frying pan: Bell Pepper | 5 | 2 / 8 / 2 |
| Roasted Corn | Furnace, smoker or campfire: Corn | 6 | 2 / 8 / 2 |
| Garden Salad | Crafting: Bowl, Lettuce, Tomato, Cucumber | 6 | 1 / 4 / 1 |
| Coleslaw | Crafting: Bowl, Cabbage, Carrot, Cream | 5 | 2 / 8 / 2 |
| Garlic Bread | Crafting: Bread, Garlic, Butter | 7 | 3 / 2 / 5 |
| Pickle | Crafting: Cucumber, Salt | 3 | never spoils |

Pot recipes: fill the pot with water, put it on a lit stove, add exactly these ingredients,
wait 20 seconds, and serve with bowls (3 servings). Pan recipes: put the pan on a lit stove,
add the item, and take it off before it burns.

## Ideas for later

- Corn as a 2-block-tall plant.
- Oven dishes: stuffed peppers, corn bread, vegetable pie.
- Farmer villager trades for the seeds, and vegetables in village farms.
- Quest hooks: `mgm:onion` is already in the questgen farming list.`