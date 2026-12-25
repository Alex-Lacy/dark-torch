"""Puts hands and feet where they're wanted. A pose says how the back bends and where each hand and foot goes, and the elbows and knees follow.

Everything is in model units: (left, up from the ground, forward)."""
import math


def turn(rx, ry, rz):
    x, y, z = map(math.radians, (rx, ry, rz))
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return ((cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx), (sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx), (-sy, cy * sx, cy * cx))


mul = lambda a, b: tuple(tuple(sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)) for i in range(3))
on = lambda m, v: tuple(sum(m[i][j] * v[j] for j in range(3)) for i in range(3))
back = lambda m, v: tuple(sum(m[j][i] * v[j] for j in range(3)) for i in range(3))
flip = lambda m: tuple(zip(*m))
plus = lambda *v: tuple(map(sum, zip(*v)))
less = lambda a, b: tuple(x - y for x, y in zip(a, b))
size = lambda v: math.sqrt(sum(x * x for x in v))
unit = lambda v: tuple(x / max(1e-6, size(v)) for x in v)


def angles(m):
    """The three turns a matrix is made of, in degrees."""
    return math.degrees(math.atan2(m[2][1], m[2][2])), math.degrees(math.asin(max(-1, min(1, -m[2][0])))), math.degrees(math.atan2(m[1][0], m[0][0]))


def pointed(d):
    """The turn that points something that hangs straight down along d, forward being the easy way."""
    d = unit(d)
    x = math.acos(max(-1, min(1, d[1])))
    return -math.degrees(x), math.degrees(math.atan2(-d[0], -d[2])) if math.sin(x) > .02 else 0, 0


def bend(goal, upper, lower, pole):
    """Two bones from here to goal, bent towards pole: how the first is turned, and the second on it."""
    far = max(abs(upper - lower) + .5, min(size(goal), upper + lower - .2))
    way = unit(goal)
    along = (upper ** 2 - lower ** 2 + far ** 2) / (2 * far)
    off = unit(less(pole, tuple(sum(a * b for a, b in zip(pole, way)) * w for w in way)))
    joint = plus(tuple(w * along for w in way), tuple(w * math.sqrt(max(0, upper ** 2 - along ** 2)) for w in off))
    first = pointed(joint)
    m = turn(*first)
    # The second is a hinge: the first is turned about itself until it only has to fold.
    d = back(m, unit(less(tuple(w * far for w in way), joint)))
    second = pointed(d)
    return first, second


class Limbs:
    """limbs: {name: (upper part, lower part, end part or None, upper length, lower length, where the joint points, whether its end stays level)}."""

    def __init__(self, sculpt, limbs, rest):
        self.s, self.limbs, self.rest = sculpt, limbs, rest

    def frame(self, part, out):
        """Where a part is and how it's turned, once those above it have moved."""
        if part is None:
            return (0, 0, 0), turn(0, 0, 0)
        p = self.s.parts[part]
        o, m = self.frame(p['parent'], out)
        v = out.get(part, (0, 0, 0))
        r, by = (v.get('r', (0, 0, 0)), v.get('p', (0, 0, 0))) if isinstance(v, dict) else (v, (0, 0, 0))
        o = plus(o, on(m, (p['at'][0] + by[0], p['at'][1] - by[1], p['at'][2] + by[2])))
        return o, mul(m, turn(*(a + b for a, b in zip(p['rot'], r))))

    def pose(self, **how):
        """Parts by their names, and limbs by theirs: where the end goes, or {'to':, 'turn': the end's own turn in the world, 'pole':}."""
        how = {**self.rest, **how}
        out = {k: v for k, v in how.items() if k in self.s.parts}
        assert all(k in self.s.parts or k in self.limbs for k in how), [k for k in how if k not in self.s.parts and k not in self.limbs]
        for name, (upper, lower, end, a, b, pole, level) in self.limbs.items():
            v = how[name]
            v = v if isinstance(v, dict) else {'to': v}
            at = self.s.parts[upper]
            o, m = self.frame(at['parent'], out)
            to = (v['to'][0], 24 - v['to'][1], -v['to'][2])
            goal = less(back(m, less(to, o)), at['at'])
            p = v.get('pole', pole)
            # The joint points the way it's told in the world, not in the body.
            out[upper], out[lower] = bend(goal, a, b, back(m, (p[0], -p[1], -p[2])))
            if end and (level or 'turn' in v):
                _, have = self.frame(lower, out)
                out[end] = angles(mul(flip(have), turn(*v.get('turn', (0, 0, 0)))))
        return out


def smooth(keys):
    """No part goes the long way round between one key and the next."""
    was = {}
    for _, p in keys:
        for part, v in p.items():
            if isinstance(v, dict) and 'r' not in v:
                continue
            r = list(v['r'] if isinstance(v, dict) else v)
            if part in was:
                a = [x + 360 * round((y - x) / 360) for x, y in zip(r, was[part])]
                # The same turn, made the other way.
                b = [x + 360 * round((y - x) / 360) for x, y in zip((r[0] + 180, 180 - r[1], r[2] + 180), was[part])]
                r = min(a, b, key=lambda c: sum(abs(x - y) for x, y in zip(c, was[part])))
            was[part] = r
            if isinstance(v, dict):
                v['r'] = tuple(r)
            else:
                p[part] = tuple(r)
    return keys
