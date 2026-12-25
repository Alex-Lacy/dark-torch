"""Draw the BlackDog skin. Box coordinates follow the model's UV layout."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(41)
colors = {
    'fur': '0b1015 171e24 202831 2b3741 38454e',
    'ruff': '121a20 1c262e 28333b 344149 42505a',
    'coal': '06090e 10171c 141c23 1b252e 273540',
    'ear': '151519 291f20 372b29 463932 57483c',
}
boxes = [
    ('fur', 0, 0, 9, 9, 11),  # body
    ('fur', 40, 0, 7, 7, 8),  # body
    ('fur', 70, 0, 8, 8, 6),  # body
    ('ruff', 98, 0, 10, 11, 7),  # body
    ('ruff', 132, 0, 6, 4, 5),  # body
    ('ruff', 154, 0, 7, 9, 8),  # neck
    ('fur', 184, 0, 6, 7, 3),  # neck
    ('face', 202, 0, 8, 8, 8),  # head
    ('fur', 234, 0, 5, 4, 6),  # head
    ('coal', 0, 20, 4, 2, 2),  # head
    ('coal', 12, 20, 4, 1, 5),  # head
    ('ear', 30, 20, 3, 5, 2),  # rightEar
    ('coal', 40, 20, 2, 2, 2),  # rightEar
    ('ruff', 48, 20, 2, 5, 4),  # rightTuft
    ('fur', 60, 20, 4, 8, 5),  # rightFore
    ('fur', 78, 20, 3, 4, 4),  # rightFore
    ('coal', 92, 20, 2, 7, 2),  # rightForeShin
    ('fur', 100, 20, 3, 3, 3),  # rightForeShin
    ('coal', 112, 20, 3, 2, 4),  # rightForePaw
    ('fur', 126, 20, 4, 8, 5),  # rightHind
    ('fur', 144, 20, 3, 4, 4),  # rightHind
    ('coal', 158, 20, 2, 7, 2),  # rightHindShin
    ('fur', 166, 20, 3, 3, 3),  # rightHindShin
    ('coal', 178, 20, 3, 2, 4),  # rightHindPaw
    ('ear', 192, 20, 3, 5, 2),  # leftEar
    ('coal', 202, 20, 2, 2, 2),  # leftEar
    ('ruff', 210, 20, 2, 5, 4),  # leftTuft
    ('fur', 222, 20, 4, 8, 5),  # leftFore
    ('fur', 240, 20, 3, 4, 4),  # leftFore
    ('coal', 0, 33, 2, 7, 2),  # leftForeShin
    ('fur', 8, 33, 3, 3, 3),  # leftForeShin
    ('coal', 20, 33, 3, 2, 4),  # leftForePaw
    ('fur', 34, 33, 4, 8, 5),  # leftHind
    ('fur', 52, 33, 3, 4, 4),  # leftHind
    ('coal', 66, 33, 2, 7, 2),  # leftHindShin
    ('fur', 74, 33, 3, 3, 3),  # leftHindShin
    ('coal', 86, 33, 3, 2, 4),  # leftHindPaw
    ('fur', 100, 33, 3, 9, 3),  # tail
    ('fur', 112, 33, 4, 7, 4),  # brush
    ('coal', 128, 33, 3, 3, 3),  # brush
]


def shade(mat, face, x, y, w, h):
    tone = (1 if face == 'top' else -1 if face == 'base' else 0)
    if y == 0:
        tone += 1
    elif y == h - 1:
        tone -= 1
    tone += rng.choice([-1, 0, 0, 0, 1])
    if mat == 'ear' and (face != 'front' or x != 1 or y == 0):
        mat = 'coal'
    if mat == 'face' and face == 'front':
        if x in (1, 2, 5, 6) and y == 3:
            return '!fff4bd' if x in (2, 5) else '!ffac48'
        if y == 2 and x in (1, 6):
            return '536067'
        if y in (2, 3, 4) and x not in (3, 4):
            mat = 'coal'
    if mat == 'face':
        mat = 'fur'
    if mat in ('fur', 'ruff') and h >= 5:
        if y >= h - 2 - (x * 7 % 3):
            tone -= 1
        elif (x + y // 3) % 4 == 1:
            tone += 1
    if mat == 'coal' and face == 'front' and w == 3 and h == 2 and y == 1:
        tone = 2 if x != 1 else -2
    return colors[mat].split()[max(0, min(4, 2 + tone))]


for material, u, v, width, height, depth in boxes:
    for side, left, top, wide, high in [
        ('top', depth, 0, width, depth),
        ('base', depth + width, 0, width, depth),
        ('right', 0, depth, depth, height),
        ('front', depth, depth, width, height),
        ('left', depth + width, depth, depth, height),
        ('back', 2 * depth + width, depth, width, height),
    ]:
        for row in range(high):
            for col in range(wide):
                color = shade(material, side, col, row, wide, high)
                if color:
                    point = (u + left + col, v + top + row)
                    skin.putpixel(point, ImageColor.getrgb('#' + color.lstrip('!')))
                    if color.startswith('!'):
                        glow.putpixel(point, skin.getpixel(point))

skin.save(OUT / 'black_dog.png')
glow.save(OUT / 'black_dog_glow.png')
