"""Paint Zahhak's pitch and ember masks. Matching reliefs reuse their UVs."""
from pathlib import Path
from random import Random
from PIL import Image

boxes = [
    (0, 0, "tar", 12, 18, 11),
    (46, 0, "tar", 7, 20, 8),
    (76, 0, "tar", 13, 13, 15),
    (132, 0, "coal", 5, 14, 13),
    (168, 0, "tar", 5, 16, 10),
    (198, 0, "tar", 14, 13, 12),
    (0, 29, "tar", 17, 14, 11),
    (56, 29, "tar", 7, 17, 7),
    (84, 29, "tar", 15, 11, 13),
    (140, 29, "slick", 22, 1, 22),
    (228, 29, "tar", 3, 19, 4),
    (0, 54, "slick", 12, 1, 21),
    (66, 54, "slick", 27, 1, 21),
    (162, 54, "bone", 6, 16, 5),
    (184, 54, "hair", 3, 15, 6),
    (0, 76, "slick", 12, 1, 20),
    (64, 76, "face", 11, 10, 10),
    (106, 76, "flow", 2, 18, 2),
    (114, 76, "tar", 8, 8, 12),
    (154, 76, "tar", 9, 10, 10),
    (192, 76, "tar", 10, 10, 10),
    (0, 97, "bone", 8, 10, 9),
    (34, 97, "bone", 8, 5, 13),
    (76, 97, "hair", 2, 13, 5),
    (90, 97, "tar", 4, 6, 12),
    (122, 97, "tar", 4, 9, 9),
    (148, 97, "bone", 5, 11, 6),
    (170, 97, "flow", 1, 16, 1),
    (174, 97, "bone", 8, 5, 10),
    (210, 97, "iron", 12, 12, 3),
    (0, 116, "rib", 3, 2, 13),
    (32, 116, "rib", 3, 3, 12),
    (62, 116, "tar", 6, 8, 7),
    (88, 116, "tar", 10, 8, 7),
    (122, 116, "tar", 11, 6, 9),
    (162, 116, "rib", 3, 2, 12),
    (192, 116, "fire", 11, 11, 2),
    (218, 116, "flow", 1, 12, 1),
    (222, 116, "flow", 2, 11, 2),
    (0, 131, "rib", 3, 2, 11),
    (28, 131, "gold", 2, 3, 9),
    (50, 131, "rib", 3, 2, 10),
    (76, 131, "flow", 1, 10, 1),
    (80, 131, "hair", 10, 10, 1),
    (102, 131, "rib", 3, 2, 9),
    (126, 131, "jaw", 8, 3, 7),
    (156, 131, "bone", 3, 3, 5),
    (172, 131, "iron", 5, 3, 5),
    (192, 131, "bone", 6, 3, 4),
    (212, 131, "chain", 1, 4, 3),
    (220, 131, "gold", 2, 5, 2),
    (228, 131, "iron", 3, 4, 3),
    (240, 131, "bone", 2, 4, 2),
    (248, 131, "gold", 2, 4, 2),
    (0, 144, "steel", 4, 2, 4),
    (16, 144, "chain", 3, 4, 1),
    (24, 144, "gold", 2, 3, 2),
    (32, 144, "gold", 13, 3, 2),
    (62, 144, "bone", 3, 2, 2),
    (72, 144, "bone", 5, 2, 2),
    (86, 144, "gold", 2, 2, 2),
    (94, 144, "gold", 13, 2, 2),
    (0, 150, "hair", 3, 17, 4),
    (14, 150, "tar", 4, 16, 5),
    (32, 150, "tar", 6, 13, 6),
    (56, 150, "bone", 5, 13, 5),
    (76, 150, "face", 9, 10, 8),
    (110, 150, "flow", 1, 16, 2),
    (116, 150, "hair", 2, 15, 3),
    (126, 150, "hair", 7, 5, 8),
    (156, 150, "tar", 8, 7, 6),
    (184, 150, "bone", 5, 6, 6),
    (206, 150, "hair", 9, 10, 1),
    (226, 150, "rib", 1, 2, 8),
    (0, 171, "throat", 6, 7, 3),
    (18, 171, "bone", 7, 3, 6),
    (44, 171, "flow", 1, 8, 1),
    (48, 171, "rib", 1, 2, 7),
    (64, 171, "shadow", 1, 6, 3),
    (72, 171, "gold", 2, 2, 6),
    (88, 171, "jaw", 7, 2, 6),
    (114, 171, "rib", 1, 2, 6),
    (128, 171, "ash", 5, 3, 3),
    (144, 171, "gold", 1, 4, 2),
    (150, 171, "ash", 1, 3, 2),
    (156, 171, "gold", 1, 3, 2),
    (162, 171, "gold", 2, 2, 3),
    (172, 171, "ash", 4, 2, 2),
    (184, 171, "gold", 1, 2, 2),
    (190, 171, "gold", 6, 2, 2),
    (206, 171, "gold", 7, 2, 2),
    (224, 171, "shadow", 2, 3, 1),
    (230, 171, "ash", 3, 1, 2),
    (240, 171, "gold", 1, 1, 2),
    (0, 181, "lip", 5, 1, 2),
    (14, 181, "nose", 2, 1, 2),
]
rng = Random(284)
age = Random(285)
skin = Image.new("RGBA", (256, 256))
glow = skin.copy()
pitch = "040608 090e10 101719 162022 202c2d 304141 455955 63756a"
iron = "090b0b 171716 242522 373631 49463c 686253 918872 c4b79c"
gold = "211308 47260f 713e16 96531c b77729 dc9c41 f3c665 ffe69b"
ember = "240b06 401107 641509 8f210b b7350c"
palettes = {p: [bytes.fromhex(c) for c in p.split()] for p in (pitch, iron, gold, ember)}


def face(u, v, w, h, kind, side):
    metal = kind in ("iron", "steel", "chain", "gold")
    palette = gold if kind == "gold" else iron if metal else pitch
    streaks = [rng.choice([-1, 0, 0, 1, 2]) for _ in range(w)]
    for y in range(h):
        for x in range(w):
            rim = min(x, w - x - 1)
            top = side == "up"
            light = 2 + streaks[x] + rng.choice([-1, 0, 0, 0, 1])
            if top:
                light = rng.randint(2, 5)
            elif y == 0:
                light += 2
            elif y == h - 1 or side == "down":
                light -= 1
            if kind in ("rib", "bone"):
                light += 1
                if top and kind == "bone":
                    light = rng.randint(4, 6)
            if kind in ("flow", "tar", "hair") and x % 5 == 1 and y < h // 2:
                light = rng.choice([3, 4, 5, 6])
            if metal:
                light += 1 + (kind in ("steel", "gold"))
                if y == 0 or (top and rim == 0):
                    light = rng.randint(5, 7)
                elif y == h - 1:
                    light = rng.randint(1, 3)
            if kind == "chain" and w == 3 and x == 1 and y in (1, 2):
                continue
            if kind == "hair":
                light = max(1, light - 1)
                if y > h - 2 - (x * 7 % 4):
                    continue
            if kind == "face" and side == "front":
                if 1 <= rim <= 4 and 4 <= y <= 6:
                    light = 0
                elif y == 7 and 1 <= rim <= 3:
                    light = 5
                elif y == 9:
                    light = 1
            if kind == "jaw":
                light = 0 if top else 7 if y == 0 and rim and rng.random() < .7 else 2
            if kind == "slick":
                if not top or ((2*x+1-w)/w)**2 + ((2*y+1-h)/h)**2 > rng.uniform(.76, 1.1):
                    continue
                light = rng.choice([0, 1, 1, 1, 2, 3])
            hot = kind == "fire" or (kind == "coal" and (y + x // 4) % 3 == 1 and rng.random() < .85)
            if hot:
                color = palettes[ember][rng.randint(1, 4)]
                glow.putpixel((u+x, v+y), (*color, 255))
            else:
                color = palettes[palette][min(7, max(0, light))]
            if kind == "face" and w == 11 and side == "front":
                continue
            if kind in ("face", "ash", "jaw", "shadow", "lip", "nose"):
                tone = age.randint(4, 6)
                if kind == "face" and side == "front":
                    rows = ("122222221", "234444432", "345555543", "322343223",
                            "100030001", "100040001", "322242223", "545434545",
                            "232545232", "123222321")
                    tone = int(rows[y][x])
                if kind == "face" and side != "front":
                    tone = 0 if top else 1
                if kind == "shadow":
                    tone = age.randint(1, 3)
                if kind == "jaw" and top:
                    tone = 5 if y == 0 and rim else 0
                if kind in ("lip", "nose"):
                    tone = 2 if side == "down" or x == 0 else 4
                color = bytes.fromhex(("050608", "272525", "544e47", "80796c",
                                       "a19b8a", "bcb7a7", "d6d2c1")[tone])
                if kind == "face" and side == "front" and y == 5 and x in (2, 6):
                    color = bytes.fromhex("8c2514")
                    glow.putpixel((u+x, v+y), (*color, 255))
            if kind == "throat":
                color = bytes.fromhex("54160e" if rim and y in (2, 3, 4, 5) else "200b09")
            if kind == "gold":
                color = palettes[pitch][2] if (x + u + y // 2) % 5 < 2 else palettes[gold][max(1, light - 2)]
            skin.putpixel((u+x, v+y), (*color, 255))


for u, v, kind, w, h, d in boxes:
    face(u+d, v, w, d, kind, "up")
    face(u+d+w, v, w, d, kind, "down")
    for side, width in (("right", d), ("front", w), ("left", d), ("back", w)):
        face(u, v+d, width, h, kind, side)
        u += width

folder = Path("src/main/resources/assets/darktorch/textures/entity/pitch")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "pitch_king.png")
glow.save(folder / "pitch_king_glow.png")
