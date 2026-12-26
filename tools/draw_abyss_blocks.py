"""
Draws the block textures of the Abyss's first floors, Keter to Yesod (16x16).
Run from the repository: python3 tools/draw_abyss_blocks.py [output folder]

Ground and stone are built the way vanilla's are: a narrow ramp laid in short runs of even density, so that a field
of them shows no repeat, with a few evenly spaced marks on top. Wood is long runs along the grain. Everything with a
shape (glyphs, knots, rivets, blades) is drawn by hand. A name ending in _glow holds only what shines.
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
BRONZE = ramp('3f2c1a', '5e4424', '80602f', 'a68243', 'cdaa62')
STAR = ramp('8fa6c8', 'c4d6ee', 'ffffff')
GOLD = ramp('d9a441', 'ffd978', 'fff6cf')
# narrow ramps for the blocks that fill whole fields, and the woods
ASHF = ramp('a6a49f', 'b2b0ab', 'bdbbb6', 'c9c7c2', 'd3d1cc', 'dbd9d5', 'e4e2de', 'edece8')
PACK = ramp('8f8d88', '9f9d97', 'aaa8a2', 'b4b2ac', 'bfbdb7', 'cbc9c3')
CSTONE = ramp('948e7e', '9d9787', 'a8a292', 'b2ac9d', 'bcb7a8', 'c8c3b5')
SLATE = ramp('3d4549', '485055', '535b60', '5d666b', '697276', '79827f')
GRIT = ramp('5c6165', '666b6f', '71767a', '7c8184', '888c8e', '989c9e')
SOOT = ramp('241e1e', '3a3130', '4b403e', '5c4f4b', '6d5f59', 'c9bbae')
BONEW = ramp('a39a85', 'bdb49f', 'cfc7b4', 'dad3c2', 'e3ddcf', 'ece7db')
IVORY = ramp('b09d6c', 'cdbd90', 'dfd2ad', 'e9dec0', 'f1e9d2', 'f9f4e4')
INLAY = ramp('a87c2e', 'c79c44', 'e0bf6c')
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

def runs(colours, seed, weights, lens, thick=0, upright=False):
    """Vanilla's stone, sand and wood: every row is a chain of short runs, each one tone of a narrow ramp. Because the
    density is the same everywhere there is no blotch for the eye to catch when the tile repeats."""
    rnd = random.Random(seed)
    g = [[0] * S for _ in range(S)]
    for y in range(S):
        x, done, last = rnd.randrange(S), 0, -1
        while done < S:
            n = min(rnd.choice(lens), S - done)
            t = rnd.choices(range(len(colours)), weights)[0]
            if t == last: t = rnd.choices(range(len(colours)), weights)[0]
            for d in range(n): g[y][(x + done + d) % S] = t
            done += n; last = t
    for _ in range(thick):  # a few runs two pixels thick, so that it is not all hairlines
        x, y, n = rnd.randrange(S), rnd.randrange(S), rnd.choice((2, 3))
        for d in range(n): g[(y + 1) % S][(x + d + 1) % S] = g[y][(x + d) % S]
    im = canvas()
    for y in range(S):
        for x in range(S): put(im, y if upright else x, x if upright else y, colours[g[y][x]])
    return im


def scatter(seed, n, apart, taken=()):
    """n points, none closer than `apart` to another (measured round the tile's edges), so marks never clump."""
    rnd, out = random.Random(seed), list(taken)
    tries = 0
    while len(out) < n + len(taken) and tries < 4000:
        tries += 1
        x, y = rnd.randrange(S), rnd.randrange(S)
        if all(math.hypot(min(abs(x - a), S - abs(x - a)), min(abs(y - b), S - abs(y - b))) >= apart for a, b in out):
            out.append((x, y))
    return out[len(taken):]


def stone(colours, seed, lens=(2, 3, 3, 4, 5), weights=(12, 38, 36, 14), pits=4):
    """colours: pit, four body tones, glint."""
    im = runs(colours[1:5], seed, weights, lens, thick=10)
    for x, y in scatter(seed + 1, pits, 5):
        put(im, x, y, colours[0]); put(im, x + 1, y, colours[1])
    return im


def slate(colours, seed, splits=8, weights=(14, 40, 34, 12)):
    """Grey slate: calm long runs, and short split lines where one leaf of the stone ends above the next."""
    im = runs(colours[1:5], seed, weights, (3, 4, 5, 6, 8), thick=6)
    rnd = random.Random(seed + 1)
    for x, y in scatter(seed + 2, splits, 4.2):
        n = rnd.choice((3, 4, 4, 5, 6))
        for d in range(n): put(im, x + d, y, colours[0])
        for d in range(1, n - 1 if n > 3 else n): put(im, x + d, y + 1, colours[4])
        put(im, x + n, y, colours[1])
    return im


def polished(colours, seed, weights=(25, 55, 20)):
    """colours: a ramp of five. One dressed slab to the block: a lit edge, a shaded edge, a quiet face."""
    im = runs(colours[1:4], seed, weights, (4, 5, 6, 8), thick=4)
    for i in range(S):
        put(im, i, 0, colours[4]); put(im, 0, i, colours[4] if i < 15 else colours[2])
        put(im, i, 15, colours[0]); put(im, 15, i, colours[0] if i else colours[2])
    for i in range(2, 14): nudge(im, colours, i, 14, -1) if i % 5 else None
    return im


def dressed(colours, seed):
    """colours: a ramp of five. A slab that joins its neighbours quietly: one dark joint on two sides, a soft lit edge inside it, a worn corner."""
    im = runs(colours[1:4], seed, (20, 62, 18), (4, 5, 6, 8), thick=5)
    for i in range(S): put(im, i, 15, colours[0]); put(im, 15, i, colours[0])
    for i in range(15):
        if i % 7 != 5: put(im, i, 0, colours[4] if i % 5 else colours[3]); put(im, 0, i, colours[4] if i % 4 else colours[3])
        put(im, i, 14, colours[1])
        if i: put(im, 14, i, colours[1])
    put(im, 14, 14, colours[0])
    return im


def bricks(colours, seed, rows=((0, 7), (8, 15)), shift=(0, 8), chips=3):
    """colours: a ramp of five. Each brick has its own slight tone, a lit top and left, a shaded bottom, dark mortar."""
    im = runs(colours[1:4], seed, (22, 56, 22), (2, 3, 4, 5), thick=6)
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
    for _ in range(chips):  # a chipped corner here and there: the mortar's dark takes one pixel of the brick
        r = rnd.randrange(len(rows)); top, bottom = rows[r]
        joint = (shift[r % 2] + 15) % S
        put(im, joint + rnd.choice((-1, 1)), rnd.choice((top, bottom - 1)), colours[0])
    return im


def grain(colours, seed, columns, lens=(5, 6, 8, 9, 12)):
    """Bare wood seen from the side: each column keeps a tone of its own, drifting one step for a long run."""
    rnd = random.Random(seed)
    im = canvas()
    for x in range(S):
        y, done = rnd.randrange(S), 0
        while done < S:
            n = min(rnd.choice(lens), S - done)
            t = max(0, min(len(colours) - 1, columns[x] + rnd.choice((0, 0, 0, 1, -1))))
            for d in range(n): put(im, x, y + done + d, colours[t])
            done += n
    return im


def check(im, colours, x, y, n, lit=None):
    """A drying crack down the grain: dark, with thinner ends."""
    for d in range(n):
        put(im, x, y + d, colours[1 if d in (0, n - 1) else 0])
        if lit is not None and 0 < d < n - 1: put(im, x + 1, y + d, lit)


def planks(colours, seed, tones=(2, 1, 2, 1), joints=(11, 3, 14, 6)):
    """Four boards like vanilla's. colours: seam, then four face tones. Each board is one calm tone with long runs."""
    rnd = random.Random(seed)
    im = canvas()
    for r in range(4):
        top = r * 4
        for y in range(top, top + 3):
            x, done = rnd.randrange(S), 0
            while done < S:
                n = min(rnd.choice((4, 5, 6, 7, 9)), S - done)
                t = tones[r] + rnd.choice((0, 0, 1, -1 if y > top else 1, 0)) + (1 if y == top else 0)
                for d in range(n): put(im, x + done + d, y, colours[1 + max(0, min(3, t))])
                done += n
        for x in range(S): put(im, x, top + 3, colours[0])
        for y in range(top, top + 3): put(im, joints[r], y, colours[0])
        put(im, joints[r] + 1, top, colours[4])
    return im


def laid(colours, seed, stone, lift=(0, 0, 0, 1, -1), weights=(8, 84, 8), worn=0, soft=False):
    """Stones cut to a pattern. colours: a ramp of five. stone(x, y) names the stone a pixel is in, for any x and y, so a pattern can run
    over the tile's edge. Joints fall on the right and lower side of each stone, light on its upper left, shade on its lower right."""
    im = runs(colours[1:4], seed, weights, (3, 4, 5, 6), thick=5)
    rnd, tones, lit, dim = random.Random(seed), {}, [], []
    names = {}  # one tone to a stone, also where it runs over the edge
    for y in range(S):
        for x in range(S):
            here = stone(x, y)
            if stone(x + 1, y) != here or stone(x, y + 1) != here:
                put(im, x, y, colours[1 if soft else 0])
                continue
            whole = min((stone(x + i, y + j), i, j) for i in (-S, 0, S) for j in (-S, 0, S))[0]
            names[x, y] = whole
            if whole not in tones: tones[whole] = rnd.choice(lift)
            if tones[whole]: nudge(im, colours, x, y, tones[whole])
            if stone(x - 1, y) != here or stone(x, y - 1) != here: lit.append((x, y))
            elif stone(x + 2, y) != here or stone(x, y + 2) != here: dim.append((x, y))
    for x, y in lit:
        if rnd.random() >= worn: nudge(im, colours, x, y, 1)
    for x, y in dim:
        if rnd.random() >= worn: nudge(im, colours, x, y, -1)
    return im


def bond(wide, high, slip):
    """Courses of equal stones, each course slipped along from the last."""
    return lambda x, y: ((x + y // high * slip) // wide, y // high)


def merlons(x, y):
    """Keter: every stone wears a tooth on its back that fits a gap in the course above, like the top of a wall, or a crown."""
    k = y // 8
    middle = 7 + (k + 1) % 2 * 8
    if y % 8 >= 6 and (x - middle + 3) % 16 <= 6: k += 1
    return k, (x - 7 - k % 2 * 8 + 8) // 16


def herringbone(x, y):
    """Chokmah: slates set aslant to each other, so that none can slide."""
    i, j = x // 4, y // 4
    d = (i - j) % 4
    return ('h', i - d, j) if d < 2 else ('v', i, j - 3 + d)


def tombs(x, y):
    """Binah: round-headed stones standing in rows, one behind another."""
    j = y // 8
    c = (x - j % 2 * 4) // 8 * 8 + j % 2 * 4
    if y % 8 < 4 and math.hypot(x - c - 3.5, y % 8 - 3.5) > 4:
        j -= 1
        c = (x - j % 2 * 4) // 8 * 8 + j % 2 * 4
    return j, c


def flemish(x, y):
    """Chesed: a long stone and a short one, turn about."""
    k = y // 8
    a = x + k * 8 + 3
    return k, a // 16, a % 16 >= 11


def waves(x, y):
    a = y + round(1.6 * math.sin(x * math.pi / 8))
    return a // 8, (x + a // 8 * 8) // 16


def net(x, y):
    """Netzach: small square stones set on their corners, as the Romans laid them."""
    return (x + y) // 8, (x - y) // 8


def crowned(colours, seed):
    """Keter: a broad slab with its corners cut off, and a little square stone where four of them meet."""
    im = laid(colours, seed, lambda x, y: 'square' if abs((x + 8) % 16 - 7.5) + abs((y + 8) % 16 - 7.5) < 4 else (x // 16, y // 16), lift=(0,), soft=True)
    for x, y in ((0, 0), (15, 0), (0, 15), (1, 0), (0, 1)): put(im, x, y, colours[3])
    return im


def scribed(colours, seed):
    """Chokmah: slabs with a quarter of a wheel cut in each corner. A floor of them is a floor of wheels, with a star between every four."""
    im = laid(colours, seed, lambda x, y: (x // 16, y // 16), lift=(0,), soft=True)
    for y in range(S):
        for x in range(S):
            d = math.hypot(min(x, 15 - x), min(y, 15 - y))
            if 7.2 <= d < 8.2: put(im, x, y, colours[1] if (x + y) % 5 else colours[0])
            elif 8.2 <= d < 9.2 and x + y < 16: nudge(im, colours, x, y, 1)
    return im


def bordered(colours, seed):
    """Binah: a slab with a black border sunk in it, as mourning paper has."""
    im = laid(colours, seed, lambda x, y: (x // 16, y // 16), lift=(0,))
    for i in range(3, 13):
        for x, y in ((i, 2), (2, i), (i, 12), (12, i)): put(im, x, y, colours[1])
    for i in range(3, 12): put(im, i, 13, colours[3]); put(im, 13, i, colours[3])
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)): put(im, x, y, colours[2])
    return im


def lozenge(colours, seed):
    """Tiferet: a pale stone on its corner in a darker slab."""
    im = laid(colours, seed, lambda x, y: (x // 16, y // 16, abs(x % 16 - 7) + abs(y % 16 - 7) <= 7), lift=(0,), soft=True)
    for y in range(S):
        for x in range(S):
            if abs(x - 7) + abs(y - 7) < 6: nudge(im, colours, x, y, 1)
    return im


def banded(stone, tile, seed):
    """Tiferet: two courses of pale stone, then two thin ones of honey-coloured tile, the way the Romans built a wall that had to last."""
    im = laid(stone, seed, lambda x, y: ((x + 8 * (y % 16 // 5)) // 16, y // 5) if y % 16 < 10 else ('tile', y // 16), lift=(0,), worn=0.4)
    for y, slip in ((10, 0), (13, 4)):
        for x in range(S):
            joint = (x + slip) % 8 == 7
            put(im, x, y, stone[1]); put(im, x, y + 1, stone[1] if joint else tile[4 if (x + slip) % 8 == 0 else 3]); put(im, x, y + 2, stone[1] if joint else tile[2 if (x * 5 + y) % 7 else 1])
    return im


def pointed(colours, seed):
    """Gevurah: a slab with a broad bevel cut on it, whose four faces each take the light their own way."""
    im = runs(colours[1:4], seed, (10, 80, 10), (2, 3, 4))
    for y in range(S):
        for x in range(S):
            dx, dy = x - 7.5, y - 7.5
            if x == 15 or y == 15: put(im, x, y, colours[0])
            elif max(abs(x - 7), abs(y - 7)) < 4: continue
            elif abs(x - 7) == abs(y - 7): put(im, x, y, colours[3 if x + y < 14 else 1 if x + y > 14 else 2])
            else: put(im, x, y, colours[(3 if dy < 0 else 1) if abs(y - 7) > abs(x - 7) else (2 if dx < 0 else 1)])
    for i in range(4, 11): put(im, i, 4, colours[1]); put(im, 4, i, colours[1]); put(im, i, 10, colours[3]); put(im, 10, i, colours[3])
    return im


def hewn(colours, seed):
    """Gevurah: great blocks left as the pick left them, with joints you could lose a finger in."""
    im = laid(colours, seed, bond(16, 8, 8), lift=(0, 1), weights=(12, 70, 18))
    for x, y in ((2, 2), (5, 3), (9, 2), (12, 3), (3, 5), (7, 4), (11, 5), (13, 10), (1, 11), (10, 11), (4, 10), (6, 13), (15, 13), (12, 12), (2, 13)):
        put(im, x, y, colours[1]); put(im, x + 1, y - 1, colours[1]); nudge(im, colours, x + 1, y, 1)
    for x in range(S): put(im, x, 7, colours[0]); put(im, x, 15, colours[0])
    return im


def pitted(colours, seed):
    """Netzach: two long slabs to the block, with the holes that the hot springs left in rows."""
    im = laid(colours, seed, lambda x, y: ((x + y // 8 * 8) // 16, y // 8), lift=(0,), worn=0.3)
    for x, y, n in ((2, 3, 2), (10, 4, 3), (6, 5, 1), (5, 11, 3), (11, 10, 1), (13, 12, 2)):
        for d in range(n): put(im, x + d, y, colours[1 if d % 2 else 0])
        put(im, x, y + 1, colours[4])
    return im


def ringed(wood, rings, rim, squash=(0, 0), marks=()):
    """The cut end of a trunk, rounder the nearer the heart. rings: the tone of each ring from the pith out (7); squash: how far the heart is off the middle."""
    im = canvas()
    for y in range(S):
        for x in range(S):
            edge = max(abs(x - 7.5), abs(y - 7.5))
            if edge > 7:
                put(im, x, y, rim[(x * 3 + y * 5 + (x * y) % 3) % len(rim)])
                continue
            out = edge / 7
            dx, dy = abs(x - 7.5 - squash[0] * (1 - out)), abs(y - 7.5 - squash[1] * (1 - out))
            power = 2.2 + out * 3
            put(im, x, y, wood[rings[min(6, int((dx ** power + dy ** power) ** (1 / power)))]])
    for x, y, c in marks: put(im, x, y, c)
    return im


def cut_end(wood, seed, heart=(6.2, 8.8)):
    """The cut end of a tree with no bark, many of which side by side have to pass for one great trunk: the rings wander, the heart is off the middle, and there's
    no rim but a worn edge. Meant to be turned any of four ways."""
    im, wobble = canvas(), field(seed, ((3, 3, 1.0),))
    for y in range(S):
        for x in range(S):
            dx, dy = x - heart[0], (y - heart[1]) * 1.12
            r = math.hypot(dx, dy) + 1.5 * (wobble[y][x] - 0.5) + 0.35 * math.sin(3 * math.atan2(dy, dx))
            put(im, x, y, wood[(3, 4, 4, 3, 4, 4, 4, 3, 4, 4, 4, 4, 3, 4, 4, 4)[max(0, min(15, int(r)))]])
    # The heart, and the cracks that dry out from it, each to the edge or nearly.
    for x, y, t in ((6, 9, 2), (7, 8, 3), (8, 7, 3), (9, 7, 3), (5, 10, 3), (4, 11, 3), (7, 10, 3)): put(im, x, y, wood[t])
    for x, y in ((6, 0), (11, 15), (0, 8), (15, 9), (13, 2), (2, 3), (13, 12)): put(im, x, y, wood[3])
    return im


def boards(colours, seed, rows, joints, tones):
    """Boards of their own widths. colours: seam, then four face tones. rows: (first row, seam row) of each."""
    rnd = random.Random(seed)
    im = canvas()
    for (top, seam), joint, tone in zip(rows, joints, tones):
        for y in range(top, seam):
            x, done = rnd.randrange(S), 0
            while done < S:
                n = min(rnd.choice((4, 5, 6, 7, 9)), S - done)
                t = tone + rnd.choice((0, 0, 1, -1 if y > top else 1, 0)) + (1 if y == top else 0)
                for d in range(n): put(im, x + done + d, y, colours[1 + max(0, min(3, t))])
                done += n
            if joint is not None: put(im, joint, y, colours[0])
        if joint is not None: put(im, joint + 1, top, colours[4])
        for x in range(S): put(im, x, seam, colours[0])
    return im


def pegged(im, colours, pegs):
    for x, y in pegs: put(im, x, y, colours[0]); put(im, x, y - 1, colours[4])
    return im


def stamp(im, x0, y0, rows, key):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in key: put(im, x0 + x, y0 + y, key[ch])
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


def blade(im, x, moves, tones):
    """One blade of grass from the ground up. moves: u up, l up-left, r up-right, L left, R right, D down (a snapped
    tip). tones run from root to tip. Returns the tip."""
    y, n = 15, len(moves) + 1
    put(im, x, y, tones[0])
    for i, m in enumerate(moves):
        x += {'l': -1, 'r': 1, 'L': -1, 'R': 1}.get(m, 0)
        y += {'L': 0, 'R': 0, 'D': 1}.get(m, -1)
        put(im, x, y, tones[min(len(tones) - 1, (i + 1) * len(tones) // n)])
    return x, y


GLYPHS = {'q': ('###', '#.#', '###', '.#.', '.#.'), 'l': ('.#.', '###', '.#.', '...', '###'),
          'a': ('#.#', '.#.', '#.#', '...', '.#.'), 'c': ('..#', '.#.', '###', '.#.', '#..')}  # signs of our own, from no real alphabet


# ---- Keter: ash, bleached stone, bone-white wood, and the last gold of the halos ----

def keter():
    # Pale Ash: fine as sand, nearly one tone, with a few dark flakes and pale drifts
    ash = runs(ASHF[3:7], 11, (12, 40, 36, 12), (1, 1, 2, 2, 3), thick=8)
    flakes = scatter(12, 3, 7)
    for x, y in flakes: put(ash, x, y, ASHF[2]); put(ash, x + 1, y, ASHF[3])
    for x, y in scatter(13, 3, 6, flakes):
        for d in range(2): put(ash, x + d, y, ASHF[7])
    save('pale_ash', ash)
    sole = ['................', '......####......', '.....######.....', '.....######.....', '.....######.....', '.....#####......', '......####......', '......###.......',
            '................', '......###.......', '.....#####......', '.....#####......', '......###.......', '................', '................', '................']
    for name, depth in (('trodden_ash', 3), ('trodden_ash_faint', 2)):
        im = ash.copy()
        for y, row in enumerate(sole):
            for x, ch in enumerate(row):
                if ch == '#':
                    lip = y and sole[y - 1][x] != '#'
                    put(im, x, y, ASHF[(3 if lip else 4) - depth + (1 if (x + y) % 3 == 0 and not lip else 0)])
                elif y and sole[y - 1][x] == '#':
                    put(im, x, y, ASHF[7 if depth == 3 else 6])
        save(name, im)
    # Packed Ash: the same ash pressed into thin level beds
    packed = runs(PACK[1:5], 14, (14, 40, 34, 12), (4, 5, 6, 8, 10), thick=3)
    for y, gaps in ((4, (3, 4, 11)), (10, (0, 7, 8, 13)), (15, (5, 6, 12))):
        for x in range(S):
            if x not in gaps: put(packed, x, y, PACK[0 if (x * 7 + y) % 5 == 0 else 1]); nudge(packed, PACK, x, y + 1, 1)
    save('packed_ash', packed)
    save('packed_ash_bricks', bricks(PRESSED, 13, rows=((0, 3), (4, 7), (8, 11), (12, 15)), chips=2))
    save('ashglass', glass(ASH, (236, 236, 232, 255), [(9, 7, ASH[3]), (6, 11, ASH[2]), (12, 5, ASH[2])]))
    save('crownstone', stone(CSTONE, 21))
    save('polished_crownstone', crowned(CROWN, 22))
    save('crownstone_bricks', laid(CROWN, 23, merlons))

    # Crownwood: no bark. Smooth bleached grain with a silver cast, a few drying cracks, one small eye
    trunk = grain(BONEW[1:6], 31, (2, 2, 3, 3, 2, 1, 2, 3, 3, 2, 2, 3, 2, 1, 2, 3))
    check(trunk, BONEW, 5, 2, 6, BONEW[5]); check(trunk, BONEW, 13, 10, 8, BONEW[5]); check(trunk, BONEW, 9, 7, 3)
    for x, y, t in ((1, 10, 1), (2, 10, 1), (0, 11, 2), (1, 11, 0), (2, 11, 0), (3, 11, 2), (1, 12, 1), (2, 12, 1), (1, 13, 5)):  # the eye
        put(trunk, x, y, BONEW[t])
    save('crownwood_log', trunk)
    save('crownwood_log_top', cut_end(BONEW, 34))
    board = planks([BONEW[0]] + BONEW[2:6], 33)
    for x, y, t in ((3, 1, 0), (4, 1, 0), (5, 1, 1), (8, 9, 0), (9, 9, 0), (10, 9, 0), (11, 9, 1), (1, 13, 0), (2, 13, 1)): put(board, x, y, BONEW[t])
    save('crownwood_planks', board)
    save('crownwood_thorn', pick([
        '.......a........', '.......a........', '.......ab.......', '.......bb.......', '.......bc.......', '......abc.......', '......abc.......', '......abcd......',
        '......bbcd......', '.....abbcd......', '.....abbcd......', '.....abbccd.....', '.....abbccd.....', '....aabbccd.....', '....abbbccdd....', '....abbcccdd....'],
        {'a': BONE[4], 'b': BONE[3], 'c': BONE[2], 'd': BONE[1]}))

    # Halo Stone: smooth ivory, dressed flat, with a hairline of gold running through it from block to block
    halo = runs(IVORY[2:5], 41, (14, 70, 16), (5, 6, 8, 10), thick=2)
    for x in range(S):
        put(halo, x, 0, IVORY[5]); put(halo, x, 15, IVORY[1])  # laid in level courses
        put(halo, x, 11, IVORY[1]); put(halo, x, 12, INLAY[2 if x in (2, 10) else 1]); put(halo, x, 13, IVORY[5])  # the gold fillet
    for x in (5, 6): put(halo, x, 12, IVORY[0 if x == 5 else 1])  # where the inlay has fallen out
    for y in range(1, 11): put(halo, 15, y, IVORY[2]); nudge(halo, IVORY, 0, y, 1)  # a fine upright joint
    for x, y in ((4, 6), (11, 3)): put(halo, x, y, IVORY[1]); put(halo, x + 1, y, IVORY[2])  # the pits of age
    save('halo_stone', halo)
    # Inscribed: one sunk band of script across the block, which runs on into the next block
    im = runs(IVORY[2:5], 42, (22, 58, 20), (5, 6, 8, 10), thick=4)
    marks = []
    for x in range(S):
        put(im, x, 0, IVORY[5]); put(im, x, 15, IVORY[1])
        put(im, x, 3, IVORY[1]); put(im, x, 12, IVORY[5])
        for y in range(4, 12): put(im, x, y, IVORY[2] if y > 4 else IVORY[1] if x % 5 else IVORY[2])
    for k, ch in enumerate('qlac'):
        for gy, row in enumerate(GLYPHS[ch]):
            for gx, on in enumerate(row):
                if on == '#':
                    x, y = 1 + 4 * k + gx, 6 + gy
                    put(im, x, y, INLAY[0]); marks.append((x, y, GOLD[2 if gy in (0, 1) and gx == 1 else 1]))
    save('inscribed_halo_stone', im)
    save('inscribed_halo_stone_glow', shine(marks))
    save('pinion', pick([
        '................', '..........aa....', '.........aab....', '........aabb....', '.......aaqbb....', '......aaaqbc....', '......aaqbbc....', '.....aaaqbc.....',
        '.....aaqbbc.....', '......aqbc......', '.....aaqbc......', '......qbc.......', '......qc........', '......q.........', '......q.........', '......q.........'],
        {'a': (247, 246, 243, 255), 'b': (222, 221, 216, 255), 'c': (187, 186, 181, 255), 'q': (166, 156, 134, 255)}))
    # Ghost Grass: single dead blades, each bowing over at its own height, never joined above the root
    grass = canvas()
    for x, h, bow in ((1, 5, -1), (3, 9, 1), (5, 13, -1), (7, 7, 1), (8, 11, 1), (10, 15, 1), (12, 8, -1), (14, 6, 1)):
        at = x
        for k in range(h):
            if h - k <= 3 and k % 2 or h - k == 1: at += bow
            put(grass, at % S, 15 - k, ASHF[1] if k < 1 else ASHF[3] if k < h * .4 else ASHF[5] if k < h - 2 else ASHF[7])
    save('ghost_grass', grass)
    # Ash Lichen: round crusts with a pale rim, a few stray flecks between
    crust = canvas()
    rough = field(52, [(8, 8, 1.0)])
    for cx, cy, r in ((3, 3, 2.7), (11, 2, 2.1), (7, 9, 3.1), (13, 12, 2.5), (2, 13, 1.9)):
        for y in range(S):
            for x in range(S):
                d = math.hypot(min(abs(x - cx), S - abs(x - cx)), min(abs(y - cy), S - abs(y - cy))) + (rough[y][x] - .5) * 1.5
                if d < r: put(crust, x, y, ASH[4] if d > r - 1 else ASH[2] if d > r - 2.1 or r < 3 else CLEAR)  # the biggest has died back in the middle
    for x, y in ((8, 4), (15, 7), (10, 14), (5, 15)): put(crust, x, y, ASH[3])
    save('ash_lichen', crust)


# ---- Chokmah: grey slate, star specks, straight pale wood, and the iron of the wheels ----

def chokmah():
    rock = slate(SLATE, 61)
    save('sagestone', rock)
    save('polished_sagestone', scribed(SAGE, 62))
    save('sagestone_bricks', laid(SAGE, 63, herringbone))
    specks = shine(stars([(3, 2), (11, 4), (6, 8), (13, 11), (2, 13), (9, 14)]))
    save('starry_sagestone', over(rock, specks)); save('starry_sagestone_glow', specks)
    burnt = slate(SOOT, 64, splits=5)
    for path in (((3, 1), (3, 2), (4, 3), (5, 3)), ((12, 8), (11, 9), (11, 10), (12, 11), (12, 12)), ((6, 12), (5, 13))):
        for i, (x, y) in enumerate(path): put(burnt, x, y, SOOT[0]); put(burnt, x + 1, y, SOOT[5 if i % 2 else 4])
    save('scorched_sagestone', burnt)
    # Star Dust: grit one pixel fine, with a few larger pale and dark grains
    grit = runs(GRIT[1:5], 65, (14, 38, 34, 14), (1, 1, 1, 2), thick=6)
    pale = scatter(66, 5, 5)
    for x, y in pale: put(grit, x, y, GRIT[5]); put(grit, x, y + 1, GRIT[1])
    for x, y in scatter(67, 5, 4, pale): put(grit, x, y, GRIT[0]); put(grit, x + 1, y, GRIT[0])
    save('star_dust', grit)
    # Star Glass lies in wide sheets where a star fell, so it has one bright corner and no frame, or every sheet would be a grid
    pane = glass(DUST, (196, 203, 208, 255), [(10, 4, STAR[2]), (5, 10, STAR[1]), (9, 9, STAR[1]), (12, 7, STAR[0])])
    for k in range(S):
        for x, y in ((k, 15), (15, k)) + (((k, 0), (0, k)) if k > 2 else ()): put(pane, x, y, CLEAR)
    save('star_glass', pane)
    # Ember Seed: a speck in the dust like any other, but orange, in a small dark hollow
    seed = shine([(7, 7, EMBER[3]), (8, 7, EMBER[2]), (7, 8, EMBER[2]), (8, 8, EMBER[1])])
    bed = grit.copy()
    for x, y in ((6, 6), (7, 6), (8, 6), (9, 6), (6, 7), (9, 7), (6, 8), (9, 8)): put(bed, x, y, GRIT[0])
    for x, y in ((6, 9), (7, 9), (8, 9), (9, 9), (10, 7), (10, 8)): put(bed, x, y, GRIT[5 if x in (7, 8) else 4])
    save('ember_seed', over(bed, seed)); save('ember_seed_glow', seed)

    # Starwood: smooth pale bark, two dark eyes, and two fine cracks that hold a dotted line of light
    trunk = grain(BARK[2:5], 71, (1, 1, 1, 2, 1, 1, 1, 1, 2, 2, 1, 1, 0, 1, 1, 1), lens=(7, 9, 12, 16))
    for kx, ky in ((1, 5), (9, 13)):  # an eye: a dark lens under a brow, pale beneath
        for x, y, t in ((0, 0, 1), (1, 0, 1), (2, 0, 1), (-1, 1, 1), (0, 1, 0), (1, 1, 0), (2, 1, 0), (3, 1, 1), (0, 2, 4), (1, 2, 4), (2, 2, 4)):
            put(trunk, kx + x, ky + y, BARK[t])
    lights = []
    for crack in (((6, 12), (6, 13), (6, 14), (6, 15), (6, 0), (7, 1), (7, 2), (7, 3), (6, 4), (6, 5), (6, 6)), ((13, 3), (13, 4), (13, 5), (13, 6), (13, 7), (14, 8), (14, 9), (14, 10))):
        for i, (x, y) in enumerate(crack):
            put(trunk, x, y, BARK[0])
            if i % 2 == 0: lights.append((x, y, STAR[2 if i % 4 == 0 else 1]))
    save('starwood_log', over(trunk, shine(lights))); save('starwood_log_glow', shine(lights))
    fleck = (214, 221, 226, 255)
    star = [(x, y, SILVER[t]) for x, y, t in ((7, 7, 0), (8, 7, 0), (7, 8, 0), (8, 8, 0), (7, 6, 0), (7, 5, 0), (7, 4, 1), (9, 7, 0), (10, 6, 0), (11, 6, 1), (6, 7, 0), (5, 6, 0), (4, 6, 1), (6, 9, 0), (5, 10, 0), (5, 11, 1), (9, 9, 0), (10, 10, 0), (10, 11, 1))]
    flecks = [(4, 5, fleck), (11, 3, fleck), (12, 10, fleck), (5, 12, fleck), (9, 9, fleck)]
    save('starwood_log_top', ringed(SILVER, (3, 2, 4, 2, 3, 4, 2), (BARK[1], BARK[2], BARK[1], BARK[0], BARK[2]), marks=star + flecks))
    stripped = grain(SILVER[1:5], 73, (2, 2, 1, 2, 2, 3, 2, 1, 2, 2, 2, 3, 2, 2, 1, 2))
    for x, y in ((3, 3), (12, 6), (7, 11), (14, 14)): put(stripped, x, y, fleck)
    save('stripped_starwood_log', stripped)
    save('stripped_starwood_log_top', ringed(SILVER, (3, 2, 4, 2, 3, 4, 2), (SILVER[3], SILVER[2], SILVER[3], SILVER[2], SILVER[4]), marks=star + flecks))
    board = planks([SILVER[0]] + SILVER[1:5], 75)
    for x, y in ((5, 1), (13, 5), (8, 9), (2, 13)): put(board, x, y, fleck)
    save('starwood_planks', board)

    # Wheelwork: a thick cast frame round a sunk, hammered panel, held by eight rivets
    plate = runs(IRON[0:3], 81, (12, 78, 10), (3, 4, 5, 6))
    for i in range(S):
        for d, c in ((0, IRON[3]), (1, IRON[2]), (2, IRON[2])):
            for x, y in ((i, d), (d, i), (i, 15 - d), (15 - d, i)):
                if d <= min(x, y, 15 - x, 15 - y): put(plate, x, y, c)
    for i in range(S): put(plate, i, 15, IRON[0]); put(plate, 15, i, IRON[0])
    for i in range(1, 15): put(plate, i, 14, IRON[1]); put(plate, 14, i, IRON[1])
    for i in range(3, 13):
        put(plate, i, 3, IRON[0]); put(plate, 3, i, IRON[0])
    for i in range(3, 13): put(plate, i, 12, IRON[3]); put(plate, 12, i, IRON[3])
    put(plate, 12, 3, IRON[1]); put(plate, 3, 12, IRON[1]); put(plate, 0, 0, IRON[4])
    for x, y in ((1, 1), (13, 1), (1, 13), (13, 13), (7, 1), (1, 7), (13, 7), (7, 13)):
        put(plate, x, y, (126, 134, 142, 255)); put(plate, x + 1, y, IRON[4]); put(plate, x, y + 1, IRON[4]); put(plate, x + 1, y + 1, IRON[0])
    save('wheelwork', plate)
    socket = ['................', '................', '.....oooooo.....', '...oorrrrrroo...', '..orrddddddrro..', '..orddddddddro..', '.orddddddddddro.', '.orddddddddddro.',
              '.orddddddddddro.', '.orddddddddddro.', '..orddddddddro..', '..orrddddddrro..', '...oorrrrrroo...', '.....oooooo.....', '................', '................']
    rim = canvas()
    for y, row in enumerate(socket):
        for x, ch in enumerate(row):
            if ch == 'r': put(rim, x, y, BRONZE[3 if x + y < 12 else 1 if x + y > 18 else 2])
            elif ch in 'od': put(rim, x, y, IRON[0] if ch == 'o' else (12, 13, 16, 255))
    base = over(plate, rim)
    lid = ['', '', '', '', '', '.....ssssss.....', '...ssssssssss...', '...llllllllll...', '...kkkkkkkkkk...', '...ssssssssss...', '.....ssssss.....']
    save('wheel_eye_shut', over(base, pick(lid, {'s': IRON[2], 'l': IRON[3], 'k': IRON[0]})))
    eye = pick(['', '', '', '', '', '......wwww......', '....wwyyyyww....', '...wwyhkkyyww...', '...wvzykkzzvw...', '....vvzzzzvv....', '......vvvv......'],
               {'w': (250, 242, 218, 255), 'v': (226, 210, 172, 255), 'y': (246, 172, 48, 255), 'z': (212, 122, 28, 255), 'h': (255, 232, 150, 255), 'k': (16, 10, 8, 255)})
    save('wheel_eye_open', base); save('wheel_eye_item', over(base, eye))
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
    # Armillary Ring: a bronze band engraved like an instrument, with a scale of degrees along its upper edge
    ring = runs(BRONZE[2:4], 92, (70, 30), (4, 6, 8, 10))
    for x in range(S):
        put(ring, x, 0, BRONZE[4]); put(ring, x, 1, BRONZE[3]); put(ring, x, 14, BRONZE[1]); put(ring, x, 15, BRONZE[0])
        put(ring, x, 9, BRONZE[0]); put(ring, x, 10, BRONZE[4])
        if x % 2: 
            for y in range(2, 7 if x % 8 == 1 else 5 if x % 4 == 1 else 4): put(ring, x, y, BRONZE[0])
    for x in (1, 9):
        for dx, dy in ((0, 0), (-1, 1), (1, 1), (0, 2)): put(ring, x + dx + 3, 11 + dy, BRONZE[0])
        put(ring, x + 3, 12, BRONZE[4])
    save('armillary_ring', ring)
    # Stargrass: a few thin stalks that bow under the one speck each carries
    stalks, tips = canvas(), []
    for stalk in (((2, 7), (2, 8), (2, 9), (3, 10), (3, 11), (3, 12), (4, 13), (4, 14), (4, 15)),
                  ((5, 2), (5, 3), (4, 4), (4, 5), (4, 6), (4, 7), (5, 8), (5, 9), (5, 10), (5, 11), (6, 12), (6, 13), (6, 14), (6, 15)),
                  ((7, 5), (8, 6), (8, 7), (8, 8), (8, 9), (7, 10), (7, 11), (7, 12)),
                  ((12, 3), (12, 4), (12, 5), (12, 6), (11, 7), (11, 8), (11, 9), (11, 10), (10, 11), (10, 12), (10, 13), (9, 14), (9, 15)),
                  ((14, 9), (14, 10), (14, 11), (13, 12), (13, 13), (13, 14), (12, 15)), ((8, 14), (8, 15)), ((1, 14), (2, 15)), ((15, 14), (14, 15))):
        for x, y in stalk[1:] if len(stalk) > 2 else stalk: put(stalks, x, y, DUST[0 if y >= 12 else 1 if y >= 8 else 2 if y >= 5 else 3])
        if len(stalk) > 2: tips.append(stalk[0] + (STAR[2],))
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


# ---- What joins the floors, and what others left on them ----

VEIL = ramp('8f97c2', 'b9c2ea', 'e6ebff')
FLAME = ramp('9a4a14', 'd9822b', 'f6b64c', 'ffdf8a', 'fff8dc')


def between():
    # Veilbark: Crownwood's pale grain in long plaited ridges. Most of it is only bark; here and there the light of both floors shows down a crack, and is gone again.
    trunk = grain(BONEW[1:5], 81, (1, 2, 2, 1, 1, 2, 2, 1, 1, 2, 1, 1, 2, 2, 1, 1))
    for base, sway, turn, reach in ((2, 1.0, 0.0, (0, 16)), (7, 1.3, 2.1, (3, 14)), (12, 1.0, 4.2, (0, 16))):
        for y in range(*reach):
            x = base + round(sway * math.sin(2 * math.pi * y / S + turn))
            put(trunk, x - 1, y, BONEW[5] if (y * 3 + base) % 7 else BONEW[4]); put(trunk, x, y, BONEW[2]); put(trunk, x + 1, y, BONEW[0] if (y * 5 + base) % 11 else BONEW[1])
    for x, y in scatter(1481, 7, 4): put(trunk, x, y, BONEW[1])
    save('veilbark', trunk)
    # Each crack follows a ridge, brightest in its middle.
    for name, base, sway, turn, reach in (('veilbark_vein', 2, 1.0, 0.0, (0, 16)), ('veilbark_thread', 12, 1.0, 4.2, (4, 16)), ('veilbark_glint', 7, 1.3, 2.1, (3, 11))):
        im, lit, mid = trunk.copy(), [], sum(reach) / 2
        for y in range(*reach):
            x = base + round(sway * math.sin(2 * math.pi * y / S + turn))
            near = 1 - abs(y + 0.5 - mid) / (mid - reach[0])
            put(im, x + 1, y, BONEW[0])
            lit.append((x, y, VEIL[2 if near > 0.75 else 1 if near > 0.4 else 0]))
        save(name, over(im, shine(lit))); save(name + '_glow', shine(lit))

    # Vigil Lamp: only the middle 8 x 8 shows, on every side of the lamp: one steady tongue behind amber glass
    lamp = canvas(FLAME[1])
    for y, row in enumerate(('00122100', '01133110', '01234210', '12344321', '12444421', '12444421', '11344311', '01133110')):
        for x, t in enumerate(row): put(lamp, 4 + x, 4 + y, FLAME[int(t)])
    save('vigil_lamp', lamp)

    # Ash Cast: ash baked to a shell. Folds where there was cloth, and cracks through to the hollow the body left
    cast = runs(ASHF[1:5], 83, (20, 38, 30, 12), (3, 4, 5, 6), thick=8)
    for x0, y0, n in ((0, 3, 7), (9, 6, 6), (2, 10, 6), (10, 13, 6)):
        for d in range(n): put(cast, x0 + d, y0 + d // 3, ASHF[0]); put(cast, x0 + d, y0 + d // 3 - 1, ASHF[6])
    for line in (((5, 5), (6, 6), (6, 7), (7, 8)), ((12, 10), (13, 11))):
        for k, (x, y) in enumerate(line): put(cast, x, y, DUST[1] if k in (0, len(line) - 1) else CHAR[4]); nudge(cast, ASHF, x + 1, y, 1)
    save('ash_cast', cast)


keter(); chokmah(); between()
OUT.mkdir(parents=True, exist_ok=True)


# ---- Binah: near-black, cold and wet, with bone and brass the only pale things ----

NIGHT = ramp('1d2027', '2e343e', '3c4350', '4a5361', '5e6878')
NIGHTF = ramp('1b1f26', '2d323b', '373c47', '424957', '4e5765', '6c7889')
JET = ramp('1a1b22', '21242b', '282c35', '31353f', '3c424e', '515866')
EARTH = ramp('161313', '282121', '362d2b', '443938', '554946', '706052')
MARAH = ramp('142928', '20403c', '2c564f', '3b6e65', '528f81')
MARAHF = ramp('112423', '1d3836', '254843', '2f5b53', '3c7166', '63a897')
EBON = ramp('131318', '202026', '2b2b33', '3a3a43', '535362')
EBONIN = ramp('24242a', '323239', '3e3e47', '4b4b56', '5d5d69')
WROUGHT = ramp('0f1014', '1c1f24', '2b2f35', '414650', '606774')
PALE = ramp('7f8a86', 'a9b4ae', 'd0d9d2', 'eef4ee')
WISP = ramp('4d8f83', '86cdbd', 'd2fff2')


def binah():
    save('nightstone', slate(NIGHTF, 201, splits=7))
    save('polished_nightstone', bordered(NIGHT, 202))
    brick = laid(NIGHT, 203, tombs, lift=(0, 0, 1))
    save('nightstone_bricks', brick)
    cracked = brick.copy()
    for path in (((3, 1), (4, 2), (4, 3), (5, 4), (6, 4), (6, 5)), ((12, 9), (11, 10), (11, 11), (10, 12), (10, 13)), ((1, 11), (2, 12), (2, 13))):
        for x, y in path: put(cracked, x, y, NIGHT[0]); nudge(cracked, NIGHT, x + 1, y, 1)
    save('cracked_nightstone_bricks', cracked)
    # a fluted column: three sunk channels, worn at the edges
    col = runs(NIGHT[1:4], 204, (20, 60, 20), (4, 5, 6, 8), upright=True)
    for y in range(S):
        for x in (3, 7, 8, 12): put(col, x, y, NIGHT[0])
        for x in (1, 5, 10, 14): nudge(col, NIGHT, x, y, 1)
        put(col, 0, y, NIGHT[4]); put(col, 15, y, NIGHT[1])
    save('nightstone_pillar', col)
    end = polished(NIGHT, 205)
    for i in range(4, 12):
        for x, y in ((i, 4), (4, i), (i, 11), (11, i)): put(end, x, y, NIGHT[0])
    save('nightstone_pillar_top', end)

    sand = runs(JET[1:5], 206, (18, 40, 30, 12), (1, 2, 2, 3), thick=6)
    for x, y in scatter(207, 5, 5): put(sand, x, y, JET[5])
    save('black_sand', sand); save('seabed', sand)
    save('dark_glass', glass(NIGHT, (74, 82, 94, 255), [(9, 9, (54, 60, 70, 255)), (6, 12, (54, 60, 70, 255))]))
    earth = runs(EARTH[1:5], 208, (20, 40, 28, 12), (1, 2, 3, 3), thick=8)
    for x, y in scatter(209, 6, 4.5): put(earth, x, y, EARTH[0]); put(earth, x + 1, y, EARTH[5])
    save('gravesoil', earth)
    buried = earth.copy()
    # a skull on its side, ribs, and a long bone, showing through the earth
    for y, row in enumerate(['................', '..wwww..........', '.wbbbbw....b....', '.bbdbdb...bw....', '.bbbbbb..bw.....', '..bbdb..bw......', '..wdbdw.b.......', '................',
                             '......w.b.b.b...', '.....bw.b.b.b.w.', '....b..b.b.b.b..', '.....bw.b.b.b.w.', '......w.b.b.b...', '................', '.wbbbbbbbbbw....', '.w........w.....']):
        for x, ch in enumerate(row):
            if ch in 'bwd': put(buried, x, y, {'b': BONE[2], 'w': BONE[4], 'd': EARTH[0]}[ch])
    save('buried_bones', buried)
    head = runs(NIGHT[1:4], 210, (22, 56, 22), (3, 4, 5, 6), thick=5)
    for x, y in ((5, 5), (6, 5), (7, 5), (9, 5), (10, 5), (5, 8), (6, 8), (8, 8), (9, 8), (10, 8), (6, 10), (7, 10), (9, 10)): put(head, x, y, NIGHT[0]); nudge(head, NIGHT, x, y + 1, 1)
    for i in range(S): nudge(head, NIGHT, i, 0, 1); nudge(head, NIGHT, 0, i, 1)
    moss = (47, 58, 48, 255)
    for x, y in ((1, 14), (2, 15), (3, 14), (12, 15), (13, 14), (14, 13), (15, 14), (0, 12), (7, 15)): put(head, x, y, moss)
    save('headstone', head)

    save('marahstone', stone(MARAHF, 211))
    save('marahstone_bricks', laid(MARAH, 212, tombs, lift=(0, 0, 1)))
    save('dark_marahstone', bordered(ramp('0e1d1c', '162d2c', '1e3c39', '274b46', '39655d'), 213))
    lamp = polished(MARAH, 214)
    for y in range(3, 13):
        for x in range(3, 13): put(lamp, x, y, WISP[0] if (x + y) % 5 else MARAH[4])
    core = [(x, y, WISP[2 if 6 <= x <= 9 and 6 <= y <= 9 else 1 if 5 <= x <= 10 and 5 <= y <= 10 else 0]) for x in range(3, 13) for y in range(3, 13) if (x * 3 + y * 5) % 7]
    save('marah_lamp', over(lamp, shine(core))); save('marah_lamp_glow', shine(core))

    # wrought iron: spear-headed uprights between two rails
    rail = canvas()
    for x in (1, 5, 9, 13):
        for y in range(3, 16): put(rail, x, y, WROUGHT[2]); put(rail, x + 1, y, WROUGHT[1])
        put(rail, x, 1, WROUGHT[4]); put(rail, x, 2, WROUGHT[3]); put(rail, x + 1, 2, WROUGHT[2]); put(rail, x - 1, 3, WROUGHT[3]); put(rail, x + 2, 3, WROUGHT[1])
    for y in (5, 13):
        for x in range(S): put(rail, x, y, WROUGHT[3]); put(rail, x, y + 1, WROUGHT[0])
    save('mourning_iron_fence', rail)

    bark = grain(EBON[1:5], 215, (0, 1, 1, 0, 2, 1, 0, 1, 1, 2, 0, 1, 0, 1, 2, 1))
    for x, y, n in ((2, 1, 6), (7, 5, 7), (11, 0, 5), (14, 8, 6), (5, 11, 4)): check(bark, EBON, x, y, n, EBON[4])
    for x, y in ((4, 4), (4, 5), (9, 12), (9, 13), (13, 3)): put(bark, x, y, (92, 96, 112, 255))  # wet
    save('ebonwood_log', bark)
    rings = (0, 3, 1, 3, 1, 2, 1)
    split = [(x, y, EBON[t]) for x, y, t in ((6, 8, 0), (7, 8, 0), (8, 7, 0), (9, 7, 0), (10, 6, 0), (11, 6, 0), (12, 5, 0), (13, 5, 0), (14, 4, 0), (15, 4, 0), (12, 6, 0), (13, 6, 0), (14, 5, 1), (4, 11, 1), (3, 12, 1))]
    save('ebonwood_log_top', ringed(EBONIN, rings, (EBON[1], EBON[2], EBON[0], EBON[3]), (-2, 1), split))
    inner = grain(EBONIN[1:5], 216, (1, 1, 2, 1, 0, 1, 2, 1, 1, 0, 1, 2, 1, 1, 0, 1))
    for x, y, n in ((3, 2, 5), (10, 7, 6), (13, 0, 4)):
        for d in range(n): put(inner, x, y + d, SILVER[0])
    save('stripped_ebonwood_log', inner); save('stripped_ebonwood_log_top', ringed(EBONIN, rings, (EBONIN[2], EBONIN[1], EBONIN[2], EBONIN[3]), (-2, 1), split))
    board = boards(EBONIN, 217, ((0, 2), (3, 7), (8, 10), (11, 15)), (4, None, 12, 7), (1, 2, 1, 2))
    for x, y in ((3, 1), (4, 1), (5, 1), (10, 5), (11, 5), (6, 9), (7, 9), (8, 9), (12, 13), (13, 13)): put(board, x, y, SILVER[0])
    save('ebonwood_planks', board)
    strands = canvas()
    for x, lean, c in ((2, 0, 1), (4, 1, 3), (7, 0, 2), (9, -1, 4), (12, 0, 1), (14, 1, 2)):
        for y in range(S): put(strands, x + (lean if y % 8 in (3, 4, 5) else 0), y, EBON[c] if (y + x) % 5 else EBON[min(4, c + 1)])
    for x, y in ((4, 6), (9, 11), (2, 13)): put(strands, x, y, (96, 100, 118, 255))
    save('weeping_strands', strands)
    flower = pick(['................', '................', '......p.........', '.....pwp...p....', '....pwgwp.pwp...', '.....pwp.pwgwp..', '......p...pwp...', '......s....p....',
                    '...p..s...s.....', '..pwp.s..s......', '.pwgwps.s.......', '..pwp.ss........', '...p.ss.........', '.....ls..l......', '....l.s.l.......', '.....lsl........'],
                  {'p': PALE[1], 'w': PALE[2], 'g': PALE[3], 's': (52, 62, 58, 255), 'l': (64, 76, 70, 255)})
    save('asphodel', flower)
    save('asphodel_glow', pick(['', '', '......p.........', '.....pwp...p....', '....pwgwp.pwp...', '.....pwp.pwgwp..', '......p...pwp...', '...........p....', '...p............', '..pwp...........', '.pwgwp..........', '..pwp...........', '...p............'],
                               {'p': PALE[0], 'w': PALE[1], 'g': PALE[2]}))


# ---- Chesed: blue and soaking, with white marble, and gold only where the lightning is ----

RAIN = ramp('3a4654', '4c5a69', '5f6e7e', '748494', '91a2b1')
RAINF = ramp('394552', '4b5967', '586775', '667684', '758694', '9db0bf')
LOAM = ramp('151b26', '1f2734', '2a3341', '364150', '455263', '6b8298')
DEW = ramp('173b3f', '20524f', '2c6b63', '3f877a', '5fa996', 'c9f2e8')
MARBLE = ramp('9aa9bb', 'b6c2cf', 'cfd8e0', 'e1e7ec', 'f1f5f8')
MARBLEF = ramp('a9b6c6', 'c3cdd8', 'd2dae2', 'dee5ea', 'e8edf1', 'f7fafc')
FULG = ramp('181d29', '252d3d', '354057', '4a5a78', '7288ac')
FULGF = ramp('171c28', '222a39', '2c3649', '39455d', '495874', '86a4cf')
AMBER = ramp('8a4d12', 'd18a24', 'ffc648', 'fff0a8', 'ffffff')
MERCY = ramp('4e6272', '637888', '788e9d', '90a5b2', 'b0c3cd')
MERCYIN = ramp('8299a8', '99afbc', 'adc1cc', 'bfd0d8', 'd3e0e5')
PETAL = ramp('5b86b8', '86b0d8', 'b4d5ee', 'e4f4fc')
LOTUS = ramp('1c3f9c', '3266d2', '669cf2', 'b6d8ff')
PAD = ramp('123a3c', '1b504e', '296a62', '3f8a7a')


def chesed():
    save('mercystone', stone(RAINF, 301))
    save('polished_mercystone', laid(RAIN, 302, waves, lift=(0,), soft=True, worn=0.3))
    brick = laid(RAIN, 303, flemish, worn=0.25)
    save('mercystone_bricks', brick)
    mossy = brick.copy()
    for x, y in ((0, 6), (1, 6), (2, 6), (2, 5), (3, 7), (4, 7), (5, 7), (6, 6), (12, 7), (13, 7), (14, 6), (15, 7), (15, 6), (7, 14), (8, 14), (8, 13), (9, 14), (9, 15), (10, 15), (11, 14), (12, 15), (7, 9), (7, 10), (6, 11), (1, 15), (2, 15), (2, 14)):
        put(mossy, x, y, DEW[1 + (x * 3 + y) % 3])
    for x, y in ((2, 5), (14, 6), (8, 13)): put(mossy, x, y, DEW[5])
    save('mossy_mercystone_bricks', mossy)
    loam = runs(LOAM[1:5], 304, (24, 40, 26, 10), (1, 2, 3, 3), thick=8)
    for x, y in scatter(305, 7, 4.2): put(loam, x, y, LOAM[5]); put(loam, x, y + 1, LOAM[0])
    save('dark_loam', loam)
    moss = runs(DEW[:4], 306, (16, 34, 34, 16), (1, 1, 2, 2), thick=10)
    for x, y in scatter(307, 9, 3.4): put(moss, x, y, DEW[4])
    for x, y in scatter(308, 5, 5): put(moss, x, y, DEW[5])
    save('dew_moss', moss)

    white = runs(MARBLEF[1:5], 309, (8, 30, 40, 22), (4, 5, 6, 8), thick=8)
    # long veins of lapis, wandering down across the tile and back to where they began
    for x, y in ((3, 0), (3, 1), (4, 2), (5, 3), (5, 4), (6, 5), (7, 6), (7, 7), (6, 8), (6, 9), (5, 10), (4, 11), (4, 12), (3, 13), (3, 14), (3, 15)): put(white, x, y, MARBLE[0])
    for x, y in ((8, 6), (9, 6), (10, 7), (11, 7), (12, 8), (13, 8), (14, 7), (15, 7)): put(white, x, y, MARBLE[1])
    for x, y in ((4, 3), (6, 6), (5, 9), (11, 8)): put(white, x, y, (104, 132, 184, 255))
    save('palace_marble', white)
    dressed = polished(MARBLE, 310)
    for x, y in ((4, 4), (5, 5), (6, 5), (7, 6), (8, 7), (9, 7), (10, 8)): put(dressed, x, y, MARBLE[1])
    save('polished_palace_marble', dressed)
    cut = polished(MARBLE, 311)
    # Two drops of rain cut in it, a big one and one that comes after: dark on the left where the stone shades them, bright along the lower edge.
    for cx, top, rows in ((6, 3, ('1', '1', '12', '012', '0122', '01123', '01123', '01123', '0122', '112')), (12, 2, ('1', '1', '12', '012', '012', '12'))):
        for k, row in enumerate(rows):
            left = cx - (len(row) - 1) // 2
            for i, c in enumerate(row): put(cut, left + i, top + k, ((66, 94, 150, 255), (96, 128, 188, 255), (126, 160, 214, 255), (176, 204, 238, 255))[int(c)])
            if k >= len(rows) - 3: put(cut, left + len(row), top + k + 1, MARBLE[4])
        for i in range(-1, 2): put(cut, cx + i, top + len(rows), MARBLE[4])
    save('chiseled_palace_marble', cut)
    col = runs(MARBLE[2:5], 312, (20, 50, 30), (4, 5, 6, 8), upright=True)
    for y in range(S):
        for x in (2, 6, 9, 13): put(col, x, y, MARBLE[0])
        for x in (3, 7, 10, 14): put(col, x, y, MARBLE[1])
        put(col, 0, y, MARBLE[4]); put(col, 15, y, MARBLE[1])
    save('palace_marble_pillar', col)
    end = polished(MARBLE, 313)
    for i in range(4, 12):
        for x, y in ((i, 4), (4, i), (i, 11), (11, i)): put(end, x, y, MARBLE[0])
    save('palace_marble_pillar_top', end)

    # glass that lightning made of the ground: dark, and branching the way it did
    glassy = runs(FULGF[1:5], 314, (20, 40, 28, 12), (2, 3, 4), thick=8)
    for path in (((8, 0), (8, 1), (7, 2), (7, 3), (8, 4), (9, 5), (9, 6), (8, 7), (8, 8), (7, 9), (6, 10), (6, 11), (7, 12), (8, 13), (8, 14), (8, 15)), ((10, 6), (11, 7), (12, 7), (13, 8), (14, 9), (15, 9), (0, 9), (1, 10)), ((5, 10), (4, 9), (3, 9), (2, 8)), ((7, 3), (6, 4), (5, 4), (4, 5))):
        for k, (x, y) in enumerate(path): put(glassy, x, y, FULG[4] if k % 3 else FULGF[5])
    save('fulgurite', glassy)
    crystal = pick(['................', '.......a........', '......abc.......', '......abc...a...', '..a...bbc..abc..', '.abc..bbca.abc..', '.abc.abbca.bbc..', '.bbc.abbcabbca..', '.bbcaabdcabbca..', '..bbabbdcbbdca..', '..bbabddcbdca...',
                     '...bbbddcbdc....', '...abbddbddc....', '....bbddbdc.....', '....abdddbc.....', '.....eeeee......'], {'a': AMBER[4], 'b': AMBER[2], 'c': AMBER[1], 'd': AMBER[3], 'e': FULG[2]})
    save('chashmal_cluster', crystal)
    lit = crystal.copy()
    for x in range(S): put(lit, x, 15, CLEAR)
    save('chashmal_cluster_glow', lit)

    bark = grain(MERCY[1:5], 315, (1, 2, 1, 0, 2, 1, 1, 2, 1, 0, 1, 2, 1, 1, 0, 2))
    for x, y, n in ((3, 2, 6), (8, 7, 6), (12, 0, 5), (14, 9, 5)): check(bark, MERCY, x, y, n, MERCY[4])
    for x, y in ((5, 3), (5, 4), (10, 12), (10, 13), (1, 9)): put(bark, x, y, PETAL[3])  # running with water
    save('mercywood_log', bark)
    rings = (1, 3, 2, 3, 2, 3, 1)
    save('mercywood_log_top', ringed(MERCYIN, rings, (MERCY[1], MERCY[2], MERCY[0], MERCY[3])))
    inner = grain(MERCYIN[1:5], 316, (1, 1, 2, 1, 0, 1, 2, 1, 1, 0, 1, 2, 1, 1, 0, 1))
    save('stripped_mercywood_log', inner); save('stripped_mercywood_log_top', ringed(MERCYIN, rings, (MERCYIN[2], MERCYIN[1], MERCYIN[2], MERCYIN[3])))
    save('mercywood_planks', pegged(boards(MERCYIN, 317, ((0, 4), (5, 9), (10, 15)), (11, 3, 7), (2, 1, 2)), MERCYIN, ((9, 2), (14, 2), (1, 7), (6, 7), (5, 12), (10, 12))))

    # hanging clusters of small flowers, thick at the top and trailing to points
    fall = canvas()
    rnd = random.Random(318)
    for x0, long, lean in ((2, 13, 0), (5, 16, 1), (8, 11, 0), (11, 16, -1), (14, 12, 0)):
        for y in range(long):
            wide = 1 if y < long * 0.65 else 0
            for dx in range(-wide, wide + 1):
                if rnd.random() < 0.86: put(fall, x0 + dx + (lean if y > 9 else 0), y, PETAL[rnd.choices((0, 1, 2, 3), (18, 34, 32, 16))[0]])
    save('mercy_blossom', fall)
    glint = canvas()
    for y in range(S):
        for x in range(S):
            c = fall.getpixel((x, y))
            if c == PETAL[3]: put(glint, x, y, c)
    save('mercy_blossom_glow', glint)
    pad = canvas()
    for y in range(S):
        for x in range(S):
            d, a = math.hypot(x - 7.5, y - 7.5), math.degrees(math.atan2(y - 7.5, x - 7.5))
            if d < 7.6 and not (30 < a < 55 and d > 2): put(pad, x, y, PAD[0 if d > 6.7 else 3 if (int(a + 180) // 30) % 3 == 0 and d > 2.5 else 1 + (x * 5 + y * 3) % 2])
    save('blue_lotus_pad', pad)
    save('blue_lotus', pick(['', '', '', '.......c........', '......cdc.......', '..b...cdc...b...', '..bc..cdc..cb...', '..bcc.cdc.ccb...', '...bccbdbccb....', '...abcbybcba....', '....abbybba.....', '.....aayaa......', '..pp..aaa..pp...', '.pPPppppppppPPp.', '..ppPPPpPPPPpp..', '....pppppppp....'],
                            {'a': LOTUS[0], 'b': LOTUS[1], 'c': LOTUS[2], 'd': LOTUS[3], 'y': AMBER[3], 'p': PAD[1], 'P': PAD[3]}))
    reeds = canvas()
    for x, moves in ((3, 'uuuuuuluuuu'), (5, 'uuuruuuuuuuuuu'), (8, 'uuuuuuuuluuuu'), (10, 'uuuuuruuuuuuuur'), (13, 'uuuuuuruuu')):
        tx, ty = blade(reeds, x, moves, [PAD[0], PAD[1], PAD[2], DEW[3], DEW[4]])
        for d in range(3): put(reeds, tx, ty + d, LOAM[4])
        put(reeds, tx + 1, ty + 1, DEW[5])
    save('rain_reeds', reeds)
    ice = pick(['................', '................', '.......d........', '......cdc.......', '...d...c...d....', '..cdc..c..cdc...', '...cc.bcb.cc....', '....cb.c.bc.....', '..d..cbcbc..d...', '.cdcc.bcb.ccdc..', '...cbb.c.bbc....', '.....bbcbb......', '..c...bcb...c...',
                '...cbb.b.bbc....', '.....bbbbb......', '.......b........'], {'b': (110, 150, 184, 255), 'c': (168, 204, 228, 255), 'd': (236, 248, 255, 255)})
    save('frost_fern', ice)
    wafer = canvas()
    for y in range(S):
        for x in range(S):
            d = math.hypot(x - 7.5, y - 7.5) + (0.7 if (x * 7 + y * 11) % 5 == 0 else 0)
            if d < 6.4: put(wafer, x, y, [(255, 253, 244, 255), (247, 243, 228, 255), (232, 226, 206, 255)][0 if d < 3 else 1 if d < 5.6 else 2])
    for x, y in ((5, 6), (9, 5), (7, 10), (10, 9), (6, 8)): put(wafer, x, y, (219, 208, 180, 255))
    save('manna', wafer)


def daat():
    # still black water that isn't water: almost nothing on it, so that it reads as a mirror with nothing to show
    deep = runs(ramp('08080a', '0b0b0e', '0e0e12', '121217'), 401, (30, 40, 24, 6), (6, 8, 9, 12), thick=4)
    save('deep', deep)
    mist = lay(ramp('8f9498', 'a4a9ac', 'b9bdc0', 'cfd3d5', 'e6e8e9'), field(402, ((3, 3, 1.0), (6, 5, 0.6))), (18, 24, 26, 20, 12))
    save('hollow', mist)


# ---- Tiferet: cream stone, white marble veined with gold, tiled roofs, and the Heart's own wood ----

BETH = ramp('a08657', 'bfa674', 'd2bc8d', 'e0cda3', 'efe1bd')
BETHF = ramp('ad9463', 'c3ab7a', 'ceb88a', 'd8c498', 'e2d0a8', 'efe2c1')
GILT = ramp('b9b1a0', 'd6cfc0', 'e1dbcd', 'eae5d9', 'f2eee5', 'fbf9f3')
VEIN = ramp('9c6f22', 'c9942f', 'efc35a', 'ffe9a2')
TILE = ramp('5e3a17', '8a5a22', 'a8722c', 'c48b3a', 'dfae58')
HEART = ramp('4d2f16', '6a431f', '825529', '986837', 'b1804a')
HEARTIN = ramp('8a5a26', 'b07a35', 'c79346', 'd8a95a', 'e9c37a')
SUNMOSS = ramp('6d5f22', '84742b', '988736', 'ab9a44', 'c3b259', 'e2d07c')
LEAFG = ramp('8a5f16', 'b38222', 'd3a232', 'ecc351', 'fbe08a')
CLOTH = ramp('c8b284', 'dccba3', 'ebdfc2', 'f6eeda', 'fffbf0')


# The heart at the middle of heartwood, which the city's gold runs up through.
HEARTS = [(5 + x, 5 + y, int(t)) for y, row in enumerate(('..11..', '.1221.', '123321', '123321', '.1221.', '..11..')) for x, t in enumerate(row) if t != '.']


def tiferet():
    rock = runs(GILT[1:5], 601, (12, 36, 36, 16), (3, 4, 5, 6), thick=8)
    for x, y in scatter(602, 3, 6): put(rock, x, y, GILT[0])
    plain = rock.copy()
    for path in (((0, 11), (1, 10), (2, 10), (3, 9), (4, 8), (4, 7), (5, 6), (6, 6), (7, 5), (8, 5)), ((4, 9), (5, 10), (6, 11), (6, 12)), ((11, 15), (11, 14), (12, 13), (13, 12), (14, 12), (15, 11))):
        for k, (x, y) in enumerate(path): put(rock, x, y, VEIN[1 + k % 3 // 2]); put(rock, x, y + 1, GILT[1])
    save('gilt_marble', rock)
    save('gilt_marble_plain', plain)
    clumps = ((3, 3), (11, 4), (6, 10), (13, 12))
    for name, tones, glint in (('gilt_marble_gold_ore', ramp('8a5a14', 'c98f22', 'f6c93e', 'fff0a0'), 2), ('fools_gold_ore', ramp('7d6a2a', 'b39a3c', 'e2cc5c', 'fdf6b8'), 4)):
        ore = rock.copy()
        for n, (x, y) in enumerate(clumps):
            for dx, dy, t in ((0, 0, 2), (1, 0, 1), (0, 1, 1), (-1, 0, 2), (0, -1, 3), (1, 1, 0), (-1, 1, 0), (2, 0, 0), (1, -1, 2)):
                if (dx, dy) == (2, 0) and n % 2: continue
                put(ore, x + dx, y + dy, tones[t])
        for x, y in scatter(603, glint, 5): put(ore, x, y, tones[3])
        save(name, ore)
    moss = runs(SUNMOSS[:4], 604, (16, 32, 34, 18), (1, 1, 2, 2), thick=10)
    for x, y in scatter(605, 10, 3.4): put(moss, x, y, SUNMOSS[4])
    for x, y in scatter(606, 5, 5): put(moss, x, y, SUNMOSS[5])
    save('sun_moss', moss)

    save('bethel_stone', stone(BETHF, 610, pits=3))
    save('polished_bethel_stone', lozenge(BETH, 611))
    save('bethel_bricks', banded(BETH, ramp('ad8f5c', 'b8995f', 'c4a56c', 'cdb07a', 'd9bf8c'), 612))
    # The sun, eight rays, sunk in a round.
    sun = laid(BETH, 613, lambda x, y: (x // 16, y // 16), lift=(0,), soft=True)
    stamp(sun, 1, 1, ('....ddddd....', '..dd.....dd..', '.d..1.2.1..d.', '.d...121...d.', 'd.1.22222.1.d', 'd..1233321..d', 'd.2223432 22.d'.replace(' ', ''), 'd..1233321..d', 'd.1.22222.1.d', '.d...121...d.', '.d..1.2.1..d.', '..dd.....dd..', '....ddddd....'),
          {'d': BETH[0], '1': VEIN[0], '2': VEIN[1], '3': VEIN[2], '4': VEIN[3]})
    save('chiseled_bethel_stone', sun)
    col = runs(BETH[2:5], 614, (20, 50, 30), (4, 5, 6, 8), upright=True)
    for y in range(S):
        for x in (3, 8, 12): put(col, x, y, BETH[0])
        for x in (4, 9, 13): put(col, x, y, BETH[1])
        put(col, 0, y, BETH[4]); put(col, 15, y, BETH[1])
    save('bethel_pillar', col)
    end = polished(BETH, 615)
    for i in range(4, 12):
        for x, y in ((i, 4), (4, i), (i, 11), (11, i)): put(end, x, y, VEIN[1])
    save('bethel_pillar_top', end)

    # round tiles, four courses to the block, each lapping the one below
    tiles = canvas()
    for y in range(S):
        for x in range(S):
            row, down = y // 4, y % 4
            across = (x + (row % 2) * 2) % 4
            t = (3, 2, 2, 1)[down]
            if across == 0: t = max(0, t - 1)
            if down == 3 and across in (0, 3): t = 0
            if down == 0 and across == 2: t = 4
            put(tiles, x, y, TILE[t])
    save('gilded_tiles', tiles)

    # a floor of small stones: gold ground, cream border, and a knot of six
    floor = canvas()
    for y in range(S):
        for x in range(S):
            d = math.hypot(x - 7.5, y - 7.5)
            a = math.atan2(y - 7.5, x - 7.5)
            petal = 5.4 + 1.5 * math.cos(a * 6)
            c = (VEIN[2] if (x + y) % 2 else VEIN[1]) if d < petal else (BETH[3] if (x * 3 + y) % 4 else BETH[2])
            if petal - 0.9 < d < petal: c = (146, 74, 44, 255)
            if d < 2: c = VEIN[3]
            if x % 15 == 0 or y % 15 == 0: c = VEIN[1 if (x + y) % 3 else 2]
            put(floor, x, y, c)
    save('gold_mosaic', floor)

    bark = grain(HEART[:5], 620, (1, 2, 3, 1, 0, 2, 3, 2, 1, 2, 3, 1, 0, 2, 2, 3))
    seams = canvas()
    for path in (((3, 0), (3, 1), (4, 2), (4, 3), (4, 4), (4, 5), (3, 6), (3, 7), (3, 8)), ((11, 6), (11, 7), (12, 8), (12, 9), (12, 10), (11, 11), (11, 12), (11, 13), (11, 14))):
        for k, (x, y) in enumerate(path):
            c = VEIN[0 if k in (0, len(path) - 1) else 1 + (k % 4 == 2)]
            put(bark, x, y, c); put(seams, x, y, c); put(bark, x - 1, y, HEART[0])
    save('heartwood_log', bark); save('heartwood_log_glow', seams)
    # the Tree's wood where a Heart has died: grey-black, and nothing running in the seams
    DEAD = ramp('100e0d', '1a1715', '26221f', '332e2a', '443e39')
    bark = grain(DEAD, 620, (1, 2, 3, 1, 0, 2, 3, 2, 1, 2, 3, 1, 0, 2, 2, 3))
    for x in range(S):
        for y in range(S):
            if seams.getpixel((x, y))[3]: put(bark, x, y, DEAD[0]); put(bark, x + 1, y, DEAD[4])
    save('dead_heartwood_log', bark)
    rings = (1, 3, 2, 3, 2, 3, 1)
    save('dead_heartwood_log_top', ringed(DEAD, rings, (DEAD[1], DEAD[2], DEAD[0], DEAD[3]), marks=[(x, y, DEAD[t // 2]) for x, y, t in HEARTS]))
    gold = [(x, y, (HEARTIN[0], HEARTIN[0], VEIN[1], VEIN[3])[t]) for x, y, t in HEARTS]
    save('heartwood_log_top', ringed(HEARTIN, rings, (HEART[1], HEART[2], HEART[0], HEART[3]), marks=gold))
    save('stripped_heartwood_log', grain(HEARTIN[1:5], 621, (1, 1, 2, 1, 0, 1, 2, 1, 1, 0, 1, 2, 1, 1, 0, 1)))
    save('stripped_heartwood_log_top', ringed(HEARTIN, rings, (HEARTIN[2], HEARTIN[1], HEARTIN[2], HEARTIN[3]), marks=gold))
    save('heartwood_planks', laid(HEARTIN, 622, herringbone, lift=(0, 0, 1, -1), weights=(15, 65, 20)))
    # A door that people went in and out of: five boards in a dark frame, gold straps, and a small sun to look out by.
    board = grain(HEARTIN[1:5], 640, (1, 2, 1, 0, 1, 2, 1, 2, 1, 0, 1, 2, 1, 2, 1, 1))
    gold = ramp('7a4a10', 'b87a1e', 'ecb03c', 'ffe28a')
    for half in ('top', 'bottom'):
        door = board.copy()
        for y in range(S):
            for x in range(S):
                if x in (0, 15) or half == 'top' and y == 0 or half == 'bottom' and y == 15: put(door, x, y, HEARTIN[0])
                elif x in (1, 14) or half == 'top' and y == 1 or half == 'bottom' and y == 14: put(door, x, y, HEARTIN[2] if x == 1 or y == 1 else HEARTIN[1])
                elif x in (4, 7, 10): put(door, x, y, HEARTIN[0])
        for y in ((12,) if half == 'top' else (3, 11)):
            for x in range(1, 13):
                put(door, x, y, gold[3 if x in (2, 6, 10) else 2]); put(door, x, y + 1, gold[0])
            put(door, 13, y, gold[1])
        if half == 'top':
            for y in range(3, 11):
                for x in range(4, 12):
                    d = math.hypot(x - 7.5, y - 6.5)
                    if d < 2.9: door.putpixel((x, y), CLEAR if x not in (7, 8) and y not in (6, 7) else (*gold[2 if (x + y) % 2 else 1][:3], 255))
                    elif d < 4.1: put(door, x, y, gold[3 if y < 6 else 1 if y > 8 else 2])
        else:
            for x, y, c in ((12, 0, 3), (13, 0, 1), (12, 1, 2), (13, 1, 0), (12, 2, 0)): put(door, x, y, gold[c])
        save(f'heartwood_door_{half}', door)
    # what runs in the Heart: warm gold, moving slowly
    # what runs in the Heart is beaten thin, sheet upon sheet, each with its own bright edge
    def beaten(colours):
        seeds = scatter(623, 9, 4.4)
        im = canvas()
        for y in range(S):
            for x in range(S):
                near = sorted((min(abs(x - a), S - abs(x - a)) + 0.0 * k + min(abs(y - b), S - abs(y - b)) * 1.3, k, (x - a + 8) % S - 8, (y - b + 8) % S - 8) for k, (a, b) in enumerate(seeds))
                _, k, dx, dy = near[0]
                edge = near[1][0] - near[0][0] < 1.1
                t = (3 if dx + dy < -1 else 2) if not edge else (4 if dx + dy < 0 else 1)
                put(im, x, y, colours[t])
        return im
    save('heart_gold', beaten(ramp('c9851f', 'e3a633', 'f6c550', 'ffdf83', 'fff3c0')))
    # the same with nobody home
    save('dead_heart_gold', beaten(ramp('0c0a09', '1a1613', '231e1a', '2d2621', '40372f')))

    leaves = canvas()
    rnd = random.Random(624)
    for y in range(S):
        for x in range(S):
            if rnd.random() < 0.82: put(leaves, x, y, LEAFG[rnd.choices(range(4), (14, 32, 36, 18))[0]])
    for x, y in scatter(625, 9, 3.6): put(leaves, x, y, LEAFG[4]); put(leaves, x + 1, y, LEAFG[3]); put(leaves, x, y + 1, LEAFG[0])
    save('heartwood_leaves', leaves)
    # The King's tree is in full gold all year: brighter, and broader in the leaf. Each leaf is drawn whole, with a lit edge and a shadow under it.
    rich = ramp('8a5a10', 'b57d18', 'dca428', 'f6c945', 'ffec9c')
    def leaf(im, x, y, turn, light):
        for dx, dy, c in ((0, 0, 3), (1, 0, 2), (2, 0, 1), (1, -1, 4), (0, 1, 1), (2, 1, 0)):
            for _ in range(turn): dx, dy = -dy, dx
            put(im, x + dx, y + dy, rich[max(0, min(4, c + light))])
    crown = canvas()
    rnd = random.Random(631)
    for light, seed, count, apart in ((-1, 632, 26, 2.4), (0, 633, 16, 3.2), (0, 634, 8, 4.4)):
        for x, y in scatter(seed, count, apart): leaf(crown, x, y, rnd.randrange(4), light)
    save('gold_leaves', crown)
    for n, (count, apart) in enumerate(((7, 4.6), (15, 3.2), (30, 2.0)), 1):
        lying = canvas()
        for x, y in scatter(640 + n, count, apart): leaf(lying, x, y, rnd.randrange(4), rnd.choice((-1, 0, 0)))
        save(f'fallen_gold_leaves_{n}', lying)

    lamp, core = canvas(), canvas()
    for y in range(S):
        for x in range(S):
            edge = x in (0, 15) or y in (0, 1, 14, 15) or x in (5, 10)
            if edge: put(lamp, x, y, TILE[3 if (x + y) % 5 == 0 else 1 if y in (1, 15) else 2])
            else:
                c = VEIN[3] if 4 < y < 12 and x not in (1, 14) else VEIN[2]
                put(lamp, x, y, c); put(core, x, y, c)
    save('street_lamp', lamp); save('street_lamp_glow', core)
    out = canvas()
    for y in range(S):
        for x in range(S):
            edge = x in (0, 15) or y in (0, 1, 14, 15) or x in (5, 10)
            put(out, x, y, TILE[2 if edge else 0] if edge else ((52, 47, 42, 255) if (x + y) % 7 else (78, 70, 62, 255)))
    save('dead_street_lamp', out)

    # The veil "of blue, and purple, and crimson, and fine linen". It is a whole country wide, so the linen is quiet, and the three colours are a thread each.
    LINEN = ramp('bdb09a', 'cfc4b0', 'dcd3c2', 'e6dfd1', 'f0ebe0')
    weave = canvas()
    for y in range(S):
        for x in range(S):
            over = (x // 2 + y // 2) % 2
            put(weave, x, y, LINEN[(3 if y % 2 == 0 else 2) if over else (2 if x % 2 == 0 else 1)])
    # Seen from above, where it is a floor to the horizon, there's only the linen, with a slub in it here and there.
    plain = weave.copy()
    for x, y in scatter(655, 9, 4): put(plain, x, y, LINEN[4]); put(plain, (x + 1) % S, y, LINEN[3])
    for x, y in scatter(656, 5, 5): put(plain, x, y, LINEN[0])
    save('temple_veil_flat', plain)
    for y, dyed in ((2, ('5f6ea6', '7f8dbf')), (7, ('7d5a92', '9b79ae')), (12, ('a04a4c', 'bf6c68'))):
        lit = ramp(*dyed)
        for x in range(S):
            if x // 2 % 2 == y % 2: put(weave, x, y, lit[x % 2])
    for x, y in scatter(655, 5, 6): put(weave, x, y, LINEN[4])
    save('temple_veil', weave)

    door = polished(ramp('6a4316', '93641f', 'b9842b', 'd6a441', 'f3cc6c'), 630)
    for i in range(3, 13):
        for x, y in ((i, 3), (3, i), (i, 12), (12, i)): put(door, x, y, TILE[0])
    for x, y in ((7, 6), (8, 6), (6, 7), (7, 7), (8, 7), (9, 7), (6, 8), (7, 8), (8, 8), (9, 8), (7, 9), (8, 9)): put(door, x, y, VEIN[3] if y < 8 else VEIN[2])
    save('crypt_door', door)
    for name, c in (('trial_lamp', None), ('trial_lamp_lit', VEIN)):
        face = polished(BETH, 631)
        glow = canvas()
        for y in range(S):
            for x in range(S):
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 5.6: put(face, x, y, TILE[1] if d > 4.5 else ((40, 34, 30, 255) if (x + y) % 5 else (62, 52, 44, 255)))
                if c and d < 4.5: put(face, x, y, c[3 if d < 2.6 else 2]); put(glow, x, y, c[3 if d < 2.6 else 2])
        save(name, face)
        if c: save(name + '_glow', glow)
    bowl = runs(ramp('6b4119', '8c5a22', 'ad762e', 'cd9742'), 632, (18, 40, 30, 12), (3, 4, 5, 7), thick=6)
    for i in range(S): put(bowl, i, 0, (236, 190, 104, 255)); put(bowl, i, 15, (74, 44, 18, 255)); put(bowl, i, 5, (84, 52, 20, 255))
    for i in range(0, 16, 4):
        for x, y in ((i + 1, 2), (i + 2, 2), (i, 3), (i + 3, 3)): put(bowl, x, y, (236, 190, 104, 255))
    save('brazen_bowl', bowl)
    save('brazen_bowl_coals', lay(ramp('1a1310', '2a1d18', '3d2a21', '55382a'), field(633, ((5, 5, 1.0), (8, 8, 0.8))), (26, 34, 26, 14)))
    save('brazen_bowl_fire', lay(ramp('a83c10', 'e2731c', 'ffae3a', 'ffe58c'), field(633, ((5, 5, 1.0), (8, 8, 0.8))), (22, 32, 30, 16)))
    # "I will not let thee go": a curtain of light you can see through
    light = canvas()
    for y in range(S):
        for x in range(S):
            a = 50 + (60 if x % 5 == 2 else 0) + (40 if (x * 3 + y) % 7 == 0 else 0)
            put(light, x, y, (255, 214, 120, a))
    save('wrestling_light', light)
    # The Younger's wall: light standing up in threads, thickest where two run close.
    wall = canvas()
    for x in range(S):
        thread = (150, 60, 78, 104, 62, 56, 176, 92, 60, 70, 118, 66, 56, 84, 134, 74)[x]
        for y in range(S):
            knot = 44 if (x * 7 + y * 5) % 23 == 0 else 0
            a = min(230, thread + knot + (14 if (y + x // 3) % 8 < 2 else 0))
            put(wall, x, y, (255, 250, 222, a) if a > 145 else (255, 222, 130, a) if a > 88 else (255, 190, 84, a))
    save('judgment_light', wall)
    pane = canvas()
    for y in range(S):
        for x in range(S):
            lead = (x + y) % 8 == 0 or (x - y) % 8 == 0 or x in (0, 15) or y in (0, 15)
            put(pane, x, y, (96, 66, 30, 255) if lead else ((246, 178, 70, 170) if (x // 4 + y // 4) % 3 else (255, 222, 140, 170)))
    save('amber_glass', pane)


# ---- Gevurah: dark red and black, iron, and whatever is still alight ----

WRATH = ramp('3a100e', '541a16', '6e241e', '86332a', 'a4493b')
WRATHF = ramp('3f1311', '561c18', '63211c', '702822', '81322a', '9c4a3e')
CINDERF = ramp('100d0d', '1a1615', '231d1c', '2d2523', '3a2f2c', '52423d')
BRIM = ramp('140c0b', '241411', '35201a', '4a2c22', '61402f')
MOLTEN = ramp('7a1c0a', 'c43a10', 'f27a22', 'ffc860')
STEEL = ramp('16171b', '24262c', '343840', '484e58', '68707c', 'a2abb6')
QUARTZ = ramp('a79b93', 'd3c9c1', 'ece6e0', 'fffdfa')
CHARRED = ramp('0d0a0a', '171212', '211a19', '2d2423', '3c302e')
EMBERIN = ramp('3b1512', '56201a', '6f2d23', '8a3d2e', 'a8543f')


def gevurah():
    save('wrathstone', stone(WRATHF, 501))
    # split by heat: a net of dark cracks with a lit lip under each
    split = stone(WRATHF, 501)
    for path in (((0, 5), (1, 5), (2, 6), (3, 6), (4, 7), (5, 7), (6, 6), (7, 6), (8, 5), (9, 4), (10, 4), (11, 3), (12, 3), (13, 4), (14, 4), (15, 5)), ((5, 8), (5, 9), (4, 10), (4, 11), (5, 12), (5, 13), (6, 14), (6, 15), (7, 0), (7, 1), (8, 2), (8, 3)), ((11, 4), (12, 5), (12, 6), (11, 7), (11, 8), (12, 9), (13, 10), (13, 11)), ((6, 13), (7, 12), (8, 12), (9, 11), (10, 11), (11, 10))):
        for x, y in path: put(split, x, y + 1, WRATHF[5])
        for x, y in path: put(split, x, y, (34, 9, 9, 255))
    save('cracked_wrathstone', split)
    # worn down to a coarse, duller grit with bits of iron and bone in it
    grit = runs(ramp('4a2620', '5a3027', '69392e', '7a4638'), 519, (18, 36, 30, 16), (1, 1, 2, 2), thick=6)
    for x, y in scatter(520, 7, 4): put(grit, x, y, (148, 104, 84, 255)); put(grit, x, y + 1, (58, 28, 24, 255))
    for x, y in scatter(521, 3, 6): put(grit, x, y, STEEL[4]); put(grit, x + 1, y, STEEL[1])
    save('wrath_grit', grit)
    save('polished_wrathstone', pointed(WRATH, 502))
    save('wrathstone_bricks', hewn(WRATH, 503))
    cinders = runs(CINDERF[1:5], 504, (20, 38, 28, 14), (1, 1, 2, 2, 3), thick=8)
    for x, y in scatter(505, 8, 3.8): put(cinders, x, y, CINDERF[5]); put(cinders, x, y + 1, CINDERF[0])
    for x, y in scatter(506, 3, 6): put(cinders, x, y, MOLTEN[0])
    save('cinders', cinders)

    # a crust broken into plates, still molten in the cracks between them
    seeds = scatter(507, 8, 4.4)
    crust, cracks = runs(BRIM[1:5], 508, (26, 40, 24, 10), (2, 3, 4), thick=6), canvas()
    for y in range(S):
        for x in range(S):
            near = sorted(math.hypot(min(abs(x - a), S - abs(x - a)), min(abs(y - b), S - abs(y - b))) for a, b in seeds)
            gap = near[1] - near[0]
            if gap < 0.75:
                c = MOLTEN[2 if gap < 0.22 else 1]
                put(crust, x, y, c); put(cracks, x, y, c)
            elif gap < 1.5: put(crust, x, y, BRIM[0])
    save('brimstone', crust); save('brimstone_glow', cracks)

    heap = runs(CINDERF[:4], 509, (22, 36, 28, 14), (1, 2, 2, 3), thick=12)
    for x, y in scatter(510, 7, 4.4): put(heap, x, y, STEEL[4]); put(heap, x + 1, y, STEEL[2]); put(heap, x, y + 1, CINDERF[0])
    for x, y in scatter(511, 2, 7): put(heap, x, y, (150, 92, 58, 255))
    save('slag', heap)

    # drawn steel: smooth, with one soft band of light slanting across it and a few old scratches along the slant
    def steel(tones, seed, nicks):
        im, rnd = canvas(), random.Random(seed)
        for y in range(S):
            for x in range(S):
                k = (x + y) % 16 / 16
                put(im, x, y, tones[2 if 0.42 < k < 0.6 else 1 if 0.3 < k < 0.75 else 0])
        for x, y in scatter(seed, nicks, 5):
            for d in range(rnd.choice((2, 3, 4))): put(im, x + d, y - d, tones[3])
        return im
    flat = steel(ramp('343a44', '383f4a', '3e4651', '59636f'), 512, 3)
    save('blade', flat)
    # where it was ground to an edge: nearly white
    save('blade_edge', steel(ramp('828d99', '8b96a2', '98a3ae', 'c6ced5'), 516, 2))
    brass = runs(ramp('3b2f1e', '4e3e27', '62502f', '80693c'), 517, (18, 44, 28, 10), (3, 4, 5, 7), thick=6)
    for x, y in scatter(518, 4, 5): put(brass, x, y, (58, 76, 64, 255)); put(brass, x + 1, y, (70, 92, 76, 255))
    save('blade_guard', brass)
    # leather wound round and round the grip
    wrap = canvas()
    for y in range(S):
        for x in range(S): put(wrap, x, y, ramp('1c1210', '2e1d19', '3a2520', '472e27')[(0, 1, 3, 2)[(y * 2 + x) // 2 % 4]])
    save('blade_grip', wrap)
    vein = flat.copy()
    for path in (((4, 0), (4, 1), (5, 2), (5, 3), (6, 4), (6, 5), (6, 6), (7, 7), (8, 8), (8, 9), (8, 10), (9, 11), (9, 12), (10, 13), (10, 14), (4, 15)), ((9, 3), (9, 4), (8, 5), (8, 6)), ((5, 9), (5, 10), (6, 11), (6, 12), (7, 12)), ((11, 7), (11, 8), (12, 9))):
        for k, (x, y) in enumerate(path):
            put(vein, x, y, QUARTZ[2 + k % 2]); put(vein, x + 1, y, QUARTZ[1]); put(vein, x + 1, y + 1, QUARTZ[0])
    save('quartz_blade', vein)

    bark = grain(CHARRED[1:5], 514, (1, 2, 0, 1, 2, 1, 0, 1, 2, 3, 0, 1, 2, 0, 1, 2))
    veins = canvas()
    for path in (((2, 0), (2, 1), (2, 2), (3, 3), (3, 4), (3, 5), (2, 6), (2, 7)), ((10, 5), (10, 6), (11, 7), (11, 8), (11, 9), (10, 10), (10, 11), (10, 12), (11, 13)), ((6, 11), (6, 12), (5, 13), (5, 14), (5, 15)), ((14, 1), (14, 2), (13, 3))):
        for k, (x, y) in enumerate(path):
            c = MOLTEN[0 if k in (0, len(path) - 1) else 1 + (k % 3 == 1)]
            put(bark, x, y, c); put(veins, x, y, c); put(bark, x - 1, y, CHARRED[0])
    save('emberwood_log', bark); save('emberwood_log_glow', veins)
    rings = (1, 3, 2, 3, 2, 3, 1)
    burnt = [(x, y, c) for x, y, c in ((7, 7, MOLTEN[2]), (8, 7, MOLTEN[2]), (7, 8, MOLTEN[2]), (8, 8, MOLTEN[1]), (6, 6, MOLTEN[1]), (5, 5, MOLTEN[0]), (4, 5, CHARRED[2]), (3, 4, CHARRED[2]), (9, 6, MOLTEN[1]), (10, 6, MOLTEN[0]), (11, 5, CHARRED[2]), (12, 5, CHARRED[2]), (13, 4, CHARRED[1]), (9, 9, MOLTEN[1]), (9, 10, MOLTEN[0]), (10, 11, CHARRED[2]), (10, 12, CHARRED[2]), (11, 13, CHARRED[1]), (6, 9, MOLTEN[0]), (5, 10, CHARRED[2]), (4, 10, CHARRED[2]))]
    save('emberwood_log_top', ringed(EMBERIN, rings, (CHARRED[1], CHARRED[2], CHARRED[0], CHARRED[3]), marks=burnt))
    save('stripped_emberwood_log', grain(EMBERIN[1:5], 515, (1, 1, 2, 1, 0, 1, 2, 1, 1, 0, 1, 2, 1, 1, 0, 1)))
    save('stripped_emberwood_log_top', ringed(EMBERIN, rings, (EMBERIN[2], EMBERIN[1], EMBERIN[2], EMBERIN[3]), marks=burnt))
    board = boards(EMBERIN, 516, ((0, 4), (5, 7), (8, 12), (13, 15)), (12, 5, 2, 9), (2, 1, 2, 1))
    for x, y, t in ((11, 0, 2), (11, 1, 3), (11, 2, 2), (11, 3, 2), (13, 3, 2), (13, 2, 3), (1, 8, 3), (1, 9, 2), (1, 10, 2), (1, 11, 2), (3, 11, 2), (3, 10, 3), (4, 5, 3), (6, 6, 3), (10, 14, 3), (0, 11, 3), (4, 11, 3), (10, 3, 3), (14, 3, 3)): put(board, x, y, CHARRED[t])
    save('emberwood_planks', board)

    # the blood chest: iron plates, riveted; the top is a hand with its fingers spread round the hole the spike comes through
    side = polished(STEEL[1:], 517)
    for x in range(S): put(side, x, 9, STEEL[0]); put(side, x, 10, STEEL[4])
    for x in (2, 13):
        for y in (3, 13): put(side, x, y, STEEL[5]); put(side, x + 1, y + 1, STEEL[0])
    save('blood_chest_side', side)
    front = side.copy()
    for x, y in ((7, 4), (8, 4), (7, 5), (8, 5), (7, 6), (8, 6), (7, 7), (8, 7), (7, 8), (7, 9), (8, 10), (7, 11), (7, 12)): put(front, x, y, WRATH[1 + (x + y) % 2])
    save('blood_chest_front', front)
    top = polished(STEEL[1:], 518)
    palm = ['', '...#..#..#......', '...#..#..#..#...', '...#..#..#..#...', '...##.#.##..#...', '...##.#.##.##...', '...#########....', '.#..########....', '.##.########....', '..##########....', '..#########.....', '...########.....', '....######......', '....######......']
    for y, row in enumerate(palm):
        for x, ch in enumerate(row):
            if ch == '#': put(top, x + 1, y, STEEL[0 if (x + y) % 5 else 1])
    for x, y in ((8, 8), (8, 9), (7, 9), (9, 8), (9, 10), (10, 11), (6, 10), (8, 11), (5, 12)): put(top, x, y, WRATH[2 if x % 2 else 1])
    save('blood_chest_top', top)
    # ground to a point: bright on one side, dark on the other, and wet for the upper half
    spike = canvas()
    for y in range(S):
        for x in range(S): put(spike, x, y, STEEL[5 if x == 7 else 4 if x < 7 else 2 if x > 8 else 3])
        for x in range(S):
            if y < 3 + (x * 5 + x // 3) % 4: put(spike, x, y, WRATH[3 if x == 7 else 2 if x < 9 else 1])
    save('blood_spike', spike)


# ---- Netzach: a garden's greens with all the life gone out of them. Working textures; the Visual side draws the last ones ----

TRAV = ramp('5d6557', '727a69', '838b79', '929a87', 'a5ac98', 'bcc2ae')
TRAVF = ramp('6a7262', '7b8371', '868e7b', '909884', '9ca490', 'b2b8a4')
DRYMOSS = ramp('4b5138', '5a6143', '69704d', '788059', '8b9269', 'a3a87f')
SOILN = ramp('26261f', '333329', '403f33', '4d4b3d', '5c594a')
HEDGE = ramp('1d2318', '2a3222', '38422d', '48533a', '5c684a', '7c8763')
THORNY = ramp('2c2a20', '47432f', '665f44', '8b8362')
LAUREL = ramp('3a3f35', '4a5044', '5b6154', '6b7263', '7e8575')
LAURELIN = ramp('5c6353', '767d69', '8a917b', '9da38c', 'b1b69f')
POMSKIN = ramp('5a1016', '8a1c22', 'b32c2c', 'd2503f', 'ef8a66')


def netzach():
    rock = runs(TRAVF[1:5], 701, (14, 38, 34, 14), (3, 4, 5, 6, 7), thick=8)
    # travertine is full of small holes, in lines
    for y in (3, 9, 13):
        rnd = random.Random(700 + y)
        for x in range(0, 16, 3):
            if rnd.random() < 0.7: put(rock, x + rnd.randrange(2), y + rnd.randrange(2), TRAV[0])
    save('travertine', rock)
    save('polished_travertine', pitted(TRAV[:5], 702))
    save('travertine_bricks', laid(TRAV[:5], 703, net, lift=(0,), worn=0.35))
    # A victor's wreath, not quite closed at the top.
    leaf = laid(TRAV[:5], 704, lambda x, y: (x // 16, y // 16), lift=(0,), soft=True)
    stamp(leaf, 1, 1, ('.............', '...ld...dl...', '..lkd...dkl..', '.lkd.....dkl.', '.kd.l...l.dk.', '.d.lk...kl.d.', 'l.lkd...dkl.l', 'kl.d..l..d.lk', '.kl.lk.kl.lk.', '..d.kd.dk.d..', '...lk.d.kl...', '....kkdkk....', '......d......'),
          {'l': TRAV[5], 'k': TRAV[1], 'd': TRAV[0]})
    save('chiseled_travertine', leaf)
    for name, tones, seed in (('travertine_copper_ore', ramp('2f6a58', '4f9a7e', 'c0703e', 'f0a068'), 706), ('travertine_emerald_ore', ramp('0c5a2c', '149c48', '2fdc72', 'b4ffd2'), 707)):
        ore = rock.copy()
        for x, y in ((3, 4), (11, 3), (6, 10), (13, 12)):
            for dx, dy, t in ((0, 0, 2), (1, 0, 1), (0, 1, 1), (-1, 0, 2), (0, -1, 3), (1, 1, 0), (-1, 1, 0)): put(ore, x + dx, y + dy, tones[t])
        save(name, ore)
    moss = runs(DRYMOSS[:4], 710, (18, 34, 32, 16), (1, 1, 2, 2), thick=10)
    for x, y in scatter(711, 12, 3): put(moss, x, y, DRYMOSS[4]); put(moss, x, y + 1, DRYMOSS[0])
    for x, y in scatter(712, 4, 5): put(moss, x, y, DRYMOSS[5])
    save('dry_moss', moss)
    soil = runs(SOILN[:4], 713, (22, 38, 28, 12), (1, 2, 3, 3), thick=8)
    for x, y in scatter(714, 6, 4.2): put(soil, x, y, SOILN[4])
    save('withered_soil', soil)
    # clipped once; now more thorn than leaf
    hedge, rnd = canvas(), random.Random(715)
    for x, y in scatter(715, 62, 1.5):  # leaves in threes, the upper ones lighter
        t = rnd.choices((1, 2, 3), (34, 40, 26))[0]
        for dx, dy, d in ((0, 0, 0), (1, 0, 0), (0, 1, -1), (-1, 1, -1), (1, -1, 1)): put(hedge, x + dx, y + dy, HEDGE[t + d])
    canes = ((0, 11, 'eererrerrerrrcrr'), (3, 2, 'dcdcddcdzdd'), (13, 15, 'uuquuquuue'))
    for x, y, moves in canes:
        for k, m in enumerate(moves):
            put(hedge, x, y, THORNY[1 if k % 3 else 2])
            if k % 4 == 1: put(hedge, x + 1, y - 1, THORNY[3])
            x += {'e': 1, 'r': 1, 'c': 1, 'q': -1, 'z': -1}.get(m, 0); y += {'e': -1, 'q': -1, 'u': -1, 'd': 1, 'c': 1, 'z': 1}.get(m, 0)
    save('bramble_hedge', hedge)
    # stems that cross and hold each other up, with what leaves they kept
    vine = canvas()
    for x0, swing, turn, tone in ((4, 2.2, 0, 1), (10, 2.4, 3, 2), (7, 1.4, 8, 1)):
        for y in range(S):
            x = round(x0 + swing * math.sin((y + turn) * math.pi / 8))
            put(vine, x, y, THORNY[tone]); put(vine, round(x0 + swing * math.sin((y + 1 + turn) * math.pi / 8)), y, THORNY[tone])
            if (y + turn) % 5 == 0:
                way = 1 if (y // 5 + x0) % 2 else -1
                for dx, dy, t in ((1, 0, 3), (2, 0, 4), (2, 1, 3), (3, 1, 2)): put(vine, x + way * dx, y + dy, HEDGE[t])
    save('dead_vine', vine)
    briar = canvas()
    for x, y, moves in ((3, 15, 'uuueuueerrrrcrcdcdd'), (12, 15, 'uuquuquuqqlqlllzlz'), (7, 15, 'uueuuuuueuu'), (9, 15, 'uuquuquq')):
        for k, m in enumerate(moves + ' '):
            if 0 <= x < S and 0 <= y < S:
                put(briar, x, y, THORNY[1 if k < 5 else 2])
                if k % 3 == 2 and y and 0 < x < 15 and not briar.getpixel((x + (1 if k % 2 else -1), y - 1))[3]: put(briar, x + (1 if k % 2 else -1), y - 1, THORNY[3])
            x += {'e': 1, 'r': 1, 'c': 1, 'q': -1, 'z': -1, 'l': -1}.get(m, 0); y += {'e': -1, 'q': -1, 'u': -1, 'd': 1, 'c': 1, 'z': 1}.get(m, 0)
    for x, y in ((8, 8), (3, 7), (13, 9)):
        for dx, dy, t in ((0, 0, 3), (1, 0, 4), (0, 1, 2)): put(briar, x + dx, y + dy, HEDGE[t])
    save('briar', briar)
    rose = canvas()
    for x, moves in ((8, 'uuluuruuu'), (8, 'uurruu'), (8, 'ulluu')): blade(rose, x, moves, (HEDGE[2], HEDGE[3]))
    for cx, cy in ((8, 5), (10, 9), (5, 10)):
        for dx, dy, t in ((0, 0, 0), (1, 0, 1), (-1, 0, 1), (0, -1, 2), (0, 1, 0), (1, -1, 1)): put(rose, cx + dx, cy + dy, ramp('3a2422', '5a3a34', '7b584c')[t])
    save('dead_rose', rose)
    # the Mire: black mud with a wet skin on it, and a trunk that's all thorn
    MUD = ramp('17140f', '221d16', '2e271d', '3b3225', '4d4433')
    mud = runs(MUD[:4], 741, (22, 40, 28, 10), (3, 4, 5, 7), thick=12)
    # a wet skin that has wrinkled, and here and there the light on it
    for x, y, n in ((2, 3, 5), (10, 6, 4), (5, 10, 6), (13, 13, 5)):
        for d in range(n):
            put(mud, x + d, y + (1 if 0 < d < n - 1 else 0), MUD[0]); put(mud, x + d, y - 1 + (1 if 0 < d < n - 1 else 0), MUD[4 if 1 <= d <= 2 else 3])
    save('mire_mud', mud)
    WOODY = ramp('1b1712', '29231a', '3a3224', '4c4330', '665b42')
    trunk = grain(WOODY, 743, (0, 1, 2, 3, 1, 0, 2, 2, 3, 1, 0, 1, 3, 2, 1, 2))
    for x, y in scatter(744, 5, 5):
        put(trunk, x, y, WOODY[4]); put(trunk, x + 1, y, WOODY[3]); put(trunk, x, y + 1, WOODY[3]); put(trunk, x + 1, y + 1, WOODY[0]); put(trunk, x - 1, y - 1, ramp('8d8262')[0])
    save('thornwood', trunk)
    top = lay(WOODY[1:4], field(745, ((4, 4, 1.0),)), (30, 45, 25))
    for y in range(S):
        for x in range(S):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 7: put(top, x, y, WOODY[0 if (x + y) % 3 else 2])
            elif int(d) in (2, 5): put(top, x, y, WOODY[0 if (x * 3 + y) % 5 else 1])
    save('thornwood_top', top)
    COPPERY = ramp('1c3a33', '2c574b', '3f7a68', '5aa189', '86c9ac')
    def scales(colours, wide, high, seed):
        """Overlapping plates, each lit along its upper edge."""
        rnd, im = random.Random(seed), canvas()
        lift = {}
        for y in range(S):
            for x in range(S):
                k = y // high
                a = (x + k % 2 * (wide // 2)) % S
                i, across, down = a // wide, a % wide - (wide - 1) / 2, y % high
                low = high - 1 - abs(across) * 0.9  # the plate hangs to a point
                if down > low: i, k, down = ('under', i), k, 0
                tone = lift.setdefault((k, i), rnd.choice((0, 0, 1)))
                put(im, x, y, colours[max(0, min(4, (3 if down < 1 else 2 if down < high - 2 else 1) + tone - (abs(across) > wide / 2 - 1) - (2 if isinstance(i, tuple) else 0)))])
        return im
    save('hydras_head', scales(COPPERY, 4, 4, 746))
    throat = canvas()
    for y in range(S):
        for x in range(S): put(throat, x, y, ramp('2a0d10', '45161a', '662327', '8a3b38')[(3, 2, 2, 1, 0)[(y + abs(x - 8) // 3) % 5]])
    save('hydras_head_mouth', throat)
    # stone more than wood: grey, split, long dead
    bark = grain(LAUREL, 720, (1, 2, 3, 2, 0, 2, 3, 3, 1, 2, 3, 1, 0, 2, 3, 2))
    check(bark, LAUREL, 4, 2, 6, LAUREL[4]); check(bark, LAUREL, 12, 9, 5, LAUREL[4])
    for x, y in ((2, 6), (9, 12), (14, 3)): put(bark, x, y, HEDGE[4]); put(bark, x + 1, y, HEDGE[3])
    save('laurelwood_log', bark)
    rings = (1, 3, 2, 3, 2, 3, 1)
    save('laurelwood_log_top', ringed(LAURELIN, rings, (LAUREL[1], LAUREL[2], LAUREL[0], LAUREL[3]), (2, -2)))
    save('stripped_laurelwood_log', grain(LAURELIN[1:5], 721, (1, 1, 2, 1, 0, 1, 2, 1, 1, 0, 1, 2, 1, 1, 0, 1)))
    save('stripped_laurelwood_log_top', ringed(LAURELIN, rings, (LAURELIN[2], LAURELIN[1], LAURELIN[2], LAURELIN[3]), (2, -2)))
    board = boards(LAURELIN, 722, ((0, 7), (8, 15)), (13, 5), (2, 1))
    for x, y in ((3, 3), (4, 3), (5, 4), (4, 4), (10, 11), (11, 11), (11, 12), (10, 12)): put(board, x, y, LAURELIN[0])  # knots, and the grain that runs round them
    for x, y in ((2, 2), (3, 2), (4, 2), (5, 2), (6, 3), (6, 4), (2, 5), (3, 5), (4, 5), (5, 5), (9, 10), (10, 10), (11, 10), (12, 11), (12, 12), (9, 13), (10, 13), (11, 13)): put(board, x, y, LAURELIN[1])
    save('laurelwood_planks', board)
    # round and tight: lit from the upper left, darker underneath, and freckled
    skin = canvas()
    for y in range(S):
        for x in range(S):
            d = math.hypot(x - 3.5, y - 3.5)
            put(skin, x, y, POMSKIN[4 if d < 1 else 3 if d < 2.4 else 2 if d < 4.2 else 1])
    for x, y in ((6, 3), (3, 6), (6, 6), (12, 10), (9, 13)): put(skin, x, y, POMSKIN[0])
    for x in range(10, 13): put(skin, x, 10, POMSKIN[3 if x != 11 else 1]); put(skin, x, 11, POMSKIN[1])
    for y in range(3): put(skin, 14, y, THORNY[1])
    save('pomegranate_skin', skin)


VIOLET = ramp('2b2342', '392f55', '463a66', '534677', '64568a', '8374ab')
# Dressed slabs are paler and greyer than the bricks, so that a line of one shows in a field of the other.
VIOLP = ramp('463d63', '5a5179', '645b84', '6d648e', '857caa')
VIOLB = ramp('2a2240', '3b3157', '473c67', '534775', '6c5f92')
SEAS = {(6, 4), (7, 4), (6, 5), (9, 7), (10, 7), (10, 8), (5, 8), (5, 9), (6, 9), (8, 11), (9, 11)}
VIOLF = ramp('3f3560', '473c69', '4f4372', '574a7b', '615385', '6f6195')
SILT = ramp('4d4568', '5b5277', '6a6086', '797096', '8e85a9')
MOONW = ramp('a4aec6', 'bcc5d9', 'cdd5e5', 'dbe1ee', 'e8edf6', 'f7faff')
MOONF = ramp('c3cbde', 'ced5e5', 'd6dceb', 'dfe4f0', 'e8ecf5', 'f1f4fa')
MOONLINE = ramp('5d6fa8', '86a0e0', 'b9d0ff', 'ffffff')
DARKS = ramp('07060d', '0c0a16', '120f20', '1a162c', '272142')
SALT = ramp('c9c6d6', 'd7d5e2', 'e3e1ec', 'edecf4', 'f8f8fc')
HORN = ramp('3f2614', '5d3b1f', '7d5530', 'a07547', 'c49a68')
TUSK = ramp('b3a88f', 'cdc3aa', 'e0d8c2', 'efe9d8', 'fbf8ee')
LIME = ramp('c8c6cf', 'd8d6de', 'e4e3e9', 'eeedf2', 'f8f7fa')
WHEATM = ramp('6d7596', '98a2c2', 'c6cee4', 'eef2fc')
CRABS = ramp('3a2b2f', '5e4448', '87646a', 'b28d92', 'd8bcbf')


def moon_disc(im, cx, cy, r, phase, bright, dim, bulge=math.cos(math.pi / 4)):
    """The Moon as it stands in a phase, 0 full to 7, the way the game draws it: lit from the left as it wanes."""
    for y in range(S):
        for x in range(S):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            if math.hypot(dx, dy) > r: continue
            edge = math.sqrt(max(0, r * r - dy * dy)) * (0, bulge, 0, -bulge)[phase % 4] * (1 if phase < 4 else -1)
            lit = True if phase == 0 else False if phase == 4 else -dx > -edge if phase < 4 else dx > -edge
            put(im, x, y, bright if lit else dim)


def yesod():
    rock = runs(VIOLF[1:5], 801, (16, 36, 34, 14), (3, 4, 5, 6), thick=8)
    for x, y in scatter(802, 6, 4.4): put(rock, x, y, VIOLF[5]); put(rock, x + 1, y + 1, VIOLF[0])
    save('violet_rock', rock)
    slab = dressed(VIOLP, 803)
    save('polished_violet_rock', slab)
    save('violet_bricks', laid(VIOLB, 804, bond(16, 4, 4), worn=0.2))
    # The Moon let into a slab, in each of its phases: a cut round it, the seas on it, and the edge of the dark part still to be seen.
    for phase in range(8):
        mark, lit = slab.copy(), canvas()
        for y in range(S):
            for x in range(S):
                d, high = math.hypot(x - 7.5, y - 7.5), (x + y - 15) / 8
                if 5.4 < d <= 6.4: put(mark, x, y, VIOLB[0] if high < 0.35 else VIOLP[4])
                elif d <= 5.4: put(mark, x, y, VIOLB[1] if d > 4.6 else VIOLB[0])
        moon_disc(lit, 8, 8, 5.4, phase, MOONW[4], (0, 0, 0, 0), 0.36)
        for y in range(S):
            for x in range(S):
                if not lit.getpixel((x, y))[3]: continue
                d = math.hypot(x - 7.5, y - 7.5)
                put(lit, x, y, MOONW[1] if (x, y) in SEAS else MOONW[4] if d < 4.6 and x + y < 13 else MOONW[2] if d > 4.6 and x + y > 15 else MOONW[3])
        mark.alpha_composite(lit)
        save(f'crescent_violet_rock_{phase}', mark)
        if phase != 4: save(f'crescent_violet_rock_{phase}_glow', lit)
    save('violet_silt', runs(SILT[:4], 806, (18, 36, 32, 14), (1, 2, 2, 3), thick=8))
    pan = runs(SALT[1:], 807, (18, 34, 32, 16), (2, 3, 4), thick=8)
    for x, y in scatter(808, 9, 3.6): put(pan, x, y, SALT[0]); put(pan, x + 1, y, SALT[1])
    save('moon_salt', pan)
    # Moonstone: smooth and cool. Its cracks only show when it is about to go.
    stone = runs(MOONF[1:5], 810, (16, 34, 34, 16), (3, 4, 5, 6, 7), thick=9)
    for x, y in scatter(811, 5, 4.6): put(stone, x, y, MOONF[0]); put(stone, x + 1, y, MOONF[1])
    save('moonstone', stone)
    going = stone.copy()
    for x, y, moves in ((2, 0, 'ddrddrrdrddrdrddrr'), (9, 6, 'rrurruurr'), (6, 9, 'lddlldldd')):
        for m in moves:
            put(going, x, y, MOONLINE[0]); put(going, x + 1, y, MOONLINE[1])
            x, y = x + {'r': 1, 'l': -1}.get(m, 0), y + {'d': 1, 'u': -1}.get(m, 0)
    save('moonstone_going', going)
    glow, base = canvas(), going.load()
    for y in range(S):
        for x in range(S):
            if base[x, y] in (MOONLINE[0], MOONLINE[1]): put(glow, x, y, MOONLINE[1 if base[x, y] == MOONLINE[0] else 2])
    save('moonstone_going_glow', glow)
    # What's left when it has gone: a few flecks of the light it had.
    for name, n, seed in (('moonstone_gone', 5, 812), ('moonstone_coming', 26, 813)):
        ghost = canvas()
        for x, y in scatter(seed, n, 1.6 if n > 9 else 4): put(ghost, x, y, MOONW[2])
        save(name, ghost)
    dew = canvas()
    for x, y in ((3, 4), (11, 3), (7, 8), (13, 11), (4, 12), (9, 13)):
        put(dew, x, y, (232, 246, 255, 255)); put(dew, x + 1, y, (170, 208, 246, 255)); put(dew, x, y + 1, (150, 190, 236, 255)); put(dew, x + 1, y + 1, (108, 148, 204, 255))
    save('moondew_beads', dew)
    for name, tones, seed in (('moonstone_lapis_ore', ramp('1a2c86', '2c4cc0', '5078ec', '9cb8ff'), 815), ('moonstone_diamond_ore', ramp('14838c', '2cc0c4', '78ecec', 'dcffff'), 816)):
        ore = stone.copy()
        for x, y in ((3, 4), (11, 3), (6, 10), (13, 12)):
            for dx, dy, t in ((0, 0, 2), (1, 0, 1), (0, 1, 1), (-1, 0, 2), (0, -1, 3), (1, 1, 0), (-1, 1, 0)): put(ore, x + dx, y + dy, tones[t])
        save(name, ore)
    # Shadowstone: black on black, and only the dust that has come down on it to say it's there.
    dark = runs(DARKS[:4], 820, (30, 36, 24, 10), (3, 4, 5, 6), thick=8)
    save('shadowstone_going', dark.copy())
    for x, y in scatter(821, 4, 5): put(dark, x, y, (122, 118, 190, 255))
    save('shadowstone', dark)
    top = dark.copy()
    # moondust lies thick on it, and only a few thin streaks of the dark show through where the wind has been
    top = runs(MOONF[:3], 822, (34, 46, 20), (4, 5, 6, 7), thick=6)
    for x, y, n in ((2, 2, 5), (10, 5, 4), (5, 9, 6), (13, 12, 5), (1, 13, 3)):
        for d in range(n): put(top, x + d, y, DARKS[1] if 0 < d < n - 1 else SILT[1])
        for d in range(1, n - 2): put(top, x + d + 1, y + 1, SILT[1])
    save('shadowstone_top', top)
    for name, n, seed in (('shadowstone_gone', 3, 824), ('shadowstone_coming', 16, 825)):
        ghost = canvas()
        for x, y in scatter(seed, n, 2 if n > 9 else 5): put(ghost, x, y, DARKS[4])
        save(name, ghost)
    # The two gates true and false dreams come through.
    save('horn', grain(HORN, 830, (1, 2, 3, 2, 1, 2, 3, 4, 3, 2, 1, 2, 3, 2, 1, 0)))
    save('horn_top', ringed(HORN, (2, 3, 2, 1, 2, 3, 1), (HORN[1], HORN[2], HORN[0], HORN[3])))
    save('ivory', grain(TUSK, 831, (3, 3, 4, 3, 2, 3, 4, 4, 3, 3, 2, 3, 4, 3, 3, 1)))
    save('ivory_top', ringed(TUSK, (3, 2, 3, 4, 3, 2, 3), (TUSK[1], TUSK[2], TUSK[0], TUSK[3])))
    save('whitewash', runs(LIME[1:5], 832, (8, 28, 44, 20), (4, 5, 6, 7), thick=6))
    wheat = canvas()
    for x, moves in ((2, 'uuuuuuuuruu'), (5, 'uuuuuluuuuuu'), (8, 'uuuuuuuuuuu'), (11, 'uuuuuruuuuu'), (14, 'uuuuuuuluu')):
        blade(wheat, x, moves, WHEATM[0:2])
    for x, y in ((3, 3), (5, 5), (8, 2), (12, 4), (14, 6)):  # full ears, the grains in pairs, a beard on each
        for d in range(5):
            put(wheat, x, y + d, WHEATM[2]); put(wheat, x + (1 if d % 2 else -1), y + d, WHEATM[3 if d < 3 else 1])
        put(wheat, x, y - 1, WHEATM[3]); put(wheat, x + 1, y - 2, WHEATM[1])
    save('moon_wheat', wheat)
    for phase in range(8):
        dial = slab.copy()
        for k in range(8):
            a = k * math.pi / 4 - math.pi / 2
            put(dial, int(8 + math.cos(a) * 7), int(8 + math.sin(a) * 7), MOONLINE[3] if k == phase else VIOLET[0])
        moon_disc(dial, 8, 8, 5, phase, MOONW[4], VIOLET[0])
        if phase < 3 or phase > 5:
            for x, y in ((7, 6), (9, 9), (6, 9)):
                if dial.getpixel((x, y)) == MOONW[4]: put(dial, x, y, MOONW[1])
        save(f'moon_dial_{phase}', dial)
    shell = runs(VIOLF[1:5], 840, (16, 36, 34, 14), (3, 4, 5, 6), thick=8)
    # it passes for a stone, but for one long turn of a shell, two eyes in the dark of it, and the claws folded under
    for k in range(44):
        a = k * 0.21
        r = 1.2 + k * 0.125
        put(shell, round(7.5 + math.cos(a) * r), round(5.5 + math.sin(a) * r * 0.8), VIOLF[0]); nudge(shell, VIOLF, round(7.5 + math.cos(a) * r), round(6.5 + math.sin(a) * r * 0.8), 1)
    for x in range(2, 14): put(shell, x, 12, DARKS[0]); put(shell, x, 13, DARKS[1])
    for x in (5, 10): put(shell, x, 12, CRABS[3]); put(shell, x, 13, CRABS[1])
    for x in range(1, 15): put(shell, x, 14, CRABS[(2, 3, 2, 1)[x % 4]]); put(shell, x, 15, CRABS[0])
    save('hermit_crab_shell', shell)
    # a quilt, stitched in lozenges with a star at each crossing, on a horn frame
    QUILT = ramp('7f7ba8', '9a97c0', 'aeabd0', 'c3c1e0', 'e4e3f6')
    cloth = canvas()
    for y in range(S):
        for x in range(S):
            a, b = (x + y) % 8, (x - y) % 8
            put(cloth, x, y, QUILT[0 if a == 0 or b == 0 else 3 if a == 1 or b == 7 else 1 if a == 7 else 2])
            if a == 0 and b == 0: put(cloth, x, y, QUILT[4])
    for x in range(S): put(cloth, x, 8, QUILT[3]); put(cloth, x, 9, QUILT[1]); put(cloth, x, 10, HORN[3]); put(cloth, x, 11, HORN[1])
    save('dream_cot', cloth)


def effects(folder):
    """The two things Gevurah does to whoever is in it, as they show beside the inventory (18x18)."""
    def icon(name, rows, key):
        im = Image.new('RGBA', (18, 18), CLEAR)
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in key: im.putpixel((x, y), key[ch])
        im.save(folder / f'{name}.png')
    # A lantern's flash, and everything ringing.
    icon('lit', ['........yy........', '...y....yy....y...', '....y........y....', '.....y.oooo.y.....', '......ohhhho......', '.....ohhwwhho.....', '.y..ohhwwwwhho..y.', '..y.ohwwwwwwho.y..', 'yy..ohwwwwwwho..yy', 'yy..ohwwwwwwho..yy', '..y.ohhwwwwhho.y..',
                 '.y...ohhwwhho...y.', '......ohhhho......', '.....y.oooo.y.....', '....y........y....', '...y....yy....y...', '........yy........'],
         {'y': (255, 200, 92, 255), 'o': (176, 104, 24, 255), 'h': (255, 214, 110, 255), 'w': (255, 250, 226, 255)})
    # A chest with the breath knocked out of it.
    icon('sapped', ['', '......oooooo......', '....oogggggo......', '...oggllggggoo....', '..ogglgggggggo....', '..ogglggggggggo...', '..oggggggggdggo...', '..ogggggggddggo...', '...ogdggddddgo....', '...ogdoodoogdo....', '...ogo.ogo.ogo....', '....o..ogo.ogo....', '.......ogo..o.....', '...o...ogo........', '..ogo...o....o....', '..ogo.......ogo...', '...o.........o....', ''],
         {'o': (24, 30, 14, 255), 'g': (104, 128, 48, 255), 'l': (182, 200, 104, 255), 'd': (66, 84, 32, 255)})
    icon('winded', ['', '........oo........', '........oo........', '...oo...oo...oo...', '..obbo..oo..obbo..', '.obllbo.oo.obllbo.', '.obllbo.oo.obllbo.', 'obllbbbooooobbllbo'[:18], 'obllbbo.oo.obbllbo', 'obllbbo....obbllbo', 'oblbbbo....obbblbo', 'obbbbbo....obbbbbo', 'obbddo......oddbbo', '.oddo........oddo.', '..oo..........oo..', '....w...w...w.....', '...w...w...w......'],
         {'o': (38, 46, 62, 255), 'b': (116, 140, 170, 255), 'l': (188, 210, 230, 255), 'd': (78, 96, 124, 255), 'w': (226, 238, 248, 255)})
    icon('open_wounds', ['', '', '...oooo...oooo....', '..orrrro.orrrro...', '.orhhrrrorrrrrro..', '.orhrrrrkrrrrrro..', '.orrrrrkkrrrrrro..', '.orrrrkbkkrrrrro..', '.orrrkbbkrrrrrro..', '..orrrkbbkrrrro...', '...orrrkbbkrro....', '....orrkkbkro.....',
                         '.....orrkkro......', '......orkro.......', '.......obo........', '........b.........', '........b.........'],
         {'o': (52, 10, 12, 255), 'r': (176, 34, 34, 255), 'h': (240, 132, 118, 255), 'k': (28, 6, 8, 255), 'b': (232, 74, 52, 255)})
    icon('wrath', ['', '.........y........', '........yy........', '.......yoy........', '...y...yooy...y...', '...yy.yooooy.yy...', '...yoyooooooyoy...', '...yooorrrroooy...', '...yoorrrrrrooy...', '..yoorrkrrkrrooy..', '..yorrrkkkkrrroy..', '..yorrrrkkrrrroy..',
                   '..yorrrkkkkrrroy..', '...yorrkrrkrroy...', '...yoorrrrrrooy...', '....yyoorrooyy....', '......yyyyyy......'],
         {'y': (255, 200, 96, 255), 'o': (242, 122, 34, 255), 'r': (176, 40, 16, 255), 'k': (40, 8, 6, 255)})


def items(folder):
    """The two of Chesed's things that are only ever held."""
    shard = pick(['............d...', '...........dbd..', '..........dcbd..', '.........dcbbd..', '........dcbbd...', '......ddccbad...', '.....dcccbbd....', '.....dccbbad....', '......dbbad.....', '.....dcbbd......', '....dcbbad......', '...dcbbad.......', '...dbbad........', '..dbbad.........', '..dbad..........', '...dd...........'],
                 {'a': AMBER[1], 'b': AMBER[2], 'c': AMBER[4], 'd': AMBER[0]})
    shard.save(folder / 'chashmal_shard.png')
    bread = pick(['', '', '', '....hhhhhh......', '..hhwwwwwwhh....', '.hwwwwwwwwwwh...', '.hwwswwwwswwwh..', 'hwwwwwwwwwwwwsh.', 'hwwwwwswwwwwssh.', 'hwwwwwwwwswwssh.', '.hwwswwwwwwsssh.', '.dhwwwwwwwssshd.', '..dhhssssshhhd..', '....dddddddd....'],
                 {'h': (214, 203, 176, 255), 'w': (253, 250, 240, 255), 's': (233, 226, 206, 255), 'd': (160, 148, 122, 255)})
    bread.save(folder / 'manna.png')
    fruit = pick(['', '........o.o.....', '.......oroo.....', '......oorro.....', '.....orrrrroo...', '....orhrrrrrro..', '...orhhrrrrrrdo.', '...orhrrrccrrdo.', '...orrrrcswcrdo.', '...orrrcswscrdo.', '...odrrrcscrddo.', '....odrrrcrddo..', '.....oddddddo...', '......oooooo....'],
                 {'o': (64, 12, 18, 255), 'r': (178, 44, 44, 255), 'h': (238, 138, 106, 255), 'd': (128, 26, 32, 255), 'c': (232, 206, 164, 255), 's': (214, 20, 52, 255), 'w': (255, 128, 140, 255)})
    fruit.save(folder / 'pomegranate.png')
    nugget = pick(['', '', '', '......dddd......', '....ddhhbbd.....', '...dhhbbbabd....', '...dhbbabbbad...', '..dbbbhbbabad...', '..dbabbbbaacd...', '...dbbabaaccd...', '....dbaaaccd....', '.....dddddd.....'],
                  {'h': (252, 246, 190, 255), 'b': (214, 190, 86, 255), 'a': (166, 142, 56, 255), 'c': (122, 104, 44, 255), 'd': (78, 66, 32, 255)})
    nugget.save(folder / 'fools_gold.png')
    # The way down from one crypt: a long key with a sun for a bow and a scrap of red cord on it.
    key = pick(['..oooo..........', '.ohhhbo.........', 'ohboobbo........', 'ohoccobo........', 'obocrobo........', 'obboobbo........', '.obbbboro.......', '..ooooboro......', '......obbo......', '.......obbo.....', '........obboo...', '.........obbbo..', '........ohobbo..', '.......ohbobobo.', '........oo.o.oo.'],
               {'o': (84, 46, 12, 255), 'h': (255, 240, 176, 255), 'b': (232, 170, 58, 255), 'c': (255, 226, 130, 255), 'r': (168, 38, 34, 255)})
    key.save(folder / 'crypt_key.png')


if __name__ == '__main__':
    binah(); daat(); chesed(); gevurah(); tiferet(); netzach(); yesod()
    if len(sys.argv) < 2:
        items(OUT.parent.parent / 'item/abyss')
        effects(OUT.parent.parent / 'mob_effect')
    # These are drawn by draw_floor_stone.py.
    for name in ('polished_crownstone', 'crownstone_bricks', 'crownwood_planks', 'polished_sagestone', 'starwood_planks', 'polished_nightstone', 'nightstone_bricks',
                 'cracked_nightstone_bricks', 'nightstone_pillar', 'nightstone_pillar_top', 'ebonwood_planks', 'marahstone_bricks', 'dark_marahstone', 'polished_mercystone',
                 'mercystone_bricks', 'mossy_mercystone_bricks', 'mercywood_planks', 'polished_wrathstone', 'polished_bethel_stone', 'bethel_bricks', 'bethel_pillar',
                 'bethel_pillar_top', 'heartwood_planks', 'polished_travertine', 'travertine_bricks', 'laurelwood_planks'): del ART[name]
    # These four are the throne's now: draw_palace_blocks.py draws them.
    for name in ('palace_marble', 'polished_palace_marble', 'palace_marble_pillar', 'palace_marble_pillar_top'): del ART[name]
    for name, im in ART.items(): im.save(OUT / f'{name}.png')
    print(f'{len(ART)} textures in {OUT}')
