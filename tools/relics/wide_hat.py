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
        if r < (0, 1, 3, 7, 10, 14, 17)[course]:
            return None

        # Three sword cuts. The central bite crosses both overlapping
        # courses, including the underside and the vertical binding.
        if z < -8:
            for start, slope, reach, torn in ((-14, .55, 12, False),
                                              (-5, -.22, 14, True),
                                              (16, -.32, 13, False)):
                cut = x - start - (z + (22 if torn else 15)) * slope
                if r < reach:
                    continue
                if torn and r > 18 and abs(cut) < (r - 16) * .29:
                    return None
                if -1.8 < cut < 2.6:
                    return CANE[0 if cut < .15 else 5]

        angle = atan2(z, x)
        sheen = cos(angle + 2.15)
        reed = cos(32 * angle + .15 * r)
        if under:
            return CANE[3 if cos(12 * angle) > .91 else 1]
        # A single broken reflection along the upper left of each lip.
        gleam = 1.55 if cos(angle + 2.72) > .966 else 0
        if top:
            colour = pick(CANE, 2.4 + .55 * sheen + .56 * reed + gleam
                          - .7 * (int(r) % 3 == 0))
        elif s.y:
            colour = CANE[0]
        else:
            colour = pick(CANE, (3.2 if course == 6 else 1.9)
                          + .55 * sheen + .45 * reed + gleam)
        if struck and course == 6 and r > 21 and z < -13:
            for start, slope in ((-10, -.6), (-1, .43), (4, -.55), (10, .8)):
                notch = abs(x - start - (z + 22) * slope)
                if notch < 1:
                    return colour, HOT[2 if notch < .55 else 0]
        return colour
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


# Equally spaced radii and a constant rise give a straight profile.
# Each row lists half widths of the overlapping chords of one course.
COURSES = (
    (3, 2, 1),
    (6.5, 5, 2.5),
    (10, 7.5, 4),
    (13.5, 10.5, 6),
    (17, 15, 12.5, 9, 5),
    (20.5, 18.5, 15.5, 11, 6),
    (24, 22.5, 18, 13, 7),
)


def hat(struck):
    w = Worn('wide_hat/struck' if struck else 'wide_hat')
    # Keep the cane intact under the additive colour of the flash.
    w.dot = Sculpt.dot
    courses = []
    for i, spans in enumerate(COURSES):
        height = -21.45 + 1.45 * i - .105 * (len(spans) - 1)
        for j, (a, b) in enumerate(zip(spans, reversed(spans))):
            y = round(height + .21 * j, 2)
            courses.append((-a, y, -b, 2*a, 2, 2*b, cane(i, struck), {'grow': .08}))
    lift = (0, -1.85, 0)
    w.on('head', (0, 0, 0), *courses, over=lift)

    # The brow and cheek plates slide out independently over a helmet.
    w.on('head', (0, 0, 0), (-9, -16.38, -8.8, 18, 11, 2, steel), over=(0, 0, -1))
    for side in (-1, 1):
        w.on('head', (side * 3.8, 0, 0),
             (-1, -16.6, -8.27, 2, 11, 17, steel), over=(side, 0, 0))

        # Sink the braid into the cheeks. The helmet covers it in place.
        w.on('head', (side * 3.62, -2.94, -4.02),
             (-.5, -.4, -.5, 1, 8, 1, lace, {'grow': .1}),
             rot=(0, 0, side * 42))
    w.on('head', (0, 0, 0), (-2.5, -.65, -8.45, 5, 1, 4, lace))

    # A snapped shaft and the two shoulders of a broadhead.
    w.on('head', (6, -7.32, -8),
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
