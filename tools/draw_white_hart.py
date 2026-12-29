"""Repaint WhiteHart from the model's box nets."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

rng = Random(42)
skin = Image.new("RGBA", (256, 64))
glow = Image.new("RGBA", skin.size)
palette = {
    "coat": "dae1db",
    "bib": "f5f5e8",
    "face": "e5e8de",
    "nose": "373e42",
    "ear": "eed6c4",
    "horn": "ae865a",
    "tip": "ebcd92",
    "leg": "bdc9c8",
    "hoof": "455355",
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

                if material in ("coat", "face", "leg"):
                    if side >= 2 and y >= height-1-(x % 3 == 0):
                        color = "b2c2c4"
                    elif rng.random() < .13:
                        color = "fbfff6"
                if material == "face" and side in (2, 4):
                    if front in (1, 2) and y == 2:
                        color = "151f24" if front == 1 else "73452a"
                    if front == 1 and y == 1:
                        color = "fffef2"
                if material == "ear" and side == 3 and y in (1, 2):
                    color = "ae776b"
                if material in ("horn", "tip") and side >= 2:
                    shade += 16 if x == 0 else -19
                if material == "coat" and height >= 7 and side >= 2:
                    if y <= 1 and (x+y) % 4:
                        color = "c3cfca"
                    if y > height*.65 and (x+y) % 3:
                        color = "eef3ed"

                rgb = ImageColor.getrgb("#" + color)
                skin.load()[point] = tuple(max(0, min(255, c + shade)) for c in rgb)


# body
paint(0, 0, 8, 8, 18, "coat")
# chest
paint(72, 0, 7, 10, 7, "bib")
# tail
paint(18, 26, 3, 5, 2, "bib")
# neck
paint(52, 0, 5, 13, 5, "coat")
paint(160, 0, 4, 10, 2, "bib")
# head
paint(172, 0, 6, 6, 6, "face")
paint(0, 26, 4, 3, 5, "coat")
paint(120, 26, 4, 2, 1, "nose")
# leftEar
paint(52, 26, 2, 4, 1, "ear")
# leftBeam
paint(196, 0, 2, 8, 2, "horn")
# leftCrown
paint(212, 0, 1, 8, 1, "horn")
# leftTine0
paint(36, 26, 1, 5, 1, "tip")
# leftTine1
paint(28, 26, 1, 6, 1, "tip")
# leftTine2
paint(40, 26, 1, 5, 1, "tip")
# leftTine3
paint(58, 26, 1, 4, 1, "tip")
# leftTine4
paint(112, 26, 1, 3, 1, "tip")
# leftFront
paint(132, 0, 3, 9, 4, "coat")
# leftFrontShin
paint(216, 0, 2, 7, 2, "leg")
# leftFrontFoot
paint(62, 26, 2, 2, 3, "hoof")
# leftRear
paint(100, 0, 3, 9, 5, "coat")
# leftRearShin
paint(224, 0, 2, 7, 2, "leg")
# leftRearFoot
paint(72, 26, 2, 2, 3, "hoof")
# rightEar
paint(82, 26, 2, 4, 1, "ear")
# rightBeam
paint(204, 0, 2, 8, 2, "horn")
# rightCrown
paint(232, 0, 1, 8, 1, "horn")
# rightTine0
paint(44, 26, 1, 5, 1, "tip")
# rightTine1
paint(32, 26, 1, 6, 1, "tip")
# rightTine2
paint(48, 26, 1, 5, 1, "tip")
# rightTine3
paint(88, 26, 1, 4, 1, "tip")
# rightTine4
paint(116, 26, 1, 3, 1, "tip")
# rightFront
paint(146, 0, 3, 9, 4, "coat")
# rightFrontShin
paint(236, 0, 2, 7, 2, "leg")
# rightFrontFoot
paint(92, 26, 2, 2, 3, "hoof")
# rightRear
paint(116, 0, 3, 9, 5, "coat")
# rightRearShin
paint(244, 0, 2, 7, 2, "leg")
# rightRearFoot
paint(102, 26, 2, 2, 3, "hoof")

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chesed"
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "white_hart.png")
glow.save(out / "white_hart_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "white_hart.py"))
