"""Paint the Lift Ophan's enamel, spun gold and wax hands."""
from pathlib import Path
from random import Random
from math import hypot
from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(78)
# Shadow to highlight, with a separate honey and blue glass ramp.
colors = [bytes.fromhex(c) for c in (
    "132333 304656 536e79 89a4ab b8ced0 e1ece4 fff9dd fffff9 "
    "553835 99604a d59253 f4c574 fff1af 176181 32b9d1 99faff"
).split()]


def box(u, v, w, h, d, kind, level=0):
    # Both caps, then west, north, east and south in the unfolded strip.
    for face, (dx, dy, width, height) in enumerate([
            (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
            (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]):
        for y in range(height):
            for x in range(width):
                a, b = abs(x-width//2), abs(y-height//2)
                r = hypot(a, b)
                edge = min(x, y, width-1-x, height-1-y)
                cap = face < 2
                lit = False
                fleck = rng.choice([-1, 0, 0, 0, 0, 1])
                c = (4 if cap else 3) + fleck
                if kind == "rim":
                    c = 1 + level if edge == 0 else 3 + level
                    if b == 0:
                        c = [3, 5, 7][level]
                        lit = True
                    if a in (5, 6) and b <= 1:
                        c = 10 + level
                        lit = level > 0
                    if cap and level == 2 and b == 1:
                        c, lit = 6, True
                elif kind in ("clasp", "cuff", "bead"):
                    c = 8 + min(3, edge+1) if cap else [9, 11, 10, 8, 9][y]
                    if cap and a+b < 3:
                        c, lit = [7, 15, 13][a+b], a+b < 2
                    if not cap and a == 0:
                        c, lit = 12, True
                elif kind == "arc":
                    c, lit = (7 if b == 0 else 4+fleck), True
                elif kind == "silk":
                    c = 3 if x == 0 else 5
                    lit = x == 1 or y % 9 == 0
                elif kind == "socket":
                    c = 10 if edge == 0 else 2
                    if cap and b == 0:
                        c, lit = (12 if a < 2 else 6), True
                    if not cap and y == 2:
                        c, lit = 15, True
                elif kind in ("palm", "finger", "tip"):
                    c = (5 if face == 0 else 3) + fleck
                    if face == 0:
                        lit = True
                        if kind == "palm" and (y == 2+a//2 or y == 6-x//4):
                            c = 9
                        if kind == "finger" and y == 1:
                            c = 10
                        if kind == "tip" and y >= 2:
                            c = 12
                    elif face == 1 and kind == "tip" and y > 0:
                        c, lit = 11, True
                elif kind == "eye":
                    c = 4+fleck if cap else 2+fleck
                    if face == 0:
                        c, lit = (6 if r < 7.7 else 4), True
                    elif not cap and y == 0:
                        c, lit = 5, True
                elif kind == "seal":
                    c = 9+fleck
                    if cap:
                        c = 0 if r < 4 else 11
                        if a+b <= 3 and (a == 0 or b == 0):
                            c, lit = 12, True
                elif kind == "iris":
                    c = 13
                    if cap:
                        lit = True
                        c = 6 if r > 5.3 else 0 if r > 4.6 else 14+((x+y) % 2)
                        if r < 3.6:
                            c = 13
                        if r < 2.6:
                            c = 0
                        if (x, y) in [(3, 3), (4, 3), (3, 4), (7, 7)]:
                            c = 7
                p = (u+dx+x, v+dy+y)
                skin.putpixel(p, tuple(colors[c]))
                if lit:
                    glow.putpixel(p, tuple(colors[c]))


for band in range(3):
    box(0, band*12, 17, 3, 5, "rim", band)
    box(48, band*12, 5, 4, 7, "clasp")
box(76, 0, 15, 2, 3, "arc")
box(76, 8, 3, 3, 3, "bead")
box(0, 40, 2, 2, 50, "silk")
box(112, 40, 4, 4, 7, "bead")
box(112, 54, 3, 3, 3, "bead")
box(112, 65, 7, 5, 3, "socket")
box(120, 0, 7, 5, 7, "cuff")
box(152, 0, 11, 3, 9, "palm")
box(200, 0, 3, 2, 7, "finger")
for j, length in enumerate([3, 5, 6, 5]):
    box(152, 16+j*10, 2, 2, length, "finger")
box(176, 16, 2, 2, 4, "tip")
box(0, 100, 17, 6, 17, "eye")
box(72, 100, 15, 2, 15, "eye")
box(136, 100, 13, 3, 13, "eye")
box(196, 100, 9, 2, 9, "seal")
box(0, 132, 11, 1, 11, "iris")

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "lift_ophan.png")
glow.save(OUT / "lift_ophan_glow.png")
