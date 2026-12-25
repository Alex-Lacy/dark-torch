"""Paints what Gevurah's court writes on the floor: the Accuser's marks, his brands, and the fire that rises from them.
Run from the repository: python3 tools/draw_court_marks.py"""
import math
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/entity/gevurah')
FRAMES = 15
SCALES = ['.....#.....', '....###....', '.#########.', '.#...#...#.', '#.#..#..#.#', '#.#..#..#.#', '###..#..###', '.....#.....', '.....#.....', '....###....', '..#######..']


def rgba(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (max(0, min(255, int(a))),)


def letters(im, n, r, count, colour, seed):
    """Small marks standing round a circle, like a sentence nobody can read."""
    rand = Random(seed)
    c = (n - 1) / 2
    for k in range(count):
        a = k * math.tau / count
        cx, cy = c + math.cos(a) * r, c + math.sin(a) * r
        shape = [(dx, dy) for dx in (-1, 0, 1) for dy in (-1, 0, 1) if rand.random() < 0.55]
        for dx, dy in shape:
            im.putpixel((round(cx) + dx, round(cy) + dy), rgba(colour, 235))


def mark(name, n, wrath=False):
    """A seal under your feet. The bright ring closes on the middle, and when it gets there the fire comes."""
    line, lit, hot = ('ff1f3d', 'ff6a6a', 'ffffff') if wrath else ('e0281a', 'ff6a2a', 'ffd98a')
    sheet = Image.new('RGBA', (n, n * FRAMES))
    c, big = (n - 1) / 2, n / 2 - (3 if wrath else 0.4)
    for f in range(FRAMES):
        im = Image.new('RGBA', (n, n))
        done = f / (FRAMES - 1)
        close = (big - 2) * (1 - done)
        for y in range(n):
            for x in range(n):
                dx, dy = x - c, y - c
                d = math.hypot(dx, dy)
                if wrath and big < d < big + 3 and math.cos(math.atan2(dy, dx) * 16) > 0.55 + (d - big) * 0.14:
                    im.putpixel((x, y), rgba(line))             # thorns on its rim: this one follows
                if d > big:
                    continue
                if d > big - 2:
                    im.putpixel((x, y), rgba(lit if done > 0.6 else line))
                elif d > close:
                    im.putpixel((x, y), rgba(hot if d < close + 1.5 else line, 255 if d < close + 1.5 else 90 + 110 * done))
                else:
                    im.putpixel((x, y), rgba('1a0406', 120))
        if not wrath or n > 48:
            letters(im, n, big - 5.5, round(n * 0.42), lit, n)
        else:
            letters(im, n, big - 5.5, 18, hot, 5)
        for y, row in enumerate(SCALES):
            for x, ch in enumerate(row):
                if ch == '#':
                    im.putpixel((n // 2 - 5 + x, n // 2 - 6 + y), rgba(hot if done > 0.8 else lit))
        sheet.paste(im, (0, n * f))
    sheet.save(OUT / (name + '.png'))


def brand():
    """What his iron leaves: nine cells, burned in. Above, smouldering; below, white before it erupts."""
    n = 48
    cells = ['#.#', '###', '.#.', '##.', '.##', '#.#', '#..', '###', '..#']
    sheet = Image.new('RGBA', (n, n * 2))
    r = Random(9)
    for hot in (0, 1):
        for y in range(n):
            for x in range(n):
                edge = min(x, y, n - 1 - x, n - 1 - y)
                bar = edge < 3 or (x % 16 in (0, 15) or y % 16 in (0, 15))
                i, j = x // 16, y // 16
                u, v = (x % 16 - 3) // 4, (y % 16 - 3) // 4
                glyph = 0 <= u < 3 and 0 <= v < 3 and 3 <= x % 16 < 15 and 3 <= y % 16 < 15 and cells[(i * 3 + j + v * 2) % 9][u] == '#'
                if hot:
                    c = rgba('ffffff') if bar or glyph else rgba('ffcf70', 170)
                elif bar or glyph:
                    ember = r.random()
                    c = rgba('ff7a2a' if ember < 0.06 else 'c0381a' if ember < 0.2 else '8e2410' if glyph else '5c160b')
                else:
                    c = rgba('0c0506', 215 if edge > 0 else 120)
                sheet.putpixel((x, y + n * hot), c)
    sheet.save(OUT / 'accuser_brand.png')


def fire():
    """A wall of fire, seen flat: 64 by 64, and it meets itself on every side."""
    n = 64
    r = Random(3)
    waves = [(r.choice([1, 2, 3, 4]), r.choice([1, 2]), r.random() * 6.28, r.uniform(0.5, 1)) for _ in range(6)]
    tongues = [(r.randrange(n), r.randrange(n), r.uniform(3, 7), r.uniform(12, 26)) for _ in range(26)]
    ramp = [('7a1208', 120), ('b8240c', 175), ('e8481a', 215), ('ff8a2c', 240), ('ffc85a', 250), ('fff3c4', 255)]
    im = Image.new('RGBA', (n, n))
    for y in range(n):
        for x in range(n):
            v = 1.4 + 0.8 * sum(w * math.sin(math.tau * (a * x + b * y) / n + p) for a, b, p, w in waves) / 3
            for tx, ty, wide, high in tongues:
                dx = (x - tx + n / 2) % n - n / 2
                up = (ty - y) % n                                # 0 at a tongue's root, and thinner as it climbs
                if up < high:
                    v += max(0, 1 - abs(dx + math.sin(up / 5 + tx) * 1.5) / (wide * (1 - up / high) + 0.3)) * 2.1
            k = int(max(-1, min(5, v)))
            if k >= 0:
                im.putpixel((x, y), rgba(*ramp[k]))
    im.save(OUT / 'judgment_fire.png')


if __name__ == '__main__':
    mark('accuser_mark', 48)
    mark('accuser_mark_wide', 80)
    mark('accuser_mark_wrath', 48, True)
    brand()
    fire()
