"""The Grim: a great shaggy black dog that belongs to a graveyard, and then to you, and lies down on your things when you die. Its head
hangs, its ears hang, and it is never in a hurry. It has stood by one grave so long that bracket fungus grows on its shoulder, as on an
old post. The fungus, the grey muzzle and the plainer eyes are Astra's ideas."""
import math

from sculpt import *

BLACK = hexes('07080a 0d0f12 14171a 1c2024 252a2f 30363c 3d444b')
EARTH = hexes('2a2019 3a2d22 4c3c2d 5e4c39 726049')
ROPE = hexes('5a452c 755c3b 91764d ab9063 c4ab7e')
AMBER = [(104, 58, 18), (190, 116, 34), (240, 172, 74)]
GREY = hexes('23272c 343a40 4a5157 636b70 7f8687 9a9f9c')
SHELF = hexes('3f3225 5e4b34 806a49 a38c63 c4b084 ddd0a8')
g = Sculpt('Grim', 'binah/grim', seed=341, note='It walks the graves, and then it walks with you.')
coat = fur(BLACK, base=3.2, shag=1.7)
shag = fur(BLACK, base=2.6, shag=2.0, ragged=4)
smooth = fur(BLACK, base=3.6, shag=0.8)


def muzzle(p):
    """Grey with age from the nose back."""
    along = {'front': 0, 'back': p.w and 7, 'left': p.x, 'right': p.w - 1 - p.x, 'top': p.h - 1 - p.y, 'bottom': p.y}[p.face]
    return pick(GREY, 4.2 + p.light - 0.62 * along + p.r.uniform(-0.6, 0.6)) if along < 4 + p.r.random() * 2 else smooth(p)


def shelf(p):
    """A bracket of fungus: ringed on top, pale at the lip."""
    if p.face == 'top': return pick(SHELF, 1 + 1.1 * p.x + p.r.uniform(-0.3, 0.3))
    return pick(SHELF, 1.2 if p.face == 'bottom' else 4.4)


def paw(p):
    """Grave earth, dried on, that thins out up the leg."""
    return pick(EARTH, 2 + p.light + 1.4 * p.noise(p.X, p.Y, p.Z, 2)) if p.noise(p.X * 1.4, 0, p.Z * 1.4, 2) * 1.6 + (p.y - p.h * 0.45) > 0 else coat(p)


def twist(p):
    """Old rope, its strands going round."""
    return pick(ROPE, 1.9 + p.light + (1.1 if (p.round + p.y) % 3 == 0 else -0.9 if (p.round + p.y) % 3 == 1 else 0) + p.r.uniform(-0.4, 0.4))


g.part('body', None, (0, 24, 0))
g.part('trunk', 'body', (0, -20, 0),
       (-4.5, -5, -9, 9, 10, 10, coat), (-3.5, -4.4, 0, 7, 7.4, 10, coat),
       (-5, -1, -8.5, 10, 9, 8, shag), (-4, 0, -0.5, 8, 5, 10, shag),
       (-2.5, -6.4, -9.5, 5, 3, 12, coat), (-1.5, -5.4, 2, 3, 2, 8, coat))
g.part('fungus', 'trunk', (5, 0, -5), (-0.4, -3.4, -1.5, 3, 1, 4, shelf), (-0.4, -1, -3, 2, 1, 4, shelf), (-0.4, 1.2, -0.4, 2, 1, 3, shelf))
# The neck is all mane, and carried low.
g.part('neck', 'trunk', (0, -2.5, -7.5), (-3, -3.5, -9, 6, 7, 10, coat), (-4.5, -4.6, -4.5, 9, 11, 6, shag), rot=(-6, 0, 0))
g.part('rope', 'neck', (0, 0, -6), (-3.4, -4, -0.6, 6.8, 8, 1.2, lambda p: twist(p) if p.face not in ('front', 'back') else None), (-0.9, 3.4, -1.1, 1.8, 1.6, 2.2, twist), (-0.6, 4.6, -0.5, 1, 4, 1, fur(ROPE, ragged=1)), rot=(-12, 0, 0))
g.part('head', 'neck', (0, -1.5, -8), (-3.5, -4, -6, 7, 7, 7.5, smooth), (-2.5, -4.6, -5, 5, 1, 6, coat), (-2, -1, -12.5, 4, 3.4, 7, muzzle), (-1.5, -1.6, -13, 3, 2, 1.4, flat((34, 35, 40))), (-2.5, 0.6, -11.6, 1, 3.4, 5, muzzle), (1.5, 0.6, -11.6, 1, 3.4, 5, muzzle), rot=(12, 0, 0))
g.paint('head', 0, 'front', 1, 1, ['bb.bb', 'yo.oy', 'dd.dd'], {'b': BLACK[0], 'y': BLACK[0], 'o': AMBER[1], 'd': BLACK[0]}, 'o')
g.paint('head', 3, 'front', 0, 0, ['hhh', 'n.n'], {'h': (52, 54, 60), 'n': (4, 4, 6)})
g.paint('head', 2, 'front', 0, 0, ['bbbb', 'bmmb', 'mddm'], {'b': BLACK[2], 'm': BLACK[4], 'd': BLACK[1]})
g.part('jaw', 'head', (0, 2, -4), (-1.5, 0, -7.6, 3, 1.4, 8, fur(BLACK, base=1.6)), (-1, -0.4, -7, 2, 1, 5, flat((74, 34, 40))), (-1.4, -1, -7.4, 0.8, 1.4, 0.8, flat((206, 198, 178))), (0.6, -1, -7.4, 0.8, 1.4, 0.8, flat((206, 198, 178))))
for q, k in (('left', 1), ('right', -1)):
    # Ears that hang to the jaw, wide at the bottom.
    g.part(f'ear_{q}', 'head', (3.2 * k, -4, -2.6), (0 if k > 0 else -1.2, 0, -2, 1.2, 4, 4, smooth), (0.2 if k > 0 else -1.6, 3, -2.6, 1.4, 6, 5, fur(BLACK, base=3.4, shag=1.2, ragged=3)), rot=(4, 0, -20 * k))
    for end, z in (('front', -6), ('back', 7)):
        n, back = f'{end}_{q}', end == 'back'
        g.part(f'leg_{n}', 'trunk', (2.7 * k, 3, z), (-1.7, -4, -2, 3.4, 12, 4, coat) if not back else (-1.8, -4.6, -3, 3.6, 12, 6, coat), (-2.2, 2, 0.5, 4.4, 7, 2.6, shag), rot=(-14 if back else 0, 0, 0))
        g.part(f'shin_{n}', f'leg_{n}', (0, 7.8, 0), (-1.3, -0.6, -1.3, 2.6, 8, 2.6, paw), (-1.6, 0, 0.6, 3.2, 4, 2, shag), rot=(30 if back else 0, 0, 0))
        g.part(f'paw_{n}', f'shin_{n}', (0, 7.2, 0), (-1.8, 0, -3, 3.6, 1.8, 4.6, lambda p: pick(EARTH, 1.6 + p.light + 1.5 * p.noise(p.X, p.Y, p.Z, 2)) if p.noise(p.X, p.Y, p.Z, 3) > -0.35 else coat(p)), rot=(-16 if back else 0, 0, 0))
g.part('tail', 'trunk', (0, -3, 9.5), (-1.2, 0, -1.2, 2.4, 9, 2.4, coat), (-1.8, 2, -0.4, 3.6, 9, 3, shag), rot=(34, 0, 0))
g.part('tail_tip', 'tail', (0, 8.5, 0), (-1.4, 0, -1.4, 2.8, 7, 2.8, shag), rot=(16, 0, 0))



def walk(t, a):
    """A heavy dog's walk: each foot on its own beat, the shoulders rolling over it and the head going down with every step."""
    out = {}
    for n, f in (('back_left', 0), ('front_left', 0.25), ('back_right', 0.5), ('front_right', 0.75)):
        q = 2 * math.pi * (t + f)
        lift = max(0, math.cos(q))
        out |= {f'leg_{n}': (a * math.sin(q), 0, 0), f'shin_{n}': ((34 if 'front' in n else -30) * lift, 0, 0) if 'front' in n else (30 * lift, 0, 0), f'paw_{n}': (-a * 0.5 * math.sin(q) + 14 * lift, 0, 0)}
    s2, s4 = math.sin(2 * math.pi * t), math.sin(4 * math.pi * t)
    return {**out, 'trunk': {'r': (0, 1.5 * s2, 2.4 * s2), 'p': (0, 0.4 * s4, 0)}, 'neck': (10 + 3 * s4, -2 * s2, -2 * s2), 'head': (-4 - 2 * s4, 0, 0),
            'ear_left': (5 * s4, 0, -5 * s4), 'ear_right': (5 * s4, 0, 5 * s4), 'tail': (6 + 3 * s4, 0, 10 * s2), 'tail_tip': (6, 0, 12 * math.sin(2 * math.pi * t - 0.9)), 'rope': (4 * s4, 0, 4 * s2)}


g.move('IDLE', 5.6, [(0, {'neck': (4, 0, 0)}), (1.2, {'trunk': {'p': (0, -0.4, 0)}, 'neck': (8, 0, 0), 'head': (-4, 0, 0), 'tail': (0, 0, 5)}), (2.1, {'head': (2, 16, 0), 'neck': (4, 10, 0), 'ear_right': (0, 0, 8)}), (3.2, {'head': (2, 18, 3), 'trunk': {'p': (0, 0, 0)}, 'ear_right': (0, 0, 0), 'tail': (0, 0, -5)}), (4.2, {'head': (0, -8, 0), 'neck': (7, -6, 0), 'trunk': {'p': (0, -0.4, 0)}, 'ear_left': (0, 0, -8)}), (5.6, {'neck': (4, 0, 0), 'head': (0, 0, 0), 'trunk': {'p': (0, 0, 0)}, 'tail': (0, 0, 0), 'ear_left': (0, 0, 0)})], loop=True)
g.move('MOVE', 1.1, [(1.1 * i / 12, walk(i / 12, 25)) for i in range(13)], loop=True)

haunch = {'leg_back_left': (-19, 0, 10), 'leg_back_right': (-19, 0, -10), 'shin_back_left': (125, 0, 0), 'shin_back_right': (125, 0, 0), 'paw_back_left': (-44, 0, 0), 'paw_back_right': (-44, 0, 0)}
sit = {**haunch, 'trunk': {'r': (-62, 0, 0), 'p': (0, -6.9, 2)}, 'neck': (56, 0, 0), 'head': (8, 0, 0), 'leg_front_left': (60, 0, 0), 'leg_front_right': (60, 0, 0), 'tail': (106, 0, 0), 'tail_tip': (-14, 0, 26)}
g.move('SIT', 6, [(0, sit), (1.3, {'trunk': {'r': (-62.8, 0, 0), 'p': (0, -6.8, 2)}, 'head': (13, 0, 0)}), (2, {'head': (6, 20, 6), 'ear_left': (0, 0, -10)}), (3.4, {'head': (6, 22, 9), 'ear_left': (0, 0, 0), 'tail_tip': (-14, 0, -8)}), (4.3, {'head': (12, -10, 0), 'tail_tip': (-14, 0, 26)}), (6, {**sit, 'ear_left': (0, 0, 0)})], loop=True)
g.move('LOOK', 2.9, [(0.5, {'neck': (-26, 0, 0), 'head': (12, 0, 0), 'ear_left': (0, 0, -14), 'ear_right': (0, 0, 14), 'trunk': (-3, 0, 0)}), (1.3, {'neck': (-28, 10, 0), 'head': (10, 18, 10)}), (2.1, {'neck': (-26, 4, 0), 'head': (10, 8, 14), 'ear_left': (0, 0, 0), 'ear_right': (0, 0, 0)}), (2.9, {'neck': (4, 0, 0), 'head': (0, 0, 0), 'trunk': (0, 0, 0)})])

# Lying on what was yours: chin on its paws, and only its eyes and one ear move until somebody comes.
down = {'trunk': {'r': (0, 0, 0), 'p': (0, -12.4, 0)}, 'leg_front_left': (-84, -8, 0), 'leg_front_right': (-84, 8, 0), 'shin_front_left': (-4, 0, 0), 'shin_front_right': (-4, 0, 0), 'paw_front_left': (78, 0, 0), 'paw_front_right': (78, 0, 0),
        'leg_back_left': (-60, 0, 16), 'leg_back_right': (-60, 0, -16), 'shin_back_left': (110, 0, 0), 'shin_back_right': (110, 0, 0), 'paw_back_left': (-60, 0, 0), 'paw_back_right': (-60, 0, 0), 'neck': (26, 0, 0), 'head': (-28, 0, 0), 'rope': (-50, 0, 0), 'tail': (14, 0, 0), 'tail_tip': (28, 30, 0)}
breath = {'trunk': {'r': (0, 0, 0), 'p': (0, -11.9, 0)}, 'neck': (24, 0, 0)}
g.move('GUARD', 6.4, [(0, down), (1.1, breath), (2.2, {'trunk': down['trunk'], 'neck': (26, 0, 0)}), (2.9, {'neck': (6, 0, 0), 'head': (-4, 0, 0), 'ear_left': (0, 0, -12), 'ear_right': (0, 0, 12)}), (3.5, {'neck': (4, 14, 0), 'head': (-4, 16, 0)}), (4.3, {'neck': (4, -12, 0), 'head': (-4, -16, 0)}), (5.1, {'neck': (26, 0, 0), 'head': (-28, 0, 0), 'ear_left': (0, 0, 0), 'ear_right': (0, 0, 0)}), (5.7, breath), (6.4, down)], loop=True)
g.move('BITE', 0.75, [(0, down), (0.14, {'neck': (-20, 0, 0), 'head': (-10, 0, 0), 'jaw': (20, 0, 0), 'trunk': {'r': (-6, 0, 0), 'p': (0, -11.4, 2)}}), (0.24, {'neck': {'r': (10, 0, 0), 'p': (0, 0, -3)}, 'head': (0, 0, 0), 'jaw': (46, 0, 0), 'trunk': {'r': (-3, 0, 0), 'p': (0, -11.2, -3)}, 'ear_left': (-30, 0, 0), 'ear_right': (-30, 0, 0)}), (0.3, {'jaw': (0, 0, 0), 'head': (12, 0, 8)}), (0.42, {'head': (10, 0, -10)}), (0.75, {**down, 'neck': {'r': (26, 0, 0), 'p': (0, 0, 0)}, 'jaw': (0, 0, 0), 'ear_left': (0, 0, 0), 'ear_right': (0, 0, 0)})])
# Its work done, it gets up, shakes the earth off, and is gone.
shake = lambda s: {'trunk': (0, 0, 9 * s), 'neck': (4, 0, -14 * s), 'head': (0, 0, -22 * s), 'ear_left': (0, 0, -60 if s > 0 else 10), 'ear_right': (0, 0, 60 if s < 0 else -10), 'tail': (10, 0, 24 * s), 'rope': (0, 0, 20 * s)}
g.move('LEAVE', 1.8, [(0, down), (0.5, {n: (0, 0, 0) for n in down}), *[(0.6 + 0.09 * i, shake(1 if i % 2 else -1)) for i in range(8)], (1.45, {n: (0, 0, 0) for n in shake(1)}), (1.8, {'neck': (-6, 24, 0), 'head': (0, 20, 0)})])
g.settle(stick=('SIT', 'GUARD', 'BITE'))
MADE = [g]
