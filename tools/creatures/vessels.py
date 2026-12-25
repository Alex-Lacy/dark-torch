"""Two relics that carry others: the Folding Boat, shaken out into a longship, and the Little Ark on its hilltop. Neither has movements
of its own; NetzachRenderers works the oars, the ark's door and who is seen at its windows."""
import math

from sculpt import *

CLOTH = hexes('1c2836 2a3a4c 3a4d61 4d6377 64798c 8193a3 a3b1bc')
GOLD = hexes('4a2f0c 7a5216 a87822 cf9f36 ecc659 fae793 fffbd8')
PITCH = hexes('0f0b09 19120e 251a13 34251a 453223 58422f 6d543c')
STRAW = hexes('5c451c 7e6128 a08038 bf9d4d d6b968 e8d38c')
WARM = hexes('3f2a18 5a3e24 765434 937049')

# ---- The Folding Boat: planks as thin as cloth, still creased where it was folded ----

s = Sculpt('Longship', 'relic/folding_boat', seed=77, note='It folds like a cloth, and goes in a pouch.')
boards = wood(CLOTH, along='z', base=3.9)


def plank(p):
    """Blue-grey sailcloth gone stiff: a pale crease at every fold, a line of stitches under the edge."""
    if p.face == 'top':
        return pick(CLOTH, 5.4 + p.r.uniform(-0.4, 0.4))
    if p.face in ('left', 'right'):
        if p.y == p.h - 1:
            return pick(CLOTH, 1.6)
        if p.y == 1 and p.x % 5 == 1:
            return pick(GOLD, 3)
        if p.x == 3:
            return pick(CLOTH, 5)
        if p.x == 4:
            return pick(CLOTH, 2.4)
    return boards(p)


POINTS = [(-31, 0.4, -6.5), (-24, 6.2, -3), (-14, 10.8, -0.8), (0, 12.2, 0), (14, 10.8, -0.6), (24, 6.2, -2.4), (30, 0.4, -5)]
s.part('hull', None, (0, 24, 0), (-6, -1.6, -17, 12, 1, 34, boards), (-3.5, -2, -24, 7, 1, 7, boards), (-3.5, -2, 17, 7, 1, 7, boards), (-1, -1, -25, 2, 1.4, 50, wood(CLOTH, along='z', base=1.6)),
       (-1, -6, -26, 2, 5, 6, boards), (-1, -9, -28, 2, 4, 6, boards), (-1, -6, 20, 2, 5, 6, boards), (-1, -9, 21, 2, 4, 6, boards))
for row, (wide, long, y) in enumerate(((0.62, 0.84, -4.6), (0.84, 0.93, -7.8), (1, 1, -11))):
    for i, ((z0, x0, y0), (z1, x1, y1)) in enumerate(zip(POINTS, POINTS[1:])):
        for q, k in (('left', 1), ('right', -1)):
            ax, bx, az, bz = x0 * wide * k, x1 * wide * k, z0 * long, z1 * long
            along = math.hypot(bx - ax, bz - az)
            turn, tip = math.degrees(math.atan2(bx - ax, bz - az)), -math.degrees(math.atan2(y1 - y0, along))
            n = along + 1.2
            s.part(f'strake_{row}_{i}_{q}', 'hull', ((ax + bx) / 2, y + (y0 + y1) / 2, (az + bz) / 2), (-0.5, 0, -n / 2, 1, 4, n, plank), rot=(tip, turn, 0))
# Ribs, and two thwarts to sit on.
for i, z in enumerate((-9, 7, 19)):
    w = 8.6 if z < 19 else 6
    s.both(f'rib_{i}', 'hull', (w * 0.62, -2, z), (0, -8.4, -0.5, 1, 8.8, 1, wood(CLOTH, base=1.6)), rot=(0, 0, 27))
for i, z in enumerate((2.4, 14.4)):
    s.part(f'thwart_{i}', 'hull', (0, -4.4, z), (-8 + i, 0, 0, 16 - 2 * i, 1, 3, wood(CLOTH, along='x', base=4)))


def curl(name, z, y, lean, steps, k):
    """A gold post that goes up from the end of the keel and rolls in on itself."""
    parent, at = 'hull', (0, y, z)
    for i, (n, w, bend) in enumerate(steps):
        lean_ = lean if i == 0 else bend
        s.part(f'{name}_{i}', parent, at, (-w / 2, -n, -w / 2, w, n + 0.6, w, metal(GOLD, base=3)), rot=(lean_ * k, 0, 0))
        parent, at = f'{name}_{i}', (0, -n, 0)


curl('prow', -26, -1.5, 52, [(6, 3, 0), (5, 3, -14), (5, 3, -14), (5, 3, -14), (4, 3, -20), (4, 2, -34), (3, 2, -44), (3, 2, -50), (2, 2, -56), (2, 2, -62)], 1)
curl('stern', 25.5, -1.5, 50, [(6, 3, 0), (4, 3, -16), (4, 2, -20), (3, 2, -40), (3, 2, -52), (2, 2, -60)], -1)
s.part('eye', 'prow_3', (0, -2.5, 0), (-2, -1, -1, 4, 2, 2, flat((44, 82, 122))))
# The chest in the bow.
box = wood(CLOTH, along='x', base=2, planks=4)
s.part('chest', 'hull', (0, -2, -17.4), (-4.5, -4.6, -3.6, 9, 5, 7, box), (-5, -7, -4, 10, 3, 8, wood(CLOTH, along='x', base=3.4)),
       (-3.6, -7.3, -4.3, 1, 7.4, 8.6, metal(GOLD)), (2.6, -7.3, -4.3, 1, 7.4, 8.6, metal(GOLD)), (-1, -5.2, 3.6, 2, 2, 1, metal(GOLD, base=4)))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'oar_{q}', 'hull', (11.6 * k, -11, 5), (-7 if k > 0 else -17, -0.5, -0.5, 24, 1, 1, wood(CLOTH, along='x', base=5)), (16 if k > 0 else -24, -0.5, -2, 8, 1, 4, wood(CLOTH, along='x', base=3.6)), rot=(0, -28 * k, 20 * k))

# ---- The Little Ark ----

a = Sculpt('Ark', 'relic/little_ark', seed=40, note='Eight places, and a window for each.')
long, across, up = wood(PITCH, along='z', planks=4), wood(PITCH, along='x', planks=4), wood(PITCH, along='y', planks=4)


def planks(p):
    """Pitched boards, their joints running the length of her, with a drip of pitch here and there."""
    t = 3.1 + 0.7 * p.light + 0.8 * p.noise((p.X + p.Z) * 0.16, p.Y * 1.6, 3, 1.2)
    row = int(p.Y + 96)
    if row % 4 == 0:
        t -= 1.9
    elif row % 4 == 1:
        t += 0.7
    if int(p.X + p.Z + 96 + (row // 4) * 7) % 15 == 0:
        t -= 1.4
    if p.noise((p.X + p.Z) * 1.3, p.Y * 0.18, 70, 2) > 0.62:
        t = 0.5
    return pick(PITCH, t + p.r.uniform(-0.25, 0.25))


def thatch(p):
    """Straw, laid down the slope in rows, each row's ends hanging over the next."""
    if p.face in ('top', 'bottom'):
        v, u = p.x, p.y
    else:
        v, u = p.y, p.x
    t = 3 + 1.1 * p.noise(u * 1.8, v * 0.25, p.box['n'], 1.2) + (-1.5 if v % 6 == 5 else 0.7 if v % 6 == 0 else 0)
    if p.face != 'top':
        t -= 0.9
    return pick(STRAW, t + p.r.uniform(-0.3, 0.3))


beam = wood(PITCH, along='z', base=1.7)
a.part('ark', None, (0, 24, 0), (-17, -5, -20, 34, 5, 40, planks), (-21, -14, -22, 42, 9, 44, planks), (-22, -16, -23, 44, 2, 46, wood(PITCH, along='z', base=4.6)),
       (-16.5, -32, -18, 33, 16, 36, planks), (-2, -1.2, -21, 4, 2, 42, beam),
       (-22, -18, -23, 11, 2, 9, planks), (11, -18, -23, 11, 2, 9, planks), (-22, -20, -23, 11, 2, 4, planks), (11, -20, -23, 11, 2, 4, planks),
       (-22, -18, 14, 44, 2, 9, planks), (-22, -20, 19, 44, 2, 4, planks))
# Her stem and stern posts, and the corners of the house.
a.part('stern_post', 'ark', (0, 0, 21), (-1.5, -20, 0, 3, 20, 3, wood(PITCH, base=1.7)))
for i, (x, z) in enumerate(((-17.2, -18.7), (15.2, -18.7), (-17.2, 16.7), (15.2, 16.7))):
    a.part(f'corner_{i}', 'ark', (x, -32, z), (0, 0, 0, 2, 16, 2, wood(PITCH, base=1.7)))
# The gable ends, stepped up under the thatch.
for i in range(5):
    w = 30 - 6 * i
    a.part(f'gable_{i}', 'ark', (0, -34.6 - 2.6 * i, 0), (-w / 2, 0, -17 , w, 3, 34, planks))
for q, k in (('left', 1), ('right', -1)):
    a.part(f'roof_{q}', 'ark', (0, -47.6, 0), (0 if k > 0 else -25, -0.6, -21, 25, 3, 42, thatch), (0 if k > 0 else -24, 2, -20, 24, 1, 40, wood(PITCH, along='x', base=2)), rot=(0, 0, 40 * k))
a.part('ridge', 'ark', (0, -48.6, 0), (-3, 0, -22, 6, 3, 44, thatch), (-4, 1.8, -21.5, 8, 2, 43, thatch))
# The way in: a block across, at the bottom, and its door hinged along the sill. As drawn it stands shut.
a.part('doorway', 'ark', (0, 0, -22.1), (-9, -20, -0.6, 2, 20, 2, wood(WARM, base=1.6)), (7, -20, -0.6, 2, 20, 2, wood(WARM, base=1.6)), (-10, -22, -1, 20, 2, 3, wood(WARM, along='x', base=2)), (-7, -20, -0.2, 14, 20, 1, flat((9, 7, 7))))
a.part('lantern', 'doorway', (0, -20, -1.4), (-0.5, 0, -0.5, 1, 1, 1, flat((40, 36, 34))), (-1, 1, -1, 2, 3, 2, lit(flat((255, 196, 92)))))
a.part('door', 'ark', (0, -1, -23), (-7, -19, -1, 14, 19, 1, wood(WARM, planks=4)), (-7, -16, -1.4, 14, 2, 1, wood(PITCH, along='x', base=1.6)), (-7, -5, -1.4, 14, 2, 1, wood(PITCH, along='x', base=1.6)))

# Her eight windows, four a side, and painted at each the shape of whoever has it.
SHAPES = {
    'walks': ['......', '....#.', '....##', '.####.', '.####.', '.#..#.'],
    'stands': ['..##..', '..##..', '.####.', '.####.', '..##..', '..##..'],
    'crawls': ['......', '#.##.#', '.####.', '######', '.####.', '#....#'],
    'flies': ['......', '.##...', '###.#.', '.####.', '..###.', '...#..'],
}
LIGHT = {'#': (44, 24, 14), '.': (255, 190, 88)}
for i in range(8):
    k = 1 if i % 2 == 0 else -1
    q, face = ('left', 'left') if k > 0 else ('right', 'right')
    z = -12.6 + 8.4 * (i // 2)
    a.part(f'window_{i}', 'ark', (16.5 * k, -25, z), (-0.6 if k > 0 else -0.4, -4, -4, 1, 8, 8, wood(WARM, base=2)))
    a.paint(f'window_{i}', 0, face, 1, 1, ['######'] * 6, {'#': (14, 12, 15)})
    for shape, rows in SHAPES.items():
        a.part(f'{shape}_{i}', f'window_{i}', (0.5 * k, 0, 0), (-0.8 if k > 0 else -0.2, -3, -3, 1, 6, 6, flat((14, 12, 15)), {'share': shape}))
for shape, rows in SHAPES.items():
    for face in ('left', 'right'):
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                a.paint(f'{shape}_0', 0, face, x, y, [ch.replace('.', 'o')], {'#': LIGHT['#'], 'o': tuple(max(0, c - 14 * (abs(x - 2) + abs(y - 2))) for c in LIGHT['.'])}, 'o')

MADE = [s, a]
