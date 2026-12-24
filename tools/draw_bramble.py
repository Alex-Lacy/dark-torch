"""Paint the Bramble cube nets in model order."""
from pathlib import Path
from random import Random

from PIL import Image


PALETTE = {
    "grey": "888888",
    "bark": "201716 392524 53352b 814830 a36b43",
    "thorn": "6a2c24 ab4b2a e38439 f7bc61 ffe49c",
    "leaf": "142622 244137 406746 75934a b7bb62",
    "bud": "541717 922525 c73b21 eb642a ffa743",
    "*": "ffcc58",
}

# Atlas origin, width, height, depth, material and optional front pixel rows.
BOXES = [
    (0, 0, 8, 8, 8, 'grey'),
    (32, 0, 8, 12, 4, 'grey'),
    (56, 0, 4, 12, 4, 'grey'),
    (72, 0, 5, 2, 2, 'leaf'),
    (86, 0, 5, 2, 2, 'bark'),
    (100, 0, 2, 2, 5, 'bark'),
    (114, 0, 1, 3, 1, 'thorn'),
    (0, 16, 4, 12, 4, 'grey'),
    (16, 16, 5, 2, 2, 'leaf'),
    (30, 16, 5, 2, 2, 'bark'),
    (44, 16, 2, 2, 5, 'bark'),
    (58, 16, 1, 3, 1, 'thorn'),
    (62, 16, 4, 12, 4, 'grey'),
    (78, 16, 5, 2, 2, 'leaf'),
    (92, 16, 5, 2, 2, 'bark'),
    (106, 16, 2, 2, 5, 'bark'),
    (120, 16, 1, 3, 1, 'thorn'),
    (0, 32, 4, 12, 4, 'grey'),
    (16, 32, 5, 2, 2, 'leaf'),
    (30, 32, 5, 2, 2, 'bark'),
    (44, 32, 2, 2, 5, 'bark'),
    (58, 32, 1, 3, 1, 'thorn'),
    (62, 32, 10, 3, 2, 'bark'),
    (86, 32, 10, 3, 2, 'leaf'),
    (110, 32, 2, 3, 1, 'thorn'),
    (0, 48, 7, 2, 2, 'leaf'),
    (18, 48, 7, 2, 2, 'bark'),
    (36, 48, 10, 2, 2, 'bark'),
    (60, 48, 1, 2, 1, 'thorn'),
    (64, 48, 1, 3, 1, 'thorn'),
    (68, 48, 2, 9, 3, 'bark'),
    (78, 48, 4, 2, 4, 'leaf'),
    (94, 48, 1, 2, 2, 'thorn'),
    (100, 48, 2, 6, 2, 'leaf'),
    (108, 48, 1, 3, 1, 'thorn'),
    (112, 48, 1, 4, 2, 'thorn'),
    (118, 48, 2, 9, 3, 'bark'),
    (0, 60, 4, 2, 4, 'leaf'),
    (16, 60, 1, 2, 2, 'thorn'),
    (22, 60, 2, 6, 2, 'leaf'),
    (30, 60, 1, 3, 1, 'thorn'),
    (34, 60, 1, 4, 2, 'thorn'),
    (40, 60, 1, 5, 1, 'leaf'),
    (44, 60, 3, 3, 3, 'bud', '232', '4*3', '121'),
    (56, 60, 1, 8, 1, 'leaf'),
    (60, 60, 2, 4, 2, 'thorn'),
]

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(731)


def face(u, v, width, height, material, light, rows=()):
    colors = PALETTE[material].split()
    grain = [rng.choice([0, 0, -1, 1]) for _ in range(width)]
    for j in range(height):
        for i in range(width):
            tone = 2 + light + grain[i] + rng.choice([-1, 0, 0, 0, 1])
            if j == height - 1 and height > 1:
                tone -= 1
            elif j == 0 and height > 2:
                tone += 1
            mark = rows[j][i] if rows else "."
            if mark.isdigit():
                tone = int(mark)
            color = colors[max(0, min(len(colors) - 1, tone))]
            if mark in PALETTE:
                color = PALETTE[mark].split()[-1]
            pixel = (*bytes.fromhex(color), 255)
            skin.putpixel((u + i, v + j), pixel)
            if mark == "*":
                glow.putpixel((u + i, v + j), pixel)


for x, y, w, h, d, mat, *pattern in BOXES:
    face(x + d, y, w, d, mat, 1)
    face(x + d + w, y, w, d, mat, -1)
    face(x, y + d, d, h, mat, 0)
    face(x + d, y + d, w, h, mat, 0, pattern)
    face(x + d + w, y + d, d, h, mat, 0)
    face(x + 2 * d + w, y + d, w, h, mat, 0)

folder = Path("src/main/resources/assets/darktorch/textures/entity/netzach")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "bramble.png")
glow.save(folder / "bramble_glow.png")
