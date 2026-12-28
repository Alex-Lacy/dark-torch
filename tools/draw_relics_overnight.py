"""First drafts, drawn by Claude, of three relics built on 28 December: the Reading-Glass, the Wheel-mite and the Moon, a fragment; and Followed Steps.
NEEDS ASTRA REVIEW (art/needs-astra-review.md). Run with Python and Pillow from the repository's root."""

import math
import random
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/item/relic')
BRASS = '3f2812 6d471f 9c6a30 c99349 edc27e'
GREY = '2e2e33 4a4a52 6c6c75 92929a b8b8bf dcdce0'


def ring(palette, cx, cy, inside, outside):
    """A ring lit from the top left."""
    colours, cells = palette.split(), {}
    for x in range(16):
        for y in range(16):
            dx, dy = x - cx, y - cy
            r = math.hypot(dx, dy)
            if inside <= r <= outside:
                light = -(dx + dy) / (max(r, .01) * 1.42) * (1 if r > (inside + outside) / 2 else -.6)
                cells[x, y] = colours[max(0, min(len(colours) - 1, round((light + 1) / 2 * (len(colours) - 1))))]
    return cells


def save(name, cells, dark):
    im = Image.new('RGBA', (16, 16))
    cells = {k: v for k, v in cells.items() if 0 <= k[0] < 16 and 0 <= k[1] < 16}
    for (x, y) in cells:
        for at in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if at not in cells and 0 <= at[0] < 16 and 0 <= at[1] < 16:
                im.putpixel(at, (*bytes.fromhex(dark), 255))
    for at, c in cells.items():
        im.putpixel(at, (*bytes.fromhex(c), 255))
    im.save(OUT / (name + '.png'))


def reading_glass():
    """A round reading lens in a brass rim, on a short dark handle down to the right. The glass catches the light top left."""
    cells = {}
    for i in range(5):
        x, y = 10 + i, 10 + i
        cells[x, y], cells[x + 1, y] = '5a3a22', '3a2414'
        if i == 0:
            cells[x, y] = cells[x + 1, y] = '9c6a30'
    for x in range(16):
        for y in range(16):
            r = math.hypot(x - 6.5, y - 6.5)
            if r < 3.7:
                # Pale glass, a little darker to the bottom right, with what is behind it large.
                t = (x + y - 13) / 8
                cells[x, y] = 'd9eef2' if t < -.4 else 'b7d9e2' if t < .3 else '93bfcc'
    cells |= ring(BRASS, 6.5, 6.5, 3.7, 5.3)
    cells |= {(5, 4): 'ffffff', (4, 5): 'ffffff', (5, 5): 'f2fbfc', (8, 8): 'c4e2ea'}
    save('reading_glass', cells, '24160a')


def wheel_mite():
    """A tiny brass mite whose legs clasp round into a ring: the ring below, the mite curled on top of it, its head to the left."""
    cells = ring('5a3a12 a86f1f e0a93a ffe28c fff4c0', 8, 10, 3.1, 4.6)
    body = {}
    for x in range(4, 13):
        for y in range(2, 7):
            if ((x - 8.2) / 4.2) ** 2 + ((y - 4.2) / 2.1) ** 2 <= 1:
                t = (x - 8) / 5 + (y - 4) / 3
                body[x, y] = 'b07a3a' if t < -.6 else '8a5a26' if t < .1 else '6a421a' if t < .6 else '4a2c10'
    cells |= body
    # Segments across its back, two eyes, and the legs running down round the ring.
    cells |= {(7, 3): '3a2210', (7, 4): '3a2210', (7, 5): '3a2210', (10, 3): '3a2210', (10, 4): '3a2210', (10, 5): '3a2210'}
    cells |= {(4, 4): 'ff5a2a', (5, 3): 'ffe28c', (6, 2): 'ffe28c'}
    # Legs: dark bronze hooks down over the gold, clasping it.
    cells |= {(4, 7): '4a2c10', (3, 8): '4a2c10', (6, 7): '4a2c10', (5, 8): '4a2c10', (10, 7): '4a2c10', (11, 8): '4a2c10', (12, 7): '4a2c10', (13, 8): '4a2c10'}
    save('wheel_mite', cells, '24160a')


def moon_fragment():
    """A fist of pale grey rock, cratered on its face and broken clean on the right, where a faint cold light shows."""
    rnd = random.Random(7)
    colours = GREY.split()
    corners = [(2, 6), (4, 3), (8, 2), (11, 3), (12.4, 5), (11.6, 8), (13.2, 10.5), (11, 13.4), (6, 14), (3, 12.4), (1.6, 9)]

    def inside(x, y):
        hit = False
        for (x0, y0), (x1, y1) in zip(corners, corners[1:] + corners[:1]):
            if (y0 > y) != (y1 > y) and x < (x1 - x0) * (y - y0) / (y1 - y0) + x0:
                hit = not hit
        return hit

    cells = {}
    for x in range(16):
        for y in range(16):
            if inside(x + .5, y + .5):
                t = .62 - (x + y - 14) / 22 + rnd.uniform(-.08, .08)
                cells[x, y] = colours[max(1, min(5, round(t * 5)))]
    # Craters: a dark bowl with a lit lower rim.
    for cx, cy, r in ((5.5, 6.5, 1.6), (8.5, 10.5, 1.2), (4.5, 10.5, .9), (9, 5, .8)):
        for x in range(16):
            for y in range(16):
                d = math.hypot(x - cx, y - cy)
                if (x, y) in cells and d <= r:
                    cells[x, y] = colours[1] if y <= cy else colours[2]
                elif (x, y) in cells and d <= r + 1 and y > cy and x > cx - 1:
                    cells[x, y] = colours[5]
    # The broken face: clean, pale, with a cold light in it.
    for x, y in [(11, 4), (12, 5), (11, 5), (11, 6), (12, 6), (11, 7), (10, 8), (11, 8), (12, 9), (11, 9), (12, 10), (11, 10), (12, 11), (11, 11), (10, 12)]:
        if (x, y) in cells:
            cells[x, y] = 'e8f2ff' if (x + y) % 3 else 'c7dcf4'
    cells |= {(12, 8): 'ffffff', (12, 7): 'f4f9ff'}
    save('moon_fragment', cells, '18181c')


def followed_steps():
    """Two pairs of footprints in pale ash going up the tile: a small pair on the left, and beside it a larger pair, fainter."""
    cells = {}
    ash, shade, faint, faint_shade = 'e6e2d6', 'b9b4a6', 'cfcabd', 'a09b8e'

    def sole(cx, cy, length, width, light, dark):
        for x in range(16):
            for y in range(16):
                dx, dy = (x - cx) / width, (y - cy) / length
                # a narrow oval, wider at the ball of the foot (top) than the heel
                if dx * dx * (1.25 if dy > 0 else 1) + dy * dy <= 1 and not (-.15 < dy < .05):
                    cells[x, y] = dark if dx > .35 or dy > .7 else light

    sole(2.5, 11, 2.6, 1.2, ash, shade)
    sole(4.5, 5, 2.6, 1.2, ash, shade)
    sole(9.5, 10.5, 3.4, 1.6, faint, faint_shade)
    sole(12.5, 4, 3.4, 1.6, faint, faint_shade)
    save('followed_steps', cells, '4a463e')


if __name__ == '__main__':
    reading_glass()
    wheel_mite()
    # moon_fragment() is Astra's now (PR 271): don't draw over it.
    followed_steps()
