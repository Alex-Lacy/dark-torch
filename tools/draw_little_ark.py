"""Draw the Little Ark cube nets. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image
from PIL.ImageColor import getrgb

# UV origin, cube dimensions and material in ArkModel order by net height.
LAYOUT = [
    (0, 0, 30, 13, 40, "wall"),
    (140, 0, 46, 5, 40, "oak"),
    (312, 0, 48, 2, 43, "gold"),
    (0, 53, 35, 3, 42, "beam"),
    (154, 53, 4, 2, 43, "gold"),
    (248, 53, 3, 2, 43, "gold"),
    (340, 53, 4, 2, 42, "gold"),
    (0, 98, 38, 2, 42, "tile"),
    (160, 98, 32, 2, 42, "tile"),
    (308, 98, 24, 2, 42, "tile"),
    (0, 142, 14, 1, 42, "tile"),
    (112, 142, 42, 5, 37, "oak"),
    (270, 142, 35, 5, 32, "oak"),
    (432, 53, 3, 19, 13, "beam"),
    (0, 185, 28, 4, 27, "tar"),
    (440, 98, 17, 18, 11, "void"),
    (494, 0, 5, 24, 3, "beam"),
    (404, 142, 19, 3, 21, "tar"),
    (464, 53, 6, 13, 9, "beam"),
    (484, 142, 1, 10, 9, "dark"),
    (110, 185, 1, 10, 9, "walks"),
    (130, 185, 1, 10, 9, "stands"),
    (150, 185, 1, 10, 9, "crawls"),
    (170, 185, 1, 10, 9, "flies"),
    (190, 185, 16, 17, 1, "door"),
    (494, 53, 3, 13, 1, "beam"),
    (502, 53, 3, 12, 2, "tar"),
    (224, 185, 7, 4, 10, "gold"),
    (258, 185, 5, 4, 8, "beam"),
    (496, 98, 2, 9, 2, "twig"),
    (284, 185, 3, 6, 4, "beam"),
    (298, 185, 25, 5, 3, "oak"),
    (354, 185, 26, 5, 3, "oak"),
    (412, 185, 32, 5, 3, "oak"),
    (0, 216, 33, 5, 3, "oak"),
    (72, 216, 36, 5, 3, "oak"),
    (150, 216, 37, 5, 3, "oak"),
    (230, 216, 27, 4, 4, "beam"),
    (482, 185, 3, 4, 4, "beam"),
    (292, 216, 18, 4, 3, "tar"),
    (334, 216, 19, 4, 3, "tar"),
    (378, 216, 19, 5, 2, "oak"),
    (420, 216, 26, 5, 2, "oak"),
    (0, 224, 30, 5, 2, "oak"),
    (476, 216, 6, 2, 5, "gold"),
    (64, 224, 9, 3, 3, "tar"),
    (88, 224, 10, 3, 3, "tar"),
    (114, 224, 12, 4, 2, "tar"),
    (496, 185, 4, 2, 4, "gold"),
    (498, 216, 3, 2, 4, "beam"),
    (142, 224, 6, 2, 4, "gold"),
    (162, 224, 5, 3, 3, "leaf"),
    (178, 224, 4, 3, 3, "leaf"),
    (192, 224, 3, 3, 2, "tar"),
    (202, 224, 38, 2, 3, "gold"),
    (284, 224, 39, 2, 3, "gold"),
    (368, 224, 4, 1, 4, "gold"),
    (384, 224, 3, 3, 2, "leaf"),
    (394, 224, 32, 2, 2, "gold"),
    (462, 224, 5, 2, 2, "band"),
    (476, 224, 5, 1, 2, "band"),
]

# Each silhouette occupies the seven pixels inside the jambs.
SHAPES = {
    "walks": [
        ".......",
        "....#.#",
        "....###",
        "#...##.",
        ".#####.",
        ".####..",
        ".#..#..",
        ".#..#..",
    ],
    "stands": [
        "..###..",
        "..###..",
        "...#...",
        ".#####.",
        ".#.###.",
        "...##..",
        "..#.#..",
        "..#.#..",
    ],
    "crawls": [
        ".......",
        ".......",
        ".......",
        "..#.#..",
        "#.###.#",
        ".#####.",
        "#.#.#.#",
        "#.#.#.#",
    ],
    "flies": [
        ".......",
        "#.....#",
        "##...##",
        "###.###",
        ".#####.",
        "...#...",
        "..#.#..",
        ".......",
    ],
}

COLORS = {
    "tar": "442f30", "oak": "99502c", "beam": "633728",
    "wall": "ad6838", "gold": "d99439", "tile": "24726a",
    "band": "68a68a", "twig": "935326", "leaf": "8bbb40",
    "door": "ae6432", "void": "130f16",
}
base = Image.new("RGBA", (512, 512))
glow = Image.new("RGBA", base.size)
rng = Random(771)


def window(u, v, kind):
    for y in range(10):
        for x in range(9):
            edge = min(x, 8-x)
            lit = False
            if edge == 0 or y in (0, 9) or (edge == 1 and y == 1):
                color = "502822" if y != 9 else "edb458"
                if y in (1, 8) and edge == 0:
                    color = "be7836"
            elif kind == "dark":
                color = "181a20" if y < 7 else "263138"
                if (x, y) in ((2, 3), (3, 2), (2, 4)):
                    color = "395054"
            elif SHAPES[kind][y-1][x-1] == "#":
                color = "291820"
            else:
                color = ["fff7ae", "ffda67", "ffa431", "ff7626"][max(0, 3-edge, 3-y, y-6)]
                lit = True
            pixel = getrgb("#" + color)
            base.putpixel((u+x, v+y), pixel)
            if lit:
                glow.putpixel((u+x, v+y), pixel)


def face(u, v, w, h, mat, top=False):
    if mat in SHAPES or mat == "dark":
        if w == 9 and not top:
            window(u, v, mat)
        return
    rgb = getrgb("#" + COLORS[mat])
    vertical = mat in ("door", "twig") or (mat == "beam" and h > w) or top
    if mat == "tile":
        vertical = False
    for y in range(h):
        grain = 0
        for x in range(w):
            a, b = (y, x) if vertical else (x, y)
            if x == 0 or rng.randrange(4) == 0:
                grain = rng.randint(-10, 10)
            shade = grain + rng.randint(-5, 5)
            color = None
            if mat == "void":
                shade //= 4
            elif mat in ("tile", "band"):
                seam = (x + 3*(y//4)) % 7
                shade += [17, 4, -4, -26][y % 4]
                if seam == 0 and y % 4 != 0:
                    shade -= 19
                if y == h-1:
                    shade -= 24
            elif mat == "leaf":
                shade += 28 if y == 0 else -15*y
            elif mat == "gold":
                shade += 36 if y == 0 else -32
                if x % 6 == 2 and y == 1:
                    color = "6c3927"
            else:
                pitch = 4 if vertical or h > 5 else h
                if b % pitch == 0:
                    shade += 16
                if b % pitch == pitch-1:
                    shade -= 31
                if (a+7*(b//pitch)) % 19 == 5 and b % pitch != 0:
                    shade -= 28
                if mat == "tar" and y == h-1:
                    color = rng.choice(["284143", "34514a", "343437"])
                if mat == "oak" and not top and h == 5:
                    if a % 12 in (2, 10) and b == 2:
                        color = "512e24"
                    if a % 12 in (2, 10) and b == 1:
                        color = "ce8548"
                if mat == "wall" and w == 30 and not top:
                    # Paired curling waves carved into the end boards.
                    wave = (
                        "    +++   ",
                        "   +   +  ",
                        "  +  +++  ",
                        " ++       ",
                        "  +++    +",
                        "    +++++ ",
                    )
                    col = min(x, w-1-x) - 2
                    if 0 <= col < 10:
                        for row, ink in ((y-5, "582b22"), (y-4, "f2b453")):
                            if 0 <= row < len(wave) and wave[row][col] == "+":
                                color = ink
                if mat == "door" and w == 16:
                    edge = min(x, 15-x)
                    if edge == 0 or y in (0, 16):
                        color = "522921"
                    elif y in (3, 13):
                        color = "f0b64c" if edge in (1, 5) else "402e27"
                    elif abs(x-8)+abs(y-8) == 3:
                        color = "ecad48"
                    elif x in (7, 8, 9) and y in (7, 8, 9):
                        color = "482728" if (x, y) != (8, 8) else "ffc251"
            pixel = getrgb("#"+color) if color else tuple(max(0, min(255, c+shade)) for c in rgb)
            base.putpixel((u+x, v+y), pixel)


for u, v, w, h, d, material in LAYOUT:
    face(u+d, v, w, d, material, True)
    face(u+d+w, v, w, d, material, True)
    for width in (d, w, d, w):
        face(u, v+d, width, h, material)
        u += width

folder = Path("src/main/resources/assets/darktorch/textures/entity/relic")
base.save(folder / "little_ark.png")
glow.save(folder / "little_ark_glow.png")
