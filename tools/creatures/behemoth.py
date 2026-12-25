"""Behemoth, drawn at twice the size of this: a hill that grazes. Brass and iron where the hide has worn, and dead olives rooted along its back."""
import math

from limbs import Limbs, between, smooth
from sculpt import *

sin, cos, tau, pi = math.sin, math.cos, 2 * math.pi, math.pi
SIDES = (('left', 1), ('right', -1))
HIDE = hexes('15130f 26231b 3a3628 524c38 6b644a 867d5e a1977a')
MOSS = hexes('1c2012 2e3519 455024 616d33 828a48 a5a565')
BRASS = hexes('2c1c0c 55380f 865c1c b98a32 e0bb5c f6e4a0')
IRON = hexes('101216 1f2329 343a42 4e565f 6f7881 959da3')
WOOD = hexes('1c1815 332c26 4d443a 6b6052 8a7e6c a89c86')
LEAF = hexes('3a3d28 565a3a 74774e 959468')
TUSK = hexes('3a2f20 6a5a3e 9a8860 c4b488 e4dab8')
s = Sculpt('Behemoth', 'malkuth/behemoth', seed=891, note='He drinketh up a river, and hasteth not.')


def hide(base=3, worn=.0, moss=0, wet=0, metal_=BRASS):
    """Skin like a dried fen: plates with cracks between them, moss on what looks up, mud on what's low, and metal where it has rubbed through."""
    def at(p):
        n = p.noise
        # The cracks are where two slow waves meet.
        a, b = n(p.X, p.Y, p.Z, 6), n(p.X + 40, p.Y, p.Z + 9, 9)
        crack = min(abs(a), abs(b)) < .045
        t = base + 1.1 * b + .5 * n(p.X, p.Y, p.Z, 2) + p.light * .8 + p.r.uniform(-.2, .2)
        if p.face not in ('top', 'bottom'): t -= 1.1 * (p.y / max(1, p.h - 1)) ** 2 + .3
        if worn and a > .52 - worn: return pick(metal_, 2.6 + 2.2 * (a - .3) + (1.4 if n(p.X, p.Y, p.Z, 1.2) > .35 else 0)) if a > .57 - worn else pick(HIDE, 0)
        if moss and (p.face == 'top' or p.face != 'bottom' and p.y < moss * (3 + 5 * n(p.X, 0, p.Z, 3))) and b > -.5: return pick(MOSS, 2.4 + 1.3 * n(p.X, p.Y, p.Z, 3) + p.r.uniform(-.5, .5) - (.9 if crack else 0))
        if crack: return pick(HIDE, .6)
        if wet and p.face not in ('top', 'bottom') and p.y > p.h * (1 - wet) + 2 * n(p.X, 0, p.Z, 4): return pick(HIDE, 1 + (1.6 if n(p.X, p.Y * .4, p.Z, 2) > .4 else 0))
        return pick(HIDE, t)
    return at


bone = lambda ramp, base=3: lambda p: pick(ramp, base + 1.2 * p.light - .5 + .9 * p.noise(p.X, p.Y, p.Z, 3) + (1.2 if p.x == 0 or p.y == 0 else 0) - (1 if p.x == p.w - 1 or p.y == p.h - 1 else 0))
grass = lambda p: (None if p.y < 9 * abs(p.noise(p.round * 1.4, 0, 1, 1)) + 1 else pick(MOSS, 4.4 - 3 * p.y / p.h + (p.round % 2) * .7)) if p.face not in ('top', 'bottom') else None

# ==== The hill ====
s.part('body', None, (0, 24 - 62, 0), (-26, -22, -14, 52, 46, 36, hide(3, moss=1)), (-22, -30, -12, 44, 10, 34, hide(3.2, moss=2)), (-20, 22, -12, 40, 6, 32, hide(1.8, wet=1)))
s.part('hips', 'body', (0, -2, 20), (-24, -16, -2, 48, 40, 28, hide(3, worn=.06, moss=1, metal_=IRON)), (-19, -21, -2, 38, 8, 24, hide(3.2, moss=2)), (-16, -10, 24, 32, 26, 7, hide(2.6, worn=.1, metal_=IRON)))
s.part('chest', 'body', (0, -4, -14), (-28, -28, -24, 56, 54, 28, hide(3.1, moss=1)), (-23, -38, -20, 46, 12, 26, hide(3.3, moss=2)), (-15, -44, -14, 30, 8, 18, hide(3.4, moss=2)), (-20, 24, -20, 40, 6, 22, hide(1.8, wet=1)))
# Four ribs a side stand out of it.
for q, k in SIDES:
    for i in range(4):
        z = -8 + 9 * i
        s.part(f'rib_{i}_{q}', 'body', (25 * k, -19 + abs(i - 1), z - 2), (-2, 0, -2, 5, 22, 4, bone(BRASS), {'share': 'rib'}), (-2 + (0 if k > 0 else -1), 20, -2, 5, 16, 4, bone(BRASS, 2.4), {'share': 'rib_b'}), rot=(0, 0, 5 * k))
    s.part(f'blade_{q}', 'chest', (27.4 * k, -20, -12), (-1.5, 0, -8, 3, 26, 16, lambda p: bone(IRON, 3)(p) if p.noise(p.X, p.Y, p.Z + 30, 6) > -.25 else pick(HIDE, 1), {'share': 'blade'}), (-2, 4, -2, 4, 26, 4, bone(IRON, 3.4), {'share': 'ridge'}), rot=(14, 0, 3 * k))
for i, (up, y, z) in enumerate((('chest', -46, -10), ('chest', -45.4, 0), ('body', -31.6, -4), ('body', -31, 9), ('hips', -22.6, 4), ('hips', -21.6, 16))):
    s.part(f'knob_{i}', up, (0, y, z), (-3, -4, -3.5, 6, 7, 7, bone(IRON, 3), {'share': 'knob'}), rot=(-12, 0, 0))
for i, (up, x, y, z, w) in enumerate((('chest', -13, -43, 2, 20), ('chest', 12, -40, -6, 18), ('body', 12, -30, 6, 22), ('body', -14, -30, 14, 18), ('hips', 6, -21, 12, 22))):
    s.part(f'grass_{i}', up, (x, y, z), (-w / 2, -9, -5, w, 11, 10, grass))


def bough(p):
    """What a dead olive has left: grey twigs, and a few leaves that won't let go."""
    x, y = p.x - p.w / 2 + .5, p.h - 1 - p.y
    a = math.atan2(x, y + 1)
    r = math.hypot(x, y)
    twig = abs(sin(a * 4.5 + .5 * sin(r * .7))) < .24 + .3 / (1 + r * .2) and r < p.h * (.8 + .2 * sin(a * 7))
    if twig: return pick(WOOD, 3.6 - .06 * r + p.r.uniform(-.4, .4))
    return pick(LEAF, 1.6 + 1.4 * p.r.random()) if r > p.h * .45 and p.noise(p.x, p.y, p.box['n'], 2) > .34 else None


for i, (up, x, y, z, lean) in enumerate((('chest', 7, -43, 1, 12), ('body', -9, -30, 4, -14), ('hips', 9, -20, 8, 8))):
    s.part(f'tree_{i}', up, (x, y, z), (-2, -14, -2, 4, 16, 4, wood(WOOD, base=2.4), {'share': 'trunk'}), (-1.4, -24, -1.4, 3, 12, 3, wood(WOOD, base=3), {'share': 'trunk_b'}), rot=(4, 40 * i, lean))
    s.part(f'bough_{i}', f'tree_{i}', (0, -15, 0), (-13, -22, 0, 26, 24, 1, bough, {'share': 'bough'}), rot=(0, 20, 0))
    s.part(f'bough_b_{i}', f'tree_{i}', (0, -13, 0), (-13, -22, 0, 26, 24, 1, bough, {'share': 'bough'}), rot=(0, 110, 0))

# ==== Its head: low, and as wide as a gate ====
s.part('neck', 'chest', (0, 0, -22), (-19, -18, -18, 38, 36, 22, hide(3, moss=1)), (-14, 14, -16, 28, 8, 18, hide(1.8, wet=1)), rot=(26, 0, 0))
s.part('head', 'neck', (0, 0, -16), (-16, -14, -20, 32, 24, 22, hide(3.2, moss=.6)), (-20, -8, -40, 40, 16, 24, hide(3.3, worn=.04)), (-17, -11, -38, 34, 4, 22, hide(3.6)), rot=(-14, 0, 0))
# One plate of iron over the brow, that was skull once and still is.
s.part('brow', 'head', (0, -13, -14), (-18, -5, -8, 36, 8, 14, lambda p: bone(IRON, 3.2)(p) if p.face != 'bottom' else pick(IRON, .6)), (-13, -9, -4, 26, 5, 9, bone(IRON, 3)), rot=(10, 0, 0))
for q, k in SIDES:
    s.part(f'eye_{q}', 'head', (16.6 * k, -6, -13), (-1, -2, -2.5, 2, 4, 5, lambda p: (((250, 206, 120), True) if 1 <= p.x <= 3 and 1 <= p.y <= 2 else pick(HIDE, .4)) if p.face in ('left', 'right') else pick(HIDE, 1)))
    s.part(f'nose_{q}', 'head', (11 * k, -10.6, -36), (-4, -3, -3, 8, 5, 7, lambda p: pick(HIDE, .2) if p.face == 'front' and 2 <= p.x <= 5 and 1 <= p.y <= 3 else hide(3.5)(p)), rot=(8, 10 * k, 0))
    s.part(f'horn_{q}', 'brow', (16 * k, -1, 0), (0 if k > 0 else -14, -4, -4, 14, 8, 8, horn(BRASS, along='x', ring=4, base=2.6), {'share': 'horn'}), rot=(0, 14 * k, 18 * k))
    s.part(f'horn_b_{q}', f'horn_{q}', (12 * k, 0, 0), (0 if k > 0 else -14, -3, -3, 14, 6, 6, horn(BRASS, along='x', ring=4, base=3), {'share': 'horn_b'}), rot=(0, 52 * k, 10 * k))
    s.part(f'horn_c_{q}', f'horn_b_{q}', (12.6 * k, 0, 0), (0 if k > 0 else -11, -2, -2, 11, 4, 4, horn(BRASS, along='x', ring=4, base=3.8), {'share': 'horn_c'}), rot=(0, 34 * k, -28 * k))
    s.part(f'ear_{q}', 'head', (15 * k, -9, -1), (0 if k > 0 else -13, -3, -1, 13, 8, 2, lambda p: None if p.y > 3 + 4 * abs(p.noise(p.X, 0, 0, 2)) + 1 else hide(2.8)(p)), rot=(0, -24 * k, 28 * k))
teeth = lambda p: (pick(TUSK, 3 - p.y * .25 + (p.x % 5 == 1)) if p.x % 5 in (0, 1, 2) else pick(HIDE, .3)) if p.face not in ('top', 'bottom') else pick(HIDE, .3)
s.part('gum', 'head', (0, 8, -20), (-17, 0, -18, 34, 4, 30, teeth))
s.part('jaw', 'head', (0, 9, -2), (-18, 0, -37, 36, 9, 38, hide(2.8, wet=.4)), (-15, -3, -34, 30, 4, 32, teeth), (-12, 8, -30, 24, 4, 26, hide(1.8, wet=1)))
s.part('beard', 'jaw', (0, 9, -26), (-14, 0, -4, 28, 24, 8, lambda p: None if p.face in ('top', 'bottom') or p.y > 23 - 13 * abs(p.noise(p.round * 1.2, 0, 2, 1)) or p.round % 3 == 2 else pick(MOSS, 3 - 2.4 * p.y / p.h + (p.round % 2))))
for q, k in SIDES:
    s.part(f'tusk_{q}', 'jaw', (15.6 * k, 0, -32), (-3, -13, -3, 6, 16, 6, horn(TUSK, ring=4, base=2.4), {'share': 'tusk'}), rot=(24, 0, 14 * k))
    s.part(f'tusk_b_{q}', f'tusk_{q}', (0, -12, 0), (-2, -11, -2, 4, 12, 4, horn(TUSK, ring=4, base=3.2), {'share': 'tusk_b'}), rot=(-34, 0, -10 * k))


# ==== He moveth his tail like a cedar ====
def cedar(p):
    if p.face in ('front', 'back') and p.box['size'][2] > 10: return wood(WOOD, base=2)(p)
    a = p.X + p.Y * 1.3
    return pick(HIDE, .8) if int(a * .8 + 2 * p.noise(p.X, p.Y, p.Z, 5)) % 5 == 0 else pick(WOOD, 2.2 + 1.2 * p.noise(p.X, p.Y, p.Z * .3, 3) + p.light)


def frond(p):
    """A flat bough of it, needles both ways."""
    if p.face not in ('top', 'bottom'): return None
    x, z = abs(p.x - (p.w - 1) / 2), (p.Z - p.box['at'][2]) / p.box['size'][2]
    wide = (p.w / 2) * (1 - z) ** .7 * (.75 + .25 * sin(z * 40))
    if x > wide or (x > 1 and int(x + z * p.box['size'][2] * 1.2) % 3 == 0): return None
    return pick(WOOD, 2.4) if x < 1 else pick(MOSS, 1.6 + 1.6 * z + p.r.uniform(-.5, .5) - (p.face == 'bottom'))


up = 'hips'
for i, (w, long, at) in enumerate(((20, 26, (0, -6, 27)), (15, 26, (0, 0, 23)), (11, 24, (0, 0, 23)), (7, 22, (0, 0, 21)))):
    s.part(f'tail_{i}', up, at, (-w / 2, -w / 2, -2, w, w, long, cedar), rot=((-34, 6, 10, 12)[i], 0, 0))
    up = f'tail_{i}'
    if i:
        for q, k in SIDES: s.part(f'frond_{i}_{q}', up, (w / 2 * k * .7, 0, 6), (-8, 0, 0, 16, 1, 26 - 2 * i, frond, {'share': f'frond_{i}'}), rot=(-10, 52 * k, 16 * k))
        s.part(f'frond_{i}_top', up, (0, -w / 2, 4), (-8, 0, 0, 16, 1, 26 - 2 * i, frond, {'share': f'frond_{i}'}), rot=(24, 0, 0))

# ==== Four pillars ====
A, C = 24, 24
LEGS, STAND = {}, {}
for q, k in SIDES:
    for e, up, at, z in (('f', 'chest', (19 * k, 10, -10), 22), ('h', 'hips', (17 * k, 10, 12), -32)):
        n = f'{e}{q[0]}'
        s.part(f'{e}_{q}', up, at, (-10, -10, -12, 20, 36, 24, hide(3, worn=.05, moss=.4, metal_=IRON if e == 'h' else BRASS), {'share': f'{e}_upper'}))
        s.part(f'{e}_low_{q}', f'{e}_{q}', (0, A, 0), (-8, -4, -9, 16, 27, 18, hide(2.8, worn=.12, wet=.3, metal_=IRON if e == 'h' else BRASS), {'share': f'{e}_lower'}), (-8.6, -5, -10, 17, 8, 6, bone(IRON if e == 'h' else BRASS, 2.8), {'share': f'{e}_knee'}))
        s.part(f'{e}_foot_{q}', f'{e}_low_{q}', (0, C, 0), (-11, -4, -12, 22, 8, 23, hide(2.2, wet=.5), {'share': f'{e}_foot'}), *((x, -2, -16, 6, 6, 6, bone(IRON, 2.6), {'share': 'toe'}) for x in (-10, -3, 4)))
        LEGS[n] = (f'{e}_{q}', f'{e}_low_{q}', f'{e}_foot_{q}', A, C, (.1 * k, 0, -1 if e == 'f' else 1), True)
        STAND[n] = (20 * k, 4, z)
L = Limbs(s, LEGS, STAND)
KIDS = ('tree_0', 'tree_1', 'tree_2')


def P(body=(0, 0, 0), by=(0, 0, 0), chest=(0, 0, 0), hips=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), jaw=0, tail=(0, 0), lag=0, sway=(0, 0), ears=0, beard=0, **feet):
    """tail: how far it swings to his left, and up. lag: how far each length of it is behind the last. sway: what grows on him, forward and to his left."""
    p = L.pose(body={'r': body, 'p': by}, chest=chest, hips=hips, neck=neck, **feet)
    p |= {'head': head, 'jaw': (jaw, 0, 0), 'beard': (-(neck[0] + head[0] + jaw) * .7 + beard, 0, 0), 'ear_left': (0, 0, ears), 'ear_right': (0, 0, -ears * .6)}
    for i in range(4): p[f'tail_{i}'] = (tail[1] * (1 if i == 0 else .6), tail[0] * (1 - lag * i), 0)
    for i in range(3): p[f'tree_{i}'] = (sway[0] * (1 + .2 * i), 0, sway[1])
    for i in range(5): p[f'grass_{i}'] = (sway[0] * .7, 0, sway[1] * .7)
    return p


def go(name, seconds, keys, step=.15, **more):
    s.move(name, seconds, smooth(between(P, keys, step)), **more)


s.thin = .15
DOWN = dict(neck=(18, 0, 0), head=(-10, 0, 0))


def grazes(t):
    a = tau * t
    pull = max(0, sin(4 * a)) ** 2
    chew = sin(12 * a) if .5 < t < .9 else 0
    up = max(0, sin(a - pi)) ** 1.5
    return dict(by=(1.5 * sin(a), -1 + .8 * sin(2 * a), 0), body=(0, 0, 1.2 * sin(a)), chest=(1 + .8 * sin(2 * a), 0, 0), neck=(20 - 24 * up - 3 * pull * (1 - up), 14 * sin(a), 0), head=(-8 + 8 * pull * (1 - up) - 2 * up, 5 * sin(a), 4 * sin(2 * a) + 2.4 * chew), jaw=4 + 9 * max(0, sin(4 * a + 1.2)) * (1 - up) + 3 * abs(chew), tail=(16 * sin(2 * a), 0), lag=-.2, sway=(1.6 * sin(3 * a), 1.6 * sin(2 * a)), ears=14 * max(0, sin(5 * a)) ** 4, beard=4 * sin(4 * a))


go('GRAZE', 10, [(.25 * i, grazes(i / 40)) for i in range(41)], loop=True)


def step(t, o, n):
    """Three feet are always down. It goes up slowly, and it comes down all at once."""
    x, y, z = STAND[n]
    u = (t + o) % 1
    if u < .72: return {'to': (x, y, z + 36 * (.5 - u / .72)), 'turn': (0, 0, 0)}
    v = (u - .72) / .28
    return {'to': (x, y + 13 * sin(pi * v ** 1.35), z - 36 * cos(pi * v) / 2), 'turn': (20 * sin(pi * v) * (1 - v), 0, 0)}


def walks(t):
    a = tau * t
    f = {n: step(t, o, n) for n, o in dict(hl=0, fl=.22, hr=.5, fr=.72).items()}
    # Weight goes over the feet that are down, and drops onto each as it lands.
    drop = sum(max(0, 1 - ((t + o) % 1) / .16) for o in (0, .22, .5, .72))
    return dict(f, by=(3.4 * sin(a + .9), -3 - 1.7 * drop, 0), body=(0, 0, -2 * sin(a + .9)), chest=(0, 3.4 * sin(a), 2.4 * sin(a + .6)), hips=(0, -3 * sin(a), 2.6 * sin(a - .6)), neck=(4 + 3.4 * sin(2 * a), -4 * sin(a), 0), head=(-6 - 2 * sin(2 * a - .8), -2 * sin(a), 0), jaw=2, tail=(18 * sin(a - .8), -4), lag=.24, sway=(1.6 * sin(2 * a - 1), 2.6 * sin(a - .6)), ears=6 * sin(2 * a), beard=6 * sin(2 * a - 1.4))


go('WALK', 5, [(5 * i / 40, walks(2 * i / 40)) for i in range(41)], loop=True, step=.12)
LAID = dict(by=(0, -34, 0), fl=(24, 4, 44), fr=(-24, 4, 40), hl=(30, 4, -18), hr=(-30, 4, -18))


def lies(t):
    a = tau * t
    return dict(LAID, by=(0, -34 + .9 * sin(2 * a), 0), chest=(2 + .8 * sin(2 * a), 0, 0), neck=(-4 + 2 * sin(2 * a - .5), 8 * sin(a), 0), head=(-8 - sin(2 * a - .5), 4 * sin(a), 3 * sin(a)), jaw=1 + 3 * max(0, sin(2 * a)) ** 3, tail=(12 * sin(a), 14), lag=-.15, sway=(1.4 * sin(2 * a), 1.2 * sin(a)), ears=18 * max(0, sin(3 * a)) ** 6, beard=2 * sin(2 * a))


go('LIE', 10, [(.25 * i, lies(i / 40)) for i in range(41)], loop=True)
SHK = lambda n, k, much: dict(by=(2 * k * much, -4, 0), body=(0, 0, 5 * k * much), chest=(0, 0, -7 * k * much if n % 2 else -5 * k * much), hips=(0, 0, 6 * k * much), neck=(2, -8 * k * much, 0), head=(-8, -6 * k * much, 16 * k * much), jaw=6, ears=40 * k * much, sway=(0, -16 * k * much), tail=(-26 * k * much, 0), lag=-.3, beard=0)
go('SHAKE', 4.2, [(0, {}), (.6, dict(neck=(8, 30, 0), head=(-6, 20, 10), ears=20)), (1.2, dict(neck=(8, 32, 0), head=(-6, 22, 12), ears=-6)), (1.6, dict(by=(0, -5, 0), neck=(12, 0, 0), head=(-4, 0, 0)))] + [(1.85 + .19 * i, SHK(i, (-1) ** i, sin(pi * (i + 1) / 8))) for i in range(7)] + [(3.25, dict(by=(0, -3, 0), neck=(4, 0, 0), jaw=8, sway=(4, 2))), (3.6, dict(by=(0, -1, 0), neck=(-2, 0, 0), head=(-4, 0, 0), jaw=1, sway=(-2, -1))), (4.2, {})], step=.1)
BELL = dict(by=(0, 2, -4), body=(-5, 0, 0), chest=(-8, 0, 0), neck=(-44, 0, 0), head=(-10, 0, 0), jaw=34, ears=-20, tail=(0, -16))
go('ROAR', 4.6, [(0, {}), (.7, dict(by=(0, -6, 3), chest=(5, 0, 0), neck=(16, 0, 0), head=(10, 0, 0), jaw=2, sway=(-3, 0))), (1.4, dict(BELL, jaw=12, neck=(-30, 0, 0))), (1.75, BELL)] + [(1.75 + .16 * i, dict(BELL, neck=(-45 + 2 * (i % 2), 5 * sin(i * .7), 0), jaw=34 + 3 * (i % 2), sway=(3 * (-1) ** i, 0), beard=8 * (-1) ** i)) for i in range(1, 11)] + [(3.7, dict(BELL, chest=(-2, 0, 0), neck=(-16, 0, 0), jaw=10, by=(0, -2, 0))), (4.1, dict(by=(0, -4, 0), neck=(8, 0, 0), jaw=3, sway=(3, 0))), (4.6, {})])
s.settle(but=('GRAZE', 'WALK', 'SHAKE', 'ROAR', 'LIE'))
MADE = [s]
