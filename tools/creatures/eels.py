"""Yesod's two long bodies. The Blind Hunter is the tide's, built at half size: the game doubles it. The Eel-mother is as she is."""
from sculpt import *

BACK = hexes('0b0e14 141a23 1e2733 2b3746 3c4b5d 536577 72869a')
SIDE = hexes('2e3b4a 43545f 60727f 8295a0 a6b7bf c9d6db')
PALE = hexes('7b8a91 9aa8ad b7c3c6 d2dbdc e8eeed')
FIN = hexes('10161f 1b2531 2a3846 3d5061 566d80')
BONE = hexes('5b574f 7d776b 9e9786 bdb6a2 d8d2bf ebe7d8')
FLESH = hexes('2a1219 48202b 6b333f 8f4d57 b06f75')
JAW = hexes('8c9794 b3bdb8 d3dbd5 edf1ec')


def slick(p):
    """Black along the back, silver down the side, and a wet light where the two meet."""
    w = p.noise(p.X, p.Y, p.Z, 7)
    if p.face == 'top': return pick(BACK, 2.4 + 1.3 * w)
    if p.face == 'bottom': return pick(PALE, 1.6 + w)
    if p.face in ('front', 'back'): return pick(BACK, 1.5 + w)
    k = p.y / max(1, p.h - 1) + 0.12 * w
    if k < 0.36: return pick(BACK, 2.6 + 5 * k + w)
    if k < 0.44: return SIDE[5] if w > -0.2 else SIDE[3]
    return pick(SIDE, 1.6 + 3.2 * k + 0.9 * w)


def ray(ramp, torn=0, every=3):
    """A fin: a spine every so often with skin between, ragged at its edge."""
    c = cloth(ramp, torn=torn, folds=0.6)
    return lambda p: ramp[-1] if (p.x if p.face in ('right', 'left', 'top') else p.y) % every == 0 and c(p) else c(p)


def eel(s, segs, front, wide, tall, long, taper, spines, crest):
    """Lengths of body, each hung on the one before: front_1.. toward the head from the middle of the body, and back_1.. toward the tail."""
    s.part('body', None, (0, 24 - tall / 2 - 1, 0))
    s.part('middle', 'body', (0, 0, 0), *length(wide, tall, long, slick), *crest(0, wide, tall, long))
    parent, z = 'middle', -long / 2
    for i in range(1, front + 1):
        k = 1 - 0.05 * i
        s.part(f'front_{i}', parent, (0, 0, z), *[(x, y, zz - long / 2, *r) for x, y, zz, *r in length(wide * k, tall * k, long + 2, slick)], *[(x, y, zz - long / 2, *r) for x, y, zz, *r in crest(-i, wide * k, tall * k, long)])
        parent, z = f'front_{i}', -long
    neck, z = parent, long / 2
    parent = 'middle'
    for i in range(1, segs - front):
        k = max(0.16, 1 - (i / (segs - front)) ** taper)
        s.part(f'back_{i}', parent, (0, 0, z), *[(x, y, zz + long / 2, *r) for x, y, zz, *r in length(wide * k, tall * max(k, 0.24), long + 2, slick)], *[(x, y, zz + long / 2, *r) for x, y, zz, *r in crest(i, wide * k, tall * max(k, 0.24), long)])
        parent, z = f'back_{i}', long
    return neck, parent


def length(w, h, d, mat):
    """One length, rounded by a second box across it."""
    w, h, d = 2 * round(w / 2), 2 * round(h / 2), 2 * round(d / 2)
    c = 2 * round(w * 0.1)
    if w < 10: return [(-w / 2, -h / 2, -d / 2, w, h, d, mat)]
    return [(-w / 2 + c, -h / 2, -d / 2, w - 2 * c, h, d, mat), (-w / 2, -h / 2 + c, -d / 2, w, h - 2 * c, d, mat)]


def wave(front, back, t, much, up=0.0, ahead=0.0):
    """Swimming: a bend that runs from the head down to the tail."""
    out = {}
    for n, i in [(f'front_{i}', -i) for i in range(1, front + 1)] + [(f'back_{i}', i) for i in range(1, back + 1)]:
        k = (0.5 + 0.7 * (i + front) / (front + back)) * (-1 if i < 0 else 1)
        a = 2 * math.pi * (t - (i + front) / 9)
        out[n] = (up * math.cos(a) * k + (ahead if i < 0 else 0), much * math.sin(a) * k, 0)
    return out


def swim(s, name, seconds, front, back, much, up=0.0, steps=8, **also):
    s.move(name, seconds, [(seconds * i / steps, {**wave(front, back, i / steps, much, up), 'body': {'p': (0, 2 + 2 * math.sin(2 * math.pi * i / steps), 0)}, **{k: v(i / steps) for k, v in also.items()}}) for i in range(steps + 1)], loop=True)


# ---- The Blind Hunter ----
s = Sculpt('BlindHunter', 'yesod/blind_hunter', seed=51, note='Seventy blocks of eel with no eyes, that listens for what falls in.')
F, B = 4, 9


def sail(i, w, h, d):
    """Spines down its back, tallest behind the head."""
    k = max(0.18, 1 - abs(i + 1) / 10)
    tall = round(24 * k)
    return [(-1, -h / 2 - tall, -d / 2 + 2, 1, tall + 1, d - 4, ray(FIN, torn=round(7 * k), every=6)), *[(-1.5, -h / 2 - tall - 4 * k, -d / 2 + 4 + j * d * 0.32, 2, tall + 4 * k, 2, horn(BONE[:5])) for j in range(3)]]


neck, tail = eel(s, F + B + 1, F, 32, 32, 40, 1.7, True, sail)
s.part('head', neck, (0, 0, -40), (-15, -14, -26, 30, 20, 28, slick), (-17, -9, -20, 34, 14, 20, slick), (-13, -12, -36, 26, 16, 12, slick), (-9, -10, -41, 18, 12, 6, slick), (-12, 2, -37, 24, 4, 34, skin(FLESH, base=1)))
# Where its eyes would be there is only smooth bone.
for side, k in (('left', 1), ('right', -1)):
    s.part(f'socket_{side}', 'head', (16 * k, -5, -14), (-2.5, -6, -7, 5, 11, 13, stone(BONE, rough=0.35)), (-3.2, -4, -5, 6, 7, 9, stone(BONE, base=4, rough=0.25)))
    # A fan at each side that turns to what it hears.
    s.part(f'frill_{side}', 'head', (15 * k, -2, 0), *[(-0.5 if k > 0 else -25.5, -1, -0.5, 26, 2, 1, horn(BONE[:5], along='x')) for _ in (0,)], (0 if k > 0 else -24, -18, 0, 24, 36, 1, ray(FIN + BACK[4:6], torn=6, every=5)), rot=(0, -62 * k, 0))
    s.part(f'ray_a_{side}', f'frill_{side}', (0, 0, 0), (0 if k > 0 else -27, -1, -0.6, 27, 1, 1, horn(BONE[:5], along='x')), rot=(0, 0, -30 * k))
    s.part(f'ray_b_{side}', f'frill_{side}', (0, 0, 0), (0 if k > 0 else -27, -1, -0.6, 27, 1, 1, horn(BONE[:5], along='x')), rot=(0, 0, 30 * k))
s.part('jaw', 'head', (0, 5, -2), (-14, 0, -30, 28, 8, 32, slick), (-10, 0, -36, 20, 6, 8, slick), (-12, -1, -33, 24, 2, 32, skin(FLESH, base=2)))
for i in range(7):
    x = -11 + i * 3.6
    s.part(f'tooth_{i}', 'head', (x, 4, -35 if 0 < i < 6 else -31), (-1, 0, -1, 2, 7 if i % 2 else 5, 2, horn(JAW, base=2)), rot=(8, 0, 0))
    s.part(f'fang_{i}', 'jaw', (x, 0, -33 if 0 < i < 6 else -29), (-1, -6 if i % 2 else -4, -1, 2, 7 if i % 2 else 5, 2, horn(JAW, base=2)), rot=(-8, 0, 0))
s.part('fan', tail, (0, 0, 40), (-0.5, -26, 0, 1, 52, 26, ray(FIN, torn=8, every=6)), (-1, -2, -4, 2, 4, 28, horn(BONE[:5], along='z')))
# Its spine is a rounded cliff on the skull, with marks where ribs scraped it.
s.paint('head', 2, 'top', 6, 1, ['..x.......x...', '.x..x...x..x..', 'x....x.x....x.', '.....x.x......', '....x...x.....'], {'x': BACK[5]})

shut = {'frill_left': (0, -18, 0), 'frill_right': (0, 18, 0), 'jaw': (0, 0, 0)}
wide = {'frill_left': (0, 48, 0), 'frill_right': (0, -48, 0)}
hears = lambda t: (0, 8 + 7 * math.sin(6.283 * t), 0)
swim(s, 'IDLE', 6, F, B, 9, 2, frill_left=hears, frill_right=lambda t: (0, -hears(t)[1], 0), jaw=lambda t: (3, 0, 0))
swim(s, 'MOVE', 2.4, F, B, 17, 3, frill_left=lambda t: (0, -18, 0), frill_right=lambda t: (0, 18, 0), jaw=lambda t: (1, 0, 0))
lift = lambda *a: {f'front_{i + 1}': (v, 0, 0) for i, v in enumerate(a)}
# The frills come up out of the mist first, and turn to what they heard.
s.move('LISTEN', 2.4, [(0, wave(F, B, 0, 9)), (0.5, {**lift(-10, -10, 6, 8), **wide, 'head': (6, 0, 0)}), (1.0, {**wide, 'head': (4, 24, 0)}), (1.6, {**wide, 'head': (4, -20, 4)}), (2.0, {**lift(-10, -10, 6, 8), **wide, 'head': (2, 6, 0)})])
s.move('SPLIT', 3, [(0, {**lift(-14, -14, 8, 14), **wide}), (0.5, {'head': (6, 38, 0), **wide}), (1.1, {'head': (6, -38, 0)}), (1.6, {'head': (6, 32, 0)}), (2.1, {'head': (6, -30, 0)}), (2.5, {**lift(-14, -14, 8, 14), **wide, 'head': (0, 6, 14)})])
down = {**lift(16, 16, -6, -10), 'body': {'p': (0, -56, 40)}}
s.move('STRIKE', 4.4, [(0, {}), (0.5, {**down, **shut}), (1.15, {**lift(20, 20, -20, -24), 'body': {'p': (0, -70, 60)}}), (1.3, {**lift(-20, -26, -24, -18), 'body': {'p': (0, -30, 40)}, 'jaw': (52, 0, 0), 'head': (-14, 0, 0), **wide}), (1.42, {**lift(-22, -28, -26, -14), 'body': {'p': (0, 0, 30)}, 'jaw': (56, 0, 0)}), (1.55, {'jaw': (-3, 0, 0), 'head': (4, 0, 0)}), (2.0, {**lift(-22, -28, -20, 0), 'head': (18, 14, 0), 'jaw': (10, 0, 0)}), (2.6, {**lift(-22, -27, -20, 2), 'head': (16, -14, 0)}), (3.0, {**lift(-20, -26, -18, 4), 'head': (20, 0, 0)}), (3.7, {**lift(-4, -6, 6, 14), **shut, 'body': {'p': (0, -24, 20)}})])
s.move('RAKE', 3, [(0, {}), (0.6, {**lift(-8, -8, 4, 4), 'front_4': (4, 26, 0), 'head': (0, 20, 78), 'jaw': (20, 0, 0)}), (1.45, {**lift(-8, -9, 4, 4), 'front_3': (4, 26, 0), 'front_4': (4, 34, 0), 'head': (0, 26, 86), 'jaw': (34, 0, 0)}), (1.6, {'front_1': (-6, -14, 0), 'front_2': (-6, -20, 0), 'front_3': (4, -26, 0), 'front_4': (4, -26, 0), 'head': (0, -20, 86)}), (1.85, {'front_1': (-6, -20, 0), 'front_2': (-6, -26, 0), 'front_3': (4, -34, 0), 'front_4': (4, -30, 0), 'head': (0, -22, 80), 'jaw': (10, 0, 0)}), (2.5, {'head': (0, 0, 20)})])
arch = lambda a, b: {**{f'front_{i}': (a, 0, 0) for i in range(1, F + 1)}, **{f'back_{i}': (b, 0, 0) for i in range(1, B + 1)}}
s.move('BREACH', 3.4, [(0, {}), (0.8, {**arch(4, 3), 'body': {'p': (0, -50, 0)}, **shut}), (1.9, {**arch(8, 6), 'body': {'p': (0, -74, 0)}}), (2.1, {**arch(-9, 6), 'body': {'r': (-24, 0, 0), 'p': (0, 40, 0)}, 'jaw': (44, 0, 0), **wide}), (2.45, {**arch(3, -9), 'body': {'r': (0, 0, 0), 'p': (0, 130, 0)}, 'jaw': (50, 0, 0)}), (2.6, {'jaw': (0, 0, 0)}), (2.85, {**arch(9, -6), 'body': {'r': (26, 0, 0), 'p': (0, 40, 0)}, **shut}), (3.1, {**arch(2, -3), 'body': {'r': (10, 0, 0), 'p': (0, -50, 0)}})])
tail_ = lambda a, b, y=0: {f'back_{i}': (a if i > 3 else b, y if i > 3 else 0, 0) for i in range(1, B + 1)}
s.move('TAIL_CHOP', 2.4, [(0, {}), (0.5, tail_(12, 6)), (0.95, tail_(20, 10)), (1.08, tail_(-12, 6)), (1.2, tail_(-3, -2)), (1.6, tail_(-2, -2))])
s.move('TAIL_SWEEP', 2.4, [(0, {}), (0.5, {**tail_(10, 8, 10), 'fan': (0, 0, 90)}), (0.95, {**tail_(9, 8, 20), 'fan': (0, 0, 90)}), (1.1, {**tail_(8, 8, -6), 'fan': (0, 0, 90)}), (1.3, {**tail_(8, 8, -24), 'fan': (0, 0, 90)}), (1.8, {**tail_(2, 3, -6), 'fan': (0, 0, 20)})])
# Led round a rib and pulled tight: a loop of it lifts out with the pale side showing.
loop_ = {'front_2': (0, 0, 0), 'front_1': (28, 24, 0), 'back_1': (-34, 20, 0), 'back_2': (-26, 30, 0), 'back_3': (30, 24, 0), 'middle': {'r': (0, 0, 150), 'p': (0, 44, 0)}}
s.move('FOULED', 6, [(0, {}), (0.4, {**loop_, 'jaw': (40, 0, 0), 'head': (-20, 0, 0), **wide}), (1.4, {**loop_, 'head': (10, 20, 0), 'jaw': (16, 0, 0), 'middle': {'r': (0, 0, 164), 'p': (0, 50, 0)}}), (2.4, {**loop_, 'head': (-20, -24, 0), 'jaw': (44, 0, 0)}), (3.4, {**loop_, 'head': (10, 16, 0), 'jaw': (14, 0, 0), 'middle': {'r': (0, 0, 164), 'p': (0, 50, 0)}}), (4.6, {**loop_, 'head': (-24, -10, 0), 'jaw': (46, 0, 0)}), (5.4, {**loop_, 'jaw': (10, 0, 0)}), (5.7, {'middle': {'r': (0, 0, 40), 'p': (0, 10, 0)}})])
s.move('MOURN', 4, [(0, {}), (0.8, {**lift(-8, -4, 8, 8), 'head': (6, 0, 10), **shut}), (1.6, {**lift(-9, -4, 8, 9), 'head': (8, -10, 14)}), (2.6, {**lift(-9, -4, 8, 9), 'head': (8, 12, 12)}), (3.3, {**lift(-8, -4, 8, 8), 'head': (6, 0, 10)})])
s.move('DEATH', 5, [(0, {}), (0.4, {**lift(-22, -26, -20, -4), 'jaw': (56, 0, 0), **wide}), (1.2, {**lift(-20, -24, -16, 2), 'head': (-10, 24, 0), 'jaw': (40, 0, 0)}), (1.9, {**lift(-16, -18, -6, 6), 'head': (-10, -20, 0), 'jaw': (52, 0, 0)}), (2.6, {**lift(-4, 0, 6, 2), 'middle': (0, 0, 60)}), (3.6, {**lift(0, 0, 0, 0), 'middle': (0, 0, 172), 'jaw': (30, 0, 0), **shut, **{f'back_{i}': (0, 7, 0) for i in range(1, B + 1)}}), (5, {**lift(0, 0, 0, 0), 'middle': (0, 0, 178), 'jaw': (22, 0, 0), 'frill_left': (0, -18, 0), 'frill_right': (0, 18, 0), **{f'back_{i}': (0, 6, 0) for i in range(1, B + 1)}, 'head': (0, 0, 0)})], ends=True)

# ---- The Eel-mother ----
m = Sculpt('EelMother', 'yesod/eel_mother', seed=52, note='She wants the egg back.')
MF, MB = 3, 8


def ribbon(i, w, h, d):
    """One fin, all the way along and thin as cloth, black with a pale edge."""
    k = 1 if i > -3 else 0.6
    tall = round(11 * k)
    edge = ray(FIN, torn=3, every=4)
    return [(-0.5, -h / 2 - tall, -d / 2, 1, tall + 1, d, lambda p: PALE[2] if p.y < 1 and p.face in ('left', 'right') and edge(p) else edge(p))]


neck, tail = eel(m, MF + MB + 1, MF, 34, 40, 42, 1.6, False, ribbon)
m.part('head', neck, (0, 0, -42), (-16, -15, -20, 32, 18, 22, slick), (-19, -10, -24, 38, 13, 20, slick), (-17, -8, -34, 34, 11, 12, slick), (-12, -6, -40, 24, 9, 7, slick), (-17, 2, -36, 34, 2, 34, skin(FLESH, base=1)))
for side, k in (('left', 1), ('right', -1)):
    m.part(f'eye_{side}', 'head', (17.6 * k, -7, -26), (-1.5, -3, -3, 3, 6, 6, flat((226, 232, 226))))
    m.paint(f'eye_{side}', 0, side if k < 0 else 'left', 0, 0, ['.kkkk.', 'kwwwwk', 'kw##wk', 'kw##wk', 'kwwwwk', '.kkkk.'], {'k': BACK[0], 'w': (214, 224, 214), '#': (10, 14, 18)})
# Wider than she is.
m.part('jaw', 'head', (0, 4, 0), (-22, 0, -30, 44, 9, 32, slick), (-19, 0, -39, 38, 7, 10, slick), (-20, -1, -36, 40, 2, 36, skin(FLESH, base=2)))
for i in range(9):
    x = -16 + i * 4
    m.part(f'tooth_{i}', 'head', (x, 3, -36 if 1 < i < 7 else -31), (-0.5, 0, -0.5, 1, 8 if i % 2 else 5, 1, horn(JAW, base=2)), rot=(12, 0, 0))
    m.part(f'fang_{i}', 'jaw', (x * 1.12, 0, -36 if 1 < i < 7 else -32), (-0.5, -8 if i % 2 else -5, -0.5, 1, 8 if i % 2 else 5, 1, horn(JAW, base=2)), rot=(-12, 0, 0))
# A second pair of jaws, pale, that wait in her throat.
m.part('inner', 'head', (0, 2, -4), (-6, -4, -16, 12, 4, 18, skin(FLESH[2:] + PALE[1:4], base=4)), (-4, -5, -20, 8, 4, 6, skin(PALE, base=2)), *[(x, -1, -20, 1, 4, 1, flat(JAW[3])) for x in (-4, -1, 2)])
m.part('inner_jaw', 'inner', (0, 0, 0), (-6, 0, -16, 12, 3, 18, skin(FLESH[2:] + PALE[1:4], base=4)), (-4, 0, -20, 8, 3, 6, skin(PALE, base=2)), *[(x, -2, -20, 1, 3, 1, flat(JAW[3])) for x in (-3, 0, 3)])
m.part('egg', 'head', (0, 4, -26), *ball((0, 0, 0), 18, 20, 18, 4, stone(hexes('8b93a0 a9b1bb c3cad0 dbe0e2 f0f2f0'), rough=0.5)))
m.part('tip', tail, (0, 0, 42), (-0.5, -9, 0, 1, 18, 26, ray(FIN, torn=5, every=4)), (-2, -2, -3, 4, 4, 18, slick))
none = {'egg': {'s': (0.01, 0.01, 0.01)}}
swim(m, 'IDLE', 5, MF, MB, 10, 1.5, egg=lambda t: none['egg'], jaw=lambda t: (5 + 3 * math.sin(6.283 * t), 0, 0))
swim(m, 'MOVE', 1.8, MF, MB, 18, 2, egg=lambda t: none['egg'], jaw=lambda t: (4, 0, 0))
up3 = lambda a, b, c: {'front_1': (a, 0, 0), 'front_2': (b, 0, 0), 'front_3': (c, 0, 0)}
m.move('LUNGE', 3.4, [(0, none), (0.4, {**up3(-18, 10, 24), 'front_2': (10, 20, 0), 'body': {'p': (0, 0, 20)}}), (0.86, {**up3(-26, 14, 30), 'front_2': (14, 28, 0), 'body': {'p': (0, 0, 34)}, 'jaw': (14, 0, 0)}), (0.98, {**up3(-8, 2, 8), 'body': {'p': (0, 0, -34)}, 'jaw': (58, 0, 0), 'head': (-16, 0, 0)}), (1.08, {'jaw': (24, 0, 0), 'head': (0, 0, 0)}), (1.5, {'jaw': (30, 0, 0), 'head': (0, 0, 8)}), (1.95, {'jaw': (40, 0, 0), 'head': (-6, 0, -6), 'inner': {'p': (0, 0, -4)}, 'inner_jaw': (6, 0, 0)}),
                      (2.05, {'inner': {'p': (0, 0, -30)}, 'inner_jaw': (40, 0, 0), 'jaw': (54, 0, 0)}), (2.15, {'inner': {'p': (0, 0, -30)}, 'inner_jaw': (4, 0, 0)}), (2.4, {'inner': {'p': (0, 0, -8)}, 'body': {'p': (0, 0, 24)}, **up3(-10, 0, 10)}), (2.8, {'inner': {'p': (0, 0, 0)}, 'inner_jaw': (0, 0, 0), 'jaw': (6, 0, 0)})])
held = {'egg': {'s': (1, 1, 1)}, 'jaw': (34, 0, 0), 'head': (-10, 0, 0)}
m.move('FETCH', 2.4, [(0, none), (0.5, {**up3(-14, 14, 22), 'jaw': (44, 0, 0), 'head': (4, 0, 0), **none}), (0.8, {**up3(-10, 14, 26), **held}), (1.4, {**up3(-22, -12, 18), **held}), (2.4, {**up3(-20, -10, 16), **held})], ends=True)
swim(m, 'CARRY', 2.6, MF, MB, 14, 2, egg=lambda t: held['egg'], jaw=lambda t: (34, 0, 0), head=lambda t: (-10, 0, 0))
# Bodily out of the mist, one bend at a time.
swim(m, 'CRAWL', 3, MF, MB, 24, 5, egg=lambda t: none['egg'], jaw=lambda t: (14, 0, 0), head=lambda t: (-8, 0, 0))
back = lambda a, b=0, first=1, last=MB: {f'back_{i}': (a, b, 0) for i in range(first, last + 1)}
m.move('TAIL', 2, [(0, none), (0.4, back(8)), (0.76, {**back(4), **back(24, 0, 5)}), (0.9, {**back(16), **back(-4, 0, 6)}), (1.05, back(12)), (1.5, back(2))])
m.move('COIL', 4, [(0, {**none, **{f'front_{i}': (0, -26, 0) for i in (1, 2)}, 'front_3': (0, 30, 0), 'head': (4, 26, 0), **back(0, 40)}), (1, {'body': {'p': (0, 0, -6)}, 'head': (10, 22, 0), 'jaw': (12, 0, 0)}), (1.4, {'body': {'p': (0, 0, 2)}}), (2.4, {'body': {'p': (0, 0, -7)}, 'head': (4, 30, 0), 'jaw': (4, 0, 0)}), (2.8, {'body': {'p': (0, 0, 2)}}), (4, {**none, **{f'front_{i}': (0, -26, 0) for i in (1, 2)}, 'front_3': (0, 30, 0), 'head': (4, 26, 0), **back(0, 40), 'body': {'p': (0, 0, 0)}, 'jaw': (0, 0, 0)})], loop=True)
zig = lambda a: {**{f'front_{i}': (0, a if i % 2 else -a, 0) for i in range(1, MF + 1)}, **{f'back_{i}': (0, a if i % 2 else -a, 0) for i in range(1, MB + 1)}}
m.move('SLIDE', 4, [(0, held), (0.5, {**zig(46), **held}), (1.15, {**zig(66), **held, 'body': {'p': (0, 0, 24)}}), (1.3, {**zig(8), 'body': {'p': (0, 0, -40)}, **held}), (1.5, {**zig(0), 'body': {'p': (0, 0, -50)}}), (3.4, {**zig(3), 'body': {'p': (0, 0, -46)}, 'head': (-6, 0, 10), 'egg': held['egg'], 'jaw': (34, 0, 0)}), (4, held)])
# Round you, and her head to her tail.
m.move('RING', 3, [(0, held), (0.7, {'front_1': (0, -24, 0), 'front_2': (0, -26, 0), 'front_3': (0, -28, 0), **back(0, 26), **held}), (1.95, {'front_1': (0, -31, 0), 'front_2': (0, -31, 0), 'front_3': (0, -31, 0), 'head': (0, -20, 0), **back(0, 31), 'egg': held['egg'], 'jaw': (34, 0, 0)}), (2.1, {'front_1': (0, -40, 0), 'front_2': (0, -40, 0), 'front_3': (0, -40, 0), **back(0, 41)}), (2.5, {'front_1': (0, -24, 0), 'front_2': (0, -24, 0), 'front_3': (0, -24, 0), **back(0, 26)}), (3, held)])
m.move('DROP', 1.4, [(0, held), (0.1, {**up3(-20, -14, -14), 'jaw': (60, 0, 0), 'head': (-26, 0, 0), 'egg': {'s': (1, 1, 1)}}), (0.16, none), (0.6, {**up3(-12, -8, -4), 'jaw': (30, 0, 0), 'head': (0, 20, 0)}), (1.0, {'head': (10, -14, 0), 'jaw': (12, 0, 0)}), (1.4, none)])
m.move('DEATH', 4, [(0, none), (0.4, {**up3(-20, -16, -8), 'jaw': (56, 0, 0)}), (1.1, {**up3(-14, -10, 4), 'jaw': (30, 0, 0), 'head': (0, 24, 0), **back(0, 14)}), (1.8, {**up3(-16, -8, 6), 'jaw': (44, 0, 0), 'head': (0, -20, 0), **back(0, -10)}), (2.7, {**up3(0, 0, 0), 'head': (0, 0, 14), 'jaw': (14, 0, 0), 'middle': (0, 0, 18), **back(0, 12)}), (4, {**none, **up3(0, 0, 0), 'head': (0, 0, 20), 'jaw': (10, 0, 0), 'middle': (0, 0, 24), **back(0, 11)})], ends=True)
for name, *_, tracks in m.moves:
    if ('egg', 's') not in tracks: tracks[('egg', 's')] = [(0.0, 0.01, 0.01, 0.01)]
m.settle()
s.settle(but=('STRIKE', 'BREACH', 'IDLE', 'MOVE'))
MADE = [s, m]
