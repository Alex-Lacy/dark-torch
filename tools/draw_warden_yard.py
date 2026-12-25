"""Paints what the Grave Warden lays over its graveyard: the crescent its gathering crosses, and the curtain on the fence."""
import math
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/entity/binah'
PALE, BRIGHT = (0xBB, 0xFB, 0xE7), (0xF2, 0xFF, 0xFA)


def crescent():
    """Unrolled: across is from one horn to the other, and down is from the far edge, where the blade bites, in toward the Warden."""
    w, h = 112, 64
    im = Image.new('RGBA', (w, h))
    r = Random(3)
    for x in range(w):
        t = abs(x - (w - 1) / 2) / (w / 2)
        thick = 13 * math.sqrt(max(0, 1 - t ** 2)) + 1              # the blade: widest in the middle and drawn out to points
        for y in range(h):
            if y < thick:
                im.putpixel((x, y), (*(BRIGHT if y < 2 or y > thick - 1.6 else PALE), 235 if y < 2 or y > thick - 1.6 else 150))
            else:
                im.putpixel((x, y), (*PALE, 34 + r.randrange(8)))
            if x in (0, 1, w - 2, w - 1) or y >= h - 2:
                im.putpixel((x, y), (*PALE, 190))
    for _ in range(26):                                             # the way it is drawn: in, toward the Warden
        x, y0, long = r.randrange(4, w - 4), r.randrange(14, 34), r.randrange(12, 28)
        for y in range(y0, min(h - 3, y0 + long)):
            im.putpixel((x, y), (*PALE, int(170 * (1 - (y - y0) / long)) + 20))
    im.save(OUT / 'warden_crescent.png')


def curtain():
    """Four blocks across, and the whole twelve high: thin folds, faint at the foot, and a clear hem along the top."""
    w, h = 64, 192
    im = Image.new('RGBA', (w, h))
    r = Random(9)
    folds = [sum(math.sin((x / w * k + p) * math.tau) for k, p in ((2, 0.1), (5, 0.6), (9, 0.3))) / 3 for x in range(w)]
    for y in range(h):
        up = 1 - y / h
        for x in range(w):
            a = 29 + 16 * max(0, folds[x]) + 26 * up ** 6
            if r.random() < 0.02:
                a += 22
            im.putpixel((x, y), (*PALE, int(a)))
    for x in range(w):                                              # the hem, which is the ceiling
        for y in (0, 1):
            im.putpixel((x, y), (*BRIGHT, 150))
        for y in range(2, 5 + round(3 * (1 + folds[x]))):
            im.putpixel((x, y), (*PALE, 84))
    im.save(OUT / 'warden_curtain.png')


if __name__ == '__main__':
    crescent()
    curtain()
