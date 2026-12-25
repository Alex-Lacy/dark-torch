from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)


def paint(u, v, rows):
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c == ".":
                continue
            point = (u + x, v + y)
            color = bytes.fromhex(palette[c])
            skin.putpixel(point, (*color, 255))
            if c in lights:
                glow.putpixel(point, (*color, 255))


palette = dict(k="33151b", b="732323", r="ac3620", c="d55424", o="ff9139",
               g="ffda70", h="fffacd", t="f3ad68", d="572027")
lights = "gh"

# Saddle markings narrow to a line of sparks down the spine.
for i in range(17):
    u, v = i % 6 * 20, i // 6 * 10
    w = 1 if i == 0 else 2 if i < 4 or i > 14 else 3
    paint(u, v, ["r" * (10 + 2*w)] * (5+w))
    top = ["crc", "bob", "dgd", "bob", "crc"] if i % 3 else ["oco", "coc", "rgr", "coc", "oco"]
    paint(u+5, v, [row[1:] if w == 2 else row[:w] for row in top])
    paint(u+5+w, v, ["t"*w, "c"*w, "t"*w, "t"*w, "c"*w])
    flank = ["cbrbc", "rckcr", "ottto"] if w == 3 else ["crbrc", "totot"][:w]
    paint(u, v+5, flank)
    paint(u+5+w, v+5, flank)

# Cheeks, dark eye stripe, nostrils and raised orbital ridges.
paint(0, 32, ["r"*18]*7)
paint(4, 32, ["coroc", "rbgbr", "cbrbc", "occco"])
paint(0, 36, ["crbccoooccbcrrcccr", "dkhkgbbbgkhkddbbbd", "ttocctttccottcrrrc"])
paint(20, 32, ["c"*12]*5)
paint(23, 32, ["oto", "crc", "bcb"])
paint(20, 35, ["rcckckccrrrr", "ttotootttrrr"])
for x in (36, 46):
    paint(x, 32, ["o"*8, "c"*8, "o"*8, "crcotcrc"])
paint(60, 32, ["t"*4, "h"*4, "g"*4])
paint(68, 32, ["b"*14]*4 + ["ttttooottttccc"])

skin.save(OUT / "fiery_serpent.png")
glow.save(OUT / "fiery_serpent_glow.png")
