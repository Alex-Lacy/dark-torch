"""Repaint the stargazers_glass model. Atlas entries follow the boxes in model order."""
from pathlib import Path
from random import Random

from PIL import Image

folder = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
folder.mkdir(exist_ok=True, parents=True)
skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(282)
boxes = [
    ('brass', 0, 0, 4, 2, 4),
    ('iron', 16, 0, 2, 3, 2),
    ('brass', 24, 0, 6, 2, 2),
    ('middle', 40, 0, 4, 4, 9),
    ('brass', 66, 0, 5, 5, 1),
    ('narrow', 78, 0, 3, 3, 5),
    ('brass', 94, 0, 4, 4, 1),
    ('iron', 104, 0, 2, 2, 2),
    ('brass', 112, 0, 3, 3, 1),
    ('wide', 0, 13, 5, 5, 9),
    ('brass', 28, 13, 6, 6, 1),
    ('rim', 42, 13, 5, 1, 2),
    ('rim', 56, 13, 5, 1, 2),
    ('rim', 70, 13, 5, 1, 2),
    ('rim', 84, 13, 5, 1, 2),
    ('rim', 98, 13, 5, 1, 2),
    ('rim', 112, 13, 5, 1, 2),
    ('rim', 0, 27, 5, 1, 2),
    ('rim', 14, 27, 5, 1, 2),
    ('eye', 28, 27, 9, 9, 2),
    ('lens', 50, 27, 9, 9, 1),
    ('upper', 70, 27, 9, 5, 1),
    ('lower', 90, 27, 9, 4, 1),
    ('wood', 110, 27, 2, 9, 2),
    ('brass', 118, 27, 2, 2, 2),
    ('iron', 0, 38, 1, 9, 1),
    ('brass', 4, 38, 1, 2, 1),
    ('wood', 8, 38, 2, 9, 2),
    ('brass', 16, 38, 2, 2, 2),
    ('iron', 24, 38, 1, 9, 1),
    ('brass', 28, 38, 1, 2, 1),
    ('wood', 32, 38, 2, 9, 2),
    ('brass', 40, 38, 2, 2, 2),
    ('iron', 48, 38, 1, 9, 1),
    ('brass', 52, 38, 1, 2, 1)
]


EYE = [
    "..aaabb..",
    ".awwwwba.",
    "awwhggwwb",
    "bwhgsggwb",
    "bwgsssgwb",
    "bwlgsglwb",
    "abwlglwba",
    ".abwwwba.",
    "..aabaa..",
]
EYE_COLORS = {
    "a": "879fa3", "b": "c1d8d5", "w": "edf9eb",
    "g": "737b81", "l": "abb4b3", "h": "ffffff", "s": "101724",
}


def paint(material, face, x, y, width, height):
    if material in ("upper", "lower", "eye", "lens"):
        if face not in ("front", "back"):
            return None
        row = y + 5 if material == "lower" else y
        if abs(x - 4) + abs(row - 4) > 6:
            return None
        if face == "back":
            return "a36d34" if material == "eye" else None
        if material == "eye":
            return EYE_COLORS[EYE[y][x]]
        if material == "lens":
            if (x, y) in [(1, 3), (2, 2), (3, 1), (6, 6)]:
                return "96c9cc"
            return "315165" if x + y < 6 else "122634"
        if (material == "upper" and y == 4) or (material == "lower" and y == 0):
            return "754522"
        return "ffda84" if x in (2, 3) else "cd8b39"
    if material in ("wide", "middle", "narrow"):
        stripe = y if face in ("top", "bottom") else x
        if stripe in (0, height - 1 if face in ("top", "bottom") else width - 1):
            return "805020"
        return {"wide": "daa14c", "middle": "b87832", "narrow": "efbb62"}[material]
    if material == "rim":
        return "ffdb87" if face in ("front", "top") else "a56527"
    colors = {
        "wood": "72432b",
        "brass": "d29a4f",
        "iron": "38444a",
        "lens": "c69248",
    }
    if material == "wood" and x % 3 == 1:
        return "502c20"
    if material == "brass" and y == 0:
        return "ffcf75"
    return colors[material]



for material, u, v, w, h, d in boxes:
    faces = [
        ("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
        ("left", 0, d, d, h), ("front", d, d, w, h),
        ("right", d + w, d, d, h), ("back", 2 * d + w, d, w, h),
    ]
    for face, dx, dy, width, height in faces:
        for y in range(height):
            for x in range(width):
                color = paint(material, face, x, y, width, height)
                if color is None:
                    continue
                shade = rng.randint(-7, 7)
                pixel = tuple(max(0, min(255, c + shade)) for c in bytes.fromhex(color)) + (255,)
                point = (u + dx + x, v + dy + y)
                skin.putpixel(point, pixel)
                if color in ['edf9eb', 'c1d8d5', 'ffffff']:
                    glow.putpixel(point, pixel)

skin.save(folder / "stargazers_glass.png")
glow.save(folder / "stargazers_glass_glow.png")
