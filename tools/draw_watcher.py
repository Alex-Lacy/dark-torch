"""Paint the Watcher's box nets and its two ground marks."""
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/keter'
OUT.mkdir(parents=True, exist_ok=True)

# UV origin, box dimensions and finish in model order
BOXES = [
    (0, 0, 4, 15, 3, 'core'),
    (14, 0, 6, 4, 4, 'ash'),
    (34, 0, 9, 4, 4, 'ash'),
    (60, 0, 3, 4, 2, 'core'),
    (70, 0, 5, 7, 2, 'silk'),
    (84, 0, 2, 12, 1, 'silk'),
    (90, 0, 6, 9, 1, 'print'),
    (104, 0, 6, 9, 1, 'reverse'),
    (118, 0, 6, 9, 1, 'print'),
    (132, 0, 2, 10, 2, 'silk'),
    (140, 0, 1, 17, 2, 'ash'),
    (146, 0, 2, 11, 1, 'silk'),
    (152, 0, 1, 11, 1, 'ash'),
    (156, 0, 1, 17, 1, 'silk'),
    (160, 0, 2, 10, 2, 'silk'),
    (168, 0, 1, 13, 2, 'ash'),
    (174, 0, 2, 13, 1, 'silk'),
    (180, 0, 1, 17, 1, 'ash'),
    (184, 0, 1, 15, 1, 'silk'),
    (188, 0, 7, 7, 6, 'ivory'),
    (214, 0, 5, 3, 5, 'ivory'),
    (234, 0, 5, 1, 5, 'ivory'),
    (0, 20, 4, 2, 1, 'ring'),
    (10, 20, 4, 2, 1, 'ring'),
    (20, 20, 4, 2, 1, 'ring'),
    (30, 20, 4, 2, 1, 'ring'),
    (40, 20, 4, 2, 1, 'ring'),
    (50, 20, 4, 2, 1, 'ring'),
    (60, 20, 4, 2, 1, 'ring'),
    (70, 20, 4, 2, 1, 'ring'),
    (80, 20, 4, 2, 1, 'ring'),
    (90, 20, 4, 2, 1, 'ring'),
    (100, 20, 4, 2, 1, 'ring'),
    (110, 20, 4, 2, 1, 'ring'),
    (120, 20, 2, 17, 2, 'core'),
    (128, 20, 3, 6, 3, 'ash'),
    (140, 20, 1, 11, 2, 'silk'),
    (146, 20, 1, 9, 2, 'silk'),
    (152, 20, 1, 12, 1, 'ash'),
    (156, 20, 2, 17, 2, 'core'),
    (164, 20, 3, 5, 3, 'ash'),
    (176, 20, 1, 9, 2, 'silk'),
    (182, 20, 4, 4, 2, 'ash'),
    (194, 20, 1, 4, 1, 'ash'),
    (198, 20, 1, 5, 1, 'digit'),
    (202, 20, 1, 6, 1, 'digit'),
    (206, 20, 1, 5, 1, 'digit'),
    (210, 20, 1, 4, 1, 'digit'),
    (214, 20, 3, 14, 3, 'core'),
    (226, 20, 2, 11, 1, 'silk'),
    (232, 20, 2, 16, 2, 'core'),
    (240, 20, 3, 4, 3, 'ash'),
    (0, 40, 2, 8, 1, 'silk'),
    (6, 40, 3, 2, 6, 'ash'),
    (24, 40, 3, 1, 3, 'digit'),
    (36, 40, 2, 17, 2, 'core'),
    (44, 40, 3, 6, 3, 'ash'),
    (56, 40, 1, 9, 2, 'silk'),
    (62, 40, 1, 7, 2, 'silk'),
    (68, 40, 1, 10, 1, 'ash'),
    (72, 40, 2, 17, 2, 'core'),
    (80, 40, 3, 5, 3, 'ash'),
    (92, 40, 1, 11, 2, 'silk'),
    (98, 40, 4, 4, 2, 'ash'),
    (110, 40, 1, 4, 1, 'ash'),
    (114, 40, 1, 5, 1, 'digit'),
    (118, 40, 1, 6, 1, 'digit'),
    (122, 40, 1, 5, 1, 'digit'),
    (126, 40, 1, 4, 1, 'digit'),
    (130, 40, 3, 14, 3, 'core'),
    (142, 40, 2, 9, 1, 'silk'),
    (148, 40, 2, 16, 2, 'core'),
    (156, 40, 3, 4, 3, 'ash'),
    (168, 40, 2, 8, 1, 'silk'),
    (174, 40, 3, 2, 6, 'ash'),
    (192, 40, 3, 1, 3, 'digit'),
]

skin = Image.new('RGBA', (256, 64))
glow = Image.new('RGBA', skin.size)
rng = Random(182)
palette = [(57, 53, 50), (81, 75, 69), (105, 98, 89), (132, 124, 114),
           (157, 149, 137), (180, 172, 159), (200, 193, 180),
           (219, 212, 199), (237, 231, 216)]
sole = ['.#....', '.#.###', '.####.', '.####.', '..###.', '...##.',
        '..###.', '..##..', '......']


def paint(u, v, w, h, finish, side):
    base = dict(core=2, ash=5, silk=6, ivory=7, ring=4, digit=5,
                print=5, reverse=5)[finish]
    for x in range(w):
        stripe = rng.choice([-1, 0, 0, 1])
        for y in range(h):
            tone = base + [1, -2, -1, 0, -1, 0][side]
            if finish == 'ivory':
                tone -= int(y >= h - 2 or x == w - 1)
                tone += rng.choice([0] * 8 + [1])
            else:
                tone += stripe + rng.choice([-1, 0, 0, 0, 0, 1])
                if h > 3:
                    tone -= int(y == 0) + int(y > h * .7)
                    if y == h - 1:
                        tone += 2
            if finish in ('print', 'reverse') and side == 5:
                if sole[y][x if finish == 'print' else w - x - 1] == '#':
                    tone = 2 if y < 6 else 3
            point = u + x, v + y
            skin.putpixel(point, palette[max(0, min(8, tone))])
            if finish == 'ring' and side in (3, 5) and y == 1:
                glow.putpixel(point, (255, 219, 127))
                skin.putpixel(point, (214, 168, 84))


for u, v, w, h, d, finish in BOXES:
    paint(u + d, v, w, d, finish, 0)
    paint(u + d + w, v, w, d, finish, 1)
    for side, width in enumerate((d, w, d, w), 2):
        paint(u, v + d, width, h, finish, side)
        u += width

skin.save(OUT / 'watcher.png')
glow.save(OUT / 'watcher_glow.png')


def mark(name, outline, pads):
    im = Image.new('RGBA', (32, 32))
    pen = ImageDraw.Draw(im)
    pen.polygon(outline, fill=(211,) * 3)
    for pad in pads:
        pen.rounded_rectangle(pad, 1, fill=(230,) * 3)
    im.save(OUT / ('watcher_' + name + '.png'))


mark('foot', [(10, 10), (15, 8), (21, 9), (22, 13), (20, 19), (20, 26),
              (18, 28), (14, 28), (12, 26), (13, 22), (16, 18), (15, 15), (10, 13)],
     [(9, 3, 12, 8), (14, 3, 15, 6), (17, 4, 18, 6), (20, 5, 21, 7), (23, 7, 24, 9)])
mark('hand', [(10, 14), (24, 15), (23, 23), (20, 30), (14, 30), (9, 24),
              (3, 16), (4, 14), (6, 15), (10, 20)],
     [(10, 3, 12, 17), (15, 1, 17, 17), (19, 3, 21, 17), (23, 7, 25, 18)])
