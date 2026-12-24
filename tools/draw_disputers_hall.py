"""Paints what stands and hangs in the hall of the Disputers: the thrones (client/ThroneModel.java) and the great scales (client/ScalesModel.java), with what
glows on the scales on a sheet of its own. Run from the repository root: python3 tools/draw_disputers_hall.py
"""
import math
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/tiferet'


def ramp(text):
    return [tuple(bytes.fromhex(c)) for c in text.split()]


STONE = ramp('0c0b0f 131217 1c1a21 26242c 332f39 453f4b')
GOLD = ramp('3a240a 5e3c10 8a5c1a b5832c d9ab48 f4d67e')
TARNISH = ramp('2c2412 47391a 5f5226')


class Noise:
    def __init__(self, seed):
        r = Random(seed)
        self.g = [[r.random() for _ in range(64)] for _ in range(64)]

    def at(self, x, y):
        i, j = math.floor(x), math.floor(y)
        u, v = x - i, y - j
        u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
        g = lambda a, b: self.g[b % 64][a % 64]
        return (g(i, j) * (1 - u) + g(i + 1, j) * u) * (1 - v) + (g(i, j + 1) * (1 - u) + g(i + 1, j + 1) * u) * v


N, FINE, rnd = Noise(3), Noise(4), Random(5)


def sides(u, v, w, h, d):
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
            'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}


SHADE = {'top': 1, 'bottom': -1.4, 'right': -0.4, 'left': -0.4, 'front': 0, 'back': -0.2}


def paint(im, at, colour):
    """{@code colour(side, x, y, w, h)} gives a colour, or None to leave it clear."""
    for name, (x0, y0, w, h) in sides(*at).items():
        for y in range(h):
            for x in range(w):
                c = colour(name, x, y, w, h)
                if c:
                    im.putpixel((x0 + x, y0 + y), (*c, 255))


def pick(colours, k):
    return colours[max(0, min(len(colours) - 1, round(k)))]


def stone(seed, trim=True, light=2.4):
    """Black stone with a lit edge, wear at the corners, and here and there a thread of gold through it."""
    def colour(n, x, y, w, h):
        X, Y = x + seed * 7.3, y + seed * 3.1 + 'trflbd'.find(n[0]) * 11
        k = light + SHADE[n] + (N.at(X * 0.16, Y * 0.16) - 0.5) * 2.4 + (FINE.at(X * 0.8, Y * 0.8) - 0.5) * 1.1
        vein = abs(N.at(X * 0.11 + 20, Y * 0.11 + N.at(X * 0.2, Y * 0.2) * 1.4) - 0.5)
        if vein < 0.013 and w * h > 60:
            return pick(GOLD, 2.2 + SHADE[n] + FINE.at(X, Y))
        if trim and (y == 0 or x == 0):
            k += 1.3
        elif trim and (y == h - 1 or x == w - 1):
            k -= 1
        return pick(STONE, k)
    return colour


def gold(seed, light=3, worn=1.0):
    """Old gold: light on its edges, tarnish in what's sheltered, and long scratches."""
    def colour(n, x, y, w, h):
        X, Y = x + seed * 5.7, y + seed * 9.1 + 'trflbd'.find(n[0]) * 13
        k = light + SHADE[n] + (N.at(X * 0.13, Y * 0.2) - 0.5) * 2.2 * worn + (FINE.at(X * 0.7, Y * 0.7) - 0.5)
        if (X * 3 + Y * 5) % 37 < 1.1 and FINE.at(X * 0.2, Y * 0.2) > 0.45:
            k += 1.5
        if h > 2 and w > 2:
            k += (y == 0) * 1.2 - (y == h - 1) * 1.2 + (x == 0) * 0.4 - (x == w - 1) * 0.5
        if N.at(X * 0.2 + 30, Y * 0.2 + 30) > 0.74:
            return pick(TARNISH, k - 1.6)
        return pick(GOLD, k)
    return colour


def throne():
    im = Image.new('RGBA', (128, 128))
    plain = stone(1)
    paint(im, (0, 0, 29, 3, 26), stone(2))

    def seat(n, x, y, w, h):
        # Panels: three pointed blind arches along the front, two on each side.
        if n in ('front', 'left', 'right'):
            count = 3 if n == 'front' else 2
            cell = w / count
            cx, half = (x % cell) - cell / 2 + 0.5, cell / 2 - 1.6
            top = 2 + max(0, abs(cx) - 0.6) * 0.9
            if abs(cx) < half and y >= top:
                edge = abs(cx) > half - 1 or y < top + 1
                return pick(GOLD, 2.3 + (y < top + 1) + SHADE[n]) if edge and y < h - 1 else pick(STONE, 0.6 + N.at(x, y) * 0.8)
        return plain(n, x, y, w, h)
    paint(im, (0, 29, 24, 10, 21), seat)
    slab = stone(3, light=2.8)

    def seat_top(n, x, y, w, h):
        if n == 'top':
            # Worn hollow by whoever has sat here arguing.
            d = math.hypot((x - w / 2 + 0.5) / 9.5, (y - h * 0.48) / 7.5)
            if d < 1:
                return pick(STONE, 4.4 - (d > 0.8) * 2.4 - (1 - d) * 0.9 + (FINE.at(x, y) - 0.5) * 0.8 - (y < h * 0.4) * 0.7)
        elif y == 1:
            return pick(GOLD, 2.6 + SHADE[n] + (x % 4 == 1) * 1.4 - (FINE.at(x * 0.5, y) > 0.7) * 1.6)
        return slab(n, x, y, w, h)
    paint(im, (0, 60, 26, 3, 21), seat_top)
    back = stone(4)

    def panel(n, x, y, w, h):
        if n == 'front':
            cx = abs(x - w / 2 + 0.5)
            if cx in (7.5, 8.5) and y > 0 or y in (h - 3,) and cx < 9:
                return pick(GOLD, 3.1 - (cx == 7.5) * 1.4 - (FINE.at(x, y * 0.4) > 0.75) * 1.5)
            # A pair of scales scratched into it under the sun, out of true.
            pic = {(-5, 17): 1, (5, 15): 1, (0, 15): 2, (0, 16): 2, (0, 17): 2, (0, 18): 2, (0, 19): 2, (0, 20): 2, (0, 21): 2, (-1, 22): 2, (1, 22): 2, (0, 22): 2}
            line = round(16.2 - (x - w / 2) * 0.22)
            px = x - w // 2
            if abs(px) <= 5 and y == line or (px, y) in pic or (abs(px + 5) <= 2 and y == 21) or (abs(px - 5) <= 2 and y == 18) or (abs(px + 5) == 1 and y in (18, 19, 20)) or (abs(px - 5) == 1 and y in (16, 17)):
                return pick(GOLD, 2 + FINE.at(x, y) * 1.2)
            if cx < 7:
                return pick(STONE, 1.2 + (N.at(x * 0.3, y * 0.2) - 0.5) * 2)
        return back(n, x, y, w, h)
    paint(im, (0, 84, 20, 27, 3), panel)
    for at in ((46, 84, 15, 6, 3), (46, 93, 10, 4, 3), (72, 93, 5, 3, 3)):
        c = stone(sum(at))
        paint(im, at, lambda n, x, y, w, h: pick(GOLD, 3 + SHADE[n]) if n in ('front', 'back') and x in (0, w - 1) or n == 'top' and w == 5 else c(n, x, y, w, h))

    def sun(n, x, y, w, h):
        if n != 'front':
            return pick(GOLD, 2 + SHADE[n])
        face = ['..3443..', '.344443.', '34144143', '44444444', '34433443', '34411443', '.334433.', '..3333..'][y][x]
        return pick(GOLD, 2) if face == '.' else pick(GOLD, int(face) + 0.3 * (x < 4) - 0.3)
    paint(im, (46, 100, 8, 8, 1), sun)
    paint(im, (64, 100, 8, 8, 1), lambda n, x, y, w, h: pick(GOLD, 2.4 + (x + y) % 2 * 0.8 + SHADE[n]))

    pillar = stone(6)

    def column(n, x, y, w, h):
        if y in (0, 1, h - 4, h - 1) or y == h // 2:
            return pick(GOLD, 3.2 + SHADE[n] - (y in (1, h - 1)) * 1.4)
        if n in ('front', 'right', 'left', 'back') and x in ((1, 2) if w == 4 else (2,)):
            return pick(STONE, 0.8 + (x == 1) * 0.6 + N.at(x, y * 0.4) * 0.7)
        return pillar(n, x, y, w, h)
    paint(im, (96, 29, 4, 43, 5), column)
    paint(im, (84, 84, 5, 2, 6), gold(1, 2.8))
    paint(im, (106, 84, 3, 4, 3), stone(7, light=3))
    paint(im, (118, 84, 1, 3, 1), gold(2, 3.6))
    arm = stone(8, light=2.8)
    paint(im, (82, 100, 3, 3, 16), lambda n, x, y, w, h: pick(GOLD, 2.6 + SHADE[n]) if n in ('left', 'right') and y == 1 else arm(n, x, y, w, h))
    # A lion, nearly worn away by hands.
    lion = {'front': ['3443', '4334', '1221', '3443', '2112'], 'right': ['3432', '3343', '2133', '3332', '1222'], 'left': ['2343', '3433', '3312', '2333', '2221']}
    paint(im, (0, 114, 4, 5, 4), lambda n, x, y, w, h: pick(GOLD, int(lion[n][y][x]) + 0.2) if n in lion else pick(GOLD, 3.6 + SHADE[n]))
    paint(im, (16, 114, 2, 7, 2), column)
    paint(im, (24, 114, 4, 2, 3), gold(4, 2.6))
    im.save(OUT / 'throne.png')


def scales():
    im, glow = Image.new('RGBA', (256, 256)), Image.new('RGBA', (256, 256))

    def light(x, y, c):
        glow.putpixel((x, y), (*c, 255))
        im.putpixel((x, y), (*c, 255))

    # Two dishes: the Elder's lit red-gold, the Younger's pale. What's cut into the floor is worked out from where each pixel is in the dish.
    for v, lit, seed in ((0, ramp('a8380e e8702a ffb45c'), 20), (64, ramp('8fa6b8 cfe0ea f8fdff'), 30)):
        def floor(px, pz, under=False):
            r, a = math.hypot(px, pz), math.atan2(pz, px)
            k = 2.7 + (N.at(px * 0.1 + seed, pz * 0.1 + 9) - 0.5) * 2 + (FINE.at(px * 0.7 + seed, pz * 0.7 + 40) - 0.5) - r * 0.012
            if under:
                rib = abs(math.sin(a * 4)) * r < 1.6
                return pick(GOLD, 1.4 + rib * 1.4 + (abs(r - 24) < 1.2) * 1.2 + (N.at(px * 0.2, pz * 0.2) - 0.5) * 1.6), None
            # Scratches: everything ever weighed here was dragged off again.
            if abs((px * 0.8 + pz * 0.6 + seed) % 23 - math.sin(px * 0.11) * 3) < 0.6 and FINE.at(px * 0.13, pz * 0.13 + seed) > 0.5:
                k += 1.6
            petal = 9 + 15 * abs(math.cos(a * 4)) ** 0.7
            ring = abs(r - 33) < 0.6 or abs(r - 28) < 0.6 or abs(r - petal) < 0.8 and r > 8 or abs(r - 7) < 0.6
            runes = 28.6 < r < 32.4 and FINE.at(math.floor(a * 14) * 1.7 + seed, math.floor(r) * 1.3) > 0.52 and a * 14 % 1 > 0.25
            if runes:
                return None, pick(lit, 1 + (r < 30.5) * 0.7 - (N.at(px * 0.2 + 7, pz * 0.2) > 0.6))
            if abs(r - petal) < 0.8 and r > 8 and N.at(px * 0.15, pz * 0.15 + seed) > 0.35:
                return None, pick(lit, 0.8 + (abs(math.cos(a * 4)) > 0.9))
            if ring:
                return pick(GOLD, 1), None
            if r < 6.4:
                return pick(GOLD, 4.2 - r * 0.2), None
            if N.at(px * 0.14 + seed, pz * 0.14 + 30) > 0.72:
                return pick(TARNISH, k - 1.4), None
            return pick(GOLD, k), None

        for u, dv, w, d, z0 in ((0, 0, 78, 32, -16), (0, 34, 72, 8, 16), (0, 44, 56, 8, 24), (128, 44, 40, 7, 32)):
            for name, (x0, y0, fw, fh) in sides(u, v + dv, w, 2, d).items():
                for y in range(fh):
                    for x in range(fw):
                        if name in ('top', 'bottom'):
                            # The top of a box runs from its back edge to its front one down the sheet.
                            c, g = floor(x - w / 2 + 0.5, (z0 + d - 0.5 - y) if name == 'top' else (z0 + 0.5 + y), name == 'bottom')
                            if g:
                                light(x0 + x, y0 + y, g)
                            else:
                                im.putpixel((x0 + x, y0 + y), (*c, 255))
                        else:
                            im.putpixel((x0 + x, y0 + y), (*pick(GOLD, 2 - y), 255))

        def rim(n, x, y, w, h):
            if n in ('front', 'back'):
                if y == 0:
                    return pick(GOLD, 4.6 - (FINE.at(x * 0.4 + seed, 2) > 0.7) * 1.6)
                if y == h - 1:
                    return pick(GOLD, 1)
                tooth = (x - 1) % 8
                if 2 <= y <= 5 and 1 <= tooth <= 6 and abs(tooth - 3.5) < y - 1 - (y == 5) * 0.6:
                    return pick(GOLD, 1.2)
                return pick(GOLD, 3.1 - y * 0.14 + (N.at(x * 0.2 + seed, y * 0.3) - 0.5) * 2)
            return pick(GOLD, 4 + SHADE[n])
        paint(im, (160, v + 34, 34, 8, 2), rim)
        x0, y0, w, h = sides(160, v + 34, 34, 8, 2)['back']
        for x in range(w):
            for y in (3, 4):
                if (x - 1) % 8 in (3, 4):
                    light(x0 + x, y0 + y, pick(lit, 1 + (y == 3)))

    # The beam.
    hub = gold(9, 2.6)
    paint(im, (0, 130, 18, 18, 12), lambda n, x, y, w, h: pick(GOLD, 1.2) if n in ('front', 'back') and (x in (2, w - 3) or y in (2, h - 3)) and 1 < x < w - 2 and 1 < y < h - 2 else hub(n, x, y, w, h))
    paint(im, (90, 222, 4, 16, 12), gold(10, 3.4)), paint(im, (88, 130, 6, 5, 5), gold(11, 2.8))
    paint(im, (110, 130, 4, 20, 3), gold(12, 3.4)), paint(im, (124, 130, 2, 8, 2), gold(13, 4.2))
    # Two faces in one, on the diamond over the hub: one eye open, one shut.
    face = ['555444444433', '544444444333', '544444433333', '544334443333', '543113433333', '543003431133', '544334433333', '444444333333', '444433333333', '444311113332', '443333333322', '333332222222']
    paint(im, (132, 130, 12, 12, 1), lambda n, x, y, w, h: pick(GOLD, int(face[y][x])) if n in ('front', 'back') else pick(GOLD, 3 + SHADE[n]))

    def arm(seed):
        plain = gold(seed, 2.9)

        def colour(n, x, y, w, h):
            if n in ('front', 'back') and h > 5 and 1 < y < h - 2:
                # A wave cut along it.
                wave = (h - 1) / 2 + math.sin(x * 0.55) * (h / 2 - 2.2)
                if abs(y - wave) < 0.75:
                    return pick(GOLD, 1)
            return plain(n, x, y, w, h)
        return colour
    paint(im, (0, 162, 41, 12, 10), arm(14)), paint(im, (0, 184, 37, 9, 8), arm(15)), paint(im, (0, 202, 23, 6, 6), arm(16))
    for at in ((0, 222, 3, 14, 11), (28, 222, 3, 11, 9), (52, 222, 4, 10, 5), (70, 222, 5, 3, 4)):
        paint(im, at, gold(at[0], 3.6))
    # Scrollwork: curls that get smaller away from the hub, the same from both sides.
    for top, up in ((162, True), (172, False)):
        for x in range(34):
            for y in range(10):
                fx, fy = x / 33, (9 - y if up else y) / 9      # fx is 1 at the hub; fy is 0 at the beam.
                solid = False
                for cx, cy, r in ((27, 4.6, 4.4), (17.5, 3.4, 3.3), (10, 2.4, 2.3), (4.4, 1.5, 1.5)):
                    d = math.hypot(x - cx, fy * 9 - cy)
                    a = math.atan2(fy * 9 - cy, x - cx)
                    solid = solid or abs(d - r) < 0.75 or d < 0.9 or abs(d - r * 0.5 * (1 + a / math.pi)) < 0.55 and d < r
                if solid or fy == 0:
                    k = 2.6 + fy * 1.6 + FINE.at(x * 0.7, y) - 0.5
                    im.putpixel((124 + x, top + y), (*pick(GOLD, k), 255))
                    im.putpixel((124 + 67 - x, top + y), (*pick(GOLD, k), 255))
    # Chains: a link with a hole through it, a ball, and the long thin ones.
    links = gold(17, 3)

    def link(n, x, y, w, h):
        if n in ('front', 'back') and 2 <= x < w - 2 and 2 <= y < h - 2:
            return None
        return links(n, x, y, w, h)
    paint(im, (160, 130, 8, 4, 3), gold(18, 3)), paint(im, (160, 137, 6, 10, 2), link), paint(im, (192, 130, 6, 6, 6), gold(19, 3.4))
    for u, gap in ((216, 0), (222, 3)):
        for side in range(2):
            for y in range(78):
                for x in range(3):
                    # Seen one way the links are open and the next one way they're edge on.
                    wide = (y + gap) % 6 < 3
                    if x == 1 and not wide or wide and (x != 1 or (y + gap) % 6 != 1):
                        im.putpixel((u + side * 3 + x, 130 + y), (*pick(GOLD, 2.4 + (x == 0) - (x == 2) * 0.6 + (y % 6 == 0) * 0.6), 255))
    # Under each dish, the boss it was hammered out from.
    paint(im, (96, 200, 20, 3, 20), gold(21, 2.2)), paint(im, (176, 200, 6, 5, 6), gold(22, 3))
    im.save(OUT / 'scales.png'), glow.save(OUT / 'scales_glow.png')


throne()
scales()
