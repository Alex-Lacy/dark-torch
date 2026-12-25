"""Draws the Seraph's coal: the item's picture (16x16) and the skin of the coal it throws, cold and hot (64x32),
and the white ring round the view of whoever it has cleansed (256x256, stretched over the screen).
Run: python3 tools/draw_seraphs_coal.py"""
import random
from PIL import Image

RES = 'src/main/resources/assets/darktorch/textures/'
CRUST = ['#1c1114', '#2b181a', '#43211d']
FIRE = ['#8f2412', '#d2440f', '#f57a14', '#ffb52e', '#ffe98a', '#fffbe0']
# 0 to 2 crust, a to f fire from dull to white
ROWS = [
    '................',
    '.....0000.......',
    '...002b210......',
    '..01bdc1120.....',
    '..02cedb1b20....',
    '.01bdfec2cb10...',
    '.02112edbdc10...',
    '.0bcb1cdfd1b20..',
    '.0cedc2cec1cb0..',
    '.02ded1bcb2dc10.',
    '.012cb12b12ced0.',
    '..0111bcb112db0.',
    '..00bcdedb12b10.',
    '...002bcb20010..',
    '.....00000000...',
    '................',
]


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def shade(c):
    return rgb(CRUST[int(c)]) if c.isdigit() else rgb(FIRE['abcdef'.index(c)])


def item():
    img = Image.new('RGBA', (16, 16))
    for y, row in enumerate(ROWS):
        assert len(row) == 16, (y, len(row))
        for x, c in enumerate(row):
            if c != '.':
                img.putpixel((x, y), shade(c))
    return img


def skin(hot):
    """Crust broken by cracks that glow. Hot, the cracks have spread and the crust is what is left between them."""
    r = random.Random(6)
    w, h = 64, 32
    # Cracks are the borders between scattered cells.
    seeds = [(r.uniform(0, w), r.uniform(0, h)) for _ in range(34)]
    img = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            d = sorted(((min(abs(x - a), w - abs(x - a))) ** 2 + (min(abs(y - b), h - abs(y - b))) ** 2) ** .5 for a, b in seeds)
            edge = d[1] - d[0] + r.uniform(-.25, .25)
            if hot:
                i = 5 if edge < .5 else 4 if edge < 1.1 else 3 if edge < 1.8 else 2 if edge < 2.8 else 1
                c = FIRE[i]
            else:
                c = FIRE[3] if edge < .35 else FIRE[2] if edge < .9 else FIRE[1] if edge < 1.4 else FIRE[0] if edge < 1.9 else CRUST[2] if edge < 2.6 else CRUST[1 if r.random() < .7 else 0]
            img.putpixel((x, y), rgb(c))
    return img


def ring():
    """A thin halo close to the edge of the screen, and hardly any light outside it."""
    n = 256
    img = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            d = (abs(x / (n / 2 - .5) - 1) ** 3 + abs(y / (n / 2 - .5) - 1) ** 3) ** (1 / 3)
            line = max(0, 1 - abs(d - .955) / (.018 if d > .955 else .06)) ** 1.5
            wash = .16 * min(1, max(0, (d - .8) / .2))
            img.putpixel((x, y), (255, 252, 240, int(255 * min(1, line * .85 + wash))))
    return img


if __name__ == '__main__':
    item().save(RES + 'item/abyss/seraphs_coal.png')
    skin(False).save(RES + 'entity/gevurah/seraphs_coal.png')
    skin(True).save(RES + 'entity/gevurah/seraphs_coal_hot.png')
    ring().save(RES + 'gui/cleansed.png')
