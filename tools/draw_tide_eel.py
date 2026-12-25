"""Repaint the TideEel atlas. Matching appendages reuse the same material."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

folder = Path("src/main/resources/assets/darktorch/textures/entity/yesod/")
folder.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(42)

# UV origin and box dimensions
atlas = {
    "skull": (0, 0, 8, 7, 9),
    "nose": (34, 0, 6, 4, 5),
    "fang": (56, 0, 1, 2, 1),
    "jaw": (60, 0, 6, 2, 8),
    "teeth": (88, 0, 5, 1, 1),
    "gill": (100, 0, 2, 5, 7),
    "eye": (118, 0, 1, 2, 3),
    "silver0": (0, 16, 8, 8, 7),
    "sail0": (30, 16, 1, 2, 6),
    "silver1": (44, 16, 8, 8, 7),
    "sail1": (74, 16, 1, 3, 6),
    "silver2": (88, 16, 7, 8, 7),
    "sail2": (0, 31, 1, 3, 6),
    "silver3": (14, 31, 7, 7, 7),
    "sail3": (42, 31, 1, 2, 6),
    "silver4": (56, 31, 6, 7, 7),
    "sail4": (82, 31, 1, 2, 6),
    "silver5": (96, 31, 5, 6, 7),
    "sail5": (0, 45, 1, 2, 6),
    "silver6": (14, 45, 4, 5, 7),
    "sail6": (36, 45, 1, 2, 6),
    "silver7": (50, 45, 3, 4, 7),
    "sail7": (70, 45, 1, 3, 6),
    "silver8": (84, 45, 2, 3, 7),
    "sail8": (102, 45, 1, 4, 6),
    "silver9": (0, 57, 2, 2, 7),
    "sail9": (18, 57, 1, 3, 6),
    "wing": (32, 57, 2, 1, 10),
    "quill": (56, 57, 1, 1, 4),
    "tail": (66, 57, 1, 5, 6),
}

silver = "101f35 23405c 386387 6092ad 99c1d4 c8e3ee effaff ffffff".split()


def pixel(k, face, x, y, w, h):
    if k == "eye":
        return ("ffba50" if x != 1 else "fffbc3"), True
    if k in ("fang", "teeth"):
        return "fffae3", False
    if k.startswith("sail") or k in ("wing", "quill", "tail"):
        if y == 0 and k != "wing":
            return "b2fcff", x % 5 == 0
        return silver[1 + (x + y) % 3], False
    if k == "jaw":
        return ("581f39" if face == 0 else silver[5-y]), False
    if k == "nose" and face == 3 and y == 1 and x in (0, 5):
        return silver[0], False
    if face == 0:
        shade = 2 + int(x == w//2)
    elif face == 1:
        shade = 4
    else:
        shade = [1, 2, 4, 6, 7, 5, 4, 3][8*y//h]
        if k == "gill":
            shade = 0 if x in (1, 2, 5) else 4
        if k.startswith("silver") and face in (2, 4):
            along = int(k[6:])*6 + (x if face == 4 else w-1-x)
            if y == h//2:
                return "edffff", along % 9 < 3
            shade += int((along + y//2) % 5 == 0)
            if y == h//2 - 1 and along % 9 < 4:
                shade = 2
    shade += rng.choice([0, 0, 0, 1, -1])
    return silver[min(7, max(0, shade))], False

for material, (u, v, width, height, depth) in atlas.items():
    for face, (dx, dy, a, b) in enumerate([
        (depth, 0, width, depth), (depth + width, 0, width, depth),
        (0, depth, depth, height), (depth, depth, width, height),
        (depth + width, depth, depth, height), (2 * depth + width, depth, width, height)
    ]):
        for y in range(b):
            for x in range(a):
                color, lit = pixel(material, face, x, y, a, b)
                point = u + dx + x, v + dy + y
                skin.putpixel(point, ImageColor.getrgb("#" + color))
                if lit:
                    glow.putpixel(point, skin.getpixel(point))

skin.save(folder / "tide_eel.png")
glow.save(folder / "tide_eel_glow.png")
