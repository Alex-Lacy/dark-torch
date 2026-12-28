"""Skin for the Unkind Raven. Opposite limbs share the same box nets."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/netzach")
skin = Image.new("RGBA", (128, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(7)

# u, v, width, height, depth
nets = {
    "breast": (0, 0, 6, 6, 9),
    "rump": (30, 0, 5, 5, 4),
    "crop": (48, 0, 5, 6, 4),
    "ruff": (66, 0, 4, 5, 2),
    "lock": (78, 0, 2, 5, 2),
    "crown": (86, 0, 6, 6, 6),
    "bridge": (110, 0, 3, 1, 4),
    "bill": (0, 15, 4, 2, 5),
    "teeth": (18, 15, 3, 1, 4),
    "point": (32, 15, 3, 2, 3),
    "hook": (44, 15, 2, 1, 1),
    "jaw": (50, 15, 3, 1, 4),
    "train": (64, 15, 6, 1, 6),
    "wedge": (88, 15, 4, 1, 8),
    "keel": (0, 24, 2, 1, 9),
    "eye": (22, 24, 1, 5, 5),
    "shin": (34, 24, 1, 5, 1),
    "toe": (38, 24, 2, 1, 3),
    "claw": (48, 24, 1, 1, 1),
    "heel": (52, 24, 1, 1, 2),
    "arm": (58, 24, 11, 2, 5),
    "fan": (90, 24, 10, 1, 5),
    "mantle": (0, 34, 8, 1, 4),
    "wrist": (24, 34, 6, 1, 6),
    "cover": (48, 34, 4, 1, 3),
    "quill0": (62, 34, 10, 1, 2),
    "quill1": (86, 34, 11, 1, 2),
    "quill2": (0, 41, 10, 1, 2),
    "quill3": (24, 41, 8, 1, 2),
    "quill4": (44, 41, 6, 1, 2),
}

blue = "080d15 0e1724 142134 1d3047 294760 406381 7498ab".split()
green = "080f16 0e1922 11292e 193c40 265852 44817a 82b5a5".split()
horn = "06090e 11151b 1b2128 2a343b 414c50 687571 8b958d".split()
eye = [
    "0lll0",
    "wieiw",
    "wepew",
    "wieiw",
    "0www0",
]
colors = dict(l="383f41", w="8d9088", i="7f9fb0", e="436078", p="020509")


def paint(name, side, x, y, w, h):
    if name == "eye":
        if side in ("west", "east"):
            key = eye[y][x]
            if key != "0":
                return colors[key]
        return blue[1]
    if name == "teeth":
        return "695047" if side == "bottom" or x % 2 else "cbb798"
    if name in ("bridge", "hook", "claw", "bill", "jaw", "point", "toe", "heel", "shin"):
        if name == "bill" and side in ("west", "east") and y == 0 and x == 2:
            return horn[0]
        return horn[4 if side == "top" and x == 0 else
                    3 if side == "top" else 1 + (x + y) % 2]
    top = side == "top"
    quill = name.startswith("quill")
    wing = name in ("arm", "fan", "mantle", "wrist", "cover") or quill
    tail = name in ("train", "keel", "wedge")
    if wing or tail:
        # Short rows of coverts over long, dark vanes with a pale worn edge.
        along, across = (x, y) if wing else (y, x)
        edge = (side in ("east", "west") if quill else side == "south")
        if edge:
            return blue[5 if (x + y) % 4 else 4]
        if quill:
            return (green if int(name[-1]) % 2 else blue)[
                5 if x in (0, w-1) else 1 + y + (x % 5 == 1)]
        row = (across + along % 2) % 4
        shade = [1, 2, 3, 2][row] + (along % 2 == 0 and top)
        if top and y == h - 1:
            shade = 5
        return (green if name in ("mantle", "wedge", "cover") else blue)[shade]
    shade = rng.choice([1, 1, 2]) + (top or y == 0)
    if name in ("lock", "ruff"):
        return green[4 if y == h - 1 - x % 2 else shade]
    if name == "crown" and top and (x == 0 or y == 0):
        return blue[4]
    return (green if (x + y // 2) % 4 == 0 else blue)[shade]


for part, (u, v, a, b, c) in nets.items():
    for face, dx, dy, width, height in (
        ("top", c, 0, a, c), ("bottom", c+a, 0, a, c),
        ("west", 0, c, c, b), ("north", c, c, a, b),
        ("east", c+a, c, c, b), ("south", c+a+c, c, a, b),
    ):
        for j in range(height):
            for i in range(width):
                pixel = bytes.fromhex(paint(part, face, i, j, width, height))
                pos = u + dx + i, v + dy + j
                skin.putpixel(pos, tuple(pixel))
                if part == "eye" and face in ("west", "east") and eye[j][i] in "ie":
                    # Only the iris, and half clear: the eyes should be seen first, not light the bird.
                    glow.putpixel(pos, (*pixel[:3], 110))

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / "unkind_raven.png")
glow.save(OUT / "unkind_raven_glow.png")
