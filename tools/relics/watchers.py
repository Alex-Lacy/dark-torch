"""A broken halo, two kinds of hands and one set of bare feet."""
from sculpt import hexes, pick
from worn import Worn

STONE = hexes('76684a 9c8b65 bdac83 d4c59e e4d8b5 f1e8cc')
GOLD = hexes('e9b248 ffde82 fff6ce')
COLD = hexes('272631 494854 696875 888790 a6a5ad c4c2c4')
ASH = hexes('393641 615c69 898590 afadb1 cfcdca f4efe0')
KID = hexes('201e26 46444f 6e6b79 9996a2 bdbbc3 d9d6dc')
SKIN = hexes('724436 995f44 c88a62 efbc95')
TWINE = hexes('37271f 65452e 967048 cba06c')


def halo(dull):
    w = Worn('watchers_shard' + ('/dull' if dull else ''))
    stone = COLD if dull else STONE

    def face(s):
        x = s.w - 1 - s.x if s.face == 'back' else s.x
        if s.face in ('front', 'back'):
            if dull and s.box['n'] == 2 and s.y == (4, 3, 3, 2)[x]:
                return stone[0]
            if x == 1:
                return stone[2] if dull else (GOLD[s.y // 2], True)
            return stone[(5, 3, 4, 2)[x] - (s.y in (2, 3))]
        if s.face in ('top', 'bottom'):
            return stone[4 if s.face == 'top' else 1]
        return stone[3 if s.x == 0 else 1]

    def glass(s):
        if s.face in ('top', 'front', 'back') and s.x <= s.y:
            return stone[5] if dull else ((255, 250, 222), True)
        return stone[3 if s.face != 'bottom' else 2]

    # Three tangents. The gold thread breaks off short of the exposed facets.
    for y, angle in ((-5, -36), (0, 0), (5, 36)):
        w.on('body', (11.6 if y else 12.4, -2 + y / 2, -1),
             (-2, -3, -1, 4, 6, 2, face, {'grow': .12 if y else .26}),
             rot=(0, 0, angle), over=(.8, 0, 0))
    for sign in (-1, 1):
        w.on('body', (10.06, -2 + sign * 4.05, -1),
             (-1.45, sign * .28 - 1.5, -1.38, 2, 3, 2, glass),
             (.38, -sign * .45 - 1, -.83, 1, 2, 2, glass),
             rot=(0, 0, sign * 49), over=(.8, 0, 0))


halo(False)
halo(True)


def wrap(w, limb, centre, y, height, paint, drop):
    # Four overlapping corners slide apart over armour. Each carries just
    # two sides and a return under the hand or sole.
    arm = limb.endswith('arm')
    for dx, side in ((-1, 'right'), (1, 'left')):
        for dz, end in ((-1, 'front'), (1, 'back')):
            r = .31 if dx == dz else .45

            def corner(s, side=side, end=end, dx=dx, dz=dz):
                if s.face == 'bottom':
                    if (s.x < 7 if dx < 0 else s.x >= 1) and (s.y < 7 if dz > 0 else s.y >= 1):
                        return paint(s)
                elif s.face in (side, end):
                    return paint(s)

            height_offset = r + (.25 if dz > 0 else 0)
            w.on(limb, (centre + dx * (2 + r), y + height_offset, dz * (2 + r)),
                 (-8 if dx > 0 else 0, 0, -8 if dz > 0 else 0, 8, height, 8, corner),
                 over=(dx * (1.32 if arm else .55), drop, dz * (1 if arm else .55)))


def touch(s):
    if s.face == 'bottom':
        return ASH[1]
    x, y = s.x, s.y
    edge = (5, 4, 2, 1, 0, 3, 3, 4)[(x + 3 * s.box['n']) % 8]
    if y < edge:
        return None
    if s.face == 'front' and s.box['n'] % 2 and 5 <= y <= 10:
        crack = (4, 3, 3, 2, 3, 3)[y - 5]
        if x == crack:
            return ASH[5]
        if x == crack + 1:
            return ASH[2]
    if y <= edge + 1:
        return ASH[1 + y - edge]
    return ASH[2 if y < 6 else 4 if x in (1, 2, 5) and y > 7 else 3]


def glove(s):
    if s.face == 'bottom':
        return KID[1]
    if s.y < 4:
        return KID[(1, 4, 3, 0)[s.y]]
    if s.y >= 7:
        return KID[2 if s.x % 2 else 4]
    return KID[3 if s.y == 4 or s.x >= 6 else 4]


def digit(s):
    if s.face == 'bottom':
        return ASH[1]
    if s.face in ('front', 'back') and s.x == 2:
        return ASH[1]
    return ASH[4 - (s.x % 2) - (s.y >= s.h - 2) - (s.y == s.h - 1)]


def tips(s):
    if s.face in ('top', 'bottom'):
        return SKIN[1]
    if s.y == 0:
        return KID[1]
    return SKIN[3 - (s.x % 2) - (s.y == s.h - 1)]


def button(s):
    return pick(KID, 5 + s.light - 2 * s.y - s.x)


hands = Worn('watchers_touch')
gloves = Worn('pickpockets_gloves')
for arm, x in (('left_arm', 1), ('right_arm', -1)):
    wrap(hands, arm, x, 3.30, 13, touch, 1)
    wrap(gloves, arm, x, 5.30, 9, glove, 1)
    for i, (offset, width, length) in enumerate(((-3, 2, 5), (0, 4, 6), (3, 2, 4))):
        hands.on(arm, (x, 9.37, -1.32 + .13 * i),
                 (x * offset - width / 2, 0, -3, width, length, 6, digit, {'grow': -.13}),
                 over=(offset * x * .18, 1, -1))
    for sign in (-1, 1):
        gloves.on(arm, (x + sign, 9.02 + sign * .09, -1.22 + sign * .09),
                  (-2, 0, -3, 4, 4, 6, tips, {'grow': -.12}), over=(sign * .22, 1, -1))
    gloves.on(arm, (x, 6.66, -2.68), (-1, -1, -.6, 2, 2, 1, button), over=(0, 1, -1))


def dust(s):
    if s.face == 'bottom':
        return ASH[1]
    edge = (3, 2, 1, 2, 2, 3, 4, 3)[s.x]
    if s.y < edge:
        return None
    return ASH[1 if s.y == edge or s.y == 8 else 2 if s.y < 5 or s.x > 5 else 3]


def toe(s):
    return pick(ASH, 2.7 + s.light - s.x * .48 - (s.y == 2))


def cord(s):
    return pick(TWINE, 2 + s.light - (s.x // 2 % 2))


feet = Worn('followed_steps')
for leg, sign in (('left_leg', 1), ('right_leg', -1)):
    wrap(feet, leg, 0, 7.30, 9, dust, .55)
    for i, x in enumerate((-2.6, -.15, 1.8, 3.35)):
        width = (3, 2, 2, 1)[i]
        feet.on(leg, (x * sign / 2, 10.98 + i * .06, -2.45 + .14 * i),
                (-width / 2, -1, -1.5, width, 3, 3, toe, {'grow': -.12}),
                over=(x * .07, .55, -.55))

for dx, side in ((-1, 'right'), (1, 'left')):
    for dz, end in ((-1, 'front'), (1, 'back')):
        def loop(s, faces=(side, end)):
            return cord(s) if s.face in faces else None
        radius = 2.6 if dx == dz else 2.74
        feet.on('left_leg', (dx * radius, 9.3, dz * radius),
                (-7 if dx > 0 else 0, 0, -7 if dz > 0 else 0, 7, 1, 7, loop),
                over=(dx * .55, .55, dz * .55))
feet.on('left_leg', (2.38, 9.55, -2.69), (-1, -1, -1, 2, 2, 2, cord),
        rot=(0, 20, 32), over=(.55, .55, -.55))
for x, angle in ((2.2, 24), (2.55, -19)):
    feet.on('left_leg', (x, 9.7, -2.96), (-.5, 0, -.5, 1, 3 if angle > 0 else 2, 1, cord),
            rot=(0, 0, angle), over=(.55, .55, -.55), sway=6)
