"""Paints what Gevurah's court writes on the floor: the Accuser's marks and brands, the Executioner's shadows and lines, and the fire.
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


# ---- The Executioner's: black is the axe, and red is only ever Judgment ----

def shade(im, x, y, a):
    if 0 <= x < im.width and 0 <= y < im.height:
        im.putpixel((x, y), rgba('050203', a))


def edge(im, bone='c9b08a'):
    """A pale broken line round whatever is dark, so that it shows on dark stone."""
    w, h = im.size
    was = im.copy()
    for y in range(h):
        for x in range(w):
            if was.getpixel((x, y))[3] and (x * 7 + y * 5) % 11 > 2 and any(
                    not (0 <= x + dx < w and 0 <= y + dy < h) or not was.getpixel((x + dx, y + dy))[3] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                im.putpixel((x, y), rgba(bone, 200))


def axe_shadow():
    """Two blocks by seven, his feet at the bottom: all of it is where the axe will fall, and in it lies the shadow of the axe."""
    w, h = 32, 112
    im = Image.new('RGBA', (w, h))
    r = Random(4)
    for y in range(h):
        for x in range(w):
            shade(im, x, y, 118 + r.randrange(26))
    edge(im)
    for y in range(6, h):                                       # haft
        for x in (14, 15, 16, 17):
            shade(im, x, y, 238)
    for y in range(8, 38):                                      # a bearded head, its edge to one side and a spike to the other
        t = (y - 8) / 29
        reach = 11 + round(3 * math.sin(t * math.pi)) - (0 if t < 0.55 else round((t - 0.55) * 9))
        for x in range(17, 17 + reach):
            shade(im, x, y, 238)
        if 10 < y < 24:
            for x in range(14 - max(0, 9 - abs(y - 17)), 14):
                shade(im, x, y, 238)
    im.save(OUT / 'axe_shadow.png')


def rising_shadow():
    """A line six long that goes up at the end of it: heads of arrows, closer and closer."""
    w, h = 26, 96
    im = Image.new('RGBA', (w, h))
    r = Random(6)
    for y in range(h):
        for x in range(w):
            shade(im, x, y, 110 + r.randrange(26))
    edge(im)
    y, gap = 4, 9
    while y < h - 10:
        for x in range(3, w - 3):
            d = abs(x - (w - 1) / 2)
            for t in range(4):
                shade(im, x, int(y + d * 0.7 + t), 236)
        y += gap
        gap += 3
    im.save(OUT / 'rising_shadow.png')


def reap_shadow():
    """Half a ring, unrolled: across is the sweep, from his right to his left, and down is from its far edge to its near one."""
    w, h = 192, 64
    im = Image.new('RGBA', (w, h))
    r = Random(8)
    for y in range(h):
        for x in range(w):
            shade(im, x, y, 104 + r.randrange(26))
    for _ in range(34):                                         # strokes, thick where they set out and gone where they arrive
        y, x0, long = r.randrange(3, h - 3), r.randrange(-20, w - 30), r.randrange(34, 90)
        for x in range(long):
            for t in range(3 if x < long * 0.3 else 2 if x < long * 0.65 else 1):
                shade(im, x0 + x, y + t, 232)
    edge(im)
    im.save(OUT / 'reap_shadow.png')


def crack():
    """What the axe leaves in the floor while it is stuck there."""
    w, h = 32, 112
    im = Image.new('RGBA', (w, h))
    r = Random(12)

    def run(x, y, dx, dy, left, wide):
        while left > 0:
            for t in range(-(wide // 2), wide - wide // 2):
                shade(im, round(x) + t, round(y), 245)
                if t == 0 and wide > 2:
                    im.putpixel((max(0, min(w - 1, round(x))), max(0, min(h - 1, round(y)))), rgba(r.choice(['ff6a2a', 'c0381a', '5c160b'])))
            x += dx + r.choice((-1, 0, 0, 1)) * 0.6
            y += dy
            left -= 1
            if wide > 1 and r.random() < 0.10:
                run(x, y, r.choice((-1, 1)) * r.uniform(0.7, 1.3), dy * r.uniform(0.2, 0.7), r.randrange(6, 16), wide - 2 if wide > 2 else 1)
            if left % 28 == 0 and wide > 1:
                wide -= 1
    run(16, h - 26, 0, -1, h - 30, 5)
    im.save(OUT / 'axe_crack.png')


def chain_shadow():
    """The shadow of a chain running along the floor. Two blocks square, and it meets itself end to end."""
    n = 32
    im = Image.new('RGBA', (n, n))
    r = Random(2)
    for y in range(n):
        for x in range(n):
            shade(im, x, y, 60 + r.randrange(20) if 0 < x < n - 1 else 0)
        if y % 4 < 2:
            for x in (1, n - 2):
                im.putpixel((x, y), rgba('c9b08a', 170))
    for y in range(n):
        k = y % 16
        if k < 10:                                              # a link lying flat
            for x in range(11, 21):
                if k in (0, 1, 8, 9) and 12 <= x <= 19 or x in (11, 12, 19, 20) and 0 < k < 9:
                    shade(im, x, y, 245)
        if k >= 7 or k < 3:                                     # and one on its edge
            for x in range(14, 18):
                shade(im, x, y, 245)
    im.save(OUT / 'chain_shadow.png')


def line_mark():
    """A line of Judgment, a block and a half wide and two long. Its two bright edges close on the middle, and then the fire comes."""
    w, h = 24, 32
    sheet = Image.new('RGBA', (w, h * FRAMES))
    r = Random(21)
    words = [[(x, y) for x in range(4) for y in range(4) if r.random() < 0.55] for _ in range(5)]
    for f in range(FRAMES):
        done = f / (FRAMES - 1)
        close = (w / 2 - 2) * (1 - done)
        im = Image.new('RGBA', (w, h))
        for y in range(h):
            for x in range(w):
                d = abs(x - (w - 1) / 2)
                if x in (0, 1, w - 2, w - 1):
                    c = rgba('ff6a2a' if done > 0.6 else 'e0281a')
                elif close <= d < close + 1.2:
                    c = rgba('ffd98a')
                elif d > close:
                    c = rgba('e0281a', 90 + 110 * done)
                else:
                    c = rgba('1a0406', 130)
                im.putpixel((x, y), c)
        for k, word in enumerate(words):
            for x, y in word:
                im.putpixel((10 + x, k * 6 + 1 + y), rgba('ffd98a' if done > 0.8 else 'ff6a2a'))
        sheet.paste(im, (0, h * f))
    sheet.save(OUT / 'judgment_line.png')


if __name__ == '__main__':
    mark('accuser_mark', 48)
    mark('accuser_mark_wide', 80)
    mark('accuser_mark_wrath', 48, True)
    brand()
    fire()
    axe_shadow()
    rising_shadow()
    reap_shadow()
    crack()
    chain_shadow()
    line_mark()
