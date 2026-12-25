"""Paints the sides of boxes on an entity's texture sheet: cloth, rope, skin and pixel pictures. Used by the draw_ scripts."""
import math
import random

from PIL import Image

ROPE = [(33, 25, 19), (62, 48, 33), (94, 74, 49), (124, 101, 68)]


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

    def rope(self, box, ROPE=ROPE):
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
        self.im.save(name)


def digits(ramp):
    return {str(i): c for i, c in enumerate(ramp)}
