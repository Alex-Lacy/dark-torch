"""
Swordgrass: swords and snapped blades of a person's size, a few to a block, from shards round your ankles to swords taller than
you. Which model stands for which size (abyss_assets.py calls this), and the turns that draw_swordgrass.py, which draws the
models and their sheet, leans its blades with. A model's boxes can each be turned any way about any point.
"""
import math

COUNTS = (9, 12, 12, 10)


def mul(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def about(axis, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return {'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis]


def apply(m, p): return [sum(m[i][k] * p[k] for k in range(3)) for i in range(3)]


def angles(m):
    """The turns about x, then y, then z that make this one."""
    y = math.asin(max(-1, min(1, -m[2][0])))
    return [round(math.degrees(a), 3) for a in (math.atan2(m[2][1], m[2][2]), y, math.atan2(m[1][0], m[0][0]))]


def swordgrass(state, model):
    state('swordgrass', {'variants': {f'size={size}': [{'model': f'{model}/{size}_{n}'} | ({'y': y} if y else {}) for n in range(count) for y in (0, 90, 180, 270)]
                                      for size, count in enumerate(COUNTS, 1)}})
