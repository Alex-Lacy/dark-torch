"""Repaint WhisperHole at one texel per model unit."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

PALETTE = {
    "a": "#34291d",
    "b": "#71502e",
    "c": "#946b36",
    "d": "#b58a48",
    "e": "#c9a15b",
    "f": "#e6c47d",
    "g": "#8e8758",
    "k": "#090a0b",
    "i": "#382626",
    "j": "#94514b",
    "l": "#db8970",
    "m": "#f5ae85",
    "W": "#fff4c7",
    "G": "#eda22c",
    "r": "#88491c",
}

# UV origin, width, height, depth, material and optional front pixel rows.
# A dot cuts out a pixel. Capitals emit light.
BOXES = [
    (0, 0, 12, 16, 1, 'c', 'efffffeeeeed', 'eddeeeddeddc', 'edddc..cdddc', 'eedd....ddec', 'eed......dec', 'edd......ddc', 'eddc....edec', 'edddf..eeddc', 'dedde..ddddc', 'ededd..edddc', 'eddd....dedc', 'eddc....dddc', 'ddc......cdc', 'gddfeeeeeddb', 'cdddddcdgdcb', 'bcccccbbccbb'),
    (26, 0, 8, 13, 1, 'k'),
    (44, 0, 2, 2, 1, 'b', 'fa', 'ad'),
    (50, 0, 2, 2, 1, 'b', 'af', 'da'),
    (56, 0, 2, 2, 1, 'b', 'ae', 'da'),
    (62, 0, 2, 2, 1, 'b', 'ea', 'ac'),
    (68, 0, 6, 6, 1, 'i', 'iijjii', 'jWrrWj', 'WWGkGW', 'WGkkGW', 'jWGGWj', 'iiWWii'),
    (82, 0, 2, 1, 5, 'j'),
    (96, 0, 2, 1, 5, 'l'),
    (110, 0, 2, 1, 5, 'm'),
]

skin = Image.new("RGBA", (128, 128))
glow = skin.copy()
rng = Random(275)


def paint(x, y, ink, tint):
    if ink == ".":
        return
    rgb = ImageColor.getrgb(PALETTE[ink])
    pixel = tuple(max(0, min(255, v + tint)) for v in rgb) + (255,)
    skin.putpixel((x, y), pixel)
    if ink.isupper():
        glow.putpixel((x, y), pixel)


for u, v, w, h, d, material, *rows in BOXES:
    # Top, underside, two sides, front and back follow the cube unwrap.
    for dx, dy, width, height, shade in (
        (d, 0, w, d, 6), (d+w, 0, w, d, -12),
        (0, d, d, h, -5), (d+w, d, d, h, -4),
        (2*d+w, d, w, h, -8), (d, d, w, h, 0)
    ):
        front = dx == d and dy == d
        for i in range(width):
            streak = rng.choice([-6, -2, 0, 3, 6])
            for j in range(height):
                ink = rows[j][i] if rows and front else material
                edge = 9 if j == 0 else -9 if j == height-1 else 0
                paint(u+dx+i, v+dy+j, ink, shade + edge + streak + rng.randrange(-5, 6))

folder = Path("src/main/resources/assets/darktorch/textures/entity/hod")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "whisper_hole.png")
glow.save(folder / "whisper_hole_glow.png")
