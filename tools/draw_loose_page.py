#!/usr/bin/env python3
"""Draws a loose page of Hod's as it turns over in the air: written side, on the slant, edge on, and the blank back."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/particle'
KEY = {'w': 'e9dcbc', 'l': 'd8c79f', 'i': '6b5238', 'e': 'a58f66', 's': 'c2ae84'}
FRAMES = [
    ['.wwwwwe.', '.wiiiwl.', '.wwwwwl.', '.wiiwwl.', '.wiiiwl.', '.wwwwwl.', '.wiiwls.', '.lllss..'],
    ['........', '..wwwe..', '.wiiwl..', '.wwwwl..', '.wiiwl..', '..wwwls.', '..wiils.', '...lss..'],
    ['........', '........', '......we', '....wwls', '..wwls..', 'wwls....', 'ls......', '........'],
    ['..lwwwl.', '.lwwwwl.', '.lwwwwl.', '.lwwwwl.', '.lwwwls.', '.lwwwls.', '.swwwls.', '..lsss..'],
]
for n, rows in enumerate(FRAMES):
    im = Image.new('RGBA', (8, 8))
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in KEY:
                im.putpixel((x, y), tuple(bytes.fromhex(KEY[c])) + (255,))
    im.save(OUT / f'loose_page_{n}.png')
