"""Paint the Keeper's laminated horn, including the light caught at its edges."""
from math import sin, cos
from pathlib import Path
from random import Random

from PIL import Image

# Paired limbs and matching growth plates share their nets.
NETS = [
    ("ivory", 0, 0, 10, 51, 10),
    ("hide", 42, 0, 19, 27, 33),
    ("hide", 148, 0, 27, 27, 29),
    ("hide", 262, 0, 23, 23, 24),
    ("dark", 358, 0, 18, 17, 28),
    ("hide", 452, 0, 12, 24, 17),
    ("ivory", 0, 63, 8, 32, 8),
    ("ridge", 34, 63, 17, 10, 29),
    ("hide", 128, 63, 11, 24, 14),
    ("mask", 180, 63, 20, 18, 16),
    ("ridge", 254, 63, 6, 23, 11),
    ("horn1", 290, 63, 10, 23, 11),
    ("ivory", 334, 63, 6, 28, 6),
    ("ridge", 360, 63, 6, 21, 11),
    ("horn0", 396, 63, 11, 19, 13),
    ("ridge", 446, 63, 9, 21, 9),
    ("ridge", 0, 105, 6, 19, 11),
    ("lantern", 36, 105, 10, 20, 9),
    ("dark", 76, 105, 6, 23, 6),
    ("horn2", 102, 105, 9, 18, 10),
    ("dark", 142, 105, 6, 19, 7),
    ("gold", 170, 105, 4, 15, 10),
    ("horn3", 200, 105, 7, 16, 8),
    ("dark", 232, 105, 13, 10, 13),
    ("dark", 286, 105, 8, 13, 10),
    ("hoof", 324, 105, 10, 8, 14),
    ("ridge", 374, 105, 5, 16, 5),
    ("ivory", 396, 105, 3, 18, 3),
    ("gold", 410, 105, 11, 5, 15),
    ("ridge", 0, 137, 13, 5, 15),
    ("horn4", 58, 137, 5, 14, 6),
    ("gold", 82, 137, 9, 8, 11),
    ("crest", 124, 137, 5, 14, 4),
    ("ridge", 144, 137, 11, 5, 12),
    ("gold", 192, 137, 8, 4, 9),
    ("nose", 228, 137, 14, 7, 5),
    ("ridge", 268, 137, 11, 5, 6),
    ("horn5", 304, 137, 3, 7, 4),
    ("eye", 320, 137, 6, 4, 3),
]

skin = Image.new("RGBA", (512, 512))
glow = Image.new("RGBA", skin.size)
rng = Random(19)
amber = "1b1217 29191c 382024 472727 58312b 693b2e 804932 985935 b56f3d cd8847 e7a558 fbc675 ffdf93 fff5c9"
bone = "47353a 644b43 846456 a5886b bca081 d3b995 e8d4ad f2e4c6 fff8df"
palette = {p: [tuple(bytes.fromhex(c)) for c in p.split()] for p in (amber, bone)}
tones = dict(hide=4, dark=2, ridge=5, gold=7, mask=5, crest=8, nose=1,
             hoof=2, lantern=6, eye=1, ivory=4)


def paint(kind, u, v, w, h, side):
    horn = kind.startswith("horn")
    colors = palette[bone if kind == "ivory" else amber]
    base = 5 + int(kind[-1]) if horn else tones[kind]
    phase = rng.random() * 6
    for y in range(h):
        for x in range(w):
            edge = min(x, w-1-x)
            t = y / h
            light = False
            # Nested, uneven growth rings with a pale lip and dark undercut.
            wave = sin(x*.39 + phase) + cos(x*.22 + y*.14)
            ring = round(y + wave*1.15) % 8
            cloud = sin(x*.65 + y*.21) + cos(x*.32 - y*.43 + phase)
            tone = base + round(cloud*.65 + rng.uniform(-.73, .73))
            if side:
                tone += (1 if edge == 0 else 0) + round(1-2*t)
                if ring == 0:
                    tone -= 1
                if ring == 7:
                    tone += 1
                if kind in ("ridge", "gold", "hoof"):
                    tone += 3 if y == h-1 else -1 if y == h-2 else 0
                if horn:
                    tone += 2 if edge == 0 or ring == 7 else 0
                    light = tone >= 11 and (edge == 0 or ring == 7)
                if kind == "lantern":
                    dist = abs(x-w//2) + abs(y-h//2)*.4
                    tone = 13 if dist < 3 else 10 if dist < 4 else tone
                    light = dist < 4
                if kind == "crest" and abs(x-w//2) + abs(y-6)*.4 < 1.6:
                    tone, light = 12, True
                if kind == "eye":
                    light = (0 < y < h-1 or x == w//2) and 0 < x < w-1
                    tone = (13 if x == w//2 else 11) if light else 0
                if kind == "nose" and x in (2, 3, w-4, w-3) and y in (3, 4):
                    tone = 0
                if kind == "hoof" and x in (4, 5) and y >= 3:
                    tone = 0
            color = colors[max(0, min(len(colors)-1, tone))]
            skin.putpixel((u+x, v+y), color)
            if light:
                glow.putpixel((u+x, v+y), color)


for material, left, top, width, height, depth in NETS:
    for offset in (depth, depth+width):
        paint(material, left+offset, top, width, depth, False)
    for span in (depth, width, depth, width):
        paint(material, left, top+depth, span, height, True)
        left += span

out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "horn_keeper.png")
glow.save(out / "horn_keeper_glow.png")

# What it's about to do stands there in silver: the same skin with its colour taken out and its darks lifted.
silver = skin.copy()
for y in range(skin.height):
    for x in range(skin.width):
        r, g, b, a = skin.getpixel((x, y))
        if a:
            v = (0.3 * r + 0.59 * g + 0.11 * b) / 255
            v = 0.42 + 0.58 * v ** 0.6
            silver.putpixel((x, y), (int(228 * v), int(236 * v), int(255 * v), a))
silver.save(out / "horn_keeper_silver.png")
