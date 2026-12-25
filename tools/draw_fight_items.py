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
OUTLINE, STEM, LEAF = (22, 16, 12, 255), (83, 71, 62, 255), (110, 96, 84, 255)
# Gold where the last light is on it, going through rose to violet where it isn't.
GOLD = {'#': (34, 18, 26, 255), 't': STEM, 'l': LEAF, 'k': (74, 40, 72, 255), 'j': (112, 54, 78, 255), 'd': (160, 78, 74, 255), 'n': (196, 122, 62, 255), 'm': (214, 158, 62, 255), 'h': (240, 200, 98, 255), 'w': (255, 240, 184, 255)}
EVENING = '''
................
........##......
.......#tt#.....
......#tl##.....
....##.t#.##....
...#mm#t#mmn#...
..#mhhmmmmnnd#..
.#mhwhhmmmnndj#.
.#mhhhmmmnnddj#.
.#mhhmmmmnddjj#.
.#mmmmmmnnddjk#.
..#nmmmnnddjk#..
..#dnnnnddjjk#..
...#dddddjjk#...
....##jjkk##....
......####......
'''.strip('\n').split('\n')
# Ash, and cracked down the side.
CRACKED = '''
................
........##......
.......#tt#.....
......#tl##.....
....##.t#.##....
...#mm#t#mmm#...
..#mhhmmm#mdd#..
.#mhwhmm##mddd#.
.#mhhmmm#mmddd#.
.#mhmmm##mdddd#.
.#mmmm#h#mdddk#.
..#mmmm#hmddk#..
..#dmmm#mddkk#..
...#dddd#dkk#...
....##kk#k##....
......####......
'''.strip('\n').split('\n')
DULL = {'#': OUTLINE, 't': STEM, 'l': LEAF, 'k': (52, 49, 52, 255), 'd': (78, 74, 76, 255), 'm': (108, 103, 101, 255), 'h': (136, 130, 124, 255), 'w': (160, 154, 146, 255)}


def draw(name, rows, key):
    i = Image.new('RGBA', (16, 16))
    for y, row in enumerate(rows):
        for x, c in enumerate(row[:16]):
            if c in key: i.putpixel((x, y), key[c])
    i.save(f'src/main/resources/assets/darktorch/textures/item/{name}.png')


draw('pool_frog', FROG, FROG_KEY)
draw('evening_apple', EVENING, GOLD)
draw('dull_apple', CRACKED, DULL)
