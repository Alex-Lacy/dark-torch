"""The Red Rider: a man in rusted iron on a rust-red horse, who rides down whoever isn't fighting. Which side his sword's on is where not to stand."""
import math

from horse import BACK, GALLOP, LIMBS, STAND, WALK, feet, horse
from limbs import Limbs, angles, back, between, flip, less, mul, on, plus, smooth, turn
from sculpt import *

COAT = hexes('1c0806 34100b 521a11 722818 923a22 b45636')
DARK = hexes('0f0605 1e0b08 32120c 4a1c12 64291a')
RUST = hexes('24100a 42190e 6a2a16 8e4020 b25c30 d08a54')
IRON = hexes('151011 2a2122 43373a 64555a 8c7c80 b8aaac')
CLOAK = hexes('1a0504 380b08 5c130c 821e12 a8301c')
STEEL = hexes('2a2426 4a4144 72666a 9c9094 c4babc ece6e4')
GOLD = hexes('3a2210 6a4218 9a6a26 c89a48')
mail = scales(IRON, 2, 2, base=1.6, gloss=1.1)
plate = iron(IRON, worn=.7, rust=RUST, base=2.5)
rusty = iron(RUST, worn=.8, base=2.4)

s = Sculpt('RedRider', 'gevurah/red_rider', seed=81, note='He rides down whoever is not fighting.')
horse(s, fur(COAT, base=2.7, shag=.5), fur(COAT, base=1.6, shag=.5), fur(DARK, base=1.8, shag=1.3, ragged=3), stone(hexes('0c0808 1c1413 30221f 4a3832')), fur(DARK, base=2, shag=.4), flat(IRON[1]), leg=fur(DARK, base=2.2, shag=.5), eye=['kk', 'yk'])
# What it wears: a plate down its face with a spike, a row of plates along its neck, and a burned cloth.
s.part('chamfron', 'head', (0, -4, -2), (-3.4, -.6, -11, 6.8, 2, 11, plate), (-1, -1.6, -11, 2, 2, 12, rusty), (-.7, -7, -5.5, 1.4, 6, 1.4, horn(STEEL)))
for i in range(4): s.part(f'crinet_{i}', 'neck', (0, -12 + 4.6 * i, 1), (-3.6, -2.4, -3.5, 7.2, 4, 6, plate if i % 2 else rusty), rot=(-14, 0, 0))
s.part('peytral', 'horse', (0, 3, -14), (-6.4, 0, -2.6, 12.8, 7, 5, plate), (-1.6, 1, -3.4, 3.2, 5, 1.4, metal(GOLD)))
hang = cloth(CLOAK, folds=1.4, torn=4)
for q, k in (('left', 1), ('right', -1)):
    s.part(f'cloth_{q}', 'horse', (5.6 * k, 0, 7), (-.4 if k > 0 else -.6, 0, -5, 1, 15, 15, hang))
s.part('cloth_back', 'horse', (0, -1, 7), (-6, -.8, -5, 12, 1, 15, cloth(CLOAK, folds=.7)), (-6, -.8, 9.6, 12, 11, 1, hang))

# Him.
s.part('rider', 'horse', (0, -1, -1), (-4, -4, -3, 8, 5, 6, mail), (-5, -2.4, 2.4, 10, 5, 2, wood(DARK)), (-4.6, -2, -4.6, 9.2, 3, 2, wood(DARK)))
s.part('chest', 'rider', (0, -3, 0), (-5, -12, -3, 10, 12, 6, plate), (-4, -10, -4, 8, 6, 2, plate), (-4.4, -3, -3.4, 8.8, 3, 6.8, mail), (-1, -9, -4.5, 2, 5, 1, rusty))
s.part('helm', 'chest', (0, -12, 0), (-3.5, -9, -4, 7, 9, 8, plate), (-1, -9.6, -5, 2, 9, 2, rusty), (-4, -2, -4.4, 8, 2, 8.8, mail))
s.paint('helm', 0, 'front', 0, 3, ['kkk.kkk', '.......', '.k.k.k.', '.k.k.k.'], {'k': (4, 2, 3)})
s.part('plume', 'helm', (0, -9, 1), (-1, -4, -4, 2, 5, 9, fur(CLOAK, shag=1.2)), (-.9, -3, 4, 1.8, 12, 3, fur(CLOAK, base=2, shag=1.4, ragged=4)), rot=(6, 0, 0))
s.part('cloak', 'chest', (0, -11, 3), (-6, 0, 0, 12, 13, 1, cloth(CLOAK, folds=1.4)), rot=(14, 0, 0))
s.part('cloak_low', 'cloak', (0, 13, .5), (-6.5, 0, -.5, 13, 14, 1, cloth(CLOAK, base=2.4, folds=1.6, torn=6)), rot=(12, 0, 0))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{q}', 'chest', (6.5 * k, -10, 0), (-2, -2, -2, 4, 11, 4, mail), (-2.8 if k < 0 else -2.2, -3.2, -2.8, 5, 6, 5.6, plate), (-2.4 if k < 0 else -2.6, -4, -2, 5, 2, 4, rusty))
    s.part(f'low_{q}', f'arm_{q}', (0, 9, 0), (-1.8, -.5, -1.8, 3.6, 8, 3.6, plate), (-2.4, -1.5, -2.4, 4.8, 3, 4.8, rusty))
    s.part(f'hand_{q}', f'low_{q}', (0, 8, 0), (-2, -1, -2, 4, 4, 4, plate))
    # Astride, so his legs are always bent the one way.
    s.part(f'thigh_{q}', 'rider', (3.6 * k, -1, -1), (-2, -1, -2, 4, 11, 5, plate), rot=(-58, 0, -30 * k))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 10, 0), (-2, -1, -2, 4, 11, 4, plate), (-2.4, -2, -2.6, 4.8, 4, 4, rusty), rot=(62, 0, 18 * k))
    s.part(f'foot_{q}', f'shin_{q}', (0, 10, 0), (-2, -.5, -5, 4, 3, 7, plate), (-2.6, 2, -2, 5.2, 1, 2, flat(IRON[2])))
# As long as he is. It goes out from his fist the way his knuckles point.
blade = iron(STEEL, worn=1.4, rust=RUST, base=3)
s.part('sword', 'hand_right', (0, 1, 0), (-1, -1, -1.6, 2, 2, 9, wood(DARK, along='z')), (-1.6, -1.6, 7, 3.2, 3.2, 3, metal(GOLD)), (-1.4, -7, -3.6, 2.8, 14, 2, metal(GOLD, base=1.4)), (-.6, -3, -26, 1.2, 6, 23, blade), (-.6, -2.6, -46, 1.2, 5, 20, blade), (-.6, -1.6, -50, 1.2, 3, 4, blade), (-.8, -.6, -38, 1.6, 1.2, 35, flat(IRON[2])))

R = Limbs(s, {**LIMBS, 'left': ('arm_left', 'low_left', 'hand_left', 9, 8, (1, -.4, -.8), False), 'right': ('arm_right', 'low_right', 'hand_right', 9, 8, (-1, -.4, -.8), True)}, {**STAND, 'left': (0, 0, 0), 'right': (0, 0, 0)})


WORLD = lambda w: (w[0], 24 - w[1], -w[2])


def P(left=(2.5, 5, 8), right=(-7.5, 5, 6), blade=(-84, 0, 0), roll=0, open=4, feet=None, wind=0, rider=(0, 0, 0), chest=(0, 0, 0), look=(0, 0, 0), horse=(0, 0, 0), by=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), tail=(0, 0, 0), ears=0, off=None, sword=None, **more):
    """left, right: where his hands are, from the saddle: (left, up, forward) as he sits. blade: how his sword lies, from how he sits; roll: about itself.
    feet: hooves in the world, or as (left, up, forward) from the middle of the horse's back under a key h or f with an x before it. wind: how far his
    cloak, plume and tail stream. off: where he is, and how he's turned, once he isn't on it."""
    k = {'horse': {'r': horse, 'p': by}, 'neck': neck, 'rider': rider, 'chest': chest}
    if off:
        o, m = R.frame('horse', k)
        at, turned = off
        k['rider'] = {'r': angles(mul(flip(m), turn(*turned))), 'p': (lambda v: (v[0], -v[1], v[2]))(less(back(m, less(WORLD(at), o)), s.parts['rider']['at']))}
    o, m = R.frame('rider', k)
    out = lambda o, m, v: WORLD(plus(o, on(m, (v[0], -v[1], -v[2]))))
    k |= {'left': {'to': out(o, m, left)}, 'right': {'to': out(o, m, right), 'turn': angles(mul(m, turn(*blade)))}}
    ho, hm = R.frame('horse', k)
    for name, v in (feet or {}).items():
        if name[0] == 'x': k[name[1:]] = {'to': out(ho, hm, v[:3]), 'turn': angles(mul(hm, turn(*(v[3:] or (0,)), 0, 0)))}
        else: k[name] = v
    p = R.pose(**k)
    p |= {'head': head, 'helm': look, 'sword': (0, 0, roll) if sword is None else sword, 'jaw': (open, 0, 0), 'cloak': (wind, 0, 0), 'cloak_low': (wind * .5, 0, 0), 'plume': (wind * .4, 0, 0), 'tail': (wind * .9 + tail[0], tail[1], tail[2]), 'tail_tip': (wind * .25, 0, tail[2] * .8), 'mane': (-wind * .08, 0, 0), 'cloth_back': (wind * .1, 0, 0)}
    for q, k_ in (('left', 1), ('right', -1)):
        p[f'ear_{q}'] = (-ears, 0, 0)
        p[f'cloth_{q}'] = (wind * .15, 0, -k_ * (3 + wind * .12))
    return p | more


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth(between(P, keys, .04) if name == 'WHEEL' else [(t, P(**k)) for t, k in keys]), **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
STILL = dict(right=(-7.5, 5, 6), blade=(-84, 0, 0))
paw = lambda lift, z=0: {'f_right': {'to': (-3.6, 3 + lift, 10 + z), 'turn': (lift * 7, 0, 0)}}
# The horse can't keep still. He can.
go('IDLE', 5, [(0, {}), (.5, dict(neck=(-8, 0, 0), head=(10, 0, 0), ears=20)), (.9, dict(neck=(6, 6, 0), head=(-14, 0, 8), tail=(0, 0, 16), feet=paw(6, 2))), (1.15, dict(neck=(2, 8, 0), head=(4, 0, -6), feet=paw(6, 6), tail=(0, 0, -10))), (1.35, dict(neck=(8, 8, 0), feet=paw(0, 5))), (1.6, dict(neck=(8, 6, 0), feet=paw(0, -5), by=(0, -.6, 0))), (1.8, dict(neck=(4, 4, 0), feet=paw(5, -2), tail=(0, 0, 14))), (2.05, dict(neck=(-2, 0, 0), open=14, by=(0, 0, 0))),
               (2.6, dict(neck=(-12, -10, 0), head=(16, -8, 0), open=20, ears=34, horse=(0, 0, 2), by=(.6, 0, 0), tail=(0, 0, -12))), (3.1, dict(neck=(4, -14, 0), head=(-8, -6, 0), open=2, horse=(0, 0, 2), by=(.6, 0, 0), feet={'h_left': {'to': (3.8, 4.4, -12), 'turn': (24, 0, 0)}})), (3.7, dict(neck=(0, -10, 0), head=(6, 0, 0), ears=10, horse=(0, 0, 1), feet={'h_left': {'to': (3.8, 4.4, -12), 'turn': (24, 0, 0)}}, tail=(0, 0, 10))), (4.3, dict(neck=(-4, 0, 0), look=(0, 4, 0))), (5, {})], loop=True)


def stride(t):
    """At the walk."""
    a = tau * t
    return dict(feet=feet(t, WALK, 24, 5, .62, 40), by=(0, .6 * cos(2 * a), 0), horse=(1.2 * sin(2 * a), 0, 1.4 * sin(a)), neck=(4 * sin(2 * a + .6), 0, 0), head=(-3 * sin(2 * a + .6), 0, 0), tail=(0, 0, 9 * sin(a)), rider=(-1.2 * sin(2 * a), 0, -1.6 * sin(a)), chest=(1.5 * sin(2 * a - .6), 0, 0), right=(-7.5, 5 + .4 * sin(2 * a), 6), blade=(-84 + 2 * sin(2 * a), 0, 2 * sin(a)), wind=5 + 2 * sin(2 * a))


go('WALK', 1.2, [(1.2 * i / 12, stride(i / 12)) for i in range(13)], loop=True)
RIGHT = dict(right=(-13, 2, 1), blade=(23, 96, 0), roll=90, rider=(0, 0, -9), chest=(8, 14, -8), look=(0, -12, 0))
LEFT = dict(right=(9, 5, 9), blade=(22, -96, 0), roll=-90, rider=(0, 0, 13), chest=(12, -34, 12), look=(0, 34, -10), left=(6, 4, 9))
plus3 = lambda a, b: tuple(x + y for x, y in zip(a, b))


def gallop(t, side):
    """Four beats and then nothing under it."""
    a = tau * t
    pitch, lag = 8 * sin(a - tau * .4), 8 * sin(a - tau * .52)
    k = dict(side, feet=feet(t, GALLOP, 46, 11, .3, 74), horse=(pitch, 0, 0), by=(0, 1 + 3 * cos(a - tau * .92), 0), neck=(16 + 1.3 * lag, 0, 0), head=(-16 - .5 * lag, 0, 0), ears=40, open=16 + 6 * sin(a), wind=52 + 7 * sin(a + 1), tail=(0, 0, 6 * sin(a)))
    k['rider'] = plus3(side['rider'], (18 - pitch * .9, 0, 0))
    k['chest'] = plus3(side['chest'], (10 + .5 * lag, 0, 0))
    k['look'] = plus3(side['look'], (-22 + .3 * lag, 0, 0))
    k['right'] = plus3(side['right'], (0, .8 * sin(a - 1), 0))
    k['blade'] = plus3(side['blade'], (1.8 * sin(a - 1), 0, 0))
    return k


for name, side in (('RIDE_RIGHT', RIGHT), ('RIDE_LEFT', LEFT)): go(name, .44, [(.44 * i / 12, gallop(i / 12, side)) for i in range(13)], loop=True)
# The sword upright before his helm.
up = dict(right=(-1.5, 13, 8), blade=(-90, 0, 0), chest=(-2, -10, 0), look=(0, 8, 0))
go('SALUTE', 1.8, [(0, {}), (.3, dict(right=(-10, 2, 10), blade=(-40, 14, 0), chest=(6, 6, 0), neck=(4, 0, 0))), (.65, {**up, 'neck': (-8, 0, 0), 'head': (12, 0, 0), 'ears': 20}), (1.0, {**up, 'look': (8, 8, 0), 'neck': (-10, 0, 0), 'head': (14, 0, 0), 'ears': 30, 'right': (-1.5, 13.6, 8)}), (1.2, {**up, 'look': (0, 8, 0), 'neck': (-4, 0, 0)}), (1.42, dict(right=(-12, 8, 9), blade=(-10, 50, 0), roll=40, chest=(4, 10, 0))), (1.8, {})])


def rear(name, side, across):
    """It goes up on its hind legs, and by the top of it there's no doubting which side the sword's on."""
    def at(u, lift, **k):
        fore = lambda x, b: (x, -14 + b, 17 + b * .6, 60)
        return dict(horse=(-40 * u, 0, 0), by=(0, 4.5 * u, 7 * u), feet={'xf_left': fore(4, lift), 'xf_right': fore(-4, 6 - lift)} if u > .3 else None, neck=(-14 * u, 0, 0), head=(26 * u, 0, 0), rider=(24 * u, 0, 0), wind=8 * u, ears=40 * u, open=6 + 24 * u, **k)
    half = lambda f: {k: tuple(a + (b - a) * f for a, b in zip(dict(right=(-7.5, 5, 6), blade=(-84, 0, 0), chest=(0, 0, 0), look=(0, 0, 0))[k], side[k])) for k in ('right', 'blade', 'chest', 'look')}
    ride = gallop(0, side)
    mid = dict(right=(-3, 13, 9), blade=(-60, -40, 0), chest=(0, -18, 6), look=(0, 12, 0)) if across else dict(right=(-11, 12, 4), blade=(-50, 60, 0), chest=(0, 8, -4), look=(0, -6, 0))
    out = dict(side, blade=(6, side['blade'][1], 0), right=plus3(side['right'], (0, 4, 0)))
    lean = out.pop('rider')
    go(name, 1.3, [(0, {}), (.22, dict(by=(0, -2.6, 2), horse=(5, 0, 0), neck=(10, 0, 0), ears=30, **{k: v for k, v in mid.items() if k != 'look'})), (.5, at(.7, 1, **mid, roll=side['roll'] * .5)), (.75, {**at(1, 6, **out), 'rider': plus3((24, 0, 0), lean)}), (.95, {**at(1.06, 0, **out), 'rider': plus3((26, 0, 0), lean)}), (1.1, {**at(.8, 5, **{**out, 'blade': side['blade']}), 'rider': plus3((22, 0, 0), lean), 'wind': 20}), (1.3, ride)], ends=True)


rear('REAR', RIGHT, False)
rear('REAR_LEFT', LEFT, True)
# Too many are close. It turns under him with the blade straight out.
FLAT = dict(right=(3, 5, 11), blade=(6, -26, 0), roll=90, chest=(14, -22, 0), look=(4, 14, 0))
OUT = dict(right=(-13.5, 4, 2), blade=(17, 92, 0), roll=90, rider=(0, 0, -6), chest=(6, 18, -4))
trot = lambda i: {f'x{n}': (x, (up - BACK) + (5 if (j + i) % 2 else 0), z * .8, 30 if (j + i) % 2 else 0) for j, (n, (x, up, z)) in enumerate(STAND.items())}
go('WHEEL', 2.1, [(0, {}), (.35, dict(FLAT, horse=(0, 6, 0), neck=(8, 0, 0), ears=20)), (.7, dict(FLAT, horse=(2, 12, 0), by=(0, -1.4, 0), neck=(14, 10, 0), ears=36, open=14)), (1, dict(FLAT, horse=(-4, 17, 0), by=(0, -2, 1), neck=(8, 14, 0), chest=(20, -30, 0), ears=40, open=20)),
                  (1.07, dict(OUT, horse=(-9, -20, 0), by=(0, 1, 2), feet=trot(0), wind=20, neck=(4, -16, 0))), (1.14, dict(OUT, horse=(-11, -110, 0), by=(0, 2, 2), feet=trot(1), wind=34, neck=(2, -20, 0))), (1.21, dict(OUT, horse=(-11, -205, 0), by=(0, 2, 2), feet=trot(0), wind=38, neck=(2, -20, 0))), (1.29, dict(OUT, horse=(-7, -300, 0), by=(0, 1, 1), feet=trot(1), wind=34, neck=(4, -14, 0))), (1.4, dict(OUT, horse=(3, -366, 0), by=(0, -1.6, 0), feet=trot(8) if False else None, wind=22, right=(-10, 3, 8), blade=(20, 50, 0))),
                  (1.65, dict(right=(-10, 3, 8), blade=(4, 34, 0), roll=60, horse=(0, -360, 0), wind=8, chest=(4, 4, 0))), (2.1, dict(horse=(0, -360, 0)))], ends=True)
SHOWS = dict(left=(3, 12, 15), chest=(4, 16, 0), look=(4, -14, 0), neck=(-4, 0, 0))
go('POINT', 2, [(0, {}), (.3, dict(left=(6, 8, 10), chest=(-3, 4, 0), by=(0, -.8, .6), neck=(-14, 0, 0), head=(16, 0, 0), open=18, ears=20)), (.55, SHOWS), (.7, {**SHOWS, 'left': (3, 12.4, 15.4)}), (1.2, {**SHOWS, 'head': (-4, 0, 4), 'neck': (0, -4, 0), 'tail': (0, 0, 10)}), (1.6, {**SHOWS, 'look': (8, -14, 0)}), (2, {})])
# Not together. It goes down on its knees and he goes on over its head, and then it lies down.
kneel = {'f_left': {'to': (3.6, 2.4, 3), 'turn': (70, 0, 0)}, 'f_right': {'to': (-3.6, 2.4, 2), 'turn': (70, 0, 0)}}
SPREAD = {'thigh_left': (44, 0, 20), 'thigh_right': (38, 0, -14), 'shin_left': (-40, 0, -14), 'shin_right': (-20, 0, -12)}
lies = {'xf_left': (3, -17, 15, 20), 'xf_right': (-3, -18, 11, 30), 'xh_left': (4, -20, -12, 10), 'xh_right': (-3, -19, -17, 10)}
go('DEATH', 2.6, [(0, {}), (.25, dict(neck=(-20, 0, 0), head=(20, 0, 10), open=24, by=(0, 1, 1), chest=(-14, 0, 6), look=(-14, 0, 0))), (.6, dict(horse=(20, 0, 0), by=(0, -7, 1), feet=kneel, neck=(20, 0, 0), chest=(20, 0, 0), right=(-9, 6, 9), blade=(-20, 20, 0), wind=10, rider=(4, 0, 0))),
                  (.85, dict(horse=(22, 0, 3), by=(0, -8, 0), feet=kneel, neck=(30, 0, 0), off=((1, 27, 17), (70, 0, 4)), left=(5, 12, 9), right=(-9, 12, 8), blade=(-30, 30, 0), wind=24, **SPREAD)), (1.05, dict(horse=(14, 0, 14), by=(0, -10, 0), feet=kneel, neck=(26, 0, 0), off=((-3, 19, 31), (150, 0, 8)), left=(8, 14, 6), right=(-12, 10, 6), blade=(-20, 50, 0), wind=14, **SPREAD)),
                  (1.25, dict(horse=(6, 0, 40), by=(3, -14, 0), feet=lies, neck=(14, 0, 0), off=((-6, 10, 42), (232, 0, 10)), left=(9, 12, 3), right=(-14, 9, 3), blade=(-6, 70, 0), **SPREAD)), (1.42, dict(horse=(0, 0, 76), by=(7, -19.5, 0), feet=lies, neck=(10, 0, 0), head=(6, 0, 0), off=((-7, 4.6, 47), (270, 0, 10)), left=(10, 11, 0), right=(-14, 8, -1), blade=(0, 84, 0), roll=90, look=(-10, 0, 0), **SPREAD)),
                  (1.6, dict(horse=(0, 0, 88), by=(8, -21, 0), feet=lies, neck=(14, 0, 0), open=18, off=((-7, 5.4, 48), (266, 0, 10)), left=(10, 11, 1), right=(-14, 8, -1), blade=(0, 84, 0), roll=90, **SPREAD)), *((t, dict(horse=(0, 0, 87), by=(8, -21, 0), feet=lies, neck=(n, 0, 0), open=o, off=((-7, 4.6, 48), (270, 0, 10)), left=(10, 11, 0), right=(-14, 8, -1), blade=(0, 84, 0), roll=90, look=(0, 24, 0), **SPREAD)) for t, n, o in ((1.8, 6, 14), (2.1, 9, 10), (2.6, 9, 10)))], ends=True)
s.settle('horse', leave=('sword', 'cloak', 'plume', 'hand_left', 'low_left', 'foot_left', 'foot_right', 'shin_left', 'shin_right', 'cloth_left', 'ear_left'))
MADE = [s]
