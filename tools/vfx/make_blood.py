"""
draws all the blood textures

    python tools/vfx/make_blood.py

the stains blood leaves where it lands (flat pictures):
  blood_puddle  on the floor, a round pool
  blood_drip    on a wall, it bursts into spines and specks and runs drip down from it
  blood_splash  when it hits at a low angle, it skids into streaks

the blood in the air. these are SHADED like wet balls of liquid (dark rim, lit side, a white glint)
so a flat square reads as a round 3d blob from any side:
  blood_drop / blood_glob   round drops and lumpy bigger ones
  blood_tear_N              a drop stretched N times longer than wide, for when its flying fast
  blood_bridge_N            the string of blood between 2 drops of a rope, necked in the middle
  blood_burst / blood_jet   the pop at the wound, 8 frames bursting out, and the jet shooting off it
  blood_mist                fine spray, lots of tiny hard dots (6 frames thinning out)
  blood_crown               the little splash crown where a big drop lands, from the top and the side

the idea is from a roblox blood system i like (BasedBlood): blood sprays out in drops, and where a
drop lands it leaves a puddle on the ground or a drip on a wall. its pictures live on roblox tho and
arent mine to use, so these are drawn here from scratch with random blobs. every run draws the
exact same ones (the random is seeded)

writes textures/particle/blood_*.png and the particles/blood_*.json that list them. the ORDER in
blood_drop.json / blood_burst.json / blood_mist.json / blood_crown.json matters, client/BloodParticle
picks pictures by their place in the list (no extra python packages needed, it writes the pngs by hand)
"""
import json
import math
import os
import random
import struct
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/my_girlfriends_mod")

DARK, MID, LIGHT = (72, 4, 6), (128, 10, 12), (176, 26, 26)   # rim, body, wet shine


def save(name, size, inside):
    """inside(x, y) gives how deep in the blood a point is: under 0 = outside, 0 = the edge, 1 = deep"""
    rows = []
    for y in range(size):
        row = bytearray([0])
        for x in range(size):
            # 2 x 2 samples per pixel so the edge is smooth
            depth = [inside(x + (i + 0.5) / 2, y + (j + 0.5) / 2) for i in range(2) for j in range(2)]
            cover = sum(1 for d in depth if d > 0) / 4.0
            if cover == 0:
                row += bytes((0, 0, 0, 0))
                continue
            d = max(depth)
            t = min(1.0, d / 0.3)                       # dark at the rim, body color further in
            color = [DARK[k] + (MID[k] - DARK[k]) * t for k in range(3)]
            shine = inside(x + 0.5 + size * 0.06, y + 0.5 + size * 0.06)   # a wet highlight toward the top left
            if d > 0.5 and shine > 0.75:
                color = [color[k] + (LIGHT[k] - color[k]) * 0.6 for k in range(3)]
            row += bytes((int(color[0]), int(color[1]), int(color[2]), int(255 * cover * 0.94)))
        rows.append(bytes(row))

    write_png(name, size, rows)


def write_png(name, size, rows, folder="textures/particle"):
    """rows = one bytes per line of the picture, each starting with a 0 then r g b a for every pixel"""
    def chunk(kind, data):
        body = kind + data
        return struct.pack(">I", len(data)) + body + struct.pack(">I", zlib.crc32(body) & 0xFFFFFFFF)

    path = os.path.join(ASSETS, folder, name + ".png")
    with open(path, "wb") as fh:
        fh.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0))
                 + chunk(b"IDAT", zlib.compress(b"".join(rows), 9)) + chunk(b"IEND", b""))


def write_list(name, pictures):
    with open(os.path.join(ASSETS, "particles", name + ".json"), "w", newline="\n") as fh:
        json.dump({"textures": ["my_girlfriends_mod:" + p for p in pictures]}, fh, indent="\t")
    print("LISTED %s: %d pictures" % (name, len(pictures)))


def blobs(circles):
    """a shape made of circles melted together. circles = [(x, y, radius)]"""
    def inside(x, y):
        best = -1.0
        for cx, cy, r in circles:
            dx, dy = x - cx, y - cy
            if -r < dx < r and -r < dy < r:
                best = max(best, 1.0 - math.hypot(dx, dy) / r)
        return best
    return inside


def line(circles, x, y, angle, length, width, taper=0.35):
    """a streak: circles in a row that get thinner toward the end"""
    steps = max(2, int(length / (width * 0.5)))
    for s in range(steps + 1):
        t = s / steps
        circles.append((x + math.cos(angle) * length * t, y + math.sin(angle) * length * t, width * (1 - (1 - taper) * t)))


def specks(rng, circles, cx, cy, near, far, count, size, lo=0.006, hi=0.022):
    for _ in range(count):
        a, d = rng.uniform(0, math.tau), rng.uniform(near, far) * size
        circles.append((cx + math.cos(a) * d, cy + math.sin(a) * d, rng.uniform(lo, hi) * size))


def puddle(rng, size):
    """what a drop leaves on the floor: a round lumpy pool with little drops round it"""
    c = size / 2
    circles = [(c, c, size * 0.22)]
    for _ in range(11):
        a, d = rng.uniform(0, math.tau), rng.uniform(0.1, 0.24) * size
        circles.append((c + math.cos(a) * d, c + math.sin(a) * d, rng.uniform(0.07, 0.15) * size))
    for _ in range(rng.randint(4, 7)):      # short fingers where it ran out a bit
        a = rng.uniform(0, math.tau)
        line(circles, c + math.cos(a) * size * 0.22, c + math.sin(a) * size * 0.22, a, rng.uniform(0.05, 0.13) * size, 0.03 * size)
    specks(rng, circles, c, c, 0.36, 0.48, rng.randint(8, 14), size)
    return circles


def splatter(rng, size):
    """what a drop leaves on a wall: it bursts. a middle, spines shooting out all round, a spray of
    specks, and runs dripping down from it (down in the picture is down on the wall)"""
    cx, cy = size / 2, size * 0.36
    circles = [(cx, cy, size * 0.13)]
    for _ in range(8):
        a, d = rng.uniform(0, math.tau), rng.uniform(0.05, 0.13) * size
        circles.append((cx + math.cos(a) * d, cy + math.sin(a) * d, rng.uniform(0.05, 0.1) * size))
    for _ in range(rng.randint(16, 24)):    # the spines
        a = rng.uniform(0, math.tau)
        start, length = rng.uniform(0.1, 0.16) * size, rng.uniform(0.08, 0.26) * size
        line(circles, cx + math.cos(a) * start, cy + math.sin(a) * start, a, length, rng.uniform(0.012, 0.024) * size, 0.2)
        if rng.random() < 0.6:              # a drop that flew off the end of it
            d = start + length + rng.uniform(0.02, 0.07) * size
            circles.append((cx + math.cos(a) * d, cy + math.sin(a) * d, rng.uniform(0.01, 0.022) * size))
    specks(rng, circles, cx, cy, 0.2, 0.47, rng.randint(22, 34), size, 0.005, 0.016)
    for _ in range(rng.randint(3, 6)):      # the runs
        x, width, length = cx + rng.uniform(-0.16, 0.16) * size, rng.uniform(0.012, 0.022) * size, rng.uniform(0.2, 0.52) * size
        steps = int(length / (width * 0.6))
        for s in range(steps):
            circles.append((x + math.sin(s * 0.35) * width * 0.3, cy + size * 0.05 + s * width * 0.6, width))
        circles.append((x, cy + size * 0.05 + length, width * 1.7))
    return circles


def splash(rng, size):
    """what a drop leaves when it hits at a low angle: it skids. a fat start at the BOTTOM of the
    picture and it streaks up from there (up in the picture is the way the drop was going)"""
    cx, y0 = size / 2, size * 0.82
    circles = [(cx, y0, size * 0.09)]
    for _ in range(5):
        circles.append((cx + rng.uniform(-0.06, 0.06) * size, y0 - rng.uniform(0, 0.1) * size, rng.uniform(0.04, 0.08) * size))
    for _ in range(rng.randint(7, 11)):     # the streaks, fanned out a bit
        a = -math.pi / 2 + rng.gauss(0, 0.22)
        line(circles, cx + rng.uniform(-0.05, 0.05) * size, y0 - 0.04 * size, a, rng.uniform(0.3, 0.68) * size, rng.uniform(0.014, 0.03) * size, 0.15)
    for _ in range(rng.randint(10, 18)):    # drops thrown out ahead
        a, d = -math.pi / 2 + rng.gauss(0, 0.3), rng.uniform(0.3, 0.78) * size
        circles.append((cx + math.cos(a) * d, y0 + math.sin(a) * d, rng.uniform(0.006, 0.02) * size))
    return circles


# ---------------------------------------------------------------------------------------------
# the blood in the air: shaded so it looks like round wet liquid
# ---------------------------------------------------------------------------------------------
DEEP, SPEC = (40, 2, 4), (255, 214, 205)    # the shadow side, and the white glint


def mix(a, b, t):
    return [a[k] + (b[k] - a[k]) * t for k in range(3)]


def shade(name, size, circles, light=(-0.45, -0.60, 0.66), flat=0.0, colors=None):
    """circles = [(x, y, r)] same as blobs(). every circle is half a ball sticking out of the
    picture, melted together, then its lit from the top left like a wet thing.
    flat = a stain lying on a block: its only that many pixels thick, so the middle is level
    and dark and just the edge curves over and catches the light, like a real pool of liquid"""
    deep, mid, lit, spec = colors or (DEEP, MID, LIGHT, SPEC)     # other colors = other stuff (brain, bone)
    n = size * 2                                    # 2 x 2 samples per pixel
    acc = [[0.0] * n for _ in range(n)]
    for cx, cy, r in circles:
        if r <= 0:
            continue
        r2 = r * r
        for j in range(max(0, int((cy - r) * 2)), min(n - 1, int((cy + r) * 2) + 1) + 1):
            dy = (j + 0.5) / 2 - cy
            row = acc[j]
            for i in range(max(0, int((cx - r) * 2)), min(n - 1, int((cx + r) * 2) + 1) + 1):
                d2 = ((i + 0.5) / 2 - cx) ** 2 + dy * dy
                if d2 < r2:
                    row[i] += (r2 - d2) ** 2
    height = [[0.0] * size for _ in range(size)]
    cover = [[0.0] * size for _ in range(size)]
    for y in range(size):
        for x in range(size):
            four = [acc[2 * y + j][2 * x + i] ** 0.25 for j in (0, 1) for i in (0, 1)]
            if flat:
                four = [min(h, flat) for h in four]
            height[y][x] = sum(four) / 4
            cover[y][x] = sum(1 for h in four if h > 0) / 4.0
    ll = math.sqrt(sum(c * c for c in light))
    lx, ly, lz = (c / ll for c in light)
    hl = math.sqrt(lx * lx + ly * ly + (lz + 1) ** 2)
    hx, hy, hz = lx / hl, ly / hl, (lz + 1) / hl    # halfway between the light and the eye, for the glint

    def at(x, y):
        return height[min(size - 1, max(0, y))][min(size - 1, max(0, x))]

    rows = []
    for y in range(size):
        row = bytearray([0])
        for x in range(size):
            c = cover[y][x]
            if c < 0.25:
                row += bytes((0, 0, 0, 0))
                continue
            gx, gy = (at(x + 1, y) - at(x - 1, y)) / 2, (at(x, y + 1) - at(x, y - 1)) / 2
            nl = math.sqrt(gx * gx + gy * gy + 1)
            nx, ny, nz = -gx / nl, -gy / nl, 1 / nl
            diff = max(0.0, nx * lx + ny * ly + nz * lz)
            color = mix(deep, mid, diff ** 0.8)
            color = mix(color, lit, 0.5 * diff ** 3)
            glint = max(0.0, nx * hx + ny * hy + nz * hz) ** 28
            if glint > 0.4:
                color = mix(color, spec, 0.9)
            elif glint > 0.15:
                color = mix(color, spec, 0.35)                 # a softer ring round the glint
            elif flat and nz > 0.98 and math.sin(x * 0.23 + y * 0.11) * math.sin(y * 0.19 - x * 0.07) > 0.6:
                color = mix(color, lit, 0.3)                  # the sky shining off the level top in patches
            elif nz < 0.55 and nx * 0.6 + ny * 0.8 > 0.6:
                color = mix(color, lit, 0.3)                  # light bouncing back up the dark side
            # never fainter than 45%: the game throws away anything under 10% and faint stuff hides whats behind it
            row += bytes((int(color[0]), int(color[1]), int(color[2]), int(255 * (0.45 + 0.49 * c))))
        rows.append(bytes(row))
    write_png(name, size, rows)


# --- the stains: wet pools, level on top with a shiny curved edge. 12 different ones of each kind ---
rng = random.Random(1887)
for kind, maker, count, size in (("blood_puddle", puddle, 12, 64), ("blood_drip", splatter, 12, 96), ("blood_splash", splash, 12, 96)):
    names = []
    for n in range(count):
        shade("%s_%d" % (kind, n), size, maker(rng, size), flat=size * 0.035)
        names.append("%s_%d" % (kind, n))
    write_list(kind, names)

ACROSS = (-0.45, 0.0, 0.89)     # light from the side only: for stretched pictures that get turned every which way

# --- drops. THE ORDER OF THIS LIST MATTERS (BloodParticle: BEAD 0, GLOB 3, TEAR 5, BRIDGE 10) ---
rng = random.Random(4101)
flying = []
for n in range(3):
    shade("blood_drop_%d" % n, 16, [(8, 8, 6.4), (8 + rng.uniform(-1.5, 1.5), 8 + rng.uniform(-1.5, 1.5), 4.8)])
    flying.append("blood_drop_%d" % n)
for n in range(2):
    size = 24
    circles = [(size / 2, size / 2, 0.3 * size)]
    for _ in range(3):
        circles.append((size / 2 + rng.uniform(-0.16, 0.16) * size, size / 2 + rng.uniform(-0.16, 0.16) * size, rng.uniform(0.2, 0.28) * size))
    shade("blood_glob_%d" % n, size, circles)
    flying.append("blood_glob_%d" % n)
for ratio, size in ((2, 32), (3, 32), (4, 32), (6, 48), (8, 64)):
    # a round head at the TOP (the way its going) and a tail that thins out down to the bottom edge
    w = size / ratio
    circles = []
    line(circles, size / 2, w / 2, math.pi / 2, size - 0.5 - 0.675 * w, w / 2, 0.35)
    shade("blood_tear_%d" % ratio, size, circles, ACROSS)
    flying.append("blood_tear_%d" % ratio)
for ratio, size in ((2, 32), (4, 32), (8, 64), (16, 64)):
    # fat at both ends where it joins the drops, thin in the middle where its about to snap
    w = size / ratio
    steps = int(size / max(0.5, w * 0.25))
    circles = [(size / 2, w / 2 + (size - w) * t / steps, (w / 2) * (1 - 0.4 * math.sin(math.pi * t / steps))) for t in range(steps + 1)]
    shade("blood_bridge_%d" % ratio, size, circles, ACROSS)
    flying.append("blood_bridge_%d" % ratio)
write_list("blood_drop", flying)
write_list("blood_spurt", flying)       # the ropes use the same pictures

# --- the pop at the wound: 8 frames of a ball of blobs bursting out, then 6 of the jet (up = the way it sprays) ---
rng = random.Random(4102)
size, c = 64, 32.0
ball = []
for _ in range(70):
    a, u = rng.uniform(0, math.tau), rng.random()
    ball.append((math.cos(a), math.sin(a), size * (0.05 + 0.41 * u ** 1.6), size * rng.uniform(0.012, 0.06)))
ball.sort(key=lambda blob: blob[2])                     # slowest first
fingers = [rng.uniform(0, math.tau) for _ in range(10)]
burst = []
for f in range(8):
    t = f / 7.0
    keep = ball
    if f in (4, 5):
        keep = ball[int(len(ball) * 0.4):]              # the middle empties out, a ring of beads is left
    elif f == 6:
        keep = ball[-18:]
    elif f == 7:
        keep = ball[-8:]
    circles = [(c + dx * v * t ** 0.7, c + dy * v * t ** 0.7, r0 * (1 - 0.55 * t)) for dx, dy, v, r0 in keep]
    if f == 0:
        circles.append((c, c, size * 0.09))
    if 1 <= f <= 5:
        for a in fingers:
            line(circles, c + math.cos(a) * 0.10 * size * t, c + math.sin(a) * 0.10 * size * t, a, 0.22 * size * t, 0.02 * size, 0.2)
    shade("blood_burst_%d" % f, size, circles)
    burst.append("blood_burst_%d" % f)
jet = []
for _ in range(45):
    jet.append((-math.pi / 2 + rng.gauss(0, 0.22), size * rng.uniform(0.2, 0.86), size * rng.uniform(0.015, 0.055)))
jet.sort(key=lambda blob: blob[1])
streaks = [(-math.pi / 2 + rng.gauss(0, 0.18), size * rng.uniform(0.5, 0.85)) for _ in range(8)]
ox, oy = size * 0.5, size * 0.94
for f, reach in enumerate((0.27, 0.5, 0.68, 0.82, 0.92, 1.0)):
    keep = jet if f < 4 else jet[int(len(jet) * (0.35 if f == 4 else 0.6)):]
    circles = [(ox + math.cos(a) * v * reach, oy + math.sin(a) * v * reach, r0 * (1 - 0.1 * f)) for a, v, r0 in keep]
    if f < 4:
        circles.append((ox, oy - size * 0.03, size * (0.08 - 0.015 * f)))
        for a, v in streaks:
            line(circles, ox, oy, a, v * reach * 0.9, 0.022 * size, 0.2)
    shade("blood_jet_%d" % f, size, circles)
    burst.append("blood_jet_%d" % f)
write_list("blood_burst", burst)

# --- mist: tiny hard dots, NOT a soft cloud (soft = see thru = the game throws it away or it hides stuff) ---
rng = random.Random(4103)
size = 32
mist = []
for cloud in range(2):
    dots = []
    while len(dots) < 96:
        dx, dy = rng.gauss(0, 0.14 * size), rng.gauss(0, 0.14 * size)
        if math.hypot(dx, dy) < 0.36 * size:
            dots.append((dx, dy, rng.choice((1, 1, 1, 2, 2)), mix(MID, LIGHT, rng.random()), rng.randint(150, 225)))
    dots.sort(key=lambda d: math.hypot(d[0], d[1]))     # the outside ones go first as it thins
    for f, count in enumerate((96, 80, 62, 44, 28, 14)):
        pixels = [[(0, 0, 0, 0)] * size for _ in range(size)]
        for dx, dy, big, color, alpha in dots[:count]:
            px, py = int(size / 2 + dx * (1 + 0.06 * f)), int(size / 2 + dy * (1 + 0.06 * f))
            for j in range(big):
                for i in range(big):
                    if 0 <= px + i < size and 0 <= py + j < size:
                        pixels[py + j][px + i] = (int(color[0]), int(color[1]), int(color[2]), alpha)
        write_png("blood_mist_%d" % (cloud * 6 + f), size, [bytes([0]) + b"".join(bytes(p) for p in row) for row in pixels])
        mist.append("blood_mist_%d" % (cloud * 6 + f))
write_list("blood_mist", mist)

# --- the splash crown where a big drop lands: 5 frames from the top, then 5 from the side (floor = bottom edge) ---
rng = random.Random(4104)
size, c = 32, 16.0
crown = []
spikes = [rng.uniform(0, math.tau) for _ in range(10)]
for f in range(5):
    circles = []
    if f == 0:
        circles.append((c, c, 0.15 * size))
    elif f < 4:
        ring, thick = (0.20, 0.30, 0.38)[f - 1] * size, (1.6, 1.1, 0.9)[f - 1]
        for k in range(40):
            a = math.tau * k / 40
            circles.append((c + math.cos(a) * ring, c + math.sin(a) * ring, thick))
        for a in spikes:
            reach = ring + rng.uniform(0.06, 0.10) * size
            line(circles, c + math.cos(a) * ring, c + math.sin(a) * ring, a, reach - ring, 0.9, 0.5)
            circles.append((c + math.cos(a) * reach, c + math.sin(a) * reach, 1.2))
    else:
        for a in spikes:
            circles.append((c + math.cos(a) * 0.44 * size, c + math.sin(a) * 0.44 * size, 1.0))
    shade("blood_crown_%d" % f, size, circles)
    crown.append("blood_crown_%d" % f)
fan = [math.radians(-60 + 24 * k + rng.uniform(-6, 6)) for k in range(6)]     # off straight up
for f in range(5):
    circles = []
    base = size - 1.0
    if f < 3:
        for k in range(9):      # the low dome its coming up out of
            circles.append((c + (k - 4) * 0.035 * size, base, (0.12 - 0.03 * f) * size * (1 - abs(k - 4) / 6.0)))
    if f in (1, 2):
        length = (0.25, 0.45)[f - 1] * size
        for a in fan:
            line(circles, c + math.sin(a) * 2, base - 2, a - math.pi / 2, length, (1.4, 1.0)[f - 1], 0.6)
            circles.append((c + math.sin(a) * (length + 3), base - 2 - math.cos(a) * (length + 1), 0.04 * size))
    if f >= 3:
        high = (0.62, 0.5)[f - 3] * size
        for a in fan[:6 if f == 3 else 5]:
            circles.append((c + math.sin(a) * high * 0.9, base - math.cos(a) * high, 1.2))
        for _ in range(4 if f == 3 else 0):
            circles.append((c + rng.uniform(-0.3, 0.3) * size, base - rng.uniform(0.2, 0.5) * size, 0.9))
    shade("blood_crown_side_%d" % f, size, circles)
    crown.append("blood_crown_side_%d" % f)
write_list("blood_crown", crown)

# --- chunks that fly off a body: 3 of meat, 2 of brain, 2 of bone, 3 loops of gut, 2 organs. THE ORDER MATTERS (BloodParticle.Gib) ---
rng = random.Random(4105)
MEAT = ((52, 4, 6), (150, 26, 24), (206, 80, 66), (255, 214, 205))
BRAIN = ((104, 40, 52), (214, 132, 138), (240, 178, 176), (255, 236, 232))
BONE = ((120, 104, 88), (222, 212, 190), (244, 238, 224), (255, 255, 250))
gibs = []
GUTS = ((126, 44, 60), (214, 128, 136), (240, 176, 180), (255, 236, 232))
LIVER = ((48, 6, 22), (120, 34, 62), (168, 60, 84), (255, 200, 210))
for kind, colors, count in (("meat", MEAT, 3), ("brain", BRAIN, 2), ("bone", BONE, 2), ("gut", GUTS, 3), ("organ", LIVER, 2)):
    for n in range(count):
        size = 24
        if kind == "bone":      # a splinter: long and thin with knobbly ends
            a = rng.uniform(0, math.pi)
            circles = []
            line(circles, size / 2 - math.cos(a) * 8, size / 2 - math.sin(a) * 8, a, 16, 2.4, 0.8)
            circles += [(size / 2 - math.cos(a) * 8, size / 2 - math.sin(a) * 8, 3.2), (size / 2 + math.cos(a) * 8, size / 2 + math.sin(a) * 8, 2.6)]
        elif kind == "gut":     # a loop of intestine: a fat tube that curls round on itself
            circles = []
            turn, start = rng.uniform(0, math.tau), rng.uniform(0.8, 1.3)
            for k in range(40):
                a = turn + k / 40 * math.tau * start
                r = size * (0.14 + 0.2 * k / 40)
                circles.append((size / 2 + math.cos(a) * r, size / 2 + math.sin(a) * r, size * 0.075))
        else:                   # a lump made of a few smaller lumps (brain is lumpier)
            circles = [(size / 2, size / 2, 0.24 * size)]
            for _ in range(7 if kind == "brain" else 4):
                circles.append((size / 2 + rng.uniform(-0.22, 0.22) * size, size / 2 + rng.uniform(-0.22, 0.22) * size, rng.uniform(0.1, 0.2) * size))
        shade("blood_gib_%s_%d" % (kind, n), size, circles, colors=colors)
        gibs.append("blood_gib_%s_%d" % (kind, n))
write_list("blood_gib", gibs)

# ---------------------------------------------------------------------------------------------
# the wounds on a body. these go on the mob itself so theyre pixel art at the mobs own pixel
# size (2 dots of picture for every 1 pixel of mob), no smooth edges
# ---------------------------------------------------------------------------------------------
GORE = "textures/entity/gore"

# the wounds get built in 3D in the game (client/Gore.java): every pixel of a wound picture is its
# own little block and how far it sticks out depends on what it is. the dark inside of a hole = 0
# (flat on the skin), raw meat a bit, torn edges more, bone / teeth / guts / eyeballs the most.
# so each picture also gets a line in gore_heights.txt: name, size, then 1 digit per pixel
# (0 to 9, x 0.15 of a mob pixel) or . for a see thru pixel
STICKS_OUT = (((22, 0, 2), 0), ((112, 10, 12), 2), ((164, 30, 26), 4), ((226, 216, 196), 7), ((214, 128, 136), 6), ((120, 34, 62), 5),
              ((168, 60, 84), 4), ((240, 176, 180), 8), ((164, 78, 92), 4), ((126, 44, 60), 3), ((236, 232, 222), 9), ((40, 60, 120), 9),
              ((150, 134, 112), 5))
HEIGHTS = []


def heights(name, size, rows):
    digits = ""
    for row in rows:
        for x in range(size):
            r, g, b, a = row[1 + x * 4:5 + x * 4]
            if a == 0:
                digits += "."
                continue
            # which thing is this pixel: whichever colour its closest to
            digits += str(min(STICKS_OUT, key=lambda c: (c[0][0] - r) ** 2 + (c[0][1] - g) ** 2 + (c[0][2] - b) ** 2)[1])
    HEIGHTS.append("%s %d %s" % (name, size, digits))


def wound(name, size, paint, seed):
    """paint(x, y, far, rng) -> (r, g, b) or None for see thru. far = 0 in the middle, 1 at the edge"""
    rng = random.Random(seed)
    ragged = [rng.uniform(0.78, 1.0) for _ in range(16)]       # how far out the edge is, round the circle
    rows = []
    for y in range(size):
        row = bytearray([0])
        for x in range(size):
            dx, dy = (x + 0.5) / size * 2 - 1, (y + 0.5) / size * 2 - 1
            edge = ragged[int((math.atan2(dy, dx) + math.pi) / math.tau * 16) % 16]
            far = math.hypot(dx, dy) / edge
            color = paint(x, y, far, rng) if far <= 1 else None
            row += bytes((0, 0, 0, 0)) if color is None else bytes((int(color[0]), int(color[1]), int(color[2]), 255))
        rows.append(bytes(row))
    write_png(name, size, rows, GORE)
    heights(name, size, rows)


def jitter(color, rng, by=14):
    k = rng.randint(-by, by)
    return [max(0, min(255, c + k)) for c in color]


HOLE, RAW, RIM, SKULL, PINK, ORGAN = (22, 0, 2), (112, 10, 12), (164, 30, 26), (226, 216, 196), (214, 128, 136), (120, 34, 62)

# where a bullet went in: a dark hole with a raw red edge
wound("entry", 4, lambda x, y, far, rng: jitter(HOLE if far < 0.55 else RIM, rng, 8), 1)
# where it came out of an arm or leg: torn meat with the bone showing
wound("exit_flesh", 8, lambda x, y, far, rng: jitter(SKULL if far < 0.3 else HOLE if far < 0.5 else RAW if far < 0.85 else RIM, rng), 2)
# out the back of the body: the dark inside, ribs across it, an organ hanging in the gap
wound("exit_ribs", 10, lambda x, y, far, rng: jitter(RIM if far > 0.86 else SKULL if y % 4 == 1 and far < 0.8 else
      ORGAN if (x - 6) ** 2 + (y - 6) ** 2 < 5 else HOLE if far < 0.6 else RAW, rng), 3)
# out the back of the head: bits of skull round the edge and brain inside
wound("exit_brain", 12, lambda x, y, far, rng: jitter(SKULL if far > 0.8 and rng.random() < 0.7 else RIM if far > 0.8 else
      HOLE if (x + y * 2) % 5 == 0 else PINK if far < 0.7 else RAW, rng), 4)


def cap(name, size, paint, seed):
    rng = random.Random(seed)
    rows = []
    for y in range(size):
        row = bytearray([0])
        for x in range(size):
            edge = min(x, y, size - 1 - x, size - 1 - y)
            row += bytes([int(c) for c in jitter(paint(x, y, edge, rng), rng)] + [255])
        rows.append(bytes(row))
    write_png(name, size, rows, GORE)
    heights(name, size, rows)


# the end of an arm or leg thats been taken off: skin round the outside, meat, the bone in the middle
cap("stump", 8, lambda x, y, edge, rng: RIM if edge == 0 else HOLE if 3 <= x <= 4 and 3 <= y <= 4 else SKULL if edge >= 2 else RAW, 5)
# whats left of a head with the top taken off: the skull round the outside, brain inside with dark folds
cap("brain_top", 16, lambda x, y, edge, rng: RAW if edge == 0 else SKULL if edge == 1 and rng.random() < 0.85 else
    HOLE if (x // 2 + (y // 3) * 2) % 4 == 0 or x in (7, 8) else PINK if rng.random() < 0.85 else RAW, 6)
# the bone that sticks out where something got torn off
cap("bone", 4, lambda x, y, edge, rng: (150, 134, 112) if edge == 0 and rng.random() < 0.4 else SKULL, 7)
# a rope of guts: pink and shiny down the middle, darker at the sides, pinched in every few pixels
cap("gut", 8, lambda x, y, edge, rng: (126, 44, 60) if y % 4 == 3 else (164, 78, 92) if x in (0, 7) else (240, 176, 180) if x in (3, 4) and y % 4 == 1 else PINK, 8)


def picture(name, size, paint, seed):
    """paint(x, y, rng) -> (r, g, b) or None for see thru"""
    rng = random.Random(seed)
    rows = []
    for y in range(size):
        row = bytearray([0])
        for x in range(size):
            color = paint(x, y, rng)
            row += bytes((0, 0, 0, 0)) if color is None else bytes([int(c) for c in jitter(color, rng, 10)] + [255])
        rows.append(bytes(row))
    write_png(name, size, rows, GORE)
    heights(name, size, rows)


# a wrecked face, goes over the whole front of a head: skull on top with the brain showing thru a
# hole in it, 1 empty eye socket and 1 eye hanging out, a hole for a nose, teeth with no lips, raw
# meat everywhere else. ragged round the outside so a bit of the real face is left at the edges
def face_gone(x, y, rng):
    edge = min(x, y, 15 - x, 15 - y)
    if edge == 0 and rng.random() < 0.55:
        return None
    if edge == 1 and rng.random() < 0.15:
        return None
    if 11 <= y <= 12 and 3 <= x <= 12:                      # teeth
        return HOLE if x % 2 == 0 and y == 12 else SKULL
    if y == 13 and 4 <= x <= 11:
        return HOLE
    if (x - 4.5) ** 2 + (y - 6.5) ** 2 < 3.2:               # the empty socket
        return HOLE
    if (x - 11) ** 2 + (y - 8.5) ** 2 < 2.4:                # the eye thats hanging out
        return (40, 60, 120) if (x, y) == (11, 9) else (236, 232, 222)
    if x == 11 and 6 <= y <= 7:
        return RIM
    if 7 <= x <= 8 and 8 <= y <= 9:                         # the nose hole
        return HOLE
    if y <= 4:                                              # skull, cracked open
        if (x - 9.5) ** 2 + (y - 2) ** 2 < 7:
            return HOLE if (x + y) % 3 == 0 else PINK
        return SKULL if rng.random() < 0.8 else RAW
    return RIM if rng.random() < 0.3 else RAW


picture("face_gone", 16, face_gone, 9)


# the rest of a wrecked head, goes on both sides, the back and the top so its a skull all the way
# round: cracked bone, raw meat where the skin tore, a hole with the brain showing. ragged at the
# edges and a few bits of the real skin left
def skull_gone(x, y, rng):
    edge = min(x, y, 15 - x, 15 - y)
    if edge == 0 and rng.random() < 0.5:
        return None
    if edge <= 2 and rng.random() < 0.12:
        return None
    if (x - 10) ** 2 + (y - 5.5) ** 2 < 6.5:                # a hole knocked in it, brain inside
        return HOLE if (x + y * 2) % 4 == 0 else PINK
    if abs((x - 10) ** 2 + (y - 5.5) ** 2 - 8) < 1.6:
        return RAW
    if x + y == 13 and y > 7 or (x == 4 and 3 <= y <= 7) or (y == 11 and 6 <= x <= 12):   # cracks
        return HOLE
    if edge <= 1 or (y >= 12 and rng.random() < 0.6) or rng.random() < 0.12:
        return RIM if rng.random() < 0.35 else RAW
    return SKULL


picture("skull_gone", 16, skull_gone, 12)


# an opened up belly: ribs across the top, a dark organ under them, and the bottom half full of
# loops of intestine. ragged round the outside
def belly(x, y, rng):
    dx, dy = (x + 0.5) / 7 - 1, (y + 0.5) / 7 - 1
    far = math.hypot(dx, dy) + 0.12 * math.sin(math.atan2(dy, dx) * 5 + 1)
    if far > 1:
        return None
    if far > 0.88:
        return RIM
    if y <= 4:                                              # ribs
        return SKULL if y % 2 == 1 else HOLE
    if y <= 7:                                              # liver on 1 side, the dark inside on the other
        return ORGAN if x <= 7 else (168, 60, 84) if (x + y) % 2 == 0 else HOLE
    # intestines: fat pink loops, each row slid over from the last, a dark line between them
    if y % 3 == 1 and (x + y) % 5 == 0:
        return (126, 44, 60)
    return (240, 176, 180) if (x + (y // 3) * 2) % 4 == 1 else PINK if (x + (y // 3) * 2) % 4 != 3 else (164, 78, 92)


picture("belly", 14, belly, 10)
with open(os.path.join(ASSETS, "gore_heights.txt"), "w", newline="\n") as f:
    f.write("\n".join(HEIGHTS) + "\n")
print("DREW the wounds")

# Mu$hin disclaimer
# I made this mod with my friend if you do not own the mod do not steal the assets and animations
