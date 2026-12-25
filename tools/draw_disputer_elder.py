"""Paint the Elder, using independent UV islands for each carving."""
from pathlib import Path
from PIL import Image
from random import Random

# Material, dimensions and UV origin. Matching carvings share stone.
ISLANDS = [
    ('ash', 12, 14, 7, 0, 0),
    ('ash', 6, 11, 6, 38, 0),
    ('blade', 6, 15, 2, 62, 0),  # the first, shorter blade, on no model now
    ('cuirass', 15, 8, 9, 78, 0),
    ('face', 9, 9, 8, 126, 0),
    ('marble', 5, 11, 5, 160, 0),
    ('wrap', 2, 14, 2, 180, 0),
    ('ash', 4, 10, 4, 188, 0),
    ('marble', 5, 9, 5, 204, 0),
    ('plate', 7, 6, 8, 224, 0),
    ('ash', 6, 4, 9, 0, 21),
    ('locks', 2, 7, 6, 30, 21),
    ('plate', 6, 6, 7, 46, 21),
    ('belt', 14, 3, 9, 72, 21),
    ('edge', 14, 2, 10, 118, 21),
    ('wine', 6, 11, 1, 166, 21),
    ('edge', 7, 1, 10, 180, 21),
    ('plate', 5, 6, 5, 214, 21),
    ('rim', 8, 2, 9, 0, 34),
    ('locks', 8, 8, 2, 34, 34),
    ('ash', 6, 3, 6, 54, 34),
    ('edge', 7, 1, 8, 78, 34),
    ('fist', 5, 4, 5, 108, 34),
    ('sun', 5, 5, 4, 128, 34),
    ('border', 14, 6, 2, 146, 34),
    ('edge', 6, 2, 6, 178, 34),
    ('hair', 7, 2, 6, 202, 34),
    ('plate', 6, 2, 6, 228, 34),
    ('plate', 6, 5, 3, 0, 45),
    ('seal', 1, 4, 4, 18, 45),
    ('sun', 6, 6, 2, 28, 45),
    ('velvet', 14, 6, 2, 44, 45),
    ('beard', 7, 4, 3, 76, 45),
    ('hair', 5, 2, 5, 96, 45),
    ('pleat', 2, 6, 1, 116, 45),
    ('sun', 4, 3, 4, 122, 45),
    ('ash', 2, 2, 3, 138, 45),
    ('beard', 5, 3, 2, 148, 45),
    ('gold', 2, 3, 2, 162, 45),
    ('gold', 14, 2, 3, 170, 45),
    ('nose', 2, 3, 2, 204, 45),
    ('seal', 4, 4, 1, 212, 45),
    ('beard', 3, 2, 2, 222, 45),
    ('blade', 2, 2, 2, 232, 45),
    ('blade', 4, 2, 2, 240, 45),
    ('hair', 2, 2, 2, 0, 53),
    ('brow', 4, 1, 2, 8, 53),
    ('edge', 2, 2, 1, 20, 53),
    ('edge', 4, 2, 1, 26, 53),
    ('blade', 6, 24, 2, 0, 60),
]

rng = Random(621)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)


def palette(s):
    return [bytes.fromhex(c) for c in s.split()]


stone = palette("373437 544e4c 666462 84817c a39f96 ded7bf")
gold = palette("431c1a 722d20 a34b26 d67a32 f4b850 ffe69a")
red = palette("21181c 351e20 522324 762d24 a1462b d47b43")
steel = palette("22262b 373d42 52585b 767b78 a7aca4 e1dfcb")
for mat, w, h, d, u, v in ISLANDS:
    for side, (dx, dy, width, height) in enumerate([
            (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
            (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]):
        for y in range(height):
            for x in range(width):
                X, Y = u+dx+x, v+dy+y
                a, b = min(x, width-1-x), min(y, height-1-y)
                noise = rng.choice([-1, 0, 0, 0, 0, 0, 0, 1])
                pal, tone, lit = stone, 3, False
                if mat in ('ash', 'locks', 'beard', 'fist', 'hair'):
                    tone = 2 - (x % 3 == 0 and mat in ('hair', 'locks', 'beard'))
                    if y == 0 and mat == 'beard':
                        tone += 1
                if mat in ('plate', 'cuirass', 'marble'):
                    tone = 3 + (y == 0) - (y == height-1)
                if mat in ('edge', 'seal', 'belt', 'rim'):
                    tone = 2 if y == 0 else 1
                    if mat == 'rim' and y == 0:
                        pal, tone = gold, 3
                    if mat == 'seal' and b and a:
                        tone = 3
                # A single seam down the breast, through the waist and belt.
                if side == 3:
                    if mat == 'cuirass' or (mat == 'ash' and w == 12) or mat == 'belt':
                        seam = (12, 12, 11, 10, 10, 11, 10, 10) if mat == 'cuirass' else (
                            (9, 8, 8) if mat == 'belt' else (9,)*8 + (8, 8, 7, 7, 7, 6))
                        if x == seam[y]:
                            pal, tone, lit = gold, 4, y in (3, 8)
                    if mat == 'plate' and w == 7 and x == (1, 2, 2, 3, 3, 4)[y]:
                        pal, tone = gold, 4
                if mat in ('gold', 'wrap'):
                    pal, tone = gold, (4 if y == 0 else 2 if y == height-1 else 3)
                    if mat == 'wrap':
                        pal, tone = red, 2 + (y % 2)
                if mat in ('wine', 'velvet', 'border', 'pleat'):
                    pal, tone = red, 2 + (mat == 'pleat') - (a in (0, 4))
                    if mat == 'border' and y == 4:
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
                    if a == 2 and (y < 4 or y in (5, 8, 12, 17)):
                        pal, tone, lit = gold, 4, y < 3
                if mat == 'face' and side >= 2:
                    if y == 0:
                        tone = 2
                    # Three points of the missing coronet left in unweathered stone.
                    if y == 2 or (y == 1 and a in (1, 3, 4)) or (y == 0 and a == 4):
                        tone, noise = 5, 0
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
