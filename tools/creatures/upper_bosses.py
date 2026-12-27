"""The Concordancer and the Hinderer, who are Chokmah's; Ladon and the Unkindness, who are Netzach's."""
from sculpt import *

GREY = hexes('26282e 3a3d45 53575f 6f747c 8e939a afb4b8 d0d3d2')
SKIN = hexes('5a564f 7c776d 9e988b bcb6a6 d4cebd')
INK = hexes('07080c 10121a 1c2030')
PAPER = hexes('8a816c b0a68c cfc6aa e6dfc6 f4f0df')
BRASS = hexes('2b1d11 47311a 684922 8c6830 b18a44 d6b364 f1da96')
STARS = [(60, 90, 140), (130, 170, 220), (214, 234, 255)]

none = lambda *names: {n: {'s': (0.01, 0.01, 0.01)} for n in names}
robe = cloth(GREY, folds=1.4, torn=2)
# ---- The Concordancer ----
c = Sculpt('Concordancer', 'chokmah/concordancer', seed=111, note='He has read you already.')
c.part('body', None, (0, 24, 0))
c.part('robe', 'body', (0, -20, 0), (-6, -2, -4, 12, 14, 9, robe), (-7, 8, -5, 14, 12, 11, robe), (-8, 16, -6, 16, 4, 13, robe), (-6, 18, 6, 12, 2, 7, robe))
c.part('chest', 'robe', (0, -1, 0), (-6, -16, -3, 12, 17, 7, robe), (-8, -17, -3.5, 16, 7, 8, cloth(GREY, base=3.6, folds=1)), (-2, -10, -4, 4, 20, 1, cloth(PAPER, folds=0.4, base=2)), rot=(20, 0, 0))
for i, y in enumerate((-8, -4, 0, 4)): c.paint('chest', 2, 'front', 0, 1 + i * 5, ['x.xx', 'xx.x'], {'x': INK[2]})
c.part('neck', 'chest', (0, -16, 0), (-2, -6, -2, 4, 8, 4, skin(SKIN)), rot=(16, 0, 0))
c.part('head', 'neck', (0, -5, -1), (-4, -10, -5, 8, 10, 8, skin(SKIN)), (-4.5, -11, -4, 9, 4, 8, cloth(GREY, base=4)), (-1, -5, -7, 2, 4, 2, skin(SKIN)), (-3, -1, -5.5, 6, 11, 2, fur(GREY[3:], ragged=4)), rot=(-20, 0, 0))
# Where his eyes were there are two lids, sewn with a stitch of ink. The one he has is in the glass.
c.paint('head', 0, 'front', 0, 4, ['.ss..ss.', '#x##x##x', '........'], {'s': SKIN[0], '#': SKIN[1], 'x': INK[0]})
for side, k in (('left', 1), ('right', -1)):
    c.part(f'arm_{side}', 'chest', (7.5 * k, -14, 0), (-2, -2, -2, 4, 15, 4, robe), (-3, 4, -3, 6, 10, 7, robe), rot=(-26, 0, -8 * k))
    c.part(f'fore_{side}', f'arm_{side}', (0, 12, 0), (-1.5, 0, -1.5, 3, 13, 3, skin(SKIN)), (-3, -1, -2.5, 6, 9, 6, robe), rot=(-44, 0, 6 * k))
    c.part(f'hand_{side}', f'fore_{side}', (0, 13, 0), (-2, 0, -1, 4, 4, 2, skin(SKIN)), *[(-2 + j * 1.35, 4, -0.5, 1, 5 - (j == 0), 1, skin(SKIN)) for j in range(3)])
c.part('glass', 'hand_left', (0, 3, -1), (-0.5, -2, -0.5, 1, 7, 1, metal(BRASS)), (-4, -10, -0.5, 8, 1, 1, metal(BRASS)), (-4, -3, -0.5, 8, 1, 1, metal(BRASS)), (-5, -9, -0.5, 1, 6, 1, metal(BRASS)), (4, -9, -0.5, 1, 6, 1, metal(BRASS)), (-4, -9, -0.2, 8, 6, 0.5, lit(flat((206, 224, 240)))), rot=(-60, 0, 0))
for side in ('front', 'back'): c.paint('glass', 5, side, 0, 0, ['..bbbb..', '.bwwwwb.', 'bwwkkwwb', 'bwwkkwwb', '.bwwwwb.', '..bbbb..'], {'b': STARS[0], 'w': (238, 246, 255), 'k': INK[0]}, 'bw')
c.part('quill', 'hand_right', (0, 4, -1), (-0.5, -26, -0.5, 1, 40, 1, horn(PAPER)), (-2.5, -26, 0, 5, 26, 0.4, feathers(GREY[3:], w=2, h=3)), (-0.5, 13, -0.5, 1, 4, 1, flat(INK[0])), rot=(-20, 0, 0))
c.part('book', 'robe', (-7, 0, -2), (-1.5, 0, -4, 3, 10, 8, cloth(hexes('2a1b20 3d272d 57383f 6f4a51'), folds=0.3)), (-1, 0.5, -4.5, 2, 9, 1, flat(PAPER[2])), rot=(0, 0, 8))
c.part('page', 'chest', (0, -4, -8), (-4, -5, 0, 8, 10, 0.4, lambda p: INK[2] if 0 < p.x < p.w - 1 and p.y % 2 and (p.x * 5 + p.y * 3) % 7 else PAPER[3]))
arm = lambda l=0, r=0, lb=0, rb=0, lo=0, ro=0: {'arm_left': (-l, 0, -lo), 'arm_right': (-r, 0, ro), 'fore_left': (-lb, 0, 0), 'fore_right': (-rb, 0, 0)}
c.move('IDLE', 5, [(0, arm()), (1.2, {'chest': (2, 0, 0), 'head': (4, -10, 0), **arm(4, 0, 6)}), (2.5, {'head': (0, 14, 0), 'glass': (0, 20, 0), 'chest': (0, 0, 0), **arm(10, 0, 4)}), (3.7, {'chest': (2, 0, 0), 'head': (6, 0, 4), **arm(0, 4)}), (5, {**arm(), 'glass': (0, 0, 0), 'head': (0, 0, 0)})], loop=True)
c.move('MOVE', 1.6, [(1.6 * i / 8, {'body': {'p': (0, 0.5 + 0.5 * math.cos(math.pi * i / 2), 0)}, 'robe': (3, 5 * math.sin(math.pi * i / 4), 0), 'chest': (2, -5 * math.sin(math.pi * i / 4), 0), **arm(8 * math.sin(math.pi * i / 4), -8 * math.sin(math.pi * i / 4))}) for i in range(9)], loop=True)
# The glass runs down the page, and then he does what you were going to do, with the pen.
read = {'chest': (6, 0, 0), 'neck': (14, 0, 0), 'head': (14, 0, 0), 'page': {'s': (1, 1, 1)}}
c.move('READS', 1.5, [(0, none('page')), (0.15, read), (0.3, {**read, **arm(26, 0, 50, 0, -10), 'glass': (40, 0, 0)}), (0.75, {**read, **arm(18, 0, 34, 0, -10)}), (0.95, {**read, **arm(26, 0, 50, 0, -10)}), (1.35, {**read, **arm(16, 0, 30, 0, -10)}), (1.5, {**none('page'), **arm(10, 0, 10)})], ends=True)
c.move('MIME_BLADE', 1.5, [(0.4, {**arm(0, 130, 0, 10, 0, 20), 'chest': (-10, 20, 0)}), (0.7, {**arm(0, 144, 0, 20, 0, 24)}), (0.85, {**arm(0, 30, 0, 0, 0, -20), 'chest': (10, -24, 0)}), (1.1, arm(0, 20, 0, 0, 0, -26))])
c.move('MIME_SHOT', 1.5, [(0.4, {**arm(64, 50, -44, 60, 0, 30), 'chest': (-16, -40, 0), 'head': (0, 40, 0)}), (0.85, {**arm(64, 40, -44, 90, 0, 60)}), (0.95, {**arm(64, 30, -44, 50, 0, 80)}), (1.2, arm(60, 30, -40, 50, 0, 70))])
c.move('MIME_GUARD', 1.5, [(0.35, {**arm(50, 40, 60, 60, -20, 0), 'robe': (0, 0, 0), 'chest': (10, 20, 0)}), (0.8, {**arm(56, 44, 70, 64, -26, 0), 'chest': (14, 24, 0)}), (0.9, {'chest': (4, 24, 0), 'body': {'p': (0, 0, 3)}}), (1.2, {'chest': (12, 20, 0), 'body': {'p': (0, 0, 0)}})])
c.move('MIME_LEAP', 1.5, [(0.35, {'body': {'p': (0, -2, 0)}, 'chest': (16, 0, 0), **arm(-20, -20)}), (0.6, {'body': {'p': (0, 9, 0)}, 'chest': (-10, 0, 0), **arm(100, 100, -20, -20, 20, 20)}), (0.85, {'body': {'p': (0, 0, 0)}, 'chest': (14, 0, 0), **arm(10, 10)})])
c.move('MIME_MEAL', 1.5, [(0.35, {**arm(0, 44, 0, 90, 0, -16), 'head': (10, 0, 0)}), *[(0.5 + i * 0.15, {**arm(0, 46 if i % 2 else 40, 0, 96 if i % 2 else 84, 0, -16), 'head': (4 if i % 2 else 12, 0, 0)}) for i in range(6)]])
c.move('MIME_WING', 1.5, [(0.3, arm(-10, -10, -40, -40, 80, 80)), (0.6, {**arm(-10, -10, -40, -40, 110, 110), 'body': {'p': (0, 2, 0)}}), (0.85, {**arm(-10, -10, -40, -40, 60, 60), 'body': {'p': (0, 0, 0)}}), (1.1, arm(-10, -10, -40, -40, 105, 105))])
c.move('SHELF_MARK', 1.8, [(0.4, {**arm(0, 20, 0, 60, 0, 10), 'chest': (0, -20, 0)}), (1.15, {**arm(0, 96, 0, -40, 0, 30), 'chest': (-6, 10, 0), 'head': (-8, -20, 0)}), (1.25, {**arm(0, 70, 0, -44, 0, 10), 'chest': (4, 16, 0)}), (1.5, arm(0, 60, 0, -30))])
c.move('LEANS', 2.6, [(0.5, {'body': {'r': (0, 0, -14), 'p': (0, 0, 0)}, **arm(80, 0, -30, 0, 60)}), (1.9, {'body': {'r': (0, 0, -20), 'p': (0, 0, 0)}, **arm(84, 0, -36, 0, 70), 'head': (0, 0, 10)}), (2.05, {'body': {'r': (0, 0, -26), 'p': (0, 0, 0)}}), (2.3, {'body': {'r': (0, 0, -8), 'p': (0, 0, 0)}})])
c.move('PEN', 1.5, [(0.3, {**arm(20, -30, 0, 60, 0, 0), 'chest': (-4, -34, 0), 'head': (0, 30, 0), 'quill': (-70, 0, 0)}), (0.76, {**arm(24, -46, 0, 74, 0, 0), 'chest': (-6, -44, 0), 'quill': (-70, 0, 0)}), (0.86, {**arm(-10, 74, 0, -44, 0, -6), 'chest': (20, 30, 0), 'head': (0, -26, 0), 'quill': (-70, 0, 0), 'body': {'p': (0, 0, -6)}}), (1.1, {**arm(-10, 60, 0, -34), 'body': {'p': (0, 0, -5)}})])
c.move('MARGIN', 1.7, [(0.35, {**arm(10, 60, 0, 0, 0, 30), 'quill': (20, 0, 0), 'chest': (10, -20, 0)}), (0.95, {**arm(10, 30, 0, -20, 0, 40), 'quill': (40, 0, 0), 'chest': (26, -34, 0)}), (1.15, {**arm(10, 40, 0, -30, 0, -40), 'chest': (26, 34, 0)}), (1.4, {'chest': (16, 20, 0)})])
c.move('REFUTED', 3, [(0, none('page')), (0.15, {'chest': (-26, 0, 8), 'head': (-24, 0, 0), **arm(100, 90, 20, 20, 40, 40), 'body': {'p': (0, 0, 4)}, 'page': {'s': (1, 1, 1), 'p': (0, 4, -3)}}), (0.6, {'chest': (20, 0, -8), **arm(50, 30, -20, -20, 30, 20), 'page': {'s': (1, 1, 1), 'p': (4, -8, -8), 'r': (60, 40, 0)}}), (1.2, {'chest': (36, 14, 0), **arm(40, 60, -20, -30, 0, 0), 'page': {'s': (1, 1, 1), 'p': (-3, -20, -9), 'r': (80, -30, 0)}}), (1.3, none('page')), (1.9, {'chest': (38, -16, 0), **arm(60, 40, -30, -20)}), (2.6, {'chest': (12, 0, 0), **arm(20, 20, 60, 60, -20, -20)}), (3, none('page'))])
c.move('DEATH', 3, [(0.4, {'chest': (-12, 0, 0), 'head': (-20, 0, 0), **arm(20, 20)}), (1.2, {**arm(30, 10, 60, 0, -14), 'chest': (16, 0, 0), 'head': (20, 0, 0)}), (2.0, {'robe': {'s': (1.15, 0.55, 1.15), 'p': (0, -9, 0)}, 'chest': (34, 0, 0), 'head': (24, 0, 0)}), (3, {'robe': {'s': (1.4, 0.2, 1.4), 'p': (0, -16, 0)}, 'chest': (64, 0, 0), 'head': (30, 0, 0), **arm(-20, -20, 0, 0, 40, 40), **none('page')})], ends=True)
for name, *_, tr in c.moves:
    if name not in ('READS', 'REFUTED'): tr[('page', 's')] = [(0.0, .01, .01, .01)]

# ---- The Hinderer: a quarter of a broken wheel, with one eye, that gets in the way ----
IRON = hexes('17161a 242228 35323a 4a464f 625e68 7f7b84')
RUST = hexes('2a1712 41231a 5b3322 74452b 8f5d3b')
rim = iron(IRON, rust=RUST, worn=0.7)
h = Sculpt('Hinderer', 'chokmah/hinderer', seed=112, note='A broken arc of wheelwork. It lies in the way.')
h.part('body', None, (0, 24, 0))
R, N = 52, 7
h.part('arc', 'body', (0, -4, 0))
for i in range(N):
    a = math.radians(-54 + 108 * i / (N - 1))
    # Set on its back like a rocker, thick at the middle and broken off at both ends.
    x, y = R * math.sin(a), -R * (1 - math.cos(a)) * 1.0
    w = 18
    bits = [(-w / 2, -9, -7, w, 11, 14, rim), (-w / 2 + 1, -11, -5, w - 2, 3, 10, metal(BRASS, base=1.4, stain=RUST)), (-w / 2, -5, -8, w, 4, 16, iron(IRON, worn=1.6))]
    if i % 2 == 0: bits += [(-2, -20 if i not in (0, 6) else -14, -2, 4, 11, 4, iron(IRON, rust=RUST))]
    if i in (0, N - 1): bits += [(-w / 2 + (-3 if i == 0 else w - 1), -7 + j * 3, -5 + j * 3, 4, 3, 4, rim) for j in range(3)]
    h.part(f'length_{i}', 'arc', (x, y, 0), *bits, rot=(0, 0, -math.degrees(a)))
    for j in range(2): h.paint(f'length_{i}', 0, 'front', 3 + j * 9, 3, ['.b.', 'bwb', '.b.'], {'b': BRASS[4], 'w': BRASS[6]})
h.part('socket', 'arc', (0, -18, 0), (-10, -10, -6, 20, 20, 12, rim), (-8, -12, -5, 16, 24, 10, metal(BRASS, base=1.4, stain=RUST)))
# A collar of brass round the hole, eight-sided, and the ball bulging out of it.
bezel = metal(BRASS, base=3.4, stain=RUST)
h.part('bezel', 'socket', (0, 0, -6), (-5.5, -11, -3, 11, 3, 4, bezel), (-5.5, 8, -3, 11, 3, 4, bezel), (-11, -5.5, -3, 3, 11, 4, bezel), (8, -5.5, -3, 3, 11, 4, bezel), *[(x, y, -2.6, 4, 4, 3.6, bezel) for x in (-9, 5) for y in (-9, 5)])


def ball(p):
    """The white of it, yellowing toward the back, with veins that come round from there and give out."""
    x, y = p.x - p.w / 2 + 0.5, p.y - p.h / 2 + 0.5
    if p.face != 'front': return (176, 150, 142)
    d, a = math.hypot(x, y), math.atan2(y, x)
    if d > 4.6 and abs(math.sin(a * 3.5 + math.sin(d * 1.1) * 0.5)) < 0.05 + 0.05 * (d - 4.6): return (190, 70, 66)
    return (240, 238, 234) if d < 6 else (226, 214, 204) if d < 7.4 else (200, 176, 164)


h.part('eye', 'socket', (0, 0, -3), (-8, -5, -3.4, 16, 10, 7, ball), (-5, -8, -3.4, 10, 16, 7, ball), (-7, -7, -3.8, 14, 14, 7, ball), (-5, -5, -4.8, 10, 10, 2, flat((236, 234, 230), 3)), (-3, -3, -5.4, 6, 6, 1, flat(INK[0])))
IRIS = {'o': (24, 40, 84), 'b': (44, 126, 214), 'c': (120, 200, 255), 'g': BRASS[5], 'k': INK[0], 'w': (255, 255, 255)}
# Blue, spoked like a wheel, with a thin ring of brass next the black.
h.paint('eye', 3, 'front', 0, 0, ['..oooooo..', '.obcbbcbo.', 'obbcbbcbbo', 'occgggggco', 'obbgkkgbbo', 'obbgkkgbbo', 'ocggggggco', 'obbcbbcbbo', '.obcbbcbo.', '..oooooo..'], IRIS, 'bcg')
h.paint('eye', 4, 'front', 0, 0, ['.gggg.', 'gkkkkg', 'gkwkkg', 'gkkkkg', 'gkkkkg', '.gggg.'], IRIS, 'gw')
for n, y in (('lid_top', -8), ('lid_low', 8)): h.part(n, 'socket', (0, y, -8), (-8.5, -1 if y < 0 else -8, -1, 17, 9, 2, iron(IRON, rust=RUST, base=2)), rot=(-86 if y < 0 else 86, 0, 0))
for i in range(4): h.part(f'chain_{i}', 'length_0' if i == 0 else f'chain_{i - 1}', (-8, -2, 4) if i == 0 else (0, 6, 0), (-1.5, 0, -0.5, 3, 7, 1, iron(IRON)), (-0.5, 0, -1.5, 1, 7, 3, iron(IRON)), rot=(0, 0, 40 if i == 0 else -10))
eye = lambda y=0, x=0, lid=0: {'eye': {'p': (0, 0, 0), 'r': (x, y, 0)}, 'lid_top': (lid, 0, 0), 'lid_low': (-lid, 0, 0)}
roll = lambda a: {'body': {'r': (0, 0, a), 'p': (-a * 0.9, 0, 0)}}
h.move('IDLE', 5, [(0, {**roll(0), **eye()}), (1.2, {**roll(5), **eye(14)}), (2.5, {**roll(0), **eye(0, 10)}), (2.6, eye(0, 10, 84)), (2.75, eye(0, 6)), (3.8, {**roll(-5), **eye(-14)}), (5, {**roll(0), **eye()})], loop=True)
h.move('MOVE', 2.4, [(2.4 * i / 8, {'body': {'r': (0, 0, 45.0 * i), 'p': (0, 30, 0)}, **eye()}) for i in range(9)], loop=True)
h.move('SETTLED', 5, [(0, {**roll(0), **eye()}), (2.4, {**roll(1), **eye(6)}), (2.5, eye(6, 0, 84)), (2.65, eye(6)), (5, {**roll(0), **eye()})], loop=True)
h.move('SETTLES', 1.6, [(0, {**roll(26)}), (0.3, roll(-18)), (0.6, roll(12)), (0.85, roll(-7)), (1.1, roll(4)), (1.3, roll(-2))])
h.move('TAKES_IN', 2, [(0, eye()), (0.3, {**eye(0, 0, 20)}), (1.8, {**eye(28, 0, 34)}), (2, eye(28))], ends=True)
h.move('LEANS', 1.4, [(0.3, {'body': {'r': (-6, 0, 0), 'p': (0, 0, 3)}}), (0.6, {'body': {'r': (14, 0, 0), 'p': (0, 0, -8)}, **eye(0, 0, 40)}), (1.0, {'body': {'r': (8, 0, 0), 'p': (0, 0, -5)}})])
h.move('FOOLED', 2, [(0.2, {**eye(-30, 0), **roll(-8)}), (0.4, eye(30)), (0.6, eye(-30)), (0.8, eye(30)), (1.1, {**eye(0, 20, 50), **roll(6)}), (1.6, eye(0, 24, 60))])
h.move('DEATH', 2.4, [(0.3, eye(0, 0, -6)), (1.4, {**eye(0, 10, 60), **roll(4)}), (2.4, {**eye(0, 14, 88), **roll(0)})], ends=True)

# ---- Ladon: eight sleepers round one dead tree ----
SILVER = hexes('2a3036 414951 5d6770 7d8890 a0abb0 c4cccd e2e6e3')
DEAD = hexes('26201c 3a312b 53473e 6e6054 8a7a6b')
GOLDEN = hexes('4a3a18 6e5722 95773a b89a56 d2ba7c')
def plain(p, base=3.0):
    """Small scales, only just told apart, and a soft light along the top of it."""
    t = base + p.light * 0.7 + 0.5 * p.noise(p.X, p.Y, p.Z, 6) + (0.45 if (p.x + 2 * (p.y // 2 % 2)) % 4 < 2 else -0.15) - (0.35 if p.y % 2 else 0)
    return pick(SILVER, min(5, t))


pale = lambda p: plain(p, 4.4)


def coil_skin(p):
    """Dark diamonds down the back of it, and pale beneath, so that it's a snake and not a wall."""
    if p.face == 'bottom': return pale(p)
    if p.face in ('left', 'right'): return plain(p)
    across = abs(p.y - p.h / 2) if p.face == 'top' else p.y + 8
    along = abs((p.x + 40 * (p.face == 'back')) % 22 - 11)
    if p.face != 'top' and p.y > p.h * 0.62: return pale(p)
    d = along * 0.8 + across * 0.75
    if d < 7: return pick(SILVER, 0.6 + p.r.uniform(-0.4, 0.5) + (p.y % 2) * 0.5)
    if d < 8.4: return SILVER[5]
    return plain(p)


l = Sculpt('Ladon', 'netzach/ladon', seed=113, note='Eight heads round a tree, and one of them awake. Built at half size.')
l.part('body', None, (0, 24, 0))
l.part('tree', 'body', (0, 0, 0), (-6, -40, -6, 12, 40, 12, wood(DEAD)), (-9, -5, -9, 18, 5, 18, wood(DEAD)), (-5, -56, -4, 9, 18, 9, wood(DEAD)))
for i in range(6):
    a = 60 * i + 17
    q = math.radians(a)
    l.part(f'bough_{i}', 'tree', (3 * math.cos(q), -42 - (i % 3) * 6, 3 * math.sin(q)), (-2, -26, -2, 4, 27, 4, wood(DEAD)), rot=(math.degrees(math.sin(q)) * 0.9, 0, math.degrees(math.cos(q)) * -0.9))
    l.part(f'twig_{i}', f'bough_{i}', (0, -24, 0), (-1, -18, -1, 2, 19, 2, wood(DEAD)), rot=(-30 * math.sin(q), 0, 34 * math.cos(q)))
    l.part(f'twig_b_{i}', f'bough_{i}', (0, -14, 0), (-1, -14, -1, 2, 15, 2, wood(DEAD)), rot=(40 * math.cos(q), 0, 40 * math.sin(q)))
# Loops of it, three blocks through, with gaps between them you can walk by.
RINGS = ((66, 20, 14, 34, 296), (38, 18, 10, 200, 304), (15, 13, 6, 20, 330))
for ring, (r, th, n, start, far) in enumerate(RINGS):
    for i in range(n):
        a = math.radians(start + far * i / n)
        wide = 2 * math.pi * r * far / 360 / n + 7
        # The end of each loop thins and slips under the next one in.
        k = 1 - 0.45 * max(0, (i - n + 3) / 3) if ring else 1 - 0.75 * max(0, (3 - i) / 3)
        t = th * k
        c_ = 2 * round(t * 0.13)
        l.part(f'coil_{ring}_{i}', 'body', (r * math.cos(a), -t / 2 - (12 if ring == 2 else 0), r * math.sin(a)),
               (-wide / 2, -t / 2 + 2 * c_, -t / 2, wide, t - 4 * c_, t, coil_skin), (-wide / 2, -t / 2 + c_, -t / 2 + c_, wide, t - 2 * c_, t - 2 * c_, coil_skin), (-wide / 2, -t / 2, -t / 2 + 2 * c_, wide, t, t - 4 * c_, coil_skin), rot=(0, -math.degrees(a) - 90, 0))
for i in range(8):
    a = 45 * i + 10
    q, r = math.radians(a), (66 if i % 2 else 38)
    x, z = r * math.cos(q), r * math.sin(q)
    turn = -a - 90 + (24 if i % 3 else -30)
    l.part(f'neck_{i}', 'body', (x, -21, z), (-5, -8, -14, 10, 10, 16, coil_skin), rot=(-20, turn, 0))
    l.part(f'neck_b_{i}', f'neck_{i}', (0, -3, -13), (-4.5, -5, -13, 9, 9, 15, coil_skin), rot=(22, 14, 0))
    l.part(f'head_{i}', f'neck_b_{i}', (0, -1, -12), (-6, -5, -12, 12, 7, 13, coil_skin), (-4, -4, -19, 8, 5, 8, coil_skin), (-6.5, -6, -7, 2, 3, 7, horn(SILVER[:5], along='z')), (4.5, -6, -7, 2, 3, 7, horn(SILVER[:5], along='z')), rot=(8, 0, 0))
    l.part(f'jaw_{i}', f'head_{i}', (0, 2, -1), (-5, 0, -11, 10, 3, 12, pale), (-3, 0, -17, 6, 2, 7, pale))
    for side, k in (('left', 1), ('right', -1)):
        # Shut, a dark line. Awake, the only warm light in the place.
        l.part(f'eye_{i}_{side}', f'head_{i}', (6.2 * k, -2.5, -8), (-0.6, -1.5, -2.5, 1.2, 3, 5, lit(lambda p: (24, 12, 6) if p.face in ('left', 'right') and p.x == 2 else (250, 166, 52))))
        l.part(f'lid_{i}_{side}', f'head_{i}', (6.2 * k, -2.5, -8), (-0.9, -2, -3, 1.8, 4, 6, lambda p: SILVER[0] if p.y == 2 else SILVER[2]))
    l.part(f'apple_{i}', 'body', (x * 1.02 + 11 * math.cos(q + 1.2), -20 if i % 2 else -18, z + 11 * math.sin(q + 1.2)), (-3, -6, -3, 6, 6, 6, metal(GOLDEN, shine=0.8)), (-0.5, -8, -0.5, 1, 2, 1, flat(DEAD[1])))
SHUT = {}
for i in range(8): SHUT |= {f'eye_{i}_{q}': {'s': (0.01, 0.01, 0.01)} for q in ('left', 'right')}


def breath(t): return {f'neck_{i}': (3 * math.sin(6.283 * (t + i / 8)), 0, 0) for i in range(8)} | {f'jaw_{i}': (4 + 4 * math.sin(6.283 * (2 * t + i / 5)), 0, 0) for i in range(8)}


l.move('IDLE', 6, [(6 * i / 12, {**breath(i / 12), **{f'coil_{r}_{j}': {'s': (1, 1 + 0.025 * math.sin(6.283 * (i / 12 + j / 10)), 1)} for r, (*_, n, _, _) in enumerate(RINGS) for j in range(n)}}) for i in range(13)], loop=True)
l.move('MOVE', 1, [(0, breath(0)), (1, breath(0))], loop=True)
for i in range(8):
    up = {f'lid_{i}_{q}': {'s': (0.01, 0.01, 0.01)} for q in ('left', 'right')}
    # One awake: up off the coils, looking at three places, and a yawn before it hands over.
    l.move(f'WATCH_{i + 1}', 12, [(12 * j / 6, {**breath(j / 6), f'neck_{i}': (-34, 0, 0), f'neck_b_{i}': (10, (-34, -34, 0, 0, 34, 34, -34)[j], 0), f'head_{i}': (18, (-14, -14, 0, 0, 14, 14, -14)[j], 0), f'jaw_{i}': (0, 0, 0), **up}) for j in range(7)], loop=True)
l.move('YAWN', 2, [(2 * j / 4, {**breath(j / 4), **{f'jaw_{i}': ((6, 40, 54, 20, 6)[j], 0, 0) for i in range(8)}, **{f'head_{i}': ((0, -20, -28, -6, 0)[j], 0, 0) for i in range(8)}}) for j in range(5)])
l.move('ALL_AWAKE', 3, [(0, {}), (0.4, {**{f'neck_{i}': (-46, 0, 0) for i in range(8)}, **{f'head_{i}': (24, 0, 0) for i in range(8)}}), (3, {**{f'neck_{i}': (-40, 0, 0) for i in range(8)}, **{f'head_{i}': (20, 0, 0) for i in range(8)}})], ends=True)
l.move('DEATH', 2, [(0, breath(0)), (2, breath(0))], ends=True)
for name, *_, tr in l.moves:
    who = int(name[-1]) - 1 if name.startswith('WATCH') else None
    for i in range(8):
        for q in ('left', 'right'):
            if name == 'ALL_AWAKE' or i == who: tr[(f'lid_{i}_{q}', 's')] = [(0.0, .01, .01, .01)]
            else: tr[(f'eye_{i}_{q}', 's')] = [(0.0, .01, .01, .01)]

# ---- One of the Unkindness: half as large again as an honest raven, and its eyes are somebody's ----
FEATHER = hexes('060709 0d0f13 171a20 242932 363d4a 4e5868')
r = Sculpt('UnkindRaven', 'netzach/unkind_raven', seed=114, note='One of seven, with the eyes of a man.')
r.part('body', None, (0, 24, 0))
plume = feathers(FEATHER, w=2, h=3)
r.part('trunk', 'body', (0, -9, 0), (-4, -4, -6, 8, 8, 12, plume), (-3, -5, -4, 6, 10, 9, plume), rot=(-16, 0, 0))
r.part('head', 'trunk', (0, -3, -6), (-3.5, -6, -6, 7, 7, 7, plume), (-2, -7, -4, 4, 2, 6, plume), (-3, 0, -5, 6, 5, 4, fur(FEATHER, ragged=3)), rot=(16, 0, 0))
r.part('beak', 'head', (0, -3, -6), (-1.5, -1, -7, 3, 2, 7, horn(FEATHER, along='z', base=3)), (-1, 0, -9, 2, 2, 3, horn(FEATHER, along='z', base=2)))
r.part('beak_low', 'head', (0, -1, -6), (-1, 0, -6, 2, 1, 6, horn(FEATHER, along='z', base=2)))
for side, k in (('left', 1), ('right', -1)):
    r.part(f'eye_{side}', 'head', (3.5 * k, -3.5, -3.5), (-0.4, -1.5, -2, 0.8, 3, 4, flat((232, 228, 216))))
    r.paint(f'eye_{side}', 0, side if k < 0 else 'left', 0, 0, ['wbbw', 'wb#w', 'wbbw'], {'w': (240, 236, 226), 'b': (112, 150, 176), '#': (8, 10, 14)})
    x = lambda a, w: a if k > 0 else -a - w
    r.part(f'wing_{side}', 'trunk', (4 * k, -3, -3), (x(0, 13), -0.5, -2, 13, 1, 13, plume), (x(0, 13), -1, -3, 13, 2, 2, plume))
    r.part(f'tip_{side}', f'wing_{side}', (13 * k, 0, 0), (x(0, 12), -0.5, -2, 12, 1, 11, lambda p: None if p.face in ('top', 'bottom') and (p.y if p.face == 'top' else p.h - 1 - p.y) > 5 and (p.x % 3 == 2) else plume(p)))
    r.part(f'leg_{side}', 'trunk', (2 * k, 4, 1), (-0.5, 0, -0.5, 1, 5, 1, flat(FEATHER[4])), (-1.5, 5, -2.5, 3, 1, 3, flat(FEATHER[3])), rot=(16, 0, 0))
r.part('tail', 'trunk', (0, -1, 6), (-2.5, -0.5, 0, 5, 1, 10, plume), rot=(-6, 0, 0))
fold_ = {'wing_left': (0, 0, 78), 'tip_left': (0, -70, 0), 'wing_right': (0, 0, -78), 'tip_right': (0, 70, 0)}
fly = lambda a, b=None: {'wing_left': (0, 0, -a), 'wing_right': (0, 0, a), 'tip_left': (0, 0, -(a * 0.6 if b is None else b)), 'tip_right': (0, 0, (a * 0.6 if b is None else b))}
legs_up = {'leg_left': (70, 0, 0), 'leg_right': (70, 0, 0)}
r.move('IDLE', 0.6, [(0, {**fly(48), **legs_up, 'body': {'p': (0, -1, 0)}}), (0.18, {**fly(4, -26), 'body': {'p': (0, 1, 0)}}), (0.32, {**fly(-36, -10), 'body': {'p': (0, 2, 0)}}), (0.46, {**fly(0, 40)}), (0.6, {**fly(48), **legs_up, 'body': {'p': (0, -1, 0)}})], loop=True)
r.move('MOVE', 0.5, [(0, {**fly(50), **legs_up, 'trunk': (10, 0, 0)}), (0.16, fly(4, -26)), (0.28, fly(-40, -10)), (0.4, fly(0, 40)), (0.5, {**fly(50), **legs_up, 'trunk': (10, 0, 0)})], loop=True)
r.move('PERCH', 3, [(0, fold_), (0.5, {**fold_, 'head': (0, 30, 10)}), (1.2, {**fold_, 'head': (0, 28, 12)}), (1.35, {**fold_, 'head': (0, -30, -8)}), (2.2, {**fold_, 'head': (0, -34, -10)}), (2.35, {**fold_, 'head': (6, 0, 0)}), (3, fold_)], loop=True)
r.move('STOOP', 0.8, [(0, {**fly(30), **legs_up}), (0.2, {'wing_left': (0, -40, -20), 'wing_right': (0, 40, 20), 'tip_left': (0, -50, 0), 'tip_right': (0, 50, 0), 'trunk': (40, 0, 0), **legs_up}), (0.8, {'wing_left': (0, -44, -14), 'wing_right': (0, 44, 14), 'tip_left': (0, -54, 0), 'tip_right': (0, 54, 0), 'trunk': (44, 0, 0), 'beak_low': (16, 0, 0), **legs_up})], ends=True)
r.move('CARRY', 0.7, [(0, {**fly(60), 'trunk': (-16, 0, 0), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)}), (0.25, {**fly(0, -30), 'body': {'p': (0, 2, 0)}}), (0.4, fly(-50, -14)), (0.55, {**fly(6, 50), 'body': {'p': (0, 0, 0)}}), (0.7, {**fly(60), 'trunk': (-16, 0, 0), 'leg_left': (0, 0, 0), 'leg_right': (0, 0, 0)})], loop=True)
r.move('CLING', 0.5, [(0, {**fly(30), 'head': (20, 0, 0), 'trunk': (-50, 0, 0)}), (0.12, {**fly(-10), 'head': (-10, 0, 0)}), (0.25, {**fly(30), 'head': (24, 0, 0)}), (0.37, fly(-10)), (0.5, {**fly(30), 'head': (20, 0, 0), 'trunk': (-50, 0, 0)})], loop=True)
r.move('DEATH', 1.2, [(0, fly(30)), (0.3, {**fly(60), 'trunk': (30, 0, 60)}), (0.7, {**fly(20), 'trunk': (10, 40, 150)}), (1.2, {'wing_left': (0, 20, 20), 'wing_right': (0, -30, -24), 'tip_left': (0, 30, 0), 'tip_right': (0, -40, 0), 'trunk': {'r': (0, 60, 180), 'p': (0, -5, 0)}})], ends=True)
# ---- What shows of them on whatever they've got into ----
u = Sculpt('RavenRuff', 'netzach/raven_ruff', seed=115, note='Black feathers at the neck and wrists of a body seven ravens are wearing.')
u.part('body', None, (0, 24, 0))
u.part('collar', 'body', (0, -24, 0), *[(8 * math.sin(math.radians(i * 45)) - 2, -2, 6 * math.cos(math.radians(i * 45)) - 1, 4, 6, 2, plume) for i in range(8)], (-5, -1, -3, 10, 3, 6, plume))
for side, k in (('left', 1), ('right', -1)): u.part(f'cuff_{side}', 'body', (6 * k, -14, 0), (-3, -1, -3, 6, 3, 6, plume), (-3.5, 1, -3.5, 7, 2, 7, fur(FEATHER, ragged=2)))
for q in (c, r): q.settle(but=('IDLE', 'MOVE', 'STOOP', 'CLING', 'CARRY') if q is r else ())
h.settle(stick=('IDLE', 'MOVE', 'SETTLES'))
MADE = [c, h, l, r, u]
