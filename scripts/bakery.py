# Generates the bakery items: textures, models, names, recipes and item/BakeryItems.java.
# Run from anywhere: python scripts/bakery.py   (needs Pillow: pip install pillow)
import json, os, sys
sys.path.insert(0, os.path.dirname(__file__))
from bakery_shapes import T
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))  # the repo folder
NS = "my_girlfriends_mod"
A = f"{ROOT}/src/main/resources/assets/{NS}"
D = f"{ROOT}/src/main/resources/data/{NS}/recipe"
O = (40, 28, 20, 255)
BOWL = {'w': (150, 105, 65, 255), 'g': (120, 82, 50, 255)}

def rgb(*c): return tuple(c) + (255,)
# palettes
CRUST = dict(a=rgb(205,140,70), b=rgb(150,95,45), c=rgb(235,185,110), d=rgb(232,200,140), e=rgb(120,75,40))
GOLDEN = dict(a=rgb(225,165,75), b=rgb(170,110,45), c=rgb(245,205,120), d=rgb(250,225,160), e=rgb(255,240,200))
RAW = dict(a=rgb(240,225,190), b=rgb(210,190,150), c=rgb(252,244,224), d=rgb(225,208,172), e=rgb(230,215,180))
def raw_of(p, keep=()):
    r = dict(RAW)
    for k in keep: r[k] = p[k]
    return r
def mix(p, **kw):
    q = dict(p); q.update({k: rgb(*v) for k, v in kw.items()}); return q
LINER = dict(d=rgb(250,225,170), D=rgb(225,195,135))

# ---------- catalog ----------
# kind: ingredient | raw | baked | drink | spoiled
ITEMS = []      # dicts: id, name, shape, pal, java, props (java expr), group
BAKES = []      # (raw_java, result_java, temp, minutes, perfect_scale)
FRESH = []      # (java, room, icebox, cupboard, spoils_java)
RECIPES = []    # (id, ingredients, count)

def item(id_, name, shape, pal, props="new Item.Properties()", group="ingredients"):
    ITEMS.append(dict(id=id_, name=name, shape=shape, pal=pal, java=id_.upper(), props=props, group=group))
    return id_.upper()

def food(n, s, effect=None, drink=False, stack=None):
    fp = f"food({n}, {s}f)"
    if drink:
        cons = f"drink({effect})" if effect else "drink(null)"
        return f"new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(drinkFood({n}, {s}f), {cons})"
    if effect:
        return f"new Item.Properties().food({fp}, eat({effect}))"
    return f"new Item.Properties().food({fp})"

def M(x): return x if ":" in x else f"{NS}:{x}"
BOWLT, PIN = f"{NS}:mixing_bowl", f"{NS}:rolling_pin"
SPOILED_BATTER, MOLDY, CURDLED, SPOILED_JUICE = "ModItems.SPOILED_BATTER", "ModItems.MOLDY_FOOD", "CURDLED_CREAM", "SPOILED_JUICE"

# Spoiled things (created because there's no vanilla rotten version)
item("curdled_cream", "Curdled Cream", "bowl", {**BOWL, 'a': rgb(220,225,180), 'e': rgb(160,175,110)},
     "new Item.Properties().food(ModItems.SPOILED_FOOD, ModItems.SPOILED_FOOD_EFFECT)", "spoiled")
item("spoiled_juice", "Spoiled Juice", "bottle", dict(a=rgb(120,130,70), b=rgb(85,95,50), c=rgb(160,170,100), d=rgb(140,100,60)),
     "new Item.Properties().stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE).food(ModItems.SPOILED_FOOD, spoiledDrink())", "spoiled")

# Ingredients
item("salt", "Salt", "pile", dict(a=rgb(235,235,240), b=rgb(190,190,200), c=rgb(255,255,255)))
RECIPES.append(("salt", [BOWLT, "minecraft:water_bucket"], 2))
item("chocolate", "Chocolate Bar", "bar", dict(a=rgb(110,65,40), b=rgb(75,42,25), c=rgb(150,95,60), d=rgb(200,40,60)))
RECIPES.append(("chocolate", [BOWLT, "minecraft:cocoa_beans", "minecraft:cocoa_beans", "minecraft:sugar", "minecraft:milk_bucket"], 3))
item("cream", "Cream", "bowl", {**BOWL, 'a': rgb(252,250,240), 'e': rgb(235,230,215)})
FRESH.append(("CREAM", 2, 8, 2, CURDLED))
item("cream_cheese", "Cream Cheese", "cheese", dict(a=rgb(250,245,225), b=rgb(220,212,185), c=rgb(255,252,240), d=rgb(235,228,205)))
RECIPES.append(("cream_cheese", [BOWLT, "cream", "cream", "salt"], 2))
FRESH.append(("CREAM_CHEESE", 4, 16, 4, CURDLED))
item("frosting", "Frosting", "bowl", {**BOWL, 'a': rgb(255,225,235), 'e': rgb(250,190,215)})
RECIPES.append(("frosting", [BOWLT, "minecraft:sugar", "minecraft:sugar", "butter", "cream"], 4))
FRESH.append(("FROSTING", 3, 12, 3, CURDLED))
item("sweet_berry_jam", "Sweet Berry Jam", "jar", dict(a=rgb(175,30,50), b=rgb(120,15,35), c=rgb(215,70,85), d=rgb(230,230,235), e=rgb(200,45,65)),
     "new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)")
RECIPES.append(("sweet_berry_jam", ["minecraft:sweet_berries", "minecraft:sweet_berries", "minecraft:sweet_berries", "minecraft:sugar", "minecraft:glass_bottle"], 1))
item("pastry_dough", "Pastry Dough", "dough_ball", mix(RAW, a=(245,232,200)))
RECIPES.append(("pastry_dough", [BOWLT, "flour", "flour", "butter", "minecraft:water_bucket"], 3))
item("rolled_pastry", "Rolled Pastry", "cheese", mix(RAW, a=(245,232,200), d=(232,215,180)))
FRESH.append(("ROLLED_PASTRY", 2, 8, 2, SPOILED_BATTER))
FRESH.append(("PASTRY_DOUGH", 2, 8, 2, SPOILED_BATTER))
item("cookie_dough", "Cookie Dough", "dough_ball", mix(RAW, a=(225,190,140), b=(195,160,110), c=(240,215,170)))
RECIPES.append(("cookie_dough", [BOWLT, "flour", "flour", "butter", "minecraft:sugar", "#c:eggs"], 4))
FRESH.append(("COOKIE_DOUGH", 2, 8, 2, SPOILED_BATTER))
item("sweet_dough", "Sweet Dough", "dough_ball", mix(RAW, a=(250,225,160), b=(220,190,120), c=(255,240,195)))
RECIPES.append(("sweet_dough", [BOWLT, "dough", "#c:eggs", "butter", "minecraft:sugar"], 2))
FRESH.append(("SWEET_DOUGH", 2, 8, 2, SPOILED_BATTER))

# Baked goods: (group, raw_id, raw_name, raw_shape, raw_pal, raw_recipe, raw_count,
#               id, name, shape, pal, temp, minutes, nutrition, sat, effect, shelf(room,ice,cup) or None, perfect_scale)
def bake(group, raw_id, raw_name, raw_shape, raw_pal, recipe, count, id_, name, shape, pal, temp, minutes,
         n, s, effect=None, shelf=(3, 5, 4), scale=1.0):
    r = item(raw_id, raw_name, raw_shape, raw_pal, group="raw")
    if recipe: RECIPES.append((raw_id, recipe, count))
    FRESH.append((r, 2, 8, 2, SPOILED_BATTER))
    b = item(id_, name, shape, pal, food(n, s, effect), group)
    BAKES.append((r, b, temp, minutes, scale))
    if shelf: FRESH.append((b, shelf[0], shelf[1], shelf[2], MOLDY))

def batter(a): return {**BOWL, 'a': rgb(*a), 'e': rgb(*[max(0, x - 30) for x in a])}

# Breads
bake("breads", "baguette_dough", "Baguette Dough", "loaf_long", RAW, None, 1,
     "baguette", "Baguette", "loaf_long", CRUST, "HIGH", 25, 6, 0.6, shelf=(2, 1, 3))
bake("breads", "brioche_dough", "Brioche Dough", "round_loaf", raw_of(GOLDEN), ["sweet_dough", "#c:eggs"], 1,
     "brioche", "Brioche", "round_loaf", GOLDEN, "MEDIUM", 30, 6, 0.8, shelf=(3, 5, 4))
bake("breads", "unbaked_croissant", "Unbaked Croissant", "croissant", RAW, None, 2,
     "croissant", "Butter Croissant", "croissant", GOLDEN, "HIGH", 18, 4, 0.8, shelf=(2, 4, 3))
bake("breads", "unbaked_sticky_buns", "Unbaked Sticky Buns", "buns", raw_of(GOLDEN), ["sweet_dough", "minecraft:honey_bottle"], 2,
     "honey_sticky_bun", "Honey Sticky Bun", "buns", mix(GOLDEN, d=(240,170,40)), "MEDIUM", 25, 5, 0.7, shelf=(3, 5, 4))
bake("breads", "pretzel_dough", "Pretzel Dough", "pretzel", RAW, None, 2,
     "soft_pretzel", "Soft Pretzel", "pretzel", mix(CRUST, a=(160,95,45), b=(110,65,30), c=(190,125,65), d=(245,245,245)), "HIGH", 12, 4, 0.5, shelf=(2, 3, 3))
bake("breads", "dinner_roll_dough", "Dinner Roll Dough", "buns", RAW, ["dough", "butter"], 3,
     "dinner_roll", "Dinner Roll", "buns", GOLDEN, "MEDIUM", 15, 3, 0.5, shelf=(3, 5, 4))
bake("breads", "pumpkin_bread_batter", "Pumpkin Bread Batter", "bowl", batter((230,140,50)), [BOWLT, "cupcake_batter", "minecraft:pumpkin"], 1,
     "pumpkin_bread", "Pumpkin Bread", "round_loaf", mix(CRUST, a=(200,110,45), d=(220,140,60)), "MEDIUM", 60, 7, 0.7, shelf=(4, 7, 5))
bake("breads", "hardtack_dough", "Hardtack Dough", "block", RAW, [BOWLT, "flour", "flour", "salt", "minecraft:water_bucket"], 4,
     "hardtack", "Hardtack", "block", mix(CRUST, a=(215,185,130), b=(175,145,95), c=(235,210,160), d=(160,120,70)), "LOW", 60, 3, 0.3, shelf=None)

# Cookies
bake("cookies", "cut_sugar_cookies", "Cut Sugar Cookies", "cookie", RAW, None, 4,
     "sugar_cookie", "Sugar Cookie", "cookie", mix(GOLDEN, d=(255,200,225), e=(180,220,255)), "MEDIUM", 10, 2, 0.4, shelf=(7, 10, 10))
bake("cookies", "chocolate_chip_cookie_dough", "Chocolate Chip Cookie Dough", "cookie", raw_of(GOLDEN) | dict(d=rgb(80,45,25), e=rgb(80,45,25)),
     ["cookie_dough", "chocolate"], 4,
     "chocolate_chip_cookie", "Chocolate Chip Cookie", "cookie", mix(GOLDEN, d=(80,45,25), e=(95,55,30)), "MEDIUM", 11, 2, 0.5, shelf=(5, 8, 8))
bake("cookies", "shortbread_dough", "Shortbread Dough", "block", RAW, [BOWLT, "flour", "flour", "butter", "butter", "minecraft:sugar"], 4,
     "shortbread", "Shortbread", "block", mix(GOLDEN, a=(240,200,120), d=(220,175,95)), "LOW", 20, 2, 0.4, shelf=(14, 20, 20))
bake("cookies", "thumbprint_cookie_dough", "Jam Thumbprint Dough", "cookie", raw_of(GOLDEN) | dict(d=rgb(175,30,50), e=rgb(175,30,50)),
     ["cookie_dough", "sweet_berry_jam"], 4,
     "jam_thumbprint_cookie", "Jam Thumbprint Cookie", "cookie", mix(GOLDEN, d=(175,30,50), e=(200,45,65)), "MEDIUM", 12, 2, 0.5, shelf=(5, 8, 8))
bake("cookies", "honey_cookie_dough", "Honey Cookie Dough", "cookie", raw_of(GOLDEN), ["cookie_dough", "minecraft:honey_bottle"], 4,
     "honey_cookie", "Honey Cookie", "cookie", mix(GOLDEN, d=(240,170,40), e=(250,190,60)), "MEDIUM", 10, 2, 0.5, shelf=(7, 10, 10))
bake("cookies", "macaron_batter", "Macaron Batter", "bowl", batter((250,190,215)),
     [BOWLT, "minecraft:sugar", "minecraft:sugar", "#c:eggs", "flour", "minecraft:pink_dye"], 4,
     "macaron", "Pink Macaron", "macaron", dict(a=rgb(250,180,205), b=rgb(220,140,170), c=rgb(255,220,235), d=rgb(255,250,245), e=rgb(240,200,220)),
     "LOW", 15, 2, 0.6, shelf=(3, 7, 5), scale=0.5)

# Desserts
bake("desserts", "chocolate_cupcake_batter", "Chocolate Cupcake Batter", "bowl", batter((120,70,40)), ["cupcake_batter", "chocolate"], 1,
     "chocolate_cupcake", "Chocolate Cupcake", "cupcake", {**LINER, 'a': rgb(110,65,40), 'b': rgb(80,45,25), 'c': rgb(150,95,60), 'e': rgb(210,40,60)},
     "MEDIUM", 20, 5, 0.7, shelf=(3, 6, 6))
bake("desserts", "sweet_berry_muffin_batter", "Sweet Berry Muffin Batter", "bowl", batter((240,215,170)), ["cupcake_batter", "minecraft:sweet_berries", "minecraft:sweet_berries"], 1,
     "sweet_berry_muffin", "Sweet Berry Muffin", "muffin", {**LINER, 'd': rgb(200,120,150), 'D': rgb(170,90,120), 'a': rgb(220,160,85), 'b': rgb(170,110,50), 'c': rgb(240,195,120), 'e': rgb(170,20,45)},
     "MEDIUM", 22, 5, 0.7, shelf=(3, 5, 5))
bake("desserts", "brownie_batter", "Brownie Batter", "bowl", batter((95,55,30)), [BOWLT, "chocolate", "chocolate", "butter", "#c:eggs", "flour", "minecraft:sugar"], 4,
     "fudge_brownie", "Fudge Brownie", "block", dict(a=rgb(95,55,30), b=rgb(60,32,18), c=rgb(130,80,50), d=rgb(70,40,22)), "MEDIUM", 25, 4, 0.7, shelf=(4, 7, 6))
bake("desserts", "carrot_cake_batter", "Carrot Cake Batter", "bowl", batter((225,150,80)), [BOWLT, "cupcake_batter", "minecraft:carrot", "minecraft:carrot", "cream_cheese"], 1,
     "carrot_cake", "Carrot Cake", "cake_slice", dict(a=rgb(200,130,70), b=rgb(150,95,50), c=rgb(250,245,230), d=rgb(250,245,230), e=rgb(245,240,225)),
     "MEDIUM", 35, 8, 0.8, shelf=(2, 6, 4))
bake("desserts", "unbaked_cheesecake", "Unbaked Cheesecake", "cake_slice", dict(a=rgb(250,245,225), b=rgb(200,160,100), c=rgb(255,252,240), d=rgb(255,252,240), e=rgb(225,190,130)),
     ["cream_cheese", "cream_cheese", "#c:eggs", "minecraft:sugar", "shortbread"], 1,
     "cheesecake", "Cheesecake", "cake_slice", dict(a=rgb(250,235,195), b=rgb(190,140,80), c=rgb(230,195,130), d=rgb(225,185,120), e=rgb(205,160,95)),
     "LOW", 60, 8, 0.9, shelf=(1, 5, 2))
bake("desserts", "choux_pastry", "Choux Pastry", "bowl", batter((245,225,170)), [BOWLT, "butter", "flour", "#c:eggs", "minecraft:water_bucket"], 4,
     "cream_puff", "Cream Puff", "puff", mix(GOLDEN, d=(255,252,245), e=(250,245,235)), "HIGH", 30, 3, 0.6, shelf=(1, 3, 2))
bake("desserts", "scone_dough", "Scone Dough", "scone", RAW, [BOWLT, "flour", "flour", "butter", "minecraft:milk_bucket"], 4,
     "scone", "Scone", "scone", GOLDEN, "HIGH", 15, 3, 0.5, shelf=(2, 3, 3))
bake("desserts", "unbaked_glow_berry_tart", "Unbaked Glow Berry Tart", "tart", raw_of(GOLDEN) | dict(d=rgb(250,250,240), e=rgb(255,170,50)),
     ["rolled_pastry", "minecraft:glow_berries", "minecraft:glow_berries", "cream"], 1,
     "glow_berry_tart", "Glow Berry Tart", "tart", mix(GOLDEN, d=(250,248,235), e=(255,180,40)), "MEDIUM", 25, 5, 0.8,
     effect="MobEffects.NIGHT_VISION, 60 * 20", shelf=(1, 4, 2))

# Pies
PIE_RAW = raw_of(GOLDEN)
bake("pies", "unbaked_apple_pie", "Unbaked Apple Pie", "pie", PIE_RAW | dict(e=rgb(200,50,40)),
     ["rolled_pastry", "rolled_pastry", "minecraft:apple", "minecraft:apple", "minecraft:sugar"], 1,
     "apple_pie", "Apple Pie", "pie", mix(GOLDEN, d=(150,70,30), e=(200,170,120)), "HIGH", 50, 8, 0.7, shelf=(2, 5, 3))
bake("pies", "unbaked_sweet_berry_pie", "Unbaked Sweet Berry Pie", "pie", PIE_RAW | dict(d=rgb(175,30,50)),
     ["rolled_pastry", "rolled_pastry", "minecraft:sweet_berries", "minecraft:sweet_berries", "minecraft:sweet_berries", "minecraft:sugar"], 1,
     "sweet_berry_pie", "Sweet Berry Pie", "pie", mix(GOLDEN, d=(160,25,45), e=(200,170,120)), "MEDIUM", 45, 8, 0.7, shelf=(2, 5, 3))
bake("pies", "unbaked_honey_custard_pie", "Unbaked Honey Custard Pie", "pie", PIE_RAW | dict(d=rgb(250,220,120)),
     ["rolled_pastry", "minecraft:honey_bottle", "#c:eggs", "minecraft:milk_bucket"], 1,
     "honey_custard_pie", "Honey Custard Pie", "pie", mix(GOLDEN, d=(240,175,50), e=(200,170,120)), "MEDIUM", 40, 8, 0.8, shelf=(2, 5, 3))
bake("pies", "unbaked_chocolate_cream_pie", "Unbaked Chocolate Cream Pie", "pie", PIE_RAW | dict(d=rgb(110,65,40)),
     ["rolled_pastry", "chocolate", "chocolate", "cream"], 1,
     "chocolate_cream_pie", "Chocolate Cream Pie", "pie", mix(GOLDEN, d=(90,50,28), e=(200,170,120)), "MEDIUM", 35, 8, 0.8, shelf=(1, 5, 2))

# Extra: crafted treats from baked goods
item("scone_with_jam_and_cream", "Scone with Jam & Cream", "scone", mix(GOLDEN, d=(175,30,50), c=(252,250,240)), food(6, 0.9), "desserts")
RECIPES.append(("scone_with_jam_and_cream", ["scone", "sweet_berry_jam", "cream"], 1))
FRESH.append(("SCONE_WITH_JAM_AND_CREAM", 1, 3, 2, MOLDY))
item("frosted_cupcake", "Frosted Cupcake", "cupcake", {**LINER, 'a': rgb(250,190,215), 'b': rgb(225,150,185), 'c': rgb(255,230,240), 'e': rgb(120,200,255)},
     food(6, 0.8), "desserts")
RECIPES.append(("frosted_cupcake", ["vanilla_cupcake", "frosting"], 1))
FRESH.append(("FROSTED_CUPCAKE", 3, 6, 6, MOLDY))

# Drinks (crafted, give the bottle back)
def drink(id_, name, liquid, recipe, n, s, effect=None, shelf=(3, 9, 3)):
    d = rgb(170,120,80)
    pal = dict(a=rgb(*liquid), b=rgb(*[max(0, x - 40) for x in liquid]), c=rgb(*[min(255, x + 40) for x in liquid]), d=d)
    j = item(id_, name, "bottle", pal, food(n, s, effect, drink=True), "drinks")
    RECIPES.append((id_, recipe, 1))
    if shelf: FRESH.append((j, shelf[0], shelf[1], shelf[2], SPOILED_JUICE))
drink("hot_cocoa", "Hot Cocoa", (120,70,45), ["minecraft:glass_bottle", "minecraft:milk_bucket", "chocolate", "minecraft:sugar"], 3, 0.6,
      "MobEffects.REGENERATION, 5 * 20", shelf=(2, 8, 2))
drink("apple_juice", "Apple Juice", (235,190,70), ["minecraft:glass_bottle", "minecraft:apple", "minecraft:apple", "minecraft:sugar"], 3, 0.4)
drink("sweet_berry_juice", "Sweet Berry Juice", (190,30,60), ["minecraft:glass_bottle", "minecraft:sweet_berries", "minecraft:sweet_berries", "minecraft:sweet_berries"], 2, 0.3)
drink("glow_berry_fizz", "Glow Berry Fizz", (255,190,60), ["minecraft:glass_bottle", "minecraft:glow_berries", "minecraft:glow_berries", "minecraft:sugar"], 2, 0.3,
      "MobEffects.NIGHT_VISION, 90 * 20")
drink("melon_juice", "Melon Juice", (230,80,80), ["minecraft:glass_bottle", "minecraft:melon_slice", "minecraft:melon_slice", "minecraft:melon_slice"], 2, 0.4)
drink("carrot_juice", "Carrot Juice", (240,140,40), ["minecraft:glass_bottle", "minecraft:carrot", "minecraft:carrot"], 3, 0.5)
drink("honey_milk", "Honey Milk", (250,235,190), ["minecraft:glass_bottle", "minecraft:milk_bucket", "minecraft:honey_bottle"], 4, 0.5,
      "MobEffects.REGENERATION, 3 * 20", shelf=(2, 8, 2))
drink("pumpkin_spice_latte", "Pumpkin Spice Latte", (200,130,70), ["minecraft:glass_bottle", "minecraft:pumpkin", "minecraft:milk_bucket", "minecraft:sugar", "minecraft:cocoa_beans"], 4, 0.5,
      "MobEffects.SPEED, 60 * 20", shelf=(2, 8, 2))

# ---------- write files ----------
def img(it):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    pal = {'O': O, **BOWL, **it['pal']}
    for y, row in enumerate(T[it['shape']]):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), pal.get(ch, pal.get('a')))
    im.save(f"{A}/textures/item/{it['id']}.png")

lang = json.load(open(f"{A}/lang/en_us.json"))
for it in ITEMS:
    img(it)
    json.dump({"model": {"type": "minecraft:model", "model": f"{NS}:item/{it['id']}"}}, open(f"{A}/items/{it['id']}.json", "w"), indent=2)
    json.dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{it['id']}"}}, open(f"{A}/models/item/{it['id']}.json", "w"), indent=2)
    lang[f"item.{NS}.{it['id']}"] = it['name']
json.dump(lang, open(f"{A}/lang/en_us.json", "w"), indent=2, ensure_ascii=False)
open(f"{A}/lang/en_us.json", "a").write("\n")

for rid, ings, count in RECIPES:
    assert len(ings) <= 9, rid
    ing = [i if i.startswith("#") else M(i) for i in ings]
    json.dump({"type": "minecraft:crafting_shapeless", "category": "food", "ingredients": ing,
               "result": {"count": count, "id": M(rid)}}, open(f"{D}/{rid}.json", "w"), indent=2)

# Java
groups = ["ingredients", "breads", "cookies", "desserts", "pies", "drinks", "raw", "spoiled"]
J = []
J.append("""package com.justys.mygirlfriendsmod.item;

import com.justys.mygirlfriendsmod.MyGirlfriendsMod;
import com.justys.mygirlfriendsmod.food.BakingRecipes;
import com.justys.mygirlfriendsmod.food.Freshness;
import com.justys.mygirlfriendsmod.food.OvenTemperature;
import com.justys.mygirlfriendsmod.food.Perishable;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/**
 * The bakery: ingredients, raw doughs and batters, baked goods and drinks (0.3.0).
 *
 * GENERATED from the catalog in scripts/bakery.py (items, art, recipes, names).
 * To add a new treat, add a line there and re-run it, or copy an existing entry here by hand
 * and add its texture, models, recipe and name like any other item.
 */
public final class BakeryItems {
	private BakeryItems() {}
""")
cur = None
for it in ITEMS:
    J.append(f"\tpublic static final Item {it['java']} = register(\"{it['id']}\", Item::new, {it['props']});")
J.append("")
for g in groups:
    J.append(f"\t/** Creative tab order: {g}. */")
    names = ", ".join(it['java'] for it in ITEMS if it['group'] == g)
    J.append(f"\tpublic static final List<Item> {g.upper()} = List.of({names});")
J.append("""
	/** Oven recipes: raw item -> baked item, dial setting, real minutes, Perfect window size. */
	public static void registerBakes() {""")
for r, b, temp, mins, scale in BAKES:
    J.append(f"\t\tBakingRecipes.add(new BakingRecipes.Bake({r}, {b}, OvenTemperature.{temp}, BakingRecipes.minutes({mins}), {scale}f));")
J.append("""	}

	/** Shelf life in Minecraft days: room / icebox / cupboard, and what it spoils into. */
	public static void registerFreshness() {""")
for j, a, b, c, s in FRESH:
    J.append(f"\t\tFreshness.register({j}, new Perishable({a}, {b}, {c}, {s}));")
J.append("""	}

	// ---------- Helpers ----------

	private static FoodProperties food(int nutrition, float saturationModifier) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).build();
	}

	/** Drinks can be drunk even when you're not hungry. */
	private static FoodProperties drinkFood(int nutrition, float saturationModifier) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturationModifier).alwaysEdible().build();
	}

	/** Eating gives this effect (always). */
	private static Consumable eat(Holder<MobEffect> effect, int ticks) {
		return Consumables.defaultFood()
				.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, ticks, 0), 1f))
				.build();
	}

	/** Drinking sound and animation, plus an optional effect. */
	private static Consumable drink(Holder<MobEffect> effect, int ticks) {
		return Consumables.defaultDrink()
				.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, ticks, 0), 1f))
				.build();
	}

	private static Consumable drink(Object none) {
		return Consumables.defaultDrink().build();
	}

	/** Spoiled juice: drinking it makes you queasy. */
	private static Consumable spoiledDrink() {
		return Consumables.defaultDrink()
				.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 10 * 20, 0), 0.8f))
				.build();
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties settings) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MyGirlfriendsMod.id(name));
		Item item = factory.apply(settings.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void initialize() {
		MyGirlfriendsMod.LOGGER.info("Registered {} bakery items", INGREDIENTS.size() + BREADS.size() + COOKIES.size()
				+ DESSERTS.size() + PIES.size() + DRINKS.size() + RAW.size() + SPOILED.size());
	}
}
""")
src = "\n".join(J)
src = src.replace("drink(null)", "drink((Object) null)")
open(f"{ROOT}/src/main/java/com/justys/mygirlfriendsmod/item/BakeryItems.java", "w").write(src)
print(len(ITEMS), "items", len(BAKES), "bakes", len(RECIPES), "recipes")
