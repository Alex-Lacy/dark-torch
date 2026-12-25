"""One of the Lord of the Vintage's guests: dead, dancing, in a mask that isn't its face, with a staff wound in ivy. Its mask, its cloth and what it
carries are parts, so that the fight can have five kinds of them."""
from limbs import Limbs, smooth
from sculpt import *

SKIN = hexes('2a2a22 414235 5d5f4b 7b7c62 989878')
LINEN = hexes('6a6250 928870 b8ac8e d8ccac efe6cc')
IVY = hexes('182012 2a3a1c 42582a 5f7a3a 84a050')
MASK = hexes('8a7c64 b4a68a d8cbac f0e6ca fffaea')
WOOD = hexes('2a2014 443420 624c30 836a46')
CLAY = hexes('4a2416 7a4024 a65c36 c87e50 e0a678')
WINE = hexes('1e0610 4a1630 7a2c4e a64a70')
CLOTHS = {'white': LINEN, 'red': hexes('38100e 5e1e18 8c3224 b0503a c87860'), 'green': hexes('16240f 2a401c 44622c 648244 88a266'), 'yellow': hexes('4a3410 74541c a07a30 c6a04c e0c478'), 'purple': hexes('220f2c 3c1e4a 5a306a 7a4a8a 9e70a8')}

flesh = skin(SKIN, base=2.4, rough=.9)
s = Sculpt('Reveller', 'netzach/reveller', seed=83, note='A dead guest in a mask, who dances.')
s.part('body', None, (0, 12, 0), (-4, -3, -2, 8, 4, 4, flesh))
s.part('chest', 'body', (0, -2, 0), (-4, -10, -2, 8, 10, 4, flesh))
for name, ramp in CLOTHS.items():
    s.part(f'cloth_{name}', 'chest', (0, 0, 0), (-4.5, -10.4, -2.6, 9, 11, 5, cloth(ramp, folds=1.2)))
    s.part(f'skirt_{name}', 'body', (0, -2, 0), (-4.5, 0, -2.6, 9, 9, 5, cloth(ramp, folds=1.4, torn=3)))
s.part('sash', 'chest', (0, -5, 0), (-1.5, -7, -3, 3, 14, 6, cloth(LINEN, folds=.4)), rot=(0, 0, 38))
s.part('head', 'chest', (0, -10, 0), (-3.5, -7, -3.5, 7, 7, 7, flesh), (-4, -6, -2.5, 8, 5, 6.4, fur(hexes('1c1612 30261c 483a2a'))))
wood_ = wood(WOOD)
LAUGH = ['..mmmmmm..', '.mmMMMMmm.', '.mddMMddm.', '.dkkmmkkd.', '.mkkmMkkm.', 'mrrmmMmrrm', 'mrrmddmrrm', '.dkmmmmkd.', '.mkkkkkkm.', '..mkkkkm..', '...mddm...']
WEEP = ['..mmmmmm..', '.mmMMMMmm.', '.mmdMMdmm.', '.mdkmmkdm.', '.mkkmMkkm.', '.mbkmMkbm.', '.mbmddmbm.', '.mbmmmmbm.', '..mkkkkm..', '..kkmmkk..', '...mddm...']


def mask(rows):
    def at(p):
        if p.face not in ('front', 'back'): return None
        ch = rows[p.y][p.x if p.face == 'front' else 9 - p.x]
        if ch == '.': return None
        if p.face == 'back': return MASK[0]
        return {'k': (14, 8, 10), 'r': (196, 92, 66), 'b': (70, 96, 130)}.get(ch) or pick(MASK, {'m': 2.4, 'M': 3.4, 'd': 1}[ch] + .5 * p.noise(p.X, p.Y, p.Z, 2))
    return at


for name, rows in (('laughs', LAUGH), ('weeps', WEEP)):
    s.part(f'mask_{name}', 'head', (0, -3, -4), (-5, -6, -1, 10, 11, 1, mask(rows)), (-1, -1, -2, 2, 3, 1, flat(MASK[3])))


def ivy(p):
    n = p.noise(p.X, p.Y, p.Z, 1.3)
    return None if n < -.2 else pick(IVY, 2 + 2 * n)


s.part('wreath', 'head', (0, -6.5, 0), (-5, -1.5, -5, 10, 3, 10, ivy), (-5.5, -2.5, -5.5, 11, 3, 11, ivy), (-5, 1, 3, 2, 5, 2, ivy), (3, 1, 3, 2, 4, 2, ivy))
for side, k in (('left', 1), ('right', -1)):
    s.part(f'arm_{side}', 'chest', (5.5 * k, -9, 0), (-1.5, -1, -1.5, 3, 7, 3, flesh), (-2, -1.4, -2, 4, 3, 4, cloth(LINEN)))
    s.part(f'fore_{side}', f'arm_{side}', (0, 5.5, 0), (-1.4, 0, -1.4, 3, 6, 3, flesh))
    s.part(f'hand_{side}', f'fore_{side}', (0, 5.5, 0), (-1.5, 0, -1.5, 3, 2, 3, flesh))
    s.part(f'thigh_{side}', 'body', (2 * k, 0, 0), (-1.7, 0, -1.7, 3, 6, 3, flesh))
    s.part(f'shin_{side}', f'thigh_{side}', (0, 6, 0), (-1.5, 0, -1.5, 3, 5, 3, skin(WINE, base=1.6)))
    s.part(f'foot_{side}', f'shin_{side}', (0, 5, 0), (-1.5, 0, -3, 3, 1, 5, skin(WINE, base=1.4)))
s.part('staff', 'hand_right', (0, 1, 0), (-.5, -15, -.5, 1, 24, 1, wood_), (-1, -14, -1, 2, 9, 2, ivy), (-1.5, -19, -1.5, 3, 4, 3, scales(WOOD, 2, 2, base=2, gloss=1.4)), (-1, -20, -1, 2, 1, 2, flat(WOOD[2])))
s.part('jug', 'chest', (0, -21, -1), (-4, -7, -4, 8, 8, 8, skin(CLAY, base=2.2)), (-3, -8, -3, 6, 1, 6, skin(CLAY, base=3)), (-2, -11, -2, 4, 3, 4, skin(CLAY, base=2)), (-2.5, -12, -2.5, 5, 1, 5, skin(CLAY, base=3.4)), (-4.2, -4, -4.2, 8.4, 2, 8.4, skin(hexes('281410 40201a'), base=.8)), (-1.5, -12.2, -1.5, 3, 1, 3, flat(WINE[2])))

R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', 5.5, 6, (.5, -1, -.8), False), 'right': ('arm_right', 'fore_right', 'hand_right', 5.5, 6, (-.5, -1, -.8), True),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 6, 5, (.1, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 6, 5, (-.1, 0, 1), True),
}, dict(left=(7, 13, 2), right=(-7, 13.5, 3), leg_left=(2, 1, 0), leg_right=(-2, 1, 0)))
H = lambda x, y, z, *turned, **k: {'to': (x, y, z), 'turn': (*turned, 0, 0, 0)[:3], **k}


def P(flap=(0, 0), **k):
    p = R.pose(**k)
    for name in CLOTHS:
        p[f'skirt_{name}'] = (flap[0], 0, flap[1])
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


go('IDLE', 4, [(i * .5, dict(body={'r': (0, 0, 3 * math.sin(a)), 'p': (.8 * math.sin(a), -.3, 0)}, chest=(3 + 2 * math.cos(2 * a), 6 * math.sin(a), -4 * math.sin(a)), head=(6, 0, 12 * math.sin(a)), right=H(-7, 13.5 + .4 * math.cos(2 * a), 3, 4, 0, 4 * math.sin(a)))) for i, a in ((i, i * math.pi / 4) for i in range(9))], loop=True)

run = []
for i in range(9):
    a = i * math.pi / 4
    c, d = math.cos(a), math.sin(a)
    run.append((i * .1, dict(body={'r': (10, -8 * c, 3 * d), 'p': (0, .6 * abs(d) - .6, 0)}, chest=(10, 12 * c, 0), head=(-14, -6 * c, 6 * d), leg_left=H(2, 1 + 4 * max(0, d), 6 * c, 40 * max(0, -c) if d < .1 else 0), leg_right=H(-2, 1 + 4 * max(0, -d), -6 * c, 40 * max(0, c) if d > -.1 else 0), left=(7.5, 15 + d, 3 - 6 * c), right=H(-7, 15 - d, 3 + 5 * c, 24 - 12 * c), flap=(-10 * abs(c), 4 * d))))
go('MOVE', .8, run, loop=True)

# Knees up, arms up, head from side to side, and round.
dance = []
for i in range(17):
    a = i * math.pi / 4
    c, d = math.cos(a), math.sin(a)
    side = 1 if i < 8 or i == 16 else -1
    dance.append((i * .15, dict(body={'r': (0, 30 * math.sin(a / 2), 7 * d), 'p': (1.6 * d, 1.6 * abs(d) - .8, 0)}, chest=(-6, 10 * d, -9 * d), head=(-8 + 8 * c, 0, 20 * d), leg_left=H(2.4, 1 + 6.5 * max(0, d), 3 * max(0, d), 20 * max(0, d)), leg_right=H(-2.4, 1 + 6.5 * max(0, -d), 3 * max(0, -d), 20 * max(0, -d)),
                                 left=(8 + d, 27 - 2 * d, 1 + 2 * c), right=H(-8 + d, 27 + 2 * d, 2 - 2 * c, -10 * c, 0, 26 * d), flap=(-6 * abs(d), 14 * c))))
go('DANCE', 2.4, dance, loop=True)

# Arms thrown wide, and it falls on you.
go('SWING', 1.3, [(0, {}), (.25, dict(body={'r': (-4, 0, 0), 'p': (0, 0, 1)}, chest=(-10, 0, 0), head=(-6, 0, 10), left=(11, 24, 0), right=H(-11, 25, -1, -30, 0, 14), flap=(6, 0))), (.56, dict(body={'r': (-7, 0, 0), 'p': (0, 0, 1.6)}, chest=(-16, 0, 0), head=(-10, 0, 16), left=(11.4, 25, -3), right=H(-11.4, 26, -4, -48, 0, 18), leg_right=(-2, 1, -3), leg_left=(2, 1, 2), flap=(8, 0))),
                  (.7, dict(body={'r': (16, 0, 0), 'p': (0, -1.6, -3)}, chest=(22, 0, 0), head=(-20, 0, 0), left=(1.6, 16, 10.6), right=H(-1.6, 17, 10.6, 74), leg_right=(-2, 1, -4), leg_left=(2, 1, 4), flap=(-14, 0))), (.86, dict(body={'r': (12, 0, 0), 'p': (0, -1.4, -2)}, chest=(18, 0, 0), head=(-10, 0, -8), left=(2.6, 13.6, 9), right=H(-2.6, 14, 9.4, 88), leg_right=(-2, 1, -4), leg_left=(2, 1, 4), flap=(6, 0))), (1.3, {})])

# A jug over its head, full to the brim, and very careful of it on the stairs.
carry = []
for i in range(9):
    a = i * math.pi / 4
    c, d = math.cos(a), math.sin(a)
    carry.append((i * .13, dict(body={'r': (0, -4 * c, 2 * d), 'p': (0, -.6, 0)}, chest=(0, 4 * c, -2 * d), head=(4, 0, 0), jug=(2 * c, 0, 3 * d), left=H(4.6, 32.5, 1), right=H(-4.6, 32.5, 1), leg_left=H(2, 1 + 3 * max(0, d), 4 * c, 24 * max(0, -c) if d < .1 else 0), leg_right=H(-2, 1 + 3 * max(0, -d), -4 * c, 24 * max(0, c) if d > -.1 else 0), flap=(-4 * abs(c), 3 * d))))
go('CARRY', 1.04, carry, loop=True)

lies = dict(body={'r': (-86, 0, 5), 'p': (0, -10, 4)}, chest=(4, 0, 6), head=(-4, 0, 26), left=(12, 1.4, -8), right=H(-11, 1.6, -13, -88, 30, 0), leg_left=H(3, 2, 14, -70), leg_right=H(-4, 2.4, 12, -80), flap=(4, 0))
go('LIE', .9, [(0, {}), (.18, dict(body={'r': (-16, 0, 6), 'p': (0, -2, 1)}, chest=(-14, 0, 8), head=(-24, 0, 14), left=(9, 24, -1), right=H(-10, 22, -3, -40), flap=(14, 0))), (.42, {**lies, 'body': {'r': (-80, 0, 5), 'p': (0, -9.4, 4)}, 'left': (12, 4, -7)}), (.52, {**lies, 'body': {'r': (-83, 0, 5), 'p': (0, -8.6, 4)}, 'head': (6, 0, 18)}), (.66, lies), (.9, lies)], ends=True)
go('RISE', 1, [(0, lies), (.35, dict(body={'r': (-40, 0, 0), 'p': (0, -8.6, 3)}, chest=(30, 0, -8), head=(20, 0, -20), left=(8, 1.6, -5), right=H(-8, 8, 1, 10), leg_left=H(3, 1, 8), leg_right=H(-3, 1, 5))), (.65, dict(body={'r': (22, 0, 0), 'p': (0, -5, 0)}, chest=(16, 0, 0), head=(-20, 0, 20), left=(7, 9, 5), right=H(-7, 13, 5, 6), leg_left=H(3, 1, 4), leg_right=H(-3, 1, -2, 20))), (1, {})])
s.settle(leave=('staff',), but=())
MADE = [s]
