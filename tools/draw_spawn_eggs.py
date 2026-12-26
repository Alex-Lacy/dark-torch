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
