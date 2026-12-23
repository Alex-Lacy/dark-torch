"""Draws the relic panel's empty-slot pictures and tab, and the textures of relics worn on the body.

Run from the repository root: python3 tools/draw_relic_screen.py
"""
from pathlib import Path
import random
from PIL import Image

ASSETS = Path('src/main/resources/assets/darktorch/textures')
GUI, WORN = ASSETS / 'gui/relic', ASSETS / 'entity/relic'

# Sixteen rows of sixteen: '#' is the shape, '+' a lighter inside.
SHAPES = {
    'head': ['', '', '', '', '  #    #    #', '  ##  ###  ##', '  #+##+++##+#', '  #+++++++++#', '  #+++++++++#', '  ###########', '  #+++++++++#', '  ###########'],
    'face': ['', '', '   #########', '  #+++++++++#', '  #+++++++++#', '  #+###+###+#', '  #+###+###+#', '  #+++++++++#', '  #++++#++++#', '   #+++++++#', '   #++###++#', '    #+++++#', '     #####'],
    'eye': ['', '', '', '', '     #####', '   ##+++++##', '  #+++###+++#', ' #+++##+##+++#', ' #+++#+++#+++#', ' #+++##+##+++#', '  #+++###+++#', '   ##+++++##', '     #####'],
    'necklace': ['', '', '  #         #', '  #         #', '  #         #', '   #       #', '   #       #', '    #     #', '     #   #', '      ###', '      #+#', '     #+++#', '     #+++#', '      ###'],
    'back': ['', '', '     #####', '    #+++++#', '    #+++++#', '   #+++++++#', '   #+++++++#', '   #++#+#++#', '  #+++#+#+++#', '  #++#+++#++#', '  #++#+++#++#', '  #++#+++#++#', '  ###########'],
    'belt': ['', '', '', '', '', '', ' #############', ' #+++####++++#', ' #+++#++#++++#', ' #+++#++#++++#', ' #+++####++++#', ' #############'],
    'feet': ['', '', '     ####', '     #++#', '     #++#', '     #++#', '     #++#', '     #++##', '     #++++##', '     #++++++#', '     #++++++#', '     ########'],
    'bracelet': ['', '', '', '', '    #######', '  ##+++++++##', ' #++#######++#', ' #+#       #+#', ' #++#######++#', ' ##+++++++++##', '  ##+++++++##', '    #######'],
    'hands': ['', '', '     # # #', '    #+#+#+#', '    #+#+#+#', '    #+#+#+#', '  # #+++++#', ' #+##+++++#', ' #++++++++#', '  #+++++++#', '   #+++++#', '    #++++#', '    ######'],
    'ring': ['', '', '      ###', '     #+++#', '      #+#', '    #######', '   ##     ##', '   #       #', '   #       #', '   #       #', '   ##     ##', '    #######', '      ###'],
    'charm': ['', '', '       #', '      # #', '       #', '     #####', '    #+++++#', '   #+++#+++#', '   #++#+#++#', '   #+++#+++#', '    #+++++#', '     #+++#', '      ###'],
}


def shapes():
    GUI.mkdir(parents=True, exist_ok=True)
    for name, rows in SHAPES.items():
        im = Image.new('RGBA', (16, 16))
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c != ' ':
                    im.putpixel((x + 1 if len(max(rows, key=len)) < 14 else x, y + 1), (86, 86, 86, 255) if c == '#' else (120, 120, 120, 255))
        im.save(GUI / f'{name}.png')
    # The tab: a crown over an open eye.
    im = Image.new('RGBA', (9, 10))
    for y, row in enumerate(['#   #   #', '##  #  ##', '#+###+#+#', '#+++++++#', '#########', '', '  #####', ' #+###+#', '#++# #++#', ' #######']):
        for x, c in enumerate(row):
            if c != ' ':
                im.putpixel((x, y), (74, 54, 24, 255) if c == '#' else (226, 178, 84, 255))
    im.save(GUI / 'tab.png')


def worn():
    WORN.mkdir(parents=True, exist_ok=True)
    rng = random.Random(5)
    # Dull old metal, rubbed bright along the top edge.
    im = Image.new('RGBA', (32, 16))
    for y in range(16):
        for x in range(32):
            base = rng.choice([(122, 112, 92), (108, 98, 82), (134, 122, 98), (96, 88, 74)])
            if y in (0, 1, 4) and rng.random() < 0.5:
                base = (164, 148, 112)
            im.putpixel((x, y), base + (255,))
    im.save(WORN / 'hollow_crown.png')
    # The veil: thin black cloth, close-woven at the brow, thinner toward the hem, which is torn.
    im = Image.new('RGBA', (32, 32))
    hem = [rng.randint(0, 3) for _ in range(32)]
    for x in range(32):
        for y in range(8):
            if 8 <= x < 16:
                im.putpixel((x, y), (20, 18, 26, 245))
        for y in range(8, 19):
            front = 8 <= x < 16
            back = x >= 24
            edge = 19 - hem[x] - (0 if front else 3)
            if y >= edge:
                continue
            fold = (x % 3 == 0)
            c = 30 if fold else 20
            alpha = 235 if y < 10 else (150 if front else 200) + (30 if fold else 0)
            if y == 9:
                c = 58
            im.putpixel((x, y), (c, c - 2, c + 8, 245 if back else alpha))
    im.save(WORN / 'mourners_veil.png')


shapes()
worn()
