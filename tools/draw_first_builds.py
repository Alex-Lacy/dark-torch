"""First-draft pictures for the first builds of 27 December: the Mustard Seed, Og's Measure, the Scrip and the Unspent Charge.
Drawn by the Code thread. NEEDS ASTRA REVIEW: these are first drafts, not finished art. Run with Python and Pillow from the repository root."""

from pathlib import Path

from PIL import Image

ITEM = Path('src/main/resources/assets/darktorch/textures/item/relic')
BLOCK = Path('src/main/resources/assets/darktorch/textures/block/relic')


def picture(path, rows, ink):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), (*bytes.fromhex(ink[ch]), 255))
    im.save(path)


# A single seed in a glass bead, hung on a cord. The glass catches the light top left; the seed is small and gold.
def mustard_seed():
    ink = {'k': '1d2a2e', 'c': '6b4a2a', 'C': '9a7344', 'g': '5f8c94', 'G': '8fc0c6', 'h': 'd8f2f2', 'H': 'ffffff',
           'n': '3f6168', 's': 'e8b23a', 'S': 'fff0a0', 'a': '9c6a1e'}
    rows = ('.......kk.......',
            '......kCck......',
            '.....kc..ck.....',
            '.....kc..ck.....',
            '......kCck......',
            '.....kkkkkk.....',
            '....kHhGGggk....',
            '...khHGGGGgnk...',
            '...khGGsSGgnk...',
            '...kGGssaGgnk...',
            '...kGGGaaggnk...',
            '...kgGGGggnnk...',
            '....kgggnnnk....',
            '.....kknnkk.....',
            '.......kk.......',
            '................')
    picture(ITEM / 'mustard_seed.png', rows, ink)


# Thick iron knuckle-bands: four rings joined, a grip bar under them, rivets catching the light.
def ogs_measure():
    ink = {'k': '111418', 'd': '2e343c', 'm': '4f5965', 'w': '7a8794', 'W': 'a9b4bd', 'H': 'dbe2e6', 'r': '8a5a2a', 'R': 'c99349'}
    rows = ('................',
            '................',
            '..kkk.kkk.kkk...',
            '.kWHWkWHWkWHWk..',
            '.kWdWkWdWkWdWkk.',
            '.kmdmkmdmkmdmWk.',
            '.kwmwkwmwkwmwdk.',
            '.kkwwwwwwwwwwmk.',
            '..kmmRmmmmRmmmk.',
            '..kmmrmmmmrmmdk.',
            '..kdmmmmmmmmddk.',
            '...kdddddddddk..',
            '....kkkkkkkkk...',
            '................',
            '................',
            '................')
    picture(ITEM / 'ogs_measure.png', rows, ink)


# A small leather pouch, its flap stitched shut, on a loop of strap for the belt.
def scrip():
    ink = {'k': '1e130a', 'd': '4a2f18', 'm': '6d4327', 'l': '93613a', 'L': 'b98555', 'H': 'd9ab78', 't': 'e6d3a8', 's': '3a2412'}
    rows = ('................',
            '.....kkkkkk.....',
            '.....ks..sk.....',
            '....kkkkkkkk....',
            '...kHLLLLLLlk...',
            '..kLLtLtLtLlmk..',
            '..kLlllllllmmk..',
            '..kkdddddddddk..',
            '..klLLLLLlllmk..',
            '..kLLLLLllllmk..',
            '..kLtLLLlllmmk..',
            '..klLLlllllmmk..',
            '..kllllllmmmdk..',
            '..kmmmmmmmmddk..',
            '...kkkkkkkkkk...',
            '................')
    picture(ITEM / 'scrip.png', rows, ink)


# TNT bound in iron: red charges between an iron strap top and bottom and one up the middle, riveted.
def unspent_charge():
    ink = {'k': '15171b', 'i': '3a4049', 'I': '5c6570', 'W': '8e98a3', 'r': '6e1a14', 'R': '9e2a20', 'P': 'c4463a', 'p': 'e07a62',
           'b': 'a07850', 'v': 'b9b2a4'}
    side = ('kkkkkkkkkkkkkkkk',
            'IWIIIIIiiIIIIIWi',
            'iiiiiiiiiiiiiiik',
            'RPRrRPRiiRPRrRPR',
            'RPRrRPRIiRPRrRPR',
            'RpRrRpRIiRpRrRpR',
            'RPRrRPRIiRPRrRPR',
            'RPRrRPRWiRPRrRPR',
            'RPRrRPRIiRPRrRPR',
            'RPRrRPRIiRPRrRPR',
            'RPRrRPRIiRPRrRPR',
            'RPRrRPRIiRPRrRPR',
            'rRrrrRriirRrrrRr',
            'IWIIIIIiiIIIIIWi',
            'iiiiiiiiiiiiiiik',
            'kkkkkkkkkkkkkkkk')
    picture(BLOCK / 'unspent_charge_side.png', side, ink)
    top = ('kkkkkkkkkkkkkkkk',
           'kIIIIIIiiIIIIIIk',
           'kIWIIIIiiIIIIWIk',
           'kIIRRRRiiRRRRIIk',
           'kIIRPPRiiRPPRIIk',
           'kIIRPRRiiRRPRIIk',
           'kIIRRRbbbbRRRIIk',
           'kiiiiibvvbiiiiik',
           'kiiiiibvkbiiiiik',
           'kIIRRRbbbbRRRIIk',
           'kIIRPRRiiRRPRIIk',
           'kIIRPPRiiRPPRIIk',
           'kIIRRRRiiRRRRIIk',
           'kIWIIIIiiIIIIWIk',
           'kIIIIIIiiIIIIIIk',
           'kkkkkkkkkkkkkkkk')
    picture(BLOCK / 'unspent_charge_top.png', top, ink)
    bottom = ('kkkkkkkkkkkkkkkk',
              'kiiiiiiiiiiiiiik',
              'kiWiiiiiiiiiiWik',
              'kiiIIIIiiIIIIiik',
              'kiiIiiiiiiiiIiik',
              'kiiIiiiiiiiiIiik',
              'kiiIiiiiiiiiIiik',
              'kiiiiiiiiiiiiiik',
              'kiiiiiiiiiiiiiik',
              'kiiIiiiiiiiiIiik',
              'kiiIiiiiiiiiIiik',
              'kiiIiiiiiiiiIiik',
              'kiiIIIIiiIIIIiik',
              'kiWiiiiiiiiiiWik',
              'kiiiiiiiiiiiiiik',
              'kkkkkkkkkkkkkkkk')
    picture(BLOCK / 'unspent_charge_bottom.png', bottom, ink)


if __name__ == '__main__':
    for draw in (mustard_seed, ogs_measure, scrip, unspent_charge):
        draw()
