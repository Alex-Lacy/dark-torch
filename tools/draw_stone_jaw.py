"""Draw the stone jaw skin and emissive overlay."""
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
    if material == "stone":
        vein = (x + 2 * y + side) % 9
        return ["302f34", "504d4a", "696767", "89857e"][0 if vein == 0 else 1 + grain % 3], False
    if material == "panel" and w == 12 and x in (1, 10):
        return GOLD[3 if y in (1, 4) else 1], True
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


box(0, 0, 16, 2, 14, "stone")
box(60, 0, 14, 2, 12, "stone")
box(0, 16, 15, 1, 13, "gold")
box(56, 16, 12, 1, 10, "stone")
box(0, 30, 14, 3, 3, "gold")
box(34, 30, 12, 6, 2, "panel")
box(62, 30, 13, 1, 3, "gold")
box(94, 30, 10, 2, 4, "ivory")
box(0, 38, 8, 1, 6, "gold")
box(28, 38, 4, 1, 6, "ivory")
box(48, 38, 2, 6, 1, "gold")
box(54, 38, 6, 2, 1, "gold")
box(68, 38, 2, 3, 3, "ivory")
box(78, 38, 2, 3, 3, "ivory")
box(88, 38, 14, 3, 3, "gold")
box(0, 45, 12, 6, 2, "panel")
box(28, 45, 13, 1, 3, "gold")
box(60, 45, 10, 2, 4, "ivory")
box(88, 45, 8, 1, 6, "gold")
box(0, 53, 4, 1, 6, "ivory")
box(20, 53, 2, 6, 1, "gold")
box(26, 53, 6, 2, 1, "gold")
box(40, 53, 2, 3, 3, "ivory")
box(50, 53, 2, 3, 3, "ivory")

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "stone_jaw.png")
glow.save(OUT / "stone_jaw_glow.png")
