# Generates art, models, blockstates, loot tables, recipes, tags and names for the vegetable garden
# (8 crops, their seeds, the vegetables and 12 dishes). Run from the repo folder: python scripts/garden_assets.py
# Needs Pillow (pip install pillow). Safe to run again: it overwrites its own files only.
import json, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bakery_shapes import T  # reuses the bakery's bowl and loaf shapes
from PIL import Image

NS = "my_girlfriends_mod"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
R = f"{ROOT}/src/main/resources"
A = f"{R}/assets/{NS}"
D = f"{R}/data/{NS}"
for d in (f"{A}/textures/block", f"{A}/textures/item", f"{A}/models/block", f"{A}/models/item",
          f"{A}/blockstates", f"{A}/items", f"{D}/loot_table/blocks", f"{D}/recipe",
          f"{R}/data/minecraft/tags/item"):
    os.makedirs(d, exist_ok=True)
def save(o, p): json.dump(o, open(p, "w", encoding="utf-8"), indent=2)
def rgb(*c): return tuple(c) + (255,)
O = rgb(40, 28, 20)          # outline
random.seed(42)

# Every pixel is either fully see-through or fully solid. Minecraft 26.x picks the "cutout"
# render layer by itself for textures like that, so the crops need no extra client code.

# ======================= crop textures: 4 growth pictures per crop =======================
LEAF, LEAF_D, STEM = rgb(70, 150, 50), rgb(45, 110, 35), rgb(60, 120, 40)

def canvas(): return Image.new("RGBA", (16, 16), (0, 0, 0, 0))
def px(im, x, y, c):
    if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), c)
def blob(im, cx, cy, r, c, edge=None):
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r: px(im, x, y, edge if edge and d > r - 1 else c)

def vine(stage, fruit):
    """Tomato, bell pepper, cucumber: a bushy stem, with fruit on the last stage."""
    im = canvas(); h = [4, 8, 12, 14][stage]
    for x in (4, 11):
        for y in range(15, 15 - h, -1):
            px(im, x, y, STEM)
            if y % 3 == 0:
                for dx in (-2, -1, 1, 2): px(im, x + dx, y + (1 if abs(dx) == 2 else 0), LEAF if dx < 0 else LEAF_D)
    if stage == 3:
        for (x, y) in [(2, 5), (6, 8), (9, 4), (13, 9), (3, 11), (12, 13)]:
            fruit(im, x, y)
    return im

def tomato_fruit(im, x, y):
    for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)): px(im, x + dx, y + dy, rgb(220, 40, 30))
    px(im, x, y, rgb(250, 110, 90)); px(im, x + 1, y + 1, rgb(170, 25, 25))
def pepper_fruit(im, x, y):
    for dy in range(3):
        px(im, x, y + dy, rgb(200, 30, 25)); px(im, x + 1, y + dy, rgb(170, 20, 20))
    px(im, x, y - 1, STEM)
def cucumber_fruit(im, x, y):
    for dy in range(4):
        px(im, x, y + dy, rgb(110, 160, 60)); px(im, x + 1, y + dy, rgb(30, 80, 25) if dy % 2 else rgb(50, 105, 35))

def head(stage, inner, outer):
    """Lettuce, cabbage: a rosette that closes into a round head."""
    im = canvas()
    if stage == 0:
        for x, y in [(7, 14), (8, 13), (6, 13), (9, 14)]: px(im, x, y, LEAF)
        return im
    r = [0, 3, 4.5, 5.5][stage]
    blob(im, 7.5, 15 - r + 1, r, outer, LEAF_D)
    if stage == 3: blob(im, 7.5, 15 - r + 1.5, r - 2, inner)
    for x in range(16):  # loose outer leaves along the ground
        if (x + stage) % 3 == 0 and abs(x - 7.5) <= r + 2: px(im, x, 15, LEAF_D)
    return im

def bulb(stage, skin):
    """Onion, garlic: thin upright leaves, and the bulb shows at the bottom when ripe."""
    im = canvas(); h = [3, 6, 9, 10][stage]
    for x in (3, 6, 9, 12):
        lean = 1 if x > 8 else -1
        for i in range(h):
            px(im, x + (lean if i > h * 0.6 else 0), 15 - i, LEAF if x % 2 else LEAF_D)
    if stage == 3:
        for cx in (4, 11): blob(im, cx, 14, 2, skin, rgb(max(0, skin[0] - 50), max(0, skin[1] - 50), max(0, skin[2] - 50)))
    return im

def corn(stage):
    """Corn: one tall stalk with long leaves, tassel and yellow ears when ripe."""
    im = canvas(); h = [5, 9, 13, 16][stage]
    for x in (5, 10):
        for y in range(15, 15 - h, -1): px(im, x, y, STEM)
        for i, y in enumerate(range(13, 15 - h, -3)):
            d = -1 if i % 2 else 1
            for k in range(1, 4): px(im, x + d * k, y - (k // 2), LEAF if d > 0 else LEAF_D)
        if stage == 3:
            for y in range(6, 10): px(im, x + 1, y, rgb(240, 200, 60)); px(im, x + 2, y, rgb(220, 170, 40))
            px(im, x + 1, 5, LEAF); px(im, x, 0, rgb(200, 170, 90)); px(im, x - 1, 1, rgb(200, 170, 90)); px(im, x + 1, 1, rgb(200, 170, 90))
    return im

CROPS = {
    # block name: (picture for stage 0..3, item it drops when ripe, seed item or None if the vegetable plants itself)
    "tomatoes":     (lambda s: vine(s, tomato_fruit), "tomato", "tomato_seeds"),
    "bell_peppers": (lambda s: vine(s, pepper_fruit), "bell_pepper", "bell_pepper_seeds"),
    "cucumbers":    (lambda s: vine(s, cucumber_fruit), "cucumber", "cucumber_seeds"),
    "lettuces":     (lambda s: head(s, rgb(170, 220, 110), rgb(110, 185, 70)), "lettuce", "lettuce_seeds"),
    "cabbages":     (lambda s: head(s, rgb(190, 225, 170), rgb(120, 170, 110)), "cabbage", "cabbage_seeds"),
    "corn_stalks":  (corn, "corn", "corn_seeds"),
    "onions":       (lambda s: bulb(s, rgb(190, 120, 70)), "onion", None),
    "garlics":      (lambda s: bulb(s, rgb(240, 235, 220)), "garlic", None),
}
# Which picture each of the 8 ages uses (the same spacing as vanilla carrots: only age 7 looks ripe).
AGE_TO_STAGE = [0, 0, 1, 1, 1, 2, 2, 3]

for block, (draw, produce, seed) in CROPS.items():
    for s in range(4):
        draw(s).save(f"{A}/textures/block/{block}_stage{s}.png")
        save({"parent": "minecraft:block/crop", "textures": {"crop": f"{NS}:block/{block}_stage{s}"}},
             f"{A}/models/block/{block}_stage{s}.json")
    save({"variants": {f"age={a}": {"model": f"{NS}:block/{block}_stage{AGE_TO_STAGE[a]}"} for a in range(8)}},
         f"{A}/blockstates/{block}.json")

    # Loot: what breaking the plant drops. Same rules as vanilla wheat (seed crops) and carrots (onion, garlic).
    ripe = [{"condition": "minecraft:block_state_property", "block": f"{NS}:{block}", "properties": {"age": "7"}}]
    bonus = {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune",
             "formula": "minecraft:binomial_with_bonus_count", "parameters": {"extra": 3, "probability": 0.5714286}}
    if seed:
        pools = [
            {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [
                {"type": "minecraft:item", "name": f"{NS}:{produce}", "conditions": ripe},
                {"type": "minecraft:item", "name": f"{NS}:{seed}"}]}]},          # ripe: 1 vegetable, unripe: the seed back
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": ripe,                  # ripe: 0-3 seeds (more with Fortune)
             "entries": [{"type": "minecraft:item", "name": f"{NS}:{seed}", "functions": [bonus]}]}]
    else:
        pools = [
            {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": f"{NS}:{produce}"}]},
            {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": ripe,                  # ripe: 1-4 onions in total
             "entries": [{"type": "minecraft:item", "name": f"{NS}:{produce}", "functions": [bonus]}]}]
    save({"type": "minecraft:block", "functions": [{"function": "minecraft:explosion_decay"}], "pools": pools,
          "random_sequence": f"{NS}:blocks/{block}"}, f"{D}/loot_table/blocks/{block}.json")

# ======================= item textures =======================
def item_model(name):
    save({"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}}, f"{A}/items/{name}.json")
    save({"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}}, f"{A}/models/item/{name}.json")

def grid(name, rows, pal):
    """Draws a 16x16 picture from 16 strings. '.' is see-through, other letters are looked up in pal."""
    im = canvas(); p = {'O': O, **pal}
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), p[ch])
    im.save(f"{A}/textures/item/{name}.png"); item_model(name)

SEEDS = ["................", "................", "................", "................", "................",
         "......a.........", ".....aba...a....", "......a...aba...", "...a.......a....", "..aba...a.......",
         "...a...aba..a...", "........a..aba..", "....a.......a...", "...aba..........", "....a...........", "................"]
for name, a, b in [("tomato_seeds", (230, 200, 120), (250, 230, 170)), ("lettuce_seeds", (90, 80, 60), (140, 125, 95)),
                   ("cabbage_seeds", (70, 50, 45), (120, 90, 80)), ("bell_pepper_seeds", (240, 220, 150), (255, 245, 200)),
                   ("corn_seeds", (240, 190, 50), (255, 225, 110)), ("cucumber_seeds", (235, 230, 200), (255, 250, 230))]:
    grid(name, SEEDS, {'a': rgb(*a), 'b': rgb(*b)})

ROUND = ["................", "................", ".......gg.......", "......gGGg......", "....OOOggOOO....", "...OaaaaaaahaO..",
         "..OaaaaaaaahhaO.", "..OaaaaaaaaahaO.", "..OaaaaaaaaaaaO.", "..OaaaaaaaaaaaO.", "..ObaaaaaaaaaaO.", "..ObbaaaaaaaabO.",
         "...ObbaaaaaabO..", "....OObbbbbOO...", "......OOOOO.....", "................"]
grid("tomato", ROUND, {'a': rgb(220, 45, 35), 'b': rgb(170, 25, 25), 'h': rgb(250, 130, 110), 'g': rgb(70, 150, 50), 'G': rgb(45, 110, 35)})
BULB = ["................", ".......gg.......", ".......gG.......", ".......Gg.......", "......OaaO......", ".....OaaaaO.....",
        "....OaabaahO....", "...OaabaaaahO...", "...OabaaabahO...", "...OabaaabaaO...", "...OaabaabaaO...", "....OaabaaaO....",
        ".....OaaaaO.....", "......OOOO......", "......r.rr......", "................"]
grid("onion", BULB, {'a': rgb(190, 115, 65), 'b': rgb(150, 85, 45), 'h': rgb(225, 165, 110), 'g': rgb(70, 150, 50), 'G': rgb(45, 110, 35), 'r': rgb(200, 190, 160)})
grid("garlic", BULB, {'a': rgb(240, 235, 222), 'b': rgb(200, 190, 175), 'h': rgb(255, 255, 250), 'g': rgb(225, 215, 190), 'G': rgb(200, 190, 165), 'r': rgb(190, 175, 140)})
LEAFY = ["................", "................", "................", ".....OOOOOO.....", "...OOaabaaaOO...", "..OaabaacaabaO..",
         ".OaabaacccaabaO.", ".ObaaccbccaaabO.", ".OaaccbbbccaaaO.", ".OabcbbbbbcbaaO.", ".OabcbbbbbcbabO.", ".ObaccbbbccaabO.",
         "..OaaccccccaaO..", "...OObaaaabOO...", ".....OOOOOO.....", "................"]
grid("lettuce", LEAFY, {'a': rgb(110, 190, 70), 'b': rgb(80, 150, 50), 'c': rgb(170, 225, 110)})
grid("cabbage", LEAFY, {'a': rgb(130, 175, 120), 'b': rgb(100, 145, 95), 'c': rgb(195, 225, 175)})
grid("bell_pepper", ["................", "........g.......", "........G.......", ".......gG.......", "....OOOggOOO....", "...OaaaOOaahaO..",
                     "..OaaaaOaaahhaO.", "..OaaaaOaaaahaO.", "..OaaaaOaaaaaaO.", "..ObaaaOaaaaaaO.", "..ObaaaOaaaaabO.", "..ObbaaOaaaabbO.",
                     "...ObbaOaaabbO..", "....OObObbbOO...", "......O.OO......", "................"],
     {'a': rgb(210, 35, 30), 'b': rgb(160, 20, 20), 'h': rgb(250, 120, 100), 'g': rgb(70, 150, 50), 'G': rgb(45, 110, 35)})
EAR = ["................", "..........gg....", ".........gGO....", "........gOabO...", ".......gOaaabO..", "......gOababaO..",
       ".....gOaabaabO..", "....gOababaaO...", "...gOaabaabO....", "..gOababaaO.....", ".gGaabaabO......", ".gGbabaaO.......",
       "..gGGbbO........", "...gGgO.........", "....gg..........", "................"]
grid("corn", EAR, {'a': rgb(245, 205, 60), 'b': rgb(215, 165, 35), 'g': rgb(110, 170, 70), 'G': rgb(80, 135, 50)})
grid("roasted_corn", EAR, {'a': rgb(240, 185, 55), 'b': rgb(150, 95, 30), 'g': rgb(110, 170, 70), 'G': rgb(80, 135, 50)})
LONG = ["................", "................", "...........OO...", "..........OabO..", ".........OabaO..", "........ObaabO..",
        ".......OabaabO..", "......OaabaaO...", ".....OabaabO....", "....OabaabO.....", "...ObaabaO......", "..OaabaaO.......",
        "..ObbabO........", "...OOOO.........", "................", "................"]
grid("cucumber", LONG, {'a': rgb(60, 130, 45), 'b': rgb(35, 90, 30)})
grid("pickle", LONG, {'a': rgb(130, 150, 50), 'b': rgb(90, 110, 35)})
grid("roasted_bell_pepper", ["................", "................", "................", "................", "........g.......",
                             "....OOOOgOOO....", "...OaabaaabaO...", "..OabaaabaabaO..", "..ObaaabaaaabO..", "..OaabaaaabaaO..", "...ObbaabbaaO...",
                             "....OOObbbOO....", ".......OOO......", "................", "................", "................"],
     {'a': rgb(185, 40, 30), 'b': rgb(90, 25, 15), 'g': rgb(70, 110, 40)})
grid("popcorn", ["................", "................", "....a..b...a....", "...aaabaa.aab...", "..abaaaabaaaba..",
                 "..aaabaaaaabaa..", "...OOOOOOOOOO...", "...OrrwwrrwwO...", "...OrrwwrrwwO...", "....OrwwrrwO....",
                 "....OrwwrrwO....", "....OrwwrrwO....", "....OrwwrrwO....", ".....OOOOOO.....", "................", "................"],
     {'a': rgb(255, 250, 225), 'b': rgb(240, 200, 90), 'r': rgb(210, 40, 40), 'w': rgb(245, 245, 245)})
grid("fried_onions", ["................", "................", "................", "....OOO..OOO....", "...OaabOOabaO...",
                      "...ObOObOObOO...", "..OOaOOOaOOabO..", ".OabOOabOOabOaO.", ".ObOaOOaOObOObO.", ".OOabaOOabaOabO.",
                      "..OOOOOOOOOOOO..", "................", "................", "................", "................", "................"],
     {'a': rgb(215, 150, 60), 'b': rgb(170, 100, 35)})
grid("garlic_bread", T["loaf_long"], {'a': rgb(225, 170, 85), 'b': rgb(180, 115, 45),   # golden crust
                                      'c': rgb(110, 170, 50), 'd': rgb(250, 240, 205)})                                          # herbs, garlic butter

BOWL = {'w': rgb(150, 105, 65), 'g': rgb(120, 82, 50)}
def bowl(name, liquid, bits):
    grid(name, T["bowl"], {**BOWL, 'a': rgb(*liquid), 'e': rgb(*bits)})
bowl("tomato_soup", (200, 50, 35), (245, 240, 230))
bowl("french_onion_soup", (150, 90, 40), (235, 200, 120))
bowl("corn_chowder", (240, 225, 170), (245, 200, 60))
bowl("garden_vegetable_soup", (205, 90, 50), (90, 160, 60))
bowl("garden_salad", (110, 185, 70), (220, 45, 35))
bowl("coleslaw", (225, 230, 200), (240, 150, 50))

# ======================= recipes =======================
def shapeless(name, ings, count=1):
    save({"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ings,
          "result": {"id": f"{NS}:{name}", "count": count}}, f"{D}/recipe/{name}.json")
shapeless("garden_salad", ["minecraft:bowl", f"{NS}:lettuce", f"{NS}:tomato", f"{NS}:cucumber"])
shapeless("coleslaw", ["minecraft:bowl", f"{NS}:cabbage", "minecraft:carrot", f"{NS}:cream"])
shapeless("garlic_bread", ["minecraft:bread", f"{NS}:garlic", f"{NS}:butter"])
shapeless("pickle", [f"{NS}:cucumber", f"{NS}:salt"])
# Seeds from vegetables, so you never run out (like melon slices -> melon seeds)
for veg in ("tomato", "lettuce", "cabbage", "bell_pepper", "corn", "cucumber"):
    shapeless(f"{veg}_seeds", [f"{NS}:{veg}"], 2)
# Roasted corn: furnace (10 s), smoker (5 s) or campfire (30 s), like a baked potato
for kind, time, suffix in (("smelting", 200, ""), ("smoking", 100, "_from_smoking"), ("campfire_cooking", 600, "_from_campfire_cooking")):
    save({"type": f"minecraft:{kind}", "category": "food", "cookingtime": time, "experience": 0.35,
          "ingredient": f"{NS}:corn", "result": {"id": f"{NS}:roasted_corn"}}, f"{D}/recipe/roasted_corn{suffix}.json")

# ======================= tags =======================
# Farmer villagers plant anything in this tag. "replace": false adds to vanilla's list instead of replacing it.
save({"replace": False, "values": [f"{NS}:{s}" for s in ("tomato_seeds", "lettuce_seeds", "cabbage_seeds",
                                                         "bell_pepper_seeds", "corn_seeds", "cucumber_seeds", "onion", "garlic")]},
     f"{R}/data/minecraft/tags/item/villager_plantable_seeds.json")

# ======================= names =======================
lp = f"{A}/lang/en_us.json"; lang = json.load(open(lp, encoding="utf-8"))
names = {
    "tomato_seeds": "Tomato Seeds", "lettuce_seeds": "Lettuce Seeds", "cabbage_seeds": "Cabbage Seeds",
    "bell_pepper_seeds": "Bell Pepper Seeds", "corn_seeds": "Corn Seeds", "cucumber_seeds": "Cucumber Seeds",
    "onion": "Onion", "garlic": "Garlic", "tomato": "Tomato", "lettuce": "Lettuce", "cabbage": "Cabbage",
    "bell_pepper": "Bell Pepper", "corn": "Corn", "cucumber": "Cucumber",
    "tomato_soup": "Tomato Soup", "french_onion_soup": "French Onion Soup", "corn_chowder": "Corn Chowder",
    "garden_vegetable_soup": "Garden Vegetable Soup", "popcorn": "Popcorn", "fried_onions": "Fried Onions",
    "roasted_bell_pepper": "Roasted Bell Pepper", "roasted_corn": "Roasted Corn", "garden_salad": "Garden Salad",
    "coleslaw": "Coleslaw", "garlic_bread": "Garlic Bread", "pickle": "Pickle",
}
lang.update({f"item.{NS}.{k}": v for k, v in names.items()})
lang.update({f"block.{NS}.{b}": n for b, n in {"tomatoes": "Tomatoes", "lettuces": "Lettuce", "cabbages": "Cabbages",
                                               "bell_peppers": "Bell Peppers", "corn_stalks": "Corn", "cucumbers": "Cucumbers", "onions": "Onions", "garlics": "Garlic"}.items()})
lang[f"itemGroup.{NS}.garden"] = "My Girlfriend's Garden"
json.dump(lang, open(lp, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
open(lp, "a", encoding="utf-8").write("\n")
print("done")