"""Paint the EyeBelow atlas from the Dark Torch repository root."""
from math import atan2, cos, hypot
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

# UV, material, dimensions, optional surface coordinates or step index.
ATLAS = [
    (0, 0, 'socket', 48, 1, 36),
    (132, 0, 'white', 9, 7, 22, -23, -11),
    (194, 0, 'white', 9, 7, 22, 14, -11),
    (147, 29, 'stone', 3, 3, 21, -13, -20, -1),
    (195, 29, 'stone', 3, 3, 21, 10, -20, -1),
    (0, 37, 'stone', 3, 3, 21, -7, -1, 1),
    (48, 37, 'stone', 3, 3, 21, 4, -1, 1),
    (96, 37, 'stone', 2, 3, 21, -18, -1, 1),
    (121, 40, 'stone', 2, 3, 21, 16, -1, 1),
    (146, 53, 'stone', 2, 3, 21, -24, -1, 1),
    (192, 53, 'stone', 2, 3, 21, 22, -1, 1),
    (0, 61, 'stone', 4, 3, 20, -4, -20, -1),
    (48, 61, 'stone', 4, 3, 20, 0, -20, -1),
    (76, 64, 'stone', 3, 3, 20, -10, -20, -1),
    (102, 67, 'stone', 3, 3, 20, 7, -20, -1),
    (128, 77, 'stone', 3, 3, 20, -16, -20, -1),
    (174, 77, 'stone', 3, 3, 20, 13, -20, -1),
    (200, 80, 'stone', 2, 3, 20, -20, -20, -1),
    (0, 84, 'stone', 2, 3, 20, 18, -20, -1),
    (44, 84, 'stone', 2, 3, 20, -22, -20, -1),
    (68, 87, 'stone', 2, 3, 20, 20, -20, -1),
    (92, 90, 'stone', 4, 3, 20, -4, 0, 1),
    (120, 100, 'stone', 4, 3, 20, 0, 0, 1),
    (168, 100, 'stone', 3, 3, 20, -10, 0, 1),
    (194, 103, 'stone', 3, 3, 20, 7, 0, 1),
    (0, 107, 'stone', 3, 3, 20, -16, 0, 1),
    (26, 110, 'stone', 3, 3, 20, 13, 0, 1),
    (52, 113, 'stone', 2, 3, 20, -20, 0, 1),
    (96, 113, 'stone', 2, 3, 20, 18, 0, 1),
    (120, 123, 'stone', 2, 3, 20, -22, 0, 1),
    (164, 123, 'stone', 2, 3, 20, 20, 0, 1),
    (172, 0, 'stone', 3, 3, 19, -7, -20, -1),
    (208, 126, 'stone', 3, 3, 19, 4, -20, -1),
    (0, 130, 'stone', 2, 3, 19, -18, -20, -1),
    (23, 133, 'stone', 2, 3, 19, 16, -20, -1),
    (46, 136, 'stone', 2, 3, 19, -24, -20, -1),
    (88, 136, 'stone', 2, 3, 19, 22, -20, -1),
    (111, 146, 'stone', 3, 3, 19, -13, 1, 1),
    (155, 146, 'stone', 3, 3, 19, 10, 1, 1),
    (174, 29, 'iris', 9, 8, 10, -14, -5),
    (27, 37, 'iris', 9, 8, 10, 5, -5),
    (180, 148, 'iris', 28, 8, 9, -14, -14),
    (0, 158, 'iris', 28, 8, 9, -14, 5),
    (0, 0, 'wood', 1, 11, 1),
    (4, 0, 'wood', 1, 10, 1),
    (8, 0, 'wood', 1, 9, 1),
    (74, 168, 'white', 28, 7, 2, -14, -16),
    (134, 168, 'white', 28, 7, 2, -14, 14),
    (12, 0, 'wood', 1, 8, 1),
    (12, 3, 'pit', 6, 2, 6),
    (30, 0, 'wood', 1, 7, 1),
    (132, 0, 'wood', 1, 6, 1),
    (136, 0, 'inset', 5, 3, 3),
    (172, 0, 'wood', 1, 5, 1),
    (176, 0, 'ledge', 5, 3, 2, 0),
    (197, 0, 'ledge', 4, 3, 2, 1),
    (209, 0, 'wood', 1, 3, 1),
    (16, 0, 'wood', 1, 1, 2),
    (234, 0, 'wire', 5, 1, 1),
    (20, 0, 'grit', 1, 1, 1),
]

def grey(value):
    v = max(0, min(255, round(value)))
    return v, v, v, 255


def shale(seed, size):
    rng = Random(seed)
    field = Image.new("L", (size, size))
    draw = ImageDraw.Draw(field)
    for y in range(size):
        for x in range(size):
            field.putpixel((x, y), rng.choice([91, 97, 99, 104, 110]))
    for _ in range(size * size // 7):
        x, y = rng.randrange(size), rng.randrange(size)
        w = rng.randrange(1, 6)
        draw.rectangle((x, y, x+w, y+rng.randrange(2)), rng.choice([80, 87, 97, 112, 121]))
    for _ in range(size * size // 80):
        x, y = rng.randrange(size), rng.randrange(size)
        dx = rng.choice([-1, 1])
        for j in range(rng.randint(4, 13)):
            draw.point((x, y+1), 133)
            draw.point((x, y), 48 if j < 5 else 69)
            x += rng.choice([0, dx, dx])
            y += rng.choice([-1, -1, 0])
    return field


rock = shale(31, 96)
rng = Random(316)
veins = Image.new("L", (48, 40))
pen = ImageDraw.Draw(veins)
for side in (-1, 1):
    for j in (-10, -4, 2, 8):
        x, y = 24+side*21, 20+j
        for i in range(10):
            pen.point((x, y), 82-i*5)
            if i == 3:
                pen.line((x, y, x-side, y+2, x-side*3, y+3), 31)
            x -= side
            y += rng.choice([0, 1, -1])


def cornea(x, z):
    r = hypot(x+.5, z+.5)
    a = atan2(z+.5, x+.5)
    grain = rng.choice([-6, -3, 0, 4])
    if r < 12:
        ring = [0]*5 + [95, 158, 189, 139, 183, 150, 77]
        return ring[int(r)] + 17*cos(33*a) + grain
    return 237 - 8*(r-12) - veins.getpixel((24+x, 20+z)) + grain


def paint(u, v, kind, w, h, d, *args):
    # Side and underside shading. The ledge walls darken down the shaft.
    for j in range(d+h):
        for i in range(2*(w+d)):
            if j < d and not d <= i < d+2*w:
                continue
            depth = max(0, j-d)
            val = 9
            if kind == "wood":
                val = rng.choice([31, 38, 43, 54]) + (i % 3)*6
            elif kind == "grit":
                val = 152
            elif kind == "stone":
                val = 71 - depth*20 + rng.choice([-11, 0, 9])
            elif kind in ("white", "iris"):
                val = 141 - depth*15 + rng.randrange(-7, 8)
            elif kind == "inset":
                val = 164
            elif kind == "wire":
                val = 47
            elif kind == "ledge":
                val = [29, 19, 10][depth] // (1 + args[0]*2)
            elif kind == "pit":
                val = 1
            skin.putpixel((u+i, v+j), grey(val))
    for j in range(d):
        for i in range(w):
            pixel = (u+d+i, v+d-1-j)
            if kind == "stone":
                x, z, side = args
                value = rock.getpixel((48+x+i, 48+z+j))
                edge = j if side > 0 else d-1-j
                if edge == 0:
                    value = rng.choice([22, 31, 40, 56])
                elif edge == 1:
                    value = rng.choice([62, 73, 110, 136])
                elif edge < 6 and rng.random() < .24:
                    value -= 26
            elif kind in ("white", "iris"):
                x, z = args[0]+i, args[1]+j
                value = cornea(x, z)
                if (x, z) in [(-16, 3), (-16, 4), (-15, 5), (-15, 6),
                              (15, -2), (15, -3)]:
                    value = 250
                    glow.putpixel(pixel, grey(182))
            elif kind == "inset":
                value = [135, 172, 185][j] + rng.randint(-8, 8)
            elif kind == "wire":
                value = 232
            elif kind == "ledge":
                value = (48 if not args[0] else 15) + rng.randint(-3, 3)
            elif kind == "wood":
                value = 81
            else:
                continue
            skin.putpixel(pixel, grey(value))


if __name__ == "__main__":
    folder = Path("src/main/resources/assets/darktorch/textures/entity/daat")
    folder.mkdir(parents=True, exist_ok=True)
    skin = Image.new("RGBA", (256, 256))
    glow = Image.new("RGBA", skin.size)
    for entry in ATLAS:
        paint(*entry)
    skin.save(folder / "eye_below.png")
    glow.save(folder / "eye_below_glow.png")
