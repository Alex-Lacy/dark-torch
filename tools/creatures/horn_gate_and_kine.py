"""Yesod's two bosses: the Lean Kine out of the tide, with the fat cow they want, and the Keeper of the Horn Gate. All at half size."""
from sculpt import *

HIDE = hexes('1f1b1c 2f2a2a 443c3a 5b504b 74675e 8d7f73 a89a8b')
WET = hexes('17161a 232329 32323a 45444c 5a5960')
BONE = hexes('6a6055 8c8172 aca08d cbc0ab e4dcc9 f4efe2')
STUMP = hexes('2b2622 443c34 62574a 81745f')
TONGUE = hexes('3a141c 5f2430 8a3b47 b0596a cf8390')
CREAM = hexes('9a8f86 bdb2a6 d8cfc3 ebe5db f6f3ec ffffff')
PINK = hexes('8f5c58 b57d76 d39e95 e8bfb5')

hide = skin(HIDE, veins=HIDE[:2], rough=0.9)
bone = horn(BONE, along='x', ring=4, base=3)
rag = cloth(WET, folds=1.3, torn=5, down=1.2)
hoof = horn(STUMP, base=1)


def starved(p):
    """Hide sucked in between the ribs, and a bright line where it's stretched over each."""
    if p.face not in ('left', 'right'):
        return hide(p)
    k = (p.Z + 40) % 3
    t = 3.4 + p.light + 0.7 * p.noise(p.X, p.Y, p.Z, 4)
    if k == 0: return pick(BONE, 1.6 + 0.8 * p.noise(p.X, p.Y, p.Z, 3)) if p.noise(p.X, p.Y, p.Z, 5) > 0.1 else pick(HIDE, t + 2)
    return pick(HIDE, t - (2.4 if k == 1 else 1.4))


def tail(s, parent, at, mat, tuft, long=12):
    s.part('tail', parent, at, (-0.5, 0, 0, 1, long, 1, mat), rot=(12, 0, 0))
    s.part('tuft', 'tail', (0, long, 0), (-1, 0, -0.5, 2, 5, 2, tuft))


s = Sculpt('LeanKine', 'yesod/lean_kine', seed=41, note='A cow four blocks high that has eaten everything and is no fatter: hide hung wet on a rack of bones.')
s.part('body', None, (0, -2, 0))
s.part('fore', 'body', (0, 0, -8), (-3.5, -4, -2, 7, 10, 10, starved), (-4.5, -5, -4, 9, 11, 5, hide), (-1, -7, -3, 2, 3, 11, bone), *[(-1.5, -7.7, -2 + i * 3, 3, 2, 1, bone) for i in range(4)],
       (-4, 5, -1, 8, 7, 1, rag), *[(k, -4 + i * 0.4, 1.5 + i * 3, 1, 10 - i, 1, bone) for i in range(3) for k in (3.2, -4.2)])
s.part('aft', 'body', (0, 0, 8), (-3, -4, -8, 6, 8, 9, starved), (-4, -4, 0, 8, 8, 5, hide), (-1, -7, -8, 2, 3, 13, bone), *[(-1.5, -7.7, -7 + i * 3, 3, 2, 1, bone) for i in range(4)],
       (-7, -5, 0, 14, 3, 3, bone), (-6, -4.5, 3, 12, 2, 2, hide), *[(k, -3.5 + i * 0.5, -7 + i * 3, 1, 8 - i, 1, bone) for i in range(2) for k in (2.8, -3.8)])
s.both('flap', 'aft', (6.4, -3, 1), (0, 0, -7, 0.1, 13, 11, rag), rot=(0, 0, -5))
s.both('skirt', 'fore', (4.4, 2, 2), (0, 0, -3, 0.1, 11, 9, rag), rot=(0, 0, -4))
tail(s, 'aft', (0, -4, 5), hide, rag)
s.part('neck', 'fore', (0, -3, -3), (-2, -3, -13, 4, 6, 14, hide), (-0.5, -4, -12, 1, 2, 13, bone), (-0.05, 2, -12, 0.1, 7, 14, rag), rot=(18, 0, 0))
s.part('head', 'neck', (0, -0.5, -12), (-3, -3, -6, 6, 6, 7, hide), (-2, -2.2, -13, 4, 4, 8, skin(BONE, base=2.6, rough=0.9)), (-2.5, -2.6, -14, 5, 4, 2, hide), (-3.4, -3.6, -4, 7, 2, 2, bone), rot=(12, 0, 0))
s.both('stump', 'head', (2.8, -3, -1), (0, -2, -1, 2, 2, 2, hoof), (1, -3, -1, 1, 2, 2, hoof), rot=(0, 0, 14))
s.both('ear', 'head', (3, -1.5, 0), (0, -0.5, -1, 5, 1, 3, hide), rot=(0, -14, 32))
s.part('jaw', 'head', (0, 2, -3), (-1.6, 0, -10, 3, 2, 11, skin(BONE, base=2, rough=0.9)), *[(-1.4 + i, -0.8, -9.8, 0.8, 1, 1, bone) for i in range(3)])
s.part('tongue', 'head', (0, 1.6, -9), (-1, -0.5, -8, 2, 1, 8, skin(TONGUE, base=2.6)), (-1.5, -0.6, -9, 3, 1, 2, skin(TONGUE, base=3)))
for side in ('right', 'left'):
    s.paint('head', 0, side, 2 if side == 'left' else 2, 1, ['###', '#.#', '###'], {'#': (12, 10, 12), '.': (12, 10, 12)})
s.paint('head', 2, 'front', 0, 1, ['#...#', '#...#'], {'#': (16, 12, 14)})
s.both('front_leg', 'fore', (3.2, 5, -1), (-1.5, -2, -1.5, 3, 12, 3, hide), (1, -2, -1, 1, 11, 2, bone))
s.both('front_shin', 'front_leg_{}', (0, 10, 0), (-2, -1.5, -2, 4, 3, 4, bone), (-1, 1, -1, 2, 8, 2, hide), (-1.5, 9, -2, 3, 2, 4, hoof))
s.both('hind_leg', 'aft', (3.6, 3, 1), (-1.5, -3, -2.5, 3, 12, 5, hide), rot=(-14, 0, 0))
s.both('hind_shin', 'hind_leg_{}', (0, 8.5, 1), (-1.5, -1, -1.5, 3, 3, 4, bone), (-1, 1, -0.5, 2, 9, 2, hide), (-1.5, 10, -2, 3, 2, 4, hoof), rot=(14, 0, 0))

NO = {'tongue': {'s': (0.01, 0.01, 0.01)}}
OUT = lambda z: {'s': (1.2, 1.2, z)}


def legs(fl, fr, hl, hr, shins=(0, 0, 0, 0)):
    n = ('front_leg_left', 'front_leg_right', 'hind_leg_left', 'hind_leg_right')
    return {**{k: (v, 0, 0) for k, v in zip(n, (fl, fr, hl, hr))}, **{k.replace('leg', 'shin'): (v, 0, 0) for k, v in zip(n, shins)}}


def gait(seconds, a, extra):
    return [(0, {**NO, **legs(a, -a, -a, a, (0, 6, 6, 0)), **extra(0)}), (seconds / 4, {**legs(0, 0, 0, 0, (34, 0, 0, 30)), **extra(1)}), (seconds / 2, {**legs(-a, a, a, -a, (6, 0, 0, 6)), **extra(2)}),
            (seconds * 3 / 4, {**legs(0, 0, 0, 0, (0, 34, 30, 0)), **extra(3)}), (seconds, {**NO, **legs(a, -a, -a, a, (0, 6, 6, 0)), **extra(0)})]


s.move('IDLE', 5, [(0, {**NO, 'neck': (0, 0, 0), 'head': (0, 0, 0), 'jaw': (3, 0, 0), 'tail': (0, 0, 0), 'fore': (0, 0, 0)}), (0.7, {'jaw': {'r': (7, 8, 0), 'p': (1, 0, 0)}, 'tail': (0, 0, 14)}), (1.4, {'jaw': {'r': (3, -8, 0), 'p': (-1, 0, 0)}, 'neck': (-3, 3, 0)}), (2.1, {'jaw': {'r': (7, 8, 0), 'p': (1, 0, 0)}, 'tail': (4, 0, -12)}),
                        (2.8, {'jaw': (2, 0, 0), 'neck': (-14, -4, 0), 'head': (-22, 0, 4)}), (3.8, {'neck': (-16, 5, 0), 'head': (-26, 0, -5), 'fore': (-1.5, 0, 0)}), (5, {**NO, 'neck': (0, 0, 0), 'head': (0, 0, 0), 'jaw': (3, 0, 0), 'tail': (0, 0, 0), 'fore': (0, 0, 0)})], loop=True)
s.move('MOVE', 1.4, gait(1.4, 24, lambda i: {'fore': ((2, 0, 2, 0)[i], 0, (3, 0, -3, 0)[i]), 'aft': (0, 0, (-4, 0, 4, 0)[i]), 'neck': ((8, 2, 8, 2)[i], (4, 0, -4, 0)[i], 0), 'tail': (0, 0, (8, 0, -8, 0)[i])}), loop=True)
# Eating: down on its knees with its neck flat along the ground and its rump in the air.
KNEEL = {'body': {'r': (24, 0, 0), 'p': (0, -9, 0)}, 'front_leg_left': (-82, 0, 0), 'front_leg_right': (-82, 0, 0), 'front_shin_left': (120, 0, 0), 'front_shin_right': (120, 0, 0), 'hind_leg_left': (-26, 0, 0), 'hind_leg_right': (-26, 0, 0), 'hind_shin_left': (4, 0, 0), 'hind_shin_right': (4, 0, 0)}
at = lambda y, j, z: {'neck': {'r': (-34, y, 0), 'p': (0, 0, z)}, 'head': (-10 + j, y * 0.6, 0), 'jaw': {'r': (j * 1.6, y * 0.5, 0), 'p': (y * 0.06, 0, 0)}}
s.move('FEED', 1.6, [(0, {**NO, **KNEEL, **at(0, 0, 0), 'tail': (30, 0, 0)}), (0.4, at(7, 11, -1.5)), (0.6, {**at(6, 1, 1.5), 'aft': (0, 0, 4)}), (1.0, at(-7, 11, -1.5)), (1.2, {**at(-6, 1, 1.5), 'aft': (0, 0, -4), 'tail': (30, 0, 16)}), (1.6, {**NO, **KNEEL, **at(0, 0, 0), 'tail': (30, 0, 0)})], loop=True)
# Going for somebody: chin tucked and shoulders up.
HUNCH = {'fore': (9, 0, 0), 'aft': (-3, 0, 0), 'neck': (-26, 0, 0), 'head': (52, 0, 0), 'front_leg_left': (-6, 0, 0), 'front_leg_right': (-10, 0, 0)}
s.move('TONGUE', 1.8, [(0, NO), (0.3, {**HUNCH, 'jaw': {'r': (8, 6, 0), 'p': (1.4, 0, 0)}}), (0.7, {'neck': (-34, 0, 0), 'head': (58, 0, 0), 'jaw': {'r': (20, 14, 0), 'p': (3.4, 0, 0)}, 'fore': (7, 0, 0)}), (0.92, {'neck': (-36, 0, 0), 'head': (56, 0, 0), 'tongue': {'s': (0.01, 0.01, 0.01)}}),
                          (1.0, {'neck': (2, 0, 0), 'head': (-22, 0, 0), 'jaw': {'r': (34, 4, 0), 'p': (1, 0, 0)}, 'tongue': OUT(5), 'fore': (12, 0, 0)}), (1.12, {'neck': (4, 0, 0), 'head': (-22, 0, 0), 'tongue': OUT(5.2)}), (1.4, {'neck': (0, 0, 0), 'head': (6, 0, 0), 'tongue': {'s': (1, 1, 0.8)}, 'jaw': {'r': (14, 0, 0), 'p': (0, 0, 0)}}), (1.5, NO), (1.8, {**NO, 'jaw': (0, 0, 0)})])
s.move('LICK', 2.1, [(0, NO), (0.5, {'fore': (-10, 0, 0), 'aft': (2, 0, 0), 'neck': (-66, 0, 0), 'head': (28, 0, 0), 'jaw': {'r': (10, 8, 0), 'p': (2, 0, 0)}, 'front_leg_left': (10, 0, 0), 'front_leg_right': (10, 0, 0)}), (1.1, {'neck': (-78, 0, 0), 'head': (36, 0, 0), 'jaw': {'r': (24, 14, 0), 'p': (3.4, 0, 0)}}), (1.22, NO),
                        (1.3, {'neck': (-50, 0, 0), 'head': (-10, 0, 0), 'jaw': {'r': (36, 2, 0), 'p': (0, 0, 0)}, 'tongue': OUT(8), 'fore': (-14, 0, 0)}), (1.45, {'tongue': OUT(8)}), (1.75, {'tongue': {'s': (1, 1, 0.8)}, 'neck': (-34, 0, 0)}), (1.82, NO), (2.1, {**NO})])
side = lambda y, n=44, h=-2: {'neck': (n, y, 0), 'head': (h, y * 0.3, y * 0.5)}
s.move('CROP', 1.8, [(0, NO), (0.35, {**side(46), 'fore': (13, 10, 0), 'jaw': (6, 0, 0), 'front_leg_left': (-12, 0, 0), 'front_leg_right': (-16, 0, 0), 'front_shin_left': (0, 0, 0), 'front_shin_right': (0, 0, 0)}), (0.95, {**side(56), 'fore': (14, 14, 0), 'jaw': (26, 0, 0)}), (1.02, {**side(50), 'jaw': (28, 0, 0)}),
                        (1.12, {**side(-30, 46), 'fore': (14, -8, 0), 'jaw': (8, 0, 0)}), (1.22, {**side(-54, 44), 'fore': (13, -13, 0), 'jaw': (0, 0, 0)}), (1.4, {**side(-48, 42), 'jaw': (4, 0, 0)}), (1.8, {})])
s.move('CROP_BACK', 1.6, [(0, NO), (0.25, {**side(-50), 'fore': (13, -12, 0), 'jaw': (8, 0, 0), 'front_leg_right': (-24, 0, 0), 'front_leg_left': (8, 0, 0), 'hind_leg_left': (-12, 0, 0)}), (0.74, {**side(-58), 'fore': (14, -15, 0), 'jaw': (26, 0, 0)}), (0.82, {**side(-50), 'jaw': (28, 0, 0)}), (0.91, {**side(28, 46), 'fore': (14, 8, 0), 'jaw': (8, 0, 0)}),
                             (1.02, {**side(54), 'fore': (13, 12, 0), 'jaw': (0, 0, 0)}), (1.2, {**side(46), 'jaw': (4, 0, 0)}), (1.6, {})])


def lean(name, when, k):
    """k 1 falls on its left. The hip on that side drops, and it waits there long enough to be seen, and goes over."""
    x, o = ('left', 'right') if k > 0 else ('right', 'left')
    # On its side, the legs out stiff.
    over = {'body': {'r': (0, 0, 84 * k), 'p': (14 * k, -13, 0)}, 'neck': (4, 0, 10 * k), 'head': (0, 0, 14 * k), f'front_leg_{x}': (-16, 0, 0), f'hind_leg_{x}': (12, 0, 0), f'front_leg_{o}': (-26, 0, 12 * k), f'hind_leg_{o}': (-8, 0, 14 * k), 'aft': (0, 0, 0), 'fore': (0, 0, 0)}
    s.move(name, when, [(0, NO), (0.3, {'aft': (0, 0, 13 * k), 'body': {'r': (0, 0, 5 * k), 'p': (-2 * k, 0, 0)}, 'neck': (-14, 14 * k, 0), 'head': (26, 0, 0), f'hind_leg_{x}': (-12, 0, 0), f'hind_shin_{x}': (30, 0, 0)}), (when - 0.3, {'aft': (0, 0, 17 * k), 'body': {'r': (0, 0, 11 * k), 'p': (-3 * k, -1, 0)}, 'neck': (-20, 18 * k, 0), f'hind_leg_{x}': (-14, 0, 0), f'hind_shin_{x}': (36, 0, 0)}),
                        (when - 0.12, {'body': {'r': (0, 0, 40 * k), 'p': (6 * k, -4, 0)}}), (when, {**over, f'hind_shin_{x}': (0, 0, 0)})], ends=True)


for x, k in (('LEFT', 1), ('RIGHT', -1)):
    lean('LEAN_' + x, 1.2, k)
    lean('PRESS_' + x, 1.5, k)
    a, b = ('left', 'right') if k > 0 else ('right', 'left')
    s.move('HEAVE_' + x, 2.5, [(0.35, {'neck': (-20, 0, -30 * k), 'head': (-10, 0, 0), f'front_leg_{b}': (-40, 0, 0)}), (0.6, {'neck': (6, 0, 12 * k)}), (0.95, {'neck': (-30, 0, -44 * k), 'body': {'r': (0, 0, 74 * k), 'p': (13 * k, -11, 0)}}), (1.15, {'neck': (4, 0, 8 * k), 'body': {'r': (0, 0, 82 * k), 'p': (14 * k, -13, 0)}}),
                                  (1.6, {'body': {'r': (14, 0, 34 * k), 'p': (6 * k, -12, 0)}, 'neck': (-36, 0, -30 * k), 'front_leg_left': (-70, 0, 0), 'front_leg_right': (-70, 0, 0), 'front_shin_left': (110, 0, 0), 'front_shin_right': (110, 0, 0)}), (2.0, {'body': {'r': (16, 0, 6 * k), 'p': (0, -7, 0)}, 'neck': (-10, 0, 0), 'front_leg_left': (-70, 0, 0), 'front_leg_right': (-30, 0, 0), 'front_shin_left': (100, 0, 0), 'front_shin_right': (20, 0, 0)}),
                                  (2.3, {'body': {'r': (4, 0, -4 * k), 'p': (0, -1, 0)}, 'front_leg_left': (-20, 0, 0), 'front_shin_left': (24, 0, 0)}), (2.5, {})], begins='LEAN_' + x)
s.move('LOW', 2.0, [(0, NO), (0.45, {'fore': (-8, 0, 0), 'neck': (-84, 0, 0), 'head': (-14, 0, 0), 'jaw': (4, 0, 0), 'front_leg_left': (8, 0, 0), 'front_leg_right': (8, 0, 0)}), (0.6, {'neck': (-90, 0, 0), 'head': (-24, 0, 0), 'jaw': (30, 0, 0)}), (1.1, {'neck': (-88, 3, 0), 'head': (-22, 0, 3), 'jaw': (34, 0, 0)}), (1.6, {'neck': (-90, -3, 0), 'head': (-25, 0, -3), 'jaw': (28, 0, 0), 'fore': (-9, 0, 0)}), (2.0, {})])
s.move('LIFT', 3.0, [(0, NO), (0.6, {'neck': (-52, 0, 0), 'head': (10, 0, 0)}), (1.6, {'neck': (-54, 0, 0), 'head': (12, 0, 0)}), (2.0, {'neck': (34, 0, 0), 'head': (18, 0, 0), 'fore': (6, 0, 0)}), (2.6, {'neck': (36, 0, 0), 'head': (20, 0, 0), 'fore': (6, 0, 0)}), (3.0, {})])
s.move('GRAZE', 1.0, gait(1.0, 30, lambda i: {'fore': (14, 0, (3, 0, -3, 0)[i]), 'neck': (42, (30, 0, -30, 0)[i], 0), 'head': (-4, (12, 0, -12, 0)[i], (14, 0, -14, 0)[i]), 'jaw': ((4, 24, 4, 24)[i], 0, 0), 'aft': (0, 0, (-3, 0, 3, 0)[i])}), loop=True)
# It goes in at the middle like an empty sack, still on its feet, and then falls open.
IN = lambda a: {'fore': {'r': (-a, 0, 0), 'p': (0, -a * 0.12, a * 0.05)}, 'aft': {'r': (a, 0, 0), 'p': (0, -a * 0.12, -a * 0.05)}, 'front_leg_left': (a * 0.9, 0, 0), 'front_leg_right': (a * 0.9, 0, 0), 'hind_leg_left': (-a * 0.9, 0, 0), 'hind_leg_right': (-a * 0.9, 0, 0)}
s.move('DEATH', 3.4, [(0, NO), (0.4, {**IN(0), 'neck': (-30, 0, 0), 'head': (-8, 0, 0), 'jaw': (24, 0, 0)}), (1.0, {**IN(24), 'neck': (0, 0, 0)}), (1.5, {**IN(34), 'neck': (30, 0, 6), 'head': (14, 0, 10), 'jaw': (10, 0, 0)}), (2.0, {**IN(36), 'neck': (40, 0, 10), 'body': {'s': (1, 1, 1)}}),
                         (2.4, {'front_leg_left': (30, 0, -62), 'front_leg_right': (30, 0, 62), 'hind_leg_left': (-30, 0, -62), 'hind_leg_right': (-30, 0, 62), 'body': {'s': (1.1, 0.8, 1.05), 'p': (0, -14, 0)}, 'fore': {'r': (-10, 0, 0), 'p': (0, -2, 0)}, 'aft': {'r': (10, 0, 0), 'p': (0, -2, 0)}, 'neck': (16, 0, 20)}),
                         (2.7, {'front_leg_left': (10, 0, -84), 'front_leg_right': (10, 0, 84), 'hind_leg_left': (-10, 0, -84), 'hind_leg_right': (-10, 0, 84), 'body': {'s': (1.25, 0.34, 1.12), 'p': (0, -17, 0)}, 'fore': (0, 0, 0), 'aft': (0, 0, 0), 'neck': (-14, 0, 24), 'head': (0, 0, 20)}), (3.4, {'body': {'s': (1.3, 0.26, 1.14), 'p': (0, -18, 0)}, 'neck': (-14, 0, 26), 'head': (0, 0, 24)})], ends=True)
# Its tongue is only there when it's out.
for name, seconds, loop, tracks in s.moves:
    if name not in ('TONGUE', 'LICK'): tracks[('tongue', 's')] = [(0.0, 0.01, 0.01, 0.01), (seconds, 0.01, 0.01, 0.01)]
s.settle(leave=('tongue',), stick=('FEED', 'LEAN_LEFT', 'LEAN_RIGHT', 'PRESS_LEFT', 'PRESS_RIGHT', 'HEAVE_LEFT', 'HEAVE_RIGHT', 'DEATH'))
kine = s

# ---- The fat cow: round, white and slow. At half size too, and no higher than a cow is. ----
fat_ = fur(CREAM, base=3.4, shag=0.6)


def spots(p):
    return pick(hexes('8d7a6b a48f7e bba793'), 1 + p.noise(p.X, p.Y, p.Z, 3)) if p.noise(p.X, p.Y + 20, p.Z, 9) > 0.42 else fat_(p)


f = Sculpt('FatKine', 'yesod/fat_kine', seed=42, note='A cow out of the plenty: as round as a cow can be.')
f.part('body', None, (0, 13, 0), *ball((0, -1, 0), 18, 15, 25, 7, spots), (-3, 6, 4, 6, 2, 5, skin(PINK)), *[(k, 7.6, z, 1, 2, 1, skin(PINK, base=2.4)) for k in (-2, 1) for z in (5, 7)])
tail(f, 'body', (0, -5, 12), fat_, spots, 6)
f.part('neck', 'body', (0, -3, -10), (-3.5, -3, -6, 7, 8, 8, fat_), (-1.5, 4, -5, 3, 3, 6, fat_))
f.part('head', 'neck', (0, -1, -5), (-3.5, -4, -6, 7, 7, 7, spots), (-3, -1, -9, 6, 4, 4, skin(PINK, base=2.2)))
f.part('jaw', 'head', (0, 2.6, -4), (-2.5, 0, -4, 5, 1, 6, skin(PINK, base=1.8)))
f.both('horn', 'head', (3, -3.5, -2), (0, -1, -1, 3, 2, 2, horn(BONE, along='x', base=3)), (2, -3, -1, 1, 3, 2, horn(BONE, base=4)))
f.both('ear', 'head', (3.4, -2, -1), (0, -0.5, -1, 4, 1, 2, fat_), rot=(0, -10, 20))
for side_ in ('right', 'left'): f.paint('head', 0, side_, 1 if side_ == 'right' else 4, 2, ['##', '#.'] if side_ == 'right' else ['##', '.#'], {'#': (32, 24, 26), '.': (230, 226, 220)})
f.paint('head', 1, 'front', 1, 1, ['#..#'], {'#': (120, 66, 66)})
for n, z in (('front', -7), ('hind', 7)): f.both(n + '_leg', 'body', (5, 4, z), (-2, 0, -2, 4, 6, 4, fat_), (-2, 5, -2, 4, 2, 4, hoof))
f.move('IDLE', 4, [(0, {'jaw': (2, 0, 0), 'neck': (0, 0, 0), 'tail': (0, 0, 0), 'body': {'s': (1, 1, 1)}}), (0.5, {'jaw': (10, 8, 0)}), (1, {'jaw': (2, -8, 0), 'tail': (0, 0, 20)}), (1.5, {'jaw': (10, 8, 0)}), (2, {'jaw': (2, -6, 0), 'neck': (4, 8, 0), 'tail': (0, 0, -18), 'body': {'s': (1.02, 0.99, 1)}}), (3, {'jaw': (8, 6, 0), 'neck': (2, -5, 0)}), (4, {'jaw': (2, 0, 0), 'neck': (0, 0, 0), 'tail': (0, 0, 0), 'body': {'s': (1, 1, 1)}})], loop=True)
wad = lambda a, r: {'front_leg_left': (a, 0, 0), 'front_leg_right': (-a, 0, 0), 'hind_leg_left': (-a, 0, 0), 'hind_leg_right': (a, 0, 0), 'body': (0, 0, r), 'neck': (abs(r) * 0.8, 0, -r)}
f.move('MOVE', 1.2, [(0, wad(24, 0)), (0.3, wad(0, 5)), (0.6, wad(-24, 0)), (0.9, wad(0, -5)), (1.2, wad(24, 0))], loop=True)
f.move('EATEN', 1.0, [(0.3, {'neck': (-30, 0, 0), 'jaw': (24, 0, 0), 'body': {'p': (0, 1, 0)}}), (0.7, {'body': {'s': (0.8, 0.8, 0.8), 'p': (0, 1, 0)}, 'neck': (-10, 0, 0)}), (1.0, {'body': {'s': (0.05, 0.05, 0.05), 'p': (0, 4, 0)}})], ends=True)
f.settle()

# ---- The Keeper ----
AMBER = hexes('2a170c 44260f 673b17 8f5923 b57d38 d5a45a edca8a fae7bd')
KNEE = hexes('1f130c 35200f 52341a 74502b')
LIGHT = hexes('ffcf86 ffe6b4 fff8e4')


def thin(p):
    """Horn you can nearly see through: grain running along it, dark at the edges and lit from inside."""
    n = p.noise(p.X * 0.7, p.Y * 0.35, p.Z * 0.7, 3)
    t = 3.7 + p.light * 0.7 + 1.3 * n - (1.3 if p.edge else 0) + 0.5 * p.noise(p.X * 2, p.Y * 0.2, p.Z * 2, 1.5)
    return pick(AMBER, t + p.r.uniform(-0.2, 0.2))


ringed = horn(AMBER, ring=4, base=4)
lamp = lit(lambda p: pick(LIGHT, 1 + p.noise(p.X, p.Y, p.Z, 2) - (0.8 if p.edge else 0)))
g = Sculpt('KeeperOfTheHornGate', 'yesod/horn_gate_keeper', seed=43, note='A lean beast of horn, whose own horns go up and meet: head on, it is a gate.')
g.part('body', None, (0, -1, 0), (-5, -7, -14, 10, 13, 13, thin), (-3.5, -4, -2, 7, 8, 10, thin), (-4.5, -6, 7, 9, 10, 8, thin), (-1, -8.5, -13, 2, 2, 27, ringed), *[(k, -5.5, -12.5 + i * 3, 1, 11 - i, 1, ringed) for i in range(4) for k in (4.6, -5.6)], (-2, 5, -13, 4, 2, 8, ringed))
g.part('tail', 'body', (0, -4, 14), (-0.5, 0, -0.5, 1, 14, 1, ringed), rot=(20, 0, 0))
g.part('neck', 'body', (0, -4, -12), (-2.5, -13, -3, 5, 15, 6, thin), (-3.5, -4, -3.5, 7, 7, 7, thin), rot=(24, 0, 0))
g.part('throat', 'neck', (0, 0, -3), (-1.5, -11, -0.4, 3, 11, 1, lamp))
g.part('head', 'neck', (0, -12, 0), (-3, -4, -4, 6, 6, 8, thin), (-2, -2, -10, 4, 4, 7, thin), (-1.5, -2.6, -9, 3, 1, 6, ringed), rot=(-6, 0, 0))
g.both('ear', 'head', (3, -2, 2), (0, -0.5, -1, 4, 1, 2, thin), rot=(0, -20, -16))
for side_ in ('right', 'left'): g.paint('head', 0, side_, 2 if side_ == 'right' else 4, 2, ['ww', 'ww'], {'w': LIGHT[2]}, 'w')
# Each leaf goes straight up, stands off the other, and leans to it in a point.
across_ = lambda t: 11 * math.sin(min(1, t * 2.4) * math.pi / 2) - 13.2 * max(0, (t - 0.3) / 0.7) ** 2.4
for side_, k in (('left', 1), ('right', -1)):
    g.part(f'leaf_{side_}', 'head', (2.4 * k, -4, 0), rot=(-18, 0, 0))
    N = 11
    for i in range(N):
        a, b = i / N, (i + 1) / N
        dx, dy = across_(b) - across_(a), 38 / N
        w = 4 - round(2.6 * a)
        g.part(f'horn_{i}_{side_}', f'leaf_{side_}', (k * across_(a), -38 * a, 0), (-w / 2, -math.hypot(dx, dy) - 0.5, -w / 2, w, math.hypot(dx, dy) + 1, w, ringed if i < 8 else horn(AMBER, base=6)), rot=(0, 0, math.degrees(math.atan2(dx, dy)) * k))
g.both('front_leg', 'body', (3.4, 3, -10), (-1.5, -3, -2, 3, 13, 4, thin))
g.both('front_shin', 'front_leg_{}', (0, 9.5, 0), (-1.5, -1, -1.5, 3, 2, 3, ringed), (-1, 1, -1, 2, 10, 2, thin), (-1.5, 10.5, -2, 3, 2, 4, skin(KNEE)))
g.both('hind_leg', 'body', (3.2, 2, 11), (-1.5, -4, -2.5, 3, 13, 5, thin), rot=(-16, 0, 0))
g.both('hind_shin', 'hind_leg_{}', (0, 9, 1), (-1.5, -1, -1.5, 3, 3, 3, ringed), (-1, 1, -1, 2, 11, 2, thin), (-1.5, 11.3, -2, 3, 2, 4, skin(KNEE)), rot=(16, 0, 0))


def leaves(l, r=None, x=0): return {'leaf_left': (x, 0, l), 'leaf_right': (x, 0, -(l if r is None else r))}
def four(fl, fr, hl, hr, shins=(0, 0, 0, 0)): return legs(fl, fr, hl, hr, shins)
DIM, OPENED = {'throat': {'s': (0.5, 0.7, 0.6)}}, {'throat': {'s': (1.7, 1.15, 1.6)}}
still_ = {**leaves(0), 'neck': (0, 0, 0), 'body': {'p': (0, 0, 0)}, 'tail': (0, 0, 0), 'head': (0, 0, 0), **DIM}
g.move('IDLE', 4, [(0, still_), (1.0, {**leaves(1.5), 'neck': (-2, 4, 0)}), (2.0, {**leaves(-1), 'body': {'p': (0, -0.5, 0)}, 'neck': (1, 0, 0), 'tail': (6, 0, 8), 'head': (3, 0, 0)}), (3.0, {**leaves(1), 'neck': (-1, -5, 0), 'tail': (0, 0, -6)}), (4, still_)], loop=True)
st = lambda i: {'body': {'p': (0, (0, 0.8, 0, 0.8)[i], 0), 'r': (0, 0, (1.2, 0, -1.2, 0)[i])}, 'neck': ((3, -2, 3, -2)[i], 0, (-1, 0, 1, 0)[i]), 'tail': (0, 0, (6, 0, -6, 0)[i])}
g.move('MOVE', 1.3, [(0, {**DIM, **four(26, -26, -24, 24, (0, 8, 6, 0)), **st(0)}), (0.325, {**four(0, 0, 0, 0, (40, 0, 0, 34)), **st(1)}), (0.65, {**four(-26, 26, 24, -24, (8, 0, 0, 6)), **st(2)}), (0.975, {**four(0, 0, 0, 0, (0, 40, 34, 0)), **st(3)}), (1.3, {**DIM, **four(26, -26, -24, 24, (0, 8, 6, 0)), **st(0)})], loop=True)
# Each of these is over at once, and then held, since the body only ever arrives.
g.move('CROSS', 0.8, [(0, {**DIM, 'body': {'r': (7, 0, 0), 'p': (0, 2, 0)}, 'neck': (-12, 0, 0), **leaves(-4, x=-10), **four(-58, -44, 48, 60, (4, 10, 12, 0)), 'tail': (60, 0, 0)}), (0.12, {'body': {'r': (-6, 0, 0), 'p': (0, -2, 0)}, 'neck': (10, 0, 0), **leaves(-6, x=8), **four(-40, -30, -30, -18, (0, 0, 24, 20)), 'tail': (-6, 0, 0)}), (0.3, {**leaves(-3, x=0), 'neck': (2, 0, 0)}), (0.8, {**DIM, **four(-30, -14, -16, 8, (0, 0, 10, 0)), 'body': {'r': (-2, 0, 0), 'p': (0, -1, 0)}})], ends=True)
g.move('CLOSE', 0.8, [(0, {**DIM, **leaves(52), 'neck': (-14, 0, 0), 'body': {'r': (-5, 0, 0), 'p': (0, 0, 2)}}), (0.1, {**leaves(-11), 'neck': (38, 0, 0), 'head': (6, 0, 0), 'body': {'r': (9, 0, 0), 'p': (0, -3, -4)}, **four(-24, -10, 14, 20, (6, 0, 0, 0))}), (0.18, leaves(-3)), (0.27, leaves(-9)), (0.8, {**DIM, **leaves(-7), 'neck': (34, 0, 0), 'head': (4, 0, 0), 'body': {'r': (8, 0, 0), 'p': (0, -3, -3)}, **four(-24, -10, 14, 20, (6, 0, 0, 0))})], ends=True)
g.move('SWING', 0.9, [(0, {**DIM, **leaves(4, 60), 'neck': (14, -30, 0), 'body': (0, -10, 0)}), (0.15, {**leaves(0, 82), 'neck': (24, 40, 0), 'body': (4, 160, 0), **four(-16, 10, 14, -12)}), (0.3, {**leaves(0, 76), 'neck': (22, 10, 0), 'body': (4, 340, 0)}), (0.5, {**leaves(2, 50), 'neck': (10, 0, 0), 'body': (0, 360, 0), **four(0, 0, 0, 0)}), (0.9, {**DIM, **leaves(2, 40), 'neck': (6, 0, 0), 'body': (0, 360, 0)})], ends=True)
LAND = {'body': {'r': (3, 0, 0), 'p': (0, -9, 0)}, **four(-44, -44, -38, -38, (74, 74, 66, 66)), 'neck': (18, 0, 0), **leaves(8)}
g.move('ALIGHT', 0.8, [(0, {**DIM, 'body': {'r': (0, 0, 0), 'p': (0, 10, 0)}, **four(14, 14, 10, 10), 'neck': (30, 0, 0), **leaves(-4)}), (0.08, LAND), (0.3, {**LAND, 'body': {'r': (3, 0, 0), 'p': (0, -10.5, 0)}, 'neck': (24, 0, 0)}), (0.8, {**DIM, 'body': {'r': (1, 0, 0), 'p': (0, -6, 0)}, **four(-32, -32, -28, -28, (54, 54, 48, 48)), 'neck': (14, 0, 0), **leaves(6)})], ends=True)
# The gate stands open: leaves wide, head thrown back, throat bare and lit.
wide = lambda a: {**leaves(62 + a, x=0), 'neck': (-34 - a, a, 0), 'head': (-16, 0, 0), 'body': {'r': (-4, 0, 0), 'p': (0, -0.5, 0)}, **four(4, 4, 4, 4), **OPENED}
g.move('OPEN', 2.5, [(0, {**DIM, 'body': {'r': (1, 0, 0), 'p': (0, -6, 0)}, **four(-32, -32, -28, -28, (54, 54, 48, 48)), 'neck': (14, 0, 0), **leaves(6)}), (0.35, {**wide(4), **four(4, 4, 4, 4)}), (0.9, wide(0)), (1.5, {**wide(3), 'throat': {'s': (1.85, 1.2, 1.8)}}), (2.1, wide(0)), (2.3, {**leaves(30), 'neck': (-10, 0, 0), 'head': (0, 0, 0), **DIM}), (2.5, still_)])
g.move('TUSKS', 2.5, [(0, still_), (0.5, {'neck': (20, 0, 0), 'head': (10, 0, 0), **leaves(4)}), (1.2, {'neck': (-20, 0, 0), 'head': (-14, 0, 0), **leaves(16), 'body': {'r': (-6, 0, 0), 'p': (0, 1, 0)}, **OPENED}), (2.0, {'neck': (-22, 3, 0), 'head': (-16, 0, 0), **leaves(20), **OPENED}), (2.5, still_)])
hold = lambda a: {'body': {'r': (12, 0, a), 'p': (0, -5, -3 + a * 0.4)}, 'neck': (36, 0, -a), 'head': (10, 0, 0), **leaves(2), **four(-52 - a, -30, 34, 46 + a, (40, 10, 6, 0)), 'tail': (30, 0, a * 5), **DIM}
g.move('SHUT', 1.2, [(0, hold(0)), (0.3, hold(2)), (0.6, hold(-1)), (0.9, hold(3)), (1.2, hold(0))], loop=True)
# It dies on its feet: a gate, and nobody to keep it.
g.move('DEATH', 5.0, [(0, {**still_}), (0.6, {'neck': (-16, 0, 0), **leaves(30), **OPENED, 'body': {'r': (-3, 0, 0), 'p': (0, 0, 0)}}), (1.4, {'neck': (-26, 0, 0), 'head': (-8, 0, 0), **leaves(8), **OPENED}), (2.4, {'neck': (-24, 0, 0), 'head': (24, 0, 0), **leaves(0, x=0), 'throat': {'s': (1, 0.9, 1)}, **four(-3, -3, 3, 3)}), (3.6, {'throat': {'s': (0.4, 0.3, 0.4)}}), (5.0, {'neck': (-24, 0, 0), 'head': (26, 0, 0), **leaves(0), 'throat': {'s': (0.01, 0.01, 0.01)}, 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **four(-3, -3, 3, 3)})], ends=True)
g.settle(stick=('CLOSE', 'SHUT', 'OPEN'))
MADE = [kine, f, g]

# ---- The door of a granary bin, two blocks high at half size, and the skin of dew that seals it. ----
LIME, POST = hexes('8a8494 aca6b2 cbc6cf e2dfe4 f2f0f3'), hexes('2b2230 42344a 5d4c66 7b6985')
DEW = hexes('9fc4e6 c4def2 e6f3fb ffffff')


def dewy(p):
    """Drops run together into a web you can see through."""
    n = p.noise(p.X * 1.4, p.Y, p.Z, 2.2)
    if abs(n) < 0.16: return DEW[2], True
    return (DEW[3], True) if n > 0.62 else (DEW[1], True) if (p.x + p.y) % 3 == 0 and p.r.random() < 0.6 else None


d = Sculpt('BinDoor', 'yesod/bin_door', seed=44, note='The one door of a granary bin. Its leaf slides up to open it, and dew seals it.')
d.part('body', None, (0, 24, 0), (-8, -13, -1.5, 2, 13, 3, wood(POST)), (6, -13, -1.5, 2, 13, 3, wood(POST)), (-9, -15, -2, 18, 2, 4, wood(POST, along='x')), (-8, -1, -2, 16, 1, 4, stone(LIME)))
d.part('leaf', 'body', (0, -1, 0), (-6, -12, -0.5, 12, 12, 1, wood(LIME, planks=4)), (-6, -10, -0.9, 12, 1, 1, wood(POST, along='x')), (-6, -4, -0.9, 12, 1, 1, wood(POST, along='x')), (-1, -7, -1.4, 2, 2, 1, metal(hexes('4a4450 6d6675 9a93a2 cac4d2'))))
d.part('dew', 'body', (0, -1, -1.2), (-6, -12, 0, 12, 12, 0.1, dewy))
GONE, HERE = {'s': (0.01, 0.01, 0.01)}, {'s': (1, 1, 1)}
UP = {'leaf': {'p': (0, 11.4, 0), 's': (1, 0.12, 1)}}
d.move('SHUT', 1, [(0, {'dew': GONE}), (1, {'dew': GONE})], loop=True)
d.move('OPEN', 0.5, [(0, {'dew': GONE, 'leaf': {'p': (0, 0, 0), 's': (1, 1, 1)}}), (0.5, {'dew': GONE, **UP})], ends=True)
d.move('SEAL', 0.8, [(0, {'dew': GONE, **UP}), (0.5, {'dew': {'s': (1.08, 1.04, 1)}, 'leaf': {'p': (0, 0, 0), 's': (1, 1, 1)}}), (0.8, {'dew': HERE, 'leaf': {'p': (0, 0, 0), 's': (1, 1, 1)}})], ends=True)
MADE.append(d)
