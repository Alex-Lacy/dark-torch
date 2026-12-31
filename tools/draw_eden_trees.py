"""Da'at's two Trees, true and false alike: pale smooth bark, leaves darker than the trees round them, the cord a fruit hangs by, and the two fruits.
Da'at shows no colour, so all of it is drawn to be told apart by brightness. The colours are for whoever brings colour with them.

    python3 tools/draw_eden_trees.py
"""
import json
import math
from pathlib import Path
from random import Random

from PIL import Image

A = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch'
TEX, OUT = 'darktorch:block/abyss/', A / 'textures/block/abyss'
SIDES, ALL = ('north', 'south', 'east', 'west'), ('north', 'south', 'east', 'west', 'up', 'down')


def hexes(s):
    return [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in s.split()]


def pick(ramp, t):
    return ramp[max(0, min(len(ramp) - 1, round(t)))]


def noise(seed, wide, tall):
    """Smooth noise that meets itself at the edges of a 16 by 16 tile."""
    r = Random(seed)
    n, m = 16 // wide, 16 // tall
    at = [[r.uniform(-1, 1) for _ in range(n)] for _ in range(m)]

    def get(x, y):
        x, y = x / wide, y / tall
        i, j = math.floor(x), math.floor(y)
        u, v = (t * t * (3 - 2 * t) for t in (x - i, y - j))
        g = lambda a, b: at[(j + b) % m][(i + a) % n]
        return (g(0, 0) * (1 - u) + g(1, 0) * u) * (1 - v) + (g(0, 1) * (1 - u) + g(1, 1) * u) * v
    return get


def write(path, data):
    (A / path).write_text(json.dumps(data, indent=1) + '\n')


def model(name, data):
    write(f'models/block/abyss/{name}.json', data)
    return TEX + name


# ---- Bark: smooth, like something with bone under it. Creases where it bends, and here and there a shut slit. ----

BARK = hexes('6d6259 9a8d7e c3b8a6 ded5c4 efe8da fbf7ec')
CREASES = ((), (), ((6, (5, 8)), (12, (10, 12))), ())


def bark(v):
    # One grain for all of them, so that they run on into one another.
    long, wide, fine = noise(41, 4, 16), noise(44, 8, 8), noise(50 + v, 4, 4)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), (*pick(BARK, 3.2 + 1.5 * long(x, y) + .8 * wide(x, y) + .55 * fine(x, y) * (0 < x < 15 and 0 < y < 15)), 255))
    for y, (a, b) in CREASES[v]:
        for x in range(a, b + 1):
            end = x in (a, b)
            im.putpixel((x, y), (*BARK[2 if end else 1], 255))
            if not end: im.putpixel((x, (y + 1) % 16), (*BARK[5], 255))
    if v == 3:          # The slit.
        for x, y, c in ((7, 9, 1), (6, 10, 1), (7, 10, 0), (8, 10, 1), (6, 11, 1), (7, 11, 0), (8, 11, 1), (6, 12, 1), (7, 12, 0), (8, 12, 1), (7, 13, 1), (5, 10, 5), (5, 11, 5), (5, 12, 5), (9, 11, 4), (9, 12, 4), (7, 14, 5), (7, 8, 4)):
            im.putpixel((x, y), (*BARK[c], 255))
    im.save(OUT / f'eden_bark{f"_{v}" if v else ""}.png')
    return model(f'eden_bark{f"_{v}" if v else ""}', {'parent': 'minecraft:block/cube_all', 'textures': {'all': TEX + f'eden_bark{f"_{v}" if v else ""}'}})


# ---- The other bark: black and plated, like something that burned and went on growing. What shows between the plates is pale. ----

BLACK = hexes('b9ae9a 0b090c 141118 1f1a22 2c2630 40384a')


def dark_bark(v):
    r, long, fine = Random(90 + v), noise(47, 8, 16), noise(60 + v, 4, 4)
    im = Image.new('RGBA', (16, 16))
    # Plates, taller than wide, in columns that don't line up. The columns run on from block to block.
    cols, tops = ((0, 5), (5, 11), (11, 16)), [sorted(r.sample(range(1, 15), 2)) for _ in range(3)]
    for (a, b), cut in zip(cols, tops):
        for y in range(16):
            for x in range(a, b):
                edge = 1.3 if x == a else -1.2 if x == b - 1 else 0
                top = min((y - c) % 16 for c in cut)
                im.putpixel((x, y), (*pick(BLACK[1:], 1.7 + long(x, y) * .7 + fine(x, y) * .7 * (0 < y < 15) + edge + (1.2 if top == 1 else -1.6 if top == 0 else 0)), 255))
        # In a few of the cracks, a thread of the pale wood under it.
        if v:
            y = r.choice(cut)
            for x in range(a + 1, b - 1 - r.randint(0, 1)): im.putpixel((x, y), (*(BLACK[0] if v == 3 else (112, 103, 96)), 255))
    name = f'eden_dark_bark{f"_{v}" if v else ""}'
    im.save(OUT / f'{name}.png')
    return model(name, {'parent': 'minecraft:block/cube_all', 'textures': {'all': TEX + name}})


# ---- Leaves: long and narrow, lying over one another, and dark. ----

LEAF = hexes('0f1612 1a2620 293a2e 3c5342 587262')


PALE = hexes('7d8a78 a3ad97 c6ccb4 e2e4cf f6f5e6')


def crown(v, ramp=LEAF, name='eden_crown'):
    r = Random(70 + v)
    im = Image.new('RGBA', (16, 16))
    for _ in range(32):
        x, y, a, n = r.randrange(16), r.randrange(16), r.choice((-1, 1)), r.randint(4, 6)
        tone = r.uniform(.6, 2.8)
        for i in range(n):
            q = ((x + a * (i // 2)) % 16, (y + i) % 16)
            im.putpixel(q, (*pick(ramp, tone + (1.2 if i == 1 else 0) - (1 if i == n - 1 else 0)), 255))
            if 0 < i < n - 1: im.putpixel(((q[0] + 1) % 16, q[1]), (*pick(ramp, tone - .9), 255))
    name += f'_{v}' if v else ''
    im.save(OUT / f'{name}.png')
    return model(name, {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:cutout', 'textures': {'all': TEX + name}})


# ---- The cord: two strands twisted, pale, with something dark running down between them. ----

def cord():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            k = (x + y) % 4
            im.putpixel((x, y), (*(BARK[1], BARK[3], BARK[5], BARK[4])[k], 255) if k or y % 8 > 1 else (58, 40, 44, 255))
    im.save(OUT / 'eden_stalk.png')


def box(a, b, texture, uv=None, faces=ALL, **more):
    """A box whose faces are cut from the middle of a sheet at their own size, if nothing else is said."""
    out = {}
    for f in faces:
        w, h = (b[0] - a[0], b[2] - a[2]) if f in ('up', 'down') else (b[0] - a[0] if f in ('north', 'south') else b[2] - a[2], b[1] - a[1])
        out[f] = {'uv': (uv or {}).get(f) or [0, 0, w, h], 'texture': texture}
    return {'from': list(a), 'to': list(b), 'faces': out, **more}


def stalk():
    bends = ((7, 12, 7), (6.6, 8, 7.2), (7.2, 4, 7.4), (7, 0, 7))
    return model('eden_stalk', {'parent': 'minecraft:block/block', 'textures': {'particle': TEX + 'eden_bark', 'all': TEX + 'eden_stalk'},
                                'elements': [box((x, y, z), (x + 2, y + 4, z + 2), '#all', {f: [k * 3, 0, k * 3 + 2, 4] for f in SIDES}) for k, (x, y, z) in enumerate(bends)]})


# ---- The fruits ----

PLUM = hexes('07060c 100d18 1b1626 2b2340 4a3f68 8f86ac f6f0dc')
GOLD = hexes('7a4a1c b9842c e2b04c f6d984 fdf0be fffdf0')
SEED = hexes('5c1422 93203a c8385a ea6d80 ffe2d2')


def ball(size, x, y, squash=1.0):
    """How lit a round thing is at a place on one of its sides, the light coming from above and to the left."""
    u, v = (x + .5) / size * 2 - 1, ((y + .5) / size * 2 - 1) * squash
    return -.55 * u - .75 * v, math.hypot(u, v)


GREEN = hexes('1f3a1c 325329 58a040 83ae44 a9d060')
AMBER = hexes('9a602f f0b850 ffe59e')


def leaf_on(im, top, ramp):
    """A leaf, eight long and four high, in the last quarter of a fruit's sheet."""
    for y, row in enumerate(('..12220.', '12334421', '01233210', '..0110..')):
        for x, c in enumerate(row):
            im.putpixel((x, top + y), (*ramp[int(c)], 255) if c != '.' else (0, 0, 0, 0))
    for y in range(4, 8):       # And under it the wood of its stem.
        for x in range(8): im.putpixel((x, top + y), (*hexes('33211d 4a3228 5f4433')[(x + y) % 3], 255) if x < 4 else (0, 0, 0, 0))


def dark_fruit():
    """A black plum with a slit of amber in it, shut down to a line in the middle. It's what an eye does in the light."""
    im = Image.new('RGBA', (16, 32))
    for k in range(4):
        X, Y = k % 2 * 8, k // 2 * 8
        for y in range(8):
            for x in range(8):
                lit, off = ball(8, x, y)
                im.putpixel((X + x, Y + y), (*pick(PLUM, 1.9 + 1.7 * lit - .5 * off), 255))
        for x, y, c in ((2, 1, 5), (1, 2, 5), (1, 1, 6)): im.putpixel((X + x, Y + y), (*PLUM[c], 255))
        if k % 2: continue
        # Front and back: the slit, and the dark round it.
        for x in range(0, 8): im.putpixel((X + x, Y + 2), (*PLUM[0], 255)), im.putpixel((X + x, Y + 6), (*PLUM[0], 255))
        for y, row in ((3, '.211.10.'), (4, '2111.110'), (5, '.11..00.')):
            for x, c in enumerate(row): im.putpixel((X + x, Y + y), (*(PLUM[0] if c == '.' else AMBER[int(c)]), 255))
    for y in range(8):      # Its top, and its underside.
        for x in range(8):
            off = math.hypot(x - 3.5, y - 3.5)
            im.putpixel((x, 16 + y), (*pick(PLUM, 3.4 - .45 * abs(off - 3) - (2.6 if off < 1.5 else 0)), 255))
            im.putpixel((8 + x, 16 + y), (*pick(PLUM, .6 + (1.4 if off < 1 else 0)), 255))
    leaf_on(im, 24, GREEN)
    im.save(OUT / 'knowledge_fruit.png')


def pale_fruit():
    """A pale round thing, open on one side on its own seeds. It beats, slowly, twice and a rest."""
    beat = [0, .5, 1, .55, .3, .85, .45, .2, .08, 0, 0, 0]
    im = Image.new('RGBA', (16, 32 * len(beat)))
    veins = {0: ((3, 1), (3, 2), (2, 3), (2, 4), (1, 5)), 1: ((5, 0), (5, 1), (4, 2), (4, 3), (5, 4), (6, 5)), 2: ((1, 1), (2, 2), (3, 3), (3, 4), (3, 5), (4, 6)), 3: ((6, 1), (5, 2), (5, 3), (4, 4))}
    for f, b in enumerate(beat):
        T = 32 * f
        for k in range(4):
            X, Y = k % 2 * 8, T + k // 2 * 8
            for y in range(8):
                for x in range(8):
                    lit, off = ball(8, x, y)
                    im.putpixel((X + x, Y + y), (*pick(GOLD, 3.9 + .9 * lit - .5 * off + .9 * b), 255))
            for x, y in veins[k]:
                im.putpixel((X + x, Y + y), (*pick(GOLD, 1.9 + 1.4 * b), 255))
        # Open down to its seeds, front and back.
        for Y in (0, 8):
            for y in range(1, 8):
                for x in range(3, 8):
                    q = math.hypot((x - 5) / 2.5, (y - 4) / 3.4)
                    if q > 1: continue
                    pip = (x, y) in ((5, 2), (6, 4), (4, 4), (5, 6))
                    im.putpixel((x, T + Y + y), (*((122, 40, 24) if q > .78 else SEED[4] if pip else SEED[(2 if x < 5 else 1) + (b > .6)]), 255))
        for y in range(8):
            for x in range(8):
                off = math.hypot(x - 3.5, y - 3.5)
                im.putpixel((x, T + 16 + y), (*pick(GOLD, 4 - .5 * abs(off - 3) - (3 if off < 1.5 else 0) + .8 * b), 255))
                im.putpixel((8 + x, T + 16 + y), (*pick(GOLD, 3 + (1.5 if off < 1 else 0) + b), 255))
        leaf_on(im, T + 24, GREEN)
    im.save(OUT / 'life_fruit.png')
    (OUT / 'life_fruit.png.mcmeta').write_text(json.dumps({'animation': {'width': 16, 'height': 32, 'interpolate': True, 'frames': [{'index': i, 'time': 5 if i < 8 else 9} for i in range(len(beat))]}}) + '\n')


def fruit(name, glows):
    """The sheet is 16 by 32: four sides of 8, then the top and the underside, then leaves."""
    at = lambda x, y, w=8, h=8: [x, y / 2, x + w, (y + h) / 2]
    sides = {'north': at(0, 0), 'east': at(8, 0), 'south': at(0, 8), 'west': at(8, 8), 'up': at(0, 16), 'down': at(8, 16)}
    cut = lambda f, x, y, w, h: [sides[f][0] + x, sides[f][1] + y / 2, sides[f][0] + x + w, sides[f][1] + (y + h) / 2]
    # Life's is the brightest thing in the grove, or it would be lost against the bark.
    lit = {'light_emission': 15, 'shade': False} if glows else {}
    body = [box((4, 5, 5), (12, 10.5, 11), '#all', {**{f: cut(f, 0, .5, 8, 7) if f in ('north', 'south') else cut(f, 1, .5, 6, 7) for f in SIDES}, 'up': cut('up', 0, 1, 8, 6), 'down': cut('down', 0, 1, 8, 6)}, **lit),
            box((5, 5, 4), (11, 10.5, 12), '#all', {**{f: cut(f, 1, .5, 6, 7) if f in ('north', 'south') else cut(f, 0, .5, 8, 7) for f in SIDES}, 'up': cut('up', 1, 0, 6, 8), 'down': cut('down', 1, 0, 6, 8)}, **lit),
            box((5, 3.5, 5), (11, 11.5, 11), '#all', {**{f: cut(f, 1, 0, 6, 8) for f in SIDES}, 'up': cut('up', 1, 1, 6, 6), 'down': cut('down', 1, 1, 6, 6)}, **lit)]
    # The sides with the cut in them stand a hair proud, so that it's whole.
    face = [box((5, 4.5, z), (11, 11, z), '#all', {f: at(1, y, 6, 6.5)}, (f,), **lit) for f, z, y in (('north', 3.9, 1), ('south', 12.1, 9))]
    neck = box((7, 13, 7), (9, 16, 9), '#cord', {f: [0, 0, 2, 3] for f in SIDES}, SIDES)
    stem = box((6.6, 11.5, 6.6), (9.4, 13.4, 9.4), '#all', {f: at(0, 28, 3, 2) for f in ALL})
    # They stand up out of it as they do in the picture of it, whichever side it's seen from.
    leaf, back = at(0, 24, 8, 4), at(0, 24, 8, 4)[2:3] + at(0, 24, 8, 4)[1:2] + at(0, 24, 8, 4)[0:1] + at(0, 24, 8, 4)[3:4]
    more = []
    for turned in (0, 1):
        for right in ((1, 0) if glows else (1,)):
            a, b = ((8.6, 12, 8), (16.6, 16, 8)) if right else ((-0.6, 12, 8), (7.4, 16, 8))
            one, other = (leaf, back) if right else (back, leaf)
            faces, spin = {'south': one, 'north': other}, {'origin': [8, 12.4, 8], 'axis': 'z', 'angle': 10 if right else -10}
            if turned:
                a, b, faces, spin = (8, a[1], a[0]), (8, b[1], b[0]), {'west': one, 'east': other}, {'origin': [8, 12.4, 8], 'axis': 'x', 'angle': -10 if right else 10}
            more.append(box(a, b, '#all', faces, tuple(faces), rotation=spin))
    if not glows:       # What the flower left, underneath.
        more += [box((x, 2, z), (x + 1, 3, z + 1), '#all', {f: at(0, 16, 1, 1) for f in ALL}) for x, z in ((6, 6), (9, 6), (6, 9), (9, 9))]
    return model(name, {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'particle': TEX + name, 'all': TEX + name, 'cord': TEX + 'eden_stalk'}, 'elements': [*body, *face, neck, stem, *more]})


def state(blocks, variants):
    for b in blocks:
        write(f'blockstates/{b}.json', {'variants': {'': variants if len(variants) > 1 else variants[0]}})


barks = [bark(v) for v in range(4)]
crowns = [crown(v) for v in range(3)]
darks = [dark_bark(v) for v in range(4)]
pales = [crown(v, PALE, 'eden_pale_crown') for v in range(3)]
cord()
dark_fruit()
pale_fruit()
state(('doubt_dark_bark', 'knowledge_dark_wood'), [{'model': m, 'weight': w} for m, w in zip(darks, (12, 12, 6, 1))])
state(('doubt_bark', 'knowledge_wood', 'life_wood'), [{'model': m, 'weight': w} for m, w in zip(barks, (12, 12, 6, 1))])
state(('doubt_crown', 'knowledge_leaves'), [{'model': m} for m in crowns])
state(('doubt_glow', 'life_leaves'), [{'model': m} for m in pales])
state(('doubt_stalk', 'knowledge_stalk', 'life_stalk'), [{'model': stalk()}])
state(('knowledge_fruit', 'doubt_dark_fruit'), [{'model': fruit('knowledge_fruit', False)}])
state(('life_fruit', 'doubt_pale_fruit'), [{'model': fruit('life_fruit', True)}])
