"""Paints the lights of the King's palaces and writes their models. Run from the repository: python3 tools/draw_palace_lights.py [assets folder]

Candles in a cage of marble stand on the hall's columns, drops of pale glass light the way in from the rain, and slits of light run up the crown.
"""
import json
import sys
from pathlib import Path
from random import Random

from PIL import Image

A = Path(sys.argv[1] if len(sys.argv) > 1 else 'src/main/resources/assets/darktorch')
T = 'darktorch:block/abyss/'
WHITE = ['6f8096', '8593a6', '9dabba', 'b3bfca', 'c6d0d8', 'd5dde2', 'e3e9eb', 'f1f4f3']
WAX = ['b98a52', 'd8b27a', 'ecd3a2', 'f7e9c8', 'fff8e4']
FLAME = ['e8691c', 'f79a2c', 'ffc950', 'ffeb9c', 'fffdf0']
RAIN = ['3f6ea8', '6fa3d6', 'a6d2f0', 'd8f0fb', 'ffffff']
SIDES = ('north', 'east', 'south', 'west')


def paint(name, at):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = at(x, y)
            if c: im.putpixel((x, y), tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (int(c[6:8], 16) if len(c) > 6 else 255,))
    out = A / 'textures/block/abyss' / f'{name}.png'; out.parent.mkdir(parents=True, exist_ok=True); im.save(out)


def wax(x, y):
    """Lit from inside near the top, with runs down it."""
    run = Random(x * 7).randrange(3, 13)
    return WAX[max(0, min(4, 4 - y // 4 + (y < run) - (x % 5 == 4)))]


def flame(x, y):
    return FLAME[max(0, min(4, round(1 + y / 4 - (y > 13) * 2 - (y < 4) * .6)))]


def warm(x, y):
    """Marble with candlelight on it, brightest in the middle."""
    d = max(abs(x - 7.5), abs(y - 7.5)) + Random(x + y * 17).random()
    return WAX[max(0, min(4, round(5 - d / 2)))]


def slit(x, y):
    """A deep dark slot, with a line of light down it."""
    d = abs(x - 7.5)
    return None if d < 2 else '101c2e' if d < 4 else '20344f' if x < 15 else '2c4666'


paint('candle_cage_wax', wax); paint('candle_cage_flame', flame); paint('candle_cage_warm', warm)
paint('raindrop_glass', lambda x, y: ('ffffffd8' if 5 <= y < 11 and x == 3 else RAIN[max(0, min(3, 3 - (y + x // 4) // 6))] + ('a8' if y > 11 else '70')))
paint('raindrop_light', lambda x, y: RAIN[4 if 3 < x < 12 else 3])
paint('palace_lamp', lambda x, y: slit(x, y) or 'a6d2f0')
paint('palace_lamp_glow', lambda x, y: None if abs(x - 7.5) > 2 else 'ffffff' if abs(x - 7.5) < 1 else 'a9d8f6')


def box(x0, y0, z0, x1, y1, z1, tex, turn=0, glow=0, but=(), **faces):
    e = {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {f: {'texture': '#' + faces.get(f, tex), 'uv': [0, 0, 16, 16] if faces.get(f, tex) not in ('stone',) else [0, 0, min(16, x1 - x0) if f in ('up', 'down') else min(16, max(x1 - x0, z1 - z0) if min(x1 - x0, z1 - z0) > 4 else 3), min(16, z1 - z0) if f in ('up', 'down') else min(16, y1 - y0)]} for f in SIDES + ('up', 'down') if f not in but}}
    if turn: e['rotation'] = {'origin': [8, 8, 8], 'axis': 'y', 'angle': turn}
    if glow: e['light_emission'] = glow
    return e


def write(name, elements, **textures):
    p = A / f'models/block/abyss/{name}.json'; p.parent.mkdir(parents=True, exist_ok=True)
    extra = {'render_type': textures.pop('render')} if 'render' in textures else {}
    p.write_text(json.dumps({'parent': 'minecraft:block/block', **extra, 'textures': {k: T + v for k, v in textures.items()}, 'elements': elements}, indent=1) + '\n')


# The cage stands out round the block, as the column's head under it does. Candles and flames are part of the model, so they show from afar.
cage = [box(-2, 0, -2, 18, 2, 18, 'stone', up='warm'), box(-3, 13, -3, 19, 16, 19, 'stone', down='warm')]
cage += [box(x, 2, z, x + 3, 13, z + 3, 'stone', but=('up', 'down')) for x in (-1.5, 14.5) for z in (-1.5, 14.5)]
for x, z, half, high in ((3.6, 5, 2.4, 5.2), (10.8, 3.8, 2.1, 7.2), (7.6, 11.4, 2.6, 3.6)):
    cage.append(box(x - half, 2, z - half, x + half, 2 + high, z + half, 'wax', glow=11, but=('down',)))
    cage.append(box(x - .3, 2 + high, z - .3, x + .3, 2.7 + high, z + .3, 'stone', but=('down', 'up')))
    for w, y0, y1 in ((.7, .5, 1.1), (1.1, 1.1, 2.3), (.6, 2.3, 3.4)):
        cage.append(box(x - w, 2 + high + y0, z - w, x + w, 2 + high + y1, z + w, 'flame', glow=15) | {'shade': False})
write('candle_cage', cage, particle='palace_column_stone', stone='palace_column_stone', warm='candle_cage_warm', wax='candle_cage_wax', flame='candle_cage_flame')


def drop(low):
    """A drop of glass with a light in it, its fullest part low down."""
    e, core, round_ = [], [], (1.7, 3.2, 4.1, 4.6, 4.6, 4.2, 3.6, 2.9, 2.2, 1.5, .9)
    for i, half in enumerate(round_):
        y0, y1, v = low + i * 1.15, low + (i + 1) * 1.15, 16 - (i + 1) * 16 / len(round_)
        for turn in (0, 45):
            b = box(8 - half, y0, 8 - half, 8 + half, y1 - turn * .0004, 8 + half, 'glass', turn=turn, glow=12, but=() if 0 < i < 10 else ('down',) if i else ('up',))
            for f in SIDES: b['faces'][f]['uv'] = [0, round(v, 2), 16, round(v + 16 / len(round_), 2)]
            e.append(b | {'shade': False})
        if 1 <= i <= 7: core.append(box(8 - half * .55, y0, 8 - half * .55, 8 + half * .55, y1, 8 + half * .55, 'light', turn=45 * (i % 2), glow=15) | {'shade': False})
    return core + e


SOLID = dict(particle='palace_column_stone', stone='palace_column_stone', glass='raindrop_glass', light='raindrop_light', render='minecraft:translucent')
write('raindrop_lamp', [box(4, 0, 4, 12, 1, 12, 'stone'), box(3, 1, 3, 13, 2.2, 13, 'stone')] + drop(2.2), **SOLID)
write('raindrop_lamp_hanging', [box(7.2, 12.4, 7.2, 8.8, 16, 8.8, 'stone'), box(5, 15, 5, 11, 16, 11, 'stone')] + drop(0), **SOLID)
cube = {f: {'texture': '#all', 'uv': [0, 0, 16, 16], 'cullface': f} for f in SIDES + ('up', 'down')}
write('palace_lamp', [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': cube | {f: {'texture': '#top', 'uv': [0, 0, 16, 16], 'cullface': f} for f in ('up', 'down')}},
                      {'from': [-.02, 0, -.02], 'to': [16.02, 16, 16.02], 'light_emission': 15, 'shade': False, 'faces': {f: {'texture': '#glow', 'uv': [0, 0, 16, 16], 'cullface': f} for f in SIDES}}],
      particle='palace_lamp', all='palace_lamp', glow='palace_lamp_glow', top='polished_palace_marble_plain', render='minecraft:cutout')
