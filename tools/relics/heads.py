"""Worn on the head, the face and in the place of an eye."""
from sculpt import *
from worn import Worn, open_ended

GOLD = hexes('5a3a12 a86f1f e0a93a ffe28c fff4c0')
STEEL = hexes('2c333d 4e5966 7a8794 a9b4bd dbe2e6')
BONE = hexes('7a6a52 a3927a c8b99c e4d8bd')
EMPTY = (18, 14, 16)
OVER = (0, 0, -1)


def enamel(rows, palette, shine='', backing=None):
    """A cut-out front, with no square backing showing at the corners."""
    colours = dict(zip('0123456789abcdef', hexes(palette)))

    def paint(s):
        if s.face == 'front':
            key = rows[s.y][s.x]
            if key != '.':
                return colours[key], key in shine
        elif backing:
            return backing(s)
    return paint


def eye(name, seed, rows, palette, shines='', top=-4.75):
    w = Worn(name, seed)
    width = len(rows[0])
    w.on('head', (-2, top, -4.18), (-width/2, 0, 0, width, len(rows), 1,
                                   enamel(rows, palette, shines)), over=OVER)


# The resting lid. There is no separate open state.
eye('bad_dream', 33, [
    '..222..',
    '.34432.',
    '0122210',
    '.00500.',
    '.0.0.0.'], '170e1d 342033 623449 995268 c77f87 542b66')
eye('owls_eye', 31, [
    '..333..',
    '4350024',
    '.20001.',
    '.20001.',
    '..111..'], '120b0a cf7117 f8b62d ffd569 e7ccb0 ffe594', '1235')
eye('weather_eye', 32, [
    '.343.',
    '35432',
    '43321',
    '32221',
    '.101.'], '526578 7c93a6 9fb5c4 cadce4 e6eff1 f9ffff')
eye('offending_eye', 34, [
    '..333..',
    '.34443.',
    '2300032',
    '2085802',
    '.20002.',
    '..323..',
    '...7...',
    '...6...'], '17080d 693b35 b58068 ead1bb fff0df edb340 78a8c2 d0eafa c41726', top=-5.25)
eye('wedjat', 35, [
    '.455554.',
    '40000004',
    '01233210',
    '.03530..',
    '..0000..',
    '..5..4..',
    '.54.4.4.',
    '.4..455.'], '102348 135390 168ba0 39dede bf7420 ffd45b', top=-5)


def crown(w, high, y, mat, grow=.6, over=(0, 0, 0)):
    """A band round the brow, its foot at y."""
    return w.on('head', (0, y - high / 2, 0), (-8, 0, -8, 16, high, 16, open_ended(mat), {'grow': grow}), over=over)


# The Seraph's Halo: a thin ring behind the head, and six tongues standing out of it.
w = Worn('seraphs_halo', 36)
HOT = hexes('a8430c e97a1a ffb838 ffe27a fffbe0')


def flare(s):
    if s.face not in ('front', 'back'): return None
    x = s.x if s.face == 'front' else 4-s.x
    key = ('....0', '...11', '..122', '.123.', '1233.', '2344.', '3444.', '.44..')[s.y][x]
    if key != '.': return HOT[int(key)], True


def fire(s):
    return HOT[2 if s.y else 1 if s.x < 6 else 0], True


for i in range(12):
    w.on('head', (0, -5.1, 5.65), (-3, -11, -.5 + .25*(i % 2), 6, 1, 1, lambda s: (HOT[4], True)),
         rot=(0, 0, 30*i))
    w.on('head', (0, -14.1, 2.6), (-4.5, -1 + .25*(i % 2), -17, 9, 2, 1, fire),
         rot=(0, 30*i, 0), beat=.025)
for i in range(6):
    w.on('head', (0, -5.1, 5.65), (-2, -18, -.9, 5, 8, 2, flare),
         rot=(0, 0, 60*i + 30))

def rolled(ramp):
    def paint(s):
        if s.face in ('top', 'bottom'):
            return ramp[-2 if s.face == 'top' else 0]
        level = 4 if s.y == 0 else 0 if s.y == s.h - 1 else 1 if s.y == 1 else 2
        return pick(ramp, level + (s.x < s.w // 3) - (s.x >= s.w * .8))
    return paint


def fitted_band(w, height, foot, ramp):
    # Each rail follows its own face of the helmet. Sliding corner caps
    # cover the extra two texels at either end when the rails move apart.
    rail = rolled(ramp)
    y = foot - height / 2
    for k in (-1, 1):
        w.on('head', (0, y, 4.35*k), (-9, 0, -1, 18, height, 2, rail), over=(0, -.5, k))
        w.on('head', (4.35*k, y, 0), (-1, .25, -9, 2, height, 18, rail), over=(k, -.5, 0))
        for j in (-1, 1):
            w.on('head', (4.1*k, y, 4.1*j), (-1.5, -.25, -1.5, 3, height + 1, 3, rail),
                 over=(k, -.5, j))


BROW = (0, -.5, -1)
TIN = hexes('38475b 64758b 9aaec0 d2dce3 f5f8f8')
w = Worn('crown_of_tithes', 37)
fitted_band(w, 9, -5, TIN)
# Ten counters above the inert stone, in reading order.
for row in range(2):
    for col in range(5):
        stud = enamel(['32', '21'], '263449 2364a4 58baff cbf5ff', '123') if 5*row + col < 6 else enamel(
            ['01', '12'], '2c3849 526278 879aae')
        w.on('head', ((col - 2)*1.65, -9.3 + row*1.3, -5.05), (-1, 0, 0, 2, 2, 1, stud), over=BROW)
w.on('head', (0, -5.95, -5.25), (-2.5, -2.5, 0, 5, 5, 1, enamel(
    ['.343.', '36551', '25571', '15770', '.101.'],
    '212d40 536278 94a6b8 b8cbdc d9e3ea 284f83 517ba3 172d50')), over=BROW)

# Four bronze page markers. Only the inset of the active one burns.
w = Worn('clerks_crown', 38)
BRONZE = hexes('43241a 75401d ac662b d89340 f2c576')
fitted_band(w, 4, -5, BRONZE)
for i, x in enumerate((-3.75, -1.25, 1.25, 3.75)):
    tab = enamel(['343', '424', '323', '323', '212', '101'],
                 '51291a 97451c ffffba ffc552 ffe590' if i == 1 else
                 '43241a 75401d ac662b d89340 f2c576', '234' if i == 1 else '', rolled(BRONZE))
    w.on('head', (x, -9.6, -4.95), (-1.5, 0, 0, 3, 6, 1, tab), over=BROW)
w.on('head', (0, -6, -5.2), (-2, -2, 0, 4, 4, 1, enamel(
    ['4332', '3510', '3210', '1000'], '582612 883510 b95116 d87d28 e8ad52 d6691f')), over=BROW)

# The Crown of the Wood: bark, twigs, four gold leaves, and an empty setting.
w = Worn('crown_of_the_wood', 39)
BARK = hexes('2a1d14 45311f 64492e 866643')
crown(w, 4, -5, wood(BARK, along='x'), .7)
r = random.Random(4)
for i in range(9):
    a = i / 9 * math.tau + .3
    w.on('head', (math.sin(a) * 4.5, -6.8, -math.cos(a) * 4.5), (-.5, -4 - i % 3 * 2, -.5, 1, 5 + i % 3 * 2, 1, wood(BARK)), rot=(math.cos(a) * 14, 0, math.sin(a) * 14))
for x, y, z, t in ((-2.6, -7.4, -4.8, 24), (4.8, -7.7, -1, -30), (-4.9, -7.2, 2.4, 40), (.5, -6.2, -5.2, -62)):
    w.on('head', (x, y, z), (-1.5, -3, 0, 3, 5, .5, feathers(GOLD, base=2.6, w=3, h=5)), rot=(0, 0, t))

# Ram horns rise from the temples, turn outward, then taper back in.
w = Worn('rams_crown', 40)
SLATE = hexes('231e21 413a3b 615959 887e77 b8afa2')
HORN = hexes('463334 745848 a18266 d0b692 e9d6b4 fff0cf')
fitted_band(w, 4, -5.25, SLATE)
w.on('head', (0, -6.15, -5.15), (-2.5, -2.5, 0, 5, 5, 1, enamel(
    ['.343.', '31002', '20001', '10001', '.121.'], '110f13 443c40 756b69 a49789 c4b9aa')), over=BROW)
for k in (-1, 1):
    for i, (x, y, angle, width) in enumerate((
            (3.5, -7.5, 19, 4), (2.75, -9, 2, 4), (3.35, -10.65, -40, 4),
            (4.95, -11.35, -83, 4), (6.65, -10.65, -128, 3), (7.35, -9.15, -165, 3),
            (7.15, -7.65, -199, 3), (6.1, -6.65, -230, 2), (5.35, -7.1, -285, 1))):
        def ridge(s, i=i):
            return pick(HORN, 3.8 - abs(i - 3)*.45 + s.light - (s.y == 0)*1.35)
        w.on('head', (k*x, y, -3.85 + i*.08),
             (-width/2, -2, -width/2, width, 4 if width > 2 else 3, width, ridge),
             rot=(0, 0, -k*angle), over=(k, -.5, -1))

# The Crown of Sacrifice: the true crown, big enough to go on over a helmet. From in front it's only gold. Behind, two small hands hold it shut.
w = Worn('crown_of_sacrifice', 46)
UP = (0, -.6, 0)
crown(w, 4, -5.6, lambda s: pick(GOLD, .8 if s.y == s.h - 1 else 4 if s.y == 0 else 2.5 + s.light * .6 + 1.1 * s.noise(s.X, 0, s.Z, 4)), 2.3, over=UP)
# Eight points: the tallest over the brow, with a white tip, and each of them narrower as it goes up.
for i in range(8):
    a, high = math.radians(45 * i), (6, 2, 4, 2, 3, 2, 4, 2)[i]
    far = 5.15 if i % 2 == 0 else 6.6
    tip = lit(flat((255, 252, 236))) if i == 0 else metal(GOLD, base=3.6)
    w.on('head', (-math.sin(a) * far, -7.5, -math.cos(a) * far), (-2, -2, -.5, 4, 2, 1, metal(GOLD, base=2.7)), (-1.5, -2 - high, -.5, 3, high, 1, metal(GOLD, base=3)),
         (-.5, -4 - high - high // 2, -.5, 1, 2 + high // 2, 1, tip), rot=(0, math.degrees(a), 0), over=UP)
# The stone, half light and half dark, in its claws.
w.on('head', (0, -7.1, -5.6), (-1.5, -2, -.5, 3, 4, 1, lambda s: ((244, 246, 250), True) if s.face == 'front' and s.x + s.y < 3 else (150, 156, 170) if s.x + s.y < 5 else (92, 98, 114)),
     *[(x, y, -1, 1, 1, 1, metal(GOLD, base=3.8)) for x in (-2, 1) for y in (-2.4, 1.4)], over=UP)
for x in (-3.2, 3.2):
    w.on('head', (x, -6.6, -5.35), (-.5, -.5, -.5, 1, 1, 1, lit(flat((226, 232, 242)))), over=UP)
# The hands: a cuff and the back of a hand from either side, and the fingers of each laid between the other's, over a dark gap in the band.
HANDS = hexes('8a5c1e d09a3c f4cc6c fff0b8')
w.on('head', (0, -6.5, 5.25), (-4, -2.5, -.5, 8, 5, 1, flat((46, 28, 12), 5)), over=UP)
for k in (1, -1):
    side = lambda x, wide: x if k > 0 else -x - wide
    w.on('head', (0, -6.5, 5.7), (side(6, 2), -1.5, -.5, 2, 3, 1, metal(GOLD, base=1.2)), (side(3, 3), -2, -.4, 3, 4, 1, skin(HANDS, base=2.5 if k > 0 else 1.1, rough=.3)), (side(2, 2), -3, -.3, 2, 1, 1, skin(HANDS, base=2.9 if k > 0 else 1.6, rough=.3)),
         *[(side(-3, 6), y, -.3 if k > 0 else -.2, 6, 1, 1, lambda s, k=k: pick(HANDS, (3 if k > 0 else 1.5) - (.9 if s.x in ((0, 4) if k > 0 else (1, 5)) else 0))) for y in ((-2, 0) if k > 0 else (-1, 1))], over=UP)

# Open steel brow, with the flame inlaid below the rim.
w = Worn('helmet_of_salvation', 41)
fitted_band(w, 5, -5, STEEL)
w.on('head', (0, -7.6, -5.15), (-2, 0, 0, 4, 6, 1, enamel(
    ['..2.', '.32.', '.321', '2431', '1320', '.10.'],
    '724319 a56a24 c59237 e1b85b f6d783')), over=BROW)
IVORY = hexes('656573 9f9f9d cccac0 e8e6dc fcf9ea')
for k in (-1, 1):
    w.on('head', (4.38*k, -4.9, -3.45),
         (-1, 0, -2, 2, 8, 6, rolled(IVORY)),
         (-1.5, -.3, -3.35, 3, 9, 2, rolled(IVORY)), over=(k, -.5, -1))

# Nobody's Face.
w = Worn('nobodys_face', 42)
GREY = hexes('74767e 8b8d94 9fa1a6 b4b5b9 cfd0d2 dbdcdd')


def nobody(s):
    """The whole head gone smooth: no hair, no ears, nothing but two shallow places where eyes would be and the start of a nose."""
    x, y = s.x + .5 - s.w / 2, s.y
    if s.face == 'bottom': return GREY[0]
    if s.face == 'back': return pick(GREY, 2.6)
    if s.face == 'top': return pick(GREY, 4.5 - (x / 9) ** 2 * .7 - ((s.y - s.h / 2) / 9) ** 2 * .7)
    shade = {'front': 4.3}.get(s.face, 3.3) - max(0, y - 9) * .16 - (x / 9) ** 4 * .8
    if s.face == 'front':
        near = min(((abs(x) - 4) / 2.6) ** 2 + ((y - 8.2) / 2.1) ** 2, 9)
        if near < 1: shade -= 1.7 if near < .45 else 1.0
        if abs(x) < 1.2 and 8 <= y <= 12: shade += .7
        if abs(x) < 2 and y == 13: shade -= .7
    return pick(GREY, shade)


w.on('head', (0, -4, 0), (-8, -8, -8, 16, 16, 16, nobody, dict(grow=1.05)), over=(0, 0, 0))

# The Hiding Place: half a mask, blind.
w = Worn('hiding_place', 43)
ROCK = hexes('19212f 293547 3c4b60 55677f 899fb9 c7d7e7')
FRACTURE = (
    '43332...',
    '543332..',
    '5433332.',
    '54333321',
    '54333221',
    '54333221',
    '45332221',
    '45332221',
    '45322211',
    '.5222211',
    '.5222110',
    '4522110.',
    '432110..',
    '42110...',
    '310.....',
)


def slate(s):
    if s.face in ('top', 'bottom'):
        if FRACTURE[0 if s.face == 'top' else -1][s.x] != '.':
            return ROCK[3 if s.face == 'top' else 0]
        return None
    row = FRACTURE[s.y]
    if s.face == 'right': return ROCK[4] if row[0] != '.' else None
    if s.face == 'left': return ROCK[0] if row[-1] != '.' else None
    key = row[s.x if s.face == 'front' else -1-s.x]
    if key != '.': return ROCK[int(key) if s.face == 'front' else 1]


w.on('head', (0, -7.5, -4.86), (-.42, 0, -1, 8, 15, 1, slate),
     rot=(0, -10, 0), over=OVER)

# Waxed leather, with a stitched strap and recessed brass goggles.
WAX = hexes('0e0d13 191920 292933 41414d 565865')
LEATHER = hexes('271a18 483025 724631 986746 be9260')


def strap(w):
    for k in (-1, 1):
        w.on('head', (k*4.12, -3.5, 0), (-.5, -1, -9, 1, 2, 18, rolled(LEATHER)),
             over=(k, 0, 0))
        for j in (-1, 1):
            w.on('head', (k*3.95, -3.5, j*4.15), (-1.5, -1.25, -1.5, 3, 3, 3, rolled(LEATHER)),
                 over=(k, 0, j))
    w.on('head', (0, -3.5, 4.12), (-9, -1, -.5, 18, 2, 1, rolled(LEATHER)), over=(0, 0, 1))


def wax(s):
    return pick(WAX, 2.7 + s.light - s.y/s.h - (s.x >= s.w*.65) - (s.y == s.h-1))


# A breath kept shows green at the root of the beak.
for full in (False, True):
    w = Worn('beak_full' if full else 'beak', 44)
    strap(w)
    w.on('head', (0, -4, -4.4), (-8, -5, -1, 16, 10, 2, wax, {'grow': .22}),
         (-6, -7, -.7, 12, 3, 2, wax), (-5, 4, -1.5, 10, 4, 2, wax), over=OVER)
    for k in (-1, 1):
        w.on('head', (k*2, -3.75, -5.35), (-3.5, -3.5, 0, 7, 7, 1, enamel(
            ['..343..', '.32662.', '3258761', '4267761', '3166651', '.15551.', '..010..'],
            '281e1d 553922 926333 c59251 e9c489 444449 899786 c2cdb7 faf3d4')), over=OVER)
    for y, z, pitch, width, length in ((-2.3, -4.65, 8, 6, 6), (-2, -7, 17, 4, 6),
                                       (-1.3, -9.4, 33, 2, 4), (-.45, -10.8, 58, 1, 2)):
        n = w.on('head', (0, y, z), (-width/2, -width/2, -length, width, width, length, wax),
             rot=(pitch, 0, 0), over=OVER)
        if full and width == 6:
            for f in ('left', 'right'): w.paint(n, 0, f, 2, 2, ['gG'], {'g': (118, 168, 48), 'G': (178, 218, 84)})

# Keep the lunar terminator continuous across the stepped silver rim.
SILVER = hexes('5d6880 909eb4 bcc9d9 e2ebf4 f9fbff')
SHADOW = hexes('131522 202438 2e354e 404962 535f79')
for phase in range(8):
    w = Worn(f'moon_mask/{phase}', 45)
    strap(w)

    def disc(s, phase=phase):
        x, y = s.X + .5, s.Y + .5
        if s.face in ('top', 'bottom'):
            # Only the exposed step needs a silver edge.
            outer = abs(s.Y)
            if abs(x) < {3: 9, 5: 8, 7: 7, 8: 5, 9: 3}.get(outer, 0):
                return None
        if s.face != 'front':
            return SILVER[1 if s.face == 'top' else 0]
        if 3 < abs(x) < 5 and abs(y) < 1:
            return (6, 7, 14)
        edge = math.sqrt(max(0, 100 - y*y))
        light = x * (1 if phase < 4 else -1) < edge * math.cos(phase * math.pi/4)
        radius = math.hypot(x, y)
        level = 3 - (x+y > -5) - (x+y > 8) + (x+y < -8)
        if radius > 9:
            level = 3 if x+y < -4 else 1 if x+y < 5 else 0
        return (SILVER[level], True) if light else SHADOW[level]

    w.on('head', (0, -3.5, -5.15),
         *[(-r, y, -1, 2*r, h, 2, disc) for y, h, r in (
             (-10, 1, 3), (-9, 1, 5), (-8, 1, 7), (-7, 2, 8), (-5, 2, 9),
             (-3, 6, 10), (3, 2, 9), (5, 2, 8), (7, 1, 7), (8, 1, 5), (9, 1, 3))],
         over=OVER)
