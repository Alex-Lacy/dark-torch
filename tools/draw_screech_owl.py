"""Draw the screech owl's box UVs and two points of eyeshine."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/malkuth"
skin = Image.new("RGBA", (128, 64))
glow = Image.new("RGBA", skin.size)
palette = dict(zip("ABCDEFGHIJ", (
    "#3c3440", "#f8f3e8", "#27222c", "#e8dfd0", "#9d9390",
    "#0c0810", "#ffde92", "#7d6e68", "#4a3f42", "#211b20",
)))
palette.update({"p": "#463946", "s": "#302733", "m": "#655360",
                "l": "#897480", "b": "#b29b96", "a": "#998791", "c": "#b5a4a9"})


def fill(x, y, w, h, color):
    skin.paste(palette[color], (x, y, x + w, y + h))


def pattern(x, y, *rows):
    for dy, row in enumerate(rows):
        for dx, color in enumerate(row):
            if color != ".":
                fill(x + dx, y + dy, 1, 1, color)


def coat(u, v, w, h, d, color, top, underside):
    fill(u, v + d, 2 * (w + d), h, color)
    fill(u + d, v, w, d, top)
    fill(u + d + w, v, w, d, underside)


# Mantle and nape. The pale points fall in pairs down the back.
coat(0, 0, 11, 10, 9, "p", "m", "s")
pattern(29, 9,
        "mmmmmmmmmmm",
        "pmmmmmmmmmp",
        "ppmmmlmmmpp",
        "pppmmmmmppp",
        "ppppmmmpppp",
        "ppbppmppbpp",
        "ppbpppppbpp",
        "pppppbppppp",
        "sspppbpppss",
        "ssspppppsss")
coat(0, 19, 9, 5, 8, "p", "p", "s")
coat(34, 19, 7, 4, 6, "s", "p", "s")
# Plain sides on the shoulder feathers where the wings fold against them.
coat(0, 42, 12, 6, 6, "p", "p", "p")
pattern(24, 48,
        "mmmmmmmmmmmm",
        "ppmmmmmmmmpp",
        "pppmmllmmppp",
        "ppppmmmmpppp",
        "pppppmmppppp")

# The front faces meet at the waist. Continue the bars across the seam.
pattern(10, 11,
        "ppacccmpp",
        "pmccacccm",
        "ammcccmmc",
        "mcacccacm",
        "acccmmcca",
        "pcccacccl",
        "mmmaaammp",
        "paaaaaaam")
pattern(8, 27, "maaaaaaam", "paaaaaaap", "paammmaap", "pmaalaamp", "ppmaaampp")
pattern(40, 25, "mmaaamm", "pmmllmp", "ppmmppp", "sppppps")
coat(114, 0, 5, 7, 1, "s", "p", "C")
for x in (115, 121):
    pattern(x, 1, "ppppp", "ppppp", "ppppp", "mspsm", "mspsm", "sspss", "CCsCC")

# Keep the original disc, beak and eye lights.
coat(40, 0, 10, 9, 8, "p", "p", "s")
coat(76, 0, 8, 2, 7, "m", "p", "p")
# Sweep the rim of the disc back towards the crown.
for y, width in enumerate((1, 2, 2, 2, 2, 2, 1, 1)):
    for x in (48 - width, 58):
        fill(x, 8 + y, width, 1, "m")
    if 1 <= y <= 6:
        for x in (47, 58):
            fill(x, 8 + y, 1, 1, "b")
pattern(66, 8, "mmppppppmm", "mmmppppmmm", "pmmmppmmmp",
        "ppmmppmmpp", "pppppppppp", "pppppppppp",
        "spppppppps", "sssppppsss", "ssssssssss")
pattern(48, 8,
        "ABBBCCDDDA", "BBBBCCBDBB", "DEEEDBEEEB",
        "BFFFDDFFFB", "BFGFDDFGFD", "BEFEDDEFEB",
        "BBDBDDBBBB", "BBBBDDBBBB", "AABAAAADAA")
pattern(106, 0, "..HHJI..", "..HHJJ..", "HHHHHHII",
        "HHHHHHIH", "JIIIJJJJ", "HHHHHHIH")
for x in (50, 55):
    glow.paste(palette["G"], (x, 12, x + 1, 13))

# Both wings share a symmetric pattern across the span.
coat(82, 19, 8, 2, 11, "p", "m", "s")
pattern(93, 19,
        "llllllll", "lmmmmmml", "mmmmmmmm", "mmmmmmmm",
        "pmmppmmp", "pppppppp", "ppbppbpp",
        "ppbppbpp", "pppppppp", "sppsspps", "ssssssss")
for u, width, depth in ((0, 12, 4), (32, 11, 4), (62, 9, 3)):
    coat(u, 34, width, 2, depth, "s", "p", "s")
    fill(u + depth, 34 + depth - 1, width, 1, "C")
    for x in (u + depth + 2, u + depth + width - 4):
        fill(x, 34, 2, depth - 1, "m")

coat(86, 34, 3, 5, 3, "p", "s", "H")
coat(98, 34, 3, 1, 3, "H", "H", "I")
for u in (110, 118):
    coat(u, 34, 1, 1, 3, "E", "b", "H")
coat(110, 39, 1, 1, 2, "I", "H", "J")

skin.save(OUT / "screech_owl.png")
glow.save(OUT / "screech_owl_glow.png")
