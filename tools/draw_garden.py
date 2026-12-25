#!/usr/bin/env python3
"""Draws what Paradise is made of: its turf and loam, the sand and light of its spring, marble that looks like water, the first saplings, the hive, and three sorts of fruit."""
import colorsys
import math
import random
from pathlib import Path
from PIL import Image
from draw_vintage import grid, rgb

T = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/block/abyss'


def ramp(name, colours):
    """One of our own textures again in other colours, dark to light, with its grain kept."""
    im = Image.open(T / f'{name}.png').convert('RGB')
    tones = sorted({sum(im.getpixel((x, y))) for x in range(16) for y in range(16)})
    out = Image.new('RGBA', (16, 16))
    for x in range(16):
        for y in range(16):
            k = tones.index(sum(im.getpixel((x, y)))) / max(1, len(tones) - 1)
            out.putpixel((x, y), rgb(colours[min(len(colours) - 1, int(k * len(colours)))]))
    return out


GRASS = ['3f7a2f', '4b8c36', '58a03f', '66b04a', '7cc25a', '9ad673']
LOAM = ['3e2a1c', '49321f', '553b25', '61452c', '6f5134']


def side(top, under):
    """Turf hanging ragged over the loam."""
    r = random.Random(4)
    out = under.copy()
    for x in range(16):
        deep = r.choice((2, 3, 3, 4, 5))
        for y in range(deep):
            out.putpixel((x, y), top.getpixel((x, y)))
        out.putpixel((x, deep), rgb('33511f' if r.random() < 0.6 else '3f7a2f'))
    return out


def clear():
    """Pale at the edges of the light and blue in the middle of it, in long level ripples: anyone would say water."""
    out = Image.new('RGBA', (16, 16))
    tones = ['4f86cf', '5b94da', '69a3e4', '7db4ec', '9fcbf4', 'd6ecfc']
    for x in range(16):
        for y in range(16):
            w = math.sin((x + 2.2 * math.sin(y * math.pi / 4)) * math.pi / 8) + 0.8 * math.sin((y * 2 + 1.4 * math.sin(x * math.pi / 8)) * math.pi / 8)
            out.putpixel((x, y), rgb(tones[max(0, min(5, int((w + 1.8) / 3.6 * 6)))]))
    # One vein, for whoever looks twice.
    for x, y in ((3, 10), (4, 10), (5, 11), (6, 11), (7, 12), (8, 12), (9, 12), (10, 13)):
        out.putpixel((x, y), rgb('b9c4d6'))
    return out


def light(edge, middle):
    out = Image.new('RGBA', (16, 16))
    r = random.Random(9)
    a, b = rgb(edge), rgb(middle)
    for x in range(16):
        for y in range(16):
            k = 0.5 + 0.25 * math.sin(x * math.pi / 4 + math.sin(y * math.pi / 8) * 2) + 0.25 * math.sin(y * math.pi / 8 + 1) + r.uniform(-0.06, 0.06)
            k = round(max(0, min(1, k)) * 4) / 4
            out.putpixel((x, y), tuple(int(a[i] + (b[i] - a[i]) * k) for i in range(3)) + (255,))
    return out


SHOOT = """
................
................
.......gG.......
......gGhg......
...gg.gGGg......
..gGhg.gg..gg...
..gGGgg.t.gGhg..
...ggGt.t.gGGg..
.....gtt.tggg...
.......ttt......
..gG....t...gg..
.gGhgg..t.ggGhg.
..ggGtt.ttgGGg..
......tttt.gg...
.......tT.......
.......tTt......
""".split()
FRUIT = """
.......l........
......ll........
......t.........
......t..gg.....
....t.t.gGg.....
...dmtmd.g......
..dmhmmmdt......
..dhHmmmd.t.....
..dmhmmkd.dtd...
..dmmmmkddmmmd..
...dmkkddmhmmkd.
....ddd.dhHmmkd.
........dmhmmkd.
........dmmmkkd.
.........dmkkd..
..........ddd...
""".split()
SORTS = {'garden_fruit_red': {'d': '6e1420', 'm': 'b8252f', 'k': '8f1a28', 'h': 'dd4a48', 'H': 'ffc2ac'},
         'garden_fruit_yellow': {'d': '8a6a18', 'm': 'e2bd3c', 'k': 'bd922a', 'h': 'f6dd70', 'H': 'fffbd0'},
         'garden_fruit_fig': {'d': '24142e', 'm': '56305f', 'k': '3c2146', 'h': '7e5386', 'H': 'c3a0c4'}}
HIVE = """
aabbbabbbbabbbaa
acccccccccccccca
bdddddddddddddcb
bccccbccccbcccca
aabbbabbabbabbaa
acccccccccccccca
bdddddkkkkddddcb
bcccckkkkkkcccca
aabbbkkooKkabbaa
acccckkoOokcccca
bddddkkkkkkdddcb
bcccccbohbcccccb
aabbabbohabbabba
accccccohcccccca
bddddddhHddddddb
aabbbabbhbabbbaa
""".split()

if __name__ == '__main__':
    turf, loam = ramp('citrine_turf', GRASS), ramp('black_earth', LOAM)
    turf.save(T / 'garden_turf.png')
    loam.save(T / 'garden_loam.png')
    side(turf, loam).save(T / 'garden_turf_side.png')
    ramp('russet_sand', ['c9a552', 'd8b663', 'e4c676', 'eed58c', 'f8e6ab']).save(T / 'gold_sand.png')
    clear().save(T / 'clear_marble.png')
    light('d9e9ff', 'ffffff').save(T / 'spring_eye.png')
    light('ffe9b8', 'fffdf2').save(T / 'garden_light.png')
    grid(SHOOT, {'g': '4c8f3a', 'G': '6fb84f', 'h': 'b6e58a', 't': '6b4a2b', 'T': '8a6238'}).save(T / 'first_shoot.png')
    for name, key in SORTS.items():
        grid(FRUIT, {'t': '5a3d22', 'g': '4c8f3a', 'G': '7cc25a', 'l': '3f7a2f', **key}).save(T / f'{name}.png')
    comb = {'a': '9a6a1e', 'b': '7d5316', 'c': 'd9a43a', 'd': 'efc35c', 'k': '3b230c', 'K': '3b230c', 'o': 'f0a81e', 'O': 'ffd86a', 'h': 'ffc23a', 'H': 'fff0b0'}
    grid(HIVE, comb).save(T / 'garden_hive_front.png')
    grid([row if y not in range(6, 16) else HIVE[y % 5 if y % 5 else 5] for y, row in enumerate(HIVE)], comb).save(T / 'garden_hive_side.png')
