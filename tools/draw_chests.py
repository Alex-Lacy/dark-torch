"""
Draws the Abyss's chests, one for the wood of each floor: single, and the two halves of a pair.
Run from the repository: python3 tools/draw_chests.py

Everything is painted by where it is on the chest, in blocks' sixteenths, and not by where it is on the sheet, so that boards run round corners and
whatever is drawn across a pair meets in the middle. The boards are the floor's own planks. Fittings are drawn by hand, floor by floor.
"""
import math
from pathlib import Path
from PIL import Image

RES = Path('src/main/resources/assets/darktorch/textures')
BLOCK, OUT = RES / 'block/abyss', RES / 'entity/chest'


def ramp(*hexes): return [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) for h in hexes]
def mix(a, b, t): return tuple(round(p + (q - p) * t) for p, q in zip(a, b))
def dark(c, t): return mix(c, (18, 16, 22), t)
def light(c, t): return mix(c, (255, 252, 240), t)


def boards(name, upright=False):
    im = Image.open(BLOCK / f'{name}.png').convert('RGB')
    return lambda u, v: im.getpixel((v % 16, u % 16) if upright else (u % 16, v % 16))


def chance(*k):
    """The same number from 0 to 1 every time for the same place."""
    x = math.sin(sum(a * b for a, b in zip(k, (12.9898, 78.233, 37.719)))) * 43758.5453
    return x - math.floor(x)


def crack(*points):
    """The places a crack goes through, from point to point, each with how far along it is."""
    out = {}
    for (a, b), (c, d) in zip(points, points[1:]):
        n = max(abs(c - a), abs(d - b))
        for k in range(n + 1): out[(round(a + (c - a) * k / n), round(b + (d - b) * k / n))] = len(out)
    return out


class Chest:
    """What a floor's chest is made of. Its painters are given a place on the chest and what has been painted there so far."""
    def __init__(self, name, wood, edge, metal, upright=False, inside=.72):
        self.name, self.wood, self.edge, self.metal, self.inside = name, boards(wood, upright), ramp(*edge), ramp(*metal), inside

    def extra(self, f, u, v, c, w):
        return c

    def lock(self, u, v):
        """Two wide, four high and one deep: u from the left, v from the top."""
        m = self.metal
        return m[0] if v == 3 else m[3] if v == 0 else m[2] if u == 0 else m[1]


def face(ch, f, u, v, w, h):
    """A side ('front', 'back', 'left', 'right'), 14 high of which the lid is the top 5, or the lid's 'top', or the 'foot'. u from its left, v from its top."""
    e = ch.edge
    c = ch.wood(u + (3 if f in ('back', 'left') else 0), v + (1 if f == 'top' else 4))
    side = u in (0, w - 1)
    if f in ('top', 'foot'):
        if side or v in (0, h - 1):
            c = e[2 if v == 0 or u == 0 else 1]
            if side and v in (0, h - 1): c = e[0]
        elif u == 1 or v == 1: c = dark(c, .16)
        if f == 'foot': c = dark(c, .3)
    else:
        lid = v < 5
        if side: c = e[1 if v % 5 else 0]
        elif v == 0: c = e[3]
        elif v == 4: c = e[0]
        elif v == 5: c = e[2]
        elif v == 13: c = e[0]
        elif v == 12: c = dark(c, .22)
        elif u in (1, w - 2): c = dark(c, .16)
        elif v == 6: c = dark(c, .3 if lid else .2)
    c = ch.extra(f, u, v, c, w)
    # The shadow under the lock.
    if f == 'front' and abs(u - (w - 1) / 2) < 1.6 and 3 <= v <= 7: c = dark(c, .35)
    return c


def sheet(ch, kind):
    im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    W = 14 if kind == 'single' else 30
    bw = 14 if kind == 'single' else 15
    # Every face is laid on the sheet turned half round. x runs from the left as seen from in front, and the left half of a pair, as the game calls it, is the one at its far end.
    x0 = 15 if kind == 'left' else 0
    put = lambda x, y, c: im.putpixel((x, y), tuple(c) + (255,))
    for part, tv, h, top in (('lid', 0, 5, 0), ('body', 19, 9, 5)):
        hh = 5 if part == 'lid' else 10
        for a in range(bw):
            x = x0 + a
            for z in range(14):
                if part == 'lid':
                    put(14 + bw + a, tv + z, face(ch, 'top', x, 13 - z, W, 14))
                    rim = x in (0, W - 1) or z in (0, 13)
                    put(14 + a, tv + z, ch.edge[1] if rim else dark(ch.wood(x, z), ch.inside))
                else:
                    put(14 + a, tv + z, face(ch, 'foot', x, 13 - z, W, 14))
                    if x in (0, W - 1) or z in (0, 13): put(14 + bw + a, tv + z, ch.edge[2])
            for y in range(hh):
                v = (4 - y) if part == 'lid' else min(13, 14 - y)
                v = max(v, top)
                put(14 + a, tv + 14 + y, face(ch, 'back', W - 1 - x, v, W, 14))
                put(28 + bw + a, tv + 14 + y, face(ch, 'front', x0 + bw - 1 - a, v, W, 14))
        for z in range(14):
            for y in range(hh):
                v = max((4 - y) if part == 'lid' else min(13, 14 - y), top)
                # The outer ends only: a pair has none where its halves meet.
                if kind != 'left': put(z, tv + 14 + y, face(ch, 'left', 13 - z, v, 14, 14))
                if kind != 'right': put(14 + bw + z, tv + 14 + y, face(ch, 'right', 13 - z, v, 14, 14))
    lw = 2 if kind == 'single' else 1
    for a in range(lw):
        u = {'single': 1 - a, 'left': 1, 'right': 0}[kind]
        put(1 + a, 0, ch.metal[0]); put(1 + lw + a, 0, ch.metal[3])
        for y in range(4):
            put(1 + a, 1 + y, ch.metal[0])
            put(2 + lw + a, 1 + y, ch.lock(u, 3 - y))
    for y in range(4):
        put(0, 1 + y, ch.metal[1]); put(1 + lw, 1 + y, ch.metal[1])
    return im


# ---- Floor by floor ----

class Crownwood(Chest):
    """Keter. Mended with gold where it split, and a row of its own thorns along the seam."""
    LID = crack((3, 13), (3, 10), (5, 8), (4, 6), (7, 4), (9, 5), (11, 2))
    FRONT = crack((3, 0), (3, 2), (5, 4), (4, 6), (6, 8), (5, 10), (7, 12))

    def extra(self, f, u, v, c, w):
        at = (u, v) if w == 14 else (u - 4, v)
        way = self.LID if f == 'top' else self.FRONT if f == 'front' else {}
        if at in way: return self.metal[(2, 3, 2, 1)[way[at] % 4]]
        if at in ((6, 7), (8, 3)) and f == 'top' or at in ((7, 8), (8, 9)) and f == 'front': return self.metal[1]
        if f != 'foot' and v == 3 and u % 3 == 1 and 0 < u < w - 1: return self.edge[3]
        if f != 'foot' and v == 2 and u % 6 == 1 and 0 < u < w - 1: return light(self.edge[3], .3)
        return c


class Starwood(Chest):
    """Chokmah. A constellation in pins, joined by scratched lines."""
    STARS = ((2, 3), (5, 6), (8, 4), (11, 9), (7, 11))

    def extra(self, f, u, v, c, w):
        if f == 'top':
            for ox in range(0, w, 15):
                P = self.STARS
                for (x, y) in P:
                    if (u - ox, v) == (x, y): return (255, 255, 255)
                    if abs(u - ox - x) + abs(v - y) == 1 and (x, y) in (P[1], P[3]): return self.metal[2]
                for (a, b), (g, h) in zip(P, P[1:]):
                    n = max(abs(g - a), abs(h - b))
                    if any((u - ox, v) == (round(a + (g - a) * t / n), round(b + (h - b) * t / n)) for t in range(1, n)): return dark(c, .3)
        elif f != 'foot' and 6 < v < 12 and (u * 5 + v * 3) % 23 == 0 and 1 < u < w - 2: return self.metal[3]
        return c

    def lock(self, u, v):
        return (255, 255, 255) if v == 1 else self.metal[0] if v == 3 else self.metal[2 - u]


class Ebonwood(Chest):
    """Binah. Nailed down, with the shape of a coffin let into its lid in tarnished silver."""
    def extra(self, f, u, v, c, w):
        mid = (w - 1) / 2
        if f == 'top':
            # The outline of what it looks like.
            x, half = abs(u - mid), (2.2 + v * .45 if v < 5 else 4.6 - (v - 5) * .28)
            if 2 <= v <= 11 and (half - 1 < x <= half or v in (2, 11) and x <= half): return self.metal[2 if u < mid else 1]
            if v in (1, 12) and u % 4 == 2: return self.metal[3]
        elif f != 'foot':
            if v == 2 and u % 4 == 2: return self.metal[2]
            if v == 7 and u % 4 == 2: return self.metal[2]
            if v == 8 and u % 4 == 2: return dark(c, .5)
        return c

    def lock(self, u, v):
        return (8, 8, 11) if v == 2 else super().lock(u, v)


class Plain(Chest):
    """Da'at. What anybody remembers of a chest, and less of it toward the bottom: the boards fade out into one flat grey."""
    def extra(self, f, u, v, c, w):
        g = sum(c) // 3
        c = mix(c, (g, g, g + 3), .85)
        return mix(c, (126, 125, 130), .25 + (.7 * min(1, max(0, (v - 5) / 7)) if f != 'top' else .45 * (((u * 7 + v * 3) % 11) < 4)))

    def lock(self, u, v): return self.metal[2]


class Mercywood(Chest):
    """Chesed. It has stood in the rain: a tide mark, moss under it, and drops hanging along the lid."""
    def extra(self, f, u, v, c, w):
        if f == 'top':
            return ramp('9fc3a4')[0] if chance(u, v) < .05 and 0 < u < w - 1 else light(c, .12) if (u + v) % 7 == 0 else c
        if f == 'foot': return c
        line = 9 + round(.8 * math.sin(u * .8 + ord(f[0])))
        if v == line: return light(c, .35)
        if v > line:
            if chance(u, v, ord(f[0])) < .1 + .1 * (v - line): return ramp('6f9a80', '86b094')[v % 2]
            return dark(c, .26)
        if v == 5 and chance(u, 3) < .25: return (236, 248, 255)
        return c


class Emberwood(Chest):
    """Gevurah. Strapped with black iron, and still burning in its cracks."""
    LID = crack((5, 2), (6, 5), (8, 6), (7, 9), (9, 11))
    def extra(self, f, u, v, c, w):
        E = ramp('7a2a10', 'c9531a', 'ff9a3c', 'ffe08a')
        for ox in range(0, w, 16):
            if u - ox in (3, 10):
                m = self.metal
                if f in ('top',) and v % 5 == 2 or f != 'top' and v in (2, 8, 11): return m[3]
                return m[1]
            if u - ox in (4, 11) and f != 'foot': return dark(c, .45)
        if f == 'top' and (u - (0 if w == 14 else 7), v) in self.LID: return E[1 + self.LID[(u - (0 if w == 14 else 7), v)] % 3]
        if f in ('front', 'back', 'left', 'right') and u == int(7 + 1.4 * math.sin(v * 1.3 + ord(f[0]))) and 7 < v < 13: return E[min(3, v - 9 if v > 9 else 0)]
        return c

    def lock(self, u, v): return ramp('c9531a')[0] if v == 2 and u == 0 else super().lock(u, v)


class Heartwood(Chest):
    """Tiferet. A sun let into the lid, and its rays."""
    def extra(self, f, u, v, c, w):
        if f == 'top':
            x, y = u - (w - 1) / 2, v - 6.5
            r, a = math.hypot(x, y), math.atan2(y, x)
            if r < 1.5: return self.metal[3]
            if r < 2.6: return self.metal[2]
            if r < 3.3: return self.metal[0]
            if r < 5.7 and abs(((a / (math.pi / 4) + .5) % 1) - .5) < .17: return self.metal[2]
        elif f != 'foot':
            if v in (2, 9) and u % 13 in (2, 11) and 0 < u < w - 1: return self.metal[2]
            if v == 10 and 1 < u < w - 2 and u % 2: return self.metal[1]
        return c


class Laurelwood(Chest):
    """Netzach. A briar has it, and has put out one rose."""
    def extra(self, f, u, v, c, w):
        V, R = ramp('2f4a30', '47683f', '6b8c50'), ramp('7d1f33', 'b03a4c', 'd96a70')
        if f == 'top':
            x, y = u - 4, v - 8
            if abs(x) + abs(y) < 3 and (abs(x) < 2 and abs(y) < 2): return R[2 if (x, y) in ((0, 0), (-1, -1)) else 1 if (x + y) % 2 else 0]
            if v == int(8 + 3.2 * math.sin(u * .55 + 1.4)): return V[1]
            if v == int(8 + 3.2 * math.sin(u * .55 + 1.4)) - 1 and u % 4 == 1: return V[2]
        elif f != 'foot':
            y = 8.5 + 2.6 * math.sin(u * .5 + ord(f[0]))
            if v == int(y): return V[1 if u % 3 else 0]
            if v == int(y) - 1 and u % 5 == 1 and v > 5: return V[2]
            if f == 'front' and u in (w - 4, w - 3) and v in (int(y) + 1, int(y) + 2) and v < 13: return R[1 if u == w - 4 else 0]
        return c


class Hallwood(Chest):
    """Hod. Somebody has written on it, and somebody else has crossed it out."""
    LETTERS = ('###', '#.#', '..#'), ('#..', '##.', '#.#'), ('.##', '..#', '###'), ('#.#', '.#.', '#.#'), ('##.', '.#.', '.##')

    def extra(self, f, u, v, c, w):
        gold = self.metal
        if f in ('front', 'back', 'top', 'left', 'right'):
            v0 = 8 if f != 'top' else 3
            for row in range(1 if f != 'top' else 2):
                y, x = v - v0 - row * 5, u - 1
                if 0 <= y < 3 and 0 <= x < w - 3 and x % 4 != 3:
                    if self.LETTERS[(x // 4 * 2 + row * 3 + ord(f[0])) % 5][y][x % 4] == '#': return gold[2] if (x // 4 + row * 2) % 5 == 1 else mix(c, gold[0], .5) if (x // 4 + row) % 3 else dark(c, .45)
            if f == 'top' and 2 < u < w - 3 and v == 9: return dark(c, .6)
        return c


class Tidewood(Chest):
    """Yesod. It was under water a long time: barnacles at its foot, and a line of salt."""
    B = ramp('2b3047', '8e97b3', 'f2f5fb')

    def extra(self, f, u, v, c, w):
        if f == 'foot': return c
        spots = ((2, 10), (4, 12), (9, 11), (11, 9), (6, 8)) if f != 'top' else ((3, 10), (10, 3), (11, 11))
        for ox in range(0, w, 15):
            for i, (x, y) in enumerate(spots):
                x = (x + (ord(f[0]) % 3 if f != 'top' else 0)) + ox
                if x > w - 3: continue
                if (u, v) == (x, y): return self.B[0]
                if (u, v) in ((x - 1, y), (x, y - 1)): return self.B[2]
                if (u, v) in ((x + 1, y), (x, y + 1)): return self.B[1]
        if f != 'top' and v == 7 and u % 3: return light(c, .45)
        return c

    def lock(self, u, v):
        # A crescent.
        return self.metal[3] if u == 0 or v in (0, 3) else dark(self.metal[0], .5)


class Olive(Chest):
    """Malkuth. A farm chest: two iron straps, a scorched corner, nothing else."""
    def extra(self, f, u, v, c, w):
        m = self.metal
        for x in ((3, 10) if w == 14 else (4, 11, 18, 25)):
            if u == x: return m[3] if (v % 5 == 2) else m[2]
            if u == x + 1 and f != 'foot' and 0 < v < 13: return dark(c, .3)
        if f in ('front', 'right') and v > 8:
            d = (u if f == 'right' else w - 1 - u) + (13 - v) * .9
            if d < 5: return dark(c, .62 - d * .1)
        return c


GOLDS = ('7a5420', 'b0822c', 'dba53f', 'f6d67c')
CHESTS = [
    Crownwood('crownwood_chest', 'crownwood_planks', ('8a816c', 'a79d87', 'c2b9a4', 'efe9da'), GOLDS),
    Starwood('starwood_chest', 'starwood_planks', ('3d4449', '555d62', '6e777b', '8f989b'), ('4d6488', '7f9cc6', 'b3cdee', 'e4f0ff')),
    Ebonwood('ebonwood_chest', 'ebonwood_planks', ('0e0e13', '18181f', '24242d', '383843'), ('4b5056', '757b80', 'a3a8aa', 'cdd0cf')),
    Plain('plain_chest', 'olive_planks', ('5c5b60', '6b6a6f', '7a797e', '8f8e93'), ('77767b', '828186', '8c8b90', '98979c')),
    Mercywood('mercywood_chest', 'mercywood_planks', ('4f6a78', '66838f', '85a2ad', 'c6dce3'), ('6a7f8a', '96acb6', 'c3d5dc', 'f1f8fa')),
    Emberwood('emberwood_chest', 'emberwood_planks', ('1b1012', '2c181a', '43211f', '6b2f27'), ('17171b', '2a2a30', '3e3e46', '63636c')),
    Heartwood('heartwood_chest', 'heartwood_planks', ('5b3510', '7b4b18', 'a06a26', 'd9a652'), ('9a6414', 'd1952a', 'f3c450', 'fff0b0')),
    Laurelwood('laurelwood_chest', 'laurelwood_planks', ('3c4a3a', '515f4c', '6b7963', '9aa78c'), ('3e6a5a', '5d9079', '86b89a', 'bfe0c4')),
    Hallwood('hallwood_chest', 'hallwood_planks', ('1d0f0a', '2c1810', '43261a', '6d4630'), ('6d4c1a', '9b7029', 'c99a43', 'ecca78')),
    Tidewood('tidewood_chest', 'tidewood', ('4d526d', '636985', '7d839f', 'b6bcd2'), ('7d84a0', 'a9b0c9', 'd2d8e8', 'fafbff'), upright=False),
    Olive('olive_chest', 'olive_planks', ('3e2f18', '553f21', '705630', 'a98a58'), ('2f3136', '43464c', '5a5e65', '7c818a')),
]

if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    for ch in CHESTS:
        for kind in ('single', 'left', 'right'):
            sheet(ch, kind).save(OUT / (ch.name + ('' if kind == 'single' else '_' + kind) + '.png'))

    # What else a chest needs, and nothing of anybody else's.
    import json
    DATA, A = Path('src/main/resources/data'), Path('src/main/resources/assets')

    def write(path, data):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(data, indent=1) + '\n')

    ids = ['darktorch:' + ch.name for ch in CHESTS]
    planks = {'plain_chest': 'minecraft:block/pale_oak_planks', 'tidewood_chest': 'darktorch:block/abyss/tidewood'}
    for ch in CHESTS:
        n = ch.name
        particle = {'particle': planks.get(n, f"darktorch:block/abyss/{n.replace('_chest', '_planks')}")}
        write(A / f'darktorch/blockstates/{n}.json', {'variants': {'': {'model': f'darktorch:block/abyss/{n}'}}})
        write(A / f'darktorch/models/block/abyss/{n}.json', {'textures': particle})
        write(A / f'darktorch/items/{n}.json', {'model': {'type': 'minecraft:special', 'base': 'minecraft:item/chest', 'model': {'type': 'minecraft:chest', 'texture': f'darktorch:{n}'}}})
        write(DATA / f'darktorch/loot_table/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'condition': {'type': 'minecraft:survives_explosion'},
              'entries': [{'type': 'minecraft:item', 'name': 'darktorch:' + n, 'modifier': {'type': 'minecraft:copy_components', 'source': 'block_entity', 'include': ['minecraft:custom_name']}}]}], 'random_sequence': f'darktorch:blocks/{n}'})
    for kind in ('block', 'item'): write(DATA / f'c/tags/{kind}/chests/wooden.json', {'values': ids})
    for path in ('darktorch/tags/block/abyss/mineable_axe.json', 'minecraft/tags/block/guarded_by_piglins.json', 'minecraft/tags/block/features_cannot_replace.json'):
        there = json.loads((DATA / path).read_text())['values'] if (DATA / path).exists() else []
        write(DATA / path, {'values': sorted(set(there) | set(ids))})
    lang = A / 'darktorch_abyss/lang/en_us.json'
    text = lang.read_text()
    new = {f'block.darktorch.{ch.name}': 'Chest' if ch.name == 'plain_chest' else ch.name.replace('_', ' ').title() for ch in CHESTS}
    text = text.replace('{\n', '{\n' + ''.join(f' "{k}": "{v}",\n' for k, v in new.items() if f'"{k}"' not in text), 1)
    json.loads(text)
    lang.write_text(text)
