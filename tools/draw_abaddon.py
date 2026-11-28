"""
Draws Abaddon's textures: the dark angel (vanilla's vex, recoloured obsidian and gold), the eyes on its
wheels (open gold, and the red of an eye about to fire), and the Eye of the Ophanim trophy.
Run: python3 tools/draw_abaddon.py <dir holding vanilla's vex.png> (see tools/dump-assets.sh)
"""
import math, os, sys
from PIL import Image

SRC = sys.argv[1]
OUT = 'src/main/resources/assets/darktorch/textures/'


def save(img, path):
    full = OUT + path
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


def ramp(stops, t):
    t = max(0.0, min(1.0, t))
    i = min(len(stops) - 2, int(t * (len(stops) - 1)))
    f = t * (len(stops) - 1) - i
    a, b = stops[i], stops[i + 1]
    return tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))


def angel():
    img = Image.open(os.path.join(SRC, 'vex.png')).convert('RGBA')
    px = img.load()
    stops = [(4, 1, 10), (18, 8, 32), (40, 20, 52), (150, 100, 40), (255, 214, 110), (255, 250, 230)]
    for y in range(img.size[1]):
        for x in range(img.size[0]):
            c = px[x, y]
            if not c[3]:
                continue
            l = (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255
            px[x, y] = ramp(stops, l ** 1.6) + (c[3],)
    return img


def eye(sclera, iris, iris_dark, lid):
    """A 16x16 almond eye with a slit pupil, open wide."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            u, v = (x + 0.5 - 8) / 7.6, (y + 0.5 - 8) / 5.2
            # Almond: two arcs meeting at the corners.
            edge = (1 - u * u)
            if edge <= 0 or abs(v) > edge:
                continue
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if abs(v) > edge - 0.28:
                c = lid
            elif abs(x + 0.5 - 8) < 0.9 and d < 3.6:
                c = (8, 0, 0)
            elif d < 2.2:
                c = iris
            elif d < 3.8:
                c = ramp([iris, iris_dark], (d - 2.2) / 1.6)
            else:
                c = ramp([sclera, (sclera[0] - 40, sclera[1] - 50, sclera[2] - 60)], abs(v) / max(edge, 0.01))
            px[x, y] = c + (255,)
    return img


def eyes():
    sheet = Image.new('RGBA', (32, 16), (0, 0, 0, 0))
    sheet.paste(eye((255, 244, 214), (255, 214, 70), (200, 110, 10), (120, 50, 0)), (0, 0))
    sheet.paste(eye((255, 214, 200), (255, 70, 40), (170, 10, 10), (110, 10, 0)), (16, 0))
    return sheet


def trophy():
    """The Eye of the Ophanim: an eye inside a burning gold wheel."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x + 0.5 - 8, y + 0.5 - 8)
            if 6.0 <= d < 7.6:
                a = math.atan2(y + 0.5 - 8, x + 0.5 - 8)
                k = 0.5 + 0.5 * math.cos(a * 6)
                px[x, y] = ramp([(150, 70, 10), (255, 190, 50), (255, 250, 210)], 0.3 + 0.6 * k * (1 - abs(d - 6.8) / 0.8)) + (255,)
    e = eye((255, 244, 214), (255, 214, 70), (200, 110, 10), (120, 50, 0)).resize((12, 12), Image.NEAREST)
    img.alpha_composite(e, (2, 2))
    return img


save(angel(), 'entity/abaddon/angel.png')
save(eyes(), 'entity/abaddon/eye.png')
save(trophy(), 'item/eye_of_the_ophanim.png')
