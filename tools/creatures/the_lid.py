"""The Lid, in the ground: a great shut eyelid of pale stone with lashes of root, as wide as a room. Something turns over under it while it's
shut, so nobody has to be told not to stand there. Then it opens on a wet dark eye."""
import math

from sculpt import *

STONE = hexes('4a4a52 62626c 7c7c86 9a9aa2 b5b4b8 cfccc9 e2dfd8')
ROOT = hexes('2c2019 443226 5a4231 75583f')
WET = hexes('07070b 0d0e15 151923 1f2632')
IRIS = hexes('2c4048 4b6870 74989c a5cccb')
WIDE = 20


def bow(x):
    """Where the lids meet: a line that sags towards whoever's in front."""
    return -9 + 9 * (min(1, abs(x) / WIDE)) ** 2


def back(z): return WIDE * max(0, 1 - (z / 13.5) ** 2) ** 0.6


def across(z): return back(z) if z >= 0 else WIDE * math.sqrt(max(0, (z + 9) / 9))


def make():
    g = Sculpt('TheLid', 'relic/the_lid', seed=66, note='Not for standing on.')

    F = 12

    def skin(p, by=0, over=False):
        # Creases that follow the edge of the lid, closer together near its fold.
        run = p.Z + by - bow(p.X)
        t = 3.0 + 1.0 * p.light + 0.8 * p.noise(p.X, p.Y, p.Z, 6) + p.r.uniform(-0.35, 0.35) - 0.03 * abs(p.X)
        if p.face == 'top' and (round(run) % 7 == 5 or round(run) == 17) and p.noise(p.X, 3, p.Z, 5) > -0.35: t -= 1.5
        if over: t += 0.1
        elif run < -0.4: t += 0.3
        elif run < 1.2: return pick(WET, 1.6 + p.r.uniform(-0.6, 0.6))
        elif run < 2.6: t += 0.9
        return pick(STONE, t)

    def above(p): return skin(p, F)
    def moving(p): return skin(p, 3, True)

    def rim(p):
        run = p.Z - bow(p.X)
        t = 2.4 + 0.9 * p.light + 1.0 * p.noise(p.X, p.Y, p.Z, 4) + p.r.uniform(-0.4, 0.4)
        if -1.4 < run < 0.6: return WET[2]
        if p.noise(p.X + 50, 0, p.Z, 3) > 0.5: return ROOT[1]
        return pick(STONE, t)

    def white(p):
        """What isn't white: black water, with a shine at the edges."""
        n = p.noise(p.X, 0, p.Z, 5)
        veins = abs(p.noise(p.X * 0.6, 9, p.Z, 4)) < 0.06 and abs(p.X) > 9
        return (92, 40, 46) if veins else pick(WET, 1.2 + n + (1.1 if abs(p.X) > 15 else 0))

    def iris(p):
        x, z = p.X, p.Z - 1.5
        d = math.hypot(x, z)
        if d > 8.4: return None
        if (x + 3.4) ** 2 + (z + 3.2) ** 2 < 2.6: return (236, 244, 242), True
        if d < 4.2: return WET[0]
        if d > 7.4: return IRIS[0]
        ray = math.sin(math.atan2(z, x) * 11) * 0.8
        return pick(IRIS, 1.6 + ray + (d - 5.5) * -0.35), 60

    g.part('body', None, (0, 24, 0))
    # Broken ground round it, with no straight edge.
    rows = []
    for z in range(-13, 16, 2):
        w = round(across(z + 1) if z >= -8 else 0) if False else round(23.5 * max(0, 1 - ((z + 0.5) / 15.5) ** 2) ** 0.6 + 0.7 * math.sin(z * 1.9))
        if w > 2: rows.append((-w, -0.5, z, 2 * w, 1, 2, rim))
    g.part('rim', 'body', (0, 0, 0), *rows)
    g.part('eye', 'body', (0, 0, 0), *[(-round(across(z + 1)), -0.75, z, 2 * round(across(z + 1)), 1, 2, white) for z in range(-8, 12, 2)])
    g.part('iris', 'eye', (0, -1.1, 0), (-9, 0, -8, 18, 0, 18, iris))
    # The lower lid, a roll of stone along the front.
    low = []
    for x in range(-20, 20, 4):
        z = bow(x + 2)
        low.append((x, -1.6, round(z * 2) / 2 - 2.5, 4, 2, 3, skin))
    g.part('lower', 'body', (0, 0, 0), *low)
    # The upper one, in three steps, hung from its fold at the back.
    up = []
    for z in range(-8, 12, 2):
        for h, less in ((0, 0), (1, 5), (2, 11)):
            w = round(across(z + 1)) - less
            if w > 1 and (h == 0 or -7 + h * 2 <= z <= 11 - h * 3): up.append((-w, -2 - h, z - F, 2 * w, 1, 2, above))
    g.part('upper', 'body', (0, 0, F), *up)
    g.part('fold', 'body', (0, 0, F), (-11, -2.6, -1, 22, 3, 2, above, {'grow': 0.12}), (-15, -2, -2.5, 4, 2, 2, above, {'grow': 0.17}), (11, -2, -2.5, 4, 2, 2, above, {'grow': 0.17}))
    # What's under it, looking about.
    g.part('bulge', 'upper', (0, -3.6, 3 - F), (-7, -.4, -3, 14, 1, 6, moving), (-5, -.45, -5, 10, 1, 10, moving), (-3.5, -.95, -3.5, 7, 1, 7, moving))
    g.part('lash', 'body', (0, -1.4, 0))
    for i, x in enumerate(AT):
        long = 5 + (i * 7 % 3) - abs(x) * 0.06
        n = round(long)
        g.part(f'lash_{i}', 'lash', (x, 0, bow(x) - 0.5), (-0.5, -0.6, -n, 1, 1, n, wood(ROOT, 'z')), (-0.5 + (0.4 if i % 2 else -0.4), -0.2, -n - 2, 1, 1, 2, wood(ROOT, 'z')), rot=(12, -x * 2.1, 0))
    moves(g)
    return g


LASHES = [f'lash_{i}' for i in range(10)]


AT = (-17, -13, -9, -5, -1.5, 2, 6, 10, 14, 17.5)


def stand(up):
    """The lashes on the rolled lid, all along its edge."""
    return {n: {'r': (-up - 8 * math.sin(i * 2.3), 0, 0), 'p': (0, 1.6, 8.6 - bow(x))} for i, (n, x) in enumerate(zip(LASHES, AT))}


def lie(): return {n: {'r': (0, 0, 0), 'p': (0, 0, 0)} for n in LASHES}


def twitch(up, seed=0): return {n: (-up * (0.7 + 0.5 * math.sin(i * 2.3 + seed)), 0, 0) for i, n in enumerate(LASHES)}


SHUT = {'upper': {'s': (1, 1, 1), 'r': (0, 0, 0)}, 'lower': {'p': (0, 0, 0)}, 'bulge': {'p': (0, 0, 0)}, 'iris': {'p': (0, 0, 0), 's': (1, 1, 1)}}
OPEN = {'upper': {'s': (1, 1.25, 0.16), 'r': (0, 0, 0)}, 'lower': {'p': (0, 0, -1)}, 'bulge': {'p': (0, -3, 0)}, 'iris': {'p': (0, 0, 0), 's': (1, 1, 1)}}


def also(a, **b): return {**a, **b}


def forms(at=0.0):
    """Up out of the ground, a shudder at a time."""
    return [(at, {'body': {'p': (0, -5.5, 0), 'r': (0, 0, 0)}}), (at + .3, {'body': {'p': (0, -4.2, 0), 'r': (1.5, 0, -1.5)}}), (at + .5, {'body': {'p': (0, -4.4, 0), 'r': (-1, 0, 1)}}), (at + .85, {'body': {'p': (0, -2, 0), 'r': (-1.5, 0, 1.5)}}),
            (at + 1.0, {'body': {'p': (0, -2.3, 0), 'r': (1, 0, -.5)}}), (at + 1.3, {'body': {'p': (0, .5, 0), 'r': (0, 0, 0)}}), (at + 1.5, {'body': {'p': (0, 0, 0), 'r': (0, 0, 0)}})]


def turns(at=0.0):
    """One look to each side, under the lid; and then it stops, as if it had heard something."""
    b = lambda x, y, z: {'bulge': {'p': (x, y, z)}}
    return [(at, SHUT), (at + .5, b(0, 0, 0)), (at + .8, b(-7, .4, -1)), (at + 1.5, also(b(-7.5, .2, -1), **twitch(0))), (at + 1.6, twitch(16)), (at + 1.72, twitch(0)), (at + 1.8, b(-6.5, .5, 0)), (at + 2.05, b(7, .5, 1)),
            (at + 2.9, also(b(7.5, .2, 1), **twitch(0, 2))), (at + 3.0, twitch(20, 2)), (at + 3.1, twitch(4, 2)), (at + 3.2, twitch(18, 2)), (at + 3.35, twitch(0)), (at + 3.5, b(1, .9, -2)), (at + 3.9, twitch(0)), (at + 4.0, twitch(14, 4)), (at + 4.1, twitch(2, 4)), (at + 4.2, twitch(16, 5)), (at + 4.35, twitch(0)), (at + 4.4, b(0, .7, -2)), (at + 5, SHUT)]


def opens(at=0.0):
    """It draws down first. Then all at once, and it looks at who did it; and it's gone."""
    look = lambda x, z, s: {'iris': {'p': (x, 0, z), 's': (s, 1, s)}}
    return [(at, SHUT), (at + .1, also(SHUT, upper={'s': (1, .55, 1), 'r': (0, 0, 0)}, bulge={'p': (0, 1.4, -2)}, **lie())), (at + .24, also(OPEN, upper={'s': (1, 1.5, .08), 'r': (0, 0, 0)}, iris={'p': (0, 1.4, 0), 's': (1.25, 1, 1.25)}, **stand(95))),
            (at + .36, also(OPEN, **stand(58))), (at + .5, look(0, 0, .8)), (at + .62, look(-4, -1.5, .8)), (at + .95, look(-4, -1.5, .85)), (at + 1.03, look(4.5, 0, .85)), (at + 1.35, also(OPEN, **look(4, 0, .85), **stand(66))),
            (at + 1.6, also(SHUT, body={'p': (0, 0, 0)}, **lie())), (at + 1.75, {'body': {'p': (0, .4, 0)}}), (at + 2.3, {'body': {'p': (0, -6.5, 0)}})]


def moves(g):
    g.move('SHUT', 5, turns(), loop=True)
    g.move('FORM', 1.5, forms(), ends=True)
    g.move('OPEN', 2.3, opens(), ends=True)


MADE = [make()]
