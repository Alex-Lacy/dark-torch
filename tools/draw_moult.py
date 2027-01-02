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
    ('arm', 3, 7, 3, 50, 0),
    ('leg', 4, 6, 4, 24, 13),
    ('mask', 8, 8, 1, 40, 13),
    ('back', 3, 8, 1, 0, 15),
    ('arm', 3, 6, 3, 8, 15),
    ('leg', 3, 5, 3, 40, 22),
    ('foot', 3, 2, 4, 20, 23),
    ('roof', 2, 1, 4, 52, 22),
    ('roof', 6, 1, 3, 0, 24),
]

AMBER = "562821 803921 9e4b20 c36a27 e99236 f8b94c ffdd80 fff1b2".split()


def paint(mat, side, x, y, w, h, rng):
    # Dark inner surfaces, light-catching rims and scattered pinholes.
    if (mat in ("breast", "mask") and side == 5) or (mat == "back" and side == 3):
        return AMBER[rng.choice([0, 1, 1, 2])], None
    if mat in ("leg", "arm", "foot") and side == 1:
        return None, None
    edge = x in (0, w-1) or y in (0, h-1)
    value = 4 + rng.choice([-1, 0, 0, 0, 1])
    if edge:
        value += 1 + (y == 0)
    elif mat != "mask":
        if rng.randrange(10) == 0:
            return None, None
        if (2*x+y) % 7 == 1:
            value += 1
    if mat in ("leg", "arm") and y in (1, h-2):
        value -= 2
    if mat == "back" and x == 1 and y % 4 == 1:
        return None, None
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
