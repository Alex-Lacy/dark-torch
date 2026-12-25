"""Paint the Bailiff skin and emissive overlay. UV origins match BailiffModel."""
from pathlib import Path
from random import Random

from PIL import Image


# Material, width, height, depth, u, v
BOXES = [
    ('coat', 10, 5, 7, 0, 0),
    ('wood', 11, 2, 8, 34, 0),
    ('gold', 3, 3, 1, 72, 0),
    ('coat', 9, 11, 6, 80, 0),
    ('red', 12, 4, 8, 110, 0),
    ('dark', 10, 2, 7, 150, 0),
    ('paper', 4, 8, 1, 184, 0),
    ('seal', 3, 3, 1, 194, 0),
    ('red', 3, 9, 1, 202, 0),
    ('coat', 11, 18, 2, 210, 0),
    ('red', 4, 20, 1, 236, 0),
    ('dark', 7, 9, 6, 0, 21),
    ('face', 6, 7, 1, 26, 21),
    ('gold', 1, 3, 1, 40, 21),
    ('dark', 11, 1, 9, 44, 21),
    ('red', 8, 2, 7, 84, 21),
    ('gold', 1, 6, 2, 114, 21),
    ('gold', 9, 1, 8, 120, 21),
    ('coat', 5, 7, 6, 154, 21),
    ('red', 4, 6, 1, 176, 21),
    ('dark', 4, 5, 4, 186, 21),
    ('iron', 5, 2, 5, 202, 21),
    ('dark', 5, 3, 8, 222, 21),
    ('iron', 5, 2, 2, 0, 36),
    ('coat', 4, 8, 4, 14, 36),
    ('red', 6, 4, 6, 30, 36),
    ('gold', 5, 1, 5, 54, 36),
    ('iron', 5, 3, 5, 74, 36),
    ('iron', 4, 4, 4, 94, 36),
    ('dark', 2, 2, 3, 110, 36),
    ('wood', 2, 2, 18, 120, 36),
    ('gold', 3, 3, 2, 160, 36),
    ('dark', 4, 4, 9, 170, 36),
    ('iron', 5, 5, 2, 196, 36),
    ('iron', 5, 3, 3, 210, 36),
    ('fire', 2, 1, 1, 226, 36),
    ('iron', 1, 3, 1, 232, 36),
    ('iron', 4, 1, 1, 236, 36),
    ('iron', 1, 1, 3, 246, 36),
    ('iron', 1, 4, 1, 0, 56),
    ('iron', 6, 2, 5, 4, 56),
    ('gold', 5, 3, 2, 26, 56),
    ('fire', 3, 2, 3, 40, 56),
    ('spike', 1, 5, 1, 52, 56),
    ('gold', 5, 1, 1, 56, 56),
    ('iron', 2, 2, 4, 68, 56),
    ('silver', 1, 2, 3, 80, 56),
    ('silver', 1, 2, 4, 88, 56),
    ('dark', 4, 14, 4, 98, 56),
    ('iron', 6, 3, 6, 114, 56),
    ('iron', 8, 2, 8, 138, 56),
    ('iron', 6, 5, 2, 170, 56),
    ('gold', 5, 2, 3, 186, 56),
    ('fire', 3, 3, 2, 202, 56),
    ('spike', 1, 1, 5, 212, 56),
    ('iron', 2, 4, 2, 224, 56),
    ('silver', 1, 3, 2, 232, 56),
    ('silver', 1, 4, 2, 238, 56),
]

PALETTE = {
    'coat': '141618 232529 313235 45413d 675344',
    'dark': '101215 222629 343c40 545952 88755a',
    'iron': '251f1d 443d38 68675d 989584 d5bd8f',
    'silver': '322926 655c52 989586 cec4a7 fde5b1',
    'red': '260f10 501515 85221a b73a1a ec7026',
    'gold': '411e13 80411c b5732d e0a54c ffd588',
    'paper': '422a1e 705339 ab8652 d5ad71 f4d697',
    'seal': '63170d a72c10 e95613 ff9826 ffe88c',
    'face': '0e0f10 1a1c1c 37322a 795636 c98332',
    'wood': '211615 44291e 643926 8c5733 c78341',
    'fire': 'd33b0c f86a0a ff981b ffca41 fff6af',
    'spike': 'e6570b ff8913 ffc034 fff294 fffff1',
}
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)
rng = Random(42)


def face(u, v, w, h, mat, side):
    for y in range(h):
        for x in range(w):
            edge = x in (0, w - 1)
            lit = mat in ('fire', 'spike')
            tone = 2 + (side == 'top') - (side == 'bottom')
            tone += rng.choice([-1, 0, 0, 0, 0, 1])
            if mat in ('red', 'coat'):
                tone += (x % 4 == 1) - edge - (y < 2)
                if y == h - 2 and h >= 6:
                    tone = 3
                if y == h - 1 and h >= 6:
                    tone = 0
            elif mat == 'paper':
                tone = 3 if edge else rng.choice([0, 1, 3])
            elif mat == 'face' and w == 6:
                tone = 2 if edge else 0
                if y == 1 or (x in (1, 4) and y in (2, 3, 4, 5)):
                    tone = 4 if y == 1 else 3
                    lit = True
                if x in (2, 3) and y == 1:
                    tone = 2
            elif mat == 'spike':
                tone = 4 - min(4, y)
            elif mat == 'seal':
                tone = 4 if x == y == 1 else 1 + edge
                lit = True
            else:
                tone += (y == 0) - (y == h - 1 and h > 1) + (x == 0)
                if w >= 5 and h >= 3 and edge and y == 1:
                    tone = 4
            color = PALETTE[mat].split()[max(0, min(4, tone))]
            skin.putpixel((u + x, v + y), tuple(bytes.fromhex(color)) + (255,))
            if lit:
                glow.putpixel((u + x, v + y), skin.getpixel((u + x, v + y)))


for material, width, height, depth, left, top in BOXES:
    face(left + depth, top, width, depth, material, 'top')
    face(left + depth + width, top, width, depth, material, 'bottom')
    for span in (depth, width, depth, width):
        face(left, top + depth, span, height, material, 'wall')
        left += span

folder = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/gevurah'
skin.save(folder / 'bailiff.png')
glow.save(folder / 'bailiff_glow.png')
