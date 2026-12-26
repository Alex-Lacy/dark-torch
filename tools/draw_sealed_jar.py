"""The Brazen Vessel as it's found in the world, and as it stands in Lilith's altar: one skin, two block models, and the belly's band by itself for the altar.
It's the jar of the sprite. Two of its sides have been struck from within. Run from the repository root."""
import json
import random
from pathlib import Path

from PIL import Image

A = Path('src/main/resources/assets/darktorch')
BRASS = ['24170b', '3b2710', '5c3f18', '7f5a22', 'a37a30', 'c49a47', 'e0bf6d', 'f6e3a4']
GREEN = ['2f4a3c', '446a55', '5f8a6c']
LEAD = ['2b2f36', '434952', '5d6570', '7a838e', '9aa3ad', 'bcc4cb']
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)

skin = Image.new('RGBA', (32, 32))


def put(x, y, ramp, k):
    skin.putpixel((x, y), rgb(ramp[max(0, min(len(ramp) - 1, round(k)))]))


def field(x0, y0, w, h, at, seed):
    r = random.Random(seed)
    for y in range(h):
        for x in range(w):
            ramp, k = at(x, y, r)
            put(x0 + x, y0 + y, ramp, k)


# Four sides of the belly, ten by six, each with its own piece of the inscription. # is cut deep, + is the lit lip of a cut.
WORDS = [['##.#.#.###', '+#.#.#.+.#', '.#.+##...#', '.#..+#...#'],
         ['#.#.###.#.', '#.#.+.#.#.', '+##...#.##', '.+#...#.+#'],
         ['###.#..#.#', '+.#.##.#.#', '..#.+#.+##', '..#..#..+#'],
         ['.#.##.###.', '.#.+#.#+#.', '.#..#.#.#.', '.#..#.#.#.']]
SIDES = [(0, 0), (10, 0), (20, 0), (0, 6)]


def belly(n):
    def at(x, y, r):
        k = 5.1 - abs(x - 3) * .2 - (1.2 if x == 9 else 0) + (1.4 if y == 0 else -1.7 if y == 5 else 0) + r.uniform(-.2, .2)
        if 1 <= y <= 4:
            c = WORDS[n][y - 1][x]
            if c == '#': return (GREEN, 0) if r.random() < .12 else (BRASS, .7)
            if c == '+': return BRASS, k + 1.6
        if y == 5 and r.random() < .2: return GREEN, 1
        return BRASS, k
    return at


for n, (x, y) in enumerate(SIDES): field(x, y, 10, 6, belly(n), 40 + n)


def hoop(w, h, high):
    """A round of the jar seen from the side: bright toward the left, and green where water has stood."""
    return lambda x, y, r: (GREEN, r.choice((0, 1, 2))) if y == h - 1 and r.random() < .18 else (BRASS, high - abs(x - w * .3) * .3 - (1.3 if x == w - 1 else 0) - (y == h - 1) * 1.2 + (y == 0) * .9 + r.uniform(-.3, .3))


field(10, 6, 8, 2, hoop(8, 2, 3.4), 1)      # below the belly
field(18, 6, 8, 2, hoop(8, 2, 5.2), 2)      # the shoulder
field(10, 8, 6, 1, hoop(6, 1, 4.0), 3)      # the foot
field(16, 8, 6, 1, hoop(6, 1, 6.0), 4)      # the upper shoulder
field(22, 8, 4, 1, hoop(4, 1, 3.4), 5)      # the neck
# From above: lit round the rim, dark where the next round stands on it.
rim = lambda w: lambda x, y, r: (BRASS, (6 if x == 0 or y == 0 else 3.4 if x == w - 1 or y == w - 1 else 4.6 if x < w / 2 else 4) + r.uniform(-.4, .4))
field(0, 12, 10, 10, rim(10), 6)
field(10, 12, 8, 8, rim(8), 7)
field(18, 12, 6, 6, rim(6), 8)
field(24, 12, 8, 8, lambda x, y, r: (BRASS, 1.2 + r.uniform(-.5, .5)), 9)      # underneath
# Lead: the cap with the seal pressed into it, its edge, and what ran down when it was poured.
STAR = ['..#..', '#####', '.#+#.', '#####', '..#..']
field(0, 22, 6, 6, lambda x, y, r: (LEAD, .5 if x < 5 and y < 5 and STAR[y][x] == '#' else 5 if x < 5 and y < 5 and STAR[y][x] == '+' else 3.6 - .3 * x + (y == 0) * .6 + r.uniform(-.4, .4)), 10)
field(6, 22, 6, 2, lambda x, y, r: (LEAD, 3.8 - .4 * abs(x - 1.5) - y * 1.3 + r.uniform(-.3, .3)), 11)
field(6, 24, 2, 4, lambda x, y, r: (LEAD, 4 - x * 1.2 - y * .3 + (y == 3) * 1.2), 12)
field(8, 24, 4, 4, lambda x, y, r: (LEAD, 2.4 + r.uniform(-1, 1) + (y == 0) * 1.4), 13)
# Where it's been struck from within: thin bright metal, split at the top of the swelling.
DENT = ['.67.', '5764', '4631', '.42.']
field(12, 22, 4, 4, lambda x, y, r: (BRASS, int(DENT[y][x]) if DENT[y][x] != '.' else 3.4), 14)
field(12, 26, 4, 1, lambda x, y, r: (BRASS, 5.6 - x), 15)
# The ring it leaves where it stood.
for y in range(10):
    for x in range(10):
        q = ((x - 4.5) ** 2 + (y - 4.5) ** 2) ** .5
        if 3.1 < q < 4.7 and random.Random(x * 31 + y).random() < .82: put(16 + x, 20 + y if 20 + y < 32 else 31, GREEN if (x * 7 + y * 3) % 5 < 3 else BRASS, 1 if (x + y) % 3 else 2)

skin.save(A / 'textures/block/sealed_jar.png')

# The band by itself, from the top left corner, for what's put together out of boxes.
band = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16): band.putpixel((x, y), skin.getpixel((min(9, x * 10 // 11), min(5, y * 6 // 7) if y < 7 else 5)))
band.save(A / 'textures/block/sealed_jar_letters.png')


def face(x, y, w, h, **more): return {'uv': [x / 2, y / 2, (x + w) / 2, (y + h) / 2], 'texture': '#skin', **more}


def cube(a, b, sides, top=None, under=None, turn=None):
    """sides: one place on the skin for all four, or four."""
    w, h, d = (b[i] - a[i] for i in range(3))
    four = sides if isinstance(sides, list) else [sides] * 4
    faces = {n: face(*four[i]) for i, n in enumerate(('north', 'east', 'south', 'west'))}
    if top: faces['up'] = face(*top)
    if under: faces['down'] = face(*under, **({'cullface': 'down'} if a[1] == 0 else {}))
    return {'from': a, 'to': b, **({'rotation': turn} if turn else {}), 'faces': faces}


def model(name, elements): (A / f'models/block/{name}.json').write_text(json.dumps({'parent': 'minecraft:block/block', 'textures': {'skin': 'darktorch:block/sealed_jar', 'particle': 'darktorch:block/sealed_jar_letters'}, 'elements': elements}, indent=1) + '\n')


LUMP, EDGE = (8, 24, 4, 4), (6, 22, 6, 2)
BODY = [
    cube([5, 0, 5], [11, 1, 11], (10, 8, 6, 1), under=(24, 12, 6, 6)),
    cube([4, 1, 4], [12, 3, 12], (10, 6, 8, 2), under=(24, 12, 8, 8)),
    cube([3, 3, 3], [13, 9, 13], [(*s, 10, 6) for s in SIDES], top=(0, 12, 10, 10), under=(24, 12, 8, 8)),
    cube([4, 9, 4], [12, 11, 12], (18, 6, 8, 2), top=(10, 12, 8, 8)),
    cube([5, 11, 5], [11, 12, 11], (16, 8, 6, 1), top=(18, 12, 6, 6)),
    # Struck from within, on two sides.
    cube([5.5, 3.6, 12.9], [9.5, 7.6, 13.7], [(12, 26, 4, 1)] * 2 + [(12, 22, 4, 4), (12, 26, 4, 1)], top=(12, 26, 4, 1), under=(12, 26, 4, 1)),
    cube([12.9, 5, 7.6], [13.5, 8, 10.6], [(12, 26, 4, 1), (12, 22, 4, 4), (12, 26, 4, 1), (12, 26, 4, 1)], top=(12, 26, 4, 1), under=(12, 26, 4, 1)),
]
CAP = [
    cube([6, 12, 6], [10, 12.6, 10], (22, 8, 4, 1)),
    cube([5, 12.5, 5], [11, 14, 11], EDGE, top=(0, 22, 6, 6), under=LUMP),
    # The lead ran while it was hot.
    cube([5.6, 10.4, 3.8], [7, 13, 5.2], (6, 24, 2, 4), top=LUMP, under=LUMP),
    cube([8.8, 8, 3.7], [9.8, 13, 5.2], (6, 24, 2, 4), top=LUMP, under=LUMP),
    cube([8.8, 8, 2.8], [9.8, 9.2, 3.8], (6, 24, 2, 2), top=LUMP, under=LUMP),
    cube([10.9, 10.6, 8.2], [12.2, 13, 9.4], (6, 24, 2, 4), top=LUMP, under=LUMP),
    cube([6.4, 10.7, 10.9], [7.6, 13, 12.2], (6, 24, 2, 4), top=LUMP, under=LUMP),
    cube([3.8, 10.8, 6], [5.1, 13, 7.6], (6, 24, 2, 4), top=LUMP, under=LUMP),
]
model('sealed_jar', BODY + CAP)
spin = lambda x, z, a, axis='y', y=0: {'origin': [x, y, z], 'axis': axis, 'angle': a}
model('sealed_jar_open', [
    {'from': [3, .02, 3], 'to': [13, .02, 13], 'faces': {'up': face(16, 20, 10, 10)}},
    # The seal, in two halves, and the drips that came away with it.
    cube([3.4, 0, 4.4], [6.4, 1.4, 10.4], [EDGE, EDGE, EDGE, (8, 24, 4, 2)], top=(0, 22, 3, 6), turn=spin(5, 7, 22.5)),
    cube([9.2, 0, 7.6], [12.2, 1.4, 13.6], [EDGE, (8, 24, 4, 2), EDGE, EDGE], top=(3, 22, 3, 6), turn=spin(10.5, 10.5, -22.5)),
    cube([8.6, 0, 3.4], [12, .9, 4.6], (8, 24, 4, 1), top=(6, 24, 2, 4), turn=spin(10, 4, 45)),
    cube([6.4, 0, 11.6], [8.4, .7, 12.6], (8, 24, 4, 1), top=LUMP, turn=spin(7, 12, -22.5)),
    cube([7, 0, 6.6], [8, .6, 7.4], (8, 24, 4, 1), top=LUMP),
])
