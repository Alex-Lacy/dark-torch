"""The yard children's plinth: STAND-IN art for trying out how they move, to be replaced by the artist's. Run from the repository root."""
import random
from pathlib import Path

from PIL import Image

RAMP = [tuple(bytes.fromhex(h)) for h in '5f5d59 74716b 88847d 9b968e aca79d bab5aa'.split()]
r = random.Random(5)
im = Image.new('RGBA', (16, 16))
low = [[r.uniform(-1, 1) for _ in range(6)] for _ in range(6)]
for y in range(16):
    for x in range(16):
        edge = 0.7 if x in (0, 9) or y in (0, 9) else 0
        im.putpixel((x, y), (*RAMP[max(0, min(5, round(2.7 + low[y // 3][x // 3] + edge + r.uniform(-0.7, 0.7))))], 255))
out = Path('src/main/resources/assets/darktorch/textures/block/garden_yard_plinth.png')
im.save(out)
