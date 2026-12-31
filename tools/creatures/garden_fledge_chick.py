"""A loft's chick: a ball of down on two flat feet, with stubs for wings, that hops because it can't yet walk or fly.

First-draft art by Opus: needs Astra review."""
from creatures.garden_fledge_common import *

T = 1 / 20  # one tick


def down(p):
    """Its down, and on the lower front of it, running a little way round each side, its breast."""
    out = {'down': grey(p)}
    if p.face != 'top' and p.Y > -4.7 and p.Z < -2 and not (p.face == 'bottom' and p.Z > -3): out['breast'] = grey(p)
    return out


def stub(p):
    """Rounded at its end, by a pixel at each corner."""
    far = p.x == (p.w - 1 if (p.face == 'front') == (p.box['side'] > 0) else 0)
    if p.face in ('front', 'back') and far and p.y in (0, p.h - 1): return None
    if p.face in ('left', 'right') and (p.face == 'left') == (p.box['side'] > 0) and p.y in (0, p.h - 1): return None
    return {'wings': grey(p, .84 if p.face in ('front', 'back') and (far or p.y == p.h - 1) else 1)}


# Each pair: where it grows (x, y, z on the body), and how it's held: turned up, and back.
STUBS = {1: ((4.6, -.9, -1.6), 4, 34), 2: ((3.8, -3, .4), -48, 28), 3: ((4.2, .7, 2.2), 22, 40)}


def make():
    g = Bird('FledgeChick', 'garden/fledge/garden_fledge_chick', seed=77, note='A chick of the loft, with every mark a chick may have. Whoever draws it hides those it has not.')
    g.part('bird', None, (0, 24, 0))
    for q, j in (('left', 1), ('right', -1)):
        g.part(f'foot_{q}', 'bird', (2.4 * j, -1, -1), (-1.5, 0, -3.4, 3, 1, 4, foot))
    g.part('body', 'bird', (0, -4.5, 0))
    # Broad boxes one through another, so that no corner of it is a whole corner.
    g.part('torso', 'body', (0, 3.5, 0), (-5.5, -6, -4, 11, 5, 8, down), (-4.5, -7, -4, 9, 7, 8, down), (-4.5, -6, -5, 9, 5, 10, down))
    g.part('head', 'body', (0, -1.5, -1))
    g.part('skull', 'head', (0, 0, 0), (-4.5, -6, -3, 9, 6, 6, tinted('down'), {'grow': .06}), (-3.5, -7, -3, 7, 7, 6, tinted('down'), {'grow': .06}), (-3.5, -6, -4, 7, 6, 8, tinted('down'), {'grow': .02}), (-1.5, -3.2, -6, 3, 2, 2.5, beak))
    for q, j in (('left', 1), ('right', -1)):
        # Wide apart, and round the corner, so that one can be seen from the front and from its side.
        g.part(f'eye_{q}', 'skull', (3.1 * j, -3, -3.15), (-1, -1.5, -1, 2, 3, 2, eye, {'side': j}))
        # Shut, they come out over its eyes. Open, they're inside its head.
        g.part(f'eyelid_{q}', 'skull', (2 * j, -3, -2), (-1, -1.5, -1, 2, 3, 2, tinted('down', .86), {'grow': .12}))
    for n, (at, up, back) in STUBS.items():
        g.part(f'wings{n}', 'body', (0, 0, 0))
        for q, j in (('left', 1), ('right', -1)):
            g.part(f'wings{n}_{q}', f'wings{n}', (at[0] * j, at[1], at[2]), (0 if j > 0 else -6, -2.5 if n < 3 else -2, -1, 6, 5 if n < 3 else 4, 2, stub, {'side': j}), rot=(0, -back * j, up * j))
    g.part('tail', 'body', (0, -.4, 4.6))
    crowns(g, 9, 7, -4)
    tails(g, .6, 0)
    moves(g)
    return g


SHUT = {f'eyelid_{q}': {'p': (1.12 * j, 0, -1.17)} for q, j in (('left', 1), ('right', -1))}
OPEN = {n: {'p': (0, 0, 0)} for n in SHUT}


def wings(up=0, back=0, late=None):
    """All the pairs at once, further up and further forward than they're held. late: another such turn for the second and third."""
    out = {}
    for n in STUBS:
        u, b = late if late and n > 1 else (up, back)
        for q, j in (('left', 1), ('right', -1)): out[f'wings{n}_{q}'] = (0, b * j, -u * j)
    return out


def blink(t):
    return [(t, OPEN), (t + 1.5, SHUT), (t + 3, SHUT), (t + 4.5, OPEN)]


def keyed(*keys):
    """Keys timed in ticks."""
    return [(t * T, pose) for t, pose in keys]


def held(a, b, pose):
    """The same at both ends of a while, with a key just inside each so that the curve between them lies flat."""
    return [(a, pose), (a + .5, pose), (b - .5, pose), (b, pose)]


def moves(g):
    still = {'skull': (0, 0, 0), 'head': (0, 0, 0), 'torso': {'s': (1, 1, 1)}, 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'bird': {'r': (0, 0, 0), 'p': (0, 0, 0)}}
    flat_ = wings()
    breath = lambda t: [(t, {'torso': {'s': (1, 1, 1)}, 'head': {'p': (0, 0, 0)}}), (t + 15, {'torso': {'s': (1.03, 1.05, 1.03)}, 'head': {'p': (0, .35, 0)}})]
    look = lambda x, y, z=0: {'head': {'r': (x, y, z)}}

    g.move('IDLE', 120 * T, keyed(*[k for i in range(4) for k in breath(30 * i)], (120, {'torso': {'s': (1, 1, 1)}, 'head': {'p': (0, 0, 0)}}),
        (0, look(0, 0)), (22, look(0, 0)), (26, look(-4, 34, 6)), *held(28, 44, look(-4, 32, 6)), (48, look(4, -26, -8)), *held(50, 68, look(4, -24, -8)), (73, look(0, 0)), (84, look(0, 0)), (89, look(12, 0, 14)), *held(91, 104, look(12, 0, 15)), (110, look(0, 0)), (120, look(0, 0)),
        *blink(24), *blink(46), *blink(96), (120, OPEN), (0, flat_), (68, flat_), (70, wings(24, 6)), (73, wings(-6)), (75, wings(18, 4)), (79, flat_), (120, flat_),
        *[(t, {**streaming(t * T, 3, 5)}) for t in range(0, 121, 10)]), loop=True)

    # Both feet at once.
    g.move('HOP', 8 * T, keyed((0, {'torso': {'s': (1, 1, 1)}, 'bird': {'p': (0, 0, 0)}}), (2, {'torso': {'s': (1.1, .84, 1.1)}, 'head': {'p': (0, -1.1, 0), 'r': (6, 0, 0)}, 'bird': {'p': (0, 0, 0)}, **wings(-14, late=(6, 0)), 'foot_left': (0, 0, 0), 'foot_right': (0, 0, 0)}),
        (4.5, {'torso': {'s': (.95, 1.08, .95)}, 'head': {'p': (0, .5, 0), 'r': (-6, 0, 0)}, 'bird': {'p': (0, 4, 0)}, 'foot_left': (32, 0, 0), 'foot_right': (32, 0, 0), **wings(42, 8)}),
        (7, {'torso': {'s': (1.08, .88, 1.08)}, 'head': {'p': (0, -.8, 0), 'r': (4, 0, 0)}, 'bird': {'p': (0, 0, 0)}, 'foot_left': (0, 0, 0), 'foot_right': (0, 0, 0), **wings(-8)}),
        (8, {**still, 'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **flat_})), loop=True)

    # On its rump: tipped right back, and its feet stuck out before it.
    rump = {'body': {'r': (-38, 0, 0), 'p': (0, 1, 1.5)}, 'torso': {'s': (1.3, .77, 1.12)}, 'head': {'p': (0, -1.4, 0), 'r': (24, 0, 0)}, 'bird': {'p': (0, 0, 0)},
            'foot_left': {'r': (-82, -16, 0), 'p': (.6, 2.2, -4.6)}, 'foot_right': {'r': (-82, 16, 0), 'p': (-.6, 2.2, -4.6)}, **wings(-16, -10, late=(26, -10))}
    up = {'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'torso': {'s': (1, 1, 1)}, 'head': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'foot_left': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'foot_right': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **flat_}
    air = {'torso': {'s': (.94, 1.1, .94)}, 'head': {'p': (0, .7, 0), 'r': (-16, 0, 0)}, 'foot_left': {'r': (40, 0, 0)}, 'foot_right': {'r': (40, 0, 0)}}
    g.move('FAIL_HOP', 58 * T, keyed((0, {**up, 'bird': {'p': (0, 0, 0)}}), (2, look(-22, 0)), (6.5, {'torso': {'s': (1.14, .75, 1.14)}, 'head': {'p': (0, -1.8, 0), 'r': (-24, 0, 0)}, **wings(-30, -12)}),
        (8, {'torso': {'s': (1.14, .75, 1.14)}, 'head': {'p': (0, -1.8, 0), 'r': (-24, 0, 0)}, 'bird': {'p': (0, 0, 0)}, **wings(-30, -12)}),
        (10, {**air, 'bird': {'p': (0, 5.5, 0)}, **wings(55, 10)}), (11, wings(-40)), (12, wings(55, 10)), (13, wings(-40)), (14, {**air, 'bird': {'p': (0, 10, 0)}, **wings(50, 10)}),
        (15, wings(-10)), (16, {**air, 'head': {'p': (0, .4, 0), 'r': (14, 0, 0)}, 'bird': {'p': (0, 10, 0)}, 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **wings(20)}),
        (19, {'bird': {'p': (0, 4, 0)}, 'body': {'r': (-26, 0, 0), 'p': (0, 0, .8)}, 'torso': {'s': (.98, 1.04, .98)}, **wings(60)}), *held(21, 35, rump),
        (40, {'body': {'r': (8, 0, 0), 'p': (0, 0, 0)}, 'torso': {'s': (.97, 1.05, .97)}, 'head': {'p': (0, .2, 0), 'r': (-4, 0, 0)}, 'foot_left': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'foot_right': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **wings(14)}), (45, up),
        (46, {'body': (0, 0, 6), 'head': {'r': (0, 0, -16)}, **wings(26)}), (47.5, {'body': (0, 0, -6), 'head': {'r': (0, 0, 16)}, **wings(4)}), (49, {'body': (0, 0, 4), 'head': {'r': (0, 0, -9)}, **wings(18)}), (50, {**up}),
        (52, look(-26, 0, 7)), *held(53, 57, look(-26, 0, 8)), (58, look(-26, 0, 8)), *blink(22), *blink(27)), ends=True)

    # From the lid coming off the egg to when its crown arrives: 84 to 190 of the hatching. Its wings and its tail are inside until they pop.
    small, gone, whole = (.7, .7, .7), (.01, .01, .01), (1, 1, 1)
    kinds = [f'wings{n}' for n in STUBS]
    low, peep = {'r': (0, 0, 0), 'p': (0, 1, 0), 's': small}, {'r': (0, 0, 0), 'p': (0, 4.4, 0), 's': small}
    pop = lambda t, parts: [(0, {n: {'s': gone} for n in parts}), (t - 2, {n: {'s': gone} for n in parts}), (t - 1.9, {n: {'s': gone} for n in parts}), (t, {n: {'s': (1.35, 1.35, 1.35)} for n in parts}), (t + 2, {n: {'s': (.9, .9, .9)} for n in parts}), (t + 4, {n: {'s': whole} for n in parts}), (106, {n: {'s': whole} for n in parts})]
    away, you = look(-6, 40, 5), look(-12, 0, 0)
    g.move('HATCH_LOOK', 106 * T, keyed((0, {'bird': low}), (2.4, {'bird': peep}), *held(3, 66, {'bird': peep}), (69, {'bird': {'p': (0, 0, 0), 's': (.82, .7, .82)}}), (71.5, {'bird': {'p': (0, 1.5, 0), 's': (1.15, 1.15, 1.15)}}), (74, {'bird': {'p': (0, 0, 0), 's': whole}}), (106, {'bird': {'p': (0, 0, 0), 's': whole}}),
        (0, {**SHUT, **look(8, 0)}), *held(3, 23, {**SHUT, **look(8, 0)}), (28, away), (25, SHUT), (27, OPEN), *held(29, 38, away), (40.5, look(-12, -6, 0)), (42, you), *held(43, 66, you), (74, look(-8, 0)), (106, look(0, 0)),
        *blink(55), *pop(77, kinds), *pop(83, ['tail']), (76, flat_), (77.5, wings(40)), (79, wings(-14)), (80.5, wings(26)), (83, flat_),
        (83, {'body': (0, 0, 0)}), (84.5, {'body': (0, 9, 0)}), (86, {'body': (0, -9, 0)}), (87.5, {'body': (0, 5, 0)}), (89, {'body': (0, 0, 0)})), ends=True)

    # What each crown does as it arrives. Begin them at 90 of HATCH_LOOK, which is when to stop hiding the crown.
    g.move('CROWN_HALO', 20 * T, keyed((0, {'halo': {'p': (0, 6, 0), 'r': (0, 0, 0)}}), (4, {'halo': {'p': (0, -1.4, 0)}}), (7, {'halo': {'p': (0, 1.6, 0)}}), (10, {'halo': {'p': (0, -.7, 0)}}), (13, {'halo': {'p': (0, .5, 0)}}), (16, {'halo': {'p': (0, 0, 0)}}),
        (0, look(0, 0)), (3, look(-20, 0)), (10, look(-18, 0)), (16, look(0, 0))))
    over = {'cap': {'p': (0, -3.4, -.4), 'r': (10, 0, 0)}}
    g.move('CROWN_CAP', 32 * T, keyed((0, {'cap': {'p': (0, 9, 0), 'r': (0, 0, 0)}}), (4, over), (5, {'head': {'p': (0, -1, 0), 'r': (12, 0, 0)}}), *held(6, 14, over), (7, look(4, 0)), (10, look(0, 14)), (13, look(0, -14)),
        (16, {'head': {'p': (0, 0, 0), 'r': (-26, 0, 0)}, **wings(70, 20)}), (17, {'cap': {'p': (0, .8, 0), 'r': (-8, 0, 0)}}), (20, {'cap': {'p': (0, 0, 0), 'r': (0, 0, 0)}, **wings(64, 20)}), (26, {**look(0, 0), **flat_})))
    slant, lifted = {'lid': {'p': (0, 0, 0), 'r': (0, 0, 0)}}, {'lid': {'p': (.3, 1.9, 0), 'r': (0, 0, 26)}}
    glare = {**look(9, 0), **wings(-10, -10)}
    g.move('CROWN_SHARD', 34 * T, keyed((0, {'shard': {'p': (0, 8, 0), 'r': (0, 0, 0)}, 'lid': {'p': (.3, -6.1, 0), 'r': (0, 0, 26)}}), (3.5, {**lifted, 'shard': {'p': (0, 0, 0)}, **look(8, 0, -10)}), (5, {'shard': {'p': (0, .5, 0)}}), (6, {'shard': {'p': (0, 0, 0)}, **lifted, **look(0, 0)}), (8, slant), *held(9, 28, {**slant, **glare}), (31, {**lifted, **look(-6, 0), **flat_}), (34, {**lifted, **look(0, 0)})), ends=True)
    # It comes down level, stays a moment, and slides off to where a crooked one hangs.
    level = {'crooked': {'p': (-4, .4, 0), 'r': (9, 0, 28)}}
    g.move('CROWN_CROOKED', 30 * T, keyed((0, {'crooked': {'p': (-4, 8, 0), 'r': (9, 0, 28)}}), (4, level), *held(5, 13, level), (3, look(-16, 0)), (12, look(-16, 0)), (17, {'crooked': {'p': (.8, -1.8, 0), 'r': (0, 0, -9)}, **look(0, 0, 6)}), (20, {'crooked': {'p': (-.2, .3, 0), 'r': (0, 0, 3)}, **look(-10, 22, 8)}), (23, {'crooked': {'p': (0, 0, 0), 'r': (0, 0, 0)}}), (30, look(0, 0))))

    # Past you first, and then at you, and then the lid lifts.
    g.move('GLARE', 54 * T, keyed((0, {**look(0, 0), **lifted}), (4, {**look(8, 38), **slant}), *held(5, 18, look(8, 38)), (22, look(8, 0)), *held(23, 42, {**look(9, 0), **slant}), (6, wings(-10, -10)), (42, wings(-10, -10)), (45, {**lifted, **wings(20)}), (47, look(-8, 0, 5)), (50, flat_), (54, {**look(0, 0), **lifted})), ends=True)
    g.move('HALO_SLIP', 34 * T, keyed((0, {'crooked': {'p': (0, 0, 0), 'r': (0, 0, 0)}, **look(0, 0)}), (6, {'crooked': {'p': (.9, -.5, 0), 'r': (0, 0, -5)}}), (10, {'crooked': {'p': (2, -1.6, 0), 'r': (0, 0, -11)}}), *held(11, 17, {'crooked': {'p': (2, -1.6, 0), 'r': (0, 0, -11)}}),
        (13, look(-8, 24, 0)), (17, {**look(-6, 24, -8), **wings()}), (20, {**look(-6, 10, 18), **wings(48, 10)}), (21, {'crooked': {'p': (-.8, 1.4, 0), 'r': (0, 0, 7)}}), (24, {'crooked': {'p': (.3, -.3, 0), 'r': (0, 0, -2)}, **wings()}), (27, {'crooked': {'p': (0, 0, 0), 'r': (0, 0, 0)}}), (28, look(0, 0))))

    # It opens its stubs as the grown one did, goes on opening them, and sits down hard.
    proud = {**wings(34, 30), **look(-14, 0), 'torso': {'s': (.96, 1.07, .96)}}
    g.move('COPY_TOPPLE', 52 * T, keyed((0, {**up, 'bird': {'p': (0, 0, 0)}}), (4, look(-6, 32)), (9, look(-6, 32)), (14, proud), *held(15, 21, proud), (23, {'body': {'r': (6, 0, 0), 'p': (0, 0, 0)}}), (25, {'body': {'r': (-10, 0, 0), 'p': (0, 0, 0)}, **wings(60, 10)}), (26.5, wings(10)), (28, {**wings(60, 10), 'body': {'r': (-24, 0, 0), 'p': (0, .8, .9)}, 'torso': {'s': (1, 1, 1)}, 'foot_left': {'r': (-30, 0, 0), 'p': (0, 1, -1.5)}, 'foot_right': {'r': (-30, 0, 0), 'p': (0, 1, -1.5)}}),
        *held(31, 52, rump), *blink(38)), ends=True)
    g.move('SLEEP', 80 * T, keyed(*[(t, {**SHUT, 'head': {'p': (0, -1.6 + (.3 if t == 40 else 0), 0), 'r': (12, 0, 0)}, 'torso': {'s': (1.05, .98, 1.05) if t != 40 else (1.08, 1.04, 1.08)}}) for t in (0, 40, 80)]), loop=True)
    g.move('BLINK', 5 * T, keyed(*blink(0), (5, OPEN)))


MADE = [make()]
