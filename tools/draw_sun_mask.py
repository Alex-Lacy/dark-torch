"""Repaint the sun_mask model. Atlas entries follow the boxes in model order."""
from pathlib import Path
from random import Random

from PIL import Image

folder = Path("src/main/resources/assets/darktorch/textures/entity/tiferet")
folder.mkdir(exist_ok=True, parents=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(282)
boxes = [
    ('stem', 0, 0, 2, 20, 2),
    ('leaf', 8, 0, 3, 2, 3),
    ('leaf', 20, 0, 3, 7, 1),
    ('stem', 28, 0, 2, 2, 1),
    ('leaf', 34, 0, 3, 7, 1),
    ('stem', 42, 0, 2, 2, 1),
    ('seed', 48, 0, 10, 10, 3),
    ('mask', 74, 0, 11, 9, 2),
    ('chin', 100, 0, 7, 2, 2),
    ('gold', 118, 0, 1, 3, 1),
    ('lid', 0, 22, 3, 2, 1),
    ('lid', 8, 22, 3, 2, 1),
    ('petal', 16, 22, 3, 5, 1),
    ('amber', 24, 22, 3, 4, 1),
    ('petal', 32, 22, 3, 5, 1),
    ('amber', 40, 22, 3, 4, 1),
    ('petal', 48, 22, 3, 5, 1),
    ('amber', 56, 22, 3, 4, 1),
    ('petal', 64, 22, 3, 5, 1),
    ('amber', 72, 22, 3, 6, 1),
    ('petal', 80, 22, 3, 7, 1),
    ('amber', 88, 22, 3, 6, 1),
    ('petal', 96, 22, 3, 5, 1),
    ('amber', 104, 22, 3, 4, 1),
    ('petal', 112, 22, 3, 5, 1),
    ('amber', 120, 22, 3, 4, 1),
    ('petal', 0, 30, 3, 5, 1),
    ('amber', 8, 30, 3, 4, 1),
    ('amber', 16, 30, 2, 6, 1),
    ('amber', 22, 30, 2, 7, 1),
    ('amber', 28, 30, 2, 6, 1)
]


def paint(material, face, x, y, width, height):
    edge = x in (0, width - 1)
    if material == "mask" and face == "front":
        pattern = [
            "abbcdddcbba",
            "abccdedccba",
            "acbbcdcbbca",
            "bdaabcbaadb",
            "aWWWbcbWWWa",
            "aLLLbbbLLLa",
            "acddcbcddca",
            "abcdabadcba",
            "aabcccccbaa",
        ]
        return dict(a="995222", b="d18a32", c="f4b84e", d="ffda78", e="fff4ad",
                    W="fffef2", L="fff9aa")[pattern[y][x]]
    if material == "lid" and face == "front":
        return ("ffd574", "582b1a")[y]
    if material == "chin" and face == "front":
        return "80401e" if y == 0 and 2 <= x <= 4 else "db9435"
    if material in ("petal", "amber"):
        if y == 0 and edge:
            return "d48725"
        if height > 4 and y >= height - 2 and width == 2:
            return "ffd34a"
        if y < 2:
            return "ffe875" if material == "petal" else "ffb82e"
        return "cf5719" if edge else "ffa619"
    if material == "leaf" and x == 1:
        return "a5ac45"
    colors = {
        "stem": "657533",
        "seed": "67361f",
        "mask": "c37d26",
        "chin": "ad6227",
        "gold": "ffdb74",
        "lid": "e2a83e",
        "leaf": "718534",
    }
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
                if color in ['fffef2', 'fff9aa']:
                    glow.putpixel(point, pixel)

skin.save(folder / "sun_mask.png")
glow.save(folder / "sun_mask_glow.png")
