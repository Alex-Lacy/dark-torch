"""Paint the Locust cube nets at one pixel per model unit."""
from pathlib import Path

from PIL import Image, ImageColor

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (32, 32))
glow = Image.new("RGBA", skin.size)


def pixel(x, y, color, lit=False):
    rgb = ImageColor.getrgb("#" + color)
    skin.putpixel((x, y), rgb)
    if lit:
        glow.putpixel((x, y), rgb)


def band(u, v, w, h, colors):
    rows = colors.split()
    for y in range(h):
        for x in range(w):
            pixel(u+x, v+y, rows[y % len(rows)])


band(0, 0, 14, 7, "74643a 433726 302920 433726 b49349 50422b 241e19")
band(16, 0, 10, 5, "987740 594626 33281f 554126 241b17")
band(26, 0, 6, 2, "b08845 693627")
for x in (17, 18, 20, 21):
    pixel(x, 3, "e68a26", True)
band(0, 8, 12, 6, "977337 372b1c")
band(14, 8, 6, 3, "513d25 302319 191818")
band(22, 8, 6, 3, "a98843 392818 392818")
band(0, 26, 10, 6, "ba8842 604127 594323 916a30 9d612c 372419")
band(12, 25, 4, 7, "4b301d 9c5a26 684021 392818")
band(18, 26, 4, 4, "694523 473323 291c16")

# Repeat the ochre veins across both faces of the flight membrane.
for i, row in enumerate(("a....", "ka...", "bka..", "bbaa.", "bkbaa", "kbaba", "..bka")):
    for j, tone in enumerate(row):
        if tone != ".":
            color = dict(a="ca994e", b="887344", k="493921")[tone]
            for x in (7+j, 12+j):
                pixel(x, 16+i, color)
pixel(7, 23, "493921")

skin.save(out / "locust.png")
glow.save(out / "locust_glow.png")
