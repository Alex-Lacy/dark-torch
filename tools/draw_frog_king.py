"""Paint the Frog King. Paired limbs share their islands."""
from pathlib import Path
from random import Random
from math import sin
from PIL import Image

# Material, box dimensions, UV origin
ISLANDS = [
    ('flank', 36, 20, 30, 0, 0),
    ('cream', 32, 8, 30, 132, 39),
    ('rump', 28, 15, 10, 0, 87),
    ('under', 26, 5, 24, 0, 112),
    ('lip', 40, 8, 18, 100, 140),
    ('snout', 32, 6, 4, 130, 209),
    ('brow', 34, 6, 15, 114, 188),
    ('brow', 24, 3, 14, 0, 207),
    ('gullet', 36, 8, 2, 130, 219),
    ('chin', 39, 5, 18, 0, 166),
    ('chin', 31, 4, 4, 0, 224),
    ('cream', 30, 5, 14, 166, 166),
    ('sac', 22, 10, 14, 0, 141),
    ('sac', 16, 7, 4, 216, 141),
    ('sac', 26, 8, 10, 0, 189),
    ('cream', 18, 5, 9, 76, 209),
    ('pink', 5, 2, 5, 212, 195),
    ('tip', 8, 3, 2, 76, 72),
    ('nose', 4, 2, 3, 96, 72),
    ('ridge', 11, 8, 12, 206, 0),
    ('iris', 8, 8, 7, 206, 20),
    ('lid', 9, 2, 8, 212, 185),
    ('moss', 15, 8, 27, 76, 77),
    ('ridge', 7, 6, 31, 0, 50),
    ('moss', 10, 4, 18, 76, 50),
    ('bud', 3, 2, 4, 100, 134),
    ('bud', 4, 2, 4, 114, 134),
    ('bud', 3, 3, 3, 130, 134),
    ('bud', 3, 2, 3, 110, 72),
    ('leaf', 3, 11, 3, 216, 117),
    ('bud', 2, 2, 2, 206, 35),
    ('leaf', 2, 8, 2, 216, 131),
    ('back', 7, 4, 7, 72, 141),
    ('small', 8, 4, 4, 90, 189),
    ('baby', 2, 2, 2, 214, 35),
    ('bud', 2, 3, 4, 232, 195),
    ('haunch', 14, 16, 23, 132, 0),
    ('ridge', 10, 5, 17, 100, 112),
    ('flank', 10, 11, 18, 160, 111),
    ('ridge', 5, 4, 8, 228, 117),
    ('bud', 2, 2, 3, 122, 72),
    ('ridge', 4, 5, 6, 72, 152),
    ('stripe', 8, 9, 25, 160, 77),
    ('web', 8, 4, 18, 114, 166),
    ('digit', 2, 3, 9, 228, 129),
    ('stripe', 7, 12, 8, 226, 77),
    ('flank', 6, 13, 7, 226, 97),
    ('web', 8, 4, 7, 216, 152),
    ('digit', 2, 2, 7, 72, 189),
    ('pad', 3, 2, 3, 142, 134),
    ('leaf', 4, 11, 4, 236, 20),
]

SKIN = "091a1d 102f2c 194338 285840 3d7049 638952 91ab63 b6cb81 d0e6af"
MOSS = "102824 203c29 38522a 556e32 79903e 9fb751 c4cf68 eade89 fff4c0"
MILK = "1c3934 37574a 597760 819578 a7b18b c4c79b e1daaf f2e6bf fff7d3"
FLESH = "260f1a 401523 661e30 903344 b44c52 d96b64 ed9880 ffc1a3 ffe1bb"
GOLD = "060f14 302519 704019 af641b d5891c f3b42f ffdb62 fff2a1 fffff0"
rng = Random(623)
img = Image.new("RGBA", (256, 256))


def paint(k, face, u, v, w, h):
    # Broken bands and raised beads. The lower rim of each bead is in shadow.
    spots = [(rng.randrange(w), rng.randrange(h), rng.choice([1, 2, 3]))
             for _ in range(w * h // 29)]
    for y in range(h):
        for x in range(w):
            pal = SKIN
            edge = min(x, w - 1 - x)
            r = y / h
            wave = sin(x * .34) + .6 * sin(x * .88 + 1)
            j = y + round(wave)
            n = 4 - int(3 * r) + (face == "top")
            if k in ("bud", "leaf", "moss", "back"):
                pal = MOSS
                n += 1
            if k in ("ridge", "stripe", "haunch", "flank", "lip", "snout", "moss", "brow"):
                if j % 8 in (4, 5):
                    n -= 1
                if j % 8 == 3:
                    n += 1
                for a, b, size in spots:
                    dist = abs(x - a) + abs(y - b) * 1.35
                    if dist < size:
                        n = 2 if y >= b else 5
                        if x == a and y == b - 1:
                            n = 7
            if k in ("sac", "cream", "chin", "pad"):
                pal = MILK
                n = 3 + int(3 * sin(r * 3)) + int(wave)
                if k == "sac":
                    n -= int((x + round(2 * r * (x - w / 2) / w)) % 5 == 0)
                    n -= int(edge < 3)
                if k == "chin" and y == 0:
                    pal, n = FLESH, 1
            if k in ("lip", "snout", "small") and y >= h - 2:
                n = 0 if y == h - 1 else 5
            if k in ("lip", "snout") and face == "bottom" or k == "chin" and face == "top":
                pal = FLESH
                n = 1 + int(2 * y / h) + int((edge + y // 3) % 4 == 0)
            if k in ("tip", "pink"):
                pal = FLESH
                n = 5 + int(wave) - int(3 * r) + (k == "tip")
            if k == "nose" and x in (1, 2) and y == 1:
                n = 0
            if k == "leaf":
                n += (x == 1) + (y == 0)
            if k in ("web", "digit", "lid"):
                n = 5 if y == 0 else 2
            if k == 'gullet':
                pal = FLESH
                n = max(0, 3 - (edge + min(y, h - y - 1) * 2) // 3)
                if edge in (2, 5) and y < 5:
                    n += 1
            if rng.random() < .21:
                n += rng.choice([-1, 1])
            if k in ("baby", "iris") and face in ("front", "left", "right"):
                pal = GOLD
                dx, dy = abs(x - (w - 1) / 2), abs(y - (h - 1) / 2)
                n = 5 + int(y > 4) - int(dx) + rng.randrange(2)
                if dx + dy > 5 or y == 0 or y == 7:
                    n = 0
                if dy < 1 and dx < 3:
                    n = 0
                if (x, y) in ((2, 2), (3, 2), (2, 3), (5, 5)):
                    n = 8
                if k == "baby":
                    n = 6 if y == 0 else 0
            img.putpixel((u + x, v + y), int_color(pal, n))


def int_color(palette, n):
    return tuple(bytes.fromhex(palette.split()[max(0, min(8, n))])) + (255,)


for kind, width, height, depth, x0, y0 in ISLANDS:
    paint(kind, "top", x0 + depth, y0, width, depth)
    paint(kind, "bottom", x0 + depth + width, y0, width, depth)
    for side, length in zip(("left", "front", "right", "back"), (depth, width, depth, width)):
        paint(kind, side, x0, y0 + depth, length, height)
        x0 += length

folder = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
folder.mkdir(parents=True, exist_ok=True)
img.save(folder / "frog_king.png")
Image.new("RGBA", img.size).save(folder / "frog_king_glow.png")
