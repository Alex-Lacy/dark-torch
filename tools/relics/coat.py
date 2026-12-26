"""The Coat of Many Colours: six quilted stripes, faded, and the whole of it in one colour after a blow. It has netherite's place on the
body and none of its look, so the cloth under it, which is all that mobs and armour stands show, is drawn here as well."""
import json

from PIL import Image

from sculpt import *
from worn import ROOT, Worn

# Dark to light: the look of steel, straw, fire, char, venom and lightning.
STRIPES = {'blade': '5c666f 8b96a0 b4bfc8 dbe2e8 ffffff', 'arrow': '6e5418 a08030 c8a848 e6cc72 f8ebaa', 'fire': '7a240c b8461a e8702a ff9a48 ffce80',
           'blast': '1c1a1a 302c2b 484341 635c59 827a75', 'poison': '1c4418 30702a 4c983a 74bc54 a8e084', 'lightning': '1a4c84 2e78bc 50a4e6 86ccfa d0f0ff'}
SIGNS = {'blade': '....# ...#. #.#.. .#... #.#..', 'arrow': '..### ...## ..#.# .#... #....', 'fire': '..#.. .##.. .#.## ##.## .###.', 'blast': '#.#.# .#.#. #.#.# .#.#. #.#.#',
         'poison': '..#.. ..#.. .###. ##.## .###.', 'lightning': '..##. .##.. ##### ..##. .##..'}
KINDS, GOLD = list(STRIPES), hexes('5a3a12 a86f1f e0a93a ffe28c')


def faded(c):
    """Years in a pit: every colour some way toward dust."""
    grey = sum(c) / 3
    return tuple(round(v * .66 + (grey * .5 + d * .5) * .34) for v, d in zip(c, (150, 136, 116)))


def quilt(only, high, gold=(), rough=.12, cord=(), opens=(), shift=0):
    """A stripe is under three pixels wide, puffed between its seams and stitched down every five."""
    def at(s):
        if s.face in ('top', 'bottom') and high: return None
        if s.face == 'front' and s.x in opens: return (34, 28, 30) if s.x == opens[0] else pick(GOLD, 2.4) if s.y % 5 == 2 and s.y < 20 else pick(hexes('2a2226 463a3a'), s.y % 2)
        if s.y in cord and s.face not in ('top', 'bottom'): return pick(hexes('3a2418 5e3c24 8a5c36 b48250'), 1.4 + s.light + 1.2 * ((s.round + s.y) % 3 == 0))
        i, y = (s.round + shift, s.y) if s.face not in ('top', 'bottom') else (s.x, s.y + 2)
        if y in gold: return pick(GOLD, 2 + s.light * .8 + .6 * ((i + y) % 2) + s.r.uniform(-rough, rough))
        n = i * 6 // 16
        first, last = (i - 1) * 6 // 16 != n, (i + 1) * 6 // 16 != n
        t = 2.2 + .7 * s.light + (.6 if first else -.7 if last else .3) - (.75 if y % 5 == 4 else -.3 if y % 5 == 1 else 0) + s.r.uniform(-rough, rough)
        if only: return pick(hexes(STRIPES[only]), t - .7 * (n % 2) + .3)
        return faded(pick(hexes(STRIPES[KINDS[n % 6]]), t))
    return at


for state in ('', *KINDS):
    w = Worn('coat_of_many_colours' + (f'/{state}' if state else ''), 131)
    w.on('body', (0, 0, 0), (-8, 0, -4, 16, 24, 8, quilt(state, False, cord=(20, 21), opens=(7, 8), shift=8), {'grow': 2.12}))
    w.on('body', (0, -.3, 0), (-5, -2, -4.6, 10, 3, 1, quilt(state, True, gold=(0,))), (-5, -3, 3.8, 10, 4, 1, quilt(state, True, gold=(0,))), (-6, -3, -4.6, 1, 4, 9, quilt(state, True, gold=(0,))), (5, -3, -4.6, 1, 4, 9, quilt(state, True, gold=(0,))))
    for k, side in ((-1, 'right'), (1, 'left')):
        x = -6 if k < 0 else -2
        w.on(f'{side}_arm', (0, 0, 0), (x, -4, -4, 8, 18, 8, quilt(state, False, gold=(16, 17)), {'grow': 2.12}), wide=True)
        # It's cut like a coat, open at the front, and its skirts go with the legs.
        w.on(f'{side}_leg', (0, -.6, 0), (-4, 0, -4, 8, 15, 8, quilt(state, True, gold=(13, 14)), {'grow': 1.9}), hem=2)
    # What it has met is sewn on the breast, for whoever can't tell by the colour.
    sign = SIGNS.get(state)
    if sign:
        n = w.on('body', (2.6, 3.4, -3.2), (-3.5, -3.5, -.5, 7, 7, 1, flat((238, 226, 196), 5)))
        w.paint(n, 0, 'front', 1, 1, sign.split(), {'#': hexes(STRIPES[state])[0]})


def under():
    """The cloth on whatever isn't a player: the game's own armour picture, sixty-four by thirty-two."""
    im = Image.new('RGBA', (64, 32))
    for x0, y0, w, h, d in ((16, 16, 8, 12, 4), (40, 16, 4, 9, 4)):
        for x in range(2 * (w + d)):
            for y in range(h):
                n = x * 6 // 8
                t = 2.4 - (y % 4 == 3) * .9 + (.5 if d <= x < d + w else -.3)
                im.putpixel((x0 + x, y0 + d + y), (*(pick(GOLD, 2) if y == h - 1 else faded(pick(hexes(STRIPES[KINDS[n % 6]]), t))), 255))
        for x in range(w):
            for y in range(d): im.putpixel((x0 + d + x, y0 + y), (*faded(pick(hexes(STRIPES[KINDS[x * 6 // 8 % 6]]), 3)), 255))
    im.save(ROOT / 'textures/entity/equipment/humanoid/coat_of_many_colours.png')
    (ROOT / 'equipment/coat_of_many_colours.json').write_text(json.dumps({'layers': {'humanoid': [{'texture': 'darktorch:coat_of_many_colours'}]}}, indent=1) + '\n')


under()
