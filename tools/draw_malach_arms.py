"""Draws what the stone angels hold, besides the sword that is part of the angel itself."""
from pathlib import Path
from random import Random
from PIL import Image

OUT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/tiferet/malach_arms.png'
STONE = [tuple(bytes.fromhex(c)) + (255,) for c in ('8f8a82', 'aaa59c', 'c4c0b7', 'd8d5cd', 'e8e6e0', 'f6f5f1')]
GOLD = [tuple(bytes.fromhex(c)) + (255,) for c in ('7a4d12', 'b57a1f', 'dca338', 'f6d272')]
# u, v, wide, high, deep, and what it's made of. MalachArms has the same numbers.
BOXES = [(0, 0, 18, 44, 2, 'shield'), (42, 0, 2, 78, 2, 'stone'), (52, 0, 6, 14, 2, 'blade'), (70, 0, 2, 44, 2, 'gold'), (80, 0, 8, 7, 8, 'gold'), (70, 48, 2, 18, 2, 'gold'), (80, 48, 1, 24, 2, 'stone'),
         (88, 48, 1, 46, 1, 'gold'), (94, 20, 1, 16, 1, 'gold'), (94, 48, 7, 7, 7, 'gold')]
im, rnd = Image.new('RGBA', (128, 128)), Random(6)
for u, v, w, h, d, kind in BOXES:
    for name, (x0, y0, fw, fh) in {'top': (u + d, v, w, d), 'under': (u + d + w, v, w, d), 'right': (u, v + d, d, h), 'front': (u + d, v + d, w, h), 'left': (u + d + w, v + d, d, h), 'back': (u + 2 * d + w, v + d, w, h)}.items():
        for y in range(fh):
            for x in range(fw):
                t, ramp = 3 - (rnd.random() < 0.25) + (rnd.random() < 0.12), STONE
                if kind == 'gold': t, ramp = 1 + (rnd.random() < 0.5) + (name in ('front', 'top')), GOLD
                if kind == 'blade': t = 5 if x < fw // 2 else 3
                if kind == 'shield' and name in ('front', 'back'):
                    a, b = abs(x - fw / 2 + 0.5), abs(y - fh / 2 + 0.5)
                    if x in (0, fw - 1) or y in (0, fh - 1): t, ramp = 2, GOLD
                    elif name == 'front' and (a < 1 or 13 < y < 16 or abs(a * a + (y - 14.5) ** 2 - 25) < 6): t, ramp = 3 if a < 1 else 2, GOLD
                    elif x in (1, fw - 2) or y in (1, fh - 2): t = 2
                im.putpixel((x0 + x, y0 + y), ramp[max(0, min(len(ramp) - 1, t))])
OUT.parent.mkdir(parents=True, exist_ok=True)
im.save(OUT)
