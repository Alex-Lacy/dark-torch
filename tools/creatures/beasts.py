"""The harmless creatures of the upper and middle floors, and the Lidless, who isn't."""
from sculpt import *

none = lambda *names: {n: {'s': (0.01, 0.01, 0.01)} for n in names}
sides = (('left', 1), ('right', -1))
pair = lambda n, r, s=1: {f'{n}_left': r, f'{n}_right': (r[0], r[1] * -1, r[2] * -1)}

# ==== Chokmah ====
SAGE = hexes('14181c 1f262a 2d363a 3f4a4d 566364 73807e')
DUST = hexes('8d97a4 b4bdc7 d8dee3')
EYES = [(66, 60, 40), (206, 178, 98), (246, 232, 178), (255, 252, 236)]


def dusty(p):
    """Rough hide, with star dust in every hollow that faces up."""
    n = p.noise(p.X, p.Y, p.Z, 3)
    if p.face == 'top' and n > 0.15: return pick(DUST, 1 + 2 * n - 0.6) if p.r.random() < 0.55 else SAGE[4]
    return pick(SAGE, 2.2 + 1.4 * n + p.light * 0.8)


ball_eye = lit(lambda p: EYES[3])
l = Sculpt('Lidless', 'chokmah/lidless', seed=201, note='Specks in the dust that do not twinkle.')
l.part('body', None, (0, 24, 0))
l.part('hull', 'body', (0, -13, 0), (-10, -3, -9, 20, 5, 18, dusty), (-8, -5, -7, 16, 3, 14, dusty), (-12, -2, -5, 24, 3, 10, dusty), (-7, 1, -6, 14, 3, 12, skin(SAGE, base=1.2)))
SPOTS = ((0, -6, -4, 4), (-5, -5, -2, 3), (5, -5, -3, 3), (-3, -6, 3, 3), (3, -6, 2, 3), (7, -4, 2, 2), (-7, -4, 3, 2), (0, -6, 6, 2), (-1, -4, -8, 2), (4, -4, -7, 2), (-5, -4, -7, 2))
for i, (x, y, z, k) in enumerate(SPOTS):
    l.part(f'eye_{i}', 'hull', (x, y, z), (-k / 2, -k + 1, -k / 2, k, k, k, lit(lambda p, k=k: EYES[0] if p.face in ('top', 'front') and abs(p.x - (p.w - 1) / 2) < k / 5 + 0.1 and abs(p.y - (p.h - 1) / 2) < k / 5 + 0.1 else EYES[2 if p.face in ('top', 'front') else 1])))
l.part('maw', 'hull', (0, 3, -7), (-5, -1, -2, 10, 3, 4, skin(hexes('1c1014 341a20 57303a 7f4b54'))), *[(-5 + i * 2, 1, -2, 1, 3, 1, horn(DUST)) for i in range(5)])
for side, k in sides:
    x = lambda a, w: a if k > 0 else -a - w
    for i in range(3):
        # Legs like fingers, that it keeps folded under it.
        l.part(f'leg_{i}_{side}', 'hull', (9 * k, 0, -6 + i * 6), (x(0, 12), -1, -1.5, 12, 3, 3, dusty), rot=(0, (24 - 24 * i) * k, -34 * k))
        l.part(f'shin_{i}_{side}', f'leg_{i}_{side}', (11 * k, 0, 0), (x(0, 10), -1, -1, 10, 2, 2, dusty), rot=(0, 0, 66 * k))
        l.part(f'toe_{i}_{side}', f'shin_{i}_{side}', (9 * k, 0, 0), (x(0, 10), -0.5, -0.5, 10, 1, 1, horn(SAGE, along='x', base=4)), rot=(0, 0, 34 * k))
under = {'body': {'p': (0, -9.4, 0)}, **{f'leg_{i}_{q}': (0, 0, 40 * k) for i in range(3) for q, k in sides}, **{f'shin_{i}_{q}': (0, 0, -66 * k) for i in range(3) for q, k in sides}, **{f'toe_{i}_{q}': (0, 0, -34 * k) for i in range(3) for q, k in sides}}
flatten = {'hull': {'s': (1, 0.72, 1), 'p': (0, 0, 0)}}
shut = {f'eye_{i}': {'s': (1, 0.08, 1)} for i in range(11)}
open_ = {f'eye_{i}': {'s': (1, 1, 1)} for i in range(11)}
look = lambda t: {f'eye_{i}': {'r': (9 * math.sin(6.283 * (t + i * 0.37)), 14 * math.sin(6.283 * (t + i * 0.23)), 0)} for i in range(11)}
l.move('BURIED', 7, [(0, {**under, **flatten, **open_}), (4.9, open_), (5.0, shut), (5.15, shut), (5.25, open_), (7, {**under, **flatten, **open_})], loop=True)
l.move('RISE', 1.1, [(0, {**under, **flatten}), (0.12, {**under, 'hull': {'s': (1, 0.6, 1), 'p': (0, 0, 0)}}), (0.35, {'body': {'p': (0, 5, 0)}, 'hull': {'s': (1, 1.15, 1), 'r': (-22, 0, 0)}, 'maw': (30, 0, 0), **{f'leg_{i}_{q}': (0, 0, -20 * k) for i in range(3) for q, k in sides}, **{f'shin_{i}_{q}': (0, 0, 20 * k) for i in range(3) for q, k in sides}}), (0.6, {'body': {'p': (0, -2, 0)}, 'hull': {'s': (1, 0.95, 1), 'r': (6, 0, 0)}, 'maw': (0, 0, 0)}), (0.85, {'body': {'p': (0, 0.6, 0)}})])
l.move('IDLE', 4, [(4 * i / 8, {**look(i / 8), 'hull': (2 * math.sin(math.pi * i / 4), 0, 1.5 * math.cos(math.pi * i / 4) - 1.5), 'maw': (6 + 6 * math.sin(math.pi * i / 2), 0, 0)}) for i in range(9)], loop=True)
gait = lambda t, a=26, u=16: {f'{n}_{i}_{q}': v for i in range(3) for q, k in sides for w in [2 * math.pi * (t + (0.5 if (i % 2) ^ (k > 0) else 0))] for n, v in ((f'leg', (0, a * math.sin(w), -u * max(0, math.cos(w)) * k)), ('shin', (0, 0, u * max(0, math.cos(w)) * k)))}
l.move('MOVE', 0.6, [(0.6 * i / 8, {**gait(i / 8), 'hull': (3, 0, 3 * math.sin(math.pi * i / 4)), 'body': {'p': (0, 0.8 * abs(math.sin(math.pi * i / 4)), 0)}}) for i in range(9)], loop=True)
l.move('STRIKE', 1.2, [(0.3, {'body': {'p': (0, 1, 4), 'r': (-26, 0, 0)}, 'maw': (30, 0, 0)}), (0.42, {'body': {'p': (0, 1, 5), 'r': (-32, 0, 0)}, 'maw': (44, 0, 0)}), (0.5, {'body': {'p': (0, -1, -9), 'r': (16, 0, 0)}, 'maw': (-10, 0, 0)}), (0.7, {'body': {'p': (0, 0, -7), 'r': (10, 0, 0)}, 'maw': (0, 0, 0), 'hull': (0, 0, 8)}), (0.8, {'hull': (0, 0, -8)}), (0.95, {'hull': (0, 0, 0)})])
l.move('SINK', 1.8, [(0.3, {'body': {'p': (0, -5, 0)}, 'hull': (0, 8, 6)}), (0.6, {'body': {'p': (0, -6, 0)}, 'hull': (0, -8, -6)}), (0.9, {'body': {'p': (0, -7.5, 0)}, 'hull': (0, 7, 5)}), (1.2, {'body': {'p': (0, -8.6, 0)}, 'hull': (0, -5, -3)}), (1.8, {**under, 'hull': {'r': (0, 0, 0), 's': (1, 0.72, 1), 'p': (0, 0, 0)}})], ends=True)
l.move('DEATH', 1.4, [(0.15, {'body': {'p': (0, 2, 0), 'r': (-20, 0, 8)}, **{f'eye_{i}': {'s': (1.2, 1.2, 1.2)} for i in range(11)}}), *[(0.3 + i * 0.09, {f'eye_{i}': {'s': (1, 0.06, 1)}}) for i in range(11)], (0.6, {'body': {'p': (0, -8, 0), 'r': (0, 0, 0)}}), (1.4, {'body': {'p': (0, -9.6, 0), 'r': (0, 0, 4)}, **{f'leg_{i}_{q}': (0, 0, 36 * k) for i in range(3) for q, k in sides}, **{f'shin_{i}_{q}': (0, 0, -40 * k) for i in range(3) for q, k in sides}, **shut})], ends=True)

OWL = hexes('2d3238 434a51 5f676e 80888e a3aaae c6cbcc e4e6e4')
plume = feathers(OWL, w=2, h=3, tips=[OWL[1]] if False else None)
o = Sculpt('GreyOwl', 'chokmah/grey_owl', seed=202, note='Two steady points on a pale bough.')
o.part('body', None, (0, 24, 0))
o.part('trunk', 'body', (0, -2, 0), (-4, -10, -3, 8, 10, 7, plume), (-3, -9, -4, 6, 8, 2, feathers(OWL, w=2, h=2, base=4.5)), (-3, -1, -2, 6, 2, 5, plume))
o.part('head', 'trunk', (0, -9, 0), (-4.5, -7, -4, 9, 7, 8, plume), (-4, -6.5, -4.6, 8, 6, 1, skin(OWL, base=5)), (-0.5, -4, -5.6, 1, 2, 2, horn(hexes('2b2a28 4c4840 6d675a'))))
o.paint('head', 1, 'front', 0, 0, ['.dd..dd.', 'd..dd..d', 'dYYddYYd', 'dYYddYYd', 'd..dd..d', '.dd..dd.'], {'d': OWL[2], 'Y': EYES[3]}, 'Y')
for side, k in sides:
    x = lambda a, w: a if k > 0 else -a - w
    o.part(f'wing_{side}', 'trunk', (4 * k, -8, 0), (x(0, 11), -0.5, -3, 11, 1, 9, plume), (x(0, 11), -1, -4, 11, 2, 2, plume))
    o.part(f'tip_{side}', f'wing_{side}', (11 * k, 0, 0), (x(0, 11), -0.5, -3, 11, 1, 8, lambda p: None if p.face in ('top', 'bottom') and (p.y if p.face == 'top' else p.h - 1 - p.y) > 4 and p.x % 3 == 0 else plume(p)))
    o.part(f'foot_{side}', 'trunk', (2 * k, 1, 0), (-1, 0, -1, 2, 1, 2, plume), (-1.5, 1, -2, 3, 1, 3, horn(OWL)))
o.part('tail', 'trunk', (0, -1, 4), (-2.5, -0.5, 0, 5, 1, 6, plume), rot=(-60, 0, 0))
folded = {'wing_left': {'r': (0, -84, 84), 'p': (0.6, 0, -1)}, 'wing_right': {'r': (0, 84, -84), 'p': (-0.6, 0, -1)}, 'tip_left': (0, -8, 0), 'tip_right': (0, 8, 0), **none()}
folded = {'wing_left': {'r': (78, 0, 84), 's': (1, 1, 1)}, 'wing_right': {'r': (78, 0, -84), 's': (1, 1, 1)}, 'tip_left': {'r': (0, 0, 0), 's': (0.1, 0.6, 0.8)}, 'tip_right': {'r': (0, 0, 0), 's': (0.1, 0.6, 0.8)}}
beat = lambda a, b: {'wing_left': (0, 0, -a), 'wing_right': (0, 0, a), 'tip_left': (0, 0, -b), 'tip_right': (0, 0, b)}
up = {'trunk': (62, 0, 0), 'head': (-58, 0, 0), 'tail': (56, 0, 0), 'foot_left': (60, 0, 0), 'foot_right': (60, 0, 0)}
o.move('PERCH', 8, [(0, {**folded, 'head': (0, 0, 0)}), (1.4, {'head': (0, 0, 0)}), (1.8, {'head': (0, 96, 0)}), (3.4, {'head': (0, 100, 6)}), (4.0, {'head': (0, -120, 0)}), (5.6, {'head': (0, -124, -8)}), (6.2, {'head': (8, 0, 20)}), (7.2, {'head': (8, 0, 22)}), (8, {**folded, 'head': (0, 0, 0)})], loop=True)
fly = [(0, {**beat(44, 20), **up, 'body': {'p': (0, -1, 0)}}), (0.3, {**beat(6, -22), 'body': {'p': (0, 1.6, 0)}}), (0.55, {**beat(-32, -14), 'body': {'p': (0, 2.4, 0)}}), (0.8, {**beat(2, 34), 'body': {'p': (0, 0.5, 0)}}), (1.0, {**beat(44, 20), **up, 'body': {'p': (0, -1, 0)}})]
o.move('LIFT', 0.8, [(0, folded), (0.2, {'trunk': (40, 0, 0), 'head': (-30, 0, 0), 'body': {'p': (0, -1, 0)}}), (0.45, {'wing_left': {'r': (0, 0, -60), 's': (1, 1, 1)}, 'wing_right': {'r': (0, 0, 60), 's': (1, 1, 1)}, 'tip_left': {'r': (0, 0, -20), 's': (1, 1, 1)}, 'tip_right': {'r': (0, 0, 20), 's': (1, 1, 1)}}), (0.8, {**{k: ({'r': v, 's': (1, 1, 1)} if isinstance(v, tuple) else v) for k, v in beat(44, 20).items()}, **up})], ends=True)
o.move('FLY', 1.0, fly, loop=True)
o.move('DEATH', 1.0, [(0, folded), (0.2, {'trunk': (-20, 0, 10)}), (0.5, {'trunk': (30, 0, 50), 'wing_left': {'r': (20, 0, 10), 's': (1, 1, 1)}}), (1.0, {'trunk': {'r': (0, 0, 88), 'p': (0, 1, 0)}, 'head': (0, 40, 10), 'wing_left': {'r': (0, 0, 60), 's': (1, 1, 1)}, 'wing_right': {'r': (20, 0, -80), 's': (1, 1, 1)}, 'tip_left': {'r': (0, 0, -30), 's': (1, 1, 1)}})], ends=True)

BUG = hexes('07090f 0e1320 182036 26324f 3b4b70 5d7198')
g = Sculpt('GlimmerBeetle', 'chokmah/glimmer_beetle', seed=203, note='The speck that moves.')
g.part('body', None, (0, 24, 0))
g.part('trunk', 'body', (0, -2, 0), (-3, -3, -3, 6, 3, 8, shell(BUG)), (-2, -4, -1, 4, 1, 5, shell(BUG)), (-2.5, -2.5, -5, 5, 2, 2, shell(BUG)))
g.part('speck', 'trunk', (0, -4, 1), (-0.5, -0.5, -0.5, 1, 1, 1, lit(flat((255, 255, 250)))))
g.part('head', 'trunk', (0, -1.5, -5), (-1.5, -1, -2, 3, 2, 2, shell(BUG)))
for side, k in sides:
    g.part(f'feeler_{side}', 'head', (1 * k, -1, -2), (-0.5, -0.5, -4, 1, 1, 4, flat(BUG[4])), rot=(-24, -24 * k, 0))
    for i in range(3): g.part(f'leg_{i}_{side}', 'trunk', (3 * k, -0.5, -2 + i * 2.6), (0 if k > 0 else -4, 0, -0.5, 4, 1, 1, flat(BUG[2])), rot=(0, (20 - i * 20) * k, 24 * k))
g.part('ball', 'body', (0, -4, 9), *ball((0, 0, 0), 8, 8, 8, 4, lambda p: DUST[2] if p.r.random() < 0.18 else pick(SAGE, 3 + p.light + p.noise(p.X, p.Y, p.Z, 2))))
bg = lambda t, a=22: {f'leg_{i}_{q}': (0, a * math.sin(6.283 * (t + (0.5 if (i % 2) ^ (k > 0) else 0))), 0) for i in range(3) for q, k in sides}
g.move('IDLE', 3, [(0, {}), (0.6, {'feeler_left': (10, 20, 0), 'feeler_right': (-10, 10, 0)}), (1.2, {'feeler_left': (-10, 0, 0), 'feeler_right': (12, -20, 0), 'head': (0, 10, 0)}), (2.1, {'feeler_left': (8, 14, 0), 'head': (0, -10, 0)}), (3, {'head': (0, 0, 0), 'feeler_left': (0, 0, 0), 'feeler_right': (0, 0, 0)})], loop=True)
g.move('MOVE', 0.4, [(0.4 * i / 8, bg(i / 8)) for i in range(9)], loop=True)
g.move('ROLL', 1.6, [(1.6 * i / 8, {**bg(i / 4, 16), 'trunk': {'r': (24, 0, 2 * math.sin(math.pi * i / 2)), 'p': (0, 1.6, 0)}, 'ball': (45.0 * i, 0, 0)}) for i in range(9)], loop=True)
g.move('DEATH', 0.8, [(0.2, {'trunk': {'r': (0, 0, 80), 'p': (0, 2, 0)}}), (0.45, {'trunk': {'r': (0, 0, 180), 'p': (0, -2, 0)}}), (0.6, bg(0.2, 40)), (0.8, {'trunk': {'r': (0, 0, 180), 'p': (0, -2, 0)}, **bg(0.4, 10)})], ends=True)
for n, *_, tr in g.moves:
    if n != 'ROLL': tr[('ball', 's')] = [(0.0, .01, .01, .01)]

w = Sculpt('WheelMite', 'chokmah/wheel_mite', seed=204, note='A ring a hand across, with one eye in it.')
w.part('body', None, (0, 24, 0))
w.part('ring', 'body', (0, -5, 0))
for i in range(8):
    q = math.radians(45 * i)
    w.part(f'piece_{i}', 'ring', (0, 3.9 * math.cos(q), 3.9 * math.sin(q)), (-1.5, -1, -2, 3, 2, 4, stone(hexes('3b3f44 565b60 74797c 94999a b5b9b7'), rough=1)), (-1, 1, -0.5, 2, 1, 1, flat((150, 120, 66))), rot=(math.degrees(q), 0, 0))
w.part('eye', 'ring', (0, -3.9, 0), (-2, -1.2, -1.5, 4, 2, 3, lit(lambda p: EYES[0] if p.x in (1, 2) and p.y == 1 and p.face == 'top' else EYES[2])))
w.move('STAND', 3, [(0, {}), (0.8, {'ring': (14, 0, 0), 'body': (0, 0, 4)}), (1.7, {'ring': (-10, 0, 0), 'body': (0, 0, -4)}), (2.4, {'ring': (6, 0, 0)}), (3, {'ring': (0, 0, 0), 'body': (0, 0, 0)})], loop=True)
w.move('ROLL', 0.8, [(0.8 * i / 4, {'ring': (90.0 * i, 0, 0)}) for i in range(5)], loop=True)
lie = lambda y, z, low=1: {'ring': {'r': (0, y, z), 'p': (0, -3.4 * low, 0)}}
w.move('TIP', 1.2, [(0.2, lie(0, 20, 0.1)), (0.45, lie(60, 60, 0.6)), (0.65, lie(120, 104, 0.9)), (0.85, lie(190, 84, 0.95)), (1.2, lie(240, 90))], ends=True)
w.move('DEATH', 1.0, [(0.15, lie(0, 26, 0.1)), (0.3, lie(20, -30, 0.2)), (0.55, lie(90, 80, 0.9)), (0.7, lie(140, 96, 0.95)), (1.0, {**lie(170, 90), 'eye': {'s': (1, 0.1, 1)}, **{f'piece_{i}': {'p': (0, -1.6 * math.cos(math.radians(45 * i)), 1.6 * math.sin(math.radians(45 * i)))} for i in range(8)}})], ends=True)
w.move('MEND', 1.6, [(1.6 * i / 8, lie(240 + 10 * math.sin(math.pi * i / 2), 90 + 4 * math.sin(math.pi * i / 2 + 1))) for i in range(9)], loop=True)

# ==== Deer, in the white of Chesed and the gold of Tiferet ====
def deer(name, path, seed, coat, horn_, hoof, eye):
    d = Sculpt(name, path, seed=seed, note='It stands stock still when something is coming.')
    hide = fur(coat, shag=0.9)
    d.part('body', None, (0, 24, 0))
    d.part('trunk', 'body', (0, -19, 0), (-4, -5, -9, 8, 9, 10, hide), (-3.5, -5, 0, 7, 8, 10, hide), (-3, -6, -8, 6, 2, 16, hide))
    d.part('neck', 'trunk', (0, -3, -8), (-2.5, -9, -3, 5, 11, 5, hide), (-3, -3, -3.5, 6, 6, 5, fur(coat, shag=1.6, ragged=2)), rot=(28, 0, 0))
    d.part('head', 'neck', (0, -8, -1), (-2.5, -4, -4, 5, 5, 6, hide), (-1.5, -2, -9, 3, 3, 5, hide), (-1.5, -2.2, -9.4, 3, 2, 1, flat(hoof[0])), rot=(-14, 0, 0))
    for side, k in sides:
        d.part(f'eye_{side}', 'head', (2.5 * k, -1.8, -2.5), (-0.4, -1, -1, 0.8, 2, 2, flat(eye)))
        d.part(f'ear_{side}', 'head', (2 * k, -3.5, 1), (0 if k > 0 else -5, -1.5, -0.5, 5, 3, 1, hide), rot=(0, 20 * k, -24 * k))
        at, last = (1.5 * k, -4, 0), 'head'
        for i, (ln, r) in enumerate(((7, (-30, 0, 26)), (7, (24, 0, 8)), (6, (20, 0, -30)))):
            d.part(f'antler_{i}_{side}', last, at, (-0.5, -ln, -0.5, 1, ln, 1, horn(horn_)), rot=(r[0], 0, r[2] * k))
            d.part(f'tine_{i}_{side}', f'antler_{i}_{side}', (0, -ln * 0.55, 0), (-0.5, -5 + i, -0.5, 1, 5 - i, 1, horn(horn_)), rot=(56, 0, 14 * k))
            at, last = (0, -ln, 0), f'antler_{i}_{side}'
        for end, z in (('front', -7), ('back', 8)):
            n = f'{end}_{side}'
            d.part(f'leg_{n}', 'trunk', (2.5 * k, 2, z), (-1.5, -3 if end == 'back' else -1, -1.5 if end == 'front' else -2.5, 3, 11 if end == 'front' else 12, 3 if end == 'front' else 4, hide))
            d.part(f'shin_{n}', f'leg_{n}', (0, 8, 0), (-1, 0, -1, 2, 8, 2, hide), (-1, 7, -1.5, 2, 2, 3, flat(hoof[1])))
    d.part('tail', 'trunk', (0, -4, 10), (-1.5, 0, -0.5, 3, 5, 2, fur(coat, base=len(coat) - 1.2)), rot=(24, 0, 0))
    ears = lambda a, b: {'ear_left': (0, a, 0), 'ear_right': (0, b, 0)}
    d.move('IDLE', 5, [(0, ears(0, 0)), (0.8, ears(-30, 0)), (1.2, {**ears(10, 30), 'neck': (-3, 0, 0)}), (2.2, {'head': (0, 24, 0), **ears(20, 0)}), (3.3, {'head': (0, -22, 0), **ears(-20, -30), 'tail': (30, 0, 0)}), (3.5, {'tail': (0, 0, 0)}), (5, {**ears(0, 0), 'head': (0, 0, 0), 'neck': (0, 0, 0)})], loop=True)
    down = {'neck': (92, 0, 0), 'head': (-46, 0, 0), 'leg_front_left': (-14, 0, 0), 'leg_front_right': (10, 0, 0)}
    d.move('GRAZE', 3.6, [(0.7, down), (1.1, {'head': (-38, 6, 0)}), (1.5, {'head': (-50, -4, 0)}), (1.9, {'head': (-38, 4, 0)}), (2.5, down), (2.85, {'neck': (-10, 0, 0), 'head': (-4, 0, 0), 'leg_front_left': (0, 0, 0), 'leg_front_right': (0, 0, 0), **ears(24, -24)}), (3.2, {'neck': (-8, 0, 0), 'head': (-4, 26, 0)})])
    def walk(t, a=24):
        out = {}
        for n, f in (('front_left', 0), ('back_right', 0.1), ('front_right', 0.5), ('back_left', 0.6)):
            q = 6.283 * (t + f)
            out |= {f'leg_{n}': (a * math.sin(q), 0, 0), f'shin_{n}': ((34 if 'front' in n else -26) * max(0, math.cos(q)) * a / 24, 0, 0)}
        return out
    d.move('MOVE', 1.1, [(1.1 * i / 8, {**walk(i / 8), 'neck': (3 * math.sin(math.pi * i / 2), 0, 0), 'body': {'p': (0, 0.4 * math.sin(math.pi * i / 2), 0)}}) for i in range(9)], loop=True)
    fold = {'leg_front_left': (-60, 0, 0), 'leg_front_right': (-50, 0, 0), 'shin_front_left': (90, 0, 0), 'shin_front_right': (80, 0, 0), 'leg_back_left': (54, 0, 0), 'leg_back_right': (60, 0, 0), 'shin_back_left': (-20, 0, 0), 'shin_back_right': (-20, 0, 0)}
    d.move('BOUND', 0.7, [(0, {'body': {'r': (10, 0, 0), 'p': (0, 0, 0)}, 'leg_front_left': (30, 0, 0), 'leg_front_right': (24, 0, 0), 'shin_front_left': (0, 0, 0), 'shin_front_right': (0, 0, 0), 'leg_back_left': (-40, 0, 0), 'leg_back_right': (-36, 0, 0), 'shin_back_left': (20, 0, 0), 'shin_back_right': (20, 0, 0), 'neck': (10, 0, 0)}), (0.16, {'body': {'r': (-14, 0, 0), 'p': (0, 4, 0)}, **fold}), (0.36, {'body': {'r': (0, 0, 0), 'p': (0, 9, 0)}, **fold, 'leg_front_left': (-84, 0, 0), 'shin_front_left': (30, 0, 0), 'neck': (0, 0, 0)}), (0.55, {'body': {'r': (12, 0, 0), 'p': (0, 4, 0)}, 'leg_front_left': (-34, 0, 0), 'leg_front_right': (-28, 0, 0), 'shin_front_left': (0, 0, 0), 'shin_front_right': (0, 0, 0)}),
                          (0.7, {'body': {'r': (10, 0, 0), 'p': (0, 0, 0)}, 'leg_front_left': (30, 0, 0), 'leg_front_right': (24, 0, 0), 'leg_back_left': (-40, 0, 0), 'leg_back_right': (-36, 0, 0), 'shin_back_left': (20, 0, 0), 'shin_back_right': (20, 0, 0), 'neck': (10, 0, 0)})], loop=True)
    d.move('START', 1.4, [(0.1, {'neck': (-18, 0, 0), 'head': (8, 0, 0), **ears(34, -34), 'tail': (80, 0, 0)}), (0.5, {'trunk': {'s': (1.03, 1.03, 1)}}), (0.7, {'trunk': {'s': (1, 1, 1)}}), (0.9, {'trunk': {'s': (1.03, 1.03, 1)}, 'neck': (-18, 0, 0), 'leg_front_left': (0, 0, 0)}), (1.1, {'leg_front_left': (-30, 0, 0), 'shin_front_left': (50, 0, 0), 'trunk': {'s': (1, 1, 1)}, 'tail': (80, 0, 0)}), (1.2, {'leg_front_left': (0, 0, 0), 'shin_front_left': (0, 0, 0)})])
    d.move('DEATH', 1.3, [(0.25, {'leg_front_left': (-50, 0, 0), 'shin_front_left': (110, 0, 0), 'leg_front_right': (-60, 0, 0), 'shin_front_right': (120, 0, 0), 'body': {'r': (16, 0, 0), 'p': (0, -5, 0)}, 'neck': (-20, 0, 0)}), (0.6, {**fold, 'body': {'r': (0, 0, 20), 'p': (0, -11, 0)}, 'neck': (30, 0, 0)}), (0.95, {'body': {'r': (0, 0, 84), 'p': (0, 0, 0)}, 'neck': (50, 0, 10)}), (1.3, {**fold, 'body': {'r': (0, 0, 88), 'p': (0, 0, 0)}, 'neck': (56, 0, 10), 'head': (0, 0, 0), **ears(0, 0)})], ends=True)
    d.settle(stick=('DEATH', 'GRAZE'))
    return d


hart = deer('WhiteHart', 'chesed/white_hart', 205, hexes('8b949b a9b2b7 c3cacc d9dedd eaedea f8f9f5'), hexes('6d6a62 928d80 b7b09f d8d1bf'), hexes('2a2c32 3d4048'), (26, 28, 40))
gold = deer('GoldenDeer', 'tiferet/golden_deer', 206, hexes('4d3820 6b5030 8a6a40 a88555 c4a273 dcc096'), hexes('7a5a22 a57e34 cda552 ecd08a'), hexes('201811 32261b'), (20, 14, 10))

# ==== Tiferet's peacock ====
BLUE = hexes('0b1c33 12305a 1a4a86 2468ad 3f8fc9 79bfe0')
GREEN = hexes('10241c 1b3d2c 2a5b3e 418056 64a56f 99c78a')
BUFF = hexes('4b4236 6c604f 8d8069 aea087 cdc1a8')
GOLD = [(120, 84, 20), (214, 160, 44), (250, 214, 104)]
c = Sculpt('Peacock', 'tiferet/peacock', seed=207, note='It cries out when a statue stirs.')
blue, green, buff = feathers(BLUE, w=2, h=2), feathers(GREEN, w=2, h=3), feathers(BUFF, w=2, h=2)
c.part('body', None, (0, 24, 0))
c.part('trunk', 'body', (0, -10, 0), (-3, -4, -4, 6, 6, 8, blue), (-2.5, -4, 3, 5, 5, 4, green), (-3.5, -3, -2, 7, 4, 7, buff))
c.part('neck', 'trunk', (0, -2, -3), (-1.5, -8, -2, 3, 9, 3, blue), (-2, -2, -2.5, 4, 4, 4, blue), rot=(12, 0, 0))
c.part('head', 'neck', (0, -7, -0.5), (-1.5, -3, -3, 3, 3, 4, blue), (-0.5, -1.5, -5, 1, 1, 2, horn(BUFF, along='z')), *[(-1 + i, -6, -0.5 - (i % 2), 1, 3, 0.5, flat(BLUE[4])) for i in range(3)], rot=(-12, 0, 0))
c.part('beak', 'head', (0, -0.6, -3), (-0.5, 0, -1.6, 1, 0.6, 1.6, flat(BUFF[0])))
for side in ('left', 'right'): c.paint('head', 0, side, 0 if side == 'right' else 1, 0, ['www', 'wkw', 'www'], {'w': (232, 236, 236), 'k': (10, 10, 14)})
for side, k in sides:
    c.part(f'wing_{side}', 'trunk', (3.5 * k, -3, -2), (-0.5, 0, 0, 1, 5, 9, buff))
    c.part(f'leg_{side}', 'trunk', (1.6 * k, 2, 0), (-0.5, 0, -0.5, 1, 8, 1, flat(BUFF[1])), (-1.5, 7, -2.5, 3, 1, 3, flat(BUFF[1])))
plate = lambda p: None if p.y < 2 and abs(p.x - (p.w - 1) / 2) > 1.2 else (GREEN[3] if abs(p.x - (p.w - 1) / 2) < 0.8 else GREEN[4] if (p.x + p.y) % 3 == 0 else None if p.y > 7 and p.x in (0, p.w - 1) and p.y % 2 else GREEN[2])
c.part('train', 'trunk', (0, -3, 6), (-2, -1, 0, 4, 2, 5, green), rot=(0, 0, 0))
FEATHERS = 11
for i in range(FEATHERS):
    n = 22 if i % 2 else 19
    c.part(f'plume_{i}', 'train', (0, 0.02 * i, 2), (-2, -n, 0.05 * i, 5, n, 0.2, plate), rot=(-94, 0, 0))
    for face in ('front', 'back'): c.paint(f'plume_{i}', 0, face, 0, 0, ['.ggg.', 'gGGGg', 'gGBGg', 'gGBGg', '.gGg.'], {'g': GREEN[5], 'G': GOLD[1], 'B': BLUE[1]}, 'G')
swish = lambda t: {f'plume_{i}': (2 * math.sin(6.283 * (t + i / 11)), 0, (i - 5) * 1.6 + 2 * math.sin(6.283 * t)) for i in range(FEATHERS)}
fan = lambda o_, shiver=0: {**{f'plume_{i}': (o_ * 84, 0, (i - 5) * (1.6 + 13.4 * o_) + (shiver if i % 2 else -shiver)) for i in range(FEATHERS)}, 'train': (0, 0, 0)}
step = lambda t, a: {'leg_left': (a * math.sin(6.283 * t), 0, 0), 'leg_right': (-a * math.sin(6.283 * t), 0, 0)}
c.move('IDLE', 5, [(0, swish(0)), (1.2, {**swish(0.25), 'head': (0, 30, 0)}), (2.4, {**swish(0.5), 'head': (0, 34, 10), 'neck': (0, 0, 0)}), (3.0, {'neck': (-8, 0, 0), 'head': (4, -30, 0)}), (4.0, {**swish(0.75), 'head': (0, -34, 0)}), (5, {**swish(1), 'head': (0, 0, 0), 'neck': (0, 0, 0)})], loop=True)
c.move('MOVE', 1.0, [(i / 8, {**step(i / 8, 26), **swish(i / 8), 'neck': (10 * math.sin(math.pi * i / 2), 0, 0), 'head': (-10 * math.sin(math.pi * i / 2), 0, 0)}) for i in range(9)], loop=True)
c.move('CRY', 2, [(0.15, {**swish(0), 'neck': (24, 0, 0), 'head': (10, 0, 0)}), (0.4, {'neck': (-16, 0, 0), 'head': (-34, 0, 0), 'beak': (50, 0, 0), 'wing_left': (0, 30, 0), 'wing_right': (0, -30, 0)}), (0.75, {'beak': (40, 0, 0), 'head': (-30, 0, 4)}), (0.9, {'beak': (10, 0, 0), 'neck': (0, 0, 0)}), (1.1, {'neck': (-18, 0, 0), 'head': (-36, 0, 0), 'beak': (54, 0, 0)}), (1.6, {'beak': (40, 0, 0), 'neck': (-14, 0, 0)}), (1.8, {'beak': (0, 0, 0)}), (2, swish(0))])
c.move('FAN', 6, [(0, swish(0)), (0.7, {**fan(0.2), 'neck': (10, 0, 0)}), (1.3, {**fan(0.95), 'neck': (-14, 0, 0)}), (1.5, fan(1)), *[(1.7 + i * 0.08, fan(1, 1.6 if i % 2 else -1.6)) for i in range(12)], (3.0, {**fan(1), 'trunk': (0, 24, 0)}), (3.9, {**fan(1), 'trunk': (0, -24, 0)}), *[(4.1 + i * 0.08, fan(1, 1.6 if i % 2 else -1.6)) for i in range(8)], (5.0, {**fan(1), 'trunk': (0, 0, 0)}), (5.6, fan(0.1)), (6, swish(0))])
c.move('FLEE', 0.5, [(0.5 * i / 8, {**step(i / 8, 44), **swish(i / 8), 'neck': (34, 0, 0), 'head': (-20, 0, 0), 'wing_left': (0, 40 + 14 * math.sin(math.pi * i / 2), 30), 'wing_right': (0, -40 - 14 * math.sin(math.pi * i / 2), -30), 'body': {'p': (0, 0.8 * abs(math.sin(math.pi * i / 4)), 0)}}) for i in range(9)], loop=True)
c.move('DEATH', 1.3, [(0, swish(0)), (0.3, {'trunk': (0, 0, 40), 'neck': (-20, 0, 0), **fan(0.5)}), (0.6, {'trunk': {'r': (0, 0, 84), 'p': (0, -7, 0)}, 'neck': (30, 0, 0), 'leg_left': (30, 0, 0), 'leg_right': (-10, 0, 0), **fan(0.4)}), (1.3, {'trunk': {'r': (0, 0, 88), 'p': (0, -7, 0)}, 'neck': (40, 0, 0), 'leg_left': (34, 0, 0), 'leg_right': (-14, 0, 0), **swish(0)})], ends=True)

# ==== Gevurah's crow ====
CROW = hexes('08080a 101013 1a1a20 27272f 383842 50505c')
k_ = Sculpt('SwordCrow', 'gevurah/sword_crow', seed=208, note='Always looking at something shiny.')
black = feathers(CROW, w=2, h=2)
k_.part('body', None, (0, 24, 0))
k_.part('trunk', 'body', (0, -4, 0), (-2, -3, -3, 4, 4, 7, black), (-1.5, -2, -4, 3, 3, 2, black), rot=(-18, 0, 0))
k_.part('head', 'trunk', (0, -2, -3.5), (-1.5, -3, -2.5, 3, 3, 4, black), (-0.5, -2, -5.5, 1, 1, 3, horn(CROW, along='z', base=3)), rot=(18, 0, 0))
k_.part('beak', 'head', (0, -1, -2.5), (-0.5, 0, -2.6, 1, 0.7, 2.6, flat(CROW[2])))
for side in ('left', 'right'): k_.paint('head', 0, side, 1, 1, ['w'], {'w': (214, 178, 150)})
for side, k in sides:
    x = lambda a, w_: a if k > 0 else -a - w_
    k_.part(f'wing_{side}', 'trunk', (2 * k, -2, -2), (x(0, 7), -0.5, -1, 7, 0.6, 6, black))
    k_.part(f'tip_{side}', f'wing_{side}', (7 * k, 0, 0), (x(0, 6), -0.5, -1, 6, 0.6, 5, lambda p: None if p.face in ('top', 'bottom') and p.x % 2 == 0 and (p.y if p.face == 'top' else p.h - 1 - p.y) > 2 else black(p)))
    k_.part(f'leg_{side}', 'trunk', (1 * k, 1, 0), (-0.5, 0, -0.5, 1, 3, 1, flat(CROW[4])), (-1, 2.5, -1.5, 2, 0.6, 2, flat(CROW[4])), rot=(18, 0, 0))
k_.part('tail', 'trunk', (0, -2, 4), (-1.5, 0, 0, 3, 0.6, 5, black), rot=(-8, 0, 0))
shutw = {'wing_left': (0, -80, 14), 'wing_right': (0, 80, -14), 'tip_left': {'r': (0, 0, 0), 's': (0.3, 1, 0.7)}, 'tip_right': {'r': (0, 0, 0), 's': (0.3, 1, 0.7)}}
beatc = lambda a, b: {'wing_left': (0, 0, -a), 'wing_right': (0, 0, a), 'tip_left': {'r': (0, 0, -b), 's': (1, 1, 1)}, 'tip_right': {'r': (0, 0, b), 's': (1, 1, 1)}}
k_.move('IDLE', 3, [(0, shutw), (0.5, {'head': (0, 40, 10)}), (0.9, {'head': (0, 38, 12)}), (1.0, {'head': (0, -30, -14)}), (1.7, {'head': (0, -34, -16)}), (1.8, {'head': (20, 0, 24)}), (2.4, {'head': (22, 0, 26), 'tail': (14, 0, 0)}), (3, {**shutw, 'head': (0, 0, 0), 'tail': (0, 0, 0)})], loop=True)
k_.move('HOP', 0.5, [(0, shutw), (0.12, {'body': {'p': (0, 0, 0)}, 'trunk': (8, 0, 0)}), (0.27, {'body': {'p': (0, 2.6, 0)}, 'trunk': (-8, 0, 0), 'leg_left': (30, 0, 0), 'leg_right': (30, 0, 0)}), (0.42, {'body': {'p': (0, 0, 0)}, 'trunk': (6, 0, 0), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}), (0.5, {**shutw, 'trunk': (0, 0, 0)})], loop=True)
k_.move('PECK', 0.9, [(0, shutw), (0.25, {'trunk': (-10, 0, 0), 'head': (-10, 0, 0)}), (0.36, {'trunk': (50, 0, 0), 'head': (24, 0, 0)}), (0.46, {'trunk': (36, 0, 0), 'head': (0, 20, 0)}), (0.56, {'trunk': (50, 0, 0), 'head': (24, 0, 0)}), (0.75, {'trunk': (0, 0, 0), 'head': (0, 0, 0)}), (0.9, shutw)])
k_.move('CAW', 1.1, [(0, shutw), (0.2, {'trunk': (-14, 0, 0), 'head': (-10, 0, 0)}), (0.36, {'trunk': (26, 0, 0), 'head': (-24, 0, 0), 'beak': (40, 0, 0), 'tail': (30, 0, 0)}), (0.55, {'trunk': (4, 0, 0), 'beak': (0, 0, 0)}), (0.7, {'trunk': (26, 0, 0), 'head': (-24, 0, 0), 'beak': (40, 0, 0), 'tail': (30, 0, 0)}), (0.9, {'trunk': (0, 0, 0), 'beak': (0, 0, 0)}), (1.1, shutw)])
k_.move('TAKE_OFF', 0.5, [(0, shutw), (0.14, {'body': {'p': (0, -0.6, 0)}, 'trunk': (16, 0, 0)}), (0.26, {**beatc(70, 10), 'body': {'p': (0, 2, 0)}, 'trunk': (-20, 0, 0)}), (0.38, {**beatc(-40, -10), 'body': {'p': (0, 5, 0)}}), (0.5, {**beatc(50, 16), 'leg_left': (60, 0, 0), 'leg_right': (60, 0, 0), 'body': {'p': (0, 5, 0)}, 'trunk': (10, 0, 0)})], ends=True)
k_.move('FLY', 0.4, [(0, {**beatc(50, 16), 'leg_left': (60, 0, 0), 'leg_right': (60, 0, 0), 'body': {'p': (0, 5, 0)}, 'trunk': (10, 0, 0)}), (0.13, {**beatc(0, -24), 'body': {'p': (0, 6, 0)}}), (0.23, {**beatc(-38, -10), 'body': {'p': (0, 6.4, 0)}}), (0.32, beatc(4, 34)), (0.4, {**beatc(50, 16), 'leg_left': (60, 0, 0), 'leg_right': (60, 0, 0), 'body': {'p': (0, 5, 0)}, 'trunk': (10, 0, 0)})], loop=True)
k_.move('DEATH', 0.9, [(0, shutw), (0.2, {**beatc(40, 10), 'trunk': (-20, 0, 30)}), (0.5, {**beatc(10, 0), 'trunk': {'r': (0, 0, 150), 'p': (0, -1, 0)}}), (0.9, {**beatc(-14, -10), 'trunk': {'r': (18, 0, 180), 'p': (0, -2, 0)}, 'leg_left': (-10, 0, 0), 'leg_right': (20, 0, 0), 'head': (-20, 30, 0)})], ends=True)

# ==== Binah ====
BLACK = hexes('050507 0b0b0f 131319 1d1d25 2b2b35 3d3d49')
b = Sculpt('BlackDog', 'binah/black_dog', seed=209, note='It walks beside you, and it has never bitten anyone.')
coat, rough = fur(BLACK, shag=1.2), fur(BLACK, shag=1.8, ragged=4)
b.part('body', None, (0, 24, 0))
b.part('trunk', 'body', (0, -17, 0), (-5, -5, -11, 10, 11, 12, coat), (-4, -4, 0, 8, 9, 11, coat), (-5.5, -6, -10, 11, 8, 9, rough), (-4.5, -2, 0, 9, 9, 9, rough))
b.part('neck', 'trunk', (0, -2, -10), (-3.5, -7, -4, 7, 9, 7, rough), rot=(34, 0, 0))
b.part('head', 'neck', (0, -6, -1), (-4, -4, -5, 8, 7, 7, coat), (-2, -1, -11, 4, 3, 7, coat), (-1.5, -1.4, -11.4, 3, 2, 1, flat(BLACK[0])), rot=(-30, 0, 0))
b.part('jaw', 'head', (0, 2, -4), (-1.5, 0, -6, 3, 1, 7, coat))
b.paint('head', 0, 'front', 0, 2, ['.EE..EE.', '.Ee..eE.'], {'E': (236, 212, 140), 'e': (255, 246, 210)}, 'Ee')
for side, k in sides:
    b.part(f'ear_{side}', 'head', (3 * k, -3.5, 0), (-1.5, -4, -0.5, 3, 5, 1, coat), rot=(-10, 0, 14 * k))
    for end, z in (('front', -8), ('back', 8)):
        n = f'{end}_{side}'
        b.part(f'leg_{n}', 'trunk', (3.2 * k, 3, z), (-2, -3, -2, 4, 9, 4, coat), (-2.5, -2, -2.5, 5, 6, 5, rough))
        b.part(f'shin_{n}', f'leg_{n}', (0, 6, 0), (-1.5, 0, -1.5, 3, 7, 3, coat), (-2, 6, -3, 4, 2, 5, coat))
b.part('tail', 'trunk', (0, -3, 11), (-1.5, 0, -1, 3, 12, 3, rough), rot=(30, 0, 0))
b.part('tail_tip', 'tail', (0, 11, 0), (-1, 0, -0.5, 2, 9, 2, rough), rot=(14, 0, 0))


def trot(t, a=30):
    out = {}
    for n, f_ in (('front_left', 0), ('back_right', 0.05), ('front_right', 0.5), ('back_left', 0.55)):
        q = 6.283 * (t + f_)
        out |= {f'leg_{n}': (a * math.sin(q), 0, 0), f'shin_{n}': ((36 if 'front' in n else 30) * max(0, math.cos(q)), 0, 0)}
    return out


b.move('IDLE', 5, [(0, {}), (1.3, {'trunk': {'s': (1.02, 1.02, 1)}, 'ear_left': (0, 20, 0), 'tail': (0, 0, 6)}), (2.5, {'trunk': {'s': (1, 1, 1)}, 'head': (0, 10, 0)}), (3.8, {'trunk': {'s': (1.02, 1.02, 1)}, 'ear_right': (0, -20, 0), 'tail': (0, 0, -6), 'head': (0, -8, 0)}), (5, {'trunk': {'s': (1, 1, 1)}, 'head': (0, 0, 0), 'tail': (0, 0, 0), 'ear_left': (0, 0, 0), 'ear_right': (0, 0, 0)})], loop=True)
b.move('MOVE', 1.0, [(i / 8, {**trot(i / 8), 'trunk': {'p': (0, 0.5 * math.sin(math.pi * i / 2), 0)}, 'neck': {'p': (0, -0.5 * math.sin(math.pi * i / 2), 0)}, 'tail': (0, 0, 6 * math.sin(math.pi * i / 4))}) for i in range(9)], loop=True)
sit = {'trunk': {'r': (-34, 0, 0), 'p': (0, -5, 2)}, 'neck': (24, 0, 0), 'leg_front_left': (34, 0, 0), 'leg_front_right': (34, 0, 0), 'leg_back_left': (-46, 0, 0), 'leg_back_right': (-46, 0, 0), 'shin_back_left': (-10, 0, 0), 'shin_back_right': (-10, 0, 0), 'tail': (70, 0, 0)}
b.move('SIT', 6, [(0, sit), (1.6, {'head': (0, 14, 0)}), (3, {**sit, 'head': (0, 16, 4)}), (4.4, {'head': (0, -14, 0), 'ear_left': (0, 24, 0)}), (6, {**sit, 'head': (0, 0, 0), 'ear_left': (0, 0, 0)})], loop=True)
b.move('LOOK', 3, [(0.12, {'ear_left': (-10, 0, -8), 'ear_right': (-10, 0, 8), 'neck': (-14, 0, 0)}), (0.4, {'neck': (-14, 20, 0), 'head': (0, 40, 0)}), (1.3, {'neck': (-14, 22, 0), 'head': (0, 42, 0)}), (1.7, {'neck': (-8, -14, 0), 'head': (0, -34, 6)}), (2.6, {'neck': (-8, -14, 0), 'head': (0, -36, 8)})])
b.move('LEAVE', 2.4, [(0, sit), (0.5, {'trunk': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'neck': (0, 0, 0), 'leg_front_left': (0, 0, 0), 'leg_front_right': (0, 0, 0), 'leg_back_left': (0, 0, 0), 'leg_back_right': (0, 0, 0), 'shin_back_left': (0, 0, 0), 'shin_back_right': (0, 0, 0), 'tail': (0, 0, 0)}), (1.1, {'neck': (6, 40, 0), 'head': (4, 20, 0)}), (1.8, {'neck': (18, 10, 0), 'head': (10, 0, 0), 'tail': (-12, 0, 0)}), (2.4, {})])
b.move('DEATH', 1.3, [(0.4, {'neck': (20, 0, 0), 'leg_front_left': (-40, 0, 0), 'shin_front_left': (80, 0, 0), 'leg_front_right': (-40, 0, 0), 'shin_front_right': (80, 0, 0), 'body': {'r': (12, 0, 0), 'p': (0, -4, 0)}}), (0.9, {'body': {'r': (0, 0, 0), 'p': (0, -10, 0)}, **{f'leg_back_{q}': (-60, 0, 0) for q, _ in sides}, **{f'shin_back_{q}': (70, 0, 0) for q, _ in sides}, 'neck': (44, 0, 0)}), (1.3, {'body': {'r': (0, 0, 0), 'p': (0, -10.5, 0)}, **{f'leg_front_{q}': (-60, 0, 0) for q, _ in sides}, **{f'shin_front_{q}': (30, 0, 0) for q, _ in sides}, **{f'leg_back_{q}': (-60, 0, 0) for q, _ in sides}, **{f'shin_back_{q}': (70, 0, 0) for q, _ in sides}, 'neck': (56, 0, 0), 'head': (-16, 10, 0), 'tail': (30, 0, 0)})], ends=True)

FISH = hexes('9aa3a8 b7bfc2 d0d6d6 e4e8e6 f4f6f2')
f = Sculpt('PaleFish', 'binah/pale_fish', seed=210, note='Skin where the eye would be.')
fin = cloth(FISH, folds=0.5, torn=2, base=3)
f.part('body', None, (0, 20, 0))
f.part('trunk', 'body', (0, 0, 0), (-1.5, -2.5, -4, 3, 5, 6, skin(FISH, veins=[(196, 170, 172)], base=3)), (-1, -1.5, -6, 2, 3, 2, skin(FISH, base=3)))
f.part('back_', 'trunk', (0, 0, 2), (-1, -2, 0, 2, 4, 5, skin(FISH, veins=[(196, 170, 172)], base=3)))
f.part('tail', 'back_', (0, 0, 5), (0, -4, 0, 0.2, 8, 7, fin))
f.part('sail', 'trunk', (0, -2.5, -2), (0, -4, 0, 0.2, 4, 7, fin))
for side, k in sides: f.part(f'fin_{side}', 'trunk', (1.5 * k, 1, -2), (0 if k > 0 else -6, 0, 0, 6, 0.2, 5, fin), rot=(0, 0, 24 * k))
sw = lambda t, a=16: {'trunk': (0, -a * 0.5 * math.sin(6.283 * t), 0), 'back_': (0, a * math.sin(6.283 * t - 0.9), 0), 'tail': (0, a * 1.5 * math.sin(6.283 * t - 1.7), 0), 'fin_left': (0, 0, 12 * math.sin(6.283 * t)), 'fin_right': (0, 0, -12 * math.sin(6.283 * t))}
f.move('SWIM', 1.6, [(1.6 * i / 8, sw(i / 8)) for i in range(9)], loop=True)
f.move('DART', 0.7, [(0, sw(0)), (0.1, {'trunk': (0, 40, 0), 'back_': (0, 40, 0), 'tail': (0, 30, 0)}), (0.2, {'trunk': (0, -20, 0), 'back_': (0, -30, 0), 'tail': (0, -40, 0)}), (0.32, {'trunk': (0, 12, 0), 'back_': (0, 24, 0), 'tail': (0, 34, 0)}), (0.45, {'trunk': (0, -6, 0), 'back_': (0, -14, 0), 'tail': (0, -20, 0)}), (0.7, sw(0))])
f.move('FLOP', 0.7, [(0, {'body': {'r': (0, 0, 90), 'p': (0, -2.4, 0)}}), (0.18, {'body': {'r': (0, 0, 90), 'p': (0, 1, 0)}, 'back_': (0, 40, 0), 'tail': (0, 30, 0), 'trunk': (0, -20, 0)}), (0.35, {'body': {'r': (0, 0, 90), 'p': (0, -2.4, 0)}, 'back_': (0, -20, 0), 'tail': (0, -20, 0), 'trunk': (0, 10, 0)}), (0.7, {'body': {'r': (0, 0, 90), 'p': (0, -2.4, 0)}, 'back_': (0, 0, 0), 'tail': (0, 0, 0), 'trunk': (0, 0, 0)})], loop=True)

for q in (l, o, g, w, c, k_, b): q.settle(but=('BURIED', 'RISE', 'SINK', 'DEATH') if q is l else ('FLY', 'LIFT', 'TAKE_OFF'), stick=('SIT', 'DEATH', 'TIP', 'MEND', 'LOOK') if q in (b, w) else ('DEATH',) if q in (c, k_, o, g) else ())
MADE = [l, o, g, w, hart, gold, c, k_, b, f]
