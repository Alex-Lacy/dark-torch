"""Darkness from above, worked out with the mod's own light rules (DarknessField.light, DarkCube, Zone, Abyss).
Run: python3 tools/review/sheet_darkness.py <out dir>

Each map is flat grass seen from above, one square a block. Brightness follows vanilla's light curve; the black
painted on faces inside an abyssal core (Abyss.blackness) is applied on top. Approximate: no smooth lighting.
"""
import sys
from common import *

GRASS = None


def curve(level):
    b = level / 15.0
    return 0.05 + 0.95 * (b / (4 - 3 * b))


def manh(x, z, s):
    return abs(x - s[0]) + abs(z - s[1])


def world(n, day=True, dark=(), abyssal=(), torches=(), zones=(), suns=(), old_abyssal=False, px=8):
    """dark: (x, z, strength). abyssal: (x, z). torches: (x, z). zones: (x, z, core, piercing). suns: (x, z, core)."""
    global GRASS
    if GRASS is None:
        g = frame0(texture("block/grass_block_top"))[:, :, :3] * np.array([0x79, 0xC0, 0x5A]) / 255
        GRASS = g
    out = np.zeros((n * px, n * px, 3))
    h = n // 2
    for iz in range(n):
        for ix in range(n):
            x, z = ix - h, iz - h
            sky = 15 if day else 4
            block = max([0] + [14 - manh(x, z, t) for t in torches])
            d = max([0] + [s[2] - manh(x, z, s) for s in dark] + [15 - manh(x, z, a) for a in abyssal])
            depth = max([0] + [15 - manh(x, z, a) - 7 for a in abyssal])
            inr = any(15 - manh(x, z, a) >= 1 for a in abyssal)
            for zx, zz, core, piercing in zones:
                dist = math.hypot(x - zx, z - zz) - core
                zd = 15 if dist <= 0 else max(0, round(15 - dist)); d = max(d, zd); inr = inr or zd >= 1
                deep = 15 if piercing else 8
                depth = max(depth, deep if dist <= 0 else max(0, round(deep * (1 - dist / 8))))
            sun = 0
            for sx, sz, core in suns:
                dist = math.hypot(x - sx, z - sz) - core
                sun = max(sun, 15 if dist <= 0 else max(0, round(15 - dist)))
            def lit(l):
                if l == 0: return sun
                if d == 0: return max(l, sun)
                if inr and not old_abyssal: return sun
                return max(max(0, l - d), sun)
            L = max(lit(sky), lit(block)) if block else max(lit(sky), sun)
            br = curve(L) * (1 - max(0.0, min(1.0, (depth - 1) / 4)))
            tile = GRASS[::16 // px, ::16 // px] if px <= 16 else GRASS
            out[iz * px:(iz + 1) * px, ix * px:(ix + 1) * px] = tile[:px, :px] * br
    im = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8)); d = ImageDraw.Draw(im)
    def mark(x, z, col, r=2):
        cx, cz = (x + h) * px + px // 2, (z + h) * px + px // 2
        d.ellipse((cx - r, cz - r, cx + r, cz + r), fill=col, outline=(255, 255, 255))
    for t in torches: mark(t[0], t[1], (255, 200, 60))
    for s in dark: mark(s[0], s[1], (120, 60, 200))
    for a in abyssal: mark(a[0], a[1], (20, 0, 40))
    for zn in zones: mark(zn[0], zn[1], (0, 0, 0), 3)
    for s in suns: mark(s[0], s[1], (255, 240, 150), 3)
    return im


def main(out):
    N = 41
    cells = [
        ("Dark torch (14) at noon:\nsmooth fade to the centre", world(N, dark=[(0, 0, 14)])),
        ("Abyssal torch at noon, before beta.27:\nfade, black core 7 across", world(N, abyssal=[(0, 0)], old_abyssal=True)),
        ("Abyssal torch at noon, beta.27:\nlight 0 to the rim, then full daylight", world(N, abyssal=[(0, 0)])),
        ("Abyssal torch, torch 5 blocks off:\nthe torch lights nothing", world(N, abyssal=[(0, 0)], torches=[(5, 0)])),
        ("Dark torch at night among torches:\na dim patch", world(N, day=False, dark=[(0, 0, 14)], torches=[(-8, -8), (8, -8), (-8, 8), (8, 8), (0, -10), (0, 10)])),
        ("Abyssal torch at night among torches:\na black diamond with lit ground at its edge", world(N, day=False, abyssal=[(0, 0)], torches=[(-8, -8), (8, -8), (-8, 8), (8, 8), (0, -10), (0, 10)])),
        ("Abyssal sheep pen at noon (3 sheep):\nmerged diamonds, hard edge moves with them", world(N, abyssal=[(-3, 1), (2, -2), (4, 3)])),
        ("Micro sun 30 blocks to the left (core 24):\nthe sun wins inside its sphere", world(N, abyssal=[(0, 0)], suns=[(-30, 0, 24)])),
    ]
    print(grid_sheet(cells, 4, (340, 332), "Darkness from above, one square a block (41 x 41)", os.path.join(out, "09-darkness.png"), 44,
                     sub="Worked out from the mod's light rules; grass at vanilla's brightness curve. Dots mark the sources"))
    N = 101
    cells = [
        ("Darkness Singularity at noon, before beta.27:\nblack core 24, fading to daylight by 39", world(N, zones=[(0, 0, 24, False)], old_abyssal=True, px=4)),
        ("Darkness Singularity at noon, beta.27:\nlight 0 out to 39, then full daylight", world(N, zones=[(0, 0, 24, False)], px=4)),
        ("Corrupted Singularity at noon, beta.27:\nthe same from outside", world(N, zones=[(0, 0, 24, True)], px=4)),
    ]
    print(grid_sheet(cells, 3, (414, 406), "Singularity zones from above (101 x 101)", os.path.join(out, "10-singularity.png"), 44))


if __name__ == "__main__":
    main(sys.argv[1])
