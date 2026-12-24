"""Paint the Hollow cube nets in model order."""
from pathlib import Path
from random import Random

from PIL import Image


PALETTE = {
    "flesh": "142523 26413a 426253 73906a a8b77a",
    "rot": "2a1618 502024 893729 bc5833 e88b44",
    "cloth": "11202b 193643 225660 37817b 5ca18b",
    "rag": "161d26 233040 334250 485869 657575",
    "bone": "82573a b8844e d4ac6a f1d597 ffe8ac",
    "*": "ffec80",
    "r": "b54b27",
    "x": "140f12",
    "t": "ffcf79",
}

# Atlas origin, width, height, depth, material and optional front pixel rows.
BOXES = [
    (0, 0, 8, 2, 4, 'cloth', '23rr.321', '110x0123'),
    (24, 0, 2, 8, 3, 'flesh', '2r', '1x', '2r', '31', '23', '22', '1r', '10'),
    (34, 0, 1, 8, 2, 'rot'),
    (40, 0, 8, 2, 4, 'rag', '22rrx.12', '11.23201'),
    (64, 0, 2, 1, 2, 'bone'),
    (72, 0, 1, 1, 2, 'bone'),
    (78, 0, 2, 1, 1, 'bone'),
    (84, 0, 2, 2, 3, 'rot'),
    (94, 0, 3, 3, 4, 'cloth'),
    (0, 11, 8, 2, 8, 'flesh', '21..0rr1', '33221x01'),
    (32, 11, 3, 4, 7, 'flesh', '210', 'x*x', 'rxx', '21r'),
    (52, 11, 1, 5, 6, 'rot'),
    (66, 11, 1, 1, 6, 'rot'),
    (80, 11, 5, 1, 7, 'rot', '1tt1t'),
    (104, 11, 1, 2, 4, 'flesh'),
    (0, 22, 7, 1, 6, 'rot', '2t1tt12'),
    (26, 22, 1, 1, 1, 'bone'),
    (30, 22, 1, 1, 1, 'bone'),
    (34, 22, 3, 4, 3, 'cloth'),
    (46, 22, 2, 3, 2, 'rot'),
    (54, 22, 3, 6, 3, 'flesh', 'r10', '2r1', '21r', '323', '120', '2r1'),
    (66, 22, 1, 3, 1, 'bone'),
    (70, 22, 1, 2, 1, 'bone'),
    (74, 22, 3, 5, 3, 'rag'),
    (86, 22, 2, 1, 2, 'rot'),
    (94, 22, 2, 5, 2, 'flesh'),
    (102, 22, 3, 1, 4, 'rag'),
    (116, 22, 3, 4, 3, 'cloth'),
    (0, 31, 2, 3, 2, 'rot'),
    (8, 31, 3, 6, 3, 'flesh', 'r10', '2r1', '21r', '323', '120', '2r1'),
    (20, 31, 1, 3, 1, 'bone'),
    (24, 31, 1, 2, 1, 'bone'),
    (28, 31, 3, 5, 3, 'rag'),
    (40, 31, 2, 1, 2, 'rot'),
    (48, 31, 2, 5, 2, 'flesh'),
    (56, 31, 3, 1, 4, 'rag'),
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
skin.save(folder / "hollow.png")
glow.save(folder / "hollow_glow.png")
