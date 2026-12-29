"""The relics' first shapes, worn: a glove, a patch, wings, a thorn, a king's collar, stone parts, and what hangs at the hip."""
from sculpt import *
from worn import Worn

GOLD = hexes('5a3a12 a86f1f e0a93a ffe28c fff4c0')
SILVER = hexes('4d5866 7d8a98 a9b6c2 d3dde4 ffffff')
IRON = hexes('16191e 2a3037 434c56 66717c 8f9aa3')
ROPE = hexes('5a3f26 8b633a b98f58')
OLD = hexes('7a6a52 a3927a c8b99c e4d8bd f4efe2')
STONE = hexes('4c4f55 6a6e74 8a8e92 a8abac c6c8c6')
HIP, OVER = (-3.4, 11, -2.6), (0, 0, -1)
ARMS, LEGS = (('right_arm', -1), ('left_arm', 1)), (('right_leg', -1), ('left_leg', 1))


def hung(w, *boxes, at=HIP, long=3, colour=ROPE, **more):
    w.on('body', at, (-.5, -long, -.5, 1, long + 1, 1, cloth(colour, folds=.4)), *boxes, over=OVER, sway=9, **more)


def wrap(w, part, y, height, paint, gap=.35, drop=0):
    # Each face follows its own armour normal.
    x, width, depth = {'body': (-8, 16, 8), 'head': (-8, 16, 16),
                       'left_arm': (-2, 8, 8), 'right_arm': (-6, 8, 8)}.get(part, (-4, 8, 8))
    offset = .55 if part.endswith('leg') else 1
    side = 1.28 if part.endswith('arm') else offset
    for face, dx, dz in [('front', 0, -1), ('back', 0, 1), ('right', -1, 0), ('left', 1, 0)]:
        def panel(s, face=face):
            return paint(s) if s.face == face else None
        w.on(part, (0, y, 0), (x, 0, -depth / 2, width, height, depth, panel, {'grow': gap}),
             over=(dx * side, drop, dz * offset))

    # Fold the four returns inside the limb until armour opens up the corners.
    for dx, dz in ((-1, -1), (1, -1), (-1, 1), (1, 1)):
        def corner(s, dx=dx, dz=dz):
            if s.face in ('front', 'back'):
                if (s.face == 'front') != (dz < 0): return None
                end = dx == dz
            elif s.face in ('right', 'left'):
                if (s.face == 'right') != (dx < 0): return None
                end = dx != dz
            else:
                return None
            count = 1 if part.endswith('leg') else 2
            if (s.x if end else s.w - 1 - s.x) < count:
                return paint(s)
        w.on(part, (-dx, y, -dz), (x, 0, -depth / 2, width, height, depth, corner, {'grow': gap}),
             over=(dx * (1.12 + side), drop, dz * (1.12 + offset)))




def hand(w, paint, material):
    wrap(w, 'right_arm', 5.75, 9, paint, drop=.82)
    w.on('right_arm', (0, 7, -2.25), (-.5, 0, -1, 2, 4, 2, material), over=(0, .82, -1), rot=(0, 0, 14))
    w.on('right_arm', (0, 10.3, 0), (-6, 0, -4, 8, 1, 8, material), over=(0, .82, 0))


# The Cleft
for name in ('the_cleft', 'the_cleft/open'):
    w, opened = Worn(name, 101), name.endswith('open')
    def glove(s, opened=opened):
        seam = (1, 2, 2, 3, 4, 4, 3, 3, 2)[s.y]
        if s.y and (s.x == seam or (s.y, s.x) in ((4, 5), (3, 6), (3, 7))):
            return ((246, 217, 152), True) if opened else (47, 43, 39)
        return pick(STONE, 3.3 - .25 * s.y + s.light - (s.y == 0 or s.x == 7))
    hand(w, glove, cloth(STONE))

# The Guide's Eye
w = Worn('guides_eye', 102)
def strap(s):
    row = 0 if s.face == 'right' else 2 if s.face == 'left' else int(s.X >= -1) + int(s.X >= 1)
    return (26, 21, 25) if s.y == row else None
wrap(w, 'head', -5.6, 3, strap)
n = w.on('head', (2, -3.6, -4.5), (-3, -2.5, -1, 6, 5, 1, cloth(hexes('511316 80161b ab2429 c63736'))),
         (-2, 2.5, -.8, 4, 1, 1, flat((90, 17, 19))), rot=(0, 0, 5), over=OVER)
w.paint(n, 0, 'front', 0, 0, ['dddddd', 'dhhrrd', 'dhrrsd', 'drrssd', 'dssssd'],
        dict(zip('dsrh', hexes('481014 88151d b62a30 e85a50'))))

# Psyche's Wings: two pairs, an eye on each; and bare of their dust.
for name in ('psyches_wings', 'psyches_wings/bare'):
    w, bare = Worn(name, 103), name.endswith('bare')
    BLUE, ROSE = (hexes('3c4a78 5a6ca4 8494c8 b0bce0'), hexes('7a3a58 a85a78 cc849a e6b0bc')) if not bare else (hexes('77797f 8c8f95 a4a7ac bcbfc3'), hexes('7a7a7e 909094 a8a8ac c0c0c4'))
    def wing(ramp, shape, eye, bare=bare):
        """shape: for each row, from which column to which there is wing, counted out from the body."""
        def at(s, ramp=ramp, shape=shape, eye=eye):
            if s.face not in ('front', 'back'): return None
            x = s.x if (s.face == 'back') == (s.box['at'][0] < 0) else s.w - 1 - s.x
            if s.y >= len(shape): return None
            a, b = shape[s.y]
            if not a <= x < b: return None
            inner = lambda i, j: 0 <= j < len(shape) and shape[j][0] <= i < shape[j][1]
            if not all(inner(x + i, s.y + j) for i, j in ((1, 0), (0, -1), (0, 1), (-1, 0))): return (30, 24, 40) if not bare else (92, 94, 100)
            d = math.hypot(x - eye[0], s.y - eye[1])
            if d < 1.1: return (18, 14, 28) if not bare else (120, 122, 128)
            if d < 2.3: return (255, 226, 140) if not bare else (176, 178, 184)
            if d < 3.1: return (30, 24, 40) if not bare else (110, 112, 118)
            # Veins run out from the shoulder.
            v = math.atan2(s.y - 14 if shape is UP else s.y, x + 2) * 7
            return None if bare and (x + s.y) % 11 in (0, 1) else pick(ramp, 1.4 + 1.6 * x / s.w + (abs(v - round(v)) < .1) * -1.2 + s.r.uniform(-.25, .25))
        return at
    UP = [(12, 19), (9, 22), (7, 24), (5, 25), (4, 25), (3, 25), (2, 25), (1, 24), (1, 24), (0, 23), (0, 22), (0, 21), (0, 20), (0, 18), (0, 16), (0, 13), (0, 10), (0, 6)]
    LOW = [(0, 8), (0, 12), (0, 15), (0, 17), (0, 18), (1, 19), (1, 19), (2, 19), (2, 18), (3, 18), (4, 17), (5, 16), (6, 14), (7, 13), (8, 12), (8, 11)]
    for k in (1, -1):
        x0 = 0 if k > 0 else -26
        w.on('body', (.3 * k, -5.4, 2.35), (x0, 0, 0, 26, 18, .01, wing(BLUE, UP, (17, 7))), rot=(4, -14 * k, 0), sway=5, over=(0, 0, 1))
        w.on('body', (.3 * k, 3, 2.55), (x0 if k > 0 else -20, 0, 0, 20, 16, .01, wing(ROSE, LOW, (12, 6))), rot=(-3, -14 * k, -8 * k), sway=6, over=(0, 0, 1))
    w.on('body', (0, -.2, 2.2), (-1.5, 0, 0, 3, 12, 2, fur(hexes('2a2038 40324e 5c4a68'))), over=(0, 0, 1))

# The Thorn: a crystal above the left shoulder, held by nothing, point down.
for name in ('the_thorn', 'the_thorn/low'):
    w, low = Worn(name, 104), name.endswith('low')
    RED = hexes('3a0610 6e0e1c a81e2c d84848 f49c90 ffe4dc')
    def crystal(s, low=low):
        if s.face in ('top', 'bottom'): return pick(RED, 3 + s.light)
        t = .7 + s.light * .7 + max(0, s.Y - 3) * .5 + (.8 if s.edge else 0) + s.r.uniform(-.3, .3)
        return (pick(RED, t + .8), True) if low else pick(RED, t)
    w.on('body', (6.6, -8, 0), (-1.5, -4, -1.5, 3, 2, 3, crystal), (-2, -2, -2, 4, 4, 4, crystal), (-1.5, 2, -1.5, 3, 4, 3, crystal), (-1, 6, -1, 2, 3, 2, crystal), (-.5, 9, -.5, 1, 3, 1, crystal), rot=(0, 0, 4), beat=.03)

# The King's Madness: a collar a size too small, and a tuft that isn't the wearer's.
w = Worn('kings_madness', 105)
def circlet(s):
    if s.y == 2 and s.x in (2, 7, 8, 13): return (163, 31, 24) if s.x in (2, 13) else (37, 78, 154)
    return GOLD[(4, 2, 1, 3, 0)[s.y]]
wrap(w, 'body', .35, 5, circlet, .65)

w.on('body', (2.6, .4, 2.9), (0, 0, 0, 1, 4, 1, fur(hexes('4c3a28 7a6248 a08868'))), (1, 0, 0, 1, 3, 1, fur(hexes('4c3a28 7a6248'))), (-1, 1, 0, 1, 2, 1, fur(hexes('4c3a28 7a6248'))), rot=(20, 0, -14), over=(0, 0, 1))

# The Gem Limb, three kinds: a ridge down the back, a hand, a stone in the breast.
w = Worn('gem_limb/spine', 106)
JASPER = hexes('4c1410 7c2418 a83c24 cc6838 e8a068')
for j in range(6): w.on('body', (0, .8 + 1.8 * j, 1.9), (-1.5 + .5 * (j % 2), 0, 0, 3 - j % 2, 3, 2 + (1 < j < 5), stone(JASPER, base=2.4, cracks=.5)), rot=(24, 0, 0), over=(0, 0, 1))
BERYL = hexes('1e6a64 38a094 6cc8b8 a8ece0 e8fffa')
w = Worn('gem_limb', 107)
def facet(s):
    if s.y < (0, 1, 2, 1, 1, 0, 1, 2)[s.x]: return None
    cut = (s.x + s.y // 2) % 8
    return pick(BERYL, (0, 1, 2, 4, 3, 2, 2, 1)[cut] + s.light - .11 * s.y)
hand(w, facet, stone(BERYL))

w = Worn('gem_limb/heart', 108)
w.on('body', (0, 4.6, -2.2), (-2, -1, -.6, 4, 4, 1, stone(hexes('5c0c10 901418 c42a24 f0603c'), base=1.6)), over=OVER)
w.paint('p0', 0, 'front', 0, 0, ['.aa.', 'abca', 'aBba', '.aa.'], {'a': (140, 20, 24), 'b': (236, 74, 48), 'c': (255, 190, 140), 'B': (200, 40, 34)}, 'bc')
w.on('body', (0, 4.6, -2.05), (-4, -3, 0, 8, 8, .01, lambda s: (120, 60, 54) if s.face == 'front' and abs(abs(s.x - 3.5) - abs(s.y - 3.5)) < 1 and s.r.random() < .8 else None), over=OVER)

# Enoch's Walk: worn sandals, and light where the sole meets the ground.
w = Worn('enochs_walk', 109)
HIDE = hexes('6b5238 8c6e4c ac8c64 c8aa80')
for b, _ in LEGS:
    w.on(b, (0, 11.25, 0), (-4.5, 0, -5.7, 9, 1, 10, cloth(HIDE, folds=.3)),
         (-4.3, 1, -5.5, 9, .6, 10, lit(flat((250, 250, 255), 5))), over=(0, .5, -.4))
    def sandal(s):
        if s.y == 0 or s.y == 5 and s.face != 'back' or s.face == 'front' and abs(s.x - 3.5) == abs(3.5 - s.y):
            return pick(HIDE, 2.5 + s.light - s.y * .25)
    wrap(w, b, 8.2, 7, sandal, .32)

# Marks: one colour each, bands and points on both arms and up the throat.
for name, ink in (('marks', (168, 40, 36)), ('marks/blue', (52, 104, 190)), ('marks/green', (50, 140, 84)), ('marks/black', (30, 26, 36))):
    w = Worn(name, 110)
    SLEEVE = ['########', '........', '#......#', '##....##', '.##..##.', '..####..', '...##...', '........', '.##..##.', '.##..##.', '........', '########', '........', '...##...', '..####..', '.##..##.', '##....##', '#......#']
    def drawn(s, ink=ink): return ink if s.face not in ('top', 'bottom') and SLEEVE[s.y % len(SLEEVE)][s.x % 8] == '#' else None
    for b, _ in ARMS:
        wrap(w, b, 2.4, 15, drawn, .22)
    wrap(w, 'body', 1, 5, lambda s, ink=ink: ink if s.face == 'front' and
         abs(s.x - 7.5) + s.y in (3.5, 4.5) else None, .23)

# Samson's Hair: a braid as long as an arm, tied off.
w = Worn('samsons_hair', 111)
HAIR = hexes('1e120a 38220f 5a3a20 7c5632')
plait = lambda s: pick(HAIR, 1.6 + s.light + (1.2 if (s.x + (s.y if s.y % 6 < 3 else -s.y)) % 3 == 0 else -.3) + s.r.uniform(-.3, .3))
hung(w, (-1.5, 0, -1, 3, 4, 2, plait), (-2, 4, -1.5, 4, 8, 3, plait), (-1.5, 12, -1, 3, 4, 2, plait), (-2, 16, -1.5, 4, 1, 3, cloth(ROPE, folds=.3)), (-1.5, 17, -1, 3, 2, 2, cloth(HAIR, torn=1)), colour=HAIR[1:3])

# The Double: two wires twisted round each other; and one, while it stands somewhere else.
for name in ('the_double', 'the_double/out'):
    w, out = Worn(name, 112), name.endswith('out')
    def twist(s, out=out):
        if s.face in ('top', 'bottom'): return None
        a = (0, 0, 1, 2, 2, 2, 1, 0)[s.round % 8]
        if s.y == a:
            if out: return SILVER[4 if a < 2 else 3]
            return SILVER[4 if a == 0 else 1]
        if not out and s.y == 2 - a: return SILVER[1 if a == 0 else 3]
    wrap(w, 'left_arm', 7.7, 3, twist)

# The Heavy Star, in its cage, and the strap it drags down.
w = Worn('heavy_star', 113)
def belt(s):
    drop = round((15 - s.x if s.face == 'front' else s.x) / 5) if s.face in ('front', 'back') else 3 if s.face == 'right' else 0
    if s.y - drop in (0, 1): return IRON[2 - (s.y - drop)]
wrap(w, 'body', 9.5, 5, belt, .45)

CAGE = iron(hexes('16191e 2a3037 434c56 66717c'), base=2)
w.on('body', (-3.95, 12, -2.95), (-.5, -1, -.5, 1, 2, 2, CAGE), (-2.5, 1, -2.5, 5, 1, 5, CAGE), (-2.5, 7, -2.5, 5, 1, 5, CAGE), (-2.5, 2, -2.5, 1, 5, 1, CAGE), (1.5, 2, -2.5, 1, 5, 1, CAGE), (-2.5, 2, 1.5, 1, 5, 1, CAGE), (1.5, 2, 1.5, 1, 5, 1, CAGE), over=OVER, sway=2)
w.on('body', (-3.95, 14.25, -2.95), (-1, -1, -1, 2, 2, 2, lit(flat((214, 236, 255), 20))), over=OVER, sway=2, beat=.12)

# The Cage: mesh round the waist, a cable to the ground, and its tag.
for name in ('the_cage', 'the_cage/charged'):
    w, full = Worn(name, 114), name.endswith('charged')
    GREY = hexes('283039 495562 8999a7 c0cbd3 e2e8ec')
    def mesh(s, full=full):
        if s.y in (0, s.h - 1): return GREY[3 if s.y == 0 else 2]
        # Both diagonals have the same value through the crossings.
        x, y = s.round, s.y
        if (x + y) % 6 and (x - y) % 6:
            return GREY[0] if (x + y) % 6 == 1 or (x - y) % 6 == 1 else None
        if full and (x * 3 + y * 5) % 17 < 2: return (196, 235, 255), True
        return GREY[3]
    wrap(w, 'body', 7.4, 9, mesh, .6)

    w.on('body', (3.2, 11.6, 2.4), (-.5, 0, 0, 1, 25, 1, cloth(hexes('1c1e22 2e3238 444a52'), folds=.3)), over=(0, 0, 1), sway=14, rot=(12, 0, -4))
    n = w.on('body', (-3, 10.8, -3), (-2, 0, 0, 4, 6, 1, flat((240, 230, 168), 6)), over=OVER, sway=12, rot=(0, 0, 6))
    w.paint(n, 0, 'front', 0, 1, ['.##.', '.##.', '....', '.###'], {'#': (112, 98, 52)})

# Dry Bones: knuckles on a cord.
w = Worn('dry_bones', 115)
wrap(w, 'body', 10.3, 1, cloth(ROPE, folds=.4), .4)
for i, drop in enumerate((0, 1, 1.5, .75)):
    w.on('body', (-4.4 + 1.4 * i, 10.6, -2.8),
         (-.5, 0, 0, 1, 2 + drop, 1, cloth(ROPE, folds=.3)),
         (-1, 2 + drop, -.5, 2, 1, 2, horn(OLD, ring=9)),
         (-.5, 3 + drop, 0, 1, 2, 1, horn(OLD, ring=9)),
         (-1, 5 + drop, -.6, 2, 1, 2, horn(OLD, ring=9)),
         over=OVER, sway=7 + i, rot=(0, 0, 10 - 6 * i))

# The Garland, fresh and going over.
for name in ('garland', 'garland/wilting'):
    w, late = Worn(name, 116), name.endswith('wilting')
    STEM = hexes('1c4018 34702a 529a3c 82c458') if not late else hexes('3c3416 5e5224 80723a a09054')
    def weave(s, stem=STEM):
        if s.y == 1 or (s.x + s.y) % 4 < 2:
            return stem[(s.x - s.y) % 3 + (s.y == 0)]
    wrap(w, 'body', 1, 3, weave, .65, drop=.65)
    for x, y, petals in ((-2.9, 1.85, '821821 c9272b f4543b ff9370'),
                         (0, 2.45, '999079 cdc5af efead9 fffdf1'),
                         (2.9, 1.85, '263574 4053ad 647fdb 98bafa')):
        ramp = hexes(petals)
        if late:
            ramp = [tuple((v + 2 * u) // 3 for v, u in zip(c, (108, 78, 39))) for c in ramp]
        def bloom(s, ramp=ramp):
            return pick(ramp, 2.5 + s.light - .4 * s.y)
        w.on('body', (x, y, -3.2), (-2.5, -1, 0, 5, 2, 2, bloom),
             (-1, -2.5, -.25, 2, 5, 2, bloom),
             (-1, -1, -1, 2, 2, 1, flat((119, 80, 33) if late else (252, 189, 55))),
             over=(0, .65, -1), rot=(32 if late else 0, 0, x * 6))

# Without Yoke: what's left of one, over the right shoulder.
w = Worn('without_yoke', 117)
YOKE = hexes('14100d 282019 41352a 5c4c3c')
grain = wood(YOKE, along='x')
split = wood(hexes('76452a a26a3e d29b60 f1ca8c'), along='x')
# The beam lies across the shoulder. Expose the torn heartwood at the neck.
w.on('body', (-4, 1.2, -2.35),
     (-12, -2, -.6, 18, 4, 5, grain), (-13, -1, -.3, 1, 2, 4, grain),
     (6, -2, -.4, 4, 1, 4, split), (6, -1, -.8, 2, 2, 4, split),
     (6, 1, -.3, 5, 1, 3, split), (8, 0, -.55, 2, 1, 2, split),
     rot=(0, 0, 21), over=(0, -.55, -1))

# Bent wood follows an open arc, with the short end pulled free.
bow = wood(YOKE)
curve = [(-8.2, -.3), (-9.3, 3.5), (-9, 5.6), (-7.8, 7.2),
         (-6, 8), (-4.1, 7.8), (-2.8, 6.7), (-2.2, 5.2)]
for i, ((x, y), (u, v)) in enumerate(zip(curve, curve[1:])):
    angle = math.degrees(math.atan2(x - u, v - y))
    length = 2 * math.hypot(x - u, v - y)
    w.on('body', (x, y, -2.5 - .12 * (i % 2)),
         (-1, -.35, -1, 2, length + .7, 2, bow),
         rot=(0, 0, angle), over=(0, -.55, -1))
lash = cloth(ROPE, folds=.4)
w.on('body', (-2.35, 1.85, -2.95), (-1, -2.5, -.6, 2, 5, 6, lash),
     (-.5, 2.5, 0, 1, 11, 1, lash), (-1, 13.5, -.6, 2, 2, 2, lash),
     (-.5, 15.5, -.2, 1, 2, 1, lash), over=(0, -.55, -1), sway=9, rot=(0, 0, -28))

# Noblesse Oblige: square links from shoulder to shoulder, and a shield with nothing on it.
w = Worn('noblesse_oblige', 118)
for i in range(9):
    u = (i - 4) / 4
    for k in ((1,) if i else (1,)): w.on('body', (4.6 * u, .6 + 5.4 * (1 - abs(u) ** 1.5), -2.5), (-1.5, -1.5, -.5, 3, 3, 1, lambda s: None if s.face in ('front', 'back') and s.x == 1 and s.y == 1 else metal(GOLD, base=2)(s)), over=OVER, rot=(0, 0, -u * 52))
w.on('body', (0, 7, -2.7), (-3, 0, -.5, 6, 5, 1, metal(GOLD, base=1.8)), (-2, 5, -.5, 4, 2, 1, metal(GOLD, base=1.8)), (-1, 7, -.5, 2, 1, 1, metal(GOLD, base=1.4)), over=OVER, sway=3)
w.paint(f'p{len(w.pieces) - 1}', 0, 'front', 1, 1, ['wwwv', 'wwwv', 'wwvv', 'wwvv'], {'w': (240, 234, 220), 'v': (204, 196, 176)})
for x in (-1, 1): w.on('body', (4.7 * x, -.2, 0), (-1, 0, -5, 2, 1, 10, metal(GOLD, base=2)), over=(0, 0, 0))

# The Bubble: the loop at the hip; and the film, seen only at its edges.
for name in ('the_bubble', 'the_bubble/ready'):
    w = Worn(name, 119)
    WIRE = metal(SILVER, base=2)
    FILM = ((192, 232, 248), (216, 208, 248), (248, 208, 236), (248, 236, 200), (208, 244, 216))
    hung(w, (-2, 1, -.5, 4, 1, 1, WIRE), (-3, 2, -.5, 1, 4, 1, WIRE), (2, 2, -.5, 1, 4, 1, WIRE), (-2, 6, -.5, 4, 1, 1, WIRE), (-2, 2, 0, 4, 4, .01, lambda s: FILM[(s.x + s.y * 2) % 5]), colour=SILVER[1:3])
    if name.endswith('ready'):
        def film(s):
            # Clear in the middle and thicker to the edge, as a real one is, with its colours lying in slow bands and one curved shine.
            i, j = min(s.x, s.w - 1 - s.x), min(s.y, s.h - 1 - s.y)
            if i + j < 4: return None
            rim = max(0, 1 - min(i, j) / 5)
            hue = FILM[int((s.x * .6 + s.y + 6 * math.sin(s.x * .25)) / 7) % 5]
            if s.face in ('front', 'back', 'left', 'right') and s.x in (4, 5) and 6 < s.y < 20 or s.y in (4, 5) and 5 < s.x < 10: return ((255, 255, 255), 150)
            return (hue, int(22 + 130 * rim ** 2))
        w.on('body', (0, -9, 0), (-13, 0, -11, 26, 68, 22, film))

# The Lodger: something under the skin of one arm; and by the third stage, its veins.
for name in ('the_lodger', 'the_lodger/third'):
    w, third = Worn(name, 120), name.endswith('third')
    FLESH = hexes('a1544e b46c5c b17e68 c78f7a d8a58e e0b09a')
    def swelling(s):
        # Fade the flush into the skin at both ends.
        edge = abs(s.X + .5) > 1 or s.face in ('left', 'right')
        return FLESH[(3, 4, 5, 4, 3, 2, 1)[int(s.Y + 3)] - edge]
    def flush(s):
        if s.face != 'front': return None
        start, end = ((2, 2), (2, 4), (1, 5), (0, 6), (0, 6),
                      (1, 7), (1, 7), (2, 6), (3, 5), (4, 4))[s.y]
        if start <= s.x < end:
            return FLESH[2 if s.y < 5 else 0 if s.y == 7 else 1]
    w.on('left_arm', (1.15, 5, -2.28),
         (-3.5, -5, 0, 7, 10, 1, flush),
         (-1, -3, -.3, 2, 6, 1, swelling),
         (-2, -2, -.55, 4, 4, 1, swelling),
         (-.8, -1.25, -.85, 2, 3, 1, swelling),
         over=OVER, beat=.08, rot=(0, 0, -12))
    if third:
        # Fork at the elbow, fading towards the wrist and across the chest.
        # Unroll the front and outside faces into a single branching pattern.
        vessels = (
            'v......t........',
            '.v....t.....t...',
            '.v....v.....v...',
            '..v..v.....v....',
            '..v.v.....v...t.',
            '...v.....v...t..',
            '...v....v...v...',
            't...v...v..v....',
            '.t..v..vvvv.....',
            '..t.v.v....t....',
            '...vvv......t...',
            '....v...........',
            '....v...t.......',
            '....vv.v........',
            '...v..v.........',
            '..v...vvv.......',
            '.t...v...v......',
            '.....v....v.....',
            '....v.....v.....',
            '...t.v...v.t....',
            '..t...v.v...t...',
            '......vv........',
            '.......t........',
        )
        def veins(s):
            if s.face in ('front', 'left'):
                mark = vessels[s.y][s.round - 8]
                return {'v': (196, 159, 146), 't': (151, 114, 105)}.get(mark)
            n = abs(s.noise(s.X, s.Y * .55, s.Z, 3))
            if n < .08: return (195, 161, 148)
            if n < .12: return (158, 119, 107)

        wrap(w, 'left_arm', -1.8, 23, veins, .24)
        def throat(s):
            if s.face == 'front' and s.x >= 9:
                return {'v': (193, 158, 145), 't': (153, 114, 104)}.get((
                    't..v..v', '.tv..v.', '..vvv..', '.t..vt.', '....t.v', '...t...'
                )[s.y][s.x - 9])
        wrap(w, 'body', .4, 6, throat, .25)
