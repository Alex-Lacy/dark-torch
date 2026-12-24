"""
Netzach's creatures that aren't one of Minecraft's drained of its colour, and the marks of what they do to you: the
serpent, the ravens' eyes, the Garden Queen, the bramble on what won't stay dead, the web, and three effect icons.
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


def serpent():
    im, r = Image.new('RGBA', (64, 32)), random.Random(3)
    ramp = [(72, 22, 14), (120, 40, 20), (172, 68, 30), (214, 106, 48), (246, 164, 88)]
    for y in range(32):
        for x in range(64):
            # Scales in offset rows, with a dark diamond down the back.
            scale = (x + (y // 2 % 2)) % 2
            back = abs((x % 7) - 3) + abs((y % 8) - 4) < 3
            im.putpixel((x, y), shade(ramp, 0.5 + scale * 0.16 - (0.32 if back else 0) + r.uniform(-0.05, 0.08)))
    # The hood's own mark, on its front.
    for x, y in ((31, 2), (32, 2), (35, 2), (36, 2), (31, 3), (36, 3), (33, 4), (34, 4)):
        im.putpixel((x, y), (252, 206, 120, 255))
    # The eyes, either side of the head and in front.
    for x, y in ((19, 19), (28, 19), (22, 19), (25, 19)):
        im.putpixel((x, y), (255, 232, 110, 255))
    for x in range(38, 48):
        for y in range(12, 18):
            im.putpixel((x, y), (206, 40, 48, 255))
    im.save(OUT / 'fiery_serpent.png')


def cube(im, u, v, w, h, d, paint):
    """Paints the unwrapped faces of a box: paint(face, x 0-1, y 0-1, px, py) gives a colour or None."""
    faces = {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}
    for name, (x0, y0, fw, fh) in faces.items():
        for y in range(math.ceil(fh)):
            for x in range(math.ceil(fw)):
                c = paint(name, (x + 0.5) / fw, (y + 0.5) / fh, x, y)
                if c and 0 <= x0 + x < im.width and 0 <= y0 + y < im.height:
                    im.putpixel((int(x0 + x), int(y0 + y)), c)


def queen():
    im, r = Image.new('RGBA', (128, 64)), random.Random(21)

    def stems(green, holes=0.0):
        def paint(face, x, y, px, py):
            if holes and r.random() < holes * y:
                return None
            strand = math.sin(px * 1.9 + math.sin(py * 0.7) * 1.4)
            if r.random() < green * (1 - y):
                return shade(LEAF, 0.35 + r.random() * 0.6)
            return shade(BARE, 0.42 + strand * 0.3 + r.uniform(-0.1, 0.1))
        return paint

    def dress(face, x, y, px, py):
        if r.random() < 0.1:
            return shade(RED, 0.5 + r.random() * 0.5)
        return shade(LEAF, 0.3 + 0.35 * math.sin(px * 1.3 + py * 0.9) + r.random() * 0.35)

    def flesh(face, x, y, px, py):
        return shade(SKIN, 0.55 + (0.2 if face in ('front', 'top') else -0.05) - y * 0.12 + r.uniform(-0.06, 0.06))
    cube(im, 0, 32, 7, 7, 5, stems(0.75))
    cube(im, 0, 45, 10, 9, 8, stems(0.4, 0.12))
    cube(im, 36, 40, 13, 6, 11, stems(0.08, 0.5))
    cube(im, 88, 32, 2, 16, 2, stems(0.2))
    cube(im, 0, 0, 6, 6, 4, dress)
    cube(im, 0, 10, 8, 7, 5, lambda f, x, y, px, py: flesh(f, x, y, px, py) if y < 0.3 and f in ('front', 'back') and 0.2 < x < 0.8 else dress(f, x, y, px, py))
    cube(im, 28, 0, 7, 8, 7, flesh)
    cube(im, 28, 16, 3, 2, 3, flesh)

    # Her hair is dead vine, going green where it leaves her head. It's open in front, so there's a face.
    def hair(face, x, y, px, py):
        if face == 'front' or face == 'bottom':
            return shade(BARE, 0.4 + r.random() * 0.3) if face == 'front' and (y < 0.1 or (x < 0.13 or x > 0.87) and y < 0.95 - 0.3 * r.random()) else None
        if y > 0.55 and r.random() < (y - 0.55) * 1.5:
            return None
        return shade(LEAF, 0.2 + r.random() * 0.4) if r.random() < 0.18 else shade(BARE, 0.35 + 0.3 * math.sin(px * 2.1) + r.uniform(-0.1, 0.1))
    cube(im, 56, 0, 8, 15, 7, hair)
    # The crown: pomegranate flowers, the points first and the cups they stand in.
    cube(im, 88, 0, 2, 5, 2, lambda f, x, y, px, py: shade(RED, 0.95 - y * 0.6 + r.uniform(-0.1, 0.1)))
    cube(im, 98, 0, 3, 2, 3, lambda f, x, y, px, py: shade(RED, 0.45 - y * 0.25 + r.uniform(-0.1, 0.1)))
    cube(im, 28, 22, 2, 8, 2, flesh)
    cube(im, 40, 22, 2, 9, 2, lambda f, x, y, px, py: shade(BARE, 0.5) if (px + py) % 5 == 0 else flesh(f, x, y, px, py))
    cube(im, 50, 22, 3, 3, 3, flesh)
    # Her face, on the front of the head at (35, 7): heavy lids, dark eyes, a closed mouth.
    fx, fy = 35, 7
    for x, y, c in ((1, 3, SKIN[0]), (2, 3, SKIN[0]), (4, 3, SKIN[0]), (5, 3, SKIN[0]), (1, 4, (206, 222, 186)), (2, 4, (34, 46, 26)), (4, 4, (34, 46, 26)), (5, 4, (206, 222, 186)), (3, 5, SKIN[2]), (2, 6, (142, 44, 48)), (3, 6, (168, 56, 56)), (4, 6, (142, 44, 48)),
                    (1, 5, (180, 148, 124)), (5, 5, (180, 148, 124))):
        im.putpixel((fx + x, fy + y), c + (255,))
    im.save(OUT / 'garden_queen.png')


def icon(name, rows, key):
    im = Image.new('RGBA', (18, 18))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in key:
                im.putpixel((x, y), key[ch] + (255,))
    im.save(TEX / f'mob_effect/{name}.png')


bramble()
web()
serpent()
queen()
icon('bound_below', ['', '.......o.o........', '......orooo.......', '.....orrrrro......', '....orhrrrrro.....', '....orhrrrrro.....', '....orrrrrrdo.....', '.....orrrrdo......', '......ooooo.......', '........b.........', '........b.........', '.....b..b..b......', '......b.b.b.......', '...b...bbb...b....', '....b...b...b.....', '.....bbbbbbb......', '........b.........'],
     {'o': (58, 10, 16), 'r': (184, 40, 42), 'h': (244, 142, 110), 'd': (128, 24, 32), 'b': (112, 100, 76)})
icon('webbed', ['w.......w.......w.', '.w......w......w..', '..w.....w.....w...', '...w..wwwww..w....', '....ww..w..ww.....', '....w.w.w.w.w.....', '...w...www...w....', '...w..wwwww..w....', 'wwwwwwwwwwwwwwwww.', '...w..wwwww..w....', '...w...www...w....', '....w.w.w.w.w.....', '....ww..w..ww.....', '...w..wwwww..w....', '..w.....w.....w...', '.w......w......w..', 'w.......w.......w.'], {'w': (222, 230, 216)})
icon('fiery_bite', ['', '....oo.....oo.....', '...odo.....odo....', '...odo.....odo....', '...odo.....odo....', '....o.......o.....', '........f.........', '.......ff.........', '......fyf..f......', '.....fyyf.ff......', '.....fyyyffyf.....', '....fyyhyyyyf.....', '....fyhhhhyyf.....', '....fyhhhhyyf.....', '.....fyhhhyf......', '......ffyff.......'],
     {'o': (92, 30, 18), 'd': (232, 226, 206), 'f': (206, 66, 24), 'y': (246, 158, 48), 'h': (255, 232, 150)})
