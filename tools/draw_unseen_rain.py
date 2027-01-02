"""The rain on the skeleton nobody sees, in four frames. A first draft, for Astra to redraw. Run from the repository root."""
import random
from PIL import Image

OUT = "src/main/resources/assets/darktorch/textures/entity/chesed/rain_skeleton_%d.png"
# Left, top, wide, high, how much of it is wet, and whether drops run down it.
TOPS = [(8, 0, 8, 8, 0.85), (20, 16, 8, 4, 0.8), (42, 16, 2, 2, 1)]
SIDES = [(0, 8, 32, 8, 13), (16, 20, 24, 12, 13), (40, 18, 8, 12, 5)]
for n in range(4):
    r, im = random.Random(40 + n), Image.new("RGBA", (64, 32))
    for x0, y0, w, h, wet in TOPS:
        for x in range(w):
            for y in range(h):
                if r.random() < wet:
                    im.putpixel((x0 + x, y0 + y), (*r.choice([(163, 197, 221), (216, 246, 255), (120, 154, 187)]), r.choice([150, 200, 235])))
    drops = random.Random(9)
    for x0, y0, w, h, many in SIDES:
        for _ in range(many):
            x, y, tall = drops.randrange(w), drops.randrange(h), drops.choice([1, 2, 2, 3])
            for k in range(tall):
                at = (y + n * h // 4 + k) % h
                im.putpixel((x0 + x, y0 + at), (*((216, 246, 255) if k == tall - 1 else (140, 176, 204)), 230 if k == tall - 1 else 130))
        # A broken line round the top, where it runs over the edge.
        for x in range(w):
            for y, odds in ((0, 0.75), (1, 0.35)):
                if r.random() < odds:
                    im.putpixel((x0 + x, y0 + y), (190, 220, 238, 200 - y * 60))
    im.save(OUT % n)
