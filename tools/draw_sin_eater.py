"""Draw the SinEater skin. Box coordinates follow the model's UV layout."""
from pathlib import Path
from random import Random

from PIL import Image, ImageColor

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/entity/binah"
OUT.mkdir(parents=True, exist_ok=True)
skin = Image.new("RGBA", (256, 256))
glow = Image.new("RGBA", skin.size)
rng = Random(41)
colors = {
    'coat': '222f30 314344 435957 58706a 748477',
    'hem': '201f1b 342e25 4c4234 665544 836d50',
    'rope': '634128 916138 b78549 d6aa69 f3d595',
    'skin': '644134 905c46 b97e5c d6a479 eac092',
    'hair': '645645 978569 b8a986 d7caab f3e6cb',
    'sack': '422e23 63422e 80583b a57a50 bf9b67',
    'wax': '541d19 822f21 b2452c dc6239 ff9960',
    'boot': '191b19 282621 39362c 514738 695b45',
}
boxes = [
    ('coat', 0, 0, 14, 10, 12),  # body
    ('hem', 52, 0, 15, 2, 13),  # body
    ('coat', 108, 0, 16, 8, 10),  # body
    ('hem', 160, 0, 10, 6, 2),  # body
    ('sack', 184, 0, 16, 14, 14),  # load
    ('sack', 0, 28, 18, 9, 12),  # load
    ('rope', 60, 28, 19, 2, 13),  # load
    ('sack', 124, 28, 12, 4, 10),  # load
    ('rope', 168, 28, 5, 2, 5),  # load
    ('sack', 188, 28, 8, 2, 7),  # load
    ('hem', 218, 28, 2, 16, 15),  # load
    ('hem', 0, 59, 2, 16, 15),  # load
    ('wax', 34, 59, 4, 6, 4),  # sins
    ('wax', 50, 59, 4, 5, 4),  # sins
    ('wax', 66, 59, 4, 5, 4),  # sins
    ('rope', 82, 59, 2, 2, 2),  # sins
    ('rope', 90, 59, 2, 2, 2),  # sins
    ('rope', 98, 59, 2, 2, 2),  # sins
    ('skin', 106, 59, 8, 8, 8),  # head
    ('hair', 138, 59, 9, 6, 5),  # head
    ('hair', 166, 59, 6, 3, 4),  # head
    ('skin', 186, 59, 2, 3, 2),  # head
    ('hair', 194, 59, 3, 1, 1),  # rightBrow
    ('rope', 202, 59, 2, 10, 2),  # rightStrap
    ('hem', 210, 59, 4, 7, 5),  # rightLeg
    ('boot', 228, 59, 5, 3, 7),  # rightFoot
    ('coat', 0, 90, 5, 9, 5),  # rightArm
    ('coat', 20, 90, 4, 4, 4),  # rightSleeve
    ('rope', 36, 90, 5, 2, 5),  # rightSleeve
    ('skin', 56, 90, 4, 3, 3),  # rightHand
    ('skin', 70, 90, 3, 2, 2),  # rightHand
    ('skin', 80, 90, 2, 2, 2),  # rightHand
    ('hair', 88, 90, 3, 1, 1),  # leftBrow
    ('rope', 96, 90, 2, 10, 2),  # leftStrap
    ('hem', 104, 90, 4, 7, 5),  # leftLeg
    ('boot', 122, 90, 5, 3, 7),  # leftFoot
    ('coat', 146, 90, 5, 9, 5),  # leftArm
    ('coat', 166, 90, 4, 4, 4),  # leftSleeve
    ('rope', 182, 90, 5, 2, 5),  # leftSleeve
    ('skin', 202, 90, 4, 3, 3),  # leftHand
    ('skin', 216, 90, 3, 2, 2),  # leftHand
    ('skin', 226, 90, 2, 2, 2),  # leftHand
    ('rope', 234, 90, 4, 2, 3),  # bread
]


def shade(mat, face, x, y, w, h):
    tone = (1 if face == 'top' else -1 if face == 'base' else 0)
    if y == 0:
        tone += 1
    elif y == h - 1:
        tone -= 1
    tone += rng.choice([-1, 0, 0, 0, 1])
    if mat == 'skin' and face == 'front' and w == h == 8:
        if y == 4 and x in (1, 2, 5, 6):
            return '241f1b'
        if y == 5 and x in (1, 6):
            return 'a05b42'
        if y == 6 and x in (2, 3, 4, 5):
            return '533525'
        if y < 2:
            tone += 1
    if mat == 'wax':
        if y < 1 + (x * 5 % 3):
            tone += 1
        if y == h - 1:
            tone -= 1
    if mat == 'sack':
        if (x + y // 4) % 6 == 0:
            tone -= 1
        if y == h - 2 or x == 1:
            tone = 1 if (x + y) % 3 else -2
    if mat == 'coat':
        if y == h - 2:
            mat = 'rope'
        elif x % 4 == 0:
            tone -= 1
    if mat == 'hem' and w == 10 and face == 'front':
        if y == 1 or (y == 2 and x in (1, 4, 8)):
            mat = 'rope'
    if mat == 'rope':
        tone += (x + y) % 3 - 1
    if mat == 'hair' and x % 2:
        tone -= 1
    return colors[mat].split()[max(0, min(4, 2 + tone))]


for material, u, v, width, height, depth in boxes:
    for side, left, top, wide, high in [
        ('top', depth, 0, width, depth),
        ('base', depth + width, 0, width, depth),
        ('right', 0, depth, depth, height),
        ('front', depth, depth, width, height),
        ('left', depth + width, depth, depth, height),
        ('back', 2 * depth + width, depth, width, height),
    ]:
        for row in range(high):
            for col in range(wide):
                color = shade(material, side, col, row, wide, high)
                if color:
                    point = (u + left + col, v + top + row)
                    skin.putpixel(point, ImageColor.getrgb('#' + color.lstrip('!')))
                    if color.startswith('!'):
                        glow.putpixel(point, skin.getpixel(point))

skin.save(OUT / 'sin_eater.png')
glow.save(OUT / 'sin_eater_glow.png')

# The calmer finish goes on last.
import runpy
runpy.run_path(str(__import__("pathlib").Path(__file__).with_name("soft_shade") / "sin_eater.py"))
