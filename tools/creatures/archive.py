"""Hod's own: the little golem that files you, the big one that shelves, the hand that writes, the worm in the books and the ear in the wall."""
from sculpt import *

sides = (('left', 1), ('right', -1))
CLAY = hexes('6a4936 8c654a ad8462 c9a37d dfc09b f0dbba')
PAPER = hexes('9c8b68 bcab84 d6c9a4 e8dec0 f4eeda')
INK = (30, 26, 34)
OAK = hexes('2e2219 453324 5e4631 785b40 937353')
COVERS = [hexes(h) for h in ('3a1a1c 5a2628 7a3a38', '1c2a3a 2a4058 3e5a78', '23301f 36492e 4c6540', '3b2a17 5a4124 7d5c34', '2b2030 443350 5f4a6e', '4a4338 6d6454 938872')]
GILT = (206, 170, 92)


def spines(n=0):
    """A row of books on a shelf, seen from their backs."""
    def at(s):
        if s.face not in ('front', 'back', 'left', 'right'):
            return pick(PAPER, 1.5 + s.light + s.r.uniform(-0.6, 0.6))
        r, x, k = random.Random(s.box['n'] * 31 + n), 0, 0
        while True:
            w = r.choice((2, 2, 3, 3, 1))
            c, tall, band = r.choice(COVERS), r.randint(0, 2), r.randint(2, 4)
            if s.x < x + w:
                break
            x, k = x + w, k + 1
        row = s.y % 7
        if row == 6:
            return pick(OAK, 2.4 + s.r.uniform(-0.5, 0.5))
        if row < tall:
            return OAK[0]
        if row == tall + 1 and w > 1 or row == 5 and w > 2:
            return GILT if band > 2 else c[2]
        return c[0] if s.x == x + w - 1 and w > 1 else c[2] if s.x == x else c[1]
    return at


def book(cover):
    """One lying down: boards above and below, and the edges of its pages between."""
    c = COVERS[cover]

    def at(s):
        if s.face in ('top', 'bottom'):
            return GILT if (s.x in (1, s.w - 2) or s.y in (1, s.h - 2)) and s.x not in (0, s.w - 1) and s.y not in (0, s.h - 1) and (s.x + s.y) % 3 else pick(c, 1.2 + 0.6 * s.light + s.r.uniform(-0.4, 0.4))
        if s.y in (0, s.h - 1):
            return c[2] if s.y == 0 else c[0]
        if s.face == 'front':
            return GILT if s.x in (2, s.w - 3) else c[1]
        return pick(PAPER, 2 + s.r.uniform(-1, 1))
    return at


def pressed(of, ramp, every=60, big=1.0):
    """Clay with the thumbs that made it still in it: each a smooth hollow, with what it pushed up standing along its lower edge."""
    where = {}

    def at(s):
        key = s.box['n'], s.face
        if key not in where:
            r = random.Random(f'{key}thumb')
            where[key] = [(r.uniform(1.4, max(1.5, s.w - 2.4)), r.uniform(1.4, max(1.5, s.h - 2.4)), r.uniform(-.6, .6)) for _ in range(max(1, round(s.w * s.h / every)) if min(s.w, s.h) > 3 and s.face != 'bottom' else 0)]
        for x, y, lean in where[key]:
            u, v = s.x - x + lean * (s.y - y), s.y - y
            d = math.hypot(u / (1.7 * big), v / (2.3 * big))
            if d < 1: return pick(ramp, 2 + .9 * v / (2.3 * big) + s.light * .4)
            if d < 1.5 and v > 0: return pick(ramp, 4.2 + s.light * .4)
        return of(s)
    return at


thumbed, dark = pressed(clay(CLAY, fingers=.3), CLAY, 26, .62), clay(CLAY, base=1.6, fingers=.4)
page = horn(PAPER, base=2.6, ring=9)

# ==== The Filer ====
f = Sculpt('Filer', 'hod/filer', seed=241, note='Clay the size of an inkwell, with a paper tag for a face. You were untidy.')
f.part('body', None, (0, 24, 0))
for q, k in sides: f.part(f'leg_{q}', 'body', (1.6 * k, -3, 0), (-1, 0, -1, 2, 3, 2, thumbed), (-1, 2, -2, 2, 1, 3, dark))
f.part('trunk', 'body', (0, -3, 0), (-3, -4, -2, 6, 5, 4, thumbed), (-2.5, -1.5, -2.5, 5, 2, 5, dark))
f.part('head', 'trunk', (0, -4, 0), (-3, -5, -2.5, 6, 5, 5, thumbed), (-2, -6, -2, 4, 1, 4, thumbed))
# Its face, tied on.
f.part('tag', 'head', (0, -5.6, -2.6), (-2.5, 0, -0.5, 5, 6, 1, page), rot=(-5, 0, 0))
f.paint('tag', 0, 'front', 0, 0, ['..o..', '.....', '.#.#.', '.....', '-----', '.....'], {'o': (70, 44, 38), '#': INK, '-': (164, 96, 84)})
f.part('string', 'head', (0, -5, 0), (-3, -0.5, -2.8, 6, 1, 6, flat((126, 70, 62), 8), {'grow': 0.15}))
f.part('knot', 'tag', (0, 0.5, -0.5), (-0.5, -1.6, -0.3, 1, 2, 1, flat((126, 70, 62), 8), {'grow': -0.15}))
f.part('pencil', 'head', (3.2, -3.4, 0), (-0.5, -0.5, -3, 1, 1, 5, wood(hexes('8a6a2c b88f3d dcb45a'), along='z')), rot=(-14, 6, 0))
for q, k in sides:
    f.part(f'arm_{q}', 'trunk', (3.4 * k, -3.4, 0), (-0.5 if k > 0 else -0.5, -0.5, -0.5, 1, 4, 1, dark), rot=(-10, 0, -14 * k))
    f.part(f'hand_{q}', f'arm_{q}', (0, 3.2, 0), (-1, 0, -1, 2, 2, 2, thumbed))
curl = {'trunk': {'r': (34, 0, 0), 'p': (0, -2.4, 0.6)}, 'head': (40, 0, 0), 'leg_left': (-86, 10, 0), 'leg_right': (-86, -10, 0), 'arm_left': (-60, 0, 30), 'arm_right': (-60, 0, -30)}
less = lambda d, k: {n: ({'r': tuple(v * k for v in p.get('r', (0, 0, 0))), 'p': tuple(v * k for v in p.get('p', (0, 0, 0)))} if isinstance(p, dict) else tuple(v * k for v in p)) for n, p in d.items()}
f.move('IDLE', 3.6, [(0, {}), (0.4, {'head': (6, 34, 0), 'trunk': (4, 10, 0)}), (0.9, {'head': (22, 38, 8), 'trunk': (10, 14, 0), 'arm_right': (-20, 0, 0)}), (1.3, {'head': (-8, -4, -6), 'trunk': (0, 0, 0), 'arm_right': (-130, 0, 14)}), (1.6, {'arm_right': (-130, 0, 30), 'head': (-8, -4, -10)}), (1.8, {'arm_right': (-130, 0, 14)}), (2.2, {'head': (4, -40, 0), 'trunk': (4, -14, 0), 'arm_right': (0, 0, 0)}), (2.9, {'head': (18, -44, -6), 'trunk': (10, -14, 0), 'arm_left': (-40, 0, 0)}), (3.6, {n: (0, 0, 0) for n in ('head', 'trunk', 'arm_left', 'arm_right')})], loop=True)
f.move('SLEEP', 5, [(0, curl), (2.4, {**curl, 'trunk': {'r': (30, 0, 0), 'p': (0, -2.1, 0.6)}, 'head': (44, 0, 0), 'tag': (-16, 0, 0)}), (2.9, {'tag': (-4, 0, 0)}), (5, {**curl, 'tag': (0, 0, 0)})], loop=True)
f.move('WAKE', 0.8, [(0, curl), (0.12, {**curl, 'head': (4, 0, 0)}), (0.3, {**less(curl, 0.5), 'head': (-20, 24, 0)}), (0.42, {'trunk': {'r': (-8, 0, 0), 'p': (0, 1.5, 0)}, 'head': (-14, 20, 0), 'leg_left': (-10, 0, 0), 'leg_right': (-10, 0, 0), 'arm_left': (-20, 0, -60), 'arm_right': (-20, 0, 60)}), (0.8, {**less(curl, 0), 'head': (0, 0, 0)})])
def run(up=False):
    ks = []
    for i in range(9):
        a = math.pi * i / 4
        w = {'leg_left': {'r': (62 * math.sin(a), 0, 0), 'p': (0, max(0, 1.2 * math.cos(a)), 0)}, 'leg_right': {'r': (-62 * math.sin(a), 0, 0), 'p': (0, max(0, -1.2 * math.cos(a)), 0)}, 'body': {'p': (0, 0.7 * abs(math.sin(a)), 0)}, 'trunk': (12, 0, 7 * math.sin(a)), 'tag': (-10 - 8 * abs(math.sin(a)), 0, 0)}
        w.update({'arm_left': {'r': (-172, 0, 10), 's': (1, 2, 1)}, 'arm_right': {'r': (-172, 0, -10), 's': (1, 2, 1)}, 'head': (4, 0, -5 * math.sin(a))} if up else {'arm_left': (-58 * math.sin(a) + 10, 0, -16), 'arm_right': (58 * math.sin(a) + 10, 0, 16), 'head': (-10, 0, -7 * math.sin(a))})
        ks.append((0.4 * i / 8, w))
    return ks
f.move('RUN', 0.4, run(), loop=True)
f.move('CARRY', 0.4, run(True), loop=True)
hang = {'arm_left': (-100, -34, 0), 'arm_right': (-100, 34, 0), 'leg_left': (-74, -26, 0), 'leg_right': (-74, 26, 0), 'trunk': (-6, 0, 0), 'head': (10, 60, 0)}
f.move('CLING', 1.6, [(0, hang), (0.3, {**hang, 'trunk': (-10, 0, 10), 'body': {'p': (0, -0.6, 0)}}), (0.7, {**hang, 'trunk': (-4, 0, -8), 'body': {'p': (0, 0.3, 0)}, 'head': (0, 40, 0)}), (0.95, {'arm_left': (-124, -34, 0), 'body': {'p': (0, 0.7, 0)}}), (1.25, {'arm_right': (-124, 34, 0), 'arm_left': (-100, -34, 0), 'trunk': (-10, 0, 6)}), (1.6, {**hang, 'body': {'p': (0, 0, 0)}})], loop=True)
f.move('DEATH', 1.0, [(0.12, {'tag': (-30, 0, 0), 'head': (-20, 0, 0)}), (0.4, {'tag': {'r': (-88, 0, 0), 'p': (0, -1, -2)}, 'trunk': (20, 0, 20), 'arm_left': (10, 0, -40)}), (0.7, {'trunk': {'r': (76, 0, 24), 'p': (0, -1.6, -1)}, 'head': (14, 30, 0), 'leg_left': (20, 0, 10)}), (1.0, {'trunk': {'r': (84, 0, 28), 'p': (0, -1.8, -1)}, 'head': (10, 34, 0)})])

# ==== The Shelver ====
v = Sculpt('Shelver', 'hod/shelver', seed=242, note='Clay over a frame of shelves, with the word for truth on its brow.')
heavy, under = pressed(clay(CLAY, rough=0.75, fingers=0.2), CLAY, 170, 1.15), clay(CLAY, base=1.6, rough=0.7, fingers=0.3)
timber = wood(OAK)
v.part('body', None, (0, 24, 0))
for q, k in sides: v.part(f'leg_{q}', 'body', (6.5 * k, -12, 1), (-4, 0, -4.5, 8, 12, 9, heavy), (-4.5, 9, -6.5, 9, 3, 12, under), (-3, -2, -3.5, 6, 3, 7, under))
v.part('trunk', 'body', (0, -12, 0),
       (-12, -7, -6, 24, 7, 13, heavy), (-9, -1, -5, 18, 2, 11, under),
       # Its bay, where a stack goes.
       (-12, -23, -6, 5, 16, 13, heavy), (7, -23, -6, 5, 16, 13, heavy), (-7, -23, 1, 14, 16, 5, spines()), (-7.4, -8, -6.4, 15, 1, 8, timber),
       (-15, -31, -7, 30, 8, 14, heavy), (-15.4, -32, -7.4, 31, 2, 15, under),
       # And its back, which is a bookcase.
       (-10, -28, 6.4, 20, 21, 2, spines(4)), (-11, -29, 6, 1, 23, 3, timber), (10, -29, 6, 1, 23, 3, timber), (-10, -29.4, 6, 20, 1, 3, timber),
       # Where a book should be, here and there, is one of the little ones, put up to dry with nothing on its tag yet.
       *(b for x, y in ((-8, -26), (3, -19), (-3, -12)) for b in ((x, y, 7, 5, 4, 2, thumbed), (x + 1, y - 1, 7, 3, 1, 2, thumbed), (x + 1, y + .4, 8.6, 3, 3, 1, page))))
v.part('head', 'trunk', (0, -32, -4), (-12, -9, -7, 24, 10, 12, heavy), (-13, -11, -7.6, 26, 3, 13, under), (-10, -1, -7.6, 20, 2, 3, under))
WORD = hexes('6e3a12 b8701e f0b648 ffe9a8')
ALEPH = ['.' + r for r in ('#...#', '.#..#', '.###.', '#.#..', '#..#.', '#...#')]
MEM = ['#.##.', '.#..#', '#...#', '#...#', '#...#', '#.###']
TAV = ['####.', '.#..#', '.#..#', '.#..#', '.#..#', '##..#']
slab = clay(hexes('33221b 453025 5a4030'), base=.8, rough=.6, fingers=0)
# Read from the right: the first letter is on its own left.
v.part('word', 'head', (0, -9, -7), (-8.5, 0, -1, 11, 8, 1, slab))
v.paint('word', 0, 'front', 0, 1, [t + '.' + m for t, m in zip(TAV, MEM)], {'#': WORD[2]}, shines='#')
v.part('letter', 'head', (5.5, -9, -7), (-3, 0, -1.4, 6, 8, 1, slab))
v.paint('letter', 0, 'front', 0, 1, ALEPH, {'#': WORD[3]}, shines='#')
for q, k in sides:
    v.part(f'arm_{q}', 'trunk', (18.6 * k, -28, 0), (-3.6, -3, -4.5, 8, 14, 9, heavy), rot=(0, 0, -3 * k))
    v.part(f'fore_{q}', f'arm_{q}', (0, 9.6, 0), (-3.5, 0, -4, 7, 12, 8, under), (-4.5, 3, -5, 9, 9, 10, heavy), rot=(-12, 0, 2 * k))
    v.part(f'fist_{q}', f'fore_{q}', (0, 11.6, 0), (-4.5, 0, -5, 9, 6, 9, heavy), *[(-4.5 + 3 * i, 5, -5.5, 3, 4, 4, under) for i in range(3)])
# The stack stands in the bay; when it's carried it's drawn up before the brow.
v.part('stack', 'trunk', (0, -8, -3))
for i, (w, x, c) in enumerate(((13, 0, 0), (12, -0.5, 3), (13, 0.4, 1), (11, 0.8, 4), (12, -0.6, 2))):
    v.part(f'book_{i}', 'stack', (x, -3 * i, 0), (-w / 2, -3, -3.5, w, 3, 7, book(c)))
up = {'stack': {'p': (0, 19, -17)}, 'arm_left': (-74, 14, 0), 'arm_right': (-74, -14, 0), 'fore_left': (-42, 0, 0), 'fore_right': (-42, 0, 0), 'fist_left': (-20, 0, 0), 'fist_right': (-20, 0, 0)}
none = {**{n: (0, 0, 0) for n in up if n != 'stack'}, 'stack': {'p': (0, 0, 0)}}
v.move('IDLE', 3.6, [(0, {}), (0.9, {'trunk': (3, 0, 0), 'arm_left': (-4, 0, -4), 'arm_right': (-4, 0, 4), 'head': (4, 8, 0)}), (1.8, {'trunk': (0, 0, 0), 'fist_left': (-14, 0, 0), 'fist_right': (-14, 0, 0), 'head': (0, 0, 3)}), (2.7, {'trunk': (3, 0, 0), 'head': (4, -8, 0), 'fist_left': (0, 0, 0), 'fist_right': (0, 0, 0)}), (3.6, {n: (0, 0, 0) for n in ('trunk', 'head', 'arm_left', 'arm_right')})], loop=True)
v.move('WORK', 5, [(0, up), (0.6, {**up, 'trunk': (4, -14, 0)}), (1.2, {'arm_right': (-104, 10, 0), 'fore_right': (-18, 0, 0), 'fist_right': (0, 0, 0), 'trunk': (6, -18, 0)}), (1.6, {'arm_right': (-112, 10, 0), 'fore_right': (-6, 0, 0)}), (2.0, {'arm_right': (-106, 4, 0), 'fist_right': (0, 20, 0)}), (2.4, {'arm_right': (-112, 14, 0), 'fist_right': (0, -10, 0), 'head': (0, -10, 6)}), (3.3, {**up, 'trunk': (2, 0, 0), 'head': (0, 0, 0)}), (4, {'trunk': (0, 8, 0), 'book_4': (0, 7, 0)}), (5, {**up, 'trunk': (0, 0, 0), 'book_4': (0, 0, 0)})], loop=True)
def stride(carry):
    ks = []
    for i in range(9):
        a = math.pi * i / 4
        w = {'leg_left': {'r': (22 * math.sin(a), 0, 0), 'p': (0, max(0, 2.6 * math.cos(a)), 0)}, 'leg_right': {'r': (-22 * math.sin(a), 0, 0), 'p': (0, max(0, -2.6 * math.cos(a)), 0)}, 'body': {'r': (0, 0, 3 * math.cos(a)), 'p': (0, 0.8 * abs(math.sin(a)), 0)}, 'trunk': (4 + 2 * abs(math.cos(a)), 5 * math.sin(a), 0)}
        if carry:
            w.update({**up, **{f'book_{n}': (0, 0, (0.7 * n) * math.sin(a - 0.4 * n - 0.6)) for n in range(5)}})
        else:
            w.update({'arm_left': (-20 * math.sin(a), 0, -3), 'arm_right': (20 * math.sin(a), 0, 3), 'fore_left': (-8 - 6 * math.sin(a), 0, 0), 'fore_right': (-8 + 6 * math.sin(a), 0, 0), 'head': (2, -5 * math.sin(a), 0)})
        ks.append((1.6 * i / 8, w))
    return ks
v.move('WALK', 1.6, stride(True), loop=True)
v.move('STRIDE', 1.6, stride(False), loop=True)
v.move('HEARD', 1.2, [(0, up), (0.16, {**up, 'head': (-6, 0, 10), 'trunk': (-4, 0, 0)}), (0.4, {**up, 'head': (-6, 0, 12)}), (0.62, {'stack': {'p': (0, 5, -16)}, 'arm_left': (-44, 14, 0), 'arm_right': (-44, -14, 0), 'trunk': (6, 0, 0), 'head': (8, 0, 0)}), (0.78, {'stack': {'p': (0, 0, -10)}, 'arm_left': (-36, 10, 0), 'arm_right': (-36, -10, 0)}), (0.88, {'stack': {'p': (0, 0, 0)}, 'arm_left': (-20, 6, 0), 'arm_right': (-20, -6, 0), 'trunk': (-3, 0, 0)}), (1.2, {**none, 'trunk': (0, 0, 0), 'head': (0, 0, 0)})])
v.move('SLAM', 2.0, [(0.45, {'arm_left': (-138, 0, -10), 'arm_right': (-138, 0, 10), 'fore_left': (-30, 0, 0), 'fore_right': (-30, 0, 0), 'trunk': (-12, 0, 0), 'head': (-4, 0, 0)}), (0.86, {'arm_left': (-158, 0, -12), 'arm_right': (-158, 0, 12), 'fore_left': (-40, 0, 0), 'fore_right': (-40, 0, 0), 'trunk': (-17, 0, 0), 'body': {'p': (0, 0, 1)}}), (1.0, {'arm_left': (-52, 8, 0), 'arm_right': (-52, -8, 0), 'fore_left': (0, 0, 0), 'fore_right': (0, 0, 0), 'fist_left': (12, 0, 0), 'fist_right': (12, 0, 0), 'trunk': (46, 0, 0), 'head': (-30, 0, 0), 'body': {'p': (0, 0, -2)}}), (1.1, {'trunk': (42, 0, 0), 'arm_left': (-56, 8, 0), 'arm_right': (-56, -8, 0)}), (1.35, {'trunk': (44, 0, 0)}), (2.0, {**{n: (0, 0, 0) for n in ('trunk', 'head', 'arm_left', 'arm_right', 'fore_left', 'fore_right', 'fist_left', 'fist_right')}, 'body': {'p': (0, 0, 0)}})], ends=True)
v.move('SWAT', 1.4, [(0.25, {'arm_right': (-30, 40, 66), 'fore_right': (-20, 0, 0), 'trunk': (0, 26, 0), 'head': (0, -20, 0)}), (0.44, {'arm_right': (-34, 50, 76), 'fore_right': (-30, 0, 0), 'trunk': (0, 34, 0), 'head': (0, -28, 0)}), (0.58, {'arm_right': (-82, -20, 20), 'fore_right': (-4, 0, 0), 'trunk': (8, -22, 0), 'head': (0, 14, 0)}), (0.72, {'arm_right': (-76, -52, 0), 'trunk': (8, -36, 0), 'head': (0, 24, 0)}), (1.4, {n: (0, 0, 0) for n in ('arm_right', 'fore_right', 'trunk', 'head')})], ends=True)
v.move('DEATH', 2.4, [(0.06, {'letter': {'s': (1.25, 1.25, 1.6)}}), (0.2, {'letter': {'s': (0.02, 0.02, 0.02)}, 'head': (-12, 0, 0)}), (0.7, {'letter': {'s': (0.02, 0.02, 0.02)}, 'head': (22, 0, 8), 'arm_left': (6, 0, 0), 'arm_right': (6, 0, 0), 'trunk': (-4, 0, 0)}), (1.0, {'stack': {'p': (0, -4, -9)}, 'trunk': (14, 0, 0)}), (1.3, {'stack': {'p': (0, -10, -14)}, 'book_4': {'r': (0, 40, 0), 'p': (8, -10, -5)}, 'book_3': {'r': (0, -30, 0), 'p': (-9, -7, -3)}, 'book_2': {'r': (0, 20, 0), 'p': (5, -4, -7)}, 'trunk': {'r': (30, 0, 5), 'p': (0, -4, 0)}, 'leg_left': (-24, 0, 0), 'leg_right': (-16, 0, 0), 'arm_left': (-34, 0, 0), 'arm_right': (-34, 0, 0)}), (1.75, {'trunk': {'r': (66, 0, 8), 'p': (0, -7, 0)}, 'head': {'r': (10, 20, 10)}, 'arm_left': (-90, 0, -24), 'arm_right': (-96, 0, 24), 'leg_left': (-60, 10, 0), 'leg_right': (-50, -10, 0)}), (2.0, {'trunk': {'r': (78, 0, 8), 'p': (0, -8, 0)}, 'fore_left': (0, 0, 0)}), (2.4, {'letter': {'s': (0.02, 0.02, 0.02)}, 'trunk': {'r': (76, 0, 8), 'p': (0, -8, 0)}})])

# ==== The hand that writes ====
FLESH = hexes('7f6a62 a48c80 c5ae9f dfcdbd efe3d5 fbf5ea')
h = Sculpt('WritingHand', 'hod/writing_hand', seed=243, note='Fingers of a man\'s hand, and wrote upon the plaister of the wall.')
fine = skin(FLESH, rough=0.45, base=3.4)
nail = flat((250, 236, 222))
gilt = lambda s: pick(hexes('8a5f22 c08e3a e6bd62 fbe5a2'), 1.6 + s.light + s.r.uniform(-.4, .4))
h.part('body', None, (0, 24, 0))
h.part('wrist', 'body', (0, -4, 4), (-2.2, -4, -1.4, 4.4, 5, 2.8, fine), (-1.8, 1, -1, 3.6, 1, 2, skin(FLESH, rough=0.3, base=4.6)), rot=(38, 0, 0))
h.part('palm', 'wrist', (0, -4, 0), (-3.7, -7, -1.4, 7.4, 6, 2.6, fine), (-2.8, -1.4, -1.4, 5.6, 2, 2.6, fine), (-3.3, -6, -1.9, 2.6, 4.4, 1, skin(FLESH, rough=0.3, base=3.8)), rot=(16, 0, 0))
# Long fingers, and in each of them one joint too many. You'd have to count.
FINGERS = {'little': (-2.9, 1.7), 'ring': (-1, 2.2), 'middle': (1, 2.5), 'index': (2.9, 2.3)}
JOINTS = ('', '_b', '_c', '_d')
for n, (x, long) in FINGERS.items():
    up = 'palm'
    for k, q in enumerate(JOINTS):
        w = 1.8 - .16 * k
        tip = [(-w / 2, -long, -w / 2, w, long + .5, w, gilt if n == 'index' and k == 3 else fine)]
        if k == 3 and n != 'index': tip.append((-.45, -long - .15, .32, .9, 1.4, .6, nail))
        h.part(n + q, up, (x, -6.6, 0) if k == 0 else (0, -long, 0), *tip)
        up = n + q
h.part('thumb', 'palm', (2.8, -1.4, -0.4), (-1, -4.4, -1.1, 2.2, 5.2, 2.2, fine), rot=(-10, 0, 42))
h.part('thumb_b', 'thumb', (0.1, -4.2, 0), (-0.8, -3.2, -0.9, 1.6, 3.8, 1.8, fine), rot=(0, 0, -20))


def curl(**by):
    """How far every joint of each finger is bent, in order."""
    return {n + q: (v, 0, 0) for n, r in by.items() for q, v in zip(JOINTS, r)}


# Holding a pen that isn't there: the finger out to the wall, the thumb laid along it, and the rest folded under.
w0 = curl(little=(66, 52, 48, 30), ring=(58, 50, 46, 30), middle=(40, 44, 44, 28), index=(26, 6, 14, 2)) | {'thumb': (52, 0, -34), 'thumb_b': (18, 0, -8)}
spread = {'little': -12, 'ring': -4, 'middle': 3, 'index': 10}
open_ = {n + q: ((6, 0, spread[n]) if not q else (6, 0, 0)) for n in FINGERS for q in JOINTS} | {'thumb': (0, 0, 10), 'thumb_b': (0, 0, 0)}
one = {'wrist': {'s': (1, 1, 1)}}


# Turned a little aside, so that whoever's behind it sees the finger and what it's doing.
TURN = -38


def letters(seconds, n=28):
    """Along the line from the left to the right, up and down in small quick letters, and then a lift and back."""
    ks = []
    for i in range(n + 1):
        t = i / n
        go, back = min(1, t / .82), max(0, (t - .82) / .18)
        x = 5 - 10 * (go if not back else 1 - back * back * (3 - 2 * back))
        a = 2 * math.pi * 7 * go * (not back)
        ks.append((seconds * t, {**w0, 'body': {'p': (x, .9 * math.sin(a), 2.4 * math.sin(math.pi * back))}, 'wrist': (3 * math.sin(a) + 6, TURN - x * 1.2, -12), 'index': (26 + 7 * math.sin(a + 1), 0, 0), 'index_b': (6 - 10 * math.sin(a + 1), 0, 0), 'index_c': (14 + 8 * math.sin(a), 0, 0), 'thumb': (52 + 5 * math.sin(a + 1), 0, -34)}))
    return ks


h.move('WRITE', 2.4, letters(2.4), loop=True)
# It comes edge on, as a page turns, and goes the same way.
edge = {'body': {'s': (.02, .02, 1), 'r': (0, 0, 0), 'p': (0, 0, 0)}}
line = {'body': {'s': (.03, 1, 1), 'r': (0, 0, 0), 'p': (0, 0, 0)}}
h.move('COME', 1.2, [(0, {**edge, **open_}), (0.22, {**line, **open_}), (0.6, {'body': {'s': (1, 1, 1), 'p': (0, 1, 0)}, **{n: (r[0] + 5, r[1], r[2] * 1.4) for n, r in open_.items()}, 'wrist': (-22, 0, 0)}), (0.85, {'wrist': (-8, 0, 0), **{n: tuple(v * 0.6 for v in r) for n, r in w0.items()}}), (1.2, {**w0, 'wrist': (6, TURN - 6, -12), 'body': {'s': (1, 1, 1), 'p': (5, 0, 0)}})])
# At what it wrote. Then the one finger goes over backwards, further than a finger goes, to you. Then the hand comes round after it.
FIST = curl(little=(70, 60, 54, 30), ring=(66, 58, 54, 30), middle=(62, 56, 52, 30)) | {'thumb': (60, 0, -40), 'thumb_b': (40, 0, 0)}
AT = curl(index=(30, 4, 2, 0))
OVER = curl(index=(-34, -42, -42, -30))
YOU = curl(index=(34, 2, 0, 0))
h.move('POINT', 2.0, [(0, {**w0, 'wrist': (6, TURN - 6, -12), 'body': {'r': (0, 0, 0), 'p': (5, 0, 0)}}), (0.2, {**FIST, **AT, 'wrist': (0, -20, -6), 'body': {'r': (0, 0, 0), 'p': (0, 1, 2)}}), (0.45, {**FIST, **AT, 'body': {'r': (0, 0, 0), 'p': (0, 1, 1)}, 'wrist': (2, -18, -6)}), (0.8, {**FIST, **OVER, 'body': {'r': (0, 0, 0), 'p': (0, 0, 2)}, 'wrist': (-6, 0, 0)}), (1.05, {**FIST, **OVER, 'body': {'r': (0, 4, 0), 'p': (0, 0, 2)}, 'wrist': (-8, 0, 0)}), (1.4, {**FIST, **YOU, 'body': {'r': (0, 176, 0), 'p': (0, 4, 5)}, 'wrist': (-28, 0, 0)}), (1.55, {**FIST, **YOU, 'body': {'r': (0, 180, 0), 'p': (0, 3, 8)}, 'wrist': (-18, 0, 0)}), (2.0, {**FIST, **YOU, 'body': {'r': (0, 180, 0), 'p': (0, 3, 7)}, 'wrist': (-21, 0, 0)})])
h.move('GO', 1.2, [(0, {**FIST, **YOU, 'body': {'r': (0, 180, 0), 'p': (0, 3, 7), 's': (1, 1, 1)}, 'wrist': (-21, 0, 0)}), (0.45, {**open_, 'body': {'r': (0, 180, 0), 'p': (0, 2, 5), 's': (1, 1, 1)}, 'wrist': (-24, 0, 0)}), (0.95, {**open_, 'body': {'r': (0, 180, 0), 'p': (0, 2, 5), 's': (.03, 1, 1)}, 'wrist': (-24, 0, 0)}), (1.2, {**open_, 'body': {'r': (0, 180, 0), 'p': (0, 2, 5), 's': (.02, .02, 1)}})])

# ==== The bookworm ====
GRUB = hexes('8e7d5c b09f7a cdbf9b e2d8ba f1ebd6')
b = Sculpt('Bookworm', 'hod/bookworm', seed=244, note='It has eaten very good books.')
def read(s):
    """You can make out a line or two of the last thing it ate."""
    along, row = (s.Z, s.y) if s.face in ('left', 'right') else (s.Z, s.x)
    if s.face in ('left', 'right', 'top') and row % 2 == 1 and 0 < row < (s.h if s.face != 'top' else s.w) - 1:
        # Words of two or three letters, and gaps between them. Never clear.
        k = (int(along + 40) + row * 5) % 7
        if k not in (0, 4): return pick(hexes('9c8a6c b3a282 c4b596'), 1 + s.noise(s.X * 3, s.Y * 5, s.Z * 3, 1.6))
    ring = s.x % 4 if s.face in ('left', 'right') else s.y % 4 if s.face in ('top', 'bottom') else 1
    return pick(GRUB, 2.6 + s.light + (-0.9 if ring == 0 else 0.3) + 0.6 * s.noise(s.X, s.Y, s.Z, 4) + s.r.uniform(-0.2, 0.2))
b.part('body', None, (0, 24, 0))
b.part('s3', 'body', (0, -3, 0), (-3, -3, -2, 6, 6, 4, read), (-2, -3.5, -2, 4, 7, 4, read))
b.part('s2', 's3', (0, 0, -2), (-3, -3, -4, 6, 6, 4, read), (-3.5, -2, -4, 7, 4, 4, read))
b.part('s1', 's2', (0, 0.2, -4), (-2.5, -2.8, -4, 5, 5.6, 4, read), (-2, -3.2, -3, 4, 1, 2, read))
BROW = hexes('2e1a12 4a2c1c 6b432b 8f6040')
b.part('head', 's1', (0, 0.4, -4), (-2.5, -2.6, -3, 5, 5, 3, shell(BROW)), (-1.2, .5, -3.6, 2.4, 1.6, 1, shell(hexes('8f6040 b98a5e d8b48a'), base=1.2)))
for q, k in sides:
    # Two small wet eyes and a pale lip. It means no harm.
    b.part(f'eye_{q}', 'head', (1.4 * k, -.8, -3), (-.6, -.6, -.4, 1.2, 1.2, .8, flat((236, 224, 198))), (-.3 + .1 * k, -.2, -.5, .7, .7, .4, flat((14, 10, 12))))
    b.part(f'jaw_{q}', 'head', (1.4 * k, 1.4, -3.6), (-0.5, -0.5, -2, 1, 1, 2, shell(BROW, base=2)), rot=(0, 14 * k, 0))
    b.paint('head', 0, q, 0 if q == 'right' else 0, 1, ['.w', '.#'] if q == 'right' else ['w.', '#.'], {'w': (240, 232, 214), '#': (16, 12, 14)})
b.part('s4', 's3', (0, 0, 2), (-3, -3, 0, 6, 6, 4, read), (-3.5, -2, 0, 7, 4, 4, read))
b.part('s5', 's4', (0, 0.2, 4), (-2.5, -2.8, 0, 5, 5.6, 4, read), (-2, -3.2, 1, 4, 1, 2, read))
b.part('s6', 's5', (0, 0.5, 4), (-2, -2, 0, 4, 4, 3, read), (-1, -0.8, 3, 2, 2, 1, read))
segs = ['s1', 's2', 's4', 's5', 's6']
def inch(n, seconds, much):
    ks = []
    for i in range(n + 1):
        a = 2 * math.pi * i / n
        hump = 0.5 - 0.5 * math.cos(a)
        ks.append((seconds * i / n, {'s3': {'p': (0, 3.2 * hump * much, 0)}, 's2': (22 * hump * much, 0, 0), 's1': (-4 * hump * much, 4 * math.sin(a), 0), 'head': (-16 * hump * much, 6 * math.sin(a + 0.7), 0), 's4': (-22 * hump * much, 0, 0), 's5': (2 * hump * much, 0, 0), 's6': (20 * hump * much, 0, 0), 'body': {'p': (0, 0, 2 * math.sin(a) * much)}}))
    return ks
b.move('IDLE', 4, [(0, {}), (0.8, {'s3': {'s': (1.08, 1.08, 1)}, 'head': (6, 10, 0)}), (1.4, {'s3': {'s': (1, 1, 1)}, 's4': {'s': (1.1, 1.1, 1)}, 's1': (0, 8, 0)}), (2, {'s4': {'s': (1, 1, 1)}, 's5': {'s': (1.12, 1.12, 1)}, 'head': (0, -8, 0)}), (2.6, {'s5': {'s': (1, 1, 1)}, 's6': (0, 14, 0), 's1': (0, -6, 0)}), (3.3, {'head': (-6, 0, 0), 's6': (0, -6, 0)}), (4, {n: ({'r': (0, 0, 0), 's': (1, 1, 1)} if n in ('s3', 's4', 's5') else (0, 0, 0)) for n in ('s3', 's4', 's5', 's6', 's1', 'head')})], loop=True)
b.move('MOVE', 1.2, inch(12, 1.2, 1), loop=True)
b.move('EAT', 1.2, [(0, {'s2': (-14, 0, 0), 's1': (-10, 0, 0), 'head': (-16, 0, 0)}), (0.15, {'jaw_left': (0, 26, 0), 'jaw_right': (0, -26, 0), 'head': (-24, 0, 0)}), (0.3, {'jaw_left': (0, 0, 0), 'jaw_right': (0, 0, 0), 'head': (-4, 6, 0), 's1': {'s': (1.08, 1.08, 1), 'r': (-10, 0, 0)}}), (0.55, {'jaw_left': (0, 26, 0), 'jaw_right': (0, -26, 0), 'head': (-26, -6, 0), 's1': {'s': (1, 1, 1), 'r': (-10, 0, 0)}, 's2': {'s': (1.08, 1.08, 1), 'r': (-14, 0, 0)}}), (0.7, {'jaw_left': (0, 0, 0), 'jaw_right': (0, 0, 0), 'head': (-2, -6, 0), 's2': {'s': (1, 1, 1), 'r': (-14, 0, 0)}, 's3': {'s': (1.06, 1.06, 1)}}), (1.2, {'s3': {'s': (1, 1, 1)}, 's2': {'r': (-14, 0, 0), 's': (1, 1, 1)}, 's1': {'r': (-10, 0, 0), 's': (1, 1, 1)}, 'head': (-16, 0, 0)})], loop=True)
ball_ = {'body': {'r': (0, 0, 90), 'p': (3, .4, 0)}, 's2': (52, 0, 0), 's1': (54, 0, 0), 'head': (50, 0, 0), 's4': (-52, 0, 0), 's5': (-54, 0, 0), 's6': (-50, 0, 0)}
b.move('CURL', 0.7, [(0.1, {'head': (-20, 0, 0), 's1': (-10, 0, 0)}), (0.32, {n: ({'r': tuple(x * 0.7 for x in p['r']), 'p': (2, 1, 0)} if isinstance(p, dict) else tuple(x * 0.7 for x in p)) for n, p in ball_.items()}), (0.5, ball_), (0.7, {**ball_, 'head': (54, 0, 0)})])
b.move('DEATH', 0.9, [(0.2, {'head': (-20, 0, 0), 's1': (-12, 0, 0)}), (0.55, {'body': {'r': (0, 0, 130), 'p': (0, 4, 0)}, 's2': (10, 0, 0), 's4': (-8, 0, 0)}), (0.7, {'body': {'r': (0, 0, 180), 'p': (0, 6, 0)}, 's2': (-3, 0, 0), 's1': (-4, 0, 0), 'head': (4, 0, 0), 's4': (3, 0, 0), 's5': (4, 0, 0)}), (0.9, {'body': {'r': (0, 0, 176), 'p': (0, 6, 0)}, 's2': (0, 0, 0), 's1': (-2, 0, 0), 'head': (-3, 0, 0), 's4': (0, 0, 0), 's5': (2, 0, 0), 's6': (2, 0, 0)})])

# ==== The ear in the wall ====
# The colour of the plaster it's set in.
LIME = hexes('6a5235 8f744e ab8e64 bfa277 ccb288 d8c199')
e = Sculpt('WallEar', 'hod/wall_ear', seed=245, note='Set into the plaster of a corridor, and easy to miss.')
lobe, hollow = clay(LIME, fingers=0.8, base=3), clay(LIME, base=0.7, fingers=0.4)
e.part('body', None, (0, 24, 0))
e.part('ear', 'body', (0, -9, 8), (-4, -5, -1, 8, 10, 2, hollow))
# Everything that stands out from the wall, so that it can swell and turn as one.
e.part('shell', 'ear', (0, 0, -1))
for n, at, box, turn, coat in (
    ('bowl', (0.6, -4.9, -0.1), (-3, -1.5, 0, 6, 3, 1), 6, hollow),
    ('base', (-0.6, 4.6, -0.13), (-2.5, -1.5, 0, 5, 3, 1), 16, hollow),
    ('crown', (0.65, -6.25, -2.6), (-3, -1, 0, 6, 2, 3), 5, lobe),
    ('hook', (-2.74, -5.12, -2.32), (-1, -2, 0, 2, 4, 3), 41, lobe),
    ('rim', (4, -4.46, -2.78), (-1, -2.5, 0, 2, 5, 3), -32, lobe),
    ('helix', (4.48, -0.78, -2.7), (-1, -2.5, 0, 2, 5, 3), 15, lobe),
    ('sweep', (2.83, 3.07, -2.57), (-1, -2.5, 0, 2, 5, 3), 34, lobe),
    ('lobe', (-0.49, 5.53, -2.42), (-2, -2, 0, 4, 4, 3), 22, lobe),
    ('fold', (1.62, -1.25, -1.89), (-1, -2.5, 0, 2, 5, 2), 16, lobe),
    ('fork', (1.22, -3.58, -1.78), (-1, -1.5, 0, 2, 3, 2), -41, lobe),
    ('spur', (2.47, -3.63, -1.69), (-0.5, -1.5, 0, 1, 3, 2), 21, lobe),
    ('bridge', (0.1, 2.85, -2.16), (-1, -2, 0, 2, 4, 3), 42, lobe),
    ('tragus', (-3.34, 1.12, -2.68), (-1, -2, 0, 2, 4, 3), -14, lobe),
):
    e.part(n, 'shell', at, (*box, coat), rot=(0, 0, turn))
e.part('hole', 'ear', (-1.16, .21, -1.28), (-1.5, -2, 0, 3, 4, 1, flat((22, 17, 17))), rot=(0, 0, 9))
# A long way in. It's only there when it has heard you.
e.part('reed', 'hole', (0, 0, -.1), (-.5, -1, -.3, 1, 2, .6, lambda s: ((255, 176, 82), True)))
gone = {'s': (.02, .02, .02), 'p': (0, 0, 0)}
e.move('LISTEN', 6, [(0, {'reed': gone}), (2.2, {'shell': (0, 2, 0), 'reed': gone}), (3.1, {'shell': (0, 2, 0), 'lobe': (0, 0, 0)}), (3.3, {'shell': (0, -4, 0), 'lobe': (0, 0, 3)}), (3.6, {'shell': (0, 0, 0), 'lobe': (0, 0, 0)}), (6, {'shell': (0, 0, 0), 'reed': gone})], loop=True)
BIG = (1.34, 1.3, 1.7)
e.move('HEARD', 1.2, [(0, {'reed': gone, 'shell': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'hole': {'s': (1, 1, 1)}}), (0.08, {'shell': {'r': (0, 26, 0), 's': (.94, .92, .9)}, 'reed': gone}), (0.2, {'shell': {'r': (0, -22, 0), 's': BIG}, 'hole': {'s': (1.7, 1.5, 1)}, 'reed': {'s': (1, 1, 1), 'p': (.5, .3, 0)}, 'lobe': (0, 0, 9)}), (0.34, {'shell': {'r': (0, 0, 0), 's': BIG}, 'reed': {'s': (1, 1.2, 1), 'p': (-.5, -.4, 0)}, 'lobe': (0, 0, -5)}), (0.5, {'shell': {'r': (0, 3, 0), 's': (1.3, 1.26, 1.6)}, 'reed': {'s': (1, .7, 1), 'p': (.4, -.3, 0)}, 'lobe': (0, 0, 0)}), (0.7, {'shell': {'r': (0, -3, 0), 's': BIG}, 'reed': {'s': (1, 1.2, 1), 'p': (-.3, .4, 0)}}), (0.9, {'shell': {'r': (0, 0, 0), 's': (1.3, 1.26, 1.6)}, 'hole': {'s': (1.6, 1.5, 1)}, 'reed': {'s': (1, 1, 1), 'p': (0, 0, 0)}}), (1.2, {'shell': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'hole': {'s': (1, 1, 1)}, 'reed': gone, 'lobe': (0, 0, 0)})], ends=True)

for q in (f, v):
    q.settle(but=('CLING',) if q is f else ())
MADE = [f, v, h, b, e]
