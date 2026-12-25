"""Paint the Executioner atlas. Matching cuts of the same material share UVs."""
from pathlib import Path
from random import Random
from PIL import Image

# Material, dimensions and atlas origin
PANELS = [
    ('blade', 3, 6, 32, 0, 0),
    ('hot', 4, 3, 35, 70, 0),
    ('coat', 20, 23, 14, 148, 0),
    ('steel', 2, 2, 34, 148, 37),
    ('grip', 4, 4, 30, 0, 38),
    ('stone', 29, 16, 17, 0, 72),
    ('hood', 17, 17, 16, 92, 73),
    ('stone', 11, 21, 12, 158, 73),
    ('hot', 2, 2, 30, 0, 105),
    ('stone', 10, 20, 11, 204, 73),
    ('coat', 6, 15, 15, 204, 104),
    ('coat', 11, 17, 12, 64, 106),
    ('blade', 5, 10, 18, 110, 106),
    ('hood', 32, 8, 19, 110, 134),
    ('boot', 10, 17, 10, 212, 134),
    ('rope', 23, 5, 20, 0, 137),
    ('hood', 14, 10, 15, 86, 161),
    ('iron', 10, 13, 12, 144, 161),
    ('blade', 7, 13, 12, 188, 161),
    ('belt', 23, 7, 17, 0, 162),
    ('boot', 11, 8, 16, 0, 186),
    ('fire', 4, 19, 4, 226, 161),
    ('iron', 12, 10, 13, 54, 186),
    ('tabard', 11, 20, 2, 226, 184),
    ('strap', 4, 19, 2, 104, 186),
    ('hood', 4, 14, 5, 116, 186),
    ('fire', 4, 15, 4, 134, 186),
    ('sole', 12, 2, 17, 150, 186),
    ('belt', 12, 6, 12, 116, 205),
    ('rope', 13, 3, 14, 164, 205),
    ('gold', 13, 3, 14, 54, 209),
    ('blade', 4, 7, 10, 218, 206),
    ('hood', 13, 4, 12, 0, 210),
    ('stone', 10, 8, 8, 164, 222),
    ('gold', 11, 8, 8, 108, 223),
    ('fire', 4, 11, 4, 200, 222),
    ('void', 12, 11, 3, 216, 223),
    ('fire', 4, 10, 4, 146, 223),
    ('seal', 8, 9, 4, 0, 226),
    ('hood', 9, 3, 9, 24, 226),
    ('fire', 4, 8, 4, 60, 226),
    ('boot', 4, 5, 7, 76, 226),
    ('seal', 12, 6, 6, 200, 237),
    ('gold', 4, 6, 4, 146, 237),
    ('gold', 6, 6, 4, 236, 237),
    ('gold', 7, 6, 3, 24, 238),
    ('hood', 18, 5, 4, 44, 238),
    ('finger', 3, 5, 4, 88, 238),
    ('rope', 2, 4, 2, 162, 238),
]

COLORS = {
    'hood': '921e20', 'coat': '35292a', 'stone': '76655c',
    'boot': '442a23', 'finger': '68564a', 'belt': '552c1c',
    'rope': 'bd8650', 'gold': 'da8e38', 'iron': '494449',
    'grip': '743822', 'seal': '962318', 'blade': '57575b',
    'steel': 'efe2bd', 'hot': 'ff5109', 'fire': 'ff740a',
    'strap': '472019', 'tabard': '781b1a', 'void': '130f10',
    'sole': '211b1c',
}
rng = Random(518)
skin = Image.new('RGBA', (256, 256))
glow = skin.copy()


def face(m, u, v, w, h):
    grain = {}
    for y in range(h):
        for x in range(w):
            color = COLORS[m]
            lit = False
            dx, dy = min(x, w-1-x), min(y, h-1-y)
            grain.setdefault((x//2, y//2), rng.uniform(-.12, .12))
            shade = .98 + grain[x//2, y//2] + rng.uniform(-.075, .075)
            if m in ('coat', 'hood', 'tabard'):
                shade += (.12, -.12, -.18, .06, .08)[x % 5] - .22*y/h
                if y == h-1 or dx == 0:
                    shade *= .65
                if m == 'tabard' and (dx == 1 or abs(x-5)+abs(y-9) == 4 or x == 5 and y < 16):
                    color = 'edb15a'
                if m == 'hood' and y == h-2 and x % 3 == 1:
                    color = 'cf7545'
            elif m in ('gold', 'iron', 'belt', 'strap', 'blade', 'steel'):
                shade += .35 if y == 0 else -.4 if min(dx, dy) == 0 else .05
                if dx == dy == 1 and m != 'blade':
                    color = 'ffe29b'
                if m == 'blade':
                    shade += .35*y/h + (.23 if (x+y) % 11 < 2 else 0)
                    if dy == 2 and dx > 2:
                        color = '30272a'
            elif m in ('rope', 'grip'):
                shade += (.32, .08, -.12, -.4)[(x+y) % 4]
            elif m in ('stone', 'finger'):
                shade -= .32*y/h
                if (x + y//3) % 7 == 1 and y % 9 < 5:
                    shade *= .56
                if m == 'finger' and y in (2, 4):
                    shade *= .5
            elif m == 'void' and w == 12:
                if x in (3, 5, 6, 8) and abs(y-5) <= (4 if x in (5, 6) else 2):
                    color, lit = ('ffdc81' if y in (4, 5) else 'ed560e'), True
            elif m == 'seal':
                if abs(2*x-w+1)+abs(2*y-h+1) in (w-2, w-1, w):
                    color = 'ffbd54'
                if dx >= w//2-1 and dy >= h//2-1:
                    color, lit = 'fff1aa', True
            elif m in ('hot', 'fire'):
                lit = True
                level = y/h + rng.uniform(-.16, .16)
                color = 'fff6ae' if level > .57 else 'ff890b' if level > .22 else 'f13107'
            rgb = tuple(min(255, int(c*shade)) for c in bytes.fromhex(color))
            skin.putpixel((u+x, v+y), rgb)
            if lit:
                glow.putpixel((u+x, v+y), rgb)


for material, width, height, depth, left, top in PANELS:
    for i in range(2):
        face(material, left+depth+i*width, top, width, depth)
    for span in (depth, width, depth, width):
        face(material, left, top+depth, span, height)
        left += span

out = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/gevurah'
skin.save(out / 'executioner.png')
glow.save(out / 'executioner_glow.png')
