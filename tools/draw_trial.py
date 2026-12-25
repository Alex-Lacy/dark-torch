"""Paints Gevurah's trial: the arena's stone and grate, the chopping block, the gong, the door out and the winnings.
Run from the repository: python3 tools/draw_trial.py [folder]"""
import math
import sys
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/darktorch/textures/block/abyss')
STONE = ['12080a', '1f0e10', '2e1516', '3e1d1c', '502725', '653430', '7d463e']
IRON = ['0f1014', '1b1d24', '2a2d36', '3c414c', '535a67', '747c89', 'a3abb4']
WOOD = ['1c100c', '2b1a12', '3d261a', '523523', '69472f', '825c3e', 'a07a55']
RUST = ['3a160e', '5a2413', '7c3719']
BRASS = ['3b2410', '6a431b', '9c6d2c', 'cf9f49', 'f0d189']
BLOOD = ['23080a', '3a0d0f', '551315']
LIGHT = ['c98f5a', 'e8bd86', 'f7deb2', 'fff4dc', 'ffffff']


def rgb(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (a,)


def image(w=16, h=16):
    return Image.new('RGBA', (w, h))


def paint(im, at):
    for y in range(im.height):
        for x in range(im.width):
            c = at(x, y)
            if c:
                im.putpixel((x, y), rgb(c))
    return im


def save(im, name):
    OUT.mkdir(parents=True, exist_ok=True)
    im.save(OUT / (name + '.png'))


def pick(ramp, v):
    return ramp[max(0, min(len(ramp) - 1, round(v)))]


def soft(seed, waves=4):
    """Soft blotches that repeat every 16 pixels."""
    r = Random(seed)
    w = [(r.choice([-2, -1, 1, 2]), r.choice([-2, -1, 1, 2]), r.random() * 6.28) for _ in range(waves)]
    return lambda x, y: sum(math.sin((a * x + b * y) * math.pi / 8 + p) for a, b, p in w) / waves


def grain(seed, chance=0.25):
    r = Random(seed)
    g = [[r.choice([-1, 1]) if r.random() < chance else 0 for _ in range(64)] for _ in range(64)]
    return lambda x, y: g[y % 64][x % 64]


# ---- Tribunal Stone: great dressed flags, darker than the floor's own rock ----

def flag(seed, base=3.0):
    """One flag a block across, its edge cut back on every side."""
    s, g = soft(seed), grain(seed, 0.18)

    def at(x, y):
        if x == 15 or y == 15:
            return STONE[1] if (x * 7 + y * 3 + seed) % 5 else STONE[2]
        v = base + s(x, y) * 0.9 + g(x, y) * 0.6
        if x == 0 or y == 0:
            v += 0.9 if (x + y * 2 + seed) % 7 else 0.2
        elif x == 14 or y == 14:
            v -= 1
        return pick(STONE, v)
    return at


def stone():
    plain = paint(image(), flag(3))
    save(plain, 'tribunal_stone')
    # Worn: chipped corners, and the scrape of something heavy dragged over it.
    worn = paint(image(), flag(11, 2.7))
    for x, y in [(0, 0), (1, 0), (0, 1), (13, 14), (14, 14), (14, 13), (14, 12), (12, 14), (0, 9), (0, 10)]:
        worn.putpixel((x, y), rgb(STONE[1]))
    for k in range(9):
        worn.putpixel((3 + k, 4 + k // 2), rgb(STONE[5]))
        if k % 3:
            worn.putpixel((3 + k, 5 + k // 2), rgb(STONE[1]))
        if 1 < k < 7:
            worn.putpixel((3 + k, 7 + k // 2), rgb(STONE[4]))
    save(worn, 'tribunal_stone_worn')
    cracked = paint(image(), flag(23))
    for x, y in [(5, 0), (5, 1), (6, 2), (6, 3), (7, 4), (7, 5), (6, 6), (7, 7), (8, 8), (9, 8), (10, 9), (10, 10), (11, 11), (11, 12), (12, 13), (12, 14), (5, 7), (4, 8), (3, 8), (2, 9), (1, 9)]:
        cracked.putpixel((x, y), rgb(STONE[0]))
        if x < 14 and (x + y) % 3:
            cracked.putpixel((x + 1, y), rgb(STONE[5]))
    save(cracked, 'tribunal_stone_cracked')
    # Here and there the court's mark: a pair of scales, cut into the flag.
    mark = paint(image(), flag(31))
    scales = ['.......#.......', '......###......', '...#########...', '...#...#...#...', '..#.#..#..#.#..', '..#.#..#..#.#..', '.#####.#.#####.', '..###..#..###..', '.......#.......', '.......#.......', '......###......', '.....#####.....']
    for y, row in enumerate(scales):
        for x, c in enumerate(row):
            if c == '#':
                mark.putpixel((x, y + 1), rgb(STONE[0]))
                if row[x + 1:x + 2] != '#':
                    mark.putpixel((x + 1, y + 1), rgb(STONE[6]))
    save(mark, 'tribunal_stone_marked')


# ---- Iron ----

def forged(seed, base=2.6, rust=0.12):
    s, g, r = soft(seed), grain(seed, 0.3), soft(seed + 50, 3)

    def at(x, y):
        if r(x, y) > 1 - rust * 4 and g(x + 9, y + 5) >= 0:
            return pick(RUST, 1 + s(x, y) * 1.4)
        return pick(IRON, base + s(x, y) * 0.9 + g(x, y) * 0.6)
    return at


def grate():
    """Square bars as thick as a wrist, riveted where they cross."""
    im = image()
    f = forged(5, 2.4)
    for y in range(16):
        for x in range(16):
            up, across = x % 8 in (2, 3, 4), y % 8 in (3, 4)
            if not (up or across):
                continue
            c = f(x, y)
            if up:
                c = pick(IRON, IRON.index(c) + (1 if x % 8 == 2 else -1 if x % 8 == 4 else 0)) if c in IRON else c
            if across and not up:
                c = IRON[3] if y % 8 == 3 else IRON[1]
            if up and across:
                c = IRON[5] if (x % 8, y % 8) == (2, 3) else IRON[4] if (x % 8, y % 8) in ((3, 3), (2, 4)) else IRON[1]
            im.putpixel((x, y), rgb(c))
    save(im, 'tribunal_grate')
    save(paint(image(), forged(5, 2.4)), 'tribunal_iron')


def gong():
    """A beaten iron disc: 14 across, in the middle of a 16 by 16 picture. Its face is worn bright where it is struck."""
    im = image()
    g = grain(8, 0.22)
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            d = math.hypot(dx, dy)
            light = -(dx + dy) / (d + 0.01) * 0.5
            if d < 2.3:
                c = pick(BRASS, 3 + light * 1.4 + g(x, y) * 0.4)
            elif d < 3.2:
                c = IRON[1]
            elif d < 5.6:
                c = pick(IRON, 4.3 + light * 0.9 + g(x, y) * 0.7 - (0.8 if int(d * 2) % 2 else 0))
            elif d < 6.3:
                c = pick(IRON, 1.6 - light)
            else:
                c = pick(RUST, 1.2 + light + g(x, y) * 0.5) if g(x + 3, y) else pick(IRON, 3.4 + light * 1.6)
            im.putpixel((x, y), rgb(c))
    save(im, 'trial_gong')


# ---- The chopping block ----

def block():
    s, g = soft(41), grain(41, 0.3)
    bark = Random(4)
    col = [bark.choice([1.2, 2, 2.6, 3.2]) for _ in range(16)]

    def side(x, y):
        if y in (3, 4, 12, 13):                       # two iron hoops
            if x % 8 == 4:
                return IRON[5] if y in (3, 12) else IRON[2]
            return pick(IRON, (3.4 if y in (3, 12) else 1.6) + g(x, y) * 0.5)
        if y in (5, 14):
            return WOOD[0]
        v = col[x] + s(x, y) * 0.5 + g(x, y) * 0.4
        # What has run down it, long since dry.
        run = {5: 11, 6: 9, 9: 7, 10: 10, 11: 6, 2: 2}.get(x, 0)
        if y < run:
            return pick(BLOOD, 1 + g(x, y) * 0.7 + (0.6 if y < 3 else 0))
        return pick(WOOD, v)
    save(paint(image(), side), 'chopping_block_side')

    def top(x, y):
        dx, dy = x - 7.5, y - 7.5
        d = max(abs(dx), abs(dy)) * 0.55 + math.hypot(dx, dy) * 0.45
        if d > 7:
            return pick(WOOD, 1.4 + g(x, y) * 0.6)
        v = 4.6 + (0.9 if int(d * 1.3) % 2 else -0.3) + g(x, y) * 0.4
        if math.hypot(dx * 0.75, (y - 9.5) * 1.05) < 4.2 + s(x, y) * 1.3:
            return pick(BLOOD, 1.2 + g(x, y) * 0.8)
        return pick(WOOD, v)
    im = paint(image(), top)
    # Cuts, all one way: it has been used by someone who knows how.
    for x0, y0, n in [(3, 5, 8), (4, 8, 9), (2, 10, 7), (6, 12, 6), (8, 3, 5)]:
        for k in range(n):
            im.putpixel((x0 + k, y0), rgb(WOOD[0]))
            if k % 4 != 3:
                im.putpixel((x0 + k, y0 + 1), rgb(WOOD[6] if (x0 + k + y0) % 3 else WOOD[4]))
    save(im, 'chopping_block_top')
    # The axe left standing in it: its blade, bright along the edge, and its haft.
    im = image()
    for y in range(16):
        for x in range(16):
            c = pick(IRON, 3 + s(x, y) * 0.8 + g(x, y) * 0.5)
            if y >= 13:
                c = IRON[6] if y == 14 else IRON[5]
            if y < 2:
                c = IRON[1]
            im.putpixel((x, y), rgb(c))
    save(im, 'headsman_axe')


# ---- The door out ----

def door():
    planks = Random(6)
    tone = [planks.choice([2, 2.6, 3.1]) for _ in range(4)]
    s, g = soft(62), grain(62, 0.25)
    leaf = image(16, 32)
    for y in range(32):
        for x in range(16):
            if y % 11 in (3, 4, 5):                    # three straps, with a stud on each plank
                c = IRON[5] if y % 11 == 4 and x % 4 == 1 else pick(IRON, (3.6 if y % 11 == 3 else 1.5 if y % 11 == 5 else 2.6) + g(x, y) * 0.5)
            elif x % 4 == 3:
                c = WOOD[0]
            else:
                c = pick(WOOD, tone[x // 4] + s(x, y) * 0.7 + g(x, y) * 0.5 + (0.5 if x % 4 == 0 else 0))
            leaf.putpixel((x, y), rgb(c))
    for y, x in [(17, 12), (18, 11), (18, 13), (19, 11), (19, 13), (20, 12)]:   # a ring to pull it by
        leaf.putpixel((x, y), rgb(BRASS[3]))
    save(leaf.crop((0, 0, 16, 16)), 'trial_door_leaf_top')
    save(leaf.crop((0, 16, 16, 32)), 'trial_door_leaf')
    # What is on the other side: only light, whitest at the heart of it.
    g = grain(77, 0.2)
    way = image(16, 32)
    for y in range(32):
        for x in range(16):
            d = math.hypot((x - 7.5) / 7.5, (y - 17) / 17)
            way.putpixel((x, y), rgb(pick(LIGHT, 4.4 - d * 3.4 + g(x, y) * 0.5)))
    save(way.crop((0, 0, 16, 16)), 'trial_door_light_top')
    save(way.crop((0, 16, 16, 32)), 'trial_door_light')


# ---- The winnings ----

def rewards():
    s, g = soft(91), grain(91, 0.25)

    def face(lid):
        def at(x, y):
            if x in (2, 3, 12, 13):                   # two straps, over the lid and down
                if (y + lid) % 5 == 2:
                    return IRON[6] if x in (2, 12) else IRON[2]
                return IRON[3] if x in (2, 12) else IRON[1]
            if y in (0, 15) or x in (0, 15):
                return pick(IRON, 2.6 + g(x, y) * 0.6 + (0.8 if y == 0 or x == 0 else -0.8))
            if y % 5 == 0:
                return WOOD[0]
            return pick(WOOD, 2.5 + s(x, y) * 0.9 + g(x, y) * 0.5 + (0.6 if y % 5 == 1 else 0))
        return at
    save(paint(image(), face(0)), 'trial_rewards_side')
    save(paint(image(), face(2)), 'trial_rewards_top')
    # The seal on every side of it: the same scales, in brass.
    im = image()
    rows = ['.######.', '#......#', '#.####.#', '##.##.##', '##.##.##', '#..##..#', '#.####.#', '.######.']
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            im.putpixel((x, y), rgb(pick(BRASS, 3.4 - (x + y) * 0.12) if c == '#' else BRASS[0]))
    save(im, 'trial_rewards_seal')


if __name__ == '__main__':
    stone()
    grate()
    gong()
    block()
    door()
    rewards()
