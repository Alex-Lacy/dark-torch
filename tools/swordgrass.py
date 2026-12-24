"""
The models of swordgrass: swords and snapped blades of a person's size, a few to a block, from shards round your ankles to swords
taller than you. abyss_assets.py calls this. Each blade is flat steel with a true edge: four thin sheets that meet in a line down
either side. A model's boxes can each be turned any way about any point, which is what lets them lean and still be one block.
"""
import math, random

STEP = 0.5  # one pixel of the 32-pixel sheet, in a model's units


def mul(a, b): return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def about(axis, deg):
    c, s = math.cos(math.radians(deg)), math.sin(math.radians(deg))
    return {'x': [[1, 0, 0], [0, c, -s], [0, s, c]], 'y': [[c, 0, s], [0, 1, 0], [-s, 0, c]], 'z': [[c, -s, 0], [s, c, 0], [0, 0, 1]]}[axis]


def apply(m, p): return [sum(m[i][k] * p[k] for k in range(3)) for i in range(3)]


def angles(m):
    """The turns about x, then y, then z that make this one."""
    y = math.asin(max(-1, min(1, -m[2][0])))
    return [round(math.degrees(a), 3) for a in (math.atan2(m[2][1], m[2][2]), y, math.atan2(m[1][0], m[0][0]))]


class Sword:
    """Built standing on its point at the origin, then turned, leant and set down at foot."""
    def __init__(self, foot, spin, lean, to, skin):
        self.out, self.foot, self.skin = [], foot, skin
        self.m = mul(about('y', to), mul(about('x', lean), about('y', spin - to)))

    def add(self, lo, hi, pivot, turn, faces):
        at = [f + p for f, p in zip(self.foot, apply(self.m, pivot))]
        x, y, z = angles(mul(self.m, turn))
        lo, hi = ([round(a + b - c, 3) for a, b, c in zip(q, at, pivot)] for q in (lo, hi))
        assert min(lo) >= -16 and max(hi) <= 32, (lo, hi)
        self.out.append({'from': lo, 'to': hi, 'rotation': {'origin': [round(v, 3) for v in at], 'x': x, 'y': y, 'z': z}, 'shade': True, 'faces': faces})

    def length(self, y0, y1, left, right, thick):
        """A length of blade: how far it reaches to each side, and how thick it is down the middle."""
        for w, way in ((left, -1), (right, 1)):
            if w < 0.12: continue
            long, slope = math.hypot(w, thick), math.degrees(math.atan2(thick, w))
            wide, tall = min(4, max(2, round(w))) * STEP, min(16, (y1 - y0) * 2 * STEP)
            for front in (1, -1):
                # u runs from the edge at 0 to the ridge
                u = [0, wide] if way * front < 0 else [wide, 0]
                top = 0.5 * random.randrange(0, max(1, int(32 - 2 * tall)))
                self.add([0 if way > 0 else -long, y0, front * thick], [long if way > 0 else 0, y1, front * thick], [0, y0, front * thick], about('y', slope * way * front),
                         {'south' if front > 0 else 'north': {'uv': [self.skin * 2 + u[0], top, self.skin * 2 + u[1], top + tall], 'texture': '#all'}})

    def box(self, lo, hi, of, skip=()):
        u, v = 8, 0 if of == 'brass' else 8
        size = {'x': hi[0] - lo[0], 'y': hi[1] - lo[1], 'z': hi[2] - lo[2]}
        across = {'north': 'xy', 'south': 'xy', 'east': 'zy', 'west': 'zy', 'up': 'xz', 'down': 'xz'}
        self.add(lo, hi, [0, lo[1], 0], about('y', 0), {f: {'uv': [u, v, u + min(8, max(0.5, size[a] * 0.5)), v + min(8, max(0.5, size[b] * 0.5))], 'texture': '#all'} for f, (a, b) in across.items() if f not in skip})

    def tip(self, y0, y1, w, thick, steps=3, slant=0):
        """Narrows to a point, which can lie to one side as it does on a snapped blade."""
        for k in range(steps):
            a, b = k / steps, (k + 1) / steps
            self.length(y0 + (y1 - y0) * a, y0 + (y1 - y0) * b, w * (1 - (a + b) / 2 * (1 - slant * 0.4)) if slant < 0 else w * (1 - b * 0.96), w * (1 - b * 0.96) if slant <= 0 else w * min(1, 1.5 - b * 1.4), thick * (1 - b * 0.8))

    def hilt(self, y, span, grip, w=0.55):
        self.box([-span, y, -0.8], [span, y + 1.2, 0.8], 'brass', ('down',))
        self.box([-w, y + 1.2, -w], [w, y + 1.2 + grip, w], 'leather', ('up', 'down'))
        self.box([-w - 0.5, y + 1.2 + grip, -w - 0.4], [w + 0.5, y + 2.6 + grip, w + 0.4], 'brass', ('down',))


def whole(s, tall, w, kind):
    """A sword stuck in by its point, showing this much from the ground to its pommel."""
    grip = 2.4 + tall * 0.11
    y, thick = tall - grip - 2.6, 0.3 + w * 0.16
    if kind == 'curved':
        for k in range(3): s.length(-3 + (y + 3) * k / 3, -3 + (y + 3) * (k + 1) / 3, w * 0.7, w * (1.6 - 0.3 * k), thick)
    else: s.length(-3, y, w, w, thick)
    s.hilt(y, w + 1.4 + tall * 0.06, grip)


def broken(s, tall, w, kind):
    """What's left of one, with its break in the air."""
    thick = 0.3 + w * 0.16
    if kind == 'spike':
        s.length(-3, tall * 0.4, w, w, thick)
        s.tip(tall * 0.4, tall, w, thick, 4)
    elif kind == 'snapped':
        s.length(-3, tall * 0.55, w, w, thick)
        s.tip(tall * 0.55, tall, w, thick, 3, 1)
    else:  # barbed
        s.length(-3, tall * 0.2, w, w, thick)
        for k in range(3):
            a, n = tall * (0.2 + 0.267 * k), 1 - k * 0.3
            s.length(a, a + tall * 0.133, w * 1.35 * n, w * 0.7 * n, thick * n)
            s.length(a + tall * 0.133, a + tall * 0.267, w * 0.7 * n, w * (1.35 if k < 2 else 0.6) * n, thick * n)


def swordgrass(model, state, tex):
    random.seed(11)
    variants = {}
    for size, (count, many, low, high) in enumerate(((9, (1, 3), 6, 11), (12, (1, 2), 12, 19), (12, (1, 2), 20, 26), (10, (1, 1), 26, 31)), 1):
        names = []
        for n in range(count):
            out, k = [], random.randint(*many)
            for i in range(k):
                a, far = (i + random.random() * 0.6) / k * 2 * math.pi, 0 if k == 1 else random.uniform(2.5, 4.5)
                tall = random.uniform(low, high) * (1 if i == 0 else 0.75)
                lean = min(28, abs(random.gauss(0, 13))) if size > 2 else min(38, abs(random.gauss(0, 18)))
                s = Sword([8 + math.cos(a) * far, 0, 8 + math.sin(a) * far], random.uniform(0, 360), lean, random.uniform(0, 360), random.choice((0, 0, 0, 1, 2)))
                w = random.uniform(0.9, 1.5) + tall * 0.03
                if random.random() < (0, 0.4, 0.72, 0.85)[size - 1] and tall > 7: whole(s, tall, w, random.choice(('straight', 'straight', 'curved')))
                else: broken(s, tall, w, random.choice(('spike', 'spike', 'snapped', 'snapped', 'barbed')))
                out += s.out
            names.append(model(f'swordgrass/{size}_{n}', {'ambientocclusion': False, 'textures': {'particle': tex + 'blade', 'all': tex + 'swordgrass'}, 'elements': out}))
        variants[f'size={size}'] = [{'model': m} | ({'y': y} if y else {}) for m in names for y in (0, 90, 180, 270)]
    state('swordgrass', {'variants': variants})
