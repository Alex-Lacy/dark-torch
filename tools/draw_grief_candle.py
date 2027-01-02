"""Repaint GriefCandle at one texel per model unit."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

PALETTE = {
    "a": "#252c30",
    "b": "#414647",
    "c": "#726755",
    "d": "#a8865a",
    "e": "#c89f69",
    "f": "#edc98c",
    "g": "#ffe7ac",
    "h": "#fff2c7",
    "i": "#945327",
    "R": "#e9681e",
    "O": "#ff9d22",
    "Y": "#ffda44",
    "W": "#fffac0",
}

# UV origin, width, height, depth, material and optional front pixel rows.
# A dot cuts out a pixel. Capitals emit light.
BOXES = [
    (0, 0, 10, 1, 9, 'e'),
    (38, 0, 6, 1, 4, 'f'),
    (58, 0, 3, 1, 5, 'd'),
    (74, 0, 3, 1, 5, 'f'),
    (90, 0, 8, 3, 7, 'd', 'efgffgfe', 'defeeffd', 'cceddefc'),
    (0, 10, 3, 3, 4, 'f', 'ggh', 'feg', 'edf'),
    (14, 10, 3, 3, 4, 'f', 'ghg', 'fgf', 'ded'),
    (28, 10, 4, 3, 2, 'g', 'hhgg', 'gfff', 'fedf'),
    (40, 10, 9, 2, 3, 'c'),
    (64, 10, 6, 7, 4, 'd', 'effffe', 'fggggf', 'fgeegf', 'efddfe', 'decced', 'ceddec', 'cdccdc'),
    (84, 10, 5, 2, 3, 'f'),
    (100, 10, 7, 7, 2, 'c'),
    (0, 21, 6, 5, 4, 'c', 'deffed', 'eiaaie', 'diaaid', 'ciiiic', 'cddddc'),
    (20, 21, 5, 2, 4, 'f', 'efgfe', 'ggefg'),
    (38, 21, 4, 1, 2, 'i'),
    (50, 21, 2, 6, 3, 'e', 'fg', 'gf', 'fe', 'ed', 'ec', 'dc'),
    (60, 21, 1, 4, 2, 'e'),
    (66, 21, 2, 5, 3, 'e', 'gf', 'fg', 'ed', 'fd', 'dc'),
    (76, 21, 2, 4, 2, 'f', 'fe', 'ef', 'gg', 'gf'),
    (84, 21, 2, 6, 3, 'e', 'fg', 'gf', 'fe', 'ed', 'ec', 'dc'),
    (94, 21, 1, 4, 2, 'e'),
    (100, 21, 2, 5, 3, 'e', 'gf', 'fg', 'ed', 'fd', 'dc'),
    (110, 21, 2, 4, 2, 'f', 'fe', 'ef', 'gg', 'gf'),
    (118, 21, 3, 3, 2, 'O', 'ROY', 'OWY', 'YWO'),
    (0, 30, 1, 2, 1, 'Y'),
    (4, 30, 1, 2, 1, 'h'),
    (8, 30, 1, 3, 1, 'g'),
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

folder = Path("src/main/resources/assets/darktorch/textures/entity/binah")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "grief_candle.png")
glow.save(folder / "grief_candle_glow.png")
