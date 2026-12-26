"""The Leviathan, drawn at twice the size of this: one line, forty blocks long, that goes wherever its head has been. Each length of it is a part of its own, put where
the line is, so that nothing adds up along it."""
import math

from limbs import smooth
from sculpt import *

sin, cos, tau, pi = math.sin, math.cos, 2 * math.pi, math.pi
SIDES = (('left', 1), ('right', -1))
DEEP = hexes('080c12 101821 1a2733 283a48 3c5362 587483 7f9ba6')
SILVER = hexes('2c3a44 556a76 8ba2ab bfd0d3 eaf3f1')
BELLY = hexes('3a4448 5f6d6e 8b9894 b4bdb2 d6dacb')
IVORY = hexes('3e3a34 6f6a5e a19b88 cdc7b0 eeead8')
DAWN = [(196, 74, 88), (236, 128, 104), (252, 190, 140), (255, 234, 204)]
RUST = hexes('1c1411 33231b 4c3527 66493a')
s = Sculpt('Leviathan', 'yesod/leviathan', seed=901, note='His eyes are like the eyelids of the morning.')
N, GAP = 21, 15.5
LONG = GAP * (N + 1)
UP = 26
# How thick it is, length by length.
WIDE = (19, 21, 24, 27, 30, 32, 33, 34, 34, 33, 32, 30, 28, 25, 22, 19, 16, 13, 11, 9, 7)
# What an island watcher sees go by: the length each fin stands on, how tall it is, and how long at its foot.
FINS = ((4, 38, 40), (8, 54, 52), (12, 40, 42), (16, 26, 30))


def shields(p):
    """Scales shut together so close that no air can come between them: a row lies over the next, each with a silver edge, and shells have grown on them."""
    if p.face == 'bottom': return pick(BELLY, 2 + (1 if int(p.Z) % 4 == 0 else 0) * -1.2 + .7 * p.noise(p.X, 0, p.Z, 4))
    along, over = p.Z, (p.X if p.face == 'top' else p.Y)
    row = int(along // 5)
    y, x = along % 5, (over + (row % 2) * 3) % 6
    n = p.noise(p.X, p.Y, p.Z, 9)
    if p.face in ('left', 'right') and p.y > p.h * .72: return pick(BELLY, 1.6 - (1.2 if int(p.Z) % 4 == 0 else 0) + .8 * n)
    if n > .5 and p.noise(p.X, p.Y, p.Z, 1.5) > .22: return pick(IVORY, 2 + 1.4 * p.noise(p.X, p.Y, p.Z, 1))
    side = abs(x - 2.5)
    edge = 4 - (side > 1) - (side > 2) <= y < 5 - (side > 1) - (side > 2)
    t = 2.2 + .4 * y * .5 + n + p.light - .9 * (p.y / max(1, p.h - 1) if p.face != 'top' else 0)
    if y >= 5 - (side > 1) - (side > 2): return pick(DEEP, .5)
    return pick(SILVER, 1.2 + 1.2 * n + p.light) if edge else pick(DEEP, t)


def fin(p):
    """One plain blade, swept back, hollow behind, pale along the edge that cuts the tide, with the long bones of it just showing."""
    u, v = (p.Z - p.box['at'][2]) / p.box['size'][2], (p.h - 1 - p.y) / p.h
    front, back = .9 * v ** 1.2, .7 + .28 * v - .16 * sin(pi * v)
    if p.face not in ('left', 'right') or not front <= u <= back + .02: return None
    if u - front < .07 + .02 * v: return pick(SILVER, 2.2 + 1.2 * v + p.light)
    ray = abs(((u - front) / max(.05, back - front) * 4) % 1 - .5) > .43
    return pick(DEEP, 2.4 + 1.6 * v + .8 * p.noise(p.X, p.Y, p.Z, 5) - (.8 if ray else 0) - (.9 if u > back - .05 else 0))


for i in range(N):
    w = WIDE[i]
    a, b = w * .76, w * .72
    z = (i + 1) * GAP - 40
    s.part(f'link_{i}', None, (0, 24 - UP, z), (-w / 2, -b / 2, -1, w, b, 18, shields), (-a / 2, -w / 2, -1, a, w, 18, shields),
           # A low keel between the fins, so the back is one line even where nothing stands on it.
           (-2, -w / 2 - 2.4, -1, 4, 3, 18, lambda p: pick(DEEP, 3.4 + p.light + .8 * p.noise(p.X, p.Y, p.Z, 5) - (1.2 if int(p.Z) % 6 == 0 else 0))))
for n, (i, tall, long) in enumerate(FINS):
    s.part(f'back_{n}', f'link_{i}', (0, -WIDE[i] / 2 + 3, 8), (-1.5, -tall, -long / 2, 3, tall, long, fin), (-2.5, -7, -long / 2 + 2, 5, 7, long - 8, shields), rot=(-4, 0, 0))


def web(p):
    """A flipper, with its long fingers showing through the skin of it."""
    if p.face not in ('top', 'bottom'): return None
    x, z = abs(p.X), p.Z - p.box['at'][2]
    long, deep = p.box['size'][0], p.box['size'][2]
    if z > deep * (1 - .75 * (x / long) ** 1.6) - 1.5 * (int(x) % 6 < 2): return None
    ray = (z + x * .35) % 6 < 1.2
    return pick(IVORY, 2.2 - x / long) if ray else pick(DEEP, 3.4 - 1.4 * x / long + .8 * p.noise(p.X, 0, p.Z, 3) - (p.face == 'bottom') * .8)


for up, y, long, deep in ((3, 6, 34, 24), (11, 6, 24, 18)):
    for q, k in SIDES:
        s.part(f'fin_{up}_{q}', f'link_{up}', (WIDE[up] * .46 * k, y, 6), (0 if k > 0 else -long, -1, -4, long, 1, deep, web, {'share': f'fin{up}{q}'}), (0 if k > 0 else -long + 4, -2.4, -5, long - 4, 4, 5, shields, {'share': f'arm{up}'}), rot=(0, -28 * k, 24 * k))
s.part('fluke', f'link_{N - 1}', (0, 0, 15), (-1, -4, -1, 2, 8, 16, shields), *((x, -.6, 2, 20, 1, 24, lambda p: web(p) if p.face not in ('top', 'bottom') or p.Z - p.box['at'][2] > abs(abs(p.X) - 4) * .3 else None) for x in (0, -20)))

# ==== The head ====


def brow(p):
    c = shields(p)
    return pick(SILVER, 2 + p.light + p.noise(p.X, p.Y, p.Z, 3)) if p.face == 'front' or p.face == 'top' and p.y < 2 else c


s.part('head', None, (0, 24 - UP, -40 + 6), (-11, -10, -14, 22, 18, 22, shields), (-9.6, -5, -34, 19, 11, 22, shields), (-7.4, -8, -31, 15, 4, 20, shields), (-8.4, -3.6, -42, 17, 9, 9, shields), (-6, -13, -10, 12, 4, 18, shields))
fang = lambda p: (pick(IVORY, 3.4 - .5 * p.y) if p.round % 4 in (0, 1) and p.y < (5 if p.round % 8 < 4 else 3) and not (p.round % 4 == 1 and p.y > 2) else None) if p.face not in ('top', 'bottom') else None
s.part('fangs', 'head', (0, 5, -26), (-8, 0, -15.4, 16, 5, 26, fang))
s.part('jaw', 'head', (0, 5, -6), (-9, 0, -27, 18, 6, 30, lambda p: pick(BELLY, 1.6 - (1 if int(p.Z) % 5 == 0 else 0) + .8 * p.noise(p.X, p.Y, p.Z, 3)) if p.face != 'top' else pick(DEEP, 0)), (-7, 1, -35, 14, 5, 9, lambda p: pick(BELLY, 2 + .8 * p.noise(p.X, p.Y, p.Z, 3)) if p.face != 'top' else pick(DEEP, 0)))
s.part('teeth', 'jaw', (0, 0, 0), (-7.4, -4, -34, 15, 5, 28, lambda p: (lambda r: pick(IVORY, 3.4 - .5 * (p.h - 1 - p.y)) if r % 4 in (1, 2) and p.h - 1 - p.y < (5 if r % 8 < 4 else 3) else None)(p.round) if p.face not in ('top', 'bottom') else None))
for q, k in SIDES:
    # A great pale eye, and the lids of it are morning.
    s.part(f'brow_{q}', 'head', (9.6 * k, -6.6, -13), (-3, -3, -8, 6, 5, 15, brow), rot=(6, -8 * k, 12 * k))
    s.part(f'eye_{q}', 'head', (11 * k, -3, -13), (-1, -3, -4.5, 2, 8, 9, lambda p: (None if (r := math.hypot(p.x - 4, (p.y - 3.5) * 1.1)) > 4.6 else pick(DEEP, 0) if p.x == 4 and 1 <= p.y <= 6 else (pick(DAWN, 3.4 - .45 * r), True) if r < 3.7 else pick(DEEP, 0)) if p.face in ('left', 'right') else None))
    s.part(f'lid_{q}', 'head', (11.5 * k, -7, -13), (-1, 0, -5, 2, 9, 10, lambda p: pick(SILVER, 1.6 + .5 * p.y)))
    s.part(f'horn_{q}', 'head', (8 * k, -9, 2), (-2.5, -2.5, -2, 5, 5, 14, horn(IVORY, along='z', ring=4, base=1.8), {'share': 'horn'}), rot=(28, 20 * k, 0))
    s.part(f'horn_b_{q}', f'horn_{q}', (0, 0, 11), (-2, -2, -1, 4, 4, 13, horn(IVORY, along='z', ring=4, base=2.6), {'share': 'horn_b'}), rot=(-22, -14 * k, 0))
    s.part(f'horn_c_{q}', f'horn_b_{q}', (0, 0, 11), (-1, -1, -1, 2, 2, 12, horn(IVORY, along='z', ring=4, base=3.4), {'share': 'horn_c'}), rot=(-26, -14 * k, 0))
    s.part(f'frill_{q}', 'head', (10 * k, 1, 4), (-.5, -9, -1, 1, 20, 14, lambda p: None if p.face not in ('left', 'right') or (p.Z - p.box['at'][2]) > 13 - 5 * abs(sin(p.y * .5)) else pick(IVORY, 2) if p.y % 6 < 1 else pick(DEEP, 3 + p.noise(p.X, p.Y, p.Z, 3))), rot=(0, 34 * k, 0))
    for j in range(2): s.part(f'barb_{j}_{q}', f'barb_0_{q}' if j else 'head', (0, 0, 13) if j else (7.4 * k, 3, -38), (-1 + .5 * j, -1 + .5 * j, 0, 2 - j, 2 - j, 14, lambda p: pick(SILVER, 1.4 + p.noise(p.X, p.Y, p.Z, 2))), rot=(-6, 24 * k * (1 - 2 * j), 0))
# Someone did try, once.
s.part('hook', 'jaw', (-9, 2, -20), (-2, -1, -1, 2, 9, 2, metal(RUST)), (-2, 7, -1, 2, 2, 7, metal(RUST)), (-2, 3, 5, 2, 5, 2, metal(RUST)))
s.part('line', 'hook', (-1, -1, 0), (-.5, -1, 0, 1, 1, 26, lambda p: pick(IVORY, 1 + (int(p.Z) % 3 == 0)) if p.Z < 22 or p.x else None), rot=(6, -14, 0))
AT = {f'link_{i}': (0, UP, 40 - (i + 1) * GAP) for i in range(N)} | {'head': (0, UP, 34)}


def lay(way, first=0, head=(0, 0, 0), jaw=0, lid=.4, fins=0, roll=0, tail=0):
    """way(d): where the line is, d behind the front of it: (left, up, forward). first: how far along it the head is."""
    p, d = {}, .5
    for n in AT:
        i = -1 if n == 'head' else int(n[5:])
        at = (i + 1) * GAP + first + (0 if i >= 0 else 6)
        x, y, z = way(at)
        a, b = way(at - d), way(at + d)
        dx, dy, dz = (v - w for v, w in zip(a, b))
        flat_ = math.hypot(dx, dz)
        pitch, yaw = math.degrees(math.atan2(dy, flat_)), math.degrees(math.atan2(-dx, dz))
        ax, ay, az = AT[n]
        p[n] = {'r': (-pitch + (head[0] if i < 0 else 0), yaw + (head[1] if i < 0 else 0), roll + (head[2] if i < 0 else 0)), 'p': (x - ax, y - ay, -(z - az))}
    p |= {'jaw': (jaw, 0, 0), 'line': (jaw * .4, 0, 0), 'fluke': (tail, 0, 0)}
    for q, k in SIDES:
        p[f'lid_{q}'] = {'s': (1, max(.05, lid), 1)}
        p[f'fin_3_{q}'], p[f'fin_11_{q}'] = (0, 10 * sin(fins) * k, 22 * sin(fins) * k), (0, 10 * sin(fins - 1.4) * k, 20 * sin(fins - 1.4) * k)
        p[f'barb_0_{q}'], p[f'barb_1_{q}'] = (8 * sin(fins), 0, 0), (12 * sin(fins - .8), 0, 0)
        p[f'frill_{q}'] = (0, jaw * .5 * k, 0)
    return p


s.thin = .12


def swims(t):
    """One long bend that goes down it from the head and gets bigger on the way, from side to side, and hardly up and down at all, so that one long back of it stays out of the tide."""
    a = tau * t
    def way(d):
        u = max(0, d) / LONG
        return 17 * (.2 + .8 * u) * sin(a * 2 - d * .042), UP + 3 * min(1, u * 5) * sin(a - d * .034 + .5) + 9 * sin(pi * min(1, u * 1.15)) ** .7 - 5 * u, 40 - d
    return lay(way, head=(3 * sin(a), 5 * sin(a * 2 + .7), 0), jaw=3 + 2 * sin(a), lid=.45 - .4 * max(0, sin(a)) ** 8, fins=a * 2, tail=22 * sin(a * 2 - 2.6))


s.move('SWIM', 7, smooth([(7 * i / 28, swims(i / 28)) for i in range(29)]), loop=True)
def passes(t):
    """The whole of it goes over one place: up out of the tide, along, and in again."""
    gone = -190 + (LONG + 380) * (t * t * (3 - 2 * t) * .35 + t * .65)
    def way(d):
        z = gone - d
        return 7 * sin(z * .03), -54 + 114 * math.exp(-(z / 125) ** 2), z
    return lay(way, head=(0, 0, 0), jaw=4, lid=.2, fins=t * 20, tail=16 * sin(t * 24))


s.move('BREACH', 8, smooth([(8 * i / 44, passes(i / 44)) for i in range(45)]), ends=True)


def arch(u):
    """Straight up from below, over, and down again a little way on."""
    if u < 78: return 0, -70 + u, 0
    a = (u - 78) / 30
    if a < pi: return 5 * sin(a), 8 + 30 * sin(a), 30 * (1 - cos(a))
    return 0, 8 - (u - 78 - 30 * pi), 60


def takes(t, along, jaw, lid=.05, head=(0, 0, 0)): return t, lay(lambda d: arch(along - d), head=head, jaw=jaw, lid=lid, fins=t * 5, tail=20 * sin(t * 9))


s.move('TAKE', 4.4, smooth([takes(0, -20, 4), takes(.35, 0, 8), takes(.7, 26, 40), takes(.95, 62, 62, head=(-8, 0, 0)), takes(1.08, 84, 60, head=(-12, 0, 0)), takes(1.16, 95, 4, head=(6, 0, 0)), takes(1.35, 106, 0, .3, (4, 0, 14)), takes(1.6, 118, 1, .4, (2, 0, -12)), takes(1.9, 142, 1, .4), takes(2.2, 176, 1, .4), takes(2.6, 236, 1, .4), takes(3, 306, 2, .4), takes(3.7, 436, 2, .4), takes(4.4, 570, 2, .4)]), ends=True)
MADE = [s]
