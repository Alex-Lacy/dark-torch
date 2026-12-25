"""Draw the inventory textures of the relics' first shapes, and of a few drawn again after the review of them side by side.
Run with Python and Pillow."""

import math

from PIL import Image

from draw_relics import OUTPUT, outlined
from draw_relics_rest import BRONZE, GOLD, HIDE, IRON, WHITE, line, round_, solid

ART = {}
SILVER = '4d5866 7d8a98 a9b6c2 d3dde4 ffffff'
OLIVE = '4c3c24 7a6440 a48c60 c8b286 e6d6b0'
DARKWOOD = '16120f 2a221c 43372c 5f4f3e 7b6852'
JADE = '0f3a2c 1e6a4c 34986c 66c496 b0ecc8'


def art(dark, name=None):
    def of(f):
        ART[name or f.__name__] = lambda: outlined(name or f.__name__, {k: v for k, v in f().items() if 0 <= k[0] < 16 and 0 <= k[1] < 16}, lambda c: dark)
        return f
    return of


def band(ramp, cx=7.5, cy=7.5, out=6.6, into=3.6, squash=1.0):
    return solid(lambda x, y: round_(cx, cy, out, out * squash)(x, y) and not round_(cx, cy, into, into * squash)(x, y), ramp)


# ---- Drawn again ----

@art('3a1608')
def bare_feet():
    c = band('5a2818 7c3a22 9a5030 b46a42 cc8a60', cy=8, out=7, into=3.1, squash=.86)
    # Cracks all through it, and a thumb pressed in the front.
    for p in ((2, 5), (3, 6), (3, 7), (11, 3), (11, 4), (12, 5), (13, 9), (12, 10), (12, 11), (5, 2), (5, 3), (2, 10), (3, 11)): c[p] = '34140a'
    for p in ((3, 5), (12, 4), (13, 10), (6, 3), (3, 10)): c[p] = 'dca278'
    return c | {(6, 11): '6a3018', (7, 11): '8a4428', (8, 11): '6a3018', (6, 12): '8a4428', (7, 12): '6a3018', (8, 12): '8a4428', (9, 12): '6a3018', (6, 13): '6a3018', (7, 13): '8a4428', (8, 13): '6a3018', (5, 12): 'dca278', (10, 11): 'dca278'}


def red_death():
    # Only the scars: a pair of eyes, and what runs away from them. No outline, so that they stay lines.
    picture = """
.r....r..r....r.
..R...r..r...R..
...R.d....d.R...
...rRd....dRr...
.rRRRRr..rRRRRr.
rRwkkwRrrRwkkwRr
drRwwRr..rRwwRrd
..dRRd....dRRd..
..R.rr....rr.R..
..R..R....R..R..
.r...R....R...r.
.r..r......r..r.
.d..r......r..d.
....r......r....
....d......d....
................"""
    look = {'r': 'a81e22', 'R': 'd23030', 'd': '6a1014', 'w': 'f0e4d8', 'k': '1c0808'}
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(picture.strip().splitlines()):
        for x, k in enumerate(row):
            if k != '.': im.putpixel((x, y), (*bytes.fromhex(look[k]), 255))
    im.save(OUTPUT / 'red_death.png')


ART['red_death'] = red_death


@art('34363c')
def pareidolia():
    # A flat stone out of a stream. It has a chip, a hollow and a crack, and that's all it has.
    c = solid([(3, 2), (8, .6), (13, 2.4), (15, 7), (13.6, 12.4), (9, 15), (4, 14.6), (.8, 11), (.6, 6)], '62666c 7e8288 9a9ea2 b4b7b8 cfd0ce', seed=5, rough=.5)
    c |= {(4, 6): '26282e', (5, 6): '26282e', (5, 7): '3a3d44', (4, 5): '62666c', (10, 5): '26282e', (11, 5): '3a3d44', (10, 6): '26282e', (11, 6): '26282e', (11, 4): '62666c'}
    c |= {p: '3a3d44' for p in ((3, 11), (4, 10), (5, 11), (6, 11), (7, 10), (8, 11), (9, 11), (10, 10), (11, 10), (12, 9), (13, 8))}
    return c | {p: 'dcddd8' for p in ((4, 12), (6, 12), (9, 12), (11, 11), (5, 8), (11, 7))} | {p: '6f8258' for p in ((2, 4), (3, 3), (3, 4), (2, 5), (4, 3))} | {p: '8fa270' for p in ((3, 2), (4, 2))}


def tehom():
    # Flat black with nothing on it. Its only edge is what bends round it, in three places.
    im = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            if round_(7.5, 7.5, 5.2)(x, y): im.putpixel((x, y), (4, 3, 8, 255))
    for a0, a1 in ((190, 268), (12, 80), (108, 150)):
        for a in range(a0, a1, 3):
            at = round(7.5 + math.cos(math.radians(a)) * 7.1), round(7.5 + math.sin(math.radians(a)) * 7.1)
            im.putpixel(at, (0x6a, 0x66, 0x80, 255) if a0 + 14 < a < a1 - 14 else (0x45, 0x42, 0x58, 255))
    im.save(OUTPUT / 'tehom.png')


ART['tehom'] = tehom


@art('2a2016')
def hollow_crown():
    # A plain band of old bone-coloured metal, seen from a little above, with seven settings and nothing in any of them.
    c = solid(lambda x, y: round_(7.5, 5.6, 7, 3)(x, y) and not round_(7.5, 5.6, 5.4, 1.7)(x, y), '4c3e2c 75624a 9d8868 b9a27e')
    for x in range(1, 15):
        low = 5.6 + 3 * math.sqrt(max(0, 1 - ((x - 7.5) / 7.2) ** 2))
        for y in range(6, 16):
            if low - 1 < y <= low + 4: c[x, y] = ('e2d2b0', 'c2ae8a', 'b9a27e', '9d8868', '75624a', '4c3e2c')[min(5, max(0, int(y - low + 1) + (x > 10) - (2 < x < 6)))]
    for x, y in ((2, 9), (5, 10), (8, 11), (11, 10), (13, 9)): c |= {(x, y): '120c08', (x, y + 1): '120c08', (x, y - 1): 'e2d2b0'}
    return c


@art('10160c')
def drop_of_gall():
    # A narrow dark dagger, point down, and what has gathered at the point.
    c = {(7, y): '7c9084' for y in range(4, 11)} | {(8, y): '36443e' for y in range(4, 11)} | {(7, 11): '4a5a52'}
    c |= {(x, 3): v for x, v in zip(range(4, 12), '6e6248 8f8060 b8a67c d8c89c b8a67c 8f8060 6e6248 4e4430'.split())} | {(3, 4): '6e6248', (12, 4): '4e4430'}
    c |= {(7, 0): 'b8a67c', (8, 0): '8f8060', (7, 1): '5c4a34', (8, 1): '3a2e20', (7, 2): '7a6446', (8, 2): '4a3c2a'}
    return c | {(7, 12): 'c8e040', (6, 13): 'c8e040', (7, 13): 'e6f884', (8, 13): 'b4d034', (6, 14): 'b4d034', (7, 14): 'c8e040', (8, 14): '8aa626'}


# ---- The first shapes ----

@art('33291c')
def fisher_kings_rod():
    c = line((2, 13), (13, 1), colours='c8b286 e6d6b0', width=1) | line((3, 13), (13, 2), colours='7a6440')
    c |= {p: v for p, v in zip(((1, 14), (2, 13), (2, 12), (3, 12), (4, 11), (3, 13), (2, 14)), ('d8d2c4', 'efe9da', 'a03a34', 'efe9da', 'd8d2c4', 'b8b0a0', '7c2824'))}
    c |= {(5, 12): 'ffe28c', (6, 12): 'e0a93a', (7, 12): 'a86f1f', (5, 13): 'e0a93a', (6, 13): 'a86f1f', (6, 14): '5a3a12', (5, 15): 'a86f1f', (6, 15): 'e0a93a', (7, 15): 'a86f1f', (5, 11): 'fff4c0', (7, 11): 'e0a93a'}
    return c | {(14, y): 'dfe8ec' for y in range(1, 9)} | {(13, 9): 'dbe2e6', (14, 9): 'a9b4bd', (13, 10): 'ffffff', (14, 10): 'dbe2e6', (15, 10): '7a8794', (14, 11): 'a9b4bd', (13, 11): 'dbe2e6'}


@art('24262a')
def the_cleft():
    c = solid([(3, 15.6), (3, 11), (.6, 8), (1.8, 6), (4, 8), (4, 2.4), (5.8, 2.2), (6, 6), (6.4, .8), (8.4, .8), (8.4, 6), (9, 1.6), (10.8, 2), (10.8, 7), (11.6, 4), (13.4, 4.4), (12.6, 11), (11, 15.6)], '4c4f55 6a6e74 8a8e92 a8abac c6c8c6', seed=2)
    return c | {p: 'fff2c4' for p in ((8, 7), (7, 8), (7, 9), (8, 10), (8, 11), (7, 12), (7, 13), (6, 14))} | {p: 'c8a860' for p in ((6, 9), (9, 10), (9, 9), (6, 12), (8, 8))} | {p: '3a3d42' for p in ((5, 5), (12, 7), (4, 12), (10, 12), (5, 9))}


@art('2a0c0c')
def guides_eye():
    c = solid([(2, 4), (7, 2.6), (11.8, 4), (11.6, 8.6), (9, 12.6), (6.4, 13.4), (3.6, 11.4), (2, 8)], '5c1216 8a1c20 b42a2c d24a42 ec8070')
    c |= line((0, 5), (2, 5), colours='16161a') | line((11, 4), (14, 2), (15, 4), (14, 6), (12, 7), colours='16161a 2e2e36')
    return c | {(x, y): '5c1216' for x, y in ((4, 6), (6, 5), (8, 5), (10, 6), (4, 9), (5, 11), (7, 12), (9, 10), (10, 8))}


@art('3a2408')
def durendal():
    c = {}
    for i in range(10):
        x, y = 5 + i, 10 - i
        c |= {(x, y): 'a9b4bd', (x, y - 1): 'f4f8fa'} | ({(x + 1, y): '7a8794'} if i < 9 else {})
        if i < 9: c[x + 1, y + 1] = '4e5966'
    c |= {(2, 6): 'e0a93a', (3, 7): 'ffe28c', (4, 8): 'ffe28c', (4, 9): 'e0a93a', (5, 10): 'e0a93a', (5, 11): 'e0a93a', (6, 11): 'a86f1f', (7, 12): 'a86f1f', (8, 13): '5a3a12', (3, 6): 'fff4c0', (9, 13): 'a86f1f', (7, 11): 'e0a93a'}
    return c | {(4, 11): 'ffe28c', (3, 12): '58c8e8', (4, 12): 'e0a93a', (2, 13): 'e0a93a', (3, 13): 'a86f1f', (2, 12): 'ffe28c', (3, 11): 'e0a93a', (1, 13): 'e85050', (1, 14): 'e0a93a', (0, 15): 'ffe28c', (1, 15): 'a86f1f', (0, 14): 'fff4c0', (2, 14): 'a86f1f'}


@art('16101e')
def psyches_wings():
    c = {}
    for k in (0, 1):
        f = (lambda x: x) if not k else (lambda x: 15 - x)
        up = solid([(7.4, 7), (5.6, 2.6), (2, .4), (.4, 1.6), (.8, 6), (3.6, 8.6)], '3c4a78 5a6ca4 8494c8 b0bce0 d8dcf0', light=(-1 if not k else 1, -1)); low = solid([(7.4, 8), (3, 9), (1.4, 12), (3, 15), (5.4, 14.2), (7.4, 10.6)], '7a3a58 a85a78 cc849a e6b0bc f6d8dc', light=(-1 if not k else 1, -1))
        for part in (up, low): c |= {(f(x), y): '2a2038' if any((x + a, y + b) not in part for a, b in ((-1, 0), (0, -1), (0, 1))) and x < 6 else v for (x, y), v in part.items()}
        c |= {(f(x), y): v for x, y, v in ((3, 4, 'ffe28c'), (4, 4, '1a1428'), (3, 5, '1a1428'), (4, 5, 'ffe28c'), (4, 12, 'ffe28c'), (4, 11, '1a1428'))}
    return c | {(7, y): '3a3040' for y in range(5, 13)} | {(8, y): '241c2c' for y in range(5, 13)} | {(6, 3): '241c2c', (9, 3): '241c2c', (5, 2): '241c2c', (10, 2): '241c2c'}


@art('20040a')
def the_thorn():
    # A crystal, point down, dark above and clear at the tip.
    c = solid([(5, .6), (10, .6), (11.6, 4), (9.6, 10), (7.8, 15.8), (6, 10), (4, 4)], '4a0814 7a1020 aa2030 cc3c40 e87468')
    c |= {(6, y): 'e87468' for y in range(2, 8)} | {(5, 2): 'f4a898', (5, 3): 'e87468', (9, 5): '4a0814', (9, 6): '4a0814', (8, 9): '7a1020'}
    return c | {(x, y): v for x, y, v in ((7, 11, 'f4a898'), (8, 11, 'd84848'), (7, 12, 'ffd8d0'), (8, 12, 'f4a898'), (7, 13, 'fff0ec'), (8, 13, 'ffd8d0'), (7, 14, 'ffffff'), (7, 15, 'fff0ec'))}


@art('3f2608')
def kings_madness():
    c = solid(lambda x, y: round_(7.5, 8.4, 7, 5.6)(x, y) and not round_(7.5, 7.2, 4.8, 3)(x, y), GOLD)
    c |= {(x, y): v for x, y, v in ((3, 12, 'd42a2a'), (7, 13, '2f6cd8'), (8, 13, '16307a'), (11, 12, 'd42a2a'))}
    return c | {(x, y): v for x, y, v in ((11, 3, '7a6248'), (12, 2, '4c3a28'), (12, 1, '7a6248'), (13, 2, '7a6248'), (13, 3, '4c3a28'), (14, 1, '4c3a28'), (14, 3, '7a6248'), (12, 4, '4c3a28'), (13, 4, '7a6248'), (15, 2, '4c3a28'), (13, 5, '4c3a28'), (11, 1, '4c3a28'))}


@art('1a2420')
def gem_limb():
    # A hand of beryl, broken off at the wrist, still in its stone.
    c = solid([(3, 9), (3.4, 5), (5, 5), (5.4, 1.6), (7, 1.4), (7.4, 4.4), (8, .6), (9.6, .8), (9.8, 5), (10.6, 2.6), (12.2, 3), (11.8, 8), (13.8, 6.8), (14, 8.6), (11, 12), (4, 12)], '1e6a64 38a094 6cc8b8 a8ece0 e8fffa')
    c |= solid([(1.6, 11.6), (5, 10.4), (7, 11.8), (10, 10.6), (13.4, 12), (12.6, 15.6), (2.6, 15.6)], '3c3a40 57545a 76727a 96929a b8b4ba', seed=4, rough=.5)
    return c | {p: 'ffffff' for p in ((5, 3), (8, 2), (4, 7))} | {p: '1e6a64' for p in ((7, 6), (10, 7), (6, 9))}


def in_stone(c):
    return c | solid([(1.6, 11.6), (5, 10.4), (7, 11.8), (10, 10.6), (13.4, 12), (12.6, 15.6), (2.6, 15.6)], '3c3a40 57545a 76727a 96929a b8b4ba', seed=4, rough=.5)


@art('240806')
def gem_limb_spine():
    c = {}
    for i, (x, y) in enumerate(((3, 9), (5, 7), (7, 5), (9, 3), (11, 1))): c |= solid([(x - .6, y + 4), (x + .6, y - 1), (x + 3, y - 1.4), (x + 3.4, y + 2), (x + 1.4, y + 4.4)], '4c1410 7c2418 a83c24 cc6838 e8a068')
    return in_stone(c)


@art('1c0406')
def gem_limb_heart():
    c = solid(round_(7.6, 6.4, 5.4), '5c0c10 901418 c42a24 f0603c ffb48c')
    return in_stone(c | {(5, 4): 'ffe4d0', (6, 4): 'ffb48c', (5, 5): 'ffb48c', (8, 7): 'ff9058', (9, 7): 'f0603c', (8, 8): 'f0603c', (4, 8): '5c0c10', (10, 3): '901418'})


@art('4a4636')
def enochs_walk():
    # A left foot and a right: heel, arch and toes. The one behind is going out.
    rows = """
..ww..
wwwwww
wwwww.
.wwww.
..www.
..www.
..www.
...w..""".strip().split()
    def foot(x0, y0, flip, shades):
        return {(x0 + (5 - i if flip else i), y0 + j): shades[0 if j < 1 else 1 if i % 2 == j % 2 else 2] for j, row in enumerate(rows) for i, k in enumerate(row) if k == 'w'}
    return foot(1, 7, False, ('a8a48e', '8e8a76', '9a9682')) | foot(8, 1, True, ('ffffff', 'fff6d4', 'fffbea')) | {(1, 6): '9a9682', (2, 5): 'a8a48e', (4, 5): 'a8a48e', (13, 0): 'ffffff', (11, 0): 'fff6d4', (9, 0): 'fffbea'}


for colour, (a, b) in {'': ('a83a34', '6a1c1c'), '_blue': ('4a86d8', '1e3e80'), '_green': ('4cb070', '1e5a38'), '_black': ('3a3644', '16141c')}.items():
    def marks(a=a, b=b):
        c = line((14, 1), (4, 11), colours='f4efe2 e4dcc6') | line((14, 2), (5, 11), colours='ac9f86') | {(15, 0): 'ffffff', (13, 1): 'ffffff', (14, 0): 'cbc0ab', (12, 3): '4c4030'}
        return c | {(3, 12): a, (2, 13): a, (3, 13): a, (4, 12): b, (3, 14): b, (2, 14): b, (2, 12): 'ffffff'}
    art('2a2420', 'marks' + colour)(marks)


@art('150c08')
def samsons_hair():
    c = {}
    for a in range(0, 520, 6):
        r = 6.6 - a * .0068; x, y = 7.5 + math.cos(math.radians(a + 40)) * r, 7.5 + math.sin(math.radians(a + 40)) * r * .95
        for dx in (0, 1):
            for dy in (0, 1): c[round(x - .5) + dx, round(y - .5) + dy] = ('2e1c12', '5a3a24', '86603e', '472c1a')[(a // 18 + dx + dy) % 4]
    return c | {(12, 11): 'c8b286', (12, 12): 'a48c60', (13, 12): 'c8b286', (13, 11): '7a6440', (14, 13): '5a3a24', (13, 13): '86603e', (14, 14): '2e1c12'}


@art('2a303a')
def the_double():
    c = {}
    for a in range(0, 360, 3):
        t = math.radians(a); w = math.sin(t * 5) * 1.1
        for r, v in ((5.4 + w, ('ffffff', 'd3dde4', 'a9b6c2')), (5.4 - w, ('7d8a98', '4d5866', '5e6a78'))):
            p = round(7.5 + math.cos(t) * r), round(7.5 + math.sin(t) * r)
            if p not in c or r > 5.4: c[p] = v[(a // 9) % 3]
    return c


@art('0c0e12')
def heavy_star():
    c = band(IRON, cy=8.6, out=6.6, into=5.2) | line((4, 3), (4, 14), colours='535d68 333a43') | line((11, 3), (12, 13), colours='535d68 333a43') | line((7, 1), (8, 6), colours='78838e') | line((2, 9), (13, 10), colours='535d68 333a43')
    c |= {(6, 0): '78838e', (7, 0): 'a3adb6', (8, 0): '78838e', (6, 1): '535d68', (8, 1): '535d68'}
    return c | {(7, 8): 'ffffff', (8, 8): 'd4ecff', (7, 9): 'd4ecff', (8, 9): '8cc4ff', (6, 8): '5a9af0', (9, 8): '5a9af0', (7, 7): '8cc4ff', (8, 7): '5a9af0', (7, 10): '5a9af0', (8, 10): '3466b8', (6, 9): '3466b8', (9, 9): '3466b8'}


@art('2a1a0c')
def burning_glass():
    c = solid(round_(8.6, 6.2, 6.2), BRONZE) | solid(round_(8.6, 6.2, 4.4), '9c6a30 c99349 edc27e f8dca4 fff0d0', light=(1, 1))
    return c | line((4, 11), (1, 14), colours='6d4327 93613a', width=2) | {(10, 4): 'ffffff', (11, 4): 'fffbe0', (10, 5): 'fff0a0', (11, 3): 'fff0a0', (12, 4): 'ffc84a', (10, 3): 'ffc84a'}


@art('1a1d22')
def the_cage():
    c = {}
    for x in range(1, 15):
        for y in range(3, 13):
            t = 3 + 1.4 * math.cos((x - 7.5) / 7 * 1.4)
            if y < 5 - 0.3 * abs(x - 7.5) or y > 12 - .2 * abs(x - 7.5): continue
            if (x + y) % 3 == 0 or (x - y) % 3 == 0: c[x, y] = ('a3adb6', '78838e', '535d68')[(x + y // 2) % 3]
    c |= {(x, 3): 'a3adb6' for x in range(3, 13)} | {(x, 12): '535d68' for x in range(3, 13)} | line((12, 12), (14, 14), (15, 15), colours='333a43 535d68')
    return c | {k: v for k, v in {(1, 11): 'f0e6a8', (2, 11): 'f8f2c8', (3, 11): 'f0e6a8', (1, 12): 'f8f2c8', (2, 12): '8a7c40', (3, 12): 'f0e6a8', (1, 13): 'f0e6a8', (2, 13): '8a7c40', (3, 13): 'd8cc88', (1, 14): 'd8cc88', (2, 14): 'd8cc88', (3, 14): 'c0b270'}.items()}


@art('24262a')
def dragnet():
    c = solid(round_(7.5, 7.8, 6.6), '4a4d52 62666c 7e8288 9a9ea2 b4b7b8')
    for x, y in list(c):
        if (x + 2 * y) % 5 == 0 or (2 * x - y) % 5 == 0: c[x, y] = '34373c'
        if (x + 2 * y) % 5 == 0 and (2 * x - y) % 5 == 0: c[x, y] = 'c6c8c6'
    for x, y in ((10, 11), (4, 5)): c |= {(x, y): '0e3a34', (x + 1, y): '1e6a5c', (x, y + 1): '08201e', (x + 1, y + 1): '0e3a34', (x, y - 1): '58c8a8', (x - 1, y): '08201e'}
    return c | line((13, 12), (15, 15), colours='9a9ea2 62666c')


@art('3f2608')
def golden_lance():
    c = line((1, 15), (14, 1), colours='e0a93a ffe28c') | line((2, 15), (14, 2), colours='a86f1f') | {(15, 0): 'ffffff', (14, 1): 'fff4c0'}
    c |= {(4, 9): 'ffe28c', (3, 10): 'e0a93a', (5, 10): 'fff4c0', (4, 11): 'ffe28c', (5, 12): 'e0a93a', (6, 13): 'a86f1f', (7, 13): '5a3a12', (6, 11): 'a86f1f', (6, 12): 'e0a93a', (7, 12): 'a86f1f', (3, 9): 'fff4c0'}
    return c | {(11, 5): 'b42a2c', (12, 5): 'd24a42', (13, 6): 'b42a2c', (12, 6): 'b42a2c', (14, 7): '8a1c20', (13, 5): 'd24a42', (14, 6): 'd24a42', (15, 8): 'b42a2c', (12, 4): '8a1c20', (13, 7): '8a1c20'}


for state in ('', '_run', '_broken'):
    def jawbone(state=state):
        bone = '8a744a b09a68 cfbb88 e6d8ac f8f0d0'
        snap = 2 if state == '_broken' else 0
        c = solid([(1, 15), (1, 12.4), (7, 9), (11, 5), (12.4, .6), (15.4, 1.4), (14.4, 7), (10, 12), (4, 15.4)], bone)
        if snap: c = {(x + (x > 8), y - (x > 8)) if x > 8 else (x, y): v for (x, y), v in c.items() if (x + 2 * y) % 40 not in (27,) and x != 8}
        teeth = ((2, 11), (4, 10), (6, 9), (8, 7), (9, 5), (10, 3))
        for i, (x, y) in enumerate(teeth):
            red = state == '_run' and i < 4
            if snap and x == 8: continue
            c |= {(x, y): 'd23030' if red else 'fffbe8', (x, y - 1): '8a1c20' if red else 'e6d8ac'}
        return c | {(2, 13): '5a3a24', (3, 14): '5a3a24', (4, 13): '86603e', (3, 12): '86603e', (5, 14): '5a3a24'}
    art('33280f', 'jawbone' + state)(jawbone)


@art('14100c')
def sauls_javelin():
    c = line((1, 14), (10, 5), colours='5f4f3e 7b6852') | line((2, 14), (10, 6), colours='2a221c')
    return c | solid([(9.4, 6.8), (9.8, 3.4), (15.8, .2), (12.8, 6.4)], '4e5966 7a8794 a9b4bd dbe2e6 ffffff') | {(9, 5): 'ffe28c', (10, 6): 'e0a93a', (8, 6): 'e0a93a', (9, 7): 'a86f1f', (9, 6): 'fff4c0'} | line((11, 5), (15, 1), colours='ffffff')


@art('2c2216')
def olifant():
    c = {}
    for i in range(41):
        t = i / 40; a = math.radians(200 - 165 * t); x, y = 6.8 + math.cos(a) * 5.6, 5.2 + math.sin(a) * 6.8; r = .6 + 2.4 * t
        for px in range(16):
            for py in range(16):
                d = math.hypot(px - x, py - y)
                if d <= r: c[px, py] = 'a89878' if (px - x) + (py - y) > r * .7 else 'fbf6e4' if (px - x) + (py - y) < -r * .5 else 'e2d6b8'
        if i in (12, 13, 26, 27):
            for px in range(16):
                for py in range(16):
                    if math.hypot(px - x, py - y) <= r and abs((px - x) * -math.sin(a) + (py - y) * math.cos(a)) < .9: c[px, py] = 'e0a93a' if px + py < x + y + 1 else 'a86f1f'
    return {k: v for k, v in c.items()} | {(10, 7): '2c2216', (11, 7): '1a130c', (12, 7): '1a130c', (13, 7): '2c2216', (10, 6): '5a4a30', (11, 6): '1a130c', (12, 6): '2c2216', (13, 6): '5a4a30', (12, 9): '5a4a30', (12, 10): '5a4a30', (1, 3): 'e0a93a', (1, 2): 'ffe28c'}


@art('08080a')
def witchs_pit():
    c = band('1c1a20 2c2a32 403e48 5a5864 7a7886', out=7.4, into=5.4) | {(x, y): '0c0b10' for x in range(16) for y in range(16) if round_(7.5, 7.5, 5.4)(x, y)}
    for k in range(10):
        a = k / 10 * math.tau; p = round(7.5 + math.cos(a) * 6.8), round(7.5 + math.sin(a) * 6.8); c |= {p: 'f4efe2', (p[0] + (1 if math.sin(a) ** 2 > .5 else 0), p[1] + (1 if math.sin(a) ** 2 <= .5 else 0)): 'cbc0ab'}
    face = {(6, 4): '8f959c', (7, 4): 'b8bec4', (8, 4): 'b8bec4', (9, 4): '8f959c'} | {(x, y): 'b8bec4' for x in range(5, 11) for y in range(5, 9)} | {(x, 9): '8f959c' for x in range(6, 10)} | {(7, 10): '8f959c', (8, 10): '6a7078'}
    return c | face | {(6, 6): '14131a', (9, 6): '14131a', (6, 7): '3a3c44', (9, 7): '3a3c44', (7, 8): '3a3c44', (8, 8): '14131a', (4, 9): '3a3c44', (11, 9): '3a3c44', (4, 4): '3a3c44', (11, 4): '3a3c44'}


@art('2e2820')
def dry_bones():
    c = line((1, 2), (4, 5), (8, 6), (12, 5), (15, 2), colours='7a6440 a48c60')
    for x, y in ((1, 4), (4, 7), (7, 9), (10, 7), (13, 4)): c |= {(x, y): 'f4efe2', (x + 1, y): 'e4dcc9', (x, y + 1): 'cbc0ab', (x + 1, y + 1): '8c8172', (x, y + 2): 'f4efe2', (x + 1, y + 2): 'cbc0ab', (x - (x > 1), y): 'e4dcc9', (x, y + 3): 'aca08d', (x + 1, y + 3): '8c8172'}
    return c


@art('3f2608')
def circes_cup():
    c = solid([(1, 4), (12, .8), (13.4, 4.6), (10.4, 9.4), (6.4, 10.4), (2.6, 8.4)], GOLD)
    c |= {(x, y): ('5a2272', '7a3494', '9c54b8')[(x + y) % 3] for x, y in ((2, 4), (3, 4), (4, 3), (5, 3), (6, 3), (7, 2), (8, 2), (9, 2), (10, 2), (3, 5), (4, 4), (5, 4), (6, 4), (7, 3), (8, 3), (9, 3))} | {(1, 5): '9c54b8', (0, 6): '7a3494', (0, 7): '9c54b8', (1, 6): '7a3494', (0, 9): '7a3494'}
    c |= {(9, 10): 'a86f1f', (10, 11): 'e0a93a', (9, 11): 'ffe28c', (10, 12): 'a86f1f', (8, 14): 'ffe28c', (9, 14): 'e0a93a', (10, 13): 'e0a93a', (11, 13): 'e0a93a', (12, 12): 'a86f1f', (9, 13): 'ffe28c', (13, 12): 'a86f1f', (12, 13): 'a86f1f', (11, 14): 'a86f1f', (10, 14): 'e0a93a'}
    return c | {(13, 5): 'e0a93a', (14, 5): 'ffe28c', (15, 6): 'e0a93a', (15, 7): 'ffe28c', (14, 7): '5a3a12', (15, 8): 'e0a93a', (14, 8): 'a86f1f', (13, 9): 'e0a93a', (12, 9): 'a86f1f', (11, 9): 'a86f1f'}


@art('2c2010')
def plumb_line():
    c = line((7, 0), (1, 15), colours='a48c60 c8b286') | line((8, 0), (2, 15), colours='7a6440') | line((8, 0), (14, 15), colours='7a6440 a48c60') | line((9, 1), (15, 15), colours='4c3c24') | {(x, 9): 'a48c60' for x in range(4, 13)} | {(x, 10): '4c3c24' for x in range(4, 13)}
    return c | {(8, y): 'ffffff' for y in range(1, 10)} | {(7, 10): '78838e', (8, 10): 'a3adb6', (9, 10): '535d68', (7, 11): 'a3adb6', (8, 11): '78838e', (9, 11): '535d68', (7, 12): '78838e', (8, 12): '78838e', (9, 12): '333a43', (8, 13): '535d68', (8, 14): '333a43', (7, 9): '535d68', (9, 9): '535d68'}


@art('08261c')
def little_dragon():
    c = {}
    for a in range(-70, 300, 3):
        t = math.radians(a); r = 5.4; w = 1.5 if a < 200 else 1.5 - (a - 200) / 100
        for k in (-1, 0, 1):
            p = round(7.5 + math.cos(t) * (r + k * w * .8)), round(8.2 + math.sin(t) * (r + k * w * .8)); c[p] = ('e0a93a', '34986c', '66c496' if (a // 14) % 2 else '1e6a4c')[k + 1]
    c |= solid(round_(7.5, 8.2, 2.3), 'a9a4b8 cfcad8 ece8f0 ffffff ffffff') | {(9, 1): '66c496', (10, 1): '66c496', (11, 1): '34986c', (8, 2): '66c496', (9, 2): 'b0ecc8', (10, 2): 'ffe28c', (11, 2): '34986c', (7, 3): '34986c', (8, 3): 'e0a93a', (9, 3): 'e0a93a', (11, 0): 'e0a93a', (12, 0): 'ffe28c', (6, 1): 'ffe28c', (7, 2): 'ffe28c', (6, 4): 'ffe28c', (5, 5): 'e0a93a'}
    return c | {(1, 12): 'ffe28c', (13, 12): 'e0a93a', (14, 6): 'ffe28c', (1, 5): 'ffe28c'}


@art('241c10')
def fox_money():
    c = {k: v for k, v in band('5d4520 86652f b08a46 d6b46a f0d99a', out=6.8, into=-1).items() if k[0] < 8 and not (5 < k[0] and 5 < k[1] < 10)}
    c |= {(4, 4): '5d4520', (4, 11): '5d4520', (3, 7): '5d4520', (3, 8): '5d4520'} | {(x, y): '5d4520' for x, y in ((5, 5), (6, 5), (7, 5), (5, 10), (6, 10), (7, 10), (5, 6), (5, 7), (5, 8), (5, 9))}
    leaf = solid([(8, 1), (12, 2.4), (15.4, .8), (14.8, 7), (12.4, 12), (8, 14.6)], '1f4a1c 34702a 529a3c 82c458 bce68c')
    return c | leaf | {p: '1f4a1c' for p in ((8, 12), (9, 10), (10, 8), (11, 6), (12, 5), (13, 3), (11, 9), (12, 8), (9, 6), (9, 7))} | {(8, y): '34702a' for y in (5, 6, 9, 10)}


@art('162410')
def garland():
    c = {}
    for a in range(0, 360, 5):
        r = 5.6 + (a // 20 % 2) * .9; c[round(7.5 + math.cos(math.radians(a)) * r), round(8 + math.sin(math.radians(a)) * r)] = ('34702a', '529a3c', '82c458')[a // 25 % 3]
    for a in range(10, 360, 40): c[round(7.5 + math.cos(math.radians(a)) * 7.2), round(8 + math.sin(math.radians(a)) * 7.2)] = '82c458'
    return c | {(3, 3): 'd24a42', (4, 3): 'ec8070', (3, 4): '8a1c20', (4, 4): 'd24a42', (3, 2): 'ec8070', (11, 12): 'e6d86a', (12, 12): 'fff4a0', (11, 13): 'b0982c', (12, 13): 'e6d86a', (13, 12): 'e6d86a'}


@art('0a0806')
def without_yoke():
    c = solid([(0, 5), (4, 2.4), (8, 3), (10.6, 5), (9.6, 6.4), (11, 7.4), (9.4, 8.6), (6.6, 6.4), (3.6, 6.2), (1, 9)], DARKWOOD) | {(10, 5): 'c8b286', (10, 6): 'a48c60', (9, 7): 'c8b286', (10, 7): 'e6d6b0', (9, 8): 'a48c60'}
    c |= line((2, 7), (1, 11), (3, 14), (6, 14), (7, 10), (6, 6), colours='5f4f3e 43372c')
    return c | line((8, 7), (9, 10), (12, 11), (13, 14), colours='c8b286 a48c60') | {(12, 15): 'c8b286', (14, 15): 'a48c60', (13, 15): '7a6440'}


@art('33281a')
def shepherds_crook():
    c = {}
    for a in range(150, 400, 5): p = round(5.4 + math.cos(math.radians(a)) * 3.9), round(4.6 + math.sin(math.radians(a)) * 3.9); c[p] = 'e6d6b0' if a < 270 else 'c8b286'
    c |= line((9, 6), (14, 15), colours='c8b286 e6d6b0') | line((10, 6), (15, 15), colours='7a6440') | {(1, 6): 'c8b286', (2, 7): 'e6d6b0', (8, 1): 'a48c60', (10, 5): '7a6440', (10, 4): '7a6440'}
    return c | {(5, 1): 'ffe28c', (5, 2): '5a3a12', (5, 3): 'ffe28c', (4, 4): 'ffe28c', (5, 4): 'e0a93a', (6, 4): 'a86f1f', (4, 5): 'e0a93a', (5, 5): 'e0a93a', (6, 5): 'a86f1f', (3, 6): 'ffe28c', (4, 6): 'e0a93a', (5, 6): 'a86f1f', (6, 6): 'a86f1f', (7, 6): '5a3a12', (5, 7): '5a3a12'}


@art('33281a')
def wooden_crook():
    c = {}
    for a in range(150, 400, 5): p = round(5.4 + math.cos(math.radians(a)) * 3.9), round(4.6 + math.sin(math.radians(a)) * 3.9); c[p] = ('5a4630', '7a6248', '94795a')[a // 15 % 3]
    return c | line((9, 6), (14, 15), colours='7a6248 94795a 5a4630') | line((10, 6), (15, 15), colours='3c2e20') | {(1, 6): '94795a', (12, 9): '94795a', (8, 1): '3c2e20', (13, 10): '7a6248', (11, 12): '5a4630', (10, 5): '3c2e20'}


@art('3f2608')
def noblesse_oblige():
    c = {}
    for i, (x, y) in enumerate(((1, 0), (1, 3), (2, 6), (4, 8), (10, 8), (12, 6), (13, 3), (13, 0))):
        lit = i in (1, 3); a, b, d = ('fffbe0', 'ffe28c', 'e0a93a') if lit else ('ffe28c', 'e0a93a', 'a86f1f'); c |= {(x, y): a, (x + 1, y): b, (x, y + 1): b, (x + 1, y + 1): d}
        if i < 4: c[x + 1, y + 2] = 'a86f1f'
        else: c[x, y + 2] = 'a86f1f'
    c |= solid([(5, 9), (11, 9), (11, 12.6), (8, 15.9), (5, 12.6)], GOLD)
    return c | {(x, y): 'ece6d8' if x + y < 19 else 'c0b8a4' for x in (7, 8) for y in range(10, 14)} | {(6, y): 'ffffff' for y in (10, 11, 12)} | {(9, y): 'c0b8a4' for y in (10, 11, 12)}


@art('16121a')
def major_arcana():
    c = solid([(2, 4), (10, 4), (10, 15.6), (2, 15.6)], '9c8a68 c0ae88 dccca6 f0e4c4 fffaea', soft=5)
    c |= {(x, y): ('4a2a5c', '7a4a90')[(x + y) % 2] for x in range(3, 9) for y in range(5, 14)} | {(x, y): '16141c' for x, y in ((2, 9), (3, 9), (4, 9), (5, 9), (6, 9), (7, 9), (8, 9), (9, 9), (5, 10), (6, 11), (5, 8), (7, 8), (4, 7), (8, 7), (4, 11), (6, 5), (6, 6), (6, 12), (6, 13), (6, 14))}
    card = solid([(6, 1.8), (13, .4), (15.4, 9), (9, 10.8)], 'c0ae88 dccca6 f0e4c4 fffaea ffffff', soft=5)
    return c | card | {(10, 3): 'e8a82c', (11, 3): 'e8a82c', (9, 4): 'e8a82c', (10, 4): 'ffe28c', (11, 4): 'ffe28c', (12, 4): 'e8a82c', (10, 5): 'e8a82c', (11, 5): 'e8a82c', (10, 7): 'b42a2c', (12, 7): 'b42a2c', (11, 8): '3a5a9c', (12, 2): 'b42a2c', (8, 3): 'b42a2c', (13, 6): '3a5a9c'}


for out in (False, True):
    def tongue(out=out):
        c = line((1, 14), (3, 12), colours='6d4327 93613a', width=2) | {(3, 10): 'c99349', (4, 11): 'edc27e', (5, 12): 'c99349', (6, 13): '6d471f', (2, 9): '9c6a30'}
        if not out: return c | solid([(4, 10.6), (6.6, 6), (10, 3.6), (13.4, .6), (12, 4), (15.2, 2.8), (12, 6.6), (9, 9.4), (5.6, 12)], '3e2a14 5e4020 7c5a2e 9a7640 b89458') | line((6, 10), (11, 5), colours='b89458') | {(13, 3): '3e2a14', (14, 2): '3e2a14'}
        c |= {k: v for k, v in (line((5, 10), (8, 8), (7, 5), (10, 4), (12, 5), (14, 2), (13, 0), colours='ff8a2a ffb45a', width=2) | line((14, 3), (15, 3), colours='ff8a2a')).items()}
        return c | {(13, 0): 'fff0c0', (15, 3): 'fff0c0', (8, 7): 'ffe0a0', (10, 4): 'ffe0a0', (12, 4): 'ffe0a0'}
    art('4a1c0a' if out else '2a1a0c', 'tongue_of_flame' + ('_out' if out else ''))(tongue)


@art('3a4250')
def the_bubble():
    c = {}
    for a in range(0, 360, 4): c[round(6.8 + math.cos(math.radians(a)) * 5.6), round(6.4 + math.sin(math.radians(a)) * 5.6)] = 'e8eef2' if 170 < a < 290 else 'a9b6c2'
    film = 'c0e8f8 d8d0f8 f8d0ec f8ecc8 d0f4d8'.split()
    c |= {(x, y): film[int((x * .8 + y * 1.3 + math.sin(x) * 1.2)) % 5] for x in range(16) for y in range(16) if round_(6.8, 6.4, 4.8)(x, y) and (x, y) not in c}
    return c | line((11, 11), (15, 15), colours='a9b6c2 7d8a98') | line((11, 12), (14, 15), colours='4d5866') | {(4, 4): 'ffffff', (5, 3): 'ffffff', (4, 5): 'ffffff'}


@art('4a2408')
def the_lodger():
    c = solid([(8, .4), (11.6, 5), (13.4, 9.6), (11.6, 14), (7.6, 15.6), (3.6, 14), (2, 9.6), (4.4, 5)], 'a8541a cc7a24 e8a03a f8c468 ffe8a8')
    worm = {}
    for a in range(-60, 290, 6): r = 3.6 - (a + 60) * .0052; worm[round(7.6 + math.cos(math.radians(a)) * r), round(9.6 + math.sin(math.radians(a)) * r)] = 'f4ecdc' if a % 24 else 'cbb8a0'
    return c | worm | {(9, 6): '5a2a20', (6, 3): 'fff8dc', (6, 4): 'fff8dc', (5, 5): 'ffe8a8'}


@art('0a120c')
def hydras_head():
    # In profile, jaws open to the right.
    c = solid([(0, 14.6), (0, 5), (3, 1.6), (8, 1), (13, 3.4), (15.6, 5.6), (14.4, 7.4), (9, 7.4), (7, 9), (8.4, 11), (13.6, 11), (13, 13.6), (8, 14.6)], '16241a 223828 34523a 4c7050 7a9c6c')
    for x, y in list(c):
        if (x + y * 2) % 4 == 0 and x < 8 and y > 3: c[x, y] = '16241a'
    c |= {(x, y): '5a1420' for x, y in ((8, 8), (8, 9), (9, 8), (9, 9), (8, 10), (9, 10), (10, 9), (7, 9))} | {(10, 10): 'b42a2c', (11, 9): 'd24a42', (12, 10): 'b42a2c', (13, 9): 'd24a42', (11, 10): 'b42a2c'}
    c |= {(x, y): 'f4efe2' for x, y in ((13, 8), (13, 9), (10, 8), (12, 10), (10, 10))} | {(14, 5): '0a120c', (3, 1): '4c7050', (1, 2): '34523a', (0, 3): '34523a', (5, 0): '4c7050'}
    return c | {(8, 3): '16241a', (9, 3): '16241a', (10, 4): '16241a', (8, 4): 'ffd23a', (9, 4): 'fff08a', (9, 5): 'e09a1c', (8, 5): '16241a'}


if __name__ == '__main__':
    for draw in ART.values(): draw()
    print(len(ART))
