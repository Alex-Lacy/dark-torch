"""Paint the EyeBelow atlas from the Dark Torch repository root."""
from math import atan2, cos, hypot
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

# UV, material, dimensions, optional surface coordinates or step index.
ATLAS = [
    (0, 0, 'socket', 48, 1, 36),
    (168, 0, 'white', 9, 7, 22, -23, -11),
    (0, 37, 'white', 9, 7, 22, 14, -11),
    (62, 37, 'stone', 5, 3, 22, 10, -20, -1),
    (116, 37, 'stone', 5, 3, 21, -15, -20, -1),
    (168, 37, 'stone', 10, 3, 21, -10, -1, 1),
    (0, 66, 'stone', 4, 3, 21, -24, -1, 1),
    (50, 66, 'stone', 4, 3, 21, 20, -1, 1),
    (100, 66, 'stone', 10, 3, 20, 0, -20, -1),
    (160, 66, 'stone', 5, 3, 20, -20, -20, -1),
    (0, 90, 'stone', 5, 3, 20, 15, -20, -1),
    (50, 90, 'stone', 10, 3, 20, 0, 0, 1),
    (110, 90, 'stone', 5, 3, 20, -20, 0, 1),
    (160, 90, 'stone', 5, 3, 20, 15, 0, 1),
    (0, 113, 'stone', 10, 3, 19, -10, -20, -1),
    (58, 113, 'stone', 4, 3, 19, -24, -20, -1),
    (104, 113, 'stone', 4, 3, 19, 20, -20, -1),
    (150, 113, 'stone', 5, 3, 19, -15, 1, 1),
    (198, 113, 'stone', 5, 3, 18, 10, 2, 1),
    (0, 135, 'iris', 9, 8, 10, -14, -5),
    (38, 135, 'iris', 9, 8, 10, 5, -5),
    (76, 135, 'iris', 28, 8, 9, -14, -14),
    (150, 135, 'iris', 28, 8, 9, -14, 5),
    (224, 135, 'wood', 1, 11, 1),
    (228, 135, 'ledge', 1, 3, 8, 0),
    (246, 135, 'wood', 1, 10, 1),
    (250, 135, 'wood', 1, 9, 1),
    (0, 153, 'white', 28, 7, 2, -14, -16),
    (60, 153, 'white', 28, 7, 2, -14, 14),
    (120, 153, 'ledge', 1, 3, 6, 1),
    (134, 153, 'wood', 1, 8, 1),
    (138, 153, 'pit', 6, 2, 6),
    (162, 153, 'wood', 1, 7, 1),
    (166, 153, 'wood', 1, 6, 1),
    (170, 153, 'wood', 1, 5, 1),
    (174, 153, 'ledge', 10, 3, 1, 0),
    (196, 153, 'ledge', 8, 3, 1, 1),
    (214, 153, 'wood', 1, 3, 1),
    (218, 153, 'wood', 1, 1, 2),
    (224, 153, 'grit', 1, 1, 1),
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
