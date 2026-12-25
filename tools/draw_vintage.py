"""Paint the Lord of the Vintage. Run from the repository root."""
from pathlib import Path
from random import Random
from PIL import Image, ImageColor

# Identical pieces of the same material reuse their unwrap.
BOXES = [
    (0, 0, 3, 61, 3, "wood"),
    (12, 0, 22, 15, 14, "shirt"),
    (84, 0, 26, 10, 15, "coat"),
    (166, 0, 14, 13, 12, "face"),
    (218, 0, 8, 15, 9, "shirt"),
    (84, 25, 20, 10, 13, "coat"),
    (150, 25, 29, 6, 17, "leaf"),
    (12, 48, 23, 5, 15, "belt"),
    (88, 48, 11, 8, 12, "leaf"),
    (134, 48, 7, 12, 8, "leg"),
    (0, 68, 30, 2, 18, "trim"),
    (164, 48, 9, 10, 10, "trousers"),
    (12, 29, 2, 7, 12, "cup"),
    (40, 29, 6, 12, 7, "skin"),
    (96, 68, 17, 4, 15, "wood"),
    (202, 48, 9, 4, 13, "feet"),
    (202, 65, 4, 5, 12, "iron"),
    (242, 24, 3, 13, 3, "brass"),
    (160, 82, 12, 3, 12, "brass"),
    (66, 29, 2, 9, 6, "iron"),
    (208, 82, 10, 4, 11, "stain"),
    (96, 87, 12, 2, 13, "trim"),
    (160, 68, 9, 5, 9, "linen"),
    (0, 88, 7, 7, 7, "skin"),
    (28, 88, 12, 1, 12, "wine"),
    (146, 97, 8, 3, 9, "belt"),
    (234, 65, 5, 6, 6, "grape"),
    (180, 97, 10, 9, 3, "linen"),
    (206, 97, 10, 2, 10, "trim"),
    (76, 88, 5, 6, 5, "brass"),
    (28, 101, 8, 3, 8, "brass"),
    (76, 99, 2, 7, 4, "iron"),
    (88, 102, 9, 5, 6, "moss"),
    (0, 102, 1, 2, 8, "edge"),
    (146, 87, 3, 6, 4, "wood"),
    (60, 101, 3, 5, 4, "bone"),
    (118, 109, 16, 7, 2, "cup"),
    (154, 109, 3, 6, 3, "wood"),
    (166, 109, 16, 4, 5, "wood"),
    (242, 40, 3, 4, 4, "bone"),
    (208, 109, 4, 4, 4, "brass"),
    (224, 109, 7, 6, 2, "brass"),
    (246, 48, 1, 6, 2, "edge"),
    (242, 109, 3, 4, 4, "grape"),
    (60, 110, 6, 4, 4, "moss"),
    (118, 102, 5, 5, 2, "brass"),
    (0, 112, 6, 2, 5, "leaf"),
    (132, 102, 4, 4, 2, "ruby"),
    (234, 77, 8, 2, 3, "feet"),
    (22, 112, 6, 2, 3, "linen"),
    (40, 112, 7, 2, 3, "linen"),
    (66, 44, 2, 2, 2, "trim"),
    (80, 113, 16, 2, 2, "trim"),
]

PALETTE = dict(
    coat="484638", belt="46322b", brass="977047", shirt="978769",
    leaf="626139", trim="cfab67", linen="dfcfaa", face="ac9776",
    bone="c7ae88", moss="635641", wood="60432e", ruby="981733",
    grape="60202c", trousers="766449", stain="652934", leg="53232c",
    feet="391f23", skin="90775b", cup="a3753e", wine="bd0d36",
    iron="6d7065", edge="ded9bb",
)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(721)


def pixel(x, y, color, shade=0, lit=False):
    rgb = tuple(max(0, min(255, c + shade)) for c in ImageColor.getrgb("#" + color))
    skin.putpixel((x, y), rgb)
    if lit:
        glow.putpixel((x, y), rgb)


def panel(u, v, w, h, kind, side):
    grain = [rng.randrange(-12, 13) for _ in range(w)]
    for y in range(h):
        for x in range(w):
            color = PALETTE[kind]
            light = rng.randrange(-8, 9) + grain[x] + (11 if y == 0 else -16 if y == h-1 else 0)
            lit = False
            if kind in ("brass", "trim", "cup"):
                light += 25 if x % 6 == 1 else -12
                if kind == "cup":
                    if y in (0, 6):
                        color = "e2bc72"
                    elif abs(x % 8 - 4) + abs(y - 3) <= 2:
                        color = "891831" if y in (2, 3, 4) else "503827"
            elif kind in ("leaf", "moss", "wood"):
                light += 15 if (x + y // 3) % 4 == 0 else -6
                if kind == "leaf" and (x + y) % 6 < 2:
                    light += 16
            elif kind == "grape":
                light += [28, 6, -19, 8, -6, -22, -17, -20, -25][x % 3 + 3*(y % 3)]
            elif kind == "shirt" and y > 10 + grain[x] // 4:
                color = "72453a"
            elif kind in ("stain", "leg", "feet"):
                if kind == "stain" and y < grain[x] // 5:
                    color = "897759"
                elif x % 4 == 1 and y < 4:
                    light += 20
            elif kind == "wine":
                lit = (x+y) % 7 == 0
                light += 45 if lit else 0
            elif kind == "face" and side == 1:
                a = min(x, w-1-x)
                if 1 <= a <= 5 and 4 <= y <= 7:
                    color = "291d19"
                    if a in (3, 4) and y == 6:
                        color, lit = "ffba56", True
                if 1 <= a and 9 + (a > 2) <= y <= 11 + (a > 3):
                    color = "f4e1b5" if y == 9 + (a > 2) else "341e18"
            pixel(u+x, v+y, color, light, lit)


for u, v, w, h, d, material in BOXES:
    panel(u+d, v, w, d, material, -1)
    panel(u+d+w, v, w, d, material, -2)
    for side, width in enumerate((d, w, d, w)):
        panel(u, v+d, width, h, material, side)
        u += width

folder = Path("src/main/resources/assets/darktorch/textures/entity/netzach")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "vintage.png")
glow.save(folder / "vintage_glow.png")
