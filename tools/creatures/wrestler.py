"""The Wrestler: a man of white porcelain, broken wherever a wrestler breaks and mended there with gold. He has never thrown a punch."""
import math

from limbs import Limbs, smooth
from sculpt import *

CHINA = hexes('59606f 858d9d b0b8c4 d3d9df eceff0 fdfdfa')
SEAM = hexes('9a6a1e cf9630 f4c456 ffe59a')
INK = hexes('12141f 1c2030 2a3046 3b445e 525d7a')
LINEN = hexes('6f6a62 948d80 b8b09f d6cfbd')


def mid(p):
    """White, with the shine down one side of it and blue in the hollows."""
    t = 3.6 + .8 * p.light + .5 * p.noise(p.X, p.Y, p.Z, 5)
    if p.face not in ('top', 'bottom'): t += (.8 if p.x == 1 else -.9 if p.x == p.w - 1 else 0) - 1.1 * max(0, (p.y - p.h + 3) / 3)
    return pick(CHINA, t)



def china(much=1.0, base=mid):
    """Glazed, crazed, and mended: hair cracks where it only crazed, gold where it came apart."""
    def at(p):
        # One mend, running slantwise round whatever it is, and a finer one off it.
        a = (p.Y + .55 * p.round + 3.4 * p.noise(p.X, p.Y, p.Z, 4) + 5 * p.box['n']) % (17 / much)
        if a < 1: return pick(SEAM, 1 + p.noise(p.X, p.Y, p.Z, 2) + .4 * p.light), True
        if a < 2: return pick(CHINA, 2)
        if abs(p.noise(p.X + 40, p.Y, p.Z, 3.6)) < .03: return pick(CHINA, 2.6 + .6 * p.light)
        return base(p)
    return at


def joint(p):
    """A shoulder, an elbow, a knee: more gold than china."""
    if p.noise(p.X * 1.4, p.Y, p.Z * 1.4, 2.6) > .4 or p.face not in ('top', 'bottom') and p.y == p.h - 1: return pick(SEAM, .9 + .8 * p.light + p.r.uniform(-.4, .4)), True
    return mid(p)


c, few = china(), china(.55)
s = Sculpt('Wrestler', 'tiferet/wrestler', seed=95, note='Let me go, for the day breaketh.')
s.part('body', None, (0, 2, 0), (-4.4, -4, -2.8, 8.8, 5, 5.6, c), (-4.8, -1.4, -3.2, 9.6, 5, 6.4, cloth(INK, base=2.6, folds=.9)), (-5, -2.6, -3.4, 10, 2, 6.8, cloth(LINEN, base=2, folds=.5)), (-1.6, -2.4, -4.2, 3.2, 2.6, 1.4, cloth(LINEN, base=2.4, folds=.5)))
s.part('wrap_front', 'body', (0, 2, -2.6), (-4, 0, -.6, 8, 8, 1, cloth(INK, base=2.6, folds=1, torn=2)), (-1.4, -1.4, -1.2, 2.4, 8, 1, cloth(LINEN, base=2, folds=.7, torn=2)))
s.part('wrap_back', 'body', (0, 2, 2.6), (-4.2, 0, -.4, 8.4, 9, 1, cloth(INK, base=2.3, folds=1, torn=2)))
s.part('chest', 'body', (0, -4, 0), (-5, -5, -3, 10, 5.4, 6, c), (-7, -11, -4.2, 14, 7, 8.4, c), (-6, -12.6, -2.8, 12, 2.4, 6.2, c), (-3.8, -13.8, -2.4, 7.6, 2.4, 5.2, few))
s.part('head', 'chest', (0, -12.6, -.4), (-2.7, -3, -2.4, 5.4, 4, 5, few), (-3.4, -10, -3.8, 6.8, 7.6, 7, few), (-.6, -5.7, -4.6, 1.2, 2, 1.2, mid), (-3.6, -10.4, -3, 7.2, 3, 6.6, fur(CHINA, base=2.4, shag=1)), (-2.6, -3.4, -4.2, 5.2, 1.6, 1.4, few))
# Tired, and calm, and one eye was broken once.
s.paint('head', 1, 'front', 0, 2, ['.gddd.d', 'dgkd.kd', '.g.....', 'g......', '.dkkkd.', '..ddd..'], {'k': (52, 56, 70), 'd': CHINA[2], 'g': SEAM[2]}, 'g')
hood = lambda base, folds=.9: cloth(INK, base=base, folds=folds)
s.part('hood', 'head', (0, -5, 0), (-3, -6.3, -2.8, 6, .8, 7.2, hood(3.2, .6)), (-4, -5.7, -4.5, 8, 1.4, 9.4, hood(3, .6)), (-4.4, -4.4, -4.8, 1.4, 4.6, 9.6, hood(2.8)), (3, -4.4, -4.8, 1.4, 4.6, 9.6, hood(2.8)), (-5.2, 0, -5, 1.8, 4.6, 10.2, hood(2.7)), (3.4, 0, -5, 1.8, 4.6, 10.2, hood(2.7)),
       (-3.2, -4.6, 3, 6.4, 5, 2.2, hood(2.5)), (-3.8, 0, 3.4, 7.6, 4.8, 2.4, hood(2.4)), (-2, -3.6, 5, 4, 5, 2, hood(2.2)), (-3.4, -5.4, -5.5, 6.8, 1.4, 1.2, hood(2.6, .6)), (-3, -4.3, -4.1, 6, 1.8, .8, flat((14, 14, 22))))
s.part('cowl', 'chest', (0, -11.6, 0), (-6.2, -2.4, -4.4, 12.4, 2.2, 9, hood(2.6, .5)), (-7.6, -.8, -4.9, 15.2, 2.6, 10, hood(2.6, .6)), (-4.6, 1.6, -5.1, 9.2, 1.8, 1.2, hood(2.3, .6)))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{q}', 'chest', (8.2 * k, -9.2, 0), (-3, -2.6, -3.1, 6, 5.6, 6.2, joint), (-2.6, 2, -2.6, 5.2, 6.4, 5.2, c))
    s.part(f'fore_{q}', f'arm_{q}', (0, 8.6, 0), (-2.3, -1.4, -2.4, 4.6, 3, 4.8, joint), (-2.1, 1, -2.2, 4.2, 6.4, 4.4, c), (-2.3, 4.6, -2.4, 4.6, 2.4, 4.8, cloth(LINEN, base=2.2, folds=.5)))
    s.part(f'hand_{q}', f'fore_{q}', (0, 8, 0), (-1.4, -.6, -2.2, 2.8, 3, 4.4, few), (-1.2, 2, -2.2, 2.4, 2.6, 4.4, few), (-2.1 if k > 0 else .3, .4, -3.2, 1.8, 2.8, 1.8, few))
    s.part(f'light_{q}', f'hand_{q}', (0, 1.8, 0), (-1.8, -2, -2.7, 3.6, 5.2, 5.4, lit(clay(SEAM, base=2.3))))
    s.part(f'thigh_{q}', 'body', (2.8 * k, 0, 0), (-2.7, 0, -2.8, 5.4, 9.4, 5.6, c), (-3, 0, -3.1, 6, 8, 6.2, cloth(INK, base=2.5, folds=.9, torn=2)))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 10, 0), (-2.4, -1.8, -2.7, 4.8, 3.4, 5, joint), (-2.2, 1.4, -2.1, 4.4, 8, 4.8, c), (-2.4, 5.6, -2.3, 4.8, 2.6, 5.2, cloth(LINEN, base=2, folds=.5)))
    s.part(f'foot_{q}', f'shin_{q}', (0, 9.6, 0), (-1.9, -.4, -4, 3.8, 2.4, 6.6, few))



def left_behind(name, parent, at, half, deep, size, rot, china_, side=1):
    """A hand that's still holding on: broken off at the wrist, the heel of it on one side, four fingers round the front, and a thumb round the back.
    half, deep: how far out from the middle of what it holds the hand has to go. side: which side its heel's on, 1 for his left."""
    z, bone = size, lambda p: pick(china_, 2.7 + 1.1 * p.light + .5 * p.noise(p.X, p.Y, p.Z, 3) - (1.6 if p.face not in ('top', 'bottom') and p.y == p.h - 1 else 0))
    crack = lambda p: (pick(SEAM, 1.2 + p.light), True)
    boxes = [(half, -2.3 * z, -2 * z, 1.7 * z, 4.6 * z, 4 * z, bone), (half - .3, -2.8 * z, -2.4 * z, .7, 5.6 * z, 4.8 * z, crack)]
    # Broken off, and not cleanly.
    boxes += [(half + 1.7 * z, -1.4 * z, -1.4 * z, 2.2 * z, 2.8 * z, 2.8 * z, bone), (half + 3.9 * z, -1.4 * z, -1.4 * z, 1.5 * z, 1.2 * z, 1.4 * z, bone), (half + 3.9 * z, .3 * z, 0, .8 * z, 1.1 * z, 1.4 * z, bone)]
    for i, long in enumerate((4.6, 5.6, 5.2, 3.8)):
        boxes += [(half + 1.3 * z - long * z, (-2.7 + 1.4 * i) * z, -deep - (1 + .25 * (i % 2)) * z, long * z, z, 1.2 * z, bone)]
    boxes += [(half + z - 3.4 * z, -2.4 * z, deep - .1, 3.4 * z, 1.3 * z, 1.2 * z, bone)]
    if side < 0: boxes = [(-x - w, y, z_, w, h, d, f) for x, y, z_, w, h, d, f in boxes]
    s.part(name, parent, at, *boxes, rot=rot)


# Everyone who ever held on till morning left something. He has stopped noticing.
OLD, NEW, GREY = hexes('5c5648 8a8270 b4aa94 d2c8b0 e6dec8'), hexes('5a6676 8c9aac b6c4d2 d6e0e8 f2f6f8'), hexes('484a50 6e7076 94969a b4b6b6 cccecb')
left_behind('held_arm', 'arm_right', (0, 4.4, 0), 2.6, 2.6, 1.15, (0, 0, 24), OLD, -1)
left_behind('held_shoulder', 'chest', (4.4, -9.4, .4), 3.4, 5, 1.2, (0, 0, -72), GREY)
left_behind('held_calf', 'shin_left', (0, 3.6, 0), 2.4, 2.4, .85, (0, 180, -20), NEW)
left_behind('held_waist', 'body', (0, -3, 0), 5, 3.3, 1.05, (0, 0, 28), NEW, -1)
left_behind('held_wrist', 'fore_left', (0, 2.4, 0), 2.1, 2.2, .85, (0, 0, -26), OLD)

R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', 8.6, 8, (1, -.7, -.4), False), 'right': ('arm_right', 'fore_right', 'hand_right', 8.6, 8, (-1, -.7, -.4), False),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 10, 9.6, (.35, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 10, 9.6, (-.35, 0, 1), True),
}, dict(left=(0, 0, 0), right=(0, 0, 0), leg_left=(3.6, 2, 0), leg_right=(-3.6, 2, 0)))
foot = lambda x, z, y=2, tip=0, out=0: {'to': (x, y, z), 'turn': (tip, out, 0)}
OFF = {'s': (.01, .01, .01)}


def P(left=(8.4, 18, 2), right=(-8.4, 18, 2), body=(0, 0, 0), by=(0, 0, 0), chest=(3, 0, 0), head=(2, 0, 0), lights=(0, 0), wrap=0, **k):
    p = R.pose(left={'to': left[:3], **({'pole': left[3]} if len(left) > 3 else {})}, right={'to': right[:3], **({'pole': right[3]} if len(right) > 3 else {})}, body={'r': body, 'p': by}, chest=chest, **k)
    p['head'] = head
    p['light_left'], p['light_right'] = ({'s': (v, v, v)} if v else OFF for v in lights)
    # The cloth hangs from the front thigh and off the back.
    p['wrap_front'] = (min(0, max(-70, min(p['thigh_left'][0], p['thigh_right'][0]) * .8)) - body[0] * .2 - wrap, 0, 0)
    p['wrap_back'] = (max(0, max(p['thigh_left'][0], p['thigh_right'][0]) * .7 - body[0]) + 3 + wrap, 0, 0)
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
LOW = dict(body=(20, 0, 0), by=(0, -4.6, -2.4), chest=(16, 0, 0), head=(-26, 0, 0), leg_left=foot(5.4, 4.4, out=-14), leg_right=foot(-5.4, -4, out=20), left=(7.6, 23, 13.5), right=(-7.4, 21, 11.5))
at = lambda base, **k: {**base, **k}
go('IDLE', 4.4, [(0, LOW), (.6, at(LOW, by=(.8, -5, -2.4), left=(8, 22, 14), right=(-7, 21.6, 11), body=(20, 2, 2))), (1.2, at(LOW, by=(1.2, -4.8, -2.4), left=(8, 24, 14), right=(-6.6, 20, 12), body=(20, 4, 2))), (1.6, at(LOW, by=(.4, -4.2, -2.2), left=(6, 23, 15), right=(-7, 22, 11), body=(19, 0, 0))), (2.3, at(LOW, by=(-.9, -5, -2.4), left=(7, 21.6, 12), right=(-8, 23, 13), body=(20, -4, -2))), (3, at(LOW, by=(-1.2, -4.8, -2.4), left=(6.6, 20.6, 12.5), right=(-7.6, 24, 14), body=(20, -5, -2), head=(-26, 3, 0))), (3.6, at(LOW, by=(-.4, -4.3, -2.2), right=(-6, 22, 14.4))), (4.4, LOW)], loop=True)


def sidle(t):
    """To his left: the near foot goes, the far one follows, and they never cross."""
    a = tau * t
    def f(u, x, z, out):
        u %= 1
        if u < .7: return foot(x + 7 * (.5 - u / .7), z, out=out)
        v = (u - .7) / .3
        return foot(x - 3.5 * cos(math.pi * v), z, 2 + 2.4 * sin(math.pi * v), out=out)
    return at(LOW, leg_left=f(t, 5.6, 4.2, -30), leg_right=f(t + .5, -5.6, -3.4, 6), by=(.8 * sin(a), -4.8 + .5 * cos(2 * a), -2.4), body=(20, 3 * sin(a), 2 * cos(a)), left=(7.6 + sin(a), 23 + .8 * sin(a), 13.5), right=(-7.4 + sin(a), 21 - .8 * sin(a), 11.5))


go('CIRCLE', 1.1, [(1.1 * i / 16, sidle(i / 16)) for i in range(17)], loop=True)


def walk(t):
    a = tau * t
    def f(u, x):
        u %= 1
        if u < .6: return foot(x, 9 * (1 - 2 * u / .6), 2 + 2.4 * max(0, u - .45) / .15, 34 * max(0, u - .45) / .15)
        v = (u - .6) / .4
        return foot(x, -9 * cos(math.pi * v), 2 + 2.6 * sin(math.pi * v) + 2.4 * (1 - v) ** 2, 40 * (1 - v * 1.4) if v < .8 else -5)
    return dict(leg_left=f(t, 2.6), leg_right=f(t + .5, -2.6), by=(.5 * sin(a), -.7 + .5 * cos(2 * a - .4), 0), body=(3, -6 * cos(a), 1.2 * sin(a)), chest=(2, 10 * cos(a), 0), head=(6, -4 * cos(a), 0), left=(8, 18.4, 1.5 - 5 * cos(a)), right=(-8, 18.4, 1.5 + 5 * cos(a)))


go('WALK', 1.1, [(1.1 * i / 16, walk(i / 16)) for i in range(17)], loop=True)
GRIPS = dict(left=(4, 26, 16), right=(-4, 24, 16))
DRAWN = dict(body=(6, 26, 0), by=(0, -7, -4), chest=(8, 24, 0), head=(-6, -40, 0), leg_left=foot(4.6, 6.4), leg_right=foot(-5, -5, out=34), left=(1.6, 22, 9.4, (1, .2, .2)), right=(-6.4, 20, 5))
go('THROW', 1.7, [(0, LOW), (.18, at(LOW, **GRIPS, body=(24, 0, 0), by=(0, -4, 0))), (.5, at(DRAWN, body=(8, 16, 0), chest=(8, 16, 0), head=(-6, -26, 0), by=(0, -5.6, -3))), (.8, DRAWN), (.88, at(DRAWN, by=(0, -7.6, -4), body=(9, 28, 0))),
                  (1.0, dict(body=(-6, -8, 0), by=(0, -.6, 2), chest=(-14, -14, 0), head=(-6, 16, 0), leg_left=foot(4.6, 7), leg_right=foot(-4.6, -5, 3.4, 34), left=(7, 39, 9, (1, 0, -.4)), right=(-5, 38, 10, (-1, 0, -.4)))), (1.1, dict(body=(16, -20, 0), by=(0, -2.6, 5), chest=(18, -18, 0), head=(-20, 30, 0), leg_left=foot(4.6, 7.4), leg_right=foot(-4.6, -5, 4.6, 48), left=(8, 28, 17), right=(-1, 25, 19))), (1.3, dict(body=(14, -18, 0), by=(0, -3, 4.4), chest=(14, -14, 0), head=(-18, 26, 0), leg_left=foot(4.6, 7), leg_right=foot(-4.6, -4.6, 3.4, 34), left=(9, 24, 14), right=(-3, 23, 15))), (1.7, LOW)])
# His hip goes in under yours, and turns.
SIDE = dict(body=(8, -72, 4), by=(-1, -7.4, 2), chest=(14, -8, 6), head=(-10, 62, 0), leg_left=foot(2, -4.6, out=-64), leg_right=foot(-1.4, 6, out=-70), right=(1, 16, 14, (-.6, -1, .3)), left=(8.6, 27, 7))
go('HIP_THROW', 1.7, [(0, LOW), (.2, at(LOW, **GRIPS, body=(20, -14, 0), by=(0, -4.6, 0))), (.55, at(SIDE, body=(8, -60, 2), by=(-1, -6, 1.6))), (.8, SIDE), (.88, at(SIDE, by=(-1, -8, 2), body=(9, -75, 5))), (1.0, dict(body=(38, -96, 0), by=(0, -2.8, -1), chest=(26, -26, 0), head=(-14, 70, 0), leg_left=foot(2.4, -4.6, out=-80), leg_right=foot(-1.4, 5.6, out=-80), right=(10, 27, 11, (-.4, .3, 1)), left=(13, 24, -4))), (1.1, dict(body=(44, -112, 0), by=(1, -4, -2), chest=(32, -34, 0), head=(-14, 80, 0), leg_left=foot(2.4, -4.6, out=-90), leg_right=foot(-1.4, 5.4, 3, 20, -88), right=(17, 19, 5, (-.4, .4, 1)), left=(15, 17, -7))), (1.28, dict(body=(36, -104, 0), by=(1, -3.8, -1), chest=(26, -30, 0), head=(-6, 76, 0), leg_left=foot(2.4, -4.6, out=-84), leg_right=foot(-1.4, 5.4, out=-80), right=(16, 21, 5, (-.4, .4, 1)), left=(14.6, 19, -6))), (1.7, LOW)])
HUG = dict(body=(20, 0, 0), by=(0, -8.4, -2), chest=(30, 0, 0), head=(10, 0, 0), leg_left=foot(5.4, 1.4, out=-22), leg_right=foot(-5.4, -1.4, out=22), left=(-5.4, 24, 8, (1, -.2, .5)), right=(5.4, 22, 9.2, (-1, -.2, .5)))
WIDE = dict(body=(-6, 0, 0), by=(0, -2, 0), chest=(-20, 0, 0), head=(-8, 0, 0), leg_left=foot(6, 1.4, out=-24), leg_right=foot(-6, -1.4, out=24), left=(21, 36, 0, (0, -.6, -1)), right=(-21, 36, 0, (0, -.6, -1)))
go('SHRUG', 1.6, [(0, LOW), (.35, at(HUG, by=(0, -6.4, -2), chest=(20, 0, 0), head=(2, 0, 0))), (.6, at(HUG, chest=(25, 0, 0), by=(0, -7.6, -2))), (.72, HUG), (.8, at(WIDE, wrap=26)), (.88, at(WIDE, chest=(-24, 0, 0), by=(0, -1.4, 0), wrap=34, left=(22, 33, -3, (0, -.6, -1)), right=(-22, 33, -3, (0, -.6, -1)))), (1.08, at(WIDE, left=(19, 28, 0), right=(-19, 28, 0), chest=(-8, 0, 0), wrap=8)), (1.6, LOW)])
KNEE = dict(leg_left=foot(5, 7, out=-10), leg_right=foot(-4, -9.4, 4, 66), by=(0, -9.4, 0))
go('TOUCH', 1.8, [(0, LOW), (.4, at(KNEE, by=(0, -7, 0), body=(8, 10, 0), chest=(14, 20, 6), head=(-14, -14, 0), right=(-5, 18, 13), left=(12, 14, 5), lights=(.5, 0))), (.72, at(KNEE, body=(6, 18, 0), chest=(12, 26, 10), head=(-14, -34, 0), right=(-6, 20, 11), left=(16, 9, 1), lights=(1, 0))), (.92, at(KNEE, body=(6, 20, 0), chest=(12, 29, 12), head=(-14, -38, 0), right=(-6.4, 20, 10), left=(16.6, 8.6, -1), lights=(1.12, 0))), (1.0, at(KNEE, body=(10, 0, 0), chest=(16, 4, 6), head=(-16, -4, 0), right=(-8, 19, 7), left=(12, 9, 14), lights=(1.1, 0))), (1.1, at(KNEE, body=(10, -14, 0), chest=(16, -22, 2), head=(-16, 20, 0), right=(-10, 18, 2), left=(-1, 13, 18), lights=(1, 0))), (1.3, at(KNEE, by=(0, -8.8, 0), body=(10, -14, 0), chest=(14, -22, 0), head=(-14, 22, 0), right=(-10, 18, 2), left=(-3, 17, 16), lights=(.5, 0))), (1.8, LOW)])
UPR = dict(leg_left=foot(4, 4, out=-10), leg_right=foot(-4, -4, out=20), by=(0, -2, 0))
go('STAND_TOUCH', 1.8, [(0, LOW), (.4, at(UPR, body=(4, 14, 0), chest=(4, 22, 0), head=(0, -20, 0), right=(-6, 24, 11), left=(13, 20, 4), lights=(.5, 0))), (.72, at(UPR, body=(2, 24, 0), chest=(2, 34, 6), head=(2, -46, 0), right=(-5, 25, 11), left=(14, 18, -6), lights=(1, 0))), (.92, at(UPR, body=(2, 27, 0), chest=(2, 37, 7), head=(2, -50, 0), right=(-5, 25, 10.6), left=(13.6, 18, -8), lights=(1.12, 0))), (1.0, at(UPR, body=(4, -14, 0), chest=(6, 2, 4), head=(0, 8, 0), right=(-10, 21, 3), left=(14, 19, 12), lights=(1.1, 0))), (1.12, at(UPR, body=(4, -80, 0), chest=(6, -34, 0), head=(2, 60, 0), leg_left=foot(4, 4, out=-70), leg_right=foot(-4, -4, 3, 24, -60), right=(4, 20, -9), left=(-10, 21, 13), lights=(1, 0))), (1.32, at(UPR, body=(4, -88, 0), chest=(4, -34, 0), head=(2, 64, 0), leg_left=foot(4, 4, out=-74), leg_right=foot(-4, -4, 2.6, 16, -66), right=(5, 20, -8), left=(-11, 22, 11), lights=(.5, 0))), (1.8, LOW)])
# He goes round on his feet, a half step at a time.
def face(deg, z=0, up=(0, 0), **k):
    a = math.radians(deg)
    r = lambda x, f: (x * cos(a) - f * sin(a), x * sin(a) + f * cos(a))
    out = dict(k)
    for q, sx, u in (('left', 1, up[0]), ('right', -1, up[1])):
        x, f = r(3.4 * sx, 0)
        out[f'leg_{q}'] = foot(x, f, 2 + u, u * 6, -deg if abs(deg) <= 180 else 0)
        x, f = r(8.2 * sx, 1.4)
        out.setdefault(q, (x, 18.2, f, (*r(sx, -.4), -.7)[0:1] + (-.7,) + (r(sx, -.4)[1],)))
    out['body'] = (out.get('body', (0, 0, 0))[0], -deg, 0)
    return out
go('TURN_AWAY', 1.2, [(0, LOW), (.25, dict(by=(0, -1, 0), head=(6, 0, 0))), (.45, dict(face(30, up=(0, 2.4)), by=(0, -.6, 0), head=(4, 20, 0))), (.62, dict(face(85, up=(2.4, 0)), by=(0, -.8, 0), head=(6, 24, 0), chest=(3, 8, 0))), (.82, dict(face(140, up=(0, 2.4)), by=(0, -.6, 0), head=(8, 10, 0))), (1.0, dict(face(176), by=(0, -.6, 0), head=(9, -4, 0))), (1.2, dict(face(180), head=(6, 0, 0)))], ends=True)
HOLDS = dict(left=(4.6, 30, 15, (1, -.8, 0)), right=(-4.6, 30, 15, (-1, -.8, 0)))
go('SHOULDERS', 2.2, [(0, LOW), (.4, dict(HOLDS, body=(6, 0, 0), by=(0, -1.4, 0), head=(4, 0, 0), leg_left=foot(4.4, 4), leg_right=foot(-4.4, -4, out=18))), (.62, dict(HOLDS, left=(4.2, 29.4, 14.6, (1, -.8, 0)), right=(-4.2, 29.4, 14.6, (-1, -.8, 0)), body=(7, 0, 0), by=(0, -2, 0), head=(8, 0, 0), leg_left=foot(4.4, 4), leg_right=foot(-4.4, -4, out=18))), (1.2, dict(HOLDS, left=(4.2, 30, 14, (1, -.8, 0)), right=(-4.2, 30, 14, (-1, -.8, 0)), body=(8, 0, 0), by=(0, -3, 0), head=(10, 0, 5), leg_left=foot(4.4, 4), leg_right=foot(-4.4, -4, out=18))), (1.45, dict(body=(2, -26, 0), by=(.6, -.6, 0), chest=(2, -20, 0), head=(6, 10, 0), left=(14, 33, 9, (.4, -1, -.4)), right=(6, 33, 14, (-.4, -1, 0)), leg_left=foot(4.4, 4, out=-24), leg_right=foot(-4.4, -4, 3, 16))), (1.7, dict(body=(5, -36, 0), by=(.8, -1.8, 0), chest=(6, -28, 0), head=(8, 12, 0), left=(16, 28, 6, (.4, -1, -.4)), right=(9, 28, 12, (-.4, -1, 0)), leg_left=foot(4.4, 4, out=-24), leg_right=foot(-4.4, -4, 3, 16))), (1.85, dict(body=(4, -34, 0), by=(.8, -1.4, 0), chest=(4, -24, 0), head=(6, 16, 0), left=(15, 25, 5), right=(6, 25, 12), leg_left=foot(4.4, 4, out=-24), leg_right=foot(-4.4, -4, 3, 16))), (2.2, {})])
go('STOOP', 2.1, [(0, walk(0)), (.35, dict(walk(.25), body=(20, 0, 0), chest=(16, 0, 0), head=(-6, 0, 0), by=(0, -4, 0), left=(8, 33, 11))), (.75, dict(walk(.62), body=(46, 0, 0), chest=(30, 6, 0), head=(-34, 0, 0), by=(0, -8, -3), left=(8, 29, 17), right=(-7, 12, 8))), (1.2, dict(walk(1.05), body=(48, 0, 0), chest=(30, -6, 0), head=(-36, 0, 0), by=(0, -8, -3), left=(8.6, 29, 11), right=(-7, 12, 12))), (1.6, dict(walk(1.45), body=(26, 0, 0), chest=(14, 0, 0), head=(-14, 0, 0), by=(0, -4, -1), left=(9, 24, 2))), (2.1, walk(2))])
BENT = dict(body=(8, 0, 0), by=(0, -2.4, 0), chest=(12, -10, 0), head=(20, 8, 0), leg_left=foot(3.6, 3.4), leg_right=foot(-3.6, -2, out=16), left=(7.6, 18, 4))
HAND = (-1.6, 32, 15.4, (-1, -.5, 0))
go('BLESS', 4.4, [(0, {}), (.5, dict(head=(12, 0, 0), chest=(6, 0, 0))), (1.1, dict(BENT, right=(-3, 35, 14, (-1, -.5, 0)), lights=(0, .5))), (1.4, dict(BENT, right=HAND, lights=(0, .7))), (2.0, dict(BENT, right=(-1.6, 31.6, 15.4, (-1, -.5, 0)), head=(22, 8, 4), lights=(0, .78))), (2.8, dict(BENT, right=HAND, head=(24, 8, 5), chest=(13, -10, 0), lights=(0, .74))), (3.3, dict(BENT, right=(-1.8, 33.4, 15, (-1, -.5, 0)), head=(16, 6, 2), lights=(0, .6))), (3.8, dict(chest=(4, 0, 0), head=(8, 0, 0), right=(-6, 25, 9), lights=(0, .3))), (4.4, {})])
s.settle()
MADE = [s]
