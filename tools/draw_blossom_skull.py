"""Paint the BlossomSkull cube nets in model order."""
from pathlib import Path
from random import Random

from PIL import Image


PALETTE = {
    "bone": "5c4d39 908366 bbb295 ddd4ac fff0c9",
    "stem": "372b1c 61532b 8d7938 b8a457 e9cb78",
    "rose": "47171d 772029 a6372c d85c3d f39157",
    "heart": "33151a 5d2120 94361e c56c26 fbb53c",
    "sash": "30161d 571c24 7d2a2a a24431 ca713d",
    "*": "ffaf36",
    "x": "1d1614",
    "r": "943828",
}

# Atlas origin, width, height, depth, material and optional front pixel rows.
BOXES = [
    (0, 0, 2, 11, 2, 'bone'),
    (8, 0, 8, 2, 4, 'bone'),
    (32, 0, 7, 1, 3, 'bone'),
    (52, 0, 6, 1, 3, 'bone'),
    (70, 0, 5, 1, 3, 'bone'),
    (86, 0, 6, 2, 3, 'bone'),
    (104, 0, 1, 6, 1, 'bone'),
    (0, 13, 8, 2, 5, 'sash'),
    (26, 13, 2, 10, 1, 'sash'),
    (32, 13, 8, 6, 8, 'bone', '32rxxr13', '44321rr2', '32..221r', '1xx21xx2', '1*x00x*1', '321xx123'),
    (64, 13, 6, 2, 5, 'bone', '202020', '313131'),
    (86, 13, 2, 2, 2, 'bone'),
    (94, 13, 4, 4, 2, 'rose'),
    (106, 13, 2, 3, 2, 'rose'),
    (114, 13, 2, 3, 2, 'rose'),
    (0, 27, 3, 2, 2, 'rose'),
    (10, 27, 3, 2, 2, 'rose'),
    (20, 27, 3, 3, 1, 'heart', '122', '3*1', '021'),
    (28, 27, 1, 6, 1, 'stem'),
    (32, 27, 3, 2, 3, 'rose'),
    (44, 27, 2, 1, 2, 'heart'),
    (52, 27, 1, 5, 1, 'stem'),
    (56, 27, 2, 2, 2, 'rose'),
    (64, 27, 2, 5, 1, 'stem'),
    (70, 27, 1, 1, 1, 'stem'),
    (74, 27, 2, 12, 2, 'bone'),
    (82, 27, 3, 3, 3, 'sash'),
    (94, 27, 2, 11, 2, 'bone'),
    (102, 27, 2, 1, 3, 'bone'),
    (112, 27, 3, 2, 3, 'stem'),
    (0, 41, 2, 7, 2, 'bone'),
    (8, 41, 2, 5, 2, 'bone'),
    (16, 41, 2, 1, 2, 'sash'),
    (24, 41, 2, 11, 2, 'bone'),
    (32, 41, 2, 1, 3, 'bone'),
    (42, 41, 3, 2, 3, 'stem'),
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
skin.save(folder / "blossom_skull.png")
glow.save(folder / "blossom_skull_glow.png")
