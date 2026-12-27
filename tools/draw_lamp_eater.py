"""Paint the Lamp-eater's paired wing membranes and fur atlas."""
from math import atan2, hypot, sin
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
light = skin.copy()
rng = Random(923)
palette = "191d29 373039 594346 805c4a ab805c c9a77a ebd4a5 fff0c8 686c78 9295a0 b6bac0 d4d6d2 eae6d6 ffa94e ffe392".split()


def dab(x, y, index, lit=False):
    color = tuple(bytes.fromhex(palette[index])) + (255,)
    skin.putpixel((x, y), color)
    if lit:
        light.putpixel((x, y), color)


def silk(x, z):
    # Broken outer selvedge, radial veins and an eclipse with a gold corona.
    wear = rng.choice([0, 0, 0, 1, 2, 4])
    edge = min(80-x-max(0, z+14)*.11, z+34-0.007*(x-46)**2, 27-z-0.006*max(0, x-39)**2)
    edge += 1.2*sin(x*.45+z*.25)
    # The inner hems overlap under the lamp. Keep the weave intact there.
    if x <= 74 and abs(z) <= 16:
        wear = 0
        edge = max(edge, 0)
    if edge < wear:
        return None
    dx, dy = x-36, z+6
    r = hypot(dx, dy)
    a = atan2(dy, dx)
    if r < 24:
        if hypot(dx-5, dy+6) < 3 or hypot(dx-9, dy+2) < 1.4:
            return 7
        if hypot(dx-2, dy+2) < 11:
            return int(dy > 4)
        if r < 14+sin(a*18):
            return 14 if dy > 0 else 5
        if r < 17:
            return 4 if sin(a*31) > 0 else 3
        if r < 19:
            return 1
        if r < 21:
            return 7
        return 2 if r < 23 else 4
    if edge < 4:
        return 3 if (x+z) % 4 else 6
    if edge < 7 or 10 < edge < 11:
        return 5 if edge < 6 else 4
    if abs(sin(atan2(z, x+12)*18)) < .105:
        return 5
    band = int(hypot(x, z)*.23 + sin(z*.4))
    return rng.choice([10, 11, 12, 12, 6 if band % 4 == 0 else 11])


for x in range(80):
    for row in range(72):
        c = silk(x, 35-row)
        if c is not None:
            u = 72 + 40*((x//20) % 2) + x % 20
            for offset in (0, 20):
                dab(u+offset, row + 73*(x//40), c)


# Width, height, depth and the upper left corner of the box net.
boxes = {
    "mantle": (20, 18, 25, 100, 210),
    "ruff": (24, 21, 11, 68, 150),
    "crest": (14, 4, 8, 0, 205),
    "face": (16, 14, 12, 138, 150),
    "brow": (12, 4, 9, 190, 183),
    "hearth": (16, 15, 18, 0, 150),
    "band": (18, 17, 5, 0, 183),
    "tail": (12, 12, 9, 46, 183),
    "tuft": (8, 9, 5, 148, 183),
    "reed": (2, 6, 2, 62, 205),
    "nectar": (2, 6, 2, 70, 205),
    "eye": (8, 9, 8, 88, 183),
    "palp": (4, 5, 5, 44, 205),
    "comb": (9, 23, 2, 194, 150),
    "shaft": (1, 24, 1, 216, 150),
    "bib": (8, 10, 6, 120, 183),
    "sock": (4, 10, 4, 174, 183),
    "shin": (2, 11, 2, 232, 183),
    "toe": (3, 2, 5, 78, 205),
    "fringe0": (20, 3, 31, 153, 0),
    "fringe1": (20, 3, 31, 153, 34),
    "fringe2": (20, 3, 31, 153, 73),
}

for name, (w, h, d, u, v) in boxes.items():
    if name.startswith("fringe"):
        for i in range(w):
            x = i + int(name[-1])*20
            for j in range(d):
                z = 40-j
                margin = min(z-15+2*sin(x*.2), 40-z-.005*(x-25)**2-3*abs(sin(x*.32)), 60-x)
                if margin < rng.choice([0, 0, 1, 2]):
                    continue
                c = (3, 5, 6, 4, 9, 10, 11, 12)[min(7, int(margin))]
                if margin > 5 and (x-z//4) % 7 == 0:
                    c = 5
                for off in (0, w):
                    dab(u+d+i+off, v+j, c)
        continue
    for i in range(2*(w+d)):
        tuft = rng.randrange(4)
        for j in range(-d, h):
            if j < 0 and not d <= i < d+2*w:
                continue
            y = max(0, j)
            lit = False
            c = 12 - min(3, (y+tuft)//max(2, h//3))
            if (y+tuft) % 6 < 2:
                c = rng.choice([6, 11, 12]) if c > 10 else 5
            if name in ("reed", "shaft", "shin", "toe"):
                c = (2, 3, 4, 3)[i % 4]
            if name == "nectar":
                c, lit = 13, y > 3
            if name == "comb":
                if not d <= i % (w+d) < d+w or j < 0:
                    continue
                t = (i % (w+d))-d
                if i >= w+d:
                    t = w-1-t
                if abs(t-4) > min(y+1, (h-y)//2+1) or (y+t//2) % 3 == 0:
                    continue
                c = 4 if t < 4 else 6
            if name == "eye":
                c = 0 if 1 <= j <= 6 else 2
                if j in (1, 2) and i % 8 in (2, 3):
                    c, lit = 7, True
                elif j == 6:
                    c = 4
            if name == "hearth" and j >= 0 and i % (w+d) < d:
                # Lit attic windows under the scales, one occupied.
                t = i % (w+d)
                if i >= w+d:
                    t = d-1-t
                if 2 <= t < 14 and 4 <= y <= 11:
                    c = 2
                    if t % 4 != 1 and 5+abs(t % 4-3 if t % 4 else 1) <= y <= 10:
                        c, lit = (14 if y < 9 else 13), True
                        if t == 7 and y >= 7 or t in (6, 8) and y >= 9:
                            c, lit = 1, False
            dab(u+i, v+d+j, c, lit)

skin.save(OUT / "lamp_eater.png")
light.save(OUT / "lamp_eater_glow.png")
