"""Paint the Shelver atlas. Each entry gives u, v, width, height, depth and material."""
from pathlib import Path
from random import Random

from PIL import Image

rng = Random(801)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
boxes = [
    (0, 0, 4, 16, 12, 'wood'),
    (32, 0, 4, 16, 12, 'wood'),
    (64, 0, 24, 12, 14, 'clay'),
    (140, 0, 10, 11, 12, 'clay'),
    (184, 0, 10, 11, 12, 'clay'),
    (0, 28, 26, 4, 16, 'wood'),
    (84, 28, 26, 4, 16, 'wood'),
    (168, 28, 22, 17, 2, 'wood'),
    (0, 48, 10, 8, 11, 'clay'),
    (42, 48, 6, 11, 8, 'wood'),
    (70, 48, 10, 8, 11, 'clay'),
    (112, 48, 6, 11, 8, 'wood'),
    (140, 48, 20, 6, 12, 'kiln'),
    (204, 48, 8, 10, 8, 'wood'),
    (0, 67, 10, 4, 14, 'kiln'),
    (48, 67, 8, 10, 8, 'clay'),
    (80, 67, 8, 10, 8, 'wood'),
    (112, 67, 10, 4, 14, 'kiln'),
    (160, 67, 8, 10, 8, 'clay'),
    (0, 85, 24, 2, 15, 'wood'),
    (78, 85, 9, 6, 10, 'kiln'),
    (116, 85, 9, 6, 10, 'kiln'),
    (154, 85, 3, 7, 9, 'teal'),
    (178, 85, 3, 7, 9, 'red'),
    (202, 85, 5, 12, 3, 'clay'),
    (218, 85, 8, 5, 10, 'kiln'),
    (0, 102, 6, 9, 6, 'kiln'),
    (24, 102, 5, 12, 3, 'clay'),
    (40, 102, 8, 5, 10, 'kiln'),
    (76, 102, 6, 9, 6, 'kiln'),
    (100, 102, 3, 6, 9, 'red'),
    (124, 102, 3, 6, 9, 'ochre'),
    (148, 102, 3, 6, 9, 'teal'),
    (172, 102, 26, 1, 14, 'teal'),
    (0, 117, 26, 1, 14, 'teal'),
    (80, 117, 24, 1, 14, 'red'),
    (156, 117, 24, 1, 14, 'red'),
    (0, 132, 26, 1, 14, 'ochre'),
    (80, 132, 26, 1, 14, 'ochre'),
    (160, 132, 23, 1, 14, 'red'),
    (0, 147, 23, 1, 14, 'red'),
    (74, 147, 25, 1, 14, 'teal'),
    (152, 147, 25, 1, 14, 'teal'),
    (0, 162, 22, 1, 14, 'red'),
    (72, 162, 22, 1, 14, 'red'),
    (144, 162, 20, 2, 12, 'kiln'),
    (0, 177, 24, 2, 12, 'pages'),
    (72, 177, 22, 2, 12, 'pages'),
    (140, 177, 24, 2, 12, 'pages'),
    (0, 191, 21, 2, 12, 'pages'),
    (66, 191, 23, 2, 12, 'pages'),
    (136, 191, 20, 2, 12, 'pages'),
    (200, 191, 4, 5, 8, 'clay'),
    (224, 191, 4, 5, 8, 'clay'),
    (0, 205, 6, 5, 7, 'clay'),
    (26, 205, 6, 5, 7, 'clay'),
    (52, 205, 22, 9, 2, 'kiln'),
    (100, 205, 9, 6, 4, 'clay'),
    (126, 205, 6, 5, 5, 'clay'),
    (148, 205, 9, 6, 4, 'clay'),
    (174, 205, 6, 5, 5, 'clay'),
    (196, 205, 6, 7, 1, 'aleph'),
    (210, 205, 6, 7, 1, 'mem'),
    (224, 205, 6, 7, 1, 'tav'),
    (0, 217, 16, 4, 3, 'clay'),
    (38, 217, 4, 2, 4, 'kiln'),
    (54, 217, 4, 2, 4, 'kiln'),
    (70, 217, 4, 4, 1, 'paper'),
    (80, 217, 4, 4, 1, 'paper'),
    (90, 217, 26, 2, 1, 'teal'),
    (144, 217, 24, 2, 1, 'red'),
    (194, 217, 26, 2, 1, 'ochre'),
    (0, 224, 23, 2, 1, 'red'),
    (48, 224, 25, 2, 1, 'teal'),
    (100, 224, 22, 2, 1, 'red'),
]

colors = {
    "clay": (166, 85, 57), "kiln": (110, 54, 41), "paper": (226, 195, 135),
    "wood": (83, 45, 32), "pages": (197, 165, 110),
    "teal": (43, 91, 83), "red": (135, 44, 32), "ochre": (172, 107, 43),
    "aleph": (84, 39, 29), "mem": (84, 39, 29), "tav": (84, 39, 29),
}


def shade(rgb, amount):
    return tuple(max(0, min(255, c + amount)) for c in rgb)


for u, v, w, h, d, material in boxes:
    base = colors[material]
    for a, b, width, height in [
        (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
        (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
    ]:
        # Paired dark and light crescents from pressing wet clay.
        cx = rng.randrange(width)
        cy = rng.randrange(height)
        for y in range(height):
            for x in range(width):
                p = (u+a+x, v+b+y)
                value = rng.choice([-10, -5, 0, 0, 4, 9])
                value += 15 if y == 0 else -19 if y == height-1 else 0
                if x == 0 or x == width-1:
                    value -= rng.choice([0, 7, 16])
                if material in ("clay", "kiln"):
                    ring = int(((x-cx)**2 + 2*(y-cy)**2)**0.5)
                    value += {1: -19, 2: 14, 4: -11, 5: 8}.get(ring, 0)
                    if rng.random() < .045:
                        value -= 30
                skin.putpixel(p, shade(base, value))
                if material == "wood":
                    grain = x if height > width else y
                    value += [-13, 4, 16, -6, 6][grain % 5]
                    skin.putpixel(p, shade(base, value))
                elif material == "pages":
                    skin.putpixel(p, shade(base, value - 12*(x % 3 == 0)))
                elif material in ("teal", "red", "ochre"):
                    if height == 2 and x in (2, 4, width-5, width-3):
                        skin.putpixel(p, shade((231, 171, 87), value))
                    if height >= 6 and y in (1, height-2):
                        skin.putpixel(p, shade((208, 141, 73), value))
                    if height == 2 and abs(x-width//2) < 4:
                        skin.putpixel(p, shade((94, 48, 28) if y else (187, 129, 64), value))

    glyphs = {
        "aleph": ["##..##", ".#..##", "..###.", ".###..", "##.##.", "##..##", "##...#"],
        "mem": ["#..##.", "######", ".##.##", ".#..##", "##..##", "##..##", "##.###"],
        "tav": ["######", "######", ".#..##", ".#..##", ".#..##", "##..##", "##..##"],
    }
    for y, row in enumerate(glyphs.get(material, [])):
        for x, mark in enumerate(row):
            if mark == "#":
                p = (u+d+x, v+d+y)
                ink = (255, 237, 145) if material == "aleph" else (255, 151, 52)
                skin.putpixel(p, ink)
                glow.putpixel(p, ink)

folder = Path("src/main/resources/assets/darktorch/textures/entity/hod")
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "shelver.png")
glow.save(folder / "shelver_glow.png")
