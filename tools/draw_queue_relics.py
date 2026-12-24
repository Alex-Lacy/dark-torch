"""Placeholder inventory sprites for queued relics that have no drawing yet: the Talion, the Quality of Mercy and the
Omer. Sixteen rows of sixteen; a Visual pass replaces them.

Run from the repository root: python3 tools/draw_queue_relics.py
"""
from pathlib import Path
from PIL import Image

ITEM = Path('src/main/resources/assets/darktorch/textures/item/relic')

# '#' outline, '+' body, '*' highlight, 'c' cord.
SPRITES = {
    # A red glass eye on a cord.
    'talion': (['', '      cc', '     c  c', '    c    c', '   c      c', '   c      c', '    c    c', '     ####', '    #++++#', '   #+*++++#', '   #++##++#', '   #++##++#', '   #++++++#', '    #++++#', '     ####'],
               {'#': (90, 14, 20), '+': (196, 34, 44), '*': (255, 170, 170), 'c': (120, 96, 70)}),
    # A pale pendant drop on a fine chain.
    'quality_of_mercy': (['  c        c', '   c      c', '    c    c', '     c  c', '      cc', '      ##', '     #++#', '    #+*++#', '    #++++#', '   #++++++#', '   #++++++#', '    #++++#', '     ####'],
                         {'#': (110, 120, 160), '+': (214, 226, 255), '*': (255, 255, 255), 'c': (200, 190, 140)}),
    # A small clay measure, heaped white.
    'omer': (['', '', '', '    ++++++', '   +*+++*++', '  ##########', '  #++++++++#', '   #++++++#', '   #++++++#', '   #++++++#', '   #++++++#', '    ######'],
             {'#': (96, 58, 34), '+': (240, 236, 214), '*': (255, 255, 255)}),
}


def main():
    for name, (rows, colours) in SPRITES.items():
        im = Image.new('RGBA', (16, 16))
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in colours:
                    im.putpixel((x, y), colours[ch] + (255,))
        # The measure's body is clay below the heap.
        if name == 'omer':
            for y in range(6, 11):
                for x in range(3, 13):
                    if im.getpixel((x, y))[:3] == colours['+']:
                        im.putpixel((x, y), (170, 104, 62, 255))
        im.save(ITEM / f'{name}.png')


main()
