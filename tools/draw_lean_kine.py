from pathlib import Path
from random import Random
from PIL import Image

NAME = 'lean_kine'
LEAN = True
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)
rng = Random(41)

# Matching bones on opposite sides share one painted net.
# material, width, height, depth, u, v
nets = [
    ('shade', 12, 19, 33, 0, 0),
    ('cream', 8, 5, 33, 0, 52),
    ('hide', 10, 7, 18, 72, 129),
    ('rib', 4, 3, 34, 0, 90),
    ('hide', 20, 30, 20, 90, 0),
    ('cream', 14, 6, 15, 198, 158),
    ('shade', 13, 8, 15, 198, 135),
    ('rib', 6, 4, 12, 134, 196),
    ('hide', 18, 23, 15, 182, 0),
    ('rib', 13, 5, 12, 168, 179),
    ('shade', 10, 6, 11, 92, 195),
    ('hide', 2, 23, 2, 248, 0),
    ('shade', 3, 15, 2, 48, 178),
    ('dark', 4, 9, 4, 42, 195),
    ('hide', 12, 14, 34, 90, 50),
    ('rib', 8, 4, 27, 76, 98),
    ('shade', 6, 7, 25, 182, 73),
    ('hide', 2, 6, 18, 158, 135),
    ('face', 16, 15, 15, 182, 105),
    ('cream', 13, 4, 11, 170, 196),
    ('hide', 11, 9, 13, 0, 157),
    ('nose', 14, 6, 7, 0, 197),
    ('bone', 12, 3, 4, 96, 212),
    ('rib', 10, 4, 26, 0, 127),
    ('dark', 8, 2, 21, 72, 154),
    ('shade', 11, 4, 4, 170, 211),
    ('bone', 9, 2, 2, 146, 212),
    ('pink', 5, 2, 8, 20, 210),
    ('ear', 10, 3, 5, 66, 212),
    ('shade', 6, 2, 3, 128, 212),
    ('shade', 5, 6, 5, 0, 210),
    ('horn', 4, 4, 4, 200, 211),
    ('rib', 3, 3, 3, 72, 224),
    ('rib', 4, 9, 8, 218, 179),
    ('rib', 4, 18, 3, 48, 157),
    ('rib', 4, 17, 3, 168, 159),
    ('rib', 4, 16, 3, 130, 176),
    ('rib', 4, 15, 3, 92, 177),
    ('rib', 4, 14, 3, 28, 179),
    ('rib', 8, 21, 10, 146, 98),
    ('hide', 7, 17, 8, 128, 129),
    ('cream', 5, 9, 9, 0, 179),
    ('rib', 6, 6, 6, 218, 209),
    ('shade', 4, 18, 4, 130, 154),
    ('hide', 5, 5, 5, 46, 210),
    ('hoof', 6, 5, 8, 218, 196),
    ('rib', 8, 23, 12, 182, 38),
    ('hide', 6, 11, 9, 62, 177),
    ('shade', 5, 15, 6, 146, 159),
    ('rib', 6, 6, 7, 58, 197),
    ('shade', 4, 16, 4, 182, 159),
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
            if LEAN and material == 'bone' and side == 'front':
                # Notches in the incisors and shadow along the gum line.
                if x % 3 == 0:
                    shade -= 67 if y else 40
            if LEAN and material in ('hide', 'rib') and h >= 12:
                # Pale high points, a ragged dark hem and hollow flanks.
                if y < 2 + (x//3) % 2:
                    shade += 19
                elif y > h - 4 + (x//2) % 3:
                    shade -= 18
                elif side in ('left', 'right') and edge > 1:
                    shade -= max(0, 22 - 4*abs(y - h//2 - x//5))
            if LEAN and material == 'face' and side == 'front' and edge >= 5:
                shade += 23 if y < 7 + edge//2 else 6
            pixel = tuple(int(c+shade) for c in base)
            if material == 'nose' and side == 'front' and edge in (1, 2) and y in (1, 2):
                pixel = (42, 30, 30)
            if material == 'face' and side in ('front', 'left', 'right'):
                e = edge if side == 'front' else (w-1-x if side == 'left' else x)
                if LEAN:
                    # Deep hollows that hang at the outside, and what light there is, low in them.
                    brow = 2 + (e < 2) if side == 'front' else 3
                    if e < (5 if side == 'front' else 3) and brow <= y <= 7 - (e > 3):
                        pixel = (58, 49, 42) if y == brow else (31, 26, 25)
                    if e in (1, 2) and y in (5, 6) and side == 'front':
                        pixel = (226, 216, 184) if y == 5 else (150, 141, 118)
                        glow.putpixel((u+x, v+y), tuple(c*3//4 for c in pixel))
                elif e in (1, 2, 3) and y == (5 if e == 3 else 4):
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


def rag(u, v, d, h, seed):
    """Hide that hangs loose, a sheet with no thickness. Both faces are the same sheet, so one is painted as the other's mirror."""
    tatters = Random(seed)
    ends = [h - 1 - tatters.choice((0, 1, 1, 2, 4, 6)) for _ in range(d // 2 + 1)]
    base = bytes.fromhex(palette['shade'])
    for x in range(d):
        end = ends[x // 2]
        fold = (10, 3, -9, -17, -6, 5)[(x + x // 7) % 6]
        for y in range(h):
            if y > end or 3 < y < end - 3 and tatters.random() < 0.018:
                continue
            shade = fold + 6 - 34*y//h + (9 if y == 0 else 0) - (13 if y == end else 0) + tatters.randint(-4, 4)
            pixel = tuple(max(0, int(c + shade)) for c in base)
            skin.putpixel((u + d - 1 - x, v + d + y), pixel)
            skin.putpixel((u + d + x, v + d + y), pixel)


rag(0, 200, 24, 17, 5)
rag(48, 212, 13, 21, 8)

folder = Path('src/main/resources/assets/darktorch/textures/entity/yesod')
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / (NAME + '.png'))
glow.save(folder / (NAME + '_glow.png'))
