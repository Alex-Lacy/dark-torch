"""Draw Dark Torch's Abyss spawn eggs. Run from the repository root."""
from pathlib import Path

from PIL import Image

ITEMS = Path("src/main/resources/assets/darktorch/textures/item")

# Each row is centered on the shell. Digits shade the main material from
# outline to glint. Letters pick out details such as irises and metalwork.
ASH = "171922 282c37 3b414e 515967 697483 87909b aab3bd d6dce1"
LINEN = "141319 242228 373439 4a4646 605b55 797166 958a76 b6a98c"
RAIN = "101828 1c2a42 2c405b 405979 577697 789abb a3c5dd d8f6ff"
CINDER = "160d13 2c171c 482325 69302a 94402b c4572c f78332 ffcd61"
EYE = "552d28 9e5731 e69846 ffd388 fff5d8"
STEEL = "212330 37404c 556470 8f9fa3 cfdfdc"


def egg(name, shades, rows, details=""):
    codes = "01234567abcdefghijklmnop"
    colors = dict(zip(codes, (shades + " " + details).split()))
    image = Image.new("RGBA", (16, 16))
    lines = rows.split()
    assert len(lines) <= 16
    for y, row in enumerate(lines, (16 - len(lines)) // 2):
        assert len(row) <= 16 and len(row) % 2 == 0, (name, row)
        for x, code in enumerate(row, (16 - len(row)) // 2):
            if code != ".":
                image.putpixel((x, y), (*bytes.fromhex(colors[code]), 255))
    image.save(ITEMS / f"{name}_spawn_egg.png")


egg("grey_zombie", ASH, """
      1111
     145431
    15654431
   1676554431
   1655554431
  156555443321
  133333332221
  134555544321
  145555544321
  134455443221
  012333322110
   0221111210
    01121110
     000000
""")

egg("grey_skeleton", ASH, """
      2222
     256652
    26776652
   2676666552
   2566665652
  255556655542
  241115511132
  231115411132
  145543345531
  123aaaaaa321
  13aec00cea31
   14abbcba31
    12333321
     111111
""", EYE)

egg("grey_spider", ASH, """
      0000
     035430
    04654320
   0565444320
   0443333420
  0332aaaa2230
  032aecddca20
  02aed000dea0
  012aec00ce10
00332abccba23300
0420432111123020
0300524324320010
01.0243213210.00
00..00000000..00
""", EYE)

egg("grey_creeper", ASH, """
      1111
     134531
    14554341
   1564433541
   1453444431
  145005500431
  154004300521
  133330032331
  124300003421
  132303303231
  1234aaaa3211
   12ae00ea21
    12abb210
     000000
""", EYE)

# A hollow wheel with a ring of eyes in the gold furnace palette.
egg("lesser_ophan", ASH, """
      aaaa
     acddca
    aee00eea
   abeddddeba
  abcb21112bca
  aeec....ceea
 ae002....200ea
 ae002....200ea
  aeec....ceea
  abc3211123ca
   abdbccbdba
    aee00eea
     abccba
      aaaa
""", "63291b c85c13 ffaa18 ffdb42 fffbd0")

egg("shrouded_zombie", LINEN, """
      0000
     045530
    05666530
   0676555430
   0433344550
  045665543320
  032222111100
  021111110010
  013456665430
  056654433320
  034333445530
   0135665420
    03432110
     000000
""")

egg("shrouded_drowned", LINEN, """
      0000
     034540
    05566540
   0665544320
   0432221110
  032aaaaaab10
  02abddddcba0
  0baddeedcba0
  0aabcccba110
  042aaa114530
  046655665430
   0234432ba0
    0112baa0
     000000
""", "182128 30404b 526976 81999e bdd2cd")

egg("shrouded_skeleton", LINEN, """
      0000
     045640
    05667540
   0655544330
   0344556650
  046665443320
  035544554320
  040006600030
  030006500030
  046654456430
  065262525250
   0134455530
    04433210
     000000
""")

egg("shroud", LINEN, """
      0000
     034430
    04565430
   0454434530
   0541112350
  045100001340
  053000000230
  043000000130
  032000000120
 04322100123430
0544355443234530
0320543343200230
01.032012430..00
...01...0100....
""")

egg("rain_zombie", RAIN, """
      1111
     135431
    14654321
   1575543521
   1564443521
  146443333521
  135333222421
  124222222321
  13cddddccb21
  1bcdcccccb21
  0bcbbccbbaa0
   022baa2210
    01222110
     000000
""", "172d41 214558 336179 538899")

egg("rain_skeleton", RAIN, """
      1111
     145541
    15665431
   1676555431
   1565554541
  145455545431
  134445543531
  121111111210
  135555544320
  025354534320
  012233232110
   0454114530
    02433420
     000000
""")

egg("rain_stray", RAIN, """
      aaaa
     abccba
    acddccba
   acedccdcca
   adcccbcdba
  acbbbaabcbba
  ab56632565ba
  ab34421343ba
  acc111111bca
  adcdcbcbdcca
  acbc5742bcba
   abb465abba
    abc3bcba
     aaaaaa
""", "1b2c34 30474d 435e62 59777b 779293")

egg("rain_spider", RAIN, """
      0000
     034430
    04555430
   0565544430
   05cb44bc30
  045ba44ab320
  0c34333323c0
  0b32cddc22b0
  023abccba220
0013322aa2232100
0420554334530030
0300542332340020
01.0231221320.10
00..00000000..00
""", "590c24 ab1021 eb221f ff6350")

egg("rain_creeper", RAIN, """
      abba
     b3454c
    c645343b
   d57443354a
   b45433443c
  a5434433436d
  b4300430034c
  c3400330033b
  d5333003232a
  b4230000323c
  a3320330225d
   c22332323b
    b342212a
     adcbba
""", "2655a1 378eda 62dfff c9ffff")

egg("chashmal", "99541d ca7926 e9a32b ffc338 ffde56 fff185 fff9b5 fffff0", """
      0110
     024430
   5.134521.4
   0512442150
   1355335510
  124677775320
  135777776420
  246777776530
  135777776410
  024566665310
  013453354210
   0523442150
   5.012210.4
      0000
""")

egg("sister_of_mercy", RAIN, """
      3443
     577765
    67776654
   6776666553
   5665555543
  456554454543
  4565deed4543
  3456dccd4532
  2345cbbc4321
  1234aaabbb21
  013abfba3b10
   02abcbba10
    01aaa210
     000000
""", "824321 c17b38 e0a36b e5bca4 ffe1cc ffdf75")

# A dried-out face, and the brand from its chest still hot below it.
egg("war_husk", CINDER, """
      0000
     bdeedb
    beffedcb
   bdfeedeedb
   beedcdeecb
  bdc00ddb00cb
  bcb0a00b0abb
  bddccbbccdcb
  acb4dccd4bba
  abd5644654ba
  aacc4774bbaa
   ab564465ba
    aabcbbaa
     000000
""", "2a1a14 493023 6d4a33 8f6847 b08a60 cbab7d")

# Red horsehair crest, iron cheek guards and brass brow.
egg("gremlin", CINDER, """
      1111
     135431
    14554321
   1345433211
  0dedc432cdd0
  0bcdc333cbb0
  0abbbccccba0
  0c66766665b0
  0b10133101b0
  0a00143000a0
  012343332210
   0f1f1f1f10
    02111210
     000000
""", STEEL + " d6b387")

egg("war_creeper", CINDER, """
      0000
     034530
    04543420
   0453223420
   0432332430
  035003400420
  044004300340
  043330023430
  024400004320
  032506604320
  023577753420
   0315652120
    02143110
     000000
""")

egg("wither_archer", CINDER, """
      0000
     0bcba0
    0bdccba0
   0cdcccbba0
   0cccbbcba0
  0bcbccbbbaa0
  0bbbabbbaba0
..0a000aa000a0f0
..0a000aa000a0gf
..0bbaa00aabag0f
..0cabababaag0fe
...0133300bg0fe0
....043265g0fe0.
.....0111gffe0..
........0e00....
""", "302730 4b4148 65595a 887773 75351e d88b44 ffc96a")

# A shuttered lantern over folded keys.
egg("doorkeeper", "1a1512 2e2620 463b30 635441 837055 a68f6c c8b38b ead9b2", """
      1111
     145431
    15aaaa31
   16abccba31
   15acddca31
  156acddca321
  135abccba321
  1345aaaa4321
  145533555321
  134e3e53e321
  013e2e32e210
   0fe1ef1f10
    0f111f10
     000000
""", "6b4212 c07c1e ffc95c fff4cc f0b844 a06a1c")

# The Lift Ophan: a pale open wheel, brightest at one end, and three arms that hold up its eye.
egg("lift_ophan", "4b4a50 77747a a5a19f cbc6ba e5e0d1 f6f3e7 fffdf5 ffffff", """
      0000
     034540
    03b55b40
   02bd..db50
   0250..0540
  02d0....0550
  0205eff500a0
  020.fhhf00b0
  020.eggf0.b0
  02d05550.0b0
   02d04500b0
   013d45db50
    01344460
     000000
""", "b3924f dcc486 7c6234 a5a19f 3c7a69 6bbd9e b5f0d3 0e1818")

# The Watcher: a smooth blank head of ash in front of a thin broken ring, with one gold line on it.
egg("watcher", "33343a 54555c 74757b 93949a adaeb2 c5c5c6 dad9d6 efeee9", """
      abba
     a0000.
    a.2552.c
   a.256652.c
   b.267762..
  b.25677652.a
  b.25677652.a
  a.25666552.a
  a.24566542..
  .0134555431b
   0234554320
   0123443210
    01233210
     001100
""", "7b6a3e b3924f f4dc93")
# Netzach

egg("bramble_husk", "151610 28291c 46482d 4c4f31 61643d 7a794c 999268 b5ae82", """
      1111
     015541
    01665431
   0157654431
 0.01555443310.
 05013444332021
 01542111102310
  0150cb00b021
  014211112221
 01333232121040
 01233221123510
  012211033210
   0123012221
    01121210
     000000
""", "783326 e67839 ffc05d")

egg("hollow", "09151e 102635 193b46 24565c 347576 569799 87bbaf bbe2c0", """
      0000
     046530
    05764320
   0465aa4320
   045abcb320
  034ab0ba2220
  032a0fa0add0
  021ab0abdef0
  0123aba2ded0
  0de322321da0
  0efd1232ab10
   0dd2123ba0
    0121aa10
     000000
""", "234331 487447 87a961 732d21 c64d29 ff903c")

egg("blossom_skull", "22181a 44332a 705a40 927d5c b49f78 d6c69f eee2be fff5d9", """
...aa..aa.......
..acbaadca.aa...
..abdacbbaacca..
.aacbdeecdcbba..
.abcdeeedaa550..
..aabccba76540..
..0aaba5766540..
  055665566540
 0450005500040.
 .0350004500030
  035544004430
  024555445420
   0232323220
    02121210
     000000
""", "491420 82212a b6372d e35838 ffb64d")

egg("fiery_serpent", "290f18 58151c 85201b ad311c d94c21 f67530 ffa748 ffe590", """
  .00......00.
  056000000650
  024576654320
  035665554320
  044555554330
  031134431130
  017a1331a710
  021123321120
  045666666540
  034555555430
  021111111120
   0322222230
    02344320
     000000
""", "fff4ae")

egg("raven", "070c15 11202d 294258 36566e 496e86 6186a1 89a9b8 b6d1da", """
    ..00.00.
    .0340240
    02345432
   0345543320
   0344333220
  023332221110
  010a0110a010
  023106650120
  023055432020
  012104310210
  012210102210
   0123223210
    01233210
     000000
""", "fff5cf")

egg("canopy_weaver", "081412 13231f 203630 30493d 49604f 637b61 92a080 ced1a1", """
..00........00..
.0450.0000.0540.
.03200455400320.
.02104655430120.
..003534435300..
.0043b3443b3400.
04332a0000a23340
02010bc00cb01020
00.10bb00bb01.00
.00321100112300.
0320234334320230
020.02411420.020
00..03100130..00
....00.00.00....
""", "b57435 ffcc64 fff6b3")

egg("hedge_mimic", "11140e 20291a 304026 445332 5a6a3b 778245 949857 afad71", """
   ..000.00..
   .05540340.
   0046544350
   0534543540
  034534345430
  024333423420
  0babbaabbab0
  0ba00cc00ab0
  0ab0deed0ba0
  0ba0dccd0ab0
  0ab00cc00ba0
  0aababbabaa0
   0234324320
    01232210
     000000
""", "43291d 79502b a32d1a f05520 ffae39")

# Tiferet
IVORY = "241d24 493833 76604e 9a8772 bdae94 ddd1bb f6ecd5 fffcf2"
GOLD = "814818 b97519 e7a32a ffc750 ffe897 332321 55403a 805d49 ab805f 792c13 b84919 f5842e"

egg("dioscurus", IVORY, """
....00....00....
...0ed0000de0...
..0dc167761cd0..
..0c15776651c0..
..0b167d6551b0..
...015d665410...
..01cddccddcb0..
..0bfebffbefa0..
..0afgffffgfa0..
..0165c33c5410..
..01476cb65410..
...0135d65310...
....01cdcba0....
.....0ghgf0.....
......0000......
""", GOLD)

egg("hunter", IVORY, """
......0000000...
....00llkllkl0..
...0lkljkkjkjj0.
...0kj000000jk0.
...0j01676510j0.
...015776665100.
..0cdddddcccb0..
..0bfebfffefa0..
..0affghhgffa0..
..0155cbb544100.
..01476d65310k0.
..01364c5410kj0.
...01cbbcb1jj0..
....0fghgf000...
.....00000......
""", GOLD)

egg("hound", IVORY, """
..00........00..
.0kl0......0lk0.
.0jk10000001kj0.
.0jk16776651kj0.
..0j576c6654j0..
..0156d6555410..
..0beef55feeb0..
..01ff7665ff10..
..014600005410..
..0145f00f5430..
..013445543310..
...0cddddcbc0...
....0bbedba0....
.....00c00......
.......0........
""", GOLD)

egg("shield_bearer", IVORY, """
      1111
     157651
    15666541
 1eeddddddddcc1
 1d7666666555c1
 1d6666dc5555c1
 1d665dbc4545c1
 1d65dbefb454c1
 1d5dbeeeeb44c1
 1d55bfeab444b1
 1c454bab4433b1
 1c4443b33332b1
 1bc333b3222ba1
  1bbccccccba1
   1111111111
""", GOLD)

egg("spear_bearer", IVORY, """
.............0..
............0e0.
......1111..0d0.
.....1577610e7d0
....156665410c0.
...1eddddddc1b0.
...1dfbeefbc1h0.
..01cfbffbfc1g0.
..0156c55c541h0.
..0146c55c431g0.
..0135c44c321h0.
..01cbbccbbb1g0.
...0156554310h0.
....01cbcba00g0.
.....000000.000.
""", GOLD)

egg("putto", IVORY, """
....0dddddd0....
....0b0000b0....
.....0cccc0.....
......1111......
10..15776651..01
1711567d65541171
1671577655541761
1561176665511651
146714f55f417641
.15514b44b41551.
..131555544131..
...01cdedcb10...
....01655410....
.....01bc10.....
......0000......
""", GOLD)

egg("hierophant", IVORY, """
..11...11...11..
..1d1.1ee1.1d1..
..1ec1d77d1cd1..
..1d76c76c66c1..
...1d6c65c5c1...
...1edddddcc1...
...1567665541...
..016005500510..
..014005500410..
..01c55dd54c10..
..015c0cc0c410..
..0146cbb65410..
...1c56d654b1...
....1c5c54b1....
.....1bbb11.....
......0000......
""", GOLD)

egg("acolyte", IVORY, """
      1111
     156651
    15776641
   1577666651
  1eddddddddc1
  1753ffff3451
  165feffee451
  165ffffff451
  1550ffff0451
  154100001431
  1433cddc3331
  1325c65c4321
  1134b54b4311
   0123b43b21
  ..00000000..
""", GOLD)

# Yesod

egg("hermit_crab", "151125 251e39 382d50 4c4065 655483 806e9e a08eb9 d1bade", """
      1111
     145541
    15654431
   1454433431
   1443344431
  134533433421
  130622220621
  120022220021
  122211112221
  0111effe1110
 .0dc0fgge0cd0.
 0dcb0eeee0bcd0
 0cb0bc00cb0bc0
 .00.00..00.00.
""", "742834 b64030 f46c3d ffb660 285466 66d9d8 eafaff")

egg("moon_hare", "172231 344656 526879 7991a2 9eb6c5 c3d6df e2eef2 ffffff", """
 ..00......00..
 .0760....0670.
 .06b50...0b60.
 .05ba0..05b50.
 ..04a0111a40..
 ..0157766541..
 ..1567766651..
 .156666655541.
 .146006650041.
 .156076650751.
 .15566aa65541.
 .145561165431.
 ..1345554431..
 ...12344421...
 ....111111....
""", "cb7773 f6b3a4")

egg("selenite", "091326 142541 213d5e 385777 557898 85a6bb bed7e1 f0fcfa", """
00............00
061...0000...160
0450067766000540
0367655676576530
..056600006650..
..04502aa20540..
0030abbaabba0300
054201aa11024540
0203046644031020
0.020366663020.0
..010366663010..
   0125555210
    01bbbb10
     000000
""", "43b6cc 87fff5")

egg("tide_eel", "0b1523 162c40 24435d 366383 548bab 83b2ca b9e2ed f2ffff", """
  ....0000....
  ...056750...
  ..0457640...
  .034575430..
  .024565430..
  023455433210
  011233221110
  0cd023320dc0
  0cc046640cc0
  021577775120
  046666665540
  0aabbbbbbaa0
  035555554430
   0233333320
    01111110
     000000
""", "542036 963e50 e29c40 ffe59a")

egg("mare", "121625 252a3a 434958 626b72 899091 aeb5af d7dacb fffced", """
00............00
061..........160
04510......01540
.035116776511530
..015776666510..
..015665555410..
..014001100310..
..013ab00ba210..
..012005500210..
...1235665321...
...1346555431...
...1450110541...
....13033031....
....01222210....
.....01..10.....
""", "e6bb68 fff0ab")

egg("pale_enderman", "18162e 302c50 534e78 7775a1 9a9ac0 bebfdf dedffa f6f6ff", """
      1111
     156651
    16777651
   1677666551
   1566666651
  156655556541
  144322223441
  10aba00aba01
  135544445531
  145555555431
  145556655431
  134456654321
   1234554321
    12233221
     111111
""", "86caff e4ffff")

# Chesed

egg("heron", RAIN, """
.....0000.......
....0bcba0......
...0bccba500....
..0abbba444300..
..0556654330....
.04534433320....
.030e0330e00....
.0a003aa3000000.
.0bbaefffffffe00
.0abadddddddd00.
.04abba310000...
..03aba210......
...02aa10.......
....0000........
""", "9fbcc5 cde0dd f2faf3 b87535 ffbc52 ffe191")

egg("dew_frog", "062033 073b58 055477 09779a 199cb4 42c2ca 81e4d8 d5fff0", """
  .000....000.
  056500005650
  06bb5445bb60
  050b4554b050
  040055550040
  035666666530
  024455554420
  010000000010
  025777777520
  034677776430
  024566665420
   0234554320
    01233210
     000000
""", "ffd85c fff8bf")

egg("rain_jelly", "08234a 073f70 055c93 087eba 0ba7d1 3fcbe8 8ceaff ceffff", """
      0000
     057750
    05766550
   0566544540
   0465444450
  045435534540
  034572275430
  045744447540
  06767aa76760
  023454454320
  010230032010
  0.054..450.0
  .0320..0230.
  .041.00.140.
  ..0.0330.0..
  .....00.....
""", "ffffff")

# Gevurah

egg("ash_ram", "141416 252629 383a3a 505252 6a6d6a 898984 b5b2a4 dad4bf", """
      0000
     034430
    04555430
..000345543000..
.0dcb033330bcd0.
0dcbbc0440cbbcd0
0cb00b0330b00bc0
0ba0401001040ab0
0ab030e00e030ba0
.0bc02344320cb0.
..000145541000..
...0120110210...
....01333310....
.....000000.....
""", "76614e b49374 dfbd95 f1d5ae ff923c")

egg("salamander", "160f12 2e2120 47312b 6b3726 9d4124 d55a25 f98632 ffbc55", """
      0000
     025620
    02376310
   0356721150
   0214521160
  011221152210
  0a70111507a0
  075012210570
  011146632110
  021257a52120
  015111121510
   0263211520
    01544610
     000000
""", "fff38a")
