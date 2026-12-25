"""Draws Your Book, the one record in Hod with your name on it. Run from the repository root with Python and Pillow."""
from pathlib import Path

from PIL import Image

# A tall record in the Archive's red-brown leather: brass at the corners, a cream label with a line of writing in red, and a slip
# marking the place it has been read to.
ROWS = [
    '................',
    '....oooooooooo..',
    '...oByrrrrrrbBo.',
    '..odbrRRRRRRrbo.',
    '..odrRccccccRro.',
    '..odrRcxxcxcRro.',
    '..odrRcccccxRro.',
    '..odrRcxcxxcRro.',
    '..odrRccccccRro.',
    '..odrrRRRRRRrro.',
    '..odrrrrrrrrrro.',
    '..odbrrrrrrrrbo.',
    '..odBbrrrrrrbBo.',
    '..oppppppppsppo.',
    '...oooooooosoo..',
    '...........s....']
KEY = dict(o='1c0d0a', d='3c1a14', r='6a2c20', R='82392a', y='a2523c', b='9a6f24', B='e2b552', c='e8dcb8', x='9c2a24', p='d6c69a', s='b8332c')

im = Image.new('RGBA', (16, 16))
for y, row in enumerate(ROWS):
    for x, ch in enumerate(row):
        if ch != '.':
            im.putpixel((x, y), (*bytes.fromhex(KEY[ch]), 255))
im.save(Path('src/main/resources/assets/darktorch/textures/item/abyss/your_book.png'))
