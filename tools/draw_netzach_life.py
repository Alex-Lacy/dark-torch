"""
Netzach's creatures that aren't one of Minecraft's drained of its colour, and the marks of what they do to you: the
bramble on what won't stay dead, the web, and three effect icons.
Run from the repository's root.
"""
import math, random
from pathlib import Path
from PIL import Image, ImageDraw

TEX = Path('src/main/resources/assets/darktorch/textures')
OUT = TEX / 'entity/netzach'
OUT.mkdir(parents=True, exist_ok=True)


def shade(ramp, t):
    return ramp[max(0, min(len(ramp) - 1, int(t * len(ramp))))] + (255,)


BARE = [(30, 27, 22), (46, 41, 32), (66, 58, 44), (88, 78, 58), (112, 100, 76)]
LEAF = [(22, 44, 24), (34, 68, 34), (52, 98, 46), (78, 132, 60), (120, 168, 84)]
SKIN = [(92, 104, 82), (122, 136, 106), (152, 166, 132), (182, 194, 160), (208, 216, 188)]
RED = [(74, 10, 18), (128, 20, 28), (180, 38, 38), (222, 72, 54), (248, 138, 96)]


def bramble():
    """One turn of a stem with thorns and a few leaves, clear behind."""
    im, r = Image.new('RGBA', (64, 16)), random.Random(5)
    for strand, (base, amp, turns, off) in enumerate(((8, 3.2, 2, 0), (8, 3.6, 3, 2.2), (9, 2.4, 1, 4))):
        for x in range(64):
            y = base + amp * math.sin(x / 64 * math.pi * 2 * turns + off)
            for d in range(2):
                yy = int(y) + d
                if 0 <= yy < 16:
                    im.putpixel((x, yy), shade(BARE, 0.75 - d * 0.35 + r.random() * 0.2))
            if x % 9 == strand * 3:
                up = -1 if r.random() < 0.5 else 1
                for k in range(1, 3):
                    yy = int(y) + up * k + (1 if up > 0 else 0)
                    if 0 <= yy < 16:
                        im.putpixel(((x + k // 2) % 64, yy), (150, 136, 104, 255) if k == 2 else BARE[3] + (255,))
            if x % 13 == strand * 4 + 1:
                for dx, dy in ((0, -1), (1, -1), (1, -2), (0, 2), (1, 2)):
                    yy = int(y) + dy
                    if 0 <= yy < 16 and r.random() < 0.8:
                        im.putpixel(((x + dx) % 64, yy), shade([(48, 58, 34), (68, 80, 44), (90, 100, 58)], r.random()))
    im.save(OUT / 'bramble.png')


def web():
    im = Image.new('RGBA', (128, 128))
    d, r, mid = ImageDraw.Draw(im), random.Random(11), (62, 58)
    ends = []
    for k in range(15):
        a = k * math.pi * 2 / 15 + r.uniform(-0.12, 0.12)
        reach = min(abs((127 if math.cos(a) > 0 else 0) - mid[0]) / max(1e-6, abs(math.cos(a))), abs((127 if math.sin(a) > 0 else 0) - mid[1]) / max(1e-6, abs(math.sin(a))))
        ends.append((a, reach))
        d.line([mid, (mid[0] + math.cos(a) * reach, mid[1] + math.sin(a) * reach)], (240, 246, 236, 230))
    for ring in range(3, 13):
        for k, (a, reach) in enumerate(ends):
            b, other = ends[(k + 1) % 15]
            if r.random() < 0.07:
                continue
            q, s = ring * 4.6 + r.uniform(-0.8, 0.8), ring * 4.6 + r.uniform(-0.8, 0.8)
            if q > reach or s > other:
                continue
            p0, p1 = (mid[0] + math.cos(a) * q, mid[1] + math.sin(a) * q), (mid[0] + math.cos(b) * s, mid[1] + math.sin(b) * s)
            sag = (((p0[0] + p1[0]) / 2 - mid[0]) * 0.95 + mid[0], ((p0[1] + p1[1]) / 2 - mid[1]) * 0.95 + mid[1])
            d.line([p0, sag, p1], (226, 234, 222, 190))
            if r.random() < 0.3:
                im.putpixel((int(max(0, min(127, sag[0]))), int(max(0, min(127, sag[1])))), (255, 255, 255, 255))
    im.save(OUT / 'web.png')


def icon(name, rows, key):
    im = Image.new('RGBA', (18, 18))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in key:
                im.putpixel((x, y), key[ch] + (255,))
    im.save(TEX / f'mob_effect/{name}.png')


bramble()
web()
icon('bound_below', ['', '.......o.o........', '......orooo.......', '.....orrrrro......', '....orhrrrrro.....', '....orhrrrrro.....', '....orrrrrrdo.....', '.....orrrrdo......', '......ooooo.......', '........b.........', '........b.........', '.....b..b..b......', '......b.b.b.......', '...b...bbb...b....', '....b...b...b.....', '.....bbbbbbb......', '........b.........'],
     {'o': (58, 10, 16), 'r': (184, 40, 42), 'h': (244, 142, 110), 'd': (128, 24, 32), 'b': (112, 100, 76)})
icon('webbed', ['w.......w.......w.', '.w......w......w..', '..w.....w.....w...', '...w..wwwww..w....', '....ww..w..ww.....', '....w.w.w.w.w.....', '...w...www...w....', '...w..wwwww..w....', 'wwwwwwwwwwwwwwwww.', '...w..wwwww..w....', '...w...www...w....', '....w.w.w.w.w.....', '....ww..w..ww.....', '...w..wwwww..w....', '..w.....w.....w...', '.w......w......w..', 'w.......w.......w.'], {'w': (222, 230, 216)})
icon('fiery_bite', ['', '....oo.....oo.....', '...odo.....odo....', '...odo.....odo....', '...odo.....odo....', '....o.......o.....', '........f.........', '.......ff.........', '......fyf..f......', '.....fyyf.ff......', '.....fyyyffyf.....', '....fyyhyyyyf.....', '....fyhhhhyyf.....', '....fyhhhhyyf.....', '.....fyhhhyf......', '......ffyff.......'],
     {'o': (92, 30, 18), 'd': (232, 226, 206), 'f': (206, 66, 24), 'y': (246, 158, 48), 'h': (255, 232, 150)})
