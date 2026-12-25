"""Draw the Salamander skin and emissive layer from the model's box layout."""
from pathlib import Path
from random import Random

from PIL import Image

folder = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
folder.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = skin.copy()
rng = Random(57)

# Material, UV origin, width, height, depth
boxes = [
    ("coal", 0, 0, 5, 3, 9),  # body
    ("belly", 28, 0, 4, 3, 7),  # body
    ("fire", 50, 0, 3, 1, 7),  # body
    ("mask", 70, 0, 6, 3, 4),  # head
    ("lip", 90, 0, 5, 2, 2),  # head
    ("chin", 104, 0, 4, 1, 3),  # chin
    ("coal", 0, 12, 4, 3, 4),  # tail
    ("stripe", 16, 12, 3, 2, 4),  # bend
    ("stripe", 30, 12, 2, 2, 4),  # taper
    ("fire", 42, 12, 1, 1, 3),  # spark
    ("eye", 50, 12, 2, 2, 2),  # leftEye
    ("coal", 58, 12, 3, 2, 2),  # leftArm
    ("toe", 68, 12, 2, 1, 2),  # leftArmFoot
    ("claw", 76, 12, 1, 1, 3),  # leftArmFoot
    ("coal", 84, 12, 3, 2, 2),  # leftLeg
    ("toe", 94, 12, 2, 1, 2),  # leftLegFoot
    ("claw", 102, 12, 1, 1, 3),  # leftLegFoot
    ("eye", 110, 12, 2, 2, 2),  # rightEye
    ("coal", 118, 12, 3, 2, 2),  # rightArm
    ("toe", 0, 19, 2, 1, 2),  # rightArmFoot
    ("claw", 8, 19, 1, 1, 3),  # rightArmFoot
    ("coal", 16, 19, 3, 2, 2),  # rightLeg
    ("toe", 26, 19, 2, 1, 2),  # rightLegFoot
    ("claw", 34, 19, 1, 1, 3),  # rightLegFoot
]

def pixel(mat, face, x, y, w, h):
    side = face in ("left", "right")
    if mat == "eye":
        if face in ("front", "left", "right") and y == 1:
            return ("ffdf73" if x == 0 else "160f0d"), x == 0
        return "633728", False
    if mat == "fire" or (mat == "stripe" and (x if side else y) == 2):
        return rng.choice(["ff9026", "ffcd45", "fff1a0", "ffa326"]), True
    if mat in ("coal", "mask") and side and y == 1 and x % 3 != 1:
        return rng.choice(["ff651b", "ffb322"]), True
    if mat == "lip" and face == "front":
        return ("211819" if y or x in (1, 3) else "aa5030"), False
    if mat in ("belly", "chin", "claw"):
        return rng.choice(["d77232", "fba349", "f18e35"]), False
    if face == "top" and rng.random() < .32:
        return rng.choice(["c85426", "893627"]), False
    return rng.choice(["292828", "353233", "443937", "302727"]), False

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

skin.save(folder / "salamander.png")
glow.save(folder / "salamander_glow.png")
