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
    (0, 0, 'robe', 16, 14, 1),
    (34, 0, 'gold', 17, 2, 1),
    (70, 0, 'sash', 4, 15, 1),
    (80, 0, 'gold', 4, 2, 1),
    (90, 0, 'hem', 20, 9, 1),
    (132, 0, 'robe', 3, 16, 1),
    (140, 0, 'dark', 16, 1, 18),
    (208, 0, 'dark', 18, 1, 4),
    (0, 19, 'gold', 18, 1, 1),
    (38, 19, 'light', 10, 1, 12),
    (82, 19, 'stars', 5, 1, 13),
    (118, 19, 'gold', 1, 1, 13),
    (146, 19, 'robe', 6, 12, 1),
    (160, 19, 'stars', 7, 2, 1),
    (176, 19, 'dark', 5, 8, 1),
    (188, 19, 'robe', 7, 5, 1),
    (204, 19, 'gold', 7, 1, 1),
    (220, 19, 'robe', 6, 17, 1),
    (0, 37, 'face', 8, 9, 8),
    (32, 37, 'skin', 2, 4, 2),
    (40, 37, 'hair', 9, 5, 4),
    (66, 37, 'hair', 7, 6, 3),
    (86, 37, 'hair', 5, 5, 2),
    (100, 37, 'hair', 3, 4, 2),
    (110, 37, 'dark', 9, 3, 9),
    (146, 37, 'gold', 10, 1, 10),
    (186, 37, 'dark', 6, 2, 6),
    (210, 37, 'gold', 1, 7, 1),
    (214, 37, 'gold', 2, 2, 2),
    (222, 37, 'brass', 12, 1, 1),
    (0, 54, 'brass', 1, 1, 10),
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
