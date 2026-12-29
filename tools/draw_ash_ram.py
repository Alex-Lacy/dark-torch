"""Draw the AshRam skin and emissive layer from the model's box layout."""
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
    ("hide", 0, 0, 8, 9, 16),  # body
    ("mantle", 48, 0, 10, 10, 7),  # body
    ("rump", 82, 0, 9, 9, 6),  # body
    ("cream", 112, 0, 2, 5, 2),  # tail
    ("mantle", 0, 25, 7, 9, 6),  # neck
    ("bib", 26, 25, 5, 8, 3),  # neck
    ("face", 42, 25, 6, 7, 6),  # head
    ("nose", 66, 25, 4, 4, 5),  # head
    ("blaze", 84, 25, 2, 4, 2),  # head
    ("cream", 92, 25, 3, 2, 5),  # jaw
    ("ear", 108, 25, 4, 2, 1),  # leftEar
    ("horn", 0, 40, 3, 3, 4),  # leftHorn0
    ("horn", 14, 40, 3, 3, 4),  # leftHorn1
    ("horn", 28, 40, 3, 3, 4),  # leftHorn2
    ("horn", 42, 40, 3, 3, 4),  # leftHorn3
    ("horn", 56, 40, 2, 2, 4),  # leftHorn4
    ("horn", 68, 40, 2, 2, 4),  # leftHorn5
    ("tip", 80, 40, 1, 1, 3),  # leftHorn6
    ("tip", 88, 40, 1, 1, 2),  # leftHorn7
    ("leg", 94, 40, 3, 6, 4),  # leftFore
    ("sock", 108, 40, 2, 5, 2),  # leftForeShin
    ("hoof", 116, 40, 3, 2, 3),  # leftForeShin
    ("leg", 0, 50, 3, 6, 4),  # leftHind
    ("sock", 14, 50, 2, 5, 2),  # leftHindShin
    ("hoof", 22, 50, 3, 2, 3),  # leftHindShin
    ("ear", 34, 50, 4, 2, 1),  # rightEar
    ("horn", 44, 50, 3, 3, 4),  # rightHorn0
    ("horn", 58, 50, 3, 3, 4),  # rightHorn1
    ("horn", 72, 50, 3, 3, 4),  # rightHorn2
    ("horn", 86, 50, 3, 3, 4),  # rightHorn3
    ("horn", 100, 50, 2, 2, 4),  # rightHorn4
    ("horn", 112, 50, 2, 2, 4),  # rightHorn5
    ("tip", 0, 60, 1, 1, 3),  # rightHorn6
    ("tip", 8, 60, 1, 1, 2),  # rightHorn7
    ("leg", 14, 60, 3, 6, 4),  # rightFore
    ("sock", 28, 60, 2, 5, 2),  # rightForeShin
    ("hoof", 36, 60, 3, 2, 3),  # rightForeShin
    ("leg", 48, 60, 3, 6, 4),  # rightHind
    ("sock", 62, 60, 2, 5, 2),  # rightHindShin
    ("hoof", 70, 60, 3, 2, 3),  # rightHindShin
]

tones = {
    "hide": "787975", "mantle": "585c5b", "rump": "888983",
    "leg": "676862", "sock": "393c3b", "hoof": "242425",
    "bib": "bdb9a7", "cream": "dad2bb", "ear": "af8570",
    "horn": "d0b183", "tip": "805837", "face": "424344",
    "blaze": "efe2c6", "nose": "68625b",
}


def pixel(mat, face, x, y, w, h):
    side = face in ("left", "right")
    if mat == "face" and side:
        i = x if face == "left" else w-1-x
        if i < 3 and y in (2, 3):
            return ("f9bb54" if y == 3 and i != 1 else "1b1917"), False
        if i <= 2 and y == 1:
            return "ece1c7", False
    if mat == "nose" and face == "front" and y == 2 and x in (0, 3):
        return "201d1b", False
    value = rng.choice([-9, -4, 0, 0, 5, 11])
    if face == "bottom":
        value -= 18
    elif face == "top":
        value += 13
    elif mat in ("hide", "mantle", "rump", "leg", "bib"):
        value += 14 if y < h//3 + rng.randrange(2) else -15 if y >= h-2 else 0
        if mat == "mantle" and y > 4 and rng.random() < .18:
            value += 45
    if mat == "horn":
        value += [-34, 18, 0, -10][x if side else y % 4]
    if mat == "hoof" and face == "front" and x == 1:
        value -= 18
    return "".join(f"{max(0, min(255, c+value)):02x}" for c in bytes.fromhex(tones[mat])), False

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

skin.save(folder / "ash_ram.png")
glow.save(folder / "ash_ram_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "ash_ram.py"))
