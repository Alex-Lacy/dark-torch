"""Repaint both marble children. UV nets follow the boxes in the Java layers."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
STONE = [ImageColor.getrgb("#" + c) for c in ("494e49", "858e80", "c0bfae", "f1ead5")]
# The dark socket under each overhang, blank stone lids and runoff down the cheeks.
FACE = ("1122211", "2223222", "1002001", "2332332", "2133312", "2130312", "1222221")
CHEST = ("310013", "231132", "223322", "132231", "231132", "121321", "112211")
CURL = ("2331", "3122", "2213", "1122")

# Each entry gives the net's upper left corner, then width, height and depth.
NETS = {
    "son": {
        "stone": (0, 0, 10, 2, 5),
        "step": (30, 0, 5, 2, 6),
        "chiton": (52, 0, 6, 7, 4),
        "girdle": (72, 0, 6, 1, 4),
        "neck": (92, 0, 3, 3, 3),
        "skirt": (104, 0, 7, 3, 5),
        "train": (0, 11, 7, 5, 3),
        "fold-1": (20, 11, 2, 5, 4),
        "pleat-1": (32, 11, 3, 4, 2),
        "fold1": (42, 11, 2, 5, 4),
        "pleat1": (54, 11, 3, 4, 2),
        "face": (64, 11, 7, 7, 7),
        "chin": (92, 11, 5, 2, 4),
        "nose": (110, 11, 1, 2, 1),
        "brow-1": (114, 11, 3, 1, 1),
        "lid-1": (0, 25, 3, 1, 1),
        "cheek-1": (8, 25, 2, 2, 2),
        "ear-1": (16, 25, 1, 2, 1),
        "brow1": (20, 25, 3, 1, 1),
        "lid1": (28, 25, 3, 1, 1),
        "cheek1": (36, 25, 2, 2, 2),
        "ear1": (44, 25, 1, 2, 1),
        "cap": (48, 25, 7, 2, 7),
        "crown": (76, 25, 6, 2, 6),
        "nape": (100, 25, 7, 4, 3),
        "temple-1": (0, 34, 2, 3, 5),
        "wave-1": (14, 34, 4, 2, 2),
        "lock-1": (26, 34, 2, 3, 3),
        "temple1": (36, 34, 2, 3, 5),
        "wave1": (50, 34, 4, 2, 2),
        "lock1": (62, 34, 2, 3, 3),
        "curl": (72, 34, 2, 2, 2),
        "knot": (80, 34, 3, 3, 2),
        "sleeve-1": (90, 34, 3, 3, 3),
        "arm-1": (102, 34, 2, 5, 2),
        "wrist-1": (110, 34, 2, 4, 2),
        "hand-1": (118, 34, 2, 3, 2),
        "thumb-1": (0, 42, 1, 2, 1),
        "thigh-1": (4, 42, 3, 6, 3),
        "ankle-1": (16, 42, 2, 5, 2),
        "calf-1": (24, 42, 3, 4, 3),
        "foot-1": (36, 42, 2, 1, 4),
        "arch-1": (48, 42, 2, 1, 3),
        "sleeve1": (58, 42, 3, 3, 3),
        "arm1": (70, 42, 2, 5, 2),
        "wrist1": (78, 42, 2, 4, 2),
        "hand1": (86, 42, 2, 3, 2),
        "thumb1": (94, 42, 1, 1, 1),
        "thigh1": (98, 42, 3, 6, 3),
        "ankle1": (110, 42, 2, 5, 2),
        "calf1": (0, 51, 3, 4, 3),
        "foot1": (12, 51, 2, 1, 4),
        "arch1": (24, 51, 2, 1, 3),
        "split": (34, 51, 6, 7, 4),
        "splitHead": (54, 51, 7, 7, 7),
        "light": (82, 51, 1, 22, 1),
        "flight": (86, 51, 3, 6, 1),
        "barb": (94, 51, 1, 6, 3),
    },
    "daughter": {
        "stone": (0, 0, 10, 2, 5),
        "step": (30, 0, 5, 2, 6),
        "chiton": (52, 0, 6, 7, 4),
        "girdle": (72, 0, 6, 1, 4),
        "neck": (92, 0, 3, 3, 3),
        "skirt": (104, 0, 7, 3, 5),
        "train": (0, 11, 8, 9, 3),
        "fold-1": (22, 11, 2, 9, 4),
        "pleat-1": (34, 11, 3, 4, 2),
        "fold1": (44, 11, 2, 9, 4),
        "pleat1": (56, 11, 3, 4, 2),
        "face": (66, 11, 7, 7, 7),
        "chin": (94, 11, 5, 2, 4),
        "nose": (112, 11, 1, 2, 1),
        "brow-1": (116, 11, 3, 1, 1),
        "lid-1": (0, 25, 3, 1, 1),
        "cheek-1": (8, 25, 2, 2, 2),
        "ear-1": (16, 25, 1, 2, 1),
        "brow1": (20, 25, 3, 1, 1),
        "lid1": (28, 25, 3, 1, 1),
        "cheek1": (36, 25, 2, 2, 2),
        "ear1": (44, 25, 1, 2, 1),
        "cap": (48, 25, 7, 2, 7),
        "crown": (76, 25, 6, 2, 6),
        "nape": (100, 25, 7, 4, 3),
        "temple-1": (0, 34, 2, 3, 5),
        "wave-1": (14, 34, 4, 2, 2),
        "lock-1": (26, 34, 2, 7, 3),
        "temple1": (36, 34, 2, 3, 5),
        "wave1": (50, 34, 4, 2, 2),
        "lock1": (62, 34, 2, 9, 3),
        "tresses": (72, 34, 5, 9, 3),
        "strand": (88, 34, 2, 8, 2),
        "sleeve-1": (96, 34, 3, 3, 3),
        "arm-1": (108, 34, 2, 5, 2),
        "wrist-1": (116, 34, 2, 4, 2),
        "hand-1": (0, 46, 2, 3, 2),
        "thumb-1": (8, 46, 1, 2, 1),
        "thigh-1": (12, 46, 3, 6, 3),
        "drape-1": (24, 46, 4, 8, 5),
        "ankle-1": (42, 46, 2, 5, 2),
        "calf-1": (50, 46, 3, 4, 3),
        "foot-1": (62, 46, 2, 1, 4),
        "arch-1": (74, 46, 2, 1, 3),
        "sleeve1": (84, 46, 3, 3, 3),
        "arm1": (96, 46, 2, 5, 2),
        "wrist1": (104, 46, 2, 4, 2),
        "hand1": (112, 46, 2, 3, 2),
        "thumb1": (120, 46, 1, 1, 1),
        "thigh1": (0, 59, 3, 6, 3),
        "drape1": (12, 59, 4, 8, 5),
        "ankle1": (30, 59, 2, 5, 2),
        "calf1": (38, 59, 3, 4, 3),
        "foot1": (50, 59, 2, 1, 4),
        "arch1": (62, 59, 2, 1, 3),
        "split": (72, 59, 6, 7, 4),
        "splitHead": (92, 59, 7, 7, 7),
        "light": (120, 59, 1, 22, 1),
        "flight": (0, 82, 3, 6, 1),
        "barb": (8, 82, 1, 6, 3),
    },
}


def tone(kind, side, x, y, w, h, girl, rng):
    if kind == "face" and side == "front":
        return int(FACE[y][x])
    if kind == "chiton" and side == "front":
        return int(CHEST[y][x])
    if kind == "chin" and side == "front":
        return int(("22022", "12321")[y][x])
    if kind in ("stone", "step"):
        if side == "top" or y == 0:
            return rng.choice((1, 1, 2, 2, 2))
        return rng.choice((0, 1, 1, 1, 2))
    if kind == "girdle":
        return 1 if x % 3 else 2
    if kind in ("cap", "crown", "wave", "temple", "nape", "lock", "curl", "knot", "tresses", "strand"):
        if girl:
            return (1, 2, 3, 2, 1, 2)[(x + y // 4) % 6]
        return int(CURL[y % 4][x % 4])
    if side == "bottom":
        return 1
    if side == "top":
        return 3
    if kind in ("pleat", "fold", "skirt", "train", "drape", "chiton", "sleeve"):
        if y == h - 1:
            return 2 if x % 4 else 1
        return (1, 3, 2, 2, 3, 1, 2)[(x + (h - y) // 5) % 7]
    if kind in ("nose", "brow"):
        return 3
    if kind == "lid":
        return 0
    if kind == "cheek":
        return 3 if y == 0 else 2
    if kind == "ear":
        return 1 if y == 0 else 2
    if kind == "foot" and side == "front":
        return 3 - x
    if y == 0 and h > 2:
        return rng.choice((1, 2, 2))
    return rng.choice((2, 2, 3, 3, 3))


def draw(name):
    skin = Image.new("RGBA", (128, 128))
    glow = Image.new("RGBA", skin.size)
    rng = Random(170)
    for label, (u, v, w, h, d) in NETS[name].items():
        kind = label.rstrip("-1")
        faces = (("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
                 ("right", 0, d, d, h), ("front", d, d, w, h),
                 ("left", d + w, d, d, h), ("back", 2*d + w, d, w, h))
        for side, dx, dy, width, height in faces:
            for y in range(height):
                for x in range(width):
                    at = u + dx + x, v + dy + y
                    if kind.startswith("split"):
                        if side in ("top", "bottom"):
                            continue
                        # A fork under the temple and another across the breast.
                        line = (1, 2, 2, 3, 2, 2, 1) if side != "front" else (1, 1, 2, 1, 1, 2, 2)
                        if x == line[y] or (y in (3, 4) and x == y):
                            skin.putpixel(at, STONE[0])
                        continue
                    if kind in ("light", "flight", "barb"):
                        color = (255, 249, 209) if kind == "light" else (255, 204, 112)
                        glow.putpixel(at, color)
                        skin.putpixel(at, color)
                        continue
                    index = tone(kind, side, x, y, width, height, name == "daughter", rng)
                    skin.putpixel(at, STONE[index])
    skin.save(OUT / f"stone_{name}.png")
    glow.save(OUT / f"stone_{name}_glow.png")


if __name__ == "__main__":
    for child in NETS:
        draw(child)
