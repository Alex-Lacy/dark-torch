"""A loft's bird from so far below that only its body and its wings can be seen: three boxes and two textures, for the flock overhead.
First-draft art by Opus: needs Astra review."""
from creatures.garden_fledge_common import *


def body(p):
    return {'body': grey(p, .82 if p.face == 'bottom' else 1)}


def wing(p):
    """The inner half is the body's colour and the outer the colour of where it was last let go. Its trailing edge runs forward to the tip."""
    out, back = abs(p.X), p.Z + 4
    long = 8 if out < 8 else 8 - (out - 8) * .55
    if back > long or out > 14 and back < 1: return None
    if p.face in ('left', 'right') and out > 1 and back > 4: return None
    if p.face == 'back' and out > 8: return None
    return {'tips' if out > 8 else 'body': grey(p, .84 if p.face == 'bottom' else 1)}


def make():
    g = Bird('FledgeFlock', 'garden/fledge/garden_fledge_flock', seed=79, note='A bird of the loft seen from far below: a body and two wings.')
    g.part('bird', None, (0, 24, 0))
    g.part('body', 'bird', (0, -7.6, 1), (-2, -1.5, -9, 4, 3, 18, body))
    for q, j in (('left', 1), ('right', -1)):
        g.part(f'wing_{q}', 'body', (1.4 * j, -1.15, -1.5), (0 if j > 0 else -16, -.5, -4, 16, 1, 8, wing))
    # Two poses: wings up, wings down.
    hold = lambda a: {'wing_left': {'r': (0, 0, -a)}, 'wing_right': {'r': (0, 0, a)}}
    g.move('FLAP', .5, [(0, hold(38)), (.2, hold(-26)), (.5, hold(38))], loop=True)
    g.move('GLIDE', 1, [(0, hold(9)), (1, hold(9))], loop=True)
    return g


MADE = [make()]
