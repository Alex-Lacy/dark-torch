from pathlib import Path
from random import Random

from PIL import Image

skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(73)
palette = dict(zip("0123456789rb*", [
    0x0e100b, 0x1e2016, 0x363926, 0x46492f, 0x54563a,
    0x666747, 0x767654, 0x898762, 0xa09e76, 0xc3ba88,
    0x5c2521, 0x9d4032, 0xed8851,
]))
palette = {key: tuple(value.to_bytes(3, "big")) for key, value in palette.items()}
luminous = "*"


def paint(x, y, rows):
    for j, row in enumerate(rows):
        for i, key in enumerate(row):
            if key != ".":
                color = palette[key]
                skin.putpixel((x + i, y + j), color)
                if key in luminous:
                    glow.putpixel((x + i, y + j), color)


def box(u, v, w, h, d, tones):
    """Wrap a mottled gradient around the four sides, with separate end caps."""
    for y in range(h):
        shade = int(tones[y * len(tones) // h])
        for x in range(2 * (w + d)):
            value = shade + rng.choice([-1, 0, 0, 0, 0, 1])
            skin.putpixel((u + x, v + d + y), palette[str(value)])
    for x in range(2 * w):
        for y in range(d):
            shade = tones[0 if x < w else -1]
            skin.putpixel((u + d + x, v + y), palette[shade])


# Split bark around hollow sockets and a broken row of teeth.
box(0, 0, 8, 8, 8, "66554433")
paint(8, 8, [
    "78765421",
    "65664215",
    "43554323",
    "10032001",
    "30*42*02",
    "64221354",
    "55000023",
    "34718142",
])
paint(16, 8, ["1466....", "2124....", "53112...", "..321122", "....3311", ".....r.."])
paint(24, 8, [".....4..", ".....21.", "....12..", "22111...", "1142....", ".r......"])
paint(8, 0, ["...4....", "...45...", "...45...", "....45..", "....14..",
             "....41..", ".....12.", "......21"])

# Dead flax torn open over ribs, with a cane running through the break.
box(32, 16, 8, 12, 4, "654443322223")
paint(36, 20, [
    "76411267",
    "65122155",
    "43216112",
    "13871187",
    "11213211",
    "38112176",
    "21145211",
    "12rb1376",
    "r3b*2112",
    "453r2123",
    "32.4211.",
    "2..3..12",
])
paint(48, 20, [
    "76.21.67", "6.7216.5", ".4212.45", "11282111",
    "31472143", "5318211.", ".2171.1.", "11261.21",
    ".3272.1r", "..121.2b", "...31...", "....2...",
])
for u in (0, 16):
    box(u, 16, 4, 12, 4, "665443344332")
    box(u, 32, 4, 12, 4, "222323223345")
    paint(u + 4, 20, ["78.6", "65.4", "4.3.", ".2.3", "2..2", "....",
                      ".56.", ".4.2", "....", "3.4.", "1.2.", "2.1."])
    paint(u + 4, 36, ["3.22", ".3..", "....", "2..4", ".4.5", "2.43",
                      "...2", "....", ".3..", "2.4.", "5.6.", "32.3"])
paint(16, 23, [".....62....", "....21.....", "11221...112", "43111111234", "...r..43..."])
paint(0, 39, ["...12......", "..121......", "111.2111111", "3..rb..33..", "...b*......"])

# The raised runner, thorns, hanging stem and fruit.
box(0, 48, 5, 1, 1, "3")
box(12, 48, 1, 2, 1, "83")
box(16, 48, 1, 4, 1, "5432")
box(20, 48, 1, 3, 1, "232")
box(24, 48, 2, 2, 2, "32")
paint(24, 50, ["rbbrrbbr", "rrbrrbrr"])
paint(26, 50, ["*b"])

out = Path("src/main/resources/assets/darktorch/textures/entity/netzach")
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "bramble_husk.png")
glow.save(out / "bramble_husk_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "bramble_husk.py"))
