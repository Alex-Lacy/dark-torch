"""Paint the two Chokmah skins. Coordinates are box UV origins and dimensions."""
from pathlib import Path
from PIL import Image

SHINING_ARM = [
    (0, 0, 'sun', 4, 8, 4),
    (16, 0, 'sun', 3, 8, 3),
    (28, 0, 'sun', 2, 7, 2),
    (36, 0, 'gold', 3, 1, 1),
    (44, 0, 'sun', 6, 4, 2),
    (60, 0, 'seal', 9, 3, 2),
    (82, 0, 'ivory', 1, 3, 1),
    (86, 0, 'ivory', 1, 2, 1),
    (90, 0, 'tip', 1, 2, 1),
]
ASTROLOGER_SHED = [
    (0, 0, 'robe', 16, 14, 6),
    (44, 0, 'hem', 20, 9, 6),
    (96, 0, 'gold', 17, 2, 6),
    (142, 0, 'sash', 4, 15, 1),
    (152, 0, 'gold', 4, 2, 1),
    (162, 0, 'dark', 14, 2, 18),
    (0, 20, 'dark', 18, 4, 4),
    (44, 20, 'gold', 18, 4, 1),
    (82, 20, 'light', 10, 1, 12),
    (126, 20, 'stars', 5, 2, 13),
    (162, 20, 'gold', 1, 2, 13),
    (190, 20, 'robe', 5, 12, 5),
    (210, 20, 'dark', 4, 8, 4),
    (226, 20, 'robe', 6, 5, 6),
    (0, 37, 'gold', 6, 1, 6),
    (24, 37, 'skin', 3, 4, 3),
    (36, 37, 'skin', 2, 3, 2),
    (44, 37, 'robe', 5, 17, 5),
    (64, 37, 'skin', 2, 6, 2),
    (72, 37, 'face', 8, 9, 8),
    (104, 37, 'skin', 2, 4, 2),
    (112, 37, 'hair', 9, 5, 4),
    (138, 37, 'hair', 7, 6, 3),
    (158, 37, 'hair', 5, 5, 2),
    (172, 37, 'hair', 3, 4, 2),
    (182, 37, 'dark', 9, 3, 9),
    (0, 59, 'gold', 10, 1, 10),
    (40, 59, 'dark', 6, 2, 6),
    (64, 59, 'gold', 1, 7, 1),
    (68, 59, 'gold', 2, 2, 2),
    (76, 59, 'brass', 12, 1, 1),
    (102, 59, 'brass', 1, 1, 10),
]
# Repeated cloth panels, matching joints and metal strips reuse UVs.
PALETTES = {
    'robe': '10172f 17203e 223059 314377 465b94',
    'dark': '05060c 0b0e18 141826 1f2536 2d3548',
    'gold': '805726 b88a34 e0b858 f8e29a fff6c4',
    'brass': '503619 805726 bd9544 e6c878 fff6c4',
    'skin': '776b5e a39584 c6b9a4 ddd2bc eee7d6',
    'hair': '77766e 9d9c92 c0bfb4 dcdbd0 f2f1e8',
}
DEST = Path('src/main/resources/assets/darktorch/textures/entity/chokmah')


def pigment(kind, x, y, width, height, face):
    noise = (x * 97 + y * 37 + x * y * 11) % 19
    edge = face in (2, 4)
    if kind in ('sun', 'ivory', 'seal', 'tip'):
        if edge:
            return 'cbdbe0' if kind in ('ivory', 'tip') else 'ffedb0', kind in ('sun', 'seal')
        if kind == 'seal' and face in (3, 5) and abs(x - 4) + abs(y - 1) == 1:
            return 'ffcf65', True
        return ('ffe49a' if kind == 'tip' and y == 0 else 'ffffed'), True
    if kind == 'light':
        rim = min(x, y, width-1-x, height-1-y)
        if face < 2 and rim >= 2:
            return '15182b', False
        return ('ffb039' if rim == 0 else 'fff6cb'), True
    if kind == 'face' and face == 3:
        if x in (1, 2, 5, 6) and 2 <= y <= 4:
            return ('45281c' if y == 2 else '0d0706'), False
        if (x in (2, 6) and 5 <= y <= 6) or (y == 7 and 2 <= x <= 5):
            return '39261c', False
    material = {'face': 'skin', 'hem': 'robe', 'stars': 'robe', 'sash': 'dark'}.get(kind, kind)
    tone = 2 + (noise < 5) - (noise > 15) - edge
    if material in ('robe', 'dark', 'hair'):
        tone += (x % 4 == 1) - (x % 4 == 3)
        if kind == 'hem' and y >= height - 3:
            material, tone = 'gold', (3 if x % 4 == 0 else 1)
            if y == height - 2 and x % 4:
                return '10172f', False
        elif kind == 'stars' and (x + y * 2) % 7 == 1:
            return ('f8e29a' if y % 3 == 0 else '6277ae'), False
        elif material == 'robe' and (x * 13 + y * 23) % 53 == 7:
            return 'f8e29a', False
    return PALETTES[material].split()[max(0, min(4, tone))], False


def draw(name, layout):
    base = Image.new('RGBA', (256, 128))
    glow = Image.new('RGBA', base.size)
    for u, v, kind, w, h, d in layout:
        faces = [(d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
                 (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)]
        for face, (a, b, width, height) in enumerate(faces):
            for y in range(height):
                for x in range(width):
                    rgb, lit = pigment(kind, x, y, width, height, face)
                    if name == 'shining_arm' and kind == 'gold':
                        rgb, lit = ('ffcd50' if face >= 2 else 'fff6b1'), True
                    point = u+a+x, v+b+y
                    base.putpixel(point, tuple(bytes.fromhex(rgb)))
                    if lit:
                        glow.putpixel(point, base.getpixel(point))
    base.save(DEST / (name + '.png'))
    glow.save(DEST / (name + '_glow.png'))


if __name__ == '__main__':
    draw('shining_arm', SHINING_ARM)
    draw('astrologer_shed', ASTROLOGER_SHED)
