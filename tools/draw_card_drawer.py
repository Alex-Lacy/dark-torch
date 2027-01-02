"""Draw the CardDrawer atlas. Matching pieces reuse their carved or painted details."""
from pathlib import Path
from random import Random

from PIL import Image

rng = Random(260)
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
# Texture origin, box dimensions and finish
boxes = [
    (0, 27, 16, 16, 2, "panel"),
    (0, 0, 14, 13, 14, "case"),
    (0, 45, 12, 3, 13, "cards"),
    (56, 4, 3, 1, 1, "tab"),
    (36, 27, 10, 5, 1, "label"),
    (56, 0, 2, 2, 2, "brass"),
    (36, 33, 8, 2, 1, "brass"),
]


def tint(c, amount):
    return tuple(max(0, min(255, v + amount)) for v in bytes.fromhex(c))


def pixel(m, face, x, y, w, h, xy):
    edge = min(x, y, w-1-x, h-1-y)
    noise = rng.randint(-6, 6)
    if m == "tab":
        return tint("fff2c6", noise)
    if m == "cards":
        if face == "top":
            tab = (y * 5 % 10 <= x < y * 5 % 10 + 3)
            return tint("fff0be" if tab else "e9ce9a", noise - (y % 2) * 48)
        return tint("d4b47e", noise - (x % 2) * 28)
    if m == "label" and face == "front" and edge:
        ink = y == 2 and x in (2, 3, 5, 6, 7)
        return tint("694528" if ink else "f6da98", noise)
    if m in ("label", "brass"):
        return tint("cc8437", noise + (47 if y == 0 else -36) + (24 if x == 1 else 0))
    grain = (x // 4 + 3*y) % 5 * 3
    if m == "panel" and face == "front":
        if edge < 3:
            return tint(("241315", "864929", "3d1b12")[edge], noise + grain)
        if 3 <= x <= 12 and y in (8, 11, 12):
            return tint("371911", noise)
    return tint("361915" if edge == 0 else "59291b", noise + grain)

for u, v, w, h, d, material in boxes:
    for face, a, b, width, height in (
        ("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
        ("left", 0, d, d, h), ("front", d, d, w, h),
        ("right", d + w, d, d, h), ("back", 2 * d + w, d, w, h),
    ):
        for y in range(height):
            for x in range(width):
                xy = (u + a + x, v + b + y)
                skin.putpixel(xy, pixel(material, face, x, y, width, height, xy))

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/hod"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "card_drawer.png")
glow.save(folder / "card_drawer_glow.png")
