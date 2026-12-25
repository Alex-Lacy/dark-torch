"""A small workshop for creatures built from boxes: shape, skin and movements written once in Python, and out come the Java model,
the Java animations and both textures. Each creature is a file in tools/creatures. Run from the repository root:

    python3 tools/sculpt.py obelus        one creature
    python3 tools/sculpt.py               all of them

Shapes are Minecraft's own: 16 units to a block, y pointing down with the ground at 24, front at -z, its left at +x. Rotations are in
degrees. The Java files are written by this, so change the creature's file and not them.
"""
import importlib
import math
import random
import sys
from pathlib import Path

from PIL import Image

JAVA = Path('src/main/java/darktorch/client')
ART = Path('src/main/resources/assets/darktorch/textures/entity')
FACES = ('right', 'front', 'left', 'back', 'top', 'bottom')
HEAD = '// Written by tools/sculpt.py from tools/creatures/{}.py. Change that, not this.\n'


def hexes(s):
    return [tuple(bytes.fromhex(h)) for h in s.split()]


class Noise:
    """Smooth random values through space, so that a skin carries on over the edges of its boxes."""

    def __init__(self, seed):
        self.seed, self.at = seed, {}

    def _v(self, *p):
        if p not in self.at:
            self.at[p] = random.Random(f'{self.seed}{p}').random() * 2 - 1
        return self.at[p]

    def __call__(self, x, y, z, size=4.0):
        x, y, z = x / size, y / size, z / size
        i, j, k = math.floor(x), math.floor(y), math.floor(z)
        f, g, h = (t * t * (3 - 2 * t) for t in (x - i, y - j, z - k))
        v = 0
        for a in (0, 1):
            for b in (0, 1):
                for c in (0, 1):
                    v += self._v(i + a, j + b, k + c) * (f if a else 1 - f) * (g if b else 1 - g) * (h if c else 1 - h)
        return v


class Spot:
    """One pixel of a skin: which side of the box it's on, where on that side, where in the part, and some randomness."""
    __slots__ = 'face x y w h X Y Z r noise box'.split()

    @property
    def edge(self):
        return self.x in (0, self.w - 1) or self.y in (0, self.h - 1)

    @property
    def light(self):
        return {'top': 0.9, 'bottom': -1.5, 'front': 0.15, 'back': -0.25}.get(self.face, 0)

    @property
    def round(self):
        """Which pixel it is going round the box, for what runs on over the corners."""
        d = self.box['size'][2]
        w = self.box['size'][0]
        return {'right': 0, 'front': d, 'left': d + w, 'back': 2 * d + w}.get(self.face, 0) + self.x


def pick(ramp, t):
    return ramp[max(0, min(len(ramp) - 1, round(t)))]


# ---- What things are made of. Each takes its ramp, dark to light, and gives back a painter. ----

def clay(ramp, rough=1.0, base=None, fingers=0.5):
    """Handled clay: soft lumps, and the dents of fingers."""
    mid = (len(ramp) - 1) * 0.55 if base is None else base

    def at(s):
        t = mid + s.light + rough * s.noise(s.X, s.Y, s.Z, 5) + 0.6 * rough * s.noise(s.X + 40, s.Y, s.Z, 2)
        dent = s.noise(s.X * 0.6, s.Y * 1.8 + 90, s.Z * 0.6, 3)
        if dent > 0.62:
            t -= 1.2 * fingers
        if s.edge and s.r.random() < 0.3:
            t += 0.8
        return pick(ramp, t + s.r.uniform(-0.3, 0.3))
    return at


def iron(ramp, worn=1.0, rust=None, base=None):
    """Old iron: nearly flat, bright where it's rubbed, pitted, and rust in the hollows."""
    mid = (len(ramp) - 1) * 0.4 if base is None else base

    def at(s):
        n = s.noise(s.X, s.Y, s.Z, 3)
        t = mid + 0.8 * s.light + 0.7 * n
        if s.edge and s.face != 'bottom' and s.r.random() < 0.7:
            t += 1.5 * worn
        if s.r.random() < 0.04:
            t -= 1.4
        if rust and s.noise(s.X + 70, s.Y, s.Z, 4) > 0.42 and not (s.edge and s.r.random() < 0.6):
            return pick(rust, (len(rust) - 1) * (0.5 + 0.5 * n) + s.r.uniform(-0.4, 0.4))
        return pick(ramp, t + s.r.uniform(-0.25, 0.25))
    return at


def metal(ramp, base=None, shine=1.6, stain=None):
    """Gold, brass or bronze: dark in the hollows, with a hard band of light across it, and bright only there and on its edges."""
    mid = (len(ramp) - 1) * 0.42 if base is None else base

    def at(s):
        band = math.sin(s.Y * 0.8 + s.X * 0.25 + s.Z * 0.25 + 1.6 * s.noise(s.X, s.Y, s.Z, 7))
        t = mid + s.light + shine * max(0, band - 0.6) * 1.8 - 0.4 * max(0, -band) + 0.3 * s.noise(s.X, s.Y, s.Z, 4)
        if s.edge and s.face != 'bottom' and s.r.random() < 0.7:
            t += 1
        if stain and s.noise(s.X + 31, s.Y * 1.3, s.Z, 4) + (s.y / max(1, s.h)) * 0.25 > 0.62:
            return pick(stain, (len(stain) - 1) * 0.5 + s.light + s.r.uniform(-0.8, 0.8))
        return pick(ramp, t)
    return at


def cloth(ramp, base=None, folds=1.2, torn=0, fold=1.05, stain=None, down=1.6):
    """Hanging cloth: long folds that carry on round the corners, darker lower down, and a torn hem."""
    mid = (len(ramp) - 1) * 0.65 if base is None else base

    def at(s):
        if s.face in ('top', 'bottom'):
            return pick(ramp, mid + s.light + 0.6 * s.noise(s.X, s.Y, s.Z, 3))
        i = s.round
        if torn and s.y >= s.h - max(0, round(torn * (0.5 + 0.5 * math.sin(i * 0.9 + s.box['n'])) * (0.7 + 0.5 * s.noise(i, 0, s.box['n'], 1)))):
            return None
        f = math.sin(i * fold + s.box['n'] + 0.9 * math.sin((s.Y + 9) * 0.25)) + 0.5 * math.sin(i * 2.3 * fold + s.Y * 0.15)
        t = mid + folds * f - down * (s.y / max(1, s.h - 1)) ** 1.5 + s.r.uniform(-0.25, 0.25)
        if stain and s.noise(s.X, s.Y, s.Z, 5) + s.y / s.h * 0.7 > 0.75:
            return pick(stain, (len(stain) - 1) * 0.5 + 0.7 * f)
        return pick(ramp, t)
    return at


def fur(ramp, base=None, shag=1.3, ragged=0, wet=0):
    """Hair lying down the body: streaks, each a tone of its own, in locks."""
    mid = (len(ramp) - 1) * 0.55 if base is None else base

    def at(s):
        i = s.round if s.face not in ('top', 'bottom') else s.x + 50
        if ragged and s.face not in ('top', 'bottom') and s.y >= s.h - round(ragged * (0.5 + 0.5 * s.noise(i * 1.7, 0, s.box['n'] * 3, 1))):
            return None
        lock = s.noise(i * 1.6, s.y * 0.28, s.box['n'] * 7, 1.3)
        t = mid + s.light + shag * lock - wet * s.y / max(1, s.h) + 0.5 * s.noise(s.X, s.Y, s.Z, 6)
        if (s.y + int(3 * lock)) % 5 == 0:
            t -= 0.8
        return pick(ramp, t + s.r.uniform(-0.3, 0.3))
    return at


def skin(ramp, base=None, veins=None, warts=None, rough=0.7):
    """Bare skin: soft patches, veins under it or warts on it."""
    mid = (len(ramp) - 1) * 0.55 if base is None else base

    def at(s):
        t = mid + s.light + rough * s.noise(s.X, s.Y, s.Z, 6) + 0.5 * rough * s.noise(s.X, s.Y + 60, s.Z, 2.5)
        if veins and abs(s.noise(s.X, s.Y * 0.6, s.Z, 5.5)) < 0.055:
            return pick(veins, (len(veins) - 1) * 0.6 + s.light * 0.5)
        if warts:
            w = s.noise(s.X * 1.3 + 17, s.Y * 1.3, s.Z * 1.3, 1.9)
            if w > 0.52:
                return pick(warts, len(warts) - 1 if w > 0.66 else 0)
        return pick(ramp, t + s.r.uniform(-0.25, 0.25))
    return at


def horn(ramp, along='y', ring=3, base=None):
    """Horn, tusk or claw: ridges across it, lighter toward the tip."""
    mid = (len(ramp) - 1) * 0.5 if base is None else base

    def at(s):
        a = {'x': s.X, 'y': s.Y, 'z': s.Z}[along]
        ridge = (a + 0.7 * s.noise(s.X, s.Y, s.Z, 3)) % ring
        return pick(ramp, mid + s.light + (-1.1 if ridge < 1 else 0.4) + 0.5 * s.noise(s.X * 2, s.Y, s.Z * 2, 3))
    return at


def scales(ramp, w=3, h=2, base=None, gloss=1.0, along=False):
    """Rows of scales, each lit at its top and dark under its lip."""
    mid = (len(ramp) - 1) * 0.5 if base is None else base

    def at(s):
        i, j = (s.y, s.x) if along and s.face not in ('front', 'back') else (s.round if s.face not in ('top', 'bottom') else s.x, s.y)
        row = j // h
        c = (i + (row % 2) * (w // 2 + w % 2)) % w
        t = mid + s.light + 0.9 * s.noise(s.X, s.Y, s.Z, 5)
        t += gloss if j % h == 0 and c != 0 else -0.6 if j % h == h - 1 or c == 0 else 0
        return pick(ramp, t + s.r.uniform(-0.2, 0.2))
    return at


def shell(ramp, base=None, shine=2.2, pits=0.0, specks=None):
    """A beetle's or a crab's: dark and smooth, with one soft light that runs along its upper edge."""
    mid = (len(ramp) - 1) * 0.35 if base is None else base

    def at(s):
        t = mid + 0.8 * s.light + 0.5 * s.noise(s.X, s.Y, s.Z, 5)
        if s.face in ('right', 'left', 'front', 'back'):
            t += shine * max(0, 1 - abs(s.y - s.h * 0.22) / max(1.0, s.h * 0.16)) * 0.6 - 0.9 * s.y / max(1, s.h)
        elif s.face == 'top':
            t += shine * max(0, 1 - abs(s.x - s.w * 0.3) / max(1.0, s.w * 0.13)) * 0.7
        if pits and s.noise(s.X * 2.2, s.Y * 2.2, s.Z * 2.2, 1.7) > 1 - pits:
            t -= 1.4
        if specks and s.r.random() < 0.012:
            return specks
        return pick(ramp, t + s.r.uniform(-0.2, 0.2))
    return at


def stone(ramp, base=None, rough=1.0, cracks=0.0, courses=0):
    """Stone or plaster, with cracks, or laid in courses."""
    mid = (len(ramp) - 1) * 0.55 if base is None else base

    def at(s):
        t = mid + 0.8 * s.light + rough * 0.8 * s.noise(s.X, s.Y, s.Z, 4) + rough * s.r.uniform(-0.6, 0.6)
        if cracks and abs(s.noise(s.X, s.Y, s.Z, 7)) < 0.03 * cracks:
            t -= 2.4
        if courses and s.face not in ('top', 'bottom'):
            row = (s.y + 1) // courses
            if (s.y + 1) % courses == 0 or (s.round + (row % 2) * courses) % (2 * courses) == 0:
                t -= 1.5
        return pick(ramp, t)
    return at


def wood(ramp, along='y', base=None, planks=0):
    """Timber: grain along it, a knot here and there, and joints between planks."""
    mid = (len(ramp) - 1) * 0.55 if base is None else base

    def at(s):
        a, b = {'y': (s.Y, s.X + s.Z), 'x': (s.X, s.Y + s.Z), 'z': (s.Z, s.X + s.Y)}[along]
        t = mid + 0.8 * s.light + 1.0 * s.noise(b * 1.7, a * 0.14, 3, 1.2) + 0.4 * s.noise(a, b, 9, 5)
        if s.noise(b * 0.8, a * 0.5, 40, 2.6) > 0.72:
            t -= 1.6
        if planks and math.floor(b + 64) % planks == 0:
            t -= 1.6
        return pick(ramp, t + s.r.uniform(-0.2, 0.2))
    return at


def feathers(ramp, base=None, w=3, h=4, tips=None):
    """Feathers laid like tiles, with a pale or a dark tip to each."""
    mid = (len(ramp) - 1) * 0.5 if base is None else base

    def at(s):
        i, j = (s.round if s.face not in ('top', 'bottom') else s.x), s.y
        row = j // h
        c = (i + (row % 2) * (w // 2 + (w > 2))) % w
        t = mid + s.light + 0.9 * s.noise(i // w * 3, row * 3, s.box['n'], 2) + 0.4 * s.noise(s.X, s.Y, s.Z, 6)
        # Two wide, a feather is only a light edge and a dark one, staggered row by row.
        much = 0.5 if w < 3 else 1
        if c == w // 2:
            t += 0.6 * much
        if j % h == h - 1:
            if tips and c == w // 2:
                return pick(tips, len(tips) * 0.5 + s.light)
            t -= 1.3 * much
        if c == 0:
            t -= 0.5 * much
        return pick(ramp, t + s.r.uniform(-0.2, 0.2))
    return at


def flat(colour, spread=0):
    return lambda s: tuple(max(0, min(255, c + s.r.randint(-spread, spread))) for c in colour) if spread else colour


def lit(of):
    """The same, and it shines."""
    return lambda s: (c, True) if (c := of(s)) is not None else None


def ember(cool, hot, much=0.35, size=4):
    """Something dark with fire showing through its cracks. The fire shines."""
    def at(s):
        n = abs(s.noise(s.X, s.Y, s.Z, size)) + 0.4 * abs(s.noise(s.X + 20, s.Y, s.Z, size / 2))
        if n < much * 0.45:
            return pick(hot, (len(hot) - 1) * (1 - n / (much * 0.45))), True
        c = cool(s)
        return c
    return at


def ball(at, wide, high, deep, layers, mat, flat_=0.0):
    """Something round, in layers. at: its middle. flat_: how much of it is cut off at the bottom, 0 to 1."""
    x, y, z = at
    out = []
    low, top = 1 - 2 * flat_, -1
    for i in range(layers):
        a, b = top + (low - top) * i / layers, top + (low - top) * (i + 1) / layers
        k = math.sqrt(max(0.02, 1 - ((a + b) / 2) ** 2 * 0.94))
        y0, y1 = round(y + a * high / 2), round(y + b * high / 2)
        w, d = 2 * round(wide * k / 2), 2 * round(deep * k / 2)
        out.append((x - w / 2, y0, z - d / 2, w, y1 - y0, d, mat))
        # And round the other way, by filling what the corners leave.
        if w > 16 and d > 16:
            c = 2 * round(min(w, d) * 0.09)
            out[-1] = (x - w / 2 + c, y0, z - d / 2, w - 2 * c, y1 - y0, d, mat)
            out.append((x - w / 2, y0, z - d / 2 + c, w, y1 - y0, d - 2 * c, mat))
    return out


# ---- The creature ----

class Sculpt:
    def __init__(self, name, path, seed=0, note=''):
        """name: the Java class without Model. path: its texture, as floor/name."""
        self.name, self.path, self.seed, self.note = name, path, seed, note
        self.parts, self.moves, self.decals, self.count = {}, [], [], 0
        self.thin = 0  # keys that change nothing by more than this many degrees or units are left out

    def part(self, name, parent, at, *boxes, rot=(0, 0, 0)):
        """boxes: (x, y, z, w, h, d, material) with, if wanted, a dict of grow=, flip= or share= (boxes of one size that name the same thing share a skin)."""
        made = []
        for b in boxes:
            x, y, z, w, h, d, mat = b[:7]
            more = b[7] if len(b) > 7 else {}
            self.count += 1
            made.append({'at': (x, y, z), 'size': tuple(max(1, round(v)) for v in (w, h, d)), 'mat': mat, 'n': self.count, **more})
        assert name not in self.parts, name
        self.parts[name] = {'parent': parent, 'at': at, 'rot': rot, 'boxes': made}
        return name

    def both(self, name, parent, at, *boxes, rot=(0, 0, 0)):
        """The part and its mirror image: name_left as given, name_right across the middle. '{}' in the parent takes the side too."""
        for side, k in (('left', 1), ('right', -1)):
            mirrored = []
            for b in boxes:
                x, y, z, w, h, d = b[:6]
                mirrored.append((x if k > 0 else -x - w, y, z, w, h, d, *b[6:]))
            self.part(f'{name}_{side}', parent and parent.format(side), (at[0] * k, at[1], at[2]), *mirrored, rot=(rot[0], rot[1] * k, rot[2] * k))

    def paint(self, part, box, face, x, y, rows, colours, shines=''):
        """Draws a picture on one side of a box. '.' leaves what's there, '_' clears it, and letters in shines glow."""
        self.decals.append((part, box, face, x, y, rows, colours, shines))

    # ---- Movements ----

    def move(self, name, seconds, keys, loop=False, ends=False, begins=None):
        """keys: [(time, {part: (rx, ry, rz) or {'r':, 'p':, 's':}}), ...]. A part not named at a time is left to get there by itself.
        Unless it ends somewhere else, it comes back to how it stands. begins: another movement whose end this one starts from. p has y up."""
        tracks = {}
        first = self._end(begins) if begins else {}
        for (part, what), v in first.items():
            tracks[(part, what)] = [(0.0, *v)]
        for t, poses in keys:
            for part, pose in poses.items():
                assert part in self.parts, f'{self.name}.{name}: no part {part}'
                if not isinstance(pose, dict):
                    pose = {'r': pose}
                for what, v in pose.items():
                    tracks.setdefault((part, what), []).append((float(t), *v))
        for (part, what), ks in tracks.items():
            rest = (1, 1, 1) if what == 's' else (0, 0, 0)
            ks.sort(key=lambda k: k[0])
            if ks[0][0] > 0:
                ks.insert(0, (0.0, *(ks[-1][1:4] if loop and ks[-1][0] >= seconds else rest)))
            if loop and ks[-1][0] < seconds:
                ks.append((float(seconds), *ks[0][1:4]))
            elif not loop and not ends and ks[-1][0] < seconds:
                ks.append((float(seconds), *rest))
        self.moves.append((name, float(seconds), loop, tracks))

    # ---- Keeping it on the ground ----

    @staticmethod
    def _at(ks, t):
        """What a track gives at a time, read as the game reads it."""
        n = next((i for i, k in enumerate(ks) if t <= k[0]), len(ks))
        a = max(0, n - 1)
        b = min(len(ks) - 1, a + 1)
        f = 0 if a == b else min(1, max(0, (t - ks[a][0]) / max(1e-6, ks[b][0] - ks[a][0])))
        if len(ks[b]) > 4:
            return [p * (1 - f) + q * f for p, q in zip(ks[a][1:4], ks[b][1:4])]
        p0, p1, p2, p3 = (ks[i][1:4] for i in (max(0, a - 1), a, b, min(len(ks) - 1, b + 1)))
        return [0.5 * (2 * q + (r - o) * f + (2 * o - 5 * q + 4 * r - u) * f * f + (3 * q - o - 3 * r + u) * f ** 3) for o, q, r, u in zip(p0, p1, p2, p3)]

    def lowest(self, tracks, t, leave=()):
        """How far above the ground its lowest corner is, in units."""
        world, low = {None: ((0, 0, 0), ((1, 0, 0), (0, 1, 0), (0, 0, 1)))}, 1e9
        times = lambda m, v: tuple(sum(m[i][j] * v[j] for j in range(3)) for i in range(3))
        for n, p in self.parts.items():
            off = lambda what, rest: self._at(tracks[(n, what)], t) if (n, what) in tracks else rest
            (o, m), mv, r, sc = world[p['parent']], off('p', (0, 0, 0)), off('r', (0, 0, 0)), off('s', (1, 1, 1))
            x, y, z = (math.radians(a + b) for a, b in zip(p['rot'], r))
            cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
            own = ((cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx), (sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx), (-sy, cy * sx, cy * cx))
            own = tuple(tuple(a * k for a, k in zip(row, sc)) for row in own)
            at = times(m, (p['at'][0] + mv[0], p['at'][1] - mv[1], p['at'][2] + mv[2]))
            o = tuple(a + b for a, b in zip(o, at))
            m = tuple(tuple(sum(m[i][k] * own[k][j] for k in range(3)) for j in range(3)) for i in range(3))
            world[n] = (o, m)
            if n in leave or p['parent'] in leave:
                leave = (*leave, n)
                continue
            for b in p['boxes']:
                (bx, by, bz), (w, h, d) = b['at'], b['size']
                low = min(low, 24 - o[1] - max(m[1][0] * i + m[1][1] * j + m[1][2] * k for i in (bx, bx + w) for j in (by, by + h) for k in (bz, bz + d)))
        return low

    def settle(self, part='body', leave=(), but=(), stick=()):
        """Lifts the whole of it wherever a movement would put it through the ground, and in those named in stick lowers it too, so that it
        always touches. leave: parts that may go under. but: movements that may."""
        out = []
        for name, seconds, loop, tracks in self.moves:
            n = max(6, round(seconds / 0.05))
            ts = [seconds * i / n for i in range(n + 1)]
            need = [-self.lowest(tracks, t, leave) for t in ts]
            if name not in but and (max(need) > 0.5 or name in stick):
                was = tracks.get((part, 'p'))
                ks = []
                for t, up in zip(ts, need):
                    x, y, z = self._at(was, t) if was else (0, 0, 0)
                    ks.append((t, x, y + (up if name in stick else max(0, up)), z))
                tracks = {**tracks, (part, 'p'): ks}
            out.append((name, seconds, loop, tracks))
        self.moves = out

    def _end(self, name):
        for n, _, _, tracks in self.moves:
            if n == name:
                return {k: ks[-1][1:4] for k, ks in tracks.items()}
        raise KeyError(name)

    # ---- Skin ----

    def pack(self):
        boxes = [b for p in self.parts.values() for b in p['boxes']]
        for tw, th in ((64, 64), (128, 64), (128, 128), (256, 128), (256, 256), (512, 256), (512, 512), (1024, 512), (1024, 1024)):
            shelves, y, ok, shared = [], 0, True, {}
            for b in sorted(boxes, key=lambda b: -(b['size'][1] + b['size'][2])):
                w, h, d = b['size']
                if b.get('share') in shared:
                    b['uv'] = shared[b['share']]
                    continue
                bw, bh = 2 * (w + d), h + d
                for sh in shelves:
                    if bh <= sh[1] and sh[2] + bw <= tw:
                        b['uv'] = (sh[2], sh[0])
                        sh[2] += bw
                        break
                else:
                    if bw > tw or y + bh > th:
                        ok = False
                        break
                    b['uv'] = (0, y)
                    shelves.append([y, bh, bw])
                    y += bh
                if 'share' in b:
                    shared[b['share']] = b['uv']
            if ok:
                return tw, th
        raise ValueError(f'{self.name} has too much skin')

    @staticmethod
    def side(b, face):
        (u, v), (w, h, d) = b['uv'], b['size']
        return {'top': (u + d, v, w, d), 'bottom': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h),
                'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}[face]

    def draw(self):
        size = self.pack()
        body, glow = Image.new('RGBA', size), Image.new('RGBA', size)
        r, noise = random.Random(self.seed), Noise(self.seed)
        s = Spot()
        s.r, s.noise = r, noise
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
                            # Minecraft lays its right side from the back forward, its left from the front back.
                            s.X, s.Y, s.Z = {'right': (bx, by + y, bz + d - 1 - x), 'front': (bx + x, by + y, bz), 'left': (bx + w, by + y, bz + x),
                                             'back': (bx + w - 1 - x, by + y, bz + d), 'top': (bx + x, by, bz + d - 1 - y), 'bottom': (bx + x, by + h, bz + d - 1 - y)}[face]
                            self.dot(body, glow, x0 + x, y0 + y, b['mat'](s))
        for part, i, face, x, y, rows, colours, shines in self.decals:
            x0, y0, fw, fh = self.side(self.parts[part]['boxes'][i], face)
            for j, row in enumerate(rows):
                for k, ch in enumerate(row):
                    if ch == '.' or not (0 <= x + k < fw and 0 <= y + j < fh):
                        continue
                    self.dot(body, glow, x0 + x + k, y0 + y + j, None if ch == '_' else (colours[ch], ch in shines))
        out = ART / f'{self.path}.png'
        out.parent.mkdir(parents=True, exist_ok=True)
        body.save(out)
        glow.save(ART / f'{self.path}_glow.png')
        self.size = size

    @staticmethod
    def dot(body, glow, x, y, c):
        shines = False
        if c is not None and len(c) == 2:
            c, shines = c
        # What shines may shine in a colour of its own, for what the game lights only some of the time.
        shine = shines if isinstance(shines, tuple) else c
        body.putpixel((x, y), (0, 0, 0, 0) if c is None else (*c, 255))
        glow.putpixel((x, y), (*shine, 255) if shines else (0, 0, 0, 0))

    # ---- Java ----

    def model(self):
        f = lambda v: f'{v:g}F'
        rad = lambda a: f'{math.radians(a):.5g}F'
        out = [HEAD.format(self.file), 'package darktorch.client;\n\n']
        out += [f'import net.minecraft.client.model.{c};\n' for c in ('EntityModel', 'geom.ModelPart', 'geom.PartPose', 'geom.builders.CubeDeformation', 'geom.builders.CubeListBuilder', 'geom.builders.LayerDefinition', 'geom.builders.MeshDefinition', 'geom.builders.PartDefinition')
                if c != 'geom.builders.CubeDeformation' or any('grow' in b for p in self.parts.values() for b in p['boxes'])]
        out += ['import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;\n\n', f'/** {self.note} */\n' if self.note else '',
                f'public class {self.name}Model extends EntityModel<LivingEntityRenderState> {{\n    public {self.name}Model(ModelPart root) {{\n        super(root);\n    }}\n\n',
                '    public static LayerDefinition createBodyLayer() {\n        MeshDefinition mesh = new MeshDefinition();\n        PartDefinition root = mesh.getRoot();\n']
        parents = {p['parent'] for p in self.parts.values()}
        var = lambda n: ''.join(w if i == 0 else w.capitalize() for i, w in enumerate(n.split('_')))
        for n, p in self.parts.items():
            cubes = 'CubeListBuilder.create()' + ''.join('\n                        .texOffs({}, {}).addBox({}, {}, {}, {}, {}, {}{})'.format(*b['uv'], *map(f, b['at']), *map(f, b['size']), f', new CubeDeformation({f(b["grow"])})' if b.get('grow') else '') for b in p['boxes'])
            pose = f'PartPose.offset({", ".join(map(f, p["at"]))})' if not any(p['rot']) else f'PartPose.offsetAndRotation({", ".join(map(f, p["at"]))}, {", ".join(map(rad, p["rot"]))})'
            out.append('        ' + (f'PartDefinition {var(n)} = ' if n in parents else '') + f'{var(p["parent"]) if p["parent"] else "root"}.addOrReplaceChild("{n}",\n                {cubes},\n                {pose});\n')
        out.append(f'        return LayerDefinition.create(mesh, {self.size[0]}, {self.size[1]});\n    }}\n}}\n')
        return ''.join(out)

    def fewer(self, ks):
        """The keys of a track that can't be done without."""
        ks, was = list(ks), list(ks)
        gone = True
        while gone and len(ks) > 3:
            gone, i = False, 1
            while i < len(ks) - 1:
                less = ks[:i] + ks[i + 1:]
                # What's lost only shows between the two keys either side of this one's neighbours.
                a, b = ks[max(0, i - 2)][0], ks[min(len(ks) - 1, i + 2)][0]
                if all(max(abs(u - v) for u, v in zip(self._at(less, k[0]), k[1:4])) <= self.thin for k in was if a <= k[0] <= b):
                    ks, gone = less, True
                i += 1
        return ks

    def animations(self):
        kind = {'r': ('ROTATION', 'degreeVec'), 'p': ('POSITION', 'posVec'), 's': ('SCALE', 'scaleVec')}
        f = lambda v: f'{round(v, 3):g}F'
        out = [HEAD.format(self.file), 'package darktorch.client;\n\nimport net.minecraft.client.animation.AnimationChannel;\nimport net.minecraft.client.animation.AnimationDefinition;\n'
               'import net.minecraft.client.animation.Keyframe;\nimport net.minecraft.client.animation.KeyframeAnimations;\n\n', f'public final class {self.name}Animations {{\n    private {self.name}Animations() {{}}\n']
        many = sum(len(ks) for m in self.moves for ks in m[3].values()) > 3500
        for name, seconds, loop, tracks in self.moves:
            made = f'AnimationDefinition.Builder.withLength({f(seconds)}){".looping()" if loop else ""}'
            said = []
            for (part, what), ks in sorted(tracks.items()):
                # What doesn't change needs saying once.
                if all(max(abs(a - b) for a, b in zip(k[1:4], ks[0][1:4])) < 0.0005 for k in ks):
                    if what != 's' and max(map(abs, ks[0][1:4])) < 0.0005: continue
                    ks = ks[:1]
                elif self.thin and what != 's': ks = self.fewer(ks)
                target, vec = kind[what]
                keys = ',\n'.join('                    new Keyframe({}, KeyframeAnimations.{}({}, {}, {}), AnimationChannel.Interpolations.{})'.format(f(k[0]), vec, *map(f, k[1:4]), 'LINEAR' if len(k) > 4 else 'CATMULLROM') for k in ks)
                said.append((len(ks), f'            .addAnimation("{part}", new AnimationChannel(AnimationChannel.Targets.{target},\n{keys}))\n'))
            # Java only takes so much in one go, so a creature with a great many movements makes each in a method of its own, and a very long one in several.
            word = name.title().replace('_', '')
            if not many:
                out.append(f'\n    public static final AnimationDefinition {name} = {made}\n' + ''.join(s for _, s in said).rstrip('\n') + '\n            .build();\n')
            elif sum(n for n, _ in said) <= 1800:
                out.append(f'\n    public static final AnimationDefinition {name} = of{word}();\n\n    private static AnimationDefinition of{word}() {{\n        return {made}\n' + ''.join(s for _, s in said).rstrip('\n') + '\n            .build();\n    }\n')
            else:
                lots, n = [[]], 0
                for k, s in said:
                    if n + k > 1800: lots, n = lots + [[]], 0
                    lots[-1].append(s)
                    n += k
                out.append(f'\n    public static final AnimationDefinition {name} = of{word}();\n\n    private static AnimationDefinition of{word}() {{\n        AnimationDefinition.Builder made = {made};\n' + ''.join(f'        of{word}{i}(made);\n' for i in range(len(lots))) + '        return made.build();\n    }\n')
                out += [f'\n    private static void of{word}{i}(AnimationDefinition.Builder made) {{\n        made\n' + ''.join(lot).rstrip('\n') + ';\n    }\n' for i, lot in enumerate(lots)]
        return ''.join(out) + '}\n'

    def write(self, file):
        self.file = file
        self.draw()
        (JAVA / f'{self.name}Model.java').write_text(self.model())
        if self.moves:
            (JAVA / f'{self.name}Animations.java').write_text(self.animations())
        print(f'{self.name}: {self.count} boxes, {self.size[0]} x {self.size[1]}, {len(self.moves)} movements')


def around(seconds, reach, steps=4, late=0.0, middle=(0, 0, 0)):
    """The keys of a swing to and fro, or round if reach has a different beat for each way: [(time, x, y, z)], for a loop."""
    ks = []
    for i in range(steps + 1):
        a = 2 * math.pi * (i / steps - late)
        ks.append((seconds * i / steps, *(m + r * math.sin(a) for m, r in zip(middle, reach))))
    return ks


def loops(seconds, **tracks):
    """A loop's keys from whole tracks: part=keys turns it, part__p=keys moves it, part__s=keys sizes it."""
    keys = []
    for name, ks in tracks.items():
        part, _, what = name.partition('__')
        for t, *v in ks:
            keys.append((t, {part: {what or 'r': tuple(v)}}))
    return keys


if __name__ == '__main__':
    sys.path.insert(0, 'tools')
    names = sys.argv[1:] or sorted(p.stem for p in Path('tools/creatures').glob('*.py') if p.stem != '__init__')
    for n in names:
        m = importlib.import_module(f'creatures.{n}')
        for made in m.MADE:
            made.write(n)
