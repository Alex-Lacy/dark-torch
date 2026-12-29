"""Paint the Great Hermit and re-use the original house painters in their original order."""
import math
import random
import sys
from pathlib import Path
from tempfile import TemporaryDirectory

from PIL import Image

sys.dont_write_bytecode = True
import sculpt
from creatures.great_hermit import MADE

# Shared box UVs. Left and right limbs deliberately use the same shell plates.
TILES = [
    (0, 0, 'palm', 16, 26, 20),
    (72, 0, 'red', 34, 15, 28),
    (196, 0, 'shield', 14, 18, 23),
    (270, 0, 'shield', 9, 14, 26),
    (340, 0, 'fold', 26, 21, 19),
    (430, 0, 'stem', 1, 1, 35),
    (0, 46, 'plate', 11, 11, 24),
    (70, 46, 'wet', 24, 24, 10),
    (138, 46, 'fold', 22, 18, 16),
    (214, 46, 'shield', 28, 7, 24),
    (318, 46, 'red', 11, 10, 21),
    (382, 46, 'fold', 19, 15, 16),
    (452, 46, 'palm', 12, 17, 13),
    (0, 81, 'wet', 29, 19, 11),
    (80, 81, 'red', 10, 10, 19),
    (138, 81, 'wet', 20, 21, 8),
    (194, 81, 'fold', 16, 13, 16),
    (258, 81, 'belly', 24, 5, 22),
    (350, 81, 'plate', 8, 8, 18),
    (402, 81, 'wet', 17, 18, 8),
    (452, 81, 'fold', 13, 10, 16),
    (0, 111, 'ridge', 12, 10, 15),
    (54, 111, 'wet', 25, 16, 9),
    (122, 111, 'wet', 14, 16, 8),
    (166, 111, 'fold', 10, 8, 16),
    (218, 111, 'cuff', 12, 13, 10),
    (262, 111, 'palm', 8, 10, 13),
    (304, 111, 'cuff', 13, 13, 9),
    (348, 111, 'wet', 22, 13, 9),
    (410, 111, 'fold', 7, 6, 16),
    (456, 111, 'stem', 3, 18, 3),
    (468, 111, 'wet', 11, 13, 8),
    (0, 136, 'bone', 8, 9, 11),
    (38, 136, 'wet', 19, 11, 9),
    (94, 136, 'black', 14, 12, 7),
    (136, 136, 'wet', 8, 11, 8),
    (168, 136, 'cuff', 12, 10, 8),
    (208, 136, 'bone', 9, 7, 11),
    (248, 136, 'ridge', 9, 9, 8),
    (282, 136, 'plate', 49, 10, 7),
    (394, 136, 'wet', 16, 8, 9),
    (444, 136, 'wet', 5, 9, 8),
    (470, 136, 'ridge', 8, 9, 7),
    (0, 156, 'bone', 4, 4, 12),
    (32, 156, 'ridge', 3, 3, 12),
    (62, 156, 'bone', 5, 4, 11),
    (94, 156, 'wet', 13, 6, 9),
    (138, 156, 'eye', 7, 7, 7),
    (166, 156, 'plate', 45, 8, 6),
    (268, 156, 'bone', 4, 9, 4),
    (284, 156, 'ridge', 5, 8, 5),
    (304, 156, 'red', 8, 6, 7),
    (334, 156, 'point', 6, 7, 6),
    (358, 156, 'bud', 4, 9, 4),
    (374, 156, 'wet', 10, 4, 9),
    (500, 136, 'red', 3, 9, 3),
    (412, 156, 'point', 7, 6, 6),
    (438, 156, 'red', 6, 6, 6),
    (462, 156, 'bone', 4, 4, 8),
    (0, 172, 'plate', 20, 6, 5),
    (486, 156, 'bone', 6, 5, 6),
    (50, 172, 'ridge', 4, 5, 6),
    (70, 172, 'bone', 3, 4, 7),
    (90, 172, 'ridge', 36, 5, 5),
    (172, 172, 'bone', 5, 4, 5),
    (192, 172, 'ridge', 6, 3, 5),
    (214, 172, 'ridge', 32, 4, 4),
    (286, 172, 'point', 4, 3, 5),
    (304, 172, 'bone', 15, 4, 3),
    (340, 172, 'point', 10, 2, 2),
]


def palette(values):
    return [bytes.fromhex(v) for v in values.split()]


RED = palette('301522 551b29 792032 992836 b83838 d54b39 ed7147 ffaa69 ffdba2')
HORN = palette('45212b 713439 925044 b07958 cb9e70 e6c28f f7dfb3 fff3d6 fffbea')
FLESH = palette('4b1c32 793044 a5475a c65d6c dd7d83 ef9990 f8b3a2 ffcfc1 fff4df')
LENS = palette('100f1c 1c1724 38202b 844337 df8736 ffc951 ffe488 fffada ffffff')


def paint(skin, glow):
    rng = random.Random(322)
    for u, v, material, w, h, d in TILES:
        box = dict(uv=(u, v), size=(w, h, d))
        for face in sculpt.FACES:
            left, top, width, height = sculpt.Sculpt.side(box, face)
            light = {'top': 1, 'bottom': -1, 'back': -1}.get(face, 0)
            grain = {(x, y): rng.choice([-1, 0, 0, 0, 1])
                     for x in range(width // 3 + 1) for y in range(height // 2 + 1)}
            for y in range(height):
                for x in range(width):
                    edge = min(x, width-1-x, y, height-1-y)
                    noise = grain[x//3, y//2] + rng.choice([-1, 0, 0, 0, 0, 1])
                    a, b = (x+.5)/width, (y+.5)/height
                    colors, shine = RED, False
                    tone = 4 + light + noise - int(3*b) + (y == 1) + (x == 1)
                    if edge == 0:
                        tone -= 1
                    if material in ('ridge', 'shield', 'palm'):
                        tone += 1
                        # Scalloped bands along the lip, with worn ivory pits.
                        lip = height-y + round(1.5*math.cos(x*.55))
                        if height >= 8 and lip in (2, 3):
                            tone += 2
                        if height >= 10 and (x%9-4)**2+(lip-6)**2 <= 3:
                            colors, tone = HORN, 6+noise
                    elif material in ('plate', 'cuff', 'stem'):
                        length = max(width, height)
                        t = x if width >= height else y
                        end = min(t, length-1-t)
                        if end <= 1:
                            tone = 1
                        elif end in (2, 3) and length >= 9:
                            colors, tone = HORN, 5+noise+light
                        elif width > 14 and y in (1, 2):
                            tone += 2
                        elif material == 'cuff':
                            tone += 1
                    elif material in ('bone', 'point', 'belly'):
                        colors, tone = HORN, tone+2
                        if material == 'point':
                            tone -= int(4*abs(2*a-1))
                    elif material in ('wet', 'fold', 'bud'):
                        colors = FLESH
                        seam = min(x, width-x-1)
                        if face in ('top', 'bottom'):
                            seam = min(y, height-y-1)
                        tone = 3+light+min(3, seam)-int(2*b)+noise
                        if material == 'fold':
                            tone -= 2
                        elif y == 2 + round(math.sin(x*.7)) and x%8 < 5:
                            tone = 8
                        elif x == width//2+round(1.4*math.sin(y*.9)) and b > .45:
                            tone -= 2
                    elif material == 'black':
                        tone = int(x%3 == 0)
                    elif material == 'eye':
                        colors, tone = LENS, 1
                        if face in ('front', 'left', 'right'):
                            radius = (x-3)**2+(y-3)**2
                            if radius <= 8 and not (x == 3 and 2 <= y <= 4):
                                tone, shine = (6 if y >= 3 else 4), True
                            if (x, y) in ((2, 1), (2, 2), (1, 2)):
                                tone, shine = 8, True
                    pixel = tuple(colors[max(0, min(8, tone))])
                    skin.putpixel((left+x, top+y), pixel)
                    if shine:
                        glow.putpixel((left+x, top+y), pixel)


# The original tiles are painted in order to keep the seeded tail, eyes,
# mouthparts and small claw unchanged. Reuse the old pincer space last.
CLAW = [
    (0, 0, 'heart', 16, 22, 20),
    (196, 0, 'cheek', 18, 15, 14),
    (452, 36, 'finger', 10, 10, 19),
    (318, 40, 'back', 12, 15, 13),
    (80, 80, 'lower', 11, 10, 18),
    (412, 168, 'edge', 13, 10, 15),
    (0, 111, 'bridge', 14, 14, 10),
    (340, 176, 'cap', 11, 8, 14),
    (0, 135, 'knuckle', 8, 9, 11),
    (196, 29, 'hooktip', 6, 8, 6),
    (220, 29, 'grit', 6, 5, 6),
    (244, 29, 'stud', 5, 4, 5),
]
OXBLOOD = palette('190f20 2a1222 401324 581528 731929 8b1e2a a52d31 c44a40 e77856')
SHELL = palette('481726 621927 7e202b 962631 aa3035 be3e38 d15341 e97554 f8a979')


def shell_finish(skin):
    legs = {(49, 10, 7), (45, 8, 6), (20, 6, 5), (36, 5, 5), (32, 4, 4)}
    plates = [(u, v, m, w, h, d) for u, v, m, w, h, d in TILES
              if (w, h, d) in legs or m == 'cuff' or (u, v) in
              {(72, 0), (270, 0), (214, 46), (248, 136), (470, 136), (0, 46)}]
    for u, v, m, w, h, d in plates + CLAW:
        is_claw = (u, v, m, w, h, d) in CLAW or (u, v) in {(0, 46), (304, 111)}
        for face in sculpt.FACES:
            left, top, width, height = sculpt.Sculpt.side(dict(uv=(u, v), size=(w, h, d)), face)
            side = face in ('left', 'right', 'front', 'back')
            for y in range(height):
                for x in range(width):
                    colors = OXBLOOD if is_claw else SHELL
                    tone = 4
                    if is_claw:
                        tone = {'back': 1, 'heart': 3, 'cheek': 5, 'bridge': 4,
                                'edge': 3, 'cap': 4, 'finger': 5, 'lower': 4,
                                'knuckle': 5, 'plate': 2, 'cuff': 1}.get(m, 4)
                        if m in ('grit', 'stud', 'hooktip'):
                            colors, tone = HORN, 6
                        elif m == 'knuckle':
                            # Ivory grows back from the point in uneven steps.
                            z = {'left': x, 'right': d-1-x, 'front': 0, 'back': d}.get(face, y)
                            if z < 6 + (y//3 if side else x//3):
                                colors, tone = HORN, 5
                        elif m in ('heart', 'cheek', 'finger', 'lower') and side:
                            z = {'left': x, 'right': d-1-x, 'front': 0, 'back': d}[face]
                            tone -= int(z >= d*.68) + int(z >= d*.88)
                    elif m == 'cuff':
                        tone = 3
                    elif m == 'ridge':
                        tone = 5
                    if side:
                        bottom = height-1-y
                        tone += 2 if y == 0 else 1 if y == 1 else 0
                        if m == 'cuff':
                            chip = (0, 0, 1, 2, 1, 1, 0, 0, 1, 0, 2, 1)[x % 12]
                            if bottom <= chip:
                                tone -= 2
                        elif bottom < max(1, height//4):
                            tone -= 1 + int(bottom == 0)
                        if m == 'plate' and width >= 20 and y == 2:
                            tone += 1
                        if m in ('cheek', 'shield', 'heart', 'cuff') and width >= 9:
                            row = height//3 + (abs(x-width//2)//4 if m == 'cheek' else 0)
                            if x % 5 in (2, 3) and x < width-1:
                                if y == row:
                                    tone += 2
                                elif y == row+1:
                                    tone -= 1
                    else:
                        tone += 1 if face == 'top' else -1
                    skin.putpixel((left+x, top+y), tuple(colors[max(0, min(8, tone))]))


def draw(model, folder):
    # Keep the seeded noise stream for the architecture, then relocate its UVs.
    model.draw()
    width = 1024 if model.path.endswith('bathhouse') else 512
    sheets = [Image.new('RGBA', (width, width)) for _ in range(2)]
    paint(*sheets)
    shell_finish(sheets[0])
    paths = [model.path + suffix for suffix in ('.png', '_glow.png')]
    originals = [Image.open(sculpt.ART / path) for path in paths]
    houses = list(model.parts.values())[list(model.parts).index('hook')+1:]
    boxes = [box for part in houses for box in part['boxes']]
    shelves = []
    for box in sorted(boxes, key=lambda b: -sum(b['size'][1:])):
        w, h, d = box['size']
        u, v = box['uv']
        wide, tall = 2*(w+d), h+d
        for row in shelves:
            if row[2]+wide <= width and row[1] >= tall:
                break
        else:
            row = [200+sum(s[1] for s in shelves), tall, 0]
            shelves.append(row)
        assert row[0]+tall <= width
        for sheet, old in zip(sheets, originals):
            sheet.paste(old.crop((u, v, u+wide, v+tall)), (row[2], row[0]))
        row[2] += wide
    for sheet, path in zip(sheets, paths):
        sheet.save(folder / path)


if __name__ == '__main__':
    destination = sculpt.ART
    with TemporaryDirectory() as temp:
        sculpt.ART = Path(temp)
        for hermit in MADE:
            draw(hermit, destination)
