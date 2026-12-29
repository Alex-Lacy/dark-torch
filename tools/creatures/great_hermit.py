# The crab in the game is newer than this: tools/draw_great_hermit.py draws its skins, and the Hermit*Model classes are changed by hand.
# The houses and the movements still come from here. tools/sculpt.py would put the old crab back.
"""The Great Hermit: a crab that wears whatever house will have it. Built at half size: the game doubles it. One body, six houses."""
from sculpt import *

CRAB = hexes('2e1a20 4a2a30 6e3f42 935854 b5746a d0958a e6bbae')
IVORY = hexes('6d6460 8f847c b3a89c d2c8ba ebe3d6')
SOFT = hexes('6b4a50 8d656a ad8487 caa4a3 e1c3bf f0ddd8')
WHITE = hexes('6f7a86 95a0aa b7c0c6 d2d8da e6e9e8 f6f7f4')
BLUE = hexes('16304a 1f4a6e 2f6a94 4f91b8 86bbd4')
STONE = hexes('343a44 4b525e 666e7b 838b96 a1a8b0 bfc4c8')
IRON = hexes('14161b 21242b 31363f 454b56 5f6671 818893')
BRASS = hexes('3a2a14 5d4520 86652f b08a46 d6b46a f0d99a')
WOOD = hexes('2a2018 40301f 5a452c 77603f 957d56 b09a72')
BRICK = hexes('2c1a16 48291f 673b2b 87513a a56b4e')
GLOW = [(70, 120, 160), (130, 190, 220), (200, 236, 246), (250, 255, 255)]

crab, soft, claw = shell(CRAB, pits=0.35, specks=IVORY[3]) if 'specks' in shell.__code__.co_varnames else shell(CRAB), None, None


def coil(p):
    """Bare and ridged: it was never meant to be seen."""
    c = skin(SOFT, veins=SOFT[:2], rough=0.6)(p)
    ring = (p.y if p.face in ('left', 'right', 'front', 'back') else p.y) % 6
    return pick(SOFT, 1.2 + p.light) if ring == 5 else c


def walls(p):
    """Limewash over stone, a band of blue tiles, and a salt line where the tide comes to."""
    if p.face in ('top', 'bottom'): return pick(WHITE, 3 + p.light * 0.6 + 0.5 * p.noise(p.X, p.Y, p.Z, 5))
    up = p.h - 1 - p.y
    if up < 5 + 2 * p.noise(p.X, 0, p.Z, 6): return pick(STONE, 2 + p.noise(p.X, p.Y, p.Z, 3))
    if p.h > 24 and 2 <= p.y < 7: return BLUE[2 if (p.x // 3 + p.y // 2) % 2 else 3] if (p.x % 3 and (p.y - 2) % 3 != 2) else BLUE[0]
    n = p.noise(p.X, p.Y, p.Z, 8) + 0.5 * p.noise(p.X, p.Y + 50, p.Z, 2.5)
    if n > 0.62: return pick(STONE, 3 + p.noise(p.X, p.Y, p.Z, 2))
    return pick(WHITE, 3.6 + p.light * 0.6 + n * 1.1 + (0.4 if up > 20 else -0.3))


dome_ = stone(WHITE, base=3.6, rough=0.8)
STAR = ['...g...', '...g...', '.ggwgg.', '..www..', '.ggwgg.', '..g.g..', '.g...g.']
HUGE = {'w': GLOW[3], 'g': GLOW[1]}


def base(name, file, high):
    """The crab itself. high: how far its back is off the ground."""
    s = Sculpt(name, f'yesod/{file}', seed=77, note='A crab that wears a house.')
    s.part('body', None, (0, 24 - high, 0))
    s.part('crab', 'body', (0, 0, -20), (-17, -8, -14, 34, 16, 30, crab), (-20, -5, -8, 40, 11, 20, crab), (-12, -10, -10, 24, 4, 20, crab), (-10, -2, -18, 20, 8, 5, crab), (-7, 5, -17, 14, 4, 4, shell(CRAB, base=1)))
    for side, k in (('left', 1), ('right', -1)):
        x = lambda a, w: a if k > 0 else -a - w
        s.part(f'stalk_{side}', 'crab', (6 * k, -8, -13), (-1.5, -16, -1.5, 3, 17, 3, crab), rot=(16, 0, 12 * k))
        s.part(f'eye_{side}', f'stalk_{side}', (0, -16, 0), (-3, -6, -3, 6, 7, 6, shell(hexes('07080b 11141b 1e2430 39455c 6f86a8'))), (-1.5, -5, -3.6, 2, 2, 1, flat((222, 234, 244))))
        s.part(f'feeler_{side}', 'crab', (10 * k, -4, -17), (-0.5, -0.5, -34, 1, 1, 35, flat(CRAB[4])), rot=(-24, -24 * k, 0))
        for i in range(4):
            z = -8 + i * 8
            s.part(f'leg_{i}_{side}', 'crab', (16 * k, 2, z), (x(-2, 46), -5, -4.5, 46, 9, 9, crab), (x(40, 10), -6, -5.5, 10, 11, 11, crab), rot=(0, (30 - i * 22) * k, -36 * k))
            s.part(f'shin_{i}_{side}', f'leg_{i}_{side}', (45 * k, 0, 0), (x(-2, 44), -4, -3.5, 44, 7, 7, crab), *[(x(6 + j * 9, 2), -6, -1, 2, 3, 2, horn(IVORY)) for j in range(4)], rot=(0, 0, 90 * k))
            s.part(f'toe_{i}_{side}', f'shin_{i}_{side}', (41 * k, 0, 0), (x(-1, 26), -2.5, -2.5, 26, 5, 5, horn(IVORY + [], along='x', base=2)), (x(24, 10), -1.5, -1.5, 10, 3, 3, horn(IVORY, along='x', base=1)), rot=(0, 0, 14 * k))
    # The great claw, broad and flat enough to be a front door, and the little one.
    s.part('arm', 'crab', (15, 1, -13), (-3, -5, -20, 11, 10, 24, crab), rot=(0, -34, 0))
    s.part('great_claw', 'arm', (3, 0, -19), (-6, -18, -14, 14, 32, 16, crab), (-5, -20, -26, 12, 26, 14, crab), (-4, -21, -36, 9, 18, 12, crab), (-3, -21, -42, 6, 10, 8, horn(IVORY, along='z')), *[(-7.6, -14 + i * 6, -10 + (i % 2) * 4, 2, 3, 3, horn(IVORY)) for i in range(5)], rot=(0, 50, 0))
    s.part('thumb', 'great_claw', (1, 5, -15), (-4, -1, -20, 9, 9, 22, crab), (-3, -4, -26, 7, 9, 9, horn(IVORY, along='z')), rot=(-10, 0, 0))
    s.part('little_arm', 'crab', (-14, 2, -13), (-5, -4, -16, 8, 8, 18, crab), rot=(0, 26, 0))
    s.part('little_claw', 'little_arm', (-1, 0, -16), (-4, -5, -11, 8, 9, 12, crab), (-3, -5, -18, 5, 4, 8, horn(IVORY, along='z')), rot=(0, -40, 0))
    s.part('little_thumb', 'little_claw', (0, 2, -9), (-3, -1, -9, 5, 4, 10, horn(IVORY, along='z')), rot=(-8, 0, 0))
    # The part of it that houses are for.
    s.part('coil_0', 'body', (0, 0, -6), (-13, -10, -2, 26, 20, 18, coil), rot=(8, 0, 0))
    for i in range(1, 7):
        w = 24 - i * 3
        s.part(f'coil_{i}', f'coil_{i - 1}', (0, 0, 15 if i == 1 else 12), (-w / 2, -w * 0.42, -2, w, round(w * 0.84), 14, coil), rot=(-16, 10 + i * 3, 0))
    s.part('hook', 'coil_6', (0, 0, 11), (-3, -2, 0, 3, 5, 5, horn(IVORY, along='z')), (1, -2, 0, 2, 4, 4, horn(IVORY, along='z')))
    return s


def room(s, name, parent, at, wide, tall, deep, dome=True):
    """One room of the bath: walls, a lip round the top, and a dome with stars let into it."""
    w, h, d = wide, tall, deep
    boxes = [(-w / 2, -h, -d / 2, w, h, d, walls), (-w / 2 - 1.5, -h - 3, -d / 2 - 1.5, w + 3, 4, d + 3, stone(WHITE, base=4))]
    s.part(name, parent, at, *boxes)
    if dome:
        s.part(f'{name}_dome', name, (0, -h - 3, 0), *ball((0, 0, 0), w - 6, w * 0.92, d - 6, 6, dome_, 0.5), (-2, -w * 0.46 - 8, -2, 4, 8, 4, metal(BRASS)), (-1, -w * 0.46 - 14, -1, 2, 6, 2, metal(BRASS)))
        for i, face in enumerate(('front', 'left', 'right', 'back')):
            for b in (2, 6):
                s.paint(f'{name}_dome', b, face, 4 + 9 * (b == 2), 1, STAR, HUGE, 'wg')


def bath(s):
    s.part('house', 'body', (0, 14, 8), (-86, -4, -30, 172, 5, 62, stone(STONE)))
    room(s, 'middle', 'house', (0, -3, 0), 60, 50, 60)
    room(s, 'east', 'house', (57, -3, 2), 54, 38, 54)
    room(s, 'west', 'house', (-57, -3, 2), 54, 38, 54)
    for r, w, h in (('middle', 60, 50), ('east', 54, 38), ('west', 54, 38)):
        dark = {'#': (9, 13, 19), 'b': BLUE[2], 'c': BLUE[3], 'w': WHITE[5]}
        arch = ['......bcbcbcb......', '...bcb#######bcb...', '..cb###########bc..', '.bc#############cb.', '.c###############c.'] + ['b#################b' if i % 2 else 'c#################c' for i in range(20)]
        s.paint(r, 0, 'front', w // 2 - 9, h - 25, arch, dark)
        for face in ('left', 'right', 'back'):
            s.paint(r, 0, face, w // 2 - 4, 14, STAR, HUGE, 'wg')
            s.paint(r, 0, face, w // 2 - 20, 14, STAR, HUGE, 'wg')
            s.paint(r, 0, face, w // 2 + 12, 14, STAR, HUGE, 'wg')
    for x in (-84, -30, 28, 80): s.part(f'weed_{x + 84}', 'house', (x, 0, -30), (0, -2, 0, 5, 18, 1, cloth(hexes('16241f 23382c 34523d 4a6e50'), torn=7)))
    # What the damp kept warm.
    s.part('chimney', 'house', (24, -52, 22), (-5, -22, -5, 10, 24, 10, walls), (-6, -25, -6, 12, 4, 12, stone(STONE)))


def tower(s):
    s.part('house', 'body', (0, 14, 12), (-32, -5, -32, 64, 6, 64, stone(STONE)), rot=(-6, 0, 0))
    s.part('shaft', 'house', (0, -4, 0), (-28, -56, -28, 56, 56, 56, stone(STONE, base=3, courses=5)), (-25, -96, -25, 50, 41, 50, stone(STONE, base=3.2, courses=5)))
    for face in ('front', 'left', 'right', 'back'): s.paint('shaft', 1, face, 22, 10, ['.###.', '#####'] + ['#####'] * 12, {'#': (10, 13, 18)})
    s.paint('shaft', 0, 'front', 17, 24, ['.......########.......', '....##############....', '..##################..'] + ['.####################.'] * 29, {'#': (10, 13, 18)})
    s.part('belfry', 'shaft', (0, -96, 0), (-28, -4, -28, 56, 5, 56, stone(STONE, base=4)), *[(a, -32, b, 7, 29, 7, stone(STONE, base=3.4, courses=5)) for a in (-25, 18) for b in (-25, 18)], (-27, -36, -27, 54, 5, 54, stone(STONE, base=4)))
    s.part('roof', 'belfry', (0, -36, 0), (-22, -8, -22, 44, 9, 44, metal(hexes('23403c 33594f 4a7768 6a9884 93bba4'), shine=0.6)), (-14, -17, -14, 28, 10, 28, metal(hexes('23403c 33594f 4a7768 6a9884 93bba4'), shine=0.6)), (-6, -26, -6, 12, 10, 12, metal(hexes('23403c 33594f 4a7768 6a9884'), shine=0.6)), (-1, -36, -1, 2, 11, 2, iron(IRON)))
    s.part('bell', 'belfry', (0, -30, 0), (-9, 4, -9, 18, 13, 18, metal(BRASS)), (-11, 16, -11, 22, 5, 22, metal(BRASS)), (-6, 0, -6, 12, 5, 12, metal(BRASS)))
    s.part('clapper', 'bell', (0, 6, 0), (-1, 0, -1, 2, 13, 2, iron(IRON)), (-3, 12, -3, 6, 6, 6, iron(IRON)))


def tub(s):
    c = metal(hexes('6a7078 8b9299 adb4b8 cdd2d3 e6e9e7 f8f9f6'), shine=0.8)
    s.part('house', 'body', (0, -8, 12), (-15, -12, -24, 30, 3, 50, c), (-17, -11, -26, 2, 20, 54, c), (15, -11, -26, 2, 20, 54, c), (-15, -11, 26, 30, 20, 2, c), (-15, -11, -26, 30, 12, 2, c), (-19, 7, -28, 38, 3, 4, metal(BRASS)), (-19, 7, 26, 38, 3, 4, metal(BRASS)), (-19, 7, -24, 3, 3, 50, metal(BRASS)), (16, 7, -24, 3, 3, 50, metal(BRASS)),
           *[(a, -20, b, 4, 8, 4, metal(BRASS)) for a in (-14, 10) for b in (-22, 20)], rot=(-14, 0, 0))


def boat(s):
    w = wood(WOOD, along='z', planks=5)
    s.part('house', 'body', (0, -2, 8), (-22, -16, -42, 44, 5, 88, w), (-27, -12, -36, 5, 18, 78, w), (22, -12, -36, 5, 18, 78, w), (-15, -14, -52, 30, 18, 12, w), (-8, -12, -60, 16, 14, 10, w), (-22, -12, 40, 44, 18, 5, w), (-2, -21, -54, 4, 6, 100, wood(WOOD, along='z', base=1.4)), (-27, 4, -36, 54, 2, 4, wood(WOOD, along='x', base=4)), rot=(-6, 0, 7))
    for x, z in ((-14, -20), (6, 14), (-4, 32)): s.part(f'barnacle_{z + 20}', 'house', (x, -16, z), (-4, -3, -4, 7, 4, 6, stone(IVORY)), (2, -2, 1, 4, 3, 4, stone(IVORY)))
    s.part('oar', 'house', (28, -2, 0), (-1, -1, -34, 2, 2, 60, wood(WOOD, along='z', base=4)), (-3, -0.5, -50, 6, 1, 17, wood(WOOD, along='z', base=4)), rot=(12, 10, 0))


def oven(s):
    b = stone(BRICK, courses=4)
    s.part('house', 'body', (0, 10, 14), (-34, -8, -28, 68, 14, 62, b), *ball((0, -8, 4), 62, 62, 58, 6, stone(BRICK, base=2.4, courses=4, rough=0.8), 0.5), (-14, -28, -30, 28, 22, 8, b), (-7, -56, 14, 14, 26, 14, b), (-9, -60, 12, 18, 5, 18, stone(STONE)), rot=(-4, 0, 0))
    s.paint('house', s.parts['house']['boxes'].index(s.parts['house']['boxes'][-4]) if False else len(s.parts['house']['boxes']) - 3, 'front', 5, 4, ['....##########....', '..##############..', '.################.', '##################', '#########oo#######', '#######ooOOo######', '#####ooOOYYOOoo###', '###oOOOYYYYYOOOo##', '##oOOYYYYYYYYOOOo#'] + ['##oOOYYYYYYYYYOOo#'] * 4, {'#': (12, 9, 9), 'o': (120, 38, 14), 'O': (222, 96, 24), 'Y': (255, 196, 84)}, 'oOY')


# ---- What it does ----
def stand(fold=0.0, tip=0.0, high=40):
    """fold: how far its legs have let it down, 0 to 1. tip: which way it leans."""
    out = {'body': {'r': (0, 0, tip), 'p': (0, -(high - 14) * fold, 0)}}
    for side, k in (('left', 1), ('right', -1)):
        for i in range(4):
            out[f'leg_{i}_{side}'] = (0, 0, (-34 * fold) * k)
            out[f'shin_{i}_{side}'] = (0, 0, (28 * fold) * k)
    return out


def gait(t, much=16, up=14):
    out = {}
    for side, k in (('left', 1), ('right', -1)):
        for i in range(4):
            a = 2 * math.pi * (t + i * 0.27 + (0.5 if k < 0 else 0))
            out[f'leg_{i}_{side}'] = (0, much * math.sin(a), -up * max(0, math.cos(a)) * k)
            out[f'shin_{i}_{side}'] = (0, 0, up * 0.6 * max(0, math.cos(a)) * k)
    return out


def door(y, open_=0, x=0): return {'arm': (x, y, 0), 'thumb': (open_, 0, 0)}


def moves(s, kind, high):
    st = lambda f=0.0, tip=0.0: stand(f, tip, high)
    look = lambda a: {'stalk_left': (0, a, 0), 'stalk_right': (0, a, 0)}
    s.move('IDLE', 5, [(0, {**st(), **door(0)}), (1.2, {**look(24), 'thumb': (8, 0, 0), 'little_thumb': (20, 0, 0)}), (1.6, {'little_thumb': (0, 0, 0)}), (2.5, {'body': {'p': (0, -2, 0)}, 'coil_2': (0, 6, 0)}), (3.4, look(-26)), (3.8, {'little_thumb': (18, 0, 0)}), (5, {**st(), **door(0), **look(0), 'little_thumb': (0, 0, 0), 'coil_2': (0, 0, 0)})], loop=True)
    s.move('MOVE', 1.2 if kind != 'bare' else 0.7, [((1.2 if kind != 'bare' else 0.7) * i / 8, {**gait(i / 8, 16 if kind != 'bare' else 24), 'body': {'r': (0, 0, 2.5 * math.sin(math.pi * i / 2)), 'p': (0, 1.5 * abs(math.sin(math.pi * i / 4)), 0)}}) for i in range(9)], loop=True)
    # Down flush, with a claw for a door.
    s.move('SAT', 4, [(0, {**st(1), **door(26, 0, 0), 'great_claw': (0, 24, 0)}), (2, {'thumb': (6, 0, 0), **look(14)}), (4, {**st(1), **door(26, 0, 0), 'great_claw': (0, 24, 0), **look(0)})], loop=True)
    s.move('RISE', 2, [(0, {**st(1), **door(26), 'great_claw': (0, 24, 0)}), (0.5, {**st(0.95, 4), **look(-30)}), (0.9, {**st(0.7, -5), **look(30)}), (1.4, {**st(0.2, 3), **door(-10, 20)}), (1.75, {**st(-0.12), **look(0)})])
    s.move('SLAM', 2.4, [(0.4, {**door(-50, 14), 'great_claw': (0, -30, 0), **st(0, -4)}), (0.95, {**door(-66, 26), 'great_claw': (0, -44, 0), **st(0, -6)}), (1.1, {**door(56, 0), 'great_claw': (0, 40, 0), **st(0.1, 5)}), (1.25, {**door(50, 0)}), (1.7, {**door(40, 4), **st(0.05, 2)})])
    if kind == 'bath':
        s.move('SLAM_OUT', 2, [(0.4, {**door(40, 0), 'great_claw': (0, 40, 0)}), (0.75, door(48)), (0.9, {**door(-56, 10), 'great_claw': (0, -20, 0), **st(0, -5)}), (1.3, door(-46, 4))])
        s.move('SIDLE', 2.6, [(0.5, st(0.15, 9)), (1.25, {**st(0.2, 14), **look(40)}), *[(1.3 + i * 0.11, {**gait(i / 4, 20, 20), 'body': {'r': (0, 0, 10 - i), 'p': (0, 2 if i % 2 else -2, 0)}}) for i in range(9)], (2.4, st(0.05, -5))])
        s.move('SETTLE', 9, [(0.6, {**st(-0.2), **look(20)}), (1.4, {**st(-0.25, 2)}), (1.95, st(-0.2, -2)), (2.1, st(1)), (2.2, st(0.92)), (2.35, st(1)), (4.5, {**st(1), **door(26), 'great_claw': (0, 24, 0)}), (7.2, st(1)), (8.4, st(0.3, 3))])
        s.move('STEAM', 2.6, [(0.4, {**st(0.25), 'middle_dome': {'s': (1.02, 0.96, 1.02)}, 'east_dome': {'s': (1.02, 0.96, 1.02)}, 'west_dome': {'s': (1.02, 0.96, 1.02)}}), (1.15, {**st(0.4), 'middle_dome': {'s': (1.05, 0.9, 1.05)}, 'east_dome': {'s': (1.05, 0.9, 1.05)}, 'west_dome': {'s': (1.05, 0.9, 1.05)}}), (1.3, {**st(-0.05), 'middle_dome': {'s': (0.97, 1.09, 0.97)}, 'east_dome': {'s': (0.97, 1.09, 0.97)}, 'west_dome': {'s': (0.97, 1.09, 0.97)}}), (1.8, st(0))])
        s.move('SWEEP_ROOF', 2, [(0.4, {'arm': (-40, -30, 0), 'great_claw': (-30, -20, 0), 'thumb': (20, 0, 0)}), (0.95, {'arm': (-86, -46, 0), 'great_claw': (-60, -10, 0), 'thumb': (30, 0, 0)}), (1.1, {'arm': (-96, 20, 0), 'great_claw': (-74, 60, 0)}), (1.4, {'arm': (-60, 30, 0), 'great_claw': (-30, 30, 0)})])
    if kind == 'tower':
        s.move('TOPPLE', 8, [(0.5, {'body': {'r': (-6, 0, 0), 'p': (0, 0, 4)}}), (1.2, {'body': {'r': (-15, 0, 2), 'p': (0, 2, 8)}, 'bell': (20, 0, 0)}), (1.9, {'body': {'r': (-19, 0, -2), 'p': (0, 3, 10)}, 'bell': (26, 0, 0)}), (2.35, {'body': {'r': (87, 0, 0), 'p': (0, 0, -10)}, 'bell': (-50, 0, 0)}), (2.47, {'body': {'r': (82, 0, 0), 'p': (0, 3, -10)}}), (2.6, {'body': {'r': (87, 0, 0), 'p': (0, 0, -10)}, 'bell': (-80, 0, 0)}), *[(3 + i * 0.5, gait(i / 3, 10, 22)) for i in range(7)], (6.4, {'body': {'r': (84, 0, 0), 'p': (0, 0, -10)}}), (7.4, {'body': {'r': (20, 0, 0), 'p': (0, 0, -2)}})])
        s.move('SWING', 3, [(0.6, {'bell': (0, 0, 30), 'coil_3': (-20, 0, 0)}), (1.45, {'bell': (0, 0, 64)}), (1.7, {'bell': (0, 0, -50)}), (2.1, {'bell': (0, 0, 30)}), (2.5, {'bell': (0, 0, -14)})])
    # Four knocks on somebody's front door.
    s.move('RAP', 6.6, [(0.4, {**door(20), 'arm': (-20, 24, 0)}), *[k for i in range(4) for k in ((1.0 + i * 1.5, {'arm': (-44, 24, 0), 'great_claw': (-20, 0, 0)}), (1.1 + i * 1.5, {'arm': (6, 26, 0), 'great_claw': (14, 0, 0)}), (1.3 + i * 1.5, {'arm': (-14, 24, 0), 'great_claw': (0, 0, 0)}))], (6.2, door(10))])
    if kind == 'tub': s.move('CLUTCH', 3, [(0, {'little_arm': (-60, 70, 0), 'little_claw': (-20, 60, 0), 'house': (0, 0, 0)}), (0.8, {'house': (6, 0, 4)}), (1.5, {'house': (-4, 0, -3)}), (2.2, {'house': (4, 0, -4)}), (3, {'little_arm': (-60, 70, 0), 'little_claw': (-20, 60, 0), 'house': (0, 0, 0)})], loop=True)
    if kind == 'boat': s.move('CIRCLE', 3, [(0.4, {**st(0.2, 12), **look(30)}), (1.15, {**st(0.25, 15)}), *[(1.2 + i * 0.12, {**gait(i / 4, 26, 18), 'body': {'r': (0, 0, 12), 'p': (0, 1 if i % 2 else -2, 0)}}) for i in range(13)], (2.8, st(0.05))])
    if kind == 'oven': s.move('COUGH', 2.4, [(0.4, {'body': {'r': (-8, 0, 0), 'p': (0, 2, 4)}, 'house': {'s': (1.03, 0.96, 1.03)}}), (0.95, {'body': {'r': (-12, 0, 0), 'p': (0, 3, 6)}, 'house': {'s': (1.06, 0.92, 1.06)}}), (1.08, {'body': {'r': (10, 0, 0), 'p': (0, -4, -8)}, 'house': {'s': (0.95, 1.08, 0.95)}}), (1.3, {'body': {'r': (4, 0, 0), 'p': (0, 0, -2)}, 'house': {'s': (1.02, 0.97, 1.02)}}), (1.45, {'body': {'r': (8, 0, 0), 'p': (0, -3, -6)}, 'house': {'s': (0.97, 1.05, 0.97)}}), (1.8, {'house': {'s': (1, 1, 1)}})])
    if kind in ('bare', 'tub', 'boat', 'oven'):
        s.move('FLING', 2, [(0.4, {'arm': (30, 30, 0), 'great_claw': (30, 0, 0), **st(0.4)}), (0.95, {'arm': (44, 44, 0), 'great_claw': (40, 10, 0), **st(0.55)}), (1.08, {'arm': (-70, -20, 0), 'great_claw': (-60, 0, 0), **st(-0.05, -4)}), (1.4, {'arm': (-40, -20, 0), 'great_claw': (-10, 0, 0)})])
        # Backwards into it, a wriggle at a time.
        s.move('SQUEEZE_IN', 2.4, [(0, {'body': {'p': (0, -4, -34)}}), (0.4, {'body': {'r': (0, 14, 0), 'p': (0, -4, -26)}}), (0.8, {'body': {'r': (0, -14, 6), 'p': (0, -4, -18)}}), (1.2, {'body': {'r': (0, 12, -6), 'p': (0, -3, -11)}}), (1.6, {'body': {'r': (0, -8, 0), 'p': (0, -2, -5)}}), (2.0, {'body': {'r': (-6, 0, 0), 'p': (0, 2, 3)}})])
    s.move('DEATH', 3, [(0.3, {**st(-0.1, 8), **look(-40), **door(-40, 30)}), (0.8, {**st(0.5, -8), **gait(0.3, 30, 30)}), (1.3, {**st(0.8, 5), 'arm': (0, 30, 0)}), (2, {**st(1), 'arm': (0, 60, 0), 'great_claw': (0, 40, 0), 'stalk_left': (-60, 0, -40), 'stalk_right': (-60, 0, 40)}), (3, {**st(1.02), 'crab': {'p': (0, -2, 10)}, 'arm': (0, 64, 0), 'great_claw': (0, 44, 0), 'thumb': (0, 0, 0), 'stalk_left': (-86, 0, -30), 'stalk_right': (-86, 0, 30), 'little_arm': (0, -40, 0)})], ends=True)
    s.settle(leave=() if kind == 'bare' else ('coil_0', 'crab') if kind == 'tower' else ('coil_0',))


MADE = []
for name, file, kind, high, wear in (('HermitBathhouse', 'hermit_bathhouse', 'bath', 40, bath), ('HermitTower', 'hermit_tower', 'tower', 40, tower), ('HermitBare', 'hermit_bare', 'bare', 34, None), ('HermitTub', 'hermit_tub', 'tub', 36, tub), ('HermitBoat', 'hermit_boat', 'boat', 36, boat), ('HermitOven', 'hermit_oven', 'oven', 38, oven)):
    s = base(name, file, high)
    if wear: wear(s)
    if kind in ('bath', 'tower', 'oven'):
        # In here it's drawn right in, and only its front shows.
        for i in range(1, 7): s.parts[f'coil_{i}']['rot'] = (30, 34, 0)
    moves(s, kind, high)
    MADE.append(s)
