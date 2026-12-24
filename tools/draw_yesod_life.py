"""
Working skins for Yesod's own creatures, until their real models come: each is one 64 by 64 cloth of fur, stone or
scale that any box can be cut from. Also moondew in its bottle, and the dew lantern. Run from the repository's root.
"""
import math, random
from pathlib import Path
from PIL import Image

TEX = Path('src/main/resources/assets/darktorch/textures')
OUT = TEX / 'entity/yesod'
OUT.mkdir(parents=True, exist_ok=True)


def cloth(name, ramp, seed, grain, streak=0.0, size=64):
    """Lumps of noise in four tones, drawn out along v by the streak."""
    r = random.Random(seed)
    n = size // grain
    field = [[r.random() for _ in range(n)] for _ in range(n)]
    im = Image.new('RGBA', (size, size))
    for y in range(size):
        for x in range(size):
            u, v = x / grain, y / (grain * (1 + streak))
            iu, iv = int(u), int(v)
            fu, fv = u - iu, v - iv
            a, b, c, d = field[iv % n][iu % n], field[iv % n][(iu + 1) % n], field[(iv + 1) % n][iu % n], field[(iv + 1) % n][(iu + 1) % n]
            t = (a + (b - a) * fu) * (1 - fv) + (c + (d - c) * fu) * fv
            t = t * 0.72 + r.random() * 0.28
            im.putpixel((x, y), ramp[max(0, min(len(ramp) - 1, int(t * len(ramp))))] + (255,))
    im.save(OUT / f'{name}.png')


cloth('hermit_crab', [(48, 36, 92), (62, 48, 116), (78, 62, 140), (96, 78, 162), (118, 100, 186)], 1, 8)
cloth('moon_hare', [(176, 178, 204), (200, 202, 224), (220, 222, 240), (236, 238, 250), (250, 250, 255)], 2, 4, 1.5)
cloth('selenite', [(150, 152, 186), (178, 180, 210), (204, 206, 230), (226, 228, 244), (246, 247, 255)], 3, 8, 1)
cloth('tide_eel', [(12, 12, 24), (20, 20, 38), (30, 30, 54), (44, 44, 76), (66, 68, 108)], 4, 4)
cloth('mare', [(16, 12, 24), (26, 20, 38), (38, 28, 54), (54, 40, 74), (74, 56, 98)], 5, 4, 2)


def bottle():
    im = Image.new('RGBA', (16, 16))
    rows = {1: (6, 9, 'c'), 2: (6, 9, 'c'), 3: (6, 9, 'g'), 4: (6, 9, 'g'), 5: (5, 10, 'g'), 6: (4, 11, 'g'), 7: (3, 12, 'd'), 8: (3, 12, 'd'), 9: (3, 12, 'd'), 10: (3, 12, 'd'), 11: (3, 12, 'd'), 12: (4, 11, 'd'), 13: (5, 10, 'd')}
    for y, (a, b, kind) in rows.items():
        for x in range(a, b + 1):
            edge = x in (a, b) or y == 13
            c = {'c': (120, 92, 60), 'g': (96, 104, 140) if edge else (190, 198, 226), 'd': (92, 98, 150) if edge else [(206, 214, 255), (226, 232, 255), (246, 248, 255)][min(2, (x + 13 - y) % 5 // 2)]}[kind]
            im.putpixel((x, y), c + ((255 if edge or kind != 'g' else 120),))
    for x, y in ((5, 8), (5, 9), (6, 7)):
        im.putpixel((x, y), (255, 255, 255, 255))
    im.save(TEX / 'item/abyss/moondew.png')


def lantern(lit):
    r = random.Random(8)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            frame = x in (0, 1, 14, 15) or y in (0, 1, 14, 15) or x in (7, 8) and not 5 < y < 11
            if frame:
                c = [(70, 58, 92), (92, 76, 118), (116, 98, 144)][int(r.random() * 3)]
            elif lit:
                d = math.hypot(x - 7.5, y - 8)
                c = (255, 255, 255) if d < 2.5 else (226, 234, 255) if d < 4.5 else (180, 192, 244)
            else:
                c = [(58, 58, 88), (66, 68, 100)][(x + y) // 3 % 2]
            im.putpixel((x, y), c + (255,))
    im.save(TEX / f'block/abyss/dew_lantern{"_lit" if lit else ""}.png')


bottle()
lantern(False)
lantern(True)
