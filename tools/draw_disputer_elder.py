"""Paint the Elder, using independent UV islands for each carving."""
from pathlib import Path
from PIL import Image
from random import Random

# Material, dimensions and UV origin. Matching carvings share stone.
ISLANDS = [
    ('ash', 12, 14, 7, 0, 0),
    ('wine', 14, 18, 2, 38, 0),
    ('ash', 6, 11, 6, 70, 0),
    ('blade', 6, 15, 2, 94, 0),
    ('cuirass', 15, 8, 9, 110, 0),
    ('face', 9, 9, 8, 158, 0),
    ('marble', 5, 11, 5, 192, 0),
    ('wrap', 2, 14, 2, 212, 0),
    ('ash', 4, 10, 4, 220, 0),
    ('marble', 5, 9, 5, 236, 0),
    ('plate', 7, 6, 8, 0, 21),
    ('ash', 6, 4, 9, 30, 21),
    ('locks', 2, 7, 6, 60, 21),
    ('plate', 6, 6, 7, 76, 21),
    ('belt', 14, 3, 9, 102, 21),
    ('gold', 14, 2, 10, 148, 21),
    ('wine', 6, 11, 1, 196, 21),
    ('gold', 8, 2, 9, 210, 21),
    ('plate', 5, 6, 5, 0, 35),
    ('trim', 7, 1, 10, 20, 35),
    ('ash', 6, 3, 6, 54, 35),
    ('fist', 5, 4, 5, 78, 35),
    ('gold', 7, 1, 8, 98, 35),
    ('marble', 8, 2, 7, 128, 35),
    ('sun', 5, 5, 4, 158, 35),
    ('gold', 6, 2, 6, 176, 35),
    ('plate', 6, 2, 6, 200, 35),
    ('plate', 6, 5, 3, 224, 35),
    ('sun', 1, 4, 4, 242, 35),
    ('sun', 6, 6, 2, 0, 46),
    ('beard', 7, 4, 3, 16, 46),
    ('sun', 4, 3, 4, 36, 46),
    ('trim', 12, 4, 3, 52, 46),
    ('ash', 2, 2, 3, 82, 46),
    ('beard', 5, 3, 2, 92, 46),
    ('gold', 2, 3, 2, 106, 46),
    ('gold', 14, 2, 3, 114, 46),
    ('nose', 2, 3, 2, 148, 46),
    ('sun', 4, 4, 1, 156, 46),
    ('beard', 3, 2, 2, 166, 46),
    ('blade', 2, 2, 2, 176, 46),
    ('blade', 4, 2, 2, 184, 46),
    ('brow', 4, 1, 2, 196, 46),
    ('gold', 2, 2, 1, 208, 46),
    ('gold', 4, 2, 1, 214, 46),
]

rng = Random(621)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)


def palette(s):
    return [bytes.fromhex(c) for c in s.split()]


stone = palette("373437 544e4c 746f6a 918b80 b3ab99 d1c8b0")
gold = palette("431c1a 722d20 a34b26 d67a32 f4b850 ffe69a")
red = palette("21181c 351e20 522324 762d24 a1462b d47b43")
steel = palette("22262b 373d42 52585b 767b78 a7aca4 e1dfcb")
for mat, w, h, d, u, v in ISLANDS:
    for side, (dx, dy, width, height) in enumerate([
            (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
            (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]):
        crack = rng.randrange(width)
        for y in range(height):
            crack += rng.choice([-1, 0, 1])
            for x in range(width):
                X, Y = u+dx+x, v+dy+y
                a, b = min(x, width-1-x), min(y, height-1-y)
                edge = min(a, b) == 0
                noise = rng.choice([-1, 0, 0, 0, 0, 1])
                pal, tone, lit = stone, 3, False
                if mat in ('ash', 'locks', 'beard', 'fist'):
                    tone = 2 - (x % 3 == 0) + (y == 0)
                if mat in ('plate', 'cuirass'):
                    pal, tone = steel, 2 + (y == 0 or x == 0) - (y == height-1)
                    if y == 1 or (a == 1 and b > 1):
                        pal, tone = gold, 3
                if mat in ('gold', 'belt', 'trim', 'wrap'):
                    pal, tone = gold, (4 if y == 0 else 2 if y == height-1 else 3)
                    if mat == 'wrap' or (mat != 'gold' and b and x % 4):
                        pal, tone = red, 2 + (y % 2)
                if mat == 'wine':
                    pal, tone = red, 2 + (x % 4 < 2)
                    if a == 0 or (side in (3, 5) and abs(2*x-width+1) == abs(y-6)):
                        pal, tone = gold, 3
                if mat == 'sun':
                    radius = abs(2*x-width+1)+abs(2*y-height+1)
                    pal, tone = gold, 4 if radius <= width else 1
                    if radius <= 2:
                        tone, lit = 5, True
                    elif radius < width:
                        pal, tone = red, 3
                if mat == 'blade':
                    pal, tone = steel, 5 if not a else 1 if a == 2 else 3
                    if a == 2 and (y < 4 or y in (5, 8, 12)):
                        pal, tone, lit = gold, 4, y < 3
                if mat in ('marble', 'face', 'ash', 'cuirass') and x == crack and height >= 7:
                    pal, tone, lit = gold, 4, y % 4 == 1
                if mat == 'face' and side >= 2:
                    if y in (1, 2):
                        pal, tone, noise, lit = stone, 5, 0, False
                    if side == 3 and y in (4, 5):
                        pal, tone, lit = stone, 0, False
                        if a in (1, 2) and y == 4:
                            pal, tone, lit = gold, 5, True
                if mat == 'brow':
                    tone = 4
                color = tuple(pal[max(0, min(5, tone + (0 if lit else noise)))])
                skin.putpixel((X, Y), color)
                if lit:
                    glow.putpixel((X, Y), color)

folder = Path("src/main/resources/assets/darktorch/textures/entity/tiferet")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "disputer_elder.png")
glow.save(folder / "disputer_elder_glow.png")
