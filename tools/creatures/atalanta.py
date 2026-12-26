"""Atalanta: barefoot, belted, her hair tied up out of the way, and nothing on her that would slow her down."""
import math

from limbs import Limbs, smooth
from sculpt import *

SKIN = hexes('33302a 514c42 716a5c 8f8674 aca28d c6bda8')
TUNIC = hexes('2c2a20 454232 625d47 7f795e 9a9478')
HIDE = hexes('241c16 3b2f25 574637 73604c 8c775f')
HAIR = hexes('1d1712 31271e 4a3c2e 625140')
WOOD = hexes('2a2118 44362a 60503e 7b6a54')
IRON = hexes('33352f 555850 7e8176 a9ac9e d2d4c6')
GOLD = hexes('8a5a14 c48a22 ecb83a ffe07a fff6c4')
flesh = skin(SKIN, base=3, rough=.35)
s = Sculpt('Atalanta', 'netzach/atalanta', seed=94, note="It's a race.")
s.part('body', None, (0, 4, 0), (-3.5, -3, -2.2, 7, 5, 4.4, cloth(TUNIC, base=2.4, folds=.7)), (-3.8, -3.6, -2.5, 7.6, 1.6, 5, cloth(HIDE, base=2.6, folds=.4)), (-.8, -3.8, -3, 1.6, 2, 1, metal(hexes('3a2f1e 5c4b30 7d6a47'), base=1.2)))
s.part('skirt', 'body', (0, 0, 0), (-4, -1.4, -2.6, 8, 6, 5.2, cloth(TUNIC, base=2.8, folds=1, fold=.9, torn=2)))
s.part('chest', 'body', (0, -3, 0), (-3.4, -4, -2, 6.8, 4, 4, cloth(TUNIC, base=2.5, folds=.6)), (-4, -9.5, -2.3, 8, 6, 4.6, cloth(TUNIC, base=2.7, folds=.7)), (-4.4, -10, -1.8, 8.8, 2, 3.6, flesh), (-1.4, -10.2, -2.4, 2.8, 2, 1, flesh))
# A strip of the boar she drew first blood from, over the one shoulder and under the belt.
s.part('hide', 'chest', (.4, -5, 0), (-1.6, -6.4, -2.8, 3.2, 12, 5.6, fur(HIDE, base=2.6, shag=1.2)), rot=(0, 0, 33))
s.part('head', 'chest', (0, -10, 0), (-1.3, -2, -1.3, 2.6, 3, 2.6, flesh), (-2.8, -8.4, -3, 5.6, 6.6, 5.6, flesh), (-3.1, -8.8, -2, 6.2, 5, 5, fur(HAIR, base=1.8, shag=.8)), (-3, -8.9, -3.2, 6, 1.6, 2, fur(HAIR, base=1.8, shag=.8)), (-.5, -5.4, -3.8, 1, 1.9, 1, flesh), (-3.2, -7.2, -3.3, 6.4, 1, 6.4, cloth(TUNIC, base=3.6, folds=.2)))
s.paint('head', 1, 'front', 0, 2, ['.d..d.', 'ek..ke', '......', '......', '.mmmm.'], {'m': SKIN[1], 'k': (22, 20, 18), 'e': (206, 204, 184), 'd': SKIN[2], 'b': HAIR[0]})
# Shut, until she laughs.
s.part('mouth', 'head', (0, -2.7, -3), (-1, -.7, -.2, 2, 1.7, .6, flat((22, 18, 16))), (-1, -.7, -.3, 2, .5, .6, flat((206, 200, 178))))
s.part('knot', 'head', (0, -7.4, 3), (-1.6, -1.8, -.6, 3.2, 3.2, 3, fur(HAIR, base=2, shag=.8)), (-1, -1.2, -.8, 2, 2, 1, cloth(TUNIC, base=3.4, folds=.2)))
s.part('tail', 'knot', (0, 0, 2), (-1, -.4, -.6, 2, 7, 1.6, fur(HAIR, base=2, shag=1, ragged=2)), rot=(16, 0, 0))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{q}', 'chest', (5 * k, -9, 0), (-1.3, -1.2, -1.4, 2.6, 9, 2.8, flesh))
    s.part(f'fore_{q}', f'arm_{q}', (0, 7.6, 0), (-1.1, -.6, -1.2, 2.2, 7.6, 2.4, flesh), (-1.3, 3.4, -1.4, 2.6, 3.6, 2.8, cloth(HIDE, base=2.4, folds=.4)))
    s.part(f'hand_{q}', f'fore_{q}', (0, 7, 0), (-1, -.4, -1.4, 2, 2.8, 2.8, flesh))
    s.part(f'thigh_{q}', 'body', (1.9 * k, .4, 0), (-1.7, 0, -1.9, 3.4, 10, 3.8, flesh))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 9.6, 0), (-1.4, -1, -1.6, 2.8, 9.6, 3, flesh), (-1.3, 1, .6, 2.6, 4, 1.4, flesh), (-1.5, 6.4, -1.7, 3, 1.4, 3.2, cloth(HIDE, base=2.6, folds=.3)))
    s.part(f'foot_{q}', f'shin_{q}', (0, 8.4, 0), (-1.4, -.2, -3.8, 2.8, 1.8, 5.4, flesh), (-1.3, .8, -4.4, 2.6, .8, 1, skin(SKIN, base=2.2)))
s.part('spear', 'hand_right', (0, 1.2, -.2), (-.5, -28, -.5, 1, 47, 1, wood(WOOD, base=2.2)), (-.9, -30, -.9, 1.8, 3, 1.8, metal(HIDE, base=2)), (-3, -29, -.4, 6, 1, .8, iron(IRON, worn=1)), (-1.4, -37, -.4, 2.8, 7, .8, iron(IRON, worn=1.4, base=3)), (-.7, -40, -.4, 1.4, 3, .8, iron(IRON, worn=1.6, base=3.8)), (-.7, 17.8, -.7, 1.4, 2.4, 1.4, iron(IRON, base=1.4)))
s.part('apple', 'hand_left', (0, 3, -.4), (-1.5, -1.5, -1.5, 3, 3, 3, lit(metal(GOLD, base=2, shine=1.3))), (-.4, -2.4, -.4, .8, 1.2, .8, flat(WOOD[1])), (.2, -2.4, -.4, 2, .6, 1, flat((96, 112, 58))))

R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', 7.6, 7, (.6, -.5, -1), False), 'right': ('arm_right', 'fore_right', 'hand_right', 7.6, 7, (-.6, -.5, -1), True),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 9.6, 8.4, (.1, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 9.6, 8.4, (-.1, 0, 1), True),
}, dict(left=(0, 0, 0), right=(0, 0, 0), leg_left=(2.4, 1.6, 1), leg_right=(-2.4, 1.6, -1)))
foot = lambda x, y, z, tip=0, out=0: {'to': (x, y, z), 'turn': (tip, out, 0)}


def P(left=(6.6, 17, 1), right=(-7, 21.5, 5), spear=(0, 0, 0), body=(0, 0, 0), by=(0, 0, 0), chest=(2, 0, 0), head=(0, 0, 0), tail=0, skirt=0, wrist=None, mouth=0, **k):
    """spear: how it leans in the world, forward first. Its hand keeps hold of it and turns with it only as far as a wrist does."""
    w = wrist or (max(-40, min(40, spear[0] * .5)), spear[1], 0)
    p = R.pose(left={'to': left} if len(left) == 3 else {'to': left[:3], 'pole': left[3]}, right={'to': right[:3], 'turn': spear, **({'pole': right[3]} if len(right) > 3 else {})}, body={'r': body, 'p': by}, chest=chest, **k)
    p['head'] = head
    p['mouth'] = {'s': (max(.01, min(1, mouth * 3)), max(.01, mouth), max(.01, min(1, mouth * 3)))}
    p['tail'] = (tail, 0, 0)
    p['knot'] = (tail * .1, 0, 0)
    p['skirt'] = (skirt, 0, 0)
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
# Her weight's on the one leg and the spear.
LOOSE = dict(body=(0, -8, -4), by=(-1.2, -.5, 0), chest=(2, 6, 7), right=(-7.6, 21.5, 4), left=(6.4, 18.6, 1.5), leg_left=foot(4, 1.6, 3.4, 0, -18), leg_right=foot(-2, 1.6, -1), head=(2, 0, -4))
go('IDLE', 5, [(0, LOOSE), (.9, dict(LOOSE, chest=(3, 5, 6.4), head=(2, -10, -3))), (1.6, dict(LOOSE, chest=(2, 6, 7), head=(0, -26, -2), tail=3)), (2.2, dict(LOOSE, chest=(3, 6, 6.4), head=(0, -24, -2), leg_left=foot(4, 2.8, 3.2, 16, -18))), (2.5, dict(LOOSE, head=(3, 0, -5), leg_left=foot(4, 1.6, 3.4, 0, -18))), (3.2, dict(LOOSE, chest=(3, 8, 6.6), head=(4, 16, -5), left=(6.8, 19, 0))), (3.8, dict(LOOSE, chest=(2, 7, 7), head=(3, 14, -4), left=(6.6, 19, .6))), (5, LOOSE)], loop=True)
go('KNOCK', 1.2, [(0, LOOSE), (.26, dict(right=(-7.4, 30, 5), chest=(0, 2, 2), head=(14, 0, 0), leg_left=foot(3, 1.6, 2))), (.36, dict(right=(-7.4, 31, 5), chest=(-1, 2, 2), head=(16, 0, 0), leg_left=foot(3, 1.6, 2))), (.44, dict(right=(-7.4, 21.4, 5), chest=(7, 2, 0), by=(0, -.8, 0), head=(20, 0, 0), leg_left=foot(3, 1.6, 2), tail=-14)), (.56, dict(right=(-7.4, 22.6, 5), chest=(5, 2, 1), by=(0, -.4, 0), head=(19, 0, 0), leg_left=foot(3, 1.6, 2), tail=8)), (.85, dict(right=(-7.4, 21.5, 5), chest=(4, 2, 2), head=(17, -3, 0), leg_left=foot(3, 1.6, 2))), (1.2, LOOSE)])

# Where a foot goes, from when it comes down: (how far through, up, forward, heel up).
PATH = [(0, 2.2, 8, -6), (.1, 1.6, 2, 0), (.22, 1.8, -7, 8), (.31, 4, -13, 46), (.42, 13, -16, 92), (.54, 19.5, -9, 102), (.66, 15.5, 3, 58), (.78, 11.5, 11.5, 20), (.89, 6.4, 13.4, -8), (1, 2.2, 8, -6)]


def stride(f):
    f %= 1
    i = next(j for j in range(len(PATH) - 1) if f <= PATH[j + 1][0])
    a, b = PATH[i], PATH[i + 1]
    pre, post = PATH[i - 1] if i else (PATH[-2][0] - 1, *PATH[-2][1:]), PATH[i + 2] if i + 2 < len(PATH) else (PATH[1][0] + 1, *PATH[1][1:])
    u, h = (f - a[0]) / (b[0] - a[0]), b[0] - a[0]
    out = []
    for c in (1, 2, 3):
        m0, m1 = (b[c] - pre[c]) / (b[0] - pre[0]) * h, (post[c] - a[c]) / (post[0] - a[0]) * h
        out.append((2 * u ** 3 - 3 * u * u + 1) * a[c] + (u ** 3 - 2 * u * u + u) * m0 + (3 * u * u - 2 * u ** 3) * b[c] + (u ** 3 - u * u) * m1)
    return out


def run(t):
    a = tau * t
    (yl, zl, hl), (yr, zr, hr) = stride(t), stride(t + .5)
    # The hips go round with the leg, the shoulders against them, and the head does neither.
    hip, sway = -9 * cos(a - .5), sin(a - .3)
    lift = 1.1 * cos(2 * a - tau * .82)
    return dict(leg_left=foot(1.2, yl, zl, hl), leg_right=foot(-1.2, yr, zr, hr), by=(0, -1.2 + lift, 0), body=(12, hip, 2 * sway), chest=(7, -2.3 * hip, -2 * sway), head=(-17, 1.3 * hip, 0), left=(6 - 1.4 * max(0, -cos(a - .5)), 23.5 + 2.5 * -cos(a - .5), 3.5 - 8.5 * cos(a - .5), (.5, .1, -1)), right=(-7.4, 21.4 + 1 * cos(a - .5), 1.4 + 3.4 * cos(a - .5)), spear=(82 + 2 * sin(2 * a), 3 * cos(a), 0), tail=62 + 9 * sin(2 * a + .6), skirt=9 + 4 * sin(2 * a))


go('RUN', .5, [(.5 * i / 16, run(i / 16)) for i in range(17)], loop=True)
MARK = dict(body=(38, 0, 0), by=(0, -9, 3), chest=(26, 8, 0), head=(-46, 0, 0), leg_left=foot(2, 1.6, 9), leg_right=foot(-2, 3.2, -7, 48), left=(4.4, 4.6, 15), right=(-7, 15, 0), spear=(84, 0, 0))
go('SET', 1.1, [(0, {}), (.3, dict(MARK, body=(26, 0, 0), by=(0, -6, 2), left=(5, 12, 13), chest=(18, 6, 0), head=(-30, 0, 0))), (.55, MARK), (.72, dict(MARK, body=(46, 0, 0), by=(0, -7, 4), chest=(24, 8, 0), head=(-50, 0, 0))), (.82, dict(body=(40, 6, 0), by=(0, -3.6, 5), chest=(16, -14, 0), head=(-40, 8, 0), leg_left=foot(1.6, 2.6, -8, 40), leg_right=foot(-1.4, 11, 6, 40), left=(5, 26, 12, (.5, .1, -1)), right=(-7.4, 18, -3), spear=(84, 0, 0), tail=30)), (.96, dict(run(.94), body=(24, 0, 0), by=(0, -2.4, 2), head=(-28, 0, 0))), (1.1, run(0))], ends=True)
STOOP = dict(body=(8, 0, 0), by=(0, -9.4, -1), chest=(24, 10, 4), head=(18, 6, 0), leg_left=foot(2.6, 1.6, 7), leg_right=foot(-2.4, 3.4, -8, 62), left=(4, 4.4, 12), right=(-8, 21.5, 4), spear=(4, 0, 0))
go('SKID', .7, [(0, run(0)), (.14, dict(body=(-14, 0, 0), by=(0, -3.5, -3), chest=(4, 0, 0), head=(4, 14, 0), leg_left=foot(2.6, 2.4, 11, -22), leg_right=foot(-2.4, 2, 5, -10), left=(9, 26, 4), right=(-10, 24, 3), spear=(40, 0, 0), tail=70)), (.36, dict(body=(-12, 0, 0), by=(0, -6, -4), chest=(12, 6, 0), head=(12, 12, 0), leg_left=foot(2.6, 2, 11, -16), leg_right=foot(-2.4, 2.6, -2, 30), left=(9, 17, 9), right=(-10, 21, 4), spear=(18, 0, 0), tail=20)), (.7, STOOP)], ends=True)
TURNS = dict(STOOP, chest=(10, 4, 0), head=(24, 6, 6))
go('KNEEL', 1.7, [(0, STOOP), (.14, dict(STOOP, left=(3.6, 3.2, 12))), (.5, dict(TURNS, left=(1.6, 17, 9, (1, -.6, -.4)))), (.75, dict(TURNS, left=(1, 18, 9, (1, -.2, -.4)), head=(26, 2, -4), chest=(9, 4, 0))), (1.0, dict(TURNS, left=(1.6, 18.4, 9, (1, -.7, -.4)), head=(24, 6, 5), chest=(8, 4, 0))), (1.2, dict(TURNS, left=(1.4, 18, 9, (1, -.5, -.4)), head=(20, 6, 4), chest=(8, 4, 0))), (1.32, dict(TURNS, left=(2, 17, 8), head=(-8, -6, 0), chest=(6, 0, 0))), (1.7, {})], begins='SKID')
go('CATCH', .7, [(0, run(0)), (.12, dict(run(.24), left=(7, 36, 8, (1, 0, -.6)), chest=(4, 14, 0), head=(-26, 8, 0))), (.21, dict(run(.42), left=(6.4, 38, 8, (1, 0, -.6)), chest=(2, 12, 0), head=(-28, 6, 0))), (.32, dict(run(.64), left=(4, 27, 8, (1, -.4, -.6)), head=(-12, 6, 0))), (.45, dict(run(.9), left=(4, 25, 6, (1, -.4, -.6)), head=(-8, 6, 0))), (.58, run(1.12)), (.7, run(1))], ends=True)
PLANT = dict(leg_left=foot(3, 1.6, 9), leg_right=foot(-3, 1.6, -8, 0, 40))
BACK = (-9, 31, -8, (-1, .3, -.4))
go('THROW', 1.5, [(0, {}), (.3, dict(PLANT, body=(-4, 22, 0), by=(0, -2, -2), chest=(-4, 26, 0), head=(4, -40, 0), left=(5, 31, 13), right=(-9, 30, -3, (-1, .3, -.4)), spear=(74, 0, 0))), (.62, dict(PLANT, body=(-9, 28, 0), by=(0, -2.6, -4), chest=(-12, 34, -4), head=(8, -50, 0), left=(3, 34, 14), right=BACK, spear=(72, 0, 0), leg_right=foot(-3, 1.6, -8, 0, 40))), (.72, dict(PLANT, body=(-10, 29, 0), by=(0, -2.8, -4.4), chest=(-14, 36, -5), head=(9, -52, 0), left=(3, 35, 14), right=(-9, 31, -9, (-1, .3, -.4)), spear=(71, 0, 0))), (.8, dict(PLANT, body=(6, 0, 0), by=(0, -2, 3), chest=(4, -4, 0), head=(-4, 0, 0), left=(9, 27, 3), right=(-6.4, 37, 7, (-1, .2, 0)), spear=(82, 0, 0), leg_right=foot(-3, 3, -8, 36))), (.88, dict(PLANT, body=(20, -22, 0), by=(0, -4, 6), chest=(16, -26, 4), head=(-22, 34, 0), left=(9, 21, -5), right=(-1, 26, 17), spear=(100, 0, 0), leg_right=foot(-3, 5, -7, 58))), (1.05, dict(PLANT, body=(24, -26, 0), by=(0, -4.6, 6), chest=(18, -28, 5), head=(-24, 38, 0), left=(9, 22, -6), right=(3, 19, 15), spear=(112, 0, 0), leg_right=foot(-2.4, 4.4, -2, 40))), (1.5, {})])
go('STOP', 1.6, [(0, run(0)), (.18, dict(body=(-10, 0, 0), by=(0, -2.6, -2), head=(6, 0, 0), leg_left=foot(2.6, 2, 9, -16), leg_right=foot(-2.4, 1.8, -1), left=(8.6, 23, 3), right=(-9, 24, 4), spear=(36, 0, 0), tail=60)), (.45, dict(chest=(4, 0, 0), leg_left=foot(2.6, 1.6, 4), head=(6, 0, 0), tail=-8)), (.62, dict(LOOSE, head=(10, 46, 0), tail=6)), (.8, dict(LOOSE, head=(12, -48, 0), tail=-4)), (.98, dict(LOOSE, head=(12, 44, 0), tail=5)), (1.16, dict(LOOSE, head=(10, -38, 0), tail=-3)), (1.34, dict(LOOSE, head=(6, 6, 0))), (1.6, {})])
DOUBLED = dict(body=(20, 0, 0), by=(0, -3.4, -2.6), leg_left=foot(3, 1.6, 2), leg_right=foot(-3, 1.6, -1), left=(3.8, 13.4, 5.6, (1, .2, -.3)), right=(-7.4, 21, 9), chest=(26, 0, 0), spear=(0, 0, 0))
laugh = []
for i in range(7):
    laugh.append((1.35 + .13 * i, dict(chest=(-9 + (4 if i % 2 else 0), 0, 0), body=(-3, 0, 0), by=(0, .3 if i % 2 else 0, 0), head=(-26 + (3 if i % 2 else 0), 5, 3), left=(3.4, 24, 5.6, (1, -.4, -.4)), leg_left=foot(3, 1.6, 2), tail=4 * (-1) ** i, mouth=.65 if i % 2 else 1.1)))
go('LOST', 3, [(0, run(0)), (.22, dict(body=(-8, 0, 0), by=(0, -2.4, -2), leg_left=foot(2.6, 2, 9, -14), leg_right=foot(-2.4, 1.8, -1), left=(8.6, 23, 3), right=(-9, 24, 4), spear=(30, 0, 0), tail=56)), (.5, dict(DOUBLED, head=(4, 0, 0))), (.72, dict(DOUBLED, chest=(22, 0, 0), head=(0, 0, 0))), (.94, dict(DOUBLED, chest=(27, 0, 0), head=(6, 0, 0))), (1.12, dict(DOUBLED, chest=(20, 0, 0), head=(-30, 0, 0), mouth=.7)), *laugh, (2.4, dict(chest=(4, 0, 0), head=(8, 10, 6), mouth=.3, left=(3.4, 24, 5.6, (1, -.4, -.4)), leg_left=foot(3, 1.6, 2))), (2.65, dict(chest=(2, 0, 0), head=(-2, 0, 0))), (3, {})])
s.settle(leave=('spear', 'tail'))
MADE = [s]
