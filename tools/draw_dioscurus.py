"""Draw the porcelain, gold repairs and emissive inlay of the Dioscurus."""
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, width, height, depth and finish in model order
BOXES = [
    (0, 0, 4, 7, 4, 'ink'),  # rightHip
    (16, 0, 5, 5, 5, 'plate'),  # rightHip
    (36, 0, 4, 7, 4, 'china'),  # rightKnee
    (52, 0, 4, 3, 2, 'gold'),  # rightKnee
    (64, 0, 5, 2, 6, 'ink'),  # rightKnee
    (86, 0, 4, 7, 4, 'ink'),  # leftHip
    (102, 0, 5, 5, 5, 'plate'),  # leftHip
    (0, 11, 4, 7, 4, 'china'),  # leftKnee
    (16, 11, 4, 3, 2, 'gold'),  # leftKnee
    (28, 11, 5, 2, 6, 'ink'),  # leftKnee
    (50, 11, 8, 10, 5, 'ink'),  # body
    (76, 11, 10, 7, 6, 'plate'),  # body
    (0, 26, 9, 2, 6, 'gold'),  # body
    (30, 26, 6, 6, 2, 'china'),  # body
    (46, 26, 4, 4, 2, 'gold'),  # sun
    (58, 26, 2, 2, 1, 'fire'),  # sun
    (64, 26, 8, 15, 1, 'ink'),  # mantle
    (82, 26, 2, 17, 1, 'gold'),  # mantle
    (88, 26, 6, 6, 6, 'plate'),  # head
    (0, 44, 7, 5, 2, 'mask'),  # head
    (18, 44, 1, 6, 1, 'gold'),  # head
    (22, 44, 2, 6, 3, 'gold'),  # rightWing
    (32, 44, 1, 5, 5, 'china'),  # rightWing
    (44, 44, 3, 6, 3, 'ink'),  # rightArm
    (56, 44, 5, 4, 7, 'plate'),  # rightArm
    (80, 44, 4, 2, 6, 'gold'),  # rightArm
    (100, 44, 4, 5, 4, 'plate'),  # rightElbow
    (116, 44, 3, 3, 3, 'ink'),  # rightElbow
    (0, 55, 2, 6, 3, 'gold'),  # leftWing
    (10, 55, 1, 5, 5, 'china'),  # leftWing
    (22, 55, 3, 6, 3, 'ink'),  # leftArm
    (34, 55, 5, 4, 7, 'plate'),  # leftArm
    (58, 55, 4, 2, 6, 'gold'),  # leftArm
    (78, 55, 4, 5, 4, 'plate'),  # leftElbow
    (94, 55, 3, 3, 3, 'ink'),  # leftElbow
    (106, 55, 1, 1, 7, 'gold'),  # sword
    (0, 66, 7, 2, 1, 'gold'),  # sword
    (16, 66, 3, 1, 16, 'china'),  # sword
    (54, 66, 1, 1, 16, 'fire'),  # sword
    (88, 66, 2, 2, 2, 'gold'),  # sword
    (96, 66, 7, 12, 2, 'plate'),  # shield
    (114, 66, 5, 3, 2, 'gold'),  # shield
    (0, 83, 3, 3, 2, 'china'),  # shield
    (10, 83, 1, 14, 1, 'gold'),  # shield
    (14, 83, 4, 4, 2, 'gold'),  # boss
    (26, 83, 2, 2, 1, 'fire'),  # boss
    (32, 83, 2, 10, 2, 'plate'),  # pinion0
    (40, 83, 2, 9, 2, 'plate'),  # pinion1
    (48, 83, 2, 8, 2, 'plate'),  # pinion2
]

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(17)
palettes = {
    "china": ("948779", "c4bcad", "e4dfd1", "fff9eb"),
    "ink": ("241d20", "403334", "64504a", "886e59"),
    "gold": ("723914", "ba701b", "efa82a", "ffdf75"),
    "hair": ("421f1b", "733520", "ad5426", "da8133"),
}


def face(u, v, w, h, material, top=False):
    seam = rng.randrange(w)
    for y in range(h):
        seam = max(0, min(w - 1, seam + rng.choice([-1, 0, 0, 1])))
        for x in range(w):
            shade = 3 if top or y == 0 else 1 if y == h - 1 else 2
            if rng.random() < .22:
                shade -= 1
            base = material
            lit = material == "fire"
            if material in ("plate", "mask", "eye", "fire"):
                base = "china"
            if material == "plate" and y == h - 1:
                base, shade = "gold", 2
            if material in ("plate", "china") and min(w, h) >= 4:
                if x == seam or (y == h // 2 and 0 < x - seam <= w // 3):
                    base, shade, lit = "gold", 1, (x + y) % 4 != 0
            if material == "mask":
                if y == 1 or (y > 1 and x % 2):
                    base, shade = "ink", 0
                lit = y == 1 and x in (1, w - 2)
            if material == "eye":
                base, shade, lit = "ink", 0, y == 0
            if material == "hair":
                shade = max(0, min(3, 2 - y * 2 // h + (x + u) % 3 - 1))
            color = palettes[base][shade]
            if lit:
                color = "ffbd21" if (x + y) % 3 else "fff29a"
                glow.putpixel((u + x, v + y), tuple(bytes.fromhex(color)) + (255,))
            skin.putpixel((u + x, v + y), tuple(bytes.fromhex(color)) + (255,))


for u, v, w, h, d, finish in BOXES:
    face(u + d, v, w, d, finish, True)
    face(u + d + w, v, w, d, finish)
    for width in (d, w, d, w):
        face(u, v + d, width, h, finish)
        u += width

out = Path("src/main/resources/assets/darktorch/textures/entity/tiferet/dioscurus.png")

skin.save(out)
glow.save(out.with_name(out.stem + "_glow.png"))

# The twin that can't be hurt: the same carving in flat grey stone, gold and all.
stone = Image.new("RGBA", skin.size)
for y in range(skin.height):
    for x in range(skin.width):
        r, g, b, a = skin.getpixel((x, y))
        if a:
            v = round(52 + (r * 3 + g * 5 + b) / 9 * .34)
            stone.putpixel((x, y), (v, v - 1, v - 3, 255))
stone.save(out.with_name(out.stem + "_stone.png"))
