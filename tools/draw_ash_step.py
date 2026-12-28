"""The prints of whoever is raced against on Keter's courses (KeterGames), and the empty ones that are yours to stand in.

Dark ash to be seen on pale stone, with gold in it to be seen in the dark.
Writes the textures, the models (a flat print, left and right) and the item definitions the displays ask for.
"""
import json
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch'
# Right sole, toes up. The inner arch cuts away on the left.
SOLE = '''
................
.....agGga......
....gbcccbga....
...gcccbbbba....
...Gbbbbaabcg...
...abaabbccbG...
...gbbcccbbba...
....acbbbbag....
.....aaaaba.....
........aga.....
......aaaaa.....
.....accccb.....
.....gbbbbg.....
.....gaabag.....
......gGGa......
................'''.split()
ASH = {'a': (34, 30, 29), 'b': (62, 54, 49), 'c': (100, 89, 78)}
GOLD = {'g': (231, 166, 51), 'G': (255, 230, 136)}


def ash_step():
    im = Image.new('RGBA', (16, 16))
    ink = {**ASH, **GOLD}
    for y, row in enumerate(SOLE):
        for x, c in enumerate(row):
            if c != '.':
                im.putpixel((x, y), ink[c] + (255,))
    return im


def empty_step():
    """The same foot with nothing in it: a dark line, and a gold one inside that."""
    im = Image.new('RGBA', (16, 16))
    full = {(x, y) for y, row in enumerate(SOLE) for x, c in enumerate(row) if c != '.'}
    for x, y in full:
        out = {(x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)} - full
        for n in out:
            im.putpixel(n, ASH['a'] + (255,))
        if out:
            im.putpixel((x, y), GOLD['G' if y in (1, 7, 14) or x < 6 else 'g'] + (255,))
    return im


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


for name, im in (('ash_step', ash_step()), ('empty_step', empty_step())):
    im.save(ROOT / f'textures/item/{name}.png')
    for side in ('right', 'left'):
        elements = []
        for a, b, y in runs(im):
            at, uv = ((a, b), (a, b)) if side == 'right' else ((16 - b, 16 - a), (b, a))
            elements.append({'from': [at[0], 8, y], 'to': [at[1], 8, y + 1], 'shade': False, 'light_emission': 15,
                             'faces': {'up': {'uv': [uv[0], y, uv[1], y + 1], 'texture': '#print'}}})
        write(f'models/item/{name}_{side}.json', {'textures': {'particle': f'darktorch:item/{name}', 'print': f'darktorch:item/{name}'}, 'elements': elements})
        write(f'items/{name}_{side}.json', {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/{name}_{side}'}})
