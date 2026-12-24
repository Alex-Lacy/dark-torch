"""
Draws Binah's shrouded dead: the zombie tied up in its winding sheet, the drowned sailor sewn into his canvas, the
skeleton in what is left of a cowl, and the Shroud that has nobody in it. Run from the repository root.
The boxes are the ones in client/abyss/ShroudedModels.java.
"""
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/entity/binah')
LINEN = [(20, 21, 24), (42, 43, 45), (72, 73, 72), (108, 108, 102), (146, 143, 133), (182, 178, 163), (212, 207, 191)]
CANVAS = [(17, 20, 21), (36, 41, 39), (63, 67, 59), (96, 95, 80), (130, 124, 101), (160, 151, 122), (186, 175, 143)]
FLESH = [(6, 7, 9), (12, 14, 17), (20, 23, 28), (31, 36, 42), (46, 53, 60)]
BONE = [(14, 15, 17), (32, 33, 34), (57, 57, 54), (88, 86, 78), (120, 116, 103), (150, 144, 126)]
ROPE = [(33, 25, 19), (62, 48, 33), (94, 74, 49), (124, 101, 68)]
WEED = [(12, 22, 20), (20, 38, 31), (33, 58, 43)]


class Skin:
    def __init__(self, size, seed):
        self.im, self.r = Image.new('RGBA', size), random.Random(seed)

    def face(self, box, name):
        """Where one side of a box sits on the sheet: x, y, width, height."""
        u, v, w, h, d = box
        return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
                'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[name]

    def sides(self, box):
        return [(n, self.face(box, n)) for n in ('right', 'front', 'left', 'back')]

    def put(self, x, y, c):
        self.im.putpixel((x, y), (*c, 255))

    def clear(self, x, y):
        self.im.putpixel((x, y), (0, 0, 0, 0))

    def cloth(self, box, ramp, light=4.2, wet=1.6, torn=0, bands=0, folds=1.1):
        """Cloth round a box: long folds that carry on over its corners, darker where it's wet lower down, with a torn hem."""
        u, v, w, h, d = box
        r, around = self.r, 2 * (w + d)
        a, b, c = (r.random() * 7 for _ in range(3))
        hem = [max(0, round(torn * (0.5 + 0.5 * math.sin(i * 0.9 + a)) * r.uniform(0.5, 1.2))) for i in range(around)]
        for i in range(around):
            for y in range(h):
                X, Y = u + i, v + d + y
                if y >= h - hem[i]:
                    self.clear(X, Y)
                    continue
                s = math.sin(i * 1.05 + a + 0.9 * math.sin(y * 0.31 + b)) + 0.5 * math.sin(i * 2.3 + c + y * 0.17)
                t = light + folds * s - wet * (y / max(1, h - 1)) ** 1.5
                if bands:
                    k = (y + round(1.2 * math.sin(i * 2 * math.pi / around + a))) % bands
                    t += 0.7 if k == 0 else -1.7 if k == bands - 1 else 0
                if y == h - hem[i] - 1 and torn:
                    t -= 1.2
                self.put(X, Y, ramp[max(0, min(len(ramp) - 1, round(t)))])
        for n in ('top', 'bottom'):
            x0, y0, fw, fh = self.face(box, n)
            for y in range(fh):
                for x in range(fw):
                    t = light + (0.6 if n == 'top' else -2.4) + 0.8 * math.sin(x * 1.1 + y * 0.5 + b)
                    self.put(x0 + x, y0 + y, ramp[max(0, min(len(ramp) - 1, round(t)))])

    def flat(self, x0, y0, w, h, ramp, light=3.8, torn=3, across=False):
        """A single hanging sheet, drawn once: both sides of a flat panel."""
        r = self.r
        a, long, wide = r.random() * 7, w if across else h, h if across else w
        hem = [round(r.uniform(0, torn)) for _ in range(wide)]
        for i in range(wide):
            for j in range(long):
                x, y = (x0 + j, y0 + i) if across else (x0 + i, y0 + j)
                if j >= long - hem[i]:
                    self.clear(x, y)
                    continue
                t = light + 1.1 * math.sin(i * 1.3 + a + 0.6 * math.sin(j * 0.4)) - 1.8 * j / long
                self.put(x, y, ramp[max(0, min(len(ramp) - 1, round(t)))])

    def skin(self, box, ramp, light=2):
        u, v, w, h, d = box
        for n in ('top', 'bottom', 'right', 'front', 'left', 'back'):
            x0, y0, fw, fh = self.face(box, n)
            for y in range(fh):
                for x in range(fw):
                    edge = (x in (0, fw - 1)) * 0.7
                    t = light + self.r.choice((-0.6, 0, 0, 0, 0.6)) - edge + (0.5 if y < 2 else 0)
                    self.put(x0 + x, y0 + y, ramp[max(0, min(len(ramp) - 1, round(t)))])

    def rope(self, box):
        for x0, y0, fw, fh in [self.face(box, n) for n in ('top', 'bottom', 'right', 'front', 'left', 'back')]:
            for y in range(fh):
                for x in range(fw):
                    self.put(x0 + x, y0 + y, ROPE[(x + y) % 3 + (y == 0 and x % 3 == 0)])

    def rows(self, x0, y0, picture, colors):
        for y, row in enumerate(picture.split()):
            for x, ch in enumerate(row):
                if ch == '_':
                    self.clear(x0 + x, y0 + y)
                elif ch != '.':
                    self.put(x0 + x, y0 + y, colors[ch])

    def save(self, name):
        self.im.save(OUT / name)


def digits(ramp):
    return {str(i): c for i, c in enumerate(ramp)}


# ---- Tied into its winding sheet. The cloth has been breathed in.
s = Skin((128, 128), 3)
head, body, arm, sleeve, leg = (0, 0, 8, 8, 8), (0, 16, 8, 12, 4), (24, 16, 4, 12, 4), (40, 16, 4, 8, 4), (56, 16, 4, 12, 4)
s.cloth(head, LINEN, 4.6, 0.8)
x, y, _, _ = s.face(head, 'front')
s.rows(x, y, """
54555455
55445545
43344334
21044012
21155112
44266244
43000034
54211245
""", digits(LINEN))
s.cloth(body, LINEN, 4.2, 1.2, bands=4, folds=0.5)
s.skin(arm, FLESH)
s.cloth(sleeve, LINEN, 4.2, 1.4, torn=4, bands=4, folds=0.5)
s.cloth(leg, LINEN, 3.8, 2.2, bands=3, folds=0.5)
s.rope((32, 0, 4, 1, 4))
s.cloth((56, 0, 5, 3, 5), LINEN, 4.8, -0.4, folds=1.5)
# The loose ends over the knot open upwards.
for n, (x, y, w, h) in s.sides((56, 0, 5, 3, 5)):
    for i in range(w):
        for j in range(s.r.choice((0, 0, 0, 1, 1))):
            s.clear(x + i, y + j)
x, y, w, h = s.face((56, 0, 5, 3, 5), 'top')
s.im.paste((0, 0, 0, 0), (x, y, x + w, y + h))
s.flat(80, 0, 5, 9, LINEN, 4.8, 4)
s.rope((0, 34, 8, 1, 4))
s.flat(32, 34, 8, 14, LINEN, 4, 5)
s.flat(56, 34, 6, 5, LINEN, 4.4, 3, across=True)
s.save('shrouded_zombie.png')

# ---- Sewn into sailcloth with the last stitch through his nose, and a round shot at his feet. The seam has given.
s = Skin((128, 128), 11)
s.cloth(head, CANVAS, 4.4, 1, folds=0.8)
x, y, _, _ = s.face(head, 'front')
s.rows(x, y, """
...0....
..606...
...0....
.110011.
.0060600
..60006.
...00...
..606...
""", {**digits(CANVAS), '6': (196, 188, 160)})
s.skin(body, FLESH, 2.4)
over = (0, 48, 8, 12, 4)
s.cloth(over, CANVAS, 4, 1.4, folds=0.9)
x, y, _, _ = s.face(over, 'front')
s.rows(x, y, """
..60063.
.360_02.
.3____1.
3_____03
3______3
.3_____3
.43___24
...6_06.
...6006.
..60063.
...6006.
..60063.
""", {**digits(CANVAS), '6': (196, 188, 160)})
# Ribs, in the hole.
x, y, _, _ = s.face(body, 'front')
s.rows(x, y, """
........
........
..4343..
..0000..
.343433.
..0000..
..3434..
""", digits(FLESH[:4] + [(92, 96, 92)]))
s.skin(arm, FLESH, 2.4)
s.cloth(sleeve, CANVAS, 3.9, 1.2, torn=5)
s.cloth(leg, CANVAS, 3.6, 1.8, folds=0.8)
shot = (32, 0, 5, 5, 5)
IRON = [(16, 17, 20), (30, 32, 36), (47, 50, 55), (70, 74, 79), (102, 106, 109)]
for n in ('top', 'bottom', 'right', 'front', 'left', 'back'):
    x0, y0, w, h = s.face(shot, n)
    for y in range(h):
        for x in range(w):
            t = 3.6 - 0.75 * math.hypot(x - 1.2, y - 1.2) + s.r.choice((0, 0, -0.5))
            s.put(x0 + x, y0 + y, IRON[max(0, min(4, round(t)))] if s.r.random() > 0.08 else (73, 44, 28))
s.rope((56, 0, 4, 1, 4))
s.flat(32, 34, 5, 12, WEED, 1.8, 6)
s.flat(56, 34, 3, 9, WEED, 1.6, 4)
s.save('shrouded_drowned.png')

# ---- A cowl gone to rags over black bones.
s = Skin((128, 128), 23)
s.skin(head, BONE, 3.2)
x, y, _, _ = s.face(head, 'front')
s.rows(x, y, """
34444433
44545543
41133114
40033004
30044003
34410443
23333332
20302030
""", digits(BONE))
cowl = (32, 0, 8, 9, 8)
s.cloth(cowl, LINEN, 3.9, 0.6, torn=3, folds=1.2)
x, y, _, _ = s.face(cowl, 'front')
s.rows(x, y, """
44555444
3______3
2______2
2______2
1______1
1______1
2______2
3______3
________
""", digits(LINEN))
s.skin(body, BONE, 3)
for n, (x, y, w, h) in s.sides(body):
    for j in range(h):
        for i in range(w):
            spine = w == 8 and i in (3, 4)
            if j in (2, 4, 6, 8) and not spine and 0 < i < w - 1 + (w == 4) or 8 < j < 11 and not spine:
                s.clear(x + i, y + j)
limb = (24, 16, 2, 12, 2)
s.skin(limb, BONE, 3)
s.cloth((32, 17, 10, 5, 6), LINEN, 4, 1.4, torn=3)
s.cloth((64, 17, 8, 8, 5), LINEN, 3.4, 1.6, torn=6)
s.flat(32, 34, 8, 16, LINEN, 3.8, 8)
s.cloth((56, 34, 2, 5, 2), LINEN, 3.8, 1, torn=2)
s.save('shrouded_skeleton.png')

# ---- Nobody in it.
s = Skin((128, 64), 5)
s.cloth((0, 0, 7, 5, 5), LINEN, 4.7, 0.6)
x, y, _, _ = s.face((0, 0, 7, 5, 5), 'front')
s.rows(x, y, """
5556555
4115114
5015105
5430345
4500054
""", digits(LINEN))
s.cloth((0, 12, 5, 3, 9), LINEN, 4, 0.6)
s.cloth((30, 0, 3, 2, 6), LINEN, 3.8, 0.6)
s.cloth((30, 10, 1, 1, 6), LINEN, 3.6, 0.6)
for box, w in (((50, 0, 6, 2, 9), 6), ((50, 14, 13, 1, 9), 13)):
    s.cloth(box, LINEN, 4, 0.4)
    for n in ('top', 'bottom'):
        x0, y0, fw, fh = s.face(box, n)
        s.flat(x0, y0, fw, fh, LINEN, 4.6 if n == 'top' else 3, 0)
s.flat(0, 28, 6, 7, LINEN, 4.2, 3)
s.flat(14, 28, 13, 8, LINEN, 4.2, 5)
s.flat(42, 28, 5, 14, LINEN, 4, 7)
s.save('shroud.png')
