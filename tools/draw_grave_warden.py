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
    ('cloth', 80, 0, 12, 16, 8),
    ('hood', 120, 0, 13, 13, 11),
    ('fire', 168, 0, 6, 10, 14),
    ('bone', 208, 0, 5, 17, 4),
    ('cloth', 226, 0, 6, 15, 6),
    ('fire', 0, 57, 6, 15, 5),
    ('fire', 22, 57, 3, 13, 7),
    ('hem', 42, 57, 7, 13, 7),
    ('fire', 70, 57, 4, 14, 5),
    ('cloth', 88, 57, 14, 16, 3),
    ('veil', 122, 57, 8, 16, 2),
    ('bone', 142, 57, 8, 8, 9),
    ('veil', 176, 57, 2, 13, 4),
    ('veil', 188, 57, 3, 13, 4),
    ('steel', 202, 57, 2, 6, 11),
    ('cloth', 0, 77, 14, 6, 10),
    ('hem', 48, 77, 4, 13, 3),
    ('veil', 62, 77, 16, 6, 10),
    ('hem', 114, 77, 6, 10, 6),
    ('fire', 138, 77, 2, 12, 4),
    ('fire', 150, 77, 2, 12, 3),
    ('cloth', 160, 77, 14, 4, 11),
    ('cloth', 210, 77, 3, 12, 3),
    ('bone', 222, 77, 6, 6, 8),
    ('fire', 0, 93, 2, 12, 2),
    ('fire', 8, 93, 2, 10, 4),
    ('cloth', 20, 93, 2, 12, 2),
    ('wrap', 28, 93, 3, 7, 7),
    ('iron', 48, 93, 4, 7, 7),
    ('veil', 70, 93, 2, 10, 4),
    ('wrap', 82, 93, 12, 3, 10),
    ('bone', 126, 93, 5, 1, 12),
    ('iron', 160, 93, 5, 6, 7),
    ('wrap', 184, 93, 13, 4, 9),
    ('hood', 0, 107, 11, 3, 10),
    ('void', 42, 107, 9, 10, 3),
    ('fire', 66, 107, 2, 7, 6),
    ('bone', 82, 107, 1, 11, 2),
    ('cloth', 88, 107, 3, 10, 3),
    ('cloth', 100, 107, 10, 4, 8),
    ('bone', 136, 107, 3, 9, 3),
    ('bone', 148, 107, 2, 10, 2),
    ('fire', 156, 107, 2, 10, 2),
    ('cloth', 164, 107, 10, 6, 6),
    ('steel', 196, 107, 2, 5, 7),
    ('bone', 214, 107, 1, 10, 2),
    ('hem', 220, 107, 12, 9, 3),
    ('veil', 0, 120, 6, 10, 2),
    ('veil', 16, 120, 2, 10, 2),
    ('bone', 24, 120, 3, 2, 9),
    ('cloth', 48, 120, 4, 4, 7),
    ('bone', 70, 120, 5, 6, 5),
    ('wrap', 90, 120, 5, 6, 5),
    ('fire', 110, 120, 3, 3, 8),
    ('bone', 132, 120, 5, 4, 7),
    ('fire', 156, 120, 3, 8, 3),
    ('bone', 168, 120, 1, 9, 2),
    ('hem', 174, 120, 2, 9, 2),
    ('hem', 182, 120, 3, 6, 4),
    ('iron', 196, 120, 4, 5, 5),
    ('wrap', 214, 120, 7, 4, 6),
    ('void', 240, 120, 3, 5, 5),
    ('hem', 0, 132, 10, 7, 3),
    ('bone', 26, 132, 1, 8, 2),
    ('veil', 32, 132, 2, 8, 2),
    ('bone', 40, 132, 7, 4, 5),
    ('gold', 64, 132, 2, 5, 4),
    ('iron', 76, 132, 4, 4, 5),
    ('fire', 94, 132, 3, 3, 6),
    ('fire', 112, 132, 2, 3, 6),
    ('fire', 128, 132, 2, 4, 5),
    ('bone', 142, 132, 4, 3, 6),
    ('bone', 162, 132, 4, 5, 4),
    ('gold', 178, 132, 5, 4, 5),
    ('steel', 198, 132, 2, 4, 5),
    ('fire', 212, 132, 2, 6, 3),
    ('fire', 222, 132, 2, 7, 2),
    ('hem', 230, 132, 2, 7, 2),
    ('wrap', 238, 132, 4, 4, 4),
    ('bone', 0, 142, 4, 4, 4),
    ('cloth', 16, 142, 3, 6, 2),
    ('veil', 26, 142, 4, 6, 2),
    ('cloth', 38, 142, 2, 6, 2),
    ('hem', 46, 142, 2, 6, 2),
    ('wrap', 54, 142, 3, 4, 3),
    ('wrap', 66, 142, 6, 5, 2),
    ('bone', 82, 142, 4, 2, 5),
    ('fire', 100, 142, 6, 5, 2),
    ('fire', 116, 142, 2, 5, 2),
    ('steel', 124, 142, 2, 3, 4),
    ('veil', 136, 142, 2, 5, 2),
    ('fire', 144, 142, 4, 2, 4),
    ('fire', 160, 142, 2, 4, 2),
    ('fire', 168, 142, 2, 3, 3),
    ('gold', 178, 142, 2, 4, 2),
    ('gold', 186, 142, 4, 4, 2),
    ('veil', 198, 142, 12, 2, 4),
    ('steel', 230, 142, 2, 2, 4),
    ('hem', 242, 142, 2, 4, 2),
    ('gold', 0, 150, 3, 1, 4),
    ('bone', 14, 150, 2, 3, 2),
    ('fire', 22, 150, 2, 3, 2),
    ('gold', 30, 150, 3, 2, 3),
    ('bone', 42, 150, 1, 3, 2),
    ('void', 48, 150, 3, 2, 2),
    ('steel', 58, 150, 2, 1, 3),
    ('bone', 68, 150, 8, 2, 2),
    ('bone', 88, 150, 7, 2, 2),
    ('bone', 106, 150, 2, 2, 2),
    ('bone', 114, 150, 1, 2, 2),
    ('bone', 120, 150, 1, 2, 1),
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
                if kind == "hem" and side < 4 and base < (x * 7 % 5) // 2:
                    continue
                if kind == "hem" and base <= 2:
                    material = "veil" if base == 1 or (base == 2 and x % 4 == 1) else "iron"
                if kind == "veil" and side == 3 and h == 16 and w == 8:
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
