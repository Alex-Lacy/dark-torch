"""Paints what the Soot Jar makes (client/relic/SootShapes.java): three sheets of wings, wall, arm and hand, the same but for their edges, which are shown in
turn so that they never keep still, and four ragged flakes for its particle. Run from the repository root: python3 tools/draw_soot.py
"""
import json
import math
import random
from pathlib import Path

from PIL import Image

ASSETS = Path('src/main/resources/assets/darktorch')
SOOT = [tuple(bytes.fromhex(c)) for c in '060508 0c0a0e 131016 1c1820 29232e'.split()]


class Noise:
    """Smooth noise between 0 and 1, that keeps its shape from one frame to the next but drifts."""

    def __init__(self, seed):
        r = random.Random(seed)
        self.grid = [[r.random() for _ in range(64)] for _ in range(64)]

    def at(self, x, y):
        i, j = math.floor(x), math.floor(y)
        u, v = x - i, y - j
        u, v = u * u * (3 - 2 * u), v * v * (3 - 2 * v)
        g = lambda a, b: self.grid[b % 64][a % 64]
        return (g(i, j) * (1 - u) + g(i + 1, j) * u) * (1 - v) + (g(i, j + 1) * (1 - u) + g(i + 1, j + 1) * u) * v


N, GRAIN = Noise(71), Noise(72)


def shade(x, y, light=0.0):
    k = GRAIN.at(x * 0.35, y * 0.22) * 3.4 + GRAIN.at(x * 0.9 + 9, y * 0.9) * 1.2 - 0.6 + light
    return (*SOOT[max(0, min(4, int(k)))], 255)


def both(im, at, w, h, paint):
    """A flat piece: its front, and its back the other way round."""
    for y in range(h):
        for x in range(w):
            c = paint(x, y)
            if c:
                im.putpixel((at[0] + x, at[1] + y), c)
                im.putpixel((at[0] + 2 * w - 1 - x, at[1] + y), c)


def feather(x, seed):
    """How much longer or shorter than its fellows the feather at x is, and how near x is to the gap beside it: feathers are four across."""
    return random.Random(seed + x // 4).random() * 4 - 2, (0, 0, 1.4, 5)[x % 4]


for frame in range(3):
    im = Image.new('RGBA', (128, 128))
    # The wall, 55 across and 48 high: solid in the middle, eaten away at the edges, thin in places all over, and running upward.
    for i in range(5):
        def wall(x, y, i=i):
            gx = i * 11 + x
            edge = min(gx, 54 - gx) / 5 + 0.25, min(y + 3, 60 - y) / 9
            solid = min(1, edge[0]) * min(1, edge[1])
            n = N.at(gx * 0.23, y * 0.13 + frame * 0.33) * 0.7 + N.at(gx * 0.6 + 20, y * 0.4 + frame * 0.9) * 0.3
            return shade(gx, y + frame * 2, 1.2 if n < 1.02 - solid * 0.68 + 0.05 and solid > 0.5 else 0) if n > 0.95 - solid * 0.68 else None
        both(im, (i * 22, 0), 11, 48, wall)
    # The wings: the near half, then the far one. Each is a bone along the top with feathers of soot hanging from it.
    def wing(x, y, bone, low, seed):
        more, gap = feather(x, seed)
        low += more - gap + N.at(x * 0.7 + seed, frame * 1.7) * 2.4
        if not bone <= y <= low:
            return None
        return shade(x + seed, y, 1.6 if y < bone + 1.6 else -1 if x % 4 == 3 else 0.9 if x % 4 == 0 else 0)
    def near(x, y):
        x = 15 - x      # Drawn from the shoulder out; the sheet has the shoulder on the right.
        return wing(x, y, 7 - x * 0.42, 14 + x * 0.55, 40)
    def far(x, y):
        x = 19 - x
        return wing(x, y, 0.6 + (x / 19) ** 2 * 9, 24 + 4 * math.sin(x / 19 * 3.1) - max(0, x - 9) ** 1.7 * 0.24, 80)
    both(im, (0, 50), 16, 24, near)
    both(im, (36, 50), 20, 28, far)
    # The arm, the palm and the fingers: whole boxes, a pixel missing here and there.
    for x0, y0, w, h in ((80, 50, 20, 10), (80, 62, 30, 10), (80, 74, 16, 8), (98, 74, 14, 7)):
        for y in range(h):
            for x in range(w):
                if N.at(x * 0.8 + x0, y * 0.8 + frame * 1.3) > 0.2:
                    im.putpixel((x0 + x, y0 + y), shade(x + x0, y + y0 + frame, 0.3))
    # What drips from the arm: a strip seen from either side.
    for y in range(6):
        for x in range(14):
            if y < N.at(x * 0.9 + frame * 1.9, 3) * 8 - 1:
                im.putpixel((x, 111 + y), shade(x, y))
    im.save(ASSETS / f'textures/entity/relic/soot_shapes_{frame}.png')

(ASSETS / 'textures/particle').mkdir(parents=True, exist_ok=True)
for n in range(4):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5) / 8
            if N.at(x * 0.33 + n * 13, y * 0.33 + n * 7) * 0.75 + N.at(x * 0.8 + n * 5, y * 0.8) * 0.25 > d * 1.05 - 0.12:
                im.putpixel((x, y), shade(x + n * 16, y, 0.4 if y < 6 else -0.4))
    im.save(ASSETS / f'textures/particle/soot_{n}.png')
(ASSETS / 'particles/soot.json').write_text(json.dumps({'textures': [f'darktorch:soot_{n}' for n in range(4)]}, indent=1) + '\n')
