"""The Lamp-eater: a pale furred moth eleven blocks across, with something looking out of its wings."""
from sculpt import *

FUR = hexes('4a4640 6b655b 8d8678 aea695 cbc3b0 e2dccb f3efe2')
WING = hexes('3f3b38 5b554e 7a7266 9a9181 b9b09c d4ccb8 e8e2d2')
RUST = hexes('43261b 673a26 8d5736 b07a50')
DARK = hexes('0b0a0c 17151a 26232b')
EYE = [(66, 74, 96), (128, 146, 178), (206, 222, 240), (250, 252, 255)]
veil = Noise(9)

# Where each wing starts and how far it runs, in units: (along the wing from the body, down its depth).
FORE, HIND = 84, 58


def wing(long, deep, off, eye=None):
    """Bands that run round the shoulder like the rings of a tree, veins out to the edge, and a bitten hem. off: where the box starts along the wing."""
    def at(p):
        if p.face not in ('top', 'bottom'): return pick(WING, 2 + p.r.uniform(-1, 1))
        u = p.x if p.box['at'][0] >= 0 else p.w - 1 - p.x
        u += off
        v = p.y if p.face == 'top' else p.h - 1 - p.y
        n = 3 * veil(u, 0, v, 9)
        edge = long * (1 - 0.32 * ((v - deep * 0.3) / deep) ** 2) - 3 * abs(math.sin(v * 0.42)) + n * 0.6
        hem = deep * (0.62 + 0.38 * math.sin(min(1.0, u / long + 0.25) * math.pi)) - 2.5 * abs(math.sin(u * 0.33)) + n * 0.5
        if u > edge or v > hem: return None
        near = min(edge - u, (hem - v) * 1.1)
        if eye:
            (cx, cy), r = eye, 23
            d = math.hypot(u - cx, (v - cy) * 1.12)
            if d < r:
                if d < 7: return EYE[3] if math.hypot(u - cx + 3, v - cy + 3) < 2.4 else DARK[0]
                if d < 9: return DARK[1]
                if d < 14: return EYE[1 if (u + v) % 3 else 2]
                if d < 16: return EYE[0]
                if d < 19: return pick(RUST, 2.4 + n * 0.3)
                return DARK[2]
        if near < 2: return pick(WING, 5.4)
        if near < 5: return pick(RUST, 1.4 + n * 0.3)
        ring = (math.hypot(u, v * 0.9) + n) / 9.5
        k = ring % 3
        c = pick(WING, 4.3 + n * 0.35 + (0.9 if k < 1.2 else 0) - (1.5 if 2.2 < k < 2.6 else 0) + p.r.uniform(-0.3, 0.3))
        if 2.6 <= k < 2.85: c = pick(RUST, 2.6)
        # Veins, fanned out from the shoulder.
        a = math.degrees(math.atan2(v, u + 4))
        if abs(a % 13 - 6.5) < 28 / (math.hypot(u, v) + 6): c = pick(WING, 2.4)
        return c
    return at


hair = fur(FUR, shag=1.6, base=4)
s = Sculpt('LampEater', 'yesod/lamp_eater', seed=61, note='A moth eleven blocks across.')
# It hangs three blocks up, so that its wings have somewhere to go.
s.part('body', None, (0, -24, 0))
s.part('chest', 'body', (0, 0, 0), (-9, -9, -14, 18, 17, 24, hair), (-11, -6, -10, 22, 12, 17, hair), (-7, -11, -9, 14, 4, 16, hair), (-6, 7, -9, 12, 3, 15, hair))
s.part('ruff', 'chest', (0, -1, -13), (-12, -10, -3, 24, 19, 6, fur(FUR, shag=2, base=5, ragged=4)), (-10, -12, -1, 20, 23, 5, fur(FUR, shag=2, base=4.4, ragged=4)))
s.part('head', 'chest', (0, -1, -16), (-6, -6, -9, 12, 11, 9, hair), (-4, 3, -10, 8, 4, 6, hair))
for side, k in (('left', 1), ('right', -1)):
    s.part(f'eye_{side}', 'head', (6 * k, -1, -5), (-2.5, -4, -4, 5, 8, 7, shell(DARK + [(60, 58, 74)])))
    # Feathered feelers, like combs.
    s.part(f'feeler_{side}', 'head', (3 * k, -5, -7), *[(-0.5, -24, -1, 1, 24, 1, flat(FUR[1]))], *[(0 if k > 0 else -5 + abs(i - 5) * 0.4, -3 - i * 2, -0.5, max(1, 5 - abs(i - 5) * 0.5), 1, 1, flat(FUR[3])) for i in range(11)], *[(-4 + abs(i - 5) * 0.4 if k > 0 else 0, -4 - i * 2, -0.5, max(1, 4 - abs(i - 5) * 0.5), 1, 1, flat(FUR[2])) for i in range(10)], rot=(38, 0, 26 * k))
    for i in range(3):
        s.part(f'leg_{i}_{side}', 'chest', (6 * k, 7, -8 + i * 7), (-1.5, 0, -1.5, 3, 13, 3, hair), rot=(-22 + i * 24, 0, -34 * k))
        s.part(f'shin_{i}_{side}', f'leg_{i}_{side}', (0, 12, 0), (-0.5, 0, -0.5, 1, 15, 1, flat(FUR[1])), (-1, 14, -1.5, 2, 1, 3, flat(FUR[0])), rot=(0, 0, 58 * k))
    x = lambda a, w: a if k > 0 else -a - w
    s.part(f'wing_{side}', 'chest', (8 * k, -7, -8), (x(0, 44), -0.5, -18, 44, 1, 58, wing(FORE, 58, 0)), (x(0, 42), -1.5, -18, 42, 2, 3, flat(FUR[2])), rot=(0, 0, 0))
    s.part(f'tip_{side}', f'wing_{side}', (43 * k, 0, 0), (x(0, 42), -0.5, -18, 42, 1, 58, wing(FORE, 58, 43)), (x(0, 30), -1.5, -18, 30, 2, 2, flat(FUR[2])))
    s.part(f'hind_{side}', 'chest', (7 * k, -5, 6), (x(0, 58), -0.5, -12, 58, 1, 56, wing(HIND, 56, 0, eye=(31, 28))), rot=(0, 0, 0))
s.part('belly', 'body', (0, 0, 9), (-8, -7, 0, 16, 14, 13, hair), (-7, -8, 1, 14, 16, 11, hair))
s.part('tail', 'belly', (0, 0, 12), (-7, -6, 0, 14, 12, 12, hair), (-5, -5, 11, 10, 10, 8, hair), (-3, -3, 18, 6, 6, 5, fur(FUR, shag=2, base=5, ragged=2)))
# The tongue is wound up under its chin.
s.part('tongue', 'head', (0, 6, -8), (-1, -1, -1, 2, 7, 2, flat(RUST[1])), rot=(-40, 0, 0))
for i in range(1, 7): s.part(f'tongue_{i}', 'tongue' if i == 1 else f'tongue_{i - 1}', (0, 5.5, 0), (-0.5 if i > 3 else -1, 0, -0.5 if i > 3 else -1, 1 if i > 3 else 2, 7, 1 if i > 3 else 2, flat(RUST[2 if i % 2 else 1])), rot=(-76, 0, 0))


def tongue(a, first=0): return {'tongue': (first + 40, 0, 0), **{f'tongue_{i}': (a + 76, 0, 0) for i in range(1, 7)}}


def wings(up, tip=None, hind=None, back=0, spread=0):
    """up: how far they're raised. back: how far the great wings are swept over the small ones; spread: swept forward, off them."""
    tip, hind = up * 0.5 if tip is None else tip, up * 0.85 if hind is None else hind
    out = {}
    for side, k in (('left', 1), ('right', -1)):
        out |= {f'wing_{side}': (0, (spread - back) * k, -up * k), f'tip_{side}': (0, 0, -tip * k), f'hind_{side}': (0, (-back * 0.6 - 8) * k, -hind * k)}
    return out


curl = tongue(-76, -40)
s.move('IDLE', 2, [(0, {**wings(34), **curl, 'body': {'p': (0, -1, 0)}}), (0.45, {**wings(4, -14, 2), 'body': {'p': (0, 2, 0)}}), (0.9, {**wings(-26, -4, -20), 'body': {'p': (0, 4, 0)}, 'tail': (6, 0, 0)}), (1.3, {**wings(-4, 24, 0), 'body': {'p': (0, 1, 0)}}), (2, {**wings(34), **curl, 'body': {'p': (0, -1, 0)}, 'tail': (0, 0, 0)})], loop=True)
s.move('MOVE', 1.1, [(0, {**wings(46), **curl, 'body': {'r': (8, 0, 0), 'p': (0, -2, 0)}}), (0.24, {**wings(6, -24, 4), 'body': {'r': (4, 0, 0), 'p': (0, 3, 0)}}), (0.48, {**wings(-38, -8, -28), 'body': {'r': (12, 0, 0), 'p': (0, 6, 0)}}), (0.75, {**wings(-6, 34, 0), 'body': {'r': (10, 0, 0), 'p': (0, 1, 0)}}), (1.1, {**wings(46), **curl, 'body': {'r': (8, 0, 0), 'p': (0, -2, 0)}})], loop=True)
bank = lambda y: {'r': (0, 0, 74), 'p': (0, y, 0)}
# On edge, one wing to the ground and one to the sky, and round.
s.move('SPIRAL', 2.4, [(0, {**wings(12), **curl, 'body': bank(24), 'head': (0, -24, 0)}), (0.6, {**wings(-6, -12), 'body': bank(27)}), (1.2, {**wings(-16, 4), 'body': bank(25)}), (1.8, {**wings(4, 16), 'body': bank(22)}), (2.4, {**wings(12), **curl, 'body': bank(24), 'head': (0, -24, 0)})], loop=True)
s.move('DUST', 2, [(0, {**wings(30), **curl}), (0.4, {**wings(62, 30), 'body': {'p': (0, 3, 0)}}), (0.8, {**wings(66, 34), 'body': {'p': (0, 4, 0)}}), *[(0.9 + i * 0.1, wings(40 if i % 2 else 12, 20 if i % 2 else -26)) for i in range(7)], (1.7, wings(20))])
s.move('DRINK', 3, [(0, {**wings(30), **curl}), (0.5, {**wings(20), **tongue(-46, -30), 'body': {'r': (24, 0, 0), 'p': (0, 4, 0)}}), (1.15, {**wings(-14), **tongue(-14, -10), 'body': {'r': (34, 0, 0), 'p': (0, 2, 0)}}), (1.25, {**tongue(2, -24), 'body': {'r': (38, 0, 0), 'p': (0, -2, -6)}}), (1.7, {**wings(24), **tongue(5, -24)}), (2.2, {**wings(-14), **tongue(0, -24)}), (2.6, {**wings(24), **tongue(-46, -30)})])
# Folded down over the lamp like a hand over a candle.
over = {**wings(-66, -34, -62, back=16), 'body': {'r': (-8, 0, 0), 'p': (0, 0, 0)}, **{f'leg_{i}_{q}': (0, 0, 30 * k) for i in range(3) for q, k in (('left', 1), ('right', -1))}}
s.move('SETTLE', 6, [(0, {**wings(30), **curl}), (0.5, {**wings(50, 10), 'body': {'r': (-30, 0, 0), 'p': (0, 8, 0)}}), (0.9, {**over, **tongue(-10, 30)}), (2, {**over, **wings(-62, -30, -58, back=16), **tongue(-4, 30), 'tail': (8, 0, 0)}), (3, {**over, **tongue(-10, 30), 'tail': (-4, 0, 0)}), (4, {**over, **wings(-62, -30, -58, back=16), **tongue(-4, 30), 'tail': (8, 0, 0)}), (5.2, {**over, **tongue(-10, 30), 'tail': (0, 0, 0)}), (5.6, wings(40))])
# Flat, all at once, and the great wings go forward off the small ones: two eyes, looking.
s.move('CLAP', 1.8, [(0, {**wings(30), **curl}), (0.35, {**wings(80, 8, 78, back=10), 'body': {'r': (-46, 0, 0), 'p': (0, 4, 4)}}), (0.7, {**wings(84, 4, 82, back=12), 'body': {'r': (-64, 0, 0), 'p': (0, 5, 6)}}), (0.78, {**wings(-4, -4, -2, spread=46), 'body': {'r': (-74, 0, 0), 'p': (0, 2, -8)}, 'hind_left': (0, 10, 2), 'hind_right': (0, -10, -2)}), (0.86, wings(6, 6, 4, spread=50)), (1.3, {**wings(2, 2, 0, spread=48), 'body': {'r': (-72, 0, 0), 'p': (0, 2, -4)}}), (1.55, wings(30))])
s.move('STOOP', 2, [(0, {**wings(30), **curl}), (0.3, {**wings(60, 10), 'body': {'r': (-20, 0, 0), 'p': (0, 8, 4)}}), (0.6, {**wings(12, -8, 10, back=52), 'body': {'r': (20, 0, 0), 'p': (0, 10, 4)}}), (0.98, {**wings(14, -8, 10, back=58), 'body': {'r': (48, 0, 0), 'p': (0, 10, 2)}}), (1.12, {**wings(10, -6, 8, back=62), 'body': {'r': (52, 0, 0), 'p': (0, -10, -20)}}), (1.35, {**wings(-20, -20, back=10), 'body': {'r': (-14, 0, 0), 'p': (0, -4, -10)}}), (1.7, wings(44))])
s.move('STUNNED', 3, [(0, {**wings(-14, -14, -12, back=20), **curl, 'body': {'r': (6, 0, 14), 'p': (0, -30, 0)}}), (0.4, wings(10, 0, back=20)), (0.6, wings(-12, -12, back=20)), (1.4, {**wings(-10, -16, back=20), 'head': (10, 0, 10)}), (1.8, wings(20, 8, back=20)), (2.0, wings(-8, -12, back=20)), (2.6, {**wings(30), 'body': {'r': (-6, 0, 0), 'p': (0, -20, 0)}})])
# Lit: two slow beats, and then it's dark.
s.move('BLINK', 6, [(0, {**wings(30), **curl}), (0.6, wings(70, 20)), (1.0, wings(4, 0, spread=30)), (1.6, wings(70, 20)), (2.0, {**wings(-20, -10, back=20), 'body': {'p': (0, -4, 0)}}), (3, wings(10, back=20)), (4, {**wings(-20, -10, back=20), 'body': {'p': (0, -2, 0)}}), (5, wings(10, back=10)), (5.6, wings(50))])
s.move('DEATH', 4, [(0, {**wings(30), **curl}), (0.3, {**wings(70, 30), 'body': {'r': (-30, 0, 10), 'p': (0, 4, 0)}}), (0.9, {**wings(-20, 20), 'body': {'r': (10, 40, -16), 'p': (0, 0, 0)}}), (1.5, {**wings(50, 10), 'body': {'r': (-10, 100, 20), 'p': (0, -12, 0)}}), (2.1, {**wings(-6, 14), 'body': {'r': (12, 150, -10), 'p': (0, -28, 0)}}), (2.6, {**wings(8, 4, 2, back=8), 'body': {'r': (0, 172, 0), 'p': (0, -36, 0)}, 'tail': (10, 0, 0)}), (3.1, wings(-2, -2, -2, back=12)),
                    (4, {**wings(-3, -4, -2, back=14), **tongue(-40, -40), 'body': {'r': (0, 176, 0), 'p': (0, -36, 0)}, 'tail': (6, 0, 0), 'feeler_left': (50, 0, 0), 'feeler_right': (50, 0, 0), **{f'leg_{i}_{q}': (0, 0, -70 * k) for i in range(3) for q, k in (('left', 1), ('right', -1))}})], ends=True)
s.settle()
MADE = [s]
