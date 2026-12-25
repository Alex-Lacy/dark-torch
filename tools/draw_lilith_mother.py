"""Paint the Mother's cloth, old brass and pinpoints of cold light."""
from pathlib import Path
from random import Random

from PIL import Image

# Material, UV origin and box dimensions. Matching pieces share their cloth.
BOXES = [
    ("fold", 0, 0, 7, 49, 14),
    ("trim", 42, 0, 6, 50, 3),
    ("trim", 60, 0, 5, 46, 6),
    ("trim", 82, 0, 24, 47, 4),
    ("hair", 138, 0, 3, 42, 3),
    ("void", 150, 0, 17, 32, 12),
    ("trim", 208, 0, 12, 40, 3),
    ("hair", 208, 43, 7, 38, 5),
    ("hair", 238, 0, 3, 38, 3),
    ("fold", 82, 51, 22, 23, 16),
    ("fold", 0, 63, 16, 18, 11),
    ("cloth", 158, 86, 22, 14, 13),
    ("hair", 54, 90, 16, 22, 5),
    ("face", 96, 90, 13, 14, 12),
    ("fold", 0, 92, 8, 17, 9),
    ("trim", 232, 43, 9, 23, 3),
    ("hair", 232, 69, 3, 17, 7),
    ("limb", 34, 92, 5, 18, 5),
    ("trim", 146, 113, 28, 6, 16),
    ("band", 34, 117, 18, 5, 17),
    ("trim", 104, 135, 10, 9, 12),
    ("trim", 148, 135, 11, 9, 12),
    ("metal", 234, 93, 3, 16, 3),
    ("void", 0, 118, 8, 9, 8),
    ("metal", 234, 112, 3, 12, 3),
    ("metal", 252, 69, 1, 14, 1),
    ("metal", 246, 93, 2, 14, 1),
    ("metal", 194, 135, 17, 2, 12),
    ("limb", 0, 135, 2, 12, 2),
    ("metal", 8, 135, 2, 11, 2),
    ("limb", 16, 139, 9, 9, 4),
    ("limb", 42, 139, 2, 11, 2),
    ("metal", 50, 139, 2, 10, 2),
    ("metal", 58, 139, 3, 9, 3),
    ("limb", 70, 139, 2, 10, 2),
    ("metal", 252, 84, 1, 10, 1),
    ("limb", 78, 139, 2, 8, 3),
    ("limb", 88, 139, 2, 8, 2),
    ("gem", 0, 149, 4, 7, 2),
    ("metal", 194, 149, 6, 3, 6),
    ("gem", 88, 149, 5, 6, 2),
    ("tip", 252, 95, 1, 5, 1),
    ("tip", 252, 101, 1, 4, 1),
    ("tip", 252, 106, 1, 3, 1),
    ("nail", 218, 149, 2, 3, 1),
    ("void", 224, 149, 6, 12, 6),
    ("fold", 50, 151, 8, 8, 8),
]
skin = Image.new("RGBA", (256, 176))
glow = Image.new("RGBA", skin.size)
rng = Random(713)
ink = ["030507", "070b0e", "0b1115", "10191e", "172329", "223239",
       "32474d", "506767", "839892", "c8e1d4"]
brass = ["30251e", "51402b", "80633c", "ac8c53", "d2b575", "f9e6ab"]


def paint(material, u, v, w, h, front, wall):
    for x in range(w):
        edge = min(x, w - 1 - x)
        for y in range(h):
            hem = h - 1 - y
            light = False
            grain = rng.choice([-1, 0, 0, 0, 0, 1])
            fold = (x + y // 18) % 6
            shade = 2 + (fold in (1, 2)) + (fold == 2) + grain
            gold = None
            if material in ("void", "face"):
                shade = int(edge == 0 or y == 0)
                if material == "face" and front and x in (3, 4, 8, 9):
                    if y == 6:
                        shade, light = 9, True
                    elif x in (3, 9) and 6 < y < 12:
                        shade = 7 - (y - 6)
            elif material in ("metal", "band", "tip"):
                gold = 2 + grain + (edge == 0) + (y == 0)
                if material == "band" and wall:
                    gold = 4 + grain if y in (0, 4) else (3 if (x + y) % 4 == 0 else 0)
                if material == "tip" and y < 2:
                    gold, light = 5, True
            elif material == "gem":
                r = abs(2*x - w + 1) + abs(2*y - h + 1)
                gold = 3 + grain
                if front and r <= 4:
                    gold, shade, light = None, (9 if r <= 2 else 5), r <= 2
            elif material == "nail":
                shade = 8 - y + grain
            elif material == "limb":
                shade = 3 + grain + 2 * (x == 0) + (hem == 0)
                if wall and y == 2:
                    shade = 6
            elif material == "hair":
                shade = 1 + (x % 3 == 0) + 2 * (edge == 0) + grain
            elif material == "trim" and wall:
                # Broken diamond border with descending stitches.
                step = abs((x % 6) - 3)
                if hem in (0, 2 + step):
                    gold = 3 + grain
                elif hem == 2 or edge == 0 or (step == 0 and hem < 10):
                    shade = 6 + grain
                elif hem < 6:
                    shade = 1
            elif wall and edge == 0:
                shade = 5 + grain
            color = brass[min(5, gold)] if gold is not None else ink[max(0, min(9, shade))]
            pixel = (*bytes.fromhex(color), 255)
            skin.putpixel((u+x, v+y), pixel)
            if light:
                glow.putpixel((u+x, v+y), pixel)


for mat, u, v, w, h, d in BOXES:
    for i in range(2):
        paint(mat, u+d+i*w, v, w, d, False, False)
    for i, width in enumerate((d, w, d, w)):
        paint(mat, u, v+d, width, h, i == 1, True)
        u += width

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/malkuth"
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "lilith_mother.png")
glow.save(out / "lilith_mother_glow.png")
