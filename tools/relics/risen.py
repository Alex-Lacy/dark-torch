"""Araphel in flight. The first breath and the full eclipse."""
from math import atan2, cos, hypot, radians, sin

from sculpt import hexes
from worn import Worn

INK = hexes('030309 0d0c1d 171924 272b36')
LIGHT = hexes('58627b 8898b3 bdcee6 effaff')


def eclipse(s):
    if s.face not in ('front', 'back'):
        return None
    x, y = s.X + .5, s.Y + .5
    radius = 30 if s.w == 88 else 14
    r, a = hypot(x, y), atan2(y, x)
    edge = r - radius
    # Break the corona into beads, with longer tongues swept around four points.
    fire = cos(7*a) + sin(13*a) + .6*cos(31*a)
    for angle, length in ((-115, 13), (-32, 8), (11, 11), (148, 7)):
        t = a - radians(angle)
        across = abs(r*sin(t) - .12*edge)
        reach = length * radius / 30
        if cos(t) > 0 and -1.7 < edge < reach and across < .55 + 2.4*(1-edge/reach)**4:
            return LIGHT[3 if across < 1 or edge < 1 else 2], True
    if edge < -1:
        return (0, 0, 0)
    if edge < 0:
        return (LIGHT[3 if fire > .3 else 1], True) if fire > -.9 else (0, 0, 0)
    if edge < .42 + fire*.65:
        return LIGHT[2 if fire > 1.1 else 0], True


def sun_edge(s):
    """The narrow edge seen when the eclipse turns sideways."""
    if s.face in ('left', 'right'):
        if s.y < 2 or s.y > s.h-4 or 8 <= s.y < 12:
            return LIGHT[1], True
        return INK[1]


def velvet(s):
    if s.face == 'top':
        return INK[3 if s.y < 2 else 2]
    if s.face == 'bottom':
        return INK[0]
    fold = (s.round + round(1.3*sin(s.y*.22))) % 9
    shade = 1 if fold < 3 else 2
    if s.y < 2 or (fold == 4 and s.y < s.h*.6):
        shade += 1
    return INK[shade if s.y < s.h-2 else shade-1]


def hood(s):
    if s.face == 'back' and s.Z < 0:
        return None
    if s.face == 'front':
        # Keep the full eye line clear, even inside the turned-back lip.
        x = abs(s.X + .5)
        if -14 <= s.Y < 1 and x < min(7, 5 + (s.Y + 14), 5 - s.Y):
            return None
        return INK[0 if x < 8 else 1]
    return velvet(s)


# Each motif starts on the upper fold. Stagger the lids by a texel.
LIDS = {
    'shut': ('#.....#', '.##.##.'),
    'breast': ('.##......', '#o+#..##.', '.##..#+o#', '......##.'),
    'low': ('.......###.', '.###..#++o#', '#o++#..###.', '.###.......'),
    'spine': ('..###..........', '##+o+##...###..', '.##.##..##+o+##',
              '...#.....##.##.', '...........#...'),
}


def fold(index, tip, eye):
    def paint(s):
        x, y = s.x, s.y
        if s.face not in ('front', 'back'):
            if not tip and s.face in ('left', 'right'):
                return INK[1]
            return None
        if eye and s.face == eye[0]:
            motif = LIDS[eye[1]]
            row = y - round((s.h - len(motif))*eye[2])
            col = x - (s.w - len(motif[0])) // 2
            if 0 <= row < len(motif) and 0 <= col < len(motif[row]):
                mark = motif[row][col]
                if mark == '#':
                    return LIGHT[0 if eye[1] == 'shut' or row > 2 else 1]
                if mark == '+':
                    return LIGHT[0]
                if mark == 'o':
                    return INK[0]
        t = y / s.h
        u = s.X + .5 + sin(index + (t + tip)*4)*1.1
        if tip:
            if abs(u) > s.w*.5*(1-t**2.2) or (t > .64 and -2.6 < s.X < -1):
                return None
        ridge = abs(u - sin(index*2 + (t + tip)*3))
        if ridge < 1.1 and t < .67 and not tip:
            return INK[3]
        return INK[2 if ridge < 2.5 else 1 if ridge < 4 else 0]
    return paint


def mantle(w, first):
    # x, depth, width, length, pitch, twist, parting below the knee, sleeper.
    # A close lining, a second longer fall over it, then the side and chest folds.
    strips = [
        (-5, 3.65, 11, 58, 2, -7, -13, None),
        (-2, 3.95, 10, 62, 3, 6, -5, None),
        (2, 3.55, 11, 59, 2, -6, 7, None),
        (5, 3.85, 10, 56, 3, 8, 14, None),
        (-6, 4.5, 11, 62, 3, -6, -20, ('back', 'shut', .79)),
        (6, 4.6, 11, 65, 3, 7, 16, ('back', 'shut', .82)),
        (-2.7, 4.42, 10, 67, 3, -3, -11, None),
        (2.7, 4.35, 10, 63, 3, 4, 8, None),
        (0, 5.16, 17, 71, 4, 0, -2, ('back', 'spine', .83 if first else .68)),
        (-5.5, .6, 14, 54, 1, -78, -10, None),
        (5.5, .9, 14, 57, 2, 77, 13, None),
        (-2.85, -4.4, 11, 55, -4, -5, -10, ('front', 'low', .63 if first else .78)),
        (2.75, -4.55, 10, 52, -3, 6, 13, ('front', 'breast', .28)),
        (0, -3.86, 8, 59, -3, 0, 3, None),
    ]
    for i, (x, z, width, length, pitch, twist, spread, eye) in enumerate(strips):
        knee = 15 if first else 36
        end = 23 if first else length
        # Parent sway isn't inherited. Overlap the knee and keep the upper
        # swing small so the lower fold can lift without opening a seam.
        root = w.on('body', (x, .4, z),
                    (-width/2, 0, -1, width, knee+2, 2, fold(i, False, eye)),
                    rot=(pitch, twist, 0), sway=.45, hem=.6)
        w.on('body', (0, knee/2, .18 if z > 0 else -.18),
             (-width/2, -2, -1, width, end-knee+2, 2, fold(i, True, None)),
             rot=(1 if first else 4, 0, -spread*(.2 if first else 1)),
             under=root, sway=2+i%3, hem=5 if z < 0 else 12+i%4)


def glove(s):
    if s.face == 'front':
        return INK[3 if s.x == 0 else 2]
    return velvet(s)


def rise(first):
    w = Worn('araphel/risen_1' if first else 'araphel/risen')
    r = 20 if first else 44
    w.on('body', (0, -.7 if first else -6, 6.15),
         (-r, -r, -.5, 2*r, 2*r, 1, eclipse, {'grow': .04}),
         (-.5, -14 if first else -30, -.5, 1, 28 if first else 60, 1, sun_edge))

    w.on('head', (0, 0, 0), (-11, -19, -11, 22, 21, 22, hood),
         (-10, -18, -13, 20, 19, 4, hood),
         (-9, -21, -10, 18, 4, 20, velvet),
         (-6, -22, -6, 12, 3, 14, velvet))
    w.on('body', (0, 0, 0), (-10.5, -2.5, -6.5, 21, 29, 13, velvet))
    for leg, offset in (('left_leg', .3), ('right_leg', -.3)):
        w.on(leg, (0, offset, offset), (-6, -2, -6, 12, 29, 12, velvet))

    for side in (-1, 1):
        # Two turns of the cowl, then the narrower ends hanging down the chest.
        w.on('body', (side*3.4, 1, -.65 + side*.23),
             (-8, -3, -8, 16, 7, 16, velvet), rot=(0, 0, -side*17))
    w.pair('arm', (0, 0, 0),
           (-4.5, -6.5, -6.5, 13, 15, 13, velvet),
           (-4.25, 6, -6.25, 14, 17, 13, velvet),
           (-5, 5, -7, 14, 5, 14, velvet),
           *[(x, 22, -6.6, 2, h, 6, glove) for x, h in
             ((-.9, 6), (1.8, 8), (4.5, 7), (7.2, 5))], wide=True)

    mantle(w, first)


rise(False)
rise(True)
