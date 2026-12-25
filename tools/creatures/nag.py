"""The nag tied at the end of the Knight's bridge. It has done this before, and it has never once won."""
import math

from horse import GALLOP, LIMBS, STAND, WALK, feet, horse
from limbs import Limbs, smooth
from sculpt import *

COAT = hexes('4a4038 6a5c4c 85745e 9c8a70 b09f85 c2b49c')
MANE = hexes('2a2522 3e3732 57504a 706860')
LEATHER = hexes('2a1c14 44301f 5f452c 7a5c3c')
RUG = hexes('3a3046 544664 6e5f80 8a7c9a')

s = Sculpt('Nag', 'yesod/nag', seed=117, note="Rocinante's opposite number.")
coat = fur(COAT, base=2.6, shag=.9)
horse(s, coat, fur(COAT, base=1.6, shag=.9), fur(MANE, base=1.6, shag=1.2, ragged=4), stone(MANE), fur(hexes('5a4c40 7a6a5a 9a8a78'), base=1, shag=.3), flat(LEATHER[1]), leg=fur(COAT, base=1.9, shag=.8), eye=['kk', '.k'])
s.part('rug', 'horse', (0, -1, 0), (-6.1, -.2, -6, 12.2, 7, 12, cloth(RUG, base=1.8, folds=.8, torn=2)))
s.part('saddle', 'horse', (0, -1, 0), (-4, -1.4, -4.5, 8, 2, 9, wood(LEATHER)), (-3, -3.4, 3.4, 6, 3, 1.6, wood(LEATHER)), (-1.4, -3.4, -5, 2.8, 2.6, 1.6, wood(LEATHER)))
for q, k in (('left', 1), ('right', -1)):
    s.part(f'stirrup_{q}', 'saddle', (4.6 * k, 0, -1), (-.5, 0, -.6, 1, 9, 1.2, flat(LEATHER[2])), (-1, 9, -1.4, 2, 1, 2.8, iron(hexes('3a3a40 5a5a60 84848a a8a8ae'))))
    # You can count them.
    s.part(f'ribs_{q}', 'horse', (5.6 * k, 3, 3), *[(-.3, 0, -2 + 2.6 * i, .6, 7, .9, flat(COAT[1])) for i in range(3)])

R = Limbs(s, LIMBS, STAND)
sin, cos, tau = math.sin, math.cos, 2 * math.pi


def P(feet=None, by=(0, 0, 0), horse=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), tail=(0, 0, 0), ears=0, wind=0, open=0):
    p = R.pose(**{'horse': {'r': horse, 'p': by}, 'neck': neck}, **(feet or {}))
    p |= {'head': head, 'jaw': (open, 0, 0), 'tail': (wind + tail[0], tail[1], tail[2]), 'tail_tip': (wind * .3, 0, tail[2] * .8)}
    for q, k in (('left', 1), ('right', -1)): p[f'ear_{q}'], p[f'stirrup_{q}'] = (-ears, 0, 0), (wind * .3, 0, -k * wind * .2)
    return p


def stride(t):
    a = tau * t
    return P(feet(t, WALK, 22, 4, .64, 34), by=(0, .6 * cos(2 * a), 0), horse=(1.2 * sin(2 * a), 0, 1.6 * sin(a)), neck=(12 + 5 * sin(2 * a + .6), 0, 0), head=(-6 - 3 * sin(2 * a), 0, 0), tail=(0, 0, 8 * sin(a)), ears=10)


def gallop(t):
    a = tau * t
    pitch, lag = 6 * sin(a - tau * .4), 6 * sin(a - tau * .52)
    return P(feet(t, GALLOP, 32, 9, .36, 66), horse=(pitch, 0, 0), by=(0, .4 + 2.6 * cos(a - tau * .92), 0), neck=(4 + 1.6 * lag, 0, 0), head=(4 - .6 * lag, 0, 3 * sin(a)), ears=26, open=16 + 5 * sin(a), wind=30 + 7 * sin(a + 1), tail=(0, 0, 8 * sin(a)))


low = dict(neck=(20, 0, 0), head=(-6, 0, 0), ears=14)
s.move('IDLE', 5, smooth([(0, P(**low)), (1.1, P(neck=(24, 4, 0), head=(-2, 0, 6), ears=20, tail=(0, 0, 14))), (1.5, P(neck=(23, 4, 0), head=(-6, 0, -4), ears=2, tail=(0, 0, -10))), (2.6, P(neck=(18, -3, 0), head=(-8, 0, 0), ears=16)), (3, P(neck=(14, -3, 0), head=(-4, 0, 0), ears=24, open=14, by=(0, -.4, 0))), (3.5, P(neck=(20, -3, 0), head=(-8, 0, 0), ears=16)), (5, P(**low))]), loop=True)
s.move('WALK', 1.2, smooth([(1.2 * i / 12, stride(i / 12)) for i in range(13)]), loop=True)
s.move('RUN', .5, smooth([(.5 * i / 12, gallop(i / 12)) for i in range(13)]), loop=True)
MADE = [s]
