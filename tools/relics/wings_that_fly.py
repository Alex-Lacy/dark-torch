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


def scales(hind, bare):
    outline, veins, eye = (HIND, FAN, (39, 8)) if hind else (FORE, RADIAL, (50, -14))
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
            w.on('body', (side*2, 3.6 if hind else 2, 5.85 if hind else 6.85),
                 (low,0,-.5,width,length,1,scales(hind,bare),
                  {'share': 'lower' if hind else 'upper'}),
                 rot=(side*sweep, 180 if side < 0 else 0,
                      side*(drop-90 + (6 if hind else 0))), over=over)


for bare in (False,True):
    psyche(bare, '', 53, 20)
    psyche(bare, '/open', 0, 0)
    psyche(bare, '/beat', -17, 40)


AMBER = hexes('472627 804226 b96627 e49734 ffcb62 fff1ac')


def amber(panel):
    def paint(s):
        if s.face not in ('front','back'):
            return
        x, y = s.x if s.face == 'front' else 11-s.x, s.y + panel*20
        lo = max(0, 4-y//3, (y-49)//3)
        hi = min(11, 7+y//4, 11-max(0,y-51)//2)
        if not lo <= x <= hi:
            return
        if x in (lo,hi) or y == 59:
            return AMBER[0]
        if x == hi-1:
            return AMBER[4]
        # A long radial spar, branching towards the trailing edge.
        if (x == 6+y//24 or x == 6-(y-10)//5 and y >= 10 or
                x == 7-(y-29)//4 and y >= 29 or y+2*x in (23,47,61)):
            return AMBER[1]
        if y in (19,39) or x == lo+1:
            return AMBER[2]
        if (y+x) % 18 in (3,4,5):
            return AMBER[5]
        return AMBER[3] if x < 4 or y < 9 else None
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
            w.on('body', at, (-6,0,-.5,12,20,1,amber(i),{'share': str(i)}),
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
        halo.on('head', (0,-14.5,12.8), *boxes, rot=arc_rotation(tilt,22.5*i,phase),
                spin=speed, over=(0,-1,1))
