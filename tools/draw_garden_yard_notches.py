"""One notch in the plinth's front for each gift up to twelve, and then the same again on its right side, its back and its left. Run after draw_garden_yard_small.py."""
import json
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch'
TEXTURES, MODELS = ROOT / 'textures/block', ROOT / 'models/block'
NAME = 'garden_yard_plinth'

bare = Image.open(TEXTURES / f'{NAME}_front_0.png').convert('RGBA')
full = Image.open(TEXTURES / f'{NAME}_front_12.png').convert('RGBA')


def cut(n):
    """Which pixels the first n notches take: six along the top edge, which show on top as well, and six in a row under them."""
    for i in range(n):
        x = 2 * (i % 6) + 1
        for y in ((0, 1, 9) if i < 6 else (2,)):
            if bare.getpixel((x, y)) != full.getpixel((x, y)):
                yield x, y


for n in range(1, 13):
    front, marks = bare.copy(), Image.new('RGBA', (16, 16))
    for p in cut(n):
        front.putpixel(p, full.getpixel(p))
        if p[1] < 9:
            marks.putpixel(p, full.getpixel(p))
    front.save(TEXTURES / f'{NAME}_front_{n}.png')
    marks.save(TEXTURES / f'{NAME}_marks_{n}.png')
    base = json.loads((MODELS / f'{NAME}_0.json').read_text())
    base['textures']['front'] = f'darktorch:block/{NAME}_front_{n}'
    (MODELS / f'{NAME}_{n}.json').write_text(json.dumps(base, indent=1) + '\n')
    # The right side of it, just clear of the lumps.
    (MODELS / f'{NAME}_marks_{n}.json').write_text(json.dumps({'ambientocclusion': False, 'textures': {'particle': f'darktorch:block/{NAME}_side', 'marks': f'darktorch:block/{NAME}_marks_{n}'},
        'elements': [{'from': [14.45, 0, 2], 'to': [14.45, 8, 14], 'faces': {'east': {'uv': [0, 0, 12, 8], 'texture': '#marks'}}}]}, indent=1) + '\n')

parts = []
for turn, way in enumerate(('north', 'east', 'south', 'west')):
    def put(model, notches, y):
        apply = {'model': f'darktorch:block/{NAME}_{model}'}
        if y % 360:
            apply['y'] = y % 360
        parts.append({'when': {'facing': way, 'notches': '|'.join(map(str, notches))}, 'apply': apply})
    for n in range(13):
        put(n, range(12, 49) if n == 12 else [n], 90 * turn)
    for side in range(1, 4):
        for n in range(1, 13):
            put(f'marks_{n}', range(12 * side + 12, 49) if n == 12 else [12 * side + n], 90 * (turn + side - 1))
(ROOT / f'blockstates/{NAME}.json').write_text(json.dumps({'multipart': parts}, indent=1) + '\n')
