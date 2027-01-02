"""Worn on the hands, the arms, the legs, the feet and the back."""
from sculpt import *
from worn import Worn, band, open_ended

HIDE = hexes('47291a 6d4327 93613a b98555 d9ab78')
IRON = hexes('16191e 2a3037 434c56 66717c 8f9aa3')
BRONZE = hexes('553414 875620 b77f31 dda94b f5d27f')
LEATHER = hexes('8a8172 b5aa96 d8cfbd efe8da ffffff')
GOLD = hexes('5a3a12 a86f1f e0a93a ffe28c')
FLAME = {'a': (160, 104, 30), 'b': (214, 160, 60), 'c': (240, 204, 110)}
ARMS = (('right_arm', -1), ('left_arm', 1))
LEGS = (('right_leg', -1), ('left_leg', 1))
TAG = (222, 210, 176)


def tag(w, body, at, **more):
    n = w.on(body, at, (-2, 0, 0, 4, 5, .01, flat(TAG, 8)), rot=(0, 90, 10), sway=12, **more)
    w.paint(n, 0, 'front', 0, 1, ['###.', '##..', '.##.'], {'#': (70, 58, 50)})


# Each corner carries two faces. On iron the overlaps slide apart, keeping
# the wrap continuous. Alternate the depth like a lapped seam.
def wrap(w, arm, y, height, mat, depth=.34, drop=0, span=8):
    centre = -1 if arm == 'right_arm' else 1
    for x, side in ((-1, 'right'), (1, 'left')):
        for z, end in ((-1, 'front'), (1, 'back')):
            r = 2 + depth + (.14 if x == z else 0)
            def skin(s, faces=(side, end)):
                return mat(s) if s.face in faces else None
            w.on(arm, (centre + x*r, y, z*r),
                 (-span if x > 0 else 0, 0, -span if z > 0 else 0, span, height, span, skin),
                 over=(x*1.22, drop, z))


def bevel(ramp):
    def shade(s):
        if s.face == 'top': return ramp[-1]
        if s.face == 'bottom': return ramp[0]
        return pick(ramp, len(ramp) - 2 + (s.y == 0) - (s.x >= s.w*.6) - 2*s.y/s.h)
    return shade


def palm(w, arm, mat, drop=.12):
    x = -1 if arm == 'right_arm' else 1
    w.on(arm, (x, 10 + drop, 0),
         (-4, -1, -4, 8, 1, 8, lambda s: mat(s) if s.face == 'bottom' else None),
         over=(0, 1, 0))


# The Cestus. The last turn crosses the first under the lead bosses.
w = Worn('cestus_of_eryx', 61)
ox = hexes('381911 632f1a 944924 c0733d e5a76b')
def rawhide(s):
    return ox[(2, 3, 1, 2, 0, 3, 2, 1)[s.y]]
lead = bevel(hexes('373239 655c58 908780 bdb6a7 e3dac5'))
for arm, sign in ARMS:
    wrap(w, arm, 6.15, 8, rawhide, .25, .85)
    for i, angle in enumerate((21, -24)):
        w.on(arm, (sign, 7.67, -2.36 - i*.24), (-4, -1, -.65, 8, 2, 1, bevel(ox)),
             rot=(0, 0, sign*angle), over=(0, .85, -1))
    w.on(arm, (sign, 9.39, -2.46), (-4.5, -1, -.5, 9, 2, 1, bevel(ox)), *[
        (i*2.2 - 4.3, -1.35, -1.45, 2, 2, 2, lead, {'grow': -.14})
        for i in range(4)], over=(0, .85, -1))

# The Cupped Hand. A curling waterline and a branching fault in the crust.
LAST = {'': None, '/water': hexes('113857 166590 269bc2 75d9ed d6ffff'),
        '/lava': hexes('260f11 57190e b62c0b ff6818 ffd564'),
        '/dark': hexes('040308 090811 131222 211e32 363148'),
        '/bright': hexes('997032 cea64e f4d882 fff1b6 fffff1')}
cracks = ('...#...', '..##..#', '..#..##', '#.####.', '###..#.', '.#...##', '.#....#')
for state, ramp in LAST.items():
    w = Worn('cupped_hand' + state, 62)
    def stain(s, ramp=ramp, state=state):
        x, y = s.x % 7, s.y % 7
        edge = (2, 2, 1, 0, 0, 1, 2)[x]
        if ramp is None:
            if (y - edge) % 4 == 1 and (s.face == 'bottom' or y >= 3):
                return (135, 173, 185) if x < 4 else (98, 139, 159)
            return None
        if s.face != 'bottom' and y < edge: return None
        if state == '/lava':
            if cracks[y][x] == '#': return (ramp[4 if x + y in (4, 5, 8) else 3], True)
            return ramp[int(y < 4)]
        glint = (x in (2, 3) and y == 2) or (x == 1 and y in (3, 4))
        tone = 4 if glint else 3 if y == edge else 2 if y < 5 else 1
        if state == '/dark': tone = max(0, tone - 2)
        return (ramp[tone], True) if state == '/bright' and tone >= 3 else ramp[tone]
    wrap(w, 'right_arm', 6.65, 7, stain, .16, 1)
    palm(w, 'right_arm', stain)


# The Divider. Two banks of bone close around a recessed seam.
BONE = hexes('695444 9d876c caba96 e9dfc3 fff7df')
for name in ('divider', 'divider/resting'):
    w = Worn(name, 63)
    split = hexes('433b39')[0] if name.endswith('resting') else ((157, 234, 255), True)
    def glove(s, split=split):
        if s.face == 'bottom' and s.x in (3, 4): return split
        if s.face == 'front': return BONE[0]
        return pick(BONE, 3 - (s.y == 0) - (s.y > 4) + (s.x < 2))
    wrap(w, 'right_arm', 6.65, 7, glove, .22, 1)
    palm(w, 'right_arm', glove)
    w.on('right_arm', (-1, 6.4, -2.28),
         (-.5, .6, -.5, 1, 7, 1, lambda s, c=split: c),
         (-4.35, 1, -.8, 4, 6, 1, bevel(BONE)),
         (.35, .2, -1.1, 4, 7, 1, bevel(BONE)),
         (-4.1, 5.3, -1.35, 1, 2, 1, bevel(BONE)),
         (1, 5.6, -1.6, 2, 2, 1, bevel(BONE)), over=(0, .9, -1))


# The Second Hand. Frayed ribbing, doubled knuckles and one displaced contour.
w = Worn('second_hand', 64)
WOOL = hexes('34303a 514e59 767580 999ba6 c4c5ca')
def knit(s):
    if s.y < 2: return WOOL[1 + (s.x % 3 == 0)]
    return pick(WOOL, 3 - (s.y >= 5) - (s.x in (2, 5) and s.y > 4) + (s.y == 2))

for arm, sign in ARMS:
    wrap(w, arm, 6.15, 8, knit, drop=1)
    palm(w, arm, knit)
    w.on(arm, (sign, 8.2, -2.37), *[
        (2*i - 3.8, .3 if i in (0, 3) else 0, -.8, 2, 3, 1, bevel(WOOL), {'grow': -.12})
        for i in range(4)], over=(0, .9, -1))

def echo(s):
    if s.face in ('front', 'left', 'bottom', 'back') and s.edge:
        return (183, 202, 221) if s.y < 3 else (123, 149, 177)
w.on('left_arm', (2.15, 5.2, -.95), (-4, 0, -4, 8, 8, 8, echo), over=(.95, .8, -1))

# The Sealed Hand; and when an order waits.
for name in ('sealed_hand', 'sealed_hand/order'):
    w = Worn(name, 65)
    glove = hexes('0c0b10 191620 282431 393444 534e60')
    def kid(s):
        return glove[3 if s.y == 0 else 0 if s.y == 1 else
                     (1 if s.x % 2 else 0) if s.y >= 6 else 2 if s.x < 3 else 1]
    wrap(w, 'right_arm', 5.35, 10, kid, .4, .85)
    palm(w, 'right_arm', kid, .27)
    wax = hexes('510c14 84131c b42529 e34238 ff8264')
    seal = w.on('right_arm', (-3.36, 8, -2.36),
                (-2, -2.5, -1, 4, 5, 2, bevel(wax)),
                (-2.5, -1.5, -1.35, 5, 3, 2, bevel(wax)),
                rot=(0, 42, 0), over=(-1.25, .85, -1))
    w.paint(seal, 1, 'front', 0, 0, ['43321','32131','12110'], dict(zip('01234', wax)))
    if name.endswith('order'):
        w.on('right_arm', (-1, 10.2, -1.8),
             (-2, -.5, -4, 4, 1, 5, bevel(LEATHER)),
             (-1.7, -1.1, -3.5, 3, 1, 3, bevel(LEATHER)),
             rot=(27, -14, 0), over=(0, .85, -1))

# The Alukah. A small iron jaw on a band round the wrist.
w = Worn('alukah', 66)
jaw = bevel(hexes('271e22 48383b 725f5e a99589 d6c8b9'))
blood = bevel(hexes('450811 780c19 b31b29 eb4140'))
w.on('right_arm', (-1.35, 7.95, -2.15),
     (-2, -2, -.7, 4, 1, 1, jaw), (-2, 1, -.9, 4, 1, 1, jaw),
     (-2.7, -1.4, -1.2, 1, 3, 1, jaw), (1.7, -1.4, -1.2, 1, 3, 1, jaw),
     (-1.5, -1.3, -1.5, 1, 1, 1, bevel(BONE)),
     (.5, -1.3, -1.5, 1, 1, 1, bevel(BONE)),
     (-.5, .35, -1.6, 1, 1, 1, bevel(BONE)),
     (-.5, 1.75, -.4, 1, 3, 1, blood), over=(0, .85, -1))
wrap(w, 'right_arm', 7.45, 2, iron(hexes('241a1a 3f3030 5d4a48 7f6a66'), base=1.2), .25)
palm(w, 'right_arm', lambda s: blood(s) if s.x == 3 + (s.y < 4) and s.y >= 2 else None)

# The Burner. Broken ends turned in towards a live coal, on a band.
w = Worn('burner', 67)
char = bevel(hexes('120e14 2f2021 583b37 85574a ac7961'))
w.on('right_arm', (-.8, 8.6, -2.18), (-2, .6, -.8, 4, 1, 1, char),
     (-2.65, -1.1, -1.1, 1, 2, 1, char), (1.65, -1.1, -1.1, 1, 2, 1, char),
     over=(0, 0, -1))
for sign in (-1, 1):
    w.on('right_arm', (-.8 + sign, 8.2, -2.45), (-.5, -2, -.9, 1, 2, 2, char),
         rot=(0, 0, -sign*26), over=(0, 0, -1))
def ember(s):
    return (hexes('970d10 e62413 ff5120 ffb647')[3 - 2*s.y - s.x] if s.face == 'front' else (201, 29, 13), True)
w.on('right_arm', (-.8, 7.55, -2.58), (-1, -1, -1, 2, 2, 2, ember),
     beat=.09, over=(0, 0, -1))
wrap(w, 'right_arm', 8.2, 2, iron(hexes('120d0e 251b1b 3a2b29 55413d'), base=1.4), .25)

# The Shield of Faith. A stepped iron bezel, inset enamel and a gold wick.
w = Worn('shield_of_faith', 68)
wrap(w, 'left_arm', 6.05, 2, bevel(LEATHER))
steel = bevel(hexes('253343 49596e 728699 aec4d2 e6f3fa'))
def enamel(s):
    if s.face != 'front': return steel(s)
    return LEATHER[4 if s.x + s.y < 4 else 3]
disc = w.on('left_arm', (1.45, 6.55, -2.58),
            (-3.5, -2.5, -.6, 7, 5, 1, steel),
            (-2.5, -3.5, -.9, 5, 7, 1, steel),
            (-2.5, -2.5, -1.25, 5, 5, 1, enamel),
            rot=(0, -10, 0), over=(.25, 0, -1))
w.paint(disc, 2, 'front', 1, 0, ['..b', '.bc', 'cbc', 'ab.', '.a.'], FLAME)

# The Twin Bands: stone on one, gold on the other; and changed over.
for name, flip in (('twin_bands', 0), ('twin_bands/changed', 1)):
    w = Worn(name, 69)
    stone_band = hexes('37393e 565963 888b92 b7b8ba d8d9d8')
    rose_band = hexes('662f25 984a37 cf7759 f3a584 ffceb0')
    for i, (arm, _) in enumerate(ARMS):
        def armlet(s, ramp=(stone_band, rose_band)[i ^ flip]):
            return pick(ramp, (3, 2, 2, 0)[s.y] + (s.x in (1, 2)) - (s.x >= 6))
        wrap(w, arm, 2.65, 4, armlet, .46)

# The Poisoner. The root is bound in olive metal. The point turns back in.
w = Worn('poisoner', 70)
adder = hexes('11170e 29351a 51642a 899b42 bbca64')
wrap(w, 'left_arm', 3.35, 3, bevel(adder), .44)
w.on('left_arm', (2.65, 3.95, -2.65),
     (-2, -1, -.8, 4, 2, 2, bevel(adder)),
     (-1.5, .65, -1.25, 3, 3, 2, bevel(BONE)),
     (-.8, 3.2, -1, 2, 2, 2, bevel(BONE)),
     (-1.65, 4.65, -.75, 2, 1, 1, bevel(BONE)),
     (-2.1, 5.35, -.95, 1, 2, 1, bevel(hexes('50630b 92b217 bbe029 f1f680 ffff98'))),
     rot=(-13, 0, -17), over=(.9, 0, -1))

def wrist_wrap(w, arm, y, height, mat):
    # Each side slides out independently to clear a sleeve of iron.
    k = 1 if arm == 'left_arm' else -1
    for side in (-1, 1):
        w.on(arm, (k, y, side * 1.75), (-5, 0, -1.5, 10, height, 3, mat),
             over=(0, 0, side))
        w.on(arm, (k + side * 1.55, y, 0), (-1.5, .25, -4.5, 3, height, 9, mat),
             over=(side * 1.55, 0, 0))
        for end in (-1, 1):
            w.on(arm, (k + side * 1.95, y, end * 1.95),
                 (-1.5, -.25, -1.5, 3, height, 3, mat),
                 over=(side * 1.25, 0, end))


# The Sleepwalker: silk three times round, and a bow whose end lifts by itself.
w = Worn('sleepwalker', 71)
SILK = hexes('3f2a66 6440a0 8f66d0 bd9cf0')
w.on('left_arm', (0, 6, 0), (-2, 0, -4, 8, 6, 8, lambda s: None if s.face in ('top', 'bottom') or s.y % 2 else pick(SILK, 2 + s.light + s.r.uniform(-.5, .5)), {'grow': .35}))
for t in (38, -38): w.on('left_arm', (3.4, 7, 0), (0, -1, 0 if t > 0 else -5, 1, 3, 5, cloth(SILK, folds=.6)), rot=(t, 0, 0), sway=5)
w.on('left_arm', (3.5, 7.4, 0), (0, 0, -.5, 1, 7, 1, cloth(SILK, folds=.6)), rot=(0, 0, -46), sway=22)

# Dulcinea's Favour. Pinched loops with two uneven, forked ends.
w = Worn('dulcineas_favour', 72)
YELLOW = hexes('755421 aa8435 d7b654 f1d883 fff1bc')
wrap(w, 'right_arm', 1.7, 2, bevel(YELLOW))
knot = (-3.35, 2.25, -2.32)
lift = (-1.2, 0, -1)
w.on('right_arm', knot, (-1.6, -1.4, -2, 3, 3, 3, bevel(YELLOW)), over=lift)
def ribbon(s):
    if s.face in ('front', 'back') and s.y == s.h-1 and s.x == 1: return None
    return pick(YELLOW, 3 - (s.x == 2) - (s.y < 2) + (s.y in (3, 4)))
for sign in (-1, 1):
    w.on('right_arm', knot, (1 if sign > 0 else -5, -1.5, -1, 4, 3, 2, bevel(YELLOW)),
         rot=(0, 12*sign, -18*sign), over=lift)
    w.on('right_arm', knot, (-1.5, 1, -1, 3, 9-sign, 1, ribbon),
         rot=(23 if sign < 0 else -8, 0, -sign*21), hem=52, sway=9, over=lift)

# The Four Rivers. Diagonal picks cross each cord, reversing on the next.
RIVER = {'earth': hexes('120f11 261f1c 433930 66564a 958675'),
         'fire': hexes('501511 872618 bd4520 e47338 ffab63'),
         'water': hexes('293214 4b5e21 798b30 a9bc50 d1de80'),
         'air': hexes('785116 b08221 dfb53e f6d765 fff0a5')}
for on in ('', *RIVER):
    w = Worn('four_rivers' + ('/' + on if on else ''), 73)
    for i, (key, ramp) in enumerate(RIVER.items()):
        active = key == on
        def braid(s, ramp=ramp, active=active, step=1 if i % 2 else -1):
            n = (s.x + step*s.y) % 4
            tone = (1, 3, 2, 1)[n] - s.y
            return (pick(ramp, tone + 2), True) if active else ramp[tone]
        wrap(w, 'left_arm', 4.65 + i*1.12, 2, braid, .83 if active else .32, span=9)
    for i, ramp in enumerate(RIVER.values()):
        w.on('left_arm', (3.62, 6.65, -.2), (-.5, 0, i-2, 2, 4+i%2, 1, bevel(ramp), {'grow': -.1}),
             rot=(i*13-20, 0, -16), sway=6, over=(1.22, 0, 0))

# The Void Sling. Swept limbs, a short stock and two inward-facing claws.
w = Worn('void_sling', 74)
black = bevel(hexes('0c0e19 1b2231 324055 526881 91abbe'))
wrap(w, 'left_arm', 5.2, 3, black, .36)
stock = (3.55, 6.05, -.65)
mount = (1.22, 0, -.5)
w.on('left_arm', stock, (-.6, -1, -4, 2, 2, 9, black),
     (-1, -1.5, -1.5, 3, 3, 3, black), over=mount)
for sign in (-1, 1):
    w.on('left_arm', stock, (-.4, 0 if sign > 0 else -6, -1, 2, 6, 2, black),
         rot=(-sign*32, 0, 0), over=mount)
    w.on('left_arm', stock, (-.65, sign*5-1, -5.8, 2, 2, 3, steel),
         (.25, sign*2-1, -6.5, 2, 2, 4, black), over=mount)
    w.on('left_arm', (4.34, 6.05 + sign*2.5, -3.1),
         (-.5, -6 if sign > 0 else 0, -.5, 1, 6, 1, black),
         rot=(-sign*26, 0, 0), over=mount)
def pearl(s):
    ramp = hexes('301049 542080 8938b6 c079ed f2d7ff')
    tone = 4 - s.x - s.y if s.face in ('front', 'left') else 2 if s.face == 'top' else 0
    return (pick(ramp, tone), True) if tone >= 3 else pick(ramp, tone)
w.on('left_arm', stock, (.5, -1.5, -6.2, 3, 3, 3, pearl), over=mount)

w = Worn('pearl_sling', 75)
WOOD = hexes('3a2616 5b3f25 7f5b37 a37c50')
wrap(w, 'left_arm', 5.35, 4, bevel(HIDE), .42)
stock = bevel(WOOD)
glass = bevel(hexes('163137 295455 47827c 89c7b3 d4f7de'))
sling = w.on('left_arm', (3.43, 6.3, -1.65),
             (-1, -1, -3, 2, 2, 10, stock),
             (.65, -2, -2, 4, 4, 5, glass),
             (1.2, -1.5, 2.6, 3, 3, 2, glass),
             (1.65, -1, 4.3, 2, 2, 2, bevel(HIDE)),
             (1.4, -1.5, -2.45, 3, 3, 1, glass),
             rot=(0, -17, 0), over=(1.28, 0, -1))
gleam = dict(zip('dghvp', hexes('183739 57968d c7ffe7 9e48d1 ee9cff')))
w.paint(sling, 1, 'left', 0, 0, ['hhggg','gpgpg','dvdvd','ddddd'], gleam, 'pv')
w.paint(sling, 4, 'front', 0, 0, ['hhg','ggd','ddd'], gleam)
for k in (-1, 1):
    w.on('left_arm', (3.95, 6.3, -3),
         (-1 + k*.13, 0 if k > 0 else -6, -1, 2, 6, 2, stock),
         (-.5, 5 if k > 0 else -8, -.5, 1, 3, 1, bevel(HIDE)),
         rot=(k*33, 0, 0), over=(1.28, 0, -1))
    w.on('left_arm', (3.95, 6.3, 1.42),
         (-.5 + k*.12, 0 if k > 0 else -8, -.5, 1, 8, 1, bevel(LEATHER[:4]), {'grow': -.18}),
         rot=(-k*34, 0, 0), over=(1.28, 0, -1))
w = Worn('backblast', 76)
OLIVE = hexes('202214 414524 686c31 98984d c5bf6b e1d98b')
def tube(s):
    if s.face in ('top', 'bottom'):
        r = max(abs(s.x - 3), abs(s.y - 3))
        return (16, 14, 13) if r < 2 else OLIVE[0] if r < 3 else OLIVE[3]
    return pick(OLIVE, 2 + (s.x in (1, 2)) + (s.x == 1) - (s.x == s.w - 1)
                - (s.y == s.h - 1) + s.light)

for y in (4.3, 7.6):
    wrist_wrap(w, 'right_arm', y, 2, lambda s: pick(HIDE, 2.6 + s.light - s.y))
    w.on('right_arm', (-1.15, y - .15, -3.6), (-3, 0, -3, 6, 2, 6, lambda s: pick(HIDE, 2.8 + s.light - s.y)),
         over=(0, 0, -1))
w.on('right_arm', (-1.15, 2, -3.6),
     (-2.5, 0, -2.5, 5, 17, 5, tube),
     (-3.5, -.7, -3.5, 7, 3, 7, tube),
     (-3.5, 14.6, -3.5, 7, 4, 7, tube), over=(0, 0, -1))
w.on('right_arm', (-2.05, 5.7, -3.5), (-1, -1, -4, 2, 2, 5, wood(WOOD, along='z')),
     rot=(20, 90, 0), over=(0, 0, -1))
paper = w.on('right_arm', (-2.05, 3, -5.25), (-1.5, 0, -.5, 3, 4, 1, flat(TAG)),
             rot=(-12, 22, 14), sway=7, over=(0, 0, -1))
w.paint(paper, 0, 'front', 0, 0, ['.o.', '...', 'oo.', '.o.'], {'o': HIDE[1]})

# Goliath's Greaves: battered, too large, tied on with rope.
w = Worn('goliaths_greaves', 77)
OLD_BRONZE, GREEN = hexes('2c1a10 53321a 7c5128 a87838 d6a85c f4dc9c'), hexes('27463c 3f6e5c 649980 8cbca0')
def beaten(s):
    """One plate of old bronze, shaped to the shin: cut to a curve above and below, a ridge down the front, green where the rain has run."""
    if s.face in ('top', 'bottom', 'back'): return None
    if s.face == 'right' and s.x < 3 or s.face == 'left' and s.x > 4: return None
    c = abs(s.x - 3.5) if s.face == 'front' else 4
    top, foot = (0 if c < 2 else 1 if c < 4 else 2), s.h - (1 if c < 3 else 2 if c < 4 else 3)
    if not top <= s.y <= foot: return None
    if s.y in (top, foot): return pick(OLD_BRONZE, 4 + s.r.uniform(-.4, .4))
    if s.y in (top + 1, foot - 1): return pick(OLD_BRONZE, .8)
    if s.face == 'front' and s.noise(s.X * 1.6 + 31, s.Y * .45, s.Z, 3) > .5 - s.y * .02: return pick(GREEN, 1 + s.light + s.r.uniform(-.5, .8))
    t = 2.2 + s.light + .7 * s.noise(s.X, s.Y, s.Z, 4) + (1.1 if c < 1 else .2 if c < 2 else -.5)
    # The muscle of the calf, beaten out on each side.
    if s.face != 'front': t += .9 * math.sin(s.y * .55)
    return pick(OLD_BRONZE, t + s.r.uniform(-.2, .2))
for b, k in LEGS:
    w.on(b, (0, 4.6, 0), (-4, 0, -4, 8, 14, 8, beaten, {'grow': .55}))
    w.on(b, (0, 4.2, -2.5), (-3, -3, -1, 6, 4, 1, metal(OLD_BRONZE, base=2.2, shine=.8)), (-2, -4, -1, 4, 6, 1, metal(OLD_BRONZE, base=2.6, shine=.8)), (-1, -2, -2, 2, 2, 1, metal(OLD_BRONZE, base=4)), rot=(-8, 0, 0))
    for y in (6.4, 9.2): w.on(b, (0, y, 0), (-4, 0, -4, 8, 1, 8, lambda s: pick(hexes('3c2a1a 5a4028 7a5a3a'), 1 + s.r.uniform(-.5, .5)) if s.face == 'back' or s.face == 'right' and s.x < 3 or s.face == 'left' and s.x > 4 else None, {'grow': .5}))

# Vulcan's Brace, on the left leg only.
w = Worn('vulcans_brace', 78)
# Turn the two rails around the front corners so both show in profile.
for y in (2, 8.6):
    for k in (-1, 1):
        w.on('left_leg', (0, y, k*2.25), (-5, 0, -.5, 10, 3, 1, bevel(HIDE)),
             over=(0, 0, k*.55))
        w.on('left_leg', (k*2.26, y, 0), (-.5, -.25, -5, 1, 3, 10, bevel(HIDE)),
             over=(k*.55, 0, 0))
for k in (-1, 1):
    w.on('left_leg', (k*1.86, 6, -2.57),
         (-1, -9, -.6, 2, 9, 2, bevel(IRON)),
         (-1, .4, -.6, 2, 9, 2, bevel(IRON)),
         (-1.5, -1.5, -1.2, 3, 3, 3, bevel(IRON)),
         (-.5, -.5, -1.7, 1, 1, 1, bevel(LEATHER[:4])),
         rot=(0, -k*27, 0), over=(k*.55, 0, -.55))

# Feet: the Shoes of Peace, the Hindering Step, the Winged Sandals, the Moon Boots, Bare Feet.
w = Worn('shoes_of_peace', 79)
def kidskin(s):
    if s.face == 'top' and s.box['size'][2] > 5: return None
    return pick(LEATHER, 3 + s.light - (s.x == s.w - 1) - (s.y == s.h - 1))

def wraps(s):
    return pick(LEATHER, 1 + s.light + (s.y == 0) - ((s.round - s.y) % 5 == 0))

for b, k in LEGS:
    # Stagger overlapping soles slightly so they never share a plane at rest.
    w.on(b, (.45 * k, 9.1 + .06 * k, .06 * k),
         (-5, 0, -5.4, 10, 5, 11, kidskin),
         (-4.5, 1.75, -7.5, 9, 3, 4, kidskin),
         (-5.3, 4.6, -7.8, 11, 2, 14, wraps))
    n = w.on(b, (2.95 * k, 8.8, -.6), (-.5, 0, -1, 1, 4, 3, flat(LEATHER[2])))
    w.paint(n, 0, 'left' if k > 0 else 'right', 0, 0, ['.b.', '.cb', 'bcb', '.a.'], FLAME)
    for direction in (-1, 1):
        w.on(b, (.45 * k, 9.8, -2.9 - direction * .12), (-2, -.5, -.5, 4, 1, 1, flat(LEATHER[1])),
             rot=(0, 0, direction * 28))
w.on('left_leg', (.5, 9.8, -3), (-.5, 0, -.5, 1, 6, 1, flat(LEATHER[1])),
     rot=(-28, 0, -50), sway=9)

w = Worn('hindering_step', 80)
STEEL = hexes('19202d 303e53 4a6076 71899e a6bac8 d4e1df')
def blued(s):
    if s.face == 'front' and s.y < 3 and 1 < s.x < 8: return None
    if s.face in ('top', 'bottom'): return None
    return pick(STEEL, (4 if s.y in (0, 3) else 1 if s.y in (1, 7) else 2)
                + s.light + (s.x in (1, 2)))

def shard(s):
    return pick(STEEL, 2 + s.light + (s.y == 0) + (s.x == 0) - (s.y == 2))

for b, k in LEGS:
    w.on(b, (.4 * k, 7.8 + .06 * k, .25 + .06 * k), (-5, 0, -6, 10, 8, 12, blued))
    w.on(b, (3 * k, 9.6, 1.5), (-.5, -2, -2, 1, 4, 4, shard),
         (-.5 + .6 * k, -1, -1, 1, 2, 2, flat(BRONZE[3])), rot=(35, 0, 0))
    for i, angle in enumerate((55, 23, -9)):
        length = (7, 8, 6)[i]
        w.on(b, (1.75 * k, 8.4 + i, 2.9),
             (-1.5, -1, 0, 3, 2, length, shard),
             (-1, -1.6, length - 1, 2, 2, 3, shard),
             rot=(angle, k * (24 + i * 6), 0), hem=14)

w = Worn('winged_sandals', 81)
def straps(s):
    if s.face in ('top', 'bottom'): return None
    if s.y in (0, 1, 9, 10) or s.face == 'front' and abs(abs(s.x - 4.5) - abs(s.y - 5)) < 1:
        return pick(BRONZE, 2 + (s.y % 2 == 0) - (s.x == 9))

def quill(s):
    return pick(LEATHER, 3 + s.light - (s.y == 1) - (s.x == s.w - 1))

for b, k in LEGS:
    w.on(b, (.45 * k, 6.3 + .06 * k, .06 * k),
         (-5.4, 10, -7, 11, 2, 13, lambda s: pick(HIDE, 3 + s.light - s.y)),
         (-5, 0, -5.4, 10, 11, 11, straps))
    w.on(b, (3 * k, 10, 1.4), (-1, -2, -2, 2, 4, 4, metal(BRONZE)), rot=(32, 0, 0))
    for j, angle in enumerate((58, 36, 12)):
        w.on(b, (3.1 * k, 9.5 + j * .38, 1.5),
             (-1, -1, 0, 2, 2, 9 - j * 2, quill),
             (-1.25, -1.25, -.4, 2, 2, 4 - j, flat(BRONZE[3 - j % 2])),
             rot=(angle, 31 * k, 0), sway=9)

w = Worn('moon_boots', 82)
QUILT = hexes('545369 858598 a8aabb d4d3d9 ecebea fffdf5')
def quilt(s):
    if s.face == 'top' and s.box['size'][2] >= 11: return None
    return pick(QUILT, 4 + s.light - (s.x >= s.w - 2) - (s.y == s.h - 1)
                - (s.x == 0) + (s.x in (2, 3)))

def tread(s):
    return pick(QUILT, 2 if s.y == 0 else 0 if s.round % 4 < 2 else 1)

for b, k in LEGS:
    n = w.on(b, (.65 * k, 6.1 + .06 * k, .06 * k),
             (-5.5, 0, -6, 11, 4, 12, quilt),
             (-5.2, 3.6, -5.6, 10, 6, 11, quilt),
             (-4.7, 5, -7, 9, 4, 4, quilt),
             (-5.4, 6.6, -8.5, 11, 3, 4, quilt),
             (-5.8, 9.3, -8.7, 12, 3, 15, tread))
    w.paint(n, 0, 'front', 3, 0, ['.bbb.', 'badcb', 'baccb', '.aaa.'], dict(zip('abcd', QUILT)))

w = Worn('bare_feet', 83)
EARTH = hexes('492219 74351f 9f482c c56a40 e5935c f4bb83')
def fired(s):
    if s.face in ('top', 'bottom'): return None
    if (s.round + (0, 1, 1, 2)[s.y]) % 9 == 0: return EARTH[0]
    return pick(EARTH, 3 + s.light - s.y * .6 + .8 * s.noise(s.X, s.Y, s.Z, 3))

band(w, 'left_leg', 8.8, 4, fired, 1.4)
stamp = w.on('left_leg', (.1, 9.6, -2.9), (-2.5, -2, -1, 5, 5, 2, flat(EARTH[2])),
             rot=(0, 0, -12))
w.paint(stamp, 0, 'front', 0, 0, ['deeed', 'dbbbd', 'caadc', 'baedb', 'abbba'],
        dict(zip('abcde', EARTH)))
for i in range(4):
    w.on('left_leg', (-.9 + i * .7, 8.7 - i * .12, -2.65),
         (-.5, -.5, -.5, 1, 1, 1, flat(EARTH[3 + i % 2])), rot=(0, 0, 15))

# The Fig Leaf, before and behind.
w = Worn('fig_leaf', 84)
LEAF = hexes('1f3d1a 336027 4d8437 74ab50 a3cf78')
def leaf(s):
    """Five lobes: one down, two out to the sides and two above them."""
    if s.face not in ('front', 'back'): return None
    x, y = (s.x - (s.w - 1) / 2) / (s.w / 2), s.y / (s.h - 1)
    for a, long in ((0, 1.0), (52, .95), (-52, .95), (105, .72), (-105, .72)):
        dx, dy = math.sin(math.radians(a)), math.cos(math.radians(a))
        u, v = x * dx + (y - .32) * 1.5 * dy, x * dy - (y - .32) * 1.5 * dx
        if -.1 < u < long and abs(v) < .3 * math.cos((u / long - .45) * 2.1): return LEAF[4] if abs(v) < .06 else pick(LEAF, 2.2 - abs(v) * 3 + .6 * s.noise(s.X, s.Y, s.Z, 2))
    return LEAF[3] if abs(x) < .1 and y < .3 else None
w.on('body', (0, 10.2, -2.7), (-6, -1, 0, 13, 14, .01, leaf), rot=(-5, 0, 0), sway=5)
w.on('body', (0, 10.4, 2.7), (-4, 0, 0, 9, 10, .01, leaf), rot=(5, 0, 0), sway=5)

# Backs: the Pilgrim's Burden, the Brass Choir, Araphel, the Dispersion.
w = Worn('pilgrims_burden', 85)
CANVAS = hexes('4a3a26 6b5639 8c7450 ab9169 c9b28a')
def patched(s):
    return pick(CANVAS, 2 + s.light + (s.y < 2) - (s.y >= s.h-2) - (s.x >= s.w-2))


bag = w.on('body', (0, 0, 4.4),
           (-8, -13, 0, 16, 35, 9, patched),
           (-7, 9, 8.5, 14, 11, 4, patched),
           (-7.5, 8, 11, 15, 4, 2, patched),
           (-8.5, -11, 7.4, 17, 10, 3, patched),
           (-2, -3, 9.9, 4, 6, 1, bevel(HIDE)),
           (-1.5, -.5, 10.35, 3, 2, 1, bevel(BRONZE)),
           (-6, 1, -5, 12, 19, 6, bevel(HIDE)), over=(0, 0, 1))
patch = dict(zip('brtgo', hexes('583425 994d39 bf7558 566347 808968')))
w.paint(bag, 0, 'back', 1, 14, ['btttb','trrrt','trrrt','btttb'], patch)
w.paint(bag, 1, 'back', 7, 4, ['boooob','oggggo','oggggo','boooob'], patch)
w.paint(bag, 3, 'back', 10, 3, ['btttb','trrrt','trrrt','trrrt','btttb'], patch)
roll = bevel(hexes('57251e 82392c a4513c c27157 e39a78'))
w.on('body', (0, -8.05, 6.6), (-12, -3.5, -4, 24, 7, 8, roll),
     (-11.5, -4, -3, 23, 8, 6, roll), over=(0, 0, 1))
for k in (-1, 1):
    w.on('body', (k*3.85, -8.05, 6.6), (-1, -4.4, -4.45, 2, 9, 9, bevel(HIDE)), over=(0, 0, 1))
    w.on('body', (k*3.48, .1, -2.32), (-1, -1, -.5, 2, 13, 1, bevel(HIDE)),
         (-1.5, 9, -1, 3, 2, 2, bevel(BRONZE)), rot=(0, 0, k*8), over=(0, 0, -1))
    w.on('body', (k*2.76, 5.4, -2.29), (-1, 0, -.7, 2, 9, 1, bevel(HIDE)),
         rot=(0, 0, -k*16), over=(0, 0, -1))
    w.on('body', (k*3.5, -.25, -2.5), (-1, -1, 0, 2, 2, 15, bevel(HIDE)),
         over=(0, -.72, -1))

w = Worn('brass_choir', 86)
BRASS = hexes('3d2a10 6d4d1c a0762c cfa348 f4d68a')
tarnish = metal(BRASS, stain=hexes('26382e 3f5a46'))
w.on('body', (0, 1, 2.3), (-7, 0, 0, 14, 16, 8, tarnish), (-5, -2, 1, 10, 2, 6, tarnish), (-6, 3, 8, 12, 9, 3, tarnish), over=(0, 0, 1))
r = random.Random(3)
for i in range(9):
    a = (i - 4) * 15 + r.uniform(-7, 7); h = r.randint(10, 19)
    n = w.on('body', ((i - 4) * .8, 1.6, 4 + (i % 3) * 1.1), (-1, -h, -1, 2, h, 2, tarnish), (-2, -h - 4, -2, 4, 4, 4, tarnish), over=(0, 0, 1), rot=(-16 + (i % 3) * -10, 0, a), sway=2.5, beat=.012 * (i % 4))
    for f in ('back', 'front'): w.paint(n, 1, f, 0, 0, ['....', '.##.', '####', '.##.'] if i % 2 else ['.##.', '####', '.##.', '....'], {'#': (24, 8, 10)})

w = Worn('araphel', 87)
night = hexes('050510 0c0d1b 232839 606982 99a8c2 d7e3f3')
for i in range(16):
    def rim(s, i=i):
        if s.face == 'top' or (s.face in ('front', 'back') and s.y == 0):
            return (night[5 if i in (0, 13, 14, 15) else 4 if i in (1, 2, 7, 8, 12) else 3], True)
        return night[1 if s.y == 1 else 0]
    w.on('body', (0, 1.45, 4 + .14*(i % 2)), (-4.5, -21, -1, 9, 5, 2, rim),
         rot=(0, 0, 22.5*i))

w = Worn('dispersion', 88)
CROW = hexes('06090d 0d171b 162d2c 255046 447d68')


def raven(s):
    if s.face not in ('front', 'back'): return CROW[1]
    if s.y == 0 and s.x in (0, 3): return None
    if s.y % 5 == 3 and s.x == 3: return None
    return CROW[(1, 3, 4, 2)[s.x] if s.y < 4 else (0, 1, 2, 1)[s.x]]


w.on('body', (0, .45, 0), (-9, -1, -6, 18, 3, 12, bevel(CROW)), over=(0, -.45, 0))
w.on('body', (0, .7, -3.25), (-7, -1, -.5, 14, 3, 2, bevel(CROW)), over=(0, .38, -1))
for i in range(-7, 8):
    a = i*22
    x, z = math.sin(math.radians(a)), math.cos(math.radians(a))
    length = 6 if abs(i) >= 6 else 13 + i % 2*2
    w.on('body', (4.45*x, .65, 3.85*z), (-2, -length, -.5, 4, length+1, 1, raven),
         rot=(-36, a, 0), sway=2, over=(x*.88, -.3, z*.95))

# The Ouroboros, round the finger next to the thumb, its head over its tail.
w = Worn('ouroboros', 89)
SNAKE = hexes('162e29 294735 476644 749563 a5bd79 d8dba0')
def serpent(s):
    return pick(SNAKE, 2 + s.light + (s.y == 0) + (s.x // 2 % 2))

wrist_wrap(w, 'right_arm', 8.3, 2, serpent)
jaw = w.on('right_arm', (-1.55, 8.7, -2.75),
           (-2.5, -2, -1, 5, 4, 2, serpent), (1.8, -.6, -.6, 3, 1, 1, serpent),
           rot=(0, 0, 9), over=(0, 0, -1))
w.paint(jaw, 0, 'front', 0, 0, ['cdda_', 'dgdec', 'cbaaa', '_ccdb'],
        dict(zip('abcdeg', [*SNAKE[:5], (255, 194, 56)])))

# The Carp's Tail, on land: two rows of scales and paired ventral fins.
w = Worn('carps_tail', 90)
KOI = hexes('691e17 a62e18 d94b20 f68936 ffc767')
PEARL = hexes('904633 bd7551 e8ac79 ffdda7 fff4df')


def koi(s):
    if s.face == 'top': return KOI[2]
    if s.face == 'bottom': return KOI[0]
    row, y = divmod(s.y, 3)
    x = (s.x + row * 2) % 4
    ramp = PEARL if s.w == 20 and 11 <= s.x + row * 2 <= 14 else KOI
    return ramp[((3, 4, 3, 2), (0, 3, 2, 0), (2, 0, 0, 2))[y][x]]


def koi_fin(s):
    """A swept fan, narrow at the root, its rays fraying to pearl at the trailing edge."""
    if s.face not in ('left', 'right'): return None
    x = s.x if s.face == 'left' else s.w - 1 - s.x
    t = s.y / (s.h - 1)
    lead = int(5 - 5 * t ** .8)
    trail = int(8 + 2 * min(1, t * 1.6)) - (x % 2 if t > .5 else 0)
    if not lead <= x < trail or (s.y == s.h - 1 and x % 3 == 1): return None
    if x == lead: return KOI[1]
    ray = (x - lead) % 3 == 0
    return (KOI[2] if ray else KOI[3]) if t < .45 else (KOI[3] if ray else PEARL[3]) if t < .8 else PEARL[3 if ray else 4]


for k in (-1, 1):
    w.on('body', (0, 10, 2.45 * k), (-10, -2, -.5, 20, 6, 1, koi), over=(0, 0, k))
    w.on('body', (4.48 * k, 10, 0), (-.5, -1.6, -5, 1, 5, 10, koi), over=(.8 * k, 0, 0))
    for z in (-1, 1):
        w.on('body', (4.46 * k, 10, 2.3 * z), (-2, -1.3, -.5, 4, 5, 1, koi),
             rot=(0, 45 * k * z, 0), over=(.6 * k, 0, .6 * z))
    w.on('body', (4.9 * k, 10.6, -.4), (-.5, 0, -5, 1, 12, 10, koi_fin),
         rot=(38, 0, -24 * k), over=(1 * k, 0, 0), sway=3)

# The Six Wings, folded: two up beside the head, two at the back, two down about the legs, with eyes among the feathers.
w = Worn('six_wings', 91)
PLUME = hexes('938e80 bdb9aa dad8cb f2f0e6 fffef6')
EYED = dict(zip('wgb#', hexes('fffdf1 cc9942 4383a4 171622')))


def flight_feather(s):
    if s.face not in ('front', 'back'): return pick(PLUME, 1 + s.light)
    return PLUME[1 if s.y >= s.h-2 else 2 if s.x == 0 else 4 if s.x == 1 else 3]


for k in (-1, 1):
    # Each shoulder bends into three trailing primaries. The inner pair hangs longest.
    for tier, (y, reach, angle, length) in enumerate(((1, 22, 106, 29), (3, 16, 72, 31), (5, 10, 39, 32))):
        slope = (4, 16, 34)[tier]
        z = 2.3 + (reach-4)*.5*math.tan(math.radians(slope))
        root = 1.5*k
        elbow = (root + k*(reach-4)*.5*math.sin(math.radians(angle)),
                 y + (reach-4)*.5*math.cos(math.radians(angle)), z)
        shoulder = w.on('body', (root, y, 2.3), (-3, 0, -1, 6, reach, 2, bevel(PLUME)),
                        rot=(slope, 0, -k*angle), over=(0, 0, 1))
        for j in range(3):
            w.on('body', (elbow[0]+k*(j-1)*1.15, elbow[1], z+j*.31),
                 (-2, -.5, -.5, 4, length-j*4, 1, flight_feather),
                 rot=(5, 0, -k*(6+5*j-tier*4)), hem=5, over=(0, 0, 1))
        cover = w.on('body', (elbow[0], elbow[1]-1.45, z+1.18),
                     (-3.5, 0, -1, 7, 12, 2, bevel(PLUME)),
                     rot=(4, 0, -k*(10-tier*4)), hem=5, over=(0, 0, 1))
        for part, row in ((shoulder, reach//2-2), (cover, 3)):
            for face in ('back', 'front'):
                w.paint(part, 0, face, 0, row, ['.gggg.', 'wwb#ww', '.gggg.'], EYED)
