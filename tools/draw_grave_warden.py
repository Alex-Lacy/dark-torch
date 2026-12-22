"""Paint the Grave Warden's box UVs. Matching pieces reuse the same cloth or bone."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(43)
ramps = {
    "bone": "524c43 827863 aaa18a cbc3a9 e4dfc8 fff6dc",
    "cloth": "10161b 1c262c 303e42 425457 5c706f 889895",
    "veil": "323e41 506060 718180 97a5a0 bcc5b8 e6e6cf",
    "wrap": "3c3830 645d4d 877d66 aea589 c9bfa4 e3dcc3",
    "gold": "472f23 70482a 9f713a c69552 e7c37b fff1ae",
    "iron": "101719 222b30 374447 515d5c 87938e b9c7bb",
    "wood": "261d1b 423129 624533 835e42 ab8050 d6aa6e",
    "steel": "293637 4c6062 738f91 9bb6b4 c6dcd3 f2ffed",
    "fire": "389497 53c8c3 8ce8d9 bbfbe7 e2fff0 fffff7",
    "void": "020507 030608 040809 060b0c 091011 0b1415",
}
ramps["hood"] = ramps["hem"] = ramps["cloth"]
# Material, UV origin, width, height, depth
boxes = [
    ('wood', 0, 0, 2, 55, 2),
    ('bone', 8, 0, 4, 4, 32),
    ('hem', 80, 0, 7, 19, 10),
    ('hem', 114, 0, 17, 24, 3),
    ('bone', 154, 0, 5, 18, 6),
    ('cloth', 176, 0, 12, 16, 8),
    ('hood', 0, 57, 13, 13, 11),
    ('veil', 48, 57, 8, 21, 2),
    ('veil', 68, 57, 2, 15, 6),
    ('wrap', 84, 57, 15, 6, 14),
    ('fire', 142, 57, 6, 15, 5),
    ('bone', 164, 57, 9, 10, 10),
    ('hem', 202, 57, 6, 14, 6),
    ('fire', 226, 57, 4, 14, 5),
    ('cloth', 0, 81, 14, 8, 10),
    ('fire', 48, 81, 6, 6, 11),
    ('veil', 82, 81, 3, 13, 4),
    ('steel', 96, 81, 2, 6, 11),
    ('bone', 122, 81, 4, 2, 14),
    ('cloth', 158, 81, 14, 6, 10),
    ('veil', 0, 99, 16, 6, 10),
    ('bone', 52, 99, 12, 9, 6),
    ('bone', 88, 99, 6, 7, 8),
    ('bone', 116, 99, 7, 6, 9),
    ('cloth', 148, 99, 14, 4, 11),
    ('fire', 198, 99, 2, 12, 2),
    ('wrap', 206, 99, 3, 7, 7),
    ('iron', 226, 99, 4, 7, 7),
    ('wrap', 0, 115, 7, 6, 7),
    ('iron', 28, 115, 5, 5, 8),
    ('wrap', 54, 115, 13, 4, 9),
    ('hood', 98, 115, 11, 3, 10),
    ('void', 140, 115, 9, 10, 3),
    ('bone', 164, 115, 3, 9, 3),
    ('bone', 176, 115, 2, 10, 2),
    ('fire', 184, 115, 2, 10, 2),
    ('bone', 192, 115, 7, 2, 10),
    ('cloth', 0, 128, 10, 6, 6),
    ('steel', 32, 128, 2, 5, 7),
    ('bone', 50, 128, 5, 6, 5),
    ('wrap', 70, 128, 5, 6, 5),
    ('fire', 90, 128, 3, 3, 8),
    ('bone', 112, 128, 2, 8, 2),
    ('iron', 120, 128, 4, 5, 5),
    ('iron', 138, 128, 6, 2, 8),
    ('wrap', 166, 128, 8, 7, 3),
    ('void', 188, 128, 3, 4, 6),
    ('hem', 206, 128, 10, 7, 3),
    ('veil', 232, 128, 7, 7, 2),
    ('bone', 0, 140, 2, 7, 2),
    ('gold', 8, 140, 2, 5, 4),
    ('iron', 20, 140, 4, 4, 5),
    ('fire', 38, 140, 3, 3, 6),
    ('bone', 56, 140, 4, 5, 4),
    ('gold', 72, 140, 5, 4, 5),
    ('steel', 92, 140, 2, 4, 5),
    ('bone', 106, 140, 2, 6, 2),
    ('wrap', 114, 140, 4, 4, 4),
    ('bone', 130, 140, 4, 4, 4),
    ('veil', 146, 140, 4, 6, 2),
    ('bone', 158, 140, 2, 5, 2),
    ('wrap', 166, 140, 3, 4, 3),
    ('fire', 178, 140, 6, 5, 2),
    ('fire', 194, 140, 2, 5, 2),
    ('steel', 202, 140, 2, 3, 4),
    ('bone', 214, 140, 2, 4, 2),
    ('fire', 222, 140, 4, 2, 4),
    ('fire', 238, 140, 2, 4, 2),
    ('bone', 0, 149, 10, 2, 4),
    ('fire', 28, 149, 2, 2, 4),
    ('gold', 40, 149, 2, 4, 2),
    ('gold', 48, 149, 4, 4, 2),
    ('veil', 60, 149, 12, 2, 4),
    ('steel', 92, 149, 2, 2, 4),
    ('bone', 104, 149, 6, 3, 2),
    ('gold', 120, 149, 3, 1, 4),
    ('fire', 134, 149, 2, 3, 2),
    ('gold', 142, 149, 3, 2, 3),
    ('gold', 154, 149, 3, 3, 1),
    ('bone', 162, 149, 6, 2, 2),
    ('steel', 178, 149, 2, 1, 3),
    ('void', 188, 149, 2, 2, 1),
]


def face(kind, u, v, w, h, side):
    folds = [rng.choice([-1, 0, 0, 1]) for _ in range(w)]
    for x in range(w):
        for y in range(h):
            material = kind
            edge = min(x, w - x - 1)
            base = h - y - 1
            shade = 3 + rng.choice([-1, 0, 0, 0, 0, 1])
            if kind in ("cloth", "hem", "veil", "hood"):
                shade += folds[x] - int(y > h // 3) + int(y == 0)
                if edge == 0:
                    shade += 2
                if kind == "hem" and base <= 2:
                    material = "veil" if base == 1 or (base == 2 and x % 4 == 1) else "iron"
                if kind == "veil" and side == 3 and h == 21:
                    # An hourglass woven into the pall.
                    if y in (4, 14) or (5 <= y <= 13 and abs(2*x - 7) == 1 + 2*(abs(9-y)//2)):
                        material = "iron"
                    elif abs(2*x - 7) < abs(9-y) and 5 <= y <= 13:
                        material = "gold"
                if kind == "hood" and side == 3 and h == 13:
                    # An eclipsed disc with a diagonal ring on the cowl.
                    r = (x - 6)**2 + (y - 6)**2
                    if 7 <= r <= 12:
                        material = "veil"
                    if x in range(1, 12) and y == 8 - x // 3:
                        material = "gold"
            elif kind == "wrap":
                shade += [-2, 1, 0][(y + x // 4) % 3]
            elif kind == "steel":
                shade = 5 if base == 0 else 1 if y == 0 else 2 + (x + y) % 7 // 4
            elif kind == "fire":
                shade = min(5, int(4 * y / h) + min(2, edge) + rng.randrange(2))
            elif kind == "wood":
                shade += x % 2 - int(y % 6 == 0)
            else:
                shade += int(y == 0) - int(base == 0) - int(edge == 0 and w > 2)
            color = bytes.fromhex(ramps[material].split()[max(0, min(5, shade))])
            pos = u + x, v + y
            skin.putpixel(pos, tuple(color))
            if kind == "fire":
                glow.putpixel(pos, tuple(color))


for name, U, V, W, H, D in boxes:
    face(name, U + D, V, W, D, 4)
    face(name, U + D + W, V, W, D, 5)
    for i, width in enumerate((D, W, D, W)):
        face(name, U, V + D, width, H, i)
        U += width

skin.save(OUT / "grave_warden.png")
glow.save(OUT / "grave_warden_glow.png")
