"""Draws the relic panel's empty-slot pictures and tab, and the textures of relics worn on the body.

Run from the repository root: python3 tools/draw_relic_screen.py
"""
from pathlib import Path
import random
from PIL import Image

ASSETS = Path('src/main/resources/assets/darktorch/textures')
GUI, WORN = ASSETS / 'gui/relic', ASSETS / 'entity/relic'
ITEM, BLOCK = ASSETS / 'item/relic', ASSETS / 'block/abyss'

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
    # Dull old metal: a rubbed, lit upper edge, a darker band below it, and shadow inside the ring.
    im = Image.new('RGBA', (32, 16), (58, 51, 46, 255))
    rim, band, nick = (196, 176, 128), (124, 110, 86), (88, 78, 64)
    # Where the outer face of each side starts (WornRelics.crownShape): front, back, and both flanks.
    for x0, x1, y in ((0, 11, 0), (10, 21, 2), (0, 9, 13)):
        for x in range(x0, x1):
            im.putpixel((x, y), rim + (255,) if rng.random() < 0.8 else band + (255,))
            im.putpixel((x, y + 1), nick + (255,) if x % 4 == 1 else band + (255,))
    for y in range(4, 14):
        im.putpixel((9, y), rim + (255,))
    # The points: bright at the tip, dull where they join the band.
    for y, c in zip(range(4, 8), ((224, 206, 156), (196, 176, 128), (142, 126, 98), (100, 88, 72))):
        for x in range(20, 24):
            im.putpixel((x, y), c + (255,))
    im.save(WORN / 'hollow_crown.png')
    # The same metal for the crown lying in the world: rows run down from the lit rim, and column 14 is a point.
    im = Image.new('RGBA', (16, 16), band + (255,))
    for x in range(16):
        for y in range(16):
            im.putpixel((x, y), (rim if y % 14 == 0 else nick if (x * 5 + y * 3) % 11 == 0 else band) + (255,))
    for y, c in enumerate(((224, 206, 156), (196, 176, 128), (142, 126, 98), (100, 88, 72))):
        im.putpixel((14, y), c + (255,))
    im.save(ITEM / 'hollow_crown_metal.png')
    # An Ember Seed lying in burnt ground: the seed as drawn, with its dust swapped for scorched stone.
    seed, dust, burnt = (Image.open(BLOCK / f'{n}.png').convert('RGBA') for n in ('ember_seed', 'star_dust', 'scorched_sagestone'))
    for y in range(16):
        for x in range(16):
            r, g, b, _ = seed.getpixel((x, y))
            if r > b + 12:
                burnt.putpixel((x, y), (r, g, b, 255))
    burnt.save(BLOCK / 'ember_seed_scorched.png')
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
