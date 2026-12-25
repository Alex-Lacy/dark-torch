"""A war horse, and how it goes, for those who have one under them. Its middle is a part of the creature named horse; a rider hangs his own on it.

Everything is in model units: (left, up from the ground, forward)."""
import math

SIDES = (('left', 1), ('right', -1))
BACK = 27  # how high its back is


def horse(s, coat, belly, mane, hoof, muzzle, tack, leg=None, eye=None):
    """Adds one to a creature. The rest are materials; eye is drawn on both sides of its head."""
    leg = leg or coat
    s.part('horse', None, (0, 24 - BACK, 0), (-5.5, 0, -14, 11, 12, 11, coat), (-5, 1, -4, 10, 11, 11, coat), (-5.5, 0, 6, 11, 11, 10, coat), (-4.5, 10, -9, 9, 3, 17, belly), (-4, -1.4, 7, 8, 3, 8, coat), (-3.5, 2, -16, 7, 9, 4, coat))
    s.part('neck', 'horse', (0, 4, -12), (-3, -15, -5, 6, 19, 8, coat), (-2.6, -8, -7, 5, 12, 3, coat), rot=(38, 0, 0))
    s.part('mane', 'neck', (0, -15, 2.6), (-1.5, -3, -2, 3, 19, 4, mane), (-1, -1, 1.6, 2, 16, 3, mane))
    s.part('head', 'neck', (0, -13, -1), (-3, -4, -6, 6, 7, 8, coat), (-2.5, -3, -12, 5, 5, 7, coat), (-2.6, -2.6, -14, 5.2, 4, 3, muzzle), (-1.5, -6, -5, 3, 3, 4, mane), rot=(-4, 0, 0))
    s.part('jaw', 'head', (0, 2, -3), (-2, 0, -10, 4, 2, 10, muzzle), (-2.5, -.5, -3, 5, 3, 5, coat))
    s.part('bridle', 'head', (0, 0, 0), (-3.3, -3.4, -8.6, 6.6, 6, 1, tack), (-3.3, -4.3, -1, 6.6, 8, 1, tack))
    if eye:
        for q in ('left', 'right'): s.paint('head', 0, q, 2, 2, eye if q == 'left' else [r[::-1] for r in eye], {'k': (10, 6, 6), 'y': (255, 190, 90)}, 'y')
    for q, k in SIDES:
        s.part(f'ear_{q}', 'head', (2 * k, -4, 0), (-1, -4, -.5, 2, 4, 1, coat), rot=(-14, 0, 14 * k))
        s.part(f'fore_{q}', 'horse', (3.6 * k, 7, -10), (-2, -2, -3, 4, 10, 6, coat), (-1.6, 6, -2, 3, 6, 4, leg))
        s.part(f'fore_shin_{q}', f'fore_{q}', (0, 10.5, 0), (-1.7, -1.5, -1.8, 3, 3, 4, leg), (-1.3, 0, -1.4, 3, 7, 3, leg))
        s.part(f'fore_hoof_{q}', f'fore_shin_{q}', (0, 6.5, 0), (-1.8, -2, -1.4, 4, 3, 4, mane), (-2, .5, -2.6, 4, 2.5, 5, hoof))
        s.part(f'hind_{q}', 'horse', (3.8 * k, 5, 11), (-2.4, -3, -4, 5, 11, 9, coat), (-1.8, 6, -2.4, 4, 5, 5, leg))
        s.part(f'hind_shin_{q}', f'hind_{q}', (0, 11, 0), (-1.8, -2, -2, 4, 4, 4, leg), (-1.4, 0, -1.5, 3, 9, 3, leg))
        s.part(f'hind_hoof_{q}', f'hind_shin_{q}', (0, 8.5, 0), (-1.8, -2, -1.4, 4, 3, 4, mane), (-2, .5, -2.6, 4, 2.5, 5, hoof))
    s.part('tail', 'horse', (0, 1, 16), (-1.5, -1, -1, 3, 9, 3, mane), rot=(24, 0, 0))
    s.part('tail_tip', 'tail', (0, 7, 0), (-2, 0, -1.5, 4, 13, 4, mane), rot=(-10, 0, 0))


LIMBS = {}
for q, k in SIDES:
    LIMBS[f'f_{q}'] = (f'fore_{q}', f'fore_shin_{q}', f'fore_hoof_{q}', 10.5, 6.5, (0, 0, 1), True)
    LIMBS[f'h_{q}'] = (f'hind_{q}', f'hind_shin_{q}', f'hind_hoof_{q}', 11, 8.5, (0, .2, -1), True)
STAND = {'f_left': (3.6, 3, 10), 'f_right': (-3.6, 3, 10), 'h_left': (3.8, 3, -13), 'h_right': (-3.8, 3, -13)}


def feet(at, phases, reach, lift, down=.5, tuck=60):
    """Where each hoof is, that far (0 to 1) through a stride. phases: when each comes down. down: how much of the stride it's on the ground for."""
    out = {}
    for name, was in phases.items():
        x, y, z = STAND[name]
        f = (at - was) % 1
        if f < down:
            u = f / down
            out[name] = {'to': (x, y, z + reach * (.5 - u)), 'turn': (max(0, u - .7) * 60, 0, 0)}
        else:
            u = (f - down) / (1 - down)
            e = (1 - math.cos(math.pi * u)) / 2
            out[name] = {'to': (x, y + lift * math.sin(math.pi * u) * (1.25 - .5 * u), z + reach * (e - .5)), 'turn': (tuck * math.sin(math.pi * min(1, u * 1.15)) if u < .87 else -12 * (1 - u) / .13, 0, 0)}
    return out


WALK = {'h_left': 0, 'f_left': .25, 'h_right': .5, 'f_right': .75}
GALLOP = {'h_left': 0, 'h_right': .1, 'f_left': .42, 'f_right': .54}
