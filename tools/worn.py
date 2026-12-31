"""Relics worn on the body, built from boxes in half-size texels: shape and skin written once in tools/relics, and out come a small
JSON file for client/relic/WornShapes.java and the texture sheets. The painters are those of tools/sculpt.py.

    python3 tools/worn.py                 all of them, from the repository root

A piece hangs on one part of the body (head, body, right_arm, left_arm, right_leg, left_leg) at a point in the body's own pixels
(16 to a block, y down, front at -z, its left at +x); its boxes are in half pixels.
"""
import importlib
import json
import sys
from pathlib import Path

import sculpt

ROOT = Path('src/main/resources/assets/darktorch')
MADE = {}


class Worn(sculpt.Sculpt):
    """A relic on the body. name: the item's name, and the state after a slash if it has several, as in canary/asleep."""

    def __init__(self, name, seed=0):
        super().__init__(name, 'worn/' + name.replace('/', '_'), seed)
        self.pieces = []
        MADE[name] = self

    @staticmethod
    def dot(body, glow, x, y, c):
        """A colour's second part may be a number from 2 to 254: then it's only light, and that much of it."""
        if c is not None and len(c) == 2 and c[1] is not True and c[1]:
            body.putpixel((x, y), (0, 0, 0, 0))
            glow.putpixel((x, y), (*c[0], c[1]))
        else:
            sculpt.Sculpt.dot(body, glow, x, y, c)

    def on(self, body, at, *boxes, rot=(0, 0, 0), over=(0, 0, 0), sway=0, spin=0, beat=0, hem=0, wide=False, gun=0, flash=False, under=None, open=None, slide=None, late=0, strike=None, coil=None, blink=False):
        """over: how far it moves when there is armour on that part. sway: degrees it swings as its wearer walks.
        spin: degrees it turns in a tick, round its own z. beat: how much it swells, slowly. hem: degrees it lifts behind a runner.
        wide: on an arm, it keeps its width on a wearer whose arms are thin, as armour does.
        gun: its number, from 1, if it follows what the relic fires at and kicks back. flash: it's only there while that gun fires.
        While the relic is at work (RelicShow.Kind.WORKS): open turns it so many degrees more and slide moves it so far, late (0 to 1)
        after the others; strike is a turn it makes and takes back as the work ends. under: the piece it hangs from, by the name on()
        gave; it then stands at a point on that one. coil: (where on the ring in degrees, how wide, how tilted, how high it creeps,
        degrees a tick, True if it always goes) for a piece that goes round what it's on (hardly wide at all, it only bobs).
        blink: an eyelid, there only for a moment now and then; 2 for the half that comes down last."""
        n = f'p{len(self.pieces)}'
        self.part(n, None, at, *boxes, rot=rot)
        self.pieces.append({'on': body, 'at': at, **{k: v for k, v in (('rot', rot), ('over', over)) if any(v)}, **{k: v for k, v in (('sway', sway), ('spin', spin), ('beat', beat), ('hem', hem), ('wide', wide), ('gun', gun), ('flash', flash), ('open', open), ('slide', slide), ('late', late), ('strike', strike), ('coil', coil and [float(n) for n in coil]), ('blink', int(blink))) if v}, **({} if under is None else {'under': int(under[1:])})})
        return n

    def pair(self, body, at, *boxes, rot=(0, 0, 0), over=(0, 0, 0), **more):
        """The same on both sides: on the left arm or leg as given, and its mirror image on the right. body: 'arm' or 'leg'."""
        self.on(f'left_{body}', at, *boxes, rot=rot, over=over, **more)
        self.on(f'right_{body}', (-at[0], *at[1:]), *[(-b[0] - b[3], *b[1:]) for b in boxes], rot=(rot[0], -rot[1], -rot[2]), over=(-over[0], *over[1:]), **more)

    def write(self):
        self.draw()
        glow = sculpt.ART / f'{self.path}_glow.png'
        from PIL import Image
        shines = Image.open(glow).getbbox() is not None
        if not shines:
            glow.unlink()
        pieces = [{**p, 'boxes': [[*b['at'], *b['size'], *b['uv'], b.get('grow', 0)] for b in self.parts[f'p{i}']['boxes']]} for i, p in enumerate(self.pieces)]
        out = ROOT / 'worn' / (self.name.replace('/', '_') + '.json')
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(json.dumps({'sheet': self.size, **({'glow': True} if shines else {}), 'pieces': pieces}, separators=(',', ':')) + '\n')


# ---- Things many of them share ----

def cord(colour, drop=7, width=1):
    """A cord round the neck, for a sleeve 16 wide and 8 deep: level behind, and coming to a point in front."""
    ramp = colour if isinstance(colour, list) else [colour]

    def at(s):
        if s.face in ('top', 'bottom'):
            return None
        y = round(drop * (1 - abs(s.x - (s.w - 1) / 2) / ((s.w - 1) / 2))) if s.face == 'front' else 0
        return sculpt.pick(ramp, (s.x + s.y) % 2 * (len(ramp) - 1) + s.r.uniform(-.4, .4)) if y <= s.y < y + width else None
    return at


def necklace(w, colour, drop=7, **more):
    """The cord. What hangs from it goes at (0, drop / 2, -2.4), with over=(0, 0, -1)."""
    w.on('body', (0, 0, 0), (-8, 0, -4, 16, drop + 2, 8, cord(colour, drop), {'grow': .3}), **more)


def band(w, body, y, high, mat, grow=.3, over=.6):
    """A band round an arm, a leg or the waist, y down from its top."""
    x0, wide, deep = {'body': (-8, 16, 8), 'right_arm': (-6, 8, 8), 'left_arm': (-2, 8, 8)}.get(body, (-4, 8, 8))
    return w.on(body, (0, y, 0), (x0, 0, -4, wide, high, deep, mat, {'grow': grow}))


def open_ended(mat):
    """The same, with no top or bottom: for bands seen from above."""
    return lambda s: None if s.face in ('top', 'bottom') else mat(s)


if __name__ == '__main__':
    sys.path.insert(0, 'tools')
    sys.modules['worn'] = sys.modules['__main__']
    for f in sorted(Path('tools/relics').glob('*.py')):
        importlib.import_module('relics.' + f.stem)
    for w in MADE.values():
        w.write()
    print(len(MADE), 'worn relics')
