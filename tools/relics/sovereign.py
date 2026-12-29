"""The Vacant Crown. Each torn arc rocks about its own centre."""
from sculpt import hexes, pick
from worn import Worn

GOLD = hexes('2c2020 513825 81592e ae8040 cba45a ffe49b')
IVORY = hexes('76512f b39a61 d9c58b eee0af')
STONE = hexes('172f32 26625f 409b8f 8acbc0')


def brass(s):
    # Broad patches of tarnish collect under the rolled lip.
    stain = s.noise(s.X, s.Y, s.Z, 4)
    if s.face == 'top':
        return pick(GOLD, 3.6 + stain)
    if s.face == 'bottom':
        return GOLD[1]
    bevel = 1 if s.y == 0 or s.x == 0 else 0
    if s.y == s.h - 1:
        bevel = -1
    return pick(GOLD[:5], 2.4 + bevel + 1.6 * stain + s.light)


def fracture(s):
    if s.face == 'left' or (s.face == 'front' and s.x == s.w - 1):
        return GOLD[5]
    return brass(s)


def tooth(s):
    return pick(IVORY, 1 + s.y + s.light - .6 * s.x)


def turquoise(s):
    if s.face != 'front':
        return GOLD[1]
    return STONE[int(('3302', '2022', '1201', '1101')[s.y][s.x])]


crown = Worn('sovereign_of_belial', 207)
# Broad arc. The two lengths of the front lip leave a bite out of the rim.
crown.on('head', (-3.8, -11.05, 0),
         (-5, -2, -11, 10, 4, 3, fracture),
         (-5, -2, 8, 10, 4, 3, brass),
         (-5.3, -1.7, -8.5, 3, 3, 17, brass),
         (-5.4, .6, -11.4, 6, 2, 4, brass),
         (2.4, .6, -11.4, 3, 2, 4, fracture),
         (-5.6, .5, -7.8, 3, 2, 16, brass),
         (-5.4, .6, 7.5, 9, 2, 4, brass),
         # Tall split-side finial and the shorter corner points.
         (1.4, -7, -10.8, 3, 6, 3, brass),
         (1.9, -9.5, -10.4, 2, 3, 2, brass),
         (-5.2, -5.5, -10.7, 3, 4, 3, brass),
         (-5.5, -6, -2, 3, 5, 4, brass),
         (-5.2, -5.8, 8.3, 3, 5, 3, brass),
         (1, -7, 8.2, 3, 6, 3, brass),
         (-3, -3, -12.5, 4, 4, 2, turquoise),
         (-3.5, 1.9, -10.8, 2, 3, 2, tooth),
         (-.9, 2.1, -10.6, 1, 2, 2, tooth),
         (1, 1.6, 8.5, 2, 3, 2, tooth),
         rot=(0, 0, -7), over=(0, -1, 0), sway=.65, beat=.008)

# Lighter arc. Only the stump of the innermost point remains.
crown.on('head', (4.1, -11.85, 0),
         (-4, -2, -11, 8, 4, 3, brass),
         (-4, -2, 8, 8, 4, 3, brass),
         (1.3, -1.7, -8.5, 3, 3, 17, brass),
         (-2.9, .5, -11.4, 7, 2, 4, brass),
         (1.6, .6, -7.8, 3, 2, 16, brass),
         (-3.5, .5, 7.5, 8, 2, 4, brass),
         (-3.8, -3.2, -10.7, 2, 2, 2, brass),
         (1.1, -6.5, -10.8, 3, 5, 3, brass),
         (1.6, -8, -10.4, 2, 2, 2, brass),
         (1.5, -4.5, -1, 3, 4, 4, brass),
         (1.2, -6.5, 8.3, 3, 5, 3, brass),
         (-2, 1.9, -10.8, 2, 3, 2, tooth),
         rot=(0, 0, 3), over=(0, -1, 0), sway=.35, beat=.013)
