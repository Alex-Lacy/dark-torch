"""The Ziz: a storm-grey eagle thirty-two blocks from tip to tip, drawn at three times the size of this.

Its six long feathers are parts that can burn away or shine. The mantle is thirty-six more, which only show when it's down: they stand on end when
it broods, and reach the edge of the summit all round when it covers it. Lengths and heights are given in blocks where they have to meet the fight."""
import math

from limbs import smooth
from sculpt import *

STORM = hexes('1a1e24 2c333b 434d57 5f6c78 8391 9ba9b3 c2ccd1'.replace('8391', '7d8b97'))
DARK = hexes('0e1014 181c22 262c35 373f4a 4d5863')
PALE = hexes('59636b 7f8a92 a3adb3 c4ccd0 e2e7e8 f6f8f6')
BEAK = hexes('5a3a0e 8e6018 c08a26 e2b448 f6dc8c')
HORN = hexes('0c0c10 1c1d24 34363f 565963')
BOLT = [(70, 130, 190), (120, 190, 235), (190, 232, 255), (246, 253, 255)]
B = 16 / 3


def vane(ramp, along='z', root=-1, tip=DARK, dark=.72, lightning=False, base=2.6):
    """One long feather: a pale quill, barbs that slant off it, a darker end, and here and there a nick in its edge.
    root: which end it grows from, -1 for the low end of its axis."""
    def at(p):
        w, h, d = p.box['size']
        X, _, Z = p.box['at']
        u = ((p.Z - Z) / max(1, d - 1)) if along == 'z' else ((p.X - X) / max(1, w - 1))
        n, wide = (d, w) if along == 'z' else (w, d)
        across = (p.X - X) if along == 'z' else (p.Z - Z)
        u = min(1, max(0, u if root < 0 else 1 - u))
        v = abs(across - (wide - 1) / 2)
        far = v / (wide / 2)
        step = round(u * (n - 1))
        # A rounded end, and nicks.
        if n - 1 - step < (far ** 3) * wide * .55: return None
        nick = (step + int(across * 7.3)) % 23
        if far > .72 and u > .25 and nick < 2 and p.face in ('top', 'bottom'): return None
        if v < .8:
            c = pick(BOLT, 2.4 + .8 * p.r.random()) if lightning else pick(PALE, 3.4 - 1.6 * u + (0 if p.face == 'top' else -1))
            return (c, True) if lightning else c
        barb = (step + int(v * 1.2)) % 3
        t = base + (.9 if barb == 0 else -.5 if barb == 2 else 0) + .8 * p.noise(p.X, 0, p.Z, 5) - (1.1 if p.face == 'bottom' else 0) - far * .6
        if lightning: return pick(BOLT, 1.7 - 1.6 * far + (.9 if barb == 0 else 0)), True
        return pick(tip, t + .2) if u > dark + .05 * math.sin(v * 2) else pick(ramp, t)
    return at


coat = feathers(STORM, w=4, h=4, tips=STORM[4:])
breast = feathers(PALE, base=2.4, w=4, h=4, tips=PALE[2:])
back_ = feathers(DARK, base=2.6, w=4, h=4, tips=DARK[2:])
shank = scales(BEAK, 2, 2, base=2, gloss=1.2)

s = Sculpt('Ziz', 'chesed/ziz', seed=71, note='An eagle with a storm in six of its feathers.')
s.part('body', None, (0, 24 - 2.4 * B, 0), (-8, -7, -11, 16, 14, 22, coat), (-7, -4, -15, 14, 13, 14, breast), (-6, -9, -9, 12, 4, 22, back_), (-6, -5, 11, 12, 9, 8, coat), (-9, -5, -8, 18, 9, 14, coat), (-4, -4, 19, 8, 5, 5, back_))
# A neck that can lie close or reach a long way.
up = 'body'
for i, (at, w, h) in enumerate((((0, -3, -11), 13, 13), ((0, -1, -3), 12, 12), ((0, -1, -2.5), 11.4, 11), ((0, -1, -2), 11, 10))):
    s.part(f'neck_{i}', up, at, (-w / 2, -h / 2, -8, w, h, 11, breast if i > 1 else feathers(STORM, base=3.2, w=4, h=3, tips=STORM[4:])), (-w / 2 - .6, -h / 2 - .8, -5, w + 1, 4, 9, back_ if i < 2 else coat))
    up = f'neck_{i}'


def face(p):
    """White, with a dark line from its beak through the eye."""
    if p.face in ('left', 'right'):
        f = p.x if p.face == 'left' else p.w - 1 - p.x  # 0 is the front
        if p.y in (4, 5) and 2 <= f <= 4:
            return ((16, 12, 10) if f == 3 else (255, 214, 92)), f != 3
        if p.y == 3 and 0 <= f <= 6 or p.y in (4, 5) and (f < 2 or 5 <= f <= 7) or p.y == 6 and 1 <= f <= 5: return DARK[1]
    return pick(PALE, 3.6 + .9 * p.noise(p.X, p.Y, p.Z, 2) + p.light * .7 + (.6 if (p.x + p.y * 2) % 5 == 0 else 0))


s.part('head', up, (0, -2, -7), (-5.5, -6, -9, 11, 10, 12, face), (-3, -7.4, -8, 6, 2, 11, coat), (-3, -3, -13, 6, 5, 5, horn(BEAK, along='z', ring=4, base=2.6)), (-2, -3.6, -16, 4, 5, 4, horn(BEAK, along='z', ring=4, base=2.9)), (-1.5, .5, -17, 3, 4, 3, horn(HORN[1:] + BEAK[:1], base=2)))
for side, k in (('left', 1), ('right', -1)):
    # A brow like a worried mother's: up in the middle.
    s.part(f'brow_{side}', 'head', (5.2 * k, -4, -5), (-1.5 if k > 0 else -.5, -1, -5, 2, 2, 9, back_), rot=(-16, 0, 0))
s.part('jaw', 'head', (0, 2, -7), (-2.5, 0, -6, 5, 2, 7, horn(BEAK, along='z', ring=4, base=1.8)), (-1, -.4, -5, 2, 1, 5, flat((150, 60, 62))))
for i, x in enumerate((-4, -2, 0, 2, 4)):
    s.part(f'crest_{i}', 'head', (x, -6, 0), (-1.5, -.5, 0, 3, 1, 11 - abs(x) // 2, vane(STORM if i % 2 else DARK)), rot=(24 + 5 * (i % 2), x * 3, 0))

N = {}
for side, k in (('left', 1), ('right', -1)):
    X = lambda a, w: a if k > 0 else -a - w
    row = lambda n, far, deep, y, ramp, at=0, key='': [(X(i * far / n - .4, far / n + .8), y + (.4 if i % 2 else -.1), at, far / n + .8, 1, deep - (i % 2) * 1.5, vane(ramp, base=2.8 if i % 2 else 2.3), {}) for i in range(n)]
    s.part(f'wing_{side}', 'body', (7 * k, -5, -4), (X(-2, 28), -2, -4, 28, 4, 7, coat), (X(0, 26), -2.6, 1, 26, 2, 9, feathers(STORM, base=2.9, w=5, h=4, tips=STORM[4:])), *row(5, 25, 25, -.6, STORM, 2))
    s.part(f'fore_{side}', f'wing_{side}', (25 * k, 0, 0), (X(-1, 25), -1.6, -4, 25, 3, 6, coat), (X(0, 24), -2.2, 0, 24, 2, 8, feathers(STORM, base=3.1, w=5, h=4, tips=STORM[4:])), *row(5, 24, 23, -.4, STORM, 1))
    s.part(f'tip_{side}', f'fore_{side}', (24 * k, 0, 0), (X(-1, 13), -1.2, -4, 13, 2, 6, coat), (X(0, 11), -1.8, 0, 11, 2, 7, back_), *row(2, 11, 20, -.2, DARK, 1))
    # The thumb of it.
    s.part(f'thumb_{side}', f'tip_{side}', (0, -.5, -3), (X(0, 9), -.5, -3, 9, 1, 3, vane(DARK, 'x', -k)), rot=(0, 14 * k, 0))
    for q in range(3):
        n = (0 if k > 0 else 3) + q
        at, rot = ((11 - q * .7) * k, .2 * q, -2.5 + 4 * q), (0, -k * (4 + 15 * q), 0)
        long = 28 - 3 * q
        s.part(f'pinion_{n}', f'tip_{side}', at, (X(-1, long), -.5, -2.5, long, 1, 5, vane(DARK, 'x', -k, base=2.4)), rot=rot)
        s.part(f'bright_{n}', f'tip_{side}', at, (X(-1, long), -.5, -2.5, long, 1, 5, vane(DARK, 'x', -k, lightning=True)), rot=rot)
    s.part(f'thigh_{side}', 'body', (5 * k, 5, 0), (-3.5, -3, -4, 7, 9, 8, breast), (-2.5, 6, -3, 5, 3, 6, breast), rot=(0, 0, 0))
    s.part(f'shank_{side}', f'thigh_{side}', (0, 7, 0), (-1.5, 0, -1.5, 3, 7, 3, shank))
    s.part(f'foot_{side}', f'shank_{side}', (0, 6, 0), (-2, -.5, -2, 4, 2, 4, shank))
    for q, a in enumerate((-32, 0, 32, 180)):
        s.part(f'toe_{side}_{q}', f'foot_{side}', (0, .5, 0), (-1, -.5, -5, 2, 2, 5, shank), (-.5, -.2, -8, 1, 3, 3, horn(HORN, along='z')), rot=(0, a, 0))
for i in range(7):
    j = i - 3
    s.part(f'tail_{i}', 'body', (1.6 * j, -1.5 + .25 * abs(j), 17), (-3, -.5, 0, 6, 1, 30 - abs(j) * 1.6, vane(PALE if i % 2 else STORM, tip=DARK, dark=.7, base=2.6)), rot=(4, 8 * j, 0))

# ---- What it covers the summit with ----
TOP, OUT, FALL = 5.2, 12.4, 8.6
LONG = round(math.hypot(FALL, OUT) * B)
SLOPE = math.degrees(math.atan2(FALL, OUT))
own = lambda k: k // 6 if k % 6 == 3 else None
wide = lambda k: 13 if k % 2 else 12
kinds = [vane(STORM, root=1, dark=.8, base=2.9), vane(DARK, root=1, base=2.6), vane(STORM, root=1, dark=.74, base=2.2)]
# Every other one moves as one, and the game hands their movement on: how far up it's turned, how high it is and how long.
for k in (0, 1): s.part(f'row_{k}', None, (0, 0, 0))
for k in range(36):
    front = k in (0, 1, 35)
    rot = (SLOPE + (3 if front else 0) + (1.6 if k % 2 else 0), -10 * k, 0)
    box = lambda mat, key: (-wide(k) / 2, -.5, -LONG, wide(k), 1, LONG, mat, {'share': key})
    kind = k % 3 if k % 2 == 0 else 0
    s.part(f'cover_{k}', None, (0, 24 - TOP * B, 0), box(kinds[kind], f'{kind}{k % 2}'), rot=rot)
    if own(k) is not None: s.part(f'shine_{own(k)}', None, (0, 24 - TOP * B, 0), box(vane(DARK, root=1, lightning=True), 'bright'), rot=rot)

# ---- Movements ----


def P(y=0, z=0, x=0, nod=0, yaw=0, lean=0, flap=0, sweep=0, wings=None, neck=(0, 0, 0), reach=0, head=(0, 0, 0), jaw=0, tail=0, fan=1, legs='tucked', toes=0, crest=0, cover=None):
    """How it holds itself, with y and z in blocks. flap: how high its wings are, or (left, right). wings: each joint's own turns instead, for the left."""
    p = {'body': {'r': (nod, yaw, lean), 'p': (x * B, y * B, -z * B)}}
    flaps = flap if isinstance(flap, tuple) else (flap, flap)
    for side, k, f in (('left', 1, flaps[0]), ('right', -1, flaps[1])):
        w = wings or ((0, -4 - 60 * sweep, 0), (0, 12 + 30 * sweep, 0), (0, -14 - 12 * sweep, 0))
        lift = (f, .5 * f - 5, .4 * f)
        for part, (rx, ry, rz), up in zip(('wing', 'fore', 'tip'), w, lift): p[f'{part}_{side}'] = (rx, ry * k, -(rz + (0 if wings else up)) * k)
        a, b, c = {'tucked': (72, 40, 30), 'grip': (4, 4, 0), 'spear': (-52, -10, 10), 'stand': (0, 0, 0), 'crouch': (-34, 62, -28)}[legs]
        p[f'thigh_{side}'], p[f'shank_{side}'], p[f'foot_{side}'] = (a, 0, 0), (b, 0, 0), (c, 0, 0)
        for q in range(4): p[f'toe_{side}_{q}'] = (toes, 0, 0)
    p['neck_0'] = {'r': neck, 'p': (0, 0, -reach * .6)}
    for i in (1, 2, 3): p[f'neck_{i}'] = {'r': tuple(v * .5 for v in neck), 'p': (0, 0, -reach)}
    p['head'], p['jaw'] = head, (jaw, 0, 0)
    for i in range(7): p[f'tail_{i}'] = (-tail, 8 * (i - 3) * (fan - 1), 0)
    for i in range(5): p[f'crest_{i}'] = (crest, 0, 0)
    if cover:
        for k in (0, 1): p[f'row_{k}'] = cover(k)
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


def beats(n, of, count=8):
    return [(n * i / count, of(2 * math.pi * i / count)) for i in range(count + 1)]


go('FLY', 2, beats(2, lambda a: dict(flap=8 + 25 * math.cos(a), y=-.25 * math.cos(a - .6), nod=2 * math.sin(a), neck=(-2 * math.sin(a), 0, 0), head=(4, 0, 0), tail=5 * math.sin(a - 1), sweep=.14 * max(0, -math.sin(a)))), loop=True)
go('CIRCLE', 4, beats(4, lambda a: dict(flap=9 + 6 * math.cos(a), lean=12 + 3 * math.sin(a), y=.2 * math.sin(a), head=(10, 0, -10), neck=(2, 0, 0), tail=3 * math.sin(a), fan=1.3)), loop=True)
go('HAUL', .8, beats(.8, lambda a: dict(flap=14 + 44 * math.cos(a), y=-.4 * math.cos(a - .5), nod=-8 + 4 * math.sin(a), neck=(6, 0, 0), head=(16, 0, 0), legs='grip', toes=34, tail=8 * math.sin(a - 1), fan=1.4, sweep=.3 * max(0, -math.sin(a)))), loop=True)

brood = lambda much=1, breath=0: lambda k: {'r': ((-14 if k % 2 else 0) - (SLOPE - 44 - 5 * breath) * much, 0, 0), 'p': (0, (.7 if k % 2 else .2) * B * much, 0), 's': (1, 1, (.34 if k % 2 else .53) + .01 * breath)}
gone = lambda k: {'r': (-20, 0, 0), 'p': (0, 0, 0), 's': (.6, 1, .12)}
tent = lambda k: {'r': (0, 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}
# Its wings come round in front of whoever's in the nest.
ROUND = ((0, 8, -38), (0, 46, 0), (0, 26, 4))
SITS = dict(y=1.1, nod=-4, wings=ROUND, legs='crouch', tail=16, fan=1.5, neck=(-4, 0, 0), head=(26, 0, 0), crest=-14)
go('TEND', 6, beats(6, lambda a: {**SITS, 'y': 1.1 + .1 * math.sin(2 * a), 'neck': (4 + 6 * math.sin(a), 12 * math.sin(a), 0), 'head': (24 + 6 * math.sin(a), 6 * math.sin(a), 18 * math.sin(a)), 'jaw': 9 * max(0, math.sin(3 * a)) ** 3, 'cover': brood(1, math.sin(2 * a))}), loop=True)
go('LIFT', 3, [(0, {**SITS, 'cover': brood()}), (.3, {**SITS, 'y': .7, 'head': (4, 0, 0), 'cover': brood(.8)}), (.6, dict(y=1.6, flap=52, legs='crouch', nod=-14, head=(0, 0, 0), cover=gone)), (.85, dict(y=1.4, flap=-34, nod=-10, legs='stand', fan=1.5, cover=gone)),
              *((1.1 + .25 * i, dict(y=.6 if i % 2 else 1, flap=-34 if i % 2 else 50, nod=-10 + i, sweep=0 if i % 2 else .1, fan=1.4, legs='stand' if i < 3 else 'tucked', cover=gone)) for i in range(7)), (3, dict(flap=33, neck=(0, 0, 0), head=(4, 0, 0), cover=gone))], ends=True)
# It hangs, shuts, and comes down as a spear; and then has to climb out of it.
go('STOOP', 3.4, [(0, dict(flap=20)), (.3, dict(flap=40, nod=-20, y=.5, neck=(-6, 0, 0), head=(30, 0, 0), fan=1.6)), (.7, dict(flap=30, sweep=.5, nod=20, head=(6, 0, 0), y=.6, fan=.6)), (1, dict(flap=8, sweep=1, nod=52, head=(-10, 0, 0), fan=.2, tail=-4)), (1.45, dict(flap=4, sweep=1.12, nod=66, head=(-12, 0, 0), fan=.1, tail=-4)),
               (1.6, dict(flap=2, sweep=1.15, nod=74, head=(-14, 0, 0), fan=.1, tail=-4, legs='tucked')), (1.72, dict(flap=30, sweep=.6, nod=20, y=.2, legs='spear', toes=-20, fan=1, jaw=24, head=(10, 0, 0))), (1.8, dict(flap=58, sweep=.1, nod=-22, legs='spear', toes=30, fan=1.7, tail=24, jaw=30, head=(24, 0, 0))),
               (2.1, dict(flap=-30, nod=-14, legs='grip', toes=30, fan=1.6, tail=12, head=(14, 0, 0))), (2.4, dict(flap=48, nod=-8, legs='grip', toes=10, fan=1.4)), (2.7, dict(flap=-26, nod=-4, legs='tucked')), (3.05, dict(flap=36)), (3.4, dict(flap=33, head=(4, 0, 0)))], ends=True)
go('CATCH', .6, [(0, dict(flap=10, sweep=.6, nod=30)), (.15, dict(flap=6, sweep=1.1, nod=66, head=(-12, 0, 0), fan=.1)), (.35, dict(flap=24, sweep=.8, nod=30, legs='spear', toes=-24, head=(6, 0, 0))), (.47, dict(flap=56, sweep=.1, nod=-18, legs='grip', toes=34, fan=1.7, tail=20)), (.6, dict(flap=40, nod=-10, legs='grip', toes=34, fan=1.5, head=(16, 0, 0)))], ends=True)
# One slow beat, up and up, and then all of the air at once.
go('BEAT', 2.6, [(0, dict(flap=20)), (.35, dict(flap=-10, nod=4, y=-.2)), (.9, dict(flap=52, nod=-16, y=.5, neck=(-6, 0, 0), head=(26, 0, 0), fan=1.5)), (1.32, dict(flap=68, nod=-24, y=.9, neck=(-8, 0, 0), head=(34, 0, 0), fan=1.7, legs='stand', jaw=10)), (1.5, dict(flap=-46, nod=8, y=-.6, neck=(4, 0, 0), head=(6, 0, 0), fan=1.6, legs='stand', jaw=34, tail=18)),
              (1.7, dict(flap=-52, nod=10, y=-.4, fan=1.5, tail=14, jaw=26)), (2.2, dict(flap=24, y=.2, sweep=.2)), (2.6, dict(flap=33, head=(4, 0, 0)))], ends=True)
# One wing tipped to the sky, and the lightning goes along it.
go('TIP', 2.6, [(0, dict(flap=20)), (.45, dict(flap=(34, -8), lean=-32, y=.3, head=(4, 0, 30), neck=(-6, 0, 0), fan=1.4)), (.8, dict(flap=(26, -14), lean=-38, y=.3, head=(4, 0, 36), neck=(-8, 0, 0), fan=1.5, crest=22, jaw=20)), (1.5, dict(flap=(30, -10), lean=-35, y=.2, head=(4, 0, 32), neck=(-8, 0, 0), fan=1.5, crest=26, jaw=28)), (2.1, dict(flap=(-6, 6), lean=0, fan=1.2)), (2.6, dict(flap=33, head=(4, 0, 0)))], ends=True)
go('FLINCH', 1, beats(1, lambda a: dict(flap=(28 + 26 * math.cos(2 * a), 24 + 30 * math.cos(2 * a + 1)), lean=16 * math.sin(a), nod=-18 + 6 * math.cos(a), neck=(-10, 12 * math.sin(a), 0), head=(-4, 0, 14 * math.sin(2 * a)), jaw=30, crest=26, legs='grip', toes=-20, fan=1.6)), loop=True)
go('SETTLE', 2.4, [(0, dict(flap=20, cover=gone)), (.35, dict(flap=46, nod=-18, legs='spear', toes=-16, fan=1.6, tail=14, cover=gone)), (.6, dict(flap=-24, nod=-20, legs='spear', toes=-16, fan=1.7, tail=14, cover=gone)), (.9, dict(flap=52, nod=-22, legs='spear', fan=1.7, tail=18, cover=gone)), (1.15, dict(flap=-20, nod=-18, legs='stand', y=.6, fan=1.7, cover=gone)), (1.45, dict(flap=46, nod=-10, y=1.2, legs='stand', fan=1.6, cover=gone)),
                (1.8, {**SITS, 'y': 1.9, 'crest': 26, 'head': (10, 0, 0), 'cover': brood(1.5)}), (2.1, {**SITS, 'y': .95, 'cover': brood(.9)}), (2.4, {**SITS, 'cover': brood()})], ends=True)

# Along the slope of its own feathers, out to the edge.
SPREAD = ((0, -6, -33), (0, 10, 2), (0, -6, 2))
OVER = dict(y=1.6, nod=8, wings=SPREAD, legs='stand', tail=26, fan=2.1, neck=(8, 0, 0), reach=3, head=(-12, 0, 0))
go('COVER', 6, beats(6, lambda a: {**OVER, 'y': 1.6 + .06 * math.sin(2 * a), 'neck': (8 + 2 * math.sin(a), 10 * math.sin(a), 0), 'head': (-12, 8 * math.sin(a), 12 * math.sin(a)), 'wings': ((0, -6, -33 + math.sin(2 * a)), *SPREAD[1:]), 'cover': tent}), loop=True)
UP = ((0, -10, 62), (0, 14, 16), (0, -10, 10))
go('CHANGE', 5, [(0, dict(flap=20, cover=gone)), (.5, dict(flap=-20, nod=-8, legs='stand', cover=gone)), (.9, dict(flap=46, nod=-16, legs='stand', fan=1.5, cover=gone)), (1.3, dict(flap=-20, y=.9, nod=-14, legs='stand', fan=1.5, cover=gone)),
                (1.6, {**OVER, 'nod': -20, 'wings': UP, 'neck': (-8, 0, 0), 'head': (-10, 0, 0), 'jaw': 10, 'cover': gone}), (1.85, {**OVER, 'nod': -26, 'y': 1.9, 'wings': UP, 'neck': (-12, 0, 0), 'head': (-24, 0, 0), 'jaw': 38, 'crest': 30, 'cover': gone}),
                *((2.1 + .15 * i, {**OVER, 'nod': -26, 'y': 1.9, 'wings': UP, 'neck': (-12, 4 * (-1) ** i, 0), 'head': (-24, 0, 5 * (-1) ** i), 'jaw': 40, 'crest': 30, 'cover': gone}) for i in range(5)),
                (3.1, {**OVER, 'nod': -10, 'wings': ((0, -8, 40), (0, 14, 14), (0, -10, 10)), 'neck': (0, 0, 0), 'cover': lambda k: {'r': (-58, 0, 0), 'p': (0, 0, 0), 's': (.8, 1, .55)}}),
                (3.8, {**OVER, 'wings': ((0, -6, -20), (0, 10, 0), (0, -6, 0)), 'cover': lambda k: {'r': (-6, 0, 0), 'p': (0, 0, 0), 's': (1, 1, .99)}}), (3.95, {**OVER, 'cover': lambda k: {'r': (2, 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}}), (4.2, {**OVER, 'cover': tent}), (5, {**OVER, 'cover': tent})], ends=True)
go('SHAKE', 2.6, [(0, {**OVER, 'cover': tent}), *((.3 + .1 * i, {**OVER, 'crest': 26, 'neck': (-4, 0, 0), 'head': (-6, 0, 6 * (-1) ** i), 'jaw': 14 + 1.2 * i, 'wings': ((0, -6, -33 + 2.5 * (-1) ** i), *SPREAD[1:]), 'cover': lambda k, i=i: {'r': (-1.5 + 2.4 * (-1) ** (i + k), 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}}) for i in range(14)), (2, {**OVER, 'cover': tent}), (2.6, {**OVER, 'cover': tent})], ends=True)
# The neck goes back in an S, and out along the ledge, and lies there with its chin on the stone.
LAID = {**OVER, 'y': 1, 'nod': 24, 'neck': (14, 0, 0), 'reach': 8.6, 'head': (-46, 0, 14), 'cover': tent}
go('ROLL', 3.8, [(0, {**OVER, 'cover': tent}), (.45, {**OVER, 'nod': 4, 'reach': 1.5, 'neck': (6, 26, 0), 'head': (-6, -50, 0), 'cover': tent}), (1, {**OVER, 'nod': -2, 'reach': 1.5, 'neck': (10, 32, 0), 'head': (-14, -66, 0), 'crest': 20, 'cover': tent}), (1.2, {**LAID, 'jaw': 26, 'crest': 10}), (1.3, {**LAID, 'jaw': 4, 'reach': 9.2}), (1.6, {**LAID, 'reach': 8.2}), (2.2, {**LAID, 'head': (-46, 0, 4)}), (2.9, LAID), (3.3, {**OVER, 'reach': 4, 'neck': (0, -8, 0), 'cover': tent}), (3.8, {**OVER, 'cover': tent})], ends=True)
go('GATHER', 2.6, [(0, {**OVER, 'cover': tent}), (.5, {**OVER, 'nod': 2, 'head': (6, 0, 0), 'neck': (2, 0, 0), 'cover': tent}), (1.25, {**OVER, 'nod': -4, 'head': (4, 0, 0), 'neck': (-2, 0, 0), 'jaw': 12, 'cover': tent}), (1.4, {**OVER, 'nod': 14, 'y': 1.3, 'head': (20, 0, 0), 'jaw': 24, 'cover': tent}), (1.8, {**OVER, 'nod': 10, 'cover': tent}), (2.6, {**OVER, 'cover': tent})], ends=True)
go('PLUCK', 2.6, [(0, dict(flap=20)), (.6, dict(flap=30, nod=-10, neck=(14, 22, 0), reach=4, head=(20, 20, 34), legs='grip')), (1.4, dict(flap=-14, nod=-8, neck=(16, 24, 0), reach=5, head=(24, 22, -22), legs='grip')), (1.9, dict(flap=36, nod=-6, neck=(20, 24, 0), reach=7, head=(30, 20, 10), jaw=26, legs='grip')), (2, dict(flap=30, nod=-6, neck=(20, 24, 0), reach=7, head=(30, 20, 10), legs='grip')), (2.2, dict(flap=-16, nod=-14, neck=(-6, 0, 0), head=(0, 0, 0), legs='grip')), (2.6, dict(flap=33))], ends=True)
go('PECK', 2.6, [(0, {**OVER, 'cover': tent}), (.6, {**OVER, 'neck': (-2, 14, 0), 'reach': 4, 'head': (24, 10, 34), 'cover': tent}), (1.5, {**OVER, 'neck': (0, 16, 0), 'reach': 5, 'head': (28, 10, -26), 'cover': tent}), (1.9, {**OVER, 'neck': (14, 14, 0), 'reach': 7, 'head': (20, 6, 8), 'jaw': 24, 'cover': tent}), (2.15, {**OVER, 'neck': (-10, 0, 0), 'head': (0, 0, 0), 'cover': tent}), (2.6, {**OVER, 'cover': tent})], ends=True)

# Down across the ledge with one wing under it. It's still breathing.
DOWN = dict(y=-1.05, lean=18, nod=5, flap=(12, 10), sweep=.1, legs='tucked', neck=(12, -10, 0), reach=4, head=(2, 10, -26), jaw=14, fan=1.6, tail=6)
go('CRASH', 4, [(0, dict(flap=30, nod=30)), (.3, dict(flap=(60, 20), nod=46, lean=40, sweep=.3, jaw=30, legs='grip', toes=-20)), (.5, {**DOWN, 'y': -1, 'nod': 14, 'flap': (30, 50), 'jaw': 34}), (.62, {**DOWN, 'y': -.7}), (.8, DOWN), *((1.3 + .5 * i, {**DOWN, 'y': -1.05 + (.12 if i % 2 == 0 else 0), 'flap': (12 + (6 if i % 2 == 0 else 0), 10 + (6 if i % 2 == 0 else 0)), 'neck': (12 - (5 if i % 2 == 0 else 0), -10, 0)}) for i in range(4)), (3.3, dict(y=-.5, flap=30, nod=-8, legs='crouch', head=(14, 0, 0))), (3.65, dict(y=.2, flap=-30, nod=-10, legs='stand')), (4, dict(flap=33))], ends=True)
# It sits down on the nest a last time, and lets everything go.
LOW = {**SITS, 'y': -.4, 'nod': 4, 'wings': ((-6, 0, -16), (-4, 40, 6), (0, 34, 4)), 'neck': (12, 12, 0), 'reach': 5, 'head': (6, 24, -10), 'jaw': 0, 'crest': -20}
flat_ = lambda k: {'r': (-SLOPE + 26 - (10 if k % 2 else 0), 0, 0), 'p': (0, -1.6 * B, 0), 's': (1, 1, .45 if k % 2 else .6)}
go('END', 6.5, [(0, dict(flap=20, cover=gone)), (.6, dict(flap=-14, y=.1, cover=gone)), (1.2, dict(flap=30, cover=gone)), (1.8, dict(flap=-12, legs='stand', nod=-12, cover=gone)), (2.2, {**SITS, 'y': 1.6, 'cover': brood(1.3)}), (3, {**SITS, 'cover': brood()}), (4, {**SITS, 'y': .6, 'head': (30, 0, 8), 'cover': brood(.8)}), (5, {**LOW, 'y': 0, 'head': (12, 20, -6), 'cover': flat_}), (5.6, {**LOW, 'cover': flat_}), (6.5, {**LOW, 'cover': flat_})], ends=True)
# From its crag to the nest, once it has shut out the sky: it lets go of the edge, and shuts them again round whoever's there.
go('GATHERED', 2.4, [(0, {**OVER, 'cover': tent}), (.7, {**OVER, 'nod': 2, 'head': (8, 0, 0), 'crest': 20, 'cover': tent}), (1.4, {**OVER, 'y': 1.9, 'nod': 0, 'wings': ((0, 0, 4), (0, 20, 4), (0, 6, 4)), 'crest': 26, 'head': (20, 0, 0), 'cover': lambda k: {'r': (-24, 0, 0), 'p': (0, 0, 0), 's': (1, 1, .8)}}),
                  (1.8, {**SITS, 'y': 1.7, 'crest': 26, 'head': (10, 0, 0), 'cover': brood(1.4)}), (2.1, {**SITS, 'y': .95, 'cover': brood(.9)}), (2.4, {**SITS, 'cover': brood()})], ends=True)
# It hears somebody fall. The whole of the tent goes up, and it's gone.
go('DELIVER', 10.5, [(0, {**OVER, 'cover': tent}), (.4, {**OVER, 'nod': -4, 'neck': (-8, 0, 0), 'head': (-4, 0, 0), 'crest': 28, 'cover': tent}), (.8, {**OVER, 'nod': -4, 'neck': (-8, 14, 0), 'head': (-4, 20, 0), 'crest': 28, 'cover': tent}), (1.2, {**OVER, 'nod': -4, 'neck': (-8, -14, 0), 'head': (-4, -20, 0), 'crest': 28, 'cover': tent}),
                   (1.6, {**OVER, 'y': 1.2, 'nod': 10, 'crest': 10, 'cover': tent}), (1.95, dict(y=1.8, flap=50, nod=-14, legs='stand', cover=lambda k: {'r': (-60, 0, 0), 'p': (0, 0, 0), 's': (.8, 1, .4)})), (2.1, dict(flap=-36, nod=20, sweep=.4, cover=gone)), (2.3, dict(flap=20, sweep=.9, nod=44, fan=.3, cover=gone)), (2.45, dict(flap=50, nod=-16, legs='spear', toes=-20, fan=1.7, tail=18, cover=gone)),
                   *((2.5 + .4 * i, dict(flap=-30 if i % 2 else 56, y=.4 if i % 2 else -.3, nod=-10 if i % 2 else -4, sweep=0 if i % 2 else .15, legs='grip', toes=34, fan=1.4, head=(18, 0, 0), neck=(4, 0, 0), tail=8 if i % 2 else -4, cover=gone)) for i in range(21))], ends=True)
MADE = [s]
