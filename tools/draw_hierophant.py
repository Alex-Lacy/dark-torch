"""Paint the Hierophant atlas in model order."""
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, box dimensions and surface finish
boxes = [
    (0, 0, 8, 7, 5, 'ivory'),
    (26, 0, 6, 3, 4, 'gold'),
    (46, 0, 4, 5, 1, 'gold'),
    (56, 0, 2, 2, 1, 'fire'),
    (62, 0, 6, 7, 6, 'ivory'),
    (86, 0, 4, 4, 1, 'shadow'),
    (96, 0, 1, 5, 1, 'fire'),
    (100, 0, 4, 1, 1, 'fire'),
    (110, 0, 8, 2, 7, 'gold'),
    (140, 0, 4, 3, 6, 'ivory'),
    (160, 0, 8, 12, 6, 'ash'),
    (188, 0, 4, 16, 1, 'hem'),
    (198, 0, 2, 10, 1, 'gold'),
    (204, 0, 4, 15, 1, 'hem'),
    (214, 0, 3, 5, 6, 'ivory'),
    (232, 0, 2, 2, 4, 'gold'),
    (0, 18, 4, 4, 6, 'hem'),
    (20, 18, 3, 4, 2, 'ivory'),
    (30, 18, 2, 1, 2, 'gold'),
    (38, 18, 3, 14, 7, 'hem'),
    (58, 18, 2, 10, 4, 'ivory'),
    (70, 18, 2, 6, 2, 'ash'),
    (78, 18, 3, 2, 3, 'gold'),
    (90, 18, 4, 5, 2, 'ivory'),
    (102, 18, 2, 2, 1, 'fire'),
    (108, 18, 3, 1, 2, 'gold'),
    (118, 18, 1, 3, 2, 'hem'),
    (124, 18, 1, 4, 2, 'hem'),
    (130, 18, 1, 3, 2, 'hem'),
    (136, 18, 1, 3, 2, 'ivory'),
    (142, 18, 3, 5, 6, 'ivory'),
    (160, 18, 2, 2, 4, 'gold'),
    (172, 18, 4, 4, 6, 'hem'),
    (192, 18, 3, 4, 2, 'ivory'),
    (202, 18, 2, 1, 2, 'gold'),
    (210, 18, 3, 14, 7, 'hem'),
    (230, 18, 2, 10, 4, 'ivory'),
    (242, 18, 2, 6, 2, 'ash'),
    (0, 39, 3, 2, 3, 'gold'),
    (12, 39, 4, 5, 2, 'ivory'),
    (24, 39, 2, 2, 1, 'fire'),
    (30, 39, 3, 1, 2, 'gold'),
    (40, 39, 1, 3, 2, 'hem'),
    (46, 39, 1, 4, 2, 'hem'),
    (52, 39, 1, 3, 2, 'hem'),
    (58, 39, 1, 3, 2, 'ivory'),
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
skin.save(folder / "hierophant.png")
glow.save(folder / "hierophant_glow.png")
