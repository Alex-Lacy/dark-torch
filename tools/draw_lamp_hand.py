"""Draw the Gevurah lamp hand. UV islands shared by matching joints and fittings."""
from pathlib import Path
from random import Random

from PIL import Image

DEST = Path("src/main/resources/assets/darktorch/textures/entity/gevurah")
BOXES = [
    (0, 0, 12, 15, 11, "skin"),
    (46, 0, 11, 12, 10, "skin"),
    (88, 0, 10, 11, 9, "skin"),
    (126, 0, 8, 14, 8, "skin"),
    (158, 0, 3, 12, 2, "sinew"),
    (168, 0, 2, 10, 2, "sinew"),
    (176, 0, 10, 9, 10, "linen"),
    (216, 0, 5, 4, 3, "knot"),
    (0, 26, 11, 4, 11, "hem"),
    (44, 26, 3, 7, 1, "rag"),
    (52, 26, 8, 12, 6, "palm"),
    (80, 26, 5, 14, 5, "palm"),
    (100, 26, 5, 7, 4, "skin"),
    (118, 26, 5, 3, 3, "joint"),
    (134, 26, 6, 3, 3, "pad"),
    (152, 26, 3, 2, 1, "nail"),
    (160, 26, 4, 3, 3, "joint"),
    (174, 26, 5, 3, 3, "pad"),
    (190, 26, 5, 6, 4, "glass"),
    (208, 26, 6, 1, 5, "iron"),
    (230, 26, 5, 1, 4, "bronze"),
    (0, 45, 4, 1, 3, "bronze"),
    (14, 45, 7, 1, 1, "ring"),
    (30, 45, 1, 5, 1, "ring"),
    (34, 45, 1, 7, 1, "iron"),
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
    elif material in ("iron", "ring", "bronze"):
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
                if side in (3, 5):
                    tone = int(("11211", "12321", "12431", "13421", "24532", "12321")[y][x])
            color = bytes.fromhex(palette.split()[max(0, min(5, tone))])
            point = (u + x, v + y)
            base.putpixel(point, tuple(color))
            if palette == fire and side == 3 and 0 < x < w - 1:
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
