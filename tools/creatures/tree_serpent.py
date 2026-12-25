"""The serpent at the foot of a tree of knowledge. It has no colour, like everything where it lives. The game lays its lengths along its coils."""
from sculpt import *

GREY = hexes('17181a 232427 313338 44474c 5b5f65 777b81 989ca1')
PALE = hexes('55585c 73767a 8f9295 a9abad c0c1c2')

back = scales(GREY, w=3, h=2)
s = Sculpt('TreeSerpent', 'daat/tree_serpent', seed=12, note='The serpent at the foot of a tree of knowledge.')


def length(w, h, d):
    """Pale beneath, with a row of darker saddles along the back."""
    under = scales(PALE, w=6, h=2, gloss=0.5)

    def at(p):
        if p.face == 'bottom' or p.face in ('right', 'left') and p.y == p.h - 1:
            return under(p)
        c = back(p)
        if p.face == 'top' and abs(p.x - (p.w - 1) / 2) < 1.6 and (p.y // 2) % 2 == 0:
            return GREY[0]
        return c
    return (-w / 2, -h / 2, -d / 2, w, h, d, at)


COILS = 26
for i in range(COILS):
    # Thickest a third of the way back, and next to nothing at the tail.
    w = 3 if i < 2 else 4 if i < 14 else 3 if i < 20 else 2 if i < 24 else 1
    s.part(f'coil_{i}', None, (0, 22, i * 4), length(w, w if w < 4 else 3, 5))
top = scales(GREY, w=2, h=2)
s.part('head', None, (0, 22, -4), (-2.5, -1.5, -4, 5, 2, 5, top), (-1.5, -1.5, -7, 3, 2, 3, top), (-2.5, 0.5, -4, 5, 1, 5, scales(PALE, w=5, h=2)), (-1.5, 0.5, -7, 3, 1, 3, scales(PALE, w=5, h=2)))
s.part('tongue', 'head', (0, 0.5, -6.5), (-0.5, 0, -4, 1, 0, 4, flat(GREY[1])))
for side in ('right', 'left'):
    s.paint('head', 0, side, 1 if side == 'right' else 2, 0, ['wk', 'k.'], {'w': (226, 228, 230), 'k': GREY[0]})

s.move('IDLE', 4, [(0, {'tongue': {'s': (1, 1, 0.05)}}), (0.9, {'tongue': {'s': (1, 1, 0.05)}, 'head': (0, 0, 0)}), (1.0, {'tongue': {'s': (1, 1, 1)}}), (1.1, {'tongue': {'s': (1, 1, 1), 'r': (24, 0, 0)}}), (1.2, {'tongue': {'s': (1, 1, 1), 'r': (-20, 0, 0)}}),
                   (1.3, {'tongue': {'s': (1, 1, 0.05), 'r': (0, 0, 0)}}), (2.2, {'head': (-6, 8, 0)}), (3.2, {'head': (4, -9, 0)}), (4, {'tongue': {'s': (1, 1, 0.05)}, 'head': (0, 0, 0)})], loop=True)
MADE = [s]
