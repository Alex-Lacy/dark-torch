"""
Derives the dark and abyssal mob textures (sheep, creeper, spawn eggs) from vanilla's.
Run: python3 tools/draw_mobs.py <dir with vanilla creeper.png, sheep.png, sheep_baby.png, *_spawn_egg.png>
(the Inspect workflow dumps them to the vanilla-ref branch).
"""
import os, sys
from PIL import Image

SRC = sys.argv[1]
OUT = 'src/main/resources/assets/darktorch/textures/'


def load(name):
    return Image.open(os.path.join(SRC, name + '.png')).convert('RGBA')


def lum(r, g, b):
    return (0.299 * r + 0.587 * g + 0.114 * b) / 255


def shade(img, scale, tint, face=None, face_col=None):
    """Greyscale scaled by `scale`, pulled toward `tint`; `face` picks pixels to paint `face_col`."""
    img = img.copy()
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            l = lum(r, g, b)
            if face and face(x, y, l):
                px[x, y] = face_col
                continue
            v = l * scale
            px[x, y] = tuple(int(min(255, v * 255 * 0.6 + t * v * 1.4)) for t in tint) + (a,)
    return img


def creeper_face(x, y, l):
    # The front of the head is u 8..16, v 8..16; its dark pixels are the face.
    return 8 <= x < 16 and 8 <= y < 16 and l < 0.25


def save(img, path):
    full = OUT + path
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


DEEP = (40, 16, 72)
VOID = (14, 6, 26)
save(shade(load('creeper'), 0.45, DEEP, creeper_face, (96, 44, 160, 255)), 'entity/dark/creeper/creeper.png')
save(shade(load('creeper'), 0.18, VOID, creeper_face, (176, 120, 255, 255)), 'entity/abyssal/creeper/creeper.png')
for n in ('sheep', 'sheep_baby'):
    save(shade(load(n), 0.4, DEEP), 'entity/dark/sheep/%s.png' % n)
    save(shade(load(n), 0.2, VOID), 'entity/abyssal/sheep/%s.png' % n)
for mob in ('sheep', 'creeper'):
    egg = load(mob + '_spawn_egg')
    save(shade(egg, 0.6, DEEP), 'item/dark_%s_spawn_egg.png' % mob)
    save(shade(egg, 0.35, (60, 24, 110)), 'item/abyssal_%s_spawn_egg.png' % mob)
