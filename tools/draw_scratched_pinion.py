#!/usr/bin/env python3
"""Draws the Scratched Pinion: a broad ashen feather with a trail of marks cut into its vane, ending in a cross."""
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/item/abyss/scratched_pinion.png'
KEY = {'o': '6f6a6c', 'd': '96908f', 'm': 'b9b3ad', 'l': 'd8d3ca', 'w': 'eeeae0', 'q': 'a08a5c', 'Q': 'c9b27a', 'x': '3d2f33'}
ROWS = ['............ooo.',
        '..........oowwlo',
        '.........olwwxlo',
        '........olwxwxQo',
        '.......olwlwxQlo',
        '......olwxwxQxo.',
        '.....olwlwlQlmo.',
        '.....olwxlQlmo..',
        '....olwlwQlxmo..',
        '....olxlQlmmo...',
        '....olwQlxmo....',
        '....omQlmdo.....',
        '....oQmmdo......',
        '...qQodoo.......',
        '..qQ.o..........',
        '.qq.............']

im = Image.new('RGBA', (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row):
        if c in KEY:
            im.putpixel((x, y), tuple(bytes.fromhex(KEY[c])) + (255,))
im.save(OUT)
