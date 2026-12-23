"""Paint the forged links and their emissive inlay. Run from the project root."""
from pathlib import Path

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
# Scale, oxidised edge, hot metal, fire, incandescent heart.
PALETTES = [
    "320f18 87201c ef2920 ff5940 fff1bd",
    "401906 943507 da5104 ff9020 fff6a1",
    "133141 42758b 78cfe7 cefcff ffffff",
    "492308 a75c0c e59e10 ffda25 fffff1",
    "062e2c 096054 08a37a 1efab9 c5ffde",
]
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)


def paint(u, v, w, h, d, palette, flame=False):
    # Unfold in Minecraft box order, including both end caps and the inside tread.
    for side, (x, y, width, height) in enumerate([
        (d, 0, w, d), (d + w, 0, w, d),
        (0, d, d, h), (d, d, w, h), (d + w, d, d, h), (2*d + w, d, w, h),
    ]):
        for j in range(height):
            for i in range(width):
                if flame:
                    heat = 2 if w == 1 else 3 + (j + i) % 2
                elif side < 2:
                    heat = 1 + side if (j == 0 and d == 3) or j == d - 1 else 3 + i % 2
                elif side in (2, 4):
                    heat = 1 + j
                elif j == h - 2:
                    heat = 4 if 0 < i < w - 1 else 3
                elif j == 0:
                    heat = 1 if i in (1, w - 2) else 0
                else:
                    heat = (i + d) % 3
                pos = (u + x + i, v + y + j)
                skin.putpixel(pos, palette[heat])
                if heat >= 3 or flame:
                    glow.putpixel(pos, palette[heat])


for row, colors in enumerate(PALETTES):
    palette = [bytes.fromhex(c) for c in colors.split()]
    palette = [(*rgb, 255) for rgb in palette]
    v = 16 * row
    for u, w, h in [(0, 7, 3), (22, 4, 2), (40, 8, 2), (64, 5, 2), (82, 3, 2)]:
        paint(u, v, w, h, 2, palette)
        paint(u, v + 8, w, h, 3, palette)
    paint(98, v, 2, 2, 1, palette, True)
    paint(108, v, 1, 1, 1, palette, True)

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "lesser_ophan.png")
glow.save(OUT / "lesser_ophan_glow.png")
