"""Paint the Canopy Weaver's bark, broken seed case and amber ocelli."""
from pathlib import Path
from random import Random
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(710)
bark = "161e20 24302f 354440 495b51 637467 82917a a3ae8c c9c9a0".split()
ivory = "2d2822 494234 6d6047 907d57 b69f70 d1bf87 eadba3 fff5c8".split()


def paint(u, v, w, h, d, tone, palette=bark):
    # Paint each face separately so the grain follows its longest axis.
    for dx, dy, a, b in [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
                         (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]:
        horizontal = a > b
        for i in range(min(a, b)):
            shade = rng.choice([-1, 0, 0, 1])
            for j in range(max(a, b)):
                if rng.random() < .27:
                    shade = rng.choice([-2, -1, 0, 0, 1])
                x, y = (j, i) if horizontal else (i, j)
                rim = int(y == 0) - int(y == b-1 and b > 2)
                fleck = 2 if rng.random() < .055 else 0
                index = max(0, min(7, tone + shade + rim + fleck))
                skin.putpixel((u+dx+x, v+dy+y), tuple(bytes.fromhex(palette[index])) + (255,))


for box in [(0,0,10,8,12,2), (48,0,8,10,9,3), (0,24,12,12,14,3),
            (56,24,10,10,19,2), (0,54,8,14,8,1), (36,54,6,6,5,4),
            (60,54,2,2,6,5,ivory), (80,54,3,4,14,4), (88,0,1,2,6,5,ivory),
            (0,80,8,9,8,2), (36,80,10,5,6,2), (72,80,6,5,5,4,ivory),
            (96,80,2,5,6,5,ivory), (0,100,2,9,3,4), (12,100,1,5,1,6,ivory),
            (20,100,3,4,7,2), (42,100,2,2,7,5,ivory), (0,116,16,3,3,3),
            (40,116,5,4,4,4), (60,116,7,2,2,5,ivory), (60,100,21,2,2,4),
            (80,116,7,1,1,5,ivory)]:
    paint(*box)


def motif(x, y, rows):
    colors = dict(k="121a19", m="818e69", b="dfcd93", a="ff982d", w="ffef97")
    for j, row in enumerate(rows):
        for i, char in enumerate(row):
            if char in colors:
                pixel = tuple(bytes.fromhex(colors[char])) + (255,)
                skin.putpixel((x+i, y+j), pixel)
                if char in "aw":
                    glow.putpixel((x+i, y+j), pixel)


motif(42, 86, ["mbmkkkkmbm", "akkkkkkkka", "kkwwkkwwkk", "akaakkaaka", "mkkkkkkkkm"])
motif(77, 85, ["kbaabk", "kkbbkk", "mkaakm", "bkbbkb", "mbkkbm"])
for x in (8, 16):
    motif(x, 54, ["mmbbbbmm", "mbkaakbm", "bkawwakb", "kawkkwak",
                  "kawkkwak", "bkawwakb", "mbkaakbm", "mmbbbbmm"])
for x in (0, 26):
    motif(x, 38, [".....mbbbb....", "....mbkkkkbm..", "...mbkm..mkbm.",
                  "..mbkm....mkbm", ".mbkm......mkk", "mbkaaaaaaaaaak",
                  "mbkaaaaaaaaaak", ".mbkm......mkk", "..mbkm....mkbm",
                  "...mbkm..mkbm.", "....mbkkkkbm..", ".....mbbbb...."])
for x in (62, 85):
    motif(x, 102, ["kbmaam.......mmkbbkm.", "kmkaak.......mkkmmkk."])
# Continue the bands around the underside, visible to a player flying below.
motif(83, 100, ["kmkaak.......mkkmmkk.", "kbmaam.......mmkbbkm."])
motif(19, 116, ["....m.....mbbmm.", "...mbmm..mbabmm.", "....m.....mbbmm."])
motif(65, 0, ["mbkkkkbm", ".mbkkbm.", "..maam..", "...bb...", "...bb...",
              "..maam..", ".mbkkbm.", "mbkkkkbm", "m......m"])
for image, suffix in [(skin, ""), (glow, "_glow")]:
    image.save(OUT / f"canopy_weaver{suffix}.png")
