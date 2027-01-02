"""Paint great_ziz_feather from its cube UVs. Matching feathers and scales share tiles."""
from pathlib import Path

from PIL import Image


NAME = "great_ziz_feather"
# Material, width, height, depth, atlas x and y
TILES = [
    ('shaft', 3, 35, 5, 0, 0),
    ('shaft', 4, 28, 6, 16, 0),
    ('shaft', 2, 18, 3, 36, 0),
    ('barb-1', 16, 6, 2, 46, 0),
    ('barb-1', 15, 6, 2, 82, 0),
    ('barb-1', 13, 6, 2, 116, 0),
    ('barb1', 13, 6, 2, 146, 0),
    ('barb1', 12, 6, 2, 176, 0),
    ('barb1', 11, 6, 2, 204, 0),
    ('barb-1', 10, 6, 2, 230, 0),
    ('barb1', 9, 6, 2, 46, 8),
    ('tip-1', 9, 6, 2, 68, 8),
    ('tip1', 9, 6, 2, 90, 8),
    ('tip-1', 7, 6, 2, 112, 8),
    ('barb-1', 6, 6, 2, 130, 8),
    ('tip1', 6, 6, 2, 146, 8),
    ('barb-1', 5, 6, 2, 162, 8),
    ('barb1', 5, 6, 2, 176, 8),
    ('tip-1', 5, 6, 2, 190, 8),
    ('tip1', 3, 6, 2, 204, 8),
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
