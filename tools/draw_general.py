"""Repaint the General. Material labels beside the model boxes are the UV manifest."""
import random
import re
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
MODEL = ROOT / "src/main/java/darktorch/client/VictorGeneralModel.java"
OUT = ROOT / "src/main/resources/assets/darktorch/textures/entity/netzach"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = random.Random(71)

# Deep seams, shade, body colour, light, worn edge.
ramps = {
    "skin": "353431 514f46 777568 999583 b6ac92",
    "bronze": "193731 285449 52705a 918253 c4a365",
    "gold": "3b4534 71552f a37a42 cca460 f2d18a",
    "steel": "29352e 4e6259 869689 c0c5a9 f3e8c0",
    "cloth": "211e19 3d3021 574328 75582f 9b7840",
    "belt": "211d16 39291b 523a24 765635 947248",
    "hair": "272720 393b31 49483c 636151 86816b",
    "crest": "351f19 54281c 803921 ac562b ce8743",
    "wrap": "423828 605339 867450 a59369 c8b486",
    "wood": "231e17 362c20 574227 755938 997749",
}
palette = {k: ["#" + c for c in v.split()] for k, v in ramps.items()}
for key in ("ribs", "face", "joint", "jaw"):
    palette[key] = palette["skin"]
for key in ("plate", "shield", "collar"):
    palette[key] = palette["bronze"]
palette["rim"] = palette["gold"]
palette["boot"] = palette["belt"]


def paint(mat, x, y, w, h, front, top):
    edge = min(x, w - 1 - x)
    level = 2 + rng.choice([-1, 0, 0, 0, 0, 1])
    if top:
        level += 1
    elif mat in ("plate", "bronze", "collar", "shield"):
        if y == 0 or y == h - 1 or edge == 0:
            level = rng.choice([1, 2, 3, 3, 4])
        elif edge == 1 or y == 1 or y == h - 2:
            level = rng.choice([0, 1, 1, 2])
        if mat == "shield" and front:
            # Paired laurel sprays above and below the boss.
            row = min(y, h - 1 - y)
            level = 1 if edge > 0 and row > 0 else 3
            if edge > 0 and row > 0 and (x * 7 + y * 13) % 11 == 0:
                level = 0
            if (edge, row) in {(2, 7), (2, 6), (3, 5), (3, 4), (4, 3),
                              (2, 4), (4, 6), (1, 5), (3, 8)}:
                return palette["gold"][3 + row % 2]
        if mat == "plate" and front and w == 12 and y == 3 + edge // 2:
            return palette["gold"][3]
    elif mat == "face" and front:
        level = int(("1111111", "2333332", "2233322", "1102011",
                     "1003001", "2323232", "1211121")[y][x])
    elif mat == "jaw" and front:
        level = int(("10001", "12321")[y][x])
    elif mat == "ribs" and front:
        level = 3 if (y + edge // 2) % 2 and edge < 4 else 1
        if edge == 4:
            level = 2
    elif mat == "steel":
        level = 4 if y in (0, h - 1) else 1 + rng.randrange(2)
    elif mat == "crest":
        level = min(4, (x * 7 % 3) + (2 if y == 0 else 1))
    elif mat in ("cloth", "wrap", "boot", "joint"):
        if y == h - 1:
            level = 1
        elif mat == "cloth" and edge % 2:
            level -= 1
    elif mat == "gold" and (y == 0 or edge == 0):
        level = rng.choice([2, 3, 3, 4])
    return palette[mat][max(0, min(level, 4))]


for line in MODEL.read_text().splitlines():
    if ".texOffs(" not in line:
        continue
    mat = line.split("//")[1].strip()
    u, v, _, _, _, w, h, d = map(float, re.findall(r"-?\d+\.?\d*", line)[:8])
    u, v, w, h, d = map(int, (u, v, w, h, d))
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for i, (dx, dy, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                point = (u+dx+x, v+dy+y)
                color = paint(mat, x, y, width, height, i == 3, i == 0)
                if mat == "face" and i == 3 and y == 4 and x in (1, 5):
                    color = "#ffe8a1"
                    glow.putpixel(point, (255, 232, 161, 255))
                skin.putpixel(point, tuple(bytes.fromhex(color[1:])) + (255,))

skin.save(OUT / "general.png")
glow.save(OUT / "general_glow.png")
