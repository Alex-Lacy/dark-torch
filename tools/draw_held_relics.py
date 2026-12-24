"""Relics that are things rather than pictures: the Alicorn and the Keraunos in the hand, and Nehushtan, the bronze serpent on its pole. Writes
their models and the sheets they're cut from. Run from the repository root: python3 tools/draw_held_relics.py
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


PEARL = ramp('8c7f96 b8adbd dcd3da f3ecea ffffff')
HIDE, GOLD = ramp('2a1a18 46302a 65483b'), ramp('8a5a1c c98f35 f2c65c')


def alicorn():
    sheet('item/relic/alicorn_held', 16, {
        (0, 0): lambda x, y, r: PEARL[r.choice((3, 3, 4))], (1, 0): lambda x, y, r: PEARL[r.choice((1, 1, 2))],
        (0, 1): lambda x, y, r: HIDE[(y + x // 3) % 3], (1, 1): lambda x, y, r: GOLD[r.choice((1, 1, 2))]}, 3)
    # It stands the way a sword's picture does, from corner to corner, so that a hand holds it like one.
    tilt, step = about('z', -45), 1.05
    def along(d):
        return [8 + (d - 10.5) * math.sin(math.radians(45)), 8 + (d - 10.5) * math.cos(math.radians(45)), 8]
    out = [turned(along(2.4), (1.5, 4.8, 1.5), tilt, patch(0, 8, 4, 8)), turned(along(-0.3), (2.2, 0.8, 2.2), tilt, patch(8, 8, 4, 2)), turned(along(5.2), (2.7, 1, 2.7), tilt, patch(8, 8, 6, 2))]
    for i in range(17):
        w = 2 * (1 - i / 17) ** 0.9 + 0.25
        light = lambda f: [1, 1, 3, 3] if f in ('north', 'west', 'up') else [9, 1, 11, 3]
        out.append(turned(along(6.1 + i * step), (w, step + 0.12, w), mul(tilt, about('y', i * 15)), light))
    write('item/relic/alicorn_held', {'parent': 'minecraft:item/handheld', 'gui_light': 'front', 'textures': {'all': 'darktorch:item/relic/alicorn_held', 'particle': 'darktorch:item/relic/alicorn_held'}, 'elements': out,
                                      'display': {'firstperson_righthand': {'rotation': [0, -90, 25], 'translation': [0.6, 2.6, 0.4], 'scale': [0.62, 0.62, 0.62]}, 'firstperson_lefthand': {'rotation': [0, 90, -25], 'translation': [0.6, 2.6, 0.4], 'scale': [0.62, 0.62, 0.62]}}})


def keraunos():
    """Zeus's bolt as the Greeks drew it: a grip, and at either end a crooked fork of lightning in a bud of golden tongues."""
    fire, light = ramp('b8741c dc9a2a f6c545 ffe890'), ramp('8fd4ff cdefff ffffff')
    sheet('item/relic/keraunos_held', 16, {
        (0, 0): lambda x, y, r: fire[min(3, max(0, y // 2 + r.choice((-1, 0, 0))))], (1, 0): lambda x, y, r: light[r.choice((1, 2, 2) if 1 < x < 6 else (0, 1, 1))],
        (0, 1): lambda x, y, r: ramp('2a2030 443650 66506e')[(x + y) % 3], (1, 1): lambda x, y, r: fire[r.choice((1, 2, 2, 3))]}, 9)
    tilt = about('z', -45)

    def put(at):
        return [8 - 8.2 * math.sin(math.radians(45)) + tilt[0][0] * at[0] + tilt[0][1] * at[1], 8 - 8.2 * math.cos(math.radians(45)) + tilt[1][0] * at[0] + tilt[1][1] * at[1], 8 + at[2]]

    def limb(a, b, wide, uv, lit=0):
        way = [q - p for p, q in zip(a, b)]
        box = turned(put([(p + q) / 2 for p, q in zip(a, b)]), (wide, wide, math.hypot(*way) + wide * 0.35), mul(tilt, facing(way)), uv)
        return {**box, 'light_emission': lit} if lit else box
    out = [turned(put((0, 0, 0)), (1.4, 3.6, 1.4), tilt, patch(0, 8, 4, 8))]
    for end in (1, -1):
        out.append(turned(put((0, end * 2, 0)), (2.5, 0.9, 2.5), mul(tilt, about('y', 45)), patch(8, 8, 6, 3)))
        out.append(turned(put((0, end * 2.7, 0)), (1.7, 0.8, 1.7), tilt, patch(8, 8, 4, 2)))
        crook = [(0, 2.6), (1.0, 4.6), (-0.9, 6.0), (0.75, 7.9), (-0.35, 9.0), (0.1, 11.4)]
        for i, (a, b) in enumerate(zip(crook, crook[1:])):
            out.append(limb((a[0] * end, a[1] * end, 0), (b[0] * end, b[1] * end, 0), 1.15 - i * 0.17, patch(8, 0, 8, 8), 15))
        for k in range(4):
            c, n = math.cos(math.radians(45 + k * 90)), math.sin(math.radians(45 + k * 90))
            bud = [(0.7, 2.4), (2.2, 3.5), (2.7, 5.0), (2.0, 6.4), (2.3, 7.6)]
            for i, (a, b) in enumerate(zip(bud, bud[1:])):
                out.append(limb((a[0] * c, a[1] * end, a[0] * n), (b[0] * c, b[1] * end, b[0] * n), 0.95 - i * 0.18, patch(0, i * 2, 8, 2), 7))
    write('item/relic/keraunos_held', {'parent': 'minecraft:item/handheld', 'gui_light': 'front', 'textures': {'all': 'darktorch:item/relic/keraunos_held', 'particle': 'darktorch:item/relic/keraunos_held'}, 'elements': out,
                                       'display': {'thirdperson_righthand': {'rotation': [0, -90, 55], 'translation': [0, 5.6, 1.4], 'scale': [1.15, 1.15, 1.15]}, 'thirdperson_lefthand': {'rotation': [0, 90, -55], 'translation': [0, 5.6, 1.4], 'scale': [1.15, 1.15, 1.15]},
                                                   'firstperson_righthand': {'rotation': [0, -90, 25], 'translation': [0.6, 5.6, 0.4], 'scale': [0.66, 0.66, 0.66]}, 'firstperson_lefthand': {'rotation': [0, 90, -25], 'translation': [0.6, 5.6, 0.4], 'scale': [0.66, 0.66, 0.66]}}})


BRONZE = ramp('3c2414 6b4220 9a6530 c98c46 efbf74')
VERDIGRIS, WOOD = ramp('2f5a4c 4c8570'), ramp('2b1e18 3e2c22 543d2e')


def nehushtan():
    def scales(x, y, r):
        k = (x + (y // 2) * 2) % 4
        return r.choice(VERDIGRIS) if r.random() < 0.05 else BRONZE[(3, 4, 2, 1)[k] if y % 2 == 0 else (2, 3, 1, 1)[k]]
    sheet('block/relic/nehushtan', 32, {
        (0, 0): scales, (1, 0): lambda x, y, r: BRONZE[3 if y % 3 else 2], (2, 0): lambda x, y, r: WOOD[(x // 2 + (r.random() < 0.3)) % 3],
        (3, 0): lambda x, y, r: (255, 176, 60) if x < 4 else BRONZE[0], (0, 1): lambda x, y, r: BRONZE[r.choice((1, 2, 2))], (1, 1): lambda x, y, r: BRONZE[r.choice((0, 1))]}, 7)
    def skin(i):
        u, v = i * 7 % 5 * 0.5, i * 3 % 5 * 0.5
        return lambda f: [u, v, u + 1.5, v + 1.5] if f != 'down' else [4.2, 0.2, 5.8, 1.8]
    flat = about('y', 0)
    out = [turned((8, 13.5, 8), (1.6, 25, 1.6), flat, patch(8, 0, 1, 4)), turned((8, 22.4, 8), (11, 1.4, 1.4), flat, patch(8, 0, 4, 1)),
           turned((8, 0.6, 8), (7, 1.2, 7), flat, patch(0, 4, 4, 4)), turned((8, 1.6, 8), (4, 1, 4), flat, patch(4, 4, 2, 2))]
    for x in (2.6, 13.4):
        out.append(turned((x, 22.4, 8), (1, 2, 2), flat, patch(0, 4, 1, 1)))
    # Up round the pole from its tail, out over the bar, and back on itself to look down at whoever comes.
    path = []
    for i in range(35):
        t = i / 34
        a = math.radians(-200 + 1010 * t)
        r = 2.1 - 0.4 * t
        path.append((8 + math.sin(a) * r, 2.8 + 17.6 * t, 8 + math.cos(a) * r))
    path += [(9.2, 21.6, 6.2), (8.8, 23.2, 6), (8.4, 24.8, 6.3), (8.1, 26.4, 7), (8, 27.8, 7.4), (8, 28.8, 6.8)]
    for i, (p, q) in enumerate(zip(path, path[1:])):
        way = [b - a for a, b in zip(p, q)]
        w = min(1.9, 0.5 + i * 0.12)
        out.append(turned([(a + b) / 2 for a, b in zip(p, q)], (w, w * 0.85, math.hypot(*way) + 0.35), facing(way), skin(i)))
    down = facing((0, -0.32, -1))
    out.append(turned((8, 28.6, 5), (2.8, 1.5, 3.4), down, skin(2)))
    out.append(turned((8, 28, 3.1), (1.8, 1, 1.4), down, skin(2)))
    for x in (6.7, 9.3):
        out.append(turned((x, 28.9, 4.3), (0.5, 0.7, 0.8), down, patch(12, 0, 1, 1)))
    out.append(turned((8, 27.4, 1.9), (0.3, 0.1, 1.6), down, patch(12, 0, 1, 1)))
    write('block/relic/nehushtan', {'ambientocclusion': False, 'textures': {'all': 'darktorch:block/relic/nehushtan', 'particle': 'darktorch:block/relic/nehushtan'}, 'elements': out,
                                    'display': {'thirdperson_righthand': {'rotation': [75, 0, 0], 'translation': [0, 1, 2], 'scale': [0.4, 0.4, 0.4]}, 'firstperson_righthand': {'rotation': [0, 180, 0], 'translation': [0, 0.5, 0], 'scale': [0.34, 0.34, 0.34]},
                                                'ground': {'translation': [0, 0, 0], 'scale': [0.4, 0.4, 0.4]}, 'fixed': {'rotation': [0, 180, 0], 'translation': [0, -4, 0], 'scale': [0.55, 0.55, 0.55]}}})


alicorn()
keraunos()
nehushtan()
