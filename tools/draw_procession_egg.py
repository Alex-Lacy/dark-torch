"""The Procession's spawn egg: plate over plate, with its seams alight, its legs out and its jaws up."""
import os
from PIL import Image
ROWS = ['....i......i....',
        '...iI......Ii...',
        '...ii.oooo.ii...',
        '....Iohhhhko....',
        '....oKyKKykko...',
        '.r..osssssseo.r.',
        '..roKhhKKKkkor..',
        '...oKKKKkkkkko..',
        '.r.ossssssseeo.r',
        '..rKhhKKKKkkkor.',
        '..oKKKKKkkkkkko.',
        '.roosssssssseoor',
        'r..oKhKKKkkkko.r',
        '..roKKKkkkkkor..',
        '.r..osssseeo..r.',
        '.....oooooo.....']
C = dict(o='170c0f', k='2b2327', K='453a40', h='6c5d63', s='e8662b', r='c2331f', e='a03a1c', i='f3e7c8', I='b99f75', y='ffe389', Y='fff8d2', l='5b4331', L='ff9a2c')
out = Image.new('RGBA', (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row):
        if c != '.': out.putpixel((x, y), tuple(bytes.fromhex(C[c])) + (255,))
p = os.path.join(os.path.dirname(__file__), '../src/main/resources/assets/darktorch/textures/item/procession_spawn_egg.png')
if __name__ == '__main__': out.save(p)
