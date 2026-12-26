from pathlib import Path
from random import Random
from PIL import Image, ImageColor

skin = Image.new('RGBA', (128, 128))
glow = Image.new('RGBA', skin.size)
rng = Random(91)
ramps = {
    'wood': '342324 594036 805638 a77144 c89963',
    'bark': '201e24 3b2927 603e30 855137 ad7750',
    'mask': '69665d 958c77 b6b199 dad8b9 fff5d3',
    'nose': '624033 956242 b7794e d69964 f2c588',
    'jaw': '45302a 735043 976956 bc906b e8b988',
    'coat': '101b24 182f35 21474b 326363 548680',
    'belt': '211d22 42282a 673531 934832 c46a3c',
    'boot': '18171d 302328 45302c 724835 a66a3c',
    'hoof': '15171c 2b2427 403532 584640 886d56',
    'gold': '5b3424 975227 c88836 eab851 ffe69d',
    'wool': '635959 8c827b b4ad99 ded8ba fff4d8',
    'ear': '492931 814337 c06b50 e29b77 f4c794',
    'bib': '5e271e 8e3021 bc4826 e67b32 ffc564',
    'mouth': '120f17 231721 4d2927 8b4234 f8dfb0',
    'eye': '17151b 493127 b58b51 ffeeb6 d7ffff',
}


def paint(u, v, w, h, d, material):
    colors = [ImageColor.getrgb('#' + c) + (255,) for c in ramps[material].split()]
    grain = [rng.randrange(2) for _ in range(2*(d+w))]
    for y in range(d+h):
        for x in range(2*(d+w)):
            i, j = x-d, y-d
            front = 0 <= i < w and j >= 0
            if j < 0 and not 0 <= i < 2*w:
                continue
            edge = x in (0, d, d+w, 2*d+w)
            shade = 2 + rng.choice([-1, 0, 0, 0, 1])
            if material in ('wood', 'bark'):
                shade += grain[x] - (j % 5 == 3)
            if material == 'gold':
                shade = [2, 3, 4, 2, 1, 2, 3][x % 7]
            if material == 'coat' and front and (i == w-1 or j == h-2):
                shade = 4
            shade += (j <= 0) - (j == h-1) - edge
            if material == 'eye':
                shade = int(['0110', '0340', '0430', '1001'][j][i]) if front else 0
            if material == 'mouth':
                shade = 0
            if material == 'hoof' and front and i == 1:
                shade = 0
            color = colors[max(0, min(shade, 4))]
            skin.putpixel((u+x, v+y), color)
            if material == 'eye' and shade >= 3:
                glow.putpixel((u+x, v+y), color)


paint(0, 0, 8, 4, 5, 'belt')
paint(26, 0, 3, 3, 1, 'gold')
paint(34, 0, 6, 8, 4, 'coat')
paint(54, 0, 10, 5, 5, 'coat')
paint(84, 0, 2, 8, 1, 'bib')
paint(90, 0, 4, 2, 6, 'wool')
paint(0, 12, 5, 2, 6, 'wood')
paint(22, 12, 4, 4, 4, 'wood')
paint(38, 12, 5, 9, 6, 'mask')
paint(60, 12, 5, 9, 6, 'bark')
paint(82, 12, 6, 3, 5, 'jaw')
paint(104, 12, 2, 4, 3, 'nose')
paint(114, 12, 2, 4, 2, 'gold')
paint(0, 27, 2, 3, 2, 'wood')
paint(8, 27, 2, 3, 2, 'wood')
paint(16, 27, 3, 2, 2, 'wood')
paint(26, 27, 6, 2, 3, 'wool')
paint(44, 27, 3, 2, 2, 'ear')
paint(54, 27, 4, 1, 1, 'mouth')
paint(64, 27, 4, 4, 1, 'eye')
paint(74, 27, 4, 1, 1, 'gold')
paint(84, 27, 3, 7, 3, 'coat')
paint(96, 27, 4, 3, 4, 'gold')
paint(112, 27, 2, 8, 2, 'wood')
paint(0, 37, 3, 3, 4, 'boot')
paint(14, 37, 4, 2, 3, 'wood')
paint(28, 37, 3, 11, 3, 'wood')
paint(40, 37, 4, 4, 4, 'gold')
paint(56, 37, 4, 4, 4, 'wool')
paint(72, 37, 3, 9, 3, 'coat')
paint(84, 37, 4, 2, 4, 'gold')
paint(100, 37, 4, 4, 2, 'mask')
paint(112, 37, 1, 3, 2, 'nose')
paint(118, 37, 1, 4, 2, 'mask')
paint(0, 51, 1, 2, 2, 'gold')
paint(6, 51, 1, 3, 2, 'wood')
paint(12, 51, 4, 4, 1, 'eye')
paint(22, 51, 4, 1, 1, 'wood')
paint(32, 51, 3, 7, 3, 'wood')
paint(44, 51, 4, 3, 4, 'wool')
paint(60, 51, 2, 8, 2, 'wool')
paint(68, 51, 3, 3, 4, 'hoof')
paint(82, 51, 3, 11, 3, 'coat')
paint(94, 51, 4, 4, 4, 'wool')
paint(110, 51, 4, 4, 4, 'gold')
paint(0, 65, 3, 9, 3, 'wood')
paint(12, 65, 4, 2, 4, 'belt')
paint(28, 65, 4, 4, 2, 'bark')
paint(40, 65, 1, 3, 2, 'nose')
paint(46, 65, 1, 4, 2, 'mask')
paint(52, 65, 1, 2, 2, 'gold')
paint(58, 65, 1, 3, 2, 'wood')

out = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/yesod'
out.mkdir(parents=True, exist_ok=True)
skin.save(out / 'enchanter.png')
glow.save(out / 'enchanter_glow.png')
