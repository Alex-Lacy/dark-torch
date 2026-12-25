"""Paints the stone of the King's palaces (Chesed). Run from the repository: python3 tools/draw_palace_blocks.py [folder]"""
import math
import sys
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/darktorch/textures/block/abyss')
WHITE = ['8593a6', '9dabba', 'b3bfca', 'c6d0d8', 'd5dde2', 'e3e9eb', 'f1f4f3']
VEIN = ['7c9dc4', '97b2d0', 'b4c8da']
GOLD = ['6b4420', '956337', 'c39350', 'e6bd74', 'f7da95']
STORM = ['0b1a30', '10264a', '183a63', '235180', '3c78a8']
BOLT = ['239ec2', '62deef', 'd4fbff']


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def paint(name, at):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), rgb(at(x, y)))
    OUT.mkdir(parents=True, exist_ok=True)
    im.save(OUT / (name + '.png'))


def cloudy(seed, waves=4):
    """Soft blotches that repeat every 16 pixels."""
    r = Random(seed)
    w = [(r.choice([-2, -1, 1, 2]), r.choice([-2, -1, 1, 2]), r.random() * 6.28) for _ in range(waves)]
    return lambda x, y: sum(math.sin((a * x + b * y) * math.pi / 8 + p) for a, b, p in w) / waves


def marble(seed, base=4, long=False, veined=True):
    soft, grain = cloudy(seed), Random(seed)
    noise = [[grain.choice([0, 0, 0, 0, 1, -1]) for _ in range(16)] for _ in range(16)]
    r = Random(seed + 9)
    vein = {}
    x, y = r.randrange(16), 0
    for step in range(16 if veined else 0):     # one broken vein that leaves the block where it came in
        if long or step % 16 in (3, 4, 5, 6, 7, 8):
            vein[x % 16, y] = 0
            vein[(x + 1) % 16, y] = 2
            if step % 5 == 3:
                vein[(x + 2) % 16, (y + 1) % 16] = 1
        x += r.choice([0, 1, 1]) if step < 8 else r.choice([0, -1, -1])
        y += 1

    def at(x, y):
        if (x, y) in vein:
            return VEIN[vein[x, y]]
        return WHITE[max(0, min(6, round(base + soft(x, y) * 1.3) + noise[y][x]))]
    return at


def edged(at):
    def f(x, y):
        if y == 0 or x == 0:
            return WHITE[6]
        if y == 15 or x == 15:
            return WHITE[1]
        return at(x, y)
    return f


rough, smooth, plain = marble(3, 3, True), marble(12), marble(21)


def bricks(x, y):
    row, col = y // 8, (x + (y // 8) * 8) % 16
    if y % 8 == 7 or col == 15:
        return WHITE[0]
    return WHITE[6] if y % 8 == 0 else rough(x, y)


def pillar(x, y):
    flute = x % 4
    if x in (0, 15):
        return WHITE[1]
    return WHITE[[5, 6, 4, 2][flute] - (1 if (y * 5 + x // 4 * 7) % 16 == 3 and flute < 2 else 0)]


def pillar_top(x, y):
    d = max(abs(x - 7.5), abs(y - 7.5))
    return WHITE[1] if d > 7 else GOLD[3] if d > 6 else WHITE[2] if d > 5 else plain(x, y)




def chiseled(x, y):
    d = min(x, y, 15 - x, 15 - y)
    if d == 0:
        return WHITE[6 if y == 0 or x == 0 else 1]
    if d == 1:
        return GOLD[3 if y == 1 or x == 1 else 1]
    if d == 2:
        return STORM[0]
    # a crown, and the bolt that falls from it
    if y in (4, 5, 6, 7) and 4 <= x <= 11:
        k = min(x - 4, 11 - x)
        if y == 4 and k in (0, 3) or y == 5 and k in (0, 2, 3) or y >= 6:
            return GOLD[[4, 3, 3, 1][y - 4]]
    path = {8: 8, 9: 7, 10: 7, 11: 8, 12: 7}
    if y in path and x in (path[y], path[y] + (1 if y < 11 else 0)):
        return BOLT[2 if x == path[y] else 1]
    return STORM[1 + (x * 3 + y * 5) % 7 // 5]


def gilded(x, y):
    """A cell of the tithe: one round of gold set in the stone."""
    d = math.hypot(x - 7.5, y - 7.5)
    if d < 5.4:
        light = (x + y) / 30
        if d > 4.4:
            return GOLD[1 if light > .5 else 4]
        if 2 < abs(x - 7.5) + abs(y - 7.5) < 3.6:
            return GOLD[1]
        return GOLD[3 if light < .55 else 2]
    if d < 6.4:
        return WHITE[0]
    return edged(smooth)(x, y)


def thunderhead(x, y):
    return STORM[max(0, min(4, round(1.4 + cloudy(5)(x, y) * 2)))]


def bolt(x, y):
    a = [4, 5, 6, 8, 9, 8, 7, 7, 8, 10, 11, 10, 9, 7, 5, 4]
    b = {4: 10, 5: 11, 6: 12, 7: 13, 10: 7, 11: 5, 12: 3, 13: 2}
    if x == a[y]:
        return BOLT[2]
    if x == a[y] + 1 or b.get(y) == x:
        return BOLT[1]
    if x == a[y] - 1:
        return BOLT[0]
    return thunderhead(x, y)


paint('palace_marble', bricks)
paint('polished_palace_marble', edged(smooth))
paint('polished_palace_marble_plain', edged(marble(31, veined=False)))
paint('polished_palace_marble_worn', edged(marble(44, veined=False)))
paint('smooth_palace_marble', plain)
paint('palace_marble_pillar', pillar)
paint('palace_marble_pillar_top', pillar_top)
paint('crowned_palace_marble', chiseled)
paint('gilded_palace_marble', gilded)
paint('storm_palace_marble', thunderhead)
paint('bolt_palace_marble', bolt)
