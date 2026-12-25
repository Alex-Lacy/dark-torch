"""The Two Who Call: satyrs that shout to each other down a dead street. Their horns stand straight up, so they're nobody else's shape."""
from sculpt import *

HORN = hexes('2a231c 453a2e 655743 87775c aa9a7a c9bb9b')
HOOF = hexes('0e0c0c 1b1716 2b2523 3d3531')
GOLD = [(120, 84, 20), (214, 160, 44), (250, 214, 104)]
TEETH = hexes('8d826a b8ac8e d8cfb2')


def satyr(name, file, seed, coat, hide, back):
    """back: how far the horns sweep back before they rise, for one brother, and how they turn at the tips for the other."""
    s = Sculpt(name, f'malkuth/{file}', seed=seed, note='One of the Two Who Call.')
    long_, short = fur(coat, shag=1.7, ragged=4), fur(coat, shag=1.2)
    bare = skin(hide, rough=0.8)
    s.part('body', None, (0, 24, 0))
    s.part('hips', 'body', (0, -21, 2), (-7.5, -5, -5, 15, 9, 10, short), (-8.5, 0, -6, 17, 8, 12, long_))
    s.part('torso', 'hips', (0, -4, 0), (-7, -9, -4, 14, 10, 8, bare), (-10, -21, -6, 20, 13, 12, bare), (-11, -23, -4, 22, 10, 11, long_), (-4, -20, -7, 8, 14, 2, long_), rot=(14, 0, 0))
    s.part('neck', 'torso', (0, -20, -2), (-4.5, -8, -4, 9, 10, 9, short), (-5.5, -7, -1, 11, 15, 9, long_), rot=(8, 0, 0))
    s.part('head', 'neck', (0, -7, -1), (-5, -7, -6, 10, 9, 10, short), (-3.5, -4, -13, 7, 6, 8, short), (-3, -5, -10, 6, 2, 6, short), (-2, -4, -13.4, 4, 2, 1, flat(HOOF[2])), (-5.5, -9, -4, 11, 3, 7, long_), rot=(-22, 0, 0))
    s.part('jaw', 'head', (0, 2, -3), (-3, 0, -9, 6, 2, 10, short), (-2.5, -1, -9, 5, 1, 1, flat(TEETH[1])), (-2, 2, -8, 4, 9, 3, fur(coat, shag=2, ragged=4)))
    s.paint('head', 0, 'front', 0, 2, ['oo......oo', 'gg......gg', '..........'], {'o': HOOF[0], 'g': GOLD[1]})
    for side, k in (('left', 1), ('right', -1)):
        s.part(f'eye_{side}', 'head', (4.6 * k, -3.5, -5), (-1, -1.5, -1.5, 2, 3, 3, flat(GOLD[1])))
        s.paint(f'eye_{side}', 0, side if k < 0 else 'left', 0, 1, ['###'], {'#': (12, 9, 8)})
        s.part(f'ear_{side}', 'head', (5 * k, -4, 0), (0 if k > 0 else -7, -1, -1.5, 7, 3, 2, short), rot=(0, 0, 14 * k))
        at, last = (3 * k, -8, -1), 'head'
        for i, (l, w, bend) in enumerate(((9, 3, (-20 - back, 0, 16)), (9, 3, (back * 0.7, 0, -8)), (9, 2, (back * 0.7, 0, -10 if back < 30 else 14)), (8, 1, (6, 0, -14 if back < 30 else 24)))):
            s.part(f'horn_{i}_{side}', last, at, (-w / 2, -l, -w / 2, w, l + 1, w, horn(HORN, ring=2)), rot=(bend[0], 0, bend[2] * k))
            at, last = (0, -l, 0), f'horn_{i}_{side}'
        s.part(f'arm_{side}', 'torso', (12 * k, -19, 0), (-3, -3, -3, 6, 15, 6, short), (-3.5, -4, -3.5, 7, 8, 7, long_), rot=(-8, 0, -8 * k))
        s.part(f'fore_{side}', f'arm_{side}', (0, 11, 0), (-2.5, 0, -2.5, 5, 12, 5, short), (-3, 5, -2, 6, 9, 5, long_), rot=(-22, 0, 0))
        s.part(f'hand_{side}', f'fore_{side}', (0, 12, 0), (-3, 0, -2, 6, 4, 4, flat(hide[1])), (-3, 4, -2, 2, 4, 2, flat(HOOF[2])), (-1, 4, -2.5, 2, 5, 2, flat(HOOF[2])), (1, 4, -2, 2, 4, 2, flat(HOOF[2])))
        s.part(f'thigh_{side}', 'hips', (5 * k, 2, 0), (-3.5, -2, -4, 7, 12, 8, long_), rot=(-32, 0, -4 * k))
        s.part(f'shank_{side}', f'thigh_{side}', (0, 9, 0), (-2.5, -1, -2.5, 5, 10, 5, long_), rot=(66, 0, 4 * k))
        s.part(f'hoof_{side}', f'shank_{side}', (0, 8, 0), (-2, -1, -2, 4, 8, 4, short), (-2.5, 6, -4, 2, 3, 6, flat(HOOF[1])), (0.5, 6, -4, 2, 3, 6, flat(HOOF[1])), rot=(-34, 0, 0))
    s.part('tail', 'hips', (0, -3, 5), (-2, -5, 0, 4, 6, 4, long_), rot=(-30, 0, 0))
    s.part('stone', 'hand_right', (0, 9, -3), (-7, -6, -7, 14, 13, 13, stone(hexes('2b2826 3d3936 524d48 69635c 827b72'), rough=1.3, cracks=0.5)))
    moves(s)
    return s


def arms(l, r=None, out=0, bend=0):
    r = l if r is None else r
    return {'arm_left': (-l, 0, -out), 'arm_right': (-r, 0, out), 'fore_left': (-bend, 0, 0), 'fore_right': (-bend, 0, 0)}


def legs(l, r=None, fold=0, y=0):
    """fold: how far he's squatted, 0 to 1."""
    r = l if r is None else r
    out = {'hips': {'p': (0, y, 0)}}
    for side, a in (('left', l), ('right', r)): out |= {f'thigh_{side}': (-a - 44 * fold, 0, 0), f'shank_{side}': (62 * fold + max(0, a) * 0.5, 0, 0), f'hoof_{side}': (a * 0.4 - 18 * fold, 0, 0)}
    return out


GONE = {'stone': {'s': (0.01, 0.01, 0.01)}}
ears = lambda a: {'ear_left': (0, 0, a), 'ear_right': (0, 0, -a)}


def moves(s):
    tall = {'torso': (-20, 0, 0), 'neck': (-6, 0, 0), 'head': (4, 0, 0)}
    # Nobody has answered him: he keeps low, and listens this way and that.
    low = {'torso': (26, 0, 0), 'neck': (-18, 0, 0), 'head': (-12, 0, 0), **arms(24, 24, 6, 14), **ears(-10)}
    s.move('IDLE', 5, [(0, low), (0.9, {**low, 'neck': (-18, 34, 0), 'head': (-12, 20, 8), 'ear_left': (0, 20, -30)}), (1.7, {'neck': (-18, 34, 0), 'torso': (28, 0, 0)}), (2.3, {**low, 'neck': (-18, -30, 0), 'head': (-12, -22, -8), 'ear_right': (0, -20, 30)}), (3.4, {'neck': (-18, -32, 0), 'torso': (25, 0, 0)}), (4.2, {'tail': (-24, 0, 0)}), (5, {**low, 'tail': (0, 0, 0)})], loop=True)
    # Heard: up to his whole height, with his chest open.
    s.move('HEARD', 4, [(0, {**tall, **arms(-10, -10, 34, 6), **ears(20)}), (1, {'torso': (-24, 0, 0), **arms(-14, -14, 40, 4)}), (2, {'torso': (-20, 0, 0), 'neck': (-6, 14, 0), **arms(-10, -10, 34, 6)}), (3, {'torso': (-24, 0, 0), **arms(-14, -14, 40, 4)}), (4, {**tall, **arms(-10, -10, 34, 6), **ears(20)})], loop=True)
    run = {'torso': (22, 0, 0), 'neck': (-14, 0, 0), 'head': (-6, 0, 0)}
    s.move('MOVE', 0.8, [(0, {**run, **legs(38, -34), **arms(-26, 34, 6, 30)}), (0.2, {**legs(4, 8, 0.25, 3), 'body': {'p': (0, 1, 0)}}), (0.4, {**run, **legs(-34, 38), **arms(34, -26, 6, 30)}), (0.6, {**legs(8, 4, 0.25, 3), 'body': {'p': (0, 1, 0)}}), (0.8, {**run, **legs(38, -34), **arms(-26, 34, 6, 30), 'body': {'p': (0, 0, 0)}})], loop=True)
    s.move('CRY', 2.2, [(0.35, {'torso': (16, 0, 0), 'neck': (18, 0, 0), 'head': (16, 0, 0), **arms(20, 20, 0, 30), **legs(0, 0, 0.35)}), (0.85, {'torso': (-28, 0, 0), 'neck': (-34, 0, 0), 'head': (-30, 0, 0), **arms(-30, -30, 30, 10), **legs(0)}), (1.0, {'torso': (-34, 0, 0), 'neck': (-40, 0, 0), 'head': (-34, 0, 0), 'jaw': (34, 0, 0), **arms(-40, -40, 44, 0), **ears(-20)}), *[(1.1 + i * 0.12, {'jaw': (26 if i % 2 else 36, 0, 0), 'head': (-34, 0, 3 if i % 2 else -3)}) for i in range(7)]])
    s.move('LONG_CRY', 4, [(0.4, {'torso': (18, 0, 0), 'neck': (18, 0, 0), 'head': (16, 0, 0), **arms(20, 20, 0, 30), **legs(0, 0, 0.35)}), (1.0, {'torso': (-14, 0, 0), 'neck': (-24, 0, 0), 'head': (-20, 0, 0), **arms(-20, -20, 40, 10), **legs(0)}), (1.9, {'torso': (-24, 0, 0), 'neck': (-30, 0, 0), 'head': (-26, 0, 0), **arms(-30, -30, 60, 0)}), (2.05, {'torso': (-10, 0, 0), 'neck': (-24, 0, 0), 'head': (-34, 0, 0), 'jaw': (40, 0, 0), **arms(80, 80, 40, 40)}), *[(2.2 + i * 0.14, {'jaw': (30 if i % 2 else 42, 0, 0), 'head': (-34, 0, 4 if i % 2 else -4)}) for i in range(9)]])
    # He goes up on his toes and hangs there, chin tucked, before he comes down with all of him behind it.
    for name, h, t0, t1 in (('BUTT', 1.0, 0.98, 1.1), ('SHORT_BUTT', 0.5, 0.68, 0.78)):
        s.move(name, t1 + 0.8, [(t0 * 0.35, {'torso': (20 * h, 0, 0), **legs(0, 0, 0.5 * h), **arms(-10, -10, 10, 10)}), (t0 * 0.75, {'torso': (-34 * h, 0, 0), 'neck': (24 * h, 0, 0), 'head': (24 * h, 0, 0), **legs(-14 * h, -14 * h), 'body': {'p': (0, 9 * h, 3)}, **arms(70 * h, 70 * h, 20, 60), **ears(-30)}), (t0, {'torso': (-38 * h, 0, 0), 'neck': (30 * h, 0, 0), 'head': (28 * h, 0, 0), 'body': {'p': (0, 11 * h, 4)}}),
                                  (t1, {'torso': (52, 0, 0), 'neck': (32, 0, 0), 'head': (46, 0, 0), **legs(30, -40, 0.1), 'body': {'p': (0, 0, -12)}, **arms(-40, -40, 20, 10)}), (t1 + 0.12, {'torso': (46, 0, 0), 'body': {'p': (0, 0, -10)}}), (t1 + 0.4, {'torso': (30, 0, 0), 'neck': (10, 0, 0), 'head': (10, 0, 0), **legs(10, -10)})])
    s.move('LEAP', 2.6, [(0.5, {'torso': (30, 0, 0), 'neck': (-24, 0, 0), 'head': (-10, 0, 0), **legs(0, 0, 0.8), **arms(-34, -34, 12, 10)}), (1.15, {'torso': (36, 0, 0), **legs(0, 0, 0.95), **arms(-44, -44, 14, 6)}), (1.25, {'torso': (4, 0, 0), 'neck': (-10, 0, 0), **legs(-30, -30), **arms(130, 130, 10, 10), 'body': {'p': (0, 6, 0)}}), (1.6, {'torso': (24, 0, 0), **legs(50, 40, 0.5), **arms(110, 110, 30, 30), 'body': {'p': (0, 14, 0)}}), (1.85, {'torso': (10, 0, 0), **legs(30, 30), 'body': {'p': (0, 6, 0)}}), (1.95, {'torso': (40, 0, 0), 'neck': (-20, 0, 0), **legs(0, 0, 0.95), **arms(40, 40, 24, 0), 'body': {'p': (0, 0, 0)}}), (2.2, {'torso': (30, 0, 0), **legs(0, 0, 0.6)})])
    # A piece of the street comes up in his hands.
    have = {'stone': {'s': (1, 1, 1)}}
    s.move('STONE', 2, [(0.3, {**legs(0, 0, 0.7), 'torso': (54, 0, 0), 'neck': (-26, 0, 0), **arms(20, 30, -14, 0)}), (0.42, {**have, 'torso': (48, 0, 0)}), (0.8, {**have, **legs(-6, 12), 'torso': (-20, 0, 0), 'neck': (-4, 0, 0), **arms(158, 158, -24, 36)}), (1.15, {**have, 'torso': (-30, 0, 0), **arms(170, 170, -24, 46)}), (1.27, {**have, 'torso': (30, 0, 0), 'neck': (-18, 0, 0), **arms(84, 84, -20, 0), **legs(20, -24)}), (1.29, GONE), (1.5, {'torso': (34, 0, 0), **arms(40, 40, -10, 0)})])
    s.move('LOB', 2, [(0.3, {**legs(0, 0, 0.7), 'torso': (54, 0, 0), 'neck': (-26, 0, 0), **arms(20, 30, -14, 0)}), (0.42, {**have, 'torso': (48, 0, 0)}), (0.8, {**have, **legs(-6, 12, 0.3), 'torso': (18, -30, 0), 'neck': (-40, 20, 0), **arms(20, -34, 6, 0)}), (1.15, {**have, 'torso': (20, -40, 0), **arms(30, -50, 8, 0)}), (1.28, {**have, 'torso': (-14, 20, 0), 'neck': (-24, 0, 0), **arms(0, 130, 8, 0), **legs(-10, -10)}), (1.3, GONE), (1.55, {'torso': (-10, 24, 0), **arms(-10, 160, 10, 0)})])
    s.move('CHOKED', 1.6, [(0.1, {'torso': (30, 0, 8), 'neck': (30, 0, 0), 'head': (30, 0, 10), 'jaw': (20, 0, 0), **arms(110, 110, -30, 80)}), (0.5, {'torso': (36, 0, -6), 'neck': (24, 0, 0), 'head': (24, 0, -8)}), (0.7, {'torso': (30, 0, 4)}), (0.9, {'torso': (38, 0, 0)}), (1.3, {'torso': (20, 0, 0), 'neck': (-4, 0, 0)})])
    s.move('DAZED', 2, [(0.15, {'torso': (-26, 0, 0), 'neck': (-30, 0, 0), 'head': (-20, 0, 0), 'body': {'p': (0, 0, 7)}, **legs(20, -10)}), (0.5, {'torso': (10, 0, 14), 'neck': (10, 0, 20), **arms(-10, 30, 30, 10)}), (0.95, {'torso': (14, 0, -14), 'neck': (14, 0, -22), **legs(-10, 20)}), (1.4, {'torso': (12, 0, 10), 'neck': (10, 0, 16)}), (1.7, {'neck': (-10, 0, -20), 'head': (0, 0, 24)}), (1.8, {'neck': (-10, 0, 20), 'head': (0, 0, -24)})])
    s.move('DEATH', 3.4, [(0.3, {'torso': (-26, 0, 6), 'neck': (-30, 0, 0), 'head': (-20, 0, 0), **arms(-20, -20, 40, 0)}), (0.8, {**legs(0, 0, 0.9), 'torso': (10, 0, 0), 'neck': (-34, 0, 0), 'head': (-34, 0, 0), 'jaw': (34, 0, 0), **arms(10, 10, 20, 0)}), (1.5, {'jaw': (30, 0, 0), 'neck': (-38, 0, 0), 'torso': (6, 0, 0), 'body': (0, 0, 0)}), (1.9, {'jaw': (0, 0, 0), 'neck': (10, 0, 0), 'head': (10, 0, 0)}), (2.4, {'body': (0, 0, 84), 'torso': (18, 0, 0), **arms(40, 60, -10, 20)}), (3.4, {**GONE, 'body': (0, 0, 88), **legs(0, 0, 0.7), 'torso': (20, 0, 0), 'neck': (0, 0, 14), 'head': (0, 0, 0), 'jaw': (14, 0, 0), **arms(40, 64, -10, 20)})], ends=True)
    for name, *_, tracks in s.moves:
        t = tracks.get(('stone', 's'))
        if name not in ('STONE', 'LOB'): tracks[('stone', 's')] = [(0.0, 0.01, 0.01, 0.01)]
        else: tracks[('stone', 's')] = [(0.0, 0.01, 0.01, 0.01), (0.41, 0.01, 0.01, 0.01), *t[1:-1], (2.0, 0.01, 0.01, 0.01)]
    s.settle(stick=('IDLE', 'HEARD', 'CRY', 'LONG_CRY', 'STONE', 'LOB', 'CHOKED', 'DAZED', 'DEATH'))


MADE = [satyr('CallerPale', 'caller_pale', 91, hexes('5a4f41 6d6150 82745f 978870 ac9c82 c4b598'), hexes('5a4438 7a6050 9a7d69 b69984'), 40),
        satyr('CallerDark', 'caller_dark', 92, hexes('0d0b0c 1a1617 2a2425 3c3434 524747 6b5e5c'), hexes('2f2626 463938 60504c 7a6862'), 14)]
