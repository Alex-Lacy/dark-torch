"""
Draws Chesed's traps and its oil. Its beasts have scripts of their own.
Run from the repository: python3 tools/draw_chesed_life.py
"""
import math, random
from pathlib import Path
from PIL import Image

TEX = Path('src/main/resources/assets/darktorch/textures')
AMBER = [(92, 48, 12), (150, 84, 20), (206, 132, 36), (240, 184, 78), (255, 232, 160)]
OIL = [(96, 58, 14), (158, 104, 28), (212, 154, 48), (244, 204, 96), (255, 240, 178)]
PLUME = [(38, 50, 66), (62, 78, 98), (92, 110, 132), (128, 148, 168), (184, 202, 216)]
SPARK = [(48, 78, 130), (92, 140, 206), (156, 204, 246), (226, 244, 255)]
CLEAR = (0, 0, 0, 0)


def save(im, where):
    (TEX / where).parent.mkdir(parents=True, exist_ok=True)
    im.save(TEX / where)


def runs(size, colours, seed, weights, upright=False, lens=(2, 3, 4, 6)):
    r, im = random.Random(seed), Image.new('RGBA', size)
    w, h = size if not upright else size[::-1]
    for y in range(h):
        x = -r.randrange(3)
        while x < w:
            n, c = r.choice(lens), r.choices(range(len(colours)), weights)[0]
            for k in range(max(0, x), min(w, x + n)): im.putpixel((k, y) if not upright else (y, k), colours[c] + (255,))
            x += n
    return im


# ---- Blocks ----

# Crystal in facets: each run leans the same way, bright on one side of a crack and dark on the other.
r = random.Random(4)
node = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        k = (x * 2 + y + (3 if (x + y // 3) % 7 < 3 else 0)) % 11
        node.putpixel((x, y), AMBER[4 if k == 0 else 3 if k < 3 else 2 if k < 7 else 1 if k < 10 else 0] + (255,))
save(node, 'block/abyss/chashmal_node.png')
lit = Image.new('RGBA', (16, 16), CLEAR)
for y in range(16):
    for x in range(16):
        if (x * 2 + y + (3 if (x + y // 3) % 7 < 3 else 0)) % 11 < 2: lit.putpixel((x, y), AMBER[4] + (255,))
save(lit, 'block/abyss/chashmal_node_glow.png')

# The root in the bottom of a lotus pool: pale cords wound together, blue where the light comes out.
heart = runs((16, 16), [(26, 34, 48), (40, 54, 74), (62, 84, 112), (88, 118, 150)], 9, (30, 40, 22, 8), lens=(3, 4, 5, 7))
for a in range(0, 360, 6):
    for d, c in ((5.4, (126, 160, 196)), (2.6, (150, 196, 240))):
        q = d + math.sin(math.radians(a * 5)) * 0.8
        heart.putpixel((int(8 + math.cos(math.radians(a)) * q), int(8 + math.sin(math.radians(a)) * q)), c + (255,))
heart.putpixel((7, 7), (232, 246, 255, 255)); heart.putpixel((8, 8), (232, 246, 255, 255))
save(heart, 'block/abyss/lotus_heart.png')

# A stormlight: frogspawn with lightning shut in it.
r = random.Random(12)
light = runs((16, 16), SPARK, 12, (26, 40, 26, 8))
x, y = 1, 4
for _ in range(26):
    light.putpixel((x % 16, y % 16), SPARK[3] + (255,))
    x += r.choice((0, 1, 1)); y += r.choice((-1, 0, 1, 1))
save(light, 'block/abyss/stormlight.png')

# ---- The flask, and the two effects ----

rows = ['', '......nnnn......', '......cccc......', '.......gg.......', '......g..g......', '......g..g......', '.....g....g.....', '....g......g....', '...goooooooog...', '...gohooooobg...', '..gohooooooobg..', '..gohoooooobbg..', '..goooooooobbg..', '...gooooobbbg...', '....gbbbbbbg....', '.....gggggg.....']
key = {'n': (150, 116, 78), 'c': (110, 80, 52), 'g': (206, 220, 228), 'o': OIL[2], 'h': OIL[4], 'b': OIL[1]}
flask = Image.new('RGBA', (16, 16))
for y, row in enumerate(rows):
    for x, ch in enumerate(row):
        if ch in key: flask.putpixel((x, y), key[ch] + (255,))
save(flask, 'item/abyss/anointing_oil.png')


def icon(name, rows, key):
    im = Image.new('RGBA', (18, 18))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in key: im.putpixel((x, y), key[ch] + (255,))
    save(im, f'mob_effect/{name}.png')


# The oil the King of Tithes anoints fliers with is the same oil, but his holds longer and is an effect of its own.
for name in ('oiled', 'anointed'):
    icon(name, ['', '.........d........', '........dod.......', '........dod.......', '.......dohod......', '.......dohod......', '......dohhood.....', '.....dohhoood.....', '.....dohooood.....', '....dohhoooobd....', '....dohooooobd....', '....dohoooobbd....', '....doooooobbd....', '.....dooobbbd.....', '......dbbbbd......', '.......dddd.......'],
         {'d': OIL[0], 'o': OIL[2], 'h': OIL[4], 'b': OIL[1]})
icon('heavy_air', ['', '', '........p.........', '.......php........', '..p....php....p...', '..php..php..php...', '..phhp.php.phhp...', '...phhpphpphhp....', '...pphhphphhpp....', '.....pphyhpp......', '......ppypp.......', '', '...ddddd...ddd....', '.dd.....ddd...dd..', '', '....ddd...ddddd...', '..dd...ddd.....d..'],
     {'p': (62, 96, 168), 'h': (142, 184, 240), 'y': (250, 220, 130), 'd': (110, 146, 178)})
