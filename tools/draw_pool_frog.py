"""One of the Frog King's own: a dew frog sitting up, seen from in front."""
from PIL import Image

KEY = {'#': (18, 28, 22, 255), 'd': (41, 60, 42, 255), 'm': (68, 96, 60, 255), 'l': (104, 138, 84, 255), 'p': (184, 190, 150, 255), 's': (146, 152, 116, 255), 'g': (214, 168, 58, 255), 'k': (8, 8, 6, 255), 'w': (240, 224, 150, 255)}
ROWS = '''
................
................
..###......###..
.#lgg#....#ggl#.
.#gkw######wkg#.
.#lggllllllggl#.
.#mlllllllllllm#
#mm##########mm#
#mdpppppppppsdm#
.#dspppppppps#..
.#mdsppppppsdmm#
#mmd#ssssss#dmm#
#lm#d#ssss#d#ml#
#ll##mm##mm##ll#
.##.#ll#.#ll#.##
.....##...##....
'''.strip('\n').split('\n')
i = Image.new('RGBA', (16, 16))
for y, row in enumerate(ROWS):
    for x, c in enumerate(row[:16]):
        if c in KEY: i.putpixel((x, y), KEY[c])
i.save('src/main/resources/assets/darktorch/textures/item/pool_frog.png')
