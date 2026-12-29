"""Retouch the original stone children using their existing stone ramp."""
from io import BytesIO
from pathlib import Path
from subprocess import check_output

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
BASE = "abe9bfda74f6bbd05e0f25be249bfb809cf9f3c7"
ATLAS = Path("src/main/resources/assets/darktorch/textures/entity/binah")
STONE = [(79, 75, 68), (111, 106, 96), (145, 139, 126), (178, 171, 155),
         (206, 199, 182), (228, 222, 206), (244, 240, 228)]


def draw(child):
    path = ATLAS / f"stone_{child}.png"
    data = check_output(["git", "show", f"{BASE}:{path.as_posix()}"], cwd=ROOT)
    im = Image.open(BytesIO(data))
    pixels = im.load()
    son = child == "son"

    def paint(x, y, *rows):
        # Digits run from 0 (deep shadow) to 5 (highlight).
        for j, row in enumerate(rows, y):
            for i, tone in enumerate(row, x):
                old = STONE.index(pixels[i, j][:3])
                new = max(old - 2, min(old + 2, int(tone) + 1))
                pixels[i, j] = (*STONE[new], 255)

    # Keep the two grooves the same distance from the centre as the
    # garment flares. Each strip wraps side, front, side, back.
    def folds(x, y, depth, front, height, hem=False):
        groove = depth // 2 if son else depth // 2 - 2
        side = "3" * groove + "1" + "3" * (depth - groove - 1)
        rows = []
        for i in range(height):
            shade = not son and (depth > 4 or i >= 3)
            edge = side.replace("3", "2") if shade else side
            row = edge + front + edge[::-1] + front
            rows.append(row)
        if hem:
            rows[-1] = row.translate(str.maketrans("31", "21"))
        paint(x, y, *rows)

    folds(44 if son else 64, 4, 4, "313313", 8)
    if son:
        folds(0, 52, 5, "3133313", 4, True)
        # Stagger the tips along the fringe, temples and nape.
        paint(24, 42, "2222222" "2333332" "2222222" "2222222",
                      "2223222" "2332332" "2223222" "2222222",
                      "1212211" "1312312" "1122121" "1212212")
        paint(29, 59, "2222222", "2212212", "1212112")
        arms, shins, feet = (24, 48), [(40, 49), (0, 58)], (36, 46)
        thighs = [(52, 26), (52, 38)]
        y = 49
    else:
        folds(68, 29, 6, "33133133", 5)
        folds(84, 8, 8, "3331331333", 4, True)
        # Three long locks with a single step into shade at their tips.
        paint(14, 3, *(["344"] * 4 + ["122"] * 6))
        paint(17, 3, *(["4413414"] * 4 + ["3313313"] * 4 + ["2212202"] * 2))
        paint(0, 42, "3433334" "3433334" "4333343" "3313313",
                     "2322223" "2322223" "3222232" "3313313")
        for x in (96, 106):
            paint(x, 27, *(["4322343222"] * 3 + ["2211222111"] * 4))
        arms, shins, feet = (40, 64), [(56, 37), (80, 37)], (96, 106)
        thighs = [(28, 38), (116, 26)]
        y = 37

    # Round off the light on the plinth and keep a little grain on top.
    base = 4 if son else 24
    paint(base, 10, "2" * 40, "1" * 40)
    for x in arms:
        paint(x, y, *(["3" * 16] * 4 + ["2" * 16]))
    for limbs, width in ((thighs, 12), (shins, 8)):
        for x, top in limbs:
            paint(x, top, *(["3" * width] * 3 + ["2" * width] * 2))
    for x in feet:
        paint(x, 59 if son else 38, "2221122222")

    im.save(ROOT / path)


if __name__ == "__main__":
    draw("son")
    draw("daughter")
