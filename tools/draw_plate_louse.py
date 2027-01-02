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
    "face": "2a1717 65221c 953523 c55026 ffd27c",
    "steel": "28282a 454447 6d7070 959a92 c7c9b8",
    "lining": "120f10 211819 322623 47372c 725037",
    "flute": "393534 656361 939389 c2c4b8 efead6",
    "brass": "472719 80502b b57c3c e1ac5c f9db93",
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
                if material == "steel":
                    if face == 0 and w == 7:
                        # Paired hammered flutes, chipped on the right.
                        k = int(("2343432", "3423243", "2432342", "1243421", "0123210")[y][x])
                    elif face == 0 and w == 9:
                        k = int(("342111243", "212333212", "122333221", "223333322",
                                 "323333323", "122222221", "342111243")[y][x])
                    elif face > 1:
                        k = 0 if y else (3 if x % 4 == 1 else 1)
                if material == "brass":
                    k = (4 if x % 3 == 1 else 2) if face == 0 else (1 if y else 3)
                if material == "flute":
                    k = 4 if face == 0 and y < 3 else 2
                if material == "face" and face == 3:
                    k = int(("4114", "1001")[y][x])
                if material == "claw" and d == 3:
                    k = 4 if face == 3 else 3 if face == 0 else 2
                point = u+a+x, v+b+y
                skin.putpixel(point, ramp[k])


box(0, 0, 6, 3, 7, "rust")
box(26, 0, 4, 2, 2, "face")
box(0, 10, 9, 2, 7, "steel")
box(32, 10, 3, 2, 2, "steel")
box(42, 10, 3, 2, 1, "lining")
box(0, 19, 7, 1, 5, "steel")
box(24, 19, 1, 1, 5, "flute")
box(36, 19, 7, 2, 1, "brass")
box(52, 19, 2, 1, 2, "brass")
box(0, 25, 3, 1, 1, "brass")
box(8, 25, 1, 1, 3, "claw")
box(16, 25, 3, 1, 1, "claw")
box(24, 25, 1, 2, 1, "rust")
skin.save(target.with_suffix(".png"))
glow.save(target.with_name(target.name + "_glow.png"))
