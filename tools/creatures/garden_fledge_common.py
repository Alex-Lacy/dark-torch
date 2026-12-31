"""What the loft's chick and its flier share: their skins in layers, which the game tints and lays one over another, and the crowns and tails
that a bird may have. Every mark is a part, and whoever draws the bird hides those it hasn't got.
First-draft art by Opus: needs Astra review."""
import math

from PIL import Image

import sculpt
from sculpt import *

# The skins, in the order they're laid on. down, breast, wings, tips, tail and crown are greys to be tinted. glow is drawn at full brightness, and so
# is band, the lit band across the breast of an order bird, over its breast. body is only for the flock overhead.
LAYERS = ('down', 'breast', 'wings', 'tips', 'tail', 'crown', 'fixed', 'glow', 'band', 'body')
BAND, BAND_EDGE = (255, 250, 222), (226, 142, 32)

BEAK, BEAK_DARK = (232, 163, 58), (201, 132, 40)
EYE, SPARK = (22, 18, 20), (255, 255, 255)
SHELL = [(219, 211, 188), (237, 230, 210), (246, 241, 226)]
SHELL_EDGE = (107, 90, 69)
GOLD, GOLD_IN, GOLD_UNDER = (255, 216, 74), (240, 184, 44), (185, 120, 15)
CREAM, CREAM_IN, CREAM_UNDER = (237, 230, 210), (214, 204, 178), (150, 138, 112)


# Only a stormbird and a whole bird show them, so until somebody asks for them nothing does.
HIDES_HACKLES = '        root.getChild("bird").getChild("body").getChild("neck").getChild("hackles").visible = false;\n'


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

    def model(self):
        """With the names of its tails, all of them hidden but the stub, so that a new one can't show on every bird before anybody knows of it."""
        names = [n for n in self.parts if n.startswith('tail_')]
        if not names: return super().model()
        said = ',\n            '.join(', '.join(f'"{n}"' for n in names[i:i + 6]) for i in range(0, len(names), 6))
        out = super().model().replace('import net.minecraft.client.model.EntityModel;', 'import java.util.List;\nimport net.minecraft.client.model.EntityModel;', 1)
        out = out.replace(f'    public {self.name}Model(ModelPart root) {{\n        super(root);\n', f"""    /** Every tail it may have, on the part "tail". Show one. */
    public static final List<String> TAILS = List.of(
            {said});

    public {self.name}Model(ModelPart root) {{
        super(root);
        ModelPart tail = root.getChild("bird").getChild("body").getChild("tail");
        for (String t : TAILS) tail.getChild(t).visible = t.equals("tail_stub");
{HIDES_HACKLES if 'hackles' in self.parts else ''}""", 1)
        assert 'List<String> TAILS' in out
        return out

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


def banded(p, middle):
    """Three rows of light across the breast, the middle one white hot and the outer two amber, so that it shows on a pale breast and on a dark one."""
    off = abs(p.Y - middle)
    return {} if off > 1.55 else {'band': BAND if off < .55 else BAND_EDGE}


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


CRACKED = {'front': ((3, 0), (3, 1), (2, 2))}


def shell_piece(kept):
    """A piece of it, dark where it broke off, with a crack running down from its top."""
    def at(p):
        _, h, d = p.box['size']
        broken = p.face in ('back', 'left', 'bottom')
        crack = h > 2 and (p.x, p.y) in CRACKED.get(p.face, ())
        if kept:
            rim = broken or h > 2 and p.y == p.h - 1 and p.face != 'top' or p.face == 'front' and p.x == p.w - 1
            return {'fixed': shell_tone(p)} | ({} if rim else {'crown': grey(p, .7 if crack else 1)})
        return {'fixed': SHELL_EDGE if broken or crack else shell_tone(p)}
    return at


def point(kept):
    """One point of its broken edge."""
    return lambda p: {'fixed': shell_tone(p) if p.face in ('front', 'right') or kept else SHELL_EDGE}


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

    # What's left of its shell, still stuck over its right eye. It goes round the corner of the head and over the top, so no angle shows a gap,
    # and it ends below in points.
    g.part('shard', 'head', (-wide / 2 + 1.2, -top + 3.3, face - .85))
    chick = wide > 8
    low = 1.5 if chick else .1
    high, deep = round(low + 4.4), 5
    for look in ('own', 'kept'):
        k = look == 'kept'
        g.part(f'shard_{look}', 'shard', (0, 0, 0), (-2.7, low - high, -.65, 5, high, deep, shell_piece(k)), (-1.9, low - high - 1, .6, 3, 1, 3, shell_piece(k)), rot=(0, 0, 7))
        g.part(f'shard_{look}_side', 'shard', (0, 0, 0), rot=(0, 0, 7))
        # Points: squares standing on a corner, the upper half of each inside the piece.
        for i, (x, size) in enumerate(((-1.15, 3), (1.15, 2))):
            g.part(f'shard_{look}_point_{i}', f'shard_{look}', (x, low - .15 - .3 * i, .35), (-size / 2, -size / 2, -.97, size, size, 2, point(k), {'share': f'point{k}{i}'}), rot=(0, 0, 45))
        for i, z in enumerate((1.4, 3.3)):
            g.part(f'shard_{look}_side_point_{i}', f'shard_{look}_side', (-1.7, low - .1 - .3 * i, z), (-.97 + .02 * i, -1 - i / 2, -1 - i / 2, 2, 2 + i, 2 + i, point(k), {'share': f'side_point{k}{i}'}), rot=(45, 0, 0))
    # The lid over its good eye, as dark as its down is, slanting.
    g.part('lid', 'shard', (wide - 2.4, .15 if chick else -.26, .4), (-1.5, -.6, -.6, 3, 1, 1, lambda p: {'down': grey(p, .5)}), rot=(0, 0, -26))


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
    g.part('tail_crescent', 'tail', (-.7 if chick else 0, -1.5 * s, 5 * s), (-3 * s, -1, -1, n(6, 4), 2, 2, moon, {'root': True}), (-1, -1, -6 * s, 2, 3, n(6), tinted('tail')), rot=(8, -10 if chick else 0, 0))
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
    m = n(12)
    g.part('tail_fan', 'tail', (0, -1, 4), (-1.5, -1, -6, 3, 3, 7, tinted('tail'), {'share': 'coverts'}), rot=(12, -22 if chick else 0, 0))
    for i in range(5):
        # Each a hair behind the one before, where they cross at the root.
        g.part(f'fan_{i}', 'tail_fan', (0, 0, .12 * abs(i - 2)), (-1, -m, -.5, 2, m, 2, fan_spine(m), {'share': 'spine'}), rot=((-46, -38, -26)[abs(i - 2)], 0, 27 * (i - 2)))

    # Each leans back further than the one beside it, so that from any side there are three.
    m = n(13)
    g.part('tail_plumes', 'tail', (0, -1, 4), (-1.5, -1, -6, 3, 3, 7, tinted('tail'), {'share': 'coverts'}), rot=(12, -22 if chick else 0, 0))
    for i in range(3):
        g.part(f'plume_{i}', 'tail_plumes', (0, 0, .15 * (i == 1)), (-1.5, -m, -1, 3, m, 2, plume(m), {'share': 'plume'}), rot=((-27, -45, -62)[i], 0, (-50, 2, 56)[i]))

    m = n(6)
    last = 'tail'
    for i, turn in enumerate((44, -14, -34, -36)):
        name = 'tail_streamer' if i == 0 else f'streamer_{i}'
        g.part(name, last, (0, 0, 0) if i == 0 else (0, 0, m - .3), (-1.5, -.5, 0, 3, 1, m, streamer(i, root), {'grow': -.05 * (i % 2)}), rot=(turn, 0, 0))
        last = name

    m = n(14)
    g.part('tail_feather', 'tail', (0, 0, -.5), (-2.5, -.5, 0, 5, 1, m, scorched(m, root)), rot=(32, 25, 0))


    abyss_tails(g, k)


def tone(c, v):
    return tuple(min(255, round(u * v)) for u in c)


def vane(base, tip, long, cut, back=False, side=.78, marks=0, gone=None):
    """A thing with another colour at its end. long: how far its end is from where it grows. cut: how much of that is tip. back: it runs back, not up.
    marks: a darker line across it at every so many units. gone(p, a): where there's none of it."""
    def at(p):
        a = p.Z if back else -p.Y
        if gone and gone(p, a): return None
        c = tip if a > long - cut else base
        edge = p.face in ('left', 'right', 'bottom') or (p.face == 'back' and not back)
        v = side if edge and p.face != 'back' else .9 if edge else 1
        if marks and int(a) % marks == marks - 1 and a <= long - cut: v *= .8
        return {'fixed': tone(c, v)}
    return at


SIDES = (('left', 1), ('right', -1))


def ROOT(long=4):
    """What every tail that runs back begins with, which takes the colour of the trip that earned it."""
    return -1.5, -1.5, -1, 3, 3, long, tinted('tail'), {'share': f'root{long}'}


# And what those that stand up do.
CUSHION = (-1.5, -1, -6, 3, 3, 7, tinted('tail'), {'share': 'coverts'})


def keter(g, n, chick):
    """Keter: one long plume that trails behind it and ends in a broad round vane."""
    ash, dark, white = (122, 116, 110), (74, 69, 66), (255, 253, 244)
    a, b, c = n(7), n(8), n(8)
    g.part('tail_keter_plume', 'tail', (0, -1, 0), ROOT(), (-1, -1, 2, 2, 2, a, vane(ash, ash, 99, 0, True)), rot=(46, 0, 0))
    g.part('keter_1', 'tail_keter_plume', (0, 0, a + 1.6), (-.95, -.95, 0, 2, 2, b, vane(ash, ash, 99, 0, True)), rot=(-48, 0, 0))
    eye_ = lambda p: {'fixed': tone(white if abs(p.X) < 1.6 and p.Z > c * .35 else dark, .82 if p.face not in ('top', 'back') else 1)}
    w = 7 if not chick else 5
    g.part('keter_2', 'keter_1', (0, 0, b - .4), (-w / 2, -1, 1, w, 2, c - 2, eye_), (-w / 2 + 1, -.94, 0, w - 2, 2, c, eye_, {'grow': -.05}), rot=(-24, 0, 38))


def chokmah(g, n, chick):
    """Chokmah: a short stalk and a star, which is one from every side."""
    star, gold = (252, 226, 98), (190, 132, 28)
    arm = n(11, 7)
    g.part('tail_chokmah_star', 'tail', (0, -1, 0), ROOT(), (-1, -1, 2, 2, 2, n(5, 4), vane(gold, gold, 99, 0, True)), rot=(40, 0, 0))
    ray = lambda axis, long: lambda p: {'fixed': tone((255, 253, 232) if abs((p.X, p.Y, p.Z)[axis]) > long / 2 - 1.1 else star, .85 if p.face in ('bottom', 'left', 'right') else 1)}
    g.part('chokmah_star', 'tail_chokmah_star', (0, 0, n(5, 4) + 2.6), (-arm / 2, -1, -1, arm, 2, 2, ray(0, arm)), (-1, -arm / 2, -1, 2, arm, 2, ray(1, arm), {'grow': -.05}), (-1, -1, -arm / 2 + 1, 2, 2, arm - 2, ray(2, arm - 2), {'grow': -.1}),
           (-2, -2, -2, 4, 4, 4, lambda p: {'fixed': tone((226, 160, 44), .86 if p.face in ('bottom', 'left', 'right') else 1)}, {'grow': -.35 if not chick else -.6}), rot=(-20, 20, 0))
    long = arm - (1 if not chick else 2)
    g.part('chokmah_rays', 'chokmah_star', (0, 0, 0), (-long / 2, -1, -1, long, 2, 2, ray(0, long), {'grow': -.15}), (-1, -long / 2, -1, 2, long, 2, ray(1, long), {'grow': -.2}), rot=(0, 0, 45))


def binah(g, n, chick):
    """Binah: two long veils let fall."""
    marble, vein, hem = (218, 216, 206), (176, 174, 168), (84, 104, 112)
    a, b = n(8, 6), n(10)
    g.part('tail_binah_veil', 'tail', (0, -1, 0), ROOT(), rot=(26, 0, 0))
    def veil(p):
        if p.face in ('top', 'bottom', 'back') and p.Z > b - 2 + int(p.X + 9) % 2 and p.face != 'back' or p.face == 'back' and int(p.X + 9) % 2 == 0: return None
        c = hem if p.Z > b - 3.5 else vein if int(p.X + 9) % 3 == 0 else marble
        return {'fixed': tone(c, .84 if p.face in ('left', 'right', 'bottom') else 1)}
    w = 5 if not chick else 4
    for q, j in SIDES:
        g.part(f'binah_arm_{q}', 'tail_binah_veil', (1 * j, -.2, 1.6), (-1, -1, 0, 2, 2, a, vane(marble, marble, 99, 0, True)), rot=(28, 42 * j, 0))
        g.part(f'binah_fall_{q}', f'binah_arm_{q}', (0, 0, a - 1), (-w / 2, -1, 0, w, 2, b, veil, {'share': 'veil'}), rot=(-122, 0, 0))


def daat(g, n, chick):
    """Da'at: a fork, one half of it solid and the other only its outline."""
    ink, pale = (43, 43, 43), (236, 236, 236)
    m = n(12)
    g.part('tail_daat_fork', 'tail', (0, -1, 4), CUSHION, rot=(12, 0, 0))
    v = vane(ink, pale, m, 2.2)
    g.part('daat_solid', 'tail_daat_fork', (-1.3, 0, 0), (-3, -m, -1, 5, m, 2, v), rot=(-44, 0, -34))
    g.part('daat_hollow', 'tail_daat_fork', (1.3, 0, .1), (-2, -m, -1, 2, m, 2, v), (2, -m, -1, 2, m, 2, v), (0, -m, -1, 2, 2, 2, v), (0, -2, -1, 2, 2, 2, v), rot=(-44, 0, 34))


def chesed(g, n, chick):
    """Chesed: a lotus, open, one ring of petals within another."""
    water, deep, foam = (134, 224, 214), (30, 122, 134), (250, 255, 252)
    m, w = n(10), 4
    g.part('tail_chesed_lotus', 'tail', (0, -1, 4), CUSHION, rot=(12, 0, 0))
    def petal(long, wide, c, tip):
        def at(p):
            a = -p.Y
            if p.face in ('left', 'right'): return {'fixed': deep}
            line = abs(p.X) > wide / 2 - 1 and a < long - 2.2 and wide > 3
            return {'fixed': tone(tip if a > long - 2.2 else deep if line or a < 3 else c, .94 if p.face == 'front' else 1)}
        return (-wide / 2, -long + 1, -1, wide, long - 1, 2, at), (-wide / 2 + 1, -long, -1, wide - 2, 1, 2, at)
    petals = 7 if not chick else 5
    for i in range(petals):
        g.part(f'chesed_{i}', 'tail_chesed_lotus', (0, 0, .07 * i), *[(*b, {'share': f'petal{x}'}) for x, b in enumerate(petal(m, w, water, foam))], rot=(-52 + 7 * abs(i - petals // 2), 0, (31 if not chick else 42) * (i - petals // 2)))
    m = n(6, 4)
    for i in range(3):
        g.part(f'chesed_in_{i}', 'tail_chesed_lotus', (0, -.4, 1 + .07 * i), *[(*b, {'share': f'inner{x}'}) for x, b in enumerate(petal(m, w, foam, (255, 214, 226)))], rot=(-68, 0, 42 * (i - 1)))


def gevurah(g, n, chick):
    """Gevurah: the Executioner's sword, square at its end, for it was never made to thrust."""
    steel, hot, hilt = (240, 138, 29), (255, 228, 160), (52, 16, 20)
    m = n(17)
    g.part('tail_gevurah_blade', 'tail', (0, -1, 0), ROOT(), (-1, -1, 2, 2, 2, 3, vane(hilt, hilt, 99, 0, True)), rot=(47, 0, 0))
    def blade(p):
        c = hot if p.Z > m - n(3) or p.face == 'top' else tone(steel, .8) if p.face in ('left', 'right') and 1 <= p.y < p.h - 1 and p.Z < m * .6 and p.h > 3 and p.y == p.h // 2 else steel
        return {'fixed': tone(c, .85 if p.face == 'bottom' else 1)}
    h = 5 if not chick else 4
    g.part('gevurah_blade', 'tail_gevurah_blade', (0, 0, 4.5), (-1, -h / 2, 1, 2, h, m - 1, blade), (-1.5, -n(9, 7) / 2, 0, 3, n(9, 7), 2, lambda p: {'fixed': tone(hilt, 1.5 if p.face == 'top' else 1)}), rot=(0, 0, 32))


def tiferet(g, n, chick):
    """Tiferet: two feathers alike, side by side, straight up."""
    cream, amber = (255, 246, 210), (168, 84, 16)
    m, apart = n(14), (3.3 if not chick else 2.7)
    g.part('tail_tiferet_twin', 'tail', (0, -1, 4), CUSHION, (-apart - 1, -.75, -.8, 2 * apart + 2, 2, 2, tinted('tail')), rot=(12, 0, 0))
    def feather(p):
        a = -p.Y
        c = amber if a > m - (4 if not chick else 3) or p.face in ('left', 'right') and int(a) % 3 == 0 or abs(p.X) < .6 and a < m - 5 and p.face in ('front', 'back') else cream
        return {'fixed': tone(c, .86 if p.face in ('left', 'right') else 1)}
    for q, j in SIDES:
        g.part(f'tiferet_{q}', 'tail_tiferet_twin', (apart * j, 0, 0), (-1.5, -m, -1, 3, m, 2, feather, {'share': 'twin'}), rot=(-30, 0, 0))


def netzach(g, n, chick):
    """Netzach: a stem that forks, and forks again."""
    copper, bud = (196, 122, 66), (226, 246, 150)
    a, b, c = n(6), n(5), n(5)
    bark = vane(copper, copper, 99, 0, marks=3)
    g.part('tail_netzach_stem', 'tail', (0, -1, 0), ROOT(), rot=(38, 0, 0))
    g.part('netzach_0', 'tail_netzach_stem', (0, 0, 2), (-1, -a, -1, 2, a, 2, bark), rot=(-78, 0, 0))
    for q, j in SIDES:
        g.part(f'netzach_{q}', 'netzach_0', (0, -a + .7, 0), (-.95, -b, -.95, 2, b, 2, bark), rot=(12, 0, 42 * j))
        for r, i in (('up', 1), ('down', -1)):
            g.part(f'netzach_{q}_{r}', f'netzach_{q}', (0, -b + .8, 0), (-.9, -c, -.9, 2, c, 2, bark, {'share': 'twig'}), (-1.5, -c - 2, -1.5, 3, 3, 3, lambda p: {'fixed': tone(bud, .84 if p.face in ('left', 'right', 'bottom') else 1)}, {'share': 'bud'}), rot=(34 * i, 0, 22 * i * j))


def hod(g, n, chick):
    """Hod: a strip of paper, folded and folded back."""
    paper, lines = (244, 234, 208), (31, 27, 24)
    m, w = n(7, 5), (6 if not chick else 4)
    def page(i):
        def at(p):
            fold = p.Z > m - 1.1 or p.Z < 1.1 and i > 0 and not chick
            written = p.face in ('top', 'bottom') and int(p.Z) % 2 == 1 and abs(p.X) < w / 2 - 1 and not (int(p.Z) + i) % 3 == 0
            c = lines if fold and p.face not in ('front',) or i == 3 and p.Z > m - 2.1 else (178, 164, 138) if written else paper
            return {'fixed': tone(c, .8 if p.face == 'bottom' else .92 if p.face in ('left', 'right') else 1)}
        return at
    g.part('tail_hod_zigzag', 'tail', (0, -1, 0), ROOT(), rot=(30, 0, 0))
    last, turns = 'tail_hod_zigzag', (42, -112, 112, -112)
    for i, turn in enumerate(turns):
        g.part(f'hod_{i}', last, (0, 0, 2 if i == 0 else m - .8), (-w / 2, -1, 0, w, 2, m, page(i), {'grow': -.05 * (i % 2)}), rot=(turn, 0, 0))
        last = f'hod_{i}'


def yesod(g, n, chick):
    """Yesod: two horns that come out behind it and curve up, thinner and darker to their points."""
    ivory, night = (241, 240, 255), (54, 38, 116)
    a, b, c = n(6, 4), n(6, 4), n(6, 4)
    g.part('tail_yesod_horns', 'tail', (0, -1, 0), ROOT(), rot=(20, 0, 0))
    horn_ = lambda c, long, cut: vane(c, night, long, cut, True, .8, 2)
    t = 4 if not chick else 3
    for q, j in SIDES:
        g.part(f'yesod_{q}', 'tail_yesod_horns', (1 * j, 0, 1), (-t / 2, -t / 2, 0, t, t, a, horn_(ivory, a, 0), {'share': 'horn0'}), rot=(-14, 58 * j, 0))
        g.part(f'yesod_{q}_1', f'yesod_{q}', (0, .2, a - 1.2), (-1.5, -1.5, 0, 3, 3, b, horn_(ivory, b, 0), {'share': 'horn1'}), rot=(56, -34 * j, 0))
        g.part(f'yesod_{q}_2', f'yesod_{q}_1', (0, 0, b - 1), (-1, -1, 0, 2, 2, c, horn_(night, c, 0), {'share': 'horn2'}), rot=(36, 0, 0))


def malkuth(g, n, chick):
    """Malkuth: three links of a chain, hanging."""
    iron_, worn, end = (172, 172, 84), (222, 216, 132), (58, 34, 22)
    m, w = n(7, 6), (7 if not chick else 6)
    def link(i):
        def at(p):
            c = end if i == 3 and p.Z > m - 2.1 else worn if p.face == 'top' or p.face in ('left', 'right') and p.y == 0 else iron_
            return {'fixed': tone(c, .74 if p.face == 'bottom' or abs(p.X) < 1.1 and p.face in ('left', 'right') else 1)}
        return (-w / 2, -1, 0, 2, 2, m, at), (w / 2 - 2, -1, 0, 2, 2, m, at), (-w / 2 + 2, -1, 0, w - 4, 2, 2, at), (-w / 2 + 2, -1, m - 2, w - 4, 2, 2, at)
    g.part('tail_malkuth_links', 'tail', (0, -1, 0), ROOT(), rot=(58, 0, 0))
    # The bones bend and the links on them are each turned a quarter round from the last.
    g.part('malkuth_1', 'tail_malkuth_links', (0, 0, 2), rot=(-60, 0, 0))
    g.part('malkuth_2', 'malkuth_1', (0, 0, m - 2.6), rot=(-36, 0, 0))
    g.part('malkuth_3', 'malkuth_2', (0, 0, m - 2.6), rot=(-30, 0, 0))
    for i in (1, 2, 3): g.part(f'malkuth_link_{i}', f'malkuth_{i}', (0, 0, 0), *link(i), rot=(0, 0, 12 + 90 * (i % 2 == 0)))


def paradise(g, n, chick):
    """Paradise: a sprig, just up, with its first two leaves."""
    leaf, light, twig = (92, 176, 48), (206, 242, 120), (124, 92, 48)
    a, b = n(8), n(8, 6)
    g.part('tail_paradise_sprig', 'tail', (0, -1, 0), ROOT(), (-1, -1, 2, 2, 2, a, vane(twig, twig, 99, 0, True)), rot=(56, 0, 0))
    def blade_(p):
        c = light if abs(p.X) < .6 or p.Z > b - 2.1 else leaf
        return {'fixed': tone(c, .72 if p.face == 'bottom' else .86 if p.face in ('left', 'right') else 1)}
    for q, j in SIDES:
        g.part(f'paradise_{q}', 'tail_paradise_sprig', (0, 0, a + 1.2), (-1.5, -1, 0, 3, 2, b, blade_, {'share': 'leaf0'}), (-2.5, -.95, 1.5, 5, 2, b - 3, blade_, {'share': 'leaf1', 'grow': -.02}), rot=(20, 60 * j, -16 * j))


def abyss_tails(g, k):
    """The twelve of the Abyss, one for each floor, in that floor's colours and with an end that stands out from them. Each is as long as k says."""
    for tail in (keter, chokmah, binah, daat, chesed, gevurah, tiferet, netzach, hod, yesod, malkuth, paradise):
        tail(g, lambda v, least=2: max(least, round(v * k)), k < 1)


# How far each piece of the streamer turns from how it hangs to trail out straight behind.
TRAILS = {'tail_streamer': (-34, 0, 0), 'streamer_1': (10, 0, 0), 'streamer_2': (26, 0, 0), 'streamer_3': (26, 0, 0),
          'tail_keter_plume': (-36, 0, 0), 'keter_1': (38, 0, 0), 'keter_2': (16, 0, 0), 'binah_fall_left': (84, 0, 0), 'binah_fall_right': (84, 0, 0), 'tail_malkuth_links': (-30, 0, 0), 'malkuth_2': (38, 0, 0)}
# What else hangs loose: how much of the swing each has, and how many ticks behind it is.
LOOSE = {'keter_1': (.6, 2), 'keter_2': (.9, 4), 'binah_fall_left': (.8, 2), 'binah_fall_right': (.8, 4), 'malkuth_1': (.5, 0), 'malkuth_2': (.9, 2), 'malkuth_3': (.7, 4), 'hod_1': (.4, 1), 'hod_2': (.4, 2), 'hod_3': (.4, 3)}


def streaming(t, seconds, much=9, trails=False):
    """The dragon's streamer, the wheat and whatever else hangs loose, each piece two ticks after the one before. trails: straight out behind, as in the air."""
    out = {}
    for i in range(4):
        name = 'tail_streamer' if i == 0 else f'streamer_{i}'
        out[name] = ((TRAILS[name][0] if trails else 0) + much * math.sin(2 * math.pi * (t - .1 * i) / seconds), much * .5 * math.sin(2 * math.pi * (t - .1 * i) / seconds + 1), 0)
    for name, (k, late) in LOOSE.items():
        a = 2 * math.pi * (t - .05 * late) / seconds
        out[name] = ((TRAILS.get(name, (0,))[0] if trails else 0) + much * k * math.sin(a), 0, much * k * .4 * math.sin(a + 1))
    if trails: out.update({name: TRAILS[name] for name in ('tail_keter_plume', 'tail_malkuth_links')})
    out['wheat_ear'] = (much * .7 * math.sin(2 * math.pi * (t - .2) / seconds), 0, 0)
    return out


MADE = []
