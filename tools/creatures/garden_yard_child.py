"""A yard child, sitting in the block she hasn't been cut out of yet. A STAND-IN for trying out how she moves: rough art, to be replaced
by the artist's own file under the same names (sculpt YardChild; parts block, leg_left, leg_right, horns; and the movements below)."""
from sculpt import *

STONE = hexes('6f6d69 85827c 9b9790 b0aca3 c4bfb5 d5d0c5 e2ddd2')
ROUGH = hexes('5f5d59 74716b 88847d 9b968e aca79d bab5aa')
HORN = hexes('4a443c 665d51 83786a a09482 b9ad99')


def make():
    g = Sculpt('YardChild', 'garden_yard/child', seed=71, note='A yard child: a stand-in for how she moves, until the real one is drawn.')
    plain = stone(STONE, base=4.0, rough=0.5)
    face = stone(STONE, base=4.4, rough=0.3)
    cap = stone(STONE, base=3.0, rough=0.4)
    rough = stone(ROUGH, base=2.8, rough=1.3, cracks=1.0)
    g.part('body', None, (0, 24, 0))
    g.part('block', 'body', (0, 0, 0), (-4, -8, -4, 8, 8, 8, rough))
    g.part('hips', 'body', (0, -5.5, 0), (-2.5, -2, -1.5, 5, 4, 3, plain, {'grow': 0.1}))
    g.part('chest', 'hips', (0, -1.5, 0), (-2.5, -5, -1.5, 5, 5, 3, plain))
    g.part('head', 'chest', (0, -5, 0), (-3.5, -6, -3.5, 7, 6, 7, face), (-3.5, -6.2, -3.5, 7, 2, 7, lambda p: cap(p) if p.face != 'bottom' else None, {'grow': 0.3}))
    # Two dents of a thumb, and no mouth yet.
    g.paint('head', 0, 'front', 1, 3, ['dd.dd', 'ss.ss'], {'d': (104, 101, 96), 's': (136, 132, 125)})
    g.both('arm', 'chest', (2.5, -4.4, 0), (0, -0.5, -1, 2, 5, 2, plain), (0, 3.4, -1, 2, 2, 2, plain, {'grow': 0.2}), rot=(0, 0, -9))
    g.both('leg', 'hips', (1.4, 0.5, 0), (-1, 0, -1, 2, 5, 2, plain), (-1, 3.5, -1.6, 2, 1, 1, plain))
    bone = horn(HORN, along='x', ring=2)
    curl = [(2.6, -6.4, -1.4, 3, 2, 2, bone), (4.4, -5.6, -1.6, 2, 3, 2, bone), (4.2, -3.6, -3.4, 2, 2, 3, bone)]
    g.part('horns', 'head', (0, 0, 0), *curl, *[(-x - w, y, z, w, h, d, m) for x, y, z, w, h, d, m in curl])
    moves(g)
    return g


def moves(g):
    g.move('IDLE', 5, [(0, {'head': (0, 0, 0), 'chest': (0, 0, 0)}), (1.3, {'head': (-3, 16, 0), 'chest': (1, 4, 0), 'arm_left': (0, 0, -4)}), (2.6, {'head': (4, 4, 3), 'chest': (-1, 0, 0), 'arm_right': (0, 0, 4)}), (3.8, {'head': (-2, -16, 0), 'chest': (1, -4, 0)}), (5, {'head': (0, 0, 0), 'chest': (0, 0, 0)})], loop=True)
    # The first fifth is the crouch and the last fifth the squash, on the ground; between them she's in the air, however long that is.
    g.move('HOP', 0.5, [(0, {'body': {'s': (1, 1, 1)}, 'arm_left': (0, 0, 0), 'arm_right': (0, 0, 0)}),
                        (0.08, {'body': {'s': (1.03, 0.84, 1.03)}, 'chest': (10, 0, 0), 'head': (-6, 0, 0), 'arm_left': (24, 0, -8), 'arm_right': (24, 0, 8), 'leg_left': (-10, 0, 0), 'leg_right': (-10, 0, 0)}),
                        (0.18, {'body': {'s': (0.97, 1.08, 0.97)}, 'chest': (4, 0, 0), 'head': (-10, 0, 0), 'arm_left': (-50, 0, -40), 'arm_right': (-50, 0, 40), 'leg_left': (14, 0, 0), 'leg_right': (14, 0, 0)}),
                        (0.32, {'body': {'s': (1, 1, 1)}, 'chest': (6, 0, 0), 'head': (2, 0, 0), 'arm_left': (-30, 0, -60), 'arm_right': (-30, 0, 60), 'leg_left': (-22, 0, 0), 'leg_right': (-22, 0, 0)}),
                        (0.42, {'body': {'s': (1.03, 0.82, 1.03)}, 'chest': (12, 0, 0), 'head': (4, 0, 0), 'arm_left': (6, 0, -14), 'arm_right': (6, 0, 14), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}),
                        (0.5, {'body': {'s': (1, 1, 1)}, 'chest': (0, 0, 0), 'head': (0, 0, 0), 'arm_left': (0, 0, 0), 'arm_right': (0, 0, 0)})])
    seat = {'hips': {'p': (0, -3, 0)}, 'leg_left': (-86, -8, 0), 'leg_right': (-86, 8, 0)}
    g.move('SIT', 4, [(0, {**seat, 'head': (4, 0, 0), 'arm_left': (-20, 0, -6), 'arm_right': (-20, 0, 6)}), (1.4, {'head': (0, 18, 0)}), (2.8, {'head': (2, -16, 0)}), (4, {**seat, 'head': (4, 0, 0)})], loop=True)
    back = {'hips': {'p': (0, -3, 0)}, 'leg_left': (-96, -10, 0), 'leg_right': (-96, 10, 0), 'chest': (-20, 0, 0), 'head': (12, 0, 0)}
    g.move('SLIDE', 0.6, [(0, {**back, 'arm_left': (-20, 0, -110), 'arm_right': (-20, 0, 110)}), (0.3, {'arm_left': (-20, 0, -130), 'arm_right': (-20, 0, 130), 'chest': (-23, 0, 0)}), (0.6, {**back, 'arm_left': (-20, 0, -110), 'arm_right': (-20, 0, 110)})], loop=True)
    # She goes up out of her block for the first half second, lands, and finds she's standing.
    g.move('FREE', 1.2, [(0, seat), (0.15, {'arm_left': (-10, 0, -20), 'arm_right': (-10, 0, 20)}), (0.3, {'hips': {'p': (0, 0, 0)}, 'arm_left': (-20, 0, -130), 'arm_right': (-20, 0, 130), 'leg_left': (20, 0, 0), 'leg_right': (20, 0, 0), 'head': (-12, 0, 0)}),
                         (0.5, {'body': {'s': (1, 1, 1)}, 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}), (0.6, {'body': {'s': (1.06, 0.78, 1.06)}, 'chest': (22, 0, 0), 'head': (10, 0, 0), 'arm_left': (-40, 0, -50), 'arm_right': (-40, 0, 50)}),
                         (0.8, {'body': {'s': (1, 1, 1)}, 'chest': (0, 0, 0), 'arm_left': (0, 0, -70), 'arm_right': (0, 0, 70)}), (0.95, {'head': (34, 0, 0), 'arm_left': (0, 0, -30), 'arm_right': (0, 0, 30)}), (1.2, {'head': (0, 0, 0), 'arm_left': (0, 0, 0), 'arm_right': (0, 0, 0)})])
    # The blow lands three tenths of a second in.
    g.move('BUTT', 0.6, [(0.16, {'body': {'p': (0, 0, 2), 's': (1.03, 0.86, 1.03)}, 'chest': (-12, 0, 0), 'head': (-14, 0, 0), 'arm_left': (30, 0, -10), 'arm_right': (30, 0, 10)}),
                         (0.3, {'body': {'p': (0, 7, -2.5), 's': (1, 1.05, 1)}, 'chest': (26, 0, 0), 'head': (34, 0, 0), 'arm_left': (50, 0, -20), 'arm_right': (50, 0, 20), 'leg_left': (24, 0, 0), 'leg_right': (24, 0, 0)}),
                         (0.45, {'body': {'p': (0, 0, 0), 's': (1.03, 0.88, 1.03)}, 'chest': (6, 0, 0), 'head': (0, 0, 0), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}), (0.6, {'body': {'s': (1, 1, 1)}, 'chest': (0, 0, 0)})])
    # Over like a skittle, a rock to each side, and up again. She's in the air for the first half second. (Lifted, so that lying down she's on the ground and not in it.)
    g.move('TUMBLE', 1.6, [(0, {'body': (0, 0, 0)}), (0.2, {'body': {'r': (-50, 0, 0), 'p': (0, 3, -4)}, 'arm_left': (0, 0, -120), 'arm_right': (0, 0, 120)}), (0.5, {'body': {'r': (-90, 0, 0), 'p': (0, 4, -8)}, 'head': (14, 0, 0)}),
                           (0.7, {'body': {'r': (-90, 0, 16), 'p': (0, 4.6, -8)}, 'leg_left': (-40, 0, 0), 'leg_right': (-10, 0, 0)}), (0.9, {'body': {'r': (-90, 0, -14), 'p': (0, 4.6, -8)}, 'leg_left': (-10, 0, 0), 'leg_right': (-40, 0, 0)}), (1.05, {'body': {'r': (-90, 0, 0), 'p': (0, 4, -8)}, 'arm_left': (0, 0, -60), 'arm_right': (0, 0, 60)}),
                           (1.3, {'body': {'r': (12, 0, 0), 'p': (0, 1, 0)}, 'head': (0, 0, 0), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}), (1.45, {'body': {'r': (-4, 0, 0), 'p': (0, 0, 0)}, 'head': (0, 0, 14)}), (1.6, {'body': (0, 0, 0), 'head': (0, 0, 0), 'arm_left': (0, 0, 0), 'arm_right': (0, 0, 0)})])
    g.move('GLAD', 0.9, [(0.15, {'body': {'p': (0, 0, 0), 's': (1.03, 0.86, 1.03)}, 'chest': (8, 0, 0)}), (0.35, {'body': {'p': (0, 4, 0), 's': (0.97, 1.05, 0.97)}, 'arm_left': (-20, 0, -120), 'arm_right': (-20, 0, 120), 'head': (-14, 0, 0), 'leg_left': (-24, 0, 0), 'leg_right': (18, 0, 0)}),
                         (0.55, {'body': {'p': (0, 0, 0), 's': (1.03, 0.88, 1.03)}, 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}), (0.7, {'body': {'s': (1, 1, 1)}, 'arm_left': (0, 0, -60), 'arm_right': (0, 0, 60)}), (0.9, {'arm_left': (0, 0, 0), 'arm_right': (0, 0, 0), 'head': (0, 0, 0), 'chest': (0, 0, 0)})])
    g.move('LOOK', 1.2, [(0.25, {'head': (6, 0, 22), 'chest': (8, 0, 0)}), (0.6, {'head': (6, 0, 22), 'chest': (8, 0, 0)}), (0.8, {'head': (6, 0, -18)}), (1.0, {'head': (4, 0, -18), 'chest': (6, 0, 0)}), (1.2, {'head': (0, 0, 0), 'chest': (0, 0, 0)})])


MADE = [make()]
