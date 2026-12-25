"""The harmless creatures of the upper and middle floors."""
from sculpt import *

none = lambda *names: {n: {'s': (0.01, 0.01, 0.01)} for n in names}
sides = (('left', 1), ('right', -1))
pair = lambda n, r, s=1: {f'{n}_left': r, f'{n}_right': (r[0], r[1] * -1, r[2] * -1)}

# ==== Chokmah ====
SAGE = hexes('14181c 1f262a 2d363a 3f4a4d 566364 73807e')
DUST = hexes('8d97a4 b4bdc7 d8dee3')
EYES = [(66, 60, 40), (206, 178, 98), (246, 232, 178), (255, 252, 236)]


def dusty(p):
    """Rough hide, with star dust in every hollow that faces up."""
    n = p.noise(p.X, p.Y, p.Z, 3)
    if p.face == 'top' and n > 0.15: return pick(DUST, 1 + 2 * n - 0.6) if p.r.random() < 0.55 else SAGE[4]
    return pick(SAGE, 2.2 + 1.4 * n + p.light * 0.8)


ball_eye = lit(lambda p: EYES[3])

BUG = hexes('10131c 1a2134 28314e 38446a 4f628f 7489b6')
g = Sculpt('GlimmerBeetle', 'chokmah/glimmer_beetle', seed=203, note='The speck that moves.')
g.part('body', None, (0, 24, 0))
g.part('trunk', 'body', (0, -2, 0), (-3, -3, -3, 6, 3, 8, shell(BUG)), (-2, -4, -1, 4, 1, 5, shell(BUG)), (-2.5, -2.5, -5, 5, 2, 2, shell(BUG)))
g.part('speck', 'trunk', (0, -4, 1), (-0.5, -0.5, -0.5, 1, 1, 1, lit(flat((255, 255, 250)))))
g.part('head', 'trunk', (0, -1.5, -5), (-1.5, -1, -2, 3, 2, 2, shell(BUG)))
for side, k in sides:
    g.part(f'feeler_{side}', 'head', (1 * k, -1, -2), (-0.5, -0.5, -4, 1, 1, 4, flat(BUG[4])), rot=(-24, -24 * k, 0))
    for i in range(3): g.part(f'leg_{i}_{side}', 'trunk', (3 * k, -0.5, -2 + i * 2.6), (0 if k > 0 else -4, 0, -0.5, 4, 1, 1, flat(BUG[2])), rot=(0, (20 - i * 20) * k, 24 * k))
g.part('ball', 'body', (0, -4, 9), *ball((0, 0, 0), 8, 8, 8, 4, lambda p: DUST[2] if p.r.random() < 0.18 else pick(SAGE, 3 + p.light + p.noise(p.X, p.Y, p.Z, 2))))
bg = lambda t, a=22: {f'leg_{i}_{q}': (0, a * math.sin(6.283 * (t + (0.5 if (i % 2) ^ (k > 0) else 0))), 0) for i in range(3) for q, k in sides}
g.move('IDLE', 3, [(0, {}), (0.6, {'feeler_left': (10, 20, 0), 'feeler_right': (-10, 10, 0)}), (1.2, {'feeler_left': (-10, 0, 0), 'feeler_right': (12, -20, 0), 'head': (0, 10, 0)}), (2.1, {'feeler_left': (8, 14, 0), 'head': (0, -10, 0)}), (3, {'head': (0, 0, 0), 'feeler_left': (0, 0, 0), 'feeler_right': (0, 0, 0)})], loop=True)
g.move('MOVE', 0.4, [(0.4 * i / 8, bg(i / 8)) for i in range(9)], loop=True)
g.move('ROLL', 1.6, [(1.6 * i / 8, {**bg(i / 4, 16), 'trunk': {'r': (24, 0, 2 * math.sin(math.pi * i / 2)), 'p': (0, 1.6, 0)}, 'ball': (45.0 * i, 0, 0)}) for i in range(9)], loop=True)
g.move('DEATH', 0.8, [(0.2, {'trunk': {'r': (0, 0, 80), 'p': (0, 2, 0)}}), (0.45, {'trunk': {'r': (0, 0, 180), 'p': (0, -2, 0)}}), (0.6, bg(0.2, 40)), (0.8, {'trunk': {'r': (0, 0, 180), 'p': (0, -2, 0)}, **bg(0.4, 10)})], ends=True)
for n, *_, tr in g.moves:
    if n != 'ROLL': tr[('ball', 's')] = [(0.0, .01, .01, .01)]

w = Sculpt('WheelMite', 'chokmah/wheel_mite', seed=204, note='A ring a hand across, with an eye on each side of it.')
w.part('body', None, (0, 24, 0))
w.part('ring', 'body', (0, -5, 0))
for i in range(8):
    q = math.radians(45 * i)
    w.part(f'piece_{i}', 'ring', (0, 3.9 * math.cos(q), 3.9 * math.sin(q)), (-1.5, -1, -2, 3, 2, 4, stone(hexes('3b3f44 565b60 74797c 94999a b5b9b7'), rough=1)), (-1, 1, -0.5, 2, 1, 1, flat((150, 120, 66))), rot=(math.degrees(q), 0, 0))
def lid(p):
    """Stone like the rest, with a slit of an eye in the side of it."""
    if p.face in ('left', 'right') and p.y == 0 and p.x < 2: return EYES[3 - p.x], True
    return stone(hexes('3b3f44 565b60 74797c 94999a b5b9b7'), rough=1)(p)
w.part('eye', 'ring', (0, -3.9, 0), (-2, -1.2, -1.5, 4, 2, 3, lid))
w.move('STAND', 3, [(0, {}), (0.8, {'ring': (14, 0, 0), 'body': (0, 0, 4)}), (1.7, {'ring': (-10, 0, 0), 'body': (0, 0, -4)}), (2.4, {'ring': (6, 0, 0)}), (3, {'ring': (0, 0, 0), 'body': (0, 0, 0)})], loop=True)
w.move('ROLL', 0.8, [(0.8 * i / 4, {'ring': (90.0 * i, 0, 0)}) for i in range(5)], loop=True)
lie = lambda y, z, low=1: {'ring': {'r': (0, y, z), 'p': (0, -3.4 * low, 0)}}
w.move('TIP', 1.2, [(0.2, lie(0, 20, 0.1)), (0.45, lie(60, 60, 0.6)), (0.65, lie(120, 104, 0.9)), (0.85, lie(190, 84, 0.95)), (1.2, lie(240, 90))], ends=True)
w.move('DEATH', 1.0, [(0.15, lie(0, 26, 0.1)), (0.3, lie(20, -30, 0.2)), (0.55, lie(90, 80, 0.9)), (0.7, lie(140, 96, 0.95)), (1.0, {**lie(170, 90), 'eye': {'s': (1, 0.1, 1)}, **{f'piece_{i}': {'p': (0, -1.6 * math.cos(math.radians(45 * i)), 1.6 * math.sin(math.radians(45 * i)))} for i in range(8)}})], ends=True)
w.move('MEND', 1.6, [(1.6 * i / 8, lie(240 + 10 * math.sin(math.pi * i / 2), 90 + 4 * math.sin(math.pi * i / 2 + 1))) for i in range(9)], loop=True)

# ==== Tiferet's deer ====
def deer(name, path, seed, coat, horn_, hoof, eye):
    d = Sculpt(name, path, seed=seed, note='It stands stock still when something is coming.')
    hide = fur(coat, shag=0.9)
    d.part('body', None, (0, 24, 0))
    d.part('trunk', 'body', (0, -19, 0), (-4, -5, -9, 8, 9, 10, hide), (-3.5, -5, 0, 7, 8, 10, hide), (-3, -6, -8, 6, 2, 16, hide))
    d.part('neck', 'trunk', (0, -3, -8), (-2.5, -9, -3, 5, 11, 5, hide), (-3, -3, -3.5, 6, 6, 5, fur(coat, shag=1.6, ragged=2)), rot=(28, 0, 0))
    d.part('head', 'neck', (0, -8, -1), (-2.5, -4, -4, 5, 5, 6, hide), (-1.5, -2, -9, 3, 3, 5, hide), (-1.5, -2.2, -9.4, 3, 2, 1, flat(hoof[0])), rot=(-14, 0, 0))
    for side, k in sides:
        d.part(f'eye_{side}', 'head', (2.5 * k, -1.8, -2.5), (-0.4, -1, -1, 0.8, 2, 2, flat(eye)))
        d.part(f'ear_{side}', 'head', (2 * k, -3.5, 1), (0 if k > 0 else -5, -1.5, -0.5, 5, 3, 1, hide), rot=(0, 20 * k, -24 * k))
        at, last = (1.5 * k, -4, 0), 'head'
        for i, (ln, r) in enumerate(((7, (-30, 0, 26)), (7, (24, 0, 8)), (6, (20, 0, -30)))):
            d.part(f'antler_{i}_{side}', last, at, (-0.5, -ln, -0.5, 1, ln, 1, horn(horn_)), rot=(r[0], 0, r[2] * k))
            d.part(f'tine_{i}_{side}', f'antler_{i}_{side}', (0, -ln * 0.55, 0), (-0.5, -5 + i, -0.5, 1, 5 - i, 1, horn(horn_)), rot=(56, 0, 14 * k))
            at, last = (0, -ln, 0), f'antler_{i}_{side}'
        for end, z in (('front', -7), ('back', 8)):
            n = f'{end}_{side}'
            d.part(f'leg_{n}', 'trunk', (2.5 * k, 2, z), (-1.5, -3 if end == 'back' else -1, -1.5 if end == 'front' else -2.5, 3, 11 if end == 'front' else 12, 3 if end == 'front' else 4, hide))
            d.part(f'shin_{n}', f'leg_{n}', (0, 8, 0), (-1, 0, -1, 2, 8, 2, hide), (-1, 7, -1.5, 2, 2, 3, flat(hoof[1])))
    d.part('tail', 'trunk', (0, -4, 10), (-1.5, 0, -0.5, 3, 5, 2, fur(coat, base=len(coat) - 1.2)), rot=(24, 0, 0))
    ears = lambda a, b: {'ear_left': (0, a, 0), 'ear_right': (0, b, 0)}
    d.move('IDLE', 5, [(0, ears(0, 0)), (0.8, ears(-30, 0)), (1.2, {**ears(10, 30), 'neck': (-3, 0, 0)}), (2.2, {'head': (0, 24, 0), **ears(20, 0)}), (3.3, {'head': (0, -22, 0), **ears(-20, -30), 'tail': (30, 0, 0)}), (3.5, {'tail': (0, 0, 0)}), (5, {**ears(0, 0), 'head': (0, 0, 0), 'neck': (0, 0, 0)})], loop=True)
    down = {'neck': (92, 0, 0), 'head': (-46, 0, 0), 'leg_front_left': (-14, 0, 0), 'leg_front_right': (10, 0, 0)}
    d.move('GRAZE', 3.6, [(0.7, down), (1.1, {'head': (-38, 6, 0)}), (1.5, {'head': (-50, -4, 0)}), (1.9, {'head': (-38, 4, 0)}), (2.5, down), (2.85, {'neck': (-10, 0, 0), 'head': (-4, 0, 0), 'leg_front_left': (0, 0, 0), 'leg_front_right': (0, 0, 0), **ears(24, -24)}), (3.2, {'neck': (-8, 0, 0), 'head': (-4, 26, 0)})])
    def walk(t, a=24):
        out = {}
        for n, f in (('front_left', 0), ('back_right', 0.1), ('front_right', 0.5), ('back_left', 0.6)):
            q = 6.283 * (t + f)
            out |= {f'leg_{n}': (a * math.sin(q), 0, 0), f'shin_{n}': ((34 if 'front' in n else -26) * max(0, math.cos(q)) * a / 24, 0, 0)}
        return out
    d.move('MOVE', 1.1, [(1.1 * i / 8, {**walk(i / 8), 'neck': (3 * math.sin(math.pi * i / 2), 0, 0), 'body': {'p': (0, 0.4 * math.sin(math.pi * i / 2), 0)}}) for i in range(9)], loop=True)
    fold = {'leg_front_left': (-60, 0, 0), 'leg_front_right': (-50, 0, 0), 'shin_front_left': (90, 0, 0), 'shin_front_right': (80, 0, 0), 'leg_back_left': (54, 0, 0), 'leg_back_right': (60, 0, 0), 'shin_back_left': (-20, 0, 0), 'shin_back_right': (-20, 0, 0)}
    d.move('BOUND', 0.7, [(0, {'body': {'r': (10, 0, 0), 'p': (0, 0, 0)}, 'leg_front_left': (30, 0, 0), 'leg_front_right': (24, 0, 0), 'shin_front_left': (0, 0, 0), 'shin_front_right': (0, 0, 0), 'leg_back_left': (-40, 0, 0), 'leg_back_right': (-36, 0, 0), 'shin_back_left': (20, 0, 0), 'shin_back_right': (20, 0, 0), 'neck': (10, 0, 0)}), (0.16, {'body': {'r': (-14, 0, 0), 'p': (0, 4, 0)}, **fold}), (0.36, {'body': {'r': (0, 0, 0), 'p': (0, 9, 0)}, **fold, 'leg_front_left': (-84, 0, 0), 'shin_front_left': (30, 0, 0), 'neck': (0, 0, 0)}), (0.55, {'body': {'r': (12, 0, 0), 'p': (0, 4, 0)}, 'leg_front_left': (-34, 0, 0), 'leg_front_right': (-28, 0, 0), 'shin_front_left': (0, 0, 0), 'shin_front_right': (0, 0, 0)}),
                          (0.7, {'body': {'r': (10, 0, 0), 'p': (0, 0, 0)}, 'leg_front_left': (30, 0, 0), 'leg_front_right': (24, 0, 0), 'leg_back_left': (-40, 0, 0), 'leg_back_right': (-36, 0, 0), 'shin_back_left': (20, 0, 0), 'shin_back_right': (20, 0, 0), 'neck': (10, 0, 0)})], loop=True)
    d.move('START', 1.4, [(0.1, {'neck': (-18, 0, 0), 'head': (8, 0, 0), **ears(34, -34), 'tail': (80, 0, 0)}), (0.5, {'trunk': {'s': (1.03, 1.03, 1)}}), (0.7, {'trunk': {'s': (1, 1, 1)}}), (0.9, {'trunk': {'s': (1.03, 1.03, 1)}, 'neck': (-18, 0, 0), 'leg_front_left': (0, 0, 0)}), (1.1, {'leg_front_left': (-30, 0, 0), 'shin_front_left': (50, 0, 0), 'trunk': {'s': (1, 1, 1)}, 'tail': (80, 0, 0)}), (1.2, {'leg_front_left': (0, 0, 0), 'shin_front_left': (0, 0, 0)})])
    d.move('DEATH', 1.3, [(0.25, {'leg_front_left': (-50, 0, 0), 'shin_front_left': (110, 0, 0), 'leg_front_right': (-60, 0, 0), 'shin_front_right': (120, 0, 0), 'body': {'r': (16, 0, 0), 'p': (0, -5, 0)}, 'neck': (-20, 0, 0)}), (0.6, {**fold, 'body': {'r': (0, 0, 20), 'p': (0, -11, 0)}, 'neck': (30, 0, 0)}), (0.95, {'body': {'r': (0, 0, 84), 'p': (0, 0, 0)}, 'neck': (50, 0, 10)}), (1.3, {**fold, 'body': {'r': (0, 0, 88), 'p': (0, 0, 0)}, 'neck': (56, 0, 10), 'head': (0, 0, 0), **ears(0, 0)})], ends=True)
    d.settle(stick=('DEATH', 'GRAZE'))
    return d


gold = deer('GoldenDeer', 'tiferet/golden_deer', 206, hexes('4d3820 6b5030 8a6a40 a88555 c4a273 dcc096'), hexes('7a5a22 a57e34 cda552 ecd08a'), hexes('201811 32261b'), (20, 14, 10))

for q in (g, w): q.settle(but=('FLY', 'LIFT', 'TAKE_OFF'), stick=('SIT', 'DEATH', 'TIP', 'MEND', 'LOOK') if q is w else ('DEATH',))
MADE = [g, w, gold]
