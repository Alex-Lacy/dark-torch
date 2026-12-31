"""The yard child in other stones: nine foundlings', each in the stone of the floor she was found on, and the Old School's, moss-grown and worn.
First draft by Opus, needs Astra review.

Works from whatever child.png and YardChildModel.java are there now, so run it again after either changes:

    python3 tools/draw_garden_yard_stones.py

Only her own stone is changed. What she wears, her smock, and (but for the Old School) her eyes and mouth are left as they are.
"""
import re
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, 'tools')
from sculpt import Noise, hexes  # noqa: E402

MODEL = Path('src/main/java/darktorch/client/YardChildModel.java')
ART = Path('src/main/resources/assets/darktorch/textures/entity/garden_yard')
STONE = {'hips_bulk', 'chest_bulk', 'neck', 'head', 'arm_left', 'arm_right', 'leg_left', 'leg_right', 'block', 'seat', 'hair'}
FACE = {'eyes', 'mouth'}
# How light her stone goes from and to in child.png, darkest hair to palest toe.
LOW, HIGH = 90, 238


def boxes():
    """Every box of the model: its part, which one of that part's it is, its corner in the skin, its size, and where it stands."""
    found, at, names = [], {'root': (0, 0, 0)}, {'root': 'root'}
    num = r'(-?[\d.E-]+)F'
    for m in re.finditer(r'(?:PartDefinition (\w+) = )?(\w+)\.addOrReplaceChild\("(\w+)",(.*?)PartPose\.offset\w*\((.*?)\)\);', MODEL.read_text(), re.S):
        var, parent, name, cubes, pose = m.groups()
        px, py, pz = (float(v) for v in re.findall(num, pose)[:3])
        o = at[names[parent]]
        at[name] = (o[0] + px, o[1] + py, o[2] + pz)
        if var: names[var] = name
        for i, c in enumerate(re.finditer(rf'texOffs\((\d+), (\d+)\)\.addBox\({num}, {num}, {num}, {num}, {num}, {num}', cubes)):
            v = c.groups()
            found.append((name, i, (int(v[0]), int(v[1])), tuple(int(float(k)) for k in v[5:8]), tuple(a + float(b) for a, b in zip(at[name], v[2:5]))))
    assert STONE <= {b[0] for b in found}, 'the model has lost some of her: ' + ', '.join(STONE - {b[0] for b in found})
    return found


class Dot:
    """One pixel of her: which part and side, how light it was (0 to 1), and where it is on her."""
    __slots__ = 'part box face t X Y Z'.split()

    @property
    def pale(self):
        """Her face stays pale, whatever the rest of her is cut from."""
        return self.part == 'head' and self.box == 0

    @property
    def crown(self):
        return self.part == 'hair' or self.part == 'head' and self.box > 0


def dots(img):
    for part, i, (u, v), (w, h, d), (bx, by, bz) in boxes():
        if part not in STONE | FACE: continue
        for face, x0, y0, fw, fh in (('top', u + d, v, w, d), ('bottom', u + d + w, v, w, d), ('right', u, v + d, d, h), ('front', u + d, v + d, w, h), ('left', u + d + w, v + d, d, h), ('back', u + 2 * d + w, v + d, w, h)):
            for y in range(fh):
                for x in range(fw):
                    c = img.getpixel((x0 + x, y0 + y))
                    if c[3] == 0: continue
                    p = Dot()
                    p.part, p.box, p.face = part, i, face
                    p.t = min(1, max(0, (0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2] - LOW) / (HIGH - LOW)))
                    p.X, p.Y, p.Z = {'right': (bx, by + y, bz + d - 1 - x), 'front': (bx + x, by + y, bz), 'left': (bx + w, by + y, bz + x), 'back': (bx + w - 1 - x, by + y, bz + d),
                                     'top': (bx + x, by, bz + d - 1 - y), 'bottom': (bx + x, by + h, bz + d - 1 - y)}[face]
                    yield (x0 + x, y0 + y), c, p


def on(ramp, t):
    """A colour from a ramp, dark to light, in a few flat steps between its own."""
    t = round(min(1, max(0, t)) * (len(ramp) - 1) * 2) / 2
    i = min(len(ramp) - 2, int(t))
    return tuple(round(a + (b - a) * (t - i)) for a, b in zip(ramp[i], ramp[i + 1]))


def mix(a, b, k): return tuple(round(x + (y - x) * k) for x, y in zip(a, b))


def vein(n, p, every, wide, lean=1):
    """Threads that run aslant through all of her, so far apart and so wide, and none of them straight."""
    along = 0.52 * p.X * lean + 0.72 * p.Y + 0.46 * p.Z + 2.4 * n(p.X, p.Y, p.Z, 5)
    return abs((along + 100) % every - every / 2) < wide / 2


# ---- The stones. Each takes a dot, smooth noise and something random. ----

SAGE = hexes('454c59 5a6372 727c8c 8c96a5 a7b0bd c1c9d3')
def chokmah(p, n, r):
    """Starry sagestone: blue-grey, with a few pale flecks deep in it."""
    if not p.pale and r < 0.028: return (222, 226, 228) if r < 0.01 else (178, 188, 204)
    return on(SAGE, p.t + (0.12 if p.pale else -0.02))


SEA = hexes('1f2226 2c3035 3b4046 4d535a 636a72 7d858d')
SEA_FACE = hexes('5d646c 757d85 8f979e a8afb5 bdc3c7')
def binah(p, n, r):
    """Black sea-stone, rolled smooth, with a thread of white through it."""
    if p.pale: return on(SEA_FACE, p.t)
    if vein(n, p, 11, 0.75): return (142, 149, 154)
    return on(SEA, 0.5 * p.t + 0.22 + 0.1 * n(p.X, p.Y, p.Z, 5))


RIVER = hexes('54625c 6b7a72 84938a 9eaba1 b6c1b7 ccd5cb')
def chesed(p, n, r):
    """Worn by a river: hardly a mark on it, and in soft bands."""
    lie = 0.09 * (1 if int(p.Y + 40 + 1.5 * n(p.X, 0, p.Z, 6)) % 4 < 2 else -1)
    return on(RIVER, 0.25 + 0.6 * p.t + (0.08 if p.pale else lie))


BASALT = hexes('2d2a2a 3b3737 4b4645 5d5755 726b68 8a827e')
BASALT_FACE = hexes('6a625e 827a75 9b928c b2a9a2 c5bcb5')
def gevurah(p, n, r):
    """Basalt, with the last of the ember in its cracks."""
    if p.pale: return on(BASALT_FACE, p.t)
    if vein(n, p, 9, 0.7, -1): return (138, 66, 42) if r < 0.35 else (98, 46, 34)
    return on(BASALT, 0.7 * p.t + 0.1 + (r - 0.5) * 0.12)


CREAM = hexes('8d806c a79a84 c1b59d d5cab2 e4dbc6 efe8d8')
def tiferet(p, n, r):
    """Cream, veined with dull gilt."""
    if not p.pale and vein(n, p, 8, 0.75): return (178, 146, 84) if r < 0.6 else (150, 119, 66)
    return on(CREAM, p.t + 0.04)


GREEN = hexes('5b6157 71776b 898f81 a1a697 b8bcad cdd0c2')
def netzach(p, n, r):
    """Green-grey, with lichen in rings, and never on her head."""
    if not p.pale and not p.crown and p.part != 'neck':
        k = n(p.X + 9, p.Y, p.Z, 3.2)
        if k > 0.5: return (158, 158, 116) if k < 0.62 else (184, 184, 150)
    return on(GREEN, p.t + (0.08 if p.pale else 0))


CHALK = hexes('96938b aeaba2 c5c2b8 d8d5cb e7e4db f3f1e9')
def hod(p, n, r):
    """Paper-pale, and ruled."""
    if not p.pale and not p.crown and p.face not in ('top', 'bottom') and int(p.Y + 60) % 3 == 0: return on(hexes('8b93a0 a3aab4 b9bfc5'), p.t)
    return on(CHALK, 0.3 + 0.72 * p.t)


MOON = hexes('767a8b 8f93a4 a8acbb bfc3cf d3d6df e5e7ec')
def yesod(p, n, r):
    """Moonstone: grey, but blue where the light comes one way through it and warm where it comes the other."""
    k = n(p.X + 0.6 * p.Y, p.Y, p.Z, 6)
    return mix(on(MOON, p.t + 0.03 + 0.08 * abs(k)), (150, 176, 206) if k > 0 else (214, 196, 192), min(0.34, 0.6 * abs(k)))


EARTH = hexes('41352b 57483a 6f5d4b 88745f a08c75 b8a48d')
EARTH_FACE = hexes('786653 8f7c67 a7947d bdab94 cfbfaa')
def malkuth(p, n, r):
    """Kingdomstone: brown as earth, with small pebbles in it."""
    if p.pale: return on(EARTH_FACE, p.t + 0.06)
    k = n(p.X + 30, p.Y, p.Z, 1.8)
    return on(EARTH, p.t - 0.04 + (0.2 if k > 0.55 else -0.14 if k < -0.55 else 0))


OLD = hexes('74736c 87867e 9a9990 adaca2 bfbeb4 cfcec4')
MOSS = hexes('4b5440 5e6850 727c60 878f73')
def old(p, n, r):
    """Out in the weather longer than anyone remembers: every edge gone soft, and moss wherever rain would sit."""
    if p.pale: return on(OLD, 0.72 + 0.16 * (p.t - 0.7) + 0.05 * n(p.X, p.Y, p.Z, 4))
    wet = n(p.X, p.Y * 0.7, p.Z, 3.6) + (0.5 if p.face == 'top' else -0.6 if p.face == 'bottom' else 0) + (0.12 if p.part in ('block', 'seat', 'hair') else 0)
    if wet > 0.36: return on(MOSS, 0.35 + 0.5 * p.t + (r - 0.5) * 0.3)
    return on(OLD, 0.42 + 0.35 * p.t + 0.08 * n(p.X, p.Y, p.Z, 5))


STONES = {f.__name__: f for f in (chokmah, binah, chesed, gevurah, tiferet, netzach, hod, yesod, malkuth, old)}


def main():
    import random
    base = Image.open(ART / 'child.png').convert('RGBA')
    all_ = list(dots(base))
    for i, (name, stone) in enumerate(STONES.items()):
        img, n, r = base.copy(), Noise(300 + i), random.Random(name)
        for at, was, p in all_:
            if p.part in FACE:
                # The Old School's eyes are only hollows now, and their smiles hardly that.
                if name == 'old': img.putpixel(at, (*mix(was[:3], (166, 164, 155), 0.62), 255) if sum(was[:3]) < 420 else (*on(OLD, 0.72), 255))
                continue
            img.putpixel(at, (*stone(p, n, r.random()), 255))
        img.save(ART / f'child_{name}.png')
    print(f'{len(STONES)} stones, {len(all_)} pixels of her')


if __name__ == '__main__':
    main()
