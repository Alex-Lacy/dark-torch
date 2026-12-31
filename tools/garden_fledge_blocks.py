"""Draws what stands about the loft, the nest box, the perch, the crate, the landing board and the pennant: their textures, their models with everything
that names them, the egg's sprite, the flecks of down, and the icons of the loft's page. Run from the
repository root with Python and Pillow. First-draft art by Opus: needs Astra review."""
import json
import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path('src/main/resources/assets/darktorch')


def hexes(s):
    return [tuple(bytes.fromhex(h)) for h in s.split()]


BOARD = hexes('4f4536 6b5e4a 83745c 97876c a99a7e bdaf93')
ROOF = hexes('2a2225 3b3032 4e4040 625150 786663')
STRAW = hexes('7d5f28 a5833c c6a553 dfc278 efdca0')
POST = hexes('3a2d22 54422f 6d573e 85704f 9b8663 b19d79')
CORD = hexes('6a5636 96794c bb9c66 d8bd86')
IRON = hexes('1f2225 34393d 4c5257 6a7177 8d959a')
CANE = hexes('3f2a18 6b4726 946838 b98a4c d8ad69 efcd8e')
HIDE = hexes('2c1a14 4a2a1d 6c3e28 8b5636 a9724a')
LIME = hexes('8f8468 b9ad8c d9cfae ece4c8 f8f3df')
CLOTH = hexes('6e1512 9c2119 c8331f e24f2a f27a45')
GOLD = hexes('7a5312 b9841f e8b93a ffe27a')


def save(where, name, cells):
    im = Image.new('RGBA', (16, 16))
    for (x, y), c in cells.items():
        im.putpixel((x, y), (*c, 255))
    (ROOT / f'textures/{where}').mkdir(parents=True, exist_ok=True)
    im.save(ROOT / f'textures/{where}/garden_fledge_{name}.png')


def pick(ramp, t):
    return ramp[max(0, min(len(ramp) - 1, round(t)))]


# ---- Textures ----

def boards():
    """Four old boards, each a tone of its own, silvered along the top, with a split, two knots and the nails that hold them."""
    r, cells = random.Random(5), {}
    for n in range(4):
        tone, grain = (3.3, 2.6, 3.7, 2.9)[n], [r.randrange(16) for _ in range(3)]
        for x in range(16):
            wave = round(0.8 * math.sin(x * math.tau / 16 + n * 2))
            for y in range(4):
                t = tone + (0.9 if y == 0 else -2.6 if y == 3 else 0)
                if y == 1 + (wave > 0) and (x - grain[0]) % 16 < 7: t -= 0.9
                if y == 2 - (wave > 0) and (x - grain[1]) % 16 < 4: t += 0.8
                cells[x, n * 4 + y] = pick(BOARD, t)
    for x, y in ((4, 5), (11, 13)):
        cells[x, y] = cells[x + 1, y + 1] = BOARD[1]
        cells[x + 1, y] = BOARD[0]
        cells[x, y + 1] = BOARD[2]
    for x in range(9, 15): cells[x, 9 + (x > 11)] = BOARD[1]
    for n in range(4):
        for x in (1, 14): cells[x, n * 4 + 1] = IRON[2]
    save('block', 'boards', cells)


def shingles():
    """Overlapping shakes, dark with weather, uneven at the foot; a little moss where they stay wet."""
    r, cells, moss = random.Random(9), {}, hexes('4a5236 626c46')
    for row in range(4):
        for k in range(4):
            tone, x0, drop = 1.9 + r.choice((-0.6, 0, 0.5)), k * 4 + (row % 2) * 2, r.random() < 0.3
            for x in range(4):
                for y in range(4):
                    t = tone + (0.6 if y == 2 else 1.3 if y == 3 else -1.6 if y == 0 else 0) - (1.3 if x == 3 else 0) - (0.8 if drop and y == 3 else 0)
                    cells[(x0 + x) % 16, row * 4 + y] = pick(ROOF, t)
    for x, y in ((3, 7), (4, 7), (4, 6), (11, 15), (12, 15), (10, 15), (13, 3), (14, 3)): cells[x, y] = moss[(x + y) % 2]
    save('block', 'shingles', cells)


def straw():
    """Stalks lying every way over one another."""
    r, cells = random.Random(3), {(x, y): STRAW[0] for x in range(16) for y in range(16)}
    for n in range(46):
        x, y, a, long = r.uniform(0, 16), r.uniform(0, 16), r.choice((0.25, -0.3, 0.9, -0.8, 0.05, 2.0)), r.randint(5, 9)
        tone = 1 + 2.4 * n / 46 + r.uniform(-0.4, 0.6)
        for i in range(long):
            px, py = round(x + i * math.cos(a)) % 16, round(y + i * math.sin(a)) % 16
            cells[px, py] = pick(STRAW, tone + (0.8 if i == long - 1 else 0))
            below = (px, (py + 1) % 16)
            if r.random() < 0.5: cells[below] = STRAW[0]
    save('block', 'straw', cells)


def wisps():
    """Loose stalks hanging over an edge, with nothing between them."""
    cells = {}
    for x, long in enumerate((3, 0, 4, 0, 0, 2, 0, 5, 0, 3, 0, 0, 4, 0, 2, 0)):
        for y in range(long): cells[x, y] = pick(STRAW, (3.4 if x % 4 else 2.4) - 0.5 * y)
        if long > 3: cells[x + 1, long - 1] = cells.pop((x, long - 1))
    save('block', 'wisps', cells)


def hole():
    """The dark inside, with a little straw at the bottom of it."""
    cells = {(x, y): ((24, 18, 15) if y < 9 else (34, 25, 18)) for x in range(16) for y in range(16)}
    for x in range(16):
        h = (1, 2, 1, 3, 2, 1, 2, 3)[x % 8]
        for y in range(16 - h, 16): cells[x, y] = STRAW[0] if y == 16 - h else pick(STRAW, 0.6 + 0.4 * (x % 3))
    save('block', 'hole', cells)


def post():
    """A barked pole, rubbed pale where feet and hands have been: grain running down it, and a long split."""
    r, cells = random.Random(21), {}
    tones = [2.6, 3.4, 4.1, 3.6, 2.8, 2.2, 3.1, 3.9, 3.3, 2.4, 2.9, 3.8, 4.2, 3.4, 2.5, 2.0]
    for x in range(16):
        for y in range(16):
            cells[x, y] = pick(POST, tones[(x + (1 if (y + x // 5) % 16 in (6, 7, 8) else 0)) % 16] - 0.2 + 0.4 * math.sin(y * math.tau / 16 + x))
    for y in range(3, 12): cells[8 + (y > 7), y] = POST[0]
    for x, y in ((3, 11), (12, 4)):
        cells[x, y] = POST[0]
        cells[x - 1, y] = cells[x + 1, y] = cells[x, y - 1] = cells[x, y + 1] = POST[1]
    save('block', 'post', cells)
    cells = {(x, y): pick(POST, 4.4 - 1.5 * (int(math.hypot(x - 7.3, y - 7.8) * 1.0) % 2) - 0.12 * math.hypot(x - 7, y - 7)) for x in range(16) for y in range(16)}
    for i in range(5): cells[8 + i, 7 - i // 2] = POST[0]
    save('block', 'post_end', cells)


def cord_and_iron():
    save('block', 'cord', {(x, y): pick(CORD, (0.2, 2.2, 1.5)[y % 3] + (0.9 if (x + y // 3) % 4 == 0 else 0)) for x in range(16) for y in range(16)})
    save('block', 'iron', {(x, y): pick(IRON, 2 + (1.5 if y % 4 == 0 else -1 if y % 4 == 3 else 0) + (0.7 if (x * 5 + y * 3) % 11 == 0 else 0)) for x in range(16) for y in range(16)})


def weave(x, y, tone=0.0):
    """Canes going over and under stakes that stand four apart."""
    stake, row = x % 4, y % 2
    over = ((x + 2) // 4 + y // 2) % 2
    t = 2.9 + tone + (0.5 if row == 0 else -0.7)
    if stake == 0: t = 3.6 + tone if not over and row == 0 else t - 1.0 if not over else t + 0.2
    elif stake in (1, 3) and not over: t -= 0.5
    return pick(CANE, t)


def wicker():
    r = random.Random(12)
    save('block', 'wicker', {(x, y): weave(x, y, 0.5 * math.sin((x // 4) * 2.1 + y // 2) + r.choice((0, 0, 0, -0.5, 0.4))) for x in range(16) for y in range(16)})
    # The thick plait round an edge: strands lying aslant, light on their upper side.
    save('block', 'plait', {(x, y): pick(CANE, (4.4, 3.8, 2.9, 1.7)[(x + y) % 4] + (0.4 if y % 4 == 0 else -0.5 if y % 4 == 3 else 0)) for x in range(16) for y in range(16)})


def crate_front():
    """The side the birds look out of: two arched doors, dark, with straw at the foot of each and three bars, and round each a pale rim."""
    cells = {(x, y): weave(x, y) for x in range(16) for y in range(16)}
    arch = ['..rrr..', '.r###r.', 'r#####r', 'r#####r', 'r#####r', 'r#####r']
    for x0 in (1, 8):
        for j, row in enumerate(arch):
            for i, ch in enumerate(row):
                x, y = x0 + i, 9 + j
                if ch == 'r': cells[x, y] = LIME[3 if j < 2 or i == 0 else 2]
                if ch == '#': cells[x, y] = CANE[3 if j > 1 else 2] if i == 3 else (20, 14, 11) if j < 4 else STRAW[2] if (i + j) % 3 else STRAW[1]
    save('block', 'crate_front', cells)


def crate_lid():
    """Weave, with a flying bird on it in limewash, as the owner's sign, and two straps across."""
    r = random.Random(4)
    cells = {(x, y): weave(y, x, r.choice((0, 0, 0.4))) for x in range(16) for y in range(16)}
    for y in range(16):
        for x in (2, 13): cells[x, y] = pick(HIDE, 2.4 + (0.9 if y % 4 == 1 else 0))
    bird = ['....##....', '#...##...#', '##..##..##', '##########', '.########.', '...####...', '....##....', '...####...']
    for j, row in enumerate(bird):
        for i, ch in enumerate(row):
            if ch == '#': cells[3 + i, 4 + j] = LIME[4 if j < 4 else 3]
            elif (3 + i, 4 + j) in cells and any(0 <= j + b < 8 and 0 <= i + a < 10 and bird[j + b][i + a] == '#' for a, b in ((0, -1),)): cells[3 + i, 4 + j] = CANE[0]
    save('block', 'crate_lid', cells)


def strap():
    save('block', 'strap', {(x, y): pick(HIDE, 2.6 + (1.2 if y % 4 == 1 else -1.2 if y % 4 == 3 else 0) - (0.8 if (x + y // 4) % 5 == 0 else 0)) for x in range(16) for y in range(16)})


# Where the six markers go on a landing board that faces north: the middle of each socket, x and y, first home first, clockwise as you look at it.
MARKERS = ((8, 13), (4, 11), (4, 7), (8, 5), (12, 7), (12, 11))


def dial():
    """A limewashed round, cracked with weather, in a dark rim, and six sockets in it, the first with a gold edge."""
    r, cells = random.Random(8), {}
    for x in range(16):
        for y in range(16):
            d = math.hypot(x + .5 - 8, y + .5 - 7)
            if d > 6.35: continue
            t = 3.2 + r.choice((0, 0, 0.4, -0.4)) - 0.7 * (y > 10) - 0.4 * (x > 11)
            cells[x, y] = POST[1 if (x + y) % 5 else 2] if d > 5.6 else pick(LIME, t)
    for x, y in ((5, 6), (6, 7), (9, 8), (10, 8), (6, 10)): cells[x, y] = LIME[1]
    for x, y in ((7, 6), (8, 6), (7, 7), (8, 7)): cells[x, y] = IRON[1 if y == 7 else 3]
    for n, (mx, my) in enumerate(MARKERS):
        u, v = 16 - mx, 16 - my
        for i in range(-1, 1):
            for j in range(-1, 1): cells[u + i, v + j] = (30, 22, 18) if j < 0 else (52, 39, 30)
        if n == 0:
            for i, j in ((-2, -1), (-2, 0), (1, -1), (1, 0), (-1, 1), (0, 1)): cells[u + i, v + j] = GOLD[2 if j < 1 else 1]
    save('block', 'dial', cells)
    # What stands in a socket: a turned peg, in greys for its bird's colour.
    c = dict(zip('abcd', hexes('8a8a8a c8c8c8 eeeeee ffffff')))
    save('block', 'marker', {(6 + x, 6 + y): c[ch] for y, row in enumerate(('cddc', 'dccb', 'cbbb', 'baab')) for x, ch in enumerate(row)} | {(x, y): c['b'] for x in range(6, 10) for y in range(10, 12)})


def pennant_textures():
    """The cloth, whole: red with a broad pale band, a hem along its edge, and two points at its end. It's sixteen long and ten high, at the top of the picture."""
    cells = {}
    for x in range(16):
        top, foot = 0.13 * x, 10 - 0.13 * x
        for y in range(10):
            if y + .5 < top or y + .5 > foot: continue
            if x > 10 and abs(y + .5 - 5) < (x - 10) * .5: continue
            fold = 0.7 * math.sin(x * 1.15 + 0.6 + y * 0.12)
            band = abs(y + .5 - 5) < 1.6
            hem = y + .5 < top + 1 or y + .5 > foot - 1
            cells[x, y] = pick(LIME, 3.4 + fold) if band else pick(CLOTH, (1.1 if hem and y > 5 else 2.5) + fold)
    for y in range(10): cells[0, y] = CORD[2 if y % 3 else 3]
    save('block', 'pennant', cells)
    # The pole: limed and red by turns at its top, so that from any side there's something to see.
    bands = {}
    for x in range(16):
        for y in range(16):
            red = (y // 4) % 2 == 0
            t = (0.6 if x % 2 == 0 else -0.5) - (0.9 if y % 4 == 3 else 0)
            bands[x, y] = pick(CLOTH, 2.5 + t) if red else pick(LIME, 3.2 + t)
    save('block', 'pennant_pole', bands)
    save('block', 'gilt', {(x, y): pick(GOLD, 2.2 - 0.12 * (y % 8) + (0.8 if (x + y) % 7 == 0 else 0) - (0.9 if y % 8 == 7 else 0)) for x in range(16) for y in range(16)})


def down_flecks():
    """Four tufts of shed down, in greys for the bird's own colour: two curled feathers and two puffs."""
    c = dict(zip('abcd', hexes('9a9a9a c4c4c4 e6e6e6 ffffff')))
    drawn = [['......c.', '....cdc.', '...cdcb.', '..cdcb..', '.cdcb...', '.dcb....', 'ac......', 'a.......'],
             ['........', '.ccc....', 'cdddcc..', 'b.bcddc.', '....bcdc', '......cb', '......a.', '........'],
             ['........', '..c.c...', '...dcc..', '.cdddc..', '..cddcb.', '..bcb...', '...a....', '........'],
             ['........', '........', '...c....', '..cdc...', '...dcb..', '..b.a...', '........', '........']]
    for n, rows in enumerate(drawn):
        im = Image.new('RGBA', (8, 8))
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch != '.': im.putpixel((x, y), (*c[ch], 255))
        (ROOT / 'textures/particle').mkdir(parents=True, exist_ok=True)
        im.save(ROOT / f'textures/particle/garden_fledge_down_{n}.png')
    tell('particles/garden_fledge_down', {'textures': [f'darktorch:garden_fledge_down_{n}' for n in range(4)]})


def egg_sprite():
    """Cream above and, from the bottom, the colour of where it has been; on a wisp of straw."""
    c = dict(zip('kabcdeEFGHstuv', hexes('4b3d2e a89a7c cfc3a6 e5dcc5 f3ecdb fffaf0 6b2410 a83c14 d2511d e97a42 6b4f20 a5833c d0b060 efdca0')))
    rows = ['................',
            '......kkkk......',
            '.....kcddbk.....',
            '....kcdeedbk....',
            '....kddeedcak...',
            '...kcdedddcbk...',
            '...kcddddccbak..',
            '..kcdddddccbak..',
            '..kGcdHGcccGbk..',
            '..kGHHHGGcGGEk..',
            '..kGHHGGGGGFEk..',
            '..kFGGGGGGFFEk..',
            '.s.kFGGGGFFEk.t.',
            '.tukkFFFFFEkkus.',
            's.utvkkkkkkvtu.t',
            '..s.tsutuvst.s..']
    save('item', 'egg', {(x, y): c[ch] for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != '.'})


def page_icon():
    """For the loft's page: a chick with a halo, looking out."""
    c = dict(zip('khgGdDlwebBy', hexes('3a2a1c ffd84a d99a1e fff0a8 b08a5a 8c6a40 cfa873 ffffff 181214 e8a33a b5741f f2dfb4')))
    rows = ['................',
            '....hhGGGhhh....',
            '...hh......hg...',
            '....ghhhhhgg....',
            '................',
            '....kkkkkkkk....',
            '...klllllllDk...',
            '..kllllllddDDk..',
            '..kweddddddweDk.',
            '..keeddbbddeeDk.',
            '.kkddddBBddddDkk',
            'kldddyyyyyydddDk',
            'kDkdyyyyyyyyDkDk',
            '.kkDyyyyyyyyDkk.',
            '...kDDyyyyDDk...',
            '....kbbkkbbk....']
    save('gui', 'page', {(x, y): c[ch] for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != '.'})


SIGNS = {
    # You were hit, or out in a storm, or somewhere dark: a cloud and its lightning.
    'outing_stormbird': ('khgdwyoY', '1d2027 3a404c 5c6675 87919f b9c2cc ffd84a d99a1e fff0a8', [
        '......kkk.......', '.....kwwwkk.....', '...kkwwwwddk....', '..kwwkwwdddkkk..', '..kwwwdddddwwdk.', '.kkwddddddwddggk', 'kwwdddggddddgggk', 'kwddggggggggghhk', 'kdgggghhggghhhhk', '.khhhkkhhhkkhhk.',
        '..kkkykkkkykkk..', '....kyyk.kyk....', '...kyyyykkyok...', '...kkkyok.kok...', '.....kok..kk....', '.....kk.........']),
    # Let go far off: a bird high over the last of the hills, and the way back.
    'outing_racer': ('kbBgGlwp', '24303a f3ead2 c9b88f 4f7a4a 38593a 79a565 ffffff e8a33a', [
        '................', '..kk........kk..', '.kbbkk....kkbbk.', '.kbbbbkkkkbbbbk.', '..kkbbbbbbbbkk..', '....kkbbbBkk....', '......kBBk......', '.......kk.......', '...........kkk..', '......kkk.kllgk.',
        '....kkllgklggGGk', '.kkkllggggkgGGGk', 'kllllggwgGGGGGGk', 'klggwgggGGwGGGGk', 'kgGGGGwGGGGGGGk.', '.kkkkkkkkkkkkk..']),
    # Let go near by, and caught: it drops to a gloved fist.
    'outing_stooper': ('kbBrRhHw', '2a1a14 f3ead2 c9b88f 8b5636 6c3e28 b98a5c 4a2a1d ffffff', [
        'kk............kk', 'kbk....kk....kbk', '.kbkk.kbbk.kkbk.', '.kbbbkbbbbkbbbk.', '..kBbbbbbbbbBk..', '...kkBbbbbBkk...', '.....kBbbBk.....', '......kBBk......', '.......kk.......', '...kkkkkkkk.....',
        '..khhkhhkhhkkk..', '..krrkrrkrrkhhk.', '..krrkrrkrrkrrk.', '..kRRkRRkRRkrRk.', '...krrrrrrrrRk..', '....kHHHHHHHk...']),
    # It rode home with you: in its basket, looking over the rim.
    'outing_hearthbird': ('kbBdeoOwWcC', '3a2415 cfa873 b08a5a 8c6a40 181214 e8a33a b5741f ffffff d8ad69 b98a4c 7a5128', [
        '................', '......kkkk......', '.....kbbbbk.....', '....kbbbbBBk....', '....kwebbweBk...', '....keebbeeBk...', '....kbbooBBBk...', '...kkBBOOBBdkk..', '.kkkkkkkkkkkkkk.', 'kWcWcWcWcWcWcWck',
        'kkkkkkkkkkkkkkkk', '.kWWccWWccWWcCk.', '.kccCCccCCccCCk.', '.kWWccWWccWWcCk.', '..kcCCccCCccCk..', '...kkkkkkkkkk...']),
    # None yet: an empty place.
    'outing_none': ('kd', '6b6459 8f877a', [
        '................', '................', '................', '......kddk......', '....k......k....', '................', '...k........k...', '...d........d...', '...d........d...', '...k........k...',
        '................', '....k......k....', '......kddk......', '................', '................', '................']),
}
FORMS = {
    'plain': ['................', '................', '...kkkkk........', '..kbbbbbk.......', '..kbebbbk.......', 'kkoobbbbkk......', '..kbbbbbbbkk....', '..kbbbbsbbbbkk..', '..kbbbbsssbbbbk.', '...kbbbbssssbbkk',
              '...kbbbbbsssskbk', '....kkbbbbbbk.k.', '......kkkbkk....', '.......kok......', '.......kok......', '......kook......'],
    'racer': ['................', '................', '................', '................', '..kkkk..........', '.kbbbbk.........', 'kkebbbk......kk.', 'oobbbbkkkkkkkbk.', '.kbbbbbbbbbbbbkk', '..kbbbssssssssbk',
              '..kbbbbsssssssss', '...kkbbbbbbbkkkk', '.....kkkkkkk....', '.......ko.......', '.......ko.......', '......koo.......'],
    'stooper': ['.....kkkkk......', '....kbbbbbk.....', '..kkebbbbbk.....', '..oobbbbbbk.....', '...kbbbbbk......', '..kbbbbbbbk.....', '..kbbbbsbbbk....', '..kbbbbssbbbk...', '..kbbbbbssbbk...', '...kbbbbbssbbk..',
                '....kbbbbbssbbk.', '.....kkbbbkkbbk.', '......kokokkkk..', '......ko.ko.....', '......ko.ko.....', '.....koo.koo....'],
    'stormbird': ['................', '................', '................', '................', '................', '.........kk.....', '......kkkhkkkkk.', '..kkkkhhkhhkbbbk', '.kbbbbkhhhkbbbbk', 'kkebbbbbbbssssbk',
                  'oobbbbbbbsssssbk', '.kbbbbbbbbssssk.', '..kkkbbbbbbbbk..', '.....kkkkkkkk...', '.......ko.ko....', '......koo.koo...'],
    'hearthbird': ['................', '................', '....kkkkk.......', '...kbbbbbk......', '..kkebbbbkkk....', '..oobbbbbbbbkk..', '...kbbbbbbbbbbk.', '..kbbbbbbbbbbbk.', '.kbbbbbbbssbbbbk', '.kbbbbbbbsssbbkk',
                   '.kbbbbbbbbssbbbk', '.kbbbbbbbbbbbbk.', '..kbbbbbbbbbbk..', '...kkbbbbbbkk...', '.....kokkok.....', '....koo.koo.....'],
    'whole': ['...kkkk.........', '..kbbbbk........', 'kkebbbbk........', 'oobbbbbkh.......', '..kbbbkhh.......', '...kbbkh........', '..kbbbbkk.......', '.kbbbbbsbkk.....', '.kbbbbbsssbkk...', '.kbbbbbbssssbkk.',
              '..kbbbbbbssssssk', '...kkbbbbbkksssk', '.....kokokk.kkk.', '.....ko.ko......', '.....ko.ko......', '....koo.koo.....'],
}


def signs():
    """What the page puts for each outing, and for each build. The builds are told apart by their outlines, all in the same two tones."""
    for name, (keys, colours, rows) in SIGNS.items():
        c = dict(zip(keys, hexes(colours)))
        save('gui', name, {(x, y): c[ch] for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != '.'})
    c = dict(zip('kbsohe', hexes('3a2a1c f2dfb4 cfa873 e8a33a 7a5a38 181214')))
    for name, rows in FORMS.items():
        assert len(rows) == 16 and all(len(r) == 16 for r in rows), name
        save('gui', f'build_{name}', {(x, y): c[ch] for y, row in enumerate(rows) for x, ch in enumerate(row) if ch != '.'})
    # The fifth, until it's found: a bare place on the page, with corners like those that hold a picture, and nothing in it.
    paper, mount = hexes('b9ab8d a4967a'), hexes('6f6048 8c7b5e')
    blank = {(x, y): paper[(x * 3 + y * 5) % 11 == 0] for x in range(2, 14) for y in range(2, 14)}
    for a in range(5):
        for b in range(5 - a):
            for x, y in ((1 + a, 1 + b), (14 - a, 1 + b), (1 + a, 14 - b), (14 - a, 14 - b)): blank[x, y] = mount[a + b < 4]
    save('gui', 'build_blank', blank)


# ---- Models ----

def el(a, b, tex, turn=None, skip=(), across=False, shift=(0, 0), **own):
    """A box from a to b. Every side shows its texture at its own size, from where the side is in the block. own: another texture for a side.
    across: the grain of the four sides is turned."""
    (x0, y0, z0), (x1, y1, z1) = a, b
    sides = {'north': (16 - x1, 16 - y1, x1 - x0, y1 - y0), 'south': (x0, 16 - y1, x1 - x0, y1 - y0), 'west': (z0, 16 - y1, z1 - z0, y1 - y0),
             'east': (16 - z1, 16 - y1, z1 - z0, y1 - y0), 'up': (x0, z0, x1 - x0, z1 - z0), 'down': (x0, 16 - z1, x1 - x0, z1 - z0)}
    faces = {}
    for side, (u, v, w, h) in sides.items():
        if side in skip: continue
        turned = across if isinstance(across, bool) else side in across
        if turned: u, v, w, h = v, u, h, w
        u, v = u + shift[0], v + shift[1]
        w, h = min(w, 16), min(h, 16)
        u, v = (u % 16 if u % 16 + w <= 16 else 16 - w), (v % 16 if v % 16 + h <= 16 else 16 - h)
        f = {'texture': f'#{own.get(side, tex)}', 'uv': [round(k, 3) for k in (u, v, u + w, v + h)]}
        if turned: f['rotation'] = 90
        faces[side] = f
    e = {'from': list(a), 'to': list(b), 'faces': faces}
    if turn:
        axis, angle, origin = turn
        e['rotation'] = {'origin': list(origin), 'axis': axis, 'angle': angle}
    return e


def nest_box():
    """It faces north: a tray of straw where the egg lies in front, and behind it the box, its round door and its roof."""
    out = []
    for x in (1, 13):
        for z in (1, 13): out.append(el((x, 0, z), (x + 2, 3, z + 2), 'post', skip=('up',), down='post_end'))
    out.append(el((0, 3, 0), (16, 4, 16), 'boards'))
    # The tray's rails, and the straw in it and over its edge.
    out += [el((0, 4, 0), (16, 6, 1), 'boards', skip=('down',)), el((0, 4, 1), (1, 6, 10), 'boards', skip=('down', 'north')), el((15, 4, 1), (16, 6, 10), 'boards', skip=('down', 'north'))]
    out.append(el((1, 4, 1), (15, 4.5, 10), 'straw', skip=('down',)))
    for a, b, turn in (((1, 4.4, 1), (4, 5.9, 3.5), ('y', 22.5, (2, 5, 2))), ((12.2, 4.4, 1), (15, 6, 3), ('y', -22.5, (14, 5, 2))), ((1, 4.4, 7), (3, 6.4, 10), None), ((13, 4.4, 7), (15, 6.2, 10), None)):
        out.append(el(a, b, 'straw', turn, skip=('down',)))
    out.append(el((2, 0.2, -0.1), (9, 6.2, -0.1), 'wisps', skip=('east', 'west', 'up', 'down'), shift=(0, -9.8)))
    out.append(el((16.1, 1.2, 2), (16.1, 6.2, 8), 'wisps', skip=('north', 'south', 'up', 'down'), shift=(0, -9.8)))
    # The box: back, sides, and a front with a hole in it eight across, its corners cut.
    out += [el((2, 4, 15), (14, 14, 16), 'boards', skip=('down',)), el((2, 4, 10), (3, 14, 15), 'boards', skip=('down',)), el((13, 4, 10), (14, 14, 15), 'boards', skip=('down',))]
    out += [el((3, 4, 10), (13, 7, 11), 'boards', skip=('down',)), el((3, 7, 10), (4, 14, 11), 'boards'), el((12, 7, 10), (13, 14, 11), 'boards')]
    for x0, x1 in ((4, 6), (10, 12)):
        for y0, y1 in ((7, 9), (13, 14)): out.append(el((x0, y0, 10), (x1, y1, 11), 'boards'))
    for x in (4, 11):
        for y in (9, 12): out.append(el((x, y, 10), (x + 1, y + 1, 11), 'boards'))
    out.append(el((3, 4, 12.5), (13, 15, 13), 'hole', skip=('up', 'down', 'east', 'west', 'south')))
    # Straw on the sill.
    out.append(el((5.5, 6.8, 9.4), (10.5, 7.6, 12.4), 'straw', skip=()))
    out.append(el((5, 2.6, 9.35), (11, 7.4, 9.35), 'wisps', skip=('east', 'west', 'up', 'down'), shift=(0, -8.6)))
    # The gable, and a roof with its slopes at 45 degrees and a flat board along the top to stand on.
    for i in range(6): out.append(el((2 + i, 14 + i, 10.05), (14 - i, 15 + i, 15.95), 'boards', skip=('down',)))
    out.append(el((8, 20, 8.5), (18.4, 21.5, 16.5), 'shingles', ('z', -45, (8, 20, 8)), across=('up', 'down'), north='boards', south='boards'))
    out.append(el((-2.4, 20, 8.5), (8, 21.5, 16.5), 'shingles', ('z', 45, (8, 20, 8)), across=('up', 'down'), north='boards', south='boards'))
    out.append(el((6, 21, 8), (10, 22, 16.8), 'boards', across=('up', 'down')))
    return out


def perch_post():
    return [el((4, 0, 4), (12, 1.5, 12), 'boards'), el((5, 1.5, 5), (11, 2.5, 11), 'boards', skip=('down',)), el((6, 2.5, 6), (10, 13, 10), 'post', skip=('down',), up='post_end'),
            el((5.6, 4, 5.6), (10.4, 6, 10.4), 'cord')]


def perch_arm():
    """It reaches north, with its tip over the middle of the next block. An iron collar turns on the post; a brace holds the arm up."""
    return [el((5.5, 7.5, 5.5), (10.5, 9, 10.5), 'iron'), el((6, 13, 6), (10, 16.5, 10), 'post', up='post_end'), el((6.5, 16.5, 6.5), (9.5, 17.5, 9.5), 'post_end'),
            el((6.75, 13.5, -6), (9.25, 15.5, 6), 'post', across=('up', 'down'), skip=('south',)), el((6.75, 13.5, 10), (9.25, 15.5, 13), 'post', across=('up', 'down'), skip=('north',), south='post_end'),
            el((7.1, 8.8, -0.6), (8.9, 10.6, 6.6), 'post', ('x', 45, (8, 9.7, 6)), across=('up', 'down')),
            # The bar across its end, bound with cord where feet go.
            el((3, 13.75, -8), (13, 16.25, -5.5), 'post', across=('north', 'south', 'up', 'down'), east='post_end', west='post_end'),
            el((4.25, 13.5, -8.25), (11.75, 16.5, -5.25), 'cord', across=('north', 'south', 'up', 'down'))]


def handle(put, turn=None):
    """A bent cane over the lid, to carry it by. put: where that is."""
    return [el(*put(lo, hi), 'plait', turn, across=k) for lo, hi, k in (((3.6, 10.6, 7.2), (5, 13.2, 8.8), False), ((11, 10.6, 7.2), (12.4, 13.2, 8.8), False), ((4.3, 13, 7.1), (11.7, 14.4, 8.9), ('north', 'south', 'up', 'down')))]


def crate(opened):
    """It faces north: a low basket of canes with two doors in its front, straw on its floor, a rope at each end, and a lid that's strapped down or thrown back."""
    out = [el((1, 0.5, 3), (15, 1.5, 13), 'wicker')]
    for x in (1, 13):
        for z in (3, 11): out.append(el((x - .3, 0, z - .3 if z == 3 else z), (x + 2.3, 1, z + 2 if z == 3 else z + 2.3), 'plait', skip=('up',)))
    out += [el((1, 1.5, 3), (15, 8, 4), 'wicker', skip=('down',), north='crate_front'), el((1, 1.5, 12), (15, 8, 13), 'wicker', skip=('down',)),
            el((1, 1.5, 4), (2, 8, 12), 'wicker', skip=('down', 'north', 'south')), el((14, 1.5, 4), (15, 8, 12), 'wicker', skip=('down', 'north', 'south'))]
    # The plait round its mouth stands out a little.
    out += [el((.6, 7.4, 2.6), (15.4, 8.6, 4.2), 'plait'), el((.6, 7.4, 11.8), (15.4, 8.6, 13.4), 'plait'), el((.6, 7.42, 4.2), (2.2, 8.58, 11.8), 'plait', across=True, skip=('north', 'south')), el((13.8, 7.42, 4.2), (15.4, 8.58, 11.8), 'plait', across=True, skip=('north', 'south'))]
    out.append(el((2, 1.5, 4), (14, 3.2, 12), 'straw', skip=('down',)))
    # A rope at each end to carry it by.
    for x in (-.4, 15): out += [el((x, 4.6, 5.6), (x + 1.4, 7.6, 6.8), 'cord'), el((x, 4.6, 9.2), (x + 1.4, 7.6, 10.4), 'cord'), el((x + .01, 3.8, 6), (x + 1.39, 5, 10), 'cord', across=True)]
    if opened:
        # Thrown back past upright, so that its sign faces the back and its lining, with the straps hanging, faces you.
        turn = ('x', -22.5, (8, 8.6, 13.4))
        out += [el((.6, 8.6, 12.8), (15.4, 18.6, 14.2), 'wicker', turn, north='wicker', south='crate_lid'), el((.2, 17.6, 12.4), (15.8, 19, 14.6), 'plait', turn),
                el((.2, 8.7, 12.5), (1.4, 17.6, 14.5), 'plait', turn, across=True), el((14.6, 8.7, 12.5), (15.8, 17.6, 14.5), 'plait', turn, across=True)]
        for x in (2, 12.4): out.append(el((x, 13.6, 11.9), (x + 1.6, 18.4, 12.7), 'strap', turn))
        out += handle(lambda lo, hi: ((lo[0], 13.6 + lo[2] - 8, 14.2 + lo[1] - 10.8), (hi[0], 13.6 + hi[2] - 8, 14.2 + hi[1] - 10.8)), turn)
        # Straw comes up over its front.
        out.append(el((3, 3.6, 2.5), (11, 8.6, 2.5), 'wisps', skip=('east', 'west', 'up', 'down', 'south'), shift=(0, -7.4 + 1e-6)))
        out.append(el((3, 3.2, 5), (7, 4.6, 8.5), 'straw', ('y', 22.5, (5, 4, 7)), skip=('down',)))
        out.append(el((9.4, 3.2, 7.6), (13, 4.9, 11), 'straw', ('y', -22.5, (11, 4, 9)), skip=('down',)))
    else:
        out += [el((.6, 8.6, 2.6), (15.4, 9.8, 13.4), 'plait', up='crate_lid'), el((1.8, 9.8, 3.8), (14.2, 10.8, 12.2), 'wicker', skip=('down',), up='crate_lid')]
        # Two straps over it and down its front, each with a buckle.
        for x in (2, 12.4): out += [el((x, 5.4, 2.1), (x + 1.6, 10, 2.7), 'strap'), el((x, 9.7, 2.1), (x + 1.6, 10.2, 4), 'strap'), el((x - .4, 6.6, 1.6), (x + 2, 7.6, 2.4), 'post', across=('north',))]
        out += handle(lambda lo, hi: (lo, hi))
    return out


def landing_board():
    """It faces north and hangs on what's behind it: a round dial in a frame, and along its top a ledge to come down on, bound with cord where feet go."""
    out = [el((2, 5, 13), (14, 13, 15), 'boards', skip=(), north='dial', south='boards'), el((4, 3, 13.02), (12, 15, 14.98), 'boards', north='dial'), el((3, 4, 13.01), (13, 14, 14.99), 'boards', north='dial')]
    # Two uprights behind it, and the irons that reach the wall of a nest box, which stands back a little from its block.
    for x in (3.5, 10.5): out.append(el((x, 1.5, 14.6), (x + 2, 16, 16), 'post', down='post_end'))
    for x in (3.9, 10.9):
        for y in (4, 12): out.append(el((x, y, 15.6), (x + 1.2, y + 1.2, 18.2), 'iron'))
    out += [el((1, 15.4, 8), (15, 16.6, 16), 'boards', across=('up', 'down')), el((.5, 15.2, 6.8), (15.5, 17, 8.6), 'post', across=('north', 'south', 'up', 'down'), east='post_end', west='post_end'),
            el((3, 15, 6.6), (13, 17.2, 8.8), 'cord', across=('north', 'south', 'up', 'down'))]
    for x in (.7, 13.9): out.append(el((x, 13.9, 10.4), (x + 1.4, 15.3, 16), 'post', ('x', 45, (8, 15.3, 10.4)), across=('up', 'down')))
    out += [el((.9, 10.4, 13.6), (3, 12, 15.4), 'iron'), el((13, 10.4, 13.6), (15.1, 12, 15.4), 'iron')]
    # A gold bead over the first.
    out.append(el((7, 14.9, 12.3), (9, 15.5, 14), 'gilt'))
    return out


def marker():
    """A peg for one socket: its middle is the block's, and it stands out to the north. Its colour is tint 0."""
    e = el((6.6, 6.6, 7), (9.4, 9.4, 8.4), 'marker')
    for side, f in e['faces'].items(): f.update(uv=[6, 6, 10, 10] if side in ('north', 'south') else [6, 10, 10, 12], tintindex=0)
    return [e]


CLOTH_AT = {1: (9, 6, 30, 20), 2: (15, 5, 30, 20), 3: (20, 5, 30, 20)}


def pennant_cloth(n):
    """One length of the cloth: seen from both sides, with nothing for its edge."""
    x, long, top, foot = CLOTH_AT[n]
    u = x - 9
    face = lambda a, b: {'texture': '#pennant', 'uv': [a, 0, b, 10]}
    return [{'from': [x, foot, 8], 'to': [x + long, top, 8], 'shade': False, 'faces': {'south': face(u, u + long), 'north': face(u + long, u)}}]


def pennant_pole():
    """Slim, on an iron shoe driven into the ground, wrapped with cord at a hand's height, red and white above, with a gilded cap."""
    out = [el((5.5, 0, 5.5), (10.5, 1, 10.5), 'iron', skip=()), el((6.4, 1, 6.4), (9.6, 3, 9.6), 'iron', skip=('down',)), el((7, 3, 7), (9, 14, 9), 'post', skip=('down', 'up')),
           el((6.7, 9.5, 6.7), (9.3, 12.5, 9.3), 'cord'), el((6.8, 14, 6.8), (9.2, 30.5, 9.2), 'pennant_pole', skip=('up',)), el((6.4, 13.4, 6.4), (9.6, 14.4, 9.6), 'gilt')]
    for y in (20.4, 28.8): out.append(el((6.5, y, 6.5), (9.5, y + .8, 9.5), 'cord'))
    out += [el((6.2, 30.2, 6.2), (9.8, 31.2, 9.8), 'gilt'), el((6.8, 31.2, 6.8), (9.2, 32, 9.2), 'gilt', skip=('down',))]
    return out


NEST = {n: f'darktorch:block/garden_fledge_{n}' for n in ('boards', 'shingles', 'straw', 'wisps', 'hole', 'post', 'post_end')}
of = lambda *names: {n: f'darktorch:block/garden_fledge_{n}' for n in names}
CRATE = of('wicker', 'plait', 'crate_front', 'crate_lid', 'strap', 'straw', 'wisps', 'cord', 'post')
BOARDED = of('boards', 'dial', 'post', 'post_end', 'cord', 'iron', 'gilt')
FLAG = of('pennant', 'pennant_pole', 'post', 'cord', 'iron', 'gilt')
PERCH = {n: f'darktorch:block/garden_fledge_{n}' for n in ('boards', 'post', 'post_end', 'cord', 'iron')}


def tell(path, what):
    p = ROOT / f'{path}.json'
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(what, indent=1) + '\n')


def shown(turn, move, size):
    """How it sits in a slot, and smaller in the hand and on the ground than a whole block would be."""
    return {'gui': {'rotation': turn, 'translation': move, 'scale': [size] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [0.25] * 3}, 'fixed': {'rotation': [0, 180, 0], 'translation': [0, -2, 0], 'scale': [0.45] * 3},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2, 0], 'scale': [0.32] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.34] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, 0, 0], 'scale': [0.34] * 3}}


def models():
    # Shade and light as for any block; the wisps have holes in them.
    block = lambda tex, main, parts: {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {**tex, 'particle': tex[main]}, 'elements': parts}
    tell('models/block/garden_fledge_nest_box', {**block(NEST, 'boards', nest_box()), 'render_type': 'minecraft:cutout'})
    tell('models/block/garden_fledge_perch_post', block(PERCH, 'post', perch_post()))
    tell('models/block/garden_fledge_perch_arm', block(PERCH, 'post', perch_arm()))
    tell('models/item/garden_fledge_nest_box', {'parent': 'darktorch:block/garden_fledge_nest_box', 'display': shown([24, 205, 0], [0, -1.5, 0], 0.56)})
    tell('models/item/garden_fledge_perch', {**block(PERCH, 'post', perch_post() + perch_arm()), 'display': shown([24, 240, 0], [-2.6, -0.8, 0], 0.58)})
    tell('models/item/garden_fledge_egg', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'darktorch:item/garden_fledge_egg'}})
    cut = lambda tex, main, parts: {**block(tex, main, parts), 'render_type': 'minecraft:cutout'}
    tell('models/block/garden_fledge_crate', cut(CRATE, 'wicker', crate(False)))
    tell('models/block/garden_fledge_crate_open', cut(CRATE, 'wicker', crate(True)))
    tell('models/block/garden_fledge_landing_board', block(BOARDED, 'boards', landing_board()))
    tell('models/block/garden_fledge_board_marker', block(of('marker'), 'marker', marker()))
    tell('models/block/garden_fledge_pennant', cut(FLAG, 'post', pennant_pole() + [e for n in CLOTH_AT for e in pennant_cloth(n)]))
    tell('models/block/garden_fledge_pennant_pole', block(FLAG, 'post', pennant_pole()))
    for n in CLOTH_AT: tell(f'models/block/garden_fledge_pennant_cloth_{n}', cut(of('pennant'), 'pennant', pennant_cloth(n)))
    tell('models/item/garden_fledge_crate', {'parent': 'darktorch:block/garden_fledge_crate', 'display': shown([28, 205, 0], [0, 1.6, 0], 0.62)})
    tell('models/item/garden_fledge_landing_board', {'parent': 'darktorch:block/garden_fledge_landing_board', 'display': shown([18, 200, 0], [0.4, -0.6, 0], 0.68)})
    tell('models/item/garden_fledge_pennant', {'parent': 'darktorch:block/garden_fledge_pennant', 'display': shown([12, -14, 0], [-3.2, -3.7, 0], 0.46)})
    for n in ('nest_box', 'perch', 'egg', 'crate', 'landing_board', 'pennant'): tell(f'items/garden_fledge_{n}', {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/garden_fledge_{n}'}})
    ways = ('north', 0), ('east', 90), ('south', 180), ('west', 270)
    turned = lambda m, y: {'model': m, **({'y': y} if y else {})}
    tell('blockstates/garden_fledge_nest_box', {'variants': {f'facing={w}': turned('darktorch:block/garden_fledge_nest_box', y) for w, y in ways}})
    tell('blockstates/garden_fledge_crate', {'variants': {f'facing={w},open={str(o).lower()}': turned('darktorch:block/garden_fledge_crate' + '_open' * o, y) for w, y in ways for o in (False, True)}})
    tell('blockstates/garden_fledge_landing_board', {'variants': {f'facing={w}': turned('darktorch:block/garden_fledge_landing_board', y) for w, y in ways}})
    tell('blockstates/garden_fledge_pennant', {'variants': {'': {'model': 'darktorch:block/garden_fledge_pennant'}}})
    tell('blockstates/garden_fledge_perch', {'multipart': [{'apply': {'model': 'darktorch:block/garden_fledge_perch_post'}}] + [{'when': {'arm': w}, 'apply': turned('darktorch:block/garden_fledge_perch_arm', y)} for w, y in ways]})


if __name__ == '__main__':
    boards()
    shingles()
    straw()
    wisps()
    hole()
    post()
    cord_and_iron()
    wicker()
    crate_front()
    crate_lid()
    strap()
    dial()
    pennant_textures()
    egg_sprite()
    down_flecks()
    page_icon()
    signs()
    models()
