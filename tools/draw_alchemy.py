"""The Pot's first-draft sprites: effect icons, steam, the phial of blood and a receipt's page. Run with Python and Pillow.

Every pixel is placed by hand in the rows below, as in draw_small_icons.py. All of it needs Astra's review.
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"


def rgba(value):
    b = bytes.fromhex(value)
    return (*b, 255) if len(b) == 3 else tuple(b)


def draw(where, size, ramp, rows, *, accents="", outline=True):
    """# is ink, 1..5 run from shadow to light, 6 is a glint over the last, a..z are accents. With an outline, rows start at y=1 and the whole shape is inked round once."""
    keys = dict(zip("#12345", ramp.split()))
    last = rgba(ramp.split()[-1])
    keys.setdefault("5", ramp.split()[-1])
    keys["6"] = bytes((c + 255) // 2 for c in last[:3]).hex()
    keys.update(zip("abcdefghijklmnopqrstuvwxyz", accents.split()))
    sprite = Image.new("RGBA", (size, size))
    first = 1 if outline else 0
    px = {(x, y): k for y, row in enumerate(rows.split(), first) for x, k in enumerate(row) if k != "."}
    for x, y in px:
        assert first <= x < size - first and y < size - first, (where, x, y)
    if outline:
        for x, y in px:
            for q in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
                sprite.putpixel(q, rgba(keys["#"]))
    for p, k in px.items():
        sprite.putpixel(p, rgba(keys[k]))
    out = ROOT / (where + ".png")
    out.parent.mkdir(parents=True, exist_ok=True)
    sprite.save(out)


# ---- Effects, 18 across ----

# A lit lamp of a heart, throwing light eight ways.
draw("mob_effect/shining", 18, "5a3208 b9701a e7a52c ffd24a ffec94 fffbe0", """
........3
........4
..3.....4.....3
...4....5....4
....4.......4
......34443
.....3455543
.....4566654
.3445.566665.5443
.....4566654
.....3455543
......34443
....4.......4
...4....5....4
..3.....4.....3
........4
""")

# A hood with nobody in it, and the ground showing through its hem.
draw("mob_effect/unnoticed", 18, "08060d 1d1629 30263f 4a3c5e 6d5b85 9a88b2", """
.......343
.....3455432
....345544322
....344332221
...3443#11221
...343##11#122
...343#a1a#122
...343#1111122
...344311112221
..34443221222211
..3454433222221
.345443332222211
.34.44.332.222.1
.3..4..33..22..1
....4...3...2
""", accents="b9a6d8")

# Coals, still red at the cracks.
draw("mob_effect/live_coals", 18, "1a0c0a 3a2422 5a3a34 b8380f ee6a1c ffc24a", """
.........5
.....5......4
..........5
......4
.......2322
......233422
.....2334532
....1223451.1
...11.22411232
..23211.1223321
.2334321.2344532
.2345542123456531
.1234432112345421
.112332111123321
..11111..1111111
""")

# A buckler of bone, riveted.
draw("mob_effect/steadfast", 18, "2e2416 7a6a46 a5936a c9b98f e6dab8 fbf6e2", """
......44444
....445555443
...45544444432
..4554.333.4432
..454333333.332
.45433.222.33321
.454332565233321
.454332654233321
.454332542233321
.44433.222.33221
..443333333.321
..4433.333.3221
...44333333221
....443332221
......22111
""")

# Wide open, with more in it than there is in front of it.
draw("mob_effect/keen_sight", 18, "07302b 12665a 2fb79a 6fe0c4 c4fbe9 ffffff", """
........3
...3....3....3
....3.......3
......22222
....226555622
...26533333562
..265334443356
.2653344a4433562
.265334aa64335562
.2653344a4433562
..265334443356
...26533333562
....226555622
......22222
....3.......3
........3
""", accents="052420")

# A drop of blood that looks back.
draw("mob_effect/scent", 18, "2a0509 6c0f1a 9a1420 c72a34 ee6a62 ffc9b8", """
........4
........4
.......354
.......344
......35443
.....3544432
.....3444432
....344666432
...3466aa66432
...366aaaa6632
...3466aa66432
...2344666432
...2334444322
....23333322
.....222221
.......11
""", accents="1c0307")

# A feather going up by itself.
draw("mob_effect/lifted", 18, "2b3a4c 7d93aa aebfd1 ddebf7 f4faff ffffff", """
............45
...2......4555
..242....45554
...2....455544
...2...3455443
......34554433
......3455443
.2...34554433
.42.3454433
.2...344433
.2..344333
....34.33
....3
...3
..3
..2
""")

# A cloth of dark tied over an eye.
draw("mob_effect/blinded", 18, "07050b 1d1629 32284a 50426e 7c6b9c d8d0ea", """
......66666
....665555566
...6555555556
..65555555555.1
.3333333333333321
.2344443444432221
.2234332233322212
.1222222222222112
.1122112221122111
..655555555556.12
...6555555556..1.
....665555566..12
......66666.....1
""")

# Fire with nothing under it.
draw("mob_effect/alight", 18, "3a0d06 9c260c ee5a1c ff8f2a ffc94a fff3b0", """
........2
.......23
..2....33
......334...2
.....3344..3
..2..344432.33
..3.33454333432
.33.34455444432
.3434455554443
.2344556655443
.2345566665543
.2345666665543
..344566665432
..23445665432
...234455432
.....223322
""")

# The sun half up, and what it finds.
draw("mob_effect/daylit", 18, "4a2a08 b9701a ffd24a ffe88a fff8d0 ffffff", """
........3
..3.....3.....3
...3....4....3
....3.......3
.......333
.....3344433
....334555433
.33.345aaa543.33
....34a666a43
....3a6#6#6a3
....4a66666a4
.1111a6b6b6a1111
.222222666222222
..2222.b6b.2222
....22222222
""", accents="ffffff a89a78")

# A bone that won't bend.
draw("mob_effect/stiff", 18, "2e2416 7a6a46 a5936a c9b98f e6dab8 fbf6e2", """
....344..443
...34554455432
...3455555432
....34555432
......4543
.....1454.1
....11454211
......4543
.....1454.1
....11454211
......4543
.....1454
....34555432
...3455555432
...34544445432
....322..322
""")

# A blossom, opened over a cut.
draw("mob_effect/mercy", 18, "5a1c34 a8476b d8708f f598b4 ffc6d6 fff0f4", """
.......444
......45554
..444.45654.444
.455544565445554
.456554454456554
.455654aaa456554
..4455aabaa5544
...44.abbba.44
...445aabaa544
..45554aaa45554
.4565444444.5654
.45554.4..4.5554
..444......b444
...........c
...........c
""", accents="e8a93a fff0a8 c72a34")

# What everybody can see: an eye's own mark, with the corners of a frame round it.
draw("mob_effect/seen", 18, "1c2a10 5a6a1c a8b22c e6e04a fbf79a ffffff", """
.444........444
.4............4
.4............4
......33333
....335555533
...35555555553
..3555aaaa5553
..355aa#6aa553
..355aa##aa553
..3555aaaa5553
...35555555553
....335555533
......33333
.4............4
.4............4
.444........444
""", accents="2fb79a")

# ---- Steam, 8 across ----


def steam(name, ramp, *frames, accents=""):
    for i, rows in enumerate(frames):
        draw(f"particle/{name}_{i}", 8, ramp, rows, accents=accents, outline=False)


steam("pot_steam", "ffffff30 ffffff58 ffffff90 ffffffc0 ffffffe0", """
..11....
.1221.1.
.12321..
123332#.
1233321.
.1233321
..12221.
...11...
""", """
...11...
..1221..
.123321.
12333321
.1233321
..23321.
.#1221..
...1....
""", """
....1...
..1221..
.1233321
#2334321
.123321.
1123321.
.11221..
...1....
""")
# A pot's sparks and bubbles, in white, for the brew's own colour to be laid over.
steam("pot_spark", "707070 9a9a9a c8c8c8 ffffff", """
........
...2....
...3....
.233332.
...3....
...2....
........
""", """
........
........
..2.2...
...3....
..2.2...
........
........
""")
steam("pot_bubble", "808080 a8a8a8 d4d4d4 ffffff", """
........
........
...22...
..2332..
..2332..
...22...
........
""", """
........
..1221..
.1....1.
.2.3..2.
.2....2.
.1....1.
..1221..
""", """
..2..2..
.1....1.
2......2
........
........
2......2
.1....1.
..2..2..
""", """
2......2
........
........
........
........
........
........
2......2
""")
steam("steam_lightness", "8a78b0 b3a0dc d9c9fa f1eaff ffffff", """
.....34.
....344.
...3443.
..13443.
..34432.
.13432..
.1#21...
#.......
""", """
.34.....
.3443...
.34443..
..34431.
..234432
...23431
.....1#.
.......#
""")
steam("steam_light", "b9701a e7a52c ffd24a ffec94 fffbe0", """
...2....
...3....
..232...
23454...
..343...
...3....
...2....
........
""", """
........
..2.2...
...3....
..2423..
...3....
..2.....
........
........
""")
steam("steam_dark", "08060d 1d1629 30263f 4a3c5e 5d4d75", """
........
..11#...
.1231#..
.12211#.
.#1211#.
..#11#..
...##...
........
""", """
........
...1....
..1211..
.#1221#.
..#11#..
....#...
.1......
........
""")
steam("steam_fire", "5a1206 b8380f ee5a1c ff9a34 ffe08a", """
........
...2....
...32...
..2431..
..2442..
..1331..
...11...
........
""", """
........
....1...
...23...
..2341..
...321..
...1....
........
........
""")
steam("steam_mercy", "a8476b d8708f f598b4 ffc6d6 fff0f4", """
........
..33.33.
.3443443
.344a443
..3aba3.
.344a443
.3443443
..33.33.
""", """
........
...33...
..3443..
.34ab43.
.33ba33.
..2332..
...22...
........
""", accents="e8a93a fff0a8")
steam("steam_hardness", "5a4c30 97845a d8c79a ecdfbb fbf6e2", """
........
..34....
.1343...
..1343..
...1331.
....11..
........
........
""", """
........
........
...343..
..13332.
..1221..
........
........
........
""", """
........
.....4..
....341.
...331..
..331...
..11....
........
........
""")
# Open, half open, nearly shut, shut.
steam("steam_sight", "07302b 12665a 2fb79a 6fe0c4 f2fffb", """
..1111..
.144441.
144##441
14#33#41
14#3##41
144##441
.144441.
..1111..
""", """
........
.111111.
1#1##1#1
14#33#41
14#3##41
.14##41.
..1111..
........
""", """
........
........
.111111.
11#11#11
.14##41.
..1111..
........
........
""", """
........
........
........
1......1
.111111.
..1.1.1.
........
........
""")

# ---- Things held, 16 across ----

# The glass, its cork and its thread; and what's in it, in greys, for its own colour to be laid over.
draw("item/alchemy/phial", 16, "26303a 5f7482 8fa6b2 bdd2da e4f2f5 ffffff", """
.......
......aab
......abc
.....defde
......2.3
......2.3
.....2..53
....2....53
....2.....3
....2.....3
....2.5...3
....2.5...3
....2.....2
.....22222
""", accents="8a5a34 6b4226 4e2f1b b8a888 9a8a6c e4d8ba")
draw("item/alchemy/phial_blood", 16, "000000 7c7c7c a6a6a6 cfcfcf f2f2f2 ffffff", """
.
.
.
.
.
.
.
.
.
.....44555
.....34433
.....35322
.....34322
.....22221
""", outline=False)

# A leaf of a receipt book, much thumbed, with a pot drawn at the foot of it.
draw("item/alchemy/receipt", 16, "3a2614 8f6f42 b8945c d9bd84 ecd9a8 f9efce", """
...45555555
...5555555544
...5a555a5533
...555555553
...5bbbbb5543
...5555555543
...5bbbb55543
...55555555432
...5b5bbb5543
...5555555543
...555ccc55432
...55cdddc5432
...55ccccc543
...245c5c4432
""", accents="c72a34 6b4226 2e2a2c b8435a")


def sheet(path):
    """Everything, large, on two grounds, to look at."""
    names = sorted([*(ROOT / "item/alchemy").glob("*.png"), *(ROOT / "particle").glob("*steam*.png")])
    names += [ROOT / f"mob_effect/{n}.png" for n in "shining unnoticed live_coals steadfast keen_sight scent lifted blinded alight daylit stiff mercy seen".split()]
    out = Image.new("RGBA", (9 * 150, (len(names) + 8) // 9 * 150), (70, 70, 74, 255))
    for i, n in enumerate(names):
        im = Image.open(n).convert("RGBA")
        k = 140 // im.width
        out.alpha_composite(im.resize((im.width * k, im.height * k), Image.NEAREST), (i % 9 * 150 + 4, i // 9 * 150 + 4))
    out.save(path)


if __name__ == "__main__":
    import sys

    if len(sys.argv) > 1:
        sheet(sys.argv[1])
