"""
draws the grenade item texture (16 x 16): a round black iron ball with a fuse sticking out the top

    python tools/textures/make_grenade_icon.py

its what the grenade looks like flying out of the grenade launcher. writes
src/main/resources/assets/my_girlfriends_mod/textures/item/grenade.png
(no extra python packages needed, it writes the png by hand)
"""
import os
import struct
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT = os.path.join(ROOT, "src/main/resources/assets/my_girlfriends_mod/textures/item/grenade.png")

CLEAR = (0, 0, 0, 0)
px = [[CLEAR] * 16 for _ in range(16)]
# the ball: shaded so the light comes from the top left
cx, cy, r = 7.5, 9.5, 5.6
for y in range(16):
    for x in range(16):
        d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
        if d > r:
            continue
        light = 1.0 - (((x - 5.0) ** 2 + (y - 7.0) ** 2) ** 0.5) / 9.0
        v = int(28 + 70 * max(0.0, light) ** 1.6)
        if d > r - 1.0:
            v = 18      # dark rim
        px[y][x] = (v, v, v + 4, 255)
px[7][5] = px[7][6] = px[8][5] = (150, 150, 158, 255)   # the shine
# the fuse hole collar and the fuse
for x in (7, 8):
    px[4][x] = (70, 70, 76, 255)
    px[3][x] = (96, 78, 52, 255)
px[2][8] = (120, 98, 64, 255)
px[1][9] = (120, 98, 64, 255)
px[0][10] = (255, 190, 60, 255)    # the lit end
px[1][10] = (255, 120, 30, 255)


def chunk(kind, data):
    body = kind + data
    return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)


raw = b"".join(b"\x00" + bytes(c for p in row for c in p) for row in px)
with open(OUT, "wb") as fh:
    fh.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
print("WROTE", OUT)

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
