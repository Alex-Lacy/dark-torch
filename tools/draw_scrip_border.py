"""Draws the Scrip's stitched border, shown round the inventory slot it keeps.
Run with Python and Pillow from the repository root."""

from pathlib import Path

from PIL import Image

GUI = Path('src/main/resources/assets/darktorch/textures/gui/relic')


# Waxed linen thread run round the slot in a saddle stitch, with a short centre stitch and knotted corners.
# 18 by 18: the slot's own 16 and its rim. The middle is left clear so whatever is kept there shows.
def scrip_border():
    ink = {'t': 'edaa52', 'T': 'fff1b6', 's': '492314', 'k': '281711'}
    rows = ('kTk.tTT.tT.tTT.kTk',
            'TtT.sss.ss.sss.TtT',
            'kTk............kTk',
            '..................',
            'ts..............st',
            'Ts..............sT',
            'Ts..............sT',
            '..................',
            'ts..............st',
            'Ts..............sT',
            '..................',
            'ts..............st',
            'Ts..............sT',
            'Ts..............sT',
            '..................',
            'kTk............kTk',
            'TtT.sss.ss.sss.TtT',
            'kTk.tTT.tT.tTT.kTk')
    im = Image.new('RGBA', (18, 18))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), (*bytes.fromhex(ink[ch]), 255))
    im.save(GUI / 'scrip_border.png')


if __name__ == '__main__':
    scrip_border()
