"""Draw the three soils anything grows in: Profane, Blasphemous and Good Ground. Run with Python and Pillow."""
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/block')


def rgb(s):
    return [tuple(bytes.fromhex(c)) for c in s.split()]


def noise(seed, cell):
    """Smooth from one lump to the next, and it tiles."""
    r = random.Random(seed)
    n = 16 // cell
    v = [[r.random() for _ in range(n)] for _ in range(n)]

    def at(x, y):
        i, j = x / cell, y / cell
        a, b = int(i) % n, int(j) % n
        u, w = i % 1, j % 1
        u, w = u * u * (3 - 2 * u), w * w * (3 - 2 * w)
        c, d = (a + 1) % n, (b + 1) % n
        return (v[b][a] * (1 - u) + v[b][c] * u) * (1 - w) + (v[d][a] * (1 - u) + v[d][c] * u) * w
    return at


def earth(ramp, seed, rough=1.0):
    """Clods: lit above and to the left of each, dark under it, with crumbs between."""
    big, small, r = noise(seed, 4), noise(seed + 1, 2), random.Random(seed + 2)
    height = [[big(x, y) * 1.6 + small(x, y) for x in range(16)] for y in range(16)]
    im = Image.new('RGB', (16, 16))
    for y in range(16):
        for x in range(16):
            slope = height[y][x] - height[(y - 1) % 16][(x - 1) % 16]
            t = 1.9 + slope * 2.6 * rough + (height[y][x] - 1.3) * .9 + r.uniform(-.45, .45)
            im.putpixel((x, y), ramp[max(0, min(len(ramp) - 1, round(t)))])
    return im


def cracks(im, seed, colours, lines):
    """Thin lines that wander across it and off the edge."""
    r = random.Random(seed)
    for x, y, a, n in lines:
        for k in range(n):
            im.putpixel((round(x) % 16, round(y) % 16), colours[min(len(colours) - 1, int(abs(k - n / 2) / n * 2 * len(colours)))])
            a += r.uniform(-.7, .7)
            x, y = x + math.cos(a), y + math.sin(a)
    return im


# Profane: dead black-brown, and ash in it. Nothing in it shines.
PROFANE = rgb('100c0a 1a1411 251d18 31271f 3e3228')
for part, seed in (('top', 11), ('side', 21)):
    im = earth(PROFANE, seed)
    r = random.Random(seed)
    for _ in range(13 if part == 'top' else 9):
        x, y = r.randrange(16), r.randrange(16)
        im.putpixel((x, y), r.choice(rgb('6a6662 86827c 565250')))
        if r.random() < .3: im.putpixel(((x + 1) % 16, y), rgb('4a4643')[0])
    im.save(OUT / f'profane_soil_{part}.png')

# Blasphemous: black and wet, and red coming up through the cracks.
BLACK = rgb('060407 0c090d 140f15 1e171f 2c232d')
SEEP = rgb('d0202a a0141e 6c0c14 3c080e')
im = cracks(earth(BLACK, 31), 5, SEEP, ((2, 3, .5, 11), (9, 1, 1.6, 9), (5, 12, -.3, 9)))
for x, y in ((3, 1), (12, 5), (7, 8), (1, 10), (13, 13)): im.putpixel((x, y), (92, 82, 100))          # Where it's wettest it catches what light there is.
im.save(OUT / 'blasphemous_soil_top.png')
im = cracks(earth(BLACK, 41), 9, SEEP[1:], ((3, 0, 1.5, 9), (11, 2, 1.7, 12)))
im.save(OUT / 'blasphemous_soil_side.png')

# Good Ground: deep and warm, with something already up, and gold in it.
GOOD = rgb('2c1a0f 432816 5c391f 774c2a 936338')
for part, seed in (('top', 51), ('side', 61)):
    im = earth(GOOD, seed)
    for x, y in ((4, 4), (11, 12)) if part == 'top' else ((5, 6), (12, 11)): im.putpixel((x, y), (242, 200, 96)); im.putpixel(((x + 1) % 16, y), (190, 138, 58))
    if part == 'top':
        for x, y in ((2, 9), (9, 3), (13, 8), (6, 13)):
            im.putpixel((x, y), (122, 178, 74)); im.putpixel((x, (y + 1) % 16), (70, 122, 48)); im.putpixel(((x + 1) % 16, (y + 1) % 16), (40, 28, 16))
        im.putpixel((9, 2), (156, 206, 96)); im.putpixel((3, 8), (156, 206, 96))
    im.save(OUT / f'good_ground_{part}.png')
