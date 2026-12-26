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


def eggs(table):
    """name | ramp, dark to light | up to seven rows across the shell | letter=colour ..."""
    for line in filter(None, map(str.strip, table.splitlines())):
        name, ramp, rows, key = (c.strip() for c in line.split('|'))
        EGGS[name] = (hexes(ramp), rows.split(), {k: tuple(bytes.fromhex(v)) for k, v in (p.split('=') for p in key.split())})


# Everybody else who borrowed one of the game's own eggs: the lower floors' creatures, and the bosses. '.' leaves the shell as it is.
eggs('''
accuser | 1c0d10 341519 54201f 7a2f28 9c4433 | .kkkkkk. kkkkkkkk kW#kk#Wk kkkkkkkk ...rr... ..rrrr.. .rr..rr. | k=120a0d W=f2e2c0 #=e0402c r=e8573a
executioner | 14110f 26201c 3b322c 554940 71635a | .hhhhhh. hhhhhhhh h#YhhY#h hhhhhhhh .hhhhhh. ....wwWW ..wwwWWs | h=0e0b0b #=050405 Y=f0a040 w=8f969c W=d3dade s=6b2020
bailiff | 1b1f26 2b313b 414a57 5d6877 7f8b9b | bbbbbbbb ........ .#Y..Y#. ........ .i.ii.i. .iiiiii. ..iiii.. | b=b98d44 #=0c0d10 Y=fbe7ad i=c9d2da
smith | 2a120c 4a1f12 743019 a04a22 c96b33 | .kkkkkk. kkkkkkkk .Yk..kY. ........ .bbbbbb. bBbbbbBb .bbbbbb. | k=1c1310 Y=ffd76a b=2d211c B=f08a30
hinderer | 1a1516 2e2425 473738 645050 846b6a | cccccccc ..k..k.. .#Y..Y#. ........ c.cc.cc. .cc.cc.c cccccccc | c=8b939c k=0c090a #=0a0708 Y=f2b04c
obelus | 23262b 393e45 555c65 757e88 98a2ac | ...kk... ........ ........ kkkkkkkk ........ ........ ...kk... | k=e06a34
ash_ram | 2a2727 443f3e 625b58 847b76 a89e97 | hH....Hh H.h..h.H Hh....hH .hY..Yh. ........ ...nn... ...rr... | h=4a3d36 H=8d7766 Y=ff9a3c n=17120f r=d8481c
salamander | 3a0f0a 681a0e a02c12 d24a1a f27a2c | y......y .y....y. .#y..y#. ........ .####### ........ y.y..y.y | y=ffd76a #=2a0906
red_rider | 2b0a0b 4c1113 761c1b a32c26 c9483a | .iiiiii. iiiiiiii i#YiiY#i iiiiiiii ...ww... ...ww... ..bwwb.. | i=3a3f47 #=0b0708 Y=ffc060 w=dfe6ea b=b98d44
great_boar | 1c1510 32261b 4c3a28 6b5238 8d6f4d | h.h.hh.h .hhhhhh. .aa..aa. ........ T.####.T TT#nn#TT .T####T. | h=120d0a a=ff9a3c #=3a2a1e n=0c0806 T=efe5cb
horn_gate | 3a240f 5e3d1a 86602c ae8745 d3b06b | ...HH... ..H..H.. .H....H. .H.YY.H. .H....H. .Hk..kH. .H....H. | H=f6df9c Y=fff6cf k=2a180a
lean_kine | 2b2320 473b35 67574e 887668 a99887 | s......s .k....k. .k#..#k. ..k..k.. .k.kk.k. ..nnnn.. ..#..#.. | s=5a4a3c k=3a2f29 #=120d0c n=b58a86
kine | 8f8a80 b7b2a6 d6d1c5 ebe7dd f8f5ee | h......h bb....bb b.k..k.b ........ ..bb.... ..pppp.. ..k..k.. | h=c0a468 b=6b4a34 k=241a16 p=e0a8a0
moon_hare | 7c8798 a3aebd c6cfda e1e7ee f5f8fb | .e....e. .p....p. .p....p. .e....e. .k....k. ...nn... ...##... | e=8f9bab p=e7b9c0 k=2b3a5e n=d98f98 #=8f9bab
selenite | 6e7a92 97a3ba bcc7da dce5f1 f4f8fd | ..ssss.. .s....s. s.k..k.s ........ ..cccc.. c.cccc.c .c.cc.c. | s=3b4a78 k=16204a c=5b6ea8
tide_eel | 0f1d33 1a3150 284b74 3b6b9c 5b94c4 | ........ ..lll... .l...l.. .l.l..l. .l.ll.l. .kl...l. ..lllll. | l=bfe6ff k=08101e
mare | 0a090d 141219 201d28 2e2a3a 41394f | m.mm.mm. mmm.mm.. .W....W. .Wr..rW. ........ .wwwwww. .w.ww.w. | m=5a4b78 W=e8e4ee r=e02c3c w=d9cfc0
pale_enderman | a9a6b4 c4c1cd dad8e0 ecebf0 f9f9fb | ........ ........ ........ PppPPppP ........ ........ ........ | P=7a4ad0 p=c9a2ff
hermit_crab | 5a2a1c 8a4029 b85a38 da7c4e f2a474 | ..ssss.. .sSssSs. sSssssSs ssssssss .k....k. Cc....cC CC....CC | s=8d8168 S=d2c6a4 k=1a0f0c C=e24a2c c=a83420
great_hermit | 5d5246 84765f a89a7d c8bb9d e4dac0 | ..rrrr.. .rwwwwr. rwwiiwwr rwiWWiwr rwwiiwwr .rwwwwr. ..rrrr.. | r=7a3c2c w=6a7a86 i=4a90b0 W=e8f6fa
mill_giant | 5b4632 7a6146 9b7d5c bb9b76 d8bb95 | S......S .S....S. ..SkkS.. ...YY... ..SkkS.. .S....S. S......S | S=f4ecd8 k=2c2018 Y=ffc861
frog_king | 12301a 1f4c28 2f6e38 47944a 6fba63 | y.yYYy.y yyyyyyyy Yk....kY kk....kk ........ .mmmmmm. ..pppp.. | y=d8a93e Y=ffe69a k=0c160c m=173a1e p=c9e6a0
great_beetle | 07100f 0e201e 173531 235048 367668 | ..h..h.. ...hh... g..kk..g .g.kk.g. ..gkkg.. g..kk..g .g.kk.g. | h=a08a4a g=9ff0c8 k=040908
swallower | 2c3238 444c54 606a73 7f8a94 a1acb5 | .k....k. ........ .mmmmmm. mttttttm mrrrrrrm mrrrrrrm .mttttm. | k=e8c878 m=1b1518 t=d8ceb4 r=5a1f28
argus | 3a2f1c 5b4a2c 806a40 a48b58 c6ad78 | .w..w..w wkw.kww. .w..w..k w.kww.w. kw..w.wk .w.wk.w. ..w..w.. | w=fff6da k=1b66a0
astrologer | 141a3a 1f2854 2e3b76 43549c 6276c0 | s..yy..s ..yyyy.. .yyyyyy. .fffffff .#kffk#. ..wwww.. ...ww..s | s=fff2b8 y=c9a044 f=b9a28a #=8f7a66 k=0e1230 w=e8e6f0
felt_dark | 030305 07070b 0c0c12 14141c 1f1f2b | ........ ........ .W....W. ........ ........ ........ ........ | W=d9e2f4
coverer | 6d6670 938c96 b5aeb8 d3cdd6 ece8ee | .W....W. WGW..WGW .WGWWGW. ..WWWW.. .WGWWGW. WGW..WGW .W....W. | W=ffffff G=e0b24a
ladon | 1c2a16 2d4322 446234 61874a 86ac66 | g.g..g.g kg.gg.gk .g.gg.g. ..gggg.. .o.gg.o. oOo..oOo .o....o. | g=c6e07a k=ffcc40 o=c98a1e O=ffe079
chained_dragon | 120c10 1f151a 312026 472f36 644249 | s......s sS....Ss .#Y..Y#. .cc..cc. ..cccc.. .fFffFf. fFffFffF | s=6b8a3a S=d8e070 #=050304 Y=ffb43c c=8a929c f=e0561c F=ffc04a
weeping_mother | 7e8288 9da2a8 bbc0c5 d7dbde eff1f2 | vvvvvvvv vv....vv v.k..k.v v.b..b.v v.b..b.v vv....vv vvvvvvvv | v=2a2c38 k=33363e b=7fa8c8
ziz | 2b333b 434e59 616e7b 8593a0 aebac5 | ..wwww.. .ww..ww. .Yk..kY. ...oo... ..ooOo.. L..oo..L .L.oo.L. | w=eef2f4 Y=f4c94a k=0b0e12 o=c88420 O=f4b94a L=7ed0ff
glutton | 6a3a2c 92543d b87353 d8946f f0b792 | ........ .k....k. ...pp... ........ mmmmmmmm mttttttm .mmmmmm. | k=1e100c p=c86a58 m=3c0f12 t=f6ecd2
atalanta | 6f452a 94613c b98253 d9a473 f0c69a | hhhhhhhh hhghhghh h.k..k.h ........ .wwwwww. wwggggww wwwwwwww | h=5a3214 g=e8c04e k=1f2c18 w=eef0e2
victors_general | 5d4630 7d6246 a08060 c2a27e dfc4a2 | .llLLll. lL....Ll .k#..#k. ........ rBbBBbBr rrBBBBrr rrrBBrrr | l=5b8a34 L=a8cc58 k=3a2818 #=1a1410 r=9a2430 B=e0b04a b=a87a28
lord_of_the_vintage | 5a3044 7c4660 a0647e c0869c dba9ba | lglllgll glPglPlg .k....k. ........ .bbbbbb. bPbPbPbb .bbPbbb. | l=4e7a2a g=7fae44 P=8a3fb4 k=1c0c16 b=3a1826
reveller | 6a4a30 8a6644 ad865e cda77c e6c8a0 | .lPllPl. l.l..l.l .k....k. ..rrrr.. .rrrrrr. ........ ..PPPP.. | l=5b8a34 P=8a3fb4 k=1c120c r=c03a4a
white_knight | 8b929c adb5be ccd3da e6ebef fafcfd | ..iiii.. .iiiiii. iiiiiiii ikkkkkki iiiiiiii ...oo... ..oooo.. | i=b9c4cf k=14181f o=3f6ad0
bramble_husk | 2e2818 4a4128 6a5e3c 8b7e55 aba077 | b..b..b. .b.bb.bt t.bb.b.. .k#..#k. b..bb..b .bb..bb. b..bb..b | b=4a2f1e t=c85a4a k=17130a #=e8b84a
hollow | 3a3326 584e3a 7a6d53 9b8d70 bcae90 | ........ .kk..kk. .kk..kk. ........ ..kkkk.. .kkgkkk. ..kgkk.. | k=0e0b08 g=6fae4a
blossom_skull | 8a8468 aca688 cbc6aa e4e0c8 f6f3e2 | .P.pp.P. PyP..PyP .P....P. .kk..kk. .kk..kk. ...kk... .k.kk.k. | P=f2a0c0 p=d86a98 y=ffe070 k=2a261c
fiery_serpent | 4a0e08 7e1a0c b53012 e25a1c fb8e34 | ........ ..ssss.. .s....s. .s.sss.. ..s...s. .k.....s .ssssss. | s=ffe07a k=2a0604
raven | 0b0c12 141620 20232f 30344a 474d6a | ........ .Yk..kY. ........ ...bb... ..bbbb.. ...bb... .f.ff.f. | Y=e8ecf4 k=000000 b=6a6a72 f=080910
canopy_weaver | 1e2a14 304220 466030 618046 82a162 | w......w .w#..#w. ..#rr#.. .######. ..#rr#.. .w#..#w. w......w | w=e6eedd #=0f150a r=d8483c
hedge_mimic | 173015 25491f 37682c 4d883c 6caa52 | f.g..g.f .g....g. .kY..Yk. g......g .kkkkkk. .ktkktk. g......g | f=f2a0c0 g=1c3a18 k=0b1408 Y=f4e070 t=e8ddb8
dioscurus | 9c958a bdb7ac d9d4ca eeebe4 fdfcf9 | .hhhhhh. hhghhghh ..k..k.. ...gg... ....g... ..gg.... .g...... | h=d8d2c6 g=d8a440 k=38322a
hunter | 9c958a bdb7ac d9d4ca eeebe4 fdfcf9 | hhhhhh.. hh..hhhb .kk...b. .kk..b.g ....g..b ..g...b. .g.....b | h=6b5a48 k=241c16 b=b07a30 g=d8a440
hound | 9c958a bdb7ac d9d4ca eeebe4 fdfcf9 | e......e ee....ee .k....k. ..gggg.. ...nn... ..g..... .g....g. | e=c0b8aa k=38322a n=241c16 g=d8a440
shield_bearer | 9c958a bdb7ac d9d4ca eeebe4 fdfcf9 | .k....k. ..bbbb.. .bBggBb. bBgWWgBb bBgWWgBb .bBggBb. ..bbbb.. | k=38322a b=8a5e24 B=d8a440 g=f6d984 W=ffffff
spear_bearer | 9c958a bdb7ac d9d4ca eeebe4 fdfcf9 | .......G .k..k.GG ......B. ..g..B.. ....B... ..gB.... ..B..... | G=f6d984 B=a87a30 k=38322a g=d8a440
putto | b08a78 d0a996 ebc7b4 f8dfd0 fff1e8 | .yyyyyy. yYyyyYyy ..k..k.. .p....p. ...mm... W......W WW....WW | y=c89030 Y=f6d070 k=3a2c4a p=f0a090 m=c05850 W=ffffff
hierophant | 9c958a bdb7ac d9d4ca eeebe4 fdfcf9 | ..gGGg.. .gGrrGg. .gggggg. ..k..k.. ..wwww.. .rwwwwr. rr.ww.rr | g=b88428 G=f6d984 r=a83240 k=38322a w=ffffff
acolyte | 9c958a bdb7ac d9d4ca eeebe4 fdfcf9 | .hhhhhh. hh....hh h.k..k.h h......h hh.ff.hh .h.FF.h. .hhwwhh. | h=7a5a8a k=241c2a f=ffb040 F=ffe9a0 w=ffffff
greater_ophan | 6a4a14 94691e c08f30 e2b752 f8dc88 | ..bbbb.. .bYkkYb. bYb..bYb bk.WW.kb bYb..bYb .bYkkYb. ..bbbb.. | b=7a5214 Y=fff6d0 k=1b3f8a W=ffffff
seraph | b84a18 dc7426 f4a03c fdc868 fff0b8 | w......w Ww....wW .Ww..wW. ..kWWk.. .Ww..wW. Ww....wW w......w | w=e84a20 W=fff8dc k=4a1408
heron | 5b6d7c 7b8f9e 9db0bd bfcfd8 dfe9ee | cc...... .ccc.... ..k..... ooo..... OOOOoo.. ........ ..w.w.w. | c=1f2c3a k=0e141a o=c88a30 O=f0bc58 w=f4f8fa
dew_frog | 1c4a48 2c6a64 429086 62b4a6 90d6c6 | WW....WW Wk....kW ........ .mmmmmm. ..d....d .dD..dD. ..d...d. | W=dff6ee k=0e2422 m=174440 d=a8ecf6 D=ffffff
rain_jelly | 24507c 3a74a6 5a9ccc 86c2e6 b8e2f6 | ..WW.... .W...... ........ pppppppp .p.pp.p. .p..p.p. p..p..p. | W=ffffff p=d8f4ff
unicorn_at_bay | 9fa9a8 bcc6c4 d6dedb ebf0ed fbfdfb | ......pq .....pq. ....pP.. r..qp... .r.##... mMr..... mm.r.... | p=fff4d6 P=ceac62 q=a88a48 r=b02a34 #=28202c m=a4b4c2 M=d2dde6
amanuensis | 5a4436 80624c a8836a c9a58a e4c8ad | .f.f.f.. .f.f.f.f .f.f.f.f ffffff.f ffffffff .kkkkkk. ..QQQQ.. | f=6e503e k=231d33 Q=e9e0c2
chashmalim | 3c1e08 71400e b0701a e6a634 ffe08a | W......W .W.oo.W. .WoOOoW. .oOwwOo. .WoOOoW. .W.oo.W. W......W | W=fff6cc o=c8641a O=ffb83c w=ffffff
concordancer | 4a4d53 686c73 8b9096 aeb3b8 cfd3d6 | ..kkkk.. .kKKKKk. .K#KK#K. ..KKKK.. .bbbbbb. bBWbbWBb bbbbbbbb | k=5e636b K=c9bfa8 #=17171c b=8c3a3a B=e8dcc0 W=3d5a86
eel_mother | 080d14 101a26 1b2a39 2a3f50 40596a | k......k .k.kk.k. .Y....Y. ........ rrrrrrrr tkttkttk rrrrrrrr | k=05080d Y=f0f2dc r=7a2632 t=e6e6da
lamp_eater | 6a6456 8b8472 aea68f cdc6ad e6e0ca | b......b .b....b. .kk..kk. .kk..kk. ...rr... ..ryyr.. ...rr... | b=5a4a36 k=0c0a0c r=6a3020 y=ffd86a
molten_calf | 7a3206 b85c0c e88c1c ffb93c ffe488 | h......h hh....hh .k....k. ...W.... ..OOOO.. .OkOOkO. ..OOOO.. | h=fff2b0 k=4a1c04 W=ffffff O=c86a10
moon_man | 12141f 1e2233 2e344b 414a66 5a6585 | ........ .kkkkkk. .kFFFFk. .k#FF#k. ........ .lWWl... .lWWl.dd | k=0b0c14 F=c9ccd2 #=181a26 l=3a3d49 W=e8f2ff d=c4c8d0
lilith | 0a0910 14121e 211d30 322c46 494162 | Y..YY..Y YYYYYYYY .vvvvvv. .v####v. .v#gg#v. .v####v. .vvvvvv. | Y=d8b45a v=b9b2cc #=050408 g=f4ecd0
separator | 120c0e 231718 382524 4f3733 695049 | .hhhhhh. hh####hh h######h h######h r.r..r.r .rr.rr.. r..r..r. | h=6b5650 #=080506 r=ff6a2c
tide_hunter | 0a121a 14232e 213845 33525f 4e7280 | s.s.s.s. s.s.s.s. ssssssss .w....w. ..w..w.. rrrrrrrr .t.tt.t. | s=b59f78 w=cfd8d8 r=6e222c t=e8e6da
unkindness | 060608 0e0e13 171820 232530 343747 | ..W..W.. .y....y. W.bbbb.W .b....b. ..W..W.. ..bbbb.. W..yy..W | W=f2f0dc b=000002 y=b99b52
wrestler | 8a929f abb3be ccd2d8 e6eaec fafbfa | ........ .iiiiii. ii....ii i.k.gg.i i...g..i ii.gg.ii .iiiiii. | i=27304a k=343846 g=e0a838
jackal | 2a221a 43362a 5e4c3a 7a6550 98826a | e......e ee....ee .Y....Y. .kY..Yk. ...##... ...##... t.t..t.t | e=1c1611 Y=ffc45a k=140f0b #=0c0908 t=e8dcc0
arrow_snake | 0e0f14 191b22 262933 363a47 4a4f5e | ......O. ....bbkO ...b...r ...b.... bbbb.... ........ b.b.b.b. | b=8d8674 O=ff8a2a k=050507 r=c8321c
hairy_one | 33231a 4d3627 6b4c36 8a6649 a98360 | h......h hh....hh .h.hh.h. .k....k. ........ ..rrrr.. .r.rr.r. | h=77736c k=120b08 r=b8261c
screech_owl | 2c2833 423c4b 5b5465 777082 948da0 | .wwwwww. wwwwwwww wkkwwkkw wkYwwYkw .wwbbww. ..wbbw.. ........ | w=efe9da k=16121a Y=c8a24a b=8a7a5c
vulture | 1b1719 2c2629 40383b 574c50 6f6267 | ...pp... ..pppp.. ..kppk.. ...oo... .rrrrrr. rRrRrRrR ........ | p=c9847a k=120c0c o=d8b070 r=cfc4b0 R=a89c88
rust_ostrich | 4a1c0c 702c12 9a421c bf5d2a dc8448 | .WW..WW. .Wk..kW. ...oo... ...pp... ...pp... ..pYYp.. .f.ff.f. | W=fff2c8 k=120a08 o=d8a448 p=b98a7c Y=ffb43c f=43180a
''')


for name, spec in EGGS.items():
    egg(name, *spec)
