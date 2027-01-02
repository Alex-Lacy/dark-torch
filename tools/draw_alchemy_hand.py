"""Hand pixel maps for Dark Torch. Run with Pillow, optionally --proof DIR."""
from pathlib import Path
import argparse
from PIL import Image, ImageColor, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"
pictures = {}


def sprite(name, colors, rows, size=18, edge="20182e"):
    # Dots are air. # is a hand-placed interior contour.
    palette = dict(zip("123456789ABCDEFGHI", colors.split()))
    palette["#"] = edge
    lines = rows.strip().splitlines()
    w, h = max(map(len, lines)), len(lines)
    margin = int(bool(edge))
    assert max(w, h) + 2 * margin <= size, name
    art = Image.new("RGBA", (size, size))
    pixels = {}
    for j, line in enumerate(lines):
        for i, c in enumerate(line):
            if c != ".":
                pixels[i + (size-w)//2, j + (size-h)//2] = palette[c]
    if edge:
        for x, y in pixels:
            for p in ((x-1,y), (x+1,y), (x,y-1), (x,y+1)):
                art.putpixel(p, ImageColor.getcolor("#"+edge, "RGBA"))
    for p, color in pixels.items():
        art.putpixel(p, ImageColor.getcolor("#"+color, "RGBA"))
    pictures[name] = art


def items():
    sprite("phial", "fffef1 b4ebdf 6db0ac 426276 75bdb832 ffda89 c87e43 814136 b83531 f36939", """
..67678
..87788
.6666677
.7#78#97
..1354#A9
..1254.9
..1254
.125553
.135554
.235554
.235554
.235554
.235554
..3444
""", 16)
    sprite("phial_blood", "ffffff f1f1f1 e1e1e1 bbbbbb 878787 ffffff88 dddddd99", """
................
................
................
................
................
................
................
.......1........
.....6122.......
.....6123.......
.....6233.......
.....7333.......
.....7334.......
.....7445.......
................
................
""", 16, None)
    sprite("receipt", "fff4c2 f6d897 dfad65 b97a48 87513c 57313a a3412c 732d2d", """
..11111222233
.1222133333533
.1232235533454
.12552122234
.12222266223
.12666266223
.12222222234
.12324425523
.13432247223
.24322227734
.2435533744
233477443334
111234322234
.3344454445
""", 16)


def effects():
    sprite("shining", "ffffff fffbb0 ffdb4d ff922f", """
.......2
..3....2....3
...2..212..2
......212
.....32123
....3211123
..22211111222
221111111111122
..22211111222
....3211123
.....32123
......212
...2..212..2
..3....2....3
.......2
""")
    sprite("unnoticed", "dbf6ff 98c9df 597a9e 393859 100f20 8199aa", """
.......1
......122
.....12233
....1224334
...122454334
...124555434
..12455555434
..13565556534
..13555555534
..13455555434
...134555434
..12#34443#23
.1234#333#4334
1233444#4443334
233444454444334
""")
    sprite("live_coals", "fffbc1 ffc334 ff6822 c73026 672339 49344a 887088", """
.........2
....3...32
....23..3....3
....3.......2
......77766
.....7622236
....763354436
....663555436
..77##44433##76
.762336###772236
76354436#7625546
6635543366235546
.64332235643335
..554455..5555
""")
    sprite("steadfast", "fffae4 c8d5ec 8694b9 535578 30304c ffd672 b97533", """
....11111111
....12233334
....12344444
....12233334
....66666667
....77777777
....12333334
...1223333344
..12233334444
.112233444555
.233444555555
.5555555..555
11111111111222
34444334444444
""")
    sprite("keen_sight", "fffdeb b1d9de 5a95aa 74fff1 14c8bc 11717c ffda53", """
.......7
...7...7...7
....7.....7
......444
....4411144
..44144555144
.411451##65114
411155####51114
.42256####5224
..42266556224
....4333334
......444
....7.....7
...7...7...7
""")
    sprite("scent", "fff1ce e8ad69 b46a3e 613533 161625 62617b a4ffec 48cbb8", """
..............2
.............22
............242
...........2342
.........1222223
..88....22252223
.8..7...11222223
.7.....111122233
..77665111112233
....555111111233
.....51111444433
......4444111123
........11222333
...........233
""")
    sprite("mercy", "fff9dc ff9aaa ef4464 a22d56 e0ffe4 71dcaf 298577", """
.....22...22
....2122.2223
....213333333
....233333334
.....3333334
......33334
.......334
55......4.....55
565..........566
566555....555666
.666665..566666
..766665566667
....76666667
......7667
""")
    sprite("lifted", "fffbee ffd682 ff8956 92edff 48a3ef", """
......1111
......1112
......1122
.......22
....11111122
...12.1112.22
...2..1122..2
...3..1222..3
......22.22
.....22..23
.....3....3
..4..........4
..5....4.....5
.......5
................
..555544445555
""")
    sprite("blinded", "fff3d4 ccb8bd 867b99 48415d ff674e b22d43", """
....111111
...11222223
..1122222223
..1223333323
..2333344555
..3344555556
..5555556666
..5566666633
.56#33333323
65..2223323
6.5..22223
.56...333
.6
""")
    sprite("alight", "fffcd3 ffe039 ff9621 f84917 b31e36", """
.......4
......34
......334
.....3234
....322334
....323334..3
.4.32333334.34
.4333332334334
43333322333334
43333211233334
43322111123345
54321111123345
.543211122345
..5442223445
....555555
""", edge="3a1229")
    sprite("daylit", "fffcbe ffe74e ffa130 f45b31 ffeede b7a1aa 69566e", """
.......1
..2....1....2
...2..111..2
....1122211
...122222221
...122333321
112123333331211
...333444433
..4..4...4..4
....5555555
...555555556
...5##555##6
...6##565##6
....666#666
.....65656
.....76767
""")
    sprite("stiff", "fffad6 ebd7a2 b29274 a0deff 5d96cd 394c79 b53b29", """
....111..11
...111121112
...122222223
....3321233
.44...1123
.45###7123
.4544444444556
.56###7723
......1123...44
......1127###45
..6554444444445
......1277###56
....1112233
...111221122
...122232223
....33...33
""")
    sprite("seen", "fffcd9 ff603d 923146 451f39", """
2222........2222
2..............2
2.....1111.....2
2....133441....2
.....134441
.....134441
.....134441
......1441
....11344411
...1334444441
...1344444441
...1344444441
2..1111111111..2
2..............2
2..............2
2222........2222
""")

def particles():
    def frames(name, colors, maps, edge=None):
        for i, rows in enumerate(maps):
            sprite(f"{name}_{i}", colors, rows.replace("/", "\n"), 8, edge)

    frames("pot_steam", "ffffff52 ffffff94 ffffffc2 eeeeee72", [
        ".11/1231/1224/.44",
        "..11/.1231/123331/122224/.4444",
        "...111/..12221/.1233321/12333321/12222224/.422244/...44"])
    frames("pot_bubble", "ffffff eaeaea bcbcbc cccccc48", [
        "12/23", ".12/1442/2443/.33",
        "..122/.11442/2144442/2444443/2444443/.34443/..333",
        "...1/.1....2/..1..2/2......3/.......3/.3...3/..333"])
    frames("pot_spark", "ffffff ececec bbbbbb", [
        "...1/.2.1.2/..111/1111111/..111/.2.1.2/...1",
        "1..2...1/.2....2/...11/2.1..1.2/..1..1/...11/.2....2/1..2...1"])
    frames("steam_lightness", "ffffff dcf5ff 91b5cf 597490", [
        ".....111/....1121/...11222/..11.23/..1123/.1223/.43/4",
        "......11/...11121/..11222/.11.23/..233/.44/4"])
    frames("steam_hardness", "fffde2 f7e4b9 c69d78", [
        "11.1/1112/.12/.12/.12/.2",
        "11/.11/..12/...12/....12/.....2",
        "....11/..1123/1223/2"], "4a3034")
    frames("steam_sight", "fff7d2 7fffea 18aeae 21162e", [
        "..2222/.244442/21144112/.333333",
        "..2222/.122221/11244211/11244211/.133331/..3333",
        ".222222/21144112/.344443/..3333",
        "2......2/.222222/..3..3/.3....3"])
    frames("steam_dark", "130e26 281738 594078", [
        "..1/.111/.1112/131112/211112/.2222",
        ".1/111/3122/122/..2"], "b28aff")
    frames("steam_fire", "fff994 ffbd30 ff6620 db2924", [
        "...3/..33/..23.3/.32233/432123/432124/.4334",
        ".3/.23/..3.3/..323/.32134/.42134/..434"])
    frames("steam_light", "fffdda ffe346 f09a22", [
        "...2/..212/.21.12/21...12/.21.12/..212/...3",
        "..2/.212/21.12/.212/..3"])
    frames("steam_mercy", "ffe1e6 ff90bb f34882 ffea7e", [
        "..11/.1221/12.2.12/1224222/.23432/..2.2/.22.23",
        ".11..11/.12.122/..2223/1224221/22.2.22/..123/..22"])


def scale(im, n):
    return im.resize((im.width*n, im.height*n), Image.Resampling.NEAREST)


def stone(w, h):
    tile = Image.new("RGBA", (16, 16))
    for y, row in enumerate(("11222100", "20111221", "12000112", "01122111",
                             "22011102", "11100221", "01221000", "10112211")):
        for x, v in enumerate(row):
            tile.paste(("#303039", "#393942", "#40414a")[int(v)],
                       (2*x, 2*y, 2*x+2, 2*y+2))
    im = Image.new("RGBA", (w, h))
    for y in range(0, h, 16):
        for x in range(0, w, 16):
            im.paste(tile, (x, y))
    return im


def label(draw, xy, title):
    draw.text(xy, title, font=ImageFont.load_default(size=15), fill="#fff2d8")


def sheet(folder):
    # Three columns of drawings per row. Each drawing gets all nine views.
    board = Image.new("RGBA", (3*468, 14*230), "#191925")
    draw = ImageDraw.Draw(board)
    for i, (name, art) in enumerate(pictures.items()):
        x, y = i%3*468+4, i//3*230
        label(draw, (x+4, y+3), name)
        for j, bg in enumerate((Image.new("RGBA", (152,198), "#888888"),
                                stone(152,198), Image.new("RGBA", (152,198), "#8b8b8b"))):
            if j == 2:
                pen = ImageDraw.Draw(bg)
                pen.rectangle((0,0,151,197), outline="#ffffff", width=3)
                pen.line([(1,196),(1,1),(150,1)], fill="#373737", width=3)
            for k, cx, cy in ((1,53,24), (2,96,24), (8,76,120)):
                s = scale(art,k)
                bg.alpha_composite(s, (cx-s.width//2,cy-s.height//2))
            board.paste(bg, (x+j*154,y+25))
    board.save(folder/"all.png")


def scene(folder):
    tints = dict(lightness="e7f5ff", hardness="f5dcac", sight="59ede0",
                 dark="7651ae", fire="ff6323", light="ffdf48", mercy="ff85b4")
    board = Image.new("RGBA", (7*154,202), "#191925")
    draw = ImageDraw.Draw(board)
    for j, (name, color) in enumerate(tints.items()):
        x = j*154
        label(draw, (x+12,4), name)
        panel = scale(stone(50,58),3)
        pen = ImageDraw.Draw(panel)
        for box, fill in [((39,141,53,167),"#13151b"), ((96,141,110,167),"#13151b"),
                          ((39,121,110,158),"#17181f"), ((42,123,104,152),"#373944"),
                          ((45,124,50,149),"#494955"), ((33,116,116,128),"#1b1a22"),
                          ((33,113,116,122),"#575660"), ((39,110,110,119),"#292833"),
                          ((45,113,104,119),"#"+color), ((33,120,116,122),"#77757b")]:
            pen.rectangle(box, fill)
        for i in range(16):
            puff = scale(pictures[f"pot_steam_{i%3}"], 2+i%2)
            fog = Image.new("RGBA", puff.size, "#"+color)
            fog.putalpha(puff.getchannel("A").point(lambda a: a*.34))
            panel.alpha_composite(fog, (44+(i*17)%43, 98-i*6))
        frames = [p for n,p in pictures.items() if n.startswith(f"steam_{name}_")]
        for i, (u,v) in enumerate([(34,8),(88,17),(62,31),(105,48),(45,53),
                                   (74,67),(51,86),(92,92),(68,105)]):
            art = frames[i%len(frames)]
            size = (10,12,9,11)[(i+i//4)%4]
            panel.alpha_composite(art.resize((size,size), Image.Resampling.NEAREST), (u,v))
        board.paste(panel, (x+2,25))
    board.save(folder/"steam.png")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--proof", type=Path)
    args = parser.parse_args()
    items()
    effects()
    particles()
    for name, im in pictures.items():
        path = ROOT / {16:"item/alchemy", 18:"mob_effect", 8:"particle"}[im.width]
        path.mkdir(parents=True, exist_ok=True)
        im.save(path / (name+".png"))
    if args.proof:
        args.proof.mkdir(parents=True, exist_ok=True)
        sheet(args.proof)
        scene(args.proof)
