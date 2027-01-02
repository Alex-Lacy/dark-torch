"""Repaint the skin and emissive overlay. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

palettes = {
    "soil": "33221e 533322 764831 935e39 b98552",
    "loam": "301d1a 422821 613826 895637 b5794b",
    "fur": "171b20 262328 352e2c 504036 776150",
    "pink": "842e32 b44743 d66a5e f49881 ffc49c",
    "skin": "b57f72 dba997 f4d2ba ffe8ce fff8e5",
    "wrist": "352e2c 504036 c28e7d eac0aa f9dfc7",
    "eye": "251411 813817 a96328 e79447 ffe898",
}

# UV origin, width, height, depth and material in model order.
boxes = [
    (0, 0, 12, 2, 19, "loam"),
    (0, 21, 11, 3, 9, "soil"),
    (40, 21, 10, 3, 9, "loam"),
    (62, 0, 8, 3, 10, "soil"),
    (0, 33, 5, 3, 6, "loam"),
    (22, 33, 5, 3, 5, "soil"),
    (80, 33, 2, 2, 2, "soil"),
    (88, 33, 2, 2, 2, "soil"),
    (96, 33, 2, 2, 2, "soil"),
    (104, 33, 2, 2, 2, "soil"),
    (112, 33, 2, 2, 2, "soil"),
    (78, 21, 6, 4, 6, "fur"),
    (60, 33, 4, 3, 2, "fur"),
    (6, 42, 3, 2, 1, "pink"),
    (46, 42, 1, 1, 1, "eye"),
    (50, 42, 1, 1, 1, "eye"),
    (14, 42, 1, 2, 1, "pink"),
    (18, 42, 1, 2, 1, "pink"),
    (22, 42, 1, 2, 1, "pink"),
    (26, 42, 1, 2, 1, "pink"),
    (30, 42, 1, 2, 1, "pink"),
    (34, 42, 1, 2, 1, "pink"),
    (38, 42, 1, 2, 1, "pink"),
    (42, 42, 1, 2, 1, "pink"),
    (102, 21, 4, 7, 3, "wrist"),
    (42, 33, 5, 5, 2, "skin"),
    (72, 33, 1, 4, 1, "skin"),
    (56, 33, 1, 5, 1, "skin"),
    (76, 33, 1, 4, 1, "skin"),
    (120, 33, 1, 3, 1, "skin"),
    (0, 42, 2, 3, 1, "skin"),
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
            if material in ("soil", "loam"):
                if side not in ("top", "bottom"):
                    tone = 3 - y * 3 // height + rng.choice([-1, 0, 0, 1])
                if rng.randrange(11) == 0:
                    tone = rng.choice((0, 4))
            if material == "wrist":
                tone = 4 if side == "top" else 0 if side == "bottom" else max(0, 4 - y)
            if material == "skin" and height >= 3:
                if width == 5 and side == "front":
                    # Two broken palm lines and a shadow at the thumb pad.
                    tone = 1 if (x, y) in {(1, 1), (2, 1), (3, 2), (1, 3)} else 3
                elif width == 1 or side == "back":
                    tone = 4 if y == 0 else 1 if y == 2 else 3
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

path = Path("src/main/resources/assets/darktorch/textures/entity/malkuth/furrower.png")
path.parent.mkdir(parents=True, exist_ok=True)
skin.save(path)
glow.save(path.with_name(path.stem + "_glow.png"))
