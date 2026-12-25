"""The small things fights hand out: the Frog King's frog, and Ladon's apples."""
from PIL import Image

FROG_KEY = {'#': (18, 28, 22, 255), 'd': (41, 60, 42, 255), 'm': (68, 96, 60, 255), 'l': (104, 138, 84, 255), 'p': (184, 190, 150, 255), 's': (146, 152, 116, 255), 'g': (214, 168, 58, 255), 'k': (8, 8, 6, 255), 'w': (240, 224, 150, 255)}
FROG = '''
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
APPLE = '''
................
........##......
.......#tt#.....
......#tl##.....
....##.t#.##....
...#mm#t#mmm#...
..#mhhmmmmmdd#..
.#mhwhmmmmmddd#.
.#mhhmmmmmmddd#.
.#mhmmmmmmdddd#.
.#mmmmmmmmdddk#.
..#mmmmmmdddk#..
..#dmmmmdddkk#..
...#ddddddkk#...
....##kkkk##....
......####......
'''.strip('\n').split('\n')
OUTLINE, STEM, LEAF = (22, 16, 12, 255), (83, 71, 62, 255), (110, 96, 84, 255)
GOLD = {'#': OUTLINE, 't': STEM, 'l': LEAF, 'k': (74, 58, 24, 255), 'd': (110, 87, 34, 255), 'm': (149, 119, 58, 255), 'h': (184, 154, 86, 255), 'w': (226, 200, 142, 255)}
DULL = {'#': OUTLINE, 't': STEM, 'l': LEAF, 'k': (44, 41, 38, 255), 'd': (62, 58, 54, 255), 'm': (84, 79, 73, 255), 'h': (104, 98, 90, 255), 'w': (118, 112, 103, 255)}


def draw(name, rows, key):
    i = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row[:16]):
            if c in key: i.putpixel((x, y), key[c])
    i.save(f'src/main/resources/assets/darktorch/textures/item/{name}.png')


draw('pool_frog', FROG, FROG_KEY)
draw('evening_apple', APPLE, GOLD)
draw('dull_apple', APPLE, DULL)
