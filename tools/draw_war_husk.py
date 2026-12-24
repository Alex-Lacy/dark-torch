"""Paint the War Husk skin and its emissive details. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

# Opposite limbs and the two buried swords share their respective islands.
# Texture origin followed by box width, height and depth.
BOXES = {
    "plume": (0, 0, 2, 5, 10),
    "mask": (24, 0, 8, 6, 8),
    "ribs": (56, 0, 7, 6, 6),
    "helm": (82, 0, 9, 3, 9),
    "sinew": (0, 15, 3, 9, 3),
    "edge": (12, 15, 2, 8, 4),
    "thigh": (24, 15, 4, 8, 4),
    "spine": (40, 15, 5, 7, 4),
    "plate": (58, 15, 6, 5, 6),
    "bone": (82, 15, 3, 7, 3),
    "tail": (94, 15, 3, 3, 6),
    "foot": (0, 27, 4, 3, 6),
    "belt": (20, 27, 6, 3, 5),
    "fang": (42, 27, 6, 3, 5),
    "cuff": (64, 27, 4, 4, 4),
    "iron": (80, 27, 2, 6, 1),
    "knee": (86, 27, 3, 3, 4),
    "nose": (100, 27, 2, 4, 2),
    "point": (108, 27, 2, 3, 3),
    "grip": (118, 27, 1, 4, 1),
    "hook": (122, 27, 1, 2, 2),
    "claw": (0, 36, 3, 2, 2),
    "guard": (10, 36, 6, 1, 2),
    "pommel": (26, 36, 2, 1, 2),
}

PALETTES = {
    "brass": "302023 533025 804529 ae6934 db9847 f8ca72 ffe7a7",
    "steel": "17191e 292d32 414a4d 657376 91a19c bdcbc0 ededd3",
    "ash": "160f12 2b2020 46302a 634237 926247 c48857 f1bd70",
    "bone": "281c1a 513730 866049 a88461 d1ad7e f2d69d fff0c2",
    "red": "260f13 4d1418 781a1a a82519 d83a18 f66521 ffaa39",
}
MATERIAL = {
    "brass": "guard pommel plate helm nose belt cuff knee",
    "steel": "iron edge point hook ribs thigh foot",
    "ash": "sinew grip spine mask",
    "bone": "fang claw bone",
    "red": "plume tail",
}
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(5)


def paint(name, face, x, y, w, h):
    material = next(m for m, names in MATERIAL.items() if name in names.split())
    shades = PALETTES[material].split()
    for j in range(h):
        for i in range(w):
            rim = min(i, w - i - 1)
            end = min(j, h - j - 1)
            light = 0
            tone = 3 + rng.choice([-1, 0, 0, 0, 0, 1])
            if material == "brass":
                tone = (5 if j == 0 else 2 if j == h - 1 else 3 + (i+j) % 2)
                if w >= 4 and rim == 0:
                    tone = 6 if j == 1 else 2
                if name in ("plate", "cuff", "belt"):
                    if j == h - 2:
                        tone = 5
                    elif end and rim:
                        tone = 1 if rim == 1 else 3
            if name == "mask":
                tone = rng.choice([0, 1, 1, 2])
                if face == "front":
                    if j == 2 and rim in (1, 2):
                        light = rim + 1
                    if j == 3 and rim == 2:
                        light = 1
                    if j >= 4 and rim:
                        tone = 1 if i % 2 else 4
                elif j == 2 and face in ("west", "east"):
                    tone = 4
            if name == "fang":
                tone = (5 if i % 2 == 0 else 1) if j == 0 else 4-j+int(rim == 0)
            if name in ("edge", "point", "hook", "iron"):
                tone = 5 if w < 3 else [6, 4, 2, 3][i if face == "west" else w-1-i]
                if w == 2:
                    tone = 6 if i == 0 else 3
                if j in (1, 5) and i == 1:
                    tone -= 2
                if name == "edge" and w == 4 and j < 5:
                    if (i if face == "west" else 3-i) == [2, 2, 1, 2, 2][j]:
                        light = 2 if j < 2 else 1
            if name in ("ribs", "thigh", "foot"):
                tone += (1 if j == 0 else -1)
                if j == h-1 or rim == 0:
                    tone = 1
                if name == "ribs":
                    tone = 4 if (j + rim//2) % 2 and rim < 3 else 1
                    if face == "front" and rim == 3:
                        light = 2 if j < 4 else 1
                elif j == 1:
                    tone = 4
            if name in ("sinew", "spine", "grip"):
                tone = 2 if (j+i//2) % 3 else 4
                if name == "sinew" and j in (4, 5) and i == 1:
                    light = 1
            if material == "red":
                tone = 5 - (j*3//h) - ((i*3+j//3) % 4 == 0)
            if name == "claw" and i % 2:
                tone = 1
            tone += (face == "top") - (face == "bottom")
            color = shades[max(0, min(6, tone))]
            if light:
                color = ["", "dc3512", "ff931b", "fff593"][light]
            pixel = tuple(bytes.fromhex(color)) + (255,)
            skin.putpixel((x+i, y+j), pixel)
            if light:
                glow.putpixel((x+i, y+j), pixel)


for key, (u, v, width, height, depth) in BOXES.items():
    paint(key, "top", u+depth, v, width, depth)
    paint(key, "bottom", u+depth+width, v, width, depth)
    for side, span in zip(("west", "front", "east", "back"), (depth, width, depth, width)):
        paint(key, side, u, v+depth, span, height)
        u += span

folder = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "war_husk.png")
glow.save(folder / "war_husk_glow.png")
