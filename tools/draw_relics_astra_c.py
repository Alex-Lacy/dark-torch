"""Inventory relics. Each glyph is one pixel, with a one-pixel contour."""
from pathlib import Path

from PIL import Image, ImageColor

DEST = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/item/relic"


def draw(name, palette, pattern):
    colors = dict(zip("#1234abcdXY", map(lambda c: ImageColor.getrgb("#" + c), palette.split())))
    im = Image.new("RGBA", (16, 16))
    rows = pattern.split()
    assert len(rows) <= 16 and max(map(len, rows)) <= 16, name
    for y, row in enumerate(rows, (16 - len(rows)) // 2):
        for x, key in enumerate(row):
            if key == ".":
                continue
            im.putpixel((x, y), colors[key])
            for i, j in ((x-1, y), (x+1, y), (x, y-1), (x, y+1)):
                if 0 <= i < 16 and 0 <= j < 16 and not im.getpixel((i, j))[3]:
                    im.putpixel((i, j), colors["#"])
    im.save(DEST / (name + ".png"))


BRASS = "29190e 69401d a46a2b d59840 ffdb87 "
STEEL = "171c26 334155 647489 a2b4bf e2edf0 "
BONE = "29252a 796858 b39f82 e1d6bb fff8e3 "

# A sealed neck, two loop handles and a face pressed into the brass.
for suffix, inside in [("", "492811 784517"), ("_full", "ffba34 fff5aa")]:
    draw("brazen_vessel" + suffix, BRASS + inside, """
......4332
.....444332
......2111
...33#4321#32
..4##233322##2
..3#34433221#1
..2#43a33a21#1
...#43233221#
....33abba21
....231aa211
.....232211
......2111
.....433322
""")

# The lid leaks one thin line of light.
draw("bad_dream", "1b101a 39212e 653949 99596a c98685 9355c3 f7dafa", """
..........44444
.............4
............4
...........4
..........44444
....4443
..44333332
.43322222221
.322211111111.2
2#11#######11#
.##aabbbbaaa#
.2.#11###1#.2
...2..1..2
......2
""")

# Scissor tongs grip the same cracked clinker as it cools.
for suffix, heat in [("", "ed4819 ffa321 fff38a"),
                     ("_low", "9c2915 cc4820 ff872a"),
                     ("_out", "55443f 786560 a18c81")]:
    draw("seraphs_coal" + suffix, BRASS + "392526 " + heat, """
........43
.......4..3.32
.......3..23..2
........32.2..1
..........4321
.....34433232
...32#####..2
..3#aacddc#.1
..2#acbaac#2
..1#bcaaab#2
...#accbbc2
...#aabcca
....aaaba
""")

# Polished paving stone with a pale mineral vein through its edge.
draw("clear_marble", "102147 203b75 355eac 6297df a8d8f6 dcf6ff", """
........33
......344433
....3444333433
..3443333344333
.43333aa3433321
.3433a33a332211
.23343333221111
.22333322111311
.32232211113211
..332111113211
....32212311
......3211
""")

draw("hindering_step", STEEL + "804023 c3773a", """
.....444333
.....322211
.....21ab11...3
.....321111..32
.....32221##32
....332211a#1
...4322211b#333
..43222211a#1
.4332221111.22
.3221111111..21
.111111##11
""")

draw("rams_crown", "221a14 62503d 907658 c4a77e f1dfb6 433c36 766e61 b6aea0", """
..4433....4332
.433233..332232
.32##23..32##21
.3#32#2..2#32#1
.2#2##2..2##1#1
.12##31..12##21
..1221.cc.1221
...1..c##b..1
...cccc##bbb1
...cbbbcbbbaa
...baaaaaaaa1
""")

# A belt unrolled into a bend of track.
draw("iron_road", STEEL + "52301e 89512a c58a4f", """
........4....3
......cc4cccc3b
........3....2
.......43...32
.....cc3cccc3ba
.....b43bbb32aa
.....43...32
...c43ccc32ba
...43bbb32aa
..43...32
.c3ccc32ba
.3bbb32aa
....32
""")

draw("crown_of_tithes", STEEL + "164578 51bdff", """
.......44
.4.....43.....3
.43...3443...32
.443.34443..332
.34434433433322
..343332233222
..43#33ab32#21
..33#3abba2#21
..33223aa22211
..244333333221
...2222221111
""")

draw("shield_of_faith", STEEL + "ad6b1c f6ba39 fff0a4", """
.......44
....44433433
.44433322333332
.43244444333321
.424444cb333321
.324444cb333321
.3244ccccbb3321
.324433bb333321
..32433ba33321
..32333ba33211
...3233aa3321
....32333321
.....322221
......3221
.......21
""")

# A fired-clay impression, broken at the arch.
draw("bare_feet", "32170e 6d2f1c 994927 c16b40 e69b68", """
...........443
........43.432
.....43.32.332
...3.32.....1
.3.2.....43
....44443332
...433333321
...332133321
...33221332
....332#22
.....3212
.....4332
.....43332
.....23221
......211
""")

draw("devourer", STEEL + "bca37b fff2cb 18459c 4494ff", """
.....443..33
...44333333222
..3322222222111
.32##bb##bb###1
.3#b#abbbba#b#1
.2#b#a####a#b#1
.1#a###cc###a#1
.1####cddc####1
.1#a###cc###a#1
.2#b#b####b#b#1
..2##bb##bb##1
...3221111111
....32222211
......1111
""")

draw("divider", BONE + "62bbe2 d7fcff", """
.........43
.....44..43.43
..44.43..33.32
..43.43..33.32
..43.33.b33.32
..33333.b33322
..43333ab33222
..43333ba3222#3
..33333ba322132
...3333ab322321
...2333.b222221
....232.b22211
....332.a221
....221.2111
""")

draw("shoes_of_peace", BONE + "956536 d7ab62", """
......443..43
......3###3323
......43333a#43
......333222a#43
......1222233332
.......11112221
..44...44
..3###43#3
..43333ba#3
..433322ab#443
..3332222a33332
..2221112222221
..1111..111111
..........b
""")

draw("soot_jar", "231416 692b1c a64827 d37843 f4ab69 16131a 312b33 594b4e", """
.........c
.......cc
......cb..b
.......ab
....433baaa2
....3baaabb1
.....baaaa1
...43cbaaaab1
..443bbaaaaba1
..43bb2baa2ba1
..43332ba22211
..333222a22111
...3222222111
....21111111
....33222211
""")

draw("jacobs_ladder", STEEL + "b87730 f9c94b ffffdc", """
.......c.....b
.......ccccccb
......c.....b
......b.....b
.....ccccccb
.....b.....b
....c.....b
....ccccccb
...c.....b
...b..444b33
..ccccccb3322
..b43333b22221
.4332222222111
..22111111111
""")

# Four inscribed tablets, the second lit, above a wax seal.
draw("clerks_crown", BRASS + "782b17 c65225 fff1a0", """
.....cc
..43.cc.43..32
..43.33.43..32
..33.cc.32..21
..43.cc.43..32
..433443332232
..344433333221
..4333abba2221
..3222bbaa1111
..2333aaaa3221
...1111111111
""")
