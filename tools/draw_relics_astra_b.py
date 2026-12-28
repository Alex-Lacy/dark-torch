"""Draw the inventory relics with Pillow. Run from the repository root."""
from pathlib import Path

from PIL import Image

DEST = Path("src/main/resources/assets/darktorch/textures/item/relic")


def draw(name, colors, rows):
    """One cell of padding for the ink. # also draws interior seams."""
    palette = dict(zip("#1234abcdXYZ", colors.split()))
    pixels = {(x, y): c for y, row in enumerate(rows.split(), 1)
              for x, c in enumerate(row, 1) if c != "."}
    image = Image.new("RGBA", (16, 16))
    for x, y in pixels:
        assert x <= 14 and y <= 14, (name, x, y)
        for dx, dy in ((0, 1), (1, 0), (-1, 0), (0, -1)):
            image.putpixel((x + dx, y + dy), int_color(palette["#"]))
    for pos, c in pixels.items():
        image.putpixel(pos, int_color(palette[c]))
    image.save(DEST / (name + ".png"))


def int_color(code):
    return tuple(bytes.fromhex(code)) + (255,)


# A koi turning upstream, white tips on the fork.
draw("carps_tail", "471610 9c2918 d94a21 f78532 ffca68 995451 c5917d f6d5b1 fff6df", """
..dd.......dc
..dcd.....dcc
..c43c...c33b
..b3433.3422a
...234333221
....1233221
......1321
.......321
.......4321
......343221
.....44313321
...3432134321
..4321433221
...1122211
""")

# Stagger the pipe lengths so the open bells break the skyline.
draw("brass_choir", "30190d 714116 ab7026 e3aa47 ffe298 190e0c 452414 886133 b49657", """
..........4443
..........4aa2
......443.1321
......4a2..31
..443.132..31
..4a2..31..31
..132..31..31
...31..31..31
...41..41..41
.444333333332
.3c1d1d1d1d12
.2b1c1c1c1c11
.233222222221
..1111111111
""")

wax = """
.......b
......bc
.....bccb
.....cddc
......db
......#
..4443#3443
..43cbbb332
..344443322
..423432321
..432322321
..332222211
.44332222111
.22221111111
""".split()
for stage in range(4):
    suffix = f"_{stage}" if stage else ""
    flame = (wax[:6], wax[1:6],
             [".......b", "......bc", ".....bcd", "......#"],
             ["......b", "......c"])[stage]
    body = wax[6:10] + wax[10 + stage:]
    rows = ["."] * (14 - len(flame) - len(body)) + flame + body
    draw("votive_candle" + suffix,
         "41141a 8b1923 ce3329 f36a48 ffa47a b73615 ff761b ffcc43 ffffd2",
         " ".join(rows))

draw("crown_of_the_wood", "241610 49301f 79502e a27548 c89c62 825118 be8425 e7b840 ffe590", """
......3
......32.2
2....2322....3
32..c.32.c..32
.32.dc32dc.32
.23..b31b..32
c.32..31..32.c
dc.32.31.32.dc
.b.34233232.b
.232211111232
.342222#22221
.23432###2321
.122222#22211
..1111111111
""")

draw("weather_eye", "17212e 526376 93a7b8 d1dde1 f7fbfb 233749 375d7b 6896b1 9bc5d6", """
.......1
...1...2...1
....2.....2
.....11111
...134bbba21
..344c4##b331
.3433d###b3331
43223c##ac2221
.1123bcccb211
...112aaa11
......211
....c....b
.......c
""")

draw("backblast", "191b10 373e24 646e3c 929e59 cad18b 53422d 91724a c5a571 f8e1a1 100e0a", """
.........4443
........43bbb3
.......43bXXX2
.....d.32XXXX1
....c3c22XXXa1
...4321b12aa1
..432211a111
.3432111..b
.1c2111..cb
.32c11..cb
4321b..ba
32111aaa
211.aa
""")

draw("drop_of_gall", "1e211a 31433d 597269 9eb4a6 d9e5c8 604730 977343 d0ab68 fbe3a1 8aa526 cadd38 f3ff91", """
..........dc
..........ba
......c..ba
......dcba
.......dc
......43bc
.....4321bc
....4321..c
...4321
..321
.21
.Y
ZYX
YX
""")

draw("alicorn", "423645 95859a c2b5c9 e7dfe7 fffcf2 582f20 965936 d89843 ffe09b", """
..........4
.........43
........432
.......4321
......4211
.....41332
.....34321
....44311
...421332
...134421
..443321
..33211
..dccba
...baa
""")

draw("gold_lacquer", "180f16 32222b 57373a 805554 ae7870 a96a1a e9a72b ffd657 fff2a4 772323 c3452c ff8950", """
............ZY
...........ZY
..........ZY
.........dc
........32
.......431
......dc1
.43222cb222
32dcccbaabb2
23333c333321
.31cd111111
.21bcccb111
..21b11ab1
...a11111
""")

draw("moon_boots", "332f40 646278 9695a7 d2d4de fffdfa 514c67 787490 abb9d2 dff2ff", """
.44444443
.43333332
.34abbba2
.34bdca32
.34bcaa32
.34222221
.44333332
.3322222233
.343333334443
.4333333333322
.3222222222221
.1111111111111
.abba.abba.ab
""")

draw("poisoner", "1d2113 344028 53623b 82915b b3be82 846638 bda372 e6d198 fff4d0 88a82b ccec57 e7ff95", """
...4333322
..32.....22
.32.......21
.41.......11
.32....43.11
.23322324321
..1122dcba1
......ddcba
.......ddcb
........dcb
........dc
.......c
......Y
.....ZY
""")

# Three wraps of midnight silk.
draw("sleepwalker", "101931 223359 37558d 658ac4 b6d5fa", """
.4433.....344
.32.43...34.32
.31..32.32..21
.232..442..321
..13443223421
....312123
...43.11.23..3
..431222113332
.432.....1121
.31.......21
.43222222221
.12433333321
..312222221
...3333321
""")

draw("mourners_veil", "101621 1c293b 354960 536f87 88a3b4 533722 967145 cfaa70 f4d9a2", """
.....43332
...44322221
..43dcccbb21
..3cb2111ab1
.432111111221
.321##11##121
.321111111121
.321221212121
.321222121121
.321231121121
43212321221221
32123221221121
21232112122111
.12..11..11.1
""")

draw("caught_star", "51200f 853515 b4551c ea8932 ffc16a f46b14 ffab19 ffe74f ffffee", """
........c
.......bc
...43..cc..33
..43..bcc..122
.43...cddb..12
.4bcccdddbccc2
.3..bcdddcbb.2
.3...cdddc...2
.3..bcdbccb..1
.23.bca..bc.21
..3bc.....ba1
...323...321
.....21111
""")

draw("unicorns_bridle", "19263a 485d7d 839bbc c1d1e4 f5fcff 253e73 356dc5 76aff8", """
......4..4
......43.43
.....4cb4332
....43..23.32
...43...32..21
..43...32...21
.43...32....21
.343.32.....21
4..3cb......21
32.4a32.....21
.33...32...32
.......32232
........221
""")

for stage, pane in enumerate((
        "12221 11211 11#11 1###1",
        "aaaaa aaaaa aabaa abcca",
        "aaaba aabba abcba bcdcb",
        "bbccb bccdc cdddc cdddd")):
    suffix = f"_{stage}" if stage else ""
    window = "\n".join("...32" + row + "21" for row in pane.split())
    draw("pilgrims_badge" + suffix,
         "151c24 323f4c 526575 8496a0 c1cdd0 71291a ca5719 ffad33 fff1ac", f"""
.....4443
....43..32
....32..21
.444444333332
..2122222221
...34433321
{window}
...21111111
...44333332
....122221
......21
""")
