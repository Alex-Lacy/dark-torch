"""Draw the Pallbearer's unfolded cubes in model order."""
from pathlib import Path
from random import Random

from PIL import Image

DEST = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
BOXES = [
    ('shell', 0, 0, 14, 4, 9),
    ('rim', 47, 0, 15, 1, 10),
    ('face', 98, 0, 6, 3, 3),
    ('stem', 117, 0, 1, 2, 1),
    ('onyx', 122, 0, 1, 2, 1),
    ('shell', 0, 14, 4, 2, 2),
    ('joint', 13, 14, 2, 4, 2),
    ('toe', 22, 14, 1, 3, 1),
    ('shell', 27, 14, 4, 2, 2),
    ('joint', 40, 14, 2, 4, 2),
    ('toe', 49, 14, 1, 3, 1),
    ('shell', 54, 14, 4, 2, 2),
    ('joint', 67, 14, 2, 4, 2),
    ('toe', 76, 14, 1, 3, 1),
    ('joint', 81, 14, 2, 2, 3),
    ('shell', 92, 14, 3, 3, 3),
    ('tooth', 105, 14, 2, 1, 2),
    ('tip', 114, 14, 1, 1, 2),
    ('tooth', 0, 21, 2, 1, 2),
    ('tip', 9, 21, 1, 1, 2),
    ('stem', 16, 21, 1, 2, 1),
    ('onyx', 21, 21, 1, 2, 1),
    ('shell', 26, 21, 4, 2, 2),
    ('joint', 39, 21, 2, 4, 2),
    ('toe', 48, 21, 1, 3, 1),
    ('shell', 53, 21, 4, 2, 2),
    ('joint', 66, 21, 2, 4, 2),
    ('toe', 75, 21, 1, 3, 1),
    ('shell', 80, 21, 4, 2, 2),
    ('joint', 93, 21, 2, 4, 2),
    ('toe', 102, 21, 1, 3, 1),
    ('joint', 107, 21, 2, 2, 3),
    ('shell', 0, 28, 3, 3, 3),
    ('tooth', 13, 28, 2, 1, 2),
    ('tip', 22, 28, 1, 1, 2),
    ('tooth', 29, 28, 2, 1, 2),
    ('tip', 38, 28, 1, 1, 2),
    ('floor', 45, 28, 24, 1, 9),
    ('wood', 0, 39, 24, 5, 1),
    ('wood', 51, 39, 24, 5, 1),
    ('end', 102, 39, 1, 5, 7),
    ('brass', 119, 39, 2, 2, 2),
    ('brass', 0, 52, 2, 2, 2),
    ('strap', 9, 52, 2, 6, 1),
    ('strap', 16, 52, 2, 6, 1),
    ('end', 23, 52, 1, 5, 7),
    ('brass', 40, 52, 2, 2, 2),
    ('brass', 49, 52, 2, 2, 2),
    ('strap', 58, 52, 2, 6, 1),
    ('strap', 65, 52, 2, 6, 1),
    ('lid', 0, 65, 24, 2, 9),
    ('brass', 67, 65, 2, 2, 2),
    ('brass', 76, 65, 2, 2, 2),
    ('strap', 85, 65, 2, 2, 10),
    ('brass', 110, 65, 2, 2, 2),
    ('brass', 119, 65, 2, 2, 2),
    ('strap', 0, 78, 2, 2, 10),
    ('leaf', 25, 78, 5, 1, 1),
    ('petal', 38, 78, 3, 1, 1),
    ('petal', 47, 78, 1, 1, 3),
]
COLORS = {
    "shell": "eddbbf", "joint": "deccb1", "toe": "cbaf90", "rim": "fff0d5",
    "face": "f4e4cf", "tooth": "f6e7d0", "tip": "e2cba9", "stem": "bda686",
    "onyx": "18191f", "wood": "493535", "end": "422e2c", "floor": "302122",
    "lid": "543d39", "strap": "60464a", "brass": "be803a", "gold": "ffd160",
    "leaf": "788344", "petal": "fffaf0",
}
rng = Random(254)
skin = Image.new("RGBA", (128, 128))


def paint(kind, u, v, width, height, face):
    base = bytes.fromhex(COLORS[kind])
    for y in range(height):
        grain = rng.randrange(-6, 6)
        for x in range(width):
            light = rng.randrange(-6, 6)
            if kind in ("wood", "end", "floor", "lid"):
                if x % 5 == 0:
                    grain += rng.randrange(-3, 4)
                light += grain
                if face == "top":
                    light += (-17, 5, 0)[y % 3]
                elif y == 0:
                    light += -25 if kind != "lid" else 9
                elif y == 3:
                    light -= 12
                if x in (0, width - 1):
                    light -= 12
            elif kind == "strap":
                light += (9 if x == 0 else -8) + (8 if y == 0 else 0)
            elif kind == "brass":
                light += rng.choice([-17, 0, 6]) + (36 if y == 0 else -16)
                if face == "top":
                    light += 25
            elif kind == "onyx":
                light = 48 if y == 0 and face == "front" else -6
            else:
                if face == "bottom":
                    light -= 30
                elif face != "top" and y == height - 1:
                    light -= 18
                elif y == 0:
                    light += 9
                if kind == "face" and face == "front":
                    if (y == 1 and x in (1, 4)) or (y == 2 and x in (2, 3)):
                        light -= 66
            if kind == "petal" and width == 1 and face == "top" and y == 1:
                base = bytes.fromhex(COLORS["gold"])
            elif kind == "petal":
                base = bytes.fromhex(COLORS["petal"])
            skin.putpixel((u+x, v+y), tuple(max(0, min(255, c+light)) for c in base) + (255,))


for material, u, v, w, h, d in BOXES:
    paint(material, u+d, v, w, d, "top")
    paint(material, u+d+w, v, w, d, "bottom")
    for face, span in (("west", d), ("front", w), ("east", d), ("back", w)):
        paint(material, u, v+d, span, h, face)
        u += span

DEST.mkdir(parents=True, exist_ok=True)
skin.save(DEST / "pallbearer.png")
Image.new("RGBA", skin.size).save(DEST / "pallbearer_glow.png")
