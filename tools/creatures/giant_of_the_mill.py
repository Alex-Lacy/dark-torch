"""The Giant of the Great Mill: a post mill that stood up on its own four trestle legs. Built at half size: the game doubles it."""
from sculpt import *

BOARD = hexes('33302f 4b4745 676260 837d79 a09a94 bcb6ae d3cec5')
DARKW = hexes('1b1614 2d2521 42372f 5a4c40 746353 8e7c69')
SAIL = hexes('77706a 968e85 b3aba0 cdc6ba e2ddd2 f2efe7')
IRON = hexes('14161b 21242b 31363f 454b56 5f6671')
STONE = hexes('4b4c50 66676b 828387 a0a09f bcbab4')
LAMP = [(120, 66, 20), (222, 140, 50), (255, 214, 120), (255, 246, 210)]

board, beam = wood(BOARD, along='x', planks=6), wood(DARKW)
flour = lambda p: pick(BOARD, 5 + p.light * 0.6 + p.noise(p.X, p.Y, p.Z, 4))


def lattice(p):
    """A frame of laths with sky between them."""
    if p.edge: return DARKW[4]
    if p.y % 6 == 0: return DARKW[3 if p.x % 5 else 5]
    if p.x % 9 == 0: return DARKW[4]
    return None


def canvas(p):
    c = cloth(SAIL, folds=0.8, torn=3, down=0.6)(p)
    return SAIL[0] if c and p.y % 12 == 0 else c


s = Sculpt('GiantOfTheMill', 'yesod/giant_of_the_mill', seed=88, note='A post mill that stood up.')
HIGH = 76
s.part('body', None, (0, 24 - HIGH, 0))
# The box of the mill, in weathered boards, with a sprung roof.
s.part('buck', 'body', (0, 0, 0), (-28, -62, -34, 56, 62, 68, board), (-30, -3, -36, 60, 5, 72, beam), (-30, -34, -36, 3, 33, 3, beam), (27, -34, -36, 3, 33, 3, beam), (-30, -62, -36, 3, 28, 3, beam), (27, -62, -36, 3, 28, 3, beam), (-29, -36, -35, 58, 3, 70, beam))
s.part('cap', 'buck', (0, -62, 0), (-32, -6, -38, 64, 7, 76, board), (-26, -14, -37, 52, 9, 74, board), (-18, -21, -36, 36, 8, 72, board), (-9, -27, -35, 18, 7, 70, board), (-2, -30, -36, 4, 4, 72, beam))
s.part('finial', 'cap', (0, -28, 30), (-1, -14, -1, 2, 14, 2, iron(IRON)), (-1, -13, 0, 1, 5, 12, iron(IRON)))
# Two shutters under the eaves that it looks out of, and a hatch.
for side, k in (('left', 1), ('right', -1)):
    s.part(f'eye_{side}', 'buck', (14 * k, -47, -34), (-5, -6, -1, 10, 11, 2, lit(lambda p: LAMP[3] if abs(p.x - 4.5) < 2 and abs(p.y - 5) < 3 else LAMP[2 if (p.x + p.y) % 2 else 1])), (-6, -7, -2, 12, 2, 3, beam), (-6, 4, -2, 12, 2, 3, beam), (-0.5, -6, -2, 1, 11, 2, beam))
    s.part(f'lid_{side}', f'eye_{side}', (0, -6, -2), (-6, 0, -1, 12, 4, 1, board), rot=(-26, 0, 8 * k))
s.part('door', 'buck', (0, -2, -34), (-9, -20, -2, 18, 20, 3, wood(DARKW, planks=4)), (-10, -22, -3, 20, 3, 4, beam))
s.part('steps', 'buck', (0, 0, 34), *[(-9, 4 + i * 7, 4 + i * 8, 18, 2, 6, beam) for i in range(6)], (-11, 2, 2, 2, 3, 4, beam))
# The tail pole it turns itself by.
s.part('pole', 'buck', (0, -4, 34), (-3, -3, 0, 6, 6, 66, wood(DARKW, along='z', base=3)), (-4, -4, 60, 8, 8, 6, iron(IRON)), rot=(-34, 0, 0))
s.part('pole_end', 'pole', (0, 0, 66), (-10, -2, -2, 20, 4, 4, beam))
# The shaft, and four arms on it, each with its own cloth.
s.part('shaft', 'buck', (0, -44, -34), (-5, -5, -16, 10, 10, 18, wood(DARKW, along='z')), (-6, -6, -18, 12, 12, 6, iron(IRON)), rot=(-6, 0, 0))
s.part('sails', 'shaft', (0, 0, -15))
for i in range(4):
    s.part(f'sail_{i}', 'sails', (0, 0, 0), (-2, -62, -2, 4, 62, 4, beam), (1, -60, 0, 15, 46, 0.5, lattice), (-6, -60, 0, 5, 46, 0.5, lattice), rot=(0, 0, 90 * i))
    s.part(f'cloth_{i}', f'sail_{i}', (1, -60, -1), (0, 0, -0.5, 15, 45, 1, canvas))
# Its legs were the trestle.
for side, k in (('left', 1), ('right', -1)):
    for end, z in (('front', -1), ('back', 1)):
        n = f'{end}_{side}'
        s.part(f'leg_{n}', 'body', (20 * k, 2, 24 * z), (-5, -4, -5, 10, 40, 10, beam), (-6, 30, -6, 12, 6, 12, iron(IRON)), rot=(18 * z, 0, -26 * k))
        s.part(f'shin_{n}', f'leg_{n}', (0, 34, 0), (-4, 0, -4, 8, 38, 8, beam), (-7, 34, -7, 14, 7, 14, stone(STONE)), rot=(-22 * z, 0, 24 * k))
        s.part(f'brace_{n}', f'leg_{n}', (0, 20, 0), (-34 if k > 0 else 0, -2, -2, 34, 4, 4, wood(DARKW, along='x')), rot=(0, 0, -30 * k))
s.part('post', 'body', (0, 0, 0), (-7, 0, -7, 14, 26, 14, wood(DARKW, base=2)), (-9, 22, -9, 18, 5, 18, iron(IRON)))
# When it's half beaten the shutters swing out, and there's a hand on each.
JOB = {'cloth': ('left', -50, -14), 'sack': ('right', -50, -14), 'brake': ('left', -28, 14), 'free': ('right', -28, 14)}
for job, (side, y, z) in JOB.items():
    k = 1 if side == 'left' else -1
    x = lambda a, w: a if k > 0 else -a - w
    s.part(f'shutter_{job}', 'buck', (28 * k, y, z), (x(0, 2), -9, -9, 2, 18, 18, wood(BOARD, planks=6, base=4)), (x(1, 2), -9, -1, 2, 18, 2, beam), rot=(0, 0, 0))
    s.part(f'arm_{job}', f'shutter_{job}', (1 * k, 0, 0), (x(0, 34), -3, -3, 34, 6, 6, wood(DARKW, along='x', base=3)), (x(30, 6), -4, -4, 6, 8, 8, iron(IRON)), rot=(0, 0, 0))
    s.part(f'fore_{job}', f'arm_{job}', (34 * k, 0, 0), (x(0, 32), -2.5, -2.5, 32, 5, 5, wood(DARKW, along='x', base=3)), rot=(0, 0, 0))
    s.part(f'hand_{job}', f'fore_{job}', (32 * k, 0, 0), (x(0, 9), -6, -1.5, 9, 12, 3, wood(BOARD, along='x')), *[(x(9, 11 - abs(i - 1.5)), -6 + i * 3.3, -1, 11 - round(abs(i - 1.5)), 2, 2, wood(BOARD, along='x')) for i in range(4)], (x(2, 3), 6, -1, 3, 7, 2, wood(BOARD)))
s.part('sack', 'hand_sack', (-10, 2, -6), *ball((0, 0, 0), 20, 24, 18, 5, cloth(SAIL, folds=0.6)), (-3, -17, -3, 6, 6, 6, cloth(SAIL, folds=1.4)))
s.part('rope', 'hand_brake', (10, 0, 0), (-1, 0, -1, 2, 46, 2, wood(hexes('6b5a3e 8a7653 a9946d'), along='y')), (-2, 44, -2, 4, 5, 4, wood(hexes('6b5a3e 8a7653 a9946d'))))

LEGS = [f'{e}_{q}' for e in ('front', 'back') for q in ('left', 'right')]


def fold(f):
    """f: 0 stands, 1 sits with its legs folded out flat."""
    out = {'body': {'p': (0, -(HIGH - 5) * f, 0)}}
    for n in LEGS:
        k, z = (1 if 'left' in n else -1), (-1 if 'front' in n else 1)
        out |= {f'leg_{n}': (0, 0, -74 * f * k), f'shin_{n}': (0, 0, 118 * f * k)}
    return out


def step(t, much=16):
    out = {}
    for n, off in zip(LEGS, (0, 0.5, 0.5, 0)):
        a = 2 * math.pi * (t + off)
        out |= {f'leg_{n}': (-much * math.sin(a), 0, 0), f'shin_{n}': (much * 1.4 * max(0, math.cos(a)), 0, 0)}
    return out


IN = {}
for job, (side, *_) in JOB.items():
    IN |= {f'arm_{job}': {'s': (0.01, 0.01, 0.01)}, f'shutter_{job}': (0, 0, 0)}


def hands(t=0.0, wide=1.0):
    """Shutters open, and four arms out."""
    out = {}
    for n, (job, (side, y, z)) in enumerate(JOB.items()):
        k = 1 if side == 'left' else -1
        w = math.sin(2 * math.pi * (t + n * 0.27))
        out |= {f'shutter_{job}': (0, (-78 if z > 0 else 78) * k * 0 + 0, -10 * k), f'arm_{job}': {'s': (1, 1, 1), 'r': (0, (18 if z < 0 else -14) * k * wide, (-34 if y < -40 else 6) * k + 5 * w)}, f'fore_{job}': (0, (52 if z < 0 else 30) * k, (24 if y < -40 else -20) * k + 6 * w), f'hand_{job}': (0, 0, 10 * w)}
    return out


turning = lambda a: {'sails': (0, 0, a)}
s.move('MILLING', 6, [(0, {**fold(1), **IN, **turning(0)}), (3, {**turning(-180), 'cap': {'p': (0, 0.6, 0)}, 'lid_left': (20, 0, 0), 'lid_right': (20, 0, 0)}), (6, {**fold(1), **IN, **turning(-360), 'cap': {'p': (0, 0, 0)}, 'lid_left': (0, 0, 0), 'lid_right': (0, 0, 0)})], loop=True)
s.move('RISE', 3.4, [(0, {**fold(1), **IN, **turning(0)}), (0.6, {**fold(0.98), 'buck': (0, 0, 3), 'lid_left': (-30, 0, 0), 'lid_right': (-30, 0, 0)}), (1.0, {'buck': (0, 0, -4)}), (1.6, {**fold(0.6), 'buck': (5, 0, 3)}), (2.4, {**fold(0.12), 'buck': (-4, 0, -2)}), (2.8, {**fold(-0.04), 'pole': (8, 0, 0)}), (3.4, {**fold(0), 'pole': (0, 0, 0), 'buck': (0, 0, 0)})])
s.move('IDLE', 8, [(0, {**IN, **turning(0)}), (2, {'buck': (1, 3, 0), 'lid_left': (14, 0, 0), 'lid_right': (14, 0, 0)}), (4, {**turning(-180), 'buck': (-1, 0, 1)}), (6, {'buck': (1, -3, 0)}), (8, {**IN, **turning(-360), 'buck': (0, 0, 0), 'lid_left': (0, 0, 0), 'lid_right': (0, 0, 0)})], loop=True)
walk = lambda more: [(2.4 * i / 8, {**step(i / 8), 'body': {'r': (0, 0, 3 * math.sin(math.pi * i / 4)), 'p': (0, 2 * abs(math.sin(math.pi * i / 4)), 0)}, 'pole': (6 * math.cos(math.pi * i / 4), 0, 0), **more(i / 8)}) for i in range(9)]
s.move('MOVE', 2.4, walk(lambda t: {**IN, **turning(-90 * t)}), loop=True)
s.move('MOVE_HANDS', 2.4, walk(lambda t: {**hands(t), **turning(-90 * t), 'sack': {'s': (0.01, 0.01, 0.01)}, 'rope': (0, 0, 0)}), loop=True)
# Its pole comes down with a thud, its sails lie along the ground in shadow, and then they come round.
s.move('TURN', 4.2, [(0, turning(0)), (0.35, {'pole': (20, 0, 0), 'buck': (-6, 0, 0)}), (0.5, {'pole': (-26, 0, 0), **turning(8)}), (1.15, {'buck': (-10, 0, 0), **turning(16)}), (1.4, {'buck': (22, 0, 0), **turning(-20)}), (3.0, {'buck': (24, 0, 0), **turning(-384)}), (3.5, {'buck': (8, 0, 0), **turning(-425)}), (4.2, {'buck': (0, 0, 0), 'pole': (0, 0, 0), **turning(-450)})], ends=True)
s.move('TAIL_POLE', 2, [(0.3, {'pole': (16, -40, 0), 'buck': (0, -8, 0)}), (0.76, {'pole': (24, -66, 0), 'buck': (0, -14, 0)}), (0.95, {'pole': (0, 40, 0), 'buck': (0, 10, 0)}), (1.1, {'pole': (-4, 74, 0), 'buck': (0, 16, 0)}), (1.5, {'pole': (4, 30, 0), 'buck': (0, 4, 0)})])
s.move('CHAFF', 7, [(0, turning(0)), (0.7, {**turning(-180), 'buck': (-8, 0, 0)}), (1.5, {**turning(-1080), 'buck': (-12, 0, 0)}), (6.4, {**turning(-7200), 'buck': (-10, 0, 0)}), (7, {**turning(-7560), 'buck': (0, 0, 0)})], ends=True)
s.move('SIT', 7.4, [(0.6, {'buck': (0, 0, 4), **fold(-0.05), 'pole': (10, 0, 0)}), (1.3, {'buck': (0, 0, -5), **fold(0.14)}), (1.95, fold(0.2)), (2.15, {**fold(1), 'buck': (0, 0, 0)}), (2.3, {**fold(0.94), 'cap': {'p': (0, 6, 0)}}), (2.45, {**fold(1), 'cap': {'p': (0, 0, 0)}}), (6.1, fold(1)), (6.6, {**fold(0.7), 'buck': (5, 0, 4)}), (7.1, {**fold(0.05), 'buck': (-3, 0, 0)})])
s.move('SHRUG', 3.2, [(0.3, {'cap': {'r': (0, -12, 0), 'p': (0, 1, 0)}}), *[(0.5 + i * 0.12, {'cap': {'r': (0, -14 if i % 2 else -20, 0), 'p': (0, 1, 0)}}) for i in range(8)], (1.5, {'cap': {'r': (0, -24, 0), 'p': (0, 2, 0)}}), (2.3, {'cap': {'r': (0, 540, 0), 'p': (0, 3, 0)}}), (2.9, {'cap': {'r': (0, 716, 0), 'p': (0, 0, 0)}}), (3.2, {'cap': {'r': (0, 720, 0), 'p': (0, 0, 0)}})], ends=True)
s.move('BRIAREUS', 3, [(0, {**IN, **turning(0)}), (0.5, {'buck': (8, 0, 0), 'lid_left': (50, 0, 0), 'lid_right': (50, 0, 0)}), (1.6, {'buck': (10, 0, 0), 'lid_left': (50, 0, 0), 'lid_right': (50, 0, 0)}), (1.75, {**IN, 'buck': (-6, 0, 0)}), (2.1, {**hands(0, 1.6), 'lid_left': (-40, 0, 0), 'lid_right': (-40, 0, 0), 'buck': (18, 0, 0)}), (3, {**hands(0), 'buck': (12, 0, 0), 'lid_left': (-20, 0, 0), 'lid_right': (-20, 0, 0)})], ends=True)
s.move('HANDS', 8, [(8 * i / 8, {**hands(i / 8), **turning(-45 * i), 'buck': (12 + 2 * math.sin(math.pi * i / 4), 0, 0)}) for i in range(9)], loop=True)
s.move('FLOUR', 2.6, [(0, hands(0)), (0.5, {**hands(0), 'arm_sack': {'r': (0, 40, -10), 's': (1, 1, 1)}, 'fore_sack': (0, 20, 40), 'buck': (6, 10, 0)}), (1.4, {'arm_sack': {'r': (0, 60, 60), 's': (1, 1, 1)}, 'fore_sack': (0, 10, 60), 'buck': (0, 18, 0)}), (1.55, {'arm_sack': {'r': (0, -70, 10), 's': (1, 1, 1)}, 'fore_sack': (0, -20, 0), 'buck': (20, -14, 0)}), (1.95, {'arm_sack': {'r': (0, -80, -20), 's': (1, 1, 1)}, 'buck': (16, -10, 0)}), (2.6, {**hands(0), 'buck': (12, 0, 0)})], ends=True)
s.move('PALM', 2.2, [(0, hands(0)), (0.45, {'arm_free': {'r': (0, 30, 40), 's': (1, 1, 1)}, 'fore_free': (0, 0, 50), 'hand_free': (0, 0, 40)}), (0.95, {'arm_free': {'r': (0, 30, 66), 's': (1, 1, 1)}, 'fore_free': (0, 0, 40), 'hand_free': (-90, 0, 50)}), (1.1, {'arm_free': {'r': (0, -20, 80), 's': (1, 1, 1)}, 'fore_free': (0, 0, 10), 'hand_free': (-90, 0, -20)}), (1.6, {'arm_free': {'r': (0, -30, 60), 's': (1, 1, 1)}, 'fore_free': (0, -40, 40)}), (2.2, hands(0))], ends=True)
# It bows till its sails lie flat, and mows.
s.move('MOWING', 6, [(0, {**hands(0), **turning(0)}), (0.7, {**hands(0, 1.8), 'buck': (-10, 0, 0)}), (1.95, {**hands(0, 0.4), 'buck': (72, 0, 0), 'body': {'p': (0, -6, 10)}, **turning(-30)}), (2.05, turning(-40)), (4.6, {'buck': (74, 0, 0), 'body': {'p': (0, -6, 10)}, **turning(-760)}), (5.4, {'buck': (20, 0, 0), 'body': {'p': (0, 0, 0)}, **turning(-800)}), (6, {**hands(0), 'buck': (12, 0, 0), **turning(-810)})], ends=True)
s.move('DEATH', 6, [(0, {**hands(0), **turning(0)}), (0.4, {**hands(0.3, 1.8), 'buck': (-10, 0, 6), **turning(-120)}), (1.2, {**turning(-200), 'buck': (4, 0, -8), 'cap': {'r': (0, 10, 4), 'p': (0, 2, 0)}}), (2.2, {**fold(0.5), **turning(-230), 'buck': (-3, 0, 6)}), (2.8, {**fold(0.98), 'buck': (0, 0, -3)}), (3.0, {**fold(1), 'cap': {'r': (4, 14, -6), 'p': (0, 4, 0)}}), (3.4, {'cap': {'r': (6, 16, 9), 'p': (0, -3, 0)}, 'buck': (3, 0, 2), 'lid_left': (54, 0, 0), 'lid_right': (54, 0, 0)}),
                    (6, {**fold(1), **{f'arm_{j}': {'s': (1, 1, 1), 'r': (0, 0, 40 if JOB[j][0] == 'left' else -40)} for j in JOB}, **{f'fore_{j}': (0, 0, 20 if JOB[j][0] == 'left' else -20) for j in JOB}, **turning(-238), 'cap': {'r': (6, 16, 9), 'p': (0, -3, 0)}, 'buck': (3, 0, 2), 'lid_left': (54, 0, 0), 'lid_right': (54, 0, 0)})], ends=True)
hide = [(0.0, 0.01, 0.01, 0.01)]
for name, *_, tracks in s.moves:
    if name in ('TURN', 'TAIL_POLE', 'CHAFF', 'SIT', 'SHRUG', 'RISE'):
        for j in JOB: tracks[(f'arm_{j}', 's')] = hide
    if name not in ('FLOUR',): tracks[('sack', 's')] = hide
s.settle(but=('TURN',))
MADE = [s]
