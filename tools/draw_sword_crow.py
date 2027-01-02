"""Repaint SwordCrow from the model's box nets."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

rng = Random(42)
skin = Image.new("RGBA", (256, 32))
glow = Image.new("RGBA", skin.size)
palette = {
    "coal": "263340",
    "mantle": "364956",
    "head": "202e3b",
    "bill": "172128",
    "leg": "503f38",
    "wing": "304452",
    "quill": "192530",
    "ash": "63463c",
}


def paint(u, v, w, h, d, material):
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for side, (dx, dy, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                point = u + dx + x, v + dy + y
                color = palette[material]
                shade = rng.choice([-9, -4, 0, 0, 4, 8])
                if side == 0:
                    shade += 12
                elif side == 1:
                    shade -= 18
                else:
                    shade += round(10 - 21*y/height)
                front = x if side == 4 else width-1-x

                if material == "head":
                    if side in (2, 4) and front == 1 and y == 1:
                        color = "fdbd5c"
                    if side == 3 and x in (0, 3) and y == 1:
                        color = "af6f32"
                    if side in (2, 4) and front < 3 and y == 2:
                        color = "10181f"
                if material in ("wing", "quill"):
                    if side < 2:
                        shade += 13 if x % 2 else -6
                        if y < 2:
                            color = "985133" if (x+y+u) % 4 == 1 else "443c39"
                        elif y == 2 and x % 2:
                            color = "746455"
                    elif side == 5:
                        color = "493b37"
                if material == "coal" and side >= 2 and y >= h-2:
                    color = "17222d" if (x+y) % 3 else "403a37"

                rgb = ImageColor.getrgb("#" + color)
                skin.load()[point] = tuple(max(0, min(255, c + shade)) for c in rgb)


# body
paint(0, 0, 5, 5, 8, "coal")
# head
paint(26, 0, 4, 4, 5, "head")
# bill
paint(210, 0, 2, 1, 3, "bill")
paint(238, 0, 1, 1, 2, "coal")
# jaw
paint(220, 0, 2, 1, 3, "bill")
# tail
paint(44, 0, 4, 1, 6, "quill")
paint(104, 0, 2, 1, 5, "wing")
# leftLeg
paint(230, 0, 1, 3, 1, "leg")
paint(150, 0, 1, 1, 4, "bill")
# leftWing
paint(64, 0, 4, 1, 6, "wing")
# leftHand
paint(118, 0, 3, 1, 5, "quill")
paint(160, 0, 1, 1, 4, "wing")
paint(170, 0, 1, 1, 4, "ash")
# rightLeg
paint(234, 0, 1, 3, 1, "leg")
paint(180, 0, 1, 1, 4, "bill")
# rightWing
paint(84, 0, 4, 1, 6, "wing")
# rightHand
paint(134, 0, 3, 1, 5, "quill")
paint(190, 0, 1, 1, 4, "wing")
paint(200, 0, 1, 1, 4, "ash")

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/gevurah"
out.mkdir(parents=True, exist_ok=True)
# The plumage has been repainted by hand since, so only the glow is written from here.
glow.save(out / "sword_crow_glow.png")
