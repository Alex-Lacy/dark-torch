"""
Draws the Sister of Mercy's texture and its glow map from nothing but the numbers below.
Run from the repository's root: python3 tools/draw_sister_of_mercy.py

Every box of SisterOfMercyModel.createBodyLayer() is listed in BOXES with the same texture offset and size.
If a box changes there, change it here too. The script stops if two boxes would share pixels by accident.
"""
import os
from PIL import Image

W, H = 128, 64
OUT = 'src/main/resources/assets/darktorch/textures/entity/chesed/'

# name: (u, v, width, height, depth), as texOffs(u, v).addBox(.., width, height, depth)
BOXES = {
    'head': (0, 0, 8, 10, 8), 'veil': (32, 0, 9, 7, 9), 'nose': (56, 28, 2, 3, 2),
    'torso': (68, 0, 8, 12, 6), 'collar': (36, 18, 8, 4, 6), 'fall': (64, 18, 10, 12, 1),
    'skirt_top': (96, 0, 9, 6, 7), 'skirt_hem': (0, 18, 10, 6, 8),
    'arm': (86, 18, 4, 6, 4), 'forearm': (102, 18, 4, 6, 4), 'sag': (36, 28, 4, 4, 2), 'hand': (48, 28, 2, 2, 2),
    'handle': (84, 34, 1, 4, 1), 'handle_top': (76, 34, 3, 1, 1), 'handle_foot': (88, 34, 1, 1, 1),
    'lip': (36, 34, 3, 1, 3), 'spout': (92, 34, 2, 1, 1), 'neck': (60, 34, 2, 2, 2), 'shoulder': (48, 34, 3, 1, 3),
    'belly': (0, 34, 5, 3, 5), 'stem': (68, 34, 2, 1, 2), 'foot': (20, 34, 4, 1, 4),
    'drop': (98, 34, 2, 2, 2), 'drop_tip': (106, 34, 1, 1, 1), 'bead': (110, 34, 1, 1, 1),
}

# Colours, dark to light. No violet: that belongs to the abyssal things.
ROBE = [(52, 64, 80), (68, 82, 100), (86, 102, 121), (105, 122, 142), (125, 143, 162), (148, 166, 184)]
SHEEN = (176, 202, 222)                 # water running off the cloth
SCAPULAR = [(44, 55, 70), (57, 70, 87), (71, 85, 104), (86, 102, 122)]
WHITE = [(150, 170, 194), (184, 200, 218), (212, 223, 234), (232, 239, 245), (250, 252, 255)]
STRIPE = [(40, 72, 132), (54, 94, 162)]
SKIN = [(158, 132, 128), (190, 165, 157), (215, 195, 185), (232, 216, 206)]
LIPS = (166, 110, 112)
TEAR = (176, 212, 236)
BRONZE = [(82, 50, 28), (120, 76, 38), (162, 108, 52), (200, 148, 74), (232, 192, 110), (250, 229, 160)]
VERDIGRIS = (88, 146, 128)
OIL = [(226, 170, 52), (255, 226, 120)]
ROPE = [(146, 138, 110), (198, 190, 160)]
WATER = [(66, 124, 194), (104, 176, 232), (164, 218, 248), (236, 250, 255)]

img = Image.new('RGBA', (W, H), (0, 0, 0, 0))
glow = Image.new('RGBA', (W, H), (0, 0, 0, 0))


def put(x, y, c, lit=False):
    img.putpixel((x, y), tuple(c) + (255,))
    if lit:
        glow.putpixel((x, y), tuple(c) + (255,))


def noise(x, y, seed=0):
    """The same number between 0 and 1 for the same pixel, every run."""
    n = (x * 374761393 + y * 668265263 + seed * 974634221) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65536.0


def face(name, side):
    """(x, y, width, height) of one face. 'right' is the mob's own right (-x), 'front' is -z.

    As seen from outside, every side face reads left to right as painted. On 'top' and 'bottom' the first row is the back.
    """
    u, v, w, h, d = BOXES[name]
    return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h),
            'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[side]


def wrap(name):
    """The four side faces as one strip that runs right, front, left, back around the box."""
    u, v, w, h, d = BOXES[name]
    return (u, v + d, 2 * d + 2 * w, h)


def pick(ramp, level):
    return ramp[max(0, min(len(ramp) - 1, int(round(level))))]


def paint(rect, colour):
    """colour is a fixed colour, or a function of (column, row, x, y) within the rectangle."""
    x0, y0, w, h = rect
    for j in range(h):
        for i in range(w):
            put(x0 + i, y0 + j, colour(i, j, x0 + i, y0 + j) if callable(colour) else colour)


def cloth(ramp, level, seed, streak=0.7, grain=0.5, by_row=None):
    """Cloth that hangs: each column keeps its own shade so folds run downwards. by_row adds to the level per row."""
    def f(i, j, x, y):
        l = level + (noise(x, 0, seed) - 0.5) * 2 * streak + (noise(x, y, seed + 1) - 0.5) * 2 * grain
        return pick(ramp, l + (by_row(j) if by_row else 0))
    return f


def sheen(rect, seed, chance=0.06, length=3):
    """Short bright runs of water down a wet face."""
    x0, y0, w, h = rect
    for i in range(w):
        for j in range(h - length):
            if noise(x0 + i, y0 + j, seed) < chance:
                for k in range(length):
                    put(x0 + i, y0 + j + k, SHEEN if k else ROBE[5])


def metal(name, lift=0.0):
    """Bronze, lit from her right and above. Every face of the box."""
    for side in ('right', 'front', 'left', 'back', 'top', 'bottom'):
        x0, y0, w, h = face(name, side)
        base = {'top': 3.8, 'bottom': 1.0, 'right': 3.4, 'front': 3.1, 'left': 2.8, 'back': 2.6}[side] + lift
        for j in range(h):
            for i in range(w):
                l = base
                if side in ('front', 'back') and w > 1:
                    l += 1.2 - 2.6 * i / (w - 1) + (1.0 if i == (w - 1) // 3 else 0)
                if side in ('right', 'left', 'front', 'back') and h > 1:
                    l += 0.5 - 1.2 * j / (h - 1)
                put(x0 + i, y0 + j, pick(BRONZE, l + (noise(x0 + i, y0 + j, 40) - 0.5) * 0.6))


# ---------- robes: soaked blue-grey, darkest where the water gathers ----------

def robe(name, level, seed, by_row=None):
    paint(wrap(name), cloth(ROBE, level, seed, by_row=by_row))
    paint(face(name, 'top'), cloth(ROBE, level + 0.6, seed, streak=0.2, grain=0.4))
    paint(face(name, 'bottom'), ROBE[0])


robe('torso', 3.2, 1)
robe('skirt_top', 2.9, 2, by_row=lambda j: -0.12 * j)
# The hem has drawn water up from the ground: an uneven dark tide line, and the last row darkest.
x0, y0, w, h = wrap('skirt_hem')
robe('skirt_hem', 2.3, 3)
for i in range(w):
    tide = 1 + int(noise(x0 + i, 7, 5) * 3)
    for j in range(h):
        if j >= h - tide:
            put(x0 + i, y0 + j, pick(ROBE, 0.9 - (j == h - 1) + (noise(x0 + i, y0 + j, 6) - 0.5)))
for part in ('torso', 'skirt_top', 'skirt_hem'):
    sheen(wrap(part), 9)

# The scapular: a darker panel down the front and the back, a little wider at each step of the robe.
for part, first, last in (('torso', 2, 5), ('skirt_top', 2, 6), ('skirt_hem', 2, 7)):
    for side in ('front', 'back'):
        x0, y0, w, h = face(part, side)
        for j in range(h):
            for i in range(first, last + 1):
                edge = i in (first, last)
                l = 1.6 + (noise(x0 + i, 0, 11) - 0.5) * 0.8 + (noise(x0 + i, y0 + j, 12) - 0.5) * 0.8 + (1.0 if edge else 0)
                if part == 'skirt_hem' and j >= h - 2:
                    l -= 1.2
                put(x0 + i, y0 + j, pick(SCAPULAR, l))
        if side == 'front':
            for j in range(0, h - 1):          # one run of water down the panel
                if noise(x0 + first + 1, y0 + j, 13) < 0.3:
                    put(x0 + first + 1, y0 + j, ROBE[4])

# A rope cincture at the waist, knotted at her left hip with two tails.
x0, y0, w, h = wrap('torso')
for i in range(w):
    put(x0 + i, y0 + h - 1, ROPE[1] if noise(x0 + i, 3, 14) > 0.35 else ROPE[0])
x0, y0, w, h = face('skirt_top', 'front')
for j in range(4):
    put(x0 + 7, y0 + j, ROPE[1] if j % 2 == 0 else ROPE[0])
for j in range(3):
    put(x0 + 8, y0 + j, ROPE[0] if j % 2 == 0 else ROPE[1])
put(x0 + 7, y0 + 4, BRONZE[4])                 # a small bronze weight on the longer tail

# ---------- veil and wimple: white linen, greyer where it is wet ----------

def linen(level, seed, by_row=None, streak=0.45, grain=0.35):
    return cloth(WHITE, level, seed, streak=streak, grain=grain, by_row=by_row)


def stripe_row(rect, row, seed):
    x0, y0, w, h = rect
    for i in range(w):
        put(x0 + i, y0 + row, STRIPE[1] if noise(x0 + i, row, seed) > 0.3 else STRIPE[0])


# The wimple wraps the whole head. Under the veil it sits in shadow.
paint(wrap('head'), linen(3.0, 20, by_row=lambda j: -0.6 if j >= 6 else 0))
paint(face('head', 'top'), WHITE[3])
paint(face('head', 'bottom'), linen(1.2, 21))
# What the veil leaves showing: cheeks, a closed mouth, and tears that run from under the cloth.
x0, y0, w, h = face('head', 'front')
for j in range(6, 10):
    for i in range(1, 7):
        l = 2.2 - (1.2 if j == 6 else 0) - (0.5 if i in (1, 6) else 0) - (0.6 if j == 9 else 0) + (noise(x0 + i, y0 + j, 22) - 0.5) * 0.5
        put(x0 + i, y0 + j, pick(SKIN, l))
put(x0 + 3, y0 + 9, LIPS)
put(x0 + 4, y0 + 9, LIPS)
put(x0 + 5, y0 + 8, TEAR)                       # one tear, low on her left cheek, so the pair can't be taken for eyes

# The veil: brighter on the crown, one blue stripe above its edge, the edge itself heavy with water.
paint(wrap('veil'), linen(4.1, 23, by_row=lambda j: (0.4 if j == 0 else 0) - (1.6 if j == 6 else 0) - (0.3 if j == 4 else 0)))
stripe_row(wrap('veil'), 5, 24)
x0, y0, w, h = face('veil', 'top')
paint((x0, y0, w, h), lambda i, j, x, y: pick(WHITE, 4.2 - (0.9 if i in (0, w - 1) or j in (0, h - 1) else 0) + (noise(x, y, 25) - 0.5) * 0.6))
paint(face('veil', 'bottom'), WHITE[0])
# Damp patches over her eyes, where the tears have soaked through.
x0, y0, w, h = face('veil', 'front')
for i in (2, 6):
    put(x0 + i, y0 + 3, WHITE[2])
    put(x0 + i, y0 + 4, WHITE[1])
    put(x0 + i, y0 + 6, WHITE[0])
# A centre fold down the back of the head.
x0, y0, w, h = face('veil', 'back')
for j in range(5):
    put(x0 + 4, y0 + j, WHITE[2] if j % 3 else WHITE[1])

# The collar over shoulders and chest.
paint(wrap('collar'), linen(3.3, 26, by_row=lambda j: -1.5 if j == 3 else 0))
stripe_row(wrap('collar'), 2, 27)
paint(face('collar', 'top'), linen(3.6, 28, streak=0.2))
paint(face('collar', 'bottom'), WHITE[0])

# The veil's fall down her back: long folds, the stripe, and a wet edge.
for side in ('front', 'back', 'right', 'left'):
    x0, y0, w, h = face('fall', side)
    for j in range(h):
        for i in range(w):
            fold = {2: -0.9, 3: 0.4, 6: -0.9, 7: 0.4}.get(i, 0) if w > 1 else 0
            l = 3.5 + fold - 0.07 * j + (noise(x0 + i, y0 + j, 29) - 0.5) * 0.6 - (1.7 if j == h - 1 else 0)
            put(x0 + i, y0 + j, pick(WHITE, l))
    stripe_row((x0, y0, w, h), h - 2, 30)
paint(face('fall', 'top'), WHITE[3])
paint(face('fall', 'bottom'), WHITE[0])

# ---------- arms: the veil lies over the shoulders, the sleeves hang heavy ----------

x0, y0, w, h = wrap('arm')
paint((x0, y0, w, 2), linen(3.4, 31))
stripe_row((x0, y0, w, h), 2, 32)
paint((x0, y0 + 3, w, 1), linen(1.9, 33))
paint((x0, y0 + 4, w, 2), cloth(ROBE, 3.2, 34))
paint(face('arm', 'top'), linen(3.7, 35, streak=0.2))
paint(face('arm', 'bottom'), ROBE[1])

# Forearm: rows run from elbow to cuff. The box's back is the sleeve's underside, where the water collects.
paint(wrap('forearm'), cloth(ROBE, 3.1, 36, streak=0.4, by_row=lambda j: 0.9 if j == 5 else 0))
paint(face('forearm', 'back'), cloth(ROBE, 1.9, 37, streak=0.4))
paint(face('forearm', 'top'), cloth(ROBE, 3.0, 38))
x0, y0, w, h = face('forearm', 'bottom')         # the cuff's opening
paint((x0, y0, w, h), lambda i, j, x, y: ROBE[0] if 0 < i < w - 1 and 0 < j < h - 1 else ROBE[3])

# The sagging part of the sleeve. Its back face hangs lowest; the top row of 'bottom' is its lowest edge from the front.
for side in ('right', 'left'):
    x0, y0, w, h = face('sag', side)
    for j in range(h):
        for i in range(w):
            low = (i == 0) if side == 'right' else (i == w - 1)
            put(x0 + i, y0 + j, pick(ROBE, 2.6 - (1.4 if low else 0) + (noise(x0 + i, y0 + j, 39) - 0.5)))
paint(face('sag', 'front'), ROBE[2])
paint(face('sag', 'back'), cloth(ROBE, 0.8, 41, streak=0.5))
for side in ('top', 'bottom'):
    x0, y0, w, h = face('sag', side)
    paint((x0, y0, w, h), lambda i, j, x, y: pick(ROBE, 2.7 - (1.5 if j == 0 else 0) + (noise(x, y, 42) - 0.5)))
x0, y0, w, h = face('sag', 'back')
put(x0 + 1, y0 + 2, SHEEN)                       # a drop about to fall from the sleeve

for side in ('right', 'front', 'left', 'back', 'top'):
    paint(face('hand', side), lambda i, j, x, y: pick(SKIN, 2.0 + (noise(x, y, 43) - 0.5) * 0.8))
paint(face('hand', 'bottom'), lambda i, j, x, y: SKIN[1] if j == 0 else SKIN[2])     # knuckles

paint(wrap('nose'), lambda i, j, x, y: pick(SKIN, 2.3 - 0.45 * j))
paint(face('nose', 'top'), SKIN[1])
paint(face('nose', 'bottom'), SKIN[0])

# ---------- the ewer: old bronze, with holy oil at the mouth ----------

for part in ('handle', 'handle_top', 'handle_foot', 'lip', 'spout', 'neck', 'shoulder', 'belly', 'stem', 'foot'):
    metal(part, lift={'lip': 0.5, 'neck': -0.4, 'stem': -0.8, 'handle': -0.3}.get(part, 0.0))
# A chased band round the belly, gone green in the rain.
x0, y0, w, h = wrap('belly')
for i in range(w):
    if i % 2 == 0:
        put(x0 + i, y0 + 1, VERDIGRIS if noise(x0 + i, 1, 44) < 0.45 else BRONZE[1])
x0, y0, w, h = face('foot', 'front')
put(x0 + 3, y0, VERDIGRIS)
x0, y0, w, h = face('foot', 'back')
put(x0, y0, VERDIGRIS)
# The mouth: a dark well with oil standing in it, and oil along the spout to a drop at its tip.
x0, y0, w, h = face('lip', 'top')
put(x0 + 1, y0 + 1, OIL[0], lit=True)
x0, y0, w, h = face('spout', 'top')
put(x0, y0, OIL[0], lit=True)
put(x0 + 1, y0, OIL[1], lit=True)
x0, y0, w, h = face('spout', 'left')
put(x0, y0, OIL[1], lit=True)

# ---------- the ring: drops of water ----------

for side in ('right', 'front', 'left', 'back'):
    x0, y0, w, h = face('drop', side)
    put(x0, y0, WATER[3], lit=True)
    put(x0 + 1, y0, WATER[2], lit=True)
    put(x0, y0 + 1, WATER[1])
    put(x0 + 1, y0 + 1, WATER[1])
paint(face('drop', 'top'), WATER[2])
paint(face('drop', 'bottom'), WATER[1])
for part, sides, top in (('drop_tip', WATER[2], WATER[3]), ('bead', WATER[2], WATER[3])):
    for side in ('right', 'front', 'left', 'back', 'top', 'bottom'):
        x0, y0, w, h = face(part, side)
        put(x0, y0, WATER[1] if side == 'bottom' else top if side == 'top' else sides, lit=side != 'bottom')

# ---------- checks, then save ----------

owner = {}
for name, (u, v, w, h, d) in BOXES.items():
    for side in ('top', 'bottom', 'right', 'front', 'left', 'back'):
        x0, y0, fw, fh = face(name, side)
        for y in range(y0, y0 + fh):
            for x in range(x0, x0 + fw):
                assert 0 <= x < W and 0 <= y < H, f'{name} runs off the texture'
                assert (x, y) not in owner, f'{name} and {owner[(x, y)]} share a pixel'
                assert img.getpixel((x, y))[3] == 255, f'{name} has an unpainted pixel at {x}, {y}'
                owner[(x, y)] = name
for y in range(H):
    for x in range(W):
        assert (x, y) in owner or img.getpixel((x, y))[3] == 0, f'stray pixel at {x}, {y}'

os.makedirs(OUT, exist_ok=True)
img.save(OUT + 'sister_of_mercy.png')
glow.save(OUT + 'sister_of_mercy_glow.png')
print('wrote', OUT + 'sister_of_mercy.png', 'and its glow map')
