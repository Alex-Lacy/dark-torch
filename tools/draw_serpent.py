"""Draw the hide of the Chained King's serpents: scales, the plates under them with fire between, and the skin of their jaws. Run with Python and Pillow."""

import math
import random
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/block/fight')
OUT.mkdir(parents=True, exist_ok=True)
hexes = lambda s: [tuple(bytes.fromhex(h)) for h in s.split()]
BLACK = hexes('0c0a0c 181418 261f23 382d30 4e3f40 685451 867066 a89080')
FIRE = hexes('5a0e06 b22a0a f06816 ffb84a ffecA8'.lower())


def save(name, cells):
    im = Image.new('RGB', (16, 16))
    for (x, y), c in cells.items():
        im.putpixel((x, y), tuple(c))
    im.save(OUT / f'{name}.png')


def scales(name, base, seed, wide=8, high=4, ridge=False):
    """Big pointed scales, each lit along its upper edge, bright at the keel and black where it lies over the next."""
    r, cells = random.Random(seed), {}
    tone = {(i, j): r.uniform(-.7, .7) for i in range(16 // wide + 1) for j in range(16 // high)}
    for y in range(16):
        for x in range(16):
            best = None
            # The row above lies over this one, down to its points.
            for j in (y // high, y // high - 1):
                u = (x + (j % 2) * wide // 2) % 16
                i, dx, dy = u // wide, u % wide - (wide - 1) / 2, y - j * high
                if dy < high + 1.6 - abs(dx) * 1.1:
                    best = (i % (16 // wide), j % (16 // high), dx, dy)
            if best is None:
                cells[x, y] = BLACK[0]
                continue
            i, j, dx, dy = best
            k = base + tone[i, j] + (1.3 if dy <= 0 else 0) + (1.1 if abs(dx) < 1 else 0) - .35 * dy - (1.5 if dy > high + .4 - abs(dx) * 1.1 else 0) + r.uniform(-.25, .25)
            if ridge and abs(x - 7.5) < 2: k += 1.6
            cells[x, y] = BLACK[max(0, min(7, round(k)))]
    save(name, cells)


def belly():
    """Broad plates across, and what's in it showing between them."""
    r, cells = random.Random(3), {}
    for y in range(16):
        for x in range(16):
            d = (y + round(math.cos((x - 7.5) / 5) * 2)) % 8
            k = 4.6 - .55 * d + r.uniform(-.3, .3) - abs(x - 7.5) * .16
            cells[x, y] = FIRE[max(0, min(4, round(3.6 - abs(x - 7.5) * .3 + r.uniform(-.6, .6))))] if d in (6, 7) else BLACK[max(1, min(7, round(k)))]
    save('serpent_belly', cells)


def gum():
    r, cells, red = random.Random(4), {}, hexes('2a0608 4a0c0e 701616 98261e')
    for y in range(16):
        for x in range(16):
            cells[x, y] = red[max(0, min(3, round(1.6 + math.sin(y * .8 + math.sin(x * .7)) + r.uniform(-.4, .4))))]
    save('serpent_gum', cells)


scales('serpent_scale', 3.1, 1)
scales('serpent_back', 2.0, 2)
scales('serpent_head', 3.6, 5, wide=4, high=4)
belly()
gum()
