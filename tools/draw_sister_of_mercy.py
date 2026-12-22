"""
Draws the Sister of Mercy's texture and its glow from nothing: no vanilla pixels are used.
Run: python3 tools/draw_sister_of_mercy.py

The offsets and sizes below repeat the boxes in SisterOfMercyModel.createBodyLayer(). Change both together.
"""
import os
import random
from PIL import Image

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src/main/resources/assets/darktorch/textures/entity/chesed')
SIZE = 128


def ramp(text):
    return [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in text.split()]


# Dark to light.
ROBE = ramp('1c2835 2a3a4a 3a4f62 4b647a 5d7a91 7393a9 9bbccd c9e2ea')
SCAPULAR = ramp('18222e 1e2a38 253343 283747 34485a 47617a 7296ad a9cbd9')
LINEN = ramp('6b8192 91a6b5 b3c5d0 d0dde4 e4ecf0 f2f7f9 fbfdfe ffffff')
SKIN = ramp('8a6f6c b08e86 d0aa9c e6c4b3 f3d8c8 fce8da')
BRONZE = ramp('2c1a10 4a2c16 70441f 98622b bd8339 dba850 f5d98c')
VERDIGRIS = ramp('3f6f62 5f9684')
WATER = ramp('7cc8f0 a4def9 cdf0ff ffffff')
OIL = ramp('b87a1c e9b63c ffe48a')
TRIM = ramp('3a5f80 4f7a9c 6b98b8')          # the woven border of her veil
ROPE = ramp('6d6a5c 938f7c b8b39c')

img = Image.new('RGBA', (SIZE, SIZE))
glow = Image.new('RGBA', (SIZE, SIZE))
px, gx = img.load(), glow.load()


class Box:
    """The unfolded faces of one box. The four walls form a strip: right, front, left, back (the mob's own sides)."""

    def __init__(self, u, v, w, h, d):
        self.w, self.h, self.d = w, h, d
        self.around = 2 * (w + d)
        self.at = {'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h),
                   'back': (u + 2 * d + w, v + d, w, h), 'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d),
                   'walls': (u, v + d, self.around, h)}

    def put(self, face, x, y, colour, lit=False):
        fx, fy, fw, fh = self.at[face]
        if 0 <= x < fw and 0 <= y < fh:
            px[fx + x, fy + y] = (0, 0, 0, 0) if colour is None else colour + (255,)
            if lit:
                gx[fx + x, fy + y] = colour + (255,)

    def fill(self, face, colours):
        """`colours` is one colour, or a function of x and y."""
        _, _, fw, fh = self.at[face]
        for y in range(fh):
            for x in range(fw):
                self.put(face, x, y, colours(x, y) if callable(colours) else colours)


def pick(colours, level):
    return colours[max(0, min(len(colours) - 1, int(round(level))))]


def folds(count, seed):
    """One brightness step for each column round a box: soft ridges two or three pixels wide, with a dark crease between."""
    rng, out = random.Random(seed), []
    while len(out) < count:
        out += rng.choice(([-1, 0, 1], [-1, 0, 1, 0], [-1, 1, 0], [-1, 0, 0, 1]))
    return out[:count]


def cloth(box, colours, seed, base=3.0, soak=0.0, runs=0.2, swing=0.8, top=None, bottom=None):
    """Wet cloth: folds that hang straight, a darker soaked hem with an uneven edge, and thin bright runs of water."""
    rng, n, h = random.Random(seed), box.around, box.h
    fold = folds(n, seed)
    line = [h - soak * h + rng.choice((-1, 0, 0, 1)) for _ in range(n)]
    level = {}
    for x in range(n):
        for y in range(h):
            v = base + fold[x] * swing + (0.5 if y < h * 0.25 else 0)
            if soak and y >= line[x]:
                v -= 1.0 if y < line[x] + 2 else 1.6
            level[x, y] = v
    x = rng.randrange(3)
    while x < n:                                 # each run is a faint trail with a bright bead at its foot
        if rng.random() < runs * 3:
            length = rng.randint(min(3, h), max(3, h * 2 // 3))
            y0 = rng.randint(0, max(0, h - length))
            for i in range(length):              # brightening as it gathers
                if (x, y0 + i) in level:
                    level[x, y0 + i] = base + 0.9 + 1.6 * i / length
            level[x, min(h, y0 + length) - 1] = base + 3.4
        x += rng.randint(2, 4)
    box.fill('walls', lambda a, b: pick(colours, level[a, b]))
    box.fill('top', top or (lambda a, b: pick(colours, base + 0.6 + fold[(a + box.d) % n] * 0.5)))
    box.fill('bottom', bottom or colours[0])


def ragged(box, seed, depth=1):
    """Cuts the lowest rows unevenly, like a hem dragged through water, and leaves the box open below.

    Here and there a drop gathers on the lowest thread.
    """
    rng = random.Random(seed)
    for x in range(box.around):
        cut = rng.choice((0, 0, 1, 1, depth))
        for y in range(cut):
            box.put('walls', x, box.h - 1 - y, None)
        if cut == 0 and rng.random() < 0.4:
            box.put('walls', x, box.h - 1, WATER[1])
    box.fill('bottom', None)


def border(box, seed, row, faces=('walls',)):
    """A woven blue stripe along a hem: it says cloth, where plain white streaks could pass for hair."""
    rng = random.Random(seed)
    for face in faces:
        for x in range(box.at[face][2]):
            box.put(face, x, row, TRIM[rng.choice((1, 1, 2))])


# ----- head -----

def draw_head():
    head = Box(0, 0, 8, 9, 8)
    cloth(head, LINEN, 3, base=3.0, runs=0)
    head.fill('bottom', LINEN[6])
    # The wimple frames what little face the veil leaves: the tip of a nose, a small mouth and a chin.
    for y in range(4, 9):
        for x in range(8):
            head.put('front', x, y, pick(LINEN, 6 - (x in (0, 7))))
    face = ['..2222..',
            '.344443.',
            '.345543.',
            '..4mm4..',
            '..4554..']
    for y, row in enumerate(face):
        for x, c in enumerate(row):
            if c != '.':
                head.put('front', x, 4 + y, (224, 172, 158) if c == 'm' else SKIN[int(c)])

    veil = Box(32, 0, 8, 9, 8)
    cloth(veil, LINEN, 11, swing=0.45, base=4.6, runs=0)
    veil.fill('bottom', None)
    for y in range(4, 9):
        for x in range(8):
            if 1 <= x <= 6:
                veil.put('front', x, y, None)

    fall = Box(92, 0, 8, 6, 3)
    cloth(fall, LINEN, 23, base=5.0, runs=0, bottom=LINEN[1])
    fall.fill('front', lambda x, y: pick(LINEN, [4, 6, 5, 6, 6, 5, 6, 4][x] + (y == 0) - (y == 5) * 0.5))
    border(fall, 2, 4)

    crown = Box(40, 80, 7, 1, 7)
    crown.fill('walls', LINEN[7])
    crown.fill('top', lambda x, y: pick(LINEN, 4.6 + (0, 1, 0, 1, 0, 1, 0)[x]))
    crown.fill('bottom', LINEN[3])

    drape = Box(64, 0, 10, 18, 3)
    cloth(drape, LINEN, 31, swing=0.45, base=4.8, runs=0.12, bottom=LINEN[6])
    border(drape, 3, 16)
    for u, seed in ((0, 33), (20, 37)):
        side = Box(u, 80, 2, 11, 8)
        cloth(side, LINEN, seed, swing=0.45, base=5.2, runs=0.08, bottom=LINEN[6])
        border(side, seed, 9)


# ----- habit -----

def draw_habit():
    torso = Box(0, 22, 8, 12, 6)
    cloth(torso, ROBE, 41, base=3.8)

    cape = Box(28, 22, 8, 5, 6)
    cloth(cape, LINEN, 53, swing=0.3, base=5.4, runs=0, bottom=LINEN[3])
    border(cape, 8, 3)          # a straight, bordered hem, or it looks like a beard

    belt = Box(56, 34, 8, 1, 6)
    belt.fill('walls', lambda x, y: ROPE[(1, 2, 0)[x % 3]])
    belt.fill('top', ROPE[1])
    belt.fill('bottom', ROPE[0])

    cord = Box(112, 22, 1, 9, 1)
    cord.fill('walls', lambda x, y: ROPE[2 if y in (3, 6) else y % 2])
    for x in range(4):
        cord.put('walls', x, 7, BRONZE[4])
        cord.put('walls', x, 8, BRONZE[3])
    cord.fill('top', ROPE[1])
    cord.fill('bottom', BRONZE[2])

    for u, seed in ((84, 61), (98, 67)):
        panel = Box(u, 22, 6, 18, 1)
        cloth(panel, SCAPULAR, seed, base=3.5, soak=0.25, runs=0.33)
        ragged(panel, seed, 2)

    upper = Box(56, 22, 8, 6, 6)
    cloth(upper, ROBE, 41, base=3.8)
    lower = Box(0, 44, 10, 7, 8)
    cloth(lower, ROBE, 71, base=3.9, soak=0.6, runs=0.3)
    ragged(lower, 9, 2)


def draw_limbs():
    for u, sleeve_u, sag_u, hand_u, seed in ((36, 68, 84, 0, 81), (52, 92, 96, 12, 87)):
        arm = Box(u, 44, 4, 6, 4)
        cloth(arm, ROBE, seed, base=4.1, swing=0.6, runs=0.2)

        # The sleeve's rows run from elbow to cuff. Raised, its front is the lit upper side and its back the wet underside.
        sleeve = Box(sleeve_u, 44, 4, 6, 4)
        fold = folds(sleeve.around, seed + 1)
        sleeve.fill('walls', lambda x, y: pick(ROBE, 3.7 + fold[x] * 0.5 + (0.9 if y == 5 else 0) - (1.6 if x >= 12 else 0)))
        for x, y0 in ((2, 2), (6, 1), (9, 3)):       # water running down to the cuff
            for y in (y0, y0 + 1):
                sleeve.put('walls', x, y, ROBE[y - y0 + 5])
        sleeve.fill('top', ROBE[3])
        sleeve.fill('bottom', lambda x, y: ROBE[0] if 0 < x < 3 and 0 < y < 3 else ROBE[4])

        # The cloth sagging below the wrist: darkest along its lowest edge, where the water gathers and beads.
        sag = Box(sag_u, 60, 4, 4, 2)
        sag.fill('right', lambda x, y: ROBE[1 if x == 0 else 3])
        sag.fill('left', lambda x, y: ROBE[1 if x == 1 else 3])
        sag.fill('front', ROBE[2])
        sag.fill('back', lambda x, y: ROBE[1 if x % 3 else 2])
        for face in ('top', 'bottom'):
            sag.fill(face, lambda x, y: ROBE[1 if y == 0 else 3])
        sag.put('back', 1, 3, WATER[1])

        hand = Box(hand_u, 60, 2, 2, 2)
        hand.fill('walls', lambda x, y: SKIN[4 if y == 0 else 3])
        hand.fill('top', SKIN[2])
        hand.fill('bottom', lambda x, y: SKIN[3 if y == 0 else 4])

    for u, foot_u in ((24, 48), (36, 66)):
        leg = Box(u, 60, 3, 11, 3)
        leg.fill('walls', lambda x, y: SKIN[2] if y > 8 else ROBE[0])
        leg.fill('top', ROBE[0])
        leg.fill('bottom', SKIN[1])
        foot = Box(foot_u, 60, 3, 2, 6)
        foot.fill('walls', lambda x, y: SKIN[3 - y])
        foot.fill('top', lambda x, y: SKIN[4 if x == 1 else 3] if y > 2 else SKIN[2])
        foot.fill('bottom', SKIN[1])


# ----- ewer and halo -----

def metal(box, base):
    """Cast bronze: a bright band down each wall, dark at the edges and below."""
    n = box.around

    def tone(x, y):
        for size in (box.d, box.w, box.d, box.w):
            if x < size:
                break
            x -= size
        across = 0 if size < 3 else 1.6 if x == 1 else -1.0 if x == size - 1 else 0.3
        return pick(BRONZE, base + across - (1 if y == box.h - 1 and box.h > 1 else 0))
    box.fill('walls', tone)
    box.fill('top', pick(BRONZE, base + 0.6))
    box.fill('bottom', pick(BRONZE, base - 2))


def draw_ewer():
    belly, foot, neck = Box(0, 100, 5, 4, 5), Box(20, 100, 3, 1, 3), Box(32, 100, 3, 3, 3)
    lip, spout = Box(44, 100, 4, 1, 4), Box(60, 100, 2, 1, 2)
    top, handle, low, drip = Box(68, 100, 4, 1, 1), Box(78, 100, 1, 5, 1), Box(82, 100, 3, 1, 1), Box(90, 100, 1, 2, 1)
    for box, base in ((belly, 4.0), (foot, 3.0), (neck, 3.7), (lip, 4.6), (spout, 4.6), (top, 3.6), (handle, 3.8), (low, 3.2)):
        metal(box, base)
    for x in range(belly.around):                    # a cast band, gone green where the water sits
        belly.put('walls', x, 1, BRONZE[2])
    for x, y in ((4, 2), (9, 1), (14, 2), (15, 1), (18, 1)):
        belly.put('walls', x, y, VERDIGRIS[y % 2])
    lip.fill('top', lambda x, y: OIL[1] if 0 < x and 0 < y < 3 else BRONZE[5])
    for x in range(1, 4):
        for y in (1, 2):
            lip.put('top', x, y, OIL[1 if (x + y) % 2 else 2], True)
    for x in range(2):
        for y in range(2):
            spout.put('top', x, y, OIL[2 if y else 1], True)
    drip.fill('top', OIL[1])
    drip.fill('bottom', OIL[2])
    for x in range(4):
        for y in range(2):
            drip.put('walls', x, y, OIL[y + 1], True)


def draw_halo():
    for box in (Box(0, 110, 2, 2, 2), Box(8, 110, 1, 1, 1), Box(12, 110, 1, 2, 1)):
        box.fill('walls', lambda x, y: WATER[2 if y == 0 and x % 2 == 0 else 1 if y == 0 or x % 2 else 0])
        box.fill('top', lambda x, y: WATER[3 if x == 0 and y == 0 else 2])
        box.fill('bottom', WATER[0])
        for face in ('walls', 'top', 'bottom'):
            fx, fy, fw, fh = box.at[face]
            for y in range(fh):
                for x in range(fw):
                    gx[fx + x, fy + y] = px[fx + x, fy + y]


draw_head()
draw_habit()
draw_limbs()
draw_ewer()
draw_halo()
os.makedirs(OUT, exist_ok=True)
img.save(os.path.join(OUT, 'sister_of_mercy.png'))
glow.save(os.path.join(OUT, 'sister_of_mercy_glow.png'))
