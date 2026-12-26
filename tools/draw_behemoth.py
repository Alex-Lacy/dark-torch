"""Paint the shared quarry hide, exposed bones, eyes and muzzle of Behemoth."""
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/malkuth"
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(407)
pick = rng.randint


def stone(x0, y0, width, height, colors, metal=False):
    # Offset courses of scales, with chipped lower lips and mineral stains.
    palette = ["#" + c for c in colors.split()]
    tile = Image.new("RGBA", (width, height), palette[1])
    pen = ImageDraw.Draw(tile)
    for y in range(-12, height, 11 if not metal else 19):
        x = -pick(1, 19)
        while x < width:
            w = pick(8, 21) if not metal else pick(4, 10)
            top = y + pick(-2, 2)
            tone = pick(2, 4)
            for dx in range(w):
                a = top + abs(dx - w // 2) // 4 + pick(0, 1)
                b = y + (21 if metal else 13)
                pen.line((x + dx, a, x + dx, b), palette[1])
                if dx:
                    pen.line((x + dx, a + 1, x + dx, b), palette[tone])
                    pen.point((x + dx, a + 1), palette[tone + 1])
                if dx == 1 or pick(0, 9) == 0:
                    pen.line((x + dx, a, x + dx, a + pick(1, 6)), palette[0 if dx == 1 else 2])
            x += w
    for _ in range(width * height // 10):
        x, y = pick(0, width - 1), pick(0, height - 1)
        pen.rectangle((x, y, x + pick(0, 2), y + pick(0, 1)), rng.choice(palette[1:6]))
    for _ in range(width * height // 380):
        x, y = pick(0, width - 1), pick(0, height - 1)
        for j in range(pick(4, 15)):
            pen.line((x, y, x + 1, y), palette[0])
            if pick(0, 3):
                pen.point((x + 2, y), palette[6 if j < 3 else 5])
            x += rng.choice([-1, 0, 0, 1])
            y += 1
    skin.paste(tile, (x0, y0))


stone(0, 0, 256, 132, "191f20 262c2c 333939 404441 504e45 67604c 967044")
stone(0, 132, 128, 80, "493327 75502d 986738 b88343 ce9e56 eac57c ffe4a2", True)
stone(128, 132, 128, 80, "15191c 23282c 363e42 495357 606967 878e82 b9baa0", True)
stone(80, 212, 144, 44, "140e0d 271816 37221c 452b23 51332b 684438 996347")
draw = ImageDraw.Draw(skin)
light = ImageDraw.Draw(glow)
draw.rectangle((0, 212, 71, 244), "#201d18")
# Three sleepy amber slits on either side. Both 24-wide side faces share the design.
for start in (0, 36):
    for x in (start + 4, start + 12, start + 20):
        draw.rectangle((x - 3, 237, x + 3, 243), "#51391e")
        draw.rectangle((x - 3, 238, x + 3, 242), "#100f0c")
        for pen in (draw, light):
            pen.rectangle((x - 2, 239, x + 2, 240), "#ffa12e")
            pen.line((x - 1, 240, x + 1, 240), "#fff3ab")
            pen.point((x, 239), "#793309")

skin.save(out / "behemoth.png")
glow.save(out / "behemoth_glow.png")
