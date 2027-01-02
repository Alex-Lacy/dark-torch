"""Paint the Veiled Hill cuboid nets. Matching cuts reuse the same cloth."""
from pathlib import Path
from random import Random

from PIL import Image


# Material, width, height, depth, u, v
CUTS = [
    ('turf', 26, 6, 28, 0, 0),
    ('slate', 32, 11, 20, 108, 0),
    ('basalt', 26, 27, 18, 108, 31),
    ('turf', 26, 7, 22, 0, 34),
    ('slate', 6, 23, 26, 0, 63),
    ('basalt', 20, 20, 14, 0, 112),
    ('basalt', 14, 24, 19, 0, 146),
    ('slate', 12, 21, 14, 64, 76),
    ('turf', 22, 13, 22, 0, 189),
    ('ridge', 10, 24, 22, 68, 111),
    ('fray', 30, 21, 2, 66, 157),
    ('ridge', 23, 24, 2, 0, 224),
    ('slate', 22, 16, 13, 50, 224),
    ('slate', 23, 24, 2, 116, 76),
    ('ridge', 26, 24, 2, 196, 31),
    ('fray', 30, 23, 2, 88, 180),
    ('slate', 26, 24, 2, 196, 57),
    ('ridge', 10, 18, 11, 212, 0),
    ('ridge', 14, 26, 9, 120, 205),
    ('ridge', 16, 4, 17, 130, 157),
    ('turf', 14, 10, 16, 196, 83),
    ('ridge', 6, 19, 11, 132, 109),
    ('void', 15, 15, 3, 132, 139),
    ('ash', 11, 5, 12, 152, 178),
    ('void', 19, 19, 4, 166, 109),
    ('ash', 8, 25, 3, 166, 76),
    ('ash', 18, 9, 2, 64, 63),
    ('ash', 15, 9, 2, 120, 240),
    ('fray', 22, 6, 2, 152, 195),
    ('iron', 2, 2, 9, 154, 240),
    ('ash', 24, 3, 3, 166, 132),
    ('bone', 8, 8, 4, 168, 138),
    ('iron', 14, 2, 2, 88, 205),
    ('iron', 12, 2, 2, 116, 104),
    ('silver', 16, 2, 2, 220, 109),
    ('bone', 2, 10, 2, 188, 76),
    ('silver', 2, 12, 2, 188, 88),
    ('bone', 2, 9, 2, 212, 109),
    ('bone', 3, 7, 3, 96, 34),
    ('pearl', 3, 4, 3, 96, 44),
    ('iron', 2, 8, 2, 96, 51),
    ('bone', 2, 8, 2, 212, 120),
    ('iron', 2, 10, 2, 88, 209),
    ('bone', 2, 7, 2, 66, 180),
    ('bone', 2, 3, 2, 188, 102),
]

PALETTE = {
    'basalt': (32, 42, 49), 'turf': (51, 65, 70), 'ridge': (61, 76, 82),
    'slate': (43, 56, 64), 'ash': (87, 103, 104), 'lace': (121, 133, 127),
    'bone': (151, 153, 136), 'iron': (62, 75, 72), 'silver': (114, 123, 111),
    'void': (9, 14, 17), 'pearl': (166, 174, 153),
}
rng = Random(244)
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)


def face(mat, u, v, w, h, side):
    # Broken vertical highlights, with a dark tide mark at the hem.
    frayed = mat == 'fray'
    if frayed:
        mat = 'slate'
    cloth = mat in ('ridge', 'ash', 'slate', 'lace')
    streaks = [rng.randrange(-9, 10) for _ in range(w)]
    for y in range(h):
        for x in range(w):
            if rng.random() < .16:
                streaks[x] = rng.randrange(-10, 13)
            if frayed and (side == 'base' or (side != 'top' and h-y <= (0, 2, 3, 1, 1, 4, 2)[x % 7])):
                continue
            light = streaks[x] + rng.randint(-3, 3)
            if mat == 'void':
                light //= 4
            elif side == 'top':
                light += 9
            elif side == 'base':
                light -= 9
            elif cloth:
                light += (0, 6, 8, 4, -7, -14, -8)[x % 7]
                light += (11 if x == 0 else -7 if x == w-1 else 0)
                if h > 9:
                    light -= int(9*y/h)
                    if (frayed or mat in ('ash', 'lace')) and h-y in (2, 4):
                        light += 19 if mat in ('ash', 'lace') else 8
            if mat in ('silver', 'bone', 'iron') and y == 0:
                light += 15
            color = tuple(max(0, c+light) for c in PALETTE[mat])
            skin.putpixel((u+x, v+y), color)
            if mat == 'pearl' and side == 'front':
                glow.putpixel((u+x, v+y), (89, 104, 91))

    if mat == 'turf' and side != 'base':
        for _ in range(w//5):
            x, y = rng.randrange(w), rng.randrange(h if side == 'top' else 2)
            for _ in range(18):
                i, j = x+rng.randint(-3, 3), y+rng.randint(-1, 2)
                if 0 <= i < w and 0 <= j < h:
                    skin.putpixel((u+i, v+j), rng.choice([(67, 78, 61), (80, 90, 67), (54, 67, 56)]))
            if 2 <= x < w-2 and y+4 < h and rng.random() < .43:
                for i, j, rgb in [(0, 4, (99, 111, 78)), (0, 3, (122, 140, 98)),
                                  (-1, 2, (195, 197, 169)), (1, 1, (169, 178, 161)),
                                  (0, 0, (229, 231, 207)), (1, 3, (207, 204, 171))]:
                    skin.putpixel((u+x+i, v+y+j), rgb)


for material, width, height, depth, x, y in CUTS:
    face(material, x+depth, y, width, depth, 'top')
    face(material, x+depth+width, y, width, depth, 'base')
    for side, span in [('side', depth), ('front', width), ('side', depth), ('back', width)]:
        face(material, x, y+depth, span, height, side)
        x += span

folder = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/binah'
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / 'veiled_hill.png')
glow.save(folder / 'veiled_hill_glow.png')
