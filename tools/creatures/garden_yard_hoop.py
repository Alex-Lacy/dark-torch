"""The yard children's hoop: a bent sapling with its bark still on, mended with one pale splice. It stands on its rim and rolls forward.
First-draft art by Opus: **needs Astra review**."""
import math

from sculpt import *

BARK = hexes('3d2716 553720 6d482b 875c38 a17349')
PALE = hexes('b99763 d2b27c e6cb98')
CORD = hexes('4a3a2a 6a5540')
RADIUS, BITS, WIDE, THICK = 6.4, 16, 2, 1


def make():
    g = Sculpt('YardHoop', 'garden_yard/hoop', seed=8, note='Four sticks, bent round and pegged.')
    bark, pale = wood(BARK, 'z', base=2.6), wood(PALE, 'z')
    g.part('body', None, (0, 24, 0))
    g.part('hoop', 'body', (0, -RADIUS, 0))
    long = math.ceil(2 * RADIUS * math.tan(math.pi / BITS))
    for i in range(BITS):
        splice = i in (1, 2, 3)
        tie = [(-WIDE / 2, -RADIUS, -0.5, WIDE, THICK, 1, flat(CORD[1], 8), {'grow': 0.22})] if i in (1, 3) else []
        g.part(f'bit{i}', 'hoop', (0, 0, 0), (-WIDE / 2, -RADIUS, -long / 2, WIDE, THICK, long, pale if splice else bark, {'grow': -0.02 * (i % 2)}), *tie, rot=(360 * i / BITS, 0, 0))
    g.move('ROLL', 1, [(0, {'hoop': (0, 0, 0, 'steady')}), (1, {'hoop': (360, 0, 0, 'steady')})], loop=True)
    # Over on its side, and round on its rim, lower and quicker, until it's still.
    lie = lambda t, off, a: (t, {'body': {'r': (off * math.sin(a), 0, 90 - off * abs(math.cos(a))), 'p': (0, 1 + 0.1 * off, 0)}})
    g.move('FALL', 0.6, [(0, {'body': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (0.1, {'body': {'r': (0, 0, 14), 'p': (0, 0.2, 0)}}), (0.2, {'body': {'r': (0, 0, 50), 'p': (0, 0.8, 0)}}), (0.28, {'body': {'r': (0, 0, 90), 'p': (0, 1, 0)}}),
                         lie(0.34, 11, 0.4), lie(0.39, 7, 1.9), lie(0.44, 6, 3.4), lie(0.48, 4, 4.9), lie(0.52, 2.5, 6.4), lie(0.56, 1, 7.9), lie(0.6, 0, 0)], ends=True)
    return g


MADE = [make()]
