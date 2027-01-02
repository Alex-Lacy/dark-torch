"""Repaint wormwood and its inventory artwork from the repository root."""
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
    ('seat', 10, 2, 10, 0, 41),
    ('band', 7, 2, 7, 0, 107),
    ('iron', 8, 7, 8, 0, 0),
    ('iron', 7, 6, 7, 0, 15),
    ('iron', 6, 6, 6, 0, 53),
    ('iron', 5, 6, 5, 0, 65),
    ('iron', 4, 5, 4, 0, 116),
    ('iron', 3, 5, 3, 4, 76),
    ('bar', 2, 11, 2, 0, 28),
    ('tooth', 1, 4, 2, 20, 65),
    ('light', 3, 3, 3, 20, 83),
    ('ray', 1, 10, 1, 0, 76),
    ('ray', 9, 1, 1, 0, 125),
    ('ray', 1, 1, 9, 0, 87),
    ('earth', 6, 4, 6, 0, 97),
    ('earth', 4, 3, 4, 16, 76),
    ('stake', 4, 4, 4, 8, 28),
    ('edge', 1, 4, 3, 16, 116),
    ('link', 3, 4, 1, 8, 36),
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
    skin.save(entity / "wormwood.png")
    glow.save(entity / "wormwood_glow.png")


def icon(name, colors, rows):
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                im.putpixel((x, y), colors[int(c, 16)])
    im.save(items / (name + ".png"))


iron = palette("111516 202326 303437 44494b 636967 898c7b b6b298")
earth = palette("231e1c 40332d 534138 715849 947865")
acid = palette("345121 658c22 9fd326 ceff43 edff88 ffffda")


def pixel(k, face, x, y, w, h, noise):
    edge = min(x, w-1-x)
    if k in ("light", "ray"):
        return acid[(5 if edge and y in (1, 2) else 3 + (noise < 6))
                    if k == "light" else 2 + (noise < 5)], True
    if k in ("link", "edge"):
        if w == 3 and x == 1 and y in (1, 2):
            return None, False
        return iron[[5, 4, 2, 1][y] if h == 4 else 3], False
    if k == "earth":
        return earth[max(0, min(4, 3-y//2+(noise < 6)-(noise > 14)))], False
    if k == "bar" and face == 3 and y in (3, 4, 5) and x == 0:
        return (69, 95, 38) if y == 4 else (49, 70, 34), True
    if k in ("bar", "tooth"):
        tone = 1 + (x == 0) + (y in (0, 6, 9))
    elif k in ("band", "seat"):
        tone = 3 if y == 0 else 1 + (edge == 1)
    elif k == "iron":
        bevel = (x + y//3) % w
        tone = (4 if bevel == 0 else 1 if bevel == w-1 else 2)
        if y == h-1:
            tone = max(1, tone-1)
    else:
        tone = 5 if y == 0 else 1 if y == h-1 else 4 if edge == 1 else 2
    return iron[max(0, tone+(noise < 3)-(noise > 16))], False


paint()
icon("wormwood", iron + acid, [
    ".......a........",
    "....4..b..4.....",
    "....20aca02.....",
    "....2bcccb2.....",
    "....30aca03.....",
    "....021b120.....",
    "....0465540.....",
    "....4023204.....",
    "...31.030.13....",
    "..04..031..40...",
    "..3...454...3...",
    ".41...021...14..",
    ".2....031....2..",
    "350..14321..053.",
    "00..0231320..00.",
    "......010.......",
])
