"""Paint the rust_ostrich cuboids in model order. Run from the repository root."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

rng = Random(34)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
colors = {
    'plume': '603028', 'wing': 'a14728', 'tip': 'd78b47', 'leg': 'ba7951',
    'neck': 'c48061', 'beak': 'e5a445', 'claw': '37251f', 'eye': 'ffde97',
    'wattle': 'bf4d24', 'cap': '502a23', 'crest': 'f1c378',
}


def paint(u, v, w, h, d, material):
    base = ImageColor.getrgb('#' + colors[material])
    for face, (left, top, width, height) in enumerate((
        (d, 0, w, d), (d+w, 0, w, d), (0, d, d, h),
        (d, d, w, h), (d+w, d, d, h), (2*d+w, d, w, h)
    )):
        for x in range(width):
            lock = rng.randrange(-13, 14)
            for y in range(height):
                point = (u+left+x, v+top+y)
                t = y / max(1, height-1)
                shade = (14, -19, -6, 0, -6, -9)[face] + rng.randrange(-7, 8)
                shade += lock + int(13 - 25*t)
                if material in ('wool', 'mane', 'plume', 'wing'):
                    if (y + x % 3) % 5 == 0:
                        shade += 19
                    if y == height-1 and x % 3 == 1 and face >= 2:
                        shade -= 22
                ink = None
                lit = False
                if material in ('leg', 'neck') and y % 3 == 1:
                    shade -= 17
                if material == 'eye':
                    if face in (2, 3, 4) and y == 1 and (face != 3 or x == 1):
                        ink = '1a1211'
                    else:
                        ink, lit = 'ffe398', True
                if material == 'wattle' and face >= 2:
                    if y in (0, height-1) or x in (0, width-1):
                        ink = '87311c'
                    else:
                        ink = 'ffda62' if y < 2 else 'f78728'
                        lit = True
                if material == 'beak' and face >= 2:
                    if y == height-1:
                        ink = '783c24'
                    if y == 0 and face in (2, 4) and x == width//2:
                        ink = '49221a'
                if material == 'wing' and y >= height-2-(x % 3):
                    shade += 35
                if material == 'tip' and face >= 2 and y == 1:
                    shade -= 53
                rgb = ImageColor.getrgb('#' + ink) if ink else tuple(
                    max(5, min(255, c+shade)) for c in base)
                skin.putpixel(point, rgb)
                if lit:
                    glow.putpixel(point, rgb)


paint(0, 0, 12, 11, 17, 'plume')  # body
paint(58, 0, 10, 5, 13, 'wing')  # body
paint(104, 0, 8, 7, 4, 'neck')  # body
paint(128, 0, 8, 6, 7, 'plume')  # tail
paint(158, 0, 4, 4, 7, 'tip')  # tail
paint(180, 0, 7, 7, 8, 'plume')  # neck
paint(210, 0, 3, 10, 3, 'neck')  # neck
paint(222, 0, 3, 12, 3, 'neck')  # upper
paint(234, 0, 5, 5, 5, 'wattle')  # lantern
paint(0, 28, 4, 1, 4, 'cap')  # lantern
paint(16, 28, 4, 1, 4, 'cap')  # lantern
paint(32, 28, 6, 5, 7, 'neck')  # head
paint(58, 28, 5, 3, 5, 'plume')  # head
paint(78, 28, 4, 2, 5, 'beak')  # head
paint(96, 28, 3, 1, 5, 'cap')  # bill
paint(112, 28, 1, 5, 1, 'crest')  # tuft
paint(116, 28, 3, 3, 3, 'eye')  # leftEye
paint(128, 28, 4, 8, 12, 'wing')  # leftWing
paint(160, 28, 3, 5, 9, 'tip')  # leftWing
paint(184, 28, 3, 4, 6, 'plume')  # leftWing
paint(202, 28, 4, 6, 5, 'plume')  # leftLeg
paint(220, 28, 2, 5, 2, 'leg')  # leftLeg
paint(228, 28, 3, 3, 3, 'leg')  # leftShin
paint(240, 28, 2, 12, 2, 'leg')  # leftShin
paint(0, 48, 3, 2, 6, 'leg')  # leftFoot
paint(18, 48, 2, 1, 3, 'claw')  # leftFoot
paint(28, 48, 3, 3, 3, 'eye')  # rightEye
paint(40, 48, 4, 8, 12, 'wing')  # rightWing
paint(72, 48, 3, 5, 9, 'tip')  # rightWing
paint(96, 48, 3, 4, 6, 'plume')  # rightWing
paint(114, 48, 4, 6, 5, 'plume')  # rightLeg
paint(132, 48, 2, 5, 2, 'leg')  # rightLeg
paint(140, 48, 3, 3, 3, 'leg')  # rightShin
paint(152, 48, 2, 12, 2, 'leg')  # rightShin
paint(160, 48, 3, 2, 6, 'leg')  # rightFoot
paint(178, 48, 2, 1, 3, 'claw')  # rightFoot

out = Path('src/main/resources/assets/darktorch/textures/entity/malkuth')
out.mkdir(parents=True, exist_ok=True)
skin.save(out / 'rust_ostrich.png')
glow.save(out / 'rust_ostrich_glow.png')
