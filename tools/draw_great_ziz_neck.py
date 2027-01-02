"""Paint great_ziz_neck from its cube UVs. Matching feathers and scales share tiles."""
from pathlib import Path

from PIL import Image


NAME = "great_ziz_neck"
# Material, width, height, depth, atlas x and y
TILES = [
    ('pale', 22, 21, 30, 0, 0),
    ('pale', 24, 23, 24, 104, 0),
    ('storm', 6, 9, 24, 104, 47),
    ('pale', 6, 10, 23, 164, 47),
    ('storm', 21, 6, 26, 0, 51),
    ('pale', 18, 5, 25, 94, 80),
    ('pinion', 10, 3, 27, 180, 80),
    ('pale', 4, 6, 6, 0, 83),
    ('pinion', 4, 5, 6, 20, 83),
    ('pale', 10, 3, 5, 40, 83),
]
PALE = "59636b 7f8a92 a3adb3 c4ccd0 e2e7e8".split()
STORM = "1a1e24 2c333b 434d57 5f6c78 7d8b97".split()
DARK = "0e1014 181c22 262c35 373f4a 4d5863".split()


def pigment(kind, face, x, y, w, h):
    top = face == "top"
    side = face in ("left", "right")
    light = int(top) - int(face == "bottom")

    return plumage(kind, x, y, w, h, light)


def plumage(kind, x, y, w, h, light):
    if kind == "pinion":
        a = abs(x - (w - 1) / 2)
        if a < 1 and h > 6:
            return PALE[2]
        return DARK[2 if y < 4 else 3 + int((y + int(a)) % 5 < 2)]
    ramp = {"dark": DARK, "pale": PALE, "storm": STORM}[kind]
    row = y // 9
    edge = abs((x + 5 * row) % 10 - 4.5)
    tip = y % 9 + int(edge * .8)
    shade = 2 + light + (tip >= 5) - (tip >= 9) - (edge > 4)
    return ramp[min(4, max(0, shade))]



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
