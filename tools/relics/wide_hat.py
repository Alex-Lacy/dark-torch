"""The Wide Hat. Overlapping courses of split cane, worn down to the steel."""
from math import atan2, cos, hypot

from PIL import Image

from sculpt import Sculpt, hexes, pick
from worn import ROOT, Worn

CANE = hexes('100f12 211b1b 362822 51392a 785337 b98a54')
IRON = hexes('12151b 252930 414750 69737a 9fa9a8 dce1d4')
TIE = hexes('251316 50201b 863629 be6036')
HOT = hexes('ef6925 ffb23e fff1ad')


def cane(course, struck):
    def paint(s):
        x, z = s.X + .5, s.Z + .5
        if s.face == 'left':
            x -= 1
        if s.face == 'back':
            z -= 1
        r = hypot(x, z)
        top = s.face == 'top'
        under = s.face == 'bottom'
        # Hollow out the lap. Seen from below, each successive lip climbs
        # back towards the cap instead of closing off the hat with a disk.
        if r < (0, 2, 6, 10, 13, 16, 18)[course]:
            return None

        # Splits across the grain, with raw cane showing on one bank.
        if z < -13:
            for start, slope, reach in ((-12, -.6, 18), (-4, .43, 18),
                                        (2, -.55, 20), (10, .8, 17)):
                cut = x - start - (z + 22) * slope
                if r > reach and -1 < cut < 1:
                    if struck and course == 6 and r > 21 and not under:
                        return CANE[0 if cut < 0 else 4], HOT[2 if abs(cut) < .55 else 0]
                    return CANE[0 if cut < 0 else 4]
        if z > 15 and -8 < x + .6 * (z - 16) < -6:
            return CANE[4 if x + .6 * (z - 16) > -7 else 0]

        angle = atan2(z, x)
        sheen = cos(angle + 2.15)
        reed = cos(32 * angle + .15 * r)
        if under:
            return CANE[3 if cos(12 * angle) > .91 else 1]
        if top:
            return pick(CANE, 2.65 + .86 * sheen + .67 * reed - .7 * (int(r) % 3 == 0))
        if s.y == 2:
            return CANE[0]
        if course == 6 and s.y == 0:
            return pick(CANE, 3.6 + .6 * sheen + .45 * reed)
        return pick(CANE, 2.2 + .65 * sheen + .5 * reed - .9 * s.y)
    return paint


def steel(s):
    if s.face == 'bottom' or s.y == s.h - 1:
        return IRON[0]
    if s.face == 'top':
        return IRON[3]
    glint = s.x in (2, 3, 4, 13)
    return IRON[1 + glint + (s.y == s.h - 2) + (s.y == s.h - 3 and s.x in (2, 14))]


def lace(s):
    if s.face in ('back', 'bottom'):
        return TIE[0]
    return TIE[2 if s.face == 'front' and s.y % 5 < 3 else 1]


def blade(s):
    return pick(IRON, 2 + 2 * (s.x == 0) + s.light - (s.y == 0))


# The height and half widths of the overlapping chords of each course.
# Keep the long edges of neighbouring courses out of each other's planes.
COURSES = (
    (-21, (5, 4, 2)),
    (-19.1, (9, 7, 3)),
    (-17.35, (13, 10, 6)),
    (-15.1, (16, 12, 7)),
    (-12.85, (19, 17, 14, 10, 5)),
    (-10.6, (22, 20, 16, 12, 6)),
    (-8.35, (24, 22.5, 18, 13, 7)),
)


def hat(struck):
    w = Worn('wide_hat/struck' if struck else 'wide_hat')
    # Keep the cane intact under the additive colour of the flash.
    w.dot = Sculpt.dot
    courses = []
    for i, (height, spans) in enumerate(COURSES):
        for j, (a, b) in enumerate(zip(spans, reversed(spans))):
            y = round(height + .21 * j, 2)
            courses.append((-a, y, -b, 2*a, 3, 2*b, cane(i, struck), {'grow': .08}))
    lift = (0, -1.65, 0)
    w.on('head', (0, 0, 0), *courses, over=lift)

    # The brow and cheek plates slide out independently over a helmet.
    w.on('head', (0, 0, 0), (-9, -16.38, -8.8, 18, 11, 2, steel), over=(0, 0, -1))
    for side in (-1, 1):
        w.on('head', (side * 3.8, 0, 0),
             (-1, -16.6, -8.27, 2, 11, 17, steel), over=(side, 0, 0))
        w.on('head', (side * 3.9, -3, -4.54),
             (-.5, -.5, -.5, 1, 11, 1, lace, {'grow': .18}),
             rot=(0, 0, side * 49), over=(0, 1, -1))
    w.on('head', (0, .35, -4.65),
         (-1, -.8, -.75, 2, 2, 2, lambda s: TIE[3 if s.y == 0 else 1]),
         over=(0, 1, -1), sway=5)

    # A snapped shaft and the two shoulders of a broadhead.
    w.on('head', (6, -5.65, -8),
         (-.5, -8, -.5, 1, 5, 1, lambda s: CANE[5 if s.y == 0 else 3]),
         (-2, -3.5, -.75, 4, 2, 2, blade),
         (-1, -1.8, -.95, 2, 4, 2, blade),
         rot=(36, -20, 24), over=lift)


def picture():
    palette = dict(zip('012345abcdefrs', CANE + IRON + TIE[1:3]))
    rows = [
        '................',
        '............5...',
        '......0000..3...',
        '....0044320fec..',
        '...05433221dc0..',
        '.00433221321b10.',
        '0544323211223210',
        '0345432233445430',
        '.00112333221000.',
        '...0accbbbaa0...',
        '....r000000r....',
        '....s......r....',
        '.....s....r.....',
        '......rssr......',
        '.......r........',
        '................',
    ]
    icon = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != '.':
                icon.putpixel((x, y), palette[key])
    icon.save(ROOT / 'textures/item/wide_hat.png')


hat(False)
hat(True)
picture()
