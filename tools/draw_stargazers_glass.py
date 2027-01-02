"""Repaint the stargazers_glass model. Atlas entries follow the boxes in model order."""
from pathlib import Path
from random import Random

from PIL import Image

folder = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
folder.mkdir(exist_ok=True, parents=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(282)
boxes = [
    ('brass', 0, 0, 4, 2, 4),
    ('iron', 16, 0, 2, 3, 2),
    ('brass', 24, 0, 8, 2, 2),
    ('hide', 44, 0, 5, 5, 7),
    ('brass', 68, 0, 6, 6, 1),
    ('brass', 82, 0, 4, 4, 2),
    ('iron', 94, 0, 3, 3, 1),
    ('brass', 102, 0, 4, 4, 6),
    ('iron', 0, 12, 6, 6, 2),
    ('lens', 16, 12, 8, 8, 2),
    ('star', 36, 12, 7, 7, 1),
    ('wood', 52, 12, 2, 7, 2),
    ('brass', 60, 12, 3, 2, 3),
    ('iron', 72, 12, 1, 7, 1),
    ('brass', 76, 12, 2, 2, 2),
    ('wood', 84, 12, 2, 7, 2),
    ('brass', 92, 12, 3, 2, 3),
    ('iron', 104, 12, 1, 7, 1),
    ('brass', 108, 12, 2, 2, 2),
    ('wood', 116, 12, 2, 7, 2),
    ('brass', 0, 22, 3, 2, 3),
    ('iron', 12, 22, 1, 7, 1),
    ('brass', 16, 22, 2, 2, 2)
]


def paint(material, face, x, y, width, height):
    edge = x in (0, width - 1)
    if material == "lens" and face == "front":
        return ("ffdb87" if y == 0 else "bc7938") if edge or y in (0, 7) else (
            "638f98" if x + y in (4, 5) else "182d3b")
    if material == "star" and face == "front":
        pattern = [
            "dddbddd",
            "dbbsbbd",
            "wwbsbww",
            "wsscssw",
            "wwbsbww",
            "dbbsbbd",
            "dddbddd",
        ]
        return dict(d="132231", b="689ba0", w="dbfff5", s="10283b", c="fff7ab")[pattern[y][x]]
    if material == "hide":
        return "886041" if face == "top" and y % 2 == 0 else "48343a"
    if material == "star":
        return "17313c"
    colors = {
        "wood": "72432b",
        "brass": "d29a4f",
        "iron": "38444a",
        "lens": "c69248",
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
                if color in ['dbfff5', 'fff7ab', 'ffffff']:
                    glow.putpixel(point, pixel)

skin.save(folder / "stargazers_glass.png")
glow.save(folder / "stargazers_glass_glow.png")
