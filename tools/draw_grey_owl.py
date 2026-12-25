"""Paint the GreyOwl cuboids in model order. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(42)

# UV origin, width, height, depth, midtone, pattern
boxes = [
    [0, 0, 5, 4, 5, 119, "bib"],  # body
    [20, 0, 7, 9, 6, 112, "bib"],  # body
    [46, 0, 6, 7, 2, 73, "bar"],  # body
    [62, 0, 9, 7, 7, 99, "bar"],  # head
    [94, 0, 1, 2, 2, 46, ""],  # head
    [100, 0, 6, 5, 1, 81, "bar"],  # tail
    [114, 0, 4, 5, 1, 67, "bar"],  # tail
    [0, 15, 4, 5, 1, 175, "mask"],  # rightMask
    [10, 15, 2, 3, 3, 79, "bar"],  # rightPlume
    [20, 15, 2, 2, 4, 68, ""],  # rightFoot
    [32, 15, 7, 6, 2, 91, "bar"],  # rightWing
    [50, 15, 7, 2, 1, 75, "tips"],  # rightFan
    [66, 15, 6, 2, 1, 87, "tips"],  # rightFan
    [80, 15, 5, 2, 1, 99, "tips"],  # rightFan
    [92, 15, 1, 3, 1, 153, ""],  # rightDown
    [96, 15, 4, 5, 1, 174, "mask"],  # leftMask
    [106, 15, 2, 3, 3, 79, "bar"],  # leftPlume
    [116, 15, 2, 2, 4, 68, ""],  # leftFoot
    [0, 23, 7, 6, 2, 91, "bar"],  # leftWing
    [18, 23, 7, 2, 1, 75, "tips"],  # leftFan
    [34, 23, 6, 2, 1, 87, "tips"],  # leftFan
    [48, 23, 5, 2, 1, 99, "tips"],  # leftFan
    [60, 23, 1, 3, 1, 153, ""],  # leftDown
]

for u, v, w, h, d, tone, pattern in boxes:
    for side, (left, top, width, height) in enumerate([
        (d, 0, w, d), (d+w, 0, w, d),
        (0, d, d, h), (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
    ]):
        for y in range(height):
            for x in range(width):
                point = (u + left + x, v + top + y)
                value = tone + rng.choice([-14, -7, -4, 0, 0, 5, 9, 14])
                value += 10 if side == 0 else -14 if side == 1 else 7 if y == 0 else -10 if y == height-1 else 0
                shine = pattern == "light"
                if pattern == "mask" and side == 3:
                    edge = min(x, 3-x, y, 4-y)
                    value += -49 if edge == 0 else -136 if y < 4 else 0
                    shine = y == 2 and x == (1 if tone == 174 else 2)
                if pattern == "bar" and (y + x//2) % 4 == 1:
                    value += 33
                if pattern == "tips":
                    value += 35 if x in (1, width-2) else -14
                if pattern == "bib":
                    value += 43 if side == 3 else -14
                    if y % 3 == x % 2:
                        value -= 39
                value = max(6, min(220, value))
                color = (value-4, value, value+3, 255)
                if shine:
                    color = (255, 255, 255, 255)
                    glow.putpixel(point, color)
                skin.putpixel(point, color)

skin.save(out / "grey_owl.png")
glow.save(out / "grey_owl_glow.png")
