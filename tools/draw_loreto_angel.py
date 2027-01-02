"""Draw the statue, its luminous fractures and the pack sprite."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"
OUT = ROOT / "entity/relic"
OUT.mkdir(parents=True, exist_ok=True)

# Unfolded box origins and dimensions, in model order.
NETS = {
    "robe": (0, 0, 8, 7, 5),
    "hem": (26, 0, 9, 3, 6),
    "collar": (56, 0, 9, 2, 6),
    "stole": (86, 0, 3, 8, 1),
    "face": (94, 0, 8, 6, 7),
    "cap": (0, 13, 9, 2, 8),
    "nose": (34, 13, 2, 2, 2),
    "lock": (42, 13, 3, 2, 2),
    "shinleft": (52, 13, 3, 4, 3),
    "footleft": (64, 13, 4, 2, 4),
    "archleft": (80, 13, 6, 5, 3),
    "pinionleft": (98, 13, 3, 7, 2),
    "quillleft": (108, 13, 2, 4, 2),
    "plumeleft": (116, 13, 2, 6, 2),
    "tipleft": (0, 23, 2, 3, 1),
    "sleeveleft": (6, 23, 3, 6, 3),
    "cuffleft": (18, 23, 4, 2, 4),
    "handleft": (34, 23, 4, 3, 5),
    "thumbleft": (52, 23, 2, 2, 3),
    "shinright": (62, 23, 3, 4, 3),
    "footright": (74, 23, 4, 2, 4),
    "archright": (90, 23, 6, 5, 3),
    "pinionright": (108, 23, 3, 7, 2),
    "quillright": (118, 23, 2, 4, 2),
    "plumeright": (0, 32, 2, 6, 2),
    "tipright": (8, 32, 2, 3, 1),
    "sleeveright": (14, 32, 3, 6, 3),
    "cuffright": (26, 32, 4, 2, 4),
    "handright": (42, 32, 4, 3, 5),
    "thumbright": (60, 32, 2, 2, 3),
    "curlleft": (70, 32, 2, 4, 5),
    "curlright": (84, 32, 2, 4, 5),
}

palette = "33332f 51534b 79796e 989990 b6b5a9 d5d1c6 ebe7dc fffbee 575f43 81875e a3a775"
stone = [ImageColor.getrgb("#" + c) for c in palette.split()]
skin = Image.new("RGBA", (128, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(1531)


def paint(name, u, v, w, h, d):
    # Top, underside, and the four vertical faces.
    for side, (dx, dy, width, height) in enumerate([
        (d, 0, w, d), (d + w, 0, w, d), (0, d, d, h),
        (d, d, w, h), (d + w, d, d, h), (2*d + w, d, w, h)
    ]):
        for y in range(height):
            for x in range(width):
                level = 5 if side != 1 else 3
                if side >= 2:
                    level += (y == 0) - (y == height - 1)
                    if name.startswith(("robe", "hem", "sleeve", "arch")):
                        level -= (0, 2, 0, 1, 0)[x % 5]
                    if name.startswith(("plume", "quill", "pinion", "tip")):
                        level += 1 if x == 0 else -1
                    if name.startswith(("hand", "foot")) and side in (3, 5):
                        level = [6, 5, 3, 5][x] - (y == height - 1)
                    if name.startswith(("curl", "cap", "lock")):
                        level = (4, 6, 5, 3, 4, 5)[(x + y // 2) % 6]
                tone = max(1, min(7, level + rng.choice([0]*7 + [-1, 1])))
                if side >= 2 and name.startswith(("hem", "curl", "arch", "cuff", "foot", "collar")):
                    if y >= height - 1 - (x % 4 == 1) and rng.random() < .48:
                        tone = rng.choice([8, 9, 9, 10])
                skin.putpixel((u+dx+x, v+dy+y), stone[tone])


for name, net in NETS.items():
    paint(name, *net)


def carve(name, rows):
    u, v, w, h, d = NETS[name]
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                skin.putpixel((u+d+x, v+d+y), stone[int(c)])


carve("face", ["34433342", "56566554", "32244223", "51145115", "65455456", "45422453"])
carve("nose", ["65", "43"])
carve("stole", ["343", "565", "474", "676", "474", "454", "343", "898"])
carve("curlleft", ["65", "34", "56", "83"])
carve("curlright", ["45", "63", "45", "38"])


def seam(name, points):
    u, v, w, h, d = NETS[name]
    for i, (x, y) in enumerate(points):
        p = u+d+x, v+d+y
        skin.putpixel(p, stone[2])
        glow.putpixel(p, (255, 242, 182) if i % 3 else (248, 178, 85))


seam("face", [(7, 0), (6, 1), (7, 2)])
seam("stole", [(0, 4), (1, 5), (1, 6), (2, 7)])
for side in ("left", "right"):
    seam("hand"+side, [(0, 0), (1, 1), (1, 2), (-1, 0), (-2, 1), (-3, 1)])
    seam("cuff"+side, [(3, 1), (4, 0), (5, 0), (6, 1)])
    seam("arch"+side, [(2, 0), (3, 1), (3, 2), (4, 3)])

skin.save(OUT / "loreto_angel.png")
glow.save(OUT / "loreto_angel_glow.png")

# A single folded figure, with the sage-green plinth in shadow.
icon = Image.new("RGBA", (16, 16))
for y, row in enumerate([
    "......0000......",
    ".....076650.....",
    ".0..07654530..0.",
    "070.05566520.060",
    "0760011611300650",
    "0576045653006530",
    ".05650223056330.",
    ".03527605642320.",
    "..032650453220..",
    "..020346432020..",
    "...0056454300...",
    "....06454390....",
    "...0765543980...",
    "...0342238820...",
    "..055445433120..",
    "..000000000000..",
]):
    for x, c in enumerate(row):
        if c != ".":
            icon.putpixel((x, y), stone[int(c)])
icon.save(ROOT / "item/angels_of_loreto.png")
