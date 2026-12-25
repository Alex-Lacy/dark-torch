"""Draw the Garden Queen's skin and emissive layer. Matching stems share UVs."""
from pathlib import Path
from random import Random

from PIL import Image

ATLAS = [
    ('bark', 0, 0, 6, 13, 6),
    ('bark', 24, 0, 5, 13, 5),
    ('bark', 44, 0, 3, 14, 3),
    ('bark', 56, 0, 2, 8, 2),
    ('bark', 64, 0, 3, 13, 3),
    ('thorn', 76, 0, 1, 7, 1),
    ('thorn', 80, 0, 1, 6, 1),
    ('bark', 84, 0, 3, 15, 3),
    ('bark', 96, 0, 2, 11, 2),
    ('thorn', 104, 0, 1, 5, 1),
    ('bark', 108, 0, 3, 18, 3),
    ('bark', 120, 0, 2, 13, 2),
    ('twig', 0, 21, 2, 9, 2),
    ('twig', 8, 21, 1, 7, 1),
    ('leaf', 12, 21, 3, 7, 3),
    ('petal', 24, 21, 3, 3, 3),
    ('trail', 36, 21, 1, 9, 1),
    ('twig', 40, 21, 2, 12, 2),
    ('graft', 48, 21, 5, 8, 5),
    ('green', 68, 21, 8, 8, 6),
    ('neck', 96, 21, 3, 6, 3),
    ('seed', 108, 21, 3, 4, 2),
    ('shade', 0, 35, 8, 9, 7),
    ('face', 30, 35, 7, 8, 2),
    ('leaf', 48, 35, 9, 4, 8),
    ('leaf', 82, 35, 8, 14, 4),
    ('trail', 106, 35, 4, 11, 2),
    ('leaf', 118, 35, 2, 11, 3),
    ('trail', 0, 53, 1, 7, 1),
    ('green', 4, 53, 2, 9, 2),
    ('petal', 12, 53, 4, 4, 4),
    ('gold', 28, 53, 2, 2, 1),
    ('leaf', 34, 53, 3, 8, 4),
    ('leaf', 48, 53, 2, 8, 2),
    ('leaf', 56, 53, 4, 10, 6),
    ('green', 76, 53, 3, 10, 3),
    ('neck', 88, 53, 2, 9, 2),
    ('ivory', 96, 53, 3, 4, 1),
    ('ivory', 104, 53, 1, 3, 1),
    ('ivory', 108, 53, 1, 2, 1),
    ('petal', 0, 69, 5, 5, 4),
    ('gold', 18, 69, 3, 2, 1),
    ('fruit', 26, 69, 4, 4, 4),
    ('gold', 42, 69, 2, 1, 2),
]

BARK = "211f22 383334 504849 70665d 988777 bbb19a"
LEAF = "071f24 093535 105047 247355 58954c a6c857"
RED = "580f26 901633 c32737 f04332 ff7742 ffc063"
BONE = "433634 726351 a48d69 cbb787 e7d399 fff2c6"
colors = {
    'bark': BARK, 'thorn': BARK, 'twig': LEAF, 'leaf': LEAF,
    'graft': LEAF, 'green': LEAF, 'neck': BONE, 'ivory': BONE,
    'petal': RED, 'fruit': RED, 'seed': RED, 'gold': RED,
    'shade': LEAF, 'face': BONE, 'trail': LEAF,
}
# Eyes lowered but not shut, and moss creeping in from the side of her that is somewhere else. Digits are bone, letters below.
mask = [
    "g2344mg",
    "245444m",
    "234432m",
    "300400g",
    "2LL3LLm",
    "244343m",
    "m2rrr2g",
    "gm232gg",
]
marks = {'g': (LEAF, 1), 'm': (LEAF, 2), 'L': (BONE, 5), 'r': (RED, 1)}
rng = Random(171)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)


def paint(kind, u, v, width, height, front=False):
    for x in range(width):
        grain = rng.choice([-1, 0, 0, 1])
        for y in range(height):
            lit = False
            palette = colors[kind]
            if rng.random() < .24:
                grain = rng.choice([-1, 0, 0, 1])
            tone = 2 + grain + (x == 0) + (y == 0) - (y == height - 1)
            if kind == 'graft' and y > 3 + (x % 3):
                palette = BARK
            if kind in ('leaf', 'trail'):
                vein = (y + abs(x - width // 2) + x // 4) % 4
                tone = [1, 2, 4, 3][vein] + grain - y * 2 // height
                lit = kind == 'trail' and y == height - 1
                if lit:
                    palette, tone = RED, 5
            if kind == 'shade':
                tone = min(tone, 1)
            if kind == 'face' and front:
                mark = mask[y][x]
                palette, tone = marks[mark] if mark in marks else (BONE, int(mark))
                lit = mark == 'L'
            if kind in ('petal', 'fruit', 'seed'):
                tone = 3 + grain - 2 * y // height + (x == 1 and y == 1)
                lit = tone >= 4 or (kind == 'seed' and x == 1)
            if kind == 'gold':
                tone, lit = rng.choice([4, 5, 5]), True
            pixel = bytes.fromhex(palette.split()[max(0, min(5, tone))])
            point = (u + x, v + y)
            skin.putpixel(point, tuple(pixel))
            if lit:
                glow.putpixel(point, tuple(pixel))


for material, x0, y0, w, h, d in ATLAS:
    paint(material, x0 + d, y0, w, d)
    paint(material, x0 + d + w, y0, w, d)
    for side, span in enumerate((d, w, d, w)):
        paint(material, x0, y0 + d, span, h, side == 1)
        x0 += span

folder = Path("src/main/resources/assets/darktorch/textures/entity/netzach")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "garden_queen.png")
glow.save(folder / "garden_queen_glow.png")
