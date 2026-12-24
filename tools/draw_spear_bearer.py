"""Paint the porcelain and its emissive gold repairs for spear_bearer."""
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, box dimensions and finish. Matching cuts share their carving.
CUTS = [
    (0, 0, 10, 3, 6, "gold"),
    (32, 0, 8, 9, 5, "stone"),
    (58, 0, 9, 3, 8, "robe"),
    (92, 0, 3, 3, 2, "sun"),
    (102, 0, 8, 7, 7, "mask"),
    (132, 0, 7, 2, 6, "stone"),
    (158, 0, 9, 5, 2, "robe"),
    (180, 0, 4, 7, 4, "stone"),
    (196, 0, 5, 5, 6, "robe"),
    (218, 0, 4, 8, 4, "stone"),
    (234, 0, 5, 2, 6, "robe"),
    (0, 14, 3, 3, 2, "gold"),
    (10, 14, 9, 14, 2, "robe"),
    (32, 14, 5, 15, 1, "robe"),
    (44, 14, 4, 5, 3, "gold"),
    (58, 14, 3, 11, 2, "robe"),
    (68, 14, 2, 2, 3, "gold"),
    (78, 14, 3, 12, 2, "robe"),
    (88, 14, 3, 10, 2, "robe"),
    (98, 14, 3, 5, 4, "stone"),
    (112, 14, 4, 6, 4, "stone"),
    (128, 14, 5, 2, 5, "gold"),
    (148, 14, 3, 3, 4, "stone"),
    (162, 14, 5, 5, 5, "robe"),
    (182, 14, 3, 3, 7, "stone"),
    (202, 14, 4, 4, 6, "stone"),
    (222, 14, 5, 5, 2, "gold"),
    (236, 14, 4, 4, 3, "stone"),
    (0, 30, 2, 2, 28, "ebony"),
    (60, 30, 3, 3, 3, "gold"),
    (72, 30, 3, 3, 4, "gold"),
    (86, 30, 5, 1, 6, "robe"),
    (108, 30, 3, 2, 4, "stone"),
    (122, 30, 1, 1, 3, "sun"),
    (130, 30, 1, 1, 8, "sun"),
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
                tone = (x + y * 2) % 4 + 1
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
base.save(out / "spear_bearer.png")
glow.save(out / "spear_bearer_glow.png")
