"""Paints the thread of light between a Warding Eye and the Greater Ophan. White, because the game colours it."""
from pathlib import Path
from random import Random

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/entity/chokmah'


def thread():
    """Two blocks of it, end to end with itself: a bright strand with a fainter one wound round it."""
    w, h = 12, 64
    im = Image.new('RGBA', (w, h))
    r = Random(5)
    wind = [0, 1, 2, 3, 4, 4, 5, 5, 5, 5, 4, 4, 3, 2, 1, 0, -1, -2, -3, -4, -4, -5, -5, -5, -5, -4, -4, -3, -2, -1, -1, 0]
    for y in range(h):
        for x in range(w):
            d = abs(x - 5.5)
            a = 255 if d < 1 else 90 if d < 2 else 34 if d < 4 else 0
            im.putpixel((x, y), (255, 255, 255, a))
        x = 5 + wind[y // 2]
        im.putpixel((max(0, min(w - 1, x)), y), (255, 255, 255, 215))
        if r.random() < 0.1:
            im.putpixel((r.randrange(1, w - 1), y), (255, 255, 255, 200))
    im.save(OUT / 'ophan_thread.png')


if __name__ == '__main__':
    thread()
