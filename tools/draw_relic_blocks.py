"""Draw two relics as they stand when they're put down: the Votive Candle, and a rung of Jacob's Ladder. Run with Python and Pillow."""

import json
from pathlib import Path

from PIL import Image

ASSETS = Path('src/main/resources/assets/darktorch')
OUT, MODELS = ASSETS / 'textures/block/relic', ASSETS / 'models/block/relic'


def grid(name, rows, key):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), (*bytes.fromhex(key[ch]), 255))
    im.save(OUT / f'{name}.png')


def model(name, elements, **more):
    texture = f'darktorch:block/relic/{name}'
    (MODELS / f'{name}.json').write_text(json.dumps({'render_type': 'minecraft:cutout', **more, 'textures': {'all': texture, 'particle': texture}, 'elements': elements}, indent=1) + '\n')


def box(a, b, faces, light=0, turned=None):
    e = {'from': a, 'to': b, 'faces': {f: {'uv': uv, 'texture': '#all'} for f, uv in faces.items()}}
    if light:
        e |= {'light_emission': light, 'shade': False}
    if turned:
        e['rotation'] = {'origin': [8, 8, 8], 'axis': 'y', 'angle': turned, 'rescale': False}
    return e


SIDES = ('north', 'south', 'west', 'east')

# A cup of red glass with a gilt lip and foot, the wax lit through it from above. Beside it: its wax from the top, and the flame.
grid('votive_candle', [
    'hGgGGghGgwwwwww.',
    'rRoOyORrewWWWWw.',
    'RoOyYyORewWffWw.',
    'rRoOyoRrewWffWw.',
    'RrRoORrRewWWWWw.',
    'errRRrreewwwwww.',
    'geGggGeg........',
    'eggGGgge....b...',
    'rrrrrrrr...by...',
    'rRRRRRRr...yyb..',
    'rRrrrrRr..byWy..',
    'rRr..rRr..yWWy..',
    'rRr..rRr..yWWo..',
    'rRrrrrRr..oWyo..',
    'rRRRRRRr...oo...',
    'rrrrrrrr...kk...',
], {'h': 'fff0b0', 'G': 'e8b848', 'g': 'a87424', 'e': '4a1410', 'r': '7c1418', 'R': 'a82024', 'o': 'd84a30', 'O': 'f07a40', 'y': 'ffb050', 'Y': 'ffe08a', 'w': 'd8c8a0', 'W': 'fff6dc', 'f': 'ffe9a8', 'b': 'ff9a30', 'k': '2a1a12'})
flame = [10, 7, 14, 16]
model('votive_candle', [
    box([4, 0, 4], [12, 8, 12], {**{f: [0, 0, 8, 8] for f in SIDES}, 'down': [0, 8, 8, 16]}),
    box([4.75, 0.5, 4.75], [11.25, 6.5, 11.25], {'up': [9, 0, 15, 6]}, 9),
    # The lip's thickness, seen from above.
    *(box(a, b, {'up': uv}) for a, b, uv in (([4, 7.9, 4], [12, 8, 5], [0, 0, 8, 1]), ([4, 7.9, 11], [12, 8, 12], [0, 0, 8, 1]), ([4, 7.9, 5], [5, 8, 11], [0, 0, 1, 1]), ([11, 7.9, 5], [12, 8, 11], [0, 0, 1, 1]))),
    # And the glass from inside.
    box([5, 6.5, 5], [11, 8, 5], {'south': [1, 1, 7, 2.5]}), box([5, 6.5, 11], [11, 8, 11], {'north': [1, 1, 7, 2.5]}), box([5, 6.5, 5], [5, 8, 11], {'east': [1, 1, 7, 2.5]}), box([11, 6.5, 5], [11, 8, 11], {'west': [1, 1, 7, 2.5]}),
    box([6, 6.4, 8], [10, 13.4, 8], {'north': flame, 'south': flame}, 15, 45), box([8, 6.4, 6], [8, 13.4, 10], {'west': flame, 'east': flame}, 15, 45),
], parent='minecraft:block/block')

# Made of light and nothing else: two bright cords and two rungs to a block, whitest where they cross, with sparks going up.
grid('light_ladder', [
    '.gWg........gWg.',
    '.gWg...s....gWg.',
    '.gWYggggggggYWg.',
    '.yWWYYyyyyYYWWy.',
    '.gWYggggggggYWg.',
    '.gWg........gWg.',
    '.gWg....g...gWg.',
    '.yWg........gWy.',
    '.gWg........gWg.',
    '.gWg........gWg.',
    '.gWYggggggggYWg.',
    '.yWWYYyyyyYYWWy.',
    '.gWYggggggggYWg.',
    '.gWg.....s..gWg.',
    '.gWg........gWg.',
    '.yWg..g.....gWy.',
], {'g': 'e0a83c', 'y': 'ffd678', 'Y': 'fff0bc', 'W': 'fffdf0', 's': 'ffe9a0'})
whole = [0, 0, 16, 16]
model('light_ladder', [box([0.8, 0, 8], [15.2, 16, 8], {'north': whole, 'south': whole}, 15, 45), box([8, 0, 0.8], [8, 16, 15.2], {'west': whole, 'east': whole}, 15, 45)], ambientocclusion=False)
