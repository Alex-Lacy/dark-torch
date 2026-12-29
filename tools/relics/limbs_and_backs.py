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


# The Cestus: hide wound over the knuckles and the wrist, four lead studs.
w = Worn('cestus_of_eryx', 61)
wound = lambda s: pick(HIDE, 2.2 + s.light - ((s.y + s.round // 5) % 3 == 0) * 1.5 + s.r.uniform(-.4, .4))
for b, k in ARMS:
    x0 = -6 if k < 0 else -2
    w.on(b, (0, 6.4, 0), (x0, 0, -4, 8, 7, 8, wound, {'grow': .4}), *[(x0 + (-.9 if k < 0 else 7.9), 4, -3.5 + 2 * i, 1, 2, 1, iron(hexes('3d434c 5c646e 868f99 b6bec5'), base=2)) for i in range(4)])

# The Cupped Hand, by what it last held.
LAST = {'': (None, None), '/water': (hexes('1f6a9c 3fa6cd 9be4ef e8fbff'), .35), '/lava': (hexes('3a120a 8a2408 f07818 ffd060'), .8), '/dark': (hexes('050408 0e0b14 1a1524'), 0), '/bright': (hexes('b8923a e6c45e fff0a8 fffbe4'), .5)}
for state, (ramp, shine) in LAST.items():
    w = Worn('cupped_hand' + state, 62)
    def stain(s, ramp=ramp, shine=shine, state=state):
        if s.face == 'top': return None
        if ramp is None:
            return (170, 196, 206) if s.face in ('left', 'bottom') and (s.y + round(1.2 * math.sin(s.x * .9))) % 4 == 1 else None
        n = s.noise(s.X, s.Y, s.Z, 3)
        if s.face != 'bottom' and s.y < 2 + 1.6 * math.sin(s.round * .8 + 1) : return None
        if state == '/lava':
            c = abs(n) < .16
            return (pick(ramp, 2.6 + s.r.uniform(-.4, .4)), True) if c else pick(ramp, .4 + n)
        return (pick(ramp, 1.3 + 1.4 * n), n > .45 and shine > 0)
    w.on('right_arm', (0, 6.5, 0), (-6, 0, -4, 8, 7, 8, stain, {'grow': .25}))

# The Divider: a half-glove split down to the wrist, with light in the split; and resting.
for name in ('divider', 'divider/resting'):
    w, rest = Worn(name, 63), name.endswith('resting')
    PALE = hexes('8f8d88 b4b2ab d6d4cc f0eee6')
    def glove(s, rest=rest):
        if s.face in ('left', 'right', 'bottom') and (s.x if s.face != 'bottom' else s.y) in (3, 4) and (s.y > 0 or s.face == 'bottom'):
            return flat((60, 58, 62))(s) if rest else ((232, 246, 255), True)
        return pick(PALE, 2.1 + s.light + .7 * s.noise(s.X, s.Y, s.Z, 3) - (s.y == 0) * 1.2)
    w.on('right_arm', (0, 6.2, 0), (-6, 0, -4, 8, 6, 8, glove, {'grow': .35}))

# The Second Hand: worn grey gloves, and one that isn't quite where the hand is.
w = Worn('second_hand', 64)
WOOL = hexes('4a4b4f 64666b 81848a a0a3a8')
for b, k in ARMS: w.on(b, (0, 6, 0), (-6 if k < 0 else -2, 0, -4, 8, 8, 8, cloth(WOOL, folds=.5, down=.6), {'grow': .3}))
w.on('left_arm', (.7, 6.3, -.9), (-2, 0, -4, 8, 8, 8, lambda s: (196, 202, 210) if s.edge and (s.x + s.y) % 2 else None, {'grow': .5}))

# The Sealed Hand; and when an order waits.
for name in ('sealed_hand', 'sealed_hand/order'):
    w = Worn(name, 65)
    w.on('right_arm', (0, 5.6, 0), (-6, 0, -4, 8, 9, 8, cloth(hexes('0c0b0f 17151b 24212a 35313d'), folds=.4, down=.5), {'grow': .3}))
    w.on('right_arm', (-3.3, 8, 0), (-.5, -2, -2, 1, 4, 4, clay(hexes('5c0d12 8f1a1e c22e2c e05a4c'))))
    if name.endswith('order'): w.on('right_arm', (-1, 10.6, -1), (-2, -1, -3, 4, 1, 5, flat((236, 226, 196), 8)), rot=(20, 14, 0))

# The Alukah, its teeth and its thread of blood.
w = Worn('alukah', 66)
w.on('right_arm', (0, 8.7, 0), (-6, 0, -4, 8, 2, 8, open_ended(iron(hexes('241a1a 3f3030 5d4a48 7f6a66'), base=1.6)), {'grow': .3}))
w.on('right_arm', (0, 9.6, 0), (-6, 0, -4, 8, 1, 8, lambda s: (222, 210, 190) if s.face not in ('top', 'bottom') and s.x % 2 else None, {'grow': .25}))
w.on('right_arm', (-1, 9, -2.2), (-.5, 0, 0, 1, 3, .01, lit(flat((200, 20, 28), 20))))

# The Burner: a ring broken at the top, and the ember in the gap.
w = Worn('burner', 67)
w.on('right_arm', (0, 8.4, 0), (-6, 0, -4, 8, 3, 8, open_ended(iron(hexes('120d0e 251b1b 3a2b29 55413d'), base=1.4)), {'grow': .4}))
w.on('right_arm', (-3.35, 9.1, 0), (-.5, -1, -1, 1, 2, 2, lit(flat((255, 84, 30), 40))), beat=.2)

# The Shield of Faith, small on the wrist.
w = Worn('shield_of_faith', 68)
band(w, 'left_arm', 6, 2, open_ended(cloth(LEATHER[:4], folds=.3)), .35)
def enamel(s):
    r = math.hypot(s.x - 3.5, s.y - 3.5)
    if s.face not in ('left', 'right'): return pick(IRON, 3)
    return None if r > 4.3 else pick(IRON, 3 + s.r.uniform(-.6, .6)) if r > 3 else pick(LEATHER, 3 + s.r.uniform(-.3, .3))
w.on('left_arm', (3.3, 6.5, 0), (0, -4, -4, 1, 8, 8, enamel), over=(.6, 0, 0))
w.paint('p1', 0, 'left', 3, 2, ['.b', 'cb', 'bc', 'a.'], FLAME)

# The Twin Bands: stone on one, gold on the other; and changed over.
for name, flip in (('twin_bands', 0), ('twin_bands/changed', 1)):
    w = Worn(name, 69)
    mats = [stone(hexes('55585c 73777c 92969b b2b6ba'), base=1.8), metal(hexes('6b3326 a85a44 dd8c6c ffc0a0'))]
    for i, (b, k) in enumerate(ARMS): band(w, b, 2.6, 5, open_ended(mats[i ^ flip]), .5)

# The Poisoner: one hooked fang.
w = Worn('poisoner', 70)
band(w, 'left_arm', 4.6, 5, open_ended(iron(hexes('10120f 1e221b 2f352a 465040'), base=1.5)), .4)
w.on('left_arm', (3.4, 6.4, 0), (0, -1, -1, 2, 2, 2, horn(hexes('8a8060 b8ad88 ddd4b0'), ring=9)), (1, 1, -1, 1, 4, 1, horn(hexes('8a8060 b8ad88 ddd4b0'), ring=9)), rot=(0, 0, 14))
w.on('left_arm', (3.6, 9.2, -.2), (0, 0, -.5, 1, 1, 1, lit(flat((176, 214, 60), 10))), beat=.3)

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


# The Sleepwalker. The loops lean forward off the outside corner of the wrist.
w = Worn('sleepwalker', 71)
SILK = hexes('211b48 393574 5753a4 807cce b1b5ef d6ddff')
def silk(s):
    return pick(SILK, 2.5 + s.light + (s.y == 0) - (s.x == s.w - 1))

wrist_wrap(w, 'left_arm', 6.1, 5, open_ended(lambda s: silk(s) if s.y % 2 == 0 else None))
for k in (-1, 1):
    # Two ribbons meet at the fold, leaving daylight through each loop.
    w.on('left_arm', (2.6, 7.2, -2.95),
         (min(0, k * 6), -2.5, -.5, 6, 1, 1, silk),
         (min(0, k * 6), 1.5, -.5, 6, 1, 1, silk),
         (k * 5.9 - .5, -2, -.8, 1, 4, 1, silk),
         rot=(0, -32, -k * 31), over=(.85, 0, -1), sway=4)
    w.on('left_arm', (2.6, 7.25, -2.8), (-1, 0, -.4, 2, 6 if k < 0 else 8, 1, silk),
         rot=(-12, -32, -k * (29 if k < 0 else 58)), over=(.85, 0, -1), sway=14)
w.on('left_arm', (2.6, 7.2, -2.75), (-1.5, -2, -1.5, 3, 4, 3, silk),
     rot=(0, -32, 8), over=(.85, 0, -1))

# Dulcinea's Favour: a faded ribbon on the upper arm, its ends out behind whoever runs.
w = Worn('dulcineas_favour', 72)
YELLOW = hexes('8f7430 b99a48 dcc070 f2e0a0')
band(w, 'right_arm', 2.4, 2, open_ended(cloth(YELLOW, folds=.5, down=.4)), .5)
w.on('right_arm', (-3.4, 2.9, 1), (-1, -1, -1, 1, 3, 2, cloth(YELLOW, folds=.4)), over=(-.6, 0, 0))
for i, t in enumerate((14, 34)): w.on('right_arm', (-3.5, 3.4, 1.4), (-.5, 0, -1, 1, 10 - 2 * i, 2, cloth(YELLOW, folds=.8, torn=2)), rot=(t, 0, 4), hem=58, sway=12, over=(-.6, 0, 0))

# The Four Rivers: four cords, the lit one standing proud.
RIVER = {'earth': hexes('17130f 28211a 3d342a'), 'fire': hexes('5a2010 8f3a1c c05a2e'), 'water': hexes('3a4420 5b6a34 82944e'), 'air': hexes('a08420 d0b03a f0d86a')}
for on in ('', *RIVER):
    w = Worn('four_rivers' + ('/' + on if on else ''), 73)
    for i, (k, ramp) in enumerate(RIVER.items()):
        mat = (lambda ramp: lambda s: None if s.face in ('top', 'bottom') else pick(ramp, 1 + ((s.round + i) % 3 == 0) * .9 + s.r.uniform(-.3, .3)))(ramp)
        bright = tuple(min(255, int(c * 1.25 + 40)) for c in ramp[2])
        band(w, 'left_arm', 5 + i, 2, open_ended(lit(flat(bright, 14)) if k == on else mat), .75 if k == on else .35)

# The Void Sling, the Pearl Sling, and the Backblast on the forearm.
w = Worn('void_sling', 74)
band(w, 'left_arm', 5, 4, open_ended(iron(IRON, base=1)), .4)
w.on('left_arm', (3.5, 6.4, 0), (0, -1, -4, 1, 2, 7, iron(IRON, base=1.4)), (0, -2, -7, 1, 1, 4, iron(IRON)), (0, 1, -7, 1, 1, 4, iron(IRON)), (.2, -1, -6, 2, 2, 2, lit(flat((150, 70, 220), 40))), over=(.6, 0, 0))
for t in (24, -24): w.on('left_arm', (3.7, 6.4, -1), (0, 0 if t > 0 else -7, -.5, 1, 7, 1, iron(IRON, base=2)), rot=(t, 0, 0), over=(.6, 0, 0))
w = Worn('pearl_sling', 75)
WOOD = hexes('3a2616 5b3f25 7f5b37 a37c50')
band(w, 'left_arm', 5, 4, open_ended(cloth(HIDE, folds=.4)), .4)
w.on('left_arm', (3.5, 6.4, 0), (0, -1, -5, 1, 2, 8, wood(WOOD, along='z')), (.6, -1.5, -3, 3, 3, 4, lambda s: (120, 176, 160) if s.edge else (54, 96, 92)), (.9, -1, 1, 2, 2, 1, wood(hexes('8f7a57 c2ac80'))), over=(.6, 0, 0))
w.paint('p1', 1, 'left', 0, 1, ['.v.v'], {'v': (200, 110, 255)}, 'v'); w.paint('p1', 1, 'front', 0, 1, ['v.v'], {'v': (200, 110, 255)}, 'v')
for t in (24, -24): w.on('left_arm', (3.7, 6.4, -2), (0, 0 if t > 0 else -7, -.5, 1, 7, 1, wood(WOOD)), rot=(t, 0, 0), over=(.6, 0, 0))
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
for x in (-2.7, 2.7): w.on('left_leg', (x, 1.4, 0), (-.5, 0, -1, 1, 9, 2, iron(IRON, base=2.2)), (-1, 8, -1.5, 2, 3, 3, iron(IRON, base=3)), (-.5, 11, -1, 1, 9, 2, iron(IRON, base=2.2)))
for y in (2, 8.6): band(w, 'left_leg', y, 3, open_ended(cloth(HIDE, folds=.4)), .4)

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
VOID = flat((7, 6, 11), 2)
for i in range(16): w.on('body', (0, 1, 4), (-4.5, -21, -.5, 9, 4, 1, VOID), (-4.5, -21.6, -.4, 9, 1, .8, lit(flat((190, 196, 216), 16)) if i in (14, 15, 0, 13) else flat((58, 60, 74), 6)), rot=(0, 0, 22.5 * i))

w = Worn('dispersion', 88)
CROW = hexes('07090c 10161a 1a2726 2a443c 48705e')
r = random.Random(5)
for i in range(15):
    a = (i - 7) * 21
    w.on('body', (4.2 * math.sin(math.radians(a)), .4, 3.1 * math.cos(math.radians(a))), (-1.5, -10 - i % 2 * 2, 0, 3, 11 + i % 2 * 2, .5, feathers(CROW, base=1.7, w=3, h=3)), rot=(-30 - 8 * (i % 2), a, 0), sway=2, over=(0, -.3, 0))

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
