#!/usr/bin/env python3
"""Draws what Netzach's grapes and vines need: knitted vine, the press and the vat, what stands in them, and the grapes. draw_items_astra_b.py draws what's made of them."""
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


GRAPES = ['.......ss.......', '......s..lll....', '......s.lLLml...', '......slLLmml...', '...pp.spp.mm....', '..pwPpPwPp......', '..pPPdpPPdpp....', '...ddpp.ddpwP...', '...ppwPppppPPd..', '...pwPdpwPdpd...', '...pPPdpPPd.....', '....dppddd......', '.....pwPp.......', '.....pPPd.......', '......dd........', '................']

if __name__ == '__main__':
    grid(GRAPES, {'s': '6b5a3a', 'l': '4d6b35', 'L': '7fa04f', 'm': '5f8040', 'p': '5a2a5e', 'P': '7d3f7c', 'w': 'c79ac4', 'd': '3a1b3e'}).save(T / 'item/abyss/grapes.png')
