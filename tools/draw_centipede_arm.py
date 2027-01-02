"""Paint the centipede atlas. Paired limbs share their UVs."""
from pathlib import Path
from random import Random

from PIL import Image

ATLAS = [
    # u, v, material, width, height, depth
    (0, 0, 'glass', 6, 6, 6),
    (24, 0, 'iron', 8, 2, 10),
    (60, 0, 'skin', 14, 6, 6),
    (100, 0, 'iron', 1, 1, 10),
    (122, 0, 'skin', 5, 3, 8),
    (148, 0, 'iron', 8, 2, 8),
    (180, 0, 'skin', 6, 4, 6),
    (204, 0, 'skin', 8, 5, 5),
    (230, 0, 'iron', 1, 7, 1),
    (234, 0, 'skin', 5, 4, 4),
    (230, 8, 'skin', 3, 4, 3),
    (242, 8, 'skin', 2, 4, 2),
    (252, 0, 'iron', 1, 4, 1),
    (148, 10, 'skin', 2, 3, 2),
]
COLORS = {
    'shell': (56, 39, 40), 'hide': (48, 27, 26), 'fold': (36, 20, 21),
    'belly': (208, 116, 98), 'red': (171, 30, 19), 'joint': (110, 22, 16),
    'tip': (115, 21, 13), 'ivory': (240, 199, 152), 'skin': (233, 183, 145),
    'iron': (75, 54, 41), 'glass': (255, 183, 24), 'eye': (255, 190, 25),
    'socket': (27, 14, 13), 'wire': (176, 58, 26)
}
rng = Random(426)
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)


def paint(u, v, w, h, material, face):
    # Broad mottling under small chips and polished bevels.
    patches = {(x, y): rng.randrange(-6, 7) for x in range(w // 3 + 1)
               for y in range(h // 3 + 1)}
    for y in range(h):
        for x in range(w):
            base = COLORS[material]
            edge = min(x, w - x - 1, y, h - y - 1)
            noise = patches[x // 3, y // 3] + rng.randrange(-4, 5)
            if material == 'shell':
                rim = edge if face == 0 else h - 1 - y
                if face == 1:
                    base = COLORS['hide']
                elif rim == 0:
                    base = (218, 145, 87) if rng.random() < .38 else (171, 83, 45)
                elif rim <= 1 + (rng.random() < .22):
                    base = (122, 52, 32)
                elif rim == 3:
                    noise += 10
                elif face == 0 and y < h // 4:
                    noise -= 8
            elif material in ('eye', 'glass'):
                base = (255, 237, 115) if edge else (255, 153, 10)
                noise = 0
            elif material in ('hide', 'fold', 'belly'):
                noise += -19 if y < 2 else (10 if y == 2 else 0)
                if material == 'belly' and face == 1:
                    seam = (y + abs(x - w // 2) // 4) % 8
                    noise += [-28, -10, 9, 6, 2, 0, -3, -8][seam]
                    if edge < 2:
                        noise -= 22
                if material == 'belly' and face != 1 and x % 7 == 0:
                    noise -= 21
            else:
                noise += 17 if y == 0 else (-19 if y == h - 1 else 0)
                if material == 'skin' and x == 1:
                    noise -= 14
            color = tuple(max(0, min(255, c + noise)) for c in base)
            skin.putpixel((u + x, v + y), color)
            if material in ('glass', 'eye'):
                glow.putpixel((u + x, v + y), color)


for u, v, material, w, h, d in ATLAS:
    paint(u + d, v, w, d, material, 0)
    paint(u + d + w, v, w, d, material, 1)
    for i, width in enumerate((d, w, d, w)):
        paint(u, v + d, width, h, material, 2 + i)
        u += width

folder = Path('src/main/resources/assets/darktorch/textures/entity/gevurah')
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / 'centipede_arm.png')
glow.save(folder / 'centipede_arm_glow.png')
