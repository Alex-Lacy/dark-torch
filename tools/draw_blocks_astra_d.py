"""Draw the Abyss plants, fittings and stone remnants with Pillow."""
from pathlib import Path

from PIL import Image, ImageColor

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src/main/resources/assets/darktorch/textures/block/abyss"


def blank():
    return Image.new("RGBA", (16, 16))


def stamp(image, palette, pattern, x=0, y=0):
    """Place a cutout, wrapping leaves and seams across the tile boundary."""
    colors = [ImageColor.getrgb("#" + c) for c in palette.split()]
    for j, row in enumerate(pattern.split()):
        for i, key in enumerate(row):
            if key != ".":
                image.putpixel(((x+i) % 16, (y+j) % 16), colors[int(key, 16)])


def sprite(name, palette, pattern, x=0, y=0, glow=None):
    image = blank()
    stamp(image, palette, pattern, x, y)
    image.save(OUT / (name + ".png"))
    if glow:
        light = blank()
        for j, row in enumerate(pattern.split()):
            for i, key in enumerate(row):
                if key in glow:
                    light.putpixel((x+i, y+j), ImageColor.getrgb("#" + glow[key]))
        light.save(OUT / (name + "_glow.png"))


# A raised boss inside a raised ring. The model samples only this corner.
sprite("trial_rewards_seal", "392012 693818 995721 c28233 e6ad4d ffda7a", """
11555411
15422431
54211243
42155132
42144132
34111232
13322321
11233211
""")

# Broken ledges grow around the surviving points of the gone states.
for stone, palette, pieces in [
    ("shadowstone", "07060d 0c0a16 120f20 1a162c 39335b 817dc0",
     [(0, 4, "453 .1"), (7, 2, "33 110"), (3, 11, "4432 ..10"), (12, 8, "43")]),
    ("moonstone", "a9b6d2 c3cbde ced5e5 d6dceb dfe4f0 e8ecf5",
     [(10, 2, "554 .21"), (6, 10, "..455 4332 .11"),
      (1, 12, "54 2"), (9, 5, "554 43221 ...10"), (3, 3, "43")]),
]:
    ledges = blank()
    for x, y, patch in pieces:
        stamp(ledges, palette, patch, x, y)
    ledges.save(OUT / (stone + "_coming.png"))

hemp = "291d16 493321 67492d 89663e a88657"
twist = "4210 2132 1431 4321 "
sprite("well_rope", hemp, twist * 4, 6)
sprite("well_rope_end", hemp, ("..4210 ..2132 ..1431 ..4321 " * 2) + """
..4210
..2132
..1431
.432.11
.32.2.1
43..2.11
3..31..0
...2
""", 4)

sprite("coral_twig", "777f9f 9da5c0 b9bed6 dcdceb eeeff7 fdfaff", """
......54
.54...31....54
.421..32...421
.42...431..31
.32...321..31.4
..31..32...2143
54.33132..3321
32..2332.32
.331.432232..54
...33332322332
.....333211
.....43221
......321
......321
.....43221
.....332110
""")

sprite("citrine_grass", "70602b 928034 b29c43 ccb95f e2cd71 f6e6a3", """
........554
......45334
.....43.....54
.554.3.....443
.34423....32
...322..4.2..4
.4..22.33.2.3
.32..2.2.21.2
..21.121.1121
3.21.12..011
2101.01..01
""", 1, 5)

sprite("dead_vine", "27251e 443924 70603d 968254 515633 787942", """
..554.31....42
.54..431...52
.4...421..54
.....21044
.....31.2
.....31..21554
....321...214
..5521.2...2
.54.21.21...1
44..2...31...0
4..31...31
...21..52..54
...1..542154
...1..42.4
....1021
.....021
""")

sprite("moondew_beads", "5579af 76a2d8 96beec b4dafb e8f6ff", """
..........3
..4......442
.432.....203
..1.......2
.
.....4
....442
....203
.....2....4
.........432
..........1
""", 3, 3)

sprite("dead_rose", "29211f 50302b 774538 a46b51 363d26 626443", """
...3321
..32031
..23310
...110
....4
.21..5
321..5.5
.104.55
...4.5
....45
.....4
.....4
""", 4, 4)

sprite("ghost_grass", "73777b 94979a b2b1b0 c9c7c2 dbd9d5 f3f2ea", """
............55
...........54
...5......54
....5.....4
....44...43
....43...4...5
.....3..53..54
.55..3..43..4
..4..3..3..43..5
...3.2..3..4..4
4..3..2.2..3..3
.3.2..2.21.3..3
.2..2.1.11.2..2
.2..1.1.1..1.21
.10.1.0.10.101
""", y=1)

sprite("asphodel", "303d37 516454 899e91 b7c7bc d8e3da fffdf1", """
.....5.5
....45354
.....543
.....322...55
......1..4544
......1...533
......1...21
.54...1..1
5543..1.10
.32...101..2
..01..11..1
...01.10.10
....10101
.....010
""", 1, 2, {"3": "859790", "4": "a9b4ae", "5": "d0d9d2"})

sprite("stargrass", "404554 5d626c 808692 a4acb9 d4dfef ffffff", """
.....4
....454
.....4......3
.....2.....353
.3...2......2
353..2...3.2
.2...1..3532
..2..1...2.1..3
..1..1...2.1.2
..1..1..1..1.2
2..1.1..1.1.1
.1.1.1..1.11
..1.1.1.1.01
..0.0.0.0.0
""", 1, 2, {"5": "ffffff"})

sprite("star_twig", "606776 868b94 a7adaf d0d5d2 c4d6ee ffffff", """
.....4
....454
.....4...4
.4...3..454
454..3...4
.3...31.31
.31..31.2
..21.2131
...32221
....321
....321
....31
....31
...3211
...2210
""", 3, 1, {"4": "b3c7e3", "5": "ffffff"})

sprite("garden_fruit_fig", "24142e 40234b 603965 88578c bc8eb4 614425 397333 619b41", """
.....77
....56
....5..7776
...25.5666
...32..5
..3321.5
.343221.2
.432221.2
332221.321
322221.3221
122110.43221
.1100.4322210
.....13222210
.....12222110
......111110
.......0000
""", 2)


# Two layers of overlapping leaves. Each spray has its own arrangement,
# shared by the flowering and resting states of the same tree.
def canopy(palette, leaf, positions):
    image = blank()
    for x, y, flip, tone in positions:
        rows = leaf.split()
        if flip:
            rows = [r[::-1] for r in rows]
        shades = " ".join(palette.split()[tone:tone+4])
        stamp(image, shades, " ".join(rows), x, y)
    return image


laurel = canopy("22341c 344924 496331 627f40 789750 94ac67",
                "..33.. .33221 32211. .110..", [
    (2, 0, 1, 0), (14, 0, 1, 0), (11, 13, 0, 1), (2, 4, 1, 0),
    (14, 3, 1, 1), (15, 8, 0, 0), (4, 7, 0, 0), (10, 11, 0, 0),
    (9, 8, 0, 0), (6, 14, 0, 1), (10, 4, 0, 1), (7, 2, 1, 0),
    (12, 8, 1, 1), (3, 11, 1, 1), (7, 6, 1, 0), (13, 0, 0, 0),
    (8, 4, 0, 0), (1, 12, 0, 1),
])
laurel.save(OUT / "laurel_leaves.png")
for x, y in [(0, 2), (9, 4), (4, 11)]:
    stamp(laurel, "993543 d55b62 f08884 ffb5a1 f6cf74",
          ".3.. 3421 .21.", x, y)
laurel.save(OUT / "laurel_leaves_bloom.png")

mercy = canopy("193e3e 245650 367369 519682 75b39d a3d0bc",
               ".33.. 3221. .2210 ..110 ...0.", [
    (0, 1, 1, 0), (6, 1, 1, 0), (11, 1, 1, 0), (14, 6, 0, 0),
    (3, 8, 1, 0), (9, 5, 1, 0), (11, 10, 0, 0), (4, 13, 1, 0),
    (14, 12, 0, 1), (1, 0, 0, 1), (4, 4, 0, 2), (10, 14, 1, 1),
    (11, 5, 0, 1), (6, 10, 0, 1), (0, 9, 1, 2), (2, 12, 0, 2),
])
mercy.save(OUT / "mercy_leaves.png")
for x, y in [(0, 3), (8, 1), (12, 8), (4, 11)]:
    stamp(mercy, "86b0d8 c4def4 f0f8ff f2cf62", ".2. 231 .0.", x, y)
mercy.save(OUT / "mercy_leaves_blossom.png")

heart = canopy("875319 a56f1e c58e29 dfac37 efc758 ffdf86",
               ".33. 3221 2211 .110 .00.", [
    (1, 1, 1, 0), (7, 14, 0, 1), (10, 2, 1, 0), (14, 4, 1, 0),
    (4, 5, 0, 1), (10, 6, 1, 0), (2, 11, 0, 0), (7, 11, 0, 0),
    (12, 11, 1, 0), (4, 14, 1, 0), (7, 13, 1, 1), (0, 5, 0, 2),
    (7, 3, 1, 2), (14, 10, 0, 1), (4, 9, 0, 2), (15, 13, 1, 1),
    (8, 9, 0, 1), (11, 15, 0, 2),
])
heart.save(OUT / "heartwood_leaves.png")

gold = canopy("805011 a56c11 c9921f e3ae2b f9d354 ffe99a",
              "33... 2321. .221. .110.", [
    (1, 0, 1, 0), (12, 13, 1, 1), (13, 1, 1, 0), (1, 5, 0, 0),
    (7, 8, 0, 0), (10, 8, 1, 1), (0, 11, 1, 0), (5, 12, 1, 0),
    (7, 0, 0, 0), (13, 10, 1, 1), (4, 3, 0, 2), (10, 4, 1, 2),
    (13, 5, 0, 1), (3, 3, 1, 1), (4, 8, 0, 2), (1, 12, 1, 2),
    (9, 12, 1, 1), (9, 5, 0, 1),
])
gold.save(OUT / "gold_leaves.png")

hedge = canopy("1d2318 293021 38422d 48533a 566543 69764a",
               ".33.. 3221. 21110 .100.", [
    (0, 0, 1, 1), (6, 1, 1, 0), (12, 1, 0, 1), (3, 2, 1, 1),
    (12, 6, 0, 0), (14, 5, 1, 0), (4, 8, 1, 0), (10, 9, 0, 1),
    (1, 11, 1, 0), (8, 13, 0, 0), (13, 13, 0, 0), (4, 14, 0, 1),
    (2, 6, 0, 1), (8, 6, 0, 1), (14, 9, 0, 1), (5, 11, 0, 1),
])
wood = "2b241c 51422e 736444 9b8b63 c0ae80"
stamp(hedge, wood, """
.........4
..4.....32....22
...32...31..2211
...31..221110
..2212210
2210110
10
""", 0, 3)
stamp(hedge, wood, """
......4
.....32
21...31
.2122212
..1010122
........1
""", 4, 10)
hedge.save(OUT / "bramble_hedge.png")
