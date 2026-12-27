"""Paint the Folding Boat atlas, including its separate full-bright stitches."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/relic"
base = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", base.size)
rng = Random(37)
# Ink, dyed silk, beaten silver, moonlight and brass
palette = [bytes.fromhex(c) for c in """
091528 10233b 163654 1d5074 29759b 479bb6 80c6d2
34506a 64879d a0bfca d4e6e2 fff9dc 613f31 b5743c efb761 ffe2a0
""".split()]


def pixel(x, y, i, lit=False):
    rgb = tuple(max(0, min(255, c + rng.randrange(-5, 6))) for c in palette[i])
    base.putpixel((x, y), rgb)
    if lit:
        glow.putpixel((x, y), rgb)


def paint(u, v, w, h, d, material):
    # Unwrap in CubeListBuilder order. The top runs bow to stern.
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for face, (a, b, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                i = material(x, y, width, height, face)
                pixel(u+a+x, v+b+y, abs(i), i < 0)


def silk(x, y, w, h, face):
    if face == 1 or y >= h-2:
        return 1 if y == h-1 else 2
    # Two tones meet at the valley of each inverted pleat.
    t = x % 7 if w == 28 else (x * 7 // w)
    ridge = abs(t-3)*2
    if y == 0:
        return 0
    if y == 1:
        return 9 if x % 3 else 4
    if y in (ridge+2, ridge+3):
        return 10 if t <= 3 else 6
    if y > ridge+2:
        return 3 if t <= 3 else 2
    return [2, 3, 4, 6, 5, 4, 3][t]


def deck(x, y, w, h, face):
    if face != 0:
        return 1 if y else 3
    dx = abs(x-w//2)
    if w != 23:
        return 4 if dx == y or dx == w//2-1 else 2 + (x % 4 == 1)
    # The crescent has a reflection even when the ship is dry.
    if (x-11)**2 + (y-7)**2 <= 18 and (x-13)**2 + (y-6)**2 > 13:
        return 11 if y < 10 else 9
    if 12 <= y <= 22 and dx <= [2, 3, 1, 4, 2, 1, 2, 0, 1, 0, 0][y-12]:
        return [5, 9, 4, 6, 3, 9, 4, 6, 3, 5, 4][y-12]
    if (dx, y) in [(5, 3), (3, 2), (6, 10), (5, 20), (2, 24)]:
        return 10
    if y % 7 == 0:
        return 8 if x % 3 and dx > 5 else 1
    if dx >= 6:
        return [2, 4, 6, 3, 2, 1][(y+dx) % 6]
    return 2 if (x+y) % 7 else 3


def silver(x, y, w, h, face):
    if face == 0:
        return 10 if x == 0 else 8 if x == w-1 else 9
    if face == 1:
        return 7
    return [10, 8, 7, 3, 2][y]


def pin(x, y, w, h, face):
    if face == 0:
        return 15 if x in (1, 2) else 13
    if h == 3:
        return [14, 13, 12][y]
    return [12, 14, 13, 12, 8, 9, 7, 12, 14, 12][y]


def carving(x, y, w, h, face):
    if face == 0:
        return 9
    if face == 1:
        return 2
    if h == 4:
        if w == 6 and y == 1 and x == (2 if face == 2 else 3):
            return -11
        return [9, 1, 4, 8][y]
    if h == 2:
        return 10 if y == 0 else 8
    if y in (2, 3):
        return 14 if y == 2 else 12
    if x in (0, w-1):
        return 9 if y < 10 else 7
    return 5 if y % 4 == 0 else 3


def chest(x, y, w, h, face):
    if face == 1:
        return 1
    if w >= 11 and min(x, w-1-x) in (1, 2):
        return 14 if x % 2 else 13
    if face == 0:
        return 6 if abs(x-w//2)+abs(y-h//2) == 2 else 3
    if w == 3:
        return -6 if x == 1 and y == 1 else 12 if x == 1 and y == 2 else 14
    if y == h-1:
        return 0
    return [5, 4, 2, 3, 2][y]


def paddle(x, y, w, h, face):
    if w == 20:
        return 14 if x % 5 == 0 else 8
    return 9 if y in (0, 3) else 5 if x % 3 else 2


def pleat(x, y, w, h, face):
    if w == 1 or face < 2:
        return 2
    if y // 2 == x:
        return 10
    if y > x * 2:
        return [2, 3, 4, 5][x]
    return [3, 4, 5, 6][x]


for box in [(0, 0, 23, 3, 28), (106, 14, 22, 2, 3), (160, 14, 20, 2, 2),
            (206, 14, 18, 2, 3), (106, 0, 16, 2, 2),
            (160, 0, 13, 2, 2), (194, 0, 5, 2, 2), (210, 0, 9, 2, 2)]:
    paint(*box, deck)
paint(150, 52, 1, 9, 4, pleat)
paint(170, 52, 1, 9, 4, lambda x, y, w, h, f: pleat(w-1-x, y, w, h, f))
paint(0, 32, 2, 11, 28, silk)
paint(64, 32, 3, 2, 28, silver)
paint(130, 32, 3, 10, 2, pin)
paint(142, 32, 4, 3, 2, pin)
paint(0, 74, 2, 11, 12, silk)
paint(30, 74, 3, 3, 12, silver)
paint(62, 74, 2, 13, 11, silk)
paint(90, 74, 3, 5, 10, silver)
paint(122, 74, 3, 15, 4, carving)
paint(138, 74, 3, 10, 3, carving)
paint(152, 74, 4, 4, 6, carving)
paint(174, 74, 2, 2, 4, carving)
paint(188, 74, 2, 2, 2, carving)
paint(0, 102, 12, 6, 8, chest)
paint(42, 102, 13, 3, 9, chest)
paint(88, 102, 11, 1, 7, chest)
paint(126, 102, 3, 4, 1, chest)
paint(138, 102, 20, 1, 1, paddle)
paint(182, 102, 8, 1, 4, paddle)

OUT.mkdir(parents=True, exist_ok=True)
base.save(OUT / "folding_boat.png")
glow.save(OUT / "folding_boat_glow.png")
