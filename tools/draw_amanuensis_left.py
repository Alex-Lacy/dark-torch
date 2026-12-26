"""Draw the AmanuensisLeft skin and emissive layer from the model UV layout."""
from pathlib import Path
import random
from PIL import Image, ImageDraw

SIZE = 256
BOXES = [
    # hand
    (0, 0, 42, 16, 39, 'clay'),
    (162, 24, 36, 14, 10, 'kiln'),
    (98, 55, 31, 3, 25, 'kiln'),
    (0, 247, 7, 2, 7, 'gold'),
    (0, 84, 23, 1, 21, 'kiln_eye'),
    # cuff
    (0, 55, 40, 20, 9, 'robe'),
    (162, 0, 42, 21, 3, 'gold'),
    (98, 83, 34, 15, 2, 'fold'),
    # upper
    (112, 152, 24, 1, 11, 'clay_upper'),
    # lower
    (0, 176, 24, 1, 11, 'clay_lower'),
    # index
    (0, 106, 10, 15, 17, 'clay'),
    (54, 106, 8, 4, 8, 'kiln'),
    # indexJoint
    (200, 120, 9, 13, 15, 'kiln'),
    # indexTip
    (0, 212, 8, 11, 12, 'clay'),
    (28, 247, 6, 2, 7, 'nail'),
    # middle
    (88, 100, 10, 15, 19, 'clay'),
    (54, 118, 8, 4, 8, 'kiln'),
    # middleJoint
    (0, 138, 9, 13, 17, 'kiln'),
    # middleTip
    (40, 188, 8, 11, 12, 'clay'),
    (54, 247, 6, 2, 7, 'nail'),
    # ring
    (146, 120, 10, 15, 17, 'clay'),
    (0, 235, 8, 4, 8, 'kiln'),
    # ringJoint
    (200, 148, 9, 13, 15, 'kiln'),
    (112, 134, 10, 14, 4, 'gold'),
    # ringTip
    (70, 164, 8, 11, 12, 'clay'),
    (80, 245, 6, 2, 7, 'nail'),
    # little
    (210, 48, 10, 15, 13, 'clay'),
    (32, 235, 8, 4, 8, 'kiln'),
    # littleJoint
    (0, 188, 9, 13, 11, 'kiln'),
    # littleTip
    (40, 211, 8, 11, 12, 'clay'),
    (80, 187, 6, 2, 7, 'nail'),
    # thumb
    (170, 83, 14, 16, 21, 'kiln'),
    # pad
    (54, 134, 12, 13, 17, 'clay'),
    (64, 234, 8, 2, 9, 'nail'),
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
    if side == "bottom" and material == "kiln_eye":
        draw.polygon([(0, 10), (8, 4), (15, 4), (23, 10), (15, 17), (8, 17)], "#291d19")
        lit.ellipse((6, 5, 17, 15), "#e88a32")
        lit.ellipse((8, 6, 15, 14), "#ffda74")
        lit.rectangle((11, 6, 12, 14), "#201b1a")
        lit.rectangle((9, 8, 10, 9), "#fff9cf")
    if side == "bottom" and material in ("clay_upper", "clay_lower"):
        y = 0 if material == "clay_upper" else 10
        draw.line((1, y, 22, y), "#492d26")
        for x in range(3, 23, 4):
            draw.line((x, y, x + 1, y + (3 if y == 0 else -3)), "#e0a36c")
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
skin.save(out / "amanuensis_left.png")
glow.save(out / "amanuensis_left_glow.png")
