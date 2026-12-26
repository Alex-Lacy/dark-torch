"""The Lord of the Vintage: a tenant who has taken the owner's house and keeps its feast. Broad, stained to the thigh, under a crown of vine wider than
his shoulders, with a cup a block across in his left hand and a pruning hook on a pole in his right.

His cup stays level whatever his arm does: he spills none he doesn't mean to. The hook cuts with the inside of its blade."""
from limbs import Limbs, smooth
from sculpt import *

SKIN = hexes('2e2a22 4a4334 685f49 877c5f a39877 beb492')
WINE = hexes('1e0610 38101e 561a30 762a46 984462')
CLOTH = hexes('3a1420 581e30 7a2c42 9c4458 bc6a74')
CREAM = hexes('5c5140 857758 ab9c76 cdc097 e6dcb8')
LEATHER = hexes('24170e 3c2716 5a3c22 7a5632 9a7448')
VINE = hexes('1a2010 2c3819 445524 61763a 86984e')
WOOD = hexes('2a2014 443420 624c30 836a46 a28a60')
BRONZE = hexes('3a2412 6a4420 96682e c4944a ecc880')
GOLD = hexes('4a2c0c 86581a c08a2e ecbc50 ffe890 fff8d0')
IRON = hexes('1c1e20 34383c 54595e 7c8388 aab2b6 dce4e6')
HAIR = hexes('1e1610 32261a 4a3a28 66523a')
GRAPE = [hexes('1c0a26 3c1a4c 642f78 9a62ac'), hexes('240818 4e1634 7c2c54 b46a90')]

FAWN = hexes('5a3c20 7e5830 a07844 c29c64')

fawn = fur(FAWN)
flesh = skin(SKIN, base=3.1, rough=.9)
tunic, trim = cloth(CLOTH, folds=1.3), cloth(CREAM, folds=.5)
bronze, gold = metal(BRONZE, stain=hexes('2c4a3c 466e58 6a9478')), metal(GOLD, shine=2)


def leg_skin(base):
    def at(p):
        # base: how far the foot of this box is off the ground.
        up = base + p.h - p.y if p.face not in ('top', 'bottom') else base
        return pick(WINE, 2 + p.light + .8 * p.noise(p.X, p.Y, p.Z, 3) - (.7 if up < 3 else 0)) if up < 16 + 6 * p.noise(p.X, 0, p.Z, 2.2) else flesh(p)
    return at


LEAF = ['...m...', '..mlm..', 'm.mlm.m', 'mmmlmmm', '.mmlmm.', 'mmdldmm', '.m.d.m.', '...d...']


def leaf(p):
    """A vine's leaf, with its veins: five points, and the light on one half of it."""
    if p.face not in ('front', 'back'): return None
    ch = LEAF[p.y][p.x]
    return None if ch == '.' else pick(VINE, {'m': 2 + (.8 if p.x < 3 else -.3), 'l': 4, 'd': 1.4}[ch] + .8 * p.noise(p.box['n'], 0, 0, 1) + p.light * .5)


def grapes(k):
    def at(p):
        ramp, u, v = GRAPE[k], p.x % 3, p.y % 3
        return pick(ramp, 3 if (u, v) == (0, 0) else 0 if u + v == 4 else 1 if u == 2 or v == 2 else 2)
    return at


s = Sculpt('LordOfTheVintage', 'netzach/lord_of_the_vintage', seed=82, note='A broad host under a crown of vine, with a cup and a pruning hook.')
s.part('body', None, (0, -4, 0), (-12, -6, -9, 24, 9, 17, tunic), (-13, -5, -10, 26, 3, 19, skin(LEATHER, base=2)), (-3, -6, -11, 6, 5, 2, bronze))
for name, at, w, d, r in (('front', (0, 2, -8.5), 20, 0, (-6, 0, 0)), ('back', (0, 2, 7.5), 22, 0, (6, 0, 0)), ('left', (11.5, 2, 0), 0, 15, (0, 0, -7)), ('right', (-11.5, 2, 0), 0, 15, (0, 0, 7))):
    s.part(f'skirt_{name}', 'body', at, (-w / 2, -1, -.5, w, 13, 1, cloth(CLOTH, folds=1.5, torn=3, stain=WINE)) if w else (-.5, -1, -d / 2, 1, 13, d, cloth(CLOTH, folds=1.5, torn=3, stain=WINE)), rot=r)
# A leather apron over it, black with juice.
s.part('apron', 'skirt_front', (0, -3, -1), (-7, 0, -.5, 14, 13, 1, cloth(LEATHER, base=2.4, folds=.6, torn=2, stain=WINE)))
s.part('belly', 'body', (0, -5, 0), (-12, -15, -10, 24, 14, 19, flesh), (-10, -13, -13, 20, 11, 4, flesh), (-13, -14, -7, 26, 12, 13, flesh), (-1, -7, -13.4, 2, 2, 1, flat(SKIN[0])),
       (-13, -15, -8, 5, 15, 17, tunic), (8, -15, -8, 5, 15, 17, tunic), (-12, -15, 6, 24, 15, 4, tunic))
s.part('chest', 'belly', (0, -14, 0), (-14, -13, -8, 28, 14, 16, flesh), (-15, -14, -7, 8, 15, 16, tunic), (7, -14, -7, 8, 15, 16, tunic), (-14, -14, 4, 28, 15, 5, tunic), (-8, -3, -9.5, 7, 4, 2, flesh), (1, -3, -9.5, 7, 4, 2, flesh), (-8, -15, -6, 16, 3, 12, trim))
# A fawn's skin tied over one shoulder.
s.part('fawn', 'chest', (9, -14, 0), (-4, -1, -9, 7, 3, 19, fawn), (-15, 1, -9.6, 14, 6, 1, fur(FAWN, ragged=3)), rot=(0, 0, -14))
s.part('head', 'chest', (0, -14, -1), (-6, -11, -7, 12, 12, 12, flesh), (-7, -10, -3, 14, 8, 8, fur(HAIR)), (-2, -7, -9, 4, 4, 3, flesh), (-7, -5.5, -8, 5, 4, 3, flesh), (2, -5.5, -8, 5, 4, 3, flesh), (-7, -9.4, -8, 14, 2, 3, fur(HAIR, base=2.6)))
s.paint('head', 0, 'front', 0, 0, ['............', '............', '............', '.kkkk..kkkk.', '.kwyk..kywk.', '.kkkk..kkkk.'], {'k': (24, 14, 16), 'w': (216, 206, 168), 'y': (150, 30, 54)}, shines='wy')
s.part('jaw', 'head', (0, -2, -1), (-6, 0, -7, 12, 3, 8, fur(HAIR)), (-5, -.6, -6, 10, 1, 6, flat((60, 14, 30))), (-6.5, 2, -8, 13, 6, 6, fur(HAIR, ragged=3)), (-4, 7, -7, 8, 4, 4, fur(HAIR, ragged=3)), (-4, -1, -6.6, 8, 1, 1, flat((206, 194, 156))))
# The crown: two hoops of old vine, one twisted through the other, their leaves, and fruit that has never been picked.
wood_ = wood(LEATHER, base=2.4)
s.part('crown', 'head', (0, -10, 0), *((x, y, z, w, 2, d, wood_) for y, (x, z, w, d) in ((-2, (-11, -10, 22, 3)), (-3, (-11, 7, 22, 3)), (-3, (-11, -8, 3, 16)), (-2, (8, -8, 3, 16)), (0, (-9, -11, 18, 2)), (0, (-9, 9, 18, 2)), (0, (-12, -7, 2, 14)), (0, (10, -7, 2, 14)))), (-7, -2.5, -7, 14, 3, 14, fur(HAIR)), rot=(5, 0, 0))
n = 0
for y, tilt, many, wide in ((1, 62, 13, 11), (-1, 30, 11, 10), (-2, 4, 9, 8.5)):
    for i in range(many):
        a = 2 * math.pi * (i + (n % 2) * .5) / many + .2
        # Over his brow they're turned up out of his eyes.
        s.part(f'leaf_{n}', 'crown', (wide * math.sin(a), y, -wide * .92 * math.cos(a)), (-3.5, -7, 0, 7, 8, 1, leaf), rot=(tilt - (40 if math.cos(a) > .6 else 0) + 9 * math.sin(i * 5.3), -math.degrees(a), 12 * math.sin(i * 3.1)))
        n += 1
for i, (x, z, k, n) in enumerate(((-11, -3, 0, 10), (11, -2, 1, 9), (-10, 7, 1, 8), (10, 7, 0, 9), (4, 11, 0, 8), (-5, 11, 1, 9))):
    s.part(f'bunch_{i}', 'crown', (x, 0, z), (-3, 0, -3, 6, 5, 6, grapes(k)), (-2, 5, -2, 4, n - 7, 4, grapes(k)), (-.5, -2, -.5, 1, 2, 1, wood_))
for side, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{side}', 'chest', (16 * k, -10, 0), (-4, -4, -4, 8, 9, 8, tunic), (-4.5, 3, -4.5, 9, 3, 9, trim), (-3, 4, -3, 6, 12, 6, flesh))
    s.part(f'fore_{side}', f'arm_{side}', (0, 15, 0), (-3, -2, -3, 6, 13, 6, flesh), (-3.5, 7, -3.5, 7, 3, 7, bronze))
    s.part(f'hand_{side}', f'fore_{side}', (0, 13, 0), (-3, -2, -3, 6, 5, 6, flesh))
    s.part(f'thigh_{side}', 'body', (6.5 * k, 3, 0), (-5, -3, -5, 10, 15, 10, leg_skin(12)))
    s.part(f'shin_{side}', f'thigh_{side}', (0, 12, 0), (-4, -2, -4, 8, 13, 8, leg_skin(1)))
    s.part(f'foot_{side}', f'shin_{side}', (0, 11, 0), (-4, -1, -7, 8, 3, 11, leg_skin(0)))
    s.part(f'sandal_{side}', f'foot_{side}', (0, 2, 0), (-4.5, 0, -8, 9, 1, 13, skin(LEATHER, base=2.4)), (-4.5, -3.4, -4, 9, 1, 2, skin(LEATHER, base=3)), (-4.5, -3.6, 1, 9, 1, 2, skin(LEATHER, base=3)))
# The cup, held by its stem. How much is in it, the fight shows by where the wine stands.
s.part('cup', 'hand_left', (0, 1, -1), (-1.5, -5, -1.5, 3, 9, 3, gold), (-4, 4, -4, 8, 1, 8, gold), (-6, -7, -6, 12, 2, 12, gold), (-8, -16, -8, 16, 9, 2, gold), (-8, -16, 6, 16, 9, 2, gold), (-8, -16, -6, 2, 9, 12, gold), (6, -16, -6, 2, 9, 12, gold),
       (-11, -18, -1, 2, 10, 2, gold), (9, -18, -1, 2, 10, 2, gold), (-10, -18, -1, 3, 2, 2, gold), (7, -18, -1, 3, 2, 2, gold), (-10, -9, -1, 3, 2, 2, gold), (7, -9, -1, 3, 2, 2, gold))
# A band round it for each measure, and those that are full are lit.
for i in range(4):
    y, juice = -9 - i * 2, lit(lambda p: pick(hexes('7a1840 b03060 e07094'), 1 + p.noise(p.X, p.Y, p.Z, 3)))
    s.part(f'band_{i}', 'cup', (0, y, 0), (-7, 0, -8.4, 14, 1, 1, juice), (-7, 0, 7.4, 14, 1, 1, juice), (-8.4, 0, -7, 1, 1, 14, juice), (7.4, 0, -7, 1, 1, 14, juice))
s.part('wine', 'cup', (0, -14, 0), (-6, 0, -6, 12, 7, 12, lambda p: pick(WINE, 3 + 1.2 * math.sin(p.x * .7 + p.y * .5) - (1.4 if p.face != 'top' else 0))))
# The hook: a pole, and a blade that bends forward and down with its edge inside.
blade = lambda p: IRON[5] if p.face == 'bottom' or p.y == p.h - 1 and p.face != 'top' else pick(IRON, 2.2 + p.light + .6 * p.noise(p.X, p.Y, p.Z, 2))
s.part('hook', 'hand_right', (0, 1, 0), (-1, -34, -1, 2, 54, 2, wood(WOOD)), (-1.5, -36, -1.5, 3, 5, 3, iron(IRON)), (-1.5, 18, -1.5, 3, 3, 3, iron(IRON)), (-1, -44, -1.5, 2, 9, 3, blade), (-1, -46, -5, 2, 3, 5, blade), (-1, -47, -11, 2, 3, 7, blade), (-1, -46, -15, 2, 4, 5, blade), (-1, -43, -17, 2, 5, 3, blade), (-1, -39, -17, 2, 3, 2, blade), (-1, -42, 1, 2, 3, 4, blade))

FEET = dict(leg_left=(7, 2, 1), leg_right=(-7, 2, -1))
R = Limbs(s, {
    'cup_hand': ('arm_left', 'fore_left', 'hand_left', 15, 13, (.7, -1, -.4), True), 'hook_hand': ('arm_right', 'fore_right', 'hand_right', 15, 13, (-.7, -1, -.4), True),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 12, 11, (.25, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 12, 11, (-.25, 0, 1), True),
}, dict(cup_hand=(15, 34, 13), hook_hand=(-20, 31, 6), **FEET))


def P(swing=0, **k):
    """A pose, with everything that hangs on him swinging by that much."""
    p = R.pose(**k)
    for i in range(6):
        p[f'bunch_{i}'] = (swing * (1 if i % 2 else .7), 0, swing * .5)
    p['skirt_back'], p['skirt_left'], p['skirt_right'] = (max(0, swing * .5), 0, 0), (swing * .3, 0, -abs(swing) * .3), (swing * .3, 0, abs(swing) * .3)
    # What hangs in front goes up with whichever knee goes up.
    knee = min(p['thigh_left'][0], p['thigh_right'][0])
    p['skirt_front'] = (min(0, knee + 14) * .8, 0, 0)
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


H = lambda x, y, z, *turned, **k: {'to': (x, y, z), 'turn': (*turned, 0, 0, 0)[:3], **k}
S = dict(body=(0, 0, 0), belly=(0, 0, 0), chest=(2, 0, 0), head=(0, 0, 0), jaw=(4, 0, 0))

# He's enjoying himself. He rocks, he swirls what's in his cup, he beats time with the butt of his hook, and he laughs at something.
go('IDLE', 5, [(t, dict(body={'r': (0, 0, 2 * w), 'p': (1.6 * w, -.8 - .5 * abs(w), 0)}, belly=(-3 + 2 * b, 0, -2 * w), chest=(3 - 2 * b, 0, -2 * w), head=(-2 + 3 * b, 12 * w, 5 * w), jaw=(6 + 16 * j, 0, 0), cup_hand=H(15 + math.cos(a * 2), 34 + .8 * b, 13 + math.sin(a * 2), 5 * math.sin(a * 2), 0, 6 * math.cos(a * 2)), hook_hand=H(-20, 31 + h, 6, 3, 0, 3), swing=5 * math.sin(a)))
               for t, a, w, b, j, h in ((i * .625, i * math.pi / 4, math.sin(i * math.pi / 4), math.cos(i * math.pi / 2), (0, 0, 0, .5, 1, .3, .8, 0, 0)[i], (0, 4, 0, 4, 0, 4, 0, 4, 0)[i]) for i in range(9))], loop=True)

# Broad men who've had a cup go from side to side as much as forward.
walk = []
for i in range(9):
    a = i * math.pi / 4
    c, d = math.cos(a), math.sin(a)
    walk.append((i * .15, dict(body={'r': (4, -7 * c, 5 * d), 'p': (-2.6 * d, -1.6 + 1.2 * abs(d), 0)}, belly=(0, 5 * c, -4 * d), chest=(4, 7 * c, -3 * d), head=(-4, -5 * c, 5 * d), jaw=(5, 0, 0), leg_left=H(7, 2 + 5 * max(0, d), 11 * c, 24 * max(0, -c) if d < .1 else 0, 0, 0), leg_right=H(-7, 2 + 5 * max(0, -d), -11 * c, 24 * max(0, c) if d > -.1 else 0, 0, 0),
                                   cup_hand=H(15, 33 + d, 13 - 2 * c, 4 * c, 0, 5 * d), hook_hand=H(-19, 32 + 3 * max(0, d), 6 + 6 * c, -8 * c, 0, 4), swing=9 * d)))
go('WALK', 1.2, walk, loop=True)

# The toast: his cup goes up, he shouts one word, and he drinks. All three begin so, and then the cup says which it is.
UP = [(0, {}), (.3, dict(body={'r': (0, 0, 0), 'p': (0, -2.4, 0)}, belly=(8, 0, 0), chest=(5, 0, 0), head=(8, 0, 0), cup_hand=(13, 27, 14), hook_hand=H(-20, 31, 6, 4), swing=-6)),
      (.62, dict(body={'r': (-2, 0, 0), 'p': (0, .4, 0)}, belly=(-7, 0, -3), chest=(-8, 0, -4), head=(-16, 0, -4), jaw=(34, 0, 0), cup_hand=(11, 68, 6), hook_hand=H(-22, 34, 4, -4, 0, 5), swing=10)),
      (.88, dict(body={'r': (-2, 0, 0), 'p': (0, .4, 0)}, belly=(-8, 0, -3), chest=(-9, 0, -4), head=(-18, 0, -6), jaw=(30, 0, 0), cup_hand=(11, 69.4, 5), hook_hand=H(-22, 35, 4, -5, 0, 6), swing=-4)),
      # And down in one, his head right back.
      (1.12, dict(body={'r': (-3, 0, 0), 'p': (0, 0, 0)}, belly=(-8, 0, 0), chest=(-8, 0, 0), head=(-26, 0, 0), jaw=(20, 0, 0), cup_hand=H(5, 56, 17, -48, 0, 0), hook_hand=H(-21, 33, 5, -3, 0, 4), swing=-3)),
      (1.42, dict(body={'r': (-4, 0, 0), 'p': (0, 0, 0)}, belly=(-10, 0, 0), chest=(-10, 0, 0), head=(-34, 0, 0), jaw=(16, 0, 0), cup_hand=H(4.4, 60, 16, -78, 0, 0), hook_hand=H(-21, 32, 5, -3, 0, 4), swing=4))]
END = lambda t: (t, dict(**S))

go('TOAST_GUEST', 3.4, UP + [
    (1.7, dict(body={'r': (0, -10, 0), 'p': (0, -1, 0)}, belly=(0, -8, 0), chest=(4, -8, 0), head=(4, 24, 0), jaw=(8, 0, 0), cup_hand=(17, 42, 8), swing=6)),
    # Straight at you, and it stays on you, drawing back a little at a time.
    (1.95, dict(body={'r': (2, 4, 0), 'p': (0, -2, -1)}, belly=(4, 6, 0), chest=(4, 6, 0), head=(-2, -14, 0), jaw=(14, 0, 0), cup_hand=(8, 49, 28), hook_hand=H(-23, 34, -2, -8, 0, 8), leg_left=(7, 2, 5), leg_right=(-7, 2, -5))),
    (2.36, dict(body={'r': (-2, -14, 0), 'p': (0, -3.4, 3)}, belly=(-2, -10, 0), chest=(0, -10, 0), head=(4, 30, 0), jaw=(20, 0, 0), cup_hand=H(17, 45, 9, 14, 0, 0), hook_hand=H(-20, 35, 6, -8, 0, 8), leg_left=(7, 2, 5), leg_right=(-7, 2, -5), swing=-8)),
    (2.5, dict(body={'r': (8, 16, 0), 'p': (0, -3, -5)}, belly=(8, 12, 0), chest=(8, 12, 0), head=(-10, -34, 0), jaw=(38, 0, 0), cup_hand=H(2, 50, 28, 96, 0, 0), hook_hand=H(-24, 36, -8, -18, 0, 12), leg_left=(7, 2, 5), leg_right=(-7, 2, -7), swing=20)),
    (2.72, dict(body={'r': (7, 14, 0), 'p': (0, -3, -4)}, belly=(7, 10, 0), chest=(7, 10, 0), head=(-8, -28, 0), jaw=(28, 0, 0), cup_hand=H(4, 44, 27, 78, 0, 0), hook_hand=H(-24, 34, -6, -14, 0, 10), leg_left=(7, 2, 5), leg_right=(-7, 2, -7), swing=-8)), END(3.4)])

# Round goes his cup, and he goes about after it from foot to foot.
ring = [(1.7 + i * .2, dict(body={'r': (0, 24 * n, -6 * m), 'p': (-3.4 * m, -1.8 + 1.6 * abs(m), 1.4 * math.sin(a))}, belly=(-4 - 3 * math.sin(a), 10 * n, 4 * math.cos(a) + 3 * m), chest=(-5 - 3 * math.sin(a), 8 * n, 4 * math.cos(a) + 3 * m), leg_left=H(7, 2 + 11 * max(0, m), 1 + 8 * max(0, m) - 5 * n), leg_right=H(-7, 2 + 11 * max(0, -m), -1 + 8 * max(0, -m) + 5 * n), head=(-10, 10 * math.cos(a) - 26 * n, 0), jaw=(16 + 10 * abs(math.sin(a)), 0, 0), cup_hand=H(8 + 9 * math.cos(a), 66, 4 + 9 * math.sin(a), 14 * math.sin(a), 0, 14 * math.cos(a)),
                             hook_hand=H(-20, 31 + (4 if i % 2 else 0), 6), swing=9 * math.sin(a) + 9 * m)) for i, a, m, n in ((i, i * math.pi / 2.5, math.sin(i * math.pi / 2), math.cos(i * math.pi / 2)) for i in range(11))]
go('TOAST_DANCE', 4.3, UP + ring + [END(4.3)])

go('TOAST_DEAD', 3.5, UP + [
    (1.75, dict(body={'r': (0, 6, 0), 'p': (0, -1.4, 0)}, belly=(4, 6, 0), chest=(6, 6, 0), head=(12, 0, 0), jaw=(8, 0, 0), cup_hand=(15, 40, 18))),
    (2.0, dict(body={'r': (5, 10, 4), 'p': (0, -4, -1)}, belly=(10, 8, 0), chest=(10, 8, 0), head=(16, 6, 0), jaw=(10, 0, 0), cup_hand=H(17, 27, 21, 0, 0, 24), swing=6)),
    (2.45, dict(body={'r': (8, 12, 6), 'p': (0, -6, -2)}, belly=(14, 10, 0), chest=(12, 10, 0), head=(18, 8, 0), jaw=(16, 0, 0), cup_hand=H(19, 22, 22, 10, 0, 84), hook_hand=H(-21, 30, 2, -4, 0, 8), swing=-3)),
    (2.75, dict(body={'r': (8, -6, 6), 'p': (0, -6, -2)}, belly=(14, -8, 0), chest=(12, -8, 0), head=(14, -4, 0), jaw=(22, 0, 0), cup_hand=H(6, 21, 26, 10, 0, 112), hook_hand=H(-22, 31, 0, -6, 0, 8), swing=8)), END(3.5)])

# Low: right across his body, the pole lying flat, and round he goes after it. It's the inside of the hook that finds you.
go('HOOK_LOW', 1.7, [
    (0, {}), (.25, dict(body={'r': (2, 18, 0), 'p': (0, -2, 0)}, belly=(4, 14, 0), chest=(4, 14, 0), head=(0, -34, 0), hook_hand=H(-4, 34, 18, 60, 60, 0), cup_hand=(20, 38, 2), leg_left=(8, 2, -3), leg_right=(-7, 2, 4), swing=-6)),
    (.6, dict(body={'r': (4, 30, 0), 'p': (0, -4, 1)}, belly=(6, 24, 0), chest=(6, 22, 0), head=(0, -60, 0), jaw=(10, 0, 0), hook_hand=H(9, 31, 17, 78, 100, 0), cup_hand=(21, 42, -6), leg_left=(8, 2, -5), leg_right=(-7, 2, 6), swing=4)),
    (.82, dict(body={'r': (5, 34, 0), 'p': (0, -5, 1.6)}, belly=(7, 27, 0), chest=(7, 25, 0), head=(0, -68, 0), jaw=(14, 0, 0), hook_hand=H(11, 30, 15, 84, 114, 0), cup_hand=(20, 43, -9), leg_left=(8, 2, -5), leg_right=(-7, 2, 6), swing=-4)),
    (.9, dict(body={'r': (6, 0, 0), 'p': (0, -5, -2)}, belly=(8, -4, 0), chest=(7, -4, 0), head=(-4, 4, 0), jaw=(28, 0, 0), hook_hand=H(-10, 26, 25, 90, 10, 0), cup_hand=(20, 42, 6), leg_left=(8, 2, -4), leg_right=(-7, 2, 6), swing=22)),
    (1.02, dict(body={'r': (4, -30, 0), 'p': (0, -4, -1)}, belly=(4, -24, 0), chest=(4, -22, 0), head=(-2, 56, 0), jaw=(24, 0, 0), hook_hand=H(-26, 29, 0, 88, -88, 0), cup_hand=(17, 40, 17), leg_left=(8, 2, 2), leg_right=(-8, 2, 2), swing=-16)),
    (1.2, dict(body={'r': (2, -32, 0), 'p': (0, -3, 0)}, belly=(2, -24, 0), chest=(2, -22, 0), head=(0, 54, 0), jaw=(14, 0, 0), hook_hand=H(-25, 32, -4, 74, -100, 0), cup_hand=(17, 38, 17), leg_left=(8, 2, 3), leg_right=(-8, 2, 1), swing=8)), END(1.7)])

# High: over his crown, and down on whatever you're holding up, or whatever is up there; and then he pulls.
go('HOOK_HIGH', 2, [
    (0, {}), (.3, dict(body={'r': (0, -8, 0), 'p': (0, -2, 1)}, belly=(-2, -8, 0), chest=(-3, -8, 0), head=(-4, 14, 0), hook_hand=H(-19, 52, 2, -30, 0, 0), cup_hand=(17, 32, 13), leg_right=(-7, 2, -5), swing=-6)),
    (.7, dict(body={'r': (-6, -14, 0), 'p': (0, -2, 3)}, belly=(-8, -10, 0), chest=(-10, -10, 0), head=(4, 28, 0), jaw=(12, 0, 0), hook_hand=H(-12, 67, -5, -72, 0, 0), cup_hand=(18, 30, 14), leg_left=(7, 2, 4), leg_right=(-7, 2, -7), swing=6)),
    (1.0, dict(body={'r': (-9, -16, 0), 'p': (0, -1, 4)}, belly=(-10, -11, 0), chest=(-12, -11, 0), head=(8, 32, 0), jaw=(18, 0, 0), hook_hand=H(-10, 68, -8, -92, 0, 0), cup_hand=(18, 29, 14), leg_left=(7, 2, 4), leg_right=(-7, 2, -7), swing=-4)),
    (1.1, dict(body={'r': (6, 4, 0), 'p': (0, -3, -4)}, belly=(8, 4, 0), chest=(8, 4, 0), head=(-10, -8, 0), jaw=(30, 0, 0), hook_hand=H(-8, 60, 20, 34, 0, 0), cup_hand=(20, 34, 4), leg_left=(7, 2, 6), leg_right=(-7, 2, -7), swing=20)),
    (1.18, dict(body={'r': (12, 10, 0), 'p': (0, -5, -5)}, belly=(14, 8, 0), chest=(14, 8, 0), head=(-16, -18, 0), jaw=(26, 0, 0), hook_hand=H(-6, 40, 26, 72, 0, 0), cup_hand=(21, 34, -2), leg_left=(7, 2, 6), leg_right=(-7, 2, -7), swing=-12)),
    (1.42, dict(body={'r': (0, -12, 0), 'p': (0, -5, 3)}, belly=(2, -12, 0), chest=(2, -12, 0), head=(0, 24, 0), jaw=(14, 0, 0), hook_hand=H(-17, 36, 6, 64, 0, 0), cup_hand=(18, 33, 13), leg_left=(7, 2, 6), leg_right=(-7, 2, -7), swing=8)), END(2)])

# His cup's low. He turns it over to show them, and beats on the floor for more.
go('CALL', 1.6, [(t, dict(body={'r': (3, -8, 0), 'p': (0, -2, 0)}, belly=(5, -6, 2 * b), chest=(4, -6, 0), head=(-6, 22 + 5 * b, 0), jaw=(8 + 26 * j, 0, 0), cup_hand=H(17, 23 + b, 18, 18, 0, 26 + 8 * b), hook_hand=H(-20, 31 + h, 6, 3), swing=5 * b)) for t, b, j, h in ((0, 0, 0, 0), (.25, 1, .6, 7), (.4, .4, 1, 0), (.65, -1, .5, 7), (.8, -.4, .2, 0), (1.2, .5, 0, 1), (1.6, 0, 0, 0))], loop=True)

# Half of him gone. He drains it to the bottom, throws his head down, kicks off one sandal and then the other, and spreads his toes in it.
go('CHANGE', 4, [
    (0, {}), (.4, dict(belly=(-6, 0, 0), chest=(-6, 0, 0), head=(-20, 0, 0), jaw=(16, 0, 0), cup_hand=H(5, 56, 17, -50), swing=4)),
    (1.4, dict(belly=(-13, 0, 0), chest=(-13, 0, 0), head=(-40, 0, 0), jaw=(14, 0, 0), cup_hand=H(4, 62, 14, -108), hook_hand=H(-22, 36, 2, -6, 0, 6), swing=-4)),
    (1.75, dict(body={'r': (6, 0, 0), 'p': (0, -3, 0)}, belly=(12, 0, 0), chest=(12, 0, 0), head=(14, 0, 0), jaw=(36, 0, 0), cup_hand=H(19, 34, 13, 10, 0, 20), swing=16)),
    (2.1, dict(body={'r': (4, 0, -8), 'p': (-4, -3, 0)}, belly=(8, 0, 6), chest=(6, 0, 4), head=(14, -10, 0), jaw=(14, 0, 0), leg_left=H(8, 11, 9, -20, 0, 0), cup_hand=(18, 37, 11), swing=-6)),
    (2.3, dict(body={'r': (2, 0, -7), 'p': (-4, -2.6, 0)}, belly=(5, 0, 5), chest=(4, 0, 4), head=(10, -10, 0), jaw=(16, 0, 0), leg_left=H(8, 9, 17, 30, 0, 0), cup_hand=(18, 37, 11), swing=8)),
    (2.55, dict(body={'r': (3, 0, 0), 'p': (0, -3, 0)}, belly=(5, 0, 0), chest=(5, 0, 0), head=(12, 0, 0), jaw=(10, 0, 0), cup_hand=(16, 35, 12))),
    (2.85, dict(body={'r': (4, 0, 8), 'p': (4, -3, 0)}, belly=(8, 0, -6), chest=(6, 0, -4), head=(14, 10, 0), jaw=(14, 0, 0), leg_right=H(-8, 11, 9, -20, 0, 0), swing=-6)),
    (3.05, dict(body={'r': (2, 0, 7), 'p': (4, -2.6, 0)}, belly=(5, 0, -5), chest=(4, 0, -4), head=(10, 10, 0), jaw=(20, 0, 0), leg_right=H(-8, 9, 17, 30, 0, 0), swing=8)),
    (3.4, dict(body={'r': (4, 0, 0), 'p': (0, -5, 0)}, belly=(10, 0, 0), chest=(8, 0, 0), head=(16, 0, 0), jaw=(28, 0, 0), leg_left=(9, 2, 2), leg_right=(-9, 2, 0), cup_hand=(19, 32, 12), swing=-10)), END(4)])


def tread(t, side, back_to=True):
    """Knee to his chest over a second and more, and then through the floor with it."""
    k = 1 if side == 'left' else -1
    other = 'right' if side == 'left' else 'left'
    # He turns away from the knee as it comes up, and it brings him round when it goes down.
    lean = lambda up, foot, tip, drop=0, **m: dict(body={'r': (-4 * up, 21 * k * up, -7 * k * up), 'p': (-5 * k * up, -1.6 + drop, 0)}, belly=(-3 * up, 9 * k * up, 5 * k * up), chest=(4 * up, 8 * k * up, 4 * k * up), **{f'leg_{side}': H(7.5 * k, *foot, tip, 0, 0), f'leg_{other}': (-7 * k, 2, 0)}, **m)
    return [(t - .5, lean(.7, (16, 11), 6, head=(10, -22 * k, 0), jaw=(10, 0, 0), cup_hand=(19, 40, 9), hook_hand=H(-23, 36, 3, 0, 0, 10), swing=8)), (t - .12, lean(1.15, (24, 14), -10, head=(14, -36 * k, 0), jaw=(18, 0, 0), cup_hand=(21, 45, 6), hook_hand=H(-25, 40, 2, 0, 0, 14), swing=-5)),
            (t, lean(-.6, (2, 5), 0, -6, head=(6, 20 * k, 0), jaw=(34, 0, 0), cup_hand=(19, 30, 12), hook_hand=H(-22, 28, 6, 0, 0, 5), swing=-20)), (t + .12, lean(-.45, (2, 5), 0, -4, head=(2, 14 * k, 0), jaw=(22, 0, 0), cup_hand=(18, 34, 12), hook_hand=H(-21, 31, 6, 0, 0, 5), swing=12))]


go('TREAD', 1.8, [(0, {}), (.3, dict(body={'r': (2, 0, 0), 'p': (-2, -3, 0)}, belly=(5, 0, 0), chest=(4, 0, 0), head=(8, 0, 0), swing=-4))] + tread(1.2, 'left') + [END(1.8)])
go('TREAD_ROW', 3.4, [(0, {}), (.3, dict(body={'r': (2, 0, 0), 'p': (-2, -3, 0)}, belly=(5, 0, 0), chest=(4, 0, 0), head=(8, 0, 0), swing=-4))] + tread(1.2, 'left') + tread(2, 'right') + tread(2.8, 'left') + [END(3.4)])

# Down on one knee to a pool with his cup on its side, and up with it running over.
go('DIP', 2.2, [
    (0, {}), (.4, dict(body={'r': (14, 8, 0), 'p': (0, -8, 2)}, belly=(16, 8, 0), chest=(14, 6, 0), head=(2, 0, 0), cup_hand=H(15, 20, 22, 30), hook_hand=H(-21, 32, 8, 6), leg_left=(8, 2, 9), leg_right=H(-7, 3, -9, 26, 0, 0), swing=-6)),
    (.9, dict(body={'r': (22, 12, 0), 'p': (0, -13, 2)}, belly=(20, 10, 0), chest=(18, 8, 0), head=(-4, 6, 0), jaw=(10, 0, 0), cup_hand=H(14, 7, 25, 86), hook_hand=H(-20, 34, 12, 8), leg_left=(8, 2, 11), leg_right=H(-7, 4, -10, 44, 0, 0), swing=4)),
    (1.35, dict(body={'r': (22, 2, 0), 'p': (0, -13, 2)}, belly=(20, -2, 0), chest=(18, -4, 0), head=(-2, -6, 0), jaw=(14, 0, 0), cup_hand=H(5, 6.4, 27, 60), hook_hand=H(-20, 34, 12, 8), leg_left=(8, 2, 11), leg_right=H(-7, 4, -10, 44, 0, 0), swing=-3)),
    (1.5, dict(body={'r': (18, 0, 0), 'p': (0, -11, 1)}, belly=(16, 0, 0), chest=(14, 0, 0), head=(-6, 0, 0), jaw=(18, 0, 0), cup_hand=H(8, 16, 26, 4), hook_hand=H(-20, 33, 11, 6), leg_left=(8, 2, 10), leg_right=H(-7, 3, -9, 34, 0, 0), swing=8)), END(2.2)])

# The beam's rope: he drinks, hooks it, and goes down on it with everything he weighs; and lets go.
go('BEAM', 3.3, [
    (0, {}), (.35, dict(belly=(-6, 0, 0), chest=(-6, 0, 0), head=(-24, 0, 0), jaw=(16, 0, 0), cup_hand=H(5, 57, 16, -56))), (.65, dict(belly=(-8, 0, 0), chest=(-8, 0, 0), head=(-32, 0, 0), jaw=(16, 0, 0), cup_hand=H(5, 60, 15, -86), hook_hand=H(-20, 40, 6, -4))),
    (1.0, dict(body={'r': (-4, -6, 6), 'p': (0, 1, 0)}, belly=(-6, 0, 4), chest=(-8, 0, 6), head=(-24, 10, 0), jaw=(8, 0, 0), cup_hand=(19, 32, 12), hook_hand=H(-16, 66, 7, 0), swing=6)),
    (1.5, dict(body={'r': (2, 0, 2), 'p': (0, -5, 1)}, belly=(4, 0, 2), chest=(0, 0, 3), head=(-18, 6, 0), jaw=(18, 0, 0), cup_hand=(19, 30, 12), hook_hand=H(-16, 53, 9, 4), leg_left=(9, 2, 3), leg_right=(-9, 2, 0), swing=-5)),
    (1.75, dict(body={'r': (1, 0, 3), 'p': (0, -3.4, 1)}, belly=(2, 0, 2), chest=(-2, 0, 3), head=(-20, 6, 0), jaw=(10, 0, 0), cup_hand=(19, 31, 12), hook_hand=H(-16, 57, 9, 2), leg_left=(9, 2, 3), leg_right=(-9, 2, 0), swing=3)),
    (2.38, dict(body={'r': (10, 4, 0), 'p': (0, -11, 3)}, belly=(14, 4, 0), chest=(8, 2, 0), head=(-26, 4, 0), jaw=(26, 0, 0), cup_hand=(20, 26, 10), hook_hand=H(-15, 33, 12, 8), leg_left=(10, 2, 4), leg_right=(-10, 2, -1), swing=-6)),
    (2.5, dict(body={'r': (-4, -6, 0), 'p': (0, -1, 0)}, belly=(-6, -6, 0), chest=(-6, -6, 0), head=(-10, 12, 0), jaw=(34, 0, 0), cup_hand=(18, 36, 11), hook_hand=H(-25, 50, 6, -24, 0, 16), leg_left=(9, 2, 3), leg_right=(-9, 2, 0), swing=18)), END(3.3)])

# His own beam on him. Down on his hands, the cup flung empty, and it's a while before he knows where he is.
floor = lambda t, a: (t, dict(body={'r': (46 + 3 * a, 0, 4 * a), 'p': (0, -14, 4)}, belly=(20 - 4 * a, 0, 0), chest=(12 - 4 * a, 0, 3 * a), head=(10 - 16 * a, 14 * a, 8 * a), jaw=(16 + 8 * a, 0, 0), cup_hand=H(17, 3, 24, 88, 30, 0), hook_hand=H(-17, 3, 25, 88, -14, 0), leg_left=H(8, 4, -13, 70, 0, 0), leg_right=H(-8, 4, -14, 70, 0, 0), swing=6 * a))
go('DOWNED', 6, [
    (0, {}), (.14, dict(body={'r': (20, 0, 8), 'p': (0, -12, 0)}, belly=(26, 0, 8), chest=(24, 0, 4), head=(34, 0, 10), jaw=(36, 0, 0), cup_hand=H(24, 26, 16, 40, 0, 60), hook_hand=H(-24, 24, 14, 40, 0, 30), leg_left=(10, 2, 4), leg_right=(-10, 2, -4), swing=26)),
    floor(.34, -1.6), floor(.5, .6), floor(1.1, 0), floor(1.8, 1), floor(2.5, -.6), floor(3.2, 1),
    (3.9, dict(body={'r': (30, 0, 0), 'p': (0, -13, 3)}, belly=(20, 0, 0), chest=(12, 0, 0), head=(-14, 0, 0), jaw=(16, 0, 0), cup_hand=H(19, 10, 22, 40, 0, 0), hook_hand=H(-19, 24, 16, 20), leg_left=(8, 2, 8), leg_right=H(-8, 4, -13, 60, 0, 0), swing=-6)),
    (4.6, dict(body={'r': (16, 0, -5), 'p': (0, -8, 0)}, belly=(14, 0, 4), chest=(8, 0, 4), head=(-4, 14, 8), jaw=(20, 0, 0), cup_hand=(17, 26, 16), hook_hand=H(-20, 34, 10, 4), leg_left=(9, 2, 6), leg_right=(-9, 2, -5), swing=8)),
    (5.3, dict(body={'r': (6, 0, 5), 'p': (0, -3, 0)}, belly=(4, 0, -4), chest=(4, 0, -4), head=(4, -18, -10), jaw=(12, 0, 0), leg_left=(9, 2, 3), leg_right=(-9, 2, -2), swing=-6)), END(6)])

# He's hit. What's in the cup slops, and he turns himself between you and it.
go('GUARD', .6, [(0, {}), (.1, dict(body={'r': (-4, -24, 4), 'p': (0, -2, 2)}, belly=(-4, -14, 0), chest=(6, -14, 0), head=(6, 40, 0), jaw=(26, 0, 0), cup_hand=H(19, 37, -3, -14, 0, 22), hook_hand=H(-12, 34, 16, 0, 0, -6), swing=-14)), (.28, dict(body={'r': (0, -18, 0), 'p': (0, -2, 1)}, belly=(2, -10, 0), chest=(6, -10, 0), head=(4, 30, 0), jaw=(12, 0, 0), cup_hand=H(19, 36, 0, 8, 0, -12), hook_hand=H(-13, 33, 15, 0, 0, -4), swing=8)), END(.6)])

# The host's law. The hook stops where it is, and he bows to your cup, and holds his own out to it, and waits.
go('NOD', 1.6, [(0, {}), (.3, dict(body={'r': (3, 0, 0), 'p': (0, -2, 0)}, belly=(9, 0, 0), chest=(9, 0, 0), head=(20, 0, 0), jaw=(6, 0, 0), cup_hand=(12, 40, 22), hook_hand=H(-21, 32, 3, -6, 0, 10), swing=8)), (.7, dict(body={'r': (4, 0, 0), 'p': (0, -2.6, 0)}, belly=(11, 0, 2), chest=(10, 0, 0), head=(23, 0, 3), jaw=(8, 0, 0), cup_hand=(12, 41, 23), hook_hand=H(-21, 32, 3, -6, 0, 11), swing=-4)),
                (1.1, dict(body={'r': (3, 0, 0), 'p': (0, -2, 0)}, belly=(8, 0, -2), chest=(7, 0, 0), head=(12, 0, -3), jaw=(16, 0, 0), cup_hand=(12, 43, 22), hook_hand=H(-21, 32, 4, -4, 0, 8), swing=3)), END(1.6)])

# You're gone, and he thinks that's very good.
go('LAUGH', 2.4, [(0, {})] + [(t, dict(body={'r': (-4 + 3 * a, 0, 0), 'p': (0, -1 - a, 0)}, belly=(-8 + 8 * a, 0, 0), chest=(-8 + 8 * a, 0, 0), head=(-22 + 10 * a, 5 * b, 4 * b), jaw=(38 - 14 * a, 0, 0), cup_hand=H(17, 38 - 2 * a, 11, 0, 0, 12 * b), hook_hand=H(-20, 31, 6, 3), swing=10 * a - 5)) for t, a, b in ((.3, 0, 0), (.45, 1, 1), (.6, 0, 1), (.75, 1, 0), (.9, 0, -1), (1.05, 1, -1), (1.2, 0, 0), (1.35, 1, 1), (1.55, 0, 1), (1.75, .8, 0), (2, .2, -.5))] + [END(2.4)])

# The dregs. He goes over forward along his own table, a yard up, and lies there with his arms out over the edge of it.
flat_ = lambda a=0: dict(body={'r': (84, 0, 0), 'p': (0, -9, 2)}, belly=(2 + 2 * a, 0, 0), chest=(2 - a, 0, 0), head=(-10 + 2 * a, 40, 0), jaw=(16, 0, 0), cup_hand=H(22, 8, 40, 90, 60, 0), hook_hand=H(-24, 9, 36, 90, -40, 0), leg_left=H(8, 5, -20, 74, 0, 0), leg_right=H(-9, 5, -21, 74, 0, 0))
go('FALL', 2.2, [
    (0, {}), (.3, dict(body={'r': (-8, 0, 6), 'p': (0, -2, 3)}, belly=(-8, 0, 0), chest=(-8, 0, 0), head=(-20, 0, 10), jaw=(30, 0, 0), cup_hand=H(22, 40, 8, 0, 0, 30), hook_hand=H(-24, 36, 2, 0, 0, 14), leg_right=(-8, 2, -8), swing=-8)),
    (.8, dict(body={'r': (8, 0, -8), 'p': (0, -6, 0)}, belly=(14, 0, -6), chest=(12, 0, -4), head=(20, 0, -10), jaw=(18, 0, 0), cup_hand=H(18, 26, 18, 30, 0, 40), hook_hand=H(-22, 30, 10, 14), leg_left=(9, 2, 9), swing=8)),
    (1.2, dict(body={'r': (44, 0, -4), 'p': (0, -8, -1)}, belly=(16, 0, 0), chest=(10, 0, 0), head=(-10, 10, 0), jaw=(26, 0, 0), cup_hand=H(21, 17, 34, 70, 30, 0), hook_hand=H(-22, 18, 32, 70, -20, 0), leg_left=(9, 2, 2), leg_right=H(-9, 4, -13, 40, 0, 0), swing=14)),
    (1.42, {**flat_(), 'swing': -14}), (1.6, {**flat_(), 'body': {'r': (80, 0, 0), 'p': (0, -8, 2)}, 'swing': 7}), (1.8, {**flat_(), 'swing': 0}), (2.2, flat_())], ends=True)
go('LIE', 3, [(0, flat_()), (1.5, flat_(1)), (3, flat_())], loop=True)
go('RISE', 2.4, [
    (0, flat_()), (.7, dict(body={'r': (58, 0, 0), 'p': (0, -11, 3)}, belly=(-10, 0, 0), chest=(-14, 0, 0), head=(-20, 0, 0), jaw=(24, 0, 0), cup_hand=H(17, 8, 27, 60, 20, 0), hook_hand=H(-18, 9, 27, 60, -10, 0), leg_left=H(8, 4, -14, 60, 0, 0), leg_right=H(-9, 4, -15, 60, 0, 0), swing=-6)),
    (1.3, dict(body={'r': (26, 0, 6), 'p': (0, -12, 2)}, belly=(12, 0, 0), chest=(8, 0, 0), head=(8, 0, 0), jaw=(14, 0, 0), cup_hand=(17, 20, 18), hook_hand=H(-20, 32, 12, 8), leg_left=(8, 2, 8), leg_right=H(-8, 4, -12, 50, 0, 0), swing=6)),
    (1.8, dict(body={'r': (-4, 0, -4), 'p': (0, -2, 0)}, belly=(-6, 0, 0), chest=(-8, 0, 0), head=(-16, 0, 0), jaw=(38, 0, 0), cup_hand=(20, 52, 8), hook_hand=H(-23, 38, 4, 0, 0, 8), swing=12)), END(2.4)])
# Burned, for good: his crown first, and then the rest of him goes down like a skin with nothing in it.
go('DEATH', 3, [(0, {**flat_(), 'crown': (0, 0, 0)}), (.5, {**flat_(1), 'head': (-34, 40, 0), 'jaw': (38, 0, 0), 'swing': 12, 'crown': (0, 0, 0)}), (1.0, {**flat_(-1), 'head': (0, 30, 0), 'swing': -8, 'crown': {'r': (-20, 0, 0), 'p': (0, 1, 0)}}),
                (1.7, {**flat_(), 'body': {'r': (88, 0, 0), 'p': (0, -13, 2), 's': (1.04, 1, .75)}, 'head': (4, 44, 0), 'crown': {'r': (-62, 0, 0), 'p': (0, 4, -4)}}), (3, {**flat_(), 'body': {'r': (90, 0, 0), 'p': (0, -18, 2), 's': (1.08, 1.02, .4)}, 'head': (8, 48, 0), 'crown': {'r': (-84, 0, 0), 'p': (0, 6, -8)}})], ends=True)

s.settle(leave=('hook', 'cup', 'wine'), but=('DEATH',))
MADE = [s]
