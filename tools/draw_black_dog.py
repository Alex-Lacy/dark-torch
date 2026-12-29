"""Draw the BlackDog skin. Box coordinates follow the model's UV layout."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(41)
colors = {
    'fur': '0c0d19 14192c 212a42 303d59 425474',
    'ruff': '101424 1b2339 2b3653 394966 53698a',
    'coal': '050610 0a0e19 101524 191f31 27324b',
    'ear': '201d35 322e4b 484362 565577 777ba1',
    'rim': '212940 303e59 415574 566e91 728bb0',
    'muzzle': '15192a 242d46 394763 4a5e7e 617899',
    'tuft': '111627 222944 35435e 495c7c 607595',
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


def shade(uv, mat, face, x, y, w, h):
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
            return '829ac2'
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
    # Keep the original strand pattern. Cool the upward planes and
    # the first row beneath them, leaving the lower coat in shadow.
    cap = face == 'top' or (face != 'base' and y == 0)
    if uv in ((40, 20), (202, 20)):
        mat = 'rim' if cap else 'fur'
    elif uv in ((30, 20), (192, 20)) and cap:
        mat = 'rim'
    elif uv == (234, 0):
        mat = 'muzzle'
    elif uv in ((48, 20), (210, 20)):
        mat = 'tuft'
    elif uv[1] == 0 and cap and mat in ('fur', 'ruff'):
        mat = 'rim'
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
                color = shade((u, v), material, side, col, row, wide, high)
                if color:
                    point = (u + left + col, v + top + row)
                    skin.putpixel(point, ImageColor.getrgb('#' + color.lstrip('!')))
                    if color.startswith('!'):
                        glow.putpixel(point, skin.getpixel(point))

skin.save(OUT / 'black_dog.png')
glow.save(OUT / 'black_dog_glow.png')
