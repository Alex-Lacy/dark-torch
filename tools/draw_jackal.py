"""Paint jackal in model UV order. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/malkuth")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(34)

# Origin, width, height, depth and material
boxes = [
    (0, 0, 6, 7, 7, "hide"),  # body
    (26, 0, 5, 5, 6, "hide"),  # body
    (48, 0, 5, 6, 4, "hide"),  # body
    (66, 0, 4, 2, 14, "saddle"),  # body
    (102, 0, 5, 6, 5, "saddle"),  # neck
    (0, 16, 4, 5, 3, "bib"),  # neck
    (14, 16, 5, 5, 5, "face"),  # head
    (34, 16, 3, 2, 4, "hide"),  # head
    (48, 16, 2, 1, 2, "black"),  # head
    (56, 16, 2, 1, 5, "black"),  # jaw
    (70, 16, 3, 3, 6, "hide"),  # tail
    (88, 16, 3, 3, 4, "black"),  # brush
    (102, 16, 2, 2, 2, "black"),  # brush
    (110, 16, 2, 5, 1, "ear"),  # earLeft
    (116, 16, 1, 2, 1, "black"),  # earLeft
    (0, 26, 3, 7, 3, "sock"),  # foreLeft
    (12, 26, 2, 6, 2, "sock"),  # foreLeftShin
    (20, 26, 2, 1, 3, "black"),  # foreLeftShin
    (30, 26, 3, 7, 5, "sock"),  # hindLeft
    (46, 26, 2, 6, 2, "sock"),  # hindLeftShin
    (54, 26, 2, 1, 3, "black"),  # hindLeftShin
    (64, 26, 2, 5, 1, "ear"),  # earRight
    (70, 26, 1, 2, 1, "black"),  # earRight
    (74, 26, 3, 7, 3, "sock"),  # foreRight
    (86, 26, 2, 6, 2, "sock"),  # foreRightShin
    (94, 26, 2, 1, 3, "black"),  # foreRightShin
    (104, 26, 3, 7, 5, "sock"),  # hindRight
    (120, 26, 2, 6, 2, "sock"),  # hindRightShin
    (0, 38, 2, 1, 3, "black"),  # hindRightShin
]

colors = {
    "saddle": "544e46 383837 26282b 16191d",
    "hide": "383435 564039 80533b 493632",
    "sock": "855339 523934 302729 18191c",
    "black": "322d2c 252427 18191c 100f13",
    "bib": "cfaa75 ad8057 825439 553832",
    "face": "513a33 86553a 513633 b58459",
    "ear": "16191c 332825 704032 372c29",
}


def pixel(x, y, color):
    skin.putpixel((x, y), (*bytes.fromhex(color), 255))


for u, v, w, h, d, material in boxes:
    # Break up the lower edge of each band with short locks.
    for i in range(2 * (w + d)):
        edge = rng.choice([-1, 0, 0, 1])
        for j in range(-d, h):
            if j < 0 and not d <= i < d + 2 * w:
                continue
            row = (j + edge * 0.45) / h if j >= 0 else (0 if i < d + w else 1)
            tone = max(0, min(3, int(row * 3 + rng.uniform(-0.45, 0.8))))
            pixel(u + i, v + d + j, colors[material].split()[tone])

    def mark(i, j, color, lit=False):
        x, y = u + d + i, v + d + j
        pixel(x, y, color)
        if lit:
            glow.putpixel((x, y), skin.getpixel((x, y)))

    if material == "face":
        for i in (-2, -1, 0, 4, 5, 6):
            mark(i, 1, "241d1c")
            mark(i, 2, "151316")
            mark(i, 3, "392525")
        for i in (-1, 0, 4, 5):
            mark(i, 2, "ffda68", True)
        for i in (0, 4):
            mark(i, 1, "ca8750")
    if material == "ear" and w == 2:
        for i in (0, 1):
            mark(i, 1, "ae6243")
            mark(i, 2, "7d3b31")

skin.save(out / "jackal.png")
glow.save(out / "jackal_glow.png")
