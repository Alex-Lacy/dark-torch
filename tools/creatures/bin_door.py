"""The door of a granary bin, which seals itself with dew against the Lean Kine. At half size."""
from sculpt import *

# ---- The door of a granary bin, two blocks high at half size, and the skin of dew that seals it. ----
LIME, POST = hexes('8a8494 aca6b2 cbc6cf e2dfe4 f2f0f3'), hexes('2b2230 42344a 5d4c66 7b6985')
DEW = hexes('9fc4e6 c4def2 e6f3fb ffffff')


def dewy(p):
    """Drops run together into a web you can see through."""
    n = p.noise(p.X * 1.4, p.Y, p.Z, 2.2)
    if abs(n) < 0.16: return DEW[2], True
    return (DEW[3], True) if n > 0.62 else (DEW[1], True) if (p.x + p.y) % 3 == 0 and p.r.random() < 0.6 else None


d = Sculpt('BinDoor', 'yesod/bin_door', seed=44, note='The one door of a granary bin. Its leaf slides up to open it, and dew seals it.')
d.part('body', None, (0, 24, 0), (-8, -13, -1.5, 2, 13, 3, wood(POST)), (6, -13, -1.5, 2, 13, 3, wood(POST)), (-9, -15, -2, 18, 2, 4, wood(POST, along='x')), (-8, -1, -2, 16, 1, 4, stone(LIME)))
d.part('leaf', 'body', (0, -1, 0), (-6, -12, -0.5, 12, 12, 1, wood(LIME, planks=4)), (-6, -10, -0.9, 12, 1, 1, wood(POST, along='x')), (-6, -4, -0.9, 12, 1, 1, wood(POST, along='x')), (-1, -7, -1.4, 2, 2, 1, metal(hexes('4a4450 6d6675 9a93a2 cac4d2'))))
d.part('dew', 'body', (0, -1, -1.2), (-6, -12, 0, 12, 12, 0.1, dewy))
GONE, HERE = {'s': (0.01, 0.01, 0.01)}, {'s': (1, 1, 1)}
UP = {'leaf': {'p': (0, 11.4, 0), 's': (1, 0.12, 1)}}
d.move('SHUT', 1, [(0, {'dew': GONE}), (1, {'dew': GONE})], loop=True)
d.move('OPEN', 0.5, [(0, {'dew': GONE, 'leaf': {'p': (0, 0, 0), 's': (1, 1, 1)}}), (0.5, {'dew': GONE, **UP})], ends=True)
d.move('SEAL', 0.8, [(0, {'dew': GONE, **UP}), (0.5, {'dew': {'s': (1.08, 1.04, 1)}, 'leaf': {'p': (0, 0, 0), 's': (1, 1, 1)}}), (0.8, {'dew': HERE, 'leaf': {'p': (0, 0, 0), 's': (1, 1, 1)}})], ends=True)
MADE = [d]
