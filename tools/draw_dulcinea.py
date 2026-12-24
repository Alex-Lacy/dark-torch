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
    ('lady', 'moon', 210, 28, 10, 9, 7),
    ('lady', 'gown', 0, 44, 12, 8, 9),
    ('lady', 'border', 42, 44, 14, 3, 10),
    ('lady', 'panel', 90, 44, 6, 17, 1),
    ('bodice', 'moon', 104, 44, 9, 13, 6),
    ('bodice', 'gold', 134, 44, 10, 2, 7),
    ('veil', 'white', 168, 44, 8, 9, 8),
    ('veil', 'gold', 200, 44, 9, 2, 7),
    ('mantle', 'mist', 232, 44, 10, 22, 2),
    ('ray0', 'gold', 0, 68, 1, 4, 1),
    ('ray1', 'gold', 4, 68, 1, 2, 1),
    ('ray2', 'gold', 8, 68, 1, 3, 1),
    ('ray3', 'gold', 12, 68, 1, 2, 1),
    ('ray4', 'gold', 16, 68, 1, 4, 1),
    ('ray5', 'gold', 20, 68, 1, 2, 1),
    ('ray6', 'gold', 24, 68, 1, 3, 1),
    ('ray7', 'gold', 28, 68, 1, 2, 1),
    ('ray8', 'gold', 32, 68, 1, 4, 1),
    ('ray9', 'gold', 36, 68, 1, 2, 1),
    ('ray10', 'gold', 40, 68, 1, 3, 1),
    ('ray11', 'gold', 44, 68, 1, 2, 1),
    ('ray12', 'gold', 48, 68, 1, 4, 1),
    ('ray13', 'gold', 52, 68, 1, 2, 1),
    ('ray14', 'gold', 56, 68, 1, 3, 1),
    ('ray15', 'gold', 60, 68, 1, 2, 1),
    ('armL', 'moon', 64, 68, 3, 9, 4),
    ('armL', 'gold', 78, 68, 4, 2, 5),
    ('palmL', 'white', 96, 68, 2, 3, 10),
    ('silkL', 'mist', 120, 68, 2, 16, 1),
    ('armR', 'moon', 126, 68, 3, 9, 4),
    ('armR', 'gold', 140, 68, 4, 2, 5),
    ('palmR', 'white', 158, 68, 2, 3, 10),
    ('silkR', 'mist', 182, 68, 2, 16, 1),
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
    'moon': 'add7da cde9e8 e9faf6 fffff7',
    'gold': 'e5ad54 fbd073 ffe89c fff6ce',
    'white': 'fffef0 fffff9 ffffff ffffff',
    'mist': '84babf b1dade d6eeec e5fbff',
}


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
            return tuple(bytes.fromhex(colors[mark])), False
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
    elif mat in ('skirt', 'hem', 'apron', 'gown', 'panel', 'border'):
        tone = [1, 2, 3, 2][edge % 4]
        if mat == 'apron':
            mat = 'red' if y == 8 or (y == 6 and x % 2) else 'linen'
        elif mat == 'hem':
            mat = 'red' if y in (3, 4) else 'skirt'
        elif mat != 'skirt':
            mat = 'gold' if mat == 'border' or (mat == 'panel' and edge == 0) else 'moon'
    elif mat == 'band':
        mat = 'red'
    elif mat == 'rim':
        tone = 1 if x % 4 == 0 else [3, 2, 1][y % 3]
    elif mat == 'mist':
        tone = min(3, edge + (y % 6 == 1))
    color = RAMPS[mat].split()[max(0, min(3, tone))]
    return tuple(bytes.fromhex(color)), mat in ('moon', 'gold', 'white', 'mist')

for part, material, u, v, w, h, d in BOXES:
    for side, left, top, width, height in [
        ("top", d, 0, w, d), ("bottom", d+w, 0, w, d),
        ("right", 0, d, d, h), ("front", d, d, w, h),
        ("left", d+w, d, d, h), ("back", 2*d+w, d, w, h)
    ]:
        for y in range(height):
            for x in range(width):
                color, lit = pixel(material, side, x, y, width, height)
                point = u+left+x, v+top+y
                skin.putpixel(point, color)
                if lit:
                    glow.putpixel(point, color)

folder = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/yesod"
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / "dulcinea.png")
glow.save(folder / "dulcinea_glow.png")
