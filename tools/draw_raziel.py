#!/usr/bin/env python3
"""Draws the Book of Raziel's textures: python3 tools/draw_raziel.py (needs Pillow). Run by hand; its pictures are committed."""
import math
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

# The screen: the same tablet, 304 by 216 on a 512 by 256 sheet. The writing sits over nearly all of it, so whatever lies
# under the text stays within a few shades of the stone.
W, H = 304, 216


def lerp(a, b, t):
    return tuple(round(p + (q - p) * t) for p, q in zip(a, b))


def etched(x, y):
    """How deep the great eye and its two rings are cut here, 0 to 1."""
    dx, dy = x - W / 2 + 0.5, y - 101.5
    r = math.hypot(dx, dy)
    lid = 30 * (1 - (dx / 58) ** 2)
    turned = (dx * 0.94 + dy * 0.34, dy * 0.94 - dx * 0.34)
    tilted = math.hypot(turned[0] / 76, turned[1] / 24)
    if abs(r - 70) < 1 or abs(r - 64) < 0.6:
        return 1
    if abs(tilted - 1) < 0.025 and abs(dy) > lid:
        return 0.8
    if abs(dx) < 58 and abs(abs(dy) - lid) < 1:
        return 1
    if abs(dy) < lid and (abs(r - 21) < 0.8 or (dx / 5) ** 2 + (dy / 17) ** 2 < 1):
        return 0.8
    return 0


def tablet_stone():
    """Cut faces meeting at ridges: each pixel belongs to its nearest of a few scattered points, and a ridge catches the light."""
    points = [(rnd.uniform(-20, W + 20), rnd.uniform(-20, H + 20), rnd.uniform(0.86, 1.2)) for _ in range(26)]
    img = Image.new('RGBA', (512, 256), (0, 0, 0, 0))
    for y in range(H):
        for x in range(W):
            near = sorted((math.hypot((x - px) * 0.8 + (y - py) * 0.5, (y - py) * 1.1), by) for px, py, by in points)[:2]
            by = near[0][1] * (1.12 - 0.3 * y / H)
            if near[1][0] - near[0][0] < 1.1:
                by += 0.22
            c = lerp(shade(DARK, by), BLUE, 0.17 * etched(x, y))
            img.putpixel((x, y), c + (246,))
    return img


def rune(d, x, y, colour):
    """A letter for the margin, 5 by 6, of the same kind as mark() makes."""
    for stroke in rnd.sample([((0, 0), (4, 0)), ((0, 0), (0, 5)), ((4, 0), (4, 5)), ((0, 5), (4, 5)), ((2, 0), (2, 5)), ((0, 3), (4, 3))], 3):
        d.line([(x + px, y + py) for px, py in stroke], fill=colour)


panel = tablet_stone()
d = ImageDraw.Draw(panel)
# The rim, lit from above: bright on top and left, deep on the other two, and cut across at the corners.
for i, (lit, dim) in enumerate(((shade(DARK, 0.5), shade(DARK, 0.4)), (EDGE, MID), (LETTER, BLUE), (BLUE, MID), (shade(DARK, 0.6), shade(DARK, 0.6)))):
    d.line((i, i, W - 1 - i, i), fill=lit + (255,))
    d.line((i, i, i, H - 1 - i), fill=lit + (255,))
    d.line((i, H - 1 - i, W - 1 - i, H - 1 - i), fill=dim + (255,))
    d.line((W - 1 - i, i, W - 1 - i, H - 1 - i), fill=dim + (255,))
for right in (0, 1):
    for low in (0, 1):
        for y in range(9):
            for x in range(9 - y):
                far = x + y
                c = (0, 0, 0, 0) if far < 4 else (shade(DARK, 0.5) if far == 4 else EDGE if far == 5 else BLUE if far < 8 else shade(DARK, 0.6)) + (255,)
                panel.putpixel((W - 1 - x if right else x, H - 1 - y if low else y), c)
# The two rules, brightest in the middle, with a small cut diamond at each end.
for y in (22, H - 40):
    for x in range(14, W - 14):
        t = 1 - abs(x - W / 2) / (W / 2 - 14)
        panel.putpixel((x, y), lerp(MID, EDGE, min(1, t * 2.2)) + (255,))
        panel.putpixel((x, y + 1), shade(DARK, 0.6) + (255,))
    for x in (14, W - 15):
        d.polygon(((x - 2, y), (x, y - 2), (x + 2, y), (x, y + 2)), fill=BLUE + (255,), outline=EDGE + (255,))
# Letters cut down the left margin, some still holding a little light. The scroll bar runs down the right one.
for y in range(30, H - 50, 9):
    rune(d, 6, y, lerp(MID, EDGE, rnd.uniform(0.1, 0.75)) + (255,))
save(panel, 'gui/tablet')

# The machine's screen: dark glass sunk in an old brass-bound case, with keys and three lamps under it. The writing goes just
# where it does on the tablet; the case is 24 taller. The game draws the lamps and their names, from x = 16 to about 245.
TALL = H + 24
METAL, BRASS, GLASS = (34, 36, 43), (124, 98, 42), (6, 14, 40)
SHINE, WORN = (201, 166, 84), (58, 44, 20)
case = Image.new('RGBA', (512, 256), (0, 0, 0, 0))
d = ImageDraw.Draw(case)
d.rounded_rectangle((0, 0, W - 1, TALL - 1), 5, fill=METAL + (255,), outline=WORN + (255,))
for y in range(2, TALL - 2):
    # Brushed sideways: each row has its own shade, and scratches run along it.
    row = rnd.uniform(0.86, 1.12)
    for x in range(2, W - 2):
        case.putpixel((x, y), shade(METAL, row * rnd.uniform(0.95, 1.05) * (1.2 - 0.4 * y / TALL)) + (255,))
d.rounded_rectangle((1, 1, W - 2, TALL - 2), 4, outline=BRASS + (255,))
d.rounded_rectangle((2, 2, W - 3, TALL - 3), 4, outline=shade(BRASS, 0.6) + (255,))
d.line((6, 1, W - 7, 1), fill=SHINE + (255,))
d.line((1, 6, 1, TALL - 40), fill=shade(SHINE, 0.85) + (255,))
# The glass, sunk behind a lip that is dark above and catches light below.
d.rounded_rectangle((5, 5, W - 6, H), 7, fill=shade(METAL, 0.4) + (255,))
d.line((12, H, W - 13, H), fill=shade(BRASS, 0.9) + (255,))
glass = Image.new('L', (W, TALL), 0)
ImageDraw.Draw(glass).rounded_rectangle((7, 7, W - 8, H - 2), 6, fill=255)
for y in range(H):
    for x in range(W):
        if not glass.getpixel((x, y)):
            continue
        # Lit from the middle, with a darker line every other row, and a pale slant of the room across the top left.
        far = ((x - W / 2) / (W / 2)) ** 2 + ((y - H / 2) / (H / 2)) ** 2
        by = (2.0 - 0.95 * min(1.25, far)) * (0.86 if y % 2 else 1)
        slant = x + y * 0.8
        by += 0.3 if 60 < slant < 96 or 104 < slant < 112 else 0
        case.putpixel((x, y), shade(GLASS, by) + (255,))
for y in (22, H - 40):
    for x in range(14, W - 14):
        case.putpixel((x, y), (BLUE if x % 24 != 14 else EDGE) + (255,))
    for x in range(14, W - 14, 24):
        case.putpixel((x, y + 1), BLUE + (255,))
# Brass corners, each held by a screw whose slot sits its own way.
for right in (0, 1):
    for low in (0, 1):
        for y in range(16):
            for x in range(16 - y):
                px, py = W - 1 - x if right else x, TALL - 1 - y if low else y
                if not case.getpixel((px, py))[3] or glass.getpixel((px, py)) or x + y > 13:
                    continue
                c = WORN if x + y == 13 or x == 0 or y == 0 else BRASS if low else lerp(BRASS, SHINE, 0.45 if x + y < 6 else 0.15)
                case.putpixel((px, py), c + (255,))
        cx, cy = W - 6 if right else 5, TALL - 6 if low else 5
        d.ellipse((cx - 2, cy - 2, cx + 2, cy + 2), fill=SHINE + (255,), outline=WORN + (255,))
        slot = ((-1, 0, 1, 0), (0, -1, 0, 1), (-1, -1, 1, 1), (-1, 1, 1, -1))[right * 2 + low]
        d.line((cx + slot[0], cy + slot[1], cx + slot[2], cy + slot[3]), fill=WORN + (255,))
# Keys with a lit top edge and a shadow under each, every one marked with a stroke.
x = 62
for i, w in enumerate((14, 14, 14, 14, 60, 14, 14, 14, 14)):
    d.rectangle((x - 1, H + 2, x + w - 2, H + 10), fill=(12, 13, 16, 255))
    d.rectangle((x, H + 3, x + w - 3, H + 8), fill=(66, 70, 82, 255))
    d.line((x, H + 3, x + w - 3, H + 3), fill=(122, 128, 146, 255))
    d.line((x, H + 8, x + w - 3, H + 8), fill=(40, 43, 52, 255))
    if w == 14:
        for stroke in rnd.sample([((0, 0), (3, 0)), ((0, 0), (0, 2)), ((3, 0), (3, 2)), ((0, 2), (3, 2))], 2):
            d.line([(x + 4 + px, H + 5 + py) for px, py in stroke], fill=(169, 176, 196, 255))
    x += w + 1
# Right of the lamps: a brass plate with the maker's letters.
d.rectangle((256, H + 12, 287, H + 19), fill=BRASS + (255,), outline=WORN + (255,))
d.line((257, H + 12, 286, H + 12), fill=SHINE + (255,))
for i in range(6):
    mark(d, 259 + i * 4 + i // 3 * 3, H + 14, WORN + (255,))
save(case, 'gui/terminal')
