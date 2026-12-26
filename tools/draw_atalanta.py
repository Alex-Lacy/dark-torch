"""Paint Atalanta's box UVs. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image

# Upper left, width, height, depth and material, in model order.
BOXES = [
    (0, 0, 7, 4, 5, 'hem'),
    (24, 0, 6, 6, 4, 'linen'),
    (44, 0, 8, 5, 5, 'cloth'),
    (70, 0, 7, 2, 5, 'belt'),
    (94, 0, 2, 2, 1, 'bronze'),
    (100, 0, 3, 3, 3, 'skin'),
    (0, 10, 9, 2, 6, 'shawl'),
    (30, 10, 2, 2, 1, 'bronze'),
    (36, 10, 7, 6, 7, 'face'),
    (64, 10, 8, 2, 8, 'hair'),
    (96, 10, 7, 5, 2, 'hair'),
    (114, 10, 1, 4, 6, 'hair'),
    (0, 23, 1, 3, 6, 'hair'),
    (14, 23, 8, 1, 8, 'leaf'),
    (46, 23, 3, 2, 3, 'bronze'),
    (58, 23, 4, 3, 5, 'hair'),
    (76, 23, 4, 1, 5, 'leaf'),
    (94, 23, 1, 4, 1, 'hair'),
    (98, 23, 1, 2, 1, 'hair'),
    (102, 23, 5, 1, 4, 'skin'),
    (120, 23, 3, 1, 1, 'hair'),
    (0, 32, 2, 1, 5, 'leaf'),
    (14, 32, 1, 1, 7, 'cloth'),
    (30, 32, 3, 7, 1, 'hem'),
    (38, 32, 2, 5, 1, 'leaf'),
    (44, 32, 3, 10, 3, 'skin'),
    (56, 32, 4, 4, 4, 'hem'),
    (72, 32, 3, 5, 3, 'root'),
    (84, 32, 2, 5, 2, 'root'),
    (92, 32, 3, 2, 3, 'wrap'),
    (104, 32, 3, 2, 5, 'feet'),
    (0, 45, 3, 7, 3, 'skin'),
    (12, 45, 4, 3, 4, 'shawl'),
    (28, 45, 2, 6, 2, 'wrap'),
    (36, 45, 3, 2, 3, 'belt'),
    (48, 45, 3, 3, 3, 'hand'),
    (60, 45, 3, 10, 3, 'skin'),
    (72, 45, 4, 4, 4, 'hem'),
    (88, 45, 3, 5, 3, 'root'),
    (100, 45, 2, 5, 2, 'root'),
    (108, 45, 3, 2, 3, 'wrap'),
    (0, 58, 3, 2, 5, 'feet'),
    (16, 58, 3, 7, 3, 'skin'),
    (28, 58, 4, 3, 4, 'shawl'),
    (44, 58, 2, 6, 2, 'wrap'),
    (52, 58, 3, 2, 3, 'belt'),
    (64, 58, 3, 3, 3, 'hand'),
    (76, 58, 1, 36, 1, 'ash'),
    (80, 58, 2, 2, 2, 'bronze'),
    (88, 58, 2, 8, 2, 'wrap'),
    (96, 58, 2, 3, 2, 'bronze'),
    (104, 58, 5, 1, 1, 'steel'),
    (116, 58, 3, 4, 1, 'steel'),
    (124, 58, 1, 2, 1, 'steel'),
    (0, 95, 1, 4, 1, 'bronze'),
    (4, 95, 3, 3, 3, 'gold'),
    (16, 95, 1, 1, 1, 'ash'),
    (20, 95, 2, 1, 1, 'leaf'),
]

COLORS = {
    'skin': '59483c 82705b a99779 c7b491',
    'face': '685246 98816a b5a181 d6c7a2',
    'root': '50483c 756852 99896d dcc598',
    'feet': '52463b 806952 a59071 e3d0a1',
    'hand': '554331 856e53 aa9272 cdb38b',
    'hair': '201e1a 322d22 48422d 665b3e',
    'cloth': '514435 796749 99865d bca879',
    'linen': '4a4032 62533e 897451 a89266',
    'hem': '413928 706042 968255 cbb87c',
    'belt': '291f19 483325 684931 946842',
    'bronze': '493322 805535 af8049 d9b76c',
    'leaf': '35351d 57572a 85803b b1a453',
    'shawl': '373720 51512e 747043 9e9559',
    'wrap': '5b503b 87775a b6a17b d0bd93',
    'ash': '392b1d 624933 907044 af9064',
    'steel': '42413a 757669 a8aa94 e0dbba',
    'gold': 'af4908 e78609 ffbf12 fff58d',
}

skin = Image.new('RGBA', (128, 128))
glow = skin.copy()
rng = Random(715)
for u, v, w, h, d, mat in BOXES:
    palette = [bytes.fromhex(c) for c in COLORS[mat].split()]
    faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
             (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
    for face, (x0, y0, width, height) in enumerate(faces):
        for x in range(width):
            stripe = rng.randrange(3)
            for y in range(height):
                shade = rng.choice([1, 2, 2, 2, 3])
                if face == 1 or (y == 0 and face > 1):
                    shade -= 1
                if mat in ('hair', 'cloth', 'linen', 'hem', 'ash'):
                    shade = (stripe + shade) // 2
                if mat in ('hem', 'shawl') and y == height-1:
                    shade = 3 if x % 3 == 1 else 0
                if mat in ('root', 'feet') and x == (y//2 + face) % width:
                    shade = 3
                if mat in ('wrap', 'hand') and (y+x//2) % 3 == 2:
                    shade = 1
                if mat == 'steel':
                    shade = 3 if x == 0 or width == 1 else 2 if x == 1 else 1
                if mat == 'gold':
                    shade = [[3, 2, 2], [2, 2, 1], [1, 1, 0]][y][x]
                pos = u+x0+x, v+y0+y
                color = palette[shade]
                if mat == 'face' and face == 3:
                    mark = ['1111111', '0102210', '0112110', '0*020*0',
                            '1023211', '2111122'][y][x]
                    if mark == '*':
                        color = bytes.fromhex('fff4bd')
                    elif y == 3 and x != 3:
                        color = bytes.fromhex('29251d')
                    else:
                        color = palette[int(mark)]
                skin.putpixel(pos, tuple(color))
                if (mat == 'face' and face == 3 and y == 3 and x in (1, 5)
                        or mat == 'gold' and shade >= 2):
                    glow.putpixel(pos, tuple(color))

out = Path('src/main/resources/assets/darktorch/textures/entity/netzach')
out.mkdir(parents=True, exist_ok=True)
skin.save(out / 'atalanta.png')
glow.save(out / 'atalanta_glow.png')
