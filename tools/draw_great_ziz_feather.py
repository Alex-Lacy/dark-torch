"""Paint great_ziz_feather from its cube UVs. Matching feathers and scales share tiles."""
from pathlib import Path

from PIL import Image


NAME = "great_ziz_feather"
# Material, width, height, depth, atlas x and y
TILES = [
    ('shaft', 3, 35, 3, 0, 0),
    ('shaft', 4, 28, 4, 12, 0),
    ('shaft', 2, 18, 2, 28, 0),
    ('barb-1', 16, 6, 1, 36, 0),
    ('barb-1', 15, 6, 1, 70, 0),
    ('barb-1', 13, 6, 1, 102, 0),
    ('barb1', 13, 6, 1, 130, 0),
    ('barb1', 12, 6, 1, 158, 0),
    ('barb1', 11, 6, 1, 184, 0),
    ('barb-1', 10, 6, 1, 208, 0),
    ('barb1', 9, 6, 1, 230, 0),
    ('tip-1', 9, 6, 1, 36, 7),
    ('tip1', 9, 6, 1, 56, 7),
    ('tip-1', 7, 6, 1, 76, 7),
    ('barb-1', 6, 6, 1, 92, 7),
    ('tip1', 6, 6, 1, 106, 7),
    ('barb-1', 5, 6, 1, 120, 7),
    ('barb1', 5, 6, 1, 132, 7),
    ('tip-1', 5, 6, 1, 144, 7),
    ('tip1', 3, 6, 1, 156, 7),
]
PALE = "59636b 7f8a92 a3adb3 c4ccd0 e2e7e8".split()
STORM = "1a1e24 2c333b 434d57 5f6c78 7d8b97".split()
DARK = "0e1014 181c22 262c35 373f4a 4d5863".split()


def pigment(kind, face, x, y, w, h):
    top = face == "top"
    side = face in ("left", "right")
    light = int(top) - int(face == "bottom")

    if kind == "shaft":
        return PALE[4 if x == 0 or top else 3 if x < w - 1 else 1]
    outer = (kind.endswith("-1")) != (face == "back")
    along = w - x - 1 if outer else x
    ramp = DARK if kind.startswith("tip") else STORM
    if along >= w - 2 and y < 2 and not side:
        return ramp[1]
    return ramp[min(4, max(0, 3 + light - (y > 3) - (along > w * .7) + (y == 1)))]


def draw():
    skin = Image.new("RGBA", (256, 256))
    glow = Image.new("RGBA", skin.size)
    for kind, w, h, d, u, v in TILES:
        faces = (("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
                 ("right", 0, d, d, h), ("front", d, d, w, h),
                 ("left", d + w, d, d, h), ("back", 2 * d + w, d, w, h))
        for face, a, b, width, height in faces:
            for y in range(height):
                for x in range(width):
                    color = pigment(kind, face, x, y, width, height)
                    if color:
                        point = u + a + x, v + b + y
                        skin.putpixel(point, tuple(bytes.fromhex(color)) + (255,))
    folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chesed"
    skin.save(folder / (NAME + ".png"))
    glow.save(folder / (NAME + "_glow.png"))


if __name__ == "__main__":
    draw()
