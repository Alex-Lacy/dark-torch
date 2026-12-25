"""Paint the Lidless cuboids in model order. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(42)

# UV origin, width, height, depth, midtone, pattern
boxes = [
    [0, 0, 16, 6, 13, 42, "rib"],  # body
    [58, 0, 12, 3, 10, 55, "rib"],  # body
    [102, 0, 18, 3, 14, 82, "dust"],  # body
    [166, 0, 12, 3, 3, 79, "dust"],  # body
    [196, 0, 14, 3, 3, 75, "dust"],  # body
    [230, 0, 2, 3, 2, 49, "rib"],  # spire0
    [238, 0, 1, 1, 1, 255, "light"],  # pupil0
    [242, 0, 2, 4, 2, 49, "rib"],  # spire1
    [250, 0, 1, 1, 1, 255, "light"],  # pupil1
    [0, 19, 2, 3, 2, 49, "rib"],  # spire2
    [8, 19, 1, 1, 1, 255, "light"],  # pupil2
    [12, 19, 2, 5, 2, 49, "rib"],  # spire3
    [20, 19, 1, 1, 1, 255, "light"],  # pupil3
    [24, 19, 2, 6, 2, 49, "rib"],  # spire4
    [32, 19, 1, 1, 1, 255, "light"],  # pupil4
    [36, 19, 2, 5, 2, 49, "rib"],  # spire5
    [44, 19, 1, 1, 1, 255, "light"],  # pupil5
    [48, 19, 2, 4, 2, 49, "rib"],  # spire6
    [56, 19, 1, 1, 1, 255, "light"],  # pupil6
    [60, 19, 2, 7, 2, 49, "rib"],  # spire7
    [68, 19, 1, 1, 1, 255, "light"],  # pupil7
    [72, 19, 10, 3, 3, 61, "rib"],  # rightLeg0
    [98, 19, 3, 10, 3, 79, "dust"],  # rightLeg0Shin
    [110, 19, 2, 8, 2, 43, "rib"],  # rightLeg0Shin
    [118, 19, 10, 3, 3, 61, "rib"],  # rightLeg1
    [144, 19, 3, 10, 3, 79, "dust"],  # rightLeg1Shin
    [156, 19, 2, 8, 2, 43, "rib"],  # rightLeg1Shin
    [164, 19, 10, 3, 3, 61, "rib"],  # rightLeg2
    [190, 19, 3, 10, 3, 79, "dust"],  # rightLeg2Shin
    [202, 19, 2, 8, 2, 43, "rib"],  # rightLeg2Shin
    [210, 19, 3, 4, 11, 69, "rib"],  # rightJaw
    [0, 34, 2, 3, 9, 119, "rib"],  # rightHook
    [22, 34, 3, 2, 2, 155, ""],  # rightHook
    [32, 34, 2, 2, 1, 133, ""],  # rightHook
    [38, 34, 10, 3, 3, 61, "rib"],  # leftLeg0
    [64, 34, 3, 10, 3, 79, "dust"],  # leftLeg0Shin
    [76, 34, 2, 8, 2, 43, "rib"],  # leftLeg0Shin
    [84, 34, 10, 3, 3, 61, "rib"],  # leftLeg1
    [110, 34, 3, 10, 3, 79, "dust"],  # leftLeg1Shin
    [122, 34, 2, 8, 2, 43, "rib"],  # leftLeg1Shin
    [130, 34, 10, 3, 3, 61, "rib"],  # leftLeg2
    [156, 34, 3, 10, 3, 79, "dust"],  # leftLeg2Shin
    [168, 34, 2, 8, 2, 43, "rib"],  # leftLeg2Shin
    [176, 34, 3, 4, 11, 69, "rib"],  # leftJaw
    [204, 34, 2, 3, 9, 119, "rib"],  # leftHook
    [226, 34, 3, 2, 2, 155, ""],  # leftHook
    [236, 34, 2, 2, 1, 133, ""],  # leftHook
    [0, 49, 8, 2, 4, 85, "rib"],  # maw
    [24, 49, 1, 3, 1, 151, ""],  # maw
    [28, 49, 1, 3, 1, 151, ""],  # maw
    [32, 49, 1, 3, 1, 151, ""],  # maw
    [36, 49, 1, 3, 1, 151, ""],  # maw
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
                if pattern == "dust":
                    value += rng.choice([-20, -5, 0, 0, 4, 12, 21])
                if pattern == "rib":
                    if side in (0, 1):
                        value += 18 if (x+y//2) % 4 == 0 else -8
                    else:
                        value += 23 if y % 4 == 0 else -13 if y % 4 == 1 else 0
                        if x == 0:
                            value -= 17
                value = max(6, min(220, value))
                color = (value-4, value, value+3, 255)
                if shine:
                    color = (255, 255, 255, 255)
                    glow.putpixel(point, color)
                skin.putpixel(point, color)

skin.save(out / "lidless.png")
glow.save(out / "lidless_glow.png")
