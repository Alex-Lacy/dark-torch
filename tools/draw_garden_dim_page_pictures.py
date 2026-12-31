"""Paints the small pictures on a Dim's page that tell how it was raised (the Dark Room spec, section 17): its knacks, its firsts, its deeds, its body and flame, and the
callers and their pennants. Each is 16 by 16, painted here by hand, a letter a pixel. Run it from anywhere. First draft art; needs Astra review."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / 'src/main/resources/assets/darktorch/textures/gui/garden/dim'
# What a letter is unless a picture says otherwise. L, M and H are a Dim's edge, its shade and its face; c and k its eyes; y, o and O a belly or a tuft from light to dark.
INK = {'L': 0xE8DCF4, 'M': 0x9080AC, 'H': 0x62567A, 'h': 0x443A58, 'c': 0xFFF4DC, 'k': 0x180F22, 'y': 0xFFD468, 'o': 0xFFA028, 'O': 0xD07014,
       'w': 0xFFFFFF, 'i': 0x3A2A48, 'j': 0x6A5080, 'n': 0x7A4A24, 'N': 0xA8703C, 'g': 0x5C5868, 'G': 0x8C889C, 'r': 0xE04830, 'R': 0xA82C20,
       'b': 0x3C98F0, 'B': 0x2460B0, 'v': 0x9A50E0, 'V': 0x5A2C8C, 'e': 0x60C048, 'E': 0x388030, 't': 0x40C8E8, 'T': 0x2088A8, 'p': 0xE070C0, 'P': 0xA04088}
PICTURES = {}


def picture(name, rows, **ink):
    rows = rows.split()
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), (name, len(rows), [len(r) for r in rows])
    PICTURES[name] = rows, {**INK, **ink}


# ---- The knacks, on paper: a coil, a halo, a tuft gone dim, a drop ----
picture('knack_spring', '''
................ ....iiiiiiii.... ...ivvvvvvvvi... ....iiiiiiVvi... .......iiVvi.... ....iiVvvii..... ...ivvviiii..... ...iViiVvvvii...
....iiiiiiVvvi.. ......iiiVvi.... ...iiVvvvii..... ...ivvviii...... ...iViiiiiii.... ...ivvvvvvvvi... ....iiiiiiii.... ................''', v=0x9C6CE0)
picture('knack_glow', '''
.......OO....... .O.....OO.....O. ..O..........O.. .....OOOOOO..... ....OyyyyyyO.... ...OyywwwwyyO... ...OywwwwwwyO... OO.OywwwwwwyO.OO
OO.OywwwwwwyO.OO ...OywwwwwwyO... ...OyywwwwyyO... ....OyyyyyyO.... .....OOOOOO..... ..O..........O.. .O.....OO.....O. .......OO.......''', O=0xC87010, y=0xFFC040, w=0xFFF4C0)
picture('knack_slip', '''

.........iiiii.. .......iijjjhi.. ......ijjjjhhi.. .....ijjjjhhi... .....ijjhhii.... ....ijjjhi...... ....ijjhhi...... ....ijjhi.......
....ijhhi....... ....i.hhi....... ......h.i....... ....j...h....... ..j...h...j..... .....j...h...h.. ...h....j...j... ................''', j=0x9C8CAC, h=0x6C5C7C)
picture('knack_thirst', '''
.......ii....... .......ii....... ......itti...... ......itti...... .....ittTTi..... .....ittTTi..... ....ittttTTi.... ....ittttTTi....
...itwttttTTi... ...itwttttTTi... ...itwtttTTTi... ...ittwttTTTi... ....ittTTTTi.... .....iTTTTi..... ......iiii...... ................''')

# ---- Its seven firsts, on paper; each has to read as a shape alone, since it is drawn faint until it has happened ----
picture('first_tag', '''
iiiiiiiiiiiiiiii iBBBBBBBBBBBBBBi iBB.oo.BB.oo.BBi iBBBooBBBBooBBBi iBBBooBBBBooBBBi ioBBooBBBBooBBoi iooBBBBBBBBBBooi iooBBooooooBBooi
ioBBooooooooBBoi iBBooooooooooBBi iBBooooooooooBBi iBBooooooooooBBi iBBBooooooooBBBi iBBBBooBBooBBBBi iBBBBBBBBBBBBBBi iiiiiiiiiiiiiiii'''.replace('.', 'B'), B=0x2C2440, o=0xFFC060)
picture('first_seek', '''
nnnnnnnnnnnnnnnn nkkkkkkkkkkkkkkn nkkkkkkkkkkkkkkn nkkkkkkkkyykkkkn nkkkkkkkyyyykkkn nkkkkkkkyooOkkkn nkkkkkkkOoOkkkkn nkkkkkkkhkkkkkkn
nkkkkkkhhkkkkkkn nkkkkkkhkkkkkkkn nkkkkkhhkkkkkkkn nkkckkkkkkckkkkn nkkckkkkkkckkkkn nkkkkkkkkkkkkkkn nkkkkkkkkkkkkkkn nnnnnnnnnnnnnnnn'''.replace('c', 'j'), h=0x9080AC, k=0x1C1428, j=0x6A5A88)
picture('first_drink', '''
.....G.......... ......G......... .....G.......... ................ ....iii......... ....igi......i.. ....iii.....iyi. ....nNn.....iyi.
....nNn....iyooi ....nNn....iyooi ....nNn....iyooi ....nNn....iooOi ....nNn.....iOi. ....nNn......i.. ....nNn......... ....nnn.........''', i=0x3A2A30)
picture('first_ride', '''
...iiii......... ..i....i.....r.. ..iiiiii....ro.. .iggggggi...roor .igyccygi..rooor .igykkygi..royor .igyccygi.rooyyo .igyyyygi.royyyo
.igyyyygi.royyyr .iggggggi..ryyr. .iiiiiiii.nnnnnn ..........nNNNNn .........nNnnnnN .........nnn..nn ................ ................''', g=0x6A6878, k=0x180F22)
picture('first_run', '''
rrr.eee.bbb.yyy. rrr.eee.bbb.yyy. .r...e...b...y.. ................ .nnnnnnnnnnnnnn. .nNNNNNNNNNNNNn. .nNNNNNcNNNNNNn. .nNNNNNccNNNNNn.
.nNNNNNcNcNNNNn. .nNNNNNcNNNNNNn. .nNNNNNcNNNNNNn. .nNNNcccNNNNNNn. .nNNNcccNNNNNNn. .nNNNNNNNNNNNNn. .nnnnnnnnnnnnnn. ................''', y=0xE8A820)
picture('first_five', '''

nnnnnnnnnnnnnnnn nkkkkkkkkkkkkkkn nkkkkokkkkkkkpkn nkkkkokkkkkkpkkn nkbkkkkkkkkkkkkn nkkbkkkkrkekkkkn nLLLLLLLLLLLLLLn nHHHhhhHHHhhhHHn
ncHchchcHchchcHn nkHkhkhkHkhkhkHn nHHHhhhHHHhhhHHn nHbHhohHrHhehHpn nHbHhohHrHhehHpn nHbHhohHrHhehHpn nnnnnnnnnnnnnnnn ................''')
picture('first_show', '''
.......rr....... ......royr...... ......oyyo...... ......oyyo...... .......nn....... .......nN....... .......nN....... .......nN.......
.......nN....... ................ iii.iii..iii.iii iHiiiHi..iHiiiHi ioiiibi..ieiiipi ioi.ibi..iei.ipi iii.iii..iii.iii ................'''.replace('iHiiiHi', 'iHi.iHi').replace('ioiiibi', 'ioi.ibi').replace('ieiiipi', 'iei.ipi'))

# ---- The deeds of the lives after its first ----
picture('deed_learned', '''
.ww...ww........ .cccwccc........ .cccwccc........ ..nnnnn......... ...nNn.......... ...nNn......oo.. ...nNn.....oo... ...nNn.....h....
...nNn...iiiiii. ...nNn...icHcHi. ...nNn...ikHkHi. ...nNn...iHHHHi. ...nNn...iHooHi. ..nnnnn..iHooHi. .nNNNNNn.iiiiii. ................''', w=0xF8ECD0, c=0xC8A878, k=0x180F22)
picture('deed_raced', '''
................ ......b......... ....bb.......... ...i............ .iiiii.......oo. .iHHcHi....oo... .iHHkHi...i..... .iHbbHi.iiiii...
..iiii..iHHcHi.. .i...i..iHHkHi.. ........iHooHi.. G.G......iiii... ..G.G...i....i.. ................ nnnnnnnnnnnnnnnn ................'''.replace('c', 'w'))
picture('deed_elder', '''
....oo.......... ...oyyo......... ...oyyo......... ....oo.......... ....hh.......... ..iiiiii........ .iHHHHHHi..oo... .icHHcHHi.oo....
.ikHHkHHi.h..... .iHHHHHHi.iiiii. iiiHHHHiiiiHHHi. iHiyooyiHiicHci. iHiyooyiHiikHki. iHioooOiHiiyoi.. iiiiiiiiiiiiiii. ................''')

# ---- Its body, on the portraits' dark ground: the same head and the same bent wick over eight ways to have grown ----
HEAD = '........oo...... .......yoo...... ......yoO....... .......M........ ....LLLLLLLL.... ....MHHHHHHM.... ....HccHHccH.... ....HckHHkcH.... '
picture('body_young', '''
................ ................ ................ ........oo...... .......yoo...... ......yoO....... .......M........ ....LLLLLLLL....
....MHHHHHHM.... ....HccHHccH.... ....HckHHkcH.... ....HHHHHHHH.... ....MyooooOM.... ...LMyooooOML... ....HyooooOH.... ....HoooOOOH....''')
picture('body_leaper', HEAD.replace('....MHHHHHHM....', '....MHHHHHHM.oo.').replace('....HccHHccH....', '....HccHHccHLLLL').replace('....HckHHkcH....', '....HckHHkcH.MM.', 1) + '''
....HHHHHHHHLLLL ....MyooooOM.MM. .LLLMyooooOMLLLL LMHHMyooooOMHHML LHHHHyooooOHHHHL LHHHHyooooOHHHHL .LLLLLHooHLLLLL. LMMMMLLLLLLMMMML''')
picture('body_beacon', HEAD + '''
LLLLLLLLLLLLLLLL .MMMMMMMMMMMMMM. ...ggggggggggg.. ...gyyyggyyyyg.. ...gooogoooog... ...ggggggggggg.. .LLLLLLLLLLLLLL. LMMMMMMMMMMMMMML'''.replace('...ggggggggggg..', '...gggggggggg...').replace('...gyyyggyyyyg..', '...gyyyggyyyg...').replace('...gooogoooog...', '...goooggooog...'), g=0x5A4028)
picture('body_cowl', HEAD.replace('....LLLLLLLL....', '.LL.LLLLLLLL.LL.').replace('....MHHHHHHM....', 'L.LLMHHHHHHMLL.L').replace('....HccHHccH....', '..MLHccHHccHLM..').replace('....HckHHkcH....', '..MMHckHHkcHMM..') + '''
..LMHHHHHHHHML.. ..MMMHooooHMMM.. ..LMHyooooOHML.. .LMHHyooooOHHML. .MMHHyooooOHHMM. LMHHHyooooOHHHML LMHHLyooooOLHHML LLLL.LooooL.LLLL''')
picture('body_cask', HEAD + '''
..NNHHHHHHHHNN.. .GGGGyooooOGGGG. .NnNNyooooONNnN. NNnNNyooooONNnNN GGGGGyooooOGGGGG NNnNNyooooONNnNo .NnNNyooooONNnN. .GGGGGoooOGGGGG.''')
picture('body_flicker', HEAD.replace('....', 'xxxx').replace('x', '.') + '''
......HHHH...... ..tLLLyoOLLLLLL. ......yoO..MMMp. .....HyoOH...... LLLLLLyoOLLLt... pMMM..yoO....... ..tLLLyoOLLLLLLL .....pyoOp.MMMMt''', t=0x40B0A0)
picture('body_geyser', HEAD.replace('....LLLLLLLL....', '.bb.LLLLLLLL.bb.').replace('....MHHHHHHM....', 'bwbbMHHHHHHMbbwb').replace('....HccHHccH....', 'b..bHccHHccHb..b').replace('....HckHHkcH....', 'b..bHckHHkcHb..b') + '''
B..bbHHHHHHbb..B w...bbyooObb...w ....BMyooOMB.... .....MyooOM..... ......yooO...... .....LLLLLL..... ..LLLMMMMMMLLL.. .LMMMMMMMMMMMML.''')
picture('body_lighthouse', HEAD + '''
L...HHHHHHHH...L L.L.LyoooOL.LyoL LLLLLyoooOLLLLLL .MMMMyoooOMMMMM. .....yoooO...... ....LyooooOL.... ....HyooooOH.... ..LLLLLLLLLLLL..'''.replace('.LyoL', '.LoOL'), )
picture('body_corona', HEAD + '''
b...HHHHHHHH...b .bb.kkkkkkkk.bb. ...bkkkkkkkkb... bbbokkkkkkkkobbb ...boykkkkyob... .bb.ooyyyyoo.bb. b...OooooooO...b ....HOOOOOOH....''', k=0x120A1A, b=0x5CC0F0)

# ---- Its flame, on paper ----
picture('flame_none', '''
................ ................ .........iiii... .......iiyoOi... ......iyyoOi.... .....iyyoOi..... .....iyoOi...... .....iyoOi......
.....iyoOi...... .....iyoOi...... .....iyoOi...... .....iyoOi...... ....iHHHHHHi.... ...iHHHHHHHHi... ...iHHHHHHHHi... ................''')
picture('flame_warm', '''
.......rr....... .......rr....... ......rOOr...... ......rOOr...... .....rOooOr..... ....rOooooOr.... ....rOoyyoOr.... ...rOoyyyyoOr...
...rOoywwyoOr... ...rOoywwyoOr... ....rOyyyyOr.... .....rrrrrr..... .......hh....... .......hh....... .......hh....... ................''')
picture('flame_cold', '''
..BB........BB.. ..BbB......BbB.. ...BbB....BbB... ...BbtB..BtbB... ....BbtBBtbB.... ....BbttttbB.... .....BbwwbB..... .....BtwwtB.....
.....BbwwbB..... .....BbttbB..... ......BttB...... ......BBBB...... .......hh....... .......hh....... .......hh....... ................''')
picture('flame_strange', '''
......PPP....... .....PpppP...... ......PPP...PP.. ...........PppP. .PP........PppP. PppP........PP.. PppP............ .PP....PP.......
......PppP....PP ......PppP...Ppp ..PP...PP....PP. .PppP....PP..... ..PP....PppP.... ........hPP..... .......hh....... .......hh.......''')

# ---- The six callers, on the dark ground: wild ones, each in its scarf ----
picture('caller_hopper', '''
.rr..........rr. .rr..........rr. ...e........e... ...ee......ee... .....e....e..... ....EeeeeeeE.... ....eHHHHHHe.... ....HccHHccH....
....HckHHkcH.... ....rrrrrrrr.... ...eHyyyyRrHe... ..eeHyooyrrHee.. ..eEHyooyHrHEe.. ..eEHyooyHHHEe.. ..EEEyooyEEEEE.. .EEE........EEE.''', e=0x8CA058, E=0x58683C, H=0x464C38, y=0xF89878, o=0xF07858)
picture('caller_bright_one', '''
......nnnn...... .....n....n..... .....n...yyyy... .....n...ywwy... .....n...ywwy... ...NNNNNNyyyyN.. ...NHHHHHHHHN... ...HcHHHHHHcH...
...HkHHHHHHkH... ..LLLLLLLLLLLL.. ....HooooooHL... ...NowwwwooHLL.. ..NHowwwwooHNL.. ...HooooooOH.... ...HooooooOH.... ...NNooooNN.....''', H=0x5A4438, N=0x9C7C60, n=0x80604A, L=0xE8DC90, o=0xFFDC38, y=0xF8F0A0, w=0xFFF8C0, O=0xD8A820)
picture('caller_shy_one', '''
................ ....RRRRRRRR.... ...rrrrrrrrrr... ...rrrrrrrrrr... ..RRRRRRRRRRRR.. rrrrrrrrrrrrrrrr RRRRRRRRRRRRRRRR ...HHHHHHHHHH...
...HccHHHHccH... ...HkkHHHHkkH... ...LLLLLLLLLL... ....HoyyyoHLL... ...MHoyyyoHMLL.. ...MHoyyyoHM.... ...MHoooooHM.... ...MMHHHHHMM....''', r=0xB45838, R=0x803820, H=0x383E5C, M=0x586088, L=0x98B0C8, o=0x506890, y=0x7C98C8)
picture('caller_sponge', '''
.NNNNNNNNNNNNNN. .NnNNNNnnNNNNnN. .NNNNnNNNNNnNNN. .NHHHHHHHHHHHHN. .NHccHHHHHHccHN. .NHkcHHHHHHkcHN. .NHHHHHHHHHHHHN. eeeeeeeeeeeeeeee
.NbbbbbbbbbbeeN. .NbwbbbbbbbbbeN. NNbbbbbbbbbbbeNN .Nbbbbbbbbwbb.N. .Nbbwbbbbbbbb.N. .NbbbbbbbbbbbNN. .NBBBBBBBBBBBNN. ..NN........NN..'''.replace('.N. ', 'NN. '), N=0xA07838, n=0x684820, H=0x4C3820, b=0x2C98B8, B=0x1C6888, e=0x48D8C8, w=0xA8ECFC)
picture('caller_pair', '''
................ ................ ................ ................ ..pp........pp.. ...p........p... ...PP......PP... .PPPPPP..PPPPPP.
.HcHHcH..HcHHcH. .HkHHkH..HkHHkH. ppppppp..ppppppp .HvvvvH..HvvvvH. .HvvvvHPPHvvvvH. .HvvvvH..HvvvvH. .PVVVVP..PVVVVP. .PP..PP..PP..PP.''', p=0xF4A0D4, P=0x985080, H=0x583048, v=0xC078E8, V=0x8848B0)
picture('caller_unlit', '''
...G.....G...... ..G.......G..... ...G.....G...... ....g.g...g..... ..g..gg..gg..g.. ..gg.gg..gg.gg.. ..gggggggggggg.. ..gHHHHHHHHHHg..
..gHHHHHHHHHHg.. ..gHyyHHHHyyHg.. ..gHyyHHHHyyHg.. .GGGGGGGGGGGGGG. ..gHhhhhhhhhGG.. ..gHhhhhhhhhHGG. ..gHhhhhhhhhHg.. ..gggg....gggg..''', G=0x8480A0, g=0x5C5470, H=0x2C2438, h=0x40364E, y=0xF0E0C0)

# ---- Their pennants, as they hang on the note block ----
SIGNS = {'hopper': (0xF05040, '### #.. ### ..# ###'), 'bright_one': (0xF0C830, '#.# .#. ### .#. #.#'), 'shy_one': (0x7894C8, '### .#. ... #.# ...'), 'sponge': (0x30B8A8, '.#. .#. ### ### .#.'),
         'pair': (0xE878B8, '#.# #.# #.# ### .#.'), 'unlit': (0x6C6080, '.#. ..# .#. .#. ###')}
for who, (rgb, sign) in SIGNS.items():
    rows = [['.'] * 16 for _ in range(16)]
    rows[0] = list('n' * 16)
    for j in range(1, 16):
        half = max(0, (j - 9) * 5 // 6)
        for i in range(2 + half, 14 - half):
            rows[j][i] = 'i' if i in (2 + half, 13 - half) or j == 15 or j > 9 and (i in (3 + half - 1, 12 - half + 1)) else 'f'
    for j, line in enumerate(sign.split()):
        for i, s in enumerate(line):
            if s == '#':
                for q in range(4):
                    x, y = 5 + i * 2 + q % 2, 2 + j * 2 + q // 2
                    if rows[y][x] == 'f':
                        rows[y][x] = 's'
    dark = sum((rgb >> s & 255) * 5 // 10 << s for s in (16, 8, 0))
    picture('pennant_' + who, ' '.join(''.join(r) for r in rows), f=rgb, i=dark, s=0x201828 if who in ('unlit', 'bright_one') else 0xFFF8E8, n=0x8A6A3C)


if __name__ == '__main__':
    for name, (rows, ink) in PICTURES.items():
        im = Image.new('RGBA', (16, 16))
        for y, row in enumerate(rows):
            for x, c in enumerate(row):
                if c != '.':
                    im.putpixel((x, y), (ink[c] >> 16, ink[c] >> 8 & 255, ink[c] & 255, 255))
        im.save(OUT / f'{name}.png')
    print(len(PICTURES), 'pictures')
