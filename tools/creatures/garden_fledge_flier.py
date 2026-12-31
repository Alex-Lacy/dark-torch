"""A loft's grown bird, which flies: round in the breast and small in the head, as a dove is, with its wings folded along it until it wants them.
It sits with its breast up. In the air its body lies level, and whatever moves it along points it.
First-draft art by Opus: needs Astra review."""
from creatures.garden_fledge_common import *

T = 1 / 20  # one tick
SIT = 25    # how far its breast is up when it sits
LONG = 10   # the inner board of a wing


def down(p):
    """Its breast is the lower front of it, and runs a little way round each side."""
    out = {'down': grey(p)}
    if p.face != 'top' and p.Z < -.6 and p.Y > -1.6 and (p.face != 'back'):
        out['breast'] = grey(p)
        out |= banded(p, .9)
    return out


def inner(p):
    return board('wings')(p)


def outer(p):
    """Its corner is rounded, and its trailing edge is three feathers."""
    j = p.box['side']
    out_ = p.X * j       # from where it's hinged to its tip
    back = p.Z + 2       # from its leading edge to its trailing one
    gone = (out_ > 8 and (back < 1 or back > 5)) or (out_ > 7 and back > 6) or (back > 7 and int(out_) % 3 == 2)
    if p.face in ('top', 'bottom') and gone: return None
    if p.face in ('left', 'right') and p.face == ('left' if j > 0 else 'right') and (back < 1 or back > 5): return None
    if p.face == 'front' and out_ > 8 or p.face == 'back' and (out_ > 7 or int(out_) % 3 == 2): return None
    line = p.face in ('top', 'bottom') and (int(out_) % 3 == 2 and back > 4)
    return {'tips': grey(p, .84 if line else 1)}


def hackle(p):
    """A stiff feather in a dark shade of its down, with a paler quill."""
    quill = p.face in ('back', 'front') and abs(p.X) < .6
    return {'down': grey(p, .76 if quill else .56 if p.face in ('left', 'right') else .66)}


def on_body(at):
    """A place in the world, from between its feet, as its body has it when it sits."""
    a = math.radians(SIT)
    y, z = at[1] + 7.6, at[2] - 1
    return at[0], y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a)


def as_hung(flare, out):
    """The turn of a wing that hangs like one side of a skirt, level with the ground however the body's tipped. flare: how far its foot stands out."""
    a, f, o = (math.radians(v) for v in (SIT, flare, out))
    # Where its length and its leading edge point: back and a little out, and down and out.
    along = (math.sin(o), 0, math.cos(o))
    lead = (math.sin(f) * math.cos(o), math.cos(f), -math.sin(f) * math.sin(o))
    onto = lambda v: (v[0], v[1] * math.cos(a) - v[2] * math.sin(a), v[1] * math.sin(a) + v[2] * math.cos(a))
    x, z = onto(along), tuple(-v for v in onto(lead))
    y = (z[1] * x[2] - z[2] * x[1], z[2] * x[0] - z[0] * x[2], z[0] * x[1] - z[1] * x[0])
    return tuple(math.degrees(v) for v in (math.atan2(y[2], z[2]), -math.asin(x[2]), math.atan2(x[1], x[0])))


# Each pair at rest: where it grows (x, y, z on the body), how it's turned, and how far its outer board is drawn in under the inner one, and turned.
REST = {1: ((4.9, 1.6, -4.4), (62, -86, 3), 6.4, (0, 0, 0)),
        2: ((2.6, -1.4, -1.2), (-8, -38, -52), 7, (0, 0, 0)),
        3: (on_body((6.8, -2.7, -4.6)), as_hung(38, 6), 7, (0, 0, 0))}
# And where each grows when they're open, and how much higher or lower it's held than the first.
OPEN_AT = {1: ((1.2, -2.2, -2.4), 0), 2: ((1.2, -3.2, .2), 24), 3: ((1.2, .2, 2.4), -24)}


def make():
    g = Bird('FledgeFlier', 'garden/fledge/garden_fledge_flier', seed=78, note='A grown bird of the loft, with every mark one may have. Whoever draws it hides those it has not.')
    g.part('bird', None, (0, 24, 0))
    for q, j in (('left', 1), ('right', -1)):
        g.part(f'leg_{q}', 'bird', (2 * j, -4, 0), (-.5, 0, -.5, 1, 3, 1, lambda p: {'fixed': BEAK_DARK}), (-1.5, 3, -2.8, 3, 1, 4, foot))
    g.part('body', 'bird', (0, -7.6, 1), rot=(-SIT, 0, 0))
    # A broad middle, a full breast, and a rump that narrows to the tail.
    g.part('torso', 'body', (0, 0, 0), (-4.5, -3, -4.5, 9, 6, 7, down), (-3.5, -4, -4.5, 7, 8, 7, down), (-3.5, -2.6, -6.5, 7, 6, 3, down), (-2.5, -1.4, -7.4, 5, 4, 2, down), (-3.5, -3.4, 1.5, 7, 6, 3, down), (-2.5, -3, 3.5, 5, 4, 3, down))
    g.part('neck', 'body', (0, -2, -5), (-2.5, -1.6, -2.5, 5, 4, 5, tinted('down'), {'grow': -.03}), rot=(SIT, 0, 0))
    # Inside its neck, and drawn down out of it by a whole bird, whose neck is long.
    g.part('throat', 'neck', (0, 0, 0), (-2, -1.4, -1.9, 4, 4, 4, tinted('down'), {'grow': -.1}))
    # Three plates on the nape, raked back, for a stormbird and a whole bird only. They grow from behind the skull and end below the top of it.
    g.part('hackles', 'neck', (0, -.6, 1.7))
    blade = lambda w, long: ((-w / 2, -long + 2, -.5, w, long - 2, 1, hackle, {'share': f'hackle{w}'}), (-w / 2 + 1, -long, -.5, w - 2, 2, 1, hackle, {'share': f'hackle_tip{w}'}))
    g.part('hackle_middle', 'hackles', (0, -.35, .25), *blade(4, 8), rot=(-56, 0, 0))
    for q, j in (('left', 1), ('right', -1)):
        g.part(f'hackle_{q}', 'hackles', (1.6 * j, .5, -.1), *blade(4, 7), rot=(-58, 0, 34 * j))
    g.part('head', 'neck', (0, 0, -.5))
    g.part('skull', 'head', (0, 0, 0), (-3.5, -4.5, -3, 7, 5, 5, tinted('down'), {'grow': .04}), (-2.5, -5.5, -3, 5, 7, 5, tinted('down'), {'grow': .06}), (-2.5, -4.5, -4, 5, 5, 7, tinted('down'), {'grow': .02}), (-1, -2.7, -7, 2, 2, 3, beak))
    for q, j in (('left', 1), ('right', -1)):
        # Wide apart, and more on its sides than its front.
        g.part(f'eye_{q}', 'skull', (2.68 * j, -2.55, -3.18), (-1, -1, -1, 2, 2, 2, eye, {'side': j}),
               (-1 - .38 * j, -1, -.6, 2, 2, 2, eye_rim, {'grow': .33}))
        # Shut, they come out over its eyes. Open, they're inside its head.
        g.part(f'eyelid_{q}', 'skull', (1.3 * j, -2.55, -2), (-1, -1, -1, 2, 2, 2, closed, {'grow': .12}))
    for n, (at, rot, slide, turn) in REST.items():
        g.part(f'wings{n}', 'body', (0, 0, 0))
        for q, j in (('left', 1), ('right', -1)):
            side = lambda x, w: x if j > 0 else -x - w
            g.part(f'wings{n}_{q}', f'wings{n}', (at[0] * j, at[1], at[2]), (side(0, LONG), -1, -2, LONG, 2, 9, inner), rot=(rot[0], rot[1] * j, rot[2] * j))
            # Under the inner board when it's folded, toward the body, so that all that shows of it is its end.
            g.part(f'wings{n}_{q}_outer', f'wings{n}_{q}', ((LONG - slide) * j, 0, 0), (side(0, 9), -.5, -1.9, 9, 1, 8, outer, {'side': j}), rot=(turn[0], turn[1] * j, turn[2] * j))
    g.part('tail', 'body', (0, -1.4, 6), rot=(SIT, 0, 0))
    crowns(g, 7, 5.5, -4)
    tails(g, 1, 0)
    moves(g)
    return g


# ---- How it holds itself ----

SHUT = {f'eyelid_{q}': {'p': (1.4 * j, 0, -1.2)} for q, j in (('left', 1), ('right', -1))}
OPEN = {n: {'p': (0, 0, 0)} for n in SHUT}


def spread(up=0, sweep=90, twist=0, bend=0, fold=0, late=None, outer=None, only=None, apart=1.0, side=None):
    """Its wings, opened. up: how high (degrees). sweep: from along its body, 0, to straight out, 90. twist: leading edge up. bend: how much higher
    the outer boards are than the inner ones. fold: how far the outer boards are drawn in, 0 to 1. late: (up, twist) for the second and third
    pairs, if they're not with the first. only: some of the pairs. apart: how far apart the pairs are held. side: one side only."""
    out = {}
    for n, (at, rot, slide, turn) in REST.items():
        if only and n not in only: continue
        (x, y, z), more = OPEN_AT[n]
        u, tw = late if late and n > 1 else (up, twist)
        b = bend if not isinstance(bend, tuple) else bend[n > 1]
        want = (-tw, -(90 - sweep), -(u + more * apart))
        for q, j in (('left', 1), ('right', -1)):
            if side and q != side: continue
            r = [a - c for a, c in zip(want, rot)]
            out[f'wings{n}_{q}'] = {'r': (r[0], r[1] * j, r[2] * j), 'p': ((x - at[0]) * j, -(y - at[1]), z - at[2])}
            out[f'wings{n}_{q}_outer'] = {'r': (-turn[0], -turn[1] * j, (-b - turn[2]) * j), 'p': ((slide * (1 - fold) - .1) * j, 0, 0)}
    return out


def folded(side=None, only=None):
    out = {}
    for n in REST:
        if only and n not in only: continue
        for q in ('left', 'right'):
            if side and q != side: continue
            out[f'wings{n}_{q}'] = {'r': (0, 0, 0), 'p': (0, 0, 0)}
            out[f'wings{n}_{q}_outer'] = {'r': (0, 0, 0), 'p': (0, 0, 0)}
    return out


def hips(lean, y=0):
    """How far its legs have to go, up and back, to stay under its belly when its body is turned this much from how it sits and raised by y."""
    _, by, bz = on_body((0, -4, 0))
    a = math.radians(lean - SIT)
    return y + 3.6 - (by * math.cos(a) - bz * math.sin(a)), 1 + by * math.sin(a) + bz * math.cos(a)


def flying(nose=0, reach=4, legs='back', y=0, tail=0):
    """Body level, neck out, feet away. nose: how far up it points."""
    r, up, on = {'back': (80, 2.4, .8), 'down': (0, .4, 0), 'forward': (-48, .4, 0)}[legs]
    h, b = hips(SIT - nose)
    out = {'body': {'r': (SIT - nose, 0, 0), 'p': (0, y, 0)}, 'neck': {'r': (-SIT, 0, 0), 'p': (0, 0, -reach * .4)}, 'head': {'r': (0, 0, 0), 'p': (0, -.4 * min(1, reach), -reach * .6)}, 'tail': (-SIT + tail, 0, 0), **TRAILS}
    for q in ('left', 'right'): out[f'leg_{q}'] = {'r': (r, 0, 0), 'p': (0, h + up + y, b + on)}
    return out


def planted(nose, y=0):
    """Its feet where they are when it sits, and its body turned up over them without coming off its legs."""
    h, b = hips(SIT - nose)
    out = {**flying(nose, .6), 'body': {'r': (SIT - nose, 0, 0), 'p': (0, y - h, -b)}, 'neck': {'r': (nose - SIT, 0, 0), 'p': (0, 0, 0)}, 'tail': (nose - SIT, 0, 0)}
    for q in ('left', 'right'): out[f'leg_{q}'] = {'r': (0, 0, 0), 'p': (0, 0, 0)}
    return out


def sitting(y=0, reach=0, nod=0, yaw=0, tilt=0, lean=0, turn=0):
    """On its feet. y: how high its body is. reach: how far its neck is stretched up. lean: forward."""
    out = {'body': {'r': (lean, 0, 0), 'p': (0, y, 0)}, 'neck': {'r': (-lean, 0, 0), 'p': (0, reach * .5, 0)}, 'head': {'r': (nod, yaw, tilt), 'p': (0, reach * .5, 0)}, 'tail': (0, 0, 0), **{k: (0, 0, 0) for k in TRAILS}}
    for q in ('left', 'right'): out[f'leg_{q}'] = {'r': (0, 0, 0), 'p': (0, 0, 0)}
    return out


HEAD = lambda nod=0, yaw=0, tilt=0, reach=0: {'head': {'r': (nod, yaw, tilt), 'p': (0, reach * .5, 0)}, 'neck': {'r': (0, 0, 0), 'p': (0, reach * .5, 0)}}
PUFF = lambda x=1, y=1, z=1: {'torso': {'s': (x, y, z)}}


def keyed(*keys):
    """Keys timed in ticks."""
    return [(t * T, pose) for t, pose in keys]


def held(a, b, pose):
    """The same at both ends of a while, with a key just inside each so that the curve between them lies flat."""
    return [(a, pose), (a + .5, pose), (b - .5, pose), (b, pose)]


def blink(t):
    return [(t, OPEN), (t + 1.5, SHUT), (t + 3, SHUT), (t + 4.5, OPEN)]


def shake(t, n=5, much=11, tail=0):
    """All of it, from its head down."""
    out = []
    for i in range(n):
        k = (1 if i % 2 else -1) * much * (1 - i / n)
        out += [(t + 1.3 * i, {'bird': (0, k, k * .5), 'head': {'r': (0, -k * 1.4, k * 1.2)}, 'tail': (tail, -k * 1.6, 0)})]
    return [*out, (t + 1.3 * n + 1, {'bird': (0, 0, 0), 'head': {'r': (0, 0, 0)}, 'tail': (tail, 0, 0)})]


BEAT, GLIDES = 9, 20  # ticks


def beat(t):
    """How high its wings are at a tick of the loop: two beats, quick going down and slower coming up, and then they lie out and glide."""
    t %= 2 * BEAT + GLIDES
    if t >= 2 * BEAT:
        u = (t - 2 * BEAT) / GLIDES
        return 8 + 3 * math.sin(math.pi * u)
    u = t % BEAT / BEAT
    # Into the first beat from the glide and out of the last one back to it, without a jump.
    v = u / .42 if u < .42 else (u - .42) / .58
    ease = .5 - .5 * math.cos(math.pi * min(1, v))
    top = 8 if t < BEAT else 56
    if u < .42: return top + (-34 - top) * ease
    return -34 + ((56 if t < BEAT else 8) + 34) * ease


def wrapped(ahead, dip, lean=0):
    """The turn of a board that stands on edge with its trailing side down, runs forward (ahead: 0 straight out, 90 straight ahead) and dips to its end."""
    a, d, l = (math.radians(v) for v in (ahead, dip, lean))
    tip = lambda v: (v[0], v[1] * math.cos(d) - v[2] * math.sin(d), v[1] * math.sin(d) + v[2] * math.cos(d))
    x = tip((math.cos(a), 0, -math.sin(a)))
    z = tip((math.sin(l) * math.sin(a), math.cos(l), math.sin(l) * math.cos(a)))
    y = (z[1] * x[2] - z[2] * x[1], z[2] * x[0] - z[0] * x[2], z[0] * x[1] - z[1] * x[0])
    return tuple(math.degrees(v) for v in (math.atan2(y[2], z[2]), -math.asin(x[2]), math.atan2(x[1], x[0])))


def cloaked(dip=26, bend=100, only=None):
    """Its wings shut over its front as a cloak: the inner boards stand on edge along its sides and the outer ones cross before its breast."""
    out = {}
    for n, (at, rot, slide, turn) in REST.items():
        if only and n not in only: continue
        # The other pairs lie outside the first, one shutting higher and one lower.
        (x, y, z), want = ((4.6, -2.4, -1.4), wrapped(66, dip)) if n == 1 else ((5.4, -3.6, .8), wrapped(62, dip - 8, 14)) if n == 2 else ((5.8, .4, .6), wrapped(60, dip - 4, -8))
        for q, j in (('left', 1), ('right', -1)):
            r = [a - c for a, c in zip(want, rot)]
            # One side a little ahead of the other, so that where they cross neither goes through the other.
            out[f'wings{n}_{q}'] = {'r': (r[0], r[1] * j, r[2] * j), 'p': ((x - at[0]) * j, -(y - at[1]), z - at[2] - 1.1 * (j > 0))}
            out[f'wings{n}_{q}_outer'] = {'r': (-turn[0], -turn[1] * j, (bend - 4 * n - turn[2]) * j), 'p': ((slide - .1) * j, 0, 0)}
    return out


def moves(g):
    rest = {**sitting(), **PUFF()}
    n = 2 * BEAT + GLIDES
    fast = lambda t: beat(t) - beat(t - .5)

    # Sitting. It looks about, a dove's quick looks, and once settles its feathers.
    breath = [(t, PUFF(1, 1, 1) if t % 40 == 0 else PUFF(1.035, 1.045, 1.02)) for t in range(0, 161, 20)]
    lift = lambda much: {k: v for k, v in {f'wings{i}_{q}': {'r': (0, 0, -much * j if i != 3 else much * .4 * j), 'p': (0, 0, 0)} for i in REST for q, j in (('left', 1), ('right', -1))}.items()}
    g.move('IDLE', 160 * T, keyed(*breath, (0, HEAD()), (18, HEAD()), (21, HEAD(-3, 38, 0)), *held(22, 44, HEAD(-3, 37, 0)), (47, HEAD(3, 12, 10)), *held(48, 62, HEAD(3, 12, 11)), (65, HEAD(0, -42, 0)), *held(66, 90, HEAD(0, -41, 0)), (94, HEAD()),
        (104, HEAD(6, 0, 0)), (106, lift(0)), (108, lift(9)), (110, lift(-1)), (112, lift(7)), (115, lift(0)), (120, HEAD()), (134, HEAD(-8, 8, -12)), *held(135, 148, HEAD(-8, 8, -12)), (152, HEAD()), (160, {**HEAD(), **lift(0)}), (0, lift(0)),
        *blink(19), *blink(63), *blink(92), *blink(140), (0, OPEN), (160, OPEN), *[(t, streaming(t * T, 4, 6)) for t in range(0, 161, 10)]), loop=True)
    sunk = {**SHUT, 'neck': {'r': (0, 0, 0), 'p': (0, -1.4, .6)}, 'head': {'r': (14, 16, 5), 'p': (0, -1.6, .4)}, 'body': {'r': (4, 0, 0), 'p': (0, -1, 0)}}
    g.move('SLEEP', 90 * T, keyed((0, {**sunk, **PUFF(1.06, 1.02, 1.04)}), (45, {**sunk, **PUFF(1.11, 1.09, 1.07), 'head': {'r': (13, 16, 5), 'p': (0, -1.2, .4)}}), (90, {**sunk, **PUFF(1.06, 1.02, 1.04)})), loop=True)
    # One wing, all the way out and a little back, and the leg under it takes no notice.
    out = spread(4, 96, 6, 2, side='left', apart=.8)
    way = spread(22, 48, 20, 8, fold=.7, side='left', apart=.8)
    g.move('STRETCH', 40 * T, keyed((0, {**rest, **folded('left')}), (4, way), (10, {**out, 'body': {'r': (2, 0, -7), 'p': (0, 0, 0)}, 'head': {'r': (0, 24, 10), 'p': (0, 1, 0)}, 'tail': (0, 12, 0)}),
        *held(12, 26, {**spread(1, 98, 6, 0, side='left', apart=.8), 'body': {'r': (3, 0, -8), 'p': (0, 0, 0)}, 'head': {'r': (0, 28, 12), 'p': (0, 1.2, 0)}, 'tail': (0, 14, 0)}), (31, way), (36, {**folded('left'), **sitting()}), (38, lift(3)), (40, {**rest, **folded()})))
    # Down and up twice, and then it stands tall and looks at you: come on, then.
    g.move('BOB', 40 * T, keyed((0, rest), (4, sitting(-1.1, -1.8, 14, 0, 0, 10)), (8, sitting(.6, 3, -8)), (12, sitting(-1.1, -1.8, 14, 0, 0, 10)), (16, sitting(.6, 4, -10)), *held(18, 32, sitting(.6, 4, -10, 0, 14)), (40, rest), (16, lift(0)), (18, lift(12)), (20, lift(0)), (22, lift(10)), (24, lift(0)), *blink(26)), loop=True)

    # ---- In the air ----
    def stroke(t, much=1.0, legs='back'):
        a, late = beat(t), beat(t - 2)
        return {**flying(legs=legs, y=-.045 * (a - 8) * much), **spread(a * much, 88 - abs(a) * .15, 0, (max(-26, min(26, (beat(t - 2) - a) * .55)), max(-26, min(26, (beat(t - 4) - late) * .55))), late=(late * much, 0)),
                **streaming(t * T, n * T, 9, True)}
    g.move('FLAP', n * T, keyed(*[(t, stroke(t)) for t in range(n + 1)]), loop=True)
    g.move('GLIDE', 60 * T, keyed(*[(t, {**flying(), **spread(9 + 1.5 * math.sin(math.pi * t / 30), 88, 0, -4 + 2 * math.sin(math.pi * t / 30 - .8)), 'bird': (0, 0, 2.5 * math.sin(math.pi * t / 30)), **streaming(t * T, 3, 8, True)}) for t in range(0, 61, 5)]), loop=True)
    heavy = lambda t: 10 + 56 * math.cos(2 * math.pi * t / 10)
    g.move('TAKE_OFF', 30 * T, keyed(*[(t, {**{k: v for k, v in flying(26 - t * .5, min(4, t * .5), 'back' if t > 5 else 'down').items()}, **spread(heavy(t), 88, 6, (max(-30, min(30, (heavy(t - 2) - heavy(t)) * .5)),) * 2, late=(heavy(t - 2), 6))}) for t in range(1, 31)], (0, {**rest, **folded()})), ends=True)
    # A dart: wings drawn back along it, and nothing else out.
    dart = {**flying(0, 4), **spread(3, 15, 0, 0, fold=.35, apart=.7), 'tail': (-SIT - 4, 0, 0)}
    g.move('TUCK', 6 * T, keyed((0, {**flying(), **spread(9, 88, 0, -4)}), (1.5, spread(20, 80, 0, 6)), (5, dart), (6, dart)), ends=True)
    # They snap open past straight, and settle; its body swings up behind them and its feet come forward.
    wide, full = {**spread(10, 97, 30, 14)}, {**spread(16, 82, 34, -6)}
    g.move('FLARE', 8 * T, keyed((0, dart), (1.2, wide), (2, spread(12, 95, 32, 10)), (4, full), (5, {**flying(55, 1, 'forward', 0, 20)}), (1, flying(16, 3, 'back')), (8, {**full, **flying(55, 1, 'forward', 0, 24)})), ends=True)
    down_ = {**sitting(-2, -1, 8), 'body': {'r': (-6, 0, 0), 'p': (0, -2, 0)}, 'neck': {'r': (6, 0, 0), 'p': (0, -.5, 1.6)}, 'head': {'r': (8, 0, 0), 'p': (0, -.5, .9)}, 'tail': (6, 0, 0), **PUFF(1.07, .92, 1.05)}
    # On a fist, close to a face: more upright, its neck drawn back and its head over its feet, so that its beak is out of the way. LAND ends so, wherever it lands.
    h, b = hips(-14)
    tall = {'body': {'r': (-14, 0, 0), 'p': (0, -h, -b)}, 'neck': {'r': (14, 0, 0), 'p': (0, 1.2, 2.2)}, 'tail': (14, 0, 0)}
    fist = lambda nod, yaw=0, tilt=0: {'head': {'r': (nod, yaw, tilt), 'p': (0, .2, 1.3)}}
    g.move('LAND', 27 * T, keyed((0, {**full, **flying(55, 1, 'forward', 0, 24)}), (1.5, {**planted(50, .3), **PUFF(), **spread(26, 82, 30, 6, apart=.85)}), (3, {**planted(38, -.6), **spread(34, 82, 24, 10, apart=.7)}), (5, {**down_, **spread(28, 74, 14, 10, apart=.5)}), (9, {**rest, **tall, **fist(2), **spread(30, 55, 20, 6, fold=.4)}), (13, folded()), (14, lift(4)), (16, lift(0)), (17, {'bird': (0, 0, 0)}), *shake(18, 5, tail=14), (26, {**rest, **tall, **fist(4), **folded()})), ends=True)

    g.move('ON_FIST', 120 * T, keyed((0, {**rest, **tall, **fist(4), **lift(0), **OPEN}), *[(t, PUFF(1, 1, 1) if t % 40 == 0 else PUFF(1.03, 1.04, 1.02)) for t in range(0, 121, 20)],
        (24, fist(4)), (27, fist(0, 0, 14)), *held(28, 50, fist(0, 0, 14)), (54, fist(6, -34)), *held(55, 78, fist(6, -34)), (82, fist(4)), (92, lift(0)), (94, lift(8)), (96, lift(0)), (98, lift(6)), (101, lift(0)), (120, {**rest, **tall, **fist(4), **lift(0), **OPEN}),
        *blink(25), *blink(52), *blink(104), *[(t, streaming(t * T, 3, 6)) for t in range(0, 121, 10)]), loop=True)

    # ---- On the ground ----
    def hop(turn):
        crouch, up = {**sitting(-1, -.8, 6), **PUFF(1.06, .9, 1.04)}, {**sitting(.6, 1, -4), **PUFF(.97, 1.05, 1)}
        return keyed((0, {**rest, 'bird': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (2, crouch), (2.2, {'bird': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (3, {'head': {'r': (0, turn * .8, 0), 'p': (0, 0, 0)}}), (5, {**up, 'head': {'r': (-4, turn * .55, 0), 'p': (0, .5, 0)}, 'bird': {'r': (0, turn * .5, 0), 'p': (0, 4, 0)}, **lift(12)}), (8, {**crouch, 'bird': {'r': (0, turn, 0), 'p': (0, 0, 0)}, **lift(0)}), (10, {**rest, 'bird': {'r': (0, turn, 0), 'p': (0, 0, 0)}, **lift(0)}))
    g.move('HOP', 10 * T, hop(0), loop=True)
    g.move('HOP_LEFT', 10 * T, hop(-45), ends=True)
    g.move('HOP_RIGHT', 10 * T, hop(45), ends=True)
    side = lambda q, a, b: {'leg_left': {'r': (0, 0, 0), 'p': (a, b if a else 0, 0)}, 'leg_right': {'r': (0, 0, 0), 'p': (-a, 0, 0)}}
    g.move('SHUFFLE', 8 * T, keyed((0, {**rest, **side(0, 0, 0)}), (3, {'body': {'r': (0, 0, -5), 'p': (.6, -.5, 0)}, 'leg_left': {'r': (0, 0, 0), 'p': (1.5, 1, 0)}, 'head': {'r': (0, 0, 5), 'p': (0, 0, 0)}}), (5, {'leg_left': {'r': (0, 0, 0), 'p': (1.5, 0, 0)}, 'leg_right': {'r': (0, 0, 0), 'p': (.6, 1, 0)}}), (8, {**rest, **side(0, 0, 0)})), loop=True)

    # Down too soon. It squashes, turns its back in four hops, and looks round once to see whether you're sorry.
    flat_ = {**sitting(-2.6, -1.6, 10), **PUFF(1.18, .8, 1.12)}
    turns = []
    for i in range(4):
        t = 6 + 3 * i
        turns += [(t + 1.4, {'bird': {'r': (0, -45 * i - 24, 0), 'p': (0, 1.8, 0)}}), (t + 3, {'bird': {'r': (0, -45 * (i + 1), 0), 'p': (0, 0, 0)}})]
    g.move('EARLY_MISS', 34 * T, keyed((0, {**rest, **spread(40, 82, 10, 10, apart=.4), 'bird': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (2, {**flat_, **spread(6, 70, 0, 8, apart=.3)}), (4, {**flat_, **spread(12, 50, 0, 0, fold=.5, apart=.3)}), (6, {**sitting(-.6, -1, 4), **PUFF(1.03, .96, 1.02), 'bird': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (8, folded()), *turns,
        (18, sitting(-.6, -1, 8)), (20, sitting(-.6, -1, 8)), (23, {'head': {'r': (-4, -118, 6), 'p': (0, 0, 0)}}), *held(24, 30, {'head': {'r': (-4, -118, 6), 'p': (0, 0, 0)}}), *blink(26), (33, {**sitting(-.6, -1, 8)}), (34, {**sitting(-.6, -1, 8), 'bird': {'r': (0, -180, 0), 'p': (0, 0, 0)}, **folded()})), ends=True)
    # It comes to where a perch was. Nothing under its feet; it hangs, looks, and drops, and makes for where the perch is now. What moves it is another's work.
    hang = {**flying(50, 1, 'down', 0, 20), **spread(24, 88, 24, 4)}
    flurry = [(10 + t, {**spread(14 + 44 * math.cos(math.pi * (t + 3) / 1.5), 86, 10, 0)}) for t in (3, 4.5, 6, 7.5, 9, 10.5, 12)]
    g.move('NO_PERCH', 34 * T, keyed((0, {**hang, 'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), *held(1, 6, {**hang, 'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (8, {'head': {'r': (52, 0, 0), 'p': (0, -.5, -1)}}), (10, {**hang, 'head': {'r': (52, 0, 0), 'p': (0, -.5, -1)}}), (12, {**spread(66, 84, 0, 10), 'head': {'r': (-10, 0, 0), 'p': (0, 1, 0)}}), *flurry, (19, {'head': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (21, {'head': {'r': (0, 60, 0), 'p': (0, 0, 0)}}), (24, {**flying(30, 2, 'down'), **spread(50, 86, 6, 0)}), *[(24 + t, spread(14 + 40 * math.cos(math.pi * t / 2), 86, 6, 0)) for t in (2, 4, 6, 8)], (34, {**hang, **flying(50, 1, 'forward', 0, 20)})), ends=True)

    # ---- In the basket ----
    ducked = {**sitting(-6, -1, 4)}
    del ducked['leg_left'], ducked['leg_right']
    g.move('DUCK', 34 * T, keyed((0, sitting()), (.8, HEAD(12, 0, 0, -1)), (3, ducked), *held(4, 21, ducked), (23, {'head': {'r': (0, 40, 0), 'p': (0, 0, 0)}}), (26, {'head': {'r': (0, -34, 0), 'p': (0, 0, 0)}}), (26, {'body': {'r': (0, 0, 0), 'p': (0, -4, 0)}}), (34, sitting()), *blink(5)))
    half = lambda a: {f'wings{i}_{q}{o}': v for (i, q, o), v in [((i, q, o), part) for i in REST for q in ('left', 'right') for o, part in (('', spread(a, 52, 14, 6, fold=.45)[f'wings{i}_{q}']), ('_outer', spread(a, 52, 14, 6, fold=.45)[f'wings{i}_{q}_outer']))]}
    eager = lambda y, reach, nod: sitting(y, reach, nod, 0, 0, -12)
    g.move('LEAN_OUT', 24 * T, keyed((0, {**eager(.7, 3, -14), **half(26)}), (5, {**eager(1.4, 4, -20), **half(40)}), (8, {**eager(.9, 3.4, -14), **half(22)}), (12, {**eager(1.6, 4, -20), **half(42)}), (16, {**eager(.6, 3, -10), **half(24)}), (24, {**eager(.7, 3, -14), **half(26)})), loop=True)

    # It sits down on it, thinks, wriggles, and gets up to see what it's done.
    low = {**sitting(-2, -1.4, 4), **PUFF(1.14, 1.02, 1.1)}
    g.move('LAY', 50 * T, keyed((0, {**rest, 'bird': (0, 0, 0)}), (7, low), (12, {**low, 'bird': (0, 0, 0)}), (15, {'bird': (0, 6, 3)}), (18, {'bird': (0, -6, -3)}), (21, {'bird': (0, 5, 2)}), (24, {'bird': (0, 0, 0)}), (24, {**low, **SHUT}), (22, OPEN), (29, {**low, **SHUT, **PUFF(1.2, .96, 1.14)}), (31, OPEN), (32, {**sitting(1, 3, -6), **PUFF(.98, 1.04, 1)}), (37, sitting(.8, 0, 54, 0, 0, 14)), *held(38, 44, sitting(.8, 0, 56, 0, 0, 14)), (50, rest)))

    # ---- What it holds up when an egg is turned to that mark ----
    crown = lambda y, turn=0: {c: {'p': (0, y, 0), 'r': (0, turn, 0)} for c in ('halo', 'cap', 'shard', 'crooked')}
    g.move('SHOW_CROWN', 24 * T, keyed((0, {**rest, **crown(0)}), (4, {**sitting(.4, 3, -10), **crown(2.4, 20)}), (8, crown(.4)), (12, crown(2, -20)), (16, {**sitting(.4, 3, -10), **crown(0)}), (24, {**rest, **crown(0)})))
    g.move('SHOW_DOWN', 24 * T, keyed((0, rest), (3, {**PUFF(.95, .95, .97), **HEAD(6)}), (7, {**PUFF(1.27, 1.2, 1.16), **HEAD(-6, 0, 0, .8)}), *held(8, 17, {**PUFF(1.24, 1.17, 1.14), **HEAD(-6, 0, 0, .8)}), (24, rest)))
    g.move('SHOW_WINGS', 30 * T, keyed((0, {**rest, **folded()}), (3, spread(28, 48, 20, 8, fold=.7, apart=.6)), (8, {**spread(20, 92, 10, 6), **HEAD(-6, 0, 0, 2)}), *held(9, 20, {**spread(17, 90, 10, 2), **HEAD(-6, 0, 0, 2)}), (25, spread(26, 50, 20, 6, fold=.6)), (30, {**rest, **folded()})))
    raised = lambda yaw: {'tail': {'r': (26, yaw, 0), 's': (1.12, 1.12, 1.12)}}
    g.move('SHOW_TAIL', 28 * T, keyed((0, {**rest, 'tail': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'bird': (0, 0, 0)}), (5, {**sitting(0, 0, 0, 40, 0, 12), 'bird': (0, 28, 0), **raised(0)}), (8, raised(14)), (11, raised(-14)), (14, raised(12)), (17, raised(-8)), (20, {**sitting(0, 0, 0, 40, 0, 12), 'bird': (0, 28, 0), **raised(0)}), (28, {**rest, 'tail': {'r': (0, 0, 0), 's': (1, 1, 1)}, 'bird': (0, 0, 0)})))
    # ---- The moult: a grown bird sheds one build and comes out in another. Whoever draws it eases the old build out at 54 to 57 and the new one in at 61 to 65, so that
    # the wings shut over the same plain shape whichever it was, and the new one comes with the burst. ----
    half_shut = {f'eyelid_{q}': {'p': (1.4 * j, 1.05, -1.2)} for q, j in (('left', 1), ('right', -1))}
    fluffed = lambda k=1, y=-.8: {**sitting(y, -1.6, 10), **PUFF(1 + .2 * k, 1 + .17 * k, 1 + .1 * k)}
    def ruffle(t, much):
        """One shake, which goes from its head through its body to its tail, with its wings loose."""
        out = []
        for i, k in enumerate((1, -1, .8, -.6, .3, 0)):
            a = much * k
            out += [(t + 1.5 * i, {'head': {'r': (10, -a * 1.7, a * 1.3), 'p': (0, -.8, 0)}}), (t + 1.5 * i + 1, {'bird': (0, a * .7, a * .45)}), (t + 1.5 * i + 2, {'tail': (0, -a * 1.5, 0)}),
                    (t + 1.5 * i + 1, {f'wings{n}_{q}': {'r': (0, 0, -(5 + abs(a) * 1.1) * j * (k != 0)), 'p': (0, 0, 0)} for n in REST for q, j in (('left', 1), ('right', -1))})]
        return out
    shut_in = {**sitting(-1.2, -2.6, 26, 0, 0, 10), **PUFF(1.08, 1, 1), 'head': {'r': (26, 0, 0), 'p': (0, -1.3, 2.3)}, **cloaked()}
    burst = {**sitting(2.2, 4, -16, 0, 0, -16), **PUFF(.94, 1.1, .97), **spread(38, 92, 14, 14, apart=.8)}
    g.move('MOULT', 100 * T, keyed((0, {**rest, **OPEN, **folded(), 'bird': {'r': (0, 0, 0), 'p': (0, 0, 0)}}), (4, OPEN), (7, half_shut), (6, sitting(.3, .6, -3)), (15, fluffed()), (19, fluffed(1.05)), (20, {'tail': (0, 0, 0), 'bird': (0, 0, 0), **folded()}),
        *ruffle(20, 9), *ruffle(32, 13), *ruffle(44, 18), (31, PUFF(1.16, 1.12, 1.08)), (43, PUFF(1.22, 1.2, 1.12)), (53, {**fluffed(.9), 'bird': (0, 0, 0)}), (52, half_shut), (54, SHUT), (53.5, folded()), (55.5, spread(26, 84, -20, -8, apart=.5)),
        # Over it like a cloak, shut and quite still; and then all at once.
        (58, {**shut_in, 'tail': (0, 0, 0)}), (61.5, {**shut_in, **SHUT, 'body': {'r': (12, 0, 0), 'p': (0, -1.6, 0)}, 'neck': {'r': (-12, 0, 0), 'p': (0, -1.4, .4)}}), (62.5, SHUT), (65.5, {**burst, **OPEN}), (68, {**sitting(1.6, 3.4, -12, 0, 0, -12), **PUFF(1.05, .97, 1.02), **spread(24, 94, 8, 0, apart=.9)}), (71, spread(30, 90, 10, 6, apart=.8)),
        (75, {**sitting(-.8, .4, 4), **PUFF(1.07, .95, 1.03), **spread(26, 52, 18, 6, fold=.5, apart=.6)}), (79, {**sitting(.3, .8, -3), **PUFF(.98, 1.02, 1), **folded()}), (83, {**rest, **lift(5)}), (86, lift(0)), (100, {**rest, **folded(), **OPEN, 'bird': (0, 0, 0)}), *blink(88)))

    # On its owner's shoulder, by the ear: upright, so that its tail goes down behind, its neck drawn in, and riding each step. It sits on the left one; its head comes round to the right.
    h, b = hips(-20)
    ride = {'body': {'r': (-20, 0, 0), 'p': (0, -h, -b)}, 'neck': {'r': (20, 0, 0), 'p': (0, 1.2, 1.2)}, 'tail': (-14, 0, 0)}
    near = lambda nod=2, yaw=0, tilt=0, roll=0: {'head': {'r': (nod, yaw, tilt), 'p': (0, 0, .9)}, 'body': {'r': (-20, 0, roll), 'p': (0, -h, -b)}}
    g.move('ON_SHOULDER', 160 * T, keyed((0, {**rest, **ride, **near(), **lift(0), **OPEN}), *[(t, PUFF(1, 1, 1) if t % 40 == 0 else PUFF(1.03, 1.04, 1.02)) for t in range(0, 161, 20)],
        (16, near()), (20, near(4, 34, -10, 2)), *held(21, 52, near(4, 34, -12, 3)), (56, near(0, -30, 0)), *held(57, 74, near(0, -30, 0)), (78, near()),
        # It shifts its feet, puts out a wing to keep its balance, and settles.
        (96, near()), (99, near(6, 0, 8, -6)), (99, lift(16)), (102, near(0, 0, -5, 4)), (102, lift(5)), (105, near()), (105, lift(9)), (109, lift(0)), (118, near()), (122, near(10, 46, -16, 4)), *held(123, 138, near(10, 46, -18, 5)), (143, near()), (160, {**rest, **ride, **near(), **lift(0), **OPEN}),
        *blink(30), *blink(76), *blink(128), *[(t, streaming(t * T, 4, 5)) for t in range(0, 161, 10)]), loop=True)
    g.move('BLINK', 5 * T, keyed(*blink(0), (5, OPEN)))


MADE = [make()]
