"""Repaint WhisperHole at one texel per model unit."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

PALETTE = {
    "a": "#201c19",
    "b": "#493229",
    "c": "#775135",
    "d": "#ac753d",
    "e": "#dca854",
    "f": "#ffdb83",
    "g": "#658778",
    "h": "#304d49",
    "k": "#090e11",
    "i": "#33232a",
    "j": "#94514b",
    "l": "#db8970",
    "m": "#f5ae85",
    "W": "#fff4c7",
    "G": "#f7ad37",
}

# UV origin, width, height, depth, material and optional front pixel rows.
# A dot cuts out a pixel. Capitals emit light.
BOXES = [
    (0, 0, 8, 14, 1, 'b', 'bcdeeedb', 'cdeffedc', 'decaaced', 'ecakkace', 'dakkkkad', 'dakkkkad', 'dcakkacd', 'dcakkacd', 'ecakkacd', 'ecakkacd', 'dgkkkkgd', 'chaaaahc', 'bgcddcgb', 'abccccba'),
    (18, 0, 6, 2, 1, 'c', 'cdeedc', 'bcddcb'),
    (32, 0, 6, 2, 1, 'c', 'cdeedc', 'bccdcb'),
    (46, 0, 2, 2, 1, 'd', 'fe', 'ab'),
    (52, 0, 2, 2, 1, 'c', 'ed', 'ab'),
    (58, 0, 6, 5, 1, '.', 'ceeeec', 'ekkkke', 'dkkkkd', 'dkkkkd', 'bckkcb'),
    (72, 0, 4, 4, 1, '.', 'dkkd', 'ckkc', 'kkkk', 'bccb'),
    (82, 0, 4, 3, 1, 'i', 'jGGj', 'WGkW', 'jWWj'),
    (92, 0, 2, 1, 5, 'j'),
    (106, 0, 2, 1, 5, 'l'),
    (0, 15, 2, 1, 5, 'm'),
    (14, 15, 3, 3, 1, 'e', 'efe', 'f.e', 'ded'),
    (22, 15, 1, 4, 1, 'd'),
    (26, 15, 1, 2, 1, 'e'),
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
