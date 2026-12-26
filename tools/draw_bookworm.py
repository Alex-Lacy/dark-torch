"""Repaint the bookworm atlas, including the emissive overlay."""
from pathlib import Path
from random import Random

from PIL import Image

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(812)

# Part, UV origin, width, height, depth in model order.
parts = [
    ('head', 0, 0, 5, 5, 3),
    ('collar', 16, 0, 6, 6, 3),
    ('collarRight', 34, 0, 2, 1, 2),
    ('collarLeft', 42, 0, 2, 1, 2),
    ('crop', 50, 0, 7, 6, 3),
    ('cropRight', 70, 0, 2, 1, 2),
    ('cropLeft', 78, 0, 2, 1, 2),
    ('belly', 86, 0, 6, 6, 3),
    ('gut', 104, 0, 7, 6, 3),
    ('gutRight', 0, 9, 2, 1, 2),
    ('gutLeft', 8, 9, 2, 1, 2),
    ('rump', 16, 9, 6, 5, 3),
    ('rumpRight', 34, 9, 2, 1, 2),
    ('rumpLeft', 42, 9, 2, 1, 2),
    ('tail', 50, 9, 5, 5, 3),
    ('tip', 66, 9, 4, 4, 3),
    ('jawRight', 80, 9, 1, 2, 2),
    ('palpRight', 86, 9, 1, 1, 3),
    ('jawLeft', 94, 9, 1, 2, 2),
    ('palpLeft', 100, 9, 1, 1, 3),
]


def faces(u, v, w, h, d):
    yield "top", u+d, v, w, d
    yield "bottom", u+d+w, v, w, d
    yield "side", u, v+d, d, h
    yield "front", u+d, v+d, w, h
    yield "side", u+d+w, v+d, d, h
    yield "back", u+2*d+w, v+d, w, h


paper = [(118, 83, 54), (162, 121, 81), (185, 151, 107),
         (209, 184, 136), (229, 211, 163), (248, 233, 189)]
ink = (49, 34, 24)


def paint(name, face, x, y, w, h):
    if name.startswith("jaw"):
        return (ink if face == "front" else (107, 58, 32)), False
    if name.startswith("palp"):
        return ((255, 191, 80) if face == "front" else (174, 109, 54)), False
    if name.endswith(("Left", "Right")):
        return paper[rng.choice([1, 2])], False
    if name == "head":
        if face == "front":
            if y == 1 and x in (0, 4):
                return ink, False
            if y == 3 and 0 < x < 4:
                return (75, 38, 20), False
        return paper[rng.choice([1, 2, 2, 3])], False
    # Broken rows under the cuticle, interrupted by bright folds.
    tone = rng.choice([4, 4, 5])
    if face == "side":
        if y in (1, 3) and rng.random() < .81:
            tone = rng.choice([2, 3])
        if y == h-1:
            tone = 2
    elif face == "top":
        if y == 1 and x not in (0, w-1) and rng.random() < .85:
            tone = rng.choice([2, 3])
        if y == 0:
            tone = 5
    else:
        tone -= 1
    return paper[tone], False


for name, *rect in parts:
    for face, left, top, width, height in faces(*rect):
        for y in range(height):
            for x in range(width):
                color, lit = paint(name, face, x, y, width, height)
                point = left+x, top+y
                skin.putpixel(point, color)
                if lit:
                    glow.putpixel(point, color)

out = Path("src/main/resources/assets/darktorch/textures/entity/hod")
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "bookworm.png")
glow.save(out / "bookworm_glow.png")
