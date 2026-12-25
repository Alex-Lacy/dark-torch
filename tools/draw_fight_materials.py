"""What the bosses' own things are made of: beaten gold, forged iron, linen, old oak, live coals and the rest, each one tile of sixteen, and the
flowers the Great Boar bleeds. Rig.java's MADE_OF says which stands for what. Run from the repository root."""
import json
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/block/fight')
N = 16
hexes = lambda s: [tuple(bytes.fromhex(h)) for h in s.split()]


def pick(ramp, t):
    return ramp[max(0, min(len(ramp) - 1, round(t)))]


class Tile:
    """Randomness that goes on over the edge of the tile."""

    def __init__(self, name):
        self.r, self.name = random.Random(name), name

    def soft(self, x, y, sx, sy, k=0):
        """From -1 to 1, changing over so many pixels each way. Both have to go into sixteen."""
        nx, ny = N // sx, N // sy
        at = lambda i, j: random.Random(f'{self.name}{k},{i % nx},{j % ny}').random() * 2 - 1
        fx, fy = x / sx, y / sy
        i, j = math.floor(fx), math.floor(fy)
        u, v = (t * t * (3 - 2 * t) for t in (fx - i, fy - j))
        return (at(i, j) * (1 - u) + at(i + 1, j) * u) * (1 - v) + (at(i, j + 1) * (1 - u) + at(i + 1, j + 1) * u) * v

    def cells(self, n, k=0):
        """For each pixel: how far to the nearest of n points, how much further to the next one, and which way the nearest is."""
        r = random.Random(f'{self.name}c{k}')
        pts = []
        while len(pts) < n:
            p = (r.random() * N, r.random() * N)
            if all(min(abs(p[0] - q[0]), N - abs(p[0] - q[0])) ** 2 + min(abs(p[1] - q[1]), N - abs(p[1] - q[1])) ** 2 > N * N / n * .45 for q in pts): pts.append(p)
        wrap = lambda d: (d + N / 2) % N - N / 2
        out = {}
        for y in range(N):
            for x in range(N):
                ds = sorted((math.hypot(wrap(x + .5 - a), wrap(y + .5 - b)), wrap(x + .5 - a), wrap(y + .5 - b), i) for i, (a, b) in enumerate(pts))
                out[x, y] = (ds[0][0], ds[1][0] - ds[0][0], ds[0][1], ds[0][2], ds[0][3])
        return out


def save(name, at):
    im = Image.new('RGBA', (N, N))
    for y in range(N):
        for x in range(N):
            c = at(x, y)
            if c: im.putpixel((x, y), (*c, 255))
    im.save(OUT / f'{name}.png')


def beaten(name, ramp, dents=11, mid=None, stain=None, much=.5):
    """Metal with the hammer's marks in it: each is a shallow dish, lit on its far side."""
    t, m = Tile(name), len(ramp) * .55 if mid is None else mid
    c = t.cells(dents)
    def at(x, y):
        d, edge, dx, dy, i = c[x, y]
        v = m + (dx + dy) * .27 - (1 if edge < .9 else 0) + .5 * t.soft(x, y, 8, 8) + t.r.uniform(-.25, .25)
        if d < 1.1: v += .3
        if stain and t.soft(x, y, 4, 4, 1) + .4 * t.soft(x, y, 2, 2, 2) > much: return pick(stain, len(stain) * .5 + (dx + dy) * .2 + t.r.uniform(-.5, .5))
        return pick(ramp, v)
    save(name, at)


def plated(name, ramp):
    """Sheets of it, riveted."""
    t = Tile(name)
    def at(x, y):
        u, v = (x + (8 if y >= 8 else 0)) % 16, y % 8
        a = 3 + .8 * t.soft(x, y, 8, 4) + t.r.uniform(-.3, .3) + (1.2 if v == 0 or u == 0 else 0) - (1.6 if v == 7 or u == 15 else 0)
        if (u in (2, 13)) and v in (2, 5): a = 5.4 if v == 2 or u == 2 else 4.4
        if (u in (3, 14)) and v in (3, 6): a -= 1.2
        return pick(ramp, a)
    save(name, at)


def woven(name, ramp, mid=None):
    """A twill, in soft folds."""
    t, m = Tile(name), len(ramp) * .58 if mid is None else mid
    def at(x, y):
        fold = 1.1 * math.sin(math.tau * (x / 16 + .07 * math.sin(math.tau * y / 16))) + .55 * math.sin(math.tau * (x / 8 + .3))
        return pick(ramp, m + fold + (.45 if (x + y) % 4 < 2 else -.35) + .5 * t.soft(x, y, 4, 8) + t.r.uniform(-.2, .2))
    save(name, at)


def boards(name, ramp, nails=True):
    t = Tile(name)
    def at(x, y):
        b, v = y // 8, y % 8
        a = 3 + 1.1 * t.soft(x, y, 8, 1, b) + .8 * math.sin(v * 1.9 + 2 * t.soft(x, y, 16 // 2, 4, 5) + b) + (.8 if v == 0 else 0)
        if v == 7 or x == (5 if b else 12): a = .3
        if nails and v in (2, 5) and x in ((3, 7) if b else (10, 14)): a = 0 if v == 5 else .6
        return pick(ramp, a + t.r.uniform(-.25, .25))
    save(name, at)


def pole(name, ramp, rough=0):
    """Wood along the grain, worn by hands. rough: with its bark on."""
    t = Tile(name)
    def at(x, y):
        a = 3 + 1.3 * t.soft(x, y, 1, 16) + .9 * t.soft(x, y, 2, 8, 1)
        if rough: a += 1.4 * t.soft(x, y, 2, 4, 2) - (1.6 if t.soft(x, y, 2, 8, 3) < -.35 else 0)
        for kx, ky in ((4, 5), (12, 13)):
            d = math.hypot(x - kx, (y - ky) * .6)
            a += -2.2 if d < .8 else 1 if d < 1.7 else 0
        return pick(ramp, a + t.r.uniform(-.25, .25))
    save(name, at)


def dressed(name, ramp, stones=7, joints=.8, furrows=0):
    """Stone with the chisel's marks on it. furrows: dressed for grinding, in slanting lines."""
    t = Tile(name)
    c = t.cells(max(2, stones))
    def at(x, y):
        d, edge, dx, dy, i = c[x, y]
        rough = .35 if furrows else .7 if stones == 1 else 1
        a = 3 + rough * (1.2 * t.soft(x, y, 4, 4) + .6 * t.soft(x, y, 2, 2, 1) - (dx + dy) * .08 + t.r.uniform(-.4, .4))
        if stones > 1 and edge < joints: a -= 1.5
        if furrows and (x + y) % 8 < 2: a -= 1.9 if (x + y) % 8 == 0 else 1
        elif furrows and (x + y) % 8 == 2: a += .9
        return pick(ramp, a)
    save(name, at)


def coals(name, crust, hot, frames=8):
    """A black crust, and what's under it showing through the cracks, that breathes."""
    t = Tile(name)
    c = t.cells(9)
    im = Image.new('RGBA', (N, N * frames))
    rough = {p: t.r.uniform(-.4, .4) for p in c}
    for f in range(frames):
        for (x, y), (d, edge, dx, dy, i) in c.items():
            heat = 1.9 - edge * .85 + .7 * t.soft(x, y, 4, 4) + .45 * math.sin(math.tau * f / frames + i * 1.7)
            v = pick(hot, heat * 1.9 - .6) if heat > .32 else pick(crust, 1.6 - (dx + dy) * .25 + rough[x, y] + heat * .4)
            im.putpixel((x, y + N * f), (*v, 255))
    im.save(OUT / f'{name}.png')
    (OUT / f'{name}.png.mcmeta').write_text(json.dumps({'animation': {'frametime': 5, 'interpolate': True}}, indent=1) + '\n')


def shining(name, ramp, spots=6):
    """Light with something moving in it: brightest in the middle of each cell."""
    t = Tile(name)
    c = t.cells(spots)
    save(name, lambda x, y: pick(ramp, len(ramp) - .6 - c[x, y][0] * .62 + .5 * t.soft(x, y, 4, 4)))


def clear_gold(name, ramp):
    """Amber: deep, with bubbles and a slant of light in it."""
    t = Tile(name)
    bubbles = [(3, 4), (4, 11), (11, 7), (13, 13), (9, 2)]
    def at(x, y):
        a = 2.6 + 1.2 * t.soft(x, y, 8, 8) + .5 * t.soft(x, y, 4, 4, 1) + (1.3 if (x - y) % 16 in (3, 4) else 0) + (.7 if (x - y) % 16 == 6 else 0)
        for bx, by in bubbles:
            if (x, y) == (bx, by): a += 1.9
            elif (x, y) in ((bx + 1, by), (bx, by + 1)): a -= 1.2
        return pick(ramp, a)
    save(name, at)


def bone(name, ramp):
    t = Tile(name)
    def at(x, y):
        a = 3.5 + .8 * t.soft(x, y, 2, 16) + .6 * t.soft(x, y, 4, 4, 1)
        if t.soft(x, y, 1, 4, 2) > .62: a -= 1.5
        return pick(ramp, a + t.r.uniform(-.25, .25))
    save(name, at)


def even(name, ramp):
    """One colour, or near enough: for a stroke of ink or of light."""
    t = Tile(name)
    save(name, lambda x, y: pick(ramp, (len(ramp) - 1) / 2 + 1.2 * t.soft(x, y, 4, 4) + t.r.uniform(-.4, .4)))


def straw(name, ramp, band):
    """A rope of it, bound every so often."""
    t = Tile(name)
    save(name, lambda x, y: pick(band, 1 + (x + y) % 3 * .8) if y % 8 in (0, 1) else pick(ramp, 3 + 1.5 * math.sin((x * 2 + y) * math.tau / 8) + t.r.uniform(-.7, .7)))


def chain(name, ramp):
    """Links, face on and edge on by turns, down two strips of three as the game lays them out."""
    def at(x, y):
        if x > 5: return None
        s, u, v = x // 3, x % 3, (y + (4 if x >= 3 else 0)) % 8
        if v < 5: on = u != 1 or v in (0, 4)
        else: on = u == 1
        return pick(ramp, (3.4 if u == 0 else 1.6 if u == 2 else 2.6) + (.8 if v == 0 else -.8 if v == 4 else 0)) if on else None
    save(name, at)


def flower(name, rows, colours):
    im = Image.new('RGBA', (N, N))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x, y + N - len(rows)), (*bytes.fromhex(colours[ch]), 255))
    im.save(OUT / f'{name}.png')


GOLD = hexes('7a4a12 a56a1c c98a2a e4ae42 f4cf66 fde89a fff8d2')
IRON = hexes('8e9296 a5a9ac bcc0c2 cfd2d4 dee0e1 ececec f8f8f8')
BLACK_IRON = hexes('19171a 252326 333034 423e42 534e50 6a6464')
BRONZE = hexes('4a2414 6e3a20 94532e b66f40 d08c56 e6ad78 f6d2a2')
GREEN = hexes('1d4238 2d6050 3f7f69 56997f 74b498 9ccfb2')
beaten('beaten_gold', GOLD, 11, 3.4)
beaten('gold_filings', GOLD, 34, 3)
beaten('forged_iron', IRON, 10, 3.4)
beaten('black_iron', BLACK_IRON, 10, 2.6)
beaten('gilt_iron', BLACK_IRON, 10, 2.2, GOLD[1:6], .5)
beaten('bronze', BRONZE, 10, 3)
beaten('bronze_worn', BRONZE, 10, 2.8, GREEN, .18)
beaten('verdigris', GREEN, 10, 2.6, BRONZE[1:4], .55)
plated('bronze_plates', BRONZE)
woven('linen', hexes('cdc9c0 d9d6ce e4e2dc ededea f5f5f3 fcfcfb'))
woven('red_cloth', hexes('4e0f12 6b1517 881d1e a32827 bb3a34 cf5347'))
woven('brown_cloth', hexes('3a2416 4d3120 61402b 755038 886248'))
woven('black_cloth', hexes('08080c 0e0e13 15151b 1d1d24 27272f'))
woven('grey_cloth', hexes('2b2e32 383c40 464a4f 555a5f 666b70'))
woven('pale_cloth', hexes('767973 868983 979a94 a7aaa4 b7bab4'))
woven('blue_cloth', hexes('1b2560 253380 30429a 3e54b2 526bc6'))
even('light', hexes('f4f2ec f9f8f4 fdfcfa ffffff'))
even('lampblack', hexes('050508 08080c 0b0b10 0f0f14 141419'))
even('sealing_wax', hexes('6e1014 841619 981d1f ac2826 c23a33'))
even('bruise', hexes('45176a 561f80 672994 7936a6 8b48b6'))
even('thorn', hexes('2a3318 3b4722 4d5b2d 60703a 76864a'))
coals('live_coal', hexes('120a0a 1c0f0d 281512 361c16'), hexes('6e1a0c b0320e e25a14 fb8e2c ffc458 ffeaa0'))
shining('furnace_light', hexes('e0681e f28e32 ffb04e ffcd78 ffe6a8 fff6d8'))
shining('lamplight', hexes('e2b45c f0cc80 f9dfa2 fdedc4 fff8e2 fffdf4'))
boards('old_oak', hexes('150d08 23160e 332114 432c1b 543923 67482e'))
boards('brown_board', hexes('2c1c0f 452e19 5e4226 785633 8f6b43 a58157'))
boards('pale_board', hexes('6b5a3e 8d7852 ab9468 c4ad7f d6c297 e6d6b2'))
pole('dark_bark', hexes('140e0a 211711 2f2219 3e2e22 4e3b2c 604a38'), 1)
pole('dark_shaft', hexes('2b1b10 3c2717 4f3520 63442b 785538 8d6847'))
pole('brown_shaft', hexes('4a3018 634324 7c5832 956d42 ac8456 c29c6e'))
pole('pale_shaft', hexes('8a7650 a48e64 bba67c cebb94 ddcdac eadec4'))
dressed('millstone', hexes('24242a 313138 3f3f47 4e4e57 5f5f68 72727b'), furrows=1)
dressed('dark_stone', hexes('26262b 333339 414148 505057 606067 727279'), 1)
dressed('cut_stone', hexes('5c5b59 6e6d6b 807f7c 929190 a4a3a1 b8b7b4'), 1)
dressed('soot_stone', hexes('121013 1b181c 262227 322d33 3f3940 4e4750'), 6)
dressed('jar_clay', hexes('5c3222 744230 8c533d a3664c b87a5e cb9176'), 1)
bone('old_bone', hexes('8a7c60 a5977a bfb294 d4c9ad e4dbc4 f1ebdb'))
bone('eggshell', hexes('c9c4bb d8d4cc e5e2dc efede8 f7f6f3 fdfdfc'))
clear_gold('amber', hexes('a85408 c8700e e2901c f3ad34 fbc958 ffe28a fff6cc'))
clear_gold('thin_ice', hexes('6f9ccc 82b0dc 98c2e8 aed3f0 c6e2f7 def0fb f6fcff'))
straw('straw_rope', hexes('6e5416 8d6d1e ab882a c6a23a dcbc54 efd57c'), hexes('5a2016 7a2c1e 963c28'))
chain('forged_chain', hexes('2c2d32 44464c 5f6269 7d8088 9da1a8'))
flower('red_anemone', ['..................'[:16], '......RrR.......', '....RrrrrrR.....', '....rrrkrrr.....', '...RrrkykrrR....', '....rrrkrrr.....', '....RrrrrrR.....', '......RrR.......', '.......g........', '...g...g..g.....', '...gg..g.gg.....', '....gg.ggg......', '.....gggG.......', '......gG........', '......gg........'],
       {'R': '8e1620', 'r': 'd22f33', 'k': '1c0c16', 'y': 'f0d890', 'g': '4f7a34', 'G': '35582a'})
flower('white_anemone', ['................', '................', '.......WwW......', '.....WwwwwwW....', '.....wwwvwww....', '....WwwvyvwwW...', '.....wwwvwww....', '.....WwwwwwW....', '.......WwW......', '........g.......', '....g...g.......', '....gg..g..g....', '.....gg.g.gg....', '......gggg......', '.......gG.......', '.......gg.......'],
       {'W': 'c9bfcc', 'w': 'f6f2f4', 'v': '5e4a78', 'y': 'f2dc8a', 'g': '4f7a34', 'G': '35582a'})
