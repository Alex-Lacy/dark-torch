"""The Moon, a fragment: a fist of it goes round above its wearer's brow, and what it has picked up goes round with it."""
from sculpt import hexes, pick
from worn import Worn

MOON = hexes('494c58 747887 9a9eab bfc2ca dfe1e4 f6f4ec')


def rock(s):
    """Pale and pitted; its craters are dark on the side the light comes from and lit on the other."""
    # The sun is always to one side of it: a rim of ice-white where two faces meet.
    if s.w > 4 and s.edge and (s.face == 'front' and s.x == s.w - 1 or s.face == 'left' and s.x == 0 or s.face == 'top' and s.x == s.w - 1): return (226, 244, 255)
    n = s.noise(s.X, s.Y, s.Z, 3)
    pit = s.noise(s.X + 9, s.Y, s.Z, 2.2) > .66
    return pick(MOON, (1.1 if pit else 2.9 + n) + s.light * .8 + s.r.uniform(-.3, .3))


w = Worn('moon_fragment', 401)
w.on('body', (0, -11, 0), (-4, -3, -3, 8, 6, 6, rock), (-3, -4, -3, 6, 8, 6, rock), (-3, -3, -4, 6, 6, 8, rock), coil=(0, 7.6, 14, 0, 1.7, True))
for a, r, y, big in ((38, 8.4, -10.3, 2), (62, 6.9, -11.6, 1), (205, 8.0, -11.2, 1), (176, 7.2, -10.6, 2)):
    w.on('body', (0, y, 0), (-big / 2, -big / 2, -big / 2, big, big, big, rock), rot=(20, 0, 35), coil=(a, r, 14, 0, 1.7, True))
