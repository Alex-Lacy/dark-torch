"""The Lift Ophan, nine blocks across and lying flat: a thin pale wheel with nothing in it but three long arms that hold up one eye. It's met from above by
someone falling fast, so its light and its flames run out round the rim from one bright end, and that is what shows from far off that it turns."""
import math

from sculpt import *

s = Sculpt('LiftOphan', 'chokmah/lift_ophan', seed=733, note='It holds up whoever falls through it.')
IVORY = hexes('4b4a50 77747a a5a19f cbc6ba e5e0d1 f6f3e7 fffdf5')
SHADE = hexes('2f3038 4b4a50 6d6a70 918d8d')
GOLD = hexes('4a3a22 7c6234 b3924f dcc486 f7ecc4')
# White and a cold pale blue, never green: green is the Pull Ophan's.
LIGHT = hexes('78808f a9b4c4 d6dfea f0f5fb ffffff')
IRIS = hexes('2b3a52 56779c 97bcdc dcedfa')
DEAD = hexes('25262c 3a3b42 55565c 75757a')
N, R = 12, 62.0
sin, cos, tau, pi = math.sin, math.cos, 2 * math.pi, math.pi


def bone(p):
    """Alabaster, worn round at its edges, with fine dark veins."""
    n = p.noise(p.X, p.Y, p.Z, 7)
    if abs(p.noise(p.X + 40, p.Y, p.Z, 9)) < .025: return pick(SHADE, 2.4 + n)
    t = 4.0 + 1.1 * n + .35 * p.noise(p.X, p.Y, p.Z, 1.5) + p.light * .8
    if p.edge: t -= .9 if p.face != 'top' else .5
    if p.face == 'bottom': t -= 1.2
    return pick(IVORY, t)


def limb(p):
    """The arms: smooth, darker toward each joint, with a long shadow between the cords of them."""
    u = p.y / max(1, p.h - 1) if p.face in ('top', 'bottom') else p.x / max(1, p.w - 1)
    t = 4.6 - 1.6 * abs(2 * u - 1) ** 3 + .7 * p.noise(p.X, p.Y, p.Z, 6) + p.light * .7
    if p.face == 'top' and p.w > 3 and p.x == int(2 + 1.2 * p.noise(0, 0, p.Z, 9)): t -= 1.1
    if p.face == 'bottom': t -= 1
    return pick(IVORY, t)


def rim(p):
    """The same, with a groove along the top for the light to lie in, and a gold line inside it."""
    if p.face == 'top':
        if p.y in (3, 4, 5): return pick(SHADE, 1.2 + .8 * p.noise(p.X, 0, p.Z, 3))
        if p.y in (2, 6): return pick(GOLD, 2.6 + 1.2 * p.noise(p.X, 0, p.Z, 3))
    if p.x in (0, p.w - 1) and p.face in ('top', 'back', 'front', 'bottom'): return pick(SHADE, 2)
    return bone(p)


def glow(much):
    """The light in the rim: whole at its bright end, then broken into beads."""
    def at(p):
        n = p.noise(p.X * 1.3, 0, p.Z, 2.2)
        if p.face in ('top', 'back', 'front', 'left', 'right') and n + .5 > much * 1.25: return None
        return pick(LIGHT, 1 + 3.2 * much + n), True
    return at


def thread(p):
    return pick(LIGHT, 2.6 + 1.2 * p.noise(p.X, 0, p.Z, 3)), True


def tongue(p):
    """A flame lying flat, combed back by the turning."""
    u, v = p.x / max(1, p.w - 1), p.y / max(1, p.h - 1)
    if p.face not in ('top', 'bottom'): return None
    # It leaves the rim at full width and runs out to a point behind.
    mid, half = .12 + .62 * u ** 1.5, .26 * (1 - u) ** .7 + .04
    if abs(v - mid) > half + .10 * p.noise(p.X, 0, p.Z, 2): return None
    return pick(LIGHT, 3.9 - 3.4 * u - 1.2 * abs(v - mid) / half), True


def pupil(living):
    def at(p):
        if p.face != 'top':
            return pick(IVORY if living else DEAD, (4 if living else 1.8) - .35 * p.y + .8 * p.noise(p.X, p.Y, p.Z, 3) + p.light)
        x, y = p.X + .5, p.Z + .5
        r, a = math.hypot(x, y), math.atan2(y, x)
        if not living:
            return pick(DEAD, .3 if r < 3.4 else 2.3 + .5 * sin(a * 9) if r < 6.4 else .6 if r < 7.3 else 1.6 + .8 * p.noise(p.X, 0, p.Z, 2))
        # A star reflected across the pupil, with a smaller glint opposite.
        if (x in (1.5, 2.5) and -4 <= y <= -1) or (y == -2.5 and 0 < x < 4):
            return LIGHT[4], True
        if x == -2.5 and y == 2.5: return LIGHT[3], True
        if (x / 2.4) ** 2 + (y / 5.1) ** 2 < 1: return (6, 13, 26)
        # Pool the light in the lower crescent. Short rays echo the twelve rim eyes.
        if r < 7:
            ray = cos(12 * a)
            if (x / 3.5) ** 2 + (y / 6.1) ** 2 < 1: return IRIS[3], True
            if r < 5.2 + .7 * ray + .18 * y:
                return ((100, 182, 219) if y < 1 else (161, 226, 244)), True
            return ((46, 83, 128) if y < 0 else IRIS[1]), True
        if r < 8: return (20, 37, 61)
        return LIGHT[3 if r < 9.4 else 2 if r < 10.6 else 1], True
    return at


def small(p):
    """An eye in the rim, which looks at whoever is inside the wheel."""
    if p.face != 'back': return pick(IVORY, 2)
    x = abs(p.x - (p.w - 1) / 2)
    # Dark lid above, reflected sky below the pupil.
    if x > 3 or x > 2 and p.y in (0, 3): return SHADE[0]
    if p.y == 0: return IRIS[0]
    if x < 1 and p.y < 3: return (6, 13, 26)
    if x < 1: return IRIS[3], True
    if x < 2: return IRIS[1 if p.y == 3 else 2], True
    return LIGHT[4], True


def lid(p):
    if p.face == 'back' and p.y == p.h - 1: return pick(SHADE, .6)
    if p.face == 'back' and p.y == 1: return pick(IVORY, 3)
    return pick(IVORY, 4.6 - .4 * p.y + p.light)


def cuff(p): return pick(GOLD, 2.6 + p.light * 1.4 + .8 * p.noise(p.X, p.Y, p.Z, 2))


s.part('ophan', None, (0, 12, 0))
s.part('wheel', 'ophan', (0, 0, 0))
MUCH = [1, .94, .88, .8, .7, .6, .5, .4, .3, .2, .1, 0]
for i in range(N):
    a = 360 * i / N
    odd = i % 2
    half = 18.4
    s.part(f'rim_{i}', 'wheel', (R * sin(math.radians(a)), 0, -R * cos(math.radians(a))),
           (-half, -2.5 if odd else -3, -4.5, 2 * half + .2, 5 if odd else 6, 9, rim, {'share': f'rim{i % 4}'}), rot=(0, -a, 0))
    if MUCH[i]:
        s.part(f'light_{i}', f'rim_{i}', (0, -2.55 if odd else -3.05, 0), (-half + 1, -.3, -(WIDE := 3.5 if MUCH[i] > .75 else 1.5), 2 * half - 2, 1, 2 * WIDE, glow(MUCH[i])))
    k = MUCH[i]
    if k > .25:
        w = round(14 + 14 * k)
        s.part(f'flame_{i}', f'rim_{i}', (-half + 6, .2 if odd else -.6, -4), (0, 0, -12, w, 1, 13, tongue, {'share': f'tongue{w}'}), rot=(0, 0, 0))
    s.part(f'eye_{i}', f'rim_{i}', (0, 0, 4.5), (-4, -2, -.7, 8, 4, 1, small, {'share': 'small'}))
    s.part(f'lid_{i}', f'rim_{i}', (0, -2, 4.6), (-4.5, -.1, -.5, 9, 4, 1, lid, {'share': 'lid'}))
    for j in (0, 1):
        s.part(f'mote_{i}_{j}', f'rim_{i}', ((-9, 8)[j], 0, 1), (-1, -1, -1, 2, 2, 2, lit(flat(LIGHT[3 + j])), {'share': f'mote{j}'}))

SHOULDER, BEND, WRIST = 20, -50, 30
for k in range(3):
    s.part(f'spoke_{k}', 'wheel', (0, 0, 0), rot=(0, 120 * k + 15, 0))
    s.part(f'arm_{k}', f'spoke_{k}', (0, 0, -58), (-3, -3, -4, 6, 6, 10, cuff), (-2.5, -2, 6, 5, 4, 24, limb), rot=(0, SHOULDER, 0))
    # Two bones in the lower arm, with daylight between them.
    s.part(f'fore_{k}', f'arm_{k}', (0, 0, 31), (-3, -2.5, -3, 6, 5, 6, bone), (-2.5, -1.5, 3, 2, 3, 14, limb), (1, -1, 3, 2, 2, 14, limb), (-3, -2, 14, 6, 4, 3, cuff), rot=(0, BEND, 0))
    # The light runs down the arms too, on top of the upper and between the bones of the lower, so that they show in the dark.
    s.part(f'cord_{k}', f'arm_{k}', (0, -2, 6), (-.5, -.4, 0, 1, 1, 22, thread, {'share': 'cord'}))
    s.part(f'marrow_{k}', f'fore_{k}', (0, 0, 3), (-.5, -1, 0, 1, 1, 12, thread, {'share': 'marrow'}))
    # The hands lie over the rim of the socket, with their fingers on the eye.
    s.part(f'hand_{k}', f'fore_{k}', (0, -1.5, 16), (-3.5, -1.5, -1, 7, 2, 6, limb), rot=(4, WRIST, 0))
    for f in range(4):
        n = (4, 5, 5, 4)[f]
        s.part(f'finger_{k}_{f}', f'hand_{k}', (-3 + f * 2, -.5, 4.5), (-.5, -.5, 0, 1, 1, n, limb), rot=(26, (-9, -3, 3, 9)[f] * 1.5, 0))
        s.part(f'tip_{k}_{f}', f'finger_{k}_{f}', (0, 0, n - .4), (-.5, -.5, 0, 1, 1, 4, limb), rot=(-44, 0, 0))
    s.part(f'thumb_{k}', f'hand_{k}', (3.5, 0, 1), (-.5, -.5, 0, 1, 1, 7, limb), rot=(8, 34, 0))

s.part('socket', 'wheel', (0, 5, 0), *[(x, -1, z, w, 3, d, cuff) for x, z, w, d in ((-9, -13, 18, 2), (-9, 11, 18, 2), (-13, -9, 2, 18), (11, -9, 2, 18), (-11, -11, 3, 3), (8, -11, 3, 3), (-11, 8, 3, 3), (8, 8, 3, 3))])
s.part('eye', 'ophan', (0, 5, 0), (-10, -5, -6, 20, 9, 12, pupil(False)), (-6, -5, -10, 12, 9, 20, pupil(False)), (-7, -4, -7, 14, 11, 14, pupil(False)))
s.part('gaze', 'eye', (0, 0, 0), (-9, -7, -6, 18, 7, 12, pupil(True)), (-6, -7, -9, 12, 7, 18, pupil(True)), (-8, -7.02, -8, 16, 7, 16, pupil(True)))

# ---- Movements ----
def turn(a): return {'r': (0, a, 0)}


def idle():
    keys = []
    for i in range(9):
        t, a = i, tau * i / 8
        d = {'ophan': {'p': (0, 1.5 * sin(a), 0), 'r': (1.6 * sin(a), 0, 1.6 * cos(a) - 1.6)}, 'eye': (3 * sin(a * 2), 0, 3 * sin(a))}
        for k in range(3):
            b = a * 2 + k * 2.1
            d[f'arm_{k}'] = (1.6 * (sin(b) - sin(k * 2.1)), 0, 0)
        for j in range(N):
            if MUCH[j] > .25: d[f'flame_{j}'] = (0, 5 * sin(a * 3 + j) - 5 * sin(j), 0)
        keys.append((t, d))
    return keys


s.move('IDLE', 8, idle(), loop=True)
s.moves[-1][3][('wheel', 'r')] = [(0.0, 0, 0, 0, 1), (8.0, 0, 360, 0, 1)]


def hold():
    """The arms sink and make a cradle, the wheel runs up to three turns in the time of one, and the hands let go of the eye and turn up, open, round whoever it's looking at, and every eye in the rim opens on whoever is in it."""
    keys, D = [], 15
    ease = lambda u: u * u * (3 - 2 * u)
    for i in range(25):
        t = i * .25
        k = ease(min(1, t / .75)) * ease(min(1, (6 - t) / .75))
        d = {'socket': {'p': (0, -14 * k, 0)}, 'eye': {'p': (0, -14 * k, 0)}, 'gaze': {'s': (1 + .16 * k,) * 3}}
        for a in range(3):
            tremble = 1.2 * sin(t * 9 + a * 2) * k
            d[f'arm_{a}'] = (-D * k + tremble, 0, 0)
            d[f'hand_{a}'] = ((D + 40) * k - tremble, 0, 0)
            for f in range(4): d[f'finger_{a}_{f}'] = (k * (6 * sin(t * 4 + f) + 12), (f - 1.5) * 7 * k, 0)
        for j in range(N):
            o = ease(max(0, min(1, (t - .25 - .05 * j) / .4))) * ease(max(0, min(1, (6 - t) / .6)))
            d[f'lid_{j}'] = {'s': (1, 1 - .9 * o, 1)}
            if MUCH[j] > .25: d[f'flame_{j}'] = {'r': (0, -7 * k + 4 * sin(t * 5 + j) * k, 0), 's': (1 + .35 * k, 1, 1 + .1 * k)}
        keys.append((t, d))
    return keys


s.move('HOLD', 6, hold())
tr = s.moves[-1][3]
tr[('wheel', 'r')] = [(t, 0, a, 0, 1) for t, a in [(0.0, 0), (.25, 14), (.5, 50), (.75, 104)] + [(.75 + .5 * i, 104 + (1336 - 104) * i / 9) for i in range(1, 10)] + [(5.5, 1390), (5.75, 1426), (6.0, 1440)]]
# Beads of light go up out of the rim, one after another, and each is back inside it before it's seen again.
for i in range(N):
    for j in (0, 1):
        ps, ss = [(0.0, 0, 0, 0, 1)], [(0.0, 1, 1, 1, 1)]
        t = .4 + ((i * 5 + j * 7) % 12) / 12 * 1.2
        while t + 1.2 < 5.9:
            ps += [(t, 0, 0, 0, 1), (t + 1.1, 0, 58, 0, 1), (t + 1.15, 0, 0, 0, 1)]
            ss += [(t, 1, 1, 1, 1), (t + .3, 1, 3.4, 1, 1), (t + 1.1, .05, 2, .05, 1), (t + 1.15, .05, .05, .05, 1), (t + 1.19, 1, 1, 1, 1)]
            t += 1.2
        tr[(f'mote_{i}_{j}', 'p')], tr[(f'mote_{i}_{j}', 's')] = ps, ss


def death():
    """The hub goes dark first. The hands let go of it, and with nothing to hold, the rim comes apart from its bright end to its dim one."""
    keys = {0: {}}
    at = lambda t: keys.setdefault(round(t, 3), {})
    at(.15)['gaze'] = {'s': (1.25, 1.25, 1.25)}
    at(.4)['gaze'] = {'s': (.01, .01, .01)}
    at(2)['gaze'] = {'s': (.01, .01, .01)}
    at(.45).update({'eye': {'p': (0, 0, 0)}, 'socket': {'p': (0, 0, 0)}})
    at(2).update({'eye': {'p': (0, -120, 0), 'r': (200, 0, 60)}, 'socket': {'p': (0, -96, 0), 'r': (70, 0, -40)}})
    for a in range(3):
        at(.4)[f'hand_{a}'] = (0, 0, 0)
        at(.7)[f'hand_{a}'] = (-38, 0, 0)
        at(2)[f'hand_{a}'] = (50, 0, 0)
        at(.5)[f'arm_{a}'] = {'r': (0, 0, 0)}
        at(.9)[f'arm_{a}'] = {'r': (14, 8, 0)}
        at(2)[f'arm_{a}'] = {'r': (-76, 20, 0), 'p': (0, -30, 0)}
        for n in ('cord', 'marrow'):
            at(.35)[f'{n}_{a}'] = {'s': (1, 1, 1)}
            at(.6)[f'{n}_{a}'] = {'s': (.01, .01, .01)}
            at(2)[f'{n}_{a}'] = {'s': (.01, .01, .01)}
        for f in range(4):
            at(.4)[f'finger_{a}_{f}'] = (0, 0, 0)
            at(.65)[f'finger_{a}_{f}'] = (-30, (f - 1.5) * 9, 0)
            at(2)[f'finger_{a}_{f}'] = (46, 0, 0)
    for i in range(N):
        t = .55 + .055 * i
        for n in ('light', 'flame'):
            if f'{n}_{i}' in s.parts:
                at(t - .15)[f'{n}_{i}'] = {'s': (1, 1, 1)}
                at(t + .15)[f'{n}_{i}'] = {'s': (.01, .01, .01)}
                at(2)[f'{n}_{i}'] = {'s': (.01, .01, .01)}
        g = math.radians(360 * i / N)
        far, fall, e = 20 + 9 * (i % 3), -70 - 16 * ((i * 5) % 4), 2 - t
        way = lambda q: {'p': (sin(g) * far * q, fall * q * q, -cos(g) * far * q), 'r': ((40 + 12 * (i % 4)) * q * (1 if i % 2 else -1), 30 * q, 24 * q * (1 if i % 3 else -1))}
        at(t)[f'rim_{i}'] = way(0)
        for q in (.33, .66, 1): at(t + e * q)[f'rim_{i}'] = way(q)
    keys.setdefault(1.7, {})['ophan'] = {'s': (1, 1, 1)}
    at(2)['ophan'] = {'s': (.05, .05, .05)}
    return sorted(keys.items())


s.move('DEATH', 2, death(), ends=True)
s.moves[-1][3][('wheel', 'r')] = [(0.0, 0, 0, 0), (.5, 0, 26, 0), (2.0, 0, 60, 0)]
MADE = [s]
