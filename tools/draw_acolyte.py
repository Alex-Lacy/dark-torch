"""Paint the Acolyte atlas in model order."""
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, box dimensions and surface finish
boxes = [
    (0, 0, 6, 9, 4, 'ash'),
    (20, 0, 7, 2, 5, 'gold'),
    (44, 0, 8, 4, 6, 'hem'),
    (72, 0, 3, 3, 1, 'gold'),
    (80, 0, 1, 1, 1, 'fire'),
    (84, 0, 4, 5, 1, 'hem'),
    (94, 0, 8, 7, 7, 'shadow'),
    (124, 0, 10, 2, 10, 'hem'),
    (164, 0, 6, 2, 8, 'ivory'),
    (192, 0, 8, 6, 2, 'ivory'),
    (212, 0, 2, 1, 1, 'fire'),
    (218, 0, 2, 1, 1, 'fire'),
    (224, 0, 2, 2, 1, 'gold'),
    (230, 0, 4, 3, 4, 'ivory'),
    (246, 0, 2, 3, 2, 'hem'),
    (0, 14, 8, 11, 1, 'hem'),
    (18, 14, 4, 15, 1, 'hem'),
    (28, 14, 2, 6, 10, 'ivory'),
    (52, 14, 3, 2, 8, 'hem'),
    (74, 14, 3, 4, 5, 'hem'),
    (90, 14, 3, 6, 3, 'ivory'),
    (102, 14, 2, 4, 2, 'ash'),
    (110, 14, 3, 2, 3, 'gold'),
    (122, 14, 3, 2, 4, 'ivory'),
    (136, 14, 2, 6, 10, 'ivory'),
    (160, 14, 3, 2, 8, 'hem'),
    (182, 14, 3, 4, 5, 'hem'),
    (198, 14, 3, 6, 3, 'ivory'),
    (210, 14, 2, 4, 2, 'ash'),
    (218, 14, 3, 2, 3, 'gold'),
    (230, 14, 3, 2, 4, 'ivory'),
    (244, 14, 2, 8, 2, 'ivory'),
    (0, 30, 3, 1, 3, 'gold'),
    (12, 30, 3, 4, 3, 'hem'),
    (24, 30, 2, 5, 2, 'ash'),
    (32, 30, 2, 10, 2, 'ivory'),
    (40, 30, 3, 1, 3, 'gold'),
    (52, 30, 3, 3, 2, 'hem'),
    (62, 30, 2, 2, 2, 'ash'),
    (70, 30, 3, 3, 3, 'ivory'),
    (82, 30, 2, 4, 1, 'gold'),
    (88, 30, 2, 6, 2, 'hem'),
    (96, 30, 3, 2, 3, 'gold'),
    (108, 30, 1, 5, 2, 'ivory'),
    (114, 30, 2, 1, 2, 'fire'),
    (122, 30, 2, 6, 2, 'hem'),
    (130, 30, 3, 2, 3, 'gold'),
    (142, 30, 1, 5, 2, 'ivory'),
    (148, 30, 2, 1, 2, 'fire'),
    (156, 30, 1, 12, 1, 'cord'),
    (160, 30, 1, 12, 1, 'cord'),
]

skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(614)


def paint(x, y, colour, lit=False):
    skin.putpixel((x, y), colour)
    if lit:
        glow.putpixel((x, y), colour)


def face(u, v, w, h, finish):
    seam = rng.randrange(w)
    for y in range(h):
        seam += rng.choice([-1, 0, 0, 1])
        for x in range(w):
            edge = x == 0 or x == w - 1
            shade = rng.choice([-6, -2, 0, 0, 3, 5]) - 12 * edge
            shade += 9 if y == 0 else -19 if y == h - 1 else 0
            base = (228, 221, 203)
            if finish == "shadow":
                base = (53, 49, 43)
            elif finish == "ash":
                base = (157, 153, 144)
            elif finish == "cord":
                base = (255, 221, 141)
            paint(u+x, v+y, tuple(c+shade for c in base))
            crack = finish in ("ivory", "hem", "ash") and h >= 4 and x == seam
            trim = finish == "hem" and y == h-2
            if finish in ("gold", "fire") or trim or crack:
                lit = crack or finish == "fire"
                gold = (243, 175, 42) if lit else (181, 114, 26)
                if y == 0 or (x+y) % 4 == 1:
                    gold = (255, 235, 151) if lit else (252, 201, 76)
                paint(u+x, v+y, gold, lit)


for u, v, w, h, d, material in boxes:
    face(u+d, v, w, d, material)
    face(u+d+w, v, w, d, material)
    for width in (d, w, d, w):
        face(u, v+d, width, h, material)
        u += width

folder = Path("src/main/resources/assets/darktorch/textures/entity/tiferet")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "acolyte.png")
glow.save(folder / "acolyte_glow.png")
