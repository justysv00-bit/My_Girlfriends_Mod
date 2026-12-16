"""
draws the bulletproof glass block texture (16 x 16)

    python tools/textures/make_bulletproof_glass.py

it looks like normal glass (see through with a thin frame and a couple of shine streaks) but the
frame is greyer so u can tell them apart. writes
src/main/resources/assets/my_girlfriends_mod/textures/block/bulletproof_glass.png
(no extra python packages needed, it writes the png by hand)
"""
import os
import struct
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT = os.path.join(ROOT, "src/main/resources/assets/my_girlfriends_mod/textures/block/bulletproof_glass.png")

CLEAR = (0, 0, 0, 0)
FRAME = (126, 136, 144, 255)       # the grey edge
FRAME_DARK = (96, 106, 114, 255)   # corners and the shaded sides
FRAME_LIGHT = (160, 170, 178, 255)
SHINE = (214, 226, 232, 255)       # the little glass shine streaks

px = [[CLEAR] * 16 for _ in range(16)]
for i in range(16):
    px[0][i] = FRAME_LIGHT      # top edge catches the light
    px[i][0] = FRAME_LIGHT
    px[15][i] = FRAME_DARK      # bottom and right are in shade
    px[i][15] = FRAME_DARK
for y, x in ((0, 0), (0, 15), (15, 0), (15, 15)):
    px[y][x] = FRAME_DARK
# shine streaks like vanilla glass has, top left and bottom right
for y, x in ((3, 4), (4, 3), (3, 5), (5, 3), (11, 12), (12, 11), (12, 10), (10, 12)):
    px[y][x] = SHINE


def chunk(kind, data):
    body = kind + data
    return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)


raw = b"".join(b"\x00" + bytes(c for p in row for c in p) for row in px)
png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
os.makedirs(os.path.dirname(OUT), exist_ok=True)
with open(OUT, "wb") as fh:
    fh.write(png)
print("WROTE", OUT)

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
