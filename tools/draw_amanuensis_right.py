"""Draw the AmanuensisRight skin and emissive layer from the model UV layout."""
from pathlib import Path
import random
from PIL import Image, ImageDraw

SIZE = 256
BOXES = [
    # hand
    # grip
    (0, 0, 20, 10, 18, 'kiln'),
    (182, 17, 16, 3, 13, 'clay'),
    (182, 0, 16, 8, 9, 'clay'),
    (76, 0, 20, 14, 8, 'robe'),
    (132, 0, 22, 16, 3, 'gold'),
    (132, 19, 16, 10, 2, 'fold'),
    (240, 12, 4, 4, 4, 'robe'),
    (44, 56, 4, 4, 5, 'robe'),
    (24, 56, 4, 4, 6, 'robe'),
    # index
    (118, 31, 5, 6, 14, 'clay'),
    # hook
    (32, 28, 4, 5, 11, 'ink'),
    # tip
    (180, 52, 4, 4, 7, 'ink'),
    (62, 38, 3, 1, 4, 'ink_nail'),
    # thumb
    (76, 22, 6, 6, 15, 'clay'),
    # pad
    (216, 33, 5, 5, 12, 'ink'),
    (62, 28, 1, 4, 6, 'ink_nail'),
    # middle
    (180, 33, 4, 5, 14, 'clay'),
    # middleJoint
    (62, 43, 4, 4, 10, 'ink'),
    # middleTip
    (156, 44, 4, 4, 8, 'ink'),
    (118, 22, 3, 1, 4, 'ink_nail'),
    # ring
    (216, 50, 4, 5, 13, 'clay'),
    # ringJoint
    (90, 43, 4, 4, 9, 'ink'),
    # ringTip
    (232, 0, 4, 4, 8, 'ink'),
    (240, 20, 3, 1, 4, 'ink_nail'),
    # little
    (0, 28, 4, 5, 12, 'clay'),
    # littleJoint
    (32, 44, 4, 4, 8, 'ink'),
    # littleTip
    (0, 45, 4, 4, 8, 'ink'),
    (240, 25, 3, 1, 4, 'ink_nail'),
    # pen
    (20, 57, 1, 2, 1, 'ink'),
    (232, 12, 2, 3, 2, 'gold_nib'),
    (202, 59, 3, 3, 3, 'gold'),
    (156, 31, 3, 10, 3, 'ink'),
    (0, 57, 5, 2, 5, 'gold'),
    (168, 19, 3, 22, 3, 'wood'),
    (0, 64, 5, 2, 5, 'gold'),
    (202, 52, 3, 4, 3, 'gold_nib'),
]

skin = Image.new("RGBA", (SIZE, SIZE))
glow = Image.new("RGBA", skin.size)
rng = random.Random(512)
colors = {
    "clay": (150, 87, 60), "kiln": (115, 62, 46), "nail": (192, 132, 91),
    "ink": (32, 38, 43), "robe": (44, 66, 63), "fold": (28, 43, 44),
    "gold": (175, 123, 58), "paper": (205, 170, 112), "wood": (77, 43, 33),
}


def face(u, v, w, h, material, side):
    tile = Image.new("RGBA", (w, h))
    light = Image.new("RGBA", (w, h))
    draw = ImageDraw.Draw(tile)
    lit = ImageDraw.Draw(light)
    base = colors[material.split("_")[0]]
    patches = {}
    for y in range(h):
        for x in range(w):
            key = (x // 3, y // 3)
            tone = patches.setdefault(key, rng.choice([-8, -4, 0, 0, 6, 11]))
            tone += rng.choice([-8, -3, 0, 0, 4, 7])
            if material in ("robe", "fold"):
                tone += (6, 2, -2, -9, -7)[x % 5]
            if material == "wood":
                tone += (8, 0, -7, 1)[(y if w > h else x) % 4]
            if material == "gold":
                tone += (0, 17, 39, 4, -23, -15)[(x + y // 2) % 6]
            if y == 0 or x == 0:
                tone += 19
            if y == h - 1 or x == w - 1:
                tone -= 24
            tile.putpixel((x, y), tuple(max(0, min(255, c + tone)) for c in base))
    if material in ("clay", "kiln") and min(w, h) >= 6:
        for _ in range(1 + w * h // 140):
            x, y = rng.randrange(w), rng.randrange(h)
            for i in range(rng.randint(2, 7)):
                draw.point((x + 1, y), "#bc7950")
                draw.point((x, y), "#60372d")
                x += rng.choice([-1, 0, 0, 1])
                y += 1
    if material == "robe" and h >= 6:
        draw.line((0, h - 3, w, h - 3), "#b38749")
        for x in range(1, w, 4):
            draw.point((x, h - 4), "#ebbd68")
    if material == "gold" and w >= 7 and h >= 3:
        for x in range(2, w, 6):
            draw.point((x, h // 2), "#543727")
            draw.point((x, h // 2 - 1), "#ffe099")
    if material == "gold_nib":
        lit.line((w // 2, 0, w // 2, h - 1), "#ffcf63")
    if material == "ink_nail":
        draw.line((0, 0, w, 0), "#82604b")
    skin.paste(tile, (u, v))
    glow.paste(light, (u, v))


for u, v, w, h, d, material in BOXES:
    face(u + d, v, w, d, material, "top")
    face(u + d + w, v, w, d, material, "bottom")
    for width, side in zip((d, w, d, w), ("west", "front", "east", "back")):
        face(u, v + d, width, h, material, side)
        u += width

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/hod"
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "amanuensis_right.png")
glow.save(out / "amanuensis_right_glow.png")
