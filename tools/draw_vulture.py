"""Paint vulture in model UV order. Run from the repository root."""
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
    (0, 0, 8, 9, 11, "mantle"),  # body
    (38, 0, 7, 7, 3, "coverts"),  # body
    (58, 0, 6, 6, 5, "flight"),  # body
    (80, 0, 6, 2, 6, "flight"),  # fan
    (104, 0, 4, 2, 3, "quill"),  # fan
    (0, 20, 8, 3, 7, "ruff"),  # collar
    (30, 20, 6, 3, 3, "ruff"),  # collar
    (48, 20, 3, 7, 3, "bare"),  # neck
    (60, 20, 5, 5, 5, "mask"),  # head
    (80, 20, 3, 2, 3, "horn"),  # head
    (92, 20, 2, 3, 2, "talon"),  # head
    (100, 20, 2, 1, 3, "horn"),  # mandible
    (110, 20, 3, 5, 3, "mantle"),  # legLeft
    (0, 30, 2, 4, 2, "horn"),  # legLeft
    (8, 30, 3, 1, 4, "horn"),  # legLeft
    (22, 30, 1, 1, 2, "talon"),  # legLeft
    (28, 30, 1, 1, 2, "talon"),  # legLeft
    (34, 30, 3, 8, 10, "mantle"),  # wingLeft
    (60, 30, 2, 5, 9, "coverts"),  # wingLeft
    (82, 30, 2, 7, 6, "flight"),  # wristLeft
    (98, 30, 1, 4, 6, "coverts"),  # wristLeft
    (112, 30, 1, 2, 5, "quill"),  # tipLeft0
    (0, 48, 1, 2, 6, "quill"),  # tipLeft1
    (14, 48, 1, 2, 5, "quill"),  # tipLeft2
    (26, 48, 1, 2, 3, "quill"),  # tipLeft3
    (34, 48, 3, 5, 3, "mantle"),  # legRight
    (46, 48, 2, 4, 2, "horn"),  # legRight
    (54, 48, 3, 1, 4, "horn"),  # legRight
    (68, 48, 1, 1, 2, "talon"),  # legRight
    (74, 48, 1, 1, 2, "talon"),  # legRight
    (80, 48, 3, 8, 10, "mantle"),  # wingRight
    (106, 48, 2, 5, 9, "coverts"),  # wingRight
    (0, 66, 2, 7, 6, "flight"),  # wristRight
    (16, 66, 1, 4, 6, "coverts"),  # wristRight
    (30, 66, 1, 2, 5, "quill"),  # tipRight0
    (42, 66, 1, 2, 6, "quill"),  # tipRight1
    (56, 66, 1, 2, 5, "quill"),  # tipRight2
    (68, 66, 1, 2, 3, "quill"),  # tipRight3
]

colors = {
    "mantle": "625446 453e39 302d2c 211f20",
    "coverts": "846b50 56483b 403732 2b2928",
    "flight": "3b3835 2a292b 201f22 131519",
    "quill": "52504a 333336 252528 17181c",
    "ruff": "efdbaf c7af85 958061 72604c",
    "bare": "af5941 813c32 602e29 412224",
    "mask": "d28758 a54d35 6b2d25 49252a",
    "horn": "f6cc7a d09245 aa632c 69391f",
    "talon": "48403a 362c29 221f21 151418",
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

    if material == "mask":
        for i in (-2, -1, 0, 4, 5, 6):
            mark(i, 1, "482421")
            mark(i, 2, "211a19")
            mark(i, 3, "542720")
        for i in (-1, 0, 4, 5):
            mark(i, 2, "ffefab", True)
        for i in (0, 4):
            mark(i, 1, "dd8855")
    if material in ("quill", "flight", "coverts"):
        for side in (-d, w):
            for i in range(1, d, 3):
                for j in range(h // 2, h):
                    mark(side + i, j, colors[material].split()[3])

skin.save(out / "vulture.png")
glow.save(out / "vulture_glow.png")
