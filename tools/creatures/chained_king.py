"""The Chained Dragon's king: Zahhak, bareheaded and waist-deep in burning pitch, with a torn mound at each shoulder where a serpent grows.

Built at a third of his size, with his hips at the ground. His serpents aren't here: the fight puts their heads where they strike, and draws their
necks back to him. Where his fists go is given in blocks from where he stands (left, up, forward), and his arms bend to reach there."""
from sculpt import *

BLACK = hexes('0c0a0c 181418 261f23 382d30 4e3f40 685451 867066')
FIRE = [(90, 14, 6), (178, 42, 10), (240, 104, 22), (255, 184, 74), (255, 236, 168)]
IRON = hexes('131417 22252a 353a41 4f565f 6e7680 97a0a8')
RUST = hexes('3a1b10 5e2c16 84421e')
GOLD = hexes('3c270c 6e4a16 a87a28 d8ae50 f6df96')
BONE = hexes('6e6048 9c8c6c c8ba94 e8dec0')
HAIR = hexes('0b090c 1c181c 302a2f 4a4144 6a5e5c')
ROBE = hexes('1c0a0c 341014 521a1c 742824 96402e')

hide = skin(BLACK, base=2.9, rough=1.0)
cracked = ember(hide, FIRE, much=.16, size=6)
deep = ember(skin(BLACK, base=1.2, rough=.8), FIRE, much=.5, size=5)
hot = lit(lambda s: pick(FIRE, 2.1 + 1.5 * s.noise(s.X, s.Y, s.Z, 5) - (.8 if s.edge else 0)))
old_iron = iron(IRON, rust=RUST)
curls = scales(HAIR, 3, 3, base=1.9, gloss=1.3)
B = 16 / 3


def rib(p):
    """Skin drawn tight over a bone: light along its middle, dark under it, and fire where it's split."""
    t = 2.4 + 1.5 * math.sin(math.pi * (p.y + .5) / p.h) + .7 * p.noise(p.X, p.Y, p.Z, 4) + p.light * .5 - (1.4 if p.y == p.h - 1 else 0)
    if abs(p.noise(p.X, p.Y, p.Z, 6)) < .035: return pick(FIRE, 2), True
    return pick(BLACK, t)


s = Sculpt('ChainedKing', 'malkuth/chained_king', seed=90, note='A king to the waist, in chains, with somewhere for a serpent at each shoulder.')
s.part('body', None, (0, 24, 0), (-14, -21, -9, 28, 14, 18, hide), (-17, -10, -11, 34, 20, 23, deep), (-18, -19, -12, 36, 5, 25, old_iron), (-4, -21, -13, 8, 9, 2, old_iron), (-2, -19, -14, 4, 5, 1, flat((8, 6, 8))))
# What's left of a king's robe, spread on the pitch round him and burning along its hem.
for i, (x, z, w, a, b) in enumerate(((0, -12, 30, -20, 0), (0, 13, 32, 20, 0), (-18, 0, 24, 0, -22), (18, 0, 24, 0, 22))):
    def panel(p, cut=cloth(ROBE, folds=1.5, torn=7, down=1.2)):
        c = cut(p)
        return (pick(FIRE, 1 + 2.4 * p.r.random()), True) if c and p.y > 13 and p.noise(p.X, p.Y, p.Z, 3) > .25 else c
    s.part(f'robe_{i}', 'body', (x, -15, z), (-w / 2, 0, -.5, w, 22, 1, panel) if z else (-.5, 0, -w / 2, 1, 22, w, panel), rot=(a, 0, -b))
s.part('belly', 'body', (0, -18, 0), (-10, -36, -5, 20, 36, 12, hot), (-3, -36, 5, 6, 36, 5, scales(BLACK, 3, 4, base=3, gloss=1.4)),
       (-10, -9, -7, 9, 9, 5, hide), (1, -9, -7, 9, 9, 5, hide))
for i in range(4):
    w, d, y = 12 + i * 1.5, 18 + i * 2, -16 - i * 7
    s.part(f'ribs_{i}', 'belly', (0, y, 1), *((x, -2.5, -d / 2, w, 5, d, rib) for x in (-w - 1, 1)), (-1.5, -3, -d / 2 - 1, 3, 6, 3, hide), rot=(5, 0, 0))
s.part('chest', 'belly', (0, -38, 0), (-26, -20, -12, 25, 20, 25, cracked), (1, -20, -12, 25, 20, 25, cracked), (-2, -18, -10, 4, 17, 21, hot), (-23, -5, -13, 21, 7, 4, rib), (2, -5, -13, 21, 7, 4, rib),
       (-30, -27, -8, 60, 8, 18, hide), (-14, -31, -5, 28, 5, 13, hide), (-3, -26, 11, 6, 26, 4, scales(BLACK, 3, 4, base=3, gloss=1.4)), (-20, -19, 12, 14, 14, 3, hide), (6, -19, 12, 14, 14, 3, hide))
# Where they come out of him: old scars heaped up round it, and scales that have begun to spread down his back and his breast.
for side, k in (('left', 1), ('right', -1)):
    s.part(f'mound_{side}', 'chest', (22 * k, -24, 4), (-9, -7, -9, 18, 9, 18, scales(BLACK, 4, 3, base=2.6, gloss=1.5)), (-7, -10, -7, 14, 4, 14, ember(scales(BLACK, 4, 3, base=2, gloss=1.3), FIRE, much=.3, size=3)),
           (-10, 0, -10, 8, 9, 20, scales(BLACK, 4, 3, base=2.4, gloss=1.4)), (2, 1, -10, 8, 8, 20, scales(BLACK, 4, 3, base=2.4, gloss=1.4)), rot=(0, 0, 6 * k))
    # The nails he was hung on the mountain by.
    s.part(f'nail_{side}', 'chest', (12 * k, -26, -3), (-1.5, -11, -1.5, 3, 24, 3, old_iron), (-4, -14, -4, 8, 3, 8, iron(IRON, worn=1.5)), rot=(24, 0, 14 * k))


def links(n, w=5):
    """A chain of so many links hanging down, each across the last."""
    out = []
    for i in range(n):
        a, b = (w, 2) if i % 2 == 0 else (2, w)
        y = i * (w - .5)
        out += [(-a / 2, y, -b / 2, a, 2, b, old_iron), (-a / 2, y + w, -b / 2, a, 2, b, old_iron)]
        out += [(-a / 2, y + 2, -b / 2, 2, w - 2, 2, old_iron), (a / 2 - 2, y + 2, -b / 2, 2, w - 2, 2, old_iron)] if a > b else [(-a / 2, y + 2, -b / 2, 2, w - 2, 2, old_iron), (-a / 2, y + 2, b / 2 - 2, 2, w - 2, 2, old_iron)]
    return out


# Crossed on his breast, from the nails to the hoop.
for side, k in (('left', 1), ('right', -1)):
    s.part(f'cross_{side}', 'chest', (19 * k, -21, -14.5), *links(9), rot=(-3, 0, 38 * k))
s.part('neck', 'chest', (0, -29, 0), (-6, -8, -5, 12, 11, 11, hide), (-7, -3, -6, 14, 3, 13, old_iron))
face = skin(BLACK, base=4.1, rough=.8)
s.part('head', 'neck', (0, -7, 0), (-9, -21, -10, 18, 21, 18, face), (-10, -24, -7, 20, 19, 18, curls), (-12, -11, -3, 24, 14, 15, curls), (-9, -25, -9, 18, 4, 16, curls),
       # The band a crown sat on.
       (-10, -19.5, -11, 20, 3, 20, metal(GOLD, stain=hexes('2a2018 4a3a26'))), (-10, -16, -12, 20, 3, 4, face), (-2, -13, -13, 4, 7, 3, face), (-8, -10, -11, 5, 4, 2, face), (3, -10, -11, 5, 4, 2, face), (-8, -5, -11.5, 16, 2, 3, curls))
s.paint('head', 0, 'front', 0, 0, ['..................'] * 8 + ['..kkkkkk..kkkkkk..', '..kYYYyk..kyYYYk..', '..kyYyok..koyYyk..', '..kkkkkk..kkkkkk..'], {'k': (6, 4, 6), 'y': FIRE[3], 'Y': FIRE[4], 'o': FIRE[2]}, shines='yYo')
# His beard is cut square, as a king of Persia's was, in rows of curls.
s.part('jaw', 'head', (0, -5, -2), (-8, 0, -9, 16, 6, 10, curls), (-7.5, 6, -9.5, 15, 18, 7, curls), (-5.5, -.5, -8, 11, 1, 8, flat((30, 6, 6))), (-5.5, 24, -9, 11, 2, 6, curls))
for side, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{side}', 'chest', (31 * k, -18, 0), (-9, -8, -8, 18, 16, 17, cracked), (-7, 5, -7, 14, 26, 14, cracked), (-6, 28, -6, 12, 8, 12, hide))
    s.part(f'fore_{side}', f'arm_{side}', (0, 38, 0), (-7, -6, -7, 14, 11, 14, cracked), (-6, 4, -6, 12, 24, 12, cracked), (-8, 15, -8, 16, 8, 16, old_iron), (-3, 17, 8, 6, 5, 3, old_iron))
    s.part(f'fist_{side}', f'fore_{side}', (0, 29, 0), (-7, -1, -8, 14, 13, 15, hide), (-8, 5, -9, 16, 7, 10, hide), ((-10 if k > 0 else 6), 0, -6, 4, 9, 7, hide), *((-7 + i * 3.7, 4, -10, 3, 7, 2, rib) for i in range(4)))
    s.part(f'chain_{side}', f'fore_{side}', (0, 19, 10), *links(5))


# ---- Where he puts his hands ----

def turn(rx, ry, rz):
    x, y, z = map(math.radians, (rx, ry, rz))
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return ((cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx), (sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx), (-sy, cy * sx, cy * cx))


mul = lambda a, b: tuple(tuple(sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)) for i in range(3))
on = lambda m, v: tuple(sum(m[i][j] * v[j] for j in range(3)) for i in range(3))
back = lambda m, v: tuple(sum(m[j][i] * v[j] for j in range(3)) for i in range(3))
plus = lambda *v: tuple(map(sum, zip(*v)))
less = lambda a, b: tuple(x - y for x, y in zip(a, b))
size = lambda v: math.sqrt(sum(x * x for x in v))
unit = lambda v: tuple(x / max(1e-6, size(v)) for x in v)
cross = lambda a, b: (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
UPPER, LOWER = 38, 36


def pointed(d):
    """The turn that points something that hangs straight down along d, forward being the easy way."""
    d = unit(d)
    x = math.acos(max(-1, min(1, d[1])))
    return -math.degrees(x), math.degrees(math.atan2(-d[0], -d[2])) if math.sin(x) > .02 else 0, 0


def pose(left, right, body=(0, 0, 0), at=(0, 0, 0), belly=(0, 0, 0), chest=(0, 0, 0), head=(0, 0, 0), neck=(0, 0, 0), jaw=0, out=(1, 1), chains=0, breath=0, fists=(0, 0)):
    """left and right: where each fist goes, in blocks (left, up, forward). out: how far each elbow stands out, or up if it's a pair of its own."""
    m, o = turn(*body), (at[0], 24 - at[1], at[2])
    out_ = {'body': {'r': body, 'p': at}, 'belly': belly, 'chest': {'r': chest, 's': (1 + .018 * breath, 1 + .01 * breath, 1 + .035 * breath)}, 'head': head, 'neck': neck, 'jaw': (jaw, 0, 0)}
    for part, r in (('belly', belly), ('chest', chest)):
        o, m = plus(o, on(m, s.parts[part]['at'])), mul(m, turn(*r))
    for k, side, to, wide in ((1, 'left', left, out[0]), (-1, 'right', right, out[1])):
        goal = less(back(m, less((to[0] * B, 24 - to[1] * B, -to[2] * B), o)), s.parts[f'arm_{side}']['at'])
        far = min(size(goal), UPPER + LOWER - .5)
        way = unit(goal)
        along = (UPPER ** 2 - LOWER ** 2 + far ** 2) / (2 * far)
        pole = (k * wide[0], wide[1], wide[2]) if isinstance(wide, tuple) else (k * wide, .7, .5)
        off = unit(less(pole, tuple(sum(a * b for a, b in zip(pole, way)) * w for w in way)))
        elbow = plus(tuple(w * along for w in way), tuple(w * math.sqrt(max(0, UPPER ** 2 - along ** 2)) for w in off))
        first = pointed(elbow)
        out_[f'arm_{side}'] = first
        out_[f'fore_{side}'] = pointed(back(turn(*first), less(tuple(w * far for w in way), elbow)))
        out_[f'fist_{side}'] = (fists[0 if k > 0 else 1], 0, 0)
        # Whatever his arm does, a chain hangs.
        hang = back(mul(mul(m, turn(*first)), turn(*out_[f'fore_{side}'])), (0, 1, 0))
        x, y, z = pointed((hang[0], hang[1], hang[2]))
        out_[f'chain_{side}'] = (x + chains, y, chains * .6)
    return out_


def smooth(keys):
    """No part goes the long way round between one key and the next."""
    was = {}
    for _, p in keys:
        for part, v in p.items():
            r = list(v['r'] if isinstance(v, dict) else v)
            if part in was:
                r = [a + 360 * round((b - a) / 360) for a, b in zip(r, was[part])]
            was[part] = r
            if isinstance(v, dict): v['r'] = tuple(r)
            else: p[part] = tuple(r)
    return keys


STAND = dict(left=(7.6, 3.4, 3.6), right=(-7.6, 3.4, 3.6))
LEANT = dict(body=(6, 0, 0), belly=(12, 0, 0), chest=(8, 0, 0), neck=(-8, 0, 0), head=(-8, 0, 0))
TABLE = dict(left=(4.6, 5, 9.6), right=(-4.6, 5, 9.6))


def moves(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, pose(**k)) for t, k in keys]), **more)


# He looks from one of them to the other, and breathes as somebody does who has been standing for a thousand years.
idle = [(t, dict(left=(7.6 + .2 * math.sin(a), 3.4 + .4 * math.sin(a), 3.6), right=(-7.6 + .2 * math.sin(a + 1), 3.4 + .4 * math.sin(a + 1.4), 3.6), belly=(2 + 1.5 * math.sin(a), 2 * math.sin(a / 2), 1.6 * math.sin(a / 2)), chest=(3 - 2 * math.sin(a), 2.5 * math.sin(a / 2), 0),
                 neck=(6, 0, 0), head=(4 + 3 * math.sin(a), 20 * math.sin(a / 2), 4 * math.sin(a / 2)), jaw=3, chains=5 * math.sin(a + 2), breath=math.sin(a - .6), body=(0, 0, 0))) for t, a in ((i * .75, i * math.pi / 2) for i in range(9))]
moves('IDLE', 6, idle, loop=True)

# Going through it: his whole weight on one hip and then the other, and his arms pushing it behind him.
wade = []
for i in range(9):
    a = i * math.pi / 4
    c, d = math.cos(a), math.sin(a)
    wade.append((i * .3, dict(left=(8.4 + 1.2 * max(0, d), 4.4 + 1.6 * max(0, d), 3.4 + 5 * c), right=(-8.4 - 1.2 * max(0, -d), 4.4 + 1.6 * max(0, -d), 3.4 - 5 * c), body=(9, -9 * c, 5 * d), at=(-3 * d, 1.5 * abs(c) - 1.5, 0), belly=(5, 6 * c, -3 * d), chest=(4, 7 * c, -2 * d), neck=(-6, 0, 0), head=(-6, -6 * c, 0), jaw=5, chains=10 * d)))
moves('WADE', 2.4, wade, loop=True)

# Loosed. His hands come first and find the edge of it, then the crown of his head; he hauls himself up, and shouts, and there's no sound.
moves('RISE', 5, [
    (0, dict(left=(4, -14, 3), right=(-4, -14, 3), at=(0, -118, 0), belly=(20, 0, 0), chest=(20, 0, 0), head=(30, 0, 0))),
    (.9, dict(left=(5.5, 2, 5), right=(-5, -8, 4), at=(0, -114, 0), belly=(20, 0, 8), chest=(20, 0, 8), head=(30, 0, 0), chains=10)),
    (1.5, dict(left=(6, 1.4, 6), right=(-6, 2.6, 6), at=(0, -100, 0), belly=(24, 0, -6), chest=(20, 0, -5), head=(34, 0, 0), chains=-14)),
    (2.4, dict(left=(6.6, 1, 6.4), right=(-6.6, 1, 6.4), at=(0, -48, 0), body=(8, 0, 0), belly=(26, 0, 3), chest=(18, 0, 3), head=(30, 8, 0), chains=8, out=((1, -.6, .4), (1, -.6, .4)))),
    (3.0, dict(left=(7, 1.6, 6), right=(-7, 1.6, 6), at=(0, -16, 0), body=(6, 0, 0), belly=(18, 0, -2), chest=(12, 0, -2), neck=(4, 0, 0), head=(20, -6, 0), chains=-6)),
    (3.45, dict(left=(9, 5, 5), right=(-9, 5, 5), at=(0, 0, 0), belly=(8, 0, 0), chest=(6, 0, 0), head=(16, 0, 0), jaw=4, breath=-1)),
    (3.9, dict(left=(12.6, 12, 2), right=(-12.6, 12, 2), belly=(-8, 0, 0), chest=(-14, 0, 0), neck=(-10, 0, 0), head=(-24, 0, 0), jaw=34, breath=2.4, chains=20)),
    (4.2, dict(left=(13, 11.4, 1.4), right=(-13, 11.4, 1.4), belly=(-9, 0, 2), chest=(-15, 0, 1), neck=(-10, 0, 0), head=(-26, 7, 0), jaw=38, breath=2.8, chains=-16)),
    (4.45, dict(left=(12.6, 11, 2), right=(-12.6, 11, 2), belly=(-8, 0, -2), chest=(-13, 0, -1), neck=(-8, 0, 0), head=(-22, -8, 0), jaw=34, breath=2.2, chains=10)),
    (5, dict(**STAND, belly=(2, 0, 0), chest=(3, 0, 0), neck=(6, 0, 0), head=(4, 0, 0), jaw=3)),
], ends=True)

# Both arms go down into it. All of it swells, and all of him with it; and then up it comes.
moves('HEAVE', 5, [
    (0, dict(**STAND, belly=(2, 0, 0), chest=(3, 0, 0), neck=(6, 0, 0), head=(4, 0, 0), jaw=3)),
    (.7, dict(left=(9, 1, 5.4), right=(-9, 1, 5.4), belly=(12, 0, 0), chest=(8, 0, 0), head=(-6, 0, 0), jaw=4, breath=-1)),
    (1.5, dict(left=(9.4, -2.4, 5), right=(-9.4, -2.4, 5), body=(4, 0, 0), at=(0, -6, 0), belly=(18, 0, 3), chest=(12, 0, 0), neck=(-6, 0, 0), head=(-14, 6, 0), jaw=8, breath=.4, chains=6)),
    (2.4, dict(left=(9, -3.4, 4.6), right=(-9, -3.4, 4.6), body=(6, 0, 0), at=(0, -11, 0), belly=(22, 0, -3), chest=(14, 0, 0), neck=(-8, 0, 0), head=(-18, -6, 0), jaw=14, breath=1.6, chains=-6)),
    (3.25, dict(left=(8.6, -4.4, 4.4), right=(-8.6, -4.4, 4.4), body=(8, 0, 0), at=(0, -16, 0), belly=(26, 0, 0), chest=(17, 0, 0), neck=(-10, 0, 0), head=(-20, 0, 0), jaw=22, breath=2.6, chains=3)),
    (3.42, dict(left=(9.6, 5, 7), right=(-9.6, 5, 7), body=(2, 0, 0), at=(0, -2, 0), belly=(4, 0, 0), chest=(0, 0, 0), head=(-8, 0, 0), jaw=30, breath=1, out=((1, .2, .6), (1, .2, .6)))),
    (3.55, dict(left=(9.4, 19, 5), right=(-9.4, 19, 5), body=(-4, 0, 0), at=(0, 5, 0), belly=(-10, 0, 0), chest=(-14, 0, 0), neck=(-8, 0, 0), head=(-18, 0, 0), jaw=36, breath=.4, chains=24, out=((1, 0, .4), (1, 0, .4)))),
    (3.85, dict(left=(11, 18, 2), right=(-11, 18, 2), body=(-3, 0, 0), at=(0, 2, 0), belly=(-8, 0, 0), chest=(-12, 0, 0), neck=(-6, 0, 0), head=(-14, 0, 0), jaw=30, breath=0, chains=-18, out=((1, 0, .4), (1, 0, .4)))),
    (4.4, dict(left=(10.4, 8, 5), right=(-10.4, 8, 5), belly=(8, 0, 0), chest=(8, 0, 0), head=(12, 0, 0), jaw=10, breath=-.6, chains=8)),
    (5, dict(**STAND, belly=(2, 0, 0), chest=(3, 0, 0), neck=(6, 0, 0), head=(4, 0, 0), jaw=3)),
])

# What's under the pitch belongs to him too. He winds right round, and all of it comes after.
moves('TAIL', 3.7, [
    (0, dict(**STAND, belly=(2, 0, 0), chest=(3, 0, 0), neck=(6, 0, 0), head=(4, 0, 0), jaw=3)),
    (.8, dict(left=(4, 5, 7.6), right=(-9, 3.4, -3), body=(4, -16, 0), belly=(6, -16, -4), chest=(4, -14, 0), head=(4, 34, 0), jaw=5, chains=6)),
    (1.7, dict(left=(1, 6, 8), right=(-8.4, 4.4, -6), body=(6, -24, 0), at=(0, -5, 0), belly=(8, -22, -6), chest=(6, -19, 0), head=(4, 48, 0), jaw=9, breath=1, chains=-6)),
    (2.32, dict(left=(-.4, 6.6, 7.6), right=(-7.8, 5, -6.6), body=(8, -29, 0), at=(0, -9, 0), belly=(10, -25, -8), chest=(7, -22, 0), head=(4, 54, 0), jaw=14, breath=2, chains=4)),
    (2.5, dict(left=(11, 9, -2), right=(-5, 9.6, 10), body=(4, 22, 0), at=(0, 3, 0), belly=(2, 22, 8), chest=(0, 18, 0), head=(0, -30, 0), jaw=26, chains=-26)),
    (2.72, dict(left=(9, 8, -5), right=(-1, 8, 10), body=(5, 29, 0), belly=(6, 25, 8), chest=(4, 21, 0), head=(2, -40, 0), jaw=18, chains=18)),
    (3.2, dict(left=(9, 5, 0), right=(-6, 5, 6), body=(3, 12, 0), belly=(4, 11, 3), chest=(4, 9, 0), head=(4, -16, 0), jaw=8, chains=-6)),
    (3.7, dict(**STAND, belly=(2, 0, 0), chest=(3, 0, 0), neck=(6, 0, 0), head=(4, 0, 0), jaw=3)),
])

# One of his own has him by the arm. He leans on the step, lifts both fists over his head, and beats it. Then he has to lean there and breathe.
rest = lambda t, a: (t, dict(left=(3.6, 4.7 + .1 * a, 9.8), right=(-3.6, 4.7 + .1 * a, 9.8), body=(8, 0, 0), belly=(15 - a, 0, a), chest=(10 - 2 * a, 0, 0), neck=(6, 0, 0), head=(16 - 7 * a, 5 * a, 0), jaw=9 + 6 * a, breath=1.6 * a, chains=3 * a))
moves('FISTS', 6, [
    (0, dict(**TABLE, **LEANT)),
    (.35, dict(left=(5.4, 7, 7), right=(-5.4, 7, 7), body=(5, 0, 0), belly=(7, 0, 4), chest=(4, 0, 0), head=(2, 14, 0), jaw=12, breath=.5, chains=8)),
    (.85, dict(left=(4.2, 17, 5.6), right=(-4.2, 17, 5.6), body=(0, 0, 0), belly=(-3, 0, 2), chest=(-6, 0, 0), neck=(4, 0, 0), head=(12, 6, 0), jaw=14, breath=1.2, chains=-10, out=((1, 0, -.5), (1, 0, -.5)))),
    (1.4, dict(left=(2.8, 21.4, 2.6), right=(-2.8, 21.4, 2.6), body=(-4, 0, 0), at=(0, 4, 0), belly=(-10, 0, 0), chest=(-13, 0, 0), neck=(8, 0, 0), head=(22, 0, 0), jaw=20, breath=2, chains=7, out=((1, 0, -.6), (1, 0, -.6)))),
    (1.78, dict(left=(2.4, 21.8, .6), right=(-2.4, 21.8, .6), body=(-6, 0, 0), at=(0, 6, 0), belly=(-13, 0, 0), chest=(-17, 0, 0), neck=(10, 0, 0), head=(26, 0, 0), jaw=26, breath=2.6, chains=-5, out=((1, 0, -.6), (1, 0, -.6)))),
    (1.9, dict(left=(2, 17, 9), right=(-2, 17, 9), body=(4, 0, 0), at=(0, 1, -4), belly=(4, 0, 0), chest=(4, 0, 0), head=(6, 0, 0), jaw=30, breath=1, chains=20, out=((1, 0, -.3), (1, 0, -.3)))),
    (2.0, dict(left=(1.6, 4.6, 10.2), right=(-1.6, 4.6, 10.2), body=(12, 0, 0), at=(0, -4, -8), belly=(22, 0, 0), chest=(16, 0, 0), neck=(-4, 0, 0), head=(-4, 0, 0), jaw=34, breath=-1.4, chains=-24)),
    (2.12, dict(left=(1.7, 5.3, 10.2), right=(-1.7, 5.3, 10.2), body=(10, 0, 0), at=(0, -2, -7), belly=(19, 0, 0), chest=(13, 0, 0), neck=(0, 0, 0), head=(4, 0, 0), jaw=26, breath=-1, chains=14)),
    (2.5, dict(left=(2.6, 4.7, 10), right=(-2.6, 4.7, 10), body=(9, 0, 0), at=(0, -1, -3), belly=(17, 0, 0), chest=(12, 0, 0), neck=(6, 0, 0), head=(18, 0, 0), jaw=12, breath=-.6)),
    rest(3.1, 1), rest(3.7, -.4), rest(4.3, 1), rest(4.9, -.3), rest(5.4, .6), (6, dict(**TABLE, **LEANT)),
])

# Both fists low at one end of the step; and then right across it.
moves('RAKE', 4.5, [
    (0, dict(**TABLE, **LEANT)),
    (.6, dict(left=(9, 6, 7), right=(2, 6.4, 9), body=(6, -8, 0), belly=(10, -10, 4), chest=(8, -10, 0), head=(-4, 14, 0), jaw=6, chains=8)),
    (1.5, dict(left=(12, 4.6, 5.6), right=(6, 4.8, 8.6), body=(8, -16, 0), belly=(14, -18, 7), chest=(9, -15, 0), head=(-4, 34, 0), jaw=10, breath=1, chains=-7)),
    (2.36, dict(left=(12.8, 4.3, 3.4), right=(8, 4.5, 7.6), body=(9, -21, 0), belly=(16, -23, 9), chest=(10, -19, 0), head=(-6, 46, 0), jaw=16, breath=2, chains=5)),
    (2.5, dict(left=(4, 4.3, 11), right=(-3, 4.3, 11), body=(10, 2, 0), belly=(18, 2, 0), chest=(12, 2, 0), head=(-6, 0, 0), jaw=28, breath=0, chains=-26)),
    (2.66, dict(left=(-6, 4.5, 9), right=(-12, 4.5, 5), body=(9, 20, 0), belly=(15, 22, -8), chest=(9, 18, 0), head=(-2, -26, 0), jaw=24, breath=-1, chains=26)),
    (2.95, dict(left=(-7, 5.4, 7), right=(-12.6, 5.6, 1.6), body=(7, 25, 0), belly=(12, 26, -8), chest=(7, 21, 0), head=(2, -34, 0), jaw=16, breath=-1, chains=-14)),
    (3.6, dict(left=(1, 5.4, 9), right=(-7.4, 5, 8), body=(7, 9, 0), belly=(13, 10, -3), chest=(9, 8, 0), neck=(4, 0, 0), head=(10, -6, 0), jaw=12, breath=.6)),
    (4.5, dict(**TABLE, **LEANT)),
])

# A neck in his two hands and all his weight going back on it, and it gives a little, and slips.
haul = [(0, .15), (.3, .5), (.6, 1), (.85, 1.1), (1.05, .75), (1.25, .45), (1.45, .2), (1.6, .15)]
moves('HAUL', 1.6, [(t, dict(left=(1.2, 9.6 + .8 * k, 9.4 - 3.4 * k), right=(-1.4, 8.6 + .8 * k, 7.6 - 3.4 * k), body=(8 - 14 * k, 0, 0), at=(0, 0, 6 * k), belly=(8 - 16 * k, 0, 3 * k), chest=(10 - 14 * k, 0, 0), neck=(4, 0, 0), head=(14 - 26 * k, 0, 5 * k), jaw=6 + 22 * k, breath=2 * k, chains=12 * k - 6, out=((1, .3, -.2), (1, .3, -.2)))) for t, k in haul], loop=True)

# He forgot the chain. It stops him with his chin going up, and he comes down along the step he was leaving, and can't get his arms under him.
down = lambda t, a: (t, dict(left=(8.6 - .8 * a, 4.6 + .5 * a, 11 - a), right=(-8 + .6 * a, 4.6, 11.4), body=(32 - 2 * a, 0, 2 * a), at=(0, -12 + 2 * a, -20), belly=(34 - 5 * a, 3 * a, 0), chest=(16 - 6 * a, 0, 0), neck=(-14, 0, 0), head=(-20 - 6 * a, 9 * a, 4), jaw=14 + 12 * a, breath=1.6 * a, chains=6 * a))
moves('HELD', 5.4, [
    (0, dict(left=(8, 6, 4), right=(-8, 6, 4), belly=(-4, 0, 0), chest=(-4, 0, 0), head=(0, 0, 0), jaw=8)),
    (.1, dict(left=(10, 12, 7), right=(-10, 13, 7), body=(4, 0, 0), at=(0, 2, 0), belly=(4, 0, 0), chest=(-10, 0, 0), neck=(-16, 0, 0), head=(-34, 0, 0), jaw=36, breath=2, chains=26)),
    (.3, dict(left=(9.4, 5, 11), right=(-8.6, 4.8, 11.4), body=(34, 0, 0), at=(0, -14, -22), belly=(38, 0, 0), chest=(18, 0, 0), neck=(4, 0, 0), head=(12, 0, 0), jaw=20, breath=-2, chains=-26)),
    (.42, dict(left=(9.2, 5.8, 11), right=(-8.4, 5.4, 11.4), body=(31, 0, 0), at=(0, -9, -20), belly=(34, 0, 0), chest=(14, 0, 0), neck=(-4, 0, 0), head=(-2, 0, 0), jaw=26, breath=-1, chains=16)),
    down(.8, -.3), down(1.4, 1), down(1.8, -.4), down(2.5, 1.2), down(2.9, -.5), down(3.7, 1.4), down(4.1, -.4), down(4.8, .8), down(5.4, 0),
], ends=True)

# The third stake goes in. Everything he's fastened by draws tight at once, and he looks up, for the last time in a while.
moves('BOUND', 8, [
    (0, dict(left=(8, 5, 9), right=(-8, 5, 9), body=(16, 0, 0), at=(0, -4, -8), belly=(20, 0, 0), chest=(12, 0, 0), head=(4, 0, 0), jaw=10)),
    (.35, dict(left=(11, 8, 1), right=(-11, 8, 1), body=(0, 0, 0), belly=(-6, 0, 0), chest=(-10, 0, 0), neck=(-8, 0, 0), head=(-10, 0, 0), jaw=34, breath=2, chains=24)),
    (.8, dict(left=(11, 5, -2), right=(-11, 5, -2), belly=(-4, 0, 3), chest=(-8, 0, 2), neck=(-4, 0, 0), head=(-6, 22, 0), jaw=26, breath=1, chains=-10)),
    (1.3, dict(left=(10.6, 6.4, -1.4), right=(-10.6, 3.6, -1.8), belly=(-3, 6, -4), chest=(-8, 6, -3), neck=(-4, 0, 0), head=(-6, -24, 0), jaw=28, breath=1.8, chains=8)),
    (1.9, dict(left=(9.6, 2.4, -1.6), right=(-9.6, 4, -1), belly=(0, -3, 2), chest=(-6, 0, 0), neck=(-6, 0, 0), head=(-14, 6, 0), jaw=14, breath=.6, chains=-4)),
    (2.8, dict(left=(8.4, 1, -1), right=(-8.4, 1.2, -1), belly=(2, 0, 0), chest=(-8, 0, 0), neck=(-16, 0, 0), head=(-34, 0, 0), jaw=8, breath=1.4, chains=2)),
    (4.6, dict(left=(8, 2.6, 0), right=(-8, 2.6, 0), belly=(1, 0, 0), chest=(-10, 0, 0), neck=(-18, 0, 0), head=(-40, 0, 2), jaw=5, breath=0)),
    (6.4, dict(left=(6.8, 7, 2), right=(-6.8, 7, 2), belly=(0, 0, 0), chest=(-10, 0, 0), neck=(-18, 0, 0), head=(-42, 0, 0), jaw=3, breath=.8)),
    (8, dict(left=(6, 10, 2.6), right=(-6, 10, 2.6), belly=(0, 0, 0), chest=(-10, 0, 0), neck=(-18, 0, 0), head=(-42, 0, 0), jaw=3)),
], ends=True)

# An arm up, as a man looses a hound: that side's serpent is about to strike. The fight lays this over whatever else he's doing.
moves('LOOSE_LEFT', 1, [(t, dict(left=(9.6, 21 + a, 3.4 + a), right=STAND['right'], belly=(0, 0, -5), chest=(-3, 8, -5), neck=(4, 0, 0), head=(2, 18, 0), chains=5 * a)) for t, a in ((0, 0), (.25, .5), (.5, 0), (.75, -.5), (1, 0))], loop=True)
moves('LOOSE_RIGHT', 1, [(t, dict(left=STAND['left'], right=(-9.6, 21 + a, 3.4 + a), belly=(0, 0, 5), chest=(-3, -8, 5), neck=(4, 0, 0), head=(2, -18, 0), chains=5 * a)) for t, a in ((0, 0), (.25, .5), (.5, 0), (.75, -.5), (1, 0))], loop=True)

MADE = [s]
