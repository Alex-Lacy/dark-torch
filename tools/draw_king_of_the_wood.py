"""Paints the King of the Wood: the first king's skin, his mask of bark, the gold wreath every king wears, the grove's spear, and the branch you pluck to call
him, green and then gold. Run from the repository root: python3 tools/draw_king_of_the_wood.py
"""
import math
from pathlib import Path
from random import Random

from PIL import Image

from box_paint import Skin

TEXTURES = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures'
OUT = TEXTURES / 'entity/tiferet'
FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')
SHADE = {'top': 0.8, 'bottom': -1.2, 'right': -0.3, 'left': -0.3, 'front': 0, 'back': -0.2}


def ramp(text):
    return [tuple(bytes.fromhex(c)) for c in text.split()]


GREEN = ramp('161c12 232c1a 334024 455530 5c6c3e')
BROWN = ramp('1d140d 2f2116 45311f 5d442b 785a3a')
LINEN = ramp('3a3427 544b38 716650 8f8267')
FLESH = ramp('4a3327 6e4d3a 916a50 ab8265')
BARK = ramp('17110c 2a1f16 41311f 5b4730 78603f 957c55')
MOSS = ramp('2c3a18 48602a 6b8a3c')
GOLD = ramp('6b4312 a86f1f e0a93a ffd766 fff3b0')


def pick(colours, k):
    return colours[max(0, min(len(colours) - 1, round(k)))]


def sheet(s, box, colour):
    for n in FACES:
        x0, y0, w, h = s.face(box, n)
        for y in range(h):
            for x in range(w):
                c = colour(n, x, y, w, h)
                if c:
                    s.put(x0 + x, y0 + y, c)


def king():
    s, r = Skin((64, 64), 31), Random(32)
    head, hood, body, cloak = (0, 0, 8, 8, 8), (32, 0, 8, 8, 8), (16, 16, 8, 12, 4), (16, 32, 8, 12, 4)
    # A man who hasn't slept, mostly in shadow.
    s.skin(head, FLESH, 1.4)
    s.rows(*s.face(head, 'front')[:2], '00000000 00000000 01111110 03200230 11122111 12100121 02211220 00111100', {'0': BROWN[0], '1': FLESH[0], '2': FLESH[1], '3': (206, 196, 160)})
    s.cloth(hood, GREEN, light=2.6, wet=0.8, folds=0.8)
    # The hood comes down over the brow and round the jaw; the rest of the front is open.
    x0, y0, _, _ = s.face(hood, 'front')
    s.rows(x0, y0, '23333332 12222221 1______1 1______1 1______1 1______1 12____21 11222211', {str(i): c for i, c in enumerate(GREEN)})
    # A tunic with a rope belt, and an apron of leaves below it.
    s.cloth(body, BROWN, light=2.6, wet=1, folds=0.9)
    for n, (x, y, w, _) in s.sides(body):
        for i in range(w):
            s.put(x + i, y + 7, LINEN[1 + (i + len(n)) % 2 * 2])
            s.put(x + i, y + 8, LINEN[(i + len(n)) % 3 // 2])
    s.rows(*s.face(body, 'front')[:2], '..2112.. ..3113.. ...33... ........ ........ ........ ........ .....3.. .....2.. .....3..', {str(i): c for i, c in enumerate(LINEN)})
    # A short cloak sewn from leaves, open in front and worn to pieces at the hem.
    leaf_rows = {}
    for n, (x, y, w, h) in s.sides(cloak):
        for j in range(h):
            for i in range(w):
                if n == 'front' and 2 <= i <= 5 or j > 9 + (i * 5 + len(n)) % 3 or n in ('left', 'right') and j < 1:
                    continue
                row, col = j // 3, (i + j // 3 * 2 + len(n)) // 3
                k = 2.4 - (j % 3) * 0.9 + (i % 3 == 1) * 0.6 + leaf_rows.setdefault((n, row, col), r.uniform(-0.7, 0.9))
                dead = (row * 7 + col * 5 + len(n)) % 6 == 0
                s.put(x + i, y + j, pick(BROWN if dead else GREEN, k + dead * 0.8))
    x, y, w, h = s.face(cloak, 'top')
    for j in range(h):
        for i in range(w):
            s.put(x + i, y + j, pick(GREEN, 2.6 + r.uniform(-0.8, 0.8)))
    # Sleeves to the elbow, wrapped forearms, bare hands. Hose, wrappings and soft boots.
    for arm, over in (((40, 16, 4, 12, 4), (40, 32, 4, 12, 4)), ((32, 48, 4, 12, 4), (48, 48, 4, 12, 4))):
        s.cloth(arm, GREEN, light=2, wet=0.6, folds=0.8)
        s.cloth(over, GREEN, light=2.8, wet=0.8, folds=0.9, torn=0)
        for n, (x, y, w, h) in s.sides(arm):
            for i in range(w):
                for j in range(6, h):
                    s.put(x + i, y + j, FLESH[1 + (j == 10) + (i + j) % 3 // 2 - (j == 11)] if j > 9 else LINEN[2 if (i + j * 2) % 4 else 0])
        for n, (x, y, w, h) in s.sides(over):
            for i in range(w):
                for j in range(5 + (i * 3 + len(n)) % 3, h):
                    s.clear(x + i, y + j)
        for x, y, w, h in (s.face(arm, 'bottom'),):
            for i in range(w * h):
                s.put(x + i % w, y + i // w, FLESH[1])
        x, y, w, h = s.face(over, 'bottom')
        for i in range(w * h):
            s.clear(x + i % w, y + i // w)
    for leg in ((0, 16, 4, 12, 4), (16, 48, 4, 12, 4)):
        s.cloth(leg, BROWN, light=1.8, wet=0.5, folds=0.7)
        for n, (x, y, w, h) in s.sides(leg):
            for i in range(w):
                for j in range(4, h):
                    s.put(x + i, y + j, pick(BROWN, 1 + (j == 8) * 2 + (i == 1) * 0.6 - (j == 11)) if j > 7 else LINEN[1 + ((i + j * 2 + len(n)) % 4 != 0)])
    # Skirts of the tunic over the thighs, torn.
    for over in ((0, 32, 4, 12, 4), (0, 48, 4, 12, 4)):
        for n, (x, y, w, h) in s.sides(over):
            for i in range(w):
                for j in range(3 + (i * 7 + len(n) * 3) % 3):
                    s.put(x + i, y + j, pick(BROWN, 2.6 + (i % 2) * 0.7 - j * 0.3))
    s.save(OUT / 'king_of_the_wood.png')


def mask():
    s, r = Skin((64, 64), 41), Random(42)
    ridges = [r.uniform(-1.3, 1.1) for _ in range(40)]

    def bark(seed, light=3):
        def colour(n, x, y, w, h):
            # Ridges running down it, that wander and part.
            i = x + seed * 3 + round(math.sin(y * 0.35 + seed) * 1.1)
            crack = (i * 5 + seed) % 7 == 0 and (y * 3 + i) % 11 > 2
            return pick(BARK, light + SHADE[n] + ridges[i % 40] - crack * 1.8 + ((y + i * 3) % 9 == 0) * 0.9)
        return colour
    plate = (0, 0, 14, 19, 2)
    sheet(s, plate, bark(1))
    x0, y0, w, h = s.face(plate, 'front')
    hole, rim = (9, 7, 8), BARK[1]
    # Eyes that don't match: one a slit, one a knot-hole. The mouth is a split with splinters across it.
    for x, y in ((2, 7), (3, 7), (4, 7), (3, 8), (4, 8), (5, 8), (9, 6), (10, 6), (11, 6), (9, 7), (10, 7), (11, 7), (9, 8), (10, 8), (11, 8), (10, 9), (3, 13), (4, 13), (4, 14), (5, 14), (6, 14), (7, 14), (8, 14), (9, 14), (10, 13), (11, 13), (11, 12), (6, 15), (7, 15), (9, 15)):
        s.put(x0 + x, y0 + y, hole)
    for x, y in ((1, 7), (2, 6), (3, 6), (5, 7), (2, 8), (6, 8), (8, 7), (12, 7), (9, 5), (10, 5), (11, 5), (9, 9), (11, 9), (2, 13), (12, 12), (10, 14), (5, 15), (8, 15)):
        s.put(x0 + x, y0 + y, rim)
    for x, y in ((3, 7), (10, 7)):
        s.put(x0 + x, y0 + y, (196, 170, 84))       # Something in there is looking.
    for x, y, k in ((0, 0, 1), (1, 0, 2), (2, 0, 1), (0, 1, 1), (1, 1, 0), (0, 2, 0), (12, 17, 1), (13, 17, 1), (13, 16, 2), (12, 18, 0), (13, 18, 1), (11, 18, 1), (13, 15, 0), (5, 1, 1), (6, 1, 0)):
        s.put(x0 + x, y0 + y, MOSS[k])
    # Ragged at the top.
    for x, d in ((3, 1), (4, 2), (7, 1), (8, 1), (11, 2), (12, 1)):
        for y in range(d):
            s.clear(x0 + x, y0 + y)
            s.clear(s.face(plate, 'back')[0] + 13 - x, y0 + y)
    sheet(s, (32, 0, 3, 6, 3), bark(3, 3.6)), sheet(s, (44, 0, 8, 5, 2), bark(4, 2.8)), sheet(s, (32, 9, 8, 3, 3), bark(5, 3.8)), sheet(s, (32, 15, 9, 3, 3), bark(6, 3.6))
    for x, w, h in ((0, 4, 17), (10, 4, 15)):
        sheet(s, (x, 21, w, h, 1), bark(x + 7, 2.4))
        for n in ('front', 'back'):
            u, v, fw, fh = s.face((x, 21, w, h, 1), n)
            for y in range(fh):
                out = (n == 'front') == (x == 0)
                for i in range((y * 7 + x) % 4 // 2):
                    s.clear(u + (i if out else fw - 1 - i), v + y)
    sheet(s, (20, 21, 2, 8, 2), bark(8, 2.8)), sheet(s, (28, 21, 1, 6, 1), bark(9, 3))
    for x0, y0 in ((32, 24), (42, 24)):
        s.rows(x0, y0, '..21. .2210 22101 2110. 10...', {str(i): c for i, c in enumerate(MOSS)})
        for y in range(5):
            for x in range(5):
                s.im.putpixel((x0 + 5 + x, y0 + y), s.im.getpixel((x0 + 4 - x, y0 + y)))
    s.save(OUT / 'bark_mask.png')


def wreath():
    s, glow = Skin((64, 64), 51), Skin((64, 64), 51)
    sheet(s, (0, 0, 21, 1, 1), lambda n, x, y, w, h: pick(GOLD, 1 + (x % 3 == 0) + SHADE[n]))
    sheet(s, (0, 2, 1, 1, 19), lambda n, x, y, w, h: pick(GOLD, 1 + ((x + y) % 3 == 0) + SHADE[n]))
    # Leaves: seven long, four high, the tip to the front. Three of them, one with a bite out of it.
    shapes = ('..2332. 2333321 .122211 ...11..', '.23332. 3444321 1222211 ..111..', '..2.32. 2333331 .222211 ....1..')
    for i, shape in enumerate(shapes):
        for y, row in enumerate(shape.split()):
            for x, ch in enumerate(row):
                if ch != '.':
                    k = int(ch) + (y == 1 and x < 5) * 0.4
                    # A sheet's right side runs from the back to the front, and its left side the other way.
                    for at in (i * 14 + 6 - x, i * 14 + 7 + x):
                        s.put(at, 29 + y, pick(GOLD, k)), glow.put(at, 29 + y, pick(GOLD, k + 1.3))
    sheet(s, (42, 2, 2, 2, 2), lambda n, x, y, w, h: pick(GOLD, 3 - x - y + SHADE[n] + 0.4))
    sheet(s, (42, 8, 3, 2, 3), lambda n, x, y, w, h: pick(GOLD, 1 + (x + y) % 2 + SHADE[n]))
    sheet(s, (42, 13, 2, 3, 2), lambda n, x, y, w, h: pick(GOLD, 3.6 - x * 0.8 - y * 0.5 + SHADE[n]))
    sheet(s, (54, 13, 3, 3, 2), lambda n, x, y, w, h: pick(GOLD, 2 + (x == 1) + SHADE[n]))
    for x in range(6):
        for y in range(8):
            i = x if x < 3 else 5 - x
            if y < 7 or i != 1:
                s.put(50 + x, 2 + y, pick(GOLD, 2.6 - i * 0.7 - (y % 4 == 3) * 0.6))
    for box in ((42, 2, 2, 2, 2), (42, 13, 2, 3, 2)):
        sheet(glow, box, lambda n, x, y, w, h: GOLD[4 if x == 0 else 3])
    s.save(OUT / 'wreath.png'), glow.save(OUT / 'wreath_glow.png')


def spear():
    s = Skin((32, 32), 61)
    ash = ramp('4e3d28 75603f 9c845b bfa97c')
    for box in ((0, 0, 1, 12, 1), (4, 0, 1, 11, 1)):
        sheet(s, box, lambda n, x, y, w, h: pick(ash, 2 + SHADE[n] - (y % 5 == 3) * 1.2 + (y % 4 == 0) * 0.6))
    metal = ramp('4a3a1c 7a6230 b09650 dcc888 f8eec4')
    for box, k in (((8, 0, 1, 1, 1), 2), ((8, 3, 2, 2, 2), 2.4), ((24, 0, 2, 3, 2), 2.2)):
        sheet(s, box, lambda n, x, y, w, h, k=k: pick(metal, k + SHADE[n] + (y == 0) - (x == 1) * 0.6))
    sheet(s, (16, 0, 2, 5, 2), lambda n, x, y, w, h: pick(BROWN, 2.2 + (x + y) % 2 * 1.2 + SHADE[n]))
    for y, row in enumerate('..4.. .43.. .432. 44332 43322 43322 .432. .332. ..2..'.split()):
        for x, ch in enumerate(row):
            if ch != '.':
                for at in (x, 9 - x):
                    s.put(at, 16 + y, metal[int(ch)])
    sheet(s, (12, 16, 1, 7, 1), lambda n, x, y, w, h: metal[4 if n == 'front' and y < 4 else 1 if n in ('left', 'right') else 3])
    for y, row in enumerate('332 .32 .33 332 32. .32 ..2'.split()):
        for x, ch in enumerate(row):
            if ch != '.':
                for at in (x, 5 - x):
                    s.put(18 + at, 16 + y, GOLD[int(ch)])
    s.save(OUT / 'grove_spear.png')


def branch():
    """An oak branch with its leaves, torn off at the thick end."""
    wood = {(2, 14): 1, (3, 13): 2, (2, 13): 4, (4, 12): 2, (3, 12): 3, (5, 11): 2, (6, 10): 2, (5, 10): 3, (7, 9): 2, (8, 8): 2, (9, 7): 2, (10, 6): 1, (11, 5): 1, (7, 11): 1, (8, 11): 1, (6, 7): 1, (6, 8): 1, (1, 13): 4}
    leaf = ('.34..', '3443.', '24333', '.2322', '..21.')
    places = ((10, 0, 0, 0), (12, 5, 1, 1), (5, 2, 2, 0), (8, 9, 0, 1), (2, 5, 1, 0), (7, 4, 2, 1))
    green, gold = ramp('1f3314 34541f 4f7a2c 74a23f a5cc5e'), GOLD
    for name, all_gold in (('plucked_branch', False), ('plucked_branch_gold', True)):
        im, cells = Image.new('RGBA', (16, 16)), {}
        for at, k in wood.items():
            cells[at] = pick(GOLD, k * 0.7) if all_gold else pick(BARK, k + 1)
        for number, (x0, y0, darker, flip) in enumerate(places):
            colours = gold if all_gold or number in (1, 4) else green
            for y, row in enumerate(leaf):
                for x, ch in enumerate(row[::-1] if flip else row):
                    if ch != '.' and x0 + x < 16:
                        cells[x0 + x, y0 + y] = pick(colours, int(ch) - darker * 0.45)
        dark = GOLD[0] if all_gold else (20, 26, 12)
        for (x, y) in list(cells):
            for at in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                if at not in cells and 0 <= at[0] < 16 and 0 <= at[1] < 16:
                    im.putpixel(at, (*(tuple(int(c * 0.62) for c in dark) if all_gold else dark), 255))
        for at, c in cells.items():
            im.putpixel(at, (*c, 255))
        im.save(TEXTURES / f'item/relic/{name}.png')


king(), mask(), wreath(), spear(), branch()
