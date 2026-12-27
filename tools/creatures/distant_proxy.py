"""What was in the Astrologer: a player as the game first makes one, two blocks tall, of something so heavy that it's no colour. Only its
movements are written from here. Its shape and skin are the art's own: client/DistantProxyModel.java and chokmah/distant_proxy.png."""
import math

import sculpt
from limbs import angles, mul, on, plus, turn
from sculpt import *

DULL = hexes('3c3e42 4a4d52 585b61 676b71 777b82')
hide = clay(DULL, rough=.5, base=2, fingers=0)


class Moves(Sculpt):
    def write(self, file):
        self.file = file
        (sculpt.JAVA / f'{self.name}Animations.java').write_text(self.animations())
        print(f'{self.name}: {len(self.moves)} movements')


s = Moves('DistantProxy', 'chokmah/distant_proxy', seed=7, note='The Lesser Proxy of the Distant One.')
s.part('head', None, (0, 0, 0), (-4, -8, -4, 8, 8, 8, hide))
s.part('body', None, (0, 0, 0), (-4, 0, -2, 8, 12, 4, hide))
s.part('right_arm', None, (-5, 2, 0), (-3, -2, -2, 4, 12, 4, hide))
s.part('left_arm', None, (5, 2, 0), (-1, -2, -2, 4, 12, 4, hide))
s.part('right_leg', None, (-1.9, 12, 0), (-2, 0, -2, 4, 12, 4, hide))
s.part('left_leg', None, (1.9, 12, 0), (-2, 0, -2, 4, 12, 4, hide))


def P(by=(0, 0, 0), lean=(0, 0, 0), head=(0, 0, 0), right=(0, 0, 0), left=(0, 0, 0), legs=((0, 0, 0), (0, 0, 0)), size=(1, 1, 1, 1)):
    """None of its parts hangs from another, so they're put where its back would have taken them. by: its hips, (left, up, forward). lean: its
    back, from the hips. head: how it's turned on that. right, left: its arms, on that. legs: right, left. size: arms, legs, head, body."""
    hips, m = (by[0], 12 - by[1], -by[2]), turn(*lean)
    neck = plus(hips, on(m, (0, -12, 0)))
    out = {}
    for name, rest, at, r, z in (('head', (0, 0, 0), (0, 0, 0), head, size[2]), ('body', (0, 0, 0), (0, 0, 0), (0, 0, 0), size[3]), ('right_arm', (-5, 2, 0), (-5, 2, 0), right, size[0]), ('left_arm', (5, 2, 0), (5, 2, 0), left, size[0])):
        x, y, d = (a - b for a, b in zip(plus(neck, on(m, at)), rest))
        out[name] = {'r': angles(mul(m, turn(*r))), 'p': (x, -y, d), 's': (z, z, z)}
    for name, x, r in (('right_leg', -1.9, legs[0]), ('left_leg', 1.9, legs[1])):
        q = plus(hips, on(turn(0, lean[1], 0), (x, 0, 0)))
        out[name] = {'r': r, 'p': (q[0] - x, 12 - q[1], q[2]), 's': (size[1],) * 3}
    return out


def smoothed(keys):
    """Its turns go the short way from one to the next."""
    was = {}
    for _, pose in keys:
        for n, p in pose.items():
            r = tuple(a if n not in was else a + 360 * round((was[n][k] - a) / 360) for k, a in enumerate(p['r']))
            was[n] = p['r'] = r
    return keys


def go(name, seconds, keys, **more):
    s.move(name, seconds, smoothed([(t, P(**k)) for t, k in keys]), **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
wave = lambda seconds, n, of: [(seconds * i / n, of(tau * i / n)) for i in range(n + 1)]
OUT = dict(right=(0, 0, 90), left=(0, 0, -90))
# It doesn't breathe. It settles, a very little, under itself.
go('STANDS', 6, wave(6, 6, lambda a: dict(by=(0, -1 - .25 * sin(a), 0), head=(0, 0, 0))), loop=True)


def step(a):
    """One foot, and then all of it comes down on that foot, and then the other."""
    up = lambda b: max(0, sin(b)) ** 1.5
    return dict(by=(.5 * cos(a), -.6 - 1.1 * abs(cos(a)) ** 6, 0), lean=(7 + 3 * abs(cos(a)) ** 6, -4 * cos(a), 2 * cos(a)), head=(-5, 4 * cos(a), -2 * cos(a)), right=(-9 * cos(a), 0, 2), left=(9 * cos(a), 0, -2),
                legs=((24 * cos(a) - 12 * up(a + math.pi), 0, 0), (-24 * cos(a) - 12 * up(a), 0, 0)))


go('WALKS', 1.6, [(1.6 * i / 16, step(tau * i / 16)) for i in range(17)], loop=True)
# A hand out of his face. It takes hold of the floor, and the rest is got up after it. At 3.25 it stands, with its arms straight out.
UP = (-178, 0, 0)
go('RISES', 4.5, [(0, dict(by=(0, -34, 0), right=UP, left=UP)), (.5, dict(by=(0, -21, 0), right=UP, left=UP)), (.75, dict(by=(0, -20.5, 0), right=(-178, 0, -12), left=UP)), (1.1, dict(by=(0, -20, 0), right=(-96, 0, 0), left=UP)), (1.3, dict(by=(0, -20.4, 0), right=(-88, 0, 0), left=(-150, 0, 0))),
                  (1.7, dict(by=(0, -13, 0), lean=(16, -10, 0), head=(20, 6, 0), right=(-70, 0, 14), left=(-84, 0, -14))), (2.1, dict(by=(0, -11.4, 0), lean=(22, 8, 0), head=(24, 0, 0), right=(-46, 0, 26), left=(-50, 0, -26))),
                  (2.6, dict(by=(0, -4, 0), lean=(20, 0, 0), head=(24, 0, 0), right=(-18, 0, 16), left=(-18, 0, -16), legs=((-26, 0, 0), (8, 0, 0)))), (3.0, dict(by=(0, 0, 0), lean=(2, 0, 0), head=(4, 0, 0), right=(0, 0, 50), left=(0, 0, -50))),
                  (3.25, dict(by=(0, -.8, 0), **OUT)), (4, dict(by=(0, -1, 0), **OUT)), (4.5, dict(by=(0, -1, 0)))])
# Its head goes down, and everything comes. At 5.5 it shuts.
BOWED = dict(by=(0, -2, 0), lean=(20, 0, 0), head=(38, 0, 0), right=(-26, 0, 6), left=(-26, 0, -6))
SHUT = dict(by=(0, -4, 0), lean=(34, 0, 0), head=(30, 0, 0), right=(-60, -34, 0), left=(-60, 34, 0))
go('TIDE', 6.5, [(0, dict(by=(0, -1, 0))), (.5, dict(by=(0, -1, 0), head=(16, 0, 0))), (2.6, BOWED), (3, {**BOWED, 'by': (0, -3, 0)}), (5.2, {**BOWED, 'by': (0, -3.4, 0), 'lean': (24, 0, 0)}), (5.36, {**BOWED, 'lean': (10, 0, 0), 'right': (10, 0, 50), 'left': (10, 0, -50)}), (5.5, SHUT), (5.8, SHUT), (6.5, dict(by=(0, -1, 0)))])
BACK = dict(by=(0, -1.6, 1), lean=(-16, 0, 0), head=(-34, 0, 0), right=(24, 0, 12), left=(24, 0, -12))
go('EBB', 3.4, [(0, dict(by=(0, -1, 0))), (1.4, BACK), (1.85, {**BACK, 'lean': (-20, 0, 0), 'right': (34, 0, 16), 'left': (34, 0, -16)}), (2, dict(by=(0, -1.4, 0), lean=(14, 0, 0), head=(4, 0, 0), right=(-20, 0, 96), left=(-20, 0, -96))), (2.5, dict(by=(0, -1.4, 0), lean=(12, 0, 0), right=(-14, 0, 92), left=(-14, 0, -92))), (3.4, dict(by=(0, -1, 0)))])
# Straight up, and nothing else of it moves; and at 1.8 it comes down with the star.
HOLD = dict(by=(0, -1, 0), right=(-179, 0, 0))
go('THROWS', 2.7, [(0, dict(by=(0, -1, 0))), (.45, HOLD), (1.5, HOLD), (1.68, dict(by=(0, -1, -1), lean=(-12, 26, 0), head=(6, -24, 0), right=(-205, 0, 0), left=(-20, 0, -10))), (1.82, dict(by=(0, -2, 2), lean=(22, -30, 0), head=(-10, 28, 0), right=(-62, 0, 0), left=(24, 0, -14), legs=((14, 0, 0), (-18, 0, 0)))),
                   (2.05, dict(by=(0, -2, 2), lean=(24, -32, 0), head=(-10, 30, 0), right=(-40, 0, 0), left=(24, 0, -14), legs=((14, 0, 0), (-18, 0, 0)))), (2.7, dict(by=(0, -1, 0)))])
go('LOBS', 2.4, [(0, dict(by=(0, -1, 0))), (.6, dict(by=(0, -1.6, -.6), lean=(14, 22, 0), head=(-8, -20, 0), right=(48, 0, 0), left=(-14, 0, -8))), (1.05, dict(by=(0, -1.8, -.8), lean=(17, 26, 0), head=(-10, -24, 0), right=(58, 0, 0), left=(-16, 0, -8))), (1.3, dict(by=(0, -.6, 1), lean=(-6, -20, 0), head=(-14, 18, 0), right=(-96, 0, 0), left=(14, 0, -10), legs=((10, 0, 0), (-14, 0, 0)))),
                 (1.5, dict(by=(0, -.6, 1), lean=(-10, -24, 0), head=(-18, 20, 0), right=(-150, 0, 0), left=(16, 0, -10), legs=((10, 0, 0), (-14, 0, 0)))), (2.4, dict(by=(0, -1, 0)))])
# One arm out level, and one down toward the floor, and they stay there.
SPUN = dict(by=(0, -3, 0), right=(0, 0, 90), left=(0, 0, -52))
go('HANDS', 1.5, [(0, dict(by=(0, -1, 0))), (.55, dict(by=(0, -1, 0), **OUT)), (.9, dict(by=(0, -2, 0), **OUT)), (1.2, SPUN), (1.5, SPUN)], ends=True)
LIFTED = dict(by=(1.2, -2.6, -.6), lean=(-9, 0, -4), head=(10, 0, 4), right=(-10, 0, 24), left=(-10, 0, -24), legs=((-84, 0, 0), (0, 0, 0)))
go('STAMPS', 2.4, [(0, dict(by=(0, -1, 0))), (.9, LIFTED), (1.36, {**LIFTED, 'legs': ((-96, 0, 0), (0, 0, 0))}), (1.5, dict(by=(0, -4, .6), lean=(20, 0, 0), head=(6, 0, 0), right=(20, 0, 30), left=(20, 0, -30), legs=((-16, 0, 0), (12, 0, 0)))), (1.8, dict(by=(0, -4, .6), lean=(18, 0, 0), head=(6, 0, 0), right=(14, 0, 24), left=(14, 0, -24), legs=((-16, 0, 0), (12, 0, 0)))), (2.4, dict(by=(0, -1, 0)))])
LOOKS = dict(by=(0, -1, 0), lean=(-8, 0, 0), head=(-52, 0, 0))
go('HUNGERS', 3.2, [(0, dict(by=(0, -1, 0))), (.8, LOOKS), (1.4, LOOKS), (1.8, {**LOOKS, 'right': (-172, 0, -6)}), (2.3, {**LOOKS, 'right': (-150, 0, -14)}), (2.6, {**LOOKS, 'right': (-128, -20, 0), 'head': (-38, 0, 0)}), (3.2, dict(by=(0, -1, 0)))])
# Down to its knees in the floor, and it can't lift anything.
heavy = lambda k: dict(by=(0, -7 - .5 * k, 0), lean=(20 + 2 * k, 0, 3 * k), head=(26 + 4 * k, 0, 0), right=(-18, 0, 5), left=(-18, 0, -5))
go('LADEN', 6, [(0, dict(by=(0, -1, 0), lean=(-6, 0, 0), head=(-10, 0, 0), right=(-6, 0, 40), left=(-6, 0, -40))), (.25, heavy(1.4)), (.5, heavy(0)), (1.5, heavy(1)), (2.5, heavy(-.4)), (3.5, heavy(1)), (4.5, heavy(-.2)), (5.3, heavy(.6)), (6, dict(by=(0, -1, 0)))])
go('KNEELS', 2.5, [(0, dict(by=(0, -1, 0))), (.3, dict(by=(0, -9, 0), lean=(26, 0, 0), head=(20, 0, 0), right=(-50, 0, 10), left=(-50, 0, -10))), (.8, dict(by=(0, -12, 0), lean=(30, 0, 0), head=(24, 0, 0), right=(-60, 0, 14), left=(-60, 0, -14))), (2.5, dict(by=(0, -12, 0), lean=(12, 0, 0), head=(-22, 0, 0), right=(-34, 0, 12), left=(-34, 0, -12)))], ends=True)
# Its hands go first, then its legs, then its head; and what's left is the size of a fist.
W = lambda up, *size, **k: dict(by=(0, up, 0), size=size, **k)
Z = .01
go('FOLDS', 2, [(0, W(-12, 1, 1, 1, 1, lean=(12, 0, 0), head=(-22, 0, 0), right=(-34, 0, 12), left=(-34, 0, -12))), (.3, W(-12, 1, 1, 1, 1, lean=(24, 0, 0), head=(20, 0, 0), right=(-120, -50, 0), left=(-120, 50, 0))), (.45, W(-12, Z, 1, 1, 1, lean=(34, 0, 0), head=(30, 0, 0), right=(-150, -60, 0), left=(-150, 60, 0))),
                (.75, W(-11, Z, 1, 1, 1, lean=(34, 0, 0), head=(30, 0, 0))), (.9, W(-10, Z, Z, 1, 1, lean=(52, 0, 0), head=(50, 0, 0))), (1.15, W(-9, Z, Z, 1, .95, lean=(58, 0, 0), head=(60, 0, 0))), (1.3, W(-8, Z, Z, Z, .8, lean=(70, 0, 0), head=(90, 0, 0))), (1.6, W(-7, Z, Z, Z, .6, lean=(120, 0, 0), head=(90, 0, 0))),
                (1.75, W(-6, Z, Z, Z, .3, lean=(200, 0, 0), head=(90, 0, 0))), (2, W(-6, Z, Z, Z, .2, lean=(260, 0, 0), head=(90, 0, 0)))], ends=True)
MADE = [s]
