"""Paint each box's unfolded faces in SwallowerModel UV order."""
from pathlib import Path
from random import Random

from PIL import Image

# Material, UV origin, width, height, depth
boxes = [
    ('gut', 32, 275, 13, 4, 12),
    ('shadow', 100, 275, 46, 7, 27),
    ('skin', 250, 275, 42, 9, 26),
    ('ridge', 0, 320, 24, 9, 16),
    ('skin', 90, 320, 28, 18, 5),
    ('ridge', 170, 320, 18, 11, 22),
    ('ridge', 260, 320, 18, 11, 22),
    ('skin', 170, 360, 10, 20, 22),
    ('skin', 260, 360, 10, 20, 22),
    ('skin', 0, 0, 38, 32, 26),
    ('skin', 154, 0, 36, 24, 25),
    ('shadow', 276, 0, 40, 17, 29),
    ('shadow', 414, 0, 15, 16, 27),
    ('shadow', 0, 63, 15, 16, 27),
    ('skin', 84, 63, 17, 24, 18),
    ('skin', 154, 63, 17, 24, 18),
    ('shadow', 224, 63, 38, 28, 10),
    ('pit', 324, 63, 26, 30, 10),
    ('skin', 396, 63, 12, 24, 16),
    ('skin', 452, 63, 12, 24, 16),
    ('ridge', 0, 106, 9, 26, 14),
    ('ridge', 46, 106, 9, 26, 14),
    ('ridge', 360, 320, 8, 32, 7),
    ('shadow', 120, 106, 13, 24, 14),
    ('shadow', 174, 106, 13, 24, 14),
    ('gut', 228, 106, 22, 12, 17),
    ('ridge', 324, 106, 35, 12, 23),
    ('skin', 440, 106, 25, 27, 6),
    ('shadow', 0, 146, 12, 10, 22),
    ('shadow', 68, 146, 12, 10, 22),
    ('skin', 136, 146, 14, 14, 16),
    ('skin', 196, 146, 14, 14, 16),
    ('skin', 256, 146, 16, 17, 13),
    ('skin', 314, 146, 16, 17, 13),
    ('skin', 372, 146, 8, 20, 10),
    ('skin', 408, 146, 8, 20, 10),
    ('ridge', 444, 146, 16, 12, 17),
    ('ridge', 0, 178, 16, 12, 17),
    ('pale', 66, 178, 7, 17, 12),
    ('pale', 104, 178, 7, 17, 12),
    ('pale', 142, 178, 21, 13, 15),
    ('shadow', 214, 178, 15, 6, 21),
    ('shadow', 286, 178, 15, 6, 21),
    ('skin', 358, 178, 13, 13, 14),
    ('skin', 412, 178, 13, 13, 14),
    ('ring', 466, 178, 20, 25, 2),
    ('lip', 0, 207, 3, 22, 5),
    ('lip', 16, 207, 3, 22, 5),
    ('tongue', 32, 207, 19, 21, 3),
    ('ridge', 76, 207, 15, 18, 4),
    ('ridge', 114, 207, 29, 13, 8),
    ('gut', 188, 207, 17, 10, 8),
    ('void', 250, 207, 14, 19, 2),
    ('ridge', 282, 207, 15, 5, 15),
    ('ridge', 342, 207, 15, 5, 15),
    ('pale', 402, 207, 19, 12, 8),
    ('pale', 456, 207, 19, 12, 8),
    ('pale', 0, 234, 4, 11, 6),
    ('pale', 20, 234, 4, 11, 6),
    ('pale', 40, 234, 16, 5, 11),
    ('pale', 94, 234, 4, 10, 6),
    ('pale', 114, 234, 4, 10, 6),
    ('lip', 134, 234, 24, 4, 11),
    ('pale', 204, 234, 5, 9, 6),
    ('pale', 226, 234, 5, 9, 6),
    ('pale', 248, 234, 4, 9, 6),
    ('pale', 268, 234, 4, 9, 6),
    ('skin', 288, 234, 16, 9, 5),
    ('skin', 330, 234, 16, 9, 5),
    ('pale', 372, 234, 4, 8, 6),
    ('pale', 392, 234, 4, 8, 6),
    ('lip', 412, 234, 27, 5, 8),
    ('pale', 482, 234, 4, 7, 5),
    ('tongue', 0, 251, 4, 8, 4),
    ('nail', 16, 251, 4, 5, 5),
    ('nail', 34, 251, 4, 5, 5),
    ('eye', 52, 251, 19, 5, 4),
    ('pale', 98, 251, 10, 4, 5),
    ('pale', 128, 251, 10, 4, 5),
    ('nail', 158, 251, 12, 4, 4),
    ('nail', 190, 251, 12, 4, 4),
    ('nail', 222, 251, 3, 5, 2),
    ('nail', 232, 251, 3, 5, 2),
    ('nail', 242, 251, 3, 5, 2),
    ('nail', 252, 251, 3, 5, 2),
    ('bone', 262, 251, 2, 4, 3),
    ('bone', 272, 251, 2, 4, 3),
    ('bone', 282, 251, 2, 4, 3),
    ('nail', 292, 251, 3, 5, 2),
    ('nail', 302, 251, 3, 5, 2),
    ('nail', 312, 251, 3, 5, 2),
    ('nail', 322, 251, 3, 5, 2),
    ('bone', 332, 251, 2, 4, 3),
    ('bone', 342, 251, 2, 4, 3),
    ('bone', 352, 251, 2, 3, 3),
    ('bone', 362, 251, 2, 3, 3),
    ('bone', 372, 251, 2, 3, 3),
    ('bone', 382, 251, 2, 3, 3),
    ('bone', 392, 251, 2, 2, 3),
    ('bone', 402, 251, 2, 2, 3),
    ('bone', 412, 251, 2, 2, 3),
    ('bone', 422, 251, 2, 2, 3),
    ('bone', 432, 251, 2, 2, 3),
]

colors = {
    'shadow': (49, 62, 72), 'skin': (80, 97, 109), 'ridge': (96, 112, 121),
    'gut': (87, 101, 112), 'pale': (117, 132, 137), 'nail': (57, 71, 79),
    'bone': (201, 192, 160), 'lip': (59, 48, 50), 'tongue': (121, 60, 51),
    'eye': (24, 31, 35), 'pit': (61, 31, 32), 'ring': (88, 39, 37),
    'void': (19, 10, 13),
}
skin = Image.new('RGBA', (512, 512))
glow = Image.new('RGBA', skin.size)
rng = Random(381)


def face(material, u, v, w, h, light, front=False):
    metal = material in ('skin', 'ridge', 'shadow', 'pale', 'gut')
    patches = {}
    for y in range(h):
        for x in range(w):
            edge = min(x, w-1-x, y, h-1-y)
            noise = patches.setdefault((x//3, y//2), rng.randint(-6, 6))
            value = noise + rng.randint(-4, 4) + light + 9 - 20*y//h
            if edge == 0:
                value += 14 if y == 0 else -10
            if metal and h >= 10:
                # Sagging folds and runs of tarnish
                arc = y + (2*x-w)**2 * 4//(w*w)
                if arc in (h-2, h-5):
                    value -= 15
                elif arc == h-3:
                    value += 11
                if (x*13+u) % 17 < 2 and y < h//2:
                    value -= 10
            if material == 'gut' and front:
                # Gradual tarnish around a taut, lighter centre.
                radius = ((2*x+1-w)/w)**2 + ((2*y+1-h)/h)**2
                value += 18 - 7*int(4*radius)
            if material in ('void', 'eye'):
                value //= 4
            if material == 'ring':
                value += 15 if y % 4 == 1 else -8
            rgb = tuple(max(0, c+value) for c in colors[material])
            if material == 'eye' and front and abs(x-9) in (5, 6, 7) and y == 2:
                rgb = (255, 219, 140)
                glow.putpixel((u+x, v+y), rgb)
            skin.putpixel((u+x, v+y), rgb)


for mat, u, v, w, h, d in boxes:
    face(mat, u+d, v, w, d, 14)
    face(mat, u+d+w, v, w, d, -14)
    face(mat, u, v+d, d, h, -5)
    face(mat, u+d, v+d, w, h, 0, True)
    face(mat, u+d+w, v+d, d, h, -5)
    face(mat, u+d+w+d, v+d, w, h, -8)

# Wear is confined to load-bearing edges, knuckles, elbows and the jaw rim.
wear = {(100, 275), (276, 0), (412, 234), (136, 146), (196, 146),
        (402, 207), (456, 207)}
for mat, u, v, w, h, d in boxes:
    if (u, v) not in wear and not (mat == 'pale' and w == 4):
        continue
    faces = [(u, d), (u+2*d+w, w)]
    if v != 275 and u != 276:
        faces.append((u+d, w))
    for left, width in faces:
        for _ in range(rng.randint(1, 2 + width//6)):
            x = rng.randrange(width)
            y = h - rng.randint(1, min(5, h))
            slope = rng.choice([-1, 0, 1])
            for step in range(rng.randint(1, min(width, 8))):
                col, row = x + step, y + slope*step//2
                if col >= width or not 0 <= row < h:
                    break
                tint = rng.randint(124, 190)
                skin.putpixel((left+col, v+d+row), (tint, tint+12, tint+14))
                if row+1 < h:
                    skin.putpixel((left+col, v+d+row+1), (48, 62, 69))

# Relief silhouettes on the two shallow boxes, with shadow under the heel.
printing = [
    '...1...',
    '.1.1.1.',
    '.1.1.11',
    '.111111',
    '1.11111',
    '.11111.',
    '..1111.',
    '...22..',
]
for y, line in enumerate(printing):
    for x, value in enumerate(line):
        if value != '.':
            color = (160, 175, 179) if value == '1' else (42, 53, 60)
            skin.putpixel((1+x, 276+y), color)
            skin.putpixel((23-x, 276+y), color)


folder = Path('src/main/resources/assets/darktorch/textures/entity/binah')
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / 'swallower.png')
glow.save(folder / 'swallower_glow.png')
