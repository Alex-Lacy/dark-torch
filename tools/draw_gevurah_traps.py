"""
Draws Gevurah's traps, the pillory row and the salamander: block textures cut from the floor's own stone, and the sheets
for what moves. Stand-ins until the visual pass.
Run from the repository, after draw_abyss_blocks.py: python3 tools/draw_gevurah_traps.py
"""
import random
from pathlib import Path
from PIL import Image

TEX = Path('src/main/resources/assets/darktorch/textures')
BLOCK, ENTITY = TEX / 'block/abyss', TEX / 'entity/gevurah'
STEEL = [(22, 23, 27), (36, 38, 44), (52, 56, 64), (72, 78, 88), (104, 112, 124), (162, 171, 182)]
IRON = [(18, 15, 15), (30, 26, 26), (44, 38, 37), (60, 52, 50), (82, 72, 68)]
MOLTEN = [(122, 28, 10), (196, 58, 16), (242, 122, 34), (255, 200, 96)]


def read(name):
    return Image.open(BLOCK / f'{name}.png').convert('RGBA')


def darker(im, x, y, by):
    r, g, b, a = im.getpixel((x, y))
    im.putpixel((x, y), (int(r * by), int(g * by), int(b * by), a))


def plate(im, box, colours, r):
    """One iron plate: runs of near tones, a lit top edge, a shaded bottom one, and rust here and there."""
    x0, y0, x1, y1 = box
    for y in range(y0, y1):
        x = x0
        while x < x1:
            n, c = r.randrange(2, 7), colours[r.choice((1, 2, 2, 2, 3))]
            for k in range(x, min(x1, x + n)): im.putpixel((k, y), c + (255,))
            x += n
    for x in range(x0, x1):
        im.putpixel((x, y0), colours[4] + (255,)); im.putpixel((x, y1 - 1), colours[0] + (255,))
    for y in range(y0, y1):
        im.putpixel((x0, y), colours[3] + (255,)); im.putpixel((x1 - 1, y), colours[0] + (255,))


# ---- In the floor ----

# The Maiden's stone is one brick block with a line round it, a shade too straight. The rows beside it have small holes.
stone = read('wrathstone_bricks')
for k in range(1, 15):
    for x, y in ((k, 1), (k, 14), (1, k), (14, k)): darker(stone, x, y, 0.72)
stone.save(BLOCK / 'maiden.png')
holes = read('wrathstone_bricks')
for x in (2, 7, 12):
    for y in (4, 10):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)): holes.putpixel((x + dx, y + dy), (14, 5, 5, 255))
        darker(holes, x, y - 1, 0.8); darker(holes, x + 1, y - 1, 0.8)
holes.save(BLOCK / 'maiden_holes.png')
# The crucible's sits loose, with soot down one side of the crack.
loose = read('wrathstone_bricks')
for k in range(16):
    darker(loose, k, 0, 0.6); darker(loose, 0, k, 0.6)
    if k % 3: darker(loose, k, 1, 0.82)
loose.save(BLOCK / 'crucible_plate.png')

# ---- The petard ----

r = random.Random(41)
staves = Image.new('RGBA', (16, 16))
WOOD = [(23, 18, 18), (38, 28, 26), (54, 38, 33), (68, 48, 40)]
for x in range(16):
    tone = (1, 2, 2, 3, 0)[x % 5]
    for y in range(16): staves.putpixel((x, y), WOOD[max(0, tone - (r.random() < 0.22))] + (255,))
for y in (7, 8, 13, 14):
    for x in range(16): staves.putpixel((x, y), STEEL[4 if y in (7, 13) else 2] + (255,))
for x in (4, 11):
    for y in (7, 13): staves.putpixel((x, y), STEEL[5] + (255,))
staves.save(BLOCK / 'petard_side.png')
top = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16):
        edge = min(x - 3, 12 - x, y - 3, 12 - y)
        top.putpixel((x, y), (STEEL[3] if edge <= 0 else WOOD[(1, 2, 3)[x // 2 % 3]]) + (255,))
for x, y in ((7, 7), (8, 7), (7, 8), (8, 8)): top.putpixel((x, y), (10, 8, 8, 255))
top.save(BLOCK / 'petard_top.png')
match = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16): match.putpixel((x, y), ((255, 214, 120) if y < 2 else MOLTEN[2] if y < 4 else (150, 132, 104) if (x + y) % 3 else (108, 92, 70)) + (255,))
match.save(BLOCK / 'petard_match.png')

# ---- The spill ----

spill = Image.new('RGBA', (16, 16))
r = random.Random(7)
for y in range(16):
    x = 0
    while x < 16:
        n, c = r.randrange(2, 6), r.choice((0, 1, 1, 2, 2, 3))
        for k in range(x, min(16, x + n)): spill.putpixel((k, y), MOLTEN[c] + (255,))
        x += n
spill.save(BLOCK / 'poured_lava.png')
spill.save(ENTITY / 'crucible_lava.png')

# ---- The cage ----

bars = Image.new('RGBA', (16, 16))
for y in range(16):
    for x in range(16): bars.putpixel((x, y), STEEL[(2, 3, 1, 2)[(x + (r.random() < 0.15)) % 4]] + (255,))
bars.save(BLOCK / 'gibbet_iron.png')

# ---- What moves ----

# One wall of the Maiden, 48 by 48 by 4: iron plates riveted in rows, and the spikes' own steel under it.
wall = Image.new('RGBA', (128, 64))
r = random.Random(11)
plate(wall, (0, 0, 104, 52), IRON, r)
for left in (4, 56):
    for px in range(3):
        for py in range(3):
            x, y = left + px * 16, 4 + py * 16
            plate(wall, (x, y, x + 16, y + 16), IRON, r)
            for dx, dy in ((2, 2), (13, 2), (2, 13), (13, 13)):
                wall.putpixel((x + dx, y + dy), STEEL[5] + (255,)); wall.putpixel((x + dx, y + dy + 1), IRON[0] + (255,))
    # Old blood, run down from where the spikes are.
    for _ in range(16):
        x, y = left + r.randrange(48), 4 + r.randrange(40)
        for k in range(r.randrange(2, 8)):
            if y + k < 52: wall.putpixel((x, y + k), (74 - 4 * k, 16, 14, 255))
for y in range(52, 64):
    for x in range(20): wall.putpixel((x, y), STEEL[3 + (x + y) % 3 // 2] + (255,))
wall.save(ENTITY / 'maiden.png')

# The pot: black iron, thick, stained by what's been in it.
pot = Image.new('RGBA', (256, 128))
r = random.Random(23)
for y in range(0, 128, 8):
    for x in range(0, 256, 16): plate(pot, (x, y, x + 16, y + 8), IRON, r)
pot.save(ENTITY / 'crucible.png')

# The salamander: the orange of a coal, banded with soot, so that it can be picked out on the crust it lies on.
skin, glow = Image.new('RGBA', (64, 32)), Image.new('RGBA', (64, 32))
r = random.Random(5)
COAL = [(150, 44, 16), (190, 66, 22), (222, 96, 32), (240, 134, 56)]
SOOT = [(24, 17, 16), (36, 25, 22), (50, 33, 28)]
for y in range(32):
    for x in range(64):
        band = (x + y // 2 + (y % 3 == 0)) % 6 < 2
        c = r.choice(SOOT) if band else COAL[min(3, r.choice((0, 1, 1, 2, 2, 3)))]
        skin.putpixel((x, y), c + (255,))
        if not band and r.random() < 0.3: glow.putpixel((x, y), MOLTEN[r.choice((2, 2, 3))] + (255,))
skin.save(ENTITY / 'salamander.png')
glow.save(ENTITY / 'salamander_glow.png')

# The Maiden's grip, as it shows beside the inventory.
icon = Image.new('RGBA', (18, 18))
for y in range(3, 15):
    for x in (2, 3, 14, 15): icon.putpixel((x, y), STEEL[4 if x in (2, 14) else 2] + (255,))
for y in (4, 7, 10, 13):
    for k in range(3): icon.putpixel((4 + k, y), STEEL[5 - k // 2] + (255,)); icon.putpixel((13 - k, y), STEEL[5 - k // 2] + (255,))
icon.save(TEX / 'mob_effect/held.png')
