"""The loft's egg, and the basket it's carried in. The shell is hollow and in two halves with a cap, so that it can open. Its overlays (the
colour that climbs it, its cracks, the shape on its cap) are skins of their own with the same layout, drawn over the plain one.
First-draft art by Opus: needs Astra review."""
from sculpt import *

SHELL = hexes('a89a7c c2b594 d8cdb0 e5dcc5 ede6d2 f7f2e4')
INSIDE = hexes('241a14 33261d 4a392b 6b5a45 8d7b61')
EDGE = tuple(bytes.fromhex('6b5a45'))
CRACK, CHIP = tuple(bytes.fromhex('3a2e26')), tuple(bytes.fromhex('fbf6e8'))
FRECKLE = hexes('cdbd98 bba982')
WICKER = hexes('3d2814 5a3d20 74502b 8a6136 a57a48 bd935c')
RIM = hexes('7a5630 a27a44 c79a5b ddb679')
STRAW = hexes('7d5f28 a5833c c6a553 dfc278 efdca0')
LEATHER = hexes('321d12 4b2d1b 684127 835636')
BRASS = hexes('6e4f1c a87c2e d9b155')
DYE = hexes('5c2a20 7d3b2a 96503a')

# What is being drawn just now: 'plain', ('fill', rows), ('crack', stage), ('kept', shape) or ('too', shape).
NOW = ['plain']

# The crack all the way round: its upper row at each step, from the back's right corner past the left side, the front and the right side.
ZIGZAG = [-4, -5, -6, -7, -6, -5, -6, -7, -8, -9, -8, -7, -6, -7, -8, -7, -6, -5, -4, -5, -6, -7, -8, -9, -8, -7, -6, -5, -6, -7, -8, -7, -6, -5, -4, -5, -6, -7, -6, -5]
# One texel wide, off the main one: (step round, row).
HAIRS = {(3, -8), (3, -9), (6, -4), (7, -3), (13, -4), (12, -3), (18, -2), (22, -5), (23, -4), (28, -4), (33, -8), (33, -9), (37, -4), (36, -3)}

KEPT = {
    'ring': ['..####..', '.######.', '##....##', '##....##', '##....##', '##....##', '.######.', '..####..'],
    'tuft': ['...##...', '...##...', '..####..', '.######.', '.######.', '.######.', '..####..', '........'],
    # A quill: a broad vane, lighter on one side of its shaft than on the other, with one split, and a bare end.
    'feather': ['....###.', '..######', '.#######', '.#..###.', '.######.', '..###...', '.##.....', '##......'],
    'tail': ['##....##', '##....##', '###..###', '.##..##.', '.######.', '..####..', '...##...', '...##...'],
}

# The second mark an egg keeps, smaller, on the shoulder of each side of it: two rows on the cap and three on the shell.
KEPT_TOO = {
    'ring': ['.####.', '##..##', '#....#', '##..##', '.####.'],
    'tuft': ['..##..', '.####.', '######', '######', '.####.'],
    'feather': ['..###.', '.#####', '.####.', '.##...', '#.....'],
    'tail': ['##..##', '##..##', '.####.', '..##..', '..##..'],
}


def step(face, X, Z):
    """How far round the shell, 0 to 39, starting at the back's right corner."""
    k = max(-5, min(4, X)), max(-5, min(4, Z))
    return {'back': k[0] + 5, 'left': 14 - k[1], 'front': 24 - k[0], 'right': 35 + k[1]}[face]


def shell(dx=0, inner=(), cap=False):
    """inner: the sides of the box that face into the egg. dx: where the part stands."""
    def at(s):
        X, Y, Z = round(s.X + dx), round(s.Y), round(s.Z)
        now = NOW[0]
        side = s.face not in ('top', 'bottom')
        inside = s.face in inner or (cap and s.face == 'bottom' and s.box['size'][0] == 8)
        rim = side is False and s.face == 'top' and not cap and s.box['size'][1] == 7
        if now[0] == 'too':
            rows = KEPT_TOO[now[1]]
            if inside: return None
            if side: u, j = step(s.face, X, Z) % 10 - 2, Y + 11
            elif rim and (Z in (-5, 4) or X in (-5, 4)): u, j = step('front' if Z == -5 else 'back' if Z == 4 else 'right' if X == -5 else 'left', X, Z) % 10 - 2, 2
            else: return None
            if not (0 <= u < 6 and 0 <= j < 5) or rows[j][u] != '#': return None
            return DYE[0] if j == 4 or rows[j + 1][u] != '#' else DYE[1]
        if inside or rim:
            if now != 'plain':
                return None
            if rim:
                return SHELL[3]
            if cap:
                return EDGE if s.edge else pick(INSIDE, 1.4 + 0.8 * s.noise(X, Y, Z, 2))
            return EDGE if Y == -9 else pick(INSIDE, 2.4 + (-5 - Y) * 0.35 + 0.5 * s.noise(X, Y, Z, 2)) if side else INSIDE[0]
        u = step(s.face, X, Z) if side else 0
        if now == 'plain':
            t = 4.1
            if side:
                corner = 5 - abs((u % 10) - 4.5)
                t -= 0.8 if corner < 1 else 0.3 if corner < 2 else 0
                t += {-12: 0.7, -11: 0.6, -10: 0.2, -9: 0.6, -8: 0.6, -7: 0.3, -4: -0.3, -3: -0.8, -2: -1.4, -1: -2.4}.get(Y, 0)
                t += -0.35 if s.face == 'right' else 0
            else:
                t += 0.7 if s.face == 'top' else -2.6
                if s.face == 'top' and s.edge: t -= 0.5
            t += 0.35 * s.noise(X, Y, Z, 4)
            f = s.noise(X * 1.9 + 11, Y * 1.9, Z * 1.9, 1.5)
            if side and f > 0.6: return FRECKLE[f > 0.7]
            return pick(SHELL, t)
        kind, which = now
        if kind == 'fill':
            if cap: return None
            if not side: return (216, 214, 210) if s.face == 'bottom' and which else None
            top = -which + (0, -1, -1, 0, 0, 0, 1, 1, 0, 0)[u % 10]
            if Y < top: return None
            c = 246 - (12 if (u // 2 + Y // 2) % 2 else 0) - {-3: 8, -2: 16, -1: 34}.get(Y, 0) - (12 if u % 10 in (0, 9) else 0)
            return (255, 255, 255) if Y == top else (c, c, c)
        if kind == 'crack':
            if cap:
                if which < 3 or not side: return None
                return CRACK if (u * 7) % 5 < 2 and Y == -10 else None
            if not side or Y < -9: return None
            if which == 1 and not (s.face == 'back'): return None
            # The hole that the lifted plate leaves.
            if which >= 2 and s.face == 'back' and -2 <= X <= 1 and -8 <= Y <= -5:
                return INSIDE[0] if -1 <= X <= 0 or -7 <= Y <= -6 else CRACK
            if which == 3 and s.face in ('front', 'back') and X in (-1, 0) and (X == 0) == ((Y // 2) % 2 == 0): return CRACK
            z = ZIGZAG[u]
            if Y in (z, z + 1): return CRACK
            if (u, Y) in HAIRS and (which > 1 or Y > -5): return CRACK
            return CHIP if Y == z + 2 and Y > -7 else None
        if kind == 'kept':
            if not cap or s.face != 'top': return None
            rows = KEPT[which]
            i, j = Z + 4, X + 4
            if rows[i][j] != '#': return None
            if which == 'feather': return DYE[0] if i + j > 7 or i > 5 else (176, 98, 72) if i + j < 7 else DYE[1]
            low = i == 7 or rows[i + 1][j] != '#'
            high = i == 0 or rows[i - 1][j] != '#'
            return DYE[0] if low else DYE[2] if high else DYE[1]
    return at


def plain_only(mat):
    """Not on any of the overlays."""
    return lambda s: mat(s) if NOW[0] == 'plain' else None


def wicker(s):
    if s.face == 'bottom': return pick(WICKER, 1)
    j = s.y // 2
    # Each strand goes over one stake and under the next.
    hump = ((s.round if s.face != 'top' else s.x) + 2 * (j % 2) + s.box['n']) % 4
    return pick(WICKER, (1.1, 3.0, 3.7, 2.4)[hump] + (0.6 if s.y % 2 == 0 else -0.6) + {'right': -0.3}.get(s.face, 0) - 0.2 * j)


def rim(s):
    i = s.round if s.face not in ('top', 'bottom') else s.x + s.y
    return pick(RIM, (0.4 if (i + s.y) % 4 == 0 else 2.1 if (i + s.y) % 4 == 2 else 1.7) + (0.7 if s.face == 'top' else -0.9 if s.face == 'bottom' else 0))


def straw(s):
    i, j = (s.x, s.y) if s.face in ('top', 'bottom') else (s.round, s.y)
    lay = (i + 2 * j) % 5 if s.noise(s.X, 0, s.Z, 3) > 0 else (2 * i - j) % 5
    return pick(STRAW, (1.0, 2.2, 3.0, 2.4, 3.6)[lay] - (0.9 if s.face != 'top' else 0))


def leather(s):
    return pick(LEATHER, 1.7 + 0.6 * s.light - (0.7 if s.x == s.w - 1 else 0) + 0.4 * s.noise(s.X, s.Y, s.Z, 3))


class Shell(Sculpt):
    """Draws its overlays as well, and nothing that shines."""

    def draw(self):
        for now, name in [('plain', 'egg'), *((('fill', n), f'egg_fill{n}') for n in range(1, 7)), *((('crack', n), f'egg_crack{n}') for n in (1, 2, 3)), *((('kept', k), f'egg_kept_{k}') for k in KEPT), *((('too', k), f'egg_also_{k}') for k in KEPT_TOO)]:
            NOW[0] = now
            self.path = f'garden/fledge/garden_fledge_{name}'
            eye = self.decals
            if now != 'plain': self.decals = []
            super().draw()
            self.decals = eye
            (ART / f'{self.path}_glow.png').unlink()
        NOW[0] = 'plain'


def make():
    e = Shell('FledgeEgg', 'garden/fledge/garden_fledge_egg', seed=77, note='An egg from the loft, and the basket it rides in on somebody\'s back.')
    p = plain_only
    # The back is the side it cracks on. It stands on the ground until RIDE lifts it into the basket.
    e.part('egg', None, (0, 24, 0))
    for q, k in (('left', 1), ('right', -1)):
        x = lambda a, w: a if k > 0 else -a - w
        m = lambda *inner: shell(4 * k, inner)
        into = 'right' if k > 0 else 'left'
        e.part(f'shell_{q}', 'egg', (4 * k, 0, 0),
               (x(0, 1), -9, -5, 1, 7, 10, m(into)),
               (x(-4, 4), -9, -5, 4, 7, 1, m('back', into)), (x(-4, 4), -9, 4, 4, 7, 1, m('front', into)),
               (x(-4, 4), -2, -4, 4, 2, 8, m('top', into)))
    e.part('egg_cap', 'egg', (0, -9, 0), (-4, -2, -4, 8, 2, 8, None), (-2, -3, -2, 4, 1, 4, None))
    capped = shell(0, cap=True)
    def cap(s):
        # The cap's own middle is at the top of the shell.
        was, s.Y = s.Y, s.Y - 9
        c = capped(s)
        s.Y = was
        return c
    for b in e.parts['egg_cap']['boxes']: b['mat'] = cap
    e.part('plate', 'egg', (0, -8, 5), (-2, 0, 0, 4, 4, 1, p(lambda s: EDGE if s.face not in ('back', 'front') else INSIDE[3] if s.face == 'front' else SHELL[2] if s.edge and s.y == 3 else SHELL[4])), rot=(24, 0, 0))
    # It waits just inside the shell, where it can't be seen, and PEEP brings it to the crack.
    e.part('eye', 'egg', (0, -6.5, 3.4), (-2, -1.5, -0.5, 4, 3, 1, p(flat(INSIDE[0]))))
    e.paint('eye', 0, 'back', 0, 0, ['dood', 'okwo', 'okko'], {'d': INSIDE[0], 'o': (240, 200, 104), 'k': (16, 12, 12), 'w': (255, 255, 255)})

    e.part('basket', None, (0, 18, 3),
           (-7, 2, 1, 14, 3, 9, p(wicker)), (-6, 5, 2, 12, 1, 7, p(wicker)), (-7, 1, 1, 14, 1, 9, p(straw)),
           (-8, 0, 0, 16, 2, 1, p(rim)), (-8, 0, 10, 16, 2, 1, p(rim)), (-8, 0, 1, 1, 2, 9, p(rim)), (7, 0, 1, 1, 2, 9, p(rim)))
    for i, (x, y, z, w, d, r) in enumerate(((-6.4, 1, 9.4, 1, 3, (38, -14, 0)), (2.6, 1.2, 9.6, 1, 4, (30, 10, 8)), (6.6, 1, 6, 4, 1, (0, 0, 28)), (-6.8, 1.2, 4, 3, 1, (0, 8, -34)))):
        e.part(f'straw_{i + 1}', 'basket', (x, y, z), (0 if w == 1 or x > 0 else -w, -1.2, 0, w, 1, d, p(straw)), rot=r)
    e.part('straps', None, (0, 13, 0), *[b for x in (-4, 2) for b in (
        (x, -0.7, -3.2, 2, 1, 7, p(leather)), (x, 0.3, -3.2, 2, 10, 1, p(leather)), (x, 0.3, 2.3, 2, 6, 1, p(leather)))],
        (-2, 4, -3.1, 4, 2, 1, p(leather)), (-1, 3.5, -3.5, 2, 3, 1, p(lambda s: BRASS[0] if not s.edge else pick(BRASS, 2 - (s.y > 1)))))
    moves(e)
    return e


def rocks(reach, up=0.0, at=0.0, beat=0.2):
    """To one side, to the other, and still, leaning on the edge of its foot."""
    low = 4 * math.sin(math.radians(reach))
    k = lambda n, a, y: (at + n * beat, {'egg': {'r': (0, 0, a), 'p': (0, y, 0)}})
    if not up: return [k(0, 0, 0), k(1, reach, low), k(2, 0, 0), k(3, -reach, low), k(4, 0, 0)]
    return [k(0, 0, 0), k(0.8, reach, low), k(1.6, 0, 0.2), k(2.4, -reach, low), k(3, -reach * 0.3, up), k(4, 0, 0), k(4.3, 2, 0.14), k(4.6, 0, 0)]


def tap(at=0.0, k=1.0):
    n = lambda *v: tuple(v) + (1,)
    return [(at, {'egg': {'r': n(0, 0, 0), 'p': n(0, 0, 0)}, 'egg_cap': {'p': n(0, 0, 0)}}), (at + 0.05, {'egg': {'r': n(-3.5 * k, 0, 1.5 * k), 'p': n(0, 0.3 * k, 0)}, 'egg_cap': {'p': n(0, 0.5 * k, 0)}}),
            (at + 0.12, {'egg': {'r': n(1.2 * k, 0, -0.6 * k), 'p': n(0, 0.1, 0)}, 'egg_cap': {'p': n(0, 0, 0)}}), (at + 0.2, {'egg': {'r': n(0, 0, 0), 'p': n(0, 0, 0)}, 'egg_cap': {'p': n(0, 0, 0)}})]


def lift(at=0.0):
    n = lambda *v: tuple(v) + (1,)
    return [(at, {'egg_cap': {'r': n(0, 0, 0), 'p': n(0, 0, 0)}, 'eye': {'s': n(1, 1, 1)}}), (at + 0.01, {'eye': {'s': n(0, 0, 0)}}),
            (at + 0.1, {'egg_cap': {'r': n(29, 0, 3), 'p': n(0, 4.4, -1)}}), (at + 0.15, {'egg_cap': {'r': n(25, 0, 2), 'p': n(0, 4, -1)}})]


def fall(at=0.0):
    """The halves go over to its two sides and the cap comes down on one of them, since behind it there may be a wall."""
    n = lambda *v: tuple(v) + (1,)
    keys = [(at, {'egg_cap': {'r': n(25, 0, 2), 'p': n(0, 4, -1)}, 'plate': {'r': n(0, 0, 0), 'p': n(0, 0, 0), 's': n(1, 1, 1)}, 'eye': {'s': n(0, 0, 0)}}),
            (at + 0.2, {'egg_cap': {'r': n(20, 20, 50), 'p': n(6.5, 4.5, 0)}, 'plate': {'r': n(30, 0, 40), 'p': n(0, -2, 4)}}),
            (at + 0.4, {'egg_cap': {'r': n(4, 24, 14), 'p': n(10.5, -3, 0)}, 'plate': {'r': n(72, 24, 0), 'p': n(-1, -5.6, -2)}})]
    for q, k in (('left', 1), ('right', -1)):
        a = lambda deg, out, y: {f'shell_{q}': {'r': n(0, 0, deg * k), 'p': n(out * k, y, 0)}}
        keys += [(at, a(0, 0, 0)), (at + 0.1, a(12, 0.3, 0.2)), (at + 0.25, a(58, 1.4, 0.9)), (at + 0.32, a(90, 2, 1)), (at + 0.36, a(82, 2, 1)), (at + 0.4, a(90, 2, 1))]
    return keys


def moves(e):
    n = lambda *v: tuple(v) + (1,)
    e.move('WOBBLE_SMALL', 1.6, rocks(6, beat=0.25))
    e.move('WOBBLE_BIG', 1.5, rocks(12, 1, beat=0.174))
    e.move('TAP', 0.2, tap())
    e.move('CAP_LIFT', 0.15, lift(), ends=True)
    e.move('SHELL_FALL', 0.4, fall(), ends=True)
    # The shell's part of a whole hatching, tick for tick, so that one start is enough.
    h = lambda t: t / 20
    e.move('HATCH', 7.9, rocks(6, beat=0.25) + rocks(12, 1, h(32), 0.174) + tap(h(62), 0.8) + tap(h(72)) + tap(h(78), 1.3) + lift(h(84)) + fall(h(150)), ends=True)
    # The eye comes to the crack, looks one way, blinks, looks the other, blinks and goes.
    look = lambda t, x, open_, z=1.18: (t, {'eye': {'p': n(x, 0, z), 's': n(1, open_, 1)}})
    e.move('PEEP', 2.4, [look(0, 0, 0.1, 0), look(0.1, 0, 0.1), look(0.25, 0, 1), look(0.6, 0, 1), look(0.7, -0.8, 1), look(1.05, -0.8, 1), look(1.1, -0.8, 0.1), look(1.2, -0.8, 1), look(1.35, 0.8, 1), look(1.8, 0.8, 1), look(1.9, 0, 1),
                         look(1.95, 0, 0.1), look(2.05, 0, 1), look(2.25, 0, 0.1), look(2.35, 0, 0.1, 0), look(2.4, 0, 1, 0),
                         *[(t, {'plate': {'r': n(a, 0, 0)}}) for t, a in ((0, 0), (0.2, 62), (2.15, 62), (2.35, 0))]])
    e.move('TURN', 0.5, [(0, {'egg': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (0.12, {'egg': {'r': (0, 12, 0), 'p': (0, 1, 0)}}), (0.36, {'egg': {'r': (0, 94, 0), 'p': (0, 0.6, 0)}}), (0.5, {'egg': {'r': (0, 90, 0), 'p': (0, 0, 0)}})], ends=True)
    # Up into the basket and a little smaller, and swaying there.
    at, small = (-2.7, 2.8, 8.5), (0.85, 0.85, 0.85)
    e.move('RIDE', 2.4, [(t, {'egg': {'p': at, 's': small, 'r': (1.2 * b, 0, 1.8 * a)}, 'basket': (0.8 * b, 0, 1.1 * c)}) for t, a, b, c in ((0, 0, 0.6, 0.7), (0.6, 1, 0, 1), (1.2, 0, -0.6, -0.7), (1.8, -1, 0, -1), (2.4, 0, 0.6, 0.7))], loop=True)
    # After its carrier has died: held, not played.
    e.move('CAP_ASKEW', 1.0, [(t, {'egg_cap': {'r': (0, 0, 12), 'p': (0.9, 0.85, 0)}}) for t in (0, 1)], loop=True)


MADE = [make()]
