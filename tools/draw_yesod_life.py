"""
Moondew in its bottle, and the dew lantern. The creatures have scripts of their own. Run from the repository's root.
"""
import math, random
from pathlib import Path
from PIL import Image

TEX = Path('src/main/resources/assets/darktorch/textures')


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


def apron():
    """Folded once over a string: unbleached linen, with a darned pocket."""
    im = Image.new('RGBA', (16, 16))
    edge, cloth = (92, 72, 58), [(176, 152, 120), (200, 178, 144), (220, 202, 170)]
    for y in range(3, 15):
        a, b = (5, 10) if y < 6 else (3, 12) if y < 13 else (4, 11)
        for x in range(a, b + 1):
            rim = x in (a, b) or y in (3, 14)
            fold = (x + y // 5) % 4 == 0
            c = edge if rim else cloth[0 if fold else 2 if (x + y // 5) % 4 == 2 else 1]
            im.putpixel((x, y), c + (255,))
    for x, y in ((6, 9), (7, 9), (8, 9), (9, 9), (6, 10), (9, 10), (6, 11), (9, 11), (7, 12), (8, 12)):
        im.putpixel((x, y), (112, 74, 92, 255))
    for x, y in ((4, 2), (5, 1), (6, 1), (9, 1), (10, 1), (11, 2), (2, 6), (1, 7), (1, 8), (13, 6), (14, 7), (14, 8)):
        im.putpixel((x, y), (134, 98, 82, 255))
    im.save(TEX / 'item/abyss/country_apron.png')


def favour():
    """A ribbon tied in a bow, as a knight wore one, with the Moon's light in it."""
    im = Image.new('RGBA', (16, 16))
    art = ['................', '..dd......dd....', '.dmmd....dmmd...', '.dllmd..dmllmd..', '.dlwlmddmlwlld..', '.dmllmkkmllmd...', '..dmmkwlkmmd....', '...ddklmkdd.....', '....dmkkmd......', '....dlmdlmd.....', '...dmld.dlmd....',
           '...dlmd..dlmd...', '..dmld...dmlmd..', '..dlmd....dlwd..', '..dwd......dd...', '...d............']
    hue = {'d': (66, 70, 128), 'm': (136, 148, 214), 'l': (190, 202, 248), 'w': (244, 248, 255), 'k': (92, 98, 166)}
    for y, row in enumerate(art):
        for x, k in enumerate(row):
            if k in hue:
                im.putpixel((x, y), hue[k] + (255,))
    im.save(TEX / 'item/abyss/dulcineas_favour.png')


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
apron()
favour()
lantern(False)
lantern(True)
