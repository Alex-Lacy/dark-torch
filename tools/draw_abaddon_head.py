"""
Draws Abaddon's four-faced head (64x32): the faces of a man, a lion, an ox and an eagle across the top
row (16x16 each, in that order), the crown of the head and its underside below.
Run: python3 tools/draw_abaddon_head.py [preview.png]
"""
import random, sys
from PIL import Image

OUT = 'src/main/resources/assets/darktorch/textures/entity/abaddon/head.png'

MAN = """
HHHHHHHHHHHHHHHH
HhHHHHHhHHHHHhHH
HHHSSSSSSSSSSHHH
HHSSSSSSSSSSSSHH
HSSBBBSSSSBBBSSH
HSSSSSSSSSSSSSSH
HSSEPESSSSEPESSH
HSSSSSSssSSSSSSH
HSSSSSSssSSSSSSH
HSSSSSsNNsSSSSSH
HDSSSSSSSSSSSSDH
HDDSSSMMMMSSSDDH
HDDDSSSSSSSSDDDH
HDDDDDdDDdDDDDDH
HHDDDDDDDDDDDDHH
HHHDDDdDDdDDDHHH"""

LION = """
MRMMRMMMMMMRMMRM
MMMMMMMMMMMMMMMM
MMRFFFFFFFFFFRMM
MRFFFFFFFFFFFFRM
MFFbbbFFFFbbbFFM
MFFEPEFFFFEPEFFM
MFFffFFFFFFffFFM
MRFFFFFffFFFFFRM
MMFFFFfNNfFFFFMM
MRFFFFFNNFFFFFRM
MMFFFFFFFFFFFFMM
MRFwFFmFFmFFwFRM
MMRFFFFmmFFFFRMM
MMMRFFFFFFFFRMMM
MRMMRFFFFFFRMMRM
MMMMMMMMMMMMMMMM"""

OX = """
WWOOOOOOOOOOOOWW
WWWOOOoOOoOOOWWW
OWWWOOOOOOOOWWWO
OOWWOOOOOOOOWWOO
OOOOOOOOOOOOOOOO
OOObbOOOOOObbOOO
OOEPEOOOOOOEPEOO
OOooOOOOOOOOooOO
OOOOOOOooOOOOOOO
OOOOOOOOOOOOOOOO
OOOZZZZZZZZZZOOO
OOZZZZZZZZZZZZOO
OOZZNNZZZZNNZZOO
OOZZZZZZZZZZZZOO
OOOZZZZmmZZZZOOO
OOOOOOOOOOOOOOOO"""

EAGLE = """
FFFFFFFFFFFFFFFF
FfFFFfFFFFfFFFfF
FFFFFFFFFFFFFFFF
FFbbbFFFFFFbbbFF
FFEPEFFFFFFEPEFF
FFFFFFFFFFFFFFFF
FfFFFFYYYYFFFFfF
FFFFFYYYYYYFFFFF
FFFFFYYYYYYFFFFF
FfFFFFYYYYyFFFfF
FFFFFFFYYyyFFFFF
FFFFFFFYyyFFFFFF
FfFFFFFFyFFFFFfF
FFFFFFFFFFFFFFFF
FFfFFFFFFFFFFfFF
FFFFFFFFFFFFFFFF"""

GLOW_WHITE, PUPIL = (255, 250, 222), (255, 110, 30)
PALETTES = {
    MAN: {'H': (150, 96, 36), 'h': (120, 72, 26), 'S': (238, 196, 128), 's': (206, 160, 98), 'B': (110, 66, 22),
          'N': (176, 128, 74), 'M': (150, 60, 40), 'D': (170, 112, 44), 'd': (130, 84, 30)},
    LION: {'M': (196, 108, 30), 'R': (150, 72, 18), 'F': (240, 186, 84), 'f': (206, 150, 60), 'b': (160, 96, 30),
           'N': (90, 46, 20), 'm': (120, 54, 24), 'w': (255, 236, 190)},
    OX: {'O': (138, 86, 46), 'o': (110, 64, 32), 'W': (244, 232, 204), 'Z': (184, 130, 86), 'N': (60, 32, 18),
         'b': (90, 52, 24), 'm': (96, 54, 30)},
    EAGLE: {'F': (240, 230, 206), 'f': (206, 192, 164), 'b': (150, 120, 80), 'Y': (250, 182, 40), 'y': (190, 120, 20)},
}


def face(art, rnd):
    rows = art.strip().splitlines()
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    pal = dict(PALETTES[art], E=GLOW_WHITE, P=PUPIL)
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            c = pal[ch]
            if ch not in 'EP':
                j = rnd.randint(-8, 8)
                c = tuple(max(0, min(255, v + j)) for v in c)
            px[x, y] = c + (255,)
    return img


def crown(rnd, top):
    """The top of the head: gold, worked with a ring; the underside: dark bronze."""
    img = Image.new('RGBA', (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if top:
                d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                c = (255, 214, 110) if 4.5 < d < 6 else (200, 150, 60)
            else:
                c = (96, 60, 26)
            j = rnd.randint(-10, 10)
            px[x, y] = tuple(max(0, min(255, v + j)) for v in c) + (255,)
    return img


def head():
    rnd = random.Random(41)
    img = Image.new('RGBA', (64, 32), (0, 0, 0, 0))
    for i, art in enumerate((MAN, LION, OX, EAGLE)):
        img.paste(face(art, rnd), (16 * i, 0))
    img.paste(crown(rnd, True), (0, 16))
    img.paste(crown(rnd, False), (16, 16))
    return img


if __name__ == '__main__':
    im = head()
    im.save(OUT)
    if len(sys.argv) > 1:
        im.resize((512, 256), Image.NEAREST).save(sys.argv[1])
