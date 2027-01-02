"""The Ziz's flight feather, lashed to a baldric."""
from sculpt import hexes, pick
from worn import Worn

storm = hexes('101821 202d39 394857 586b79 82939e bbc9cf')
light = hexes('3979a8 67b5e6 9ddfff e0f8ff')
hide = hexes('1e1615 392721 533932 795641 976f4e')
brass = hexes('38271e 67462e 9f7548 d0a86c f3d696')


def leather(s):
    return pick(hide, 1 if s.edge else 3 + (s.y // 5) % 2)


def clasp(s):
    return pick(brass, 1 if s.edge else 4 - s.y // 2)


def vane(s):
    x, y = round(s.X + .5), s.y
    r = abs(x)
    if s.face not in ('front', 'back'):
        return None
    width = min(5, 1 + y // 3, (39 - y) // 2)
    if x < 0 and y > 9:
        width -= 1
    if r > width or (x, y - r) in ((4, 10), (5, 10), (-4, 19), (5, 24), (4, 24)):
        return None
    if r == 0:
        return light[2], True
    if r == width:
        return storm[0]
    if y < r + 5:
        return storm[1]
    if y - r in (6, 7, 23):
        return storm[5]
    return pick(storm, 3 + (1, 0, 0, -1, -1)[(y + r + (x < 0)) % 5] - (r > 3))


def shaft(s):
    if s.face == 'back':
        return light[3 if s.y < 20 else 2], True
    return light[0]


w = Worn('ziz_pinion')
w.on('body', (0, 5.5, -2.45),
     (-2, -14, -0.5, 4, 28, 1, leather),
     (-3, -4, -1.6, 6, 6, 1, clasp),
     (-1, -3, -2.3, 2, 4, 1, leather),
     rot=(0, 0, 30), over=(0, 0, -1))
w.on('body', (3.35, -.35, 0), (-2, -.5, -6.5, 4, 2, 13, leather), over=(0, -.85, 0))
w.on('body', (0, 5.5, 2.55), (-2, -14, -.6, 4, 28, 1, leather),
     rot=(0, 0, 30), over=(0, 0, 1))
w.on('body', (-3.5, 11.7, 3.4),
     (-5.5, -47, -1, 11, 39, 2, vane),
     (-.5, -45, .35, 1, 46, 2, shaft),
     (-2, -8, -1.4, 4, 9, 3, clasp),
     (-6, -17, -1.7, 12, 4, 5, leather),
     (-2.5, -18, 3, 5, 6, 1, clasp),
     rot=(-3, 0, 33), over=(0, 0, 1), sway=1)
