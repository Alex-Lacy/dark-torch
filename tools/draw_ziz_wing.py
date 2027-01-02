"""Paint both sides of the folded storm wing, from the crown down to the ground."""
from pathlib import Path
from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures/entity/chesed')
SLATE = '101821 192430 273541 3c4b59 536471 728390 96a7af bdcbd1'.split()
BLUE = '336694 5ca3d6 95d9ff d9f6ff'.split()


def feather(u, v, w, h, d, variant):
    middle = w // 2
    for y in range(h):
        for x in range(w):
            r = abs(x - middle)
            tip = h - 1 - y
            seed = v == 64
            # The flight feathers meet at the floor. Only trim their outside corners.
            if seed and r and (tip < 3 or y == 0):
                continue
            if v not in (32, 64) and (tip < r or (r == middle and y == 3 + variant % 2 and x == 0)):
                continue
            if v == 32 and r == middle and tip < 2:
                continue
            for inside, px in ((True, u + d + x), (False, u + 2 * d + 2 * w - 1 - x)):
                pos = px, v + d + y
                if r == 0:
                    strength = 3 if y < 3 or (y + variant) % 6 == 0 else 2
                    if not inside and not seed and y > 1:
                        strength -= 1
                    if tip < 2:
                        strength = tip + 1
                    colour = BLUE[strength]
                    glow.putpixel(pos, tuple(bytes.fromhex(colour)) + (255,))
                else:
                    barb = (y + r + variant + (x < middle)) % 4
                    value = (4 if v in (0, 48) else 3) + (0, 1, 0, -1)[barb]
                    if inside:
                        value -= 1
                    if r == middle:
                        value -= 1
                    if tip <= r + 1:
                        value = 1 + (tip == r + 1) + (v == 32 and tip >= 2)
                    elif tip == r + 2:
                        value = 5 + (variant % 2)
                    if r == 1 and tip > 1 and inside:
                        colour = BLUE[1 if barb == 1 else 0]
                    else:
                        colour = SLATE[max(0, value)]
                skin.putpixel(pos, tuple(bytes.fromhex(colour)) + (255,))
        for x in range(d):
            for edge in (u, u + d + w):
                if seed and 0 < y < h - 3:
                    skin.putpixel((edge + x, v + d + y), (74, 94, 111, 255))
                elif y < h - middle and not seed:
                    skin.putpixel((edge + x, v + d + y), (30, 43, 55, 255))
    for x in range(w):
        for z in range(d):
            skin.putpixel((u + d + x, v + z), (53, 69, 81, 255))
            if v == 32 and abs(x - middle) < middle:
                skin.putpixel((u + d + w + x, v + z), (20, 30, 40, 255))


if __name__ == '__main__':
    skin = Image.new('RGBA', (128, 128))
    glow = Image.new('RGBA', skin.size)
    for i in range(4):
        for row, (width, height) in enumerate(((5, 9), (7, 9), (9, 12), (7, 8))):
            feather(24 * i, 16 * row, width, height, 2, i)
    feather(0, 64, 3, 11, 1, 0)
    skin.save(OUT / 'ziz_wing.png')
    glow.save(OUT / 'ziz_wing_glow.png')
