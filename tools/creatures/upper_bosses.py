"""Netzach's: what shows of the Unkindness. Ladon and the birds have scripts of their own."""
from sculpt import *

FEATHER = hexes('060709 0d0f13 171a20 242932 363d4a 4e5868')
plume = feathers(FEATHER, w=2, h=3)
# ---- What shows of them on whatever they've got into ----
u = Sculpt('RavenRuff', 'netzach/raven_ruff', seed=115, note='Black feathers at the neck and wrists of a body seven ravens are wearing.')
u.part('body', None, (0, 24, 0))
u.part('collar', 'body', (0, -24, 0), *[(8 * math.sin(math.radians(i * 45)) - 2, -2, 6 * math.cos(math.radians(i * 45)) - 1, 4, 6, 2, plume) for i in range(8)], (-5, -1, -3, 10, 3, 6, plume))
for side, k in (('left', 1), ('right', -1)): u.part(f'cuff_{side}', 'body', (6 * k, -14, 0), (-3, -1, -3, 6, 3, 6, plume), (-3.5, 1, -3.5, 7, 2, 7, fur(FEATHER, ragged=2)))
MADE = [u]
