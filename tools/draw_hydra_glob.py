"""Paints what the Hydra spits: a gob of its own sap with thorns and seeds caught in it. Run from the repository: python3 tools/draw_hydra_glob.py"""
import math
from random import Random

from PIL import Image

SAP = ['2a2f12', '46511b', '6d7a26', '9aa338', 'c4c659', 'eee9a0']
SEED = ['2b160e', '6b3a20']

r = Random(12)
bumps = [(r.uniform(0.35, 0.9), k, r.random() * 6.28) for k in (2, 3, 5)]
im = Image.new('RGBA', (16, 16))


def put(x, y, c):
    im.putpixel((x, y), tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,))


for y in range(16):
    for x in range(16):
        dx, dy = x - 7.5, y - 7.5
        a, d = math.atan2(dy, dx), math.hypot(dx, dy)
        edge = 5.9 + sum(h * math.sin(k * a + p) for h, k, p in bumps)
        if d > edge:
            continue
        # Clear like resin: dark at the skin, and lit through on the side away from the light.
        v = 1.2 + 2.2 * (1 - d / edge) + 0.9 * (dx + dy) / 11 + r.choice([0, 0, 0, 0.6, -0.5])
        put(x, y, SAP[0] if edge - d < 0.9 else SAP[max(1, min(4, round(v)))])
for x, y in ((5, 5), (6, 4), (5, 6), (6, 5)):                      # the light on it
    put(x, y, SAP[5])
put(7, 4, SAP[4])
for x, y in ((9, 6), (6, 9), (10, 10)):                             # what it was eating when it spat
    put(x, y, SEED[0])
    put(x + 1, y, SEED[1])
for x, y in ((1, 12), (14, 3), (13, 13), (3, 1)):                   # flecks flying off
    put(x, y, SAP[2])
im.save('src/main/resources/assets/darktorch/textures/entity/netzach/hydra_glob.png')
