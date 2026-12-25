"""Relics that are things rather than pictures: the Alicorn, the Keraunos, the Spear That Stirred the Sea, Clarent and the Gauntlet Thrown in the hand,
Nehushtan, the bronze serpent on its pole, the Kept Heart in its cage, and the Spear's salt-stone. Writes their models and the sheets they're cut from. Run from the repository root: python3 tools/draw_held_relics.py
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


TILT = about('z', -45)


def along(d, across=0, out=0):
    """A point {@code d} up something that stands from corner to corner, as a sword's picture does. A hand holds it at 3."""
    r = math.sin(math.radians(45))
    return [8 + (d - 10.5) * r + across * r, 8 + (d - 10.5) * r - across * r, 8 + out]


def held(name, elements, hands):
    write(f'item/relic/{name}', {'parent': 'minecraft:item/handheld', 'gui_light': 'front', 'textures': {'all': f'darktorch:item/relic/{name}', 'particle': f'darktorch:item/relic/{name}'}, 'elements': elements, 'display': hands})


def both(third, first):
    """The same in either hand: each is a turn, a place and a size."""
    out = {}
    for view, ((x, y, z), at, size) in (('thirdperson', third), ('firstperson', first)):
        for side, m in (('right', 1), ('left', -1)):
            out[f'{view}_{side}hand'] = {'rotation': [x, y * m, z * m], 'translation': list(at), 'scale': [size] * 3}
    return out


def lit(box, light=15):
    return {**box, 'light_emission': light}


def spear():
    sea, water = ramp('1b5a58 2f7f78 48a898 86d8c2'), ramp('5cc8ee a8ecff ffffff')
    sheet('item/relic/spear_held', 32, {
        (0, 0): lambda x, y, r: sea[(2, 3, 1, 0)[(x + y * 2) % 4] if r.random() < 0.8 else 1], (1, 0): lambda x, y, r: PEARL[r.choice((2, 3, 3, 4))],
        (2, 0): lambda x, y, r: GOLD[r.choice((1, 1, 2))], (3, 0): lambda x, y, r: ramp('8c1f3a d84a62 ff94a0')[0 if x + y < 5 else 1 if x + y < 11 else 2],
        (0, 1): lambda x, y, r: ramp('b8d4da dcefef ffffff')[r.choice((1, 1, 2))], (1, 1): lambda x, y, r: ramp('7fa8b8 a8c8d0')[r.choice((0, 1))],
        (2, 1): lambda x, y, r: water[r.choice((0, 1, 1, 2))]}, 21)
    out = []
    # The shaft, in lengths, each with its own piece of the sheet, and a string of pearls wound round it from end to end.
    for i in range(15):
        d = -11 + i * 2
        out.append(turned(along(d), (1.1, 2.02, 1.1), TILT, patch(i % 3, i % 2 * 2, 1, 2)))
    for i in range(44):
        d, a = -9.5 + i * 0.6, math.radians(i * 40)
        if not -0.5 < d < 6.5:      # Bare where it's held.
            out.append(turned(along(d, math.sin(a) * 0.62, math.cos(a) * 0.62), (0.5, 0.5, 0.5), mul(TILT, about('y', i * 40)), patch(4 + i % 6 * 0.5, 1, 1, 1)))
    for d, w in ((-12.2, 1.7), (-0.8, 1.5), (6.8, 1.5), (17.4, 2.1), (19, 1.7)):
        out.append(turned(along(d), (w, 0.7, w), mul(TILT, about('y', 45 if w > 2 else 0)), patch(8, 0, 3, 1)))
    # Four corals round its neck.
    for k in range(4):
        a = math.radians(k * 90)
        out.append(turned(along(18.2, math.sin(a) * 0.95, math.cos(a) * 0.95), (0.9, 1.1, 0.9), mul(TILT, about('y', k * 90 + 45)), patch(12, 0, 4, 4)))
    # A leaf of pearl for its point, with a ridge down it, wet at the tip.
    for d, w, h in ((19.9, 1.8, 1.1), (21, 3, 1.3), (22.2, 3.4, 1.3), (23.4, 2.8, 1.3), (24.6, 2, 1.3), (25.7, 1.2, 1.1)):
        out.append(turned(along(d), (w, h, 0.5), TILT, lambda f, w=w: [0.2, 4.2, 0.2 + w, 5.4] if f in ('north', 'south') else [4.2, 4.2, 5.2, 5.2]))
    out.append(turned(along(22.4), (0.7, 6.2, 1.1), TILT, patch(4, 4, 1, 3)))
    out.append(lit(turned(along(26.6), (0.7, 1, 0.7), mul(TILT, about('y', 45)), patch(8, 4, 1, 1)), 9))
    out.append(lit(turned(along(25.2, 0, 0), (1.5, 0.6, 0.62), TILT, patch(8, 5, 2, 1)), 6))
    held('spear_held', out, both(((0, -90, 55), (0, 5.2, 1.2), 1.0), ((0, -90, 25), (0.8, 3.2, 0), 0.6)))


def clarent():
    grip = ramp('3a0c16 5c1420 8a2430')
    for name, blade, line, light in (('clarent_held', '9c9da4 b8b9bd d0d0ce e2e1da', '8e8f98 a4a5ac', 0), ('clarent_stirring_held', 'a8a6ac c6c4c6 e2dfd8 f4f1e8', '7c2430 b8404a', 5), ('clarent_awake_held', 'c4b4b4 e0d8d2 f6f0e6 ffffff', 'ff2a2e ff8a7a', 15)):
        steel, run = ramp(blade), ramp(line)
        sheet(f'item/relic/{name}', 32, {
            (0, 0): lambda x, y, r: steel[r.choice((2, 2, 3))], (1, 0): lambda x, y, r: steel[r.choice((1, 1, 2))], (2, 0): lambda x, y, r: steel[r.choice((0, 0, 1))],
            (3, 0): lambda x, y, r: run[(y + r.choice((0, 0, 1))) // 2 % 2], (0, 1): lambda x, y, r: GOLD[r.choice((1, 1, 2))], (1, 1): lambda x, y, r: GOLD[r.choice((0, 1))],
            (2, 1): lambda x, y, r: grip[(y + x // 3) % 3], (3, 1): lambda x, y, r: ramp('8c1f3a d84a62 ff94a0')[min(2, (x + y) // 5)]}, 33)
        out = []
        # Pommel, grip, and a guard whose arms turn up towards the blade.
        out += [turned(along(-3.4), (2.3, 1.5, 1.7), TILT, patch(0, 4, 3, 2)), turned(along(-3.4), (1.1, 0.9, 2.1), TILT, patch(12, 4, 3, 3)), turned(along(-2.5), (1.5, 0.5, 1.5), TILT, patch(4, 4, 3, 1))]
        out += [turned(along(-0.2), (1.1, 4.4, 1.1), TILT, patch(8, 4, 2, 4)), turned(along(2.5), (2.4, 1.3, 1.7), TILT, patch(0, 4, 4, 2)), turned(along(2.5), (0.9, 0.9, 2), TILT, patch(12, 4, 3, 3))]
        for m in (1, -1):
            out += [turned(along(2.7, 2.3 * m), (2.8, 0.9, 1.1), mul(TILT, about('z', 14 * m)), patch(0, 5, 4, 1)), turned(along(3.5, 4 * m), (1.5, 1, 1.3), mul(TILT, about('z', 42 * m)), patch(0, 6, 2, 1)), turned(along(4.4, 4.6 * m), (0.8, 1.1, 0.8), mul(TILT, about('z', 10 * m)), patch(4, 5, 1, 1))]
        # The blade: long, a little narrower as it goes, with an edge either side and a line down the middle.
        steps = [(3.2 + i * 1.75, 2.5 - i * 0.055) for i in range(10)]
        for i, (d, w) in enumerate(steps):
            v = i % 4 * 0.9
            out.append(turned(along(d + 0.875), (w, 1.77, 0.5), TILT, lambda f, w=w, v=v: [0.2, v, 0.2 + w, v + 0.9] if f in ('north', 'south') else [8.2, v, 8.7, v + 0.9]))
            out.append(turned(along(d + 0.875), (1.3, 1.77, 0.8), TILT, lambda f, v=v: [4.2, v, 5, v + 0.9]))
        for d, w, h in ((21.1, 1.8, 0.9), (21.9, 1.2, 0.8), (22.6, 0.6, 0.7)):
            out.append(turned(along(d), (w, h, 0.5), TILT, patch(0.5, 0.5, 1, 0.5)))
        run_ = turned(along(10.2), (0.45, 13.6, 0.96), TILT, patch(12, 0, 0.5, 4))
        out.append(lit(run_, light) if light else run_)
        if light == 15:     # The light gets into the edges.
            out = [lit(b, 10) if i > 11 and 'light_emission' not in b else b for i, b in enumerate(out)]
        held(name, out, both(((0, -90, 55), (0, 7.8, 1.2), 1.0), ((0, -90, 25), (0.6, 5.2, 0.4), 0.58)))


def gauntlet():
    steel = ramp('2c3240 4a5468 6e7a92 98a6ba c8d4e0')
    mail = ramp('232733 3c4456 59647a')
    sheet('item/relic/gauntlet_held', 32, {
        (0, 0): lambda x, y, r: steel[(4 if y == 0 else 0 if y == 7 else 3 if x < 3 else 2) - (r.random() < 0.15 and y != 7)], (1, 0): lambda x, y, r: mail[(x + y % 2 * 2) % 4 // 2 + (r.random() < 0.3)],
        (2, 0): lambda x, y, r: GOLD[2 if y < 2 else r.choice((0, 1))], (3, 0): lambda x, y, r: steel[(3, 2, 2, 1, 0, 3, 2, 1)[y]],
        (0, 1): lambda x, y, r: ramp('ffb03c e85a1e 7a2410 2a1410 14100e')[min(4, int(math.hypot(x - 3.5, y - 3.5) * 1.05 + r.random() * 0.9))], (1, 1): lambda x, y, r: steel[r.choice((1, 1, 2))]}, 41)
    flat, out = about('y', 0), []
    def put(at, size, uv, turn=flat):
        out.append(turned(at, size, turn, uv))
    # It stands on its cuff with the palm to the south: the cuff, flared, a band of gold round it; mail at the wrist; the back of the hand in plates.
    for m in (1, -1):
        put((8 + 2.5 * m, 1.9, 8), (0.8, 4, 4.6), patch(0, 0, 4, 4), about('z', -13 * m))
        put((8, 1.9, 8 + 1.9 * m), (5, 4, 0.8), patch(0, 0, 4, 4), about('x', 13 * m))
    put((8, 0.3, 8), (6.9, 0.7, 5.7), patch(8, 0, 4, 1)), put((8, 4.4, 8), (4.2, 1.6, 3), patch(4, 0, 4, 2))
    put((8, 7, 8.2), (5, 4.4, 1.9), patch(4, 0, 4, 4)), put((8, 6.9, 9.17), (3.7, 3.7, 0.1), patch(0, 4, 4, 4))
    for y, w in ((5.6, 5), (7.1, 5.3), (8.6, 5.5)):
        put((8, y, 7), (w, 1.8, 1), patch(12, 0, 4, 4), about('x', 8))
    # Fingers half closed, as a glove keeps the shape of a hand, and the thumb.
    for i, (x, l) in enumerate(((5.95, 1.7), (7.3, 2), (8.65, 1.9), (10, 1.5))):
        put((x, 9.5 + l / 2, 7.7), (1.2, l + 0.4, 1.5), patch(12, 0, 2, 4), about('x', 12)), put((x, 10.2 + l, 8.1), (1.28, 0.7, 1.6), patch(8, 0, 2, 1), about('x', 20))
        put((x, 10.8 + l, 8.8), (1.15, 1.6, 1.4), patch(12, 0, 2, 4), about('x', 48)), put((x, 11.2 + l, 9.9), (1.05, 1.5, 1.25), patch(4, 4, 2, 2), about('x', 85))
    put((11.1, 6.4, 8.4), (1.4, 2.6, 1.5), patch(12, 0, 2, 4), about('z', -35)), put((12.1, 8, 8.9), (1.2, 1.9, 1.35), patch(4, 4, 2, 2), mul(about('z', -8), about('x', 20)))
    held('gauntlet_held', out, {**both(((0, 0, 0), (0, 3.5, 1.5), 0.62), ((0, -10, 8), (0.4, 3.4, 0), 0.52)), 'ground': {'rotation': [90, 0, 0], 'translation': [0, 1, 0], 'scale': [0.6, 0.6, 0.6]}})


def kept_heart():
    """A fist of a heart, hung on chains in a cage of black iron on four short legs. It beats twice and rests, on the sheet and not in the model. There
    are five of it, from empty to full: the heart swells and brightens, beats harder, and drips into a tray that fills."""
    iron, wet = ramp('0e0d12 1c1b22 2e2d38 474553'), ramp('4a0810 8c1420')
    sheet('block/relic/kept_heart', 32, {
        (0, 0): lambda x, y, r: iron[r.choice((1, 1, 2, 2)) + (y == 0)], (1, 0): lambda x, y, r: wet[r.random() < 0.4] if y > 4 + (x * 5 % 4) and x % 3 != 1 else iron[r.choice((1, 2, 3))],
        (0, 1): lambda x, y, r: iron[3 if x in (0, 7) or y in (0, 7) else 1 if (x + y) % 2 else 0], (1, 1): lambda x, y, r: iron[(3, 1)[y // 2 % 2]]}, 51)
    r = random.Random(52)
    grain = [[r.choice((0, 0, 0, 1, -1)) for _ in range(16)] for _ in range(16)]
    for full in range(5):
        kept_heart_at(full, grain)


def kept_heart_at(full, grain):
    life = full / 4
    # Empty, it's nearly grey; full, it's almost too bright to look at.
    flesh = [tuple(round(a + (b - a) * min(1, 0.25 + life)) for a, b in zip(p, q)) for p, q in zip(ramp('1e1013 2e181c 422428 583237 6e4348 86585a 9c7270'), ramp('3a0610 5c0c18 841420 ac1e2a d23a3c f06a5c ffb49c'))]
    # How far lit each frame is: a strong beat, a weaker one after it, and a rest.
    beats = (0, 1.6, 0.9, 0.2, 1.1, 0.5, 0, 0, 0, 0)
    im = Image.new('RGBA', (16, 16 * len(beats)))
    for n, b in enumerate(beats):
        for y in range(16):
            for x in range(16):
                vein = (x + (y * 3 + 1) % 7) % 8 == 0
                im.putpixel((x, n * 16 + y), (*flesh[max(0, min(6, round(2.2 + life * 1.1 - y * 0.12 + b * (0.6 + life * 0.7) + grain[y][x] * 0.7 - vein * 1.3)))], 255))
    im.save(RES / f'textures/block/relic/kept_heart_flesh_{full}.png')
    (RES / f'textures/block/relic/kept_heart_flesh_{full}.png.mcmeta').write_text(json.dumps({'animation': {'interpolate': True, 'frametime': 4 if full < 2 else 3 if full < 4 else 2}}, indent=1) + '\n')
    flat, out = about('y', 0), []
    def put(at, size, uv, turn=flat, **more):
        out.append({**turned(at, size, turn, uv), **more})
    for x in (3.9, 12.1):
        for z in (3.9, 12.1):
            put((x, 0.8, z), (1.6, 1.6, 1.6), patch(0, 0, 2, 2)), put((x, 6, z), (1.2, 8, 1.2), patch(4, 0, 1, 4))
    put((8, 1.7, 8), (9.6, 0.8, 9.6), patch(0, 4, 4, 4)), put((8, 10.1, 8), (9.8, 0.9, 9.8), patch(0, 4, 4, 4))
    for k in range(4):
        a = math.radians(k * 90)
        for t in (-1.4, 1.4):
            put((8 + math.sin(a) * 4.2 + math.cos(a) * t, 5.9, 8 + math.cos(a) * 4.2 - math.sin(a) * t), (0.7, 7.8, 0.7), patch(4 + k * 0.75, 0, 0.75, 4))
        put((8 + math.sin(a) * 4.2, 6.6, 8 + math.cos(a) * 4.2), (7.6, 0.6, 0.5) if k % 2 == 0 else (0.5, 0.6, 7.6), patch(0, 0, 4, 0.5))
    # Four chains from the corners.
    for x, z in ((1, 1), (1, -1), (-1, 1), (-1, -1)):
        for t in (0.25, 0.5, 0.75, 1):
            put((8 + x * (1.2 + t * 2.4), 6.4 + t * 2.7, 8 + z * (1.2 + t * 2.4)), (0.4, 1.1, 0.4), patch(4, 4, 1, 1), facing((x * 0.7, 0.8, z * 0.7), t * 180))
    lean = mul(about('z', 14), about('x', -6))
    big = 0.72 + 0.4 * life
    def meat(at, size, turn=lean, v=0):
        at, size = [8 + (at[0] - 8) * big, 6.2 + (at[1] - 6.2) * big, 8 + (at[2] - 8) * big], [n * big for n in size]
        put(at, size, lambda f: [1, v, 1 + size[0] * 2, v + size[1] * 1.6], turn, light_emission=2 + round(life * 10))
        out[-1]['faces'] = {f: {**q, 'texture': '#heart'} for f, q in out[-1]['faces'].items()}
    if full:
        # What it has drunk, standing in the tray, with the tray's own floor under it.
        deep = 0.25 + 0.55 * full
        put((8, 2.1 + deep / 2, 8), (7.6, deep, 7.6), lambda f: [1, 9, 8, 9 + (7 if f in ('up', 'down') else 1)], light_emission=1 + full)
        out[-1]['faces'] = {f: {**q, 'texture': '#heart'} for f, q in out[-1]['faces'].items() if f != 'down'}
    meat((8.1, 6, 8), (4, 3.6, 3.6)), meat((8.5, 4, 8.1), (2.8, 1.4, 2.6), v=7), meat((8.9, 3.1, 8.2), (1.5, 0.9, 1.4), v=10)
    meat((6.6, 7.6, 7.9), (2.4, 2, 2.8)), meat((9.2, 7.9, 8.3), (2.3, 1.7, 2.6)), meat((7.7, 9, 8), (1, 1.6, 1.1), v=4), meat((8.8, 8.9, 7.6), (0.8, 1.2, 0.8), mul(lean, about('z', -24)), v=4)
    write(f'block/relic/kept_heart_{full}', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'all': 'darktorch:block/relic/kept_heart', 'heart': f'darktorch:block/relic/kept_heart_flesh_{full}', 'particle': 'darktorch:block/relic/kept_heart'}, 'elements': out})


def salt_stone():
    """Pale stone with facets in it, that meets itself on every side. The brief one is half foam, and already full of holes."""
    r, salt = random.Random(61), ramp('9db4b8 b9ccca d0deda e4edea f8fbf8')
    points = [(r.random() * 16, r.random() * 16, r.choice((1, 2, 2, 3, 3))) for _ in range(11)]
    for name, foam in (('salt_stone', False), ('brief_salt_stone', True)):
        im = Image.new('RGBA', (16, 16))
        for y in range(16):
            for x in range(16):
                near = sorted((math.hypot(min(abs(x - a), 16 - abs(x - a)), min(abs(y - b), 16 - abs(y - b))), c, (x - a + 8) % 16 - 8 + (y - b + 8) % 16 - 8) for a, b, c in points)
                k = near[0][1] + (near[0][2] < -2) - (near[1][0] - near[0][0] < 0.7) * 2
                if foam:
                    k = 0 if (x * 7 + y * 5) % 11 < 2 and near[0][0] > 1.6 else k + (near[0][0] < 1.2)
                c = salt[max(0, min(4, k))]
                im.putpixel((x, y), (*((c[0] - 22, c[1] - 4, c[2] + 6) if foam and k < 2 else c), 255))
        im.save(RES / f'textures/block/relic/{name}.png')


def lamp():
    """A brass oil lamp, dented and gone dark in the hollows, with a lid on a chain. While somebody is inside there's a thin flame at the spout. Its twin
    in the room is the same lamp the other way round, as in a mirror: new, without a dent, and burning."""
    old, new = ramp('3a2410 6b4418 9a6a24 c4923a e6c066 fbe6a0'), ramp('6e4a14 a8741e d9a032 f4c652 ffe48c fff6cc')
    for name, brass, seed in (('lamp', old, 71), ('lamp_twin', new, 72)):
        dull, spots = brass is old, random.Random(seed + 10)
        dents = [(spots.random() * 8, spots.random() * 8) for _ in range(3)]
        def hammered(light):
            def paint(x, y, r):
                k = light - y * 0.16 + r.choice((-0.5, 0, 0, 0.5)) * (1 if dull else 0.5)
                if dull:
                    near = min(math.hypot(x - a, y - b) for a, b in dents)
                    k += -1.3 if near < 1.2 else 0.7 if near < 2.1 else 0
                return brass[max(0, min(5, round(k)))]
            return paint
        soot = ramp('0d0a08 1c1510 2e2116')
        sheet('block/relic/' + name, 32, {
            (0, 0): hammered(3.4),
            # A band of little arches cut round the belly.
            (1, 0): lambda x, y, r: brass[1 if y in (1, 6) or x % 4 in (0, 3) and y in (3, 4, 5) or x % 4 in (1, 2) and y == 2 else 4 if y in (0, 7) else 3],
            (0, 1): hammered(4.4), (1, 1): lambda x, y, r: brass[(4, 2, 3, 1)[(x + y) % 4]],
            (2, 0): lambda x, y, r: soot[r.choice((0, 0, 1, 2))] if dull or y > 3 else brass[2],
            (2, 1): lambda x, y, r: brass[r.choice((1, 1, 2))]}, seed)
    # The flame: eight wide, half of it the outside and half the heart, in four frames.
    fire = ramp('b8400c f07818 ffb43c ffe890 fffbe4')
    im = Image.new('RGBA', (8, 32))
    r = random.Random(73)
    for n in range(4):
        for y in range(8):
            for x in range(8):
                im.putpixel((x, n * 8 + y), (*fire[max(0, min(4, round((1.2 if x < 4 else 3) + y * 0.2 + r.choice((-0.6, 0, 0.6)))))], 255))
    im.save(RES / 'textures/block/relic/lamp_flame.png')
    (RES / 'textures/block/relic/lamp_flame.png.mcmeta').write_text(json.dumps({'animation': {'interpolate': True, 'frametime': 4}}, indent=1) + '\n')

    def build(name, skin, flame, mirror):
        out, eighth = [], about('y', 45)
        def put(at, size, uv, turn=about('y', 0), **more):
            at = (16 - at[0] if mirror else at[0], *at[1:])
            if mirror:
                # The same thing seen in a mirror: turns about y and z go the other way.
                turn = [[turn[i][j] * (-1 if (i == 0) != (j == 0) else 1) for j in range(3)] for i in range(3)]
            out.append({**turned(at, size, turn, uv), **more})
        plain, band, bright, links, dark, under = patch(0, 0, 4, 4), patch(4, 0, 4, 4), patch(0, 4, 4, 4), patch(4, 4, 2, 2), patch(8, 0, 2, 2), patch(8, 4, 4, 4)
        def drum(x, y, z, w, h, uv, **more):
            """Something round: two boxes, one turned an eighth, a hair lower so that they don't share a face."""
            put((x, y, z), (w, h, w * 0.62), uv, **more), put((x, y, z), (w * 0.62, h - 0.02, w), uv, **more)
            put((x, y, z), (w * 0.8, h - 0.04, w * 0.8), uv, eighth, **more)
        drum(7.4, 0.3, 8, 4.2, 0.6, bright), drum(7.4, 0.85, 8, 2.6, 0.7, under)
        drum(7.4, 1.6, 8, 5, 0.9, under), drum(7.4, 2.75, 8, 6, 1.5, band), drum(7.4, 3.85, 8, 5, 0.8, plain), drum(7.4, 4.45, 8, 3.4, 0.5, plain)
        # The lid, and its knob.
        drum(7.4, 4.95, 8, 3, 0.6, bright), drum(7.4, 5.5, 8, 1.9, 0.6, plain), put((7.4, 6.05, 8), (0.7, 0.6, 0.7), bright), put((7.4, 6.5, 8), (1, 0.6, 1), bright, eighth)
        # The spout, up and out, and the lip that's black from burning.
        for x, y, long, thick, lean in ((10.2, 2.8, 2.6, 1.9, 14), (11.3, 3.6, 1.9, 1.5, 48), (11.9, 4.35, 1.1, 1.3, 40)):
            put((x, y, 8), (long, thick * 0.8, thick), plain, about('z', lean))
        put((12.15, 4.85, 8), (1.2, 0.5, 1.6), bright), put((12.15, 5.12, 8), (0.8, 0.12, 1.1), dark)
        # The handle: a loop, with a rest for the thumb.
        for x, y, w, h, lean in ((4.4, 2.2, 1.6, 0.6, -24), (3.6, 3.0, 0.6, 1.6, 10), (3.75, 4.15, 0.6, 1.3, -28), (4.6, 4.7, 1.6, 0.55, -8), (3.75, 5.0, 1.1, 0.4, -36)):
            put((x, y, 8), (w, h, 0.9), plain if y < 4.9 else bright, about('z', lean))
        # The chain from the knob to the handle, hanging slack.
        for i in range(7):
            t = (i + 0.5) / 7
            put((7.1 - t * 3.0, 6.3 - t * 1.2 - math.sin(t * math.pi) * 0.75, 8), (0.52, 0.34, 0.2), links, mul(about('z', 22 - math.cos(t * math.pi) * 34), about('x', i % 2 * 90)))
        if flame:
            for (x, y, w, h, z, turn), core in (((12.15, 5.18 + flame * 0.5, 0.34, flame, 0.34, eighth), False), ((12.15, 5.18 + flame * 0.37, 0.62, flame * 0.74, 0.62, eighth), False), ((12.15, 5.18 + flame * 0.34, 0.9, flame * 0.55, 0.9, about('y', 0)), False), ((12.15, 5.2 + flame * 0.3, 0.5, flame * 0.5, 0.94, about('y', 0)), True)):
                put((x, y, 8), (w, h, z), (lambda f: [9, 0, 15, 16]) if core else (lambda f: [1, 0, 7, 16]), turn, light_emission=15, shade=False)
                out[-1]['faces'] = {f: {**q, 'texture': '#flame'} for f, q in out[-1]['faces'].items()}
        grip = {'rotation': [0, 90, 0], 'translation': [0, 3.4, 1.2], 'scale': [0.62, 0.62, 0.62]}
        write('block/relic/' + name, {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'all': 'darktorch:block/relic/' + skin, 'flame': 'darktorch:block/relic/lamp_flame', 'particle': 'darktorch:block/relic/' + skin}, 'elements': out,
              'display': {'thirdperson_righthand': grip, 'thirdperson_lefthand': grip, 'firstperson_righthand': {'rotation': [0, 15, 0], 'translation': [-1, 6, 0], 'scale': [0.55, 0.55, 0.55]}, 'firstperson_lefthand': {'rotation': [0, 15, 0], 'translation': [-1, 6, 0], 'scale': [0.55, 0.55, 0.55]},
                          'ground': {'translation': [0, 3, 0], 'scale': [0.6, 0.6, 0.6]}, 'head': {'translation': [0, 14.5, 0]}}})
    build('lamp', 'lamp', 0, False), build('lamp_lit', 'lamp', 1.5, False), build('lamp_twin', 'lamp_twin', 1.8, True)

    # The room is the inside of the lamp: sheets of brass beaten flat and pinned at the corners, warm and quiet enough to build against. Now and then a
    # star has been cut in one.
    brass = ramp('7d5a2c a67f43 b8904e c29b59 cfaa68 e6c88a')
    for n in range(4):
        r, im = random.Random(80 + n), Image.new('RGBA', (16, 16))
        streaks = [r.choice((-0.3, 0, 0, 0.3)) for _ in range(16)]
        dish = (r.uniform(4, 11), r.uniform(4, 11), r.uniform(4, 6))
        for y in range(16):
            for x in range(16):
                dx, dy = x - dish[0], y - dish[1]
                k = 2.7 + streaks[y] + ((dx + dy) / dish[2] * 0.55 if math.hypot(dx, dy) < dish[2] else 0)
                if x in (0, 15) or y in (0, 15):
                    k = 1 if x == 15 or y == 15 else 4
                if (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13)):
                    k = 5
                elif (x, y) in ((3, 3), (14, 3), (3, 14), (14, 14), (2, 3), (13, 3), (2, 14), (13, 14)):
                    k = 1 if (x, y) in ((2, 3), (13, 3), (2, 14), (13, 14)) else k
                im.putpixel((x, y), (*brass[max(0, min(5, round(k)))], 255))
        if n == 3:
            for y in range(16):
                for x in range(16):
                    dx, dy = abs(x - 7.5), abs(y - 7.5)
                    # Eight points: a square, and the same square on its corner.
                    inside = lambda size: max(dx, dy) < size or dx + dy < size * 1.42
                    if inside(5.6) and not inside(4.4) or dx + dy < 2:
                        im.putpixel((x, y), (*brass[0 if dx + dy >= 2 else 5], 255))
        im.save(RES / f'textures/block/relic/lamp_wall_{n}.png')


alicorn()
keraunos()
nehushtan()
spear()
clarent()
gauntlet()
kept_heart()
salt_stone()
lamp()
