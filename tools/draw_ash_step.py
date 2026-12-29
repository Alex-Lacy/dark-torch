"""The prints of whoever is raced against on Keter's courses (KeterGames), and the empty ones that are yours to stand in.

The pictures are draw_items_astra_b.py's: a right foot, toes up. This cuts the models to them (a flat print, left and right)
and writes the item definitions the displays ask for. Run it again after a picture's outline changes.
"""
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch'

def runs(im):
    """Every stretch of drawn pixels in a row. What isn't drawn has to be left out of the model: it hides whatever lies level with it."""
    for y in range(16):
        x = 0
        while x < 16:
            if im.getpixel((x, y))[3]:
                start = x
                while x < 16 and im.getpixel((x, y))[3]:
                    x += 1
                yield start, x, y
            x += 1


def write(path, what):
    path = ROOT / path
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(what, indent=1) + '\n')


for name in ('ash_step', 'empty_step'):
    im = Image.open(ROOT / f'textures/item/{name}.png').convert('RGBA')
    for side in ('right', 'left'):
        elements = []
        for a, b, y in runs(im):
            at, uv = ((a, b), (a, b)) if side == 'right' else ((16 - b, 16 - a), (b, a))
            elements.append({'from': [at[0], 8, y], 'to': [at[1], 8, y + 1], 'shade': False, 'light_emission': 15,
                             'faces': {'up': {'uv': [uv[0], y, uv[1], y + 1], 'texture': '#print'}}})
        write(f'models/item/{name}_{side}.json', {'textures': {'particle': f'darktorch:item/{name}', 'print': f'darktorch:item/{name}'}, 'elements': elements})
        write(f'items/{name}_{side}.json', {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/{name}_{side}'}})
