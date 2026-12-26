"""Samael at his desk: twelve wings folded round him like a cloak, and every eye on them shut. The insides of his wings are written on. He's nobody's enemy."""
import math

from limbs import Limbs, between, smooth
from sculpt import *

sin, cos, tau, pi = math.sin, math.cos, 2 * math.pi, math.pi
SIDES = (('left', 1), ('right', -1))
LEAD = hexes('16181f 252932 383d49 505663 6d7480 8f959e b4b8bd')
PAPER = hexes('54452e 7d6844 a38c60 c5ae7e dccb9e efe3c2')
INK = hexes('08090f 10121c 1a1e2c 2a3042 414a60')
SKIN = hexes('7d6a4c a8926a c9b68c e0d2ac f0e6ca')
DARK = hexes('15100e 241b16 382a20 503d2c 6b533a')
ROPE = hexes('4a3a22 7a6238 a88b54 d0b678')
s = Sculpt('Samael', 'hod/samael', seed=871, note='He never told you a thing that was not half so.')


def shut(x, y, wide):
    """An eye that's closed, drawn about 0,0: 0 for the lid, 1 for the line it shuts on, 2 for a lash, and None for none of it."""
    arc = .9 - .9 * (x / wide) ** 2 * 2
    if abs(x) <= wide + .3 and abs(y - arc) < .55: return 1
    if abs(x) <= wide and -wide * .75 * math.sqrt(max(0, 1 - (x / wide) ** 2)) - .3 < y < arc: return 0
    if abs(x) <= wide + 1 and arc < y < arc + 2.2 and round(x) % 2 == 0: return 2
    return None


def wing(long, eye, base, page=3.4):
    """Lead on the outside and a page on the inside, with long feathers side by side along the bottom of it."""
    def at(p):
        x, y = abs(p.X), p.Y - p.box['at'][1]
        n = int(x // 2.6)
        end = long - 1.2 * (n % 2) - 2.2 * abs(p.noise(n, 1, 0, 1)) - (.9 if x % 2.6 < 1 else 0)
        if p.face not in ('front', 'back'):
            return pick(LEAD, base + 1) if p.face == 'top' else None if y > long - 5 or p.face == 'bottom' else pick(LEAD, base)
        if y > end: return None
        lid = shut(x - eye[0], y - eye[1], eye[2])
        if p.face == 'front':
            if lid == 0: return pick(PAPER, 4.2 - .3 * (y - eye[1]))
            if lid: return pick(INK, 1 + lid)
            # A page: lines of it, broken into words, and none of it to be read.
            if y < 1.8: return pick(LEAD, base + 1.4)
            line = y > 3 and int(y) % 3 == 0 and y < end - 1.4 and p.noise(p.X * 2.2, int(y) * 7, 2, 1.4) > -.25 and math.hypot(x - eye[0], y - eye[1]) > eye[2] + 1.6
            t = page - .9 * y / long + .5 * p.noise(p.X, p.Y, 0, 3) - (1 if x % 2.6 < 1 and y > 5 else 0)
            return pick(PAPER, t - 1.7) if line else pick(PAPER, t)
        if lid == 0: return pick(LEAD, base + 2.4 - .3 * (y - eye[1]))
        if lid: return pick(INK, lid)
        t = base + p.r.uniform(-.25, .25)
        if y < 5: t += .9 * ((int(y) + n) % 3 == 0) - .5 * ((int(x) + int(y) // 3) % 3 == 0) + .5
        else: t += (.7 if x % 2.6 > 1.7 else -.8 if x % 2.6 < 1 else 0) - .9 * (y > end - 3)
        return pick(LEAD, t)
    return at


# ==== The desk, the stool, and what's on it ====
plank, leg_ = wood(DARK, along='x', base=2.2, planks=4), wood(DARK, base=1.6)


def drawers(p):
    if p.face != 'front': return leg_(p)
    y = p.y % 5
    if y == 0: return pick(DARK, .2)
    if y == 2 and abs(p.x - (p.w - 1) / 2) < 1.6: return pick(LEAD, 4.6)
    if y == 3 and abs(p.x - (p.w - 1) / 2) < 1.6: return pick(LEAD, 1)
    return pick(DARK, 2.6 if 0 < p.x < p.w - 1 else 1.4) if y != 1 or p.x % 3 else pick(PAPER, 2.6)


sheet = lambda p: pick(PAPER, 3.6 + .4 * p.noise(p.X, p.Y, p.Z, 2)) if p.face != 'top' or p.x in (0, p.w - 1) or p.y % 2 or p.noise(p.X * 1.6, 3, p.Z * 5, 1.4) < -.1 else pick(INK, 2.8)
edges = lambda p: sheet(p) if p.face == 'top' else pick(PAPER, 2 + p.y % 2 * 1.2)
# The lamp is for whoever comes. He has no use for it.
flame = lambda p: pick(DARK, 1) if p.face in ('top', 'bottom') else (((255, 232, 164) if p.y > 0 and 0 < p.x < p.w - 1 else (240, 178, 88)), True)
s.part('desk', None, (0, 24, 0),
       (-20, -18, -26, 40, 2, 16, plank), (-20.4, -18.4, -26.4, 1.6, 2.8, 16.8, iron(LEAD, base=2.6)), (18.8, -18.4, -26.4, 1.6, 2.8, 16.8, iron(LEAD, base=2.6)),
       (-19, -16, -25, 10, 16, 14, drawers), (9, -16, -25, 10, 16, 14, drawers), (-9, -16, -24, 18, 13, 1, leg_),
       (-8, -18.7, -20, 7.6, .8, 9, sheet), (.4, -18.7, -20, 7.6, .8, 9, sheet), (-8.6, -18.4, -20.6, 17.2, .5, 10.2, cloth(INK, base=2)),
       (11, -23, -24, 7, 5, 8, edges), (11.6, -25, -23, 6.4, 2, 7, edges), (-18, -21, -24, 6, 3, 8, edges),
       (-13.4, -21, -15, 3, 3, 3, iron(LEAD, base=3)), (-12.6, -21.2, -14.2, 1.4, .4, 1.4, flat(INK[0])), (11.8, -26, -21.6, 5.4, 1, 5.4, iron(LEAD, base=3)), (12.8, -30, -20.6, 3.4, 4, 3.4, flame), (12.2, -31, -21.2, 4.6, 1, 4.6, iron(LEAD, base=4)), (13.4, -32.4, -20, 2.2, 1.4, 2.2, iron(LEAD, base=2.6)), (-16.4, -22.6, -21, 2, 1.6, 4, iron(LEAD, base=4.2)))
s.part('stool', None, (0, 24, 0), (-6, -13.6, -4, 12, 2, 10, plank), (-5.4, -11.6, -3.4, 2, 11.6, 2, leg_), (3.4, -11.6, -3.4, 2, 11.6, 2, leg_), (-5.4, -11.6, 3.4, 2, 11.6, 2, leg_), (3.4, -11.6, 3.4, 2, 11.6, 2, leg_))
twist = lambda p: pick(ROPE, 1.2 + ((p.x + p.y) % 3) * .9)
# Someone has to hold the other end of it.
s.part('rope', 'desk', (9, -18, -13), (-.7, -.9, -13, 1.4, 1.2, 13, twist), (-.7, -.9, -14.2, 1.4, 17.8, 1.3, twist), (-1, 16.4, -17, 1.4, 1.4, 4, twist))

# ==== Him ====
robe = cloth(PAPER, base=2.7, folds=1.5, fold=1.3)
s.part('body', None, (0, 8, 1), (-5, -3, -5, 10, 6, 9, cloth(INK, base=2, folds=1)), (-5.4, -1.6, -11, 4.6, 5, 9, cloth(INK, base=1.8)), (.8, -1.6, -11, 4.6, 5, 9, cloth(INK, base=1.8)),
       (-4.8, 2, -11, 3.6, 13, 4, cloth(INK, base=1.4)), (1.2, 2, -11, 3.6, 13, 4, cloth(INK, base=1.4)))


def front(p):
    """A coat of old paper, buttoned in lead all the way down, over ink."""
    if p.face == 'front':
        x = abs(p.x - (p.w - 1) / 2)
        if x < 1: return pick(LEAD, 5) if p.y % 3 == 1 else pick(INK, 1.6)
        if x < 2: return pick(PAPER, 4.4)
    return robe(p)


s.part('chest', 'body', (0, -2, 0), (-4.6, -15, -3, 9.2, 16, 6, front), (-7, -15.4, -3.4, 14, 5, 6.8, cloth(PAPER, base=3.2, folds=.8)), (-4.8, -1.4, -3.3, 9.6, 2, 6.6, cloth(INK, base=2.4)))
s.part('neck', 'chest', (0, -15, -.2), (-1.8, -3.4, -1.8, 3.6, 4.6, 3.6, skin(SKIN, base=2)), (-3.4, -1.6, -3, 6.8, 2.2, 6, cloth(PAPER, base=4.6, folds=1.4)))


def face(p):
    if p.face != 'front': return pick(SKIN, 2.2 + p.light)
    return pick(SKIN, 3.2 - .18 * p.y + .3 * p.noise(p.X, p.Y, 0, 3))


hair = lambda p: pick(INK, 1.6 + 1.2 * (p.noise(p.X * 2, p.Y * .3, p.Z * 2, 1.4) > .1) + .6 * p.light)
s.part('head', 'neck', (0, -3, 0), (-4, -9, -4, 8, 9, 8, face), (-4.4, -9.8, -3, 8.8, 4, 7.6, hair), (-4.3, -6, .4, 8.6, 6, 4, hair), (-4.4, -9.6, -4.4, 4, 2, 1.6, hair), (-.7, -4.6, -5, 1.4, 2.4, 1.2, skin(SKIN, base=3.6)))
# His eyes are shut the way they are when you're smiling, and one corner of his mouth knows something.
s.paint('head', 0, 'front', 0, 2, ['.....bb.', '.bb.....', '.l....l.', 'l.l..l.l', '........', '.....m..', '..mmm...'],
        {'b': INK[3], 'l': (74, 56, 44), 'm': (128, 84, 66)})
s.part('tail', 'head', (0, -2, 4), (-2, -1, -.6, 4, 13, 2.4, hair), (-2.3, 1, -.9, 4.6, 1.4, 3, iron(LEAD, base=4)), rot=(8, 0, 0))
ARM = {}
for q, k in SIDES:
    s.part(f'arm_{q}', 'chest', (6.4 * k, -12.8, 0), (-2.2, -1.6, -2.4, 4.4, 12.6, 4.8, robe))
    s.part(f'fore_{q}', f'arm_{q}', (0, 11, 0), (-1.4, -1, -1.4, 2.8, 11.4, 2.8, cloth(INK, base=2.2)), (-2.6, -.8, -2.6, 5.2, 8.6, 5.2, cloth(PAPER, base=2.9, folds=1.4, torn=1)))
    s.part(f'hand_{q}', f'fore_{q}', (0, 10.4, 0), (-1.6, -.2, -1.1, 3.2, 3, 2.2, skin(SKIN, base=2.8)), *((x, 2.6, -.9, .9, 3.2 - .5 * abs(x + .4), 1, skin(SKIN, base=2.6)) for x in (-1.6, -.5, .6)))
    s.part(f'thumb_{q}', f'hand_{q}', (-1.4 * k, .8, -.6), (-.5, 0, -.5, 1, 2.6, 1, skin(SKIN, base=2.4)), rot=(-24, 0, 34 * k))
    slip = lambda p: None if p.face not in ('front', 'back') and p.w > 1 and p.h > 1 else pick(PAPER, 5) if p.x in (0, p.w - 1) or p.y in (0, p.h - 1) else pick(LEAD, 5.4) if p.y in (2, 4) and p.x != p.w - 2 else pick(INK, 1.6)
    s.part(f'slip_{q}', f'hand_{q}', (0, 3, 1.3), (-2.4, -4, 0, 4.8, 8, .5, slip))
    ARM[f'h{q[0]}'] = (f'arm_{q}', f'fore_{q}', f'hand_{q}', 11, 10.4, (.4 * k, .7, .2), True)
s.part('quill', 'hand_right', (.6, 3.4, -1.6), (-.4, -.4, -9, .8, .8, 10, lambda p: pick(LEAD, 5.5)), (-.2, -2.2, -13, .5, 4, 9, lambda p: (None if (p.Z < -11 and abs(p.Y) > 1.4) or p.r.random() < .06 else pick(LEAD, 3.4 + 1.4 * ((p.x + p.y) % 3 == 0) - (1.6 if abs(p.Y) < .7 else 0)))))
# Six on each side, from the top of his back to the bottom of it, every other one outside its neighbours.
N, IN, OUT = 6, 12, 17
for q, k in SIDES:
    for i in range(N):
        low, tall = -14.4 + 2.5 * i, (15, 14, 14, 13, 13, 12)[i]
        side = lambda x, w: (x, w) if k > 0 else (-x - w, w)
        a, b = side(-.6, IN + 1), side(-.6, OUT)
        s.part(f'wing_{q}_{i}', 'chest', (1.8 * k, low, 3.4 + .55 * i), (a[0], -1.6, -.4, a[1], tall, .8, wing(tall, (7, 6.4, 2.4), 2.6 + .25 * (i % 2), 3.7 - .8 * (i % 2))))
        s.part(f'tip_{q}_{i}', f'wing_{q}_{i}', (IN * k, .2, 0), (b[0], -1.6, -.3, b[1], tall, .7, wing(tall, (7, 6.2, 2.8), 2.2 + .25 * (i % 2), 3.8 - .8 * (i % 2))))

L = Limbs(s, ARM, dict(hl=(9, 19.6, 13), hr=(-3, 20.4, 14)))
# Down on the desk; held up; palm up and held out.
DOWN, UP, GIVE = (-78, 0, 0), (-176, 0, 0), (-104, 180, 0)


def folded(i):
    """How a wing of the left lies when they're a cloak: out across his back, and then forward round his side."""
    out = i % 2
    return (0, 4 - 7 * out, -20 + 9 * i), (0, 80 + 5 * out - 1.5 * i, (10, 6, 0, -7, -13, -18)[i])


def spread(i):
    return (0, 5 - 2 * i, -88 + 25.6 * i), (0, 10, -4 + 2 * i)


def P(body=(0, 0, 0), by=(0, 0, 0), chest=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), open=0, lift=(0,) * N, hl=(9, 19.6, 13), hr=(-3, 20.4, 14), tl=DOWN, tr=DOWN, quill=(0, 0, 0), slips=0, tail=0):
    """open: how far his wings are, all of them or each. lift: how much higher each pair is held."""
    side = lambda v, t: v if isinstance(v, dict) else {'to': v, 'turn': t}
    p = L.pose(body={'r': body, 'p': by}, chest=chest, hl=side(hl, tl), hr=side(hr, tr))
    p |= {'neck': neck, 'head': head, 'quill': quill, 'tail': (tail, 0, 0)}
    for q, k in SIDES:
        p[f'slip_{q}'] = {'r': (0, 0, 0), 's': (max(.01, slips),) * 3}
        for i in range(N):
            u = open[i] if isinstance(open, (tuple, list)) else open
            for w, a, b in zip(('wing', 'tip'), folded(i), spread(i)):
                x, y, z = (m + (n - m) * u for m, n in zip(a, b))
                # Each is narrower when it's stretched, so that there's a gap on both sides of it and they can be counted.
                p[f'{w}_{q}_{i}'] = {'r': (x, y * k, (z - (lift[i] if w == 'wing' else -lift[i] * .5)) * k)} | ({'s': (1, 1 - .3 * min(1, u), 1)} if w == 'wing' else {}) | ({'p': (-2.6 * (1 - u) * k, 0, 0)} if w == 'tip' else {})
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth(between(P, keys, .1)), **more)


s.thin = .12
breath = lambda a, much=1: tuple(much * (1 + sin(a - .5 * i)) for i in range(N))


def works(t):
    """He writes with his face to the room. The hand knows the way."""
    a = tau * t
    u = t * 4 % 1
    x = -6.2 + 5 * min(1, u / .82) if u < .82 else -1.2 - 5 * (u - .82) / .18
    hand = (x + .25 * sin(a * 23), 20.3 + (.5 * abs(sin(a * 17)) if u < .82 else 1.4 * sin(pi * (u - .82) / .18)), 15 - int(t * 4) * .9 - (.9 * (u - .82) / .18 if u > .82 else 0) + (3.6 * max(0, t - .955) / .045))
    look = sin(a) * 14
    return dict(hr=hand, hl=(9 + .4 * sin(a), 19.6, 13), chest=(5 + .8 * sin(2 * a), 0, 0), neck=(-4, look * .3, 0), head=(-5 + 2 * sin(2 * a + 1), look, 5 * sin(a - .8)), lift=breath(2 * a), quill=(4 * sin(a * 11), 5 * sin(a * 13), 0), tail=2 * sin(a))


go('IDLE', 7.2, [(7.2 * i / 72, works(i / 72)) for i in range(73)], loop=True)
R = works(0)
HI = dict(chest=(3, 0, 0), neck=(-2, 0, 0), head=(-2, 0, 9), hr=(-8, 24, 15), tr=(-120, 20, 0), hl=(15, 27, 14), tl=(-120, 170, 0))
go('GREET', 2.8, [(0, R), (.25, dict(R, hr=(-4, 20.6, 14), head=(-9, 0, 0), chest=(2, 0, 0))), (.6, dict(HI, lift=(26, 12, 4, 0, 0, 0), open=(.24, .1, 0, 0, 0, 0))), (.95, dict(HI, head=(0, 0, 10), lift=(30, 14, 5, 0, 0, 0), open=(.28, .12, 0, 0, 0, 0))),
     (1.35, dict(HI, chest=(14, 0, 0), neck=(8, 0, 0), head=(14, 0, 4), hl=(14, 23, 16), lift=(20, 9, 3, 0, 0, 0), open=(.2, .08, 0, 0, 0, 0))), (1.8, dict(HI, chest=(4, 0, 0), head=(-4, 0, -4), lift=(8, 4, 1, 0, 0, 0))), (2.3, dict(R, hl=(10, 20.4, 13), head=(-4, 0, -2))), (2.8, R)])
TALK = dict(chest=(4, 0, 0), neck=(-2, 0, 0), hl=(12, 24, 16), tl=(-104, 160, 10), hr=(-8, 23, 15), tr=(-110, 24, 0))
go('SPEAK', 4.8, [(0, dict(TALK, head=(-4, 0, 6), lift=breath(0))), (.5, dict(TALK, head=(2, 4, 8), hl=(14, 26, 17), lift=breath(.7))), (1.0, dict(TALK, head=(-4, 8, 2), hl=(12, 23, 17), quill=(0, 0, 0), lift=breath(1.3))), (1.4, dict(TALK, chest=(2, -5, 0), head=(-6, 10, -8), hl=(17, 28, 12), tl=(-120, 176, 14), lift=(14, 7, 3, 0, 0, 0))),
     (1.9, dict(TALK, chest=(2, -5, 0), head=(-3, 10, -10), hl=(17, 27, 12), tl=(-116, 176, 14), lift=(12, 6, 2, 0, 0, 0))), (2.4, dict(TALK, head=(3, -4, -4), hr=(-10, 25, 17), quill=(20, 0, 0), lift=breath(3))), (2.8, dict(TALK, head=(-4, -10, 0), hr=(-12, 26, 18), quill=(-16, 20, 0))), (3.2, dict(TALK, head=(1, -10, 4), hr=(-10, 23, 18), quill=(10, 0, 0), lift=breath(4.2))), (3.9, dict(TALK, chest=(8, 0, 0), head=(6, 0, 10), hl=(11, 22, 17), lift=breath(5.3))), (4.8, dict(TALK, head=(-4, 0, 6), lift=breath(tau)))], loop=True)


def holds(t, tip):
    """One in each hand, and nothing to choose between them. He tips them like the pans of a scale."""
    return dict(chest=(7, 0, 0), neck=(-4, 0, 0), head=(-3, 0, 7 * sin(t)), hl=(9, 29.4 + tip, 20), tl=(-160, 0, 8), hr=(-9, 29.4 - tip, 20), tr=(-160, 0, -8), quill=(0, 0, 0), slips=1, lift=(6 + tip, 3, 1, 0, 0, 0))


go('OFFER', 3.4, [(0, R), (.3, dict(chest=(9, 0, 0), head=(6, 0, 0), hl=(5, 22, 11), hr=(-5, 22, 11), tl=(-120, 0, 0), tr=(-120, 0, 0), slips=.01)), (.55, dict(chest=(9, 0, 0), head=(4, 0, 0), hl=(5, 25, 13), hr=(-5, 25, 13), tl=(-160, 0, 0), tr=(-160, 0, 0), slips=.9)), (.95, holds(0, 0)), (1.2, holds(.6, 1.2)), (1.6, holds(1.4, 2.4)), (2.1, holds(4.2, -2.4)), (2.5, holds(5.6, .4)), (2.9, dict(chest=(8, 0, 0), head=(-4, 0, 4), hl=(6, 24, 12), hr=(-6, 24, 12), tl=(-150, 0, 0), tr=(-150, 0, 0), slips=.6)), (3.1, dict(chest=(7, 0, 0), hl=(8, 21, 12), hr=(-6, 21, 12), slips=.01)), (3.4, R)])
HA = lambda u: dict(chest=(12 + 3 * u, 0, 0), by=(0, .5 * u, 0), neck=(8, 0, 0), head=(12 - 4 * u, 0, 8), hl=(2.4, 33 + .5 * u, 9.5), tl=(-150, -66, 0), lift=(5 + 5 * u, 3 + 3 * u, 2 * u, u, 0, 0), hr=(-6, 20.6, 14))
go('AMUSED', 2.4, [(0, R), (.24, dict(R, hr=(-4, 20.4, 14), head=(-10, 0, 0), chest=(1, 0, 0))), (.5, HA(0)), *[(.5 + .15 * i, HA(i % 2)) for i in range(1, 7)], (1.7, dict(chest=(3, 0, 0), neck=(-4, 0, 0), head=(-8, 0, -6), hl=(8, 25, 14), tl=(-110, 0, 0), lift=(4, 2, 1, 0, 0, 0))), (2.4, R)])
ALL = dict(chest=(-6, 0, 0), neck=(-2, 0, 0), head=(-2, 0, 0), hl=(12, 21, 14), hr=(-12, 21, 14), open=1)
row = lambda t, at: tuple(max(0, min(1, (t - at - .05 * i) / .4)) for i in range(N))
go('UNFOLD', 4.4, [(0, R), (.2, dict(R, chest=(10, 0, 0), head=(8, 0, 0), hr=(-5, 20.4, 14))), (.35, dict(chest=(8, 0, 0), head=(6, 0, 0), hl=(11, 20, 13), hr=(-9, 20.6, 14), open=(.14, .08, .04, 0, 0, 0))), (.5, dict(ALL, chest=(0, 0, 0), head=(2, 0, 0), open=(.6, .5, .4, .3, .2, .12))), (.72, dict(ALL, open=(1.06, 1.04, 1, .94, .88, .8))),
     *[(.95 + .3 * i, dict(ALL, lift=tuple(3 * sin(.9 * i - .7 * j) for j in range(N)), head=(-2 - .4 * i, 0, 1.4 * i))) for i in range(7)], (3.1, dict(ALL, chest=(-2, 0, 0), head=(2, 0, 9), open=(.9, .84, .78, .72, .66, .6))), (3.6, dict(chest=(4, 0, 0), head=(4, 0, 6), hl=(9, 20, 13), hr=(-6, 20.4, 14), open=(.34, .26, .2, .14, .08, .04))), (3.95, dict(R, lift=(-4, -2, 0, 0, 0, 0))), (4.4, R)])

MADE = [s]
