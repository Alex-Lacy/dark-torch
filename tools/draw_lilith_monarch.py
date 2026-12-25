"""Paint the Monarch's shared plumage, regalia and light pass."""
from math import atan2, hypot, sin
from pathlib import Path
from random import Random

from PIL import Image

rng = Random(173)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
ink = ["05080d", "080e14", "0c161f", "11222c", "192f39", "26444c", "426469", "749593"]
gold = ["281e19", "493322", "705332", "967443", "bc995b", "e0c27c", "fff0aa"]
ice = ["102429", "255459", "45948c", "83dbca", "c1fff0", "f5fff7"]


def paint(u, v, width, height, pattern):
    for y in range(height):
        for x in range(width):
            palette, value, lit = pattern(x, y)
            color = bytes.fromhex(palette[max(0, min(len(palette)-1, int(value)))])
            skin.putpixel((u+x, v+y), tuple(color))
            if lit:
                glow.putpixel((u+x, v+y), tuple(color))


def fleck():
    return rng.choice([-1, 0, 0, 0, 0, 1])


def down(x, y):
    # Staggered scallops with split shafts and a broken pale fringe.
    row = y // 11
    t = abs((x + row*6 - 4) % 12 - 6)
    d = y % 11 + t*0.8
    tone = 2 + ((x + row*6)//12 + row*3) % 2
    if d >= 11:
        tone = 1
    elif d >= 9:
        tone += 2
    elif t == 0:
        tone += 1
    return ink, tone + fleck(), False


def hair(x, y):
    t = (x + y//22) % 7
    return ink, (1, 2, 2, 4, 5, 3, 1)[t] + fleck(), False


def metal(x, y):
    return gold, (2, 3, 5, 4, 3, 2)[x % 6] + fleck() + (y % 9 == 1), False


def braid(x, y):
    d = abs(x % 12 - 6) + abs(y-9)
    if y in (6, 11, 14) or d == 3:
        return gold, 5 + fleck(), y == 6 and x % 12 < 7
    if d < 3:
        return ink, 2, False
    return gold, 3 + fleck(), False


def disc(x, y):
    # Two nested rings of radial barbs around the black orbital hollow.
    dx, dy = (x-26.5)/18, (y-29.5)/20
    r, a = hypot(dx, dy), atan2(dy, dx)
    edge = r + .045*sin(a*22)
    if edge > 1.05 or edge < .59:
        return ink, 1 + fleck(), False
    tone = 3 + int(2*sin(33*a+r*5)) + (dy < 0)
    if .88 < edge < .98:
        tone = 6
    if .59 <= edge < .65:
        return gold, 4 + fleck(), dy < -.25
    return ink, tone + fleck(), tone == 6 and dy < -.5


def eye(x, y):
    dx, dy = abs(x-13.5), abs(y-12.5)
    r = hypot(dx, dy)
    if r > 8.7 or (dx < 2 and dy < 6):
        return ink, 0, False
    if r > 7.6:
        return gold, 5, True
    return ice, 5 if x < 13 and y < 12 else 3 + (dy < 5), True


def jewel(x, y):
    r = max(abs(x-10.5), abs(y-10.5))
    return ice, 5-int(r*.75), True


def vane(x, y):
    d = abs(y-10.5)
    t = (x + int(d*1.6)) % 17
    if t in (0, 1) and d > 2:
        return ink, 1, False
    if d < 1:
        return ink, 5, False
    if 76 <= x <= 79:
        return gold, 4 + fleck(), False
    return ink, 2 + (t < 6) + (d > 5) + fleck(), y == 4 and t < 8


paint(0, 0, 200, 94, down)
paint(200, 0, 48, 74, hair)
paint(200, 74, 48, 22, eye)
paint(0, 94, 100, 69, down)
paint(100, 96, 136, 50, down)
paint(100, 146, 128, 15, braid)
paint(0, 163, 92, 50, disc)
paint(92, 163, 84, 57, metal)
paint(176, 163, 48, 26, metal)
paint(176, 189, 32, 21, lambda x, y: (ink, 4+y//6+fleck(), x == 8))
paint(222, 190, 32, 16, lambda x, y: (ice, jewel(x, y)[1]-1, False))
paint(224, 163, 32, 16, jewel)
paint(0, 220, 184, 18, vane)
paint(185, 220, 34, 12, lambda x, y: (ink, 3 + fleck(), False))

out = Path("src/main/resources/assets/darktorch/textures/entity/malkuth")
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "lilith_monarch.png")
glow.save(out / "lilith_monarch_glow.png")
