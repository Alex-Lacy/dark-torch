"""Draw the porcelain arrow skin and emissive overlay."""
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
    if material == "silk":
        strand = (x + y) % 4
        return ["6c1721", "dd3220", "ff6533", "ffca50"][strand], strand > 0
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


box(0, 0, 1, 1, 2, "gold")
box(6, 0, 2, 2, 2, "ivory")
box(14, 0, 4, 4, 3, "ivory")
box(28, 0, 3, 3, 1, "gold")
box(36, 0, 2, 2, 11, "ivory")
box(62, 0, 3, 3, 1, "gold")
box(70, 0, 1, 1, 3, "gold")
box(78, 0, 1, 2, 4, "ivory")
box(88, 0, 1, 1, 3, "gold")
box(96, 0, 1, 2, 4, "ivory")
box(106, 0, 1, 1, 3, "gold")
box(114, 0, 1, 2, 4, "ivory")
box(0, 13, 1, 1, 3, "gold")
box(8, 13, 1, 2, 4, "ivory")
box(18, 13, 2, 2, 5, "silk")
box(32, 13, 2, 2, 5, "silk")
box(46, 13, 2, 2, 5, "silk")
box(60, 13, 2, 2, 5, "silk")
box(74, 13, 3, 3, 2, "gold")

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "porcelain_arrow.png")
glow.save(OUT / "porcelain_arrow_glow.png")
