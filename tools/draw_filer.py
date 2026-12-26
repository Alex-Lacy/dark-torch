"""Paint the Filer atlas. Each entry gives u, v, width, height, depth and material."""
from pathlib import Path
from random import Random

from PIL import Image

rng = Random(801)
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
boxes = [
    (0, 0, 6, 5, 5, 'clay'),
    (22, 0, 6, 4, 5, 'clay'),
    (44, 0, 4, 2, 4, 'kiln'),
    (0, 10, 6, 5, 1, 'slip'),
    (14, 10, 2, 4, 2, 'kiln'),
    (22, 10, 3, 2, 4, 'clay'),
    (36, 10, 2, 4, 2, 'kiln'),
    (44, 10, 3, 2, 4, 'clay'),
    (0, 16, 4, 2, 3, 'kiln'),
    (14, 16, 2, 3, 2, 'clay'),
    (22, 16, 3, 2, 3, 'clay'),
    (34, 16, 2, 3, 2, 'clay'),
    (42, 16, 3, 2, 3, 'clay'),
    (54, 16, 2, 2, 2, 'kiln'),
    (0, 21, 2, 2, 2, 'kiln'),
    (8, 21, 4, 2, 1, 'paper'),
    (18, 21, 1, 2, 1, 'clay'),
    (22, 21, 1, 2, 1, 'clay'),
    (26, 21, 1, 1, 1, 'wax'),
]

colors = {
    "clay": (166, 85, 57), "kiln": (110, 54, 41), "paper": (226, 195, 135),
    "slip": (240, 215, 164), "wax": (161, 48, 26),
}


def shade(rgb, amount):
    return tuple(max(0, min(255, c + amount)) for c in rgb)


for u, v, w, h, d, material in boxes:
    base = colors[material]
    for a, b, width, height in [
        (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
        (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
    ]:
        # Paired dark and light crescents from pressing wet clay.
        cx = rng.randrange(width)
        cy = rng.randrange(height)
        for y in range(height):
            for x in range(width):
                p = (u+a+x, v+b+y)
                value = rng.choice([-10, -5, 0, 0, 4, 9])
                value += 15 if y == 0 else -19 if y == height-1 else 0
                if x == 0 or x == width-1:
                    value -= rng.choice([0, 7, 16])
                if material in ("clay", "kiln"):
                    ring = int(((x-cx)**2 + 2*(y-cy)**2)**0.5)
                    value += {1: -19, 2: 14, 4: -11, 5: 8}.get(ring, 0)
                    if rng.random() < .045:
                        value -= 30
                skin.putpixel(p, shade(base, value))
    if material == "slip":
        for y, row in enumerate(["..o...", "......", ".X..X.", "......", "..--.."]):
            for x, mark in enumerate(row):
                p = (u+d+x, v+d+y)
                if mark != ".":
                    skin.putpixel(p, (62, 34, 26))
                if mark == "X":
                    glow.putpixel(p, (255, 155, 40))
        for x, y in [(0, 4), (5, 0)]:
            skin.putpixel((u+d+x, v+d+y), (0, 0, 0, 0))

folder = Path("src/main/resources/assets/darktorch/textures/entity/hod")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "filer.png")
glow.save(folder / "filer_glow.png")
