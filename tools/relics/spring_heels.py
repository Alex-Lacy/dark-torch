"""A raised boot sole, a single square spring and a fixed tread on each leg."""
from math import atan, degrees
from sculpt import hexes
from worn import Worn

hide = hexes('341e19 573022 824329 ac6033 d58b4b')
steel = hexes('293544 4b6273 859ba8 bcd5df e5f5f6 fffef0')


def strap(s):
    if s.face == 'front' and s.w == 9 and s.x in (4, 5, 6):
        return steel[1 if (s.x, s.y) == (5, 1) else 4 - s.y]
    return hide[4 if s.face == 'top' else max(1, 3 - s.y)]


def iron(s):
    if s.face in ('top', 'bottom'):
        return steel[5 if s.face == 'top' else 2]
    return steel[(5 if s.x < s.w // 2 else 4) - s.y]


def tread(s):
    if s.face in ('top', 'bottom'):
        return steel[2 if s.face == 'top' else 0]
    return steel[3 - 2 * s.y if s.x in (1, s.w - 2) else 2 - 2 * s.y]


for name, pitch in [('spring_heels', .79), ('spring_heels/shut', .245)]:
    boot = Worn(name)
    # The plate's farthest corner stays within the hip-to-ground radius of 12.
    boot.pair('leg', (.72, 11, 0), (-5, -1, -6.5, 10, 2, 13, tread))
    # Step the underside toward the ground as it approaches the ankle axis.
    boot.pair('leg', (.52, 11.55, 0), (-4.5, -.5, -4, 9, 1, 8, tread))
    boot.pair('leg', (.35, 11.739, 0), (-4, -.5, -1, 8, 1, 2, tread))
    bottom = 10.17
    sole = bottom - 4.5 * pitch - .75
    boot.pair('leg', (.6, sole, 0), (-5, -1, -6, 10, 2, 12, tread))
    boot.pair('leg', (.75, sole - 1.5, 0),
              (-4.5, 0, -5, 9, 2, 10, strap, {'grow': .55}))

    # The two front runs meet the sole and tread at opposite corners.
    across = degrees(atan(pitch / 4))
    along = degrees(atan(pitch / 5.5))
    for i, (x, z, rx, rz) in enumerate([
        (.62, -2.75, 0, across), (2.62, 0, -along, 0),
        (.62, 2.75, 0, -across), (-1.38, 0, along, 0),
        (.62, -2.75, 0, across)
    ]):
        bar = (-1, -1, -6.5, 2, 2, 13) if rx else (-5, -1, -1, 10, 2, 2)
        boot.pair('leg', (x, bottom - (4 - i) * pitch, z),
                  (*bar, iron, {'grow': -.07}), rot=(rx, 0, rz),
                  over=(.35 if i == 1 else 0, 0, 0))
