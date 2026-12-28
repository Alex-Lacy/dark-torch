"""Draw 16px relics. Dots are empty, 0 is the shared contour ink."""
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures/item/relic"
BRONZE = "351c16 743622 b86530 eba349 ffe595"
STEEL = "151f2c 35465a 62798a a1b7c3 e0f1f5"


def draw(name, palette, grid, overlays=()):
    colors = dict(zip("0123456789abcdefghijklmn", palette.split()))
    image = Image.new("RGBA", (16, 16))
    cuts = []
    for left, top, rows in [(0, 0, grid), *overlays]:
        for y, row in enumerate(rows.split(), top):
            for x, key in enumerate(row, left):
                if key == "-":
                    cuts.append((x, y))
                elif key != ".":
                    assert x < 16 and y < 16, name
                    image.putpixel((x, y), (*bytes.fromhex(colors[key]), 255))
    # Trace only the painted pixels, including the edges of holes.
    mask = image.getchannel("A")
    ink = (*bytes.fromhex(colors["0"]), 255)
    for x in range(16):
        for y in range(16):
            if mask.getpixel((x, y)):
                for i, j in ((x-1, y), (x+1, y), (x, y-1), (x, y+1)):
                    if 0 <= i < 16 and 0 <= j < 16 and not mask.getpixel((i, j)):
                        image.putpixel((i, j), ink)
    for point in cuts:
        image.putpixel(point, (0, 0, 0, 0))
    image.save(OUT / (name + ".png"))


BONE = "292126 75614e ae9271 dfc8a2 fff2d5"

# Matching low shoes, looking down into the collars.
shoe = """
...4443
..41012
..34362
.432562
.34332
444432
433321
33221
.111
"""
draw("shoes_of_peace", "29242a 796958 b5aa98 e8e1ce fffdf3 a77832 dcb65c", "",
     [(1, 2, shoe), (8, 4, shoe), (5, 7, ".44 ..3 ..3 .33 3 344 ...33")])

draw("clear_marble", "112d50 175589 287fba 50b5dc 91deed c8f6fa ffffff", """
.
....444444444
...45544444443
..454444444443
.4544455544443
.4544444444432
.4555555555522
.4333333333422
.4333333333421
.4333333333421
.4322222222321
.432222222231
.42222222223
.34444444443
""", [(2, 5, ".6 666 .6")])

draw("balm_of_gilead", BRONZE + " ad823e e5c67d fff0b3 39552b 75933a b8c959", """
.
..aa9
..9a99
...89a8
....888
....44444444
..442111111123
.43177765567723
.32367776677622
.23221111111231
.14333333333221
..432222222211
..432222222211
..322222222211
....11111111
""")

# The back of the track recedes behind the buckle.
draw("iron_road", STEEL + " 68381e a05c30 e09a51", """
.
.....7...7
...4444444433
..432722272232
.43746333632732
.4273......2721
.437........321
.764........267
.4273......2721
.43726333361721
..432744447231
...4324004231
....33444432
......2222
""")

draw("rams_crown", BONE + " 404044 737373 b5b2a7", """
.
.
..344......443
.43234....43234
.32.234..432.23
.21..23..32..12
.12..12..21..21
..34.43..34.43
....43277234
..776665566677
..655570075556
......6556
""")

for level, glass in enumerate([
    "394550 637682 9cabb0", "795239 b07a43 e3b566",
    "ae6124 f5ad37 ffdf82", "e48429 ffda58 ffffe0",
]):
    draw("pilgrims_badge" + (f"_{level}" if level else ""), STEEL + " " + glass, """
.
.
....43
...4023
...3332.....432
..433332..43..1
.444333324
..3055022
..3567522
..3566522
..3055022
.433333321
..3222221
""")

draw("albatross", "22212a 40495a 8e9ca4 d3dbda fffef0 825229 c08a48 f2bb31 ffdd64", """
......666
.....6...5
.....6...5
......655
.....21553
....4211133
....43211123
....44321112
....34432211
.....3444332
.......343
......4443
.....44043
...887733
..87
...7
""")

# Each column follows the four cords through two over-under crossings.
draw("four_rivers", "141119 292531 494555 9d3d22 cc6332 687727 93a63b e6aa17 fff681", "",
     [(x, 7 - (x - 1) // 2, " ".join(column))
      for x, column in enumerate([
          "21336587", "21436587", "21436887", "21438865",
          "21438765", "21438765", "21438765", "24438765",
          "44218765", "43218765", "43218765", "43218765",
          "43218765", "33218755",
      ], 1)])

draw("devourer", STEEL + " 050910 103453 286893 56a6c2 a69375 e8d5ac fff3d4", """
.
.
.
...3322211222
.43211111111221
.211baa99aa9111
.15baa555a55a51
.1555a555555551
.55667777766555
.1555555555a551
.21a55aa55aaa11
.121aa99aa91121
...1111111111
""")

draw("cestus_of_eryx", "291513 623020 995032 c17b46 ecaa64 484143 88837c c2bdb1", """
.
....77.77.77
.77.65.65.65
.654334334332
.431331331332
.321221221221
.2111111133322
.4333221332221
.222233321111
..11332233221
...3221112332
...1143332221
...4322222111
...2111133321
....33222211
""")


draw("ring_of_saturn", "1c2035 344366 63799d a1bcda e6f6ff 8a4a27 c68039 ffc364", """
......4443
.....444433..77
..7.444433327.6
.7.344433327.6
.6.34333277.6
..633337722
...22772221
..77722221
.76..1111
....43...32
...43.....32
...32.....21
...321....21
....3211121
.....32221
""")

for charge in range(4):
    marks = "a" * charge + "0" * (3 - charge)
    draw("thunder_band" + (f"_{charge}" if charge < 3 else ""),
         BRONZE + " 461d14 be741e ffc722 fff36a fffff2 fff593", f"""
.
.
...4433333333
..321118981112
.43111798911232
.32117898111121
.32118988887121
.32111179871121
.32111798711121
.32211787111221
.43221771222321
..432111111221
..321{marks[0]}11{marks[1]}11{marks[2]}121
...2111111111
""")

# Preserve the enamel and rolled rim.
draw("shield_of_faith", "171c26 334155 647489 a2b4bf e2edf0 966124 c39136 e8bc55", """
.......44
....44433433
.44433322333332
.43244444333321
.42444463333321
.32444476333321
.32446676533321
.32466777633321
..324676553321
..323365533211
...3233333321
....32333321
.....322221
......3221
.......21
""")

draw("weather_eye", "192531 586877 91a4ad bdced1 e5eced ffffff 334252 475766 3586c1 83dcff", """
.
.....333333
...3454444332
..354444444332
..544447744332
.35447777644332
.34477777666332
.34476666666332
.34444444444332
.23449449449322
.23448448448322
..233333333322
..123333333221
...1223333221
.....111111
""")

draw("crown_of_tithes", "1e2734 505d70 96a4ac ccd6d8 f9ffff 23527e 3f83b1 45baff", """
.
.....444444
...4411111133
..431222222113
.43111111111132
.44332222222332
.47444444443372
.44313711731332
.34333355333332
.37333576533372
.34313566531322
..333335533322
...2333333322
.....222222
""")

# Erase the shafts after outlining so even the narrow cuts stay open.
draw("fletchers_pattern", "412719 8e522c bc7b41 dfa961 f3cc8a", """
.
.44.........43
.3444444444432
..34333333332
..43333333332
.3433333333332
.4333333333332
.4333333333332
..43333333332
..43333333332
..43333333332
.4333333333332
.4322233332221
.32...2222..21
.2............1
""", [(x, 4, ".- .- --- --- .- .- .- .-") for x in (3, 7, 11)])

# The live wick travels from the little finger to the thumb.
digits = [(13, 7), (10, 5), (7, 4), (4, 5), (1, 8)]
for used, (wick, tip) in enumerate(digits):
    fingers = []
    for index, (x, y) in enumerate(digits):
        if index < used:
            fingers.append((x, 8, "55 55 11"))
        elif index == 4:
            fingers.append((x, y, "43 32 .32 ..32"))
        else:
            fingers.append((x, y, "43 " + "32 " * (9-y) + "21"))
    fingers.append((wick-1, tip-4, "..7 .78 689 .8"))
    draw("hand_of_glory" + (f"_{used}" if used else ""),
         "201f18 484334 797454 aca77e e1d8ac 121216 28529a 4695e7 89dfff e6ffff", """
.
.
.
.
.
.
.
.
.
.
....4332332332
...3433322221
....332223211
.....2322211
......32211
......32111
""", fingers)

draw("empedocles_sandal", BRONZE + " 201b1c 4a3329", """
.
.
.
.
.
.........443
.....443.3.32
....43.323..22
....3...23..332
..6533332333221
.554433332211
.65322211
..511
""")
