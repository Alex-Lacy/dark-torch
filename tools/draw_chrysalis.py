"""Repaint chrysalis and its inventory artwork from the repository root."""
from pathlib import Path
from PIL import Image, ImageColor

textures = Path("src/main/resources/assets/darktorch/textures")
entity = textures / "entity/relic"
items = textures / "item/relic"
entity.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)

# Material, dimensions, then the origin of each shared box net.
nets = [
    ('back', 12, 5, 2, 20, 117),
    ('left', 2, 5, 8, 0, 101),
    ('fold', 5, 5, 2, 24, 71),
    ('right', 2, 5, 8, 0, 114),
    ('fold', 7, 5, 2, 24, 78),
    ('back', 16, 5, 2, 24, 85),
    ('left', 3, 5, 10, 0, 41),
    ('fold', 9, 5, 2, 24, 92),
    ('ridge', 8, 2, 2, 16, 9),
    ('right', 3, 5, 10, 0, 56),
    ('ridge', 6, 2, 2, 20, 124),
    ('back', 18, 5, 2, 24, 109),
    ('left', 2, 5, 10, 0, 71),
    ('fold', 8, 5, 2, 26, 36),
    ('ridge', 7, 2, 2, 26, 56),
    ('right', 2, 5, 10, 0, 86),
    ('fold', 10, 5, 2, 26, 43),
    ('ridge', 9, 2, 2, 26, 60),
    ('bud', 11, 2, 10, 12, 13),
    ('bud', 8, 2, 7, 16, 0),
    ('bud', 5, 3, 5, 20, 101),
    ('bud', 3, 3, 3, 26, 50),
    ('bud', 11, 1, 10, 12, 25),
    ('horn', 3, 17, 3, 0, 21),
    ('horn', 2, 19, 2, 0, 0),
    ('horn', 2, 11, 2, 8, 0),
    ('silk', 1, 7, 1, 20, 109),
]


def palette(colors):
    return [ImageColor.getrgb("#" + c) for c in colors.split()]


def paint():
    for kind, w, h, d, u, v in nets:
        for face, (a, b, width, height) in enumerate((
            (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
            (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
        )):
            for y in range(height):
                for x in range(width):
                    pos = u+a+x, v+b+y
                    fleck = (x*17 + y*37 + x*y*11 + face*7) % 19
                    color, lit = pixel(kind, face, x, y, width, height, fleck)
                    if color:
                        skin.putpixel(pos, color)
                        if lit:
                            glow.putpixel(pos, color)
    skin.save(entity / "chrysalis.png")
    glow.save(entity / "chrysalis_glow.png")


def icon(name, colors, rows):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), colors[int(c, 16)])
    im.save(items / (name + ".png"))


shell = palette("29272b 423f43 5c595a 787777 979993 b5b8ae d6d9c9 f4f2da")
lining = palette("4c2028 782e40 a74a59 c56571 e6868a f9abb0 ffe1cb")


def pixel(k, face, x, y, w, h, noise):
    if k == "silk":
        return shell[5 + (noise < 6)], False
    if k == "bud":
        tone = 3 + ((x+y) % 3) - (y == h-1)
    elif k == "horn":
        tone = 3 + (x == 0) + (y < 3) - (y % 6 == 5) - (x == w-1)
    elif k == "ridge":
        tone = 5 - 2*y + (x % 4 == 0)
    elif face == {"left": 2, "right": 4, "back": 3, "fold": 5}[k]:
        if x == 0 or y == 0:
            return shell[2 + (noise < 6)], False
        # Quilted pockets with a bright meniscus above each dimple.
        d = abs((x % 5)-2) + abs(y-2)
        tone = [4, 5, 3, 1, 2][d]
        if y == 1 and x % 5 == 1:
            tone = 6
        return lining[tone - (noise < 3)], False
    elif k == "fold" and face in (2, 4):
        return shell[[2, 5][x]], False
    else:
        tone = [2, 4, 5, 4, 2][y] if h == 5 else 3
        tone += (x % 6 == y//2) - (x % 6 == 5)
    return shell[max(0, min(7, tone + (noise < 3) - (noise > 16)))], False


paint()
icon("chrysalis", shell + lining, [
    "......21.2......",
    "...4.135431.4...",
    "..315522255113..",
    ".31553abb355113.",
    ".2143bc9cb34112.",
    ".31469cd9964132.",
    ".2153bcacb35112.",
    ".2145ac9ca54112.",
    ".11539cda935111.",
    ".2155b9cb955112.",
    ".312439c9342113.",
    ".212563a3652112.",
    ".30134595431003.",
    ".20.1234321..02.",
    ".1...01110....1.",
    "................",
])
thorn = [
    "................",
    "..........2541..",
    ".........352261.",
    "........461..31.",
    ".......361...2..",
    ".......45.......",
    "......351.......",
    ".....263........",
    "....2541........",
    "....431.........",
    "...361..........",
    "..251...........",
    ".241............",
    ".31.............",
    ".1..............",
    "................",
]
icon("chrysalis_thorn", shell, thorn)
thorn[3:6] = ["........461.891.", ".......361.8da8.", ".......45...98.."]
icon("chrysalis_thorn_full", shell + lining, thorn)
