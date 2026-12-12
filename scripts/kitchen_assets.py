# Generates art, models, blockstates, loot tables, recipes and names for the kitchen extras
# (sourdough, stove, cooking pot, frying pan, cooling rack). Run: python scripts/kitchen_assets.py
import json, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from bakery_shapes import T
from PIL import Image

NS = "my_girlfriends_mod"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
R = f"{ROOT}/src/main/resources"
A = f"{R}/assets/{NS}"
D = f"{R}/data/{NS}"
O = (40, 28, 20, 255)
def rgb(*c): return tuple(c) + (255,)
def save(o, p): json.dump(o, open(p, "w"), indent=2)
BOWL = {'w': rgb(150,105,65), 'g': rgb(120,82,50)}

T["fried_egg"] = [
"................","................","................","....OOOOOO......","...OwwwwwwOO....","..OwwwwwwwwwO...",
"..OwwwOOOwwwO...","..OwwOyyyOwwO...","..OwwOyYyOwwwO..","...OwOyyyOwwwO..","...OwwOOOwwwO...","....OwwwwwwO....",
".....OOOOOO.....","................","................","................"]
T["pancakes"] = [
"................","................","................","......OOOO......","....OOhhhhOO....","...OyhhaaahhO...",
"..OaaaaaaaaaaO..","..ObbbbbbbbbbO..","..OaaaaaaaaaaO..","..ObbbbbbbbbbO..","..OaaaaaaaaaaO..","...ObbbbbbbbO...",
"....OOOOOOOO....","................","................","................"]
T["bacon"] = [
"................","................","...........OO...",".........OOaaO..",".......OOabbaO..",".....OOabbaaO...",
"...OOabbaaOO....","..OabbaaOO......","..OaaaOO..OO....",".OabOO..OOaaO...",".OaO..OOabbaO...","..OOOOabbaaO....",
"....OabbaaO.....","....OOOOOO......","................","................"]

def make(name, shape, pal):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = {'O': O, **BOWL, **pal}
    for y, row in enumerate(T[shape]):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y), p.get(ch, p.get('a')))
    im.save(f"{A}/textures/item/{name}.png")
    save({"model": {"type": "minecraft:model", "model": f"{NS}:item/{name}"}}, f"{A}/items/{name}.json")
    save({"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{name}"}}, f"{A}/models/item/{name}.json")

def stew(name, liquid, bits):
    make(name, "bowl", {'a': rgb(*liquid), 'e': rgb(*bits)})

ITEMS = {
 "sourdough_starter": ("Sourdough Starter", lambda n: make(n, "jar", dict(a=rgb(240,230,200), b=rgb(205,190,155), c=rgb(255,250,235), d=rgb(160,110,70), e=rgb(225,210,175)))),
 "dormant_sourdough_starter": ("Dormant Sourdough Starter", lambda n: make(n, "jar", dict(a=rgb(200,195,170), b=rgb(160,150,120), c=rgb(220,215,195), d=rgb(120,85,55), e=rgb(180,170,140)))),
 "sourdough_dough": ("Sourdough Dough", lambda n: make(n, "round_loaf", dict(a=rgb(235,222,190), b=rgb(205,188,150), c=rgb(250,240,220), d=rgb(225,208,172)))),
 "sourdough_loaf": ("Sourdough Loaf", lambda n: make(n, "round_loaf", dict(a=rgb(170,110,55), b=rgb(120,75,35), c=rgb(205,150,90), d=rgb(235,215,170)))),
 "vegetable_stew": ("Vegetable Stew", lambda n: stew(n, (190,90,60), (240,140,40))),
 "beef_stew": ("Beef Stew", lambda n: stew(n, (130,70,40), (200,110,60))),
 "chicken_soup": ("Chicken Soup", lambda n: stew(n, (235,200,110), (250,235,200))),
 "fish_chowder": ("Fish Chowder", lambda n: stew(n, (240,235,215), (230,170,120))),
 "pumpkin_soup": ("Pumpkin Soup", lambda n: stew(n, (230,130,40), (250,240,220))),
 "creamy_mushroom_soup": ("Creamy Mushroom Soup", lambda n: stew(n, (215,195,160), (150,110,80))),
 "fried_egg": ("Fried Egg", lambda n: make(n, "fried_egg", dict(w=rgb(250,250,245), y=rgb(250,190,40), Y=rgb(255,230,120)))),
 "hash_browns": ("Hash Browns", lambda n: make(n, "block", dict(a=rgb(215,160,70), b=rgb(165,110,40), c=rgb(240,200,110), d=rgb(190,130,50)))),
 "bacon": ("Bacon", lambda n: make(n, "bacon", dict(a=rgb(175,70,55), b=rgb(240,210,190)))),
 "pancakes": ("Pancakes", lambda n: make(n, "pancakes", dict(a=rgb(225,170,90), b=rgb(180,120,55), h=rgb(250,230,140), y=rgb(255,245,200)))),
}
lang = json.load(open(f"{A}/lang/en_us.json"))
for k, (nm, fn) in ITEMS.items():
    fn(k); lang[f"item.{NS}.{k}"] = nm

# ---------- block textures ----------
random.seed(11)
def tex(name, fn, var=6):
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            c = fn(x, y); v = random.randint(-var, var)
            im.putpixel((x, y), tuple(max(0, min(255, ch + v)) for ch in c) + (255,))
    im.save(f"{A}/textures/block/{name}.png")
IRON = (60, 60, 66)
def stove_front(lit):
    def f(x, y):
        if x in (0, 15) or y in (0, 15): return (40, 40, 45)
        if 3 <= x <= 12 and 6 <= y <= 12:
            if x in (3, 12) or y in (6, 12): return (90, 90, 95)
            if lit: return (250, 150, 40) if (x + y) % 3 else (255, 220, 90)
            return (20, 18, 18)
        if y == 3 and x in (4, 7, 10): return (190, 160, 60)
        return IRON
    return f
tex("stove_front", stove_front(False)); tex("stove_front_on", stove_front(True))
tex("stove_side", lambda x, y: (40, 40, 45) if x in (0, 15) or y in (0, 15) else IRON)
def stove_top(x, y):
    for cx, cy in ((4, 4), (11, 11), (11, 4), (4, 11)):
        if abs(abs(x - cx) + abs(y - cy) - 2) < 1: return (110, 110, 115)
    return (35, 35, 40)
tex("stove_top", stove_top)
tex("pot_metal", lambda x, y: (150, 150, 158) if (x + y) % 5 else (125, 125, 132), 4)
tex("pot_inside", lambda x, y: (70, 70, 76), 3)
tex("pot_water", lambda x, y: (60, 100, 200), 6)
tex("pot_stew", lambda x, y: (175, 95, 50) if (x * 3 + y) % 5 else (230, 150, 60), 6)
tex("pan_metal", lambda x, y: (55, 55, 60), 4)
tex("pan_handle", lambda x, y: (110, 75, 45), 5)
tex("pan_food", lambda x, y: (245, 235, 200) if (x - 8) ** 2 + (y - 8) ** 2 > 6 else (250, 190, 40), 4)
tex("pan_food_done", lambda x, y: (225, 160, 80) if (x + y) % 4 else (190, 120, 50), 5)
tex("cooling_rack", lambda x, y: (170, 170, 178) if x % 3 == 0 or y % 3 == 0 else (0, 0, 0), 4)
# cooling rack needs transparency
im = Image.open(f"{A}/textures/block/cooling_rack.png").convert("RGBA")
for y in range(16):
    for x in range(16):
        if not (x % 3 == 0 or y % 3 == 0): im.putpixel((x, y), (0, 0, 0, 0))
im.save(f"{A}/textures/block/cooling_rack.png")

def face(t, uv, cull=None):
    f = {"uv": uv, "texture": t}
    if cull: f["cullface"] = cull
    return f
def box(frm, to, side, top, bottom=None, sides=None):
    f = {}
    for d in ["north", "south", "east", "west"]:
        uv = [frm[0], 16 - to[1], to[0], 16 - frm[1]] if d in ("north", "south") else [frm[2], 16 - to[1], to[2], 16 - frm[1]]
        f[d] = face((sides or {}).get(d, side), uv)
    if top: f["up"] = face(top, [frm[0], frm[2], to[0], to[2]])
    if bottom: f["down"] = face(bottom, [frm[0], frm[2], to[0], to[2]])
    return {"from": frm, "to": to, "faces": f}

# stove: orientable cube
for lit in ("", "_on"):
    save({"parent": "minecraft:block/orientable", "textures": {"front": f"{NS}:block/stove_front{lit}", "side": f"{NS}:block/stove_side", "top": f"{NS}:block/stove_top"}}, f"{A}/models/block/stove{lit}.json")
save({"variants": {f"facing={f},lit={l}": ({"model": f"{NS}:block/stove{'_on' if l == 'true' else ''}"} | ({"y": r} if r else {}))
      for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for l in ("false", "true")}}, f"{A}/blockstates/stove.json")
save({"model": {"type": "minecraft:model", "model": f"{NS}:block/stove"}}, f"{A}/items/stove.json")

# cooking pot: walls + contents level
for i, c in enumerate(["empty", "water", "stew"]):
    els = [box([2, 0, 2], [14, 1, 14], "#metal", "#inside", "#metal"),
           box([2, 1, 2], [14, 10, 3], "#metal", "#metal"), box([2, 1, 13], [14, 10, 14], "#metal", "#metal"),
           box([2, 1, 3], [3, 10, 13], "#metal", "#metal"), box([13, 1, 3], [14, 10, 13], "#metal", "#metal"),
           box([0, 7, 7], [2, 8, 9], "#metal", "#metal", "#metal"), box([14, 7, 7], [16, 8, 9], "#metal", "#metal", "#metal")]
    tx = {"particle": f"{NS}:block/pot_metal", "metal": f"{NS}:block/pot_metal", "inside": f"{NS}:block/pot_inside"}
    if c != "empty":
        els.append({"from": [3, 1, 3], "to": [13, 8, 13], "faces": {"up": face("#liquid", [3, 3, 13, 13])}})
        tx["liquid"] = f"{NS}:block/pot_{c}"
    save({"parent": "minecraft:block/block", "textures": tx, "elements": els,
          "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.8, 0.8, 0.8], "translation": [0, 2, 0]}}}, f"{A}/models/block/cooking_pot_{c}.json")
save({"variants": {f"contents={i}": {"model": f"{NS}:block/cooking_pot_{c}"} for i, c in enumerate(["empty", "water", "stew"])}}, f"{A}/blockstates/cooking_pot.json")
save({"model": {"type": "minecraft:model", "model": f"{NS}:block/cooking_pot_empty"}}, f"{A}/items/cooking_pot.json")

# frying pan: flat pan + handle (+ food)
for i, c in enumerate(["empty", "cooking", "done"]):
    els = [box([3, 0, 3], [13, 1, 13], "#metal", "#metal", "#metal"),
           box([3, 1, 3], [13, 2, 4], "#metal", "#metal"), box([3, 1, 12], [13, 2, 13], "#metal", "#metal"),
           box([3, 1, 4], [4, 2, 12], "#metal", "#metal"), box([12, 1, 4], [13, 2, 12], "#metal", "#metal"),
           box([7, 1, 13], [9, 2, 16], "#handle", "#handle", "#handle")]
    tx = {"particle": f"{NS}:block/pan_metal", "metal": f"{NS}:block/pan_metal", "handle": f"{NS}:block/pan_handle"}
    if c != "empty":
        els.append(box([5, 1, 5], [11, 1.5, 11], "#food", "#food"))
        tx["food"] = f"{NS}:block/pan_food" + ("_done" if c == "done" else "")
    save({"parent": "minecraft:block/block", "textures": tx, "elements": els,
          "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.9, 0.9, 0.9], "translation": [0, 3, 0]}}}, f"{A}/models/block/frying_pan_{c}.json")
save({"variants": {f"contents={i},facing={f}": ({"model": f"{NS}:block/frying_pan_{c}"} | ({"y": r} if r else {}))
      for i, c in enumerate(["empty", "cooking", "done"]) for f, r in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}},
     f"{A}/blockstates/frying_pan.json")
save({"model": {"type": "minecraft:model", "model": f"{NS}:block/frying_pan_empty"}}, f"{A}/items/frying_pan.json")

# cooling rack: grill on 4 legs
els = [box([1, 3, 1], [15, 4, 15], "#rack", "#rack", "#rack")]
for x, z in ((1, 1), (14, 1), (1, 14), (14, 14)):
    els.append(box([x, 0, z], [x + 1, 3, z + 1], "#rack", None))
save({"parent": "minecraft:block/block", "textures": {"particle": f"{NS}:block/cooling_rack", "rack": f"{NS}:block/cooling_rack"},
      "elements": els, "display": {"gui": {"rotation": [30, 225, 0], "scale": [0.8, 0.8, 0.8], "translation": [0, 3, 0]}}},
     f"{A}/models/block/cooling_rack.json")
save({"variants": {"": {"model": f"{NS}:block/cooling_rack"}}}, f"{A}/blockstates/cooling_rack.json")
save({"model": {"type": "minecraft:model", "model": f"{NS}:block/cooling_rack"}}, f"{A}/items/cooling_rack.json")

# loot tables + pickaxe tag
for b in ("stove", "cooking_pot", "frying_pan", "cooling_rack"):
    save({"type": "minecraft:block", "pools": [{"bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
          "entries": [{"type": "minecraft:item", "name": f"{NS}:{b}"}], "rolls": 1.0}], "random_sequence": f"{NS}:blocks/{b}"},
         f"{D}/loot_table/blocks/{b}.json")
tp = f"{R}/data/minecraft/tags/block/mineable/pickaxe.json"; t = json.load(open(tp))
for b in ("stove", "cooking_pot", "frying_pan", "cooling_rack"):
    if f"{NS}:{b}" not in t["values"]: t["values"].append(f"{NS}:{b}")
save(t, tp)

# recipes
def shaped(name, pattern, key):
    save({"type": "minecraft:crafting_shaped", "category": "misc", "key": key, "pattern": pattern, "result": {"id": f"{NS}:{name}"}}, f"{D}/recipe/{name}.json")
def shapeless(name, ings, count=1):
    save({"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ings, "result": {"count": count, "id": f"{NS}:{name}"}}, f"{D}/recipe/{name}.json")
shaped("stove", ["III", "IFI", "CCC"], {"I": "minecraft:iron_ingot", "F": "minecraft:furnace", "C": "minecraft:cobblestone"})
shaped("cooking_pot", ["S S", "I I", "III"], {"S": "minecraft:stick", "I": "minecraft:iron_ingot"})
shapeless("frying_pan", ["minecraft:iron_ingot", "minecraft:iron_ingot", "minecraft:stick"])
shaped("cooling_rack", ["BBB", "S S"], {"B": "minecraft:iron_bars", "S": "minecraft:stick"})
shapeless("sourdough_starter", [f"{NS}:mixing_bowl", f"{NS}:flour", f"{NS}:flour", "minecraft:water_bucket", "minecraft:apple"])
shapeless("sourdough_dough", [f"{NS}:sourdough_starter", f"{NS}:flour", f"{NS}:flour", f"{NS}:salt", "minecraft:water_bucket"])

lang.update({
 "block.my_girlfriends_mod.stove": "Stove",
 "block.my_girlfriends_mod.cooking_pot": "Cooking Pot",
 "block.my_girlfriends_mod.frying_pan": "Frying Pan",
 "block.my_girlfriends_mod.cooling_rack": "Cooling Rack",
 "container.my_girlfriends_mod.cooling_rack": "Cooling Rack",
 "message.my_girlfriends_mod.stove.no_fuel": "Stove is cold. Right-click with fuel (coal, wood, a lava bucket...) to light it",
 "message.my_girlfriends_mod.stove.fuel": "🔥 Stove: %s seconds of fuel left",
 "message.my_girlfriends_mod.pot.filled": "Water in! Now add ingredients",
 "message.my_girlfriends_mod.pot.added": "Added %s",
 "message.my_girlfriends_mod.pot.empty": "Fill the pot with a Water Bucket first",
 "message.my_girlfriends_mod.pot.needs_more": "Not a recipe yet. Add more ingredients (sneak + empty hand takes them back)",
 "message.my_girlfriends_mod.pot.no_heat": "Needs heat: put the pot on a lit stove or campfire",
 "message.my_girlfriends_mod.pot.cooking": "Cooking... %s%%",
 "message.my_girlfriends_mod.pot.ready": "%s servings of %s. Right-click with a bowl to serve",
 "message.my_girlfriends_mod.pan.no_heat": "Needs heat: put the pan on a lit stove or campfire",
 "message.my_girlfriends_mod.too_hot": "Too hot to eat! Let it cool down (faster on a Cooling Rack)",
 "message.my_girlfriends_mod.starter.need_flour": "Your starter is hungry: you need Flour to feed it",
 "message.my_girlfriends_mod.starter.fed": "Fed your sourdough starter. It's bubbly and happy!",
 "message.my_girlfriends_mod.starter.woke_up": "Your starter woke up!",
 "tooltip.my_girlfriends_mod.hot": "Hot! Let it cool",
 "tooltip.my_girlfriends_mod.proof.rising": "Rising: %s%%",
 "tooltip.my_girlfriends_mod.proof.proofed": "Proofed: ready to bake",
 "tooltip.my_girlfriends_mod.proof.overproofed": "Overproofed: will bake flat",
 "tooltip.my_girlfriends_mod.rise.dense": "Dense (wasn't proofed)",
 "tooltip.my_girlfriends_mod.rise.risen": "Well risen",
 "tooltip.my_girlfriends_mod.rise.flat": "Flat (overproofed)",
 "tooltip.my_girlfriends_mod.starter": "Right-click to feed it Flour. Feed it every 3 days or it goes dormant",
})
json.dump(lang, open(f"{A}/lang/en_us.json", "w"), indent=2, ensure_ascii=False)
open(f"{A}/lang/en_us.json", "a").write("\n")
print("done")
