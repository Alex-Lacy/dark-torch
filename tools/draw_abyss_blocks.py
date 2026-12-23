"""
Draws the block textures of the Abyss's first two floors, Keter and Chokmah (16x16).
Run from the repository: python3 tools/draw_abyss_blocks.py [output folder]

Each texture is a ramp of a few colours laid out in soft tileable patches, the way vanilla's stone and wood are,
with the drawn detail (mortar, grain, cracks, glyphs) on top. A name ending in _glow holds only what shines.
"""
import math, random, sys
from pathlib import Path
from PIL import Image

OUT = Path(sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/darktorch/textures/block/abyss')
CLEAR = (0, 0, 0, 0)
S = 16
ART = {}


def ramp(*hexes):
    return [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,) for h in hexes]


ASH = ramp('a9a7a2', 'bbb9b4', 'cac8c3', 'd8d6d2', 'e6e5e1')
PRESSED = ramp('8f8d88', 'a3a19b', 'b3b1ab', 'c1bfb9', 'cfcdc7')
CROWN = ramp('878173', '9f998a', 'b4ae9e', 'c5c0b1', 'd6d2c5')
BONE = ramp('8d8472', 'aca28e', 'c4bba7', 'd7cfbd', 'e8e2d4')
HALO = ramp('9c8350', 'c0a66c', 'd9c28c', 'ebdcb0', 'faf2d6')
SAGE = ramp('424a4f', '525b60', '616a6f', '70797d', '838b8e')
DUST = ramp('5d6266', '6d7276', '7c8184', '8d9193', 'a2a5a6')
CHAR = ramp('141417', '1e1d21', '29272b', '363337', '474246')
BARK = ramp('6c7072', '82878a', '969b9d', 'a8adae', 'bbbfbf')
SILVER = ramp('6f7477', '868b8d', '9a9fa0', 'acb0b0', 'c0c3c2')
IRON = ramp('1f2226', '2c3035', '3a3f45', '4b5158', '646b72')
BRONZE = ramp('4a2f18', '6e4824', '966535', 'bd8748', 'e0b26c')
STAR = ramp('8fa6c8', 'c4d6ee', 'ffffff')
GOLD = ramp('d9a441', 'ffd978', 'fff6cf')
EMBER = ramp('7a2a10', 'c9531a', 'ff9a3c', 'ffe08a')


# ---- the shared tools ----

def canvas(fill=CLEAR):
    return Image.new('RGBA', (S, S), fill)


def put(im, x, y, c):
    im.putpixel((x % S, y % S), c)


def field(seed, cells, stretch=1.0):
    """Smooth tileable noise: several (cells across, cells down, weight) layers added together."""
    rnd = random.Random(seed)
    total = [[0.0] * S for _ in range(S)]
    for cx, cy, w in cells:
        grid = [[rnd.random() for _ in range(cx)] for _ in range(cy)]
        for y in range(S):
            for x in range(S):
                gx, gy = x * cx / S, y * cy / S
                x0, y0 = int(gx), int(gy)
                fx, fy = gx - x0, gy - y0
                fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
                a = grid[y0 % cy][x0 % cx] * (1 - fx) + grid[y0 % cy][(x0 + 1) % cx] * fx
                b = grid[(y0 + 1) % cy][x0 % cx] * (1 - fx) + grid[(y0 + 1) % cy][(x0 + 1) % cx] * fx
                total[y][x] += w * (a * (1 - fy) + b * fy)
    return total


def lay(colours, f, share):
    """Fills a tile from a field: the darkest `share[0]` of it gets colours[0], and so on up."""
    order = sorted((f[y][x], y, x) for y in range(S) for x in range(S))
    im, i, total = canvas(), 0, sum(share)
    ends, run = [], 0
    for s in share:
        run += s
        ends.append(run / total * S * S)
    for k, (_, y, x) in enumerate(order):
        while k >= ends[i] and i < len(ends) - 1:
            i += 1
        put(im, x, y, colours[i])
    return im


def step(colours, c, by):
    """The same colour, some steps lighter or darker on its own ramp."""
    return colours[max(0, min(len(colours) - 1, colours.index(c) + by))] if c in colours else c


def nudge(im, colours, x, y, by):
    put(im, x, y, step(colours, im.getpixel((x % S, y % S)), by))


def save(name, im):
    ART[name] = im


# ---- patterns ----

def stone(colours, seed):
    return lay(colours, field(seed, [(4, 6, 1.0), (8, 12, .7), (16, 16, .25)]), (8, 24, 36, 24, 8))


def polished(colours, seed):
    im = lay(colours[1:4], field(seed, [(3, 4, 1.0), (8, 8, .35)]), (20, 60, 20))
    for i in range(S):
        put(im, i, 0, colours[4]); put(im, 0, i, colours[4] if i < 15 else colours[2])
        put(im, i, 15, colours[0]); put(im, 15, i, colours[0] if i else colours[2])
    return im


def bricks(colours, seed, rows=((0, 7), (8, 15)), shift=(0, 8), cracked=0):
    im = lay(colours[1:4], field(seed, [(4, 4, 1.0), (8, 8, .5)]), (18, 60, 22))
    rnd = random.Random(seed)
    for r, (top, bottom) in enumerate(rows):
        joint = (shift[r % 2] + 15) % S
        for x in range(S):
            put(im, x, bottom, colours[0])
            if x != joint:
                nudge(im, colours, x, top, 1); nudge(im, colours, x, bottom - 1, -1)
        for y in range(top, bottom):
            put(im, joint, y, colours[0])
            nudge(im, colours, joint + 1, y, 1); nudge(im, colours, joint - 1, y, -1)
    for _ in range(cracked):
        x, y = rnd.randrange(S), rnd.randrange(S)
        for _ in range(7):
            put(im, x, y, colours[0]); x += rnd.choice((-1, 0, 1)); y += 1
    return im


def bark(colours, seed, share=(12, 26, 34, 20, 8)):
    return lay(colours, field(seed, [(8, 2, 1.0), (16, 4, .8)]), share)


def planks(colours, seed):
    im = lay(colours[1:4], field(seed, [(2, 16, 1.0), (4, 16, .7)]), (24, 50, 26))
    joints = (11, 3, 14, 6)
    for r in range(4):
        y = r * 4
        for x in range(S):
            put(im, x, y + 3, colours[0]); nudge(im, colours, x, y, 1)
        for d in range(3):
            put(im, joints[r], y + d, colours[0])
        nudge(im, colours, joints[r] + 1, y + 1, 1)
        put(im, joints[r] + 2, y + 1, colours[1]); put(im, joints[r] - 2, y + 1, colours[1])
    return im


def log_top(colours, edge, seed):
    im = canvas()
    f = field(seed, [(4, 4, 1.0)])
    for y in range(S):
        for x in range(S):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 7:
                c = edge[1 if f[y][x] < .5 else 2]
            else:
                ring = int(d + (f[y][x] - .5) * .9 + .5)
                c = colours[3] if ring % 2 else colours[2]
                if ring >= 7: c = colours[1]
                if d < 1: c = colours[1]
            put(im, x, y, c)
    return im


def glass(edge, shine, specks=()):
    im = canvas()
    for i in range(S):
        for x, y in ((i, 0), (0, i), (i, 15), (15, i)):
            put(im, x, y, edge[3] if x == 0 or y == 0 else edge[1])
    for x, y in ((2, 4), (3, 3), (4, 2), (2, 7), (3, 6), (4, 5), (5, 4), (6, 3), (7, 2), (11, 13), (12, 12), (13, 11)):
        put(im, x, y, shine)
    for x, y, c in specks: put(im, x, y, c)
    return im


def shine(points):
    im = canvas()
    for x, y, c in points: put(im, x, y, c)
    return im


def stars(points):
    """White specks, a few with a fainter pixel beside them, so that they twinkle at different sizes."""
    out = []
    for i, (x, y) in enumerate(points):
        out.append((x, y, STAR[2 if i % 3 == 0 else 1]))
        if i % 3 == 0: out += [(x + 1, y, STAR[0]), (x, y + 1, STAR[0])]
    return out


def over(im, top):
    out = im.copy(); out.alpha_composite(top)
    return out


def pick(rows, key):
    im = canvas()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in key: put(im, x, y, key[ch])
    return im


# ---- Keter: ash, bleached stone, bone-white wood, and the last gold of the halos ----

def keter():
    ash = lay(ASH, field(11, [(4, 5, 1.0), (8, 8, .6), (16, 16, .45)]), (4, 16, 36, 32, 12))
    save('pale_ash', ash)
    sole = ['................', '......####......', '.....######.....', '.....######.....', '.....######.....', '.....#####......', '......####......', '......###.......',
            '................', '......###.......', '.....#####......', '.....#####......', '......###.......', '................', '................', '................']
    for name, depth in (('trodden_ash', 2), ('trodden_ash_faint', 1)):
        im = ash.copy()
        for y, row in enumerate(sole):
            for x, ch in enumerate(row):
                if ch == '#':
                    lip = y and sole[y - 1][x] != '#'
                    nudge(im, ASH, x, y, -depth - (1 if lip else 0))
                elif y and sole[y - 1][x] == '#':
                    nudge(im, ASH, x, y, 1)
        save(name, im)
    save('packed_ash', lay(PRESSED, field(12, [(3, 8, 1.0), (6, 16, .8)]), (8, 26, 36, 22, 8)))
    save('packed_ash_bricks', bricks(PRESSED, 13, rows=((0, 3), (4, 7), (8, 11), (12, 15))))
    save('ashglass', glass(ASH, (236, 236, 232, 255), [(9, 7, ASH[3]), (6, 11, ASH[2]), (12, 5, ASH[2])]))
    save('crownstone', stone(CROWN, 21))
    save('polished_crownstone', polished(CROWN, 22))
    save('crownstone_bricks', bricks(CROWN, 23))
    trunk = bark(BONE, 31, (10, 22, 32, 26, 10))
    for x, y, n in ((3, 2, 5), (10, 9, 6), (6, 13, 4), (13, 1, 4)):
        for d in range(n): put(trunk, x, y + d, BONE[0]); nudge(trunk, BONE, x + 1, y + d, 1)
    save('crownwood_log', trunk)
    save('crownwood_log_top', log_top(BONE, BONE, 32))
    save('crownwood_planks', planks(BONE, 33))
    save('crownwood_thorn', pick([
        '.......a........', '.......a........', '.......ab.......', '.......bb.......', '.......bc.......', '......abc.......', '......abc.......', '......abcd......',
        '......bbcd......', '.....abbcd......', '.....abbcd......', '.....abbccd.....', '.....abbccd.....', '....aabbccd.....', '....abbbccdd....', '....abbcccdd....'],
        {'a': BONE[4], 'b': BONE[3], 'c': BONE[2], 'd': BONE[1]}))
    halo = lay(HALO, field(41, [(3, 5, 1.0), (8, 8, .4)]), (3, 14, 38, 34, 11))
    save('halo_stone', halo)
    glyphs = (((3, 2), (4, 2), (5, 2), (6, 3), (6, 4), (3, 4), (3, 5), (3, 6), (6, 5), (6, 6)),
              ((10, 2), (12, 2), (10, 3), (12, 3), (13, 2), (10, 4), (11, 5), (12, 5), (13, 4), (13, 3), (12, 6)),
              ((3, 9), (3, 10), (4, 11), (5, 10), (6, 9), (6, 10), (6, 11), (5, 12), (4, 13), (3, 13)),
              ((10, 9), (11, 9), (12, 9), (13, 9), (13, 10), (12, 11), (11, 12), (10, 13), (11, 13), (13, 13)))
    im = polished(HALO, 42)
    marks = []
    for g in glyphs:
        for x, y in g:
            put(im, x, y, HALO[0]); marks.append((x, y, GOLD[1 if (x + y) % 3 else 2]))
            if (x, y + 1) not in g: nudge(im, HALO, x, y + 1, 1)
    save('inscribed_halo_stone', im)
    save('inscribed_halo_stone_glow', shine(marks))
    save('pinion', pick([
        '................', '..........aa....', '.........aab....', '........aabb....', '.......aaqbb....', '......aaaqbc....', '......aaqbbc....', '.....aaaqbc.....',
        '.....aaqbbc.....', '......aqbc......', '.....aaqbc......', '......qbc.......', '......qc........', '......q.........', '......q.........', '......q.........'],
        {'a': (247, 246, 243, 255), 'b': (222, 221, 216, 255), 'c': (187, 186, 181, 255), 'q': (166, 156, 134, 255)}))
    grass = canvas()
    for x, h, lean in ((2, 7, 0), (4, 10, 1), (6, 6, -1), (8, 12, 0), (10, 8, 1), (12, 11, -1), (14, 6, 0)):
        for d in range(h):
            put(grass, x + round(lean * (d / h) ** 2 * 2), 15 - d, ASH[min(4, 1 + d * 4 // h)])
    save('ghost_grass', grass)
    crust = lay(ASH, field(51, [(4, 4, 1.0), (8, 8, .8)]), (10, 25, 30, 25, 10))
    holes = field(52, [(4, 4, 1.0), (8, 8, .6)])
    for y in range(S):
        for x in range(S):
            if holes[y][x] < .85: put(crust, x, y, CLEAR)
    save('ash_lichen', crust)


# ---- Chokmah: grey slate, star specks, straight pale wood, and the iron of the wheels ----

def chokmah():
    slate = lay(SAGE, field(61, [(2, 8, 1.0), (4, 16, .8), (16, 16, .2)]), (10, 24, 34, 24, 8))
    save('sagestone', slate)
    save('polished_sagestone', polished(SAGE, 62))
    save('sagestone_bricks', bricks(SAGE, 63))
    specks = shine(stars([(3, 2), (11, 4), (6, 8), (13, 11), (2, 13), (9, 14)]))
    save('starry_sagestone', over(slate, specks)); save('starry_sagestone_glow', specks)
    burnt = lay(CHAR, field(64, [(4, 5, 1.0), (8, 10, .7), (16, 16, .2)]), (12, 28, 34, 20, 6))
    for path in (((2, 0), (3, 1), (3, 2), (4, 3), (5, 3), (6, 4), (6, 5), (7, 6)), ((12, 7), (11, 8), (11, 9), (10, 10), (10, 11), (9, 12), (10, 13), (11, 14), (11, 15)), ((6, 5), (5, 6), (4, 7), (4, 8))):
        for x, y in path: put(burnt, x, y, CHAR[0]); nudge(burnt, CHAR, x + 1, y, 1)
    save('scorched_sagestone', burnt)
    grit = lay(DUST, field(65, [(8, 8, .7), (16, 16, 1.0)]), (8, 24, 36, 24, 8))
    save('star_dust', grit)
    save('star_glass', glass(DUST, (196, 203, 208, 255), [(10, 4, STAR[2]), (5, 10, STAR[1]), (9, 9, STAR[1]), (12, 7, STAR[0])]))
    seed = shine([(7, 7, EMBER[3]), (8, 7, EMBER[2]), (7, 8, EMBER[2]), (8, 8, EMBER[1]), (6, 7, EMBER[1]), (7, 6, EMBER[1]), (9, 8, EMBER[0]), (8, 9, EMBER[0])])
    bed = grit.copy()
    for x in range(5, 11):
        for y in range(5, 11):
            if abs(x - 7.5) + abs(y - 7.5) < 4.5: put(bed, x, y, DUST[0])
    save('ember_seed', over(bed, seed)); save('ember_seed_glow', seed)
    trunk = bark(BARK, 71, (6, 18, 40, 26, 10))
    for kx, ky in ((4, 4), (12, 11)):
        for x, y, c in ((0, 0, 0), (1, 0, 0), (0, 1, 0), (1, 1, 1), (-1, 0, 1), (2, 0, 1), (0, -1, 1), (1, -1, 2), (0, 2, 3), (1, 2, 3)): put(trunk, kx + x, ky + y, BARK[c])
    lights = []
    for x, ys in ((8, (0, 2, 5, 7, 10, 13)), (1, (8, 11, 14))):
        for y in range(min(ys), max(ys) + 1): put(trunk, x, y, BARK[0])
        lights += [(x, y, STAR[1 if y % 2 else 2]) for y in ys]
    save('starwood_log', over(trunk, shine(lights))); save('starwood_log_glow', shine(lights))
    save('starwood_log_top', log_top(SILVER, BARK, 72))
    save('stripped_starwood_log', bark(SILVER, 73, (4, 20, 44, 26, 6)))
    save('stripped_starwood_log_top', log_top(SILVER, SILVER, 74))
    board = planks(SILVER, 75)
    for x, y in ((5, 1), (13, 5), (8, 9), (2, 14)): put(board, x, y, SILVER[4])
    save('starwood_planks', board)
    plate = lay(IRON[1:4], field(81, [(3, 3, 1.0), (16, 4, .4)]), (25, 55, 20))
    for i in range(S):
        put(plate, i, 0, IRON[4]); put(plate, i, 15, IRON[0]); put(plate, i, 1, IRON[3]); put(plate, i, 14, IRON[1])
        put(plate, i, 7, IRON[0]); put(plate, i, 8, IRON[3])
    for x in (2, 13):
        for y in (3, 11): put(plate, x, y, IRON[4]); put(plate, x + 1, y, IRON[0]); put(plate, x, y + 1, IRON[0])
    save('wheelwork', plate)
    socket = ['................', '................', '.....oooooo.....', '...oorrrrrroo...', '..orrddddddrro..', '..orddddddddro..', '.orddddddddddro.', '.orddddddddddro.',
              '.orddddddddddro.', '.orddddddddddro.', '..orddddddddro..', '..orrddddddrro..', '...oorrrrrroo...', '.....oooooo.....', '................', '................']
    base = over(plate, pick(socket, {'o': IRON[0], 'r': BRONZE[2], 'd': IRON[0]}))
    lid = ['', '', '', '', '', '.....ssssss.....', '...ssssssssss...', '...llllllllll...', '...kkkkkkkkkk...', '...ssssssssss...', '.....ssssss.....']
    save('wheel_eye_shut', over(base, pick(lid, {'s': IRON[2], 'l': IRON[3], 'k': IRON[0]})))
    eye = pick(['', '', '', '', '', '......wwww......', '....wwyyyyww....', '...wwyykkyyww...', '...wwyykkyyww...', '....wwyyyyww....', '......wwww......'],
               {'w': (246, 236, 208, 255), 'y': (240, 160, 40, 255), 'k': (16, 10, 8, 255)})
    save('wheel_eye_open', over(base, eye)); save('wheel_eye_open_glow', eye)
    shelf = canvas(SAGE[1])
    rnd = random.Random(91)
    leather = [ramp('4a3a2c', '6b5540', '866c52'), ramp('30404a', '475c68', '5d7480'), ramp('4b4640', '69635a', '878074'), ramp('3b3444', '544b60', '6d637a'), ramp('43312f', '63483f', '7f5f52')]
    for r in (0, 8):
        for x in range(S):
            put(shelf, x, r, SAGE[4]); put(shelf, x, r + 7, SAGE[0])
            for y in range(r + 1, r + 7): put(shelf, x, y, (24, 26, 28, 255))
        for y in range(r, r + 8): put(shelf, 0, y, SAGE[3]); put(shelf, 15, y, SAGE[1])
        x = 1
        while x < 15:
            w, h, c = rnd.choice((2, 2, 3)), rnd.choice((4, 5, 5, 6)), rnd.choice(leather)
            if rnd.random() < .14: x += 1; continue
            for dx in range(min(w, 15 - x)):
                for y in range(r + 7 - h, r + 7): put(shelf, x + dx, y, c[2 if dx == 0 else 1 if dx < w - 1 or w == 2 else 0])
                put(shelf, x + dx, r + 7 - h + 1, c[0])
            x += w
    save('sage_shelf', shelf)
    ring = lay(BRONZE[1:4], field(92, [(4, 4, 1.0)]), (25, 50, 25))
    for i in range(S): put(ring, i, 0, BRONZE[4]); put(ring, i, 15, BRONZE[0])
    for i in range(1, S, 3): put(ring, i, 6, BRONZE[0]); put(ring, i, 7, BRONZE[0])
    save('armillary_ring', ring)
    stalks, tips = canvas(), []
    for x, h, lean in ((3, 9, -1), (6, 12, 0), (9, 8, 1), (12, 13, 1), (14, 7, 0)):
        for d in range(h): put(stalks, x + round(lean * (d / h) ** 2 * 2), 15 - d, DUST[1 + min(3, d * 4 // h)])
        tips.append((x + lean * 2 if lean else x, 15 - h, STAR[2]))
    save('stargrass', over(stalks, shine(tips))); save('stargrass_glow', shine(tips))
    save('comet_thistle', pick([
        '................', '.....s..s..s....', '......s.s.s.....', '....s.wwwww.s...', '.....wwbwbww....', '...sswbwwwbwss..', '.....wwbwbww....', '....s.wwwww.s...',
        '......s.t.s.....', '.....s..t..s....', '........t.......', '.....l..t.......', '......l.t..l....', '.......lt.l.....', '........tl......', '........t.......'],
        {'s': DUST[4], 'w': SILVER[4], 'b': DUST[1], 't': DUST[1], 'l': DUST[2]}))
    save('cinder_bloom', pick([
        '................', '................', '................', '.....p....p.....', '....ppp..ppp....', '....ppqppqpp....', '.....pqeeqp.....', '...ppqeffeqpp...',
        '....ppqeeqpp....', '......pqqp......', '.......ts.......', '.......t........', '....l..t..l.....', '.....l.t.l......', '......lt........', '.......t........'],
        {'p': CHAR[3], 'q': CHAR[1], 'e': EMBER[1], 'f': EMBER[2], 't': CHAR[2], 's': CHAR[1], 'l': CHAR[2]}))
    save('cinder_bloom_glow', shine([(7, 6, EMBER[1]), (8, 6, EMBER[1]), (6, 7, EMBER[1]), (7, 7, EMBER[2]), (8, 7, EMBER[2]), (9, 7, EMBER[1]), (7, 8, EMBER[1]), (8, 8, EMBER[1])]))


keter(); chokmah()
OUT.mkdir(parents=True, exist_ok=True)
for name, im in ART.items(): im.save(OUT / f'{name}.png')
print(f'{len(ART)} textures in {OUT}')
