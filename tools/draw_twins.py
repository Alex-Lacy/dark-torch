"""Stand-in looks for Tiferet's pairs: porcelain people (and a hound) that have been broken and mended with gold."""
from pathlib import Path
from random import Random
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/tiferet'


def ramp(*c): return [tuple(bytes.fromhex(x)) + (255,) for x in c]


WHITE = ramp('8d8a90', 'aeabb0', 'cdcace', 'e2e0e2', 'f1f0f0', 'fcfbfa')
GOLD = ramp('8a5a16', 'c08a28', 'e8b746', 'ffe08a')
CLOTH = {'dioscurus': ramp('5d1f1c', '7c2b25', '9c3a30', 'b94d3e'), 'hunter': ramp('2c3a24', '3c4e30', '50663f', '678052'), 'shield': ramp('26344f', '33466a', '445b86', '5a74a2'), 'spear': ramp('26344f', '33466a', '445b86', '5a74a2'),
         'putto': None, 'hierophant': ramp('43265a', '593577', '724892', '8d61ad'), 'acolyte': ramp('6e6250', '8a7c66', 'a5977e', 'beb198')}


def boxes(parts):
    for kind, u, v, w, h, d in parts:
        for name, x0, y0, fw, fh in (('top', u + d, v, w, d), ('under', u + d + w, v, w, d), ('right', u, v + d, d, h), ('front', u + d, v + d, w, h), ('left', u + d + w, v + d, d, h), ('back', u + 2 * d + w, v + d, w, h)):
            yield kind, name, x0, y0, fw, fh


def cracks(im, glow, rnd, faces, n):
    """Gold runs down a face from an edge, turning as it goes, with a branch or two."""
    for kind, name, x0, y0, fw, fh in faces:
        if name in ('top', 'under') or fh < 6 or rnd.random() > n: continue
        x, y = rnd.randrange(fw), 0
        while y < fh:
            if im.getpixel((x0 + x, y0 + y))[3]:
                im.putpixel((x0 + x, y0 + y), GOLD[2 if y % 3 else 3]); glow.putpixel((x0 + x, y0 + y), GOLD[2])
            if rnd.random() < 0.55: y += 1
            else: x = max(0, min(fw - 1, x + rnd.choice((-1, 1))))


HUMAN = [('head', 0, 0, 8, 8, 8), ('body', 16, 16, 8, 12, 4), ('arm', 40, 16, 4, 12, 4), ('leg', 0, 16, 4, 12, 4), ('robe', 0, 32, 9, 12, 5), ('wing', 28, 32, 9, 12, 1)]
for who, cloth in CLOTH.items():
    rnd = Random(who)
    im, glow = Image.new('RGBA', (64, 64)), Image.new('RGBA', (64, 64))
    faces = list(boxes(HUMAN))
    for kind, name, x0, y0, fw, fh in faces:
        for y in range(fh):
            for x in range(fw):
                t, r = {'top': 5, 'under': 1, 'front': 4, 'back': 3}.get(name, 3) - (rnd.random() < 0.16), WHITE
                if kind == 'head' and name != 'front' and name != 'under' and (y < 5 or name == 'back'): t = 2 + (x + y * 2) % 3
                if kind == 'head' and name == 'front' and y < 2: t = 2 + (x + y) % 2
                if cloth and (kind == 'robe' or kind == 'body' or kind == 'leg' and y < 5 or kind == 'arm' and y < 4):
                    r, t = cloth, {'front': 2, 'back': 1}.get(name, 1) + (x % 3 == 1) - (y == fh - 1)
                if cloth and (kind == 'body' and y == 8 or kind == 'robe' and y == fh - 2 or kind == 'arm' and y == 4): r, t = GOLD, 1 + x % 2
                if kind == 'wing': t = 5 if x % 3 == 1 else 3 - (y > 7) - (y % 4 == 3)
                if kind == 'wing' and y > 11 - (x if name == 'front' else fw - x) % 9 // 2: continue
                im.putpixel((x0 + x, y0 + y), r[max(0, min(len(r) - 1, t))])
    for x in (1, 2, 5, 6): im.putpixel((8 + x, 12), GOLD[3] if x in (2, 5) else WHITE[1]); glow.putpixel((8 + x, 12), GOLD[3] if x in (2, 5) else (0, 0, 0, 0))
    for x in (3, 4): im.putpixel((8 + x, 14), WHITE[1])
    cracks(im, glow, rnd, faces, 0.6)
    # A hood for the priests, a band for the soldiers.
    if who in ('hierophant', 'acolyte', 'hunter'):
        for _, name, x0, y0, fw, fh in boxes([('hat', 32, 0, 8, 8, 8)]):
            for y in range(fh):
                for x in range(fw):
                    if name == 'under' or name == 'front' and 0 < x < 7 and y > 1: continue
                    im.putpixel((x0 + x, y0 + y), cloth[1 + (x + y) % 2])
    elif who != 'putto':
        for _, name, x0, y0, fw, fh in boxes([('hat', 32, 0, 8, 8, 8)]):
            if name not in ('top', 'under'):
                for x in range(fw): im.putpixel((x0 + x, y0 + 2), GOLD[1 + x % 2])
    im.save(OUT / f'{who}.png'); glow.save(OUT / f'{who}_glow.png')

rnd = Random('hound')
im, glow = Image.new('RGBA', (64, 32)), Image.new('RGBA', (64, 32))
faces = list(boxes([('head', 0, 0, 6, 6, 4), ('ear', 16, 14, 2, 2, 1), ('nose', 0, 10, 3, 3, 4), ('body', 18, 14, 6, 9, 6), ('mane', 21, 0, 8, 6, 7), ('leg', 0, 18, 2, 8, 2), ('tail', 9, 18, 2, 8, 2)]))
for kind, name, x0, y0, fw, fh in faces:
    for y in range(fh):
        for x in range(fw): im.putpixel((x0 + x, y0 + y), WHITE[max(0, {'top': 4, 'under': 2, 'front': 4, 'back': 3}.get(name, 3) - (rnd.random() < 0.25) - (kind == 'mane' and (x + y) % 3 == 0))])
cracks(im, glow, rnd, faces, 0.9)
for x in (1, 4): im.putpixel((4 + x, 6), GOLD[3]); glow.putpixel((4 + x, 6), GOLD[3])
im.save(OUT / 'hound.png'); glow.save(OUT / 'hound_glow.png')
