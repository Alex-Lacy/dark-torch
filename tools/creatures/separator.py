"""Whoever is met on the Bridge of the Separator. One being three ways, and it has no face in any of them: a fair one that goes along beside you
with a light, one that won't turn round, and a foul one with a brand burning in it for everything you killed. They're of one height and one cut
of robe, so that the foul one can be seen to be the fair one, burnt."""
import math
import random

from limbs import Limbs, between, smooth
from sculpt import *

IVORY = hexes('8f7f66 b8a888 d9ccad eee5cd faf5e6 fffdf6')
WAX = hexes('b9a58c d6c5aa ebdfc8 f7f0df fffaf0')
GILT = hexes('6b4a1a 99702a c79a45 e6c274 f7e2a4')
GREY = hexes('2b2d33 3d4047 53575f 6b7078 858b92 a2a8ad')
STONE = hexes('4a4c52 62666d 7c8188 969ba1 b0b4b8')
ASH = hexes('0f0b0d 1c1416 2b2022 3d2f2f 52403d 6b5650')
CHAR = hexes('120c0d 221616 352322 4c3430 654840 7f6053')
WOOD = hexes('2a2019 43342a 5f4b3a 7b634c 967c60')
GLASS = hexes('ffd27a ffe6a6 fff3cd fffdf0')
COAL = hexes('8e1410 c4241a ea4420 ff7a34 ffc27a')

sin, cos, tau, pi = math.sin, math.cos, 2 * math.pi, math.pi


def edged(of, trim, rows=1, sides=True):
    """A cloth with a border woven along its foot, and up its two edges."""
    def at(s):
        if s.face in ('front', 'back') and (s.y >= s.h - rows or sides and s.x in (0, s.w - 1)): return pick(trim, 2 + .8 * s.light + .7 * s.noise(s.X, s.Y, s.Z, 2))
        return of(s)
    return at


def smoothed(ramp):
    """Where a face would be: worn quite blank, like a step."""
    def at(s):
        t = len(ramp) * .62 + .7 * s.light - .28 * abs(s.x - (s.w - 1) / 2) - .5 * max(0, s.y - s.h + 3)
        return pick(ramp, t)
    return at


def robed(name, path, seed, note, wool, flesh, trim, torn=0):
    s = Sculpt(name, path, seed=seed, note=note)
    c = lambda base, folds=1.0, **k: cloth(wool, base=base, folds=folds, **k)
    s.part('body', None, (0, 4, 0), (-4.4, -2, -2.8, 9, 9, 6, c(3.6, .9)), (-4.8, -1.4, -3.2, 10, 2, 6, trim))
    # The skirt is in four gores, that open when it walks.
    s.part('front', 'body', (0, .5, -2.6), (-5, 0, -1.2, 10, 19, 2, edged(c(3.7, 1.1, torn=torn), GILT if name == 'BridgeFair' else wool[:4])), (-1.5, 0, -1.9, 3, 17, 1, c(4.2, .5)))
    s.part('back', 'body', (0, .5, 2.6), (-5, 0, -.8, 10, 19, 2, c(3.2, 1.2, torn=torn)), (-4, 8, .6, 8, 11, 2, c(3.0, 1.2, torn=torn)))
    s.both('gore', 'body', (3.8, .5, 0), (-.6, 0, -3, 2, 19, 6, c(3.4, 1.1, torn=torn)))
    s.part('chest', 'body', (0, -1.6, 0), (-4, -11.4, -2.7, 8, 12, 5, c(3.8, .7)), (-1.5, -11, -3.3, 3, 11, 1, c(4.2, .4)))
    s.part('mantle', 'chest', (0, -11, 0), (-6, -1.4, -3.6, 12, 3, 7, c(4.2, .6)), (-6.6, 1.4, -4, 13, 4, 8, edged(c(3.7, 1.1, torn=1), GILT if name == 'BridgeFair' else wool[:4], sides=False)))
    s.part('head', 'chest', (0, -12, 0), (-1.4, -2, -1.4, 3, 3, 3, clay(flesh, base=2)), (-2.9, -8.6, -3, 6, 7, 6, smoothed(flesh)))
    # The veil: open in front, and nothing to be seen when you look in.
    s.part('veil', 'head', (0, -8.6, 0), (-3.6, -.9, -3.6, 7, 1, 7, c(4.4, .4)), (-4, 0, -3.8, 1, 11, 7, c(3.9, .8)), (3, 0, -3.8, 1, 11, 7, c(3.9, .8)), (-3.4, 0, -4.1, 7, 2, 1, c(4.4, .5)))
    s.part('fall', 'veil', (0, 0, 3.4), (-3.9, -.4, -.5, 8, 21, 1, edged(c(3.7, 1.0, torn=torn), GILT if name == 'BridgeFair' else wool[:4])))
    s.both('arm', 'chest', (5, -10, 0), (-1.8, -1.2, -2, 4, 10, 4, c(3.6, .8)))
    s.both('fore', 'arm_{}', (0, 8.6, 0), (-2, -1.2, -2.3, 4, 8, 5, c(3.8, .8)), (-1.8, 5.8, -.6, 4, 7, 3, edged(c(3.2, 1.0, torn=1), GILT if name == 'BridgeFair' else wool[:4], sides=False)))
    s.both('hand', 'fore_{}', (0, 7.4, 0), (-.9, -.8, -1.4, 2, 3, 3, clay(flesh, base=2.6)), (-.8, 1.8, -1.4, 1, 3, 1, clay(flesh, base=2.4)), (-.8, 1.8, -.2, 1, 3, 1, clay(flesh, base=2.7)), (-.8, 1.8, 1, 1, 2, 1, clay(flesh, base=2.3)))
    return s


def poses(s, rest):
    R = Limbs(s, {'left': ('arm_left', 'fore_left', 'hand_left', 8.6, 7.4, (1, -.5, -.6), False), 'right': ('arm_right', 'fore_right', 'hand_right', 8.6, 7.4, (-1, -.5, -.6), False)}, {})

    def P(left=rest['left'], right=rest['right'], body=(0, 0, 0), by=(0, 0, 0), chest=(2, 0, 0), head=(4, 0, 0), sway=(0, 0), step=0, lamp=(0, 0), turn_left=None, turn_right=None):
        arm = lambda to, t: {'to': to, **({'turn': t} if t else {})}
        p = R.pose(left=arm(left, turn_left), right=arm(right, turn_right), body={'r': body, 'p': by}, chest=chest)
        p['head'] = head
        p['front'] = (-body[0] - 3 - max(0, 13 * abs(step)) - sway[0], 0, sway[1] * .4)
        p['back'] = (-body[0] + 3 + max(0, 12 * abs(step)) - sway[0], 0, sway[1] * .4)
        p['gore_left'], p['gore_right'] = (-body[0] - 9 * step - sway[0], 0, -2 + sway[1]), (-body[0] + 9 * step - sway[0], 0, 2 + sway[1])
        p['fall'] = (2 - head[0] - chest[0] - body[0] + max(0, -sway[0]), 0, sway[1] * .6)
        if 'lantern' in s.parts: p['lantern'] = (lamp[0], 0, lamp[1])
        return p

    def go(name, seconds, keys, **more):
        s.move(name, seconds, smooth(between(P, keys, .1)), **more)
    return go


# ---- The fair one ----

f = robed('BridgeFair', 'gevurah/bridge_fair', 311, 'It goes along beside whoever has done no harm, with a light.', IVORY, WAX, metal(GILT, base=2.6))
f.part('staff', 'hand_left', (-.4, 1.2, -1.6), (-.5, -24, -.5, 1, 45, 1, wood(WOOD, base=2.6)), (-1, -3, -1, 2, 6, 2, cloth(IVORY, base=2.4, folds=.4)), (-1, -24.6, -1, 2, 2, 2, metal(GILT, base=2.6)), (-.5, -25, -6, 1, 1, 6, wood(WOOD, base=3)), (-.5, -24.4, -7, 1, 2, 1, metal(GILT, base=2.6)))
f.part('lantern', 'staff', (0, -22.6, -6.5), (-.5, 0, -.5, 1, 3, 1, iron(GILT, worn=.4, base=2)), (-1.5, 3, -1.5, 3, 1, 3, metal(GILT, base=3)), (-2.5, 4, -2.5, 5, 1, 5, metal(GILT, base=2.4)), (-1.6, 5, -1.6, 3, 5, 3, lit(clay(GLASS, base=2.2, rough=.4))),
       *((x, 5, z, 1, 5, 1, metal(GILT, base=1.6)) for x in (-2.4, 1.4) for z in (-2.4, 1.4)), (-2.5, 10, -2.5, 5, 1, 5, metal(GILT, base=2)), (-.5, 11, -.5, 1, 2, 1, metal(GILT, base=3)))
UP = (0, 0, 0)
go = poses(f, dict(left=(9, 22, 5), right=(-3.4, 23, 5)))
go('IDLE', 4.8, [(4.8 * i / 8, dict(chest=(2 + .8 * sin(tau * i / 8), 0, 0), head=(5 + 1.4 * sin(tau * i / 8 - .6), 3 * sin(tau * i / 8), 0), by=(0, .25 * sin(tau * i / 8), 0), sway=(1.2 * sin(tau * i / 8), 1.2 * cos(tau * i / 8)),
                                     lamp=(4 * sin(tau * i / 8), 3 * cos(tau * i / 8)), turn_left=UP, right=(-3.4, 23 + .3 * sin(tau * i / 8), 5))) for i in range(9)], loop=True)


def strolls(t):
    a = tau * t
    # The staff goes down with every other step, and stays where it's put until it's passed.
    u = (t + .1) % 1
    at, high = (8 - 12 * u / .7, 0) if u < .7 else (8 - 12 * (.5 + .5 * cos(pi * (u - .7) / .3)), 2.6 * sin(pi * (u - .7) / .3))
    return dict(left=(9, 22 + high, at + 1), turn_left=(6 * (at - 2) / 6, 0, 0), right=(-3.4, 23 + .4 * cos(2 * a), 5), by=(.5 * sin(a), .5 * cos(2 * a), 0), body=(3, -4 * cos(a), 1 * sin(a)), chest=(3, 6 * cos(a), 0), head=(4, -2 * cos(a), 0),
                step=sin(a), sway=(3 * cos(2 * a), 2 * sin(a)), lamp=(9 * sin(2 * a - .8), 4 * cos(a)))


go('MOVE', 1.4, [(1.4 * i / 16, strolls(i / 16)) for i in range(17)], loop=True)

# ---- The one that won't turn round ----

g = robed('BridgeTurned', 'gevurah/bridge_turned', 312, "Its back is to you, and it's the same all the way round.", GREY, STONE, cloth(GREY, base=1.6, folds=.4), torn=1)
go = poses(g, dict(left=(1.4, 20, -4.6), right=(-1.4, 19, -5.4)))
go('IDLE', 5.6, [(5.6 * i / 8, dict(chest=(1 + .7 * sin(tau * i / 8), 0, 0), head=(9 + 1.2 * sin(tau * i / 8 - .6), 0, 0), by=(0, .2 * sin(tau * i / 8), 0), sway=(2 * sin(tau * i / 8) - 1, 2 * cos(tau * i / 8)))) for i in range(9)], loop=True)
go('MOVE', 1.6, [(1.6 * i / 12, dict(chest=(2, 3 * cos(tau * i / 12), 0), head=(9, 0, 0), by=(.4 * sin(tau * i / 12), .4 * cos(2 * tau * i / 12), 0), body=(2, -3 * cos(tau * i / 12), 0), step=sin(tau * i / 12), sway=(2 * cos(2 * tau * i / 12), 1.4 * sin(tau * i / 12)))) for i in range(13)], loop=True)

# ---- The foul one ----

b = Sculpt('BridgeFoul', 'gevurah/bridge_foul', seed=313, note='It bars the edge. Each brand is something killed, and goes black as it is paid for.')
flesh, rag = clay(CHAR, rough=1.2, base=2.5), lambda base, torn=5, folds=1.3: cloth(ASH, base=base, folds=folds, torn=torn, down=1.2)


def ribbed(s):
    """Skin drawn tight over its ribs."""
    c = flesh(s)
    return c if s.face in ('top', 'bottom') or (s.y + (abs(s.x - s.w // 2) if s.face in ('front', 'back') else 0) // 2) % 3 else pick(CHAR, .9 + .4 * s.light)


b.part('body', None, (0, 5, 0), (-3.4, -2, -2.2, 7, 4, 4, flesh), (-4, -1.4, -2.8, 8, 3, 6, rag(2.6, 1)))
b.part('front', 'body', (0, .6, -2.4), (-3.6, 0, -.6, 7, 12, 1, rag(3, 7)), (-1.4, 0, -1.2, 3, 9, 1, rag(3.4, 5)))
b.part('back', 'body', (0, .6, 2.4), (-3.8, 0, -.4, 8, 15, 1, rag(2.6, 8)))
b.both('gore', 'body', (3.6, .6, 0), (-.5, 0, -2.4, 1, 13, 5, rag(2.8, 7)))
b.part('chest', 'body', (0, -1.4, 0), (-2.6, -5, -1.8, 5, 6, 4, flesh), (-4, -12, -2.6, 8, 8, 5, ribbed), (-1.2, -12, 1.8, 2, 11, 1, horn(CHAR, ring=2, base=3.4)))
b.part('mantle', 'chest', (0, -11.4, 0), (-5.6, -1.4, -3, 11, 3, 6, rag(3.4, 1)), (-6, 1, 1.4, 12, 8, 2, rag(2.6, 6)), (-6.2, 1, -3, 4, 5, 5, rag(3, 4)))
b.part('head', 'chest', (0, -12, -1), (-1.4, -2, -1.4, 3, 3, 3, flesh), (-2.9, -8.6, -3, 6, 7, 6, smoothed(CHAR)), (-1.6, -6.6, -3.4, 3, 4, 1, flat((9, 5, 6))), (-1.2, -2.8, -3.2, 1, 2, 1, flat((9, 5, 6))))
b.part('veil', 'head', (0, -8.6, 0), (-3.6, -.9, -3.6, 7, 1, 7, rag(3.6, 0)), (-4, 0, -3.8, 1, 9, 7, rag(3.2, 7)), (3, 0, -3.8, 1, 10, 7, rag(3.2, 4)), (-3.4, 0, -4.1, 7, 2, 1, rag(3.6, 1)))
b.part('fall', 'veil', (0, 0, 3.4), (-3.9, -.4, -.5, 8, 17, 1, rag(3, 9)))
b.both('arm', 'chest', (4.8, -10, 0), (-1.8, -1.8, -1.8, 4, 4, 4, flesh), (-1.3, 1.6, -1.4, 3, 9, 3, flesh), (-2, -1.4, -2.2, 4, 7, 4, rag(3, 5)))
b.both('fore', 'arm_{}', (0, 10, 0), (-1.5, -1.3, -1.6, 3, 3, 3, clay(CHAR, base=3.2)), (-1.2, 1, -1.3, 2, 9, 3, flesh))
# Too big for it, and flat.
b.both('hand', 'fore_{}', (0, 10, 0), (-1, -.8, -2.4, 2, 5, 5, flesh), *((-.8, 4, z, 1, n, 1, clay(CHAR, base=2.8)) for z, n in ((-2.4, 4), (-1.1, 5), (.2, 5), (1.5, 4))), (-.8, 1, -3.6, 1, 4, 1, clay(CHAR, base=2.8)))
b.both('thigh', 'body', (1.9, 1, 0), (-1.6, -.6, -1.7, 3, 10, 3, flesh))
b.both('shin', 'thigh_{}', (0, 9, 0), (-1.3, -1.2, -1.5, 3, 3, 3, clay(CHAR, base=3.2)), (-1, 1.4, -1.2, 2, 8, 2, flesh))
b.both('foot', 'shin_{}', (0, 8.6, 0), (-1.1, -.4, -3.6, 2, 2, 5, flesh))
# The bow it pulls out of its own brands.
ember_ = lit(clay(COAL, base=2, rough=1.8))
b.part('bow', 'hand_left', (0, 3.4, -.4), (-.5, -1.6, -.9, 1, 3, 1, ember_), rot=(90, 0, 0))
b.part('bow_up', 'bow', (0, -1.4, -.4), (-.5, -8, -.5, 1, 8, 1, ember_), rot=(-22, 0, 0))
b.part('bow_low', 'bow', (0, 1.4, -.4), (-.5, 0, -.5, 1, 8, 1, ember_), rot=(22, 0, 0))
b.part('bow_tip', 'bow_up', (0, -7.6, 0), (-.5, -4, -.5, 1, 4, 1, ember_), rot=(40, 0, 0))
b.part('bow_toe', 'bow_low', (0, 7.6, 0), (-.5, 0, -.5, 1, 4, 1, ember_), rot=(-40, 0, 0))
b.part('shaft', 'hand_right', (0, 5, -1), (-.5, -1, -.5, 1, 20, 1, ember_), (-1, 19, -1, 2, 2, 2, ember_))

# Thirty places for a brand, and which of them go first. Where, on which side of it ('z' for its front, 'Z' its back, 'x' and 'X' its flanks), and how it leans.
PLACES = [('chest', -2.4, -10, 'z', -2.7), ('chest', 0, -8.4, 'z', -2.7), ('chest', 2.4, -10.2, 'z', -2.7), ('chest', -2.6, -6.6, 'z', -2.7), ('chest', 2.4, -6.4, 'z', -2.7), ('chest', -.6, -4, 'z', -1.9), ('chest', 1.4, -2.6, 'z', -1.9),
          ('mantle', -3.6, 4, 'Z', 3.4), ('mantle', 0, 3.4, 'Z', 3.4), ('mantle', 3.4, 5, 'Z', 3.4), ('fall', -1.6, 9, 'Z', .5), ('fall', 1.6, 5, 'Z', .5),
          ('head', 1.7, -6.8, 'z', -3), ('fore_left', .2, 3, 'z', -1.4), ('fore_left', .2, 7, 'z', -1.4), ('fore_right', -.2, 4, 'z', -1.4), ('fore_right', -.2, 8, 'z', -1.4), ('fore_left', .9, 5, 'X', .9), ('fore_right', -1.3, 6, 'x', -1.2),
          ('arm_left', .2, 7.6, 'z', -1.5), ('arm_right', -.2, 7.4, 'z', -1.5), ('arm_left', 1.8, 6.8, 'X', 1.8), ('arm_right', -1.4, 7, 'x', -1.4), ('front', -2.4, 4, 'z', -.7), ('front', 2.4, 5.6, 'z', -.7), ('back', -2, 5, 'Z', .7), ('back', 1.8, 8, 'Z', .7),
          ('thigh_left', 0, 6, 'z', -1.8), ('thigh_right', 0, 4.6, 'z', -1.8), ('shin_right', 0, 4.6, 'z', -1.3)]
at_random = random.Random(41)
at_random.shuffle(PLACES)
MARKS = [((0, 0, 4),), ((0, 0, 4), (1, 1, 2)), ((0, 0, 5), (-1, 0, 3)), ((-1, 0, 3), (1, 0, 3)), ((0, 0, 3), (1, 2, 1), (-1, 2, 1))]
for k, (on, x, y, side, z) in enumerate(PLACES):
    for name, mat, out in ((f'brand_{k}', ember_, .5), (f'spent_{k}', clay(ASH, base=.6, rough=.5), .3)):
        o = -out if side in 'zx' else out - 1
        turn = at_random.uniform(-50, 50) if name[0] == 'b' else turn
        boxes = [((dx - .5, dy - 2, o, 1, n, 1) if side in 'zZ' else (o, dy - 2, dx - .5, 1, n, 1)) + (mat, {'share': f'{name[0]}{n}'}) for dx, dy, n in MARKS[k % 5]]
        b.part(name, on, (x, y, z) if side in 'zZ' else (z, y, x), *boxes, rot=(0, 0, turn) if side in 'zZ' else (turn, 0, 0))

R = Limbs(b, {'left': ('arm_left', 'fore_left', 'hand_left', 10, 10, (1, -.6, -.7), False), 'right': ('arm_right', 'fore_right', 'hand_right', 10, 10, (-1, -.6, -.7), False),
              'leg_left': ('thigh_left', 'shin_left', 'foot_left', 9, 8.6, (.3, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 9, 8.6, (-.3, 0, 1), True)},
          dict(left=(0, 0, 0), right=(0, 0, 0), leg_left=(0, 0, 0), leg_right=(0, 0, 0)))
foot = lambda x, z, y=1.6, tip=0, out=0: {'to': (x, y, z), 'turn': (tip, out, 0)}


def P(left=(9.4, 17, 4), right=(-9.4, 16, 3), body=(6, 0, 0), by=(0, -2.4, 0), chest=(16, 0, 0), head=(-12, 0, 0), leg_left=foot(.5, 5), leg_right=foot(-.5, -4.6, out=16), blow=0, bow=0, shaft=0, turn_left=None, turn_right=None, pole_left=None, pole_right=None):
    arm = lambda to, t, p: {'to': to, **({'turn': t} if t else {}), **({'pole': p} if p else {})}
    p = R.pose(left=arm(left, turn_left, pole_left), right=arm(right, turn_right, pole_right), leg_left=leg_left, leg_right=leg_right, body={'r': body, 'p': by}, chest=chest)
    p['head'] = head
    # Its rags hang, and go with whichever leg is under them.
    p['front'] = (min(-body[0], p['thigh_left'][0] * .8, p['thigh_right'][0] * .8) - 2 - blow, 0, 0)
    p['back'] = (max(-body[0], p['thigh_left'][0] * .7, p['thigh_right'][0] * .7) + 2 + blow, 0, 0)
    p['gore_left'] = p['gore_right'] = (-body[0], 0, 0)
    p['fall'] = (max(0, 6 - (body[0] + chest[0] + head[0]) * .8 + blow), 0, 0)
    v = lambda a: {'s': (max(a, .01),) * 3}
    p['bow'], p['shaft'] = v(bow), v(shaft)
    return p


def go(name, seconds, keys, **more):
    b.move(name, seconds, smooth(between(P, keys, .08)), **more)


BARS = {}
go('IDLE', 3.2, [(3.2 * i / 8, dict(chest=(16 + 2.2 * sin(tau * i / 8), 2 * sin(tau * i / 8 + 1), 0), head=(-12 - 2 * sin(tau * i / 8 - .5), 3 * cos(tau * i / 8), 5), by=(.5 * sin(tau * i / 8), -2.4 + .4 * sin(tau * i / 8), 0), body=(6, 0, 2 * sin(tau * i / 8)),
                                    left=(9.8 - .8 * sin(tau * i / 8), 17 + 1.2 * sin(tau * i / 8), 4), right=(-9.8 - .8 * sin(tau * i / 8), 16 - 1.2 * sin(tau * i / 8), 3))) for i in range(9)], loop=True)

# The arm. It lands at 0.9.
BACK = dict(body=(0, 14, 0), by=(0, -3.4, -3.4), chest=(6, 34, 0), head=(-4, -44, 0), right=(-9, 27, -7), turn_right=(-70, 0, 0), pole_right=(-1, .2, -.6), left=(7, 23, 10))
OUT = dict(body=(16, -14, 0), by=(0, -4.2, 5), chest=(20, -30, 0), head=(-26, 40, 0), leg_left=foot(.5, 9), leg_right=foot(-.5, -6, 3, 34, 10), right=(-1, 30.5, 25), turn_right=(180, 90, 0), pole_right=(-1, -.4, 0), left=(11, 17, -6))
go('ARM', 2.1, [(0, BARS), (.3, {**BACK, 'by': (0, -2.8, -2), 'chest': (10, 22, 0), 'right': (-10, 23, -2)}), (.62, BACK), (.76, {**BACK, 'by': (0, -3.8, -4), 'right': (-8.6, 27.4, -8), 'chest': (4, 38, 0)}), (.9, OUT),
                (1.0, {**OUT, 'by': (0, -4.6, 5.8), 'right': (-1, 30, 26), 'blow': 14}), (1.3, {**OUT, 'by': (0, -4.4, 5.4), 'right': (-1, 29.6, 25.4)}), (1.7, dict(by=(0, -3, 1.6), right=(-8, 20, 9), chest=(18, -6, 0), head=(-16, 6, 0))), (2.1, BARS)])

# The bow comes up out of its hand burning. It looses at 1.2.
AIM = dict(body=(0, -62, 0), by=(0, -2.2, 0), chest=(4, -14, 0), head=(-4, 74, 0), leg_left=foot(.5, 5.6, out=-20), leg_right=foot(-.5, -5.4, out=-60), left=(0, 31, 18), turn_left=(-90, 0, 0), turn_right=(-90, 0, 0), pole_left=(1, -.6, 0), pole_right=(-1, .3, -.4), bow=1, shaft=1)
go('BOW', 2.5, [(0, BARS), (.25, dict(body=(4, -20, 0), chest=(20, -8, 0), head=(-4, 24, 0), left=(5, 19, 12), right=(-1, 19, 12), turn_left=(-60, 0, 0), turn_right=(-60, 0, 0), bow=.2)), (.5, {**AIM, 'left': (1, 29, 16), 'right': (-1, 29, 12), 'body': (2, -46, 0), 'bow': .9, 'shaft': .6}),
                (.7, {**AIM, 'right': (-1, 30.5, 9), }), (1.0, {**AIM, 'right': (-2, 31, -.6), 'chest': (0, -18, 0)}), (1.17, {**AIM, 'right': (-2.2, 31, -1.6), 'chest': (-1, -19, 0)}), (1.22, {**AIM, 'right': (-6, 30, -7), 'left': (0, 31.6, 18.6), 'shaft': 0, 'blow': 8}),
                (1.6, {**AIM, 'right': (-9, 25, -7), 'shaft': 0}), (1.95, dict(body=(4, -24, 0), chest=(12, -4, 0), head=(-8, 26, 0), left=(5, 23, 13), turn_left=(-60, 0, 0), turn_right=(-60, 0, 0), bow=.25)), (2.5, BARS)])


# It folds up over what's in it, and lets three out. They go at 1.5, 1.85 and 2.2.
def shut(t):
    q = sin(t * 38) * t / 1.5
    return dict(body=(16 + 8 * t, 1.6 * q, 1.4 * q), by=(.3 * q, -4 - 2.6 * t, -.8), chest=(32 + 16 * t + 2 * q, 0, 0), head=(16 + 8 * t, 3 * q, 0), left=(-3 + .5 * q, 18.6 - 2.6 * t, 7.6), right=(3 - .5 * q, 16.6 - 2.6 * t, 8.4), pole_left=(1, -.3, .2), pole_right=(-1, -.3, .2))


OPEN = lambda k: dict(body=(4, 0, 0), by=(0, -2 + .5 * k, -1.4), chest=(-10 - 5 * k, 0, 0), head=(-14 - 5 * k, 0, 0), left=(14 + 2 * k, 25 + 2.4 * k, 7), right=(-14 - 2 * k, 25 + 2.4 * k, 7), blow=12 + 5 * k)
HALF = dict(body=(10, 0, 0), by=(0, -3.6, -.6), chest=(14, 0, 0), head=(-2, 0, 0), left=(8, 22, 9), right=(-8, 22, 9), blow=4)
go('HUNCH', 3.4, [(0, BARS)] + [(.3 + i * .1, shut(.3 + i * .1)) for i in range(12)] + [(1.5, OPEN(0)), (1.68, HALF), (1.85, OPEN(1)), (2.03, HALF), (2.2, OPEN(2)), (2.45, {**OPEN(2), 'chest': (-14, 0, 0), 'blow': 6}), (2.9, dict(by=(0, -3.4, 0), chest=(24, 0, 0), head=(4, 0, 0))), (3.4, BARS)])

# It gets hold of the edge and turns it over. It goes at 2.0.
DOWN = dict(body=(22, 0, 0), by=(0, -10.6, -1.4), chest=(38, 0, 0), head=(-18, 0, 0), leg_left=foot(.5, 6), leg_right=foot(-.5, -10.4, 2.4, 60), left=(2.6, 4.6, 14.5), right=(-2.6, 4.6, 12.5), pole_left=(1, .2, 0), pole_right=(-1, .2, 0))
WRENCH = {**DOWN, 'body': (22, 0, 13), 'chest': (34, 18, 16), 'head': (-14, -14, -10), 'left': (5.4, 7.6, 13), 'right': (-4.6, 2, 12)}
go('KNEEL', 4.4, [(0, BARS), (.35, dict(body=(12, 0, 0), by=(0, -5.6, 0), chest=(26, 0, 0), head=(-12, 0, 0), left=(5, 11, 12), right=(-5, 10, 11), leg_right=foot(-.5, -8, 2, 40))), (.75, DOWN), (1.2, {**DOWN, 'body': (23, 0, -5), 'chest': (39, -5, -4), 'left': (2, 4, 14.5), 'right': (-3.2, 5.2, 12.5)}),
                  (1.75, {**DOWN, 'body': (24, 0, -9), 'chest': (40, -9, -8), 'by': (0, -11, -1.6), 'left': (1.4, 3.4, 14.4), 'right': (-3.8, 5.8, 12.4)}), (1.98, WRENCH), (2.1, {**WRENCH, 'body': (22, 0, 15), 'blow': 8}), (3.1, {**WRENCH, 'body': (24, 0, 11)}), (3.6, DOWN), (4.0, dict(body=(12, 0, 0), by=(0, -5.6, 0), chest=(26, 0, 0), head=(-10, 0, 0), left=(7, 12, 9), right=(-7, 11, 8))), (4.4, BARS)])

# There's nothing left in it to burn: it goes down where it stands, and off the edge.
b.move('SINK', 2.5, smooth(between(P, [(0, BARS), (.3, dict(body=(-4, 0, 3), by=(0, -2.2, -1), chest=(-6, 0, 0), head=(-20, 0, 8), left=(10, 21, 4), right=(-10, 19, 2))), (.8, dict(body=(10, 0, 0), by=(0, -8, 0), chest=(28, 0, 0), head=(18, 0, 6), left=(7, 9, 6), right=(-7, 8, 5), leg_right=foot(-.5, -9, 2.4, 56))),
                                         (1.2, {**DOWN, 'chest': (44, 0, 0), 'head': (34, 0, 0), 'left': (4, 4, 8), 'right': (-4, 3.4, 6)}), (1.6, {**DOWN, 'body': (30, 0, 6), 'chest': (54, 0, 6), 'head': (40, 0, 0), 'by': (.6, -12, -.6), 'left': (4.4, 1.6, 9), 'right': (-4, .6, 6)}),
                                         (2.5, {**DOWN, 'body': (34, 0, 22), 'chest': (60, 0, 12), 'head': (44, 0, 0), 'by': (5, -34, 0), 'leg_left': foot(4, 6, -22), 'leg_right': foot(3, -9, -22, 60), 'left': (9, -20, 9), 'right': (2, -21, 6)})], .1)), ends=True)

for x in (f, g): x.settle()
b.settle(but=('SINK',))
MADE = [f, g, b]
