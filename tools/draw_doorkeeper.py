"""Paint the Doorkeeper's unfolded cube nets. Identical materials and sizes reuse UVs."""
from pathlib import Path
from random import Random

from PIL import Image

# u, v, material, width, height, depth
NETS = [
    (12, 0, "fold", 10, 39, 13),
    (58, 0, "fold", 4, 32, 16),
    (186, 0, "pleat", 4, 20, 17),
    (18, 57, "fold", 4, 11, 18),
    (0, 57, "pleat", 6, 30, 3),
    (98, 0, "fold", 9, 38, 5),
    (190, 90, "shoe", 8, 7, 14),
    (126, 0, "robe", 18, 29, 12),
    (46, 114, "belt", 21, 5, 15),
    (154, 57, "mantle", 25, 8, 17),
    (118, 114, "stone", 21, 5, 15),
    (96, 151, "sun", 9, 9, 3),
    (190, 114, "stole", 6, 17, 2),
    (42, 90, "stole", 11, 21, 2),
    (188, 151, "sun", 7, 7, 2),
    (206, 151, "brass", 6, 3, 6),
    (228, 0, "stole", 8, 32, 2),
    (130, 165, "gold", 4, 2, 2),
    (120, 165, "ring", 4, 4, 1),
    (140, 151, "gold", 1, 9, 1),
    (150, 165, "gold", 3, 2, 1),
    (100, 165, "gold", 1, 5, 1),
    (26, 151, "gold", 1, 12, 1),
    (98, 57, "hood", 16, 16, 12),
    (0, 151, "dark", 12, 13, 1),
    (108, 90, "rim", 3, 15, 7),
    (144, 151, "gold", 2, 4, 6),
    (128, 90, "hood", 13, 4, 18),
    (0, 135, "hood", 9, 2, 14),
    (54, 165, "crest", 7, 5, 2),
    (142, 165, "gold", 3, 3, 1),
    (62, 57, "sleeve", 8, 19, 10),
    (0, 114, "mantle", 10, 8, 13),
    (68, 90, "sleeve", 9, 12, 11),
    (46, 135, "cuff", 10, 4, 12),
    (230, 151, "stone", 5, 3, 5),
    (30, 151, "fist", 6, 7, 6),
    (0, 165, "stone", 2, 4, 4),
    (0, 0, "wood", 3, 54, 3),
    (120, 151, "brass", 5, 6, 5),
    (72, 165, "gold", 4, 3, 4),
    (104, 165, "gold", 4, 2, 4),
    (160, 151, "brass", 7, 3, 7),
    (0, 90, "glass", 11, 14, 10),
    (90, 135, "brass", 15, 2, 14),
    (148, 135, "gold", 15, 2, 14),
    (54, 151, "roof", 11, 3, 10),
    (12, 165, "brass", 7, 2, 6),
    (88, 165, "gold", 3, 4, 3),
    (206, 114, "gold", 2, 15, 2),
    (206, 135, "gate", 12, 14, 2),
    (38, 165, "sun", 6, 6, 2),
]
OUT = Path("src/main/resources/assets/darktorch/textures/entity/tiferet")
GOLD = [(77, 47, 26), (121, 76, 31), (174, 119, 48), (211, 164, 77), (248, 213, 133)]
SUN = [
    "..++..",
    ".+##+.",
    "+#..#+",
    "+#..#+",
    ".+##+.",
    "..++..",
]


def paint(kind, x, y, w, h, side, rng):
    edge = min(x, w - x - 1)
    row = min(y, h - y - 1)
    mid = abs(x - (w - 1) / 2)
    vertical = side >= 2
    front = side == 3
    grain = rng.choice((-10, -5, -3, 0, 0, 2, 4, 7))
    color = (71, 72, 66)
    metal = None
    light = 0
    if kind in ("gold", "brass", "wood", "roof"):
        metal = (3 if kind == "gold" else 2) - (kind == "wood")
        if vertical:
            metal += (x == 0 or y == 0) - (x == w - 1 or y == h - 1)
            if kind == "wood" and edge == 1:
                metal -= 1
            if kind == "roof" and x % 3:
                metal -= 1
    elif kind in ("stone", "fist", "mantle", "rim", "crest"):
        color = (143, 134, 112)
        grain += 12 if edge == 0 else -6
        if vertical:
            if kind == "fist" and y % 2 and x < w - 1:
                grain -= 46
            if kind == "mantle":
                grain -= 9 * (x % 4)
                if y >= h - 2:
                    metal = 3 if y == h - 2 else 1
            if kind == "rim" and (front or x == 0):
                metal = 2 + (y % 5 == 1)
            if kind == "crest":
                metal = 4 - int(mid) if front else 2
    elif kind == "dark":
        color = (13, 15, 14)
        grain //= 3
        if front and (edge <= 1 or y >= h-4):
            light = 1 if y > 5 else 0
    elif kind == "glass":
        color = (47, 42, 28)
        if vertical:
            arch = max(0, int(mid) - 1)
            if row < arch or (not front and x % 4 == 1):
                metal = 1 + (row == arch - 1)
            else:
                light = 2 + (row > arch) + (mid < 3 and row > 3)
    elif kind in ("sun", "gate", "belt", "cuff", "ring"):
        color = (62, 42, 26)
        if kind == "ring" and vertical and edge and row:
            return None, 0
        if kind == "sun" and vertical:
            mark = SUN[y * 6 // h][x * 6 // w]
            metal = {"#": 4, "+": 2, ".": 0}[mark]
        elif min(edge, row) == 0 or kind == "ring":
            metal = 2 + (y == 0 or x == 0)
        elif kind == "gate":
            metal = 1 + (edge == 2)
        elif x % 5 == 2:
            metal = 3
    else:
        if kind in ("stole", "hood", "pleat"):
            color = (100, 93, 74)
        if kind == "shoe":
            color = (46, 41, 33)
        if vertical:
            grain += [8, 2, -14, -8, 5, 13, -4][(edge + y // 18) % 7]
            grain -= 18 if y < 2 else 0
            if kind in ("fold", "pleat", "stole") and h-y <= 4:
                metal = [0, 2, 3, 1, 2 if x % 4 == 0 else 0][h-y]
            if kind == "stole" and w > 3:
                if edge == 0 or abs(mid - abs(y % 10 - 5)) < .6:
                    metal = 2 + (edge == 0)
            if kind == "hood" and front and y == 0:
                metal = 2
    if metal is not None:
        color = GOLD[max(0, min(4, metal - (rng.random() < .12)))]
    elif rng.random() < .04:
        grain -= 19
    return tuple(max(0, min(255, c + grain)) for c in color), light


def draw():
    base, gold, white = [Image.new("RGBA", (256, 256)) for _ in range(3)]
    rng = Random(84)
    for u, v, kind, w, h, d in NETS:
        faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
                 (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
        for side, (dx, dy, width, height) in enumerate(faces):
            for y in range(height):
                for x in range(width):
                    rgb, level = paint(kind, x, y, width, height, side, rng)
                    pt = u + dx + x, v + dy + y
                    if rgb:
                        base.putpixel(pt, rgb)
                    if level:
                        gold.putpixel(pt, [(83, 49, 17), (241, 134, 22),
                                           (255, 197, 47), (255, 246, 155)][level-1])
                        white.putpixel(pt, [(68, 69, 66), (180, 189, 185),
                                            (222, 233, 234), (255, 255, 255)][level-1])
    OUT.mkdir(parents=True, exist_ok=True)
    for suffix, image in zip(("", "_glow", "_glow_white"), (base, gold, white)):
        image.save(OUT / f"doorkeeper{suffix}.png")


if __name__ == "__main__":
    draw()
