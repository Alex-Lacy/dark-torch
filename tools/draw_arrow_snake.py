"""Paint the ArrowSnake box UVs in model order."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/malkuth"
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(34)

# Material, UV origin, width, height, depth
boxes = [
    ("roof", 0, 0, 3, 2, 14),
    ("point", 34, 0, 2, 2, 3),
    ("keel", 44, 0, 1, 1, 2),
    ("keel", 50, 0, 1, 1, 9),
    ("tongue", 70, 0, 3, 1, 14),
    ("tip", 104, 0, 2, 1, 3),
    ("eye", 114, 0, 1, 2, 4),
    ("eye", 0, 16, 1, 2, 4),
    ("scale", 10, 16, 3, 3, 5),
    ("scale", 26, 16, 3, 3, 5),
    ("scale", 42, 16, 3, 3, 5),
    ("scale", 58, 16, 3, 3, 5),
    ("scale", 74, 16, 3, 2, 5),
    ("tail", 90, 16, 2, 2, 5),
    ("tail", 104, 16, 2, 2, 5),
    ("tail", 0, 24, 1, 1, 5),
]

def shade(mat, face, x, y, w, h):
    if mat == "eye":
        if face == 3 or (face in (2, 4) and y == 0 and x in (1, 2)):
            return ("fffbc3" if y == 0 else "d6ab49"), True
        return "090e10", False
    if (mat == "roof" and face == 1) or (mat == "tongue" and face == 0):
        if x == 1:
            return rng.choice(["572428", "702a25"]), False
        return ("ffe2a1" if y % 4 == 1 else "bc5532"), False
    if face == 1:
        return "443e30", False
    if mat in ("tip", "tongue"):
        return rng.choice(["282924", "34342c", "202323"]), False
    if mat == "keel":
        return rng.choice(["2c3836", "424b41"]), False

    # Broken chevrons along the spine, pale flecks at the belly seam.
    palette = ["080d10", "10171a", "192326", "293536", "53605a"]
    k = rng.choice([0, 1, 1, 2])
    if face == 0:
        k = 3 if (y + abs(x-w//2)) % 4 == 0 else k
        if x == w//2 and y % 4 == 0:
            k = 4
    elif face in (2, 4):
        if y == 0 and x % 4 == 1:
            k = 3
        if y == h-1:
            k = 0 if mat == "roof" else (4 if x % 4 == 1 else 2)
    return palette[k], False

for mat, u, v, w, h, d in boxes:
    for face, (a, b, width, height) in enumerate([
        (d, 0, w, d), (d+w, 0, w, d),
        (0, d, d, h), (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
    ]):
        for y in range(height):
            for x in range(width):
                pixel = (u+a+x, v+b+y)
                color, lit = shade(mat, face, x, y, width, height)
                rgba = tuple(bytes.fromhex(color)) + (255,)
                skin.putpixel(pixel, rgba)
                if lit:
                    glow.putpixel(pixel, rgba)

skin.save(out / "arrow_snake.png")
glow.save(out / "arrow_snake_glow.png")
