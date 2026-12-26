"""Paint the ScreechOwl box UVs in model order."""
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
    ("bib", 0, 0, 8, 12, 8),
    ("back", 32, 0, 6, 9, 3),
    ("wing", 50, 0, 6, 9, 2),
    ("hood", 66, 0, 11, 8, 9),
    ("mask", 106, 0, 6, 6, 1),
    ("bill", 120, 0, 2, 3, 2),
    ("jaw", 0, 20, 2, 1, 2),
    ("mask", 8, 20, 5, 6, 2),
    ("eye", 22, 20, 3, 3, 1),
    ("brow", 30, 20, 6, 1, 2),
    ("hood", 46, 20, 2, 3, 4),
    ("wing", 58, 20, 3, 9, 8),
    ("flight", 80, 20, 2, 6, 6),
    ("flight", 96, 20, 2, 6, 4),
    ("cuff", 108, 20, 3, 3, 3),
    ("bone", 0, 37, 3, 2, 3),
    ("bone", 12, 37, 1, 3, 1),
    ("nail", 16, 37, 1, 1, 1),
    ("bone", 20, 37, 1, 4, 1),
    ("nail", 24, 37, 1, 1, 1),
    ("bone", 28, 37, 1, 3, 1),
    ("nail", 32, 37, 1, 1, 1),
    ("bone", 36, 37, 1, 2, 1),
    ("mask", 40, 37, 5, 6, 2),
    ("eye", 54, 37, 3, 3, 1),
    ("brow", 62, 37, 6, 1, 2),
    ("hood", 78, 37, 2, 3, 4),
    ("wing", 90, 37, 3, 9, 8),
    ("flight", 112, 37, 2, 6, 6),
    ("flight", 0, 54, 2, 6, 4),
    ("cuff", 12, 54, 3, 3, 3),
    ("bone", 24, 54, 3, 2, 3),
    ("bone", 36, 54, 1, 3, 1),
    ("nail", 40, 54, 1, 1, 1),
    ("bone", 44, 54, 1, 4, 1),
    ("nail", 48, 54, 1, 1, 1),
    ("bone", 52, 54, 1, 3, 1),
    ("nail", 56, 54, 1, 1, 1),
    ("bone", 60, 54, 1, 2, 1),
]

palettes = {
    "hood": "302d30 51423b 735944 9d805e",
    "bib": "554034 967353 c6aa82 ebd7af",
    "back": "262329 433734 684d3f 82674f",
    "wing": "2a2729 493c36 725846 ab8963",
    "flight": "191d22 302d2d 554539 937557",
    "bone": "896552 b79676 e1c499 fce5bb",
    "nail": "403533 665142 977c60 bd9972",
    "cuff": "483830 846449 b69270 caa97c",
    "mask": "927052 c7aa81 ebdab6 fff0ce",
    "brow": "876643 d3b78d f8e5bc fff5db",
    "bill": "211e21 3e3230 765339 b28954",
    "jaw": "21161a 522b28 8b4832 b87d4c",
}


def shade(mat, face, x, y, w, h):
    if mat == "eye":
        if face == 3 and y == 1:
            return ("fffbd0" if x == 1 else "ffb438"), True
        return ("382820" if y == 2 else "100f13"), False
    k = rng.choice([1, 1, 2, 2, 2, 3])
    if mat in ("wing", "flight", "hood", "bib", "back", "cuff"):
        row = (y + (x + y//3) % 2) % 3
        k = (1, 2, 0)[row] + rng.choice([0, 0, 0, 1])
        if mat == "flight":
            k = int(x % 2 == 0) + int(y == h-2)*2
        if mat == "bib":
            k = 0 if row == 2 and x % 3 == y % 2 else rng.choice([2, 2, 3])
    if mat == "mask":
        k = 1 if y == h-1 or x in (0, w-1) else rng.choice([2, 2, 3])
    if mat == "bone":
        k = 1 if y == h-1 else rng.choice([2, 3])
    if mat == "bill":
        k = max(0, 2-y)
    return palettes[mat].split()[max(0, k-int(face == 1))], False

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

skin.save(out / "screech_owl.png")
glow.save(out / "screech_owl_glow.png")
