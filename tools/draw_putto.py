"""Paint the porcelain and its emissive gold repairs for putto."""
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, box dimensions and finish. Matching cuts share their carving.
CUTS = [
    (0, 0, 6, 6, 5, "robe"),
    (22, 0, 7, 2, 6, "gold"),
    (48, 0, 8, 3, 7, "robe"),
    (78, 0, 3, 3, 2, "sun"),
    (88, 0, 8, 7, 7, "child"),
    (118, 0, 9, 2, 7, "curls"),
    (150, 0, 7, 5, 3, "curls"),
    (170, 0, 3, 3, 2, "curls"),
    (180, 0, 2, 4, 5, "curls"),
    (194, 0, 3, 2, 2, "gold"),
    (204, 0, 3, 5, 3, "stone"),
    (216, 0, 4, 1, 4, "gold"),
    (232, 0, 3, 3, 3, "stone"),
    (244, 0, 1, 2, 1, "gold"),
    (0, 14, 3, 4, 3, "stone"),
    (12, 14, 3, 2, 4, "robe"),
    (26, 14, 5, 4, 2, "robe"),
    (40, 14, 4, 2, 2, "gold"),
    (52, 14, 7, 2, 2, "robe"),
    (70, 14, 2, 7, 1, "stone"),
    (76, 14, 2, 1, 1, "gold"),
    (82, 14, 2, 6, 1, "stone"),
    (88, 14, 2, 5, 1, "stone"),
    (94, 14, 2, 4, 1, "stone"),
]
rng = Random(63)
base = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", base.size)
ivory = ["#948775", "#b7ab95", "#d4cbb6", "#e5decc", "#f7f3df"]
gold = ["#693b19", "#a46621", "#d99a30", "#f9c653", "#fff19d"]
umber = ["#2a201d", "#453325", "#654735", "#805737", "#986535"]


def face(u, v, w, h, kind, front):
    metal = kind in ("gold", "sun", "curls", "rim")
    ramp = gold if metal else umber if kind == "ebony" else ivory
    crack = rng.randrange(w)
    for y in range(h):
        crack += rng.choice((-1, 0, 0, 1))
        for x in range(w):
            edge = x == 0 or x == w - 1
            tone = rng.choice((2, 3, 3, 3, 4))
            if y == h - 1 or (edge and w > 3):
                tone -= 1
            if y == 0:
                tone = 4
            if kind == "curls":
                tone = max(1, 4 - y - int(edge))
            color = ramp[tone]
            lit = False
            if kind in ("stone", "robe", "plate", "mask", "child"):
                lit = x == crack and h >= 5
                if kind in ("robe", "plate") and (edge or y == h - 2):
                    color = gold[tone]
            if front and kind in ("mask", "child"):
                a = min(x, w - x - 1)
                if y == 3 and a in (1, 2):
                    color, lit = umber[0], a == 2
                elif kind == "mask" and (y == 2 or a == 0 or (a == 2 and y > 3)):
                    color = gold[tone]
                elif kind == "child" and y == 5 and a == 3:
                    color, lit = umber[2], False
            if front and kind == "plate":
                dx, dy = abs(x - (w - 1) / 2), abs(y - 8)
                if dx + dy == 6 or dx < 1 or (dy == 0 and dx >= 4):
                    color = gold[tone]
                    lit = dx + dy == 6
            if kind == "sun":
                lit = (x == w // 2 or y == h // 2)
            if lit:
                color = "#fff8bd" if metal else "#ffcd45"
                glow.putpixel((u+x, v+y), color_rgba(color))
            base.putpixel((u+x, v+y), color_rgba(color))


def color_rgba(hex_color):
    return (*bytes.fromhex(hex_color[1:]), 255)


for u, v, w, h, d, kind in CUTS:
    face(u+d, v, w, d, kind, False)
    face(u+d+w, v, w, d, kind, False)
    for i, width in enumerate((d, w, d, w)):
        face(u, v+d, width, h, kind, i == 1)
        u += width

out = Path("src/main/resources/assets/darktorch/textures/entity/tiferet")
out.mkdir(parents=True, exist_ok=True)
base.save(out / "putto.png")
glow.save(out / "putto_glow.png")
