"""Paint the unicorn's box nets, in model order."""
from pathlib import Path
from random import Random

from PIL import Image

# Material, u, v, width, height, depth
NETS = [
    ("coat", 0, 0, 8, 9, 14),
    ("coat", 44, 0, 10, 11, 9),
    ("rump", 82, 0, 11, 10, 9),
    ("light", 0, 23, 6, 10, 4),
    ("silver", 20, 23, 4, 3, 2),
    ("coat", 32, 23, 7, 11, 8),
    ("light", 62, 23, 5, 8, 6),
    ("silver", 84, 23, 4, 14, 3),
    ("hair", 98, 23, 3, 9, 4),
    ("hair", 112, 23, 2, 7, 3),
    ("face", 0, 42, 6, 7, 8),
    ("light", 28, 42, 5, 5, 6),
    ("nose", 50, 42, 4, 4, 4),
    ("silver", 66, 42, 3, 4, 3),
    ("hair", 78, 42, 2, 4, 2),
    ("root", 86, 42, 3, 5, 3),
    ("pearl", 98, 42, 2, 7, 2),
    ("tip", 106, 42, 1, 6, 1),
    ("coat", 110, 42, 3, 6, 3),
    ("silver", 0, 57, 2, 9, 2),
    ("silver", 8, 57, 2, 7, 2),
    ("hair", 16, 57, 4, 7, 4),
    ("silver", 32, 57, 3, 4, 3),
    ("hair", 44, 57, 2, 8, 3),
    ("silver", 54, 57, 1, 4, 2),
    ("ear", 60, 57, 2, 6, 2),
    ("silver", 68, 57, 2, 1, 4),
    ("coat", 80, 57, 4, 12, 5),
    ("leg", 98, 57, 2, 9, 3),
    ("sock", 108, 57, 3, 3, 3),
    ("hoof", 0, 74, 1, 2, 4),
    ("hoof", 10, 74, 1, 2, 4),
    ("rump", 20, 74, 5, 11, 7),
    ("coat", 44, 74, 3, 8, 4),
    ("leg", 58, 74, 2, 5, 2),
    ("sock", 66, 74, 3, 3, 3),
    ("hoof", 78, 74, 1, 2, 4),
    ("hoof", 88, 74, 1, 2, 4),
    ("hair", 98, 74, 2, 8, 3),
    ("silver", 108, 74, 1, 4, 2),
    ("ear", 114, 74, 2, 6, 2),
    ("silver", 0, 92, 2, 1, 4),
    ("coat", 12, 92, 4, 12, 5),
    ("leg", 30, 92, 2, 9, 3),
    ("sock", 40, 92, 3, 3, 3),
    ("hoof", 52, 92, 1, 2, 4),
    ("hoof", 62, 92, 1, 2, 4),
    ("rump", 72, 92, 5, 11, 7),
    ("coat", 96, 92, 3, 8, 4),
    ("leg", 110, 92, 2, 5, 2),
    ("sock", 0, 110, 3, 3, 3),
    ("hoof", 12, 110, 1, 2, 4),
    ("hoof", 22, 110, 1, 2, 4),
]

skin = Image.new("RGBA", (128, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(313)
coat = "37454b 536368 748586 92a1a0 afbfbb cad5ca dfe4d4 f3efdc".split()
ink = "141c23 222d38 354450 485c66 627780 83989c".split()
ivory = "937551 c29e6d dcc196 f6dfb1 fff4cf fffff2".split()


def paint(kind, u, v, w, h, d):
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for face, (du, dv, width, height) in enumerate(faces):
        for y in range(height):
            for x in range(width):
                pos = u+du+x, v+dv+y
                side = face in (2, 4)
                front = width-1-x if face == 2 else x
                t = [0, 1][face] if face < 2 else y/max(1, height-1)
                grain = rng.choice([-1, 0, 0, 0, 1])
                level = 5 - round(2.6*t) + grain
                if kind in ("light", "face"):
                    level += 1
                if kind == "rump" and .2 < t < .7 and (x+2*y) % 4 == 0:
                    level += 2
                color = coat[min(7, level)]
                if kind in ("hair", "silver", "sock", "leg"):
                    streak = (x*7 + du) % 3
                    n = 3 + streak - int(3*t) + (grain if y % 3 == 0 else 0)
                    if kind == "leg":
                        n = 6 - round(t*5) + grain
                    color = (coat if kind == "silver" else ink)[max(0, min(5, n))]
                if kind in ("hoof", "nose"):
                    color = ink[0 if t == 1 else 2 + grain]
                    if kind == "nose" and ((side and front == 1) or
                                           (face == 3 and x in (0, 3))) and y == 1:
                        color = "090f13"
                if kind == "ear" and face == 3:
                    color = "86685a" if 0 < y < 4 else ink[1]
                if kind == "face":
                    if face == 3 and abs(x-2.5) <= (1.5 if y < 3 else .5):
                        color = coat[7]
                    if side and front < 4 and 1 <= y <= 4 and front+y <= 6:
                        color = ink[1 if y < 4 else 3]
                        if y == 2 and front in (1, 2):
                            color = "ffcf70" if front == 1 else "9e581d"
                            glow.putpixel(pos, (*bytes.fromhex(color), 255))
                if kind in ("root", "pearl", "tip"):
                    spiral = (y + (du+x)//2) % 4
                    n = [1, 5, 4, 3][spiral] if face >= 2 else 4
                    if kind == "tip":
                        n = 5 if y < 3 else max(3, n)
                    if kind == "root" and y >= 3:
                        n = 0
                    color = ivory[n]
                skin.putpixel(pos, (*bytes.fromhex(color), 255))


for net in NETS:
    paint(*net)
out = Path("src/main/resources/assets/darktorch/textures/entity/chesed")
out.mkdir(parents=True, exist_ok=True)
skin.save(out / "unicorn.png")
glow.save(out / "unicorn_glow.png")

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "unicorn.py"))
