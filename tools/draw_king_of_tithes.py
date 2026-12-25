"""Paint the king's UV nets: him in his storm, him once it has gone out of him, and a cloud of his turned to gold. Matching material and dimensions share a net."""
from pathlib import Path
from random import Random
import re

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / 'src/main'
OUT = ROOT / 'resources/assets/darktorch/textures/entity/chesed'
colors = dict(zip('0123456789abcdefghijklmn',
                  '091523 102339 183551 244967 356386 5484a0 78a5ba 9ec5d2 c5dfe2 f2ffff '
                  '543824 956337 c39350 e6bd74 f7da95 fff2c2 135778 239ec2 62deef b1faff ffffff fffbe0 ffd766 ffb93a'.split()))


# how solid each part of the storm is, out of 255
THIN = {'mist': 150, 'cloud': 190, 'vapor': 130, 'squall': 150, 'rain': 150}


def pattern(m, x, y, w, h, front, side):
    edge = min(x, w-1-x)
    rim = min(y, h-1-y)
    noise = rng.choice([0, 0, 0, 1, -1])
    if m == 'blaze':
        return 'l' if edge and y > 1 else 'm'
    if m == 'ray':
        return 'm' if x == 2 else 'n' if edge == 1 and y > 3 else ' '
    if m == 'wet':
        # soaked cloth: it hangs in long dark folds, and the water on the ridges catches the light
        fold = (x * 5 + w) % 7
        if front and edge == 0:
            return 'b'
        return '7' if fold == 2 and (y + x * 3) % 9 < 5 else '5' if fold == 2 else str((1, 2, 4, 3, 2, 1, 1)[fold])
    if m == 'cling':
        if not side:
            return '2'
        if edge < 1:
            return 'c'
        return '6' if x % 4 == 1 and (y * 2 + x * 5) % 13 < 8 else str((1, 3, 2, 1)[x % 4])
    if m == 'drip':
        return ' ' if x % 2 or y > h - 2 - (x * 5 + w) % 8 else '6785'[(y + x) % 4]
    if m in ('gold', 'band', 'spire', 'belt', 'shaft'):
        if m == 'band' and rim > 0:
            return 'd2i2d'[x % 5] if rim == 2 else 'c343c'[x % 5]
        if m == 'spire' and edge and 1 < y < h-1:
            return 'h' if y == 2 else '3'
        if m == 'belt' and rim > 0:
            return 'db23b'[x % 5]
        return 'bcdef'[max(0, min(4, 2 + noise + (y == 0) - (y == h-1) + (x % 4 == 1) - (edge == 0)))]
    if m in ('gem', 'core', 'bolt', 'ice', 'drop'):
        if m in ('gem', 'core') and min(edge, rim) == 0:
            return 'e' if y == 0 else 'b'
        if m == 'drop':
            return '875'[y % 3]
        return 'hijk'[min(3, edge + (y % 3 == 0) + (m in ('core', 'bolt')))]
    if m == 'face' and front:
        if 5 <= y <= 8 and 1 <= edge <= 6:
            return 'jk'[edge == 5] if y == 8 and edge >= 3 else '0'
        if y in (9, 10, 11) and edge == 3:
            return 'fed'[y-9]
        if y == 11 and edge >= 6:
            return '0'
        return '12345543'[edge] if y < 11 else '2'
    if m == 'nose':
        return '345'[edge + (y == 1)] if y < 4 else '1'
    if m == 'tithe':
        if edge == 0 and rim == 0 and not side:
            return ' '
        return 'k' if abs(x - (2 + y % 2)) == 0 else 'fed'[min(2, edge)]
    if m in ('skin', 'digits'):
        if m == 'digits' and x % 2 and w == 7:
            return '1'
        return str(3 + (y < h-2) + noise + (edge > 1))
    if m == 'beard' and w == 12 and front and y < 2:
        return '887610'[edge] if y == 0 else '678865'[edge]
    if m in ('beard', 'hair', 'brow'):
        return str(min(9, 6 + (x % 3 != 0) * 2 + (y % 4 == 1) + noise + (m == 'brow')))
    if m == 'pectoral':
        if not edge or not rim:
            return 'ed'[y > 6]
        if y % 3 == 0 or x in (1, 4, 7, 10):
            return 'b'
        return ('igh' if y % 3 == 1 else 'hg3')[x % 3]
    if m == 'rain':
        return ' ' if y > h - 1 - (x*3+w) % 4 or rng.random() < .14 else str(4 + noise + y*3//h)
    if m == 'flash':
        if not side or w != 9:
            return ' '
        # A broken fork of lightning, bright at the trunk and cold at the tip.
        if not front:
            x = w-1-x
        path = [2, 3, 3, 4, 5, 4, 3, 2, 3, 4, 5, 6, 5, 4, 4, 5, 6, 7, 7, 8]
        if x == path[y]:
            return 'j' if y < 12 else 'i'
        if (4 <= y <= 8 and x == y) or (y < 6 and x == path[y]+1):
            return 'i'
        return ' '
    if m in ('downpour', 'squall', 'shreds'):
        if not side:
            return ' '
        run = (x*7 + w*3) % 11
        if m == 'shreds' and y < 12 + run//2:
            return str(2 + noise + (x % 4 == 1) + y//5)
        if y > h-1-run//2 or (y + run) % 7 == 0 or x % 4 == 1:
            return ' '
        return '345678'[min(5, (x*5 % 4) + (y+run) % 3)]
    if m == 'folds':
        if y > 5 + edge:
            return str(min(7, 2 + y//4 + noise))
        return 'c' if edge == 1 and y < 7 else '12332'[x % 5]
    if m in ('cloud', 'mist', 'vapor'):
        roll = (x//3 + (x//5)**2) % 3
        level = {'mist': 8, 'cloud': 6, 'vapor': 5}[m]
        # torn edges, so that no cloud ends in a straight line
        torn = min(edge, rim), max(edge, rim)
        if rng.random() < (.9 if torn[1] < 2 and torn[0] == 0 else .4 if torn[0] == 0 else .06 if torn[0] == 1 else 0):
            return ' '
        if not side:
            return str(min(9, level + noise))
        ridge = (y*5 + roll*2)//h
        return str(max(1, min(9, level - ridge + (ridge == 1) + noise//2)))
    if m == 'stole':
        return 'd' if not edge else 'gfe3'[y % 4]
    if m == 'yoke':
        if not rim:
            return 'e' if not y else 'c'
        return ('b35d53b' if rim == 1 else 'd58g85d')[x % 7]
    if m == 'boot':
        return 'c' if y == 5 else '1123'[max(0, noise+1)]
    if m == 'cape' and side:
        if edge < 2:
            return 'bd'[edge]
        if abs(2*edge-13) + abs(2*y-14) in (7, 9):
            return 'd'
        if 4 <= y <= 10 and edge >= 10-abs(y-7)//2:
            return '7'
    return str(max(0, 2 + noise + (edge % 5 == 2) - (edge % 5 == 0)))


def face(m, u, v, w, h, front=False, side=True):
    for y in range(h):
        for x in range(w):
            code = pattern(m, x, y, w, h, front, side)
            if code == ' ':
                continue
            rgb = bytes.fromhex(colors[code])
            solid = round((y + 1) / h * (150 if code == 'm' else 80)) if m == 'ray' else THIN.get(m, 255)
            skin.putpixel((u+x, v+y), (*rgb, solid))
            if code in 'ijklmn':
                glow.putpixel((u+x, v+y), (*rgb, solid if m == 'ray' else 255))


def draw(model, name):
    global skin, glow, rng
    skin, glow, rng = Image.new('RGBA', (256, 256)), Image.new('RGBA', (256, 256)), Random(10)
    seen = set()
    for u, v, args, material in re.findall(r'texOffs\((\d+), (\d+)\).addBox\((.*?)\)[,;)]* // (\w+)', (ROOT / f'java/darktorch/client/{model}.java').read_text()):
        u, v = int(u), int(v)
        if (u, v) in seen or material == 'tongue':  # (the tip of a flame is cut from the flame)
            continue
        seen.add((u, v))
        w, h, d = [int(n.strip(' F')) for n in args.split(',')[3:6]]
        for i in range(2):
            face(material, u+d+i*w, v, w, d, side=False)
        for i, width in enumerate((d, w, d, w)):
            face(material, u, v+d, width, h, front=i == 1)
            u += width
    OUT.mkdir(parents=True, exist_ok=True)
    skin.save(OUT / f'{name}.png')
    glow.save(OUT / f'{name}_glow.png')


draw('KingOfTithesThinModel', 'king_of_tithes_thin')
draw('KingOfTithesModel', 'king_of_tithes')
# The cloud he turns to gold over someone's head: the same sheet, from oil-brown in its folds to white gold on top.
gold = [bytes.fromhex(c) for c in '5a3410 8a5518 bd7f24 e3a63a f6c95c ffe596 fff7d8'.split()]
skin.putdata([(*gold[min(6, (r*2 + g*5 + b) // 8 * 7 // 256)], min(255, a + 50) if a else 0) for r, g, b, a in skin.getdata()])
skin.save(OUT / 'king_of_tithes_gold.png')
