"""The harmless and half-harmless ones of Yesod's high islands."""
from sculpt import *

sides = (('left', 1), ('right', -1))
SKIN = hexes('4a3f3b 6b5a52 8a766a a9948a c4b1a3')
RAG = hexes('17181d 23252c 32353e 454953 5b606b 747a85')
SACK = hexes('2f2820 473c2f 625340 7e6c54 9b886d')
CRUST = hexes('5a3a1c 87592b b4803f d8aa66')

# ==== The moon-dog ====
SILVER = hexes('2c3344 46506a 6a7690 94a0b6 bfc9d8 e4eaf2')
HALO = [(150, 180, 230), (206, 226, 252), (246, 250, 255)]
d = Sculpt('MoonDog', 'yesod/moon_dog', seed=223, note='Bold when the Moon is full.')
SOFT = hexes('5b6478 6a748a 7a859b 8a96ab 9ba7bb adb8ca c0cad9 d3dbe6')
SLATE = hexes('2f374a 39435a 45506a 53607b 65728d')
PALE = hexes('a3aec0 b8c2d1 ccd4df dfe5ec')
hide = fur(SOFT, base=3.6, shag=0.7)
stocking = fur(SLATE, base=2.2, shag=0.4)
light = fur(PALE, base=1.7, shag=0.4)
coat = lambda p: light(p) if p.face == 'bottom' or (p.face in ('left', 'right') and p.h > 5 and p.y >= p.h - 2) else hide(p)
saddle = lambda p: stocking(p) if p.face == 'top' or p.y == 0 else hide(p)
fore = lambda p: stocking(p) if p.y > 4 or p.y == 4 and p.x % 2 else hide(p)
d.part('body', None, (0, 24, 0))
d.part('trunk', 'body', (0, -15, 0), (-3, -4, -8, 6, 9, 8, coat), (-2.5, -4, 0, 5, 6, 9, coat), (-2, -5, -7, 4, 2, 15, saddle))
d.part('neck', 'trunk', (0, -2, -7), (-2, -6, -2, 4, 8, 4, coat), rot=(30, 0, 0))
d.part('head', 'neck', (0, -5, -0.5), (-2.5, -3, -3, 5, 5, 5, coat), (-1.5, -1, -8, 3, 2, 5, light), (-1, -1.4, -8.4, 2, 1.4, 1, flat((20, 22, 34))), rot=(-30, 0, 0))
d.part('jaw', 'head', (0, 1, -3), (-1, 0, -4.6, 2, 1, 5, light))
d.paint('head', 0, 'front', 0, 1, ['Yk.kY'], {'Y': HALO[2], 'k': SLATE[0]}, 'Y')
# The ring, of hairs that stand out all round, brightest at two places.
N = 12
for i in range(N):
    a = 360 * i / N
    hot = i in (3, 9)
    d.part(f'ray_{i}', 'neck', (0, -3, 1), (-1.5, -9 - (i % 2), 0, 3, 7 + (i % 2), 1, lambda p, hot=hot: None if p.y == 0 and p.x != 1 else ((HALO[1 if hot else 0]), hot or p.y < 2) if p.y < 3 else PALE[2 if hot else 1] if p.y < 5 else SOFT[4]), rot=(6, 0, a))
for q, k in sides:
    d.part(f'ear_{q}', 'head', (1.8 * k, -2.6, 0.5), (-1, -5, -0.5, 2, 5, 1, lambda p: (150, 112, 128) if p.face == 'front' and p.y > 1 and p.x == (0 if k > 0 else 1) else stocking(p)), rot=(-8, 0, 12 * k))
    for end, z in (('front', -6), ('back', 7)):
        n = f'{end}_{q}'
        d.part(f'leg_{n}', 'trunk', (2 * k, 2, z), (-1.5, -2, -1.5 if end == 'front' else -2, 3, 8, 3 if end == 'front' else 4, fore))
        d.part(f'shin_{n}', f'leg_{n}', (0, 6, 0), (-1, 0, -1, 2, 7, 2, stocking), (-1.5, 6, -2, 3, 1, 3, stocking))
d.part('tail', 'trunk', (0, -3, 9), (-1, 0, -1, 2, 7, 2, hide), rot=(40, 0, 0))
d.part('tail_tip', 'tail', (0, 6, 0), (-1.5, 0, -1.5, 3, 7, 3, fur(PALE, shag=0.6, ragged=3)), rot=(20, 0, 0))
ruff = lambda s_: {f'ray_{i}': {'s': (1, s_, 1)} for i in range(N)}


def lope(t, a=30):
    out = {}
    for n, f in (('front_left', 0), ('back_right', 0.05), ('front_right', 0.5), ('back_left', 0.55)):
        q = 6.283 * (t + f)
        out |= {f'leg_{n}': (a * math.sin(q), 0, 0), f'shin_{n}': ((40 if 'front' in n else 30) * max(0, math.cos(q)), 0, 0)}
    return out


d.move('IDLE', 4, [(0, ruff(1)), (0.8, {'ear_left': (0, 30, 0), 'head': (0, 20, 0)}), (1.6, {'ear_right': (0, -30, 0), 'head': (0, 24, 12)}), (2.0, {**ruff(0.92), 'tail': (0, 0, 12)}), (2.6, {'head': (0, -22, 0), 'ear_left': (0, 0, 0)}), (3.2, {'tail': (0, 0, -12)}), (4, {**ruff(1), 'head': (0, 0, 0), 'ear_right': (0, 0, 0), 'tail': (0, 0, 0)})], loop=True)
d.move('MOVE', 0.8, [(0.8 * i / 8, {**lope(i / 8), 'trunk': {'p': (0, 0.6 * math.sin(math.pi * i / 2), 0)}, 'tail': (0, 0, 8 * math.sin(math.pi * i / 4))}) for i in range(9)], loop=True)
gather = {'leg_front_left': (40, 0, 0), 'leg_front_right': (34, 0, 0), 'leg_back_left': (-44, 0, 0), 'leg_back_right': (-38, 0, 0), 'shin_front_left': (10, 0, 0), 'shin_front_right': (10, 0, 0), 'body': {'p': (0, 0, 0), 'r': (4, 0, 0)}, 'neck': (24, 0, 0), 'tail': (30, 0, 0)}
reach = {'leg_front_left': (-62, 0, 0), 'leg_front_right': (-54, 0, 0), 'leg_back_left': (56, 0, 0), 'leg_back_right': (50, 0, 0), 'shin_front_left': (0, 0, 0), 'shin_front_right': (0, 0, 0), 'body': {'p': (0, 4, 0), 'r': (-5, 0, 0)}, 'neck': (40, 0, 0), 'tail': (50, 0, 0)}
d.move('RUN', 0.5, [(0, gather), (0.22, reach), (0.36, {**reach, 'body': {'p': (0, 1.4, 0), 'r': (3, 0, 0)}}), (0.5, gather)], loop=True)
d.move('HOWL', 3, [(0, ruff(1)), (0.5, {'neck': (20, 0, 0), 'head': (10, 0, 0), **ruff(0.7)}), (1.0, {'neck': (-34, 0, 0), 'head': (-52, 0, 0), 'jaw': (24, 0, 0), **ruff(1.35), 'trunk': (-6, 0, 0)}), (1.5, {'head': (-56, 6, 0), 'jaw': (20, 0, 0), **ruff(1.25)}), (2.0, {'head': (-52, -6, 0), 'jaw': (26, 0, 0), **ruff(1.4)}), (2.5, {'jaw': (0, 0, 0), 'head': (-20, 0, 0)}), (3, ruff(1))])
d.move('BITE', 0.8, [(0.18, {'body': {'p': (0, -2, 3), 'r': (8, 0, 0)}, 'neck': (-14, 0, 0), 'jaw': (10, 0, 0)}), (0.27, {'body': {'p': (0, 4, -4), 'r': (-14, 0, 0)}, 'jaw': (40, 0, 0), 'neck': (24, 0, 0), 'leg_front_left': (-50, 0, 0), 'leg_front_right': (-50, 0, 0), 'leg_back_left': (40, 0, 0), 'leg_back_right': (40, 0, 0)}), (0.34, {'jaw': (0, 0, 0), 'neck': (36, 0, 0), 'head': (10, 0, 0)}), (0.55, {'body': {'p': (0, 0, -1), 'r': (4, 0, 0)}, 'leg_front_left': (0, 0, 0), 'leg_front_right': (0, 0, 0), 'leg_back_left': (0, 0, 0), 'leg_back_right': (0, 0, 0)})])
low = {'body': {'p': (0, -3, 0)}, 'trunk': (10, 0, 0), 'leg_front_left': (-44, 0, 0), 'leg_front_right': (-40, 0, 0), 'shin_front_left': (50, 0, 0), 'shin_front_right': (50, 0, 0), 'leg_back_left': (-24, 0, 0), 'leg_back_right': (-24, 0, 0), 'shin_back_left': (30, 0, 0), 'shin_back_right': (30, 0, 0), 'neck': (30, 0, 0), 'ear_left': (-60, 0, 0), 'ear_right': (-60, 0, 0), 'tail': (-30, 0, 0), 'tail_tip': (-40, 0, 0)}
d.move('COWER', 3, [(0, {**low, **ruff(0.45), 'head': (-10, 0, 0)}), (0.7, {'body': {'p': (0, -3, -1.5)}, 'head': (-20, 10, 0)}), (1.0, {'body': {'p': (0, -3.4, 0.6)}, 'head': (4, -8, 0)}), (2.0, {'head': (-16, 0, 0), 'body': {'p': (0, -3, 0)}}), (3, {**low, **ruff(0.45), 'head': (-10, 0, 0)})], loop=True)
sit = {'trunk': {'r': (-36, 0, 0), 'p': (0, -5, 1)}, 'neck': (28, 0, 0), 'leg_front_left': (36, 0, 0), 'leg_front_right': (36, 0, 0), 'leg_back_left': (-44, 0, 0), 'leg_back_right': (-44, 0, 0), 'tail': (66, 0, 0)}
d.move('SIT', 5, [(0, {**sit, **ruff(1)}), (1, {'head': (0, 0, 18), 'ear_left': (0, 0, 20)}), (2.2, {'head': (0, 14, 16)}), (2.6, {'tail': (66, 0, 26)}), (2.9, {'tail': (66, 0, -26)}), (3.2, {'tail': (66, 0, 20), 'head': (0, -12, 0)}), (5, {**sit, **ruff(1), 'head': (0, 0, 0), 'ear_left': (0, 0, 0)})], loop=True)
d.move('DEATH', 1.2, [(0, ruff(1)), (0.35, {**low, 'head': (0, 0, 0)}), (0.8, {'body': {'p': (0, -5, 0), 'r': (0, 0, 60)}, **ruff(0.4)}), (1.2, {'body': {'p': (0, 0, 0), 'r': (0, 0, 88)}, 'neck': (70, 0, 0), 'head': (30, 0, 0), 'leg_front_left': (-60, 0, 0), 'leg_front_right': (-60, 0, 0), 'leg_back_left': (-70, 0, 0), 'leg_back_right': (-70, 0, 0), 'shin_back_left': (90, 0, 0), 'shin_back_right': (90, 0, 0), 'shin_front_left': (90, 0, 0), 'shin_front_right': (90, 0, 0), 'tail': (-70, 0, 0), **ruff(0.2)})], ends=True)

# ==== The enchanter: nothing on him matches, and nothing on him was his ====
MOSS = hexes('2b3326 414c36 5a684a 798a62')
BARK = hexes('2a211b 41342a 5b4a3b 78644f')
PLUM = hexes('2a1b33 40294d 5b3b69 7a5589 9c78a8')
FLESH = hexes('6f5a55 957c72 b89d8f d8c0b0')
e = Sculpt('Enchanter', 'yesod/enchanter', seed=224, note='He is no longer sure which parts were his.')
e.part('body', None, (0, 24, 0))
e.part('hips', 'body', (0, -17, 0), (-4, -2, -2.5, 8, 5, 5, cloth(PLUM)))
# One leg is a man's in a stocking, and the other is a table's.
e.part('leg_left', 'hips', (2.5, 2, 0), (-1.5, 0, -1.5, 3, 8, 3, cloth(hexes('7e2f35 a54a49 c97064')))); e.part('shin_left', 'leg_left', (0, 8, 0), (-1.2, 0, -1.2, 2.4, 6, 2.4, cloth(hexes('b9b1a0 d5cebd ece7da'))), (-1.6, 5, -4, 3, 2, 6, skin(hexes('17130f 2a231b 40372b'))))
e.part('leg_right', 'hips', (-2.5, 2, 0), (-1.5, 0, -1.5, 3, 7, 3, wood(BARK))); e.part('shin_right', 'leg_right', (0, 7, 0), (-1, 0, -1, 2, 6, 2, wood(BARK, base=2.6)), (-1.6, 1, -1.6, 3, 1, 3, wood(BARK)), (-2, 6, -2, 4, 2, 4, metal(hexes('6a4d1c 94702c c49a48'))))
e.part('trunk', 'hips', (0, -2, 0), (-4.5, -12, -3, 9, 12, 6, cloth(PLUM, folds=1.2)), (-5, -12.4, -3.4, 5, 9, 7, cloth(MOSS)), *[(0.6, -10 + i * 3, -3.7, 1, 1, 1, metal(hexes('8d6b28 c79f49 f0d28a'))) for i in range(4)])
e.part('tails', 'trunk', (0, -0.5, 2), (-4.5, 0, 0, 4, 11, 1, cloth(PLUM, torn=2)), (0.5, 0, 0, 4, 9, 1, cloth(MOSS, torn=2)), rot=(10, 0, 0))
e.part('ruff', 'trunk', (0, -12, 0), (-5, -1.6, -4, 10, 2, 8, cloth(hexes('a8a79f c9c8c0 e6e5de f6f5f0'), folds=2)))
# Half a man's, in the wrong half's way: the other side of it was a tree's, and it's been put back too high.
e.part('head', 'ruff', (0, -1, 0), (0, -8, -3, 3.2, 8, 6, skin(FLESH)), (-.2, -4.6, -5.4, 1.2, 1.6, 2.6, skin(FLESH, base=3)), (.4, -8.5, -1.2, 3.3, 5.4, 4.7, fur(hexes('3a2f28 57473a 75624f'))), (-3, -2, -2.6, 3.2, 2.4, 5.2, wood(BARK, base=1.2)))
e.part('half', 'head', (0, -2, 0), (-3.4, -8.4, -3.3, 3.4, 8, 6.4, wood(BARK, base=2.3)), (-3.7, -9.2, -2, 3.2, 1.4, 4.6, fur(MOSS, shag=1.4)), (-2.4, -12, .2, 1, 3.4, 1, wood(BARK)), (-3.6, -11.6, .3, 1.4, .9, .9, wood(BARK, base=2.8)), rot=(0, 0, -5))
e.part('jaw', 'head', (.8, -1, -1), (-1.2, 0, -2.2, 3.2, 1.4, 3, skin(FLESH)))
# Two eyes from two faces, and neither looks down on the other.
e.paint('head', 0, 'front', 0, 3, ['bb.', 'wgw', '..d'], {'b': (58, 44, 36), 'w': (240, 236, 224), 'g': (54, 122, 84), 'd': FLESH[0]})
e.paint('half', 0, 'front', 0, 2, ['kkk', 'kyw', 'kww', '.kk'], {'k': (24, 18, 15), 'w': (238, 226, 170), 'y': (150, 92, 24)})
e.part('ear_left', 'head', (3.2, -4.5, 0), (0, -5, -1, 1, 6, 2, fur(hexes('5d5247 84776a ab9d8e'))), rot=(0, 0, 34))
# The other ear is his own. He'll find it.
e.part('ear_right', 'trunk', (-2.6, -7.4, -3.2), (-1.1, -1.6, -.9, 2.2, 3.2, 1, skin(FLESH, base=2.6)), (-.5, -.9, -1.1, 1, 1.6, .4, skin(FLESH, base=.6)), rot=(0, 0, 14))
e.part('arm_left', 'trunk', (5, -10.5, 0), (-1, -1.5, -1.8, 3.4, 8, 3.6, cloth(PLUM))); e.part('fore_left', 'arm_left', (0.6, 6.5, 0), (-1.2, 0, -1.2, 2.4, 7, 2.4, wood(MOSS, base=1.6)), (-1.6, 0, -1.6, 3.2, 2, 3.2, cloth(hexes('a8a79f c9c8c0 e6e5de'))))
e.part('hand_left', 'fore_left', (0, 7, 0), (-1, 0, -1, 2, 2, 2, wood(BARK)), *[(-1.4 + i, 1.6, -0.6 + (i % 2) * 0.8, 0.8, 4.4 - (i % 2), 0.8, wood(BARK, base=2)) for i in range(4)])
# A hat on a branch, where anybody would hang one.
e.part('hat', 'hand_left', (0.2, 5, 0.2), (-3.5, -.6, -3.5, 7, 1.2, 7, cloth(MOSS)), (-2, .4, -2, 4, 3, 4, cloth(PLUM)), (1.6, 0, 0, 1, 5, 1, feathers(hexes('6f1f26 a03a3a cf6a57'), w=1, h=2)), rot=(8, 0, -14))
e.part('arm_right', 'trunk', (-5, -10.5, 0), (-2.4, -1.5, -1.8, 3.4, 7, 3.6, cloth(hexes('7a5b22 a37c33 c9a04e')))); e.part('fore_right', 'arm_right', (-0.6, 5.5, 0), (-1.4, 0, -1.4, 2.8, 7, 2.8, cloth(hexes('7a5b22 a37c33 c9a04e'))), (-1.8, 5, -1.8, 3.6, 2, 3.6, cloth(hexes('a8a79f c9c8c0 e6e5de'))))
e.part('hand_right', 'fore_right', (0, 7, 0), (-1.4, 0, -1, 2.8, 3, 2, skin(FLESH)), *[(-1.4 + i, 2.6, -0.5, 0.8, 2.4, 0.9, skin(FLESH, base=2.4)) for i in range(3)])
e.part('one', 'hand_left', (0, 6, 0), (-2, -2, -2, 4, 4, 4, stone(hexes('8b94a6 adb5c4 d0d6e0'), rough=1))); e.part('two', 'hand_right', (0, 5, 0), (-2, -2, -2, 4, 4, 4, wood(BARK)))
post = {'arm_left': (0, 0, -168), 'fore_left': (0, 0, 12), 'arm_right': (0, 0, 150), 'fore_right': (0, 0, 24), 'leg_left': (0, 0, 6), 'leg_right': (0, 0, -6), 'head': (-10, 0, 0)}
e.move('IDLE', 6, [(0, post), (2.2, {**post, 'head': (-10, 6, 4)}), (2.4, {'head': (6, 40, 0), 'arm_right': (0, 0, 120)}), (3.0, {'head': (6, 44, 0)}), (3.2, post), (4.6, {'trunk': (0, 0, 3), 'arm_left': (0, 0, -160)}), (6, {**post, 'trunk': (0, 0, 0)})], loop=True)
tip = lambda t: {'leg_left': (-40 * math.sin(6.283 * t), 0, 0), 'leg_right': (40 * math.sin(6.283 * t), 0, 0), 'shin_left': (50 * max(0, math.cos(6.283 * t)), 0, 0), 'shin_right': (50 * max(0, -math.cos(6.283 * t)), 0, 0), 'trunk': (14, 8 * math.sin(6.283 * t), 0), 'arm_left': (-60, 0, -20), 'fore_left': (-70, 0, 0), 'arm_right': (-60, 0, 20), 'fore_right': (-70, 0, 0), 'hand_left': (30, 0, 0), 'hand_right': (30, 0, 0), 'head': (-6, 30 * math.sin(6.283 * t), 0), 'body': {'p': (0, 1.2 * abs(math.sin(6.283 * t)), 0)}}
e.move('MOVE', 1.1, [(1.1 * i / 8, tip(i / 8)) for i in range(9)], loop=True)
out_ = {'arm_left': (-80, 0, -34), 'arm_right': (-80, 0, 34), 'fore_left': (-10, 0, 0), 'fore_right': (-10, 0, 0), 'trunk': (12, 0, 0), 'head': (4, 0, 0)}
cross = {'arm_left': (-88, 0, 44), 'arm_right': (-72, 0, -44), 'trunk': (6, 0, 0)}
none = {'one': {'s': (0.01, 0.01, 0.01)}, 'two': {'s': (0.01, 0.01, 0.01)}}
e.move('SWAP', 1.6, [(0, none), (0.35, {**out_, 'one': {'s': (1, 1, 1)}, 'two': {'s': (1, 1, 1)}}), (0.6, {**out_, 'arm_left': (-84, 0, -44), 'arm_right': (-84, 0, 44)}), (0.72, cross), (0.84, {**cross, 'head': (4, 0, 10)}), (0.96, {**out_, 'head': (0, 0, -12), 'one': {'s': (1, 1, 1)}, 'two': {'s': (1, 1, 1)}}), (1.15, none), (1.3, {'arm_left': (-20, 0, -50), 'arm_right': (-20, 0, 50), 'head': (-10, 0, 0)}), (1.6, none)])
open_ = {'arm_left': (-96, 0, -30), 'arm_right': (-96, 0, 30), 'fore_left': (-52, 0, 0), 'fore_right': (-52, 0, 0), 'hand_left': (-24, 0, 0), 'hand_right': (-24, 0, 0)}
e.move('CAUGHT', 2.2, [(0, out_), (0.1, {**open_, 'body': {'p': (0, 3, 0)}, 'head': (-16, 0, 0), 'half': (0, 0, -14), 'jaw': (30, 0, 0), 'hat': {'p': (0, 0, 0)}}), (0.3, {'body': {'p': (0, 0, 0)}, 'half': (0, 0, 4), 'head': (-12, 0, 0), 'hat': {'p': (0, 0, 0)}}), (0.6, {**open_, 'arm_left': (-92, 0, -36), 'arm_right': (-92, 0, 36), 'head': (-8, 14, 0), 'half': (0, 0, 0)}), (0.85, {'arm_left': (-122, 0, 30), 'arm_right': (-122, 0, -30), 'fore_left': (-46, 0, 0), 'fore_right': (-46, 0, 0), 'hand_left': (0, 0, 0), 'hand_right': (0, 0, 0), 'head': (12, 0, 0)}), (1.25, {'arm_left': (-120, 0, 30), 'arm_right': (-124, 0, -30), 'head': (14, 8, 0)}), (1.6, {'arm_left': (-40, 0, -14), 'arm_right': (-40, 0, 14), 'fore_left': (-10, 0, 0), 'fore_right': (-10, 0, 0), 'head': (24, 0, 8), 'jaw': (0, 0, 0), 'trunk': (16, 0, 0)}), (2.2, {'head': (26, 0, 8), 'trunk': (18, 0, 0), 'arm_left': (-30, 0, -10), 'arm_right': (-30, 0, 10)})])
e.move('PAY', 2.4, [(0, {}), (0.5, {'arm_right': (30, 0, -10), 'fore_right': (-60, 0, 0), 'head': (20, -30, 0)}), (1.0, {'arm_right': (-80, 0, 0), 'fore_right': (-10, 0, 0), 'hand_right': (-60, 0, 0), 'head': (-10, 60, 0), 'arm_left': (-140, 0, 30), 'fore_left': (-60, 0, 0)}), (1.4, {'arm_right': (-76, 0, 4), 'head': (-6, 62, 0)}), (1.55, {'arm_right': (-84, 0, -4)}), (1.7, {'arm_right': (-76, 0, 4)}), (2.0, {'arm_right': (-10, 0, 4), 'head': (20, 0, 0), 'arm_left': (0, 0, 0), 'fore_left': (0, 0, 0)})])
e.move('DEATH', 1.3, [(0.2, {'arm_left': (-120, 0, -30), 'arm_right': (-120, 0, 30), 'head': (-20, 0, 0)}), (0.5, {'hips': {'p': (0, -8, 0)}, 'leg_left': (-80, 0, 20), 'leg_right': (-70, 0, -20)}), (0.8, {'trunk': {'r': (60, 0, 0)}, 'hips': {'p': (0, -14, 0)}, 'head': {'p': (1, 0, 1), 'r': (-20, 10, 10)}}), (1.3, {'hips': {'p': (0, -14.4, 0)}, 'trunk': {'r': (78, 0, 0)}, 'head': {'p': (3, 0, 3), 'r': (-40, 30, 16)}, 'half': {'p': (-2, 0, -1), 'r': (0, 0, -40)}, 'arm_left': (-150, 0, -50), 'arm_right': (-150, 0, 50), 'leg_left': (-86, 0, 24), 'leg_right': (-80, 0, -24)})], ends=True)
for n, *_, tr in e.moves:
    if n == 'SWAP': tr[('hat', 's')] = [(0.0, 1, 1, 1), (.16, 1, 1, 1), (.3, .01, .01, .01), (1.2, .01, .01, .01), (1.36, 1, 1, 1)]
    if n != 'SWAP':
        for it in ('one', 'two'): tr[(it, 's')] = [(0.0, .01, .01, .01)]

# ==== The drowned moth ====
WET = hexes('3c424c 5a626d 7c8590 a1a9b1 c6cbcf e2e5e5')
t = Sculpt('DrownedMoth', 'yesod/drowned_moth', seed=225, note='It wants the light more than you do.')
# From where it's joined, outwards; from its head end, back. Both together are a face, asleep: the forehead is at the tail, for whoever it's coming at.
SLEEPS = ['334444321', '444555432', '444.55.43', '444....43', '44.5555.3', '445555543', '334444432', '222333321']
LID = (28, 31, 40)


def wing(k, start, wide):
    def at(p):
        if p.face not in ('top', 'bottom'): return WET[1]
        x = start + (p.x if k > 0 else wide - 1 - p.x)
        y = min(7, max(0, p.y if p.face == MOTH_TOP else p.h - 1 - p.y))
        c = SLEEPS[y][min(8, x)]
        if x == 8 and y % 3 == 1: return None
        if c == '.': return LID
        c = int(c)
        # What's pale lets the light through, a little.
        tone = pick(WET, c + .35 * p.noise(p.X, p.Y, p.Z, 2))
        return (tone, tuple(int(v * .88) for v in tone)) if c > 3 else tone
    return at


MOTH_TOP = 'bottom'
t.part('body', None, (0, 24, 0))
t.part('trunk', 'body', (0, -5, 0), (-1.8, -1.8, -2.5, 3.6, 3.4, 4, fur(WET, shag=1.4, base=4.4)), (-1, -1, 1.5, 2, 2, 5, fur(WET, shag=1.2, base=2.4)))
t.part('head', 'trunk', (0, 0, -2.5), (-1, -1, -2, 2, 2, 2, fur(WET, base=3)), (-1.6, -0.8, -1.6, 0.8, 1.4, 1.4, flat((16, 16, 24))), (0.8, -0.8, -1.6, 0.8, 1.4, 1.4, flat((16, 16, 24))))
for q, k in sides:
    x = lambda a, w: a if k > 0 else -a - w
    t.part(f'feeler_{q}', 'head', (0.6 * k, -1, -1.6), (x(0, 5), -0.4, -0.5, 5, 0.2, 2, lambda p: WET[4] if p.y == 0 or p.x % 2 else None), rot=(-20, 40 * k, -30 * k))
    t.part(f'wing_{q}', 'trunk', (.6 * k, -1.4, -2), (x(0, 5), 0, -1, 5, 0.2, 8, wing(k, 0, 5)))
    # Heavy with water: past the middle they hang.
    t.part(f'tip_{q}', f'wing_{q}', (5 * k, 0, 0), (x(0, 4), 0, -1, 4, 0.2, 8, wing(k, 5, 4)), rot=(0, 0, 22 * k))
    t.part(f'hind_{q}', 'trunk', (1.2 * k, -0.6, 2.5), (x(0, 6), 0, 0, 6, 0.2, 6, lambda p: WET[2 + (p.x + p.y) % 2] if p.x + p.y < 10 else None), rot=(0, -14 * k, 0))
    for i in range(3): t.part(f'leg_{i}_{q}', 'trunk', (1 * k, 1, -1.6 + i * 1.3), (-0.3, 0, -0.3, 0.6, 2.4, 0.6, flat(WET[1])), rot=(0, 0, -30 * k))
flap = lambda a: {'wing_left': (0, 0, -a), 'wing_right': (0, 0, a), 'hind_left': (0, 0, -a * 0.8), 'hind_right': (0, 0, a * 0.8)}
t.move('FLY', 0.4, [(0, {**flap(52), 'trunk': {'r': (-24, 0, 0), 'p': (0, 0, 0)}}), (0.14, {**flap(-10), 'trunk': {'r': (-18, 0, 5), 'p': (0, 1.6, 0)}}), (0.22, {**flap(-36), 'trunk': {'r': (-16, 0, 6), 'p': (0, 2, 0)}}), (0.4, {**flap(52), 'trunk': {'r': (-24, 0, 0), 'p': (0, 0, 0)}})], loop=True)
drape = {'wing_left': (0, -14, 20), 'wing_right': (0, 14, -20), 'hind_left': (0, -30, 24), 'hind_right': (0, 30, -24)}
t.move('LAND', 0.5, [(0, {**flap(52)}), (0.12, flap(-30)), (0.24, flap(44)), (0.36, {**flap(-10), 'trunk': (0, 0, 0)}), (0.5, drape)], ends=True)
t.move('CLING', 2.4, [(0, drape), (0.5, {'wing_left': (0, -14, 9), 'wing_right': (0, 14, -9), 'feeler_left': (20, 0, 0)}), (0.7, drape), (1.5, {'feeler_right': (20, 0, 0), 'trunk': (0, 10, 0)}), (2.0, {'trunk': (0, -8, 0)}), (2.4, {**drape, 'trunk': (0, 0, 0), 'feeler_left': (0, 0, 0), 'feeler_right': (0, 0, 0)})], loop=True)
t.move('DEATH', 0.8, [(0, flap(40)), (0.2, {'wing_left': (0, 0, 60), 'wing_right': (0, 0, 10), 'trunk': (0, 40, 60)}), (0.5, {'trunk': {'r': (0, 60, 176), 'p': (0, -2, 0)}, **flap(10)}), (0.8, {'trunk': {'r': (0, 60, 180), 'p': (0, -2.6, 0)}, **flap(-8)})], ends=True)

d.settle(stick=('SIT', 'DEATH', 'COWER')); e.settle(stick=('DEATH',))
MADE = [d, e, t]
