"""Draw Samael's skin and emissive details. Matching fittings and feathers reuse UVs."""
from pathlib import Path
from random import Random
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/hod"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(8)
# UV origin, width, height, depth and material
layout = [
    (0, 0, 40, 3, 16, "wood"),
    (112, 0, 35, 5, 3, "rail"),
    (0, 19, 34, 2, 2, "wood"),
    (72, 19, 4, 21, 4, "post"),
    (88, 19, 5, 2, 5, "gold"),
    (108, 19, 22, 1, 12, "binding"),
    (176, 19, 10, 1, 10, "page"),
    (216, 19, 6, 2, 6, "gold"),
    (240, 19, 4, 6, 4, "light"),
    (0, 44, 5, 1, 5, "gold"),
    (20, 44, 2, 2, 2, "gold"),
    (28, 44, 8, 3, 10, "binding"),
    (64, 44, 7, 3, 9, "book"),
    (96, 44, 20, 3, 16, "wood"),
    (168, 44, 14, 23, 3, "post"),
    (202, 44, 3, 12, 3, "post"),
    (0, 70, 14, 7, 12, "cloth"),
    (52, 70, 13, 15, 5, "cloth"),
    (88, 70, 12, 18, 9, "vest"),
    (130, 70, 13, 2, 10, "gold"),
    (176, 70, 16, 4, 11, "ink"),
    (230, 70, 6, 4, 6, "paper"),
    (0, 97, 12, 11, 10, "face"),
    (44, 97, 14, 3, 12, "ink"),
    (96, 97, 13, 13, 4, "ink"),
    (130, 97, 2, 4, 1, "gold"),
    (136, 97, 2, 11, 5, "lock"),
    (150, 97, 1, 2, 2, "gold"),
    (156, 97, 20, 1, 1, "gold"),
    (198, 97, 1, 18, 1, "gold"),
    (202, 97, 5, 12, 6, "cloth"),
    (224, 97, 6, 5, 7, "ink"),
    (0, 118, 5, 5, 10, "ink"),
    (30, 118, 6, 6, 3, "cuff"),
    (48, 118, 4, 2, 6, "palm"),
    (68, 118, 1, 2, 3, "paper"),
    (76, 118, 10, 19, 3, "wing"),
    (102, 118, 4, 12, 2, "pin"),
    (114, 118, 3, 10, 2, "pin"),
    (124, 118, 3, 7, 2, "pin"),
    (134, 118, 5, 6, 12, "cloth"),
    (168, 118, 5, 5, 12, "ink"),
]

ink = "17212b"
lead = "42515a"
brass = "bc8037"
gold = "f5c966"
cream = "ffe9b1"
paper = "e6c791"
bases = dict(wood="654637", post="493332", rail="463131", book="486463",
             binding="873f29", page=paper, gold=brass, lamp=gold, light=cream,
             vest=lead, cloth="33424c", ink="23333b", cuff=brass, palm=paper,
             lock=ink, paper=paper, face="f6dea9", wing="a99c7a", pin=paper)


def paint(m, x, y, w, h, side):
    color = bases[m]
    shine = False
    edge = min(x, w-1-x)
    if m in ("wood", "post", "rail", "book", "binding"):
        if y in (0, h-1):
            color = brass if m != "post" else "805137"
        elif m == "rail":
            if x % 12 in (0, 11):
                color = ink
            elif y == 2 and x % 12 in (4, 5, 6, 7):
                color = gold
        elif m in ("book", "binding"):
            color = cream if edge > 0 else brass
        elif (x if m == "post" else y) % 4 == 1:
            color = "704b37"
    elif m == "page":
        if edge > 0 and y % 2 and rng.random() < .76:
            color = ink if y > 1 else "a55326"
    elif m in ("gold", "cuff"):
        if y == 0 or (edge == 0 and y % 5 == 1):
            color = gold
        elif y == h-1:
            color = "825126"
        if m == "cuff" and y == 2 and edge > 0:
            color = ink
        shine = color == gold and (w == 1 or h == 1)
    elif m == "light":
        color = cream if edge and 0 < y < h-1 else gold
        shine = True
    elif m in ("cloth", "ink", "vest", "lock"):
        if y == h-1 or (m == "lock" and y == h-2):
            color = brass
        elif x % 4 == 0:
            color = lead
        if m == "vest" and side == "front":
            if y == edge+2 or edge == 5:
                color = gold
            elif y < edge+2:
                color = ink
    elif m == "face" and side == "front":
        if y == 0 or (edge == 0 and y < 4):
            color = ink
        elif (edge, y) in [(1, 4), (2, 5), (3, 5), (4, 5)]:
            color = ink
        elif y == 3 and edge in (2, 3):
            color = "926444"
        elif (x, y) in [(4, 8), (5, 8), (6, 8), (7, 8), (8, 7)]:
            color = "683626"
        elif (edge == 2 and y == 6) or (edge == 5 and y == 6):
            color = brass
    elif m == "palm" and side == "bottom":
        color = gold if edge and y in (2, 3) else ink
        shine = color == gold
    elif m == "wing" and side in ("front", "back"):
        # Arched gilt socket, lid and three hanging lashes.
        color = [lead, "68726b", "928d76", paper, cream][edge]
        if y < 6-edge:
            color = ink if y != 5-edge else brass
        if 13-edge <= y <= 14+edge:
            color = brass if y in (13-edge, 14+edge) else ink
            if (edge, y) in [(1, 13), (2, 14), (3, 15), (4, 15)]:
                color, shine = gold, True
        elif y >= 15 and x in (2, 6):
            color = "847559"
    elif m == "pin":
        color = [lead, "948563", paper, cream][min(3, (h-y)//3)]
        if x == 0:
            color = "706c5c"
        if y == h-4:
            color = gold
    return color, shine


for u, v, w, h, d, mat in layout:
    for side, a, b, width, height in [
        ("top", d, 0, w, d), ("bottom", d+w, 0, w, d),
        ("right", 0, d, d, h), ("front", d, d, w, h),
        ("left", d+w, d, d, h), ("back", 2*d+w, d, w, h)
    ]:
        for y in range(height):
            for x in range(width):
                color, shine = paint(mat, x, y, width, height, side)
                delta = rng.randint(-9, 9)
                rgb = tuple(max(0, min(255, c+delta)) for c in bytes.fromhex(color))
                pos = u+a+x, v+b+y
                skin.putpixel(pos, rgb)
                if shine:
                    glow.putpixel(pos, rgb)

skin.save(OUT / "samael.png")
glow.save(OUT / "samael_glow.png")
