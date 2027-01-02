"""Paint the three pitch skins from the model UV islands. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/pitch")
# u, v, material, width, height, depth. Matching pieces reuse an island.

ATLAS = {
    "pitch_back": [
        (0, 0, 'rift', 25, 16, 15),
        (80, 0, 'rift', 11, 15, 16),
        (134, 0, 'tar', 29, 13, 16),
        (0, 31, 'tar', 8, 15, 13),
        (42, 31, 'rift', 20, 10, 16),
        (114, 31, 'tar', 14, 13, 13),
        (168, 31, 'tar', 13, 11, 12),
        (0, 59, 'iron', 17, 5, 15),
        (64, 59, 'rift', 16, 10, 10),
        (116, 59, 'tar', 9, 4, 12),
        (158, 59, 'flow', 3, 14, 2),
        (168, 59, 'flow', 12, 12, 4),
        (200, 59, 'flow', 2, 13, 2),
        (208, 59, 'flow', 5, 13, 2),
        (222, 59, 'flow', 3, 12, 2),
        (0, 79, 'tar', 11, 3, 11),
        (44, 79, 'gold', 2, 3, 11),
        (70, 79, 'rift', 9, 8, 4),
        (96, 79, 'flow', 3, 10, 2),
        (106, 79, 'iron', 2, 9, 2),
        (114, 79, 'flow', 5, 9, 2),
        (128, 79, 'flow', 3, 9, 2),
        (138, 79, 'flow', 3, 8, 2),
        (148, 79, 'flow', 1, 7, 2),
        (154, 79, 'iron', 4, 6, 2),
        (166, 79, 'gold', 3, 6, 2),
        (176, 79, 'flow', 1, 6, 2),
        (182, 79, 'gold', 2, 4, 3),
        (192, 79, 'gold', 2, 5, 2),
        (200, 79, 'stud', 4, 2, 4),
        (216, 79, 'flow', 1, 4, 1),
        (220, 79, 'flow', 3, 4, 1),
        (0, 93, 'gold', 15, 3, 2),
        (34, 93, 'gold', 2, 3, 2),
        (42, 93, 'stud', 2, 2, 2),
        (50, 93, 'stud', 2, 2, 1),
        (56, 93, 'stud', 1, 2, 1),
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
