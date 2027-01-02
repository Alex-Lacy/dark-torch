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


def fall(phase, eyes):
    def paint(s):
        if s.face not in ('front', 'back'):
            return None
        x, y = s.X + .5, s.y
        t = y / s.h
        # Unequal forks at the foot of each fold.
        u = x + 1.6*sin(phase + 7*t)*t
        if abs(u) > s.w*.5*(1-t**2.6) + .5 or t > .78 and -2 < u < -.6:
            return None
        for face, height, closed in eyes:
            if s.face == face:
                dx = abs(x)
                dy = y - int(height*s.h)
                if 1 < dx < 5 and dy == (0 if dx < 4 else -1):
                    return LIGHT[0 if closed or dx > 3 else 1]
                if not closed and dx == 2.5 and dy == 1:
                    return LIGHT[0]
        ridge = abs(u + 1.4*sin(phase + 5*t))
        return INK[3 if ridge < 1.3 and t < .56 else 2 if ridge < 3 else 1 if ridge < 5 else 0]
    return paint


def rise(first):
    w = Worn('araphel/risen_1' if first else 'araphel/risen')
    r = 20 if first else 44
    w.on('body', (0, -2 if first else -6, 7 if first else 8.5),
         (-r, -r, -.5, 2*r, 2*r, 1, eclipse),
         (-.5, -14 if first else -30, -.5, 1, 28 if first else 60, 1, sun_edge),
         over=(0, 0, 1))

    w.on('head', (0, 0, 0), (-11, -19, -11, 22, 21, 22, hood),
         (-10, -18, -13, 20, 19, 4, hood),
         (-9, -21, -10, 18, 4, 20, velvet),
         (-6, -22, -6, 12, 3, 14, velvet))
    w.on('body', (0, 0, 0), (-10.5, -1, -6.5, 21, 28, 13, velvet))
    for leg, offset in (('left_leg', .3), ('right_leg', -.3)):
        w.on(leg, (0, offset, offset), (-5.5, 0, -5.5, 11, 26, 11, velvet))

    for side in (-1, 1):
        # Two turns of the cowl, then the narrower ends hanging down the chest.
        w.on('body', (side*3.4, 1, -.65 + side*.23),
             (-8, -3, -8, 16, 7, 16, velvet), rot=(0, 0, -side*17))
        w.on('body', (side*2.4, 1, -4.9),
             (-6, 0, -1, 12, 19 if first else 42 + side*4, 2, fall(side, [])),
             rot=(-4, side*14, -side*(3 if first else 9)), sway=2, hem=3)

    w.pair('arm', (0, 0, 0),
           (-4.5, -5, -6.5, 13, 13, 13, velvet),
           (-4.25, 6, -6.25, 13, 17, 13, velvet),
           (-5, 5, -7, 14, 5, 14, velvet),
           *[(x, 22, -3, 2, h, 6, velvet) for x, h in
             ((-2.6, 4), (-.2, 6), (2.2, 5), (4.6, 3))], wide=True)

    for side in (-1, 1):
        # A return down either flank closes the profile between arm and train.
        w.on('body', (side*6, 2, 1),
             (-5, 0, -1, 10, 18 if first else 51 + 3*side, 2, fall(4*side, [])),
             rot=(6, side*72, -side*(6 if first else 17)), sway=3, hem=12)

    # From the spine outwards. Front and back have different sleepers.
    train = [
        (0, 5, 16, 80, 19, 2, [('back', .42, False)]),
        (-2, 4.6, 14, 73, 15, -10, []),
        (2, 4.3, 14, 69, 13, 12, []),
        (-4, 4, 14, 65, 21, -18, [('back', .51, True)]),
        (4, 3.7, 14, 61, 23, 21, [('back', .41, False)]),
        (-5, 3.3, 14, 55, 12, -25, [('front', .58, False)]),
        (5, 3, 14, 59, 10, 23, [('front', .55, True)]),
        (-6, 2, 11, 39, 19, -34, []),
        (6, 1.7, 11, 51, 15, 29, []),
    ]
    twist = (5, -22, 26, 11, -13, -16, 14, -38, 44)
    for i, (x, z, width, length, pitch, spread, eyes) in enumerate(train):
        height = round(length*.31) if first else length
        w.on('body', (x, .3, z),
             (-width/2, 0, -1, width, height, 2, fall(i*2, eyes)),
             rot=(pitch*.4 if first else pitch, twist[i], -spread*(.25 if first else 1)),
             over=(0, 0, 1), sway=2 + i%3, hem=9 + i)


rise(False)
rise(True)
