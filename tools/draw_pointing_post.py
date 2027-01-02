"""Repaint the pointing_post model. Atlas entries follow the boxes in model order."""
from pathlib import Path
from random import Random

from PIL import Image

folder = Path("src/main/resources/assets/darktorch/textures/entity/hod")
folder.mkdir(exist_ok=True, parents=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(282)
boxes = [
    ('wood', 0, 0, 3, 31, 3),
    ('brass', 12, 0, 4, 2, 4),
    ('iron', 28, 0, 4, 4, 4),
    ('iron', 44, 0, 2, 2, 4),
    ('robe', 56, 0, 3, 3, 6),
    ('linen', 74, 0, 3, 3, 1),
    ('hand', 82, 0, 2, 2, 2),
    ('skin', 90, 0, 1, 1, 2),
    ('ink', 96, 0, 1, 1, 3),
    ('iron', 104, 0, 2, 2, 4),
    ('robe', 0, 34, 3, 3, 6),
    ('linen', 18, 34, 3, 3, 1),
    ('hand', 26, 34, 2, 2, 2),
    ('skin', 34, 34, 1, 1, 2),
    ('ink', 40, 34, 1, 1, 3),
    ('iron', 48, 34, 2, 2, 4),
    ('robe', 60, 34, 3, 3, 6),
    ('linen', 78, 34, 3, 3, 1),
    ('hand', 86, 34, 2, 2, 2),
    ('skin', 94, 34, 1, 1, 2),
    ('ink', 100, 34, 1, 1, 3),
    ('iron', 108, 34, 2, 2, 4),
    ('robe', 0, 43, 3, 3, 6),
    ('linen', 18, 43, 3, 3, 1),
    ('hand', 26, 43, 2, 2, 2),
    ('skin', 34, 43, 1, 1, 2),
    ('ink', 40, 43, 1, 1, 3),
    ('iron', 48, 43, 2, 2, 4),
    ('robe', 60, 43, 3, 3, 6),
    ('linen', 78, 43, 3, 3, 1),
    ('hand', 86, 43, 2, 2, 2),
    ('skin', 94, 43, 1, 1, 2),
    ('ink', 100, 43, 1, 1, 3)
]


def paint(material, face, x, y, width, height):
    edge = x in (0, width - 1)
    if material == "robe":
        if face in ("top", "bottom"):
            return ("ba8737", "452c22", "976330", "324548", "29383f", "192831")[y]
        return ("ad7531", "41291e", "96612c", "304247", "253138", "192831")[x] if width == 6 else "22353a"
    if material == "ink":
        stained = (face == "front" or (height == 3 and y < 2)
                   or (face == "left" and x > 0) or (face == "right" and x < 2))
        return "253040" if stained else "ba805b"
    if material == "hand" and face == "front":
        return "433932" if x == y else "986044"
    colors = {
        "wood": "72432b",
        "brass": "d29a4f",
        "iron": "38444a",
        "skin": "d79b71",
        "linen": "f6dca8",
        "hand": "d89f76",
    }
    if material == "wood" and x % 3 == 1:
        return "502c20"
    if material == "brass" and y == 0:
        return "ffcf75"
    return colors[material]


for material, u, v, w, h, d in boxes:
    faces = [
        ("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
        ("left", 0, d, d, h), ("front", d, d, w, h),
        ("right", d + w, d, d, h), ("back", 2 * d + w, d, w, h),
    ]
    for face, dx, dy, width, height in faces:
        for y in range(height):
            for x in range(width):
                color = paint(material, face, x, y, width, height)
                if color is None:
                    continue
                shade = rng.randint(-7, 7)
                pixel = tuple(max(0, min(255, c + shade)) for c in bytes.fromhex(color)) + (255,)
                point = (u + dx + x, v + dy + y)
                skin.putpixel(point, pixel)


skin.save(folder / "pointing_post.png")
glow.save(folder / "pointing_post_glow.png")
