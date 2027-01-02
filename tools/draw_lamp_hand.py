"""Draw the Gevurah lamp hand. UV islands shared by matching joints and fittings."""
from pathlib import Path
from random import Random

from PIL import Image

DEST = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
BOXES = [
    (0, 0, 7, 34, 5, "hollow"),
    (24, 0, 6, 18, 6, "skin"),
    (48, 0, 8, 9, 8, "linen"),
    (80, 0, 5, 4, 3, "knot"),
    (96, 0, 10, 11, 9, "bone"),
    (134, 0, 5, 6, 7, "bone"),
    (158, 0, 5, 7, 10, "skin"),
    (188, 0, 4, 33, 8, "ridge"),
    (212, 0, 5, 8, 9, "bone"),
    (0, 41, 4, 32, 7, "ridge"),
    (22, 41, 5, 7, 8, "bone"),
    (48, 41, 6, 13, 10, "skin"),
    (80, 41, 5, 9, 9, "ridge"),
    (108, 41, 5, 12, 10, "skin"),
    (138, 41, 1, 24, 2, "sinew"),
    (144, 41, 4, 5, 6, "bone"),
    (164, 41, 9, 4, 9, "hem"),
    (200, 41, 3, 7, 1, "rag"),
    (208, 41, 8, 12, 6, "palm"),
    (236, 41, 5, 14, 5, "palm"),
    (0, 80, 5, 7, 4, "skin"),
    (18, 80, 4, 3, 7, "palm"),
    (40, 80, 5, 3, 3, "joint"),
    (56, 80, 6, 3, 3, "pad"),
    (74, 80, 3, 2, 1, "nail"),
    (82, 80, 4, 3, 3, "joint"),
    (96, 80, 5, 3, 3, "pad"),
    (112, 80, 5, 5, 4, "glass"),
    (130, 80, 6, 1, 5, "vent"),
    (152, 80, 6, 1, 5, "iron"),
    (174, 80, 5, 1, 4, "bronze"),
    (192, 80, 8, 1, 1, "ring"),
    (210, 80, 1, 8, 1, "ring"),
    (214, 80, 1, 7, 1, "iron"),
]
rng = Random(279)
skin = "716664 968881 afa398 c3b9a9 d6cdb9 e8dfcb"
cloth = "483831 705440 967755 b7996d d6bc90 f0dfb0"
metal = "1b191b 302a2b 4d3e35 76543a b0804d e1b66b"
fire = "9f4119 ea6518 ff9825 ffc943 ffe587 fffad4"
base = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", base.size)


def paint(u, v, w, h, material, side):
    palette = skin
    if material in ("linen", "hem", "knot", "rag"):
        palette = cloth
    elif material in ("iron", "ring", "bronze", "vent"):
        palette = metal
    elif material == "glass":
        palette = fire
    for y in range(h):
        for x in range(w):
            edge = x in (0, w - 1) or y in (0, h - 1)
            tone = rng.choice([0, 0, 0, 0, 0, 0, 0, -1, 1])
            if palette == skin:
                tone += 3 - edge + (side == 0)
                if material == "skin" and h >= 9 and x == w - 2:
                    tone += 1
                if material in ("joint", "pad"):
                    tone += (x == 2) - (x == 0)
                    if side == 3 and x == 1:
                        tone -= 1
                elif material == "nail":
                    tone = 5 if x else 3
                elif material == "hollow":
                    tone = max(0, tone - 2)
                elif material in ("ridge", "bone"):
                    tone += (x == w // 2) - (x == 0)
                    if material == "bone" and y < 2:
                        tone += 1
                elif material == "sinew":
                    tone += 1
                elif x == w // 3 + y // 4 and y > 2:
                    tone -= 1
            elif palette == cloth:
                tone += 3 - (y % 4 == 0) - (x % 5 == 1)
                if y == 1 and material == "hem":
                    tone = 1 if x % 3 else 4
                if material == "rag" and y >= h - (x % 3):
                    continue
            elif palette == metal:
                tone += 1 + (side == 0) + (material != "iron")
                if x == 0 and y == 0:
                    tone += 1
            else:
                tone = 1
                if side in (2, 4):
                    tone = (2, 3, 5, 3, 2)[y]
                if side in (3, 5):
                    tone = int(("11211", "12321", "12431", "13421", "24532", "12321")[y][x])
            color = bytes.fromhex(palette.split()[max(0, min(5, tone))])
            point = (u + x, v + y)
            if material == "vent" and side == 3 and x in (2, 3):
                color = bytes.fromhex("ff9825")
                glow.putpixel(point, tuple(color))
            base.putpixel(point, tuple(color))
            if palette == fire and 0 < x < w - 1 and (side == 3 or (side in (2, 4) and y == 2)):
                glow.putpixel(point, tuple(color))


for u, v, w, h, d, material in BOXES:
    paint(u + d, v, w, d, material, 0)
    paint(u + d + w, v, w, d, material, 1)
    for side, width in enumerate((d, w, d, w), 2):
        paint(u, v + d, width, h, material, side)
        u += width

DEST.mkdir(parents=True, exist_ok=True)
base.save(DEST / "lamp_hand.png")
glow.save(DEST / "lamp_hand_glow.png")