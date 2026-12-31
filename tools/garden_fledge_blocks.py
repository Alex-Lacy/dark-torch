"""Draws the loft's nest box and perch: their textures, their models with everything that names them, the egg's sprite, and the icon of the loft's page. Run from the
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


NEST = {n: f'darktorch:block/garden_fledge_{n}' for n in ('boards', 'shingles', 'straw', 'wisps', 'hole', 'post', 'post_end')}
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
    for n in ('nest_box', 'perch', 'egg'): tell(f'items/garden_fledge_{n}', {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/garden_fledge_{n}'}})
    ways = ('north', 0), ('east', 90), ('south', 180), ('west', 270)
    turned = lambda m, y: {'model': m, **({'y': y} if y else {})}
    tell('blockstates/garden_fledge_nest_box', {'variants': {f'facing={w}': turned('darktorch:block/garden_fledge_nest_box', y) for w, y in ways}})
    tell('blockstates/garden_fledge_perch', {'multipart': [{'apply': {'model': 'darktorch:block/garden_fledge_perch_post'}}] + [{'when': {'arm': w}, 'apply': turned('darktorch:block/garden_fledge_perch_arm', y)} for w, y in ways]})


if __name__ == '__main__':
    boards()
    shingles()
    straw()
    wisps()
    hole()
    post()
    cord_and_iron()
    egg_sprite()
    page_icon()
    models()
