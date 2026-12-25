"""Draw the Mire Hydra's bark, sap, eyes and sealed charcoal skin."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
rng = Random(713)
skin, glow, coal = (Image.new("RGBA", (128, 128)) for _ in range(3))


def palette(colors):
    return [bytes.fromhex(c) for c in colors.split()]


bark = palette("232921 343c30 48523e 626849 80835b 9c9968 bbb27d ddd098")
petal = palette("30241f 49312a 644039 875345 a36b50 c48c62 e4b779 ffdf9d")
sap = palette("300e12 550d19 821421 b01b26 dd302c fa5741 ff9372 ffd6a3")
ash = palette("090909 141414 201f1d 302f29 48443b 625d50")
ivory = palette("563726 86502e b67e48 d8a963 f6d990 fff1bf")
eye = palette("161a12 653015 ff7c10 ffd333 fff8ae")


def put(x, y, colors, level, lit=False):
    rgb = tuple(colors[max(0, min(level, len(colors) - 1))])
    skin.putpixel((x, y), rgb)
    if lit:
        glow.putpixel((x, y), rgb)


def box(u, v, w, h, d, material="wood", cut=None):
    # The bottom face folds back up the atlas.
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for face, (a, b, width, height) in enumerate(faces):
        grain = [rng.choice([-2, -1, 0, 0, 1, 2]) for _ in range(width)]
        crack = rng.randrange(width)
        for j in range(height):
            if rng.random() < .25:
                crack = (crack + rng.choice([-1, 1])) % width
            if j % 4 == 3:
                grain[rng.randrange(width)] = rng.randint(-2, 2)
            for i in range(width):
                x, y = u+a+i, v+b+j
                edge = min(i, width-1-i, j, height-1-j)
                noise = rng.choice([-1, 0, 0, 0, 1])
                char = 2 + noise + (i == crack+1) + (edge == 0)
                if i == crack or (j % 6 == 4 and i < crack):
                    char = 0
                coal.putpixel((x, y), tuple(ash[min(5, char)]))
                colors = bark
                level = 3 + grain[i] + noise
                if material == "wood":
                    level += (i == 0) - (i == width-1)
                    if i == crack and j % 9 < 6:
                        level = 1
                    if face == cut and edge >= 1:
                        colors = sap
                        level = 2 + (edge % 2)*2 + noise + (i == 2)
                        if (i, j) in [(2, 2), (3, 2), (width-3, height-3)]:
                            level = 7
                elif material == "sepal":
                    # Dry, russet tips with pale margins and a branching midrib.
                    t = (i if face == 4 else width-1-i) if face in (2, 4) else j
                    if face == 5:
                        t = 10
                    colors = petal
                    level = 2 + t//4 + noise
                    if face in (2, 4):
                        level += 2*(j == height//2 or edge == 0) - (j == height//2+1)
                        if (t+j) % 5 == 0:
                            level += 1
                    if face == 0:
                        level += 2
                elif material == "tongue":
                    colors = sap
                    level = 4 + noise + (i != 1) - (face != 0)
                    if face == 0 and i == 0 and j in (3, 4):
                        level = 7
                elif material == "tooth":
                    colors = ivory
                    level = (height-j if cut == 0 else j+1) + (face == 3) + (face == 1)*3
                elif material == "thorn":
                    level = 3 + noise + (face == 0)*2 + (i in (0, width-1))
                else:
                    level = 4 + noise - j*3//height + (i % 4 == 1)
                    if face == 0:
                        level += 1
                    if (material == "snout" and face == 1) or (material == "jaw" and face == 0):
                        colors = sap
                        level = 1 + noise + (edge > 0)*2 + (abs(i-width//2) == 1)*2
                        if j in (4, 5, 8) and i == 2:
                            level = 7
                    elif face >= 2 and ((material == "snout" and j == height-1)
                                       or (material == "jaw" and j == 0)):
                        colors, level = sap, 2 + noise
                put(x, y, colors, level)


for u, v, w, h, wound in [(0, 0, 9, 15, 0), (0, 30, 9, 21, None),
                          (64, 0, 8, 20, None), (64, 30, 8, 16, 1), (64, 60, 7, 20, None)]:
    box(u, v, w, h, w-2, cut=wound)
    box(u+4*w-4, v, w-2, h, w, cut=wound)

box(0, 90, 12, 8, 10, "skull")
box(44, 90, 9, 5, 11, "snout")
box(54, 108, 6, 4, 11, "ridge")
box(84, 90, 7, 3, 14, "jaw")
box(0, 108, 3, 8, 12, "sepal")
box(30, 108, 2, 6, 10, "sepal")
box(0, 60, 3, 1, 8, "tongue")
box(24, 60, 2, 4, 4, "sepal")
box(38, 60, 1, 3, 4, "sepal")
for shape in [(88, 109, 4, 2, 2), (88, 114, 2, 2, 1),
              (100, 109, 2, 2, 4), (100, 116, 1, 2, 3)]:
    box(*shape, "thorn")
box(112, 109, 2, 3, 2, "tooth")
box(121, 109, 1, 2, 1, "tooth")
box(112, 116, 1, 3, 1, "tooth", 0)

# Wrap each recessed eye around the cheek onto the front of the skull.
for start, step in [(9, -1), (22, 1)]:
    for j, row in enumerate(["00000", "32420", "40330", "22000", "0000"]):
        for i, c in enumerate(row):
            put(start+step*i, 101+j, eye, int(c), int(c) >= 2)
for start, step in [(10, 1), (21, -1)]:
    for j, row in enumerate(["0000", "3200", "4300", "2100", "0000"]):
        for i, c in enumerate(row):
            put(start+step*i, 101+j, eye, int(c), int(c) >= 2)
    for i, j in [(1, 1), (2, 2), (1, 2)]:
        put(59+step*(4-i), 101+j, bark, 0)

for name, image in [("head", skin), ("head_glow", glow), ("stump_burned", coal)]:
    image.save(OUT / f"hydra_{name}.png")
