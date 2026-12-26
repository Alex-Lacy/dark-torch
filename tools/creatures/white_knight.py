"""The Knight of the White Moon: somebody's neighbour, in armour that was made for somebody larger, on a very good horse."""
import math

from horse import BACK, GALLOP, LIMBS, STAND, WALK, feet, horse
from limbs import Limbs, angles, back, flip, less, mul, on, plus, smooth, turn
from sculpt import *

WHITE = hexes('4c505e 7a808f a9b0bb d0d6da edefeb fbfbf4')
WORN = hexes('26272f 3e4049 5c5f6a 83878f')
COAT = hexes('7a7d8c a1a4af c6c9cd e0e1df f0efe9 fbfaf5')
MANE = hexes('5d6276 868ca0 adb3c2 d0d4da')
BLUE = hexes('12163a 1c2560 2c3b8c 4659b4 7c8fd6')
SKIN = hexes('5a4038 8a6656 b48c74 d0aa8e e4c6aa')
GREY = hexes('55545a 7c7a7e a5a29f c8c4bc')
WOOD = hexes('5d5a5c 86827e aeaaa2 cfcbc0 e6e3d8')
LEATHER = hexes('1c1a22 302c38 48424e 645c64')


def enamel(base=3.6, scuff=.7, of=None):
    """White enamel over iron: smooth and pale, chipped at its edges, and scraped where he fell off last time."""
    def at(p):
        t = base + .8 * p.light + .5 * p.noise(p.X, p.Y, p.Z, 6)
        n = p.noise(p.X * 1.2, p.Y, p.Z * 1.2, 2.2)
        if n > scuff or p.edge and n > scuff - .25: return pick(WORN, 2 + p.light + p.r.uniform(-.5, .5))
        if p.face not in ('top', 'bottom') and p.x == 1: t += .8
        return pick(of or WHITE, t)
    return at


plate, blue, rim = enamel(), enamel(2.4, of=BLUE), iron(WORN, base=2.2, worn=.8)
mail = scales(WORN, 2, 2, base=1.6)
coat = fur(COAT, base=3.4, shag=.35)
s = Sculpt('WhiteKnight', 'yesod/white_knight', seed=92, note="He would like you to go home. It's for your own good.")
horse(s, coat, fur(COAT, base=2.4, shag=.35), fur(MANE, base=2, shag=1.1, ragged=3), stone(hexes('24242e 3a3b48 545666 73778a')), fur(hexes('5c5a66 827e88 a8a2a6'), base=1, shag=.3), flat(LEATHER[1]), leg=fur(COAT, base=2.7, shag=.4), eye=['kk', 'kk'])
s.part('chamfron', 'head', (0, -4, -2), (-3.4, -.6, -10, 6.8, 2, 10, plate), (-1.5, -1.2, -7, 3, 1, 3, lit(flat((222, 232, 246)))))


sin, cos, tau = math.sin, math.cos, 2 * math.pi


def tabard(p):
    """What he has over the breastplate: the same blue, and one Moon."""
    if p.face == 'front' and (p.x - (p.w - 1) / 2) ** 2 + (p.y - 3) ** 2 < 4: return pick(WHITE, 4.4)
    return cloth(BLUE, base=2, folds=.5)(p)


def trapper(p):
    """Its cloth: night blue, with a border, and the Moon all over it."""
    f = cloth(BLUE, base=1.9, folds=.8, torn=1)(p)
    if f is None or p.face in ('top', 'bottom') or p.w < 5: return f
    if p.y >= p.h - 3: return pick(WHITE, 3 + .8 * sin(p.round * 1.1))
    x, y = (p.x + (p.y // 4 % 2) * 3) % 6, p.y % 4
    if p.y < p.h - 4 and x in (1, 2) and y in (1, 2): return pick(WHITE, 3.2 if x == 1 else 2.2)
    return f


for q, k in (('left', 1), ('right', -1)):
    s.part(f'cloth_{q}', 'horse', (5.6 * k, 0, 7), (-.4 if k > 0 else -.6, 0, -5, 1, 14, 15, trapper))
s.part('cloth_back', 'horse', (0, -1, 7), (-6, -.8, -5, 12, 1, 15, cloth(BLUE, base=2.2, folds=.4)), (-6, -.8, 9.6, 12, 10, 1, trapper))
s.part('peytral', 'horse', (0, 2, -14), (-7.6, 0, -2.8, 15.2, 13, 6.4, trapper))
# Him. The breastplate stands off him all round, and he looks out of it.
s.part('rider', 'horse', (0, -1, -1), (-3.6, -4, -2.6, 7.2, 5, 5.2, mail), (-5, -2.6, 2.6, 10, 5, 2, wood(LEATHER)), (-4.4, -2.4, -5, 8.8, 3.4, 2, wood(LEATHER)))
s.part('chest', 'rider', (0, -3, 0), (-3, -9, -2, 6, 9, 4, cloth(BLUE, base=1.6, folds=.6)), (-5.6, -11, -4, 11.2, 9, 8, plate), (-2.4, -10.6, -4.8, 4.8, 9, 1, tabard), (-5, -2.4, -3.6, 10, 2, 7.2, rim), (-5.4, -.8, -4, 10.8, 3, 8, plate), (-2.4, -11.4, -2.4, 4.8, 1, 4.8, flat(LEATHER[0])))
s.part('face', 'chest', (0, -10, 0), (-1.4, -3, -1.4, 2.8, 4, 2.8, skin(SKIN, base=2)), (-2.8, -8.6, -3, 5.6, 6.4, 5.6, skin(SKIN, base=2.8, rough=.4)), (-.7, -6, -4, 1.4, 2.2, 1.2, skin(SKIN, base=3.2)), (-2.2, -4, -3.8, 4.4, 1.2, 1.2, fur(GREY, base=2, shag=.7)), (-1.2, -2.6, -3.6, 2.4, 2.4, 1.2, fur(GREY, base=2, shag=.7, ragged=1)))
s.paint('face', 1, 'front', 0, 1, ['.gg.gg', '......', 'dwkkwd', 'd....d'], {'g': GREY[2], 'w': (226, 222, 212), 'k': (44, 52, 78), 'd': SKIN[1]})
s.part('helm', 'face', (0, -5, 0), (-4, -5.6, -4, 8, 4.4, 8.6, plate), (-4, -1.4, -1.6, 1.4, 6, 6.2, plate), (2.6, -1.4, -1.6, 1.4, 6, 6.2, plate), (-4, -1.4, 3, 8, 6.4, 1.8, plate), (-.6, -6.4, -3.6, 1.2, 1, 8, rim), rot=(4, 0, 3))
s.part('visor', 'helm', (0, -3, 0), (-4.4, -2, -5.6, 8.8, 4, 6, plate), (-1, -1.6, -7, 2, 3.4, 2, plate), rot=(-54, 0, 0))
s.paint('visor', 0, 'front', 0, 1, ['.kkk..kkk.', '..........', '..k.k.k.k.'], {'k': (16, 16, 24)})
s.part('crescent', 'helm', (0, -6, .6), (-.5, -2, -.5, 1, 2, 1, rim), (-.5, -4, -3, 1, 2, 6, lit(flat((226, 234, 246)))), (-.5, -7, -4, 1, 4, 2, lit(flat((206, 218, 238)))), (-.5, -7, 2, 1, 4, 2, lit(flat((206, 218, 238)))))
s.part('cape', 'chest', (0, -10, 4), (-5, 0, 0, 10, 12, 1, cloth(BLUE, folds=1)), rot=(14, 0, 0))
s.part('cape_low', 'cape', (0, 12, .5), (-5.5, 0, -.5, 11, 9, 1, cloth(BLUE, base=2, folds=1.3, torn=3)), rot=(10, 0, 0))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{q}', 'chest', (6.6 * k, -9.4, 0), (-1.5, -1, -1.5, 3, 10, 3, cloth(BLUE, base=1.4, folds=.5)), (-3 if k > 0 else -2.6, -3, -3.2, 5.6, 5, 6.4, plate), (-2.4, 2.4, -2.6, 4.8, 3, 5.2, blue))
    s.part(f'low_{q}', f'arm_{q}', (0, 9, 0), (-2.2, -.6, -2.2, 4.4, 7, 4.4, plate), (-2.6, -1.8, -2.6, 5.2, 2.6, 5.2, rim))
    s.part(f'hand_{q}', f'low_{q}', (0, 8, 0), (-1.8, -2, -1.8, 3.6, 5, 3.6, plate))
    s.part(f'thigh_{q}', 'rider', (3.6 * k, -1, -1), (-1.8, -1, -1.8, 3.6, 11, 4.4, cloth(BLUE, base=1.4, folds=.5)), (-2.4, 1, -2.6, 4.8, 7.4, 5.6, plate), rot=(-58, 0, -30 * k))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 10, 0), (-2.2, -.4, -2.2, 4.4, 10, 4.4, plate), (-2.6, -2.4, -3, 5.2, 4, 5, enamel(3.2, .12 if k > 0 else .5)), rot=(62, 0, 18 * k))
    s.part(f'foot_{q}', f'shin_{q}', (0, 10, 0), (-2, -.5, -5, 4, 3, 7, plate), (-2.6, 2, -2, 5.2, 1, 2, flat(WORN[2])))


def disc(p):
    """Round, night blue, one white disc, and nothing written on it."""
    if p.face not in ('left', 'right'): return None if not 4 < (p.y if p.h > p.w else p.x) < 11 else pick(WORN, 2)
    r = math.hypot(p.x - (p.w - 1) / 2, p.y - (p.h - 1) / 2)
    if r > 8: return None
    if p.face == 'right': return pick(LEATHER, 1.6 + p.noise(p.X, p.Y, p.Z, 3))
    if r > 6.6: return pick(WORN, 2.6 + p.r.uniform(-.5, .5))
    if r < 4.1: return pick(WHITE, 4.4 + .9 * p.noise(p.X, p.Y, p.Z, 3)), True
    return pick(BLUE, 1.7 + .8 * p.noise(p.X, p.Y, p.Z, 4))


s.part('shield', 'low_left', (2.8, 3, 0), (-.6, -8, -8, 1.2, 16, 16, disc))
turned = lambda p: pick(WHITE, 4.2 + .6 * p.light) if int(p.Z // 5) % 2 else pick(BLUE, 2.4 + p.light)
s.part('lance', 'hand_left', (0, 1, 0), (-1, -1, -3, 2, 2, 17, wood(LEATHER, along='z', base=2)), (-1.4, -1.4, 14, 2.8, 2.8, 5, turned), (-3, -3, -5, 6, 6, 2, plate), (-2, -2, -9, 4, 4, 4, rim), (-1.4, -1.4, -40, 2.8, 2.8, 31, turned), (-1, -1, -72, 2, 2, 32, turned), (-1.3, -1.3, -77, 2.6, 2.6, 5, rim), (-.5, -.5, -80, 1, 1, 3, iron(WORN, worn=1)), (-1.8, -.5, -79, 1, 1, 2, rim), (.8, -.5, -79, 1, 1, 2, rim), (-.5, -1.8, -79, 1, 1, 2, rim), (-.5, .8, -79, 1, 1, 2, rim))
# A blunt crown of iron, as they use when nobody's meant to die. The Moon only gets into it when it's coming down at somebody.
AZURE, PALE = lit(flat((44, 132, 255))), lit(flat((226, 240, 255)))
s.part('light', 'lance', (0, 0, -77), (-3, -3, -3, 6, 6, 3, AZURE), (-2, -2, -5, 4, 4, 6.4, PALE), (-1.2, -1.2, -8, 2.4, 2.4, 3, PALE), *((-w, -w, z, 2 * w, 2 * w, 3, AZURE) for z, w in ((9, 1.7), (17, 1.7), (25, 1.7), (33, 1.7), (41, 2.1), (49, 2.1), (57, 2.1))))

R = Limbs(s, {**LIMBS, 'left': ('arm_left', 'low_left', 'hand_left', 9, 8, (1, -.5, -.7), True), 'right': ('arm_right', 'low_right', 'hand_right', 9, 8, (-1, -.4, -.8), False)}, {**STAND, 'left': (0, 0, 0), 'right': (0, 0, 0)})
WORLD = lambda w: (w[0], 24 - w[1], -w[2])
REST = dict(left=(9.4, 3.4, 4), right=(-2.5, 4, 8.5), lance=(-87, 0, 0))


def P(left=REST['left'], right=REST['right'], lance=REST['lance'], open=3, feet=None, wind=0, rider=(0, 0, 0), chest=(0, 0, 0), look=(0, 0, 0), helm=(0, 0, 0), visor=0, horse=(0, 0, 0), by=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), tail=(0, 0, 0), ears=0, off=None, shine=0, **more):
    """As the Red Rider's: hands are from the saddle, but how the lance lies is in the world, because he keeps it still."""
    k = {'horse': {'r': horse, 'p': by}, 'neck': neck, 'rider': rider, 'chest': chest}
    if off:
        o, m = R.frame('horse', k)
        at, turned_ = off
        k['rider'] = {'r': angles(mul(flip(m), turn(*turned_))), 'p': (lambda v: (v[0], -v[1], v[2]))(less(back(m, less(WORLD(at), o)), s.parts['rider']['at']))}
    o, m = R.frame('rider', k)
    out = lambda o, m, v: WORLD(plus(o, on(m, (v[0], -v[1], -v[2]))))
    k |= {'right': {'to': out(o, m, right)}, 'left': {'to': out(o, m, left), 'turn': lance}}
    ho, hm = R.frame('horse', k)
    for name, v in (feet or {}).items():
        if name[0] == 'x': k[name[1:]] = {'to': out(ho, hm, v[:3]), 'turn': angles(mul(hm, turn(*(v[3:] or (0,)), 0, 0)))}
        else: k[name] = v
    p = R.pose(**k)
    p |= {'light': {'s': (max(.01, shine),) * 3}, 'head': head, 'face': look, 'helm': helm, 'visor': (visor, 0, 0), 'jaw': (open, 0, 0), 'cape': (wind, 0, 0), 'cape_low': (wind * .5, 0, 0), 'tail': (wind * .9 + tail[0], tail[1], tail[2]), 'tail_tip': (wind * .25, 0, tail[2] * .8), 'mane': (-wind * .08, 0, 0), 'cloth_back': (wind * .1, 0, 0)}
    for q, k_ in (('left', 1), ('right', -1)):
        p[f'ear_{q}'] = (-ears, 0, 0)
        p[f'cloth_{q}'] = (wind * .15, 0, -k_ * (3 + wind * .12))
    return p | more



def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


paw = {'f_left': {'to': (3.6, 9, 12), 'turn': (44, 0, 0)}}
go('IDLE', 6, [(0, {}), (.9, dict(neck=(-3, 0, 0), head=(4, 0, 0), chest=(1.5, 0, 0))), (1.6, dict(neck=(4, 5, 0), head=(-6, 0, 5), ears=16, tail=(0, 0, 12), look=(0, 4, 0))), (2.1, dict(neck=(6, 5, 0), head=(-10, 0, 3), look=(4, 4, 0), helm=(9, 0, 0))), (2.5, dict(neck=(4, 4, 0), look=(6, 4, 0), helm=(16, 0, 0), right=(-2, 6, 9))), (2.95, dict(look=(2, 2, 0), helm=(16, 0, 0), right=(-3.4, 17.6, 6.4), chest=(4, 6, 0))), (3.15, dict(look=(-2, 2, 0), helm=(-3, 0, 0), right=(-3.4, 19, 5), chest=(2, 6, 0))), (3.4, dict(helm=(0, 0, 0), right=(-3.6, 17, 6.4), look=(0, 2, 0))), (3.9, dict(neck=(-5, -5, 0), head=(8, 0, -4), tail=(0, 0, -12))), (4.8, dict(neck=(0, -4, 0), look=(0, -6, 0), ears=10)), (6, {})], loop=True)
go('SALUTE', 2.4, [(0, {}), (.4, dict(left=(9.4, 5, 5), lance=(-80, 0, 0), look=(6, 0, 0), neck=(4, 0, 0))), (.85, dict(left=(3.4, 11, 9.6), lance=(-89, 0, 0), chest=(-3, 4, 0), look=(-4, 0, 0), neck=(-8, 0, 0), head=(12, 0, 0), ears=24)), (1.25, dict(left=(3.4, 11.4, 9.6), lance=(-89, 0, 0), chest=(-4, 4, 0), look=(-6, 0, 0), helm=(0, 0, 0), neck=(-10, 0, 0), head=(14, 0, 0), ears=28)), (1.6, dict(left=(6, 9, 11), lance=(-58, 0, 0), chest=(9, 0, 0), look=(12, 0, 0), helm=(8, 0, 0), neck=(4, 0, 0), head=(-6, 0, 0))), (1.85, dict(left=(6, 9, 11), lance=(-56, 0, 0), chest=(10, 0, 0), look=(14, 0, 0), helm=(9, 0, 0), neck=(6, 0, 0), head=(-8, 0, 0))), (2.4, {})])


def stride(t):
    a = tau * t
    return dict(feet=feet(t, WALK, 24, 5, .62, 40), by=(0, .6 * cos(2 * a), 0), horse=(1.2 * sin(2 * a), 0, 1.4 * sin(a)), neck=(4 * sin(2 * a + .6), 0, 0), head=(-3 * sin(2 * a + .6), 0, 0), tail=(0, 0, 9 * sin(a)), rider=(-1.2 * sin(2 * a), 0, -1.6 * sin(a)), chest=(2 * sin(2 * a - .6), 0, 0), helm=(3 * sin(2 * a - 1.4), 0, 2 * sin(a - .8)), lance=(-87 + 1.2 * sin(2 * a), 0, 0), wind=4 + 2 * sin(2 * a))


go('WALK', 1.25, [(1.25 * i / 12, stride(i / 12)) for i in range(13)], loop=True)
plus3 = lambda a, b: tuple(x + y for x, y in zip(a, b))
# Where the point is, is where not to stand.
LEFT = dict(left=(9, 5.4, 3), lance=(5, -17, 0), rider=(0, 0, 5), chest=(12, -12, 3), look=(-6, 14, -4), visor=50, shine=1)
ACROSS = dict(left=(5.4, 7.4, 7), lance=(3, 27, 0), rider=(0, 0, -3), chest=(12, 20, 0), look=(-6, -14, 0), visor=50, shine=1)
RAISED = dict(left=(9.4, 7, 5), lance=(-74, 0, 0), rider=(0, 0, 0), chest=(6, 0, 0), look=(-6, 0, 0), visor=0)


def canter(t, side):
    a = tau * t
    pitch, lag = 5 * sin(a - tau * .4), 5 * sin(a - tau * .52)
    k = dict(side, feet=feet(t, GALLOP, 34, 9, .36, 66), horse=(pitch, 0, 0), by=(0, .6 + 2.4 * cos(a - tau * .92), 0), neck=(-4 + 1.4 * lag, 0, 0), head=(12 - .6 * lag, 0, 0), ears=14, open=10 + 4 * sin(a), wind=36 + 6 * sin(a + 1), tail=(0, 0, 6 * sin(a)))
    k['rider'] = plus3(side['rider'], (6 - pitch * .9, 0, 0))
    k['chest'] = plus3(side['chest'], (.5 * lag, 0, 0))
    k['helm'] = (4 * sin(a - 1.6), 0, 0)
    k['left'] = plus3(side['left'], (0, -.8 * cos(a - tau * .92), 0))
    k['lance'] = plus3(side['lance'], (.8 * sin(a - 1), 0, 0))
    return k


for name, side in (('RIDE_LEFT', LEFT), ('RIDE_ACROSS', ACROSS), ('RIDE_RAISED', RAISED)): go(name, .56, [(.56 * i / 12, canter(i / 12, side)) for i in range(13)], loop=True)
for name, side in (('LOWER_LEFT', LEFT), ('LOWER_ACROSS', ACROSS)):
    go(name, .95, [(0, {}), (.2, dict(left=(9.4, 8, 5), lance=(-96, 0, 0), look=(8, 0, 0), neck=(-8, 0, 0), head=(10, 0, 0), by=(0, -.8, 1), ears=20)), (.32, dict(left=(9, 9, 6), lance=(-92, side['lance'][1] * .2, 0), look=(12, 0, 0), visor=50, shine=.3, neck=(-10, 0, 0), head=(12, 0, 0), by=(0, -1.4, 2), horse=(-2, 0, 0))), (.62, dict(side, lance=(-26, side['lance'][1] * .8, 0), horse=(-6, 0, 0), by=(0, 0, 2), neck=(-8, 0, 0), feet={'f_left': {'to': (3.6, 8, 14), 'turn': (40, 0, 0)}}, wind=10)), (.78, dict(side, lance=(9, side['lance'][1], 0), horse=(-2, 0, 0), by=(0, 0, 0), feet={'f_left': {'to': (3.6, 4, 18), 'turn': (0, 0, 0)}, 'h_right': {'to': (-3.8, 6, -14), 'turn': (40, 0, 0)}}, wind=22)), (.95, canter(0, side))], ends=True)
go('STRUCK', 1.3, [(0, canter(0, RAISED)), (.12, dict(canter(.21, RAISED), rider=(-10, 0, -20), chest=(-22, -10, -14), look=(20, 10, 16), helm=(18, 0, 12), left=(14, 13, 0), lance=(-104, 0, -10), right=(-6, 8, 9))), (.34, dict(canter(.6, RAISED), rider=(-12, 0, -32), chest=(-12, -6, -18), look=(8, 0, 20), helm=(20, 0, 16), left=(15, 15, 2), lance=(-98, 0, -30), right=(-5, 5, 11))), (.55, dict(canter(.98, RAISED), rider=(0, 0, -30), chest=(6, 0, -10), look=(0, 0, 18), helm=(14, 0, 14), left=(14, 13, 5), lance=(-90, 0, -24), right=(-4, 3, 11))), (.8, dict(canter(1.43, RAISED), rider=(8, 0, 10), chest=(16, 0, 8), look=(-4, 0, -8), helm=(10, 0, -4), left=(11, 7, 7), lance=(-70, 0, 6), right=(-2.5, 3, 9))), (1.05, dict(canter(1.88, RAISED), rider=(4, 0, -4), helm=(8, 0, 4))), (1.3, canter(2, RAISED))], ends=True)
# He goes off backwards and to the left, and there he is.
SIT = {'thigh_left': (-34, 0, 8), 'thigh_right': (-26, 0, -14), 'shin_left': (-56, 0, -18), 'shin_right': (-34, 0, 18)}
FLAIL = {'thigh_left': (-40, 0, 10), 'thigh_right': (-30, 0, 4), 'shin_left': (-20, 0, 0), 'shin_right': (-44, 0, 0)}
GRASS = dict(lance=(0, 36, 0))
go('FALL', 2.6, [(0, {}), (.18, dict(rider=(-14, 0, 14), chest=(-18, 0, 8), left=(13, 14, 2), lance=(-96, 0, 12), look=(16, 0, -8), helm=(14, 0, 0), neck=(-14, 0, 0), head=(14, 0, 0), ears=34, right=(-4, 9, 10))), (.36, dict(off=((9, 30, -3), (-34, 0, 52)), chest=(-14, 0, 8), left=(12, 14, 6), lance=(-60, 10, 20), right=(-9, 14, 8), helm=(20, 0, 0), by=(-1, 0, 0), neck=(-16, -8, 0), ears=40, **FLAIL)), (.54, dict(off=((19, 15, -5), (-74, -14, 40)), chest=(10, 0, 0), look=(30, 0, 0), left=(11, 11, 8), lance=(-24, 24, 10), right=(-11, 13, 8), helm=(20, 0, 0), by=(-1.4, 0, 0), neck=(-10, -14, 0), ears=40, wind=20, **FLAIL)),
                   (.66, dict(off=((22, 5.4, -5), (-78, -20, 0)), chest=(8, 0, 0), look=(34, 0, 0), left=(12, 3, 7), right=(-12, 6, 6), helm=(26, 0, 0), by=(-1.4, 0, 0), neck=(-4, -20, 0), ears=40, **GRASS, **FLAIL)), (.8, dict(off=((22, 6.4, -5), (-70, -20, 0)), chest=(10, 0, 0), look=(30, 0, 0), left=(12, 3, 7), right=(-12, 6, 6), helm=(20, 0, 0), by=(-1.4, 0, 0), neck=(2, -24, 0), ears=30, **GRASS, **FLAIL)), (1.05, dict(off=((22, 5.4, -5), (-74, -20, 0)), chest=(10, 0, 0), look=(24, 0, 0), left=(12, 3, 7), right=(-11, 4, 4), helm=(22, 0, 0), by=(-1.2, 0, 0), neck=(6, -26, 0), **GRASS, **SIT)),
                   (1.5, dict(off=((22, 5, -4), (-6, -20, 0)), chest=(18, 0, 0), look=(10, 0, 0), left=(10, 3, 9), right=(-8, 1, 2), helm=(26, 0, 0), by=(-1, 0, 0), neck=(16, -28, 0), head=(-6, 0, 0), **GRASS, **SIT)), (1.75, dict(off=((22, 5, -4), (-14, -20, 0)), chest=(12, 0, 0), look=(8, 0, 0), left=(10, 3, 9), right=(-8, 2, -4), helm=(26, 0, 0), by=(-1, 0, 0), neck=(24, -30, 0), head=(-10, 0, 0), **GRASS, **SIT)), (2.1, dict(off=((22, 5, -4), (-14, -20, 0)), chest=(16, 0, 0), look=(2, 0, 0), left=(10, 3, 9), right=(-3.4, 16, 6.4), helm=(4, 0, 0), by=(-1, 0, 0), neck=(28, -32, 0), head=(-10, 0, 4), **GRASS, **SIT)), (2.35, dict(off=((22, 5, -4), (-14, -20, 0)), chest=(24, 0, 0), look=(18, 0, 0), left=(10, 3, 9), right=(-7, 1, 6), helm=(4, 0, 0), by=(-1, 0, 0), neck=(28, -32, 0), head=(-10, 0, -3), **GRASS, **SIT)), (2.6, dict(off=((22, 5, -4), (-14, -20, 0)), chest=(23, 0, 0), look=(17, 0, 0), left=(10, 3, 9), right=(-7, 1, 6), helm=(4, 0, 0), by=(-1, 0, 0), neck=(27, -32, 0), head=(-10, 0, 0), **GRASS, **SIT))], ends=True)
# So does the horse.
DOWN = dict(horse=(13, 0, 0), by=(0, -3.6, 2), feet={'f_left': {'to': (3.6, 3, 21), 'turn': (-6, 0, 0)}, 'f_right': {'to': (-3.6, 3, 6), 'turn': (40, 0, 0)}}, neck=(30, 0, 0), head=(26, 0, 0), ears=10)
go('BOW', 2.6, [(0, {}), (.35, dict(chest=(-4, 0, 0), look=(-6, 0, 0), neck=(-8, 0, 0), left=(9.4, 6, 5))), (.95, dict(DOWN, rider=(8, 0, 0), chest=(30, 0, 0), look=(24, 0, 0), helm=(6, 0, 0), lance=(-30, -16, 0), left=(9.4, 6, 7), right=(-1.4, 6, 6))), (1.5, dict(DOWN, neck=(32, 0, 0), rider=(8, 0, 0), chest=(33, 0, 0), look=(26, 0, 0), helm=(12, 0, 0), lance=(-28, -16, 0), left=(9.4, 6, 7), right=(-1.4, 6, 6))), (1.75, dict(DOWN, horse=(10, 0, 0), neck=(20, 0, 0), chest=(16, 0, 0), look=(8, 0, 0), helm=(14, 0, 0), lance=(-44, -10, 0), left=(9.4, 6, 6))), (2.1, dict(chest=(2, 0, 0), helm=(10, 0, 0), lance=(-80, 0, 0), right=(-3.4, 17.6, 6.4))), (2.6, {})])
s.settle('horse', leave=('lance', 'shield', 'cape', 'hand_left', 'low_left', 'hand_right', 'low_right', 'foot_left', 'foot_right', 'shin_left', 'shin_right'))
MADE = [s]
