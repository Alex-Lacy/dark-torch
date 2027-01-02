"""Gevurah's own blaze and ghast. The blaze's rods have been forged into one sword, and its head is the pommel: it swings the whole of
itself. The ghast is a small chimney of burnt rock that the heat under the islands has filled and carried off, with a stone for a lid."""
import math

from sculpt import *

sin, cos, tau = math.sin, math.cos, 2 * math.pi
MADE = []
IRON = hexes('17110f 241a18 33251f 45332a 5c4536')
HOT = hexes('8a1a10 c8321a ef591c ff922c ffd364 fff2b4')
ROCK = hexes('1a1213 281b1b 38262400 4a302b'.replace('38262400', '382624') + ' 603c33')
RED = hexes('3a1614 521c1a 6e2620 883226 a03e2c')


def plate(p):
    """Black iron, in plain patches, lit from above."""
    t = 1.7 + .8 * p.light + .9 * p.noise(p.X, p.Y, p.Z, 4)
    if p.edge and p.face in ('front', 'left', 'right', 'back') and p.y == 0: t += 1
    return pick(IRON, t + p.r.uniform(-.25, .25))


# ==== The blaze ====
b = Sculpt('GevurahBlaze', 'gevurah/gevurah_blaze', seed=223, note='Its rods have been forged into one sword.')


def heat(p):
    """A blade straight from the coals: pale along its edges, darker up the middle, and blackening toward the hilt."""
    across = {'front': p.x, 'back': p.x}.get(p.face)
    far = p.Y - 6
    if across is None: return pick(HOT, 4.4 - max(0, 3 - far) * .9), True
    edge = min(across, p.w - 1 - across)
    t = (4 if edge == 0 else 2.2) + .4 * p.noise(p.X, p.Y, p.Z, 3) - max(0, 2 - far) * .9 + max(0, far - 12) * .25
    return pick(HOT, t), True


def rod(p):
    """One of the old rods, still hot at the upper end."""
    t = 1 - p.y / max(1, p.h - 1)
    return (pick(HOT, 1 + 3 * (t - .5) * 2), True) if t > .6 and p.face != 'bottom' else pick(IRON, 2 + p.light - t + p.r.uniform(-.3, .3))


b.part('body', None, (0, -4, 0))
b.part('head', 'body', (0, 0, 0), (-4, -4, -4, 8, 8, 8, plate), (-4.5, -4.5, -4.5, 9, 3, 9, plate), (-2, -6, -2, 4, 2, 4, plate))
# Two eyes under the brow, and a grate for a mouth with the fire behind it.
b.paint('head', 0, 'front', 0, 3, ['.oy..yo.', '.oo..oo.', '........', '.rorror.', '.r.rr.r.'], {'o': HOT[3], 'y': HOT[5], 'r': HOT[2]}, 'oyr')
b.part('sword', 'body', (0, 0, 0))
b.part('turned', 'sword', (0, 0, 0), (-1.5, 4, -1.5, 3, 3, 3, plate))
b.part('guard', 'turned', (0, 7, 0), (-7, -1, -1.5, 14, 2, 3, plate), (-8, 0, -1.5, 2, 4, 3, plate), (6, 0, -1.5, 2, 4, 3, plate))
b.part('blade', 'turned', (0, 8, 0), (-2.5, 0, -1, 5, 16, 2, heat), (-1.5, 16, -1, 3, 3, 2, heat), (-.5, 19, -1, 1, 2, 2, heat))
b.part('ring', 'body', (0, 0, 0))
for i in range(4):
    a = tau * (i + .5) / 4
    b.part(f'rod{i}', 'ring', (8 * sin(a), -6 - 1.5 * (i % 2), 8 * cos(a)), (-1, -3, -1, 2, 6, 2, rod), rot=(-8 * cos(a), 0, 8 * sin(a)))

IDLE = 4
bob = [(IDLE * i / 8, 0, .9 * sin(tau * i / 8), 0) for i in range(9)]
b.move('IDLE', IDLE, loops(IDLE, body__p=bob, sword=[(IDLE * i / 8, 5 * sin(tau * i / 8 - .9), 0, 4 * sin(tau * i / 4 - .5)) for i in range(9)],
    turned=[(IDLE * i / 8, 0, 9 * sin(tau * i / 8), 0) for i in range(9)], ring=[(IDLE * i / 8, 0, 45 * i, 0) for i in range(9)],
    **{f'rod{k}__p': [(IDLE * i / 8, 0, 1.3 * sin(tau * i / 8 + k * 1.57), 0) for i in range(9)] for k in range(4)}), loop=True)
M = 1.2
b.move('MOVE', M, loops(M, body__p=[(M * i / 8, 0, .8 * sin(tau * i / 8), -1) for i in range(9)], head=[(M * i / 4, 8, 0, 0) for i in range(5)],
    sword=[(M * i / 8, 34 + 6 * sin(tau * i / 8 - .8), 0, 4 * sin(tau * i / 8)) for i in range(9)], ring=[(M * i / 4, 12, 90 * i, 0) for i in range(5)]), loop=True)


def rods(k):
    """Drawn down against the head, as a fist closes."""
    return {f'rod{i}': {'p': (-k * 2.6 * (1 if sin(tau * (i + .5) / 4) > 0 else -1), -k * 5, k * 2.6 * (1 if cos(tau * (i + .5) / 4) > 0 else -1) * -1)} for i in range(4)}


# Up before it, edge turned to you, and back over the head, still going back when the cut comes. It throws all of itself after it.
T90 = {'turned': (0, 90, 0)}
b.move('WIND', 1.3, [
    (0, {'sword': (0, 0, 0), 'turned': (0, 0, 0), 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'head': (0, 0, 0), **rods(0)}),
    (.18, {'sword': (18, 0, 0), 'turned': (0, 10, 0), 'body': {'r': (4, 0, 0), 'p': (0, -2, 0)}, 'head': (8, 0, 0)}),
    (.55, {'sword': (-112, 0, 0), **T90, 'body': {'r': (-4, 0, 0), 'p': (0, 1, 2)}, 'head': (0, 0, 0), **rods(.7)}),
    (.8, {'sword': (-176, 0, 0), **T90, 'body': {'r': (-9, 0, 0), 'p': (0, 2.4, 4)}, 'head': (6, 0, 0), **rods(.9)}),
    (1.3, {'sword': (-208, 0, 0), **T90, 'body': {'r': (-15, 0, 0), 'p': (0, 3.6, 6.5)}, 'head': (13, 0, 0), **rods(1)})], ends=True)
b.move('STROKE', .9, [
    (.05, {'sword': (-120, 0, 0), **T90, 'body': {'r': (8, 0, 0), 'p': (0, 1, -3)}, 'head': (0, 0, 0)}),
    (.12, {'sword': (-44, 0, 0), **T90, 'body': {'r': (22, 0, 0), 'p': (0, -2, -9)}, 'head': (-14, 0, 0), **rods(1.1)}),
    (.2, {'sword': (-24, 0, 0), **T90, 'body': {'r': (24, 0, 0), 'p': (0, -3, -10)}, 'head': (-16, 0, 0)}),
    (.42, {'sword': (-27, 0, 0), 'turned': (0, 88, 0), 'body': {'r': (20, 0, 0), 'p': (0, -2.4, -8)}, 'head': (-12, 0, 0), **rods(.9)}),
    (.68, {'sword': (11, 0, 0), 'turned': (0, 20, 0), 'body': {'r': (2, 0, 0), 'p': (0, .6, -1)}, 'head': (0, 0, 0), **rods(0)}),
    (.8, {'sword': (-4, 0, 0), 'turned': (0, -5, 0)}), (.9, {'sword': (0, 0, 0), 'turned': (0, 0, 0), 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}})], begins='WIND')
# The blade goes out from the point up, and what's left is iron, and falls.
fall = {f'rod{i}': {'r': (70 * (-1) ** i, 0, 50 * (-1) ** (i // 2)), 'p': (0, -26, 0), 's': (.05, .05, .05)} for i in range(4)}
b.move('DEATH', 1.6, [
    (0, {'blade': {'s': (1, 1, 1)}, 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **{k: {'p': (0, 0, 0), 'r': (0, 0, 0), 's': (1, 1, 1)} for k in fall}}),
    (.18, {'body': {'r': (-14, 0, 8), 'p': (0, 2.5, 2)}, 'blade': {'s': (1.15, 1.06, 1.1)}}),
    (.7, {'blade': {'s': (.55, .35, .6)}, 'body': {'r': (4, 20, -6), 'p': (0, 1, 1)}, **{k: {'p': (0, 1, 0), 'r': (0, 0, 0), 's': (1, 1, 1)} for k in fall}}),
    (.9, {'blade': {'s': (.02, .02, .02)}}),
    (1.3, {'guard': {'r': (0, 0, 74), 'p': (-3, -9, 0), 's': (1, 1, 1)}, 'body': {'r': (70, 40, -20), 'p': (0, -14, 0), 's': (1, 1, 1)}, **fall}),
    (1.6, {'guard': {'r': (0, 0, 84), 'p': (-3, -9, 0), 's': (.05, .05, .05)}, 'body': {'r': (96, 50, -30), 'p': (0, -19, 0), 's': (.05, .05, .05)}})], ends=True)
MADE.append(b)

# ==== The ghast ====
g = Sculpt('GevurahGhast', 'gevurah/gevurah_ghast', seed=51, note='A chimney that came loose and went up.')
g.thin = .12


def burnt(p):
    """The red rock of the floor, burnt blacker the nearer it is to the top, in plain patches."""
    n = p.noise(p.X, p.Y * .6, p.Z, 6)
    up = max(0, min(1, (4 - p.Y) / 14)) 
    t = 2.2 + .9 * p.light + (.8 if n > .25 else -.7 if n < -.25 else 0)
    c, d = pick(RED, t), pick(ROCK, t - .6)
    return c if up < .3 + .25 * n else d if up > .62 + .25 * n else tuple((x + y) // 2 for x, y in zip(c, d))


glowing = lambda a: lambda p: (pick(HOT, a + p.r.uniform(-.6, .6)), True)
char = lambda p: pick(ROCK, 1.3 + .8 * p.light + (.8 if p.noise(p.X, p.Y, p.Z, 5) > .2 else 0))
soot = lambda p: pick(ROCK, .6 + p.light + p.r.uniform(-.3, .3))

g.part('body', None, (0, 13, 0))
g.part('head', 'body', (0, 0, 0), (-8, -2, -8, 16, 10, 16, burnt), (-6, -8, -6, 12, 6, 12, burnt))
g.part('chimney', 'head', (0, -8, 0), (-4, -5, -4, 8, 5, 2, char), (-4, -5, 2, 8, 5, 2, char), (-4, -5, -2, 2, 5, 4, char), (2, -5, -2, 2, 5, 4, char), (-2, -3, -2, 4, 3, 4, glowing(3.6)))
g.part('lid', 'chimney', (0, -5, 3), (-4.5, -2, -7.5, 9, 2, 9, lambda p: pick(ROCK, 2.9 + p.light + p.r.uniform(-.3, .3))), (-1.5, -3, -4.5, 3, 1, 3, soot), rot=(7, 0, 0))
for i in range(3): g.part(f'puff{i}', 'chimney', (0, -2, 0), (-1.5, -1.5, -1.5, 3, 3, 3, soot))
# Shut eyes that run with something hot, as a ghast's run with tears. They open to shoot.
K, L = IRON[0], HOT[3]
g.paint('head', 0, 'front', 1, 1, ['.kkk......kkk.', 'kkkkk....kkkkk', '.ooo......ooo.', '..o........o..', '..r........r..', '..r...........'], {'k': K, 'o': L, 'r': HOT[2]}, 'or')
# One crack up each side, from the heat.
C = {'a': HOT[1], 'b': HOT[2], 'c': HOT[3]}
g.paint('head', 0, 'left', 9, 1, ['..a', '..b', '.bb', '.c.', 'cc.', 'b..', 'b..', 'a..'], C, 'abc')
g.paint('head', 1, 'left', 8, 2, ['a..', 'b..', 'bb.', '.b.'], C, 'abc')
g.paint('head', 0, 'right', 4, 3, ['a...', 'bb..', '.cb.', '..b.', '..a.'], C, 'abc')
g.paint('head', 0, 'back', 6, 0, ['.b..', '.cb.', '..c.', '.cb.', '.b..', 'ba..', 'a...'], C, 'abc')
g.paint('head', 1, 'back', 4, 1, ['a...', 'b...', 'bb..', '.b..', '.bb.'], C, 'abc')
g.part('eyes', 'head', (0, 0, -8), *[(x, -1, -.3, 4, 3, 1, lambda p: (HOT[5] if 0 < p.x < 3 and p.y == 1 else HOT[3], True) if p.face == 'front' else K) for x in (-6.5, 2.5)])
g.part('mouth', 'head', (0, 5, -8), (-2.5, -2, -.4, 5, 4, 1, lambda p: (pick(HOT, 5 if 0 < p.x < 4 and 0 < p.y < 3 else 2), True) if p.face == 'front' else K))
g.paint('head', 0, 'front', 6, 7, ['kkkk'], {'k': K})
ROOTS = [(-5.5, -5, 5, 2), (-1, -6, 9, 2), (5, -5.5, 6, 3), (-6, 1, 10, 3), (0, 0, 14, 4), (6, .5, 5, 2), (-4, 6, 6, 2), (1, 6, 11, 3), (5.5, 5.5, 8, 2)]


def root(tip):
    def at(p):
        if tip and p.y >= p.h - 2: return pick(HOT, 1.4 + (p.y - p.h + 2) * 1.3), True
        return pick(ROCK, 1.9 + .7 * p.light - .1 * p.y + p.r.uniform(-.3, .3) + (.8 if p.noise(p.X, p.Y, p.Z, 3) > .3 else 0))
    return at


for i, (x, z, n, w) in enumerate(ROOTS):
    g.part(f'root{i}', 'body', (x, 8, z), (-w / 2, -1, -w / 2, w, n * .6 + 1, w, root(False)))
    v = max(1, w - 1)
    g.part(f'tip{i}', f'root{i}', (0, round(n * .6), 0), (-v / 2, 0, -v / 2, v, n * .5 + 1, v, root(n > 9)))
SHUT = {'eyes': {'s': (1, .02, .02)}, 'mouth': {'s': (.7, .02, .02)}}


def hang(t, much, lean=0, late=.9):
    """The roots, each a little after the last, and their tips after them."""
    p = {}
    for i, (x, z, *_) in enumerate(ROOTS):
        a = tau * t - late - .5 * i
        p[f'root{i}'] = (lean + much * sin(a), 0, much * .6 * cos(a))
        p[f'tip{i}'] = (lean * .7 + 1.5 * much * sin(a - .9), 0, much * .8 * cos(a - .9))
    return p


def smokes(t, high=15):
    """Three puffs, always one on its way."""
    p = {}
    for i in range(3):
        k = (t + i / 3) % 1
        s = max(.02, min(1, k * 4) * (1 - k) ** .6 * (.7 + .9 * k))
        p[f'puff{i}'] = {'p': (1.6 * sin(5 * k + i * 2), high * k, 2.5 * k), 's': (s,) * 3, 'r': (0, 90 * k, 0)}
    return p


def drift(name, seconds, much, lean, n=12, puffs=2):
    keys = []
    for i in range(n * puffs + 1):
        t = i / (n * puffs)
        keys.append((seconds * t, {'body': {'r': (lean + 2 * sin(tau * t), 0, 2.5 * sin(tau * t + 1)), 'p': (0, 1.1 * sin(tau * t), 0)}, 'lid': (-3 - 5 * abs(sin(tau * t * 3)) ** 3, 0, 2 * sin(tau * t * 3)),
            'head': {'s': (1 + .015 * sin(tau * t * 2), 1 - .02 * sin(tau * t * 2), 1 + .015 * sin(tau * t * 2))}, **(hang(t, much, -lean * .8) if i % 3 == 0 else {}), **smokes(t * puffs % 1 if i < n * puffs else 0), **SHUT}))
    g.move(name, seconds, keys, loop=True)


drift('IDLE', 6, 7, 0)
drift('MOVE', 3, 9, 13, puffs=1, n=18)
# It holds its breath: squatter and squatter, the lid going like a kettle's, and then out of the front of it, and out of the top.
WIND = 1.2
blow = {'SWELL': [], 'SPIT': []}
for i in range(46):
    t = i * .05
    if i >= 25: t -= .05
    swells = i < 25
    k = t / WIND if swells else 0
    after = max(0, t - WIND)
    if swells:
        sq, wide, tip, rise = 1 - .2 * k ** 1.3, 1 + .13 * k ** 1.3, -9 * k, 2 * k
        lid = {'r': (-(4 + 26 * k) * abs(sin(t * (9 + 13 * k))), 0, 7 * k * sin(t * 31)), 'p': (0, 1.6 * k * abs(sin(t * 23)), 0)}
        eyes, mouth = min(1, max(.02, t * 2.4)), max(.02, (k - .25) / .75) * .8
    else:
        d = math.exp(-3.6 * after)
        sq, wide = 1 + .26 * d * cos(after * 11), 1 - .15 * d * cos(after * 11)
        tip, rise = 15 * d * cos(after * 7), -3 * d * sin(after * 8)
        u = after / .55
        lid = {'r': (-360 * u, 0, 24 * sin(math.pi * u)), 'p': (0, 50 * u * (1 - u), 0)} if u < 1 else {'r': (-360 - 14 * math.exp(-9 * (after - .55)) * abs(sin((after - .55) * 24)), 0, 0), 'p': (0, 0, 0)}
        eyes, mouth = max(.02, 1 - max(0, after - .25) * 2.2), max(.02, 1.35 - after * 2.6)
    p = {'body': {'r': (tip, 0, 0), 'p': (0, rise, 4 * k - (0 if swells else 5 * math.exp(-4 * after) - 5 * math.exp(-14 * after)))}, 'head': {'s': (wide, sq, wide)}, 'lid': lid,
         'eyes': {'s': (1, eyes, max(.02, min(1, eyes * 3)))}, 'mouth': {'s': (.7 + .5 * mouth, mouth, max(.02, min(1, mouth * 3)))}}
    # Drawn up under it, and flung out behind.
    lift = 24 * k if swells else -34 * math.exp(-4 * after) * cos(after * 9)
    for j, (x, z, *_) in enumerate(ROOTS if i % 4 == 0 or i == 25 or i == 45 else ()):
        p[f'root{j}'] = (lift * (1 if z > 2 else -1 if z < -2 else .2), 0, lift * (-1 if x > 2 else 1 if x < -2 else 0))
        p[f'tip{j}'] = tuple(-1.3 * v for v in p[f'root{j}'])
    for j in range(3):
        u = (after - .06 * j) / .8
        s = .02 if u <= 0 or u >= 1 else (1.2 + 1.5 * u) * (1 - u) ** .5
        p[f'puff{j}'] = {'p': (2.4 * sin(2.1 * j + 3 * u) * max(0, u), 26 * max(0, min(1, u)) ** .7, 1), 's': (s,) * 3, 'r': (0, 120 * max(0, u), 0)}
    if swells: blow['SWELL'].append((t, p))
    else: blow['SPIT'].append((after, p))
g.move('SWELL', WIND, blow['SWELL'], ends=True)
g.move('SPIT', 1, blow['SPIT'], ends=True)
# The fire goes out of it, and it's a stone again. The lid goes its own way.
gone = lambda s: {f'puff{i}': {'s': (s,) * 3} for i in range(3)}
limp = lambda a: {f'{w}{i}': (a * (1 if i % 2 else -1) * (1 if w == 'root' else .8), 0, a * .5 * (1 if i % 3 else -1)) for i in range(9) for w in ('root', 'tip')}
g.move('DEATH', 2.4, [
    (0, {'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'lid': {'r': (0, 0, 0), 'p': (0, 0, 0), 's': (1, 1, 1)}, **SHUT, **gone(.02), **limp(0)}),
    (.15, {'body': {'r': (-12, 0, 6), 'p': (0, 2, 2)}, 'eyes': {'s': (1, 1, 1)}, 'mouth': {'s': (1, .9, 1)}}),
    (.5, {'lid': {'r': (-50, 0, 20), 'p': (0, 9, 0), 's': (1, 1, 1)}, 'eyes': {'s': (1, .8, 1)}, 'body': {'r': (10, 0, -10), 'p': (0, 1, 0)}, **limp(14)}),
    (1.0, {'lid': {'r': (-150, 0, 60), 'p': (9, 4, 6), 's': (1, 1, 1)}, 'eyes': {'s': (1, .02, .02)}, 'mouth': {'s': (.7, .02, .02)}, 'body': {'r': (60, 0, -24), 'p': (0, -3, 0)}, **limp(-20)}),
    (1.7, {'lid': {'r': (-260, 0, 100), 'p': (13, -14, 10), 's': (.02, .02, .02)}, 'body': {'r': (140, 0, -30), 'p': (0, -12, 0), 's': (1, 1, 1)}, **limp(26)}),
    (2.4, {'body': {'r': (186, 0, -24), 'p': (0, -24, 0), 's': (.3, .3, .3)}, **limp(10)})], ends=True)
MADE.append(g)
