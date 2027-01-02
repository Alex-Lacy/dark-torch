"""Paint the Veiled Hill cuboid nets. Matching cuts reuse the same cloth."""
from pathlib import Path
from random import Random

from PIL import Image


# Material, width, height, depth, u, v
CUTS = [
    ('turf', 26, 6, 28, 0, 0),
    ('slate', 32, 11, 20, 108, 0),
    ('slate', 6, 23, 26, 108, 31),
    ('basalt', 26, 27, 18, 0, 34),
    ('slate', 32, 38, 7, 172, 31),
    ('turf', 26, 7, 22, 0, 79),
    ('basalt', 14, 24, 19, 172, 76),
    ('turf', 22, 13, 22, 0, 108),
    ('slate', 12, 21, 14, 96, 80),
    ('ridge', 10, 24, 22, 88, 115),
    ('basalt', 20, 20, 14, 0, 143),
    ('ridge', 11, 36, 6, 0, 177),
    ('turf', 14, 10, 16, 0, 219),
    ('ridge', 13, 41, 4, 60, 177),
    ('ridge', 10, 18, 11, 212, 0),
    ('ridge', 12, 38, 6, 94, 161),
    ('slate', 7, 31, 11, 94, 205),
    ('void', 19, 19, 4, 152, 119),
    ('ridge', 14, 26, 9, 198, 119),
    ('ridge', 16, 4, 17, 152, 154),
    ('ridge', 6, 37, 8, 218, 154),
    ('ash', 5, 32, 5, 88, 34),
    ('ridge', 6, 19, 11, 60, 222),
    ('slate', 6, 30, 4, 152, 80),
    ('ash', 11, 5, 12, 130, 199),
    ('void', 15, 15, 3, 130, 175),
    ('ash', 8, 25, 3, 34, 177),
    ('slate', 7, 30, 5, 130, 216),
    ('ash', 15, 16, 3, 166, 175),
    ('ridge', 7, 18, 4, 154, 216),
    ('ash', 24, 3, 3, 0, 245),
    ('bone', 8, 8, 4, 152, 142),
    ('lace', 2, 25, 2, 246, 76),
    ('iron', 2, 2, 9, 176, 142),
    ('iron', 14, 2, 2, 0, 252),
    ('lace', 4, 14, 2, 238, 103),
    ('silver', 16, 2, 2, 130, 193),
    ('silver', 2, 12, 2, 238, 76),
    ('pearl', 3, 4, 3, 96, 71),
    ('bone', 2, 8, 2, 238, 90),
    ('iron', 2, 10, 2, 246, 119),
    ('bone', 2, 9, 2, 246, 131),
    ('bone', 3, 7, 3, 244, 142),
    ('bone', 2, 10, 2, 246, 152),
    ('iron', 2, 8, 2, 246, 164),
    ('iron', 12, 2, 2, 32, 251),
    ('bone', 2, 7, 2, 94, 247),
    ('bone', 2, 3, 2, 88, 71),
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
    cloth = mat in ('ridge', 'ash', 'slate', 'lace')
    streaks = [rng.randrange(-9, 10) for _ in range(w)]
    for y in range(h):
        for x in range(w):
            if rng.random() < .16:
                streaks[x] = rng.randrange(-10, 13)
            light = streaks[x] + rng.randint(-3, 3)
            if mat == 'void':
                light //= 4
            elif side == 'top':
                light += 9
            elif side == 'base':
                light -= 9
            elif cloth:
                light += (11 if x == 0 else -7 if x == w-1 else 0)
                if h > 9:
                    light -= int(20*y/h)
                    if h-y in (2, 4):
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
            if 2 <= x < w-2 and y+3 < h and rng.random() < .43:
                for i, j, rgb in [(0, 3, (99, 111, 78)), (0, 2, (139, 146, 110)),
                                  (-1, 1, (181, 184, 154)), (1, 1, (162, 173, 155)),
                                  (0, 0, (229, 231, 207)), (0, 1, (207, 204, 161))]:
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
