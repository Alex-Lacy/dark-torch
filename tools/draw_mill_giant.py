"""Paint the mill's cuboid UV nets at one pixel per model unit."""
from pathlib import Path
from random import Random

from PIL import Image

# Identical pieces share a net. The empty corners beside lids hold smaller nets.
ATLAS = [
    (0, 0, 90, 5, 78, 'rim'),
    (0, 83, 86, 7, 80, 'roof'),
    (0, 170, 86, 38, 74, 'stone'),
    (0, 282, 74, 7, 68, 'roof'),
    (0, 357, 72, 38, 64, 'stone'),
    (284, 282, 60, 22, 54, 'stone'),
    (320, 170, 50, 7, 44, 'roof'),
    (336, 0, 8, 32, 78, 'brick'),
    (272, 358, 7, 120, 7, 'beam'),
    (332, 110, 34, 7, 28, 'roof'),
    (320, 221, 24, 8, 34, None),
    (300, 358, 10, 10, 36, 'beam'),
    (332, 145, 36, 3, 8, 'wood'),
    (392, 358, 21, 12, 21, None),
    (0, 83, 5, 74, 5, 'beam'),
    (0, 0, 18, 28, 18, None),
    (258, 0, 32, 20, 4, 'hatch'),
    (336, 0, 26, 4, 7, 'wood'),
    (402, 0, 2, 62, 3, 'wood'),
    (430, 0, 16, 60, 2, 'cloth'),
    (336, 11, 17, 17, 13, 'gold'),
    (258, 24, 18, 7, 12, 'roof'),
    (336, 41, 9, 16, 19, 'palm'),
    (20, 83, 14, 26, 14, None),
    (252, 83, 3, 28, 24, 'shutter'),
    (456, 110, 4, 26, 22, 'inside'),
    (0, 170, 12, 34, 13, 'sinew'),
    (20, 123, 20, 32, 4, 'door'),
    (258, 43, 11, 10, 11, 'gold'),
    (466, 0, 10, 31, 11, 'sinew'),
    (306, 83, 5, 35, 5, 'beam'),
    (246, 170, 8, 31, 9, 'sinew'),
    (466, 42, 18, 2, 2, 'wood'),
    (302, 43, 12, 22, 3, 'window'),
    (0, 46, 7, 9, 7, 'gold'),
    (28, 46, 9, 9, 5, 'moon'),
    (466, 46, 6, 2, 7, 'beam'),
    (466, 55, 9, 14, 3, 'window'),
    (56, 46, 6, 12, 5, 'digit'),
    (0, 460, 10, 25, 10, 'beam'),
    (40, 460, 8, 21, 8, 'sinew'),
    (72, 460, 12, 11, 12, 'sinew'),
    (120, 460, 7, 25, 8, 'sinew'),
    (150, 460, 8, 17, 9, 'beam'),
    (184, 460, 10, 4, 11, 'rim'),
    (300, 460, 16, 8, 25, 'brick'),
    (382, 460, 5, 10, 1, 'pane'),
    (478, 451, 16, 60, 1, 'lattice'),
]


skin = Image.new("RGBA", (512, 512))
glow = Image.new("RGBA", skin.size)
rng = Random(914)
ink = (32, 23, 50)
brass = (203, 142, 77)
laurel = (150, 155, 133)
ice = (164, 242, 255)


def shade(rgb, n):
    return tuple(max(0, min(255, c + n)) for c in rgb)


def pixel(kind, x, y, w, h):
    edge = min(x, w-1-x, y, h-1-y)
    u = x - w//2
    lit = False
    if kind in ('stone', 'brick'):
        row = y//8
        a, b = (x + 7*(row%2)) % 16, y % 8
        block = ((x + 7*(row%2))//16 * 31 + row*13 + row*x//64) % 23
        color = shade((96, 77, 130), block + (15 if b == 1 else -16 if b == 7 else 0))
        if a == 0 or b == 0:
            color = (58, 44, 82)
        if a in (2, 3, 4) and b == 2:
            color = shade(color, 14)
        if y < 5 or edge < 1:
            color = shade(color, -22)
    elif kind == 'roof':
        a = x % 9
        color = shade((53, 44, 85), a*3 - y%7*3)
        if a == 0 or y == h-1:
            color = ink
        if y == h-2:
            color = (134, 108, 158)
        if a == 4 and y == h-3:
            color = brass
    elif kind in ('sinew', 'inside', 'digit', 'palm'):
        fold = (x + y//7 + (y//3 % 2)) % 5
        color = shade((246, 232, 217), -[33, 6, 0, 3, 10][fold])
        if edge == 0 or y in (3, h-4):
            color = (193, 158, 165)
        if kind == 'digit' and y > h-6 and edge > 0:
            color = (151, 120, 149)
    elif kind == 'pane':
        lit = w == 5 and h == 10 and x != 2 and y != 4
        color = shade((102, 156, 180), 24 - y*3) if lit else ink
    elif kind == 'lattice':
        # Laths, with sky between them.
        if x % 5 and y % 6 and edge:
            return None, False
        color = shade(laurel, -40 if y % 6 else x*3 % 11)
    elif kind == 'cloth':
        color = shade((226, 216, 183), -(x%4)*4 - 18*(y%9 == 0))
        if y in (4, 5, 52, 55, 56) or x in (0, w-1):
            color = (139, 68, 72)
        if 6 <= abs(u)+abs(y-29) <= 8:
            color = (91, 66, 114)
        if u*u+(y-29)**2 < 22 and (u-2)**2+(y-27)**2 > 14:
            color, lit = ice, True
    elif kind in ('moon', 'window'):
        color = ink
        if kind == 'moon':
            if abs(u)+abs(y-h//2) <= 4:
                color, lit = ice, True
        elif edge > 1 and u != 0 and y != 6:
            color = (52, 47, 74)
        elif edge == 0:
            color = brass
    else:
        dark = kind in ('rim', 'shutter', 'door', 'hatch')
        a = x % 6
        color = shade((121, 69, 60) if dark else laurel,
                      a*5 - 24*(a == 0) + 6*((x+y//8) % 3))
        if kind == 'rim':
            color = brass if y == 1 or x%12 < 2 else (64, 41, 66)
        if kind in ('door', 'hatch', 'shutter'):
            if edge < 2 or y in (5, 6, h-6, h-7):
                color = ink
            if abs(x-y*w/h) < 2 and edge >= 2:
                color = brass
            if kind == 'door' and (u-5)**2+(y-18)**2 < 5:
                color = ice
            if kind == 'hatch' and abs(u)<8 and abs(y-10)<4:
                color = ink
        if kind == 'gold':
            color = brass if edge > 1 else (95, 55, 49)
            if edge == 2:
                color = (246, 195, 105)
    return shade(color, rng.randrange(-7, 8)), lit


def face(left, top, width, height, material):
    for y in range(height):
        for x in range(width):
            pos = left+x, top+y
            color, lit = pixel(material, x, y, width, height)
            if color is None:
                continue
            assert not skin.getpixel(pos)[3]
            skin.putpixel(pos, color)
            if lit:
                glow.putpixel(pos, color)


for u, v, w, h, d, material in ATLAS:
    # Keep the original noise sequence across the retired leg nets.
    if material is None:
        for _ in range(2*(w*d + h*(w+d))):
            rng.randrange(-7, 8)
        continue
    face(u+d, v, w, d, material)
    face(u+d+w, v, w, d, material)
    for width in (d, w, d, w):
        face(u, v+d, width, h, material)
        u += width

folder = Path('src/main/resources/assets/darktorch/textures/entity/yesod')
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / 'mill_giant.png')
glow.save(folder / 'mill_giant_glow.png')
