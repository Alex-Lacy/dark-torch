"""The Molten Calf: gold that fell into a shape by accident, with the sprues and seams still on it. Everything on it has two looks, cold gold in the skin
and hot gold in the glow, so that the fight can light its legs, its head and its body one at a time."""
import math

from limbs import Limbs, angles, back, flip, less, mul, on, plus, smooth, turn
from sculpt import *

COLD = hexes('2c1c08 4e3611 75541c 9c742a c0953e dcb75e f2da94')
HOT = hexes('9a4a0c c8701a ec9c34 fcc862 ffe9a8 fffbe6')


def cast(base=2.9, rough=.75, hot=1.5):
    """Gold that was poured, and ran, and set as it was: folds where one flow met the next, pits, and dark wherever it hangs under itself or goes in."""
    def at(s):
        n = s.noise(s.X, s.Y, s.Z, 9)
        t, h = base + .8 * s.light + rough * (.8 * n + .5 * s.noise(s.X + 50, s.Y, s.Z, 3.5)), hot + .9 * n
        fold = (s.Y * .11 + s.Z * .03 + 1.1 * s.noise(s.X, s.Y + 20, s.Z, 12)) % 1
        if fold < .1: t, h = t - 1.5, h + 1.4
        elif fold < .2: t += 1.1
        if s.noise(s.X * 1.7, s.Y * 1.7 + 33, s.Z * 1.7, 2.2) > .74: t, h = t - 1.2, h - .8
        if s.face == 'bottom': t, h = t - 1.3, h - 1.3
        elif s.face != 'top':
            low = (s.y + .5) / s.h
            t, h = t + .5 - 2.1 * low ** 2.4, h + .6 - 1.9 * low ** 2.4
        if s.edge and s.face == 'top' and s.r.random() < .5: t, h = t + .9, h + .9
        return pick(COLD, t + s.r.uniform(-.06, .06)), pick(HOT, h + s.r.uniform(-.1, .1))
    return at


def seam(s):
    """Where the two halves of whatever it was cast in didn't meet."""
    t = 4 + s.light + s.r.uniform(-1, 1)
    return pick(COLD, t), pick(HOT, 4 + s.r.uniform(-.6, 1.4))


def ringed(s):
    t = 5 + s.light + s.r.uniform(-.4, .4)
    return pick(COLD, t), pick(HOT, 4.4)


gold, thin, dark = cast(), cast(2.8, .8, 1.9), cast(2.0, .7, .9)
s = Sculpt('MoltenCalf', 'hod/molten_calf', seed=89, note='It has no life of its own.')
s.part('body', None, (0, -38, 0), (-14, -17, -34, 28, 31, 24, gold), (-10.5, -14, -12, 21, 26, 26, gold), (-12, -16, 10, 24, 28, 23, gold), (-8, -19, -28, 16, 4, 16, gold), (-7, -17.5, 14, 14, 3, 20, gold),
       (-.5, -20.4, -31, 1, 3, 26, seam), (-.5, -15.6, -6, 1, 3, 18, seam), (-.5, -18.8, 13, 1, 3, 21, seam), (-8, -12, -36.6, 16, 22, 4, gold))
# What it was poured through, and what the air came out by.
s.part('sprue', 'body', (3, -16, 2), (-2.5, -17, -2.5, 5, 20, 5, thin), (-4, -21, -4, 8, 5, 8, thin), (-2.5, -8, -14, 4, 4, 12, thin), (-2.5, -8, -15, 4, 13, 4, thin), rot=(-9, 0, 12))
s.part('vent', 'body', (-6, -15, 25), (-1.5, -13, -1.5, 3, 15, 3, thin), (-2.2, -15, -2.2, 4.4, 3, 4.4, thin), rot=(16, 0, -14))
# Somebody's ring, that never quite went.
s.part('ring', 'body', (12.4, -4, -2), *[(x, y, z, *b, ringed) for x, y, z, *b in ((0, -5, -3, 2, 2, 6), (0, 3, -3, 2, 2, 6), (0, -3, -5, 2, 6, 2), (0, -3, 3, 2, 6, 2))], (0, -7.4, -1.5, 2.6, 3, 3, flat((206, 60, 44), 14)), rot=(24, 0, -16))
s.part('belly', 'body', (0, 8, 0), (-10, -5, -11, 20, 10, 24, dark), (-.5, 4, -10, 1, 3, 22, seam), (3, 4, 5, 3, 7, 3, thin), (-6, 4, -7, 2, 4, 2, thin))
s.part('neck', 'body', (0, -8, -31), (-7.5, -19, -9, 15, 27, 17, gold), (-6, -14, -12, 12, 20, 5, gold), (-.5, -20, 7, 1, 24, 3, seam), rot=(36, 0, 0))
s.part('head', 'neck', (0, -17, -3), (-8, -10, -10, 16, 15, 15, gold), (-6, -6, -19, 12, 11, 10, gold), (-7, -3, -25, 14, 8, 8, gold), (-6.6, -11.6, -9, 13, 4, 9, gold), (-.5, -8, -20, 1, 3, 12, seam), (-8.6, -5, -9, 2, 3, 5, dark), (6.6, -5, -9, 2, 3, 5, dark), rot=(-24, 0, 0))
for q, x in (('front', 2), ('front', 9)): s.paint('head', 2, q, x, 2, ['kk', 'kh', '.h'], {'k': (22, 14, 6), 'h': (56, 38, 16)})
s.part('jaw', 'head', (0, 5, -5), (-5.5, 0, -18, 11, 4, 20, dark), (-2, 3, -15, 2, 5, 2, thin), (2, 3, -11, 1, 3, 1, thin))
s.both('horn', 'head', (6, -9, -3), (-2, -5, -2.5, 5, 6, 5, thin), (-.5, -9, -1.6, 3, 5, 3, thin), rot=(8, 0, 30))
s.both('ear', 'head', (8, -6, 1), (-1, -2, -1.5, 11, 6, 3, gold), rot=(12, -18, 44))
s.part('tail', 'body', (0, -13, 32), (-2, 0, -1, 4, 17, 4, thin), rot=(16, 0, 0))
s.part('tail_tip', 'tail', (0, 16, 1), (-1.5, 0, -1.5, 3, 11, 3, thin), (-3, 9, -3, 6, 9, 6, gold), rot=(-10, 0, 0))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'fore_{q}', 'body', (9.5 * k, 13, -23), (-5.5, -14, -8, 11, 24, 15, gold), (-4, 8, -5, 8, 13, 9, gold), (4 * k - .5, -10, 6, 1, 24, 3, seam))
    s.part(f'fore_shin_{q}', f'fore_{q}', (0, 22.5, 0), (-5, -5, -6, 10, 11, 11, gold), (-3.5, 4, -3.8, 7, 17, 7.6, gold), (-.5, 5, -5.4, 1, 14, 2, seam))
    s.part(f'fore_hoof_{q}', f'fore_shin_{q}', (0, 21, 0), (-4.5, -4, -4, 9, 7, 9, gold), (-6.5, 1, -8.5, 6, 5, 14.5, dark), (.5, 1, -8.5, 6, 5, 14.5, dark), (-1, 1, -5, 2, 4, 9, dark))
    # The left one behind never filled: it's thin, there's a hole in it, and a runner along it that holds it up.
    bad = k > 0
    s.part(f'hind_{q}', 'body', (9 * k, 11, 21), (-6.5, -15, -9, 12, 27, 20, gold), (-4.5, 8, -5, 9, 13, 11, gold), (4.5 * k - .5, -8, 10, 1, 22, 3, seam))
    s.part(f'hind_shin_{q}', f'hind_{q}', (0, 22, 0), (-4.5, -5, -5, 9, 10, 11, gold), *([(-3, 4, -3, 2, 19, 6, thin), (-1.5, 3, -3, 3, 6, 6, thin), (-1.5, 16, -3, 4, 8, 6, thin), (3, -2, -1.5, 3, 27, 3, thin), (1, 10, -1, 3, 2, 2, thin)] if bad else [(-3.5, 4, -3.8, 7, 20, 7.6, gold), (-.5, 5, 3.4, 1, 16, 2, seam)]))
    s.part(f'hind_hoof_{q}', f'hind_shin_{q}', (0, 24, 0), (-4.5, -4, -4, 9, 7, 9, gold), (-6.5, 1, -8.5, 6, 5, 14.5, dark), (.5, 1, -8.5, 6, 5, 14.5, dark), (-1, 1, -5, 2, 4, 9, dark))
s.part('spill', 'fore_hoof_right', (0, 0, 0), (-9, 4.4, -6, 6, 1.6, 9, gold), (-3, 4.8, 4, 9, 1.2, 6, gold))
s.part('melt', None, (0, 24, 0), (-26, -2, -34, 52, 2, 62, cast(3, 1.2, 2.2)), (-17, -3.4, -42, 30, 3, 74, cast(3, 1.2, 2.4)))

L = {}
for q, k in (('left', 1), ('right', -1)):
    L[f'f_{q}'] = (f'fore_{q}', f'fore_shin_{q}', f'fore_hoof_{q}', 22.5, 21, (0, 0, 1), True)
    L[f'h_{q}'] = (f'hind_{q}', f'hind_shin_{q}', f'hind_hoof_{q}', 22, 24, (0, .2, -1), True)
STAND = {'f_left': (9.5, 6, 23), 'f_right': (-9.5, 6, 23), 'h_left': (10.5, 6, -27), 'h_right': (-10.5, 6, -27)}
R = Limbs(s, L, STAND)
GONE = {'s': (.01, .01, .01)}


def P(body=(0, 0, 0), by=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), jaw=0, ears=0, tail=(0, 0, 0), belly=1, feet=None, own=None, melt=None, size=None):
    """feet: where hooves are in the world, and perhaps how far they tip. own: the same, but carried with the body."""
    b = {'r': body, 'p': by}
    if size: b['s'] = size
    k = {'body': b}
    for n, v in (feet or {}).items(): k[n] = {'to': v[:3], 'turn': (*v[3:], 0, 0, 0)[:3]}
    o, m = R.frame('body', k)
    for n, v in (own or {}).items():
        w = plus(o, on(m, (v[0], 38 - (v[1] - 24) - 24 + 0, -v[2])))
        k[n] = {'to': (w[0], 24 - w[1], -w[2]), 'turn': angles(mul(m, turn(*(*v[3:], 0, 0, 0)[:3])))}
    p = R.pose(**k)
    p |= {'neck': neck, 'head': head, 'jaw': (jaw, 0, 0), 'ear_left': (0, -ears, ears * .5), 'ear_right': (0, ears, -ears * .5), 'tail': tail, 'tail_tip': (tail[0] * .5, 0, tail[2] * .8), 'melt': {'s': melt} if melt else GONE, 'belly': {'s': (1 + (belly - 1) * .8, belly, 1 + (belly - 1) * .5)}}
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
go('IDLE', 7, [(0, {}), (1.2, dict(by=(0, -.5, 0), body=(.4, 0, 0))), (1.9, dict(by=(0, -.6, 0), body=(.5, 0, .5), head=(2, 0, 0))), (2.05, dict(by=(0, -1.3, 0), body=(.7, 0, 1), head=(3.5, 0, 0), ears=3)), (3.4, dict(by=(0, -1, 0), body=(.4, 0, .8), head=(2, 0, 0), belly=1.03)), (4.6, dict(by=(0, -.8, 0), body=(0, 0, .2), neck=(1.5, 0, 0), belly=1.03)), (4.75, dict(by=(0, -.2, 0), neck=(-.6, 0, 0), tail=(0, 0, 2))), (6, dict(by=(0, .2, 0), neck=(-1, 0, 0))), (7, {})], loop=True)


def foot(name, f, down, reach, lift, tuck):
    x, y, z = STAND[name]
    f %= 1
    if f < down:
        u = f / down
        return (x, y, z + reach * (.5 - u), max(0, u - .75) * 80)
    u = (f - down) / (1 - down)
    return (x, y + lift * sin(math.pi * u) * (1.25 - .5 * u), z - reach * cos(math.pi * u) / 2, 20 * (1 - u * 4) if u < .25 else tuck * sin(math.pi * (u - .25) / .6) if u < .85 else -10 * (1 - u) / .15)


def walk(t):
    a = tau * t
    f = {n: foot(n, t - w, .64, 44, 10, 34) for n, w in {'h_left': 0, 'f_left': .22, 'h_right': .5, 'f_right': .72}.items()}
    return dict(feet=f, by=(1.4 * sin(a), -2.2 + 1.3 * cos(2 * a), 0), body=(1.6 * sin(2 * a), 2 * sin(a + .6), 2.4 * sin(a)), neck=(6 * sin(2 * a + .8), -2 * sin(a), 0), head=(-4 * sin(2 * a + .3), 0, 2 * sin(a)), ears=6 * sin(2 * a), tail=(4, 0, 14 * sin(a + .5)))


go('MOVE', 1.5, [(1.5 * i / 16, walk(i / 16)) for i in range(17)], loop=True)


def run(t):
    a = tau * t
    f = {n: foot(n, t - w, .3, 40, 16, 60) for n, w in {'h_left': 0, 'h_right': .12, 'f_left': .44, 'f_right': .56}.items()}
    pitch = 8 * sin(a - tau * .4)
    return dict(feet=f, by=(0, -3 + 4.5 * cos(a - tau * .92), 0), body=(pitch, 0, 0), neck=(44 - pitch * .6 + 3 * sin(a - 1), 0, 0), head=(2 - pitch * .4, 0, 0), ears=40, jaw=6, tail=(70 + 8 * sin(a), 0, 8 * sin(a)))


go('RUN', .6, [(.6 * i / 12, run(i / 12)) for i in range(13)], loop=True)
UP = dict(body=(-36, 0, 0), by=(0, 4, 13), feet=dict(h_left=(12, 6, -24), h_right=(-12, 6, -21)))
air = lambda y, z, tip=30, w=9.5: dict(f_left=(w, y, z, tip), f_right=(-w, y + 3, z - 3, tip + 8))
LAND = dict(body=(9, 0, 0), by=(0, -7, -2), feet=dict(f_left=(12, 6, 29), f_right=(-12, 6, 29), h_left=(12, 6, -25), h_right=(-12, 6, -22)))
go('STAMP', 2.2, [(0, {}), (.3, dict(body=(4, 0, 0), by=(0, -6, 2), neck=(10, 0, 0), feet=dict(h_left=(12, 6, -24), h_right=(-12, 6, -21)))), (.7, dict(UP, body=(-27, 0, 0), by=(0, 1, 10), own=air(34, 34, 46), neck=(8, 0, 0), head=(6, 0, 0))), (1.05, dict(UP, own=air(40, 36, 52), neck=(-6, 0, 0), head=(-4, 0, 0), jaw=12, tail=(20, 0, 0))), (1.1, dict(UP, body=(-37, 0, 0), own=air(41, 37, 52), neck=(-8, 0, 0), head=(-6, 0, 0), jaw=14, tail=(22, 0, 0))),
                 (1.2, dict(LAND, neck=(20, 0, 0), head=(14, 0, 0), jaw=2, ears=-14, tail=(-10, 0, 0))), (1.3, dict(LAND, body=(7, 0, 0), by=(0, -4, -2), neck=(6, 0, 0), head=(0, 0, 0), ears=10)), (1.45, dict(LAND, body=(8, 0, 0), by=(0, -6, -1), neck=(12, 0, 0), head=(5, 0, 0))), (1.8, dict(by=(0, -2, 0), feet=dict(f_left=(10, 6, 26), f_right=(-10, 6, 26)))), (2.2, {})])
# The legs do this by themselves, and jolt the rest.
beat = []
for i in range(6):
    t = .25 + .25 * i
    up, on_ = ('f_left', 'f_right') if i % 2 else ('f_right', 'f_left')
    x = STAND[up][0]
    lift = 12 + 2.4 * i
    beat += [(t + .14, dict(by=(0, -3, 1), body=(-2, 0, (3 if x > 0 else -3)), feet={up: (x, 6 + lift, 27, 24)})), (t + .23, dict(by=(0, -4.4, 0), body=(2.4, 0, (-1 if x > 0 else 1)), feet={up: (x, 6, 25)}))]
go('DRUM', 2.6, [(0, {}), (.22, dict(by=(0, -3, 1))), *beat, (1.98, dict(body=(-17, 0, 0), by=(0, 2, 5), own=air(24, 30, 40), feet=dict(h_left=(12, 6, -25), h_right=(-12, 6, -22)))), (2.08, dict(LAND, neck=(5, 0, 0))), (2.18, dict(LAND, body=(7, 0, 0), by=(0, -4.6, -1))), (2.6, {})])
# And the neck does this by itself.
go('TOSS', 2.1, [(0, {}), (.35, dict(neck=(38, 14, 0), head=(6, 10, 8), ears=12)), (.75, dict(neck=(66, 26, 0), head=(4, 16, 18), ears=24)), (1.0, dict(neck=(73, 31, 0), head=(-4, 19, 24), ears=30, body=(1.5, 0, 0))), (1.1, dict(neck=(28, -8, 0), head=(-26, -8, -10), jaw=10, body=(-1, 0, 0))), (1.18, dict(neck=(-10, -26, 0), head=(-36, -20, -22), jaw=14, ears=-10, body=(-2, 0, 0))), (1.32, dict(neck=(-6, -28, 0), head=(-28, -18, -20), jaw=6)), (1.6, dict(neck=(6, -14, 0), head=(0, -8, -6))), (2.1, {})])
go('CATCH', 2.4, [(0, {}), (.35, dict(neck=(-10, 0, 0), head=(-14, 0, 0), ears=-14)), (.7, dict(neck=(-2, -4, 0), head=(12, 0, 0), ears=-18)), (.88, dict(neck=(0, -4, 0), head=(18, 0, 0))), (.96, dict(neck=(14, -2, 0), head=(26, 0, 6), body=(1.5, 0, 0), by=(0, -1, 0))), (1.2, dict(neck=(34, 6, 0), head=(30, 6, 12), body=(2, 0, 0), by=(0, -2, 0))), (1.3, dict(neck=(-10, 0, 0), head=(-18, 0, -4), jaw=10, body=(-2, 0, 0))), (1.4, dict(neck=(-16, -2, 0), head=(-34, 0, -8), jaw=14, body=(-2, 0, 0))), (1.6, dict(neck=(-6, 0, 0), head=(-14, 0, 0))), (2.4, {})])
go('GLOW', 4, [(0, {}), (.6, dict(belly=1.1, by=(0, .6, 0))), (.8, dict(belly=1.07, by=(0, .4, 0))), (1.4, dict(belly=1.28, by=(0, 1.6, 0), neck=(-6, 0, 0), head=(-4, 0, 0))), (1.6, dict(belly=1.24, by=(0, 1.4, 0))), (2.05, dict(belly=1.5, by=(0, 3, 0), body=(-2, 0, 0), neck=(-12, 0, 0), head=(-10, 0, 0), ears=-16)), *[(2.05 + .18 * i, dict(belly=1.5 + .04 * (-1) ** i, by=(.35 * (-1) ** i, 3, 0), body=(-2, 0, .5 * (-1) ** i), neck=(-12, 0, 0), head=(-10 + (-1) ** i, 0, 0), ears=-16)) for i in range(1, 9)], (3.65, dict(belly=1.1, by=(0, -1, 0), neck=(4, 0, 0))), (4, {})])
heaves = []
for i in range(3):
    t = .9 + .6 * i
    heaves += [(t - .04, dict(belly=1.42, by=(0, 1, 2), neck=(-12, 0, 0), head=(-4, 0, 0), jaw=8, body=(-2, 0, 0))), (t + .08, dict(belly=.8, by=(0, -2, -3), neck=(24, (0, 12, -12)[i], 0), head=(-22, 0, 0), jaw=34, ears=20, body=(3, 0, 0))), (t + .22, dict(belly=.92, by=(0, -1, -1), neck=(18, (0, 12, -12)[i], 0), head=(-14, 0, 0), jaw=24))]
go('SPIT', 3, [(0, {}), (.4, dict(belly=1.2, neck=(4, 0, 0), head=(8, 0, 0))), (.6, dict(belly=1.18, neck=(4, 0, 0), head=(8, 0, 0))), *heaves, (3, {})])
go('BELLOW', 2.5, [(0, {}), (.35, dict(neck=(20, 0, 0), head=(18, 0, 0), belly=1.12)), (.7, dict(neck=(-24, 0, 0), head=(-40, 0, 0), jaw=30, ears=26)), (.85, dict(neck=(-20, 0, 0), head=(-36, 0, 0), jaw=26, ears=22)), *[(.85 + .16 * i, dict(neck=(-21 + 1.5 * (-1) ** i, 0, 0), head=(-38 + i * .6, 0, 1.6 * (-1) ** i), jaw=30 + 2 * (-1) ** i, ears=24)) for i in range(1, 7)], (2.1, dict(neck=(4, 0, 0), head=(-6, 0, 0), jaw=6)), (2.5, {})])
# Its forelegs go, it slides on its chest and over on its side, and gets up behind first, the way calves do.
DOWN = dict(body=(6, 0, 20), by=(5, -40, -6), feet=dict(f_left=(27, 5, 47, 60), f_right=(-17, 5, 38, 70), h_left=(30, 5, -40, -70), h_right=(-17, 5, -52, -60)))
go('TOPPLE', 2.8, [(0, run(0)), (.14, dict(run(.3), by=(0, -9, -4))), (.3, dict(body=(24, 0, 6), by=(1, -26, -8), neck=(-6, 0, 0), head=(-20, 0, 0), jaw=20, ears=-20, tail=(60, 0, 0), feet=dict(f_left=(16, 5, -4, 80), f_right=(-14, 5, -8, 80), h_left=(12, 12, -40, 50), h_right=(-12, 9, -36, 40)))), (.46, dict(DOWN, neck=(26, 0, 0), head=(-12, 0, 0), jaw=8, tail=(30, 0, 10))), (.6, dict(DOWN, by=(5, -38, -7), neck=(16, -4, 0), head=(-6, 0, 10), tail=(6, 0, -10))), (.8, dict(DOWN, neck=(26, 6, 0), head=(-14, 0, -6))), (1.15, dict(DOWN, neck=(20, 10, 0), head=(-6, 8, 0), ears=16)),
                   (1.55, dict(body=(26, 0, 7), by=(2, -21, 0), neck=(-14, 0, 0), head=(-6, 0, 0), feet=dict(f_left=(12, 5, 14, 84), f_right=(-12, 5, 12, 84), h_left=(14, 6, -32), h_right=(-14, 6, -28)))), (1.9, dict(body=(24, 0, -3), by=(0, -13, 0), neck=(-10, 0, 0), feet=dict(f_left=(10, 5, 10, 80), f_right=(-12, 6, 29), h_left=(14, 6, -32), h_right=(-14, 6, -28)))), (2.25, dict(body=(2, 0, 2), by=(0, -4, 0), feet=dict(f_left=(12, 6, 24), f_right=(-12, 6, 27), h_left=(14, 6, -30), h_right=(-13, 6, -27)))), (2.5, dict(body=(-2, 0, -2), by=(0, 0, 0), head=(0, 0, 10), ears=-20, feet=dict(f_left=(11, 6, 24), f_right=(-11, 6, 26)))), (2.8, {})])
POOL = dict(size=(1.2, .1, 1.15), by=(0, -61, 0), melt=(1, 1, 1), neck=(48, 0, 0), head=(10, 0, 0), tail=(50, 0, 0), feet=dict(f_left=(26, 3, 26), f_right=(-26, 3, 24), h_left=(26, 3, -28), h_right=(-26, 3, -26)))
wide = lambda w, d=0: dict(f_left=(9.5 + w, 6, 23 + d), f_right=(-9.5 - w, 6, 23 + d), h_left=(10.5 + w, 6, -27 - d), h_right=(-10.5 - w, 6, -27 - d))
go('SOFTEN', 5, [(0, POOL), (.6, dict(POOL, size=(1.2, .2, 1.15), by=(0, -57, 0), melt=(.95, 1.5, .95))), (1.3, dict(size=(1.12, .62, 1.08), by=(0, -36, 0), neck=(44, 0, 0), head=(20, 0, 0), jaw=8, melt=(.75, 1.2, .75), feet=wide(15, 6), tail=(30, 0, 0))), (1.6, dict(size=(1.14, .56, 1.08), by=(0, -39, 0), neck=(48, 0, 0), head=(20, 0, 0), jaw=8, melt=(.7, 1.2, .7), feet=wide(16, 6), tail=(30, 0, 0))), (2.3, dict(size=(1.02, .95, 1.02), by=(0, -13, 0), body=(3, 0, -4), neck=(32, 0, 0), head=(18, 0, 8), melt=(.5, 1, .5), feet=wide(8, 3), belly=1.3, ears=-20)), (2.7, dict(size=(1.07, .86, 1.04), by=(1, -18, 0), body=(0, 0, 4), neck=(40, 6, 0), head=(20, 0, -8), melt=(.4, 1, .4), feet=wide(9, 3), belly=1.36, ears=-26)), (3.3, dict(size=(1, 1.02, 1), by=(0, -6, 0), body=(1, 0, -3), neck=(18, -4, 0), head=(12, 0, 6), melt=(.2, 1, .2), feet=wide(5), belly=1.22, ears=-14)), (3.8, dict(size=(1.02, .96, 1.01), by=(0, -7, 0), body=(1, 0, 2), neck=(16, 4, 0), head=(8, 0, -4), feet=wide(4), belly=1.2, ears=-10)), (4.4, dict(by=(0, -2, 0), body=(0, 0, -1), neck=(4, 0, 0), feet=wide(1), belly=1.06)), (5, {})])
END = dict(size=(1.1, .05, 1.1), by=(0, -61.4, 0), melt=(1.12, 1, 1.12), neck=(52, 0, 0), head=(4, 0, 0), tail=(50, 0, 0), feet=dict(f_left=(24, 1, 26), f_right=(-24, 1, 24), h_left=(24, 1, -28), h_right=(-24, 1, -26)))
go('DEATH', 3.4, [(0, {}), (.35, dict(neck=(-20, 0, 0), head=(-30, 0, 0), jaw=26, ears=20, body=(-3, 0, 0))), (.8, dict(neck=(-6, 6, 0), head=(-18, 0, 10), jaw=22, by=(0, -7, 0), size=(1.03, .94, 1.02), feet=wide(3), melt=(.3, 1, .3))), (1.4, dict(neck=(22, 10, 0), head=(4, 0, 16), jaw=16, by=(0, -22, 0), body=(4, 0, 5), size=(1.08, .78, 1.05), feet=wide(10, 4), melt=(.6, 1, .6), belly=1.2)), (2.0, dict(neck=(44, 10, 0), head=(10, 0, 14), jaw=10, by=(0, -44, 0), body=(3, 0, 3), size=(1.14, .44, 1.1), feet=wide(16, 6), melt=(.9, 1.3, .9), belly=1.1)), (2.6, dict(END, size=(1.14, .14, 1.12), by=(0, -58, 0), melt=(1.08, 1.3, 1.08))), (3.0, END), (3.4, END)], ends=True)
s.settle(but=('SOFTEN', 'DEATH'), leave=('melt', 'spill'))
MADE = [s]
