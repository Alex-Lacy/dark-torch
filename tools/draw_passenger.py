"""Draw the Passenger atlas. Matching pieces reuse their carved or painted details."""
from pathlib import Path
from random import Random

from PIL import Image

rng = Random(260)
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
# Texture origin, box dimensions and finish
boxes = [
    (40, 0, 7, 8, 5, "canvas"),
    (24, 32, 6, 5, 1, "flap"),
    (38, 32, 9, 3, 3, "roll"),
    (14, 38, 5, 3, 2, "pocket"),
    (8, 15, 8, 3, 4, "bone"),
    (0, 0, 2, 13, 2, "bone"),
    (8, 22, 9, 2, 5, "rib"),
    (36, 25, 8, 2, 5, "rib"),
    (0, 29, 7, 2, 5, "rib"),
    (8, 0, 8, 7, 8, "face"),
    (38, 38, 6, 1, 3, "teeth"),
    (40, 13, 2, 10, 2, "bone"),
    (48, 13, 2, 9, 2, "bone"),
    (0, 36, 3, 2, 4, "bone"),
    (56, 13, 2, 7, 2, "bone"),
    (0, 15, 2, 6, 2, "bone"),
    (28, 38, 2, 2, 3, "hand"),
]


def tint(c, amount):
    return tuple(max(0, min(255, v + amount)) for v in bytes.fromhex(c))


def pixel(m, face, x, y, w, h, xy):
    edge = min(x, y, w-1-x, h-1-y)
    if face == "front":
        if m == "face":
            mask = ["........", "......+.", "........", ".##..##.", ".##..##.", "...##...", "..|..|.."]
            c = mask[y][x]
            if c != ".":
                return tint({"#": "181f27", "+": "ffffff", "|": "444953"}[c], 0)
        if m == "teeth":
            return tint("626674" if x % 2 else "dadee0", 0)
        if m == "flap" and x == 3 and y >= 2:
            return tint("d5ae72" if y == 3 else "493933", 0)
    if m in ("canvas", "roll", "flap", "pocket"):
        strap = x in (1, w-2) and m != "pocket"
        color = "49392e" if strap else ("827161" if m == "roll" else "65554a")
    else:
        color = "bac1c2" if m != "rib" or x != w//2 else "d7dcda"
    if face == "top" and rng.random() < .14:
        glow.putpixel(xy, (215, 240, 255, 255))
        return (226, 245, 255)
    return tint(color, rng.randint(-16, 12) - (21 if edge == 0 else 0))

for u, v, w, h, d, material in boxes:
    for face, a, b, width, height in (
        ("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
        ("left", 0, d, d, h), ("front", d, d, w, h),
        ("right", d + w, d, d, h), ("back", 2 * d + w, d, w, h),
    ):
        for y in range(height):
            for x in range(width):
                xy = (u + a + x, v + b + y)
                skin.putpixel(xy, pixel(material, face, x, y, width, height, xy))

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chokmah"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "passenger.png")
glow.save(folder / "passenger_glow.png")
