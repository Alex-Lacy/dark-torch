"""Draws the stand-in stone angel: carved cream stone with folds, and the gold in its seams as a layer of its own."""
from pathlib import Path
from random import Random
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/tiferet'
STONE = [tuple(bytes.fromhex(c)) + (255,) for c in ('8d7a58', 'a8936a', 'c0ab80', 'd2c096', 'e2d3ad', 'f0e5c8')]
GOLD = [tuple(bytes.fromhex(c)) + (255,) for c in ('9c6f22', 'c9942f', 'efc35a', 'ffe9a2')]
# u, v, wide, high, deep, how it's carved
BOXES = [(0, 0, 12, 14, 10, 'fold'), (0, 26, 14, 12, 12, 'fold'), (56, 0, 12, 16, 8, 'chest'), (56, 26, 13, 3, 9, 'belt'), (104, 0, 8, 9, 8, 'face'), (104, 20, 9, 9, 8, 'hair'), (140, 0, 4, 2, 4, 'plain'),
         (140, 10, 12, 1, 1, 'gold'), (140, 14, 1, 11, 1, 'gold'), (160, 0, 5, 6, 6, 'plate'), (160, 14, 4, 13, 5, 'fold'), (184, 0, 3, 3, 3, 'plain'), (0, 52, 10, 8, 2, 'feather'), (26, 52, 5, 34, 1, 'feather'), (38, 52, 5, 34, 1, 'feather'),
         (200, 0, 2, 7, 2, 'gold'), (200, 10, 12, 2, 2, 'gold'), (230, 0, 3, 34, 1, 'blade'), (240, 0, 1, 62, 1, 'plain'), (200, 16, 4, 9, 1, 'blade'), (246, 0, 1, 34, 1, 'gold'), (200, 28, 5, 5, 5, 'gold'), (250, 0, 1, 14, 1, 'gold'),
         (200, 40, 5, 5, 5, 'gold'), (64, 52, 14, 34, 2, 'shield'), (98, 52, 1, 14, 2, 'gold'), (106, 52, 1, 13, 2, 'plain'), (114, 52, 1, 38, 1, 'gold')]
im, glow, rnd = Image.new('RGBA', (256, 128)), Image.new('RGBA', (256, 128)), Random(6)


def put(x, y, t, ramp=STONE):
    if 0 <= x < 256 and 0 <= y < 128: im.putpixel((x, y), ramp[max(0, min(len(ramp) - 1, t))])


def seam(x, y, t=2):
    if 0 <= x < 256 and 0 <= y < 128: glow.putpixel((x, y), GOLD[t]); im.putpixel((x, y), GOLD[max(0, t - 1)])


for u, v, w, h, d, kind in BOXES:
    faces = {'top': (u + d, v, w, d), 'under': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    for name, (x0, y0, fw, fh) in faces.items():
        for y in range(fh):
            for x in range(fw):
                t = {'top': 5, 'under': 1, 'front': 4, 'back': 3}.get(name, 3) - (rnd.random() < 0.22) + (rnd.random() < 0.08)
                tall = name not in ('top', 'under')
                if kind == 'fold' and tall: t += (0, -1, -2, 0, 1)[(x + (y // 5) % 2) % 5]
                if kind == 'feather' and tall: t += -2 if y % 6 == 5 and x % 3 != 1 else 1 if x == w // 2 else 0
                if kind == 'hair' and tall: t = 2 + (x * 2 + y) % 3
                if kind == 'chest' and tall: t += -1 if x in (0, fw - 1) or y == fh // 2 else 0
                if kind in ('gold',): put(x0 + x, y0 + y, 1 + (rnd.random() < 0.5) + (name in ('front', 'top')), GOLD); glow.putpixel((min(255, x0 + x), min(127, y0 + y)), GOLD[2]); continue
                if kind == 'blade': t = 5 if x == 0 else 3
                if kind == 'shield' and name == 'front':
                    a, b = abs(x - fw / 2 + 0.5), abs(y - fh / 2 + 0.5)
                    t = 5 if x in (0, fw - 1) or y in (0, fh - 1) else 3 + (a < 1 or b < 1)
                put(x0 + x, y0 + y, t)
    x0, y0, fw, fh = faces['front']
    if kind == 'face':
        for x in range(8):
            for y in range(9): put(x0 + x, y0 + y, 5 if 1 <= x <= 6 and y > 2 else 3)
        for x in (1, 2, 5, 6): put(x0 + x, y0 + 4, 1); seam(x0 + x, y0 + 5, 3)
        for y in (5, 6): put(x0 + 3, y0 + y, 3); put(x0 + 4, y0 + y, 4)
        for x in (3, 4): put(x0 + x, y0 + 7, 2)
    if kind == 'chest':
        for y in range(3, 15): seam(x0 + 5 + (y // 4) % 2, y0 + y, 2 if y % 5 else 3)
        for x in range(2, 10): seam(x0 + x, y0 + 5 + abs(x - 6) // 2, 2)
    if kind == 'belt':
        for x in range(2 * (w + d)): seam(u + x, y0 + 1, 2 if x % 4 else 3)
    if kind == 'shield':
        for y in range(4, 30): seam(x0 + 6, y0 + y, 2); seam(x0 + 7, y0 + y, 3)
        for x in range(2, 12): seam(x0 + x, y0 + 12, 2)
    if kind == 'fold' and h > 11:
        for k, x in enumerate(range(2, 2 * (w + d), 7)):
            for y in range(2 + k % 3, h - k % 4): seam(u + x + (y // 4) % 2, y0 + y, 1 if y % 3 else 2)
    if kind == 'feather' and h > 20:
        for y in range(2, h - 2):
            if y % 6 < 4: seam(x0 + 2, y0 + y, 2); seam(u + 2 * d + w + 2, y0 + y, 2)
OUT.mkdir(parents=True, exist_ok=True)
im.save(OUT / 'malach.png'); glow.save(OUT / 'malach_glow.png')
