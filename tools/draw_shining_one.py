"""Draw the shared emissive atlas and the ten-block diffraction sprite."""
from math import hypot
from pathlib import Path

from PIL import Image, ImageDraw

DEST = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
DEST.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (64, 64))
draw = ImageDraw.Draw(skin)
WHITE = "#ffffff"
GOLD = "#ffda83"

# The three planes share a cutout. Leave the thin side walls clear.
for x in range(-8, 9):
    for y in range(-8, 9):
        a, b = sorted((abs(x), abs(y)))
        if a <= (4, 3, 3, 3, 1, 0, 0, 0, 0)[b] or (a == b <= 6) or (a == 3 and b == 4):
            color = WHITE if b < 5 else "#fff4ca"
            if b <= 1:
                color = "#000000"
            for center in (9, 27):
                skin.putpixel((center + x, 9 + y), tuple(bytes.fromhex(color[1:])) + (255,))
draw.rectangle((40, 0, 55, 7), "#000000")
draw.rectangle((40, 10, 55, 11), GOLD)
for x in (42, 43, 51, 52):
    draw.point((x, 11), WHITE)


def beam(u, v, width, length, start, end):
    """Step through four bands along the shaft, including both end caps."""
    for row in range(length + width):
        t = max(0, row - width) * 4 // length
        color = tuple((a * (3 - t) + b * t) // 3 for a, b in zip(start, end))
        draw.line((u, v + row, u + 4 * width - 1, v + row), color)


white = (255, 255, 255)
cream = (255, 248, 205)
gold = (255, 215, 125)
# UV rows run from the point back towards the white center.
# UV rows run from the point back towards the white center.
beam(0, 20, 2, 5, white, white)
beam(8, 20, 2, 10, cream, white)
beam(16, 20, 2, 10, gold, cream)
beam(24, 20, 2, 10, (255, 237, 176), gold)
beam(32, 20, 2, 10, (117, 190, 255), (255, 249, 214))
beam(40, 20, 2, 10, (255, 236, 165), cream)
for suffix in ("", "_glow"):
    skin.save(DEST / f"shining_one{suffix}.png")

halo = Image.new("RGBA", (128, 128))
levels = [0, 8, 17, 32, 56, 87, 132, 200]
for y in range(128):
    for x in range(128):
        a, b = sorted((abs(x - 63.5), abs(y - 63.5)))
        r = hypot(a, b)
        distance = min(a, (b - a) / 2 ** 0.5)
        disc = sum(r < limit for limit in (44, 34, 25, 18, 12, 8, 5))
        ray = max(0, int(8 - r / 10 - max(0, distance - 0.5) * (1 + r / 16)))
        level = max(disc, ray)
        halo.putpixel((x, y), (255, 210 + 6 * level, 110 + 19 * level, levels[level]))
halo.save(DEST / "shining_one_halo.png")
