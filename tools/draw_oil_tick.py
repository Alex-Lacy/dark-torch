"""Paint OilTick. Opposite limbs deliberately reuse the same UV islands."""
from pathlib import Path
from random import Random

from PIL import Image

target = Path("src/main/resources/assets/darktorch/textures/entity/gevurah/oil_tick")
skin = Image.new("RGBA", (64, 64))
glow = Image.new("RGBA", skin.size)
rng = Random(274)
colors = {
    "hook": "211a1a 392f2c 594338 88664b cca56f",
    "ash": "252225 403c3b 716962 9f9990 cec3ad",
    "oil": "a6380a d45a0b f89312 ffc432 fff39b",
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
                if material == "oil":
                    k = 3 if face == 0 else 1 if face == 1 else 2
                    if face > 1 and width > 1:
                        k = int(("34", "21")[y][x]) if width == 2 else int(("343", "234", "112")[y][x])
                if material == "ash" and width == 5 and face > 1:
                    k = int(("22332", "31223", "21312", "22122", "10011")[y][x])
                point = u+a+x, v+b+y
                skin.putpixel(point, ramp[k])
                if material == "oil":
                    glow.putpixel(point, ramp[k])


box(0, 0, 1, 2, 1, "hook")
box(4, 0, 3, 3, 5, "ash")
box(20, 0, 5, 5, 5, "ash")
box(40, 0, 3, 3, 3, "oil")
box(52, 0, 2, 1, 2, "oil")
box(0, 10, 2, 2, 1, "oil")
box(6, 10, 1, 2, 2, "oil")
box(12, 10, 3, 1, 1, "hook")
box(20, 10, 1, 3, 1, "hook")
box(24, 10, 1, 1, 1, "hook")
box(28, 10, 1, 1, 1, "oil")
skin.save(target.with_suffix(".png"))
glow.save(target.with_name(target.name + "_glow.png"))
