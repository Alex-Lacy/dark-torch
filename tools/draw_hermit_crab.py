"""Paint the hermit_crab atlas. Each entry matches one model cube."""
from pathlib import Path
from random import Random

from PIL import Image

BOX_LAYOUT = [
    (0, 0, 16, 16, 16, 'block'),
    (65, 0, 12, 3, 12, 'armor'),
    (0, 33, 10, 1, 9, 'joint'),
    (39, 33, 8, 3, 4, 'joint'),
    (64, 33, 1, 5, 1, 'ivory'),
    (69, 33, 3, 3, 2, 'eye'),
    (80, 33, 1, 2, 1, 'ivory'),
    (85, 33, 4, 2, 2, 'armor'),
    (98, 33, 2, 3, 2, 'joint'),
    (107, 33, 1, 3, 1, 'ivory'),
    (112, 33, 4, 2, 2, 'armor'),
    (0, 44, 2, 3, 2, 'joint'),
    (9, 44, 1, 3, 1, 'ivory'),
    (14, 44, 4, 2, 2, 'armor'),
    (27, 44, 2, 3, 2, 'joint'),
    (36, 44, 1, 3, 1, 'ivory'),
    (41, 44, 2, 2, 6, 'joint'),
    (58, 44, 5, 4, 4, 'armor'),
    (77, 44, 4, 1, 2, 'ivory'),
    (90, 44, 3, 1, 3, 'ivory'),
    (103, 44, 1, 5, 1, 'ivory'),
    (108, 44, 3, 3, 2, 'eye'),
    (119, 44, 1, 2, 1, 'ivory'),
    (0, 53, 4, 2, 2, 'armor'),
    (13, 53, 2, 3, 2, 'joint'),
    (22, 53, 1, 3, 1, 'ivory'),
    (27, 53, 4, 2, 2, 'armor'),
    (40, 53, 2, 3, 2, 'joint'),
    (49, 53, 1, 3, 1, 'ivory'),
    (54, 53, 4, 2, 2, 'armor'),
    (67, 53, 2, 3, 2, 'joint'),
    (76, 53, 1, 3, 1, 'ivory'),
    (81, 53, 2, 2, 6, 'joint'),
    (98, 53, 4, 4, 4, 'armor'),
    (115, 53, 3, 1, 2, 'ivory'),
    (0, 62, 3, 1, 3, 'ivory'),
]

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(42)


def pixel(mat, face, x, y, w, h):
    if mat == "block":
        return "919191", False
    if mat == "eye" and face == "front":
        return ("e7fff6" if y == 0 else "54efd7"), True
    colors = {
        "armor": "451e2b 812f34 b74635 e46339 ff9450 ffd080",
        "joint": "181e29 26303a 324454 496272 719195 abc6b2",
        "ivory": "883b32 c36b43 ea9955 ffc677 ffe6a8 fff5d6",
        "eye": "0c131d 101722 141e29 192335 28394a 406265",
    }
    shade = 3 - int(y >= h/2) - int(y == h-1)
    if face == "top":
        shade = 4
    elif face == "bottom":
        shade = 0
    elif y == 0:
        shade = 4
    elif mat == "armor" and h >= 3 and y == 1 and x % 4 == 1:
        shade = 5
    if mat == "joint" and h >= 4 and y == h-2 and face != "bottom":
        return "fba250", False
    shade += rng.choice([0, 0, 0, 1, -1])
    return colors[mat].split()[max(0, min(5, shade))], False


def draw_box(u, v, w, h, d, material):
    faces = [
        ("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
        ("right", 0, d, d, h), ("front", d, d, w, h),
        ("left", d + w, d, d, h), ("back", 2*d + w, d, w, h),
    ]
    for face, dx, dy, width, height in faces:
        for y in range(height):
            for x in range(width):
                at = u + dx + x, v + dy + y
                color, lit = pixel(material, face, x, y, width, height)
                skin.putpixel(at, (*bytes.fromhex(color), 255))
                if lit:
                    glow.putpixel(at, skin.getpixel(at))


if __name__ == "__main__":
    for box in BOX_LAYOUT:
        draw_box(*box)
    out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
    out.mkdir(parents=True, exist_ok=True)
    # What it carries is the stone it was a moment ago, on every side.
    stone = Image.open(out.parents[1] / "block/abyss/hermit_crab_shell.png").convert("RGBA")
    for at in ((16, 0), (32, 0), (0, 16), (16, 16), (32, 16), (48, 16)):
        skin.paste(stone, at)
        glow.paste((0, 0, 0, 0), (*at, at[0] + 16, at[1] + 16))
    skin.save(out / "hermit_crab.png")
    glow.save(out / "hermit_crab_glow.png")
