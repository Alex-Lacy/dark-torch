"""Paint the dulcinea model's unfolded cubes, including the emissive overlay."""
from pathlib import Path
from random import Random

from PIL import Image

# Part, material, UV origin, width, height, depth
BOXES = [
    ('girl', 'skirt', 0, 0, 9, 6, 6),
    ('girl', 'hem', 30, 0, 11, 6, 8),
    ('girl', 'apron', 68, 0, 7, 10, 1),
    ('girl', 'band', 84, 0, 10, 2, 7),
    ('shoeL', 'leather', 118, 0, 4, 3, 6),
    ('shoeL', 'linen', 138, 0, 3, 3, 4),
    ('shoeR', 'leather', 152, 0, 4, 3, 6),
    ('shoeR', 'linen', 172, 0, 3, 3, 4),
    ('waist', 'vest', 186, 0, 8, 8, 5),
    ('waist', 'linen', 212, 0, 7, 3, 4),
    ('waist', 'skin', 234, 0, 4, 2, 3),
    ('face', 'face', 0, 14, 8, 7, 7),
    ('face', 'hair', 30, 14, 7, 2, 8),
    ('face', 'scarf', 60, 14, 9, 3, 6),
    ('face', 'hair', 90, 14, 7, 4, 2),
    ('knot', 'scarf', 108, 14, 3, 2, 2),
    ('knot', 'red', 118, 14, 2, 6, 1),
    ('plait', 'hair', 124, 14, 3, 6, 3),
    ('plait', 'red', 136, 14, 2, 2, 2),
    ('plait', 'hair', 144, 14, 2, 2, 2),
    ('sleeveL', 'linen', 152, 14, 4, 5, 4),
    ('sleeveL', 'roll', 168, 14, 5, 2, 5),
    ('sleeveL', 'skin', 188, 14, 3, 4, 3),
    ('handL', 'skin', 200, 14, 3, 3, 8),
    ('handL', 'skin', 222, 14, 2, 2, 3),
    ('handL', 'skin', 232, 14, 1, 1, 2),
    ('sleeveR', 'linen', 238, 14, 4, 5, 4),
    ('sleeveR', 'roll', 0, 28, 5, 2, 5),
    ('sleeveR', 'skin', 20, 28, 3, 4, 3),
    ('handR', 'skin', 32, 28, 3, 3, 8),
    ('handR', 'skin', 54, 28, 2, 2, 3),
    ('handR', 'skin', 64, 28, 1, 1, 2),
    ('sieve', 'mesh', 70, 28, 8, 1, 8),
    ('sieve', 'rim', 102, 28, 10, 3, 1),
    ('sieve', 'rim', 124, 28, 10, 3, 1),
    ('sieve', 'rim', 146, 28, 1, 3, 8),
    ('sieve', 'rim', 164, 28, 1, 3, 8),
    ('grain0', 'grain', 182, 28, 1, 1, 1),
    ('grain1', 'grain', 186, 28, 1, 1, 1),
    ('grain2', 'grain', 190, 28, 1, 1, 1),
    ('grain3', 'grain', 194, 28, 1, 1, 1),
    ('grain4', 'grain', 198, 28, 1, 1, 1),
    ('grain5', 'grain', 202, 28, 1, 1, 1),
    ('grain6', 'grain', 206, 28, 1, 1, 1),
    ('lady', 'fold', 0, 42, 8, 14, 6),
    ('lady', 'sash', 28, 42, 9, 2, 7),
    ('stepL', 'shoe', 60, 42, 3, 4, 6),
    ('pleatL', 'fold', 78, 42, 3, 14, 7),
    ('stepR', 'shoe', 98, 42, 3, 4, 6),
    ('pleatR', 'fold', 116, 42, 3, 14, 7),
    ('bib', 'sprig', 136, 42, 6, 13, 1),
    ('bodice', 'stays', 150, 42, 7, 11, 5),
    ('bodice', 'shine', 174, 42, 4, 3, 3),
    ('brow', 'dawn', 188, 42, 7, 7, 7),
    ('brow', 'wrap', 216, 42, 8, 2, 7),
    ('brow', 'wrap', 0, 63, 9, 3, 6),
    ('tie', 'honey', 30, 63, 3, 2, 2),
    ('ribbon', 'stream', 40, 63, 3, 7, 1),
    ('fringe', 'stream', 48, 63, 2, 8, 1),
    ('end', 'stream', 54, 63, 2, 8, 1),
    ('braid', 'plaitLight', 60, 63, 2, 11, 2),
    ('puffL', 'cloud', 68, 63, 4, 5, 4),
    ('puffL', 'cuff', 84, 63, 5, 2, 5),
    ('puffL', 'shine', 104, 63, 3, 4, 3),
    ('gripL', 'shine', 116, 63, 2, 2, 10),
    ('puffR', 'cloud', 140, 63, 4, 5, 4),
    ('puffR', 'cuff', 156, 63, 5, 2, 5),
    ('puffR', 'shine', 176, 63, 3, 4, 3),
    ('gripR', 'shine', 188, 63, 2, 2, 10),
    ('basket', 'lace', 212, 63, 8, 1, 8),
    ('basket', 'wicker', 0, 76, 10, 3, 1),
    ('basket', 'wicker', 22, 76, 10, 3, 1),
    ('basket', 'wicker', 44, 76, 1, 3, 8),
    ('basket', 'wicker', 62, 76, 1, 3, 8),
    ('seed0', 'spark', 80, 76, 1, 1, 1),
    ('seed1', 'spark', 84, 76, 1, 1, 1),
    ('seed2', 'spark', 88, 76, 1, 1, 1),
    ('seed3', 'spark', 92, 76, 1, 1, 1),
    ('seed4', 'spark', 96, 76, 1, 1, 1),
    ('seed5', 'spark', 100, 76, 1, 1, 1),
]

skin = Image.new("RGBA", (256, 128))
glow = Image.new("RGBA", skin.size)
rng = Random(71)

# Each ramp goes from deep folds to a sunlit edge.
RAMPS = {
    'leather': '271c21 402725 633d2c 91603b',
    'hair': '231a20 392222 52312a 71402b',
    'skin': '854634 b76643 d8895c eba672',
    'linen': '968474 bfae92 e2d3b4 fff1ce',
    'red': '651f22 992f23 c4482a e26b37',
    'vest': '1d3033 24474a 376568 548581',
    'skirt': '252734 303e48 43545b 607375',
    'rim': '5a2c18 8b4a22 bb7538 e8ab5b',
    'mesh': '844c21 b87833 e0a440 ffd471',
    'grain': 'ab6d2e e3a334 ffd77a fff2b4',
}

# Cool shadows keep the folds visible even at full brightness.
ICE = '477981 91c7ca c3ece7 e8fff9 fffff4'.split()
SUN = 'ac602d e59c43 ffd875 fff2b0 fffff4'.split()


def light_pixel(mat, side, x, y, w, h):
    edge = min(x, w-1-x)
    palette = ICE
    tone = 4
    if mat == 'fold':
        tone = [0, 3, 4, 2][edge % 4]
        if y >= h-3:
            tone = 4 if y == h-2 else 1
        elif y > 5 and rng.randrange(9) == 0:
            tone = 4
    elif mat == 'sprig':
        tone = 2 if edge == 0 else 4
        if y == 11 or (y == 9 and x % 2) or (2 <= y <= 7 and edge == 1 + y % 2):
            palette, tone = SUN, 1 if y == 11 else 2
    elif mat == 'stays':
        tone = [1, 2, 1, 3][edge]
        if side == 'front':
            if y + edge < 5 and edge >= y:
                tone = 4
            elif edge == 2 and y % 2:
                palette, tone = SUN, 2
    elif mat == 'dawn':
        if side == 'front':
            tone = 3 if edge == 0 and y >= 4 else 4
            if y < [4, 2, 1, 2, 1, 1, 3][x]:
                palette, tone = SUN, 2 + y % 2
        else:
            palette, tone = SUN, 2 if side == 'back' else 3
    elif mat in ('wrap', 'stream', 'sash', 'cuff'):
        palette = SUN
        tone = 2 if y == 0 else 1
        if y == 1 and x % 3 == 1:
            tone = 4
        if mat == 'stream':
            if w <= 2 and h == 8 and y >= h-3 and (x + y) % 3 == 0:
                return None
            tone = min(4, 1 + edge + y // 3)
    elif mat == 'plaitLight':
        palette, tone = SUN, 1 + (x + y // 2) % 2
        if y == 8:
            palette, tone = ICE, 1
    elif mat == 'shoe':
        tone = 0 if y == h-1 else 2
        if side == 'top' or y == 1:
            palette, tone = SUN, 2
    elif mat == 'cloud':
        tone = 4 if y < 2 or edge else 2
    elif mat == 'shine':
        tone = 3 if side == 'bottom' or y > 1 else 4
    elif mat == 'wicker':
        palette = SUN
        tone = 1 if x % 4 == 0 else [4, 2, 1][y % 3]
    elif mat == 'lace':
        if side in ('top', 'bottom') and x % 2 and y % 2:
            return None
        palette, tone = SUN, 3
    elif mat in ('honey', 'spark'):
        palette, tone = SUN, 4 if side == 'top' else 2 + (side == 'front')
    return tuple(bytes.fromhex(palette[tone]))


def pixel(mat, side, x, y, w, h):
    edge = min(x, w-1-x)
    tone = 2 + rng.choice([-1, 0, 0, 0, 1])
    if y == h-1 or side == 'bottom':
        tone -= 1
    if mat == 'face':
        if side == 'front':
            mark = [
                'HHHhhHHH',
                'Hhsssssh',
                'hbbssbbh',
                'swBssBws',
                'sfstssfs',
                'ssstmmss',
                'ttssssst',
            ][y][x]
            colors = {'H': '382220', 'h': '55302a', 's': 'df905e',
                      't': 'bd6847', 'b': '613226', 'B': '2b2121',
                      'w': 'ffefd6', 'm': '863e30', 'f': 'b55338'}
            return tuple(bytes.fromhex(colors[mark]))
        mat = 'skin' if side in ('left', 'right') and y >= 4 and edge < 2 else 'hair'
    elif mat in ('scarf', 'roll'):
        if y == 1 and x % 3 == 1:
            mat = 'grain'
        else:
            mat = 'red' if mat == 'scarf' else 'linen'
    elif mat == 'vest' and side == 'front':
        if edge == 3 and y < 6:
            mat = 'linen' if y < 2 else 'leather'
        if edge == 2 and y % 2:
            mat = 'grain'
    elif mat in ('skirt', 'hem', 'apron'):
        tone = [1, 2, 3, 2][edge % 4]
        if mat == 'apron':
            mat = 'red' if y == 8 or (y == 6 and x % 2) else 'linen'
        elif mat == 'hem':
            mat = 'red' if y in (3, 4) else 'skirt'
    elif mat == 'band':
        mat = 'red'
    elif mat == 'rim':
        tone = 1 if x % 4 == 0 else [3, 2, 1][y % 3]
    color = RAMPS[mat].split()[max(0, min(3, tone))]
    return tuple(bytes.fromhex(color))

lit = False
for part, material, u, v, w, h, d in BOXES:
    if part == "lady":
        lit = True
    paint = light_pixel if lit else pixel
    for side, left, top, width, height in [
        ("top", d, 0, w, d), ("bottom", d+w, 0, w, d),
        ("right", 0, d, d, h), ("front", d, d, w, h),
        ("left", d+w, d, d, h), ("back", 2*d+w, d, w, h)
    ]:
        for y in range(height):
            for x in range(width):
                color = paint(material, side, x, y, width, height)
                if color is None:
                    continue
                point = u+left+x, v+top+y
                skin.putpixel(point, color)
                if lit:
                    glow.putpixel(point, color)

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "dulcinea.png")
glow.save(folder / "dulcinea_glow.png")
