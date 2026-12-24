"""
Draws Chesed's traps, its oil, its heron and its rain jelly. Stand-ins until the visual pass.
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


icon('oiled', ['', '.........d........', '........dod.......', '........dod.......', '.......dohod......', '.......dohod......', '......dohhood.....', '.....dohhoood.....', '.....dohooood.....', '....dohhoooobd....', '....dohooooobd....', '....dohoooobbd....', '....doooooobbd....', '.....dooobbbd.....', '......dbbbbd......', '.......dddd.......'],
     {'d': OIL[0], 'o': OIL[2], 'h': OIL[4], 'b': OIL[1]})
icon('heavy_air', ['', '', '........p.........', '.......php........', '..p....php....p...', '..php..php..php...', '..phhp.php.phhp...', '...phhpphpphhp....', '...pphhphphhpp....', '.....pphyhpp......', '......ppypp.......', '', '...ddddd...ddd....', '.dd.....ddd...dd..', '', '....ddd...ddddd...', '..dd...ddd.....d..'],
     {'p': (62, 96, 168), 'h': (142, 184, 240), 'y': (250, 220, 130), 'd': (110, 146, 178)})
# Da'at's: a face with nothing on it.
icon('unknowing', ['', '', '.....dddddddd.....', '....dhhggggggd....', '...dhhggggggggd...', '...dhgggggggggd...', '...dhgggggggggd...', '...dhgggggggggd...', '...dgggggggggbd...', '...dgggggggggbd...', '...dgggggggggbd...', '....dgggggggbd....', '....dgggggggbd....', '.....dgggggbd.....', '......dggbbd......', '.......dddd.......'],
     {'d': (52, 52, 56), 'g': (150, 150, 154), 'h': (204, 204, 206), 'b': (110, 110, 116)})

# ---- The heron (64 x 64) ----

heron = Image.new('RGBA', (64, 64))
def fill(box, colours, seed, weights, upright=False):
    x0, y0, x1, y1 = box
    heron.paste(runs((x1 - x0, y1 - y0), colours, seed, weights, upright), (x0, y0))
fill((0, 0, 30, 16), PLUME, 1, (6, 22, 46, 20, 6))           # body
fill((0, 16, 8, 28), PLUME, 2, (0, 4, 20, 40, 36), True)     # neck, paler, streaked down
for y in range(18, 28, 3): heron.putpixel((2, y), PLUME[0] + (255,)); heron.putpixel((3, y + 1 if y < 27 else y), PLUME[0] + (255,))
fill((8, 16, 24, 23), PLUME, 3, (0, 0, 10, 40, 50))          # head
for x in range(8, 24): heron.putpixel((x, 20), PLUME[0] + (255,))   # the dark stripe through the eye
heron.putpixel((10, 20), (250, 214, 90, 255)); heron.putpixel((19, 20), (250, 214, 90, 255))
fill((24, 16, 38, 24), [(120, 92, 44), (176, 138, 62), (214, 176, 92)], 4, (30, 50, 20))   # beak
fill((38, 16, 46, 32), [(70, 66, 58), (98, 92, 78)], 5, (50, 50), True)                    # legs
fill((0, 32, 64, 48), PLUME, 6, (14, 34, 36, 14, 2), True)    # wings, spread
for x in range(64):
    for y in range(41, 48):
        if x % 4 != 3: heron.putpixel((x, y), PLUME[0 if x % 4 else 1] + (255,))
fill((0, 48, 40, 64), PLUME, 7, (10, 30, 40, 18, 2))         # wings, folded
save(heron, 'entity/chesed/heron.png')

# ---- The rain jelly (64 x 32) ----

BLUE = [(36, 78, 140), (62, 122, 190), (112, 176, 230), (186, 226, 250)]
jelly, glow = Image.new('RGBA', (64, 32)), Image.new('RGBA', (64, 32))
for y in range(32):
    for x in range(64):
        bell = y < 18
        if bell:
            # Clear at the crown and deeper towards the rim, with ribs of light running down it.
            rib = x % 4 == 1
            jelly.putpixel((x, y), (BLUE[2] if y < 9 else BLUE[1]) + (96 if y < 9 else 130,))
            if y >= 9 and rib: glow.putpixel((x, y), BLUE[3] + (150,))
            elif y == 13: glow.putpixel((x, y), BLUE[3] + (110,))
            elif y < 9 and (x + y) % 4 == 0: glow.putpixel((x, y), BLUE[2] + (70,))
        else:
            # Threads, thinner the further down they go.
            a = int(170 * (1 - (y - 18) / 16))
            if (x + (y // 3) % 2) % 3 == 0: jelly.putpixel((x, y), BLUE[2] + (a,)); glow.putpixel((x, y), BLUE[3] + (a // 2,))
save(jelly, 'entity/chesed/rain_jelly.png')
save(glow, 'entity/chesed/rain_jelly_glow.png')
