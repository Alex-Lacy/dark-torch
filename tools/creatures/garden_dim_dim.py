"""A Dim, from the Dark Room spec: a body in five builds, a head and a tuft for every kind, eyes, paws and the small things it acts with.
First draft by Opus; needs Astra review.

It is drawn at twice the game's usual fineness (32 pixels to a block), so the renderer halves it. Every part stands alone: the renderer
places them, shows one torso, one belly and one head, and moves them from code, because a Dim's build and its movements have to blend.
In this file y is given upward: from the floor for torsos and bellies, from the top of the head for heads and tufts.

Besides the skin it writes garden/dim/outline_0 to outline_8 (the chalk drawing of a Dim that isn't here yet, eaten away from the belly
outward as it fills with colour) and garden/dim/spill (the belly's light on its own skin). Run: python3 tools/sculpt.py garden_dim_dim
"""
import math

from sculpt import *

SKIN = hexes('3b3148 4d425d 625574 796b8e 9080a8 aa99c0 c9b9da e8ddf2')
BRASS = hexes('5e4238 8a6240 b98a4c e2bd74')
CREAM, CHALK, INK, POCKET = (255, 246, 220), (255, 226, 178), (17, 12, 22), (52, 38, 50)
KINDS = ('stub fork fan vee hoop stair plume spire crown fin cap grin croak tear coal twin drift '
         'glint soot bell moss smoulder frost echo_ear lump needle weep knot blot hush stray '
         'star_counter sitter drip cinder little_sun sprout echo moon_calf last_one').split()

g = Sculpt('DimBody', 'garden/dim/body', seed=61, note='A Dim (the Dark Room spec, section 2): every torso, belly, head and tuft. DimLook chooses and moves them.')
masks, sorts = {}, {}


def box(x, y, z, w, h, d):
    """x and z are its middle, y its bottom, upward."""
    return x - w / 2, -(y + h), z - d / 2, w, h, d


def round_(y, h, w, d, c=2, x=0, z=0):
    """A slab with its upright corners stepped in."""
    return [box(x, y, z, w - 2 * c, h, d), box(x, y, z, w, h, d - 2 * c)]


def put(name, sort, *boxes, at=(0, 0, 0), roll=0):
    flat_ = [b for part in boxes for b in (part if isinstance(part, list) else [part])]
    sorts[name] = sort
    cells = set()
    for x, y, z, w, h, d in flat_:
        cells |= {(math.floor(x) + i, math.floor(y) + j) for i in range(round(w)) for j in range(round(h))}
    if sort == 'torso' and not name.startswith(('limb', 'hind')):     # The head goes on from here, so there is no edge between them.
        top = min(y for _, y in cells)
        cells |= {(x, top - j) for x in range(-8, 8) for j in (1, 2, 3)}
        low = max(y for _, y in cells)
        cells |= {(x, low + j) for x, y in list(cells) if y == low for j in (1, 2, 3)}
    if sort == 'head':
        cells |= {(x, j) for x in range(-14, 14) for j in range(11, 15)}
    if sort == 'belly':     # It runs into the floor.
        low = max(y for _, y in cells)
        cells |= {(x, low + j) for x, y in list(cells) if y == low for j in (1, 2, 3)}
    masks[name] = cells
    g.part(name, None, (at[0], -at[1], at[2]), *[(*b, painter(name)) for b in flat_], rot=(0, 0, roll))


def deep(name, s):
    """How many pixels in from the edge of its shape, seen from the front: 1 is the edge itself."""
    x, y, m = math.floor(s.X), math.floor(s.Y), masks[name]
    for r in range(1, 5):
        if any((x + i, y + j) not in m for i, j in ((r, 0), (-r, 0), (0, r), (0, -r))):
            return r
    return 5


def eyes_at(name):
    return (7, -2) if name == 'head_croak' else (4, -6)


def painter(name):
    sort = sorts[name]

    def fur(s):
        x, y = math.floor(s.X), math.floor(s.Y)
        if s.face == 'bottom':
            return pick(SKIN, 0.6)
        if s.face == 'top':
            return pick(SKIN, 6 if s.edge else 5)
        fleck = (x * 7 + (y // 2) * 13 + (y // 6)) % 19 == 0
        if s.face in ('left', 'right'):
            return pick(SKIN, 3.1 + (0.9 if fleck else 0) + (1.4 if s.y == 0 and sort != 'torso' else 0) - 0.8 * (s.y / s.h if sort == 'torso' else 0))
        d = deep(name, s)
        if sort == 'torso':
            up = -y / max(1, -min(j for _, j in masks[name]))
            t = 2.6 + 1.5 * up
            t = 5.9 if d == 1 and up > 0.18 else 4.6 if d == 1 else t + 0.7 if d == 2 else t
            if up > 0.72 and abs(x + 0.5) < 9:
                t = min(t, 2.6)        # In the shade of its head.
        else:
            t = 7 if d == 1 else 5.2 if d == 2 else 4.4 - 0.08 * max(0, y + 8)
            if y > -2 and d > 1:
                t -= 0.9
        ex, ey = eyes_at(name)
        if sort == 'head' and s.face == 'front' and 'croak' not in name and abs(abs(x + 0.5) - ex) < 3 and abs(y + 0.5 + ey + 12 - 0) < 0:
            t = 1
        if name == 'head_c_sponge' and s.face == 'front' and d > 1:
            for hx, hy, r in ((-9, -9, 1.7), (-10, -2.5, 2), (9, -10.5, 1.4), (10, -5, 2), (0, 0, 1.6), (0, -9.5, 1), (-5, -12, 1), (6, -1, 1)):
                if math.hypot(x + 0.5 - hx, -(y + 0.5) - hy) < r:
                    return pick(SKIN, 1)
        if fleck and d > 2:
            t += 0.9
        return pick(SKIN, t)

    def worn(s):
        """A grown body: its fur, and what has become of it."""
        body, build = name.split('_')[1:3]
        high, neck, _, _ = FRAMES[build]
        x, up, c = math.floor(s.X), -1 - math.floor(s.Y), fur(s)
        side, d = s.face in ('left', 'right'), deep(name, s)
        flat_ = s.face in ('top', 'bottom')
        t = 5.8 if d == 1 else 4.4 - 0.12 * max(0, neck - up)
        if side:
            t = 3.4
        limb = name.startswith('limb')
        if body == 'cask' and limb:
            return pick(BRASS, 3 if s.face == 'top' or s.y == 0 else 2 if not side else 1)
        if body in ('cask', 'geyser') and not flat_:
            hoop = body == 'cask' and up in (2, 3, high - 4, high - 3) or body == 'geyser' and not limb and up == neck - 2
            if hoop:
                return pick(BRASS, (2 if up in (3, high - 3) else 1) + (x % 9 == 2) - side)
            if not limb and up > 0:
                return pick(SKIN, t - 1.6 * ((x if not side else math.floor(s.Z)) % 4 == 0) + 0.5 * ((x + up * 3) % 11 == 0))
        if body in ('geyser', 'leaper') and limb:
            return pick(SKIN, 7 if s.face == 'top' or s.y == 0 else 5 if not side else 3.6)
        if body == 'leaper' and up < 9 and not flat_:
            # The curve of a thigh, and a pale foot.
            r = math.hypot((abs(s.X + 0.5) - 9) / 6, (up - 3.5) / 4.5)
            return pick(SKIN, 6.8 if up < 2 and s.Z < -8 else 6 if 0.8 < r < 1.05 and up > 3 else 4.8 - 0.5 * r) if not side else c
        if body == 'cowl' and not flat_:
            # Folds from the throat down, and a paler hem.
            fold = math.floor((s.X + 0.5) * (1 + 0.5 * up / neck) / 2.0) if not side else math.floor(s.Z / 3)
            if limb:
                return pick(SKIN, 6.6 if d == 1 else 1.4)
            return pick(SKIN, 6.4 if d == 1 or up in (3, 4) and abs(x + 0.5) > 6 and fold % 2 == 0 else (4.2 if fold % 2 else 3) + 0.7 * (up / neck) - 0.6 * side)
        if body == 'beacon' and not flat_ and neck - 6 <= up < neck:
            return pick(SKIN, 7 if up in (neck - 3, neck - 1) else 4.4 + (0.9 if (x + up) % 4 == 0 else 0) if up >= neck - 4 else 6)
        if body == 'lighthouse' and not flat_:
            if up >= neck - 3 and up < neck - 1:
                return pick(SKIN, 7 if up == neck - 2 else 4)
            if up >= neck - 1 and abs(x + 0.5) > 9:
                return pick(SKIN, 6)
            return pick(SKIN, (6.2 if (up // max(2, (neck - 3) // 4)) % 2 else 2.6) - 0.7 * side)
        if body == 'flicker' and not flat_ and limb:
            # Its edges are a little ahead of it on one side, and behind on the other.
            return (120, 214, 226) if s.x == 0 and not side else (236, 128, 200) if s.x == s.w - 1 and not side and d == 1 else pick(SKIN, t + (1 if s.y == 0 else 0) - 0.4 * (s.y % 2))
        if body == 'corona':
            return pick(SKIN, 6.5 if d == 1 and not side else 1.2 if d > 2 else 2)
        return c

    def shine(s):
        """Grey, for the renderer to colour. Darkest at the edge, and never white in the middle."""
        d = deep(name, s)
        if sort == 'belly':
            if s.face in ('left', 'right', 'top'):
                v = 178
            else:
                v = 190 if d == 1 else 226 if d == 2 else 250
        else:
            h = max(j for _, j in masks[name]) - min(j for _, j in masks[name]) + 1
            up = (max(j for _, j in masks[name]) - math.floor(s.Y)) / h
            v = 165 + 90 * min(1, up * 1.5)
            if s.face in ('left', 'right'):
                v -= 40
            if (math.floor(s.X) * 5 + math.floor(s.Y) * 3) % 11 == 0 and d > 1:
                v -= 24
        v = max(0, min(255, round(v)))
        return v, v, v

    def ear(s):
        c = fur(s)
        return c

    def pane(s):
        """The Beacon's belly, with bars; and the Corona's, all but a crescent of it gone."""
        v = shine(s)
        _, body, build = name.split('_')
        w, h, up0 = BELLIES[body][build]
        x, up = math.floor(s.X) + 0.5, -0.5 - math.floor(s.Y) - up0
        if body == 'corona':
            if s.face != 'front':
                return None
            if math.hypot(x / (w * 0.5 - 1.2), (up - h * 0.8) / (h * 0.62)) < 1 or up > h * 0.8:
                return None
        if body == 'beacon' and s.face == 'front' and (abs(x) < 1 or h > 6 and math.floor(up) == h // 2 or s.x in (0, s.w - 1) or s.y in (0, s.h - 1)):
            return 74, 66, 78
        return v

    if name.startswith(('grown', 'limb')) and sort == 'torso':
        return worn
    if sort == 'belly' and name.count('_') == 2 and name.startswith('belly'):
        return pane
    return {'torso': fur, 'head': fur, 'paw': lambda s: pick(SKIN, 6 if s.face == 'top' or s.y >= s.h - 1 else 4.8 if s.face in ('front', 'back') else 3.4), 'horn': ear,
            'belly': shine, 'tuft': shine, 'plain': None}[sort] if sort != 'own' else owns[name]


# ---- What it's made of. Widths, depths and heights by build, long 2 to round 2. DimLook has the same numbers. ----

TORSO = {'long2': [round_(0, 2, 14, 13), round_(2, 14, 12, 12)],
         'long1': [round_(0, 2, 16, 14), round_(2, 12, 14, 14)],
         'plain': [round_(0, 1, 18, 16), round_(1, 8, 20, 18), round_(9, 2, 18, 16)],
         'round1': [round_(0, 1, 22, 17), round_(1, 1, 24, 19), round_(2, 8, 26, 20), round_(10, 2, 22, 18), round_(12, 1, 18, 16)],
         'round2': [round_(0, 1, 24, 18), round_(1, 1, 26, 20), round_(2, 10, 28, 22), round_(12, 2, 24, 19), round_(14, 1, 18, 16)]}
BELLY = {'long2': (6, 13, 12), 'long1': (6, 11, 14), 'plain': (12, 8, 18), 'round1': (18, 10, 20), 'round2': (20, 12, 22)}
for n, bs in TORSO.items():
    put('torso_' + n, 'torso', *bs)
for n, (w, h, d) in BELLY.items():
    z = -d / 2 - 0.5
    rows = [box(0, 0, z, w, h - 3, 1), box(0, h - 3, z, w - 2, 2, 1), box(0, h - 1, z, max(2, w - 6), 1, 1)] if w > 8 else [box(0, 0, z, w, h - 2, 1), box(0, h - 2, z, w - 2, 1, 1), box(0, h - 1, z, w - 4, 1, 1)]
    put('belly_' + n, 'belly', *rows)

# Heads. All are 16 deep with the face at the front of that, and the eyes in the same place, but the Croak's, which are up on its bumps.
put('head_stub', 'head', round_(-12, 9, 18, 16), round_(-3, 1, 16, 14, 1), round_(-2, 1, 14, 12), round_(-1, 1, 10, 8))
put('head_fork', 'head', round_(-12, 6, 20, 16), round_(-6, 4, 18, 16), round_(-2, 2, 14, 12), round_(0, 2, 10, 8), round_(2, 2, 6, 6, 1))
put('head_fan', 'head', round_(-12, 2, 20, 14), round_(-10, 2, 26, 16), round_(-8, 5, 30, 16), round_(-3, 2, 26, 14), round_(-1, 1, 18, 10))
put('head_vee', 'head', round_(-12, 9, 16, 16, 1), round_(-3, 2, 14, 14), round_(-1, 1, 8, 10))
put('head_hoop', 'head', round_(-12, 12, 20, 16, 1))
put('head_stair', 'head', box(-6.5, -12, 0, 7, 9, 14), box(0, -12, 0, 6, 13, 16), box(6.5, -12, 0, 7, 17, 14), box(0, -12, 0, 18, 9, 16))
put('head_plume', 'head', round_(-12, 7, 22, 16), round_(-5, 3, 20, 16), round_(-2, 1, 14, 12))
put('head_spire', 'head', round_(-12, 8, 14, 16, 1), round_(-4, 2, 11, 12, 1), round_(-2, 2, 8, 9, 1), round_(0, 2, 6, 7, 1))
put('head_crown', 'head', round_(-12, 11, 20, 16), round_(-1, 1, 18, 14))
put('head_fin', 'head', round_(-12, 2, 16, 14), round_(-10, 7, 18, 16), round_(-3, 2, 16, 14), round_(-1, 1, 10, 10))
put('head_cap', 'head', round_(-12, 10, 14, 16, 1))
# Three fat ribs, as a pumpkin has.
put('head_grin', 'head', round_(-13, 10, 13, 16), round_(-3, 3, 11, 14), box(-10, -13, 0, 7, 9, 14), box(-10.5, -4, 0, 6, 3, 12), box(10, -13, 0, 7, 9, 14), box(10.5, -4, 0, 6, 3, 12))
put('head_croak', 'head', round_(-12, 2, 22, 14), round_(-10, 7, 26, 16), box(-7, -3, -2, 8, 7, 12), box(7, -3, -2, 8, 7, 12))
put('head_tear', 'head', round_(-13, 2, 14, 14), round_(-11, 3, 20, 16), round_(-8, 3, 24, 16), round_(-5, 2, 20, 16), round_(-3, 2, 15, 14), round_(-1, 1, 10, 12))
# A broken lump: high on one side, a chip out of the other, and wider at the top than the bottom.
put('head_coal', 'head', round_(-13, 3, 18, 14, 1), box(0, -10, 0, 24, 6, 16), box(-6, -4, 0, 13, 5, 14), box(-8, 1, 0, 7, 3, 11), box(6, -4, 1, 7, 2, 12), box(12, -9, -1, 3, 4, 9))
put('head_twin', 'head', round_(-12, 10, 22, 16), round_(-2, 1, 18, 14))
put('head_drift', 'head', round_(-12, 10, 16, 16), round_(-2, 1, 14, 14))



# The ten between-kinds: each a cross of its two lights' heads (section 14).
put('head_glint', 'head', round_(-12, 2, 16, 14), round_(-10, 7, 20, 16), round_(-3, 2, 14, 14), round_(-1, 1, 8, 10))
put('head_soot', 'head', box(-5, -12, 0, 11, 8, 16), box(5, -12, 0, 11, 14, 15), box(0, -12, 0, 20, 8, 14))
put('head_bell', 'head', round_(-13, 2, 30, 16), round_(-11, 2, 25, 16), round_(-9, 5, 20, 16), round_(-4, 3, 18, 16), round_(-1, 2, 13, 12), round_(1, 1, 7, 8))
put('head_moss', 'head', round_(-12, 7, 20, 16), round_(-5, 4, 24, 16), round_(-1, 1, 20, 14))
put('head_smoulder', 'head', round_(-13, 4, 28, 16), round_(-9, 3, 24, 16), round_(-6, 3, 20, 16), round_(-3, 3, 16, 14), box(-6, 0, 0, 4, 2, 10), box(6, 0, 0, 4, 1, 10))
put('head_frost', 'head', round_(-12, 9, 15, 16, 1), round_(-3, 3, 12, 12, 1))
put('head_echo_ear', 'head', round_(-12, 9, 18, 16), round_(-3, 2, 14, 14))
put('head_lump', 'head', round_(-13, 2, 24, 14), round_(-11, 6, 28, 16), round_(-5, 3, 24, 16), round_(-2, 1, 16, 14))
put('head_needle', 'head', round_(-12, 12, 14, 14, 1), box(-6, -5, 0, 4, 6, 10), box(5.5, -9, 0, 5, 7, 10), round_(0, 2, 8, 8, 1))
put('head_weep', 'head', round_(-12, 9, 18, 16), round_(-3, 3, 14, 14), round_(0, 2, 8, 8))
# The four odd ones (section 5.3), which look like no light at all.
put('head_knot', 'head', round_(-12, 9, 16, 16), round_(-3, 2, 12, 12))
put('head_blot', 'head', round_(-12, 9, 20, 16), box(-5, -3, 0, 11, 4, 14), box(6, -3, 0, 6, 2, 12), box(-12, -9, 0, 5, 4, 8), box(12, -6, 0, 5, 5, 8), box(-9, 1, 0, 3, 4, 6), box(13, -10, 0, 2, 2, 5))
put('head_hush', 'head', round_(-13, 12, 22, 16), round_(-1, 4, 18, 15), box(3, 3, 1, 12, 3, 12), box(8, 5, 1, 8, 3, 8))
put('head_stray', 'head', round_(-12, 9, 18, 16), box(-4, -3, 0, 9, 2, 14))
# The nine deep kinds (sections 5.4 and 10), one for each floor that has one.
put('head_star_counter', 'head', round_(-12, 9, 16, 16), round_(-3, 2, 12, 12), round_(-1, 1, 7, 8))
put('head_sitter', 'head', round_(-13, 7, 26, 16), round_(-6, 3, 20, 14), round_(-3, 2, 12, 10))
put('head_drip', 'head', round_(-12, 8, 16, 16), round_(-4, 2, 12, 14), round_(-2, 2, 7, 8))
put('head_cinder', 'head', round_(-12, 9, 20, 16, 1), round_(-3, 2, 18, 14))
put('head_little_sun', 'head', round_(-15, 2, 12, 14), round_(-13, 2, 16, 16), round_(-11, 8, 20, 16), round_(-3, 2, 16, 14), round_(-1, 1, 12, 10))
put('head_sprout', 'head', round_(-12, 8, 20, 16), round_(-4, 2, 18, 14), round_(-2, 1, 12, 10))
put('head_echo', 'head', round_(-12, 11, 18, 16, 1))
put('head_moon_calf', 'head', round_(-12, 9, 18, 16), round_(-3, 2, 14, 14))
put('head_last_one', 'head', round_(-12, 9, 16, 16), round_(-3, 1, 12, 12))


def tuft(kind, i, *boxes, at=(0, 0, 0), roll=0, sort='tuft'):
    put(f"{'glow' if sort == 'tuft' else 'horn'}_{kind}_{i}", sort, *boxes, at=at, roll=roll)


tuft('stub', 0, box(0, -1, 0, 4, 5, 4), box(1, 4, 0, 4, 2, 4), box(3, 5, 0, 4, 3, 3))
tuft('fork', 0, box(0, -1, 0, 3, 4, 3), box(-1, 3, 0, 3, 4, 3), box(-2, 7, 0, 2, 2, 2), at=(-1.5, 3, 0), roll=-12)
tuft('fork', 1, box(0, -1, 0, 3, 4, 3), box(1, 3, 0, 3, 3, 3), box(2, 6, 0, 2, 2, 2), at=(1.5, 3, 0), roll=12)
for i in range(5):
    tuft('fan', i, box(0, 0, 0, 3, 5 + (i == 2) + (0 < i < 4), 2), at=((i - 2) * 1.6, -0.5, i % 2 * 0.4), roll=(i - 2) * 27)
for i, k in ((0, -1), (1, 1)):
    bs = lambda w, d, z, cut: (box(0, 0 if not cut else 1, z, w, 4, d), box(0, 4, z, w + 1 - (2 if cut else 0), 5, d), box(0, 9, z, w - 1, 3, d), *([] if cut else [box(0, 12, z, 2, 2, d)]))
    tuft('vee', i, *bs(5, 3, 0, False), at=(k * 5, -4, 1), roll=k * 24, sort='horn')
    tuft('vee', i, box(0, 2, -1.8, 3, 8, 1), box(0, 10, -1.8, 2, 3, 1), at=(k * 5, -4, 1), roll=k * 24)
tuft('hoop', 0, box(-5, -1, 0, 2, 7, 3), box(5, -1, 0, 2, 7, 3), box(-4, 5, 0, 2, 2, 3), box(4, 5, 0, 2, 2, 3), box(0, 6, 0, 8, 2, 3))
for i, (x, y) in enumerate(((-6.5, -3), (0, 1), (6.5, 5))):
    tuft('stair', i, box(0, 0, 0, 3, 2, 3), box(0, 2, 0, 1, 2, 1), at=(x, y, 0))
for i, (x, y, w, h) in enumerate(((0, -1, 6, 3), (1.5, 2, 9, 3), (-1.5, 5, 7, 3), (1, 8, 4, 2))):
    tuft('plume', i, round_(0, h, w, min(w, 7), 1), at=(x, y, 0))
tuft('spire', 0, box(0, 0, 0, 4, 4, 4), box(0, 4, 0, 3, 4, 3), box(0, 8, 0, 2, 3, 2))
for i, (x, z, w, h, r) in enumerate(((-8, -1, 3, 7, -30), (-4.5, 1, 4, 9, -12), (0, -1, 5, 11, 0), (5, 1, 4, 8, 14), (8.5, -1, 3, 7, 32))):
    tuft('crown', i, box(0, -2, 0, w, 3, 4), box(0, 1, 0, w + 1, h - 5, 4), box(0, h - 4, 0, w - 1, 2, 3), box(0, h - 2, 0, w - 2, 2, 2), at=(x, 0, z), roll=r)
for i, k in ((0, -1), (1, 1)):
    # A fish's fins, low on the cheeks and swept back and down, so that nobody takes them for wings; and a sail along its back.
    tuft('fin', i, box(k * 1, -4, 0, 2, 5, 2), box(k * 3, -6, 1, 2, 6, 2), box(k * 5, -8, 2, 2, 6, 2), at=(k * 8.5, -7, 0))
tuft('fin', 2, box(0, -1, -3, 2, 3, 3), box(0, -1, 0, 3, 6, 3), box(0, -1, 3, 3, 8, 3), box(0, 0, 6, 2, 5, 3))
put('horn_cap_0', 'horn', round_(0, 2, 26, 22), round_(2, 3, 28, 24, 3), round_(5, 2, 22, 20, 3), round_(7, 1, 14, 14, 3), at=(0, -3, 0))
put('glow_cap_0', 'tuft', box(-8, 2, -12, 5, 3, 1), box(1, 3, -12, 4, 2, 1), box(9, 2, -11, 3, 2, 2), box(4, 7, 0, 6, 2, 6), box(-6, 6, -4, 5, 2, 5), box(0, -1, -10.5, 20, 1, 1), at=(0, -3, 0))
tuft('grin', 0, box(0, -3, 0, 5, 3, 5), box(0, 0, 0, 4, 3, 4), box(-2, 2, 0, 4, 2, 3), box(5, -1, 0, 6, 2, 4), box(8, -2, 0, 3, 2, 3))
for i, k in ((1, -1), (2, 1)):
    tuft('grin', i, box(k * 1.5, 0, 0, 3, 2, 1), box(k * 4.5, 1, 0, 3, 2, 1), box(k * 7, 2, 0, 2, 2, 1), at=(0, -13, -8))
for i, k in ((0, -1), (1, 1)):
    tuft('croak', i, round_(0, 2, 6, 6, 1), at=(k * 7, 4, -1))
tuft('tear', 0, box(0, -1, 0, 4, 5, 4), box(3, 3, 0, 8, 2, 4), box(8, 1, 0, 3, 3, 3), at=(0, 0, 0))
tuft('tear', 1, box(0, -2, 0, 1, 2, 1), box(0, -5, 0, 3, 3, 3), at=(8, 1, 0))
cracks = {0: ((-9, -4, 1, 2), (-8, -6, 1, 3), (-9, -8, 1, 2), (-8, -11, 1, 3), (-10, -7, 1, 1)), 1: ((0, -4, 1, 3), (1, -6, 1, 2), (0, -8, 1, 2), (1, -1, 2, 1), (-1, -10, 2, 1)),
          2: ((9, -5, 1, 2), (8, -8, 1, 3), (9, -11, 1, 3), (10, -8, 1, 1), (7, -6, 1, 1))}
for i, cs in cracks.items():
    tuft('coal', i, *(box(x, y, -7.6 if y > -4 else -8.1, w, h, 1) for x, y, w, h in cs))
tuft('coal', 3, box(7, -3, 1, 4, 3, 4), box(8, 0, 1, 2, 2, 2), box(0, 1, 0, 3, 2, 3), box(-8, 4, 0, 4, 1, 5))
for i, k in ((0, -1), (1, 1)):
    tuft('twin', i, box(0, -1, 0, 4, 4, 4), box(k, 3, 0, 4, 2, 4), box(k * 3, 4, 0, 4, 3, 3), at=(k * 4.5, -1, 0))
# A drift the wind has pushed to one side, hanging over the edge.
tuft('drift', 0, round_(-3, 3, 24, 18), box(9, -5, 0, 6, 2, 12), box(-10, -6, 0, 4, 3, 10), round_(0, 2, 18, 14, 2, 1), round_(2, 2, 12, 10, 2, 3), round_(4, 2, 6, 6, 1, 5))
for i, (x, y) in enumerate(((-9, 3), (9, 5), (3, 8))):
    tuft('drift', i + 1, box(0, -1, 0, 3, 1, 1), box(0, -2, 0, 1, 3, 1), at=(x, y, -2))

# The between-kinds.
tuft('glint', 0, box(0, -1, 0, 3, 2, 3), box(0, 1, 0, 6, 2, 4), box(0, 3, 0, 9, 3, 5), box(0, 6, 0, 6, 2, 4), box(0, 8, 0, 3, 2, 3))
for i, k in ((1, -1), (2, 1)):
    tuft('glint', i, box(0, -1, 0, 2, 3, 2), box(0, 2, 0, 3, 3, 2), box(0, 5, 0, 1, 2, 1), at=(k * 8, -3, 0), roll=k * 38)
tuft('soot', 0, round_(0, 4, 13, 9), round_(4, 3, 9, 7, 1, -1), box(-3, 7, 0, 5, 2, 4), at=(-7, -4, 0))
tuft('soot', 1, box(0, 0, 0, 1, 1, 1), box(0, 1, 0, 3, 3, 3), box(0, 4, 0, 1, 2, 1), at=(5, 2, 0))
tuft('bell', 0, box(-3.5, -1, 0, 2, 5, 3), box(3.5, -1, 0, 2, 5, 3), box(0, 4, 0, 7, 2, 3), at=(0, 2, 0))
tuft('bell', 1, box(0, -12, -8.1, 24, 1, 1), box(0, -4, -8.1, 14, 1, 1))
tuft('moss', 0, box(-6, -1, 0, 7, 4, 7), box(6, -1, 0, 7, 3, 7), box(0, -1, 0, 6, 2, 8), box(-6, 3, 0, 4, 1, 4), box(1, 1, 0, 2, 3, 2))
for i, k in ((1, -1), (2, 1)):
    tuft('moss', i, box(k * 1, -6, 0, 3, 7, 3), box(k * 1, -9 - i, 0, 2, 3 + i, 2), box(k * -2, -4, -5, 3, 5, 2), box(k * 3, -4 - i, 1, 2, 5 + i, 3), at=(k * 11, -3, -2))
tuft('smoulder', 0, box(1, 0, 0, 5, 3, 4), box(4, 3, 0, 5, 2, 3), box(1, 4, 0, 5, 2, 3), box(-2, 6, 0, 4, 2, 3), box(0, 8, 0, 3, 1, 2))
tuft('smoulder', 1, *(box(x, y, -8.1, w, h, 1) for x, y, w, h in ((-10, -11, 1, 4), (-9, -8, 1, 2), (10, -11, 1, 3), (9, -9, 1, 3), (-8, -12, 3, 1), (7, -12, 2, 1))), box(-2, -2, -7.1, 1, 3, 1), box(3, -3, -7.1, 1, 3, 1))
tuft('frost', 0, box(0, -1, 0, 3, 11, 3), box(0, 5, 0, 9, 2, 2), box(-4, 7, 0, 1, 1, 2), box(4, 7, 0, 1, 1, 2))
for i, k in ((1, -1), (2, 1)):
    tuft('frost', i, box(0, 0, 0, 3, 9, 3), box(0, 5, 0, 7, 2, 2), at=(k * 4, -4, 0), roll=k * 68)
bs = lambda z, d, cut: (box(0, 0 + cut, z, 6 - cut, 4, d), box(0, 4, z, 7 - 2 * cut, 5, d), box(0, 9, z, 5 - cut, 3, d), *([] if cut else [box(0, 12, z, 3, 1, d)]))
tuft('echo_ear', 0, *bs(0, 3, 0), at=(-5, -4, 1), roll=-10, sort='horn')
tuft('echo_ear', 0, *bs(-1.8, 1, 1), at=(-5, -4, 1), roll=-10)
tuft('echo_ear', 1, box(0, -1, 0, 5, 3, 3), round_(2, 8, 13, 3, 2), box(0, 10, 0, 9, 2, 3), at=(6, -5, 1), roll=62, sort='horn')
tuft('echo_ear', 1, box(0, 1, -1.8, 2, 10, 1), box(-3, 3, -1.8, 1, 7, 1), box(3, 3, -1.8, 1, 7, 1), at=(6, -5, 1), roll=62)
tuft('lump', 0, round_(0, 5, 13, 12), round_(5, 2, 9, 8), at=(6, -2, 0), roll=9, sort='horn')
tuft('lump', 0, box(-2, 6, 0, 2, 3, 2), box(-2, 8, 0, 6, 2, 5), box(3, 5, -2, 2, 2, 2), box(3, 7, -2, 4, 1, 4), at=(6, -2, 0), roll=9)
tuft('lump', 1, box(-7, -2, 0, 3, 2, 1), box(-4.5, -1, 0, 3, 2, 1), box(-1.5, -2, 0, 3, 2, 1), box(1.5, -1, 0, 3, 2, 1), box(4.5, 0, 0, 3, 2, 1), box(7, 1, 0, 2, 2, 1), at=(0, -12, -8))
tuft('needle', 0, box(0, 0, 0, 1, 5, 1), at=(0, 2, 0))
tuft('needle', 1, box(0, -1, 0, 3, 1, 3), box(0, 0, 0, 5, 2, 4), box(0, 2, 0, 3, 1, 3), box(0, 3, 0, 1, 1, 1), at=(0, 6, 0))
for i, k in ((0, -1), (1, 1)):
    tuft('weep', i, box(k * 3.5, 0, 0, 7, 3, 4), box(k * 9, -1, 0, 5, 3, 4), box(k * 12.5, -4, 0, 3, 5, 4), box(k * 13.5, -11 - 2 * i, 0, 2, 8 + 2 * i, 4), box(k * 13.5, -13 - 2 * i, 0, 1, 2, 2), at=(0, 2, 0))
# The odd ones.
for i, k in ((0, -1), (1, 1)):
    tuft('knot', i, box(k * 3, 1, 0, 3, 3, 3), box(k * 5, 3, 0, 3, 3, 3), box(k * 8, 5, 0, 6, 2, 3), box(k * 11, 0, 0, 2, 6, 3), box(k * 8, -2, 0, 6, 2, 3), box(k * 5, -1, 0, 3, 3, 3), at=(0, 1, 0))
tuft('knot', 2, box(0, -1, 0, 5, 6, 6), box(-3, -3, -5, 2, 5, 2), box(3, -4, -5, 2, 5, 2), at=(0, 0, 0))
tuft('blot', 0, box(0, 0, 0, 3, 3, 3), box(0, 3, 0, 1, 1, 1), at=(-3, 5, 0))
tuft('blot', 1, box(0, 0, 0, 5, 4, 4), box(-1, 4, 0, 3, 1, 3), at=(5, 1, 0))
tuft('blot', 2, box(0, 0, 0, 2, 2, 2), at=(11, 6, 0))
tuft('blot', 3, box(-6, -2, -8.1, 3, 2, 1), box(-7, -3, -8.1, 2, 2, 1), box(8, -10, -8.1, 2, 2, 1))
tuft('hush', 0, box(0, 0, 0, 5, 5, 5), box(0, -2, 0, 3, 2, 3), at=(12.5, 1, 1))
tuft('stray', 0, box(0, 0, 0, 5, 3, 4), box(1, 3, 0, 4, 2, 3), box(2, 5, 0, 2, 2, 2), at=(5, 3, 0))
bs = lambda w, d, z, cut: (box(0, 0 if not cut else 1, z, w, 4, d), box(0, 4, z, w + 1 - (2 if cut else 0), 4, d), box(0, 8, z, w - 1, 2, d))
tuft('stray', 1, *bs(5, 3, 0, False), at=(-7, -4, 1), roll=-34, sort='horn')
tuft('stray', 1, box(0, 2, -1.8, 3, 6, 1), at=(-7, -4, 1), roll=-34)
tuft('stray', 2, box(1, 0, 0, 2, 5, 2), box(3, -2, 1, 2, 5, 2), at=(9, -9, 0))
# The deep kinds.
for i, (x, y) in enumerate(((-13, -1), (-7.5, 4), (0, 6), (7.5, 4), (13, -1))):
    tuft('star_counter', i, box(0, -2.5, 0, 1, 5, 2), box(0, -.5, 0, 5, 1, 2), box(0, -1.5, 0, 3, 3, 2), at=(x, y, 0))
tuft('sitter', 0, box(-2, 0, 0, 15, 5, 6), box(-2, 5, 0, 9, 1, 4), box(-2, -1, 0, 9, 1, 4), box(-11, 1, 0, 3, 3, 4), box(7, 1.5, 0, 4, 2, 3), box(10.5, 3, 0, 3, 4, 2), box(13, 5, 0, 2, 3, 2), box(10.5, -2, 0, 3, 4, 2), box(13, -3, 0, 2, 3, 2), at=(0, 0, 0))
tuft('sitter', 1, box(-8, 2, -3.2, 1, 1, 1), at=(0, 0, 0), sort='horn')
tuft('drip', 0, box(0, -1, 0, 3, 3, 3), box(0, 2, 0, 12, 2, 8), box(-6.5, 4, 0, 3, 3, 8), box(6.5, 4, 0, 3, 3, 8), box(-8, 6, 0, 2, 2, 6), box(8, 6, 0, 2, 2, 6))
tuft('drip', 1, box(0, 0, 0, 4, 3, 4), box(0, 3, 0, 2, 2, 2), at=(0, 5, 0))
tuft('cinder', 0, box(0, -2, 0, 13, 4, 10), box(1, 2, 0, 12, 2, 8), box(3, 4, 0, 8, 2, 6), box(5, 6, 0, 5, 2, 4), box(7, 8, 0, 3, 1, 3), at=(-2, 0, 0))
tuft('cinder', 1, box(0, -1, 0, 4, 4, 5), box(-1, 3, 0, 3, 2, 3), box(-2, 5, 0, 1, 1, 2), at=(-8, -1, 0), roll=-14)
tuft('cinder', 2, box(0, 0, 0, 3, 2, 3), at=(9, -2, 0))
tuft('cinder', 3, box(-13, 1, 0, 2, 2, 2), box(12, 4, 0, 2, 2, 2), box(-10, 6, 0, 1, 1, 1))
for i in range(7):
    tuft('little_sun', i, box(0, 10.5, 0, 4, 2, 3), box(0, 12.5, 0, 2, 2, 2), at=(0, -6, 1), roll=(i - 3) * 38)
tuft('sprout', 0, box(0, -1, 0, 2, 5, 2), box(1, 4, 0, 2, 3, 2))
tuft('sprout', 1, box(-2, 0, 0, 3, 1, 2), box(-6, 0, 0, 6, 3, 3), box(-7, 3, 0, 4, 1, 3), box(-10, 1, 0, 2, 2, 2), at=(0, 1, 0))
tuft('sprout', 2, box(3, 0, 0, 4, 2, 2), box(7, 1, 0, 6, 4, 3), box(8, 5, 0, 4, 1, 3), box(11, 3, 0, 2, 2, 2), at=(1, 3, 0))
for i, (y, w) in enumerate(((2, 18), (5, 13), (8, 8))):
    tuft('echo', i, box(0, 0, 0, w, 2, 4), at=(0, y - 1, 0))
tuft('moon_calf', 0, box(0, 0, 0, 10, 3, 4), box(-6.5, 1, 0, 5, 3, 4), box(6.5, 1, 0, 5, 3, 4), box(-9.5, 3, 0, 3, 3, 3), box(9.5, 3, 0, 3, 3, 3), box(-10, 6, 0, 2, 3, 2), box(10, 6, 0, 2, 3, 2), at=(0, -1, 0))
for i, k in ((1, -1), (2, 1)):
    tuft('moon_calf', i, box(k * 2, -2, 0, 5, 3, 3), box(k * 5, -4, 0, 3, 3, 3), at=(k * 9, -4, 1), sort='horn')
tuft('last_one', 0, box(0, -4, 0, 5, 6, 5), round_(1, 2, 30, 20, 3), round_(3, 2, 22, 14, 3), box(0, 5, 0, 8, 1, 8), at=(0, 1, 0), roll=13, sort='horn')
tuft('last_one', 0, box(-12, -1, -8, 3, 2, 2), box(-5, 0, -9.4, 3, 1, 1), box(3, 0, -9.4, 3, 1, 1), box(11, -1, -8, 3, 2, 2), box(-6, 5, 0, 4, 1, 4), box(5, 3, -7.4, 4, 2, 1), at=(0, 1, 0), roll=13)

# ---- Grown Dims (section 17.3): a body of its own below the head, in all five builds. The face and the bent wick stay the Stub's. ----

GROWN = 'leaper beacon cowl cask flicker geyser lighthouse corona'.split()
# By build: the torso's height, the bottom of the head, and how wide the chest is.
FRAMES = {'long2': (16, 14, 12, 12), 'long1': (14, 12, 14, 14), 'plain': (11, 9, 18, 17), 'round1': (13, 11, 21, 19), 'round2': (15, 13, 23, 20)}


# The belly of each: how wide, how high, and how far off the floor. The Beacon's is a pane of glass with bars, the Corona's a crescent.
BELLIES = {'leaper': {'long2': (6, 12, 0), 'long1': (6, 11, 0), 'plain': (10, 8, 0), 'round1': (13, 9, 0), 'round2': (14, 11, 0)},
           'beacon': {'long2': (8, 8, 2), 'long1': (8, 6, 2), 'plain': (12, 4, 2), 'round1': (12, 5, 2), 'round2': (12, 7, 2)},
           'cowl': {'long2': (6, 12, 0), 'long1': (6, 10, 0), 'plain': (10, 8, 0), 'round1': (14, 9, 0), 'round2': (16, 11, 0)},
           'cask': {'long2': (6, 12, 0), 'long1': (8, 11, 0), 'plain': (12, 8, 0), 'round1': (14, 10, 0), 'round2': (16, 12, 0)},
           'flicker': {'long2': (6, 12, 0), 'long1': (6, 11, 0), 'plain': (8, 8, 0), 'round1': (10, 10, 0), 'round2': (12, 12, 0)},
           'geyser': {'long2': (6, 7, 7), 'long1': (8, 7, 5), 'plain': (12, 5, 4), 'round1': (16, 6, 5), 'round2': (18, 7, 6)},
           'lighthouse': {'long2': (6, 10, 0), 'long1': (6, 8, 0), 'plain': (8, 6, 0), 'round1': (10, 7, 0), 'round2': (10, 9, 0)},
           'corona': {'long2': (10, 11, 1), 'long1': (10, 9, 1), 'plain': (12, 8, 0), 'round1': (14, 10, 0), 'round2': (16, 12, 0)}}


def grown(body, build):
    """What stands still of a grown body, and the pieces that move, each with the place it turns about and what it is made of."""
    high, neck, c, d = FRAMES[build]
    rows = lambda *r: [b for y, h, w in r if h > 0 for b in round_(y, h, w, d if w > 14 else min(d, w), 1 if w < 14 else 2)]
    limbs = []
    if body == 'leaper':
        chest, wide = min(c, 18), {'long2': 24, 'long1': 25, 'plain': 28, 'round1': 29, 'round2': 30}[build]
        h = min(8, neck - 2)
        still = [*round_(0, high, chest - 2, d - 2)]
        for k in (-1, 1):
            x = k * (wide / 2 - 5)
            still += [*round_(1, h - 2, 10, d, 2, x), *round_(0, 1, 11, d + 1, 1, x), *round_(h - 1, 2, 6, d - 4, 1, x - k)]
            still += [box(k * (wide / 2 - 3.5), 0, -d / 2 - 1, 7, 2, 4)]
        n = {'long2': 4, 'long1': 4, 'plain': 3, 'round1': 3, 'round2': 4}[build]
        # A spring, seen from the side: one rung to a turn, joined at one end and then the other.
        coil = [box(0, i * 4, 0, 6, 2, 6) for i in range(n)] + [box(2 if i % 2 else -2, i * 4 + 2, 0, 2, 2, 4) for i in range(n)]
        limbs.append(((13, h - 1, 2), 'torso', coil))
        limbs.append(((13, h - 1, 2), 'tuft', [*round_(n * 4, 4, 5, 5, 1)]))
    elif body == 'beacon':
        w = {'long2': 12, 'long1': 12, 'plain': 16, 'round1': 16, 'round2': 16}[build]
        still = [*round_(0, 2, 28 if w > 12 else 25, d + 1), *round_(2, 1, w + 5, d)] + rows((2, neck - 5, w), (neck - 1, high - neck + 1, 16)) + [*round_(neck - 4, 2, 31, d + 2), *round_(neck - 2, 2, 25, d), box(-14.5, neck - 6, 0, 2, 2, 4), box(14.5, neck - 6, 0, 2, 2, 4)]
    elif body == 'cowl':
        foot = {'long2': 25, 'long1': 27, 'plain': 30, 'round1': 31, 'round2': 31}[build]
        steps = max(3, (neck - 2) // 2)
        still = []
        for i in range(steps):
            y0, y1 = 3 + round((neck - 2) * i / steps), 3 + round((neck - 2) * (i + 1) / steps)
            f = i / (steps - 1)
            still += round_(y0, y1 - y0, round(foot - 1 + (17 - foot) * f ** 0.75), d)
        still += [box(0, 0, 1, foot - 14, 3, d - 4)]
        # Its hem hangs in points.
        for k in (-1, 1):
            still += [box(k * (foot / 2 - 2), 0, 0, 4, 3, d - 1), box(k * (foot / 2 - 1), 0, 0, 2, 1, d - 3), box(k * (foot / 2 - 6), 2, 0, 4, 1, d - 1)]
        limbs += [((k * 8.5, neck - 2, 0), 'torso', [box(k * 1.5, 0, 0, 5, 3, 9), box(k * 3, 3, 0, 4, 3, 7), box(k * 4.5, 6, 0, 2, 2, 5)]) for k in (-1, 1)]
    elif body == 'cask':
        w = min(c + 2, 22)
        third = max(2, (high - 4) // 3)
        still = rows((0, high, w - 4), (1, high - 3, w - 2), (2 + third // 2, high - 5, w)) + [*round_(2, 2, w + 1, d + 1), *round_(high - 4, 2, w + 1, d + 1)]
        x = w / 2
        limbs.append(((x, max(5, round(high * 0.45)), 0), 'torso', [box(2, 0, 0, 5, 3, 4), box(3.5 if w > 21 else 5, -4, 0, 3, 6, 3), box(3.5 if w > 21 else 5, -5, 0, 4 if w > 21 else 5, 2, 4), box(2.5, 3, 0, 1, 2, 2), box(2.5, 5, 0, 5, 2, 2)]))
    elif body == 'flicker':
        w, a = min(c + 1, 20), 5
        cut = [round(high * f) for f in (0, 0.36, 0.7, 1)]
        still = [*round_(0, high, 8, 8)]
        for i, k in enumerate((1, -1, 1)):
            y, h = cut[i], cut[i + 1] - cut[i] - (i < 2)
            limbs.append(((k * a, y, 0), 'torso', [*round_(0, h, w if i < 2 else w - 3, d - 2, 1), box(k * (w / 2 + 1 - (i == 2) * 1.5), h - 2, 0, 2, 2, d - 6)]))
    elif body == 'geyser':
        up, w = BELLIES[body][build][2], max(16, min(c, 21))
        still = [*round_(0, 1, 20, 14), *round_(up, high - up, w - 2, d), *round_(up + 1, max(1, neck - up - 2), w, d)]
        # It stands on its spring.
        rungs = [(1, 1, 9), (2, 1, 5), (3, 1, 9), (4, 1, 5), (5, 1, 9), (6, 1, 5)][:up - 1]
        limbs.append(((0, 0, 0), 'torso', [box((0 if v == 9 else 2 if y % 4 else -2), y, 0, v, h, 9) for y, h, v in rungs]))
        for k in (-1, 1):
            # Water from each shoulder, up and over.
            limbs.append(((k * (w / 2 - 1), neck - 3, 0), 'belly', [box(k * 1, 0, 0, 3, 5, 3), box(k * (17 - w / 2) / 2, 4, 0, 17 - w // 2, 2, 3), box(k * (16 - w / 2), 1, 0, 2, 4, 2), box(k * (16 - w / 2), -2, 0, 1, 2, 1)]))
    elif body == 'lighthouse':
        foot, top = {'long2': 20, 'long1': 21, 'plain': 23, 'round1': 25, 'round2': 26}[build], 12
        room = neck - 5
        n = max(2, room // 2)
        still = rows((0, 2, foot))
        for i in range(n):
            y0, y1 = 2 + round(room * i / n), 2 + round(room * (i + 1) / n)
            still += round_(y0, y1 - y0, round(foot - 3 + (top - foot + 3) * i / max(1, n - 1)), d - 2)
        still += [*round_(neck - 3, 2, 31, d + 2), *round_(neck - 1, high - neck + 1, 15, d - 2)]
        # The rail round the top.
        still += [box(k * 14.5, neck - 1, 0, 2, 6, 2) for k in (-1, 1)] + [box(k * 11, neck - 1, 0, 1, 4, 2) for k in (-1, 1)]
    else:
        w = min(c + 1, 20)
        still = rows((0, 1, w - 4), (1, 1, w - 2), (2, high - 5, w), (high - 3, 3, w - 3))
        long = 15.5 - w / 2
        for i in range(3):
            for k in (-1, 1):
                y = round((neck - 2) * i / 2)
                a, b_ = round(long * 0.45), round(long * 0.8)
                limbs.append(((k * (w / 2 - 1), y, 0), 'tuft', [box(k * (a / 2 + 0.5), 0, 0, a + 1, 3, 3), box(k * (b_ / 2 + 0.5), 1 if i else 0, 0, b_ + 1, 2 if i else 1, 2), box(k * (long / 2 + 1), 2 * (i > 0), 0, long, 1, 2)]))
    return still, limbs


def glass(name, body, build):
    """A grown Dim's belly."""
    w, h, up = BELLIES[body][build]
    z = -FRAMES[build][3] / 2 - (2.4 if body in ('leaper', 'cask', 'beacon') else 1.5)
    if body == 'beacon':
        put(name, 'belly', box(0, up, z, w, h, 1))
    elif w > 8:
        put(name, 'belly', box(0, up, z, w, h - 3, 1), box(0, up + h - 3, z, w - 2, 2, 1), box(0, up + h - 1, z, max(2, w - 6), 1, 1))
    else:
        put(name, 'belly', box(0, up, z, w, h - 2, 1), box(0, up + h - 2, z, w - 2, 1, 1), box(0, up + h - 1, z, w - 4, 1, 1))


LIMBS = {}
for body in GROWN:
    for build in FRAMES:
        still, limbs = grown(body, build)
        put(f'grown_{body}_{build}', 'torso', *still)
        glass(f'belly_{body}_{build}', body, build)
        for i, (at, sort, boxes) in enumerate(limbs):
            put(f'limb_{body}_{build}_{i}', sort, *boxes, at=at)
        LIMBS[body] = [sort for _, sort, _ in limbs]

# Its bent wick, dark now, and the three flames that stand on it.
put('horn_wick_0', 'horn', box(0, -1, 0, 4, 4, 4), box(1, 3, 0, 3, 2, 3))
put('flame_warm_0', 'tuft', box(0, 0, 0, 4, 1, 4), box(0, 1, 0, 6, 3, 5), box(0, 4, 0, 4, 2, 4), box(0, 6, 0, 2, 2, 2))
for i, k in ((0, -1), (1, 1)):
    put(f'flame_cold_{i}', 'tuft', box(0, 0, 0, 3, 2, 3), box(k * 1.5, 2, 0, 3, 2, 3), box(k * 3, 4, 0, 2, 2, 2), box(k * 4, 6, 0, 1, 2, 1))
put('flame_strange_0', 'tuft', box(0, -1, 0, 2, 2, 2))


# The lit tip of a wick, all that shows of a Dim in hiding.
tuft('tip', 0, box(0, 0, 0, 3, 2, 3), box(1, 2, 0, 2, 1, 2))


# ---- What a line hands on, and wild ones that come to race (sections 17.2 and 17.4). ----

# The tuft of one that has only just caught: a wick in three pieces, which stand straight and then bend.
for i, b in enumerate((box(0, -1, 0, 4, 5, 4), box(0, 4, 0, 4, 2, 4), box(0, 5, 0, 4, 3, 3))):
    put(f'glow_bend_{i}', 'tuft', b)
# Its elder's flame, a streak up the front of its tuft.
put('glow_streak_0', 'tuft', box(0.5, 0, -2.2, 1, 4, 1), box(1.5, 3, -2.2, 1, 3, 1), box(3.5, 5, -1.7, 1, 2, 1))

# The six callers' heads. The eyes are where everybody's are.
put('head_c_hopper', 'head', round_(-12, 9, 17, 16, 1), round_(-3, 2, 13, 13), round_(-1, 1, 8, 9))
for i, k in ((0, -1), (1, 1)):
    tuft('c_hopper', i, box(0, -1, 0, 2, 5, 2), box(k * 1, 4, 0, 2, 3, 2), box(k * 3, 6, 0, 4, 1, 2), at=(k * 4, 0, 0), sort='horn')
    tuft('c_hopper', i, *round_(5, 3, 3, 3, 1, k * 6), at=(k * 4, 0, 0))
put('head_c_bright', 'head', round_(-13, 3, 20, 14), round_(-11, 8, 24, 16), round_(-3, 2, 20, 14), round_(-1, 1, 12, 10))
tuft('c_bright', 0, box(0, -1, 2, 2, 5, 2), box(1, 4, 1, 3, 2, 2), box(3.5, 5, -1, 4, 2, 5), box(6, 5, -5, 2, 2, 5), sort='horn')
tuft('c_bright', 0, *round_(-2, 7, 7, 6, 1, 6, -8))
put('head_c_shy', 'head', round_(-12, 9, 16, 15, 1), round_(-3, 2, 12, 12))
put('head_c_sponge', 'head', box(0, -13, 0, 25, 14, 16), box(-9, 1, 0, 5, 1, 12), box(3, 1, 0, 9, 1, 10))
for i, k in ((0, -1), (1, 1)):
    put('head_c_pair_' + 'ab'[i], 'head', round_(-12, 9, 18, 16), round_(-3, 2, 14, 14))
    tuft('c_pair_' + 'ab'[i], 0, box(0, -2, 0, 7, 5, 6), box(k * 1, 3, 0, 5, 4, 5), box(k * 3, 7, 0, 4, 2, 4), at=(-k * 5, -1, 0), sort='horn')
    tuft('c_pair_' + 'ab'[i], 0, box(k * 4, 8, 0, 4, 3, 4), box(k * 1, 1, -3.2, 2, 4, 1), at=(-k * 5, -1, 0))
put('head_c_unlit', 'head', round_(-13, 11, 20, 16), round_(-3, 2, 18, 14), round_(-1, 1, 12, 10))
for i, (x, h, r) in enumerate(((-6, 6, -16), (0, 9, 4), (6, 5, 20))):
    tuft('c_unlit', i, box(0, -2, 0, 3, h, 3), box(1, h - 2, 0, 2, 2, 2), at=(x, 0, 0), roll=r, sort='horn')
    tuft('c_unlit', i, box(1.5, h - 1, 0, 1, 1, 2), at=(x, 0, 0), roll=r)

owns = {}


def own(name, colour, *boxes, at=(0, 0, 0)):
    owns[name] = colour
    put(name, 'own', *boxes, at=at)


def corners(s):
    return s.face in ('front', 'back') and s.x in (0, s.w - 1) and s.y in (0, s.h - 1)


own('eye', lambda s: None if corners(s) else (238, 214, 176) if s.y == s.h - 1 or s.face not in ('front', 'back') else CREAM, box(0, -3, 0, 4, 6, 1))
own('pupil', lambda s: CREAM if s.face == 'front' and (s.x, s.y) == (0, 0) else (78, 52, 112) if s.face == 'front' and s.y == s.h - 1 else (24, 15, 34), box(0, -2, 0, 2, 4, 1))
own('mouth', lambda s: None if corners(s) else (34, 20, 40), box(0, -1, 0, 4, 3, 1))
own('tongue', lambda s: (206, 74, 108) if s.x in (1, 2) and s.y < 4 and s.face == 'front' else (246, 124, 146), box(0, -6, 0, 4, 6, 1))
own('bubble', lambda s: None if corners(s) or 0 < s.x < 4 and 0 < s.y < 4 and (s.x, s.y) != (1, 1) else (190, 246, 255), box(0, -2.5, 0, 5, 5, 1))
own('smoke', lambda s: None if corners(s) or 1 < s.x < 7 and 1 < s.y < 5 else (255, 255, 255) if (s.x + s.y) % 5 else (205, 205, 205), box(0, -3.5, 0, 9, 7, 1))
own('mote', lambda s: (255, 255, 255), box(0, -1, 0, 2, 2, 2))
# Shut in delight.
own('happy', lambda s: CREAM if s.y == 0 and 0 < s.x < 5 or s.y == 1 and s.x in (0, 1, 4, 5) or s.y == 2 and s.x in (0, 5) else None, box(0, -1.5, 0, 6, 3, 1))
# A page with a Dim drawn on it, two sliders and a line of writing, held up for whoever has never opened the real one.
PAGE = ('pppppppppppp', 'p....pp....p', 'p.p.pppp.p.p', 'pppppppppppp', 'pppaaaaaappp', 'ppaKaaaaKapp', 'ppaaabbaaapp', 'ppaabbbbaapp', 'pppppppppppp', 'pkkkkkkOkkkp', 'pppppppppppp', 'pkkOkkkkkkkp', 'pppppppppppp', 'pkkkkkkkkppp')
own('page', lambda s: {'p': (244, 232, 204), '.': (244, 232, 204), 'a': (108, 92, 126), 'K': (255, 255, 255), 'b': (255, 160, 40), 'k': (150, 128, 116), 'O': (214, 84, 60)}[PAGE[s.y][s.x]] if s.face == 'front' else (206, 190, 158), box(0, -7, 0, 12, 14, 1))
# A guest's ribbon: a band round the neck and a bow to one side.
own('ribbon', lambda s: (255, 246, 236) if (s.x + s.y) % 5 == 0 and s.face == 'front' else (232, 74, 104) if s.y < s.h - 1 else (178, 42, 76), *round_(0, 2, 18, 17, 2), box(5.5, 0, -9, 2, 2, 2), box(3, 0, -9, 3, 3, 1), box(8, 0, -9, 3, 3, 1), box(4, -3, -9, 2, 3, 1), box(7, -4, -9, 2, 4, 1))
sorts['paw'] = 'paw'
# From the shoulder down, so a paw at rest hangs and a raised one is turned up.
put('paw', 'paw', box(0, -6, -1, 4, 6, 3), box(0, -7, -1, 2, 1, 3))

# One gold ring on the wick for each life before; melted wax down the brow of one that has passed its flame on; and the candle it lights.
own('wick_ring', lambda s: (255, 224, 130) if s.y == 0 or s.face == 'top' else (196, 138, 58), box(0, 0, 0, 6, 1, 6))
own('wax', lambda s: (255, 250, 232) if s.y == 0 or s.face == 'top' else (206, 190, 176) if s.y == s.h - 1 else (238, 226, 206), *round_(-1, 2, 12, 12, 2), box(-7, -3, 0, 3, 4, 13), box(7, -4, 0, 3, 5, 12), box(-8.5, -8, -2, 2, 6, 6), box(8.5, -10, -1, 2, 7, 5), box(-5, -4, -7.5, 2, 4, 2), box(-1, -2, -8, 3, 2, 2), box(5.5, -3, -7.5, 2, 3, 2))
own('candle', lambda s: (255, 248, 226) if s.y < 2 or s.face == 'top' else (240, 224, 196) if s.face == 'front' else (206, 186, 164), box(0, 0, 0, 7, 12, 7), box(-3.5, 6, -1, 1, 5, 3), box(2, 0, -4, 2, 8, 1))
own('candle_wick', lambda s: (70, 52, 58), box(0, 12, 0, 1, 3, 1))
# A pot upside down, to hide under.
own('pot', lambda s: None if s.face == 'bottom' else (214, 128, 86) if s.y == 0 else (120, 58, 46) if s.y == s.h - 1 else (188, 98, 66) if (s.x * 5 + s.y * 3) % 13 else (164, 82, 58), box(0, -5, 0, 24, 4, 20), box(0, -1, 0, 20, 5, 17), box(0, 4, 0, 16, 3, 14))
# Everybody who comes from outside wears a scarf in the colour of their pennant.
put('scarf', 'tuft', *round_(0, 3, 19, 18, 2), box(5, -1, -9.5, 5, 4, 2))
put('scarf_tail', 'tuft', box(-2, -1, 0, 5, 3, 2), box(-6, -2, 0, 5, 3, 1), box(-10, -2, 0, 4, 3, 1))
# The Hopper's back legs, folded, its knees over its shoulders.
put('hind', 'torso', box(0, 0, 0, 5, 4, 7), box(1, 3, 0, 5, 9, 6), box(2, 11, 0, 4, 4, 5), box(4.5, 2, -2, 2, 11, 3), box(3, 0, -4, 6, 2, 5))
# The Sponge's drips.
own('drop', lambda s: (226, 250, 255) if s.y == 0 else (120, 206, 240), box(0, -3, 0, 2, 3, 2), box(0, 0, 0, 1, 1, 1))
# The one long sleeper (section 9), lying along the window with its head at the viewer's left: a chest, as many slices of flank as it
# needs (its breath runs along them), a rump with a tail brought round in front, a big sleeping head, and the lights in its flank.
TALL = 23


def flank(cut):
    """cut: how far each slice of it is moved along, so that no two beside each other have the same flecks."""
    def at(s):
        x, up, z = math.floor(s.X) + cut, -s.Y, s.Z
        if s.face == 'bottom':
            return pick(SKIN, 0.4)
        fleck = (x * 7 + (math.floor(up) // 2) * 13 + math.floor(up) // 6) % 19 == 0
        if s.face == 'top':
            return pick(SKIN, 5.4 + (0.7 if fleck else 0) + (0.9 if up < TALL else 0))
        t = 2.5 + 1.6 * up / TALL + (0.8 if fleck else 0) + (1.7 if s.y == 0 and up > 17 else 0) - (0.7 if up < 2 else 0)
        # Folds, where it lies on itself.
        if (x - math.floor(up) // 5) % 32 == 0 and up < 15:
            t -= 0.9
        return pick(SKIN, t if s.face in ('front', 'back') else t + 0.4)
    return at


def lying(name, mat, *boxes, at=(0, 0, 0)):
    owns[name] = mat
    put(name, 'own', *boxes, at=at)


def tube(x, w, less=0):
    """A length of body, rounded over its back."""
    return [box(x, 0, 0, w, 1, 20 - less), box(x, 1, 0, w, 18 - less, 22 - less), box(x, 19 - less, 0, w, 2, 18 - less), box(x, 21 - less, 0, w, 2, 12 - less)]


for i in range(4):
    lying(f'sleeper_flank_{i}', flank(i * 8), *tube(4, 8))
lying('sleeper_chest', flank(3), *tube(-3, 6, 1), *tube(-8, 4, 5))
lying('sleeper_rump', flank(5), *tube(4, 8, 1), *tube(10, 4, 4), box(13.5, 2, 0, 3, 11, 13))
lying('sleeper_tail', lambda s: pick(SKIN, 6.4 if s.y == 0 and s.face != 'bottom' or s.face == 'top' else 4.2 if s.face == 'front' else 3), box(15, 0, -6, 5, 6, 12), box(9, 0, -13, 13, 5, 4), box(0, 0, -13, 6, 4, 3), box(-4.5, 0, -13, 3, 3, 3))


def sleepy(s):
    up, x = -s.Y, abs(s.X + 0.5)
    if s.face == 'top':
        return pick(SKIN, 6)
    if s.face == 'bottom':
        return pick(SKIN, 0.6)
    t = 6.6 if s.y == 0 and up > 12 else 4.6 - 0.09 * up
    if (math.floor(s.X) * 7 + (math.floor(up) // 2) * 13) % 19 == 0:
        t += 0.8
    if up < 2:
        t -= 1
    return pick(SKIN, t)


lying('sleeper_head', sleepy, round_(0, 2, 26, 12), round_(2, 11, 30, 14, 2), round_(13, 3, 26, 13, 2), round_(16, 2, 20, 11, 2))
lying('sleeper_paw', lambda s: pick(SKIN, 7 if s.face == 'top' or s.y == 0 else 5.4 if s.face == 'front' and s.x not in (2, 5) else 3.6), box(0, 0, 0, 8, 4, 7))
lying('sleeper_light', lambda s: None if s.face != 'front' or min(s.x, s.w - 1 - s.x) + min(s.y, s.h - 1 - s.y) < 2 else (190,) * 3 if min(s.x, s.w - 1 - s.x) + min(s.y, s.h - 1 - s.y) < 3 or s.x in (0, s.w - 1) or s.y in (0, s.h - 1) else (250,) * 3, box(0, -3.5, 0, 9, 7, 1))


# ---- The other skins, on the same boxes. ----

def skins():
    size = g.size
    out = [Image.new('RGBA', size) for _ in range(9)]
    spill = Image.new('RGBA', size)
    half = [Image.new('RGBA', size) for _ in range(2)]
    s = Spot()
    r = random.Random(5)
    for name, part in g.parts.items():
        sort = sorts[name]
        if sort in ('own',):
            continue
        # Nobody comes home grown, nor races as an outline.
        raised = name.startswith(('grown', 'limb', 'hind', 'scarf', 'flame')) or '_c_' in name or sort == 'belly' and name.count('_') == 2
        # Where this stands on a plain Dim, for how far the colour has come.
        lift = 21 if name.startswith(('head', 'glow', 'horn')) else 10 if name == 'paw' else 0
        for b in part['boxes']:
            (bx, by, bz), (w, h, d) = b['at'], b['size']
            for face in FACES:
                x0, y0, fw, fh = g.side(b, face)
                s.face, s.w, s.h = face, fw, fh
                for y in range(fh):
                    for x in range(fw):
                        s.x, s.y = x, y
                        s.X, s.Y, s.Z = {'right': (bx, by + y, bz + d - 1 - x), 'front': (bx + x, by + y, bz), 'left': (bx + w, by + y, bz + x), 'back': (bx + w - 1 - x, by + y, bz + d),
                                         'top': (bx + x, by, bz + d - 1 - y), 'bottom': (bx + x, by + h, bz + d - 1 - y)}[face]
                        ink = b['mat'](s)
                        if ink is None:
                            continue
                        X, up = s.X + 0.5, -s.Y + lift
                        # A body half in the light: strongest on the one side, and gone just past the middle.
                        for k, im in enumerate(half):
                            way = X if k else -X
                            if name.startswith(('head', 'horn', 'torso')) and face != ('left' if k == 0 else 'right') and face != 'back' and way > -3:
                                a = min(1, (way + 3) / 12)
                                im.putpixel((x0 + x, y0 + y), (*ink[:3], round(255 * a * a * (3 - 2 * a))))
                        edge = face in ('front', 'back') and deep(name, s) == 1
                        # Dashed round the body, whole round the head and the ring of the belly.
                        if sort == 'torso' and (math.floor(s.X) + 2 * math.floor(s.Y)) % 7 > 4: edge = False
                        if sort == 'paw': edge = face == 'front' and (s.x in (0, s.w - 1) or s.y == s.h - 1)
                        # The belly's ring goes all the way round an empty pocket, or it reads as a frown.
                        if sort == 'belly' and face == 'front' and s.Y >= -1: edge = True
                        c = CHALK if edge else POCKET if sort == 'belly' else INK
                        far = math.hypot(X * 0.9, up - 5) + r.uniform(-0.8, 0.8) + (6 if face in ('left', 'right') else 12 if face == 'back' else 0)
                        for k in range(0 if raised else 9):
                            reach = -1 if k == 0 else 4 + k * 3
                            if sort in ('belly', 'tuft') and k: continue
                            if far > reach:
                                # A bright rim runs ahead of the colour.
                                out[k].putpixel((x0 + x, y0 + y), (*(CHALK if k and far < reach + 1.4 else c), 255))
                        if sort in ('torso', 'head', 'paw') and face == 'front':
                            bw, bh, _ = BELLY.get(name[6:], (12, 8, 18))
                            low = 0
                            if name.startswith('grown'):
                                bw, bh, low = BELLIES[name.split('_')[1]][name.split('_')[2]]
                            near = math.hypot(max(0, abs(X) - bw / 2), max(0, up - bh - low, low - up))
                            a = max(0, 118 - 24 * near) if sort != 'head' else max(0, 60 - 15 * max(0, up - 9))
                            if a > 0: spill.putpixel((x0 + x, y0 + y), (255, 255, 255, round(a)))
    for k, im in enumerate(out): im.save(ART / f'garden/dim/outline_{k}.png')
    spill.save(ART / 'garden/dim/spill.png')
    for k, im in enumerate(half): im.save(ART / f'garden/dim/half_{k}.png')


class Made:
    """The usual files, less the ones a Dim has no use for."""
    @staticmethod
    def write(name):
        g.write(name)
        (ART / 'garden/dim/body_glow.png').unlink(missing_ok=True)
        (JAVA / 'DimBodyAnimations.java').unlink(missing_ok=True)
        skins()


MADE = [Made]
