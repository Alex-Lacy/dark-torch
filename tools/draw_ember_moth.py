"""Draw the EmberMoth skin and emissive layer from the model's box layout."""
from pathlib import Path
from random import Random

from PIL import Image

folder = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
folder.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (64, 64))
glow = skin.copy()
rng = Random(57)

# Material, UV origin, width, height, depth
boxes = [
    ("ruff", 0, 0, 3, 3, 3),  # body
    ("ruff", 12, 0, 2, 2, 1),  # body
    ("bands", 18, 0, 2, 2, 4),  # abdomen
    ("tuft", 30, 0, 1, 1, 1),  # abdomen
    ("face", 34, 0, 3, 2, 2),  # head
    ("silk", 44, 0, 1, 1, 3),  # leftFeeler
    ("leftFore", 0, 6, 6, 1, 5),  # leftWing
    ("leftHind", 22, 6, 4, 1, 4),  # leftFan
    ("silk", 38, 6, 1, 1, 3),  # rightFeeler
    ("rightFore", 0, 12, 6, 1, 5),  # rightWing
    ("rightHind", 22, 12, 4, 1, 4),  # rightFan
]

# Read each wing from the hinge out. The pale lozenge sits inside a burnt rim.
fore = ["abbcca", "bcdecb", "cdeadc", "bcdedb", "abbcca"]
hind = ["abca", "bcdb", "cdeb", "abba"]
palette = dict(a="733225", b="e55a22", c="ff992c", d="ffda60", e="fff8be")


def pixel(mat, face, x, y, w, h):
    if mat.endswith(("Fore", "Hind")):
        pattern = fore if mat.endswith("Fore") else hind
        if face in ("top", "bottom"):
            i = x if mat.startswith("left") else w-1-x
            key = pattern[y][i]
        else:
            key = "bcabca"[x]
        return palette[key], key in "cde"
    if mat == "face" and face == "front" and x != 1:
        return ("301f1a" if not y else "6f3720"), False
    if mat == "bands":
        i = x if face in ("left", "right") else y
        return ("ffa637" if i % 2 else "8e4429"), i % 2 == 1
    if mat == "silk":
        return ("ffdc86" if face == "front" else "bc693e"), face == "front"
    return rng.choice(["fff2c4", "ffd797", "efb46c"]), mat == "tuft"

for material, u, v, w, h, d in boxes:
    for face, x0, y0, width, height in [
        ("top", d, 0, w, d), ("bottom", d+w, 0, w, d),
        ("right", 0, d, d, h), ("front", d, d, w, h),
        ("left", d+w, d, d, h), ("back", 2*d+w, d, w, h),
    ]:
        for y in range(height):
            for x in range(width):
                color, light = pixel(material, face, x, y, width, height)
                point = (u+x0+x, v+y0+y)
                rgb = bytes.fromhex(color)
                skin.putpixel(point, tuple(rgb))
                if light:
                    glow.putpixel(point, tuple(rgb))

skin.save(folder / "ember_moth.png")
glow.save(folder / "ember_moth_glow.png")
