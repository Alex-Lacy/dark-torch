"""Draws the clouds that stand round the Ziz's spire: three banks of them, heaped up, lit from inside the storm and ragged at the foot."""
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/block/fight'
RAMP = [(30, 34, 44), (42, 48, 60), (58, 66, 80), (78, 88, 103), (102, 114, 129), (134, 147, 161), (170, 182, 193)]
W, H = 64, 64


def bank(seed):
    r = random.Random(seed)
    im = Image.new('RGBA', (W, H))
    # Lumps, the far ones first and the near ones lower down.
    lumps = []
    for row in range(5):
        for i in range(7):
            x = (i + .5 + r.uniform(-.4, .4)) * W / 7
            edge = 1 - abs(x / W - .5) * 1.7
            lumps.append((x, 12 + row * 10 + r.uniform(-3, 3) + (1 - edge) * 9, r.uniform(8.5, 13) * max(.55, edge), row))
    for x, y, size, row in lumps:
        for py in range(H):
            for px in range(W):
                dx, dy = (px + .5 - x) / size, (py + .5 - y) / (size * .82)
                d = dx * dx + dy * dy
                if d > 1: continue
                # Light comes down on it from the left; a dither of two between the tones.
                t = 3.4 + row * -.45 - dy * 2.1 - dx * .8 + (.35 if (px + py) % 2 else -.35) * (abs(d - .6) < .25)
                far = min(px, W - 1 - px, py) / 7
                a = 255 if far > 1 or (px * 7 + py * 5) % 11 < far * 11 else 0
                low = (H - 1 - py) / 16
                if low < 1 and (px * 5 + py * 3 + px * py) % 13 > low * 13: a = 0
                if a: im.putpixel((px, py), (*RAMP[max(0, min(6, round(t)))], 235))
    return im


for n in range(3): bank(40 + n).save(OUT / f'storm_{n}.png')
