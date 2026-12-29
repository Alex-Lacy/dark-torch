"""Lightly retouch the Binah statues from their original Git textures."""
from io import BytesIO
from pathlib import Path
from subprocess import check_output

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
BASE = "abe9bfda74f6bbd05e0f25be249bfb809cf9f3c7"
ATLAS = Path("src/main/resources/assets/darktorch/textures/entity/binah")
# Original stone ramp, shadow to sun.
STONE = [(111, 106, 96), (145, 139, 126), (178, 171, 155),
         (206, 199, 182), (228, 222, 206)]


def draw(child):
    path = ATLAS / f"stone_{child}.png"
    data = check_output(["git", "show", f"{BASE}:{path.as_posix()}"], cwd=ROOT)
    im = Image.open(BytesIO(data))
    pixels = im.load()

    def patch(x, y, *rows):
        for j, row in enumerate(rows, y):
            for i, tone in enumerate(row, x):
                if tone != ".":
                    pixels[i, j] = (*STONE[int(tone)], 255)

    # Clear the cheeks and give the mouth a slightly softer shadow.
    patch(6, 31, "303303", "303303")
    for x in (8, 9):
        pixels[x, 34] = (120, 115, 104, 255)

    if child == "son":
        # Group the fringe highlights and carry the locks down the nape.
        patch(31, 42, "2233322", "2333322", "1223321")
        patch(29, 59, "2221221", "1221221", "1222211")
        patch(5, 54, "3212233", "2211122")
        feet = (36, 46), 56
        plinth = 14
    else:
        # Keep the veil's light rim and soften the darkest broken folds.
        patch(7, 43, "2311223")
        patch(17, 9, "4322123", "3321123", "3221123", "3221122")
        patch(74, 33, "21112211")
        patch(92, 11, "1122111222")
        feet = (96, 106), 35
        plinth = 34

    # Catch the top of each toe and match the front edges of the feet.
    starts, y = feet
    for x in starts:
        patch(x + 3, y, "43")
        patch(x + 3, y + 3, "22")

    # Keep mottling on the plinth but reduce the contrast of single flecks.
    for y in range(10):
        for x in range(plinth, plinth + 10):
            if pixels[x, y][:3] == STONE[2]:
                pixels[x, y] = (189, 182, 166, 255)
    im.save(ROOT / path)


if __name__ == "__main__":
    draw("son")
    draw("daughter")
