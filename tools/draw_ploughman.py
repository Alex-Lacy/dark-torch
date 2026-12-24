"""Paint the Ploughman skin and its emissive details. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

# Opposite limbs and the two buried swords share their respective islands.
# Texture origin followed by box width, height and depth.
BOXES = {
    "mask": (0, 0, 8, 6, 8),
    "ribs": (32, 0, 7, 6, 6),
    "helm": (58, 0, 9, 3, 9),
    "sinew": (94, 0, 3, 9, 3),
    "edge": (106, 0, 2, 8, 4),
    "thigh": (0, 14, 4, 8, 4),
    "spine": (16, 14, 5, 7, 4),
    "plume": (34, 14, 2, 5, 6),
    "plateleft": (50, 14, 6, 5, 6),
    "plateright": (74, 14, 6, 5, 6),
    "bone": (98, 14, 3, 7, 3),
    "foot": (0, 26, 4, 3, 6),
    "belt": (20, 26, 6, 3, 5),
    "fang": (42, 26, 6, 3, 5),
    "tail": (64, 26, 3, 3, 5),
    "cuff": (80, 26, 4, 4, 4),
    "iron": (96, 26, 2, 6, 1),
    "knee": (102, 26, 3, 3, 4),
    "nose": (116, 26, 2, 4, 2),
    "tuft": (0, 35, 2, 2, 4),
    "point": (12, 35, 2, 3, 3),
    "grip": (22, 35, 1, 4, 1),
    "hook": (26, 35, 1, 2, 2),
    "claw": (32, 35, 3, 2, 2),
    "guard": (42, 35, 6, 1, 2),
    "pommel": (58, 35, 2, 1, 2),
}

PALETTES = {
    "brass": "18191d 342629 693329 975031 ab7543 dbac60 f4de9a",
    "steel": "101319 212732 36404a 566570 889a9f b9c9c6 f1f2dc",
    "ash": "160f12 2b2020 46302a 634237 926247 c48857 f1bd70",
    "bone": "231618 492728 753931 945445 b68160 e3c293 fff0c2",
    "red": "260f13 4d1418 781a1a a82519 d83a18 f66521 ffaa39",
}
MATERIAL = {
    "brass": "guard pommel nose belt cuff knee",
    "steel": "iron edge point hook ribs thigh foot plateleft plateright helm",
    "ash": "sinew grip spine mask",
    "bone": "fang claw bone",
    "red": "plume tail tuft",
}
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(5)


# Hand-painted dents, chipped edges and rust running out of the rivets.
# Digits index cold steel. Letters mark exposed iron oxide and old gold.
SCARS = {
    "helm": ("25441r356", "132r02341", "5g20r41g3"),
    "plateleft": ("453r26", "3g0r42", "23r521", "1r422g", "402351"),
    "plateright": ("654321", "3g233r", "4321rr", "210r1g", "354203"),
}
INLAYS = {"r": "90452b", "g": "e0ae59"}
# Torn horsehair, with the fire-blackened ends broken into separate locks.
LOCKS = {
    "plume": ("145352", "354443", "243234", "132122", "101001"),
    "tail": ("434523", "223342", "101212"),
    "tuft": ("3132", "1210"),
}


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
                if name in ("cuff", "belt"):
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
                        tone = 0 if i % 2 else 5
                elif j == 2 and face in ("west", "east"):
                    tone = 4
            if name == "fang":
                tone = (6 if i % 2 == 0 else 0) if j == 0 else rng.choice((1, 2, 3, 4))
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
                tone = rng.choice((1, 2, 3)) if i else 1
                if name == "sinew" and j in (4, 5) and i == 1:
                    light = 1
            if material == "red":
                tone = rng.choice((2, 3, 4))
                if face in ("west", "east"):
                    tone = int(LOCKS[name][j][i if face == "west" else -1-i])
            if name == "claw" and i % 2:
                tone = 1
            tone += (face == "top") - (face == "bottom")
            color = shades[max(0, min(6, tone))]
            if name in SCARS and face not in ("top", "bottom"):
                column = (i + ("front", "back", "east", "west").index(face)*2) % w
                mark = SCARS[name][j][column]
                color = INLAYS[mark] if mark in INLAYS else shades[int(mark)]
            if name == "bone" and face not in ("top", "bottom"):
                # One splinter of exposed shin through the charred muscle.
                color = shades[5 if i == 1 and 2 <= j <= 4 else rng.choice((1, 2, 3))]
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
skin.save(folder / "ploughman.png")
glow.save(folder / "ploughman_glow.png")
