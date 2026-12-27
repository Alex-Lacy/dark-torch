"""The Great Beetle of Chokmah, which rolled star dust round an ember until the ball was an island. Built at half its size."""
import math

from sculpt import *

BLUE = hexes('070a13 0c1120 131b30 1c2743 293858 3b4f74 5a7398 8ba4bf')
JOINT = hexes('0a0a0e 15141a 221f26 332d33')
HAIR = hexes('1c1512 2e231b 443425 5c4833')
DUST = hexes('3d4152 5b6178 8389a0 b6bacb e6e8f0')
STAR = ((255, 255, 255), (206, 222, 255), (142, 170, 224))

gloss, joint = shell(BLUE), shell(JOINT, base=1.5, shine=1)
pitted = shell(BLUE, pits=0.4)


def ribbed(p):
    """The long grooves down its wing cases, and star dust caught in them."""
    if p.face == 'top' and p.x % 4 == 3:
        return DUST[1] if p.r.random() < 0.06 else BLUE[0]
    if p.face in ('left', 'right') and p.y % 4 == 3:
        return BLUE[0]
    if p.face == 'top' and p.r.random() < 0.012:
        return DUST[3]
    return gloss(p)


def spade(p):
    """The shovel, worn bright along its front, with dust packed on it."""
    if p.face == 'top' and p.y > p.h - 4:
        return BLUE[7 if p.y == p.h - 1 else 6]
    if p.noise(p.X, p.Y, p.Z, 3) > 0.45:
        return pick(DUST, 1.5 + p.noise(p.X, p.Y, p.Z, 1.5))
    return pitted(p)


s = Sculpt('GreatBeetle', 'chokmah/great_beetle', seed=33, note='A dung beetle nine blocks long, with one star on its back.')
s.part('body', None, (0, 8, 0), (-13, -1, -4, 26, 9, 34, joint), (-10, 6, -2, 20, 4, 28, joint))
for side, k in (('left', 1), ('right', -1)):
    x = lambda a, w: a if k > 0 else -a - w
    s.part(f'case_{side}', 'body', (0, -1, -4), (x(0, 16), -5, 0, 16, 9, 36, ribbed), (x(0, 13), -9, 2, 13, 4, 32, ribbed), (x(0, 9), -11, 5, 9, 2, 24, ribbed), (x(2, 12), -4, 34, 12, 8, 4, ribbed))
    s.part(f'wing_{side}', 'body', (3 * k, -3, 0), (x(0, 14), 0, 0, 14, 0, 32, lambda p: pick(hexes('3a3f55 565d7a 7d86a6 a9b2cc'), 1.4 + (p.x % 5 == 0 or (p.x + p.y) % 9 == 0) * 1.6)))
s.part('collar', 'body', (0, 1, -4), (-15, -6, -14, 30, 13, 14, pitted), (-12, -9, -12, 24, 3, 12, pitted), (-8, -11, -9, 16, 2, 8, pitted), (-11, -4, -17, 22, 9, 3, pitted))
s.part('head', 'collar', (0, 2, -16), (-8, -4, -8, 16, 8, 9, pitted), (-5, -6, -6, 10, 2, 6, pitted))
s.part('shovel', 'head', (0, 1, -6), (-11, -1, -12, 22, 3, 12, spade), (-8, 0, -15, 16, 2, 3, spade), rot=(12, 0, 0))
for i in range(6):
    x = -11 + i * 4
    z = (-12, -15, -15, -15, -15, -12)[i]
    s.part(f'tooth_{i}', 'shovel', (x + 1, 0.5, z), (-1.5, -0.5, -4, 3, 2, 4, iron(BLUE, worn=2, base=5)), rot=(0, (22, 8, 2, -2, -8, -22)[i], 0))
s.both('eye', 'head', (8, -1, -5), (-1, -1.5, -1.5, 2, 3, 4, flat(BLUE[0])))
s.both('feeler', 'head', (6, 1, -8), (0, -0.5, -0.5, 6, 1, 1, joint), (6, -1.5, -1.5, 3, 3, 1, flat((120, 84, 52), 12)), (6, -1.5, 0, 3, 3, 1, flat((146, 104, 62), 12)), (6, -1.5, 1.5, 3, 3, 1, flat((120, 84, 52), 12)), rot=(0, 35, -10))

# Three pairs of legs. The front ones dig, and the hind ones are long, and roll.
SPINE = horn(BLUE, along='x', base=4)
for name, z, yaw, reach, out in (('front', -14, 34, 13, 1.0), ('middle', 6, -8, 13, 1.0), ('hind', 20, -42, 16, 1.0)):
    s.both(f'{name}_leg', 'body', (11, 5, z), (0, -3, -3, reach, 6, 6, gloss), (reach - 3, -2, -2, 5, 4, 4, joint), rot=(0, yaw, -24))
    s.both(f'{name}_shin', name + '_leg_{}', (reach, 0, 0), (0, -2.5, -2, 14, 5, 4, gloss), (3, 2, -1, 3, 3, 2, SPINE), (7, 2, -1, 3, 3, 2, SPINE), (11, 2, -1, 4, 4, 2, SPINE), (2, -3.5, -0.5, 9, 1, 1, fur(HAIR)), rot=(0, 0, 82))
    s.both(f'{name}_foot', name + '_shin_{}', (13.5, 0, 0), (0, -1, -1, 7, 2, 2, joint), (6, -1.5, -1.5, 2, 1, 1, SPINE), (6, 0.5, 0.5, 2, 1, 1, SPINE), rot=(0, 0, -22))

# The star: one hard white speck with a cross of light to it, sitting on its collar.
s.paint('collar', 2, 'top', 5, 1, ['..ab..', '..ab..', 'aabbaa', 'aabbaa', '..ab..', '..ab..'], {'a': STAR[2], 'b': STAR[1]}, 'ab')
s.paint('collar', 2, 'top', 7, 3, ['##', '##'], {'#': STAR[0]}, '#')
for side in ('right', 'left'):
    s.paint(f'eye_{side}', 0, side, 1, 0, ['.w', '..'], {'w': (200, 214, 240)}, 'w')

LEGS = [f'{n}_leg_{x}' for n in ('front', 'middle', 'hind') for x in ('left', 'right')]
one, two = ('front_leg_left', 'middle_leg_right', 'hind_leg_left'), ('front_leg_right', 'middle_leg_left', 'hind_leg_right')


def step(up, swing, bend=0):
    """One set of three legs up and forward, the other down and back."""
    out = {}
    for legs, k in ((one, 1), (two, -1)):
        for l in legs:
            q = 1 if l.endswith('left') else -1
            out[l] = (0, swing * k * q, -up * max(0, k) * q)
            out[l.replace('leg', 'shin')] = (0, 0, bend * max(0, k) * q)
    return out


def walk(seconds, swing, lift, extra):
    flip = lambda d: {k.replace('left', '#').replace('right', 'left').replace('#', 'right'): (v[0], -v[1], -v[2]) for k, v in d.items()}
    a, b = step(0, swing), step(lift, 0, lift * 0.6)
    return [(0, {**a, **extra(0)}), (seconds * 0.25, {**flip(b), **extra(1)}), (seconds * 0.5, {**flip(a), **extra(2)}), (seconds * 0.75, {**b, **extra(3)}), (seconds, {**a, **extra(0)})]


s.move('IDLE', 5, [(0, {'head': (0, 0, 0), 'feeler_left': (0, 0, 0), 'feeler_right': (0, 0, 0), 'body': {'p': (0, 0, 0)}}), (0.8, {'feeler_left': (0, 14, -16)}), (1.4, {'head': (6, 6, 0), 'feeler_left': (0, -8, 6), 'feeler_right': (0, -16, 18)}), (2.4, {'head': (-4, -7, 0), 'body': {'p': (0, -0.7, 0)}, 'feeler_right': (0, 6, -8)}),
                     (3.1, {'case_left': (0, 0, 0), 'case_right': (0, 0, 0)}), (3.3, {'case_left': (-3, 4, 0), 'case_right': (-3, -4, 0)}), (3.55, {'case_left': (0, 0, 0), 'case_right': (0, 0, 0)}), (4, {'head': (3, 3, 0)}), (5, {'head': (0, 0, 0), 'feeler_left': (0, 0, 0), 'feeler_right': (0, 0, 0), 'body': {'p': (0, 0, 0)}})], loop=True)
s.move('MOVE', 1.0, walk(1.0, 17, 22, lambda i: {'body': {'r': (0, 0, (1.5, 0, -1.5, 0)[i]), 'p': (0, (0, 0.8, 0, 0.8)[i], 0)}, 'head': ((3, -2, 3, -2)[i], 0, 0)}), loop=True)


def round_about(swing, lift, quarters):
    """Stepping round to its right: every foot goes the same way about it. One round of its legs is four of these."""
    out = []
    for i in range(quarters + 1):
        pose = {}
        for legs, k in ((one, 1), (two, -1)):
            at = (1, 0, -1, 0)[i % 4] * k
            up = lift if i % 4 == (3 if k > 0 else 1) else 0
            for l in legs:
                q = 1 if l.endswith('left') else -1
                pose[l] = (0, swing * at, -up * q)
                pose[l.replace('leg', 'shin')] = (0, 0, up * 0.6 * q)
        out.append(pose)
    return out


s.move('PIVOT', 1.0, [(i / 4, {**p, 'body': {'r': (0, 0, (1.2, 0, -1.2, 0, 1.2)[i]), 'p': (0, 0.8 * (i % 2), 0)}, 'head': (0, 8, 0)}) for i, p in enumerate(round_about(20, 20, 4))], loop=True)
# The dance: right round on the spot with its head up, looking for the brightest light there is. Its feet take it round.
QUARTERS = 20
when = lambda i: 0.3 + 1.8 * (0.5 - math.sin(math.asin(1 - 2 * i / QUARTERS) / 3))
s.move('DANCE', 2.5, [(0.3, {'body': (-10, 0, 0), 'collar': (-10, 0, 0), 'head': (-24, 0, 0)})]
       + [(when(i), {**p, **({'body': (-10 - 4 * math.sin(math.pi * i / QUARTERS), 360 * i / QUARTERS, 0)} if i else {})}) for i, p in enumerate(round_about(26, 24, QUARTERS))]
       + [(1.2, {'head': (-30, 14, 0), 'case_left': (-8, 10, -4), 'case_right': (-8, -10, 4)}), (2.1, {'collar': (-10, 0, 0), 'head': (-26, -8, 0)}), (2.5, {'body': (0, 360, 0)})])
# Head down, hind legs up behind it on nothing you can see, and the ground goes round.
push = {'body': {'r': (24, 0, 0), 'p': (0, 3, -3)}, 'collar': (8, 0, 0), 'head': (10, 0, 0)}
high = lambda a, b: {'hind_leg_left': (0, 10, -a), 'hind_leg_right': (0, -10, b), 'hind_shin_left': (0, 0, -34 + a * 0.4), 'hind_shin_right': (0, 0, 34 - b * 0.4), 'middle_leg_left': (0, 0, 12 - b * 0.25), 'middle_leg_right': (0, 0, -12 + a * 0.25), 'front_leg_left': (0, a - 38, 14), 'front_leg_right': (0, 38 - b, -14)}
s.move('TURN', 1.2, [(0, {**push, **high(28, 52)}), (0.3, {**push, **high(40, 40), 'body': {'r': (26, 0, 3), 'p': (0, 4, -3)}}), (0.6, {**push, **high(52, 28)}), (0.9, {**push, **high(40, 40), 'body': {'r': (26, 0, -3), 'p': (0, 4, -3)}}), (1.2, {**push, **high(28, 52)})], loop=True)
over = {'body': {'r': (56, 0, 0), 'p': (0, 16, -4)}, 'collar': (12, 0, 0), 'head': (6, 0, 0)}
rear = lambda a, b: {**high(a + 14, b + 14), 'front_leg_left': (0, 26, 40), 'front_leg_right': (0, -26, -40), 'front_shin_left': (0, 0, -26), 'front_shin_right': (0, 0, 26), 'middle_leg_left': (0, 0, -b * 0.4), 'middle_leg_right': (0, 0, a * 0.4)}
s.move('LONG_TURN', 1.0, [(0, {**over, **rear(24, 56)}), (0.25, {**over, **rear(40, 40), 'body': {'r': (58, 0, 4), 'p': (0, 17, -4)}}), (0.5, {**over, **rear(56, 24)}), (0.75, {**over, **rear(40, 40), 'body': {'r': (58, 0, -4), 'p': (0, 17, -4)}}), (1.0, {**over, **rear(24, 56)})], loop=True)
low = {'body': {'r': (9, 0, 0), 'p': (0, -2, 0)}, 'collar': (6, 0, 0), 'head': (12, 0, 0), 'shovel': (-8, 0, 0)}
s.move('SCRAPE', 1.05, [(0.2, {**low}), (0.36, {'body': {'r': (10, 0, 0), 'p': (0, -2, 5)}, 'head': (18, 0, 0)}), (0.5, {'body': {'r': (9, 0, 0), 'p': (0, -2, 1)}, 'head': (10, 0, 0), 'case_left': (-4, 5, 0), 'case_right': (-4, -5, 0)}), (0.7, {'body': {'r': (11, 0, 0), 'p': (0, -2, 7)}, 'head': (20, 0, 0)}), (0.85, {'body': {'r': (9, 0, 0), 'p': (0, -2, 2)}, 'head': (10, 0, 0)}),
                         (1.05, {'body': {'r': (13, 0, 0), 'p': (0, -2.5, 9)}, 'head': (15, 0, 0), 'shovel': (-8, 0, 0), 'case_left': (-8, 9, 0), 'case_right': (-8, -9, 0), **{l: (0, 10 if l.endswith('left') else -10, 0) for l in LEGS}})], ends=True)
s.move('RAKE', 0.3, walk(0.3, 26, 24, lambda i: {**low, 'body': {'r': (9, 0, (3, 0, -3, 0)[i]), 'p': (0, (-2, -1, -2, -1)[i], 0)}, 'case_left': (-6, 8, 0), 'case_right': (-6, -8, 0)}), loop=True)
s.move('TOSS', 1.5, [(0.3, {'body': {'r': (6, 0, 0), 'p': (0, -2, 2)}, 'collar': (8, 0, 10), 'head': (16, 24, 34)}), (0.75, {'body': {'r': (9, 4, 0), 'p': (0, -2.5, 4)}, 'collar': (10, 6, 16), 'head': (22, 30, 46)}), (0.8, {'head': (20, 28, 44)}), (0.92, {'body': {'r': (-13, -6, 0), 'p': (0, 1, -4)}, 'collar': (-16, -8, -14), 'head': (-34, -26, -30)}), (1.05, {'body': (-10, -5, 0), 'head': (-24, -18, -20)})])
s.move('MEND', 1.5, [(0, {**low, 'front_leg_left': (0, 20, 0), 'front_leg_right': (0, -6, 0)}), (0.25, {'front_leg_left': (0, 34, -16), 'head': (16, 5, 0)}), (0.5, {'front_leg_left': (0, 24, 10), 'front_leg_right': (0, -20, 0), 'head': (20, 0, 0)}), (0.75, {'front_leg_right': (0, -34, 16), 'front_leg_left': (0, 8, 0), 'head': (16, -5, 0)}), (1.1, {'front_leg_right': (0, -24, -10), 'head': (22, 0, 0)}),
                       (1.5, {**low, 'front_leg_left': (0, 20, 0), 'front_leg_right': (0, -6, 0)})], loop=True)
# At the edge, nearest to the light: up on its hind legs with its front ones out to it.
up = lambda a: {'body': {'r': (-50, 0, a), 'p': (0, 13, 9)}, 'collar': (-8, 0, 0), 'head': (-14 - a, a * 2, 0), 'front_leg_left': (0, 44, -38 - a * 3), 'front_leg_right': (0, -44, 38 - a * 3), 'front_shin_left': (0, 0, -48 + a * 3), 'front_shin_right': (0, 0, 48 + a * 3), 'middle_leg_left': (0, 24, -10), 'middle_leg_right': (0, -24, 10),
                'hind_leg_left': (0, 0, 34), 'hind_leg_right': (0, 0, -34), 'hind_shin_left': (0, 0, -20), 'hind_shin_right': (0, 0, 20), 'case_left': (-10, 14, -6), 'case_right': (-10, -14, 6), 'wing_left': (0, 18, -8), 'wing_right': (0, -18, 8)}
s.move('REACH', 2.8, [(0.35, up(0)), (0.9, up(4)), (1.5, up(-4)), (2.1, up(3)), (2.4, up(0))])
back = {'body': {'r': (0, 0, 180), 'p': (0, -5, 0)}}
s.move('DEATH', 3.2, [(0.25, {'body': (0, 0, -9), 'head': (-20, 0, 0)}), (0.6, {'body': {'r': (0, 0, 40), 'p': (0, 8, 0)}, 'case_left': (-16, 24, -10), 'case_right': (-16, -24, 10), 'wing_left': (0, 40, -20), 'wing_right': (0, -40, 20)}), (0.95, {'body': {'r': (0, 0, 150), 'p': (0, 6, 0)}}), (1.1, {**back, 'case_left': (0, 0, 0), 'case_right': (0, 0, 0), 'wing_left': (0, 0, 0), 'wing_right': (0, 0, 0)}), (1.22, {'body': {'r': (0, 0, 172), 'p': (0, -3, 0)}}), (1.36, back)]
       + [(t, {f'{n}_leg_{x}': (0, 0, (-a if x == 'left' else a) * m) for n, m in (('front', 1), ('middle', 0.8), ('hind', 1.1)) for x in ('left', 'right')}) for t, a in ((1.4, 10), (1.6, -14), (1.8, 22), (2.05, 6), (2.7, 48), (3.2, 52))]
       + [(t, {f'{n}_shin_{x}': (0, 0, a if x == 'left' else -a) for n in ('front', 'middle', 'hind') for x in ('left', 'right')}) for t, a in ((1.5, 0), (2.1, 10), (2.75, 44), (3.2, 48))] + [(3.2, {**back, 'head': (18, 0, 0)})], ends=True)
s.settle()
MADE = [s]
