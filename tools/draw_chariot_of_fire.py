"""Paint the bronze car, emissive fire and pack icon."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

# Material, dimensions and upper left corner of each box net.
NETS = [
    ('deck', 20, 2, 30, 0, 0, 0),
    ('gold', 3, 2, 29, 100, 0, 0),
    ('rail', 2, 2, 25, 0, 32, 566),
    ('shield', 2, 10, 12, 54, 32, 0),
    ('shield', 12, 17, 3, 82, 32, 0),
    ('bronze', 2, 5, 14, 112, 32, 0),
    ('shield', 7, 15, 3, 144, 32, 0),
    ('tail', 3, 3, 12, 62, 59, 664),
    ('post', 2, 12, 2, 118, 59, 236),
    ('tail', 2, 2, 10, 178, 59, 282),
    ('gold', 3, 3, 8, 202, 59, 0),
    ('sun', 9, 9, 2, 224, 59, 0),
    ('eye', 4, 4, 6, 0, 75, 0),
    ('gold', 5, 5, 5, 20, 75, 0),
    ('ray', 2, 8, 2, 40, 75, 0),
    ('bronze', 5, 4, 5, 48, 75, 0),
    ('rim', 4, 3, 6, 68, 75, 0),
    ('core', 2, 4, 4, 106, 75, 34),
    ('muzzle', 4, 4, 3, 148, 75, 70),
    ('axle', 29, 3, 3, 162, 75, 0),
    ('gold', 3, 3, 3, 226, 75, 0),
    ('gold', 8, 2, 4, 0, 85, 0),
    ('gold', 13, 2, 4, 24, 85, 0),
    ('post', 2, 4, 2, 58, 85, 0),
    ('gold', 13, 2, 3, 84, 85, 68),
    ('core', 2, 2, 2, 116, 85, 0),
    ('rail', 3, 1, 2, 124, 85, 0),
    ('rail', 18, 1, 2, 134, 85, 0),
    ('stream', 4, 5, 19, 0, 96, 0),
    ('wisp', 3, 5, 16, 46, 96, 0),
    ('stream', 3, 4, 15, 84, 96, 0),
    ('wisp', 2, 4, 15, 120, 96, 0),
    ('wisp', 2, 5, 14, 154, 96, 0),
    ('wisp', 1, 3, 15, 186, 96, 0),
    ('boss', 16, 1, 16, 0, 120, 0),
    ('wisp', 2, 4, 12, 64, 120, 0),
    ('jet', 2, 4, 11, 92, 120, 0),
    ('stream', 4, 5, 10, 118, 120, 0),
    ('wisp', 1, 3, 10, 146, 120, 0),
    ('jet', 2, 2, 9, 168, 120, 0),
    ('wisp', 1, 3, 5, 190, 120, 0),
    ('rib', 18, 2, 2, 202, 120, 0),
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
    if kind in ("jet", "stream", "wisp"):
        # Cut the side and top silhouettes to different lengths.
        backward = kind == "wisp"
        if face in "NS":
            if (face == "S") == backward:
                return None, False
            return fire[3 if edge == 0 else 5], True
        length, width = (w, h) if side else (h, w)
        lane = y if side else x
        along = {"E": x, "W": w-1-x, "U": y, "D": h-1-y}[face]
        if not backward:
            along = length-1-along
        mid = width//2
        reach = length if lane == mid else length*(.42, .76, .59, .88, .31)[lane]
        if along >= reach or (along > length*.72 and along == length-2 and kind != "stream"):
            return None, False
        heat = 6 - int(4*along/length) - abs(mid-lane)
        if lane == 0 and along % 5 < 2:
            heat -= 2
        return fire[max(1, min(6, heat + (noise > .76) - (noise < .25)))], True
    if kind == "boss":
        if face != "D":
            return bronze[3], False
        # A chased eight-spoke sun, with copper salts in the recesses.
        a, b = sorted((abs(x-7.5), abs(y-7.5)))
        r = (a*a+b*b)**.5
        if r > 7.7:
            return None, False
        if r < 1.7:
            value = 6
        elif r < 2.7:
            value = 4
        elif 5.9 < r < 7.1:
            value = 5 if noise > .22 else 3
        elif r > 7.1 or r < 3.1:
            value = 2
        elif a < 1 or a == b:
            value = 5 if noise > .3 else 4
        else:
            value = 8 if noise > .7 else 1
        return bronze[value], False
    if kind == "rib":
        stud = x in (1, 5, 12, 16)
        return bronze[6 if stud else 4 if y == 0 else 2], False
    if kind == "deck" and face == "D":
        if x in (2, 17) and y in (1, 7, 22, 28):
            return bronze[6], False
        if y in (1, 28) or x in (1, 18):
            return bronze[4], False
        return bronze[1 + (x % 4 != 0) + (noise > .82)], False
    if kind == "gold" and (w, h) == (3, 29) and face == "D":
        if y % 5 == 2:
            return bronze[6 if x == 1 else 2], False
        if x != 1 and 4 <= y <= 24:
            return fire[2 if noise > .45 else 1], True
        return bronze[4], False
    if kind == "rim" and face in "UD" and edge == 0 and (x+2*y) % 3:
        return None, False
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
    if kind in ("tail", "ray", "rim", "core"):
        if kind == "tail" and side:
            along = x if face == "E" else w-1-x
            if along > w-1-((y*5+2) % max(1, w//2)) and y != h//2:
                return None, False
        if kind == "rim":
            level = (1, 5, 3)[y] if side else (3 if edge else 5)
        elif kind == "core":
            level = 5
        elif kind == "ray":
            level = 4 if x else 2
        else:
            level = 2 + min(3, edge*2)
            if kind == "tail":
                level -= 1
            if side and y == 1 and x % 6 < 3:
                level += 2
        return fire[max(0, min(6, level + (noise > .72) - (noise < .18)))], True
    if kind == "sun" and face == "N":
        return bronze[int(sun[y][x])], False
    if kind == "deck":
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


# Keep the original wear pattern on the unchanged fittings.
for kind, w, h, d, u, v, skip in NETS:
    for _ in range(skip):
        rng.random()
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
