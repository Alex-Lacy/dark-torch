"""Draws the Swallower's hide for the hand he leaves lying in his tower: the colour of lead, creased, light where it's stretched. Tiles all ways."""
import math
import random
from pathlib import Path

from PIL import Image

KEYS = [tuple(bytes.fromhex(h)) for h in '292d33 40464e 59616a 747d85 929a9f b0b6b6'.split()]
LEAD = [tuple(round(a + (b - a) * k / 3) for a, b in zip(p, q)) for p, q in zip(KEYS, KEYS[1:]) for k in range(3)] + KEYS[-1:]
r = random.Random(7)
soft = [[r.uniform(-1, 1) for _ in range(4)] for _ in range(4)]


def noise(x, y):
    i, j, u, v = int(x // 4), int(y // 4), x % 4 / 4, y % 4 / 4
    at = lambda a, b: soft[b % 4][a % 4]
    return (at(i, j) * (1 - u) + at(i + 1, j) * u) * (1 - v) + (at(i, j + 1) * (1 - u) + at(i + 1, j + 1) * u) * v


im = Image.new('RGB', (16, 16))
for y in range(16):
    for x in range(16):
        crease = (y + round(1.4 * math.sin(x * math.pi / 8 + y // 8))) % 8
        t = 2.9 + .4 * noise(x, y) + r.uniform(-.12, .12) + {0: -1.1, 1: .6, 7: -.3}.get(crease, 0)
        im.putpixel((x, y), LEAD[max(0, min(len(LEAD) - 1, round(t * 3)))])
im.save(Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/block/fight/lead_hide.png')
