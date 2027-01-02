"""Draw the SleepingLion atlas. Matching pieces reuse their carved or painted details."""
from pathlib import Path
from random import Random

from PIL import Image

rng = Random(260)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
# Texture origin, box dimensions and finish
boxes = [
    (0, 0, 18, 16, 34, "stone"),
    (172, 0, 16, 15, 13, "stone"),
    (104, 0, 22, 18, 12, "ruff"),
    (172, 28, 16, 14, 11, "stone"),
    (92, 55, 14, 7, 4, "brow"),
    (192, 53, 10, 4, 8, "stone"),
    (230, 17, 6, 5, 6, "stone"),
    (212, 65, 6, 2, 2, "nose"),
    (66, 63, 5, 6, 3, "ear"),
    (192, 65, 7, 2, 3, "stone"),
    (160, 46, 4, 1, 1, "eye"),
    (128, 62, 6, 4, 6, "muzzle"),
    (38, 50, 6, 7, 8, "curl"),
    (228, 62, 4, 3, 7, "ruff"),
    (66, 50, 4, 4, 9, "stone"),
    (0, 50, 4, 4, 15, "stone"),
    (140, 30, 4, 4, 12, "ruff"),
    (228, 50, 6, 5, 7, "curl"),
    (226, 28, 7, 14, 8, "stone"),
    (230, 0, 6, 13, 4, "stone"),
    (160, 53, 8, 5, 8, "stone"),
    (38, 65, 3, 4, 5, "toe"),
    (104, 30, 9, 16, 9, "stone"),
    (140, 46, 6, 12, 4, "stone"),
]


def tint(c, amount):
    return tuple(max(0, min(255, v + amount)) for v in bytes.fromhex(c))


def pixel(m, face, x, y, w, h, xy):
    edge = min(x, y, w-1-x, h-1-y)
    base = {"ruff": "b8aa94", "curl": "d0c2aa", "nose": "847764",
            "eye": "544f46", "toe": "e5dac7"}.get(m, "ded4c0")
    tone = rng.choice((-6, -3, 0, 0, 0, 4, 7))
    if edge == 0:
        tone += 10 if y == 0 or x == 0 else -18
    if edge == 0 and rng.random() < .08:
        tone -= 38
    if (x + y//2 + y//5 + xy[1]//8) % 19 == 4:
        tone -= 14
    if face == "front":
        if m == "curl":
            pattern = ["..++..", ".----.", ".-..-.", ".--.-.", "...--.", "+...-.", ".---.."]
            tone += {"-": -46, "+": 24, ".": 0}[pattern[y][x]]
        if m == "ear" and edge:
            tone -= 52
        if m == "muzzle" and (x + y*2) % 4 == 0:
            tone -= 41
        if m == "nose" and y and x in (1, 4):
            tone -= 55
        if m == "stone" and w >= 12 and x in (y//3+2, y//3+3) and y < 6:
            tone += -54 if x == y//3+2 else 21
    return tint(base, tone)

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

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/tiferet"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "sleeping_lion.png")
glow.save(folder / "sleeping_lion_glow.png")
