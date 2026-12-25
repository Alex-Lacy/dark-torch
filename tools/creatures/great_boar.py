"""The Great Boar's other movements: stuck in a stone, blown, dropping its head, rolling over and lying there, ploughing, and bringing down what flies.

Its body and its first eight movements aren't drawn here. This reads the body only to keep its feet on the ground."""
import re

from sculpt import *


class Boar(Sculpt):
    def __init__(self):
        super().__init__('GreatBoar', 'netzach/great_boar')
        text = (JAVA / 'GreatBoarModel.java').read_text()
        n = lambda s: [float(v.strip().rstrip('F')) for v in s.split(',')]
        for parent, name, boxes, pose in re.findall(r'(\w+)\.addOrReplaceChild\("(\w+)",\s*CubeListBuilder\.create\(\)(.*?),\s*PartPose\.offsetAndRotation\((.*?)\)\);', text, re.S):
            p = n(pose)
            self.part(name, None if parent == 'root' else parent, tuple(p[:3]), *((*n(b), None) for b in re.findall(r'\.addBox\((.*?)\)', boxes)), rot=tuple(math.degrees(v) for v in p[3:]))

    def write(self, file):
        self.file, was, self.name = file, self.name, 'GreatBoarFight'
        (JAVA / 'GreatBoarFightAnimations.java').write_text(self.animations())
        self.name = was
        print(f'GreatBoar: {len(self.moves)} more movements')

    def other_way(self, name, new):
        """The same movement over the other side."""
        swap = lambda p: p.replace('left', 'RIGHT').replace('right', 'left').replace('RIGHT', 'right')
        _, seconds, loop, tracks = next(m for m in self.moves if m[0] == name)
        turned = {(swap(p), what): [(t, x, -y, -z) if what == 'r' else (t, -x, y, z) if what == 'p' else (t, x, y, z) for t, x, y, z in ks] for (p, what), ks in tracks.items()}
        self.moves.append((new, seconds, loop, turned))


s = Boar()


def at(rot=None, move=None):
    return {k: v for k, v in (('r', rot), ('p', move)) if v is not None}


def legs(fore, hind, shin=0, hock=0, wide=0):
    """How far each pair swings forward, how far they fold, and how far apart they stand. A pair of numbers is left and right."""
    two = lambda v: v if isinstance(v, tuple) else (v, v)
    out = {}
    for side, k, i in (('left', 1, 0), ('right', -1, 1)):
        out[f'{side}Fore'] = (-two(fore)[i], 0, -wide * k)
        out[f'{side}Hind'] = (-two(hind)[i], 0, -wide * k)
        out[f'{side}ForeShin'] = (two(shin)[i], 0, 0)
        out[f'{side}HindShin'] = (two(hock)[i], 0, 0)
    return out


# Its tusks are in the stone. Its head can't move, so the rest of it does: three heaves, each harder, slipping back between, and the last has it out.
def heave(back, down, twist, feet, dig):
    return {'body': at((-down, twist, twist * .6), (0, -down * .22, back)), 'head': at((10 + down, -twist, -twist * .6), (0, down * .16, -min(3.4, back))),
            'crest': (-down * .5, 0, 0), 'tail': (down * 2.4, 0, twist * 3), 'jaw': (6 + down * 1.4, 0, 0), 'leftEar': (0, -20, 12 + down), 'rightEar': (0, 20, -12 - down), **legs(*feet, wide=4 + dig)}


s.move('STUCK', 4.0, [
    (0.0, heave(-2, -3, 0, ((-14, -6), (-18, -8), 6, 10), 0)),
    (0.12, heave(1.6, 1, 0, ((10, 16), (4, 12), 2, 8), 1)),
    (0.4, heave(0, 0, 3, ((4, 12), (2, 10), 4, 10), 1)),
    (0.72, heave(3, 6, -5, ((24, 30), (14, 26), 0, 16), 3)),
    (0.94, heave(3.3, 7, 5, ((30, 22), (28, 12), 3, 18), 3)),
    (1.2, heave(.4, 0, -2, ((8, 16), (-6, 10), 8, 8), 1)),
    (1.42, heave(.2, -1, 2, ((16, 6), (10, -8), 8, 8), 1)),
    (1.72, heave(3.2, 8, 7, ((32, 26), (16, 32), 0, 20), 4)),
    (1.94, heave(3.4, 9, -7, ((24, 34), (32, 14), 3, 20), 4)),
    (2.14, heave(3.3, 8, 6, ((34, 24), (18, 30), 3, 18), 4)),
    (2.45, heave(0, -2, 0, ((6, 12), (-8, 6), 8, 10), 1)),
    (2.75, heave(-.6, -3, -3, ((2, -6), (-12, -4), 10, 12), 1)),
    (3.05, heave(3.2, 9, 9, ((36, 30), (22, 34), 0, 22), 5)),
    (3.25, heave(3.4, 11, -9, ((30, 38), (34, 20), 2, 24), 5)),
    (3.45, heave(3.4, 12, 8, ((38, 32), (24, 36), 2, 24), 5)),
    # Out.
    (3.58, {'body': at((-15, 0, 4), (0, -2, 8)), 'head': at((-34, 12, 10), (0, 1, 0)), 'crest': (-8, 0, 0), 'tail': (44, 0, -10), 'jaw': (24, 0, 0), 'leftEar': (0, -6, 24), 'rightEar': (0, 6, -24), **legs((20, 34), (30, 16), 10, 14, wide=3)}),
    (3.78, {'body': at((2, 0, -2), (0, -1, 6)), 'head': at((4, -12, -8), (0, 0, 0)), 'crest': (2, 0, 0), 'tail': (10, 0, 8), 'jaw': (8, 0, 0), 'leftEar': (0, 0, -8), 'rightEar': (0, 0, 8), **legs((4, 14), (10, -4), 4, 8, wide=1)}),
])


# It's run itself out. Its legs stand wide, its head hangs, and all you can see is its sides going.
def pant(full, sag, swing=0, lift=0):
    return {'body': {'r': (2.5 - full, 0, swing * .4), 'p': (0, -2.2 - sag + full * .8, 0), 's': (1 + .055 * full, 1 + .03 * full, 1)}, 'head': at((20 - full * 7 - lift, swing, 0), (0, -2 - sag * .6, 0)), 'crest': (-3 * full, 0, 0),
            'jaw': (20 - 9 * full, 0, 0), 'tail': (-6, 0, swing), 'leftEar': (6, 0, 22), 'rightEar': (6, 0, -22), **legs((12, 6), (-10, -16), 6, 12, wide=9)}


breaths = [(0.32, pant(.9, 0)), (0.6, pant(0, .6)), (0.88, pant(1, .2)), (1.16, pant(-.1, .8, 3)), (1.46, pant(1, .3, 4)), (1.76, pant(-.1, .8, 2)), (2.08, pant(.9, .2, -3)), (2.4, pant(0, .5, -4))]
s.move('BLOWN', 3.0, [*breaths, (2.68, {**pant(.6, -1.2, 0, 26), **legs((4, 0), (-4, -6), 3, 6, wide=4)}),
                      (2.8, {'head': at((-8, 14, 9), (0, 0, 0)), 'leftEar': (0, 0, -16), 'rightEar': (0, 0, 16)}), (2.9, {'head': at((-3, -10, -7), (0, 0, 0)), 'leftEar': (0, 0, 12), 'rightEar': (0, 0, -12)})])

# The rush: no pawing. Its head drops, its weight goes back, and it's off.
s.move('DROP', .8, [
    (0.12, {'body': at((-2, 0, 0), (0, .4, .6)), 'head': (-10, 0, 0), 'leftEar': (0, 0, -14), 'rightEar': (0, 0, 14)}),
    (0.34, {'body': at((7, 0, 0), (0, -3, 3.4)), 'head': at((24, 0, 0), (0, -2.4, 0)), 'crest': (-9, 0, 0), 'jaw': (4, 0, 0), 'tail': (30, 0, 0), 'leftEar': (0, -30, 16), 'rightEar': (0, 30, -16), **legs((34, 26), (6, 14), 4, 26, wide=3)}),
    (0.6, {'body': at((8, 0, 0), (0, -4, 4.6)), 'head': at((27, 0, 0), (0, -3, 0)), 'crest': (-12, 0, 0), 'jaw': (6, 0, 0), 'tail': (38, 0, 0), 'leftEar': (0, -34, 18), 'rightEar': (0, 34, -18), **legs((40, 32), (12, 20), 4, 34, wide=3)}),
    (0.8, {'body': at((2, 0, 0), (0, -1, -4)), 'head': at((22, 0, 0), (0, -2, 0)), 'crest': (-6, 0, 0), 'jaw': (10, 0, 0), 'tail': (50, 0, 0), 'leftEar': (0, -34, 18), 'rightEar': (0, 34, -18), **legs((52, 40), (-34, -26), 20, 4, wide=1)}),
], ends=True)

# It leans off you, two legs in the air, and looks back over its shoulder to see where you are. Then it comes over.
curl = lambda f, h, a, b, w: legs(f, h, a, b, wide=w)
s.move('LEAN_LEFT', .9, [
    (0.16, {'body': at((0, 0, 5), (0, -1.5, 0)), 'head': (4, 0, -4), **curl(0, 0, 4, 6, 1)}),
    (0.46, {'body': at((-2, 0, -21), (3, 0, 0)), 'head': (0, -24, 14), 'crest': (0, 0, -4), 'tail': (10, 0, 26), 'jaw': (10, 0, 0), 'leftFore': (-30, 0, 4), 'leftHind': (12, 0, 4), 'leftForeShin': (56, 0, 0), 'leftHindShin': (40, 0, 0),
            'rightFore': (0, 0, 19), 'rightHind': (0, 0, 19), 'rightForeShin': (0, 0, 0), 'rightHindShin': (0, 0, 0)}),
    (0.76, {'body': at((-3, 0, -26), (4, 0, 0)), 'head': (-4, -32, 18), 'crest': (0, 0, -6), 'tail': (14, 0, 30), 'jaw': (18, 0, 0), 'leftFore': (-44, 0, 2), 'leftHind': (18, 0, 2), 'leftForeShin': (76, 0, 0), 'leftHindShin': (52, 0, 0),
            'rightFore': (0, 0, 23), 'rightHind': (0, 0, 23), 'rightForeShin': (0, 0, 0), 'rightHindShin': (0, 0, 0)}),
    (0.9, {'body': at((-2, 0, -17), (2, 1, 0)), 'head': (0, -20, 4), 'crest': (0, 0, -2), 'tail': (14, 0, 0), 'jaw': (22, 0, 0), 'leftFore': (-34, 0, -8), 'leftHind': (12, 0, -8), 'leftForeShin': (60, 0, 0), 'leftHindShin': (46, 0, 0),
           'rightFore': (-6, 0, 8), 'rightHind': (6, 0, 8), 'rightForeShin': (20, 0, 0), 'rightHindShin': (14, 0, 0)}),
], ends=True)


def back(roll, kick, throw, jaw, high=0, slack=0):
    """Over on its back at about 180, all four legs going."""
    f, h = (-36 + 26 * kick, -36 - 26 * kick), (18 - 30 * kick, 18 + 30 * kick)
    return {'body': at((0, 0, roll), (0, high, 0)), 'head': (-14 + abs(throw) * .3, throw, throw * .5), 'crest': (0, 0, 0), 'tail': (20, 0, throw), 'jaw': (jaw, 0, 0), 'leftEar': (0, -10, 30), 'rightEar': (0, 10, -30),
            **legs(tuple(-v for v in f), tuple(-v for v in h), (50 - 30 * kick, 50 + 30 * kick), (44 + 26 * kick, 44 - 26 * kick), wide=10 - slack)}


s.move('ROLL_LEFT', .5, [
    (0.1, {'body': at((0, 0, 84), (0, 2, 0)), 'head': (6, 0, -20), 'jaw': (24, 0, 0), 'tail': (20, 0, -30), **legs(30, -10, 60, 50, wide=-4)}),
    (0.26, back(168, -.6, 10, 26, 2)),
    (0.38, back(190, .5, -14, 18)),
    (0.5, back(180, 0, 0, 14)),
], begins='LEAN_LEFT', ends=True)

s.move('BELLY_LEFT', 2.0, [
    (0.0, back(180, 0, 0, 14)), (0.18, back(174, .8, 16, 22)), (0.38, back(187, -.9, -18, 12)), (0.58, back(173, 1, 20, 26)), (0.8, back(186, -1, -16, 14)), (1.02, back(172, .9, 18, 24)),
    (1.24, back(188, -.7, -10, 12)),
    # Rocks back to have the swing of it, and goes on over.
    (1.42, back(156, .3, 22, 20)),
    (1.62, {'body': at((0, 0, 262), (0, 1, 0)), 'head': (10, 0, 26), 'jaw': (20, 0, 0), 'tail': (30, 0, 20), 'leftEar': (0, 0, 0), 'rightEar': (0, 0, 0), **legs(36, 6, 64, 60, wide=6)}),
    (1.78, {'body': at((-6, 0, 335), (0, 0, 0)), 'head': (6, 0, 14), 'jaw': (10, 0, 0), 'tail': (10, 0, 0), **legs((44, 10), (10, 20), (60, 14), (40, 50), wide=2)}),
    (2.0, {'body': at((0, 0, 360), (0, 0, 0)), 'head': (0, 0, 0), 'jaw': (0, 0, 0), 'tail': (0, 0, 0), 'leftEar': (0, 0, 0), 'rightEar': (0, 0, 0), **legs(0, 0)}),
], ends=True)

# Ploughing. Its snout goes under and forward, it shoves with its whole back, and throws what it's got: one side, then the other.
def plough(shove, down, side, toss, feet):
    return {'body': at((9 - toss * 9, side * .4, side * .3), (0, -3.4 + toss * 2, shove)), 'head': at((30 - toss * 48, side, side * .7), (0, -2.4 - down + toss * 2, 0)), 'crest': (-4 - toss * 8, 0, 0), 'jaw': (3 + toss * 12, 0, 0),
            'tail': (12 + toss * 26, 0, -side), 'leftEar': (0, -20, 14 + toss * 18), 'rightEar': (0, 20, -14 - toss * 18), **legs(*feet, wide=5)}


s.move('ROOT', 1.0, [
    (0.0, plough(1.5, 1, 6, 0, ((26, 14), (0, 14), 6, 22))), (0.14, plough(-2.4, 1.6, 12, 0, ((-2, -14), (-30, -14), 14, 6))), (0.25, plough(-3, 0, -24, 1, ((-8, -4), (-22, -30), 8, 2))), (0.36, plough(-.5, 0, -12, .4, ((14, 4), (-4, -10), 16, 16))),
    (0.5, plough(1.5, 1, -6, 0, ((14, 26), (14, 0), 6, 22))), (0.64, plough(-2.4, 1.6, -12, 0, ((-14, -2), (-14, -30), 14, 6))), (0.75, plough(-3, 0, 24, 1, ((-4, -8), (-30, -22), 8, 2))), (0.86, plough(-.5, 0, 12, .4, ((4, 14), (-10, -4), 16, 16))),
    (1.0, plough(1.5, 1, 6, 0, ((26, 14), (0, 14), 6, 22))),
], loop=True)

# Somebody won't come down. It looks up at them, stands up on its hind legs, and comes down on the ground with everything it has.
s.move('FELL', 1.9, [
    (0.2, {'body': at((-5, 0, 0), (0, 0, 1)), 'head': (-44, 0, 6), 'jaw': (22, 0, 0), 'leftEar': (0, 0, -14), 'rightEar': (0, 0, 14)}),
    (0.42, {'body': at((6, 0, 0), (0, -4, 3)), 'head': (4, 0, 0), 'crest': (-6, 0, 0), 'jaw': (8, 0, 0), 'tail': (10, 0, 0), **legs(18, 14, 10, 34, wide=3)}),
    (0.72, {'body': at((-36, 0, 3), (0, 6, 6)), 'head': (-2, 0, -4), 'crest': (-10, 0, 0), 'jaw': (16, 0, 0), 'tail': (40, 0, 0), 'leftEar': (0, -20, 20), 'rightEar': (0, 20, -20), **legs((38, 60), (-34, -24), (70, 48), (6, 12), wide=5)}),
    (0.98, {'body': at((-47, 0, -3), (0, 8, 7)), 'head': (6, 0, 5), 'crest': (-14, 0, 0), 'jaw': (28, 0, 0), 'tail': (52, 0, 0), 'leftEar': (0, -26, 24), 'rightEar': (0, 26, -24), **legs((64, 44), (-42, -34), (56, 74), (6, 8), wide=6)}),
    (1.08, {'body': at((-40, 0, 0), (0, 8, 4)), 'head': (18, 0, 0), 'crest': (-10, 0, 0), 'jaw': (24, 0, 0), 'tail': (44, 0, 0), **legs(66, (-36, -30), 40, 6, wide=6)}),
    (1.2, {'body': at((12, 0, 0), (0, -5, -4)), 'head': at((30, 0, 0), (0, -1, 0)), 'crest': (6, 0, 0), 'jaw': (2, 0, 0), 'tail': (-14, 0, 0), 'leftEar': (0, 0, 26), 'rightEar': (0, 0, -26), **legs(22, -26, 0, 14, wide=12)}),
    (1.3, {'body': at((9, 0, 0), (0, -3, -4)), 'head': at((22, 0, 0), (0, 0, 0)), 'crest': (-8, 0, 0), 'jaw': (12, 0, 0), 'tail': (24, 0, 0), **legs(18, -18, 2, 12, wide=11)}),
    (1.55, {'body': at((4, 0, 0), (0, -2, -2)), 'head': (-6, 0, 0), 'crest': (0, 0, 0), 'jaw': (5, 0, 0), 'tail': (4, 0, 0), **legs(10, -8, 2, 8, wide=6)}),
])

# Hit, or finished: its head goes one way and back the other, quick, with no thought in it.
s.move('SWING', .7, [
    (0.09, {'body': (0, 5, 3), 'head': (8, 22, 10), 'jaw': (4, 0, 0), **legs((6, -4), (-4, 4), 4, 4, wide=2)}),
    (0.2, {'body': at((-2, -9, -5), (0, 1, -2)), 'head': (-14, -42, -20), 'jaw': (18, 0, 0), 'crest': (0, -4, 0), 'tail': (10, 0, 26), **legs((-6, 12), (6, -8), 6, 6, wide=5)}),
    (0.34, {'body': at((0, 5, 3), (0, 0, 0)), 'head': (0, 26, 12), 'jaw': (8, 0, 0), 'crest': (0, 3, 0), 'tail': (4, 0, -20), **legs((8, 0), (-4, 4), 4, 4, wide=4)}),
    (0.5, {'body': (0, -1, 0), 'head': (4, -6, -3), 'jaw': (4, 0, 0), 'crest': (0, 0, 0), 'tail': (0, 0, 8), **legs(0, 0, 0, 0, wide=1)}),
])

s.settle(stick=('STUCK', 'BLOWN', 'DROP', 'LEAN_LEFT', 'ROLL_LEFT', 'BELLY_LEFT', 'FELL', 'SWING'), leave=('muzzle', 'nose', 'jaw', 'leftFang', 'rightFang', 'leftPoint', 'rightPoint', 'leftRoot', 'rightRoot', 'bridge'), but=('ROOT',))
for m in ('LEAN', 'ROLL', 'BELLY'):
    s.other_way(m + '_LEFT', m + '_RIGHT')

MADE = [s]
