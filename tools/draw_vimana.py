"""Paint the Vimana cube nets and the inventory keel. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

# Atlas origin, surface, width, height, depth. Matching ornaments reuse nets.
NETS = [
    (0, 0, "bronze", 3, 3, 36),
    (78, 0, "gold", 3, 3, 36),
    (156, 0, "window", 22, 5, 28),
    (156, 33, "tile", 18, 3, 28),
    (0, 39, "deck", 24, 2, 28),
    (104, 64, "gold", 15, 1, 28),
    (0, 69, "gold", 24, 1, 28),
    (190, 64, "tile", 11, 3, 16),
    (190, 83, "gold", 1, 1, 14),
    (220, 83, "tile", 7, 10, 5),
    (104, 93, "window", 5, 1, 14),
    (142, 93, "gold", 3, 1, 12),
    (0, 98, "gold", 15, 1, 12),
    (54, 98, "hatch", 9, 2, 10),
    (172, 98, "tile", 11, 2, 10),
    (214, 98, "tile", 12, 6, 6),
    (250, 33, "gold", 1, 10, 1),
    (142, 106, "gold", 8, 6, 5),
    (92, 108, "tile", 11, 6, 4),
    (54, 110, "gold", 9, 1, 8),
    (122, 108, "tile", 2, 2, 7),
    (168, 110, "tile", 4, 2, 7),
    (190, 110, "deck", 13, 2, 6),
    (228, 110, "gold", 1, 1, 7),
    (244, 110, "gold", 2, 6, 2),
    (0, 111, "petal", 10, 2, 6),
    (32, 111, "gold", 7, 3, 4),
    (122, 117, "lamp", 3, 4, 3),
    (134, 117, "tile", 4, 2, 5),
    (32, 118, "tile", 6, 2, 5),
    (152, 117, "bronze", 5, 3, 3),
    (88, 118, "gold", 1, 3, 3),
    (96, 118, "silk", 7, 1, 5),
    (190, 118, "silk", 9, 1, 5),
    (218, 118, "silk", 11, 1, 5),
    (54, 119, "silk", 12, 1, 5),
    (152, 123, "silk", 13, 1, 5),
    (88, 124, "silk", 15, 1, 5),
    (188, 124, "silk", 16, 1, 5),
    (0, 119, "tile", 4, 2, 4),
    (252, 44, "bronze", 1, 4, 1),
    (16, 119, "eye", 1, 2, 3),
    (250, 118, "gold", 2, 4, 1),
    (16, 124, "gold", 3, 2, 3),
    (230, 124, "gold", 9, 1, 4),
    (28, 125, "gold", 13, 1, 4),
    (128, 124, "bronze", 5, 2, 2),
    (142, 124, "gold", 2, 2, 2),
    (0, 125, "gold", 3, 3, 1),
    (62, 125, "gold", 5, 2, 2),
    (76, 125, "tile", 2, 1, 3),
    (128, 128, "tile", 4, 2, 2),
    (8, 125, "gold", 2, 1, 2),
    (0, 129, "gold", 7, 2, 1),
    (62, 129, "gold", 9, 2, 1),
    (140, 129, "gold", 11, 2, 1),
    (230, 129, "gold", 12, 2, 1),
    (16, 130, "gold", 13, 2, 1),
    (82, 130, "gold", 15, 2, 1),
    (164, 130, "gold", 16, 2, 1),
    (198, 130, "gold", 9, 1, 1),
    (114, 132, "gold", 20, 1, 1),
]
ROOT = Path("src/main/resources/assets/darktorch/textures")
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(265)


def palette(colors):
    return [ImageColor.getrgb("#" + c) for c in colors.split()]


gold = palette("291919 52291c 803c20 a85b26 d38a32 efb64b ffda77 fff1b3")
jade = palette("081d22 092e30 07423d 096151 138368 30ac83 76d9a1 c4ffe0")
light = palette("bd5218 f89221 ffc840 ffe579 ffffca")


def pigment(mat, x, y, w, h, cap):
    """Paint a single face in local coordinates, returning RGB and emission."""
    a, b = min(x, w-1-x), min(y, h-1-y)
    edge = min(a, b)
    noise = rng.choice([-1, 0, 0, 0, 0, 1])
    ink = gold
    value = 5 + noise - (y == h-1 and h > 1) - (x % 6 == 0)
    if mat == "bronze":
        value -= 3
    elif mat == "tile":
        if edge or min(w, h) < 4:
            ink = jade
            value = 2 + (x % 4 != 0) + (y % 3 == 1) + (y == 1) + noise
        elif (a+b) % 5 == 0:
            value = 2
    elif mat == "deck" and cap:
        # A pair of inlaid runners framing a central parquet field.
        if a in (1, 4) or b == 0:
            value = 5 + noise
        elif a in (2, 3):
            ink, value = jade, 2 + (y % 4 in (1, 2)) * 2
        else:
            value = 2 + (x % 3 != 0) + noise - ((y + x//3*5) % 14 == 0)
            r = abs(2*a-w+1) + abs(2*b-h+1)
            if r in (4, 12):
                value = 6
            elif r < 12:
                ink, value = jade, 5 if r == 2 else 3
    elif mat == "window":
        if cap and w == 5:
            if a and b % 4 != 0:
                return light[a+1], True
        elif not cap:
            col = (x if w % 4 == 0 else x+1) % 4
            if col and b and (y != 1 or col == 2):
                return light[4-b+(col == 2)], True
            value = 1 if b else 4 + noise
    elif mat == "lamp" and not cap:
        return light[1+a+b*2], True
    elif mat == "eye":
        ink, value = jade, 7 if a and not y else 0
    elif mat == "petal" and cap:
        if b == 0 or a == 0:
            value = 5 + noise
        elif b == 2:
            value = 6 if a > 1 else 3
        else:
            ink, value = jade, 2+a
    elif mat == "silk" and cap:
        # Woven chevrons and a dark scalloped selvedge.
        value = (3, 4, 6, 5, 5, 4)[(x+b) % 6] + (noise if b else -1)
        if a+b <= 2:
            ink, value = jade, 2 + a+b
        if a+b == 3:
            value = 7
    elif mat == "hatch" and cap:
        value = 1 if a == 0 or b == 0 or a == 4 else 3+noise
        if b == 2 or (a == 3 and b == 4):
            value = 6 if a == 1 else 5
    return ink[max(0, min(7, value))], False


def face(u, v, w, h, mat, cap=False):
    for y in range(h):
        for x in range(w):
            color, lit = pigment(mat, x, y, w, h, cap)
            skin.putpixel((u+x, v+y), color)
            if lit:
                glow.putpixel((u+x, v+y), color)


for u, v, mat, w, h, d in NETS:
    for i in range(2):
        face(u+d+i*w, v, w, d, mat, True)
        face(u+i*(d+w), v+d, d, h, mat)
        face(u+i*(d+w)+d, v+d, w, h, mat)

# Keep the first atlas pass stable so changing the keel never reshuffles
# the seeded patina above deck. Retire the old keel nets before export.
for u, v, mat, w, h, d in NETS:
    if (u, v) in {(190, 64), (54, 98), (104, 93), (142, 93), (0, 111)}:
        rect = (u, v, u+2*(w+d), v+d+h)
        for layer in (skin, glow):
            layer.paste((0, 0, 0, 0), rect)
    if mat == "silk":
        # Only the lower cap. Two green bands cross each flight feather.
        for x in range(w):
            a = min(x, w-1-x)
            for y in range(d):
                thread = (x+y) % 3
                color = gold[7 if thread else 6]
                if a in (2, 3):
                    color = jade[3 + (a == 2) + (y == 2)]
                elif not a:
                    color = gold[5]
                skin.putpixel((u+d+w+x, v+y), color)


def underside(u, v, w, h, d, material):
    for i in range(2):
        face(u+d+i*w, v, w, d, "tile", True)
        for start, length in ((u+i*(w+d), d), (u+i*(w+d)+d, w)):
            face(start, v+d, length, h, "tile" if material == "bed" else "gold")
            if material == "lantern":
                for x in range(1, length-1):
                    for y in range(1, h-1):
                        for layer in (skin, glow):
                            layer.putpixel((start+x, v+d+y), light[3 + (y in (2, 3))])
    for y in range(d):
        for x in range(w):
            a, b = min(x, w-1-x), min(y, d-1-y)
            lit = False
            color = jade[3 + (x+y) % 2]
            if material == "lantern":
                lit = bool(a and b)
                color = light[2+b] if lit else gold[5]
            elif material == "hatch":
                radius = (x-7)**2 + (y-7)**2
                if radius > 56:
                    color = (0, 0, 0, 0)
                elif radius >= 43:
                    color = gold[6 if (x+y) % 3 else 4]
                elif radius >= 24:
                    color, lit = light[4 if radius < 36 else 2], True
                elif radius >= 16:
                    color = gold[2]
                else:
                    color = jade[2 + (x % 3)]
                    if x == 7:
                        color = jade[0]
                    if y in (5, 9) and x != 7:
                        color = gold[5]
                    if y == 7 and x in (6, 8):
                        color = gold[7]
            elif material == "petal":
                # Local +Z points outwards. The tip occupies the first UV row.
                mid = w//2
                reach = min(mid, (y*7)//d, (d-y+2)//2)
                vein = abs(x-mid)
                if vein == 0:
                    color = gold[7 if y < d-2 else 5]
                elif vein == reach:
                    color = gold[7 if y < d//2 else 5]
                elif vein < reach:
                    color = gold[5 + (x < mid) + (y < d//3)] if vein > 1 else gold[4]
                elif vein == reach+1:
                    color = jade[1]
            pos = (u+d+w+x, v+y)
            skin.putpixel(pos, color)
            if lit:
                glow.putpixel(pos, color)


underside(0, 136, 13, 2, 48, "bed")
underside(124, 136, 15, 3, 15, "hatch")
underside(186, 136, 4, 6, 6, "lantern")
for u, w, d in [(0, 9, 11), (42, 7, 13), (84, 7, 16), (132, 7, 12), (172, 9, 22)]:
    underside(u, 190, w, 2, d, "petal")



entity = ROOT / "entity/relic"
entity.mkdir(parents=True, exist_ok=True)
skin.save(entity / "vimana.png")
glow.save(entity / "vimana_glow.png")

keel = Image.new("RGBA", (16, 16))
for y, row in enumerate([
    "............00..",
    "...........070..",
    "..........0760..",
    "..........06500.",
    ".........067530.",
    ".00.....076530..",
    ".070...0764A30..",
    "..06000764B20...",
    "..0567764B920...",
    "...05544A920....",
    "...03499920.....",
    "....023330......",
    ".....0450.......",
    "......030.......",
    ".......0........",
    "................",
]):
    for x, c in enumerate(row):
        if c != ".":
            keel.putpixel((x, y), (gold + jade[1:5])[int(c, 16)])
keel.save(ROOT / "item/relic/vimana.png")
