"""Paint the box nets from the material comments in DisputerYoungerModel."""
from pathlib import Path
import random
import re

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main"
MODEL = ROOT / "java/darktorch/client/DisputerYoungerModel.java"
OUT = ROOT / "resources/assets/darktorch/textures/entity/tiferet"
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = random.Random(613)

stone = "84786c b5aa96 d8cfb9 eee8d7 fff9ed".split()
gold = "684120 a86925 dba039 f6cd61 fff1aa".split()
cloth = "16232c 243741 39535a 587474 849690".split()
palette = {
    "cloth": cloth, "shoe": cloth, "trim": cloth,
    "gold": gold, "diadem": gold, "shaft": gold,
    "ruby": "542a20 77372b 9a4933 bc6841 e3985f".split(),
    "light": "ff9724 ffc447 ffe579 fffac2 fffff1".split(),
    "locks": "695545 94806a bca787 d8c49e ecdcb9".split(),
}
portrait = [
    "........", "......g.", ".....g..", "b......b", ".bb..bb.",
    "b**bb**b", ".g......", "..g.bb..", "...g....",
]


def paint(u, v, w, h, material, side):
    vein = rng.randrange(w)
    cracked = material in ("stone", "robe", "hand") and h >= 5 and rng.random() < .52
    for y in range(h):
        vein += rng.choice([-1, 0, 0, 1])
        for x in range(w):
            ramp = palette.get(material, stone)
            edge = x in (0, w-1)
            shade = 2 + (y == 0) - (y == h-1) + rng.choice([0, 0, 0, 1, -1])
            lit = material == "light"
            if material in ("robe", "trim", "locks"):
                shade = 1 + (x % 3 != 0) + (x % 3 == 1) - (y == h-1)
            if material == "trim" and (y == h-2 or (edge and y > 4) or y == h-4-abs(x-w//2)):
                ramp = gold
            if material == "sun":
                radius = abs(x-w//2) + abs(y-h//2)
                ramp = gold if radius <= w//2 else cloth
                shade = 4 if radius == 0 else (1 if radius == 1 and w > 3 else 3)
            if material == "diadem":
                shade = 3 if y != 1 else 1 + x % 2
                if x == 2+y:
                    shade = 0
            if material == "face" and side == 2:
                mark = portrait[y][x]
                if mark == "b":
                    ramp, shade = cloth, 0
                if mark == "*":
                    ramp, shade, lit = gold, 4-x % 2, True
                if mark == "g":
                    ramp, shade = gold, 2
            if cracked and (x == vein or (y == 2 and x == vein+1)):
                ramp, shade = gold, 1+y % 3
            if material == "light":
                shade = 4 if not edge or w == 1 else 2 + y % 2
            color = bytes.fromhex(ramp[max(0, min(4, shade))])
            skin.putpixel((u+x, v+y), tuple(color))
            if lit:
                glow.putpixel((u+x, v+y), tuple(color))


for line in MODEL.read_text().splitlines():
    if ".addBox(" not in line:
        continue
    u, v, _, _, _, w, h, d = map(int, map(float, re.findall(r"-?\d+(?:\.\d+)?", line)[:8]))
    material = line.split("//")[1].strip()
    nets = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
            (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for side, (dx, dy, width, height) in enumerate(nets, -1):
        paint(u+dx, v+dy, width, height, material, side)

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "disputer_younger.png")
glow.save(OUT / "disputer_younger_glow.png")
