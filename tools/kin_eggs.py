"""Spawn eggs for the creatures in kin.py: an egg in the creature's own colours with its one odd thing on the shell. Run from the repository root."""
from pathlib import Path

from PIL import Image

import kin
from sculpt import hexes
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
    'grey_owl': (hexes('2d3238 434a51 5f676e 80888e a3aaae'), ('.dd..dd.', 'd..dd..d', 'dYYddYYd', 'dYYddYYd', '.d.kk.d.', '..d..d..', '.d.dd.d.'), {'d': (45, 50, 56), 'Y': (255, 252, 236), 'k': (43, 42, 40)}),
    'glimmer_beetle': (hexes('0e1320 182036 26324f 3b4b70 5d7198'), ('l..ll..l', '...ll...', '...Wl...', 'l..ll..l', '...ll...', 'l..ll..l', '...ll...'), {'l': (7, 9, 15), 'W': (255, 255, 250)}),
    'wheel_mite': (hexes('3b3f44 565b60 74797c 94999a b5b9b7'), ('..bYYb..', '.bYkkYb.', 'b.YkkY.b', 'b......b', 'b......b', '.b....b.', '..bbbb..'), {'b': (150, 120, 66), 'Y': (246, 232, 178), 'k': (66, 60, 40)}),
    'sin_eater': (hexes('17181d 23252c 32353e 454953 5b606b'), ('.sPPPPs.', 'sssPPsss', '.sssPss.', '..ffff..', '..eFFe..', '..ffff..', '.r....r.'), {'s': (98, 83, 64), 'P': (99, 44, 79), 'f': (138, 118, 106), 'F': (169, 148, 138), 'e': (214, 204, 176), 'r': (23, 24, 29)}),
    'black_dog': (hexes('0b0b0f 131319 1d1d25 2b2b35 3d3d49'), ('e......e', 'ee....ee', '........', '.YY..YY.', '.Yy..yY.', '...##...', '..####..'), {'e': (5, 5, 7), 'Y': (236, 212, 140), 'y': (255, 246, 210), '#': (4, 4, 6)}),
    'pale_fish': (hexes('9aa3a8 b7bfc2 d0d6d6 e4e8e6 f4f6f2'), ('........', '..v..f..', '.ssv.ff.', '.s...fff', '.ssv.ff.', '..v..f..'), {'v': (196, 170, 172), 's': (154, 163, 168), 'f': (140, 152, 160)}),
    'white_hart': (hexes('8b949b a9b2b7 c3cacc d9dedd eaedea'), ('h.h..h.h', 'hh.hh.hh', '.h....h.', '.hh..hh.', '.k....k.', '........', '...nn...'), {'h': (146, 141, 128), 'k': (26, 28, 40), 'n': (42, 44, 50)}),
    'golden_deer': (hexes('4d3820 6b5030 8a6a40 a88555 c4a273'), ('h.h..h.h', 'hh.hh.hh', '.h....h.', '.hh..hh.', '.k....k.', '........', '...nn...'), {'h': (236, 208, 138), 'k': (20, 14, 10), 'n': (32, 24, 17)}),
    'peacock': (hexes('0b1c33 12305a 1a4a86 2468ad 3f8fc9'), ('G.G..G.G', 'gBg..gBg', '.g.GG.g.', '...gBg..', 'G...g..G', 'gBg..gBg', '.g....g.'), {'G': (250, 214, 104), 'g': (100, 165, 111), 'B': (18, 48, 90)}),
    'sword_crow': (hexes('08080a 101013 1a1a20 27272f 383842'), ('........', '..w.....', 'bb......', 'bbb..f..', '....f.ff', '...f.ff.', '....ff..'), {'w': (214, 178, 150), 'b': (80, 80, 92), 'f': (60, 60, 70)}),
    'mill_sheep': (hexes('6f7178 90939a b0b3b8 cdcfd2 e6e7e6'), ('..tttt..', '.tTTTTt.', 'tttttttt', '..####..', '..y##y..', '..####..', '........'), {'t': (92, 102, 110), 'T': (169, 179, 184), '#': (46, 43, 44), 'y': (206, 180, 96)}),
    'moon_dog': (hexes('2c3344 46506a 6a7690 94a0b6 bfc9d8'), ('.hHHHHh.', 'h......h', 'H.Y..Y.H', 'H......H', 'h..##..h', '.h.##.h.', '..hhhh..'), {'h': (150, 180, 230), 'H': (206, 226, 252), 'Y': (246, 250, 255), '#': (20, 22, 34)}),
    'enchanter': (hexes('2a1b33 40294d 5b3b69 7a5589 9c78a8'), ('mmmm....', 'mmm.....', 'wwwwwwww', 'mmm..b..', 'mm......', 'm....b..', 'rr......'), {'m': (74, 94, 66), 'w': (230, 229, 222), 'b': (240, 210, 138), 'r': (165, 74, 73)}),
    'filer': (hexes('4c4139 6f5c4c 88735f a08a73 b7a288'), ('rrrrrrrr', '.PPPPPP.', '.PPPPPP.', '.#PPPP#.', '.#PPPP#.', '.PPPPPP.', '.P.PP.P.'), {'r': (126, 70, 62), 'P': (232, 222, 192), '#': (30, 26, 34)}),
    'shelver': (hexes('4c4139 6f5c4c 88735f a08a73 b7a288'), ('dddddddd', 'dG.G.Gdd', 'dGGdGdGd', 'dGdGdGGd', 'dddddddd', '.rrbbgg.', '.rrbbgg.'), {'d': (72, 58, 48), 'G': (255, 233, 168), 'r': (90, 38, 40), 'b': (42, 64, 88), 'g': (54, 73, 46)}),
    'bookworm': (hexes('8e7d5c b09f7a cdbf9b e2d8ba f1ebd6'), ('........', '.--.---.', '........', '---.--..', '..hhhh..', '..h##h..', '..j..j..'), {'-': (146, 128, 104), 'h': (74, 44, 28), '#': (20, 14, 14), 'j': (143, 96, 64)}),
    'wall_ear': (hexes('6d6558 8b8272 a89f8c c2baa6 d8d1bf'), ('..eeee..', '.e....e.', '.e.ee.e.', '.e.#e.e.', '.ee#..e.', '..e..ee.', '..eee...'), {'e': (240, 236, 222), '#': (24, 20, 20)}),
    'paper_skeleton': (hexes('74583a 84704e b6a27e d6c6a4 ece2c8'), ('--.---.-', '........', '.##..##.', '.##..##.', '...##...', '-.---.--', '.#.#.#..'), {'-': (116, 96, 74), '#': (22, 18, 28)}),
    'ink_silverfish': (hexes('06071a 0e122c 1a224e 2e3a78 6070b0'), ('...w....', '..ll....', '........', '.llll.w.', '........', 'llllll..', '..w.....'), {'l': (10, 12, 34), 'w': (190, 204, 250)}),
    'ivory_hare': (hexes('866a46 ac9268 ccb78e e2d2ae f4ead0'), ('.e....e.', '.e....e.', '.ee..ee.', '........', '.ll..ll.', '...nn...', '..c.....'), {'e': (134, 106, 70), 'l': (110, 86, 54), 'n': (150, 110, 80), 'c': (134, 106, 70)}),
    'ivory_selenite': (hexes('866a46 ac9268 ccb78e e2d2ae f4ead0'), ('...H....', '..HHs.H.', '.HHss.Hs', '.HsssHHs', '..ll.ll.', 'c.......', '.c......'), {'H': (252, 246, 228), 's': (160, 134, 94), 'l': (110, 86, 54), 'c': (134, 106, 70)}),
    'drowned_moth': (hexes('5a626d 7c8590 a1a9b1 c6cbcf e2e5e5'), ('.f....f.', '..f..f..', 'wwwbbwww', 'wkwbbwkw', 'wwwbbwww', '.wwbbww.', '...bb...'), {'f': (90, 98, 109), 'w': (226, 229, 229), 'k': (60, 66, 76), 'b': (124, 133, 144)}),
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
