"""
Draws the Lesser Proxy of the Distant One: a player's shape in neutron matter, all light. It is folded the way matter folds when it's pressed
that hard: in knots, then strands, then sheets, the further down. Its eyes are two holes. distant_proxy.png is how it climbs out, and _1 to _4
have more and more dark seams in them. The _dull ones are the same with the light gone in, for while it is laden.
Run from the repository: python3 tools/draw_distant_proxy.py. The boxes are in client/DistantProxyModel.java.
"""
from pathlib import Path
from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
MASS = ["8fbdf2", "bcdcff", "dceeff", "f2f9ff", "ffffff"]
DULL = ["3c3f49", "4c505b", "5c606c", "6e727e"]
SEAM = (16, 24, 62, 255)
STAGES = 4
skin, glow = Image.new("RGBA", (64, 64)), Image.new("RGBA", (64, 64))


def put(x, y, c, lit=False):
    c = (*bytes.fromhex(c), 255)
    skin.putpixel((x, y), c)
    if lit: glow.putpixel((x, y), c)


def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


# How far round a box each of its faces starts, so what's drawn on the sides runs on round the corners.
def starts(w, d):
    return {"right": 0, "front": d, "left": d + w, "back": 2 * d + w, "top": 0, "bottom": 0}


def noise(a, b, seed):
    n = (a * 374761393 + b * 668265263 + seed * 1442695041) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535


KNOTS, STRANDS, SHEETS = range(3)


def mass(u, v, w, h, d, kind, seed, turn=False):
    """The bright body itself."""
    for side, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
        s = starts(w, d)[side]
        for y in range(fh):
            for x in range(fw):
                a, b = s + x, y
                if kind == KNOTS:  # round knots, packed in offset rows
                    a += 2 * (b // 3 % 2)
                    t = [[2, 3, 2, 1], [3, 4, 3, 1], [1, 2, 1, 0]][b % 3][a % 4]
                elif kind == STRANDS:  # running down, and leaning over into each other
                    lean = [0, 0, 1, 1, 1, 0, 0, -1, -1, -1, 0, 0][b % 12]
                    t = [3, 2, 1, 2][(a + lean) % 4]
                    if noise(a // 3, b // 2, seed) > 0.86: t = 4
                else:  # lying flat on one another
                    t = [4, 3, 2, 0][(b + (1 if noise(a // 3, 1, seed) > 0.6 else 0)) % 4]
                if side == "bottom": t = max(0, t - 1)
                put(x0 + x, y0 + y, MASS[t], True)


def smooth(a, b, seed, size=2.6):
    """Noise in lumps, so the crust goes in pieces."""
    i, j = int(a // size), int(b // size)
    f, g = a / size - i, b / size - j
    f, g = f * f * (3 - 2 * f), g * g * (3 - 2 * g)
    n = lambda x, y: noise(x, y, seed)
    return (n(i, j) * (1 - f) + n(i + 1, j) * f) * (1 - g) + (n(i, j + 1) * (1 - f) + n(i + 1, j + 1) * f) * g


# ---- The body under it ----
mass(0, 0, 8, 8, 8, KNOTS, 1)
mass(16, 16, 8, 12, 4, STRANDS, 2)
mass(40, 16, 4, 12, 4, STRANDS, 3)
mass(32, 48, 4, 12, 4, STRANDS, 4)
mass(0, 16, 4, 12, 4, SHEETS, 5)
mass(16, 48, 4, 12, 4, SHEETS, 6)

# ---- The face: a player's, and its eyes are two holes that light goes round and into ----
FACE = [
    "44444444",
    "33333333",
    "34444443",
    "33333333",
    "3Wk33kW3",
    "33322333",
    "33222233",
    "23333332",
]
for y, row in enumerate(FACE):
    for x, c in enumerate(row):
        if c == "k": put(8 + x, 8 + y, "000000")
        elif c == "W": put(8 + x, 8 + y, "1b3fae", True)
        else: put(8 + x, 8 + y, MASS[int(c)], True)
for x in 2, 5:
    skin.putpixel((8 + x, 12), (2, 1, 8, 255))
    glow.putpixel((8 + x, 12), (0, 0, 0, 0))

# ---- The two ways it's seen ----
# Shining, it is all light. Laden with what it has swallowed, the light has gone in and what's left is dull and dark at the seams.
# The seams are in the same places in both, and there are more of them at each stage.
WIDE = [0, 0.02, 0.034, 0.05, 0.07]
BOXES = (((0, 0, 8, 8, 8), 11), ((16, 16, 8, 12, 4), 12), ((40, 16, 4, 12, 4), 13), ((32, 48, 4, 12, 4), 14), ((0, 16, 4, 12, 4), 15), ((16, 48, 4, 12, 4), 16))
for stage in range(STAGES + 1):
    bright, light, dull = skin.copy(), glow.copy(), Image.new("RGBA", (64, 64))
    for (u, v, w, h, d), seed in BOXES:
        for side, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
            s = starts(w, d)[side]
            for y in range(fh):
                for x in range(fw):
                    at, n = (x0 + x, y0 + y), noise(s + x, y, seed + 40)
                    off = abs(smooth(s + x, y, seed + 80, 3.4) - 0.5)
                    eye = (u, v, side) == (0, 0, "front") and y == 4 and x in (1, 2, 5, 6)
                    if eye: dull.putpixel(at, (2, 1, 8, 255)); continue
                    if off < WIDE[stage]:
                        bright.putpixel(at, SEAM)
                        light.putpixel(at, (0, 0, 0, 0))
                    # What shape there is under it can still be made out.
                    t = max(0, min(3, MASS.index("%02x%02x%02x" % skin.getpixel(at)[:3]) - 1 + (n > 0.8) - (n < 0.2)))
                    c = "0d0f16" if off < max(0.03, WIDE[stage] + 0.012) else DULL[t]
                    dull.putpixel(at, (*bytes.fromhex(c), 255))
    name = f"_{stage}" if stage else ""
    bright.save(OUT / f"distant_proxy{name}.png")
    light.save(OUT / f"distant_proxy{name}_glow.png")
    dull.save(OUT / f"distant_proxy_dull{name}.png")
    Image.new("RGBA", (64, 64)).save(OUT / f"distant_proxy_dull{name}_glow.png")
