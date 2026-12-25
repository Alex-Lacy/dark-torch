"""Paint the unfolded box faces at model resolution."""
from functools import partial
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
OUT.mkdir(parents=True, exist_ok=True)
rng = Random(517)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", (256, 256))
iron = (65, 73, 76)
coal = (42, 45, 46)
brass = (164, 96, 49)
steel = (142, 153, 147)


def shade(rgb, delta):
    return tuple(max(0, min(255, c + delta)) for c in rgb)


def box(u, v, w, h, d, metal, detail=None):
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for side, (a, b, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                bevel = 34 if y == 0 or x == 0 else -26 if y == height-1 or x == width-1 else 0
                tone = bevel + rng.randrange(-9, 10) + (9 if side == 0 else 0)
                color = shade(metal, tone)
                lit = False
                if detail:
                    color, lit = detail(side, x, y, width, height, color, tone)
                p = u+a+x, v+b+y
                skin.putpixel(p, color)
                if lit:
                    glow.putpixel(p, color)


def casting(side, x, y, w, h, color, tone):
    if h == 17:
        if x % 7 in (0, 6):
            color = shade(coal, tone + (22 if x % 7 else -17))
        if y < 3:
            color = shade((112, 53, 30), tone-12*y)
        if (y-min(x, w-1-x)) % 10 < 2:
            color = shade(iron, tone + (24 if (y-min(x, w-1-x)) % 10 else -31))
        # Crooked staple repair across a split plate
        if w == 28 and 13 <= y <= 16 and 12 <= x <= 16:
            color = shade(brass if y in (13, 15) else coal, tone)
    if h == 4 and w >= 7 and x % 7 in (2, 3) and y in (1, 2):
        color = shade(steel, tone - 53*(y-1))
    return color, False


def hardware(side, x, y, w, h, color, tone):
    if h == 17 and w == 4 and y in (1, 2, 14, 15) and x in (1, 2):
        color = shade(steel, tone)
    if w == h == 10:
        edge = min(x, y, 9-x, 9-y)
        color = shade(brass if edge == 0 else coal, tone)
        if (x in (4, 5) and 1 <= y <= 8) or (y == 3 and 2 <= x <= 7):
            color = shade((227, 157, 69), tone)
    return color, False


def magma(side, x, y, w, h, color, tone, offset=0):
    # Broken rafts of cooling slag, with incandescent channels between.
    if side == 0:
        x += (38-w)//2
        y += offset
        distances = sorted((x-a)**2 + (y-b)**2 for a, b in cells)
        gap = distances[1] - distances[0]
        if gap < 6:
            color = (255, 224, 106)
        elif gap < 16:
            color = (255, 151, 26)
        elif gap < 38:
            color = (250, 78, 9)
        else:
            color = (149, 38, 12)
        color = shade(color, rng.randrange(-11, 12))
    return color, True


cells = [(rng.randrange(-3, 42), rng.randrange(-3, 42)) for _ in range(54)]
box(0, 0, 3, 17, 28, iron, casting)
box(62, 0, 5, 4, 28, brass, casting)
box(128, 0, 4, 4, 28, iron, casting)
box(0, 45, 40, 3, 24, iron)
box(128, 45, 32, 2, 24, brass)
box(0, 72, 38, 2, 24, coal)
box(124, 72, 38, 1, 24, (235, 79, 8), partial(magma, offset=7))
box(0, 146, 24, 1, 7, (235, 79, 8), partial(magma, offset=31))
box(0, 98, 7, 17, 7, iron, casting)
box(28, 98, 2, 12, 12, iron)
box(56, 98, 28, 17, 3, iron, casting)
box(118, 98, 2, 10, 10, brass, hardware)
box(142, 98, 4, 17, 2, brass, hardware)
box(154, 98, 10, 8, 8, iron)
box(190, 98, 10, 10, 2, brass, hardware)
box(214, 98, 2, 10, 2, (90, 98, 98))
box(222, 98, 7, 4, 7, brass, casting)
box(0, 122, 7, 4, 7, iron, casting)
box(28, 122, 24, 3, 8, iron)
box(92, 122, 2, 2, 9, (90, 98, 98))
box(114, 122, 28, 4, 5, brass, casting)
box(180, 122, 24, 2, 7, coal)
box(0, 133, 28, 4, 4, iron, casting)
box(64, 133, 24, 1, 7, (235, 79, 8), magma)
box(126, 133, 24, 2, 4, brass)
box(182, 133, 9, 2, 2, (90, 98, 98))
skin.save(OUT / "crucible.png")
glow.save(OUT / "crucible_glow.png")
