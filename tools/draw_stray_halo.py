"""Repaint the stray_halo model. Atlas entries follow the boxes in model order."""
from pathlib import Path
from random import Random

from PIL import Image

folder = Path("src/main/resources/assets/darktorch/textures/entity/keter")
folder.mkdir(exist_ok=True, parents=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(282)
boxes = [
    ('halo', 0, 0, 4, 1, 1),
    ('ivory', 10, 0, 1, 3, 1),
    ('milk', 14, 0, 1, 2, 1),
    ('halo', 18, 0, 4, 1, 1),
    ('ivory', 28, 0, 1, 3, 1),
    ('milk', 32, 0, 1, 2, 1),
    ('halo', 36, 0, 4, 1, 1),
    ('ivory', 46, 0, 1, 3, 1),
    ('milk', 50, 0, 1, 2, 1),
    ('halo', 54, 0, 4, 1, 1),
    ('ivory', 64, 0, 1, 3, 1),
    ('milk', 68, 0, 1, 2, 1),
    ('halo', 72, 0, 4, 1, 1),
    ('ivory', 82, 0, 1, 3, 1),
    ('milk', 86, 0, 1, 2, 1),
    ('halo', 90, 0, 4, 1, 1),
    ('ivory', 100, 0, 1, 3, 1),
    ('milk', 104, 0, 1, 2, 1),
    ('halo', 108, 0, 4, 1, 1),
    ('ivory', 118, 0, 1, 3, 1),
    ('milk', 122, 0, 1, 2, 1),
    ('halo', 0, 4, 4, 1, 1),
    ('ivory', 10, 4, 1, 3, 1),
    ('milk', 14, 4, 1, 2, 1),
    ('halo', 18, 4, 4, 1, 1),
    ('ivory', 28, 4, 1, 3, 1),
    ('milk', 32, 4, 1, 2, 1),
    ('halo', 36, 4, 4, 1, 1),
    ('ivory', 46, 4, 1, 3, 1),
    ('milk', 50, 4, 1, 2, 1)
]


def paint(material, face, x, y, width, height):
    edge = x in (0, width - 1)
    if material == "halo":
        return ("d88a25", "ffe66c", "fff6ac", "ffbf33")[x] if width == 4 else "e9a833"
    return "fff9ea" if material == "ivory" else "d9e8ea"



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


skin.save(folder / "stray_halo.png")
glow.save(folder / "stray_halo_glow.png")
