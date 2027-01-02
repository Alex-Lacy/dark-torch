"""Paint the moult box nets. Matching materials of equal size share UVs."""
from pathlib import Path
from random import Random

from PIL import Image

SIZE = 64
NAME = "moult"
# Material, width, height, depth, atlas origin
NETS = [
    ('rib', 1, 12, 3, 0, 0),
    ('side', 1, 8, 7, 8, 0),
    ('breast', 8, 12, 1, 24, 0),
    ('back', 3, 12, 1, 42, 0),
    ('curl', 1, 12, 1, 50, 0),
    ('arm', 3, 7, 3, 24, 13),
    ('leg', 4, 6, 4, 36, 13),
    ('mask', 8, 8, 1, 0, 15),
    ('back', 3, 8, 1, 54, 0),
    ('curl', 1, 8, 1, 54, 9),
    ('arm', 3, 6, 3, 52, 18),
    ('leg', 3, 6, 3, 18, 23),
    ('roof', 3, 1, 4, 30, 23),
    ('roof', 8, 1, 3, 30, 28),
]

AMBER = "925226 bd783a d99b51 e8b469 f4cb83 ffdf99 ffecb7 fff6cf".split()


def paint(mat, side, x, y, w, h, rng):
    # Match the cutout on both surfaces of each thin panel.
    if mat == "breast" and side in (3, 5):
        u = x if side == 3 else w-1-x
        if (u, y) in {(2, 4), (1, 5), (2, 5), (3, 5), (2, 6), (3, 6), (3, 7)}:
            return None, None
        if (u, y) in {(1, 4), (2, 3), (3, 4), (4, 5), (4, 6)}:
            return AMBER[2], None
    if mat == "side" and side in (2, 4):
        u = x if side == 4 else w-1-x
        if (u, y) in {(4, 2), (4, 3), (5, 3), (4, 4), (3, 4)}:
            return None, None
    value = rng.choice([4, 5, 5, 5, 6])
    if mat in ("arm", "leg"):
        if side == 1:
            return None, None
        # Fold shadows run diagonally around the bent joints.
        upper = h == 7 or w == 4
        row = h-1-y if upper else y
        crease = row - (x + side) // 3
        if side >= 2 and crease in (0, 1, 2):
            value = (2, 7, 3)[crease]
        elif x == 0:
            value = 6
    elif mat == "curl":
        value = 7 if side in (2, 4) else 3 + y % 2
    elif (mat in ("mask", "breast") and side == 5) or (mat == "back" and side == 3):
        value -= 2
    elif x in (0, w-1) or y in (0, h-1):
        value = 6 + (y == 0)
    return AMBER[value], None


def main():
    rng = Random(259)
    skin = Image.new("RGBA", (SIZE, SIZE))
    glow = Image.new("RGBA", skin.size)
    for mat, w, h, d, u, v in NETS:
        faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
                 (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
        for side, (a, b, width, height) in enumerate(faces):
            for y in range(height):
                for x in range(width):
                    point = u+a+x, v+b+y
                    color, light = paint(mat, side, x, y, width, height, rng)
                    if color:
                        skin.putpixel(point, bytes_rgb(color))
                    if light:
                        glow.putpixel(point, bytes_rgb(light))
    dest = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/relic"
    dest.mkdir(parents=True, exist_ok=True)
    skin.save(dest / (NAME + ".png"))
    glow.save(dest / (NAME + "_glow.png"))


def bytes_rgb(color):
    return tuple(bytes.fromhex(color)) + (255,)


if __name__ == "__main__":
    main()
