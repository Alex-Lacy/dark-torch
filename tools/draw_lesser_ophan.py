"""
Draws the five kinds of Lesser Ophan: an iron wheel, the wheel of fire inside it, and the eye in the middle, which has the fire's colour.
Run from the repository: python3 tools/draw_lesser_ophan.py. The boxes are in client/LesserOphanModel.java.
"""
from pathlib import Path
from PIL import Image

OUT = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
IRON = ["15171d", "22252d", "31353f", "434955", "5b6271", "7c8494"]
WHITE = ["b9b4a8", "dcd8cd", "f1eee6", "ffffff"]
# Each kind's fire, from where it's coolest.
FIRE = {
    "gaze": ["5e0d10", "a5151a", "e52b27", "ff6b4a", "ffc09a"], "ember": ["6a2404", "b54405", "f57a10", "ffae38", "ffe49a"], "grace": ["12405e", "2272a6", "46aee6", "8fdcff", "e2fbff"],
    "sunfall": ["7a4a04", "c98408", "f8c21c", "ffe45e", "fffbd0"], "pull": ["04483a", "07805f", "12bd86", "5af0b4", "d2ffe9"],
}
skin, glow = Image.new("RGBA", (256, 256)), Image.new("RGBA", (256, 256))


def put(x, y, c, lit=False):
    c = (*bytes.fromhex(c), 255)
    skin.putpixel((x, y), c)
    if lit: glow.putpixel((x, y), c)


def faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h), "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


def iron(u, v, w, h, d, fire):
    for side, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh):
            for x in range(fw):
                flat = side in ("front", "back")
                t = {"top": 4, "bottom": 1}.get(side, 4 if y == 0 else 2)
                if flat and x in (1, fw - 2) and y == 0: t = 5
                if flat and x in (0, fw - 1): t -= 1
                # The fire inside shows along the inner edge.
                if side == "bottom": put(x0 + x, y0 + y, fire[2 if 0 < x < fw - 1 else 1], True)
                elif flat and h > 1 and y == fh - 1: put(x0 + x, y0 + y, fire[1 if x in (0, fw - 1) else 2], True)
                else: put(x0 + x, y0 + y, IRON[t])


def burning(u, v, w, h, d, fire):
    for side, (x0, y0, fw, fh) in faces(u, v, w, h, d).items():
        for y in range(fh):
            for x in range(fw):
                t = {"top": 2, "bottom": 4}.get(side, 3 if y == 0 and fh > 1 else 4 if side in ("front", "back") and 0 < x < fw - 1 else 3)
                put(x0 + x, y0 + y, fire[t], True)


def eye(u, v, fire):
    for side, (x0, y0, w, h) in faces(u, v, 5, 5, 5).items():
        for y in range(h):
            for x in range(w):
                corner = x in (0, 4) and y in (0, 4)
                t = {"top": 3, "bottom": 1}.get(side, 2) - corner
                put(x0 + x, y0 + y, WHITE[t])
    x0, y0, _, _ = faces(u, v, 5, 5, 5)["front"]
    for y, row in enumerate((".111.", "12221", "12021", "12221", ".111.")):
        for x, c in enumerate(row):
            if c != ".": put(x0 + x, y0 + y, {"0": "08080c", "1": fire[1], "2": fire[3 if y < 2 else 2]}[c], c != "0")
    # Veins, from behind.
    for side, at in (("right", ((0, 1), (1, 1), (2, 2), (0, 3), (1, 4))), ("left", ((4, 1), (3, 2), (2, 2), (4, 4), (3, 3))), ("top", ((1, 0), (1, 1), (3, 0), (3, 1), (2, 2))), ("back", ((1, 1), (2, 2), (3, 2), (1, 3), (3, 4)))):
        x0, y0, _, _ = faces(u, v, 5, 5, 5)[side]
        for x, y in at: put(x0 + x, y0 + y, "b0484a")


for k, (kind, fire) in enumerate(FIRE.items()):
    v = 48 * k
    for i in range(8):
        d = 2 + i % 2
        iron(24 * i, v, 8, {"grace": 1, "ember": 3, "pull": 3}.get(kind, 2), d, fire)
        if kind in ("grace", "sunfall"): burning(24 * i, v + 8, 6, 1, d, fire)
        burning(24 * i, v + 16, 5, 2 if kind == "pull" else 1, d, fire)
    eye(0, v + 24, fire)
    if kind == "ember":
        burning(24, v + 24, 3, 2, 1, fire)
        burning(32, v + 24, 1, 2, 1, fire[1:4] + fire[2:4])
    if kind == "sunfall": burning(24, v + 24, 1, 3, 1, fire)

if __name__ == "__main__":
    skin.save(OUT / "lesser_ophan.png")
    glow.save(OUT / "lesser_ophan_glow.png")
