"""The Victor's General, in the armour he was hung up in. Every piece of it is a part that comes off, and under it all is a thin grey man."""
import math

from limbs import Limbs, smooth
from sculpt import *

SKIN = hexes('2b2c28 45463f 62635a 807f72 9d9a8a b8b4a2')
BRONZE = hexes('1c1a10 3a3018 5e4c22 86703a b09854 d8c488')
GREEN = hexes('1a3a34 2a5a4e 44806e 6aa690')
LEATHER = hexes('1c130d 33231a 4d3728 6a4e3a')
CLOTH = hexes('2c1c1e 4a2c2e 684040 865854')
HAIR = hexes('45443f 6a6860 8f8c82')
CREST = hexes('2a1416 4a2022 6e3030 8c4642')
STEEL = hexes('3a3c38 5c5f58 868a80 b4b8ac dcded2')
flesh = skin(SKIN, base=2.8, rough=.7)


def bronze(base=2.6):
    """Green in the folds, bright where it's handled."""
    old = metal(BRONZE, base=base, shine=1.3)

    def at(p):
        n = p.noise(p.X, p.Y * .8, p.Z, 5)
        if n + .5 * p.y / max(1, p.h) > .36 and not p.edge: return pick(GREEN, 1.6 + 1.4 * n + .6 * p.light)
        return old(p)
    return at


b, dull = bronze(), bronze(1.9)
s = Sculpt('VictorGeneral', 'netzach/general', seed=83, note='He has never lost twice to the same thing.')
s.part('body', None, (0, 4, 0), (-3.5, -3, -2, 7, 4, 4, flesh), (-4, -1.5, -2.5, 8, 6, 5, cloth(CLOTH, torn=2, folds=1.1)))


def ribs(p):
    t = 2.9 + p.light + .4 * p.noise(p.X, p.Y, p.Z, 4)
    if p.face in ('front', 'back') and 2 < p.y < 9 and p.x not in (3, 4): t += .7 if p.y % 2 else -1.1
    if p.face in ('left', 'right') and 2 < p.y < 9: t += .5 if p.y % 2 else -1
    return pick(SKIN, t)


s.part('chest', 'body', (0, -3, 0), (-4, -12, -2.2, 8, 9, 5, ribs), (-3, -4, -1.8, 6, 4, 4, flesh), (-5, -12.6, -2, 10, 3, 4, flesh))
s.part('head', 'chest', (0, -12, 0), (-1.5, -2, -1.5, 3, 3, 3, flesh), (-3, -9, -3.4, 6, 7, 6, flesh), (-3.4, -9.6, -2.8, 6.8, 5, 6.2, fur(HAIR, shag=.9)), (-.6, -6.4, -4.4, 1.2, 2.4, 1.2, flesh), (-2, -2.6, -3.8, 4, 1.4, 3, flesh))
s.paint('head', 1, 'front', 0, 2, ['dddddd', 'kekkek', 'd.dd.d', '......', '.kkkk.'], {'k': (20, 20, 18), 'e': (196, 200, 180), 'd': SKIN[1]})
# What he hung up: helm, breastplate and shoulders, greaves, shield.
s.part('helm', 'head', (0, -5, 0), (-4, -5.4, -4.4, 8, 5, 8.4, b), (-4, -.4, -4.4, 2, 5.4, 6.4, b), (2, -.4, -4.4, 2, 5.4, 6.4, b), (-4, -.4, 1, 8, 5, 3, b), (-.6, -.6, -5, 1.2, 4, 1.4, metal(BRONZE, base=3.4)), (-4.4, -1.4, -4.8, 8.8, 1.4, 9, metal(BRONZE, base=3.2)))
s.part('crest', 'helm', (0, -5, 0), (-.8, -2, -4, 1.6, 2, 9, dull), (-1, -6, -5, 2, 4, 10, fur(CREST, shag=1)), (-.9, -4, 4.6, 1.8, 11, 3, fur(CREST, base=1.6, shag=1.2, ragged=3)))


def muscled(p):
    c = b(p)
    if p.face == 'front':
        x, y = abs(p.x - (p.w - 1) / 2), p.y
        if (y == 5 and x < 4) or (x < .6 and y > 1) or (y in (8, 10) and x < 2.6): return pick(BRONZE, 1)
        if y in (3, 4) and 1 < x < 4: return pick(BRONZE, 3.7)
    return c


s.part('cuirass', 'chest', (0, -6.5, .2), (-5, -6.4, -3.6, 10, 12, 7.2, muscled), (-5.4, 4.6, -4, 10.8, 1.6, 8, metal(BRONZE, base=3)), *((-5 + 2.02 * i, 6, -3.7, 1.9, 6 + (i % 2), 1, cloth(LEATHER, folds=.4)) for i in range(5)), *((-5 + 2.02 * i, 6, 2.8, 1.9, 6 + (i % 2), 1, cloth(LEATHER, folds=.4)) for i in range(5)),
       (-5.2, 6, -2.6, 1, 6, 5.2, cloth(LEATHER, folds=.4)), (4.2, 6, -2.6, 1, 6, 5.2, cloth(LEATHER, folds=.4)), (-1, -5, -4.4, 2, 2, 1, metal(BRONZE, base=3.8)))
s.part('cape', 'cuirass', (0, -6, 3.6), (-5, 0, 0, 10, 11, 1, cloth(CLOTH, folds=1.3)), (-3.6, -2.4, -2.4, 7.2, 3, 3.2, cloth(CLOTH, base=2.2, folds=1.5)), rot=(7, 0, 0))
s.part('cape_low', 'cape', (0, 11, .5), (-5.5, 0, -.5, 11, 14, 1, cloth(CLOTH, base=1.8, folds=1.5, torn=5)), rot=(4, 0, 0))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{q}', 'chest', (6, -11, 0) if k > 0 else (-6, -11, 0), (-1.5, -1.4, -1.5, 3, 10, 3, flesh))
    s.part(f'pauldron_{q}', f'arm_{q}', (0, 0, 0), (-2.4, -2.6, -2.6, 4.8, 4, 5.2, b), (-2.1, 1.4, -2.2, 4.2, 3, 4.4, cloth(LEATHER, folds=.6, torn=1)))
    s.part(f'fore_{q}', f'arm_{q}', (0, 8, 0), (-1.4, -.6, -1.4, 2.8, 8, 2.8, flesh))
    s.part(f'hand_{q}', f'fore_{q}', (0, 7.4, 0), (-1.4, -.4, -1.6, 2.8, 3, 3.2, flesh))
    s.part(f'thigh_{q}', 'body', (2.2 * k, 0, 0), (-1.8, 0, -1.9, 3.6, 10, 3.8, flesh))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 9.5, 0), (-1.8, -1.2, -2, 3.6, 2.6, 3.4, skin(SKIN, base=2)), (-1.4, 1, -1.4, 2.8, 8, 3, flesh))
    s.part(f'foot_{q}', f'shin_{q}', (0, 8.5, 0), (-1.6, 0, -3.8, 3.2, 2, 6, flesh), (-1.8, 1.2, -4, 3.6, .8, 6.4, flat(LEATHER[1])), (-1.7, -.4, -.8, 3.4, 1, 2, flat(LEATHER[2])))
    s.part(f'greaves_{q}', f'shin_{q}', (0, 0, 0), (-2.2, -2.4, -2.6, 4.4, 3.4, 3.4, metal(BRONZE, base=3)), (-2, .8, -2.2, 4, 7.6, 4.2, b), (-.5, 1, -2.7, 1, 6, 1, metal(BRONZE, base=3.6)))


SIDE = 'right'  # the side towards him


def face_of(p):
    """A laurel, and a door in it: the shield he won in."""
    if p.face not in ('left', 'right'): return pick(BRONZE, 3.4)
    if p.face == SIDE: return pick(LEATHER, 1.6 + .8 * p.light + .7 * p.noise(p.X, p.Y, p.Z, 4))
    c = b(p)
    x, y = abs(p.x - (p.w - 1) / 2), abs(p.y - (p.h - 1) / 2)
    if x > p.w / 2 - 1.1 or y > p.h / 2 - 1.1: return pick(BRONZE, 3.6 + .6 * p.noise(p.X, p.Y, p.Z, 2))
    r = math.hypot(x, y * .72)
    if 3 < r < 4.6: return pick(BRONZE, 4.2 if (p.x + p.y) % 2 else 1.2)
    return c


s.part('shield', 'hand_left', (1.6, 0, 0), (-1, -9, -5.5, 1.2, 20, 11, face_of), (0, -1.6, -1.6, 1.2, 3.2, 3.2, metal(BRONZE, base=3.8)))
s.part('sword', 'hand_right', (0, 1.4, 0), (-.8, -.8, 1.2, 1.6, 1.6, 2, metal(BRONZE, base=3)), (-.7, -.7, -2, 1.4, 1.4, 3.4, wood(LEATHER, along='z')), (-.8, -2, -3, 1.6, 4, 1.2, metal(BRONZE, base=3)), (-.4, -1.4, -14, .8, 2.8, 11, iron(STEEL, worn=1.2, base=2.8)), (-.4, -.8, -17, .8, 1.6, 3, iron(STEEL, worn=1.4, base=3.4)))
s.part('javelin', 'hand_right', (0, 1.4, 0), (-.5, -.5, -16, 1, 1, 32, wood(LEATHER, along='z', base=2.4)), (-.6, -1.2, -22, 1.2, 2.4, 6, iron(STEEL, worn=1.2, base=2.6)), (-.5, -.5, -24, 1, 1, 2, flat(STEEL[4])))

R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', 8, 7.4, (1, -.8, -.5), True), 'right': ('arm_right', 'fore_right', 'hand_right', 8, 7.4, (-1, -.8, -.5), True),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 9.5, 8.5, (.2, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 9.5, 8.5, (-.2, 0, 1), True),
}, dict(left=(0, 0, 0), right=(0, 0, 0), leg_left=(2.6, 2, 1.5), leg_right=(-2.6, 2, -1.5)))
H = lambda x, y, z, *turned, **k: {'to': (x, y, z), 'turn': (*turned, 0, 0, 0)[:3], **k}


def P(left=(8, 23, 5), shield=(0, 8, 0), right=(-8.5, 21, 4), blade=(24, 0, 0), roll=0, body=(0, 0, 0), by=(0, 0, 0), chest=(0, 0, 0), head=(0, 0, 0), cape=0, lp=None, rp=None, **k):
    """left, right: his hands, in the world: (left, up, forward). shield: how it's turned from hanging flat at his left side. blade: how the sword lies from
    pointing forward, with its edge down; roll: about itself."""
    l, r = H(*left, *shield), H(*right, *blade)
    if lp: l['pole'] = lp
    if rp: r['pole'] = rp
    p = R.pose(left=l, right=r, body={'r': body, 'p': by}, chest=chest, head=head, **k)
    p['sword'] = p['javelin'] = (0, 0, roll)
    p['cape'], p['cape_low'] = (max(0, cape - min(0, chest[0] + body[0]) * 0 + 2), 0, 0), (cape * .6, 0, 0)
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
go('IDLE', 6, [(0, {}), (1.5, dict(chest=(-2, 0, 0), left=(8, 23.4, 5), right=(-8.5, 21.4, 4), cape=2)), (2.2, dict(head=(0, 22, 0), chest=(-1, 4, 0))), (3.1, dict(head=(-2, 24, 0), chest=(0, 4, 0), cape=3)), (3.8, dict(head=(0, -16, 0), chest=(-2, -3, 0), right=(-8.5, 21.4, 4), blade=(26, 0, 0))), (4.6, dict(head=(2, -18, 0), cape=1)), (6, {})], loop=True)


def step(t):
    a = tau * t
    foot = lambda f, x: (lambda u: H(x, 2 + (4.4 * sin(math.pi * (u - .56) / .44) if u > .56 else 0), 9 * (1 - 2 * u / .56) if u < .56 else -9 * cos(math.pi * (u - .56) / .44), (30 * max(0, (u - .4) / .16) if u < .56 else 30 * cos(math.pi * (u - .56) / .44) if u < .8 else -14)))((t + f) % 1)
    return dict(leg_left=foot(0, 2.6), leg_right=foot(.5, -2.6), by=(0, -1.6 + .7 * cos(2 * a), 0), body=(6, -6 * sin(a + .6), 0), chest=(4, 7 * sin(a + .6), 0), head=(-8, -2 * sin(a), 0), left=(4.5, 27 + .5 * cos(2 * a), 9.5), shield=(0, 80, 0), right=(-9, 22 + .6 * cos(2 * a), 4 + 2 * sin(a)), blade=(-6 + 3 * cos(2 * a), 4, 0), cape=14 + 5 * cos(2 * a - 1))


go('MOVE', 1.1, [(1.1 * i / 12, step(i / 12)) for i in range(13)], loop=True)
GUARD = dict(leg_left=(3, 2, 6), leg_right=(-3.4, 2, -5), by=(0, -1.6, 0), left=(5, 28, 9), shield=(0, 76, 0))
go('SALUTE', 2.3, [(0, {}), (.35, dict(right=(-9, 20, 8), blade=(10, 14, 0), head=(6, 0, 0))), (.75, dict(right=(-2.5, 33, 8), blade=(-88, 0, 0), chest=(-3, 0, 0), head=(-2, 0, 0), leg_left=(2, 2, 0), leg_right=(-2, 2, 0))), (1.25, dict(right=(-2.5, 33.6, 8), blade=(-90, 0, 0), chest=(-4, 0, 0), head=(4, 0, 0), leg_left=(2, 2, 0), leg_right=(-2, 2, 0))), (1.6, dict(right=(-13, 26, 8), blade=(14, 40, 0), roll=40, chest=(2, 8, 0), head=(8, 0, 0), leg_left=(2, 2, 0), leg_right=(-2, 2, 0))), (1.85, dict(right=(-13, 25, 7), blade=(20, 44, 0), roll=40, chest=(4, 8, 0), head=(10, 0, 0))), (2.3, {})])
# Edge on all the way: back at his shoulder, and across from his right to his left.
BACK_ = dict(GUARD, right=(-9, 34, -4), blade=(-46, 150, 0), roll=40, chest=(-4, 34, 0), body=(0, 12, 0), head=(2, -40, 0), rp=(-1, 0, -.4))
OUT = dict(leg_left=(3, 2, 10), leg_right=(-3.4, 2.6, -8), by=(0, -3.4, 2), left=(9, 26, 3), shield=(0, 34, 0), right=(8, 25, 11), blade=(8, -62, 0), roll=88, chest=(12, -40, 0), body=(4, -12, 0), head=(-6, 46, 0))
go('CUT', 1.5, [(0, {}), (.3, {**BACK_, 'chest': (-2, 24, 0), 'blade': (-60, 100, 0)}), (.62, {**BACK_, 'chest': (-6, 40, 0), 'right': (-9.5, 35, -6), 'by': (0, -2.4, -1.4), 'cape': 4}), (.78, {**BACK_, 'chest': (-7, 43, 0), 'right': (-9.5, 35.4, -6.6), 'by': (0, -2.8, -1.8)}), (.86, dict(OUT, right=(-9, 28, 13), blade=(2, 16, 0), roll=84, chest=(8, 6, 0), body=(4, 0, 0), head=(-4, 0, 0), cape=14)), (.93, dict(OUT, cape=24)), (1.05, dict(OUT, chest=(14, -44, 0), blade=(10, -72, 0), cape=16)), (1.5, dict(OUT, cape=4))], ends=True)
go('CUT_BACK', 1.4, [(0, OUT), (.35, dict(OUT, chest=(10, -48, 0), blade=(-4, -84, 0), right=(8, 27, 8), by=(0, -3.8, 1), roll=60)), (.62, dict(OUT, chest=(9, -52, 0), blade=(-10, -96, 0), right=(8, 28.6, 6.4), by=(0, -4, .6), roll=-60)), (.7, dict(OUT, right=(-4, 29, 14), blade=(-2, -14, 0), roll=-86, chest=(8, 0, 0), body=(4, 0, 0), head=(-6, 6, 0), left=(11, 27, 0), shield=(0, 10, 0), cape=16)), (.78, dict(GUARD, leg_left=(3, 2, 10), leg_right=(-3.4, 2, -7), right=(-14, 29, 2), blade=(0, 78, 0), roll=-88, chest=(4, 40, 0), body=(2, 10, 0), head=(-4, -44, 0), left=(11, 27, 1), shield=(0, 20, 0), cape=22)),
                      (.95, dict(GUARD, leg_left=(3, 2, 9), leg_right=(-3.4, 2, -7), right=(-14, 28.4, 0), blade=(4, 88, 0), roll=-88, chest=(4, 44, 0), body=(2, 10, 0), head=(-4, -46, 0), cape=10)), (1.4, {})])
# Shield's edge on the stone, the sword level over it, and then all of him behind the point.
KNOCK = dict(leg_left=(3.4, 2, 8), leg_right=(-3.6, 2, -6), by=(0, -5, -1), left=(5, 17, 11), shield=(0, 84, 0), body=(6, 8, 0), chest=(6, 26, 0), head=(-8, -30, 0))
LUNGE = dict(leg_left=(3, 2, 23), leg_right=H(-3.6, 3, -14, 40, 0, 0), by=(0, -9.6, 7.4), body=(30, -6, 0), chest=(16, -30, 0), head=(-38, 30, 0), left=(9, 15.6, 4), shield=(0, -4, 0), right=(-4, 22.6, 31), blade=(4, 0, 0), roll=90)
go('THRUST', 2.8, [(0, {}), (.3, dict(KNOCK, left=(6, 26, 9), by=(0, -2, 0), right=(-9, 26, -2), blade=(0, 8, 0))), (.42, dict(KNOCK, right=(-9, 28, -4), blade=(0, 6, 0))), (.5, dict(KNOCK, by=(0, -4.4, -1), right=(-9, 29.4, -5), blade=(2, 2, 0))), (.85, dict(KNOCK, by=(0, -5.6, -2.4), right=(-9, 30, -7), blade=(3, 0, 0), chest=(4, 34, 0), roll=60)), (1.16, dict(KNOCK, by=(0, -6.2, -3.4), right=(-9, 30.4, -8.4), blade=(4, -2, 0), chest=(2, 40, 0), head=(-8, -42, 0), roll=90)), (1.27, dict(LUNGE, cape=30)), (1.36, dict(LUNGE, by=(0, -10.2, 8.4), right=(-4, 21.6, 32), cape=20)), (1.8, dict(LUNGE, right=(-4, 21.4, 31), cape=6)), (2.35, dict(LUNGE, right=(-5, 20, 29), blade=(8, 0, 0), by=(0, -9.8, 6.6), head=(-26, 28, 0))), (2.8, {})])
go('THROW', 2.1, [(0, dict(blade=(0, 0, 0))), (.4, dict(GUARD, right=(-9, 33, -2), blade=(-14, 4, 0), chest=(-4, 24, 0), head=(0, -24, 0))), (.9, dict(GUARD, right=(-9, 36, -8), blade=(-16, 2, 0), chest=(-10, 38, 0), body=(-4, 10, 0), by=(0, -2, -3), head=(6, -44, 0), left=(5, 32, 12), leg_left=H(3, 4, 7, -14, 0, 0))), (1.26, dict(GUARD, right=(-9, 36, -10), blade=(-15, 0, 0), chest=(-13, 42, 0), body=(-6, 12, 0), by=(0, -2.4, -4), head=(8, -48, 0), left=(5, 33, 12), leg_left=H(3, 5, 8, -20, 0, 0))), (1.36, dict(leg_left=(3, 2, 12), leg_right=H(-3.4, 3, -9, 30, 0, 0), by=(0, -4, 4), body=(14, -8, 0), chest=(16, -30, 0), head=(-18, 32, 0), right=(-5, 32, 17), blade=(6, 0, 0), left=(10, 24, 0), shield=(0, 10, 0), cape=20)),
                  (1.55, dict(leg_left=(3, 2, 12), leg_right=H(-3.4, 3, -9, 30, 0, 0), by=(0, -4.6, 4), body=(18, -10, 0), chest=(18, -36, 0), head=(-20, 38, 0), right=(1, 24, 14), blade=(30, -20, 0), left=(10, 24, -1), shield=(0, 6, 0), cape=10)), (2.1, dict(blade=(0, 0, 0)))])
go('LOOK_UP', 2.4, [(0, {}), (.5, dict(head=(-20, 14, 0), chest=(-6, 6, 0))), (1, dict(head=(-34, 16, 4), chest=(-10, 6, 0), right=(-8.5, 20, 3), blade=(40, 0, 0), left=(8.4, 22, 4))), (1.6, dict(head=(-36, 14, 5), chest=(-11, 6, 0), right=(-8.5, 19.6, 3), blade=(44, 0, 0), left=(8.4, 21.6, 4))), (1.95, dict(head=(10, 4, 0), chest=(4, 2, 0))), (2.4, {})])
# On his face, like a soldier.
DOWN = dict(body=(88, 0, 0), by=(0, -17.6, 6), chest=(1, 0, 0), head=(-6, 60, 0), leg_left=H(4, 2.6, -13, 84, 0, 0), leg_right=H(-3.4, 2.6, -13, 84, 0, 0), left=(12, 1.6, 22), shield=(0, 0, 82), right=(-13, 1.8, 20), blade=(4, 40, 0), roll=88)
KNEES = dict(leg_left=H(3, 3, -7, 70, 0, 0), leg_right=H(-3, 3, -7, 70, 0, 0), by=(0, -10.4, 1), body=(4, 0, 0))
go('FALL', 1.4, [(0, {}), (.18, dict(chest=(-14, 8, 6), head=(-16, 0, 0), by=(0, -1, -1), left=(11, 24, 1), right=(-12, 22, 0))), (.45, dict(KNEES, chest=(10, 0, 0), head=(14, 0, 0), left=(10, 13, 4), right=(-11, 13, 4), blade=(40, 20, 0))), (.65, dict(KNEES, by=(0, -11, 2), body=(20, 0, 0), chest=(20, 0, 0), head=(18, 0, 0), left=(10, 8, 9), right=(-11, 8, 9), blade=(20, 30, 0), cape=8)), (.88, dict(DOWN, by=(0, -17.4, 6), cape=14)), (.98, dict(DOWN, body=(86, 0, 0), by=(0, -17, 6), cape=4)), (1.08, dict(DOWN)), (1.4, dict(DOWN))], ends=True)
go('RISE', 2.8, [(0, DOWN), (.5, dict(DOWN, head=(-22, 20, 0), left=(9, 2, 15), right=(-10, 2, 15), chest=(-10, 0, 0))), (.95, dict(KNEES, by=(0, -11, -1), body=(52, 0, 0), chest=(10, 0, 0), head=(-30, 0, 0), left=(9, 4, 14), shield=(0, 0, 60), right=(-9, 4, 14), blade=(4, 20, 0), roll=60)), (1.2, dict(KNEES, body=(34, 0, 0), chest=(14, 0, 0), head=(-16, 0, 0), left=(9, 9, 11), shield=(0, 0, 30), right=(-8.5, 11, 11), blade=(33, 6, 0), roll=20)), (1.4, dict(KNEES, body=(18, 0, 0), chest=(16, 0, 0), head=(0, 0, 0), left=(9, 14, 8), right=(-8, 14.8, 10), blade=(60, 0, 0))), (1.8, dict(leg_left=(3, 2, 7), leg_right=H(-3, 3, -6, 66, 0, 0), by=(0, -9, 0), body=(16, 0, 0), chest=(18, 0, 0), head=(-10, 0, 0), left=(8, 18, 9), right=(-7, 15.4, 11), blade=(66, 0, 0))), (2.2, dict(leg_left=(3, 2, 5), leg_right=(-3, 2, -3), by=(0, -3, 0), body=(8, 0, 4), chest=(12, 0, 0), head=(-8, 0, 0), right=(-8, 17.8, 9), blade=(56, 0, 0))), (2.45, dict(body=(2, 0, -3), chest=(2, 0, 0), by=(0, -.6, 0))), (2.8, {})])
SEAT = dict(by=(0, -17.4, -4), body=(-14, 0, 0), leg_left=H(4, 2, 13, -20, 0, 0), leg_right=H(-3.6, 2, 9, 0, 0, 0), chest=(6, 0, 0), left=(10, 3, 2), shield=(0, 0, 74), right=(-10, 2, 5), blade=(6, 20, 0), roll=88)
go('DEATH', 2.2, [(0, {}), (.35, dict(chest=(-6, 0, 0), head=(-14, 0, 0), by=(0, -1, -2), leg_right=(-2.6, 2, -5))), (.75, dict(by=(0, -8, -4), body=(4, 0, 0), chest=(8, 0, 0), leg_left=(3.4, 2, 6), leg_right=(-3.4, 2, 2), left=(10, 14, 0), shield=(0, 0, 20), right=(-10, 12, -2), blade=(40, 10, 0))), (1.05, dict(SEAT, head=(4, 0, 0), by=(0, -16.8, -4))), (1.35, dict(SEAT, head=(-20, 0, 0))), (1.75, dict(SEAT, head=(16, 0, 10), chest=(10, 0, 4))), (2.2, dict(SEAT, head=(20, 0, 14), chest=(12, 0, 4)))], ends=True)
s.settle(leave=('sword', 'javelin', 'shield', 'cape', 'cape_low'))
MADE = [s]
