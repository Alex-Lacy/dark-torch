"""Paint Zahhak's box UVs. Opposite limbs share the same cuts of skin and iron."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/malkuth")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (512, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(812)
# Material, origin, width, height, depth
boxes = [
    ("pitch", 0, 0, 24, 14, 16),
    ("belt", 81, 0, 26, 5, 18),
    ("lock", 170, 0, 8, 7, 2),
    ("skin", 191, 0, 28, 16, 17),
    ("back", 282, 0, 34, 17, 19),
    ("neck", 389, 0, 14, 8, 13),
    ("iron", 444, 0, 16, 4, 15),
    ("face", 0, 37, 14, 15, 14),
    ("nose", 57, 37, 3, 6, 3),
    ("hair", 70, 37, 15, 16, 6),
    ("beard", 113, 37, 12, 6, 9),
    ("braid", 156, 37, 8, 5, 6),
    ("gold", 185, 37, 6, 2, 5),
    ("braid", 208, 37, 4, 4, 4),
    ("skin", 225, 37, 6, 2, 2),
    ("hair", 242, 37, 2, 10, 5),
    ("gold", 257, 37, 2, 2, 3),
    ("braid", 268, 37, 2, 5, 3),
    ("muscle", 279, 37, 16, 10, 4),
    ("scar", 320, 37, 12, 11, 12),
    ("wound", 369, 37, 10, 2, 10),
    ("scar", 410, 37, 3, 5, 8),
    ("raw", 433, 37, 7, 5, 3),
    ("raw", 454, 37, 6, 5, 3),
    ("steel", 473, 37, 4, 1, 2),
    ("steel", 486, 37, 1, 4, 2),
    ("edge", 493, 37, 2, 5, 3),
    ("steel", 0, 67, 4, 6, 2),
    ("muscle", 13, 67, 12, 6, 10),
    ("iron", 58, 67, 5, 5, 6),
    ("gold", 81, 67, 3, 3, 2),
    ("skin", 92, 67, 12, 13, 12),
    ("muscle", 141, 67, 10, 12, 10),
    ("iron", 182, 67, 11, 3, 11),
    ("skin", 227, 67, 10, 15, 10),
    ("cuff", 268, 67, 12, 9, 12),
    ("iron", 317, 67, 4, 4, 4),
    ("gold", 334, 67, 2, 6, 6),
    ("skin", 351, 67, 9, 9, 10),
    ("digits", 390, 67, 6, 6, 11),
    ("muscle", 425, 67, 4, 5, 5),
    ("iron", 444, 67, 8, 8, 5),
    ("lock", 471, 67, 6, 6, 2),
    ("edge", 488, 67, 2, 4, 3),
    ("steel", 499, 67, 1, 5, 2),
]


def paint(mat, u, v, w, h, front=False, top=False):
    for x in range(w):
        grain = rng.choice([-8, 0, 0, 6])
        tide = rng.randrange(7, 12)
        for y in range(h):
            light = None
            rim = min(x, w-1-x, y, h-1-y)
            shade = grain + rng.choice([-6, 0, 0, 5])
            if y == 0 or top:
                shade += 13
            if y >= h-2 and not top:
                shade -= 16
            color = 0x80352B if mat == "muscle" else 0x682C26
            if mat in ("skin", "muscle", "neck", "back"):
                if (x + y//3) % 9 == 2 and y > 2:
                    shade -= 14
                if w >= 10 and 2 < x < w-2 and y == 2+x//3:
                    color = 0xAC5140
                if mat == "back" and abs(x-w//2) <= 1:
                    shade -= 24
            elif mat in ("hair", "beard", "braid"):
                color = 0x211B19
                if (x + (y//2 if x < w/2 else -y//2)) % 4 == 1:
                    color = 0x49302A
                if mat == "beard" and front and y < 2 and 2 <= x <= 9:
                    color = 0x170909 if y else 0xD69F70
            elif mat == "face":
                a = min(x, w-1-x)
                if y in (2, 3):
                    color = 0xB4684A if y == 3 else 0x914639
                if front:
                    if y in (7, 8, 9) and 1 <= a <= 5:
                        color = 0x200F0C
                    if y == 8 and 2 <= a <= 4:
                        color = light = 0xFFDE88 if a == 4 else 0xFF5415
                    if y >= 10 and a == 3:
                        color = 0x41130D
                    if y >= 12 or (a < 2 and y > 8):
                        color = 0x201513
            elif mat in ("scar", "raw", "wound"):
                color = 0x9C3524 if mat == "scar" else 0xC05137
                cut = (x*3 + y + y//3) % 11
                if cut < 4:
                    color = 0x500F0B
                if cut == 4 or (top and mat == "wound"):
                    color = light = 0xFA4211 if cut == 4 else 0xCA2005
                if mat == "wound" and top and rim >= 3:
                    color, light = 0x230B09, None
            elif mat == "pitch":
                if y >= tide-3:
                    color = 0x1D1615
                if y >= tide:
                    color = light = 0xFF640C if y == tide else 0xBA2105
            elif mat == "digits":
                if (x if w == 11 else y) % 3 == 2:
                    shade -= 38
            elif mat != "nose":
                color = 0x383737
                if mat in ("steel", "edge"):
                    color = 0xADA08A if mat == "steel" else 0x726858
                    if x == 0:
                        shade += 19
                if mat in ("gold", "lock"):
                    color = 0xBE7332 if rim == 0 else 0x643317
                if mat in ("belt", "cuff", "iron"):
                    if y in (0, h-1):
                        color = 0x897964
                    elif x % 5 == 2 and y == h//2:
                        color = 0xD48A46
                    elif y == 1:
                        color = 0x171716
            pixel = u+x, v+y
            skin.putpixel(pixel, tuple(max(0, min(255, ((color >> n) & 255)+shade))
                                       for n in (16, 8, 0)))
            if light:
                glow.putpixel(pixel, tuple((light >> n) & 255 for n in (16, 8, 0)))


for material, u, v, w, h, d in boxes:
    paint(material, u+d, v, w, d, top=True)
    paint(material, u+d+w, v, w, d)
    for i, width in enumerate((d, w, d, w)):
        paint(material, u, v+d, width, h, front=i == 1)
        u += width

skin.save(out / "chained_dragon.png")
glow.save(out / "chained_dragon_glow.png")
