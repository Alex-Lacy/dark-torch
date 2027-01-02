"""Alternate fittings. Each is a separate worn shape, with no item registration."""
from sculpt import hexes, pick
from worn import Worn

FRONT = (0, 0, -1)
BACK = (0, 0, 1)
STEEL = hexes('232b3f 404f67 788da6 b5cadb edf5fa')
GOLD = hexes('563119 995824 ce8b36 f2be57 fff0ab')
BONE = hexes('584539 90795e c8b795 e9dcbd fff8e4')
HIDE = hexes('331d16 673821 985331 c8854d eeb87a')
INK = hexes('111421 222939 3c495a 637387 94a9b9')


def facet(ramp, lit=False):
    def paint(s):
        u, v = (s.x + .5) / s.w, (s.y + .5) / s.h
        shade = 3.6 + s.light - 1.9*v - 4*(u-.34)**2
        if s.w > 2 and s.x == s.w-1:
            shade -= .9
        if s.h > 2 and s.y == 0:
            shade += .8
        colour = pick(ramp, shade)
        return (colour, True) if lit else colour
    return paint


steel, gold, bone, hide, iron = map(facet, (STEEL, GOLD, BONE, HIDE, INK))


def wrap(w, part, y, high, paint):
    """Four overlapping corners slide apart over armour. Only the outer faces are sewn."""
    cx = -1 if part == 'right_arm' else 1 if part == 'left_arm' else 0
    rx = 4 if part in ('head', 'body') else 2
    rz = 4 if part == 'head' else 2
    extra = .55 if part.endswith('leg') else 1
    # Allow for the full travel of both corners, including slim sleeves.
    width = 2*rx + (4 if cx else 2 if extra < 1 else 3)
    depth = 2*rz + (2 if extra < 1 else 3)
    for x, side in ((-1, 'right'), (1, 'left')):
        for z, end in ((-1, 'front'), (1, 'back')):
            lip = .19 if x == z else .32
            def seam(s, faces=(side, end)):
                if s.face in faces:
                    return paint(s)
            w.on(part, (cx+x*(rx+lip), y, z*(rz+lip)),
                 (-width if x > 0 else 0, 0, -depth if z > 0 else 0, width, high, depth, seam),
                 over=(x*(1.35 if cx else extra), 0, z*extra))


# The four fingers of the Divider split in pairs, right down to the knuckles.
for resting in (False, True):
    w = Worn('divider_bold' + ('/resting' if resting else ''))
    arm = 'right_arm'
    seam = iron if resting else facet(hexes('23588e 329ccc 67ddff aff5ff f7ffff'), True)
    wrap(w, arm, 5.35, 9, lambda s: BONE[1] if s.y in (0, 7) else BONE[2])
    w.on(arm, (-1, 7.6, -2.55), (-1, -4, -1.6, 2, 10, 2, seam), over=FRONT,
         beat=0 if resting else .075)
    for k in (-1, 1):
        w.on(arm, (-1+k*1.24, 7.6, -2.83),
             (-1.5, -4.5, -1, 3, 9, 3, bone),
             (-1.25, 3.8, -1.35, 3, 3, 3, bone),
             (-1.6+k*1.9, -3.1, -.7, 3, 7, 2, bone),
             (-1.4+k*2, 3.3, -1.1, 3, 3, 2, bone),
             rot=(0, 0, k*3), over=FRONT)
    w.on(arm, (-3.38, 7.4, -1.7), (-1, -3, -2, 2, 7, 4, bone),
         rot=(-20, 0, 13), over=(-1.3, 0, -1))


# Ten tally lights on a silver circlet, with six of the debts paid.
w = Worn('crown_of_tithes_bold')
wrap(w, 'head', -7.8, 6, lambda s: STEEL[(4, 2, 1, 2, 3, 0)[s.y]])
ice = facet(hexes('174476 2074ae 39b6f2 93e9ff e8ffff'), True)
for i, x in enumerate((-3.5, -1.8, 0, 1.8, 3.5)):
    h = (8, 5, 10, 5, 8)[i]
    w.on('head', (x, -6.35, -4.48), (-1.5, -h+.5, -1, 3, h, 2, steel),
         (-.6, -h-1, -.76, 1, 3, 2, steel),
         rot=(0, 0, x*6), over=FRONT)
    for row in range(2):
        w.on('head', (x, -6.55+row*1.15, -5.02), (-1, -.95, -.6, 2, 2, 1,
             ice if 5*row+i < 6 else iron), over=FRONT)
w.on('head', (0, -6.7, -5.52), (-2, -2, -.6, 4, 4, 2, steel),
     (-1.5, -1.5, -1.25, 3, 3, 1, facet(hexes('112039 194578 277fb7 65cefa c2f8ff'))),
     rot=(0, 0, 45), over=FRONT)
for k in (-1, 1):
    w.on('head', (4.36*k, -6.6, 1), (-1, -6, -1.5, 2, 7, 3, steel),
         rot=(-26, 0, k*12), over=(k, 0, 0))


# One continuous steel skin. Cut the opening up to the brow at the front
# and let the sides descend into the nape. The crest joins over both edges.
def skull(s):
    if s.face == 'bottom':
        return None
    if s.face == 'top':
        return pick(STEEL, 4 - ((s.x-7)**2 + (s.y-7)**2)/74)
    edge = min(s.x, s.w-1-s.x)
    lip = 8 if s.face == 'front' else 15
    if s.face in ('left', 'right'):
        rear = s.x if s.face == 'left' else s.w-1-s.x
        lip = min(15, 9 + rear//2)
    if s.y >= lip:
        return None
    if s.y == lip-1:
        return STEEL[0]
    return pick(STEEL, 3.7 + s.light - .22*s.y - .55*max(0, 3-edge)
                + (.9 if 4 <= s.x+s.y//3 <= 6 else 0))


w = Worn('helmet_of_salvation_bold')
w.on('head', (0, -8.55, 0), (-10.5, 0, -10.5, 21, 15, 21, skull),
     (-1, -.85, -11, 2, 1, 22, gold),
     (-1, -.55, -11.4, 2, 9, 2, gold, {'grow': .1}),
     (-1, -.55, 9.4, 2, 14, 2, gold, {'grow': .1}), over=(0, -1, 0))
for k in (-1, 1):
    # The ivory facing turns in towards the jaw, leaving both eyes clear.
    w.on('head', (k*4.22, -4.85, -4.22),
         (-1, -1, -1, 2, 9, 6, steel),
         (-1.25, .3, -1.6, 3, 7, 2, bone),
         (-1.1, .3, -2.25, 2, 2, 2, gold),
         rot=(6, -k*8, k*5), over=(k*.75, -.65, -.75))


# Slung from the left shoulder. Three white flights with blue nocks.
w = Worn('full_quiver_bold')
russet = facet(hexes('471b13 863418 b85424 dc7535 f4a85d'))
for k in (-1, 1):
    w.on('body', (k*3.4, .1, 0), (-1, -.7, -6.8, 2, 1, 14, hide), over=(0, -1, 0))
    w.on('body', (k*1.7, 2.7, -2.36), (-1.1, -7, -.5, 2, 14, 1, hide),
         rot=(0, 0, k*33), over=FRONT)
w.on('body', (0, 5.25, -2.7), (-2, -2, -.65, 4, 4, 2, gold),
     (-1, -1, -1.2, 2, 2, 1, hide), rot=(0, 0, 45), over=FRONT)
w.on('body', (0, 8, -2.38), (-1.5, -5, -.5, 3, 11, 1, hide), over=FRONT)
wrap(w, 'body', 10.1, 2, hide)
w.on('body', (0, 5, 2.35), (-1, -13, -.7, 2, 26, 2, hide), rot=(0, 0, 34), over=BACK)
w.on('body', (-1.78, 5, 2.58), (-1, -13, -.7, 2, 26, 1, hide),
     rot=(0, 0, -17), over=BACK)
tilt = (0, 0, 31)
w.on('body', (0, 5, 4), (-3, -10, -3, 6, 23, 6, russet),
     (-3.5, -11.5, -3.5, 7, 3, 7, gold), (-3.6, -9, -3.7, 7, 2, 7, hide),
     (-3.25, 10.4, -3.25, 7, 2, 7, gold), (-2.6, 12, -2.6, 5, 2, 5, hide),
     (-.5, -7.4, 2.6, 1, 17, 1, hide), rot=tilt, over=BACK, sway=2)
flight = facet(hexes('344257 5996a6 9ed6df e2f9f7 fffff6'))
for i, (x, z, h) in enumerate(((1.75, 4.45, 12), (2.65, 5.15, 15), (3.65, 4.1, 13))):
    w.on('body', (x, .8, z), (-.5, -h, -.5, 1, h+3, 1, hide),
         (-1.5, -h+.5, -.86, 3, 5, 2, flight),
         (-.7, -h-.6, -.65, 2, 2, 2, bone),
         rot=(0, 0, 15+i*16), over=BACK, sway=2)


# Raised gold edges around matte white enamel. A dark cut inside the flame
# keeps the two pieces legible even with the sun behind the wearer.
white = facet(hexes('797265 b0ab9f d8d3c8 f3eee4 fffef7'))
flame = ('....g..', '...gy..', '..gyg..', '..gygg.', '.gyygyg', 'gyy.gyg', 'gyg..yg', '.ggggg.', '..ggg..')


def inlay(w, piece, box, x, y):
    w.paint(piece, box, 'front', x, y, flame, {'g': GOLD[1], 'y': GOLD[3]})


w = Worn('shield_of_faith_bold')
wrap(w, 'left_arm', 4.6, 8, lambda s: hide(s) if s.y in (0, 1, 5, 6) else None)
w.on('left_arm', (1.7, 6.4, -2.6), (-3, -3, -1, 7, 6, 3, hide), over=FRONT)
shield = w.on('left_arm', (2, 6.3, -3.55),
              (-6.5, -7, -1, 13, 11, 2, steel),
              (-5.5, -5.6, -1.45, 11, 12, 2, steel),
              (-3.5, 5.5, -1, 7, 3, 2, steel),
              (-2, 7.7, -.7, 4, 2, 2, steel),
              (-5.5, -6, -1.9, 11, 9, 2, white),
              (-4.5, -4, -2.25, 9, 10, 2, white),
              (-2.5, 5.3, -1.65, 5, 2, 1, white),
              (-1.5, -8, -1.75, 3, 3, 2, gold),
              rot=(0, -12, -7), over=(.35, 0, -1))
inlay(w, shield, 5, 1, 1)


w = Worn('pectoral_of_righteousness_bold')
wrap(w, 'body', 5.6, 3, white)
for k in (-1, 1):
    w.on('body', (2.8*k, -.15, 0), (-1.5, -.5, -6.5, 3, 1, 13, white),
         over=(0, -.9, 0))
    w.on('body', (k*2.8, .25, -2.43), (-1.5, -1.5, -.5, 3, 9, 1, white),
         (-1.8, 1.5, -.9, 4, 2, 2, gold), over=FRONT)
    w.on('body', (k*1.55, 3, 2.41+k*.16), (-1.5, -7, -.6, 3, 16, 1, white),
         rot=(0, 0, k*25), over=BACK)
w.on('body', (0, 6.15, 2.85), (-2, -2, -.7, 4, 4, 2, gold),
     rot=(0, 0, 45), over=BACK)
plate = w.on('body', (0, 5.2, -2.91),
             (-7.5, -6, -1, 15, 11, 2, gold),
             (-6.5, -4.4, -1.3, 13, 12, 2, gold),
             (-4.5, 7, -.8, 9, 2, 2, gold),
             (-6.5, -5, -1.65, 13, 9, 2, white),
             (-5.5, -4, -2, 11, 10, 2, white), over=FRONT)
inlay(w, plate, 4, 2, 0)
for k in (-1, 1):
    w.on('body', (k*3.55, 4.2, -2.88), (-1, -5, -1.3, 2, 11, 3, gold),
         rot=(0, -k*24, k*8), over=FRONT)


# Og's knuckle irons. Recessed, graduated bars between the four sliding stops.
w = Worn('ogs_measure_bold')
for arm in ('left_arm', 'right_arm'):
    wrap(w, arm, 5.9, 8, lambda s: steel(s) if s.y in (0, 6) else iron(s))


def rule(s):
    if s.face == 'front' and s.y < (2 if s.x % 4 == 0 else 1) and s.x % 2 == 0:
        return GOLD[3]
    return iron(s)


w.pair('arm', (1, 8, -2.55), (-5.5, -2, -1.25, 11, 4, 2, rule),
       (-5.3, -3.65, -.85, 11, 2, 2, steel), (-5.7, 1.6, -.9, 11, 2, 2, steel),
       over=FRONT)


def stop(s):
    if s.face == 'front' and s.y in (2, 3):
        return GOLD[3-s.x] if s.x == 0 or s.y == 2 else INK[1]
    return steel(s)


for i in range(4):
    w.pair('arm', (1+(i-1.5)*1.4, 8, -3.35),
           (-1, -4, -.7, 2, 8, 2, stop), (-1.25, 2.9, -1.2, 2, 2, 2, iron),
           over=FRONT)


# Enoch's worn sandals. Pools of light break into toe prints at the heel.
w = Worn('enochs_walk_bold')
sand = facet(hexes('4f3625 785637 a88153 d5b381 f3dba8'))
light = facet(hexes('ad925a e0c787 f5e7bb fff6d8 fffff8'), True)
for leg in ('left_leg', 'right_leg'):
    wrap(w, leg, 6.5, 10, lambda s: sand(s) if s.y in (0, 1, 7, 8) else None)
w.pair('leg', (.36, 11.18, -.18), (-4.5, -.9, -5.8, 9, 2, 12, sand),
       (-4.45, .7, -6.05, 9, 1, 12, light), over=(.08, .55, 0))
for k in (-1, 1):
    w.pair('leg', (.1, 8.8, -2.38+.14*k), (-1, -6, -.6, 2, 12, 1, sand),
           rot=(0, 0, 44*k), over=(0, 0, -.55))
w.pair('leg', (2.36, 7.2, -.5), (-1, -1.5, -1.5, 2, 3, 3, sand),
       (-.6, 1, -.7, 1, 7, 1, sand), rot=(30, 0, -9), over=(.55, 0, 0), sway=7)
w.pair('leg', (.2, 8.7, 2.41), (-1.5, -2, -.7, 3, 7, 1, hide),
       (-1, -.6, -.25, 2, 3, 1, light), over=(0, 0, .55))
for i in range(3):
    w.pair('leg', (-.52+i*.7, 7.55+i*.18, 2.76), (-.5, -.5, -.5, 1, 1, 1, light),
           over=(0, 0, .55))


# Holy ground. The clay breaks dry at the ankle, with softer red beneath.
w = Worn('bare_feet_bold')
earth = hexes('501f18 833021 ad4329 d5663b ef9359 ffc28a')
clay = facet(earth)


def cracked(s):
    split = (2, 3, 3, 4, 5, 5, 4, 4)
    if s.x == split[s.y] or (s.y, s.x) in ((3, 5), (2, 6), (2, 7)):
        return earth[0]
    return pick(earth, (4, 3, 3, 2, 2, 1, 2, 2)[s.y] + s.light
                + (s.x == split[s.y]-1))


def toe(s):
    if s.face == 'top':
        return earth[5 if s.y == 0 else 3]
    if s.face == 'front':
        return earth[4 if s.y == 0 else 1 if s.y == s.h-1 else 3]
    return pick(earth, 2 + s.light - s.y*.45)


for leg in ('left_leg', 'right_leg'):
    wrap(w, leg, 6.95, 8, cracked)

# Arch, rounded heel and sloping instep. Keep the broad toe on the inside.
w.pair('leg', (.37, 10.5, 0), (-5, -2.6, -5.6, 10, 6, 11, clay),
       (-4, -2.2, 3.9, 8, 5, 3, clay), over=(.16, .55, 0))
w.pair('leg', (.37, 10.42, -2.38), (-4.5, -2, -2.6, 9, 4, 4, clay),
       rot=(31, 0, 0), over=(.16, .45, -.55))
for i, (x, reach, height) in enumerate(((-1.23, 4.82, 3), (-.08, 4.68, 3),
                                       (.91, 4.48, 3), (1.85, 4.19, 2), (2.69, 3.87, 2))):
    shrink = (0, .13, .21, .26, .34)[i]
    w.pair('leg', (x, 12.14, -reach), (-1, -height, 0, 2, height, 4, toe,
           {'grow': -shrink}), over=(.16, .55, -.55))

# Offset the pivots along the foot so a small swing lifts each flake.
w.pair('leg', (1.37, 7.25, -1.25), (-1, -1, -3, 2, 2, 1, clay),
       rot=(-14, 0, 23), over=(.3, 0, -.55), sway=15)
w.pair('leg', (2.4, 8.1, .65), (-.5, -.5, 2, 1, 2, 1, clay),
       rot=(17, 0, -22), over=(.55, 0, .55), sway=-12)
