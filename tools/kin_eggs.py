"""Spawn eggs for the creatures in kin.py: an egg in the creature's own colours with its one odd thing on the shell. Run from the repository root."""
from pathlib import Path

from PIL import Image

import kin
import kin_skins as skins

ITEMS = Path('src/main/resources/assets/darktorch/textures/item')
# How wide the egg is on each of its rows, and where it sits.
ROWS = (4, 6, 8, 8, 10, 10, 12, 12, 12, 12, 12, 10, 10, 8)
B, F, I, C = kin.BRASS, kin.FLAME, kin.IRON, kin.CLOTH
EGGS = {
    'snuffer': (skins.SOOT, ('...bb...', '..bBBb..', '.bBBBBb.', 'bBBBBBBb', '........', '.##..##.', '.#a..a#.'), {'b': B[2], 'B': B[4], '#': (3, 3, 4), 'a': (150, 158, 170)}),
    'pitch_creeper': (skins.TAR, ('...f....', '...F....', 'pppppppp', 'p.pp.p.p', 'p.a..a.p', '...pp...', '..aFFa..'), {'f': F[4], 'F': F[2], 'p': kin.PITCH[4], 'a': F[1]}),
    'lamp_bearer': (skins.CLAY, ('..iiii..', '..iGGi..', '.iGggGi.', '.iGggGi.', '.iGGGGi.', '..iiii..'), {'i': I[1], 'G': (255, 196, 84), 'g': (255, 244, 200)}),
    'torch_eater': (skins.BURNT, ('.a....a.', '........', '#t#tt#t#', '#foFFof#', '#oFffFo#', '#t#tt#t#', '.######.'), {'a': F[2], '#': (18, 9, 8), 't': kin.BONE[4], 'f': F[1], 'F': F[2], 'o': (96, 26, 10)}),
    'blind_archer': (skins.OLDBONE, ('B......B', 'BB....BB', 'cccccccc', 'CcCccCcC', 'BB....BB', 'B..##..B', '..#.#.#.'), {'B': B[3], 'c': C[2], 'C': C[1], '#': (30, 26, 23)}),
    'pitch_bow': (skins.OLDBONE, ('.f.f.f..', '.F.F.F..', '.w.w.w..', 'iiiiiii.', 'iFifiFi.', 'ifiFifi.', '.iiiii..'), {'f': F[4], 'F': F[1], 'w': kin.WOOD[4], 'i': I[2]}),
    'shade_spider': ([(4, 3, 6), (8, 6, 11), (13, 10, 17), (20, 16, 25), (30, 25, 36)], ('#.#..#.#', '.#.##.#.', '#.####.#', '.######.', '#.####.#', '.#.##.#.', '#.#..#.#'), {'#': (58, 50, 68)}),
    'dark_walker': (skins.TIMBER, ('b..b..b.', '.b.bb.b.', '..bb.b..', '...bb...', '.y....y.', '........', '...##...'), {'b': kin.CHAR[5], 'y': (232, 236, 244), '#': (5, 4, 5)}),
    'night_hag': (skins.MOURN, ('hhhhhhhh', 'hmmmmmmh', 'hmrmmrmh', 'hmmmmmmh', 'hhm##mhh', 'h.h..h.h'), {'h': kin.HAIR[4], 'm': kin.BONE[4], 'r': (226, 44, 44), '#': (24, 16, 22)}),
    'cinder_mite': (skins.CINDER, ('..f.....', '.aF...f.', '...FaaF.', '..aF..a.', '.f..a...', '....Ff..'), {'f': F[3], 'F': F[2], 'a': F[0]}),
    'blackwater_bogged': (skins.BLACKWATER, ('...ppp..', '..ppPpp.', '...ss...', 'wwwwwwww', 'w.ww.w.w', '.##..##.', '.#a..a#.'), {'p': kin.PALLID[3], 'P': kin.PALLID[5], 's': kin.PALLID[2], 'w': kin.WEED[2], '#': (5, 7, 9), 'a': (150, 176, 170)}),
    'frozen': (kin.ICE[:5], ('.w...I..', 'wI..IiI.', '..IIiiI.', '.I##.##I', 'Iiwa.awI', '.Ii##iI.', '..IIII..'), {'w': (250, 254, 255), 'I': kin.ICE[4], 'i': kin.ICE[1], '#': (30, 44, 62), 'a': (24, 36, 54)}),
    'dew_bee': (skins.DEWY, ('dddddddd', '...ww...', '..wWWw..', 'dddwwddd', '........', '##....##', 'w#....#w'), {'d': (40, 46, 62), 'w': kin.ICE[3], 'W': (250, 254, 255), '#': (22, 26, 38)}),
    'city_cat': (skins.SMOKE, ('e......e', 'eeg..gee', '........', '.ga..ag.', '.##..##.', '...pp...', 'bBrBbBrB'), {'e': (30, 24, 23), 'g': (238, 190, 78), 'a': (12, 9, 9), '#': (14, 11, 11), 'p': (120, 78, 70), 'b': B[2], 'B': B[4], 'r': (120, 38, 34)}),
    'unicorn': ([(96, 118, 118), (138, 158, 156), (176, 194, 190), (206, 220, 214), (234, 240, 232)], ('......pq', '.....pq.', '....pP..', '...qp...', '.mm.....', 'mMm.##..', 'mm......'), {'p': (255, 244, 214), 'P': (206, 168, 112), 'q': (232, 206, 158), 'm': (52, 66, 84), 'M': (84, 104, 124), '#': (30, 38, 50)}),
    'tree_serpent': ([(23, 24, 26), (35, 36, 39), (49, 51, 56), (68, 71, 76), (91, 95, 101)], ('.##.....', '#nk##...', '.nn..##.', '...##..#', '.##...##', '#...##..', '.###....'), {'#': (152, 156, 161), 'n': (192, 193, 194), 'k': (18, 19, 21)}),
    'boar': ([(28, 25, 20), (44, 39, 30), (62, 54, 41), (82, 71, 53), (104, 91, 68)], ('h.h.hh.h', '.hh.h.h.', 'a......a', '#......#', '..####..', 'T.#nn#.T', 'tT####Tt'), {'h': (20, 18, 15), 'a': (240, 158, 52), '#': (22, 19, 16), 'n': (120, 88, 74), 'T': (222, 210, 176), 't': (168, 150, 112)}),
}


def egg(name, ramp, rows, colours):
    im = Image.new('RGBA', (16, 16))
    for y, w in enumerate(ROWS):
        x0 = 8 - w // 2
        for x in range(w):
            across, down = (x + 0.5) / w * 2 - 1, y / (len(ROWS) - 1)
            t = 3.6 - 2.1 * max(0, across + 0.15) - 1.7 * max(0, down - 0.35) + (0.9 if across < -0.25 and 0.12 < down < 0.45 else 0)
            if x in (0, w - 1) or y in (0, len(ROWS) - 1):
                t -= 1.6
            im.putpixel((x0 + x, y + 1), (*ramp[max(0, min(len(ramp) - 1, round(t)))], 255))
    top = 5 if len(rows) < 7 else 4
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.' and im.getpixel((4 + x, top + y))[3]:
                im.putpixel((4 + x, top + y), (*colours[ch], 255))
    im.save(ITEMS / f'{name}_spawn_egg.png')


for name, spec in EGGS.items():
    egg(name, *spec)
