"""Netzach's: Ladon and the Unkindness."""
from sculpt import *

GREY = hexes('26282e 3a3d45 53575f 6f747c 8e939a afb4b8 d0d3d2')
SKIN = hexes('5a564f 7c776d 9e988b bcb6a6 d4cebd')
INK = hexes('07080c 10121a 1c2030')
PAPER = hexes('8a816c b0a68c cfc6aa e6dfc6 f4f0df')
BRASS = hexes('2b1d11 47311a 684922 8c6830 b18a44 d6b364 f1da96')
STARS = [(60, 90, 140), (130, 170, 220), (214, 234, 255)]

none = lambda *names: {n: {'s': (0.01, 0.01, 0.01)} for n in names}
robe = cloth(GREY, folds=1.4, torn=2)
# ---- Ladon: eight sleepers round one dead tree ----
SILVER = hexes('2a3036 414951 5d6770 7d8890 a0abb0 c4cccd e2e6e3')
DEAD = hexes('26201c 3a312b 53473e 6e6054 8a7a6b')
GOLDEN = hexes('4a3a18 6e5722 95773a b89a56 d2ba7c')
def plain(p, base=3.0):
    """Small scales, only just told apart, and a soft light along the top of it."""
    t = base + p.light * 0.7 + 0.5 * p.noise(p.X, p.Y, p.Z, 6) + (0.45 if (p.x + 2 * (p.y // 2 % 2)) % 4 < 2 else -0.15) - (0.35 if p.y % 2 else 0)
    return pick(SILVER, min(5, t))


pale = lambda p: plain(p, 4.4)


def coil_skin(p):
    """Dark diamonds down the back of it, and pale beneath, so that it's a snake and not a wall."""
    if p.face == 'bottom': return pale(p)
    if p.face in ('left', 'right'): return plain(p)
    across = abs(p.y - p.h / 2) if p.face == 'top' else p.y + 8
    along = abs((p.x + 40 * (p.face == 'back')) % 22 - 11)
    if p.face != 'top' and p.y > p.h * 0.62: return pale(p)
    d = along * 0.8 + across * 0.75
    if d < 7: return pick(SILVER, 0.6 + p.r.uniform(-0.4, 0.5) + (p.y % 2) * 0.5)
    if d < 8.4: return SILVER[5]
    return plain(p)


l = Sculpt('Ladon', 'netzach/ladon', seed=113, note='Eight heads round a tree, and one of them awake. Built at half size.')
l.part('body', None, (0, 24, 0))
l.part('tree', 'body', (0, 0, 0), (-6, -40, -6, 12, 40, 12, wood(DEAD)), (-9, -5, -9, 18, 5, 18, wood(DEAD)), (-5, -56, -4, 9, 18, 9, wood(DEAD)))
for i in range(6):
    a = 60 * i + 17
    q = math.radians(a)
    l.part(f'bough_{i}', 'tree', (3 * math.cos(q), -42 - (i % 3) * 6, 3 * math.sin(q)), (-2, -26, -2, 4, 27, 4, wood(DEAD)), rot=(math.degrees(math.sin(q)) * 0.9, 0, math.degrees(math.cos(q)) * -0.9))
    l.part(f'twig_{i}', f'bough_{i}', (0, -24, 0), (-1, -18, -1, 2, 19, 2, wood(DEAD)), rot=(-30 * math.sin(q), 0, 34 * math.cos(q)))
    l.part(f'twig_b_{i}', f'bough_{i}', (0, -14, 0), (-1, -14, -1, 2, 15, 2, wood(DEAD)), rot=(40 * math.cos(q), 0, 40 * math.sin(q)))
# Loops of it, three blocks through, with gaps between them you can walk by.
RINGS = ((66, 20, 14, 34, 296), (38, 18, 10, 200, 304), (15, 13, 6, 20, 330))
for ring, (r, th, n, start, far) in enumerate(RINGS):
    for i in range(n):
        a = math.radians(start + far * i / n)
        wide = 2 * math.pi * r * far / 360 / n + 7
        # The end of each loop thins and slips under the next one in.
        k = 1 - 0.45 * max(0, (i - n + 3) / 3) if ring else 1 - 0.75 * max(0, (3 - i) / 3)
        t = th * k
        c_ = 2 * round(t * 0.13)
        l.part(f'coil_{ring}_{i}', 'body', (r * math.cos(a), -t / 2 - (12 if ring == 2 else 0), r * math.sin(a)),
               (-wide / 2, -t / 2 + 2 * c_, -t / 2, wide, t - 4 * c_, t, coil_skin), (-wide / 2, -t / 2 + c_, -t / 2 + c_, wide, t - 2 * c_, t - 2 * c_, coil_skin), (-wide / 2, -t / 2, -t / 2 + 2 * c_, wide, t, t - 4 * c_, coil_skin), rot=(0, -math.degrees(a) - 90, 0))
for i in range(8):
    a = 45 * i + 10
    q, r = math.radians(a), (66 if i % 2 else 38)
    x, z = r * math.cos(q), r * math.sin(q)
    turn = -a - 90 + (24 if i % 3 else -30)
    l.part(f'neck_{i}', 'body', (x, -21, z), (-5, -8, -14, 10, 10, 16, coil_skin), rot=(-20, turn, 0))
    l.part(f'neck_b_{i}', f'neck_{i}', (0, -3, -13), (-4.5, -5, -13, 9, 9, 15, coil_skin), rot=(22, 14, 0))
    l.part(f'head_{i}', f'neck_b_{i}', (0, -1, -12), (-6, -5, -12, 12, 7, 13, coil_skin), (-4, -4, -19, 8, 5, 8, coil_skin), (-6.5, -6, -7, 2, 3, 7, horn(SILVER[:5], along='z')), (4.5, -6, -7, 2, 3, 7, horn(SILVER[:5], along='z')), rot=(8, 0, 0))
    l.part(f'jaw_{i}', f'head_{i}', (0, 2, -1), (-5, 0, -11, 10, 3, 12, pale), (-3, 0, -17, 6, 2, 7, pale))
    for side, k in (('left', 1), ('right', -1)):
        # Shut, a dark line. Awake, the only warm light in the place.
        l.part(f'eye_{i}_{side}', f'head_{i}', (6.2 * k, -2.5, -8), (-0.6, -1.5, -2.5, 1.2, 3, 5, lit(lambda p: (24, 12, 6) if p.face in ('left', 'right') and p.x == 2 else (250, 166, 52))))
        l.part(f'lid_{i}_{side}', f'head_{i}', (6.2 * k, -2.5, -8), (-0.9, -2, -3, 1.8, 4, 6, lambda p: SILVER[0] if p.y == 2 else SILVER[2]))
    l.part(f'apple_{i}', 'body', (x * 1.02 + 11 * math.cos(q + 1.2), -20 if i % 2 else -18, z + 11 * math.sin(q + 1.2)), (-3, -6, -3, 6, 6, 6, metal(GOLDEN, shine=0.8)), (-0.5, -8, -0.5, 1, 2, 1, flat(DEAD[1])))
SHUT = {}
for i in range(8): SHUT |= {f'eye_{i}_{q}': {'s': (0.01, 0.01, 0.01)} for q in ('left', 'right')}


def breath(t): return {f'neck_{i}': (3 * math.sin(6.283 * (t + i / 8)), 0, 0) for i in range(8)} | {f'jaw_{i}': (4 + 4 * math.sin(6.283 * (2 * t + i / 5)), 0, 0) for i in range(8)}


l.move('IDLE', 6, [(6 * i / 12, {**breath(i / 12), **{f'coil_{r}_{j}': {'s': (1, 1 + 0.025 * math.sin(6.283 * (i / 12 + j / 10)), 1)} for r, (*_, n, _, _) in enumerate(RINGS) for j in range(n)}}) for i in range(13)], loop=True)
l.move('MOVE', 1, [(0, breath(0)), (1, breath(0))], loop=True)
for i in range(8):
    up = {f'lid_{i}_{q}': {'s': (0.01, 0.01, 0.01)} for q in ('left', 'right')}
    # One awake: up off the coils, looking at three places, and a yawn before it hands over.
    l.move(f'WATCH_{i + 1}', 12, [(12 * j / 6, {**breath(j / 6), f'neck_{i}': (-34, 0, 0), f'neck_b_{i}': (10, (-34, -34, 0, 0, 34, 34, -34)[j], 0), f'head_{i}': (18, (-14, -14, 0, 0, 14, 14, -14)[j], 0), f'jaw_{i}': (0, 0, 0), **up}) for j in range(7)], loop=True)
l.move('YAWN', 2, [(2 * j / 4, {**breath(j / 4), **{f'jaw_{i}': ((6, 40, 54, 20, 6)[j], 0, 0) for i in range(8)}, **{f'head_{i}': ((0, -20, -28, -6, 0)[j], 0, 0) for i in range(8)}}) for j in range(5)])
l.move('ALL_AWAKE', 3, [(0, {}), (0.4, {**{f'neck_{i}': (-46, 0, 0) for i in range(8)}, **{f'head_{i}': (24, 0, 0) for i in range(8)}}), (3, {**{f'neck_{i}': (-40, 0, 0) for i in range(8)}, **{f'head_{i}': (20, 0, 0) for i in range(8)}})], ends=True)
l.move('DEATH', 2, [(0, breath(0)), (2, breath(0))], ends=True)
for name, *_, tr in l.moves:
    who = int(name[-1]) - 1 if name.startswith('WATCH') else None
    for i in range(8):
        for q in ('left', 'right'):
            if name == 'ALL_AWAKE' or i == who: tr[(f'lid_{i}_{q}', 's')] = [(0.0, .01, .01, .01)]
            else: tr[(f'eye_{i}_{q}', 's')] = [(0.0, .01, .01, .01)]

# ---- One of the Unkindness: half as large again as an honest raven, and its eyes are somebody's ----
FEATHER = hexes('060709 0d0f13 171a20 242932 363d4a 4e5868')
r = Sculpt('UnkindRaven', 'netzach/unkind_raven', seed=114, note='One of seven, with the eyes of a man.')
r.part('body', None, (0, 24, 0))
plume = feathers(FEATHER, w=2, h=3)
r.part('trunk', 'body', (0, -9, 0), (-4, -4, -6, 8, 8, 12, plume), (-3, -5, -4, 6, 10, 9, plume), rot=(-16, 0, 0))
r.part('head', 'trunk', (0, -3, -6), (-3.5, -6, -6, 7, 7, 7, plume), (-2, -7, -4, 4, 2, 6, plume), (-3, 0, -5, 6, 5, 4, fur(FEATHER, ragged=3)), rot=(16, 0, 0))
r.part('beak', 'head', (0, -3, -6), (-1.5, -1, -7, 3, 2, 7, horn(FEATHER, along='z', base=3)), (-1, 0, -9, 2, 2, 3, horn(FEATHER, along='z', base=2)))
r.part('beak_low', 'head', (0, -1, -6), (-1, 0, -6, 2, 1, 6, horn(FEATHER, along='z', base=2)))
for side, k in (('left', 1), ('right', -1)):
    r.part(f'eye_{side}', 'head', (3.5 * k, -3.5, -3.5), (-0.4, -1.5, -2, 0.8, 3, 4, flat((232, 228, 216))))
    r.paint(f'eye_{side}', 0, side if k < 0 else 'left', 0, 0, ['wbbw', 'wb#w', 'wbbw'], {'w': (240, 236, 226), 'b': (112, 150, 176), '#': (8, 10, 14)})
    x = lambda a, w: a if k > 0 else -a - w
    r.part(f'wing_{side}', 'trunk', (4 * k, -3, -3), (x(0, 13), -0.5, -2, 13, 1, 13, plume), (x(0, 13), -1, -3, 13, 2, 2, plume))
    r.part(f'tip_{side}', f'wing_{side}', (13 * k, 0, 0), (x(0, 12), -0.5, -2, 12, 1, 11, lambda p: None if p.face in ('top', 'bottom') and (p.y if p.face == 'top' else p.h - 1 - p.y) > 5 and (p.x % 3 == 2) else plume(p)))
    r.part(f'leg_{side}', 'trunk', (2 * k, 4, 1), (-0.5, 0, -0.5, 1, 5, 1, flat(FEATHER[4])), (-1.5, 5, -2.5, 3, 1, 3, flat(FEATHER[3])), rot=(16, 0, 0))
r.part('tail', 'trunk', (0, -1, 6), (-2.5, -0.5, 0, 5, 1, 10, plume), rot=(-6, 0, 0))
fold_ = {'wing_left': (0, 0, 78), 'tip_left': (0, -70, 0), 'wing_right': (0, 0, -78), 'tip_right': (0, 70, 0)}
fly = lambda a, b=None: {'wing_left': (0, 0, -a), 'wing_right': (0, 0, a), 'tip_left': (0, 0, -(a * 0.6 if b is None else b)), 'tip_right': (0, 0, (a * 0.6 if b is None else b))}
legs_up = {'leg_left': (70, 0, 0), 'leg_right': (70, 0, 0)}
r.move('IDLE', 0.6, [(0, {**fly(48), **legs_up, 'body': {'p': (0, -1, 0)}}), (0.18, {**fly(4, -26), 'body': {'p': (0, 1, 0)}}), (0.32, {**fly(-36, -10), 'body': {'p': (0, 2, 0)}}), (0.46, {**fly(0, 40)}), (0.6, {**fly(48), **legs_up, 'body': {'p': (0, -1, 0)}})], loop=True)
r.move('MOVE', 0.5, [(0, {**fly(50), **legs_up, 'trunk': (10, 0, 0)}), (0.16, fly(4, -26)), (0.28, fly(-40, -10)), (0.4, fly(0, 40)), (0.5, {**fly(50), **legs_up, 'trunk': (10, 0, 0)})], loop=True)
r.move('PERCH', 3, [(0, fold_), (0.5, {**fold_, 'head': (0, 30, 10)}), (1.2, {**fold_, 'head': (0, 28, 12)}), (1.35, {**fold_, 'head': (0, -30, -8)}), (2.2, {**fold_, 'head': (0, -34, -10)}), (2.35, {**fold_, 'head': (6, 0, 0)}), (3, fold_)], loop=True)
r.move('STOOP', 0.8, [(0, {**fly(30), **legs_up}), (0.2, {'wing_left': (0, -40, -20), 'wing_right': (0, 40, 20), 'tip_left': (0, -50, 0), 'tip_right': (0, 50, 0), 'trunk': (40, 0, 0), **legs_up}), (0.8, {'wing_left': (0, -44, -14), 'wing_right': (0, 44, 14), 'tip_left': (0, -54, 0), 'tip_right': (0, 54, 0), 'trunk': (44, 0, 0), 'beak_low': (16, 0, 0), **legs_up})], ends=True)
r.move('CARRY', 0.7, [(0, {**fly(60), 'trunk': (-16, 0, 0), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}), (0.25, {**fly(0, -30), 'body': {'p': (0, 2, 0)}}), (0.4, fly(-50, -14)), (0.55, {**fly(6, 50), 'body': {'p': (0, 0, 0)}}), (0.7, {**fly(60), 'trunk': (-16, 0, 0), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)})], loop=True)
r.move('CLING', 0.5, [(0, {**fly(30), 'head': (20, 0, 0), 'trunk': (-50, 0, 0)}), (0.12, {**fly(-10), 'head': (-10, 0, 0)}), (0.25, {**fly(30), 'head': (24, 0, 0)}), (0.37, fly(-10)), (0.5, {**fly(30), 'head': (20, 0, 0), 'trunk': (-50, 0, 0)})], loop=True)
r.move('DEATH', 1.2, [(0, fly(30)), (0.3, {**fly(60), 'trunk': (30, 0, 60)}), (0.7, {**fly(20), 'trunk': (10, 40, 150)}), (1.2, {'wing_left': (0, 20, 20), 'wing_right': (0, -30, -24), 'tip_left': (0, 30, 0), 'tip_right': (0, -40, 0), 'trunk': {'r': (0, 60, 180), 'p': (0, -5, 0)}})], ends=True)
# ---- What shows of them on whatever they've got into ----
u = Sculpt('RavenRuff', 'netzach/raven_ruff', seed=115, note='Black feathers at the neck and wrists of a body seven ravens are wearing.')
u.part('body', None, (0, 24, 0))
u.part('collar', 'body', (0, -24, 0), *[(8 * math.sin(math.radians(i * 45)) - 2, -2, 6 * math.cos(math.radians(i * 45)) - 1, 4, 6, 2, plume) for i in range(8)], (-5, -1, -3, 10, 3, 6, plume))
for side, k in (('left', 1), ('right', -1)): u.part(f'cuff_{side}', 'body', (6 * k, -14, 0), (-3, -1, -3, 6, 3, 6, plume), (-3.5, 1, -3.5, 7, 2, 7, fur(FEATHER, ragged=2)))
r.settle(but=('IDLE', 'MOVE', 'STOOP', 'CLING', 'CARRY'))
MADE = [l, r, u]
