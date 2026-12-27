"""Draws the Scrip's stitched border, shown round the inventory slot it keeps. First draft by the Code thread. NEEDS ASTRA REVIEW.
Run with Python and Pillow from the repository root."""

from pathlib import Path

from PIL import Image

GUI = Path('src/main/resources/assets/darktorch/textures/gui/relic')


# Waxed linen thread run round the slot in a saddle stitch, two long and one gap, with a cross-stitch knotted at each corner.
# 18 by 18: the slot's own 16 and its rim. The middle is left clear so whatever is kept there shows.
def scrip_border():
    ink = {'t': 'd9b77a', 'T': 'f2dca6', 's': '6b4a26', 'k': '2a1c10'}
    rows = ('kTk.tT..tT..tT.kTk',
            'TsT.ss..ss..ss.TsT',
            'kTk............kTk',
            '..................',
            'ts..............st',
            'Ts..............sT',
            '..................',
            '..................',
            'ts..............st',
            'Ts..............sT',
            '..................',
            '..................',
            'ts..............st',
            'Ts..............sT',
            '..................',
            'kTk............kTk',
            'TsT.ss..ss..ss.TsT',
            'kTk.tT..tT..tT.kTk')
    im = Image.new('RGBA', (18, 18))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), (*bytes.fromhex(ink[ch]), 255))
    im.save(GUI / 'scrip_border.png')


if __name__ == '__main__':
    scrip_border()
