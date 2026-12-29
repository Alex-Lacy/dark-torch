"""The harmless and half-harmless ones of Yesod's high islands."""
from sculpt import *

sides = (('left', 1), ('right', -1))
SKIN = hexes('4a3f3b 6b5a52 8a766a a9948a c4b1a3')
RAG = hexes('17181d 23252c 32353e 454953 5b606b 747a85')
SACK = hexes('2f2820 473c2f 625340 7e6c54 9b886d')
CRUST = hexes('5a3a1c 87592b b4803f d8aa66')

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

e.settle(stick=('DEATH',))
MADE = [e, t]
