"""
turns the gun sound .wav files into the .ogg files minecraft plays and writes sounds.json

    "C:/Program Files/Blender Foundation/Blender 5.3/blender.exe" -b --factory-startup -P tools/sfx/convert_sounds.py
    ... -P tools/sfx/convert_sounds.py -- --source=E:/somewhere/else

the sounds are from the ActionVFX packs i bought (Gunshots, Gun Foley, Bullet Hits SFX). the
originals are NOT in the repo, it reads them from where i unzipped them
(D:/MGM_PurchasedModels/actionvfx or --source=...)

minecraft only plays .ogg and a sound has to be mono or it wont get quieter with distance, so every
sound gets mixed down to mono 44100 hz. long tails get cut at MAX_SECONDS with a fade

for each sound in SOUNDS it writes
    src/main/resources/assets/my_girlfriends_mod/sounds/gun/<name>_<n>.ogg     (one per variation)
and one sounds.json with all of them. the game picks a variation at random each time
"""
import aud
import glob
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
ARGS = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
SOURCE = next((a.split("=", 1)[1] for a in ARGS if a.startswith("--source=")), "D:/MGM_PurchasedModels/actionvfx")
ASSETS = os.path.join(ROOT, "src/main/resources/assets/my_girlfriends_mod")
MAX_SECONDS = 2.6

# the sounds name in the game: (which files, the subtitle)
SOUNDS = {
    "gun.shotgun_fire": ("Gunshots_0320B/*/Single Shot/Shotguns/20 Gauge Shotgun_close *.wav", "Shotgun fires"),
    "gun.rifle_fire": ("Gunshots_0320B/*/Single Shot/Rifles/Egyptian Hakim_close *.wav", "Gun fires"),
    "gun.pistol_fire": ("Gunshots_0320B/*/Single Shot/Pistols/38 Special Revolver_close *.wav", "Pistol fires"),
    "gun.dry_fire": ("Gun_Foley_0321/*/Racking & Loading/Shotgun_dry fire *.wav", "Gun clicks"),
    "gun.shell_load": ("Gun_Foley_0321/*/Racking & Loading/Shotgun_load *.wav", "Shell loaded"),
    "gun.lever": ("Gun_Foley_0321/*/Racking & Loading/Bolt Action_*.wav", "Gun cycles"),
    "gun.hit_wall": ("Bullet_Hits_SFX_0322/*/Bullet Hits/Wall Hits/Wall-Hit *.wav", "Bullet hits"),
    "gun.hit_metal": ("Bullet_Hits_SFX_0322/*/Bullet Hits/Metal/MetalHit *.wav", "Bullet hits metal"),
}

out_dir = os.path.join(ASSETS, "sounds/gun")
os.makedirs(out_dir, exist_ok=True)
index = {}
for name, (pattern, subtitle) in SOUNDS.items():
    files = sorted(glob.glob(os.path.join(SOURCE, pattern)))
    short = name.split(".", 1)[1]
    entries = []
    for n, path in enumerate(files):
        sound = aud.Sound(path)
        rate, _channels = sound.specs
        seconds = sound.length / rate
        sound = sound.rechannel(1).resample(44100, aud.RESAMPLE_QUALITY_HIGH if hasattr(aud, "RESAMPLE_QUALITY_HIGH") else 2)
        if seconds > MAX_SECONDS:
            sound = sound.limit(0, MAX_SECONDS).fadeout(MAX_SECONDS - 0.4, 0.4)
        sound.write(os.path.join(out_dir, "%s_%d.ogg" % (short, n)), 44100, 1, aud.FORMAT_S16, aud.CONTAINER_OGG, aud.CODEC_VORBIS, 112000)
        entries.append("my_girlfriends_mod:gun/%s_%d" % (short, n))
    index[name] = {"subtitle": "subtitles.my_girlfriends_mod." + name, "sounds": entries}
    print("SOUND %s: %d variations (%s)" % (name, len(entries), subtitle))

with open(os.path.join(ASSETS, "sounds.json"), "w", newline="\n") as fh:
    json.dump(index, fh, indent="\t")
    fh.write("\n")

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
