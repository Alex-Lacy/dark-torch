"""The Abyss's eleven light-things as they lie in a cell of a window (the Dark Room spec, sections 4 and 10): each is its own item, small,
leaning back on the floor with its face to the glass. Writes the models and the block's states. First draft art; needs Astra review.
Run: python3 tools/draw_garden_dim_floor_things.py
"""
import json
from pathlib import Path

from PIL import Image

ASSETS = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch'
GLOW = 15
# In floor order. A picture and how wide it lies, how thick, and how far it leans back; or a block's model to shrink.
THINGS = [('item/abyss/ash', 9, 2.2, 22.5), ('item/abyss/star_speck', 8, 0.8, 22.5), ('item/pale_fish', 9, 1.2, 45), ('item/abyss/obol', 7, 0.9, 45), 'raindrop_lamp', 'log',
          'heart_gold', ('block/abyss/bough_fruit_item', 7.5, 2.4, 22.5), 'hall_lamp', ('item/abyss/moondew', 7, 1.6, 22.5), ('block/abyss/lamp_fungus_item', 9, 1.8, 22.5)]


def picture(name, wide, thick, lean):
    """The item's own picture, cut out and as thick as it says, a row of its pixels at a time."""
    im = Image.open(ASSETS / f'textures/{name}.png').convert('RGBA')
    ink = lambda x, y: 0 <= x < 16 and 0 <= y < 16 and im.getpixel((x, y))[3] > 40
    low, px = max(y for y in range(16) for x in range(16) if ink(x, y)), wide / 16
    turn = {'origin': [8, 0, 8], 'axis': 'x', 'angle': lean}
    out = []
    for y in range(16):
        x = 0
        while x < 16:
            if not ink(x, y):
                x += 1
                continue
            end = x
            while ink(end, y):
                end += 1
            # Its front is the north side, where the picture runs from high x to low.
            a, b, up = 8 + wide / 2 - end * px, 8 + wide / 2 - x * px, (low - y) * px
            uv = {'north': [x, y, end, y + 1], 'south': [end, y, x, y + 1], 'up': [x, y, end, y + 1], 'down': [x, y, end, y + 1], 'east': [x, y, x + 1, y + 1], 'west': [end - 1, y, end, y + 1]}
            hidden = {'up': all(ink(i, y - 1) for i in range(x, end)), 'down': all(ink(i, y + 1) for i in range(x, end))}
            out.append({'from': [r(a), r(up), r(8 - thick / 2)], 'to': [r(b), r(up + px), r(8 + thick / 2)], 'rotation': turn, 'light_emission': GLOW,
                        'faces': {f: {'texture': '#t', 'uv': u} for f, u in uv.items() if not hidden.get(f)}})
            x = end
    on = f'darktorch:{name}'
    if name.startswith('item/'):
        # Blocks can't use a picture from the items' sheet, so it is kept a second time under block/, which the blocks' sheet takes by itself.
        own = f"block/garden_dim_floor/{name.split('/')[-1]}"
        (ASSETS / f'textures/{own}.png').parent.mkdir(parents=True, exist_ok=True)
        (ASSETS / f'textures/{own}.png').write_bytes((ASSETS / f'textures/{name}.png').read_bytes())
        on = f'darktorch:{own}'
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'particle': on, 't': on}, 'elements': out}


def r(v):
    return round(v, 3)


def block(texture, glow=None, size=5.5):
    turn = {'origin': [8, 0, 8], 'axis': 'y', 'angle': 22.5}
    faces = {f: {'texture': '#t', 'uv': [0, 0, 16, 16]} for f in ('north', 'south', 'east', 'west', 'up', 'down')}
    a, b = 8 - size / 2, 8 + size / 2
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'particle': f'darktorch:block/abyss/{texture}', 't': f'darktorch:block/abyss/{texture}'},
            'elements': [{'from': [a, 0, a], 'to': [b, size, b], 'rotation': turn, 'light_emission': 15, 'faces': faces}]}


def log():
    """On its side, one cut end turned a little to the glass."""
    turn = {'origin': [8, 0, 8], 'axis': 'y', 'angle': -22.5}
    side, end = {'texture': '#side', 'uv': [0, 0, 16, 16], 'rotation': 90}, {'texture': '#end', 'uv': [0, 0, 16, 16]}
    lit = {'texture': '#glow', 'uv': [0, 0, 16, 16], 'rotation': 90}
    big = {'from': [3.6, 0, 5.6], 'to': [12.4, 4.8, 10.4], 'rotation': turn, 'light_emission': 9, 'faces': {**{f: side for f in ('north', 'south', 'up', 'down')}, 'east': end, 'west': end}}
    glow = {'from': [3.6, 0.02, 5.58], 'to': [12.4, 4.82, 10.42], 'rotation': turn, 'light_emission': 15, 'faces': {f: lit for f in ('north', 'south', 'up')}}
    return {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
            'textures': {'particle': 'darktorch:block/abyss/emberwood_log', 'side': 'darktorch:block/abyss/emberwood_log', 'end': 'darktorch:block/abyss/emberwood_log_top', 'glow': 'darktorch:block/abyss/emberwood_log_glow'},
            'elements': [big, glow]}


def shrunk(name, by):
    m = json.loads((ASSETS / f'models/block/abyss/{name}.json').read_text())
    small = lambda p: [r(8 + (p[0] - 8) * by), r(p[1] * by), r(8 + (p[2] - 8) * by)]
    for e in m['elements']:
        e['from'], e['to'] = small(e['from']), small(e['to'])
        if 'rotation' in e:
            e['rotation'] = {**e['rotation'], 'origin': small(e['rotation']['origin'])}
    return m


for i, t in enumerate(THINGS):
    m = log() if t == 'log' else shrunk(t, 0.6) if t == 'raindrop_lamp' else block(t) if isinstance(t, str) else picture(*t)
    (ASSETS / f'models/block/garden_dim_floor_thing_{i}.json').write_text(json.dumps(m, separators=(',', ':')) + '\n')
states = {f'facing={d},floor={i}': {'model': f'darktorch:block/garden_dim_floor_thing_{i}', **({'y': y} if y else {})} for i in range(len(THINGS)) for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}
(ASSETS / 'blockstates/garden_dim_floor_thing.json').write_text(json.dumps({'variants': states}, indent=1) + '\n')
