"""
turns the bullet hole photos into the little pictures the game sticks on blocks where a shot hits

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b --factory-startup -P tools/vfx/make_bullet_holes.py
    ... -P tools/vfx/make_bullet_holes.py -- --source=E:/somewhere/else

the photos are from the ActionVFX "Bullet Hole Textures" pack i bought. the originals are NOT in the
repo, it reads them from where i unzipped them (D:/MGM_PurchasedModels/actionvfx/Bullet_Hole_Textures_0323
or --source=...)

for each kind of block in HOLES it writes
    src/main/resources/assets/my_girlfriends_mod/textures/particle/gun_hole_<kind>_<n>.png
    src/main/resources/assets/my_girlfriends_mod/particles/gun_hole_<kind>.json
the game picks one of the pictures at random for every hole (client/BulletHoleParticle.java)
"""
import bpy
import glob
import json
import os
import sys
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
ARGS = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
SOURCE = next((a.split("=", 1)[1] for a in ARGS if a.startswith("--source=")), "D:/MGM_PurchasedModels/actionvfx/Bullet_Hole_Textures_0323")
ASSETS = os.path.join(ROOT, "src/main/resources/assets/my_girlfriends_mod")
SIZE = 64

# kind of block: (the photos to use, how many of them)
HOLES = {
    "stone": (["Concrete Hits/Pistol Hits/Pistol Concrete Entry *.png", "Asphalt Hits/Pistol Hits/Pistol Asphalt Entry *.png"], 8),
    "wood": (["Wood Hits/Pistol Hits/Pistol Wood Entry *.png"], 8),
    "metal": (["Metal Hits/Pistol Hits/Pistol Steel Entry *.png"], 6),
    "glass": (["Glass Hits/Glass Entry *.png"], 4),
}


def make(kind, patterns, count):
    files = []
    for pattern in patterns:
        found = sorted(f for f in glob.glob(os.path.join(SOURCE, "*", pattern)) if not os.path.basename(f).startswith("._"))
        files += found[:max(1, count // len(patterns))]
    out_dir = os.path.join(ASSETS, "textures/particle")
    os.makedirs(out_dir, exist_ok=True)
    names = []
    for n, path in enumerate(files[:count]):
        img = bpy.data.images.load(path)
        img.colorspace_settings.name = "Non-Color"      # leave the colors exactly how they are in the photo
        w, h = img.size
        # shrink it to fit in a square without squashing it, the rest stays see through
        scale = SIZE / max(w, h)
        nw, nh = max(1, round(w * scale)), max(1, round(h * scale))
        img.scale(nw, nh)
        px = np.empty(nw * nh * 4, dtype=np.float32)
        img.pixels.foreach_get(px)
        square = np.zeros((SIZE, SIZE, 4), dtype=np.float32)
        y0, x0 = (SIZE - nh) // 2, (SIZE - nw) // 2
        square[y0:y0 + nh, x0:x0 + nw] = px.reshape(nh, nw, 4)
        out = bpy.data.images.new("hole", SIZE, SIZE, alpha=True)
        out.colorspace_settings.name = "Non-Color"
        out.alpha_mode = "STRAIGHT"
        out.pixels.foreach_set(square.ravel())
        out.filepath_raw, out.file_format = os.path.join(out_dir, "gun_hole_%s_%d.png" % (kind, n)), "PNG"
        out.save()
        names.append("my_girlfriends_mod:gun_hole_%s_%d" % (kind, n))
    os.makedirs(os.path.join(ASSETS, "particles"), exist_ok=True)
    with open(os.path.join(ASSETS, "particles", "gun_hole_%s.json" % kind), "w", newline="\n") as fh:
        json.dump({"textures": names}, fh, indent="\t")
        fh.write("\n")
    print("HOLES %s: %d pictures" % (kind, len(names)))


for hole_kind, (hole_patterns, hole_count) in HOLES.items():
    make(hole_kind, hole_patterns, hole_count)

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
