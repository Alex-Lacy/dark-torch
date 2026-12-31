"""What the loft's chick and its flier share: their skins in layers, which the game tints and lays one over another, and the crowns and tails
that a bird may have. Every mark is a part, and whoever draws the bird hides those it hasn't got."""
import math

from PIL import Image

import sculpt
from sculpt import *

# The skins, in the order they're laid on. down, breast, wings, tips, tail and crown are greys to be tinted. glow is drawn at full brightness.
LAYERS = ('down', 'breast', 'wings', 'tips', 'tail', 'crown', 'fixed', 'glow')

BEAK, BEAK_DARK = (232, 163, 58), (201, 132, 40)
EYE, SPARK = (22, 18, 20), (255, 255, 255)
SHELL = [(219, 211, 188), (237, 230, 210), (246, 241, 226)]
SHELL_EDGE = (107, 90, 69)
GOLD, GOLD_IN, GOLD_UNDER = (255, 216, 74), (240, 184, 44), (185, 120, 15)
CREAM, CREAM_IN, CREAM_UNDER = (237, 230, 210), (214, 204, 178), (150, 138, 112)


class Bird(Sculpt):
    """A creature whose painters give {skin: colour} for each pixel, and which has one texture for each skin."""

    def draw(self):
        size = self.pack()
        skins = {n: Image.new('RGBA', size) for n in LAYERS}
        s = Spot()
        s.r, s.noise = random.Random(self.seed), Noise(self.seed)
        for part in self.parts.values():
            for b in part['boxes']:
                (bx, by, bz), (w, h, d) = b['at'], b['size']
                s.box = b
                for face in FACES:
                    x0, y0, fw, fh = self.side(b, face)
                    s.face, s.w, s.h = face, fw, fh
                    for y in range(fh):
                        for x in range(fw):
                            s.x, s.y = x, y
                            # The middle of each pixel, on the box as it stands in its part.
                            s.X, s.Y, s.Z = {'right': (bx, by + y + .5, bz + d - .5 - x), 'front': (bx + x + .5, by + y + .5, bz), 'left': (bx + w, by + y + .5, bz + x + .5),
                                             'back': (bx + w - .5 - x, by + y + .5, bz + d), 'top': (bx + x + .5, by, bz + d - .5 - y), 'bottom': (bx + x + .5, by + h, bz + d - .5 - y)}[face]
                            put = b['mat'](s) or {}
                            # What's tinted for a trip shows through what never is.
                            if 'tail' in put or 'crown' in put: put.pop('fixed', None)
                            for skin, c in put.items():
                                skins[skin].putpixel((x0 + x, y0 + y), (*c, 255))
        out = ART / self.path
        out.parent.mkdir(parents=True, exist_ok=True)
        for n, im in skins.items():
            if im.getbbox(): im.save(out.parent / f'{out.name}_{n}.png')
        self.size = size

# ---- Skins ----

def grey(p, dim=1.0):
    """Nearly white, in soft patches two pixels across that differ by no more than six in a hundred."""
    n = p.noise(math.floor(p.X / 2) * 2, math.floor(p.Y / 2) * 2, math.floor(p.Z / 2) * 2, 4)
    v = 250 * (1 - .03 * (1 - round(max(-1, min(1, n * 2.4))))) * dim
    return (round(v),) * 3


def tinted(skin, dim=1.0):
    return lambda p: {skin: grey(p, dim)}


def board(skin, tip=None, edge=.84, cut=None):
    """A wing's board: flat, with one darker line round it so that boards lying together can be told apart. cut(p): where there's none of it."""
    def at(p):
        if cut and cut(p): return None
        border = p.edge and p.face in ('top', 'bottom') and min(p.w, p.h) > 2
        scallop = p.face in ('top', 'bottom') and p.Z > 2 + int(abs(p.X)) % 4 // 2
        return {skin: grey(p, edge if border else .94 if scallop else 1)}
    return at


def beak(p):
    return {'fixed': BEAK_DARK if p.face == 'bottom' or p.face in ('left', 'right', 'front') and p.y == p.h - 1 else BEAK}


def eye_rim(p):
    """Warm orbital skin catches light even on soot down."""
    return {'fixed': (223, 187, 136) if p.face != 'bottom' else (155, 107, 76)}


def closed(p):
    if p.face in ('front', 'left', 'right') and p.y == p.h - 1:
        return {'fixed': EYE}
    return {'down': grey(p, .94)}


def eye(p):
    """Black, with one spark at the top of it: a chick's toward the middle, a grown bird's on the corner, where its side shows it too."""
    small = p.box['size'][1] == 2
    across = p.x if (p.box['side'] > 0) != small else p.w - 1 - p.x
    front = p.face == 'front' and across == 0 or small and p.face in ('left', 'right') and (p.x if p.face == 'left' else p.w - 1 - p.x) == 0
    return {'fixed': SPARK if front and p.y == 0 else (64, 41, 35) if p.y == p.h - 1 else EYE}


def foot(p):
    """Three toes, by two gaps in the front of it."""
    if p.face in ('top', 'bottom', 'front') and p.w == 3 and p.x == 1 and (p.face == 'front' or p.y == p.h - 1): return {'fixed': BEAK_DARK}
    return {'fixed': BEAK_DARK if p.face == 'bottom' else BEAK}


def hollow(p):
    """How far this pixel is from the edge of the side it's on."""
    return min(p.x, p.y, p.w - 1 - p.x, p.h - 1 - p.y)


def shell_tone(p):
    return SHELL[max(0, min(2, 1 + round(1.3 * p.noise(p.X, p.Y, p.Z, 3)) - (p.face == 'bottom')))]


def shell(p):
    """Plain eggshell with a dark edge, so that it shows on a pale bird."""
    return {'fixed': SHELL_EDGE if hollow(p) == 0 else shell_tone(p)}


def shell_kept(p):
    """One that was handed down: the colour of the trip that earned it, in a rim of eggshell."""
    return {'fixed': shell_tone(p)} | ({'crown': grey(p)} if hollow(p) > 0 else {})


def bowl(kept, rim):
    """The cap's own: its dark edge only where it ends and at its crest, not down every corner. rim: whether this box has the rim."""
    def at(p):
        if p.face == 'bottom': return {'fixed': SHELL_EDGE}
        side = p.face != 'top'
        if kept:
            low = side and rim and p.y >= p.h - 1
            return {'fixed': shell_tone(p)} | ({} if low else {'crown': grey(p)})
        if side and p.y == p.h - 1 or not side and hollow(p) == 0: return {'fixed': SHELL_EDGE}
        return {'fixed': shell_tone(p)}
    return at


def tooth(kept):
    return lambda p: {'fixed': SHELL_EDGE if not kept and p.y == p.h - 1 and p.face != 'top' else shell_tone(p)}


def ring(stripe=None):
    """One length of a halo. stripe: None for gold, 0 for eggshell, 1 for the colour of a trip."""
    top, inner, under = (GOLD, GOLD_IN, GOLD_UNDER) if stripe is None else (CREAM, CREAM_IN, CREAM_UNDER)

    def at(p):
        c = under if p.face == 'bottom' else inner if p.face in ('back', 'left', 'right') else top
        if stripe == 1:
            v = (150,) * 3 if p.face == 'bottom' else (222,) * 3 if p.face == 'back' else (252,) * 3
            return {'crown': v}
        return {'fixed': c, 'glow': c}
    return at


# ---- Crowns ----

def crowns(g, wide, top, face):
    """The four, on the bone 'head'. wide: the head's width. top: how high its top is over that bone. face: where its front is (z).
    Each has two looks: _own, and _kept for one that was handed down."""
    def halo(name, at, rot):
        g.part(name, 'head', at, rot=rot)
        for look in ('own', 'kept'):
            g.part(f'{name}_{look}', name, (0, 0, 0))
            for i in range(8):
                stripe = None if look == 'own' else i % 2
                # Every other length is a hair smaller, so that where two cross neither flickers.
                g.part(f'{name}_{look}_{i}', f'{name}_{look}', (0, 0, 0), (-3, -1, -7, 6, 2, 2, ring(stripe), {'share': f'ring{stripe}', 'grow': -.06 * (i % 2)}), rot=(0, 45 * i, 0))

    halo('halo', (0, -top - 4, face + 4), (15, 0, 0))
    # The same ring, off to one side and leaning, with its low side on the head.
    halo('crooked', (4, -top - 4.4, face + 4), (6, 0, -28))

    w = wide + 2
    g.part('cap', 'head', (0, -top - (.5 if wide > 8 else 1), face + wide / 2))
    for look in ('own', 'kept'):
        k = look == 'kept'
        g.part(f'cap_{look}', 'cap', (0, 0, 0),
               (-w / 2, -1.6, -w / 2, w, 4, w - (wide > 8), bowl(k, True)), (-w / 2 + 2, -3.6, -w / 2 + 2, w - 4, 2, w - 4 - (wide > 8), bowl(k, False)),
               *[(x - 1, 2.4, -w / 2 - .02, 2, 2, 1, tooth(k)) for x in ((-w / 2 + 1.02, 0, w / 2 - 1.02) if wide > 8 else (-w / 2 + 1.02, .5, w / 2 - 1.02))])

    # Over its right eye, and standing out past the side and the top of its head.
    g.part('shard', 'head', (-wide / 2 + 1.2, -top + 3.3, face - .85))
    for look in ('own', 'kept'):
        m = shell_kept if look == 'kept' else shell
        g.part(f'shard_{look}', 'shard', (0, 0, 0), (-3.2, -4.7, -.6, 6, 7, 1, m), rot=(0, 0, 20))
        g.part(f'shard_{look}_side', 'shard', (-1.7, -.4, .4), (-1, -3.4, -.4, 1, 6, 5, m), rot=(-14, 0, 0))
    g.part('lid', 'shard', (wide - 2.4, .15 if wide > 8 else -.26, .18), (-1.5, -.6, -.6, 3, 1, 1, lambda p: {'fixed': (43, 36, 34)}), rot=(0, 0, -26))


# ---- Tails ----

def fan_spine(n):
    def at(p):
        out = {'fixed': (224, 123, 58) if p.Y < -n + 2.6 else (79, 176, 165) if p.face in ('front', 'back') else (58, 140, 134)}
        return out | ({'tail': grey(p)} if p.Y > -3 else {})
    return at


def plume(n):
    def at(p):
        # The end is rounded by a pixel at each corner.
        if p.face in ('front', 'back') and p.y == 0 and p.x != 1 or p.face == 'top' and p.x != 1 or p.face in ('left', 'right') and p.y == 0: return None
        out = {'fixed': (207, 200, 214) if p.Y < -n + 2.6 else (23, 21, 26) if p.x % 2 or p.face in ('left', 'right') else (36, 32, 41)}
        return out | ({'tail': grey(p)} if p.Y > -3 else {})
    return at


def streamer(i, root):
    c = [(139, 63, 217), (139, 63, 217), (154, 84, 226), (227, 184, 255)][i]
    dark = tuple(round(v * .8) for v in c)

    def at(p):
        if i == 3 and p.face in ('top', 'bottom') and p.Z > p.box['size'][2] - 1 and p.x != 1: return None
        out = {'fixed': dark if p.face == 'bottom' or p.face in ('left', 'right') or p.face == 'top' and p.x != 1 and i < 3 else c}
        return out | ({'tail': grey(p)} if i == 0 and p.Z < root else {})
    return at


def scorched(n, root):
    """One long feather, going from dull red to black, with fire still along its edge."""
    red, black, fire = (122, 31, 18), (27, 21, 18), (255, 122, 42)

    def at(p):
        u = p.Z / n
        x = p.X
        side = p.face in ('left', 'right')
        nick = int(p.Z) % 5 == 3 and u > .35
        if p.face in ('top', 'bottom') and (nick and x < -1.5 or u > 1 - 1.2 / n and abs(x) > 1): return None
        if side and nick and p.face == 'right': return None
        if p.Z < root: return {'fixed': red, 'tail': grey(p)}
        if side or p.face == 'back' or abs(x) > 1.6 or nick and x < -.5: return {'fixed': fire, 'glow': fire}
        k = min(1, max(0, u * 1.35 - .3))
        c = tuple(round(a * (1 - k) + b * k) for a, b in zip(red, black))
        return {'fixed': tuple(round(v * 1.35) for v in c) if abs(x) < .6 else c}
    return at


def moon(p):
    if p.box.get('root'): return {'fixed': (241, 237, 255), 'tail': grey(p)}
    return {'fixed': (90, 84, 120) if hollow(p) == 0 and p.face in ('front', 'back') and p.x == p.w - 1 or p.face in ('left', 'right') else (241, 237, 255)}


def fish(n, root=0):
    def at(p):
        far = p.Z / n
        if root: return {'fixed': (127, 183, 196)} | ({'tail': grey(p)} if p.Z < root else {})
        c = (233, 139, 109) if far > .66 else (104, 160, 175) if p.face in ('left', 'right') and p.y % 2 else (127, 183, 196)
        return {'fixed': c}
    return at


def wheat(p):
    """Grain in two rows, each in its husk."""
    a = p.Z if p.face not in ('front', 'back') else p.y
    b = p.x if p.face in ('top', 'bottom', 'front', 'back') else p.y
    k = (int(a) + int(b) % 2 * 1) % 3
    return {'fixed': (138, 100, 32) if k == 0 else (227, 179, 65) if k == 1 else (243, 205, 104)}


def stem(root):
    return lambda p: {'fixed': (190, 146, 54)} | ({'tail': grey(p)} if p.Z < root else {})


def puff(p):
    """The bird's own colour, with a cream edge to it behind."""
    behind = p.face == 'back' and hollow(p) == 0 or p.face in ('left', 'right', 'top', 'bottom') and p.Z > p.box['at'][2] + p.box['size'][2] - 1
    return {'fixed': CREAM} if behind and p.box.get('rim') else {'tail': grey(p)}


def tails(g, k, up):
    """All nine, on the bone 'tail', which lies level when the bird sits. k: how long they are, 1 for a grown bird's. up: how high the bone 'tail' is over the ground."""
    n = lambda v, least=1: max(least, round(v * k))
    root = 3 if k == 1 else 2
    chick = k < 1
    g.part('tail_stub', 'tail', (0, 0, 0), (-1.5, -1.5, -1, 3, 3, 6 if chick else 5, tinted('tail')), rot=(39, 0, 0))

    # Two sides leaning out and two horns leaning in, open at the top.
    s = 1 if not chick else .72
    g.part('tail_crescent', 'tail', (0, -1.5 * s, 5 * s), (-3 * s, -1, -1, n(6, 4), 2, 2, moon, {'root': True}), (-1, -1, -6 * s, 2, 3, n(6), tinted('tail')), rot=(8, -24 if chick else 0, 0))
    for q, j in (('left', 1), ('right', -1)):
        a, b = n(5, 4), n(4, 3)
        g.part(f'crescent_{q}', 'tail_crescent', (2.5 * s * j, .6, 0), (-1, -a, -.95, 2, a, 2, moon), rot=(-29, 0, 45 * j))
        g.part(f'crescent_horn_{q}', f'crescent_{q}', (0, -a + .7, 0), (-.95, -b, -.9, 2, b, 2, moon), rot=(0, 0, -62 * j))

    shaft, lobe = n(6, 4), n(9)
    g.part('tail_fish', 'tail', (0, 0, -1), (-1.5, -1.5, 0, 3, 3, shaft + 1, fish(shaft, root + 1)), rot=(8, 0, 0))
    for q, a in (('up', 38), ('down', -32)):
        g.part(f'fish_{q}', 'tail_fish', (0, 0, shaft - .4), (-1, -2, 0, 2, 4 if not chick else 3, lobe, fish(lobe), {'grow': -.06 * (q == 'down')}), rot=(a, 0, 0))

    stalk, ear = n(9), n(9)
    g.part('tail_wheat', 'tail', (0, 0, -1), (-1, -1, 0, 2, 2, stalk + 1, stem(root + 1)), rot=(38, 0, 0))
    e = (5, 4) if not chick else (4, 3)
    g.part('wheat_ear', 'tail_wheat', (0, 0, stalk + .2), (-e[0] / 2, -e[1] / 2, 0, *e, ear - 1, wheat), (-e[0] / 2 + 1, -e[1] / 2 + 1, ear - 1, e[0] - 2, e[1] - 2, 2, wheat), rot=(-72, 0, 0))

    a, d = (7, 6) if not chick else (5, 4)
    g.part('tail_bob', 'tail', (0, -1.5, -.5), (-a / 2, -a / 2 + 1, .5, a, a - 2, d - 1.5, puff, {'rim': True}), (-a / 2 + 1, -a / 2, .53, a - 2, a, d - 1.5, puff, {'rim': True}), (-a / 2 + 1.03, -a / 2 + 1.03, -.5, a - 2, a - 2, d + 1, tinted('tail')), rot=(24, 0, 0))

    # Sit the upright tails on a sloping cushion of coverts, clear of the shoulders.
    m = n(9)
    g.part('tail_fan', 'tail', (0, -1, 4), (-1.5, -1, -6, 3, 3, 7, tinted('tail'), {'share': 'coverts'}), rot=(12, -22 if chick else 0, 0))
    for i in range(5):
        # Each a hair behind the one before, where they cross at the root.
        g.part(f'fan_{i}', 'tail_fan', (0, 0, .12 * abs(i - 2)), (-1, -m, -.5, 2, m, 2, fan_spine(m), {'share': 'spine'}), rot=(-48, 0, 25 * (i - 2)))

    m = n(12) if chick else 11
    g.part('tail_plumes', 'tail', (0, -1, 4), (-1.5, -1, -6, 3, 3, 7, tinted('tail'), {'share': 'coverts'}), rot=(12, -22 if chick else 0, 0))
    for i in range(3):
        g.part(f'plume_{i}', 'tail_plumes', (0, 0, .15 * (i == 1)), (-1.5, -m, -1, 3, m, 2, plume(m), {'share': 'plume'}), rot=(-31 if i == 1 else -54, 0, 49 * (i - 1)))

    m = n(6)
    last = 'tail'
    for i, turn in enumerate((44, -14, -34, -36)):
        name = 'tail_streamer' if i == 0 else f'streamer_{i}'
        g.part(name, last, (0, 0, 0) if i == 0 else (0, 0, m - .3), (-1.5, -.5, 0, 3, 1, m, streamer(i, root), {'grow': -.05 * (i % 2)}), rot=(turn, 0, 0))
        last = name

    m = n(14)
    g.part('tail_feather', 'tail', (0, 0, -.5), (-2.5, -.5, 0, 5, 1, m, scorched(m, root)), rot=(32, 25, 0))


# How far each piece of the streamer turns from how it hangs to trail out straight behind.
TRAILS = {'tail_streamer': (-34, 0, 0), 'streamer_1': (10, 0, 0), 'streamer_2': (26, 0, 0), 'streamer_3': (26, 0, 0)}


def streaming(t, seconds, much=9, trails=False):
    """The dragon's streamer and the wheat, each piece two ticks after the one before. trails: straight out behind, as in the air."""
    out = {}
    for i in range(4):
        name = 'tail_streamer' if i == 0 else f'streamer_{i}'
        out[name] = ((TRAILS[name][0] if trails else 0) + much * math.sin(2 * math.pi * (t - .1 * i) / seconds), much * .5 * math.sin(2 * math.pi * (t - .1 * i) / seconds + 1), 0)
    out['wheat_ear'] = (much * .7 * math.sin(2 * math.pi * (t - .2) / seconds), 0, 0)
    return out


MADE = []
