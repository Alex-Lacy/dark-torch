"""Hammered iron, pale bone and three independent white-hot fire masks."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
out.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(717)
iron = ["#100f12", "#221f20", "#373133", "#514642", "#736358",
        "#988474", "#c5b198", "#e2d6b7", "#fff4d8"]


def cube(u, v, w, h, d, kind, variant=0):
    # Minecraft unwrap, with the front at (d, d).
    for face, (left, top, width, height) in enumerate([
            (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
            (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]):
        for y in range(height):
            for x in range(width):
                edge = min(x, width-1-x)
                rim = min(y, height-1-y)
                p = (left+u+x, top+v+y)
                heat = 0
                tone = rng.choice([1, 2, 2, 2, 3])
                if kind == "fire":
                    heat = min(255, rng.randrange(128, 227) + y*42 + edge*14)
                elif kind == "band":
                    # Paired bright rails, broken by chisel marks and scale.
                    if rim == 0:
                        tone += rng.choice([0, 1, 2])
                    if (x+y*2+variant*3) % 11 == 0:
                        tone = rng.choice([0, 5])
                    if face in (3, 5, 0, 1) and rim and edge:
                        heat = rng.choice([145, 194, 235, 255]) if y == 1 else rng.choice([0, 95, 180])
                        tone = rng.choice([0, 0, 1, 3])
                elif kind == "clasp":
                    tone = 1 if not rim else rng.choice([3, 4, 4, 5])
                    if face in (3, 5) and y == 2:
                        tone = 6-x
                elif kind == "socket":
                    if face == 3:
                        tone = (0, 5, 7, 8, 8)[edge] if rim else 1
                        if rim == 1:
                            tone = (2, 0, 5, 7, 7)[edge]
                    elif face == 5:
                        tone = (1, 4, 5, 2, 0)[edge] if rim else 2
                    elif not edge:
                        tone = 4
                elif kind == "iris":
                    tone = 8 if (x, y) == (0, 1) else 0
                elif kind == "lid" and face == 3:
                    row = 2-y if variant else y
                    tone = [[4, 3, 5, 4, 3], [1, 2, 3, 5, 2], [5, 4, 1, 0, 0]][row][edge]
                skin.putpixel(p, tuple(bytes.fromhex(iron[tone][1:])) + (255,))
                if heat:
                    glow.putpixel(p, (heat, heat, heat, 255))


for v, w, h, d in [(0, 10, 4, 5), (64, 8, 4, 4), (128, 6, 3, 3)]:
    cube(200, v, 2, h+1, d+1, "clasp")
    for i in range(6):
        u = 32*i
        cube(u, v, w, h, d-i % 2, "band", i)
        if v:
            cube(u, v+16, 4, 2, d+1, "fire")
            cube(u, v+24, 2, 1, d, "fire")
        elif i % 3:
            cube(u, v+16, 6, 2, 2, "fire")
            cube(u, v+24, 3, 2, 1, "fire")
            cube(u, v+32, 2, 2, 1, "fire")

cube(0, 208, 10, 6, 6, "socket")
cube(40, 208, 2, 4, 1, "iris")
cube(56, 208, 10, 3, 1, "lid")
cube(80, 208, 10, 3, 1, "lid", 1)
skin.save(out / "greater_ophan.png")
glow.save(out / "greater_ophan_glow.png")
