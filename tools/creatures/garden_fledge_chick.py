"""A loft's chick: a ball of down on two flat feet, with stubs for wings, that hops because it can't yet walk or fly.
First-draft art by Opus: needs Astra review."""
from creatures.garden_fledge_common import *

T = 1 / 20  # one tick


def down(p):
    """Its down, and on the lower front of it, running a little way round each side, its breast."""
    out = {'down': grey(p)}
    if p.face != 'top' and p.Y > -4.7 and p.Z < -2 and not (p.face == 'bottom' and p.Z > -3):
        out['breast'] = grey(p)
        out |= banded(p, -3.5)
    return out


def stub(p):
    """A darker trailing edge and two broad scallops at the tip."""
    outer = p.box.get('tip', False)
    edge = p.face == 'bottom' or p.face in ('front', 'back') and p.y == p.h - 1
    if outer and p.face in ('front', 'back'):
        edge |= abs(p.X) >= 6 and p.y != 1
    return {'wings': grey(p, .82 if edge else .94 if outer else 1)}


# Each pair: where it grows (x, y, z on the body), and how it's held: turned up, and back.
STUBS = {1: ((4.6, -1.5, -2), -4, 24), 2: ((4, -3.3, .4), -50, 14), 3: ((4.5, -.4, 1.9), 34, 34)}


def make():
    g = Bird('FledgeChick', 'garden/fledge/garden_fledge_chick', seed=77, note='A chick of the loft, with every mark a chick may have. Whoever draws it hides those it has not.')
    g.part('bird', None, (0, 24, 0))
    for q, j in (('left', 1), ('right', -1)):
        g.part(f'foot_{q}', 'bird', (2.2 * j, -1, -1.85), (-1.5, 0, -3.4, 3, 1, 4, foot))
    g.part('body', 'bird', (0, -4.5, 0))
    # Broad boxes one through another, so that no corner of it is a whole corner.
    g.part('torso', 'body', (0, 3.5, 0), (-5.5, -6, -4, 11, 5, 8, down), (-3.5, -7, -4, 7, 7, 8, down), (-4.5, -6, -5, 9, 5, 10, down), (-3.5, -5, -5.6, 7, 3, 3, down))
    g.part('head', 'body', (0, -1.5, -1.45))
    g.part('skull', 'head', (0, 0, 0), (-4.5, -6, -3, 9, 6, 6, tinted('down'), {'grow': .06}), (-3.5, -7, -3, 7, 7, 6, tinted('down'), {'grow': .06}), (-3.5, -6, -4, 7, 6, 8, tinted('down'), {'grow': .02}), (-5, -2.1, -3.35, 10, 3, 6, tinted('down')), (-1.5, -2.85, -6, 3, 2, 2, beak))
    for q, j in (('left', 1), ('right', -1)):
        # Wide apart, and round the corner, so that one can be seen from the front and from its side.
        g.part(f'eye_{q}', 'skull', (3.1 * j, -2.7, -3.36), (-1, -1.5, -1, 2, 3, 2, eye, {'side': j}),
               (-1 - .34 * j, -1.38, -.6, 2, 3, 2, eye_rim, {'grow': .33}))
        # Shut, they come out over its eyes. Open, they're inside its head.
        g.part(f'eyelid_{q}', 'skull', (2 * j, -2.7, -2.21), (-1, -1.5, -1, 2, 3, 2, closed, {'grow': .12}))
    for n, (at, up, back) in STUBS.items():
        g.part(f'wings{n}', 'body', (0, 0, 0))
        for q, j in (('left', 1), ('right', -1)):
            # Step the outer half down to three units so sky shows between pairs.
            height, out = (4, 6) if n == 3 else (5, 7)
            g.part(f'wings{n}_{q}', f'wings{n}', (at[0] * j, at[1], at[2]),
                   (0 if j > 0 else -4, -height / 2, -1, 4, height, 2, stub),
                   (3 if j > 0 else -out - 1, -1.5, -1, out - 2, 3, 2, stub, {'tip': True, 'grow': -.04}),
                   rot=(0, -back * j, up * j))
    # Carry the tail slightly to the left, clear of the wing in the reveal.
    g.part('tail', 'body', (0, -1.45, 4.65), rot=(6, 8, 0))
    crowns(g, 9, 7, -4)
    tails(g, .67, 0)
    moves(g)
    return g


SHUT = {f'eyelid_{q}': {'p': (1.12 * j, 0, -1.17)} for q, j in (('left', 1), ('right', -1))}
OPEN = {n: {'p': (0, 0, 0)} for n in SHUT}


def wings(up=0, back=0, late=None):
    """All the pairs at once, further up and further forward than they're held. late: another such turn for the second and third."""
    out = {}
    for n in STUBS:
        u, b = late if late and n > 1 else (up, back)
        if n == 3:
            # The lowest pair has little clearance and folds back on the downbeat.
            u, b = max(0, u), min(0, b)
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
    breath = lambda t: [(t, {'torso': {'s': (1, 1, 1)}, 'head': {'p': (0, 0, 0)}}), (t + 15, {'torso': {'s': (1.04, 1.08, 1.04)}, 'head': {'p': (0, .52, 0)}})]
    look = lambda x, y, z=0: {'head': {'r': (x, y, z)}}

    g.move('IDLE', 120 * T, keyed(*[k for i in range(4) for k in breath(30 * i)], (120, {'torso': {'s': (1, 1, 1)}, 'head': {'p': (0, 0, 0)}}),
        (0, look(0, 0)), (22, look(0, 0)), (26, look(-4, 34, 6)), *held(28, 44, look(-4, 32, 6)), (48, look(4, -26, -8)), *held(50, 68, look(4, -24, -8)), (73, look(0, 0)), (84, look(0, 0)), (89, look(14, 0, 23)), *held(91, 104, look(13, 0, 21)), (110, look(0, 0)), (120, look(0, 0)),
        *blink(24), *blink(46), *blink(99), (0, {'tail': (0, 0, 0)}), (66, {'tail': (0, 0, 0)}),
        (71, {'tail': (14, -12, 0)}), (75, {'tail': (6, 12, 0)}), (81, {'tail': (0, 0, 0)}), (120, OPEN), (0, flat_), (68, flat_), (70, wings(24, 6)), (73, wings(-6)), (75, wings(18, 4)), (79, flat_), (120, flat_),
        *[(t, {**streaming(t * T, 3, 5)}) for t in range(0, 121, 10)]), loop=True)

    # Both feet at once.
    g.move('HOP', 8 * T, keyed((0, {'torso': {'s': (1, 1, 1)}, 'bird': {'p': (0, 0, 0)}}), (2, {'torso': {'s': (1.1, .84, 1.1)}, 'head': {'p': (0, -1.1, 0), 'r': (6, 0, 0)}, 'bird': {'p': (0, 0, 0)}, **wings(-14, late=(6, 0)), 'foot_left': (0, 0, 0), 'foot_right': (0, 0, 0)}),
        (4.5, {'torso': {'s': (.95, 1.08, .95)}, 'head': {'p': (0, .5, 0), 'r': (-6, 0, 0)}, 'bird': {'p': (0, 4, 0)}, 'foot_left': (32, 0, 0), 'foot_right': (32, 0, 0), **wings(42, 8)}),
        (7, {'torso': {'s': (1.08, .88, 1.08)}, 'head': {'p': (0, -.8, 0), 'r': (4, 0, 0)}, 'bird': {'p': (0, 0, 0)}, 'foot_left': (0, 0, 0), 'foot_right': (0, 0, 0), **wings(-8)}),
        (8, {**still, 'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **flat_})), loop=True)

    # On its rump: tipped right back, and its feet stuck out before it.
    rump = {'tail': (38, 0, 0), 'body': {'r': (-38, 0, 0), 'p': (0, 1.34, 1.5)}, 'torso': {'s': (1.3, .77, 1.12)}, 'head': {'p': (0, -1.4, 0), 'r': (24, 0, 0)}, 'bird': {'p': (0, 0, 0)},
            'foot_left': {'r': (-96, -24, 0), 'p': (.6, 2.65, -5.1)}, 'foot_right': {'r': (-96, 24, 0), 'p': (-.6, 2.65, -5.1)}, **wings(15, 22, late=(20, 8))}
    up = {'tail': (0, 0, 0), 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'torso': {'s': (1, 1, 1)}, 'head': {'p': (0, 0, 0), 'r': (0, 0, 0)}, 'foot_left': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'foot_right': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **flat_}
    air = {'torso': {'s': (.94, 1.1, .94)}, 'head': {'p': (0, .7, 0), 'r': (-16, 0, 0)}, 'foot_left': {'r': (40, 0, 0)}, 'foot_right': {'r': (40, 0, 0)}}
    g.move('FAIL_HOP', 58 * T, keyed((0, {**up, 'bird': {'p': (0, 0, 0)}}), (2, look(-22, 0)),
        (7.9, {'bird': {'p': (0, 0, 0)}, 'foot_left': (0, 0, 0), 'foot_right': (0, 0, 0)}),
        (8, {'foot_left': (0, 0, 0), 'foot_right': (0, 0, 0)}), (6.5, {'torso': {'s': (1.14, .75, 1.14)}, 'head': {'p': (0, -1.8, 0), 'r': (-24, 0, 0)}, **wings(-30, -12)}),
        (8, {'torso': {'s': (1.14, .75, 1.14)}, 'head': {'p': (0, -1.8, 0), 'r': (-24, 0, 0)}, 'bird': {'p': (0, 0, 0)}, **wings(-30, -12)}),
        (10, {**air, 'bird': {'p': (0, 5.5, 0)}, **wings(55, 10)}), (11, wings(-40)), (12, wings(55, 10)), (13, wings(-40)), (14, {**air, 'bird': {'p': (0, 10, 0)}, **wings(50, 10)}),
        (15, wings(-10)), (16, {**air, 'head': {'p': (0, .4, 0), 'r': (26, 0, 8)}, 'foot_left': (-34, -16, 0), 'foot_right': (-34, 16, 0), 'bird': {'p': (0, 10, 0)}, 'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **wings(20)}),
        (19, {'tail': (23, 0, 0), 'bird': {'p': (0, 4, 0)}, 'body': {'r': (-26, 0, 0), 'p': (0, 0, .8)}, 'torso': {'s': (.98, 1.04, .98)}, **wings(68, 18)}),
        (21.1, {'bird': {'p': (0, 0, 0)}}), (21, {**rump, 'torso': {'s': (1.36, .66, 1.18)}, 'head': {'p': (0, -2, 0), 'r': (32, 0, 6)}}),
        *held(23, 35, rump),
        (40, {'tail': (-4, 0, 0), 'body': {'r': (8, 0, 0), 'p': (0, 0, 0)}, 'torso': {'s': (.97, 1.05, .97)}, 'head': {'p': (0, .2, 0), 'r': (-4, 0, 0)}, 'foot_left': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'foot_right': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **wings(14)}), (40.1, {'foot_left': up['foot_left'], 'foot_right': up['foot_right']}), (45, up),
        (46, {'body': (0, 0, 6), 'head': {'r': (0, 0, -16)}, **wings(26)}), (47.5, {'body': (0, 0, -6), 'head': {'r': (0, 0, 16)}, **wings(4)}), (49, {'body': (0, 0, 4), 'head': {'r': (0, 0, -9)}, **wings(18)}), (50, {**up}),
        (52, look(-26, 0, 7)), *held(53, 57, look(-26, 0, 8)), (58, look(-26, 0, 8)), *blink(20), *blink(28)), ends=True)

    # From the lid coming off the egg to when its crown arrives: 84 to 190 of the hatching. Its wings and its tail are inside until they pop.
    small, gone, whole = (.7, .7, .7), (.01, .01, .01), (1, 1, 1)
    kinds = [f'wings{n}' for n in STUBS]
    low, peep = {'r': (0, 0, 0), 'p': (0, 1, 0), 's': small}, {'r': (0, 0, 0), 'p': (0, 4.4, 0), 's': small}
    pop = lambda t, parts: [(0, {n: {'s': gone} for n in parts}), (t - 2, {n: {'s': gone} for n in parts}), (t - 1.9, {n: {'s': gone} for n in parts}), (t, {n: {'s': (1.35, 1.35, 1.35)} for n in parts}), (t + 2, {n: {'s': (.9, .9, .9)} for n in parts}), (t + 4, {n: {'s': whole} for n in parts}), (106, {n: {'s': whole} for n in parts})]
    away, you = look(-6, 40, 12), look(-12, 0, -5)
    g.move('HATCH_LOOK', 106 * T, keyed((0, {'bird': low}), (2.4, {'bird': peep}), *held(3, 66, {'bird': peep}), (69, {'bird': {'p': (0, 0, 0), 's': (.82, .7, .82)}}), (71.5, {'bird': {'p': (0, 1.5, 0), 's': (1.15, 1.15, 1.15)}}), (74, {'bird': {'p': (0, 0, 0), 's': whole}}), (106, {'bird': {'p': (0, 0, 0), 's': whole}}),
        (0, {**SHUT, **look(8, 0)}), *held(3, 23, {**SHUT, **look(8, 0)}), (28, away), (25, SHUT), (27, OPEN), *held(29, 38, away), (40.5, look(-12, -6, 0)), (42, you), *held(43, 66, you), (69, look(18, 0)), (72, look(-19, 0)), (75, look(-5, 0)),
        (78, look(9, -20, -10)), (83, look(6, 24, 12)), (89, look(0, 0)), (106, look(0, 0)),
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
    stare = {'head': {'p': (0, -.65, -1.15), 'r': (10, 0, 4)}, **slant, **wings(-12, -8)}
    g.move('GLARE', 54 * T, keyed(
        (0, {**look(0, 0), **lifted}), (4, {**look(6, 44), **slant}),
        *held(5, 18, {**slant, 'head': {'r': (6, 42, -5), 'p': (0, 0, 0)}}),
        (21, look(12, -8, 7)), *held(23, 42, stare),
        (45, {**lifted, 'head': {'r': (-14, 0, 14), 'p': (0, .8, 0)}, **wings(26, 8)}),
        (49, {**look(-8, 0, 12), **flat_}), (54, {'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}, **lifted})), ends=True)

    # Dip under the low rim, then shrug with just the left shoulder.
    slip = {'crooked': {'p': (2, -2, 0), 'r': (0, 0, -14)}}
    shrug = {**wings(-14, 0), 'wings1_left': (0, 22, -80)}
    g.move('HALO_SLIP', 34 * T, keyed(
        (0, {**look(0, 0), 'crooked': {'p': (0, 0, 0), 'r': (0, 0, 0)}}),
        (6, {'crooked': {'p': (.9, -.5, 0), 'r': (0, 0, -5)}}),
        *held(10, 17, slip), (12, look(-12, -18, 5)),
        (17, {'head': {'r': (-5, -12, 14), 'p': (0, -.8, 0)}, **flat_}),
        (20, {'head': {'r': (-12, 0, -18), 'p': (0, .8, 0)}, **shrug}),
        (22, {'crooked': {'p': (-2.8, 2, 0), 'r': (0, 0, 23)}, **shrug}),
        (25, {'head': {'r': (5, 0, 7), 'p': (0, 0, 0)}, **flat_}),
        (27, {'crooked': {'p': (.45, -.6, 0), 'r': (0, 0, -5)}}),
        (31, {**look(0, 0), 'crooked': {'p': (0, 0, 0), 'r': (0, 0, 0)}}), *blink(19)))

    # It opens its stubs as the grown one did, goes on opening them, and sits down hard.
    proud = {**wings(34, 30), **look(-14, 0), 'torso': {'s': (.96, 1.07, .96)}}
    g.move('COPY_TOPPLE', 52 * T, keyed((0, {**up, 'bird': {'p': (0, 0, 0)}}), (4, look(-6, 32)), (9, look(-6, 32)), (14, proud), *held(15, 21, proud), (23, {'body': {'r': (6, 0, 0), 'p': (0, 0, 0)}}), (25, {'body': {'r': (-10, 0, 0), 'p': (0, 0, 0)}, **wings(60, 10)}), (26.5, wings(10)), (28, {**wings(60, 10), 'body': {'r': (-24, 0, 0), 'p': (0, .8, .9)}, 'torso': {'s': (1, 1, 1)}, 'foot_left': {'r': (-30, 0, 0), 'p': (0, 1, -1.5)}, 'foot_right': {'r': (-30, 0, 0), 'p': (0, 1, -1.5)}}),
        *held(31, 52, rump), *blink(38)), ends=True)
    g.move('SLEEP', 80 * T, keyed(*[(t, {**SHUT, 'head': {'p': (0, -1.6 + (.3 if t == 40 else 0), 0), 'r': (12, 0, 0)}, 'torso': {'s': (1.05, .98, 1.05) if t != 40 else (1.08, 1.04, 1.08)}}) for t in (0, 40, 80)]), loop=True)
    g.move('BLINK', 5 * T, keyed(*blink(0), (5, OPEN)))


MADE = [make()]
