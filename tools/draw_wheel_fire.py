"""Draw the wheel fire skin and emissive overlay."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chokmah"
skin = Image.new("RGBA", (128, 64))
glow = Image.new("RGBA", skin.size)

FIRE = ["951d0b", "e43c0e", "ff7413", "ffb62a", "fff28a", "ffffdc"]
EYE = [
    "011110",
    "124421",
    "450045",
    "430035",
    "123321",
    "011110",
]


def pixel(material, side, x, y, w, h):
    if material == "iris" and side == 3:
        color = ["3c120c", "ff5d0e", "fff472", "ffad12", "fffddb", "ffffdb"]
        if x in (2, 3) and y in (2, 3):
            return "140d0b", False
        return color[int(EYE[y][x])], True
    heat = (x * 3 + y * 7 + side) % 5
    if material == "rim":
        if side == 3:
            return FIRE[4 if x in (1, 2) else 2], True
        return FIRE[heat], heat > 0
    if material == "iris":
        return FIRE[1 + heat // 2], True
    distance = y if side < 2 else (x if side in (2, 4) else 3)
    return FIRE[max(0, 4 - distance + heat // 3)], True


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


box(0, 0, 6, 6, 5, "iris")
box(22, 0, 4, 4, 3, "fire")
box(36, 0, 2, 2, 3, "fire")
box(46, 0, 4, 1, 3, "rim")
box(60, 0, 2, 2, 4, "fire")
box(72, 0, 4, 1, 3, "rim")
box(86, 0, 4, 1, 3, "rim")
box(100, 0, 2, 2, 2, "fire")
box(108, 0, 4, 1, 3, "rim")
box(0, 11, 4, 1, 3, "rim")
box(14, 11, 2, 2, 4, "fire")
box(26, 11, 4, 1, 3, "rim")
box(40, 11, 4, 1, 3, "rim")
box(54, 11, 2, 2, 2, "fire")
box(62, 11, 4, 1, 3, "rim")

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "wheel_fire.png")
glow.save(OUT / "wheel_fire_glow.png")
