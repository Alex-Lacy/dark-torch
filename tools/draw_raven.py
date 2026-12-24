from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (64, 64))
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


# Cold blue sheen along the leading edges, warm ivory eyes.
palette = dict(k="080c12", b="111923", d="1e303e", s="334c5d",
               l="547385", a="86a8ac", e="fff4ba", m="472820")
lights = "e"

paint(0, 0, ["d"*20]*10)
paint(6, 0, ["ssss", "lsls", "sdsd", "dsds", "bdbd", "dbdb"])
paint(0, 6, ["ssdsdslslsdsdsssdsds", "dddbdbdsdsbdbdddbdbd",
             "bbkbkbdbdbbkbkbbkbkb", "kkkkkbbdbdbkkkkkkkkk"])

paint(20, 0, ["b"*16]*8)
paint(24, 0, ["laal", "lssl", "ssds", "dsds"])
paint(20, 4, ["dslssllsslsdssds", "bkekdbbdkekbbdbd",
              "dbkkkbbkkkbdbsds", "bdbbbddbbbdbdbdb"])
paint(36, 0, ["s"*10]*3 + ["dslsslsdbk"])
paint(39, 0, ["ll", "ss", "dd"])
paint(46, 0, ["ssss", "bkbb"])
paint(50, 0, ["m"*10]*3 + ["kkbbbbkkkk"])
paint(0, 11, ["b"*10]*2 + ["dslslsdsbb", "bdssdsdbkb", "kbdbdbbkkk"])

paint(12, 11, ["b"*14]*5)
paint(16, 11, ["sds", "dsd", "bdb", "kbk"])
paint(26, 11, ["d"*8]*3 + ["b"*8])
paint(36, 11, ["bdbd", "bsbs", "bdbd", "bdbd", "bbbb"])
paint(42, 11, ["d"*8]*3 + ["bbsksbbk"])

# Both wings share the same rows of overlapping coverts.
paint(0, 20, ["s"*14]*6)
paint(0, 26, ["dsslalslalssds", "bsdsldddlsdsbd",
              "kbdbdsdsdbdbkb", "kkbkbdbdbkbkkk"])
paint(16, 20, ["b"*10]*4 + ["bdslslsdbb", "kbdsdsdbkk", "kkbdbdbkkk"])

skin.save(OUT / "raven.png")
glow.save(OUT / "raven_glow.png")
# The ones that get into the dead have a fire in their eyes.
unkind = glow.copy()
for x in range(unkind.width):
    for y in range(unkind.height):
        if unkind.getpixel((x, y))[3]:
            unkind.putpixel((x, y), (255, 74, 24, 255))
unkind.save(OUT / "raven_unkind_glow.png")
