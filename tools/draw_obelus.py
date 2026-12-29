"""Paint the Obelus box UVs at one texel per model unit."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/hod"
# Finish, UV origin, width, height and depth in ObelusModel.
BOXES = [
    ("iron", 0, 0, 14, 14, 7),
    ("brass", 43, 0, 13, 13, 8),
    ("ring", 86, 0, 12, 12, 2),
    ("brass", 115, 0, 16, 8, 2),
    ("brass", 152, 0, 8, 16, 2),
    ("ring", 173, 0, 12, 12, 2),
    ("brass", 202, 0, 16, 8, 2),
    ("brass", 0, 22, 8, 16, 2),
    ("boss", 21, 22, 7, 8, 2),
    ("pin", 40, 22, 4, 4, 1),
    ("lid", 51, 22, 7, 8, 1),
    ("eye", 68, 22, 10, 4, 1),
    ("iron", 91, 22, 2, 9, 2),
    ("dot", 100, 22, 6, 6, 5),
    ("gold", 123, 22, 4, 4, 6),
    ("index", 144, 22, 5, 2, 12),
    ("iron", 179, 22, 2, 9, 2),
    ("dot", 188, 22, 6, 6, 3),
    ("gold", 207, 22, 4, 4, 4),
    ("beam", 224, 22, 5, 20, 4),
    ("gold", 243, 22, 1, 14, 3),
    ("brass", 0, 47, 6, 3, 5),
    ("gold", 23, 47, 7, 2, 6),
    ("shaft", 50, 47, 4, 14, 4),
    ("iron", 67, 47, 3, 10, 3),
    ("brass", 80, 47, 5, 3, 5),
    ("gold", 101, 47, 6, 1, 6),
    ("beam", 126, 47, 5, 20, 4),
    ("gold", 145, 47, 1, 14, 3),
    ("brass", 154, 47, 6, 3, 5),
    ("gold", 177, 47, 7, 2, 6),
    ("shaft", 204, 47, 4, 14, 4),
    ("iron", 221, 47, 3, 10, 3),
    ("brass", 234, 47, 5, 3, 5),
    ("gold", 0, 72, 6, 1, 6),
    ("scale", 25, 72, 2, 3, 9),
    ("scale", 48, 72, 13, 2, 1),
    ("scale", 77, 72, 7, 2, 1),
    ("scale", 94, 72, 6, 2, 1),
    ("gold", 109, 72, 4, 3, 5),
    ("iron", 128, 72, 4, 2, 2),
    ("gold", 141, 72, 2, 4, 1),
    ("gold", 148, 72, 2, 4, 1),
    ("steel", 155, 72, 3, 10, 3),
    ("silver", 168, 72, 2, 6, 2),
    ("silver", 177, 72, 1, 16, 1),
    ("ink", 182, 72, 5, 8, 2),
    ("slit", 197, 72, 7, 6, 2),
    ("slit", 216, 72, 5, 4, 2),
    ("slit", 231, 72, 3, 4, 2),
    ("ink", 242, 72, 5, 8, 2),
    ("slit", 0, 90, 7, 6, 2),
    ("slit", 19, 90, 5, 4, 2),
    ("slit", 34, 90, 3, 4, 2),
    ("gold", 45, 90, 9, 2, 3),
    ("pin", 70, 90, 3, 3, 2),
    ("ink", 81, 90, 2, 8, 4),
    ("wet", 94, 90, 1, 5, 2),
    ("mark", 110, 110, 5, 5, 3),
    ("mark", 130, 110, 5, 5, 3),
]

BRASS = "392726 644333 976139 c28a47 e5b764 ffdf91".split()
IRON = "111721 1c2630 31404a 475862 718282 a1aaa0".split()
STEEL = "27333e 425765 738c96 a4c0c3 d4e3d9 fff6d7".split()
INK = "04070e 080d18 101929 1d3345 426478 a2d9db".split()
PATINA = "27514a"
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)


def paint(kind, x, y, w, h, face):
    metal = BRASS
    if kind in ("iron", "shaft", "beam", "lid"):
        metal = IRON
    elif kind in ("silver", "steel"):
        metal = STEEL
    elif kind in ("ink", "slit", "wet"):
        metal = INK
    broad = face in ("front", "back")
    for j in range(h):
        for i in range(w):
            edge = min(i, w - 1 - i)
            end = min(j, h - 1 - j)
            # The high reflection runs just inside the worn left arris.
            level = 3 if i < w / 2 else 2
            if edge == 0 and w > 2:
                level = 4 if i == 0 else 1
            if i == 1 and w >= 5:
                level = 4
            if j == 0:
                level += 1
            elif j == h - 1 and h > 2:
                level -= 1
            if kind in ("gold", "silver"):
                level += 1
            if face in ("bottom", "right"):
                level -= 1
            color = metal[max(0, min(level, 5))]
            lit = False
            if kind in ("beam", "shaft"):
                if end in (1, 2):
                    color = PATINA if end == 1 else BRASS[3]
                elif edge and 3 < j < h - 4:
                    color = IRON[1] if i > 1 else IRON[2]
                if broad and edge == 1 and j in (4, h - 5):
                    color = BRASS[5]
            if kind in ("brass", "ring", "boss", "dot") and min(w, h) >= 5:
                if min(edge, end) == 1:
                    color = PATINA if i + j < w else BRASS[1]
                if edge == end == 1:
                    color = BRASS[5]
            if kind == "scale" and broad:
                color = BRASS[5 if j else 3] if i % 3 else IRON[1]
            if kind == "pin" and broad:
                color = IRON[0] if i == j else BRASS[5 if i < j else 3]
            if kind == "lid" and broad:
                color = ("45252a", "9c4834", "e7824c", "ffbd68")[min(end, edge)]
            if kind == "eye" and broad:
                # A vertical split through the hot ivory bearing.
                color = "451f23" if edge <= int(end == 0) else "ffab52"
                if end and 1 <= edge <= 3:
                    color = "fff4bc"
                if edge == 4:
                    color = "200f19"
                lit = color in ("ffab52", "fff4bc")
            if kind == "index" and face == "top":
                color = BRASS[5] if end == 5 else IRON[1]
            if kind == "mark":
                # The eye tilts these inlays clear of the hinge in DOUBT.
                if edge == 0 and (j == h - 1 or (face == "back" and j == 3)):
                    continue
                lit = face in ("top", "back")
                color = {"top": "ffe692", "back": "dcab55"}.get(face, BRASS[3])
            if metal is INK:
                color = INK[1 if edge else 2]
                if kind == "slit" and broad and i == w // 2:
                    continue
                # Keep the slit open and catch light on just one lip.
                if broad and kind == "slit" and w >= 5 and i == w // 2 + 1:
                    color = "1c3544"
                    lit = True
                elif i == 0 and face not in ("top", "bottom"):
                    color = "294454" if j % 5 else "42687a"
                    if w <= 2:
                        color = "172b37"
                    lit = True
                elif i == w - 1 and j < 2:
                    color = INK[4]
            skin.putpixel((x + i, y + j), int_rgba(color))
            if lit:
                glow.putpixel((x + i, y + j), int_rgba(color))


def int_rgba(color):
    return (*bytes.fromhex(color), 255)


for finish, u, v, width, height, depth in BOXES:
    paint(finish, u + depth, v, width, depth, "top")
    paint(finish, u + depth + width, v, width, depth, "bottom")
    for side, span in (("left", depth), ("front", width), ("right", depth), ("back", width)):
        paint(finish, u, v + depth, span, height, side)
        u += span

skin.save(OUT / "obelus.png")
glow.save(OUT / "obelus_glow.png")
