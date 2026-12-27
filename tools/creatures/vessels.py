"""The Little Ark on its hilltop. It has no movements of its own; NetzachRenderers works its door and who is seen at its windows. The other
relic that carries people, the Folding Boat, is drawn by tools/draw_folding_boat.py, and its shape is written straight into LongshipModel."""

from sculpt import *

PITCH = hexes('0f0b09 19120e 251a13 34251a 453223 58422f 6d543c')
STRAW = hexes('5c451c 7e6128 a08038 bf9d4d d6b968 e8d38c')
WARM = hexes('3f2a18 5a3e24 765434 937049')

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

MADE = [a]
