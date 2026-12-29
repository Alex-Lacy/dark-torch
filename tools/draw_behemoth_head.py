"""Repaint the Behemoth atlas in place, preserving the original trees, metal and reeds."""
from math import sin
from pathlib import Path
from random import Random

from PIL import Image, ImageDraw

base = Path("src/main/resources/assets/darktorch/textures/entity/malkuth")
skin = Image.open(base / "behemoth.png").convert("RGBA")
glow = Image.open(base / "behemoth_glow.png").convert("RGBA")
draw = ImageDraw.Draw(skin)


def fill(x, y, w, h, colour):
    draw.rectangle((x, y, x+w-1, y+h-1), fill="#" + colour)


def hide(u, v, w, h, d, turf=0, mud=0):
    """Wrap a band of large, irregular plates around the four vertical faces."""
    rng = Random(u*512 + v)
    length = 2*(w+d)
    fill(u+d, v, w, d, "535c2d" if turf else "615643")
    fill(u+d+w, v, w, d, "332b23")
    if turf:
        for _ in range(w*d//60):
            fill(u+d+rng.randrange(w-5), v+rng.randrange(d-2), 5, 2, "626835")
    seeds = [(x+rng.randrange(11), y+rng.randrange(10), rng.choice(
        ("574d3e", "514737", "5d5240", "554c3e")))
        for x in range(-14, length+15, 15) for y in range(-12, h+13, 13)]
    above = [None]*length
    for y in range(h):
        prev = None
        for x in range(length):
            cell = min(seeds, key=lambda p: (p[0]-x)**2 + (p[1]-y)**2)
            colour = cell[2]
            if cell != prev or cell != above[x]:
                if y and x and (x+2*y+u) % 23 < 14:
                    colour = "372f27"
            prev = above[x] = cell
            wave = round(2*sin(x*.19+v) + 1.5*sin(x*.39))
            if turf and y < turf + wave:
                colour = "485126" if y >= turf+wave-2 else "5d652f"
            if mud and y >= h-mud+wave:
                colour = "372921" if y < h-mud+wave+2 else "433227"
            fill(u+x, v+d+y, 1, 1, colour)


# Turf follows the upper terraces. Leave the exposed brass ribs and knee plates alone.
hide(0, 0, 52, 46, 36, 5)
hide(268, 142, 44, 10, 34, 6)
hide(210, 188, 40, 6, 32)
hide(344, 0, 48, 40, 28, 5)
hide(0, 267, 38, 8, 24, 5)
hide(322, 229, 32, 26, 7)
hide(176, 0, 56, 54, 28, 6)
hide(354, 188, 46, 12, 26, 6)
hide(124, 299, 30, 8, 18, 5)
hide(0, 299, 40, 6, 22)
hide(176, 82, 38, 36, 22, 5)
hide(220, 299, 28, 8, 18)
for x in (0, 88):
    hide(x, 82, 20, 36, 24)
hide(444, 82, 16, 27, 18, mud=13)
hide(200, 142, 16, 27, 18, mud=11)
hide(400, 229, 22, 8, 23, mud=10)
hide(256, 267, 22, 8, 23, mud=10)

hide(0, 142, 32, 24, 22, 3)
hide(212, 390, 24, 20, 17)
hide(228, 327, 36, 8, 14, 3)
hide(236, 352, 26, 5, 9, 4)
hide(296, 82, 32, 8, 38)
hide(336, 390, 35, 15, 20)

# Broad upper lip, dark mouth, and the warmer inner surface visible during a roar.
fill(82, 188, 110, 31, "604c3c")
fill(82, 205, 110, 1, "705b45")
fill(124, 267, 116, 24, "755947")
fill(124, 285, 116, 1, "89684e")
fill(124, 289, 116, 2, "51382e")
fill(124, 229, 128, 35, "241719")
fill(346, 267, 100, 30, "673b35")
fill(0, 229, 104, 21, "654638")
fill(0, 245, 104, 1, "92694f")
for x in (145, 173):
    fill(x, 286, 5, 1, "684838")
    fill(x+2, 287, 4, 1, "684838")
fill(160, 285, 4, 2, "684838")
fill(161, 287, 2, 2, "684838")

# Continue the cheek fissures over the step onto the muzzle and its upper face.
for side, bridge, step in ((98, 220, -1), (137, 261, 1)):
    for i, height in enumerate((3, 3, 4, 4, 4, 3, 3, 2, 2, 2, 1, 0)):
        if i < 4:
            fill(bridge + step*(i-4), 412+height, 1, 1, "392f25")
        else:
            fill(side + step*(i-4), 205+height, 1, 1, "433528")
    fill(side + step*3, 209, 1, 2, "433528")
    fill(side + step*4, 211, 1, 2, "433528")
    for i, offset in enumerate((0, 0, 1, 1, 2, 2, 2)):
        fill((99 if step < 0 else 136) - step*offset, 197+i, 1, 1, "433528")

# A shallow, outward-sloping nostril just above each corner of the lip.
for u in (120, 152):
    fill(u, 434, 30, 12, "66503e")
    for y, row in enumerate(("..aaaa..", ".bbbbba.", ".ccdddb.", "..aaacc.", "........")):
        for x, key in enumerate(row):
            if key != ".":
                colour = dict(a="82684d", b="513829", c="39251b", d="332117")[key]
                fill(u+7+(x if u == 120 else 7-x), 441+y, 1, 1, colour)

# Both views see the same eye on the angled face, with one unlit reflection.
fill(80, 434, 36, 10, "68563e")
fill(80, 443, 36, 1, "584432")
for u in (0, 40):
    fill(u, 434, 36, 18, "594633")
    for y, row in enumerate((".aaaaaa.", "abbbbbba", "bccdeccb", "bcdddccb",
                             ".bccccb.", "..aaaa..")):
        for x, key in enumerate(row):
            if key != ".":
                colour = dict(a="9b7e58", b="372418", c="110e0b", d="51351c", e="ead4a2")[key]
                fill(u+10+(x if u == 0 else 7-x), 446+y, 1, 1, colour)
for y in (188, 352):
    glow.paste((0, 0, 0, 0), (498, y, 512, y+9))

fill(82, 390, 34, 12, "564333")
fill(87, 395, 10, 5, "35241e")
fill(88, 396, 8, 3, "744634")
for u, w, h, d, colour, rim, shade in (
        (118, 16, 8, 8, "876432", "aa8446", "614428"),
        (168, 14, 6, 6, "b79458", "d0b273", "866539")):
    fill(u, 390, 2*(w+d), h+d, colour)
    fill(u+d, 390, w, d, rim)
    fill(u+w+d, 390, w, d, shade)
    fill(u, 390+d, 2*(w+d), 1, rim)
    fill(u, 389+d+h, 2*(w+d), 1, shade)

skin.save(base / "behemoth.png")
glow.save(base / "behemoth_glow.png")
