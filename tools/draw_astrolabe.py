"""Draws the Mazzaroth Astrolabe as a working compass: its sprite without the needle, 32 needles to lay over it, the two
marks for up and down, and the metal its model in the hand is made of (client/relic/AstrolabeLook.java).

Run from the repository root, after draw_relics.py: python3 tools/draw_astrolabe.py
"""
import math
import random
from pathlib import Path

from PIL import Image

ROOT = Path('src/main/resources/assets/darktorch/textures')
OUT = ROOT / 'item/relic/astrolabe'
DARK, RUST, BRONZE, GOLD, LIGHT, PALE = (tuple(bytes.fromhex(c)) for c in '462615 794218 b06a24 de9536 fac755 ffe699'.split())
NIGHT, DEEP, TEAL, GLOW, WHITE = (tuple(bytes.fromhex(c)) for c in '12343a 20565b 389690 7ff5d7 edffdf'.split())
# The middle of the dial on the sprite.
CX, CY = 8, 9


def dial():
    im = Image.open(ROOT / 'item/relic/mazzaroth_astrolabe.png').convert('RGBA')
    for y in range(16):
        for x in range(16):
            r = math.hypot(x + 0.5 - CX, y + 0.5 - CY)
            if r < 5:
                # Night glass, a shade lighter toward the top left, in a thin ring marked at the quarters.
                c = DEEP if x + y < 13 and r > 2 or r > 4.4 else NIGHT
                if r > 4.4 and (abs(x + 0.5 - CX) < 1 or abs(y + 0.5 - CY) < 1):
                    c = GOLD
                im.putpixel((x, y), (*c, 255))
    im.save(OUT / 'dial.png')


def needle(i):
    im = Image.new('RGBA', (16, 16))
    a = i / 32 * 2 * math.pi
    dx, dy = math.sin(a), -math.cos(a)
    for y in range(16):
        for x in range(16):
            px, py = x + 0.5 - CX, y + 0.5 - CY
            along, off = px * dx + py * dy, abs(px * dy - py * dx)
            if -3.3 < along < 4.6 and off < 0.72:
                c = WHITE if along > 3.2 else GLOW if along > 0.4 else GOLD if along > -1.8 else BRONZE
                im.putpixel((x, y), (*c, 255))
    im.save(OUT / f'needle_{i:02d}.png')


def mark(name, rows, y0):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows.split()):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((11 + x, y0 + y), (*{'0': DARK, '1': GLOW, '2': WHITE}[ch], 255))
    im.save(OUT / f'{name}.png')


def metal():
    """One 32 by 32 sheet in patches of 16 by 8: bronze, gold, the light of the needle, old bronze, and the dark of a cut."""
    r = random.Random(12)
    im = Image.new('RGBA', (32, 32))
    for (x0, y0), colour, worn in (((0, 0), BRONZE, 0.1), ((16, 0), GOLD, 0.08), ((0, 8), GLOW, 0.03), ((16, 8), RUST, 0.12), ((0, 16), DARK, 0)):
        for y in range(8):
            for x in range(16):
                k = 1 + r.uniform(-worn, worn) + (0.12 if worn and (x + y) % 5 == 0 else 0)
                im.putpixel((x0 + x, y0 + y), (*(min(255, round(c * k)) for c in colour), 255))
    im.save(ROOT / 'entity/relic/astrolabe.png')


OUT.mkdir(parents=True, exist_ok=True)
dial()
for n in range(32):
    needle(n)
mark('up', '..0.. .020. 01110 00000', 0)
mark('down', '00000 01110 .020. ..0..', 12)
metal()
