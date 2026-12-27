"""The Astrologer: he looked at the stars until they burned his eyes out. Thin, his head tipped back, one arm too long, and the figures he
draws with his whole body stitched on his robe. Places are given in blocks from his feet (left, up, forward)."""
import math

from limbs import Limbs, smooth
from sculpt import *

NIGHT = hexes('070a16 0e1428 17203e 223059 314377 465b94')
DEEP = hexes('05060c 0b0e18 141826 1f2536 2d3548')
GOLD = hexes('4a3410 7e5c1e b88a34 e0b858 f8e29a')
SKIN = hexes('4c443c 776b5e a39584 c6b9a4 ddd2bc eee7d6')
BURNT = hexes('080506 160c0c 2a1614 46241c 6b3a28')
BEARD = hexes('77766e 9d9c92 c0bfb4 dcdbd0 f2f1e8')
BRASS = hexes('33240e 5e451c 8f6c2e bd9544 e6c878')
WOOD = hexes('1c1510 32261a 4c3a28 6a543a')
B = 16


def robe(p, of=cloth(NIGHT, folds=1.1)):
    """Night-blue, with stars sewn on it here and there, and a gold hem."""
    if p.face not in ('top', 'bottom'):
        n = (p.X * 73 + p.Y * 179 + p.Z * 283) % 61
        if n == 0: return GOLD[4]
        if n in (20, 41): return NIGHT[5]
    return of(p)


def hem(p):
    if p.face not in ('top', 'bottom') and p.y >= p.h - 3: return GOLD[2 + (p.round % 4 == 0) + (p.round % 4 == 2) * -1] if p.y != p.h - 2 else (GOLD[4] if p.round % 4 == 0 else NIGHT[1])
    return robe(p)


sleeve = cloth(NIGHT, folds=1.3)
bony = skin(SKIN, base=3.2, rough=.7)
trim = metal(GOLD)
brass = metal(BRASS, stain=hexes('2c4a3c 4a6a54'))
s = Sculpt('Astrologer', 'chokmah/astrologer', seed=38, note='A blind man in the night sky, looking up.')
# The bottom of his robe stays where it is, whatever the rest of him does.
s.part('hem', None, (0, 24, 0), (-9, -11, -7.5, 18, 11, 15, hem), (-10, -5, -8.5, 20, 5, 17, hem), (-4, -1.5, -10, 3, 2, 4, flat(DEEP[1])), (1, -1.5, -10, 3, 2, 4, flat(DEEP[1])))
s.part('body', None, (0, 0, 0), (-7.5, -2, -6, 15, 9, 12, robe), (-8.5, 5, -7, 17, 11, 14, robe), (-7, -2.5, -5.5, 14, 2, 11, trim))
s.part('sash', 'body', (3, -1, -6), (-2, 0, -.6, 4, 15, 1, cloth(DEEP, folds=.8)), (-2, 13, -.7, 4, 2, 1, trim), rot=(-4, 0, 0))
s.part('chest', 'body', (0, -2, 0), (-6.5, -17, -4.5, 13, 17, 9, robe), (-1, -17, -5, 2, 17, 1, trim), (-8.5, -18, -5, 17, 4, 10, cloth(DEEP, folds=.6)), (-9, -14.5, -5.4, 18, 1, 10.8, trim))
# Three of the four figures are sewn down the front of him: dots of gold and a thread between them.
s.paint('chest', 0, 'front', 0, 0, ['.............', '.............', '.............', '.g.....g.....', '.t....t......', '.t...g..g.g..', '.tt....t.t...', '..g...g......', '.............', '.........g...', '........t....', '..g....g.....', '...t..t..t...', '....tg....g..', '.............', '..g..g...g...'], {'g': GOLD[4], 't': NIGHT[5]})
s.part('neck', 'chest', (0, -17, .5), (-2, -4, -2, 4, 5, 4, bony), rot=(-20, 0, 0))


def face(p):
    t = 3.4 + p.light + .6 * p.noise(p.X, p.Y, p.Z, 2.5)
    return pick(SKIN, t)


# His eyes ran, once.
s.part('head', 'neck', (0, -3.5, 0), (-4, -8, -4, 8, 9, 8, face), (-1, -5, -5.4, 2, 4, 2, skin(SKIN, base=3.8)), (-4.6, -5, -1, 1, 3, 2, bony), (3.6, -5, -1, 1, 3, 2, bony), (-4.4, -4, 0, 8.8, 6, 4.6, fur(BEARD, base=2)), rot=(-14, 0, 0))
s.paint('head', 0, 'front', 0, 0, ['........', '........', '.dd..dd.', 'dkkddkkd', 'dkkddkkd', '.kb..bk.', '.b....k.', '.b....b.', '..mmmm..'], {'k': BURNT[0], 'd': BURNT[3], 'b': BURNT[1], 'm': (70, 34, 30)})
s.part('beard', 'head', (0, .5, -3.5), (-3.5, -1, -1, 7, 6, 3, fur(BEARD, base=2.6)), (-2.5, 4, -.8, 5, 6, 2, fur(BEARD, base=2.8, ragged=2)), (-1.5, 9, -.6, 3, 5, 2, fur(BEARD, base=3, ragged=3)))
# A cap, and round it the rings of a little sky that still go round.
s.part('cap', 'head', (0, -8, 0), (-4.5, -2, -4.5, 9, 3, 9, cloth(DEEP, folds=.5)), (-4.8, .4, -4.8, 10, 1, 10, trim), (-3, -4, -3, 6, 2, 6, cloth(DEEP, folds=.5)), (-.5, -10, -.5, 1, 7, 1, brass), (-1, -11, -1, 2, 2, 2, trim))
ring = lambda r, mat: ((-r, -.5, -r, 2 * r, 1, 1, mat), (-r, -.5, r - 1, 2 * r, 1, 1, mat), (-r, -.5, -r + 1, 1, 1, 2 * r - 2, mat), (r - 1, -.5, -r + 1, 1, 1, 2 * r - 2, mat))
s.part('ring_0', 'cap', (0, -3, 0), *ring(7, brass), rot=(0, 0, 23))
s.part('ring_1', 'cap', (0, -3, 0), *ring(6, brass), rot=(62, 0, 0))
s.part('star', 'ring_0', (6.5, 0, 0), (-1, -1, -1, 2, 2, 2, lit(flat((255, 236, 170)))))
UPPER, LOWER, LONG_UPPER, LONG_LOWER = 11, 11, 17, 18
s.part('arm_left', 'chest', (7.5, -15.5, 0), (-2.5, -1.5, -2.5, 5, 13, 5, sleeve))
s.part('fore_left', 'arm_left', (0, 11, 0), (-2, -1, -2, 4, 7, 4, sleeve), (-3, 4, -3, 6, 6, 6, sleeve), (-3.2, 9, -3.2, 6.4, 1, 6.4, trim), (-1, 6, -1, 2, 6, 2, bony))
s.part('hand_left', 'fore_left', (0, 11.5, 0), (-1, -.5, -1.5, 2, 3, 3, bony))
s.part('arm_right', 'chest', (-7.5, -15.5, 0), (-2.5, -1.5, -2.5, 5, 19, 5, sleeve))
s.part('fore_right', 'arm_right', (0, 17, 0), (-2, -1, -2, 4, 9, 4, sleeve), (-3.5, 6, -3.5, 7, 7, 7, sleeve), (-3.7, 12, -3.7, 7.4, 1, 7.4, trim), (-1, 8, -1, 2, 11, 2, bony))
s.part('hand_right', 'fore_right', (0, 18.5, 0), (-1, -.5, -2, 2, 4, 4, bony))
for side, k, far in (('left', 1, 2.4), ('right', -1, 4)):
    for i in range(4):
        s.part(f'finger_{side}_{i}', f'hand_{side}', (0, 2 if k > 0 else 3, (-1.2 if k > 0 else -1.6) + i * (.8 if k > 0 else 1.05)), (-.5, 0, -.5, 1, round(far + (i in (1, 2))), 1, bony), rot=(4 * (i - 1.5), 0, 0))
        s.part(f'tip_{side}_{i}', f'finger_{side}_{i}', (0, far + (i in (1, 2)), 0), (-.5, -.2, -.5, 1, round(far), 1, skin(SKIN, base=2)))
    s.part(f'thumb_{side}', f'hand_{side}', (0, .5, -1.5), (-.5, 0, -.5, 1, 3 if k > 0 else 4, 1, bony), rot=(-42, 0, 0))
# What he sighted along, when he could: a rod, and a slot to look through that has nothing in it.
s.part('rod', 'hand_right', (0, 1.5, 0), (-.5, -22, -.5, 1, 38, 1, wood(WOOD)), (-1, 14, -1, 2, 3, 2, brass), (-1, -24, -1, 2, 3, 2, brass), (-2, -31, -.5, 1, 7, 1, brass), (1, -31, -.5, 1, 7, 1, brass), (-1, -31, -.5, 2, 1, 1, brass), (-1, -25, -.5, 2, 1, 1, brass), (-3, -20, -.5, 6, 1, 1, brass), (-1, -5, -1, 2, 1, 2, brass), (-1, 2, -1, 2, 1, 2, brass))

HIP = 26
R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', UPPER, LOWER, (1, -.8, -.5), False), 'right': ('arm_right', 'fore_right', 'hand_right', LONG_UPPER, LONG_LOWER, (-1, -.6, -.6), False),
}, dict(left=(0, 0, 0), right=(0, 0, 0)))
V = lambda x, y, z, *turned, **k: {'to': (x * B, y * B, z * B), **({'turn': (*turned, 0, 0, 0)[:3]} if turned else {}), **k}
UPRIGHT = dict(left=V(.55, 1.55, .5, -20, -70, 0), right=V(-.75, 1.35, .75, 0, 0, 0))


def P(down=0, sway=0, turned=0, nod=0, twist=0, bow=0, back=0, tilt=0, look=0, fingers=(14, 60), spread=0, ring=0, beard=0, sash=0, **k):
    """down: how far he's sunk, in units. bow: forward from the waist. back: how much further his head's tipped back. ring: how far the little sky has gone round."""
    k = {**UPRIGHT, **k}
    p = R.pose(**k, body={'r': (nod, turned, sway), 'p': (0, 24 - (24 + HIP) + 24 - down + 0, 0)} if False else {'r': (nod, turned, sway), 'p': (0, -down, 0)}, chest=(bow, twist, -sway * .5), neck=(-bow * .4 - back * .4, look * .4, tilt * .4), head=(-bow * .4 - back * .6, look * .6, tilt * .6))
    p['hem'] = (0, turned * .5, 0)
    p['beard'] = (max(-20, min(75, 24 + bow * -.2 + back * .8 + beard)), 0, -tilt * .6)
    p['ring_0'], p['ring_1'] = (0, ring, 0), (0, -ring * 1.0, 0)
    p['sash'] = (max(-30, -bow * .5 - nod + sash), 0, 0)
    for side, sgn, c in (('left', 1, fingers[0]), ('right', -1, fingers[1])):
        for i in range(4):
            p[f'finger_{side}_{i}'] = (spread * (i - 1.5), 0, c * sgn)
            p[f'tip_{side}_{i}'] = (0, 0, c * 1.2 * sgn)
        p[f'thumb_{side}'] = (0, 0, c * .6 * sgn)
    return p


s.parts['body']['at'] = (0, 24 - HIP, 0)


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


wave = lambda seconds, n, of: [(seconds * i / n, of(2 * math.pi * i / n)) for i in range(n + 1)]
sin, cos = math.sin, math.cos
# At the great lens: both hands on it, and his face where his eye would be.
go('LENS', 6, wave(6, 8, lambda a: dict(left=V(.45, 2.75, .95 + .02 * sin(a), 60, -60, 0), right=V(-.4, 2.8, 1.05, 60, 60, 0), bow=8 + sin(a), back=-6 + 2 * sin(a), tilt=5 * sin(a), fingers=(30 + 10 * sin(2 * a), 30 - 10 * sin(2 * a)))), loop=True)
# His fingers walk about on the chart in the floor... or on the air above it. He never stops listening.
CHART = dict(right=V(-.7, .75, 1.15, -30, 0, 0), bow=16, fingers=(14, 10), spread=8)
go('READS', 5, wave(5, 10, lambda a: {**CHART, 'right': V(-.7 + .22 * sin(a), .72 + .05 * abs(sin(5 * a)), 1.15 + .14 * cos(a), -30, 0, 0), 'bow': 16 + 2 * sin(a), 'tilt': 9 * sin(a + 1), 'look': 14 * sin(a), 'fingers': (14, 10 + 9 * sin(5 * a)), 'ring': 0, 'sway': 1.5 * sin(a), 'beard': 3 * sin(a)}), loop=True)
go('LISTENS', 4, wave(4, 8, lambda a: dict(sway=2.4 * sin(a), tilt=14 * sin(a), look=22 * sin(a), back=6 * cos(a), right=V(-.8 + .1 * sin(a), 1.35, .8, 0, 0, 0), left=V(.7 + .1 * sin(a), 2 + .12 * cos(a), .95, -60, -30, 0), fingers=(14 + 8 * sin(2 * a), 60), beard=4 * sin(a), sash=3 * sin(a))), loop=True)
go('WAKES', 3.5, [(0, dict(left=V(.45, 2.75, .95, 60, -60, 0), right=V(-.4, 2.8, 1.05, 60, 60, 0), bow=8, back=-6)), (.6, dict(left=V(.5, 2.5, .9), right=V(-.6, 2.2, 1), bow=4, look=34, tilt=12, fingers=(20, 20))), (1.2, dict(left=V(.6, 2, 1.1, -70, 0, 0), right=V(-.7, 1.6, 1.3, -70, 0, 0), look=40, back=-12, tilt=18, fingers=(6, 6), spread=14)), (1.9, dict(left=V(1.2, 3.1, .5, -150, 0, 20), right=V(-1.5, 3.9, .5, -150, 0, -20), back=16, fingers=(4, 4), spread=14, ring=60)), (2.7, dict(left=V(1.3, 3.2, .4, -155, 0, 20), right=V(-1.6, 4.1, .3, -155, 0, -20), back=22, fingers=(2, 2), spread=18, ring=220, sway=2)), (3.5, dict(ring=360))])

# Hand over hand he finds the ring, and at 1.5 all of him goes into it. It locks at 2.3.
reach = lambda y, z=.6: V(-.45, y, z, 170, 0, 0)
go('TURN', 2.9, [(0, {}), (.35, dict(left=V(.4, 3.5, .5, 170, 0, 0), right=reach(4), back=6, fingers=(10, 10))), (.7, dict(left=V(.4, 3.5, .5, 170, 0, 0), right=reach(4.2), back=8, fingers=(70, 70), sway=-3)), (1.05, dict(left=V(.4, 3.6, .5, 170, 0, 0), right=reach(4.1), back=10, bow=-8, fingers=(74, 74), sway=4, twist=10)), (1.5, dict(left=V(.4, 3.5, .3, 170, 0, 0), right=reach(4, .3), bow=-12, back=6, fingers=(78, 78), twist=22, turned=8)),
                 (1.8, dict(left=V(.2, 2.9, .9, 150, 0, 0), right=V(-.5, 3.2, 1, 150, 0, 0), bow=8, down=4, fingers=(78, 78), twist=-14, turned=-6, ring=90, sash=-14)), (2.1, dict(left=V(-.1, 2.3, 1, 130, 0, 0), right=V(-.7, 2.5, 1.3, 130, 0, 0), bow=22, down=7, fingers=(78, 78), twist=-32, turned=-14, ring=200)), (2.3, dict(left=V(-.1, 2.15, 1, 130, 0, 0), right=V(-.7, 2.3, 1.3, 130, 0, 0), bow=27, down=8, fingers=(78, 78), twist=-36, turned=-16, ring=262)), (2.38, dict(left=V(0, 2.4, 1, 130, 0, 0), right=V(-.7, 2.6, 1.3, 130, 0, 0), bow=20, down=5, fingers=(60, 60), twist=-30, turned=-14, ring=270)), (2.9, dict(ring=270))], ends=True)

# ---- The figures ----
POINT = dict(fingers=(14, 6), spread=5)
SONG = lambda i: dict(tilt=5 * (-1) ** i, back=10 + 3 * (-1) ** i, beard=5 * (-1) ** i)


def belt(name, held):
    """One arm, pulled level across the whole of him. It shuts at 1.5, and falls 0.8 seconds later."""
    k = [(0, {}), (.3, dict(**POINT, right=V(-2, 2.25, .5, -90, 60, 0), twist=-20, turned=-10, back=8)), *((.3 + .4 * i, {**POINT, **SONG(i), 'right': V(-2 + 1.25 * i, 2.35, .6 + .75 * sin(i * math.pi / 3), -90, 60 - 40 * i, 0), 'twist': -26 + 18 * i, 'turned': -12 + 8 * i}) for i in range(1, 4))]
    over = dict(right=V(1.75, 2.35, .7, -90, -60, 0), twist=30, turned=14)
    k += [(1.7, {**POINT, **over, 'back': 16, 'fingers': (14, 74)}), (2.2, {**POINT, **over, 'back': 18, 'fingers': (14, 80)})]
    if held:
        # The arm stays out, and the bar comes round with it.
        k += [(2.35, {**POINT, **over, 'back': 6, 'fingers': (14, 2)}), (2.7, {**POINT, 'right': V(.9, 2.2, 1.7, -90, -20, 0), 'twist': 6, 'turned': 0, 'back': 8, 'fingers': (14, 2)}), (3.4, {**POINT, 'right': V(-1.5, 2.2, 1.6, -90, 30, 0), 'twist': -34, 'turned': -20, 'back': 8, 'fingers': (14, 2), 'sash': 12}), (3.7, {**POINT, 'right': V(-1.8, 2, 1.2, -90, 50, 0), 'twist': -38, 'turned': -22}), (4.2, {})]
        go(name, 4.2, k)
    else:
        k += [(2.32, dict(right=V(1.2, .95, .9, -40, -40, 0), twist=24, bow=20, down=3, fingers=(14, 80), back=-8, sash=-12)), (2.6, dict(right=V(1.1, .9, .9, -40, -40, 0), twist=22, bow=18, fingers=(14, 80), down=2)), (3.1, {})]
        go(name, 3.1, k)


belt('BELT', False)
belt('SWORD', True)
# Low, and round, and heavy, as if it had to be dragged there. Shuts at 2, falls at 2.8, and then her sons, 0.7 apart.
def bear(i):
    a = math.radians(-40 + 58 * i)
    r = V(-1.5 * cos(a) + .1, .55 + .55 * i, .55 + 1.35 * sin(max(0, a)), -50 - 16 * i, 60 - 34 * i, 0)
    return {**SONG(i), 'right': r, 'left': V(r['to'][0] / B + .55, r['to'][1] / B + .35, r['to'][2] / B - .15), 'bow': 40 - 11 * i, 'down': 9 - 2.6 * i, 'twist': -34 + 21 * i, 'turned': -14 + 9 * i, 'fingers': (40, 40)}


go('BEAR', 5.6, [(0, {}), *((.35 + .55 * i, bear(i)) for i in range(4)), (2.6, {**bear(3), 'back': 16, 'fingers': (74, 74)}), (2.82, dict(right=V(.3, .5, 1.6, -40, 0, 0), left=V(.7, .8, 1.2), bow=46, down=11, back=-10, fingers=(80, 80), sash=-20)),
                 *((2.82 + .7 * j + d, dict(right=V(.3 - .55 * j, y, 1.55, -40, 0, 0), left=V(.7, 1.2, 1), bow=w, down=q, twist=-9 * j, back=-6, fingers=(60, 60))) for j in (1, 2) for d, y, w, q in ((-.3, 1.5, 26, 4), (0, .6, 42, 9))), (4.92, dict(right=V(-1.35, .6, 1.4, -40, 20, 0), left=V(.6, 1.2, 1), bow=40, down=8, twist=-28, fingers=(60, 60))), (5.6, {})])
# Both hands set four corners, one and one and one and one. Shuts at 2.5, falls at 3.3.
corner = lambda l, r, **k: dict(left=V(1.25, l, .75, -90 if l < 2 else -140, 0, 0), right=V(-1.6, r, .8, -90 if r < 2 else -140, 0, 0), fingers=(4, 4), spread=12, **k)
go('CHAMBERS', 4.2, [(0, {}), (.45, corner(3.2, 2, sway=3, twist=-8, **SONG(0))), (.6, corner(3.05, 2, sway=3, twist=-8, **SONG(0))), (1.1, corner(3.05, 3.7, sway=-3, twist=8, **SONG(1))), (1.25, corner(3.05, 3.5, sway=-3, twist=8, **SONG(1))), (1.75, corner(1.05, 3.5, sway=3, twist=-10, bow=8, **SONG(0))), (1.9, corner(.95, 3.5, sway=3, twist=-10, bow=10, **SONG(0))), (2.4, corner(.95, .9, bow=16, back=12)), (2.55, corner(.95, .8, bow=18, back=14)),
                     (3.1, corner(1.7, 1.9, bow=-6, back=22)), (3.32, dict(left=V(.25, 2.05, 1.05, -90, 0, 0), right=V(-.25, 2.1, 1.1, -90, 0, 0), fingers=(4, 4), bow=14, back=-4, down=3, sash=-12)), (3.7, dict(left=V(.25, 2, 1.05, -90, 0, 0), right=V(-.25, 2.05, 1.1, -90, 0, 0), fingers=(4, 4), bow=12, down=2)), (4.2, {})])
# A shut fist, up and up, seven notes of it; and at 4.3 it opens.
go('SEVEN', 5.4, [(0, {}), (.4, dict(right=V(-.4, 2.3, .9, 90, 0, 0), left=V(.3, 1.9, .9, -90, -60, 0), fingers=(30, 84), bow=12, back=4)), *((.5 + .5 * i, dict(right=V(-.45, 2.4 + .3 * i, .8 - .06 * i, 150 + 4 * i, 0, 0), left=V(.35, 1.9 + .06 * i, .85, -90, -60, 0), fingers=(30, 84), bow=10 - 2.4 * i, back=5 + 4 * i, down=4 - .9 * i, tilt=5 * (-1) ** i, beard=5 * (-1) ** i, ring=30 * i)) for i in range(7)),
                  (3.8, dict(right=V(-.45, 4.35, .3, 176, 0, 0), left=V(.45, 1.7, .7), fingers=(30, 88), bow=-8, back=32, ring=200, down=-1)), (4.28, dict(right=V(-.45, 4.4, .25, 176, 0, 0), left=V(.45, 1.7, .7), fingers=(30, 90), bow=-9, back=34, ring=230, down=-1.5)), (4.36, dict(right=V(-.5, 4.3, .5, 178, 0, 0), left=V(.9, 1.5, .3), fingers=(4, -16), spread=26, bow=-2, back=26, ring=250, sash=8)), (4.7, dict(right=V(-.6, 3.9, .9, 170, 0, 0), left=V(.9, 1.5, .3), fingers=(4, -12), spread=26, back=20, ring=300)), (5.4, dict(ring=360))])
# He reaches for it and it isn't there.
go('LOST', 4, [(0, dict(right=V(-.8, 3.8, .8, 170, 0, 0), fingers=(14, 6), back=18)), (.35, dict(right=V(-.9, 4.1, .8, 170, 0, 0), fingers=(14, 30), back=20, look=-10)), (.7, dict(right=V(-1.3, 3.9, .9, 170, 0, -10), fingers=(14, 4), spread=14, back=16, look=-24)), (1.1, dict(right=V(-.6, 4, 1, 170, 0, 10), fingers=(14, 40), back=14, look=8, left=V(.5, 2.3, .8))), (1.7, dict(right=V(-1.1, 3.4, 1.2, 150, 0, 0), left=V(.15, 2.85, .62, 170, -70, 0), fingers=(20, 20), back=-14, bow=8, tilt=8, down=2)),
               (2.4, dict(right=V(-1, 2.2, 1.2, -60, 0, 0), left=V(.12, 2.8, .66, 170, -70, 0), fingers=(30, 20), back=-26, bow=16, tilt=12, down=4, sway=-2)), (3, dict(right=V(-1, 2, 1.1, -60, 0, 0), left=V(.12, 2.75, .68, 170, -70, 0), fingers=(26, 24), back=-28, bow=18, tilt=-6, down=4, sway=2)), (3.5, dict(right=V(-.9, 1.8, 1), left=V(.3, 2.4, .8), fingers=(20, 40), back=-10, bow=8, down=1)), (4, {})])
# ---- Up close ----
go('ROD', 1.7, [(0, {}), (.2, dict(look=-30, tilt=16, right=V(-1.2, 1.9, .3, 0, 0, 30), twist=-20)), (.5, dict(look=-10, tilt=10, right=V(-1.9, 2.3, -.3, -20, 0, 80), twist=-46, turned=-16, bow=-4, down=2)), (.68, dict(right=V(-2, 2.2, 0, -40, 0, 86), twist=-48, turned=-18, down=3)), (.8, dict(right=V(.5, 1.6, 1.9, -86, -10, 0), twist=24, turned=14, bow=16, down=3, sash=-14, back=-4)), (.92, dict(right=V(1.6, 1.7, 1.1, -80, -80, 0), twist=46, turned=22, bow=14, down=2, back=-4)), (1.2, dict(right=V(1.4, 1.6, 1, -70, -70, 0), twist=38, turned=18, bow=8)), (1.7, {})])
go('HAND', 1.8, [(0, {}), (.35, dict(right=V(-.8, 2.4, .7, -60, 0, 0), fingers=(14, 40), look=0, back=-8, bow=4)), (1, dict(right=V(-.35, 2.05, 2.2, -88, 0, 0), fingers=(14, 0), spread=16, back=-14, bow=16, tilt=10)), (1.3, dict(right=V(-.35, 1.98, 2.25, -88, 0, 0), fingers=(14, 22), spread=6, back=-14, bow=17, tilt=10)), (1.8, {})])
go('SOUNDS', 2, wave(2, 12, lambda a: dict(right=V(-.9 + .5 * sin(a / 1), 1.25 + .3 * max(0, sin(3 * a)), 1.05, -8, 0, 0), bow=10, tilt=22, look=26 * sin(a), back=-4, twist=12 * sin(a), left=V(.75, 2.75, .25, 170, 30, 0), fingers=(24, 74))), loop=True)
# He takes hold of the Belt, and it comes apart in his hands.
go('LOOSENS', 3, [(0, {}), (.6, dict(left=V(.3, 2.6, 1, -90, -60, 0), right=V(-.3, 2.6, 1.05, -90, 60, 0), fingers=(76, 76), back=10)), (1.15, dict(left=V(.35, 2.65, 1, -90, -60, 0), right=V(-.35, 2.65, 1.05, -90, 60, 0), fingers=(80, 80), back=12, bow=-4, tilt=4)), (1.6, dict(left=V(.75, 2.6, .85, -90, -30, 0), right=V(-.9, 2.6, .95, -90, 30, 0), fingers=(80, 80), back=14, bow=-6, tilt=-4)), (2.2, dict(left=V(1.4, 2.8, .2, -120, 0, 30), right=V(-2, 2.9, .2, -120, 0, -30), fingers=(2, 2), spread=22, back=30, bow=-10, ring=120)), (2.6, dict(left=V(1.3, 2.7, .5, -100, 0, 20), right=V(-1.8, 2.7, .6, -100, 0, -20), fingers=(10, 10), spread=16, back=0, look=20, ring=260)), (3, dict(ring=360))])
go('PULL', 1.7, [(0, {}), (.3, dict(right=V(-.6, 3.9, .7, 172, 0, 0), fingers=(14, 6), spread=12, back=14)), (.75, dict(right=V(-.6, 4.15, .6, 172, 0, 0), fingers=(14, 80), back=20, bow=-6)), (1.0, dict(right=V(-.6, 4.1, .5, 172, 0, 0), fingers=(14, 84), back=18, bow=-8)), (1.2, dict(right=V(-.7, 1.05, 1.2, 60, 0, 0), fingers=(14, 84), back=-10, bow=30, down=6, sash=-16)), (1.35, dict(right=V(-.7, 1.1, 1.15, 60, 0, 0), fingers=(14, 84), back=-6, bow=27, down=5)), (1.7, {})])
# Feeling about in the sky for three that are near each other.
feel = lambda a: dict(right=V(-.85 + .75 * sin(a), 3.55 + .4 * cos(1 + a * 1.0), .9, 168, 0, 14 * sin(a)), left=V(.7 + .3 * sin(a + 2), 2.95 + .25 * sin(a), .85, 165, 0, 0), fingers=(12 + 10 * sin(2 * a), 12 + 12 * cos(2 * a)), spread=10, back=14, look=20 * sin(a), tilt=8 * cos(a), sway=2 * sin(a))
go('JOINS', 2.3, wave(2.3, 8, feel), loop=True)
go('FEELS', 2.4, [(0, {}), (.4, dict(down=11, bow=26, back=-10, right=V(-1.7, .5, .3, -60, 40, 0), left=V(.6, .35, .7, -60, 0, 0), fingers=(4, 4), spread=14, twist=-20)), (.95, dict(down=13, bow=32, back=-12, right=V(-2.1, .3, -.2, -70, 60, 0), left=V(.6, .3, .75, -60, 0, 0), fingers=(4, 4), spread=18, twist=-44, turned=-16, tilt=12)), (1.08, dict(down=13, bow=36, back=-8, right=V(-1.4, .25, 1.5, -80, 30, 0), left=V(.6, .3, .75, -60, 0, 0), fingers=(4, 4), spread=18, twist=-16, turned=-6)), (1.2, dict(down=13, bow=38, back=-8, right=V(.1, .25, 2.05, -80, 0, 0), left=V(.7, .3, .7, -60, 0, 0), fingers=(4, 4), spread=18, twist=12, turned=4)),
                 (1.34, dict(down=13, bow=34, back=-8, right=V(1.5, .3, 1.4, -80, -50, 0), left=V(.8, .35, .5, -60, 0, 0), fingers=(4, 10), spread=14, twist=42, turned=16)), (1.75, dict(down=11, bow=26, back=-6, right=V(1.2, .4, 1.3, -80, -40, 0), left=V(.7, .4, .6, -60, 0, 0), fingers=(4, 20), twist=30, turned=12)), (2.4, {})])
# He reaches for one, and it doesn't come, and nor does his arm. Then he's pulled over backward, and folds the wrong way.
CAUGHT = dict(right=V(-.6, 4.1, .7, 172, 0, 0), left=V(.7, 1.9, .9), fingers=(20, 4), spread=14, back=20, bow=-4)
DOWN = dict(nod=-84, down=19, bow=-16, back=26, right=V(-1.9, .1, -2.6, 0, 0, 90), left=V(1.3, .1, -1.5, 0, 0, -90), fingers=(24, 12), beard=-60, sash=60)
go('FALLS', 4.5, [(0, {}), (.4, CAUGHT), (.9, CAUGHT), (1.15, {**CAUGHT, 'bow': -30, 'back': 44, 'nod': -8, 'right': V(-.7, 4, 0, 172, 0, 0)}), (1.35, {**CAUGHT, 'bow': -34, 'back': 46, 'nod': -10, 'right': V(-.7, 3.9, -.2, 172, 0, 0)}),
                  (1.75, dict(nod=-26, bow=-74, back=52, down=5, right=V(-1.1, 2.4, -1.8, 120, 0, 0), left=V(1.1, 2.2, -1.2), fingers=(30, 20))), (2.1, dict(nod=-30, bow=-84, back=54, down=8, right=V(-1.2, 1.9, -2, 120, 0, 0), left=V(1.2, 1.7, -1.4), fingers=(30, 20))),
                  (3, {**DOWN, 'bow': -30}), (3.2, {**DOWN, 'down': 17.5, 'bow': -12}), (3.4, DOWN), (4.5, DOWN)], ends=True)
MADE = [s]
