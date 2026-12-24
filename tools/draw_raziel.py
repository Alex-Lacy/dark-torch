#!/usr/bin/env python3
"""Draws the Book of Raziel's placeholder textures: python3 tools/draw_raziel.py (needs Pillow). Run by hand; its pictures are committed."""
import os
import random

from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
TEXTURES = os.path.join(HERE, '../src/main/resources/assets/darktorch_raziel/textures')
DARK, MID, BLUE, EDGE, LETTER = (13, 26, 63), (22, 48, 107), (42, 85, 168), (95, 147, 224), (169, 208, 255)
rnd = random.Random(72)


def save(img, name):
    # Everything in block/ shares one sheet with every block in the game, and a side under 16 would blur them all less with distance.
    if name.startswith('block/') and min(img.size) < 16:
        raise SystemExit(f'{name} is too small for the block sheet: {img.size}')
    path = os.path.join(TEXTURES, name + '.png')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def shade(c, by):
    return tuple(max(0, min(255, round(v * by))) for v in c)


def sapphire(w, h, edge=True):
    """Deep blue stone with slanting facets, lighter along the edge."""
    img = Image.new('RGBA', (w, h))
    for y in range(h):
        for x in range(w):
            c = MID if (x + y * 2) // 7 % 3 else DARK
            img.putpixel((x, y), shade(c, rnd.uniform(0.92, 1.1)) + (255,))
    if edge:
        d = ImageDraw.Draw(img)
        d.rectangle((0, 0, w - 1, h - 1), outline=BLUE + (255,))
        d.line((0, 0, w - 1, 0), fill=EDGE + (255,))
    return img


def mark(d, x, y, colour):
    """One tiny letter, 3 by 4: strokes that mean nothing."""
    for stroke in rnd.sample([((0, 0), (2, 0)), ((0, 0), (0, 3)), ((2, 0), (2, 3)), ((0, 3), (2, 3)), ((1, 0), (1, 3)), ((0, 2), (2, 2))], 3):
        d.line([(x + px, y + py) for px, py in stroke], fill=colour)


# The tablet, 10 by 12, on a 16 by 16 sheet: face at 0,0, sides at 10,0.
tablet = Image.new('RGBA', (16, 16), DARK + (255,))
tablet.paste(sapphire(10, 12), (0, 0))
tablet.paste(sapphire(3, 12), (10, 0))
save(tablet, 'block/tablet')

# Its letters: the face twice over, one above the other, so that they can run.
letters = Image.new('RGBA', (32, 80), (0, 0, 0, 0))
d = ImageDraw.Draw(letters)
for y in range(0, 36, 6):
    for col in range(rnd.randint(6, 8)):
        if rnd.random() < 0.88:
            mark(d, col * 4, y + 1, LETTER + (rnd.randint(150, 255),))
letters.paste(letters.crop((0, 0, 32, 40)), (0, 40))
save(letters, 'entity/raziel/letters')

# The foot: pale worked stone.
foot = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        foot.putpixel((x, y), shade((112, 122, 128), rnd.uniform(0.86, 1.06) * (0.8 if x in (0, 15) or y in (0, 15) else 1)) + (255,))
save(foot, 'block/foot')

# The rings: sapphire with a bright edge and a few letters.
ring = Image.new('RGBA', (32, 4), BLUE + (255,))
d = ImageDraw.Draw(ring)
d.line((0, 0, 31, 0), fill=LETTER + (255,))
d.line((0, 3, 31, 3), fill=EDGE + (255,))
for x in range(0, 32, 4):
    d.point((x + rnd.randint(0, 2), rnd.randint(1, 2)), fill=LETTER + (255,))
save(ring, 'entity/raziel/ring')

# The eye (left) and its pupil (right). Amber on blue, never red: red means "about to fire" on Abaddon.
S = 32
eye = Image.new('RGBA', (S * 2, S), (0, 0, 0, 0))
for y in range(S):
    for x in range(S):
        dx, dy = (x + 0.5) / S * 2 - 1, (y + 0.5) / S * 2 - 1
        lid = 0.62 * (1 - dx * dx)
        if abs(dy) > lid:
            continue
        r = (dx * dx + dy * dy) ** 0.5
        rim = lid - abs(dy) < 0.09
        c = EDGE if rim else (255, 214, 120) if 0.40 < r < 0.47 else shade((255, 176, 48), 1.05 - 0.5 * r) if r < 0.47 else (205, 224, 255) if r < 0.8 else EDGE
        eye.putpixel((x, y), tuple(c) + (255,))
        if not rim and (dx / 0.13) ** 2 + (dy / 0.36) ** 2 < 1:
            eye.putpixel((x + S, y), DARK + (255,))
save(eye, 'entity/raziel/eye')

# The item, flat: a tablet with letters, and the eye above it.
item = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
item.paste(sapphire(10, 9), (3, 6))
d = ImageDraw.Draw(item)
for y in (8, 10, 12):
    for x in range(5, 12, 2):
        d.point((x, y), fill=LETTER + (255,))
d.ellipse((3, 0, 12, 5), outline=EDGE + (255,))
d.rectangle((6, 2, 9, 3), fill=(255, 176, 48, 255))
d.line((7, 2, 7, 3), fill=DARK + (255,))
save(item, 'item/book_of_raziel')

# The screen: the same tablet, 304 by 216 on a 512 by 256 sheet.
W, H = 304, 216
panel = Image.new('RGBA', (512, 256), (0, 0, 0, 0))
d = ImageDraw.Draw(panel)
for y in range(H):
    for x in range(W):
        facet = ((x + y * 2) // 90 + (x - y) // 120) % 3
        c = shade(DARK, (1.0, 1.12, 0.9)[facet] * (1.1 - 0.25 * y / H))
        panel.putpixel((x, y), c + (244,))
for i, c in enumerate((shade(DARK, 0.6), EDGE, BLUE, MID)):
    d.rectangle((i, i, W - 1 - i, H - 1 - i), outline=c + (255,))
for x, y in ((0, 0), (W - 1, 0), (0, H - 1), (W - 1, H - 1)):
    panel.putpixel((x, y), (0, 0, 0, 0))
for y in (22, H - 40):
    d.line((12, y, W - 13, y), fill=BLUE + (255,))
    d.line((40, y, W - 41, y), fill=EDGE + (255,))
# Faint letters cut down both margins.
for y in range(28, H - 48, 7):
    mark(d, 7, y, BLUE + (150,))
save(panel, 'gui/tablet')

# The machine's screen: dark glass in an old brass-edged case, with keys and sockets for three lamps under it. The writing
# goes just where it does on the tablet; the case is 24 taller.
TALL = H + 24
METAL, BRASS, GLASS = (27, 29, 34), (107, 88, 40), (6, 14, 40)
case = Image.new('RGBA', (512, 256), (0, 0, 0, 0))
d = ImageDraw.Draw(case)
d.rounded_rectangle((0, 0, W - 1, TALL - 1), 5, fill=METAL + (255,), outline=shade(BRASS, 0.6) + (255,))
d.rounded_rectangle((1, 1, W - 2, TALL - 2), 4, outline=BRASS + (255,))
for i in range(260):
    x, y = rnd.randint(4, W - 5), rnd.randint(4, TALL - 5)
    d.point((x, y), fill=shade(METAL, rnd.uniform(0.8, 1.25)) + (255,))
d.rounded_rectangle((6, 6, W - 7, H - 1), 6, fill=(8, 9, 12, 255))
for y in range(7, H - 1):
    for x in range(7, W - 7):
        if case.getpixel((x, y))[:3] != (8, 9, 12):
            continue
        # Lit from the middle, with a darker line every other row.
        far = ((x - W / 2) / (W / 2)) ** 2 + ((y - H / 2) / (H / 2)) ** 2
        case.putpixel((x, y), shade(GLASS, (1.9 - 0.8 * min(1, far)) * (0.88 if y % 2 else 1)) + (255,))
for y in (22, H - 40):
    d.line((14, y, W - 15, y), fill=BLUE + (255,))
x = 62
for w in (14, 14, 14, 14, 60, 14, 14, 14, 14):
    d.rectangle((x, H + 3, x + w - 3, H + 8), fill=(38, 41, 48, 255), outline=shade(BRASS, 0.8) + (255,))
    x += w + 1
save(case, 'gui/terminal')
