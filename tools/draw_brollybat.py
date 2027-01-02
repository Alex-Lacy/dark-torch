"""Repaint the skin and emissive overlay. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

palettes = {
    "rain": "284c68 46799c 75adc6 a4dce9 ddfbff",
    "mist": "365c75 5b8fae 88bfd6 c4eaee f4ffff",
    "rib": "101f2e 18293d 22394d 344d5b 557589",
    "hook": "182132 323945 655145 996e46 e5b664",
    "iris": "102233 9e5427 e89232 ffda60 fffecd",
}

# UV origin, width, height, depth and material in model order.
boxes = [
    (96, 12, 1, 6, 1, "hook"),
    (10, 22, 4, 1, 1, "hook"),
    (6, 22, 1, 2, 1, "hook"),
    (80, 12, 4, 4, 4, "rib"),
    (100, 12, 5, 2, 5, "iris"),
    (120, 12, 1, 4, 2, "rib"),
    (0, 22, 1, 4, 2, "rib"),
    (0, 0, 1, 11, 1, "rib"),
    (32, 0, 9, 9, 1, "mist"),
    (4, 0, 1, 11, 1, "rib"),
    (52, 0, 9, 9, 1, "rain"),
    (8, 0, 1, 11, 1, "rib"),
    (72, 0, 9, 9, 1, "mist"),
    (12, 0, 1, 11, 1, "rib"),
    (92, 0, 9, 9, 1, "rain"),
    (16, 0, 1, 11, 1, "rib"),
    (0, 12, 9, 9, 1, "mist"),
    (20, 0, 1, 11, 1, "rib"),
    (20, 12, 9, 9, 1, "rain"),
    (24, 0, 1, 11, 1, "rib"),
    (40, 12, 9, 9, 1, "mist"),
    (28, 0, 1, 11, 1, "rib"),
    (60, 12, 9, 9, 1, "rain"),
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
            if material in ("rain", "mist"):
                if side in ("left", "right", "top"):
                    continue
                edge = abs(x - 4)
                row = 8 if side == "bottom" else y
                if edge > 1 + (row + 1) // 2 or (row >= 8 and edge >= 4):
                    continue
                tone = 3 - (row // 4) + (edge == 1)
                if row in (6, 7) and edge == 2:
                    tone, lit = 4, True
            if material == "iris" and side == "bottom":
                r = (x - 2) ** 2 + (y - 2) ** 2
                tone = 0 if r >= 8 or r <= 1 else 2 if r > 4 else 3
                if x == 1 and y == 1:
                    tone = 4
                lit = tone > 0
            elif material == "iris":
                tone = 0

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

path = Path("src/main/resources/assets/darktorch/textures/entity/chesed/brollybat.png")
path.parent.mkdir(parents=True, exist_ok=True)
skin.save(path)
glow.save(path.with_name(path.stem + "_glow.png"))
