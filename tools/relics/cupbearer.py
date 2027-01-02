"""A little chased cup slung by both handles from a belt stud."""
from sculpt import hexes
from worn import Worn

silver = hexes('303844 526171 8294a3 b4c7ce e8efea fff9de')
gold = hexes('523121 87522c c48740 ebbb66 ffe5a2')


def plate(s):
    if s.face == 'top':
        return silver[4 if s.edge else 0]
    if s.face == 'bottom':
        return silver[1]
    return silver[[3, 5, 3, 2, 1, 3][s.x % 6] - (s.y > 1)]


def link(s):
    return silver[1 if s.face == 'bottom' else 4 - s.y % 2 * 2]


def stud(s):
    return gold[4 if s.face == 'top' else 3 - s.y % 3]


cup = Worn('cupbearer')
anchor = (2, 9.4, -2.35)
forward = (0, 0, -1)
cup.on('body', anchor, (-1, -1, -1, 2, 2, 2, stud), over=forward)
for sign in (-1, 1):
    cup.on('body', anchor, (-.5, 0, -.6, 1, 7, 1, link),
           rot=(-16, 0, -sign * 42), over=forward)
cup.on('body', (2, 11.9, -3.35),
       (-3, 0, -2, 6, 3, 4, plate), (-3.5, -.6, -2.5, 7, 1, 5, plate),
       (-2, 2.7, -1.5, 4, 1, 3, plate), (-1, 3.4, -1, 2, 2, 2, stud),
       (-2, 5, -1.5, 4, 1, 3, plate),
       (-5, -.3, -.6, 2, 1, 1, link), (3, -.3, -.6, 2, 1, 1, link),
       (-5.3, .1, -.35, 1, 3, 1, plate), (4.3, .1, -.35, 1, 3, 1, plate),
       (-4.7, 2.35, -.7, 2, 1, 1, link), (2.7, 2.35, -.7, 2, 1, 1, link),
       over=forward, sway=5)
