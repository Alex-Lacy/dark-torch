"""Paint the sentry's limestone, tarnished bow and inset lamp."""
from pathlib import Path
from random import Random
from PIL import Image

skin = Image.new('RGBA', (128, 128))
glow = Image.new('RGBA', skin.size)
rng = Random(249)
# UV origin, width, height, depth and finish
tiles = [
    (0, 0, 14, 3, 12, 'base'),
    (52, 0, 12, 2, 10, 'rim'),
    (0, 15, 10, 9, 8, 'block'),
    (36, 15, 6, 9, 1, 'panel'),
    (50, 15, 10, 7, 8, 'panel'),
    (0, 32, 12, 3, 10, 'rim'),
    (44, 32, 14, 3, 10, 'stone'),
    (92, 32, 8, 1, 8, 'dark'),
    (0, 45, 8, 5, 8, 'eye'),
    (32, 45, 10, 2, 10, 'rim'),
    (72, 45, 6, 2, 6, 'stone'),
    (96, 45, 2, 5, 8, 'stone'),
    (0, 58, 4, 4, 10, 'block'),
    (28, 58, 4, 5, 3, 'rim'),
    (42, 58, 5, 4, 3, 'stone'),
    (58, 58, 2, 10, 2, 'wood'),
    (66, 58, 2, 7, 2, 'wood'),
    (74, 58, 2, 4, 2, 'gold'),
    (82, 58, 1, 13, 1, 'cord'),
    (86, 58, 3, 3, 3, 'stone'),
    (98, 58, 4, 4, 9, 'block'),
    (0, 72, 5, 5, 3, 'rim'),
    (16, 72, 4, 3, 9, 'stone'),
    (42, 72, 1, 1, 1, 'stone'),
]
colors = dict(base='676961', rim='bdb59d', block='838577', stone='a5a591',
              eye='4b504b', panel='737769', dark='353b38', wood='503728',
              gold='b47c38', cord='dbbf83')
for u, v, w, h, d, kind in tiles:
    for x0, y0, a, b in [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
                         (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]:
        for y in range(b):
            for x in range(a):
                px = u+x0+x, v+y0+y
                n = rng.choice([-12, -6, 0, 0, 4, 10])
                if b > 1:
                    n += 22 if y == 0 else -25 if y == b-1 else 0
                if kind == 'panel' and x % 3 == 0:
                    n -= 23
                if kind == 'block' and (y == 4 or x == (2 if y < 4 else 7)):
                    n -= 26
                if kind == 'stone' and x == (y//2+1) and b >= 5:
                    n -= 37
                color = bytes.fromhex(colors[kind])
                if kind in ('stone', 'base', 'rim') and y > b-4 and rng.random() < .14:
                    color = (106, 113, 69)
                skin.putpixel(px, tuple(c+n for c in color))
                if kind == 'eye' and x0 == d and y0 == d and x in (3, 4) and 2 <= y <= 4:
                    light = (255, 232, 139) if y == 3 else (240, 146, 42)
                    skin.putpixel(px, light)
                    glow.putpixel(px, light)

folder = Path('src/main/resources/assets/darktorch/textures/entity/relic')
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder/'stone_archer.png')
glow.save(folder/'stone_archer_glow.png')
