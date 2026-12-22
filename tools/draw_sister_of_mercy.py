"""Draw the Sister's box UV atlas and sparse water highlights."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = (Path(__file__).resolve().parents[1] /
       "src/main/resources/assets/darktorch/textures/entity/chesed")
# UV origin and dimensions. Paired limbs and equal-sized drops share paint.
BOXES = {
    "habit": (0, 0, 8, 10, 6),
    "collar": (76, 0, 6, 2, 6),
    "bib": (30, 7, 6, 4, 1),
    "train": (52, 0, 10, 8, 1),
    "tail": (52, 11, 8, 2, 1),
    "pleats": (0, 18, 10, 12, 8),
    "shoe": (38, 18, 4, 1, 6),
    "coif": (0, 40, 8, 3, 8),
    "veil": (34, 40, 10, 7, 10),
    "nose": (0, 60, 2, 2, 1),
    "fall": (76, 40, 1, 3, 9),
    "sleeve": (0, 66, 4, 7, 5),
    "cuff": (20, 66, 5, 6, 5),
    "hand": (42, 66, 3, 3, 2),
    "bowl": (0, 80, 5, 4, 5),
    "foot": (22, 80, 3, 1, 3),
    "neck": (36, 80, 2, 3, 2),
    "lip": (46, 80, 3, 1, 3),
    "pour": (60, 80, 2, 1, 2),
    "beak": (70, 80, 1, 2, 2),
    "bridge": (78, 80, 3, 1, 1),
    "handle": (88, 80, 1, 2, 1),
    "rain0": (22, 60, 1, 2, 1),
    "rain1": (16, 60, 1, 1, 1),
}


def palette(colors):
    return [bytes.fromhex(c) + b"\xff" for c in colors.split()]


blue = palette("142635 1c3548 26465a 315972 436f84 598b9d 83b8c2 b2e2e3")
white = palette("40596b 637f92 89a6b6 abc7d1 c5dce0 dbeae7 eff5eb fffdf0")
skin = palette("472d29 744437 955c46 b77a59 d39871 e6b98c")
metal = palette("412622 66301e 914622 bc692e de9443 f3bc63 ffe39a 549b8c")
water = palette("28647a 4298ab 76cdd6 baf5ed eafff9")
rng = Random(321)
atlas = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", atlas.size)


def shade(key, face, x, y, w, h):
    edge = min(x, w - x - 1)
    grain = rng.choice([0, 0, 0, 1, -1])
    if key.startswith("rain"):
        return water[4 if face == "top" else 0 if face == "base" else
                     1 if y else 3 if h == 2 else 2]
    if key == "shoe":
        return blue[1 + (x % 3 == 1)]
    if key in ("nose", "hand"):
        return skin[2 + (y == 0) + (x == 1) + (face == "top") - (face == "base")]
    if key == "coif" and face == "front":
        if edge >= 1:
            return skin[int(("122221", "234432", "321123")[y][x - 1])]
    if key in ("veil", "fall", "train", "tail", "bib", "collar", "coif"):
        if face == "top":
            return white[6 + min(0, grain) - (edge in (0, 3))]
        if face == "base":
            return white[6 if key == "veil" else 1]
        if key == "veil" and face == "front":
            # Pressed linen band with a small embroidered drop.
            return white[int(("5666776665", "4655445564", "3566336653",
                              "2563773652", "2456226542", "2344554432",
                              "1233443321")[y][x])]
        if key == "bib":
            return white[5 - y // 2 - (edge == 0)]
        fold = [2, 5, 3, 4, 5][edge]
        if key in ("train", "tail"):
            if key == "tail":
                return white[2 + (y == 0) + edge % 2]
            if face == "back" and (edge, y) in ((4, 3), (3, 4), (4, 5), (4, 6)):
                return blue[4]
            return white[max(1, fold - (y < 2) - (y == 7) + grain)]
        return white[max(1, min(7, fold + grain + (y < 2) - (key != "veil")))]
    if key in ("habit", "sleeve", "cuff", "pleats"):
        if face == "top":
            return blue[5 + grain - (key == "pleats")]
        if face == "base":
            return blue[1]
        if key == "pleats":
            # Long reflected streaks break up as they reach the soaked hem.
            if y == 10:
                return blue[4 if edge % 3 else 5]
            if y == 11:
                return blue[1]
            if face == "front" and edge >= 3:
                if (edge, y) in ((4, 6), (3, 7), (4, 8)):
                    return blue[5]
                return blue[1 + (edge == 3)]
            level = [2, 5, 3, 1, 4][edge]
            level -= (y < 2) + (y >= 7 + x % 3)
            if (x, y) in ((1, 3), (w - 2, 6)):
                return blue[7 if x == 1 else 6]
            if (x, y) in ((1, 4), (1, 6), (w - 2, 5)):
                return blue[5]
            return blue[max(0, min(7, level + grain))]
        if key == "cuff" and face == "front":
            return blue[int(("46554", "41113", "21012", "21012", "34543", "12321")[y][x])]
        if key == "cuff" and x in (0, w - 1):
            return blue[4 - (y > 3)]
        if key == "habit" and y >= 8:
            return blue[1]
        if key == "sleeve" and (x, y) in ((1, 0), (1, 1), (w - 2, 3)):
            return blue[6 if y == 0 else 5]
        return blue[max(1, 4 + grain - (edge == 0) - (y > 2) - (y > 4))]
    if face == "top":
        return metal[5 + (x == 0)]
    if face == "base":
        return metal[1]
    if key == "bowl":
        return metal[int(("35554", "26543", "13432", "71217")[y][x])]
    if key == "neck":
        return metal[int(("21", "53", "42")[y][x])]
    return metal[3 + (x == 0) + (y == 0) - (key == "foot")]


for name, (u, v, width, height, depth) in BOXES.items():
    offset = 0
    for side, size in (("west", depth), ("front", width), ("east", depth),
                       ("back", width), ("top", width), ("base", width)):
        cap = side in ("top", "base")
        rows = depth if cap else height
        start = depth + width * (side == "base") if cap else offset
        for row in range(rows):
            for col in range(size):
                pos = (u + start + col, v + (0 if cap else depth) + row)
                color = tuple(shade(name, side, col, row, size, rows))
                assert atlas.getpixel(pos)[3] == 0
                atlas.putpixel(pos, color)
                if name.startswith("rain") and color[1] >= 200:
                    glow.putpixel(pos, color)
                # Amber oil inside the lip and along the pouring channel.
                if side == "top" and ((name == "lip" and col == row == 1)
                                      or (name in ("pour", "beak") and row == 0)):
                    oil = tuple(metal[4 if name == "lip" else 5])
                    atlas.putpixel(pos, oil)
                    glow.putpixel(pos, oil)
        offset += size

OUT.mkdir(parents=True, exist_ok=True)
atlas.save(OUT / "sister_of_mercy.png")
glow.save(OUT / "sister_of_mercy_glow.png")
