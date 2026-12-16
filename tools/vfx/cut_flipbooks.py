"""
cuts the smoke and fire flipbooks into the little frames minecraft particles use

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b --factory-startup -P tools/vfx/cut_flipbooks.py
    ... -P tools/vfx/cut_flipbooks.py -- --source=E:/somewhere/else

the flipbooks are the free unity labs ones (CC0, public domain)
https://unity.com/blog/engine-platform/free-vfx-image-sequences-flipbooks
download the "flipbooks" zips and unzip each into its own folder inside the source folder
(D:/MGM_PurchasedModels/vfx_unity_cc0 or --source=...). the big source sheets are NOT in the repo

for each effect in EFFECTS it writes
    src/main/resources/assets/my_girlfriends_mod/textures/particle/<name>_<n>.png   one png per frame
    src/main/resources/assets/my_girlfriends_mod/particles/<name>.json              the list of frames
the particle plays its frames in order over its life (client/GunParticle.java)
"""
import bpy
import json
import os
import sys
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
ARGS = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
SOURCE = next((a.split("=", 1)[1] for a in ARGS if a.startswith("--source=")), "D:/MGM_PurchasedModels/vfx_unity_cc0")
ASSETS = os.path.join(ROOT, "src/main/resources/assets/my_girlfriends_mod")

# name: (sheet, columns, rows, which frames, frame size in px, lift, thick, between)
# lift pulls the dark parts up toward white (0 = leave it, 1 = all white), black powder smoke is pale not sooty
# thick makes the smoke less see through (1 = how the flipbook is, bigger = more solid, the soft edge stays soft)
# between adds that many blended frames between every 2 frames of the flipbook so it plays smooth.
#   the game cant fade from one frame to the next itself: minecraft doesnt draw any pixel of a
#   particle thats under 10% solid, so a frame fading in pops on in chunks and the smoke flickers.
#   so the in between frames get made here as real pictures
EFFECTS = {
    # the big cloud that bursts out the muzzle and fades
    "gun_smoke": ("Explosion01-light-nofire/Explosion01-light-nofire_5x5.tga", 5, 5, range(0, 25), 192, 0.5, 1.8, 1),
    # the fireball at the muzzle, only the first bright frames
    "gun_flash": ("Explosion00/Explosion00_5x5.tga", 5, 5, range(0, 5), 128, 0.0, 1.0, 0),
    # thin smoke that hangs around after
    "gun_wisp": ("WispySmoke01/WispySmoke01_8x8.tga", 8, 8, range(0, 64), 128, 0.6, 1.6, 1),
}


def cut(name, sheet, cols, rows, frames, size, lift, thick, between):
    img = bpy.data.images.load(os.path.join(SOURCE, sheet))
    img.colorspace_settings.name = "Non-Color"      # leave the colors exactly how they are in the file
    img.scale(cols * size, rows * size)
    px = np.empty(cols * rows * size * size * 4, dtype=np.float32)
    img.pixels.foreach_get(px)
    px = px.reshape(rows * size, cols * size, 4)[::-1]     # blender has row 0 at the bottom, frame 0 is top left
    out_dir = os.path.join(ASSETS, "textures/particle")
    os.makedirs(out_dir, exist_ok=True)
    names = []
    cells = []
    for f in frames:
        r, c = divmod(f, cols)
        cell = px[r * size:(r + 1) * size, c * size:(c + 1) * size].copy()
        cell[..., :3] = lift + (1 - lift) * cell[..., :3]
        cell[..., 3] = 1 - (1 - np.clip(cell[..., 3], 0, 1)) ** thick
        if cells:
            before = cells[-1]
            for step in range(1, between + 1):
                mix = step / (between + 1)
                # blend the colors by how solid they are so a see through pixel doesnt drag the color to black
                alpha = before[..., 3] * (1 - mix) + cell[..., 3] * mix
                color = before[..., :3] * (before[..., 3:4] * (1 - mix)) + cell[..., :3] * (cell[..., 3:4] * mix)
                tween = np.empty_like(cell)
                tween[..., :3] = np.where(alpha[..., None] > 1e-5, color / np.maximum(alpha[..., None], 1e-5), cell[..., :3])
                tween[..., 3] = alpha
                cells.append(tween)
        cells.append(cell)
    for n, cell in enumerate(cells):
        out = bpy.data.images.new("frame", size, size, alpha=True)
        out.colorspace_settings.name = "Non-Color"
        out.alpha_mode = "STRAIGHT"
        out.pixels.foreach_set(cell[::-1].ravel())
        out.filepath_raw, out.file_format = os.path.join(out_dir, "%s_%d.png" % (name, n)), "PNG"
        out.save()
        bpy.data.images.remove(out)
        names.append("my_girlfriends_mod:%s_%d" % (name, n))
    os.makedirs(os.path.join(ASSETS, "particles"), exist_ok=True)
    with open(os.path.join(ASSETS, "particles", name + ".json"), "w", newline="\n") as fh:
        json.dump({"textures": names}, fh, indent="\t")
    # the puff that sticks to the muzzle uses the same pictures as the normal smoke
    if name == "gun_smoke":
        with open(os.path.join(ASSETS, "particles", "gun_muzzle_smoke.json"), "w", newline="\n") as fh:
            json.dump({"textures": names}, fh, indent="\t")
    print("CUT %s: %d frames of %d px" % (name, len(names), size))


for effect, spec in EFFECTS.items():
    cut(effect, *spec)

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
