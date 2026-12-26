"""Repaint the writing hand atlas, including the emissive overlay."""
from pathlib import Path
from random import Random

from PIL import Image

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(812)

# Part, UV origin, width, height, depth in model order.
parts = [
    ('hand', 0, 0, 9, 8, 3),
    ('heel', 24, 0, 6, 2, 3),
    ('seal', 42, 0, 4, 2, 2),
    ('index0', 54, 0, 2, 3, 2),
    ('index1', 62, 0, 2, 2, 2),
    ('index2', 70, 0, 2, 2, 2),
    ('index3', 78, 0, 2, 2, 2),
    ('middle0', 86, 0, 2, 3, 2),
    ('middle1', 94, 0, 2, 3, 2),
    ('middle2', 102, 0, 2, 2, 2),
    ('middle3', 110, 0, 2, 2, 2),
    ('ring0', 118, 0, 2, 3, 2),
    ('ring1', 0, 11, 2, 2, 2),
    ('ring2', 8, 11, 2, 2, 2),
    ('ring3', 16, 11, 2, 2, 2),
    ('little0', 24, 11, 2, 2, 2),
    ('little1', 32, 11, 2, 2, 2),
    ('little2', 40, 11, 2, 2, 2),
    ('little3', 48, 11, 2, 1, 2),
    ('thumb0', 56, 11, 2, 3, 2),
    ('thumb1', 64, 11, 2, 2, 2),
    ('thumb2', 72, 11, 2, 2, 2),
    ('thumb3', 80, 11, 2, 1, 2),
]


def faces(u, v, w, h, d):
    yield "top", u+d, v, w, d
    yield "bottom", u+d+w, v, w, d
    yield "side", u, v+d, d, h
    yield "front", u+d, v+d, w, h
    yield "side", u+d+w, v+d, d, h
    yield "back", u+2*d+w, v+d, w, h


ivory = [(141, 83, 57), (176, 114, 77), (202, 145, 103),
         (222, 173, 127), (241, 201, 154), (255, 230, 185)]
gold = (240, 173, 61)
ink = (44, 46, 44)


def paint(name, face, x, y, w, h):
    tone = rng.choice([3, 3, 3, 4])
    if name == "seal":
        return (gold if y == 0 else (130, 73, 31)), False
    if name == "hand":
        if face == "back":
            # Gilt lozenge and a small sun on the back of the hand.
            r = abs(x-4) + abs(y-4)
            if r == 2 or (x == 4 and y < 3):
                return gold, False
            if r < 2:
                return ((255, 228, 142) if not r else ink), not r
        if face == "front" and (y == 2+x//4 or x+y == 9):
            tone = 2
        if y == 7 or face == "side":
            tone -= 1
    elif name == "heel":
        tone -= 1
    elif name == "index3" or (name == "index2" and y == 0):
        return (gold if face == "top" else ink), face == "top"
    elif name == "ring0" and y == 1:
        return gold, False
    elif face == "back" and name.endswith("3"):
        tone = 5
    elif face == "bottom" or (y == h-1 and face in ("front", "side")):
        tone -= 1
    return ivory[tone], False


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
skin.save(out / "writing_hand.png")
glow.save(out / "writing_hand_glow.png")
