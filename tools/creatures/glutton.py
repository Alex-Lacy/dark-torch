"""The Glutton: a barn of a belly, a reed of a neck, and what it swallows burns all the way down. It begs."""
from sculpt import *

ASH = hexes('1d2024 2c3035 3f444a 565c63 70777e 8d949a a9afb3')
BELLY = hexes('45403d 5d5651 777069 90887f a9a096 bdb5a9')
VEIN = hexes('5b4a50 6d595c 7a6666')
CLOTH = hexes('15171c 20242b 2e333c 3e4550')
GUM = hexes('3a0f12 5e1b1d 85302b')
TOOTH = hexes('7d735c aa9d7f d0c5a5')
FIRE = [(150, 40, 10), (232, 106, 24), (255, 186, 70), (255, 240, 170)]

thin = skin(ASH, veins=VEIN[:2], rough=0.8)
full = skin(BELLY, veins=VEIN, rough=0.7)


def ribs(p):
    """Every rib shows."""
    c = thin(p)
    return ASH[1] if p.face != 'top' and int(p.y) % 4 == 3 and abs(p.x - p.w / 2) > 1 else c


def lump(p):
    """What's going down, burning."""
    return FIRE[3 if not p.edge and p.noise(p.X, p.Y, p.Z, 3) > -0.3 else 2 if p.noise(p.X, p.Y, p.Z, 2) > -0.2 else 1]


s = Sculpt('Glutton', 'chesed/glutton', seed=41, note='A barn of a belly and a reed of a neck.')
s.part('body', None, (0, 24, 0))
# As it is when it's full. The game makes it smaller for one that's empty.
s.part('belly', 'body', (0, -9, 4), *ball((0, -26, 0), 80, 62, 72, 7, full, 0.06), (-3, -20, -37, 6, 6, 1, flat(VEIN[0])))
s.part('rags', 'body', (0, -12, 4), (-35, -6, -30, 70, 12, 60, cloth(CLOTH, torn=5)), (-26, -8, -35, 52, 14, 70, cloth(CLOTH, torn=7)))
s.part('chest', 'body', (0, -65, 4), (-13, -14, -8, 26, 15, 16, ribs), (-9, -19, -6, 18, 5, 12, thin), (-17, -16, -5, 34, 5, 9, thin))
NECK = 6
parent = 'chest'
for i in range(NECK):
    s.part(f'neck_{i}', parent, (0, -17 if i == 0 else -10, -2 if i == 0 else 0), (-2, -22, -2, 4, 23, 4, thin), (-2.5, -11, -2.5, 5, 2, 5, thin), rot=(24 if i == 0 else 2, 0, 0))
    # A mouthful on its way, there only while it goes by.
    s.part(f'lump_{i}', f'neck_{i}', (0, -6, 0), (-6, -6, -6, 12, 12, 12, lit(lump)), (-7.5, -4, -4, 15, 8, 8, lit(lump)), (-4, -4, -7.5, 8, 8, 15, lit(lump)), (-4, -7.5, -4, 8, 15, 8, lit(lump)))
    parent = f'neck_{i}'
s.part('head', parent, (0, -10, 0), (-7, -11, -8, 14, 9, 14, thin), (-6, -13, -5, 12, 2, 10, thin), (-8, -4, -9, 16, 3, 12, thin), (-6, -2, -9, 12, 2, 1, flat(TOOTH[1])), (-5, -3, -7, 10, 2, 9, flat(GUM[1])), rot=(-34, 0, 0))
s.part('jaw', 'head', (0, -1, 2), (-7, 0, -10, 14, 4, 12, thin), (-6, -1.5, -10, 12, 2, 1, flat(TOOTH[0])), (-5, -0.5, -8, 10, 1, 9, flat(GUM[0])), (-5, 3, -8, 10, 3, 8, thin))
s.part('hair', 'head', (0, -12, 5), (-6, 0, 0, 12, 20, 1, cloth(hexes('17181c 24262b 34373d 494d54'), torn=9)), (-7, 0, -8, 1, 13, 8, cloth(hexes('17181c 24262b 34373d'), torn=6)), (6, 0, -8, 1, 13, 8, cloth(hexes('17181c 24262b 34373d'), torn=6)))
s.paint('head', 0, 'front', 0, 1, ['..............',
                                   '.bb........bb.',
                                   '..bbb....bbb..',
                                   '.kkkk....kkkk.',
                                   '.kwwk....kwwk.',
                                   '.kkwk....kwkk.',
                                   '..kk..kk..kk..'], {'b': ASH[5], 'k': (12, 11, 12), 'w': (232, 226, 206)})
for side, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{side}', 'chest', (17 * k, -13, 0), (-2, -2, -2, 4, 26, 4, thin), (-2.5, 22, -2.5, 5, 4, 5, thin), rot=(-34, 0, -30 * k))
    s.part(f'fore_{side}', f'arm_{side}', (0, 25, 0), (-1.5, 0, -1.5, 3, 24, 3, thin), rot=(-24, 0, 18 * k))
    s.part(f'hand_{side}', f'fore_{side}', (0, 24, 0), (-3, 0, -1.5, 6, 6, 3, thin), (-3, 6, -1, 1, 7, 1, thin), (-1, 6, -1, 1, 9, 1, thin), (1, 6, -1, 1, 8, 1, thin), (3, 1, -1, 1, 5, 1, thin))
    s.part(f'leg_{side}', 'body', (22 * k, -11, -10), (-3, 0, -3, 6, 11, 6, thin), (-4, 9, -9, 8, 2, 12, thin), rot=(0, -20 * k, 0))

NONE = {f'lump_{i}': {'s': (0.01, 0.01, 0.01)} for i in range(NECK)}


def neck(bend, side=0, long=0, first=0, turn=0):
    """bend: degrees from joint to joint. long: how far each joint is drawn out of the last, up to 11."""
    return {'neck_0': {'r': (first, turn, side), 'p': (0, long * 0.4, 0)}, **{f'neck_{i}': {'r': (bend, 0, side), 'p': (0, long, 0)} for i in range(1, NECK)}}


def arms(up, out=0, bend=0):
    return {'arm_left': (-up, 0, -out), 'arm_right': (-up, 0, out), 'fore_left': (-bend, 0, 0), 'fore_right': (-bend, 0, 0)}


sag = lambda x, y: {'belly': {'s': (x, y, x)}}
s.move('IDLE', 4, [(0, {**neck(0), **sag(1, 1), **NONE, 'jaw': (4, 0, 0)}), (1, {**neck(2, 3), **sag(1.015, 0.98), 'head': (0, 14, 0)}), (2, {**neck(0, 0, 1), **sag(1, 1), 'jaw': (12, 0, 0)}), (3, {**neck(-2, -3), **sag(1.015, 0.98), 'head': (0, -16, 0)}), (4, {**neck(0), **sag(1, 1), **NONE, 'jaw': (4, 0, 0), 'head': (0, 0, 0)})], loop=True)
s.move('MOVE', 1.8, [(0, {**NONE, 'body': (0, 0, -5), 'leg_left': (-30, 0, 0), 'leg_right': (30, 0, 0), **neck(0, 2), **sag(1.02, 0.97)}), (0.45, {'body': (0, 4, 0), **sag(0.99, 1.02)}), (0.9, {'body': (0, 0, 5), 'leg_left': (30, 0, 0), 'leg_right': (-30, 0, 0), **neck(0, -2), **sag(1.02, 0.97)}), (1.35, {'body': (0, -4, 0), **sag(0.99, 1.02)}), (1.8, {**NONE, 'body': (0, 0, -5), 'leg_left': (-30, 0, 0), 'leg_right': (30, 0, 0), **neck(0, 2), **sag(1.02, 0.97)})], loop=True)
# It asks. The neck comes out to a place in front of you and stops there with its mouth open.
s.move('PLEA', 3, [(0, NONE), (0.5, {**neck(6, 0, 4, 20), **arms(24, 4, 10), 'head': (-20, 0, 0)}), (0.9, {**neck(5, 0, 10, 34), **arms(46, 0, 16), 'head': (-44, 0, 0), 'jaw': (34, 0, 0)}), (1.4, {**neck(5, 1.5, 10.5, 34), 'head': (-46, 0, 10), 'jaw': (40, 0, 0), **arms(50, -4, 24)}), (2.0, {**neck(5, -1.5, 10, 34), 'head': (-44, 0, -10), 'jaw': (36, 0, 0), **arms(46, 0, 16)}), (2.6, {**neck(5, 0, 10.5, 34), 'head': (-48, 0, 0), 'jaw': (42, 0, 0)})])
s.move('UPWARD', 3, [(0, NONE), (0.5, {**neck(-2, 0, 4, -16), 'head': (0, 0, 0)}), (0.9, {**neck(-2.5, 0, 11, -20), 'head': (-34, 0, 0), 'jaw': (36, 0, 0), **arms(120, 10, 10)}), (1.6, {**neck(-2.5, 2, 11, -20), 'head': (-38, 0, 8), **arms(130, 14, 0)}), (2.3, {**neck(-2.5, -2, 11, -20), 'head': (-36, 0, -8)}), (2.6, {**neck(-2.5, 0, 11, -20)})])
s.move('NUZZLE', 1.7, [(0, NONE), (0.35, {**neck(16, 0, 5, 50), 'head': (-60, 0, 0)}), (0.75, {**neck(17, 0, 7, 62), 'head': (-76, 0, 0)}), (0.88, {**neck(6, 0, 9, 58), 'head': (-70, 0, 20), 'jaw': (10, 0, 0)}), (1.15, {**neck(2, 6, 7, 40), 'head': (-40, 0, 30)})])
s.move('SNATCH', 1.9, [(0, NONE), (0.3, {**neck(-6, 0, 3, -10), 'head': (24, 0, 0)}), (0.72, {**neck(-9, 0, 4, -20), 'head': (30, 0, 0), 'jaw': (10, 0, 0)}), (0.82, {**neck(11, 0, 11, 56), 'head': (-34, 0, 0), 'jaw': (44, 0, 0)}), (0.92, {**neck(11, 0, 11, 58), 'jaw': (-4, 0, 0)}), (1.2, {**neck(-3, 0, 6, 0), 'head': (-20, 0, 0)}), (1.5, {**neck(-3, 0, 3, -10), 'head': (-40, 0, 0)})])
# A block across, and burning. The neck has to let it by.
NOTHING, BIG = {'s': (0.01, 0.01, 0.01)}, {'s': (1, 1, 1)}
ks = [(0, {**NONE, **neck(-3, 0, 3, -10), 'head': (-50, 0, 0), 'jaw': (40, 0, 0)}), (0.2, {'jaw': (-4, 0, 0)})]
for j, i in enumerate(reversed(range(NECK))):
    t = 0.3 + j * 0.45
    ks.append((t, {f'lump_{i}': {'s': (0.5, 0.5, 0.5), 'p': (0, 7, 0)}, **neck(-3 + 2 * (j % 2), 4 if j % 2 else -4, 3, -8), 'head': (-50 + j * 8, 0, 6 if j % 2 else -6)}))
    ks.append((t + 0.22, {f'lump_{i}': {'s': (1, 1, 1), 'p': (0, 1, 0)}}))
    ks.append((t + 0.45, {f'lump_{i}': {'s': (0.5, 0.5, 0.5), 'p': (0, -5, 0)}}))
    ks.append((t + 0.47, {f'lump_{i}': {'s': (0.01, 0.01, 0.01), 'p': (0, -5, 0)}}))
    if t > 0.31: ks.append((t - 0.02, {f'lump_{i}': {'s': (0.01, 0.01, 0.01), 'p': (0, 7, 0)}}))
ks += [(3.1, {**sag(1.08, 0.95), **neck(0, 0, 0)}), (3.25, sag(0.98, 1.03)), (3.5, {**sag(1, 1), **NONE})]
ks[0][1].update(NONE)
s.move('SWALLOW', 3.5, sorted(ks, key=lambda k: k[0]))
s.move('THRASH', 1.9, [(0, NONE), (0.4, {**neck(2, -9, 2, 10, 0), 'chest': (0, 20, 0), 'head': (0, 0, -20)}), (0.86, {**neck(3, -16, 4, 24, 0), 'chest': (0, 34, 0), 'head': (0, 0, -34), 'jaw': (26, 0, 0), **arms(-10, 20)}), (0.96, {**neck(6, 0, 9, 50), 'chest': (0, 0, 0), 'head': (-10, 0, 0)}), (1.06, {**neck(3, 17, 9, 28, 0), 'chest': (0, -36, 0), 'head': (0, 0, 24)}), (1.3, {**neck(2, 20, 5, 16, 0), 'chest': (0, -44, 0)}), (1.55, {**neck(2, 6, 2, 4, 0), 'chest': (0, -10, 0), 'jaw': (0, 0, 0)})])
# Mouth up to the rain.
s.move('GAPE', 4, [(0, {**NONE, **neck(-5, 0, 5, -30), 'head': (-52, 0, 0), 'jaw': (56, 0, 0), **arms(70, 40, 30), **sag(1, 1)}), (1, {**neck(-5, 1.5, 5.5, -30), 'jaw': (50, 0, 0), **sag(1.04, 0.98)}), (2, {**neck(-5, 0, 5, -30), 'jaw': (58, 0, 0), **sag(1, 1)}), (3, {**neck(-5, -1.5, 5.5, -30), 'jaw': (50, 0, 0), **sag(1.04, 0.98)}), (4, {**NONE, **neck(-5, 0, 5, -30), 'head': (-52, 0, 0), 'jaw': (56, 0, 0), **arms(70, 40, 30), **sag(1, 1)})], loop=True)
s.move('FLOP', 4, [(0, NONE), (0.5, {'body': (-10, 0, 0), **neck(-4, 0, 0, -20), **arms(60, 30)}), (1.2, {'body': (-15, 0, 0), **neck(-8, 0, 2, -24), **arms(110, 40), 'jaw': (24, 0, 0)}), (1.4, {'body': (50, 0, 0), **neck(2, 0, 4, 4), **arms(120, 30), **sag(1.06, 0.9)}), (1.5, {'body': (56, 0, 0), **neck(6, 0, 6, 8), 'head': (-20, 0, 0), **sag(1.12, 0.84)}), (1.62, {'body': (52, 0, 0), **sag(0.98, 1.04)}), (1.8, {'body': (54, 0, 0), **neck(4, 2, 6, 10), **sag(1.02, 0.97), 'jaw': (10, 0, 0)}), (2.8, {'body': (53, 0, 0), **neck(4, -2, 6, 10), 'head': (-20, 0, 16)}), (3.4, {'body': (30, 0, 0), **neck(0, 0, 2, 0)}), (3.75, {'body': (-6, 0, 0)})])
s.move('ROLL', 3.4, [(0, NONE), (0.6, {'body': (0, 0, 16), **neck(0, 8, 0, 0), **arms(30, 40)}), (1.35, {'body': (0, 0, 24), **neck(3, 12, 0, 10), **arms(20, 60)}), (1.7, {'body': (0, 0, -100), **neck(10, 0, 0, 40), **arms(-10, -10)}), (2.1, {'body': (0, 0, -260), **neck(10, 0, 0, 40)}), (2.4, {'body': (0, 0, -350), **neck(2, 0, 0, 0)}), (2.6, {'body': (0, 0, -368), **neck(0, -8, 2)}), (2.85, {'body': (0, 0, -357), **neck(0, 4)}), (3.1, {'body': (0, 0, -360)})])
s.move('SOB', 2, [(0, NONE), (0.4, {**neck(9, 0, -1, 10), 'head': (30, 0, 0), **arms(56, -30, 70), **sag(1.05, 0.93)}), (0.65, {**neck(8, 0, 0, 8), 'head': (20, 0, 5)}), (0.9, {**neck(10, 0, -1, 12), 'head': (32, 0, -5)}), (1.15, {**neck(8, 0, 0, 8), 'head': (20, 0, 5)}), (1.4, {**neck(10, 0, -1, 12), 'head': (32, 0, -5)}), (1.7, {**neck(4, 0, 0, 4), 'head': (10, 0, 0)})])
s.move('DEATH', 4, [(0, NONE), (0.3, {**neck(-8, 0, 6, -20), 'head': (-40, 0, 0), 'jaw': (50, 0, 0), **arms(90, 40)}), (0.9, {**neck(-9, 4, 8, -22), **sag(1.08, 1.05)}), (1.3, {**neck(4, 10, 4, 10), 'head': (0, 0, 20), **sag(1.05, 0.8), **arms(10, 30)}), (2.0, {**neck(5, 6, 4, 30), 'head': (10, 0, 30), 'jaw': (20, 0, 0), **sag(1.12, 0.55), 'chest': {'r': (20, 0, 0), 'p': (0, -24, -6)}, 'rags': {'p': (0, -3, 0)}}),
                    (2.8, {**neck(4, 5, 5, 34), 'chest': {'r': (34, 0, 0), 'p': (0, -36, -14)}, **sag(1.2, 0.36), **arms(70, 30, 20)}), (4, {**NONE, **neck(4.5, 5, 5, 36), 'head': (10, 0, 36), 'jaw': (24, 0, 0), 'chest': {'r': (36, 0, 0), 'p': (0, -40, -14)}, **sag(1.24, 0.3), 'rags': {'p': (0, -5, 0)}, **arms(72, 30, 20)})], ends=True)
for name, *_, tracks in s.moves:
    if name != 'SWALLOW': tracks.update({(f'lump_{i}', 's'): [(0.0, 0.01, 0.01, 0.01)] for i in range(NECK)})
s.settle(but=('NUZZLE',), leave=())
MADE = [s]
