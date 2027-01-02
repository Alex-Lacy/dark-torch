"""Repaint SleeperUnderFloor at one texel per model unit."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

PALETTE = {
    "a": "#112434",
    "b": "#204456",
    "c": "#336673",
    "d": "#4c8a91",
    "e": "#80aaad",
    "f": "#a2c4bd",
    "g": "#c6dbcc",
    "h": "#648892",
    "i": "#345064",
    "j": "#192632",
    "k": "#091521",
    "W": "#ebfff2",
    "T": "#60eee2",
    "B": "#b8e6e1",
}

# UV origin, width, height, depth, material and optional front pixel rows.
# A dot cuts out a pixel. Capitals emit light.
BOXES = [
    (0, 0, 20, 19, 3, 'a'),
    (46, 0, 16, 17, 3, 'e', 'iiheeffggfffehii', 'iheffgggggfffehi', 'heffgggggggfffeh', 'efggffffffgggffe', 'ehiiiihffhiiiihh', 'hheeeehffheeeehh', 'iheeeehffheeeehi', 'iheeeehffheeeehi', 'iihhhheffeehhhii', 'hiiiiheffehiiiih', 'eheeheeffeeheehe', 'efeefehiiheefefe', 'hefffeeeeeefffeh', 'heffeehjjheeffeh', 'iheeeijjjjieeehi', 'iheefeihhiefeehi', 'iihheeffffeehhii'),
    (84, 0, 12, 3, 3, 'e'),
    (0, 22, 8, 2, 3, 'h'),
    (22, 22, 2, 5, 2, 'f', 'ef', 'ff', 'fg', 'gg', 'ii'),
    (30, 22, 4, 2, 1, 'i', 'ijji', 'jkkj'),
    (40, 22, 18, 3, 3, 'b', 'aabbccbbabbbbbbaaa', 'bbccccbaabbccbbbaa', 'ccbbbaaaabbbaaabbb'),
    (82, 22, 3, 5, 2, 'b'),
    (92, 22, 3, 4, 2, 'b'),
    (102, 22, 5, 4, 1, 'i', 'iWWWi', 'WTkTW', 'WTkTW', 'iWWWi'),
    (114, 22, 5, 4, 1, 'h', 'eeffe', 'eeeee', 'ihhhi', 'ajjja'),
    (0, 29, 6, 12, 2, 'b'),
    (16, 29, 4, 9, 2, 'c'),
    (28, 29, 3, 6, 2, 'b'),
    (38, 29, 2, 6, 2, 'c'),
    (46, 29, 4, 7, 2, 'b'),
    (58, 29, 2, 4, 2, 'c'),
    (66, 29, 5, 4, 1, 'i', 'iWWWi', 'WTkTW', 'WTkTW', 'iWWWi'),
    (78, 29, 5, 4, 1, 'h', 'eeffe', 'eeeee', 'ihhhi', 'ajjja'),
    (90, 29, 6, 12, 2, 'b'),
    (106, 29, 4, 9, 2, 'c'),
    (118, 29, 3, 6, 2, 'b'),
    (0, 43, 2, 6, 2, 'c'),
    (8, 43, 4, 7, 2, 'b'),
    (20, 43, 2, 4, 2, 'c'),
    (28, 43, 10, 8, 1, '.', '....BB....', '...BBBB...', '..BBBBBB..', '.BB.BBBBB.', 'BBBBBBBB.B', '.BBBB.BBB.', '..B.BBBB..', '....BB....'),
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

folder = Path("src/main/resources/assets/darktorch/textures/entity/yesod")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "sleeper_under_floor.png")
glow.save(folder / "sleeper_under_floor_glow.png")
