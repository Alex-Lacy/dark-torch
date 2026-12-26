"""Paint the Handmaid's box UVs in model order."""
from pathlib import Path
from random import Random

from PIL import Image

# U, V, width, height, depth, material
BOXES = [
    (0, 0, 10, 4, 13, 'cloth'),
    (46, 0, 11, 3, 12, 'fold'),
    (92, 0, 12, 9, 8, 'hem'),
    (132, 0, 6, 9, 1, 'hem'),
    (146, 0, 8, 10, 6, 'cloth'),
    (174, 0, 10, 3, 7, 'collar'),
    (208, 0, 9, 1, 7, 'gold'),
    (240, 0, 2, 4, 1, 'jewel'),
    (0, 17, 11, 11, 2, 'hem'),
    (26, 17, 6, 7, 6, 'void'),
    (50, 17, 7, 8, 6, 'cloth'),
    (92, 17, 10, 2, 10, 'band'),
    (132, 17, 3, 3, 1, 'gem'),
    (140, 17, 2, 9, 9, 'hem'),
    (162, 17, 2, 8, 7, 'fold'),
    (180, 17, 1, 7, 1, 'chain'),
    (184, 17, 2, 6, 2, 'gold'),
    (192, 17, 1, 3, 1, 'tip'),
    (196, 17, 2, 4, 2, 'gold'),
    (204, 17, 1, 3, 1, 'tip'),
    (208, 17, 2, 4, 2, 'gold'),
    (216, 17, 1, 3, 1, 'tip'),
    (220, 17, 3, 7, 3, 'cloth'),
    (232, 17, 4, 4, 4, 'hem'),
    (0, 35, 3, 6, 3, 'fold'),
    (12, 35, 4, 4, 4, 'hem'),
    (28, 35, 3, 2, 1, 'hand'),
    (36, 35, 1, 3, 1, 'finger'),
    (40, 35, 2, 2, 1, 'finger'),
    (46, 35, 1, 2, 1, 'finger'),
    (50, 35, 2, 9, 9, 'hem'),
    (72, 35, 2, 8, 7, 'fold'),
    (90, 35, 1, 7, 1, 'chain'),
    (94, 35, 2, 6, 2, 'gold'),
    (102, 35, 1, 3, 1, 'tip'),
    (106, 35, 2, 4, 2, 'gold'),
    (114, 35, 1, 3, 1, 'tip'),
    (118, 35, 2, 4, 2, 'gold'),
    (126, 35, 1, 3, 1, 'tip'),
    (130, 35, 3, 7, 3, 'cloth'),
    (142, 35, 4, 4, 4, 'hem'),
    (158, 35, 3, 6, 3, 'fold'),
    (170, 35, 4, 4, 4, 'hem'),
    (186, 35, 3, 2, 1, 'hand'),
    (194, 35, 1, 3, 1, 'finger'),
    (198, 35, 2, 2, 1, 'finger'),
    (204, 35, 1, 2, 1, 'finger'),
    (208, 35, 1, 5, 1, 'tip'),
    (212, 35, 1, 5, 1, 'tip'),
    (0, 54, 9, 7, 1, 'veil'),
    (20, 54, 1, 7, 4, 'veil'),
    (30, 54, 1, 7, 4, 'veil'),
    (40, 54, 10, 5, 1, 'veil hem'),
    (62, 54, 1, 4, 3, 'veil hem'),
    (70, 54, 1, 4, 3, 'veil hem'),
]

skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(30)
silk = "060a0e 091116 101c22 172831 243b43 395058".split()
gold = "45341f 69502f 957341 c19d60 e9ca85 fff2bb".split()
gauze = "15222a 22333c 324751 465e68 5f7982 829aa0".split()
bone = "243638 415759 668080 90afac b9d7ce e4fff0".split()


def paint(kind, x, y, w, h, cap):
    edge = min(x, w - x - 1)
    low = h - 1 - y
    noise = rng.choice([-1, 0, 0, 0, 1])
    fold = (0, 2, 1, 0, -1)[edge % 5]
    palette, shade, lit = silk, 2 + fold + noise, False
    if kind == "void":
        return "020304", False
    if kind in ("gold", "band", "tip", "gem", "chain", "jewel"):
        palette = gold
        shade = 2 + noise + (edge == 0) + (low == 0)
        if kind == "band" and y == 0:
            shade = 1 if edge % 2 else 4
        if kind == "tip" and y == 0:
            shade, lit = 5, True
        if kind in ("gem", "jewel") and y == 1 and w > 1:
            palette, shade, lit = bone, 5 if edge else 2, edge > 0
    elif kind in ("hand", "finger"):
        palette = bone
        shade = (4 if low == 0 else 2) + noise
        lit = kind == "finger" and low == 0
    elif kind.startswith("veil"):
        palette, shade = gauze, (3, 2, 4, 1, 3)[x % 5] + noise - (y > 4)
        if kind == "veil hem" and (low == 0 or low == 2 and x % 3 == 1):
            palette, shade = gold, 3 + noise if low == 0 else 2
    elif not cap:
        if kind == "collar" and y == min(2, edge // 2):
            palette, shade = gold, 3 + noise
        if kind == "hem" and (low == 0 or low == 2 and edge % 3 == 1):
            palette, shade = gold, 3 + noise if low == 0 else 2
        if kind == "fold" and edge == 0:
            shade = 4 + noise
    return palette[max(0, min(5, shade))], lit


pixels = skin.load()
emissive = glow.load()
for u, v, width, height, depth, material in BOXES:
    for dx, dy, w, h in [(depth, 0, width, depth), (depth + width, 0, width, depth),
                         (0, depth, depth, height), (depth, depth, width, height),
                         (depth + width, depth, depth, height), (2 * depth + width, depth, width, height)]:
        for j in range(h):
            for i in range(w):
                color, lit = paint(material, i, j, w, h, dy == 0)
                p = u + dx + i, v + dy + j
                pixels[p] = tuple(bytes.fromhex(color))
                if lit:
                    emissive[p] = pixels[p]

folder = Path("src/main/resources/assets/darktorch/textures/entity/malkuth")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "lilith_handmaid.png")
glow.save(folder / "lilith_handmaid_glow.png")
