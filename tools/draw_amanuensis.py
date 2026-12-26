"""Draw the Amanuensis skin and emissive layer from the model UV layout."""
from pathlib import Path
import random
from PIL import Image, ImageDraw

SIZE = 512
BOXES = [
    # desk
    (0, 0, 128, 5, 50, 'wood'),
    (0, 55, 126, 2, 48, 'gold'),
    (0, 105, 114, 15, 39, 'wood'),
    (348, 92, 42, 1, 28, 'paper_script'),
    (304, 216, 42, 19, 1, 'paper_script'),
    (380, 333, 28, 12, 4, 'wood'),
    (438, 396, 8, 4, 2, 'gold'),
    (348, 89, 2, 2, 1, 'ink'),
    (0, 159, 6, 14, 45, 'wood'),
    (388, 253, 7, 4, 46, 'gold'),
    (400, 169, 8, 14, 42, 'wood'),
    (0, 218, 9, 5, 43, 'gold'),
    (444, 333, 28, 12, 4, 'wood'),
    (0, 406, 8, 4, 2, 'gold'),
    (198, 223, 2, 2, 1, 'ink'),
    (102, 159, 6, 14, 45, 'wood'),
    (0, 266, 7, 4, 46, 'gold'),
    (204, 216, 8, 14, 42, 'wood'),
    (106, 272, 9, 5, 43, 'gold'),
    (60, 387, 12, 8, 11, 'ink'),
    (474, 242, 10, 2, 9, 'gold'),
    (380, 372, 6, 1, 5, 'ink'),
    (0, 436, 15, 4, 15, 'wood'),
    (488, 92, 5, 19, 5, 'gold'),
    (0, 414, 16, 2, 16, 'gold'),
    (468, 379, 11, 14, 11, 'paper_lamp'),
    (0, 384, 15, 2, 15, 'gold'),
    (328, 336, 9, 3, 9, 'wood'),
    (280, 328, 3, 3, 3, 'gold'),
    (348, 55, 2, 15, 2, 'fold'),
    (348, 72, 2, 15, 2, 'fold'),
    # ledger0
    (386, 303, 18, 4, 26, 'paper'),
    (0, 316, 20, 1, 28, 'kiln'),
    (322, 372, 2, 5, 27, 'wood'),
    # ledger1
    (292, 306, 18, 4, 26, 'paper'),
    (96, 320, 20, 1, 28, 'robe'),
    (380, 382, 2, 5, 27, 'wood'),
    # ledger2
    (192, 328, 18, 4, 26, 'paper'),
    (0, 345, 20, 1, 28, 'kiln'),
    (438, 404, 2, 5, 27, 'wood'),
    # body
    (356, 0, 40, 31, 21, 'fold'),
    (356, 52, 48, 17, 23, 'robe'),
    (390, 225, 34, 20, 8, 'robe'),
    (474, 303, 16, 26, 3, 'fold'),
    (496, 404, 6, 7, 2, 'gold'),
    (500, 167, 4, 16, 1, 'paper_script'),
    (210, 272, 28, 7, 19, 'fold'),
    (192, 358, 22, 3, 15, 'gold'),
    # right
    (306, 121, 18, 29, 19, 'robe'),
    (304, 276, 20, 9, 21, 'fold'),
    # rightSleeve
    (204, 159, 18, 16, 31, 'robe'),
    (106, 245, 20, 18, 9, 'fold'),
    (144, 349, 21, 19, 3, 'gold'),
    (474, 225, 18, 16, 1, 'ink_hollow'),
    # left
    (380, 121, 18, 29, 19, 'robe'),
    (210, 298, 20, 9, 21, 'fold'),
    # leftSleeve
    (302, 169, 18, 16, 31, 'robe'),
    (454, 121, 20, 18, 9, 'fold'),
    (280, 336, 21, 19, 3, 'gold'),
    (164, 245, 18, 16, 1, 'ink_hollow'),
    # neck
    (468, 349, 10, 20, 10, 'kiln'),
    (192, 376, 12, 3, 12, 'gold'),
    (266, 358, 14, 12, 14, 'fold'),
    (144, 371, 16, 8, 8, 'gold'),
    # bend
    (404, 349, 9, 10, 23, 'kiln'),
    (306, 105, 11, 12, 3, 'gold'),
    # head
    (304, 236, 22, 20, 20, 'kiln'),
    (96, 349, 20, 21, 4, 'clay_mask'),
    (454, 148, 16, 6, 13, 'kiln'),
    (500, 184, 3, 8, 3, 'kiln'),
    (106, 218, 24, 5, 22, 'fold'),
    (328, 349, 20, 5, 18, 'robe'),
    (496, 413, 6, 6, 2, 'gold'),
    (380, 378, 2, 3, 1, 'ink'),
    (240, 376, 4, 7, 7, 'gold'),
    (498, 0, 3, 5, 4, 'kiln'),
    (496, 421, 7, 1, 1, 'gold'),
    (198, 218, 1, 3, 2, 'gold'),
    (438, 382, 4, 7, 7, 'gold'),
    (498, 9, 3, 5, 4, 'kiln'),
    (438, 402, 7, 1, 1, 'gold'),
    (488, 116, 1, 3, 2, 'gold'),
    (500, 195, 4, 1, 2, 'gold'),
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
    if material == "ink_hollow" and side == "front":
        draw.rectangle((1, 1, w - 2, h - 2), "#342827")
        draw.rectangle((2, 2, w - 3, h - 3), "#100f14")
        draw.rectangle((3, 3, w - 4, h - 5), "#08090d")
    if material == "paper_lamp":
        lit.rectangle((1, 1, w - 2, h - 2), "#d37932")
        lit.rectangle((2, 2, w - 3, h - 3), "#ffbf56")
        lit.rectangle((4, 3, w - 5, h - 4), "#ffe497")
        for y in (3, h - 4):
            lit.line((0, y, w, y), "#87451f")
    if material == "paper_script" and side in ("top", "front"):
        for y in range(3, h - 1, 4):
            for x in range(2, w - 2, 3):
                if rng.random() < .8:
                    draw.line((x, y - 1, x + rng.randrange(3), y + 1), "#473029")
                    draw.point((x + 1, y), "#563729")
        if w > 10:
            draw.line((4, 0, 4, h), "#a84e2e")
            draw.rectangle((w - 9, h - 6, w - 5, h - 2), "#8e3821")
    if material == "clay_mask" and side == "front":
        # Off-register impressions under the new ink.
        for x, y in [(1, 5), (12, 4), (4, 10), (15, 10)]:
            draw.line((x, y, x + 4, y), "#754334")
            draw.line((x + 1, y + 1, x + 3, y + 1), "#b77853")
            draw.point((x + 2, y), "#56312a")
        draw.line((2, 15, 9, 16), "#683c30")
        draw.line((3, 16, 7, 17), "#c18257")
        for x in [2, 12]:
            draw.rectangle((x, 6, x + 5, 9), "#65372b")
            draw.rectangle((x, 7, x + 5, 8), "#1c1919")
            draw.line((x + 4, 9, x + 4, 13), "#472925")
            lit.rectangle((x + 2, 7, x + 3, 8), "#ffd47e")
        draw.line((5, 18, 14, 18), "#231c1b")
        draw.line((10, 18, 10, 20), "#32211e")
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
skin.save(out / "amanuensis.png")
glow.save(out / "amanuensis_glow.png")
