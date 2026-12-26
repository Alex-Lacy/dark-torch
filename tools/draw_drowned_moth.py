from pathlib import Path
from PIL import Image

skin = Image.new('RGBA', (64, 64))
glow = Image.new('RGBA', skin.size)
palette = ['#192932', '#394c56', '#63757b', '#94a5a6', '#c3cec8', '#ebe9d9', '#dcffff']
# Read from the thorax outwards. The paired dark arcs are the sleeping eyelids.
wing = [
    '23344543',
    '34555532',
    '45665423',
    '45555412',
    '40550032',
    '44002313',
    '54332142',
    '33215321',
    '22142111',
]
fan = ['34321', '23242', '21411']


def paint(u, v, w, h, d, kind):
    for y in range(d + h):
        for x in range(2 * (w + d)):
            if y < d and not d <= x < d + 2*w:
                continue
            i = (x - d) % w
            if kind.endswith('right'):
                i = w - 1 - i
            if kind in ('left', 'right', 'fanleft', 'fanright'):
                pattern = fan if kind.startswith('fan') else wing
                if y < d:
                    j = y if x < d + w else d - y - 1
                    c = int(pattern[j][i])
                else:
                    c = 1 if x % 3 else 2
            elif kind == 'head':
                c = 0 if y == d and x in (d, d+2) else 2
            elif kind == 'ruff':
                c = 5 - ((x*3 + y*7) % 5)//2 if y < d+2 else 2
            elif kind == 'tail':
                c = 3 - y % 2
            else:
                c = 1 if y else 3
            color = tuple(bytes.fromhex(palette[c][1:])) + (255,)
            skin.putpixel((u+x, v+y), color)
            if c == 6:
                glow.putpixel((u+x, v+y), color)


paint(0, 0, 3, 3, 4, 'ruff')
paint(14, 0, 2, 2, 4, 'tail')
paint(26, 0, 3, 2, 2, 'head')
paint(0, 7, 8, 1, 9, 'left')
paint(34, 7, 5, 1, 3, 'fanleft')
paint(50, 7, 1, 1, 4, 'silk')
paint(60, 7, 1, 2, 1, 'feet')
paint(0, 17, 1, 2, 1, 'feet')
paint(4, 17, 8, 1, 9, 'right')
paint(38, 17, 5, 1, 3, 'fanright')
paint(54, 17, 1, 1, 4, 'silk')
paint(0, 27, 1, 2, 1, 'feet')
paint(4, 27, 1, 2, 1, 'feet')

out = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/darktorch/textures/entity/yesod'
out.mkdir(parents=True, exist_ok=True)
skin.save(out / 'drowned_moth.png')
glow.save(out / 'drowned_moth_glow.png')
