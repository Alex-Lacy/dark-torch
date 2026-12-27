"""Draws the Unspent Charge, one of the first builds of 27 December. The three worn relics are in draw_first_relics.py.
Drawn by the Code thread, and preferred to Astra's own. Run with Python and Pillow from the repository root."""

from pathlib import Path

from PIL import Image

BLOCK = Path('src/main/resources/assets/darktorch/textures/block/relic')


def picture(path, rows, ink):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), (*bytes.fromhex(ink[ch]), 255))
    im.save(path)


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
    unspent_charge()
