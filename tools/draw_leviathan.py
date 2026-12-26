"""Paint interlocking scutes, worn silver edges and dawn-coloured eyes."""
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

out = Path("src/main/resources/assets/darktorch/textures/entity/yesod")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(27)
ink = ImageDraw.Draw(skin)
light = ImageDraw.Draw(glow)
sea = ["#080e19", "#101929", "#172638", "#20364a", "#2b4859",
       "#3e616f", "#60818b", "#91afb0", "#c6d9ce", "#f6efce"]


def paint(x, y, w, h, pattern):
    for j in range(h):
        for i in range(w):
            tone = pattern(i, j)
            if rng.randrange(9) == 0:
                tone += rng.choice([-1, 1])
            ink.point((x+i, y+j), sea[max(0, min(tone, 9))])


def scales(x, y):
    row = y // 7
    edge = (y + abs((x + 6 * row) % 12 - 6) // 2) % 7
    return [1, 2, 2, 3, 3, 4, 5][edge] - (y > 65)


def shield(x, y):
    # Nested chevrons on the top, with a pale axial ridge.
    if y < 32:
        d = abs(x - 54)
        band = (y + d // 2) % 13
        return 7 - d if d < 3 else [2, 3, 3, 3, 4, 4, 4, 4, 5, 5, 6, 7, 1][band]
    return [7, 6, 5, 4, 4, 4, 3, 3, 3, 2, 2, 2, 1, 1][y-32]


def ribs(x, y):
    d = (x + y // 4) % 30
    return 2 + (d // 8) + (d in (25, 26, 27)) * 2 - (y > 52)


paint(0, 0, 180, 88, scales)
paint(0, 88, 156, 46, shield)
paint(176, 88, 80, 64, ribs)
paint(184, 0, 64, 70, lambda x, y: 3 + (x % 8 < 2) + 3 * (y < 25) - y // 30)
paint(0, 179, 224, 77, lambda x, y: scales(x, y) + (y > 65))
paint(96, 152, 126, 26, lambda x, y: 0)
paint(56, 136, 18, 15, lambda x, y: 6 + y // 5)
for x in (184, 216):
    ink.polygon([(x, 22), (x+6, 22), (x+2, 48), (x, 57)], fill=sea[7])
    for j in range(4):
        y = 26 + j * 6
        ink.line((x+7, y+3, x+17-j, y), fill=sea[6], width=2)
        light.line((x+8, y+2, x+13-j, y+1), fill="#84bfbe")

# The same lamp is seen on either side of the skull.
ink.rectangle((0, 136, 49, 163), fill=sea[0])
for x in (0, 25):
    for i in range(18):
        r = min(i, 17-i, 4)
        for j in range(-r, r+1):
            colour = "#ffa04d" if abs(j) == r else "#ffe59c"
            if i in (8, 9) and abs(j) < 4:
                colour = sea[0]
            else:
                if i in (6, 7) and j in (-2, -1):
                    colour = "#fffde3"
                light.point((x+i, 158+j), fill=colour)
            ink.point((x+i, 158+j), fill=colour)

paint(0, 163, 38, 15, lambda x, y: 3 + (y == 9))
ink.rectangle((11, 173, 16, 176), fill=sea[0])
ink.line((12, 177, 15, 177), fill=sea[5])

skin.save(out / "leviathan.png")
glow.save(out / "leviathan_glow.png")
