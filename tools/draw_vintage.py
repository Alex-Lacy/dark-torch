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


def bottle(low, body, light):
    return grid(
        ['................', '......dccd......', '......dccd......', '.......gh.......', '.......gh.......', '......gwhg......', '.....gw..hg.....', '....gwllbbhg....', '....glbbbbbg....', '....glbbbbbg....', '....glbbbbsg....', '....gbbbbssg....', '.....gbsssg.....', '......gggg......', '................', '................'],
        {'d': '5a4630', 'c': '8a6e4a', 'g': '7f9aa6', 'w': 'e8f4f6', 'h': 'b6ccd4', 'b': body, 'l': light, 's': low})


GRAPES = ['.......ss.......', '......s..lll....', '......s.lLLml...', '......slLLmml...', '...pp.spp.mm....', '..pwPpPwPp......', '..pPPdpPPdpp....', '...ddpp.ddpwP...', '...ppwPppppPPd..', '...pwPdpwPdpd...', '...pPPdpPPd.....', '....dppddd......', '.....pwPp.......', '.....pPPd.......', '......dd........', '................']

if __name__ == '__main__':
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
