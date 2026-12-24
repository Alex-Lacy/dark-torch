"""Repaint the Selenite atlas. Matching appendages reuse the same material."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

folder = Path("src/main/resources/assets/darktorch/textures/entity/yesod/")
folder.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(42)

# UV origin and box dimensions
atlas = {
    "heart": (0, 0, 8, 6, 7),
    "keel": (30, 0, 4, 3, 4),
    "shell": (46, 0, 11, 11, 7),
    "crown": (82, 0, 7, 1, 5),
    "eye": (106, 0, 9, 9, 1),
    "nape": (0, 18, 7, 7, 2),
    "rim": (18, 18, 2, 7, 6),
    "prong": (34, 18, 1, 5, 2),
    "palp": (40, 18, 1, 7, 2),
    "bead": (46, 18, 2, 2, 3),
    "arm": (56, 18, 10, 2, 2),
    "knee": (80, 18, 4, 3, 3),
    "blade": (94, 18, 3, 10, 2),
    "spike": (104, 18, 2, 7, 1),
}

palette = "132039 273955 48617b 7997ac afc9d5 dbe8e8 fff9df".split()


def pixel(k, face, x, y, w, h):
    if k in ("eye", "nape") and face in (3, 5):
        a, b = abs(x - w//2), abs(y - h//2)
        if k == "eye" and (a + b <= 2 or (a == 0 and b == 3)):
            return ("ffffff" if a + b < 2 else "72fafa"), True
        return palette[3 if a + b == w//2 + 1 else int(a + b >= 4)], False
    if k == "bead" or (k == "knee" and y == 1 and x == 1):
        return "8cffff", True
    shade = 5 - int(y >= h*.6) - int(y == h-1) - int(face == 1)
    if k in ("arm", "heart", "palp", "keel"):
        shade -= 3
    elif k == "spike":
        shade = 3 - y//2
    elif k == "blade":
        shade -= int(x == 0) + 2 * int(y == 7)
    elif k in ("shell", "rim") and (x + y//2) % 5 == 0:
        shade -= 1
    shade += rng.choice([0, 0, 0, 1, -1])
    return palette[min(6, max(0, shade))], False

for material, (u, v, width, height, depth) in atlas.items():
    for face, (dx, dy, a, b) in enumerate([
        (depth, 0, width, depth), (depth + width, 0, width, depth),
        (0, depth, depth, height), (depth, depth, width, height),
        (depth + width, depth, depth, height), (2 * depth + width, depth, width, height)
    ]):
        for y in range(b):
            for x in range(a):
                color, lit = pixel(material, face, x, y, a, b)
                point = u + dx + x, v + dy + y
                skin.putpixel(point, ImageColor.getrgb("#" + color))
                if lit:
                    glow.putpixel(point, skin.getpixel(point))

skin.save(folder / "selenite.png")
glow.save(folder / "selenite_glow.png")
