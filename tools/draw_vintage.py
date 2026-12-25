#!/usr/bin/env python3
"""Draws what Netzach's grapes and vines need: knitted vine, the press and the vat, what stands in them, and the three things to carry."""
import random
from pathlib import Path
from PIL import Image

T = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures'


def grid(rows, key):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in key:
                h = key[c]
                im.putpixel((x, y), tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,))
    return im


def rgb(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def knitted():
    """Strands that go over and under one another, with holes you can nearly see through."""
    r = random.Random(7)
    im = Image.new('RGBA', (16, 16))
    dark, mid, light = ['262b1e', '2f3524'], ['47503a', '515a41', '3d4632'], ['6d7554', '7d8462']
    for x in range(16):
        for y in range(16):
            if r.random() < 0.86:
                im.putpixel((x, y), rgb(r.choice(dark)))
    for n, (sx, sy, dx, dy) in enumerate([(0, 2, 1, 0), (3, 0, 0, 1), (0, 7, 1, 0), (9, 0, 0, 1), (0, 12, 1, 0), (14, 0, 0, 1), (6, 0, 0, 1)]):
        w = 0
        for k in range(16):
            if k % 4 == 1:
                w = max(-1, min(1, w + r.choice((-1, 0, 1)))) if k < 13 else 0
            x, y = (sx + dx * k + dy * w) % 16, (sy + dy * k + dx * w) % 16
            under = (k + n * 3) % 8 < 2
            if under:
                continue
            im.putpixel((x, y), rgb(r.choice(light if (k + n) % 5 < 2 else mid)))
            im.putpixel(((x + dy) % 16, (y + dx) % 16), rgb(r.choice(mid)))
            im.putpixel(((x + 2 * dy) % 16, (y + 2 * dx) % 16), rgb('1b1f15'))
    for x, y in ((5, 4), (11, 9), (2, 14)):
        im.putpixel((x, y), rgb('8d7f58'))
        im.putpixel(((x + 1) % 16, y), rgb('6c6046'))
    return im


def boards(hoop):
    """Pale laurel staves, stained toward the bottom, held by hoops of green copper."""
    r = random.Random(3 if hoop else 4)
    im = Image.new('RGBA', (16, 16))
    wood = ['a39a78', '978d6c', 'ada584', '8d8464']
    for x in range(16):
        base = r.randrange(4)
        for y in range(16):
            c = rgb(wood[base if r.random() < 0.75 else r.randrange(4)])
            if x % 4 == 3:
                c = rgb('655d45')
            if y > 11 and r.random() < (y - 10) / 7:
                c = rgb(r.choice(('6b4350', '5b3745', '7a5058')))
            im.putpixel((x, y), c)
    for y0 in ((2, 9) if hoop else (13,)):
        for x in range(16):
            im.putpixel((x, y0), rgb(r.choice(('5fa58a', '6fb597', '58997f'))))
            im.putpixel((x, y0 + 1), rgb(r.choice(('3f7a66', '4a8a73'))))
        for x in (1, 9):
            im.putpixel((x, y0), rgb('a9d8c0'))
    return im


def heap():
    r = random.Random(5)
    im = Image.new('RGBA', (16, 16), rgb('2a1426'))
    for gy in range(6):
        for gx in range(6):
            x, y = gx * 3 + (gy % 2) - 1, gy * 3 - 1
            body, shine, shade = r.choice((('6b2f63', 'a56a9c', '45203f'), ('5a2a5e', '9561a0', '3a1b3e'), ('7a3a5c', 'b57a98', '4e2440')))
            for dx in range(3):
                for dy in range(3):
                    if 0 <= x + dx < 16 and 0 <= y + dy < 16 and (dx, dy) != (2, 2):
                        im.putpixel((x + dx, y + dy), rgb(shine if (dx, dy) == (0, 0) else shade if dx + dy >= 3 else body))
    for x, y in ((4, 6), (11, 3), (8, 12)):
        im.putpixel((x, y), rgb('7c8a4a'))
        im.putpixel((x + 1, y), rgb('5d6a38'))
    return im


def pool(colours, foam, share):
    r = random.Random(11)
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), rgb(colours[(x // 3 + y // 2 + r.randrange(2)) % len(colours)]))
            if r.random() < share:
                im.putpixel((x, y), rgb(r.choice(foam)))
    return im


def bottle(low, body, light):
    return grid(
        ['................', '......dccd......', '......dccd......', '.......gh.......', '.......gh.......', '......gwhg......', '.....gw..hg.....', '....gwllbbhg....', '....glbbbbbg....', '....glbbbbbg....', '....glbbbbsg....', '....gbbbbssg....', '.....gbsssg.....', '......gggg......', '................', '................'],
        {'d': '5a4630', 'c': '8a6e4a', 'g': '7f9aa6', 'w': 'e8f4f6', 'h': 'b6ccd4', 'b': body, 'l': light, 's': low})


GRAPES = ['.......ss.......', '......s..lll....', '......s.lLLml...', '......slLLmml...', '...pp.spp.mm....', '..pwPpPwPp......', '..pPPdpPPdpp....', '...ddpp.ddpwP...', '...ppwPppppPPd..', '...pwPdpwPdpd...', '...pPPdpPPd.....', '....dppddd......', '.....pwPp.......', '.....pPPd.......', '......dd........', '................']

if __name__ == '__main__':
    for name, im in {'vine_mat': knitted(), 'wine_press': boards(False), 'wine_vat': boards(True), 'grape_heap': heap(), 'must_top': pool(['7c3d5e', '87456a', '74375a'], ['c08aa4', 'b0789a'], 0.12), 'wine_top': pool(['4a1230', '551638', '40102b'], ['7d2f52'], 0.05)}.items():
        im.save(T / f'block/abyss/{name}.png')
    for name, im in {'grapes': grid(GRAPES, {'s': '6b5a3a', 'l': '4d6b35', 'L': '7fa04f', 'm': '5f8040', 'p': '5a2a5e', 'P': '7d3f7c', 'w': 'c79ac4', 'd': '3a1b3e'}), 'must': bottle('6a3050', '8d4a70', 'b57a98'), 'wine': bottle('380c24', '581538', '8a2d55')}.items():
        im.save(T / f'item/abyss/{name}.png')
    icon = Image.new('RGBA', (18, 18))
    cup = ['..................', '...oooooooooooo...', '...owwrrrrrrrro...', '...owrrrrrrrrdo...', '...orrrrrrrrrdo...', '....orrrrrrrdo....', '....orrrrrrrdo....', '.....orrrrrdo.....', '......orrrdo......', '.......orro.......', '........gg........', '........gg........', '........gh........', '........gh........', '......ggghhh......', '.....gggggghhh....', '..................', '..................']
    key = {'o': 'd6d9c8', 'w': 'c77a98', 'r': '7a2148', 'd': '531230', 'g': 'c2c6b2', 'h': '8f947e'}
    for y, row in enumerate(cup):
        for x, c in enumerate(row):
            if c in key:
                icon.putpixel((x, y), rgb(key[c]))
    icon.save(T / 'mob_effect/drunk.png')
