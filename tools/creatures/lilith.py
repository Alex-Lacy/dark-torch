"""Lilith, the Monarch of the Void: the handmaid on a throne that isn't hers, the mother in the dark, and the owl. One crown goes through all three."""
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

# ==== The mother: three times your height, the same crown, and nothing in between but its edges ====
COLD = hexes('15122a 2f2a52 575092 8f89c8 c9c6ee')
m = Sculpt('LilithMother', 'malkuth/lilith_mother', seed=882, note='Where there is no light she is everywhere, and when there is a little she is there.')


def hollow(folds=0, torn=0, thread=False, edge=2.6):
    """Dark, with a cold line down its corners and the odd fold, a gold thread near the hem of it, and frayed below that."""
    def at(p):
        d = min(p.x, p.w - 1 - p.x)
        faint = p.noise(p.X, p.Y * .5, p.Z, 5)
        if p.face in ('top', 'bottom'): return None if torn else pick(VOID, 1 + .8 * faint + (min(d, p.y, p.h - 1 - p.y) == 0) * 2)
        i = p.round
        up = p.h - 1 - p.y
        if torn and up < torn * (.5 + .5 * sin(i * .8 + p.box['n'])) * (.6 + .5 * p.noise(i, 0, p.box['n'], 1)): return None
        if thread and up == torn + 1: return pick(GOLD, 2.2 + 1.2 * (int(i) % 4 == 0)) if p.noise(i, 0, 3, 2) > -.35 else pick(VOID, 1)
        if d == 0: return pick(COLD, edge + faint - .6 * (p.y / max(1, p.h - 1)))
        if folds:
            f = sin(i * folds + p.box['n'] + .7 * sin(p.Y * .12))
            if f > .9: return pick(COLD, 1.1 + faint)
            if f > .55: return pick(VOID, 3.2 + faint)
            if f < -.7: return pick(VOID, 0)
        return pick(VOID, 1.2 + .7 * faint)
    return at


m.part('body', None, (0, -26, 0), (-6.5, -3, -4.5, 13, 6, 9, hollow(.8)))
tier = lambda y, w, d, h, *of: (-w / 2, y, -d / 2, w, h, d, open_(hollow(*of) if of else hollow(.8)))
open_ = lambda of: lambda p: None if p.face in ('top', 'bottom') else of(p)
m.part('skirt', 'body', (0, 1, 0), tier(-2, 14, 10, 12), tier(6, 17, 13, 13))
m.part('skirt_b', 'skirt', (0, 15, 0), tier(-1, 20.4, 16.4, 12), tier(7, 24, 19.6, 13))
m.part('skirt_c', 'skirt_b', (0, 16, .4), tier(-1, 28, 23, 11), tier(6, 32, 26.4, 12, .6, 4, True))
m.part('chest', 'body', (0, -2, 0), (-5.6, -12, -4, 11.2, 13, 8, hollow(.9)), (-7.4, -21, -4.8, 14.8, 11, 9.6, hollow(.7)), (-10, -22, -4.2, 20, 5, 8.4, hollow(.7)), (-6.4, -1.4, -4.6, 12.8, 1.6, 9.2, lambda p: pick(GOLD, 1.6 + 1.6 * (p.x % 3 == 0))))
m.part('cape', 'chest', (0, -20, 4.4), (-10.6, 0, -.4, 21.2, 34, 1.4, hollow(.6, torn=6, thread=True)), rot=(9, 0, 0))
m.part('neck', 'chest', (0, -21, 0), (-2.2, -8, -2.2, 4.4, 9.4, 4.4, hollow(edge=1.8)))


def queen(p):
    """There's no face. There's where one would be: the line of a cheek, and two places that are darker than the rest."""
    x, y = abs(p.x - (p.w - 1) / 2), p.y / (p.h - 1)
    if p.face != 'front': return hollow(edge=2.2)(p)
    cheek = 4.4 - 2.6 * max(0, y - .45) / .55
    if x > cheek + .6: return None if y > .7 else pick(VOID, 1)
    if x > cheek - .5: return pick(COLD, 3 - 1.2 * y)
    return pick(VOID, 0 if 1 < x < 3.6 and .34 < y < .56 else 1.5 + .7 * (x < 1 and .3 < y < .7))


m.part('head', 'neck', (0, -7.4, -.4), (-5, -12, -5, 10, 13, 10, queen))
m.part('hair', 'head', (0, -11, 0), (-5.8, -1.6, -4.4, 11.6, 13, 10.6, lambda p: hollow(1.5, edge=2)(p) if p.face != 'front' or p.x in (0, 1, p.w - 1, p.w - 2) else None))
m.part('hair_b', 'hair', (0, 10, 4.6), (-6.6, 0, -.6, 13.2, 22, 2.4, hollow(1.4, torn=5)), rot=(8, 0, 0))
m.part('hair_c', 'hair_b', (0, 17, .6), (-5.4, 0, -.6, 10.8, 22, 1.8, hollow(1.5, torn=8)), rot=(6, 0, 0))
for q, k in SIDES: m.part(f'lock_{q}', 'hair', (5.4 * k, 8, -2), (-1, 0, -1.6, 2, 24, 3.2, hollow(1.4, torn=6)), rot=(0, 0, -3 * k))
crown(m, 'head', (0, -8.6, 0), 14, 4, 15, rot=(5, 0, 0), gem=(3, 4))
ARM = {}
for q, k in SIDES:
    m.part(f'arm_{q}', 'chest', (8.8 * k, -19, 0), (-3, -2.4, -3, 6, 29, 6, hollow(1.0)))
    m.part(f'fore_{q}', f'arm_{q}', (0, 26, 0), (-2, -1.6, -2, 4, 28, 4, hollow(edge=2.2)), (-4.4, -1, -4.4, 8.8, 23, 8.8, hollow(.9, torn=5, thread=True)))
    m.part(f'hand_{q}', f'fore_{q}', (0, 26, 0), (-2.4, -1, -1.2, 4.8, 6, 2.4, lambda p: pick(ASH, 2.2 + .5 * p.noise(p.X, p.Y, p.Z, 2) - (1.4 if p.y < 1 else 0))))
    bone = lambda t, tip: lambda p: pick(COLD, .6) if tip and (p.face == 'bottom' or p.y >= p.h - 2) else pick(ASH, t - .5 * (p.y == 0))
    for j, x in enumerate((-1.9, -.65, .65, 1.9)):
        x *= -k
        n = (5, 5.8, 5.6, 4.6)[j]
        m.part(f'f{j}_{q}', f'hand_{q}', (x, 4.8, 0), (-.55, 0, -.55, 1.1, n, 1.1, bone(2.6, False)))
        m.part(f't{j}_{q}', f'f{j}_{q}', (0, n - .2, 0), (-.5, 0, -.5, 1, n, 1, bone(2.9, True)))
    m.part(f'thumb_{q}', f'hand_{q}', (-2.2 * k, 1.2, -.6), (-.6, 0, -.6, 1.2, 6, 1.2, bone(2.4, True)), rot=(-14, 0, 38 * k))
    ARM[f'h{q[0]}'] = (f'arm_{q}', f'fore_{q}', f'hand_{q}', 26, 26, (.8 * k, .3, .5), True)
M = Limbs(m, ARM, dict(hl=(20, 30, 12), hr=(-20, 30, 12)))
OPENED = (-30, 0, 0)


def Q(low=0, body=(0, 0, 0), by=(0, 0, 0), chest=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), slip=(0, 0, 0), hl=(20, 30, 12), hr=(-20, 30, 12), tl=OPENED, tr=OPENED, gl=14, gr=14, sl=5, sr=5, pl=0, pr=0, sway=(0, 0), hem=0, float_=0, small=1):
    """low: how far she's kneeling. gl, gr: how far her fingers are closed; sl, sr: how far they're spread; pl, pr: finger and thumb together."""
    side = lambda v, t: v if isinstance(v, dict) else {'to': v, 'turn': t}
    p = M.pose(body={'r': body, 'p': (by[0], by[1] - 36 * low, by[2])}, chest=chest, hl=side(hl, tl), hr=side(hr, tr))
    if small != 1: p['body'] = {**p['body'], 's': (small,) * 3}
    tall, wide = 1 - .72 * low, 1 + .16 * low
    x, z = sway
    p |= {'skirt': {'r': (-body[0] + x * .3, 0, -body[2] + z * .3), 's': (wide, tall, wide)}, 'skirt_b': (x * .3 + hem * .3, 0, z * .4), 'skirt_c': (x * .4 + hem * .45, 0, z * .5)}
    p |= {'neck': neck, 'head': head, 'crown': {'r': slip, 's': (1 / small,) * 3}, 'cape': (x + max(0, -chest[0]), 0, z)}
    d = chest[0] + neck[0] + head[0]
    p |= {'hair_b': (-d * .5 + x + float_, 0, z * 1.2), 'hair_c': (-d * .3 + x * 1.4 + float_, 0, z * 1.6), 'lock_left': (-d * .7 + float_ * .5, 0, z), 'lock_right': (-d * .7 + float_ * .5, 0, z)}
    for q, k, g, sp, n in (('left', 1, gl, sl, pl), ('right', -1, gr, sr, pr)):
        for j in range(4):
            c = g + (0, 2, 5, 9)[j] + (n * 34 if j == 0 else n * 60)
            p[f'f{j}_{q}'], p[f't{j}_{q}'] = (-c, 0, (1.5 - j) * -sp * k), (-c * 1.1, 0, 0)
        p[f'thumb_{q}'] = (-g * .5 - 26 * n, 0, -20 * n * k + sp * k)
    return p


def go(name, seconds, keys, **more):
    m.move(name, seconds, smooth(between(Q, keys, .1)), **more)


m.thin = .15
drift = lambda t, a=1: (a * 3 * sin(t), a * 2.4 * sin(t + 1.2))


def over(t):
    a = tau * t
    return dict(chest=(5 + 1.2 * sin(a), 0, 0), neck=(6, 0, 0), head=(12 + 2 * sin(a - .6), 7 * sin(a), 3 * sin(a + 1)), hl=(20 + sin(a), 31 + 1.6 * sin(a - .8), 13), hr=(-20 - sin(a), 31 + 1.6 * sin(a - .8), 13), gl=14 + 6 * sin(a - 1.4), gr=14 + 6 * sin(a - 1.8), sway=drift(a), float_=2 * sin(a - 1))


I = over(0)
go('IDLE', 6, [(i / 2, over(i / 12)) for i in range(13)], loop=True)
go('MOVE', 2.4, [(2.4 * i / 12, dict(over(i / 12), body=(7, 0, 1.6 * sin(tau * i / 12)), by=(.8 * sin(tau * i / 12), 1.2 * sin(2 * tau * i / 12), 0), sway=(13 + 3 * sin(tau * i / 6), 3 * sin(tau * i / 12)), hem=6 + 3 * sin(tau * i / 6 - .8), float_=14 + 4 * sin(tau * i / 6 - 1.2), hl=(22, 33 + 1.6 * sin(tau * i / 12), 6), hr=(-22, 33 - 1.6 * sin(tau * i / 12), 6))) for i in range(13)], loop=True)
# One hand comes down out of the dark, narrow, and rests where your flame was.
OVER = dict(body=(6, 0, 0), chest=(26, 12, 0), neck=(4, 0, 0), head=(8, -4, 6), hl=(17, 34, 14), sway=(5, 2))
go('REACH', 2.6, [(0, I), (.35, dict(I, chest=(10, 2, 0), hr=(-13, 58, 20), tr=(-60, 0, 0), gr=30, sr=1)), (.7, dict(OVER, hr=(-9, 48, 36), tr=(-50, 0, 0), gr=22, sr=0)), (.95, dict(OVER, hr=(-6, 32, 43), tr=(-34, 0, 0), gr=16, sr=0, pr=.2)), (1.05, dict(OVER, hr=(-5.6, 30, 43), tr=(-32, 0, 0), gr=16, sr=0, pr=1)), (1.3, dict(OVER, hr=(-6, 27, 42), tr=(-26, 0, 0), gr=20, sr=0, pr=.9)), (1.8, dict(OVER, hr=(-6, 26.4, 42), tr=(-24, 0, 0), gr=24, sr=1, pr=.6, head=(10, -4, 9))), (2.1, dict(OVER, chest=(16, 6, 0), hr=(-12, 38, 30), tr=(-50, 0, 0), gr=40)), (2.6, I)])
W = dict(OVER, chest=(28, 14, 0))
go('TAKE', 4, [(0, I), (.4, dict(I, chest=(8, 2, 0), hr=(-14, 60, 22), tr=(-90, 0, 0), gr=-8, sr=14)), (.95, dict(W, hr=(-7, 40, 40), tr=(-96, 0, 0), gr=-6, sr=16)), (1.1, dict(W, hr=(-5, 27, 43), tr=(-88, 0, 0), gr=20, sr=9)), (1.2, dict(W, hr=(-5, 27, 43), tr=(-88, 0, 0), gr=46, sr=2)), (1.7, dict(I, chest=(2, 6, 0), neck=(-2, 0, 0), head=(4, -6, 6), hr=(-8, 80, 38), tr=(-104, 0, 0), gr=46, sr=2, sway=(-4, 2))), (2.4, dict(I, chest=(0, 6, 0), neck=(-2, 0, 0), head=(2, -6, -8), hr=(-7, 81, 37), tr=(-106, 0, 0), gr=48, sr=2)), (3.0, dict(I, chest=(0, 6, 0), neck=(-2, 0, 0), head=(4, -6, 4), hr=(-8, 80, 38), tr=(-104, 0, 0), gr=47, sr=2)), (3.15, dict(I, chest=(2, 4, 0), head=(8, -6, 4), hr=(-9, 79, 38), tr=(-104, 0, 0), gr=-10, sr=16)), (4, I)])


def swept(y, high=0):
    c = dict(body=(8, 0, 0), chest=(30, 0, 0), neck=(-6, 0, 0), head=(-4, 0, 0)) if not high else dict(chest=(6, 0, 0), head=(4, 0, 0))
    b = dict(c, tl=(-20, 0, 70), tr=(-20, 0, -70), gl=4, gr=4, sl=12, sr=12)
    return [(0, I), (.4, dict(b, chest=(c['chest'][0] * .4, 0, 0), hl=(34, y + 22, -6), hr=(-34, y + 22, -6), sway=(-6, 0), hem=-8)), (.95, dict(b, hl=(48, y + 6, -4), hr=(-48, y + 6, -4), sway=(-9, 0), hem=-14)), (1.18, dict(b, hl=(50, y + 4, -7), hr=(-50, y + 4, -7), sway=(-10, 0), hem=-16)),
            (1.32, dict(b, hl=(28, y, 38), hr=(-28, y, 38), sway=(10, 0), hem=16, float_=10)), (1.42, dict(b, hl=(8, y + 1, 44), hr=(-8, y + 3, 40), sway=(14, 0), hem=18, float_=16)), (1.7, dict(b, hl=(6, y + 5, 38), hr=(-7, y + 8, 34), sway=(8, 0), hem=6, float_=6)), (2.6, I)]


go('SWEEP', 2.6, swept(10))
go('HIGH_SWEEP', 2.6, swept(74, 1))
go('SNUFF', 1.6, [(0, I), (.3, dict(I, chest=(8, 8, 0), hr=(-10, 62, 26), tr=(-96, 0, 0), gr=10, sr=1, head=(14, 6, 0))), (.6, dict(I, chest=(9, 10, 0), hr=(-9, 64, 28), tr=(-92, 0, 0), gr=8, sr=0, pr=.15, head=(14, 6, 0))), (.74, dict(I, chest=(10, 10, 0), hr=(-9, 63, 29), tr=(-88, 0, 0), gr=10, sr=0, pr=1, head=(15, 6, 0))), (1.0, dict(I, chest=(9, 9, 0), hr=(-9.6, 61, 27), tr=(-88, 0, 0), gr=10, sr=0, pr=.9, head=(15, 6, 3))), (1.6, I)])
# She draws it in from all round her, and then it comes back.
go('BLOW', 2.6, [(0, I), (.5, dict(I, chest=(-6, 0, 0), neck=(-4, 0, 0), head=(-6, 0, 0), sway=(6, 0), float_=-14, hl=(24, 40, 10), hr=(-24, 40, 10))), (1.2, dict(I, chest=(-13, 0, 0), by=(0, 2, -4), neck=(-6, 0, 0), head=(-10, 0, 0), sway=(12, 0), float_=-24, hl=(27, 46, 2), hr=(-27, 46, 2), gl=2, gr=2)), (1.45, dict(I, chest=(-15, 0, 0), by=(0, 3, -5), neck=(-6, 0, 0), head=(-12, 0, 0), sway=(13, 0), float_=-26, hl=(28, 47, 0), hr=(-28, 47, 0), gl=2, gr=2)), (1.6, dict(I, body=(6, 0, 0), chest=(26, 0, 0), by=(0, -2, 5), neck=(12, 0, 0), head=(-6, 0, 0), sway=(-14, 0), hem=-10, float_=26, hl=(24, 36, -10), hr=(-24, 36, -10), gl=2, gr=2)), (2.0, dict(I, body=(6, 0, 0), chest=(27, 0, 0), by=(0, -2, 5), neck=(12, 0, 0), head=(-4, 0, 0), sway=(-11, 0), hem=-8, float_=20, hl=(24, 34, -8), hr=(-24, 34, -8), gl=4, gr=4)), (2.6, I)])
# It's let fall from under the dark of her robe, as an owl drops what it can't use.
go('BEAR', 3, [(0, I), (.6, dict(I, chest=(12, 0, 0), head=(20, 0, 0), hl=(17, 26, 16), hr=(-17, 26, 16), tl=(-40, 0, 30), tr=(-40, 0, -30), sway=(4, 0))), (1.3, dict(I, low=.16, chest=(16, 0, 0), head=(22, 0, 0), hl=(17, 22, 18), hr=(-17, 22, 18), tl=(-40, 0, 36), tr=(-40, 0, -36), hem=-12, sway=(-4, 0))), (1.6, dict(I, low=.2, chest=(15, 0, 0), head=(24, 0, 0), hl=(19, 18, 19), hr=(-19, 18, 19), tl=(-20, 0, 50), tr=(-20, 0, -50), hem=-26, sway=(-8, 0))), (1.75, dict(I, low=.06, chest=(10, 0, 0), head=(24, 0, 0), hl=(23, 24, 20), hr=(-23, 24, 20), tl=(-20, 0, 50), tr=(-20, 0, -50), hem=8, sway=(6, 0))), (2.2, dict(I, chest=(9, 0, 0), head=(22, 0, 6), hl=(21, 28, 17), hr=(-21, 28, 17), hem=-2)), (3, I)])
KN = lambda a: dict(low=1, chest=(13 + 3 * sin(a), 0, 0), neck=(8, 0, 0), head=(18 + 3 * sin(a - .5), 0, 5 * sin(a / 2)), hl=(21, 5, 21), hr=(-21, 5, 21), tl=(-86, -16, 0), tr=(-86, 16, 0), gl=4, gr=4, sl=10, sr=10, sway=(3 * sin(a), 0), hem=-6 - 5 * sin(a))
go('LABOUR', 6, [(0, I), (.35, dict(I, low=.3, chest=(10, 0, 0), hl=(22, 22, 18), hr=(-22, 22, 18))), (.8, KN(0)), *[(.8 + .375 * i, KN(tau * i / 4)) for i in range(1, 12)], (5.2, KN(0)), (5.6, dict(I, low=.4, chest=(8, 0, 0), hl=(20, 20, 17), hr=(-20, 20, 17))), (6, I)])
HOLD = dict(body=(6, 0, 0), chest=(28, 0, 0), neck=(6, 0, 0), head=(12, 0, 0), sl=7, sr=7)
go('EMBRACE', 3.2, [(0, I), (.6, dict(HOLD, hl=(34, 34, 30), hr=(-34, 34, 30), tl=(-90, 0, 90), tr=(-90, 0, -90), gl=0, gr=0)), (1.2, dict(HOLD, hl=(25, 27, 40), hr=(-25, 27, 40), tl=(-90, 0, 90), tr=(-90, 0, -90), gl=2, gr=2)), (1.7, dict(HOLD, hl=(23, 26, 41), hr=(-23, 26, 41), tl=(-90, 0, 90), tr=(-90, 0, -90), gl=0, gr=0)), (1.82, dict(HOLD, hl=(6, 24, 41), hr=(-6, 24, 41), tl=(-90, 0, 90), tr=(-90, 0, -90), gl=26, gr=26, sl=2, sr=2, head=(18, 0, 0))), (2.5, dict(HOLD, hl=(5.4, 25, 38), hr=(-5.4, 25, 38), tl=(-90, 0, 90), tr=(-90, 0, -90), gl=30, gr=30, sl=2, sr=2, head=(20, 0, 9))), (3.2, I)])
STOOP = lambda a: dict(low=.3, body=(6, 0, 0), chest=(30, 0, 0), neck=(8, 0, 0), head=(14, 0, 8 + 3 * sin(a)), hl=(9, 20 + sin(a), 40), hr=(-9, 21 + sin(a - .8), 40), tl=(-90, 0, 70), tr=(-90, 0, -70), gl=24 + 4 * sin(a), gr=24 + 4 * sin(a - .8), sl=3, sr=3, sway=drift(a, .6))
go('TEND', 5, [(5 * i / 12, STOOP(tau * i / 12)) for i in range(13)], loop=True)
SHIELD = dict(chest=(-12, 14, 0), neck=(-6, 0, 0), head=(-4, 34, 14), hl=(6, 74, 24), hr=(-20, 64, 22), tl=(-160, 0, 20), tr=(-150, 0, -30), gl=8, gr=8, sl=14, sr=14)
go('STAGGERED', 2.6, [(0, I), (.12, dict(SHIELD, chest=(-20, 6, 0), by=(0, 2, -6), sway=(12, 0), float_=18, slip=(-8, 0, 7))), (.35, dict(SHIELD, by=(0, -2, -7), sway=(6, 6), slip=(-6, 0, 9))), (.7, dict(SHIELD, by=(0, -1, -6), chest=(-9, 18, 0), sway=(-3, -5), slip=(-6, 0, 9), hl=(7, 72, 25))), (1.05, dict(SHIELD, by=(0, -2, -6), chest=(-13, 15, 0), sway=(2, 4), slip=(-6, 0, 9))), (1.5, dict(SHIELD, by=(0, -1, -4), chest=(-4, 10, 0), head=(4, 14, 8), hl=(10, 62, 24), hr=(-20, 50, 20), slip=(-4, 0, 8))), (1.9, dict(I, hr=(-13, 84, 7), tr=(-170, 0, -30), gr=20, chest=(0, 0, 0), head=(0, 0, 0), slip=(-2, 0, 4))), (2.1, dict(I, hr=(-12.4, 85, 7), tr=(-170, 0, -30), gr=20, chest=(0, 0, 0), head=(0, 0, 0))), (2.6, I)])
go('CROWN', 2.2, [(0, I), (.6, dict(I, chest=(0, 0, 0), neck=(0, 0, 0), head=(-2, 0, 2), hl=(14, 84, 6), hr=(-14, 84, 6), tl=(-172, 0, 24), tr=(-172, 0, -24), gl=16, gr=16, slip=(0, 0, 4))), (1.0, dict(I, chest=(0, 0, 0), neck=(0, 0, 0), head=(-3, 0, 0), hl=(13, 85.4, 6), hr=(-13, 85.4, 6), tl=(-172, 0, 24), tr=(-172, 0, -24), gl=20, gr=20)), (1.3, dict(I, chest=(-1, 0, 0), neck=(-2, 0, 0), head=(-4, 0, 0), hl=(15, 80, 8), hr=(-15, 80, 8), tl=(-160, 0, 30), tr=(-160, 0, -30), gl=6, gr=6)), (2.2, I)])
FOLDS = dict(chest=(0, 0, 0), gl=50, gr=50)
go('CHANGE', 5, [(0, I), (.5, dict(I, chest=(-8, 0, 0), neck=(-6, 0, 0), head=(-10, 0, 0), hl=(40, 60, 4), hr=(-40, 60, 4), tl=(-90, 0, 80), tr=(-90, 0, -80), gl=0, gr=0, sl=14, sr=14, float_=10)), (1.5, dict(I, chest=(-10, 0, 0), neck=(-6, 0, 0), head=(-12, 0, 0), by=(0, 4, 0), hl=(54, 72, 0), hr=(-54, 72, 0), tl=(-90, 0, 90), tr=(-90, 0, -90), gl=-6, gr=-6, sl=18, sr=18, float_=24, hem=8, sway=(6, 0))),
     (2.3, dict(I, chest=(6, 0, 0), head=(10, 0, 0), by=(0, -4, 0), hl=(24, 52, 22), hr=(-24, 52, 22), gl=20, gr=20, float_=8, small=.9)), (3.1, dict(chest=(22, 0, 0), neck=(10, 0, 0), head=(16, 0, 0), gl=50, gr=50, by=(0, -22, 0), low=.5, hl=(6, 30, 12), hr=(-6, 30, 12), small=.6)), (3.9, dict(FOLDS, by=(0, -10, 0), low=.8, hl=(5, 20, 9), hr=(-5, 20, 9), small=.36, body=(0, 90, 0))), (4.5, dict(FOLDS, by=(0, -4, 0), low=1, hl=(5, 20, 9), hr=(-5, 20, 9), small=.24, body=(0, 340, 0))), (5, dict(FOLDS, by=(0, -5, 0), low=1, hl=(5, 20, 9), hr=(-5, 20, 9), small=.22, body=(0, 360, 0)))], ends=True)
MADE.append(m)

# ==== The monarch: an owl as wide as the court, drawn at three times the size of this. She's seen by the light of her own crown. ====
o = Sculpt('LilithMonarch', 'malkuth/lilith_monarch', seed=883, note='The screech owl also shall rest there.')
NIGHT = hexes('06050b 0f0c19 1b172b 2a2442 3d365e 574e80 7a70a6')


def lit_by(p, c, x, y, z, reach):
    """What the gem's light falls on shines a little: more, the nearer it is."""
    near = 1 - math.sqrt((p.X - x) ** 2 + (p.Y - y) ** 2 + (p.Z - z) ** 2) / reach
    return c if near < .12 or c is None else (c, tuple(round(v * (.5 + .55 * near)) for v in c))


def plumes_(base=2, w=4, h=5, cold=.5, by=None):
    """Feathers over feathers, each with a cold edge to it."""
    def at(p):
        row = int(p.Y // h)
        i = p.round + (row % 2) * w / 2
        x, y = i % w - (w - 1) / 2, p.Y % h
        end = y > h - 1.6 - .5 * (abs(x) / w * 2) ** 2 * h * .5
        t = base + .7 * p.noise(p.X, p.Y, p.Z, 7) + (y / h) * .9 - (1.6 if end and abs(x) > w / 2 - 1 else 0)
        c = pick(COLD, 1 + 1.4 * p.noise(p.X * .4, row, p.Z * .4, 2) + cold) if end and abs(x) < w / 2 - .6 and p.noise(p.X * .3, row * 3, p.Z * .3, 2) > -.15 else pick(NIGHT, t - (1 if abs(x) < .6 else 0) * .5)
        if p.face == 'bottom': c = pick(NIGHT, base - 1)
        return lit_by(p, c, *by) if by else c
    return at


o.part('body', None, (0, 10.4, 2), (-12, -26, -10, 24, 28, 19, plumes_(2, by=(0, -34, -14, 30))), (-14.4, -23, -8, 29, 19, 18, plumes_(2.4)), (-9, -4, -8, 18, 9, 15, plumes_(1.8)), (-9, -29, -7, 18, 8, 14, plumes_(2.6, by=(0, -34, -12, 26))))


def quillf(long, wide, base=2.2, tip=0):
    """One long feather, seen from above, growing back along z: barred, with a pale quill."""
    def at(p):
        z = p.Z - p.box['at'][2]
        x = p.X - p.box['at'][0] - (wide - 1) / 2
        far = abs(x) / (wide / 2)
        if p.face not in ('front',) and long - 1 - z < far ** 2 * wide * .5: return None
        if far > .7 and (int(z) + int(x)) % 17 == 0: return None
        if p.face in ('left', 'right', 'front', 'back'): return pick(NIGHT, base)
        if abs(x) < .8: return pick(COLD, 2.2 - 1.6 * z / long)
        bar = int(z + abs(x) * .8) % 9 < 3
        t = base + (1.1 if bar else 0) + (.5 if (int(z) + int(abs(x))) % 3 == 0 else 0) - far * .7 - (1 if p.face == 'bottom' else 0)
        if far > .8 and long * .3 < z: return pick(COLD, .8 + .6 * p.noise(z, x, 0, 3))
        return pick(NIGHT, t)
    return at


for i in range(5):
    x = (i - 2) * 5
    o.part(f'tail_{i}', 'body', (x * .5, 2, 6 + .4 * abs(i - 2)), (-3.5, -.5, 0, 7, 1, 26, quillf(26, 7), {'share': 'tail'}), rot=(-52, x * 1.6, 0))
o.part('neck', 'body', (0, -26, -2), (-8, -5, -6, 16, 9, 12, plumes_(2.6, by=(0, -4, -14, 22))), (-10, -2, -8, 20, 6, 15, plumes_(2.2, by=(0, -4, -14, 24))))


MOON = hexes('1b172b 3b3450 645b78 948aa2 c0b7c6 e6dfe6')


def dish(k):
    """Half her face: made for listening, and every line on it runs to the eye."""
    def at(p):
        x = (p.x if k < 0 else p.w - 1 - p.x) if p.face == 'front' else None
        if x is None: return pick(NIGHT, 2) if p.face != 'back' else None
        # x is 0 at the outside of her face; the eye is at 6.5, 9.
        dx, dy = x - 6.5, (p.y - 9) * .8
        r, a = math.hypot(dx, dy), math.atan2(dy, dx)
        if r > 9.6 + .6 * sin(a * 9): return None if x < 9 or p.y > 15 or p.y < 2 else pick(NIGHT, 1.4)
        if r > 8.2: c = pick(COLD, 3 + sin(a * 16))
        elif r > 7.2: c = pick(NIGHT, .6)
        # Pale, and paler near the crown; dark round the eye and where the two halves meet.
        else: c = pick(MOON, 5 - .17 * p.y - .1 * r + .8 * sin(a * 16 + r * .4)) if r > 3.6 and x < 12.4 else pick(NIGHT, .8)
        return lit_by(p, c, 0, -20, -14, 30)
    return at


o.part('head', 'neck', (0, -3, -1), (-13, -20, -8, 26, 21, 17, plumes_(2.4, by=(0, -18, -14, 24))), (-11, -23, -6, 22, 4, 14, plumes_(2.8)), (-14.4, -16, -5, 29, 14, 12, plumes_(2.2, by=(0, -16, -14, 26))))
for q, k in SIDES:
    o.part(f'dish_{q}', 'head', (0, -9.6, -8), (0 if k > 0 else -14, -9.5, -1, 14, 20, 1.6, dish(k)), rot=(0, 9 * k, 0))
    # An eye with a hole in the middle of it the size of a door.
    def ring(p):
        far = math.hypot(p.x - 3, p.y - 3)
        if p.face != 'front': return pick(VOID, 0) if p.face != 'back' else None
        if far > 3.7: return None
        # The gem's in it, small, at the top.
        if (p.x, p.y) in ((3, 1), (4, 1), (4, 2)): return pick(GEM, 3 - (p.y == 2)), True
        return ((pick(GEM, .6), True) if p.y < 4 else pick(COLD, 1.4)) if far > 2.9 else pick(VOID, 0)
    o.part(f'eye_{q}', f'dish_{q}', (7.4 * k, .3, -1.2), (-3.5, -3.5, -.6, 7, 7, 1, ring))
    o.part(f'lid_{q}', f'dish_{q}', (7.3 * k, -3.6, -2.2), (-3.9, 0, 0, 7.8, 8, 1, lambda p: pick(MOON, 3.4 - .2 * p.y + .6 * (p.x % 2)) if p.y < p.h - 1 else pick(COLD, 2.6)))
    # What's left of her hair.
    o.part(f'lock_{q}', 'head', (12.6 * k, -17, -5), (-2, 0, -2, 4, 26, 4, hollow(1.4, torn=8, edge=3)), rot=(0, 0, -9 * k))
    o.part(f'lock_b_{q}', f'lock_{q}', (0, 20, 0), (-1.5, 0, -1.5, 3, 20, 3, hollow(1.4, torn=8, edge=3)), rot=(0, 0, 6 * k))
o.part('beak', 'head', (0, -9.4, -9.6), (-1.6, -1, -2.6, 3.2, 6, 3, lambda p: lit_by(p, pick(COLD, 2.4 - .3 * p.y + (p.x == 1) * .8), 0, -9, -4, 14)), (-1, 4, -2.4, 2, 3.6, 2, horn(COLD, base=1.2)), rot=(10, 0, 0))
crown(o, 'head', (0, -18.6, 0), 24, 6, 20, rot=(5, 0, 0), gem=(5, 7))
FEATHERS = 7
for q, k in SIDES:
    side = lambda x, w: (x, w) if k > 0 else (-x - w, w)

    def sheet(long, base):
        """The inner feathers of a wing, side by side: too many to count, but they can be seen to be many."""
        def at(p):
            z, x = p.Z - p.box['at'][2], abs(p.X)
            n = int(x // 5)
            u = x % 5
            end = long - 1.6 * (n % 2) - 2 * abs(p.noise(n, 2, 0, 1)) - abs(u - 2) * 1.2
            if p.face not in ('top', 'bottom', 'front') and z > long - 6 or p.face not in ('front',) and z > end: return None
            if p.face not in ('top', 'bottom'): return pick(NIGHT, base)
            if u < 1: return pick(NIGHT, .4)
            if z > end - 1.6: return pick(COLD, 1.2 + .7 * p.noise(n, z, 0, 2))
            if 2 <= u < 3: return pick(COLD, .5 + .4 * p.noise(n, z, 0, 4))
            return pick(NIGHT, base + (1.1 if int(z + (n % 3)) % 9 < 3 else 0) - (1 if p.face == 'bottom' else 0) + .4 * (int(z) % 2))
        return at
    a, b, c = side(-3, 33), side(-2, 38), side(-2, 20)
    over_ = plumes_(2.6, 4, 4, cold=.9)
    flat_ = lambda p: over_(p) if p.face not in ('top', 'bottom') else pick(COLD, 1.4 + p.noise(p.X, 0, p.Z, 3)) if (p.Z + (int(p.X) // 4 % 2) * 2) % 5 < 1 else pick(NIGHT, 2.6 + (p.Z % 5) * .3 - (abs(p.X) % 4 < 1) * .9 - (p.face == 'bottom') * .8)
    o.part(f'wing_{q}', 'body', (12.6 * k, -22, 1), (a[0], -2.4, -4, a[1], 5, 7, flat_), (a[0], -1.6, 1, a[1], 2, 13, flat_), (a[0], -.6, 4, a[1], 1, 34, sheet(34, 2.2)), rot=(0, 0, 0))
    o.part(f'fore_{q}', f'wing_{q}', (29 * k, 0, -.6), (b[0], -2, -3.4, b[1], 4, 6, flat_), (b[0], -1.4, 1, b[1], 2, 12, flat_), (b[0], -.4, 4, b[1], 1, 36, sheet(36, 2)))
    o.part(f'palm_{q}', f'fore_{q}', (35 * k, 0, -.6), (c[0], -1.6, -2.8, c[1], 3, 6, flat_), (c[0], -1, 1, c[1], 2, 11, flat_))
    for i in range(FEATHERS):
        # From the back edge of her hand round to the point of it.
        long = (38, 43, 48, 52, 54, 52, 46)[i]
        o.part(f'pinion_{i}_{q}', f'palm_{q}', ((1 + 2.7 * i) * k, .2 + .12 * i, 1 - .3 * i), (-4, -.4, 0, 8, 1, long, quillf(long, 8, 1.9), {'share': f'pinion_{i}'}), rot=(0, (4 + 13.4 * i) * k, 0))
    leg = (6 * k, -1, -1)
    o.part(f'leg_{q}', 'body', leg, (-4, -3, -4, 8, 12, 8, plumes_(2.6)), (-2.4, 7, -2.4, 4.8, 6, 4.8, plumes_(3, 3, 3)))
    o.part(f'foot_{q}', f'leg_{q}', (0, 12, 0), (-2.6, -1, -2.6, 5.2, 3, 5.2, horn(ASH, base=1.4)))
    for j, (x, z, y) in enumerate(((-2, -2, 24), (0, -2.6, 0), (2, -2, -24), (0, 2, 180))):
        o.part(f'toe_{j}_{q}', f'foot_{q}', (x, .4, z), (-1.2, -1, -7, 2.4, 2.4, 7.6, horn(ASH, along='z', base=1.6), {'share': 'toe'}), rot=(0, y, 0))
        o.part(f'claw_{j}_{q}', f'toe_{j}_{q}', (0, -.4, -6.6), (-.9, -.8, -5.4, 1.8, 2, 6, lambda p: pick(COLD, 1 + .55 * (p.Z - p.box['at'][2]) if p.Z > -4 else 4), {'share': 'claw'}), rot=(24, 0, 0))
# When she comes apart, this is what she comes apart into.
LOOSE = 20
for i in range(LOOSE):
    a = i * 2.4
    o.part(f'loose_{i}', None, (9 * sin(a), 24 - 14 - (i * 7) % 34, 9 * cos(a)), (-4, -.4, -13, 8, 1, 26, quillf(26, 8, 2.6), {'share': 'loose'}), rot=(0, math.degrees(a), 0))


def S(body=(0, 0, 0), by=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), wing=(0, 0, 0), fore=(0, 0, 0), palm=(0, 0, 0), fold=0, fan=1, legs=0, feet=0, grip=0, tail=0, spread=1, lid=0, slip=(0, 0, 0), up=(0, 0, 0), float_=0, uneven=0, gone=0, loose=0, bits=(0, 0)):
    """wing, fore, palm: as her left ones turn. fold: 0 for open, 1 for folded at her side. fan: how far the long feathers are spread. legs: 0 hanging, 90 back. lid: 1 for shut.
    up: where the crown is, once it has left her. loose: how far she's come apart, and bits: how far the feathers have flown and turned."""
    p = {'body': {'r': body, 'p': by}, 'neck': neck, 'head': head, 'crown': {'r': slip, 'p': up}}
    whole = max(.01, 1 - gone)
    if gone: p['crown'] = {'r': slip, 'p': tuple(v / whole for v in up), 's': (1 / whole,) * 3}
    mix = lambda a, b: a + (b - a) * fold
    for q, k in SIDES:
        x, y, z = wing
        small = {}
        p[f'wing_{q}'] = {'r': (mix(x, 0), mix(y, 0) * k, mix(z + uneven * k, 86) * k), 's': (1, 1, mix(1, .5))}
        p[f'fore_{q}'] = {'r': (mix(fore[0], -5), mix(fore[1], -14) * k, mix(fore[2], 0) * k), 'p': (-25 * fold * k, 1.6 * fold, 0)}
        p[f'palm_{q}'] = {'r': (mix(palm[0], -4), mix(palm[1], -10) * k, mix(palm[2], 0) * k), 'p': (-31 * fold * k, 1.4 * fold, 0)}
        for i in range(FEATHERS): p[f'pinion_{i}_{q}'] = {'r': (0, (13.4 * i * (fan - 1) - (5 * i + 0) * fold * 0) * k, 0), 's': (1, 1, mix(1, .6))}
        p[f'leg_{q}'] = {'r': (legs - body[0], 0, 0)} | small
        p[f'foot_{q}'] = (feet, 0, 0)
        for j in range(4): p[f'toe_{j}_{q}'], p[f'claw_{j}_{q}'] = (grip * .5, 0, 0), (grip, 0, 0)
        p[f'lid_{q}'] = {'s': (1, .3 + .7 * lid, 1)}
        p[f'lock_{q}'] = (-(body[0] + neck[0] + head[0]) * .7 + float_, 0, 0)
        p[f'lock_b_{q}'] = (-(body[0] + neck[0] + head[0]) * .2 + float_ * 1.3, 0, 0)
    for i in range(5): p[f'tail_{i}'] = {'r': (tail, (i - 2) * 11 * (spread - 1), 0)}
    out, spun = bits
    for i in range(LOOSE):
        a, u = i * 2.4, .7 + .3 * sin(i * 5.1)
        p[f'loose_{i}'] = {'r': (spun * 40 * sin(i * 1.7) * u, spun * 150 * cos(i * 2.9), spun * 46 * cos(i * 1.3)), 'p': (out * 46 * sin(a) * u, out * (26 * sin(i * 3.7) + 8) - spun * spun * 7 * u, out * 46 * cos(a) * u), 's': (max(.01, loose),) * 3}
    if gone: p['body']['s'] = (whole,) * 3
    return p


def go(name, seconds, keys, step=.12, **more):
    o.move(name, seconds, smooth(between(S, keys, step)), **more)


o.thin = .2
SITS = dict(fold=1, grip=22)
look = lambda y, z=0, x=0, **more: dict(SITS, head=(x, y, z), **more)
go('PERCH', 8, [(0, SITS), (1.4, look(0)), (1.75, look(64)), (2.8, look(66)), (2.9, look(66, lid=1)), (3.0, look(66)), (3.4, look(66, 26, 6)), (4.2, look(66, 27, 6)), (4.8, look(-92, 0)), (5.9, look(-94, 0)), (6.0, look(-94, 0, lid=1)), (6.12, look(-94, 0)), (6.7, look(0, -9)), (7.4, look(0, -9)), (8, SITS)], loop=True)
AIR = dict(body=(66, 0, 0), by=(0, 30, 0), neck=(-22, 0, 0), head=(-40, 0, 0), wing=(-66, 0, 0), legs=100, feet=-30, grip=30, tail=44, spread=1.5, float_=20)


def beats(t):
    a = tau * t
    # The arm goes first, and the rest of it follows.
    return dict(AIR, by=(0, 30 - 5 * sin(a), 0), wing=(-66, 0, -8 - 34 * cos(a)), fore=(0, -8 + 10 * cos(a), -6 + 26 * sin(a)), palm=(0, -6, -4 + 30 * sin(a - .5)), fan=1 + .1 * cos(a), body=(66 - 3 * sin(a), 0, 0), head=(-40 + 3 * sin(a), 0, 0), tail=44 + 7 * sin(a - .8), float_=20 + 6 * sin(a - 1))


go('FLY', 2.8, [(2.8 * i / 16, beats(i / 16)) for i in range(17)], loop=True)
GL = lambda a: dict(AIR, wing=(-66, 0, -5 + 1.6 * sin(a)), fore=(0, -6, -2 + 2 * sin(a - .7)), palm=(0, -4, -6 + 3 * sin(a - 1.2)), uneven=3 * sin(a), body=(66, 0, 3 * sin(a)), fan=1.08, tail=44)
go('GLIDE', 4, [(4 * i / 12, GL(tau * i / 12)) for i in range(13)], loop=True)
HITS = dict(body=(50, 0, 0), by=(0, 2, -4), neck=(10, 0, 0), head=(-46, 0, 0), wing=(-20, 30, -34), fore=(0, 10, 8), palm=(0, 10, 16), legs=-16, feet=6, grip=8, tail=56, spread=1.6, float_=10)
LOW = lambda a: dict(body=(74 + 1.6 * sin(a), 0, 0), by=(0, -1, 6), neck=(14, 0, 0), head=(-66 + 3 * sin(a - .6), 0, 6 * sin(a)), wing=(-60, 34, 6 + 2 * sin(a)), fore=(0, -30, 6), palm=(0, -24, 4), fan=.6, legs=-12, feet=0, grip=20, tail=30, float_=4 * sin(a))
go('STOOP', 2.6, [(0, AIR), (.35, dict(AIR, by=(0, 40, 6), wing=(-60, -14, -34), fore=(0, -16, -10), palm=(0, -20, -6), body=(48, 0, 0), head=(-20, 0, 0))), (.6, dict(AIR, body=(84, 0, 0), by=(0, 34, 4), wing=(-70, -46, 10), fore=(0, -44, 0), palm=(0, -36, 0), fan=.5, head=(-58, 0, 0), legs=80)), (.95, dict(body=(20, 0, 0), by=(0, 18, 0), neck=(8, 0, 0), head=(-26, 0, 0), wing=(-20, 24, -48), fore=(0, 6, -14), palm=(0, 8, -10), legs=-52, feet=-30, grip=-20, tail=30, spread=1.6, float_=24)), (1.12, dict(body=(8, 0, 0), by=(0, 6, 0), neck=(8, 0, 0), head=(-16, 0, 0), wing=(-10, 30, -52), fore=(0, 10, -16), palm=(0, 10, -14), legs=-58, feet=-26, grip=-24, tail=20, spread=1.7, float_=26)),
     (1.22, HITS), (1.4, dict(HITS, by=(0, -2, 0), body=(62, 0, 0), wing=(-44, 34, -20), grip=34)), (1.9, dict(LOW(0), by=(0, 0, 4), body=(70, 0, 0))), (2.6, LOW(0))], ends=True)
go('LOW', 3.2, [(3.2 * i / 8, LOW(tau * i / 8)) for i in range(9)], loop=True)
RISES = dict(body=(-14, 0, 0), by=(0, 3, 4), neck=(10, 0, 0), head=(4, 0, 0), wing=(-24, -16, -44), fore=(0, -8, -20), palm=(0, -10, -20), legs=0, grip=30, tail=-20, spread=1.6, float_=-6)
go('WINGS', 2.6, [(0, SITS), (.45, dict(RISES, fold=.35, wing=(-10, 0, 0))), (.95, RISES), (1.15, dict(RISES, body=(-18, 0, 0), wing=(-22, -20, -50), fore=(0, -10, -26), palm=(0, -14, -28))), (1.3, dict(body=(20, 0, 0), by=(0, -1, -4), neck=(6, 0, 0), head=(-20, 0, 0), wing=(-50, 44, 14), fore=(0, 24, 0), palm=(0, 10, -20), legs=0, grip=30, tail=24, spread=1.8, float_=30)), (1.45, dict(body=(24, 0, 0), by=(0, -2, -4), neck=(6, 0, 0), head=(-22, 0, 0), wing=(-60, 60, 30), fore=(0, 30, 10), palm=(0, 26, 14), legs=0, grip=30, tail=26, spread=1.7, float_=20)), (1.9, dict(body=(8, 0, 0), head=(-6, 0, 0), wing=(-40, 20, 40), fold=.5, legs=0, grip=26, tail=8)), (2.6, SITS)])


def shut_(a):
    """Her wings come round in front of her until their ends cross, and the feathers hang down to the ground."""
    return dict(body=(14, 0, 0), by=(0, 2, 0), neck=(10, 0, 0), head=(-6 + 2 * sin(a), 0, 0), wing=(-80, 30 + 2 * sin(a), -8), fore=(0, 0, 50), palm=(0, 0, 44 + 3 * sin(a)), fan=.75, legs=0, grip=30, tail=10, spread=1.4, float_=3 * sin(a))


go('MANTLE', 3.6, [(0, SITS), (.4, dict(RISES, fold=.4, wing=(-20, 0, 0))), (.85, dict(RISES, wing=(-50, -6, -30), fore=(0, 0, -10), palm=(0, 0, -12))), (1.3, dict(shut_(0), wing=(-70, 12, -18), fore=(0, 0, 16), palm=(0, 0, 6))), (1.65, shut_(0)), (2.1, shut_(1.5)), (2.6, shut_(3)), (2.9, dict(shut_(3), wing=(-60, 10, -16), fore=(0, 0, 12), palm=(0, 0, 4))), (3.2, dict(SITS, fold=.5, wing=(-40, 0, 20))), (3.6, SITS)])
# Right round, at one speed, and nothing else of her moves.
o.move('TURN', 10, [(10 * i / 8, {**S(**SITS), 'head': (0, 45 * i, 0)}) for i in range(9)], loop=True)
o.moves[-1] = (*o.moves[-1][:3], {k: ([(*v, 'LINEAR') for v in ks] if k == ('head', 'r') else ks) for k, ks in o.moves[-1][3].items()})
BOB = lambda n: [(.1 + .36 * n, dict(SITS, by=(0, 2, 0), neck=(-8, 0, 0), head=(6, 0, 0))), (.28 + .36 * n, dict(SITS, by=(0, -3, 0), body=(5, 0, 0), neck=(12, 0, 0), head=(-14, 0, 0), float_=8))]
go('PELLET', 2.2, [(0, SITS)] + BOB(0) + BOB(1) + BOB(2) + [(1.12, dict(SITS, body=(-6, 0, 0), neck=(-14, 0, 0), head=(-10, 0, 0), lid=1)), (1.22, dict(SITS, body=(16, 0, 0), by=(0, -2, 0), neck=(26, 0, 0), head=(4, 0, 0), lid=1, float_=26)), (1.5, dict(SITS, body=(12, 0, 0), neck=(20, 0, 0), head=(-6, 0, 0))), (2.2, SITS)], step=.09)
EAR = lambda y, z: dict(LOW(0), fold=.7, wing=(-40, 0, 40), body=(78, 0, 0), head=(-66, -z, y))
go('LISTEN', 5, [(0, SITS), (.6, dict(EAR(0, 0), body=(50, 0, 0))), (1.0, EAR(0, 0)), (1.5, EAR(24, 34)), (2.3, EAR(26, 36)), (2.7, EAR(-24, -34)), (3.5, EAR(-26, -36)), (3.9, EAR(0, 10)), (4.3, EAR(0, 10)), (5, SITS)])
NEAR = lambda z, lid=0: dict(LOW(0), fold=.7, wing=(-40, 0, 40), body=(72, 0, 0), neck=(8, 0, 0), head=(-76, z, 0), slip=(0, 0, 0), lid=lid)
go('STARE', 3.6, [(0, SITS), (.7, NEAR(0)), (1.0, NEAR(0)), (1.08, NEAR(0, 1)), (1.18, NEAR(2)), (2.1, NEAR(172)), (2.55, NEAR(180)), (2.63, NEAR(180, 1)), (2.72, NEAR(180)), (3.0, dict(NEAR(120), body=(60, 0, 0))), (3.6, SITS)])
FALLS = dict(body=(30, 0, 0), neck=(20, 0, 0), head=(-10, 0, 0), fold=.4, wing=(-40, 10, 30), grip=30)
go('DEATH', 7, [(0, LOW(0)), (.3, dict(body=(-10, 0, 0), by=(0, 4, 4), neck=(-20, 0, 0), head=(-26, 0, 10), wing=(-30, 0, -40), fore=(0, 0, -10), palm=(0, 0, -10), grip=0, slip=(-6, 0, 6), lid=0)), (.9, dict(body=(-6, 0, 0), by=(0, 2, 4), neck=(-14, 0, 0), head=(-18, 0, -8), wing=(-34, 0, -30), fore=(0, 0, 0), palm=(0, 0, 0), slip=(-6, 0, 6), loose=.01)),
     (1.6, dict(FALLS, loose=.5, bits=(.2, .1))), (2.3, dict(FALLS, body=(38, 0, 0), by=(0, -2, 0), head=(-4, 0, 12), loose=.9, bits=(.45, .35), gone=.12, lid=.5)), (3.2, dict(FALLS, body=(42, 0, 0), by=(0, -3, 0), head=(0, 0, 14), loose=1, bits=(.8, .8), gone=.55, up=(0, 4, 0), lid=1)), (4.0, dict(FALLS, body=(20, 0, 0), by=(0, -3, 0), head=(0, 0, 0), neck=(0, 0, 0), loose=1, bits=(1, 1.25), gone=.98, up=(0, 16, 0), slip=(-20, 0, -10), lid=1)),
     (5.4, dict(FALLS, body=(20, 0, 0), by=(0, -3, 0), head=(0, 0, 0), neck=(0, 0, 0), loose=.7, bits=(1.14, 1.9), gone=.99, up=(0, 16, 0), slip=(-26, 0, -14), lid=1)), (6.3, dict(FALLS, body=(20, 0, 0), by=(0, -3, 0), head=(0, 0, 0), neck=(0, 0, 0), loose=.2, bits=(1.2, 2.3), gone=.99, up=(0, 9, 0), slip=(-26, 0, -14), lid=1)), (7, dict(FALLS, body=(20, 0, 0), by=(0, -3, 0), head=(0, 0, 0), neck=(0, 0, 0), loose=.01, bits=(1.2, 2.5), gone=.99, up=(0, 0, 0), slip=(-26, 0, -14), lid=1))], ends=True)
MADE.append(o)
