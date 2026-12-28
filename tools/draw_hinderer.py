"""Paint the Hinderer's box UVs, including the luminous iris."""
from math import atan2, hypot, pi
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, dimensions and material. Reuse matching castings across the rim.
boxes = [
    (0, 0, 12, 5, 16, "tread"),
    (56, 0, 11, 6, 14, "heel"),
    (106, 0, 10, 3, 16, "rail"),
    (158, 0, 11, 12, 14, "rim1"),
    (208, 0, 3, 3, 18, "pin"),
    (0, 26, 7, 4, 12, "collar"),
    (38, 26, 4, 8, 7, "spoke"),
    (60, 26, 11, 12, 14, "rim0"),
    (110, 26, 4, 11, 7, "spoke"),
    (132, 26, 6, 4, 9, "break"),
    (162, 26, 3, 5, 5, "tooth"),
    (178, 26, 10, 2, 3, "wire"),
    (204, 26, 10, 4, 9, "break"),
    (0, 52, 6, 2, 3, "wire"),
    (18, 52, 20, 20, 4, "dial"),
    (66, 52, 6, 6, 4, "axle"),
    (86, 52, 13, 4, 16, "case"),
    (144, 52, 10, 3, 3, "gilt"),
    (170, 52, 2, 2, 2, "stud"),
    (178, 52, 12, 12, 10, "white"),
    (222, 52, 8, 16, 6, "white"),
    (0, 76, 16, 8, 6, "white"),
    (44, 76, 10, 10, 14, "white"),
    (92, 76, 8, 8, 2, "iris"),
    (112, 76, 16, 6, 2, "lip"),
    (148, 76, 14, 3, 3, "lid"),
    (182, 76, 10, 2, 5, "lid"),
    (212, 76, 2, 18, 2, "gold"),
    (220, 76, 6, 2, 2, "gold"),
    (236, 76, 4, 4, 3, "hub"),
    (0, 104, 2, 7, 9, "cheek"),
]
skin = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(43)
iron = ["11171d", "202830", "313e43", "435257", "617071", "87918a"]
brass = ["402521", "693a23", "97582b", "c6853f", "e7b75e", "ffe59a"]
rust = ["402521", "602e20", "84402c", "ac6037", "cb8051", "e5995d"]
ivory = ["55342d", "896055", "b98b72", "e3bf94", "ffe3af", "fff6d6"]
sea = ["061719", "093e40", "107474", "18bbae", "67fadd", "edffff"]


def paint(m, face, x, y, w, h):
    u, v = x - (w - 1)/2, y - (h - 1)/2
    r = hypot(u, v)
    edge = min(x, y, w-1-x, h-1-y)
    fleck = rng.choice([-1, 0, 0, 0, 0, 1])
    metal = brass if m in ("rail", "wire", "collar", "gold", "pin", "gilt", "hub", "stud") else iron
    level = 3 + fleck - int(y > h*.55)
    if edge == 0:
        level = (4 if y == 0 or x == 0 else 1) + fleck
    if m in ("white", "iris"):
        metal = ivory
        level = 5 - int(r/3) - int(v > 2) + min(0, fleck)
        if m == "iris" and face == "front":
            if r < 4.2:
                metal = sea
                level = 1 if r > 3.6 else 3 + fleck + int(v > 0)
            if abs(u) < 1 or r < 1.7:
                return "030d16", False
            if (x, y) in [(2, 1), (1, 2), (2, 2), (5, 5)]:
                return "ffffff", True
            return metal[level], metal is sea and level >= 3
    elif m == "dial" and face == "back":
        level = 1 + fleck
        if 8 < r < 9.5 or (5 < r < 8 and abs(atan2(v, u)*12/pi % 2 - 1) > .72):
            metal, level = brass, 4 + fleck
    elif m.startswith("rim") and face in ("front", "back"):
        if y < 2 or y == 6:
            metal, level = brass, 3 + fleck
        if abs(u) + abs(v+1.5) <= 3:
            level = 0
        if y >= 9 or (x in (1, 8) and y > 6 and fleck):
            metal = rust
    elif m in ("case", "spoke", "cheek") and edge == 1:
        metal, level = brass, 2 + fleck
    elif m in ("lip", "lid") and face == "front":
        if y in (0, h-1) or abs(u) + abs(v) < 3:
            metal, level = brass, 4 + fleck
    elif m in ("pin", "stud", "hub") and face in ("front", "back"):
        level = 5 if edge else (3 if y == 0 else 1)
    elif m in ("break", "tooth", "heel", "tread") or (m == "rail" and fleck < 0):
        if rng.random() < .5:
            metal = rust
    return metal[max(0, min(5, level))], False


for a, b, width, height, depth, material in boxes:
    for face, dx, dy, w, h in [
        ("top", depth, 0, width, depth),
        ("bottom", depth+width, 0, width, depth),
        ("side", 0, depth, depth, height),
        ("front", depth, depth, width, height),
        ("side", depth+width, depth, depth, height),
        ("back", 2*depth+width, depth, width, height),
    ]:
        for j in range(h):
            for i in range(w):
                color, lit = paint(material, face, i, j, w, h)
                pos = a+dx+i, b+dy+j
                pixel = tuple(bytes.fromhex(color)) + (255,)
                skin.putpixel(pos, pixel)
                if lit:
                    glow.putpixel(pos, pixel)

folder = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "hinderer.png")
glow.save(folder / "hinderer_glow.png")
