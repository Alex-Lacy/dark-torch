"""Paint the GlimmerBeetle cuboids in model order. Run from the repository root."""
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
    [0, 0, 4, 2, 6, 44, ""],  # body
    [20, 0, 3, 2, 2, 67, ""],  # body
    [30, 0, 5, 2, 2, 86, ""],  # body
    [44, 0, 3, 3, 5, 92, "shell"],  # rightCase
    [60, 0, 1, 1, 3, 60, ""],  # rightFeeler
    [68, 0, 1, 1, 1, 140, ""],  # rightFeeler
    [72, 0, 4, 1, 1, 46, ""],  # rightLeg0
    [82, 0, 4, 1, 1, 46, ""],  # rightLeg1
    [92, 0, 5, 1, 1, 46, ""],  # rightLeg2
    [104, 0, 3, 3, 5, 92, "shell"],  # leftCase
    [120, 0, 1, 1, 3, 60, ""],  # leftFeeler
    [0, 8, 1, 1, 1, 140, ""],  # leftFeeler
    [4, 8, 4, 1, 1, 46, ""],  # leftLeg0
    [14, 8, 4, 1, 1, 46, ""],  # leftLeg1
    [24, 8, 5, 1, 1, 46, ""],  # leftLeg2
    [36, 8, 1, 1, 1, 220, "light"],  # star
    [40, 8, 6, 6, 6, 112, "dust"],  # ball
    [64, 8, 1, 4, 4, 126, "dust"],  # ball
    [74, 8, 4, 1, 4, 126, "dust"],  # ball
    [90, 8, 4, 4, 1, 126, "dust"],  # ball
    [100, 8, 1, 4, 4, 126, "dust"],  # ball
    [110, 8, 4, 1, 4, 126, "dust"],  # ball
    [0, 20, 4, 4, 1, 126, "dust"],  # ball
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
                if pattern == "shell":
                    if side == 0:
                        value += [16, 0, -19][x] - 6*y
                    elif y == 1:
                        value += 24 if x % 3 == 0 else -12
                if pattern == "dust":
                    value += rng.choice([-31, -9, 0, 0, 17, 29])
                value = max(6, min(220, value))
                color = (value-4, value, value+3, 255)
                if shine:
                    color = (255, 255, 255, 255)
                    glow.putpixel(point, color)
                skin.putpixel(point, color)

skin.save(out / "glimmer_beetle.png")
glow.save(out / "glimmer_beetle_glow.png")
