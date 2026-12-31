"""Draws the 16x16 portrait of every kind of Dim (the Dark Room spec, sections 2 and 11) from the front of its own model, with its eyes set in by
hand so that they stay whole at this size. Run it after tools/sculpt.py garden_dim_dim. First draft art; needs Astra review."""
import math
import re
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
sys.path[:0] = [str(ROOT / 'tools'), str(ROOT / 'tools/creatures')]
sys.dont_write_bytecode = True
import garden_dim_dim as dim  # noqa: E402

JAVA = ROOT / 'src/main/java/darktorch/garden/dim/Kind.java'
OUT = ROOT / 'src/main/resources/assets/darktorch/textures/gui/garden/dim'
TUFTS = {n: int(c, 16) for n, c in re.findall(r'\b([A-Z_]+)\(0x([0-9A-F]{6})\)', JAVA.read_text())}
# A between-kind burns in the colours of both its lights, piece by piece, as DimLook has it.
SECOND = {'TWIN': {1: 'FORK'}, 'GLINT': {0: 'CROWN', 1: 'FIN', 2: 'FIN'}, 'SOOT': {0: 'PLUME', 1: 'STAIR'}, 'BELL': {0: 'HOOP', 1: 'FAN'}, 'MOSS': {0: 'CAP'}, 'SMOULDER': {0: 'PLUME', 1: 'COAL'},
          'FROST': {0: 'SPIRE', 1: 'FIN', 2: 'FIN'}, 'ECHO_EAR': {0: 'VEE', 1: 'FAN'}, 'LUMP': {0: 'CAP', 1: 'GRIN'}, 'NEEDLE': {0: 'SPIRE', 1: 'STAIR'}, 'WEEP': {0: 'TEAR', 1: 'FORK'}}
CREAM, DARK = (255, 244, 220, 255), (24, 15, 34, 255)


class Spot:
    pass


def paint(im, depth, part, colour):
    """The front of a part, at 32 pixels a block, with x from the middle and y down from the head's middle."""
    ox, oy, oz = part['at']
    turn = math.radians(part['rot'][2])
    for b in part['boxes']:
        (bx, by, bz), (w, h, d) = b['at'], b['size']
        for j in range(round(h * 2)):
            for i in range(round(w * 2)):
                lx, ly = bx + (i + 0.5) / 2, by + (j + 0.5) / 2
                x, y = math.cos(turn) * lx - math.sin(turn) * ly + ox, math.sin(turn) * lx + math.cos(turn) * ly + oy
                px, py = math.floor(x) + 24, math.floor(y) + 24
                if not (0 <= px < 48 and 0 <= py < 48) or depth.get((px, py), 99) < bz + oz:
                    continue
                s = Spot()
                s.face, s.w, s.h, s.d = 'front', w, h, d
                s.x, s.y = i // 2, j // 2
                s.X, s.Y, s.Z = bx + s.x, by + s.y, bz
                s.edge = s.x in (0, w - 1) or s.y in (0, h - 1)
                ink = b['mat'](s)
                if ink is None:
                    continue
                c = ink[:3] if colour is None else tuple(ink[k] * (colour >> 16 - 8 * k & 255) // 255 for k in range(3))
                depth[px, py] = bz + oz
                im.putpixel((px, py), (*c, 255))


def portrait(kind):
    name = kind.lower()
    im, depth = Image.new('RGBA', (48, 48)), {}
    paint(im, depth, dim.g.parts['head_' + name], None)
    for n, part in dim.g.parts.items():
        m = re.fullmatch(f'(horn|glow)_{name}_(\\d)', n)
        if m:
            paint(im, depth, part, None if m[1] == 'horn' else TUFTS[SECOND.get(kind, {}).get(int(m[2]), kind)])
    x0, y0, x1, y1 = im.getbbox()
    y1 = min(y1, 24 + 12)       # Down to its chin.
    size = max(x1 - x0, y1 - y0, 24)
    left, top = (x0 + x1 - size) / 2, y1 - size
    out = Image.new('RGBA', (16, 16))
    step = size / 16
    for y in range(16):
        for x in range(16):
            got = {}
            n = 0
            for j in range(6):
                for i in range(6):
                    px, py = math.floor(left + (x + (i + 0.5) / 6) * step), math.floor(top + (y + (j + 0.5) / 6) * step)
                    c = im.getpixel((px, py)) if 0 <= px < 48 and 0 <= py < y1 else (0, 0, 0, 0)
                    if c[3]:
                        n += 1
                        got[c] = got.get(c, 0) + 1
            # The commonest colour, never a blend, and a thin piece still shows.
            if n >= 13:
                out.putpixel((x, y), max(got, key=lambda c: (got[c], sum(c))))
    ex, ey = (7, -2) if kind == 'CROAK' else (4, 6)
    for side in (-1, 1):
        x, y = round((24 + side * ex - left) / step - 1), round((24 + ey - top) / step - 1.5)
        for j in range(3):
            for i in range(2):
                out.putpixel((x + i, min(15, y + j)), DARK if i == (1 if side < 0 else 0) and j else CREAM)
    return out


OUT.mkdir(parents=True, exist_ok=True)
sheet = Image.new('RGBA', (10 * 18, 4 * 18), (60, 52, 66, 255))
for i, k in enumerate(TUFTS):
    p = portrait(k)
    p.save(OUT / f'{k.lower()}.png')
    sheet.alpha_composite(p, (i % 10 * 18 + 1, i // 10 * 18 + 1))
if len(sys.argv) > 1:
    sheet.resize((sheet.width * 7, sheet.height * 7), Image.NEAREST).save(sys.argv[1])
print(len(TUFTS), 'portraits')
