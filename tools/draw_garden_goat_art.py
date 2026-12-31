"""First draft by Opus. NEEDS ASTRA REVIEW.

The flat art of the goats' fold: the post and what's tied to it, the red thread, the grooming card and page, and one small picture for each
mark. Every picture is drawn here by hand, a letter to a pixel. Run from the repository root: python3 tools/draw_garden_goat_art.py

The card is 176 by 166. Its four rows (horns, fleece, legs, eyes) begin at y 22, 56, 90 and 124, each 28 high, and each has its own sign at
x 9, y + 6, so the pictures go from x 34."""
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures')
INK = {c: tuple(bytes.fromhex(h)) for c, h in dict(
    k='12151d', K='262b36', b='38424f', B='5d6c82', q='8290a6',                      # wool
    r='9c2408', o='e2560e', O='ff9222', y='ffd868',                                  # fire
    w='ffffff', W='dbe7ee', s='a9bccb', S='6f8296',                                  # white things
    g='2f5a26', G='58983e', l='9ccf66',                                              # green
    h='7d6f5b', H='b9aa8a', i='ece2c8',                                              # horn
    t='0d3a44', T='1fb8b4', u='8af5e6',                                              # sculk
    p='b23a74', P='f08ab4', n='54402c', N='8d6c45', L='b8935f',                      # petal, wood
    m='3b3532', M='6f645c', a='a3978d', d='7d1018', D='c9262a', E='f0594a',          # soot, red
    c='2f5f7c', C='79bcd6', v='5438b8', V='b4a0ff', z='9a6a1c', Z='e6b440', Y='ffe99a',
    x='2c7a4c', X='9fe39a', e='f6da70', f='d9b9a0', F='6b4a34').items()}


def put(im, rows, dx=0, dy=0, swap=None):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            ch = (swap or {}).get(ch, ch)
            if ch != '.' and 0 <= x + dx < im.width and 0 <= y + dy < im.height:
                im.putpixel((x + dx, y + dy), (*INK[ch], 255) if isinstance(ch, str) else (*ch, 255))
    return im


def outlined(im, dark=(24, 20, 24)):
    """A dark line round it, as the mod's items have, tinted by what it goes round."""
    out = im.copy()
    for y in range(im.height):
        for x in range(im.width):
            if im.getpixel((x, y))[3]: continue
            near = [im.getpixel((x + i, y + j)) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + i < im.width and 0 <= y + j < im.height]
            near = [n for n in near if n[3]]
            if near: out.putpixel((x, y), (*(int(d * 0.6 + sum(n[k] for n in near) / len(near) * 0.22) for k, d in enumerate(dark)), 255))
    return out


def picture(*layers, line=True):
    im = Image.new('RGBA', (16, 16))
    for layer in layers: put(im, *layer)
    return outlined(im) if line else im


WOOL = ('...bBb.bBb..', '.bBqBbBqBbb.', 'bBqBbbBBbbbk', '.BBbkkbBBbb.', 'bBbbBBbbbBbk', 'bbbBqBBkbbbk', '.bbBBBbbkBb.', 'kbBbbbkbBBbk', 'kbbkbbbkbbkk', '.kbbkbBbbkk.', '..kb.kbb.k..')
EYE = ('...ssss...', '.ssWWWWss.', 'sWWWWWWWWs', 'sWWWWWWWWs', 'WWWWWWWWWW', 'WWWWWWWWWW', 'sWWWWWWWWs', 'sWWWWWWWWs', '.ssWWWWss.', '...ssss...')
LEG = ('..bBBb..', '..bBBb..', '..bBbb..', '..bBbb..', '..bBbb..', '..bBbk..', '..bBbk..', '..bBbk..', '..bBbk..', '..bbkk..', '.hHHhh..', '.hHhhh..')
BUD = ('...i', '..Hi', '.HHi', '.hHH', 'hhHH')

MARKS = {
    'burned': [(WOOL, 2, 3, {'b': 'K', 'B': 'm', 'q': 'M'}), (('.......O', '...O..OO', '..OO..yO', '..yO.OyO', '...yO.y.', '..Oy.oO.', '.oO...yO', '..o..Oy.', '...oOo..', '...o.oo.', '..o....o'), 4, 1)],
    'blasted': [(('.....a..a.....', '..a.aaMaa.a...', '...aaMaaaMa.a.', '.aaMaaMMaaaa..', '..aMaaaaaMaaa.', 'aaaaaMaaMaaMa.', '.aMaaaMaaaaaaa', 'aaMMaaaaMaaMM.', '.aaaMaMaaaMMa.', '..MaaaaaMMaMa.', '.a.MMaMaaMM..a', '..a.mMMMmM.a..', '....m..m......'), 1, 1)],
    'drowned': [(WOOL, 2, 1, {'b': (47, 108, 118), 'B': (75, 143, 148), 'q': (168, 216, 204), 'k': (29, 76, 88)}), (('....GG..', '...GlG..', '..GGg...', '..lG.G..', '..GGGG..', '...GG...', '..gGl...', '..GG....', '...GG...', '...gG...', '....G...'), 5, 1), (('C.........C', 'w....C....w', 'C....w.....', '.....C.....'), 3, 12)],
    'frozen': [(WOOL, 2, 1, {'b': 's', 'B': 'W', 'q': 'w', 'k': 'S'}), (('sWs.sW.sWs', 'sWs.sW.sWs', '.W..sW.sW.', '.w...W..W.', '.....w..w.'), 3, 11)],
    'sculked': [(WOOL, 2, 2, {'b': 't', 'B': 't', 'q': 'c', 'k': 'k'}), (('.....u....', '..T.......', '......Tu..', '.u....T...', '...T......', '.......u.T', 'T..uT.....', '........T.', '..T...T...', '.....u....'), 3, 3)],
    'fell': [(('..........wW..', '........wwWs..', '.......wWWs...', '.....wwWsWs...', '....wWWsWs....', '...wWWsWWs....', '..wWWsWWs.....', '..wWsWWss.....', '.wWsWWs.......', '.wsWWs........', '.WsWs.........', '.Hss..........', 'H.............'), 1, 1)],
    'webbed': [(('W......W......', '.W.....W.....W', '..W..WWWWW..W.', '...WW..W..WW..', '...WW..W..WW..', '..W..WWWWW..W.', '..W..W.W.W..W.', 'WWWWWWWwWWWWWW', '..W..W.W.W..W.', '..W..WWWWW..W.', '...WW..W..WW..', '..WWW..W..WW..', '.W...WWWWW..W.', 'W......W.....W'), 1, 1)],
    'mauled': [(('.GGGGll.', '.GlGGGG.', '.gGGGlG.', 'iii.iiii', '.cCcCCc.', '.cCCcCc.', '.cccCCc.', 'ii.iiiii', '.gGGlGG.', '.gGGGGg.', '.hHHHhh.', '.hHhhhh.'), 4, 2, {'.': '.'})],
    'struck': [(('.w.......w..', 'wCw.....wCw.', '.wH.....Hw..', '..HH...HH.w.', '..hHH..HHwCw', '...hH.HHh.w.', '...hHHHHhHH.', '....hHHhHh..', '....hHHHh...', '....hHHh....', '....hHHh....', '..bBBbbBBb..', '...bbbbbb...'), 2, 1)],
    'shot': [(('........iH....', '.......iHH....', '......iHHh....', 'D.D...HHHh....', 'DwDw.iHHh.....', '.wDwNLLNNNNSs.', 'DwDwnNNnNNNsWw', 'D.D..HHh...Ss.', '.....hHHh.....', '.....hHHhh....', '....bhHHhhb...', '...bBBbbbBBb..', '....bbbbbbb...'), 1, 1)],
    'thrown': [(('....HHHHHH....', '..HHiiiiHHHh..', '.HiiHHHHhhHHh.', '.HiHhhhhhhhHHh', 'HiHh.....hhHHh', 'HiHh.HHHh.hHHh', 'HiH.HiiHHh.hHh', 'HiHhHHhhHh.hHh', 'hHHhhh.hHh.hHh', '.hHHh..HHh.hHh', '..hHHHHHh.hHHh', '...hhhhh..hHh.', '..........hh..'), 1, 1)],
    'pricked': [(('...PP.PP...', '..PPPYPPP..', '...PYYYP...', '..PPPYPPP..', '...PGlPP...', '....GlGw...', 'lG.wGlG..l.', 'Gg..GlGw.Gg', 'GG.wGlGgGGg', 'wGGGGlGggg.', '...wGlG....', '....GlGw...', '...wGlg....', '....Ggg....'), 2, 1)],
    'wheel': [(('.....OyO.....', '..OOOo.oOOO..', '.Oo...o...oO.', '.O..o.o.o..O.', '.o...www...o.', 'O...wwwww...O', 'yooowwkwwoooy', 'O...wwkww...O', '.o...www...o.', '.O..o.o.o..O.', '.Oo...o...oO.', '..OOOo.oOOO..', '.....OyO.....'), 1, 1, {'w': 'e', 'o': 'O', 'O': 'o'}), (('YY', 'Y.'), 6, 6)],
    'dark': [(EYE, 3, 3, {'s': 'Z', 'W': 'Y'}), (('..ww..', '.wwww.', 'kkkkkk', 'kkkkkk'), 5, 5), (('....y....', '.........', '.........'), 3, 0), (('y............y', '..............', '..............', '..............', '..............', '..............', '..............', '..............', '..............', 'y............y'), 1, 3)],
    'dizzy': [(('...XXXXXX...', '.XXxxxxxxXX.', '.XxXXXXXXxX.', 'XxXXxxxxXXxX', 'XxXxXXXXxXxX', 'XxXxXxxXxXxX', 'XxXxXxXXxXxX', 'XxXxXxxxxXxX', 'XxXXXXXXXXxX', '.XxxxxxxxxXX', '.XXXXXXXXXX.', '...XXXXXX...'), 2, 2)],
    'hungry': [(('...YYYYYY...', '.YYkkkkkkYY.', '.YkwwkkkkkY.', 'YkwwwwkkkkkY', 'YkwwwwkkkkkY', 'YkkwwkkkkkkY', 'YkkkkkkkwkkY', 'YkkkkkkwwwkY', 'YkkkkkkkwkkY', '.YkkkkkkkkY.', '.YYkkkkkkYY.', '...YYYYYY...'), 2, 2)],
    'chokmah': [(('.....vv.....', '...vvVVvv...', '..vVwwwwVv..', '..VwwvvwwV..', '.vwwvvvvwwv.', '.VwwvkkvwwV.', '.VwwvkkvwwV.', '.vwwvvvvwwv.', '..VwwvvwwV..', '..vVwwwwVv..', '...vvVVvv...', '.....vv.....'), 2, 2)],
    'binah': [(LEG, 0, 2, {'b': 'k', 'B': 'c', 'k': 'k', 'H': 'S', 'h': 'c'}), (LEG, 7, 2, {'b': 'k', 'B': 'c', 'k': 'k', 'H': 'S', 'h': 'c'}), (('.....w.......w..', '..wwww...wwww...', '..wiww...wwiw...', '..w..w.....w....'), 0, 5)],
    'daat': [(WOOL, 2, 4, {'b': (112, 112, 112), 'B': (158, 158, 158), 'q': (206, 206, 206), 'k': (74, 74, 74)}), (('.E....E..', 'E.D..D.E.', 'D..DD..D.', '.DDdDDD..', '..DdD....', '.D...D...', '.d....D..'), 4, 1)],
    'chesed': [(('.....sWW......', '...sWwwwWs....', '..sWwwwwwWWs..', '.sWwwwWwwwwWs.', '.SssWWssWWssS.', '..SSSsSSSSSS..', '..............', '..C..C..C..C..', '.C..C..C..C...', '..............', '..C..C..C..C..', '.GlG...GlG....', 'GGGlGGGGlGGlG.', '.gGggGgGggGgg.'), 1, 1)],
    'gevurah': [(WOOL, 2, 2, {'b': 'd', 'B': 'd', 'q': 'D', 'k': 'k'}), (('....O....', '...OO..O.', '.O.OyO.O.', '.OOyyOOO.', '.OyywyyO.', '..OywyO..', '...OyO...', '....O....'), 3, 4)],
    'tiferet': [(('.........ii.', '........iiH.', '.......iiZH.', '......iiZH..', '.....iiHZ...', '....iiHZH...', '....iHZHH...', '...iiZHH....', '...iHHZH....', '...iHHZZh...', '...iHZHHh...', '..iiZHHHh...', '..iHHHHhh...'), 2, 1)],
    'netzach': [(('n.........n.', 'nN...n...Nn.', '.nN.n...NnN.', 'n.nN...Nn..n', '.nnN..Nn.n..', '...nNNN.....', 'n...NN...n..', '.nn.nN..n...', '...nNNnn....', '....nN......', '....nN......', '...nNN......'), 3, 3), (('..D.D..', '.DEDED.', 'DEEZEED', '.DZYZD.', '.dDDDd.', '..ddd..'), 7, 1)],
    'hod': [(WOOL, 2, 1, {}), (('iiii.....', 'iiii.iiii', 'iiHi.iiii', 'iiii.iiHi', 'HHHH.iiii', '.....iiii', '..iiiHHHH', '..iiii...', '..iiHi...', '..iiii...', '..HHHH...'), 4, 4), (('.D......', '......D.', '........', '........', '........', '........', '...D....'), 4, 3)],
    'yesod': [(EYE, 3, 3, {'s': 'S', 'W': 'k'}), (('...www..', '.wwwW...', '.wwW....', 'wwW.....', 'wwW.....', '.wwW....', '.wwwW..s', '...wwws.'), 4, 4), (('w..........', '...........', '...........', '...........', '...........', '...........', '...........', '...........', '...........', '...........', '...........', '..........w'), 2, 2)],
    'malkuth': [(('rrRrrrwooOoow', 'rRrrRrioOoooo', 'RrrRrrwoooOoo', 'rrrrrRiooOooO', 'rRrrRrwOoooOo', 'rrRrrriooOooo', 'wiwiwiwiwiwiw', 'cCcccciKkkkKk', 'ccCccCwkkKkkk', 'CccccciKkkkkK', 'ccCccCwkkkKkk', 'cCccccikKkkkk', '.cc.cc.kk.kk.'), 1, 1, {'r': (146, 73, 43), 'R': (184, 104, 62), 'o': (102, 112, 52), 'O': (142, 154, 80), 'c': (206, 168, 62), 'C': (240, 210, 116), 'k': (40, 38, 46), 'K': (72, 69, 80)})],
    'laden_horns': [(('......i......', '..i..iHi..i..', '..Hi.HHh.iH..', 'i.hH.HHh.Hh.i', 'Hi.H.hHh.H.iH', '.HhHbbhbbHhH.', '.bbBBbBbBBbb.', 'bBqBbBqBbBqBb', '.bBbbBbBbbBb.', '..bbkbbbkbb..', '....kkkkk....'), 1, 3)],
    'laden_eyes': [(('......yyy......', '..yy..ywk..yy..', '..wk..yyy..wk..', '...............', '.YYYYY...YYYYY.', '.YwkkY...YwkkY.', '.YkkkY...YkkkY.', '.eeeee...eeeee.', '...............', '.yy.........yy.', '.wk..k...k..wk.', '......kkk......'), 0, 2)],
}


def noise(seed):
    r, at = random.Random(seed), {}

    def f(x, y, sx, sy):
        x, y = x / sx, y / sy
        i, j = math.floor(x), math.floor(y)
        u, v = (t * t * (3 - 2 * t) for t in (x - i, y - j))
        g = lambda a, b: at.setdefault((a, b, sx, sy), r.uniform(-1, 1))
        return (g(i, j) * (1 - u) + g(i + 1, j) * u) * (1 - v) + (g(i, j + 1) * (1 - u) + g(i + 1, j + 1) * u) * v
    return f


GRAIN = [tuple(bytes.fromhex(h)) for h in '3c342d 4e443a 625748 776a58 8b7e6a a09480'.split()]
YARN = [tuple(bytes.fromhex(h)) for h in '5c0c14 8c161e b8242a dc4038'.split()]


def post():
    n, im = noise(5), Image.new('RGB', (16, 16))
    for y in range(16):
        for x in range(16):
            t = 2.9 + 1.5 * n(x, y, 1.4, 9) + 0.6 * n(x + 40, y, 3, 3)
            if x in (5, 10) and n(x, y, 1, 4) > -0.5: t -= 1.6       # splits
            im.putpixel((x, y), GRAIN[max(0, min(5, round(t)))])
    im.putpixel((8, 12), GRAIN[0]); im.putpixel((7, 12), GRAIN[1]); im.putpixel((8, 11), GRAIN[1]); im.putpixel((8, 13), GRAIN[4])
    # Three turns of thread, each a little askew, and lying over one another.
    for turn, y0 in enumerate((4, 6, 8)):
        for x in range(16):
            y = y0 + ((x + turn * 5) % 16 > 9)
            im.putpixel((x, y), YARN[3 if (x + turn) % 3 == 0 else 2])
            im.putpixel((x, y + 1), YARN[1 if (x + turn) % 3 else 0])
    return im


def post_top():
    n, im = noise(8), Image.new('RGB', (16, 16))
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) + 0.35 * math.hypot(x - 7.5, y - 7.5) + 0.5 * n(x, y, 3, 3)
            im.putpixel((x, y), GRAIN[max(0, min(5, round(3.6 + 1.1 * math.sin(d * 2.4) + 0.4 * n(x, y, 1, 1) - (1.4 if x in (0, 15) or y in (0, 15) else 0))))])
    for x, y in ((8, 7), (9, 6), (10, 6), (11, 5), (7, 8), (6, 9)): im.putpixel((x, y), GRAIN[0])
    return im


KNOT = ('.3.....2..', '3.3...2.2.', '2..3.2..2.', '2..232..1.', '.2212321..', '...1331...', '..232123..', '.21.2..12.', '.1..1...2.', '....0...1.', '...1....0.')


def knot(ramp):
    im = Image.new('RGBA', (16, 16))
    for y, row in enumerate(KNOT):
        for x, ch in enumerate(row):
            if ch != '.': im.putpixel((x + 3, y + 3), (*ramp[int(ch)], 255))
    return im


def paper(w, h, seed, rows=()):
    """Old parchment, darker to its edges, which aren't quite straight."""
    n, im = noise(seed), Image.new('RGBA', (256, 256))
    r = random.Random(seed)
    ramp = [tuple(bytes.fromhex(c)) for c in '5a4530 7a6040 a3875c bfa477 cdb488 d8c29a e2cfaa'.split()]
    for y in range(h):
        for x in range(w):
            e = min(x, y, w - 1 - x, h - 1 - y)
            bite = max(0, round(1.1 * n(x, y, 5, 5) + 0.8 * n(x, y, 13, 13)))
            if e < bite: continue
            t = 5 + 0.7 * n(x, y, 23, 17) + 0.5 * n(x, y, 6, 5) + 0.35 * n(x, y, 2, 1.5)
            t = 0.4 if e == bite else 1.6 if e == bite + 1 else min(t, 3.3 + 0.35 * (e - bite))
            if abs(n(x + 300, y, 31, 27)) < 0.012: t -= 0.8                      # creases
            im.putpixel((x, y), (*ramp[max(0, min(6, round(t + r.uniform(-0.18, 0.18))))], 255))
    for y0, sign in rows:
        for x in range(32, w - 9):
            for y in range(y0, y0 + 28):
                c = im.getpixel((x, y))
                f = 0.9 if y in (y0, y0 + 27) or x in (32, w - 10) else 0.955
                im.putpixel((x, y), (*(int(v * f) for v in c[:3]), 255))
        for x in range(34, w - 11):                                             # a running stitch in the red thread
            if x % 6 < 3: im.putpixel((x, y0 + 27), (158, 66, 56, 255))
        for j, row in enumerate(sign):
            for i, ch in enumerate(row):
                if ch != '.': im.putpixel((9 + i, y0 + 6 + j), (*((104, 80, 54) if ch == '#' else (150, 122, 86)), 255))
    return im


SIGNS = (
    ('............#...', '....##......##..', '..####......###.', '.###+........###', '###+.........###', '###..........###', '###+........+###', '.###+......+###.', '..###+....+###..', '...###+..+###...', '....###..###....', '....###..###....', '...##########...', '..#++++++++++#..'),
    ('.....####.......', '...##++++##.##..', '..#++##+++##++#.', '.#++#++#++++#++#', '.#+++##+++#++#+#', '#+##++++##+##++#', '#+#+#++#++#+++#.', '#++##+++##+++##.', '.#+++#++++##++#.', '.#+##++##++++#..', '..##++++++###...', '....######......'),
    ('..####....####..', '..#++#....#++#..', '..#++#....#++#..', '..#++#....#++#..', '..#++#....#++#..', '..#++#....#++#..', '..#++#....#++#..', '..#++#....#++#..', '..####....####..', '.#####...#####..', '.##.##...##.##..'),
    ('................', '.....######.....', '...##++++++##...', '..#+++####+++#..', '.#+++######+++#.', '#+++########+++#', '.#+++######+++#.', '..#+++####+++#..', '...##++++++##...', '.....######.....'),
)


def main():
    def save(im, name):
        f = OUT / f'{name}.png'
        f.parent.mkdir(parents=True, exist_ok=True)
        im.save(f)
    save(post(), 'block/garden_goat_post')
    save(post_top(), 'block/garden_goat_post_top')
    save(knot(YARN), 'block/garden_goat_knot_red')
    save(knot([tuple(bytes.fromhex(h)) for h in '9a968e c4c1b8 e4e2da fdfcf6'.split()]), 'block/garden_goat_knot_white')
    notch = Image.new('RGBA', (16, 16))
    put(notch, ('kkkkkk', 'FNNNNF', '.nLLn.'), 5, 7, {'k': (34, 27, 22), 'F': (52, 42, 34), 'N': (150, 122, 86), 'n': (120, 98, 72), 'L': (186, 158, 116)})
    save(notch, 'block/garden_goat_notch')
    thread = ('....EEEEE.....', '..EDDDDDDDE...', '.EDd.....dDE..', '.Dd.......dD..', 'ED.........DE.', 'DD.........dD.', 'Dd.........dD.', 'DD.........DD.', 'dD........dD..', '.DDd.....dDd..', '..dDDEDDDDd...', '....dDEDd.....', '...DEd.dDE....', '..Dd.....dDE..')
    save(picture((thread, 1, 1)), 'item/garden_goat_thread')
    gui = 'gui/garden/goat/'
    save(paper(176, 166, 21, [(22 + 34 * i, s) for i, s in enumerate(SIGNS)]), gui + 'card')
    save(paper(176, 166, 34), gui + 'page')
    save(picture((('......Y.......', '......Y.......', '.....YYZ......', '.....YYZ......', 'YYYYYYYZZZZZz.', '.YYYYYYZZZZz..', '...YYYYZZz....', '...YYYYZZz....', '..YYYYZZZZz...', '..YYZz.zZZz...', '.YZz.....zZz..', '.z.........z..'), 1, 2)), gui + 'lead_star')
    save(picture((('...aaaaa...', '..aaMMMaa..', '.aaM...Maa.', '.aM.....aa.', '........aa.', '.......aaM.', '......aaM..', '.....aaM...', '.....aM....', '.....MM....', '...........', '.....aa....', '.....MM....'), 2, 1), line=False), gui + 'mark_unknown')
    for name, layers in MARKS.items():
        im = Image.new('RGBA', (16, 16))
        for layer in layers: put(im, *layer)
        save(outlined(im), f'{gui}mark_{name}')


if __name__ == '__main__':
    main()
