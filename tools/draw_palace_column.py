"""Regenerate the palace column from the repository root with Python and Pillow."""
import json
from math import pi, tan
from pathlib import Path
from random import Random

from PIL import Image

ROOT = Path("src/main/resources/assets/darktorch")
PREFIX = "palace_column_"
rng = Random(740)
palette = [
    (133,147,166), (157,171,186), (179,191,202), (198,208,216),
    (213,221,226), (227,233,235), (241,244,243),
    (124,157,196), (58,104,190), (42,75,134),
    (149,99,55), (230,189,116), (255,221,149),
    (58,70,84), (76,90,105), (95,110,126), (116,132,148),
]


def paint(name, pixel):
    im = Image.new("RGB", (16, 16))
    im.putdata([palette[pixel(x, y)] for y in range(16) for x in range(16)])
    im.save(ROOT / "textures/block/abyss" / (PREFIX + name + ".png"))


def marble(x, y):
    # Hairline blue inclusions stay sparse on long runs of fluting.
    if (x, y) in {(2,5), (3,6), (3,7), (4,8), (5,8), (11,13), (12,14)}:
        return 7
    return rng.choice([3,4,4,4,5,5,6])


def rib(x, y):
    value = marble(x, y)
    if x % 5 in (0, 4):
        return 5 if value == 7 else min(6, value + 1)
    return value


def carving(x, y):
    # A drop cut into the bell with a bright lower lip.
    motif = [
        "....0....",
        "...090...",
        "...098...",
        "..09880..",
        ".0988870.",
        ".0988770.",
        "..08870..",
        "...666...",
    ]
    if y < 8 and x < 9 and motif[y][x] != ".":
        return int(motif[y][x])
    return marble(x, y)


paint("rib", rib)
paint("drop", carving)
paint("flute", lambda x, y: rng.choice([1,2,2,2,3,3]))
paint("plinth", lambda x, y: rng.choice([13,14]) if y % 4 == 3 else rng.choice([14,15,15,15,16]))
paint("gilt", lambda x, y: rng.choice([10,11,11,11,12]))
paint("fracture", lambda x, y: rng.choice([0,1,1,2,2,3,4]) if (x+y//2) % 11 else 0)

elements = []
SIDES = ("north", "south", "west", "east")


def box(a, b, faces, material, angle=0, u=0, v=0):
    element = {"from": a, "to": b, "faces": {}}
    if angle:
        element["rotation"] = {"axis": "y", "origin": [8,8,8], "angle": angle}
    dx, dy, dz = [round(t-s, 4) for s, t in zip(a, b)]
    for side in faces:
        horizontal = side in ("up", "down")
        w = dz if side in ("west", "east") else dx
        h = dz if horizontal else dy
        left, top = (0, 0) if horizontal else (u, v)
        tex = "fracture" if side == "up" and material == "flute" else material
        if material == "drop" and (horizontal or w < 4):
            tex = "stone"
        element["faces"][side] = {"texture": "#" + tex, "uv": [
            left, top, round(left+w, 4), round(top+h, 4)]}
    elements.append(element)


def square(r, low, high, material, surface):
    # Quarter large slabs so even their horizontal faces have one texel per unit.
    for i in (-1, 1):
        for j in (-1, 1):
            faces = ["west" if i < 0 else "east", "north" if j < 0 else "south", surface]
            if surface == "down":
                faces.append("up")
            box([min(8,8+i*r),low,min(8,8+j*r)], [max(8,8+i*r),high,max(8,8+j*r)],
                faces, material, v=4-high+low if material == "plinth" else 0)


def facet(index, radius, width, depth, low, high, material, ends=(), edges=False, **uv):
    # Four cardinal and four diagonal stones. Only the outer skin is visible.
    side = SIDES[index % 4]
    cross = ("west", "east") if index % 4 < 2 else ("north", "south")
    axis = 2 if index % 4 < 2 else 0
    a = [8-width/2, low, 8-width/2]
    b = [8+width/2, high, 8+width/2]
    outer = 8 + (radius if index % 2 else -radius)
    inner = outer + (-depth if index % 2 else depth)
    a[axis], b[axis] = sorted((outer, inner))
    box(a, b, [side, *ends, *(cross if edges else ())], material, 45 if index >= 4 else 0, **uv)


def drum(r, low, high, material, surface=None, depth=3):
    half = round(r*tan(pi/8), 4)
    for i in range(8):
        # Offset adjacent ledges slightly so their corner overlaps never coincide.
        raised = surface and i < 4
        bottom = low - .125 if raised and surface == "down" else low
        top = high + .125 if raised and surface == "up" else high
        finish = "stone" if material == "drop" and i >= 4 else material
        facet(i, r, 2*half, depth, bottom, top, finish,
              [surface] if surface else [], bool(raised))


def shaft(low, high):
    drum(9, low, high, "flute")
    for i in range(8):
        facet(i, 10, 5, 1, low, high, "rib", edges=True, u=(i%3)*5)


def write(name):
    keys = sorted({f["texture"][1:] for e in elements for f in e["faces"].values()})
    names = {"stone": "smooth_palace_marble", "trim": "polished_palace_marble"}
    textures = {key: "darktorch:block/abyss/" + names.get(key, PREFIX+key) for key in keys}
    textures["particle"] = "darktorch:block/abyss/smooth_palace_marble"
    model = {"parent": "minecraft:block/block", "textures": textures, "elements": elements}
    path = ROOT / "models/block/abyss" / (PREFIX + name + ".json")
    path.write_text(json.dumps(model, indent=2)+"\n", encoding="utf8", newline="\n")
    elements.clear()


shaft(0, 16)
write("shaft")

square(13, 0, 4, "plinth", "up")
square(12, 4, 7, "plinth", "up")
drum(11.8, 7, 10, "trim", "up")
drum(11, 10, 11, "gilt")
drum(11, 11, 13, "stone", "up")
shaft(13, 16)
write("base")

shaft(0, 2)
drum(10.6, 2, 4, "stone", "down")
drum(10.6, 4, 5, "gilt")
drum(11, 5, 13, "drop", "down")
drum(12, 13, 14, "stone", "down")
square(13, 14, 16, "trim", "down")
write("capital")

# The break descends across the drum. Split each crossing stone at the
# centre, keeping the fresh-cut faces and omitting buried ends.
heights = [14, 6, 11, 8, 9, 5, 12, 4]
for i, height in enumerate(heights):
    axis = 2 if i % 4 < 2 else 0
    a, b = [4.2721, 0, 4.2721], [11.7279, height, 11.7279]
    a[axis], b[axis] = (8, 17) if i % 2 else (-1, 8)
    faces = ["up", SIDES[i % 4]]
    if height > min(heights):
        faces.extend(SIDES[2:] if axis == 2 else SIDES[:2])
    if height > heights[i ^ 1]:
        faces.append(SIDES[(i % 4) ^ 1])
    box(a, b, faces, "flute", 45 if i >= 4 else 0)

    for k, width in enumerate([2,3]):
        offset = -1.5 if not k else 1
        edge = height - (1 if (i+k)%2 else 3)
        facet(i, 10, width, 1, 0, edge, "rib", ["up"], True, u=2*k)
        rib = elements[-1]
        for key in ("from", "to"):
            rib[key][2-axis] += offset
        cross = SIDES[2:] if axis == 2 else SIDES[:2]
        if edge == height-3:
            del rib["faces"][cross[1-k]]
# Chipped remnants above the highest beds.
box([5,14,0], [9,16,4], [*SIDES,"up"], "fracture", -5)
box([1,11,7], [5,13,11], [*SIDES,"up"], "fracture", 8)
box([10,8,7], [15,9.5,10], [*SIDES,"up"], "fracture", -10)
write("broken")
