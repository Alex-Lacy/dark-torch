"""Paint DownMite. Opposite limbs deliberately reuse the same UV islands."""
from pathlib import Path
from random import Random

from PIL import Image

target = Path("src/main/resources/assets/darktorch/textures/entity/chesed/down_mite")
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(274)
colors = {
    "down": "756b58 b9ad92 ddd3b9 f5ebcf fff9eb",
    "tuft": "908470 cbbda0 e8ddc5 fbf3db fffff4",
    "foot": "7a3218 b94b1c e37422 ffaa40 fdd078",
    "eye": "16191a 292926 494337 d99129 fff8ce",
    "comb": "63301d af4a1d e57828 ffaf42 ffdd91",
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
                if material in ("down", "tuft") and face > 1:
                    if y == height-1:
                        k = 1 + x % 2
                    elif y == 0:
                        k = 3
                if material == "eye":
                    k = 1 if face == 0 else 2
                    if face == 3:
                        k = int(("40", "03")[y][x])
                if material == "comb" and height == 2:
                    k = 3 if y == 0 else 1
                point = u+a+x, v+b+y
                skin.putpixel(point, ramp[k])



box(0, 0, 5, 4, 5, "down")
box(20, 0, 4, 1, 4, "tuft")
box(36, 0, 3, 3, 1, "tuft")
box(44, 0, 3, 3, 1, "down")
box(52, 0, 1, 3, 3, "tuft")
box(60, 0, 1, 4, 1, "foot")
box(0, 9, 2, 2, 2, "eye")
box(8, 9, 1, 2, 1, "foot")
box(12, 9, 1, 1, 2, "foot")
box(18, 9, 1, 1, 3, "foot")
box(26, 9, 1, 2, 2, "comb")
box(32, 9, 1, 1, 1, "comb")
skin.save(target.with_suffix(".png"))
glow.save(target.with_name(target.name + "_glow.png"))
