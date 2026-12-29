"""The Vacant Crown. Each torn arc rocks about its own centre."""
from sculpt import hexes, pick
from worn import Worn

GOLD = hexes('2c2020 513825 81592e ae8040 cba45a ffe49b')
IVORY = hexes('76512f b39a61 d9c58b eee0af')
STONE = hexes('172f32 318277 61b8a5')


def brass(s):
    # Broad patches of tarnish collect under the rolled lip.
    stain = s.noise(s.X, s.Y, s.Z, 4)
    if s.face == 'top':
        return pick(GOLD, 3.6 + stain)
    if s.face == 'bottom':
        return GOLD[1]
    if s.y == 0:
        return GOLD[4] if stain > -.4 else GOLD[3]
    bevel = 1 if s.x == 0 else 0
    if s.y == s.h - 1:
        bevel = -1
    return pick(GOLD[:5], 2.65 + bevel + 1.6 * stain + s.light)


def fracture(s):
    if s.face == 'left' or (s.face == 'front' and s.x == s.w - 1):
        return GOLD[5]
    return brass(s)


def tooth(s):
    return pick(IVORY, 1 + s.y + s.light - .6 * s.x)


def turquoise(s):
    if s.face != 'front':
        return GOLD[1]
    return STONE[int(('202', '102', '110')[s.y][s.x])]


crown = Worn('sovereign_of_belial', 207)
# Step the corners in from the side rail. The split changes direction
# where it crosses the projecting lower lip of the front band.
crown.on('head', (-2.7, -10.85, 0),
         (-2.65, -2, -10, 6, 3, 3, fracture),
         (-2.3, .4, -10.4, 7, 2, 3, fracture),
         (-4, -1.8, -8.5, 3, 4, 4, brass),
         (-4.7, -1.9, -5, 3, 4, 10, brass),
         (-4, -1.8, 4.5, 3, 4, 4, brass),
         (-2.85, -2, 7, 6, 4, 3, brass),
         # Spires at the fracture, on the side and behind.
         (.95, -6, -9.8, 3, 5, 2, brass),
         (1.82, -8.5, -9.6, 2, 3, 1, brass),
         (-4.5, -5, -1.5, 2, 4, 3, brass),
         (-4.3, -6.5, -.9, 1, 2, 2, brass),
         (.7, -5.5, 7.5, 3, 4, 2, brass),
         (1.7, -7, 7.8, 1, 2, 1, brass),
         (-3.8, -4.3, -8, 2, 3, 2, brass),
         (-1.93, -2.3, -11.3, 3, 3, 2, turquoise),
         (.9, 2, -10.1, 2, 2, 2, tooth),
         rot=(0, 0, -5), over=(0, -1, 0), sway=.65, beat=.008)

# The lighter arc has lost its rear finial, leaving a short stump.
crown.on('head', (2.7, -11.35, 0),
         (-4.2, -2, -10, 6, 3, 3, brass),
         (-3, .4, -10.4, 5, 2, 3, brass),
         (1, -1.8, -8.5, 3, 4, 4, brass),
         (1.7, -1.9, -5, 3, 4, 10, brass),
         (1, -1.8, 4.5, 3, 4, 4, brass),
         (-2.9, -2, 7, 5, 4, 3, brass),
         (-3.65, -5.1, -9.8, 3, 4, 2, brass),
         (-3.35, -7.6, -9.6, 2, 3, 1, brass),
         (2.5, -4.8, -1.5, 2, 4, 3, brass),
         (3.3, -6.4, -.9, 1, 2, 2, brass),
         (-2.5, -3.3, 7.5, 2, 2, 2, brass),
         (1.6, -4, -8, 2, 3, 2, brass),
         (1.9, -4.7, 5.3, 2, 4, 3, brass),
         (-1.5, 2, -10.1, 2, 2, 2, tooth),
         rot=(0, 0, 1), over=(0, -1, 0), sway=.35, beat=.013)
