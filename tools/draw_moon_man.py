"""Paint the Moon Man atlas. Equal cuts of the same material share a net."""
from pathlib import Path
from random import Random
from PIL import Image

# Material, width, height, depth, U, V
NETS = [
    ('hide', 18, 17, 14, 78, 80),
    ('belt', 20, 5, 16, 92, 154),
    ('night', 24, 17, 11, 54, 125),
    ('rim', 20, 2, 10, 56, 211),
    ('hide', 8, 23, 10, 16, 80),
    ('skin', 6, 26, 7, 52, 80),
    ('foot', 8, 5, 14, 0, 176),
    ('bone', 4, 19, 11, 142, 80),
    ('rim', 5, 14, 3, 226, 125),
    ('rootwood', 3, 15, 3, 232, 80),
    ('tip', 2, 6, 2, 192, 211),
    ('wood', 24, 34, 14, 156, 0),
    ('rope', 28, 4, 18, 0, 154),
    ('bark', 4, 41, 4, 0, 80),
    ('tip', 2, 13, 2, 242, 125),
    ('wood', 4, 49, 4, 76, 0),
    ('rootwood', 4, 44, 4, 232, 0),
    ('bark', 4, 52, 4, 44, 0),
    ('wood', 4, 47, 4, 108, 0),
    ('rootwood', 4, 50, 4, 60, 0),
    ('bark', 4, 45, 4, 140, 0),
    ('wood', 4, 53, 4, 28, 0),
    ('rootwood', 4, 48, 4, 92, 0),
    ('bark', 4, 56, 4, 12, 0),
    ('wood', 4, 46, 4, 124, 0),
    ('rim', 12, 10, 7, 116, 176),
    ('face', 16, 16, 14, 172, 80),
    ('bone', 10, 5, 10, 66, 195),
    ('skin', 4, 9, 5, 214, 195),
    ('beard', 6, 10, 5, 232, 176),
    ('bone', 8, 2, 3, 216, 211),
    ('beard', 6, 9, 4, 0, 211),
    ('cord', 2, 12, 2, 232, 195),
    ('brass', 4, 6, 4, 142, 211),
    ('skin', 10, 13, 11, 156, 125),
    ('rim', 10, 11, 10, 164, 154),
    ('skin', 7, 17, 7, 198, 125),
    ('skin', 8, 18, 8, 124, 125),
    ('belt', 9, 4, 9, 20, 211),
    ('hand', 10, 9, 10, 44, 176),
    ('bark', 3, 77, 3, 0, 0),
    ('iron', 4, 12, 4, 216, 176),
    ('iron', 4, 4, 12, 0, 195),
    ('edge', 3, 12, 3, 244, 154),
    ('chain', 2, 15, 2, 244, 80),
    ('brass', 12, 3, 12, 106, 195),
    ('light', 10, 11, 10, 204, 154),
    ('iron', 12, 3, 12, 154, 195),
    ('iron', 1, 13, 1, 252, 80),
    ('rootwood', 2, 31, 2, 248, 0),
    ('fur', 6, 8, 21, 0, 125),
    ('fur', 8, 11, 8, 84, 176),
    ('fur', 2, 2, 15, 154, 176),
    ('fur', 7, 10, 7, 188, 176),
    ('belt', 9, 2, 8, 158, 211),
    ('muzzle', 8, 7, 9, 32, 195),
    ('fur', 5, 4, 8, 116, 211),
    ('night', 4, 3, 2, 238, 211),
    ('night', 2, 8, 4, 240, 195),
    ('fur', 2, 11, 4, 202, 195),
    ('bone', 3, 2, 5, 200, 211),
]

BASE = {
    'hide': '465461', 'belt': '715844', 'night': '27303b', 'rim': 'd3e2db',
    'bone': 'adbec0', 'skin': '8c9fa8', 'foot': '596775', 'hand': '87989f',
    'rootwood': '77848a', 'wood': '443d3c', 'rope': '997a56', 'bark': '615451',
    'tip': 'a9b5b2', 'face': '93a7af', 'beard': 'c3d1cf', 'cord': '504038',
    'brass': 'bb9361', 'chain': '928772', 'light': 'dbfff8', 'iron': '4d5c66',
    'edge': 'adcecf', 'fur': '707e88', 'muzzle': '798992',
}
skin = Image.new('RGBA', (256, 256))
glow = Image.new('RGBA', skin.size)
rng = Random(1509)


def paint(material, u, v, width, height, front):
    base = bytes.fromhex(BASE[material])
    streak = material in ('wood', 'rootwood', 'bark', 'beard', 'cord', 'fur')
    sea = material in ('skin', 'face', 'hand', 'bone')
    pits = [(rng.randrange(width), rng.randrange(height), rng.choice((2, 3, 4)))
            for _ in range(width * height // 42)]
    grain = [rng.randrange(-24, 23) for _ in range(width)]
    for y in range(height):
        for x in range(width):
            light = rng.choice((-9, -4, 0, 0, 5, 10))
            light += 12 if y == 0 else -18 if y == height - 1 else 0
            if streak:
                light += grain[x] + (12 if (x + y // 5) % 4 == 1 else -5)
            if sea:
                for a, b, radius in pits:
                    dist = (a-x)**2 + (b-y)**2
                    if dist < radius**2:
                        light += -39 if dist < (radius-1)**2 or y < b else 3
                        break
            if material in ('belt', 'rope', 'brass'):
                light += 30 if (x-y) % 5 == 0 else -18
            if material == 'chain':
                light += 58 if y % 3 == x else -41
            if material == 'hand' and x % 3 == 2 and y > 2:
                light -= 46
            lit = material in ('light', 'rim')
            if material == 'light':
                light -= 14 * max(0, abs(y-5)-2) + (25 if x in (1, 8) else 0)
            rgb = tuple(max(9, min(255, c+light)) for c in base)
            if front and material in ('face', 'muzzle'):
                dx = min(x, width-1-x)
                row = y - (7 if material == 'face' else 3)
                if 0 < dx <= width//3 and -1 <= row <= 2:
                    lit = row == 0 and dx in (2, 3)
                    rgb = (223, 255, 249) if lit else (37, 50, 61)
            if front and material == 'brass' and width == 4 and y == 2:
                rgb = (39, 44, 51)
            point = u+x, v+y
            skin.putpixel(point, rgb)
            if lit or material in ('skin', 'face', 'bone', 'beard', 'tip', 'hand', 'edge'):
                glow.putpixel(point, rgb if lit else tuple(c//2 for c in rgb))


for name, w, h, d, u, v in NETS:
    paint(name, u+d, v, w, d, False)
    paint(name, u+d+w, v, w, d, False)
    for offset, width in ((0, d), (d, w), (d+w, d), (2*d+w, w)):
        paint(name, u+offset, v+d, width, h, offset == d)

folder = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/yesod'
folder.mkdir(parents=True, exist_ok=True)
skin.save(folder / 'moon_man.png')
glow.save(folder / 'moon_man_glow.png')
