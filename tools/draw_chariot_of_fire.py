"""Paint the bronze car, emissive fire and pack icon."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

# Material, dimensions and upper left corner of each box net.
NETS = [
    ('deck', 20, 2, 30, 0, 0),
    ('gold', 3, 2, 29, 100, 0),
    ('flame', 5, 6, 23, 164, 0),
    ('rail', 2, 2, 25, 0, 32),
    ('shield', 2, 10, 12, 54, 32),
    ('shield', 12, 17, 3, 82, 32),
    ('bronze', 2, 5, 14, 112, 32),
    ('shield', 7, 15, 3, 144, 32),
    ('tail', 4, 3, 15, 164, 32),
    ('white', 3, 3, 15, 202, 32),
    ('tail', 2, 2, 14, 0, 59),
    ('tail', 2, 2, 13, 32, 59),
    ('tail', 3, 3, 12, 62, 59),
    ('flame', 5, 6, 8, 92, 59),
    ('post', 2, 12, 2, 118, 59),
    ('tail', 3, 2, 11, 126, 59),
    ('snout', 4, 4, 8, 154, 59),
    ('tail', 2, 2, 10, 178, 59),
    ('gold', 3, 3, 8, 202, 59),
    ('sun', 9, 9, 2, 224, 59),
    ('eye', 4, 4, 6, 0, 75),
    ('gold', 5, 5, 5, 20, 75),
    ('ray', 2, 8, 2, 40, 75),
    ('bronze', 5, 4, 5, 48, 75),
    ('rim', 4, 3, 6, 68, 75),
    ('tail', 1, 1, 8, 88, 75),
    ('core', 2, 4, 4, 106, 75),
    ('tip', 1, 1, 7, 118, 75),
    ('tip', 1, 2, 6, 134, 75),
    ('muzzle', 4, 4, 3, 148, 75),
    ('axle', 29, 3, 3, 162, 75),
    ('gold', 3, 3, 3, 226, 75),
    ('gold', 8, 2, 4, 0, 85),
    ('gold', 13, 2, 4, 24, 85),
    ('post', 2, 4, 2, 58, 85),
    ('tip', 1, 4, 2, 66, 85),
    ('tip', 2, 2, 4, 72, 85),
    ('gold', 13, 2, 3, 84, 85),
    ('core', 2, 2, 2, 116, 85),
    ('rail', 3, 1, 2, 124, 85),
    ('rail', 18, 1, 2, 134, 85),
]

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(733)
metal = "251d1b 432c24 663e28 895632 b47b42 d9a85c fce399 24403c 387066 64a48a"
light = "b9651e e69622 ffc132 ffdf54 fff399 fff9d4 fffff6"


def colors(values):
    return [ImageColor.getrgb("#" + s) for s in values.split()]


bronze, fire = colors(metal), colors(light)
sun = [
    "003040300",
    "035060530",
    "035565530",
    "005222500",
    "465121564",
    "005222500",
    "035565530",
    "035060530",
    "003040300",
]


def pixel(kind, face, x, y, w, h):
    edge = min(x, w-1-x, y, h-1-y)
    side = face in "EW"
    noise = rng.random()
    if kind == "eye":
        if side:
            # The pupil leads the axle, including on the mirrored side.
            a = x if face == "E" else 5-x
            c = ["012210", "160665", "150554", "012210"][y][a]
        elif face == "N":
            c = ["1221", "6056", "5045", "1221"][y][x]
        else:
            c = "2" if edge else "1"
        return (bronze[0], False) if c == "0" else (fire[int(c)], True)
    if kind in ("flame", "white", "tail", "tip", "snout", "ray", "rim", "core"):
        if kind == "tail" and side:
            along = x if face == "E" else w-1-x
            if along > w-1-((y*5+2) % max(1, w//2)) and y != h//2:
                return None, False
        if kind == "snout" and side and y == 1 and (x if face == "E" else w-1-x) == 5:
            return bronze[1], False
        if kind == "rim":
            level = (1, 5, 3)[y] if side else (3 if edge else 5)
        elif kind in ("white", "core"):
            level = 5
        elif kind == "ray":
            level = 4 if x else 2
        else:
            level = 2 + min(3, edge*2)
            if kind == "flame" and side and (x+2*y) % 9 < 2:
                level -= 2
            if kind == "tail":
                level -= 1
            if side and y == 1 and x % 6 < 3:
                level += 2
        return fire[max(0, min(6, level + (noise > .72) - (noise < .18)))], True
    if kind == "sun" and face == "N":
        return bronze[int(sun[y][x])], False
    if kind == "deck":
        if face == "D":
            r = abs(x-9.5) + abs(y-14.5)*.6
            if 4 < r < 5 or 8 < r < 9:
                return bronze[5], False
        level = 1 if x % 5 == 0 else 2 + (x % 5 == 1)
    elif kind == "shield":
        level = 2 + (y < h//2)
        if edge == 0:
            level = 1
        elif edge == 1 or y == h-4:
            level = 5 if x % 4 else 3
        elif y == h-3 or (y == h-5 and x % 4 == 2):
            level = 1
        elif (x+y//3) % 7 < 2 and noise < .7:
            level = 7 + (noise > .34)
    else:
        level = 4 if kind in ("gold", "rail", "muzzle") else 3
        level += (y == 0 or face == "U") - (y == h-1 or face == "D")
        if max(w, h) > 6 and (x if w > h else y) % 7 == 1:
            level = 2
        if noise < .065:
            return bronze[8], False
    return bronze[max(0, min(9, level + (noise > .81) - (noise < .16)))], False


for kind, w, h, d, u, v in NETS:
    for face, dx, dy, width, height in [
        ("U", d, 0, w, d), ("D", d+w, 0, w, d),
        ("W", 0, d, d, h), ("N", d, d, w, h),
        ("E", d+w, d, d, h), ("S", d+w+d, d, w, h)
    ]:
        for y in range(height):
            for x in range(width):
                color, lit = pixel(kind, face, x, y, width, height)
                if color:
                    pos = u+dx+x, v+dy+y
                    skin.putpixel(pos, color)
                    if lit:
                        glow.putpixel(pos, color)

folder = ROOT / "entity/relic"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "chariot_of_fire.png")
glow.save(folder / "chariot_of_fire_glow.png")

icon = Image.new("RGBA", (16, 16))
palette = dict(zip("abcdefghi", colors("241d1c 57392a 986038 d39943 f5c44f fff49d fffff1 458477 294943")))
for y, row in enumerate([
    "................",
    "...f............",
    "..efgfe.........",
    ".efgfef..a......",
    ".f.efg..ada.....",
    "...fge..aca...a.",
    "....fg..adhaada.",
    "....efgbdceffeb.",
    ".....egbefgggfea",
    "......aefbdfdbf.",
    "......afgcfefcge",
    ".......efbdfdbf.",
    "........efgggfe.",
    ".........efffe..",
    "...........e....",
    "................",
]):
    for x, c in enumerate(row):
        if c != ".":
            icon.putpixel((x, y), palette[c])
icon.save(ROOT / "item/relic/chariot_of_fire.png")
