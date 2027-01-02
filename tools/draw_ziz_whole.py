"""Storm plumage and ochre scales for the distant Ziz."""
from pathlib import Path
from PIL import Image, ImageDraw

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chesed"
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
paint = ImageDraw.Draw(skin)
light = ImageDraw.Draw(glow)


def ramp(colors):
    return ["#" + c for c in colors.split()]


storm = ramp("262c35 373f4a 434d57 5f6c78 7d8b97")
pale = ramp("59636b 7f8a92 a3adb3 c4ccd0 e2e7e8")
night = ramp("0e1014 181c22 262c35 373f4a 4d5863")
scales = ramp("39291e 57412d 785937 987549 b58c55")
gold = ramp("5a3a0e 8e6018 c08a26 e2b448 f6dc8c")


def field(x, y, w, h, palette, pattern):
    # Distribute the remainder across the tiles to keep every mark at least 3 px.
    for j in range(h // 3):
        for i in range(w // 3):
            a, b = x + i * w // (w // 3), y + j * h // (h // 3)
            c, d = x + (i + 1) * w // (w // 3), y + (j + 1) * h // (h // 3)
            paint.rectangle((a, b, c - 1, d - 1), palette[pattern(i, j)])


def plumage(i, j):
    row = j // 4
    col = (i + 2 * row) % 5
    edge = abs(col - 2) // 2
    shade = (i // 5 + row * 3) % 3
    return (2, 2 + shade // 2, 3 + shade // 2, 1)[(j + edge) % 4]


# All boxes of a coat share a continuous swatch, including the top and end faces.
field(0, 0, 168, 89, storm, plumage)
field(0, 89, 168, 84, pale, plumage)
field(0, 173, 168, 83, night, plumage)
field(168, 0, 88, 70, scales, lambda i, j: (1, 3, 2)[j % 3] + int(i % 4 == 1))
field(168, 70, 88, 26, gold, lambda i, j: max(0, min(4, 7 - j)))
field(168, 96, 88, 26, night, lambda i, j: max(0, 3 - j // 2))

# Pinions run down local Y. Both long faces carry a light shaft and a dark end.
field(168, 162, 50, 94, storm, lambda i, j: max(0, (2, 3, 2, 1)[(j + i) % 4] - j // 12))
for x in (171, 187):
    paint.rectangle((x, 172, x + 2, 211), storm[4])
paint.rectangle((168, 218, 217, 255), night[1])

field(168, 122, 88, 40, pale, plumage)
paint.rectangle((168, 140, 235, 148), night[1])
for x in (178, 209):
    iris = (x - 4, 141, x + 4, 149)
    pupil = (x - 1, 144, x + 1, 146)
    paint.rectangle(iris, "#ffda88")
    light.rectangle(iris, "#ffda88")
    paint.rectangle(pupil, "#100f0c")
    light.rectangle(pupil, (0, 0, 0, 0))

skin.save(OUT / "ziz_whole.png")
glow.save(OUT / "ziz_whole_glow.png")
