"""
Draws Bellmetal, plain and banded: what Keter's fallen bell and trumpet are cast from. It is dull and dark, so that both stand out against the ash, and
nobody takes it for copper or gold. Run from the repository: python3 tools/draw_bellmetal.py
Also writes its block states, models, loot and names, from Halo Stone's.
"""
import json, re
from pathlib import Path
import draw_abyss_blocks as d

METAL = d.ramp('2f2e2b', '3d3b35', '4c4940', '5b574b', '6d6858', '8a8470')
VERDIGRIS = d.ramp('4a5f57', '5f7a6e')
RES = Path('src/main/resources')


def plain(seed=71):
    # Cast, so no grain: broad quiet tones, small pits, and green where water has sat.
    im = d.runs(METAL[2:5], seed, (34, 46, 20), (5, 6, 8, 10), thick=4)
    for k, (x, y) in enumerate(d.scatter(seed + 1, 3, 6)):
        d.put(im, x, y, METAL[1])
        d.put(im, x, y + 1, METAL[4])
    for x, y in d.scatter(seed + 2, 1, 6):
        for dx, dy, t in ((0, 0, 1), (1, 0, 0), (0, 1, 0), (0, 2, 0)): d.put(im, x + dx, y + dy, VERDIGRIS[t])
    return im


def banded():
    im = plain(75)
    for y, t in ((2, 5), (3, 4), (4, 1), (11, 5), (12, 4), (13, 0)):
        for x in range(16): d.put(im, x, y, METAL[t if (x * 5 + y) % 7 else max(0, t - 1)])
    # Letters between the bands, worn down to where they can't be read.
    for x0, rows in ((1, ('xx.', 'x.x', '.xx', 'x..')), (6, ('.x.', 'xxx', '.x.', 'x.x')), (11, ('x.x', 'xx.', 'x..', '.xx'))):
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c == 'x': d.put(im, x0 + x, 6 + y, METAL[5]); d.put(im, x0 + x, 7 + y, METAL[1])
    return im


if __name__ == '__main__':
    plain().save(d.OUT / 'bellmetal.png')
    banded().save(d.OUT / 'banded_bellmetal.png')
    for old, new in (('halo_stone', 'bellmetal'), ('halo_stone_stairs', 'bellmetal_stairs'), ('halo_stone_slab', 'bellmetal_slab')):
        for f in list(RES.rglob(f'{old}.json')) + list(RES.rglob(f'{old}_*.json')):
            rest = f.name[len(old):]
            if 'recipe' in f.parts or 'tags' in f.parts or not re.fullmatch(r'(_inner|_outer|_top|_double)?\.json', rest): continue
            text = f.read_text().replace('halo_stone', 'bellmetal')
            (f.parent / (new + rest)).write_text(text)
            if new == 'bellmetal': (f.parent / ('banded_bellmetal' + rest)).write_text(text.replace('bellmetal', 'banded_bellmetal'))
    ids = ['darktorch:' + n for n in ('bellmetal', 'banded_bellmetal', 'bellmetal_stairs', 'bellmetal_slab')]
    for path, of in (('darktorch/tags/block/abyss/mineable_pickaxe', ids), *((f'minecraft/tags/{k}/{t}', [f'darktorch:bellmetal_{one}']) for k in ('block', 'item') for t, one in (('stairs', 'stairs'), ('slabs', 'slab')))):
        p = RES / f'data/{path}.json'
        p.write_text(json.dumps({'values': sorted(set(json.loads(p.read_text())['values']) | set(of))}, indent=1) + '\n')
    lang = RES / 'assets/darktorch_abyss/lang/en_us.json'
    text = lang.read_text()
    new = {'bellmetal': 'Bellmetal', 'banded_bellmetal': 'Banded Bellmetal', 'bellmetal_stairs': 'Bellmetal Stairs', 'bellmetal_slab': 'Bellmetal Slab'}
    text = text.replace('{\n', '{\n' + ''.join(f' "block.darktorch.{k}": "{v}",\n' for k, v in new.items() if f'"block.darktorch.{k}"' not in text), 1)
    json.loads(text)
    lang.write_text(text)
