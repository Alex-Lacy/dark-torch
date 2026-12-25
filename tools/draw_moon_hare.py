"""Paint the moon_hare atlas. Each entry matches one model cube."""
from pathlib import Path
from random import Random

from PIL import Image

BOX_LAYOUT = [
    (0, 0, 6, 4, 5, 'back'),
    (23, 0, 3, 3, 3, 'tail'),
    (36, 0, 5, 8, 5, 'back'),
    (57, 0, 6, 4, 4, 'bib'),
    (78, 0, 4, 5, 2, 'bib'),
    (91, 0, 7, 6, 6, 'head'),
    (0, 14, 5, 3, 3, 'bib'),
    (17, 14, 2, 1, 1, 'nose'),
    (24, 14, 2, 2, 2, 'eye'),
    (33, 14, 3, 8, 2, 'ear'),
    (44, 14, 2, 3, 2, 'tip'),
    (53, 14, 2, 4, 2, 'fur'),
    (62, 14, 3, 4, 3, 'paw'),
    (75, 14, 3, 7, 4, 'thigh'),
    (90, 14, 2, 5, 2, 'shin'),
    (99, 14, 3, 2, 6, 'foot'),
    (118, 14, 2, 2, 2, 'eye'),
    (0, 26, 3, 8, 2, 'ear'),
    (11, 26, 2, 3, 2, 'tip'),
    (20, 26, 2, 4, 2, 'fur'),
    (29, 26, 3, 4, 3, 'paw'),
    (42, 26, 3, 7, 4, 'thigh'),
    (57, 26, 2, 5, 2, 'shin'),
    (66, 26, 3, 2, 6, 'foot'),
]

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(42)


def pixel(mat, face, x, y, w, h):
    fur = "344253 566980 8297a8 b0c3cf d7e4e6 eff5ef fffdf0".split()
    shade = 5 if face == "top" else 2 if face == "bottom" else 4
    if face not in ("top", "bottom"):
        shade += int(y == 0) - int(y == h-1)
    if mat == "ear" and face == "front" and x == 1:
        return ("ac5960" if y < 2 else "ea9786"), False
    if mat == "tip":
        return ("142534" if y < 2 else "354458"), False
    if mat == "eye":
        if face in ("front", "left", "right") and y == 1:
            return "243443", True
        return ("fffbea" if face == "front" and x == 0 and y == 0 else "192734"), False
    if mat == "nose":
        return "793d43", False
    if mat == "foot" and face == "bottom":
        return ("ce7b72" if y < 2 or y == h-2 else "786872"), False
    if mat in ("foot", "paw") and face == "front" and y == h-1:
        return "475562", False
    if mat == "bib" or mat == "tail":
        shade += 1
    if mat in ("shin", "back") or (mat == "ear" and face == "back"):
        shade -= 1
    if mat == "head" and face == "front" and y < 2 and abs(x-w//2) <= y:
        return ("f7da94" if y else "fff6c8"), False
    if mat == "thigh" and face in ("left", "right") and y == 2 + x//3:
        shade = 6
    shade += rng.choice([0, 0, 0, 0, -1, 1])
    return fur[max(0, min(6, shade))], False


def draw_box(u, v, w, h, d, material):
    faces = [
        ("top", d, 0, w, d), ("bottom", d + w, 0, w, d),
        ("right", 0, d, d, h), ("front", d, d, w, h),
        ("left", d + w, d, d, h), ("back", 2*d + w, d, w, h),
    ]
    for face, dx, dy, width, height in faces:
        for y in range(height):
            for x in range(width):
                at = u + dx + x, v + dy + y
                color, lit = pixel(material, face, x, y, width, height)
                skin.putpixel(at, (*bytes.fromhex(color), 255))
                if lit:
                    glow.putpixel(at, (255, 70, 34, 255))


if __name__ == "__main__":
    for box in BOX_LAYOUT:
        draw_box(*box)
    out = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
    out.mkdir(parents=True, exist_ok=True)
    skin.save(out / "moon_hare.png")
    glow.save(out / "moon_hare_glow.png")
