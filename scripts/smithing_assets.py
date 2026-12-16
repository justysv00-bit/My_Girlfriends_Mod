# Generates art, models, blockstates, loot tables, recipes, tags and names for blacksmithing phase 1
# (forge, bellows, tongs, iron workpiece). Run from the repo folder: python scripts/smithing_assets.py
# Needs Pillow (pip install pillow). Safe to run again: it overwrites its own files only.
import json, os, random
from PIL import Image

NS = "my_girlfriends_mod"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
R = f"{ROOT}/src/main/resources"
A = f"{R}/assets/{NS}"
D = f"{R}/data/{NS}"
for d in (f"{A}/textures/block", f"{A}/textures/item", f"{A}/models/block", f"{A}/models/item",
          f"{A}/blockstates", f"{A}/items", f"{D}/loot_table/blocks", f"{D}/recipe"):
    os.makedirs(d, exist_ok=True)
def save(o, p): json.dump(o, open(p, "w", encoding="utf-8"), indent=2)

# ---------- block textures (16x16, a little random noise like the kitchen blocks) ----------
random.seed(23)
def tex(name, fn, var=6):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            c = fn(x, y); v = random.randint(-var, var)
            im.putpixel((x, y), tuple(max(0, min(255, ch + v)) for ch in c) + (255,))
    im.save(f"{A}/textures/block/{name}.png")

def brick(x, y):
    """Dark sooty stone bricks."""
    row = y // 4
    if y % 4 == 3: return (45, 42, 40)
    if (x + (4 if row % 2 else 0)) % 8 == 7: return (45, 42, 40)
    return (98, 94, 90) if row % 2 else (88, 84, 80)

def forge_front(lit):
    def f(x, y):
        # an arched opening onto the fire
        if 3 <= x <= 12 and 5 <= y <= 13 and not (y == 5 and x in (3, 12)):
            if x in (3, 12) or y in (5, 13): return (60, 56, 52)
            if lit:
                if y >= 10: return (255, 200, 70) if (x + y) % 2 else (240, 120, 30)
                return (200, 70, 20) if (x * y) % 3 else (250, 150, 40)
            return (30, 26, 24) if y < 11 else (50, 46, 44)
        return brick(x, y)
    return f
tex("forge_front", forge_front(False)); tex("forge_front_on", forge_front(True))
tex("forge_side", brick)
def forge_top(lit):
    def f(x, y):
        if x in (0, 15) or y in (0, 15): return (70, 66, 62)
        if 3 <= x <= 12 and 3 <= y <= 12:  # the coal bed
            if lit: return (255, 170, 50) if (x * 3 + y) % 5 == 0 else (190, 60, 20)
            return (30, 28, 28) if (x + y) % 3 else (55, 52, 52)
        return brick(x, y)
    return f
tex("forge_top", forge_top(False)); tex("forge_top_on", forge_top(True))

WOOD, WOOD_D, LEATHER, LEATHER_D, IRON = (140, 100, 60), (100, 70, 40), (120, 75, 45), (90, 55, 30), (90, 90, 95)
def bellows_side(x, y):
    if y <= 2 or y >= 13: return WOOD_D if x % 4 == 0 else WOOD  # the boards
    return LEATHER_D if (y - 3) % 3 == 0 else LEATHER            # folded leather
tex("bellows_side", bellows_side)
def bellows_front(x, y):
    if 6 <= x <= 9 and 6 <= y <= 9: return (25, 25, 28) if 7 <= x <= 8 and 7 <= y <= 8 else IRON  # the nozzle
    return bellows_side(x, y)
tex("bellows_front", bellows_front)
tex("bellows_top", lambda x, y: WOOD_D if x in (0, 15) or y in (0, 15) or x % 5 == 0 else WOOD)

# ---------- block models, blockstates, items, loot ----------
def orientable(name, front, side, top):
    save({"parent": "minecraft:block/orientable",
          "textures": {"front": f"{NS}:block/{front}", "side": f"{NS}:block/{side}", "top": f"{NS}:block/{top}"}},
         f"{A}/models/block/{name}.json")
orientable("forge", "forge_front", "forge_side", "forge_top")
orientable("forge_on", "forge_front_on", "forge_side", "forge_top_on")
orientable("bellows", "bellows_front", "bellows_side", "bellows_top")

ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
def with_rot(model, facing):
    v = {"model": f"{NS}:block/{model}"}
    if ROT[facing]: v["y"] = ROT[facing]
    return v
save({"variants": {f"facing={f},lit={l}": with_rot("forge_on" if l == "true" else "forge", f)
                   for f in ROT for l in ("false", "true")}}, f"{A}/blockstates/forge.json")
save({"variants": {f"facing={f}": with_rot("bellows", f) for f in ROT}}, f"{A}/blockstates/bellows.json")

for b in ("forge", "bellows"):
    save({"model": {"type": "minecraft:model", "model": f"{NS}:block/{b}"}}, f"{A}/items/{b}.json")
    save({"type": "minecraft:block", "pools": [{"bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
          "entries": [{"type": "minecraft:item", "name": f"{NS}:{b}"}], "rolls": 1.0}], "random_sequence": f"{NS}:blocks/{b}"},
         f"{D}/loot_table/blocks/{b}.json")

for tool, block in (("pickaxe", "forge"), ("axe", "bellows")):
    tp = f"{R}/data/minecraft/tags/block/mineable/{tool}.json"; t = json.load(open(tp, encoding="utf-8"))
    if f"{NS}:{block}" not in t["values"]: t["values"].append(f"{NS}:{block}")
    save(t, tp)

# ---------- item textures ----------
O = (30, 30, 34, 255)
def sprite(name, rows, pal):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), pal[ch])
    im.save(f"{A}/textures/item/{name}.png")

sprite("tongs", [
"................","..OO........OO..","..OaO......OaO..","...OaO....OaO...","....OaO..OaO....",".....OaOOaO.....",
"......OabO......",".....OaOOaO.....","....OaO..OaO....","...OwO....OwO...","..OwwO....OwwO..","..OwO......OwO..",
"..OO........OO..","................","................","................"],
       {'O': O, 'a': (150, 150, 158, 255), 'b': (200, 200, 205, 255), 'w': (110, 78, 48, 255)})

# The workpiece is drawn light grey on purpose: the item model tints it with its heat colour,
# so the same picture shows black iron, cherry red, orange, yellow or white.
sprite("iron_workpiece", [
"................","................","................","................","................","..........OOO...",
"........OOhhhO..","......OOhhhhgO..","....OOhhhhhggO..","..OOhhhhhhggO...","..OhhhhhhggOO...","..OggggggOO.....",
"...OOOOOO.......","................","................","................"],
       {'O': (110, 110, 110, 255), 'h': (255, 255, 255, 255), 'g': (215, 215, 215, 255)})

save({"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/tongs"}}, f"{A}/models/item/tongs.json")
save({"model": {"type": "minecraft:model", "model": f"{NS}:item/tongs"}}, f"{A}/items/tongs.json")
save({"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/iron_workpiece"}}, f"{A}/models/item/iron_workpiece.json")
# "tints": colour 0 of the item's custom model data (set by smithing/Workpiece.updateGlow). Default = cold iron grey.
save({"model": {"type": "minecraft:model", "model": f"{NS}:item/iron_workpiece",
                "tints": [{"type": "minecraft:custom_model_data", "index": 0, "default": 0x5C5C5C}]}},
     f"{A}/items/iron_workpiece.json")

# ---------- recipes ----------
def shaped(name, pattern, key):
    save({"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern, "result": {"id": f"{NS}:{name}"}},
         f"{D}/recipe/{name}.json")
shaped("forge", ["BIB", "BCB", "BBB"], {"B": "minecraft:stone_bricks", "I": "minecraft:iron_ingot", "C": "minecraft:charcoal"})
shaped("bellows", ["PPP", "LLL", "PIP"], {"P": "#minecraft:planks", "L": "minecraft:leather", "I": "minecraft:iron_ingot"})
shaped("tongs", ["I I", " I ", "S S"], {"I": "minecraft:iron_ingot", "S": "minecraft:stick"})

# ---------- names and messages ----------
lp = f"{A}/lang/en_us.json";

lang = json.load(open(lp,
encoding="utf-8"))
lang.update({
 "block.my_girlfriends_mod.forge": "Forge",
 "block.my_girlfriends_mod.bellows": "Bellows",
 "item.my_girlfriends_mod.tongs": "Tongs",
 "item.my_girlfriends_mod.iron_workpiece": "Iron Workpiece",
 "heat.my_girlfriends_mod.black": "Black (cold)",
 "heat.my_girlfriends_mod.dull_red": "Dull Red",
 "heat.my_girlfriends_mod.cherry_red": "Cherry Red",
 "heat.my_girlfriends_mod.orange": "Orange",
 "heat.my_girlfriends_mod.yellow": "Yellow",
 "heat.my_girlfriends_mod.white": "White",
 "heat.my_girlfriends_mod.sparking": "Sparking (burning!)",
 "message.my_girlfriends_mod.forge.cold": "The forge is cold. Right-click it with charcoal (best), coal or a lava bucket to light it",
 "message.my_girlfriends_mod.forge.status": "🔥 Fire: %s, %s seconds of fuel. In the fire: %s",
 "message.my_girlfriends_mod.forge.status_empty": "🔥 Fire: %s, %s seconds of fuel. Put an iron ingot in to heat it",
 "message.my_girlfriends_mod.forge.full": "The forge already holds two pieces",
 "message.my_girlfriends_mod.forge.empty": "Nothing in the fire to take out",
 "message.my_girlfriends_mod.forge.burned": "Ouch! Hold hot metal with Tongs in your other hand",
 "message.my_girlfriends_mod.bellows.no_forge": "Place the bellows right next to a forge",
 "tooltip.my_girlfriends_mod.heat": "Heat: %s (about %s °C)",
 "tooltip.my_girlfriends_mod.heat.use_tongs": "Too hot to hold! Keep Tongs in your other hand",
 "tooltip.my_girlfriends_mod.heat.burnt": "Burnt in the fire for %s s",
})
json.dump(lang, open(lp, "w", encoding="utf-8"), indent=2, ensure_ascii=False)
open(lp, "a", encoding="utf-8").write("\n")
print("done")