"""Paint the cube nets in model UV order. Matching timbers or masonry reuse a net."""
from pathlib import Path
from random import Random
from PIL import Image

path = Path('src/main/resources/assets/darktorch/textures/entity/yesod/roof_boat.png')
skin = Image.new('RGBA', (128, 128))
glow = Image.new('RGBA', skin.size)
rng = Random(267)
nets = [
    (0, 0, 16, 2, 36, 'floor'),
    (0, 38, 10, 1, 8, 'slate'),
    (68, 0, 2, 9, 8, 'birch'),
    (14, 23, 3, 1, 8, 'rail'),
    (28, 38, 18, 2, 5, 'seat'),
    (58, 46, 11, 2, 4, 'floor'),
    (68, 22, 12, 9, 2, 'birch'),
    (68, 39, 13, 1, 6, 'seat'),
    (30, 45, 8, 1, 6, 'twig'),
    (0, 32, 8, 2, 2, 'twig'),
    (93, 4, 2, 2, 3, 'twig'),
    (68, 0, 2, 3, 2, 'egg'),
    (116, 0, 3, 3, 3, 'rail'),
    (78, 7, 1, 5, 10, 'birch'),
    (116, 6, 4, 3, 2, 'tar'),
    (80, 0, 4, 3, 4, 'rope'),
    (22, 0, 2, 10, 2, 'rope'),
    (80, 0, 1, 3, 1, 'rope'),
    (30, 0, 1, 4, 1, 'rope'),
    (104, 0, 4, 36, 2, 'tar'),
    (108, 30, 2, 30, 8, 'birch'),
    (0, 0, 3, 30, 1, 'rail'),
    (16, 0, 2, 29, 1, 'tar'),
    (8, 0, 2, 29, 2, 'seat'),
]
palettes = {
    'birch': '514840 817358 a89975 cbbb94 decfa9 f6edcf',
    'seat': '594538 937553 b79a6b d7bf8c e7d8ac f9edcb',
    'rail': '544330 987953 c6ab7c dfcd9e f2e4bb fff5d8',
    'floor': '40392f 655944 86785a a39470 b6a883 daccaa',
    'tar': '21262b 303537 404742 556055 767863 989372',
    'slate': '1c2737 29354b 374960 50667e 708598 98abb9',
    'rope': '573327 744328 965c32 c38348 e3b86e f9d992',
    'twig': '39251a 62331b 925023 b27132 d59946 f6ca70',
    'egg': '467073 739799 9ec5bf c7e4d9 e7f5de fffce6',
    'stone': '535e73 75869a 98aab9 b9cad2 d9e5e6 f4fbf6',
    'flute': '46576d 61768b 8197aa a4bac7 baced7 e1eff2',
    'band': '354658 59697c 8a9eaf aebdc3 d6b771 f7de95',
    'moss': '1c493e 396643 6c9250 92a869 b0c3aa d8e1cf',
    'pool': '14342e 225347 376f56 608853 84a668 bfd7ae',
    'lip': '1c463a 307053 569759 89b665 a9c981 d6eab4',
    'water': '135873 197993 259fae 48c2c7 8fe5dc e1ffed',
    'stream': '155975 288aa1 43adbf 64d3d3 99f5e3 ebfff2',
    'drop': '278599 479fab 77cecd 97ebe3 b6fff0 ffffff',
    'ring': '69c9ce 8edbd7 b3efe2 d6ffeb edfffa ffffff',
}

for u, v, w, h, d, mat in nets:
    colors = palettes[mat].split()
    for side, (ox, oy, width, height) in enumerate([
        (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
        (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
    ]):
        for y in range(height):
            for x in range(width):
                a, b = (x, y) if width >= height else (y, x)
                edge = min(x, y, width-1-x, height-1-y)
                grain = rng.choice([-1, 0, 0, 0, 1])
                value = 3 + grain
                if mat in ('birch', 'floor', 'rail', 'seat', 'tar'):
                    value += ((a//5 + b*7 + b*b) % 5 == 1) - (b % 4 == 3)*2
                    if b == 0:
                        value += 1
                    if a in (1, max(width, height)-2) and b % 4 == 2:
                        value = 0
                    if mat == 'birch' and b > 5 and rng.random() < .48:
                        colors = palettes['tar'].split()
                    else:
                        colors = palettes[mat].split()
                elif mat == 'twig':
                    value = (a//3+b*3+rng.randrange(2)) % 6
                elif mat == 'rope':
                    value = (x+y) % 3 * 2 + grain
                elif mat == 'flute':
                    value = [1, 3, 4, 3, 2, 1][x % 6] + grain
                    if y in (0, height-1):
                        value -= 1
                elif mat == 'band':
                    value = 4 + grain if y == 0 or height > 4 and y % 6 == 1 else 1
                elif mat in ('stone', 'slate'):
                    value += (y == 0) - (y == height-1) - (x//3 == y//2)
                elif mat in ('moss', 'lip', 'pool'):
                    value += (x*7 + y//3) % 3 - 1 - (mat == 'pool')
                elif mat == 'ring':
                    if side or not 15 < (x-4.5)**2+(y-4.5)**2 < 25:
                        continue
                elif mat == 'water':
                    value += (edge == 0) - (y % 3 == 1)
                elif mat == 'stream':
                    value += x % 3 - 1
                pt = u+ox+x, v+oy+y
                color = '#' + colors[max(0, min(5, value))]
                skin.putpixel(pt, tuple(bytes.fromhex(color[1:])))
                if mat in ('ring', 'drop') or mat in ('stream', 'water') and value >= 5:
                    glow.putpixel(pt, skin.getpixel(pt))

path.parent.mkdir(exist_ok=True, parents=True)
skin.save(path)
glow.save(path.with_stem(path.stem + '_glow'))
