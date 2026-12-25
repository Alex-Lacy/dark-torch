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
