"""
Draws the one thing each of Chesed's storm mobs has that vanilla's hasn't: a lightning rod, a reed cape and hat, rime, a
bubble of rain and a stack of insulators, all on one sheet, with what shines when they're charged on another. Run from
the repository root. The boxes are the ones in client/abyss/AddedParts.java.
"""
import math
from pathlib import Path

from box_paint import Skin, digits

OUT = Path('src/main/resources/assets/darktorch/textures/entity/chesed')
COPPER = [(46, 28, 26), (84, 47, 38), (128, 70, 50), (172, 98, 66), (212, 136, 92), (240, 182, 132)]
GREEN = [(30, 66, 60), (48, 98, 86), (76, 134, 114)]
REED = [(24, 32, 34), (42, 54, 50), (66, 80, 66), (98, 110, 82), (134, 140, 100), (170, 168, 122)]
ICE = [(74, 112, 150), (112, 156, 192), (156, 196, 222), (200, 228, 242), (240, 250, 255)]
GLASS = [(24, 74, 88), (38, 112, 126), (62, 154, 164), (112, 200, 202), (190, 238, 232)]
LIT, WARM = (226, 246, 255), (150, 214, 255)
FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')

s, glow = Skin((128, 128), 41), Skin((128, 128), 41)
r = s.r


def metal(box, old=0.16):
    for n in FACES:
        x0, y0, w, h = s.face(box, n)
        for y in range(h):
            for x in range(w):
                t = {'top': 4, 'bottom': 1.2, 'left': 2.2, 'back': 2.4}.get(n, 3) + (0.9 if x == 0 and w > 1 else 0) - (0.9 if x == w - 1 and w > 1 else 0) + r.uniform(-0.4, 0.4)
                s.put(x0 + x, y0 + y, r.choice(GREEN) if r.random() < old else COPPER[max(0, min(5, round(t)))])


def shine(box, chance=1.0, faces=FACES):
    for n in faces:
        x0, y0, w, h = s.face(box, n)
        for y in range(h):
            for x in range(w):
                if r.random() < chance:
                    glow.put(x0 + x, y0 + y, r.choice((LIT, WARM)))


# The rod: shaft, head, and the collar where it went in.
shaft, knob, collar = (0, 0, 1, 22, 1), (6, 0, 3, 3, 3), (20, 0, 3, 1, 3)
metal(shaft, 0.25)
metal(knob, 0.08)
metal(collar, 0.5)
shine(knob, 0.7)
shine(shaft, 0.12)

for n in ('right', 'front', 'left', 'back', 'bottom'):
    x0, y0, w, h = s.face(shaft, n)
    for y in range(max(0, h - 5), h):
        s.put(x0, y0 + y, r.choice(((58, 14, 16), (92, 20, 20), (40, 12, 16))))

# Reeds: straight stalks, laid in tiers with ragged ends.


def reeds(box, light, torn):
    s.cloth(box, REED, light, 1.5, torn=torn, folds=1.3)
    u, v, w, h, d = box
    x0, y0, fw, fh = s.face(box, 'top')
    for y in range(fh):
        for x in range(fw):
            out = max(abs(x - (fw - 1) / 2) / fw, abs(y - (fh - 1) / 2) / fh)
            s.put(x0 + x, y0 + y, REED[max(0, min(5, round(5.2 - 4 * out + (0.8 if (x + y) % 3 == 0 else 0))))])


reeds((0, 20, 10, 6, 6), 3.8, 3)
reeds((34, 20, 11, 7, 7), 3.2, 5)
reeds((0, 36, 13, 1, 13), 3.4, 0)
reeds((54, 36, 9, 2, 9), 3.8, 0)
reeds((92, 36, 4, 2, 4), 4.4, 0)
x0, y0, w, h = s.face((0, 36, 13, 1, 13), 'bottom')
for y in range(h):
    for x in range(w):
        s.put(x0 + x, y0 + y, REED[(x == y or x == w - 1 - y) + 0])

# Rime, grown sideways into the wind: white where it's thin.
for i, (box, along) in enumerate((((0, 52, 6, 1, 1), 0), ((16, 52, 4, 1, 1), 0), ((28, 52, 3, 2, 2), 0), ((40, 52, 2, 5, 3), 1), ((52, 52, 1, 8, 9), 1))):
    for n in FACES:
        x0, y0, w, h = s.face(box, n)
        for y in range(h):
            for x in range(w):
                t = (4 - 3 * (x if n != 'back' else w - 1 - x) / max(1, w) if not along else 2.6 + 1.2 * math.sin(x * 1.4 + y * 0.9)) + r.uniform(-0.5, 0.5)
                s.put(x0 + x, y0 + y, ICE[max(0, min(4, round(t)))])
    shine(box, 0.18)
# The sheet of it over one side has a broken edge.
x0, y0, w, h = s.face((52, 52, 1, 8, 9), 'right')
for n in ('right', 'left'):
    x0, y0, w, h = s.face((52, 52, 1, 8, 9), n)
    for x in range(w):
        for y in range(h - r.choice((0, 1, 1, 2, 3)), h):
            s.clear(x0 + x, y0 + y)

# A bubble of rain: only its rim and where the light catches it.
bubble = (0, 72, 9, 8, 9)
for n in FACES:
    x0, y0, w, h = s.face(bubble, n)
    for y in range(h):
        for x in range(w):
            edge = min(x, y, w - 1 - x, h - 1 - y)
            corner = min(x, w - 1 - x) + min(y, h - 1 - y)
            if corner == 0:
                continue
            if edge == 0:
                s.im.putpixel((x0 + x, y0 + y), (*ICE[2], 150 if corner > 2 else 90))
            elif (x, y) in ((2, 1), (1, 2), (2, 2), (3, 1)) or (x, y) == (w - 3, h - 2):
                s.put(x0 + x, y0 + y, ICE[4])
            else:
                s.im.putpixel((x0 + x, y0 + y), (*ICE[0], 84 + 6 * y))
shine(bubble, 0)
for n in FACES:
    x0, y0, w, h = s.face(bubble, n)
    for x, y in ((2, 1), (1, 2), (2, 2), (w - 3, h - 2)):
        glow.put(x0 + x, y0 + y, LIT)
egg = (38, 72, 3, 3, 3)
for n in FACES:
    x0, y0, w, h = s.face(egg, n)
    s.rows(x0, y0, '232\n343\n231', digits(ICE))
shine(egg, 0.8)

# Insulators: glass skirts on a copper pin.
for box in ((0, 92, 6, 2, 6), (26, 92, 4, 1, 4), (44, 92, 5, 2, 5)):
    for n in FACES:
        x0, y0, w, h = s.face(box, n)
        for y in range(h):
            for x in range(w):
                t = {'top': 3.4, 'bottom': 0.6}.get(n, 2.4 - 1.2 * y) + (1.2 if x == 1 else 0) + r.uniform(-0.3, 0.3)
                s.put(x0 + x, y0 + y, GLASS[max(0, min(4, round(t)))])
    shine(box, 0.35)
pin, wire = (66, 92, 1, 3, 1), (72, 92, 9, 1, 5)
metal(pin, 0)
metal(wire, 0.1)
shine(pin)
shine(wire, 0.25, ('right', 'front', 'left', 'back'))

s.save(OUT / 'storm_parts.png')
glow.save(OUT / 'storm_parts_glow.png')
