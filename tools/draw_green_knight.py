"""Paint the green_knight box nets. Matching materials of equal size share UVs."""
from pathlib import Path
from random import Random

from PIL import Image

SIZE = 256
NAME = "green_knight"
# Material, width, height, depth, atlas origin
NETS = [
    ('shaft', 2, 24, 2, 0, 0),
    ('bark', 8, 14, 5, 8, 0),
    ('face', 8, 8, 8, 34, 0),
    ('weave', 12, 8, 7, 66, 0),
    ('bark', 4, 11, 4, 104, 0),
    ('edge', 1, 11, 4, 120, 0),
    ('bark', 4, 10, 4, 130, 0),
    ('bark', 4, 9, 4, 146, 0),
    ('weave', 7, 5, 8, 162, 0),
    ('hair', 2, 8, 5, 192, 0),
    ('bark', 3, 9, 3, 206, 0),
    ('steel', 2, 6, 5, 218, 0),
    ('hair', 9, 3, 8, 218, 11),
    ('rim', 10, 2, 8, 146, 13),
    ('belt', 10, 3, 7, 182, 13),
    ('weave', 5, 5, 5, 66, 15),
    ('boot', 5, 3, 7, 86, 15),
    ('rim', 6, 2, 7, 110, 15),
    ('weave', 4, 5, 4, 34, 16),
    ('bark', 16, 4, 4, 216, 22),
    ('hollow', 8, 2, 6, 136, 23),
    ('rim', 5, 3, 5, 8, 19),
    ('boot', 4, 4, 4, 50, 16),
    ('gold', 3, 5, 3, 164, 23),
    ('beard', 6, 4, 4, 176, 23),
    ('heart', 4, 6, 1, 196, 23),
    ('leaf', 3, 6, 1, 206, 23),
    ('rim', 5, 2, 5, 110, 24),
    ('steel', 2, 3, 4, 50, 24),
    ('hair', 2, 5, 2, 28, 25),
    ('gold', 3, 2, 3, 36, 25),
    ('gold', 3, 3, 1, 62, 25),
    ('rim', 1, 2, 2, 130, 24),
    ('gold', 3, 1, 3, 70, 25),
    ('rim', 8, 2, 1, 82, 25),
    ('nose', 2, 2, 1, 100, 25),
]

WOOD = "211923 35252a 513331 704735 97653e b88851".split()
RUSH = "101e21 183631 28543c 45733c 78a044 b4c85a e4dc85".split()
BRASS = "432a26 74432a a76531 d49843 eeca67 fff1a3".split()
IRON = "142329 254044 406260 739282 adc5a3 e6f0c7".split()


def paint(mat, side, x, y, w, h, rng):
    speck = rng.choice([-1, 0, 0, 0, 1])
    grain = ((x * 7 + y // 5) % 5) // 2
    light = None
    if mat == "leaf":
        if (y == 0 or y == 5) and x != 1 and w == 3 and side >= 2:
            return None, None
        return RUSH[min(6, 3 + (x == 1) + (y < 3) + speck)], None
    if mat == "hollow":
        return RUSH[0], None
    if mat == "face" and side == 3:
        row = ["11111111", "12222221", "14322341", "10033001",
               "12233221", "21344312", "11100111", "21211212"][y]
        if y == 3 and x in (1, 2, 5, 6):
            light = "91df75" if x in (2, 5) else "55a65a"
            return light, light
        return WOOD[int(row[x])], None
    if mat == "heart" and side == 3:
        return BRASS[int(["0330", "3553", "5115", "4114", "2442", "0220"][y][x])], None
    if mat in ("rim", "weave"):
        # Reverse the diagonal at each bundle of reeds.
        lane = (y + (x if (x // 3) % 2 else -x)) % 4
        if mat == "rim" and y == 0:
            return BRASS[3 + speck], None
        return RUSH[max(0, [1, 3, 4, 2][lane] + speck - (y == h-1))], None
    if mat in ("hair", "beard"):
        return RUSH[max(0, 1 + grain + speck - (y == h-1))], None
    if mat in ("steel", "edge"):
        if mat == "edge" and side in (2, 4):
            z = x if side == 4 else w-1-x
            if z > 1 and y > h-5 and y < h-2:
                return None, None
            return IRON[5 if z == 0 else 3 + speck], None
        return IRON[4 if side == 3 else 2 + speck], None
    if mat == "gold":
        return BRASS[4 + speck - (y == h-1)], None
    if mat in ("shaft", "belt") and y % 5 == 1:
        return BRASS[2 + speck], None
    return WOOD[max(0, 2 + grain + speck - (mat in ("boot", "belt")))], None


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
