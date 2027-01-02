"""Paint the three pitch skins from the model UV islands. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/pitch")
# u, v, material, width, height, depth. Matching pieces reuse an island.

ATLAS = {
    "pitch_back": [
        (0, 0, 'tar', 18, 26, 10),
        (56, 0, 'flow', 9, 18, 9),
        (92, 0, 'tar', 23, 15, 11),
        (160, 0, 'flow', 20, 13, 11),
        (0, 36, 'tar', 10, 13, 10),
        (40, 36, 'tar', 8, 14, 9),
        (74, 36, 'rift', 9, 11, 11),
        (114, 36, 'tar', 7, 15, 7),
        (142, 36, 'flow', 11, 10, 10),
        (184, 36, 'flow', 3, 18, 2),
        (194, 36, 'tar', 12, 11, 9),
        (236, 36, 'flow', 4, 17, 2),
        (0, 59, 'tar', 15, 8, 10),
        (50, 59, 'flow', 3, 15, 2),
        (60, 59, 'flow', 2, 15, 2),
        (68, 59, 'iron', 13, 4, 11),
        (116, 59, 'flow', 4, 13, 2),
        (128, 59, 'flow', 5, 13, 2),
        (142, 59, 'rift', 14, 8, 7),
        (184, 59, 'flow', 3, 13, 2),
        (194, 59, 'tar', 9, 11, 3),
        (218, 59, 'flow', 3, 12, 2),
        (228, 59, 'flow', 5, 11, 2),
        (0, 77, 'gold', 2, 3, 9),
        (22, 77, 'iron', 2, 9, 2),
        (30, 77, 'tar', 10, 3, 7),
        (64, 77, 'bone', 10, 6, 3),
        (90, 77, 'flow', 7, 7, 2),
        (108, 77, 'flow', 1, 7, 2),
        (114, 77, 'iron', 4, 6, 2),
        (126, 77, 'tar', 6, 6, 2),
        (142, 77, 'bone', 2, 5, 3),
        (152, 77, 'flow', 1, 6, 2),
        (158, 77, 'bone', 3, 3, 4),
        (172, 77, 'bone', 2, 3, 4),
        (184, 77, 'flow', 1, 6, 1),
        (188, 77, 'flow', 3, 6, 1),
        (196, 77, 'flow', 2, 6, 1),
        (202, 77, 'gold', 2, 4, 3),
        (212, 77, 'gold', 2, 5, 2),
        (220, 77, 'gold', 3, 5, 2),
        (230, 77, 'stud', 4, 2, 4),
        (0, 89, 'bone', 9, 3, 3),
        (24, 89, 'tar', 11, 2, 3),
        (52, 89, 'bone', 4, 3, 2),
        (64, 89, 'tar', 7, 2, 3),
        (84, 89, 'gold', 13, 3, 2),
        (114, 89, 'gold', 2, 3, 2),
        (122, 89, 'stud', 1, 2, 2),
        (128, 89, 'hollow', 4, 3, 1),
        (138, 89, 'gold', 12, 2, 2),
        (166, 89, 'stud', 2, 2, 1),
        (172, 89, 'stud', 1, 2, 1),
    ],
    "pitch_serpent_head": [
        (0, 0, 'scale', 9, 6, 8),
        (34, 0, 'muzzle', 8, 5, 7),
        (64, 0, 'iron', 10, 9, 3),
        (90, 0, 'muzzle', 8, 2, 10),
        (126, 0, 'gum', 6, 1, 9),
        (156, 0, 'scale', 5, 2, 8),
        (182, 0, 'scale', 6, 2, 7),
        (208, 0, 'gum', 7, 1, 8),
        (238, 0, 'tar', 2, 4, 5),
        (0, 14, 'scale', 2, 2, 5),
        (14, 14, 'tongue', 2, 1, 6),
        (30, 14, 'eye', 1, 2, 3),
        (38, 14, 'stud', 1, 2, 2),
        (44, 14, 'tooth', 1, 3, 1),
        (48, 14, 'flow', 1, 3, 1),
        (52, 14, 'tooth', 1, 2, 1),
        (56, 14, 'tongue', 1, 1, 2),
    ],
    "pitch_serpent_neck": [
        (0, 0, 'scale', 7, 7, 8),
        (30, 0, 'rift', 8, 7, 4),
        (54, 0, 'belly', 6, 1, 6),
        (78, 0, 'scale', 5, 2, 3),
    ],
}


PALETTES = {
    "pitch": "090b0d 101415 181d1e 22292a 374241 59635d",
    "iron": "181617 302c28 4a4238 665d4e 8e8168 bbb299",
    "gold": "2b1810 55311d 875226 b67832 dea34e f6d184",
    "scale": "0d1010 171c1b 252e2c 354039 49554a 757963",
    "belly": "201b16 382c23 594233 785c43 917050 c59866",
    "gum": "1e0908 370e0a 581813 72251c a73a24 cc6744",
    "tooth": "382113 68452c 916a47 b49267 dbbd88 f5daa5",
}
PALETTES = {k: [bytes.fromhex(c) for c in v.split()] for k, v in PALETTES.items()}


def face(skin, glow, rng, u, v, w, h, mat, side):
    key = {"stud": "iron", "eye": "scale", "muzzle": "scale", "tongue": "gum"}.get(mat, mat)
    palette = PALETTES.get(key, PALETTES["pitch"])
    metal = key in ("gold", "iron")
    columns = [rng.choice([-1, 0, 0, 0, 1]) for _ in range(w)]
    for y in range(h):
        for x in range(w):
            level = 2 + columns[x] + rng.choice([-1, 0, 0, 0, 0, 1])
            if metal:
                level += (2 if not y else -1 if y == h - 1 else 0)
                if y == 2 and x % 4 == 1:
                    level = 1
            elif key == "scale":
                if (x + y // 2 * 2) % 4 == 0 and y % 2:
                    level -= 2
                if y == h - 1:
                    level += 1
            elif mat == "tooth":
                level = y + 3
            elif mat == "tongue":
                level = 4
            elif side < 2:
                level = 2 + (y % 4 == 1) + rng.choice([-1, 0, 0, 1])
            elif y < 2 or (columns[x] == 1 and rng.random() < .45):
                level += 1
            if mat == 'flow' and side >= 2:
                level = (4 if x == 0 else 1 if x == w-1 else 2) + rng.choice([-1, 0, 0, 1])
            if mat == "muzzle" and side == 3 and h == 5 and y == 1 and x in (1, w - 2):
                level = 0
            if mat == "bone":
                level = (5 if y == 0 else 3 if y < h-1 else 1) - (x == 0)
            if mat == "hollow":
                skin[u+x, v+y] = (2, 3, 3)
                continue
            skin[u+x, v+y] = tuple(palette[max(0, min(5, level))])
    if mat == "eye" and side in (2, 4):
        skin[u+1, v+1] = glow[u+1, v+1] = (255, 173, 72)
    if mat == "rift" and side != 1:
        # A stepped fissure with a bank of cooling clinker.
        x = rng.randrange(1, w-1)
        for y in range(rng.randint(max(2, h//2), h)):
            x = max(1, min(w-2, x + rng.choice([-1, 0, 0, 1])))
            skin[u+x-1, v+y] = (70, 22, 13)
            color = rng.choice([(119, 23, 10), (169, 36, 11), (212, 53, 14)])
            skin[u+x, v+y] = glow[u+x, v+y] = color


def paint(name, islands):
    skin = Image.new("RGBA", (256, 256))
    glow = Image.new("RGBA", skin.size)
    rng = Random(name)
    for u, v, mat, w, h, d in islands:
        faces = [(u+d, v, w, d), (u+d+w, v, w, d), (u, v+d, d, h),
                 (u+d, v+d, w, h), (u+d+w, v+d, d, h), (u+d*2+w, v+d, w, h)]
        for i, rect in enumerate(faces):
            face(skin.load(), glow.load(), rng, *rect, mat, i)
    skin.save(OUT / (name + ".png"))
    glow.save(OUT / (name + "_glow.png"))


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for name, islands in ATLAS.items():
        paint(name, islands)
