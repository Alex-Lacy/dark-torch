"""Draw the porcelain, gold repairs and emissive inlay of the Hunter."""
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
    (50, 11, 7, 11, 5, 'china'),  # body
    (74, 11, 9, 5, 6, 'plate'),  # body
    (0, 27, 8, 2, 6, 'ink'),  # body
    (28, 27, 3, 3, 1, 'gold'),  # body
    (36, 27, 10, 10, 2, 'hair'),  # mantle
    (60, 27, 6, 6, 2, 'hair'),  # mantle
    (76, 27, 4, 12, 4, 'ink'),  # quiver
    (92, 27, 5, 2, 5, 'gold'),  # quiver
    (112, 27, 1, 7, 1, 'gold'),  # bolt0
    (116, 27, 2, 3, 1, 'china'),  # bolt0
    (122, 27, 1, 8, 1, 'gold'),  # bolt1
    (0, 43, 2, 3, 1, 'china'),  # bolt1
    (6, 43, 6, 6, 6, 'plate'),  # head
    (30, 43, 7, 2, 1, 'eye'),  # head
    (46, 43, 2, 3, 2, 'gold'),  # head
    (54, 43, 8, 3, 7, 'hair'),  # head
    (84, 43, 5, 4, 2, 'hair'),  # head
    (98, 43, 3, 4, 2, 'hair'),  # beard
    (108, 43, 2, 2, 2, 'gold'),  # beard
    (0, 55, 3, 8, 5, 'hair'),  # rightLock
    (16, 55, 3, 5, 3, 'hair'),  # rightTuft
    (28, 55, 2, 2, 1, 'gold'),  # rightTuft
    (34, 55, 4, 6, 7, 'hair'),  # rightRuff
    (56, 55, 3, 8, 5, 'hair'),  # leftLock
    (72, 55, 3, 5, 3, 'hair'),  # leftTuft
    (84, 55, 2, 2, 1, 'gold'),  # leftTuft
    (90, 55, 4, 6, 7, 'hair'),  # leftRuff
    (112, 55, 4, 7, 4, 'china'),  # leftArm
    (0, 68, 3, 9, 3, 'ink'),  # leftArm
    (12, 68, 4, 5, 4, 'plate'),  # leftArm
    (28, 68, 3, 4, 3, 'gold'),  # leftArm
    (40, 68, 2, 6, 2, 'ink'),  # bow
    (48, 68, 3, 7, 3, 'plate'),  # lowerLimb
    (60, 68, 2, 6, 1, 'gold'),  # lowerLimb
    (66, 68, 2, 7, 2, 'china'),  # lowerHook
    (74, 68, 3, 2, 3, 'gold'),  # lowerHook
    (86, 68, 1, 3, 1, 'fire'),  # lowerSpur
    (90, 68, 3, 7, 3, 'plate'),  # upperLimb
    (102, 68, 2, 6, 1, 'gold'),  # upperLimb
    (108, 68, 2, 7, 2, 'china'),  # upperHook
    (116, 68, 3, 2, 3, 'gold'),  # upperHook
    (0, 80, 1, 3, 1, 'fire'),  # upperSpur
    (4, 80, 1, 14, 1, 'gold'),  # string
    (8, 80, 1, 14, 1, 'gold'),  # lowerString
    (12, 80, 4, 6, 4, 'china'),  # rightArm
    (28, 80, 5, 4, 5, 'hair'),  # rightArm
    (48, 80, 3, 9, 3, 'ink'),  # rightElbow
    (60, 80, 4, 5, 4, 'plate'),  # rightElbow
    (76, 80, 3, 3, 3, 'gold'),  # rightElbow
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

out = Path("src/main/resources/assets/darktorch/textures/entity/tiferet/hunter.png")

skin.save(out)
glow.save(out.with_name(out.stem + "_glow.png"))
