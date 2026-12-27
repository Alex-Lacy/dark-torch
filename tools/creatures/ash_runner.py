"""The runner on Keter's courses: somebody who ran here once, in ash. It has no face, and what's behind it comes off as it goes.
Where its heart was there is an hourglass: it has forgotten who it was and still keeps its time. The hourglass is Astra's idea."""
import math

import limbs
from limbs import Limbs, smooth
from sculpt import *

ASH = hexes('1c1917 2c2825 3d3833 4f4941 655d53 857b6e a89d8d')
GOLD = hexes('b98a34 e8bd55 ffe08a')


def ash(base=2.4, worn=.5):
    """Dark ash packed into a shape in thin level layers, grey where it has settled on whatever faces up. No patches: patches look like a soldier's clothes."""
    under = stone(ASH, base=base, rough=.5)

    def at(s):
        # What's written round the start is in it too, in a few cracks that run a long way. They're dull: the one light on it is the hourglass.
        if abs(s.noise(s.X + 11, s.Y * 1.1, s.Z, 6.5)) < .012 + .01 * worn and s.face not in ('bottom', 'top'): return GOLD[0]
        c = under(s)
        # One layer in three or so is a line of paler or darker ash, right round it.
        line = s.noise(0, s.Y * 5.1, 0, 2.2)
        if line > .4: c = pick(ASH, base + .9 + s.light)
        elif line < -.4: c = pick(ASH, base - .9 + s.light)
        # Settled on it from above, and thinning on the way down.
        if s.face == 'top' and s.r.random() < .75: c = pick(ASH, base + 2.6 + s.r.random())
        elif s.face not in ('top', 'bottom') and s.y < 1 and s.r.random() < .4: c = pick(ASH, base + 1.8)
        return c
    return at


LOOSE = ash(2.7, .9)


def shreds(s):
    """Ash that is coming off: whole where it starts, and in holes where it ends."""
    if s.r.random() < (s.y + .5) / s.h * .85: return None
    return LOOSE(s)


BODY, LIMB, PLAIN = ash(), ash(2.2), ash(1.9, -1)
s = Sculpt('AshRunner', 'keter/ash_runner', seed=341, note='Somebody ran here once.')
s.part('body', None, (0, 4, 0), (-3.4, -3, -2.2, 7, 5, 4, BODY), (-3.8, -.6, -2.5, 8, 2, 5, ash(1.8)))
s.part('chest', 'body', (0, -3, 0), (-3.2, -3.2, -2, 6, 3, 4, PLAIN), (-4, -8.4, -2.4, 2, 6, 5, PLAIN), (2, -8.4, -2.4, 2, 6, 5, PLAIN), (-4.6, -10.2, -1.8, 9, 2, 4, ash(2.6)))
# The chest is open right through, and the hourglass hangs in it. It's the same either way up.
SAND = lambda s: (GOLD[2] if s.face in ('front', 'back') else GOLD[1], True)
CAP = lambda s: ASH[5] if s.face != 'bottom' else ASH[3]
s.part('glass', 'chest', (0, -5.7, 0), (-1.5, -2.5, -1, 3, 1, 2, CAP), (-1, -1.5, -.5, 2, 1, 1, SAND), (-.5, -.5, -.5, 1, 1, 1, SAND), (-1, .5, -.5, 2, 1, 1, SAND), (-1.5, 1.5, -1, 3, 1, 2, CAP))
s.part('head', 'chest', (0, -10, 0), (-1.4, -2, -1.4, 3, 3, 3, LIMB), (-3, -8.6, -3.2, 6, 7, 6, BODY), (-2.4, -9.4, -2.4, 5, 1, 5, ash(2.4)), (-2.4, -8, 2.4, 5, 4, 2, ash(2.3)))
# Only where a face would be, worn smooth.
s.paint('head', 1, 'front', 0, 1, ['......', '.dddd.', 'dkddkd', '.dddd.', '..dd..'], {'d': ASH[1], 'k': ASH[0]})
s.part('streams', 'chest', (0, -8.6, 2.4), (-4.6, 0, -.4, 3, 9, 1, shreds), (1.6, 0, -.2, 3, 7, 1, shreds))
s.part('wake', 'body', (0, -1, 2.4), (-3, 0, -.4, 6, 7, 1, shreds), (-1, .6, .2, 2, 11, 1, shreds))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{q}', 'chest', (5.2 * k, -9, 0), (-1.5, -1.3, -1.5, 3, 9, 3, LIMB))
    s.part(f'fore_{q}', f'arm_{q}', (0, 7.6, 0), (-1.2, -.6, -1.3, 2, 8, 3, LIMB))
    s.part(f'hand_{q}', f'fore_{q}', (0, 7, 0), (-1.1, -.4, -1.4, 2, 3, 3, ash(2.3)))
    s.part(f'thigh_{q}', 'body', (1.9 * k, .4, 0), (-1.9, 0, -2, 4, 10, 4, LIMB))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 9.6, 0), (-1.5, -1, -1.6, 3, 10, 3, LIMB), (-1.3, 1, .6, 3, 4, 1, LIMB))
    s.part(f'foot_{q}', f'shin_{q}', (0, 8.4, 0), (-1.5, -.2, -3.8, 3, 2, 5, ash(2.3)))

R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', 7.6, 7, (.6, -.3, -1), False), 'right': ('arm_right', 'fore_right', 'hand_right', 7.6, 7, (-.6, -.3, -1), False),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 9.6, 8.4, (.1, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 9.6, 8.4, (-.1, 0, 1), True),
}, dict(left=(6.6, 14, 1), right=(-6.6, 14, 1), leg_left=(2.4, 1.6, 1), leg_right=(-2.4, 1.6, -1)))
foot = lambda x, y, z, tip=0, out=0: {'to': (x, y, z), 'turn': (tip, out, 0)}


def P(body=(0, 0, 0), by=(0, 0, 0), chest=(2, 0, 0), face=(0, 0), streams=6, wake=4, glass=0, **k):
    """face: where the head looks in the world, up and then to its left."""
    p = R.pose(body={'r': body, 'p': by}, chest=chest, **k)
    _, m = R.frame('chest', p)
    p['head'] = limbs.angles(limbs.mul(limbs.flip(m), limbs.turn(-face[0], -face[1], 0)))
    p['streams'], p['wake'] = (streams, 0, 0), (wake, 0, 0)
    p['glass'] = (0, 0, glass)
    return p


# Every movement starts from the same way of counting turns, so that one can be drawn part way into another.
STAND = P()


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(-1, dict(STAND))] + [(t, P(**k)) for t, k in keys])[1:], **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
# On its marks: the back knee all but down, both hands on the ground, looking along the course.
MARKS = dict(body=(52, 0, 0), by=(0, -10.6, -1), chest=(20, 0, 0), leg_left=foot(2.4, 1.6, 6), leg_right=foot(-2.4, 3.6, -9.5, 52), left=(5.4, 2.4, 14.5), right=(-5.4, 2.4, 14.5), face=(4, 0), streams=-34, wake=-24)
# It turns its glass over, and then back, as anybody would who has been waiting a while.
go('WAIT', 4, [(0, MARKS), (.9, dict(MARKS, by=(0, -10.4, -.8), streams=-30)), (1.4, dict(MARKS, by=(0, -10.5, -.9), streams=-33, glass=180)), (2, dict(MARKS, by=(0, -10.7, -1), streams=-37, glass=180)),
                (3, dict(MARKS, by=(0, -10.5, -1.2), streams=-32, glass=180)), (3.5, dict(MARKS, by=(0, -10.55, -1.1), streams=-33)), (4, MARKS)], loop=True)
# The near hand comes up and pats the empty place at its left, twice.
LEAN = dict(MARKS, body=(48, 0, 5), chest=(18, 14, 6), by=(.6, -10.4, -1))
go('PAT', 2.4, [(0, MARKS), (.35, dict(LEAN, left=(11, 9, 9, ))), (.6, dict(LEAN, left=(14, 2.2, 6))), (.85, dict(LEAN, left=(13.6, 7, 6.6))), (1.1, dict(LEAN, left=(14, 2.2, 6))), (1.5, dict(LEAN, left=(14, 2.4, 6))), (1.9, dict(LEAN, left=(9, 8, 12))), (2.4, MARKS)], loop=True)
SET = dict(MARKS, body=(76, 0, 0), by=(0, -5.4, 3), chest=(14, 0, 0), leg_right=foot(-2.4, 3.2, -9.5, 46), left=(5.4, 2.4, 16.5), right=(-5.4, 2.4, 16.5), face=(-2, 0), streams=-50, wake=-40)
go('SET', 1, [(0, SET), (.5, dict(SET, by=(0, -5.1, 3.4))), (1, SET)], loop=True)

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
    hip, sway, swing = -9 * cos(a - .5), sin(a - .3), cos(a - .5)
    arm = lambda k, w: (k * (5.8 - 1.6 * max(0, w)), 24 + 3.4 * abs(w) + 1.5 * w, 3.5 + 9 * w)
    return dict(leg_left=foot(1.2, yl, zl, hl), leg_right=foot(-1.2, yr, zr, hr), by=(0, -1.2 + 1.1 * cos(2 * a - tau * .82), 0), body=(13, hip, 2 * sway), chest=(8, -2.3 * hip, -2 * sway),
                left=arm(1, -swing), right=arm(-1, swing), face=(2, 0), streams=52 + 10 * sin(2 * a + .6), wake=44 + 9 * sin(2 * a))


go('RUN', .5, [(.5 * i / 16, run(i / 16)) for i in range(17)], loop=True)
# Through the air faster than anybody runs: laid out along the way it's going.
FLY = dict(body=(66, 0, 0), by=(0, 0, 0), chest=(8, 0, 0), face=(-4, 0), leg_left=foot(1.8, 13, -14, 70), leg_right=foot(-1.8, 10, -13, 74), left=(9, 21, 3), right=(-9, 21, 3), streams=14, wake=10)
go('FLY', 1, [(0, FLY), (.5, dict(FLY, leg_left=foot(1.8, 11, -13.4, 72), leg_right=foot(-1.8, 12.4, -14, 70), left=(9.4, 22.4, 2.6), right=(-9.4, 22.4, 2.6), streams=22, wake=18)), (1, FLY)], loop=True)
# It has got there first, and looks back at whoever is coming, and waves them on.
BECK = dict(body=(0, 0, 0), chest=(3, 0, 0), leg_left=foot(3, 1.6, 2.4), leg_right=foot(-2.6, 1.6, -1.6, 0, 18), left=(5.4, 15, -1), face=(0, 0))
go('BECKON', .9, [(0, dict(BECK, right=(-9, 33, 8))), (.3, dict(BECK, right=(-7.4, 38, 1), chest=(0, -4, 0))), (.55, dict(BECK, right=(-7.6, 36, 3))), (.9, dict(BECK, right=(-9, 33, 8)))], loop=True)
s.settle(leave=('streams', 'wake'))
MADE = [s]
