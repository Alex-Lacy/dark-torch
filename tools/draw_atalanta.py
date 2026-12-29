"""Atalanta's box UV atlas. Run with Pillow from the repository."""
from pathlib import Path

from PIL import Image, ImageColor

DEST = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
skin = Image.new("RGBA", (128, 128))
glow = skin.copy()

# Blockbench offsets, width, height, depth, surface
BOXES = [
    (96, 49, 7, 4, 4, "linen"),
    (16, 49, 8, 3, 5, "pleat"),
    (0, 92, 4, 4, 5, "pleat"),
    (14, 67, 2, 1, 5, "pleat"),
    (70, 75, 2, 2, 3, "red"),
    (28, 67, 1, 4, 2, "red"),
    (84, 0, 5, 6, 4, "linen"),
    (78, 59, 6, 3, 4, "linen"),
    (102, 0, 7, 5, 5, "bodice"),
    (80, 75, 8, 2, 3, "skin"),
    (4, 0, 3, 11, 6, "fold"),
    (72, 81, 2, 2, 1, "gold"),
    (34, 67, 3, 3, 3, "skin"),
    (50, 0, 6, 7, 6, "face"),
    (42, 49, 7, 3, 6, "hair"),
    (98, 59, 7, 5, 2, "hair"),
    (38, 92, 1, 2, 1, "nose"),
    (20, 92, 5, 1, 3, "skin"),
    (44, 92, 3, 2, 2, "part"),
    (54, 92, 3, 2, 2, "part"),
    (64, 92, 1, 3, 2, "hair"),
    (70, 92, 1, 3, 2, "hair"),
    (76, 92, 2, 1, 1, "brow"),
    (82, 92, 2, 1, 1, "brow"),
    (88, 92, 3, 1, 1, "lid"),
    (96, 92, 3, 1, 1, "lid"),
    (104, 92, 1, 1, 1, "pupil"),
    (108, 92, 1, 1, 1, "pupil"),
    (82, 81, 1, 2, 1, "gold"),
    (86, 81, 1, 2, 1, "gold"),
    (4, 86, 2, 1, 1, "lip"),
    (0, 67, 4, 4, 3, "hair"),
    (20, 101, 4, 1, 4, "red"),
    (36, 101, 4, 1, 4, "red"),
    (74, 0, 2, 10, 2, "red"),
    (118, 75, 2, 4, 1, "red"),
    (52, 101, 1, 10, 1, "red"),
    (28, 59, 2, 4, 3, "limb"),
    (52, 67, 2, 4, 2, "limb"),
    (0, 49, 2, 8, 2, "limb"),
    (0, 81, 2, 4, 1, "skin"),
    (60, 67, 2, 3, 3, "hand"),
    (90, 81, 1, 2, 1, "skin"),
    (22, 0, 3, 10, 4, "thigh"),
    (72, 49, 3, 6, 3, "calf"),
    (6, 81, 3, 4, 1, "skin"),
    (0, 75, 2, 4, 2, "ankle"),
    (8, 75, 3, 2, 4, "heel"),
    (94, 81, 3, 1, 2, "toe"),
    (40, 59, 2, 4, 3, "limb"),
    (22, 75, 2, 4, 2, "limb"),
    (8, 49, 2, 8, 2, "limb"),
    (14, 81, 2, 4, 1, "skin"),
    (30, 75, 2, 3, 3, "hand"),
    (104, 81, 1, 2, 1, "skin"),
    (36, 0, 3, 10, 4, "thigh"),
    (84, 49, 3, 6, 3, "calf"),
    (20, 81, 3, 4, 1, "skin"),
    (40, 75, 2, 4, 2, "ankle"),
    (48, 75, 3, 2, 4, "heel"),
    (108, 81, 3, 1, 2, "toe"),
    (0, 0, 1, 48, 1, "wood"),
    (62, 75, 2, 4, 2, "gold"),
    (10, 86, 8, 1, 1, "bronze"),
    (118, 81, 1, 2, 1, "gold"),
    (122, 81, 1, 2, 1, "gold"),
    (28, 81, 5, 4, 1, "steel"),
    (56, 81, 3, 3, 1, "steel"),
    (0, 86, 1, 2, 1, "steel"),
    (28, 86, 3, 1, 1, "steel"),
    (52, 59, 1, 6, 2, "bronze"),
    (64, 81, 2, 2, 2, "gold"),
]

# Shadow, turning plane, local colour, sun
RAMPS = {
    "skin": "793b32 9e5039 bd6745 de8959",
    "linen": "dfd3bb dfd3bb fff9e9 fffffb",
    "hair": "301b15 301b15 573020 895032",
    "red": "771827 ab2025 e33721 ff6934",
    "gold": "804421 c27a24 f5b637 fff08b",
    "wood": "352123 522a21 80412a a96031",
    "bronze": "34222b 663526 ab5d29 e89b37",
    "steel": "374248 637372 bdd0c4 fffbdb",
}
RAMPS = {k: [ImageColor.getrgb("#" + c) for c in row.split()] for k, row in RAMPS.items()}
# The upper lid overlaps the eye. Only the forward face of the tiny
# inset in each pupil is emissive, leaving the dark iris visible.
FACE = [
    "hhhhhh",
    "hssssh",
    "ssssss",
    "wPssPw",
    "ssssss",
    "ssmmss",
    "ssssss",
]
INK = dict(h="301b15", w="fff6dd", P="291813", m="984533", s="bd6745")


def paint(kind, side, x, y, w, h):
    front = side == "front"
    broad = side in ("front", "back")
    shade = {"top": 3, "bottom": 0, "front": 2, "back": 2, "east": 1, "west": 1}[side]
    if kind == "face" and front:
        mark = FACE[y][x]
        return ImageColor.getrgb("#" + INK[mark]), False
    if kind == "pupil":
        return ((255, 191, 66) if front else (41, 24, 19)), front
    if kind == "brow":
        return (84, 44, 28), False
    if kind == "lid":
        return (134, 67, 43), False
    if kind == "nose":
        return RAMPS["skin"][3 if front else 2], False
    if kind in ("limb", "thigh", "calf", "ankle"):
        if broad and x == (0 if front else w - 1) and (kind != "thigh" or y >= 2):
            shade = 3
        if kind == "limb":
            kind = "skin"
    if kind in ("face", "hand", "thigh", "lip", "calf", "ankle", "heel", "toe"):
        if kind == "lip":
            return (132, 53, 40), False
        if kind in ("heel", "toe") and (side == "bottom" or
                (side != "top" and y == h - 1 and (side == "back" or x != 1))):
            return RAMPS["gold"][2 if x else 3], False
        if kind == "ankle" and side == "back" and y >= 2 + x:
            return RAMPS["gold"][2], False
        if kind == "thigh" and y < 2 and side != "bottom":
            return RAMPS["linen"][shade], False
        if kind == "face" and y < 3:
            return RAMPS["hair"][1], False
        kind = "skin"
    if kind in ("linen", "pleat", "bodice", "fold") and broad:
        if kind == "bodice" and y < (w - x + 1) // 2:
            return RAMPS["skin"][2], False
        if kind == "fold":
            return RAMPS["linen"][[1, 3, 2][x]], False
        shade = (1, 2, 3, 2, 2, 1, 3, 2)[(x + (y // 3 if kind == "bodice" else 0)) % 8]
    if kind in ("pleat", "bodice", "fold"):
        kind = "linen"
    if kind == "part":
        return RAMPS["hair"][3 if y == 0 and x == 1 else 2 if y == 0 else 1], False
    if kind == "hair":
        if side == "top":
            shade = 1 if x == w // 2 else 2
        elif broad:
            strand = min(x, w - x - 1)
            shade = (1, 2, 3, 2, 1)[(y + strand // 2) % 5]
        elif side != "bottom":
            along = x if side == "east" else w - x - 1
            if w == 6:
                # Sweep up towards the knot, dipping just above the ear.
                shade = ((2, 1, 1, 1, 2, 3),
                         (3, 2, 2, 3, 3, 1),
                         (1, 3, 3, 1, 1, 2))[y][along]
            else:
                shade = (1, 2, 3, 1)[(y + (along + 1) // 3) % 4]
    if kind == "red" and broad:
        shade = 3 if x == 0 else 1 if x == w - 1 else 2
    if kind == "steel" and broad:
        shade = 3 if x in (0, w - 1) else 1 if x < w // 2 else 2
    if kind == "wood" and (y < 3 or 26 <= y < 33 or y >= 44):
        return RAMPS["bronze"][2 if y in (2, 26, 32, 44) else 0], False
    return RAMPS[kind][shade], False


for u, v, w, h, d, material in BOXES:
    for side, dx, dy, width, height in (
        ("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
        ("east", 0, d, d, h), ("front", d, d, w, h),
        ("west", d + w, d, d, h), ("back", d + w + d, d, w, h),
    ):
        for j in range(height):
            for i in range(width):
                colour, lit = paint(material, side, i, j, width, height)
                pos = u + dx + i, v + dy + j
                skin.putpixel(pos, colour)
                if lit:
                    glow.putpixel(pos, colour)

# Original apple. Only the fruit shines.
for u, v, rows in [
    (70, 67, ["...abbcdd...", "...babccd...", "...bbbccc...",
              "bbbbaabbaaaa", "baaaaabaabab", "bbabbbbbbabb"]),
    (88, 73, [".ee..ffff.", "eeeeffffff"]),
]:
    for y, row in enumerate(rows):
        for x, symbol in enumerate(row):
            if symbol != ".":
                rgb = ("ecb83a", "ffe07a", "8a5a14", "c48a22", "44362a", "60703a")["abcdef".index(symbol)]
                skin.putpixel((u + x, v + y), ImageColor.getrgb("#" + rgb))
glow.paste(skin.crop((70, 67, 82, 73)), (70, 67))
skin.save(DEST / "atalanta.png")
glow.save(DEST / "atalanta_glow.png")
