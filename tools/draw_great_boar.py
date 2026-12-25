"""Paint the Great Boar's box UVs and its ember eyes."""
from pathlib import Path
from random import Random

from PIL import Image

# UV origin, dimensions, material
BOXES = [
    (0, 0, 18, 17, 19, "coat"),  # body
    (74, 0, 14, 13, 17, "coat"),  # rump
    (136, 0, 14, 7, 17, "ruff"),  # withers
    (198, 0, 8, 6, 15, "mane"),  # crest
    (0, 36, 5, 4, 13, "mane"),  # hackles
    (36, 36, 6, 4, 3, "mane"),  # ridge0
    (54, 36, 5, 4, 3, "mane"),  # ridge1
    (70, 36, 4, 4, 3, "mane"),  # ridge2
    (84, 36, 3, 4, 3, "mane"),  # ridge3
    (96, 36, 2, 9, 2, "tail"),  # tail
    (104, 36, 3, 4, 3, "mane"),  # switchHair
    (116, 36, 14, 13, 12, "face"),  # head
    (168, 36, 10, 9, 10, "mask"),  # bridge
    (208, 36, 8, 7, 6, "mask"),  # muzzle
    (0, 61, 9, 6, 2, "nose"),  # nose
    (22, 61, 9, 3, 13, "jaw"),  # jaw
    (66, 61, 5, 8, 2, "ear"),  # leftEar
    (80, 61, 5, 3, 5, "ruff"),  # leftBrow
    (100, 61, 4, 8, 8, "ruff"),  # leftCheek
    (124, 61, 6, 3, 4, "root"),  # leftRoot
    (144, 61, 3, 6, 3, "ivory"),  # leftFang
    (156, 61, 2, 8, 2, "point"),  # leftPoint
    (164, 61, 6, 11, 8, "limb"),  # leftFore
    (192, 61, 4, 6, 4, "shin"),  # leftForeShin
    (208, 61, 5, 3, 6, "hoof"),  # leftForeHoof
    (0, 80, 6, 11, 8, "limb"),  # leftHind
    (28, 80, 4, 6, 4, "shin"),  # leftHindShin
    (44, 80, 5, 3, 6, "hoof"),  # leftHindHoof
    (66, 80, 5, 8, 2, "ear"),  # rightEar
    (80, 80, 5, 3, 5, "ruff"),  # rightBrow
    (100, 80, 4, 8, 8, "ruff"),  # rightCheek
    (124, 80, 6, 3, 4, "root"),  # rightRoot
    (144, 80, 3, 6, 3, "ivory"),  # rightFang
    (156, 80, 2, 5, 2, "point"),  # rightPoint
    (164, 80, 6, 11, 8, "limb"),  # rightFore
    (192, 80, 4, 6, 4, "shin"),  # rightForeShin
    (208, 80, 5, 3, 6, "hoof"),  # rightForeHoof
    (0, 99, 6, 11, 8, "limb"),  # rightHind
    (28, 99, 4, 6, 4, "shin"),  # rightHindShin
    (44, 99, 5, 3, 6, "hoof"),  # rightHindHoof
    (66, 99, 2, 11, 2, "wood"),  # lance
    (74, 99, 3, 2, 3, "band"),  # lanceBand
    (86, 99, 2, 7, 2, "wood"),  # shard
    (94, 99, 3, 2, 3, "band"),  # shardBand
    (106, 99, 1, 2, 13, "vine"),  # vine
    (134, 99, 1, 5, 1, "stem"),  # thorn
    (138, 99, 1, 9, 1, "stem"),  # twig
    (142, 99, 1, 5, 1, "stem"),  # fork
    (146, 99, 1, 2, 14, "vine"),  # briar
]

PALETTES = {
    "fur": "211e1b 322c26 433a30 51473a 615646 756a54 897e65 a49a7b",
    "bone": "57402c 886443 a78356 b89b6b cab284 dac599 e7d6ae f2e5c3",
    "moss": "252416 37371e 48492b 60613a 78784a 999058 b2a468 c5b782",
    "hide": "160f0d 241917 352420 47312a 593e33 704d3c 835b46 a57753",
}
LEVELS = {
    "coat": 4, "ruff": 4, "mane": 5, "tail": 3, "face": 3,
    "mask": 4, "nose": 3, "jaw": 2, "ear": 3, "root": 2,
    "ivory": 4, "point": 5, "limb": 3, "shin": 2, "hoof": 1,
    "wood": 2, "band": 4, "vine": 3, "stem": 5,
}
rng = Random(80)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)


def paint(u, v, w, h, face, kind):
    palette = "fur"
    if kind in ("ivory", "point", "root", "wood", "band"):
        palette = "bone"
    elif kind in ("vine", "stem"):
        palette = "moss"
    elif kind in ("nose", "ear", "jaw"):
        palette = "hide"
    colors = PALETTES[palette].split()
    for x in range(w):
        streak = rng.choice([-1, 0, 0, 0, 1])
        for y in range(h):
            if y % 3 == 0 and kind != "wood":
                streak = rng.choice([-1, 0, 0, 0, 1])
            level = LEVELS[kind] + streak + rng.choice([0, 0, 0, 0, 1, -1])
            if face == "bottom":
                level -= 2
            elif face != "top":
                level += 1 - int(3 * y / h)
            if kind == "hoof" and (y == h - 1 or (face == "front" and x == 2)):
                level = 0
            if kind == "nose" and face == "front":
                if x in (1, 2, 6, 7) and y in (2, 3, 4):
                    level = 0
                elif y == 1:
                    level = 5
            if kind == "ear" and face == "front" and 0 < x < w - 1 and y > 0:
                level = 1 + y // 2
            if kind == "ivory" and y == h - 2:
                level -= 2
            if kind == "band":
                level = 2 if y else 5
            color = colors[max(0, min(7, level))]
            if kind == "coat" and face in ("east", "west") and y < 7:
                if (x + y // 2) % 7 in (1, 2) and rng.random() < .7:
                    color = PALETTES["moss"].split()[rng.randrange(2, 5)]
            if kind == "face" and face == "front":
                edge = min(x, w - 1 - x)
                if edge < 2 and 3 <= y <= 6:
                    color = "1a1411"
                    if y == 5:
                        color = "ffda80" if edge else "cd6727"
                        glow.putpixel((u + x, v + y), bytes_rgb(color))
            skin.putpixel((u + x, v + y), bytes_rgb(color))


def bytes_rgb(color):
    return tuple(bytes.fromhex(color))


for u, v, w, h, d, kind in BOXES:
    paint(u + d, v, w, d, "top", kind)
    paint(u + d + w, v, w, d, "bottom", kind)
    paint(u, v + d, d, h, "west", kind)
    paint(u + d, v + d, w, h, "front", kind)
    paint(u + d + w, v + d, d, h, "east", kind)
    paint(u + 2 * d + w, v + d, w, h, "back", kind)

out = Path("src/main/resources/assets/darktorch/textures/entity/netzach")
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "great_boar.png")
glow.save(out / "great_boar_glow.png")
