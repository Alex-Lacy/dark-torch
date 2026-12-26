"""Draws the print the second trail in Keter leaves, on top of the pale ash as it is.

    python3 tools/draw_bare_print.py
"""
from pathlib import Path

from PIL import Image

T = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/block/abyss'

# The second trail's own: a bare foot, long and narrow, so that it can't be taken for the boots you came in.
BARE = """
................
....##..#.......
...####.##.#....
...####.##.#.#..
....##....##.#..
.............#..
....#######.....
...##########...
...##########...
....#########...
.....#######....
.......#####....
.......#####....
......######....
......######....
.......####.....
""".split()


def bare_print(ash):
    out = ash.copy()
    px = out.load()
    deep = lambda x, y: 0 <= x < 16 and 0 <= y < 16 and BARE[y][x] == '#'
    for y in range(16):
        for x in range(16):
            if deep(x, y):
                # Shadow under the near lip, and a grain in the rest.
                shade = (112, 110, 107) if not deep(x, y - 1) else (146, 144, 139) if (x * 7 + y * 3) % 5 else (158, 156, 151)
                px[x, y] = (*shade, 255)
            elif deep(x, y - 1):
                px[x, y] = (241, 240, 237, 255)
    return out


bare_print(Image.open(T / 'pale_ash.png').convert('RGBA')).save(T / 'bare_ash.png')
