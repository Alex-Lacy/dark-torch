"""Paint the five furnace palettes, trailing flames and eyes of the Lesser Ophanim."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
PALETTES = [
    "280f10 691412 ba1710 f52b13 ff6340 ffad70 fff5cf",
    "331705 852607 c23804 f95e05 ff9822 ffd14a ffface",
    "0c2835 23506b 3486ac 55bcdf 8eeeff c8ffff ffffff",
    "361c06 874207 c57700 f8af04 ffdb24 fff478 fffff1",
    "052320 065047 007760 02ba83 1affa9 74ffcc e5fff5",
]
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(431)


def pixel(x, y, color, lit):
    skin.putpixel((x, y), color)
    if lit:
        glow.putpixel((x, y), color)


def paint(u, v, w, h, d, palette, fire=None):
    # Uneven pools of heat wrap across the tread and down both faces of each link.
    peak = rng.randrange(w)
    heat = [max(1, rng.choice([4, 5, 6, 7]) - abs(i - peak)) for i in range(w)]
    for side, (x, y, width, height) in enumerate([
        (d, 0, w, d), (d + w, 0, w, d),
        (0, d, d, h), (d, d, w, h), (d + w, d, d, h), (2*d + w, d, w, h),
    ]):
        for j in range(height):
            for i in range(width):
                k = w - 1 - i if side == 5 else i
                if fire is not None:
                    level = fire + rng.choice([-1, 0, 0, 1]) + j
                else:
                    column = heat[min(k, w - 1)]
                    level = column + rng.choice([-2, -1, 0, 0, 1])
                    if side in (3, 5) and j == h - 1 and h > 1:
                        level -= rng.randrange(3)
                    if side == 1:
                        level -= 1
                level = max(0, min(6, level))
                pixel(u + x + i, v + y + j, palette[level], level >= 3 or fire is not None)


def eye(v, palette):
    # Only the outward faces carry the almond. Leave the corners and box sides clear.
    pattern = ["..000..", ".04440.", "0640460", ".04440.", "..000.."]
    for u in (201, 209):
        for j, line in enumerate(pattern):
            for i, c in enumerate(line):
                if c != ".":
                    pixel(u + i, v + 1 + j, (255, 174, 32, 255) if c == "4" else palette[int(c)], c != "0")


for kind, colors in enumerate(PALETTES):
    palette = [(*bytes.fromhex(c), 255) for c in colors.split()]
    v = 48 * kind
    eye(v, palette)
    for i in range(8):
        u, depth = 24 * i, 2 + i % 2
        outer = 2
        if kind == 1 or (kind == 0 and i % 2 == 0):
            outer = 3
        if kind == 4 or (kind == 2 and i % 2):
            outer = 1
        paint(u, v, 7, outer, depth, palette)
        if kind in (2, 3):
            paint(u, v + 8, 5, 1 if kind == 3 else 2, depth, palette)
            paint(u, v + 16, 3, 1, depth, palette)
        else:
            paint(u, v + 16, 4, 3 if kind == 4 else 2, depth, palette)
        paint(u, v + 24, 3, 2, 2, palette, 4)
        paint(u, v + 32, 2, 2, 1, palette, 3)
        paint(u, v + 40, 1, 1 + (i * 3 + kind) % 4 // 2, 1, palette, 2)

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "lesser_ophan.png")
glow.save(OUT / "lesser_ophan_glow.png")
