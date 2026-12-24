"""Draw the porcelain, gold repairs and emissive inlay of the Hound."""
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, width, height, depth and finish in model order
BOXES = [
    (0, 0, 6, 5, 13, 'china'),  # body
    (38, 0, 7, 8, 8, 'plate'),  # body
    (68, 0, 7, 6, 6, 'china'),  # body
    (94, 0, 5, 7, 6, 'hair'),  # collar
    (0, 18, 8, 2, 8, 'gold'),  # collar
    (32, 18, 8, 2, 7, 'hair'),  # collar
    (62, 18, 3, 3, 1, 'gold'),  # seal
    (70, 18, 1, 1, 1, 'fire'),  # seal
    (74, 18, 6, 5, 6, 'plate'),  # head
    (98, 18, 4, 3, 6, 'china'),  # head
    (118, 18, 3, 2, 2, 'ink'),  # head
    (0, 29, 3, 1, 7, 'ink'),  # jaw
    (20, 29, 3, 1, 6, 'china'),  # jaw
    (38, 29, 3, 5, 2, 'hair'),  # rightEar
    (48, 29, 2, 2, 2, 'gold'),  # rightEar
    (56, 29, 2, 2, 1, 'eye'),  # rightBrow
    (62, 29, 3, 1, 2, 'china'),  # rightBrow
    (72, 29, 1, 2, 1, 'gold'),  # rightFang
    (76, 29, 3, 7, 4, 'plate'),  # rightShoulder
    (90, 29, 2, 5, 2, 'china'),  # rightWrist
    (98, 29, 3, 1, 3, 'gold'),  # rightWrist
    (110, 29, 3, 2, 4, 'ink'),  # rightWrist
    (0, 40, 4, 7, 5, 'plate'),  # rightHip
    (18, 40, 3, 5, 3, 'china'),  # rightHock
    (30, 40, 2, 2, 2, 'gold'),  # rightPaw
    (38, 40, 3, 2, 4, 'ink'),  # rightPaw
    (52, 40, 3, 5, 2, 'hair'),  # leftEar
    (62, 40, 2, 2, 2, 'gold'),  # leftEar
    (70, 40, 2, 2, 1, 'eye'),  # leftBrow
    (76, 40, 3, 1, 2, 'china'),  # leftBrow
    (86, 40, 1, 2, 1, 'gold'),  # leftFang
    (90, 40, 3, 7, 4, 'plate'),  # leftShoulder
    (104, 40, 2, 5, 2, 'china'),  # leftWrist
    (112, 40, 3, 1, 3, 'gold'),  # leftWrist
    (0, 52, 3, 2, 4, 'ink'),  # leftWrist
    (14, 52, 4, 7, 5, 'plate'),  # leftHip
    (32, 52, 3, 5, 3, 'china'),  # leftHock
    (44, 52, 2, 2, 2, 'gold'),  # leftPaw
    (52, 52, 3, 2, 4, 'ink'),  # leftPaw
    (66, 52, 3, 3, 6, 'china'),  # tail
    (84, 52, 2, 2, 6, 'plate'),  # tip
    (100, 52, 1, 1, 3, 'gold'),  # tip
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

out = Path("src/main/resources/assets/darktorch/textures/entity/tiferet/hound.png")

skin.save(out)
glow.save(out.with_name(out.stem + "_glow.png"))
