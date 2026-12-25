"""Draw the angel arrow skin and emissive overlay."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/tiferet"
skin = Image.new("RGBA", (128, 64))
glow = Image.new("RGBA", skin.size)

GOLD = ["82461e", "be7625", "eca937", "ffda62", "fff4be"]
IVORY = ["988a7c", "c1b6a4", "dfd7c8", "f7f2e7", "fffdf6"]


def pixel(material, side, x, y, w, h):
    grain = (x * 17 + y * 31 + side * 7 + x * y) % 13
    edge = min(x, y, w - 1 - x, h - 1 - y)
    if material == "gold":
        tone = 4 if grain < 2 else (1 if y == h - 1 and h > 1 else 2 + grain % 2)
        return GOLD[tone], tone >= 2
    # A gilt fracture crosses the warm porcelain.
    if w >= 5 and x == w // 2 + (y + side) // 2 - h // 4:
        return GOLD[2 + y % 2], True
    tone = 1 if edge == 0 and min(w, h) > 2 else 2 + (grain < 5)
    return IVORY[tone], grain == 0


def box(u, v, w, h, d, material):
    # Unfold the lid, underside and four walls in ModelPart order.
    for side, (ox, oy, width, height) in enumerate((
        (d, 0, w, d), (d + w, 0, w, d),
        (0, d, d, h), (d, d, w, h), (d + w, d, d, h), (2 * d + w, d, w, h),
    )):
        for j in range(height):
            for i in range(width):
                color, lit = pixel(material, side, i, j, width, height)
                point = (u + ox + i, v + oy + j)
                skin.putpixel(point, (*bytes.fromhex(color), 255))
                if lit:
                    glow.putpixel(point, skin.getpixel(point))


box(0, 0, 1, 1, 3, "gold")
box(8, 0, 3, 2, 4, "ivory")
box(22, 0, 5, 3, 5, "ivory")
box(42, 0, 4, 4, 2, "gold")
box(54, 0, 3, 3, 18, "ivory")
box(96, 0, 4, 4, 2, "gold")
box(0, 21, 1, 2, 11, "gold")
box(24, 21, 2, 1, 10, "ivory")
box(48, 21, 2, 1, 9, "ivory")
box(70, 21, 1, 3, 9, "gold")
box(90, 21, 1, 2, 7, "ivory")
box(106, 21, 3, 1, 6, "ivory")
box(0, 34, 1, 2, 11, "gold")
box(24, 34, 2, 1, 10, "ivory")
box(48, 34, 2, 1, 9, "ivory")
box(70, 34, 1, 3, 9, "gold")
box(90, 34, 1, 2, 7, "ivory")
box(106, 34, 3, 1, 6, "ivory")

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "angel_arrow.png")
glow.save(OUT / "angel_arrow_glow.png")
