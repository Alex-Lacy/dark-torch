from pathlib import Path
from random import Random

from PIL import Image

skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(73)
palette = dict(zip("0123456789*+", [
    (29, 28, 54), (57, 54, 89), (88, 86, 126), (118, 116, 150),
    (150, 150, 184), (169, 172, 203), (184, 186, 214), (204, 207, 232),
    (221, 224, 244), (238, 240, 252), (243, 255, 255), (153, 202, 255),
]))
luminous = "*+"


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


# A dark horizon under the brow, with falling streaks of silver.
box(0, 0, 8, 8, 8, "88877654")
paint(8, 8, [
    "89888998",
    "98998768",
    "87688578",
    "66577456",
    "10145101",
    "+*+34+*+",
    "38556384",
    "37445273",
])
paint(16, 8, ["..9.....", "68......", "56......", "45......",
             "125.....", "246.....", "57......", "46......"])
paint(24, 8, ["...98...", "..9898..", ".98668..", ".86789..",
              "..789...", "...7....", "...6....", "...4...."])
# Inner jaw revealed when the head rises.
box(32, 0, 8, 8, 8, "21111136")
paint(40, 8, ["01111110", "10000001", "10000001", "10000001",
              "10000001", "20000002", "47555574", "67788776"])

# Ripples converge around a bright chip of moonstone.
box(32, 16, 8, 12, 4, "457887765544")
paint(36, 20, [
    "43322334",
    "76433467",
    "98644689",
    "89755798",
    "68966986",
    "578++875",
    "467**764",
    "35687653",
    "44576544",
    "55465455",
    "65545556",
    "46533564",
])
paint(48, 20, [
    "65433456", "87644678", "98755789", "89866898",
    "78977897", "67899876", "56788765", "45677654",
    "34566543", "53455435", "64344346", "56433465",
])

# The tide breaks at different heights on each limb.
for u, level in [(0, 20), (16, 18), (8, 22), (24, 21)]:
    box(u, 16, 2, 30, 2, "887777665544334")
    paint(u, 18 + level, [
        "..8.....", ".78...7.", "78*7.786", "86587856",
        "54668545", "33645333", "23433322",
    ])
    paint(u, 46, ["33444343", "22232322"])

# Stepped crescent and the two chips drifting off its lower point.
box(0, 48, 2, 3, 1, "878")
paint(0, 49, ["+*97*+", "+*87*+", "+*97*+"])
box(6, 48, 2, 1, 1, "8")
paint(6, 49, ["+*98*+"])
box(12, 48, 3, 1, 1, "8")
paint(12, 49, ["+**+7**+"])
box(20, 48, 1, 1, 1, "7")
paint(20, 49, ["+*+*"])
box(24, 48, 1, 2, 1, "87")
paint(24, 49, ["9*9*", "7+7+"])

out = Path("src/main/resources/assets/darktorch/textures/entity/yesod")
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "pale_enderman.png")
glow.save(out / "pale_enderman_glow.png")
