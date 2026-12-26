"""The Man in the Moon, with his lantern, his bush and his dog. He's there only where he's lit, so he is made in quarters, and each ends in a clean
pale edge: lantern_arm, skull (and dog), fork_arm, and back, which is his trunk, his legs and his bundle. The frame and the chest that carry them are
nothing themselves."""
import math

from limbs import Limbs, angles, back, flip, less, mul, on, plus, smooth, turn, between
from sculpt import *

MOON = hexes('4a4f60 6d7386 959caa bcc2c8 dadedd f2f3ec')
SEAS = hexes('3a3f50 505668 687082')
SMOCK = hexes('232632 353a4a 4a5063 636a7e 7f8698')
ROPE = hexes('4a463e 6e685a 948d78')
THORN = hexes('17151b 2a262e 423c42 5f5759 807775')
HAIR = hexes('7f8594 a8aeb8 cdd1d4 e9ebe8')
IRON = hexes('1c1e26 30333e 4a4f5c 6d7380 9aa0aa')
LAMP = hexes('8fa6cc bcd0ea e4f0fb ffffff')
sin, cos, tau = math.sin, math.cos, 2 * math.pi
dim = lambda c, k=.62: tuple(round(v * k) for v in c)


def moon(p):
    """The Moon's own skin: pale, with its grey seas and a few small round holes, and a little light of its own."""
    n = p.noise(p.X, p.Y, p.Z, 8) + .35 * p.noise(p.X, p.Y + 30, p.Z, 3)
    if n > .24: c = pick(SEAS, 1.4 + p.light + p.noise(p.X, p.Y, p.Z, 3))
    else:
        c = pick(MOON, 3.4 + .7 * p.light + .8 * p.noise(p.X, p.Y, p.Z, 4) - (1 if n > .16 else 0))
        if p.noise(p.X * 1.5, p.Y * 1.5, p.Z * 1.5 + 60, 2) > .62: c = pick(MOON, 1.8)
    return c, dim(c, .82)


def edge(p):
    """Where the light stops."""
    c = pick(MOON, 4.6 + .7 * p.noise(p.X, p.Y, p.Z, 3))
    return c, dim(c, .95)


smock, low = cloth(SMOCK, base=2.7, folds=1.1, down=.6), cloth(SMOCK, base=2.3, folds=1.2, torn=4)
s = Sculpt('MoonMan', 'yesod/moon_man', seed=91, note='He gathered sticks upon the sabbath day.')
s.part('frame', None, (0, -20, 0))
s.part('chest', 'frame', (0, -4, 0))
s.part('back', 'frame', (0, 0, 0), (-9, -5, -6, 18, 9, 12, smock), (-9.6, -4, -6.6, 19.2, 2.4, 13.2, cloth(ROPE, folds=.4)), (4, -3, -7.4, 3, 8, 1, cloth(ROPE, folds=.6, torn=2)))
s.part('trunk', 'back', (0, -4, 0), (-8.6, -14, -6, 17.2, 14, 12, smock), (-10.4, -30, -7, 20.8, 17, 14, smock), (10.2, -29, -5.6, 1, 11, 11.2, edge), (-11.2, -29, -5.6, 1, 11, 11.2, edge), (-4.6, -31, -4.6, 9.2, 1.4, 9.2, edge), (-7.4, -29, -7.8, 2.4, 25, 1, cloth(ROPE, folds=.4)), (5, -29, -7.8, 2.4, 25, 1, cloth(ROPE, folds=.4)))
s.part('skirt', 'back', (0, 3, 0), (-9.8, 0, -7, 19.6, 13, 14, low))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'thigh_{q}', 'back', (5 * k, 2, 0), (-4, 0, -4, 8, 22, 8, cloth(SMOCK, base=1.6, folds=.8)))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 20, 0), (-3.4, -1, -3.4, 6.8, 9, 6.8, cloth(SMOCK, base=1.6, folds=.8, torn=2)), (-2.8, 3, -2.8, 5.6, 16, 5.6, moon), (-3.2, 9, -3.2, 6.4, 7, 6.4, cloth(ROPE, folds=.6)))
    s.part(f'foot_{q}', f'shin_{q}', (0, 18, 0), (-3.6, -2, -7, 7.2, 6, 11, cloth(ROPE, base=.9, folds=.6)), (-3, 0, -9, 6, 4, 3, cloth(ROPE, base=.9, folds=.6)))


def stick(i):
    """A blackthorn: a stem down the middle of it, and thorns off it on either side."""
    def at(p):
        a, b, n = (p.x, p.y, p.h) if p.w >= p.h else (p.y, p.x, p.w)
        if n < 3: return pick(THORN, 2 + p.light + .8 * p.noise(a * .5, i, 0, 2))
        if b == n // 2: return pick(THORN, 2.4 + .8 * p.light + 1.2 * p.noise(a * .6, i, 0, 2))
        if (a + i * 3 + 2 * b) % 5 == 0: return pick(THORN, 3.6)
        if n > 3 and (a + i) % 7 in (1, 2) and b < n // 2: return pick(THORN, 1.2)
        return None
    return at


BUNCH = (((-23, -13, 2, 46), (-20, -4, 8, 41), (-22, 4, 3, 44), (-18, 9, 9, 38)), ((-24, -9, 10, 45), (-19, 0, 1, 40), (-22, 7, 12, 43), (-18, -16, 6, 38)), ((-21, -6, 3, 44), (-24, 3, 11, 47), (-19, -14, 11, 39), (-17, 11, 4, 36)), ((-22, -2, 13, 43), (-18, -11, 5, 40), (-23, 10, 7, 45)))
s.part('bundle', 'trunk', (0, -20, 7), (-15, -11, 1, 30, 20, 13, lambda p: pick(THORN, .6 + p.light + 1.4 * p.noise(p.X * .25, p.Y * 1.6, p.Z * 1.6, 1.6))), (-9, -13, -.4, 2.4, 25, 16, cloth(ROPE, folds=.4)), (7, -13, -.4, 2.4, 25, 16, cloth(ROPE, folds=.4)))
for i, (sticks, r) in enumerate(zip(BUNCH, ((0, 4, 7), (0, -6, -9), (0, 9, -3), (0, -4, 13)))):
    s.part(f'bush_{i}', 'bundle', (0, 0, 0), *((x, y - 1, z - 1, long, 3 if j % 2 else 5, 3, stick(i * 4 + j)) for j, (x, y, z, long) in enumerate(sticks)), rot=r)

for name, q, k in (('lantern', 'left', 1), ('fork', 'right', -1)):
    s.part(f'{name}_arm', 'chest', (14.4 * k, -25, 0), (-3.4 if k > 0 else -4.6, -4.6, -5, 8, 11, 10, smock), (-4 if k > 0 else 3, -4, -5, 1, 10, 10, edge), (-3, 5, -3.6, 7 if k > 0 else 6, 14, 7.2, smock))
    s.part(f'{name}_fore', f'{name}_arm', (0, 18, 0), (-3.8, -2, -4, 7.6, 9, 8, low), (-2.4, 4, -2.5, 4.8, 14, 5, moon))
    s.part(f'{name}_hand', f'{name}_fore', (0, 17, 0), (-2.2, 0, -3, 4.4, 4, 6, moon), (-1.8, 3.4, -3, 3.6, 4, 6, moon), (-3 if k > 0 else 1, 1, -4.6, 2, 5, 2.4, moon))
links = lambda p: pick(IRON, 3 if p.y % 2 else 1.6) if (p.x + p.y // 2) % 2 or p.w < 2 else None
s.part('chain', 'lantern_hand', (0, 5, 0), (-.6, 0, -.6, 1.2, 12, 1.2, links))
glass = lambda p: (pick(LAMP, 2.6 - 1.6 * math.hypot((p.x - (p.w - 1) / 2) / p.w, (p.y - (p.h - 1) / 2) / p.h) * 2 + .4 * p.r.random()), True)
s.part('lantern', 'lantern_hand', (0, 17, 0), (-4.6, 1, -4.6, 9.2, 13, 9.2, glass), (-6.6, -1, -6.6, 13.2, 2, 13.2, metal(IRON, base=2)), (-3.6, -3.4, -3.6, 7.2, 2.4, 7.2, metal(IRON, base=2.6)), (-6.6, 14, -6.6, 13.2, 2.4, 13.2, metal(IRON, base=1.6)), *((x, 1, z, 1.4, 13, 1.4, metal(IRON, base=2.4)) for x in (-6, 4.6) for z in (-6, 4.6)))
s.part('twig', 'lantern_hand', (0, 5, 0), (-1.5, -1.5, -24, 3, 3, 40, stick(5)), (-2.5, -.5, -18, 5, 1, 26, stick(9)))
pole = wood(THORN, base=2.6)
s.part('hook', 'fork_hand', (0, 4, 0), (-1.2, -46, -1.2, 2.4, 87, 2.4, pole), (-1.6, -48, -1.6, 3.2, 5, 3.2, metal(IRON, base=2.6)), (-.9, -58, -1, 1.8, 11, 2, metal(IRON, base=3)), (-.9, -58, -10, 1.8, 2.4, 9, metal(IRON, base=3)), (-.9, -57, -11.6, 1.8, 7, 2, metal(IRON, base=3.2)), (-.9, -51, -10.4, 1.8, 1.8, 3, metal(IRON, base=3.4)), (-.9, -54, 1, 1.8, 2, 5, metal(IRON, base=2.6)), (-1.7, 38, -1.7, 3.4, 4, 3.4, metal(IRON, base=1.8)))
s.part('skull', 'chest', (0, -30, -2), (-3.8, -5, -3.8, 7.6, 6.4, 7.6, moon), (-4.4, .4, -4.4, 8.8, 1.4, 8.8, edge), rot=(0, 0, 0))
s.part('face', 'skull', (0, -4, -1), (-7, -16, -8, 14, 13, 14, moon), (-5.6, -4, -9, 11.2, 5, 10, moon), (-1.6, -11, -13, 3.2, 6.4, 5.4, moon), (-1.2, -12.4, -10.4, 2.4, 3, 2.6, moon), (-7.4, -13.4, -9.2, 14.8, 2, 3, fur(HAIR, base=1.8, shag=1)), (-7.8, -12, 2, 15.6, 13, 5, fur(HAIR, base=1.7, shag=1.2, ragged=4)), (-8.4, -10, -2, 1.6, 5, 4, moon), (6.8, -10, -2, 1.6, 5, 4, moon), (-7.6, -18, -7, 15.2, 4, 14, cloth(SMOCK, base=2.8, folds=.6)), (-6, -20.6, -4, 12, 3, 11, cloth(SMOCK, base=2.6, folds=.6)))
s.paint('face', 0, 'front', 2, 5, ['kkk....kkk', 'kek....kek', '.dd....dd.'], {'k': SEAS[0], 'e': (244, 250, 255), 'd': MOON[2]}, 'e')
s.paint('face', 1, 'front', 2, 2, ['.kkkkk.', 'd.....d'], {'k': SEAS[0], 'd': MOON[2]})
s.part('beard', 'face', (0, 0, -7), (-5, -1, -2.6, 10, 9, 3.4, fur(HAIR, base=2, shag=1.2, ragged=5)))
s.part('whistle', 'skull', (0, 1, -5), (-3.6, 0, -.6, 1, 8, 1, flat(ROPE[1])), (2.6, 0, -.6, 1, 8, 1, flat(ROPE[1])), (-3, 7, -1.6, 6, 2.4, 2.4, metal(IRON, base=3.2)), rot=(6, 0, 0))

# It has never been told to stop looking.
hound = fur(hexes('5a6072 7d8494 a2a9b4 c6cbd0 e4e6e3'), base=2.6, shag=.35)
coat = lambda p: (lambda c: c and (c, dim(c, .8)))(hound(p))
s.part('dog', None, (-37, 7, -9), (-3, -5, -9, 6, 9, 12, coat), (-2.4, -4, 2, 4.8, 6, 10, coat), (-2.7, -4.4, 10, 5.4, 7, 6, coat))
s.part('dog_neck', 'dog', (0, -3, -8), (-2, -8, -2.4, 4, 10, 5, coat), rot=(34, 0, 0))
s.part('dog_head', 'dog_neck', (0, -7, -.6), (-2.2, -4, -4, 4.4, 5, 6, coat), (-1.4, -2, -11, 2.8, 3, 7.4, coat), (-1, -2.4, -11.8, 2, 1.6, 1.4, flat(SEAS[0])), rot=(-26, 0, 0))
s.paint('dog_head', 0, 'left', 1, 1, ['ke'], {'k': SEAS[0], 'e': (244, 250, 255)}, 'e')
s.paint('dog_head', 0, 'right', 3, 1, ['ek'], {'k': SEAS[0], 'e': (244, 250, 255)}, 'e')
s.part('dog_tail', 'dog', (0, -3, 15), (-.8, -.6, 0, 1.6, 1.6, 15, coat), rot=(-52, 0, 0))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'dog_ear_{q}', 'dog_head', (1.8 * k, -3.6, 0), (-.6, -.4, -1.4, 1.2, 4.6, 3, coat), rot=(10, 0, -12 * k))
    for e, z, u in (('fore', -7, 0), ('hind', 13, 0)):
        s.part(f'dog_{e}_{q}', 'dog', (1.9 * k, 2, z), (-1.2, -2, -1.7, 2.4, 9 if e == 'fore' else 10, 3.6, coat))
        s.part(f'dog_{e}_shin_{q}', f'dog_{e}_{q}', (0, 7, 0), (-1, -.6, -1, 2, 8, 2, coat), (-1.2, 6, -2.4, 2.4, 2, 3.8, coat))

L = {'left': ('lantern_arm', 'lantern_fore', 'lantern_hand', 18, 17, (1, -.5, -.6), False), 'right': ('fork_arm', 'fork_fore', 'fork_hand', 18, 17, (-1, -.5, -.6), True),
     'leg_left': ('thigh_left', 'shin_left', 'foot_left', 20, 18, (.2, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 20, 18, (-.2, 0, 1), True)}
for q, k in (('left', 1), ('right', -1)):
    L[f'df_{q}'] = (f'dog_fore_{q}', f'dog_fore_shin_{q}', None, 7, 7.8, (0, 0, -1), False)
    L[f'dh_{q}'] = (f'dog_hind_{q}', f'dog_hind_shin_{q}', None, 7, 7.8, (0, 0, 1), False)
PAWS = {'df_left': (-35.1, .8, 16.4), 'df_right': (-38.9, .8, 16.4), 'dh_left': (-35.1, .8, -4.6), 'dh_right': (-38.9, .8, -4.6)}
R = Limbs(s, L, {'left': (0, 0, 0), 'right': (0, 0, 0), 'leg_left': (6, 4, 3), 'leg_right': (-6, 4, -3), **PAWS})
OFF = {'s': (.01, .01, .01)}
foot = lambda x, z, y=4, tip=0, out=0: {'to': (x, y, z), 'turn': (tip, out, 0)}
WORLD = lambda w: (w[0], 24 - w[1], -w[2])


def P(left=(25, 47, 22), right=(-20, 45, 20), hook=(0, 0, 0), body=(8, 0, 0), by=(0, -5, 3), chest=(30, 0, 0), skull=(-14, 0, 0), face=(-10, 0, 0), swing=(0, 0, 0), shut=0, bundle=None, twig=None, whistle=0, beard=0, dog=(0, 0, 0), dogby=(0, 0, 0), dneck=(0, 0, 0), dhead=(0, 0, 0), dtail=(0, 0, 0), ears=0, paws=None, **k):
    """hook: how the pole leans in the world, forward first. swing: how the lantern hangs: how far forward of straight down, and which way round.
    shut: how far the lantern's up in his hand. bundle: (where, how turned) once it's off his back. twig: how it's turned, if he has one."""
    d = lambda v, n=3: v if isinstance(v, dict) else {'to': v[:3], **({'pole': v[3]} if len(v) > 3 else {})}
    l, r = d(left), d(right)
    # It hangs lower than his knee, so he can't put his hand as near the ground as he might.
    x, y, z = l['to']
    l['to'] = x, y + 5 * min(1, max(0, (47 - y) / 11)), z
    r['turn'] = hook
    p = R.pose(left=l, right=r, frame={'r': body, 'p': by}, chest=chest, trunk=chest, dog={'r': dog, 'p': dogby}, dog_neck=dneck, **{**PAWS, **(paws or {})}, **k)
    p |= {'skull': skull, 'face': face, 'beard': (beard, 0, 0), 'whistle': {'r': (0, 0, 0), 'p': (0, 9 * whistle, -5 * whistle)}, 'dog_head': dhead, 'dog_tail': dtail, 'dog_ear_left': (0, 0, -ears), 'dog_ear_right': (0, 0, ears)}
    _, m = R.frame('lantern_hand', p)
    hang = angles(mul(flip(m), turn(-swing[0], swing[1], swing[2])))
    p['chain'] = {'r': hang, 's': (1, 1 - .92 * shut, 1)}
    down = on(turn(*hang), (0, 12 * (1 - shut) - 4 * shut, 0))
    p['lantern'] = {'r': hang, 'p': (down[0], 12 - down[1], down[2])}
    p['twig'] = {'r': angles(mul(flip(m), turn(*twig))), 's': (1, 1, 1)} if twig else OFF
    if bundle:
        o, m = R.frame('trunk', p)
        at, turned = bundle
        v = less(back(m, less(WORLD(at), o)), s.parts['bundle']['at'])
        p['bundle'] = {'r': angles(mul(flip(m), turn(*turned))), 'p': (v[0], -v[1], v[2])}
    else: p['bundle'] = {'r': (0, 0, 0), 'p': (0, 0, 0)}
    p['skirt'] = (-body[0] * .6 + .35 * min(p['thigh_left'][0], p['thigh_right'][0]), 0, 0)
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth(between(P, keys, .05, still=('bundle', 'twig'))), **more)


sniff = lambda up, y=0: dict(dneck=(38 + 10 * up, y, 0), dhead=(18 + 14 * up, 0, 0), dtail=(20, 10 * up, 0))
go('IDLE', 7, [(0, {}), (.8, dict(face=(-2, 16, 0), chest=(31, 4, 0), swing=(4, 0, 0), **sniff(1))), (1.6, dict(face=(4, 24, 0), skull=(-10, 6, 0), chest=(33, 6, 0), left=(27, 49, 23), swing=(-4, 0, 2), **sniff(.2, 10))), (2.3, dict(face=(4, 20, 4), skull=(-10, 6, 0), chest=(33, 5, 0), left=(27, 50, 23), swing=(3, 0, 0), dneck=(-6, 0, 0), dhead=(0, 14, 0), ears=10)), (3.1, dict(face=(-8, 0, 0), chest=(29, 0, 0), by=(0, -4.4, 3), swing=(-3, 0, 0))), (3.5, dict(face=(-9, -2, 0), chest=(27, 0, 0), by=(0, -3.6, 2), beard=-3, dhead=(-4, -10, 0))), (4.2, dict(face=(-2, -18, 0), chest=(31, -5, 0), swing=(3, 0, -2), dneck=(4, -10, 0), dtail=(0, 16, 0))), (5, dict(face=(5, -26, 0), skull=(-10, -6, 0), chest=(33, -6, 0), swing=(-3, 0, 0), dtail=(0, -16, 0))), (5.8, dict(face=(2, -20, -4), skull=(-10, -4, 0), chest=(32, -4, 0), dtail=(0, 12, 0))), (7, {})], loop=True)


def plod(t):
    a = tau * t
    def f(u, x):
        u %= 1
        if u < .64: return foot(x, 11 - 22 * u / .64 + 2, 4 + 3 * max(0, u - .52) / .12, 24 * max(0, u - .52) / .12)
        v = (u - .64) / .36
        return foot(x, -11 * cos(math.pi * v) + 2, 4 + 4.4 * sin(math.pi * v) + 3 * (1 - v) ** 2, 26 * (1 - 1.3 * v) if v < .8 else -6)
    planted = (t + .5) % 1
    w = planted / .6 if planted < .6 else (1 - planted) / .4
    pz, py = 27 - 14 * w, 45 + (3 * sin(math.pi * (planted - .6) / .4) if planted >= .6 else 0)
    def paw(n, ph):
        x, y, z = PAWS[n]
        u = (2 * t + ph) % 1
        return (x, y, z + 5 * (1 - 2 * u / .6)) if u < .6 else (x, y + 2.6 * sin(math.pi * (u - .6) / .4), z - 5 * cos(math.pi * (u - .6) / .4))
    return dict(leg_left=f(t, 5.4), leg_right=f(t + .5, -5.4), by=(1.6 * sin(a), -5.6 + 1.1 * cos(2 * a), 3), body=(10, -4 * cos(a), 2 * sin(a)), chest=(33 + 1.5 * sin(2 * a), 5 * cos(a), -1.5 * sin(a)), skull=(-16, 0, 0), face=(-12 + 1.5 * sin(2 * a - .6), 0, 0), right=(-20, py, pz), hook=((20 - pz) * .9, 0, 0), swing=(9 * sin(a + .6), 0, 4 * sin(2 * a)), left=(25, 46 + .8 * cos(2 * a), 20 - 3 * cos(a)),
                dogby=(0, .5 * cos(4 * a), 0), dneck=(10 + 4 * sin(4 * a), 0, 0), dhead=(-4 * sin(4 * a - .5), 0, 0), dtail=(6, 12 * sin(2 * a), 0), paws={'df_left': paw('df_left', 0), 'dh_right': paw('dh_right', .1), 'df_right': paw('df_right', .5), 'dh_left': paw('dh_left', .6)})


go('MOVE', 1.9, [(1.9 * i / 20, plod(i / 20)) for i in range(21)], loop=True)
# He knows without being told, and it gets him in the small of the back.
UPWARD = dict(body=(-4, 0, 0), by=(0, -2, 1), chest=(8, 0, 0), skull=(-20, 6, 0), face=(-22, 8, 0), left=(21, 38, 8), beard=16, dneck=(-34, 0, 0), dhead=(-20, 0, 0), ears=8, dtail=(20, 0, 0))
go('LOOK_UP', 3.6, [(0, {}), (.4, dict(chest=(32, 0, 0), face=(2, 0, 0), swing=(-4, 0, 0))), (1.1, dict(UPWARD, swing=(8, 0, 0))), (1.6, dict(UPWARD, swing=(-6, 0, 0), chest=(7, 0, 0))), (2.2, dict(UPWARD, swing=(4, 0, 0), face=(-23, 5, 3), chest=(9, 0, 0))), (2.7, dict(UPWARD, swing=(-2, 0, 0), chest=(8, 0, 0))), (3.0, dict(chest=(24, 0, 0), skull=(-14, 0, 0), face=(-12, -6, 0), swing=(6, 0, 0), by=(0, -4, 3))), (3.6, {})])
BRACE = dict(leg_left=foot(9, 8, out=-12), leg_right=foot(-8, -7, out=16))
# Round once, over his head, and lower in front of him than behind.
BACKED = dict(BRACE, body=(4, 22, 0), by=(0, -6, 0), chest=(20, 26, 0), skull=(-10, -20, 0), face=(-6, -18, 0), left=(27, 60, -16, (1, 0, -.3)), swing=(-62, -34, 0))
ring = []
for i in range(9):
    f = i / 8
    yaw = 146 - 360 * f
    c = cos(math.radians(yaw))
    ring.append((1.02 + .4 * f, dict(BRACE, body=(8 + 4 * c, 22 - 44 * sin(math.pi * f / 2), 0), by=(0, -5 + 2 * c, 0), chest=(16 + 14 * c, 24 - 46 * sin(math.pi * f / 2), 0), skull=(-14, 0, 0), face=(-12, 0, 0), left=(12 - 13 * sin(math.radians(yaw)) * .9 + 4, 86 - 13 * c, 9 + 15 * c, (1, 0, -.3)), swing=(97 - 17 * c, yaw, 0))))
go('SWING', 2.2, [(0, {}), (.4, dict(BRACE, chest=(28, 10, 0), left=(24, 48, 6), swing=(-24, 0, 0), skull=(-12, -8, 0))), (.86, dict(BACKED, swing=(-50, -34, 0))), (1.0, BACKED), *ring[1:], (1.6, dict(BRACE, body=(10, -20, 0), by=(0, -6, 2), chest=(26, -16, 0), left=(10, 62, 26, (1, 0, -.3)), swing=(58, 20, 0))), (1.8, dict(chest=(30, -6, 0), left=(16, 48, 22), swing=(-26, 0, 0))), (2.0, dict(swing=(14, 0, 0))), (2.2, {})])
BENT = dict(BRACE, body=(34, 0, 0), by=(0, -13, -3), chest=(44, 0, 0), skull=(-26, 0, 0), face=(-20, 0, 0), right=(-22, 45, 26), hook=(-4, 0, 0))
go('HOOD', 3.3, [(0, {}), (.5, dict(BRACE, body=(20, 0, 0), by=(0, -8, 0), chest=(38, 0, 0), left=(12, 34, 32), swing=(6, 0, 0))), (1.0, dict(BENT, left=(8, 23, 38), swing=(0, 0, 0))), (1.4, dict(BENT, left=(8, 21, 38), face=(-10, 0, 0))), (1.8, dict(BENT, left=(8, 17, 38), shut=.4, face=(-8, 0, 0))), (2.2, dict(BENT, left=(8, 13, 38), shut=.8, face=(-6, 0, 4))), (2.5, dict(BENT, left=(8, 11.4, 38), shut=1, face=(-14, 0, 0), chest=(46, 0, 0))), (2.62, dict(BENT, left=(8, 11.4, 38), shut=1, face=(-24, 0, 0))), (2.9, dict(BRACE, body=(20, 0, 0), by=(0, -8, 0), chest=(38, 0, 0), left=(14, 34, 30), shut=.3, swing=(10, 0, 0))), (3.3, {})])
ALOFT = dict(body=(-2, 0, 0), by=(0, -1, 1), chest=(6, -6, 0), skull=(-20, 0, 0), face=(-30, 10, 0), left=(22, 101, 9, (1, 0, -.3)), beard=12, dneck=(-20, 0, 0))
go('HIGH', 2.9, [(0, {}), (.35, dict(body=(12, 0, 0), by=(0, -8, 3), chest=(34, 0, 0), left=(17, 42, 23), swing=(-6, 0, 0))), (1.0, dict(ALOFT, left=(24, 88, 18, (1, 0, -.3)), swing=(12, 0, 0))), (1.4, dict(ALOFT, swing=(-8, 0, 0))), (1.8, dict(ALOFT, left=(22, 102, 8, (1, 0, -.3)), swing=(5, 0, 0))), (2.05, dict(ALOFT, left=(22, 102, 8, (1, 0, -.3)), swing=(-2, 0, 0))), (2.3, dict(ALOFT, chest=(16, 0, 0), left=(26, 74, 20, (1, 0, -.3)), swing=(-12, 0, 0), face=(-16, 0, 0))), (2.6, dict(swing=(10, 0, 0))), (2.9, {})])
OVER = (12, 84, -10, (1, .3, 0))
go('CAST', 1.9, [(0, {}), (.25, dict(chest=(24, 12, 0), left=(20, 74, 4, (1, .2, 0)), swing=(-10, 0, 0))), (.42, dict(BRACE, chest=(18, 18, 0), body=(4, 8, 0), left=OVER, swing=(-6, 0, 0), twig=(8, 84, 0))), (.72, dict(BRACE, chest=(10, 26, 0), body=(-2, 14, 0), skull=(-10, -20, 0), face=(-6, -20, 0), left=(25, 86, -12, (1, .3, 0)), swing=(-26, 0, 0), twig=(16, 6, 0))), (.82, dict(BRACE, chest=(9, 28, 0), body=(-3, 15, 0), skull=(-10, -21, 0), face=(-6, -20, 0), left=(26, 86, -14, (1, .3, 0)), swing=(-30, 0, 0), twig=(18, 6, 0))), (.9, dict(BRACE, chest=(24, -6, 0), body=(8, -4, 0), left=(18, 86, 26, (1, .3, 0)), swing=(-40, 0, 0), twig=(4, 0, 0))), (.95, dict(BRACE, chest=(30, -14, 0), body=(12, -8, 0), left=(12, 68, 34, (1, .3, 0)), swing=(-20, 0, 0))), (1.08, dict(BRACE, chest=(36, -20, 0), body=(14, -10, 0), left=(5, 46, 30, (1, .3, 0)), swing=(50, 0, 0))), (1.4, dict(chest=(32, -6, 0), left=(16, 44, 22), swing=(-22, 0, 0))), (1.65, dict(swing=(10, 0, 0))), (1.9, {})])
# Off his back, over his head, and down. What he does then is breathe.
GROUND = ((0, 13, 40), (-90, 0, 0))
RESTS = dict(BRACE, body=(30, 0, 0), by=(0, -9, -4), chest=(34, 0, 0), skull=(-8, 0, 0), face=(0, 0, 0), left=(14, 32, 37), right=(-20, 45, 26), swing=(0, 0, 0), bundle=GROUND, shut=.3)
breath = [(2.2 + .55 * i, dict(RESTS, chest=(34 - 5 * (i % 2), 0, 0), by=(0, -9 + 1.4 * (i % 2), -4), skull=(-8 + 4 * (i % 2), 0, 0), face=((0, 6, -8, 8, 2, 10, 0, 6)[i], (0, 0, 10, 0, -12, 0, 6, 0)[i], 0), beard=-4 * (i % 2))) for i in range(8)]
go('DOWN', 6.8, [(0, {}), (.5, dict(BRACE, body=(14, 0, 0), by=(0, -9, 2), chest=(36, 0, 0), left=(16, 62, 14, (1, -.4, .2)), swing=(-6, 0, 0), bundle=((0, 78, -8), (40, 0, 0)))), (1.0, dict(BRACE, body=(2, 0, 0), by=(0, -3, 0), chest=(10, 0, 0), skull=(6, 0, 0), face=(16, 0, 0), left=(16, 90, 8, (1, -.2, .2)), swing=(8, 0, 0), bundle=((0, 104, 2), (20, 0, 0)))), (1.35, dict(BRACE, body=(8, 0, 0), by=(0, -4, 0), chest=(12, 0, 0), skull=(-4, 0, 0), face=(0, 0, 0), left=(16, 84, 24, (1, -.2, .2)), swing=(12, 0, 0), bundle=((0, 88, 34), (-40, 0, 0)))), (1.7, dict(BRACE, body=(20, 0, 0), by=(0, -7, -3), chest=(26, 0, 0), left=(15, 52, 38), swing=(-10, 0, 0), bundle=((0, 46, 44), (-76, 0, 0)))), (1.95, dict(RESTS, by=(0, -11, -4), chest=(38, 0, 0), swing=(6, 0, 0))), *breath,
                    (6.2, dict(RESTS, body=(24, 0, 0), chest=(26, 0, 0), left=(14, 38, 36), bundle=((0, 26, 40), (-80, 0, 0)))), (6.4, dict(BRACE, body=(4, 0, 0), by=(0, -3, 0), chest=(8, 0, 0), left=(16, 84, 22, (1, -.2, .2)), bundle=((0, 96, 24), (-20, 0, 0)), skull=(4, 0, 0), swing=(20, 0, 0))), (6.56, dict(BRACE, body=(4, 0, 0), by=(0, -4, 0), chest=(16, 0, 0), left=(16, 84, 8, (1, -.2, .2)), bundle=((0, 96, -8), (30, 0, 0)), skull=(4, 0, 0), swing=(-20, 0, 0))), (6.68, dict(by=(0, -8, 4), chest=(35, 0, 0), swing=(-10, 0, 0))), (6.8, {})])
go('HOOK', 2.3, [(0, {}), (.35, dict(BRACE, chest=(26, -8, 0), right=(-26, 56, 14), hook=(20, 10, -30))), (.8, dict(BRACE, body=(4, -18, 0), chest=(20, -26, 0), skull=(-10, 20, 0), face=(-8, 18, 0), right=(-33, 58, 4, (-1, 0, -.4)), hook=(70, 58, 0), swing=(8, 0, 0))), (1.0, dict(BRACE, body=(4, -20, 0), chest=(20, -29, 0), skull=(-10, 22, 0), face=(-8, 20, 0), right=(-34, 58, 1, (-1, 0, -.4)), hook=(72, 66, 0), swing=(4, 0, 0))), (1.12, dict(BRACE, body=(16, 8, 0), by=(0, -7, -3), chest=(30, 16, 0), skull=(-22, -10, 0), face=(-14, -10, 0), right=(-10, 50, 44), hook=(88, 4, 0), swing=(-16, 0, 0))), (1.24, dict(BRACE, body=(17, 9, 0), by=(0, -7, -3), chest=(31, 18, 0), skull=(-22, -11, 0), face=(-14, -10, 0), right=(-8, 49, 45), hook=(90, -4, 0), swing=(-8, 0, 0))), (1.4, dict(BRACE, body=(-2, -10, 0), by=(0, -5, 6), chest=(18, -14, 0), skull=(-14, 10, 0), right=(-22, 54, 10), hook=(84, 0, 0), swing=(24, 0, 0))), (1.65, dict(BRACE, chest=(24, -8, 0), right=(-22, 52, 14), hook=(50, 0, 0), swing=(-10, 0, 0))), (2.3, {})])
go('BUTT', 1.4, [(0, {}), (.3, dict(chest=(22, -6, 0), right=(-17, 63, 18), hook=(-6, 0, 6), skull=(-4, 0, 0), face=(8, 0, 0))), (.42, dict(chest=(21, -6, 0), right=(-17, 64, 18), hook=(-7, 0, 6), skull=(-4, 0, 0), face=(9, 0, 0))), (.5, dict(chest=(38, 2, 0), by=(0, -7, 3), right=(-15, 44, 20), hook=(-9, 0, 7), face=(6, 0, 0), swing=(-10, 0, 0))), (.62, dict(chest=(36, 2, 0), by=(0, -6, 3), right=(-15, 45, 20), hook=(-9, 0, 7), face=(4, 0, 0), swing=(8, 0, 0))), (.95, dict(chest=(33, 0, 0), right=(-17, 45, 20), hook=(-5, 0, 4), swing=(-4, 0, 0))), (1.4, {})])
POINTS = dict(dneck=(30, 0, 0), dhead=(-6, 0, 0), dtail=(36, 0, 0), ears=-8, dogby=(0, -.6, 0), paws={'df_right': (-38.9, 6.4, 20)})
go('WHISTLE', 1.6, [(0, {}), (.3, dict(chest=(26, 0, 0), skull=(-14, 0, 0), face=(-6, 0, 0), left=(5, 64, 27), swing=(-6, 0, 0), whistle=.8, dneck=(-10, 0, 0), ears=10)), (.45, dict(chest=(24, 0, 0), face=(-10, 0, 0), left=(4, 66, 27), swing=(4, 0, 0), whistle=1, dneck=(-12, 0, 0), ears=14, beard=-4)), (.6, dict(chest=(28, 0, 0), face=(-8, 0, 0), left=(4, 66, 28), whistle=1, beard=4, **POINTS)), (1.0, dict(chest=(28, 0, 0), face=(-8, -8, 0), left=(4, 65, 28), whistle=1, **POINTS)), (1.25, dict(face=(-10, -14, 0), left=(14, 52, 24), swing=(6, 0, 0), whistle=.2, **POINTS)), (1.6, {})])
go('GATHER', 2.2, [(0, {}), (.35, dict(BRACE, body=(22, 0, 0), by=(0, -9, 0), chest=(38, 6, 0), left=(18, 30, 30), shut=.5, face=(0, 10, 0))), (.65, dict(BENT, left=(16, 13, 36), shut=1, face=(-2, 12, 0))), (.8, dict(BENT, left=(16, 13.6, 36), shut=1, face=(-2, 12, 0), twig=(0, 70, 0))), (1.2, dict(chest=(24, 6, 0), left=(20, 62, 20, (1, 0, .2)), shut=.5, twig=(-10, 60, 0), swing=(-8, 0, 0))), (1.5, dict(chest=(24, 14, 0), left=(16, 84, -8, (1, .3, 0)), twig=(6, 88, 0), swing=(8, 0, 0), skull=(-10, -10, 0))), (1.6, dict(chest=(25, 14, 0), left=(16, 82, -10, (1, .3, 0)), swing=(-6, 0, 0), skull=(-10, -10, 0))), (1.85, dict(chest=(29, 4, 0), by=(0, -6, 3), left=(21, 58, 16), swing=(8, 0, 0))), (2.2, {})])
SAT = dict(body=(-10, 0, 0), by=(0, -37, 2), chest=(24, 0, 0), leg_left=foot(9, 33, tip=-22, out=-10), leg_right=foot(-9, 36, tip=-26, out=12), skull=(2, 0, 0), face=(4, 0, 0), left=(20, 9, 24), shut=1, right=(-20, 45, 22), hook=(0, 0, 0), bundle=((0, 15, -26), (12, 0, 0)))
LIE = dict(dogby=(0, -11, 0), dneck=(46, 0, 0), dhead=(-10, 0, 0), dtail=(-34, 20, 0), paws={'df_left': (-34.6, .8, 29), 'df_right': (-39.4, .8, 29), 'dh_left': (-32, .8, 5), 'dh_right': (-40, .8, 7)})
STAFF = dict(right=(-25, 3.4, 20, (-1, .2, -.2)), hook=(90, 0, 0))
go('DEATH', 4.6, [(0, {}), (.5, dict(chest=(36, 0, 0), by=(0, -8, 3), face=(2, 0, 0), swing=(-6, 0, 0))), (1.1, dict(BRACE, body=(-6, 0, 0), by=(0, -8, 2), chest=(8, 0, 0), left=(16, 70, 10, (1, -.4, .2)), swing=(8, 0, 0), bundle=((0, 66, -20), (10, 0, 0)), dneck=(-14, 14, 0))), (1.7, dict(BRACE, body=(-4, 0, 0), by=(0, -20, 0), chest=(26, 0, 0), left=(17, 32, 20), swing=(-4, 0, 0), bundle=((0, 32, -26), (10, 0, 0)), leg_left=foot(9, 16, out=-10), leg_right=foot(-9, 18, out=12), dneck=(-6, 20, 0))), (2.2, dict(SAT, by=(0, -35, 2), left=(20, 22, 24), shut=0, dneck=(0, 16, 0))), (2.5, dict(SAT, left=(20, 21, 24), shut=.2, face=(-20, 0, 0), skull=(-14, 0, 0))), (2.9, dict(SAT, face=(-26, 0, 0), skull=(-20, 0, 0), chest=(16, 0, 0), beard=10, dogby=(0, -4, 0), dneck=(20, 0, 0))), (3.5, dict(SAT, face=(8, 0, 0), skull=(4, 0, 0), chest=(27, 0, 0), right=(-23, 34, 21), hook=(40, 0, 0), **LIE)), (3.8, dict(SAT, face=(16, 0, 5), skull=(10, 0, 0), chest=(30, 0, 0), **STAFF, **LIE)), (4.1, dict(SAT, face=(15, 0, 5), skull=(9, 0, 0), chest=(29, 0, 0), **STAFF, **LIE)), (4.6, dict(SAT, face=(15, 0, 5), skull=(9, 0, 0), chest=(29, 0, 0), **STAFF, **LIE))], ends=True)
s.thin = .12
s.settle('frame', leave=('bundle', 'hook', 'dog', 'lantern', 'chain', 'twig'))
MADE = [s]
