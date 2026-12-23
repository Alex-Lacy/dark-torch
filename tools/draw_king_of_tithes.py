"""Paint the king's UV nets. Matching material and dimensions share a net."""
from pathlib import Path
from random import Random
import re

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / 'src/main'
OUT = ROOT / 'resources/assets/darktorch/textures/entity/chesed'
MODEL = ROOT / 'java/darktorch/client/KingOfTithesModel.java'
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)
rng = Random(10)
colors = dict(zip('0123456789abcdefghijk',
                  '091523 102339 183551 244967 356386 5484a0 78a5ba 9ec5d2 c5dfe2 f2ffff '
                  '543824 956337 c39350 e6bd74 f7da95 fff2c2 135778 239ec2 62deef b1faff ffffff'.split()))


def pattern(m, x, y, w, h, front, side):
    edge = min(x, w-1-x)
    rim = min(y, h-1-y)
    noise = rng.choice([0, 0, 0, 1, -1])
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
            return 'jk'[(edge == 5)] if y == 8 and edge >= 3 else '0'
        if y == 9 and edge == 4:
            return 'h'
        if y == 12 and edge >= 6:
            return '0'
    if m in ('face', 'skin', 'nose'):
        return str(3 + (y < h-2) + noise + (edge > 1))
    if m in ('beard', 'hair', 'brow'):
        return str(4 + (x % 3 != 0) * 2 + (y % 4 == 1) + noise + (m == 'brow'))
    if m == 'pectoral':
        if not edge or not rim:
            return 'ed'[y > 6]
        if y % 3 == 0 or x in (1, 4, 7, 10):
            return 'b'
        return ('igh' if y % 3 == 1 else 'hg3')[x % 3]
    if m == 'rain':
        return ' ' if y > h - 1 - (x*3+w) % 4 or rng.random() < .14 else str(4 + noise + y*3//h)
    if m in ('cloud', 'mist'):
        roll = (x//2 + (x//4)**2) % 3
        return str(max(1, min(9, (8 if m == 'mist' else 6) - 4*y//h + noise + (roll == y % 4))))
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
    if m == 'skirt' and abs(y-8) + abs(edge-2) == 3:
        return '6'
    return str(max(0, 2 + noise + (edge % 5 == 2) - (edge % 5 == 0)))


def face(m, u, v, w, h, front=False, side=True):
    for y in range(h):
        for x in range(w):
            code = pattern(m, x, y, w, h, front, side)
            if code == ' ':
                continue
            rgb = bytes.fromhex(colors[code])
            skin.putpixel((u+x, v+y), (*rgb, 255))
            if code in 'ijk':
                glow.putpixel((u+x, v+y), (*rgb, 255))


seen = set()
for u, v, args, material in re.findall(r'texOffs\((\d+), (\d+)\).addBox\((.*?)\),? // (\w+)', MODEL.read_text()):
    u, v = int(u), int(v)
    if (u, v) in seen:
        continue
    seen.add((u, v))
    w, h, d = [int(n.strip(' F')) for n in args.split(',')[3:]]
    for i in range(2):
        face(material, u+d+i*w, v, w, d, side=False)
    for i, width in enumerate((d, w, d, w)):
        face(material, u, v+d, width, h, front=i == 1)
        u += width

OUT.mkdir(parents=True, exist_ok=True)
skin.save(OUT / 'king_of_tithes.png')
glow.save(OUT / 'king_of_tithes_glow.png')
