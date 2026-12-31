"""Item sprites for the parts a yard child can wear or hold that are no item of Minecraft's or of ours already.
First draft by Opus, needs Astra review. Run from the repository root."""
import json
from pathlib import Path

from PIL import Image

R = Path('src/main/resources/assets/darktorch')
# Rows are set in the middle of the sprite. Those marked half are the left side, and the right is its mirror image.
# Each colour is a letter; edges are darkened afterwards, more below and to the right than above and to the left.
PARTS = {
    'leaf_hat': ('g e8ab2c l f6c94a v ffe58a s 7a4210', 0, ['.........ss.....', '........s.......', '........s.......', '......ggvgg.....', '....ggglvlggg...', '..ggglgglvglggg.', '.gglgglgvgglgglg', 'gglgglglvlglggg.', 'gggggggvgggggg..', '.gg.ggglggg.gg..', '.....gg.gg......']),
    'scarf': ('w 372950 k 291e3b p d7d3ca', 0, ['...wwwwwwwww....', '..wkwkwkwkwkw...', '.wkwkwkwkwkwkw..', '.kwkw.....wkwk..', '.wkwkwkwkwkwkw..', '..wkwkwkwkwkw...', '...wkwkw.wkwk...', '...kwkw...kwkw..', '...wkwk...wkwk..', '..kwkw.....kwkw.', '..wkwk.....wkwk.', '..pppp.....pppp.', '..p.pp.....pp.p.']),
    'mask': ('o d97413 l f8a73d d b85a0b k 2b140a g 2c6625 s 553720', 0, ['.......gg.......', '......gg........', '...oldoldold....', '..oldoldoldol...', '.soldoldoldols..', 'ssokkoldolkkoss.', '..okkkldokkko...', '..oldolkoldol...', '..okldoldolko...', '..okkokkkokko...', '...okkkokkko....', '....oldoldo.....']),
    'snail': ('r c24a3e l fb8f76 d 8e2f2a b e8b49c p f8d3bd', 0, ['....rrrr........', '..rrllllrr...b.b', '..rlddddlr...b.b', '.rldllllddr..b.b', '.rldldddldr..bbb', '.rldldlldlr..bpb', '.rlddlllldr.bbp.', '..rlddddlrrbbpb.', '.bbrrrrrrbbbpb..', 'bpppppppppppb...', '.bbbbbbbbbbb....']),
    'ash_cap': ('a b8b5ae l d6d3cb w ecebe6 d 8f8c86', 1, ['.......l', '.....llw', '....laww', '...laaaw', '..laaaaa', '..laaaal', '.laadaaa', '.daaaaad', 'wwwwwwww', 'wwlwwwlw', '.wwwwwww']),
    'broken_toy': ('w b99763 l e6cb98 d 8f7146 r a51f20 k 3d2716', 0, ['...lww..........', '..lwwww.........', '.lwkwwwk........', '..wwwww..k......', '....ww..k.k.....', '...rrrrrr.......', '...rrrrrrr..ww..', '..wwrrrrrr.www..', '.ww.lwwwww......', '.w..ww..ww......', '....ww..k.......', '...kwwk...ww....', '....kk...kwwk...', '..........kk....']),
    'star_wreath': ('b 5a6372 g 727c8c y e9e3c0 w ffffff', 1, ['.....y..', '....ywy.', '..g..ygb', '.y.gb.bg', 'ywybg...', '.ygb....', '.bg.....', '.gb.....', '.bg.....', '.ygb....', 'ywybg...', '.y.gb.bg', '.....ygb', '....ywy.', '.....y..']),
    'glimmer_beetle': ('d 2c3a52 b 46608a l 86a8cf w e8f2fb k 1c2230', 1, ['...k....', '....k...', '.....kkk', '.....kdd', '.k..kddd', '..kdbbbk', '...blbbk', 'kkdlwbbk', '...blbbk', '..kdbbbk', '.k.dbbbk', '....dbbk', '...k.ddk', '..k.....']),
    'skipping_stone': ('s 4d535a l 7d858d w a8afb5 d 2c3035', 0, ['......llllll....', '...llllwwwllls..', '..lllwwllllllss.', '.llslllllsssssss', '.sssssssssssssdd', '..sssddsssssddd.', '....dddddddd....']),
    'raven': ('k 23252c b 363b48 l 56607a y b8a262 w e8e6da', 0, ['.....bbbb.......', '....blllbb......', '....bwkbbb......', 'yyyybkkbbbb.....', '..yybbbbbbbb....', '.....bbblbbbb...', '.....bblkbbbbb..', '......bblkkbbbb.', '......bbblkkkbbb', '.......bbbbkkkbb', '........bbbb.kkk', '.......y..y...kk', '......yy.yy.....']),
    'grey_apple': ('a 8f9293 l b7babb w d9dbdb d 6b6e70 s 553720 g 6c7863', 0, ['........s.gg....', '.......s.ggg....', '....aa.saagg....', '...allaaaaaa....', '..alwwlaaaaaa...', '..alwllaaaaad...', '..allllaaaaad...', '..aalaaaaaadd...', '..aaaaaaaaadd...', '...aaaaaaadd....', '...aaaaaaddd....', '....aad.ddd.....']),
    'small_serpent': ('g 6f7f6a l 98a78d d 4b5847 r a51f20 k 1f2420', 0, ['....ggg.........', '...glkgg........', 'rr.glllgg.......', '..rggggllg......', '......dgllg.....', '.......dglg.....', '......dgllg.....', '...ggggglgd.....', '..gllllggd......', '.gllggdd........', '.gllg....ggg....', '.dgllgggglllg...', '..dgllllllggdg..', '...ddgggggd..gg.']),
    'rain_hat': ('r 8a9a62 l b3bd83 d 66744a w 7fa9bd', 1, ['.......l', '......lr', '.....lrr', '....lrlr', '...lrdlr', '..lrdlrr', '.lrdlrdl', 'lrdlrdlr', 'rrrrrrrr', '.w...w..', 'w...w..w', '....w...']),
    'frog': ('g 5f8f8a l 8ab8ae d 41696a k 1b2626 w dfe8d8 y d9c777', 1, ['..ll....', '.lyyl...', '.lkkl..g', '.gllgggg', '.ggggggg', '.gkggggg', '..gkkkkk', 'ggwwwwww', 'glgwwwww', 'glggwwww', 'ggdggwww', '.dd.ddgg', 'ggg.gg..']),
    'tongs': ('i 525d6d l 94a2b2 d 2d3440 e c23f15 y ee7420', 0, ['...........eey..', '..........eyye..', '.........eeye...', '....ll...i..e...', '...li...li.ii...', '..li...li.li....', '..i...li.li.....', '..ii.li.li......', '...iiddli.......', '....iddi........', '...li.i.........', '..li.li.........', '.li.li..........', 'li.li...........', 'i.li............', '..i.............']),
    'gilt_circlet': ('g b28f52 l d9bd83 w f1e2b6 d 7d6233 j 8c4b3a', 1, ['.......j', '......jw', '...l..lj', '...g..gg', '.l.gl.gw', '.glgggll', '.glllggj', '..gllllj', '..dggggg', '...ddddd']),
    'hand_mirror': ('g b28f52 l d9bd83 d 7d6233 m a9bcc6 w eef5f6 s 7f939f', 0, ['.....ggggg......', '...ggmmmmmgg....', '..gmmmmwwmmmg...', '..gmmmwwmmmmg...', '.gmmmwwmmwmmmg..', '.gmmwwmmwwmmsg..', '.gmmwmmwwmmssg..', '..gmmmwwmmssg...', '..gmmmwmmsssg...', '...ggmmsssgg....', '.....ggggg......', '......lgd.......', '......lgd.......', '......lgd.......', '.....lgggd......', '......ggd.......']),
    'skipping_vine': ('g 6b7350 l 919a6c w b99763 d 8f7146 f d9cfae', 0, ['.....gggggg.....', '...ggllglllgg...', '..gl.f....g.lg..', '.gl..........lg.', '.lgg.........gl.', '.gl.........fgl.', '.lg..........lg.', '.gl.........ggl.', '.lgf.........lg.', '.gl..........gl.', '.ww..........ww.', '.wd..........wd.', '.wd..........wd.', '.wd..........wd.', '.wd..........wd.']),
    'bee': ('y d9a83c l f1cd74 k 33261c w dfe6ea v b7c4cc', 0, ['....www..ww.....', '...wvvwwwvw.....', '...wvvvwvvw.....', '....wvvwvw......', '...kkwwwwyy.k...', '.kyykkyykkyyk...', 'kkyykkyykkylly..', 'kkyykkyykkykky..', '.kyykkyykkykky..', '..yykkyykkyyy...', '....k..k..k.....']),
    'paper_hat': ('p e7e4db w f7f5ee s c3bfb2 i 8b93a0', 1, ['.......w', '......wp', '.....wpp', '....wppp', '...wppip', '..wppipp', '.wpppppp', 'wwwwwwww', 'wppppppp', 'pssssssp', '.sssssss']),
    'paper_bird': ('p e7e4db w fbfaf5 s c3bfb2 d a19d90', 0, ['ww..........ww..', 'wpw........wpw..', '.wppw.....wpps..', '..wppw...wpps...', '..wpppw.wpps....', '...wpppwppss....', '...wpppppsss..w.', 'sw..wppppssspwp.', '.sswwpppssspps..', '...ssppsssps....', '.....sssss......', '......ss........', '.......s........']),
    'shell_hat': ('v 7f7393 l a99cbb w d6cbe0 d 574c69', 1, ['.......w', '......lv', '......vd', '.....wlv', '.....lvv', '....vddd', '...wllvv', '...lvvvv', '..vddddd', '.wlllvvv', '.lvvvvvv', 'vvddddvv', 'wllvvvvv']),
    'moon_ball': ('m c9ccd8 l e8eaf0 w ffffff c a5a9b9 d 84889b', 0, ['.....mmmmmm.....', '...mmllllmmm....', '..mllwwlllmmm...', '.mllwwllccmmmc..', '.mlwwlllccmmmc..', 'mmllllllmmmmccd.', 'mlllccllmmmmccd.', 'mllccccmmmcmccd.', 'mmlccccmmmmmccd.', '.mmmccmmmmmccd..', '.mmmmmmmccmccd..', '..cmmmmmcccdd...', '...ccccccddd....', '.....ddddd......']),
    'miners_candle': ('b 6f5d4b l 987f67 d 41352b c e6dcc0 s c7b893 y f5c65a o e08a35 w fff3c4 i 7a746c', 0, ['.......o........', '.......y........', '......oyo.......', '......ywy.......', '......owo.......', '.......k........', '......ccs.......', '......ccs.......', '.....iccsi......', '....biiiiib.....', '...blbbbbbbb....', '..blbbbbbbbdb...', '..blbbbbbbbdb...', '.ddddddddddddd..', 'lbbbbbbbbbbbbbd.']),
    'clod': ('b 57483a l 88745f d 3a2d23 p a08c75 g 6c7863', 0, ['......g.g.......', '.....ggg.g......', '....bblbbb......', '..bbllbbbbbb....', '..blpbbbbdbbb...', '.bbllbbbddbbbb..', '.bbbbbpbbbbbdd..', '.bdbbbbbbbpbdd..', '.bddbbblbbbbdd..', '..dbbbbbbddbd...', '..ddbdbbbddd....', '....dddddd..d...', '.b...........b..'])}
THIN = {'tongs', 'skipping_vine', 'star_wreath'}


def main():
    for name, (tones, half, rows) in PARTS.items():
        words = tones.split()
        colours = {k: tuple(bytes.fromhex(h)) for k, h in zip(words[::2], words[1::2])}
        colours.setdefault('k', (43, 36, 32))
        rows = [r.ljust(8, '.') + r.ljust(8, '.')[::-1] if half else r for r in rows]
        assert all(len(r) == 16 for r in rows) and len(rows) <= 16, (name, [(i, len(r)) for i, r in enumerate(rows) if len(r) != 16])
        im, y0 = Image.new('RGBA', (16, 16)), (16 - len(rows)) // 2
        solid = lambda x, y: 0 <= x < 16 and 0 <= y < len(rows) and rows[y][x] != '.'
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == '.': continue
                k = 1.0
                if name not in THIN: k = 0.66 if not solid(x, y + 1) or not solid(x + 1, y) else 0.84 if not solid(x - 1, y) or not solid(x, y - 1) else 1.0
                im.putpixel((x, y0 + y), (*(round(v * k) for v in colours[ch]), 255))
        full = f'garden_yard_{name}'
        for folder in ('textures/item', 'models/item', 'items'): (R / folder).mkdir(parents=True, exist_ok=True)
        im.save(R / f'textures/item/{full}.png')
        (R / f'models/item/{full}.json').write_text(json.dumps({'parent': 'minecraft:item/generated', 'textures': {'layer0': f'darktorch:item/{full}'}}, indent=1) + '\n')
        (R / f'items/{full}.json').write_text(json.dumps({'model': {'type': 'minecraft:model', 'model': f'darktorch:item/{full}'}}, indent=1) + '\n')


if __name__ == '__main__':
    main()
