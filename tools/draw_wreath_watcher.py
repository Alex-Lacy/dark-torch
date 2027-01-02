"""Repaint the skin and emissive overlay. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

palettes = {
    "vine": "182e2c 264e42 35715a 60904e 88a247",
    "laurel": "254f30 457438 82a43f bed454 eee77b",
    "bud": "16392f 245e46 428459 85b757 c9d95a",
    "berry": "72351b b56323 f69931 ffd556 fff2a3",
}

# UV origin, width, height, depth and material in model order.
boxes = [
    (0, 0, 3, 7, 3, "vine"),
    (12, 0, 3, 8, 2, "vine"),
    (50, 0, 6, 2, 3, "vine"),
    (72, 10, 2, 2, 1, "berry"),
    (22, 0, 2, 5, 2, "vine"),
    (30, 0, 2, 6, 1, "bud"),
    (68, 0, 2, 4, 1, "bud"),
    (74, 0, 1, 4, 1, "vine"),
    (78, 0, 2, 4, 1, "laurel"),
    (36, 10, 2, 3, 1, "bud"),
    (84, 0, 1, 4, 1, "vine"),
    (88, 0, 2, 4, 1, "laurel"),
    (42, 10, 2, 3, 1, "bud"),
    (94, 0, 1, 4, 1, "vine"),
    (98, 0, 2, 4, 1, "laurel"),
    (48, 10, 2, 3, 1, "bud"),
    (104, 0, 1, 4, 1, "vine"),
    (108, 0, 2, 4, 1, "laurel"),
    (78, 10, 1, 1, 1, "berry"),
    (36, 0, 2, 5, 2, "vine"),
    (44, 0, 2, 6, 1, "bud"),
    (114, 0, 2, 4, 1, "bud"),
    (120, 0, 1, 4, 1, "vine"),
    (0, 10, 2, 4, 1, "laurel"),
    (54, 10, 2, 3, 1, "bud"),
    (6, 10, 1, 4, 1, "vine"),
    (10, 10, 2, 4, 1, "laurel"),
    (60, 10, 2, 3, 1, "bud"),
    (16, 10, 1, 4, 1, "vine"),
    (20, 10, 2, 4, 1, "laurel"),
    (66, 10, 2, 3, 1, "bud"),
    (26, 10, 1, 4, 1, "vine"),
    (30, 10, 2, 4, 1, "laurel"),
    (82, 10, 1, 1, 1, "berry"),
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
            if material == "vine":
                tone = (x + y // 4) % 3 + (rng.random() < 0.2)
            if material in ("laurel", "bud"):
                tone = 3 - 3 * y // height + (x == width // 2)
            if material == "berry" and y == 0:
                lit, tone = True, 4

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

path = Path("src/main/resources/assets/darktorch/textures/entity/netzach/wreath_watcher.png")
path.parent.mkdir(parents=True, exist_ok=True)
skin.save(path)
glow.save(path.with_name(path.stem + "_glow.png"))
