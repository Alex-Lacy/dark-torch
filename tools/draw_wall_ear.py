"""Repaint the wall ear atlas, including the emissive overlay."""
from pathlib import Path
from random import Random

from PIL import Image

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(812)

# Part, UV origin, width, height, depth in model order.
parts = [
    ('ear', 0, 0, 8, 10, 1),
    ('bowl', 18, 0, 6, 3, 1),
    ('base', 32, 0, 5, 3, 1),
    ('crown', 44, 0, 6, 2, 3),
    ('hook', 62, 0, 2, 4, 3),
    ('rim', 72, 0, 2, 5, 3),
    ('helix', 82, 0, 2, 5, 3),
    ('sweep', 92, 0, 2, 5, 3),
    ('lobe', 102, 0, 4, 4, 3),
    ('fold', 116, 0, 2, 5, 2),
    ('fork', 0, 11, 2, 3, 2),
    ('spur', 8, 11, 1, 3, 2),
    ('bridge', 14, 11, 2, 4, 3),
    ('tragus', 24, 11, 2, 4, 3),
    ('canal', 34, 11, 3, 4, 1),
    ('reed', 42, 11, 1, 2, 1),
]


def faces(u, v, w, h, d):
    yield "top", u+d, v, w, d
    yield "bottom", u+d+w, v, w, d
    yield "side", u, v+d, d, h
    yield "front", u+d, v+d, w, h
    yield "side", u+d+w, v+d, d, h
    yield "back", u+2*d+w, v+d, w, h


clay = [(61, 37, 26), (98, 57, 38), (133, 82, 54), (154, 103, 72),
        (177, 127, 90), (196, 149, 109), (217, 173, 133), (228, 190, 152)]


def paint(name, face, x, y, w, h):
    if name == "canal":
        return ((35, 23, 18) if x == 1 or y in (1, 2) else clay[0]), False
    if name == "reed":
        return ((229, 153, 67) if y == 0 else (114, 66, 30)), y == 0 and face == "front"
    if name in ("ear", "bowl", "base"):
        # Soot gathers under the inner ridge.
        tone = 1 if name == "ear" and 1 <= x <= 5 and 2 <= y <= 7 else 3
    elif face in ("front", "top"):
        tone = 6 if y == 0 or x == w-1 else 5
        if name in ("fold", "fork", "spur", "bridge"):
            tone -= 1
    else:
        tone = 4 if x == 0 else 3
    return clay[tone + rng.choice([-1, 0, 0, 0, 1])], False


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
skin.save(out / "wall_ear.png")
glow.save(out / "wall_ear_glow.png")
