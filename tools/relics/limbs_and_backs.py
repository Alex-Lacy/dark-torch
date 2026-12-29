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
    w.on('right_arm', (0, 5.6, 0), (-6, 0, -4, 8, 9, 8, cloth(hexes('0c0b0f 17151b 24212a 35313d'), folds=.4, down=.5), {'grow': .3}))
    w.on('right_arm', (-3.3, 8, 0), (-.5, -2, -2, 1, 4, 4, clay(hexes('5c0d12 8f1a1e c22e2c e05a4c'))))
    if name.endswith('order'): w.on('right_arm', (-1, 10.6, -1), (-2, -1, -3, 4, 1, 5, flat((236, 226, 196), 8)), rot=(20, 14, 0))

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
    mats = [stone(hexes('55585c 73777c 92969b b2b6ba'), base=1.8), metal(hexes('6b3326 a85a44 dd8c6c ffc0a0'))]
    for i, (b, k) in enumerate(ARMS): band(w, b, 2.6, 5, open_ended(mats[i ^ flip]), .5)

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
band(w, 'left_arm', 5, 4, open_ended(cloth(HIDE, folds=.4)), .4)
w.on('left_arm', (3.5, 6.4, 0), (0, -1, -5, 1, 2, 8, wood(WOOD, along='z')), (.6, -1.5, -3, 3, 3, 4, lambda s: (120, 176, 160) if s.edge else (54, 96, 92)), (.9, -1, 1, 2, 2, 1, wood(hexes('8f7a57 c2ac80'))), over=(.6, 0, 0))
w.paint('p1', 1, 'left', 0, 1, ['.v.v'], {'v': (200, 110, 255)}, 'v'); w.paint('p1', 1, 'front', 0, 1, ['v.v'], {'v': (200, 110, 255)}, 'v')
for t in (24, -24): w.on('left_arm', (3.7, 6.4, -2), (0, 0 if t > 0 else -7, -.5, 1, 7, 1, wood(WOOD)), rot=(t, 0, 0), over=(.6, 0, 0))
w = Worn('backblast', 76)
OLIVE = hexes('2a2f1a 414829 5a6339 76804e')
def tube(s):
    if s.face in ('top', 'bottom') and .5 < s.x < s.w - 1.5 and .5 < s.y < s.h - 1.5: return (12, 10, 10)
    return pick(OLIVE, 1.7 + s.light + .6 * s.noise(s.X, s.Y, s.Z, 4) - 1.6 * (s.y < 2 or s.y > s.h - 3) * (s.face not in ('top', 'bottom')))
for y in (4.6, 8): band(w, 'right_arm', y, 2, open_ended(cloth(hexes('6a5c3e 8f7f58 b3a276'), folds=.3)), .4)
w.on('right_arm', (-4.9, 1.6, 0), (-3, 0, -3, 6, 19, 6, tube), over=(-.6, 0, 0))
tag(w, 'right_arm', (-5, 3, 1.7))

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
for x in (-2.7, 2.7): w.on('left_leg', (x, 1.4, 0), (-.5, 0, -1, 1, 9, 2, iron(IRON, base=2.2)), (-1, 8, -1.5, 2, 3, 3, iron(IRON, base=3)), (-.5, 11, -1, 1, 9, 2, iron(IRON, base=2.2)))
for y in (2, 8.6): band(w, 'left_leg', y, 3, open_ended(cloth(HIDE, folds=.4)), .4)

# Feet: the Shoes of Peace, the Hindering Step, the Winged Sandals, the Moon Boots, Bare Feet.
w = Worn('shoes_of_peace', 79)
for b, k in LEGS:
    w.on(b, (0, 9.6, 0), (-4, 0, -4, 8, 5, 8, lambda s: None if s.face == 'top' else cloth(LEATHER, folds=.4, down=.5)(s), {'grow': .45}), (-3.5, 2, -5.5, 7, 3, 2, cloth(LEATHER, base=3, folds=.3, down=.4)))
    n = w.on(b, (2.3 * k, 10, -.6), (-.5, 0, -1, 1, 4, 3, lambda s: None))
    w.paint(n, 0, 'left' if k > 0 else 'right', 0, 0, ['.b.', '.cb', 'bcb', '.a.'], FLAME)
w.on('left_leg', (.4, 10.6, -2.9), (-.5, 0, 0, 1, 4, 1, cloth(hexes('a98a5c d0b484'))), rot=(0, 0, -34), sway=14)

w = Worn('hindering_step', 80)
for b, k in LEGS:
    w.on(b, (0, 9, 0), (-4, 0, -4, 8, 6, 8, open_ended(lambda s: None if s.face == 'front' else iron(IRON, base=1.8)(s)), {'grow': .5}))
    for i, t in enumerate((8, 34, 60)): w.on(b, (0, 9.4 + i * .5, 2.5), (-1.5 + i * .4, 0, 0, 3 - i % 2, 1, 6 - i, iron(IRON, base=2.6, rust=hexes('4a2414 71381e'))), rot=(-10 + t * -.7, 0, 0), hem=-24)

w = Worn('winged_sandals', 81)
for b, k in LEGS:
    w.on(b, (0, 11.4, 0), (-4.5, 0, -5.5, 9, 1, 10, cloth(HIDE, folds=.2)))
    w.on(b, (0, 6.6, 0), (-4, 0, -4, 8, 10, 8, lambda s: None if s.face in ('top', 'bottom') or not (s.y in (0, 8) or s.face == 'front' and (s.y - s.x) % 8 in (0,) or s.face == 'front' and (s.y + s.x) % 8 == 7) else pick(BRONZE, 2.6 + s.r.uniform(-.6, .6)), {'grow': .25}))
    w.on(b, (2.4 * k, 9.4, 1.4), *[(-.5, -2 * j - 1, j * .5, 1, 2, 5 - j, feathers(BRONZE, base=2.4, w=2, h=2)) for j in range(3)], rot=(24, 8 * k, 0), sway=20)

w = Worn('moon_boots', 82)
QUILT = hexes('8f8d92 b8b6ba dcdadc f5f4f4')
def quilt(s):
    if s.face == 'top': return None
    return (pick(QUILT, 2.3 + s.light - ((s.y + 1) % 4 == 0) * 1.1 + .4 * s.noise(s.X, s.Y, s.Z, 3)), s.r.random() < .03)
for b, k in LEGS:
    w.on(b, (0, 6.6, 0), (-5, 0, -5, 10, 9, 10, quilt, {'grow': .3}), (-5, 4, -7.5, 10, 5, 3, quilt), (-5.5, 9, -8, 11, 2, 14, lambda s: pick(QUILT, .3 + (s.round % 2) * .9)))

w = Worn('bare_feet', 83)
EARTH = hexes('54281a 7d3f28 a3593a c47a54')
for b, k in LEGS: w.on(b, (0, 9.2, 0), (-4, 0, -4, 8, 3, 8, open_ended(lambda s: pick(EARTH, .3) if abs(s.noise(s.X, s.Y, s.Z, 2)) < .08 else pick(EARTH, 2 + s.light + .6 * s.noise(s.X, s.Y, s.Z, 3))), {'grow': .7}))
w.paint('p1', 0, 'front', 3, 0, ['.a.', 'a.a', '.a.'], {'a': (90, 42, 26)})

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
    n = s.noise(s.X * .7, s.Y * .7, s.Z * .7 + 8, 5)
    c = hexes('5c2a22 7c3d30 9a5442') if n > .5 else hexes('3f4636 5a634c 78825f') if n < -.55 else CANVAS
    return pick(c, (len(c) - 1) * .5 + s.light + .7 * s.noise(s.X, s.Y, s.Z, 3) - ((s.x + s.y) % 9 == 0) * .8)
w.on('body', (0, -3.4, 2.4), (-8, 6, 0, 16, 24, 9, patched), (-6, 17, 9, 12, 10, 3, patched), (-7, 0, 0, 14, 6, 8, patched), over=(0, 0, 1))
w.on('body', (0, -5.4, 5), (-11, 0, -4, 22, 7, 7, cloth(hexes('4d2620 74382e 9a5040 b97460'), folds=.5, fold=.7, down=.4)), over=(0, 0, 1))
for x in (-4, 3): w.on('body', (x, -5.6, 5), (0, 0, -4.4, 2, 8, 8, cloth(HIDE, base=1.6, folds=.2)), over=(0, 0, 1))
w.on('body', (0, 0, 0), (-8, 0, -4, 16, 20, 8, lambda s: pick(HIDE, 1.8 + s.r.uniform(-.4, .4)) if s.face in ('front', 'top') and s.x in (2, 3, 12, 13) else None, {'grow': .35}))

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
CROW = hexes('07090c 10161a 1a2726 2a443c 48705e')
r = random.Random(5)
for i in range(15):
    a = (i - 7) * 21
    w.on('body', (4.2 * math.sin(math.radians(a)), .4, 3.1 * math.cos(math.radians(a))), (-1.5, -10 - i % 2 * 2, 0, 3, 11 + i % 2 * 2, .5, feathers(CROW, base=1.7, w=3, h=3)), rot=(-30 - 8 * (i % 2), a, 0), sway=2, over=(0, -.3, 0))

# The Ouroboros, round the finger next to the thumb, its head over its tail.
w = Worn('ouroboros', 89)
SNAKE = hexes('2a4231 46654a 6b8a62 94ad80 c0cfa3')
w.on('right_arm', (0, 8.6, 0), (-6, 0, -4, 8, 2, 8, open_ended(scales(SNAKE, w=2, h=2)), {'grow': .3}))
w.on('right_arm', (-1.4, 9, -2.3), (-2, -1, -1, 4, 2, 1, scales(SNAKE, base=3.2)), (2, -.5, -.6, 1, 1, .6, flat((122, 31, 26))))
w.paint('p1', 0, 'front', 0, 0, ['g..g'], {'g': (240, 184, 46)}, 'g')

# The Carp's Tail, on land: scales, and a hem like a fin.
w = Worn('carps_tail', 90)
KOI = hexes('6e1a10 a8301a d9532a f28a3c ffc46a')
def koi(s):
    """Round scales, each lit in its middle and dark at its lip, the next row showing between."""
    if s.face == 'top': return None
    if s.face == 'bottom': return pick(KOI, 1)
    row = s.y // 3
    x, y = (s.round + row % 2 * 2) % 4, s.y % 3
    ramp = hexes('a08c80 c8b8aa e6dccf f8f4ec ffffff') if s.noise(s.round // 4 * 3 + 40, row * 3, 1, 5) > .42 else KOI
    lip = (y == 2 and x in (1, 2)) or (y == 1 and x in (0, 3))
    under = y == 2 and x in (0, 3)
    return pick(ramp, (.7 if lip else 1.5 if under else 3.4 if y == 0 and x in (1, 2) else 2.5) + s.light * .5 + .5 * s.noise(s.X, s.Y, s.Z, 6) + s.r.uniform(-.15, .15))
fin = lambda s: None if s.face in ('top', 'bottom') or s.y > 5 - (s.round * 3) % 4 else pick(hexes('d8c8c0 f0e6e0 fffaf6'), 1 + (s.round % 2) - (s.y > 3) * .5)
for b, k in LEGS: w.on(b, (0, 0, 0), (-4, 0, -4, 8, 19, 8, koi, {'grow': .4})), w.on(b, (0, 9, 0), (-5, 0, -5, 10, 7, 10, fin, {'grow': .4}))

# The Six Wings, folded: two up beside the head, two at the back, two down about the legs, with eyes among the feathers.
w = Worn('six_wings', 91)
PLUME = hexes('a9a698 cfccc0 ebe9df fbfaf5')
EYED = {'w': (252, 250, 240), 'b': (70, 150, 200), '#': (20, 20, 30), 'g': (206, 160, 70)}
for k in (1, -1):
    for y, a, long, up in ((1.5, 168, 30, 1), (2.5, 58, 34, 2), (5, 20, 34, 3)):
        # A covert at the shoulder, and seven quills fanned under it, the longest in the middle.
        for j in range(7):
            q = long - 3 * abs(j - 2) - (j > 4) * 3
            w.on('body', (1.4 * k, y, 2.7 + up * .35 + j * .07), (-1.5, 4, 0, 4 if k > 0 else 4, q - 4, .5, feathers(PLUME, base=1.7 + .15 * (j % 3), w=4, h=6)), rot=(3 + up * 3, 0, -(a - 26 + j * 9) * k), sway=2 + up, over=(0, 0, 1))
        n = w.on('body', (1.4 * k, y, 3.2 + up * .35), (-3.5, 0, 0, 7, long * 4 // 10, 1.5, feathers(PLUME, base=2.4, w=3, h=3)), rot=(3 + up * 3, 0, -a * k), sway=2 + up, over=(0, 0, 1))
        for x, yy in ((1, 2), (3, 7)): w.paint(n, 0, 'back', x, yy, ['.gg.', 'wb#w', '.gg.'], EYED)
