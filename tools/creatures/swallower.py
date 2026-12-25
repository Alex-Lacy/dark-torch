"""The Swallower: a giant the colour of lead, who sits against the wall of his tower with his mouth open down to his chest. He ate five children and
a stone. Drawn at a third of his size; twelve blocks tall sitting down, and fourteen when he stoops.

His belly is a part of its own, so that the fight can fill it. Places are given in blocks from the middle of where he sits (left, up, forward)."""
import math

from limbs import Limbs, smooth
from sculpt import *

LEAD = hexes('17191d 292d33 40464e 59616a 747d85 929a9f b0b6b6')
THIN = hexes('4a4a50 6b6a6e 8c898a aaa6a2 c6c0b8 dcd6cc')
GRIME = hexes('101215 1c1f24 2c3036 3f444b')
HAIR = hexes('2a2c30 4a4d50 70736f 989a92 bfc0b4 dedfd2')
BLACK = hexes('0a090c 15131a 221f29 332f3b 47424f')
GULLET = hexes('060406 120a0e 24121a 3c1c26 5a2c36')
TOOTH = hexes('4a463e 787262 a49c86 c8c0a8 e4dec8')
BRONZE = hexes('1c2620 2e4438 4a6a58 7a7448 a89858 d0c080')
ROPE = hexes('2c2418 4a3e2a 6c5c40 8c7a58')
B = 16 / 3



def hide(base, sag=6):
    """Lead that has been beaten out and hangs: light where it's stretched over something, dark where it gathers, with a crease here and there."""
    def at(p):
        t = base + p.light * .8 + .45 * p.noise(p.X, p.Y, p.Z, 6) + .25 * p.r.random()
        if p.face not in ('top', 'bottom'):
            t += .8 - 1.7 * p.y / max(1, p.h - 1) + (.5 if p.y == 0 else 0)
            crease = (p.Y + round(1.6 * p.noise(p.X, p.Y * .3, p.Z, 5))) % sag
            if p.h > 9 and crease == 0: t -= .9
            if p.h > 9 and crease == 1: t += .45
        return pick(LEAD, t)
    return at


lead, dark, old = hide(3.7), hide(2.6), hide(4.4)
grimy = skin(GRIME, base=2.6, rough=.8)
lank = fur(HAIR, base=2.6, shag=1.6, ragged=5)
strands = fur(HAIR, base=3, shag=1.8, ragged=9)
bronze = metal(BRONZE, stain=hexes('2e4438 4a6a58'))
NAIL = flat((44, 42, 44))


def folds(p):
    """Skin that has been filled and let down again a great many times."""
    t = 3 + p.light + .7 * p.noise(p.X, p.Y, p.Z, 5) + (.9 if p.Y % 5 == 0 else -.9 if p.Y % 5 == 4 else 0)
    return pick(LEAD, t)


def tight(p):
    """And skin that's full: thin enough for what's under it to show, with silver where it has torn before."""
    up = p.light if p.face in ('top', 'bottom') else 0
    n = p.noise(p.X, p.Y * .35, p.Z, 3)
    if abs(n) < .06 and p.face != 'top': return THIN[4]
    if abs(p.noise(p.X, p.Y, p.Z, 7)) < .035: return (74, 70, 88)
    middle = 1 - abs(p.y - p.h * .5) / (p.h * .5) if p.face not in ('top', 'bottom') else .2
    return pick(THIN, .7 + 2 * middle + .8 * n + up * .6)


def throat(p):
    ring = (p.Z + p.Y) % 4
    return pick(GULLET, 1.4 + (1.2 if ring == 0 else -.6 if ring == 3 else 0) + .7 * p.noise(p.X, p.Y, p.Z, 3))


def tooth(p):
    return pick(TOOTH, 2.6 - 1.8 * (p.y / max(1, p.h - 1) if p.h > 1 else 0) + .7 * p.noise(p.X, p.Y, p.Z, 2) + p.light * .5)


low_tooth = lambda p: pick(TOOTH, 1 + 1.8 * (p.y / max(1, p.h - 1) if p.h > 1 else 0) * -1 + 1.6 + .7 * p.noise(p.X, p.Y, p.Z, 2) + p.light * .5)

s = Sculpt('Swallower', 'binah/swallower', seed=46, note='A lead-grey giant with a mouth down to his chest.')
s.part('body', None, (0, 10, 7), (-15, -8, -9, 30, 15, 20, dark), (-16, -9, -10, 32, 8, 22, cloth(BLACK, folds=1.6)))
for i, (x, z, w, a, b_) in enumerate(((0, -10, 24, -16, 0), (-16, 0, 20, 0, -14), (16, 0, 20, 0, 14))):
    c = cloth(BLACK, folds=1.6, torn=6)
    s.part(f'rag_{i}', 'body', (x, -3, z), (-w / 2, 0, -.5, w, 16, 1, c) if z else (-.5, 0, -w / 2, 1, 14, w, c), rot=(a, 0, -b_))
# A bell-rope for a belt, and on it what five bells once hung from.
s.part('belly', 'body', (0, -6, 1), (-16, -30, -11, 32, 32, 23, folds), (-17, -3, -13, 34, 3, 27, scales(ROPE, 3, 3, base=2, gloss=1)))
for i in range(5):
    s.part(f'yoke_{i}', 'belly', ((i - 2) * 6.6, -1, -13), (-2, 0, -1.5, 4, 2, 2, bronze), (-2, 2, -1, 1, 3, 1, bronze), (1, 2, -1, 1, 3, 1, bronze), (-1, 4, -1, 2, 1, 1, bronze), rot=(4, 0, 6 * (i % 2) - 3))
s.part('paunch', 'belly', (0, -13, -7), (-14, -12, -12, 28, 25, 16, tight), (-11, -14, -9, 22, 29, 13, tight), (-9, -9, -14, 18, 19, 4, tight), (-1, 5, -14.6, 2, 2, 1, flat(THIN[0])))
# Somebody's hands, from the inside.
HAND = ['.h.h.h..', '.h.h.h.h', '.h.h.h.h', '.hhhhh.h', 'h.hhhhhh', '.hhhhhh.', '..hhhh..', '..hhh...']
s.part('hands', 'paunch', (0, 0, -14.7), (-9, -9, -.5, 18, 19, 1, lambda p: None))
for x, y, flip in ((0, 1, 0), (10, 6, 1), (2, 11, 1)):
    s.paint('hands', 0, 'front', x, y, [r[::-1] if flip else r for r in HAND], {'h': THIN[5]})
s.part('chest', 'belly', (0, -28, 1), (-21, -16, -11, 42, 19, 24, lead), (-19, -5, -13, 17, 9, 5, old), (2, -5, -13, 17, 9, 5, old), (-24, -17, -7, 48, 9, 18, dark), (-13, -21, -4, 26, 7, 16, dark), (-16, -23, 2, 32, 9, 11, lead))
s.part('neck', 'chest', (0, -11, -6), (-11, -9, -9, 22, 16, 15, dark))


def face(p):
    """Old, and heavy, and tired of it."""
    t = 4 + p.light * .7 + .5 * p.noise(p.X, p.Y, p.Z, 4)
    if p.face == 'front':
        if p.y in (3, 5) and 5 < p.x < 21: t -= 1.2
        if 7 < p.y < 14 and (3 <= p.x <= 10 or 15 <= p.x <= 22): t -= 2
    return pick(LEAD, t)


s.part('head', 'neck', (0, -5, -7), (-13, -17, -13, 26, 17, 21, face), (-14, -12, -14.5, 28, 3, 5, old), (-3, -10, -17, 6, 7, 5, old), (-4.5, -5, -17, 9, 4, 5, old), (-16, -10, -3, 3, 8, 5, dark), (13, -10, -3, 3, 8, 5, dark),
       (-12, -1, -12, 24, 3, 18, throat), (-14, -18.5, -9, 28, 4, 18, lank), (-14.5, -15, -4, 29, 14, 13, lank))
s.paint('head', 0, 'front', 0, 0, ['.' * 26] * 9 + ['...kkkkkkk......kkkkkkk...', '...kwwppwk......kwppwwk...', '...kwwppwk......kwppwwk...', '....kkkkk........kkkkk....', '....bbbbb........bbbbb....'], {'k': LEAD[0], 'w': (214, 206, 170), 'p': (26, 22, 30), 'b': LEAD[1]})
for side, k in (('left', 1), ('right', -1)):
    s.part(f'lock_{side}', 'head', (12 * k, -9, 0), (-3, 0, -5, 5, 26, 12, strands), rot=(0, 0, -5 * k))
    s.part(f'cheek_{side}', 'head', (10 * k, -2, -7), (-4, -5, -6, 8, 11, 12, old))
for i in range(7):
    s.part(f'upper_{i}', 'head', ((i - 3) * 3.5, 1, -11 + .5 * abs(i - 3)), (-1.5, 0, -1.5, 3, 5 if i % 3 else 6, 3, tooth), rot=(0, 0, (i * 37 % 11) - 5))
# What hangs at the back of it is a bell, and it's cracked.
s.part('bell', 'head', (0, 1, 0), (-1, 0, -1, 2, 3, 2, flat(ROPE[1])), (-3, 2, -3, 6, 5, 6, bronze), (-4, 6, -4, 8, 2, 8, bronze), (-1, 8, -1, 2, 2, 2, flat(GULLET[0])))
s.part('jaw', 'head', (0, 0, 3), (-13, 0, -17, 26, 9, 19, lead), (-11.5, -1.2, -15, 23, 2, 16, throat), (-13.5, 5, -18, 27, 7, 9, lank), (-5, -2.4, -13, 10, 2, 13, skin(hexes('2a1a20 44282e 603a40 7a5052'), base=2)))
for i in range(6):
    s.part(f'lower_{i}', 'jaw', ((i - 2.5) * 3.8, .5, -15), (-1.5, -5 + i % 2, -1, 3, 6, 3, low_tooth), rot=(0, 0, (i * 53 % 13) - 6))
s.part('beard', 'jaw', (0, 9, -13), (-13, 0, -4, 9, 22, 6, strands), (4, 0, -4, 9, 22, 6, strands), (-12, 0, -5, 6, 28, 5, strands), (6, 0, -5, 6, 28, 5, strands), (-5, 0, -4, 10, 11, 4, strands))
# From his palate down behind his tongue: what's seen in him when it opens.
s.part('gorge', 'neck', (0, -4, -8), (-11, 0, -2, 22, 20, 8, throat))
for side, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{side}', 'chest', (24 * k, -11, 1), (-8, -6, -8, 16, 15, 16, lead), (-6.5, 6, -6.5, 13, 22, 13, lead), (-7 if k < 0 else 2, 9, -5, 5, 14, 10, folds))
    s.part(f'fore_{side}', f'arm_{side}', (0, 27, 0), (-6.5, -5, -6.5, 13, 11, 13, dark), (-6, 4, -6, 12, 22, 12, lead), (-6.5, 21, -6.5, 13, 4, 13, bronze))
    s.part(f'hand_{side}', f'fore_{side}', (0, 26, 0), (-3, -1, -7, 6, 13, 14, old))
    for i in range(4):
        z = -5.4 + 3.6 * i
        s.part(f'finger_{side}_{i}', f'hand_{side}', (0, 11, z), (-2, 0, -1.6, 4, 7 + (i in (1, 2)), 3, old))
        s.part(f'tip_{side}_{i}', f'finger_{side}_{i}', (0, 7 + (i in (1, 2)), 0), (-1.8, -.5, -1.5, 3.6, 7, 3, lead), (1 if k < 0 else -2.2, 3.4, -1, 1.2, 3.4, 2, NAIL))
    s.part(f'thumb_{side}', f'hand_{side}', (0, 3, -7), (-2, 0, -2, 4, 9, 4, old), rot=(-44, 0, 0))
    s.part(f'thigh_{side}', 'body', (9 * k, 0, 0), (-7.5, -5, -7.5, 15, 23, 15, lead))
    s.part(f'shin_{side}', f'thigh_{side}', (0, 16, 0), (-6.5, -5, -6.5, 13, 11, 13, dark), (-5.5, 3, -5.5, 11, 13, 11, lead))
    s.part(f'foot_{side}', f'shin_{side}', (0, 14, 0), (-6, -1, -13, 12, 5, 19, grimy), *((-6 + 2.5 * i, 0, -16, 2, 4, 4, grimy) for i in range(5)))

R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', 27, 26, (1, -.5, -.4), False), 'right': ('arm_right', 'fore_right', 'hand_right', 27, 26, (-1, -.5, -.4), False),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 16, 14, (.7, 1, .4), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 16, 14, (-.7, 1, .4), True),
}, dict(left=(0, 0, 0), right=(0, 0, 0), leg_left=(0, 0, 0), leg_right=(0, 0, 0)))
H = lambda x, y, z, *turned, **k: {'to': (x * B, y * B, z * B), 'turn': (*turned, 0, 0, 0)[:3], **k}

# Sitting: his back to the wall, his knees apart, his hands on them, and his head hung out in front of him.
SIT = dict(leg_left=H(4.2, .75, 4.6, 0, -24, 0), leg_right=H(-4.2, .75, 4.6, 0, 24, 0), left=H(3.7, 3.9, 4.8, -74, -12, 0), right=H(-3.7, 3.9, 4.8, -74, 12, 0), body=dict(r=(-4, 0, 0)), belly=(10, 0, 0), chest=(22, 0, 0), neck=(4, 0, 0), head=(-26, 0, 0), jaw=52)
# And stooping, under a bell that hangs too low for him.
UP = dict(leg_left=H(2.6, .75, .6, 0, -20, 0), leg_right=H(-2.6, .75, -1, 0, 20, 0), left=H(5, 2.6, 5, -10, 0, 0), right=H(-5, 2.6, 5, -10, 0, 0), body=dict(r=(14, 0, 0), p=(0, 13, 0)), belly=(24, 0, 0), chest=(26, 0, 0), neck=(-10, 0, 0), head=(-44, 0, 0), jaw=50)


def P(curl=(18, 18), spread=0, thumbs=0, cheeks=0, swing=0, bell=0, full=0, base=SIT, **k):
    """curl: how far the fingers of each hand are shut, left and right, or five numbers for each finger and the thumb. cheeks: how full. swing: his beard and hair."""
    k = {**base, **k}
    jaw = k.pop('jaw')
    p = R.pose(**k)
    p['jaw'] = (jaw, 0, 0)
    for side, sgn, c in (('left', 1, curl[0]), ('right', -1, curl[1])):
        c = c if isinstance(c, (tuple, list)) else [c] * 5
        for i in range(4):
            # The palm faces inward, so they shut towards the middle.
            p[f'finger_{side}_{i}'] = (spread * (i - 1.5), 0, c[i] * sgn)
            p[f'tip_{side}_{i}'] = (0, 0, c[i] * 1.1 * sgn)
        p[f'thumb_{side}'] = (thumbs, 0, c[4] * sgn)
        p[f'cheek_{side}'] = {'r': (0, 0, 0), 's': (1 + .5 * cheeks, 1 + .3 * cheeks, 1 + .25 * cheeks)}
        p[f'lock_{side}'] = (-swing, 0, 0)
    # A beard hangs, whatever the jaw does.
    turned = sum((v.get('r', (0, 0, 0)) if isinstance(v, dict) else v)[0] for v in (p.get(n, (0, 0, 0)) for n in ('body', 'belly', 'chest', 'neck', 'head')))
    p['beard'] = (max(-70, min(30, -(turned + jaw) * .75 - swing)), 0, 0)
    p['bell'] = (bell, 0, bell * .5)
    p['paunch'] = {'r': (0, 0, 0), 's': (1 + .05 * full, 1 + .03 * full, 1 + .07 * full)}
    for i in range(5): p[f'yoke_{i}'] = (swing * .6, 0, bell * .3)
    # What hangs in front of him lies over whatever he does with his knees.
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


def chewing(base, n=9, seconds=4):
    out = []
    for i in range(n):
        a = i * 2 * math.pi / (n - 1)
        c, d = math.cos(a), math.sin(a)
        ch = base['chest'][0], base['belly'][0]
        out.append((i * seconds / (n - 1), dict(base=base, jaw=base['jaw'] - 12 + 7 * math.cos(2 * a), chest=(ch[0] - 1.5 * d, 0, 1.5 * c), belly=(ch[1] + 1.5 * d, 0, 0), head=(base['head'][0] + 2 * c, 8 * d, 3 * d), swing=3 * d, bell=8 * c, full=.5 * d, curl=(18 + 8 * d, 18 - 8 * d))))
    return out


go('SITS', 4, chewing(SIT), loop=True)
go('STOOPS', 4, chewing(UP), loop=True)
SLEEPS = {**SIT, 'chest': (38, 0, 0), 'neck': (16, 0, 0), 'head': (4, 0, 6), 'jaw': 26, 'left': H(3.4, 3.6, 4.4, -80, -12, 0), 'right': H(-3.4, 3.6, 4.4, -80, 12, 0)}
go('SLEEPS', 6, [(i * .75, dict(base=SLEEPS, chest=(38 - 3 * math.sin(i * math.pi / 4), 0, 0), jaw=26 + 7 * math.sin(i * math.pi / 4), full=1.2 * math.sin(i * math.pi / 4), swing=2 * math.sin(i * math.pi / 4 + 1))) for i in range(9)], loop=True)
go('WAKES', 3.4, [(0, dict(base=SLEEPS)), (.5, dict(base=SLEEPS, jaw=8, head=(2, 0, -2))), (1.1, dict(chest=(20, 0, 0), head=(-20, 20, 0), jaw=6)), (1.6, dict(chest=(18, 0, 0), head=(-22, -22, 0), jaw=8)), (2.2, dict(chest=(4, 0, 0), neck=(-6, 0, 0), head=(-34, 0, 0), jaw=66, swing=-14, bell=30)), (2.7, dict(chest=(6, 0, 0), neck=(-4, 0, 0), head=(-32, 0, 3), jaw=70, swing=10, bell=-26)), (3.4, {})])


def heaves(name, base):
    """His fist to his chest and his cheeks full, and then up goes a knuckle to the bell over his head. At 1.7 it's a hand short of it and may stay so
    till 3.8; it strikes at 4; and from then on something comes up every 0.6 seconds."""
    up = 1 if base is UP else 0
    top = H(-.8, 14.2 if up else 13.8, 2 if up else 1.2, 170, 0, 0, pole=(-1, -.1, 0))
    near = {**top, 'to': (top['to'][0] - 3, top['to'][1] - 8, top['to'][2])}
    ch, he = base['chest'][0], base['head'][0]
    fist = H(-1.2, 6.9 + 1.4 * up, 4.4 + 2.2 * up, 60, 70, 0, pole=(-1, -.4, .5))
    full = lambda to, c, h, sway=0, cheeks=1.2, jaw=1, **k: dict(base=base, right=to, curl=(40, 80), chest=(ch + c, sway, sway), head=(he + h, 0, sway), jaw=jaw, cheeks=cheeks, **k)
    k = [(0, dict(base=base)), (.4, full(fist, 4, 8, cheeks=.4, jaw=6)), (.7, full(fist, 10, 14, 2, .8, full=1)), (.95, full(fist, 5, 10, -2, 1)), (1.2, full(fist, 11, 16, 2, 1.3, full=1.6)), (1.7, full(near, -6, 4, -6, 1.4, full=2)),
         *((1.7 + .35 * i, full({**near, 'to': (near['to'][0], near['to'][1] + (-1) ** i, near['to'][2])}, -7, 4 + 2 * (-1) ** i, -6, 1.4 + .15 * (-1) ** i, full=2 + .5 * (-1) ** i)) for i in range(1, 6)), (3.8, full(near, -7, 4, -6, 1.6, full=2.4)),
         (3.92, full({**near, 'to': (near['to'][0], near['to'][1] - 6, near['to'][2])}, -5, 6, -6, 1.7, full=2.4)), (4, full(top, -10, -2, -4, 1.6, bell=24, full=2))]
    for i in range(9):
        at, n = 4.08 + .6 * i, max(-3, 1 - i)
        to = top if i == 0 else fist
        k += [(at, full(to, -6, -8, 0, 0, 76, full=n, swing=-16, bell=34)), (at + .16, full(to if i == 0 else fist, 0, -2, 0, 0, 58, full=n + .6, swing=8, bell=-22)), (at + .4, full(fist, 11, 14, 2 * (-1) ** i, 1.2, 10, full=n + .8, swing=6, bell=8))]
    go(name, 9.6, k + [(9.6, dict(base=base))])


heaves('HEAVE_SIT', SIT)
heaves('HEAVE_STOOP', UP)

# He rears back, and then all of the front of him comes down, with his lip on the floor.
FLOOR = dict(body=dict(r=(26, 0, 0), p=(0, 2, 6)), belly=(40, 0, 0), chest=(34, 0, 0), neck=(18, 0, 0), left=H(5.4, .8, 6.6, -70, 0, 0), right=H(-5.4, .8, 6.6, -70, 0, 0))
go('DEVOUR_SIT', 3.4, [(0, {}), (.5, dict(chest=(6, 0, 0), belly=(2, 0, 0), neck=(-8, 0, 0), head=(-24, 0, 0), jaw=20, swing=-6)), (1.2, dict(chest=(-8, 0, 0), belly=(-4, 0, 0), neck=(-16, 0, 0), head=(-26, 0, 0), jaw=58, left=H(5.2, 6, 3.4, -60, 0, 0), right=H(-5.2, 6, 3.4, -60, 0, 0), curl=(30, 30), full=1, bell=10)), (1.7, dict(chest=(-12, 0, 0), belly=(-6, 0, 0), neck=(-18, 0, 0), head=(-24, 0, 0), jaw=78, left=H(5.6, 7, 3, -60, 0, 0), right=H(-5.6, 7, 3, -60, 0, 0), curl=(40, 40), full=1.6, bell=-16)),
                       (1.98, dict(**FLOOR, head=(-62, 0, 0), jaw=84, swing=-20, bell=30, curl=(4, 4))), (2.12, dict(**FLOOR, head=(-50, 0, 0), jaw=6, swing=10, curl=(4, 4), cheeks=.4)), (2.4, dict(**FLOOR, head=(-54, 0, 4), jaw=4, curl=(10, 10), cheeks=1.1)), (2.8, dict(chest=(10, 0, 0), neck=(-10, 0, 0), head=(-46, 0, 0), jaw=2, cheeks=.9, full=-.6)), (3.1, dict(chest=(12, 0, 0), neck=(-8, 0, 0), head=(-36, 0, 0), jaw=10, cheeks=.1, full=2)), (3.4, {})])
LOWER_ = dict(body=dict(r=(40, 0, 0), p=(0, 4, 6)), belly=(38, 0, 0), chest=(30, 0, 0), neck=(16, 0, 0), left=H(5.4, .8, 6.6, -70, 0, 0), right=H(-5.4, .8, 6.6, -70, 0, 0))
go('DEVOUR_STOOP', 3.4, [(0, dict(base=UP)), (.5, dict(base=UP, chest=(12, 0, 0), belly=(12, 0, 0), jaw=20)), (1.2, dict(base=UP, chest=(-2, 0, 0), belly=(4, 0, 0), neck=(-14, 0, 0), head=(-34, 0, 0), jaw=58, left=H(5.6, 6, 5, -60, 0, 0), right=H(-5.6, 6, 5, -60, 0, 0), curl=(30, 30), full=1)), (1.7, dict(base=UP, chest=(-6, 0, 0), belly=(2, 0, 0), neck=(-16, 0, 0), head=(-32, 0, 0), jaw=78, left=H(6, 7, 4.4, -60, 0, 0), right=H(-6, 7, 4.4, -60, 0, 0), curl=(40, 40), full=1.6)),
                         (1.98, dict(base=UP, **LOWER_, head=(-66, 0, 0), jaw=84, swing=-20, bell=30, curl=(4, 4))), (2.12, dict(base=UP, **LOWER_, head=(-54, 0, 0), jaw=6, curl=(4, 4), cheeks=.4)), (2.4, dict(base=UP, **LOWER_, head=(-58, 0, 4), jaw=4, cheeks=1.1)), (2.8, dict(base=UP, chest=(14, 0, 0), neck=(-12, 0, 0), head=(-52, 0, 0), jaw=2, cheeks=.9)), (3.1, dict(base=UP, jaw=10, cheeks=.1, full=2)), (3.4, dict(base=UP))])
# A hand comes down on its edge, like a wall, with the whole of his arm behind it.
for name, base in (('SIT', SIT), ('STOOP', UP)):
    high = lambda y, z: H(4.8, y, z, -150, 0, 0, pole=(1, .2, 0))
    down = dict(to=(3.4 * B, 1.0 * B, 9 * B), turn=(-88, 0, 0), pole=(1.2, -.55, -.1))
    ch = base['chest'][0]
    go(f'HAND_{name}', 2, [(0, dict(base=base)), (.5, dict(base=base, left=high(10.5, 6), chest=(ch - 14, -8, 6), jaw=16, curl=(2, 18))), (1.02, dict(base=base, left=high(11.2, 4.6), chest=(ch - 18, -14, 9), jaw=22, curl=(2, 18))), (1.2, dict(base=base, left=down, chest=(ch + 14, 12, -8), curl=(2, 18), jaw=40, swing=-8)),
                           (1.34, dict(base=base, left=down, chest=(ch + 11, 11, -8), curl=(2, 18), jaw=26, swing=6)), (1.6, dict(base=base, left=down, chest=(ch + 12, 11, -8), curl=(2, 18))), (2, dict(base=base))])
# He comes off the wall with his hands on the floor in front of him, gets one foot under himself, and finds the bell with the back of his head.
go('GETS_UP', 5, [(0, {}), (.8, dict(chest=(40, 0, 0), belly=(30, 0, 0), left=H(4.4, .8, 6.6, -70, 0, 0), right=H(-4.4, .8, 6.6, -70, 0, 0), jaw=12)), (1.6, dict(body=dict(r=(34, 0, 0), p=(0, 4, 4)), chest=(30, 0, 0), belly=(30, 0, 0), head=(-50, 0, 0), left=H(4.4, .8, 6.6, -70, 0, 0), right=H(-4.4, .8, 6.6, -70, 0, 0), leg_left=H(3.4, .75, 2, 0, -20, 0), jaw=30, full=1)),
                   (2.5, dict(body=dict(r=(40, 0, 0), p=(0, 9, 3)), chest=(24, 0, 0), belly=(26, 0, 0), head=(-54, 0, 0), left=H(4.4, .8, 6.6, -70, 0, 0), right=H(-4.4, .8, 6.6, -70, 0, 0), leg_left=UP['leg_left'], leg_right=H(-3, .75, .8, 0, 20, 0), jaw=40)), (3.3, dict(base=UP, body=dict(r=(16, 0, 0), p=(0, 13, 0)), chest=(12, 0, 0), belly=(14, 0, 0), head=(-26, 0, 0), jaw=44, bell=10)),
                   (3.5, dict(base=UP, chest=(28, 0, 0), belly=(24, 0, 0), head=(-20, 0, 10), jaw=16, bell=34, swing=-14)), (4, dict(base=UP, chest=(30, 0, 0), head=(-36, 26, 0), jaw=20, bell=-20)), (4.5, dict(base=UP, head=(-38, -20, 0), jaw=34)), (5, dict(base=UP))], ends=True)
# He looks over his shoulder, and leans, and drops; and then he has no back.
DOWN = {**SIT, 'chest': (30, 0, 0)}
go('DROPS', 7.5, [(0, dict(base=UP)), (.5, dict(base=UP, chest=(20, -26, 0), neck=(-6, -20, 0), head=(-24, -46, 0), jaw=14)), (1.3, dict(base=UP, body=dict(r=(-4, 0, 0), p=(0, 12, 0)), chest=(14, -22, 0), belly=(10, -8, 0), neck=(-6, -20, 0), head=(-20, -46, 0), left=H(6, 6, 2, -60, 0, 0), right=H(-6, 6, 2, -60, 0, 0), jaw=20)), (1.5, dict(chest=(36, 0, 0), belly=(16, 0, 0), full=-3, jaw=60, swing=-20, bell=34, left=H(6, 4, 4, -60, 0, 0), right=H(-6, 4, 4, -60, 0, 0))), (1.7, dict(chest=(20, 0, 0), full=2, jaw=30, swing=10, bell=-20)),
                  (2.2, dict(base=DOWN)), (4, dict(base=DOWN, jaw=22, head=(-14, 10, 0))), (5.4, dict(base=DOWN, jaw=26, head=(-14, -10, 0))), (6.4, dict(base=DOWN)), (6.9, dict(body=dict(r=(34, 0, 0), p=(0, 6, 4)), belly=(30, 0, 0), left=H(4.4, .8, 6.6, -70, 0, 0), right=H(-4.4, .8, 6.6, -70, 0, 0), leg_left=UP['leg_left'], jaw=30)), (7.5, dict(base=UP))], ends=True)
IN = lambda i: dict(base=UP, belly=(18, 0, 0), chest=(16, 0, 0), neck=(-4, 0, 0), head=(-30, 0, 0), jaw=80, left=H(5.4, 4, 6, -40, 0, 0), right=H(-5.4, 4, 6, -40, 0, 0), curl=(34, 34), full=3 + .4 * (-1) ** i, swing=26 + 6 * (-1) ** i, bell=-30 + 14 * (-1) ** i)
go('INHALE', 5.2, [(0, dict(base=UP)), (.5, dict(base=UP, chest=(34, 0, 0), jaw=8, full=-2)), (1.4, {**IN(0), 'jaw': 50, 'full': 1.4}), *((1.6 + .15 * i, IN(i)) for i in range(20)), (4.7, dict(base=UP, chest=(32, 0, 0), jaw=2, cheeks=.7, full=2)), (5.2, dict(base=UP))])
# A stone has come up. He can't get past it.
go('GAGS', 5, [(0, dict(jaw=70, chest=(20, 0, 0))), *((.3 + .6 * i, dict(chest=(44 if i % 2 else 30, 0, 3 * (-1) ** (i // 2)), belly=(20 if i % 2 else 12, 0, 0), neck=(16 if i % 2 else 4, 0, 0), head=(-18 if i % 2 else -34, 0, 6 * (-1) ** (i // 2)), jaw=70 if i % 2 else 34, left=H(1.6, 6.6, 5, 40, -60, 0, pole=(1, -.4, .5)), right=H(-3.2, 1.2, 7, -60, 0, 0), curl=(60, 6), full=-1.5 if i % 2 else .5, bell=24 * (-1) ** i, swing=8 * (-1) ** i)) for i in range(8)), (5, {})])
# The sixth. Nothing comes. He holds up his hand and counts them on it, and then he looks for the other among the rubble.
five = lambda n: [4 if j < n else 84 for j in (0, 1, 2, 3, 4)]
UPHAND = H(-2.4, 8.4, 5.6, 172, 90, 0, pole=(-1, -.6, .2))
go('COUNTS', 5, [(0, dict(jaw=60)), (.3, dict(jaw=16, right=UPHAND, curl=(18, five(0)), head=(-22, 14, 0))), *((.5 + .8 * i + .55, dict(jaw=12, right=UPHAND, curl=(18, five(i + 1)), head=(-22, 14, 0))) for i in range(4)), *((.5 + .8 * i, dict(jaw=12 + 4 * (i % 2), right=UPHAND, curl=(18, five(i + 1)), head=(-22, 14, 3 * (-1) ** i))) for i in range(5)), (3.85, dict(jaw=10, right=UPHAND, curl=(18, five(5)), head=(-24, 14, 0))),
                 (4.2, dict(chest=(46, 14, 0), belly=(24, 0, 0), neck=(16, 0, 0), head=(-10, 24, 0), right=H(-4.4, 1, 6.8, -60, 0, 0), left=H(3, 1, 7, -60, 0, 0), jaw=20, curl=(30, 30), swing=8)), (4.55, dict(chest=(46, -14, 0), belly=(24, 0, 0), neck=(16, 0, 0), head=(-10, -24, 0), right=H(-3, 1, 7.4, -60, 0, 0), left=H(4.6, 1, 6.4, -60, 0, 0), jaw=20, curl=(50, 10), swing=8)), (5, {})])
go('TURNS', 2, [(0, dict(base=UP)), (.4, dict(base=UP, leg_left=H(3.4, 1.6, 1.6, 0, -20, 0), chest=(28, 14, 6), head=(-34, 20, 0))), (.8, dict(base=UP, leg_left=H(3.2, .75, .4, 0, -20, 0), chest=(26, 10, -4), head=(-36, 14, 0), full=-1)), (1.2, dict(base=UP, leg_right=H(-3.4, 1.6, 0, 0, 20, 0), chest=(28, 6, -6), head=(-36, 8, 0))), (1.6, dict(base=UP, leg_right=H(-2.8, .75, -1, 0, 20, 0), chest=(26, 0, 3), full=-1)), (2, dict(base=UP))])
# He doubles over it.
go('DOUBLES', 2, [(0, dict(base=UP)), (.3, dict(base=UP, belly=(40, 0, 0), chest=(44, 0, 0), head=(-20, 0, 0), left=H(1.6, 5, 4.6, 0, -80, 0, pole=(1, -.3, 0)), right=H(-1.6, 5, 4.6, 0, 80, 0, pole=(-1, -.3, 0)), jaw=10, cheeks=1, full=2)), (.9, dict(base=UP, belly=(44, 0, 4), chest=(48, 0, 0), head=(-16, 0, 6), left=H(1.6, 5, 4.6, 0, -80, 0, pole=(1, -.3, 0)), right=H(-1.6, 5, 4.6, 0, 80, 0, pole=(-1, -.3, 0)), jaw=6, cheeks=1.6, full=3)), (1.5, dict(base=UP, belly=(42, 0, -4), chest=(46, 0, 0), head=(-18, 0, -6), left=H(1.6, 5, 4.6, 0, -80, 0, pole=(1, -.3, 0)), right=H(-1.6, 5, 4.6, 0, 80, 0, pole=(-1, -.3, 0)), jaw=6, cheeks=1.3, full=2.4)), (2, dict(base=UP))])
# The end of it: his mouth on the floor, open, and no way to shut it.
OPEN = dict(base={**SIT, **FLOOR}, head=(-60, 0, 0), jaw=80)
go('ENDS', 4, [(0, dict(base=UP)), (.6, dict(base=UP, chest=(6, 0, 0), jaw=50, left=H(6, 6, 4, -60, 0, 0), right=H(-6, 6, 4, -60, 0, 0))), (1.4, dict(chest=(24, 0, 0), jaw=40, full=-2, swing=-12)), (2.1, dict(chest=(40, 0, 0), belly=(26, 0, 0), jaw=30, left=H(5, .8, 6, -70, 0, 0), right=H(-5, .8, 6, -70, 0, 0))), (2.9, {**OPEN, 'jaw': 60}), (3.1, {**OPEN, 'jaw': 84, 'bell': 30}), (4, OPEN)], ends=True)
go('OPEN', 4, [(i * .5, {**OPEN, 'jaw': 80 + 3 * math.sin(i * math.pi / 4), 'full': math.sin(i * math.pi / 4), 'bell': 6 * math.cos(i * math.pi / 4)}) for i in range(9)], loop=True)
# One bell after another, and he's less each time.
go('GIVES', 13, [(0, OPEN), *((at, {**OPEN, **k}) for i in range(6) for at, k in ((1.2 + 1.4 * i, dict(full=3 - i * .5, jaw=66, neck=(8, 0, 0))), (1.5 + 1.4 * i, dict(full=-1 - i * .5, jaw=88, neck=(24, 0, 0), bell=34, swing=-14)), (1.8 + 1.4 * i, dict(full=0, jaw=74, bell=-20)))),
                 (10.4, dict(chest=(36, 0, 0), jaw=20, left=H(3.4, 3.6, 4.4, -80, -12, 0), right=H(-3.4, 3.6, 4.4, -80, 12, 0))), (11.4, dict(chest=(24, 0, 0), jaw=4, head=(-20, 16, 0))), (12.2, dict(chest=(24, 0, 0), jaw=4, head=(-22, -10, 0))), (13, dict(base=SLEEPS, jaw=4))], ends=True)
MADE = [s]
