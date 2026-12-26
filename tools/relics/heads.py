"""Worn on the head, the face and in the place of an eye."""
from sculpt import *
from worn import Worn, open_ended

GOLD = hexes('5a3a12 a86f1f e0a93a ffe28c fff4c0')
STEEL = hexes('2c333d 4e5966 7a8794 a9b4bd dbe2e6')
BONE = hexes('7a6a52 a3927a c8b99c e4d8bd')
EMPTY = (18, 14, 16)
OVER = (0, 0, -1)
EYE = (-2, -3.6, -4.15)         # The wearer's right eye.


def eye(name, seed, rows, colours, shines='', wide=5, high=4, at=EYE):
    w = Worn(name, seed)
    w.on('head', at, (-wide / 2, -high / 2, 0, wide, high, .01, lambda s: None))
    w.paint('p0', 0, 'front', 0, 0, rows, colours, shines)
    return w


eye('owls_eye', 31, ['.aba.', 'ab#bc', 'b###c', 'ab#bc', '.ccc.'], {'a': (255, 233, 138), 'b': (255, 197, 61), 'c': (214, 120, 24), '#': (9, 8, 8)}, 'abc', high=5)
eye('weather_eye', 32, ['.aab.', 'aabbc', 'abbcc', '.bcc.'], {'a': (206, 212, 218), 'b': (150, 160, 170), 'c': (98, 108, 120)})
eye('bad_dream', 33, ['.aaaa.', 'aabbba', 'vvvvvv', '#.#.#.'], {'a': (74, 48, 62), 'b': (98, 66, 82), 'v': (166, 92, 236), '#': (22, 14, 22)}, 'v', wide=6)
eye('offending_eye', 34, ['.ppp.', 'p###p', '#ryr#', 'p###p', '..t..', '..t..'], {'p': (226, 196, 180), '#': (14, 6, 8), 'r': (190, 30, 34), 'y': (250, 216, 90), 't': (150, 200, 226)}, 'y', high=6)
# The Wedjat: the painted eye, and its mark down the cheek.
eye('wedjat', 35, ['gggggggg.', '.lllllllg', 'llwtttwll', '.lwt#twl.', '..lllll..', '...g.g...', '...g..g..', '..gg...gg', '........g'], {'g': (250, 176, 30), 'l': (24, 54, 128), 'w': (240, 236, 220), 't': (24, 190, 190), '#': (8, 14, 24)}, 't', wide=9, high=9, at=(-2, -2.6, -4.15))


def crown(w, high, y, mat, grow=.6, over=(0, 0, 0)):
    """A band round the brow, its foot at y."""
    return w.on('head', (0, y - high / 2, 0), (-8, 0, -8, 16, high, 16, open_ended(mat), {'grow': grow}), over=over)


# The Seraph's Halo: a thin ring behind the head, and six tongues standing out of it.
w = Worn('seraphs_halo', 36)
HOT = [((168, 67, 12), 1), ((233, 122, 26), 1), ((255, 184, 56), 1), ((255, 226, 122), 1), ((255, 251, 224), 1)]
hot = lambda b: lambda s: (pick(HOT, b + s.r.uniform(-.5, .5))[0], True)
for i in range(12):
    w.on('head', (0, -5.5, 5.4), (-2.4, -9.6, -.5, 5, 1, 1, hot(4) if i % 2 else metal(hexes('a8803a d9b45a ffe9a8 fffbe0'))), rot=(0, 0, 30 * i))
for i in range(6):
    w.on('head', (0, -5.5, 5.4), (-1.5, -13, -.5, 3, 3, 1, hot(3.4)), (-.5, -16, -.5, 2, 3, 1, hot(2)), (.5, -18, -.5, 1, 2, 1, hot(.8)), rot=(0, 0, 60 * i + 30), beat=.05)
w.on('head', (0, -12.6, 5.4), *[(math.cos(a) * 17 - 1.5, math.sin(a) * 3 - .5, -.5, 3, 1, 1, hot(1.4)) for a in (k * math.tau / 14 for k in range(14))], beat=.08)

# The Crown of Tithes: white tin, two rows of studs, a dead stone.
w = Worn('crown_of_tithes', 37)
TIN = hexes('6d7680 98a2ab c3cbd1 e3e8ea f6f8f8')
def tithes(s):
    if s.y in (2, 6) and s.face in ('front', 'left', 'right', 'back') and s.x % 3 == 1:
        return ((92, 170, 240), True) if s.y == 6 or s.x % 2 else (90, 100, 112)
    return pick(TIN, 2.3 + s.light - (s.y == s.h - 1) * 1.4 + (s.y == 0) * .9 + .5 * s.noise(s.X, s.Y, s.Z, 5))
crown(w, 9, -4.7, tithes)
w.on('head', (0, -6.1, -4.5), (-1.5, -1.5, -.5, 3, 3, 1, flat((44, 66, 104), 10)), (-2, -2, 0, 4, 4, .5, iron(TIN, base=1.4)))

# The Clerk's Crown: square bronze, four tabs, one in force.
w = Worn('clerks_crown', 38)
BRONZE = hexes('3f2812 6d471f 9c6a30 c99349 edc27e')
crown(w, 4, -4.8, metal(BRONZE))
for i, x in enumerate((-3.4, -1.1, 1.2, 3.5)):
    w.on('head', (x, -6.8, -4.4), (-1.5, -5, -.5, 3, 5, 1, lit(flat((255, 214, 130), 12)) if i == 1 else metal(BRONZE, base=2.6)))
w.on('head', (0, -5.8, -4.5), (-1.5, -1.5, -.5, 3, 3, 1, flat((120, 62, 26), 8)))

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

# The Ram's Crown: horns, a dull band, nothing set in it.
w = Worn('rams_crown', 40)
HORN = hexes('4a3c2a 70604a 988668 bfae8c ded2b4')
crown(w, 3, -5, iron(hexes('3a352e 5b544a 7c7365 9c9282')), .6)
w.on('head', (0, -5.8, -4.5), (-1.5, -1.5, -.5, 3, 3, .5, flat(EMPTY)), (-2, -2, 0, 4, 4, .5, iron(hexes('3a352e 5b544a 7c7365 9c9282'))))
for k in (1, -1):
    x, y, z, t = 4.6 * k, -6.2, -.6, 0
    for i in range(9):
        q = 4 - i // 3
        w.on('head', (x, y, z), (-q / 2, -q / 2, -q / 2, q, q, q, horn(HORN, along='z', ring=2, base=3.2 - i * .24)), rot=(t, 0, 0))
        a = math.radians(t)
        x, y, z, t = x + .42 * k, y - math.cos(a) * 1.5 * (1 - i * .05), z + math.sin(a + .5) * 1.6 * (1 - i * .05), t + 40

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

# The Helmet of Salvation: a circlet, two white cheek plates, no points.
w = Worn('helmet_of_salvation', 41)
crown(w, 4, -4.9, iron(STEEL, base=2.6), .7)
w.on('head', (0, -6, -4.6), (-1.5, -3, -.5, 3, 5, 1, iron(STEEL, base=3)))
w.paint('p1', 0, 'front', 0, 0, ['.b.', '.cb', 'bcb', 'acb', '.a.'], {'a': (160, 104, 30), 'b': (214, 160, 60), 'c': (240, 204, 110)})
for k in (1, -1):
    w.on('head', (4.12 * k, -4.9, -2.2), (-.5, 0, -4, 1, 8, 5, iron(hexes('b9b4a8 d6d1c4 e8e4d8 f6f3ea'), base=2.2)), (-.5, 5, -5, 1, 4, 3, iron(hexes('b9b4a8 d6d1c4 e8e4d8 f6f3ea'), base=2)))

# Nobody's Face.
w = Worn('nobodys_face', 42)
GREY = hexes('77787a 86878a 939497')
w.on('head', (0, -8, -4.4), (-8, 0, -1, 16, 16, 1, flat((147, 148, 151), 3)), (-8.6, 0, -.8, 1, 16, 4, flat((119, 120, 123), 2)), (7.6, 0, -.8, 1, 16, 4, flat((119, 120, 123), 2)))
w.paint('p0', 0, 'front', 0, 6, ['...aa......aa...', '..aaaa....aaaa..', '...aa......aa...'], {'a': (128, 129, 132)})

# The Hiding Place: half a mask, blind.
w = Worn('hiding_place', 43)
ROCK = hexes('23262d 343942 474e59 5e6672')
w.on('head', (2, -4, -4.45), (-4, -8, -.5, 8, 14, 1, stone(ROCK, base=1.8)), (3, -8, 0, 1, 12, 4, stone(ROCK, base=1.3)), (-4.6, -8, -.4, 1, 14, 1, lit(flat((200, 214, 236), 12))))

# The Beak.
w = Worn('beak', 44)
WAX = hexes('0f0f12 1b1b20 2a2a31 3d3d46')
w.on('head', (0, -8, 0), (-8, 0, -8, 16, 16, 9, cloth(WAX, folds=.3, down=.4), {'grow': .5}))
w.on('head', (0, -2.6, -4.6), (-2.5, -2, -5, 5, 5, 5, cloth(WAX, folds=.3)), rot=(6, 0, 0))
w.on('head', (0, -2.2, -7), (-1.5, -1.5, -7, 3, 4, 7, cloth(WAX, folds=.3)), rot=(16, 0, 0))
w.on('head', (0, -1, -10.2), (-1, -1, -4, 2, 2, 4, cloth(WAX, folds=.3)), rot=(30, 0, 0))
GLASS = {'g': (168, 176, 150), 'h': (226, 232, 206), '#': (74, 60, 40)}
for x in (-2, 2):
    w.on('head', (x, -3.7, -4.6), (-2, -2, -1, 4, 4, 1, metal(hexes('4a3c28 76603c a58a58'))))
w.paint('p4', 0, 'front', 1, 1, ['hg', 'gg'], GLASS); w.paint('p5', 0, 'front', 1, 1, ['hg', 'gg'], GLASS)

# The Moon Mask at each of its eight phases, full first as the game counts them.
SILVER = hexes('6f7b8e 98a4b4 c2ccd6 e6ecf0')
for phase in range(8):
    w = Worn(f'moon_mask/{phase}', 45)
    def disc(s, phase=phase):
        x, y = (s.X + .5) / 9.5, (s.Y + .5) / 9.5
        if s.face in ('front',):
            edge = math.sqrt(max(0, 1 - y * y))
            part = math.cos(phase / 8 * math.tau)         # 1 full, -1 new
            light = x * (1 if phase < 4 else -1) < edge * part if phase else True
            if phase == 4: light = False
            c = 2.2 + .9 * s.noise(s.X, s.Y, 3, 4) - .8 * (x * x + y * y > .86)
            return (pick(SILVER, c), True) if light else pick(hexes('141826 1e2436 2a3148'), c - 1.4)
        return pick(SILVER, 1)
    w.on('head', (0, -4, -4.7), (-6, -9, -.5, 12, 1, 1, disc), (-8, -8, -.5, 16, 2, 1, disc), (-9, -6, -.5, 18, 12, 1, disc), (-8, 6, -.5, 16, 2, 1, disc), (-6, 8, -.5, 12, 1, 1, disc))
    w.paint('p0', 2, 'front', 4, 5, ['##......##', '##......##'], {'#': (6, 7, 12)})
