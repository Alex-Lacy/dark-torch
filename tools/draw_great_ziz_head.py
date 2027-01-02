"""Paint great_ziz_head from its cube UVs. Matching feathers and scales share tiles."""
from pathlib import Path

from PIL import Image


NAME = "great_ziz_head"
# Material, width, height, depth, atlas x and y
TILES = [
    ('pale', 30, 28, 34, 0, 0),
    ('dark', 4, 16, 23, 128, 0),
    ('storm', 24, 5, 31, 128, 39),
    ('pale', 4, 7, 29, 0, 62),
    ('pale', 22, 9, 26, 66, 75),
    ('pale', 6, 6, 26, 162, 75),
    ('storm', 16, 4, 27, 162, 107),
    ('pale', 24, 22, 9, 0, 98),
    ('pinion', 6, 4, 26, 66, 110),
    ('dark', 4, 8, 22, 0, 129),
    ('dark', 5, 4, 25, 130, 138),
    ('amber', 15, 5, 23, 52, 140),
    ('eye', 4, 12, 16, 190, 138),
    ('pinion', 6, 4, 23, 190, 166),
    ('mouth', 16, 2, 22, 0, 168),
    ('gold', 18, 13, 11, 128, 167),
    ('pinion', 6, 4, 20, 76, 168),
    ('cere', 22, 12, 10, 0, 192),
    ('pale', 16, 7, 15, 128, 191),
    ('gold', 14, 11, 7, 64, 192),
    ('lid', 2, 1, 16, 190, 193),
    ('horn', 10, 10, 6, 64, 210),
    ('dark', 2, 4, 10, 226, 193),
    ('horn', 7, 9, 5, 226, 207),
    ('pale', 2, 4, 9, 106, 192),
    ('pinion', 4, 3, 9, 96, 210),
    ('amber', 2, 4, 6, 190, 210),
    ('amber', 9, 3, 6, 122, 213),
    ('horn', 4, 5, 3, 206, 210),
    ('mouth', 2, 2, 3, 152, 213),
]
PALE = "59636b 7f8a92 a3adb3 c4ccd0 e2e7e8".split()
STORM = "1a1e24 2c333b 434d57 5f6c78 7d8b97".split()
DARK = "0e1014 181c22 262c35 373f4a 4d5863".split()
GOLD = "5a3a0e 8e6018 c08a26 e2b448 f6dc8c".split()
HORN = "0c0c10 1c1d24 34363f 565963".split()


def pigment(kind, face, x, y, w, h):
    top = face == "top"
    side = face in ("left", "right")
    light = int(top) - int(face == "bottom")
    if kind == "eye" and side:
        # A square pupil just forward of centre in a stepped gold iris.
        u = x if face == "left" else w - 1 - x
        a, b = abs(u - 7.5), abs(y - 5.5)
        if a + b > 10 or (a > 6 and b > 3):
            return DARK[0]
        if 4 <= u <= 9 and 3 <= y <= 8:
            return "100c0a"
        if a + b > 8 or b > 4 or a > 6:
            return "c08a26"
        return "ffe099" if y < 6 else "ffedb8"
    if kind in ("eye", "mouth"):
        return DARK[0]
    if kind == "lid":
        return DARK[2]
    if kind in ("cere", "gold", "amber"):
        shade = (3 if kind != "amber" else 2) + light
        shade -= (y >= h * .62) + (y >= h - 2)
        if side and x < 2 and y < h // 2:
            shade += 1
        return GOLD[max(0, min(4, shade))]
    if kind == "horn":
        return HORN[min(3, max(0, 2 + light - (y >= h // 2) + (x < 2)))]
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
                        if kind == "eye" and color.startswith("ff"):
                            glow.putpixel(point, (238, 202, 132, 255))
    folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/chesed"
    skin.save(folder / (NAME + ".png"))
    glow.save(folder / (NAME + "_glow.png"))


if __name__ == "__main__":
    draw()
