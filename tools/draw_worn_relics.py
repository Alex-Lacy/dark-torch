"""Placeholder textures for relics worn on the body that had no look yet (WornRelics): the Sandal, the Thread, the
Graeae's Eye, the Mother's Tear and the Heart Scarab. Plain shaded colours, for a Visual pass to replace.

Run from the repository root: python3 tools/draw_worn_relics.py
"""
from pathlib import Path
import random
from PIL import Image

WORN = Path('src/main/resources/assets/darktorch/textures/entity/relic')

COLOURS = {
    'empedocles_sandal': (150, 104, 52),   # bronze
    'ariadnes_thread': (190, 32, 48),      # red thread
    'graeaes_eye': (112, 150, 146),        # grey-teal iris
    'mothers_tear': (70, 130, 220),        # blue drop
    'heart_scarab': (52, 150, 84),         # green stone
}


def shade(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c) + (255,)


def main():
    WORN.mkdir(parents=True, exist_ok=True)
    for name, c in COLOURS.items():
        rng = random.Random(name)
        im = Image.new('RGBA', (16, 16))
        for y in range(16):
            for x in range(16):
                im.putpixel((x, y), shade(c, 1.15 - y * 0.02 + rng.uniform(-0.08, 0.08)))
        if name == 'graeaes_eye':
            for y in range(6, 10):
                for x in range(6, 10):
                    im.putpixel((x, y), (20, 26, 28, 255))
        im.save(WORN / f'{name}.png')


main()
