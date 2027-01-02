"""Paint great_ziz_foot from its cube UVs. Matching feathers and scales share tiles."""
from pathlib import Path

from PIL import Image


NAME = "great_ziz_foot"
# Material, width, height, depth, atlas x and y
TILES = [
    ('shin', 22, 48, 22, 0, 0),
    ('scale', 24, 17, 24, 88, 0),
    ('scale', 28, 14, 25, 88, 41),
    ('scale', 10, 11, 26, 0, 70),
    ('scale', 10, 11, 23, 72, 80),
    ('scale', 10, 11, 18, 194, 0),
    ('scale', 11, 13, 10, 194, 29),
    ('horn', 8, 10, 8, 194, 52),
    ('scale', 18, 9, 7, 194, 70),
    ('horn', 6, 10, 6, 138, 80),
    ('horn', 4, 8, 5, 162, 80),
    ('scale', 8, 3, 6, 180, 86),
    ('horn', 2, 3, 3, 244, 29),
]
GOLD = "5a3a0e 8e6018 c08a26 e2b448 f6dc8c".split()
HORN = "0c0c10 1c1d24 34363f 565963".split()


def pigment(kind, face, x, y, w, h):
    top = face == "top"
    side = face in ("left", "right")
    light = int(top) - int(face == "bottom")
    if kind == "shin" and face == "bottom":
        return None
    if kind in ("shin", "scale"):
        # Eight six-pixel courses continue over the shin joint.
        row = y // 6
        a = abs((x + 5 * (row % 2)) % 11 - 5)
        b = (y + (a >= 4) + (a == 5)) % 6
        shade = (1, 2, 3, 2, 2, 1)[b] + light
        return GOLD[min(4, max(0, shade - (a == 5) + (a < 3 and b == 2)))]
    if kind == "horn":
        return HORN[min(3, max(0, 2 + light - (y >= h // 2) + (x < 2)))]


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
