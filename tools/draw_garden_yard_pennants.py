"""The seven schools' pennants, as items on a stick and as bare cloth to hang from a pole, and the top of a pole that flies several.
First draft by Opus, needs Astra review. Run from the repository root."""
import json
import random
from pathlib import Path

from PIL import Image

R = Path('src/main/resources/assets/darktorch')
# Cloth, its shade and its light, and the emblem's colour: all of them dyed by hand and faded since.
SCHOOLS = {
    1: ('hill, a leaf', 'a58a4b 7f6836 bfa665', '4a3a1e', ['....x..', '..xxx..', '.xxxxx.', '.xx.xx.', '.x.xxx.', '..xxx..', '.x.....']),
    2: ('pond, a fish', '557388 3f586b 6d8c9f', 'e3e2d6', ['.......', '..xx..x', '.xxxxxx', 'x.xxxx.', '.xxxxxx', '..xx..x', '.......']),
    3: ('night, a moon', '3f3a55 2c283e 565070', 'e3ddc4', ['..xxx..', '.xxx...', 'xxx....', 'xxx....', 'xxx...x', '.xxxxx.', '..xxx..']),
    4: ('rain, a drop', '7f9390 647673 99aca8', '26434a', ['...x...', '...x...', '..xxx..', '.xxxxx.', '.x.xxx.', '.xx.xx.', '..xxx..']),
    5: ('forge, an anvil', '8a4b38 6a3728 a3624c', 'efdcbc', ['.......', 'xxxxxxx', '.xxxxx.', '...x...', '...x...', '..xxx..', '.xxxxx.']),
    6: ('paper, a folded bird', 'd3ccb8 b0a993 e6e1d0', '4f5a72', ['x.....x', 'xx...xx', 'xxx.xxx', '.xxxxx.', '..xxx..', '...x...', '..x....']),
    7: ('old, two eyes and nothing else', '66705a 4c5543 7e8870', 'd2d0c2', ['.......', '.......', '.xx.xx.', '.xx.xx.', '.......', '.......', '.......'])}


def rgb(s): return [tuple(bytes.fromhex(h)) for h in s.split()]


def cloth(n, wide=13, high=11):
    """Swallow-tailed, stitched at the hoist, with the emblem where it hangs flattest."""
    name, tones, mark, rows = SCHOOLS[n]
    (mid, dark, light), (ink,), r = rgb(tones), rgb(mark), random.Random(n)
    im = Image.new('RGBA', (wide, high))
    for x in range(wide):
        for y in range(high):
            if x > wide - 4 and abs(y - high // 2) < x - wide + 4: continue
            c = light if y == 0 or x == 0 and y % 2 else dark if y == high - 1 or x in (0, wide - 4) and r.random() < 0.7 else mid
            im.putpixel((x, y), (*c, 255))
    for j, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch == 'x': im.putpixel((2 + i, 2 + j), (*ink, 255))
    return im


def save(im, name):
    out = R / 'textures' / f'{name}.png'
    out.parent.mkdir(parents=True, exist_ok=True)
    im.save(out)


def write(name, of):
    out = R / f'{name}.json'
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(of, indent=1) + '\n')


def main():
    wood = rgb('a17349 6d482b 875c38 d8b066')
    for n in SCHOOLS:
        flag, im = cloth(n), Image.new('RGBA', (16, 16))
        for y in range(16):
            im.putpixel((1, y), (*(wood[3] if y == 0 else wood[0]), 255))
            im.putpixel((2, y), (*(wood[3] if y == 0 else wood[1]), 255))
        im.alpha_composite(flag, (3, 1))
        name = f'garden_yard_pennant_{n}'
        save(im, f'item/{name}')
        write(f'models/item/{name}', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'darktorch:item/{name}'}})
        write(f'items/{name}', {'model': {'type': 'minecraft:model', 'model': f'darktorch:item/{name}'}})
        bare = Image.new('RGBA', (16, 16))
        bare.alpha_composite(flag, (0, 0))
        save(bare, f'block/{name}')
    # The pole's top: a bar right across the head of it, a knob to each end, and two cords to hang the cloths by.
    top = Image.new('RGBA', (16, 16))
    rows = ['................', '.yY..........yY.', 'yYYaaaaaaaaaaYYd', 'YYdbbbbbbbbbbYdd', '.dd.k..ab..k.dd.', '....k..ab..k....', '....k..ab..k....', '...kk..ab..kk...', '.......cb.......', '.......cb.......', '......kkkk......', '.......ab.......', '.......ab.......', '.......ab.......', '.......ab.......', '.......ab.......']
    tones = dict(zip('abcyYdk', rgb('a17349 6d482b 875c38 ecd08c c9a04f 8c6a2c 2f2a26')))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            assert len(row) == 16
            if ch != '.': top.putpixel((x, y), (*tones[ch], 255))
    save(top, 'block/garden_yard_pole_top')


if __name__ == '__main__':
    main()
