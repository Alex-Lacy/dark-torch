"""Two kinds of flight. The long axis of each folded wing is local +Y."""
from PIL import Image

from sculpt import hexes, pick
from worn import ROOT, Worn

UMBER, OCHRE, GOLD, HONEY, WAX = hexes('583325 99532c d88938 f6b84e ffdf89')
SHELL = hexes('18151a 302526 394336 486854 82a377 d5d995')
BRONZE = hexes('18151a 412925 774029 aa6736 d69b51 f7d887')
DOWN = hexes('3b2318 5c4b40 95826c b9a88c ded2b8 f7f0dd')
CHAR, _, TAUPE, SAND, CREAM, IVORY = DOWN
RUSSET = (122, 74, 40)


def mirror(side, boxes):
    return [(x if side > 0 else -x-w, y, z, w, h, d, paint)
            for x, y, z, w, h, d, paint in boxes]


def shell(s, side):
    # Coordinates across the entire valve, including the steps of its dome.
    x, y = side*(s.X+.5) + 6.5, s.Y
    if s.face not in ('front', 'back'):
        if s.face == 'top':
            return pick(BRONZE, 4 - .42 * abs(s.Z - 3))
        if s.face == 'bottom':
            return SHELL[0 if s.Z < 3 else 1]
        return pick(BRONZE, 1 + (s.Z > 2) + (y < 8))
    if s.face == 'front':
        return pick(BRONZE, 1 if s.edge else 2 + (int(x) % 4 == 1))
    # Narrow sutural lip, fluted green lacquer, and a broken copper reflection.
    if x < 1:
        return SHELL[0]
    if x < 2:
        return pick(BRONZE, 4 - y / 9)
    bow = x + ((y - 10) / 9) ** 2
    stripe = int(bow) % 4
    band = y + .65*x + .16*(x-6)**2
    if y < 1 or bow > 10.7 or y > 21:
        return pick(BRONZE, 3.8 - y / 9 - (s.edge and y > 9))
    if 16 < band < 18.5 and stripe != 0:
        return BRONZE[3 if band < 18.5 else 2]
    return pick(SHELL, 3.45 - .046*y + 2*(6 < band < 10) + (stripe == 1) - (stripe == 0))


def joint_plate(s):
    return pick(SHELL, 2.7 + s.light + (s.y < 2) - (s.y >= s.h-1))


def claw(s):
    rim = s.face in ('front', 'back') and s.x == 0
    return pick(BRONZE, 2 + s.light + 2*rim + (s.y < 2) - (s.y >= s.h-1))


def leg(w, side):
    # A coxa over the shoulder and a bent tibia ending in a recurved hook.
    def joint(x, y, z, angle, *boxes):
        w.on('body', (side*x, y, z), *mirror(side, boxes),
             rot=(0, 0, side*angle), over=(side*.28, 1.05, -.95))
    w.on('body', (side*4.92, .38, 0),
         *mirror(side, [(-1.3, -2.6, -7.3, 5, 7, 15, joint_plate)]),
         over=(side*1.1, -.55, 0))
    w.on('body', (side*1.45, 1.22, 1.15), *mirror(side, [(0, 0, 0, 9, 4, 10, claw)]), over=(0, 0, 1))
    joint(4.72, .55, -2.85, 34, (-1.5, 0, -1.5, 3, 9, 3, claw))
    joint(2.35, 4, -3.08, -22, (-1.2, 0, -1, 2, 6, 2, joint_plate))
    joint(3.36, 6.4, -3.22, 58, (-1, 0, -.8, 2, 6, 2, claw),
          (-2.8, 4.55, -.45, 3, 1, 1, claw))


# Each entry gives the two edges of one row, measured from the hinge line.
FORE = [(0,3),(0,5),(0,7),(0,8),(0,9),(0,10),(0,11),(0,11),
        (-1,12),(-1,12),(-1,13),(-1,13),(-2,14),(-2,14),(-2,14),(-2,15),
        (-2,15),(-2,15),(-2,14),(-2,15),(-2,16),(-2,16),(-2,16),(-2,15),
        (-1,15),(0,16),(0,16),(1,16),(3,16),(4,15),(5,14),(7,15),
        (8,15),(10,14),(11,14),(12,13)]
HIND = [(0,3),(0,5),(0,7),(-1,8),(-2,9),(-2,10),(-3,11),(-3,12),
        (-4,12),(-4,13),(-4,13),(-5,14),(-5,14),(-5,14),(-5,14),(-5,14),
        (-5,13),(-5,12),(-5,13),(-5,13),(-4,13),(-4,12),(-3,11),(-4,11),
        (-4,10),(-3,10),(-3,9),(-2,8),(0,7),(1,6),(2,5)]
LANCE = [(0,2)]*3 + [(0,3)]*3 + [(0,4)]*4 + [(-1,5)]*5 + [(-2,6)]*7 + [
    (-3,7)]*7 + [(-3,6)]*4 + [(-2,6)]*3 + [(-1,5),(0,5),(1,4),(2,3)]
FAN = [(0,2),(0,3),(0,4),(0,5),(-1,5),(-1,6),(-2,6),(-2,7),
       (-3,7),(-3,8),(-4,8),(-4,8),(-5,8),(-5,8),(-6,8),(-6,8),
       (-6,8),(-6,8),(-6,7),(-5,7),(-5,7),(-5,7),(-4,6),(-4,6),
       (-4,6),(-3,5),(-3,5),(-2,4),(-1,4),(0,3),(1,3)]


def membrane(w, side, at, angle, shape, moth=False):
    lo, hi = min(a for a, b in shape), max(b for a, b in shape)

    def inside(x, y):
        return 0 <= y < len(shape) and shape[y][0] <= x < shape[y][1]

    def paint(s):
        if s.face not in ('front', 'back'):
            return None
        x, y = int(side*(s.X+.5)-.5), s.y
        if not inside(x, y):
            return None
        depth = next((i for i in range(1, 6) if not all(
            inside(x+u, y+v) for u,v in ((i,0),(-i,0),(0,i),(0,-i)))), 6)
        if depth == 1:
            return CHAR if moth else UMBER
        if not moth:
            # Long spars dividing translucent-looking cells.
            if x == shape[y][1]-2:
                return WAX
            if x == y//12 or (y > 15 and x == 1-(y-15)//5) or y+x == 30:
                return OCHRE
            return GOLD if depth == 2 or y < 10 else HONEY
        # The singe follows a succession of lobes, with a pale band inside it.
        outer = x > 6 or y > 20
        wave = (x + y//2) % 6
        if depth == 2 or (outer and depth == 3 and wave < 3):
            return RUSSET
        if outer and depth <= 4:
            return SAND if wave >= 2 else TAUPE
        fold = x - y//4
        if y < 7 or (y < 15 and fold in (0, 1)):
            return SAND
        if 15 <= y + (x-5)**2//9 <= 16 and x > 2:
            return SAND
        return CREAM if fold % 5 == 0 or depth == 3 or shape is HIND else IVORY

    w.on('body', (side*at[0], *at[1:]), *mirror(side, [(lo,0,0,hi-lo,len(shape),1,paint)]),
         rot=(5 if moth else 3, 0, -side*angle), over=(0,0,1), hem=3 if moth and angle < 20 else 0)


def fluff(s):
    strand = int(abs(s.X+.5)*2) // 2
    tip = (0, 2, 1, 3, 1, 0, 2)[strand % 7]
    if s.face in ('front','back') and s.y >= s.h-tip:
        return None
    if s.face == 'bottom':
        return None
    return pick(DOWN, 4.6 + s.light - (s.y+tip)*.39)


for flying in (False, True):
    suffix = '/open' if flying else ''
    beetle = Worn('elytron' + suffix)
    moth = Worn('moth_wings' + suffix)
    moth.on('body', (0,.35,2.2), (-7,0,0,14,7,6,fluff), (-4,1,4,8,10,4,fluff),
            over=(0,.85,1))
    for side in (-1,1):
        leg(beetle, side)
        # Both poses turn about the same pin near the middle of the shoulder.
        def lacquer(s, side=side):
            return shell(s, side)

        beetle.on('body', (side*3.4, 1.7, 4.25), *mirror(side, [
            (-6.5, 1, 0, 12, 17, 4, lacquer),
            (-6.2,-2.45, .3, 10, 5, 3, lacquer),
            (-6.3,15.85, .4, 10, 6, 3, lacquer),
            (-6,20.7, .8, 6, 4, 2, lacquer),
            (-5.9, .1, 3, 10, 20, 3, lacquer),
            (-5.6, 3, 5, 7, 14, 2, lacquer),
            (-5.3,18.5, 2.5, 5, 5, 2, lacquer)]),
            rot=(3, 0, -side*131 if flying else 0), over=(0,0,1))
        if flying:
            membrane(beetle, side, (2.6,2.86,3.6), 91, LANCE)
            membrane(beetle, side, (2,2.5,2.9), 56, FAN)
        moth.on('body', (side*3,1.24,3.3), *mirror(side, [(-3,0,-1,7,8,5,fluff)]),
                rot=(0,0,-side*32), over=(0,1,1))
        moth.on('body', (side*4.85,.1,0),
                *mirror(side, [(-1.3,-1.6,-5,4,5,15,fluff)]),
                over=(side*1.05,-.85,0))
        moth.on('body', (side*4.85,.1,-3.15), *mirror(side, [(-1.2,0,0,3,7,3,fluff)]),
                over=(side*1.05,-.85,-1))
        membrane(moth, side, (.85,1.2,4.25), 99 if flying else 4, FORE, True)
        membrane(moth, side, (2.65 if flying else 1.55,2.8,3.4), 49 if flying else 12, HIND, True)


def icon():
    colours = dict(zip('dpbghlc', [*SHELL, BRONZE[3]]))
    picture = Image.new('RGBA', (16,16))
    for y, row in enumerate((
        '.....dddddd.....',
        '...ddcggdgcdd...',
        '..dclhbdghhccd..',
        '.dchlghddhghgcd.',
        '.dhhghgddghggbd.',
        'dchghgbddgbgbbpd',
        'dggbgbcddcbgbbpd',
        'dgbgbbcddcbbgbpd',
        'dpbgbbpddpbbbbpd',
        '.dcbbbpddpbbpcd.',
        '.dpbcbpddpbcbpd.',
        '..dpbcpddpcbpd..',
        '..dppbpddpbppd..',
        '...dpppddpppd...',
        '....ddpddpdd....',
        '......dddd......')):
        for x, c in enumerate(row):
            if c != '.':
                picture.putpixel((x,y), colours[c])
    picture.save(ROOT / 'textures/item/relic/elytron.png')


icon()
