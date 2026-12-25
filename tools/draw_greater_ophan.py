"""The Greater Ophan: forged iron links with a fire channel cut along each, shuttered bone eyes, and the fire on its own, grey for the game to tint."""
from pathlib import Path
from random import Random

from PIL import Image

out = Path("src/main/resources/assets/darktorch/textures/entity/chokmah")
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
# Only the hottest of the fire: the game draws it again, nearly white.
core = Image.new("RGBA", skin.size)
rng = Random(717)
iron = ["#0d0c0f", "#1d1a1c", "#2e292b", "#433b3a", "#5d5049",
        "#82705f", "#b9a58a", "#e2d6b7", "#fff4d8"]


def band(face, x, y, w, h, scars):
    """A forged link. Its two broad sides carry the channel; the other sides are plain plate."""
    if face in (3, 5):
        if y in (0, h-1):
            tone = 5 if y == 0 else 2
            if x in (1, w-2):
                tone = 6 if y == 0 else 4
        else:
            tone = 3 if x in (0, w-1) else 0
        burn = 0
        if 0 < y < h-1 and 0 < x < w-1:
            middle = 1 - abs(x - (w-1)/2) / (w/2)
            burn = int(120 + 135*middle) if y == 1 else int(90 + 110*middle)
    else:
        tone = 4 if y == 0 or x == 0 else 2 if y == h-1 or x == w-1 else 3
        burn = 0
    if (x, y) in scars and not burn:
        tone = max(0, tone-2)
    elif (x-1, y) in scars and not burn:
        tone = min(6, tone+1)
    return tone, burn


def cube(u, v, w, h, d, kind, variant=0):
    # Minecraft unwrap, with the front at (d, d).
    for face, (left, top, width, height) in enumerate([
            (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
            (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]):
        # One old blow across each face, slanting.
        sx, lean = rng.randrange(width), rng.choice([-1, 1])
        scars = {(sx + lean*i, i) for i in range(rng.randrange(1, height+1))}
        for y in range(height):
            for x in range(width):
                edge = min(x, width-1-x)
                rim = min(y, height-1-y)
                p = (left+u+x, top+v+y)
                heat = 0
                tone = 2
                if kind == "fire":
                    # Hottest where it leaves the iron, and in its middle.
                    heat = min(255, 140 + (y+1)*70//height + min(edge, 2)*28 + rng.choice([0, 0, 18]))
                    tone = 3
                elif kind == "band":
                    tone, heat = band(face, x, y, width, height, scars)
                elif kind == "clasp":
                    tone = 6 if not y else 2 if y == height-1 else 5 if not x else 4
                elif kind == "socket":
                    if face == 3:
                        tone = (0, 5, 7, 8, 8)[edge] if rim else 1
                        if rim == 1:
                            tone = (2, 0, 5, 7, 7)[edge]
                    else:
                        tone = 5 if not y else 1 if y == height-1 else 4 if not edge else 3
                        if face == 5 and rim == 2 and 1 < edge:
                            tone = 1
                        if (x, y) in scars and rim:
                            tone = 2
                elif kind == "iris":
                    tone = 8 if (x, y) == (0, 1) else 0
                elif kind == "lid":
                    # Riveted along its hinge, bright on its lip.
                    row = height-1-y if variant else y
                    tone = 2 if height < 3 else (4, 3, 5)[row]
                    if height == 3 and row == 0 and edge in (1, 4):
                        tone = 6
                skin.putpixel(p, tuple(bytes.fromhex(iron[tone][1:])) + (255,))
                if heat:
                    glow.putpixel(p, (heat, heat, heat, 255))
                    if heat > 215:
                        core.putpixel(p, (255, 255, 255, min(255, (heat-215)*5 + 40)))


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
core.save(out / "greater_ophan_core.png")
