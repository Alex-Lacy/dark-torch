#!/usr/bin/env python3
"""The Face of the Deep's own stuff: what's wet about it, what's inside it, and its hair. Its skin is deep_skin, tinted in FaceSkin.
Nothing on this floor has a colour, so everything here is grey."""
import math, random
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/block/abyss'


def grey(v):
    v = max(0, min(255, v))
    return int(v * .985), int(v * .99), int(min(255, v * 1.01 + 1)), 255


class Pane:
    """A tile that meets itself on every side."""
    def __init__(self, seed, size=16, tone=0):
        self.r, self.n, self.v = random.Random(seed), size, [[tone] * size for _ in range(size)]

    def add(self, x, y, by):
        self.v[int(y) % self.n][int(x) % self.n] += by

    def clouds(self, cells, by):
        s = [[self.r.uniform(-1, 1) for _ in range(cells)] for _ in range(cells)]
        for y in range(self.n):
            for x in range(self.n):
                a, b = x * cells / self.n, y * cells / self.n
                i, j, u, w = int(a), int(b), a % 1, b % 1
                u, w = u * u * (3 - 2 * u), w * w * (3 - 2 * w)
                f = lambda p, q: s[p % cells][q % cells]
                self.v[y][x] += by * ((f(j, i) * (1 - u) + f(j, i + 1) * u) * (1 - w) + (f(j + 1, i) * (1 - u) + f(j + 1, i + 1) * u) * w)

    def grain(self, by):
        for row in self.v:
            for x in range(self.n): row[x] += self.r.uniform(-by, by)

    def line(self, pts, by, under=0):
        """A stroke a texel wide through the points; `under` goes on the texel below it."""
        seen = set()
        for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
            n = max(1, int(max(abs(x1 - x0), abs(y1 - y0))))
            for k in range(n + 1): seen.add((round(x0 + (x1 - x0) * k / n) % self.n, round(y0 + (y1 - y0) * k / n) % self.n))
        for x, y in seen:
            self.add(x, y, by)
            if under and (x, (y + 1) % self.n) not in seen: self.add(x, y + 1, under)

    def save(self, name):
        im = Image.new('RGBA', (self.n, self.n))
        for y, row in enumerate(self.v):
            for x, v in enumerate(row): im.putpixel((x, y), grey(v))
        im.save(OUT / f'{name}.png')


def veins(p, dark):
    """One trunk that forks and thins, and a thread or two that come in from next door. Each lies in the wet, so it's soft along one edge."""
    p.line([(1, 5), (3, 6), (6, 5), (9, 7), (11, 7)], -dark, -dark * .35)
    p.line([(11, 7), (12, 6), (14, 5)], -dark * .55)
    p.line([(6, 6), (7, 9), (6, 11), (8, 14), (8, 16)], -dark * .62, 0)
    p.line([(8, 0), (9, 2), (8, 4)], -dark * .5)
    p.line([(11, 8), (13, 10), (13, 12)], -dark * .42)
    p.line([(3, 7), (2, 9), (3, 11)], -dark * .36)
    p.line([(13, 5), (14, 3), (13, 1)], -dark * .3)


def ball():
    p = Pane(11, tone=176); p.clouds(4, 9); p.clouds(8, 4); veins(p, 74)
    for x, y in ((4, 2), (5, 2), (10, 11), (11, 12), (1, 13)): p.add(x, y, 34)          # water standing on it
    p.save('deep_eye')
    # With light behind it the ball goes clear and its veins are shadows inside it.
    p = Pane(12, tone=236); p.clouds(4, 10); veins(p, 40)
    for y in range(16):
        for x in range(16): p.v[y][x] = min(252, p.v[y][x])
    p.save('deep_eye_lit')


def iris():
    """All of one iris, six blocks across: two rings of fibres round a hole, pits between them, and a dark rim that frays into the white."""
    n, c = 96, 47.5
    r = random.Random(31)
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    fibres = 104
    tone = [r.uniform(-1, 1) for _ in range(fibres)]
    reach = [r.uniform(-1, 1) for _ in range(fibres)]
    pits = [(r.uniform(0, math.tau), r.uniform(29, 36), r.uniform(1.6, 3)) for _ in range(9)]
    for y in range(n):
        for x in range(n):
            d, a = math.hypot(x - c, y - c), math.atan2(y - c, x - c)
            bend = a + .10 * math.sin(d * .22) + .04 * math.sin(a * 5)
            k = int((bend % math.tau) / math.tau * fibres) % fibres
            out = 42.5 + reach[k] * 1.4
            if d > out: continue
            collar = 30 + 1.6 * math.sin(a * 7 + 1) + reach[(k * 3) % fibres]           # where the inner ring stops
            v = 70 + 30 * tone[k] if d < collar else 94 + 40 * tone[(k * 5 + 7) % fibres]
            if abs(d - collar) < 1: v = 142 + 18 * tone[k]
            v -= 60 * max(0, (d - 36) / 7) ** 1.5                                       # the rim
            v -= 34 * max(0, 1 - abs(d - 24.5) / 3)                                     # the pupil's edge
            for pa, pd, ps in pits:
                q = math.hypot(x - c - pd * math.cos(pa), (y - c - pd * math.sin(pa)))
                if q < ps: v = 34
                elif q < ps + 1.1 and (y - c - pd * math.sin(pa)) > 0: v += 34
            if d < 23.5: v = 6
            if y < c and d > 24: v *= .82                                               # the upper lid's shade
            im.putpixel((x, y), grey(v + r.uniform(-4, 4)))
    im.save(OUT / 'deep_iris.png')


def pupils():
    """What's in the hole: nothing, or once it's beaten the lamps it was beaten by, sunk in it."""
    n, c = 48, 23.5
    dark, lit = Image.new('RGBA', (n, n), (0, 0, 0, 0)), Image.new('RGBA', (n, n), (0, 0, 0, 0))
    for y in range(n):
        for x in range(n):
            d, a = math.hypot(x - c, y - c), math.atan2(y - c, x - c)
            if d > 23.4 + .5 * math.sin(a * 11): continue
            dark.putpixel((x, y), grey(5))
            v = 252 if d < 7 + 1.2 * math.sin(a * 3 + 1) else 214 if d < 12 + 1.5 * math.sin(a * 5) else 150 if d < 16.5 + math.sin(a * 7) else 84 if d < 20.5 else 30
            lit.putpixel((x, y), grey(v))
    dark.save(OUT / 'deep_pupil.png'); lit.save(OUT / 'deep_pupil_lit.png')


def folds():
    """Skin drawn up and doubled over: black, wet along every crease."""
    p = Pane(41, tone=27); p.clouds(4, 7); p.clouds(8, 4)
    for pts, lit in (([(2, 3), (5, 2), (8, 4)], 10), ([(8, 4), (11, 5), (13, 4)], 16), ([(3, 11), (5, 10), (7, 11)], 13), ([(12, 13), (14, 11), (15, 9)], 9), ([(9, 9), (10, 7)], 8)):
        p.line(pts, lit, -7)
    for x, y in ((11, 5), (5, 10)): p.add(x, y, 26)
    p.grain(1.5); p.save('deep_fold')

    # Its side: the wet lip on top, then creases that hang from it and close up toward the foot.
    p = Pane(42, tone=23); p.clouds(4, 4); n = p.n
    lip = [0, 0, 1, 1, 0, 0, 0, 1, 2, 1, 0, 0, 1, 1, 1, 0]
    for x in range(n):
        for y in range(n):
            k = y - lip[x]
            if k <= 0: p.v[y][x] = 84 + p.r.uniform(-6, 6)
            elif k == 1: p.v[y][x] = 60
            elif k == 2: p.v[y][x] = 38
            else: p.v[y][x] -= (y - 3) * .75
    for x, long, lit in ((2, 9, 26), (6, 12, 19), (9, 8, 30), (13, 11, 22)):
        for y in range(3, 3 + long):
            at = x + (1 if y > 7 and x % 2 else 0); f = 1 - (y - 3) / long
            p.add(at, y, lit * f); p.add(at + 1, y, -12 * f)
    p.save('deep_fold_side')

    # The edge of a lid or a lip, where the skin turns in: thin, pale, and never dry.
    p = Pane(43, tone=112); p.clouds(4, 14)
    for x in range(16):
        for y in range(16):
            if (x * 5 + y * 3) % 11 == 0: p.add(x, y, -26)
    for x, y in ((3, 4), (4, 4), (11, 9), (12, 9), (7, 13)): p.add(x, y, 58)
    p.save('deep_rim')


def flesh():
    """Inside the mouth: rows of low buds, each with a wet top and a shadow under it, and one long crease."""
    p = Pane(51, tone=47); p.clouds(4, 7)
    for row in range(4):
        for k in range(4):
            x, y = k * 4 + (row % 2) * 2, row * 4 + (1 if (k + row) % 3 == 0 else 0)
            for dx, dy, by in ((0, 0, 30), (1, 0, 40), (2, 0, 16), (0, 1, 14), (1, 1, 20), (2, 1, 4), (0, 2, -22), (1, 2, -26), (2, 2, -20)): p.add(x + dx, y + dy, by * p.r.uniform(.75, 1.15))
    p.line([(8, 0), (7, 4), (8, 8), (9, 12), (8, 16)], -26)
    p.save('deep_flesh')


def lash():
    """Hair as thick as a wrist, lengthways: black, with one long shine down it and the scales every hair has."""
    p = Pane(61, tone=30)
    for x in range(16):
        c = x % 8
        shine = {2: 62, 3: 92, 4: 38, 0: -12, 7: -14}.get(c, 0)
        for y in range(16):
            p.add(x, y, shine * (.72 + .28 * math.sin((y + x // 8 * 5) * .55)))
            if (y + (c // 3) * 2 + x // 8 * 3) % 6 == 0: p.add(x, y, -20 if shine > 0 else 9)
    p.grain(3); p.save('deep_lash')


if __name__ == '__main__':
    ball(); iris(); pupils(); folds(); flesh(); lash()
