"""The Grim: a great shaggy black dog that belongs to a graveyard, and then to you, and lies down on your things when you die. Its head
hangs under its shoulders, its lips don't quite cover its teeth, and it is never in a hurry. It has stood by one grave so long that bracket
fungus grows on its shoulder, as on an old post. The fungus and the grey muzzle are Astra's ideas."""
import math

from sculpt import *

BLACK = hexes('07080a 0d0f12 14171a 1c2024 252a2f 30363c 3d444b')
EARTH = hexes('2a2019 3a2d22 4c3c2d 5e4c39 726049')
ROPE = hexes('5a452c 755c3b 91764d ab9063 c4ab7e')
AMBER = [(150, 78, 20), (226, 140, 40), (255, 206, 104)]
GREY = hexes('1a1d21 272b30 383d43 4d5358 666c6f 80867f')
SHELF = hexes('3f3225 5e4b34 806a49 a38c63 c4b084 ddd0a8')


def make():
    g = Sculpt('Grim', 'binah/grim', seed=341, note='It walks the graves, and then it walks with you.')
    coat = fur(BLACK, base=2.9, shag=1.7)
    # Where the hair ends in rags there's nothing across the bottom of it: that would hang there by itself.
    open_ = lambda m: lambda p: None if p.face == 'bottom' else m(p)
    shag = open_(fur(BLACK, base=2.2, shag=2.0, ragged=4))
    smooth = fur(BLACK, base=3.3, shag=0.8)

    def muzzle(p):
        along = {'front': 0, 'back': p.w and 7, 'left': p.x, 'right': p.w - 1 - p.x, 'top': p.h - 1 - p.y, 'bottom': p.y}[p.face]
        return pick(GREY, 3.6 + p.light - 0.62 * along + p.r.uniform(-0.6, 0.6)) if along < 4 + p.r.random() * 2 else smooth(p)

    def shelf(p):
        if p.face == 'top': return pick(SHELF, 1 + 1.1 * p.x + p.r.uniform(-0.3, 0.3))
        return pick(SHELF, 1.2 if p.face == 'bottom' else 4.4)

    def earth(p, up=0.45):
        return pick(EARTH, 2 + p.light + 1.4 * p.noise(p.X, p.Y, p.Z, 2)) if p.noise(p.X * 1.4, 0, p.Z * 1.4, 2) * 1.6 + (p.y - p.h * up) > 0 else coat(p)

    def paw(p):
        return pick(EARTH, 1.6 + p.light + 1.5 * p.noise(p.X, p.Y, p.Z, 2)) if p.noise(p.X, p.Y, p.Z, 3) > -0.35 else coat(p)

    def twist(p):
        return pick(ROPE, 1.9 + p.light + (1.1 if (p.round + p.y) % 3 == 0 else -0.9 if (p.round + p.y) % 3 == 1 else 0) + p.r.uniform(-0.4, 0.4))
    tooth = flat((206, 198, 178))
    g.part('body', None, (0, 24, 0))
    # Highest at the shoulder, falling away behind, with the hair up along its back.
    g.part('trunk', 'body', (0, -20, 0),
           (-5, -6, -10, 10, 12, 10, coat), (-3.5, -4, -1, 7, 8, 11, coat),
           (-5.5, 0, -9.4, 11, 7, 9, shag), (-4.2, 0.2, -1.2, 8.4, 5, 11, shag),
           (-2.5, -7.2, -10.4, 5, 3, 11, coat), (-1.5, -5, 0, 3, 2, 9, coat))
    g.part('hackles', 'trunk', (0, -6.6, -9), *[(-0.55 + 0.35 * (n % 3 - 1), -h, z, 1.1, h + 1, 2, shag) for n, (h, z) in enumerate(((2, -1.6), (3.4, 0.6), (4, 2.7), (3.2, 4.8), (3.6, 6.9), (2, 9), (1.2, 11.1)))], (-1.9, -1.45, 0.2, 3.8, 2, 7, shag), rot=(-3, 0, 0))
    g.part('fungus', 'trunk', (5.4, 0, -5), (-0.4, -3.4, -1.5, 3, 1, 4, shelf), (-0.4, -1, -3, 2, 1, 4, shelf), (-0.4, 1.2, -0.4, 2, 1, 3, shelf))
    g.part('neck', 'trunk', (0, -2.5, -8), (-3, -3.5, -9, 6, 7, 10, coat), (-4.5, -4.8, -4.8, 9, 11, 6, shag), (-3.8, -4.2, -8, 7.6, 9, 4, shag), rot=(6, 0, 0))
    g.part('rope', 'neck', (0, 0, -6), (-4.1, -4.6, -0.6, 8.2, 9.8, 1.2, lambda p: twist(p) if p.face not in ('front', 'back') else None), (-0.9, 4.6, -1.1, 1.8, 1.6, 2.2, twist), (-0.6, 5.8, -0.5, 1, 4, 1, fur(ROPE, ragged=1)), rot=(-12, 0, 0))
    # A broad flat skull with a brow that shades the eyes, and lips that don't quite cover the teeth.
    g.part('head', 'neck', (0, -1.5, -8),
           (-4, -4, -6, 8, 7, 7.5, smooth), (-3, -4.7, -5.4, 6, 1, 6, coat), (-2, -1.2, -12.5, 4, 3.6, 7, muzzle), (-1.5, -1.9, -13, 3, 2, 1.4, flat((30, 31, 36))),
           (-2.4, 0.6, -8.4, 1, 2.6, 3, muzzle), (1.4, 0.6, -8.4, 1, 2.6, 3, muzzle), (-2.3, 1.6, -11.9, 0.9, 2.6, 0.9, tooth), (1.4, 1.6, -11.9, 0.9, 2.6, 0.9, tooth), (-2.15, 2, -10.6, 0.7, 1.2, 0.7, tooth), (1.45, 2, -10.6, 0.7, 1.2, 0.7, tooth),
           (-4.2, -3.6, -6.8, 8.4, 1.6, 1.4, coat), rot=(0, 0, 0))
    g.paint('head', 0, 'front', 0, 2, ['bbb..bbb', 'yoo..ooy', 'dyb..byd'], {'b': BLACK[0], 'y': AMBER[0], 'o': AMBER[2], 'd': BLACK[1]}, 'oy')
    g.paint('head', 3, 'front', 0, 0, ['hhh', 'n.n'], {'h': (48, 50, 56), 'n': (4, 4, 6)})
    g.part('jaw', 'head', (0, 2.2, -4), (-1.5, 0.4, -7.2, 3, 1.4, 8, fur(BLACK, base=1.6)), (-1, 0.1, -6.8, 2, 1, 6, flat((58, 24, 28))), (-1.5, -0.6, -7.3, 0.8, 1.4, 0.8, tooth), (0.7, -0.6, -7.3, 0.8, 1.4, 0.8, tooth), rot=(9, 0, 0))
    for q, k in (('left', 1), ('right', -1)):
        # Ears laid back and torn.
        g.part(f'ear_{q}', 'head', (3.6 * k, -3.8, -1.6), (0 if k > 0 else -1.2, 0, -1.6, 1.2, 4, 4, smooth), (0.2 if k > 0 else -1.4, 3, -1.8, 1.2, 4, 4, fur(BLACK, base=3.2, shag=1.2, ragged=3)), rot=(38, 0, -26 * k))
        g.part(f'blade_{q}', 'trunk', (3.4 * k, -5, -6.6), (-1.6, -2.2, -2.4, 3.2, 6, 5, coat), rot=(0, 0, 6 * k))
        for end, z in (('front', -6), ('back', 7)):
            n, back = f'{end}_{q}', end == 'back'
            x = (3.1 if not back else 2.6) * k
            bow = -14 if back else 0
            g.part(f'leg_{n}', 'trunk', (x, 3, z), (-2, -4, -2.2, 4, 12.2, 4.4, coat) if not back else (-1.9, -4.6, -3, 3.8, 12, 6, coat), (-2.4, 2, 0.2, 4.8, 7, 3, shag), rot=(bow, 0, 0))
            g.part(f'shin_{n}', f'leg_{n}', (0, 7.8, 0), (-1.5, -0.8, -1.5, 3, 8.4, 3, earth), (-1.8, 0, 0.6, 3.6, 5, 2, shag), rot=(30 if back else 0, 0, 0))
            g.part(f'paw_{n}', f'shin_{n}', (0, 7.2, 0), (-2.2, 0, -3.4, 4.4, 1.8, 5.4, paw), (-1.9, 0.9, -4, 0.8, 0.8, 0.8, tooth), (-0.4, 0.9, -4.1, 0.8, 0.8, 0.8, tooth), (1.1, 0.9, -4, 0.8, 0.8, 0.8, tooth), rot=(-16 if back else 0, 0, 0))
    g.part('tail', 'trunk', (0, -2.4, 9.5), (-1.2, 0, -1.2, 2.4, 9, 2.4, coat), (-1.8, 2, -0.4, 3.6, 9, 3, shag), rot=(22, 0, 0))
    g.part('tail_tip', 'tail', (0, 8.5, 0), (-1.4, 0, -1.4, 2.8, 7, 2.8, shag), rot=(10, 0, 0))
    moves(g)
    return g


L1, L2, HIP = 7.8, 7.2, 15.2  # thigh, shank, and how high the hip is over the ankle when it stands
STANCE = 0.64                 # how much of a step each foot is down


def leg(f, reach, lift, up, back, STANCE=STANCE):
    """Where the joints are at f of a leg's own step: down and carried straight back at the ground's own speed, then up and over.
    up: how far the hip has moved up just then. Gives (thigh, shank, paw) in degrees from straight down."""
    if f < STANCE:
        u = f / STANCE
        z, y = reach * (u - 0.5), 0
        # Down on the heel, and off again over the toes.
        tip = 26 * max(0, (u - 0.72) / 0.28) ** 1.6 - 8 * max(0, 1 - u / 0.12)
    else:
        u = (f - STANCE) / (1 - STANCE)
        slope = reach * (1 - STANCE) / STANCE  # so that it neither jerks away from the ground nor slaps down on it
        a, b = reach / 2, -reach / 2
        h = lambda p0, m0, p1, m1, s: (2 * s ** 3 - 3 * s * s + 1) * p0 + (s ** 3 - 2 * s * s + s) * m0 + (3 * s * s - 2 * s ** 3) * p1 + (s ** 3 - s * s) * m1
        z, y = h(a, slope, b, slope, u), lift * math.sin(math.pi * u ** 0.85) ** 1.2
        tip = 26 * max(0, 1 - u) ** 1.6 + (22 if back else 6) * math.sin(math.pi * min(1, u * 1.25)) * (1 if u < 0.8 else 0) - 8 * u ** 4
    # The paw turns about its toes, so the ankle rises when the heel does.
    y += 3.0 * math.sin(math.radians(max(0, tip))) if f < STANCE else 1.3 * max(0, 1 - 3 * u)
    down = HIP + up - y
    d = min(L1 + L2 - 0.02, math.hypot(z, down))
    bend = math.acos(max(-1, min(1, (d * d - L1 * L1 - L2 * L2) / (2 * L1 * L2))))
    thigh = math.atan2(z, down) - math.atan2(L2 * math.sin(bend), L1 + L2 * math.cos(bend))
    thigh, bend = math.degrees(thigh), math.degrees(bend)
    return thigh, bend, tip - thigh - bend


REACH = 13                    # and how far it goes back while it's down
WALK = dict(back_left=0, front_left=0.25, back_right=0.5, front_right=0.75)
TROT = dict(back_left=0, front_right=0.03, back_right=0.5, front_left=0.53)


def walk(t, trots=False):
    """Slowly, one foot after another; or, to keep up with somebody, at a trot, two and two."""
    beats, stance, reach = (TROT, 0.42, REACH + 1) if trots else (WALK, STANCE, REACH)
    s2, s4, c2 = math.sin(2 * math.pi * t), math.sin(4 * math.pi * t), math.cos(2 * math.pi * t)
    # At a trot it's thrown up between one pair and the other.
    up = -1.1 + (0.25 * s4 if not trots else 0.9 * -math.cos(4 * math.pi * (t - 0.21)))
    out = {}
    for n, at in beats.items():
        f, back = (t - at) % 1, 'back' in n
        # A forefoot is off the ground sooner, out of the way of the hind foot that comes down in its place.
        down = stance if back or trots else stance - 0.07
        th, sh, pw = leg(f, reach * down / stance, (2.6 if back else 2.9) + trots, up, back, down)
        rt, rs, rp = (-14, 30, -16) if back else (0, 0, 0)
        out[f'leg_{n}'], out[f'shin_{n}'], out[f'paw_{n}'] = (th - rt, 0, 0), (sh - rs, 0, 0), (pw - rp, 0, 0)
        if not back:
            # The shoulder blade stands up over the leg that carries it: what makes a big beast look as if it's stalking.
            over = 2 * math.pi * (f - stance / 2)
            out['blade_' + n.split('_')[1]] = {'p': (0, 0.4 + 1.3 * math.cos(over), -1.2 * math.sin(over))}
    calm = 0.5 if trots else 1
    return {**out, 'trunk': {'r': (0, 1.4 * s2 * calm, 1.3 * c2 * calm), 'p': (0, up, 0)}, 'neck': (6 + 2 * s4 if trots else 10 + 1.5 * s4, -1.4 * s2 * calm, -1.3 * c2 * calm), 'head': (-6 - 2 * s4 if trots else -8 - 1.5 * s4, 0, 0),
            'ear_left': (3 * s4, 0, 0), 'ear_right': (3 * s4, 0, 0), 'tail': (12 + 5 * s4 if trots else 4 + 2 * s4, 0, 6 * s2), 'tail_tip': (4, 0, 8 * math.sin(2 * math.pi * t - 0.9)), 'rope': (6 * s4, 0, 4 * s2), 'hackles': (0, 0, -2 * c2)}


STEP, TROTS = 1.4, 1.0


def moves(g):
    g.move('IDLE', 5.6, [(0, {'neck': (4, 0, 0)}), (1.2, {'trunk': {'p': (0, -0.4, 0)}, 'neck': (8, 0, 0), 'head': (-4, 0, 0), 'tail': (0, 0, 5)}), (2.1, {'head': (2, 16, 0), 'neck': (4, 10, 0), 'ear_right': (0, 0, 8)}), (3.2, {'head': (2, 18, 3), 'trunk': {'p': (0, 0, 0)}, 'ear_right': (0, 0, 0), 'tail': (0, 0, -5)}), (4.2, {'head': (0, -8, 0), 'neck': (7, -6, 0), 'trunk': {'p': (0, -0.4, 0)}, 'ear_left': (0, 0, -8)}), (5.6, {'neck': (4, 0, 0), 'head': (0, 0, 0), 'trunk': {'p': (0, 0, 0)}, 'tail': (0, 0, 0), 'ear_left': (0, 0, 0)})], loop=True)
    g.move('MOVE', STEP, [(STEP * i / 28, walk(i / 28)) for i in range(29)], loop=True)
    g.move('TROT', TROTS, [(TROTS * i / 20, walk(i / 20, True)) for i in range(21)], loop=True)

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
    g.settle(stick=('SIT', 'GUARD', 'BITE'), but=('MOVE', 'TROT'))


MADE = [make()]
