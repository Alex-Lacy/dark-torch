"""Rebuild a set of inventory and HUD sprites with Pillow."""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/darktorch/textures"


# The others it drew aren't used: the old pictures say more about their things.
USED = set("pomegranate dull_apple evening_apple moon_sheaf bound_below heavy_air shocked fiery_bite held".split())


def sprite(name, colors, pattern, x=1, y=1, *, outline=True):
    if name.split("/")[-1] not in USED:
        return
    size = 18 if name.startswith("mob_effect/") else 16
    ink = dict(zip("0123456789", (bytes.fromhex(c) for c in colors.split())))
    image = Image.new("RGBA", (size, size))
    pixels = {(i, j): tuple(ink[c]) + (255,)
              for j, row in enumerate(pattern.split(), y)
              for i, c in enumerate(row, x) if c != "."}
    if outline:
        for i, j in pixels:
            for a, b in ((i-1, j), (i+1, j), (i, j-1), (i, j+1)):
                if 0 <= a < size and 0 <= b < size:
                    image.putpixel((a, b), tuple(ink["0"]) + (255,))
    for point, rgba in pixels.items():
        image.putpixel(point, rgba)
    image.save(ROOT / (name + ".png"))


# A torn rind, with pale pith separating the arils.
sprite("item/abyss/pomegranate", "390e23 811135 d52540 ff5750 ffbc87 fff1c3", """
.....3.3.2
.....32221
...33322221
..34432215441
.3455321433251
.3453221432154
34432221551432
33322214325421
33222215331441
22222114454321
.2222111432151
.122211154441
..1111111112
....111122
""")

sprite("item/dull_apple", "231b26 493641 786059 a58a71 dac3a0 797343", """
........22
..555..32
...555.2
.....502
..333102..222
.3444331222221
34443332221111
34333222210011
33332222100421
.332222210421
.22222221111
..222211111
..122211121
...111..11
""")

sprite("item/evening_apple", "350f32 78204b cd3948 f97b37 ffd875 fff6b6", """
....32...44443
.....2..44332
.....21.332
..444.21..333
.4554431133332
45554433333322
45443333332222
44333333222221
33333444433321
.3334455443221
.222344443221
..21122221111
..2211111111
...1221..11
""")

# Slender silver opener tucked through a folded envelope.
sprite("item/abyssal_striker", "200f32 513775 9473be eadfff ec4fff fff7ad", """
..33332....5
.3222221.5.5.5
321...21..555
32....11.55.55
32.......5
321......44
.321....434
..321..43342
...21.4334422
..21.43444221
.21.444422211
.1...2222111
......11111
""")

# Harvest heads fan out from a single twisted band.
sprite("item/moon_sheaf", "221c40 50477a 9894cf e2eaff ffffee d88a49", """
......4
..4..43...4
.43..323.43
.323.432.32..3
.432.323.23.43
.323..2.432.32
..21..2.32.432
...21.2.2.32
....21212.2
.....25555
....555512
.....3212
....321212
...33212122
""")

sprite("item/world_essence", "102039 254587 299dcc 5ba342 b1df64 f3ffd9", """
.....5555
...55444422
..5443334222
.544333322244
.542233222443
52222322244333
52222222223331
22224442223311
12244333223111
.123333321111
.112332211121
..1123211122
...11111122
.....1122
""")

# Both prints stay inside the strips used by the mirrored ground models.

# HUD signs share a cool bone ramp and a hot warning color.
BONE = "20172c 544864 968cac ded9ec fff9ed ff5045"

# A heavy cuff and a boot pinned to the ground.
sprite("mob_effect/bound_below", BONE, """
...43332....55
...32221....55
..4443332.5.55.5
..3220221.555555
..2210111..5555
...22111....55
...321112
...3211123332
...32111222232
..4322221111112
..2111111111111
..3332222222221
................
.555555555555555
""", y=2)

sprite("mob_effect/heavy_air", BONE, """
..55........55
..55...55...55
555555.55.555555
.5555..55..5555
..55.555555.55
......5555
.......55
................
....44444444432
..43333333333321
.43.........1321
.32..4444333321
..2.4332222211
....32
.....233333333
......22222221
""")

# A folded wing split by a damaging bolt.
sprite("mob_effect/shocked", BONE, """
........5555
.......5555
......5555
.444..555...433
.4333055...4332
..432055..43221
..322055555551
...3200555551
....21.05551
....1..555.21
...32..55..321
..432.55...3321
.432..5.....3321
.32..........321
.2............21
""")

sprite("mob_effect/fiery_bite", "370f26 8d1c30 ef3522 ff922c ffe579 fff9df", """
....33333333
..322222222221
.32211111111121
3555544114455551
.45554....45554
.45554..3.45554
..454..33..454
..454..32..454
...4..3322..4
.....332221
....33243221
....32444321
.54.32454321.45
.454.344432.454
..441.3332.144
....11111111
""")

# A locked shackle with short lengths of taut chain.
sprite("mob_effect/held", BONE, """
......4444
.....433332
....43....32
....32....21
....32....21
...4443333332
...3322222221
44.3221551221.33
2343215555121322
..232155551212
2223211551121111
11.3211551121.11
...3211111111
....22222221
""", y=2)

sprite("mob_effect/oiled", "23152a 392643 914027 f49624 ffda54 fffbdd", """
.......44
.......43
......4433
.....45433
.....543332
....55433332
...5544333322
...5443333222
...4433332221
...3333322211
....32222111
.443.111111.333
5411111111111122
3443331111122332
..111122222211
""")
