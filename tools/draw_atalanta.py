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
    (40, 81, 6, 2, 2, "hair"),
    (78, 81, 1, 1, 1, "nose"),
    (0, 59, 7, 1, 7, "red"),
    (46, 67, 1, 4, 2, "hair"),
    (82, 81, 1, 2, 1, "gold"),
    (102, 75, 1, 3, 2, "hair"),
    (86, 81, 1, 2, 1, "gold"),
    (4, 86, 2, 1, 1, "lip"),
    (0, 67, 4, 4, 3, "hair"),
    (108, 75, 3, 3, 2, "red"),
    (74, 0, 3, 10, 2, "red"),
    (118, 75, 2, 4, 1, "red"),
    (68, 49, 1, 8, 1, "red"),
    (28, 59, 3, 5, 3, "skin"),
    (52, 67, 2, 4, 2, "skin"),
    (0, 49, 2, 8, 2, "skin"),
    (0, 81, 2, 4, 1, "skin"),
    (60, 67, 2, 3, 3, "hand"),
    (90, 81, 1, 2, 1, "skin"),
    (22, 0, 3, 10, 4, "thigh"),
    (72, 49, 3, 6, 3, "calf"),
    (6, 81, 3, 4, 1, "skin"),
    (0, 75, 2, 4, 2, "ankle"),
    (8, 75, 3, 2, 4, "heel"),
    (94, 81, 3, 1, 2, "toe"),
    (40, 59, 3, 5, 3, "skin"),
    (22, 75, 2, 4, 2, "skin"),
    (8, 49, 2, 8, 2, "skin"),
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
    "linen": "987355 c5a67a eed6a7 fff4d1",
    "hair": "1c1419 2d1920 482529 713831",
    "red": "771827 ab2025 e33721 ff6934",
    "gold": "804421 c27a24 f5b637 fff08b",
    "wood": "352123 522a21 80412a a96031",
    "bronze": "34222b 663526 ab5d29 e89b37",
    "steel": "374248 637372 bdd0c4 fffbdb",
}
RAMPS = {k: [ImageColor.getrgb("#" + c) for c in row.split()] for k, row in RAMPS.items()}
FACE = [
    "hhhhhh",
    "hsssSh",
    "Hhsshh",
    "wGssGw",
    "rssssr",
    "ssrrss",
    "rSSSSr",
]
INK = dict(h="21141a", H="4f2521", w="ffdeae", G="ffba38",
           s="bd6745", S="d67d52", r="974333")


def paint(kind, side, x, y, w, h):
    front = side == "front"
    broad = side in ("front", "back")
    shade = {"top": 3, "bottom": 0, "front": 2, "back": 2, "east": 1, "west": 1}[side]
    if kind == "face" and front:
        mark = FACE[y][x]
        return ImageColor.getrgb("#" + INK[mark]), mark == "G"
    if kind in ("face", "hand", "thigh", "nose", "lip", "calf", "ankle", "heel", "toe"):
        if kind == "lip":
            return (108, 40, 34), False
        if kind in ("heel", "toe") and (side == "bottom" or
                (side != "top" and y == h - 1 and (side == "back" or x != 1))):
            return RAMPS["gold"][2 if x else 3], side == "back" and x == 1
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
    if kind == "hair" and broad:
        shade = 2 if (x + y // 2) % 4 < 2 else 1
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
