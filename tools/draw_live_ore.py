"""Live ore: the ore it is, with the storm's charge crawling over it. Needs Astra review.

    python3 tools/draw_live_ore.py        from the repository root
"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path('src/main/resources/assets/darktorch')
ORES = 'coal iron copper redstone gold lapis diamond emerald'.split()
FRAMES = 12
CORE, EDGE, FAINT = (236, 250, 255, 255), (108, 190, 255, 255), (52, 104, 220, 255)


def bolt(r, a, b):
    """A crooked line of dots from one place to another."""
    x, y = a
    out = [(x, y)]
    while (x, y) != b:
        dx, dy = b[0] - x, b[1] - y
        if r.random() < .22: x, y = x + r.choice((-1, 0, 1)), y + r.choice((-1, 0, 1))
        elif abs(dx) > abs(dy) or dy == 0 and dx: x += (dx > 0) - (dx < 0)
        else: y += (dy > 0) - (dy < 0)
        x, y = min(15, max(0, x)), min(15, max(0, y))
        out.append((x, y))
        if len(out) > 60: break
    return out


def charge():
    r = random.Random(9)
    sheet = Image.new('RGBA', (16, 16 * FRAMES))
    # A bolt runs along one crack and then another, and the next one glimmers before it goes.
    ways = [bolt(r, (0, 4), (15, 11)), bolt(r, (11, 0), (3, 15)), bolt(r, (0, 13), (9, 8)), bolt(r, (15, 3), (7, 6))]
    for f in range(FRAMES):
        px = {}
        for p in ways[(f // 3 + 1) % len(ways)][::2]: px[p] = FAINT
        lit = ways[f // 3 % len(ways)]
        k = f % 3
        part = lit[:max(2, len(lit) * (k + 1) // 2)] if k < 2 else lit[len(lit) // 2:]
        for x, y in part:
            q = (x, y + 1)
            if y < 15 and px.get(q) != CORE: px[q] = EDGE
            px[x, y] = CORE
        for (x, y), c in px.items(): sheet.putpixel((x, y + 16 * f), c)
    out = ROOT / 'textures/block/live_charge.png'
    sheet.save(out)
    Path(str(out) + '.mcmeta').write_text(json.dumps({'animation': {'frametime': 2, 'frames': [0, 1, 2, {'index': 2, 'time': 5}, 3, 4, 5, {'index': 5, 'time': 9}, 6, 7, 8, {'index': 8, 'time': 3}, 9, 10, 11, {'index': 11, 'time': 12}]}}, indent=1) + '\n')


charge()
sides = lambda t, **more: {d: {'texture': t, 'cullface': d, **more} for d in ('down', 'up', 'north', 'south', 'west', 'east')}
(ROOT / 'models/block/live_ore.json').write_text(json.dumps({
    'parent': 'block/block', 'textures': {'particle': '#ore', 'charge': 'darktorch:block/live_charge'},
    'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': sides('#ore')},
                 {'from': [0, 0, 0], 'to': [16, 16, 16], 'light_emission': 15, 'shade': False, 'faces': sides('#charge')}]}, indent=1) + '\n')
for o in ORES:
    (ROOT / f'models/block/live_{o}_ore.json').write_text(json.dumps({'parent': 'darktorch:block/live_ore', 'textures': {'ore': f'minecraft:block/deepslate_{o}_ore'}}, indent=1) + '\n')
(ROOT / 'blockstates/live_ore.json').write_text(json.dumps({'variants': {f'ore={o}': {'model': f'darktorch:block/live_{o}_ore'} for o in ORES}}, indent=1) + '\n')
