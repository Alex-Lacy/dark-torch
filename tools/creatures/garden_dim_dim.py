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
CREAM, CHALK, INK, POCKET = (255, 246, 220), (255, 226, 178), (17, 12, 22), (52, 38, 50)
KINDS = 'stub fork fan vee hoop stair plume spire crown fin cap grin croak tear coal twin drift'.split()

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
    if sort == 'torso':     # The head goes on from here, so there is no edge between them.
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
        if fleck and d > 2:
            t += 0.9
        return pick(SKIN, t)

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
put('head_stub', 'head', round_(-12, 10, 18, 16), round_(-2, 1, 16, 14), round_(-1, 1, 12, 10))
put('head_fork', 'head', round_(-12, 6, 20, 16), round_(-6, 4, 18, 16), round_(-2, 2, 14, 12), round_(0, 2, 10, 8), round_(2, 2, 6, 6, 1))
put('head_fan', 'head', round_(-12, 2, 20, 14), round_(-10, 2, 26, 16), round_(-8, 5, 30, 16), round_(-3, 2, 26, 14), round_(-1, 1, 18, 10))
put('head_vee', 'head', round_(-12, 9, 16, 16, 1), round_(-3, 2, 14, 14), round_(-1, 1, 8, 10))
put('head_hoop', 'head', round_(-12, 12, 20, 16, 1))
put('head_stair', 'head', box(-6.5, -12, 0, 7, 9, 14), box(0, -12, 0, 6, 13, 16), box(6.5, -12, 0, 7, 17, 14), box(0, -12, 0, 18, 9, 16))
put('head_plume', 'head', round_(-12, 7, 22, 16), round_(-5, 3, 20, 16), round_(-2, 1, 14, 12))
put('head_spire', 'head', round_(-12, 9, 14, 16, 1), round_(-3, 3, 10, 12, 1), round_(0, 2, 6, 8, 1))
put('head_crown', 'head', round_(-12, 11, 20, 16), round_(-1, 1, 18, 14))
put('head_fin', 'head', round_(-12, 2, 16, 14), round_(-10, 7, 18, 16), round_(-3, 2, 16, 14), round_(-1, 1, 10, 10))
put('head_cap', 'head', round_(-12, 10, 14, 16, 1))
put('head_grin', 'head', round_(-13, 1, 20, 14), round_(-12, 9, 24, 16), round_(-3, 2, 20, 14), round_(-1, 1, 12, 10))
put('head_croak', 'head', round_(-12, 2, 22, 14), round_(-10, 7, 26, 16), box(-7, -3, -2, 8, 7, 12), box(7, -3, -2, 8, 7, 12))
put('head_tear', 'head', round_(-12, 3, 14, 14), round_(-9, 4, 18, 16), round_(-5, 3, 14, 16, 1), round_(-2, 2, 10, 12, 1), round_(0, 2, 6, 6, 1))
put('head_coal', 'head', round_(-12, 9, 22, 16, 1), box(-4, -3, 0, 12, 3, 14), box(5, -3, 1, 8, 2, 12))
put('head_twin', 'head', round_(-12, 10, 22, 16), round_(-2, 1, 18, 14))
put('head_drift', 'head', round_(-12, 9, 18, 16), round_(-3, 2, 16, 14))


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
tuft('spire', 0, box(0, -1, 0, 4, 3, 4), box(0, 2, 0, 3, 4, 3), box(0, 6, 0, 2, 3, 2))
for i, (x, z, w, h, r) in enumerate(((-8, -1, 3, 7, -30), (-4.5, 1, 4, 9, -12), (0, -1, 5, 11, 0), (5, 1, 4, 8, 14), (8.5, -1, 3, 7, 32))):
    tuft('crown', i, box(0, -2, 0, w, 3, 4), box(0, 1, 0, w + 1, h - 5, 4), box(0, h - 4, 0, w - 1, 2, 3), box(0, h - 2, 0, w - 2, 2, 2), at=(x, 0, z), roll=r)
for i, k in ((0, -1), (1, 1)):
    tuft('fin', i, box(k * 1, -4, 0, 2, 8, 2), box(k * 3, -5, 0, 2, 11, 2), box(k * 5, -3, 0, 2, 10, 2), box(k * 7, 1, 0, 2, 7, 2), at=(k * 8, -7, 1))
tuft('fin', 2, box(0, -1, 0, 3, 3, 9), box(0, 2, 1, 2, 1, 5))
put('horn_cap_0', 'horn', round_(0, 2, 26, 22), round_(2, 3, 28, 24, 3), round_(5, 2, 22, 20, 3), round_(7, 1, 14, 14, 3), at=(0, -3, 0))
put('glow_cap_0', 'tuft', box(-8, 2, -12, 5, 3, 1), box(1, 3, -12, 4, 2, 1), box(9, 2, -11, 3, 2, 2), box(4, 7, 0, 6, 2, 6), box(-6, 6, -4, 5, 2, 5), box(0, -1, -10.5, 20, 1, 1), at=(0, -3, 0))
tuft('grin', 0, box(0, -1, 0, 4, 3, 4), box(1, 2, 0, 3, 3, 3), box(3, 4, 0, 3, 2, 2))
for i, k in ((1, -1), (2, 1)):
    tuft('grin', i, box(k * 1.5, 0, 0, 3, 2, 1), box(k * 4.5, 1, 0, 3, 2, 1), box(k * 7, 2, 0, 2, 2, 1), at=(0, -13, -8))
for i, k in ((0, -1), (1, 1)):
    tuft('croak', i, round_(0, 2, 6, 6, 1), at=(k * 7, 4, -1))
tuft('tear', 0, box(0, -1, 0, 3, 4, 3), box(2, 2, 0, 5, 2, 3), box(5, 0, 0, 3, 3, 3), at=(0, 2, 0))
tuft('tear', 1, box(0, -2, 0, 1, 1, 1), box(0, -5, 0, 3, 3, 3), at=(5, 2, 0))
cracks = {0: ((-9, -4, 1, 2), (-8, -6, 1, 3), (-9, -8, 1, 2), (-8, -11, 1, 3), (-10, -7, 1, 1)), 1: ((0, -4, 1, 3), (1, -6, 1, 2), (0, -8, 1, 2), (1, -1, 2, 1), (-1, -10, 2, 1)),
          2: ((9, -5, 1, 2), (8, -8, 1, 3), (9, -11, 1, 3), (10, -8, 1, 1), (7, -6, 1, 1))}
for i, cs in cracks.items():
    tuft('coal', i, *(box(x, y, -7.6 if y > -3 else -8.1, w, h, 1) for x, y, w, h in cs))
tuft('coal', 3, box(-4, -1, 0, 4, 3, 4), box(-5, 2, 0, 2, 2, 2), box(5, -2, 1, 3, 3, 3), box(0, -1, 0, 3, 2, 3))
for i, k in ((0, -1), (1, 1)):
    tuft('twin', i, box(0, -1, 0, 4, 4, 4), box(k, 3, 0, 4, 2, 4), box(k * 3, 4, 0, 4, 3, 3), at=(k * 4.5, -1, 0))
tuft('drift', 0, round_(-2, 3, 14, 12), round_(1, 2, 10, 8), round_(3, 2, 6, 6, 1))
for i, (x, y) in enumerate(((-9, 3), (9, 5), (3, 8))):
    tuft('drift', i + 1, box(0, -1, 0, 3, 1, 1), box(0, -2, 0, 1, 3, 1), at=(x, y, -2))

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
sorts['paw'] = 'paw'
# From the shoulder down, so a paw at rest hangs and a raised one is turned up.
put('paw', 'paw', box(0, -6, -1, 4, 6, 3), box(0, -7, -1, 2, 1, 3))


# ---- The other skins, on the same boxes. ----

def skins():
    size = g.size
    out = [Image.new('RGBA', size) for _ in range(9)]
    spill = Image.new('RGBA', size)
    s = Spot()
    r = random.Random(5)
    for name, part in g.parts.items():
        sort = sorts[name]
        if sort in ('own',):
            continue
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
                        edge = face in ('front', 'back') and deep(name, s) == 1
                        # Dashed round the body, whole round the head and the ring of the belly.
                        if sort == 'torso' and (math.floor(s.X) + 2 * math.floor(s.Y)) % 7 > 4: edge = False
                        if sort == 'paw': edge = face == 'front' and (s.x in (0, s.w - 1) or s.y == s.h - 1)
                        # The belly's ring goes all the way round an empty pocket, or it reads as a frown.
                        if sort == 'belly' and face == 'front' and s.Y >= -1: edge = True
                        c = CHALK if edge else POCKET if sort == 'belly' else INK
                        far = math.hypot(X * 0.9, up - 5) + r.uniform(-0.8, 0.8) + (6 if face in ('left', 'right') else 12 if face == 'back' else 0)
                        for k in range(9):
                            reach = -1 if k == 0 else 4 + k * 3
                            if sort in ('belly', 'tuft') and k: continue
                            if far > reach:
                                # A bright rim runs ahead of the colour.
                                out[k].putpixel((x0 + x, y0 + y), (*(CHALK if k and far < reach + 1.4 else c), 255))
                        if sort in ('torso', 'head', 'paw') and face == 'front':
                            bw, bh, _ = BELLY.get(name[6:], (12, 8, 18))
                            near = math.hypot(max(0, abs(X) - bw / 2), max(0, up - bh))
                            a = max(0, 118 - 24 * near) if sort != 'head' else max(0, 60 - 15 * max(0, up - 9))
                            if a > 0: spill.putpixel((x0 + x, y0 + y), (255, 255, 255, round(a)))
    for k, im in enumerate(out): im.save(ART / f'garden/dim/outline_{k}.png')
    spill.save(ART / 'garden/dim/spill.png')


class Made:
    """The usual files, less the ones a Dim has no use for."""
    @staticmethod
    def write(name):
        g.write(name)
        (ART / 'garden/dim/body_glow.png').unlink(missing_ok=True)
        (JAVA / 'DimBodyAnimations.java').unlink(missing_ok=True)
        skins()


MADE = [Made]
