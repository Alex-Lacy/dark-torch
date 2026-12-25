"""Binah's sin-eater, and the harmless and half-harmless ones of Yesod's high islands."""
from sculpt import *

sides = (('left', 1), ('right', -1))
SKIN = hexes('4a3f3b 6b5a52 8a766a a9948a c4b1a3')
RAG = hexes('17181d 23252c 32353e 454953 5b606b 747a85')
SACK = hexes('2f2820 473c2f 625340 7e6c54 9b886d')
CRUST = hexes('5a3a1c 87592b b4803f d8aa66')

# ==== The sin-eater, bent under everybody else's ====
s = Sculpt('SinEater', 'binah/sin_eater', seed=221, note='It eats the bread left on graves.')
rag, sack, skin_ = cloth(RAG, folds=1), cloth(SACK, folds=0.8), skin(SKIN)
s.part('body', None, (0, 24, 0))
s.part('skirt', 'body', (0, -13, 0), (-6, 0, -5, 12, 12, 10, cloth(RAG, folds=1.4, torn=3)), (-5, -1, -4, 10, 3, 8, rag))
for q, k in sides: s.part(f'foot_{q}', 'body', (3 * k, 0, -2), (-2, -2, -5, 4, 2, 6, skin(SKIN, base=1.4)))
s.part('trunk', 'skirt', (0, 0, 1), (-6, -11, -4, 12, 12, 8, rag), (-7, -12, -3, 14, 5, 8, rag), (-6.4, -2, -4.4, 13, 2, 9, wood(hexes('3a2a1c 57402a 745738'))), rot=(48, 0, 0))
# What it has eaten, and carries.
s.part('hump', 'trunk', (0, -9, 4), *ball((0, 0, 1), 17, 13, 11, 5, sack), (-7, -1, -4, 14, 1, 12, flat((40, 30, 22))), rot=(-14, 0, 0))
for i, (x, y, z, r) in enumerate(((-6, -5, 4, 20), (5, -6, 2, -26), (1, -8, 5, 4))):
    s.part(f'tag_{i}', 'hump', (x, y, z), (-1, 0, -0.5, 2, 4, 1, horn(hexes('8f8570 b5ab93 d9d0b9'))), rot=(0, 0, r))
s.part('sins', 'hump', (0, -6, 0), (-3, -4, -3, 6, 4, 6, ember(skin(hexes('150b16 2a1329 451d3d 632c4f')), hexes('7d2a5a c0477e f08db0'), much=0.2)), (-6, -2, -1, 4, 3, 4, skin(hexes('150b16 2a1329 451d3d 632c4f'))), (2, -2, 1, 5, 3, 4, skin(hexes('150b16 2a1329 451d3d 632c4f'))), (-1, -6, 0, 2, 2, 2, skin(hexes('150b16 2a1329 451d3d 632c4f'))))
s.part('neck', 'trunk', (0, -11, -1), (-2, -4, -2, 4, 5, 4, skin_), rot=(-16, 0, 0))
s.part('head', 'neck', (0, -4, -0.5), (-3.5, -7, -5, 7, 8, 7, skin_), (-4, -8, -5.5, 8, 3, 8, cloth(SACK, base=2.4)), (-3.8, -5, 1, 8, 6, 2, cloth(SACK, base=2)), (-1, -4, -6.5, 2, 3, 2, skin(SKIN, base=3)), rot=(-30, 0, 0))
s.part('jaw', 'head', (0, 0, -1), (-2.5, 0, -4, 5, 2, 5, skin(SKIN, base=2)))
s.paint('head', 0, 'front', 0, 3, ['bb...bb', '.e...e.', 'dd...dd'], {'b': SKIN[0], 'e': (214, 204, 176), 'd': SKIN[1]})
for q, k in sides:
    s.part(f'arm_{q}', 'trunk', (7 * k, -9, -1), (-2, -1, -2, 4, 11, 4, rag), rot=(-58, 0, -6 * k))
    s.part(f'fore_{q}', f'arm_{q}', (0, 9, 0), (-1.5, 0, -1.5, 3, 9, 3, skin_), (-2, -1, -2, 4, 5, 4, cloth(RAG, torn=2)), rot=(-22, 0, 0))
    s.part(f'hand_{q}', f'fore_{q}', (0, 9, 0), (-1.5, -0.5, -1.5, 3, 3, 3, skin_), *[(-1.5 + i, 2.5, -1.5 + (i % 2), 1, 3, 1, skin(SKIN, base=1.6)) for i in range(3)])
s.part('loaf', 'hand_right', (-1, 3, -1), (-2.5, -1.5, -3.5, 5, 4, 7, horn(CRUST, along='z')))
s.move('IDLE', 5, [(0, {}), (1.2, {'trunk': (4, 6, 0), 'head': (8, 14, 0), 'arm_right': (-14, 0, 6), 'fore_right': (-10, 0, 0)}), (2.1, {'hand_right': (0, 0, 14), 'arm_right': (4, 0, 0)}), (2.9, {'trunk': (4, -6, 0), 'head': (8, -16, 0), 'arm_left': (-14, 0, -6), 'fore_left': (-10, 0, 0), 'arm_right': (0, 0, 0), 'fore_right': (0, 0, 0)}), (4, {'hump': (2, 0, 2), 'trunk': (0, 0, 0)}), (5, {n: (0, 0, 0) for n in ('trunk', 'head', 'arm_left', 'fore_left', 'arm_right', 'fore_right', 'hump', 'hand_right')})], loop=True)
s.move('MOVE', 1.4, [(1.4 * i / 8, {'foot_left': {'p': (0, max(0, 2 * math.sin(math.pi * i / 4)), -3 * math.cos(math.pi * i / 4))}, 'foot_right': {'p': (0, max(0, -2 * math.sin(math.pi * i / 4)), 3 * math.cos(math.pi * i / 4))}, 'body': (0, 0, 3 * math.sin(math.pi * i / 4)), 'hump': (0, 0, -5 * math.sin(math.pi * i / 4 - 0.6)), 'arm_left': (10 * math.sin(math.pi * i / 4), 0, 0), 'arm_right': (-10 * math.sin(math.pi * i / 4), 0, 0), 'skirt': (0, 4 * math.sin(math.pi * i / 4), 0)}) for i in range(9)], loop=True)
hold = {'arm_left': (-26, 26, 0), 'arm_right': (-26, -26, 0), 'fore_left': (-60, 0, 0), 'fore_right': (-60, 0, 0), 'loaf': {'s': (1, 1, 1)}}
s.move('EAT', 2.8, [(0, {'loaf': {'s': (1, 1, 1)}}), (0.5, {**hold, 'head': (0, 0, 0)}), (0.8, {'head': (18, 0, 0), 'jaw': (24, 0, 0)}), (0.95, {'jaw': (0, 0, 0), 'loaf': {'s': (0.8, 1, 0.7)}}), (1.3, {'jaw': (22, 0, 0)}), (1.45, {'jaw': (0, 0, 0), 'loaf': {'s': (0.6, 0.8, 0.5)}}), (1.8, {'jaw': (22, 0, 0)}), (1.95, {'jaw': (0, 0, 0), 'loaf': {'s': (0.01, 0.01, 0.01)}, **{k: v for k, v in hold.items() if k != 'loaf'}}), (2.4, {'head': (-8, 0, 0), 'hump': {'s': (1.05, 1.05, 1.05)}}), (2.8, {'hump': {'s': (1, 1, 1)}, 'loaf': {'s': (0.01, 0.01, 0.01)}})])
s.move('TAKE', 2.4, [(0.6, {'trunk': (-24, 0, 0), 'arm_right': (-54, 0, 10), 'fore_right': (-20, 0, 0), 'head': (-10, 0, 0)}), (1.0, {'trunk': (-26, 0, 0), 'arm_right': (-58, 0, 10), 'hand_right': (-30, 0, 0)}), (1.12, {'trunk': (14, 0, 0), 'arm_right': (10, 0, -30), 'fore_right': (-70, 0, 0), 'head': (30, 0, 0), 'hump': {'s': (1.12, 1.12, 1.12), 'r': (-10, 0, 0)}, 'jaw': (30, 0, 0)}), (1.35, {'trunk': (10, 0, 4), 'hump': {'s': (0.96, 0.96, 0.96), 'r': (4, 0, 0)}}), (1.55, {'trunk': (12, 0, -4), 'hump': {'s': (1.05, 1.05, 1.05), 'r': (0, 0, 0)}, 'jaw': (10, 0, 0)}), (2.0, {'trunk': (4, 0, 0), 'hump': {'s': (1, 1, 1)}, 'jaw': (0, 0, 0)})])
s.move('DEATH', 1.4, [(0.4, {'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'trunk': (30, 0, 0), 'arm_left': (-20, 0, 20), 'arm_right': (-20, 0, -20)}), (0.7, {'skirt': {'p': (0, -8, 0), 's': (1.15, 0.45, 1.15)}, 'trunk': (32, 0, 0), 'hump': (30, 0, 0)}), (1.0, {'hump': {'r': (60, 0, 20), 'p': (3, -2, -2)}, 'trunk': (36, 0, 0)}), (1.4, {'skirt': {'p': (0, -10, 0), 's': (1.2, 0.25, 1.2)}, 'hump': {'r': (64, 0, 24), 'p': (3, -3, -2)}, 'head': (34, 20, 0), 'trunk': (38, 0, 0), 'arm_left': (-30, 0, -20), 'arm_right': (-30, 0, 20)})], ends=True)
for n, *_, tr in s.moves:
    if n != 'EAT': tr[('loaf', 's')] = [(0.0, .01, .01, .01)]

# ==== The flock that is an army from far off ====
WOOL = hexes('6f7178 90939a b0b3b8 cdcfd2 e6e7e6')
FACE = hexes('1d1b1d 2e2b2c 443f3f')
STRAW = hexes('6a5a34 8f7a48 b59d62 d6c184')
TIN = hexes('3d444b 5c666e 808b92 a9b3b8 d5dcdd')
m = Sculpt('MillSheep', 'yesod/mill_sheep', seed=222, note='From forty blocks it is a line of soldiers.')
wool = lambda p: pick(WOOL, 2.4 + 1.5 * p.noise(p.X, p.Y, p.Z, 2.4) + p.light * 0.9)
stalk = horn(STRAW, along='y')
m.part('body', None, (0, 24, 0))
m.part('trunk', 'body', (0, -13, 0), *ball((0, -2, 0), 13, 13, 18, 5, wool))
m.part('neck', 'trunk', (0, -4, -8), (-3, -6, -4, 6, 8, 6, wool), rot=(20, 0, 0))
m.part('head', 'neck', (0, -5, -3), (-2.5, -3, -6, 5, 5, 7, skin(FACE)), (-3, -5, -3, 6, 3, 5, wool), (-2, -0.4, -7, 4, 2.4, 2, skin(FACE, base=2)), rot=(-20, 0, 0))
m.part('jaw', 'head', (0, 2, -2), (-1.5, 0, -4.4, 3, 1, 5, skin(FACE, base=1)))
for q in ('left', 'right'): m.paint('head', 0, q, 2, 1, ['yk'] if q == 'left' else ['ky'], {'y': (206, 180, 96), 'k': (12, 10, 10)})
# A barber's basin, stuck there.
m.part('basin', 'head', (0, -4.6, -0.5), (-4, -2, -4, 8, 2, 8, metal(TIN)), (-3, -5, -3, 6, 3, 6, metal(TIN)), (-0.5, -8, -0.5, 1, 3, 1, metal(TIN)), rot=(-8, 0, 9))
for q, k in sides:
    m.part(f'ear_{q}', 'head', (2.5 * k, -1.5, -1), (0 if k > 0 else -4, -1, -0.5, 4, 2, 1, skin(FACE)), rot=(0, 0, 18 * k))
    for end, z in (('front', -6), ('back', 6)):
        n = f'{end}_{q}'
        m.part(f'leg_{n}', 'body', (3.2 * k, -9, z), (-1.5, 0, -1.5, 3, 9, 3, skin(FACE)), (-2, -2, -2, 4, 5, 4, wool), (-1.6, 7.4, -1.8, 3, 2, 3, flat((14, 12, 14))))
m.part('spear', 'trunk', (3, -7, 1), (-0.5, -27, -0.5, 1, 29, 1, stalk), (-1, -30, -0.5, 2, 4, 1, horn(STRAW, base=3)), rot=(-4, 0, 7))
m.part('spear_b', 'trunk', (-3, -7, 4), (-0.5, -21, -0.5, 1, 23, 1, stalk), (-1, -23, -0.5, 2, 3, 1, horn(STRAW, base=3)), rot=(8, 0, -9))
m.part('lath', 'trunk', (-1, -7, -3), (-0.5, -25, -0.5, 1, 27, 1, wood(STRAW)), (-3, -21, -0.4, 6, 1, 1, wood(STRAW)), rot=(3, 0, 1))
m.part('sail', 'lath', (0, -24, 0), (0, 0, 0.2, 10, 11, 0.2, cloth(hexes('5f3f3c 7e5450 9d6d66 b98b80'), torn=4, folds=1.2)), rot=(0, 24, 0))
rattle = lambda t, a: {'spear': (a * math.sin(t), 0, a * math.cos(t)), 'spear_b': (-a * math.cos(t), 0, a * math.sin(t)), 'lath': (a * math.sin(t + 1), 0, 0), 'sail': (0, 4 * a * math.sin(t - 1), 0), 'basin': (a * math.sin(t + 2), 0, a * math.cos(t + 2))}


def step(t, a):
    return {f'leg_{n}': (a * math.sin(6.283 * (t + f)), 0, 0) for n, f in (('front_left', 0), ('back_right', 0.05), ('front_right', 0.5), ('back_left', 0.55))}


m.move('IDLE', 5, [(0, rattle(0, 0.6)), *[(0.4 + i * 0.3, {'jaw': (0 if i % 2 else 12, 8 if i % 4 < 2 else -8, 0)}) for i in range(9)], (2.5, {**rattle(3.1, 0.8), 'ear_left': (0, 0, 20)}), (2.8, {'ear_left': (0, 0, 0)}), (3.6, {'head': (0, 14, 0)}), (5, {**rattle(6.283, 0.6), 'head': (0, 0, 0), 'jaw': (0, 0, 0)})], loop=True)
m.move('GRAZE', 3, [(0.6, {'neck': (66, 0, 0), 'head': (-20, 0, 0)}), *[(0.9 + i * 0.2, {'head': (-20 + (8 if i % 2 else 0), 0, 0), 'jaw': (0 if i % 2 else 14, 0, 0)}) for i in range(7)], (2.4, {'neck': (62, 0, 0), 'jaw': (0, 0, 0)})])
m.move('MOVE', 1.0, [(i / 8, {**step(i / 8, 26), **rattle(math.pi * i / 2, 1.6), 'trunk': {'p': (0, 0.4 * math.sin(math.pi * i / 2), 0)}, 'neck': (3 * math.sin(math.pi * i / 2), 0, 0)}) for i in range(9)], loop=True)
m.move('BOLT', 0.5, [(0.5 * i / 8, {**step(i / 8, 44), **rattle(math.pi * i / 2, 6), 'body': {'r': (5 * math.sin(math.pi * i / 4), 0, 0), 'p': (0, 1.5 * abs(math.sin(math.pi * i / 4)), 0)}, 'neck': (-16, 0, 0)}) for i in range(9)], loop=True)
m.move('DEATH', 1.2, [(0.3, {'leg_front_left': (-40, 0, 0), 'leg_front_right': (-50, 0, 0), 'body': {'r': (0, 0, 40), 'p': (0, 0, 0)}}), (0.55, {'body': {'r': (0, 0, 86), 'p': (0, 5, 0)}, 'neck': (30, 0, 0)}), (0.8, {'basin': {'r': (0, 0, 60), 'p': (0, 1, 0)}, 'spear': (0, 0, 30), 'spear_b': (0, 0, 24), 'lath': (0, 0, 20)}), (1.2, {'body': {'r': (0, 0, 88), 'p': (0, 5, 0)}, 'basin': {'r': (0, 0, 80), 'p': (0, 2, 0)}, 'neck': (36, 0, 0)})], ends=True)

# ==== The moon-dog ====
SILVER = hexes('2c3344 46506a 6a7690 94a0b6 bfc9d8 e4eaf2')
HALO = [(150, 180, 230), (206, 226, 252), (246, 250, 255)]
d = Sculpt('MoonDog', 'yesod/moon_dog', seed=223, note='Bold when the Moon is full.')
coat = fur(SILVER, shag=0.8)
d.part('body', None, (0, 24, 0))
d.part('trunk', 'body', (0, -15, 0), (-3, -4, -8, 6, 9, 8, coat), (-2.5, -4, 0, 5, 6, 9, coat), (-2, -5, -7, 4, 2, 15, coat))
d.part('neck', 'trunk', (0, -2, -7), (-2, -6, -2, 4, 8, 4, coat), rot=(30, 0, 0))
d.part('head', 'neck', (0, -5, -0.5), (-2.5, -3, -3, 5, 5, 5, coat), (-1.5, -1, -8, 3, 2, 5, coat), (-1, -1.4, -8.4, 2, 1.4, 1, flat((20, 22, 34))), rot=(-30, 0, 0))
d.part('jaw', 'head', (0, 1, -3), (-1, 0, -4.6, 2, 1, 5, coat))
d.paint('head', 0, 'front', 0, 1, ['Y...Y'], {'Y': HALO[2]}, 'Y')
# The ring, of hairs that stand out all round, brightest at two places.
N = 12
for i in range(N):
    a = 360 * i / N
    hot = i in (3, 9)
    d.part(f'ray_{i}', 'neck', (0, -3, 1), (-1.5, -9 - (i % 2), 0, 3, 7 + (i % 2), 1, lambda p, hot=hot: None if p.y == 0 and p.x != 1 else ((HALO[1 if hot else 0]), hot or p.y < 2) if p.y < 3 else SILVER[4 if hot else 3]), rot=(6, 0, a))
for q, k in sides:
    d.part(f'ear_{q}', 'head', (1.8 * k, -2.6, 0.5), (-1, -5, -0.5, 2, 5, 1, coat), rot=(-8, 0, 12 * k))
    for end, z in (('front', -6), ('back', 7)):
        n = f'{end}_{q}'
        d.part(f'leg_{n}', 'trunk', (2 * k, 2, z), (-1.5, -2, -1.5 if end == 'front' else -2, 3, 8, 3 if end == 'front' else 4, coat))
        d.part(f'shin_{n}', f'leg_{n}', (0, 6, 0), (-1, 0, -1, 2, 7, 2, coat), (-1.5, 6, -2, 3, 1, 3, coat))
d.part('tail', 'trunk', (0, -3, 9), (-1, 0, -1, 2, 7, 2, coat), rot=(40, 0, 0))
d.part('tail_tip', 'tail', (0, 6, 0), (-1.5, 0, -1.5, 3, 7, 3, fur(SILVER, shag=1.4, ragged=3, base=4)), rot=(20, 0, 0))
ruff = lambda s_: {f'ray_{i}': {'s': (1, s_, 1)} for i in range(N)}


def lope(t, a=30):
    out = {}
    for n, f in (('front_left', 0), ('back_right', 0.05), ('front_right', 0.5), ('back_left', 0.55)):
        q = 6.283 * (t + f)
        out |= {f'leg_{n}': (a * math.sin(q), 0, 0), f'shin_{n}': ((40 if 'front' in n else 30) * max(0, math.cos(q)), 0, 0)}
    return out


d.move('IDLE', 4, [(0, ruff(1)), (0.8, {'ear_left': (0, 30, 0), 'head': (0, 20, 0)}), (1.6, {'ear_right': (0, -30, 0), 'head': (0, 24, 12)}), (2.0, {**ruff(0.92), 'tail': (0, 0, 12)}), (2.6, {'head': (0, -22, 0), 'ear_left': (0, 0, 0)}), (3.2, {'tail': (0, 0, -12)}), (4, {**ruff(1), 'head': (0, 0, 0), 'ear_right': (0, 0, 0), 'tail': (0, 0, 0)})], loop=True)
d.move('MOVE', 0.8, [(0.8 * i / 8, {**lope(i / 8), 'trunk': {'p': (0, 0.6 * math.sin(math.pi * i / 2), 0)}, 'tail': (0, 0, 8 * math.sin(math.pi * i / 4))}) for i in range(9)], loop=True)
gather = {'leg_front_left': (40, 0, 0), 'leg_front_right': (34, 0, 0), 'leg_back_left': (-44, 0, 0), 'leg_back_right': (-38, 0, 0), 'shin_front_left': (10, 0, 0), 'shin_front_right': (10, 0, 0), 'body': {'p': (0, 0, 0), 'r': (4, 0, 0)}, 'neck': (24, 0, 0), 'tail': (30, 0, 0)}
reach = {'leg_front_left': (-62, 0, 0), 'leg_front_right': (-54, 0, 0), 'leg_back_left': (56, 0, 0), 'leg_back_right': (50, 0, 0), 'shin_front_left': (0, 0, 0), 'shin_front_right': (0, 0, 0), 'body': {'p': (0, 4, 0), 'r': (-5, 0, 0)}, 'neck': (40, 0, 0), 'tail': (50, 0, 0)}
d.move('RUN', 0.5, [(0, gather), (0.22, reach), (0.36, {**reach, 'body': {'p': (0, 1.4, 0), 'r': (3, 0, 0)}}), (0.5, gather)], loop=True)
d.move('HOWL', 3, [(0, ruff(1)), (0.5, {'neck': (20, 0, 0), 'head': (10, 0, 0), **ruff(0.7)}), (1.0, {'neck': (-34, 0, 0), 'head': (-52, 0, 0), 'jaw': (24, 0, 0), **ruff(1.35), 'trunk': (-6, 0, 0)}), (1.5, {'head': (-56, 6, 0), 'jaw': (20, 0, 0), **ruff(1.25)}), (2.0, {'head': (-52, -6, 0), 'jaw': (26, 0, 0), **ruff(1.4)}), (2.5, {'jaw': (0, 0, 0), 'head': (-20, 0, 0)}), (3, ruff(1))])
d.move('BITE', 0.8, [(0.18, {'body': {'p': (0, -2, 3), 'r': (8, 0, 0)}, 'neck': (-14, 0, 0), 'jaw': (10, 0, 0)}), (0.27, {'body': {'p': (0, 4, -4), 'r': (-14, 0, 0)}, 'jaw': (40, 0, 0), 'neck': (24, 0, 0), 'leg_front_left': (-50, 0, 0), 'leg_front_right': (-50, 0, 0), 'leg_back_left': (40, 0, 0), 'leg_back_right': (40, 0, 0)}), (0.34, {'jaw': (0, 0, 0), 'neck': (36, 0, 0), 'head': (10, 0, 0)}), (0.55, {'body': {'p': (0, 0, -1), 'r': (4, 0, 0)}, 'leg_front_left': (0, 0, 0), 'leg_front_right': (0, 0, 0), 'leg_back_left': (0, 0, 0), 'leg_back_right': (0, 0, 0)})])
low = {'body': {'p': (0, -3, 0)}, 'trunk': (10, 0, 0), 'leg_front_left': (-44, 0, 0), 'leg_front_right': (-40, 0, 0), 'shin_front_left': (50, 0, 0), 'shin_front_right': (50, 0, 0), 'leg_back_left': (-24, 0, 0), 'leg_back_right': (-24, 0, 0), 'shin_back_left': (30, 0, 0), 'shin_back_right': (30, 0, 0), 'neck': (30, 0, 0), 'ear_left': (-60, 0, 0), 'ear_right': (-60, 0, 0), 'tail': (-30, 0, 0), 'tail_tip': (-40, 0, 0)}
d.move('COWER', 3, [(0, {**low, **ruff(0.45), 'head': (-10, 0, 0)}), (0.7, {'body': {'p': (0, -3, -1.5)}, 'head': (-20, 10, 0)}), (1.0, {'body': {'p': (0, -3.4, 0.6)}, 'head': (4, -8, 0)}), (2.0, {'head': (-16, 0, 0), 'body': {'p': (0, -3, 0)}}), (3, {**low, **ruff(0.45), 'head': (-10, 0, 0)})], loop=True)
sit = {'trunk': {'r': (-36, 0, 0), 'p': (0, -5, 1)}, 'neck': (28, 0, 0), 'leg_front_left': (36, 0, 0), 'leg_front_right': (36, 0, 0), 'leg_back_left': (-44, 0, 0), 'leg_back_right': (-44, 0, 0), 'tail': (66, 0, 0)}
d.move('SIT', 5, [(0, {**sit, **ruff(1)}), (1, {'head': (0, 0, 18), 'ear_left': (0, 0, 20)}), (2.2, {'head': (0, 14, 16)}), (2.6, {'tail': (66, 0, 26)}), (2.9, {'tail': (66, 0, -26)}), (3.2, {'tail': (66, 0, 20), 'head': (0, -12, 0)}), (5, {**sit, **ruff(1), 'head': (0, 0, 0), 'ear_left': (0, 0, 0)})], loop=True)
d.move('DEATH', 1.2, [(0, ruff(1)), (0.35, {**low, 'head': (0, 0, 0)}), (0.8, {'body': {'p': (0, -5, 0), 'r': (0, 0, 60)}, **ruff(0.4)}), (1.2, {'body': {'p': (0, 0, 0), 'r': (0, 0, 88)}, 'neck': (70, 0, 0), 'head': (30, 0, 0), 'leg_front_left': (-60, 0, 0), 'leg_front_right': (-60, 0, 0), 'leg_back_left': (-70, 0, 0), 'leg_back_right': (-70, 0, 0), 'shin_back_left': (90, 0, 0), 'shin_back_right': (90, 0, 0), 'shin_front_left': (90, 0, 0), 'shin_front_right': (90, 0, 0), 'tail': (-70, 0, 0), **ruff(0.2)})], ends=True)

# ==== The enchanter: nothing on him matches, and nothing on him was his ====
MOSS = hexes('2b3326 414c36 5a684a 798a62')
BARK = hexes('2a211b 41342a 5b4a3b 78644f')
PLUM = hexes('2a1b33 40294d 5b3b69 7a5589 9c78a8')
FLESH = hexes('6f5a55 957c72 b89d8f d8c0b0')
e = Sculpt('Enchanter', 'yesod/enchanter', seed=224, note='He is no longer sure which parts were his.')
e.part('body', None, (0, 24, 0))
e.part('hips', 'body', (0, -17, 0), (-4, -2, -2.5, 8, 5, 5, cloth(PLUM)))
# One leg is a man's in a stocking, and the other is a table's.
e.part('leg_left', 'hips', (2.5, 2, 0), (-1.5, 0, -1.5, 3, 8, 3, cloth(hexes('7e2f35 a54a49 c97064')))); e.part('shin_left', 'leg_left', (0, 8, 0), (-1.2, 0, -1.2, 2.4, 6, 2.4, cloth(hexes('b9b1a0 d5cebd ece7da'))), (-1.6, 5, -4, 3, 2, 6, skin(hexes('17130f 2a231b 40372b'))))
e.part('leg_right', 'hips', (-2.5, 2, 0), (-1.5, 0, -1.5, 3, 7, 3, wood(BARK))); e.part('shin_right', 'leg_right', (0, 7, 0), (-1, 0, -1, 2, 6, 2, wood(BARK, base=2.6)), (-1.6, 1, -1.6, 3, 1, 3, wood(BARK)), (-2, 6, -2, 4, 2, 4, metal(hexes('6a4d1c 94702c c49a48'))))
e.part('trunk', 'hips', (0, -2, 0), (-4.5, -12, -3, 9, 12, 6, cloth(PLUM, folds=1.2)), (-5, -12.4, -3.4, 5, 9, 7, cloth(MOSS)), *[(0.6, -10 + i * 3, -3.7, 1, 1, 1, metal(hexes('8d6b28 c79f49 f0d28a'))) for i in range(4)])
e.part('tails', 'trunk', (0, -0.5, 2), (-4.5, 0, 0, 4, 11, 1, cloth(PLUM, torn=2)), (0.5, 0, 0, 4, 9, 1, cloth(MOSS, torn=2)), rot=(10, 0, 0))
e.part('ruff', 'trunk', (0, -12, 0), (-5, -1.6, -4, 10, 2, 8, cloth(hexes('a8a79f c9c8c0 e6e5de f6f5f0'), folds=2)))
e.part('head', 'ruff', (0, -1, 0), (-3, -8, -3, 6, 8, 6, skin(FLESH)), (-0.6, -4.6, -5.6, 1.2, 1.4, 3, skin(FLESH, base=3)), (-3.4, -8.4, -1, 7, 5, 4.4, fur(hexes('3a2f28 57473a 75624f')) ))
e.part('jaw', 'head', (0, -1, -1), (-2, 0, -2.2, 4, 1.4, 3, skin(FLESH)))
# Two eyes from two faces.
e.paint('head', 0, 'front', 0, 3, ['bb..bb', 'wgw.yw', '.....d'], {'b': (58, 44, 36), 'w': (240, 236, 224), 'g': (54, 122, 84), 'y': (150, 92, 24), 'd': FLESH[0]})
e.part('ear_left', 'head', (3, -4.5, 0), (0, -5, -1, 1, 6, 2, fur(hexes('5d5247 84776a ab9d8e')), ), rot=(0, 0, 24)); e.part('ear_right', 'head', (-3, -4, 0), (-1, -1.5, -1, 1, 3, 2, skin(FLESH)))
e.part('hat', 'head', (0.5, -8, 0), (-3.5, -1, -3.5, 7, 1.4, 7, cloth(MOSS)), (-2, -4, -2, 4, 3, 4, cloth(PLUM)), (1.6, -7, 0, 1, 5, 1, feathers(hexes('6f1f26 a03a3a cf6a57'), w=1, h=2)), rot=(-6, 0, 14))
e.part('arm_left', 'trunk', (5, -10.5, 0), (-1, -1.5, -1.8, 3.4, 8, 3.6, cloth(PLUM))); e.part('fore_left', 'arm_left', (0.6, 6.5, 0), (-1.2, 0, -1.2, 2.4, 7, 2.4, wood(MOSS, base=1.6)), (-1.6, 0, -1.6, 3.2, 2, 3.2, cloth(hexes('a8a79f c9c8c0 e6e5de'))))
e.part('hand_left', 'fore_left', (0, 7, 0), (-1, 0, -1, 2, 2, 2, wood(BARK)), *[(-1.4 + i, 1.6, -0.6 + (i % 2) * 0.8, 0.8, 4.4 - (i % 2), 0.8, wood(BARK, base=2)) for i in range(4)])
e.part('arm_right', 'trunk', (-5, -10.5, 0), (-2.4, -1.5, -1.8, 3.4, 7, 3.6, cloth(hexes('7a5b22 a37c33 c9a04e')))); e.part('fore_right', 'arm_right', (-0.6, 5.5, 0), (-1.4, 0, -1.4, 2.8, 7, 2.8, cloth(hexes('7a5b22 a37c33 c9a04e'))), (-1.8, 5, -1.8, 3.6, 2, 3.6, cloth(hexes('a8a79f c9c8c0 e6e5de'))))
e.part('hand_right', 'fore_right', (0, 7, 0), (-1.4, 0, -1, 2.8, 3, 2, skin(FLESH)), *[(-1.4 + i, 2.6, -0.5, 0.8, 2.4, 0.9, skin(FLESH, base=2.4)) for i in range(3)])
e.part('one', 'hand_left', (0, 6, 0), (-2, -2, -2, 4, 4, 4, stone(hexes('8b94a6 adb5c4 d0d6e0'), rough=1))); e.part('two', 'hand_right', (0, 5, 0), (-2, -2, -2, 4, 4, 4, wood(BARK)))
post = {'arm_left': (0, 0, -168), 'fore_left': (0, 0, 12), 'arm_right': (0, 0, 150), 'fore_right': (0, 0, 24), 'leg_left': (0, 0, 6), 'leg_right': (0, 0, -6), 'head': (-10, 0, 0)}
e.move('IDLE', 6, [(0, post), (2.2, {**post, 'head': (-10, 6, 4)}), (2.4, {'head': (6, 40, 0), 'arm_right': (0, 0, 120)}), (3.0, {'head': (6, 44, 0)}), (3.2, post), (4.6, {'trunk': (0, 0, 3), 'arm_left': (0, 0, -160)}), (6, {**post, 'trunk': (0, 0, 0)})], loop=True)
tip = lambda t: {'leg_left': (-40 * math.sin(6.283 * t), 0, 0), 'leg_right': (40 * math.sin(6.283 * t), 0, 0), 'shin_left': (50 * max(0, math.cos(6.283 * t)), 0, 0), 'shin_right': (50 * max(0, -math.cos(6.283 * t)), 0, 0), 'trunk': (14, 8 * math.sin(6.283 * t), 0), 'arm_left': (-60, 0, -20), 'fore_left': (-70, 0, 0), 'arm_right': (-60, 0, 20), 'fore_right': (-70, 0, 0), 'hand_left': (30, 0, 0), 'hand_right': (30, 0, 0), 'head': (-6, 30 * math.sin(6.283 * t), 0), 'body': {'p': (0, 1.2 * abs(math.sin(6.283 * t)), 0)}}
e.move('MOVE', 1.1, [(1.1 * i / 8, tip(i / 8)) for i in range(9)], loop=True)
out_ = {'arm_left': (-80, 0, -34), 'arm_right': (-80, 0, 34), 'fore_left': (-10, 0, 0), 'fore_right': (-10, 0, 0), 'trunk': (12, 0, 0), 'head': (4, 0, 0)}
cross = {'arm_left': (-88, 0, 44), 'arm_right': (-72, 0, -44), 'trunk': (6, 0, 0)}
none = {'one': {'s': (0.01, 0.01, 0.01)}, 'two': {'s': (0.01, 0.01, 0.01)}}
e.move('SWAP', 1.6, [(0, none), (0.35, {**out_, 'one': {'s': (1, 1, 1)}, 'two': {'s': (1, 1, 1)}}), (0.6, {**out_, 'arm_left': (-84, 0, -44), 'arm_right': (-84, 0, 44)}), (0.72, cross), (0.84, {**cross, 'head': (4, 0, 10)}), (0.96, {**out_, 'head': (0, 0, -12), 'one': {'s': (1, 1, 1)}, 'two': {'s': (1, 1, 1)}}), (1.15, none), (1.3, {'arm_left': (-20, 0, -50), 'arm_right': (-20, 0, 50), 'head': (-10, 0, 0)}), (1.6, none)])
e.move('CAUGHT', 2.2, [(0, out_), (0.1, {'body': {'p': (0, 3, 0)}, 'arm_left': (-170, 0, -20), 'arm_right': (-170, 0, 20), 'head': (-16, 0, 0), 'jaw': (30, 0, 0), 'hat': {'p': (0, 4, 0)}}), (0.3, {'body': {'p': (0, 0, 0)}, 'hat': {'p': (0, 0, 0)}}), (0.7, {'arm_left': (-160, 0, -26), 'arm_right': (-160, 0, 26), 'head': (-8, 26, 0)}), (1.1, {'head': (-8, -26, 0)}), (1.5, {'arm_left': (-40, 0, -14), 'arm_right': (-40, 0, 14), 'head': (24, 0, 8), 'jaw': (0, 0, 0), 'trunk': (16, 0, 0)}), (2.2, {'head': (26, 0, 8), 'trunk': (18, 0, 0), 'arm_left': (-30, 0, -10), 'arm_right': (-30, 0, 10)})])
e.move('PAY', 2.4, [(0, {}), (0.5, {'arm_right': (30, 0, -10), 'fore_right': (-60, 0, 0), 'head': (20, -30, 0)}), (1.0, {'arm_right': (-80, 0, 0), 'fore_right': (-10, 0, 0), 'hand_right': (-60, 0, 0), 'head': (-10, 60, 0), 'arm_left': (-140, 0, 30), 'fore_left': (-60, 0, 0)}), (1.4, {'arm_right': (-76, 0, 4), 'head': (-6, 62, 0)}), (1.55, {'arm_right': (-84, 0, -4)}), (1.7, {'arm_right': (-76, 0, 4)}), (2.0, {'arm_right': (-10, 0, 4), 'head': (20, 0, 0), 'arm_left': (0, 0, 0), 'fore_left': (0, 0, 0)})])
e.move('DEATH', 1.3, [(0.2, {'arm_left': (-120, 0, -30), 'arm_right': (-120, 0, 30), 'head': (-20, 0, 0)}), (0.5, {'hips': {'p': (0, -8, 0)}, 'leg_left': (-80, 0, 20), 'leg_right': (-70, 0, -20)}), (0.8, {'trunk': {'r': (60, 0, 0)}, 'hips': {'p': (0, -14, 0)}, 'head': {'p': (0, 0, -6), 'r': (30, 0, 40)}}), (1.3, {'hips': {'p': (0, -14.4, 0)}, 'trunk': {'r': (78, 0, 0)}, 'head': {'p': (2, 2, -8), 'r': (30, 40, 70)}, 'arm_left': (-150, 0, -50), 'arm_right': (-150, 0, 50), 'hat': {'p': (3, 2, -2), 'r': (30, 0, 60)}, 'leg_left': (-86, 0, 24), 'leg_right': (-80, 0, -24)})], ends=True)
for n, *_, tr in e.moves:
    if n != 'SWAP':
        for it in ('one', 'two'): tr[(it, 's')] = [(0.0, .01, .01, .01)]

# ==== The drowned moth ====
WET = hexes('3c424c 5a626d 7c8590 a1a9b1 c6cbcf e2e5e5')
t = Sculpt('DrownedMoth', 'yesod/drowned_moth', seed=225, note='It wants the light more than you do.')
wingp = lambda p: None if p.face in ('top', 'bottom') and p.x > p.w - 3 and (p.y if p.face == 'top' else p.h - 1 - p.y) % 3 == 0 else (WET[1] if math.hypot(p.x - 5, (p.y if p.face == 'top' else p.h - 1 - p.y) - 3) < 1.3 else WET[5] if math.hypot(p.x - 5, (p.y if p.face == 'top' else p.h - 1 - p.y) - 3) < 2.4 else pick(WET, 2.6 + (0.9 if p.x % 3 == 0 else 0) + p.noise(p.X, p.Y, p.Z, 3)))
t.part('body', None, (0, 24, 0))
t.part('trunk', 'body', (0, -5, 0), (-1.5, -1.5, -2.5, 3, 3, 4, fur(WET, shag=1.4, base=4)), (-1, -1, 1.5, 2, 2, 5, fur(WET, shag=1.2, base=2)))
t.part('head', 'trunk', (0, 0, -2.5), (-1, -1, -2, 2, 2, 2, fur(WET, base=3)), (-1.6, -0.8, -1.6, 0.8, 1.4, 1.4, flat((16, 16, 24))), (0.8, -0.8, -1.6, 0.8, 1.4, 1.4, flat((16, 16, 24))))
for q, k in sides:
    x = lambda a, w: a if k > 0 else -a - w
    t.part(f'feeler_{q}', 'head', (0.6 * k, -1, -1.6), (x(0, 5), -0.4, -0.5, 5, 0.2, 2, lambda p: WET[4] if p.y == 0 or p.x % 2 else None), rot=(-20, 40 * k, -30 * k))
    t.part(f'wing_{q}', 'trunk', (1.4 * k, -1, -2), (x(0, 9), 0, -1, 9, 0.2, 7, lambda p, k=k: wingp(p)))
    t.part(f'hind_{q}', 'trunk', (1.2 * k, -0.6, 1.5), (x(0, 6), 0, 0, 6, 0.2, 6, lambda p: WET[2 + (p.x + p.y) % 2] if p.x + p.y < 10 else None), rot=(0, -14 * k, 0))
    for i in range(3): t.part(f'leg_{i}_{q}', 'trunk', (1 * k, 1, -1.6 + i * 1.3), (-0.3, 0, -0.3, 0.6, 2.4, 0.6, flat(WET[1])), rot=(0, 0, -30 * k))
flap = lambda a: {'wing_left': (0, 0, -a), 'wing_right': (0, 0, a), 'hind_left': (0, 0, -a * 0.8), 'hind_right': (0, 0, a * 0.8)}
t.move('FLY', 0.4, [(0, {**flap(52), 'trunk': {'r': (-24, 0, 0), 'p': (0, 0, 0)}}), (0.14, {**flap(-10), 'trunk': {'r': (-18, 0, 5), 'p': (0, 1.6, 0)}}), (0.22, {**flap(-36), 'trunk': {'r': (-16, 0, 6), 'p': (0, 2, 0)}}), (0.4, {**flap(52), 'trunk': {'r': (-24, 0, 0), 'p': (0, 0, 0)}})], loop=True)
drape = {'wing_left': (0, -34, 26), 'wing_right': (0, 34, -26), 'hind_left': (0, -30, 24), 'hind_right': (0, 30, -24)}
t.move('LAND', 0.5, [(0, {**flap(52)}), (0.12, flap(-30)), (0.24, flap(44)), (0.36, {**flap(-10), 'trunk': (0, 0, 0)}), (0.5, drape)], ends=True)
t.move('CLING', 2.4, [(0, drape), (0.5, {'wing_left': (0, -34, 14), 'wing_right': (0, 34, -14), 'feeler_left': (20, 0, 0)}), (0.7, drape), (1.5, {'feeler_right': (20, 0, 0), 'trunk': (0, 10, 0)}), (2.0, {'trunk': (0, -8, 0)}), (2.4, {**drape, 'trunk': (0, 0, 0), 'feeler_left': (0, 0, 0), 'feeler_right': (0, 0, 0)})], loop=True)
t.move('DEATH', 0.8, [(0, flap(40)), (0.2, {'wing_left': (0, 0, 60), 'wing_right': (0, 0, 10), 'trunk': (0, 40, 60)}), (0.5, {'trunk': {'r': (0, 60, 176), 'p': (0, -2, 0)}, **flap(10)}), (0.8, {'trunk': {'r': (0, 60, 180), 'p': (0, -2.6, 0)}, **flap(-8)})], ends=True)

s.settle(); m.settle(leave=('basin', 'spear', 'spear_b', 'lath', 'sail'), stick=('DEATH',)); d.settle(stick=('SIT', 'DEATH', 'COWER')); e.settle(stick=('DEATH',))
MADE = [s, m, d, e, t]
