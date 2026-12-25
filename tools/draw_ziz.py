"""Paint the Ziz atlas. Matching feathers and opposite limbs reuse the same nets."""
from pathlib import Path
from random import Random
from PIL import Image

skin = Image.new("RGBA", (512, 512))
glow = Image.new("RGBA", skin.size)
rng = Random(411)
tones = dict(silver="607888", back="394c58", rump="33434f", bib="857565", gold="a89071",
             ruff="859397", cream="c3c5b7", head="aeb9b8", nape="748992",
             bill="cf9b52", bone="f2cf89", tip="594335", jaw="956039",
             leg="56616a", foot="ba8249", claw="302c2b", shoulder="506470",
             cover="536873", secondary="344954", ridge="415865",
             wrist="374d5e", blade="273949", quill="405463")


def tint(rgb, light):
    return tuple(max(0, min(255, c + light)) for c in rgb)


def paint(u, v, width, height, kind, face):
    base = bytes.fromhex(tones[kind])
    for y in range(height):
        for x in range(width):
            light = rng.choice([-6, -3, 0, 0, 4, 7])
            light += [11, -6, 0, 4, 0, -4][face]
            if kind in ("blade", "secondary", "quill"):
                # Pale shaft, storm bars and a silver rim on the long flight feathers.
                along, across, length, span = x, y, width, height
                if kind != "blade" or face in (2, 4):
                    along, across, length, span = y, x, height, width
                dist = abs(across - span // 2)
                if along + dist in (length-6, length-5):
                    light += 42
                if along >= length - 4:
                    light -= 16
                if along == length-1:
                    light += 50
                light += 20 if not dist else (-9 if dist > 1 else 1)
            elif kind in ("bill", "bone", "tip", "jaw", "foot", "claw"):
                light += 14 if y == 0 else -11
                if kind == "bill" and face in (2, 4) and y == 1 and x in (2, 3):
                    light -= 95
                if kind == "claw" and face == 0 and x == 0:
                    light += 60
            else:
                # Stagger the pointed rows. Longer warm streaks under the throat.
                step = 6 if kind in ("bib", "gold", "cream", "ruff") else 4
                a = (x + 2 * (y // step)) % 5
                b = y % step
                light += (9, 0, 18, -6, -12)[a]
                if b + abs(a-2) >= step:
                    light -= 23
                elif b + abs(a-2) == step-1:
                    light += 29
                if y == height-1:
                    light -= 14
                if kind == "bib" and face == 3:
                    light += 18 - 6 * abs(x - width//2)
                if kind == "head" and face in (2, 3, 4):
                    i = (width-1-x if face == 2 else x) if face != 3 else min(x, width-1-x)
                    if i <= 5 and 2 <= y <= 6 and i+y < 10:
                        light -= 122
                    if face != 3 and 1 <= i <= 3 and y in (4, 5):
                        color = (18, 30, 34) if i == 2 and y == 5 else (221, 255, 247)
                        if color[0] > 200:
                            glow.putpixel((u+x, v+y), color)
                        skin.putpixel((u+x, v+y), color)
                        continue
            skin.putpixel((u+x, v+y), tint(base, light))


# u, v, width, height, depth, material
nets = [
    (0, 0, 14, 14, 18, "back"),
    (64, 0, 11, 10, 7, "rump"),
    (100, 0, 15, 14, 11, "bib"),
    (152, 0, 10, 7, 7, "gold"),
    (186, 0, 12, 11, 11, "ruff"),
    (232, 0, 9, 10, 6, "cream"),
    (262, 0, 10, 10, 11, "head"),
    (304, 0, 8, 9, 5, "nape"),
    (330, 0, 6, 3, 6, "bill"),
    (354, 0, 4, 4, 3, "bone"),
    (368, 0, 3, 2, 2, "tip"),
    (378, 0, 5, 2, 6, "jaw"),
    (400, 0, 5, 2, 18, "quill"),
    (446, 0, 4, 2, 9, "cream"),
    (472, 0, 4, 11, 7, "ruff"),
    (0, 32, 5, 2, 16, "quill"),
    (42, 32, 5, 2, 14, "quill"),
    (80, 32, 6, 7, 8, "leg"),
    (108, 32, 3, 5, 4, "foot"),
    (122, 32, 4, 2, 6, "foot"),
    (142, 32, 2, 1, 3, "claw"),
    (152, 32, 2, 2, 5, "foot"),
    (166, 32, 2, 2, 3, "claw"),
    (176, 32, 1, 2, 2, "claw"),
    (182, 32, 19, 6, 11, "shoulder"),
    (242, 32, 16, 4, 8, "cover"),
    (290, 32, 5, 2, 12, "secondary"),
    (324, 32, 5, 2, 11, "secondary"),
    (356, 32, 18, 5, 10, "ridge"),
    (412, 32, 17, 4, 7, "cover"),
    (460, 32, 5, 2, 10, "silver"),
    (0, 50, 5, 2, 9, "silver"),
    (28, 50, 5, 2, 8, "silver"),
    (54, 50, 5, 2, 10, "secondary"),
    (84, 50, 5, 2, 9, "secondary"),
    (112, 50, 12, 4, 12, "wrist"),
    (160, 50, 13, 3, 7, "cover"),
    (200, 50, 17, 2, 3, "blade"),
    (240, 50, 19, 2, 3, "blade"),
    (284, 50, 15, 2, 3, "blade"),
    (320, 50, 13, 2, 3, "blade"),
    (352, 50, 11, 2, 3, "blade"),
]
for u, v, w, h, d, material in nets:
    paint(u+d, v, w, d, material, 0)
    paint(u+d+w, v, w, d, material, 1)
    for side, size in enumerate((d, w, d, w)):
        paint(u, v+d, size, h, material, side+2)
        u += size

out = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "ziz.png")
glow.save(out / "ziz_glow.png")
