"""Paint PlateLouse. Opposite limbs deliberately reuse the same UV islands."""
from pathlib import Path
from random import Random

from PIL import Image

target = Path("src/main/resources/assets/darktorch/textures/entity/gevurah/plate_louse")
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(274)
colors = {
    "rust": "49201c 792d1d ad4326 de6b37 ffad63",
    "rim": "452722 853c26 b35a31 ce7c49 fbb57a",
    "iron": "342625 584540 756258 988778 cbbba1",
    "face": "2a1717 65221c 953523 c55026 ffd27c",
    "claw": "321c19 69281e 9b3921 cc5429 e99350",
}


def box(u, v, w, h, d, material):
    ramp = [tuple(bytes.fromhex(c)) + (255,) for c in colors[material].split()]
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for face, (a, b, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                k = rng.choice([1, 2, 2, 2, 3])
                if face == 1 or (face > 1 and y == height-1 and height > 1):
                    k = max(0, k-1)
                if material == "iron" and face == 0:
                    k = int(("433332", "301203", "322212", "211123", "332221", "202103", "122332")[y][x])
                if material == "face" and face == 3:
                    k = int(("4114", "1001")[y][x])
                if material == "rim" and height == 1 and face > 1:
                    k = 3 if x % 3 == 0 else 1
                point = u+a+x, v+b+y
                skin.putpixel(point, ramp[k])



box(0, 0, 6, 2, 9, "rust")
box(30, 0, 7, 1, 8, "rim")
box(0, 11, 6, 1, 7, "iron")
box(26, 11, 1, 1, 3, "rim")
box(34, 11, 4, 1, 1, "rust")
box(44, 11, 4, 2, 2, "face")
box(56, 11, 1, 1, 1, "claw")
box(0, 19, 3, 1, 1, "claw")
box(8, 19, 1, 2, 1, "rust")
skin.save(target.with_suffix(".png"))
glow.save(target.with_name(target.name + "_glow.png"))
