"""The Frog King: a mossy hill with a mouth right across it, and a crown of dull warts. Built at half size; the game doubles it."""
from sculpt import *

HIDE = hexes('12180f 1c2617 29361f 384829 4a5c34 5f7242 788b55')
MOSS = hexes('171f13 232e1b 323f25 445330 5a6a3e 76854f')
CLUMP = Noise(5)
PALE = hexes('4a4a34 66654a 838163 9f9c7d b8b598 cfccb2')
WART = hexes('2b2a22 413f33 5a5646 756f5a 918a70 aca488')
GOLD = hexes('3a2708 6e4b12 a87a20 d6a83a f0cf6a')
FLESH = hexes('3a1418 5a2026 7d3036 a0474b bd6566 d48a86')

hide = skin(HIDE, warts=HIDE[1:3], rough=0.9)

belly_ = skin(PALE, rough=0.6)


def mossy(p):
    """Bare hide low down, with moss over the top that hangs down the sides in tongues."""
    down = 99 if p.face == 'bottom' else 0 if p.face == 'top' else p.y
    deep = 5 + ((p.round * 7919 >> 3) % 5) + 3 * math.sin(p.round * 0.35)
    if down < deep:
        k = 2.5 + p.light + 1.6 * CLUMP(p.X, p.Y, p.Z, 5) + 1.3 * CLUMP(p.X, p.Y + 40, p.Z, 1.8)
        if down > deep - 1.5: k -= 1.6
        return pick(MOSS, k)
    return hide(p)


def under(p):
    """The pale of the belly comes up in front."""
    return belly_(p) if p.face == 'bottom' or p.face == 'front' and p.y > 3 + 2 * math.sin(p.x * 0.4) else mossy(p)


s = Sculpt('FrogKing', 'chesed/frog_king', seed=21, note='A mossy hill with a mouth right across it.')
s.part('body', None, (0, 24, 0))
# The hill: steps of it, each smaller and further back, so its outline is round.
s.part('trunk', 'body', (0, 0, 6), (-27, -24, -20, 54, 23, 44, under), (-24, -31, -16, 48, 8, 36, mossy), (-18, -37, -11, 36, 7, 26, mossy), (-30, -17, -10, 60, 15, 28, mossy), (-20, -20, 22, 40, 18, 7, mossy), (-12, -41, -5, 24, 5, 16, mossy))
s.part('tuft', 'trunk', (0, -41, 2), (-9, -2, -7, 17, 3, 13, mossy), (3, -4, -3, 6, 3, 6, mossy), (-1, -9, 0, 1, 6, 1, flat(MOSS[3])), (-5, -7, 3, 1, 5, 1, flat(MOSS[4])), (5, -10, -1, 1, 6, 1, flat(MOSS[2])))
# The upper half of its head, from the hinge of its jaw forward.
s.part('head', 'body', (0, -21, -10), (-28, -10, -20, 56, 10, 24, mossy), (-24, -15, -14, 48, 6, 20, mossy), (-23, -8, -25, 46, 8, 6, mossy), (-26, -1, -19, 52, 1, 22, flat(FLESH[1])))
s.part('jaw', 'body', (0, -20, -10), (-27, 0, -19, 54, 6, 24, belly_), (-22, 0, -24, 44, 5, 6, belly_), (-25, -0.5, -18, 50, 1, 22, flat(FLESH[2])))
s.part('throat', 'jaw', (0, 5, -6), (-19, -1, -12, 38, 7, 18, skin(PALE, base=3)), (-15, 0, -14, 30, 7, 22, skin(PALE, base=3)), (-13, 5, -10, 26, 4, 14, skin(PALE, base=2.6)))
s.part('tongue', 'jaw', (0, -1, 0), (-5, -1, -16, 10, 2, 18, skin(FLESH, base=3)), (-7, -2, -21, 14, 4, 6, skin(FLESH, base=4)))
for side, k in (('left', 1), ('right', -1)):
    s.part(f'eye_{side}', 'head', (17 * k, -12, -8), (-6, -10, -7, 12, 12, 13, mossy), (-5, -8, -8, 10, 9, 2, flat(GOLD[2])))
    s.part(f'lid_{side}', f'eye_{side}', (0, -9, -1), (-6.5, 0, -7.5, 13, 2, 9, mossy))
    s.part(f'thigh_{side}', 'body', (25 * k, -11, 12), (-7 if k > 0 else -7, -10, -13, 14, 19, 26, mossy), (-6, -13, -8, 12, 4, 17, mossy), rot=(0, -16 * k, 0))
    s.part(f'shin_{side}', f'thigh_{side}', (4 * k, 8, 9), (-5, -4, -23, 10, 7, 25, hide))
    s.part(f'foot_{side}', f'shin_{side}', (1 * k, 2, -21), (-6, -1, -12, 4, 2, 13, hide), (-1, -1, -14, 4, 2, 15, hide), (4, -1, -11, 4, 2, 12, hide), (-5, -0.5, -9, 12, 1, 9, flat(HIDE[2])))
    s.part(f'arm_{side}', 'body', (22 * k, -16, -13), (-4, -3, -5, 8, 11, 9, mossy), rot=(-14, 0, -14 * k))
    s.part(f'hand_{side}', f'arm_{side}', (0, 7, -1), (-3, -1, -4, 6, 9, 6, hide), (-6, 7, -9, 3, 2, 9, hide), (-1.5, 7, -11, 3, 2, 11, hide), (3, 7, -9, 3, 2, 9, hide), rot=(14, 0, 14 * k))
# Warts where a crown would sit, in a ring, higher in front.
for i in range(9):
    a = math.radians(-128 + i * 32)
    tall = 7 if i in (3, 4, 5) else 5
    s.part(f'wart_{i}', 'head', (14 * math.sin(a), -14, -4 - 8 * math.cos(a)), (-2.5, -tall, -2.5, 5, tall + 1, 5, skin(WART, warts=WART[:2])), (-1.5, -tall - 2, -1.5, 3, 2, 3, skin(WART, base=4)), rot=(math.degrees(0.18 * math.cos(a)), 0, math.degrees(0.22 * math.sin(a))))
for side in ('left', 'right'):
    s.paint(f'eye_{side}', 1, 'front', 0, 0, ['kkkkkkkkkk', 'kaaggggaak', 'kaggwwggak', 'kg######gk', 'k########k', 'kg######gk', 'kaggggggak', 'kaaaaaaaak', 'kkkkkkkkkk'], {'k': HIDE[0], 'a': GOLD[1], 'g': GOLD[3], 'w': GOLD[4], '#': (8, 8, 6)})
# The line of the mouth, and two nostrils.
s.paint('head', 2, 'front', 0, 7, ['m' * 46], {'m': (14, 10, 9)})
s.paint('head', 0, 'front', 0, 9, ['m' * 56], {'m': (14, 10, 9)})
for x in (18, 26): s.paint('head', 2, 'front', x, 1, ['##'], {'#': HIDE[0]})

HID = {'tongue': {'s': (0.6, 0.5, 0.5)}}


def gape(up, down=0):
    return {'head': (-up, 0, 0), 'jaw': (down, 0, 0)}


blink = {'lid_left': {'s': (1, 4.2, 1)}, 'lid_right': {'s': (1, 4.2, 1)}}
wide = {'lid_left': {'s': (1, 1, 1)}, 'lid_right': {'s': (1, 1, 1)}}
s.move('IDLE', 5, [(0, {**HID, **wide}), (0.6, {'throat': {'s': (1.04, 1.5, 1.04)}, 'trunk': {'s': (1.02, 1.02, 1.02)}}), (1.2, {'throat': {'s': (1, 1, 1)}}), (1.8, {'throat': {'s': (1.04, 1.5, 1.04)}, 'trunk': {'s': (1, 1, 1)}}), (2.4, {'throat': {'s': (1, 1, 1)}, **wide}), (2.5, blink), (2.7, blink), (2.8, wide),
                   (3.4, {'throat': {'s': (1.04, 1.5, 1.04)}, 'trunk': {'s': (1.02, 1.02, 1.02)}, 'head': (0, 0, 0)}), (4, {'throat': {'s': (1, 1, 1)}, 'head': (-2, 5, 0)}), (5, {**HID, **wide, 'throat': {'s': (1, 1, 1)}, 'trunk': {'s': (1, 1, 1)}, 'head': (0, 0, 0)})], loop=True)


def hop(tip, high, back, fold):
    """fold: how far its hind legs are out behind it, 0 to 1."""
    return {'body': {'r': (tip, 0, 0), 'p': (0, high, back)}, 'thigh_left': (70 * fold, 0, 0), 'thigh_right': (70 * fold, 0, 0), 'shin_left': (-20 * fold, 0, 0), 'shin_right': (-20 * fold, 0, 0),
            'foot_left': (60 * fold, 0, 0), 'foot_right': (60 * fold, 0, 0), 'arm_left': (40 * fold, 0, 0), 'arm_right': (40 * fold, 0, 0)}


s.move('MOVE', 1.4, [(0, {**HID, **hop(0, 0, 0, 0)}), (0.3, hop(6, -2, 2, 0)), (0.5, hop(-14, 5, 0, 0.7)), (0.72, hop(-2, 11, 0, 1)), (0.95, hop(12, 5, 0, 0.35)), (1.08, hop(5, -1, 0, 0)), (1.2, {**hop(2, -1, 0, 0), 'trunk': {'s': (1.05, 0.93, 1.03)}}), (1.4, {**hop(0, 0, 0, 0), 'trunk': {'s': (1, 1, 1)}})], loop=True)
long = lambda z, y=1: {'tongue': {'s': (1, y, z)}}
# He leans back with his mouth a crack open, looks, and out it goes: fourteen blocks, and back with something on it.
s.move('TONGUE', 2.4, [(0, HID), (0.3, {'body': {'r': (-9, 0, 0), 'p': (0, 0, 4)}, **gape(5, 2), **wide}), (0.5, {'eye_left': (0, 6, 0), 'eye_right': (0, -6, 0)}), (0.86, {**HID, 'body': {'r': (-13, 0, 0), 'p': (0, 0, 6)}, **gape(7, 3)}), (0.94, {'body': {'r': (5, 0, 0), 'p': (0, 0, -4)}, **gape(26, 9), **long(5.6)}),
                       (1.02, long(5.4)), (1.12, {'body': {'r': (3, 0, 0), 'p': (0, 0, -2)}, **gape(24, 8), **long(3)}), (1.26, {**gape(16, 5), **long(0.7)}), (1.38, {**gape(-2, 0), **HID, **blink}), (1.6, {**gape(0), **blink}), (1.75, wide)])
s.move('STUCK', 1.5, [(0, {'body': {'r': (5, 0, 0), 'p': (0, 0, -4)}, **gape(26, 9), **long(5.6)}), (0.3, {'body': {'r': (0, 5, 0), 'p': (0, 0, 2)}, **long(5.7, 0.6)}), (0.55, {'body': {'r': (6, -5, 0), 'p': (0, 0, -3)}, **long(5.4)}), (0.85, {'body': {'r': (-3, 4, 0), 'p': (0, 0, 4)}, **long(5.8, 0.6)}), (1.1, {'body': {'r': (4, -2, 0), 'p': (0, 0, -1)}, **long(5.4)}), (1.2, {**gape(18, 6), **long(1)}), (1.32, {**gape(-2), **HID})])
s.move('FLYCATCH', 2.4, [(0, HID), (0.35, {'body': {'r': (-24, 0, 0), 'p': (0, 0, 8)}, 'head': (-20, 0, 0), 'jaw': (-14, 0, 0)}), (0.86, {'body': {'r': (-28, 0, 0), 'p': (0, 0, 9)}, 'head': (-26, 0, 0), 'jaw': (-20, 0, 0), **HID}), (0.95, {'head': (-62, 0, 0), 'jaw': (-34, 0, 0), 'tongue': {'r': (-22, 0, 0), 's': (1, 1, 7)}}), (1.05, {'tongue': {'r': (-22, 0, 0), 's': (1, 1, 6.6)}}),
                         (1.2, {'body': {'r': (8, 0, 0), 'p': (0, 0, 0)}, 'head': (-14, 0, 0), 'jaw': (10, 0, 0), 'tongue': {'r': (6, 0, 0), 's': (1, 1, 2.6)}}), (1.45, {'head': (0, 0, 0), 'jaw': (0, 0, 0), 'tongue': {'r': (0, 0, 0), 's': (0.6, 0.5, 0.5)}, **blink}), (1.8, wide)])
# The mouth opens as wide as he is.
s.move('GULP', 2.2, [(0, HID), (0.4, {'body': {'r': (-10, 0, 0), 'p': (0, 0, 6)}, **gape(34, 14)}), (0.9, {'body': {'r': (-15, 0, 0), 'p': (0, 0, 8)}, **gape(52, 20)}), (1.02, {'body': {'r': (10, 0, 0), 'p': (0, 0, -12)}, **gape(42, 14)}), (1.12, {**gape(-3), 'body': {'r': (6, 0, 0), 'p': (0, 0, -9)}, **blink}),
                     (1.4, {'throat': {'s': (1.15, 2.2, 1.1)}, 'body': {'r': (-4, 0, 0), 'p': (0, 0, 2)}}), (1.7, {'throat': {'s': (1.1, 1.8, 1.1)}, **gape(0)}), (1.8, {**gape(30, 8), 'throat': {'s': (1, 1, 1)}, 'body': {'r': (6, 0, 0), 'p': (0, 0, -4)}, **wide}), (2.0, gape(2))])
s.move('CROAK', 4.4, [(0, {**HID, 'throat': {'s': (1, 1, 1)}}), (0.4, {'throat': {'s': (1.2, 2, 1.2)}, 'head': (-6, 0, 0), 'jaw': (-3, 0, 0), 'body': (-4, 0, 0)}), (0.9, {'throat': {'s': (1.5, 3.2, 1.7)}, 'head': (-12, 0, 0), 'jaw': (-6, 0, 0), 'body': (-8, 0, 0)}), (1.5, {'throat': {'s': (1.75, 4, 2.2)}, 'head': (-16, 0, 0), 'jaw': (-8, 0, 0), 'body': (-10, 0, 0), **blink}),
                      (1.62, {'throat': {'s': (1.3, 2.4, 1.5)}, 'head': (-24, 0, 0), 'jaw': (6, 0, 0)}), (2.1, {'throat': {'s': (1.7, 3.8, 2.1)}, 'head': (-15, 0, 0), 'jaw': (-7, 0, 0)}), (2.22, {'throat': {'s': (1.3, 2.4, 1.5)}, 'head': (-24, 0, 0), 'jaw': (6, 0, 0)}), (2.7, {'throat': {'s': (1.65, 3.6, 2)}, 'head': (-15, 0, 0), 'jaw': (-7, 0, 0)}), (2.82, {'throat': {'s': (1.2, 2.2, 1.4)}, 'head': (-24, 0, 0), 'jaw': (6, 0, 0)}),
                      (3.5, {'throat': {'s': (1.1, 1.6, 1.1)}, 'head': (-4, 0, 0), 'jaw': (0, 0, 0), 'body': (0, 0, 0), **blink}), (3.8, wide), (4.4, {'throat': {'s': (1, 1, 1)}})])
s.move('PLUNGE', 1.5, [(0, HID), (0.35, {'body': {'r': (-6, 0, 0), 'p': (0, 2, 0)}, 'head': (-6, 0, 0)}), (0.8, {'body': {'r': (4, 0, 0), 'p': (0, -16, 0)}}), (1.2, {'body': {'r': (0, 0, 0), 'p': (0, -34, 0)}, 'head': (4, 0, 0), **wide}), (1.5, {'body': {'r': (0, 0, 0), 'p': (0, -62, 0)}, 'head': (0, 0, 0), **blink})], ends=True)
# Only his two eyes on the water.
s.move('SULK', 4, [(0, {**HID, **wide, 'body': {'p': (0, -37, 0)}}), (1, {'body': {'p': (0, -38.5, 0)}, 'eye_left': (0, 8, 0), 'eye_right': (0, 8, 0)}), (1.8, {**wide, 'body': {'p': (0, -37, 0)}, 'eye_left': (0, -8, 0), 'eye_right': (0, -8, 0)}), (1.9, blink), (2.05, blink), (2.15, wide), (3, {'body': {'p': (0, -38.5, 0)}}), (4, {**HID, **wide, 'body': {'p': (0, -37, 0)}, 'eye_left': (0, 0, 0), 'eye_right': (0, 0, 0)})], loop=True)
s.move('LEAP', 2.4, [(0, HID), (0.3, {**hop(4, -3, 4, 0), 'trunk': {'s': (1.05, 0.92, 1.03)}, 'head': (-10, 0, 0)}), (0.62, {**hop(5, -4, 5, 0), 'trunk': {'s': (1.08, 0.88, 1.05)}, 'head': (-14, 0, 0)}), (0.74, {**hop(-30, 14, 0, 1), 'trunk': {'s': (0.96, 1.05, 1)}, 'head': (0, 0, 0)}), (1.1, {**hop(-4, 34, 0, 1.1), 'jaw': (0, 0, 0)}), (1.5, {**hop(24, 16, 0, 0.4), 'jaw': (12, 0, 0), 'head': (-14, 0, 0)}),
                     (1.62, {**hop(4, -4, 0, 0), 'trunk': {'s': (1.14, 0.78, 1.08)}, 'jaw': (0, 0, 0), 'head': (4, 0, 0), 'throat': {'s': (1.2, 1.6, 1.1)}}), (1.85, {**hop(0, 1, 0, 0), 'trunk': {'s': (0.98, 1.04, 1)}, 'throat': {'s': (1, 1, 1)}}), (2.1, {'trunk': {'s': (1, 1, 1)}})])
# Half his health gone, the hill slumps, shakes off its moss and comes up small and angry.
s.move('CHANGE', 2, [(0, HID), (0.4, {'trunk': {'s': (1.14, 0.8, 1.1)}, 'head': {'r': (10, 0, 0), 'p': (0, -5, 0)}, **blink}), (0.7, {'body': (0, 9, 5)}), (0.85, {'body': (0, -9, -5)}), (1.0, {'body': (0, 9, 5)}), (1.15, {'body': (0, -7, -4)}), (1.3, {'body': (0, 0, 0), 'trunk': {'s': (1.18, 0.72, 1.12)}, 'head': {'r': (14, 0, 0), 'p': (0, -8, 0)}}), (1.5, {**wide, 'trunk': {'s': (0.92, 1.1, 0.95)}, 'head': {'r': (-30, 0, 0), 'p': (0, 3, 0)}, 'jaw': (12, 0, 0)}), (1.8, {'head': (-20, 0, 0)})])
s.move('DEATH', 4, [(0, HID), (0.3, {**gape(30, 8), 'body': {'r': (-12, 0, 6), 'p': (0, 0, 0)}, **wide}), (0.8, {**gape(8, 4), 'body': {'r': (6, 0, -5), 'p': (0, 0, 0)}, 'throat': {'s': (1.3, 2.2, 1.3)}}), (1.3, {**gape(24, 8), 'body': (-4, 0, 3)}), (2.0, {**gape(6, 3), 'body': (2, 0, 0), 'throat': {'s': (1, 0.8, 1)}, 'trunk': {'s': (1.08, 0.86, 1.05)}}),
                    (2.8, {'trunk': {'s': (1.16, 0.62, 1.1)}, 'head': {'r': (8, 0, 0), 'p': (0, -7, 0)}, 'jaw': {'r': (0, 0, 0), 'p': (0, -5, 0)}, 'lid_left': {'s': (1, 2.4, 1)}, 'lid_right': {'s': (1, 2.8, 1)}, 'arm_left': (0, 0, -30), 'arm_right': (0, 0, 30), **long(1.1)}),
                    (4, {'trunk': {'s': (1.2, 0.55, 1.12)}, 'head': {'r': (10, 0, 0), 'p': (0, -9, 0)}, 'jaw': {'r': (0, 0, 0), 'p': (0, -7, 0)}, **blink, 'arm_left': (0, 0, -34), 'arm_right': (0, 0, 34), 'tongue': {'r': (8, 0, 0), 's': (1, 1, 1.3)}, 'throat': {'s': (1.1, 0.5, 1)}, 'body': (0, 0, 0)})], ends=True)
s.settle(but=('PLUNGE', 'SULK'), leave=('throat',))
MADE = [s]
