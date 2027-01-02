"""Bent wire. The turns pitch down independently so the boot straps stay put."""
from math import atan, degrees
from sculpt import hexes
from worn import Worn

hide = hexes('341e19 573022 824329 ac6033 d58b4b')
wire = hexes('252832 444955 707986 9aa8b1 cad5d5')


def strap(s):
    if s.face == 'front' and s.w == 9 and s.x in (4, 5, 6):
        return wire[1 if (s.x, s.y) == (5, 1) else 4 - s.y]
    return hide[4 if s.face == 'top' else (3, 2, 1, 2, 1)[s.y % 5]]


def iron(s):
    if s.face in ('top', 'bottom'):
        return wire[4 if s.face == 'top' else 0]
    return wire[3 if s.x < s.w / 2 else 2]


for name, pitch in [('spring_heels', .34), ('spring_heels/shut', .122)]:
    boot = Worn(name)
    boot.pair('leg', (.18, 10, -2.1), (-4.25, 0, -.5, 9, 3, 1, strap), over=(.21, 0, -.6))
    boot.pair('leg', (.18, 10, 2.1), (-4.25, -.25, -.5, 9, 5, 1, strap), over=(.21, 0, .6))
    boot.pair('leg', (2.2, 10, 0), (-.5, .3, -5.5, 1, 4, 11, strap), over=(.6, 0, 0))
    angle = degrees(atan(pitch / 2.5))
    # Start inside the back strap and wind towards the toe on the outside.
    for i in range(7):
        x, z, rx, rz = [(0, 2, 0, angle), (1.25, .75, angle, 0),
                        (0, -.5, 0, -angle), (-1.25, .75, -angle, 0)][i % 4]
        rod = (-3, -.5, -.5, 6, 1, 1) if not rx else (-.5, -.5, -3, 1, 1, 6)
        boot.pair('leg', (x, 12.2 + pitch * i, z), (*rod, iron, {'grow': -.08}),
                  rot=(rx, 0, rz), over=(0, .55, .38))
