"""Lilith, the Monarch of the Void, as the handmaid on a throne that isn't hers. The mother in the dark and the owl are drawn straight into LilithMother and LilithMonarch."""
import math

from limbs import Limbs, between, smooth
from sculpt import *

sin, cos, tau, pi = math.sin, math.cos, 2 * math.pi, math.pi
SIDES = (('left', 1), ('right', -1))
VOID = hexes('050409 0a0811 120f1c 1c182b 2a243f 3f375c 5c527f')
GOLD = hexes('24170f 4b331c 7f5b2d b98d44 e2bd6c fbe7ad')
GEM = hexes('7d5fd0 b59cf2 e6dcff ffffff')
VEIL = hexes('1a0a14 2e1120 481a2e 65283d 85394c a65660')
ASH = hexes('4a424c 6f656d 968a8d b9adaa d8cec6')
MADE = []


def crown(s, parent, at, w, h, tall, thick=1, rot=(0, 0, 0), gem=(2, 3)):
    """Thorns of old gold on a band, taller at the front, and the gem, which is a part of its own."""
    def side(front):
        def at_(p):
            if p.face in ('top', 'bottom'): return pick(GOLD, 3.6) if p.face == 'top' and p.box['size'][1] <= h else None
            up = p.h - 1 - p.y
            x = (p.x + .5) / p.w
            if p.face in ('left', 'right') and p.w <= thick + .5: x = .02
            if up < h:
                if up < 1 or up >= h - 1: return pick(GOLD, 4.2 - (up < 1) * 1.4)
                return pick(GOLD, 1.2 if int(x * p.w) % 3 == 1 else 2.6 + .5 * p.noise(p.X, p.Y, p.Z, 2))
            # An odd number of thorns on the front of it and one less on the sides, and none the same height.
            n = max(3, round(p.w / 3.4) | 1) - (not front)
            c, i = x * n % 1, int(x * n)
            high = (tall - h) * (1 - .22 * abs(i - n // 2) - .1 * (i % 2) if front else (.62, .46, .7, .5)[i % 4])
            # A thorn leans as it goes up.
            u = (up - h) / max(1, high)
            if u > 1 or abs(c - .5) * p.w / n > max(.6, (.5 * p.w / n) * (.86 - u * 1.3)): return None
            return pick(GOLD, 2 + 2.6 * u + (.8 if c < .5 else 0))
        return at_
    x, y, z = -w / 2, -tall, -w / 2
    s.part('crown', parent, at, (x, y, z, w, tall, thick, side(True)), (x, y, z + w - thick, w, tall, thick, side(True)), (x, y, z + thick, thick, tall, w - 2 * thick, side(False)), (x + w - thick, y, z + thick, thick, tall, w - 2 * thick, side(False)), rot=rot)
    a, b = gem
    s.part('gem', 'crown', (0, -h / 2, z), (-a / 2, -b / 2, -.7 * thick, a, b, thick, lit(lambda p: pick(GEM, 3 - .8 * p.y / max(1, p.h - 1) - (1 if p.x == 0 else 0) + (.8 if p.face != 'front' else 0)))))


# ==== The handmaid: no taller than you, veiled to the elbows, and she doesn't get up ====
s = Sculpt('LilithHandmaid', 'malkuth/lilith_handmaid', seed=881, note='For three things the earth is disquieted.')
gown = cloth(VOID, base=3.1, folds=1.3, fold=1.2)
hem = lambda of, ramp=GOLD, n=1: lambda p: (pick(ramp, 2.4 + (int(p.round) % 3 == 0) * 1.2) if p.face not in ('top', 'bottom') and p.y == p.h - 1 - n else of(p))
net = cloth(VEIL, base=3, folds=1.1, fold=1.4, down=1.2)
s.part('body', None, (0, 14, 1.5), (-4.4, -3, -3, 8.8, 5, 6, gown))
s.part('lap', 'body', (0, 0, -1.5), (-4.8, -2.6, -7.6, 9.6, 5, 8.6, lambda p: pick(VOID, 3.1 + 1.3 * sin(p.X * 1.2 + .3) + .5 * sin(p.X * 2.8) + p.r.uniform(-.25, .25)) if p.face == 'top' else gown(p)))
s.part('fall', 'lap', (0, -.4, -6.4), (-4.6, -1.4, -1.6, 9.2, 10.4, 4.6, gown), (-5.4, 3, -2.2, 10.8, 7.2, 5.6, hem(cloth(VOID, base=3.4, folds=1.5, fold=1.2))))
s.part('train', 'body', (0, 0, 2.6), (-5, -1, -.6, 10, 16.6, 1.4, hem(gown)), rot=(6, 0, 0))
s.part('chest', 'body', (0, -2.4, 0), (-3.8, -9.6, -2.6, 7.6, 10.4, 5.2, gown), (-5, -9.8, -2.8, 10, 4, 5.6, gown), (-4, -1.4, -2.9, 8, 1.4, 5.8, lambda p: pick(GOLD, 2 + 1.4 * (p.x % 2))))


def nothing(p):
    """What's under the veil: the outline of a woman, and the dark inside it."""
    edge = min(p.x, p.w - 1 - p.x, p.y, p.h - 1 - p.y)
    if p.face == 'front': return pick(VOID, 5) if p.x in (0, p.w - 1) else pick(VOID, 0)
    return pick(VOID, 2 + (edge == 0) * 1.6 + p.light)


s.part('neck', 'chest', (0, -9.4, 0), (-1.3, -2.4, -1.3, 2.6, 3, 2.6, lambda p: pick(VOID, 1)))
s.part('head', 'neck', (0, -1.8, 0), (-3, -7, -3, 6, 7, 6, nothing), (-3.4, -7.4, -2, 6.8, 9, 5.8, lambda p: pick(VOID, 2.2 + 1.2 * (p.noise(p.X * 2, p.Y * .3, p.Z * 2, 1.3) > 0)) if p.face != 'front' else None))
# The veil: over her head, down before her face, round her shoulders and down her back.
s.part('veil', 'head', (0, -7, 0), (-3.9, -.9, -3.9, 7.8, 7.4, 8, net))
s.part('veil_front', 'veil', (0, -.4, -3.9), (-3.9, 0, -.7, 7.8, 13, .9, hem(cloth(VEIL, base=3.3, folds=1.3, fold=1.3, torn=0))), (-4.6, 7.4, -1.1, 9.2, 8.4, .8, hem(cloth(VEIL, base=2.7, folds=1.4, fold=1.3))), rot=(-5, 0, 0))
for q, k in SIDES: s.part(f'veil_{q}', 'veil', (3.8 * k, 0, 0), (-.4 if k > 0 else -.6, 0, -4, 1, 13, 8, hem(net)), rot=(0, 0, -20 * k))
s.part('veil_back', 'veil', (0, 0, 3.9), (-4.4, 0, -.2, 8.8, 16.4, 1, hem(net)), rot=(5, 0, 0))
crown(s, 'head', (.4, -4.6, .2), 10, 3, 9.6, rot=(7, 0, -7))
ARM = {}
for q, k in SIDES:
    s.part(f'arm_{q}', 'chest', (4.4 * k, -8.2, 0), (-1.8, -1.4, -1.8, 3.6, 9.4, 3.6, gown))
    s.part(f'fore_{q}', f'arm_{q}', (0, 7.6, 0), (-1.5, -1, -1.5, 3, 8, 3, gown), (-2.2, 1, -2.2, 4.4, 6.4, 4.4, hem(cloth(VOID, base=3.6, folds=1.4), n=0)))
    pale = skin(ASH, base=2.6, rough=.4)
    s.part(f'hand_{q}', f'fore_{q}', (0, 7.6, 0), (-1.2, -.6, -.7, 2.4, 2.8, 1.4, pale))
    # The one she points with is its own.
    s.part(f'finger_{q}', f'hand_{q}', (-.8 * k, 2.1, 0), (-.4, 0, -.4, .8, 3, .8, lambda p: pick(VOID, 3) if p.face == 'bottom' or p.y >= p.h - 1 else pick(ASH, 2.8)))
    s.part(f'fingers_{q}', f'hand_{q}', (.45 * k, 2.1, 0), (-.85, 0, -.4, 1.7, 2.6, .8, lambda p: pick(VOID, 3) if p.face == 'bottom' or p.y >= p.h - 1 else pick(ASH, 2 + (p.x % 2) * .8)))
    s.part(f'thumb_{q}', f'hand_{q}', (-1.1 * k, .4, -.3), (-.4, 0, -.4, .8, 2.2, .8, pale), rot=(-20, 0, 30 * k))
    ARM[f'h{q[0]}'] = (f'arm_{q}', f'fore_{q}', f'hand_{q}', 7.6, 7.6, (.7 * k, .5, .2), True)
L = Limbs(s, ARM, dict(hl=(4, 13.6, 7), hr=(-4, 13.6, 7)))
REST = (-84, 0, 0)  # palms down, fingers forward


def P(up=0, body=(0, 0, 0), by=(0, 0, 0), chest=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), slip=(0, 0, 0), hl=(4, 13.6, 7), hr=(-4, 13.6, 7), tl=REST, tr=REST, fl=6, fr=6, ol=8, or_=8, veil=0, gone=0, sway=0):
    """up: 0 sitting, 1 standing. fl, fr: how far the pointing fingers are curled; ol, or_: the others. slip: the crown. veil: how far the front of it is lifted. gone: how far it has fallen."""
    side = lambda v, t: v if isinstance(v, dict) else {'to': v, 'turn': t}
    p = L.pose(body={'r': body, 'p': (by[0], by[1] + 7 * up, by[2] - 5 * up)}, chest=chest, hl=side(hl, tl), hr=side(hr, tr))
    p |= {'lap': (84 * up, 0, 0), 'fall': (-78 * up + sway * .4, 0, 0), 'train': {'r': (sway, 0, 0), 's': (1, .34 + .66 * up, 1)}, 'neck': neck, 'head': head, 'crown': slip}
    p |= {'finger_left': (fl, 0, 0), 'finger_right': (fr, 0, 0), 'fingers_left': (ol, 0, 0), 'fingers_right': (or_, 0, 0)}
    d = (chest[0] + neck[0] + head[0] + body[0])
    # It hangs, whichever way she looks.
    small = max(.01, 1 - gone)
    p |= {'veil': {'r': (-20 * min(1, gone * 3), 0, 0), 'p': (0, -10 * gone, 16 * gone), 's': (small,) * 3}, 'veil_front': (-max(0, d) * .8 - veil + sway * .3, 0, 0), 'veil_back': (-min(0, d) * .5 - sway * .5 - d * .5, 0, 0),
          'veil_left': (-d * .4, 0, -head[2] * .5), 'veil_right': (-d * .4, 0, -head[2] * .5)}
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth(between(P, keys, .08)), **more)


s.thin = .12
go('SIT', 6.8, [(0, {}), (.8, dict(chest=(-1, 0, 0), head=(0, 0, 0))), (1.7, dict(head=(1, 0, 3), slip=(0, 0, -1.4))), (2.0, dict(head=(1, 0, 3), slip=(0, 0, -1.4), fr=-10)), (2.15, dict(head=(1, 0, 3), fr=8)), (2.5, dict(head=(1, 0, 3), fr=-10)), (2.65, dict(head=(1, 0, 3), fr=8)), (3.4, dict(chest=(-1, 0, 0), head=(0, -16, 2))), (4.4, dict(head=(0, -18, 2), slip=(0, 0, -1))), (5.2, dict(chest=(-1, 0, 0), head=(0, 4, 0))), (6.8, {})], loop=True)
AT = dict(chest=(2, 8, 0), head=(2, 6, 0), hr=(-5, 22, 14.5), tr=(-92, 0, 0), fr=-4, or_=88)
go('SNUFF', 1.8, [(0, {}), (.22, dict(head=(0, 8, 0))), (.5, dict(AT, hr=(-5.4, 20, 11), tr=(-100, 0, 0))), (.72, dict(AT, hr=(-5, 22.4, 13.6))), (.8, dict(AT, hr=(-5, 22.6, 13), tr=(-110, 0, 0))), (.86, dict(AT, hr=(-5, 21.4, 15), tr=(-70, 0, 0), fr=14)), (1.1, dict(AT, hr=(-5, 21.2, 14.4), tr=(-74, 0, 0), fr=12)), (1.8, {})])
go('POINT', 3, [(0, {}), (.4, dict(head=(0, 8, 2))), (.9, dict(head=(1, 9, 3))), (1.3, dict(AT, hr=(-5, 22.6, 14))), (1.45, AT), (1.7, dict(AT, hr=(-5.1, 22.15, 14.5), head=(2, 6, 1))), (1.88, dict(AT, hr=(-5, 22.5, 13.4), tr=(-104, 0, 0))), (1.96, dict(AT, hr=(-5, 21.2, 15), tr=(-68, 0, 0), fr=16)), (2.3, dict(AT, hr=(-5, 21, 14.4), tr=(-74, 0, 0), fr=14)), (3, {})])
NIP = dict(body=(4, 0, 0), chest=(18, 6, 0), neck=(-6, 0, 0), head=(-6, 4, 0), hr=(-3.4, 17, 17), tr=(-78, 0, 0))
go('PINCH', 1.3, [(0, {}), (.3, dict(chest=(10, 4, 0), head=(-4, 4, 0), hr=(-4.4, 19, 13), tr=(-90, 0, 0), fr=-24, or_=24)), (.62, dict(NIP, fr=-26, or_=26)), (.7, dict(NIP, fr=30, or_=62)), (.86, dict(NIP, hr=(-3.4, 17.6, 16), fr=30, or_=62)), (1.3, {})])
CALLS = dict(chest=(0, 6, 0), head=(-2, 4, -4), hr=(-7, 21, 12.4), tr=(-96, 170, 0), or_=84)
go('BECKON', 2.2, [(0, {}), (.4, dict(CALLS, fr=0, hr=(-6.6, 20, 11))), (.62, dict(CALLS, fr=-8)), (.8, dict(CALLS, fr=30)), (.9, dict(CALLS, fr=10)), (1.05, dict(CALLS, fr=96, hr=(-7, 21.4, 11.6))), (1.3, dict(CALLS, fr=90, hr=(-7, 21.4, 11.4), head=(-2, -14, -4))), (2.2, {})])
BOTH = dict(CALLS, hl=(7, 21, 12.4), tl=(-96, -170, 0), ol=84, chest=(0, 0, 0), head=(-4, 0, 0))
go('BECKON_BOTH', 2.4, [(0, {}), (.4, dict(BOTH, fr=0, fl=0)), (.7, dict(BOTH, fr=-8, fl=-8)), (.9, dict(BOTH, fr=26, fl=20)), (1.05, dict(BOTH, fr=96, fl=10)), (1.25, dict(BOTH, fr=92, fl=96)), (1.6, dict(BOTH, fr=88, fl=90)), (2.4, {})])
# Three ways of not wanting you there, and she puts less into each.
go('DISMISS', 1.7, [(0, {}), (.4, dict(chest=(0, 20, 0), head=(0, -10, 0), hr=(5, 23, 9), tr=(-90, 60, 90), or_=30, fr=30)), (.72, dict(chest=(0, 24, 0), head=(0, -12, 0), hr=(6, 23.6, 8), tr=(-90, 70, 90), or_=36, fr=36)), (.82, dict(chest=(0, -14, 0), head=(0, 10, 0), hr=(-9, 22, 13), tr=(-90, -20, 90), or_=-14, fr=-14)), (1.0, dict(chest=(0, -20, 0), head=(0, 12, 0), hr=(-13, 21, 8), tr=(-90, -50, 90), or_=-6, fr=-6)), (1.7, {})])
AWAY = dict(head=(-2, 52, 0), neck=(0, 10, 0), chest=(0, 6, 0))
go('DISMISS_AWAY', 1.7, [(0, {}), (.4, dict(AWAY, hr=(-4, 19, 10), tr=(-120, 0, 0))), (.72, dict(AWAY, hr=(-4, 20.4, 9), tr=(-140, 0, 0), or_=20, fr=20)), (.82, dict(AWAY, hr=(-6, 19, 14), tr=(-60, -20, 0), or_=-10, fr=-10)), (1.1, dict(AWAY, hr=(-6.4, 18, 13.4), tr=(-66, -20, 0), or_=4, fr=4)), (1.7, {})])
go('DISMISS_LAP', 1.5, [(0, {}), (.3, dict(hr=(-3, 13.8, 6), or_=60, fr=60, head=(0, -14, 0))), (.72, dict(hr=(-2.6, 13.9, 5.6), tr=(-90, 90, 0), or_=70, fr=70, head=(0, -18, 0))), (.82, dict(hr=(-3, 14.2, 6), tr=(-90, 178, 0), or_=-10, fr=-14, head=(0, -18, 0))), (1.05, dict(hr=(-3, 14, 6), tr=(-90, 178, 0), or_=0, fr=-4, head=(0, -18, 0))), (1.5, {})])
UPTO = lambda x=0, y=0: dict(hl=(6.6 + x, 29 + y, 3.4), hr=(-5.8 + x, 30.4 + y, 3.4), tl=(-176, 0, 30), tr=(-176, 0, -30), fl=10, fr=10, ol=14, or_=14)
go('CROWN', 2, [(0, {}), (.4, dict(UPTO(), slip=(0, 0, -5), head=(2, 0, 2))), (.7, dict(UPTO(-.4, .4), slip=(0, 0, 1), head=(0, 0, 0))), (.95, dict(UPTO(.2, 0), slip=(-3, 4, 7), head=(-3, 0, 0))), (1.3, dict(UPTO(0, .2), slip=(-3, 0, 7), head=(-5, 0, 0), chest=(-2, 0, 0))), (1.6, dict(chest=(-2, 0, 0), head=(-3, 0, 0), slip=(-1, 0, 3))), (2, {})])
go('HURT', 1, [(0, {}), (.08, dict(chest=(-7, 6, 0), head=(12, 0, -10), slip=(16, 0, -8))), (.2, dict(chest=(-4, 6, 0), head=(6, 0, -6), slip=(18, 0, -7), hr=(-6.4, 27.4, 5), tr=(-176, 0, -30))), (.42, dict(chest=(0, 2, 0), head=(2, 0, -2), slip=(6, 0, -2), hr=(-5.6, 29, 4), tr=(-176, 0, -30))), (.62, dict(slip=(0, 0, 1), hr=(-5.4, 29.4, 4), tr=(-176, 0, -30))), (1, {})])
JOIN = dict(hl=(1.6, 24, 5.6), hr=(-1.6, 24, 6.2), tl=(-40, 0, -50), tr=(-40, 0, 50))
UP = dict(JOIN, up=1)
go('RISE', 4, [(0, {}), (.5, dict(head=(-4, 0, 0), hl=(7, 13.6, 3), hr=(-7, 13.6, 3))), (.9, dict(chest=(14, 0, 0), head=(-12, 0, 0), hl=(7, 13.4, 3), hr=(-7, 13.4, 3))), (1.6, dict(up=.34, chest=(18, 0, 0), head=(-14, 0, 0), hl=(7, 14, 2), hr=(-7, 14, 2), sway=4)), (2.4, dict(up=.86, chest=(7, 0, 0), head=(-6, 0, 0), hl=(6.6, 19, 3), hr=(-6.6, 19, 3), sway=7)), (3.0, dict(UP, up=1, chest=(-3, 0, 0), head=(-5, 0, 0), sway=-4)), (3.5, dict(UP, head=(-2, 0, 0), sway=2)), (4, UP)], ends=True)
TAKES = lambda y, z, n=0: dict(up=1, hl=(3, y, z), hr=(-3, y, z), tl=(-120 - n, 0, 10), tr=(-120 - n, 0, -10), fl=30, fr=30, ol=40, or_=40)
go('UNVEIL', 4.2, [(0, UP), (.6, dict(TAKES(24, 6.6), head=(4, 0, 0))), (1.0, dict(TAKES(25, 7), head=(4, 0, 0), veil=6)), (1.6, dict(TAKES(33, 9.6, 30), head=(0, 0, 0), veil=74)), (2.0, dict(TAKES(38.6, 5, 50), head=(-3, 0, 0), veil=136)), (2.2, dict(TAKES(39, 3.4, 60), head=(-4, 0, 0), veil=160, gone=.02)), (2.5, dict(up=1, hl=(9, 33, 0), hr=(-9, 33, 0), tl=(-170, 0, 60), tr=(-170, 0, -60), head=(-4, 0, 0), veil=170, gone=.4)), (2.85, dict(up=1, hl=(11, 24, 2), hr=(-11, 24, 2), tl=(-60, 0, 40), tr=(-60, 0, -40), head=(-6, 0, 0), veil=170, gone=1)), (3.4, dict(up=1, hl=(10, 21, 4), hr=(-10, 21, 4), tl=(-40, 0, 30), tr=(-40, 0, -30), head=(-3, 0, 4), veil=170, gone=1, slip=(0, 0, 4))), (4.2, dict(up=1, hl=(9.6, 21, 4), hr=(-9.6, 21, 4), tl=(-40, 0, 30), tr=(-40, 0, -30), head=(-4, 0, 0), veil=170, gone=1, slip=(-4, 0, 7)))], ends=True)
go('STAND', 4.6, [(0, UP), (1.2, dict(UP, chest=(-1, 0, 0), head=(-1, 0, 2), sway=1.6)), (2.2, dict(UP, head=(0, -10, 2), slip=(0, 0, -1.4))), (3.2, dict(UP, chest=(-1, 0, 0), head=(0, -12, 0), sway=-1.6)), (4.6, UP)], loop=True)
MADE.append(s)
