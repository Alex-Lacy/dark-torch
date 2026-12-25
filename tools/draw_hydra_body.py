"""Draw the Mire Hydra's one body: the heads' bark and dry petals, and the red thing in the bud."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/netzach"
rng = Random(907)
skin, glow, coal = (Image.new("RGBA", (256, 256)) for _ in range(3))


def palette(colors):
    return [tuple(bytes.fromhex(c)) + (255,) for c in colors.split()]


bark = palette("1c211d 232921 343c30 48523e 626849 80835b 9c9968 bbb27d")
petal = palette("30241f 49312a 644039 875345 a36b50 c48c62 e4b779 ffdf9d")
sap = palette("300e12 550d19 821421 b01b26 dd302c fa5741 ff9372 ffd6a3")
ash = palette("090909 141414 201f1d 302f29 48443b 625d50")


def box(u, v, w, h, d, material):
    """Every face of a box. Faces in the texture run top, bottom, then round from its left."""
    for face, (a, b, wide, high) in enumerate([(d, 0, w, d), (d + w, 0, w, d), (0, d, d, h), (d, d, w, h), (d + w, d, d, h), (2 * d + w, d, w, h)]):
        grain, crack = [rng.choice([-1, 0, 0, 1]) for _ in range(wide)], [rng.randrange(wide) for _ in range(1 + wide // 12)]
        for j in range(high):
            crack = [(c + rng.choice([-1, 0, 0, 1])) % wide for c in crack]
            if j % 3 == 2: grain[rng.randrange(wide)] = rng.randint(-1, 2)
            for i in range(wide):
                n, edge = rng.choice([-1, 0, 0, 0, 1]), min(i, wide - 1 - i, j, high - 1 - j)
                colors, lit = bark, False
                if material in ("bark", "root"):
                    # Long ribs over a swelling that catches the light along its top and goes dark into the mud.
                    level = 4 + grain[i] + n + (i % 7 == 3) - (i % 7 == 0)
                    if face >= 2: level += (j < 2) * 2 - (j > high * 0.6) - (j > high * 0.85)
                    if i in crack: level = 1
                    # Old scars, where something was cut off before you came.
                    if material == "bark" and face in (3, 5) and wide > 20 and (i - 8) ** 2 + (j - 6) ** 2 * 1.6 < 9: colors, level = petal, 1 + ((i - 8) ** 2 + (j - 6) ** 2 * 1.6 > 4) * 2 + n
                elif material == "collar":
                    ring = max(abs(i - wide / 2 + 0.5), abs(j - high / 2 + 0.5))
                    if face == 0: colors, level = (sap, 1 + int(ring / 1.8) + n) if ring < 5 else (bark, 5 + n)
                    else: level = 3 + n
                elif material in ("sepal", "lip"):
                    # The heads' own hide, lapped like scales: a rib up the middle, dry and pale at the margins, dark where the next one covers it.
                    rib = abs(i - wide / 2 + 0.5)
                    level = 4 + n + (rib < 1) * 2 - (int(rib + j * 0.8) % 5 == 0) - (j > high * 0.7) * 2
                    level += (edge == 0) * 2
                    if j < (2 if edge else 4) or high < 9 and j < high * 0.6 and rng.random() < 0.6: colors, level = petal, 3 + n + (edge == 0) * 2
                    # Inside it's flesh.
                    if face == 5: colors, level = sap, 2 + n + (rib < 1) * 2
                elif material == "claw": colors, level = petal, 7 - i // 2 - j + n
                elif material == "thorn": colors, level = petal, 6 - j * 3 // high + n
                elif material == "core":
                    vein = abs((i + rng.choice([0, 0, 1]) + j // 3) % 9 - 4)
                    colors, level, lit = sap, 1 + (vein < 1) * 3 + (vein == 1) + n, vein < 1
                else:
                    r = max(abs(i - wide / 2 + 0.5), abs(j - high / 2 + 0.5)) if face == 0 else 9
                    colors, level, lit = sap, max(2, 7 - int(r)) + n if face == 0 else 3 + (i % 4 == 1) * 2 + n, True
                c = colors[max(0, min(level, len(colors) - 1))]
                at = (u + a + i, v + b + j)
                skin.putpixel(at, c)
                if lit and level > 2: glow.putpixel(at, c)
                coal.putpixel(at, ash[max(0, min(5, 0 if i in crack or (j % 6 == 4 and i < crack[0]) else 2 + n + (edge == 0)))])


for shape in (
    (136, 40, 31, 12, 27, 'bark'),
    (0, 56, 31, 12, 27, 'bark'),
    (56, 161, 24, 8, 6, 'bark'),
    (56, 175, 24, 8, 6, 'bark'),
    (0, 161, 14, 3, 14, 'collar'),
    (0, 0, 24, 14, 24, 'core'),
    (62, 113, 12, 8, 12, 'heart'),
    (0, 139, 28, 18, 4, 'sepal'),
    (64, 139, 28, 18, 4, 'sepal'),
    (62, 95, 18, 8, 3, 'sepal'),
    (0, 126, 18, 8, 3, 'sepal'),
    (116, 65, 8, 6, 2, 'sepal'),
    (42, 126, 8, 6, 2, 'sepal'),
    (172, 139, 22, 18, 3, 'sepal'),
    (128, 160, 22, 18, 3, 'sepal'),
    (216, 14, 12, 9, 2, 'sepal'),
    (216, 25, 12, 9, 2, 'sepal'),
    (244, 8, 4, 6, 1, 'sepal'),
    (244, 15, 4, 6, 1, 'sepal'),
    (222, 139, 10, 7, 2, 'lip'),
    (222, 148, 10, 7, 2, 'lip'),
    (244, 0, 3, 5, 3, 'thorn'),
    (244, 22, 2, 4, 2, 'thorn'),
    (136, 0, 14, 14, 26, 'bark'),
    (184, 79, 10, 10, 22, 'bark'),
    (178, 160, 14, 6, 14, 'bark'),
    (216, 0, 4, 4, 10, 'bark'),
    (116, 56, 2, 3, 6, 'claw'),
    (116, 79, 16, 16, 18, 'bark'),
    (0, 95, 13, 13, 18, 'bark'),
    (184, 111, 10, 10, 18, 'bark'),
    (126, 113, 7, 7, 18, 'bark'),
    (128, 138, 4, 4, 18, 'bark'),
): box(*shape)
skin.save(OUT / "hydra_body.png")
glow.save(OUT / "hydra_body_glow.png")
coal.save(OUT / "hydra_body_burned.png")
