"""Repaint the skin and emissive overlay. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

palettes = {
    "iron": "31272b 514043 81605a b28970 f5ce93",
    "ivory": "936454 be906e e6bd92 f9dfb6 fff4d9",
    "gold": "873b13 d37617 f5ac23 ffdb4d fff390",
    "leg": "20191c 382329 5a3430 884428 ae6033",
    "eye": "712e0f b96010 f19417 ffc139 ffff98",
}

# UV origin, width, height, depth and material in model order.
boxes = [
    (0, 0, 6, 4, 8, "leg"),
    (28, 0, 7, 3, 7, "ivory"),
    (80, 0, 5, 1, 5, "gold"),
    (114, 0, 3, 2, 3, "iron"),
    (56, 0, 5, 2, 7, "iron"),
    (106, 12, 3, 1, 1, "gold"),
    (100, 0, 4, 3, 3, "ivory"),
    (72, 12, 1, 1, 2, "leg"),
    (0, 12, 6, 1, 4, "gold"),
    (114, 12, 1, 1, 1, "eye"),
    (78, 12, 1, 2, 1, "gold"),
    (118, 12, 3, 1, 1, "leg"),
    (40, 12, 1, 3, 1, "leg"),
    (0, 17, 3, 1, 1, "leg"),
    (44, 12, 1, 3, 1, "leg"),
    (20, 12, 1, 1, 4, "leg"),
    (48, 12, 2, 2, 2, "gold"),
    (82, 12, 3, 1, 2, "iron"),
    (8, 17, 1, 1, 1, "eye"),
    (92, 12, 1, 2, 1, "gold"),
    (12, 17, 3, 1, 1, "leg"),
    (56, 12, 1, 3, 1, "leg"),
    (20, 17, 3, 1, 1, "leg"),
    (60, 12, 1, 3, 1, "leg"),
    (30, 12, 1, 1, 4, "leg"),
    (64, 12, 2, 2, 2, "gold"),
    (96, 12, 3, 1, 2, "iron"),
]

skin = Image.new("RGBA", (128, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(277)


def face(u, v, width, height, material, side):
    colors = [ImageColor.getrgb("#" + c) for c in palettes[material].split()]
    for y in range(height):
        for x in range(width):
            rim = min(x, y, width - x - 1, height - y - 1)
            tone = rng.choice([1, 2, 2, 2, 3])
            if y == 0:
                tone += 1
            elif y == height - 1:
                tone -= 1
            lit = False
            if material in ("iron", "ivory") and height > 1:
                tone = 3 - y * 3 // height + (x == 1)
                if side == "top":
                    tone = 2 + (rim == 0) + (x + y == 3)
            if material == "gold":
                tone = 1 + (side == "top") + ((x + y) % 5 in (1, 2))
                if (x + y) % 5 == 1:
                    tone, lit = 4, True
            if material == "eye":
                tone, lit = 4, True

            pixel = colors[max(0, min(len(colors) - 1, tone))]
            skin.putpixel((u + x, v + y), pixel)
            if lit:
                glow.putpixel((u + x, v + y), pixel)


for left, top, w, h, d, kind in boxes:
    face(left + d, top, w, d, kind, "top")
    face(left + d + w, top, w, d, kind, "bottom")
    offset = left
    for direction, span in zip(("right", "front", "left", "back"), (d, w, d, w)):
        face(offset, top + d, span, h, kind, direction)
        offset += span

path = Path("src/main/resources/assets/darktorch/textures/entity/tiferet/paragon.png")
path.parent.mkdir(parents=True, exist_ok=True)
skin.save(path)
glow.save(path.with_name(path.stem + "_glow.png"))
