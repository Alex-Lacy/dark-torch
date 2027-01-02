"""Run from any directory to rebuild the three Backstabber textures."""
from pathlib import Path
from random import Random
from PIL import Image

TEX = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"
skin = Image.new("RGBA", (64, 64))
fade = Image.new("RGBA", skin.size)
palette = dict(zip("0123456789abcdefiGgSstWE", """
10121e 171a29 1e2233 25293b 2d3144 383d52 474e65 596178
69728a 7b849b 8f99af a3aec1 b5c2d1 737b91 80889d 8a93a7
101118 392e31 594348 606e86 889eb5 b2c8d8 d2e4ec f6fcff""".split()))
rng = Random(225)


def paint(u, v, rows, level, spread=19):
    """One irregular cell shares a threshold, including its projecting pixels."""
    w, h = len(rows[0]), len(rows)
    seeds = [(x+rng.random()*2.4, y+rng.random()*2.4, rng.randint(-spread, spread))
             for x in range(0, w, 2) for y in range(0, h, 2)]
    for y, row in enumerate(rows):
        assert len(row) == w
        for x, key in enumerate(row):
            if key == '.':
                continue
            _, cy, jitter = min(seeds, key=lambda p: (x+.5-p[0])**2+(y+.5-p[1])**2)
            alpha = min(253, max(1, round(level(min(cy, h))+jitter)))
            skin.putpixel((u+x, v+y), (*bytes.fromhex(palette[key]), 255))
            fade.putpixel((u+x, v+y), (255, 255, 255, alpha))


def box(u, v, w, h, d, start, top, bottom, sides):
    def order(y):
        return 69+5.4*(start+y)
    paint(u+d, v, top, lambda y: order(0))
    paint(u+d+w, v, bottom, lambda y: order(h))
    for width, rows in zip((d,w,d,w), sides):
        assert len(rows)==h and len(rows[0])==width
        paint(u, v+d, rows, order)
        u += width


face = """22222222 23333332 35677653 36deeed3 37ieei73 37eiie73 36deeed3 35677653""".split()
box(0,0,8,8,8,0, ["55555555"]*8, ["22211222"]*8,
    [["45555554"]*8, face, ["45555554"]*8, ["55566555"]*8])
crown = """89999998 999aa999 9aa99aa9 a999999a a998899a 99999999 aaaaaaaa bbcbbcbb""".split()
rim = ["bbaaaabb","a9....9a","9......9","9......9","9......9","8......8","8......8","7......7"]
profile = """899999aa 8899999a 78889989 77888889 87788879 88778878 98877778 89887667""".split()
nape = """99999999 89999998 88899888 78888887 67788776 86777768 98666689 89866898""".split()
box(32,0,8,8,8,0,crown,["........"]*8,
    [profile,rim,[r[::-1] for r in profile],nape])

chest = """77622677 89822898 89722798 98622689 96422469 63322336
33222233 32222223 32211223 22211222 22222222 12222221""".split()
mantle = """89877898 98966989 87988978 86999968 768aa867 43899834
33388333 32377323 32262223 32212223 22222222 12222221""".split()
flank = """7887 8898 8798 7687 4264 2222 2222 2112 2112 2112 1221 1111""".split()
box(16,16,8,12,4,8,["77888877"]*4,["11111111"]*4,[flank,chest,flank,mantle])
sleeve = """9998 a989 9879 8679 6328 3226 3222 3222 2222 2232 2222 1112""".split()
outer = """999a 8999 7799 6488 3267 3222 3222 2222 2223 2223 2222 1111""".split()
box(40,16,4,12,4,8,["8999","999a","99aa","aaa9"],["1111"]*4,
    [outer,sleeve,flank,["8999","9899","9778","8746","6322"]+outer[5:]])
leg = """2221 3221 3321 3221 3221 2221 2221 3221 3221 2221 1111 1001""".split()
box(0,16,4,12,4,20,["1111"]*4,["0000"]*4,
    [outer[5:9]+["2222","2222","2222","3222","3222","2222","1111","1001"],
     leg,["1111"]*12,[r[::-1] for r in leg]])

# Preserve the draft's grip and guard rectangles. The two long sides
# of the blade run in opposite directions around its one-pixel tip.
paint(0,32,["G"*10,"g"*10,"GGgGGgGGgG","ggGggGggGg","G"*10],lambda y:36,4)
paint(0,38,["SSSSSS","stssst","SSSSSS","555555"],lambda y:27,3)
paint(12,32,["........"+r+"........" for r in
             ["sE","sE","5E","sE","5E","sE","sW","SW"]]+
      [".W5t5ttt" + "s" + "ttt5t5W." + "s",
       "WEEEEEEWWWEEEEEEEW"],lambda y:14,7)

egg = """......7777......
.....7aaab7.....
....7abbbaa7....
...79a9999a97...
...9a766667a9...
..79a6dddd6a97..
..89eedeedee98..
..89eeieeiee98..
..78eeeiieee87..
...87edddde78...
...7876666787...
....678888765...
.....56666567...
..........675...
.........565....
................""".split()
icon = Image.new("RGBA",(16,16))
for y,row in enumerate(egg):
    assert len(row)==16
    for x,k in enumerate(row):
        if k!='.':
            icon.putpixel((x,y),(*bytes.fromhex(palette[k]),255))
skin.save(TEX/"entity/chokmah/backstabber.png")
fade.save(TEX/"entity/chokmah/backstabber_fade.png")
icon.save(TEX/"item/backstabber_spawn_egg.png")
