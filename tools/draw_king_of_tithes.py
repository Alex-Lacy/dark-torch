"""Paint the King's box UVs. Matching pieces on both sides use the same net."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

DEST = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
# Material, atlas corner, width, height, depth
NETS = [
    ('shaft', 0, 0, 3, 50, 3),
    ('fold', 12, 0, 13, 23, 13),
    ('robe', 64, 0, 24, 20, 14),
    ('stole', 140, 0, 10, 26, 2),
    ('face', 164, 0, 16, 14, 14),
    ('sleeve', 0, 53, 10, 16, 11),
    ('hair', 224, 0, 3, 14, 12),
    ('skirt', 42, 53, 12, 14, 12),
    ('mantle', 90, 53, 30, 6, 17),
    ('diadem', 0, 80, 20, 5, 18),
    ('boot', 184, 53, 10, 8, 15),
    ('pauldron', 76, 80, 13, 7, 14),
    ('cuff', 130, 80, 12, 9, 12),
    ('cuff', 178, 80, 9, 12, 9),
    ('belt', 0, 103, 26, 4, 16),
    ('cloud', 214, 80, 11, 9, 10),
    ('cloud', 84, 103, 8, 8, 10),
    ('hair', 120, 103, 18, 13, 4),
    ('cloud', 164, 103, 12, 8, 7),
    ('cloud', 202, 103, 8, 6, 9),
    ('hand', 0, 123, 7, 8, 7),
    ('pectoral', 28, 123, 13, 12, 2),
    ('hand', 58, 123, 7, 7, 7),
    ('cloud', 86, 123, 10, 7, 7),
    ('stole', 234, 53, 6, 12, 2),
    ('rain', 250, 53, 1, 13, 1),
    ('beard', 120, 123, 12, 9, 4),
    ('cloud', 152, 123, 7, 7, 6),
    ('rain', 236, 103, 1, 12, 1),
    ('cloud', 178, 123, 8, 5, 7),
    ('rain', 240, 103, 1, 11, 1),
    ('gold', 208, 123, 5, 8, 3),
    ('gold', 224, 123, 4, 7, 4),
    ('cloud', 0, 138, 5, 6, 5),
    ('cloud', 20, 138, 6, 5, 6),
    ('rain', 244, 103, 1, 10, 1),
    ('gem', 240, 123, 4, 7, 4),
    ('gold', 44, 138, 3, 6, 4),
    ('rain', 248, 103, 1, 9, 1),
    ('gold', 58, 138, 5, 5, 5),
    ('earring', 78, 138, 2, 7, 2),
    ('rain', 252, 103, 1, 8, 1),
    ('bolt', 86, 138, 4, 5, 4),
    ('beard', 102, 138, 8, 5, 3),
    ('thumb', 124, 138, 2, 4, 4),
    ('gold', 136, 138, 5, 3, 5),
    ('gem', 156, 138, 3, 4, 3),
    ('bolt', 168, 138, 2, 5, 2),
    ('nose', 176, 138, 2, 4, 2),
    ('gem', 184, 138, 3, 4, 2),
    ('thumb', 194, 138, 3, 4, 2),
    ('gold', 204, 138, 2, 3, 2),
    ('bolt', 212, 138, 1, 4, 1),
    ('bolt', 216, 138, 5, 2, 2),
    ('bolt', 230, 138, 4, 2, 2),
    ('drop', 242, 138, 1, 2, 1),
    ('drop', 246, 138, 1, 1, 1),
]

SEA = "091625 102338 17344d 204565 2c5c7d 417a99 609db3 94c8d2"
FOG = "1d3248 324e67 466784 62849b 82a1b1 a4bdc6 c4d7da e1edeb"
GOLD = "45352b 775339 9e7341 c69958 e3bc71 f5d995 ffe9b1 fff7d9"
ICE = "12354b 20506a 277e9b 3eb7c9 73e5ea a0f7f8 dbffff ffffff"
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(101)


def paint(k, side, x, y, w, h):
    edge = min(x, w - 1 - x)
    rim = min(edge, y, h - 1 - y)
    noise = rng.choice([-1, 0, 0, 0, 1])
    top = side == "up"
    lit = False
    palette = SEA
    value = 2 + (edge % 5 in (1, 2)) + (y < h // 3)
    if k in ("gold", "earring", "belt", "diadem"):
        palette = GOLD
        value = 3 + 2 * (y == 0 or edge == 1) - 2 * (y == h - 1)
        if k in ("belt", "diadem") and y in (1, 2):
            if x % 5 in (2, 3):
                palette, value = ICE, 4 - y
            else:
                value = 2
    elif k in ("drop", "bolt", "gem", "rain"):
        palette = ICE
        value = {"drop": 4, "bolt": 6, "gem": 3, "rain": 2}[k] + (edge > 0)
        lit = k == "bolt" or (k in ("gem", "drop") and value + noise >= 4)
        if k == "rain":
            value += (y + h) % 5 == 0
            if y in (h - 3, h - 4):
                return None
    elif k in ("face", "nose", "hand", "thumb"):
        palette, value = FOG, 2 + (y < h // 2)
        if k == "face" and side == "front":
            value = 1 if y < 8 else 2
            if 2 <= edge <= 5:
                if y == 5 + (edge > 4):
                    value = 6
                elif y == 7:
                    palette, value, lit = ICE, 7, True
                elif y in (6, 8):
                    value = 0
                elif edge == 3 and y in (9, 10):
                    palette, value = ICE, 3
        elif k == "hand" and x % 2 and y > h // 2:
            value -= 1
    elif k in ("hair", "beard"):
        palette = FOG
        value = 3 + (edge % 3) + (y % 4 == 1) - (y % 4 == 3)
        if k == "beard" and h == 9 and y == 2 and edge >= 4:
            value = 0
    elif k == "cloud":
        palette = FOG
        value = 5 - (4 * y // h) - (edge == 0) + (x // 2 % 3 == 1)
    elif k == "pectoral":
        palette, value = GOLD, 5 if rim == 0 else 1
        if 2 <= x <= 9 and 1 <= y <= 11 and x % 3 and y % 3 != 0:
            palette, value = ICE, 4 - y % 3 + x % 3
    elif k in ("mantle", "pauldron", "cuff", "stole", "boot"):
        value = 2 + (x // 2 % 3) + (y < h // 2)
        if y in (h - 1, h - 2, 0) or (k == "stole" and edge < 2):
            palette, value = GOLD, 2 if y == h - 1 else 5
        elif (k == "stole" and abs(edge - 5) == abs(y % 8 - 4)) or (y == 2 and x % 4 == 1):
            palette, value = ICE, 4
    elif k == "shaft":
        value = 1 + (x == 1) * 3
        if y % 8 == 1:
            palette, value = GOLD, 4
    elif k == "fold":
        value += (y // 5) - 1
    if top:
        value += 1
    color = palette.split()[max(0, min(7, value + noise))]
    return ImageColor.getrgb("#" + color), lit


for kind, u, v, width, height, depth in NETS:
    for face, dx, dy, fw, fh in [
        ("up", depth, 0, width, depth),
        ("down", depth + width, 0, width, depth),
        ("east", 0, depth, depth, height),
        ("front", depth, depth, width, height),
        ("west", depth + width, depth, depth, height),
        ("back", 2 * depth + width, depth, width, height),
    ]:
        for i in range(fw):
            for j in range(fh):
                pixel = paint(kind, face, i, j, fw, fh)
                if pixel:
                    rgb, luminous = pixel
                    pos = (u + dx + i, v + dy + j)
                    skin.putpixel(pos, rgb)
                    if luminous:
                        glow.putpixel(pos, rgb)

DEST.mkdir(parents=True, exist_ok=True)
skin.save(DEST / "king_of_tithes.png")
glow.save(DEST / "king_of_tithes_glow.png")
