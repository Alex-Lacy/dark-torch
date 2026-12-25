"""Draws the Fletcher's Pattern's three arrows, in the hand and in flight, the Mile-a-Minute vine, and the
gold leaf that points to the King of the Wood. Run from the repository root
with Python and Pillow."""
import json
from pathlib import Path

from PIL import Image

ASSETS = Path('src/main/resources/assets/darktorch')
ITEMS, FLYING, BLOCKS, MODELS = ASSETS / 'textures/item/relic', ASSETS / 'textures/entity/projectiles', ASSETS / 'textures/block/relic', ASSETS / 'models/block/relic'


def rgb(h):
    return (*bytes.fromhex(h), 255)


def grid(rows, key, size=16):
    im = Image.new('RGBA', (size, size))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), rgb(key[ch]))
    return im


# ---- In the hand ----

PINNING = dict(o='15171b', k='2b2f36', i='565e69', l='8d97a3', w='d2dae0', s='6b5233', d='32251a', f='4a3f52', g='6f617a')
SPLITTING = dict(o='17130f', d='3a2a19', s='7a5a33', l='b08a52', c='d8c9a0', e='8f7f5a', k='2c2f33', i='565b61', w='a3aab0', f='a8352c', g='6d1f1d', h='d06a4c')
LAMP = dict(o='5a3208', d='32251a', s='7a5a33', a='b8740f', y='f0b429', Y='ffe169', W='fffbe0', f='d9d2bd', g='9d927a', h='c98a1c')
HAND = {
    # Two pairs of barbs, swept back, and a link of chain round the shaft.
    'pinning_arrow': ([
        '................',
        '..........lio.wo',
        '.........lo.lwwo',
        '........io.liwo.',
        '..........diloio',
        '.......li.sdo.io',
        '......io.sdo..ko',
        '........sdlio...',
        '......lldo.ko...',
        '.....l.sdl.o....',
        '.....osdio......',
        '..fg.sdlo.......',
        '.fgfsdo.........',
        '.gfgfo..........',
        '..ogfgo.........',
        '...ogo..........'], PINNING),
    # Three thin shafts laid together, bound twice, each with a flint of its own.
    'splitting_arrow': ([
        '..........wo....',
        '.........wio..wo',
        '.........lk..wio',
        '........ls..lik.',
        '.......lsd.lskwo',
        '......lsecls.wio',
        '.....lsdcels.lk.',
        '....lsdlecc.ls..',
        '...cesls.celsd..',
        '..hcelsd.lsdo...',
        '.hfgcecelsdo....',
        '.fgohfcelso.....',
        '..o.fgocco......',
        '...hfo.hf.......',
        '....o.hfgo......',
        '.......oo.......'], SPLITTING),
    # A lump of honeycomb wax with the glowstone shining through it.
    'lamp_arrow': ([
        '..........yyy...',
        '........yyYYYy..',
        '.........YYWWYy.',
        '........yYWWWYyo',
        '........yYWWWYao',
        '........hyYWYyao',
        '.........ayyyao.',
        '.......shaaaoo..',
        '......sdo.oo....',
        '.....sdo........',
        '....sdo.........',
        '.gf.do..........',
        '.ffgfo..........',
        '.gfffgo.........',
        '..ofgfo.........',
        '...ooo..........'], LAMP),
}
for name, (rows, key) in HAND.items():
    grid(rows, key).save(ITEMS / f'{name}.png')

# ---- In flight: seen from the side, tail to the left; the same again the other way round; and the feathers from behind ----

FLIGHT = {
    'pinning_arrow': (['f.f......l..l...', '.gff......li.li.', 'gsdlsdsslsdkliww', '.gff......ki.ko.', 'f.g......k..k...'], PINNING, 'fs'),
    'splitting_arrow': (['hf............w.', '.fllcellllecllik', 'fgssecssssceswiw', '.fddcedddedcdkik', 'fg............k.'], SPLITTING, 'hl'),
    'lamp_arrow': (['ff..........yy..', '.gff.......yYYy.', 'fgsdssdssdhYWWYy', '.gff.......aYYy.', 'gg..........aa..'], LAMP, 'fs'),
}
FLYING.mkdir(parents=True, exist_ok=True)
for name, (rows, key, (feather, shaft)) in FLIGHT.items():
    im = Image.new('RGBA', (32, 32))
    side = grid(rows, key).crop((0, 0, 16, 5))
    im.paste(side, (0, 0))
    im.paste(side.transpose(Image.FLIP_LEFT_RIGHT), (16, 0))
    for at in (0, 5):
        for k in range(5):
            for x, y in ((at + k, 7), (at + 2, 5 + k)):
                im.putpixel((x, y), rgb(key[feather if k % 4 else 'g']))
        im.putpixel((at + 2, 7), rgb(key[shaft]))
    im.save(FLYING / f'{name}.png')

# ---- The vine: leaves in threes, laid over each other like tiles, and a hairy stem with runners that reach out of the block ----

LIVE = dict(o='14350c', d='1f5a10', m='2f8a14', l='4cc21c', h='86ee3a', y='c9ff78', s='5a4a1c', t='8a7430', p='8b3fa0', q='c878d8')
DRY = dict(o='4a3818', d='7a5e2a', m='a5823e', l='c8a458', h='e2c47c', y='f3e0a8', s='4c3b1e', t='78602f', p='8f6f3a', q='b8965a')
THICK = [
    'dmlhm.odmlhmdood',
    'mlhyhmdmlhylmdom',
    'lhylmdodmlhhlmdm',
    'mlmdo.dodmlmdodl',
    'odohmdlhmoddolhm',
    '.dlhhlmhylmdmlhy',
    'dmlyhmdlhyhlmdml',
    'odmlmdodmlhmdood',
    'mlhmdo.oddmdodml',
    'lhylmdlhmdodmlhy',
    'mhhlmdmhylmdlhyh',
    'dmlmdodmlhhmodml',
    'odmdlhmodmlmd.od',
    'dodmlhylmdodmlhm',
    'mdodmlhhlmdmlhyl',
    'lmd.odmlmdodmlhh',
]
RUNNER = [
    '...lh......dm...',
    '..mlhl.s..dmlh..',
    '..dml.st..mlhyl.',
    '...ds.s.t..dls..',
    '.lh..sts..ts....',
    'mlhlt.s.stt..lm.',
    'dmld.ts.ss..lhyl',
    '.dq..ss.t.t.dmld',
    '..pq.tss.ss..d..',
    '.qpp..s.ts......',
    '..p..tst.s.lhl..',
    '.lm..s.s.tmlyhm.',
    'lhym.st.ss.dmld.',
    'mlhltts.s...d...',
    '.dm..s.ts.......',
    '.....st.s.......',
]
for name, key in (('kudzu', LIVE), ('kudzu_dry', DRY)):
    grid(THICK, key).save(BLOCKS / f'{name}.png')
    runner = RUNNER if name == 'kudzu' else [r.replace('q', '.').replace('p', 's') for r in RUNNER]
    grid(runner, key).save(BLOCKS / f'{name}_runner.png')
    sides = ('north', 'south', 'west', 'east')
    lump = {f: {'uv': [0.6, 0, 15.4, 16], 'texture': '#leaves'} for f in sides} | {f: {'uv': [0.6, 0.6, 15.4, 15.4], 'texture': '#leaves'} for f in ('up', 'down')}
    cross = [{'from': [-1.6, 0, 8], 'to': [17.6, 16, 8], 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': a}, 'shade': False,
              'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#runner'} for f in ('north', 'south')}} for a in (45, -45)]
    # Leaves that stand off each side, so that its edge is never a straight line.
    out = [{'from': [0, 0, z], 'to': [16, 16, z], 'faces': {f: {'uv': uv, 'texture': '#runner'} for f, uv in (('north', [16, 0, 0, 16]), ('south', [0, 0, 16, 16]))}} for z in (-0.4, 16.4)]
    out += [{'from': [x, 0, 0], 'to': [x, 16, 16], 'faces': {f: {'uv': uv, 'texture': '#runner'} for f, uv in (('west', [0, 0, 16, 16]), ('east', [16, 0, 0, 16]))}} for x in (-0.4, 16.4)]
    out += [{'from': [0, 16.4, 0], 'to': [16, 16.4, 16], 'faces': {f: {'uv': [0, 0, 16, 16], 'texture': '#runner'} for f in ('up', 'down')}}]
    (MODELS / f'{name}.json').write_text(json.dumps({'render_type': 'minecraft:cutout', 'textures': {'leaves': f'darktorch:block/relic/{name}', 'runner': f'darktorch:block/relic/{name}_runner', 'particle': f'darktorch:block/relic/{name}'},
                                                     'elements': [{'from': [0.6, 0, 0.6], 'to': [15.4, 16, 15.4], 'faces': lump}] + cross + out}, indent=1) + '\n')

# ---- The leaf at the edge of the screen: an oak leaf of beaten gold, its tip toward the king ----

grid([
    '.......oo.......',
    '......oWyo......',
    '......oYho......',
    '.....oWyhao.....',
    '...ooYYyhhaoo...',
    '..oWYyyyhhhhao..',
    '..oyyyyyhhhhao..',
    '...oohYyhhaoo...',
    '....oWYyhhao....',
    '..ooYyYyhhhaoo..',
    '.oWYyyyyhhhhhao.',
    '.oyyhyyyhhhhaao.',
    '..oooahyhaaooo..',
    '.....ooyhoo.....',
    '.......yo.......',
    '......oho.......'], dict(o='4a2f0c', a='8a5c18', h='bd8a2a', y='e6b944', Y='fbe07e', W='fff8cf')).save(ASSETS / 'textures/gui/relic/gold_leaf.png')
