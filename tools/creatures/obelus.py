"""The Obelus: a pair of dividers six blocks tall that doubts what it walks over. Opened flat, it is the sign it's named for."""
from sculpt import *

IRON = hexes('0b0c10 131519 1c1f25 292d34 3a3f47 525861 717983')
RUST = hexes('2a1712 41231a 5b3322 74452b')
BRASS = hexes('2b1d11 47311a 684922 8c6830 b18a44 d6b364 f1da96')
VERD = hexes('2c4038 3d5a4d 557463')
CLAY = hexes('3b2a22 523a2d 6d4e3c 896651 a37f68 bb987f')
INK = hexes('08090e 10131c 1b2030')

iron_, brass = iron(IRON, rust=RUST), metal(BRASS, stain=VERD)
nib = metal(BRASS, base=2)
wet = lambda s: INK[0] if s.y > s.h - 4 + (s.x % 2) else nib(s)

s = Sculpt('Obelus', 'hod/obelus', seed=71, note='A pair of dividers, with a small clay face in the hinge.')
# The hinge stands 82 up, with the legs a little apart.
HIGH, LEG, OPEN = 82, 84.5, 14
s.part('body', None, (0, 24 - HIGH, 0))
s.part('hinge', 'body', (0, 0, 0), (-7, -7, -4, 14, 14, 8, brass), (-8, -4, -3, 16, 8, 6, brass), (-4, -8, -3, 8, 16, 6, brass))
s.part('face', 'hinge', (0, 0, -4), (-5, -5, -2, 10, 10, 3, clay(CLAY)), (-1, -1, -3, 2, 3, 1, clay(CLAY)), (-4, -4, -3, 8, 1, 1, clay(CLAY, base=3)))
s.part('stem', 'hinge', (0, -8, 0), (-1, -7, -1, 2, 7, 2, iron_), (-3, -13, -3, 6, 6, 6, brass), (-2, -15, -2, 4, 2, 4, iron(IRON, worn=2)))
s.part('drop', 'hinge', (0, 7, 0), (-1, 0, -1, 2, 7, 2, iron_), (-3, 7, -3, 6, 6, 6, brass))
for side, k in (('left', 1), ('right', -1)):
    s.part(f'leg_{side}', 'body', (0, 0, 0), (-3.5 + k, 3, -2.5 + 0.5 * k, 7, 22, 5, iron_), (-4 + k, 25, -3 + 0.5 * k, 8, 3, 6, brass), rot=(0, 0, -OPEN * k))
    s.part(f'shin_{side}', f'leg_{side}', (k, 28, 0.5 * k), (-2.5, 0, -2, 5, 24, 4, iron_), (-3, 23, -2.5, 6, 3, 5, brass))
# The arc that says how far apart they are, and the screw that holds it.
s.part('arc', 'leg_left', (1, 18, 0), (-13, -1, -0.5, 13, 2, 1, brass), rot=(0, 0, 4))
s.part('arc_end', 'arc', (-13, 0, 0), (-12, -1, -0.5, 12, 2, 1, brass), rot=(0, 0, 18))
s.part('screw', 'leg_right', (-4.5, 18, 0), (-4, -1.5, -1.5, 4, 3, 3, brass), (-6, -2.5, -0.5, 2, 5, 1, iron(IRON, worn=2)))
s.part('needle', 'shin_left', (0, 26, 0), (-1.5, 0, -1.5, 3, 16, 3, iron(IRON, worn=2)))
s.part('needle_tip', 'needle', (0, 16, 0), (-0.5, 0, -0.5, 1, 15, 1, iron(IRON, base=5)))
s.part('nib_front', 'shin_right', (0, 26, -1), (-2, 0, -1, 4, 20, 1, wet), rot=(-2.5, 0, 0))
s.part('nib_back', 'shin_right', (0, 26, 1), (-2, 0, 0, 4, 20, 1, wet), rot=(2.5, 0, 0))
s.part('nib_tip', 'shin_right', (0, 46, 0), (-1, -1, -1, 2, 7, 2, flat(INK[0])), (-0.5, 6, -0.5, 1, 5, 1, flat(INK[1])))
s.part('nib_screw', 'shin_right', (0, 34, 0), (-3, -1, -1, 6, 2, 2, brass))

s.paint('face', 0, 'front', 0, 0, ['..........',
                                   '..hhhhhh..',
                                   '.h......h.',
                                   '.EEE..EEE.',
                                   '.Eoo..ooE.',
                                   '.EEE..EEE.',
                                   '..........',
                                   '...mmmm...',
                                   '..m....m..',
                                   '..........'], {'h': CLAY[5], '#': CLAY[1], 'E': CLAY[0], 'e': (206, 214, 222), 'o': (240, 246, 250), 'm': CLAY[0]}, 'eo')
for side in ('right', 'left'):
    s.paint('hinge', 0, side, 2, 5, ['.bb.', 'b##b', 'b##b', '.bb.'], {'b': BRASS[6], '#': BRASS[0]})
s.paint('hinge', 0, 'back', 4, 4, ['.bbbb.', 'b####b', 'b#bb#b', 'b#bb#b', 'b####b', '.bbbb.'], {'b': BRASS[5], '#': BRASS[0]})
# Marks scratched down the legs, where it has kept count.
for side in ('left', 'right'):
    for i, y in enumerate((3, 6, 9, 13, 16)):
        s.paint(f'leg_{side}', 0, 'front', 1, y, ['x' * (4 if i % 2 else 2)], {'x': IRON[6]})


def legs(a, b=None, lean=0, turn=0, face=0, tip=0, up=0):
    """Both legs at so many degrees from straight down, and the hinge wherever that puts it, if its points are on the ground."""
    b = a if b is None else b
    high = LEG * max(math.cos(math.radians(a - lean)), math.cos(math.radians(b + lean))) - LEG * math.cos(math.radians(OPEN)) + up
    return {'leg_left': (0, 0, OPEN - a), 'leg_right': (0, 0, b - OPEN), 'body': {'r': (tip, turn, lean), 'p': (0, high, 0)}, 'face': (face, 0, 0),
            'arc': (0, 0, (a + b) / 2 - OPEN), 'arc_end': (0, 0, (a + b) * 0.35 - OPEN * 0.7), 'hinge': (0, 0, 0)}


s.move('IDLE', 5, [(0, legs(14)), (1.2, {**legs(17, face=6), 'hinge': (0, 14, 0)}), (2.1, {**legs(15, lean=1.5), 'hinge': (0, 16, 0)}), (3.2, {**legs(12, face=-5), 'hinge': (0, -18, 3)}), (4.2, {**legs(14, lean=-1), 'hinge': (0, -8, 0)}), (5, legs(14))], loop=True)
# As dividers walk a chart: one point stays where it is, and the other swings right over.
s.move('MOVE', 1.6, [(0, legs(24)), (0.12, legs(20, lean=5, turn=8)), (0.4, legs(6, 30, lean=9, turn=90, up=1)), (0.68, legs(20, lean=5, turn=168)), (0.8, legs(25, turn=180)), (0.92, legs(20, lean=-5, turn=188)),
                     (1.2, legs(30, 6, lean=-9, turn=270, up=1)), (1.48, legs(20, lean=-5, turn=348)), (1.6, legs(24, turn=360))], loop=True)
# Low and quick, a line behind it.
s.move('RULE', 1.6, [(0, legs(64, tip=3)), (0.14, legs(58, lean=3, turn=6, tip=3)), (0.4, legs(46, 60, lean=9, turn=90, tip=3)), (0.66, legs(60, lean=2, turn=172)), (0.8, legs(66, turn=180, tip=-3)), (0.94, legs(58, lean=-3, turn=186, tip=-3)),
                     (1.2, legs(60, 46, lean=-9, turn=270, tip=-3)), (1.46, legs(60, lean=-2, turn=352)), (1.6, legs(64, turn=360, tip=3))], loop=True)
# It lifts a point, thinks, and stabs it down: that is where the line begins.
s.move('SET', 1.0, [(0.3, {**legs(10, 40, lean=-10, face=10), 'shin_right': (0, 0, -10)}), (0.5, {**legs(9, 46, lean=-13, face=14), 'shin_right': (0, 0, -16)}), (0.6, legs(22, 30, lean=6)), (0.72, legs(24, lean=1)), (0.8, legs(22))])
# Astride somebody, and lower, and lower.
s.move('DOUBT', 4.4, [(0.35, legs(18, face=12)), (0.7, legs(48, face=30)), (0.85, legs(55, face=26)), (1.6, {**legs(55.5, face=30, tip=2), 'hinge': (0, 0, 5)}), (2.4, {**legs(56.5, face=34, tip=-2), 'hinge': (0, 0, -7)}), (3.1, {**legs(58, face=38, tip=2), 'hinge': (0, 0, 9)}),
                      (3.4, legs(53, face=42, up=2)), (3.52, legs(63, face=30)), (3.8, legs(57, face=16)), (4.1, legs(30))])
# Flat out, a stroke with a point over it and a point under.
s.move('SPLITS', 3.0, [(0.25, legs(10)), (0.55, legs(80, up=10)), (0.7, legs(72)), (1.5, legs(73, lean=1)), (2.3, legs(72, lean=-1)), (2.6, legs(40))])
s.move('WIPE', 3.0, [(0.4, {**legs(14, 58, lean=-14, face=16), 'shin_right': (0, 0, -30)}), (0.8, {**legs(12, 64, lean=-15, face=26), 'shin_right': (0, 0, -52), 'hinge': (0, 0, -18)}), (1.1, {'shin_right': (0, 0, -44)}), (1.4, {'shin_right': (0, 0, -54)}), (1.7, {'shin_right': (0, 0, -44)}),
                     (2.0, {**legs(12, 62, lean=-15, face=22), 'shin_right': (0, 0, -54), 'hinge': (0, 0, -14)}), (2.35, {**legs(12, 44, lean=-10), 'shin_right': (0, 0, -10)}), (2.55, legs(15, 12, lean=2))])
# Struck in the hinge: it folds at both legs, and the face is on the floor.
s.move('REEL', 3.2, [(0.1, {**legs(30, lean=8), 'face': (-20, 0, 0)}), (0.3, legs(60, lean=-12)), (0.5, {**legs(82, up=-1), 'shin_left': (0, 0, -8), 'shin_right': (0, 0, 8), 'face': (20, 0, 0)}), (0.6, legs(76, up=4)), (0.72, {**legs(82, up=-1), 'face': (10, 0, 0)}),
                     (1.3, {**legs(81, up=-4, lean=2), 'hinge': (0, 0, 12)}), (1.9, {**legs(82, up=-4, lean=-2), 'hinge': (0, 0, -12)}), (2.4, {**legs(80), 'shin_left': (0, 0, 0), 'shin_right': (0, 0, 0)}), (2.75, legs(40)), (2.95, legs(9, up=2))])
s.move('DEATH', 3.4, [(0.2, legs(26, lean=6, face=-14)), (0.55, legs(8, lean=-8, face=10)), (0.95, legs(3, lean=5, up=2)), (1.3, legs(1.5, lean=-3)), (1.7, {**legs(1.5, lean=10), 'face': (14, 0, 0)}), (2.05, legs(1.5, lean=52)),
                      (2.25, {'body': {'r': (0, 0, 88), 'p': (0, -74, 0)}, 'leg_left': (0, 0, OPEN - 1), 'leg_right': (0, 0, 1 - OPEN)}), (2.4, {'body': {'r': (0, 0, 82), 'p': (0, -70, 0)}, 'leg_left': (0, 0, OPEN - 7)}), (2.58, {'body': {'r': (0, 0, 88), 'p': (0, -74, 0)}, 'leg_left': (0, 0, OPEN - 1)}),
                      (3.4, {'body': {'r': (0, 0, 88), 'p': (0, -74, 0)}, 'face': (24, 0, 0), 'leg_left': (0, 0, OPEN - 1), 'leg_right': (0, 0, 1 - OPEN), 'hinge': (0, 0, 0)})], ends=True)

s.settle()
MADE = [s]
