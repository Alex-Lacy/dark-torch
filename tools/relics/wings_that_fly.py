"""Hinged wings of chitin and scales, and the Seraph's wheels."""
from math import asin, atan2, cos, degrees, hypot, radians, sin

from PIL import Image, ImageDraw

from relics.wings import leg, wing_case
from sculpt import hexes, pick
from worn import Worn

# Across the wing from the hinge, then down from the leading spar.
FORE = [(0,-1),(11,-9),(26,-18),(45,-26),(59,-30),(69,-30),(73,-28),
        (73,-23),(70,-17),(66,-14),(66,-10),(62,-6),(59,-6),(57,-2),
        (53,0),(49,-1),(46,2),(40,3),(36,2),(30,4),(19,4),(0,1)]
HIND = [(0,-2),(19,-3),(34,-3),(48,0),(52,4),(52,9),(49,11),(49,14),
        (45,17),(41,17),(37,20),(31,20),(27,18),(24,19),(22,18),
        (20,18),(19,23),(16,23),(16,16),(10,12),(5,6),(0,3)]
RADIAL = [
    [(1,0),(24,-8),(40,-15),(58,-19),(72,-27)],
    [(21,-7),(30,-6),(40,-8),(40,-15),(47,-27)],
    [(30,-6),(39,-2),(49,-1)], [(40,-8),(51,-7),(59,-6)],
    [(58,-19),(61,-13),(67,-14)], [(23,-8),(28,-18)],
    [(2,0),(23,0),(36,2)]]
FAN = [
    [(0,0),(16,4),(28,4),(47,1)], [(28,4),(31,10),(41,17)],
    [(16,4),(18,9),(26,12),(31,10)], [(26,12),(27,18)],
    [(18,9),(15,16)], [(0,1),(13,10),(18,20)], [(13,10),(18,9)],
    [(38,3),(42,10),(49,11)]]
BLUE = hexes('201c34 35375e 49578c 6379b6 91abe0 c4d9f5')
ROSE = hexes('26192c 5c2e4b 934866 bc6385 e493a6 ffcdca')
GLASS = hexes('383944 555962 777e87 9ea6ac c4ced2 eff6f4')
EYE = hexes('161324 352544 b66955 f5bf68 fff0bd fffff7')


# Closed wings are pleated along the veins. Draw the exposed scales in
# the same UV rectangles, with the forewing swept outside the lower eye.
CLOSED_FORE = [(-4,0),(2,0),(8,4),(12,10),(14,17),(14,27),(12,35),
               (10,38),(8,37),(8,32),(6,30),(6,27),(2,24),(-1,20),
               (-3,14),(-4,8)]
CLOSED_HIND = [(-3,0),(2,0),(9,6),(13,17),(13,24),(11,31),(8,34),
               (5,34),(3,36),(1,36),(0,33),(-2,31),(-3,24)]
FOLDS = [[(0,1),(5,10),(10,13),(13,23)],[(5,10),(3,15),(-2,17)],
         [(3,15),(2,23)],[(10,13),(11,7)],[(7,23),(10,31),(10,36)]]
PLEATS = [[(0,1),(3,18),(0,26)],[(3,18),(8,23),(12,23)],
          [(8,23),(6,30),(7,34)],[(3,18),(7,10)]]


def scales(hind, bare, closed=False):
    outline, veins, eye = (HIND, FAN, (39, 8)) if hind else (FORE, RADIAL, (50, -14))
    if closed:
        outline, veins, eye = ((CLOSED_HIND, PLEATS, (3,28)) if hind else
                               (CLOSED_FORE, FOLDS, (6,18)))
        # Map the drawn widths to the transverse coordinate of each sheet.
        def transverse(x):
            return x if hind else -x-1
        outline = [(y,transverse(x)) for x,y in outline]
        veins = [[(y,transverse(x)) for x,y in line] for line in veins]
        eye = eye[1], transverse(eye[0])
    ramp = GLASS if bare else ROSE if hind else BLUE
    iris = GLASS if bare else EYE
    mask = Image.new('1', (80, 64))
    ink = ImageDraw.Draw(mask)
    ink.polygon([(x,y+32) for x,y in outline], fill=1)
    for line in veins:
        ink.line([(x,y+32) for x,y in line], fill=0)
    cells = mask.copy()
    ink.polygon([(x,y+32) for x,y in outline], fill=1)

    def inside(x, y):
        return 0 <= x < 74 and -30 <= y <= 23 and mask.getpixel((x,y+32))

    def paint(s):
        if s.face not in ('front', 'back'):
            return
        x, y = s.y, -s.X-1
        if not inside(x,y):
            return
        u, v = x-eye[0], y-eye[1]
        radius = hypot(u, v) * (1.28 if hind else 1)
        if closed:
            radius *= 1.45
        if radius < (6 if hind else 7.6):
            if -2 <= u <= -1 and -2 <= v <= -1:
                return iris[5]
            return iris[0 if radius < 3 else 4 if radius < 4 else 3 if radius < 5
                        else 0 if radius < 6.5 else 2]
        depth = next((i for i in range(1,7) if not all(
            inside(x+a,y+b) for a,b in ((i,0),(-i,0),(0,i),(0,-i)))), 7)
        if depth < 3:
            return ramp[0]
        if depth <= 4:
            spots = (x-2*y if hind else x-y) % 9
            return ramp[5 if x > 18 and 2 <= spots <= 4 else 1]
        if not cells.getpixel((x,y+32)):
            return ramp[1]
        # Pale crescents just inside the margin. On denuded wings the space
        # between the ribs is clear except where the light catches the film.
        streak = (x+y*2) % 25
        if bare:
            if depth > 5 and 5 < streak < 21:
                return None
            return ramp[5 if streak < 2 else 3 if streak > 4 else 4]
        if depth == 5:
            return ramp[4]
        return pick(ramp, 2 + min(x,35)/22 - y/27 + (radius < 9)
                    + (10 < x+y < 14) - (depth == 6))
    return paint


def thorax(s):
    return pick(BLUE,
                1.4 + s.light + (s.y < 2) - (s.y % 5 == 4))


def psyche(bare, state, sweep, drop):
    w = Worn('psyches_wings' + ('/bare' if bare else '') + state)
    over = (0,0,1.15)
    w.on('body', (0,1,2.15), (-3,0,0,6,12,9,thorax),
         (-2,2,7.6,4,14,3,thorax), over=over)
    for side in (-1,1):
        w.on('body', (side*2,2,5.82), (-2,-2,-4,4,8,7,thorax),
             rot=(0,0,-side*12), over=over)
        # Local +Y runs out to the tip. Turn over the left-hand sheet so
        # both halves can use the very same patch of scales.
        for hind in (False,True):
            low, width, length = (-24,27,53) if hind else (-5,35,74)
            at = (side*2, 3.6 if hind else 2, 5.85 if hind else 6.85)
            rot = (side*sweep, 180 if side < 0 else 0, side*(drop-90 + (6 if hind else 0)))
            if not state:
                at = (side*(1.65 if hind else 2.5), 3.6 if hind else 2, 5.1 if hind else 6.35)
                rot = (-side*sweep if hind else side*sweep, 180 if (side < 0) != hind else 0, 0)
            w.on('body', at,
                 (low,0,-.5,width,length,1,scales(hind,bare,not state),
                  {'share': 'lower' if hind else 'upper'}),
                 rot=rot, over=over)


for bare in (False,True):
    psyche(bare, '', 3, 90)
    psyche(bare, '/open', 0, 0)
    psyche(bare, '/beat', -17, 40)


AMBER = hexes('472627 804226 b96627 e49734 ffcb62 fff1ac')


# Trace a single rounded hindwing across the two transverse creases.
BEETLE = [(0,17),(9,13),(20,8),(26,4),(34,1),(39,0),(46,0),(51,2),
          (55,5),(58,10),(59,14),(59,18),(57,22),(53,25),(46,27),
          (31,27),(17,25),(8,23),(0,20)]
SPARS = [[(0,19),(19,19),(31,20),(40,19),(51,20),(58,18)],
         [(8,19),(20,14),(33,11),(40,12),(48,9),(53,4)],
         [(20,14),(25,8),(33,2)],[(25,8),(33,11),(37,6),(39,0)],
         [(31,20),(33,11)],[(40,19),(48,15),(48,9)],
         [(48,15),(59,14)],[(51,20),(53,25)],[(19,19),(28,26)]]


def amber(panel, closed):
    skin = Image.new('L', (60,28))
    pen = ImageDraw.Draw(skin)
    pen.polygon(BEETLE, fill=1, outline=2)
    for vein in SPARS:
        pen.line(vein,fill=3)

    def paint(s):
        if s.face not in ('front','back'):
            return
        x, y = int(s.X)+18, s.y + panel*20
        if closed:
            # The trailing fan gathers lengthwise under the narrow valve.
            if not 12 <= x < 24:
                return
            x = (x-12)*27//11
        cell = skin.getpixel((y,x))
        if not cell:
            return
        if cell == 2 or y in (19,39):
            return AMBER[0]
        if cell == 3:
            return AMBER[1]
        if y in (20,40):
            return AMBER[5]
        if y in (18,38) or x >= 24:
            return AMBER[3]
        if 3 <= (y+x//2)%19 <= 5:
            return AMBER[5 if (y+x//2)%19 == 4 else 4]
        if x >= 22 or y < 12 or skin.getpixel((y,max(0,x-1))) in (0,2,3):
            return AMBER[4]
    return paint


def elytron(state, stroke):
    w = Worn('elytron' + state)
    for side in (-1,1):
        leg(w,side)
        wing_case(w,side,bool(state))
        # Three ten-pixel leaves, stacked in a Z beneath the closed case.
        # In flight each successive fold retains a little camber.
        reach, z = 0, 3.55
        for i, bend in enumerate((2,6,11)):
            if state:
                at = (side*(3.4 + reach*sin(radians(stroke))),
                      1.75 + reach*cos(radians(stroke)), z)
                rot = (side*bend, 0 if side > 0 else 180, -side*stroke)
            else:
                at = (side*3.4, 11.75 if i == 1 else 1.75, 3.77-.6*i)
                rot = (180 if i == 1 else 0, 0 if side > 0 else 180, 0)
            w.on('body', at, (-18,0,-.5,28,20,1,amber(i,not state),{'share': str(i)}),
                 rot=rot, over=(0,0,1))
            reach += 10*cos(radians(bend))
            z += 10*sin(radians(bend))


elytron('',0)
elytron('/open',96)
elytron('/beat',51)


HOT = hexes('8e3212 d9590e f9971d ffc839 fff18a fffff1')
LID = hexes('321720 88311b d7681d ffb630 fff5c4 ffffff')


def flame(long):
    # Each arc carries a swept tongue of fire above the white-hot rim.
    rows = ('........2','......23.','.....23..','..1.233..',
            '..22343.1','.2344432.','234554432','455555554','333444333')
    def paint(s):
        if s.face == 'bottom':
            return HOT[3], True
        if s.face not in ('front','back'):
            return
        x = int(s.X+4.5)
        y = s.y
        if not long and y < 6:
            y = 2*y-5
        if y >= 0 and rows[y][x] != '.':
            return HOT[int(rows[y][x])], True
    return paint


def watching(s):
    if s.face not in ('front','back'):
        return
    rows = ('..11111..','.1244421.','124504421','044000440',
            '124404421','.1244421.','..11111..')
    code = rows[s.y][s.x]
    if code != '.':
        return LID[int(code)], int(code) >= 3


def arc_rotation(tilt, angle, phase):
    # Express Rz(phase) Rx(tilt) Rz(angle) as the game's ZYX rotations.
    # Spin adds to phase, so each wheel precesses as a single rigid piece.
    t, a = radians(tilt), radians(angle)
    return (degrees(atan2(sin(t)*cos(a),cos(t))),
            -degrees(asin(sin(t)*sin(a))),
            phase + degrees(atan2(cos(t)*sin(a),cos(a))))


halo = Worn('seraphs_halo/full')
for tilt, phase, speed, radius in ((12,-15,1.6,20),(53,35,-2.1,16)):
    for i in range(16):
        offset = .3*(i%2)
        boxes = [(-4.5,-radius-7,-1+offset,9,9,2,flame(i%2 == 0))]
        if i%4 == 1:
            boxes.append((-4.5,-radius-3.5,-1.8,9,7,4,watching))
        halo.on('head', (0,-18,12.8), *boxes, rot=arc_rotation(tilt,22.5*i,phase),
                spin=speed, over=(0,-1,1))
