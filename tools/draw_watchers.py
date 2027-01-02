"""Inventory art for the Watcher's relics. Run from the repository root."""
from pathlib import Path

from PIL import Image


def draw(name, colours, rows):
    palette = {key: bytes.fromhex(rgb) for key, rgb in colours.items()}
    assert len(rows) == 16 and all(len(row) <= 16 for row in rows)
    image = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != '.':
                image.putpixel((x, y), (*palette[key], 255))
    image.save(Path('src/main/resources/assets/darktorch/textures/item/relic') / (name + '.png'))


draw('watchers_shard', dict(k='43352b', b='76684a', s='bdac83', p='e4d8b5',
                            w='fffade', g='e9b248', y='ffde82'), [
    '....k',
    '....wwkk',
    '....kpwwkk..w',
    '.....kwypskw',
    '......kwgwwwww',
    '.......kpykw',
    '........kwgsk',
    '........kwgsk',
    '........kpgbk',
    '.......kwysbk',
    '.......kpgbk',
    '......kwysbk',
    '.....kwgpbk',
    '....kwwpsk',
    '....kpkbk',
    '.....k.k',
])

draw('watchers_touch', dict(k='393641', d='615c69', s='898590', a='afadb1',
                            p='cfcdca', w='f4efe0'), [
    '.......kk',
    '....kk.kp...k',
    '....pk.kp..ak',
    '....pa.ap..ak',
    '....as.ap.sa..dk',
    '....as.aa.sd.ak',
    '....sa.aa.as.sk',
    '.kk.sapwaaassd',
    '.paaspwaaaasd',
    '..paawwsaassd',
    '...pasawassdk',
    '...kaaswassd',
    '....kaasssd',
    '.....kdsddk',
    '......dk.k',
    '.......k',
])

draw('followed_steps', dict(k='393641', d='615c69', a='afadb1', p='cfcdca',
                            f='888590', h='706d7b'), [
    '............f.f',
    '...........f...h',
    '...........fffh',
    '....p.a....ffhh',
    '....k..d....fh',
    '....ppak....h',
    '....aak.....hh',
    '....dk......hh',
    '.p..ak...f',
    'a.k.....h.f',
    'kpa....hfff',
    'kap....hffh',
    '.da.....hf',
    '..k......h',
    '.da.....hh',
    '.kk.....hh',
])
