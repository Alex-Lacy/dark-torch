"""Paint the WheelMite cuboids in model order. Run from the repository root."""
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
    [0, 0, 3, 2, 3, 55, "stone"],  # stone0
    [12, 0, 3, 2, 3, 110, "stone"],  # stone1
    [24, 0, 3, 2, 3, 90, "stone"],  # stone2
    [36, 0, 3, 2, 3, 120, "stone"],  # stone3
    [48, 0, 3, 2, 3, 99, "stone"],  # stone4
    [60, 0, 3, 2, 3, 88, "stone"],  # stone5
    [72, 0, 3, 2, 3, 115, "stone"],  # stone6
    [84, 0, 3, 2, 3, 94, "stone"],  # stone7
    [96, 0, 1, 1, 1, 20, "light"],  # eye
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
                if pattern == "stone":
                    shine = tone == 55 and side in (2, 4) and x == 1 and y == 0
                    if x == 0 or x == width-1:
                        value -= 19
                    if y == 0 and x == 1:
                        value += 28
                    if tone in (110, 88) and x == (y+1)//2:
                        value -= 40
                value = max(6, min(220, value))
                color = (value-4, value, value+3, 255)
                if shine:
                    color = (255, 255, 255, 255)
                    glow.putpixel(point, color)
                skin.putpixel(point, color)

skin.save(out / "wheel_mite.png")
glow.save(out / "wheel_mite_glow.png")
