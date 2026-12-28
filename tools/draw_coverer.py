"""Draw the Coverer in cold, worn black cloth."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
rng = Random(731)

# Matching pieces cut from the same cloth share a swatch.
# u, v, width, height, depth, treatment
SWATCHES = [
    (0, 0, 4, 26, 14, "fold"),
    (36, 0, 24, 16, 22, "fold"),
    (128, 0, 30, 5, 29, "hem"),
    (0, 40, 18, 26, 6, "fold"),
    (48, 40, 16, 19, 12, "fold"),
    (104, 40, 16, 26, 4, "fold"),
    (144, 40, 10, 25, 5, "ridge"),
    (174, 40, 10, 25, 5, "fold"),
    (204, 40, 4, 25, 3, "ridge"),
    (218, 40, 2, 24, 4, "ridge"),
    (230, 40, 4, 23, 5, "fold"),
    (0, 72, 6, 22, 6, "fold"),
    (24, 72, 6, 23, 5, "fold"),
    (46, 72, 3, 24, 3, "ridge"),
    (58, 72, 9, 22, 5, "fold"),
    (86, 72, 3, 21, 6, "fold"),
    (104, 72, 5, 24, 2, "fold"),
    (118, 72, 18, 9, 17, "fold"),
    (188, 72, 7, 16, 9, "fold"),
    (0, 100, 12, 14, 10, "face"),
    (44, 100, 8, 2, 21, "hem"),
    (102, 100, 24, 10, 13, "fold"),
    (220, 72, 3, 17, 6, "fold"),
    (238, 72, 4, 18, 5, "ridge"),
    (0, 124, 23, 3, 19, "hem"),
    (176, 100, 10, 17, 4, "fold"),
    (204, 100, 4, 3, 18, "ridge"),
    (84, 124, 14, 10, 10, "fold"),
    (132, 124, 6, 13, 7, "fold"),
    (158, 124, 21, 3, 16, "hem"),
    (0, 146, 12, 6, 12, "ridge"),
    (48, 146, 13, 2, 15, "hem"),
    (232, 124, 5, 14, 3, "ridge"),
    (104, 146, 7, 11, 6, "ridge"),
    (130, 146, 5, 2, 14, "fold"),
    (168, 146, 10, 8, 8, "fold"),
    (0, 164, 17, 4, 11, "ridge"),
    (204, 146, 10, 13, 2, "fold"),
    (56, 164, 10, 3, 11, "ridge"),
    (228, 146, 3, 9, 5, "ridge"),
    (244, 146, 4, 10, 2, "ridge"),
    (246, 0, 1, 9, 3, "press"),
    (248, 40, 1, 8, 3, "press"),
    (98, 164, 6, 6, 4, "ridge"),
    (248, 100, 1, 7, 3, "press"),
    (248, 124, 1, 6, 3, "press"),
    (118, 164, 2, 6, 2, "press"),
    (126, 164, 3, 5, 2, "ridge"),
    (136, 164, 2, 4, 2, "press"),
    (144, 164, 4, 4, 1, "mouth"),
    (154, 164, 3, 1, 2, "press"),
    (164, 164, 4, 1, 1, "press"),
    (174, 164, 5, 1, 1, "press"),
    (186, 164, 3, 1, 1, "press"),
]


def pixel(x, y, light):
    value = max(6, min(121, light))
    skin.putpixel((x, y), (value, value + value // 8, value + value // 7 + 2, 255))


def panel(u, v, w, h, kind, top=False):
    # The creases fan out from the tension at the top. Break up each
    # highlight into short runs of thread, leaving the valleys dark.
    for y in range(h):
        for x in range(w):
            edge = min(x, w - x - 1)
            phase = (x + (y * (2*x - w) // (w * 7))) % 7
            light = 16 + (13, 6, -2, -6, -5, 0, 4)[phase]
            if kind == "ridge":
                light += 7
            if kind == "face":
                light = 36 - 4 * abs(x - w // 2)
                if 3 <= y <= 6 and 1 < abs(x - w // 2) < 5:
                    light -= 13
            if kind == "press":
                light = 54 - 19 * x // w - 9 * y // h
            if edge == 0:
                light += 22 if x == 0 else 7
            if top:
                light += 21
            if y == 0:
                light += 36
            elif y == 1:
                light += 9
            if kind == "hem" and not top:
                light = 16 + (y == 0) * 23
            if kind == "mouth":
                light = 7 if edge and y < h - 1 else 33
            pixel(u + x, v + y, light + rng.choice([-5, -2, 0, 0, 2, 4, 7]))


for u, v, w, h, d, kind in SWATCHES:
    panel(u + d, v, w, d, kind, True)
    panel(u + d + w, v, w, d, kind)
    for width in (d, w, d, w):
        panel(u, v + d, width, h, kind)
        u += width

skin.save(OUT / "coverer.png")
Image.new("RGBA", skin.size).save(OUT / "coverer_glow.png")
