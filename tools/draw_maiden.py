"""Paint the unfolded box faces at model resolution."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
OUT.mkdir(parents=True, exist_ok=True)
rng = Random(517)
skin = Image.new("RGBA", (128, 256))
glow = Image.new("RGBA", (128, 256))
iron = (65, 73, 76)
coal = (42, 45, 46)
brass = (164, 96, 49)
steel = (142, 153, 147)
blood = (94, 32, 21)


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


def plate(side, x, y, w, h, color, tone):
    if h == 46:
        if w == 48:
            # Scored chevrons and dark seams between cast plates
            if x % 8 in (0, 7):
                color = shade(coal, tone + (12 if x % 8 else -16))
            if (y - min(x, 47-x)//2) % 14 in (0, 1):
                color = shade(iron, tone + (25 if (y-min(x, 47-x)//2) % 14 else -31))
            if side == 2 and (x+4) % 16 in (6, 7, 8, 9) and y % 16 < 13:
                color = shade(blood, tone-16)
        elif y % 16 in (3, 11):
            color = shade(brass, tone)
        elif x == 2 and 4 <= y % 16 <= 10:
            return (255, 111, 29), True
    return color, False


def trim(side, x, y, w, h, color, tone):
    if w == 18 and h == 6:
        if x in (6, 7, 14, 15) and y in (2, 3):
            color = shade(steel, tone - 42*(y-2))
        elif y in (1, 4):
            color = shade(brass, tone-42)
    if w == 12 and h == 45:
        gap = min(x, 11-x)
        if gap in (0, 1):
            color = shade(brass, tone-23)
        if abs(5-y) + 5-gap <= 3:
            return ((255, 209, 92) if gap == 5 else (231, 76, 15)), True
        if 37 <= y <= 41 and gap >= y-36:
            color = shade(steel, tone)
    if w == 4 and h == 25 and x in (1, 2):
        return ((255, 154, 48) if y < 15 else (219, 65, 17)), True
    return color, False


def tooth(side, x, y, w, h, color, tone):
    if side == 2 or (side in (3, 5) and rng.random() < .32):
        color = shade(blood, tone)
    return color, False


box(0, 0, 5, 46, 48, iron, plate)
box(0, 94, 2, 6, 18, brass, trim)
box(0, 148, 2, 45, 12, coal, trim)
box(30, 148, 1, 25, 4, steel, trim)
box(44, 148, 1, 3, 7, brass)
box(74, 148, 1, 4, 3, steel)
box(84, 148, 2, 6, 6, brass)
box(84, 161, 4, 4, 4, iron, tooth)
box(84, 170, 3, 2, 2, steel, tooth)
skin.save(OUT / "maiden.png")
glow.save(OUT / "maiden_glow.png")
