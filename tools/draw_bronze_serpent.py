"""Netzach's bronze serpent: a snake beaten out of copper by someone in a hurry, wound round a stick. Writes its model and the sheet it's cut from.
Run from the repository root: python3 tools/draw_bronze_serpent.py
"""
import json
import math
import random
from pathlib import Path

from PIL import Image

RES = Path('src/main/resources/assets/darktorch')
FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def ramp(text):
    return [tuple(bytes.fromhex(c)) for c in text.split()]


def mul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def about(axis, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return {'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis]


def turned(at, size, m, uv):
    """A box of this size round this point, turned by this matrix. {@code uv} gives each side its place on the sheet."""
    y = math.asin(max(-1, min(1, -m[2][0])))
    x, y, z = (round(math.degrees(a), 3) for a in (math.atan2(m[2][1], m[2][2]), y, math.atan2(m[1][0], m[0][0])))
    return {'from': [round(a - s / 2, 3) for a, s in zip(at, size)], 'to': [round(a + s / 2, 3) for a, s in zip(at, size)],
            'rotation': {'origin': [round(a, 3) for a in at], 'x': x, 'y': y, 'z': z}, 'faces': {f: {'uv': uv(f), 'texture': '#all'} for f in FACES}}


def patch(u, v, w=2, h=2):
    return lambda face: [u, v, u + w, v + h]


def facing(way, lean=0):
    """Turned so that its own z runs along {@code way}."""
    x, y, z = way
    return mul(mul(about('y', math.degrees(math.atan2(x, z))), about('x', -math.degrees(math.asin(y / math.hypot(x, y, z))))), about('z', lean))


def write(name, model):
    (RES / f'models/{name}.json').parent.mkdir(parents=True, exist_ok=True)
    (RES / f'models/{name}.json').write_text(json.dumps(model, indent=1) + '\n')


def sheet(name, size, patches, seed):
    """Square patches of eight pixels, each a painter given a pixel's place in it."""
    im, r = Image.new('RGBA', (size, size)), random.Random(seed)
    for (px, py), paint in patches.items():
        for y in range(8):
            for x in range(8):
                im.putpixel((px * 8 + x, py * 8 + y), (*paint(x, y, r), 255))
    (RES / f'textures/{name}.png').parent.mkdir(parents=True, exist_ok=True)
    im.save(RES / f'textures/{name}.png')


COPPER, GREEN, WOOD = ramp('3a1f16 5e3220 8a4c30 b56a44 dc9468'), ramp('3d5a4c 5c8270'), ramp('3b372c 565142 716b58')


def beaten(x, y, r):
    """Hammer marks, and green in the low places."""
    if r.random() < 0.09:
        return r.choice(GREEN)
    return COPPER[min(4, 2 + ((x + y) % 4 == 0) + (y % 4 == 0) - (r.random() < 0.25))]


sheet('block/abyss/bronze_serpent', 32, {
    (0, 0): beaten, (1, 0): lambda x, y, r: COPPER[r.choice((2, 3, 3))], (2, 0): lambda x, y, r: WOOD[(x // 2 + (r.random() < 0.3)) % 3],
    (3, 0): lambda x, y, r: GREEN[1] if x < 4 else COPPER[0], (0, 1): beaten, (1, 1): beaten, (2, 1): beaten, (3, 1): beaten}, 11)
flat = about('y', 0)
out = [turned((8, 8, 8), (1.6, 16, 1.6), flat, patch(8, 0, 1, 4)), turned((8, 11.6, 8), (9, 1.3, 1.3), about('z', 4), patch(8, 0, 4, 1)),
       # What ties the one stick to the other.
       turned((8, 11.6, 8), (1, 2.6, 2), about('z', 45), patch(12, 0, 1, 1)), turned((8, 11.6, 8), (1, 2.6, 2), about('z', -45), patch(12, 0, 1, 1))]
path = []
for i in range(19):
    t = i / 18
    a = math.radians(-60 + 680 * t)
    r = 2.6 - 0.3 * t
    path.append((8 + math.sin(a) * r, 1 + 8.8 * t, 8 + math.cos(a) * r))
path += [(9.6, 11.4, 5.7), (9, 13, 5.6), (8.3, 14.5, 6.2)]
for i, (p, q) in enumerate(zip(path, path[1:])):
    way = [b - a for a, b in zip(p, q)]
    w = min(2, 0.8 + i * 0.16)
    u, v = i * 7 % 5 * 0.5, 4 + i * 3 % 5 * 0.5
    out.append(turned([(a + b) / 2 for a, b in zip(p, q)], (w, w * 0.8, math.hypot(*way) + 0.45), facing(way, i % 3 * 5 - 5), lambda f, u=u, v=v: [u, v, u + 2, v + 2]))
down = facing((0, -0.3, -1))
out += [turned((8.1, 14.8, 4.7), (3, 1.4, 3.2), down, patch(1, 1, 2, 2)), turned((8.1, 14.2, 2.7), (1.9, 1, 1.4), down, patch(1, 1, 2, 1)), turned((8.1, 13.6, 1.4), (0.4, 0.2, 1.6), down, patch(12, 0, 1, 1))]
out += [turned((x, 15.2, 4), (0.5, 0.7, 0.8), down, patch(12, 0, 1, 1)) for x in (6.7, 9.5)]
write('block/abyss/bronze_serpent', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'all': 'darktorch:block/abyss/bronze_serpent', 'particle': 'darktorch:block/abyss/bronze_serpent'}, 'elements': out})
