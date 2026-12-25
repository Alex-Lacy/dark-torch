"""Paint the Astrologer's unfolded cubes in model order."""
from pathlib import Path
from random import Random

from PIL import Image

# u, v, width, height, depth, material
cubes = [
    (0, 0, 9, 7, 7, 'ink'),
    (32, 0, 8, 14, 6, 'fold'),
    (60, 0, 12, 9, 8, 'mantle'),
    (100, 0, 11, 3, 9, 'gold'),
    (140, 0, 10, 4, 7, 'ink'),
    (174, 0, 14, 6, 9, 'fold'),
    (220, 0, 5, 4, 1, 'gold'),
    (232, 0, 3, 9, 1, 'bib'),
    (240, 0, 4, 7, 4, 'skin'),
    (0, 20, 9, 8, 8, 'face'),
    (34, 20, 6, 4, 5, 'jaw'),
    (56, 20, 1, 3, 2, 'bone'),
    (62, 20, 10, 9, 8, 'ink'),
    (98, 20, 11, 2, 9, 'gold'),
    (138, 20, 8, 3, 6, 'mantle'),
    (166, 20, 2, 5, 4, 'gold'),
    (178, 20, 1, 6, 2, 'gold'),
    (184, 20, 2, 5, 4, 'gold'),
    (196, 20, 1, 6, 2, 'gold'),
    (202, 20, 6, 12, 8, 'fold'),
    (0, 40, 7, 9, 9, 'mantle'),
    (32, 40, 6, 9, 8, 'ink'),
    (60, 40, 7, 6, 9, 'hem'),
    (92, 40, 3, 3, 4, 'skin'),
    (106, 40, 4, 2, 7, 'boot'),
    (128, 40, 5, 20, 2, 'fold'),
    (142, 40, 4, 12, 1, 'hem'),
    (152, 40, 6, 10, 6, 'mantle'),
    (176, 40, 7, 6, 7, 'hem'),
    (204, 40, 3, 8, 3, 'skin'),
    (216, 40, 4, 2, 4, 'gold'),
    (0, 62, 6, 12, 8, 'fold'),
    (28, 62, 7, 9, 9, 'mantle'),
    (60, 62, 6, 9, 8, 'ink'),
    (88, 62, 7, 6, 9, 'hem'),
    (120, 62, 3, 3, 4, 'skin'),
    (134, 62, 4, 2, 7, 'boot'),
    (156, 62, 5, 20, 2, 'fold'),
    (170, 62, 4, 9, 1, 'hem'),
    (180, 62, 6, 10, 6, 'mantle'),
    (204, 62, 7, 6, 7, 'hem'),
    (232, 62, 3, 4, 3, 'skin'),
    (0, 84, 4, 2, 4, 'gold'),
    (16, 84, 3, 15, 3, 'skin'),
    (28, 84, 4, 3, 4, 'gold'),
    (44, 84, 2, 7, 1, 'bone'),
    (50, 84, 5, 5, 2, 'skin'),
    (64, 84, 1, 4, 1, 'bone'),
    (68, 84, 1, 2, 1, 'skin'),
    (72, 84, 1, 2, 1, 'bone'),
    (76, 84, 1, 3, 1, 'skin'),
    (80, 84, 1, 2, 1, 'bone'),
    (84, 84, 1, 4, 1, 'skin'),
    (88, 84, 1, 3, 1, 'bone'),
    (92, 84, 2, 2, 2, 'star'),
    (100, 84, 1, 3, 1, 'skin'),
    (104, 84, 1, 2, 1, 'bone'),
    (108, 84, 4, 8, 4, 'fold'),
    (124, 84, 5, 2, 5, 'gold'),
    (144, 84, 4, 4, 4, 'skin'),
    (160, 84, 3, 3, 1, 'bone'),
    (168, 84, 2, 32, 2, 'gold'),
    (176, 84, 3, 3, 3, 'bronze'),
    (188, 84, 4, 3, 4, 'bronze'),
    (204, 84, 2, 6, 2, 'gold'),
    (212, 84, 2, 6, 2, 'gold'),
    (220, 84, 4, 2, 3, 'bronze'),
]
colors = {
    'ink': '27343b', 'fold': '435860', 'mantle': '586e72', 'hem': '394952',
    'bib': '252c30', 'skin': '978978', 'bone': 'c0ae92', 'gold': 'ae7942',
    'bronze': '795132', 'face': 'beac92', 'jaw': 'ab927a', 'boot': '45382f',
}
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)
skin_pixels = skin.load()
glow_pixels = glow.load()
rng = Random(173)


def pixel(mat, x, y, w, h, front):
    noise = rng.randrange(-8, 9)
    tone = noise - (13 if y == 0 else 0)
    if mat in ('mantle', 'fold', 'ink', 'hem'):
        tone += [-15, -4, 10, 5][x % 4] - int(17 * y / h)
        if mat == 'hem':
            if y == h - 2 or (y == h - 3 and x % 4 == 1):
                mat = 'gold'
                tone = noise
            elif y == h - 4 and x % 4 == 1:
                mat = 'bone'
        elif mat == 'mantle' and y == h - 2 - min(x, w - x - 1):
            tone += 24
    elif mat == 'bib':
        if abs(x - 1) == abs(y - 3) or x == 1 and y > 5:
            mat = 'gold'
    elif mat == 'gold' and front and w == 5 and h == 4:
        if abs(x - 2) + abs(y - 1.5) < 2:
            mat = 'ink' if x == 2 else 'bronze'
    elif mat in ('gold', 'bronze'):
        tone += 28 if y == 0 else -32 if y == h - 1 else 0
        if h > 8:
            tone += 19 if x == 0 else -20
            if y % 7 == 0:
                mat = 'bronze'
    elif mat == 'face' and front:
        dx = abs(x - 4)
        if 1 <= dx <= 3 and 2 <= y <= 4:
            return (17, 15, 13) if dx == 2 or y == 3 else (52, 39, 31)
        if y >= 5 and dx == 2:
            return (72, 49, 36)
        if dx == 4 or y == 1:
            tone -= 40
    elif mat == 'jaw' and front and x in range(1, 5):
        if y in (1, 2) and x in (2, 3):
            return (39, 28, 24)
    elif mat in ('bone', 'skin'):
        tone += 10 if x == 1 else -10
    return tuple(max(0, min(255, c + tone)) for c in bytes.fromhex(colors[mat]))


for u, v, w, h, d, material in cubes:
    faces = [(d, 0, w, d), (d + w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d + w, d, d, h), (2 * d + w, d, w, h)]
    for index, (a, b, width, height) in enumerate(faces):
        for i in range(width):
            for j in range(height):
                pos = u + a + i, v + b + j
                if material == 'star':
                    glow_pixels[pos] = skin_pixels[pos] = (255, 255, 255, 255)
                else:
                    skin_pixels[pos] = pixel(material, i, j, width, height, index == 3) + (255,)

folder = Path('src/main/resources/assets/darktorch/textures/entity/chokmah')
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / 'astrologer.png')
glow.save(folder / 'astrologer_glow.png')
