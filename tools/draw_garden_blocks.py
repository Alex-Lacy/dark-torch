"""Draw Netzach's wine, its vines, Hod's scrolls and the two Fruits on their Trees. Run with Python and Pillow."""

import math
import random
import shutil
from pathlib import Path

from PIL import Image

TEX = Path('src/main/resources/assets/darktorch/textures')
OUT = TEX / 'block/abyss'


def hexes(s):
    return [tuple(bytes.fromhex(h)) for h in s.split()]


def save(name, cells, back=(0, 0, 0, 0)):
    im = Image.new('RGBA', (16, 16), back)
    for (x, y), c in cells.items():
        im.putpixel((x % 16, y % 16), (*c, 255))
    im.save(OUT / f'{name}.png')


def balls(cells, spots, ramps, seed):
    """Round things lying over one another, each lit from the top left. Later ones lie on top."""
    r = random.Random(seed)
    for x0, y0, size in spots:
        ramp = r.choice(ramps)
        for dx in range(-size, size + 1):
            for dy in range(-size, size + 1):
                d = math.hypot(dx, dy)
                if d <= size + .35:
                    t = len(ramp) - 2 - (dx + dy + size) * (len(ramp) - 1) / (3.4 * size) + .4
                    cells[(x0 + dx) % 16, (y0 + dy) % 16] = ramp[0] if d > size - .3 and dx + dy > 0 else ramp[max(0, min(len(ramp) - 2, round(t)))]
        cells[(x0 - 1) % 16, (y0 - 1) % 16] = ramp[-1]


def grape_heap():
    purple, red, dusty = hexes('1e0a26 3d1a4c 5c2b70 7f4596 c69adc'), hexes('260818 4e1634 74274e 983e6c dca0c0'), hexes('1a1230 33265a 4d3c7e 6c5aa2 b8acdc')
    r, cells = random.Random(4), {(x, y): (22, 8, 26) for x in range(16) for y in range(16)}
    spots = [(round(x * 16 / 3 + (y % 2) * 2.7) + r.randint(0, 1), y * 4 + 1, 2) for y in range(4) for x in range(3)]
    balls(cells, spots, [purple, purple, purple, red, dusty], 2)
    for x, y in ((3, 4), (4, 3), (5, 3), (11, 12), (12, 11), (12, 10)):
        cells[x, y] = (94, 116, 52) if x % 2 else (64, 82, 36)
    save('grape_heap', cells)


def liquid(name, ramp, froth, floats, seed):
    """Seen from above: a still, dark liquid with a slow light on it, and what floats there."""
    r, cells = random.Random(seed), {}
    for x in range(16):
        for y in range(16):
            a = math.sin((x + 2 * math.sin(y * math.tau / 16)) * math.tau / 16 + y * math.tau / 8) + .6 * math.sin(y * math.tau / 16 * 3 + x * math.tau / 16)
            cells[x, y] = ramp[max(0, min(len(ramp) - 1, round(1.4 + a * .9)))]
    for x, y, w in floats:
        for i in range(w):
            cells[(x + i) % 16, y % 16] = froth[min(len(froth) - 1, i * len(froth) // w)]
            if w > 2 and 0 < i < w - 1:
                cells[(x + i) % 16, (y + 1) % 16] = froth[0]
    save(name, cells)


def vine_mat():
    """Dead vines woven flat, over and under, with a dry leaf caught here and there."""
    bark, moss = hexes('17140f 2c261a 47402b 655c3e 877c56'), hexes('1a2014 2f3a22 4b5a34 6c7d4b 8fa066')
    cells = {(x, y): (14, 13, 10) for x in range(16) for y in range(16)}
    runs = [('h', 1, bark), ('v', 2, moss), ('h', 5, moss), ('v', 6, bark), ('h', 9, bark), ('v', 10, moss), ('h', 13, moss), ('v', 14, bark)]
    for n, (way, at, ramp) in enumerate(runs):
        for i in range(16):
            j = at + round(1.1 * math.sin(i * math.tau / 16 + n * 1.7))
            under = (i // 4 + n // 2) % 2 == (way == 'v')
            for k in range(3):
                p = (i, (j + k) % 16) if way == 'h' else ((j + k) % 16, i)
                if under and p in cells and cells[p] != (14, 13, 10):
                    continue
                cells[p] = ramp[(3, 2, 1)[k] + (1 if i % 5 == n % 5 and k == 0 else 0)]
    for x, y in ((4, 3), (12, 10)):
        for (dx, dy), c in {(0, 0): 'b08a4a', (1, 0): 'c8a45c', (2, 0): '8a6632', (1, 1): 'a07a3c', (0, 1): '8a6632', (1, -1): 'd8b870', (3, 1): '6a4c26'}.items():
            cells[(x + dx) % 16, (y + dy) % 16] = tuple(bytes.fromhex(c))
    save('vine_mat', cells)


def scroll_niches():
    """Two clay niches to a block, each with rolled scrolls stacked in it, seen from their ends."""
    clay, paper = hexes('5a2418 8a3f2a b05a3c cf7c58'), hexes('6b5434 a58a5c d0b885 eedcb0')
    cells = {}
    for x in range(16):
        for y in range(16):
            u = x % 8
            cells[x, y] = clay[3 if y == 0 else 0] if y in (0, 15) else clay[2] if u == 0 else clay[1] if u == 7 else clay[2 if (x + y) % 5 else 1] if y == 1 and u in (1, 6) else (26, 14, 10)
    r = random.Random(3)
    for n in (0, 8):
        for x, y in (((1, 12), (4, 12), (2, 9), (4, 9), (3, 6)) if n == 0 else ((1, 12), (4, 12), (1, 9), (4, 9))):
            tie = r.random() < .5
            for (dx, dy), k in {(0, 0): 2, (1, 0): 3, (2, 0): 2, (0, 1): 2, (1, 1): 0, (2, 1): 1, (0, 2): 1, (1, 2): 1, (2, 2): 0}.items():
                cells[n + x + dx, y + dy] = paper[k]
            if tie:
                cells[n + x + 2, y + 1] = (150, 34, 34)
    save('scroll_niches', cells)


def staves(name, seed, band, stain):
    """Old laurelwood staves of different widths, each rounded and split a little, held by what goes round them."""
    wood, r, cells = hexes('3c3520 5e5538 7d7350 9a9068 b9ae84'), random.Random(seed), {}
    x0 = 0
    for w in (3, 4, 2, 4, 3):
        tone = r.choice((-.35, 0, .25))
        for i in range(w):
            for y in range(16):
                k = .7 if i == w - 1 else 3.1 if i == 0 else 2.2
                k += tone + (.5 if r.random() < .18 else 0) - (.9 if (y + x0 * 5) % 11 in (3, 4) and i == w // 2 else 0)
                c = wood[max(0, min(4, round(k)))]
                soak = stain(x0 + i, y) if i < w - 1 else 0
                cells[x0 + i, y] = tuple(round(a * (1 - soak) + b * soak) for a, b in zip(c, (86, 30, 58)))
        if r.random() < .6:
            for y in range(r.randrange(8), 16):
                if r.random() < .3: break
                cells[x0 + w - 2, y] = wood[0]
        x0 += w
    band(cells)
    save(name, cells)


def ropes(cells):
    rope = hexes('4a3620 7a5c34 a88650 d0b078')
    for y0 in (3, 11):
        for x in range(16):
            for i in range(3):
                cells[x, y0 + i] = rope[[2, 3, 1][i] if (x + i) % 4 < 2 else [1, 2, 0][i]]
            cells[x, y0 + 3] = hexes('2c2616')[0]


def hoops(cells):
    copper, green = hexes('3e2014 6e3d26 96583a c08058'), hexes('2f4a40 456e5e 5f8f7a')
    r = random.Random(4)
    for y0 in (2, 10):
        for x in range(16):
            old = x in ((5, 6, 7, 13) if y0 < 5 else (0, 1, 9))
            for i, k in enumerate((3, 2, 1)):
                cells[x, y0 + i] = green[min(2, k)] if old and i else copper[k]
            cells[x, y0 + 3] = hexes('2c2616')[0]
        for x in (2, 10):
            cells[x, y0 + 1], cells[x + 1, y0 + 2] = copper[3], copper[0]


grape_heap()
staves('wine_press', 8, ropes, lambda x, y: .35 if y > 13 else 0)
staves('wine_vat', 9, hoops, lambda x, y: max(0, .75 - .13 * (y - 6 - (x * 7) % 5)) if y > 6 + (x * 7) % 5 and (x * 5) % 3 else 0)
liquid('must_top', hexes('4a1636 5f2046 7a2f5a 96456f'), hexes('b06a8c d8a0b8 ecc8d4'), ((1, 2, 4), (9, 5, 5), (4, 9, 2), (13, 11, 3), (6, 13, 4), (0, 7, 1), (11, 0, 2)), 1)
liquid('wine_top', hexes('250511 380a1c 4e1028 6c1b38'), hexes('8a2c48 b0506a'), ((3, 3, 4), (10, 9, 3)), 2)
vine_mat()
scroll_niches()
for f in ('knowledge', 'life'):
    shutil.copy(TEX / f'item/relic/fruit_of_{f}.png', OUT / f'fruit_of_{f}.png')
