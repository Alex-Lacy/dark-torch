"""Paint the Accuser's atlas. Identical fittings reuse the same UVs."""
from pathlib import Path
from random import Random

from PIL import Image

# Material, atlas origin, width, height, depth
BOXES = [
    ('black', 0, 0, 10, 9, 6),
    ('gold', 33, 0, 14, 2, 7),
    ('red', 76, 0, 8, 5, 5),
    ('gold', 103, 0, 9, 2, 6),
    ('black', 134, 0, 4, 4, 4),
    ('bib', 151, 0, 6, 10, 1),
    ('wax', 166, 0, 4, 4, 1),
    ('spine', 177, 0, 4, 15, 2),
    ('page', 190, 0, 6, 12, 1),
    ('gold', 205, 0, 7, 1, 2),
    ('red', 224, 0, 4, 9, 3),
    ('gold', 0, 18, 5, 2, 6),
    ('coat', 23, 18, 6, 24, 4),
    ('page', 44, 18, 4, 19, 1),
    ('page', 55, 18, 4, 26, 1),
    ('gold', 66, 18, 5, 5, 5),
    ('black', 87, 18, 3, 16, 3),
    ('red', 100, 18, 4, 7, 4),
    ('gold', 117, 18, 5, 2, 5),
    ('gold', 138, 18, 5, 3, 2),
    ('black', 153, 18, 2, 2, 3),
    ('gold', 164, 18, 2, 2, 7),
    ('teeth', 183, 18, 1, 1, 2),
    ('bib', 190, 18, 4, 18, 1),
    ('gold', 201, 18, 3, 3, 2),
    ('black', 212, 18, 1, 4, 1),
    ('black', 217, 18, 8, 9, 7),
    ('gold', 0, 47, 9, 2, 8),
    ('mask', 35, 47, 9, 6, 2),
    ('brow', 58, 47, 10, 2, 2),
    ('teeth', 83, 47, 7, 1, 2),
    ('spine', 102, 47, 4, 10, 4),
    ('gold', 119, 47, 6, 2, 5),
    ('teeth', 142, 47, 5, 1, 1),
    ('black', 155, 47, 4, 2, 3),
    ('gold', 170, 47, 22, 2, 2),
    ('roll', 0, 62, 18, 4, 4),
    ('red', 45, 62, 1, 5, 1),
    ('wax', 50, 62, 4, 4, 2),
    ('red', 63, 62, 1, 9, 1),
    ('roll', 68, 62, 19, 3, 3),
    ('text0', 113, 62, 16, 7, 1),
    ('text1', 148, 62, 16, 7, 1),
    ('text2', 183, 62, 16, 7, 1),
    ('text3', 218, 62, 16, 7, 1),
    ('roll', 0, 73, 18, 3, 3),
    ('ember', 43, 73, 15, 2, 1),
    ('black', 76, 73, 2, 45, 2),
    ('gold', 85, 73, 3, 3, 3),
    ('gold', 98, 73, 4, 3, 4),
    ('red', 115, 73, 3, 15, 3),
    ('brand', 128, 73, 11, 11, 4),
    ('gold', 159, 73, 6, 2, 3),
]

skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(425)
palettes = {
    "black": "141319 242127 333036 464046 65544b",
    "gold": "53291c 905126 bd7835 e6ad55 ffe39a",
    "red": "350f17 5c1319 83201c b43323 e05b2d",
    "paper": "8d4925 be8242 e2b768 f6d88c fff1bb",
}
palettes = {k: v.split() for k, v in palettes.items()}


def pixel(mat, x, y, w, h, face):
    side = min(x, w - x - 1)
    edge = min(side, y, h - y - 1)
    lit = False
    tone = rng.choice([1, 2, 2, 2, 3])
    base = mat
    if mat in ("black", "gold", "red"):
        if y == 0:
            tone = 4 if x % 4 else 3
        elif y == h - 1:
            tone = 0
        elif side == 0:
            tone = 1 if x else 3
        if mat == "red" and h > 5 and y % 4 == 1:
            tone = 0
    elif mat in ("bib", "coat", "spine"):
        base = "black"
        if not side or y in (1, h - 2):
            base = "gold"
        elif y % 5 == side or mat == "spine" and y % 3 == 0:
            base = "red"
            tone = 4
        elif mat == "coat":
            tone = (x % 3) + 1
    elif mat == "ember":
        return ("ff6310" if y or x % 3 else "ffff95"), True
    elif mat == "wax":
        return ("ffac43" if edge else "e22113" if side else "a30b12"), True
    elif mat == "brand":
        if face in (1, 3) and edge:
            if (x - 1) % 3 == 2 or (y - 1) % 3 == 2:
                return "822311", False
            return ("ffffcf" if 4 <= x <= 5 or 4 <= y <= 5 else "ff8120"), True
        base = "black" if edge else "gold"
    elif mat == "teeth":
        return ("ff6416" if x % 2 else "fff79d"), True
    elif mat == "mask":
        if face == 1 and y == 3 and side:
            return ("fffcd0" if side == 3 else "ff8412"), True
        if face == 1 and y == 4 and side == 3:
            return "ffb221", True
        base = "black" if side else "gold"
        tone = 0 if side else 2
    elif mat == "brow":
        base = "gold" if y == 0 else "black"
    else:
        base = "paper"
        if mat == "roll":
            if side in (0, 3):
                base = "red"
            elif side == 1:
                base = "gold"
            elif y == h - 1:
                tone = 0
        elif not side:
            tone = 1
        elif mat.startswith("text"):
            row = int(mat[-1]) * 7 + y
            if side == 1 or row in (1, 26):
                base = "red"
            elif row in (3, 4, 5) and abs(x - 7) <= 5 - abs(row - 4) * 3:
                base = "red"
            elif 21 <= row <= 24 and 9 <= x <= 12:
                base = "red"
                tone = 4 if x in (10, 11) else 2
            elif row % 2 and 6 < row < 23 and side > 2 and rng.random() < .78:
                return "623221", False
        elif y % 3 == 0:
            tone = 0
    return palettes[base][tone], lit


for material, u, v, width, height, depth in BOXES:
    faces = [(0, depth, depth, height), (depth, depth, width, height),
             (depth + width, depth, depth, height),
             (2 * depth + width, depth, width, height),
             (depth, 0, width, depth), (depth + width, 0, width, depth)]
    for index, (dx, dy, fw, fh) in enumerate(faces):
        for j in range(fh):
            for i in range(fw):
                color, hot = pixel(material, i, j, fw, fh, index)
                point = u + dx + i, v + dy + j
                rgba = (*bytes.fromhex(color), 255)
                skin.putpixel(point, rgba)
                if hot:
                    glow.putpixel(point, rgba)

folder = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
skin.save(folder / "accuser.png")
glow.save(folder / "accuser_glow.png")
