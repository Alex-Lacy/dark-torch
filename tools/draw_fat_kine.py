from pathlib import Path
from random import Random
from PIL import Image

NAME = 'fat_kine'
LEAN = False
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)
rng = Random(41)

# Matching bones on opposite sides share one painted net.
# material, width, height, depth, u, v
nets = [
    ('hide', 20, 19, 28, 0, 0),
    ('cream', 16, 3, 24, 144, 0),
    ('shade', 16, 3, 22, 144, 27),
    ('hide', 18, 16, 4, 0, 47),
    ('pink', 10, 4, 7, 220, 27),
    ('face', 12, 12, 11, 96, 35),
    ('cream', 10, 2, 7, 44, 47),
    ('nose', 10, 6, 5, 220, 38),
    ('pink', 8, 2, 5, 142, 52),
    ('ear', 5, 3, 3, 168, 52),
    ('horn', 2, 4, 2, 184, 52),
    ('hide', 2, 13, 22, 96, 0),
    ('shade', 5, 8, 5, 232, 0),
    ('cream', 4, 5, 4, 78, 47),
    ('hoof', 5, 3, 5, 236, 49),
    ('cream', 2, 14, 2, 224, 0),
    ('horn', 4, 5, 4, 220, 49),
]

palette = dict(hide='e7e5d9', cream='fff9e6', shade='d4cfc3', pink='d89f97',
               face='f8f3df', nose='edb5a3', ear='edc0a6', hoof='63585a', horn='c69d68')
if LEAN:
    palette.update(hide='807967', cream='b3a990', shade='544f47', face='a69d82',
                   nose='554444', ear='786052', hoof='382f2c', horn='bea77b',
                   pink='ad5250', bone='dbceaa', rib='938a72', dark='422f31')


def paint(material, u, v, w, h, side):
    base = bytes.fromhex(palette[material])
    for y in range(h):
        for x in range(w):
            edge = min(x, w-1-x)
            shade = (11 if side == 'top' else -21 if side == 'base' else
                     8 - 23*y/h + (6 if y == 0 else 0))
            if x % 3 == 0:
                fleck = rng.randint(-7, 7)
            shade += fleck + rng.randint(-4, 4)
            if LEAN and material in ('hide', 'shade', 'rib', 'face'):
                shade += [9, 4, -12, -8, 0, 5, -3][(x + y//8) % 7]
                if edge == 0:
                    shade -= 9
            if material == 'hoof' and side == 'front' and x == w//2:
                shade -= 33
            if material == 'pink' and side == 'top' and edge < 1:
                shade += 32
            if material == 'ear' and y == 1:
                shade -= 43
            pixel = tuple(int(c+shade) for c in base)
            if material == 'nose' and side == 'front' and edge in (1, 2) and y in (1, 2):
                pixel = (42, 30, 30)
            if material == 'face' and side in ('front', 'left', 'right'):
                e = edge if side == 'front' else (w-1-x if side == 'left' else x)
                if LEAN:
                    if e < 4 and 2 <= y <= 6-e//3:
                        pixel = (51, 43, 37) if y == 2 else (35, 30, 28)
                    if e in (1, 2) and y == 5:
                        pixel = (255, 227, 152)
                        glow.putpixel((u+x, v+y), pixel)
                elif e in (1, 2, 3) and y == (4 if e == 2 else 5):
                    pixel = (73, 54, 45)
                elif e in (1, 2) and y == 6:
                    pixel = (245, 188, 166)
            skin.putpixel((u+x, v+y), pixel)


for mat, w, h, d, u, v in nets:
    paint(mat, u+d, v, w, d, 'top')
    paint(mat, u+d+w, v, w, d, 'base')
    paint(mat, u, v+d, d, h, 'left')
    paint(mat, u+d, v+d, w, h, 'front')
    paint(mat, u+d+w, v+d, d, h, 'right')
    paint(mat, u+2*d+w, v+d, w, h, 'back')

folder = Path('src/main/resources/assets/darktorch/textures/entity/yesod')
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / (NAME + '.png'))
glow.save(folder / (NAME + '_glow.png'))
