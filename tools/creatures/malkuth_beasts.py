"""The animals of the ruined land (Isaiah 34): the jackal, the vulture, the screech owl, the arrow snake, the hairy one, and an ostrich. You see their eyes
first, so their eyes shine and very little else about them does."""
import math

from limbs import Limbs, between, smooth
from sculpt import *

sin, cos, tau, pi = math.sin, math.cos, 2 * math.pi, math.pi
SIDES = (('left', 1), ('right', -1))
MADE = []


def mover(s, pose, step=.08):
    s.thin = .12

    def go(name, seconds, keys, **more):
        s.move(name, seconds, smooth(between(pose, keys, step)), **more)
    return go


def paw(stand, u, reach, lift, down, tuck=0):
    """Where a foot is, so far through a stride: down for that much of it, going back, and then up and forward again."""
    x, y, z = stand
    u %= 1
    if u < down: return {'to': (x, y, z + reach * (.5 - u / down)), 'turn': (0, 0, 0)}
    v = (u - down) / (1 - down)
    return {'to': (x, y + lift * sin(pi * v), z - reach * cos(pi * v) / 2), 'turn': (tuck * sin(pi * v), 0, 0)}


# ==== The jackal ====
PELT = hexes('140f0f 241a18 3c2a22 5a3f2e 7d5a3e a07a54')
BACK = hexes('0c0a0d 17131a 26202a 3a323c')
j = Sculpt('Jackal', 'malkuth/jackal', seed=431, note='It waits for your torch to go out.')
pelt, sad = fur(PELT, base=2.4, shag=1), fur(BACK, base=1.6, shag=1, ragged=2)
j.part('body', None, (0, 9, 0), (-3, -3, -9, 6, 8, 8, pelt), (-2.4, -2.4, -1.4, 4.8, 5.4, 7, pelt), (-2.7, -2.8, 5, 5.4, 6.4, 5, pelt), (-3.3, -3.6, -8.6, 6.6, 4, 17, sad), (-1, -4.4, -8, 2, 2, 12, fur(BACK, base=2, shag=1.2, ragged=1)))
j.part('neck', 'body', (0, -1, -8), (-2.2, -2.4, -6, 4.4, 5.2, 7, pelt), (-2.6, -3, -4, 5.2, 4, 5, sad), rot=(-34, 0, 0))
j.part('head', 'neck', (0, -.4, -5.4), (-2.4, -2.6, -4.4, 4.8, 4.6, 5, pelt), (-1.2, -.7, -9.6, 2.4, 2, 6, fur(PELT, base=1.8, shag=.6)), (-.8, -1, -10, 1.6, 1.2, 1.2, flat((14, 10, 12))), rot=(30, 0, 0))
for q in ('left', 'right'): j.paint('head', 0, q, 1 if q == 'left' else 2, 1, ['yy'], {'y': (255, 214, 96)}, 'y')
j.paint('head', 0, 'front', 0, 1, ['y...y'], {'y': (255, 214, 96)}, 'y')
j.part('jaw', 'head', (0, 1.1, -2.6), (-1, 0, -6.4, 2, 1, 6.6, fur(PELT, base=1.4, shag=.6)), (-.9, -.7, -6.2, 1.8, 1, 5, lambda p: (214, 204, 180) if p.y == 0 and p.x % 2 == 0 and p.face != 'top' else None))
for q, k in SIDES: j.part(f'ear_{q}', 'head', (1.6 * k, -2, -.6), (-1.5, -3.6, -.5, 3, 4.2, 1, lambda p: pick(PELT, 1) if p.face == 'front' and 0 < p.x < p.w - 1 else pelt(p)), (-1, -5.6, -.4, 2, 2, .8, fur(BACK, base=1.4, shag=.6)), (-.5, -7.2, -.3, 1, 1.8, .6, fur(BACK, base=1.4, shag=.6)), rot=(-6, -18 * k, 12 * k))
j.part('tail', 'body', (0, -1.6, 9.4), (-1.2, -1, -1, 2.4, 2.4, 6, pelt), rot=(-52, 0, 0))
j.part('brush', 'tail', (0, .2, 4.4), (-1.7, -1.6, -.6, 3.4, 3.4, 8, fur(BACK, base=1.8, shag=1.2)), rot=(-14, 0, 0))
jl = {}
for q, k in SIDES:
    for e, z, top, a, b in (('f', -6.6, 2, 6.6, 6.4), ('h', 7.6, 1.6, 6.8, 6.8)):
        j.part(f'{e}_{q}', 'body', (2 * k, top, z), (-1.2, -2.4, -1.7 if e == 'f' else -2, 2.4, 8.4, 3.2 if e == 'f' else 4.2, pelt))
        j.part(f'{e}_low_{q}', f'{e}_{q}', (0, a, 0), (-.9, -.6, -.9, 1.8, b + .6, 1.8, fur(PELT, base=1.5, shag=.7)))
        j.part(f'{e}_paw_{q}', f'{e}_low_{q}', (0, b, 0), (-1.1, -.4, -2.2, 2.2, 1.4, 3.4, fur(BACK, base=1.4, shag=.6)))
        jl[f'{e}{q[0]}'] = (f'{e}_{q}', f'{e}_low_{q}', f'{e}_paw_{q}', a, b, (0, 0, -1 if e == 'f' else 1), True)
JS = {'fl': (1.9, 1, 7), 'fr': (-1.9, 1, 7), 'hl': (2.1, 1, -9), 'hr': (-2.1, 1, -9)}
for n in ('hl', 'hr'): jl[n] = (*jl[n][:5], (0, 0, 1), True)
JR = Limbs(j, jl, JS)


def JP(body=(0, 0, 0), by=(0, -1, 0), neck=(0, 0, 0), head=(0, 0, 0), jaw=2, ears=0, tail=(0, 0, 0), **feet):
    p = JR.pose(body={'r': body, 'p': by}, **feet)
    return p | {'neck': neck, 'head': head, 'jaw': (jaw, 0, 0), 'ear_left': (-ears, 0, ears * .4), 'ear_right': (-ears, 0, -ears * .4), 'tail': tail, 'brush': tuple(v * .6 for v in tail)}


go = mover(j, JP)
LOWER = dict(neck=(40, 0, 0), head=(-34, 0, 0))


def pace(t):
    a = tau * t
    f = {n: paw(JS[n], t + o, 13, 3.4, .62, 26) for n, o in {'hl': 0, 'fl': .25, 'hr': .5, 'fr': .75}.items()}
    # It goes along; its head doesn't.
    return dict(f, by=(.4 * sin(a), -1.8 + .3 * cos(2 * a), 0), body=(1.4 * sin(2 * a), 3 * sin(a), 0), neck=(38 + 2 * sin(2 * a), -3 * sin(a), 0), head=(-34 - 2 * sin(2 * a), 0, 0), tail=(14, 8 * sin(a), 0), ears=-4)


go('PACE', 1.1, [(1.1 * i / 16, pace(i / 16)) for i in range(17)], loop=True)
SITS = dict(body=(-30, 0, 0), by=(0, -6, 3), neck=(22, 0, 0), head=(6, 0, 0), hl={'to': (2.6, 1, -4)}, hr={'to': (-2.6, 1, -4)}, fl=(1.6, 1, 6), fr=(-1.6, 1, 6.6), tail=(70, 0, 0))
go('WAIT', 4, [(0, SITS), (.8, dict(SITS, head=(8, 0, 9), ears=-6)), (1.1, dict(SITS, head=(8, 0, 9), ears=8, jaw=2)), (1.9, dict(SITS, head=(4, 0, -7), neck=(24, 0, 0), tail=(70, 16, 0))), (2.6, dict(SITS, head=(4, 0, -7), neck=(20, 0, 0), jaw=12, tail=(70, 18, 0))), (3.1, dict(SITS, neck=(26, 0, 0), jaw=2, tail=(70, 4, 0))), (4, SITS)], loop=True)


def rush(t):
    a = tau * t
    f = {n: paw((JS[n][0], 1, JS[n][2]), t + o, 21, 6, .36, 60) for n, o in {'hl': 0, 'hr': .1, 'fl': .46, 'fr': .57}.items()}
    pitch = 9 * sin(a - 1.4)
    return dict(f, body=(pitch, 0, 0), by=(0, -2 + 1.6 * cos(a + .5), 0), neck=(48 - pitch, 0, 0), head=(-32, 0, 0), jaw=14 + 6 * sin(a), ears=60, tail=(-20 + 14 * sin(a - .6), 0, 0))


go('RUSH', .46, [(.46 * i / 14, rush(i / 14)) for i in range(15)], loop=True)
go('BITE', .8, [(0, LOWER), (.18, dict(body=(-6, 0, 0), by=(0, -4, 4), neck=(20, 0, 0), head=(-10, 0, 14), jaw=36, ears=50)), (.29, dict(body=(6, 0, 0), by=(0, -1.4, -5), neck=(46, 0, 0), head=(-48, 0, 6), jaw=2, ears=60, tail=(-30, 0, 0))), (.38, dict(body=(7, 6, 0), by=(0, -1.8, -5), neck=(50, 14, 0), head=(-40, 8, -24), jaw=0, ears=60)), (.47, dict(body=(5, -6, 0), by=(0, -1.8, -3), neck=(46, -14, 0), head=(-36, -8, 20), jaw=2, ears=50)), (.8, LOWER)])
UPW = dict(neck=(-26, 0, 0), head=(-34, 0, 0), jaw=26, ears=40, body=(-4, 0, 0), by=(0, -1, 0), tail=(20, 0, 0))
go('CALL', 2, [(0, LOWER), (.3, dict(neck=(10, 0, 0), head=(0, 0, 0))), (.5, UPW), (.62, dict(UPW, jaw=18)), *[(.72 + .13 * i, dict(UPW, jaw=30 if i % 2 else 14, neck=(-28 + 4 * (i % 2), 0, 0))) for i in range(7)], (1.62, dict(UPW, jaw=8, neck=(-6, 0, 0), head=(0, 0, 0), ears=-10)), (2, LOWER)])
j.settle(leave=('tail', 'jaw'), stick=('WAIT',))
MADE.append(j)

# ==== The vulture ====
VANE = hexes('100c0e 1e1719 302526 473836 62504a 80695c')
BALD = hexes('4a1f1c 7a3430 a45248 c67a68')
RUFF = hexes('6a5c50 968472 c0ae96 ded0b8')
BONE = hexes('2b2422 54473e 8a7860 bca988')
v = Sculpt('Vulture', 'malkuth/vulture', seed=432, note='They do not attack. They are early.')
down_, quill = fur(VANE, base=2.2, shag=1), feathers(VANE, base=2.6, w=3, h=4)


def pinions(long, base=2.4):
    """A wing from above: coverts at the front of it, and then long feathers, with gaps between them at its end."""
    def at(p):
        back = p.Z - p.box['at'][2]
        f = int(p.X) // 2
        if p.face != 'front' and back > long - 1 - 2.4 * abs(p.noise(f, 0, 0, 1)) - (abs(p.X) % 2 >= 1) * .6: return None
        if p.face not in ('top', 'bottom'): return pick(VANE, 1.6)
        t = base + (1 if back < long * .35 and (int(back) + f) % 3 == 0 else 0) - (.9 if abs(p.X) % 2 < 1 else 0) - .5 * back / long + p.r.uniform(-.2, .2)
        return pick(VANE, t - (.6 if p.face == 'bottom' else 0))
    return at


v.part('body', None, (0, 13, 0), (-3.6, -7, -3, 7.2, 9, 7, down_), (-4, -8, -2, 8, 4, 6.6, down_), (-3, 1, -1.6, 6, 3, 5.4, down_), rot=(28, 0, 0))
v.part('tail', 'body', (0, 1.6, 3.4), (-2.6, 0, -.6, 5.2, 8, 1.2, feathers(VANE, base=1.8, w=2, h=5)), rot=(12, 0, 0))
v.part('ruff', 'body', (0, -7, -1.6), (-3.2, -1.6, -2.8, 6.4, 3, 5.6, fur(RUFF, base=2, shag=1.2, ragged=1)), rot=(8, 0, 0))
v.part('neck', 'ruff', (0, -.6, -.6), (-1, -4.6, -1, 2, 5.4, 2, skin(BALD, base=1.6)), rot=(44, 0, 0))
v.part('neck_b', 'neck', (0, -4.4, 0), (-.9, -3.6, -.9, 1.8, 4.2, 1.8, skin(BALD, base=1.8)), rot=(12, 0, 0))
v.part('head', 'neck_b', (0, -3, 0), (-1.6, -2, -3, 3.2, 3.2, 4, skin(BALD, base=2.2)), (-.9, -1.4, -6, 1.8, 2, 3.4, horn(BONE, base=2)), (-.6, -.4, -6.8, 1.2, 2.8, 1.4, horn(BONE, base=.8)), rot=(-60, 0, 0))
for q in ('left', 'right'): v.paint('head', 0, q, 1 if q == 'left' else 2, 0, ['y'], {'y': (255, 176, 84)}, 'y')
for q, k in SIDES:
    wide = lambda x, w: (x, w) if k > 0 else (-x - w, w)
    a, b = wide(-.6, 8.6), wide(-.4, 14)
    v.part(f'wing_{q}', 'body', (3.4 * k, -6.6, .6), (a[0], -.6, -2, a[1], 1.2, 11, pinions(11)), rot=(0, 0, 0))
    v.part(f'tip_{q}', f'wing_{q}', (7.4 * k, .1, -.4), (b[0], -.5, -1.6, b[1], 1, 11, pinions(11, 1.9)))
    v.part(f'leg_{q}', 'body', (1.9 * k, 3.4, .6), (-1.3, -1, -1.4, 2.6, 4, 2.8, down_), (-.6, 2, -.6, 1.2, 5, 1.2, horn(BONE, base=1.4)))
    v.part(f'claw_{q}', f'leg_{q}', (0, 6.4, 0), (-1.4, 0, -2.8, 2.8, 1, 3.6, horn(BONE, along='z', base=1.4)), (-.5, 0, .4, 1, 1, 1.6, horn(BONE, base=1)))


def VP(body=(0, 0, 0), by=(0, 0, 0), neck=(0, 0, 0), bend=(0, 0, 0), head=(0, 0, 0), wing=(0, 0, 86), tip=(-14, -90, 0), hunch=0, tail=(0, 0, 0), legs=0, claw=0, ruff=0, uneven=0):
    """wing, tip: as its left is turned; folded unless it's said. legs: tucked back so far."""
    p = {'body': {'r': body, 'p': by}, 'neck': neck, 'neck_b': bend, 'head': head, 'tail': tail, 'ruff': (ruff, 0, 0)}
    for q, k in SIDES:
        u = uneven * k
        p[f'wing_{q}'] = {'r': (wing[0], wing[1] * k, (wing[2] + u) * k), 'p': (0, hunch, 0)}
        # Folded, its feathers lie over one another and over its back.
        shut = max(0, -tip[1] / 90)
        p[f'wing_{q}']['s'] = (1, 1, 1 - .42 * shut)
        p[f'tip_{q}'] = {'r': (tip[0] * shut, tip[1] * (1 - .5 * shut) * k, tip[2] * k), 'p': (-4 * k * shut, .4 * shut, 0)}
        p[f'leg_{q}'] = (legs - 28 - body[0], 0, 0)
        p[f'claw_{q}'] = (claw, 0, 0)
    return p


go = mover(v, VP)
go('PERCH', 6, [(0, {}), (.9, dict(head=(0, 0, 12), hunch=.3)), (1.05, dict(head=(4, 34, 0), neck=(0, 10, 0))), (2.0, dict(head=(4, 34, 4), neck=(0, 10, 0), hunch=.6)), (2.2, dict(head=(10, -20, -8), neck=(-4, -6, 0))), (3.0, dict(head=(10, -20, -8), neck=(-4, -6, 0), hunch=.2)), (3.2, dict(neck=(-10, 0, 0), head=(6, 0, 0), ruff=-6, wing=(0, 0, 76), hunch=1.4)), (3.5, dict(neck=(8, 0, 0), ruff=10, wing=(0, 0, 90), hunch=-.6)), (3.8, dict(neck=(2, 0, 0), wing=(0, 0, 84), hunch=.5)), (4.6, dict(head=(2, 12, 0))), (4.75, dict(head=(-4, 12, 14))), (5.4, dict(head=(-4, 12, 14), hunch=.3)), (6, {})], loop=True)
AIR = dict(body=(56, 0, 0), by=(0, 14, 0), neck=(-52, 0, 0), bend=(-24, 0, 0), head=(12, 0, 0), wing=(-84, 0, -14), tip=(0, 8, -5), tail=(-8, 0, 0), legs=86, claw=40)
go('SOAR', 4.6, [(4.6 * i / 12, dict(AIR, by=(0, 14 + .8 * sin(tau * i / 12), 0), wing=(-84, 0, -14 + 2.5 * sin(tau * i / 12)), tip=(0, 8, -5 + 4 * sin(tau * i / 12 - .8)), uneven=5 * sin(tau * i / 12 + 1), body=(56, 0, 6 * sin(tau * i / 12 + 1)), tail=(-8, 0, -12 * sin(tau * i / 12 + .6)), head=(12 + 4 * sin(tau * i / 6), 10 * sin(tau * i / 12), 0))) for i in range(13)], loop=True)
FLARE = dict(body=(-14, 0, 0), wing=(-20, 24, -24), tip=(0, 6, -10), tail=(40, 0, 0), legs=2, claw=0, neck=(4, 0, 0), head=(26, 0, 0))
go('LAND', 1.5, [(0, AIR), (.3, dict(FLARE, body=(10, 0, 0), by=(0, 13, 0), wing=(-40, 14, -40))), (.45, dict(FLARE, by=(0, 10, -1), wing=(-10, 30, 26), tip=(0, 0, 20))), (.62, dict(FLARE, by=(0, 6, -1), wing=(-30, 20, -40), tip=(0, 6, -20))), (.76, dict(FLARE, by=(0, 2, 0), wing=(-6, 30, 28), tip=(0, 0, 20))), (.88, dict(body=(8, 0, 0), by=(0, -1, -1), wing=(-10, 20, -16), tip=(0, -10, 0), neck=(14, 0, 0))), (1.05, dict(body=(-4, 0, 0), wing=(0, 4, 40), tip=(0, -60, 0), hunch=1)), (1.25, dict(wing=(0, 0, 92), hunch=-.4)), (1.5, {})])
EATS = dict(body=(34, 0, 0), by=(0, 0, 0), wing=(0, 6, 58), tip=(0, -76, 0), neck=(38, 0, 0), bend=(20, 0, 0), head=(0, 0, 0), tail=(-16, 0, 0))
go('FEED', 1.7, [(0, EATS), (.25, dict(EATS, neck=(46, 6, 0), head=(-10, 0, 20))), (.45, dict(EATS, neck=(44, -4, 0), head=(-12, 0, -24))), (.62, dict(EATS, body=(20, 0, 0), neck=(14, 0, 0), bend=(-6, 0, 0), head=(-14, 0, 0), wing=(0, 10, 40))), (.72, dict(EATS, body=(18, 0, 0), neck=(6, 0, 0), bend=(-16, 0, 0), head=(-30, 0, 0), wing=(0, 10, 42))), (.86, dict(EATS, body=(18, 0, 0), neck=(6, 0, 0), bend=(-10, 0, 0), head=(-16, 0, 0))), (1.2, dict(EATS, body=(20, 0, 0), neck=(10, 14, 0), head=(4, 26, 0))), (1.7, EATS)], loop=True)
v.settle(leave=('neck_b', 'head'), stick=('PERCH', 'FEED'))
MADE.append(v)

# ==== The screech owl. They are hers. ====
SOFT = hexes('17141c 27222c 3c3440 574c56 786c72 9c8f90')
FACE = hexes('6d6468 9d9390 c9beb2 e8dfd0 f8f3e8')
o = Sculpt('ScreechOwl', 'malkuth/screech_owl', seed=441, note='The word they turned into screech owl is a name.')
plume_, cover = feathers(SOFT, base=3.2, w=3, h=3, tips=FACE[:3]), feathers(SOFT, base=2.2, w=3, h=4)
HANDS = hexes('8a7c78 b5a69c d6c9ba efe6d6')


def breast(p):
    """Barred with pale in front, so that there's something of her to see besides the face."""
    if p.face == 'front' and int(p.y + 1.2 * p.noise(p.X, 0, 0, 2)) % 4 == 1: return pick(FACE, 1.3 + p.noise(p.X, p.Y, 0, 1.5))
    return plume_(p)


def dish(p):
    """A face for listening with: two pale hollows, a dark line between and round them, and eyes with nothing in them but the light."""
    if p.face != 'front': return cover(p)
    x, y = abs(p.x - (p.w - 1) / 2), p.y
    r = math.hypot((x - 2.4) * 1.05, (y - p.h * .42) * .82)
    if r > 4.4 or (x < 1 and y < 2): return pick(SOFT, 1 + .8 * p.noise(p.X, p.Y, 0, 2))
    if r > 3.5: return pick(SOFT, 2.4)
    return pick(FACE, 3.7 - .5 * (r < 1.9) - .5 * (x < 1) + .5 * p.noise(p.X, p.Y, 0, 2))


def soft(long, base=2.6):
    """An owl's wing: barred, and frayed all along the back of it, which is why nobody hears."""
    def at(p):
        back = p.Z - p.box['at'][2]
        if p.face not in ('top', 'bottom', 'front') and back > long - 3: return None
        if p.face not in ('top', 'bottom'): return pick(SOFT, 1.8)
        if back > long - 1.2 - 1.8 * abs(p.noise(p.X * 1.7, 0, 3, 1)): return None
        bar = int(back + 1.4 * p.noise(p.X, 0, 0, 3)) % 4 == 0
        # Pale underneath: that's the side of her that comes at you.
        if p.face == 'bottom': return pick(SOFT, 2.6 + p.r.uniform(-.3, .3)) if bar or back > long - 3 else pick(FACE, 1.5 - (.6 if int(abs(p.X)) % 3 == 0 else 0) + p.r.uniform(-.2, .2))
        t = base + (.9 if bar else 0) - (.7 if int(abs(p.X)) % 3 == 0 else 0) + p.r.uniform(-.2, .2)
        return pick(SOFT, t)
    return at


o.part('body', None, (0, 14, 0), (-4, -7.6, -3.4, 8, 12, 7, breast), (-3.4, 3, -2.8, 6.8, 3, 6, breast), (-3.6, -9, -3, 7.2, 3, 6.4, cover), rot=(10, 0, 0))
o.part('tail', 'body', (0, 4, 3), (-2.6, -.6, -.6, 5.2, 7, 1.2, feathers(SOFT, base=2.4, w=2, h=4)), rot=(14, 0, 0))
o.part('head', 'body', (0, -8, -.4), (-5, -8, -4, 10, 9, 8, dish), (-4, -9, -3.4, 8, 2, 7, cover), (-.8, -4.4, -5.4, 1.6, 3.6, 2, horn(hexes('211b20 4a3f42 7d6e68'), base=1.4)), rot=(-10, 0, 0))
o.paint('head', 0, 'front', 0, 2, ['.ggg..ggg.', '.kkk..kkk.', '.kyk..kyk.', '.gkg..gkg.'], {'g': FACE[1], 'k': (12, 8, 16), 'y': (255, 222, 146)}, 'y')
for q, k in SIDES:
    wide = lambda x, w: (x, w) if k > 0 else (-x - w, w)
    a, b = wide(-.6, 7.6), wide(-.4, 12)
    o.part(f'wing_{q}', 'body', (3.8 * k, -7, .4), (a[0], -.6, -2, a[1], 1.2, 11, soft(11)))
    o.part(f'tip_{q}', f'wing_{q}', (6.6 * k, .1, -.4), (b[0], -.5, -1.6, b[1], 1, 11, soft(11, 2.2)))
    o.part(f'leg_{q}', 'body', (2 * k, 4.4, -.4), (-1.3, -1, -1.3, 2.6, 5, 2.6, fur(FACE, base=1.6, shag=1)))
    # Her feet are hands: long, pale, patient ones.
    o.part(f'claw_{q}', f'leg_{q}', (0, 4, 0), (-1.5, 0, -1.6, 3, 1.2, 2.8, skin(HANDS, base=1.6)))
    for n, (x, yaw, reach) in enumerate(((-1.1, 16, 2.6), (0, 0, 3), (1.1, -16, 2.6))):
        o.part(f'toe{n}_{q}', f'claw_{q}', (x, .3, -1.3), (-.5, -.2, -reach, 1, 1, reach + .4, skin(HANDS, base=2)), rot=(0, yaw, 0))
        o.part(f'nail{n}_{q}', f'toe{n}_{q}', (0, 0, -reach + .1), (-.4, -.1, -2, .8, .9, 2.2, lambda p: (28, 22, 28) if p.Z < p.box['at'][2] + 1 else pick(HANDS, 1.4)))
    o.part(f'thumb_{q}', f'claw_{q}', (0, .3, .9), (-.5, -.2, -.2, 1, 1, 2.6, skin(HANDS, base=1.6)))


def OP(body=(0, 0, 0), by=(0, 0, 0), head=(0, 0, 0), wing=(0, 0, 86), tip=(-14, -90, 0), hunch=0, tail=(0, 0, 0), legs=0, claw=0, grip=0, spread=0, uneven=0):
    """grip: how far the fingers are shut. spread: how far apart they are."""
    p = {'body': {'r': body, 'p': by}, 'head': head, 'tail': tail}
    for q, k in SIDES:
        p[f'wing_{q}'] = {'r': (wing[0], wing[1] * k, (wing[2] + uneven * k) * k), 'p': (0, hunch, 0)}
        # Folded, its feathers lie over one another and over its back.
        shut = max(0, -tip[1] / 90)
        p[f'wing_{q}']['s'] = (1, 1, 1 - .42 * shut)
        p[f'tip_{q}'] = {'r': (tip[0] * shut, tip[1] * (1 - .5 * shut) * k, tip[2] * k), 'p': (-5.4 * k * shut, .4 * shut, 0)}
        p[f'leg_{q}'] = (legs - 10 - body[0], 0, 0)
        p[f'claw_{q}'] = (claw, 0, 0)
        for n in range(3):
            p[f'toe{n}_{q}'] = (grip * .8, (1 - n) * spread, 0)
            p[f'nail{n}_{q}'] = (grip * 1.1, 0, 0)
        p[f'thumb_{q}'] = (-grip, 0, 0)
    return p


go = mover(o, OP)
turn_ = lambda y, z=0: dict(head=(0, y, z))
go('PERCH', 6.4, [(0, {}), (.9, turn_(0)), (1.3, turn_(86)), (2.2, turn_(88)), (2.45, turn_(88, 24)), (3.0, turn_(88, 24)), (3.5, turn_(-60, 0)), (4.0, turn_(-150)), (4.9, turn_(-152)), (5.6, turn_(0)), (6.4, {})], loop=True)
GLIDE = dict(body=(64, 0, 0), by=(0, 6, 0), head=(-52, 0, 0), tail=(-20, 0, 0), legs=84, claw=30, grip=40)
go('FLY', 1.1, [(1.1 * i / 12, dict(GLIDE, by=(0, 6 - 1.6 * sin(tau * i / 12), 0), wing=(-74, 0, -6 - 34 * sin(tau * i / 12 + pi / 2)), tip=(0, 6, 26 * sin(tau * i / 12)))) for i in range(13)], loop=True)
FEET = dict(body=(-34, 0, 0), by=(0, 4, 0), grip=-16, spread=22, head=(26, 0, 0), wing=(-10, 26, -40), tip=(0, 4, -16), tail=(44, 0, 0), legs=-68, claw=-20)
go('SNATCH', 1.1, [(0, GLIDE), (.22, dict(FEET, body=(-10, 0, 0), legs=-20, wing=(-34, 20, -52))), (.31, FEET), (.41, dict(FEET, by=(0, 3.6, -2), legs=-72)), (.48, dict(FEET, claw=30, legs=-76, by=(0, 3, -3), grip=70, spread=0)), (.62, dict(FEET, body=(10, 0, 0), claw=50, legs=6, head=(4, 0, 0), wing=(-30, 10, 30), tip=(0, 0, 24), by=(0, 5, -2), grip=70, spread=0)), (.84, dict(GLIDE, wing=(-74, 0, -44), tip=(0, 6, 0), legs=70, claw=50, grip=70)), (1.1, dict(GLIDE, claw=50, grip=70))], ends=True)
OPENS = dict(body=(20, 0, 0), head=(-16, 0, 0), wing=(-16, 12, 26), tip=(0, -30, 0), hunch=1)
go('SCREECH', 1.6, [(0, {}), (.35, dict(body=(-6, 0, 0), head=(14, 0, 0), hunch=-.6)), (.5, OPENS), *[(.5 + .1 * i, dict(OPENS, head=(-17 + 2 * (i % 2), 0, 2 * (-1) ** i), wing=(-16, 12, 26 + 4 * (-1) ** i))) for i in range(1, 7)], (1.3, dict(wing=(0, 0, 80), hunch=.4)), (1.6, {})])
o.settle(stick=('PERCH', 'SCREECH'))
MADE.append(o)

# ==== The arrow snake ====
JET = hexes('060508 0e0c12 1a1720 2a2632 423d4c')
a_ = Sculpt('ArrowSnake', 'malkuth/arrow_snake', seed=442, note='It threw itself from trees, they said, like a javelin.')
scale = scales(JET, 2, 2, base=1.8, gloss=1.3, along=True)
N, LONG = 14, 3.6
# Its mouth runs a third of the way down it. Shut, that's only a line.
SPLIT = 4
GUM = hexes('4a0e10 7c1a18 b03026 d8553c')
gum = lambda p: pick(GUM, 1.6 + 1.2 * p.noise(p.X, p.Y, p.Z, 1.4))
BELLY = hexes('3a342e 5c5246 7e705e a09078')


def side(inside=None, tail=0):
    """Black, with a dull pale belly. inside: the face that's the inside of its mouth. tail: pale scales, set as an arrow's feathers are."""
    def at(p):
        if p.face == inside: return gum(p), True
        if p.face == 'bottom': return pick(BELLY, 1.7 + .8 * (int(p.Z) % 2) + .4 * p.noise(p.X, 0, p.Z, 1.5))
        if tail and p.face in ('left', 'right', 'top') and int(p.Z + p.y) % 3 == 0: return pick(BELLY, 3)
        return scale(p)
    return at


a_.part('body', None, (0, 22.6, -24))
a_.part('head', 'body', (0, 0, 0), (-1.3, -1.1, -3.6, 2.6, 1.3, 4, side('bottom')), (-.9, -.8, -5.6, 1.8, 1, 2.4, side('bottom')), (-1.5, -1.3, -2, 3, 1, 2, scale))
# Eyes that can be seen from in front, because that's where it's coming.
for x in (-1.6, .8): a_.part('eye_' + ('right' if x < 0 else 'left'), 'head', (x, -1, -3.9), (0, 0, 0, .8, .7, 1.1, lambda p: ((255, 122, 52), True)))
a_.part('jaw', 'head', (0, .2, 0), (-1.1, 0, -5.2, 2.2, .8, 5.5, side('top')))
a_.part('tongue', 'head', (0, .2, -5), (-.4, 0, -2.6, .8, .4, 3, flat((150, 40, 38))))
for i in range(N):
    w = 2 if i < 2 else 2.4 if i < 8 else 2.4 - .24 * (i - 7)
    a_.part(f's{i}', 'body' if i == 0 else f's{i - 1}', (0, 0, 0 if i == 0 else LONG), (-w / 2, -w / 2, -.3, w, w / 2 + .1 if i < SPLIT else w, LONG + .6, side('bottom' if i < SPLIT else None, tail=N - 5 <= i < N - 1)))
    if i < SPLIT: a_.part(f'low{i}', f's{i}', (0, .1, LONG), (-w / 2 + .05, 0, -LONG - .3, w - .1, w / 2 - .1, LONG + .5, side('top')))


def AP(by=(0, 0, 0), body=(0, 0, 0), head=(0, 0, 0), jaw=0, tongue=0, bends=None, gape=0):
    p = {'body': {'r': body, 'p': by}, 'head': head, 'jaw': (jaw, 0, 0), 'tongue': {'s': (1, 1, max(.02, tongue))}}
    for i in range(N): p[f's{i}'] = {'r': bends[i] if bends else (0, 0, 0)}
    # The whole lower side of it swings down in one piece, from the last of the split.
    a, shut = math.radians(gape), max(0, .3 - gape * .05)
    for i in range(SPLIT): p[f'low{i}'] = {'r': (gape, 0, 0), 'p': (0, shut - (SPLIT - 1 - i) * LONG * sin(a), (SPLIT - 1 - i) * LONG * (1 - cos(a)))}
    p['jaw'] = {'r': (jaw + gape - head[0], 0, 0), 'p': (0, -SPLIT * LONG * sin(a), SPLIT * LONG * (1 - cos(a)))} if gape else (jaw, 0, 0)
    return p


go = mover(a_, AP, .06)
# Down in the hole it's wound round and round, and only the first of it is above the ground.
WOUND = [(-56, 0, 0), (-26, 0, 0), (42, 0, 0), (38, 30, 0)] + [(0, 50, 0)] * (N - 4)
IN = dict(by=(0, 5.4, 15), body=(0, 0, 0), bends=WOUND)
sway = lambda t: dict(IN, by=(.4 * sin(t), 5.4 + .4 * sin(2 * t), 15 + .3 * cos(t)), head=(3 * sin(2 * t), 8 * sin(t), 0))
go('WAIT', 4.6, [(0, sway(0)), (1, sway(1.3)), (1.4, dict(sway(1.5), tongue=1)), (1.6, dict(sway(1.7), tongue=.6)), (1.8, dict(sway(2), tongue=1)), (2, sway(2.3)), (3.2, sway(4)), (4.6, sway(tau))], loop=True)
# The head goes right back over the coil and stays there: that stillness is the warning.
BACK_ = dict(by=(0, 6.2, 19), head=(4, 0, 0), bends=[(-74, 0, 0), (-46, 0, 0), (64, 0, 0), (54, 30, 0)] + [(0, 57, 0)] * (N - 4))
go('LOOSE', .7, [(0, IN), (.15, BACK_), (.3, dict(BACK_, by=(0, 6, 19.6), head=(6, 0, 0))), (.36, dict(by=(0, 8, 8), body=(-6, 0, 0), bends=[(-3, 0, 0)] * 6 + [(-8, 14, 0)] * (N - 6))), (.42, dict(by=(0, 8, 0))), (.58, dict(by=(0, 8, 0))), (.7, dict(by=(0, 8, 0), jaw=26, head=(-10, 0, 0)))], ends=True)
wave = lambda t, much, k=.62: [(0, much * cos(t - k * i) * (1 if i else .4), 0) for i in range(N)]
lies = lambda n: [(0, (18, 14, 2, -14, -22, -18, -4, 10, 18, 20, 12, 0, -10, -16)[i] + n, 0) for i in range(N)]
# It missed, and it lies there and pants, and now you see how far down the mouth goes.
def PANT(n, g, y=0):
    """The lower side stays on the ground and the upper is lifted off it."""
    along = [(g if i == SPLIT else 0, v * (.35 if i < SPLIT else 1), 0) for i, (_, v, _) in enumerate(lies(n))]
    return dict(bends=along, by=(0, SPLIT * LONG * sin(math.radians(g)), 0), body=(-g, 0, 0), head=(0, y, 0), gape=g)


go('SPENT', 2.6, [(0, PANT(0, 3)), (.4, PANT(1, 30)), (.62, PANT(1, 27)), (1.0, PANT(0, 4)), (1.3, PANT(-.6, 6, 12)), (1.7, PANT(-1, 32, 6)), (1.95, PANT(-.6, 28)), (2.6, PANT(0, 3))], loop=True)
go('CRAWL', 1.1, [(1.1 * i / 12, dict(bends=wave(tau * i / 12, 27), body=(0, -16 * sin(tau * i / 12 + .3), 0), by=(3.2 * sin(tau * i / 12), 0, 0), head=(-4, 14 * sin(tau * i / 12 + .3), 0), tongue=1 if i in (4, 6) else 0)) for i in range(13)], loop=True)
go('DIE', 1.3, [(0, dict(bends=lies(0))), (.18, dict(bends=wave(0, 60, .9), by=(0, .6, 0), jaw=40, head=(-30, 0, 0))), (.34, dict(bends=wave(2.6, 60, .9), by=(0, .6, 1), jaw=30, head=(-10, 20, 0))), (.5, dict(bends=[(0, 8, 0), (0, -8, 0)] * (N // 2), by=(0, .6, 2), jaw=30, head=(0, 0, 0), body=(0, 0, 90))), (.64, dict(bends=wave(4.8, 34, .8), by=(0, 0, 3), jaw=30, head=(-10, -20, 0), body=(0, 0, 180))), (.85, dict(bends=wave(5.4, 34, .7), body=(0, 0, 180), by=(0, 0, 3), jaw=18, head=(8, 0, 0))), (1.05, dict(bends=wave(5.6, 30, .7), body=(0, 0, 180), by=(0, 0, 3), jaw=22, head=(6, 0, 0))), (1.3, dict(bends=wave(5.6, 30, .7), body=(0, 0, 180), by=(0, 0, 3), jaw=22, head=(6, 0, 0)))], ends=True)
a_.settle(but=('WAIT', 'LOOSE'))
MADE.append(a_)

# ==== The hairy one ====
SHAG = hexes('1c1210 34221a 543626 7a5236 a0744c c49a6a')
HORN = hexes('2a2826 57534c 8e8878 c4bca4')
h = Sculpt('HairyOne', 'malkuth/hairy_one', seed=451, note='The satyr shall cry to his fellow.')
ASH = hexes('7a6248 a48a66 c8b088')


def streaked(coat):
    """Long pale locks in the brown, running down it."""
    def at(p):
        c = coat(p)
        if c is not None and p.face not in ('top', 'bottom') and p.noise(p.X * 1.6, p.Y * .22, p.Z * 1.6, 1.7) > .34: return pick(ASH, 1 + p.noise(p.X, p.Y, p.Z, 1.2) + .3 * p.light)
        return c
    return at


wool, locks = streaked(fur(SHAG, base=2.6, shag=1.4)), streaked(fur(SHAG, base=2.1, shag=1.5, ragged=5))
CRUOR = hexes('3a0a0c 701614 a82a20 d8543a')
red = lambda p: (pick(CRUOR, 1.8 + p.noise(p.X, p.Y, p.Z, 1.4)), True)


def throat(p):
    """The other mouth, which is the one that calls."""
    if p.face != 'front': return None
    x = abs(p.x - (p.w - 1) / 2) / (p.w / 2); y = abs(p.y - (p.h - 1) / 2) / (p.h / 2)
    if x > 1 - .5 * y * y: return None
    if x > .45 - .3 * y: return (214, 200, 168) if p.y % 2 == 0 else pick(CRUOR, .6)
    return red(p)


long_ = lambda p: None if p.face == 'bottom' else locks(p)
MASK = hexes('6a5040 94765a bca07c d8c4a0')
h.part('body', None, (0, 4, 1), (-4, -4, -3, 8, 7, 6.4, wool), (-4.6, 0, -3.6, 9.2, 8, 7.6, long_))
h.part('chest', 'body', (0, -3, 0), (-4.6, -11, -3.6, 9.2, 12, 7.6, wool), (-5.2, -13, -3, 10.4, 6, 8, fur(SHAG, base=2, shag=1.5)), (-5.4, -9, -4, 10.8, 9, 8.6, long_), rot=(46, 0, 0))
h.part('neck', 'chest', (0, -11.4, -1), (-2.6, -5, -2.6, 5.2, 7, 5.4, wool), (-3.2, -4, -1, 6.4, 9, 5, long_), rot=(4, 0, 0))
snout = fur(MASK, base=1.8, shag=.6)
h.part('head', 'neck', (0, -4.4, -.6), (-2.8, -4.4, -3.6, 5.6, 5.4, 6, wool), (-2, -3, -8, 4, 4, 5, lambda p: red(p) if p.face == 'bottom' else snout(p)), (-1.6, -2.6, -9.4, 3.2, 3.2, 2, fur(SHAG, base=1.2, shag=.5)), rot=(-34, 0, 0))
# A goat's eyes, set wide, with the slit lying down. They can be seen from in front.
for q, k in SIDES: h.part(f'eye_{q}', 'head', (2.5 * k, -2.8, -3), (-.6, -.7, -1, 1.2, 1.4, 2, lambda p: (14, 10, 8) if p.face in ('front', 'left', 'right') and p.h > 1 and p.y == p.h - 1 and p.x == p.w // 2 else ((246, 206, 104), True)))
h.part('maw', 'neck', (0, -.6, -2.9), (-2.3, -3.6, -.4, 4.6, 7, .6, throat))
down = fur(SHAG, base=2, shag=.6)
h.part('jaw', 'head', (0, 1, -2.4), (-1.6, 0, -6, 3.2, 1.6, 6.4, lambda p: red(p) if p.face == 'top' else down(p)), (-1.2, 1.4, -5.6, 2.4, 5, 2, long_))
for q, k in SIDES:
    h.part(f'horn_{q}', 'head', (1.6 * k, -4, -1), (-.9, -3.4, -1, 1.8, 4, 2.2, horn(HORN, ring=2)), rot=(-26, 0, 22 * k))
    h.part(f'horn_b_{q}', f'horn_{q}', (0, -3, .4), (-.8, -4, -.9, 1.6, 4.4, 1.8, horn(HORN, ring=2)), rot=(-40, 0, 12 * k))
    h.part(f'horn_c_{q}', f'horn_b_{q}', (0, -3.6, 0), (-.5, -4, -.6, 1, 4.2, 1.2, horn(HORN, ring=2, base=2.4)), rot=(-36, 0, 20 * k))
    h.part(f'ear_{q}', 'head', (2.6 * k, -2.6, 1), (-.4 if k > 0 else -4, -.8, -.8, 4.4, 2.2, 1.4, wool), rot=(0, -16 * k, 22 * k))
    # Its forelimbs end in something between.
    h.part(f'arm_{q}', 'chest', (5 * k, -9.4, 0), (-1.8, -1.6, -2, 3.6, 11.6, 4, wool), (-2.2, 1, -2.4, 4.4, 9, 4.8, long_))
    h.part(f'fore_{q}', f'arm_{q}', (0, 9.6, 0), (-1.4, -1, -1.5, 2.8, 11, 3, wool), (-1.8, 0, -1.9, 3.6, 8, 3.8, long_))
    h.part(f'hand_{q}', f'fore_{q}', (0, 9.8, 0), (-1.4, -.4, -1.8, 2.8, 2.6, 3.4, skin(SHAG, base=1)), (-1.5, 1.4, -4, 1.2, 1.6, 3.4, horn(HORN, along='z', base=.8)), (.3, 1.4, -4, 1.2, 1.6, 3.4, horn(HORN, along='z', base=.8)))
    h.part(f'thigh_{q}', 'body', (2.6 * k, 2, 0), (-2.4, -1.4, -2.8, 4.8, 9.6, 5.8, wool), (-2.7, 1, -3.1, 5.4, 8, 6.4, long_))
    h.part(f'shin_{q}', f'thigh_{q}', (0, 7.6, 0), (-1.6, -1, -1.8, 3.2, 8.4, 3.6, wool))
    h.part(f'cannon_{q}', f'shin_{q}', (0, 7, 0), (-1.1, -.8, -1.1, 2.2, 6, 2.4, wool), (-1.4, 4.8, -2, 2.8, 2.2, 3.6, horn(HORN, base=.6)))
h.part('tail', 'body', (0, -2, 3), (-1, 0, -.4, 2, 6, 1.6, long_), rot=(36, 0, 0))
HL = {}
for q, k in SIDES:
    HL[f'h{q[0]}'] = (f'arm_{q}', f'fore_{q}', f'hand_{q}', 9.6, 9.8, (.7 * k, .2, -1), True)
    HL[f'l{q[0]}'] = (f'thigh_{q}', f'shin_{q}', f'cannon_{q}', 7.6, 7, (.25 * k, 0, 1), True)
HR = Limbs(h, HL, dict(hl=(0, 0, 0), hr=(0, 0, 0), ll=(3.4, 7, -2.5), lr=(-3.4, 7, -3.5)))
hoof = lambda x, z, y=7, tip=0: {'to': (x, y, z), 'turn': (tip, 0, 0)}


def HP(body=(0, 0, 0), by=(0, -1.6, 0), chest=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), jaw=2, ears=0, hl=(6, 3, 10), hr=(-6, 12, 10), ll=(3.4, 7, -2.5), lr=(-3.4, 7, -3.5), tail=(0, 0, 0), lean=1, maw=0):
    """lean: how nearly it's down on four. maw: the mouth in its throat, open."""
    by, chest, neck = (by[0], by[1] - 2.8 * lean, by[2]), (chest[0] + 20 * lean, chest[1], chest[2] + 6 * lean), (neck[0] - 20 * lean, neck[1], neck[2] - 5 * lean)
    p = HR.pose(body={'r': body, 'p': by}, chest=chest, neck=neck, hl=hl if isinstance(hl, dict) else {'to': hl}, hr=hr if isinstance(hr, dict) else {'to': hr}, ll=ll, lr=lr)
    return p | {'head': head, 'jaw': (jaw, 0, 0), 'ear_left': (0, 0, ears), 'ear_right': (0, 0, -ears), 'tail': tail, 'maw': {'s': (max(.02, maw), .7 + .3 * maw, 1), 'p': (0, 0, 1.2 * (1 - min(1, maw * 3)))}}


go = mover(h, HP)
# One hand on the ground and one that has forgotten it was going there.
go('IDLE', 4.8, [(0, {}), (.8, dict(chest=(-3, 0, 2), head=(0, 0, 10), hr=(-6, 13, 10.4))), (1.0, dict(chest=(-3, 0, 2), head=(4, 20, 12), hr=(-6, 13, 10.4), ears=-20)), (1.9, dict(chest=(-5, 4, 2), head=(4, 22, 12), hr=(-5, 15, 11))), (2.2, dict(chest=(-1, 0, 0), head=(-6, -18, -8), hr=(-6, 11, 10), ears=16)), (2.8, dict(chest=(-1, -2, 0), head=(-6, -18, -8), hr=(-6, 8, 11), jaw=8)), (3.1, dict(chest=(0, -2, 0), head=(-6, -18, -8), hr=(-6, 5, 11), jaw=2)), (3.3, dict(chest=(0, -2, 0), head=(0, -10, 0), hr=(-6, 12, 10), tail=(20, 0, 0))), (4.8, {})], loop=True)


def lope(t):
    a = tau * t
    def f(u, x, z, reach, up, y):
        q = paw((x, y, z), u, reach, up, .5, 40)
        return q if y == 7 else {'to': q['to']}
    return dict(ll=f(t, 3.2, -3, 17, 4, 7), lr=f(t + .42, -3.2, -3, 17, 4, 7), hl=f(t + .6, 6, 11, 15, 8, 2.9), lean=.95 + .5 * cos(tau * (t + .6 - .25)), hr=(-6 + sin(a), 14 + 3 * sin(a + 2), 9 + 5 * sin(a + 1)), by=(.8 * sin(a), -2 + 1.4 * cos(a * 2 + .6), 0), body=(6 * sin(a + .4), 6 * sin(a), 5 * sin(a)), chest=(6 * sin(a + 2), -8 * sin(a), 0), neck=(-6 * sin(a + 1.6), 0, 0), head=(-6 * sin(a + 1.6), 6 * sin(a), 0), ears=10 * sin(a), tail=(20, 12 * sin(a), 0))


go('MOVE', 1.0, [(1.0 * i / 14, lope(i / 14)) for i in range(15)], loop=True)
CRY = dict(lean=0, maw=1, body=(-14, 0, 0), by=(0, -.8, 0), chest=(-30, 0, 0), neck=(-24, 0, 0), head=(-26, 0, 0), jaw=54, ears=30, hl=(8, 15, 3), hr=(-8, 16, 3))
go('CALL', 2.2, [(0, {}), (.32, dict(chest=(10, 0, 0), neck=(10, 0, 0), head=(14, 0, 0), by=(0, -3, 0))), (.52, CRY), *[(.52 + .1 * i, dict(CRY, jaw=40 + 14 * (i % 2), maw=.7 + .3 * ((i + 1) % 2), head=(-27 + 2 * (i % 2), 0, 1.5 * (-1) ** i))) for i in range(1, 10)], (1.65, dict(CRY, maw=0, jaw=4, neck=(-6, 0, 0), head=(0, 24, 14), ears=-24, chest=(-18, 0, 0))), (1.95, dict(CRY, maw=0, jaw=2, neck=(-4, 0, 0), head=(0, 24, 14), ears=-24, chest=(-14, 0, 0))), (2.2, {})])
go('BUTT', 1.2, [(0, {}), (.26, dict(lean=0, body=(-10, 0, 0), by=(0, -2, 3), chest=(-24, 0, 0), neck=(6, 0, 0), head=(34, 0, 0), hl=(7, 13, 6), hr=(-7, 14, 6))), (.38, dict(lean=0, body=(-12, 0, 0), by=(0, -2.4, 4), chest=(-28, 0, 0), neck=(8, 0, 0), head=(38, 0, 0), hl=(7, 14, 5), hr=(-7, 14, 5))), (.46, dict(lean=0, body=(14, 0, 0), by=(0, -2, -6), chest=(10, 0, 0), neck=(34, 0, 0), head=(44, 0, 0), ears=30, hl=(8, 9, -2), hr=(-8, 9, -2), ll=hoof(3.4, 3), lr=hoof(-3.4, -7, 7.6, 20))), (.54, dict(lean=0, body=(14, 0, 0), by=(0, -3, -6), chest=(12, 0, 0), neck=(30, 0, 0), head=(26, 0, 0), hl=(8, 6, 0), hr=(-8, 6, 0), ll=hoof(3.4, 3), lr=hoof(-3.4, -7, 7.6, 20))), (.8, dict(lean=0, body=(4, 0, 0), chest=(2, 0, 0), head=(-6, 0, 12), hl=(6, 4, 9), ll=hoof(3.4, 1))), (1.2, {})])


def dance(t):
    """Up on its hind legs, and down, and round, and not one of them in time with another."""
    a = tau * t
    up = .5 + .5 * sin(a)
    kick = max(0, sin(2 * a))
    other = max(0, -sin(2 * a))
    return dict(lean=0, body=(-12 * up, 14 * sin(a), 10 * cos(a)), by=(1.6 * cos(a), -2.4 + 2.6 * abs(sin(2 * a)), 0), chest=(-34 * up, -16 * sin(a), -8 * cos(a)), neck=(-10 * up, 0, 12 * cos(a)), head=(14 * sin(2 * a), 0, 16 * cos(a + .6)), jaw=8 + 14 * up, ears=24 * sin(2 * a), hl=(15 + 3 * up, 14 + 14 * up, 5 - 4 * up), hr=(-15 - 3 * up, 18 + 14 * (.5 + .5 * sin(a - 1.4)), 4), ll=hoof(3.6, -1 + 6 * kick, 7 + 5 * kick, -30 * kick), lr=hoof(-3.6, -2 + 6 * other, 7 + 5 * other, -30 * other), tail=(20, 24 * sin(2 * a), 0))


go('DANCE', 1.8, [(1.8 * i / 20, dance(i / 20)) for i in range(21)], loop=True)
h.settle(leave=('tail',))
MADE.append(h)

# ==== The ostrich ====
RUST = hexes('2a120c 4c2014 74331e 9c4c2c c07044 dc9a6c')
RAW = hexes('5c3a34 8a5c50 b48474 d2aa98')
t_ = Sculpt('RustOstrich', 'malkuth/rust_ostrich', seed=452, note='She scorneth the horse and his rider.')
plumes = fur(RUST, base=2.3, shag=1.5, ragged=2)
plume = lambda p: None if p.face == 'bottom' and p.box['size'][1] > 3 else plumes(p)


def patchy(p):
    """Feathers, where there are any left."""
    if p.noise(p.X, p.Y, p.Z + 5, 4.2) > .4: return pick(RAW, 1.4 + p.light + .8 * p.noise(p.X, p.Y, p.Z, 1.5))
    return fur(RUST, base=2.4, shag=1.4)(p)


BILL = hexes('5a3a28 8c6040 c08c50 e2b468')
t_.part('body', None, (0, -4, 0), (-5.6, -6.6, -8, 11.2, 10.4, 16, patchy), (-4.6, -8, -6, 9.2, 2.4, 13, plume), (-4.6, 3, -6, 9.2, 2.8, 12, plume), (-3.6, -5, -10, 7.2, 7, 3, patchy))
t_.part('rump', 'body', (0, -3.6, 7), (-3.4, -4, 0, 6.8, 7, 5, plume), (-2, -8, 2, 4, 9, 4, fur(RUST, base=4, shag=1.5, ragged=4)), (-4.4, -6, 1.4, 2.2, 9, 3, fur(RUST, base=3.2, shag=1.5, ragged=4)), (2.2, -5, 1.4, 2.2, 9, 3, fur(RUST, base=3.2, shag=1.5, ragged=4)), rot=(-34, 0, 0))
bare = skin(RAW, base=1.9, rough=.8)
moth_eaten = lambda p: fur(RUST, base=2, shag=1)(p) if p.noise(p.X * 2, p.Y, p.Z * 2, 1.6) > .42 else bare(p)
t_.part('neck', 'body', (0, -3, -8.4), (-1.4, -9.4, -1.4, 2.8, 11, 2.8, bare), (-2.8, -1.6, -2.6, 5.6, 4.4, 5.6, plume), rot=(24, 0, 0))
t_.part('neck_b', 'neck', (0, -9, 0), (-1.2, -9.4, -1.2, 2.4, 10, 2.4, moth_eaten), rot=(-32, 0, 0))
# Something it swallowed, and it's the shape of a lantern. There's a light in it for a moment, when it has just gone down.
for n, e, coat in (('lump', 0, lambda p: pick(RAW, 1.2 + p.light + .6 * p.noise(p.X, p.Y, p.Z, 1.3)) if 0 < p.y < p.h - 1 else pick(RAW, .5)), ('lit', .12, lambda p: None if p.face in ('top', 'bottom') or not 0 < p.y < p.h - 1 or not 0 < p.x < p.w - 1 else ((255, 158, 62), True))):
    t_.part(n, 'neck', (0, -8, 0), (-2.2 - e, -2.4 - e, -2.4 - e, 4.4 + 2 * e, 4.8 + 2 * e, 4.6 + 2 * e, coat), *([] if e else [(-1.4, -3.4, -1.7, 2.8, 1.2, 3.2, bare), (-1.7, 2.2, -1.9, 3.4, 1, 3.6, bare)]))
t_.part('head', 'neck_b', (0, -8.8, 0), (-2.4, -3.4, -3, 4.8, 4, 5.6, bare), (-2, -4.2, -1.6, 4, 1.6, 4.4, fur(RUST, base=1.6, shag=1.2, ragged=2)), (-1.7, -1.3, -7, 3.4, 1.5, 4.4, horn(BILL, along='z', base=2.2)), rot=(8, 0, 0))
t_.part('crest', 'head', (0, -3.6, .6), (-.5, -4.4, -.5, 1, 5, 1, fur(RUST, base=4.4, shag=.8)), rot=(-44, 0, 20))
# Two round eyes, and nothing behind them. In the dark they're all there is of it.
for q, k in SIDES: t_.part(f'eye_{q}', 'head', (2.3 * k, -2.5, -2.2), (-1.2, -1.2, -1.2, 2.4, 2.4, 2.4, lambda p: ((26, 16, 14), False) if p.face in ('front', 'left', 'right') and p.y == p.h // 2 and p.x == p.w // 2 else ((255, 232, 170), True)), rot=(0, -20 * k, 0))
t_.part('beak', 'head', (0, .1, -2.6), (-1.5, 0, -4, 3, 1, 4.2, horn(BILL, along='z', base=.8)))
shank = lambda p: pick(RAW, 1.7 + p.light - (.7 if p.y % 3 == 1 else 0) + p.r.uniform(-.2, .2))
TL = {}
for q, k in SIDES:
    t_.part(f'wing_{q}', 'body', (5.8 * k, -4.6, -4.4), (-1, -1, -1, 2, 8, 11, plume), (-1.3 if k < 0 else .3, 1, 6, 1, 7, 7, fur(RUST, base=3.8, shag=1.5, ragged=4)), rot=(6, 0, -9 * k))
    t_.part(f'thigh_{q}', 'body', (3.2 * k, 3, .6), (-1.9, -1, -2.4, 3.8, 9, 4.8, skin(RAW, base=1.6)))
    t_.part(f'shin_{q}', f'thigh_{q}', (0, 8.4, 0), (-1, -1, -1.1, 2, 12.6, 2.2, shank), (-1.4, -1.4, -1.5, 2.8, 2.8, 3, shank))
    t_.part(f'foot_{q}', f'shin_{q}', (0, 11.6, 0), (-1.2, 0, -4.6, 2.2, 1.6, 5.6, scales(RAW, 2, 2, base=1.2)), (.8 if k > 0 else -2, .2, -2.6, 1.2, 1.3, 3, scales(RAW, 2, 2, base=1.2)), (-.7, .3, -5.8, 1.2, 1.2, 1.6, horn(hexes('1a1210 3a2a22 5c463a'), along='z')))
    TL[q] = (f'thigh_{q}', f'shin_{q}', f'foot_{q}', 8.4, 11.6, (0, 0, -1), True)
TR = Limbs(t_, TL, dict(left=(2.6, 1.6, 0), right=(-2.6, 1.6, 0)))


def TP(body=(0, 0, 0), by=(0, -1.4, 0), neck=(0, 0, 0), bend=(0, 0, 0), head=(0, 0, 0), beak=0, wings=0, rump=0, lump=0, lit=0, left=(2.6, 1.6, 0), right=(-2.6, 1.6, 0)):
    p = TR.pose(body={'r': body, 'p': by}, left=left, right=right)
    return p | {'neck': neck, 'neck_b': bend, 'head': head, 'beak': (beak, 0, 0), 'rump': (rump, 0, 0), 'lump': (P_ := {'p': (0, -lump, 0), 's': (1, 1, 1)}), 'lit': {'p': P_['p'], 's': (max(.02, lit),) * 3}, 'crest': (neck[0] * .8, 0, 0), 'wing_left': (wings * .3, 0, -wings), 'wing_right': (wings * .3, 0, wings)}


go = mover(t_, TP)
go('IDLE', 5.4, [(0, {}), (.7, dict(neck=(2, 0, 0), head=(0, 0, 6))), (.82, dict(neck=(-6, 0, 0), bend=(4, 0, 0), head=(0, 50, 0))), (1.6, dict(neck=(-6, 0, 0), bend=(4, 0, 0), head=(0, 50, 8), beak=0)), (1.75, dict(neck=(-6, 4, 0), bend=(4, 0, 0), head=(4, -40, 0))), (2.1, dict(neck=(-6, 4, 0), bend=(4, 0, 0), head=(4, -40, 0), beak=14)), (2.25, dict(neck=(-4, 4, 0), bend=(4, 0, 0), head=(4, -36, 0), beak=0)), (2.5, dict(neck=(-8, 0, 0), bend=(-6, 0, 0), head=(-10, 0, 0), lump=-3)), (2.9, dict(neck=(-2, 0, 0), head=(6, 0, 24), lump=3)), (3.6, dict(neck=(-2, 0, 0), head=(6, 0, 24), by=(0, -1.8, 0))), (3.8, dict(wings=26, rump=14, by=(0, -1, 0), neck=(6, 0, 0), bend=(-10, 0, 0))), (3.95, dict(wings=8, rump=-8, body=(0, 0, 3))), (4.1, dict(wings=24, rump=12, body=(0, 0, -3))), (4.3, dict(wings=4)), (5.4, {})], loop=True)


def pelt_(t):
    a = tau * t
    def f(u, x):
        q = paw((x, 1.6, 0), u, 21, 13, .34, 74)
        return q
    return dict(left=f(t, 1.8), right=f(t + .5, -1.8), by=(0, -2 + 1.5 * cos(2 * a + .8), 0), body=(6 + 2 * sin(2 * a), 0, 5 * sin(a)), neck=(26 + 7 * sin(2 * a), 0, -4 * sin(a)), bend=(-16 - 8 * sin(2 * a - .5), 0, 0), head=(-10, 0, 6 * sin(a)), beak=10, wings=26 + 12 * sin(2 * a + 1), rump=10 * sin(2 * a))


go('RUN', .52, [(.52 * i / 16, pelt_(i / 16)) for i in range(17)], loop=True)
go('KICK', .95, [(0, {}), (.2, dict(body=(-12, 0, 0), by=(0, -2.4, 2), right=(-1.6, 1.6, 1), left={'to': (2.6, 13, 6), 'turn': (-20, 0, 0)}, wings=40, neck=(-20, 0, 0), bend=(20, 0, 0))), (.3, dict(body=(-14, 0, 0), by=(0, -2.4, 3), right=(-1.6, 1.6, 1), left={'to': (2.6, 15, 6), 'turn': (-30, 0, 0)}, wings=50, neck=(-24, 0, 0), bend=(24, 0, 0))), (.38, dict(body=(-26, 0, 0), by=(0, -1.6, 2), right=(-1.6, 1.6, 0), left={'to': (1.8, 17, 20), 'turn': (-80, 0, 0)}, wings=60, neck=(8, 0, 0), beak=20)), (.46, dict(body=(-20, 0, 0), by=(0, -2, 1), right=(-1.6, 1.6, 0), left={'to': (1.8, 10, 18), 'turn': (-30, 0, 0)}, wings=40, neck=(10, 0, 0))), (.62, dict(body=(4, 0, 0), by=(0, -2.4, -1), left=(2.6, 1.6, 6), wings=14, head=(0, 40, 0))), (.95, {})])
DIPS = dict(body=(24, 0, 0), by=(0, -4, 2), neck=(86, 0, 0), bend=(26, 0, 0), rump=10)
go('PECK', 1.2, [(0, {}), (.16, dict(neck=(-10, 0, 0), bend=(10, 0, 0), head=(4, 24, 20))), (.32, dict(neck=(-10, 0, 0), bend=(10, 0, 0), head=(4, 24, 20))), (.42, dict(DIPS, head=(-20, 0, 0), beak=20)), (.48, dict(DIPS, head=(-26, 0, 0), beak=2)), (.56, dict(DIPS, neck=(74, 0, 0), head=(-20, 0, 0))), (.64, dict(DIPS, neck=(88, 0, 0), head=(-26, 0, 0), beak=14)), (.8, dict(neck=(-12, 0, 0), bend=(-8, 0, 0), head=(-14, 0, 0), lump=-4, lit=1)), (.98, dict(neck=(-4, 0, 0), lump=2.4, lit=1)), (1.08, dict(lump=3, lit=0)), (1.2, {})])
t_.settle(stick=('IDLE', 'PECK'))
MADE.append(t_)
