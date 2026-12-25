"""Paints the round column of the King's palaces and writes its models. Run from the repository: python3 tools/draw_palace_column.py [assets folder]

The shaft is four squares set round one another, which makes sixteen sharp edges with a groove between each two.
"""
import json
import math
import sys
from pathlib import Path
from random import Random

from PIL import Image

A = Path(sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/darktorch')
WHITE = ['6f8096', '8593a6', '9dabba', 'b3bfca', 'c6d0d8', 'd5dde2', 'e3e9eb', 'f1f4f3']
VEIN = ['7c9dc4', '97b2d0', 'b4c8da']
RAIN = ['5b7fb4', '86a8d2', 'b9d2ea', 'e6f3fb']
MOSS = ['2f5a55', '43786c']
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def paint(name, at):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): im.putpixel((x, y), rgb(at(x, y)))
    out = A / 'textures/block/abyss' / f'{name}.png'; out.parent.mkdir(parents=True, exist_ok=True); im.save(out)


def shaft(x, y, joint=True):
    """Only the outer few pixels of each side show: bright on the edge, and darker into the groove. A joint where two drums meet."""
    k = min(x, 15 - x); r = Random(x * 31 + y // 4 * 7)
    v = [7, 6, 4, 2, 2, 2, 2, 2][k] - (r.random() < .12) - (joint and y == 15) - (joint and y == 15 and k < 2)
    return WHITE[max(0, v)]


def band(x, y):
    """Mouldings, a row or two for each: 0 to 3 a white round, 4 to 6 a deep groove, 7 a shadow, 8 to 15 the bowl of the head, dark under its lip."""
    if y < 4: return WHITE[[7, 6, 5, 3][y] - (Random(x * 5 + y).random() < .15)]
    if y < 8: return WHITE[[2, 0, 0, 1][y - 4]]
    return WHITE[(1, 2, 3, 4, 4, 5, 5, 6)[y - 8] - (Random(x * 7 + y).random() < .12)]


def drop(x, y):
    """Rain cut in the stone: lit down its left side, deeper blue where it hangs lowest."""
    return RAIN[max(0, min(3, 3 - x // 6 - (y > 9)))]


def stone(x, y):
    r = Random(x * 17 + y * 101)
    if (x + y * 2) % 23 == 4: return VEIN[1]
    return WHITE[6 if x in (0,) or y == 0 else 3 if x == 15 or y == 15 else r.choice([5, 5, 5, 6, 4])]


def soaked(at, line=0):
    """What the flood left: below the line the stone is dark, with a pale crust along the line and moss under it."""
    edge = [line and line + round(1.1 * math.sin(x * .8) + .8 * math.sin(x * 1.9 + 1)) for x in range(16)]

    def f(x, y):
        c = rgb(at(x, y))[:3]
        if line and y < edge[x]: return at(x, y)
        if line and y == edge[x]: return WHITE[7]
        r = Random(x * 13 + y * 57).random()
        if line and y - edge[x] < 5 and r < .3 or r < .05: return MOSS[r < .12]
        return '%02x%02x%02x' % tuple(int(v * k) for v, k in zip(c, (.40, .50, .56)))
    return f


paint('palace_column', shaft); paint('palace_column_drum', lambda x, y: shaft(x, y, False)); paint('palace_column_drop', drop); paint('palace_column_band', band); paint('palace_column_stone', stone)
for of, at in (('', shaft), ('_band', band), ('_stone', stone)): paint('palace_column_soaked' + of, soaked(at))
paint('palace_column_tide', soaked(shaft, 6))

SIDES = ('north', 'east', 'south', 'west')


def box(half, y0, y1, tex, v=None, turn=0, up=None, down=None):
    """A square block round the middle. v: which rows of the texture its sides show."""
    u = (0, 16) if tex == 'shaft' else (max(0, 8 - half), min(16, 8 + half))
    v = v or (16 - y1 % 16.001, 16 - y0)
    e = {'from': [8 - half, y0, 8 - half], 'to': [8 + half, y1, 8 + half], 'faces': {s: {'texture': '#' + tex, 'uv': [u[0], v[0], u[1], v[1]]} for s in SIDES}}
    if turn: e['rotation'] = {'origin': [8, 8, 8], 'axis': 'y', 'angle': turn}
    for side, t in (('up', up), ('down', down)):
        if t: e['faces'][side] = {'texture': '#' + t, 'uv': [0, 0, 16, 16]}
    return e


def round_(half, y0, y1, tex='shaft', **kw): return [box(half, y0, y1, tex, turn=a, **kw) for a in (0, 22.5, 45, -22.5)]
def ring(half, y0, y1, v): return [box(half, y0, y1, 'band', v=v, turn=a, up='stone', down='stone') for a in (0, 11.25, 22.5, 33.75, 45, -11.25, -22.5, -33.75)]


R = 8.0     # half a side of the shaft's squares: it is 21 pixels through
base = [box(13, 0, 4, 'stone', up='stone', down='stone')] + ring(9.8, 4, 7, (0, 3)) + ring(8.7, 7, 8, (7, 8)) + ring(9.3, 8, 10, (0, 2)) + ring(8.7, 10, 11, (6, 7)) + round_(R, 11, 16)


def hung(angle, out, top, long):
    """A drop of stone hanging under the lip: a thin neck, and the drop fullest low down."""
    a = math.radians(angle); x, z = 8 + out * math.sin(a), 8 - out * math.cos(a)
    e = []
    for half, y0, y1 in ((.8, top - long * .45, top), (1.6, top - long * .85, top - long * .45), (.9, top - long, top - long * .85)):
        e.append({'from': [round(x - half, 3), round(y0, 3), round(z - half, 3)], 'to': [round(x + half, 3), round(y1, 3), round(z + half, 3)],
                  'rotation': {'origin': [round(x, 3), 8, round(z, 3)], 'axis': 'y', 'angle': (-angle + 45) % 90 - 45}, 'faces': {f: {'texture': '#drop', 'uv': [0, 0, 16, 16]} for f in SIDES + ('down',)}})
    return e


# The head: a deep groove, then a shallow bowl that opens in four steps, with the rain running over its lip and hanging there.
bowl = [box(h, y0 + i * .012, y1, 'band', v=v, turn=a, down='stone') for h, y0, y1, v in ((8.6, 6, 8, (13, 15)), (9.6, 8, 9.5, (11, 13)), (10.6, 9.5, 11, (9, 11))) for i, a in enumerate((0, 22.5, 45, -22.5))]
capital = [box(R, 0, 4, 'shaft', v=(0, 4), turn=a) for a in (0, 22.5, 45, -22.5)] + [box(7.4, 4, 6, 'band', v=(4, 7), turn=a) for a in (0, 22.5, 45, -22.5)] + bowl \
    + [box(11.4, 11, 13.5 - i * .015, 'band', v=(0, 3), turn=a, up='stone', down='stone') for i, a in enumerate((0, 22.5, 45, -22.5))] \
    + [box(12.8, 13.5, 16, 'stone', up='stone', down='stone')] \
    + [e for n in range(8) for e in hung(n * 45 + 22.5, 13.6, 11.1, (9, 6.5)[n % 2])]
# Broken: each square ends at a height of its own, and its top is raw stone.
broken = [box(R - i * .02, 0, h, 'shaft', turn=a, up='stone') for i, (a, h) in enumerate(((0, 6), (22.5, 9), (45, 5), (-22.5, 7.5)))]
broken += [{'from': [2, 5, 3], 'to': [9, 13, 9], 'faces': {s: {'texture': '#stone', 'uv': [4, 3, 11, 11]} for s in SIDES} | {'up': {'texture': '#stone', 'uv': [2, 3, 9, 9]}}},
           {'from': [6, 5, 8], 'to': [13, 10, 14], 'faces': {s: {'texture': '#stone', 'uv': [4, 6, 11, 11]} for s in SIDES} | {'up': {'texture': '#stone', 'uv': [6, 8, 13, 14]}}}]
lying = [box(R, i * .015, 16 - i * .015, 'shaft', v=(0, 16), turn=a, up='stone', down='stone') for i, a in enumerate((0, 22.5, 45, -22.5))]
# The covered walks have a plainer one, thinner and without grooves: a block at the foot, a round, and a block at the head.
SLIM = (0, 22.5, 45, -22.5)
slim = {'base': [box(8, 0, 3, 'stone', up='stone')] + [box(6.1, 3, 5 - i * .015, 'band', v=(0, 2), turn=a, up='stone') for i, a in enumerate(SLIM)] + [box(5.1, 5, 16 - i * .015, 'plain', v=(0, 11), turn=a, up='stone') for i, a in enumerate(SLIM)],
        'shaft': [box(5.1, 0, 16, 'plain', turn=a) for a in SLIM],
        'capital': [box(5.1, 0, 10, 'plain', v=(6, 16), turn=a) for a in SLIM] + [box(6.1, 10, 12 - i * .015, 'band', v=(0, 2), turn=a, up='stone', down='stone') for i, a in enumerate(SLIM)] + [box(8, 12, 16, 'stone', up='stone', down='stone')],
        'broken': [box(5.1 - i * .02, 0, h, 'plain', turn=a, up='stone') for i, (a, h) in enumerate(((0, 7), (22.5, 11), (45, 5), (-22.5, 9)))],
        'lying': [box(5.1, i * .015, 16 - i * .015, 'plain', turn=a, up='stone', down='stone') for i, a in enumerate(SLIM)]}
paint('palace_column_plain', lambda x, y: WHITE[max(0, min(7, 6 - abs(x - 6) // 3 - (y == 15) * 2 - (Random(x * 19 + y // 3 * 7).random() < .15)))])


T = 'darktorch:block/abyss/palace_column'


def write(name, data):
    p = A / f'models/block/abyss/{name}.json'; p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(data, indent=1) + '\n')


TEXTURES = {'particle': T + '_stone', 'shaft': T, 'band': T + '_band', 'stone': T + '_stone', 'drop': T + '_drop', 'plain': T + '_plain'}
for name, parts in {'base': base, 'shaft': round_(R, 0, 16), 'capital': capital, 'broken': broken, 'lying': lying}.items():
    write('palace_column_' + name, {'parent': 'minecraft:block/block', 'textures': TEXTURES, 'elements': parts})
for name, parts in slim.items(): write('slender_palace_column_' + name, {'parent': 'minecraft:block/block', 'textures': TEXTURES, 'elements': parts})
# The same stones, painted otherwise: without a joint, and as the flood left them.
write('palace_column_drum', {'parent': T + '_shaft', 'textures': {'shaft': T + '_drum'}})
write('palace_column_tide', {'parent': T + '_shaft', 'textures': {'shaft': T + '_tide'}})
write('palace_column_soaked_base', {'parent': T + '_base', 'textures': {'shaft': T + '_soaked', 'band': T + '_soaked_band', 'stone': T + '_soaked_stone', 'particle': T + '_soaked_stone'}})
