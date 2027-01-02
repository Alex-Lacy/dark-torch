"""Paint great_ziz_foot from its cube UVs. Matching feathers and scales share tiles."""
from pathlib import Path

from PIL import Image


NAME = "great_ziz_foot"
# Material, width, height, depth, atlas x and y
TILES = [
    ('bevel', 9, 48, 22, 0, 0),
    ('front', 10, 48, 21, 62, 0),
    ('side', 22, 48, 10, 124, 0),
    ('bevel', 22, 48, 9, 188, 0),
    ('scale', 14, 16, 30, 124, 58),
    ('scale', 20, 17, 26, 0, 70),
    ('scale', 23, 20, 20, 92, 104),
    ('scale', 26, 15, 24, 0, 144),
    ('scale', 10, 11, 26, 178, 104),
    ('scale', 30, 16, 18, 100, 144),
    ('scale', 10, 11, 23, 100, 178),
    ('scale', 30, 16, 14, 166, 178),
    ('scale', 10, 11, 18, 0, 183),
    ('cap', 22, 1, 22, 166, 208),
    ('scale', 11, 13, 10, 56, 183),
    ('horn', 8, 10, 8, 56, 206),
    ('horn', 6, 10, 6, 0, 212),
    ('cuff', 18, 9, 5, 88, 212),
    ('horn', 4, 8, 5, 24, 212),
    ('plate', 14, 7, 4, 42, 224),
    ('scale', 8, 3, 6, 134, 212),
    ('horn', 2, 3, 3, 134, 221),
]
GOLD = "362c25 594637 806344 a78455 c6a878".split()
HORN = "0c0c10 1c1d24 34363f 565963".split()


def pigment(kind, face, x, y, w, h):
    top = face == "top"
    side = face in ("left", "right")
    light = int(top) - int(face == "bottom")
    if kind == "cap":
        if top and abs(x - 10.5) + abs(y - 10.5) <= 15:
            return GOLD[2]
        return None
    if kind in ("front", "side", "bevel"):
        if top or face == "bottom":
            return None
        # The front courses turn the corner on both chamfers.
        if kind == "front" and face == "front":
            return GOLD[0]
        if kind == "bevel" and face in ("front", "left"):
            edge = x if face == "left" else w - 1 - x
            return GOLD[(1, 2, 2, 2, 3, 2, 1, 0)[(y + edge // 3) % 8]]
    if kind in ("plate", "cuff"):
        if top or face == "bottom":
            return GOLD[1]
        edge = abs(x - (w - 1) / 2) if not side else 7
        # A worn lip dips two pixels in the middle.
        v = y + (edge >= 3) + (edge >= 6)
        shade = (1, 2, 3, 3, 3, 4, 2, 1, 0, 0, 0)[v]
        return GOLD[max(0, shade - int(edge >= 5))]
    if kind in ("scale", "front", "side", "bevel"):
        # Twelve staggered rows per repeat.
        a = abs((x + 3 * ((y // 4) % 2)) % 6 - 2.5)
        b = (y + (a > 2)) % 4
        shade = (1, 2, 3, 2)[b] + light - (a > 2)
        return GOLD[min(4, max(0, shade))]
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
