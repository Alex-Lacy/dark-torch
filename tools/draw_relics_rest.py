"""Draw the inventory textures of the relics designed for the lower floors. Run with Python and Pillow."""

import math
import random

from PIL import Image

from draw_relics import outlined
from draw_relics_abyss import ring, rows

GOLD = '5a3a12 a86f1f e0a93a ffe28c fff4c0'
STEEL = '2c333d 4e5966 7a8794 a9b4bd dbe2e6'
IRON = '1c2027 333a43 535d68 78838e a3adb6'
BRONZE = '3f2812 6d471f 9c6a30 c99349 edc27e'
HIDE = '3f2412 6d4327 93613a b98555 d9ab78'
WHITE = '9a9486 c0baac dcd7ca efece2 ffffff'
FLAME = {(0, 0): 'f0cc6e', (0, 1): 'd6a03c', (1, 1): 'f0cc6e', (0, 2): 'a0681e', (1, 2): 'd6a03c'}


def solid(inside, ramp, light=(-1, -1), soft=2.6, seed=0, rough=.25):
    """Fills a shape and shades it as if it were rounded, lit from the top left. inside: a test of x and y, or a list of corners."""
    if isinstance(inside, list):
        corners = inside

        def inside(x, y):
            hit = False
            for (x0, y0), (x1, y1) in zip(corners, corners[1:] + corners[:1]):
                if (y0 > y) != (y1 > y) and x < (x1 - x0) * (y - y0) / (y1 - y0) + x0:
                    hit = not hit
            return hit
    colours, r = ramp.split(), random.Random(seed)
    cells = {(x, y) for x in range(16) for y in range(16) if inside(x, y)}
    n, out = math.hypot(*light), {}
    for x, y in cells:
        gx = gy = 0
        for dx in range(-3, 4):
            for dy in range(-3, 4):
                if (x + dx, y + dy) not in cells and 0 < math.hypot(dx, dy) <= 3.2:
                    k = 1 / math.hypot(dx, dy) ** 2
                    gx, gy = gx + dx * k, gy + dy * k
        t = .5 + (gx * light[0] + gy * light[1]) / n / soft / 2 + r.uniform(-rough, rough) / len(colours)
        out[x, y] = colours[max(0, min(len(colours) - 1, round(t * (len(colours) - 1))))]
    return out


def round_(cx, cy, r, ry=None):
    return lambda x, y: ((x - cx) / r) ** 2 + ((y - cy) / (ry or r)) ** 2 <= 1


def line(*points, colours, width=1):
    """A line through points, its colours in turn."""
    c, cells, k = colours.split(), {}, 0
    for (x0, y0), (x1, y1) in zip(points, points[1:]):
        n = max(1, round(max(abs(x1 - x0), abs(y1 - y0))))
        for i in range(n + (points[-1] == (x1, y1))):
            p = round(x0 + (x1 - x0) * i / n), round(y0 + (y1 - y0) * i / n)
            for j in range(width):
                cells.setdefault((p[0] + j, p[1]), c[k % len(c)])
            k += 1
    return cells


def at(x, y, cells):
    return {(x + i, y + j): c for (i, j), c in cells.items()}


def tag(x=1, y=10):
    return {(x + i, y + j): ('e6dab4' if (i + j) % 3 else '6a5a44') if 0 < j < 4 else 'cbbb90' for i in range(4) for j in range(5)}


def blade(length, light, mid, shade, x=4, y=11):
    """A blade up to the right from its foot at x, y."""
    cells = {}
    for i in range(length):
        cells[x + i, y - i] = mid
        if i < length - 1:
            cells[x + i, y - i - 1], cells[x + i + 1, y - i] = light, shade
    return cells


ART = {}


def art(dark):
    """Registers a picture. dark: the colour of its outline."""
    def of(f):
        ART[f.__name__] = lambda: outlined(f.__name__, {k: v for k, v in f().items() if 0 <= k[0] < 16 and 0 <= k[1] < 16}, lambda c: dark)
        return f
    return of


@art('2a2a30')
def divider():
    pale = '8f8d88 b4b2ab d6d4cc f0eee6 ffffff'
    c = solid([(2, 14.5), (2, 7), (1, 5), (2, 1), (6.5, 1), (6.5, 14.5)], pale) | solid([(8.5, 14.5), (8.5, 1), (12.5, 1), (12.5, 6), (14.8, 7), (14.6, 10), (12.6, 11), (12.6, 14.5)], pale)
    return c | {(7, y): 'eafcff' if y % 3 else 'b8ecff' for y in range(1, 13)} | {(8, y): 'b8ecff' for y in range(2, 11)} | {(4, y): 'b4b2ab' for y in range(1, 6)} | {(10, y): 'a09e98' for y in range(1, 6)}


@art('14161a')
def hindering_step():
    c = solid([(1, 2), (6, 2), (7, 8), (9, 11), (9, 14.5), (1, 14.5)], IRON)
    for a, l in ((-28, 8), (2, 9), (30, 7)):
        t = math.radians(a)
        c |= {(round(7 + math.cos(t) * i), round(8.5 + math.sin(t) * i) + j): ('a3adb6', '78838e', '71381e')[j if i % 3 else 2] for i in range(1, l) for j in range(2 if i < l - 2 else 1)}
    return c | {(2, y): '93613a' for y in (5, 6, 10, 11)} | {(3, y): 'b98555' for y in (5, 10)}


@art('2a1d10')
def pilgrims_burden():
    c = solid([(3, 5), (13, 5), (14, 14.6), (2, 14.6)], '4a3a26 6b5639 8c7450 ab9169 c9b28a')
    c |= solid([(1, 1), (15, 1), (15, 5.5), (1, 5.5)], '4d2620 74382e 9a5040 b97460 d49a80')
    c |= rows('5c2a22 9a5442 c07858', '222 211 110', 9, 8) | {(x, y): '6d4327' for x in (4, 11) for y in range(1, 8)} | {(x, 7): 'e0a93a' for x in (4, 11)}
    return c | {(x, 11): '4a3a26' for x in range(4, 9)} | {(x, 12): 'c9b28a' for x in range(4, 9)}


@art('0d0f14')
def hiding_place():
    c = solid([(4, 1), (11, 1), (14, 5), (14, 11), (10, 15), (6, 15), (4, 11)], '23262d 343942 474e59 5e6672 7b8492')
    return c | {(4, y): 'eaf2ff' if y % 4 else 'b8c8e6' for y in range(1, 12)} | {(5, y): '8c9ab2' for y in range(2, 14)} | {(9, 6): '23262d', (10, 7): '23262d', (10, 8): '343942'}


@art('07060a')
def fruit_of_knowledge():
    c = solid(round_(7.5, 9, 6.2, 5.8), '0c0a12 171320 251e32 382c48 5a4870')
    c |= {(5, 5): 'f4efc0', (6, 6): 'fffbe0', (7, 7): 'fffbe0', (7, 8): 'fffbe0', (7, 9): 'fffbe0', (7, 10): 'fffbe0', (6, 11): 'fffbe0', (5, 12): 'f4efc0', (8, 7): '6e5a86', (8, 9): '6e5a86', (8, 11): '6e5a86'}
    return c | {(7, 2): '5b3f25', (8, 1): '7f5b37', (7, 3): '5b3f25'} | rows('1f3d1a 3c6a2c 6aa048', '.121 1221 .10.', 9, 1)


@art('5a3410')
def fruit_of_life():
    pale = 'b8842c dcae48 f2d476 fbeaa8 fffbe0'
    c = solid(round_(7.5, 9.4, 6.6, 5.6), pale) | {(x, y): '8a3a1c' for x in range(16) for y in range(16) if round_(9, 9.6, 3.1, 4.3)(x, y)}
    c |= {(x, y): 'e8506a' if x < 10 else 'c0304e' for x in range(16) for y in range(16) if round_(9.2, 9.6, 2.2, 3.4)(x, y)}
    c |= {p: 'fff4d0' for p in ((8, 7), (10, 8), (9, 10), (8, 12), (10, 11))} | {(8, 3): '7f5b37', (7, 4): '5b3f25', (8, 2): '5b3f25'}
    return c | rows('2f6a2a 58a040 8fd060', '.12. 1221', 3, 1) | rows('2f6a2a 58a040 8fd060', '.21. 1221', 10, 1)


@art('3c3d40')
def nobodys_face():
    # A whole head, smooth and empty: front face, top and one side.
    c = {(x, y): 'cfd0d2' for x in range(2, 11) for y in range(5, 14)}
    c |= {(x + (4 - y), y): 'e6e7e8' for x in range(3, 12) for y in range(2, 5)}
    c |= {(x, y): '8b8d94' for x in range(11, 14) for y in range(5 - (x - 10), 14 - (x - 11))}
    return c | {(x, y): 'a6a8ad' for x in (3, 4, 5, 7, 8, 9) for y in (8, 9)} | {(x, 8): '8b8d94' for x in (4, 8)} | {(6, y): 'dbdcdd' for y in (8, 9, 10)} | {(x, 13): 'b4b5b9' for x in range(2, 11)}


@art('14161a')
def vulcans_brace():
    c = {}
    for o in (0, 6):
        c |= line((3 + o, 1), (5 + o, 7), (2 + o, 14), colours='a3adb6 78838e 535d68', width=2)
        c |= solid(round_(5.5 + o, 7, 1.7), IRON)
    for y, x in ((2, 3), (4, 4), (10, 4), (13, 3)):
        c |= {(x + i, y): ('b98555', '93613a')[i % 2] for i in range(2, 6)} | {(x + i, y + 1): '6d4327' for i in range(2, 6)}
    return c


@art('2c2620')
def belt_of_truth():
    c = {(x, y): ('dcd7ca', 'efece2', 'efece2', 'dcd7ca', 'b4ae9e')[y - 6] for x in range(16) for y in range(6, 11)}
    c |= {(x, y): ('dbe2e6' if x == 4 or y == 4 else '7a8794' if x == 10 or y == 12 else 'a9b4bd') for x in range(4, 11) for y in range(4, 13) if x in (4, 10) or y in (4, 12) or x in (5,) and y in (5,)}
    c |= {(x, 8): 'a9b4bd' for x in range(6, 10)} | {(8, 8): '2c333d', (7, 8): 'dbe2e6'}
    return c | at(12, 7, FLAME) | {(1, 8): '9a9486', (2, 8): '9a9486'}


def link(gap, mark):
    c = {}
    for x in range(16):
        for y in range(16):
            u, v = ((x - 7.5) + (y - 7.5)) * .707, ((x - 7.5) - (y - 7.5)) * .707
            r, q = math.hypot(u / 4.6, v / 7.4), math.hypot(u / 1.9, v / 4.7)
            if r <= 1 and q >= 1:
                a = math.degrees(math.atan2(y - 7.5, x - 7.5)) % 360
                if abs((a - gap + 180) % 360 - 180) < 17:
                    continue
                t = 2.2 - (u + v * .2) * .32 + (.9 if r > .85 and u < 0 else 0) - (.8 if q < 1.25 and u < 0 else 0)
                c[x, y] = GOLD.split()[max(0, min(4, round(t)))]
    m = {90: (8, 3), 270: (7, 12), 0: (3, 9), 180: (12, 6)}[gap]
    p = min((k for k in c), key=lambda k: math.dist(k, m))
    return c | {p: mark}


for floor, gap, mark in (('chesed', 0, '3a8cff'), ('gevurah', 90, 'e8302a'), ('tiferet', 180, 'fffbe0'), ('yesod', 270, 'a060f0')):
    ART['golden_link_' + floor] = lambda gap=gap, mark=mark, floor=floor: outlined('golden_link_' + floor, link(gap, mark), lambda c: '3f2608')


@art('3c0e0a')
def carps_tail():
    koi = '7a1c10 b43a1a e0602c f4943f ffc870'
    c = solid([(3, 1), (13, 1), (13, 9), (14, 12), (9, 12), (8.4, 6), (7.4, 6), (7, 12), (2, 12), (3, 9)], koi)
    c |= {(x, y): 'a8301a' for (x, y) in c if (x + (y // 2) * 1) % 3 == 0 and y % 2} | {(x, y): 'fff4e6' for x, y in ((4, 3), (5, 3), (5, 4), (11, 5), (11, 6), (10, 4))}
    for x0, x1, k in ((1, 7, -1), (8, 14, 1)):
        c |= {(x, y): ('fffaf6' if (x + y) % 2 else 'e0d2cc') for x in range(x0, x1 + 1) for y in range(12, 15) if y < 14 or (x - x0) % 3 != 1}
    return c


@art('1d120a')
def little_ark():
    c = solid([(0, 8), (16, 8), (13.5, 14.6), (3, 14.6)], '2a1a10 45301d 66492c 8a6640 a98455')
    c |= {(x, y): '2f1f12' for (x, y) in c if y in (10, 13)} | solid([(4, 4), (12, 4), (12, 8), (4, 8)], '45301d 66492c 8a6640 a98455')
    c |= solid([(2, 4.5), (5, .8), (11, .8), (14, 4.5)], '8a6a2c b8923e dcb95c f2dc90 fff0b8')
    for x in (5, 9):
        c |= {(x, 6): 'ffd46a', (x + 1, 6): 'fff0b0', (x, 7): 'f0a63a', (x + 1, 7): '3a2412'}
    return c | {(7, 9): '1a0f08', (8, 9): '1a0f08', (7, 10): '1a0f08', (8, 10): '1a0f08', (7, 11): 'b98555', (8, 11): 'b98555', (6, 12): 'b98555', (7, 12): '93613a', (6, 13): '93613a', (5, 14): 'b98555', (5, 13): 'b98555'}


@art('2c333b')
def crown_of_tithes():
    tin = '6d7680 98a2ab c3cbd1 e3e8ea f6f8f8'
    c = solid([(1, 3), (15, 3), (14, 13), (2, 13)], tin)
    c |= {(x, 3): 'f6f8f8' for x in range(1, 15)} | {(x, 12): '6d7680' for x in range(2, 14)} | {(x, 2): '98a2ab' for x in range(3, 13)}
    c |= {(x, 5): 'a8e0ff' if x < 8 else '4a5a68' for x in (2, 5, 10, 13)} | {(x, 10): '6cc0ff' for x in (3, 5, 10, 12)}
    return c | {(7, 7): '2c426a', (8, 7): '3c5684', (7, 8): '24365a', (8, 8): '2c426a', (6, 7): '98a2ab', (9, 8): '98a2ab', (7, 6): '98a2ab', (8, 9): '6d7680', (7, 9): '6d7680', (8, 6): 'c3cbd1', (6, 8): '98a2ab', (9, 7): '98a2ab'}


@art('0a0d13')
def devourer():
    dark = '161c26 26303e 3a4859 566779 7d92a6'
    c = solid([(0, 5), (3, 1.5), (13, 1.5), (16, 5), (16, 7), (0, 7)], dark) | solid([(0, 9.5), (16, 9.5), (15, 12), (12, 14.6), (4, 14.6), (1, 12)], dark)
    c |= {(x, y): ('2a62b8', '4c92e8', '2a62b8')[y - 7] if 3 < x < 12 else '101826' for x in range(1, 15) for y in range(7, 10)}
    c |= {(x, 7): 'e8dfc4' for x in (2, 4, 5, 8, 11, 13)} | {(x, 8): 'c4b896' for x in (4, 11)} | {(x, 9): 'e8dfc4' for x in (3, 6, 7, 10, 12)}
    return c | {(3, 4): '7d92a6', (4, 3): '7d92a6'}


@art('1a1010')
def alukah():
    c = ring('3a2c2c 5a4644 7f6a66 a8948c cdbcb0', 7.5, 6.5, 4.1, 6.3)
    for k in range(9):
        a = k / 9 * math.tau
        c[round(7.5 + math.cos(a) * 3.5), round(6.5 + math.sin(a) * 3.5)] = 'f4ecd8'
    return c | {(7, 13): '8c0f18', (7, 14): 'd4202a', (8, 14): '8c0f18', (7, 15): '8c0f18', (8, 13): 'ff6a5a', (7, 12): '8c0f18'}


@art('17191d')
def knife_of_the_binding():
    c = blade(9, 'b8bec4', '90989f', '6a727a', 6, 9)
    c.pop((13, 1), None), c.pop((12, 3), None)
    c |= line((5, 10), (2, 13), colours='8a6a44 5b3f25', width=2) | {(4, 9): '535d68', (5, 9): '78838e', (6, 11): '535d68', (5, 11): '535d68'}
    return c | line((3, 14), (6, 13), (9, 15), (11, 13), colours='c0a070 93744a')


@art('2a1a08')
def brass_choir():
    brass = '3d2a10 6d4d1c a0762c cfa348 f4d68a'
    c = {}
    for x0, y0, x1, y1 in ((5, 9, 1, 5), (6, 9, 4, 2), (7, 9, 7, 1), (9, 9, 10, 2), (10, 9, 14, 5)):
        c |= line((x0, y0), (x1, y1), colours='cfa348 a0762c') | solid(round_(x1 + .5, y1 + .5, 1.7), brass) | {(x1, y1): '24080a', (x1 + 1, y1): '24080a', (x1, y1 + 1): '4a1214'}
    c |= solid([(3, 9), (13, 9), (14, 12), (12, 15), (4, 15), (2, 12)], brass)
    return c | {(6, 12): '3f5a46', (7, 13): '3f5a46', (11, 11): '3f5a46'}


@art('0c0f14')
def battery():
    ink = {'k': '0a0a0d', 'W': 'd3dade', 'w': '98a2a9', 's': '76848f', 'm': '566473', 'd': '2b343f', 'r': '5f3a34', 'G': '868e68', 'g': '5e6547', 'e': '383d2c', 'c': '857e5a', 'C': '5b5538', 'B': 'f4d68a', 'b': 'cfa348', 'a': '8a6426', 'v': 'c4b89c', 't': '8c3a24'}
    rows = ('................',
            '......WwkwW.....',
            '.Ww....swd....wW',
            'Wwkm...rrd...mkw',
            '.wmrm..smd..mrmw',
            '...msm.smd.msd..',
            '....msdWwwdsd...',
            'wsm..msdddmd..sw',
            '.msmd.sWwwd.dmd.',
            '...GGGGGGGggg...',
            '..CeeeBbbaeeeBt.',
            '..ccdBvvvadCebB.',
            '..cCdbvkkadCeBt.',
            '..cCdbvvkadCebB.',
            '..eeeedaakeeeBt.',
            '................')
    return {(x, y): ink[ch] for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != '.'}


@art('2f1d0e')
def fletchers_pattern():
    c = solid([(1, 2), (6, 1), (14, 2), (15, 8), (14, 14), (8, 15), (2, 14), (1, 8)], '8a6236 ac8048 c89c60 dcb67c ecce9c')
    for x in (3, 7, 11):
        for y in range(4, 12):
            c.pop((x, y), None)
        for p in ((x - 1, 5), (x + 1, 5), (x - 1, 11), (x + 1, 11)):
            c.pop(p, None)
    return c


@art('1c2027')
def shield_of_faith():
    c = {(x, y): 'b4ae9e' if y % 2 else 'dcd7ca' for x in (6, 7, 8, 9) for y in list(range(0, 3)) + list(range(13, 16))}
    c |= solid(round_(7.5, 7.5, 6.6, 6.1), STEEL) | solid(round_(7.5, 7.5, 4.4, 4), WHITE, rough=0)
    return c | {(7, 5): 'f0cc6e', (7, 6): 'd6a03c', (8, 6): 'f0cc6e', (6, 7): 'd6a03c', (7, 7): 'fff0b0', (8, 7): 'f0cc6e', (6, 8): 'a0681e', (7, 8): 'f0cc6e', (8, 8): 'd6a03c', (7, 9): 'a0681e'}


@art('0a0707')
def burner():
    c = {k: v for k, v in ring('1c1414 352828 57423e 80655c a88a7c', 7.5, 9, 3.4, 6).items() if not (5 < k[0] < 10 and k[1] < 7)}
    return c | {(7, 2): 'ffd060', (6, 3): 'f0541e', (7, 3): 'fff0a0', (8, 3): 'ff9a3a', (7, 4): 'ff9a3a', (8, 4): 'e8301a', (6, 4): 'e8301a', (7, 5): '9a1c12', (9, 1): '5a2a24', (5, 1): '3a1c1a'}


@art('23292f')
def weather_eye():
    c = solid(round_(7.5, 7.5, 6.6), '6a747e 8c98a2 b0bbc4 d0d8de f2f6f8')
    return c | rows('4a545e 5e6a74 78848e', '..221.. .22112. 2211110 .10000.', 4, 5) | {(6, 10): '5e80a8', (8, 11): '5e80a8', (10, 10): '5e80a8', (4, 3): 'ffffff', (5, 3): 'ffffff', (4, 4): 'ffffff'}


@art('101215')
def canary():
    c = line((7, 0), (7, 1), colours='a3adb6')
    c |= {(x, y): '78838e' if x < 7 else '4e5966' for y in range(2, 14) for x in range(2, 13) if (x % 3 == 1 or x in (2, 12) or y in (5, 13)) and round_(7, 8, 5.7 if y > 5 else 6, 6.4 if y < 8 else 9)(x, y)}
    c |= solid([(1, 13), (14, 13), (14, 15.5), (1, 15.5)], IRON)
    return c | rows('b98a14 e6b820 ffe04a fff3a0', '.23. .322 1221 .110', 5, 7) | {(4, 8): 'f08a28', (6, 7): '14100a', (6, 11): 'b8621a'}


for state, hot in (('', 'ffd060 ff9a3a e8541e'), ('_low', 'e8703a b03a1c 7a2414'), ('_out', '9a9490 726c6a 524c4c')):
    if state or True:
        def coal(hot=hot, state=state):
            a, b, d = hot.split()
            c = line((14, 1), (8, 7), colours='c99349 9c6a30') | line((15, 4), (10, 9), colours='9c6a30 6d471f') | {(12, 4): 'edc27e', (13, 3): 'edc27e', (12, 5): '6d471f'}
            c |= solid(round_(5.5, 10.5, 3.9), f'{d} {d} {b} {b} {a}', rough=.8, seed=3) | {(8, 7): 'edc27e', (9, 10): 'c99349', (9, 9): 'c99349', (7, 6): 'c99349', (6, 6): '9c6a30'}
            outlined('seraphs_coal' + state, c, lambda k: '2a0e08')
        ART['seraphs_coal' + state] = coal


for left in range(7):
    def bough(left=left):
        c = line((2, 14), (6, 10), (9, 6), (11, 1), colours='7f5b37 5b3f25')
        for i, (x, y, k) in enumerate(((9, 0, 1), (4, 2, -1), (11, 4, 1), (2, 6, -1), (9, 8, 1), (3, 10, -1))):
            stem = (8, 5) if i in (1,) else (10, 5) if i == 2 else (6, 9) if i == 3 else (8, 8) if i == 4 else (5, 11) if i == 5 else (10, 2)
            if i < left:
                c |= {(x + a, y + b): v for (a, b), v in rows('a86f1f e0a93a ffe28c fff4c0', '.231. 23221 .110.' if k > 0 else '.132. 12332 .011.').items()}
            else:
                c.setdefault(stem, '5b3f25')
        outlined('golden_bough' + (f'_{left}' if left < 6 else ''), {p: v for p, v in c.items() if 0 <= p[0] < 16 and 0 <= p[1] < 16}, lambda k: '3a240c')
    ART[f'golden_bough_{left}'] = bough


@art('5a2208')
def michaels_sword():
    c = {}
    for i in range(10):
        c |= {(4 + i, 9 - i): 'ffb838' if i % 3 else 'f58a1f', (3 + i, 9 - i): 'f58a1f' if i % 3 != 1 else 'e0601a'}
        if i % 3 == 1:
            c |= {(3 + i, 8 - i): 'ffb838', (2 + i, 8 - i): 'e0601a'}
    c |= blade(11, 'ffffff', 'e6ecf0', 'b4c0ca', 5, 10)
    c |= {(3, 9): 'ffe28c', (4, 10): 'e0a93a', (5, 11): 'e0a93a', (6, 12): 'a86f1f', (4, 11): 'a86f1f', (3, 12): '8a6a44', (2, 13): '5b3f25', (1, 14): 'e0a93a'}
    return c


@art('2a1a0c')
def twin_pillars():
    c = {}
    for x in (1, 10):
        c |= {(x + i, y): ('edc27e', 'c99349', '9c6a30', '6d471f', '5a3a1a')[i + (x == 10 and i < 0)] for i in range(4) for y in range(5, 14)} | {(x + i - 1, 14): '9c6a30' for i in range(6)} | {(x + i, 4): 'edc27e' for i in range(4)}
        c |= {(x + 1, y): 'ffe28c' for y in range(6, 13, 2)}
    c |= rows('c0baac efece2 ffffff', '2.12 1221', 1, 2) | rows('7a1f1a c03a2a e87a5a', '1.21 1210', 10, 2)
    return c | {(7, y): 'fffbe0' if y % 2 else 'ffe28c' for y in range(4, 14)} | {(8, y): 'ffe28c' if y % 2 else 'fffbe0' for y in range(4, 14)}


@art('3a0c08')
def phoenix_feather():
    c = {}
    red = ('7a1812', 'b8281a', 'e04a20', 'f57a2a', 'ffae44', 'ffdc80', 'fff8d0')
    pts = [(3, 15), (3, 12), (4, 9), (6, 6), (9, 4), (12, 4), (14, 6), (13, 9), (10, 9)]
    n = 0
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        for i in range(4):
            x, y = x0 + (x1 - x0) * i / 4, y0 + (y1 - y0) * i / 4
            k = min(6, n * 7 // 32)
            wide = 0 if n < 4 else 1.7 if n < 20 else 1.2
            for a in range(-2, 3):
                if abs(a) <= wide:
                    dx, dy = y1 - y0, x0 - x1
                    d = math.hypot(dx, dy)
                    c[round(x + dx / d * a), round(y + dy / d * a)] = red[max(0, min(6, k + (a > 0) - (a < 0)))]
            n += 1
    return c | {(9, 9): 'fff8d0', (9, 10): 'ffdc80', (8, 11): 'ffae44', (11, 12): 'ffae44', (6, 3): 'ffdc80'}


for name, spent in (('sun_disc', False), ('sun_disc_spent', True)):
    def sun(name=name, spent=spent):
        c = line((2, 1), (4, 6), colours='e0a93a a86f1f') | line((13, 1), (11, 6), colours='a86f1f e0a93a')
        for x in range(16):
            for y in range(5, 13):
                if math.hypot(x - 7.5, y - 12.4) <= 7:
                    c[x, y] = ('e8301a' if math.hypot(x - 7.5, y - 12.4) > 6 else '1a1014') if spent else ('fffbe0' if y > 10 else 'ffe28c' if y > 8 else 'c98a2c' if x < 8 else 'a86f1f')
        c |= {(x, 13): '5a2a1c' if spent else 'e0a93a' for x in range(0, 16)}
        outlined(name, c, lambda k: '3f2608')
    ART[name] = sun


@art('24272b')
def jacobs_ladder():
    c = solid([(1, 7), (4, 2), (12, 1.5), (15, 6), (15, 11), (11, 14.6), (4, 14.6), (1, 11)], '5a5e63 797e84 989da2 b8bcc0 dcdfe1')
    c |= {(5, y): 'ffe28c' for y in range(2, 14)} | {(10, y): 'e0a93a' for y in range(2, 14)}
    return c | {(x, y): 'fff4c0' if x < 8 else 'e0a93a' for y in (3, 5, 7, 9, 11, 13) for x in range(6, 10)}


@art('2a1c1a')
def twin_bands():
    c = ring('55585c 73777c 92969b b2b6ba dadde0', 5.5, 6, 2.7, 4.9)
    r = ring('7a3c2c b0644c dc8c6c f4b494 ffdcc4', 9.8, 9.6, 2.7, 4.9)
    c |= {k: v for k, v in r.items() if not (k in c and k[1] < 8 and k[0] > 8)}
    return c


@art('120a08')
def gold_lacquer():
    c = solid(lambda x, y: round_(7, 9, 7, 5.4)(x, y), '0f0a0c 1d1518 30242a 4a3a42 7a6670')
    c |= solid(round_(7, 7.4, 5.4, 2.7), 'a86f1f e0a93a ffe28c fff4c0 fffbe0')
    return c | line((14, 0), (8, 7), colours='c0503a 8a2c22') | {(7, 8): 'fff4c0', (8, 7): '5a3a12', (9, 6): '3a2412'} | {(3, 7): 'fffbe0'}


@art('0c2420')
def peacock_feather():
    c = line((7, 15), (7, 9), colours='8fae6a 5a7a48')
    green = ('14594a', '1f8262', '43ad7c', '86d8a0')
    for x in range(16):
        for y in range(1, 13):
            d = math.hypot((x - 7.3) / 4.8, (y - 5.5) / (5 if y < 6 else 7))
            if d <= 1:
                c[x, y] = ('1a0c30' if d < .22 else '2a3cc0' if d < .45 else '3fa8d8' if d < .56 else 'e8b440' if d < .75 else green[(x * 2 + y) % 3 + (x < 7)])
    return c


for step in range(4):
    def votive(step=step):
        c = solid([(3, 6), (13, 6), (12, 14.6), (4, 14.6)], '5a0c10 8f1a1c c83028 ee6048 ffa080')
        c |= {(x, 6): 'ffe28c' if x < 8 else 'e0a93a' for x in range(3, 13)} | {(x, 14): '8f1a1c' for x in range(4, 12)}
        top = 4 + step * 2
        c |= {(x, y): ('fffbe8' if x < 7 else 'eee4c4' if x < 9 else 'd0c29a') if y < 6 else 'ff9a70' for x in range(5, 11) for y in range(top, 13) if y != 6}
        c |= {(7, top - 1): 'fffbe0', (8, top - 1): 'ffd060', (7, top - 2): 'fff0a0', (8, top - 2): 'ffb03a', (7, top - 3): 'ffc84a', (7, top - 4): 'ff9a3a'}
        outlined('votive_candle' + (f'_{step}' if step else ''), {k: v for k, v in c.items() if k[1] >= 0}, lambda k: '3a0a0a')
    ART[f'votive_candle_{step}'] = votive


@art('3f2608')
def half_a_crown():
    c = solid([(1, 14.6), (1, 5), (2, 2), (4, 7), (6, 1), (8.6, 7), (8.6, 14.6)], GOLD)
    c |= {(9, y): '8a7a6a' if y % 3 else '5a4e44' for y in range(7, 15)} | {(x, 12): '7a4a14' for x in range(1, 9)} | {(3, 10): 'c02a2a', (6, 10): '2a6ac0', (6, 1): 'fffbe0', (2, 2): 'fffbe0'}
    return at(3, 0, c)


@art('24100a')
def full_quiver():
    c = solid([(4, 6), (11, 4), (14, 13), (12, 15), (8, 15)], '4a2212 74381c 9c5228 c07842 e0a46c')
    c |= line((3, 7), (11, 5), colours='ffe28c e0a93a') | line((8, 14), (13, 12), colours='e0a93a a86f1f')
    return c | line((7, 5), (6, 1), colours='c0995a 8a6a3c') | rows('a86f1f e0a93a ffe28c', '2.1 211 210 .1.', 5, 0)


@art('1c120a')
def crown_of_the_wood():
    bark = '34241a 4d3724 6a4e34 8a6a48 ab8a62'
    c = {k: v for k, v in solid(lambda x, y: round_(7.5, 10, 7.2, 4.2)(x, y) and not round_(7.5, 8.6, 5, 2)(x, y), bark, rough=.8, seed=2).items()}
    for x, h in ((1, 5), (3, 2), (6, 3), (9, 1), (12, 3), (14, 5)):
        c |= line((x, h), (x + (x < 8) - (x > 8), 8), colours='8a6a48 5b3f25')
    c |= rows('a86f1f e0a93a ffe28c', '.22 221 11.', 3, 9) | rows('a86f1f e0a93a ffe28c', '21. 221 .10', 10, 8) | {(7, 11): '120c0a', (8, 11): '120c0a', (7, 12): '120c0a', (8, 12): '2a1c14', (9, 12): 'ffe28c', (9, 11): 'e0a93a', (10, 13): 'a86f1f'}
    return c


@art('0a090d')
def black_sun():
    c, r = {}, random.Random(9)
    for x in range(16):
        for y in range(16):
            d, a = math.hypot(x - 7.5, y - 7.5), math.atan2(y - 7.5, x - 7.5)
            edge = 5.6 + .9 * math.sin(a * 5 + 1) * math.sin(a * 2)
            if d < edge - .9:
                c[x, y] = '08070b'
            elif d < edge + .05 or d < edge + .7 and r.random() < .3:
                c[x, y] = r.choice(('f4eee0', 'dcd2e6', 'b8acc8'))
    return c


@art('0c140c')
def mithridates_stomach():
    c = solid(lambda x, y: round_(7, 9.4, 5.8, 5.2)(x, y) or round_(10, 5.6, 3.2, 2.8)(x, y), '10241a 1c3a26 2c5636 4a7c4a 9ac08a')
    c |= rows('6a3a2a a8603e d8a070 e8e0c4', '.121. 12221 ..3.. ..3..', 5, 8)
    return c | line((11, 3), (12, 0), colours='4a7c4a 2c5636', width=2) | {(4, 6): 'dcf0c8', (4, 7): '9ac08a', (9, 5): 'dcf0c8'}


@art('4a2c24')
def offending_eye():
    c = solid(round_(7.5, 7, 7.2, 5.4), 'a87e6c c69e8a dcbaa6 eed4c4 fae8dc') | {(x, y): '140608' for x in range(16) for y in range(16) if round_(7.5, 7, 4.8, 3)(x, y)}
    c |= {(x, y): ('fada5a' if x in (7, 8) else 'be1e22' if x in (6, 9) else '6e1014') for x in range(4, 12) for y in (7, 8) if round_(7.5, 7, 4.8, 3)(x, y)} | {(7, 7): '140608', (7, 8): '140608'}
    return c | {(8, 11): '96c8e2', (8, 12): '96c8e2', (8, 13): 'd8f0fa', (7, 13): '96c8e2', (8, 14): '5e94b8'}


@art('030506')
def dispersion():
    c = {}
    for i in range(9):
        a = math.radians(-90 + (i - 4) * 27)
        for r in range(3, 9 - i % 2):
            x, y = 7.5 + math.cos(a) * r, 10 + math.sin(a) * r * 1.05
            for j in (0, 1):
                c[round(x) + j, round(y)] = ('3f6e5e' if r == 7 else '20343a' if j == 0 else '10161a') if (r + i) % 4 else '6aa890' if r > 5 else '2a443c'
    return c | {(x, y): '10161a' if y > 12 else '1a2726' for x in range(3, 13) for y in range(11, 14)} | {(x, 11): '48705e' for x in range(4, 12, 2)}


for state in ('', '_serpent', '_blossom', '_blood'):
    def rod(state=state):
        c = line((1, 15), (5, 10), (7, 9), (13, 2), colours='a09888 857c6e 6b6256', width=2) | {(4, 11): 'c8c0b0', (8, 8): 'c8c0b0', (11, 5): '4e473e'}
        c |= {'': {(9, 3): '6aa048', (8, 2): '9ad070', (8, 3): '3c6a2c', (9, 4): '3c6a2c'}, '_serpent': {(9, 3): 'f0c83a', (10, 3): '140f0a', (9, 2): '6aa048', (8, 3): '3c6a2c', (10, 2): '6aa048', (11, 3): 'f0c83a', (9, 4): '3c6a2c', (10, 4): '3c6a2c'},
              '_blossom': {(8, 3): 'ffffff', (9, 2): 'f8e8ee', (10, 3): 'ffffff', (9, 4): 'f8dce6', (9, 3): 'f0c83a', (8, 1): 'ffffff', (7, 2): 'f8dce6', (12, 6): '6aa048'}, '_blood': {(9, 4): 'd4202a', (9, 5): '8c0f18', (9, 6): 'd4202a', (9, 7): '8c0f18', (8, 4): '8c0f18', (9, 9): 'd4202a', (9, 3): 'ff6a5a'}}[state]
        outlined('aarons_rod' + state, c, lambda k: '241f1a')
    ART['aarons_rod' + state] = rod


@art('33302c')
def coat_of_skins():
    c = solid([(2, 3), (13, 2), (15, 6), (14, 14.6), (2, 14.6), (0, 9)], '7a7268 989084 b4ac9e cec6b8 e4dece') | {(x, 8): '7a7268' for x in range(1, 15)} | {(x, 9): 'e4dece' for x in range(1, 14)}
    c |= {(x, 11 + (x % 3 == 0)): '4a443c' for x in range(3, 14, 2)} | {(9, y): '4a443c' for y in range(4, 8, 2)}
    return c | line((3, 13), (12, 3), colours='fffbe8 e4d8bd') | line((12, 3), (15, 1), (14, 6), (15, 11), colours='6a2a22 8a3a30')


def sling(wood, grip):
    c = line((1, 6), (4, 3), (8, 2), (12, 3), (15, 6), colours=wood, width=1) | line((1, 7), (4, 4), (8, 3), (12, 4), (15, 7), colours=wood)
    c |= {(x, y): grip.split()[(x - 6 + y) % 3] for x in range(6, 10) for y in range(9, 15)}
    return c


@art('0c0a10')
def void_sling():
    c = sling('5a6672 3a444f 222830', '2a3037 434c56 1c2027') | line((3, 12), (4, 7), colours='66717c 434c56') | line((12, 12), (11, 7), colours='434c56 2a3037')
    return c | solid(round_(7.5, 7, 2.7), '3a1466 6a2ab0 9a4ae0 c890ff f4e0ff')


@art('1a100a')
def pearl_sling():
    c = sling('a37c50 7f5b37 5b3f25', '7f5b37 5b3f25 6b4a2c')
    c |= solid([(4, 6), (11, 6), (12, 9), (11, 13), (4, 13), (3, 9)], '1e3c3a 365f5a 588a7e 86b8a6 c8ecdc') | {(7, 4): 'c2ac80', (8, 4): '8f7a57', (7, 5): '8f7a57', (8, 5): '6b5230'}
    return c | {(5, 9): 'e0a0ff', (6, 9): 'c86eff', (9, 9): 'e0a0ff', (10, 9): 'c86eff', (6, 10): '5a1e90', (10, 10): '5a1e90', (5, 10): 'c86eff', (9, 10): 'c86eff'}


@art('14100e')
def iron_road():
    c = {}
    for x in range(16):
        y = 3 + round(((x - 7.5) / 7.5) ** 2 * -3 + 3)
        if x % 3 == 1:
            c |= {(x + i, y + j): ('9a744c', '7c5a3a', '5b3f27')[i + (j > 5)] for i in (0, 1) for j in range(-1, 8)}
        c |= {(x, y): 'dbe2e6', (x, y + 1): '78838e', (x, y + 5): 'dbe2e6', (x, y + 6): '78838e'}
    c |= {(x, y): 'edc27e' if x == 5 or y == 4 else '9c6a30' if x == 10 or y == 13 else '1c1410' for x in range(5, 11) for y in range(4, 14) if x in (5, 10) or y in (4, 13) or x in (6, 9) and y in (5, 12)}
    return c | {(x, 9): 'c99349' for x in (6, 7, 8)}


@art('2a2834')
def rending_blade():
    c = {}
    for i in range(12):
        x, y = 3 + i, 12 - i
        c |= {(x, y): '0a0812' if i > 0 else '3a3448', (x, y - 1): 'f6f4ff', (x + 1, y): 'c8c4dc'}
    return c | {(1, 9): '8a86a4', (2, 10): 'b4b0cc', (3, 11): '8a86a4', (4, 12): '8a86a4', (5, 13): 'b4b0cc', (6, 14): '6a6684', (2, 13): '3a3448', (1, 14): '4e4862', (0, 15): '8a86a4'}


@art('1d1f22')
def anchor_stone():
    c = solid([(1, 8), (3, 3), (12, 2), (15, 7), (15, 13), (12, 15), (3, 15), (0, 12)], '3c3f44 565a60 72777e 90959b b0b4b8', rough=.9, seed=4)
    return c | {(7, y): '0a0812' if y < 7 else ('b6a2f0', '7a60d0')[y % 2] for y in range(2, 11)} | {(8, y): '1a142c' if y < 6 else ('dcd0ff', 'a890e8')[y % 2] for y in range(2, 11)}


@art('1c120a')
def passing_bell():
    c = solid([(8, 4), (12, 7.6), (9, 12), (10, 15), (0, 6.5), (4, 7)], '4a3216 74501f a07630 c89c4a f0d08a') | line((11, 5), (15, 1), colours='7f5b37 5b3f25', width=2)
    c |= line((1, 7), (9, 15), colours='f0d08a c89c4a') | solid(round_(3.4, 12.6, 1.7), IRON)
    return c | {(11, 6): '24222a', (12, 6): '24222a', (12, 7): '35323c', (13, 8): '24222a', (13, 9): '35323c', (12, 10): '24222a', (13, 7): '24222a', (12, 9): '24222a'}


def glove(ramp, x=0, y=0):
    return at(x, y, solid([(3, 14.6), (3, 9), (0, 6), (1, 4.6), (4, 6.4), (4, 1.5), (11, 1), (12, 3), (11.6, 14.6)], ramp))


@art('26272b')
def second_hand():
    ghost = {k for k in glove(WHITE, 3, 0) if k[0] < 16}
    c = {k: 'd4dae2' if (k[0] + k[1]) % 2 else 'aab2be' for k in ghost if any((k[0] + a, k[1] + b) not in ghost for a, b in ((1, 0), (-1, 0), (0, -1), (0, 1)))}
    c |= glove('4a4b4f 64666b 81848a a0a3a8 c2c5ca', 0, 1)
    return c | {(6, y): '4a4b4f' for y in range(3, 8)} | {(8, y): '4a4b4f' for y in range(3, 8)} | {(x, 12): '4a4b4f' for x in range(3, 11)}


for name, order in (('sealed_hand', False), ('sealed_hand_order', True)):
    def sealed(name=name, order=order):
        c = glove('0c0b0f 17151b 24212a 3a3644 5c566a') | {(6, y): '0c0b0f' for y in range(2, 7)} | {(8, y): '0c0b0f' for y in range(2, 7)}
        c |= solid(round_(7.5, 10, 2.3), '5c0d12 8f1a1e c22e2c ee6a58') | {(7, 10): '5c0d12'}
        if order:
            c |= {(x, y): 'f4ecd0' if (x + y) % 3 else 'cbbb90' for x in range(9, 15) for y in range(0, 4) if x - y < 13 and x + y > 9} | {(11, 1): '6a5a44', (12, 2): '6a5a44'}
        outlined(name, c, lambda k: '6b6478')
    ART[name] = sealed


@art('48454f')
def beak():
    c = solid([(7, 1), (12, 1), (15, 4), (15, 13), (9, 14), (7, 10), (3, 11), (0, 14.6), (0, 12), (3, 8), (6, 6.4), (6, 3)], '0f0f12 1c1b21 2c2b33 403f4a 66646f')
    return c | solid(round_(9.4, 5.4, 2.4), '5a4628 8a6c3e b8965c') | {(9, 5): 'e2e8ce', (10, 5): 'a8b096', (9, 6): 'a8b096', (10, 6): '6e765e'} | {(x, 9): '6d4327' for x in range(12, 16)} | {(2, 10): '66646f', (1, 12): '66646f'}


FINGERS = ((2, 9), (4, 5), (7, 4), (9, 5), (12, 7))
BURNS = [FINGERS[i] for i in (4, 2, 3, 1, 0)]

for used in range(5):
    def glory(used=used):
        c = solid([(4, 15), (4, 9), (12, 9), (12, 15)], '4a4c46 66685e 84867a a2a496 c0c2b4')
        for x, h in FINGERS:
            i = BURNS.index((x, h))
            top = h + 3 if i < used else h
            c |= {(x + j, y): ('a2a496', '66685e')[j] for j in (0, 1) for y in range(top, 11)}
            c[x, top] = '1a1612' if i < used else 'c0c2b4'
        x, h = BURNS[used]
        c |= {(x, h - 1): 'f4fcff', (x + 1, h - 1): '9ad8ff', (x, h - 2): '9ad8ff', (x + 1, h - 2): '4a9cf0', (x, h - 3): '4a9cf0'} | {(x0, 12): '4a4c46' for x0 in range(5, 12, 2)}
        outlined('hand_of_glory' + (f'_{used}' if used else ''), c, lambda k: '1e1f1b')
    ART[f'hand_of_glory_{used}'] = glory


@art('3c0608')
def red_tape():
    c = solid(round_(6.5, 7, 6.4), '6e0e12 a01a1c cc2c28 ea5444 ff9080') | {k: v for k, v in ring('ff9080 cc2c28 a01a1c 6e0e12', 6.5, 7, 3.4, 4.2).items()}
    c |= {(x, y): '2a1410' if math.hypot(x - 6.5, y - 7) < 1.4 else 'b99a6a' for x in range(4, 10) for y in range(5, 10) if math.hypot(x - 6.5, y - 7) < 2.4}
    return c | line((11, 11), (13, 13), (15, 12), colours='ea5444 cc2c28') | line((10, 12), (12, 14), (15, 13), colours='a01a1c cc2c28')


@art('0e1218')
def sidearm():
    steel = '1f2833 32404f 4a5c70 6e8298 a0b4c8'
    c = solid([(0, 2), (8, 2), (13, 4), (13, 8), (8, 8), (0, 5.4)], steel) | solid([(9, 7), (14, 7), (15.6, 14.6), (11, 14.6)], '3f2412 5f3a1e 83552e a87848')
    c |= {(8, y): '1f2833' for y in (3, 4, 5, 6)} | {(10, y): '6e8298' for y in (4, 5, 6)} | {(6, 8): '32404f', (6, 9): '32404f', (7, 10): '32404f', (8, 10): '32404f', (13, 3): '6e8298', (14, 3): '32404f', (0, 1): '6e8298'}
    return c | tag(2, 11) | {(5, 10): 'c0a070'}


@art('14181c')
def poison_cylinder():
    c = {(x, y): ('a9b4bd', 'c3ccd2', '8a96a0', '6a757f', '4e5966', '3c4650')[x - 5] for x in range(5, 11) for y in range(5, 15)} | {(x, 4): '6a757f' for x in range(6, 10)}
    c |= {(7, 3): 'a9b4bd', (8, 3): '6a757f', (7, 2): '6a757f', (8, 2): '4e5966'} | {(x, 1): 'c0402c' if x % 2 else '8a2418' for x in range(4, 12)}
    c |= {(x, y): ('ffe05a', 'f0c020', 'f0c020', 'd8a818', 'b88a10', '94700c')[x - 5] for x in range(5, 11) for y in (7, 8)} | {(9, 11): '3c4650', (8, 12): '4e5966', (6, 10): 'dbe2e6'}
    return c | tag(1, 10)


@art('2f1c0c')
def winged_sandals():
    c = {(x, y): ('d9ab78', '93613a')[y - 13] for x in range(1, 13) for y in (13, 14)} | line((3, 12), (6, 9), colours='edc27e c99349') | line((6, 12), (8, 6), colours='edc27e c99349') | line((9, 12), (11, 5), colours='c99349 9c6a30')
    c |= {(x, 8): 'c99349' for x in range(7, 12)} | {(x, 5): 'edc27e' for x in range(7, 12)} | {(11, y): '9c6a30' for y in range(5, 13)}
    return c | rows('6d471f 9c6a30 c99349 edc27e fff0c4', '..34 .344 3432 .321 342. .31. 21..', 11, 1)


@art('252b34')
def helmet_of_salvation():
    c = {k: v for k, v in solid(lambda x, y: round_(7.5, 6, 7, 4.4)(x, y) and not round_(7.5, 4.6, 5, 2)(x, y), STEEL).items()}
    c |= solid([(1, 7), (6, 9), (6, 13), (3, 15), (1, 12)], WHITE) | solid([(12, 8), (15, 7), (14.6, 12), (12, 13)], '9a9486 b4ae9e d0cabc')
    return c | at(7, 7, FLAME)


@art('2a1a0c')
def clerks_crown():
    c = {(x, y): ('edc27e', 'c99349', 'c99349', '9c6a30', '6d471f')[y - 9] for x in range(1, 15) for y in range(9, 14)}
    for i, x in enumerate((1, 5, 9, 12)):
        c |= {(x + a, y): ('fffbe0' if a == 0 else 'ffd060') if i == 1 else ('edc27e' if a == 0 else '9c6a30') for a in range(3) for y in range(4 if i == 1 else 5, 9) if x + a < 15}
    return c | {(7, 10): '8a4a20', (8, 10): '743c18', (7, 11): '743c18', (8, 11): '5c2e10', (6, 10): '6d471f', (9, 11): '6d471f', (7, 12): '5a3a1a', (8, 12): '5a3a1a'}


@art('0c0e0a')
def poisoner():
    c = solid(lambda x, y: round_(6.4, 6, 6, 5.2)(x, y) and not round_(6.4, 5, 3.8, 2.6)(x, y), '1c2018 2c3226 424a38 5e684e 8a9674')
    c |= line((11, 7), (14, 8), (14, 11), (12, 13), colours='f0e8c8 d0c49a a89a70') | {(12, 8): 'd0c49a', (13, 10): 'f0e8c8', (13, 9): 'd0c49a'}
    return c | {(11, 14): 'd8f060', (11, 15): '8aa82c', (12, 15): 'b0d03c'}


for name, full in (('brazen_vessel', False), ('brazen_vessel_full', True)):
    def vessel(name=name, full=full):
        c = solid(lambda x, y: round_(7.5, 9.6, 6.6, 5.2)(x, y) or 5 <= x <= 10 and 3 <= y <= 5, '3a2a12 66491c 8f6a2a b48c42 dcb86c') | {(x, 4): 'dcb86c' if x < 8 else '8f6a2a' for x in range(4, 12)}
        c |= solid([(5.6, .6), (10, .6), (10.4, 3), (5, 3)], '4a4e56 6a7078 8c929a b0b6bc')
        c |= {(x, y): (('fff4b0', 'ffc84a') if full else ('3a2a12', '4e3816'))[(x + y) % 2] for x, y in ((2, 8), (2, 9), (4, 8), (5, 9), (4, 10), (7, 8), (7, 9), (7, 10), (8, 8), (10, 8), (10, 9), (11, 10), (13, 8), (13, 9))}
        outlined(name, c, lambda k: '1c1208')
    ART[name] = vessel


@art('24222e')
def araphel():
    c = {}
    for x in range(16):
        for y in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            if 4.6 <= r <= 7.6:
                c[x, y] = '08070c' if r < 6.8 or x + y > 15 else 'c4cade' if x + y < 9 else '6a6c80'
    return c


@art('3f2608')
def golden_chain():
    c = {}
    for i, (x, y, m) in enumerate(((0, 11, '3a8cff'), (4, 7, 'e8302a'), (7, 4, 'fffbe0'), (11, 0, 'a060f0'))):
        o = rows(GOLD, '.332. 3...1 3...1 .211.' if i % 2 == 0 else '.33. 3..2 3..1 3..1 .11.', x, y)
        c |= {k: v for k, v in o.items() if k not in c or (k[0] + i) % 2} | {(x + (0 if i % 2 == 0 else 0), y + 1): m}
    return c


@art('4a2c1a')
def water_of_lethe():
    c = solid(round_(7.5, 8.6, 7.2, 6), '6b4028 94603e b98358 d8a87c f0ccA4'.lower())
    c |= {(x, y): '050508' for x in range(16) for y in range(16) if round_(7.5, 7.6, 5.4, 3.9)(x, y)}
    return c | {(x, y): '6b4028' for (x, y) in list(c) if c[x, y] == '050508' and (x, y - 1) in c and c[x, y - 1] != '050508' and False}


for phase in range(8):
    def mask(phase=phase):
        silver, c = '6f7b8e 98a4b4 c2ccd6 e6ecf0 ffffff', {}
        full = solid(round_(7.5, 7.5, 7.3), silver)
        for (x, y), v in full.items():
            u, w = (x - 7.5) / 7.3, (y - 7.5) / 7.3
            lit = phase == 0 or phase != 4 and u * (1 if phase < 4 else -1) < math.sqrt(max(0, 1 - w * w)) * math.cos(phase / 8 * math.tau)
            c[x, y] = v if lit else '2a3148' if u + w < -.4 else '1e2436'
        outlined('moon_mask' + (f'_{phase}' if phase else ''), c | {(x, y): '05060a' for x in (4, 5, 10, 11) for y in (6, 7)}, lambda k: '39435a')
    ART[f'moon_mask_{phase}'] = mask


@art('1e1236')
def sleepwalker():
    c = {}
    for y in (9, 11, 13):
        c |= {(x, y + (2 < x < 11)): ('bd9cf0', '8f66d0', '8f66d0', '6440a0')[x // 4 % 4] for x in range(1, 13)} | {(x, y - 1 + (2 < x < 11)): '3f2a66' for x in range(1, 13) if x in (1, 12)}
    c |= solid(round_(4, 5, 3.4, 2.4), '3f2a66 6440a0 8f66d0 bd9cf0 e4d0ff') | solid(round_(11, 5, 3.4, 2.4), '3f2a66 6440a0 8f66d0 bd9cf0')
    return c | {(3, 5): '1e1236', (4, 5): '1e1236', (11, 5): '1e1236', (12, 5): '1e1236', (7, 5): 'e4d0ff', (8, 5): 'bd9cf0', (7, 6): '8f66d0', (8, 6): '6440a0'} | line((9, 7), (13, 8), (14, 3), (15, 0), colours='bd9cf0 8f66d0')


@art('2a201c')
def coat_of_many_colours():
    c = {}
    stripes = ('f2f4f6', 'e2c25a', 'f07a28', '55514e', '5aa83a', '5ab4f0')
    shade = ('c4ccd4', 'b8963a', 'c0521a', '3a3634', '3d7c28', '3a86c8')
    for x in range(16):
        for y in range(1, 15):
            if 3 <= x <= 12 and not (y < 4 and 6 <= x <= 9) or y <= 6 and not 5 <= x <= 10 and (x > 0 and x < 15) and y > 1:
                k = min(5, max(0, (x - 2) // 2))
                c[x, y] = (stripes if x % 2 == 0 and y % 4 != 3 else shade)[k]
    return c | {(x, 14): 'e0a93a' for x in range(3, 13)} | {(x, 3): 'e0a93a' for x in range(6, 10)}


@art('2a2036')
def hermit():
    shell = '5e4e7c 8674a8 ac9acc d0c2e6 f0e8fc'
    c = {}
    for x, y in ((2, 12), (4, 13), (10, 13), (12, 12)):         # Legs folded over its belly, for it lies on its back.
        c |= line((x, y - 3), (x - (x < 7) + (x > 7), y), (x, y + 2), colours='ac9acc 8674a8')
    c |= solid(round_(7, 10, 4.6, 3.8), shell) | {(x, 9 + abs(x - 7) // 2): '5e4e7c' for x in range(4, 11)} | {(x, 11 + abs(x - 7) // 2): '5e4e7c' for x in range(5, 10)}
    c |= {k: v for k, v in solid(round_(11, 4.4, 4.4, 4), shell).items() if not (k[1] < 4 and abs(k[0] - 11.5 - (4 - k[1]) * .4) < 1)}
    return c | {(3, 4): 'ac9acc', (3, 5): '8674a8', (3, 6): '8674a8', (3, 3): '14101a', (5, 5): 'ac9acc', (5, 6): '8674a8', (5, 4): '14101a', (2, 7): 'ac9acc', (1, 7): 'd0c2e6', (0, 6): 'd0c2e6', (1, 8): '8674a8', (2, 6): 'd0c2e6'}


for gone in range(4):
    def silver(gone=gone):
        c = solid([(1, 14.6), (0, 10), (4, 5), (12, 5), (16, 10), (15, 14.6)], '4a1014 701c1e 942c2a b8463c d87460') | solid([(5, 5), (2, 1), (7, 3), (9, 1), (13, 1.6), (11, 5)], '4a1014 701c1e 942c2a b8463c') | {(x, 5): 'c0a070' for x in range(5, 11)}
        c |= {(x, y): '24080a' for x in range(4, 12) for y in range(8, 13) if abs(x - 7.5) + abs(y - 10) * .8 < 4.6}
        for i, (x, y) in enumerate(((8, 10), (5, 10), (7, 8), (9, 8))[:4 - gone]):
            c |= {(x, y): 'ffffff', (x + 1, y): 'c0ccd6', (x, y + 1): 'c0ccd6', (x + 1, y + 1): '7e8c9a'}
        outlined('twenty_pieces_of_silver' + (f'_{gone}' if gone else ''), c, lambda k: '20080a')
    ART[f'twenty_pieces_{gone}'] = silver


@art('060a12')
def tide_stone():
    c = {k: v for k, v in solid(round_(7.5, 9, 7, 5.8), '0f1a2c 1a2c46 28425f 40627e 7a9cb4', rough=.7, seed=6).items() if not round_(7.5, 9, 2.9, 2.6)(*k)}
    return c | {(x, 9): '9be4ef' for x in range(5, 11)} | {(x, y): '3fa6cd' for x in range(5, 11) for y in (10, 11) if round_(7.5, 9, 2.9, 2.6)(x, y)} | line((7, 3), (5, 0), colours='8b633a b98f58') | line((8, 3), (10, 0), colours='b98f58 8b633a')


@art('4c4a50')
def moon_boots():
    c = solid([(2, 1), (10, 1), (10, 6), (15, 8), (15, 12), (2, 12)], '8f8d92 b8b6ba dcdadc f5f4f4 ffffff')
    c |= {(x, y): 'b8b6ba' for (x, y) in list(c) if y in (4, 7, 10)} | {(x, y): ('8f8d92', '6c6a70')[(x + (y == 14)) % 2] for x in range(1, 16) for y in (13, 14)} | {(4, 2): 'e4f0ff', (12, 9): 'ffffff', (6, 5): 'e4f0ff'}
    return c


@art('1f2730')
def silver_swarm():
    c = {(x, y): ('e4eef4', 'a8bcc8', '8aa0ae', '6a7f8e')[(x - 5) * 4 // 6] for x in range(5, 11) for y in range(4, 15)} | {(6, y): '6b5230' if y else '8f7a57' for y in range(0, 3)} | {(x, y): ('c2ac80', '8f7a57', '6b5230')[x - 6 if x < 9 else 2] for x in range(6, 10) for y in range(0, 3)} | {(x, 3): 'a8bcc8' for x in range(6, 10)}
    c |= {(x, y): 'ffffff' for x, y in ((6, 12), (7, 10), (9, 9), (8, 7), (6, 7), (9, 13), (7, 13), (8, 11), (9, 5))} | {(x, y): '4e6070' for x, y in ((6, 10), (8, 9), (7, 6), (9, 11), (8, 13), (7, 8), (6, 6))}
    return c | tag(0, 9) | {(4, 9): 'c0a070'}


@art('1c2834')
def folding_boat():
    c = solid([(1, 6), (13, 5), (14, 14), (2, 15)], '3c5064 566f86 7690a6 9cb4c6 c8dae6') | {(x, 10): '3c5064' for x in range(2, 14)} | {(7, y): '566f86' for y in range(6, 15)} | {(x, 11): 'c8dae6' for x in range(2, 7)}
    return c | line((12, 6), (13, 3), (11, 1), colours='ffe28c e0a93a') | {(10, 1): 'fff4c0', (10, 2): 'e0a93a', (13, 5): 'a86f1f', (14, 3): 'a86f1f', (14, 4): 'a86f1f', (12, 1): 'e0a93a'}


@art('4a4334')
def pectoral_of_righteousness():
    c = {(x, y): 'b4ae9e' if x % 3 else 'dcd7ca' for x in (4, 5, 10, 11) for y in range(0, 4)} | {(x, y): 'e0a93a' if x + y < 17 else 'a86f1f' for x in range(2, 14) for y in range(3, 15)} | solid([(3, 4), (13, 4), (13, 14), (3, 14)], 'c0baac dcd7ca efece2 fbf9f2', rough=0)
    return c | at(6, 6, {(0, 3): 'a0681e', (1, 0): 'f0cc6e', (1, 1): 'd6a03c', (2, 1): 'f0cc6e', (0, 2): 'd6a03c', (1, 2): 'fff0b0', (2, 2): 'f0cc6e', (1, 3): 'f0cc6e', (2, 3): 'd6a03c', (1, 4): 'd6a03c', (3, 2): 'd6a03c', (1, 5): 'a0681e', (2, 4): 'a0681e'})


@art('140c14')
def bad_dream():
    c = solid(round_(7.5, 6.6, 7.2, 4.8), '2e1e28 4a303e 66465a 86627a a88a9c')
    c = {k: v for k, v in c.items() if k[1] < 9 + (1.4 if 4 < k[0] < 11 else 0)}
    c |= {(x, 9 if 3 < x < 12 else 8): ('f0d0ff' if 5 < x < 10 else 'a65cec') for x in range(1, 15)}
    for x in range(1, 15, 2):
        c[x, 10 + (3 < x < 12)] = '140c14'; c[x + (x > 8) - (x < 7), 11 + (3 < x < 12)] = '140c14'
    return c


@art('5e4a18')
def dulcineas_favour():
    y = '8f7430 b99a48 dcc070 f2e0a0 fff6d4'
    c = solid(round_(3.6, 4, 3.6, 2.8), y) | solid(round_(11.6, 4, 3.6, 2.8), y) | solid([(6, 6), (8, 6), (5, 15.6), (3, 13), (1, 14)], y) | solid([(8, 6), (10, 6), (15, 13), (12, 12.6), (11, 15.6)], y)
    return c | {(3, 4): '5e4a18', (4, 4): '8f7430', (12, 4): '5e4a18', (11, 4): '8f7430'} | rows(y, '33 32 21', 7, 3)


@art('1a140c')
def stayed_moon():
    c = solid(round_(7.5, 6.6, 5.2), '6f7b8e 98a4b4 c2ccd6 e6ecf0 ffffff') | {(9, 8): '98a4b4', (5, 7): 'c2ccd6', (8, 4): 'c2ccd6'} | {(3, y): 'fffbe0' for y in (5, 6, 7)}
    c |= line((1, 6), (2, 11), (6, 14), colours='edc27e c99349') | line((14, 6), (13, 11), (9, 14), colours='9c6a30 6d471f') | line((7, 15), (7, 10), colours='c99349 9c6a30', width=2)
    return c | {(2, 5): 'edc27e', (13, 5): '9c6a30', (3, 4): 'edc27e', (12, 4): '9c6a30', (5, 13): 'edc27e'}


@art('1c1812')
def rams_crown():
    c = {(x, y): ('9c9282', '7c7365', '5b544a')[y - 11] for x in range(3, 13) for y in range(11, 14)}
    horn = ('4a3c2a', '70604a', '988668', 'bfae8c', 'ded2b4')
    for k in (0, 1):
        for i, (x, y, r) in enumerate(((5.5, 9.4, 1.9), (4.4, 6.4, 1.9), (3.4, 4, 1.7), (1.6, 3, 1.4), (.8, 4.8, 1.1), (1.2, 6.6, .9), (2.2, 7.4, .6))):
            for (px, py), v in solid(round_(x, y, r), ' '.join(horn), rough=0).items():
                c[px if k == 0 else 15 - px, py] = v if k == 0 else horn[max(0, horn.index(v) - 1)]
        c |= {(p if k == 0 else 15 - p, q): '70604a' for p, q in ((4, 8), (5, 8), (3, 5), (4, 5), (2, 3), (2, 2))}
    return c | {(6, 10): '9c9282', (7, 10): '9c9282', (8, 10): '9c9282', (9, 10): '7c7365', (6, 11): '7c7365', (9, 11): '5b544a', (7, 11): '0c0a08', (8, 11): '0c0a08', (7, 12): '0c0a08', (8, 12): '1a1612'}


@art('4e4c44')
def six_wings():
    c = {}
    wing = rows('a9a698 cfccc0 ebe9df ffffff', '''
        ....3332
        ..333221
        .3322110
        332110..
        2110....''')
    down = rows('a9a698 cfccc0 ebe9df ffffff', '''
        333221..
        .3322110
        ..332210
        ....2110''')
    for k in (0, 1):
        for art_, x, y in ((wing, 0, 0), (rows('a9a698 cfccc0 ebe9df ffffff', '.3333332 33322211 .1100000'), -1, 6), (down, 0, 10)):
            c |= {(x + i if k else 15 - x - i, y + j): v for (i, j), v in ({(7 - i, j): v for (i, j), v in art_.items()} if art_ is wing else {(7 - i, 3 - j): v for (i, j), v in art_.items()} if False else art_).items()}
    return c | rows('cea046 ffffff 4696c8 14141e', '.0000. 012310 .0000.', 5, 6)


@art('120f0c')
def four_rivers():
    c = {}
    ramps = (('17130f', '3d342a', '5a4e40'), ('5a2010', '8f3a1c', 'c05a2e'), ('3a4420', '5b6a34', '9ab85c'), ('e0b428', 'ffe060', 'fff8c0'))
    for i, ramp in enumerate(ramps):
        for x in range(16):
            y = 3 + i * 3 + round(1.3 * math.sin(x * .8 + i * math.pi))
            for j in (0, 1, 2):
                c[x, y + j] = ramp[(x + i + j) % 3 if j < 2 else 0]
    return c


@art('142a12')
def fig_leaf():
    c = {}
    for a, l in ((0, 9), (55, 8), (-55, 8), (108, 5.6), (-108, 5.6)):
        t = math.radians(a)
        for x in range(16):
            for y in range(16):
                u, v = (x - 7.5) * math.sin(t) + (y - 6.4) * math.cos(t), (x - 7.5) * math.cos(t) - (y - 6.4) * math.sin(t)
                if -1 < u < l and abs(v) < 2.5 * math.cos((u / l - .5) * 2.4):
                    c[x, y] = 'a3cf78' if abs(v) < .55 else '74ab50' if v < 0 and u > 1 else '4d8437' if abs(v) < 1.7 else '336027'
    return c | {(7, y): '74ab50' for y in range(0, 5)} | {(8, 0): '4d8437', (8, 1): '4d8437'}


@art('14170c')
def backblast():
    c = {}
    for i in range(11):
        for j, k in enumerate(('a4ae76', '76804e', '5a6339', '414829', '2a2f1a')):
            c[2 + i + j // 2 + j % 2, 11 - i + j // 2 - (1 if False else 0)] = '1c1a14' if i in (0, 10) else k
    c |= solid(round_(13.4, 2.8, 1.9), '050403 14100c') | {(6, 9): 'b3a276', (7, 10): '8f7f58', (5, 8): 'b3a276', (8, 11): '6a5c3e', (10, 5): 'b3a276', (11, 6): '8f7f58', (9, 4): 'b3a276', (12, 7): '6a5c3e'}
    return c | tag(1, 11)


@art('050506')
def first_matter():
    c, r = {}, random.Random(8)
    for x in range(16):
        for y in range(16):
            top, left = y < 4 + abs(x - 7.5) * -.5 + 3.8 and y >= abs(x - 7.5) * .5, x < 8
            if y < abs(x - 7.5) * .5 or y > 15.4 - abs(x - 7.5) * .5: continue
            if y < 8 - abs(x - 7.5) * .5: c[x, y] = r.choice(('6aa048', '58903a', '7cb858'))
            elif left: c[x, y] = r.choice(('9a6a4a', '86583a', 'ac7c5a')) if y % 4 else '5a3a26'
            else: c[x, y] = r.choice(('6a7078', '5a6068', '7c828a')) if (x + y) % 5 else '58e0d8'
    edge = {k: '0a0a0c' for k in c if any((k[0] + a, k[1] + b) not in c for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1))) or abs(k[1] - (8 - abs(k[0] - 7.5) * .5)) < .6 or k[0] in (7, 8) and k[1] > 7}
    return c | edge | {(7, 7): 'ffffff', (8, 7): 'ffffff', (7, 8): 'ffffff', (8, 8): 'ffffff', (7, 9): 'dcdce4', (8, 6): 'dcdce4'}


@art('1c3a78')
def clear_marble():
    c, r = {}, random.Random(3)
    for x in range(1, 15):
        for y in range(16):
            if y < abs(x - 7.5) * .5 or y > 15 - abs(x - 7.5) * .5: continue
            c[x, y] = r.choice(('6a9cf0', '7cacf6')) if y < 7.6 - abs(x - 7.5) * .5 else r.choice(('4a78dc', '3f6ccc')) if x < 8 else r.choice(('325ab4', '2c50a4'))
    return c | {(2, y): 'ffffff' for y in range(5, 9)} | {(3, 5): 'e0f0ff', (2, 9): 'a8ccff'}


@art('1c100a')
def mile_a_minute_seed():
    c = solid(lambda x, y: round_(6.5, 10, 6, 5)(x, y), '3a2214 5a3820 7c5230 a07448 c89c6c', rough=.9, seed=3) | {(x, 6 + abs(x - 7) // 2): '1a0e08' for x in range(4, 11)}
    return c | line((7, 7), (8, 3), (11, 1), (14, 3), (13, 6), (11, 5), colours='5ef03a 38c020 8cff5a') | {(9, 3): '2a9418', (6, 4): '5ef03a', (5, 3): '38c020', (6, 3): '8cff5a'} | {(2, 13): 'a07448', (11, 13): '5a3820', (0, 9): '7c5230', (13, 11): '5a3820'}


@art('24272a')
def brine_spear():
    c = line((14, 0), (6, 8), colours='90989f 6a727a', width=2)
    c |= solid([(7, 6), (9.6, 9), (5, 14), (1.4, 14.6), (2, 11)], 'a8b0b6 c8d0d4 e4eaec f8fcfc ffffff') | {(5, 10): '6a727a', (4, 11): '6a727a', (3, 12): '90989f', (6, 9): '6a727a', (10, 6): 'f8fcfc', (9, 4): 'e4eaec', (11, 5): 'e4eaec'}
    return c | {(1, 15): 'd4f4fc'}


for name, cold in (('kindlers_light', False), ('kindlers_light_cold', True)):
    def kindler(name=name, cold=cold):
        g = ('4a3a26', '6b5538', '8a7048', 'a8906a') if cold else GOLD.split()[:4]
        c = solid(round_(7.5, 9.4, 3.8), '3a3838 545050 726c6a 9a9490' if cold else 'e8541e ff9a3a ffc84a fff0a0 ffffff')
        c |= line((3, 0), (7, 3), colours=f'{g[2]} {g[1]}') | line((12, 0), (8, 3), colours=f'{g[1]} {g[2]}') | {(x, 4): g[2] for x in range(5, 11)} | {(x, 14): g[1] for x in range(5, 11)}
        for x, k in ((3, 3), (7, 2), (12, 1)):
            c |= {(x if 6 < y < 12 else x + (x < 6) - (x > 9), y): g[k] for y in range(5, 14)}
        outlined(name, c, lambda k: '33291c' if cold else '3f2608')
    ART[name] = kindler


for gem, (a, b, d) in {'red': ('ff9080', 'd42a2a', '7a1014'), 'blue': ('9cc8ff', '2f6cd8', '16307a'), 'violet': ('d8b0ff', '8a40d8', '40186e'), 'green': ('a8f0b8', '2ea058', '0f4a2a'), 'white': ('ffffff', 'dce8f4', '8a9cb4')}.items():
    def true_crown(gem=gem, a=a, b=b, d=d):
        c = solid([(1, 14), (1, 5), (3, 8), (4.6, 3), (6, 8), (7.5, .6), (9.4, 8), (11, 3), (12.6, 8), (14.8, 5), (14.6, 14)], GOLD)
        c |= {(x, 13): 'a86f1f' for x in range(1, 15)} | {(x, 11): 'fff4c0' if x < 8 else 'e0a93a' for x in range(1, 15)}
        c |= {(7, 8): a, (8, 8): b, (7, 9): b, (8, 9): d, (6, 9): '5a3a12', (9, 8): '5a3a12', (7, 7): '5a3a12', (8, 10): '5a3a12', (7, 10): '5a3a12'} | {(3, 12): a, (4, 12): d, (11, 12): a, (12, 12): d, (7, 0): 'ffffff', (7, 1): 'fff4c0'}
        outlined('true_crown_' + gem, c, lambda k: '3f2608')
    ART['true_crown_' + gem] = true_crown


def crown_of_sacrifice():
    """The true crown, with one great stone cut in two. The stone is drawn apart from it and in greys, for the game to give it the offered one's own colours."""
    c = solid([(1, 14), (1, 5), (3, 8), (4.6, 3), (6, 8), (7.5, .6), (9.4, 8), (11, 3), (12.6, 8), (14.8, 5), (14.6, 14)], GOLD)
    c |= {(x, 13): 'a86f1f' for x in range(1, 15)} | {(x, 12): 'e0a93a' if x < 8 else 'a86f1f' for x in range(1, 15)}
    # Its setting: four gold claws, like finger ends, over the edge of the stone.
    light = {(7, 6): 'ffffff', (6, 7): 'ffffff', (7, 7): 'ffffff', (8, 7): 'd4d4d4', (6, 8): 'ffffff', (7, 8): 'e4e4e4', (6, 9): 'c8c8c8'}
    dark = {(8, 8): 'ffffff', (7, 9): 'ffffff', (8, 9): 'd8d8d8', (7, 10): 'c0c0c0'}
    c |= {k: '5a3a12' for k in ((7, 5), (6, 6), (8, 6), (5, 7), (9, 7), (5, 8), (9, 8), (5, 9), (9, 9), (6, 10), (8, 10), (7, 11))}
    c |= {(5, 6): 'fff4c0', (9, 6): 'ffe28c', (5, 10): 'ffe28c', (9, 10): 'e0a93a'}
    light |= {(3, 12): 'ffffff', (12, 12): 'ffffff'}
    dark |= {(4, 12): 'e0e0e0', (11, 12): 'e0e0e0'}
    c = {k: v for k, v in c.items() if k not in light and k not in dark} | {(7, 0): 'ffffff', (7, 1): 'fff4c0'}
    # The outline goes round all of it, stones and all, and they're left out afterwards.
    outlined('crown_of_sacrifice', c | light | dark, lambda k: '3f2608')
    path = lambda n: f'src/main/resources/assets/darktorch/textures/item/relic/{n}.png'
    whole = Image.open(path('crown_of_sacrifice')).convert('RGBA')
    for k in light | dark: whole.putpixel(k, (0, 0, 0, 0))
    whole.save(path('crown_of_sacrifice'))
    for name, stones in (('gem', light), ('gem_dark', dark)):
        one = Image.new('RGBA', (16, 16))
        for k, v in stones.items(): one.putpixel(k, (*bytes.fromhex(v), 255))
        one.save(path('crown_of_sacrifice_' + name))


ART['crown_of_sacrifice'] = crown_of_sacrifice


if __name__ == '__main__':
    import sys
    for draw in ART.values():
        draw()
    print(len(ART))
