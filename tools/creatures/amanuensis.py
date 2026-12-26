"""The Amanuensis: a clay clerk who has sat at his desk until they were the same thing, and his two hands, which don't need him near."""
import math

from limbs import Limbs, angles, back, flip, less, mul, smooth, turn
from sculpt import *

CLAY = hexes('32282a 4a3a36 654f45 83685a a18672 bda48c')
INK = hexes('0c0c16 151626 212338 343852 555a7a')
ROBE = hexes('15131c 211d2a 30293a 42384a 584c5e')
OAK = hexes('1e1512 33241b 4b3526 654a34 80624a')
PAPER = hexes('8e7f60 b3a27c cfc09a e2d6b6 f0e8d0')
BRASS = hexes('2a2214 4a3c1e 6e5a2c 947a3e bca05a')
clayey, worn = clay(CLAY, base=2.9, rough=.8), clay(CLAY, base=2.2, rough=.9)
sin, cos, tau = math.sin, math.cos, 2 * math.pi


def inked(base, from_, over=6, ramp=INK):
    """Clay that's been in ink: all of it in front of that, and less and less behind. from_ is along the finger."""
    def at(p):
        k = (from_ - p.Z) / over + .7 * p.noise(p.X, p.Y, p.Z, 2.5)
        return pick(ramp, 1.5 + p.light + 1.2 * p.noise(p.X, p.Y, p.Z, 4)) if k > .5 else base(p)
    return at


def grown(p):
    """Robe above, desk below, and nowhere you could say where."""
    k = (p.Y + 9) / 20 + .55 * p.noise(p.X * 1.6, p.Y * .5, p.Z, 5)
    return (wood(OAK, base=2.4) if k > .5 else cloth(ROBE, folds=1, down=0))(p)


def written(p):
    """Line after line of small neat hand. None of it can be read."""
    a, b = (p.x, p.y) if p.face in ('front', 'top') else (p.y, p.x)
    if b % 4 == 2 and 4 < a < p.w - 5 and p.noise(a * 1.9, b * 3, 0, 1.2) > -.25: return pick(INK, 3 - (p.r.random() < .5))
    if a in (2, p.w - 3): return (138, 74, 62)
    return pick(PAPER, 3 + .6 * p.light + .8 * p.noise(p.X, p.Y, p.Z, 9) - (1 if p.edge else 0))


# ==== The clerk ====
s = Sculpt('Amanuensis', 'hod/amanuensis', seed=93, note='It writes, and what it writes happens.')
top, side = wood(OAK, along='x', base=2.8, planks=10), wood(OAK, base=2.2, planks=8)
knob = (2, 2, 1.4, metal(BRASS, base=2.6))
s.part('desk', None, (0, 24, 0), (-25, -19, 9, 50, 19, 20, wood(OAK, base=2.2)), (-29, -5, 7, 58, 5, 25, wood(OAK, base=1.9)), (-64, -27, -21, 128, 4, 42, top), (-62, -23, -19, 124, 2, 38, side), (-60, -21, -17, 30, 21, 34, side), (30, -21, -17, 30, 21, 34, side), (-30, -21, -12, 60, 18, 3, wood(OAK, along='x', base=1.8, planks=6)), (-62, -3, -19, 34, 3, 38, side), (28, -3, -19, 34, 3, 38, side),
       *[(x, y, -18, 24, 8, 1, wood(OAK, along='x', base=3.2)) for x in (-57, 33) for y in (-20, -11)], *[(x, y, -19.4, *knob) for x in (-46, 44) for y in (-17, -8)])
s.part('sheet', 'desk', (0, -27, 0), (-23, -.6, -22, 46, 1, 30, written), (-23, -.6, -22.6, 46, 22, 1, written))
s.part('ledgers', 'desk', (47, -27, 3), (-9, -5, -11, 19, 5, 24, hod_book := cloth(hexes('1f0e10 3a1a1c 5a2628 7a3a38'), base=1.8, folds=.3)), (-8.4, -4.3, -11.6, 18, 3.6, 1, flat(PAPER[2], 8)), (-8, -9, -9, 16, 4, 21, cloth(hexes('111a24 1c2a3a 2a4058 3e5a78'), base=1.8, folds=.3)), (-7.4, -8.4, -9.6, 15, 2.8, 1, flat(PAPER[2], 8)), rot=(0, 9, 0))
s.part('inkwell', 'desk', (-47, -27, -3), (-5, -7, -5, 10, 7, 10, metal(BRASS)), (-3, -8.4, -3, 6, 2, 6, metal(BRASS, base=2.8)), (-2, -8.8, -2, 4, 1, 4, flat(INK[0])), (-9, -1, -7, 18, 1, 14, metal(BRASS, base=1.6)))
flame = lambda p: (pick(hexes('c8701a f0a83c ffdc84 fff6d0'), 3.4 * p.y / max(1, p.h - 1) + .4), True)
s.part('lamp', 'desk', (57, -27, -13), (-3, -1, -3, 6, 1, 6, metal(BRASS)), (-1, -9, -1, 2, 8, 2, metal(BRASS)), (-3, -12, -4, 6, 3, 8, metal(BRASS, base=2.6)), (-1, -13, -6, 2, 2, 3, metal(BRASS)), (-1, -16, -6.4, 2, 3, 2, flame))
s.part('body', None, (0, -1, 15), (-19, -30, -9, 38, 34, 19, cloth(ROBE, folds=1, down=.6)), (-27, -9, -11, 54, 12, 23, grown), (-33, -4, -9, 66, 10, 18, grown), (-24, -34, -8, 48, 12, 17, cloth(ROBE, base=3, folds=.8, down=.4)), (-9, -37, -7, 18, 5, 14, cloth(PAPER, base=2, folds=1.2)),
       (-4, -31, -10, 8, 26, 2, cloth(PAPER, base=1.6, folds=.5, torn=3)))
s.part('neck', 'body', (0, -35, -1), (-5, -7, -5, 10, 10, 10, worn), rot=(16, 0, 0))
s.part('head', 'neck', (0, -5, -1), (-9, -17, -10, 18, 18, 17, clayey), (-10, -12, -11.6, 20, 3, 4, clayey), (-2.5, -10, -14, 5, 9, 5, clayey), (-10, -19, -6, 20, 6, 15, cloth(ROBE, base=2.4, folds=.6, down=.3)), (-7, -21, -5, 14, 3, 12, cloth(ROBE, base=2.4, folds=.6)), (-6, -1, -9.4, 12, 4, 4, inked(clayey, -8, 8)), rot=(14, 0, 0))
LINES = {'k': CLAY[0], 'm': CLAY[1], 'h': CLAY[4]}
s.paint('head', 0, 'front', 2, 9, ['kkkk......kkkk', '.mm........mm.'], LINES)
s.paint('head', 0, 'front', 4, 14, ['mkkkkkkkkm', '.hh....hh.'], LINES)
s.part('eyes', 'head', (0, 0, 0), (-7, -9, -10.6, 5, 3, 1, flat((255, 214, 140))), (2, -9, -10.6, 5, 3, 1, flat((255, 214, 140))))
for i in (0, 1): s.paint('eyes', i, 'front', 0, 0, ['dyyyd', 'yykky', 'dyyyd'], {'y': (255, 220, 150), 'd': (214, 142, 62), 'k': (28, 18, 20)}, 'yd')
# A glass for the small writing, pushed up out of the way of nothing in particular.
s.part('glass', 'head', (5, -8, -11), (-3.5, -3.5, -2, 7, 7, 2, metal(BRASS, base=2.8)), (-8, -4.4, 1, 14, 1, 1, metal(BRASS)))
s.paint('glass', 0, 'front', 1, 1, ['ghhgd', 'hg..d', 'g...d', 'g...d', 'ddddd'], {'g': (110, 120, 124), 'h': (196, 206, 200), 'd': (50, 52, 62)})
s.part('quill', 'head', (-10, -9, 2), (-.6, -1, -9, 1, 1, 12, flat(PAPER[3])), (-.6, -3, 0, 1, 4, 11, feathers(PAPER, base=2.8, w=2, h=3)), rot=(16, -6, 0))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{q}', 'body', (22 * k, -28, 0), (-7, -6, -7, 14, 26, 15, cloth(ROBE, base=2.7, folds=1, down=.5)))
    s.part(f'sleeve_{q}', f'arm_{q}', (0, 18, 0), (-7.5, -4, -8, 15, 18, 16, cloth(ROBE, base=2.7, folds=1, down=.4)), (-8.5, 12, -10, 17, 11, 20, cloth(ROBE, base=2.4, folds=1.2, down=.3, torn=3)), (-8.5, 12, -10, 17, 3, 20, cloth(hexes('4a3a2a 6a553a 8a7350'), folds=.5, down=0)), (-6.5, 21, -8, 13, 1, 16, flat((8, 7, 12))))

R = Limbs(s, {'left': ('arm_left', 'sleeve_left', None, 18, 22, (1, -.5, -.6), False), 'right': ('arm_right', 'sleeve_right', None, 18, 22, (-1, -.5, -.6), False)}, dict(left=(25, 33, 9), right=(-20, 33, 9)))
NO = {'s': (.01, .01, .01)}


def P(body=(8, 0, 0), by=(0, 0, 0), neck=(8, 0, 0), head=(14, 0, 0), eyes=0, sheet=(0, 0, 0), glass=0, **arms):
    p = R.pose(body={'r': body, 'p': by}, **arms)
    return p | {'neck': neck, 'head': head, 'eyes': {'s': (1, eyes, 1)} if eyes else NO, 'glass': (glass, 0, 0), 'quill': (0, 0, 0)}


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


def line(u, down=0):
    """So far along a line, from its left to its right."""
    x = 9 - 18 * u
    return dict(right=(-20 + x * .75 + .5 * sin(u * 60), 33 + .5 * sin(u * 43), 9 - down), head=(14 + down * .4 + .7 * sin(u * 20), x * .9, 0), neck=(8, x * .5, 0), body=(8 + down * .2, x * .15, 0), left=(25, 33, 9))


go('IDLE', 9, [(0, line(0))] + [(3.9 * i / 16, line(i / 16)) for i in range(1, 17)] + [(4.3, dict(line(.6, 1), right=(-20, 36, 9)))] + [(4.7 + 3.7 * i / 16, line(i / 16, 2)) for i in range(17)] + [(8.7, dict(line(.4), right=(-18, 36, 9))), (9, line(0))], loop=True)
go('READ', 4, [(0, {}), (.6, dict(body=(2, 0, 0), neck=(2, 8, 0), head=(4, 12, 0), right=(-26, 36, 7))), (1.0, dict(body=(2, 0, 0), neck=(2, 7, 0), head=(5, 11, 0), right=(-26, 36, 7))), (1.8, dict(body=(2, 0, 0), neck=(3, -5, 0), head=(6, -11, 0), right=(-26, 36, 7))), (2.1, dict(body=(3, 0, 0), neck=(3, 6, 0), head=(8, 10, 0), right=(-26, 36, 7), glass=-14)), (3.0, dict(body=(3, 0, 0), neck=(4, -5, 0), head=(9, -11, 0), right=(-26, 36, 7), glass=-14)), (3.35, dict(body=(5, 0, 0), neck=(5, 0, 0), head=(14, 0, 4), right=(-24, 34, 8))), (4, {})])
# It has never looked at anything but the page.
AT = dict(body=(-2, 0, 0), neck=(-12, 0, 0), eyes=1, left=(27, 33, 7), right=(-27, 33, 7))
go('LOOK', 2.9, [(0, {}), (.35, dict(head=(15, 0, 0))), (.8, dict(AT, head=(-8, 0, 0), eyes=.2)), (.95, dict(AT, head=(-16, 0, 0))), (1.3, dict(AT, head=(-17, 0, 3))), (1.75, dict(AT, head=(-17, 0, 9), body=(-1, 0, 0))), (2.35, dict(AT, head=(-16, 0, 9))), (2.45, dict(AT, head=(-10, 0, 7), eyes=.15)), (2.9, {})])
go('DIP', 2.3, [(0, {}), (.45, dict(right=(-36, 42, 5), body=(6, -7, 3), head=(12, -20, 0), neck=(8, -8, 0))), (.75, dict(right=(-42, 41, 4), body=(8, -9, 5), head=(12, -26, 0), neck=(8, -10, 0))), (.95, dict(right=(-42, 38, 4), body=(9, -9, 6), head=(13, -26, 0), neck=(8, -10, 0))), (1.15, dict(right=(-42, 42, 4), body=(8, -9, 5), head=(12, -26, 0), neck=(8, -10, 0))), (1.3, dict(right=(-41, 40.6, 4), body=(8, -9, 5), head=(12, -25, 0), neck=(8, -10, 0))), (1.42, dict(right=(-41, 42, 4), body=(8, -8, 4), head=(12, -22, 0), neck=(8, -9, 0))), (1.9, dict(right=(-23, 38, 9), head=(13, 4, 0))), (2.3, {})])
UPRIGHT = dict(body=(-7, 0, 0), neck=(-10, 0, 0), head=(-4, 0, 0), by=(0, 4, 0))
go('WEIGH', 3.4, [(0, {}), (.5, dict(body=(13, 0, 0), head=(18, 0, 0), left=(28, 33, 8), right=(-28, 33, 8), by=(0, -1, 0))), (1.1, dict(UPRIGHT, left=(31, 44, 12), right=(-31, 44, 12), eyes=.5)), (1.5, dict(UPRIGHT, body=(-9, 0, 0), left=(33, 53, 10), right=(-33, 53, 10), eyes=.7, head=(-7, 0, 0))), (1.8, dict(UPRIGHT, body=(-8, 0, 3), left=(33, 47, 10), right=(-33, 56, 10), eyes=.7, head=(-4, 0, -4))), (2.1, dict(UPRIGHT, body=(-8, 0, -3), left=(33, 56, 10), right=(-33, 47, 10), eyes=.7, head=(-4, 0, 4))), (2.35, dict(UPRIGHT, left=(33, 52, 11), right=(-33, 52, 11), eyes=.7)), (2.5, dict(body=(9, 0, 0), by=(0, -1, 0), head=(6, 0, 0), left=(31, 32.4, 10), right=(-31, 32.4, 10), eyes=.5)), (2.7, dict(body=(5, 0, 0), head=(8, 0, 0), left=(30, 33, 10), right=(-30, 33, 10))), (3.4, {})])
LAST = dict(body=(37, 0, 0), by=(0, -3, 0), neck=(26, 6, 0), head=(8, 28, 10), left=(28, 33, 19), right=(-28, 33, 19))
go('DEATH', 5.4, [(0, {}), *[(.3 + 1.7 * i / 8, line(i / 8 * .8)) for i in range(9)], (2.2, dict(line(.8), right=(-26, 37, 9))), (2.32, dict(line(.8), right=(-26, 32.6, 9), head=(17, -5, 0))), (2.8, dict(line(.8), right=(-26, 33, 9))), (3.3, dict(body=(-4, 0, 0), neck=(-4, 0, 0), head=(-6, 0, 0), right=(-27, 34, 8), left=(27, 33, 8), by=(0, 1, 0))), (3.7, dict(body=(-4, 0, 0), neck=(-4, 0, 0), head=(-4, 0, 4), right=(-27, 33, 8), left=(27, 33, 8), by=(0, 0, 0))), (4.3, dict(LAST, body=(27, 0, 0), neck=(20, 2, 0), head=(12, 14, 4), left=(27, 33, 15), right=(-27, 33, 15))), (4.55, dict(LAST, body=(39, 0, 0))), (4.75, dict(LAST, body=(35, 0, 0))), (4.95, LAST), (5.4, LAST)], ends=True)

# ==== Its right hand ====
h = Sculpt('AmanuensisRight', 'hod/amanuensis_right', seed=931, note='Thin, quick, and inked to the second knuckle.')
fine = clay(CLAY, base=3.2, rough=.7)
HOLD, SET = (-4, -4, 31), (22, 0, 0)
h.part('hand', None, HOLD, (-8, -3, -19, 17, 6, 15, fine), (-6, -3.4, -6, 13, 6, 12, fine), (-7, 1.6, -17, 14, 2, 12, worn), rot=SET)
h.part('cuff', 'hand', (0, 0, 4), (-8, -5, 0, 17, 10, 7, cloth(ROBE, base=2.8, folds=1, down=.3)), *[(x, y, 6, w, d, n, cloth(ROBE, base=2.2, folds=1)) for x, y, w, d, n in ((-8, -5, 5, 4, 6), (-2, -5, 6, 3, 3), (5, -5, 4, 6, 8), (-8, 0, 3, 5, 3), (-4, 3, 7, 2, 7), (4, 2, 5, 3, 4))], (-6.5, -3.5, 6.4, 14, 7, 1, flat((10, 8, 12))))
def nib(p):
    """Bright gold, and shining a little: the pen's point is what there is to watch."""
    return pick(hexes('b8842c e0ac40 ffd878 fff0b8'), 1.6 + p.light + p.r.uniform(-.3, .5)), True


FINGERS = dict(index=(5.6, 10, 8, 6), middle=(1.2, 11, 8, 6), ring=(-3.2, 10, 8, 6), little=(-7, 8, 6, 5))
for n, (x, a, b, c) in FINGERS.items():
    h.part(n, 'hand', (x, -.6, -18), (-2, -2, -a, 4, 4, a + 2, fine), (-2.3, -2.4, -2, 4.6, 4, 4, fine))
    h.part(n + '_b', n, (0, 0, -a), (-1.7, -1.7, -b, 3.4, 3.4, b + 1, fine))
    h.part(n + '_c', n + '_b', (0, 0, -b), (-1.5, -1.5, -c, 3, 3, c + 1, inked(fine, -c * .45, 4) if n in ('index', 'middle') else fine), (-1, -1.9, -c - .4, 2, 1, 3, flat(CLAY[5] if n in ('ring', 'little') else INK[3])))
h.part('thumb', 'hand', (8, 1, -5), (-2.4, -2, -9, 4.8, 4.4, 11, fine), rot=(14, -10, 0))
h.part('thumb_b', 'thumb', (0, 0, -9), (-2, -1.8, -9, 4, 3.6, 10, inked(fine, -3)), (-1.4, -2.3, -9.4, 2.6, 1, 4, flat(INK[3])))
m = turn(*SET)
GRIP = (0, 24 - 10, 5.6)
h.part('pen', 'hand', back(m, less(GRIP, HOLD)), (-.9, -30, -.9, 1.8, 36, 1.8, flat(PAPER[3], 10)), (-1.5, .6, -1.5, 3, 2, 3, metal(BRASS, base=2.6)), (-1.1, 2.4, -1.1, 2.2, 6.4, 2.2, nib), (-.6, 8.6, -.6, 1.2, 3, 1.2, nib), (-.5, -40, .4, 1, 25, 6, feathers(PAPER, base=2.6, w=2, h=3)), (-.5, -37, -4, 1, 19, 4, feathers(PAPER, base=2, w=2, h=3)), rot=angles(mul(flip(m), turn(-29, 0, 0))))
GRASP = dict(index=(26, 10, 0), index_b=(26, 0, 0), index_c=(6, 0, 0), middle=(40, 4, 0), middle_b=(36, 0, 0), middle_c=(16, 0, 0), ring=(52, 0, 0), ring_b=(54, 0, 0), ring_c=(26, 0, 0), little=(56, 0, 0), little_b=(56, 0, 0), little_c=(30, 0, 0), thumb=(6, 14, 0), thumb_b=(16, 16, 0))


def H(by=(0, 0, 0), r=(0, 0, 0), curl=0, grip=0, pen=(0, 0, 0), penby=(0, 0, 0), cuff=(0, 0, 0), spread=0, **more):
    """curl: the two fingers that don't hold the pen, more or less. grip: the ones that do."""
    p = dict(GRASP)
    for i, n in enumerate(('index', 'middle', 'ring', 'little')):
        c = grip if i < 2 else curl
        x, y, z = p[n]
        p[n] = (x + c, y + spread * (1.5 - i), z)
        p[n + '_b'] = (p[n + '_b'][0] + c * .8, 0, 0)
    p['thumb'] = (6 + grip * .5, 14, 0)
    return p | {'hand': {'r': r, 'p': by}, 'pen': {'r': pen, 'p': penby}, 'cuff': cuff} | more


def ho(name, seconds, keys, **more):
    h.move(name, seconds, [(t, H(**k)) for t, k in keys], **more)


ho('IDLE', 3.6, [(0, dict(by=(0, 7, 0), r=(-3, 0, 0))), (.6, dict(by=(-.6, 8, 0), r=(-4, 0, 1), curl=-4, grip=1)), (.8, dict(by=(-.6, 7.4, 0), r=(-2, 0, 1), curl=2)), (1.5, dict(by=(.4, 9, .6), r=(-7, 2, 0), curl=-10, grip=-1)), (2.2, dict(by=(.8, 8, 0), r=(-4, 3, -1), curl=0, cuff=(3, 0, 0))), (2.4, dict(by=(.8, 6, -.4), r=(0, 3, -1), curl=3, grip=2)), (2.7, dict(by=(.4, 7.6, 0), r=(-4, 1, 0), curl=-5)), (3.6, dict(by=(0, 7, 0), r=(-3, 0, 0)))], loop=True)
ks = []
for i in range(25):
    a = tau * i / 24
    up = max(0, sin(a * 2 - .8) - .8) * 9
    ks.append((1.2 * i / 24, dict(by=(1.8 * sin(3 * a) + .8 * sin(5 * a), up + .1, 2.6 * cos(4 * a) + .8 * sin(a)), r=(2.4 * cos(4 * a), 3 * sin(3 * a + .4), 1.6 * sin(5 * a)), grip=3.5 * sin(4 * a + .6), curl=3 * sin(2 * a), cuff=(3 * cos(4 * a - .8), 3 * sin(3 * a - .6), 0))))
ho('WRITE', 1.2, ks, loop=True)
ho('STROKE', .9, [(0, dict(by=(0, 7, 0), r=(-3, 0, 0))), (.22, dict(by=(0, 15, 2), r=(-16, 0, 0), curl=-14)), (.3, dict(by=(0, 0, 0), r=(3, 0, 0), curl=10, grip=2)), (.4, dict(by=(0, -.4, 0), r=(5, 0, 0), curl=12, grip=4)), (.55, dict(by=(.6, 0, 0), r=(3, 4, 0), curl=8, grip=2)), (.9, dict(by=(0, 7, 0), r=(-3, 0, 0)))])
REAR = dict(by=(-5, 30, 8), r=(-52, -26, 24), curl=-26)
ho('SHAKE', 1.9, [(0, dict(by=(0, 7, 0), r=(-3, 0, 0))), (.4, dict(by=(-3, 20, 5), r=(-32, -14, 14), curl=-16)), (.76, REAR), (.82, dict(REAR, by=(-6, 31, 9), r=(-55, -29, 27))), (.92, dict(by=(8, 20, -6), r=(-2, 40, -34), curl=16, cuff=(0, -24, 0), pen=(0, 0, -12))), (1.02, dict(by=(11, 17, -6), r=(6, 52, -40), curl=20, cuff=(0, 18, 0))), (1.18, dict(by=(9, 18, -4), r=(0, 40, -30), curl=8, cuff=(0, -8, 0))), (1.5, dict(by=(3, 12, 0), r=(-10, 14, -10), curl=-8)), (1.9, dict(by=(0, 7, 0), r=(-3, 0, 0)))])
SHUT = dict(by=(0, 19, -26), r=(62, 0, 0), curl=20, grip=20, pen=(26, 0, 0))
ho('KNUCKLES', 3, [(3 * i / 8, dict(SHUT, by=(1.6 * sin(tau * i / 8), 19 + .8 * cos(tau * i / 8 * 2), -26), r=(62 + 2 * cos(tau * i / 8), 5 * sin(tau * i / 8 + .6), 0), curl=20 + (5 if i % 2 else 0))) for i in range(9)], loop=True)
ho('BLOTTED', 1.1, [(0, {}), (.1, dict(by=(0, 1, 2), r=(-6, 0, 6), curl=-24)), (.2, dict(by=(-4, 21, 12), r=(-34, -12, 14), curl=-44, spread=5)), (.38, dict(by=(-3, 18, 10), r=(-24, -8, 8), curl=-20, spread=2)), (.5, dict(by=(-3, 19, 10), r=(-26, 8, -6), curl=-8)), (.62, dict(by=(-3, 18, 9), r=(-24, -10, 6), curl=0)), (.76, dict(by=(-1, 13, 5), r=(-14, 6, 0), curl=6)), (1.1, dict(by=(0, 7, 0), r=(-3, 0, 0)))])
# The pen's own fall is worked out in the world and put back into the hand's, so that it goes on lying where it fell.
def lying(by, r, at, turned):
    """How the pen must be turned in a hand like that to be there, like that."""
    hm = turn(*(a + b for a, b in zip(SET, r)))
    ho_ = (HOLD[0] + by[0], HOLD[1] - by[1], HOLD[2] + by[2])
    base = h.parts['pen']
    p = less(back(hm, less(at, ho_)), base['at'])
    a = angles(mul(flip(hm), turn(*turned)))
    return dict(pen=less(a, base['rot']), penby=(p[0], -p[1], p[2]))
FLOOR = ((9, 22.6, -2), (-88, 40, 0))
keys = [(0, dict(by=(0, 7, 0), r=(-3, 0, 0)))]
for t, by, r, curl, grip, pen in ((.3, (-1, 12, 2), (-14, 0, 6), -20, -14, None), (.42, (-1, 12, 2), (-14, 0, 6), -22, -26, ((1, 13, 3), (-44, 8, 0))), (.6, (-1, 12, 2), (-15, 0, 7), -20, -26, ((6, 19, 0), (-74, 26, 0))), (.72, (-1, 12, 2), (-14, 0, 7), -18, -24, FLOOR), (1.1, (-2, 9, 2), (-4, 0, 14), -10, -16, FLOOR), (1.4, (-6, -4, 0), (-14, 0, 60), -24, -20, FLOOR), (1.55, (-8, -26, -2), (-22, -6, 158), 6, 0, FLOOR), (1.68, (-8, -24, -2), (-22, -6, 164), -10, -14, FLOOR), (1.85, (-8, -26, -2), (-22, -6, 162), 2, -6, FLOOR), (2.2, (-8, -26, -2), (-22, -6, 162), 4, -4, FLOOR)):
    keys.append((t, dict(by=by, r=r, curl=curl, grip=grip, **(lying(by, r, *pen) if pen else {}))))
# From here on it's one key every twentieth of a second, or it would swim.
dense = [k for k in keys if k[0] <= .3]
late = [k for k in keys if k[0] >= .3]
for (a, p), (b, q) in zip(late, late[1:]):
    n = max(1, round((b - a) / .05))
    for i in range(1, n + 1):
        f = i / n
        mix = lambda u, v: tuple(x + (y - x) * f for x, y in zip(u, v))
        k = dict(by=mix(p['by'], q['by']), r=mix(p['r'], q['r']), curl=p['curl'] + (q['curl'] - p['curl']) * f, grip=p['grip'] + (q['grip'] - p['grip']) * f)
        if a >= .72: k |= lying(k['by'], k['r'], *FLOOR)
        elif 'pen' in p: k |= dict(pen=mix(p['pen'], q['pen']), penby=mix(p['penby'], q['penby']))
        elif 'pen' in q: k |= dict(pen=mix((0, 0, 0), q['pen']), penby=mix((0, 0, 0), q['penby']))
        dense.append((a + (b - a) * f, k))
h.move('DEATH', 2.2, smooth([(t, H(**k)) for t, k in dense]), ends=True)
h.settle('hand', but=('WRITE',), leave=('pen',))

# ==== Its left hand ====
w = Sculpt('AmanuensisLeft', 'hod/amanuensis_left', seed=932, note='A hand for leaning on.')
broad = clay(CLAY, base=2.9, rough=1)


def scarred(p):
    """Its palm. Somebody has asked it for its hand before."""
    if p.face == 'bottom':
        a, b = p.X + p.Z * .5, p.Z - p.X * .45
        if abs(a - 3 * sin(b * .2)) < 1.1 and abs(b) < 17: return pick(CLAY, .4)
        if abs(a - 3 * sin(b * .2)) < 2.2 and abs(b) < 18: return pick(CLAY, 4.6)
        if abs(b + 6 - (a * .12) ** 2) < .8: return pick(CLAY, 1)
        return clay(CLAY, base=4.4, rough=.8)(p)
    return broad(p)


w.part('hand', None, (0, 14, 22), (-20, -6, -41, 40, 12, 24, scarred), (-18, -7, -20, 36, 13, 18, scarred), (-12, -6, -4, 24, 11, 12, broad), (-16, -8, -38, 32, 3, 26, broad))
w.part('cuff', 'hand', (0, 0, 7), (-15, -9, 0, 30, 16, 6, cloth(ROBE, base=2.8, folds=1, down=.3)), *[(x, y, 5, a, b, n, cloth(ROBE, base=2.2, folds=1)) for x, y, a, b, n in ((-15, -9, 9, 7, 6), (-5, -9, 11, 5, 3), (7, -9, 8, 9, 8), (-15, -1, 6, 8, 4), (-7, 3, 12, 4, 7), (6, 1, 9, 6, 5))], (-13, -7, 5.4, 26, 12, 1, flat((10, 8, 12))))
W = dict(index=(-14.5, 17, 13, 10), middle=(-4.8, 18, 15, 11), ring=(4.8, 17, 14, 10), little=(14.3, 14, 10, 9))
for n, (x, a, b, c) in W.items():
    w.part(n, 'hand', (x, -1, -39), (-4.5, -4.5, -a, 9, 9, a + 4, broad), (-5, -5.6, -3, 10, 6, 7, broad))
    w.part(n + '_b', n, (0, 0, -a), (-4.2, -4.2, -b, 8.4, 8, b + 2, broad))
    w.part(n + '_c', n + '_b', (0, 0, -b), (-3.8, -3.8, -c, 7.6, 7.4, c + 2, broad), (-2.6, -4.6, -c - .6, 5, 1, 6, flat(CLAY[5], 6)))
w.part('thumb', 'hand', (-18, 1, -12), (-5, -4.5, -17, 10, 9, 21, broad), rot=(4, 44, 0))
w.part('thumb_b', 'thumb', (0, 0, -16), (-4.4, -4, -14, 8.6, 8, 16, broad), (-2.6, -4.8, -14.6, 5, 1, 7, flat(CLAY[5], 6)), rot=(0, -18, 0))


def W_(by=(0, 0, 0), r=(-7, 0, 0), curl=(16, 14, 8), spread=0, each=(0, 0, 0, 0), thumb=(4, 0, 0), thumb_b=6, cuff=(0, 0, 0)):
    p = {'hand': {'r': r, 'p': by}, 'thumb': thumb, 'thumb_b': (thumb_b, 0, 0), 'cuff': cuff}
    for i, n in enumerate(W):
        p[n] = (curl[0] + each[i], -spread * (i - 1.5), 0)
        p[n + '_b'] = (curl[1] + each[i] * .6, 0, 0)
        p[n + '_c'] = (curl[2] + each[i] * .3, 0, 0)
    return p


def wo(name, seconds, keys, **more):
    w.move(name, seconds, smooth([(t, W_(**k)) for t, k in keys]), **more)


tap = lambda v: dict(each=(v, 0, 0, 0))
wo('IDLE', 6, [(0, {}), (1.2, dict(r=(-7.6, 0, .6), each=(0, 1, 1, 0))), (2.2, dict(r=(-7, 0, 0))), (2.4, tap(-22)), (2.5, tap(0)), (2.65, {}), (2.8, tap(-20)), (2.9, tap(0)), (3.3, {}), (3.5, tap(-26)), (3.6, tap(1)), (4.6, dict(r=(-8, 0, -.8), each=(0, 0, -2, -4), cuff=(2, 0, 0))), (6, {})], loop=True)
FLAT = dict(r=(0, 0, 0), curl=(1, 1, 1), spread=5, thumb=(-3, 6, 0), thumb_b=0)
wo('UNSLEEVE', 2.1, [(0, dict(by=(0, 3, 74), curl=(66, 70, 40), thumb=(30, -40, 0), thumb_b=30)), (.4, dict(by=(0, 4, 60), curl=(60, 66, 36), thumb=(30, -36, 0), thumb_b=30, each=(-14, 0, 0, 0))), (.9, dict(by=(0, 5, 32), curl=(34, 44, 24), thumb=(18, -20, 0), thumb_b=20, each=(-24, -12, 0, 6))), (1.25, dict(by=(0, 9, 6), r=(-14, 0, 0), curl=(4, 6, 4), spread=7, thumb=(-6, 8, 0), each=(-10, -6, -4, 0))), (1.45, dict(FLAT, spread=7)), (1.65, FLAT), (2.1, {})])
wo('SAG', 2.1, [(0, {}), (.4, dict(r=(-12, 0, 0), curl=(20, 18, 10))), (.8, dict(FLAT, by=(0, 0, -2))), (1.05, dict(FLAT, spread=7, by=(0, 0, -3), r=(2, 0, 0))), (1.3, dict(FLAT, spread=6, by=(0, 0, -3), r=(0, 0, 3))), (1.55, dict(FLAT, spread=6, by=(0, 0, -3), r=(0, 0, -3))), (2.1, {})])
CUP = dict(r=(-4, 0, 0), curl=(46, 34, 14), thumb=(48, -10, 0), thumb_b=18)
wo('CUP', 3.4, [(0, CUP), (.9, dict(CUP, r=(-5, 0, 2), curl=(48, 34, 15))), (1.7, dict(CUP, r=(-4, 2, 0), curl=(45, 36, 14), each=(0, 0, 0, -3))), (2.5, dict(CUP, r=(-3, 0, -2), curl=(47, 35, 14), each=(-3, 0, 0, 0))), (3.4, CUP)], loop=True)
UP = dict(by=(0, 58, 10), r=(-34, 0, 0), curl=(-10, -6, -4), spread=8, thumb=(-20, 10, 0), thumb_b=-8)
wo('PALM', 1.6, [(0, {}), (.2, dict(by=(0, 16, 4), r=(-18, 0, 0), curl=(24, 24, 14))), (.48, dict(UP, by=(0, 54, 9))), (.6, UP), (.68, dict(FLAT, spread=9, curl=(-3, -3, -2))), (.76, dict(FLAT, spread=9, curl=(2, 1, 0), by=(0, 1.4, 0))), (.86, dict(FLAT, spread=8)), (1.15, dict(FLAT, spread=6)), (1.6, {})])
OVER = dict(by=(-3, 2, 0), r=(5, 0, 180), curl=(24, 30, 22), thumb=(10, 0, 0), thumb_b=20)
wo('DEATH', 2.1, [(0, {}), (.3, dict(FLAT, spread=8, r=(3, 0, 0))), (.6, dict(by=(4, 18, 2), r=(-10, 0, 36), curl=(26, 20, 12))), (.95, dict(by=(5, 30, 2), r=(-6, 0, 104), curl=(14, 12, 8))), (1.15, dict(by=(0, 14, 0), r=(2, 0, 156), curl=(4, 8, 6))), (1.27, dict(OVER, curl=(-4, 0, 0), thumb_b=0)), (1.5, dict(OVER, curl=(16, 18, 12))), (1.8, OVER), (2.1, OVER)], ends=True)
w.settle('hand', stick=('IDLE', 'SAG', 'CUP', 'DEATH', 'UNSLEEVE'))
MADE = [s, h, w]
