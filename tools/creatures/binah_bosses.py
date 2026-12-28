"""Binah's: the Felt Dark in its two forms, and the Weeping Mother's stone children."""
from sculpt import *

VOID = hexes('020203 050507 09090c 0e0e13 15151c')
PALL = hexes('060608 0c0c10 13131a 1c1c26 282834 383847')
BONE = hexes('4f4b44 6f6a60 918b7e b2ab9b cec7b6 e4dece f4f0e4')
FLAME = [(30, 70, 120), (92, 160, 214), (190, 226, 246), (255, 255, 255)]
SKIN = hexes('1a191c 2a282c 3d3a3f 55515a')

smoke = Noise(3)


def dark(p):
    """Thick enough to touch, and frayed where it thins."""
    n = smoke(p.X, p.Y, p.Z, 5) + 0.5 * smoke(p.X, p.Y, p.Z, 2)
    near = min(p.x, p.w - 1 - p.x, p.y, p.h - 1 - p.y)
    if near < 2 and n > 0.25 + near * 0.35: return None
    return pick(VOID, 1.4 + 1.5 * n + p.light * 0.5)


gone = lambda *names: {n: {'s': (0.01, 0.01, 0.01)} for n in names}

# ---- The Felt Dark, with the lamps still lit: no face and no hands, only where it blots them out ----
a = Sculpt('FeltDark', 'binah/felt_dark', seed=101, note='The dark itself, thick enough to touch.')
a.part('body', None, (0, 24, 0))
a.part('hem', 'body', (0, 0, 0), (-13, -14, -9, 26, 14, 18, dark), (-17, -6, -12, 34, 6, 24, dark))
a.part('low', 'hem', (0, -12, 0), (-11, -16, -8, 22, 18, 16, dark), (-13, -12, -6, 26, 12, 12, dark))
a.part('high', 'low', (0, -15, 0), (-9, -15, -7, 18, 17, 14, dark), (-11, -10, -5, 22, 10, 10, dark))
a.part('crown', 'high', (0, -14, 0), (-6, -12, -5, 12, 14, 10, dark), (-4, -17, -3, 8, 6, 6, dark))
# What it spreads: a curtain to each side in two folds.
for side, k in (('left', 1), ('right', -1)):
    x = lambda q, w: q if k > 0 else -q - w
    a.part(f'fold_{side}', 'low', (9 * k, -2, 0), (x(0, 22), -24, -2, 22, 44, 4, dark), rot=(0, -80 * k, 0))
    a.part(f'edge_{side}', f'fold_{side}', (22 * k, 0, 0), (x(0, 18), -20, -1.5, 18, 38, 3, dark), rot=(0, -30 * k, 0))
for i in range(6):
    q = math.radians(i * 60 + 20)
    a.part(f'wisp_{i}', 'hem', (15 * math.cos(q), -3, 10 * math.sin(q)), (-2, -12, -1, 4, 13, 2, dark), rot=(20 * math.sin(q), 0, -20 * math.cos(q)))
drift = lambda t: {f'wisp_{i}': (14 * math.sin(6.283 * (t + i / 6)), 0, 14 * math.cos(6.283 * (t + i / 6))) for i in range(6)}
a.move('IDLE', 4, [(4 * i / 8, {**drift(i / 8), 'low': (3 * math.sin(math.pi * i / 4), 0, 3 * math.cos(math.pi * i / 4) - 3), 'high': (0, 0, 5 * math.sin(math.pi * i / 4)), 'crown': (6 * math.cos(math.pi * i / 4) - 6, 8 * math.sin(math.pi * i / 4), 0)}) for i in range(9)], loop=True)
a.move('MOVE', 2, [(2 * i / 8, {**drift(i / 8), 'low': (12, 0, 4 * math.sin(math.pi * i / 4)), 'high': (8, 0, -5 * math.sin(math.pi * i / 4)), 'crown': (4, 0, 0)}) for i in range(9)], loop=True)
thin = {'hem': {'s': (0.62, 1.15, 0.7)}, 'low': {'s': (0.8, 1.25, 0.9)}}
a.move('SNUFF', 2.8, [(0.5, {**thin, 'low': {'s': (0.8, 1.3, 0.9), 'r': (-10, 0, 0)}, 'high': (-8, 0, 0), 'crown': (-10, 0, 0)}), (1.1, {'hem': {'s': (0.6, 1.2, 0.7)}, 'low': {'s': (0.8, 1.35, 0.9), 'r': (26, 0, 0)}, 'high': (44, 0, 0), 'crown': (40, 0, 0)}), (1.25, {'crown': (54, 0, 0), 'high': (50, 0, 0)}), (2.4, {'hem': {'s': (0.6, 1.2, 0.7)}, 'low': {'s': (0.8, 1.35, 0.9), 'r': (26, 0, 0)}, 'crown': (50, 0, 0), 'high': (48, 0, 0)})])
flat_ = lambda open_, curl=0: {f'{n}_{q}': (0, (158 - open_ if n == 'fold' else 30 - curl) * k, 0) for q, k in (('left', 1), ('right', -1)) for n in ('fold', 'edge')}
a.move('WALL', 2.6, [(0.4, {**flat_(60), 'low': {'r': (-8, 0, 0), 's': (1.2, 1.05, 0.6)}}), (0.85, {**flat_(80), 'low': {'r': (-12, 0, 0), 's': (1.35, 1.1, 0.45)}, 'high': (-6, 0, 0)}), (1.0, {'low': {'r': (20, 0, 0), 's': (1.35, 1.1, 0.45)}, 'body': {'p': (0, 0, -10)}}), (1.4, {**flat_(78), 'low': {'r': (10, 0, 0), 's': (1.3, 1.08, 0.5)}, 'body': {'p': (0, 0, -8)}}), (2.0, flat_(40))])
# The same, but the edges stay curled, and come in on whoever only backed away.
a.move('WALL_FOLDS', 3.4, [(0.4, {**flat_(60, -30), 'low': {'r': (-8, 0, 0), 's': (1.2, 1.05, 0.6)}}), (0.85, {**flat_(74, -44), 'low': {'r': (-12, 0, 0), 's': (1.35, 1.1, 0.45)}}), (1.0, {**flat_(70, -50), 'low': {'r': (20, 0, 0), 's': (1.35, 1.1, 0.45)}, 'body': {'p': (0, 0, -10)}}), (1.7, {**flat_(74, -46), 'body': {'p': (0, 0, -9)}}), (1.85, {**flat_(-22, -40), 'low': {'r': (24, 0, 0), 's': (1.2, 1.1, 0.6)}}), (2.4, flat_(-14, -20))])
a.move('WEIGHT', 3.2, [(0.6, {'hem': {'s': (0.9, 1.4, 0.9)}, 'low': {'s': (1.15, 1.35, 1.1)}, **flat_(40)}), (1.45, {'hem': {'s': (0.85, 1.7, 0.85)}, 'low': {'s': (1.4, 1.5, 1.3)}, 'high': (24, 0, 0), 'crown': (30, 0, 0), **flat_(66)}), (1.62, {'hem': {'s': (2.0, 0.5, 2.4)}, 'low': {'s': (1.3, 0.35, 1.5), 'r': (30, 0, 0)}, 'high': (40, 0, 0), **flat_(76)}), (1.75, {'hem': {'s': (2.2, 0.4, 2.6)}}), (2.4, {'hem': {'s': (1.7, 0.6, 2)}, 'low': {'s': (1.2, 0.6, 1.3)}})])
a.move('TAKES_THEM', 4, [(0.8, {**thin, 'crown': (-30, 0, 0), 'high': (-14, 0, 0)}), (1.6, {'hem': {'s': (1.1, 1.1, 1.1)}, 'low': {'s': (1.1, 1.15, 1.1)}, **flat_(50)}), (2.4, {'hem': {'s': (1.25, 1.1, 1.25)}, 'low': {'s': (1.2, 1.2, 1.2)}, **flat_(76), 'crown': (-40, 0, 0)}), (3.4, {'hem': {'s': (1.0, 1.2, 1.0)}, 'low': {'s': (1.05, 1.25, 1.05)}, **flat_(20)}), (4, {})])
a.move('DEATH', 3, [(0.5, {**flat_(60), 'crown': (-40, 0, 0), 'high': (-20, 0, 0)}), (1.4, {'hem': {'s': (0.7, 0.9, 0.7)}, 'low': {'s': (0.7, 0.8, 0.7)}, **flat_(80)}), (3, {'hem': {'s': (0.05, 0.3, 0.05)}, 'low': {'s': (0.3, 0.3, 0.3)}, **flat_(80)})], ends=True)

# ---- And once it has swallowed them ----
b = Sculpt('FeltDarkLit', 'binah/felt_dark_lit', seed=102, note='The dark, with eight stolen flames for ribs.')
b.part('body', None, (0, 24, 0))
b.part('hem', 'body', (0, 0, 0), (-12, -16, -8, 24, 16, 16, dark), (-16, -6, -11, 32, 6, 22, dark))
b.part('chest', 'hem', (0, -15, 0), (-5, -8, -5, 10, 10, 10, dark), (-14, -34, 2, 28, 28, 6, dark), (-15, -36, -8, 30, 5, 15, dark), (-2, -32, 0, 4, 28, 4, dark))
b.part('head', 'chest', (0, -34, -2), (-7, -12, -7, 14, 13, 13, dark), (-5, -16, -5, 10, 5, 9, dark), (-5, -8, -9, 10, 6, 3, dark))
wick = lit(lambda p: FLAME[3 if p.y > p.h * 0.4 and 0 < p.x < p.w - 1 else 2 if p.y > 1 else 1])
for i in range(8):
    k, row = (1 if i % 2 else -1), i // 2
    b.part(f'rib_{i}', 'chest', (2 * k, -29 + row * 7, 1), (0 if k > 0 else -13, 0, -1, 13, 2, 2, dark), (11 if k > 0 else -13, 0, -9, 2, 2, 9, dark), (3 if k > 0 else -13, 0, -10, 10, 2, 2, dark), rot=(0, 0, 10 * k))
    b.part(f'flame_{i}', 'chest', (6 * k, -26 + row * 7, -4), (-1.5, -5, -1.5, 3, 5, 3, wick), (-0.5, -7, -0.5, 1, 3, 1, lit(flat(FLAME[1]))))
for side, k in (('left', 1), ('right', -1)):
    b.part(f'arm_{side}', 'chest', (17 * k, -31, 0), (-5, -5, -5, 10, 28, 10, dark), (-7, -7, -7, 14, 10, 14, dark), rot=(-10, 0, -16 * k))
    b.part(f'fore_{side}', f'arm_{side}', (0, 21, 0), (-5, 0, -5, 10, 26, 10, dark), (-6, 18, -6, 12, 9, 12, dark), rot=(-24, 0, 12 * k))
    b.part(f'claw_{side}', f'fore_{side}', (0, 26, 0), *[(-6 + j * 4, 0, -2 - (j == 1), 3, 12 - abs(j - 1) * 2, 3, dark) for j in range(3)], (4 if k < 0 else -7, -4, -4, 3, 9, 3, dark))
b.part('drawn', 'claw_right', (0, 13, -1), (-2, -7, -2, 4, 7, 4, wick), (-1, -10, -1, 2, 4, 2, lit(flat(FLAME[1]))))


def flick(t): return {f'flame_{i}': {'s': (1, 1 + 0.18 * math.sin(6.283 * (2 * t + i * 0.37)), 1)} for i in range(8)}


arm = lambda l, r=None, out=0, bend=0: {'arm_left': (-l, 0, -out), 'arm_right': (-(l if r is None else r), 0, out), 'fore_left': (-bend, 0, 0), 'fore_right': (-bend, 0, 0)}
b.move('IDLE', 4, [(4 * i / 16, {**flick(i / 8), 'chest': (2.5 * math.sin(math.pi * i / 8), 0, 0), 'head': (4 * math.sin(math.pi * i / 8), 10 * math.sin(math.pi * i / 8), 0), **arm(3 * math.sin(math.pi * i / 8), out=3)}) for i in range(17)], loop=True)
b.move('MOVE', 2, [(2 * i / 8, {**flick(i / 4), 'chest': (14, 0, 4 * math.sin(math.pi * i / 4)), 'head': (-8, 0, 0), **arm(20 * math.sin(math.pi * i / 4), -20 * math.sin(math.pi * i / 4), 4, 10)}) for i in range(9)], loop=True)
b.move('THROW', 2.2, [(0.4, {**arm(20, 60, 6, 80), 'head': (16, 0, 0), 'chest': (4, -10, 0)}), (0.55, {**arm(10, 40, 10, 70), 'flame_4': {'s': (0.01, 0.01, 0.01)}, 'drawn': {'s': (1, 1, 1)}}), (0.9, {**arm(40, -60, 20, 60), 'chest': (-10, -36, 0), 'head': (-4, 20, 0)}), (1.18, {**arm(50, -80, 24, 70), 'chest': (-14, -44, 0), 'drawn': {'s': (1, 1, 1)}, 'flame_4': {'s': (0.01, 0.01, 0.01)}}), (1.28, {**arm(-20, 110, 6, 0), 'chest': (18, 30, 0), 'head': (0, -16, 0)}), (1.3, gone('drawn')), (1.6, {**arm(-10, 70, 6, 10), 'chest': (14, 24, 0)}), (2.0, {'flame_4': {'s': (0.4, 0.4, 0.4)}})])
b.move('GATHER', 3, [(0.5, {**arm(70, 70, 10, 10), 'chest': (8, 0, 0)}), (1.4, {**arm(84, 84, 4, 14), 'head': (10, 0, 6)}), (2.3, {**arm(80, 80, 8, 20), 'head': (10, 0, -6)}), (2.6, {**arm(40, 40, -20, 100), 'head': (30, 0, 0), 'chest': (20, 0, 0)})])
b.move('WALL', 2.4, [(0.4, {**arm(10, 10, 60, 10), 'chest': (-8, 0, 0)}), (0.85, {**arm(0, 0, 86, 0), 'chest': (-14, 0, 0), 'head': (-10, 0, 0)}), (1.0, {**arm(90, 90, -10, 10), 'chest': (26, 0, 0), 'body': {'p': (0, 0, -10)}}), (1.5, {**arm(70, 70, -10, 20), 'chest': (18, 0, 0), 'body': {'p': (0, 0, -7)}})])
b.move('WEIGHT', 3, [(0.6, {**arm(120, 120, 20, 20), 'chest': (-8, 0, 0)}), (1.45, {**arm(172, 172, 6, 20), 'chest': (-16, 0, 0), 'head': (-20, 0, 0), 'hem': {'s': (0.9, 1.35, 0.9)}}), (1.6, {**arm(80, 80, 0, 0), 'chest': (54, 0, 0), 'hem': {'s': (1.3, 0.7, 1.3)}, 'body': {'p': (0, 0, -8)}}), (2.2, {**arm(70, 70, 4, 10), 'chest': (46, 0, 0), 'hem': {'s': (1.2, 0.8, 1.2)}})])
b.move('STAGGER', 3, [(0.2, {**arm(-30, -30, 50, 20), 'chest': (-20, 0, 8), 'head': (-24, 0, 0)}), (0.8, {**arm(60, 60, -30, 110), 'chest': (26, 0, -8), 'head': (30, 0, 0)}), (1.5, {'chest': (30, 0, 8)}), (2.2, {'chest': (26, 0, -6)})])
b.move('DEATH', 3, [(0.4, {**arm(130, 130, 40, 0), 'chest': (-26, 0, 0), 'head': (-40, 0, 0), **{f'flame_{i}': {'s': (1.6, 2, 1.6)} for i in range(8)}}), (1.6, {**arm(100, 100, 70, 0), 'chest': {'r': (-20, 0, 0), 's': (0.7, 0.7, 0.7)}, 'hem': {'s': (0.6, 0.6, 0.6)}, **{f'flame_{i}': {'s': (2, 2.4, 2)} for i in range(8)}}), (3, {'hem': {'s': (0.02, 0.1, 0.02)}, 'chest': {'r': (-20, 0, 0), 's': (0.5, 0.5, 0.5)}})], ends=True)
for name, *_, tr in b.moves:
    if name != 'THROW': tr[('drawn', 's')] = [(0.0, 0.01, 0.01, 0.01)]
    else: tr[('drawn', 's')] = [(0, .01, .01, .01), (0.45, .01, .01, .01), (0.55, 1, 1, 1), (1.27, 1, 1, 1), (1.29, .01, .01, .01), (2.2, .01, .01, .01)]

# ---- The stone children, each caught in the middle of running from something above ----
marble = stone(BONE, base=3.8, rough=0.7, cracks=0.12)
dress = cloth(BONE, folds=1.3, base=3.8, down=1.2)


def broken(p):
    """Black cracks and nothing else, to lay over the stone."""
    n = abs(smoke(p.X * 1.3 + 9, p.Y, p.Z, 4.5))
    return BONE[0] if n < 0.05 else VOID[2] if n < 0.028 else None


def child(name, file, seed, girl, tall):
    k_ = tall / 24
    s = Sculpt(name, f'binah/{file}', seed=seed, note="One of the Weeping Mother's children.")
    s.part('body', None, (0, 24, 0))
    s.part('plinth', 'body', (0, 0, 0), (-5, -2, -5, 10, 2, 10, stone(BONE, base=3)))
    s.part('torso', 'body', (0, -11, 0), (-3, -7, -2, 6, 8, 4, dress), rot=(10, 0, 0))
    if girl: s.part('dress', 'torso', (0, 0, 0), (-4, 0, -3, 8, 5, 6, dress), (-5, 4, -4, 10, 4, 8, dress), rot=(-4, 0, 0))
    else: s.part('dress', 'torso', (0, 0, 0), (-3.5, 0, -2.5, 7, 4, 5, dress), rot=(-4, 0, 0))
    s.part('head', 'torso', (0, -7, 0), (-3, -6, -3, 6, 6, 6, marble), rot=(-24, 0, 0))
    s.paint('head', 0, 'front', 0, 2, ['.o..o.', '.o..o.', '......', '..oo..'], {'o': BONE[1]})
    if girl: s.part('veil', 'head', (0, -6, 0), (-3.5, -0.5, -3, 7, 2, 7, dress), (-3.5, 1, 1, 7, 10, 3, dress), (-3.5, 1, -2, 1, 7, 4, dress), (2.5, 1, -2, 1, 7, 4, dress))
    else: s.part('veil', 'head', (0, -6, 0), (-3.5, -1, -3.5, 7, 3, 7, stone(BONE, base=3)), (-3.5, 1, 1, 7, 3, 3, stone(BONE, base=3)))
    for side, k in (('left', 1), ('right', -1)):
        s.part(f'arm_{side}', 'torso', (3.6 * k, -6, 0), (-1, -1, -1, 2, 5, 2, marble))
        s.part(f'fore_{side}', f'arm_{side}', (0, 4, 0), (-1, 0, -1, 2, 5, 2, marble))
        s.part(f'leg_{side}', 'body', (1.6 * k, -11, 0), (-1.2, 0, -1.2, 3, 5, 3, marble))
        s.part(f'shin_{side}', f'leg_{side}', (0, 5, 0), (-1, 0, -1, 2, 5, 2, marble), (-1, 4, -2, 2, 1, 3, marble))
    s.part('cracks', 'torso', (0, 0, 0), (-3, -7, -2, 6, 8, 4, broken, {'grow': 0.06}))
    s.part('cracks_head', 'head', (0, 0, 0), (-3, -6, -3, 6, 6, 6, broken, {'grow': 0.06}))
    s.part('shaft', 'torso', (0.5, -5, 0), (-0.5, -22, -0.5, 1, 22, 1, lit(flat((240, 214, 140)) if not girl else flat((214, 226, 238)))), (-1.5, -24, 0, 3, 6, 0.4, lit(flat((255, 244, 210)))), (0, -24, -1.5, 0.4, 6, 3, lit(flat((255, 244, 210)))), rot=(-10, 0, 6))
    pose = {
        'RUN': {'arm_left': (-70, 0, -20), 'fore_left': (-60, 0, 0), 'arm_right': (50, 0, 20), 'fore_right': (-50, 0, 0), 'leg_left': (40, 0, 0), 'shin_left': (40, 0, 0), 'leg_right': (-36, 0, 0), 'shin_right': (14, 0, 0), 'torso': (10, 0, 0)},
        'SHIELD': {'arm_left': (-150, 0, 16), 'fore_left': (-50, 0, 20), 'arm_right': (-140, 0, -20), 'fore_right': (-60, 0, -20), 'leg_left': (-50, 0, 0), 'shin_left': (90, 0, 0), 'leg_right': (-20, 0, 0), 'shin_right': (60, 0, 0), 'torso': {'r': (16, 0, 10), 'p': (0, -2.4, 0)}, 'head': (-20, 0, 0)},
        'FALLEN': {'torso': {'r': (54, 0, 8), 'p': (0, -7, -2)}, 'arm_left': (-110, 0, -10), 'arm_right': (-96, 0, 20), 'leg_left': {'r': (70, 0, 0), 'p': (0, -7, 0)}, 'leg_right': {'r': (30, 0, 0), 'p': (0, -6, 0)}, 'shin_right': (50, 0, 0), 'head': (-60, 20, 0)},
        'CALL': {'arm_left': (-40, 0, -60), 'fore_left': (-10, 0, 0), 'arm_right': (-160, 0, 16), 'fore_right': (0, 0, 0), 'leg_left': (-24, 0, 0), 'leg_right': (30, 0, 0), 'shin_right': (20, 0, 0), 'head': (-20, 0, 0)},
        # Asleep on a shoulder.
        'CARRIED': {'plinth': {'s': (0.01, 0.01, 0.01)}, 'torso': (20, 0, 0), 'head': (50, 0, 20), 'arm_left': (-30, 0, 0), 'arm_right': (-30, 0, 0), 'leg_left': (-20, 0, 0), 'leg_right': (-30, 0, 0), 'shin_left': (30, 0, 0), 'shin_right': (40, 0, 0)}}
    for n, at in pose.items(): s.move(n, 1, [(0, at), (1, at)], loop=True)
    s.move('BREAKS', 1.2, [(0, pose['RUN']), (0.12, {**pose['RUN'], 'torso': (24, 0, 14), 'head': {'r': (-10, 0, 30), 'p': (1, 2, 0)}}), (0.4, {'torso': {'r': (60, 20, 30), 'p': (2, -9, -3)}, 'head': {'r': (20, 40, 60), 'p': (3, 3, -4)}, 'arm_left': {'r': (-90, 0, -60), 'p': (5, -2, 2)}, 'arm_right': {'r': (90, 0, 60), 'p': (-5, -2, -2)}}),
                              (1.2, {'torso': {'r': (86, 20, 30), 'p': (2, -10, -3)}, 'head': {'r': (20, 60, 90), 'p': (4, -1, -4)}, 'arm_left': {'r': (-90, 0, -80), 'p': (5, -1, 2)}, 'arm_right': {'r': (90, 0, 80), 'p': (-5, -1, -2)}, 'leg_left': {'r': (80, 0, 20), 'p': (3, -9, 0)}, 'leg_right': {'r': (-84, 0, -10), 'p': (-3, -9, 0)}})], ends=True)
    for name_, *_, tr in s.moves:
        if name_ != 'BREAKS': tr |= {(q, 's'): [(0.0, 0.01, 0.01, 0.01)] for q in ('cracks', 'cracks_head', 'shaft')}
    s.settle(but=('CARRIED',))
    return s


for q in (a, b): q.settle(but=('DEATH',))
MADE = [a, b, child('StoneSon', 'stone_son', 104, False, 24), child('StoneDaughter', 'stone_daughter', 105, True, 24)]
