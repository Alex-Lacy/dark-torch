"""Paints the round column of the King's palaces and writes its models. Run from the repository: python3 tools/draw_palace_column.py [assets folder]

The shaft is four squares set round one another, which makes sixteen sharp edges with a groove between each two.
"""
import json
import sys
from pathlib import Path
from random import Random

from PIL import Image

A = Path(sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/darktorch')
WHITE = ['6f8096', '8593a6', '9dabba', 'b3bfca', 'c6d0d8', 'd5dde2', 'e3e9eb', 'f1f4f3']
VEIN = ['7c9dc4', '97b2d0', 'b4c8da']
GOLD = ['6b4420', '956337', 'c39350', 'e6bd74', 'f7da95']
BLUE = ['5272b0', '7896d0']
rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def paint(name, at):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16): im.putpixel((x, y), rgb(at(x, y)))
    out = A / 'textures/block/abyss' / f'{name}.png'; out.parent.mkdir(parents=True, exist_ok=True); im.save(out)


def shaft(x, y):
    """Only the outer few pixels of each side show: bright on the edge, and darker into the groove. A faint joint where two drums meet."""
    k = min(x, 15 - x); r = Random(x * 31 + y // 4 * 7)
    v = [7, 6, 4, 2, 2, 2, 2, 2][k] - (r.random() < .12) - (y == 15) - (y == 15 and k < 2)
    return WHITE[max(0, v)]


def band(x, y):
    """Mouldings, a row or two for each: 0 to 3 white rounds, 4 to 6 gold, 7 a shadow, 8 to 15 the bell of the head with a drop of rain in it."""
    if y < 4: return WHITE[[7, 6, 5, 3][y] - (Random(x * 5 + y).random() < .15)]
    if y < 7: return GOLD[[4, 3, 1][y - 4]]
    if y == 7: return WHITE[1]
    d = abs(x - 7.5)
    if d < [1, 1, 2, 2, 3, 3, 2, 1][y - 8]: return BLUE[x > 7]
    if d < [2, 2, 3, 3, 4, 4, 3, 2][y - 8]: return WHITE[2]
    return WHITE[(7, 6, 6, 5, 5, 4, 4, 3)[y - 8]]


def stone(x, y):
    r = Random(x * 17 + y * 101)
    if (x + y * 2) % 23 == 4: return VEIN[1]
    return WHITE[6 if x in (0,) or y == 0 else 3 if x == 15 or y == 15 else r.choice([5, 5, 5, 6, 4])]


paint('palace_column', shaft); paint('palace_column_band', band); paint('palace_column_stone', stone)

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
base = [box(13, 0, 4, 'stone', up='stone', down='stone')] + ring(9.8, 4, 7, (0, 3)) + ring(8.7, 7, 8, (7, 8)) + ring(9.3, 8, 10, (0, 2)) + ring(8.7, 10, 11, (4, 5)) + round_(R, 11, 16)
capital = round_(R, 0, 4) + ring(9, 4, 5.5, (4, 6)) + ring(8.7, 5.5, 8, (9, 11)) + [box(9.4, 7, 13, 'band', v=(8, 16), turn=a, down='stone') for a in (0, 45)] \
    + [box(11.2, 10.5, 13, 'band', v=(0, 4), down='stone')] + [box(12.8, 13, 16, 'stone', up='stone', down='stone')]
# Broken: each square ends at a height of its own, and its top is raw stone.
broken = [box(R - i * .02, 0, h, 'shaft', turn=a, up='stone') for i, (a, h) in enumerate(((0, 6), (22.5, 9), (45, 5), (-22.5, 7.5)))]
broken += [{'from': [2, 5, 3], 'to': [9, 13, 9], 'faces': {s: {'texture': '#stone', 'uv': [4, 3, 11, 11]} for s in SIDES} | {'up': {'texture': '#stone', 'uv': [2, 3, 9, 9]}}},
           {'from': [6, 5, 8], 'to': [13, 10, 14], 'faces': {s: {'texture': '#stone', 'uv': [4, 6, 11, 11]} for s in SIDES} | {'up': {'texture': '#stone', 'uv': [6, 8, 13, 14]}}}]
lying = [box(R, i * .015, 16 - i * .015, 'shaft', v=(0, 16), turn=a, up='stone', down='stone') for i, a in enumerate((0, 22.5, 45, -22.5))]
T = 'darktorch:block/abyss/palace_column'
for name, parts in {'base': base, 'shaft': round_(R, 0, 16), 'capital': capital, 'broken': broken, 'lying': lying}.items():
    p = A / f'models/block/abyss/palace_column_{name}.json'; p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps({'parent': 'minecraft:block/block', 'textures': {'particle': T + '_stone', 'shaft': T, 'band': T + '_band', 'stone': T + '_stone'}, 'elements': parts}, indent=1) + '\n')
