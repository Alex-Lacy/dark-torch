"""
Draws the Lesser Proxy of the Distant One: a player's shape in neutron matter. Under everything it is one bright mass, folded the way matter
folds when it's pressed that hard, in knots, then strands, then sheets, the further down. Over that is an iron crust, which has cracked, and
which is where a player would have hair, a shirt, trousers and shoes.
Run from the repository: python3 tools/draw_distant_proxy.py. The boxes are in client/DistantProxyModel.java.
"""
from pathlib import Path
from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
MASS = ["5a9cf0", "9ccbff", "cfeaff", "f0faff", "ffffff"]
HAIR = ["07060f", "100e1e", "1b1830", "2a2648"]
SHIRT = ["06222e", "0b3644", "124f5e", "1e6f7c"]
TROUSERS = ["0e0b30", "17134a", "221d66", "332d86"]
SHOES = ["14161e", "20242f", "303644", "465062"]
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


def crust(u, v, w, h, d, ramp, covers, seed):
    """Plates of it over that. covers(side, x, y, fw, fh) says where there are any; along a crack its edge is lit from below."""
    for side, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
        s = starts(w, d)[side]
        on = lambda x, y: covers(side, x, y, fw, fh) if 0 <= x < fw and 0 <= y < fh else None
        for y in range(fh):
            for x in range(fw):
                if not on(x, y): continue
                t = 2 if noise(s + x, y, seed) > 0.72 else 1
                up, left, down, right = on(x, y - 1), on(x - 1, y), on(x, y + 1), on(x + 1, y)
                if up is False or up is None and side not in ("top", "bottom"): t = 3
                elif left is False: t = 2
                elif down is False or right is False: t = 0
                if side == "top": t = min(3, t + 1)
                if side == "bottom": t = 0
                put(x0 + x, y0 + y, ramp[t])


def cracked(rows):
    """A face from a drawing: '#' is crust, '.' is where it's gone."""
    return lambda x, y: rows[y][x] == "#"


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

# ---- The crust over it ----
HEAD = dict(
    front=cracked(["########", "##.#####", "#......#"] + ["........"] * 5),
    right=cracked(["########", "#####.##", "####.###", "###..##.", "##......", "##......", "#.......", "........"]),
    left=cracked(["########", "##.#####", "##..####", ".##..###", "......##", "......##", ".......#", "........"]),
    back=cracked(["########", "###.####", "##..####", "###.##.#", "####..##", "###.####", "##....##", "........"]),
    top=cracked(["########", "####.###", "###..###", "##.#####", "#.######", "####..##", "########", "#######."]), bottom=lambda x, y: False)
crust(32, 0, 8, 8, 8, HAIR, lambda side, x, y, w, h: HEAD[side](x, y), 11)
BODY = dict(
    front=["##....##", "###..###", "####.###", "###.####", "###..###", "####.###", "##.#####", "#..#####", "##.##.##", "#####.##", "########", ".##.##.#"],
    back=["###..###", "########", "####.###", "###.####", "##..####", "###.####", "####.###", "####..##", "###.####", "########", "########", "#.##.##."],
    right=["####", "####", "##.#", "#.##", "####", "####", "####", "#.##", "##.#", "####", "####", ".##."], left=["####", "####", "####", "##.#", "#..#", "####", "####", "####", ".###", "#.##", "####", "#.##"],
    top=["########"] * 4, bottom=["........"] * 4)
crust(16, 32, 8, 12, 4, SHIRT, lambda side, x, y, w, h: BODY[side][y][x] == "#", 12)


def sleeve(ragged):
    return lambda side, x, y, w, h: side == "top" or side != "bottom" and y < ragged[(starts(4, 4)[side] + x) % 16] and not (y == 2 and (starts(4, 4)[side] + x) % 7 == 3)


crust(40, 32, 4, 12, 4, SHIRT, sleeve([4, 4, 3, 4, 5, 4, 4, 3, 4, 4, 5, 4, 3, 4, 4, 4]), 13)
crust(48, 48, 4, 12, 4, SHIRT, sleeve([4, 3, 4, 4, 4, 5, 4, 4, 3, 4, 4, 4, 5, 4, 3, 4]), 14)


def leg(crack):
    def covers(side, x, y, w, h):
        if side in ("top", "bottom"): return True
        a = starts(4, 4)[side] + x
        return y != 9 and (a - crack[y]) % 8 != 0
    return covers


def shoe(covers):
    return lambda side, x, y, w, h: covers(side, x, y, w, h) and (side == "bottom" or side != "top" and y >= 10)


def trouser(covers):
    return lambda side, x, y, w, h: covers(side, x, y, w, h) and (side == "top" or side != "bottom" and y < 10)


for (u, v), crack, seed in (((0, 32), [5, 5, 6, 6, 7, 6, 5, 5, 4, 4, 9, 9], 15), ((0, 48), [6, 5, 5, 4, 5, 6, 6, 7, 7, 6, 11, 11], 16)):
    crust(u, v, 4, 12, 4, TROUSERS, trouser(leg(crack)), seed)
    crust(u, v, 4, 12, 4, SHOES, shoe(leg(crack)), seed)

skin.save(OUT / "distant_proxy.png")
glow.save(OUT / "distant_proxy_glow.png")
