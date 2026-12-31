"""The Stone Child: the youngest of the Weeping Mother's fourteen, got down off her block and gone with whoever brought them all home. Her
hair is in two short plaits, she keeps one hand shut, and there's moss on her where nobody brushed it off."""
import math

from sculpt import *

MARBLE = hexes('77777a 8e8d8f a7a5a3 c0bdb8 d9d5ce e9e5dc f6f2ea')
HAIR = hexes('6b6b70 7e7e82 939295 a7a5a3 bbb8b3 cdc9c2')
MOSS = hexes('4f5a42 667050 7e8265 979a78')


def make():
    g = Sculpt('StoneChild', 'binah/stone_child', seed=14, note='The youngest. She has decided to come with you.')
    face = stone(MARBLE, base=4.6, rough=0.25)
    plain = stone(MARBLE, base=4.2, rough=0.45)

    def dress(p):
        """Cut in long folds, that stay where they are over every side."""
        if p.face in ('top', 'bottom'): return plain(p)
        t = 4.3 + 0.5 * p.light + (-1.7 if p.round % 4 == 0 else 0.7 if p.round % 4 == 2 else 0) + p.r.uniform(-0.3, 0.3)
        if p.noise(p.X, p.Y, p.Z, 3) > 0.42 and p.y > p.h * 0.4: return pick(MOSS, 1.6 + p.r.uniform(-0.8, 0.8))
        return pick(MARBLE, t)

    def hair(p):
        return pick(HAIR, 2.6 + 0.9 * p.light + (-1.1 if (p.x + p.y // 3) % 3 == 0 else 0.3) + p.r.uniform(-0.3, 0.3))

    def plait(p):
        """Over and under."""
        if p.face in ('top', 'bottom'): return pick(HAIR, 2)
        return pick(HAIR, 3.2 if (p.x + p.y) % 2 == 0 else 1.9)

    ribbon = flat(MOSS[1])
    g.part('body', None, (0, 24, 0))
    g.part('hips', 'body', (0, -5, 0), (-3, -2, -2, 6, 4, 4, dress, {'grow': 0.1}))
    g.part('chest', 'hips', (0, -1.5, 0), (-2.5, -5, -1.5, 5, 5, 3, dress))
    # Large for the rest of her, as a small child's is.
    g.part('head', 'chest', (0, -5, 0), (-3.5, -6, -3.5, 7, 6, 7, face), (-3.5, -6.5, -3.5, 7, 3, 7, lambda p: hair(p) if p.face != 'bottom' and not (p.face == 'front' and p.y == 2 and 1 < p.x < 5) else None, {'grow': 0.3}), (-3.5, -4, 0.5, 7, 4, 3, lambda p: hair(p) if p.face != 'front' else None, {'grow': 0.28}))
    # Plain eyes, as a statue's are, and a mouth that's nearly a smile.
    g.paint('head', 0, 'front', 0, 3, ['.d...d.', '.d...d.', '..ss...'], {'d': (92, 92, 98), 's': (160, 155, 151)})
    g.both('plait', 'head', (3.6, -2.4, 1), (-0.6, 0, -1, 2, 4, 2, plait), (-0.6, 3.6, -1, 2, 1, 2, ribbon, {'grow': 0.12}), (-0.1, 4.4, -0.5, 1, 1, 1, plait), rot=(0, 0, -13))
    g.part('arm_left', 'chest', (2.5, -4.4, 0), (0, -0.5, -1, 2, 6, 2, plain), rot=(0, 0, -7))
    # Shut on something. She doesn't show it.
    g.part('arm_right', 'chest', (-2.5, -4.4, 0), (-2, -0.5, -1, 2, 5, 2, plain), (-2, 4, -1.5, 2, 2, 2, plain, {'grow': 0.3}), rot=(0, 0, 7))
    g.both('leg', 'hips', (1.5, 0.5, 0), (-1, 0, -1, 2, 5, 2, plain), (-1, 3.5, -1.6, 2, 1, 1, plain))
    moves(g)
    return g


def step(t, reach, up, lean):
    """How a child of four walks: rocking from foot to foot, and the plaits a little behind."""
    s, c, s2 = math.sin(2 * math.pi * t), math.cos(2 * math.pi * t), math.cos(4 * math.pi * t)
    late = math.sin(2 * math.pi * t - 0.9)
    return {'body': {'p': (0, up * (0.5 - 0.5 * s2), 0)}, 'hips': (lean, 5 * s, 4 * c), 'chest': (0, -8 * s, -3 * c), 'head': (-lean, 3 * s, 3 * c),
            'leg_left': (reach * s, 0, -4 * c), 'leg_right': (-reach * s, 0, -4 * c), 'arm_left': (-reach * 0.9 * s, 0, -8), 'arm_right': (reach * 0.55 * s, 0, 6),
            'plait_left': (12 * late, 0, -10 - 9 * s2), 'plait_right': (-12 * late, 0, 10 + 9 * s2)}


def moves(g):
    g.move('IDLE', 7, [(0, {'head': (0, 0, 0), 'hips': (0, 0, 0)}), (1.2, {'head': (-4, 14, 0), 'hips': (0, 6, 0), 'arm_left': (0, 0, -4)}), (2.4, {'head': (-6, 16, 4), 'hips': (0, 8, 0), 'leg_left': (0, 0, 0)}),
                       (3.1, {'leg_left': (-16, 0, 0), 'head': (16, 4, 0), 'plait_left': (-10, 0, 0), 'plait_right': (-10, 0, 0)}), (3.5, {'leg_left': (10, 0, 0)}), (3.9, {'leg_left': (-14, 0, 0), 'head': (18, 2, 0)}), (4.4, {'leg_left': (0, 0, 0)}),
                       (5.3, {'head': (-14, -12, -5), 'hips': (0, -8, 0), 'arm_left': (0, 0, 0), 'plait_left': (8, 0, 0), 'plait_right': (8, 0, 0)}), (7, {'head': (0, 0, 0), 'hips': (0, 0, 0), 'plait_left': (0, 0, 0), 'plait_right': (0, 0, 0)})], loop=True)
    g.move('MOVE', 0.7, [(0.7 * i / 12, step(i / 12, 30, 0.6, 4)) for i in range(13)], loop=True)
    g.move('RUN', 0.5, [(0.5 * i / 12, step(i / 12, 46, 1.7, 12)) for i in range(13)], loop=True)
    # On the ground, legs straight out before her, and she won't look at you.
    sit = {'hips': {'r': (0, 0, 0), 'p': (0, 0, 0)}, 'leg_left': (-86, -14, 0), 'leg_right': (-86, 14, 0), 'chest': (-3, 0, 0), 'head': (12, 24, 0), 'arm_left': (-40, 0, 4), 'arm_right': (-46, 0, -6)}
    g.move('SIT', 6, [(0, sit), (1.6, {'chest': (0, 0, 0), 'head': (16, 24, 0)}), (2.4, {'head': (12, -4, 0), 'leg_left': (-86, -8, 0)}), (2.9, {'leg_left': (-86, -20, 0)}), (3.3, {'head': (6, -14, 0), 'leg_left': (-86, -14, 0)}), (4.2, {'head': (6, -14, 0)}), (4.9, {'head': (14, 26, 0)}), (6, sit)], loop=True)
    # A tug at a sleeve, and then up on her toes with it held out in both hands, and there she stays until it's taken.
    out = {'arm_left': (-84, 16, 0), 'arm_right': (-84, -16, 0), 'chest': (-4, 0, 0), 'head': (-16, 0, 0), 'hips': (0, 0, 0)}
    g.move('GIVE', 1.8, [(0.3, {'arm_left': (-140, 0, 0), 'head': (-24, 10, 0), 'chest': (-4, 0, 0)}), (0.45, {'arm_left': (-112, 0, 0), 'chest': (2, 0, 0)}), (0.6, {'arm_left': (-140, 0, 0), 'chest': (-4, 0, 0)}), (0.75, {'arm_left': (-112, 0, 0), 'chest': (2, 0, 0)}),
                         (1.1, {'arm_left': (-30, 0, 0), 'arm_right': (-30, 0, 0), 'head': (24, 0, 0), 'chest': (10, 0, 0)}), (1.5, out), (1.8, out)], ends=True)
    g.move('HOLD', 3, [(0, out), (1.2, {**out, 'head': (-19, 6, 5), 'chest': (-6, 0, 0)}), (2.1, {**out, 'arm_left': (-92, 16, 0), 'arm_right': (-92, -16, 0)}), (3, out)], loop=True)
    # And when it is, she hops.
    g.move('GLAD', 0.9, [(0, out), (0.15, {'arm_left': (-20, 0, -30), 'arm_right': (-20, 0, 30), 'body': {'p': (0, 0, 0)}, 'chest': (10, 0, 0), 'head': (4, 0, 0)}), (0.35, {'body': {'p': (0, 3.5, 0)}, 'leg_left': (-30, 0, 0), 'leg_right': (20, 0, 0), 'arm_left': (-30, 0, -80), 'arm_right': (-30, 0, 80), 'plait_left': (0, 0, -60), 'plait_right': (0, 0, 60), 'head': (-14, 0, 0)}), (0.55, {'body': {'p': (0, 0, 0)}, 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0), 'plait_left': (0, 0, 10), 'plait_right': (0, 0, -10), 'chest': (8, 0, 0)}), (0.9, {n: (0, 0, 0) for n in ('arm_left', 'arm_right', 'chest', 'head', 'plait_left', 'plait_right')})])
    g.settle(stick=('SIT',), but=('MOVE', 'RUN', 'GLAD'))


MADE = [make()]
