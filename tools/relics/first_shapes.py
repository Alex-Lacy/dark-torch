"""The relics' first shapes, worn: a glove, a patch, wings, a thorn, a king's collar, stone parts, and what hangs at the hip."""
from sculpt import *
from worn import Worn, band, necklace, open_ended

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


# The Cleft: one grey glove, cracked across the back; the cracks show a light while a way is open.
for name in ('the_cleft', 'the_cleft/open'):
    w, opened = Worn(name, 101), name.endswith('open')
    def glove(s, opened=opened):
        if s.face == 'top': return None
        n = abs(s.noise(s.X * 1.1, s.Y * .8, s.Z * 1.1, 4.5))
        if n < .07: return ((255, 240, 190), True) if opened else (42, 44, 50)
        return pick(STONE, 1.9 + s.light + .8 * s.noise(s.X, s.Y, s.Z, 3) - (s.y == 0) * 1.2 + (.08 < n < .13) * .9)
    w.on('right_arm', (0, 6, 0), (-6, 0, -4, 8, 7, 8, glove, {'grow': .35}))

# The Guide's Eye: a red patch over the left eye, and one thin strap right round.
w = Worn('guides_eye', 102)
strap = lambda s: (26, 24, 30) if s.face not in ('top', 'bottom') and s.y == (0 if s.face == 'right' else 1 if s.face in ('front', 'back') and s.x < s.w / 2 else 2) else None
w.on('head', (0, -5.4, 0), (-8, 0, -8, 16, 4, 16, strap, {'grow': .25}))
w.on('head', (2, -3.7, -4.35), (-2.5, -2.5, -.3, 5, 5, .6, cloth(hexes('5c1216 8a1c20 b42a2c d24a42'), folds=.6, down=1.2)), rot=(0, 0, 3))
w.paint('p1', 0, 'front', 0, 0, ['.....', '.....', '.....', '.....', '_...._'[:5]], {})

# Psyche's Wings: two pairs, an eye on each; and bare of their dust.
for name in ('psyches_wings', 'psyches_wings/bare'):
    w, bare = Worn(name, 103), name.endswith('bare')
    BLUE, ROSE = (hexes('3c4a78 5a6ca4 8494c8 b0bce0'), hexes('7a3a58 a85a78 cc849a e6b0bc')) if not bare else (hexes('77797f 8c8f95 a4a7ac bcbfc3'), hexes('7a7a7e 909094 a8a8ac c0c0c4'))
    def wing(ramp, shape, eye, bare=bare):
        """shape: for each row, from which column to which there is wing, counted out from the body."""
        def at(s, ramp=ramp, shape=shape, eye=eye):
            if s.face not in ('front', 'back'): return None
            x = s.x if (s.face == 'back') == (s.box['at'][0] < 0) else s.w - 1 - s.x
            x = s.w - 1 - x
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
            return None if bare and s.r.random() < .06 else pick(ramp, 1.4 + 1.6 * x / s.w + (abs(v - round(v)) < .1) * -1.2 + s.r.uniform(-.25, .25))
        return at
    UP = [(12, 19), (9, 22), (7, 24), (5, 25), (4, 25), (3, 25), (2, 25), (1, 24), (1, 24), (0, 23), (0, 22), (0, 21), (0, 20), (0, 18), (0, 16), (0, 13), (0, 10), (0, 6)]
    LOW = [(0, 8), (0, 12), (0, 15), (0, 17), (0, 18), (1, 19), (1, 19), (2, 19), (2, 18), (3, 18), (4, 17), (5, 16), (6, 14), (7, 13), (8, 12), (8, 11)]
    for k in (1, -1):
        x0 = 0 if k > 0 else -26
        w.on('body', (.8 * k, -4.5, 2.6), (x0, 0, 0, 26, 18, .01, wing(BLUE, UP, (17, 7))), rot=(4, -24 * k, 0), sway=5, over=(0, 0, 1))
        w.on('body', (.8 * k, 4, 2.7), (x0 if k > 0 else -20, 0, 0, 20, 16, .01, wing(ROSE, LOW, (12, 6))), rot=(-3, -30 * k, 6 * k), sway=6, over=(0, 0, 1))
    w.on('body', (0, 1, 2.4), (-1, 0, 0, 2, 11, 1, fur(hexes('2a2038 40324e 5c4a68'))), over=(0, 0, 1))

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
w.on('body', (0, -.2, 0), (-7, 0, -5, 14, 4, 10, metal(GOLD), {'grow': .3}), over=(0, 0, -.4))
w.paint('p0', 0, 'front', 0, 1, ['..r...bb...r..'], {'r': (212, 42, 42), 'b': (47, 108, 216)})
w.on('body', (2.6, .4, 2.9), (0, 0, 0, 1, 4, 1, fur(hexes('4c3a28 7a6248 a08868'))), (1, 0, 0, 1, 3, 1, fur(hexes('4c3a28 7a6248'))), (-1, 1, 0, 1, 2, 1, fur(hexes('4c3a28 7a6248'))), rot=(20, 0, -14), over=(0, 0, 1))

# The Gem Limb, three kinds: a ridge down the back, a hand, a stone in the breast.
w = Worn('gem_limb/spine', 106)
JASPER = hexes('4c1410 7c2418 a83c24 cc6838 e8a068')
for j in range(6): w.on('body', (0, .8 + 1.8 * j, 1.9), (-1.5 + .5 * (j % 2), 0, 0, 3 - j % 2, 3, 2 + (1 < j < 5), stone(JASPER, base=2.4, cracks=.5)), rot=(24, 0, 0), over=(0, 0, 1))
BERYL = hexes('1e6a64 38a094 6cc8b8 a8ece0 e8fffa')
w = Worn('gem_limb', 107)
def facet(s):
    if s.face == 'top': return None
    if s.y < 2 and s.noise(s.X, s.Y, s.Z, 2) > -.1 * (s.y + 1): return None
    f = (s.X * .8 + s.Y * 1.1 + s.Z * .5) % 5
    return pick(BERYL, 1.2 + s.light + (f < 1) * 2 + (f > 4) * -.8 + s.edge * .8 + s.r.uniform(-.2, .2)), f < .5 and s.edge
w.on('right_arm', (0, 6, 0), (-6, 0, -4, 8, 9, 8, facet, {'grow': .25}), (-6.6, 1, -1, 1, 3, 2, facet), (-4, 2, -4.6, 2, 3, 1, facet))
w = Worn('gem_limb/heart', 108)
w.on('body', (0, 4.6, -2.2), (-2, -1, -.6, 4, 4, 1, stone(hexes('5c0c10 901418 c42a24 f0603c'), base=1.6)), over=OVER)
w.paint('p0', 0, 'front', 0, 0, ['.aa.', 'abca', 'aBba', '.aa.'], {'a': (140, 20, 24), 'b': (236, 74, 48), 'c': (255, 190, 140), 'B': (200, 40, 34)}, 'bc')
w.on('body', (0, 4.6, -2.05), (-4, -3, 0, 8, 8, .01, lambda s: (120, 60, 54) if s.face == 'front' and abs(abs(s.x - 3.5) - abs(s.y - 3.5)) < 1 and s.r.random() < .8 else None), over=OVER)

# Enoch's Walk: worn sandals, and light where the sole meets the ground.
w = Worn('enochs_walk', 109)
HIDE = hexes('6b5238 8c6e4c ac8c64 c8aa80')
for b, k in LEGS:
    w.on(b, (0, 11.2, 0), (-4.5, 0, -5.5, 9, 1, 10, cloth(HIDE, folds=.3)), (-4.5, 1, -5.5, 9, .6, 10, lit(flat((250, 250, 255), 5))))
    w.on(b, (0, 8, 0), (-4, 0, -4, 8, 7, 8, lambda s: None if s.face in ('top', 'bottom') or not (s.y == 1 or s.y == 5 and s.face != 'back' or s.face == 'front' and s.x in (3, 4) and s.y > 1) else pick(HIDE, 1.5 + s.light + s.r.uniform(-.5, .5)), {'grow': .25}))

# Marks: one colour each, bands and points on both arms and up the throat.
for name, ink in (('marks', (168, 40, 36)), ('marks/blue', (52, 104, 190)), ('marks/green', (50, 140, 84)), ('marks/black', (30, 26, 36))):
    w = Worn(name, 110)
    SLEEVE = ['########', '........', '#......#', '##....##', '.##..##.', '..####..', '...##...', '........', '.##..##.', '.##..##.', '........', '########', '........', '...##...', '..####..', '.##..##.', '##....##', '#......#']
    def drawn(s, ink=ink): return ink if s.face not in ('top', 'bottom') and SLEEVE[s.y % len(SLEEVE)][s.x % 8] == '#' else None
    for b, k in ARMS: w.on(b, (0, 3.4, 0), (-6 if k < 0 else -2, 0, -4, 8, 13, 8, drawn, {'grow': .06}))
    w.on('body', (0, 0, 0), (-8, 0, -4, 16, 5, 8, lambda s, ink=ink: ink if s.face == 'front' and s.y < 4 and abs(s.x - 7.5) + s.y in (3.5, 4.5) else None, {'grow': .06}))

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
        near = (s.round + s.y * 2) % 4 < 2
        return pick(SILVER, (3.6 if near else .8) + s.r.uniform(-.4, .4)) if near or not out else None
    band(w, 'left_arm', 8, 2, twist, .35)

# The Heavy Star, in its cage, and the strap it drags down.
w = Worn('heavy_star', 113)
w.on('body', (0, 9.6, 0), (-8, 0, -4, 16, 5, 8, lambda s: None if s.face in ('top', 'bottom') or not 0 <= s.y - round((s.w - 1 - s.x if s.face in ('front',) else s.x) / (s.w - 1) * 3 if s.face in ('front', 'back') else 3 if s.face == 'right' else 0) < 2 else pick(IRON, 1.6 + s.r.uniform(-.5, .5)), {'grow': .45}), over=(0, 0, -.4))
CAGE = iron(hexes('16191e 2a3037 434c56 66717c'), base=2)
w.on('body', (-4.4, 12, -1.6), (-.5, -1, -.5, 1, 2, 1, CAGE), (-2.5, 1, -2.5, 5, 1, 5, CAGE), (-2.5, 7, -2.5, 5, 1, 5, CAGE), (-2.5, 2, -2.5, 1, 5, 1, CAGE), (1.5, 2, -2.5, 1, 5, 1, CAGE), (-2.5, 2, 1.5, 1, 5, 1, CAGE), (1.5, 2, 1.5, 1, 5, 1, CAGE), over=OVER, sway=2)
w.on('body', (-4.4, 14.2, -1.6), (-1, -1, -1, 2, 2, 2, lit(flat((214, 236, 255), 20))), over=OVER, sway=2, beat=.12)

# The Cage: mesh round the waist, a cable to the ground, and its tag.
for name in ('the_cage', 'the_cage/charged'):
    w, full = Worn(name, 114), name.endswith('charged')
    GREY = hexes('535d68 78838e a3adb6 c6cdd3')
    def mesh(s, full=full):
        if s.face in ('top', 'bottom'): return None
        if s.y in (0, s.h - 1): return pick(GREY, 1.8 + s.r.uniform(-.4, .4))
        if (s.round + s.y) % 4 and (s.round - s.y) % 4: return None
        return ((190, 226, 255), True) if full and s.r.random() < .12 else pick(GREY, 1.2 + s.r.uniform(-.5, .5))
    band(w, 'body', 7.4, 9, mesh, .6)
    w.on('body', (3.2, 11.6, 2.4), (-.5, 0, 0, 1, 22, 1, cloth(hexes('1c1e22 2e3238 444a52'), folds=.3)), over=(0, 0, 1), sway=14, rot=(12, 0, -4))
    n = w.on('body', (-3, 10.8, -2.8), (-2, 0, 0, 4, 6, .01, flat((240, 230, 168), 6)), over=OVER, sway=12, rot=(0, 0, 6))
    w.paint(n, 0, 'front', 0, 1, ['.##.', '.##.', '....', '.###'], {'#': (112, 98, 52)})

# Dry Bones: knuckles on a cord.
w = Worn('dry_bones', 115)
for i in range(5):
    w.on('body', (-5.2 + 1.3 * i, 11 + (.6, 1.4, 1.7, 1.4, .6)[i], -2.7), (-.5, -2, 0, 1, 2, 1, cloth(ROPE, folds=.3)), (-1, 0, -.5, 2, 1, 2, horn(OLD, ring=9)), (-.5, 1, 0, 1, 1, 1, horn(OLD, ring=9)), (-1, 2, -.5, 2, 1, 2, horn(OLD, ring=9)), over=OVER, sway=8 + 3 * (i % 3), rot=(0, 0, 8 - 4 * i))
w.on('body', (0, 10.6, 0), (-8, 0, -4, 16, 1, 8, open_ended(cloth(ROPE, folds=.4)), {'grow': .4}), over=(0, 0, -.4))

# The Garland, fresh and going over.
for name in ('garland', 'garland/wilting'):
    w, late = Worn(name, 116), name.endswith('wilting')
    STEM = hexes('1c4018 34702a 529a3c 82c458') if not late else hexes('3c3416 5e5224 80723a a09054')
    weave = lambda s, STEM=STEM: None if s.r.random() < .16 else pick(STEM, 1.5 + s.light + 1.3 * math.sin(s.round * 1.3 + s.y * 1.7) + s.r.uniform(-.4, .4))
    w.on('body', (0, -.4, 0), (-8, 0, -5, 16, 3, 10, open_ended(weave), {'grow': .5}), (-8, 0, -5, 16, 0.01, 10, lambda s, weave=weave: weave(s) if s.face == 'top' and (s.x < 3 or s.x > 12 or s.y < 2 or s.y > 7) else None, {'grow': .5}), over=(0, 0, -.5))
    for x, y, c, d in ((-2.6, 1.1, (212, 58, 58), (255, 226, 120)), (.4, 1.6, (240, 236, 226), (240, 200, 80)), (3, 1, (98, 120, 220), (255, 240, 170))):
        c = c if not late else tuple(int(.45 * v + .55 * u) for v, u in zip(c, (112, 88, 58)))
        n = w.on('body', (x, y, -3.1), (-2, -2, 0, 4, 4, 1, lambda s, c=c: None if (s.x in (0, 3)) and (s.y in (0, 3)) and s.face in ('front', 'back') else flat(c, 14)(s)), over=OVER, rot=(0 if not late else 34, 0, 20 * x))
        w.paint(n, 0, 'front', 1, 1, ['##', '##'], {'#': d if not late else (120, 96, 60)})

# Without Yoke: what's left of one, over the right shoulder.
w = Worn('without_yoke', 117)
YOKE = hexes('14100d 282019 41352a 5c4c3c')
w.on('body', (0, -.6, 1.9), (-16, -2, -1.5, 17, 4, 4, wood(YOKE, along='x')), (-17, -1, -1, 1, 2, 3, wood(YOKE, along='x')), (1, -2, -1.5, 2, 1, 4, wood(hexes('6b543a 94785a bfa27c'), along='x')), (1, 1, -.5, 3, 1, 1, wood(hexes('6b543a 94785a bfa27c'), along='x')), (1, 0, 0, 1, 1, 1, wood(hexes('6b543a 94785a'), along='x')), rot=(0, 0, -5), over=(0, 0, 1))
w.on('body', (-4.6, .4, 0), (-3, 0, -4, 1, 9, 1, wood(YOKE)), (2, 0, -4, 1, 9, 1, wood(YOKE)), (-3, 9, -4, 6, 1, 1, wood(YOKE, along='x')), (-3, -1, -4, 1, 1, 8, wood(YOKE, along='z')), (2, -1, -4, 1, 1, 8, wood(YOKE, along='z')), over=(0, 0, -.6), rot=(0, 0, 2))
w.on('body', (1.2, .6, 2.6), (-.5, 0, 0, 1, 9, 1, cloth(ROPE, folds=.4)), (-1, 9, -.5, 2, 2, 2, cloth(ROPE, folds=.6, torn=1)), over=(0, 0, 1), sway=18, rot=(8, 0, -8))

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
    FLESH = hexes('8a5a44 a06a50 b47c60 c89478')
    w.on('left_arm', (.2, 5, -2.1), (-1.5, -2, -.9, 3, 5, 2, skin(FLESH, base=2.2)), (-1, -3, -.6, 2, 7, 1, skin(FLESH, base=.8)), (-2, -1, -.6, 4, 3, 1, skin(FLESH, base=.8)), over=(0, 0, -1), beat=.14)
    if third:
        def veins(s):
            if s.face in ('top', 'bottom'): return None
            n = abs(s.noise(s.X * .9, s.Y * .45, s.Z * .9, 3))
            return (222, 214, 196) if n < .09 else (150, 110, 96) if n < .15 else None
        w.on('left_arm', (0, -2, 0), (-2, 0, -4, 8, 22, 8, veins, {'grow': .07}))
        w.on('body', (0, 0, 0), (0, 0, -4, 8, 8, 8, veins, {'grow': .07}))
